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
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class EssenceOrderTest {

	private static EssenceState stateOf( EssenceType... types ) {
		EssenceState state = new EssenceState();
		for (EssenceType type : types) state.absorb( type, EssenceRules.MAX_SLOTS );
		return state;
	}

	@Test
	void emptyStateHasNoActives() {
		assertTrue( EssenceOrder.all( new EssenceState() ).isEmpty() );
	}

	@Test
	void slotsInOrderThenEachEssencesActivesAsDeclared() {
		EssenceState state = stateOf( EssenceType.GOO_RAINBOW, EssenceType.CRAB_GREEN, EssenceType.SNAKE_BANDED );
		List<EssenceOrder.Ref> list = EssenceOrder.all( state );
		int at = 0;
		for (int slot = 0; slot < 3; slot++) {
			EssenceType type = state.slot( slot ).type();
			for (EssenceActive active : EssenceOrder.activesOf( type )) {
				assertEquals( slot, list.get( at ).slot );
				assertEquals( type, list.get( at ).type );
				assertEquals( active, list.get( at ).active );
				at++;
			}
		}
		assertEquals( at, list.size() );
	}

	@Test
	void activesOfIsTheDeclaredOrder() {
		assertEquals( EssenceType.GOO_RAINBOW.actives(), EssenceOrder.activesOf( EssenceType.GOO_RAINBOW ) );
	}
}
