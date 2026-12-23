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

//The cell the hero stood on before the last debug teleport, so "Back to where I was" can return. Pure.
final class TeleportBack {

	private int depth = -1;
	private int cell = -1;

	void remember( int depth, int from ) {
		this.depth = depth;
		this.cell = from;
	}

	boolean has( int depth ) {
		return cell != -1 && this.depth == depth;
	}

	int peek( int depth ) {
		return has( depth ) ? cell : -1;
	}

	void clear() {
		depth = -1;
		cell = -1;
	}

	//The remembered cell on this floor (or -1), swapping in the current cell so a second press returns again.
	int take( int depth, int current ) {
		if (cell == -1 || this.depth != depth) return -1;
		int back = cell;
		cell = current;
		return back;
	}
}
