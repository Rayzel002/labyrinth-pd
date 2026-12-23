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

import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

//Pure rules for reshuffled layouts: no loot rooms, no secret rooms. The first layout of a region is
//untouched; later ones keep only rooms whose prize is earned or whose key the room itself spawns.
class LoadoutRules {

	//A layout after the first one (the same test that drops floor gold piles).
	static boolean reshuffled( int cycle ) {
		return !RegionRules.goldPilesAllowed( cycle );
	}

	//Rooms that give a free chest or lock loot behind a key. Laboratory, Garden, Storage, Magical fire
	//and Sacrifice stay: they ask for a fire, a frost, kills or their own key.
	private static final List<Class<?>> BANNED = Arrays.<Class<?>>asList(
			PitRoom.class, WeakFloorRoom.class, CrystalVaultRoom.class, CrystalChoiceRoom.class, CrystalPathRoom.class,
			ArmoryRoom.class, CryptRoom.class, LibraryRoom.class, MagicWellRoom.class, RunestoneRoom.class,
			StatueRoom.class, TreasuryRoom.class, PoolRoom.class, SentryRoom.class, TrapsRoom.class, ToxicGasRoom.class );

	//A copy of SpecialRoom's POTION_SPAWN_ROOMS (private there): once one is built the rest are dropped.
	//A test pins it so upstream drift is caught.
	private static final List<Class<?>> POTION_GROUP = Arrays.<Class<?>>asList(
			PoolRoom.class, SentryRoom.class, StorageRoom.class, ToxicGasRoom.class, MagicalFireRoom.class, TrapsRoom.class );

	static boolean bannedSpecial( Class<?> room ) {
		return BANNED.contains( room );
	}

	static List<Class<?>> potionGroup() {
		return new ArrayList<>( POTION_GROUP );
	}

	//How many special rooms can really be built from the kept classes: the potion group counts once.
	static int cappedSpecials( int requested, List<Class<?>> kept ) {
		int distinct = 0;
		boolean groupSeen = false;
		for (Class<?> room : kept) {
			if (POTION_GROUP.contains( room )) {
				if (groupSeen) continue;
				groupSeen = true;
			}
			distinct++;
		}
		return Math.max( 0, Math.min( requested, distinct ) );
	}

	static int secretCount( int secrets, boolean reshuffled ) {
		return reshuffled ? 0 : secrets;
	}
}
