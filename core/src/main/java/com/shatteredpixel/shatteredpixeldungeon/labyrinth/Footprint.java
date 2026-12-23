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
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;

//One footprint in the town snow: a small code-drawn shadow that fades out and is then reused.
public class Footprint extends Image {

	private float remaining;

	public Footprint() {
		super( TextureCache.createSolid( 0xFFFFFFFF ) );
		hardlight( FootprintRules.COLOR );
		origin.set( 0.5f, 0.5f );
		scale.set( FootprintRules.LENGTH, FootprintRules.WIDTH );
	}

	//cell is the cell the hero left; (dx, dy) is the step just taken; side is this foot's
	//centre from the cell centre, from FootprintRules.pair.
	public void reset( int cell, int dx, int dy, float[] side ) {
		revive();
		float size = DungeonTilemap.SIZE;
		float cx = (cell % Dungeon.level.width() + 0.5f) * size + side[0];
		float cy = (cell / Dungeon.level.width() + 0.5f) * size + side[1];
		//the image is 1x1 pixel scaled up, so its centre is half a pixel from x, y
		x = cx - 0.5f;
		y = cy - 0.5f;
		angle = FootprintRules.angle( dx, dy );
		remaining = FootprintRules.LIFETIME;
		alpha( FootprintRules.alpha( remaining ) );
	}

	@Override
	public void update() {
		super.update();
		remaining -= Game.elapsed;
		if (remaining <= 0f) {
			kill();
		} else {
			alpha( FootprintRules.alpha( remaining ) );
		}
	}
}
