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

class StrikeRulesTest {

	@Test
	void lungesAtLeastTwoTiles() {
		assertEquals( 2, StrikeRules.tiles( 0 ) );
		assertEquals( 2, StrikeRules.tiles( 1 ) );
	}

	@Test
	void spendsAllMomentumUpToMax() {
		assertEquals( 3, StrikeRules.tiles( 3 ) );
		assertEquals( MomentumRules.MAX, StrikeRules.tiles( 99 ) );
	}

	@Test
	void brandsRoundUpCappedAtTwo() {
		assertEquals( 0, StrikeRules.brands( 0 ) );
		assertEquals( 1, StrikeRules.brands( 1 ) );
		assertEquals( 1, StrikeRules.brands( 2 ) );
		assertEquals( 2, StrikeRules.brands( 3 ) );
		assertEquals( 2, StrikeRules.brands( 4 ) );
		assertEquals( 2, StrikeRules.brands( 9 ) );
		assertEquals( 0, StrikeRules.brands( -2 ) );
	}

	@Test
	void onlyAnEnemyAtTheEndMakesABite() {
		int open = MomentumRules.OPEN;
		assertTrue( StrikeRules.bites( MomentumRules.planCharge( new int[]{ 0, open, MomentumRules.CHAR }, 3 ) ) );
		assertFalse( StrikeRules.bites( MomentumRules.planCharge( new int[]{ 0, open, open }, 3 ) ) );
		assertFalse( StrikeRules.bites( MomentumRules.planCharge( new int[]{ 0, MomentumRules.WALL }, 3 ) ) );
		assertFalse( StrikeRules.bites( MomentumRules.planCharge( new int[]{ 0, open, MomentumRules.STOP }, 3 ) ) );
		assertFalse( StrikeRules.bites( MomentumRules.planCharge( new int[]{ 0, MomentumRules.CHAR }, 3 ) ) );
	}
}
