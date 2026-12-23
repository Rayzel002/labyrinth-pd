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
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.watabou.noosa.Tilemap;

//Random snow drifts and bare spots on the roofs, over the town picture. The shapes come from Dungeon.seed through
//RoofSnowRules, so they are the same on every load of one game and differ between games.
public class RoofSnowTilemap extends CustomTilemap {

	static final String TEXTURE = "environment/custom_tiles/labyrinth_roof_snow.png";

	{
		texture = TEXTURE;
		setRect( 0, 0, TownLayout.WIDTH, TownLayout.HEIGHT );
	}

	@Override
	public Tilemap create() {
		Tilemap v = super.create();
		//the sheet is 4 tiles wide; a negative entry draws nothing
		v.map( RoofSnowRules.pick( Dungeon.seed ), RoofSnowRules.VARIANTS );
		return v;
	}
}
