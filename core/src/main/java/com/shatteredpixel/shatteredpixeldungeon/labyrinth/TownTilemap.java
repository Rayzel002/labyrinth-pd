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
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.watabou.noosa.Tilemap;

//Draws the whole town as one picture over the level. The picture is built by
//art/town/make_town1.py from the same layout as TownLayout's collision map,
//so what you see and where you can walk always match.
public class TownTilemap extends CustomTilemap {

	static final String TEXTURE = "environment/custom_tiles/labyrinth_town.png";

	{
		texture = TEXTURE;
		setRect( 0, 0, TownLayout.WIDTH, TownLayout.HEIGHT );
	}

	@Override
	public Tilemap create() {
		Tilemap v = super.create();
		v.map( mapSimpleImage( 0, 0, TownLayout.WIDTH * SIZE ), tileW );
		return v;
	}

	//Solid cells of the picture (houses, rock, palisade, trees) share one name, instead of
	//Shattered's "???". Open ground returns null, so it keeps the level's own floor name.
	@Override
	public String name( int tileX, int tileY ) {
		return solid( tileX, tileY ) ? Messages.get( this, "name" ) : null;
	}

	@Override
	public String desc( int tileX, int tileY ) {
		return solid( tileX, tileY ) ? Messages.get( this, "desc" ) : null;
	}

	private static boolean solid( int x, int y ) {
		return TownLayout.tiles()[y * TownLayout.WIDTH + x] == Terrain.CUSTOM_DECO;
	}
}
