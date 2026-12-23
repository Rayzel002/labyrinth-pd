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

//Page arithmetic for the debug lists, so a long list never runs off a phone screen. Pure.
final class DebugPaging {

	//Five entries plus the Previous and Next rows still fit a 720px-tall phone in landscape (each row is 20 game pixels).
	static final int PAGE_SIZE = 5;

	private DebugPaging() {}

	static int pageCount( int total, int size ) {
		return Math.max( 1, ( total + size - 1 ) / size );
	}

	static int clamp( int page, int total, int size ) {
		return Math.max( 0, Math.min( page, pageCount( total, size ) - 1 ) );
	}

	static int start( int page, int size ) {
		return page * size;
	}

	static int end( int page, int total, int size ) {
		return Math.min( total, ( page + 1 ) * size );
	}

	static boolean hasPrev( int page ) {
		return page > 0;
	}

	static boolean hasNext( int page, int total, int size ) {
		return page < pageCount( total, size ) - 1;
	}
}
