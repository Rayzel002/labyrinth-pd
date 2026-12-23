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

class ThrowCostTest {

	@Test
	void twoTilesAreFree() {
		assertEquals( 2, ThrowRules.FREE_TILES );
		assertEquals( 0, ThrowRules.cost( 0 ) );
		assertEquals( 0, ThrowRules.cost( 1 ) );
		assertEquals( 0, ThrowRules.cost( 2 ) );
	}

	@Test
	void everyExtraTileCostsOne() {
		assertEquals( 1, ThrowRules.cost( 3 ) );
		assertEquals( 2, ThrowRules.cost( 4 ) );
		assertEquals( 3, ThrowRules.cost( 5 ) );
	}

	@Test
	void farthestThrowIsFiveTiles() {
		assertEquals( 5, ThrowRules.MAX_TILES );
		assertEquals( 3, ThrowRules.cost( 9 ) );
		assertEquals( 0, ThrowRules.cost( -4 ) );
	}

	@Test
	void reachIsTheDistanceBetweenOneAndFive() {
		assertEquals( 1, ThrowRules.reach( 0 ) );
		assertEquals( 1, ThrowRules.reach( 1 ) );
		assertEquals( 4, ThrowRules.reach( 4 ) );
		assertEquals( 5, ThrowRules.reach( 12 ) );
	}

	@Test
	void whatSoulPowerCanBuy() {
		assertEquals( 2, ThrowRules.affordableTiles( 0 ) );
		assertEquals( 3, ThrowRules.affordableTiles( 1 ) );
		assertEquals( 5, ThrowRules.affordableTiles( 3 ) );
		assertEquals( 5, ThrowRules.affordableTiles( 40 ) );
		assertEquals( 2, ThrowRules.affordableTiles( -3 ) );
	}
}
