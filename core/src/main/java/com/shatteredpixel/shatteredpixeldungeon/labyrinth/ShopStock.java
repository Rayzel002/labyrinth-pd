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

//What the town's two stalls sell. Pure data and rules, so they are unit-tested; StartItems turns the
//item names into real items and WndShop sells them. Items are named by their class's simple name.
public class ShopStock {

	//false: the stalls sell nothing for now and the smith and trader only talk. The shop code stays for later.
	public static final boolean OPEN = false;

	public enum Stall { SMITH, TRADER }

	//What a buy attempt comes to.
	public enum Purchase { OK, NO_GOLD, SOLD_OUT }

	//At depth 0 Shopkeeper.sellPrice is the item's value times 5 (value * 5 * (depth / 5 + 1)).
	private static final int PRICE_FACTOR = 5;

	private static class Entry {
		final String key;
		final int tier; //0 for items that are not gear
		final int value;
		final boolean gear;

		Entry( String key, int tier, int value, boolean gear ) {
			this.key = key;
			this.tier = tier;
			this.value = value;
			this.gear = gear;
		}
	}

	//Weapon and armour value is 20 per tier, a ration is 10 and a potion 30 (as in Item.value()).
	private static final Entry[] ENTRIES = {
			new Entry( "Dagger", 1, 20, true ),
			new Entry( "Cudgel", 1, 20, true ),
			new Entry( "WornShortsword", 1, 20, true ),
			new Entry( "Gloves", 1, 20, true ),
			new Entry( "Rapier", 1, 20, true ),
			new Entry( "ClothArmor", 1, 20, true ),
			new Entry( "Food", 0, 10, false ),
	};

	private static final String[] SMITH_SLOTS = {
			"Dagger", "Cudgel", "WornShortsword", "Gloves", "Rapier", "ClothArmor" };

	private static final String[] TRADER_SLOTS = {
			"Food", "Food", "Food", "Food" }; //no healing potion at the start (Ray, 2026-12-23): the Warrior learns it in his lair

	//Items that belong to a class's own kit. A shop never sells them.
	private static final String[] CLASS_KIT = { "MagesStaff", "SpiritBow", "BrokenSeal", "CloakOfShadows", "HolyTome" };

	private static Entry find( String key ) {
		for (Entry entry : ENTRIES) {
			if (entry.key.equals( key )) return entry;
		}
		throw new IllegalArgumentException( "not in the shop: " + key );
	}

	//The item in each stock slot of a stall, in order (an item sold twice has two slots).
	public static String[] slots( Stall stall ) {
		return ( stall == Stall.SMITH ? SMITH_SLOTS : TRADER_SLOTS ).clone();
	}

	//The distinct items of a stall, in the order they first appear in its slots: one shop row each.
	public static String[] keys( Stall stall ) {
		String[] slots = slots( stall );
		String[] found = new String[slots.length];
		int n = 0;
		for (String slot : slots) {
			boolean seen = false;
			for (int i = 0; i < n; i++) {
				if (found[i].equals( slot )) seen = true;
			}
			if (!seen) found[n++] = slot;
		}
		return java.util.Arrays.copyOf( found, n );
	}

	//How many slots of the stall hold this item; 0 for an item it does not sell.
	public static int count( Stall stall, String key ) {
		int count = 0;
		for (String slot : slots( stall )) {
			if (slot.equals( key )) count++;
		}
		return count;
	}

	public static int priceOf( String key ) {
		return find( key ).value * PRICE_FACTOR;
	}

	public static int tierOf( String key ) {
		return find( key ).tier;
	}

	//True for weapons and armour sold in the shop; false for anything else, unknown names included.
	public static boolean isGear( String key ) {
		for (Entry entry : ENTRIES) {
			if (entry.key.equals( key )) return entry.gear;
		}
		return false;
	}

	public static boolean isClassKit( String key ) {
		for (String kit : CLASS_KIT) {
			if (kit.equals( key )) return true;
		}
		return false;
	}

	//Whether the hero may buy: sold out comes first, then not enough gold.
	public static Purchase check( int gold, int price, int left ) {
		if (left <= 0) return Purchase.SOLD_OUT;
		return gold >= price ? Purchase.OK : Purchase.NO_GOLD;
	}
}
