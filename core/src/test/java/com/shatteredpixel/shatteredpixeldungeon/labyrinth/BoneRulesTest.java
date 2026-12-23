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

class BoneRulesTest {

	@Test
	void burstIsFourPerStack() {
		assertEquals( 4, BoneRules.burst( 1 ) );
		assertEquals( 8, BoneRules.burst( 2 ) );
		assertEquals( 12, BoneRules.burst( 3 ) );
	}

	@Test
	void burstCapsAtThreeStacks() {
		assertEquals( 12, BoneRules.burst( 4 ) );
		assertEquals( 12, BoneRules.burst( 99 ) );
	}

	@Test
	void burstIsZeroWithoutStacks() {
		assertEquals( 0, BoneRules.burst( 0 ) );
		assertEquals( 0, BoneRules.burst( -2 ) );
	}

	@Test
	void armourIsAppliedTwiceAndNeverBelowZero() {
		assertEquals( 6, BoneRules.afterArmour( 12, 3, 3 ) );
		assertEquals( 0, BoneRules.afterArmour( 4, 5, 5 ) );
		assertEquals( 12, BoneRules.afterArmour( 12, 0, 0 ) );
		assertEquals( 0, BoneRules.afterArmour( 0, 1, 1 ) );
	}

	@Test
	void heroAndAlliesAreNeverHit() {
		assertTrue( BoneRules.hits( true, false ) );
		assertFalse( BoneRules.hits( true, true ) );
		assertFalse( BoneRules.hits( false, false ) );
		assertFalse( BoneRules.hits( false, true ) );
	}

	@Test
	void oneChainLinkPerTurn() {
		assertTrue( BoneRules.chainAllowed( -1, 5 ) );
		assertTrue( BoneRules.chainAllowed( 4, 5 ) );
		assertFalse( BoneRules.chainAllowed( 5, 5 ) );
	}

	@Test
	void stacksAddUp() {
		assertEquals( 3, BoneRules.stacks( 1, 1, 1 ) );
		assertEquals( 7, BoneRules.stacks( 3, 2, 2 ), "the cap is applied by burst" );
		assertEquals( 12, BoneRules.burst( BoneRules.stacks( 3, 2, 2 ) ) );
		assertEquals( 0, BoneRules.stacks( 0, 0, 0 ) );
		assertEquals( 0, BoneRules.stacks( 0, 0, 2 ), "cunning alone starts no burst" );
		assertEquals( 0, BoneRules.stacks( -1, 0, 0 ) );
	}
}
