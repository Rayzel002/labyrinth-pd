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

class DiveLootTest {

	@Test
	void unitsToDropClampsToQuantity() {
		assertEquals( 3, DiveLoot.unitsToDrop( 5, 3 ) );
		assertEquals( 5, DiveLoot.unitsToDrop( 5, 9 ) );
		assertEquals( 0, DiveLoot.unitsToDrop( 0, 4 ) );
	}

	@Test
	void zeroFoundDropsNothing() {
		assertEquals( 0, DiveLoot.unitsToDrop( 7, 0 ) );
		assertEquals( 0, DiveLoot.unitsToDrop( 7, -2 ) );
	}

	@Test
	void mergeAddsFoundCounts() {
		assertEquals( 5, DiveLoot.merge( 2, 3 ) );
		assertEquals( 3, DiveLoot.merge( 0, 3 ) );
		assertEquals( 2, DiveLoot.merge( 2, 0 ) );
	}

	@Test
	void splitMovesFoundUnitsFirst() {
		assertEquals( 2, DiveLoot.splitShare( 3, 2 ) );
		assertEquals( 3, DiveLoot.splitShare( 3, 8 ) );
		assertEquals( 0, DiveLoot.splitShare( 0, 4 ) );
	}

	@Test
	void splitShareIgnoresNegativeInput() {
		assertEquals( 0, DiveLoot.splitShare( -1, 2 ) );
		assertEquals( 0, DiveLoot.splitShare( 3, -2 ) );
	}

	@Test
	void unitsToDropNeverExceedsQuantityWhenFoundCountIsLarger() {
		assertEquals( 2, DiveLoot.unitsToDrop( 2, 50 ) );
		assertEquals( 1, DiveLoot.unitsToDrop( 1, 2 ) );
	}
}
