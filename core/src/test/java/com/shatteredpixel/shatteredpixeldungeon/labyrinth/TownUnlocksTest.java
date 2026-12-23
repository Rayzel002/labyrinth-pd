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

class TownUnlocksTest {

	@Test
	void vialsOpenAfterTheFirstDiveEnds() {
		assertFalse( TownUnlocks.vialsOpen( 0, false ) );
		assertFalse( TownUnlocks.vialsOpen( 1, true ) );
		assertTrue( TownUnlocks.vialsOpen( 1, false ) );
		assertTrue( TownUnlocks.vialsOpen( 2, true ) );
	}

	@Test
	void forgeOpensWhenTheFirstBossHasFallen() {
		assertTrue( TownUnlocks.forgeOpen( true ) );
		assertFalse( TownUnlocks.forgeOpen( false ) );
	}

	@Test
	void clerkLineGrowsWithTheTown() {
		assertEquals( "line", TownUnlocks.clerkLineKey( false, false ) );
		assertEquals( "line_vials", TownUnlocks.clerkLineKey( true, false ) );
		assertEquals( "line_forge", TownUnlocks.clerkLineKey( true, true ) );
		assertEquals( "line_forge", TownUnlocks.clerkLineKey( false, true ) );
	}
}
