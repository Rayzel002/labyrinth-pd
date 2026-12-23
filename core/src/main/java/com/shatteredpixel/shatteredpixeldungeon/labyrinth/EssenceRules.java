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

//Pure essence rules over primitives: slots, drop chances, fading. No engine calls.
public class EssenceRules {

	public static final int MAX_SLOTS = 5;
	//The hero level that opens each slot, in order.
	private static final int[] SLOT_LEVELS = { 1, 3, 6, 10, 15 };
	//Turns a dropped essence lies on the floor before it fades.
	public static final int FADE_TURNS = 300;

	//The expiry of an essence that never fades (the beasts' aspects).
	public static final int NEVER = Integer.MAX_VALUE;

	//Drop chances for every non-boss source: the first kill of a source, then every repeat kill. Bosses always drop.
	public static final float FIRST_CHANCE = 0.50f;
	public static final float REPEAT_CHANCE = 0.08f;
	public static final float BOSS_CHANCE = 1f;

	//One slot at the start, then more at levels 3, 6, 10 and 15, five at most.
	public static int slotsFor( int heroLevel ) {
		int slots = 0;
		for (int level : SLOT_LEVELS) {
			if (heroLevel >= level) slots++;
		}
		return Math.max( 1, Math.min( MAX_SLOTS, slots ) );
	}

	//The hero level at which slot index (0-based) opens.
	public static int levelForSlot( int index ) {
		return SLOT_LEVELS[index];
	}

	public static float dropChance( EssenceSource source, boolean firstKill ) {
		return firstKill ? source.firstChance : source.normalChance;
	}

	//False for a Swarm clone: Swarm.split() gives clones EXP 0, originals keep their EXP.
	//Re-check this whenever Shattered's Swarm changes.
	public static boolean rolls( boolean isSwarm, int exp ) {
		return !(isSwarm && exp == 0);
	}

	public static int expiresAt( int clock ) {
		return clock + FADE_TURNS;
	}

	public static boolean isExpired( int clock, int expiresAt ) {
		return clock >= expiresAt;
	}

	public static int turnsLeft( int clock, int expiresAt ) {
		return Math.max( 0, expiresAt - clock );
	}
}
