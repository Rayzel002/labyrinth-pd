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
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DrainRulesTest {

	@Test
	void takesATenthOfMaxHpRoundedUp() {
		assertEquals( 1, DrainRules.amount( 1, 8, 0, 0 ) );
		assertEquals( 2, DrainRules.amount( 1, 12, 0, 0 ) );
		assertEquals( 2, DrainRules.amount( 1, 15, 0, 0 ) );
		assertEquals( 3, DrainRules.amount( 1, 25, 0, 0 ) );
	}

	@Test
	void neverBelowTheBaseOrOne() {
		assertEquals( 3, DrainRules.amount( 3, 8, 0, 0 ) );
		assertEquals( 1, DrainRules.amount( 0, 0, 0, 0 ) );
		assertEquals( 1, DrainRules.amount( 1, -5, 0, 0 ) );
	}

	@Test
	void cappedAtThreeInTheSewers() {
		assertEquals( 3, DrainRules.amount( 1, 100, 0, 0 ) );
		assertEquals( 3, DrainRules.amount( 1, 100000, 0, 0 ) );
	}

	@Test
	void capGrowsTwoPerRegion() {
		assertEquals( 5, DrainRules.amount( 1, 100000, 1, 0 ) );
		assertEquals( 7, DrainRules.amount( 1, 100000, 2, 0 ) );
		assertEquals( 3, DrainRules.cap( -1 ), "no region yet counts as the sewers" );
	}

	@Test
	void eachTurnOfTheSameHoldDrainsOneLess() {
		assertEquals( 3, DrainRules.amount( 1, 100, 0, 0 ) );
		assertEquals( 2, DrainRules.amount( 1, 100, 0, 1 ) );
		assertEquals( 1, DrainRules.amount( 1, 100, 0, 2 ) );
		assertEquals( 1, DrainRules.amount( 1, 100, 0, 9 ), "never below 1" );
		assertEquals( 3, DrainRules.amount( 1, 100, 0, -4 ), "a bad turn count changes nothing" );
	}

	@Test
	void healsHalfOfWhatWasDrainedRoundedDown() {
		assertEquals( 1, DrainRules.heal( 3, 0, 100 ) );
		assertEquals( 2, DrainRules.heal( 4, 0, 100 ) );
		assertEquals( 0, DrainRules.heal( 1, 0, 100 ) );
		assertEquals( 0, DrainRules.heal( 0, 0, 100 ) );
		assertEquals( 0, DrainRules.heal( -3, 0, 100 ) );
	}

	@Test
	void oneHoldHealsAtMostAFifthOfMaxHp() {
		assertEquals( 2, DrainRules.heal( 6, 8, 50 ), "10 allowed, 8 already healed" );
		assertEquals( 0, DrainRules.heal( 6, 10, 50 ) );
		assertEquals( 0, DrainRules.heal( 6, 99, 50 ) );
		assertEquals( 0, DrainRules.heal( 6, 0, 0 ) );
		assertEquals( 4, DrainRules.heal( 100, 0, 20 ), "20 HP hero: at most 4 per hold" );
	}

	@Test
	void healEqualsHpActuallyRemoved() {
		assertEquals( 3, DrainRules.healed( 10, 7 ) );
		assertEquals( 0, DrainRules.healed( 10, 10 ) );
		assertEquals( 0, DrainRules.healed( 10, 12 ) );
		assertEquals( 4, DrainRules.healed( 4, -3 ) );
	}
}
