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

import org.junit.jupiter.api.Test;

class DebugJumpTest {

	@Test
	void targetsAreTownThenFloorsOneToFive() {
		assertArrayEquals( new int[]{ 0, 1, 2, 3, 4, 5 }, DebugJump.targets() );
	}

	@Test
	void townAndFloorsAreValidTargets() {
		for (int depth = 0; depth <= 5; depth++) {
			assertTrue( DebugJump.isTarget( depth ), "depth " + depth );
		}
	}

	@Test
	void depthsOutsideTheRegionAreRejected() {
		assertFalse( DebugJump.isTarget( -1 ) );
		assertFalse( DebugJump.isTarget( 6 ) );
		assertFalse( DebugJump.isTarget( Integer.MAX_VALUE ) );
		assertFalse( DebugJump.isTarget( Integer.MIN_VALUE ) );
	}

	@Test
	void returnedTargetsCannotBeUsedToChangeTheList() {
		DebugJump.targets()[0] = 99;
		assertEquals( 0, DebugJump.targets()[0] );
	}

	@Test
	void labelsNameTownAndTheBossFloor() {
		assertEquals( "town", DebugJump.labelKey( 0 ) );
		assertEquals( "floor", DebugJump.labelKey( 3 ) );
		assertEquals( "boss", DebugJump.labelKey( 5 ) );
	}

	@Test
	void strongestPicksTheHighestScoreAndTheFirstOnATie() {
		assertEquals( 2, DebugJump.strongest( new int[]{ 5, 9, 12, 12, 1 } ) );
	}

	@Test
	void strongestOfNothingIsMinusOne() {
		assertEquals( -1, DebugJump.strongest( new int[0] ) );
	}

	@Test
	void bossesOutrankAnyOrdinaryMob() {
		assertTrue( DebugJump.score( 1, true ) > DebugJump.score( 100000, false ) );
		assertEquals( 40, DebugJump.score( 40, false ) );
	}

	@Test
	void f9AndGraveOpenTheMenuAndNothingElseDoes() {
		assertTrue( DebugJump.isOpenKey( com.badlogic.gdx.Input.Keys.F9 ) );
		assertTrue( DebugJump.isOpenKey( com.badlogic.gdx.Input.Keys.GRAVE ) );
		assertFalse( DebugJump.isOpenKey( com.badlogic.gdx.Input.Keys.F8 ) );
	}

	@Test
	void travelLabelNamesABossOnlyWhenOneIsPresent() {
		assertEquals( "tp_boss", DebugJump.strongestLabelKey( true ) );
		assertEquals( "tp_strongest", DebugJump.strongestLabelKey( false ) );
	}
}
