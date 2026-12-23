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

//Pure arithmetic for the per-item "found this dive" count. The count is a
//number of units, not a flag, because picking up a stack merges it into a
//carried stack and the picked-up object is discarded.
public class DiveLoot {

	//How many units of a stack are lost on death. Never more than the stack holds.
	public static int unitsToDrop( int quantity, int foundQty ) {
		return Math.max( 0, Math.min( quantity, foundQty ) );
	}

	public static int merge( int foundA, int foundB ) {
		return foundA + foundB;
	}

	//How many found units travel with a piece split off a stack. Found units go first.
	public static int splitShare( int foundQty, int amount ) {
		return Math.max( 0, Math.min( foundQty, amount ) );
	}
}
