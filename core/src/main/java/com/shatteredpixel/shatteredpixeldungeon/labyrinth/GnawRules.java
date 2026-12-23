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

//Gnawing (Grey and Albino Rat): each hit on the same enemy on the very next attack does 1 more damage than
//the one before, up to CAP (CAP_ALBINO for the Albino). A miss, another target or a lost turn starts the chain
//again. A miss needs no hook of its own: it leaves a gap of one attack in time. Pure: callers pass plain values.
public class GnawRules {

	public static final int CAP = 3;
	public static final int CAP_ALBINO = 5;

	private static final float TIME_SLACK = 0.01f;

	//The extra damage for a hit made after this many consecutive hits on the same enemy.
	public static int bonus( int stacks, boolean albino ) {
		return Math.max( 0, Math.min( stacks, albino ? CAP_ALBINO : CAP ) );
	}

	//True when a hit follows the last one: the same enemy, within one attack's time (a flurry counts).
	public static boolean continuing( int lastTarget, int target, float elapsed, float attackTime ) {
		return lastTarget >= 0 && lastTarget == target && elapsed >= 0f && elapsed <= attackTime + TIME_SLACK;
	}

	//The consecutive hits after this one: one more, or a new chain of one. Never above the Albino cap.
	public static int advance( int stacks, boolean continuing ) {
		return continuing ? Math.min( CAP_ALBINO, stacks + 1 ) : 1;
	}
}
