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

class GuideStateTest {

	@Test
	void aFreshStateHasDoneNothing() {
		GuideState state = new GuideState();

		assertFalse( state.reachedSanctuary );
		assertFalse( state.talkedClerk );
		assertFalse( state.enteredLair );
		assertFalse( state.tookPortal );
		assertEquals( 1, state.pages );
	}

	@Test
	void everyFieldSurvivesABundle() {
		GuideState state = new GuideState();
		state.reachedSanctuary = true;
		state.talkedClerk = true;
		state.enteredLair = true;
		state.tookPortal = true;
		state.pages = 5;
		Bundle bundle = new Bundle();
		bundle.put( GuideState.KEY, state );

		GuideState loaded = GuideState.load( bundle, new boolean[GuideRules.MILESTONES] );

		assertTrue( loaded.reachedSanctuary );
		assertTrue( loaded.talkedClerk );
		assertTrue( loaded.enteredLair );
		assertTrue( loaded.tookPortal );
		assertEquals( 5, loaded.pages );
	}

	@Test
	void aMissingKeyIsMigratedFromTheOldSave() {
		boolean[] migrated = GuideRules.migrate( 2, 2, true, true, 3 );

		GuideState loaded = GuideState.load( new Bundle(), migrated );

		assertTrue( loaded.reachedSanctuary );
		assertTrue( loaded.enteredLair );
		assertTrue( loaded.tookPortal );
		assertEquals( GuideRules.PAGES, loaded.pages );
	}

	@Test
	void aMissingKeyForANewCharacterStartsAtThePageOne() {
		GuideState loaded = GuideState.load( new Bundle(), GuideRules.migrate( -1, -1, false, false, 0 ) );

		assertEquals( 1, loaded.pages );
	}

	@Test
	void milestonesFollowTheStateAndTheTwoLiveFacts() {
		GuideState state = new GuideState();
		state.enteredLair = true;

		boolean[] m = state.milestones( true, false );

		assertEquals( GuideRules.MILESTONES, m.length );
		assertFalse( m[0] );
		assertTrue( m[2] );
		assertTrue( m[3] );
		assertFalse( m[4] );
		assertFalse( m[5] );
	}

	@Test
	void anOldBundleWithoutPagesKeepsOnePage() {
		Bundle inner = new Bundle();
		inner.put( "reached_sanctuary", true );
		GuideState state = new GuideState();
		state.restoreFromBundle( inner );

		assertTrue( state.reachedSanctuary );
		assertEquals( 1, state.pages );
	}

	@Test
	void anOldBundleLosesTheRemovedGearPage() {
		//saved before the gear step went: its page 0 was the gear page, so every page index moves down one
		Bundle inner = new Bundle();
		inner.put( "pages", 4 );
		GuideState state = new GuideState();
		state.restoreFromBundle( inner );

		assertEquals( 3, state.pages );
	}

	@Test
	void anOldBundleWithTheMostPagesIsClamped() {
		Bundle inner = new Bundle();
		inner.put( "pages", 7 );
		GuideState state = new GuideState();
		state.restoreFromBundle( inner );

		assertEquals( GuideRules.PAGES, state.pages );
	}
}
