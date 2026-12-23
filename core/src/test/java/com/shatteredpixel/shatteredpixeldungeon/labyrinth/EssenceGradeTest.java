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

class EssenceGradeTest {

	@Test
	void rangesMatchTable() {
		assertRanges( EssenceGrade.G9, 6, 10, 1, 2, 1, 1, 1, 1, 1, 2 );
		assertRanges( EssenceGrade.G8, 9, 15, 1, 3, 1, 2, 1, 2, 1, 2 );
		assertRanges( EssenceGrade.G7_RARE, 14, 20, 2, 5, 2, 3, 2, 3, 1, 1 );
		assertRanges( EssenceGrade.G7_GUARDIAN, 20, 30, 3, 8, 3, 5, 3, 5, 0, 0 );
	}

	@Test
	void guardianHasNoPenalty() {
		assertFalse( EssenceGrade.G7_GUARDIAN.hasPenalty() );
		assertTrue( EssenceGrade.G8.hasPenalty() );
	}

	private static void assertRanges( EssenceGrade grade, int hpLo, int hpHi, int accLo, int accHi, int armLo,
			int armHi, int dmgLo, int dmgHi, int penLo, int penHi ) {
		assertEquals( hpLo, grade.min( EssenceStat.HP ) );
		assertEquals( hpHi, grade.max( EssenceStat.HP ) );
		for (EssenceStat stat : new EssenceStat[]{ EssenceStat.ACCURACY, EssenceStat.EVASION }) {
			assertEquals( accLo, grade.min( stat ) );
			assertEquals( accHi, grade.max( stat ) );
		}
		assertEquals( armLo, grade.min( EssenceStat.ARMOR ) );
		assertEquals( armHi, grade.max( EssenceStat.ARMOR ) );
		assertEquals( dmgLo, grade.min( EssenceStat.DAMAGE ) );
		assertEquals( dmgHi, grade.max( EssenceStat.DAMAGE ) );
		assertEquals( penLo, grade.penaltyMin() );
		assertEquals( penHi, grade.penaltyMax() );
	}
}
