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

//Which town features have opened, from what the character has done. Pure: callers pass plain values.
public class TownUnlocks {

	private TownUnlocks() {}

	//Vials open once a first dive has ended (or a second has begun).
	public static boolean vialsOpen( int divesStarted, boolean inDive ) {
		return divesStarted >= 2 || ( divesStarted == 1 && !inDive );
	}

	//The forge opens once the first region's boss has ever been beaten.
	public static boolean forgeOpen( boolean firstBossBeaten ) {
		return firstBossBeaten;
	}

	//The message key of the line the guild clerk says.
	public static String clerkLineKey( boolean vials, boolean forge ) {
		if (forge) return "line_forge";
		return vials ? "line_vials" : "line";
	}
}
