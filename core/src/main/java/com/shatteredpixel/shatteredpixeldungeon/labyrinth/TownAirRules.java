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

//Pure rules for the town's air: which chimneys smoke and where the smoke, snow and shrine motes appear.
//No engine imports, so they are unit-tested. All areas are {x, y, width, height} in world pixels.
public class TownAirRules {

	//the chimney-top cells, from building() in art/town/make_town1.py (x0 + chimney, foot_y - 6)
	public static final int[][] CHIMNEYS = {
			{ 5, 7 }, { 34, 7 }, { 6, 17 }, { 13, 17 }, { 26, 17 }, { 36, 17 }
	};

	//the chimneys that smoke: fixed, so the town looks the same on every visit
	private static final int[] SMOKING = { 0, 2, 3, 5 };

	public static int[][] smoking() {
		int[][] out = new int[SMOKING.length][];
		for (int i = 0; i < SMOKING.length; i++) {
			out[i] = CHIMNEYS[SMOKING[i]].clone();
		}
		return out;
	}

	//a thin strip at the chimney top: the chimney is drawn in the lower half of its cell
	public static float[] smokeArea( int cellX, int cellY, float size ) {
		float width = size * 0.25f;
		return new float[]{ cellX * size + (size - width) / 2f, cellY * size + size * 0.6f, width, size * 0.1f };
	}

	//inside the 3x2 gate arch (columns gateX-1..gateX+1, rows gateY-1..gateY), a little in from the stone
	public static float[] moteArea( int gateX, int gateY, float size ) {
		float inset = size * 0.2f;
		return new float[]{ (gateX - 1) * size + inset, (gateY - 1) * size + inset,
				3 * size - 2 * inset, 2 * size - 2 * inset };
	}

	//the part of the map the camera sees: the snow only falls where it can be seen
	public static float[] snowArea( float scrollX, float scrollY, float viewW, float viewH, float mapW, float mapH ) {
		float x0 = Math.max( 0f, scrollX );
		float y0 = Math.max( 0f, scrollY );
		float x1 = Math.min( mapW, scrollX + viewW );
		float y1 = Math.min( mapH, scrollY + viewH );
		return new float[]{ x0, y0, Math.max( 0f, x1 - x0 ), Math.max( 0f, y1 - y0 ) };
	}
}
