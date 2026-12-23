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
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RegionRulesTest {

	@Test
	void regionOfMapsSewerFloorsToRegionZeroAndTownToMinusOne() {
		assertEquals( -1, RegionRules.regionOf( 0 ) );
		assertEquals( 0, RegionRules.regionOf( 1 ) );
		assertEquals( 0, RegionRules.regionOf( 5 ) );
		assertEquals( 1, RegionRules.regionOf( 6 ) );
		assertEquals( 1, RegionRules.regionOf( 10 ) );
	}

	@Test
	void floorsOfRegionZeroAreOneToFive() {
		assertArrayEquals( new int[]{1, 2, 3, 4, 5}, RegionRules.floorsOf( 0 ) );
	}

	@Test
	void needsRefillOnlyOnFirstArrivalOfALaterDive() {
		assertFalse( RegionRules.needsRefill( 0, 2, false ) );
		assertFalse( RegionRules.needsRefill( 2, 2, false ) );
		assertTrue( RegionRules.needsRefill( 1, 2, false ) );
		assertFalse( RegionRules.needsRefill( 1, 2, true ) );
	}

	@Test
	void bossDepthsAreMultiplesOfFive() {
		assertTrue( RegionRules.isBossDepth( 5 ) );
		assertFalse( RegionRules.isBossDepth( 0 ) );
		assertFalse( RegionRules.isBossDepth( 4 ) );
	}

	@Test
	void refillTargetIsEightOnFloorOneAndMobLimitElsewhere() {
		assertEquals( 8, RegionRules.refillTarget( 1, 0 ) );
		assertEquals( 5, RegionRules.refillTarget( 2, 5 ) );
	}

	@Test
	void cycleZeroKeepsShatteredSeed() {
		assertEquals( 12345L, RegionRules.cycleSeed( 12345L, 0 ) );
	}

	@Test
	void laterCycleChangesSeedTheSameWayEveryTime() {
		long first = RegionRules.cycleSeed( 12345L, 1 );
		assertNotEquals( 12345L, first );
		assertEquals( first, RegionRules.cycleSeed( 12345L, 1 ) );
		assertNotEquals( first, RegionRules.cycleSeed( 12345L, 2 ) );
	}

	@Test
	void onlyRegionZeroIsOpenSoTheSewersExitLeadsHome() {
		assertEquals( 0, RegionRules.LAST_OPEN_REGION );
		assertTrue( RegionRules.exitLeadsHome( 0 ) );
		assertFalse( RegionRules.exitLeadsHome( 1 ) );
	}

	@Test
	void everyRegionUpToTheLastOpenOneLeadsHome() {
		assertTrue( RegionRules.exitLeadsHome( 0, 1 ) );
		assertTrue( RegionRules.exitLeadsHome( 1, 1 ) );
		assertFalse( RegionRules.exitLeadsHome( 2, 1 ) );
		assertFalse( RegionRules.exitLeadsHome( -1, 1 ) );
	}

	@Test
	void theSewersAreAlwaysUnlocked() {
		assertTrue( RegionRules.unlocked( 0, false, 0 ) );
		assertTrue( RegionRules.unlocked( 0, true, 1 ) );
	}

	@Test
	void aRegionNeedsTheOneBeforeClearedAndToBeOpen() {
		assertFalse( RegionRules.unlocked( 1, false, 1 ) );
		assertTrue( RegionRules.unlocked( 1, true, 1 ) );
		assertFalse( RegionRules.unlocked( 1, true, 0 ) );
		assertFalse( RegionRules.unlocked( 2, true, 1 ) );
	}

	@Test
	void aRegionStartsOnItsFirstFloor() {
		assertEquals( 1, RegionRules.firstFloor( 0 ) );
		assertEquals( 6, RegionRules.firstFloor( 1 ) );
		assertEquals( 11, RegionRules.firstFloor( 2 ) );
	}

	@Test
	void unlockedListHoldsRegionsInOrder() {
		assertArrayEquals( new int[]{ 0 }, RegionRules.unlockedRegions( new boolean[]{ true, true, false }, 0 ) );
		assertArrayEquals( new int[]{ 0 }, RegionRules.unlockedRegions( new boolean[]{ false, false, false }, 1 ) );
		assertArrayEquals( new int[]{ 0, 1 }, RegionRules.unlockedRegions( new boolean[]{ true, false, false }, 1 ) );
		assertArrayEquals( new int[]{ 0, 1 }, RegionRules.unlockedRegions( new boolean[]{ true, true, true }, 1 ) );
		assertArrayEquals( new int[]{ 0 }, RegionRules.unlockedRegions( null, 1 ) );
	}
}
