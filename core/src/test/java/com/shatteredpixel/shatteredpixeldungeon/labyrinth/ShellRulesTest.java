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

class ShellRulesTest {

	@Test
	void rollRangeIsOneToFour() {
		assertEquals( 1, ShellRules.MIN_ROLL );
		assertEquals( 4, ShellRules.MAX_ROLL );
	}

	@Test
	void shellTakesTheRolledFlatAmountOff() {
		assertEquals( 7, ShellRules.reduce( 10, 3 ) );
		assertEquals( 99, ShellRules.reduce( 100, 1 ) );
		assertEquals( 96, ShellRules.reduce( 100, 4 ) );
	}

	@Test
	void neverBelowZero() {
		assertEquals( 0, ShellRules.reduce( 2, 4 ) );
		assertEquals( 0, ShellRules.reduce( 0, 3 ) );
		assertEquals( 0, ShellRules.reduce( -5, 3 ) );
	}

	@Test
	void aBadRollNeverAddsDamage() {
		assertEquals( 10, ShellRules.reduce( 10, -2 ) );
	}
}
