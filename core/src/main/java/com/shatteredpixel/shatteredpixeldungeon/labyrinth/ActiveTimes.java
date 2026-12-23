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

//What an active's time means for the player. Pure.
public final class ActiveTimes {

	private ActiveTimes() {
	}

	//True for a power that takes no time.
	public static boolean instant( EssenceActive active ) {
		return active.time <= 0f;
	}

	//The text key suffix for a time: time_0, time_half, time_1 or time_2.
	public static String labelKey( float time ) {
		if (time <= 0f) return "time_0";
		if (time < 1f) return "time_half";
		if (time <= 1f) return "time_1";
		return "time_2";
	}
}
