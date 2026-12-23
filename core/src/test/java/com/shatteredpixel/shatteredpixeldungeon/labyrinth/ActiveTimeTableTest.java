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

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

//The approved time table of the actives (Slice A).
class ActiveTimeTableTest {

	private static final Set<EssenceActive> INSTANT = EnumSet.of( EssenceActive.BRAND_THROW,
			EssenceActive.BRAND_THROW_WIDE, EssenceActive.BRAND_LAYING, EssenceActive.SWAP );
	private static final Set<EssenceActive> HALF = EnumSet.of( EssenceActive.STRIKE, EssenceActive.CLAW_RUSH,
			EssenceActive.MOMENTUM_CHARGE, EssenceActive.BURROW );

	@Test
	void everyActiveHasTheApprovedTime() {
		for (EssenceActive active : EssenceActive.values()) {
			float expected = INSTANT.contains( active ) ? 0f : HALF.contains( active ) ? 0.5f
					: active == EssenceActive.PUMP_UP ? 2f : 1f;
			assertEquals( expected, active.time, active.name() );
		}
	}

	@Test
	void tableCoversAllNamedActives() {
		assertEquals( 4, INSTANT.size() );
		assertEquals( 4, HALF.size() );
		assertEquals( true, Arrays.asList( EssenceActive.values() ).containsAll( INSTANT ) );
	}
}
