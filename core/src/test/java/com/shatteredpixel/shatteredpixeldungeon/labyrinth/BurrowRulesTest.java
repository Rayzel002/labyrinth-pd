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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;

import org.junit.jupiter.api.Test;

class BurrowRulesTest {

	private static final int W = 7;
	private static final int H = 5;
	private static final int HERO = 2 + 2 * W;
	private static final int WALL_EAST = HERO + 1;
	private static final int BEHIND = HERO + 2;

	//A 7x5 map of solid wall with the hero's cell and the cell behind the east wall open.
	private static int[] map( int wallTerrain, int behindTerrain ) {
		int[] map = new int[W * H];
		java.util.Arrays.fill( map, Terrain.WALL );
		map[HERO] = Terrain.EMPTY;
		map[WALL_EAST] = wallTerrain;
		map[BEHIND] = behindTerrain;
		return map;
	}

	//A 5x5 room (cells 1-3 inside) with one perimeter cell of the given terrain at the top.
	private static int[] room( int topMiddle ) {
		int[] map = new int[25];
		java.util.Arrays.fill( map, Terrain.EMPTY );
		for (int i = 0; i < 5; i++) {
			map[i] = Terrain.WALL;
			map[20 + i] = Terrain.WALL;
			map[i * 5] = Terrain.WALL;
			map[i * 5 + 4] = Terrain.WALL;
		}
		map[2] = topMiddle;
		return map;
	}

	@Test
	void lockedDoorSeals() {
		assertTrue( BurrowRules.sealedRoom( room( Terrain.LOCKED_DOOR ), 5, 0, 0, 4, 4 ) );
	}

	@Test
	void crystalDoorSeals() {
		assertTrue( BurrowRules.sealedRoom( room( Terrain.CRYSTAL_DOOR ), 5, 0, 0, 4, 4 ) );
	}

	@Test
	void crystalDoorInsideSeals() {
		int[] map = room( Terrain.DOOR );
		map[12] = Terrain.CRYSTAL_DOOR;
		assertTrue( BurrowRules.sealedRoom( map, 5, 0, 0, 4, 4 ) );
	}

	@Test
	void lockedDoorInsideDoesNotSeal() {
		int[] map = room( Terrain.DOOR );
		map[12] = Terrain.LOCKED_DOOR;
		assertFalse( BurrowRules.sealedRoom( map, 5, 0, 0, 4, 4 ) );
	}

	@Test
	void plainDoorOpen() {
		assertFalse( BurrowRules.sealedRoom( room( Terrain.DOOR ), 5, 0, 0, 4, 4 ) );
	}

	@Test
	void openedVaultOpen() {
		assertFalse( BurrowRules.sealedRoom( room( Terrain.OPEN_DOOR ), 5, 0, 0, 4, 4 ) );
	}

	@Test
	void needsWallThenOpen() {
		assertEquals( BEHIND, BurrowRules.exit( HERO, WALL_EAST, W, map( Terrain.WALL, Terrain.EMPTY ) ) );
		assertEquals( BEHIND, BurrowRules.exit( HERO, WALL_EAST, W, map( Terrain.WALL_DECO, Terrain.GRASS ) ) );
		assertEquals( -1, BurrowRules.exit( HERO, WALL_EAST, W, map( Terrain.WALL, Terrain.WALL ) ), "solid behind" );
		assertEquals( -1, BurrowRules.exit( HERO, WALL_EAST, W, map( Terrain.EMPTY, Terrain.EMPTY ) ), "no wall" );
	}

	//Shattered draws a wall's top raised over the cell behind it, so a tap on the wall often lands on that cell.
	@Test
	void tappingTheFloorBehindTheWallAlsoBurrows() {
		assertEquals( BEHIND, BurrowRules.exit( HERO, BEHIND, W, map( Terrain.WALL, Terrain.EMPTY ) ), "east, far tap" );
		//7x7, hero in the middle (row 3), so two cells north (row 1) is still inside the map
		int[] north = new int[W * 7];
		java.util.Arrays.fill( north, Terrain.WALL );
		int mid = 3 + 3 * W;
		north[mid] = Terrain.EMPTY;
		north[mid - 2 * W] = Terrain.EMPTY;
		assertEquals( mid - 2 * W, BurrowRules.exit( mid, mid - 2 * W, W, north ), "north, far tap" );
		assertEquals( -1, BurrowRules.exit( HERO, BEHIND, W, map( Terrain.EMPTY, Terrain.EMPTY ) ), "no wall between" );
		assertEquals( -1, BurrowRules.exit( HERO, BEHIND, W, map( Terrain.DOOR, Terrain.EMPTY ) ), "door between" );
		int[] diag = map( Terrain.WALL, Terrain.EMPTY );
		diag[HERO + 1 + W] = Terrain.WALL;
		diag[HERO + 2 + 2 * W] = Terrain.EMPTY;
		assertEquals( -1, BurrowRules.exit( HERO, HERO + 2 + 2 * W, W, diag ), "diagonal far tap" );
	}

	@Test
	void goesStraightThroughNotAround() {
		int[] map = map( Terrain.WALL, Terrain.EMPTY );
		int diagonal = HERO + 1 + W;
		map[diagonal] = Terrain.WALL;
		map[diagonal + W + 1] = Terrain.EMPTY;
		assertEquals( -1, BurrowRules.exit( HERO, diagonal, W, map ), "diagonals are refused" );
		assertEquals( -1, BurrowRules.exit( HERO, HERO + 3, W, map ), "not next to the hero" );
		assertEquals( -1, BurrowRules.exit( HERO, HERO, W, map ), "its own cell" );
	}

	@Test
	void refusesLevelEdge() {
		int[] map = map( Terrain.WALL, Terrain.EMPTY );
		int edgeHero = 1 + 2 * W;
		int edgeWall = 2 * W;
		map[edgeHero] = Terrain.EMPTY;
		map[edgeWall] = Terrain.WALL;
		assertEquals( -1, BurrowRules.exit( edgeHero, edgeWall, W, map ), "wall in the left column" );
		int topHero = 3 + W;
		map[topHero] = Terrain.EMPTY;
		assertEquals( -1, BurrowRules.exit( topHero, 3, W, map ), "wall in the top row" );
		int[] open = map( Terrain.WALL, Terrain.EMPTY );
		int lastCol = W - 2 + 2 * W;
		open[lastCol] = Terrain.EMPTY;
		open[lastCol + 1] = Terrain.WALL;
		open[lastCol + 2] = Terrain.EMPTY;
		assertEquals( -1, BurrowRules.exit( lastCol, lastCol + 1, W, open ), "wall in the right column" );
	}

	@Test
	void refusesExitOnTheEdge() {
		int[] map = map( Terrain.WALL, Terrain.WALL );
		int hero = 3 + 2 * W;
		map[hero] = Terrain.EMPTY;
		map[hero + W] = Terrain.WALL;
		map[hero + 2 * W] = Terrain.EMPTY;
		assertEquals( -1, BurrowRules.exit( hero, hero + W, W, map ), "the cell behind is in the bottom row" );
	}

	@Test
	void refusesDoorAndUnbreakable() {
		int[] solids = { Terrain.DOOR, Terrain.LOCKED_DOOR, Terrain.SECRET_DOOR, Terrain.CRYSTAL_DOOR,
				Terrain.BARRICADE, Terrain.BOOKSHELF, Terrain.STATUE, Terrain.CUSTOM_DECO, Terrain.MINE_CRYSTAL,
				Terrain.MINE_BOULDER, Terrain.LOCKED_EXIT, Terrain.ALCHEMY };
		for (int terrain : solids) {
			assertEquals( -1, BurrowRules.exit( HERO, WALL_EAST, W, map( terrain, Terrain.EMPTY ) ), "terrain " + terrain );
		}
	}

	@Test
	void refusesHazardousExit() {
		assertEquals( -1, BurrowRules.exit( HERO, WALL_EAST, W, map( Terrain.WALL, Terrain.CHASM ) ) );
		assertEquals( -1, BurrowRules.exit( HERO, WALL_EAST, W, map( Terrain.WALL, Terrain.TRAP ) ) );
		assertEquals( -1, BurrowRules.exit( HERO, WALL_EAST, W, map( Terrain.WALL, Terrain.WELL ) ) );
		assertEquals( BEHIND, BurrowRules.exit( HERO, WALL_EAST, W, map( Terrain.WALL, Terrain.WATER ) ) );
	}

	@Test
	void takesHalfATurn() {
		assertEquals( 0.5f, BurrowRules.TIME );
	}

	@Test
	void badInputIsRefused() {
		assertEquals( -1, BurrowRules.exit( HERO, WALL_EAST, W, null ) );
		assertEquals( -1, BurrowRules.exit( -1, WALL_EAST, W, map( Terrain.WALL, Terrain.EMPTY ) ) );
		assertEquals( -1, BurrowRules.exit( HERO, 999, W, map( Terrain.WALL, Terrain.EMPTY ) ) );
	}
}
