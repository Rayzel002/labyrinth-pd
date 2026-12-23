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

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.watabou.utils.Random;

import org.junit.jupiter.api.Test;

class VerbSpawnRulesTest {

	private static final int WIDTH = 10;
	private static final int LENGTH = 100;

	@Test
	void lampreyOnlyOnDepthsTwoToFour() {
		for (int depth : new int[]{ -1, 0, 1, 5, 6, 26 }) {
			assertEquals( 0, VerbSpawnRules.lampreysWanted( depth, 200 ), "depth " + depth );
		}
		assertEquals( 1, VerbSpawnRules.lampreysWanted( 2, 30 ) );
		assertEquals( 1, VerbSpawnRules.lampreysWanted( 3, 30 ) );
		assertEquals( 1, VerbSpawnRules.lampreysWanted( 4, 30 ) );
	}

	@Test
	void noLampreyBelowFifteenWater() {
		assertEquals( 0, VerbSpawnRules.lampreysWanted( 2, 14 ) );
		assertEquals( 0, VerbSpawnRules.lampreysWanted( 3, 0 ) );
		assertEquals( 1, VerbSpawnRules.lampreysWanted( 2, 15 ) );
	}

	@Test
	void secondLampreyDeepWithSixtyWater() {
		assertEquals( 1, VerbSpawnRules.lampreysWanted( 3, 59 ) );
		assertEquals( 2, VerbSpawnRules.lampreysWanted( 3, 60 ) );
		assertEquals( 2, VerbSpawnRules.lampreysWanted( 4, 120 ) );
		assertEquals( 1, VerbSpawnRules.lampreysWanted( 2, 120 ) );
	}

	@Test
	void toAddNeverNegative() {
		assertEquals( 2, VerbSpawnRules.toAdd( 2, 0 ) );
		assertEquals( 1, VerbSpawnRules.toAdd( 2, 1 ) );
		assertEquals( 0, VerbSpawnRules.toAdd( 1, 3 ) );
		assertEquals( 0, VerbSpawnRules.toAdd( 0, 0 ) );
	}

	@Test
	void pickedCellIsWaterPassableFreeAndFar() {
		boolean[] water = new boolean[LENGTH];
		boolean[] passable = new boolean[LENGTH];
		boolean[] occupied = new boolean[LENGTH];
		for (int i = 0; i < LENGTH; i++) {
			water[i] = i % 3 == 0;
			passable[i] = i % 4 != 0;
			occupied[i] = i % 5 == 0;
		}
		int avoid = 55;
		for (long seed = 0; seed < 200; seed++) {
			Random.pushGenerator( seed );
			int cell;
			try {
				cell = VerbSpawnRules.pickWaterCell( water, passable, occupied, avoid, 3, WIDTH );
			} finally {
				Random.popGenerator();
			}
			assertTrue( cell >= 0, "seed " + seed );
			assertTrue( water[cell] && passable[cell] && !occupied[cell], "cell " + cell );
			int dx = Math.abs( cell % WIDTH - avoid % WIDTH );
			int dy = Math.abs( cell / WIDTH - avoid / WIDTH );
			assertTrue( Math.max( dx, dy ) >= 3, "cell " + cell + " too close" );
		}
	}

	@Test
	void sameSeedPicksTheSameCell() {
		boolean[] all = new boolean[LENGTH];
		java.util.Arrays.fill( all, true );
		boolean[] none = new boolean[LENGTH];
		Random.pushGenerator( 5 );
		int first = VerbSpawnRules.pickWaterCell( all, all, none, 0, 2, WIDTH );
		Random.popGenerator();
		Random.pushGenerator( 5 );
		int second = VerbSpawnRules.pickWaterCell( all, all, none, 0, 2, WIDTH );
		Random.popGenerator();
		assertEquals( first, second );
	}

	@Test
	void minusOneWhenNoCellFits() {
		boolean[] water = new boolean[LENGTH];
		boolean[] all = new boolean[LENGTH];
		java.util.Arrays.fill( all, true );
		assertEquals( -1, VerbSpawnRules.pickWaterCell( water, all, new boolean[LENGTH], 0, 1, WIDTH ) );
		//water everywhere but every cell is within the avoid radius
		assertEquals( -1, VerbSpawnRules.pickWaterCell( all, all, new boolean[LENGTH], 55, 20, WIDTH ) );
		//water everywhere but every cell is occupied
		assertEquals( -1, VerbSpawnRules.pickWaterCell( all, all, all, 0, 1, WIDTH ) );
	}

	@Test
	void beetlesOnlyOnDepthsThreeAndFour() {
		for (int depth : new int[]{ -1, 0, 1, 2, 5, 6, 26 }) {
			assertEquals( 0, VerbSpawnRules.beetlesWanted( depth, 600 ), "depth " + depth );
		}
		assertEquals( 1, VerbSpawnRules.beetlesWanted( 3, 600 ) );
		assertEquals( 1, VerbSpawnRules.beetlesWanted( 3, 200 ) );
	}

	@Test
	void secondBeetleOnlyOnABigDepthFourFloor() {
		assertEquals( 1, VerbSpawnRules.beetlesWanted( 4, 349 ) );
		assertEquals( 2, VerbSpawnRules.beetlesWanted( 4, 350 ) );
		assertEquals( 1, VerbSpawnRules.beetlesWanted( 3, 900 ) );
	}

	@Test
	void noBeetleOnATinyFloor() {
		assertEquals( 0, VerbSpawnRules.beetlesWanted( 3, 79 ) );
		assertEquals( 1, VerbSpawnRules.beetlesWanted( 3, 80 ) );
		assertEquals( 0, VerbSpawnRules.beetlesWanted( 4, 0 ) );
	}

	@Test
	void pickCellAnyKindOfFloor() {
		boolean[] ok = new boolean[LENGTH];
		boolean[] occupied = new boolean[LENGTH];
		for (int i = 0; i < LENGTH; i++) {
			ok[i] = i % 2 == 0;
			occupied[i] = i % 10 == 0;
		}
		for (long seed = 0; seed < 100; seed++) {
			Random.pushGenerator( seed );
			int cell;
			try {
				cell = VerbSpawnRules.pickCell( ok, occupied, 55, 4, WIDTH );
			} finally {
				Random.popGenerator();
			}
			assertTrue( cell >= 0 && ok[cell] && !occupied[cell], "seed " + seed );
			int dx = Math.abs( cell % WIDTH - 55 % WIDTH );
			int dy = Math.abs( cell / WIDTH - 55 / WIDTH );
			assertTrue( Math.max( dx, dy ) >= 4, "cell " + cell );
		}
		assertEquals( -1, VerbSpawnRules.pickCell( new boolean[LENGTH], occupied, 0, 1, WIDTH ) );
	}

	private static int[][] ticks( int depth, int[] gnolls, int[] rooms, long seed ) {
		Random.pushGenerator( seed );
		try {
			return VerbSpawnRules.tickPacks( depth, gnolls, rooms, WIDTH );
		} finally {
			Random.popGenerator();
		}
	}

	@Test
	void packsGroupByRoom() {
		//cells 11,12 in room 5; 55 alone in room 7; 91,92,93 in room 9
		int[][] packs = VerbSpawnRules.packs( new int[]{ 11, 12, 55, 91, 92, 93 }, new int[]{ 5, 5, 7, 9, 9, 9 }, WIDTH );
		assertEquals( 2, packs.length );
		assertArrayEquals( new int[]{ 11, 12 }, packs[0] );
		assertArrayEquals( new int[]{ 91, 92, 93 }, packs[1] );
	}

	@Test
	void closeGnollsInDifferentRoomsAreNotAPack() {
		assertEquals( 0, VerbSpawnRules.packs( new int[]{ 11, 12 }, new int[]{ 1, 2 }, WIDTH ).length );
	}

	@Test
	void roomlessGnollsFallBackToDistance() {
		assertEquals( 1, VerbSpawnRules.packs( new int[]{ 11, 14 }, new int[]{ -1, -1 }, WIDTH ).length );
		assertEquals( 1, VerbSpawnRules.packs( new int[]{ 11, 14 }, null, WIDTH ).length );
		assertEquals( 0, VerbSpawnRules.packs( new int[]{ 11, 16 }, new int[]{ -1, -1 }, WIDTH ).length );
		assertEquals( 0, VerbSpawnRules.packs( new int[]{ 11 }, new int[]{ -1 }, WIDTH ).length );
		assertEquals( 0, VerbSpawnRules.packs( new int[0], new int[0], WIDTH ).length );
		assertEquals( 0, VerbSpawnRules.packs( null, null, WIDTH ).length );
		//a roomed gnoll never packs with a roomless one
		assertEquals( 0, VerbSpawnRules.packs( new int[]{ 11, 12 }, new int[]{ 3, -1 }, WIDTH ).length );
	}

	@Test
	void noTickWithoutAPack() {
		for (long seed = 0; seed < 100; seed++) {
			assertEquals( 0, ticks( 3, new int[]{ 11 }, new int[]{ 1 }, seed ).length, "lone gnoll, seed " + seed );
			assertEquals( 0, ticks( 3, new int[]{ 11, 12 }, new int[]{ 1, 2 }, seed ).length, "split rooms, seed " + seed );
		}
	}

	@Test
	void onlyDepthsTwoToFour() {
		for (long seed = 0; seed < 50; seed++) {
			for (int depth : new int[]{ -1, 0, 1, 5, 26 }) {
				assertEquals( 0, ticks( depth, new int[]{ 11, 12, 13 }, new int[]{ 1, 1, 1 }, seed ).length, "depth " + depth );
			}
		}
		assertTrue( ticks( 2, new int[]{ 11, 12 }, new int[]{ 1, 1 }, 1 ).length <= 1 );
	}

	@Test
	void atMostOnePerPackAndSeventyFivePercent() {
		int[] gnolls = new int[]{ 11, 12, 51, 52, 53 };
		int[] rooms = new int[]{ 1, 1, 2, 2, 2 };
		int onePack = 0;
		int twoPackTotal = 0;
		for (long seed = 0; seed < 1000; seed++) {
			int[][] chosen = ticks( 3, gnolls, rooms, seed );
			assertTrue( chosen.length <= 2, "seed " + seed );
			twoPackTotal += chosen.length;
			onePack += ticks( 3, new int[]{ 11, 12 }, new int[]{ 1, 1 }, seed ).length;
		}
		assertTrue( onePack > 700 && onePack < 800, "one pack spawned=" + onePack );
		assertTrue( twoPackTotal > 1400 && twoPackTotal < 1600, "two packs spawned=" + twoPackTotal );
		assertEquals( ticks( 3, gnolls, rooms, 7 ).length, ticks( 3, gnolls, rooms, 7 ).length );
	}

	@Test
	void chosenPackCarriesItsGnollCells() {
		for (long seed = 0; seed < 50; seed++) {
			for (int[] pack : ticks( 3, new int[]{ 11, 12, 51 }, new int[]{ 1, 1, 2 }, seed )) {
				assertArrayEquals( new int[]{ 11, 12 }, pack );
			}
		}
	}

	@Test
	void pickCellNearWithinRange() {
		boolean[] ok = new boolean[LENGTH];
		java.util.Arrays.fill( ok, true );
		int[] anchors = { 11 };
		for (long seed = 0; seed < 100; seed++) {
			Random.pushGenerator( seed );
			int cell;
			try {
				cell = VerbSpawnRules.pickCellNear( ok, new boolean[LENGTH], anchors, 3, 99, 2, WIDTH );
			} finally {
				Random.popGenerator();
			}
			assertTrue( cell >= 0, "seed " + seed );
			assertTrue( Math.max( Math.abs( cell % WIDTH - 1 ), Math.abs( cell / WIDTH - 1 ) ) <= 3, "cell " + cell );
			assertTrue( Math.max( Math.abs( cell % WIDTH - 9 ), Math.abs( cell / WIDTH - 9 ) ) >= 2, "cell " + cell );
		}
	}

	@Test
	void minusOneWhenNoCellNear() {
		boolean[] ok = new boolean[LENGTH];
		java.util.Arrays.fill( ok, true );
		assertEquals( -1, VerbSpawnRules.pickCellNear( ok, new boolean[LENGTH], new int[]{ 0 }, 1, 1, 8, WIDTH ) );
		assertEquals( -1, VerbSpawnRules.pickCellNear( ok, new boolean[LENGTH], new int[0], 3, 99, 2, WIDTH ) );
	}

	@Test
	void stagedOnlyUntilFirstClear() {
		assertTrue( VerbSpawnRules.staged( false ) );
		assertFalse( VerbSpawnRules.staged( true ) );
	}

	@Test
	void snakesBannedOnFloorOneOfStagedRun() {
		assertFalse( VerbSpawnRules.snakesAllowed( 1, true ) );
		assertTrue( VerbSpawnRules.snakesAllowed( 2, true ) );
		assertTrue( VerbSpawnRules.snakesAllowed( 1, false ) );
	}

	@Test
	void ticksHeldBackUntilFloorFourOfStagedRun() {
		assertFalse( VerbSpawnRules.ticksAllowed( 2, true ) );
		assertFalse( VerbSpawnRules.ticksAllowed( 3, true ) );
		assertTrue( VerbSpawnRules.ticksAllowed( 4, true ) );
		assertTrue( VerbSpawnRules.ticksAllowed( 2, false ) );
	}

	@Test
	void tickChanceIsCertainOnStagedFloorFour() {
		assertEquals( 1f, VerbSpawnRules.tickChance( 4, true ) );
		assertEquals( VerbSpawnRules.TICK_CHANCE, VerbSpawnRules.tickChance( 3, true ) );
		assertEquals( VerbSpawnRules.TICK_CHANCE, VerbSpawnRules.tickChance( 4, false ) );
	}

	@Test
	void packForcedOnlyOnStagedFloorFourWithNoPack() {
		assertTrue( VerbSpawnRules.forcePack( 4, true, 0 ) );
		assertFalse( VerbSpawnRules.forcePack( 4, true, 1 ) );
		assertFalse( VerbSpawnRules.forcePack( 3, true, 0 ) );
		assertFalse( VerbSpawnRules.forcePack( 4, false, 0 ) );
	}

	@Test
	void stagedTickPacksGiveNoTicksOnFloorTwoAndOneOnFloorFour() {
		int[] cells = { 11, 12 };
		int[] rooms = { 5, 5 };
		for (long seed = 0; seed < 30; seed++) {
			Random.pushGenerator( seed );
			try {
				assertEquals( 0, VerbSpawnRules.tickPacks( 2, cells, rooms, WIDTH, true ).length, "seed " + seed );
				assertEquals( 0, VerbSpawnRules.tickPacks( 3, cells, rooms, WIDTH, true ).length, "seed " + seed );
				assertEquals( 1, VerbSpawnRules.tickPacks( 4, cells, rooms, WIDTH, true ).length, "seed " + seed );
			} finally {
				Random.popGenerator();
			}
		}
	}

	@Test
	void unstagedTickPacksKeepOldBehaviour() {
		int[] cells = { 11, 12 };
		int[] rooms = { 5, 5 };
		int hits = 0;
		for (long seed = 0; seed < 100; seed++) {
			Random.pushGenerator( seed );
			try {
				hits += VerbSpawnRules.tickPacks( 2, cells, rooms, WIDTH, false ).length;
			} finally {
				Random.popGenerator();
			}
		}
		assertTrue( hits > 0 && hits < 100 );
		assertEquals( 0, VerbSpawnRules.tickPacks( 1, cells, rooms, WIDTH ).length );
	}

	@Test
	void stagedFloorTwoGetsNoBeetles() {
		assertEquals( 0, VerbSpawnRules.beetlesWanted( 2, 500 ) );
		assertEquals( 1, VerbSpawnRules.lampreysWanted( 2, 30 ) );
	}

	@Test
	void respawnedSnakeBecomesRatOnlyWhenBanned() {
		assertTrue( VerbSpawnRules.swapSnakeForRat( true, 1, true ) );
		assertFalse( VerbSpawnRules.swapSnakeForRat( false, 1, true ) );
		assertFalse( VerbSpawnRules.swapSnakeForRat( true, 2, true ) );
		assertFalse( VerbSpawnRules.swapSnakeForRat( true, 1, false ) );
	}

	@Test
	void bothKeepsOnlyCellsFlaggedInBoth() {
		boolean[] a = { true, true, false, false };
		boolean[] b = { true, false, true, false };
		assertArrayEquals( new boolean[]{ true, false, false, false }, VerbSpawnRules.both( a, b ) );
	}
}
