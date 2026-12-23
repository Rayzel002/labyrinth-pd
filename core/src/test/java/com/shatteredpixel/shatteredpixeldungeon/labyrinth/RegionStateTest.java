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

import com.watabou.utils.Bundle;

import org.junit.jupiter.api.Test;

class RegionStateTest {

	@Test
	void stampsSurviveSaveAndLoad() {
		RegionState state = new RegionState();
		state.stamp( 2, 3 );
		state.stamp( 7, 1 );
		Bundle bundle = new Bundle();
		state.storeInBundle( bundle );

		RegionState loaded = new RegionState();
		loaded.restoreFromBundle( bundle );

		assertEquals( 3, loaded.stampOf( 2 ) );
		assertEquals( 1, loaded.stampOf( 7 ) );
		assertEquals( 0, loaded.stampOf( 3 ) );
	}

	@Test
	void emptyBundleGivesFreshState() {
		RegionState state = new RegionState();
		state.stamp( 2, 3 );

		state.restoreFromBundle( new Bundle() );

		assertEquals( 0, state.stampOf( 2 ) );
	}

	@Test
	void forgetFloorsClearsOnlyThatRegion() {
		RegionState state = new RegionState();
		state.stamp( 1, 2 );
		state.stamp( 5, 2 );
		state.stamp( 6, 2 );

		state.forgetFloors( 0 );

		assertEquals( 0, state.stampOf( 1 ) );
		assertEquals( 0, state.stampOf( 5 ) );
		assertEquals( 2, state.stampOf( 6 ) );
	}

	@Test
	void clearingARegionQueuesOneReshuffle() {
		RegionState state = new RegionState();
		state.markCleared( 0 );

		assertTrue( state.isCleared( 0 ) );
		assertArrayEquals( new int[]{0}, state.takePending() );
	}

	@Test
	void clearingTwiceBeforeTownStillQueuesOnce() {
		RegionState state = new RegionState();
		state.markCleared( 0 );
		state.markCleared( 0 );

		assertArrayEquals( new int[]{0}, state.takePending() );
	}

	@Test
	void completingReshuffleBumpsCycleAndForgetsStamps() {
		RegionState state = new RegionState();
		state.stamp( 3, 2 );
		state.stamp( 6, 2 );
		state.markCleared( 0 );

		state.completeReshuffle( 0 );

		assertEquals( 1, state.cycleOf( 0 ) );
		assertFalse( state.isCleared( 0 ) );
		assertEquals( 0, state.stampOf( 3 ) );
		assertEquals( 2, state.stampOf( 6 ) );
		assertEquals( 0, state.cycleOf( 1 ) );
	}

	@Test
	void takePendingEmptiesTheQueue() {
		RegionState state = new RegionState();
		state.markCleared( 0 );
		state.takePending();

		assertEquals( 0, state.takePending().length );
	}

	@Test
	void clearedAndCycleSurviveSaveAndLoad() {
		RegionState state = new RegionState();
		state.completeReshuffle( 0 );
		state.completeReshuffle( 0 );
		state.markCleared( 0 );
		Bundle bundle = new Bundle();
		state.storeInBundle( bundle );

		RegionState loaded = new RegionState();
		loaded.restoreFromBundle( bundle );

		assertEquals( 2, loaded.cycleOf( 0 ) );
		assertTrue( loaded.isCleared( 0 ) );
		assertArrayEquals( new int[]{0}, loaded.takePending() );
	}

	@Test
	void oldBundleWithoutCycleDataLoadsAsFresh() {
		Bundle old = new Bundle();
		old.put( "refill_stamp", new int[RegionState.MAX_DEPTH] );
		RegionState loaded = new RegionState();
		loaded.markCleared( 0 );

		loaded.restoreFromBundle( old );

		assertEquals( 0, loaded.cycleOf( 0 ) );
		assertFalse( loaded.isCleared( 0 ) );
		assertEquals( 0, loaded.takePending().length );
	}

	@Test
	void everClearedFalseWhenFresh() {
		assertFalse( new RegionState().everCleared( 0 ) );
	}

	@Test
	void everClearedTrueAfterMarkAndStaysAfterReshuffle() {
		RegionState state = new RegionState();
		state.markCleared( 0 );
		assertTrue( state.everCleared( 0 ) );
		state.completeReshuffle( 0 );
		assertFalse( state.isCleared( 0 ) );
		assertTrue( state.everCleared( 0 ) );
	}

	@Test
	void everClearedSurvivesSaveAndLoad() {
		RegionState state = new RegionState();
		state.markCleared( 0 );
		state.completeReshuffle( 0 );
		Bundle bundle = new Bundle();
		state.storeInBundle( bundle );
		RegionState loaded = new RegionState();
		loaded.restoreFromBundle( bundle );
		assertTrue( loaded.everCleared( 0 ) );
		assertFalse( loaded.everCleared( 1 ) );
	}
}
