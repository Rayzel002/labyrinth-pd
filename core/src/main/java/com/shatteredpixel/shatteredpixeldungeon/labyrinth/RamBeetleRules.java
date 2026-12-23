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

//The Ram Beetle's numbers. Pure.
public class RamBeetleRules {

	//Slower than the hero (1.0), so a fleeing hero can line it up and a chasing hero catches it.
	public static final float SPEED = 0.75f;
	public static final int HP = 24;
	public static final int ARMOR_MIN = 1;
	public static final int ARMOR_MAX = 4;
	//Weak up close; the charge has its own, stronger base on top of which each tile adds DAMAGE_PER_TILE.
	public static final int MELEE_MIN = 1;
	public static final int MELEE_MAX = 3;
	public static final int CHARGE_MIN = 2;
	public static final int CHARGE_MAX = 5;
	//Standing 3 or 4 tiles from the hero is the best place to wind up from.
	static final int BEST_MIN = 3;
	static final int BEST_MAX = 4;
	public static final int MIN_RANGE = 2;
	public static final int MAX_RANGE = 5;
	//A charge runs at most this many tiles.
	public static final int MAX_CHARGE = 8;
	public static final int DAMAGE_PER_TILE = 2;
	public static final int WALL_STUN_TURNS = 2;
	//Turns after a charge before it winds up again.
	public static final int COOLDOWN = 3;

	//Back-offs in a row before an adjacent beetle stops retreating and bites.
	static final int MAX_BACKOFFS = 1;

	//Adjacent to its enemy, the beetle first backs off to line up a charge; if the enemy follows it bites, so a
	//chase never runs with no retaliation.
	public static boolean bitesUpClose( boolean adjacent, int backoffsInARow ) {
		return adjacent && backoffsInARow >= MAX_BACKOFFS;
	}

	//True when the target is on the beetle's row, column or diagonal, 2 to 5 tiles away.
	public static boolean linedUp( int from, int to, int width ) {
		return ChargeLineRules.linedUp( from, to, width, MIN_RANGE, MAX_RANGE );
	}

	//Extra damage on the hit: 2 per tile travelled.
	public static int chargeBonus( int tiles ) {
		return Math.max( 0, tiles ) * DAMAGE_PER_TILE;
	}

	//The step (one of the 8 neighbours of pos) that lines the beetle up with the enemy, or -1 when none does.
	//A cell 3-4 tiles away beats 2 or 5; it is never adjacent (linedUp needs 2+). Ties keep the first found.
	public static int bestLineUpCell( int pos, int enemy, int width, int length, Fn.CellTest canStep,
			Fn.CellTest clearLine ) {
		return ChargeLineRules.bestLineUpCell( pos, enemy, width, length, MIN_RANGE, MAX_RANGE, BEST_MIN, BEST_MAX,
				canStep, clearLine );
	}
}
