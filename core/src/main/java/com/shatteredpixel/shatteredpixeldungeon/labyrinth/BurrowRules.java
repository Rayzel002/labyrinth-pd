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

//Burrow (Grey Rat): tunnel through one plain wall tile next to you into the open cell straight behind it. The
//wall stays (you pass through it). Only WALL and WALL_DECO can be tunnelled: doors, secret and locked doors,
//barricades, shelves, statues, crystals and every other solid tile are refused, and so is the level edge.
//Pure: callers pass the map as terrain ids.
public class BurrowRules {

	//Turns a burrow takes.
	public static final float TIME = 0.5f;

	//The cell behind the wall where the hero comes out, or -1 when the wall cannot be tunnelled.
	public static int exit( int hero, int wall, int width, int[] terrain ) {
		if (terrain == null || width <= 0 || !inside( hero, width, terrain.length ) || !inside( wall, width, terrain.length )) {
			return -1;
		}
		//A tap two tiles away in a straight line means the wall between: Shattered draws a wall's top raised
		//over the cell behind it, so a tap aimed at the wall often lands there.
		int tapDx = wall % width - hero % width;
		int tapDy = wall / width - hero / width;
		if (( Math.abs( tapDx ) == 2 && tapDy == 0 ) || ( tapDx == 0 && Math.abs( tapDy ) == 2 )) {
			wall = hero + tapDx / 2 + ( tapDy / 2 ) * width;
		}
		int step = wall - hero;
		int dx = wall % width - hero % width;
		boolean orthogonal = step == width || step == -width || ( step == 1 && dx == 1 ) || ( step == -1 && dx == -1 );
		if (!orthogonal || !tunnelable( terrain[wall] )) return -1;
		int behind = wall + step;
		if (!inside( behind, width, terrain.length ) || !open( terrain[behind] )) return -1;
		return behind;
	}

	//True when the wall ring of the room's rectangle holds a locked door, or any cell inside it is a crystal door. An opened vault has an ordinary
	//door, so it is allowed. Bounds are the room's own inclusive left, top, right and bottom.
	public static boolean sealedRoom( int[] terrain, int width, int left, int top, int right, int bottom ) {
		for (int y = top; y <= bottom; y++) {
			for (int x = left; x <= right; x++) {
				boolean ring = x == left || x == right || y == top || y == bottom;
				int cell = x + y * width;
				if (x < 0 || y < 0 || x >= width || cell >= terrain.length) continue;
				//a crystal vault paints its crystal doors inside the rect; a locked door is on the wall ring
				if (terrain[cell] == Terrain.CRYSTAL_DOOR || ring && terrain[cell] == Terrain.LOCKED_DOOR) return true;
			}
		}
		return false;
	}

	//Plain stone only.
	public static boolean tunnelable( int terrain ) {
		return terrain == Terrain.WALL || terrain == Terrain.WALL_DECO;
	}

	//A cell the hero can stand on: walkable and not a pit or a trap.
	private static boolean open( int terrain ) {
		int flags = Terrain.flags[terrain];
		return ( flags & Terrain.PASSABLE ) != 0 && ( flags & ( Terrain.AVOID | Terrain.PIT ) ) == 0;
	}

	//Level.insideMap: not in the outer ring of cells.
	private static boolean inside( int cell, int width, int length ) {
		return cell >= width && cell < length - width && cell % width != 0 && cell % width != width - 1;
	}
}
