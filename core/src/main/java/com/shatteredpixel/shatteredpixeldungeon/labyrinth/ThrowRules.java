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

import com.watabou.utils.Random;

//Where a thrown character lands and what it takes (Pincer, slice 1). Pure: callers pass the cell data.
public class ThrowRules {

	//A held enemy flies up to FREE_TILES for nothing; each extra tile costs 1 Soul Power, up to MAX_TILES.
	public static final int FREE_TILES = 2;
	public static final int MAX_TILES = 5;
	public static final int WALL_BONUS = 3;
	//Turns a thrown enemy is stunned when it hits a wall.
	public static final int WALL_STUN_TURNS = 1;
	//A held monster thrown into another character stuns both.
	public static final int COLLISION_STUN_TURNS = 1;

	public enum Impact { NONE, WALL, CHAR }

	//The result of planning a flight. tiles 0 with Impact.NONE means the throw is refused.
	public static class ThrowPlan {
		public final int landCell;
		public final int tiles;
		public final Impact impact;
		//The cell of the character that was hit, or -1.
		public final int hitCell;

		ThrowPlan( int landCell, int tiles, Impact impact, int hitCell ) {
			this.landCell = landCell;
			this.tiles = tiles;
			this.impact = impact;
			this.hitCell = hitCell;
		}

		public boolean refused() {
			return tiles == 0 && impact == Impact.NONE;
		}
	}

	//Walks the path (path[0] is the start cell, not entered) for up to maxTiles cells. It stops before a solid
	//cell (wall impact), before an occupied cell (char impact) and before the hero's cell (no impact).
	public static ThrowPlan plan( int[] path, int maxTiles, boolean[] solid, boolean[] occupied, int heroCell ) {
		int land = path[0];
		int tiles = 0;
		for (int i = 1; i < path.length && i <= maxTiles; i++) {
			int cell = path[i];
			if (solid[cell]) return new ThrowPlan( land, tiles, Impact.WALL, -1 );
			if (cell == heroCell) return new ThrowPlan( land, tiles, Impact.NONE, -1 );
			if (occupied[cell]) return new ThrowPlan( land, tiles, Impact.CHAR, cell );
			land = cell;
			tiles = i;
		}
		return new ThrowPlan( land, tiles, Impact.NONE, -1 );
	}

	//Soul Power a throw of this many tiles costs.
	public static int cost( int tiles ) {
		return Math.max( 0, Math.min( tiles, MAX_TILES ) - FREE_TILES );
	}

	//How far a throw at a cell this far away may fly: the distance, at least 1 and at most MAX_TILES.
	public static int reach( int distance ) {
		return Math.max( 1, Math.min( distance, MAX_TILES ) );
	}

	//The farthest throw these Soul Power points pay for.
	public static int affordableTiles( int points ) {
		return Math.min( MAX_TILES, FREE_TILES + Math.max( 0, points ) );
	}

	//A thrown character only hurts what it hits when that is not an ally of the hero.
	public static boolean collisionHurts( boolean hitIsAlly ) {
		return !hitIsAlly;
	}

	//A random roll from tiles to twice the tiles. Uses the current generator.
	public static int roll( int tiles ) {
		return Random.IntRange( tiles, 2 * tiles );
	}

	//The damage for a roll: a wall adds WALL_BONUS; a character hit is at least 1, so even a point-blank throw hurts.
	public static int damage( int tiles, Impact impact, int roll ) {
		switch (impact) {
			case WALL:
				return roll + WALL_BONUS;
			case CHAR:
				return Math.max( 1, roll );
			default:
				return roll;
		}
	}
}
