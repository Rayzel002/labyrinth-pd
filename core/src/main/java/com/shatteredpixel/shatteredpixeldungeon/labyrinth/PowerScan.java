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

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.ArmoredStatue;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Statue;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Thief;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.labyrinth.PowerLedger.Kind;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;

import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;

//Engine glue for the PowerLedger: finds permanent power on a floor and trims new gear to the budget.
class PowerScan {

	private static final int KINDS = Kind.values().length;

	static Kind kindOf( Item item ) {
		if (item instanceof ScrollOfUpgrade) return Kind.UPGRADE;
		if (item instanceof PotionOfStrength) return Kind.STRENGTH;
		if (item instanceof MeleeWeapon) return Kind.WEAPON;
		if (item instanceof Armor) return Kind.ARMOR;
		if (item instanceof Ring) return Kind.RING;
		if (item instanceof Wand) return Kind.WAND;
		if (item instanceof Artifact) return Kind.ARTIFACT;
		return null;
	}

	static boolean isGear( Item item ) {
		Kind kind = kindOf( item );
		return kind != null && kind.isGear();
	}

	private static void add( int[] counts, Item item ) {
		Kind kind = item == null ? null : kindOf( item );
		if (kind != null) {
			counts[kind.ordinal()] += kind.isGear() ? 1 : item.quantity();
		}
	}

	static int[] countItems( Iterable<Item> items ) {
		int[] counts = new int[KINDS];
		if (items != null) {
			for (Item item : items) add( counts, item );
		}
		return counts;
	}

	//Items that reach the next floor down. Potions shatter on landing (GameScene), so they are gone.
	static int[] countFalling( Iterable<Item> items ) {
		int[] counts = new int[KINDS];
		if (items != null) {
			for (Item item : items) {
				if (!( item instanceof Potion )) add( counts, item );
			}
		}
		return counts;
	}

	//Everything unclaimed on the floor: heaps of every type except shop stock, and items mobs
	//hold. In a capped region mobs never hold budget gear (see trimGear), so their gear is not
	//counted; statues made during play hold no budget gear either.
	static int[] countLevel( Level level, boolean capped ) {
		int[] counts = new int[KINDS];
		for (Heap heap : level.heaps.valueList()) {
			if (heap.type == Heap.Type.FOR_SALE) continue;
			for (Item item : heap.items) add( counts, item );
		}
		for (Mob mob : level.mobs) {
			if (mob instanceof Mimic && ( (Mimic) mob ).items != null) {
				for (Item item : ( (Mimic) mob ).items) {
					if (!capped || !isGear( item )) add( counts, item );
				}
			} else if (mob instanceof Statue) {
				if (!capped && ( (Statue) mob ).levelGenStatue) addStatue( counts, (Statue) mob );
			} else if (mob instanceof Thief) {
				add( counts, ( (Thief) mob ).item );
			}
		}
		return counts;
	}

	private static void addStatue( int[] counts, Statue statue ) {
		add( counts, statue.weapon() );
		if (statue instanceof ArmoredStatue) add( counts, ( (ArmoredStatue) statue ).armor() );
	}

	//Runs as a mob starts dying, after a statue dropped its gear and before a mimic drops its items.
	//In a capped region that gear was never budgeted (statues and mimics made during play), so it
	//becomes a random potion or scroll. Gear is never recorded: it is not counted at all.
	static void beforeMobDeath( PowerLedger ledger, Level level, Mob mob, int depth ) {
		if (!ledger.isCapped( RegionRules.regionOf( depth ) )) return;
		if (mob instanceof Mimic && ( (Mimic) mob ).items != null) {
			trimList( ( (Mimic) mob ).items, new int[KINDS] );
		} else if (mob instanceof Statue) {
			Statue statue = (Statue) mob;
			Item armor = statue instanceof ArmoredStatue ? ( (ArmoredStatue) statue ).armor() : null;
			for (Heap heap : level.heaps.valueList()) {
				replaceWithConsumable( heap, statue.weapon() );
				replaceWithConsumable( heap, armor );
			}
		}
	}

	private static void replaceWithConsumable( Heap heap, Item item ) {
		if (item == null || !isGear( item )) return;
		for (Item held : heap.items) {
			if (held == item) {
				heap.replace( item, consumable() );
				return;
			}
		}
	}

	//A random potion or scroll that is never an upgrade scroll, strength potion or experience potion
	//(the first two stay on their own quota; experience is not found on reshuffled floors).
	static Item consumable() {
		for (int tries = 0; tries < 20; tries++) {
			Item item = Generator.random( Random.Int( 2 ) == 0 ? Generator.Category.POTION : Generator.Category.SCROLL );
			if (item != null && !( item instanceof ScrollOfUpgrade ) && !( item instanceof PotionOfStrength )
					&& !( item instanceof PotionOfExperience )) {
				return item;
			}
		}
		return new PotionOfHealing();
	}

	//First-layout gold piles only: a reshuffled region drops its floor gold (monster gold stays).
	static void removeGoldPiles( Level level ) {
		for (Heap heap : level.heaps.valueList()) {
			if (heap.type != Heap.Type.HEAP) continue;
			ArrayList<Item> gold = new ArrayList<>();
			for (Item item : heap.items) {
				if (item instanceof Gold) gold.add( item );
			}
			heap.items.removeAll( gold );
			if (heap.items.isEmpty()) level.heaps.remove( heap.pos );
		}
	}

	static void addInto( int[] into, int[] counts ) {
		for (int k = 0; k < KINDS; k++) into[k] += counts[k];
	}

	//Runs on a freshly built floor. In a capped (reshuffled) region all heap and mimic gear
	//becomes a random potion or scroll and statues holding gear are removed. The first layout
	//keeps everything, and gear is never recorded.
	static void placeGear( PowerLedger ledger, Level level, int depth ) {
		if (ledger.isCapped( RegionRules.regionOf( depth ) )) {
			trimGear( level, allowances( ledger, depth ) );
		}
	}

	private static int[] allowances( PowerLedger ledger, int depth ) {
		int[] allow = new int[KINDS];
		for (Kind kind : Kind.values()) {
			allow[kind.ordinal()] = kind.isGear() ? ledger.gearAllowance( kind, depth ) : Integer.MAX_VALUE;
		}
		return allow;
	}

	private static void trimGear( Level level, int[] allow ) {
		for (Heap heap : level.heaps.valueList()) {
			if (heap.type != Heap.Type.FOR_SALE) trimList( heap.items, allow );
		}
		int[] none = new int[KINDS];
		ArrayList<Mob> statues = new ArrayList<>();
		for (Mob mob : level.mobs) {
			if (mob instanceof Mimic && ( (Mimic) mob ).items != null) {
				trimList( ( (Mimic) mob ).items, none );
			} else if (mob instanceof Statue) {
				statues.add( mob );
			}
		}
		level.mobs.removeAll( statues );
	}

	private static void trimList( List<Item> items, int[] allow ) {
		ListIterator<Item> it = items.listIterator();
		while (it.hasNext()) {
			if (!take( it.next(), allow )) {
				it.set( consumable() );
			}
		}
	}

	//True when the item fits the allowance, which it then uses up. Non-gear always fits.
	private static boolean take( Item item, int[] allow ) {
		if (!isGear( item )) return true;
		int k = kindOf( item ).ordinal();
		if (allow[k] <= 0) return false;
		allow[k]--;
		return true;
	}
}
