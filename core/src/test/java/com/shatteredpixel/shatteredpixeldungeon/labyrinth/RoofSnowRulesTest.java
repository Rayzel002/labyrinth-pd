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

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class RoofSnowRulesTest {

	private static Set<String> cellSet() {
		Set<String> s = new HashSet<>();
		for (int[] c : RoofSnowRules.cells()) s.add( c[0] + "," + c[1] );
		return s;
	}

	@Test
	void theRoofCellsFollowTheHouseRows() {
		//houses: x0, width, top row, chimney column (art/town/make_town1.py building() calls)
		int[][] houses = { {4,7,8,1}, {28,8,8,6}, {2,6,18,4}, {9,6,18,4}, {24,8,18,2}, {33,5,18,3} };
		Set<String> expect = new HashSet<>();
		for (int[] h : houses) {
			for (int i = 1; i < h[1] - 1; i++) {
				int x = h[0] + i;
				if (i != h[3]) expect.add( x + "," + h[2] );
				expect.add( x + "," + ( h[2] + 1 ) );
				expect.add( x + "," + ( h[2] + 2 ) );
				expect.add( x + "," + ( h[2] + 3 ) );
			}
		}
		assertEquals( expect, cellSet() );
		assertEquals( expect.size(), RoofSnowRules.cells().length );
	}

	@Test
	void theKindOfACellFollowsItsRowInTheHouse() {
		for (int[] c : RoofSnowRules.cells()) {
			int top = c[1] < 12 ? 8 : 18;
			assertEquals( c[1] - top, c[2] );
		}
	}

	@Test
	void theSameSeedGivesTheSameRoofs() {
		assertArrayEquals( RoofSnowRules.pick( 12345L ), RoofSnowRules.pick( 12345L ) );
	}

	@Test
	void differentSeedsGiveDifferentRoofs() {
		assertFalse( java.util.Arrays.equals( RoofSnowRules.pick( 1L ), RoofSnowRules.pick( 2L ) ) );
		assertNotEquals( java.util.Arrays.hashCode( RoofSnowRules.pick( 77L ) ), java.util.Arrays.hashCode( RoofSnowRules.pick( 78L ) ) );
	}

	@Test
	void snowOnlyLandsOnRoofCellsWithValidVariants() {
		Set<String> roof = cellSet();
		int[] picked = RoofSnowRules.pick( 9L );
		assertEquals( TownLayout.WIDTH * TownLayout.HEIGHT, picked.length );
		for (int i = 0; i < picked.length; i++) {
			if (picked[i] == RoofSnowRules.NONE) continue;
			assertTrue( roof.contains( i % TownLayout.WIDTH + "," + i / TownLayout.WIDTH ) );
			assertTrue( picked[i] >= 0 && picked[i] < RoofSnowRules.FRAMES );
		}
	}

	@Test
	void theFrameBelongsToTheRowOfItsKind() {
		int[] picked = RoofSnowRules.pick( 5L );
		for (int[] c : RoofSnowRules.cells()) {
			int f = picked[c[1] * TownLayout.WIDTH + c[0]];
			if (f != RoofSnowRules.NONE) assertEquals( c[2], f / RoofSnowRules.VARIANTS );
		}
	}

	@Test
	void noTwoHorizontalNeighboursBothTakeSnow() {
		for (long seed = 0; seed < 200; seed++) {
			int[] p = RoofSnowRules.pick( seed );
			for (int i = 1; i < p.length; i++) {
				if (i % TownLayout.WIDTH == 0) continue;
				assertFalse( p[i] != RoofSnowRules.NONE && p[i - 1] != RoofSnowRules.NONE );
			}
		}
	}

	@Test
	void theChancesAreRoughlyRight() {
		//with the left-neighbour rule the rate is a little under the chance, so allow a band
		int[] taken = new int[4], total = new int[4];
		int seeds = 2000;
		for (long seed = 0; seed < seeds; seed++) {
			int[] p = RoofSnowRules.pick( seed );
			for (int[] c : RoofSnowRules.cells()) {
				total[c[2]]++;
				if (p[c[1] * TownLayout.WIDTH + c[0]] != RoofSnowRules.NONE) taken[c[2]]++;
			}
		}
		double[] chance = { 0.3, 0.4, 0.3, 0.4 };
		for (int k = 0; k < 4; k++) {
			double rate = taken[k] / (double) total[k];
			assertTrue( rate > chance[k] * 0.6 && rate <= chance[k] + 0.02, "kind " + k + " rate " + rate );
		}
	}
}
