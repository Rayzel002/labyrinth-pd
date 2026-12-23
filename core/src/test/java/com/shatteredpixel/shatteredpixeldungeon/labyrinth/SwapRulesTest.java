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

class SwapRulesTest {

	private static SwapRules.Result check( int distance, boolean sight, boolean enemy, boolean boss, boolean miniboss,
			boolean immovable, boolean heroRooted, boolean targetStuck ) {
		return SwapRules.check( distance, sight, enemy, boss, miniboss, immovable, heroRooted, targetStuck, false, false );
	}

	private static SwapRules.Result plain( int distance, boolean sight ) {
		return check( distance, sight, true, false, false, false, false, false );
	}

	@Test
	void rangeTwoLineOfSight() {
		assertEquals( SwapRules.Result.OK, plain( 1, true ) );
		assertEquals( SwapRules.Result.OK, plain( 2, true ) );
		assertEquals( SwapRules.Result.TOO_FAR, plain( 3, true ) );
		assertEquals( SwapRules.Result.TOO_FAR, plain( 0, true ) );
		assertEquals( SwapRules.Result.NO_SIGHT, plain( 2, false ) );
	}

	@Test
	void refusesBossImmovableAlly() {
		assertEquals( SwapRules.Result.TOO_BIG, check( 1, true, true, true, false, false, false, false ) );
		assertEquals( SwapRules.Result.TOO_BIG, check( 1, true, true, false, true, false, false, false ) );
		assertEquals( SwapRules.Result.TOO_BIG, check( 1, true, true, false, false, true, false, false ) );
		assertEquals( SwapRules.Result.NOT_ENEMY, check( 1, true, false, false, false, false, false, false ) );
	}

	@Test
	void refusesWhenHeld() {
		assertEquals( SwapRules.Result.HERO_STUCK, check( 1, true, true, false, false, false, true, false ) );
	}

	@Test
	void refusesATargetThatCannotMove() {
		assertEquals( SwapRules.Result.TARGET_STUCK, check( 2, true, true, false, false, false, false, true ) );
	}

	@Test
	void refusesALandingOnAHazard() {
		assertEquals( SwapRules.Result.BAD_LANDING, SwapRules.check( 1, true, true, false, false, false, false, false, true, false ) );
	}

	@Test
	void refusesALargeTargetFromANarrowCell() {
		assertEquals( SwapRules.Result.TOO_NARROW, SwapRules.check( 1, true, true, false, false, false, false, false, false, true ) );
	}

	@Test
	void firstProblemWins() {
		assertEquals( SwapRules.Result.NOT_ENEMY, check( 5, false, false, true, true, true, true, true ) );
		assertEquals( SwapRules.Result.HERO_STUCK, check( 5, false, true, true, true, true, true, true ) );
	}

	@Test
	void costsTheTargetAFullTurn() {
		assertEquals( 1f, SwapRules.TARGET_DELAY );
		assertEquals( 2, SwapRules.RANGE );
	}
}
