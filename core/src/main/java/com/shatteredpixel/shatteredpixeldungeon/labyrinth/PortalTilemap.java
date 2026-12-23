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

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Tilemap;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.Random;

//The way-home portal: a 2x1 picture drawn over a wall face, plus a slow swirl of blue
//specks. The wall cells under it stay solid. It is bundled with the level (customWalls),
//so it comes back after a save; the swirl is rebuilt whenever the picture is created.
public class PortalTilemap extends CustomTilemap {

	static final String TEXTURE = "environment/custom_tiles/labyrinth_portal.png";

	//Centre of the opening inside the 32x16 picture, from art/dungeon/_gen_portal2.py.
	private static final float CENTRE_X = 16f;
	private static final float CENTRE_Y = 11f;

	private Emitter swirl;

	{
		texture = TEXTURE;
		tileW = 2;
		tileH = 1;
	}

	@Override
	public Tilemap create() {
		Tilemap v = super.create();
		v.map( mapSimpleImage( 0, 0, tileW * SIZE ), tileW );
		startSwirl();
		return v;
	}

	private void startSwirl() {
		if (swirl != null) {
			swirl.kill();
		}
		swirl = GameScene.emitter();
		if (swirl != null) {
			swirl.pos( tileX * SIZE + CENTRE_X, tileY * SIZE + CENTRE_Y );
			swirl.pour( PortalParticle.FACTORY, 0.3f );
		}
	}

	//True when the cell is one of the two wall cells under the picture.
	boolean covers( int cell, int levelWidth ) {
		int x = cell % levelWidth;
		return cell / levelWidth == tileY && x >= tileX && x < tileX + tileW;
	}

	@Override
	public String name( int tileX, int tileY ) {
		return Messages.get( this, "name" );
	}

	@Override
	public String desc( int tileX, int tileY ) {
		return Messages.get( this, "desc" );
	}

	//A blue speck that circles the opening and fades in and out. Public with a public no-arg
	//constructor: Emitter.recycle creates particles by reflection.
	public static class PortalParticle extends PixelParticle {

		public PortalParticle() {
			super();
		}

		static final Emitter.Factory FACTORY = new Emitter.Factory() {
			@Override
			public void emit( Emitter emitter, int index, float x, float y ) {
				( (PortalParticle) emitter.recycle( PortalParticle.class ) ).reset( x, y );
			}

			@Override
			public boolean lightMode() {
				return true;
			}
		};

		private static final int[] COLOURS = { 0x4983bc, 0x82b2bc };
		private static final float TURN_SPEED = 1.6f;
		private static final float RADIUS_X = 7f;
		private static final float RADIUS_Y = 4.5f;

		private float centreX;
		private float centreY;
		private float angle;

		public void reset( float x, float y ) {
			super.reset( x, y, COLOURS[Random.Int( COLOURS.length )], 1, 2.4f );
			centreX = x;
			centreY = y;
			angle = Random.Float( (float) ( Math.PI * 2 ) );
		}

		@Override
		public void update() {
			super.update();
			float p = left / lifespan;
			angle += Game.elapsed * TURN_SPEED;
			//spirals inward as it ages
			this.x = centreX + (float) Math.cos( angle ) * RADIUS_X * p;
			this.y = centreY + (float) Math.sin( angle ) * RADIUS_Y * p;
			am = p < 0.5f ? p : 1 - p;
		}
	}
}
