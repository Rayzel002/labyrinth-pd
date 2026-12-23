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

class TeleportBackTest {

	@Test
	void nothingRememberedMeansNoCell() {
		assertEquals( -1, new TeleportBack().take( 1, 50 ) );
	}

	@Test
	void takeReturnsTheCellBeforeTheTeleport() {
		TeleportBack back = new TeleportBack();
		back.remember( 1, 40 );
		assertEquals( 40, back.take( 1, 90 ) );
	}

	@Test
	void takingTwiceGoesBackAndForth() {
		TeleportBack back = new TeleportBack();
		back.remember( 1, 40 );
		assertEquals( 40, back.take( 1, 90 ) );
		assertEquals( 90, back.take( 1, 40 ) );
	}

	@Test
	void anotherFloorForgetsTheOldCell() {
		TeleportBack back = new TeleportBack();
		back.remember( 1, 40 );
		assertEquals( -1, back.take( 2, 90 ) );
	}

	@Test
	void newerTeleportReplacesOlder() {
		TeleportBack back = new TeleportBack();
		back.remember( 5, 10 );
		back.remember( 5, 20 );
		assertEquals( 20, back.take( 5, 99 ) );
	}

	@Test
	void peekDoesNotSwapAndClearForgets() {
		TeleportBack back = new TeleportBack();
		back.remember( 3, 7 );
		assertEquals( 7, back.peek( 3 ) );
		assertEquals( 7, back.peek( 3 ) );
		assertEquals( -1, back.peek( 4 ) );
		back.clear();
		assertEquals( -1, back.peek( 3 ) );
	}
}
