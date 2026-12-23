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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.SewerLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Reflection;

import java.util.Arrays;

//The home level at depth 0. It extends Level directly, not DeadEndLevel,
//because Dungeon.newLevel only tracks and saves levels of other classes.
public class TownLevel extends Level {

	{
		color1 = 0x48763c;
		color2 = 0x59994a;
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_CITY;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_CITY;
	}

	@Override
	public void playLevelMusic() {
		Music.INSTANCE.playTracks( SewerLevel.SEWER_TRACK_LIST, SewerLevel.SEWER_TRACK_CHANCES, false );
	}


	//The town has no fog of war: the hero sees the whole map at all times.
	@Override
	public void updateFieldOfView( Char c, boolean[] fieldOfView ) {
		super.updateFieldOfView( c, fieldOfView );
		if (c instanceof Hero) {
			Arrays.fill( fieldOfView, true );
			for (Heap heap : heaps.valueList()) {
				heap.seen = true;
			}
		}
	}

	private void revealAll() {
		Arrays.fill( visited, true );
		Arrays.fill( mapped, true );
	}

	//A saved town may predate the well exit: the layout and exits always come from the current code.
	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		applyLayout();
		buildFlagMaps();
		cleanWalls();
		revealAll();
		addPictureLayers();
	}

	//The layers over the base picture, in drawing order: roof snow, then the barricade; the overhang goes above characters.
	//An old save is missing the newer ones; they are added without moving the rest.
	private void addPictureLayers() {
		boolean snow = false, over = false;
		int base = -1;
		for (int i = 0; i < customTiles.size(); i++) {
			com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap tile = customTiles.get( i );
			if (tile instanceof TownTilemap) base = i;
			if (tile instanceof RoofSnowTilemap) snow = true;
		}
		for (com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap tile : customWalls) {
			if (tile instanceof TownOverTilemap) over = true;
		}
		if (!snow) customTiles.add( base + 1, new RoofSnowTilemap() );
		if (!over) customWalls.add( new TownOverTilemap() );
		addGuildShut();
	}

	//Every town carries the barricade picture (it hides itself when the well is open); an old save gets it here.
	private void addGuildShut() {
		boolean found = false;
		for (com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap tile : customTiles) {
			if (tile instanceof GuildShutTilemap) {
				//an old save kept the picture at the cliff: move and resize it onto the well
				( (GuildShutTilemap) tile ).place();
				found = true;
			}
		}
		if (found) return;
		GuildShutTilemap shut = new GuildShutTilemap();
		shut.place();
		customTiles.add( shut );
	}

	@Override
	protected boolean build() {
		setSize( TownLayout.WIDTH, TownLayout.HEIGHT );
		applyLayout();
		customTiles.add( new TownTilemap() );
		addPictureLayers();
		revealAll();
		return true;
	}

	//The map and the two exits. The shrine gate comes first: it is the one the engine treats as the exit,
	//so coming back from the Sanctuary arrives there.
	private void applyLayout() {
		//a town saved at another size must not copy a mis-strided map or overrun (review, 2026-12-23)
		if (width() != TownLayout.WIDTH || height() != TownLayout.HEIGHT) {
			setSize( TownLayout.WIDTH, TownLayout.HEIGHT );
		}
		System.arraycopy( TownLayout.tiles(), 0, map, 0, length() );
		transitions.clear();
		transitions.add( new LevelTransition( this, TownLayout.gateCell(), LevelTransition.Type.REGULAR_EXIT ) );
		transitions.add( new LevelTransition( this, TownLayout.dungeonCell(), LevelTransition.Type.REGULAR_EXIT ) );
	}

	//The town's smoke, snowfall and shrine motes, rebuilt with the visuals every time the scene is made.
	@Override
	public Group addVisuals() {
		super.addVisuals();
		TownAir.addTo( visuals, TownLayout.gateCell(), width(), height() );
		return visuals;
	}

	//The group the game scene draws above the terrain and below the characters; null before the scene exists.
	public Group footprintLayer() {
		return visuals != null && visuals.parent != null ? visuals : null;
	}

	//The shrine gate leads to the Sanctuary while the hero has no core; the well leads to the dungeon
	//once they have one. With several regions open the well asks which one to dive into.
	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ) {
		if (transition.type == LevelTransition.Type.REGULAR_EXIT) {
			boolean core = Labyrinth.hasCore();
			boolean done = Labyrinth.start.sanctuaryDone;
			if (transition.cell() == TownLayout.dungeonCell()) {
				if (!TownGateRules.guildOpen( core, done )) {
					GLog.w( Messages.get( this, "guild_shut" ) );
					return false;
				}
			} else if (!TownGateRules.shrineOpen( core, done )) {
				GLog.w( Messages.get( this, "shrine_shut" ) );
				return false;
			} else {
				return super.activateTransition( hero, new LevelTransition( this, transition.cell(),
						LevelTransition.Type.REGULAR_EXIT, 0, SanctuaryRules.HUB_BRANCH, LevelTransition.Type.BRANCH_ENTRANCE ) );
			}
		}
		int[] open = Labyrinth.unlockedRegions();
		if (transition.type != LevelTransition.Type.REGULAR_EXIT || open.length <= 1) {
			return super.activateTransition( hero, transition );
		}
		Game.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				GameScene.show( new WndRegionChoice( open, Labyrinth.regions, Labyrinth.expedition, region -> {
					if (region == 0) {
						TownLevel.super.activateTransition( hero, transition );
					} else {
						TownLevel.super.activateTransition( hero, new LevelTransition( TownLevel.this, transition.cell(),
								LevelTransition.Type.REGULAR_EXIT, RegionRules.firstFloor( region ), 0,
								LevelTransition.Type.REGULAR_ENTRANCE ) );
					}
				} ) );
			}
		} );
		return false;
	}

	@Override
	public Mob createMob() {
		return null;
	}

	@Override
	protected void createMobs() {
		place( new TownTrader(), TownLayout.traderCell() );
		place( new TownSmith(), TownLayout.smithCell() );
		place( new GuildClerk(), TownLayout.clerkCell() );
		place( new Mentor(), TownLayout.mentorCell() );
	}

	private void place( TownNpc npc, int cell ) {
		npc.pos = cell;
		mobs.add( npc );
	}

	//Backstop: puts back any townsperson who is missing from the level.
	void restoreMissingNpcs() {
		restoreIfMissing( TownTrader.class, TownLayout.traderCell() );
		restoreIfMissing( TownSmith.class, TownLayout.smithCell() );
		restoreIfMissing( GuildClerk.class, TownLayout.clerkCell() );
		restoreIfMissing( Mentor.class, TownLayout.mentorCell() );
	}

	private void restoreIfMissing( Class<? extends TownNpc> type, int cell ) {
		for (Mob mob : mobs) {
			if (type.isInstance( mob )) return;
		}
		place( Reflection.newInstance( type ), cell );
	}

	@Override
	public Actor addRespawner() {
		return null;
	}

	@Override
	protected void createItems() {
		//nothing lies on the ground: the stalls sell through WndShop
	}

	//Backstop on every arrival: an old save may still hold for-sale heaps from when goods lay on the ground.
	void removeOldShopHeaps() {
		for (Heap heap : new java.util.ArrayList<>( heaps.valueList() )) {
			if (heap.type == Heap.Type.FOR_SALE) heap.destroy();
		}
	}

	@Override
	public int randomRespawnCell( Char ch ) {
		return TownLayout.spawnCell();
	}
}
