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

import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.watabou.noosa.Tilemap;

//A barricade (planks, chain, padlock) drawn over the well while it refuses entry. It sits in the
//level's customTiles after the town picture, so it draws above it. Whether it shows is decided each time the
//picture is created (every time the scene is built), from the same rule that refuses entry.
public class GuildShutTilemap extends CustomTilemap {

	static final String TEXTURE = "environment/custom_tiles/labyrinth_guild_shut.png";

	{
		texture = TEXTURE;
		tileW = TownGateRules.SHUT_WIDTH;
		tileH = TownGateRules.SHUT_HEIGHT;
	}

	//Puts the picture over the well; used when the level is built and to fix an old save, whose picture sat in the cliff.
	void place() {
		setRect( TownLayout.wellLeft(), TownLayout.wellTop(), TownGateRules.SHUT_WIDTH, TownGateRules.SHUT_HEIGHT );
	}

	@Override
	public Tilemap create() {
		Tilemap v = super.create();
		v.map( mapSimpleImage( 0, 0, tileW * SIZE ), tileW );
		v.visible = TownGateRules.guildShut( Labyrinth.hasCore(), Labyrinth.start.sanctuaryDone );
		return v;
	}
}
