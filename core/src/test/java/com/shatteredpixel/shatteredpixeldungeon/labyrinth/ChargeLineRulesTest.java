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

class ChargeLineRulesTest {

	private static final int W = 20;
	private static final int ME = 5 * W + 5;
	private static final int LEN = W * W;

	private static boolean always( int cell ) {
		return true;
	}

	@Test
	void linedUpHonoursTheGivenRange() {
		assertTrue( ChargeLineRules.linedUp( ME, ME + 6, W, 2, 6 ) );
		assertTrue( ChargeLineRules.linedUp( ME, ME + 2, W, 2, 6 ) );
		assertFalse( ChargeLineRules.linedUp( ME, ME + 1, W, 2, 6 ) );
		assertFalse( ChargeLineRules.linedUp( ME, ME + 7, W, 2, 6 ) );
	}

	@Test
	void linedUpNeedsRowColumnOrDiagonal() {
		assertTrue( ChargeLineRules.linedUp( ME, ME + 3 * W, W, 2, 6 ) );
		assertTrue( ChargeLineRules.linedUp( ME, ME + 3 * W + 3, W, 2, 6 ) );
		assertFalse( ChargeLineRules.linedUp( ME, ME + 3 * W + 2, W, 2, 6 ) );
		assertFalse( ChargeLineRules.linedUp( -1, ME, W, 2, 6 ) );
	}

	@Test
	void linedUpIgnoresRowWrap() {
		assertFalse( ChargeLineRules.linedUp( 19, 24, W, 2, 6 ) );
	}

	@Test
	void bestLineUpCellUsesTheGivenBestBand() {
		//enemy 5 east, band 5..6: stepping west gives 6 (in band) and east gives 4 (outside)
		int enemy = ME + 5;
		assertEquals( ME - 1, ChargeLineRules.bestLineUpCell( ME, enemy, W, LEN, 2, 6, 5, 6,
				ChargeLineRulesTest::always, ChargeLineRulesTest::always ) );
		//with the band 3..4 the east step wins
		assertEquals( ME + 1, ChargeLineRules.bestLineUpCell( ME, enemy, W, LEN, 2, 6, 3, 4,
				ChargeLineRulesTest::always, ChargeLineRulesTest::always ) );
	}

	@Test
	void bestLineUpCellNeedsAFreeStepAndClearLine() {
		int enemy = ME + 3;
		assertEquals( -1, ChargeLineRules.bestLineUpCell( ME, enemy, W, LEN, 2, 6, 3, 4,
				cell -> false, ChargeLineRulesTest::always ) );
		assertEquals( -1, ChargeLineRules.bestLineUpCell( ME, enemy, W, LEN, 2, 6, 3, 4,
				ChargeLineRulesTest::always, cell -> false ) );
		assertEquals( -1, ChargeLineRules.bestLineUpCell( -1, enemy, W, LEN, 2, 6, 3, 4,
				ChargeLineRulesTest::always, ChargeLineRulesTest::always ) );
	}

	private static int[] xy( int[] cells, int w ) {
		int[] out = new int[cells.length * 2];
		for (int i = 0; i < cells.length; i++) {
			out[2 * i] = cells[i] % w;
			out[2 * i + 1] = cells[i] / w;
		}
		return out;
	}

	@Test
	void pathRunsOntoTheBorderWall() {
		int[] path = ChargeLineRules.path( 2 * 10 + 2, 2 * 10 + 5, 10, 10, 20 );
		assertArrayEquals( new int[]{ 2, 2, 3, 2, 4, 2, 5, 2, 6, 2, 7, 2, 8, 2, 9, 2 }, xy( path, 10 ) );
	}

	@Test
	void pathStopsAtTheFirstBorderCell() {
		int[] path = ChargeLineRules.path( 2 * 10 + 2, 1 * 10 + 1, 10, 10, 20 );
		assertArrayEquals( new int[]{ 2, 2, 1, 1, 0, 0 }, xy( path, 10 ) );
	}

	@Test
	void pathCapsAtMaxTiles() {
		int[] path = ChargeLineRules.path( 2 * 10 + 2, 2 * 10 + 5, 10, 10, 3 );
		assertEquals( 4, path.length );
	}

	@Test
	void knightLineMatchesBallistica() {
		int[] path = ChargeLineRules.path( 1 * 10 + 1, 2 * 10 + 4, 10, 10, 3 );
		assertArrayEquals( new int[]{ 1, 1, 2, 1, 3, 2, 4, 2 }, xy( path, 10 ) );
	}

	@Test
	void pathNeverWrapsARow() {
		int[] path = ChargeLineRules.path( 3 * 10 + 7, 3 * 10 + 9, 10, 10, 20 );
		assertArrayEquals( new int[]{ 7, 3, 8, 3, 9, 3 }, xy( path, 10 ) );
	}
}
