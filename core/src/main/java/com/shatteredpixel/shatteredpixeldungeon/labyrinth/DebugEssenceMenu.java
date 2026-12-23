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
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

//The essence tools of the debug menu (debug builds only; DebugMenu checks that before opening anything).
final class DebugEssenceMenu {

	private DebugEssenceMenu() {
	}

	private static void picker( String titleKey, String[] labels, Runnable[] actions ) {
		DebugPager.show( msg( titleKey ), msg( "body" ), labels, actions );
	}

	private static String msg( String key, Object... args ) {
		return Messages.get( DebugEssenceMenu.class, key, args );
	}

	//Every essence type; one whose actives are not all built yet is marked.
	static void give() {
		final EssenceType[] types = EssenceType.values();
		String[] labels = new String[types.length];
		Runnable[] actions = new Runnable[types.length];
		for (int i = 0; i < types.length; i++) {
			final EssenceType type = types[i];
			String name = EssenceHooks.typeName( type );
			labels[i] = allActivesBuilt( type ) ? name : msg( "not_yet", name );
			actions[i] = () -> drop( type );
		}
		picker( "give_title", labels, actions );
	}

	private static boolean allActivesBuilt( EssenceType type ) {
		for (EssenceActive active : type.actives()) {
			if (!EssenceActives.implemented( active )) return false;
		}
		return true;
	}

	//A random source, then one of its variants, as a fresh roll.
	static void random() {
		EssenceSource[] sources = EssenceSource.values();
		drop( EssenceRoller.pickVariant( sources[Random.Int( sources.length )] ) );
	}

	private static void drop( EssenceType type ) {
		EssenceDrops.dropAt( type, freeCellBesideHero() );
		GLog.p( Messages.get( DebugMenu.class, "given", EssenceHooks.typeName( type ) ) );
	}

	//A free cell next to the hero with no heap, so the pickup can be tried; the hero's own cell as a last resort.
	private static int freeCellBesideHero() {
		for (int offset : PathFinder.NEIGHBOURS8) {
			int near = Dungeon.hero.pos + offset;
			if (near >= 0 && near < Dungeon.level.length() && DebugMenu.isFree( near )
					&& Dungeon.level.heaps.get( near ) == null) {
				return near;
			}
		}
		return Dungeon.hero.pos;
	}

	//Pick a held essence to remove, the core included (a debug bypass of the core lock).
	static void remove() {
		int held = Labyrinth.essences.count();
		if (held == 0) {
			GLog.w( msg( "none_held" ) );
			return;
		}
		String[] labels = new String[held];
		Runnable[] actions = new Runnable[held];
		int n = 0;
		for (int slot = 0; slot < EssenceRules.MAX_SLOTS; slot++) {
			EssenceSlot slotHeld = Labyrinth.essences.slot( slot );
			if (slotHeld == null) continue;
			final int index = slot;
			String name = EssenceHooks.typeName( slotHeld.type() );
			labels[n] = msg( slot == 0 ? "slot_core" : "slot", slot + 1, name );
			actions[n++] = () -> removeSlot( index );
		}
		picker( "remove_title", labels, actions );
	}

	private static void removeSlot( int slot ) {
		Labyrinth.essences.remove( slot );
		Dungeon.hero.updateHT( false );
		GLog.p( msg( "removed" ) );
	}

	static void clearAll() {
		for (int slot = 0; slot < EssenceRules.MAX_SLOTS; slot++) {
			Labyrinth.essences.remove( slot );
		}
		Dungeon.hero.updateHT( false );
		GLog.p( Messages.get( DebugMenu.class, "cleared" ) );
	}

	static void fillPool() {
		Labyrinth.essences.pool().fill( EssenceHooks.poolMax() );
	}

	static void emptyPool() {
		Labyrinth.essences.pool().drain();
	}
}
