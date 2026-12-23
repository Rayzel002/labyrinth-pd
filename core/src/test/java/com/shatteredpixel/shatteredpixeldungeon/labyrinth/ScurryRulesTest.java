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

class ScurryRulesTest {

	private static final int W = 10;
	private static final int HERO = 55;

	@Test
	void twoPerTileOnlyWhenMovingAwayFromAdjacentEnemy() {
		assertEquals( 2, ScurryRules.gain( HERO, HERO - 1, W, new int[]{ HERO + 1 } ), "enemy east, step west" );
		assertEquals( 2, ScurryRules.gain( HERO, HERO - W - 1, W, new int[]{ HERO + 1 } ), "away diagonally" );
		assertEquals( 1, ScurryRules.gain( HERO, HERO - 1, W, new int[]{ HERO + 6 } ), "enemy not adjacent" );
		assertEquals( 1, ScurryRules.gain( HERO, HERO + 1, W, new int[]{ HERO + 2 } ), "walking toward it" );
		assertEquals( 1, ScurryRules.gain( HERO, HERO - W, W, new int[]{ HERO + 1 } ), "still next to it" );
		assertEquals( 1, ScurryRules.gain( HERO, HERO - 1, W, new int[]{} ), "no enemies" );
		assertEquals( 1, ScurryRules.gain( HERO, HERO - 1, W, null ) );
		assertEquals( 1, ScurryRules.gain( -1, HERO, W, new int[]{ HERO + 1 } ), "not a walk" );
	}

	@Test
	void anyAdjacentEnemyCounts() {
		assertEquals( 2, ScurryRules.gain( HERO, HERO - 1, W, new int[]{ HERO + 9, HERO + 1 } ) );
	}

	@Test
	void gainIsTwo() {
		assertEquals( 2, ScurryRules.GAIN );
	}
}
