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

//Pure rules for what a hero level is worth. Power lives in essences, so a level adds little max HP.
public class LevelRules {

	//Max HP a hero level gives. Shattered gives 5.
	public static final int HP_PER_LEVEL = 1;

	private static final int SHATTERED_HP_PER_LEVEL = 5;

	//Added to Shattered's max HP (20 + 5 per level above 1) so each level is worth HP_PER_LEVEL instead.
	public static int hpOffset( int heroLevel ) {
		return ( HP_PER_LEVEL - SHATTERED_HP_PER_LEVEL ) * Math.max( 0, heroLevel - 1 );
	}
}
