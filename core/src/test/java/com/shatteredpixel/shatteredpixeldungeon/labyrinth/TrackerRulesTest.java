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

class TrackerRulesTest {

	@Test
	void radiusZeroSixTen() {
		assertEquals( 0, TrackerRules.radius( false, false ) );
		assertEquals( 6, TrackerRules.radius( true, false ) );
		assertEquals( 10, TrackerRules.radius( false, true ) );
	}

	@Test
	void exileBeatsTan() {
		assertEquals( 10, TrackerRules.radius( true, true ) );
	}

	@Test
	void needsStacks() {
		assertFalse( TrackerRules.reveals( 1, 6, 0 ) );
		assertTrue( TrackerRules.reveals( 1, 6, 1 ) );
	}

	@Test
	void outsideRadiusHidden() {
		assertTrue( TrackerRules.reveals( 6, 6, 1 ) );
		assertFalse( TrackerRules.reveals( 7, 6, 3 ) );
		assertFalse( TrackerRules.reveals( 1, 0, 3 ) );
	}
}
