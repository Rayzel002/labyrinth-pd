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

import org.junit.jupiter.api.Test;

class EssenceEffectsTest {

	@Test
	void armorNeverNegative() {
		assertEquals( 0, EssenceEffects.armorAdjusted( 2, -5 ) );
		assertEquals( 5, EssenceEffects.armorAdjusted( 2, 3 ) );
	}

	@Test
	void maxHpNeverBelowOne() {
		assertEquals( 1, EssenceEffects.maxHpAdjusted( 20, -50 ) );
		assertEquals( 28, EssenceEffects.maxHpAdjusted( 20, 8 ) );
	}

	@Test
	void noGoldBonusAnyType() {
		for (java.lang.reflect.Method method : EssenceEffects.class.getDeclaredMethods()) {
			assertFalse( method.getName().toLowerCase().contains( "gold" ), method.getName() );
		}
		for (EssenceType type : EssenceType.values()) {
			assertFalse( type.passive().name().equals( "SCAVENGER" ) || type.passive().name().equals( "EXILE_SIGHT" ) );
		}
	}
}
