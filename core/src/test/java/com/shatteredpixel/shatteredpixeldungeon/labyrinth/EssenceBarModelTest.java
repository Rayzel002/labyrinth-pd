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

import java.util.List;
import org.junit.jupiter.api.Test;

class EssenceBarModelTest {


	private static EssenceState stateOf( EssenceType... types ) {
		EssenceState state = new EssenceState();
		for (EssenceType type : types) state.absorb( type, EssenceRules.MAX_SLOTS );
		return state;
	}

	private static List<EssenceBarModel.Entry> entries( EssenceState state, int points, int depth, boolean ready ) {
		return EssenceBarModel.entries( state, points, depth, ready, false, null, false, false );
	}

	@Test
	void emptyStateHasNoEntries() {
		assertTrue( entries( new EssenceState(), 10, 1, true ).isEmpty() );
	}

	@Test
	void oneEntryPerActive() {
		assertEquals( 1, entries( stateOf( EssenceType.GNOLL_GREY ), 10, 1, true ).size() );
		assertEquals( 2, entries( stateOf( EssenceType.GOO_RAINBOW ), 10, 1, true ).size() );
		assertEquals( 3, entries( stateOf( EssenceType.GOO_RAINBOW, EssenceType.CRAB_GREEN ), 10, 1, true ).size() );
	}

	@Test
	void orderFollowsSlots() {
		List<EssenceBarModel.Entry> list = entries(
				stateOf( EssenceType.CRAB_RED, EssenceType.GOO_RAINBOW, EssenceType.GNOLL_GREY ), 10, 1, true );
		assertEquals( EssenceActive.CLAW_RUSH, list.get( 0 ).active );
		assertEquals( EssenceActive.PUMP_UP, list.get( 1 ).active );
		assertEquals( EssenceActive.CAUSTIC_SPIT, list.get( 2 ).active );
		assertEquals( EssenceActive.REND, list.get( 3 ).active );
		assertEquals( 0, list.get( 0 ).slot );
		assertEquals( 1, list.get( 2 ).slot );
		assertEquals( 2, list.get( 3 ).slot );
		assertEquals( EssenceType.GOO_RAINBOW, list.get( 1 ).type );
	}

	@Test
	void usableWhenPointsDepthAndReadyAllOk() {
		EssenceBarModel.Entry entry = entries( stateOf( EssenceType.GNOLL_GREY ), 4, 1, true ).get( 0 );
		assertTrue( entry.usable );
		assertEquals( 4, entry.cost );
	}

	@Test
	void greyWhenShort() {
		assertFalse( entries( stateOf( EssenceType.GNOLL_GREY ), 3, 1, true ).get( 0 ).usable );
	}

	@Test
	void greyAtDepthZero() {
		assertFalse( entries( stateOf( EssenceType.GNOLL_GREY ), 10, 0, true ).get( 0 ).usable );
	}

	@Test
	void greyWhenNotReady() {
		assertFalse( entries( stateOf( EssenceType.GNOLL_GREY ), 10, 1, false ).get( 0 ).usable );
	}

	@Test
	void greyWhenActiveNotBuilt() {
		assertFalse( entries( stateOf( EssenceType.SWARM_BLACK ), 10, 1, true ).get( 0 ).usable );
	}

	@Test
	void followUpEntryIsFreeAndNamed() {
		EssenceState state = stateOf( EssenceType.CRAB_GREEN );
		EssenceBarModel.Entry throwIt = EssenceBarModel.entries( state, 0, 1, true, true, null, true, false ).get( 0 );
		assertEquals( EssenceBarModel.Follow.THROW, throwIt.follow );
		assertEquals( 0, throwIt.cost );
		assertTrue( throwIt.usable );
		EssenceBarModel.Entry letGo = EssenceBarModel.entries( state, 0, 1, true, true, null, false, false ).get( 0 );
		assertEquals( EssenceBarModel.Follow.LET_GO, letGo.follow );
		assertTrue( letGo.usable );
	}

	@Test
	void latchHoldingReadsLetGo() {
		EssenceBarModel.Entry entry = EssenceBarModel.entries( stateOf( EssenceType.LAMPREY_MOTTLED ), 0, 1, true,
				true, null, true, false ).get( 0 );
		assertEquals( EssenceBarModel.Follow.LET_GO, entry.follow );
		assertEquals( 0, entry.cost );
	}

	@Test
	void followUpStillNeedsReadyAndDungeon() {
		EssenceState state = stateOf( EssenceType.CRAB_GREEN );
		assertFalse( EssenceBarModel.entries( state, 0, 1, false, true, null, true, false ).get( 0 ).usable );
		assertFalse( EssenceBarModel.entries( state, 0, 0, true, true, null, true, false ).get( 0 ).usable );
	}

	@Test
	void holdingLeavesOtherActivesAlone() {
		EssenceBarModel.Entry entry = EssenceBarModel.entries( stateOf( EssenceType.GNOLL_GREY ), 1, 1, true,
				true, null, true, false ).get( 0 );
		assertEquals( EssenceBarModel.Follow.NONE, entry.follow );
		assertFalse( entry.usable );
	}

	@Test
	void onlyTheActiveThatStartedTheHoldBecomesLetGo() {
		EssenceState state = stateOf( EssenceType.CRAB_HERMIT, EssenceType.SNAKE_BANDED );
		List<EssenceBarModel.Entry> list = EssenceBarModel.entries( state, 10, 1, true, true,
				EssenceActive.PINCER, true, false );
		assertEquals( EssenceActive.PINCER, list.get( 0 ).active );
		assertEquals( EssenceBarModel.Follow.THROW, list.get( 0 ).follow );
		assertTrue( list.get( 0 ).usable );
		assertEquals( EssenceActive.CONSTRICT, list.get( 1 ).active );
		assertEquals( EssenceBarModel.Follow.NONE, list.get( 1 ).follow );
		assertEquals( EssenceBarModel.Reason.HOLDING, list.get( 1 ).reason );
		assertFalse( list.get( 1 ).usable );
	}

	@Test
	void constrictHoldLeavesPincerGreyNotLetGo() {
		EssenceState state = stateOf( EssenceType.CRAB_HERMIT, EssenceType.SNAKE_BANDED );
		List<EssenceBarModel.Entry> list = EssenceBarModel.entries( state, 10, 1, true, true,
				EssenceActive.CONSTRICT, false, false );
		assertEquals( EssenceBarModel.Follow.NONE, list.get( 0 ).follow );
		assertEquals( EssenceBarModel.Reason.HOLDING, list.get( 0 ).reason );
		assertEquals( EssenceBarModel.Follow.LET_GO, list.get( 1 ).follow );
		assertEquals( 0, list.get( 1 ).cost );
	}

	@Test
	void notHoldingKeepsEveryHoldActiveNormal() {
		EssenceState state = stateOf( EssenceType.CRAB_HERMIT, EssenceType.SNAKE_BANDED );
		for (EssenceBarModel.Entry entry : EssenceBarModel.entries( state, 10, 1, true, false,
				EssenceActive.PINCER, false, false )) {
			assertEquals( EssenceBarModel.Follow.NONE, entry.follow );
			assertTrue( entry.usable );
		}
	}

	@Test
	void keyChangesWhenTheHoldOriginChanges() {
		EssenceBarModel.Key key = new EssenceBarModel.Key();
		EssenceState state = stateOf( EssenceType.CRAB_HERMIT, EssenceType.SNAKE_BANDED );
		key.update( state, 5, 10, 1, true, true, EssenceActive.PINCER, false, false );
		assertFalse( key.update( state, 5, 10, 1, true, true, EssenceActive.PINCER, false, false ) );
		assertTrue( key.update( state, 5, 10, 1, true, true, EssenceActive.CONSTRICT, false, false ) );
	}

	@Test
	void reasonNamesWhyAnEntryIsGrey() {
		EssenceState state = stateOf( EssenceType.GNOLL_GREY );
		assertEquals( EssenceBarModel.Reason.NONE, entries( state, 4, 1, true ).get( 0 ).reason );
		assertEquals( EssenceBarModel.Reason.TOWN, entries( state, 10, 0, true ).get( 0 ).reason );
		assertEquals( EssenceBarModel.Reason.BUSY, entries( state, 10, 1, false ).get( 0 ).reason );
		assertEquals( EssenceBarModel.Reason.SHORT, entries( state, 3, 1, true ).get( 0 ).reason );
		assertEquals( EssenceBarModel.Reason.NOT_BUILT, entries( stateOf( EssenceType.SWARM_BLACK ), 10, 1, true ).get( 0 ).reason );
	}

	@Test
	void keyReportsChangeOnlyWhenSomethingChanged() {
		EssenceState state = stateOf( EssenceType.CRAB_GREEN );
		EssenceBarModel.Key key = new EssenceBarModel.Key();
		assertTrue( key.update( state, 5, 10, 1, true, false, null, false, false ) );
		assertFalse( key.update( state, 5, 10, 1, true, false, null, false, false ) );
		assertTrue( key.update( state, 4, 10, 1, true, false, null, false, false ) );
		assertTrue( key.update( state, 4, 11, 1, true, false, null, false, false ) );
		assertTrue( key.update( state, 4, 11, 0, true, false, null, false, false ) );
		assertTrue( key.update( state, 4, 11, 0, false, false, null, false, false ) );
		assertTrue( key.update( state, 4, 11, 0, false, true, null, false, false ) );
		assertTrue( key.update( state, 4, 11, 0, false, true, null, true, false ) );
	}

	@Test
	void keyNoticesASwappedEssenceInTheSameSlot() {
		EssenceBarModel.Key key = new EssenceBarModel.Key();
		key.update( stateOf( EssenceType.CRAB_GREEN, EssenceType.GNOLL_GREY ), 5, 10, 1, true, false, null, false, false );
		assertTrue( key.update( stateOf( EssenceType.CRAB_GREEN, EssenceType.GNOLL_TAN ), 5, 10, 1, true, false, null, false, false ) );
		assertTrue( key.update( stateOf( EssenceType.CRAB_GREEN ), 5, 10, 1, true, false, null, false, false ) );
	}

	@Test
	void instantUsedGreysOnlyInstantActives() {
		EssenceState state = stateOf( EssenceType.GNOLL_TAN, EssenceType.GNOLL_GREY );
		List<EssenceBarModel.Entry> list = EssenceBarModel.entries( state, 10, 1, true, false, null, false, true );
		assertEquals( 2, list.size() );
		for (EssenceBarModel.Entry entry : list) {
			if (entry.active.time == 0f) {
				assertEquals( EssenceBarModel.Reason.INSTANT_USED, entry.reason, entry.active.name() );
				assertFalse( entry.usable );
			} else {
				assertEquals( EssenceBarModel.Reason.NONE, entry.reason, entry.active.name() );
			}
		}
	}

	@Test
	void entryCarriesATimeKey() {
		EssenceBarModel.Entry rend = entries( stateOf( EssenceType.GNOLL_GREY ), 10, 1, true ).get( 0 );
		assertEquals( ActiveTimes.labelKey( rend.active.time ), rend.timeKey );
	}

	@Test
	void keyReportsInstantUsedChange() {
		EssenceState state = stateOf( EssenceType.CRAB_GREEN );
		EssenceBarModel.Key key = new EssenceBarModel.Key();
		key.update( state, 5, 10, 1, true, false, null, false, false );
		assertFalse( key.update( state, 5, 10, 1, true, false, null, false, false ) );
		assertTrue( key.update( state, 5, 10, 1, true, false, null, false, true ) );
	}
}
