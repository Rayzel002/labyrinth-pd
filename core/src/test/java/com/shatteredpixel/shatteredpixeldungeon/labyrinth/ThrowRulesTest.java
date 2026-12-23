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

import com.watabou.utils.Random;

import org.junit.jupiter.api.Test;

class ThrowRulesTest {

	@Test
	void aWallImpactStunsForOneTurn() {
		assertEquals( 1, ThrowRules.WALL_STUN_TURNS );
	}

	@Test
	void collidingWithACharacterStunsBothForOneTurn() {
		assertEquals( 1, ThrowRules.COLLISION_STUN_TURNS );
	}

	private static final int SIZE = 10;
	private static final int HERO = 99;

	//a straight path along cells 0..9, starting at cell 0
	private static final int[] PATH = { 0, 1, 2, 3, 4, 5, 6 };

	private static ThrowRules.ThrowPlan plan( int maxTiles, int solidCell, int occupiedCell, int heroCell ) {
		boolean[] solid = new boolean[SIZE];
		boolean[] occupied = new boolean[SIZE];
		if (solidCell >= 0) solid[solidCell] = true;
		if (occupiedCell >= 0) occupied[occupiedCell] = true;
		return ThrowRules.plan( PATH, maxTiles, solid, occupied, heroCell );
	}

	@Test
	void flightStopsAtMaxTiles() {
		ThrowRules.ThrowPlan plan = plan( 3, -1, -1, HERO );
		assertEquals( 3, plan.tiles );
		assertEquals( 3, plan.landCell );
		assertEquals( ThrowRules.Impact.NONE, plan.impact );
	}

	@Test
	void shortPathEndsTheFlight() {
		ThrowRules.ThrowPlan plan = ThrowRules.plan( new int[]{ 0, 1 }, 3, new boolean[SIZE], new boolean[SIZE], HERO );
		assertEquals( 1, plan.tiles );
		assertEquals( 1, plan.landCell );
		assertEquals( ThrowRules.Impact.NONE, plan.impact );
	}

	@Test
	void stopsBeforeWallWithWallImpact() {
		ThrowRules.ThrowPlan plan = plan( 3, 3, -1, HERO );
		assertEquals( 2, plan.tiles );
		assertEquals( 2, plan.landCell );
		assertEquals( ThrowRules.Impact.WALL, plan.impact );
	}

	@Test
	void stopsBeforeCharWithHitCell() {
		ThrowRules.ThrowPlan plan = plan( 3, -1, 2, HERO );
		assertEquals( 1, plan.tiles );
		assertEquals( 1, plan.landCell );
		assertEquals( ThrowRules.Impact.CHAR, plan.impact );
		assertEquals( 2, plan.hitCell );
	}

	@Test
	void heroCellStopsWithoutImpact() {
		//the hero stands on cell 2 and is also marked occupied
		boolean[] occupied = new boolean[SIZE];
		occupied[2] = true;
		ThrowRules.ThrowPlan plan = ThrowRules.plan( PATH, 3, new boolean[SIZE], occupied, 2 );
		assertEquals( 1, plan.tiles );
		assertEquals( ThrowRules.Impact.NONE, plan.impact );
	}

	@Test
	void wallNextGivesZeroTilesWallImpact() {
		ThrowRules.ThrowPlan plan = plan( 3, 1, -1, HERO );
		assertEquals( 0, plan.tiles );
		assertEquals( 0, plan.landCell );
		assertEquals( ThrowRules.Impact.WALL, plan.impact );
		assertFalse( plan.refused() );
	}

	@Test
	void refusedWhenNoTileAndNoImpact() {
		ThrowRules.ThrowPlan heroNext = plan( 3, -1, 1, 1 );
		assertTrue( heroNext.refused() );
		ThrowRules.ThrowPlan noRoom = ThrowRules.plan( new int[]{ 0 }, 3, new boolean[SIZE], new boolean[SIZE], HERO );
		assertTrue( noRoom.refused() );
		assertFalse( plan( 3, -1, -1, HERO ).refused() );
	}

	@Test
	void damageRollRangeTilesToDoubleTiles() {
		boolean sawLow = false;
		boolean sawHigh = false;
		for (long seed = 0; seed < 500; seed++) {
			Random.pushGenerator( seed );
			int roll;
			try {
				roll = ThrowRules.roll( 3 );
			} finally {
				Random.popGenerator();
			}
			assertTrue( roll >= 3 && roll <= 6, "roll " + roll );
			sawLow |= roll == 3;
			sawHigh |= roll == 6;
		}
		assertTrue( sawLow && sawHigh );
	}

	@Test
	void wallAddsThree() {
		assertEquals( 7, ThrowRules.damage( 2, ThrowRules.Impact.WALL, 4 ) );
		assertEquals( 4, ThrowRules.damage( 2, ThrowRules.Impact.NONE, 4 ) );
		assertEquals( 4, ThrowRules.damage( 2, ThrowRules.Impact.CHAR, 4 ) );
	}

	@Test
	void wallSlamAtZeroTilesStillHurts() {
		assertEquals( 3, ThrowRules.damage( 0, ThrowRules.Impact.WALL, 0 ) );
	}

	@Test
	void collisionNeverHurtsAnAlly() {
		assertTrue( ThrowRules.collisionHurts( false ) );
		assertFalse( ThrowRules.collisionHurts( true ) );
	}
}
