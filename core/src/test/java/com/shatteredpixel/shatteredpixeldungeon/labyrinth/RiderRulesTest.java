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

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RiderRulesTest {

	private static final int W = 10;

	@Test
	void feralRefundsTheCostAndOneMoreWhenStrong() {
		assertEquals( 3, RiderRules.feralRefund( 3, false ) );
		assertEquals( 4, RiderRules.feralRefund( 3, true ) );
		assertEquals( 0, RiderRules.feralRefund( 0, false ) );
		assertEquals( 0, RiderRules.feralRefund( -2, false ) );
	}

	@Test
	void swiftGrantsTwoOrThree() {
		assertEquals( 2, RiderRules.swiftGain( false ) );
		assertEquals( 3, RiderRules.swiftGain( true ) );
	}

	@Test
	void cunningAddsStacksToEveryPresentFamilyAndCapsAtThree() {
		int[] cleared = new int[BrandFamily.values().length];
		cleared[BrandFamily.GNOLL.ordinal()] = 1;
		cleared[BrandFamily.SNAKE.ordinal()] = 3;
		int[] boosted = RiderRules.cunningStacks( cleared, 1 );
		assertEquals( 2, boosted[BrandFamily.GNOLL.ordinal()] );
		assertEquals( 3, boosted[BrandFamily.SNAKE.ordinal()] );
		assertEquals( 0, boosted[BrandFamily.SWARM.ordinal()] );
		assertEquals( 1, cleared[BrandFamily.GNOLL.ordinal()] );
	}

	@Test
	void strongCunningAddsTwo() {
		int[] cleared = new int[BrandFamily.values().length];
		cleared[BrandFamily.GNOLL.ordinal()] = 1;
		assertEquals( 3, RiderRules.cunningStacks( cleared, 2 )[BrandFamily.GNOLL.ordinal()] );
	}

	@Test
	void cunningWithNoBonusOrNoStacksChangesNothing() {
		int[] cleared = new int[BrandFamily.values().length];
		assertArrayEquals( cleared, RiderRules.cunningStacks( cleared, 2 ) );
		cleared[0] = 2;
		assertArrayEquals( cleared, RiderRules.cunningStacks( cleared, 0 ) );
		assertEquals( 0, RiderRules.cunningStacks( null, 1 ).length );
	}

	@Test
	void cunningBonusIsPerFamilyNumber() {
		assertEquals( 1, RiderRules.cunningBonus( false ) );
		assertEquals( 2, RiderRules.cunningBonus( true ) );
	}

	@Test
	void relayIsTwiceTheCostOrThrice() {
		assertEquals( 6, RiderRules.relayDamage( 3, false ) );
		assertEquals( 9, RiderRules.relayDamage( 3, true ) );
		assertEquals( 0, RiderRules.relayDamage( 0, true ) );
	}

	@Test
	void relayPicksTheNearestWithinThree() {
		assertEquals( 1, RiderRules.relayTarget( new int[]{ 5, 2, 3 } ) );
		assertEquals( 0, RiderRules.relayTarget( new int[]{ 3, 3 } ) );
		assertEquals( -1, RiderRules.relayTarget( new int[]{ 4, 9 } ) );
		assertEquals( -1, RiderRules.relayTarget( new int[]{} ) );
		assertEquals( -1, RiderRules.relayTarget( null ) );
		assertEquals( 2, RiderRules.relayTarget( new int[]{ 4, 3, 1 } ) );
	}

	@Test
	void bloodMealRefundsOnePerTwoStacksCappedByTwoAndCostMinusOne() {
		assertEquals( 0, RiderRules.bloodMeal( 0, 4 ) );
		assertEquals( 0, RiderRules.bloodMeal( 1, 4 ) );
		assertEquals( 1, RiderRules.bloodMeal( 2, 4 ) );
		assertEquals( 1, RiderRules.bloodMeal( 3, 4 ) );
		assertEquals( 2, RiderRules.bloodMeal( 6, 4 ) );
		assertEquals( 1, RiderRules.bloodMeal( 6, 2 ) );
		assertEquals( 0, RiderRules.bloodMeal( 6, 1 ) );
		assertEquals( 0, RiderRules.bloodMeal( 6, 0 ) );
	}

	@Test
	void behindCellOnAStraightLine() {
		//hero at (1,1)=11, target east at (3,1)=13: behind is (4,1)=14
		assertEquals( 14, RiderRules.behindCell( 11, 13, W, 100 ) );
		//diagonal: hero 11, target (2,2)=22, behind (3,3)=33
		assertEquals( 33, RiderRules.behindCell( 11, 22, W, 100 ) );
		//north: hero 55, target 45, behind 35
		assertEquals( 35, RiderRules.behindCell( 55, 45, W, 100 ) );
	}

	@Test
	void behindCellOffTheMapIsMinusOne() {
		//target on the east edge column 9: behind would wrap to the next row
		assertEquals( -1, RiderRules.behindCell( 18, 19, W, 100 ) );
		//west edge
		assertEquals( -1, RiderRules.behindCell( 11, 10, W, 100 ) );
		//north edge
		assertEquals( -1, RiderRules.behindCell( 15, 5, W, 100 ) );
		//south edge
		assertEquals( -1, RiderRules.behindCell( 85, 95, W, 100 ) );
	}

	@Test
	void behindCellDegenerateInputs() {
		assertEquals( -1, RiderRules.behindCell( 11, 11, W, 100 ) );
		assertEquals( -1, RiderRules.behindCell( -1, 11, W, 100 ) );
		assertEquals( -1, RiderRules.behindCell( 11, 200, W, 100 ) );
	}

	@Test
	void shallowLineStepsAlongTheLongAxis() {
		//hero (1,1)=11, target (5,2)=25: slope 1/4 rounds the step to (1,0): behind (6,2)=26
		assertEquals( 26, RiderRules.behindCell( 11, 25, W, 100 ) );
	}

	@Test
	void clingHealsHalfOfWhatWasDrainedWithinTheHoldCap() {
		assertEquals( 2, RiderRules.clingHeal( 4, 0, 30 ) );
		assertEquals( 1, RiderRules.clingHeal( 3, 0, 30 ) );
		assertEquals( 0, RiderRules.clingHeal( 0, 0, 30 ) );
		//a fifth of 30 is 6: with 5 healed already only 1 more fits
		assertEquals( 1, RiderRules.clingHeal( 8, 5, 30 ) );
		assertEquals( 0, RiderRules.clingHeal( 8, 6, 30 ) );
	}

	@Test
	void pinTurnsIsOne() {
		assertEquals( 1, RiderRules.PIN_TURNS );
	}

	@Test
	void damagingActivesAreTheOnesThatHit() {
		assertTrue( RiderRules.damaging( EssenceActive.REND ) );
		assertTrue( RiderRules.damaging( EssenceActive.CLAW_RUSH ) );
		assertTrue( RiderRules.damaging( EssenceActive.MOMENTUM_CHARGE ) );
		assertTrue( RiderRules.damaging( EssenceActive.STRIKE ) );
		assertFalse( RiderRules.damaging( EssenceActive.BRAND_THROW ) );
		assertFalse( RiderRules.damaging( EssenceActive.LATCH ) );
	}
}
