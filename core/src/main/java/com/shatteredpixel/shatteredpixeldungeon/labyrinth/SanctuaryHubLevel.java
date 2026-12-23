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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.SewerLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.Arrays;

//The Sanctuary hub: a tall fixed nave with the way back to the town and the gates of the six
//lairs. It is depth 0 on branch 2 (see SanctuaryRules) and has no fog of war.
public class SanctuaryHubLevel extends Level {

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

	//The hall has no fog of war: the hero sees the whole map at all times.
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

	//Set when a hub saved before the nave was rebuilt on load: the hero's saved cell means nothing now.
	private boolean rebuiltOnLoad = false;

	//A saved hub keeps its old layout: the map and gates always come from the current code, and a hub
	//saved at another size is rebuilt in place (its stale actors and cells dropped, its items kept).
	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		boolean old = !SanctuaryLayout.hasCurrentSize( width(), height() );
		ArrayList<Heap> keptHeaps = new ArrayList<>( heaps.valueList() );
		if (old) {
			setSize( SanctuaryLayout.WIDTH, SanctuaryLayout.HEIGHT );
			mobs.clear();
			heaps.clear();
			plants.clear();
			traps.clear();
			blobs.clear();
			customTiles.clear();
			customTerrain.clear();
			customWalls.clear();
			rebuiltOnLoad = true;
		}
		applyLayout();
		if (old) {
			placeClerk();
			moveHeapsIntoTheNave( keptHeaps );
		}
		buildFlagMaps();
		cleanWalls();
		revealAll();
	}

	//True once, right after an old hub was rebuilt: the hero must be put on the arrival cell.
	boolean takeRebuiltOnLoad() {
		boolean result = rebuiltOnLoad;
		rebuiltOnLoad = false;
		return result;
	}

	//Items left in an old hub lie on the nearest free cells around the arrival cell.
	private void moveHeapsIntoTheNave( ArrayList<Heap> kept ) {
		if (kept.isEmpty()) return;
		boolean[] free = new boolean[length()];
		for (int i = 0; i < free.length; i++) {
			free[i] = map[i] == Terrain.EMPTY && i != SanctuaryLayout.clerkCell();
		}
		int[] cells = SanctuaryRules.dropCells( SanctuaryLayout.arrivalCell(), width(), free, kept.size() );
		for (int i = 0; i < cells.length; i++) {
			Heap heap = kept.get( i );
			heap.pos = cells[i];
			heaps.put( cells[i], heap );
		}
	}

	private void revealAll() {
		Arrays.fill( visited, true );
		Arrays.fill( mapped, true );
	}

	@Override
	protected boolean build() {
		setSize( SanctuaryLayout.WIDTH, SanctuaryLayout.HEIGHT );
		applyLayout();
		revealAll();
		return true;
	}

	//The map, the way back to the town and the six lair gates.
	private void applyLayout() {
		System.arraycopy( SanctuaryLayout.tiles(), 0, map, 0, length() );
		transitions.clear();
		transitions.add( new LevelTransition( this, SanctuaryLayout.entranceCell(), LevelTransition.Type.BRANCH_ENTRANCE,
				0, 0, LevelTransition.Type.REGULAR_EXIT ) );
		for (int lair = 0; lair < SanctuaryRules.LAIRS; lair++) {
			transitions.add( new LevelTransition( this, SanctuaryLayout.gateCell( lair ), LevelTransition.Type.BRANCH_EXIT,
					0, SanctuaryRules.branchOf( lair ), LevelTransition.Type.BRANCH_ENTRANCE ) );
		}
	}

	//A gate whose lair is closed (or not built yet) refuses with a message; the way back always works.
	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ) {
		if (transition.type == LevelTransition.Type.BRANCH_EXIT) {
			int lair = SanctuaryRules.lairOf( transition.destDepth, transition.destBranch );
			if (!SanctuaryRules.lairOpen( lair, Labyrinth.start.killedBeast )) {
				//the other beasts withdraw once one has fallen
				GLog.w( Messages.get( this, Labyrinth.start.killedBeast >= 0 ? "closed" : "sealed" ) );
				return false;
			}
			Labyrinth.start.lastLair = lair;
		}
		return super.activateTransition( hero, transition );
	}

	@Override
	public Mob createMob() {
		return null;
	}

	@Override
	protected void createMobs() {
		placeClerk();
	}

	private void placeClerk() {
		SanctuaryClerk clerk = new SanctuaryClerk();
		clerk.pos = SanctuaryLayout.clerkCell();
		mobs.add( clerk );
	}

	//Backstop: a hub built before the clerk existed gets one.
	void restoreMissingClerk() {
		for (Mob mob : mobs) {
			if (mob instanceof SanctuaryClerk) return;
		}
		placeClerk();
	}

	@Override
	public Actor addRespawner() {
		return null;
	}

	@Override
	protected void createItems() {
	}

	@Override
	public int randomRespawnCell( Char ch ) {
		return SanctuaryLayout.arrivalCell();
	}
}
