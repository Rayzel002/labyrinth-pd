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
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SanctuaryRulesTest {

	@Test
	void branchesTwoToEightAtDepthZeroAreTheSanctuary() {
		assertFalse( SanctuaryRules.isSanctuary( 0, 0 ) );
		assertFalse( SanctuaryRules.isSanctuary( 0, 1 ) );
		for (int branch = 2; branch <= 8; branch++) {
			assertTrue( SanctuaryRules.isSanctuary( 0, branch ), "branch " + branch );
		}
		assertFalse( SanctuaryRules.isSanctuary( 0, 9 ) );
		assertFalse( SanctuaryRules.isSanctuary( 3, 2 ) );
	}

	@Test
	void onlyBranchTwoIsTheHub() {
		assertTrue( SanctuaryRules.isHub( 0, 2 ) );
		assertFalse( SanctuaryRules.isHub( 0, 3 ) );
		assertFalse( SanctuaryRules.isHub( 1, 2 ) );
	}

	@Test
	void lairAndBranchRoundTrip() {
		for (int lair = 0; lair < SanctuaryRules.LAIRS; lair++) {
			int branch = SanctuaryRules.branchOf( lair );

			assertEquals( lair, SanctuaryRules.lairOf( 0, branch ) );
		}
		assertEquals( 3, SanctuaryRules.branchOf( 0 ) );
		assertEquals( 8, SanctuaryRules.branchOf( 5 ) );
	}

	@Test
	void hubAndOtherLevelsAreNoLair() {
		assertEquals( -1, SanctuaryRules.lairOf( 0, 2 ) );
		assertEquals( -1, SanctuaryRules.lairOf( 0, 0 ) );
		assertEquals( -1, SanctuaryRules.lairOf( 0, 9 ) );
		assertEquals( -1, SanctuaryRules.lairOf( 4, 3 ) );
	}

	@Test
	void gateLeadsToTheSanctuaryOnlyWithoutACore() {
		assertTrue( SanctuaryRules.gateLeadsToSanctuary( false, false ) );
		assertFalse( SanctuaryRules.gateLeadsToSanctuary( true, false ) );
	}

	@Test
	void gateLeadsToRegionsOnceTheSanctuaryIsDone() {
		assertFalse( SanctuaryRules.gateLeadsToSanctuary( false, true ) );
		assertFalse( SanctuaryRules.gateLeadsToSanctuary( true, true ) );
	}

	@Test
	void everyLairIsOpenUntilABeastDies() {
		for (int lair = 0; lair < SanctuaryRules.LAIRS; lair++) {
			assertTrue( SanctuaryRules.lairOpen( lair, -1 ) );
		}
	}

	@Test
	void afterAKillOnlyThatLairStaysOpen() {
		assertTrue( SanctuaryRules.lairOpen( 3, 3 ) );
		assertFalse( SanctuaryRules.lairOpen( 2, 3 ) );
		assertFalse( SanctuaryRules.lairOpen( 4, 3 ) );
	}

	@Test
	void aLairNumberOutOfRangeIsNeverOpen() {
		assertFalse( SanctuaryRules.lairOpen( -1, -1 ) );
		assertFalse( SanctuaryRules.lairOpen( 6, -1 ) );
	}

	@Test
	void deathResetsTheSanctuaryOnlyWithoutACore() {
		assertTrue( SanctuaryRules.resetsOnDeath( false ) );
		assertFalse( SanctuaryRules.resetsOnDeath( true ) );
	}

	@Test
	void resetForgetsBranchesTwoToEight() {
		assertArrayEquals( new int[]{ 2000, 3000, 4000, 5000, 6000, 7000, 8000 }, SanctuaryRules.sanctuaryKeys() );
	}

	@Test
	void portalGoesToTheDungeonOnlyInTheSanctuary() {
		assertTrue( SanctuaryRules.portalLeadsToDungeon( 0, 3 ) );
		assertFalse( SanctuaryRules.portalLeadsToDungeon( 4, 0 ) );
		assertFalse( SanctuaryRules.portalLeadsToDungeon( 0, 0 ) );
	}

	@Test
	void hubArrivalPutsTheHeroAtTheLastGate() {
		assertEquals( 77, SanctuaryRules.hubArrival( 10, 10, 4, 77 ) );
		assertEquals( 10, SanctuaryRules.hubArrival( 10, 10, -1, 77 ) );
		assertEquals( 55, SanctuaryRules.hubArrival( 55, 10, 4, 77 ) );
	}

	@Test
	void comingInFromTheTownStepsOffTheStairsOntoTheArrivalCell() {
		assertEquals( 200, SanctuaryRules.fromEntrance( 211, 211, 200 ) );
		assertEquals( 55, SanctuaryRules.fromEntrance( 55, 211, 200 ) );
	}

	@Test
	void dropCellsAreTheNearestFreeCellsAndDistinct() {
		boolean[] free = new boolean[5 * 5];
		java.util.Arrays.fill( free, true );
		free[12] = false;

		int[] cells = SanctuaryRules.dropCells( 12, 5, free, 2 );

		assertEquals( 2, cells.length );
		assertNotEquals( cells[0], cells[1] );
		for (int cell : cells) {
			assertTrue( free[cell] );
			assertEquals( 1, Math.max( Math.abs( cell % 5 - 2 ), Math.abs( cell / 5 - 2 ) ) );
		}
	}

	@Test
	void dropCellsUseTheOriginWhenItIsFree() {
		boolean[] free = new boolean[9];
		java.util.Arrays.fill( free, true );

		assertEquals( 4, SanctuaryRules.dropCells( 4, 3, free, 2 )[0] );
	}

	@Test
	void dropCellsGiveFewerWhenTheFloorIsFull() {
		boolean[] free = new boolean[9];
		free[0] = true;

		assertEquals( 1, SanctuaryRules.dropCells( 4, 3, free, 2 ).length );
	}

	@Test
	void sanctuaryMobsDropNoLoot() {
		assertFalse( SanctuaryRules.dropsLoot( 0, 3 ) );
		assertFalse( SanctuaryRules.dropsLoot( 0, 2 ) );
		assertTrue( SanctuaryRules.dropsLoot( 4, 0 ) );
		assertTrue( SanctuaryRules.dropsLoot( 0, 0 ) );
	}

	@Test
	void quarryDoorOpensOnTheLastBeetleOnly() {
		assertTrue( SanctuaryRules.opensQuarryDoor( 0, true, 0, true ) );
		assertFalse( SanctuaryRules.opensQuarryDoor( 0, true, 1, true ) );
		assertFalse( SanctuaryRules.opensQuarryDoor( 0, false, 0, true ) );
	}

	@Test
	void noOpeningWhenTheDoorIsAlreadyOpen() {
		assertFalse( SanctuaryRules.opensQuarryDoor( 0, true, 0, false ) );
	}

	@Test
	void noOpeningInOtherLairs() {
		for (int lair = -1; lair < SanctuaryRules.LAIRS; lair++) {
			if (lair == 0) continue;
			assertFalse( SanctuaryRules.opensQuarryDoor( lair, true, 0, true ), "lair " + lair );
		}
	}
}
