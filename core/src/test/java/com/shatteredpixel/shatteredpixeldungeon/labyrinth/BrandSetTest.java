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

import com.watabou.utils.Bundle;

import org.junit.jupiter.api.Test;

class BrandSetTest {

	@Test
	void familiesStackSeparately() {
		BrandSet set = new BrandSet();
		set.add( BrandFamily.GNOLL, 2 );
		set.add( BrandFamily.SNAKE, 1 );
		assertEquals( 2, set.stacks( BrandFamily.GNOLL ) );
		assertEquals( 1, set.stacks( BrandFamily.SNAKE ) );
		assertEquals( 0, set.stacks( BrandFamily.SWARM ) );
		assertEquals( 3, set.total() );
	}

	@Test
	void addRefreshesDuration() {
		BrandSet set = new BrandSet();
		set.add( BrandFamily.GNOLL, 1 );
		for (int i = 0; i < 8; i++) set.tick();
		set.add( BrandFamily.GNOLL, 1 );
		for (int i = 0; i < 9; i++) set.tick();
		assertEquals( 2, set.stacks( BrandFamily.GNOLL ) );
		set.tick();
		assertEquals( 0, set.stacks( BrandFamily.GNOLL ) );
	}

	@Test
	void familyExpiresAfterTen() {
		BrandSet set = new BrandSet();
		set.add( BrandFamily.GNOLL, 3 );
		for (int i = 0; i < 9; i++) assertFalse( set.tick() );
		assertEquals( 3, set.stacks( BrandFamily.GNOLL ) );
		assertTrue( set.tick() );
		assertEquals( 0, set.stacks( BrandFamily.GNOLL ) );
	}

	@Test
	void snakeVenomLosesOneStackEveryThreeTurns() {
		BrandSet set = new BrandSet();
		set.add( BrandFamily.SNAKE, 3 );
		set.tick();
		set.tick();
		assertEquals( 3, set.stacks( BrandFamily.SNAKE ) );
		set.tick();
		assertEquals( 2, set.stacks( BrandFamily.SNAKE ) );
		for (int i = 0; i < 3; i++) set.tick();
		assertEquals( 1, set.stacks( BrandFamily.SNAKE ) );
		for (int i = 0; i < 2; i++) assertFalse( set.tick() );
		assertTrue( set.tick() );
		assertEquals( 0, set.stacks( BrandFamily.SNAKE ) );
	}

	@Test
	void addingSnakeStacksDoesNotRestartTheTimer() {
		BrandSet set = new BrandSet();
		set.add( BrandFamily.SNAKE, 1 );
		set.tick();
		set.tick();
		set.add( BrandFamily.SNAKE, 1 );
		assertEquals( 2, set.stacks( BrandFamily.SNAKE ) );
		set.tick();
		assertEquals( 1, set.stacks( BrandFamily.SNAKE ), "decays on the original schedule" );
	}

	@Test
	void freshSnakeVenomStartsItsOwnTimer() {
		BrandSet set = new BrandSet();
		set.add( BrandFamily.SNAKE, 1 );
		for (int i = 0; i < 3; i++) set.tick();
		assertEquals( 0, set.stacks( BrandFamily.SNAKE ) );
		set.add( BrandFamily.SNAKE, 2 );
		set.tick();
		set.tick();
		assertEquals( 2, set.stacks( BrandFamily.SNAKE ) );
	}

	@Test
	void snakeDecayDoesNotTouchOtherFamilies() {
		BrandSet set = new BrandSet();
		set.add( BrandFamily.SNAKE, 1 );
		set.add( BrandFamily.GNOLL, 2 );
		for (int i = 0; i < 3; i++) set.tick();
		assertEquals( 0, set.stacks( BrandFamily.SNAKE ) );
		assertEquals( 2, set.stacks( BrandFamily.GNOLL ) );
	}

	@Test
	void snakeTimerSurvivesABundle() {
		BrandSet set = new BrandSet();
		set.add( BrandFamily.SNAKE, 2 );
		set.tick();
		set.tick();
		Bundle bundle = new Bundle();
		set.writeTo( bundle );
		BrandSet loaded = new BrandSet();
		loaded.readFrom( bundle );
		loaded.tick();
		assertEquals( 1, loaded.stacks( BrandFamily.SNAKE ) );
	}

	@Test
	void tickTrueWhenEmpty() {
		assertTrue( new BrandSet().tick() );
	}

	@Test
	void clearReturnsAndEmpties() {
		BrandSet set = new BrandSet();
		set.add( BrandFamily.GNOLL, 2 );
		set.add( BrandFamily.CAUSTIC, 1 );
		int[] cleared = set.clear();
		assertEquals( BrandFamily.values().length, cleared.length );
		assertEquals( 2, cleared[BrandFamily.GNOLL.ordinal()] );
		assertEquals( 1, cleared[BrandFamily.CAUSTIC.ordinal()] );
		assertEquals( 0, set.total() );
	}

	@Test
	void clearFamilyLeavesOthers() {
		BrandSet set = new BrandSet();
		set.add( BrandFamily.GNOLL, 2 );
		set.add( BrandFamily.SNAKE, 1 );
		set.clear( BrandFamily.GNOLL );
		assertEquals( 0, set.stacks( BrandFamily.GNOLL ) );
		assertEquals( 1, set.stacks( BrandFamily.SNAKE ) );
	}

	@Test
	void layAddsEverySecondTurnForSix() {
		BrandSet set = new BrandSet();
		set.startLaying( 6 );
		int[] added = new int[6];
		for (int i = 0; i < 6; i++) added[i] = set.layTick();
		assertEquals( 0, added[0] );
		assertEquals( 1, added[1] );
		assertEquals( 0, added[2] );
		assertEquals( 1, added[3] );
		assertEquals( 0, added[4] );
		assertEquals( 1, added[5] );
		assertEquals( 3, set.stacks( BrandFamily.GNOLL ) );
		assertEquals( 0, set.layTick() );
		assertFalse( set.laying() );
	}

	@Test
	void layCapsAtThree() {
		BrandSet set = new BrandSet();
		set.add( BrandFamily.GNOLL, 3 );
		set.startLaying( 6 );
		for (int i = 0; i < 6; i++) set.layTick();
		assertEquals( 3, set.stacks( BrandFamily.GNOLL ) );
	}

	@Test
	void bundleRoundTrip() {
		BrandSet set = new BrandSet();
		set.add( BrandFamily.GNOLL, 2 );
		set.add( BrandFamily.SNAKE, 1 );
		set.tick();
		set.tick();
		set.startLaying( 6 );
		set.layTick();
		Bundle bundle = new Bundle();
		set.writeTo( bundle );

		BrandSet loaded = new BrandSet();
		loaded.readFrom( bundle );
		assertEquals( 2, loaded.stacks( BrandFamily.GNOLL ) );
		assertEquals( 1, loaded.stacks( BrandFamily.SNAKE ) );
		for (int i = 0; i < 7; i++) assertFalse( loaded.tick() );
		assertEquals( 2, loaded.stacks( BrandFamily.GNOLL ) );
		assertTrue( loaded.laying() );
		assertEquals( 1, loaded.layTick() );
	}

	@Test
	void missingKeysReadEmpty() {
		BrandSet loaded = new BrandSet();
		loaded.add( BrandFamily.GNOLL, 1 );
		loaded.readFrom( new Bundle() );
		assertEquals( 0, loaded.total() );
		assertFalse( loaded.laying() );
	}

	@Test
	void boneStacksSeparatelyAndRoundTrips() {
		BrandSet set = new BrandSet();
		set.add( BrandFamily.BONE, 2 );
		set.add( BrandFamily.GNOLL, 1 );
		assertEquals( 2, set.stacks( BrandFamily.BONE ) );
		Bundle bundle = new Bundle();
		set.writeTo( bundle );
		BrandSet loaded = new BrandSet();
		loaded.readFrom( bundle );
		assertEquals( 2, loaded.stacks( BrandFamily.BONE ) );
		assertEquals( 1, loaded.stacks( BrandFamily.GNOLL ) );
	}

	@Test
	void oldBundleWithoutBoneReadsZero() {
		Bundle old = new Bundle();
		old.put( "brand_gnoll", 2 );
		old.put( "brand_gnoll_t", 5 );
		BrandSet loaded = new BrandSet();
		loaded.add( BrandFamily.BONE, 3 );
		loaded.readFrom( old );
		assertEquals( 0, loaded.stacks( BrandFamily.BONE ) );
		assertEquals( 2, loaded.stacks( BrandFamily.GNOLL ) );
	}

	@Test
	void clearExceptKeepsOnlyThatFamily() {
		BrandSet set = new BrandSet();
		set.add( BrandFamily.GNOLL, 2 );
		set.add( BrandFamily.BONE, 3 );
		int[] cleared = set.clearExcept( BrandFamily.BONE );
		assertEquals( 2, cleared[BrandFamily.GNOLL.ordinal()] );
		assertEquals( 0, cleared[BrandFamily.BONE.ordinal()], "kept stacks are not reported as cleared" );
		assertEquals( 0, set.stacks( BrandFamily.GNOLL ) );
		assertEquals( 3, set.stacks( BrandFamily.BONE ) );
	}
}
