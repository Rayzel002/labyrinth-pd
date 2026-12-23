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

class RamBeetleRulesTest {

	private static final int W = 20;
	private static final int ME = 5 * W + 5;

	@Test
	void adjacentBeetleBacksOffOnceThenBites() {
		assertFalse( RamBeetleRules.bitesUpClose( true, 0 ), "first time adjacent: back off" );
		assertTrue( RamBeetleRules.bitesUpClose( true, 1 ), "followed after a back-off: bite" );
		assertTrue( RamBeetleRules.bitesUpClose( true, 3 ) );
		assertFalse( RamBeetleRules.bitesUpClose( false, 5 ), "never bites from a distance" );
	}

	@Test
	void lineUpRange2to5() {
		for (int d = 2; d <= 5; d++) {
			assertTrue( RamBeetleRules.linedUp( ME, ME + d, W ), "east " + d );
			assertTrue( RamBeetleRules.linedUp( ME, ME - d, W ), "west " + d );
			assertTrue( RamBeetleRules.linedUp( ME, ME + d * W, W ), "south " + d );
			assertTrue( RamBeetleRules.linedUp( ME, ME - d * W, W ), "north " + d );
			assertTrue( RamBeetleRules.linedUp( ME, ME + d * ( W + 1 ), W ), "south east " + d );
			assertTrue( RamBeetleRules.linedUp( ME, ME - d * ( W - 1 ), W ), "north east " + d );
		}
		assertFalse( RamBeetleRules.linedUp( ME, ME + 1, W ) );
		assertFalse( RamBeetleRules.linedUp( ME, ME, W ) );
		assertFalse( RamBeetleRules.linedUp( ME, ME + 6, W ) );
		assertFalse( RamBeetleRules.linedUp( ME, ME + 6 * W, W ) );
	}

	@Test
	void lineUpNeedsTheSameRowColumnOrDiagonal() {
		assertFalse( RamBeetleRules.linedUp( ME, ME + 2 * W + 1, W ) );
		assertFalse( RamBeetleRules.linedUp( ME, ME + 3 * W + 2, W ) );
		assertFalse( RamBeetleRules.linedUp( ME, ME + 4 * W - 1, W ) );
	}

	@Test
	void lineUpIgnoresRowWrap() {
		//cell 24 is on the next row from 19 even though 19 + 5 = 24
		assertFalse( RamBeetleRules.linedUp( 19, 24, W ) );
	}

	@Test
	void chargeDamagePerTile() {
		assertEquals( 0, RamBeetleRules.chargeBonus( 0 ) );
		assertEquals( 2, RamBeetleRules.chargeBonus( 1 ) );
		assertEquals( 8, RamBeetleRules.chargeBonus( 4 ) );
		assertEquals( 0, RamBeetleRules.chargeBonus( -3 ) );
	}

	@Test
	void wallStunTwoTurns() {
		assertEquals( 2, RamBeetleRules.WALL_STUN_TURNS );
	}

	@Test
	void chargeRunsAtMostEightTilesAndRestsAfterwards() {
		assertEquals( 8, RamBeetleRules.MAX_CHARGE );
		assertTrue( RamBeetleRules.COOLDOWN >= 1 );
	}

	@Test
	void numbersAreSlowAndTankyButWeakUpClose() {
		assertEquals( 0.75f, RamBeetleRules.SPEED, 0f );
		assertEquals( 24, RamBeetleRules.HP );
		assertEquals( 1, RamBeetleRules.ARMOR_MIN );
		assertEquals( 4, RamBeetleRules.ARMOR_MAX );
		assertEquals( 1, RamBeetleRules.MELEE_MIN );
		assertEquals( 3, RamBeetleRules.MELEE_MAX );
		assertEquals( 2, RamBeetleRules.CHARGE_MIN );
		assertEquals( 5, RamBeetleRules.CHARGE_MAX );
		assertEquals( 2, RamBeetleRules.DAMAGE_PER_TILE );
		assertTrue( RamBeetleRules.CHARGE_MIN > RamBeetleRules.MELEE_MIN );
		assertTrue( RamBeetleRules.CHARGE_MAX > RamBeetleRules.MELEE_MAX );
	}

	private static boolean always( int cell ) {
		return true;
	}

	private static final int LEN = W * W;

	@Test
	void lineUpCellPrefersDistanceThreeOrFour() {
		//enemy 3 east of ME's east neighbour... beetle at ME, enemy 2 east: stepping west gives distance 3
		int enemy = ME + 2;
		int cell = RamBeetleRules.bestLineUpCell( ME, enemy, W, LEN, RamBeetleRulesTest::always,
				RamBeetleRulesTest::always );
		assertEquals( ME - 1, cell );
		assertEquals( 3, Math.abs( cell % W - enemy % W ) );
	}

	@Test
	void lineUpCellFromAdjacentBacksOff() {
		int enemy = ME + 1;
		int cell = RamBeetleRules.bestLineUpCell( ME, enemy, W, LEN, RamBeetleRulesTest::always,
				RamBeetleRulesTest::always );
		assertTrue( cell >= 0 );
		assertTrue( RamBeetleRules.linedUp( cell, enemy, W ) );
		assertEquals( ME - 1, cell );
	}

	@Test
	void lineUpCellNeverAdjacentOrUnlined() {
		for (int enemy : new int[]{ ME + 2, ME + 2 * W + 1, ME + 3 * W + 2, ME + W, ME - W - 1, ME + 4 * W - 1 }) {
			int cell = RamBeetleRules.bestLineUpCell( ME, enemy, W, LEN, RamBeetleRulesTest::always,
					RamBeetleRulesTest::always );
			if (cell < 0) continue;
			assertTrue( RamBeetleRules.linedUp( cell, enemy, W ), "enemy " + enemy );
			int dx = Math.abs( cell % W - enemy % W );
			int dy = Math.abs( cell / W - enemy / W );
			assertTrue( Math.max( dx, dy ) >= 2, "enemy " + enemy );
		}
	}

	@Test
	void lineUpCellNeedsAClearLineAndAFreeStep() {
		int enemy = ME + 2;
		assertEquals( -1, RamBeetleRules.bestLineUpCell( ME, enemy, W, LEN, RamBeetleRulesTest::always,
				cell -> false ) );
		assertEquals( -1, RamBeetleRules.bestLineUpCell( ME, enemy, W, LEN, cell -> false,
				RamBeetleRulesTest::always ) );
		//west blocked: the next best lined-up step is used, or none
		int cell = RamBeetleRules.bestLineUpCell( ME, enemy, W, LEN, c -> c != ME - 1, RamBeetleRulesTest::always );
		assertTrue( cell != ME - 1 );
		if (cell >= 0) assertTrue( RamBeetleRules.linedUp( cell, enemy, W ) );
	}

	@Test
	void lineUpCellRanksThreeAndFourAboveTwoAndFive() {
		//enemy 4 east: stepping east gives 3 (best), stepping west gives 5; both lined up
		int enemy = ME + 4;
		assertEquals( ME + 1, RamBeetleRules.bestLineUpCell( ME, enemy, W, LEN, RamBeetleRulesTest::always,
				RamBeetleRulesTest::always ) );
		//east blocked: west (distance 5) still lines up
		assertEquals( ME - 1, RamBeetleRules.bestLineUpCell( ME, enemy, W, LEN, c -> c != ME + 1 && c != ME + W + 1
				&& c != ME - W + 1, RamBeetleRulesTest::always ) );
	}

	@Test
	void lineUpCellIgnoresGridEdges() {
		int corner = 0;
		int cell = RamBeetleRules.bestLineUpCell( corner, 2, W, LEN, RamBeetleRulesTest::always,
				RamBeetleRulesTest::always );
		assertTrue( cell == -1 || ( cell >= 0 && RamBeetleRules.linedUp( cell, 2, W ) ) );
		assertEquals( -1, RamBeetleRules.bestLineUpCell( -1, 5, W, LEN, RamBeetleRulesTest::always,
				RamBeetleRulesTest::always ) );
	}
}
