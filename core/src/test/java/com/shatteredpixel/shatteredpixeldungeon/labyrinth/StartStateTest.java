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

import com.watabou.utils.Bundle;

import org.junit.jupiter.api.Test;

class StartStateTest {

	@Test
	void freshStateIsAnOrdinaryCharacter() {
		StartState state = new StartState();

		assertTrue( state.classChosen );
		assertFalse( state.sanctuaryDone );
		assertEquals( -1, state.killedBeast );
		assertEquals( -1, state.coreBeast );
		assertEquals( "", state.coreAspect );
		assertEquals( -1, state.lastLair );
		assertFalse( state.introShown );
	}

	@Test
	void theIntroFlagSurvivesABundle() {
		StartState state = new StartState();
		state.introShown = true;
		Bundle bundle = new Bundle();
		bundle.put( StartState.KEY, state );

		assertTrue( StartState.load( bundle, false ).introShown );
	}

	@Test
	void aSaveWithoutTheIntroFlagCountsAsAlreadyShown() {
		StartState old = new StartState();
		Bundle bundle = new Bundle();
		old.storeInBundle( bundle );
		bundle.remove( "intro_shown" );
		Bundle parent = new Bundle();
		parent.put( StartState.KEY, bundle );

		assertTrue( StartState.load( parent, false ).introShown );
	}

	@Test
	void aSaveWithNoStartStateAtAllNeverSeesTheIntro() {
		assertTrue( StartState.load( new Bundle(), false ).introShown );
		assertTrue( StartState.load( new Bundle(), true ).introShown );
	}

	@Test
	void everyFieldSurvivesABundle() {
		StartState state = new StartState();
		state.classChosen = false;
		state.sanctuaryDone = true;
		state.killedBeast = 4;
		state.coreBeast = 2;
		state.coreAspect = "charging";
		state.lastLair = 5;
		Bundle bundle = new Bundle();
		bundle.put( StartState.KEY, state );

		StartState loaded = StartState.load( bundle, false );

		assertFalse( loaded.classChosen );
		assertTrue( loaded.sanctuaryDone );
		assertEquals( 4, loaded.killedBeast );
		assertEquals( 2, loaded.coreBeast );
		assertEquals( "charging", loaded.coreAspect );
		assertEquals( 5, loaded.lastLair );
	}

	@Test
	void missingKeyMeansAnOldSaveWithAClass() {
		StartState loaded = StartState.load( new Bundle(), false );

		assertTrue( loaded.classChosen );
		assertFalse( loaded.sanctuaryDone );
		assertEquals( -1, loaded.coreBeast );
	}

	@Test
	void missingKeyWithACoreMeansTheSanctuaryIsDone() {
		StartState loaded = StartState.load( new Bundle(), true );

		assertTrue( loaded.classChosen );
		assertTrue( loaded.sanctuaryDone );
	}

	@Test
	void aSavedStateIgnoresTheCoreArgument() {
		StartState state = new StartState();
		state.sanctuaryDone = false;
		Bundle bundle = new Bundle();
		bundle.put( StartState.KEY, state );

		assertFalse( StartState.load( bundle, true ).sanctuaryDone );
	}

	@Test
	void recordingAKillClosesTheOtherLairsForGood() {
		StartState state = new StartState();

		state.recordKill( 3 );

		assertEquals( 3, state.killedBeast );
		assertFalse( state.sanctuaryDone );
	}

	@Test
	void recordingTheCoreFinishesTheSanctuary() {
		StartState state = new StartState();
		state.recordKill( 3 );

		state.recordCore( 3, "SERPENT_SWAP" );

		assertEquals( 3, state.coreBeast );
		assertEquals( "SERPENT_SWAP", state.coreAspect );
		assertTrue( state.sanctuaryDone );
	}

	@Test
	void resettingTheSanctuaryOpensEveryLairAgain() {
		StartState state = new StartState();
		state.classChosen = false;
		state.recordKill( 2 );
		state.lastLair = 2;

		state.resetSanctuary();

		assertEquals( -1, state.killedBeast );
		assertEquals( -1, state.lastLair );
		assertEquals( -1, state.coreBeast );
		assertFalse( state.sanctuaryDone );
		assertFalse( state.classChosen );
	}

	@Test
	void aLairPaysExperienceUntilItIsPaid() {
		StartState state = new StartState();

		assertEquals( 10, state.expFor( 2, 10 ) );
		state.recordExpEarned( 2 );
		assertEquals( 10, state.expFor( 2, 10 ) );
	}

	@Test
	void resetMakesEarnedLairsPaidAndKeepsThemPaid() {
		StartState state = new StartState();
		state.recordExpEarned( 2 );

		state.resetSanctuary();

		assertEquals( 0, state.expFor( 2, 10 ) );
		assertEquals( 10, state.expFor( 3, 10 ) );
		state.resetSanctuary();
		assertEquals( 0, state.expFor( 2, 10 ) );
	}

	@Test
	void paidLairsSurviveABundleAndAnOldSaveHasNone() {
		StartState state = new StartState();
		state.recordExpEarned( 4 );
		state.resetSanctuary();
		state.recordExpEarned( 1 );
		Bundle bundle = new Bundle();
		bundle.put( StartState.KEY, state );

		StartState loaded = StartState.load( bundle, false );

		assertEquals( 0, loaded.expFor( 4, 10 ) );
		assertEquals( 10, loaded.expFor( 1, 10 ) );
		assertEquals( 10, StartState.load( new Bundle(), false ).expFor( 4, 10 ) );
	}
}
