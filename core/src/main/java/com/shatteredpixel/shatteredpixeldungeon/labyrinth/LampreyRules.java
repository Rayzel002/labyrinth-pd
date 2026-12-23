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

//The Sewer Lamprey's numbers. Pure.
public class LampreyRules {

	//Turns after a hold ends before it can latch again (counted only while it holds nothing).
	public static final int LATCH_COOLDOWN = 3;

	//HP a hold takes from its victim each turn: 1 on depth 2, 2 deeper.
	public static int drain( int depth ) {
		return depth <= 2 ? 1 : 2;
	}

	//What a Lamprey out of water takes each turn.
	public static int landDamage( int ht ) {
		return Math.max( 1, ht / 5 );
	}
}
