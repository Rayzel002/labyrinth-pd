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

//How hard the hero's own holds drain (Latch, Drag). Pure.
//A tenth of the target's max HP, rounded up, capped by region: 3 in the sewers and 2 more per region.
//Each turn of the same hold drains 1 less (never below 1). The hero heals half of what is drained, and one
//hold heals at most a fifth of the hero's max HP. Monster drains on the hero (Lamprey) do not use this.
final class DrainRules {

	static final int SEWER_CAP = 3;
	private static final int CAP_PER_REGION = 2;
	private static final int HEAL_PERCENT = 50;
	private static final int HOLD_HEAL_PERCENT = 20;

	private DrainRules() {}

	static int cap( int region ) {
		return SEWER_CAP + CAP_PER_REGION * Math.max( 0, region );
	}

	//heldTurns is how many turns this hold has already lasted: the drain shrinks by 1 for each.
	static int amount( int base, int targetHT, int region, int heldTurns ) {
		int share = Math.max( 0, ( targetHT + 9 ) / 10 );
		int full = Math.min( cap( region ), Math.max( 1, Math.max( base, share ) ) );
		return Math.max( 1, full - Math.max( 0, heldTurns ) );
	}

	//What the holder heals for {@code removed} HP drained: half, rounded down, until this hold has healed a
	//fifth of the holder's max HP in all.
	static int heal( int removed, int healedSoFar, int holderHT ) {
		int half = Math.max( 0, removed ) * HEAL_PERCENT / 100;
		int room = Math.max( 0, Math.max( 0, holderHT ) * HOLD_HEAL_PERCENT / 100 - Math.max( 0, healedSoFar ) );
		return Math.min( half, room );
	}

	//The holder heals by what was really removed, so a shield or a nearly dead target gives less.
	static int healed( int hpBefore, int hpAfter ) {
		return Math.max( 0, hpBefore - Math.max( 0, hpAfter ) );
	}
}
