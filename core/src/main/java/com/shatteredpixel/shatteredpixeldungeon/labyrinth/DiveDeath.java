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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LostInventory;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.LostBackpack;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CloakOfShadows;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HolyTome;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.MagicalHolster;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;

import java.util.ArrayList;
import java.util.Arrays;

//Death below the town: the hero is not killed. The scene switches to the
//town, the items found on this dive stay behind as a remains heap, and the
//hero wakes up healed. Never calls Hero.Doom.onDeath, which would submit a
//ranking and delete the save.
class DiveDeath {

	private static boolean pending = false;

	static void clear() {
		pending = false;
	}

	//Returns true when Hero.die must stop because the death was handled here.
	static boolean redirect( Hero hero ) {
		switch (DiveRules.planDeath( Dungeon.depth, pending )) {
			case NORMAL:
				return false;
			case IGNORE:
				return true;
			default:
				break;
		}
		pending = true;
		hero.interrupt();
		Level.beforeTransition();
		InterlevelScene.returnDepth = 0;
		InterlevelScene.returnBranch = 0;
		InterlevelScene.returnPos = TownLayout.spawnCell();
		InterlevelScene.mode = InterlevelScene.Mode.RETURN;
		Game.switchScene( InterlevelScene.class );
		return true;
	}

	//Must run before the game is saved, because saving skips a dead hero.
	//Does nothing unless a redirect is pending. A failure while moving items
	//is reported, and the hero still wakes up alive in town.
	static void settle() {
		if (!pending) return;

		try {
			Hero hero = Dungeon.hero;
			if (Dungeon.depth == 0) {
				clearHarmfulBuffs( hero, true );
				hero.HP = hero.HT;
				Sanctuary.settleDeath();
				GLog.n( Messages.get( DiveDeath.class, "town" ) );
				return;
			}

			Level level = Dungeon.level;
			boolean sealed = DiveRules.isSealedDeath( level.locked, Dungeon.depth );
			boolean restoreLost = DiveRules.shouldRestoreLostPack(
					hero.buff( LostInventory.class ) != null, hasLostPackHeap( level ) );
			int bodyCell = -1;

			try {
				if (restoreLost) {
					restoreLostPack( hero, level );
				}
				if (sealed) {
					ArrayList<Item> keep = new ArrayList<>( level.getItemsToPreserveFromSealedResurrect() );
					Labyrinth.pendingRemains = new PendingRemains( Dungeon.depth, Dungeon.branch, keep );
					Dungeon.generatedLevels.remove( Integer.valueOf( Dungeon.depth + 1000 * Dungeon.branch ) );
					moveFound( hero, keep::add );
				} else {
					final int cell = chooseCell( level, hero.pos );
					bodyCell = cell;
					boolean fresh = level.heaps.get( cell ) == null;
					try {
						moveFound( hero, piece -> level.drop( piece, cell ) );
					} finally {
						markRemains( level, cell, fresh );
					}
				}
			} catch (RuntimeException e) {
				ShatteredPixelDungeon.reportException( e );
			}

			if (bodyCell == -1 && !sealed) bodyCell = hero.pos;
			DiveRules.recordDeath( Labyrinth.expedition, Dungeon.depth, Dungeon.branch, bodyCell );

			clearHarmfulBuffs( hero, !restoreLost );
			Buff.affect( hero, Hunger.class ).satisfy( Hunger.STARVING );
			hero.HP = hero.HT;

			GLog.n( Messages.get( DiveDeath.class, "wake" ) );
		} finally {
			pending = false;
		}
	}

	//Removes every harmful buff. The lost-inventory state is kept when asked,
	//because it belongs to a backpack heap that may still be on another floor.
	static void clearHarmfulBuffs( Hero hero, boolean keepLostInventory ) {
		for (Buff buff : hero.buffs()) {
			boolean keep = keepLostInventory && buff instanceof LostInventory;
			if (buff.type == Buff.buffType.NEGATIVE && !keep) {
				buff.detach();
			}
		}
	}

	//Places remains saved from a sealed-floor death once that floor has been rebuilt and entered.
	static void placePending() {
		PendingRemains held = Labyrinth.pendingRemains;
		if (held == null || !DiveRules.isPendingFloor( true, held.depth, held.branch, Dungeon.depth, Dungeon.branch )) {
			return;
		}

		Level level = Dungeon.level;
		int cell = chooseCell( level, level.entrance() );
		boolean fresh = level.heaps.get( cell ) == null;
		try {
			for (Item item : held.items) {
				level.drop( item, cell );
			}
		} catch (RuntimeException e) {
			ShatteredPixelDungeon.reportException( e );
			return;
		} finally {
			markRemains( level, cell, fresh );
		}
		Labyrinth.pendingRemains = null;
		Labyrinth.expedition.placeBody( held.depth, held.branch, cell );
	}

	//Nearest cell to the origin that is walkable, is not a chasm or pit and holds no heap,
	//so no existing heap is ever merged into. Falls back to the origin itself.
	static int chooseCell( Level level, int origin ) {
		Integer[] order = new Integer[level.length()];
		for (int i = 0; i < order.length; i++) order[i] = i;
		Arrays.sort( order, ( a, b ) -> Integer.compare( level.distance( origin, a ), level.distance( origin, b ) ) );
		int[] candidates = new int[order.length];
		for (int i = 0; i < order.length; i++) candidates[i] = order[i];

		return DiveRules.firstFreeCellOr( candidates,
				c -> level.passable[c] && !level.avoid[c] && !level.pit[c] && level.map[c] != Terrain.CHASM
						&& level.getTransition( c ) == null,
				c -> level.heaps.get( c ) != null,
				origin );
	}

	private static void markRemains( Level level, int cell, boolean fresh ) {
		Heap heap = level.heaps.get( cell );
		if (fresh && heap != null) {
			heap.type = Heap.Type.REMAINS;
			heap.autoExplored = true;
		}
	}

	//Takes each found piece off the hero and hands it to the destination at once.
	//If the destination refuses a piece, the hero gets it back, so nothing is lost.
	private static void moveFound( Hero hero, Fn.ItemSink destination ) {
		ArrayList<Item> carried = new ArrayList<>();
		for (Item item : hero.belongings) {
			carried.add( item );
		}
		for (Item item : carried) {
			Item piece = detachFound( hero, item );
			if (piece == null) continue;
			try {
				destination.accept( piece );
			} catch (RuntimeException e) {
				piece.collect( hero.belongings.backpack );
				throw e;
			}
		}
	}

	private static Item detachFound( Hero hero, Item item ) {
		int units = DiveLoot.unitsToDrop( item.quantity(), item.foundQty );
		if (units == 0 || item instanceof Bag) return null;

		Item piece;
		if (units >= item.quantity()) {
			if (item.stackable) {
				Dungeon.quickslot.convertToPlaceholder( item );
			}
			if (item instanceof EquipableItem && item.isEquipped( hero )) {
				boolean wasCursed = item.cursed;
				item.cursed = false;
				((EquipableItem) item).doUnequip( hero, false, false );
				item.cursed = wasCursed;
			} else {
				item.detachAll( hero.belongings.backpack );
			}
			piece = item;
		} else {
			piece = item.split( units );
			if (piece == null) return null;
		}

		piece.foundQty = 0;
		return piece;
	}

	private static boolean hasLostPackHeap( Level level ) {
		for (Heap heap : level.heaps.valueList()) {
			if (heap.peek() instanceof LostBackpack) return true;
		}
		return false;
	}

	//The reactivation half of LostBackpack.doPickUp, without its sound and animation.
	private static void restoreLostPack( Hero hero, Level level ) {
		reactivatePack( hero );

		for (Heap heap : level.heaps.valueList()) {
			if (heap.peek() instanceof LostBackpack) {
				heap.destroy();
			}
		}
		Notes.remove( Notes.Landmark.LOST_PACK );
	}

	//Makes the hero's kept items usable again and ends the lost-inventory state. No level needed.
	static void reactivatePack( Hero hero ) {
		hero.buff( LostInventory.class ).detach();

		MagicalHolster holster = hero.belongings.getItem( MagicalHolster.class );
		for (Item i : hero.belongings) {
			if (i.keptThroughLostInventory()) {
				i.keptThoughLostInvent = false;
			} else if (i instanceof EquipableItem && i.isEquipped( hero )) {
				((EquipableItem) i).activate( hero );
			} else if (i instanceof CloakOfShadows && hero.hasTalent( Talent.LIGHT_CLOAK )) {
				((CloakOfShadows) i).activate( hero );
			} else if (i instanceof HolyTome && hero.hasTalent( Talent.LIGHT_READING )) {
				((HolyTome) i).activate( hero );
			} else if (i instanceof Wand) {
				if (holster != null && holster.contains( i )) {
					((Wand) i).charge( hero, MagicalHolster.HOLSTER_SCALE_FACTOR );
				} else {
					((Wand) i).charge( hero );
				}
			} else if (i instanceof MagesStaff) {
				((MagesStaff) i).applyWandChargeBuff( hero );
			}
		}

		hero.updateHT( false );
		Item.updateQuickslot();
	}
}
