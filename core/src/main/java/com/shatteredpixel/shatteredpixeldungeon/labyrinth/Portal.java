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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroAction;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.utils.Callback;


//Engine glue for the way-home portal: placing it in a wall when the boss dies, finding it
//when the hero taps, and asking before the hero goes home. Walking never triggers it.
public class Portal {

	//Opens the portal in a wall near the death cell. Returns false when no wall pair fits.
	static boolean open( Level level, int death ) {
		int length = level.length();
		boolean[] wall = new boolean[length];
		boolean[] open = new boolean[length];
		boolean[] blocked = coveredCells( level );
		for (int i = 0; i < length; i++) {
			wall[i] = level.map[i] == Terrain.WALL;
			open[i] = level.passable[i] && !level.avoid[i];
		}
		//the portal stays in the room where the beast fell; a level with no doors, or no site there, uses the whole map
		boolean[] door = new boolean[length];
		boolean anyDoor = false;
		for (int i = 0; i < length; i++) {
			door[i] = level.map[i] == Terrain.DOOR || level.map[i] == Terrain.OPEN_DOOR
					|| level.map[i] == Terrain.LOCKED_DOOR;
			anyDoor |= door[i];
		}
		int left = -1;
		if (anyDoor) {
			boolean[] room = PortalSite.room( open, door, level.width(), death );
			boolean[] inRoom = new boolean[length];
			for (int i = 0; i < length; i++) inRoom[i] = open[i] && room[i];
			left = PortalSite.choose( wall, inRoom, blocked, level.width(), death );
		}
		if (left < 0) {
			left = PortalSite.choose( wall, open, blocked, level.width(), death );
		}
		if (left < 0) {
			return false;
		}
		PortalTilemap portal = new PortalTilemap();
		portal.pos( left, level );
		level.customWalls.add( portal );
		GameScene.add( portal, true );
		return true;
	}

	//Cells under any custom tilemap of the level, so the portal never overlaps another picture.
	private static boolean[] coveredCells( Level level ) {
		boolean[] covered = new boolean[level.length()];
		java.util.ArrayList<CustomTilemap> all = new java.util.ArrayList<>( level.customTiles );
		all.addAll( level.customWalls );
		all.addAll( level.customTerrain );
		for (CustomTilemap tilemap : all) {
			for (int y = tilemap.tileY; y < tilemap.tileY + tilemap.tileH; y++) {
				for (int x = tilemap.tileX; x < tilemap.tileX + tilemap.tileW; x++) {
					if (x >= 0 && x < level.width() && y >= 0 && y < level.height()) {
						covered[y * level.width() + x] = true;
					}
				}
			}
		}
		return covered;
	}

	private static PortalTilemap at( int cell ) {
		Level level = Dungeon.level;
		if (level == null || cell < 0 || cell >= level.length()) {
			return null;
		}
		for (Object tilemap : level.customWalls) {
			if (tilemap instanceof PortalTilemap && ( (PortalTilemap) tilemap ).covers( cell, level.width() )) {
				return (PortalTilemap) tilemap;
			}
		}
		return null;
	}

	//True when the cell is one of the portal's wall cells.
	public static boolean isPortal( int cell ) {
		return at( cell ) != null;
	}

	//The cell the hero walks to: where the hero already stands if next to the portal, else the
	//free floor cell touching a portal cell (the one below first). -1 when none is free.
	public static int standCell( int cell ) {
		PortalTilemap portal = at( cell );
		if (portal == null) {
			return -1;
		}
		if (isNextTo( Dungeon.hero.pos )) {
			return Dungeon.hero.pos;
		}
		Level level = Dungeon.level;
		int w = level.width();
		int left = portal.tileY * w + portal.tileX;
		int[] order = { left + w, left + 1 + w, left + w - 1, left + 2 + w, left - 1, left + 2 };
		for (int stand : order) {
			if (stand >= 0 && stand < level.length() && level.passable[stand] && !level.avoid[stand]
					&& Actor.findChar( stand ) == null && isNextTo( stand )) {
				return stand;
			}
		}
		return -1;
	}

	//True when the cell touches a portal cell, diagonals included.
	public static boolean isNextTo( int cell ) {
		Level level = Dungeon.level;
		for (int offset : new int[]{ -1, 1, -level.width(), level.width(),
				-level.width() - 1, -level.width() + 1, level.width() - 1, level.width() + 1 }) {
			int neighbour = cell + offset;
			if (level.adjacent( cell, neighbour ) && isPortal( neighbour )) {
				return true;
			}
		}
		return false;
	}

	//The hero tapped a portal cell: the action to walk there, or null (with a message) when no free cell touches it.
	public static HeroAction.Portal clickAction( int cell ) {
		int stand = standCell( cell );
		if (stand == -1) {
			GLog.w( Messages.get( Portal.class, "blocked" ) );
			return null;
		}
		return new HeroAction.Portal( stand );
	}

	//One step of the hero's portal action: ask when next to it, else walk closer. Returns the action result.
	public static boolean act( int heroPos, int dst, Fn.CellTest getCloser, Runnable ready ) {
		if (isNextTo( heroPos )) {
			ready.run();
			ask();
			return false;
		} else if (getCloser.test( dst )) {
			return true;
		} else {
			GLog.w( Messages.get( Portal.class, "blocked" ) );
			ready.run();
			return false;
		}
	}

	//Shows the go-home / stay window.
	public static void ask() {
		ShatteredPixelDungeon.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				GameScene.show( new WndOptions( Messages.get( Portal.class, "title" ),
						Messages.get( Portal.class, SanctuaryRules.portalLeadsToDungeon( Dungeon.depth, Dungeon.branch )
								? "body_dungeon" : "body" ),
						Messages.get( Portal.class, "go" ),
						Messages.get( Portal.class, "stay" ) ) {
					@Override
					protected void onSelect( int index ) {
						if (index == 0) {
							goHome();
						}
					}
				} );
			}
		} );
	}

	//Same trip the old stairs made: up to the town, arriving at its gate.
	private static void goHome() {
		//the portal of a lair leads on to the first floor of the dungeon
		LevelTransition home = SanctuaryRules.portalLeadsToDungeon( Dungeon.depth, Dungeon.branch )
				? new LevelTransition( Dungeon.level, Dungeon.hero.pos,
						LevelTransition.Type.REGULAR_EXIT, 1, 0, LevelTransition.Type.REGULAR_ENTRANCE )
				: new LevelTransition( Dungeon.level, Dungeon.hero.pos,
						LevelTransition.Type.REGULAR_ENTRANCE, 0, 0, LevelTransition.Type.REGULAR_EXIT );
		Dungeon.level.activateTransition( Dungeon.hero, home );
	}
}
