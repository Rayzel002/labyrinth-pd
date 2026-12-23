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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.utils.Callback;

//Leaves footprints behind the hero in the town. Called from the hero's move hook on the game
//thread; the marks are added on the render thread, into the level's visuals group, which the
//game scene draws above the terrain and below the characters.
public class Footprints {

	//Hero.move, through EssenceHooks: the hero stepped from a cell (-1 when it was not a walk).
	public static void onHeroMoved( Hero hero, int from ) {
		if (!(Dungeon.level instanceof TownLevel) || from < 0) return;
		final TownLevel town = (TownLevel) Dungeon.level;
		final int width = town.width();
		boolean onRoad = TownLayout.isRoad( from % width, from / width );
		if (!FootprintRules.leavesPrint( from, hero.pos, onRoad )) return;
		final int dx = hero.pos % width - from % width;
		final int dy = hero.pos / width - from / width;
		final float[][] feet = FootprintRules.pair( dx, dy, DungeonTilemap.SIZE );
		Game.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				//the level may have changed since the step
				if (Dungeon.level != town) return;
				Group layer = town.footprintLayer();
				if (layer == null) return;
				for (float[] foot : feet) {
					Footprint print = (Footprint) layer.recycle( Footprint.class );
					if (print != null) print.reset( from, dx, dy, foot );
				}
			}
		} );
	}
}
