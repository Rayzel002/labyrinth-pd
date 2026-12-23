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

class EssencePoolTest {

	private static final int MAX = EssencePool.maxFor( 1 );

	@Test
	void newPoolIsFull() {
		assertEquals( MAX, new EssencePool().points() );
		assertEquals( 10, MAX );
	}

	@Test
	void refillsOnePointPer15Turns() {
		EssencePool pool = new EssencePool();
		assertTrue( pool.trySpend( 4 ) );
		pool.tick( 14, MAX );
		assertEquals( MAX - 4, pool.points() );
		pool.tick( 1, MAX );
		assertEquals( MAX - 3, pool.points() );
		pool.tick( 30, MAX );
		assertEquals( MAX - 1, pool.points() );
	}

	@Test
	void neverExceedsMax() {
		EssencePool pool = new EssencePool();
		pool.tick( 5000, MAX );
		assertEquals( MAX, pool.points() );
		pool.trySpend( 1 );
		pool.tick( 5000, MAX );
		assertEquals( MAX, pool.points() );
	}

	@Test
	void spendFailsWhenShortAndKeepsPoints() {
		EssencePool pool = new EssencePool();
		assertFalse( pool.trySpend( MAX + 1 ) );
		assertEquals( MAX, pool.points() );
		assertFalse( pool.trySpend( -1 ) );
		assertEquals( MAX, pool.points() );
	}

	@Test
	void maxGrowsWithSlots() {
		assertEquals( 10, EssencePool.maxFor( 1 ) );
		assertEquals( 15, EssencePool.maxFor( 2 ) );
		assertEquals( 30, EssencePool.maxFor( 5 ) );
		EssencePool pool = new EssencePool();
		pool.tick( 15 * 3, EssencePool.maxFor( 2 ) );
		assertEquals( 13, pool.points() );
		pool.fill( EssencePool.maxFor( 2 ) );
		assertEquals( 15, pool.points() );
	}

	@Test
	void survivesBundle() {
		EssencePool pool = new EssencePool();
		pool.trySpend( 6 );
		pool.tick( 7, MAX );
		Bundle bundle = new Bundle();
		pool.storeInBundle( bundle );

		EssencePool loaded = new EssencePool();
		loaded.restoreFromBundle( bundle );
		assertEquals( 4, loaded.points() );
		loaded.tick( 8, MAX );
		assertEquals( 5, loaded.points() );
	}
}
