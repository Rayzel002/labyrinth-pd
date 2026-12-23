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

//Pure rule for where the way-home portal goes. Cells are indices into a row-major map.
//The portal is two wall cells side by side with open floor directly below both, so it
//shows on a south-facing wall face and never sits on a cell the hero can walk on.
final class PortalSite {

	static final int MIN_RANGE = 2;
	static final int MAX_RANGE = 3;

	private PortalSite() {}

	//The cells of the room holding start: a 4-way flood fill over open cells that never goes past a door
	//(the door cell itself is not part of the room). Start counts even when it is not open.
	static boolean[] room( boolean[] open, boolean[] door, int width, int start ) {
		boolean[] seen = new boolean[open.length];
		if (start < 0 || start >= open.length) return seen;
		java.util.ArrayDeque<Integer> queue = new java.util.ArrayDeque<>();
		seen[start] = true;
		queue.add( start );
		int[] steps = { 1, -1, width, -width };
		while (!queue.isEmpty()) {
			int cell = queue.poll();
			for (int step : steps) {
				int next = cell + step;
				if (next < 0 || next >= open.length || seen[next] || !open[next] || door[next]) continue;
				if (Math.abs( step ) == 1 && next / width != cell / width) continue;
				seen[next] = true;
				queue.add( next );
			}
		}
		return seen;
	}

	//Returns the left cell of the best wall pair, or -1 when there is none. Pairs whose nearest
	//cell is 2 to 3 tiles from the death cell win; otherwise the nearest pair does. Ties go to
	//the lowest cell. Cells marked blocked (already under another picture) are never used.
	static int choose( boolean[] wall, boolean[] open, boolean[] blocked, int width, int death ) {
		int best = -1;
		long bestCost = Long.MAX_VALUE;
		int deathX = death % width;
		int deathY = death / width;
		for (int cell = 0; cell + width < wall.length; cell++) {
			int x = cell % width;
			if (x + 1 >= width || !wall[cell] || !wall[cell + 1] || blocked[cell] || blocked[cell + 1]
					|| !open[cell + width] || !open[cell + 1 + width]) {
				continue;
			}
			int dy = Math.abs( cell / width - deathY );
			int dx = Math.min( Math.abs( x - deathX ), Math.abs( x + 1 - deathX ) );
			int distance = Math.max( dx, dy );
			boolean inRange = distance >= MIN_RANGE && distance <= MAX_RANGE;
			long cost = ( inRange ? 0L : 1000L ) + distance;
			if (cost < bestCost) {
				bestCost = cost;
				best = cell;
			}
		}
		return best;
	}
}
