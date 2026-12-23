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

//Where a charger can line up on its enemy, for any range. Pure: the Ram Beetle (2-5 tiles) and the Hornfather
//(2-6 tiles) both use it.
public class ChargeLineRules {

	//True when the target is on the charger's row, column or diagonal, min to max tiles away.
	public static boolean linedUp( int from, int to, int width, int min, int max ) {
		if (from < 0 || to < 0) return false;
		int dx = Math.abs( to % width - from % width );
		int dy = Math.abs( to / width - from / width );
		int dist = Math.max( dx, dy );
		if (dist < min || dist > max) return false;
		return dx == 0 || dy == 0 || dx == dy;
	}

	//The step (one of the 8 neighbours of pos) that lines the charger up with the enemy, or -1 when none does.
	//canStep: the cell is free and walkable. clearLine: nothing blocks the line from that cell to the enemy.
	//A cell bestMin to bestMax tiles away beats any other; ties keep the first found.
	public static int bestLineUpCell( int pos, int enemy, int width, int length, int min, int max, int bestMin,
			int bestMax, Fn.CellTest canStep, Fn.CellTest clearLine ) {
		if (pos < 0 || enemy < 0 || width <= 0) return -1;
		int best = -1;
		int bestScore = Integer.MAX_VALUE;
		for (int dy = -1; dy <= 1; dy++) {
			for (int dx = -1; dx <= 1; dx++) {
				if (dx == 0 && dy == 0) continue;
				int x = pos % width + dx;
				if (x < 0 || x >= width) continue;
				int cell = pos + dy * width + dx;
				if (cell < 0 || cell >= length) continue;
				if (!canStep.test( cell ) || !linedUp( cell, enemy, width, min, max ) || !clearLine.test( cell )) continue;
				int dist = Math.max( Math.abs( cell % width - enemy % width ), Math.abs( cell / width - enemy / width ) );
				int score = dist >= bestMin && dist <= bestMax ? 0 : 1;
				if (score < bestScore) {
					best = cell;
					bestScore = score;
				}
			}
		}
		return best;
	}

	//The cells of the straight line from a cell toward another, the start first, at most maxTiles further. The
	//same line as Ballistica draws, but it also takes in the first cell of the map's border ring, which Ballistica
	//leaves out: a charge into the outer wall has to meet that wall to be stopped by it. Never wraps a row.
	public static int[] path( int from, int to, int width, int height, int maxTiles ) {
		int x0 = from % width, y0 = from / width;
		int dx = to % width - x0;
		int dy = to / width - y0;
		int stepX = dx > 0 ? 1 : -1;
		int stepY = dy > 0 ? 1 : -1;
		dx = Math.abs( dx );
		dy = Math.abs( dy );
		boolean alongX = dx > dy;
		int dA = alongX ? dx : dy;
		int dB = alongX ? dy : dx;
		int err = dA / 2;
		int x = x0, y = y0;
		int[] cells = new int[maxTiles + 1];
		int n = 0;
		while (n <= maxTiles && x >= 0 && x < width && y >= 0 && y < height) {
			cells[n++] = y * width + x;
			if (n > 1 && ( x == 0 || y == 0 || x == width - 1 || y == height - 1 )) break;
			if (alongX) x += stepX; else y += stepY;
			err += dB;
			if (err >= dA) {
				err -= dA;
				if (alongX) y += stepY; else x += stepX;
			}
		}
		return java.util.Arrays.copyOf( cells, n );
	}
}
