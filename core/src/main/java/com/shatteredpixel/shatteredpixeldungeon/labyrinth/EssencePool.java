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

import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

//The points essence actives spend. The maximum depends on the open slots, so the caller
//passes it in. A new pool is full for one slot. Pure, no engine calls.
public class EssencePool implements Bundlable {

	public static final int TURNS_PER_POINT = 15;
	private static final int BASE_MAX = 10;
	private static final int PER_EXTRA_SLOT = 5;

	private static final String POINTS = "pool_points";
	private static final String PROGRESS = "pool_progress";

	private int points = maxFor( 1 );
	private int progress = 0;

	public static int maxFor( int slots ) {
		return BASE_MAX + PER_EXTRA_SLOT * (Math.max( 1, slots ) - 1);
	}

	public int points() {
		return points;
	}

	//Adds turns of refill: one point per 15 turns, never above max.
	public void tick( int turns, int max ) {
		if (turns <= 0) return;
		if (points >= max) {
			points = Math.max( points, max );
			progress = 0;
			return;
		}
		progress += turns;
		points = Math.min( max, points + progress / TURNS_PER_POINT );
		progress %= TURNS_PER_POINT;
		if (points >= max) progress = 0;
	}

	//Spends the cost and returns true, or changes nothing and returns false.
	public boolean trySpend( int cost ) {
		if (cost < 0 || cost > points) return false;
		points -= cost;
		return true;
	}

	//Gives points back, never above max. Returns what was really added.
	public int refund( int amount, int max ) {
		if (amount <= 0) return 0;
		int gained = Math.max( 0, Math.min( amount, max - points ) );
		points += gained;
		return gained;
	}

	//Debug: all points gone.
	public void drain() {
		points = 0;
		progress = 0;
	}

	public void fill( int max ) {
		points = Math.max( points, max );
		progress = 0;
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		bundle.put( POINTS, points );
		bundle.put( PROGRESS, progress );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		points = bundle.contains( POINTS ) ? bundle.getInt( POINTS ) : maxFor( 1 );
		progress = bundle.contains( PROGRESS ) ? bundle.getInt( PROGRESS ) : 0;
	}
}
