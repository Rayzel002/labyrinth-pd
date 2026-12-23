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

class EssenceSourceTest {

	@Test
	void chancesMatchDesign() {
		assertChances( EssenceSource.RAT, 0.08f, 0.50f );
		assertChances( EssenceSource.GNOLL, 0.08f, 0.50f );
		assertChances( EssenceSource.SNAKE, 0.08f, 0.50f );
		assertChances( EssenceSource.CRAB, 0.08f, 0.50f );
		assertChances( EssenceSource.SWARM, 0.08f, 0.50f );
		assertChances( EssenceSource.SLIME, 0.08f, 0.50f );
		for (EssenceSource rare : new EssenceSource[]{ EssenceSource.ALBINO, EssenceSource.GNOLL_EXILE,
				EssenceSource.HERMIT_CRAB, EssenceSource.CAUSTIC_SLIME }) {
			assertChances( rare, 0.08f, 0.50f );
		}
		assertChances( EssenceSource.GOO, 1f, 1f );
	}

	@Test
	void ramBeetleIsCrabFamilyG8() {
		assertEquals( EssenceFamily.CRAB, EssenceSource.RAM_BEETLE.family );
		assertEquals( EssenceGrade.G8, EssenceSource.RAM_BEETLE.grade );
		assertChances( EssenceSource.RAM_BEETLE, 0.08f, 0.50f );
		assertFalse( EssenceSource.RAM_BEETLE.strongRider() );
	}

	@Test
	void lampreyIsSnakeFamilyG8() {
		assertEquals( EssenceFamily.SNAKE, EssenceSource.LAMPREY.family );
		assertEquals( EssenceGrade.G8, EssenceSource.LAMPREY.grade );
		assertChances( EssenceSource.LAMPREY, 0.08f, 0.50f );
		assertFalse( EssenceSource.LAMPREY.strongRider() );
	}

	@Test
	void rareFormsShareFamily() {
		assertEquals( EssenceFamily.RAT, EssenceSource.ALBINO.family );
		assertEquals( EssenceFamily.GNOLL, EssenceSource.GNOLL_EXILE.family );
		assertEquals( EssenceFamily.CRAB, EssenceSource.HERMIT_CRAB.family );
		assertEquals( EssenceFamily.SLIME, EssenceSource.CAUSTIC_SLIME.family );
		assertEquals( EssenceFamily.GOO, EssenceSource.GOO.family );
		assertTrue( EssenceSource.HERMIT_CRAB.strongRider() );
		assertFalse( EssenceSource.CRAB.strongRider() );
		assertFalse( EssenceSource.GOO.strongRider() );
	}

	@Test
	void brandTickIsGnollG9() {
		assertEquals( EssenceFamily.GNOLL, EssenceSource.BRAND_TICK.family );
		assertEquals( EssenceGrade.G9, EssenceSource.BRAND_TICK.grade );
		assertChances( EssenceSource.BRAND_TICK, 0.08f, 0.50f );
	}

	@Test
	void gradesFollowTheSet() {
		assertEquals( EssenceGrade.G9, EssenceSource.RAT.grade );
		assertEquals( EssenceGrade.G9, EssenceSource.SNAKE.grade );
		assertEquals( EssenceGrade.G8, EssenceSource.GNOLL.grade );
		assertEquals( EssenceGrade.G7_RARE, EssenceSource.GNOLL_EXILE.grade );
		assertEquals( EssenceGrade.G7_GUARDIAN, EssenceSource.GOO.grade );
	}

	@Test
	void sourceKeysEqualV1Names() {
		String[] v1 = { "RAT", "SNAKE", "GNOLL", "CRAB", "SWARM", "SLIME", "ALBINO", "GNOLL_EXILE", "HERMIT_CRAB",
				"CAUSTIC_SLIME", "GOO" };
		assertEquals( v1.length + 3 + 6, EssenceSource.values().length );
		for (String key : v1) {
			assertEquals( key, EssenceSource.fromKey( key ).key() );
		}
		assertEquals( null, EssenceSource.fromKey( "NOPE" ) );
		assertEquals( null, EssenceSource.fromKey( null ) );
	}

	private static void assertChances( EssenceSource source, float normal, float first ) {
		assertEquals( normal, source.normalChance, 0.0001f, source.key() );
		assertEquals( first, source.firstChance, 0.0001f, source.key() );
	}
}
