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

//Pure rules for which NPC quest comes back when a region reshuffles. Region 0 has the Ghost,
//region 1 the Wandmaker. No engine imports, so they are unit-tested.
public class QuestRules {

	//An unfinished quest is rolled again; a finished one stays finished.
	public static boolean reset( int region, boolean completed ) {
		return ( region == 0 || region == 1 ) && !completed;
	}

	//The Wandmaker's wands are gear, which only exists in a region's first layout. In a capped
	//region the quest is closed for good instead of rolled again.
	public static boolean retire( int region, boolean completed, boolean capped ) {
		return region == 1 && !completed && capped;
	}
}
