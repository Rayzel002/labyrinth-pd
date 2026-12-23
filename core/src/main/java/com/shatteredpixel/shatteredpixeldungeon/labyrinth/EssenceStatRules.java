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

//Evasion and accuracy lines are percent multipliers, not flat points: each line (a penalty line counts -1)
//is +10% of the hero's own skill. HP and damage stay flat, armor rolls. Pure.
public class EssenceStatRules {

	public static final int PERCENT_PER_LINE = 10;
	private static final float MIN_MULT = 0.1f;

	//True for the stats whose total counts lines and applies as a percent.
	public static boolean isPercent( EssenceStat stat ) {
		return stat == EssenceStat.ACCURACY || stat == EssenceStat.EVASION;
	}

	//The percent bonus of a total number of lines: 2 lines = 20.
	public static int percent( int lines ) {
		return lines * PERCENT_PER_LINE;
	}

	//The core counts x1.5 of each fixed stat line, rounded half up (7 becomes 11, 1 becomes 2, -1 stays -1).
	public static int coreValue( int value ) {
		return Math.floorDiv( 3 * value + 1, 2 );
	}

	//The multiplier on the hero's skill, never below 0.1.
	public static float mult( int lines ) {
		return Math.max( MIN_MULT, 1f + percent( lines ) / 100f );
	}

	//Armour rolls like Shattered armour: a positive total raises the top of a 0..total roll, a penalty stays flat.
	public static int armorRollMin( int total ) {
		return Math.min( 0, total );
	}

	public static int armorRollMax( int total ) {
		return total;
	}
}
