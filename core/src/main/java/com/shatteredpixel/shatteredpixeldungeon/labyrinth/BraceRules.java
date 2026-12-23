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

//The numbers behind BRACE: a few turns rooted in place with extra flat armour, shoving melee attackers back. Pure.
public final class BraceRules {

	public static final int TURNS = 3;
	public static final int ARMOR = 4;
	public static final int KNOCKBACK_TILES = 1;

	private BraceRules() {
	}

	//The flat armour a brace adds: the core counts x1.5 like every other fixed stat.
	public static int armor( boolean fromCore ) {
		return fromCore ? EssenceStatRules.coreValue( ARMOR ) : ARMOR;
	}

	//True when an enemy that hit the hero is shoved back: only a melee hit, only while braced.
	public static boolean knocksBack( boolean braced, boolean meleeHit ) {
		return braced && meleeHit;
	}
}
