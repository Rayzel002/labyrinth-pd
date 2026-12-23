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

class BrandRulesTest {

	@Test
	void fangsOnlyBrandACleanTarget() {
		assertEquals( 1, BrandRules.fangsBrands( 0 ) );
		assertEquals( 0, BrandRules.fangsBrands( 1 ) );
		assertEquals( 0, BrandRules.fangsBrands( 3 ) );
	}

	@Test
	void threeVenomStacksDealAboutEighteenInAll() {
		int total = 0;
		for (int stacks = BrandRules.MAX_STACKS; stacks > 0; stacks--) {
			total += BrandRules.venomPerTurn( stacks ) * BrandRules.SNAKE_DECAY_TURNS;
		}
		assertEquals( 18, total );
	}

	@Test
	void addCapsAtThree() {
		assertEquals( 1, BrandRules.add( 0, 1 ) );
		assertEquals( 3, BrandRules.add( 2, 5 ) );
		assertEquals( 3, BrandRules.add( 3, 1 ) );
	}

	@Test
	void gnollDamageFivePerStack() {
		assertEquals( 5, BrandRules.detonateDamage( BrandFamily.GNOLL, 1 ) );
		assertEquals( 10, BrandRules.detonateDamage( BrandFamily.GNOLL, 2 ) );
		assertEquals( 15, BrandRules.detonateDamage( BrandFamily.GNOLL, 3 ) );
	}

	@Test
	void threeStacksCripple() {
		assertTrue( BrandRules.cripples( BrandFamily.GNOLL, 3 ) );
	}

	@Test
	void twoStacksNoCripple() {
		assertFalse( BrandRules.cripples( BrandFamily.GNOLL, 2 ) );
		assertFalse( BrandRules.cripples( BrandFamily.GNOLL, 0 ) );
	}

	@Test
	void finisherBoostsBelowHalf() {
		assertEquals( 9, BrandRules.finisher( 6, 4, 10, true ) );
		assertEquals( 6, BrandRules.finisher( 6, 4, 10, false ) );
	}

	@Test
	void finisherIgnoredAtHalf() {
		assertEquals( 6, BrandRules.finisher( 6, 5, 10, true ) );
		assertEquals( 6, BrandRules.finisher( 6, 10, 10, true ) );
	}

	@Test
	void tickRunsTwoTurnsOrThreeAtFull() {
		assertEquals( 4, BrandRules.tickRunSteps( 1 ) );
		assertEquals( 4, BrandRules.tickRunSteps( 2 ) );
		assertEquals( 6, BrandRules.tickRunSteps( 3 ) );
	}

	@Test
	void heroBurstThreePerStack() {
		assertEquals( 3, BrandRules.heroBurst( 1 ) );
		assertEquals( 9, BrandRules.heroBurst( 3 ) );
	}

	@Test
	void burstTakenIsCappedByHpLost() {
		assertEquals( 6, BrandRules.burstTaken( 6, 10 ) );
		assertEquals( 4, BrandRules.burstTaken( 6, 4 ) );
		assertEquals( 0, BrandRules.burstTaken( 6, 0 ) );
		assertEquals( 0, BrandRules.burstTaken( 6, -3 ) );
		assertEquals( 0, BrandRules.burstTaken( 0, 5 ) );
	}

	@Test
	void zeroStacksZeroDamage() {
		assertEquals( 0, BrandRules.detonateDamage( BrandFamily.GNOLL, 0 ) );
		assertEquals( 0, BrandRules.heroBurst( 0 ) );
	}

	@Test
	void venomIsOneDamagePerStackPerTurn() {
		assertEquals( 1, BrandRules.venomPerTurn( 1 ) );
		assertEquals( 2, BrandRules.venomPerTurn( 2 ) );
		assertEquals( 3, BrandRules.venomPerTurn( 3 ) );
	}

	@Test
	void venomNeverNegativeOrAboveMaxStacks() {
		assertEquals( 0, BrandRules.venomPerTurn( 0 ) );
		assertEquals( 0, BrandRules.venomPerTurn( -2 ) );
		assertEquals( BrandRules.MAX_STACKS, BrandRules.venomPerTurn( 99 ) );
	}
}
