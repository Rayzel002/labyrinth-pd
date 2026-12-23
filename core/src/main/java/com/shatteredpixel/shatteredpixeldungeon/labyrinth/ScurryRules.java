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

//Scurry (Brown Rat): a step away from an adjacent enemy stores GAIN momentum instead of 1. Pure.
public class ScurryRules {

	public static final int GAIN = 2;

	//The momentum one step from a cell to another stores: GAIN when it leaves an adjacent enemy behind, else 1.
	public static int gain( int from, int to, int width, int[] enemies ) {
		if (from < 0 || to < 0 || enemies == null) return 1;
		for (int enemy : enemies) {
			if (enemy >= 0 && HoldRules.adjacent( from, enemy, width ) && !HoldRules.adjacent( to, enemy, width )
					&& enemy != to) {
				return GAIN;
			}
		}
		return 1;
	}
}
