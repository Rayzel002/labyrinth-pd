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

//Swap (Brown Rat): trade places with an enemy up to RANGE tiles away that you can see. Enemies only; bosses,
//minibosses and immovable monsters are refused, a held or rooted hero cannot swap, and neither can a target
//that cannot move (held, paralysed, rooted). The hero is also refused a landing on a pit or trap unless flying,
//and a large target is refused when the hero stands in a narrow cell. Pure: callers pass plain values.
public class SwapRules {

	public static final int RANGE = 2;
	//The swapped enemy loses this many turns, as an ally swap in Shattered does.
	public static final float TARGET_DELAY = 1f;

	public enum Result { OK, NOT_ENEMY, HERO_STUCK, TOO_BIG, TARGET_STUCK, BAD_LANDING, TOO_NARROW, TOO_FAR, NO_SIGHT }

	public static Result check( int distance, boolean lineOfSight, boolean enemy, boolean boss, boolean miniboss,
			boolean immovable, boolean heroRooted, boolean targetStuck,
			boolean landingHazard, boolean largeInNarrow ) {
		if (!enemy) return Result.NOT_ENEMY;
		if (heroRooted) return Result.HERO_STUCK;
		if (boss || miniboss || immovable) return Result.TOO_BIG;
		if (targetStuck) return Result.TARGET_STUCK;
		if (landingHazard) return Result.BAD_LANDING;
		if (largeInNarrow) return Result.TOO_NARROW;
		if (distance < 1 || distance > RANGE) return Result.TOO_FAR;
		if (!lineOfSight) return Result.NO_SIGHT;
		return Result.OK;
	}
}
