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

//The Green Snake's Strike: spend all momentum to lunge and bite, leaving a snake brand per tile. Pure.
public class StrikeRules {

	public static final int MIN_TILES = 2;

	//How far the lunge goes: all the momentum, at least 2, at most the momentum cap.
	public static int tiles( int momentum ) {
		return Math.max( MIN_TILES, Math.min( MomentumRules.MAX, momentum ) );
	}

	public static final int MAX_BRANDS = 2;
	static final int TILES_PER_BRAND = 2;

	//Snake brands the bite leaves, rounded up: 1-2 tiles leave one, 3 or more leave two (the cap).
	public static int brands( int tilesCovered ) {
		if (tilesCovered <= 0) return 0;
		return Math.min( MAX_BRANDS, ( tilesCovered + TILES_PER_BRAND - 1 ) / TILES_PER_BRAND );
	}

	//A lunge only goes when it ends on an enemy to bite, after moving at least one tile.
	public static boolean bites( MomentumRules.ChargePlan plan ) {
		return MomentumRules.lungeHits( plan );
	}
}
