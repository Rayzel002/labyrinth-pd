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

//The Tracker passive: branded monsters near you show through walls. Pure.
public class TrackerRules {

	static final int TAN_RADIUS = 6;
	static final int EXILE_RADIUS = 10;

	//0 without the passive, 6 for Tan, 10 for Exile; the largest owned wins.
	public static int radius( boolean tan, boolean exile ) {
		return exile ? EXILE_RADIUS : tan ? TAN_RADIUS : 0;
	}

	public static boolean reveals( int dist, int radius, int stacks ) {
		return radius > 0 && stacks > 0 && dist <= radius;
	}
}
