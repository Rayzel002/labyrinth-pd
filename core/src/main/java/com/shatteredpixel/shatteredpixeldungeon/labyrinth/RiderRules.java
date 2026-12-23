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

//The numbers and geometry of the core riders (see CoreRider). Pure: callers pass plain values.
public final class RiderRules {

	//Turns an enemy pinned against a wall is paralysed.
	public static final int PIN_TURNS = 1;
	//How far the cunning relay looks for a second enemy.
	static final int RELAY_RANGE = 3;
	static final int CUNNING_BONUS = 1;
	static final int CUNNING_BONUS_STRONG = 2;
	static final int BLOOD_MEAL_PER_STACKS = 2;
	static final int BLOOD_MEAL_MAX = 2;

	private RiderRules() {}

	//FERAL: a kill during the active gives its cost back, and 1 more when strong.
	public static int feralRefund( int cost, boolean strong ) {
		return Math.max( 0, cost ) + ( strong && cost > 0 ? 1 : 0 );
	}

	//SWIFT: momentum granted after an active.
	public static int swiftGain( boolean strong ) {
		return strong ? 3 : 2;
	}

	//CUNNING: stacks added to every brand family that is present on a detonation.
	public static int cunningBonus( boolean strong ) {
		return strong ? CUNNING_BONUS_STRONG : CUNNING_BONUS;
	}

	//The cleared stacks with the bonus added to each family that has any, never above the stack cap.
	//Returns a new array.
	public static int[] cunningStacks( int[] cleared, int bonus ) {
		if (cleared == null) return new int[0];
		int[] out = cleared.clone();
		if (bonus <= 0) return out;
		for (int i = 0; i < out.length; i++) {
			if (out[i] > 0) out[i] = BrandRules.add( out[i], bonus );
		}
		return out;
	}

	//CUNNING: a kill relays this much damage to a second enemy: twice the cost, three times when strong.
	public static int relayDamage( int cost, boolean strong ) {
		return Math.max( 0, cost ) * ( strong ? 3 : 2 );
	}

	//The index of the nearest enemy within the relay range, or -1. The first of equals wins.
	public static int relayTarget( int[] distances ) {
		if (distances == null) return -1;
		int best = -1;
		for (int i = 0; i < distances.length; i++) {
			if (distances[i] > RELAY_RANGE) continue;
			if (best == -1 || distances[i] < distances[best]) best = i;
		}
		return best;
	}

	//BLOOD MEAL: 1 point back per 2 brand stacks on the target, at most 2 and at most cost - 1.
	public static int bloodMeal( int stacks, int cost ) {
		int refund = Math.min( BLOOD_MEAL_MAX, Math.max( 0, stacks ) / BLOOD_MEAL_PER_STACKS );
		return Math.max( 0, Math.min( refund, cost - 1 ) );
	}

	//CLING: the hero heals half of what was drained, within the per-hold cap (DrainRules.heal).
	public static int clingHeal( int removed, int healedSoFar, int holderHT ) {
		return DrainRules.heal( removed, healedSoFar, holderHT );
	}

	//PINNED applies to actives that hurt what they touch.
	public static boolean damaging( EssenceActive active ) {
		return active == EssenceActive.REND || active == EssenceActive.CLAW_RUSH
				|| active == EssenceActive.MOMENTUM_CHARGE || active == EssenceActive.STRIKE;
	}

	//The cell just past the target on the line from the hero, or -1 when that is off the map (or the input
	//is not usable). The step is the line's direction rounded to one king move.
	public static int behindCell( int hero, int target, int width, int length ) {
		if (hero < 0 || target < 0 || hero == target || target >= length || width <= 0) return -1;
		int dx = target % width - hero % width;
		int dy = target / width - hero / width;
		int longest = Math.max( Math.abs( dx ), Math.abs( dy ) );
		int stepX = Math.round( (float) dx / longest );
		int stepY = Math.round( (float) dy / longest );
		int x = target % width + stepX;
		int y = target / width + stepY;
		int rows = length / width;
		if (x < 0 || x >= width || y < 0 || y >= rows) return -1;
		return y * width + x;
	}
}
