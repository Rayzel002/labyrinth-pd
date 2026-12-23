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
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;

import java.util.ArrayList;
import java.util.ListIterator;

//Engine glue for LoadoutRules: strips loot rooms, secret rooms and Potions of Experience from
//reshuffled layouts. Everything here runs only when the floor being built is reshuffled.
class LoadoutGuard {

	private static float savedExperienceProb = -1f;
	private static float[] closedDeck = null;

	//Runs from RegularLevel.initRooms right after the floor's special list is made. Drops banned rooms from
	//this floor's queue (a copy, so the run's own order is untouched) and replaces each room that cannot
	//be built with a standard room, so the floor keeps its size and its monster count.
	static int trimSpecials( int specials, ArrayList<Room> initRooms ) {
		ArrayList<Class<? extends Room>> queue = SpecialRoom.floorSpecials;
		ListIterator<Class<? extends Room>> it = queue.listIterator();
		while (it.hasNext()) {
			if (LoadoutRules.bannedSpecial( it.next() )) it.remove();
		}
		SpecialRoom.resetPitRoom( Dungeon.depth );
		int kept = LoadoutRules.cappedSpecials( specials, new ArrayList<Class<?>>( queue ) );
		for (int i = kept; i < specials; i++) {
			StandardRoom s;
			do {
				s = StandardRoom.createRoom();
			} while (!s.setSizeCat( 1 ));
			initRooms.add( s );
		}
		return kept;
	}

	//Before the floor is built: the deck cannot roll a Potion of Experience.
	static void closeExperienceDeck() {
		int index = experienceIndex();
		if (index < 0) return;
		closedDeck = Generator.Category.POTION.probs;
		savedExperienceProb = closedDeck[index];
		closedDeck[index] = 0;
	}

	//After the floor is built: the deck is as it was.
	static void reopenExperienceDeck() {
		if (savedExperienceProb < 0) return;
		int index = experienceIndex();
		//Generator.reset swaps in a fresh array when the deck runs out; that new deck is already right
		if (index >= 0 && Generator.Category.POTION.probs == closedDeck) closedDeck[index] = savedExperienceProb;
		savedExperienceProb = -1f;
		closedDeck = null;
	}

	private static int experienceIndex() {
		Class<?>[] classes = Generator.Category.POTION.classes;
		for (int i = 0; i < classes.length; i++) {
			if (classes[i] == PotionOfExperience.class) return i;
		}
		return -1;
	}

	//Safety net for rooms and sources that skip the deck: every Potion of Experience lying on the new
	//floor becomes another potion or scroll.
	static void swapExperience( Level level ) {
		for (Heap heap : level.heaps.valueList()) {
			swapIn( heap );
		}
		for (Mob mob : level.mobs) {
			if (mob instanceof Mimic && ( (Mimic) mob ).items != null) swapIn( ( (Mimic) mob ).items );
		}
	}

	//Runs as a mob starts dying: a mimic made during play may hold one.
	static void swapExperience( Mob mob ) {
		if (mob instanceof Mimic && ( (Mimic) mob ).items != null) swapIn( ( (Mimic) mob ).items );
	}

	//Mob loot: a Potion of Experience (the Acidic scorpion's) becomes something else.
	static Item filter( Item loot ) {
		return loot instanceof PotionOfExperience ? PowerScan.consumable() : loot;
	}

	private static void swapIn( Heap heap ) {
		for (Item item : new ArrayList<>( heap.items )) {
			if (item instanceof PotionOfExperience) heap.replace( item, PowerScan.consumable() );
		}
	}

	private static void swapIn( java.util.List<Item> items ) {
		ListIterator<Item> it = items.listIterator();
		while (it.hasNext()) {
			if (it.next() instanceof PotionOfExperience) it.set( PowerScan.consumable() );
		}
	}
}
