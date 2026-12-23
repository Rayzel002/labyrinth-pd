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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;

//Which roof cells of the town get a snow variant, and which one. Pure rules: the same seed gives the same roofs, so a
//game's town looks the same on every load. The house list mirrors the building() calls of art/town/make_town1.py.
final class RoofSnowRules {

	static final int NONE = -1;
	static final int VARIANTS = 4;          //per row of labyrinth_roof_snow.png
	static final int FRAMES = 4 * VARIANTS; //rows: north, ridge, body, eave
	private static final double[] CHANCE = { 0.3, 0.4, 0.3, 0.4 };

	//x of the left wall, width, top (north) row, chimney column offset
	private static final int[][] HOUSES = {
			{ 4, 7, 8, 1 }, { 28, 8, 8, 6 },
			{ 2, 6, 18, 4 }, { 9, 6, 18, 4 }, { 24, 8, 18, 2 }, { 33, 5, 18, 3 }
	};

	private static int[][] cells;

	private RoofSnowRules() {}

	//Roof cells as {x, y, kind}, kind 0 north, 1 ridge, 2 body, 3 eave. Every column but the first and last; the north row
	//also skips the chimney column. Ordered house, then column, then row.
	static int[][] cells() {
		if (cells == null) {
			ArrayList<int[]> list = new ArrayList<>();
			for (int[] h : HOUSES) {
				for (int i = 1; i < h[1] - 1; i++) {
					for (int kind = 0; kind < 4; kind++) {
						if (kind == 0 && i == h[3]) continue;
						list.add( new int[]{ h[0] + i, h[2] + kind, kind } );
					}
				}
			}
			cells = list.toArray( new int[0][] );
		}
		return cells;
	}

	//One entry per town cell: NONE, or the frame (kind * VARIANTS + variant) of the snow sheet.
	static int[] pick( long seed ) {
		int[] out = new int[TownLayout.WIDTH * TownLayout.HEIGHT];
		Arrays.fill( out, NONE );
		Random rng = new Random( seed * 0x9E3779B97F4A7C15L + 0x5851F42D4C957F2DL );
		for (int[] c : cells()) {
			int at = c[1] * TownLayout.WIDTH + c[0];
			double roll = rng.nextDouble();
			if (out[at - 1] != NONE || roll >= CHANCE[c[2]]) continue;
			out[at] = c[2] * VARIANTS + rng.nextInt( VARIANTS );
		}
		return out;
	}
}
