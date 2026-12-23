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

//Pure rules for regions (five floors each) and when their monsters come back.
public class RegionRules {

	public static final int FLOORS_PER_REGION = 5;
	public static final int FLOOR_ONE_MOBS = 8;

	public static int regionOf( int depth ) {
		return depth <= 0 ? -1 : ( depth - 1 ) / FLOORS_PER_REGION;
	}

	public static int[] floorsOf( int region ) {
		int[] floors = new int[FLOORS_PER_REGION];
		for (int i = 0; i < FLOORS_PER_REGION; i++) {
			floors[i] = region * FLOORS_PER_REGION + i + 1;
		}
		return floors;
	}

	public static boolean isBossDepth( int depth ) {
		return depth > 0 && depth % FLOORS_PER_REGION == 0;
	}

	//True on the first arrival of a later dive; a stamp of 0 means never visited.
	public static boolean needsRefill( int stamp, int dive, boolean boss ) {
		return !boss && stamp > 0 && stamp < dive;
	}

	//Floor 1 spawns 8 mobs at creation (RegularLevel), the others use their mob limit.
	public static int refillTarget( int depth, int mobLimit ) {
		return depth == 1 ? FLOOR_ONE_MOBS : mobLimit;
	}

	//The highest region built so far; this sewers-only build has just region 0.
	public static final int LAST_OPEN_REGION = 0;

	private static final long CYCLE_STEP = 0x9E3779B97F4A7C15L;

	//Cycle 0 keeps Shattered's own seed; each later cycle shifts it the same way every time.
	public static long cycleSeed( long base, int cycle ) {
		return cycle == 0 ? base : base + cycle * CYCLE_STEP;
	}

	//True when the last floor's normal exit has nowhere further to go, so it leads home.
	//Gold piles on the floor exist only in a region's first layout; monsters keep dropping gold.
	public static boolean goldPilesAllowed( int cycle ) {
		return cycle <= 0;
	}

	public static boolean exitLeadsHome( int region ) {
		return exitLeadsHome( region, LAST_OPEN_REGION );
	}

	//Every region up to the last open one ends in a way home; later ones are not built yet.
	public static boolean exitLeadsHome( int region, int lastOpen ) {
		return region >= 0 && region <= lastOpen;
	}

	//The sewers are always open; any other region needs the one before it beaten and to be built.
	public static boolean unlocked( int region, boolean previousEverCleared, int lastOpen ) {
		if (region == 0) return true;
		return region > 0 && region <= lastOpen && previousEverCleared;
	}

	//The regions the town gate can lead to, in order. everCleared[r] says region r's boss was beaten.
	public static int[] unlockedRegions( boolean[] everCleared, int lastOpen ) {
		java.util.ArrayList<Integer> found = new java.util.ArrayList<>();
		int regions = everCleared == null ? 1 : everCleared.length;
		for (int r = 0; r < regions; r++) {
			if (unlocked( r, r > 0 && everCleared[r - 1], lastOpen )) found.add( r );
		}
		int[] out = new int[found.size()];
		for (int i = 0; i < out.length; i++) out[i] = found.get( i );
		return out;
	}

	public static int firstFloor( int region ) {
		return region * FLOORS_PER_REGION + 1;
	}
}
