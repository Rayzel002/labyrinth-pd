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

//Hard shell: a protected hit loses a rolled flat amount, never a percentage, so it stays a small cushion
//late game instead of halving the biggest blows. Pure.
public final class ShellRules {

	public static final int MIN_ROLL = 1;
	public static final int MAX_ROLL = 4;

	private ShellRules() {
	}

	//Damage left after the shell takes off roll points (a negative roll takes nothing); never below 0.
	public static int reduce( int damage, int roll ) {
		return Math.max( 0, damage - Math.max( 0, roll ) );
	}
}
