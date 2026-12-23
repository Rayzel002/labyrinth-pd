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

class EssenceStatsTest {

	@Test
	void plusAddsPerStat() {
		EssenceStats a = EssenceStats.of( 5, 1, -2, 0, 3 );
		EssenceStats b = EssenceStats.of( 4, 2, 1, 1, -1 );
		EssenceStats sum = a.plus( b );
		assertEquals( 9, sum.get( EssenceStat.HP ) );
		assertEquals( 3, sum.get( EssenceStat.ACCURACY ) );
		assertEquals( -1, sum.get( EssenceStat.EVASION ) );
		assertEquals( 1, sum.get( EssenceStat.ARMOR ) );
		assertEquals( 2, sum.get( EssenceStat.DAMAGE ) );
		assertEquals( 5, a.get( EssenceStat.HP ) );
	}

	@Test
	void zeroIsZero() {
		for (EssenceStat stat : EssenceStat.values()) {
			assertEquals( 0, EssenceStats.ZERO.get( stat ) );
		}
		assertEquals( EssenceStats.of( 1, 2, 3, 4, 5 ), EssenceStats.of( 1, 2, 3, 4, 5 ).plus( EssenceStats.ZERO ) );
	}
}
