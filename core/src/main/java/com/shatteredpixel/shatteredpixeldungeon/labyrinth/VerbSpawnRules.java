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

import com.watabou.utils.Random;

//How many verb monsters a floor wants and where they may start. Pure: callers pass plain arrays.
public class VerbSpawnRules {

	static final int FIRST_DEPTH = 2;
	static final int LAST_DEPTH = 4;
	static final int MIN_WATER = 15;
	static final int WET_WATER = 60;
	static final int BEETLE_FIRST_DEPTH = 3;
	static final int MIN_FLOOR = 80;
	static final int BIG_FLOOR = 350;
	static final int PACK_DIST = 4;
	static final float TICK_CHANCE = 0.75f;
	static final int STAGED_TICK_DEPTH = 4;

	//Sewer Lampreys: none outside depths 2-4 or on a dry floor; 1 on depth 2; on 3-4 a second one on a very wet floor.
	public static int lampreysWanted( int depth, int waterCells ) {
		if (depth < FIRST_DEPTH || depth > LAST_DEPTH || waterCells < MIN_WATER) return 0;
		return depth > FIRST_DEPTH && waterCells >= WET_WATER ? 2 : 1;
	}

	//Ram Beetles: none outside depths 3-4 or on a tiny floor; 1 on depth 3; on depth 4 a second one on a big floor.
	public static int beetlesWanted( int depth, int floorCells ) {
		if (depth < BEETLE_FIRST_DEPTH || depth > LAST_DEPTH || floorCells < MIN_FLOOR) return 0;
		return depth > BEETLE_FIRST_DEPTH && floorCells >= BIG_FLOOR ? 2 : 1;
	}

	public static int toAdd( int wanted, int alive ) {
		return Math.max( 0, wanted - alive );
	}

	//A random water cell that can be walked on, holds nobody and is at least minDist (king-move steps) from
	//the avoided cell; -1 when none fits.
	public static int pickWaterCell( boolean[] water, boolean[] passable, boolean[] occupied, int avoid, int minDist,
			int width ) {
		boolean[] ok = new boolean[water.length];
		for (int cell = 0; cell < ok.length; cell++) {
			ok[cell] = water[cell] && passable[cell];
		}
		return pickCell( ok, occupied, avoid, minDist, width );
	}

	//A random cell flagged ok that holds nobody and is at least minDist from the avoided cell; -1 when none fits.
	public static int pickCell( boolean[] ok, boolean[] occupied, int avoid, int minDist, int width ) {
		int[] fits = new int[ok.length];
		int count = 0;
		for (int cell = 0; cell < ok.length; cell++) {
			if (!ok[cell] || occupied[cell]) continue;
			int dx = Math.abs( cell % width - avoid % width );
			int dy = Math.abs( cell / width - avoid / width );
			if (Math.max( dx, dy ) < minDist) continue;
			fits[count++] = cell;
		}
		return count == 0 ? -1 : fits[Random.Int( count )];
	}

	//Gnoll packs: gnolls sharing a room id (rooms[i] >= 0) form one pack; gnolls with no room (-1, a level without
	//rooms) pack with others within PACK_DIST (king-move steps), chained. Only groups of 2+ count.
	//Returns each pack's gnoll cells, in order of first member.
	public static int[][] packs( int[] gnollCells, int[] rooms, int width ) {
		if (gnollCells == null) return new int[0][];
		int n = gnollCells.length;
		int[] group = new int[n];
		for (int i = 0; i < n; i++) {
			group[i] = i;
		}
		for (int i = 0; i < n; i++) {
			for (int j = i + 1; j < n; j++) {
				boolean sameRoom = rooms != null && rooms[i] >= 0 && rooms[i] == rooms[j];
				boolean noRooms = ( rooms == null || ( rooms[i] < 0 && rooms[j] < 0 ) ) && near( gnollCells[i], gnollCells[j], width );
				if (sameRoom || noRooms) merge( group, i, j );
			}
		}
		java.util.ArrayList<int[]> out = new java.util.ArrayList<>();
		boolean[] done = new boolean[n];
		for (int i = 0; i < n; i++) {
			if (done[i]) continue;
			int[] members = new int[n];
			int count = 0;
			for (int j = i; j < n; j++) {
				if (!done[j] && find( group, j ) == find( group, i )) {
					members[count++] = gnollCells[j];
					done[j] = true;
				}
			}
			if (count >= 2) out.add( java.util.Arrays.copyOf( members, count ) );
		}
		return out.toArray( new int[out.size()][] );
	}

	private static boolean near( int a, int b, int width ) {
		int dx = Math.abs( a % width - b % width );
		int dy = Math.abs( a / width - b / width );
		return Math.max( dx, dy ) <= PACK_DIST;
	}

	private static int find( int[] group, int i ) {
		while (group[i] != i) i = group[i];
		return i;
	}

	private static void merge( int[] group, int i, int j ) {
		group[find( group, j )] = find( group, i );
	}

	//A character's first sewer run (boss never beaten) introduces the special monsters one floor at a time.
	public static boolean staged( boolean everCleared ) {
		return !everCleared;
	}

	//Snakes: not on floor 1 of a staged run, so the first floor is rats only.
	public static boolean snakesAllowed( int depth, boolean staged ) {
		return !( staged && depth == 1 );
	}

	//True when a mob that was just created should be turned into a rat.
	public static boolean swapSnakeForRat( boolean isSnake, int depth, boolean staged ) {
		return isSnake && !snakesAllowed( depth, staged );
	}

	//Ticks: in a staged run only from floor 4.
	public static boolean ticksAllowed( int depth, boolean staged ) {
		return !staged || depth >= STAGED_TICK_DEPTH;
	}

	//On the staged floor 4 every pack gets its tick.
	public static float tickChance( int depth, boolean staged ) {
		return staged && depth == STAGED_TICK_DEPTH ? 1f : TICK_CHANCE;
	}

	//True when the staged floor 4 has no gnoll pack and one must be added.
	public static boolean forcePack( int depth, boolean staged, int packsFound ) {
		return staged && depth == STAGED_TICK_DEPTH && packsFound == 0;
	}

	//Brand Ticks: none outside depths 2-4. Every pack (2+ gnolls in one room) gets one tick with a 75% chance.
	//Returns the gnoll cells of each pack that gets a tick; the tick is placed beside them.
	public static int[][] tickPacks( int depth, int[] gnollCells, int[] rooms, int width ) {
		return tickPacks( depth, gnollCells, rooms, width, false );
	}

	//Same, for a staged run: no ticks before floor 4, and on floor 4 every pack gets one.
	public static int[][] tickPacks( int depth, int[] gnollCells, int[] rooms, int width, boolean staged ) {
		if (depth < FIRST_DEPTH || depth > LAST_DEPTH || !ticksAllowed( depth, staged )) return new int[0][];
		float chance = tickChance( depth, staged );
		java.util.ArrayList<int[]> chosen = new java.util.ArrayList<>();
		for (int[] pack : packs( gnollCells, rooms, width )) {
			if (Random.Float() < chance) chosen.add( pack );
		}
		return chosen.toArray( new int[chosen.size()][] );
	}

	//The cells flagged in both arrays.
	public static boolean[] both( boolean[] a, boolean[] b ) {
		boolean[] out = new boolean[a.length];
		for (int i = 0; i < out.length; i++) {
			out[i] = a[i] && b[i];
		}
		return out;
	}

	//A random free ok cell within maxDist (king-move steps) of any anchor and at least minDist from the avoided
	//cell; -1 when none fits.
	public static int pickCellNear( boolean[] ok, boolean[] occupied, int[] anchors, int maxDist, int avoid,
			int minDist, int width ) {
		boolean[] near = new boolean[ok.length];
		for (int anchor : anchors) {
			for (int cell = 0; cell < near.length; cell++) {
				int dx = Math.abs( cell % width - anchor % width );
				int dy = Math.abs( cell / width - anchor / width );
				if (Math.max( dx, dy ) <= maxDist) near[cell] = true;
			}
		}
		for (int cell = 0; cell < near.length; cell++) {
			near[cell] = near[cell] && ok[cell];
		}
		return pickCell( near, occupied, avoid, minDist, width );
	}
}
