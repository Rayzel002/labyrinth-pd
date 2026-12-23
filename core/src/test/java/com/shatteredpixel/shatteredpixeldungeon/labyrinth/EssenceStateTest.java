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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.shatteredpixel.shatteredpixeldungeon.labyrinth.EssenceState.Result;
import com.watabou.utils.Bundle;

import org.junit.jupiter.api.Test;

class EssenceStateTest {
	private static final EssenceStats TAN = EssenceBalance.statsOf( EssenceType.GNOLL_TAN );
	private static final EssenceStats GREEN = EssenceBalance.statsOf( EssenceType.CRAB_GREEN );
	private static final EssenceStats RED = EssenceBalance.statsOf( EssenceType.CRAB_RED );


	@Test
	void absorbFillsFreeSlot() {
		EssenceState state = new EssenceState();
		assertEquals( Result.ABSORBED, state.absorb( EssenceType.GNOLL_TAN, 1 ) );
		assertTrue( state.has( EssenceType.GNOLL_TAN ) );
		assertEquals( EssenceType.GNOLL_TAN, state.slot( 0 ).type() );
		assertEquals( 1, state.count() );
	}

	@Test
	void absorbKeepsStats() {
		EssenceState state = new EssenceState();
		state.absorb( EssenceType.CRAB_GREEN, 2 );
		assertEquals( GREEN, state.slot( 0 ).stats() );
	}

	@Test
	void firstAbsorbBecomesCore() {
		EssenceState state = new EssenceState();
		state.absorb( EssenceType.CRAB_RED, 2 );
		state.absorb( EssenceType.GNOLL_GREY, 2 );
		assertEquals( EssenceType.CRAB_RED, state.slot( 0 ).type() );
		assertEquals( EssenceType.GNOLL_GREY, state.slot( 1 ).type() );
		assertEquals( EssenceFamily.CRAB, state.coreFamily() );
	}

	@Test
	void absorbWithFullSlotsNeedsReplace() {
		EssenceState state = new EssenceState();
		state.absorb( EssenceType.GNOLL_TAN, 1 );
		assertEquals( Result.NEEDS_REPLACE, state.absorb( EssenceType.CRAB_RED, 1 ) );
		assertFalse( state.has( EssenceType.CRAB_RED ) );
		assertEquals( 1, state.count() );
	}

	@Test
	void sameIdDuplicateRefused() {
		EssenceState state = new EssenceState();
		state.absorb( EssenceType.CRAB_GREEN, 3 );
		assertEquals( Result.DUPLICATE, state.absorb( EssenceType.CRAB_GREEN, 3 ) );
		assertEquals( 1, state.count() );
		//duplicate wins over full slots
		assertEquals( Result.DUPLICATE, state.absorb( EssenceType.CRAB_GREEN, 1 ) );
		//another colour of the same monster is allowed
		assertEquals( Result.ABSORBED, state.absorb( EssenceType.CRAB_RED, 3 ) );
		assertEquals( 2, state.count() );
	}

	@Test
	void totalStatsSumsSlots() {
		EssenceState state = new EssenceState();
		assertEquals( EssenceStats.ZERO, state.totalStats() );
		state.absorb( EssenceType.GNOLL_TAN, 2 );
		state.absorb( EssenceType.CRAB_GREEN, 2 );
		assertEquals( EssenceBalance.statsOf( EssenceType.GNOLL_TAN ).coreBoosted().plus( EssenceBalance.statsOf( EssenceType.CRAB_GREEN ) ),
				state.totalStats() );
	}

	@Test
	void secondSlotOpensAtLevelThree() {
		EssenceState state = new EssenceState();
		state.absorb( EssenceType.GNOLL_TAN, EssenceRules.slotsFor( 2 ) );
		assertEquals( Result.NEEDS_REPLACE, state.absorb( EssenceType.CRAB_RED, EssenceRules.slotsFor( 2 ) ) );
		assertEquals( Result.ABSORBED, state.absorb( EssenceType.CRAB_RED, EssenceRules.slotsFor( 3 ) ) );
		assertEquals( EssenceType.CRAB_RED, state.slot( 1 ).type() );
	}

	@Test
	void replaceSwapsStats() {
		EssenceState state = new EssenceState();
		state.absorb( EssenceType.GNOLL_TAN, 2 );
		state.absorb( EssenceType.CRAB_GREEN, 2 );

		assertTrue( state.replace( 1, EssenceType.CRAB_RED, 2 ) );

		assertEquals( EssenceType.CRAB_RED, state.slot( 1 ).type() );
		assertEquals( RED, state.slot( 1 ).stats() );
		assertFalse( state.has( EssenceType.CRAB_GREEN ) );
		assertEquals( TAN.coreBoosted().plus( RED ), state.totalStats() );
		assertEquals( EssenceType.GNOLL_TAN, state.slot( 1 ).coreAtAbsorb() );
	}

	@Test
	void replaceRejectsDuplicatesAndLockedSlots() {
		EssenceState state = new EssenceState();
		state.absorb( EssenceType.GNOLL_TAN, 2 );
		state.absorb( EssenceType.CRAB_GREEN, 2 );

		assertFalse( state.replace( 1, EssenceType.GNOLL_TAN, 2 ) );
		assertFalse( state.replace( 2, EssenceType.CRAB_RED, 2 ) );
		assertFalse( state.replace( -1, EssenceType.CRAB_RED, 2 ) );
		assertEquals( EssenceType.CRAB_GREEN, state.slot( 1 ).type() );
	}

	@Test
	void coreCannotBeReplaced() {
		EssenceState state = new EssenceState();
		state.absorb( EssenceType.GNOLL_TAN, 2 );
		assertFalse( state.replace( 0, EssenceType.CRAB_RED, 2 ) );
		assertEquals( EssenceType.GNOLL_TAN, state.slot( 0 ).type() );
		assertFalse( state.has( EssenceType.CRAB_RED ) );
	}

	@Test
	void coreAtAbsorbRecorded() {
		EssenceState state = new EssenceState();
		state.absorb( EssenceType.GNOLL_TAN, 2 );
		state.absorb( EssenceType.CRAB_GREEN, 2 );
		assertEquals( EssenceType.GNOLL_TAN, state.slot( 1 ).coreAtAbsorb() );
		assertNull( state.slot( 0 ).coreAtAbsorb() );
	}

	@Test
	void wouldBecomeCoreOnlyWhenSlotZeroEmpty() {
		EssenceState state = new EssenceState();
		assertTrue( state.wouldBecomeCore() );
		state.absorb( EssenceType.CRAB_GREEN, 2 );
		assertFalse( state.wouldBecomeCore() );
		state.remove( 0 );
		assertTrue( state.wouldBecomeCore() );
	}

	@Test
	void debugRemoveCoreEmptiesSlotZero() {
		EssenceState state = new EssenceState();
		state.absorb( EssenceType.GNOLL_TAN, 2 );
		state.absorb( EssenceType.CRAB_GREEN, 2 );
		state.remove( 0 );
		assertNull( state.slot( 0 ) );
		assertEquals( EssenceType.CRAB_GREEN, state.slot( 1 ).type() );
		assertEquals( 1, state.count() );
	}

	@Test
	void removedCoreNextAbsorbBecomesCore() {
		EssenceState state = new EssenceState();
		state.absorb( EssenceType.GNOLL_TAN, 2 );
		state.remove( 0 );
		assertTrue( state.wouldBecomeCore() );
		assertEquals( Result.ABSORBED, state.absorb( EssenceType.CRAB_RED, 2 ) );
		assertEquals( EssenceType.CRAB_RED, state.slot( 0 ).type() );
		assertEquals( EssenceFamily.CRAB, state.coreFamily() );
	}

	@Test
	void drainEmptiesPool() {
		EssencePool pool = new EssencePool();
		pool.drain();
		assertEquals( 0, pool.points() );
	}

	@Test
	void emptiedCoreTakesNextAbsorb() {
		EssenceState state = new EssenceState();
		state.absorb( EssenceType.GNOLL_TAN, 2 );
		state.absorb( EssenceType.CRAB_GREEN, 2 );
		state.remove( 0 );
		assertNull( state.slot( 0 ) );
		assertNull( state.coreFamily() );
		assertEquals( Result.ABSORBED, state.absorb( EssenceType.GNOLL_GREY, 2 ) );
		assertEquals( EssenceType.GNOLL_GREY, state.slot( 0 ).type() );
		assertNull( state.slot( 0 ).coreAtAbsorb() );
	}

	@Test
	void hasPassiveReadsHeldTypes() {
		EssenceState state = new EssenceState();
		assertFalse( state.hasPassive( EssencePassive.HARD_SHELL ) );
		state.absorb( EssenceType.CRAB_GREEN, 2 );
		assertTrue( state.hasPassive( EssencePassive.HARD_SHELL ) );
		assertFalse( state.hasPassive( EssencePassive.WHIRLWIND_STEP ) );
	}

	@Test
	void firstKillReportedOncePerSource() {
		EssenceState state = new EssenceState();
		assertTrue( state.markKilled( EssenceSource.CRAB ) );
		assertFalse( state.markKilled( EssenceSource.CRAB ) );
		assertTrue( state.markKilled( EssenceSource.GNOLL ) );
	}

	@Test
	void fusionDiscoveredOnce() {
		EssenceState state = new EssenceState();
		assertTrue( state.discover( "SIDEWINDER" ) );
		assertFalse( state.discover( "SIDEWINDER" ) );
		assertEquals( 1, state.discovered().size() );
	}

	@Test
	void roundTripKeepsTypesCoresFusionsKilled() {
		EssenceState state = new EssenceState();
		state.absorb( EssenceType.CRAB_GREEN, 2 );
		state.absorb( EssenceType.GNOLL_GREY, 2 );
		state.markKilled( EssenceSource.GNOLL );
		state.discover( "SIDEWINDER" );
		state.pool().trySpend( 5 );
		state.advance();
		state.advance();

		Bundle bundle = new Bundle();
		state.storeInBundle( bundle );
		EssenceState loaded = new EssenceState();
		loaded.restoreFromBundle( bundle );

		assertEquals( EssenceType.CRAB_GREEN, loaded.slot( 0 ).type() );
		assertEquals( EssenceBalance.statsOf( EssenceType.CRAB_GREEN ), loaded.slot( 0 ).stats() );
		assertEquals( EssenceType.GNOLL_GREY, loaded.slot( 1 ).type() );
		assertEquals( EssenceBalance.statsOf( EssenceType.GNOLL_GREY ), loaded.slot( 1 ).stats() );
		assertEquals( EssenceType.CRAB_GREEN, loaded.slot( 1 ).coreAtAbsorb() );
		assertNull( loaded.slot( 0 ).coreAtAbsorb() );
		assertFalse( loaded.markKilled( EssenceSource.GNOLL ) );
		assertTrue( loaded.markKilled( EssenceSource.CRAB ) );
		assertTrue( loaded.discovered().contains( "SIDEWINDER" ) );
		assertEquals( 5, loaded.pool().points() );
		assertEquals( 2, loaded.clock() );
	}

	@Test
	void v1BundleLoadsEmptySlotsKeepsKilledAndPool() {
		Bundle bundle = new Bundle();
		bundle.put( "equipped", new String[]{ "GNOLL", "CRAB", "", "", "" } );
		bundle.put( "equipped_core", new String[]{ "", "GNOLL", "", "", "" } );
		bundle.put( "killed", new String[]{ "GNOLL", "CRAB" } );
		bundle.put( "clock", 77 );
		EssenceState old = new EssenceState();
		old.pool().trySpend( 4 );
		old.pool().storeInBundle( bundle );

		EssenceState state = new EssenceState();
		state.restoreFromBundle( bundle );

		assertEquals( 0, state.count() );
		assertNull( state.slot( 0 ) );
		assertNull( state.slot( 1 ) );
		assertFalse( state.markKilled( EssenceSource.GNOLL ) );
		assertFalse( state.markKilled( EssenceSource.CRAB ) );
		assertEquals( old.pool().points(), state.pool().points() );
		assertEquals( 77, state.clock() );
		assertEquals( Result.ABSORBED, state.absorb( EssenceType.GNOLL_TAN, 1 ) );
	}

	@Test
	void emptyBundleIsFresh() {
		EssenceState state = new EssenceState();
		state.absorb( EssenceType.GNOLL_TAN, 1 );
		state.advance();

		state.restoreFromBundle( new Bundle() );

		assertEquals( 0, state.count() );
		assertEquals( 0, state.clock() );
		assertEquals( EssencePool.maxFor( 1 ), state.pool().points() );
		assertTrue( state.markKilled( EssenceSource.GNOLL ) );
	}

	@Test
	void unknownSavedIdIsSkippedAndOldSavedStatsIgnored() {
		Bundle bundle = new Bundle();
		bundle.put( "equipped", new String[]{ "GNOLL_TAN", "FUTURE_TYPE", "", "", "" } );
		bundle.put( "equipped_core", new String[]{ "", "GNOLL_TAN", "", "", "" } );
		bundle.put( "eq_hp", new int[]{ 99, 99, 0, 0, 0 } );
		bundle.put( "killed", new String[]{ "FUTURE_TYPE", "CRAB" } );

		EssenceState state = new EssenceState();
		state.restoreFromBundle( bundle );

		assertEquals( EssenceType.GNOLL_TAN, state.slot( 0 ).type() );
		assertEquals( EssenceBalance.statsOf( EssenceType.GNOLL_TAN ), state.slot( 0 ).stats() );
		assertNull( state.slot( 1 ) );
		assertEquals( 1, state.count() );
		assertFalse( state.markKilled( EssenceSource.CRAB ) );
	}
}
