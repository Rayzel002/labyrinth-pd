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

class GuideRulesTest {

	private static boolean[] only( int... done ) {
		boolean[] milestones = new boolean[GuideRules.MILESTONES];
		for (int i : done) milestones[i] = true;
		return milestones;
	}

	@Test
	void noMilestoneIsTheFirstStep() {
		assertEquals( GuideRules.GATE, GuideRules.step( only() ) );
	}

	@Test
	void eachMilestoneMovesToTheNextStep() {
		for (int i = 0; i < GuideRules.MILESTONES; i++) {
			assertEquals( i + 1, GuideRules.step( only( i ) ), "milestone " + i );
		}
		assertEquals( GuideRules.DONE, GuideRules.step( only( 5 ) ) );
	}

	@Test
	void aLaterMilestoneAloneImpliesItsStep() {
		assertEquals( GuideRules.ABSORB, GuideRules.step( only( 3 ) ) );
		assertEquals( GuideRules.PORTAL, GuideRules.step( only( 0, 4 ) ) );
	}

	@Test
	void aSanctuaryResetFallsBackToTheBeastStep() {
		//killed and core cleared, but the lair was entered
		assertEquals( GuideRules.BEAST, GuideRules.step( only( 0, 1, 2 ) ) );
	}

	@Test
	void stepsRunFromTheGateToDoneWithNoGearStep() {
		assertEquals( 0, GuideRules.GATE );
		assertEquals( 6, GuideRules.DONE );
		assertEquals( 6, GuideRules.PAGES );
		assertEquals( 6, GuideRules.MILESTONES );
	}

	@Test
	void pagesUnlockOneAheadOfTheStepAndNeverDrop() {
		assertEquals( 1, GuideRules.pages( 0, GuideRules.GATE ) );
		assertEquals( 3, GuideRules.pages( 0, GuideRules.CLERK + 1 ) );
		assertEquals( 6, GuideRules.pages( 0, GuideRules.DONE ) );
		assertEquals( 6, GuideRules.pages( 0, 99 ) );
		assertEquals( 5, GuideRules.pages( 5, GuideRules.GATE ) );
	}

	@Test
	void anOldCharacterWithAClassCoreAndDivesIsDone() {
		boolean[] m = GuideRules.migrate( 2, 2, true, true, 3 );

		assertEquals( GuideRules.DONE, GuideRules.step( m ) );
	}

	@Test
	void anOldCharacterWithNothingStartsAtTheGate() {
		assertEquals( GuideRules.GATE, GuideRules.step( GuideRules.migrate( -1, -1, false, false, 0 ) ) );
	}

	@Test
	void anOldCharacterInsideALairIsAtTheBeastStep() {
		assertEquals( GuideRules.BEAST, GuideRules.step( GuideRules.migrate( -1, 1, false, false, 0 ) ) );
	}

	@Test
	void anOldCharacterWithACoreButNoDiveIsAtThePortal() {
		assertEquals( GuideRules.PORTAL, GuideRules.step( GuideRules.migrate( 1, 1, true, true, 0 ) ) );
	}

	@Test
	void migrateGivesOneEntryPerMilestone() {
		assertEquals( GuideRules.MILESTONES, GuideRules.migrate( 0, 0, true, true, 1 ).length );
	}
}
