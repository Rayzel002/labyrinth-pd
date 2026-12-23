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

import org.junit.jupiter.api.Test;

class DiveRulesTest {

	@Test
	void arriveDepth1FromTownStartsDive() {
		Expedition expedition = new Expedition();

		DiveRules.Arrival result = DiveRules.onArrive( expedition, 1 );

		assertEquals( DiveRules.Arrival.DIVE_STARTED, result );
		assertTrue( expedition.inDive() );
		assertEquals( 1, expedition.divesStarted() );
	}

	@Test
	void arriveTownInDiveReturnsAlive() {
		Expedition expedition = new Expedition();
		expedition.startDive();

		DiveRules.Arrival result = DiveRules.onArrive( expedition, 0 );

		assertEquals( DiveRules.Arrival.RETURNED_ALIVE, result );
		assertFalse( expedition.inDive() );
		assertFalse( expedition.hasBody() );
	}

	@Test
	void arriveTownAfterDeathDoesNothing() {
		Expedition expedition = new Expedition();
		expedition.startDive();
		expedition.die( 3, 0, 55 );

		DiveRules.Arrival result = DiveRules.onArrive( expedition, 0 );

		assertEquals( DiveRules.Arrival.NONE, result );
		assertTrue( expedition.hasBody() );
		assertFalse( expedition.inDive() );
	}

	@Test
	void arriveDepth3InDiveDoesNothing() {
		Expedition expedition = new Expedition();
		expedition.startDive();

		DiveRules.Arrival result = DiveRules.onArrive( expedition, 3 );

		assertEquals( DiveRules.Arrival.NONE, result );
		assertTrue( expedition.inDive() );
		assertEquals( 1, expedition.divesStarted() );
	}

	@Test
	void continueOldMidRunSaveStartsDive() {
		Expedition expedition = new Expedition();

		DiveRules.Arrival result = DiveRules.onArrive( expedition, 7 );

		assertEquals( DiveRules.Arrival.DIVE_STARTED, result );
		assertTrue( expedition.inDive() );
	}

	@Test
	void arriveTownWhileNotInDiveDoesNothing() {
		Expedition expedition = new Expedition();

		assertEquals( DiveRules.Arrival.NONE, DiveRules.onArrive( expedition, 0 ) );
		assertEquals( 0, expedition.divesStarted() );
	}

	@Test
	void deathInTownIsASafeReturnWithNothingLost() {
		assertEquals( DiveRules.DeathPlan.SAFE_RETURN, DiveRules.planDeath( 0, false ) );
		assertEquals( DiveRules.DeathPlan.NORMAL, DiveRules.planDeath( -1, false ) );
	}

	@Test
	void deathAtDepth2Redirected() {
		assertEquals( DiveRules.DeathPlan.REDIRECT, DiveRules.planDeath( 2, false ) );
	}

	@Test
	void secondRedirectWhilePendingIsIgnored() {
		assertEquals( DiveRules.DeathPlan.IGNORE, DiveRules.planDeath( 2, true ) );
	}

	@Test
	void deathInTownWhilePendingIsIgnored() {
		assertEquals( DiveRules.DeathPlan.IGNORE, DiveRules.planDeath( 0, true ) );
	}

	@Test
	void deathInDiveRecordsTheBody() {
		Expedition expedition = new Expedition();
		expedition.startDive();

		DiveRules.recordDeath( expedition, 4, 0, 99 );

		assertFalse( expedition.inDive() );
		assertTrue( expedition.hasBody() );
		assertEquals( 4, expedition.bodyDepth() );
		assertEquals( 99, expedition.bodyCell() );
	}

	@Test
	void deathOutsideDiveStartsThenEnds() {
		Expedition expedition = new Expedition();

		DiveRules.recordDeath( expedition, 2, 0, 31 );

		assertEquals( 1, expedition.divesStarted() );
		assertFalse( expedition.inDive() );
		assertTrue( expedition.hasBody() );
		assertEquals( 31, expedition.bodyCell() );
	}

	@Test
	void bodyCellMatchesOnlyExactDepthBranchCell() {
		Expedition expedition = new Expedition();
		expedition.startDive();
		expedition.die( 3, 1, 40 );

		assertTrue( DiveRules.isBodyCell( expedition, 3, 1, 40 ) );
		assertFalse( DiveRules.isBodyCell( expedition, 2, 1, 40 ) );
		assertFalse( DiveRules.isBodyCell( expedition, 3, 0, 40 ) );
		assertFalse( DiveRules.isBodyCell( expedition, 3, 1, 41 ) );
	}

	@Test
	void noBodyMeansNoBodyCell() {
		Expedition expedition = new Expedition();

		assertFalse( DiveRules.isBodyCell( expedition, 0, 0, -1 ) );
		assertFalse( DiveRules.isBodyCell( expedition, 1, 0, 0 ) );
	}

	@Test
	void recoveringTheBodyClearsIt() {
		Expedition expedition = new Expedition();
		expedition.startDive();
		expedition.die( 3, 0, 40 );

		expedition.recoverBody();

		assertFalse( DiveRules.isBodyCell( expedition, 3, 0, 40 ) );
	}

	@Test
	void rankingIsNeverSubmittedForPlayableDepths() {
		assertTrue( DiveRules.submitsRankingOnDeath( -1 ) );
		assertFalse( DiveRules.submitsRankingOnDeath( 0 ) );
		assertFalse( DiveRules.submitsRankingOnDeath( 1 ) );
		assertFalse( DiveRules.submitsRankingOnDeath( 5 ) );
	}

	@Test
	void lostPackRestoredOnlyWhenItsHeapIsOnTheDeathFloor() {
		assertTrue( DiveRules.shouldRestoreLostPack( true, true ) );
		assertFalse( DiveRules.shouldRestoreLostPack( true, false ) );
		assertFalse( DiveRules.shouldRestoreLostPack( false, true ) );
		assertFalse( DiveRules.shouldRestoreLostPack( false, false ) );
	}

	@Test
	void sealedDeathNeedsALockedFloorBelowTown() {
		assertTrue( DiveRules.isSealedDeath( true, 5 ) );
		assertFalse( DiveRules.isSealedDeath( false, 5 ) );
		assertFalse( DiveRules.isSealedDeath( true, 0 ) );
	}

	@Test
	void pendingRemainsBelongToExactlyOneFloor() {
		assertTrue( DiveRules.isPendingFloor( true, 5, 0, 5, 0 ) );
		assertFalse( DiveRules.isPendingFloor( true, 5, 0, 4, 0 ) );
		assertFalse( DiveRules.isPendingFloor( true, 5, 0, 5, 1 ) );
		assertFalse( DiveRules.isPendingFloor( false, 5, 0, 5, 0 ) );
	}

	@Test
	void bodyIsRecoveredOnlyWhenNothingIsLeftOnItsCell() {
		Expedition expedition = new Expedition();
		expedition.startDive();
		expedition.die( 3, 0, 40 );

		assertFalse( DiveRules.bodyRecovered( expedition, 3, 0, 40, true ) );
		assertFalse( DiveRules.bodyRecovered( expedition, 3, 0, 41, false ) );
		assertTrue( DiveRules.bodyRecovered( expedition, 3, 0, 40, false ) );
	}

	@Test
	void firstFreeCellKeepsTheOriginWhenItHasNoHeap() {
		int[] candidates = { 10, 11, 9 };

		assertEquals( 10, DiveRules.firstFreeCell( candidates, c -> true, c -> false ) );
	}

	@Test
	void firstFreeCellSkipsHeapsAndImpassableCellsInOrder() {
		int[] candidates = { 10, 11, 9, 12 };

		int cell = DiveRules.firstFreeCell( candidates, c -> c != 9, c -> c == 10 || c == 11 );

		assertEquals( 12, cell );
	}

	@Test
	void firstFreeCellReturnsMinusOneWhenNothingFits() {
		assertEquals( -1, DiveRules.firstFreeCell( new int[] { 1, 2 }, c -> true, c -> true ) );
		assertEquals( -1, DiveRules.firstFreeCell( new int[0], c -> true, c -> false ) );
	}

	@Test
	void cellOrFallbackUsesTheFreeCellWhenThereIsOne() {
		assertEquals( 7, DiveRules.firstFreeCellOr( new int[] { 5, 7 }, c -> true, c -> c == 5, 99 ) );
	}

	@Test
	void cellOrFallbackFallsBackWhenNoCellIsFree() {
		assertEquals( 99, DiveRules.firstFreeCellOr( new int[] { 5, 7 }, c -> true, c -> true, 99 ) );
		assertEquals( 99, DiveRules.firstFreeCellOr( new int[0], c -> true, c -> false, 99 ) );
	}

	@Test
	void climbingBackToTheFloorBelowARegionIsRefused() {
		assertTrue( DiveRules.refusesClimb( 6, true, 5 ) );
		assertTrue( DiveRules.refusesClimb( 11, true, 10 ) );
	}

	@Test
	void thePortalHomeIsNotAClimb() {
		assertFalse( DiveRules.refusesClimb( 6, true, 0 ) );
	}

	@Test
	void otherFloorsAndTransitionsClimbFreely() {
		assertFalse( DiveRules.refusesClimb( 7, true, 6 ) );
		assertFalse( DiveRules.refusesClimb( 1, true, 0 ) );
		assertFalse( DiveRules.refusesClimb( 2, true, 1 ) );
		assertFalse( DiveRules.refusesClimb( 6, false, 5 ) );
	}
}
