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

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class PortalSiteTest {

	private static final int W = 12;
	private static final int H = 10;

	//Rows of '#' (wall) and '.' (open floor). Everything else is neither.
	private static boolean[] grid( String[] rows, char kind ) {
		boolean[] out = new boolean[W * H];
		for (int y = 0; y < rows.length; y++) {
			for (int x = 0; x < W; x++) {
				out[y * W + x] = rows[y].charAt( x ) == kind;
			}
		}
		return out;
	}

	private static int cell( int x, int y ) {
		return y * W + x;
	}

	@Test
	void picksAWallPairTwoToThreeTilesFromTheDeathCell() {
		String[] rows = {
				"############",
				"............",
				"............",
				"............",
				"............",
				"............",
				"............",
				"............",
				"............",
				"............" };
		int left = PortalSite.choose( grid( rows, '#' ), grid( rows, '.' ), new boolean[W * H], W, cell( 6, 3 ) );
		//the top row is 3 rows up; the leftmost pair still within 3 columns is x = 2..3
		assertEquals( cell( 2, 0 ), left );
	}

	@Test
	void prefersARangedPairOverACloserOne() {
		String[] rows = {
				"............",
				"............",
				"............",
				"...##.......",
				"............",
				"............",
				"............",
				"............",
				"............",
				"............" };
		boolean[] wall = grid( rows, '#' );
		boolean[] open = grid( rows, '.' );
		//a second pair on the right, 3 columns from the death cell
		wall[cell( 8, 3 )] = wall[cell( 9, 3 )] = true;
		open[cell( 8, 3 )] = open[cell( 9, 3 )] = false;
		//the first pair touches the death cell (too close), the second is in range
		assertEquals( cell( 8, 3 ), PortalSite.choose( wall, open, new boolean[W * H], W, cell( 5, 3 ) ) );
		//from far on the left the first pair is the one in range
		assertEquals( cell( 3, 3 ), PortalSite.choose( wall, open, new boolean[W * H], W, cell( 1, 3 ) ) );
	}

	@Test
	void fallsBackToTheNearestPairWhenNoneIsInRange() {
		String[] rows = {
				"............",
				"............",
				"............",
				"............",
				"............",
				"............",
				"............",
				"............",
				"............",
				"............" };
		boolean[] wall = grid( rows, '#' );
		boolean[] open = grid( rows, '.' );
		//only far pairs: one 6 tiles away, one 9 tiles away
		for (int x : new int[]{ 8, 9, 0, 1 }) {
			wall[cell( x, 2 )] = true;
			open[cell( x, 2 )] = false;
		}
		assertEquals( cell( 0, 2 ), PortalSite.choose( wall, open, new boolean[W * H], W, cell( 3, 6 ) ) );
	}

	@Test
	void fallsBackToACloserPairWhenOnlyAdjacentOnesExist() {
		String[] rows = {
				"............",
				"............",
				"............",
				"............",
				"............",
				"............",
				"............",
				"............",
				"............",
				"............" };
		boolean[] wall = grid( rows, '#' );
		boolean[] open = grid( rows, '.' );
		wall[cell( 4, 3 )] = wall[cell( 5, 3 )] = true;
		open[cell( 4, 3 )] = open[cell( 5, 3 )] = false;
		assertEquals( cell( 4, 3 ), PortalSite.choose( wall, open, new boolean[W * H], W, cell( 4, 4 ) ) );
	}

	@Test
	void needsOpenFloorBelowBothCells() {
		boolean[] wall = new boolean[W * H];
		boolean[] open = new boolean[W * H];
		wall[cell( 4, 3 )] = wall[cell( 5, 3 )] = true;
		open[cell( 4, 4 )] = true; //only one cell has floor below
		assertEquals( -1, PortalSite.choose( wall, open, new boolean[W * H], W, cell( 4, 6 ) ) );
		open[cell( 5, 4 )] = true;
		assertEquals( cell( 4, 3 ), PortalSite.choose( wall, open, new boolean[W * H], W, cell( 4, 6 ) ) );
	}

	@Test
	void bothCellsMustBeWall() {
		boolean[] wall = new boolean[W * H];
		boolean[] open = new boolean[W * H];
		wall[cell( 4, 3 )] = true;
		open[cell( 4, 4 )] = open[cell( 5, 4 )] = true;
		assertEquals( -1, PortalSite.choose( wall, open, new boolean[W * H], W, cell( 4, 6 ) ) );
	}

	@Test
	void doesNotWrapAcrossTheEndOfARow() {
		boolean[] wall = new boolean[W * H];
		boolean[] open = new boolean[W * H];
		//last cell of row 3 and first cell of row 4 are neighbours in the array only
		wall[cell( W - 1, 3 )] = wall[cell( 0, 4 )] = true;
		open[cell( W - 1, 4 )] = open[cell( 0, 5 )] = true;
		assertEquals( -1, PortalSite.choose( wall, open, new boolean[W * H], W, cell( 5, 6 ) ) );
	}

	@Test
	void doesNotReadPastTheBottomRow() {
		boolean[] wall = new boolean[W * H];
		boolean[] open = new boolean[W * H];
		wall[cell( 4, H - 1 )] = wall[cell( 5, H - 1 )] = true;
		assertEquals( -1, PortalSite.choose( wall, open, new boolean[W * H], W, cell( 4, 5 ) ) );
	}

	@Test
	void returnsMinusOneWhenThereAreNoWalls() {
		assertEquals( -1, PortalSite.choose( new boolean[W * H], new boolean[W * H], new boolean[W * H], W, 0 ) );
	}

	@Test
	void tiesGoToTheLowestCell() {
		boolean[] wall = new boolean[W * H];
		boolean[] open = new boolean[W * H];
		for (int x : new int[]{ 1, 2, 8, 9 }) {
			wall[cell( x, 3 )] = true;
			open[cell( x, 4 )] = true;
		}
		assertEquals( cell( 1, 3 ), PortalSite.choose( wall, open, new boolean[W * H], W, cell( 5, 3 ) ) );
	}

	@Test
	void skipsPairsThatOverlapAnotherTilemap() {
		boolean[] wall = new boolean[W * H];
		boolean[] open = new boolean[W * H];
		boolean[] blocked = new boolean[W * H];
		for (int x : new int[]{ 1, 2, 8, 9 }) {
			wall[cell( x, 3 )] = true;
			open[cell( x, 4 )] = true;
		}
		blocked[cell( 2, 3 )] = true;
		assertEquals( cell( 8, 3 ), PortalSite.choose( wall, open, blocked, W, cell( 5, 3 ) ) );
		blocked[cell( 9, 3 )] = true;
		assertEquals( -1, PortalSite.choose( wall, open, blocked, W, cell( 5, 3 ) ) );
	}

	@Test
	void roomStopsAtDoors() {
		String[] rows = {
				"############",
				"#..........#",
				"######+#####",
				"#..........#",
				"############" };
		boolean[] open = grid( rows, '.' );
		boolean[] door = grid( rows, '+' );
		for (int i = 0; i < open.length; i++) open[i] = open[i] || door[i];

		boolean[] room = PortalSite.room( open, door, W, cell( 2, 1 ) );

		assertEquals( true, room[cell( 2, 1 )] );
		assertEquals( true, room[cell( 10, 1 )] );
		assertEquals( false, room[cell( 6, 2 )] );
		assertEquals( false, room[cell( 3, 3 )] );
	}

	@Test
	void quarryPortalStaysInTheBeastsRoom() {
		String[] rows = {
				"############",
				"#..........#",
				"#..........#",
				"#..........#",
				"#####+######",
				"#..........#",
				"#..........#",
				"#..........#",
				"#..........#",
				"############" };
		boolean[] wall = grid( rows, '#' );
		boolean[] open = grid( rows, '.' );
		boolean[] door = grid( rows, '+' );
		for (int i = 0; i < open.length; i++) open[i] = open[i] || door[i];
		int death = cell( 5, 7 );

		int unfiltered = PortalSite.choose( wall, open, new boolean[W * H], W, death );
		boolean[] room = PortalSite.room( open, door, W, cell( 5, 1 ) );
		boolean[] inRoom = new boolean[W * H];
		for (int i = 0; i < inRoom.length; i++) inRoom[i] = open[i] && room[i];
		int filtered = PortalSite.choose( wall, inRoom, new boolean[W * H], W, death );

		assertEquals( 4, unfiltered / W );
		assertEquals( 0, filtered / W );
	}
}
