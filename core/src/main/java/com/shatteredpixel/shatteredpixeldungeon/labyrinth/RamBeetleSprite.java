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

import com.shatteredpixel.shatteredpixeldungeon.sprites.CrabSprite;

//The Ram Beetle: the crab's frames on their own texture, so a re-cut can replace it later.
public class RamBeetleSprite extends CrabSprite {

	//until the beetle has its own sheet, it borrows the crab's
	static final String TEXTURE = "sprites/ram_beetle.png";

	public RamBeetleSprite() {
		super();
		texture( TEXTURE );
		//texture() resets the frame to the whole sheet; force idle so the sprite is one cell wide before it is placed
		play( idle, true );
	}
}
