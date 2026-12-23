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

//The numbers behind seizing and struggling free (essence-plan-v3, slice 1). Pure: callers pass plain values.
public class HoldRules {

	//A hold always ends after this many turns.
	public static final int MAX_TURNS = 5;
	//Dragging a held monster costs the holder this much extra time per step (1.5 turns in all).
	public static final float DRAG_EXTRA_TURNS = 0.5f;
	//Each drag step adds this to the held one's next struggle roll.
	public static final float DRAG_BONUS = 0.20f;
	//Added to the next struggle when the held one hits its holder.
	public static final float HIT_BONUS = 0.20f;
	public static final float MIN = 0.05f;
	public static final float MAX = 0.95f;
	//What dragTo returns when the holder jumped too far to drag the held one along.
	public static final int BREAK = -2;

	//Most a constricting hold crushes for in one turn.
	public static final int CRUSH_MAX = 4;

	private static final float BASE = 0.10f;
	private static final float STRENGTH_SHARE = 0.40f;
	private static final float PER_TURN = 0.05f;

	//Constrict: crush damage on the nth turn of the hold (1, 2, 3, then 4 at most).
	public static int crushDamage( int turn ) {
		return Math.max( 1, Math.min( CRUSH_MAX, turn ) );
	}

	//A held monster is pinned, not helpless: after the grab turn it fights back with half its defence.
	public static int heldDefence( int defenseSkill ) {
		return Math.max( 0, defenseSkill ) / 2;
	}

	//The four actives that take hold of an enemy.
	public static boolean holdCapable( EssenceActive active ) {
		return active == EssenceActive.PINCER || active == EssenceActive.LATCH || active == EssenceActive.DRAG
				|| active == EssenceActive.CONSTRICT;
	}

	//Whether this active is the let go / throw button of the current hold: only the one that started it.
	//An unknown origin (an older save) lets every hold active release, as before.
	public static boolean releases( EssenceActive origin, EssenceActive active ) {
		return holdCapable( active ) && ( origin == null || origin == active );
	}

	//Bosses, minibosses and immovable characters cannot be seized.
	public static boolean canHold( boolean boss, boolean miniboss, boolean immovable ) {
		return !boss && !miniboss && !immovable;
	}

	//A large character can be held but is too heavy to throw.
	public static boolean canThrow( boolean large, boolean immovable ) {
		return !large && !immovable;
	}

	//Chance that the held one breaks free this turn; suction halves it. Health stands for strength.
	public static float breakChance( int victimHT, int holderHT, int turnsHeld, float bonus, boolean suction ) {
		int v = Math.max( 0, victimHT );
		int h = Math.max( 0, holderHT );
		float share = v + h == 0 ? 0.5f : v / (float) ( v + h );
		float chance = BASE + STRENGTH_SHARE * share + PER_TURN * turnsHeld + bonus;
		chance = Math.max( MIN, Math.min( MAX, chance ) );
		return suction ? chance / 2f : chance;
	}

	//Where the held one must go after its holder moved from {@code from} to {@code to}: -1 when it is still
	//adjacent to the holder, {@code from} when the holder stepped one tile, BREAK when it jumped further.
	public static int dragTo( int from, int to, int held, int width ) {
		if (adjacent( to, held, width )) return -1;
		return adjacent( from, to, width ) ? from : BREAK;
	}

	//A hold ends when the holder is gone, is no longer next to the held one, or stopped being its enemy.
	public static boolean holdEnds( boolean holderAlive, boolean adjacent, boolean hostile ) {
		return !holderAlive || !adjacent || !hostile;
	}

	//A constricting hero lets go when a step leaves the victim out of reach; an ordinary hold drags it along.
	public static boolean coilBreaks( boolean crushing, int holderPos, int heldPos, int width ) {
		return crushing && !adjacent( holderPos, heldPos, width );
	}

	//The hero is rooted by Roots or by being held, never by holding something themselves.
	public static boolean heroRooted( boolean roots, boolean heldByOther ) {
		return roots || heldByOther;
	}

	static boolean adjacent( int a, int b, int width ) {
		int dx = Math.abs( a % width - b % width );
		int dy = Math.abs( a / width - b / width );
		return Math.max( dx, dy ) == 1;
	}
}
