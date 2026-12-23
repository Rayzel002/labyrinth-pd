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

import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SnowParticle;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Group;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.Random;

//The town's moving air: chimney smoke, light snowfall and warm motes in the shrine gate.
//Built into the level's visuals group, so it is drawn with the map and never over the windows.
public class TownAir {

	private static final float SMOKE_INTERVAL = 0.8f;
	private static final float SNOW_INTERVAL = 0.15f;
	private static final float MOTE_INTERVAL = 0.6f;

	//Called from TownLevel.addVisuals; the group has just been cleared.
	public static void addTo( Group visuals, int gateCell, int mapWidth, int mapHeight ) {
		float size = DungeonTilemap.SIZE;
		for (int[] cell : TownAirRules.smoking()) {
			float[] a = TownAirRules.smokeArea( cell[0], cell[1], size );
			Emitter smoke = new Emitter();
			smoke.pos( a[0], a[1], a[2], a[3] );
			smoke.pour( SMOKE, SMOKE_INTERVAL );
			visuals.add( smoke );
		}
		float[] m = TownAirRules.moteArea( gateCell % mapWidth, gateCell / mapWidth, size );
		Emitter motes = new Emitter();
		motes.pos( m[0], m[1], m[2], m[3] );
		motes.pour( MOTE, MOTE_INTERVAL );
		visuals.add( motes );

		visuals.add( new Snowfall( mapWidth * size, mapHeight * size ) );
	}

	//Snow over the part of the map the camera sees, so a few flakes are enough.
	private static class Snowfall extends Emitter {

		private final float mapW;
		private final float mapH;

		Snowfall( float mapW, float mapH ) {
			this.mapW = mapW;
			this.mapH = mapH;
			pour( Flake.FACTORY, SNOW_INTERVAL );
		}

		@Override
		public void update() {
			Camera cam = Camera.main;
			if (cam != null) {
				float[] a = TownAirRules.snowArea( cam.scroll.x, cam.scroll.y,
						cam.width / cam.zoom, cam.height / cam.zoom, mapW, mapH );
				pos( a[0], a[1], a[2], a[3] );
			}
			super.update();
		}

		@Override
		protected void emit( int index ) {
			//nothing to fall on when the camera sees none of the map
			if (width > 0f && height > 0f) super.emit( index );
		}
	}

	//Shattered's snow flake, a little bluer so it shows on the white ground.
	public static class Flake extends SnowParticle {

		public static final Emitter.Factory FACTORY = new Emitter.Factory() {
			@Override
			public void emit( Emitter emitter, int index, float x, float y ) {
				( (Flake) emitter.recycle( Flake.class ) ).reset( x, y );
			}
		};

		public Flake() {
			super();
			color( 0xF2F6FF );
			size( 2f );
		}
	}

	private static final Emitter.Factory SMOKE = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			( (Wisp) emitter.recycle( Wisp.class ) ).reset( x, y );
		}
	};

	private static final Emitter.Factory MOTE = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			( (Mote) emitter.recycle( Mote.class ) ).reset( x, y );
		}

		@Override
		public boolean lightMode() {
			return true;
		}
	};

	//Thin grey smoke: slower and smaller than Shattered's SmokeParticle, which is a fire's black plume.
	public static class Wisp extends PixelParticle {

		public Wisp() {
			super();
			color( 0x626873 );
		}

		public void reset( float x, float y ) {
			revive();
			this.x = x;
			this.y = y;
			left = lifespan = Random.Float( 3f, 4f );
			speed.set( Random.Float( 1f, 3f ), Random.Float( -9f, -6f ) );
		}

		@Override
		public void update() {
			super.update();
			float p = left / lifespan;
			am = p > 0.8f ? ( 1 - p ) * 4f : p * 0.9f;
			size( 2f + ( 1 - p ) * 3f );
		}
	}

	//A faint warm mote that drifts up and fades in and out.
	public static class Mote extends PixelParticle {

		public Mote() {
			super();
			color( 0xFFC878 );
			size( 2f );
		}

		public void reset( float x, float y ) {
			revive();
			this.x = x;
			this.y = y;
			left = lifespan = Random.Float( 2.5f, 3.5f );
			speed.set( Random.Float( -1.5f, 1.5f ), Random.Float( -6f, -3f ) );
		}

		@Override
		public void update() {
			super.update();
			float p = left / lifespan;
			am = ( p < 0.5f ? p : 1 - p ) * 1.8f;
		}
	}
}
