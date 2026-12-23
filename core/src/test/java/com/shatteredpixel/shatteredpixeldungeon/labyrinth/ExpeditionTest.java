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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.watabou.utils.Bundle;

import org.junit.jupiter.api.Test;

class ExpeditionTest {

	@Test
	void freshStateHasNoDivesAndNoBody() {
		Expedition expedition = new Expedition();

		assertEquals( 0, expedition.divesStarted() );
		assertFalse( expedition.inDive() );
		assertFalse( expedition.hasBody() );
	}

	@Test
	void startingADiveCountsItAndMarksItInProgress() {
		Expedition expedition = new Expedition();

		expedition.startDive();

		assertEquals( 1, expedition.divesStarted() );
		assertTrue( expedition.inDive() );
	}

	@Test
	void startingADiveWhileOneIsInProgressIsRejected() {
		Expedition expedition = new Expedition();
		expedition.startDive();

		assertThrows( IllegalStateException.class, expedition::startDive );
	}

	@Test
	void returningAliveEndsTheDiveWithoutLeavingABody() {
		Expedition expedition = new Expedition();
		expedition.startDive();

		expedition.returnAlive();

		assertFalse( expedition.inDive() );
		assertFalse( expedition.hasBody() );
	}

	@Test
	void dyingEndsTheDiveAndRemembersWhereTheBodyLies() {
		Expedition expedition = new Expedition();
		expedition.startDive();

		expedition.die( 3, 0, 417 );

		assertFalse( expedition.inDive() );
		assertTrue( expedition.hasBody() );
		assertEquals( 3, expedition.bodyDepth() );
		assertEquals( 0, expedition.bodyBranch() );
		assertEquals( 417, expedition.bodyCell() );
	}

	@Test
	void dyingOutsideADiveIsRejected() {
		Expedition expedition = new Expedition();

		assertThrows( IllegalStateException.class, () -> expedition.die( 3, 0, 417 ) );
	}

	@Test
	void dyingAgainReplacesTheOldBody() {
		Expedition expedition = new Expedition();
		expedition.startDive();
		expedition.die( 3, 0, 417 );
		expedition.startDive();

		expedition.die( 2, 0, 88 );

		assertEquals( 2, expedition.bodyDepth() );
		assertEquals( 88, expedition.bodyCell() );
	}

	@Test
	void recoveringTheBodyClearsIt() {
		Expedition expedition = new Expedition();
		expedition.startDive();
		expedition.die( 3, 0, 417 );

		expedition.recoverBody();

		assertFalse( expedition.hasBody() );
	}

	@Test
	void stateSurvivesASaveAndLoad() {
		Expedition saved = new Expedition();
		saved.startDive();
		saved.die( 4, 1, 250 );
		saved.startDive();
		Bundle bundle = new Bundle();

		saved.storeInBundle( bundle );
		Expedition loaded = new Expedition();
		loaded.restoreFromBundle( bundle );

		assertEquals( 2, loaded.divesStarted() );
		assertTrue( loaded.inDive() );
		assertTrue( loaded.hasBody() );
		assertEquals( 4, loaded.bodyDepth() );
		assertEquals( 1, loaded.bodyBranch() );
		assertEquals( 250, loaded.bodyCell() );
	}

	@Test
	void loadingFromAnEmptyBundleGivesAFreshState() {
		Expedition loaded = new Expedition();
		loaded.startDive();

		loaded.restoreFromBundle( new Bundle() );

		assertEquals( 0, loaded.divesStarted() );
		assertFalse( loaded.inDive() );
		assertFalse( loaded.hasBody() );
	}

	@Test
	void placingTheBodyRecordsItWithoutEndingTheCurrentDive() {
		Expedition expedition = new Expedition();
		expedition.startDive();

		expedition.placeBody( 5, 0, 88 );

		assertTrue( expedition.inDive() );
		assertTrue( expedition.hasBody() );
		assertEquals( 88, expedition.bodyCell() );
	}
}
