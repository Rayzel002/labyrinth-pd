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
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TownAirRulesTest {

	private static final float SIZE = 16f;
	private static final float EPS = 0.001f;

	@Test
	void sixChimneysExistAndFourSmoke() {
		assertEquals( 6, TownAirRules.CHIMNEYS.length );
		assertEquals( 4, TownAirRules.smoking().length );
	}

	@Test
	void smokingChimneysAreAFixedSubsetOfTheChimneys() {
		int[][] first = TownAirRules.smoking();
		int[][] second = TownAirRules.smoking();
		assertEquals( java.util.Arrays.deepToString( first ), java.util.Arrays.deepToString( second ) );
		for (int[] cell : first) {
			boolean found = false;
			for (int[] chimney : TownAirRules.CHIMNEYS) {
				if (java.util.Arrays.equals( cell, chimney )) found = true;
			}
			assertTrue( found );
		}
	}

	@Test
	void notEveryHouseSmokes() {
		assertTrue( TownAirRules.smoking().length < TownAirRules.CHIMNEYS.length );
	}

	@Test
	void smokeRisesFromTheMiddleOfTheChimneyTop() {
		float[] area = TownAirRules.smokeArea( 5, 7, SIZE );
		assertEquals( 5 * SIZE + SIZE / 2f, area[0] + area[2] / 2f, EPS );
		assertTrue( area[1] >= 7 * SIZE && area[1] < 8 * SIZE );
	}

	@Test
	void moteAreaStaysInsideTheThreeByTwoArch() {
		float[] area = TownAirRules.moteArea( TownLayout.gateCell() % TownLayout.WIDTH,
				TownLayout.gateCell() / TownLayout.WIDTH, SIZE );
		assertTrue( area[0] >= 18 * SIZE );
		assertTrue( area[0] + area[2] <= 21 * SIZE );
		assertTrue( area[1] >= 2 * SIZE );
		assertTrue( area[1] + area[3] <= 4 * SIZE );
		assertTrue( area[2] > 0f && area[3] > 0f );
	}

	@Test
	void chimneysMatchTheTownScript() {
		// the chimney tops from art/town/make_town1.py building(): x0 + chimney, foot_y - 6
		assertArrayEquals( new int[]{ 5, 7 }, TownAirRules.CHIMNEYS[0] );
		assertArrayEquals( new int[]{ 36, 17 }, TownAirRules.CHIMNEYS[5] );
	}

	@Test
	void snowFollowsTheCameraInsideTheMap() {
		float[] area = TownAirRules.snowArea( 100f, 50f, 200f, 120f, 640f, 448f );
		assertArrayEquals( new float[]{ 100f, 50f, 200f, 120f }, area, EPS );
	}

	@Test
	void snowIsClampedWhenTheCameraSeesPastTheMap() {
		float[] area = TownAirRules.snowArea( -30f, 400f, 200f, 120f, 640f, 448f );
		assertEquals( 0f, area[0], EPS );
		assertEquals( 170f, area[2], EPS );
		assertEquals( 400f, area[1], EPS );
		assertEquals( 48f, area[3], EPS );
	}

	@Test
	void snowOffTheMapEntirelyIsEmpty() {
		float[] area = TownAirRules.snowArea( 700f, 0f, 100f, 100f, 640f, 448f );
		assertEquals( 0f, area[2], EPS );
	}
}
