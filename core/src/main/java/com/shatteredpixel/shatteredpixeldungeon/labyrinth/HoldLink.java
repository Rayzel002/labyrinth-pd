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

import com.watabou.utils.Bundle;

//The data of one hold, kept inside the Held buff: who holds, how hard it drains, how long it has lasted. Pure.
public class HoldLink {

	private static final String HOLDER = "hold_holder";
	private static final String DRAIN = "hold_drain";
	private static final String THROW = "hold_throw";
	private static final String TURNS = "hold_turns";
	private static final String BONUS = "hold_bonus";
	private static final String CRUSH = "hold_crush";
	private static final String HEALED = "hold_healed";
	private static final String ORIGIN = "hold_origin";

	private int holderId = -1;
	private int drain;
	private boolean throwable;
	private int turns;
	private float bonus;
	private boolean crush;
	private int healed;
	//the hero active that started this hold, or null (a monster's hold, or an older save)
	private EssenceActive origin;

	//For restoring from a bundle.
	public HoldLink() {
	}

	public HoldLink( int holderId, int drain, boolean throwable ) {
		this.holderId = holderId;
		this.drain = drain;
		this.throwable = throwable;
	}

	//A constricting hold: it crushes instead of draining, and cannot be thrown.
	public static HoldLink crush( int holderId ) {
		HoldLink link = new HoldLink( holderId, 1, false );
		link.crush = true;
		return link;
	}

	public EssenceActive origin() {
		return origin;
	}

	public void setOrigin( EssenceActive origin ) {
		this.origin = origin;
	}

	public boolean crushing() {
		return crush;
	}

	//What the hold does to the held one this turn.
	public int damage() {
		return crush ? HoldRules.crushDamage( turns + 1 ) : drain;
	}

	public int holderId() {
		return holderId;
	}

	public int drain() {
		return drain;
	}

	public boolean throwable() {
		return throwable;
	}

	public int turns() {
		return turns;
	}

	public float bonus() {
		return bonus;
	}

	public void addBonus( float amount ) {
		bonus += amount;
	}

	//HP the holder has healed from this hold so far (capped by DrainRules.heal).
	public int healed() {
		return healed;
	}

	public void addHealed( int amount ) {
		healed += Math.max( 0, amount );
	}

	//One struggle turn. The first turn never breaks (and keeps any bonus); later turns break when the roll is
	//under the break chance, and a hold that reached MAX_TURNS always breaks. True means the hold is over.
	public boolean tick( float roll, int victimHT, int holderHT, boolean suction ) {
		if (turns == 0) {
			turns++;
			return false;
		}
		if (turns >= HoldRules.MAX_TURNS) return true;
		float chance = HoldRules.breakChance( victimHT, holderHT, turns, bonus, suction );
		bonus = 0f;
		turns++;
		return roll < chance;
	}

	public void writeTo( Bundle bundle ) {
		bundle.put( HOLDER, holderId );
		bundle.put( DRAIN, drain );
		bundle.put( THROW, throwable );
		bundle.put( TURNS, turns );
		bundle.put( BONUS, bonus );
		bundle.put( CRUSH, crush );
		bundle.put( HEALED, healed );
		if (origin != null) bundle.put( ORIGIN, origin.name() );
	}

	public void readFrom( Bundle bundle ) {
		holderId = bundle.contains( HOLDER ) ? bundle.getInt( HOLDER ) : -1;
		drain = bundle.getInt( DRAIN );
		throwable = bundle.getBoolean( THROW );
		turns = bundle.getInt( TURNS );
		bonus = bundle.getFloat( BONUS );
		crush = bundle.getBoolean( CRUSH );
		healed = bundle.contains( HEALED ) ? bundle.getInt( HEALED ) : 0;
		origin = null;
		if (bundle.contains( ORIGIN )) {
			try {
				origin = EssenceActive.valueOf( bundle.getString( ORIGIN ) );
			} catch (IllegalArgumentException e) {
				origin = null;
			}
		}
	}
}
