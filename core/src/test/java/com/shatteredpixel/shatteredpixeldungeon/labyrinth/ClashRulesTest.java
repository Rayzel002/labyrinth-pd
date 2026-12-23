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

class ClashRulesTest {

	@Test
	void moreRunUpWins() {
		assertEquals( ClashRules.Winner.HERO, ClashRules.decide( 4, 3 ) );
		assertEquals( ClashRules.Winner.BEETLE, ClashRules.decide( 1, 3 ) );
	}

	@Test
	void equalRunUpIsATie() {
		assertEquals( ClashRules.Winner.TIE, ClashRules.decide( 3, 3 ) );
		assertEquals( ClashRules.Winner.TIE, ClashRules.decide( 0, 0 ) );
	}

	@Test
	void negativeRunUpCountsAsNone() {
		assertEquals( ClashRules.Winner.TIE, ClashRules.decide( -2, 0 ) );
	}

	@Test
	void loserIsPushedAndStunnedWinnerIsNot() {
		assertTrue( ClashRules.beetlePushed( ClashRules.Winner.HERO ) );
		assertFalse( ClashRules.heroPushed( ClashRules.Winner.HERO ) );
		assertTrue( ClashRules.heroPushed( ClashRules.Winner.BEETLE ) );
		assertFalse( ClashRules.beetlePushed( ClashRules.Winner.BEETLE ) );
		assertTrue( ClashRules.beetleStunned( ClashRules.Winner.HERO ) );
		assertFalse( ClashRules.heroStunned( ClashRules.Winner.HERO ) );
		assertTrue( ClashRules.heroStunned( ClashRules.Winner.BEETLE ) );
		assertFalse( ClashRules.beetleStunned( ClashRules.Winner.BEETLE ) );
	}

	@Test
	void aTieStunsBothAndPushesNoOne() {
		ClashRules.Winner tie = ClashRules.Winner.TIE;
		assertTrue( ClashRules.heroStunned( tie ) );
		assertTrue( ClashRules.beetleStunned( tie ) );
		assertFalse( ClashRules.heroPushed( tie ) );
		assertFalse( ClashRules.beetlePushed( tie ) );
	}

	@Test
	void onlyAWinnerDealsDamage() {
		assertTrue( ClashRules.damages( ClashRules.Winner.HERO ) );
		assertTrue( ClashRules.damages( ClashRules.Winner.BEETLE ) );
		assertFalse( ClashRules.damages( ClashRules.Winner.TIE ) );
	}

	@Test
	void theNumbersAreOneTileAndOneTurn() {
		assertEquals( 1, ClashRules.KNOCKBACK_TILES );
		assertEquals( 1, ClashRules.STUN_TURNS );
	}

	@Test
	void aChargeFromThisSameTurnCounts() {
		assertTrue( ClashRules.recentlyCharged( 10f, 9.5f ) );
		assertTrue( ClashRules.recentlyCharged( 10f, 10f ) );
		assertTrue( ClashRules.recentlyCharged( 10f, 9.01f ) );
		assertFalse( ClashRules.recentlyCharged( 10f, 9f ) );
		assertFalse( ClashRules.recentlyCharged( 10f, 8.9f ) );
	}

	@Test
	void noChargeOnRecordNeverCounts() {
		assertFalse( ClashRules.recentlyCharged( 10f, ClashRules.NEVER ) );
		assertFalse( ClashRules.recentlyCharged( 0.5f, ClashRules.NEVER ) );
	}

	@Test
	void pushGoesOneStepStraightAwayFromThePusher() {
		//a 10 wide, 10 tall map; pusher at (3,5), victim east of it at (4,5)
		assertEquals( 55, ClashRules.pushCell( 53, 54, 10, 100 ) );
		assertEquals( 52, ClashRules.pushCell( 54, 53, 10, 100 ) );
		assertEquals( 64, ClashRules.pushCell( 44, 54, 10, 100 ) );
		assertEquals( 65, ClashRules.pushCell( 43, 54, 10, 100 ) );
	}

	@Test
	void pushOffTheMapIsNone() {
		assertEquals( -1, ClashRules.pushCell( 8, 9, 10, 100 ) );
		assertEquals( -1, ClashRules.pushCell( 1, 0, 10, 100 ) );
		assertEquals( -1, ClashRules.pushCell( 15, 5, 10, 100 ) );
		assertEquals( -1, ClashRules.pushCell( 5, 95, 10, 100 ) );
		assertEquals( -1, ClashRules.pushCell( 4, 4, 10, 100 ) );
		assertEquals( -1, ClashRules.pushCell( -1, 4, 10, 100 ) );
	}

	@Test
	void aPushIntoAPitIsSkipped() {
		boolean[] pit = new boolean[10];
		pit[4] = true;
		assertEquals( 3, ClashRules.safePushCell( 3, pit ) );
		assertEquals( -1, ClashRules.safePushCell( 4, pit ) );
		assertEquals( -1, ClashRules.safePushCell( -1, pit ) );
		assertEquals( -1, ClashRules.safePushCell( 10, pit ) );
	}

	@Test
	void aChargeFromTheFutureDoesNotCount() {
		assertFalse( ClashRules.recentlyCharged( 3f, 10f ) );
	}

	@Test
	void headOnNeedsOppositeHeadings() {
		assertTrue( ClashRules.headOn( 7, 1 ) );
		assertTrue( ClashRules.headOn( 8, 0 ) );
		assertFalse( ClashRules.headOn( 7, 7 ) );
		assertFalse( ClashRules.headOn( MomentumRules.NO_DIR, 1 ) );
		assertFalse( ClashRules.headOn( 7, MomentumRules.NO_DIR ) );
	}

	@Test
	void runUpIsTheChebyshevDistanceToTheAim() {
		int w = 15;
		assertEquals( 3, ClashRules.runUp( 3 * w + 2, 3 * w + 5, w ) );
		assertEquals( 2, ClashRules.runUp( 2 * w + 2, 4 * w + 4, w ) );
		assertEquals( 0, ClashRules.runUp( 40, 40, w ) );
	}

	@Test
	void beetleClashOfEqualRunUpsIsATie() {
		ClashRules.Winner winner = ClashRules.decide( 3, 3 );
		assertEquals( ClashRules.Winner.TIE, winner );
		assertTrue( ClashRules.heroStunned( winner ) && ClashRules.beetleStunned( winner ) );
		assertFalse( ClashRules.heroPushed( winner ) || ClashRules.beetlePushed( winner ) );
	}
}
