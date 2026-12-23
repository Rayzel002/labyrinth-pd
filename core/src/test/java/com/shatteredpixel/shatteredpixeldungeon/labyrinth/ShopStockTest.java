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

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.shatteredpixel.shatteredpixeldungeon.labyrinth.ShopStock.Purchase;
import com.shatteredpixel.shatteredpixeldungeon.labyrinth.ShopStock.Stall;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

class ShopStockTest {

	@Test
	void theShopsAreClosedForNow() {
		assertFalse( ShopStock.OPEN );
	}

	@Test
	void smithSellsExactlyTheSixTierOneItems() {
		assertArrayEquals( new String[]{ "Dagger", "Cudgel", "WornShortsword", "Gloves", "Rapier", "ClothArmor" },
				ShopStock.keys( Stall.SMITH ) );
	}

	@Test
	void traderSellsOnlyRations() {
		//Ray, 2026-12-23: no healing potion on sale at the start, or every class would know it
		assertArrayEquals( new String[]{ "Food" }, ShopStock.keys( Stall.TRADER ) );
		assertEquals( 4, ShopStock.count( Stall.TRADER, "Food" ) );
		assertEquals( 0, ShopStock.count( Stall.TRADER, "PotionOfHealing" ) );
		assertEquals( 4, ShopStock.slots( Stall.TRADER ).length );
	}

	@Test
	void everySmithItemIsGearOfTierOne() {
		for (String key : ShopStock.keys( Stall.SMITH )) {
			assertTrue( ShopStock.isGear( key ), key );
			assertEquals( 1, ShopStock.tierOf( key ), key );
			assertEquals( 1, ShopStock.count( Stall.SMITH, key ), key );
		}
	}

	@Test
	void keysAreDistinct() {
		for (Stall stall : Stall.values()) {
			Set<String> seen = new HashSet<>();
			for (String key : ShopStock.keys( stall )) {
				assertTrue( seen.add( key ), key );
			}
		}
	}

	@Test
	void noItemIsClassKit() {
		for (Stall stall : Stall.values()) {
			for (String key : ShopStock.slots( stall )) {
				assertFalse( ShopStock.isClassKit( key ), key );
			}
		}
	}

	@Test
	void classKitBlacklistCoversStaffBowSealCloakAndTome() {
		for (String key : new String[]{ "MagesStaff", "SpiritBow", "BrokenSeal", "CloakOfShadows", "HolyTome" }) {
			assertTrue( ShopStock.isClassKit( key ), key );
		}
	}

	@Test
	void priceIsFiveTimesTheItemValueAtDepthZero() {
		for (String key : ShopStock.keys( Stall.SMITH )) {
			assertEquals( 100, ShopStock.priceOf( key ), key );
		}
		assertEquals( 50, ShopStock.priceOf( "Food" ) );
	}

	@Test
	void checkAllowsABuyWithEnoughGoldAndStock() {
		assertEquals( Purchase.OK, ShopStock.check( 100, 100, 1 ) );
		assertEquals( Purchase.OK, ShopStock.check( 500, 50, 4 ) );
	}

	@Test
	void checkRefusesWhenGoldIsShort() {
		assertEquals( Purchase.NO_GOLD, ShopStock.check( 99, 100, 1 ) );
		assertEquals( Purchase.NO_GOLD, ShopStock.check( 0, 50, 3 ) );
	}

	@Test
	void checkReportsSoldOutBeforeGold() {
		assertEquals( Purchase.SOLD_OUT, ShopStock.check( 500, 100, 0 ) );
		assertEquals( Purchase.SOLD_OUT, ShopStock.check( 0, 100, 0 ) );
		assertEquals( Purchase.SOLD_OUT, ShopStock.check( 500, 100, -1 ) );
	}
}
