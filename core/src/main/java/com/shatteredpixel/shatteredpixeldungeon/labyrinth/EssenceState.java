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

import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.Set;

//One character's essences: the slots (slot 0 is the core) with their fixed stats, which
//sources were killed once, found fusions, the pool and our own turn clock (Actor.now() resets
//on level change). Pure, no engine calls. Saved under Labyrinth's lab_essence key; do not
//rename the keys. Restore is tolerant: unknown ids (including slice 1 ids) load as empty slots.
public class EssenceState implements Bundlable {

	public enum Result { ABSORBED, DUPLICATE, NEEDS_REPLACE }

	private static final String EQUIPPED = "equipped";
	private static final String EQUIPPED_CORE = "equipped_core";
	private static final String KILLED = "killed";
	private static final String FUSIONS = "fusions";
	private static final String CLOCK = "clock";
	private static final String NONE = "";

	private final EssenceSlot[] slots = new EssenceSlot[EssenceRules.MAX_SLOTS];
	private final Set<EssenceSource> killed = EnumSet.noneOf( EssenceSource.class );
	private final Set<String> fusions = new LinkedHashSet<>();
	private EssencePool pool = new EssencePool();
	private int clock = 0;

	public EssencePool pool() {
		return pool;
	}

	public int clock() {
		return clock;
	}

	public void advance() {
		clock++;
	}

	//The slot at this index, or null when it is empty or the index is out of range.
	public EssenceSlot slot( int index ) {
		return validIndex( index ) ? slots[index] : null;
	}

	public int count() {
		int count = 0;
		for (EssenceSlot slot : slots) {
			if (slot != null) count++;
		}
		return count;
	}

	public boolean has( EssenceType type ) {
		for (EssenceSlot slot : slots) {
			if (slot != null && slot.type() == type) return true;
		}
		return false;
	}

	public boolean hasPassive( EssencePassive passive ) {
		for (EssenceSlot slot : slots) {
			if (slot != null && slot.type().passive() == passive) return true;
		}
		return false;
	}

	//True when an equipped essence has a passive or active that reads momentum, or a SWIFT rider grants it.
	public boolean usesMomentum() {
		java.util.List<EssencePassive> passives = new java.util.ArrayList<>();
		java.util.List<EssenceActive> actives = new java.util.ArrayList<>();
		for (EssenceSlot slot : slots) {
			if (slot == null) continue;
			if (CoreRider.of( slot ) == CoreRider.SWIFT) return true;
			passives.add( slot.type().passive() );
			actives.addAll( slot.type().actives() );
		}
		return MomentumRules.usesMomentum( passives, actives );
	}

	//The stats a slot counts for: the core (slot 0) counts x1.5, the others as rolled. ZERO for an empty slot.
	public EssenceStats effectiveStats( int index ) {
		EssenceSlot slot = slot( index );
		if (slot == null) return EssenceStats.ZERO;
		return index == 0 ? slot.stats().coreBoosted() : slot.stats();
	}

	public EssenceStats totalStats() {
		EssenceStats total = EssenceStats.ZERO;
		for (int i = 0; i < slots.length; i++) {
			if (slots[i] != null) total = total.plus( effectiveStats( i ) );
		}
		return total;
	}

	//The family of the core in slot 0, or null when the core slot is empty.
	public EssenceFamily coreFamily() {
		return slots[0] == null ? null : slots[0].type().family();
	}

	//Puts the essence in the first free slot among the open ones; the first ever becomes the core.
	public Result absorb( EssenceType type, int openSlots ) {
		if (has( type )) return Result.DUPLICATE;
		int limit = Math.min( openSlots, slots.length );
		for (int i = 0; i < limit; i++) {
			if (slots[i] == null) {
				place( i, type );
				return Result.ABSORBED;
			}
		}
		return Result.NEEDS_REPLACE;
	}

	//Destroys the essence in a slot from 1 up and puts the new one there. The core is locked.
	public boolean replace( int index, EssenceType type, int openSlots ) {
		if (index < 1 || index >= Math.min( openSlots, slots.length ) || has( type )) return false;
		place( index, type );
		return true;
	}

	//True when the next essence absorbed would become the core: slot 0 is empty.
	public boolean wouldBecomeCore() {
		return slots[0] == null;
	}

	//Empties a slot, the core included. Only the debug menu and the later removal token call this.
	public void remove( int index ) {
		if (validIndex( index )) slots[index] = null;
	}

	private void place( int index, EssenceType type ) {
		EssenceType core = index == 0 || slots[0] == null ? null : slots[0].type();
		slots[index] = new EssenceSlot( type, core );
	}

	//True the first time this source is marked, false after.
	public boolean markKilled( EssenceSource source ) {
		return killed.add( source );
	}

	public Set<String> discovered() {
		return java.util.Collections.unmodifiableSet( fusions );
	}

	//True the first time this fusion id is recorded, false after.
	public boolean discover( String fusionId ) {
		return fusions.add( fusionId );
	}

	private static boolean validIndex( int index ) {
		return index >= 0 && index < EssenceRules.MAX_SLOTS;
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		int size = slots.length;
		String[] ids = new String[size];
		String[] cores = new String[size];
		for (int i = 0; i < size; i++) {
			ids[i] = slots[i] == null ? NONE : slots[i].type().id();
			cores[i] = slots[i] == null || slots[i].coreAtAbsorb() == null ? NONE : slots[i].coreAtAbsorb().id();
		}
		bundle.put( EQUIPPED, ids );
		bundle.put( EQUIPPED_CORE, cores );
		String[] killedKeys = new String[killed.size()];
		int n = 0;
		for (EssenceSource source : killed) {
			killedKeys[n++] = source.key();
		}
		bundle.put( KILLED, killedKeys );
		bundle.put( FUSIONS, fusions.toArray( new String[0] ) );
		bundle.put( CLOCK, clock );
		pool.storeInBundle( bundle );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		Arrays.fill( slots, null );
		killed.clear();
		fusions.clear();
		clock = bundle.contains( CLOCK ) ? bundle.getInt( CLOCK ) : 0;
		pool = new EssencePool();
		pool.restoreFromBundle( bundle );
		restoreSlots( bundle );
		if (bundle.contains( KILLED )) {
			for (String key : bundle.getStringArray( KILLED )) {
				EssenceSource source = EssenceSource.fromKey( key );
				if (source != null) killed.add( source );
			}
		}
		if (bundle.contains( FUSIONS )) {
			fusions.addAll( Arrays.asList( bundle.getStringArray( FUSIONS ) ) );
		}
	}

	private void restoreSlots( Bundle bundle ) {
		if (!bundle.contains( EQUIPPED )) return;
		String[] ids = bundle.getStringArray( EQUIPPED );
		String[] cores = bundle.contains( EQUIPPED_CORE ) ? bundle.getStringArray( EQUIPPED_CORE ) : new String[0];
		for (int i = 0; i < Math.min( ids.length, slots.length ); i++) {
			EssenceType type = EssenceType.fromId( ids[i] );
			if (type == null) continue;
			EssenceType core = i < cores.length ? EssenceType.fromId( cores[i] ) : null;
			slots[i] = new EssenceSlot( type, core );
		}
	}
}
