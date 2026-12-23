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

import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;

//The Hornfather's numbers and decisions. Pure: callers pass plain values.
public class HornfatherRules {

	//It winds up when the hero is 2-6 tiles away on a line; 3-4 is the best place to wind up from.
	public static final int WINDUP_MIN = 2;
	public static final int WINDUP_MAX = 6;
	public static final int BEST_MIN = 3;
	public static final int BEST_MAX = 4;
	//A charge runs at most this many tiles.
	public static final int MAX_CHARGE = 8;
	//Charge damage: 1 per tile on top of the beast's own roll, at most MAX_BONUS.
	public static final int DAMAGE_PER_TILE = 1;
	public static final int MAX_BONUS = 6;
	//Turns staggered after smashing into a pillar, a wall, or a wall once raged.
	public static final int PILLAR_STUN = 3;
	public static final int WALL_STUN = 1;
	public static final int RAGE_WALL_STUN = 1;
	//Turns (not stunned) after a charge before it winds up again.
	public static final int COOLDOWN = 2;
	public static final int RAGE_COOLDOWN = 1;
	//Turns winded (defence 0) after a charge that struck its target or ran out into open floor.
	public static final int WINDED_TURNS = 1;
	//Back-offs in a row before an adjacent Hornfather stops retreating and gores.
	static final int MAX_BACKOFFS = 1;

	//What a charge ran into. NONE: it ran out of road or met a hazard or a friend.
	public enum Impact { HIT, PILLAR, WALL, NONE }

	public static int chargeBonus( int tiles ) {
		return Math.min( Math.max( 0, tiles ) * DAMAGE_PER_TILE, MAX_BONUS );
	}

	//The index of the cell that stopped a charge that ended against a wall, or -1 for any other outcome.
	//planCharge reports a wall as (moved = i - 1), so the blocker is one past the last cell entered.
	public static int blockerIndex( MomentumRules.ChargePlan plan ) {
		return plan.outcome == MomentumRules.Outcome.WALL ? plan.moved + 1 : -1;
	}

	public static Impact impact( MomentumRules.Outcome outcome, boolean blockerIsPillar ) {
		switch (outcome) {
			case HIT: return Impact.HIT;
			case WALL: return blockerIsPillar ? Impact.PILLAR : Impact.WALL;
			default: return Impact.NONE;
		}
	}

	public static int stunTurns( Impact impact, boolean raged ) {
		switch (impact) {
			case PILLAR: return PILLAR_STUN;
			case WALL: return raged ? RAGE_WALL_STUN : WALL_STUN;
			default: return 0;
		}
	}

	//A charge that struck something living or ended in open floor leaves it winded; pillar and wall stun instead.
	public static boolean windedAfter( Impact impact ) {
		return impact == Impact.HIT || impact == Impact.NONE;
	}

	public static int defence( int base, boolean winded ) {
		return winded ? 0 : base;
	}

	//What a pillar becomes after the raged beast stuns itself on it: whole -> cracked -> rubble floor. Before the
	//rage, and for any other terrain, nothing changes.
	public static int pillarAfterStun( int terrain, boolean raged ) {
		if (!raged) return terrain;
		if (terrain == Terrain.STATUE) return Terrain.STATUE_SP;
		if (terrain == Terrain.STATUE_SP) return Terrain.EMPTY_DECO;
		return terrain;
	}

	public static int cooldown( boolean raged ) {
		return raged ? RAGE_COOLDOWN : COOLDOWN;
	}

	//At half health or less.
	public static boolean raged( int hp, int ht ) {
		return hp * 2 <= ht;
	}

	//Adjacent to its enemy, it first backs off to line up a charge; if the enemy follows it gores.
	public static boolean goresUpClose( boolean adjacent, int backoffsInARow ) {
		return adjacent && backoffsInARow >= MAX_BACKOFFS;
	}

	//The cells the charge will cross if the hero has moved away: the hero's cell is open, so the line runs
	//on to what really stops it. Index 0 (the start) is copied as is.
	public static int[] previewKinds( int[] kinds ) {
		int[] out = kinds.clone();
		for (int i = 1; i < out.length; i++) {
			if (out[i] == MomentumRules.CHAR) out[i] = MomentumRules.OPEN;
		}
		return out;
	}
}
