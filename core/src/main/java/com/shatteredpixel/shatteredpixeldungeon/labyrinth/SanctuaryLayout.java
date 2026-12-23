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

//The Sanctuary hub's map, parsed from ASCII art. Pure data, so it can be tested without the engine.
//
//A tall nave: the hero arrives at the bottom (just above E) and climbs past the lair gates, in pairs on the
//left and right (0 and 1 lowest, 4 and 5 highest), to the clerk at the top.
//# wall   . open ground   o statue   E the way back to the town (never on the border)   0 to 5 the gates of the six lairs   c the clerk
public class SanctuaryLayout {

	private static final String[] MAP = {
			"###########",
			"####.c.####",
			"###.....###",
			"##.......##",
			"##.......##",
			"##.o...o.##",
			"##.......##",
			"##.......##",
			"##.......##",
			"#4.......5#",
			"##.......##",
			"##.......##",
			"##.o...o.##",
			"#2.......3#",
			"##.......##",
			"##.......##",
			"##.o...o.##",
			"#0.......1#",
			"##.......##",
			"##.......##",
			"##.......##",
			"#####E#####",
			"###########"
	};

	public static final int WIDTH = MAP[0].length();
	public static final int HEIGHT = MAP.length;

	public static int entranceCell() {
		return find( 'E' );
	}

	//Open ground directly above the entrance: where a hero from the town or a revived hero stands.
	public static int arrivalCell() {
		return entranceCell() - WIDTH;
	}

	//False for a hub saved before the nave: its cells no longer match this layout.
	public static boolean hasCurrentSize( int width, int height ) {
		return width == WIDTH && height == HEIGHT;
	}

	public static int gateCell( int lair ) {
		if (lair < 0 || lair >= SanctuaryRules.LAIRS) {
			throw new IllegalArgumentException( "no lair " + lair );
		}
		return find( (char) ( '0' + lair ) );
	}

	public static int clerkCell() {
		return find( 'c' );
	}

	public static int[] tiles() {
		return parse( MAP );
	}

	// ---- the lair template, shared by all six lairs ----

	//# wall   . open ground   o pillar   E the way back to the hub   B the beast   d a descendant
	//L a locked door (quarry only)
	private static final String[] LAIR = {
			"###############",
			"#.............#",
			"#......B......#",
			"#.............#",
			"#..o.......o..#",
			"#.............#",
			"#..d.......d..#",
			"#.............#",
			"#......d......#",
			"#.............#",
			"#..o.......o..#",
			"#.............#",
			"#.............#",
			"#.............#",
			"#######E#######",
			"###############"
	};

	// ---- the quarry: lair 0 only. Two ram beetles guard a locked door; behind it the Hornfather's pillar room ----

	//The beetle room (rows 15-21) is entered from the south. Its door (L, row 14) stays locked until the last
	//beetle dies. The boss room (rows 1-13) has four 2x2 pillars at the corners of a 5x5 arena, ringed by free
	//floor, with the beast in the centre: every diagonal from it ends in a pillar 3 tiles away, and the nub at
	//row 12 walls off the door column so no charge runs straight at the door.
	private static final String[] QUARRY = {
			"###############",
			"###.........###",
			"##...........##",
			"#..oo.....oo..#",
			"#..oo.....oo..#",
			"#.............#",
			"#.............#",
			"#......B......#",
			"#.............#",
			"#.............#",
			"#..oo.....oo..#",
			"#..oo.....oo..#",
			"##.....#.....##",
			"###.........###",
			"#######L#######",
			"###.........###",
			"##..d.....d..##",
			"#.............#",
			"#.............#",
			"#.............#",
			"##...........##",
			"###.........###",
			"#######E#######",
			"###############"
	};

	//Lair 0 is the quarry; every other lair uses the shared template.
	private static String[] lairMap( int lair ) {
		return lair == 0 ? QUARRY : LAIR;
	}

	public static int lairWidth( int lair ) {
		return lairMap( lair )[0].length();
	}

	public static int lairHeight( int lair ) {
		return lairMap( lair ).length;
	}

	public static int[] lairTiles( int lair ) {
		return parse( lairMap( lair ) );
	}

	public static int lairEntranceCell( int lair ) {
		return find( lairMap( lair ), 'E' );
	}

	public static int beastCell( int lair ) {
		return find( lairMap( lair ), 'B' );
	}

	//The locked door's cell, or -1 when the lair has none.
	public static int lockedDoorCell( int lair ) {
		String[] map = lairMap( lair );
		for (String row : map) {
			if (row.indexOf( 'L' ) >= 0) return find( map, 'L' );
		}
		return -1;
	}

	//True for a cell of the quarry's boss room, north of the locked door; false in every other lair.
	public static boolean inBeastRoom( int lair, int cell ) {
		int door = lockedDoorCell( lair );
		return door >= 0 && cell >= 0 && cell / lairWidth( lair ) < door / lairWidth( lair );
	}

	public static int[] descendantCells( int lair ) {
		String[] map = lairMap( lair );
		int width = lairWidth( lair );
		int[] found = new int[width * map.length];
		int n = 0;
		for (int y = 0; y < map.length; y++) {
			for (int x = 0; x < width; x++) {
				if (map[y].charAt( x ) == 'd') found[n++] = y * width + x;
			}
		}
		return java.util.Arrays.copyOf( found, n );
	}

	private static int find( char marker ) {
		return find( MAP, marker );
	}

	private static int find( String[] map, char marker ) {
		for (int y = 0; y < map.length; y++) {
			int x = map[y].indexOf( marker );
			if (x >= 0) return y * map[0].length() + x;
		}
		throw new IllegalStateException( "sanctuary map has no '" + marker + "'" );
	}

	private static int[] parse( String[] map ) {
		int w = map[0].length();
		int[] tiles = new int[w * map.length];
		for (int y = 0; y < map.length; y++) {
			for (int x = 0; x < w; x++) {
				tiles[y * w + x] = terrainFor( map[y].charAt( x ) );
			}
		}
		return tiles;
	}

	private static int terrainFor( char c ) {
		switch (c) {
			case '#': return Terrain.WALL;
			case '.':
			case 'c':
			case 'B':
			case 'd': return Terrain.EMPTY;
			case 'o': return Terrain.STATUE;
			case 'E': return Terrain.ENTRANCE;
			case 'L': return Terrain.LOCKED_DOOR;
			case '0': case '1': case '2': case '3': case '4': case '5': return Terrain.EXIT;
			default: throw new IllegalStateException( "unknown sanctuary map symbol '" + c + "'" );
		}
	}
}
