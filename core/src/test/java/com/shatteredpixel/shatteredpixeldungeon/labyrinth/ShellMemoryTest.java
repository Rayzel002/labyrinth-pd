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

class ShellMemoryTest {

	@Test
	void firstHitPerEnemyHalved() {
		ShellMemory memory = new ShellMemory();
		assertEquals( 7, memory.reduce( 7, 10, 1, 3 ) );
	}

	@Test
	void secondHitFull() {
		ShellMemory memory = new ShellMemory();
		memory.reduce( 7, 10, 1, 3 );
		assertEquals( 10, memory.reduce( 7, 10, 1, 3 ) );
	}

	@Test
	void hermitHalvesTwo() {
		ShellMemory memory = new ShellMemory();
		assertEquals( 5, memory.reduce( 7, 8, 2, 3 ) );
		assertEquals( 5, memory.reduce( 7, 8, 2, 3 ) );
		assertEquals( 8, memory.reduce( 7, 8, 2, 3 ) );
	}

	@Test
	void enemiesTrackedSeparately() {
		ShellMemory memory = new ShellMemory();
		memory.reduce( 1, 10, 1, 3 );
		assertEquals( 7, memory.reduce( 2, 10, 1, 3 ) );
		assertEquals( 10, memory.reduce( 1, 10, 1, 3 ) );
	}

	@Test
	void smallHitsStillCountAndNeverGoNegative() {
		ShellMemory memory = new ShellMemory();
		assertEquals( 0, memory.reduce( 3, 1, 1, 3 ) );
		assertEquals( 0, memory.reduce( 3, 0, 1, 3 ) );
		assertEquals( 4, memory.reduce( 3, 4, 1, 3 ) );
	}

	@Test
	void arraysRoundTripAndClearForgets() {
		ShellMemory memory = new ShellMemory();
		memory.reduce( 5, 10, 2, 3 );
		ShellMemory copy = new ShellMemory();
		copy.restore( memory.ids(), memory.counts() );
		assertEquals( 7, copy.reduce( 5, 10, 2, 3 ) );
		assertEquals( 10, copy.reduce( 5, 10, 2, 3 ) );
		copy.clear();
		assertEquals( 7, copy.reduce( 5, 10, 2, 3 ) );
	}
}
