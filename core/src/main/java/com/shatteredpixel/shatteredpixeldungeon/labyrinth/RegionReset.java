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
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LostInventory;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.Key;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Ghost;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Wandmaker;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.CeremonialCandle;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.CorpseDust;
import com.shatteredpixel.shatteredpixeldungeon.plants.Rotberry;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;

//Engine glue for regions: tops a floor's monsters back up on the first arrival of a new dive.
public class RegionReset {

	static final int MAX_TRIES = 30;
	static final int MIN_HERO_DISTANCE = 8;

	//Adds monsters until the floor holds as many as a fresh one. Actor.init registers them later.
	static void refillMobs( Level level ) {
		int target = RegionRules.refillTarget( Dungeon.depth, level.mobLimit() );
		for (int tries = 0; tries < MAX_TRIES && level.mobCount() < target; tries++) {
			Mob mob = level.createMob();
			if (mob == null) {
				continue;
			}
			int cell = level.randomRespawnCell( mob );
			if (cell == -1 || level.findMob( cell ) != null || level.distance( cell, Dungeon.hero.pos ) < MIN_HERO_DISTANCE) {
				continue;
			}
			mob.pos = cell;
			level.mobs.add( mob );
		}
	}

	//Called on every arrival: stamps a fresh floor, refills a stale one.
	static void onArrive( RegionState state, Level level, int depth, int branch, int dive ) {
		if (depth <= 0 || branch != 0) {
			return;
		}
		rewireExit( level, depth, branch );
		int stamp = state.stampOf( depth );
		if (stamp == 0) {
			state.stamp( depth, dive );
		} else if (RegionRules.needsRefill( stamp, dive, RegionRules.isBossDepth( depth ) )) {
			refillMobs( level );
			VerbSpawns.topUp( level, Dungeon.hero.pos );
			state.stamp( depth, dive );
		}
	}

	//The boss is dead: open a portal home in a nearby wall and let the exit lead home too.
	static void onBossSlain( RegionState state, Level level, int depth, int branch, int pos ) {
		if (branch != 0 || !RegionRules.isBossDepth( depth )) {
			return;
		}
		int region = RegionRules.regionOf( depth );
		Portal.open( level, pos );
		rewireExit( level, depth, branch );
		state.markCleared( region );
		GLog.p( Messages.get( RegionReset.class, "way_home" ) );
	}

	//Removes a floor's journal records. Keys go through Notes.remove(Key), the same call the game
	//makes when a key is used; its only side effect is counting a key use in the catalog.
	private static void forgetJournal( int depth ) {
		for (Notes.Landmark landmark : Notes.Landmark.values()) {
			Notes.remove( landmark, depth );
		}
		for (Notes.Record record : Notes.getRecords( depth )) {
			if (record instanceof Notes.KeyRecord) {
				try {
					Key key = ( (Notes.KeyRecord) record ).type().getDeclaredConstructor().newInstance();
					key.depth = depth;
					key.quantity( record.quantity() );
					Notes.remove( key );
				} catch (ReflectiveOperationException e) {
					ShatteredPixelDungeon.reportException( e );
				}
			}
		}
	}

	//Makes the region's exit lead home; safe to run on every arrival.
	static void rewireExit( Level level, int depth, int branch ) {
		if (branch != 0 || !RegionRules.isBossDepth( depth ) || !RegionRules.exitLeadsHome( RegionRules.regionOf( depth ), Labyrinth.lastOpenRegion() )) {
			return;
		}
		LevelTransition exit = level.getTransition( LevelTransition.Type.REGULAR_EXIT );
		if (exit != null && exit.type == LevelTransition.Type.REGULAR_EXIT) {
			exit.destDepth = 0;
			exit.destBranch = 0;
			exit.destType = LevelTransition.Type.REGULAR_EXIT;
		}
	}

	//The region's NPC quest comes back with the region: the Ghost in region 0, the Wandmaker in region 1.
	static void resetQuest( int region, PowerLedger power ) {
		if (region == 0) {
			if (QuestRules.reset( 0, Ghost.Quest.completed() )) Ghost.Quest.reset();
		} else if (region == 1) {
			resetWandmaker( power.isCapped( 1 ) );
		}
	}

	private static void resetWandmaker( boolean capped ) {
		Bundle saved = new Bundle();
		Wandmaker.Quest.storeInBundle( saved );
		Bundle node = saved.getBundle( "wandmaker" );
		boolean completed = node.getBoolean( "spawned" ) && !node.contains( "wand1" );
		if (QuestRules.retire( 1, completed, capped )) {
			//Wands are gear, which exists only in a region's first layout: close the quest for good
			//(spawned stays true, so no room offers new wands) and take its quest items away.
			node.put( "spawned", true );
			node.remove( "wand1" );
			node.remove( "wand2" );
			Wandmaker.Quest.restoreFromBundle( saved );
			dropQuestItems();
		} else if (QuestRules.reset( 1, completed )) {
			Wandmaker.Quest.reset();
			dropQuestItems();
		}
	}

	//No wraiths or quest plants in town: the Wandmaker's quest items go with the quest.
	private static void dropQuestItems() {
		Hero hero = Dungeon.hero;
		if (hero == null) return;
		CorpseDust dust = hero.belongings.getItem( CorpseDust.class );
		if (dust != null) dust.detachAll( hero.belongings.backpack );
		CeremonialCandle candle = hero.belongings.getItem( CeremonialCandle.class );
		if (candle != null) candle.detachAll( hero.belongings.backpack );
		Rotberry.Seed seed = hero.belongings.getItem( Rotberry.Seed.class );
		if (seed != null) seed.detachAll( hero.belongings.backpack );
		CorpseDust.DustGhostSpawner spawner = hero.buff( CorpseDust.DustGhostSpawner.class );
		if (spawner != null) spawner.detach();
	}

	//In town: every cleared region forgets its floors and starts a new seed cycle. Power items
	//still unclaimed in it (floors, pending remains, items falling down a chasm) go back to the
	//ledger; falling items are dropped, as the floor they were falling to no longer exists.
	static void reshufflePending( RegionState state, Expedition expedition, PowerLedger power ) {
		int[] regions = state.takePending();
		for (int region : regions) {
			int[] extraLying = new int[PowerLedger.Kind.values().length];
			for (int depth : RegionRules.floorsOf( region )) {
				Dungeon.generatedLevels.remove( Integer.valueOf( depth ) );
				PowerScan.addInto( extraLying, PowerScan.countFalling( Dungeon.droppedItems.get( depth ) ) );
				Dungeon.droppedItems.remove( depth );
				if (Dungeon.hero.buff( LostInventory.class ) != null && Notes.contains( Notes.Landmark.LOST_PACK, depth )) {
					DiveDeath.reactivatePack( Dungeon.hero );
				}
				forgetJournal( depth );
			}
			if (expedition.hasBody() && expedition.bodyBranch() == 0
					&& RegionRules.regionOf( expedition.bodyDepth() ) == region) {
				expedition.recoverBody();
			}
			PendingRemains held = Labyrinth.pendingRemains;
			if (held != null && held.branch == 0 && RegionRules.regionOf( held.depth ) == region) {
				PowerScan.addInto( extraLying, PowerScan.countItems( held.items ) );
				Labyrinth.pendingRemains = null;
			}
			power.reshuffle( region, extraLying );
			resetQuest( region, power );
			state.completeReshuffle( region );
		}
		if (regions.length > 0) {
			GLog.i( Messages.get( RegionReset.class, "reshuffle" ) );
		}
	}
}
