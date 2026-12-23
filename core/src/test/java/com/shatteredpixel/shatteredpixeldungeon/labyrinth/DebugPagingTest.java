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

class DebugPagingTest {

	@Test
	void emptyListHasOnePage() {
		assertEquals( 1, DebugPaging.pageCount( 0, 5 ) );
	}

	@Test
	void pageCountRoundsUp() {
		assertEquals( 1, DebugPaging.pageCount( 5, 5 ) );
		assertEquals( 2, DebugPaging.pageCount( 6, 5 ) );
		assertEquals( 4, DebugPaging.pageCount( 20, 6 ) );
	}

	@Test
	void sliceBoundsOfFirstMiddleAndLastPage() {
		assertEquals( 0, DebugPaging.start( 0, 5 ) );
		assertEquals( 5, DebugPaging.end( 0, 12, 5 ) );
		assertEquals( 5, DebugPaging.start( 1, 5 ) );
		assertEquals( 10, DebugPaging.end( 1, 12, 5 ) );
		assertEquals( 12, DebugPaging.end( 2, 12, 5 ) );
	}

	@Test
	void clampKeepsPageInRange() {
		assertEquals( 0, DebugPaging.clamp( -3, 12, 5 ) );
		assertEquals( 2, DebugPaging.clamp( 9, 12, 5 ) );
		assertEquals( 0, DebugPaging.clamp( 4, 0, 5 ) );
	}

	@Test
	void navigationOnlyWhereThereIsSomewhereToGo() {
		assertFalse( DebugPaging.hasPrev( 0 ) );
		assertTrue( DebugPaging.hasNext( 0, 12, 5 ) );
		assertTrue( DebugPaging.hasPrev( 1 ) );
		assertFalse( DebugPaging.hasNext( 2, 12, 5 ) );
		assertFalse( DebugPaging.hasNext( 0, 5, 5 ) );
	}

	@Test
	void pageSizeKeepsAWindowShort() {
		assertTrue( DebugPaging.PAGE_SIZE <= 6 );
	}
}
