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

//The Hornfather: a 32x20 ram on its own sheet (9 columns, 2 rows). Frames: 0 idle, 1 breath, 2 glare, 3-6 run,
//7 wind-up, 8 strike, 9 impact, 10-13 die. The art faces right.
public class HornfatherSprite extends MobSprite {

	static final String TEXTURE = "sprites/hornfather.png";
	static final int FRAME_WIDTH = 32;
	static final int FRAME_HEIGHT = 20;

	private final Animation windup;
	private final Animation stagger;

	public HornfatherSprite() {
		super();

		texture( TEXTURE );

		TextureFilm frames = new TextureFilm( texture, FRAME_WIDTH, FRAME_HEIGHT );

		idle = new Animation( 3, true );
		idle.frames( frames, 0, 1, 0, 2 );

		run = new Animation( 12, true );
		run.frames( frames, 3, 4, 5, 6 );

		attack = new Animation( 12, false );
		attack.frames( frames, 7, 8, 9, 9 );

		die = new Animation( 8, false );
		die.frames( frames, 10, 11, 12, 13 );

		windup = new Animation( 1, true );
		windup.frames( frames, 7 );

		stagger = new Animation( 1, true );
		stagger.frames( frames, 9 );

		play( idle );
	}

	//Holds the lowered-horns pose, turned toward the cell it will charge.
	public void windUp( int aim ) {
		if (ch != null) turnTo( ch.pos, aim );
		play( windup );
	}

	//The run animation, played while the charge jump carries it across the floor.
	public void charge() {
		play( run );
	}

	//Frozen on the impact frame; the Staggered buff then pauses the sprite.
	public void stagger() {
		play( stagger );
	}

	@Override
	public int blood() {
		return 0xFFB04030;
	}
}
