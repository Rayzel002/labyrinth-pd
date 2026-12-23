/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * Labyrinth PD, a fork of Shattered Pixel Dungeon
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */
package com.shatteredpixel.shatteredpixeldungeon.labyrinth;

import com.watabou.utils.Bundle;

//The brands on one character: stacks and a turn timer per family, plus a laying count. Pure data.
public class BrandSet {

	private static final String[] NAMES = { "brand_gnoll", "brand_snake", "brand_swarm", "brand_caustic", "brand_bone" };
	private static final String LAY = "brand_lay";
	private static final String LAY_STEP = "brand_lay_step";
	private static final int LAY_EVERY = 2;

	private final int[] stacks = new int[BrandFamily.values().length];
	private final int[] timers = new int[BrandFamily.values().length];
	private int layTurns;
	private int layStep;

	//Adds stacks (capped). Other families restart their timer; snake venom only starts one when it had none,
	//so stacking it never makes it last longer.
	public void add( BrandFamily family, int n ) {
		int i = family.ordinal();
		int before = stacks[i];
		stacks[i] = BrandRules.add( stacks[i], n );
		if (stacks[i] <= 0) return;
		if (family != BrandFamily.SNAKE) {
			timers[i] = BrandRules.DURATION;
		} else if (before <= 0 || timers[i] <= 0) {
			timers[i] = BrandRules.SNAKE_DECAY_TURNS;
		}
	}

	public int stacks( BrandFamily family ) {
		return stacks[family.ordinal()];
	}

	//Turns before that family's brands fade.
	public int turnsLeft( BrandFamily family ) {
		return timers[family.ordinal()];
	}

	public int total() {
		int sum = 0;
		for (int count : stacks) sum += count;
		return sum;
	}

	//One turn passes. A family whose timer runs out goes whole; snake venom loses one stack and waits again.
	//True when no family is left.
	public boolean tick() {
		for (int i = 0; i < stacks.length; i++) {
			if (stacks[i] <= 0 || --timers[i] > 0) continue;
			if (i == BrandFamily.SNAKE.ordinal() && stacks[i] > 1) {
				stacks[i]--;
				timers[i] = BrandRules.SNAKE_DECAY_TURNS;
			} else {
				stacks[i] = 0;
				timers[i] = 0;
			}
		}
		return total() == 0;
	}

	//Removes every brand and returns the stacks that were there, by family.
	public int[] clear() {
		int[] before = stacks.clone();
		for (int i = 0; i < stacks.length; i++) {
			stacks[i] = 0;
			timers[i] = 0;
		}
		return before;
	}

	//Removes every brand except one family's and returns the stacks that were removed (that family reads 0).
	public int[] clearExcept( BrandFamily keep ) {
		int[] before = stacks.clone();
		before[keep.ordinal()] = 0;
		for (int i = 0; i < stacks.length; i++) {
			if (i == keep.ordinal()) continue;
			stacks[i] = 0;
			timers[i] = 0;
		}
		return before;
	}

	//Removes one family's brands.
	public void clear( BrandFamily family ) {
		stacks[family.ordinal()] = 0;
		timers[family.ordinal()] = 0;
	}

	public void startLaying( int turns ) {
		layTurns = Math.max( 0, turns );
		layStep = 0;
	}

	public boolean laying() {
		return layTurns > 0;
	}

	//One laying turn: +1 gnoll brand on every second turn. Returns the number added (0 or 1).
	public int layTick() {
		if (layTurns <= 0) return 0;
		layTurns--;
		layStep++;
		if (layStep % LAY_EVERY != 0) return 0;
		int before = stacks( BrandFamily.GNOLL );
		add( BrandFamily.GNOLL, 1 );
		return stacks( BrandFamily.GNOLL ) - before;
	}

	public void writeTo( Bundle bundle ) {
		for (int i = 0; i < NAMES.length; i++) {
			bundle.put( NAMES[i], stacks[i] );
			bundle.put( NAMES[i] + "_t", timers[i] );
		}
		bundle.put( LAY, layTurns );
		bundle.put( LAY_STEP, layStep );
	}

	public void readFrom( Bundle bundle ) {
		for (int i = 0; i < NAMES.length; i++) {
			boolean has = bundle.contains( NAMES[i] );
			stacks[i] = has ? bundle.getInt( NAMES[i] ) : 0;
			timers[i] = has && bundle.contains( NAMES[i] + "_t" ) ? bundle.getInt( NAMES[i] + "_t" ) : 0;
		}
		layTurns = bundle.getInt( LAY );
		layStep = bundle.getInt( LAY_STEP );
	}
}
