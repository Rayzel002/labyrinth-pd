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

class HoldRulesTest {

	@Test
	void holdCapableActivesAreTheFourHolds() {
		assertTrue( HoldRules.holdCapable( EssenceActive.PINCER ) );
		assertTrue( HoldRules.holdCapable( EssenceActive.LATCH ) );
		assertTrue( HoldRules.holdCapable( EssenceActive.DRAG ) );
		assertTrue( HoldRules.holdCapable( EssenceActive.CONSTRICT ) );
		assertFalse( HoldRules.holdCapable( EssenceActive.REND ) );
	}

	@Test
	void onlyTheOriginReleases() {
		assertTrue( HoldRules.releases( EssenceActive.PINCER, EssenceActive.PINCER ) );
		assertFalse( HoldRules.releases( EssenceActive.PINCER, EssenceActive.CONSTRICT ) );
		assertFalse( HoldRules.releases( EssenceActive.PINCER, EssenceActive.REND ) );
		//an unknown origin (an old save) keeps the old behaviour: any hold active releases
		assertTrue( HoldRules.releases( null, EssenceActive.CONSTRICT ) );
		assertFalse( HoldRules.releases( null, EssenceActive.REND ) );
	}

	@Test
	void aHoldLastsAtMostFiveTurns() {
		assertEquals( 5, HoldRules.MAX_TURNS );
	}

	@Test
	void draggingCostsHalfATurnExtraAndHelpsTheStruggle() {
		assertEquals( 0.5f, HoldRules.DRAG_EXTRA_TURNS );
		assertEquals( 0.20f, HoldRules.DRAG_BONUS );
	}

	@Test
	void aHeldMonsterKeepsHalfItsDefence() {
		assertEquals( 4, HoldRules.heldDefence( 8 ) );
		assertEquals( 3, HoldRules.heldDefence( 7 ) );
		assertEquals( 0, HoldRules.heldDefence( 0 ) );
		assertEquals( 0, HoldRules.heldDefence( -5 ) );
	}

	private static final int WIDTH = 10;

	@Test
	void canHoldRefusesBossMinibossImmovable() {
		assertFalse( HoldRules.canHold( true, false, false ) );
		assertFalse( HoldRules.canHold( false, true, false ) );
		assertFalse( HoldRules.canHold( false, false, true ) );
	}

	@Test
	void canHoldAcceptsOrdinaryMob() {
		assertTrue( HoldRules.canHold( false, false, false ) );
	}

	@Test
	void largeCanBeHeldNotThrown() {
		assertTrue( HoldRules.canHold( false, false, false ) );
		assertFalse( HoldRules.canThrow( true, false ) );
		assertFalse( HoldRules.canThrow( false, true ) );
		assertTrue( HoldRules.canThrow( false, false ) );
	}

	@Test
	void breakChanceGrowsWithTurnsHeld() {
		float early = HoldRules.breakChance( 10, 10, 1, 0f, false );
		float late = HoldRules.breakChance( 10, 10, 5, 0f, false );
		assertTrue( late > early );
		assertEquals( 0.35f, early, 0.0001f );
	}

	@Test
	void strongerVictimStrugglesBetter() {
		float weak = HoldRules.breakChance( 5, 20, 2, 0f, false );
		float strong = HoldRules.breakChance( 40, 20, 2, 0f, false );
		assertTrue( strong > weak );
	}

	@Test
	void breakChanceClampedFiveToNinetyFive() {
		assertEquals( 0.05f, HoldRules.breakChance( 10, 10, 0, -5f, false ), 0.0001f );
		assertEquals( 0.95f, HoldRules.breakChance( 10, 10, 7, 5f, false ), 0.0001f );
	}

	@Test
	void suctionHalvesBreakChance() {
		float plain = HoldRules.breakChance( 10, 10, 3, 0f, false );
		float sucked = HoldRules.breakChance( 10, 10, 3, 0f, true );
		assertEquals( plain / 2f, sucked, 0.0001f );
	}

	@Test
	void hitBonusRaisesChance() {
		float plain = HoldRules.breakChance( 10, 10, 2, 0f, false );
		float hit = HoldRules.breakChance( 10, 10, 2, HoldRules.HIT_BONUS, false );
		assertEquals( plain + HoldRules.HIT_BONUS, hit, 0.0001f );
	}

	@Test
	void zeroHealthBothSidesDoesNotDivideByZero() {
		float chance = HoldRules.breakChance( 0, 0, 1, 0f, false );
		assertTrue( chance >= HoldRules.MIN && chance <= HoldRules.MAX );
	}

	@Test
	void dragNotNeededWhenStillAdjacent() {
		//holder 25 -> 26, held at 24: 26 and 24 are two apart, not adjacent; use held at 35 (below 25/26)
		assertEquals( -1, HoldRules.dragTo( 25, 26, 35, WIDTH ) );
		assertEquals( -1, HoldRules.dragTo( 25, 36, 35, WIDTH ) );
	}

	@Test
	void dragIntoHolderOldCell() {
		//holder steps 25 -> 26, held at 24 is now two cells away
		assertEquals( 25, HoldRules.dragTo( 25, 26, 24, WIDTH ) );
	}

	@Test
	void dragBreaksWhenHolderJumped() {
		assertEquals( HoldRules.BREAK, HoldRules.dragTo( 25, 29, 24, WIDTH ) );
		assertEquals( HoldRules.BREAK, HoldRules.dragTo( 25, 75, 24, WIDTH ) );
	}

	@Test
	void dragDoesNotWrapAcrossRows() {
		//cell 9 is the right edge, 10 the left edge of the next row: not adjacent
		assertEquals( 8, HoldRules.dragTo( 8, 9, 10, WIDTH ) );
	}

	@Test
	void holdEndsWhenHolderGoneOrApartOrNoLongerHostile() {
		assertFalse( HoldRules.holdEnds( true, true, true ) );
		assertTrue( HoldRules.holdEnds( false, true, true ) );
		assertTrue( HoldRules.holdEnds( true, false, true ) );
		assertTrue( HoldRules.holdEnds( true, true, false ) );
	}
}
