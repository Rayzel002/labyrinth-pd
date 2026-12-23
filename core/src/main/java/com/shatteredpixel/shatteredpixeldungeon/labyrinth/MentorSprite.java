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

import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;

//The town mentor, an old veteran: a breath, then his fist pressing down on the sword hilt.
//The texture path lives here, not in Assets, so no upstream file changes.
public class MentorSprite extends MobSprite {

	static final String TEXTURE = "sprites/mentor.png";

	public MentorSprite() {
		super();

		texture( TEXTURE );
		TextureFilm film = new TextureFilm( texture, 16, 16 );

		//frames: 0 standing, 1 breath in, 2 fist presses the hilt; played 0,1,2,1 with long rests on 0
		idle = new Animation( 3, true );
		idle.frames( film, 0, 0, 0, 1, 2, 1, 0, 0 );

		die = new Animation( 20, false );
		die.frames( film, 0 );

		run = idle.clone();

		attack = idle.clone();

		idle();
	}
}
