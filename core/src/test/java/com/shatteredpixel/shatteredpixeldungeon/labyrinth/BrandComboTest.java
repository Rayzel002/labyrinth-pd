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

class BrandComboTest {

	private static int[] stacks( int gnoll, int snake, int swarm, int caustic ) {
		int[] out = new int[BrandFamily.values().length];
		out[BrandFamily.GNOLL.ordinal()] = gnoll;
		out[BrandFamily.SNAKE.ordinal()] = snake;
		out[BrandFamily.SWARM.ordinal()] = swarm;
		out[BrandFamily.CAUSTIC.ordinal()] = caustic;
		return out;
	}

	@Test
	void snakeAndGnollBleedThreePerSharedStack() {
		assertEquals( 3, BrandRules.combo( stacks( 1, 1, 0, 0 ) ) );
		assertEquals( 6, BrandRules.combo( stacks( 2, 3, 0, 0 ) ) );
	}

	@Test
	void oneFamilyAloneNoCombo() {
		assertEquals( 0, BrandRules.combo( stacks( 3, 0, 0, 0 ) ) );
		assertEquals( 0, BrandRules.combo( stacks( 0, 3, 0, 0 ) ) );
	}

	@Test
	void swarmAndCausticHooksAreEmpty() {
		assertEquals( 0, BrandRules.combo( stacks( 0, 0, 3, 3 ) ) );
		assertEquals( 0, BrandRules.combo( stacks( 0, 0, 2, 1 ) ) );
		assertEquals( 0, BrandRules.combo( stacks( 0, 1, 3, 0 ) ) );
	}

	@Test
	void nullOrShortArrayNoCombo() {
		assertEquals( 0, BrandRules.combo( null ) );
		assertEquals( 0, BrandRules.combo( new int[0] ) );
	}

	@Test
	void snakePoisonTwoTurnsPerStack() {
		assertEquals( 3, BrandRules.poisonTurns( BrandFamily.SNAKE, 1 ) );
		assertEquals( 9, BrandRules.poisonTurns( BrandFamily.SNAKE, 3 ) );
		assertEquals( 0, BrandRules.poisonTurns( BrandFamily.GNOLL, 3 ) );
		assertEquals( 0, BrandRules.poisonTurns( BrandFamily.SNAKE, 0 ) );
	}

	@Test
	void snakeBleedsOnlyAtThree() {
		assertTrue( BrandRules.bleeds( BrandFamily.SNAKE, 3 ) );
		assertFalse( BrandRules.bleeds( BrandFamily.SNAKE, 2 ) );
		assertFalse( BrandRules.bleeds( BrandFamily.GNOLL, 3 ) );
	}

	@Test
	void snakeDoesNoDirectDamage() {
		assertEquals( 0, BrandRules.detonateDamage( BrandFamily.SNAKE, 3 ) );
	}
}
