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

class GnawRulesTest {

	@Test
	void stacksPerConsecutiveHit() {
		int stacks = GnawRules.advance( 0, false );
		assertEquals( 0, GnawRules.bonus( 0, false ), "the first hit has no bonus" );
		assertEquals( 1, stacks );
		assertEquals( 1, GnawRules.bonus( stacks, false ), "the second hit adds 1" );
		stacks = GnawRules.advance( stacks, true );
		assertEquals( 2, GnawRules.bonus( stacks, false ) );
		stacks = GnawRules.advance( stacks, true );
		assertEquals( 3, GnawRules.bonus( stacks, false ) );
	}

	@Test
	void capsAtThreeOrFiveAlbino() {
		assertEquals( 3, GnawRules.bonus( 9, false ) );
		assertEquals( 5, GnawRules.bonus( 9, true ) );
		assertEquals( 4, GnawRules.bonus( 4, true ) );
		int stacks = 0;
		for (int i = 0; i < 20; i++) stacks = GnawRules.advance( stacks, true );
		assertEquals( GnawRules.CAP_ALBINO, stacks );
	}

	@Test
	void resetsOnMissOrNewTargetOrGap() {
		float attack = 1f;
		assertTrue( GnawRules.continuing( 7, 7, 1f, attack ), "the very next attack" );
		assertTrue( GnawRules.continuing( 7, 7, 0f, attack ), "a flurry in one action" );
		assertFalse( GnawRules.continuing( 7, 8, 1f, attack ), "a different target" );
		assertFalse( GnawRules.continuing( 7, 7, 2f, attack ), "a missed turn leaves a gap" );
		assertFalse( GnawRules.continuing( -1, 7, 1f, attack ), "nothing was hit before" );
		assertEquals( 1, GnawRules.advance( 3, false ) );
	}

	@Test
	void slowWeaponsKeepTheirChain() {
		assertTrue( GnawRules.continuing( 7, 7, 2f, 2f ) );
		assertFalse( GnawRules.continuing( 7, 7, 4f, 2f ) );
	}

	@Test
	void negativeStacksGiveNothing() {
		assertEquals( 0, GnawRules.bonus( -2, false ) );
	}
}
