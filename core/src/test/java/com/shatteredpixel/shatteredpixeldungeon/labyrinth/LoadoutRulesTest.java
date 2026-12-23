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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.*;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

class LoadoutRulesTest {

	@Test
	void onlyReshuffledCyclesAreReshuffled() {
		assertFalse( LoadoutRules.reshuffled( 0 ) );
		assertTrue( LoadoutRules.reshuffled( 1 ) );
		assertTrue( LoadoutRules.reshuffled( 4 ) );
	}

	@Test
	void roomsWithKeysOrFreeChestsAreBanned() {
		Class<?>[] banned = { PitRoom.class, WeakFloorRoom.class, CrystalVaultRoom.class, CrystalChoiceRoom.class,
				CrystalPathRoom.class, ArmoryRoom.class, CryptRoom.class, LibraryRoom.class, MagicWellRoom.class,
				RunestoneRoom.class, StatueRoom.class, TreasuryRoom.class, PoolRoom.class, SentryRoom.class,
				TrapsRoom.class, ToxicGasRoom.class };
		for (Class<?> room : banned) {
			assertTrue( LoadoutRules.bannedSpecial( room ), room.getSimpleName() );
		}
	}

	@Test
	void earnedAndKeptRoomsStay() {
		Class<?>[] kept = { LaboratoryRoom.class, GardenRoom.class, StorageRoom.class, MagicalFireRoom.class,
				SacrificeRoom.class };
		for (Class<?> room : kept) {
			assertFalse( LoadoutRules.bannedSpecial( room ), room.getSimpleName() );
		}
	}

	@Test
	void potionGroupMatchesShatteredsList() {
		assertEquals( new ArrayList<Class<?>>( Arrays.asList( PoolRoom.class, SentryRoom.class, StorageRoom.class,
				ToxicGasRoom.class, MagicalFireRoom.class, TrapsRoom.class ) ), LoadoutRules.potionGroup() );
	}

	@Test
	void cappedSpecialsCountsThePotionGroupOnce() {
		List<Class<?>> kept = Arrays.asList( StorageRoom.class, MagicalFireRoom.class, SacrificeRoom.class );
		assertEquals( 2, LoadoutRules.cappedSpecials( 3, kept ) );
	}

	@Test
	void cappedSpecialsNeverExceedsTheRequest() {
		List<Class<?>> kept = Arrays.asList( GardenRoom.class, SacrificeRoom.class, StorageRoom.class );
		assertEquals( 1, LoadoutRules.cappedSpecials( 1, kept ) );
		assertEquals( 3, LoadoutRules.cappedSpecials( 5, kept ) );
	}

	@Test
	void cappedSpecialsIsZeroWhenNothingIsKept() {
		assertEquals( 0, LoadoutRules.cappedSpecials( 3, new ArrayList<Class<?>>() ) );
		assertEquals( 0, LoadoutRules.cappedSpecials( 0, Arrays.<Class<?>>asList( GardenRoom.class ) ) );
	}

	@Test
	void secretCountIsZeroOnlyWhenReshuffled() {
		assertEquals( 3, LoadoutRules.secretCount( 3, false ) );
		assertEquals( 0, LoadoutRules.secretCount( 3, true ) );
		assertEquals( 0, LoadoutRules.secretCount( 0, true ) );
	}
}
