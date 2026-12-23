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

//A head-on clash between the hero's charge and a Ram Beetle's charge. More run-up tiles wins and deals its
//charge damage; the loser is knocked back and stunned; equal run-up stuns both and deals no damage.
//Run-up: the hero's is the momentum they had built; the beetle's is the tiles of its charge line. Pure.
public class ClashRules {

	public enum Winner { HERO, BEETLE, TIE }

	public static final int KNOCKBACK_TILES = 1;
	public static final int STUN_TURNS = 1;
	//Returned when no hero charge is on record.
	public static final float NEVER = -1000f;
	//A hero charge this recent (game time) still counts as "this same turn" for a beetle's charge.
	static final float SAME_TURN = 1f;

	public static Winner decide( int heroRunUp, int beetleRunUp ) {
		int hero = Math.max( 0, heroRunUp );
		int beetle = Math.max( 0, beetleRunUp );
		return hero > beetle ? Winner.HERO : hero < beetle ? Winner.BEETLE : Winner.TIE;
	}

	//Two charges are head on when each runs exactly against the other (the headings are opposite directions;
	//MomentumRules.direction numbers a step (dx+1)*3+(dy+1), so opposites add up to 8).
	public static boolean headOn( int chargerDir, int otherAimDir ) {
		return chargerDir != MomentumRules.NO_DIR && otherAimDir != MomentumRules.NO_DIR
				&& otherAimDir == 8 - chargerDir;
	}

	//A beetle's run-up: the straight-line distance (in king moves) from where it rears to the cell it aims at.
	public static int runUp( int from, int aim, int width ) {
		if (from < 0 || aim < 0 || width <= 0) return 0;
		return Math.max( Math.abs( aim % width - from % width ), Math.abs( aim / width - from / width ) );
	}

	public static boolean heroPushed( Winner winner ) {
		return winner == Winner.BEETLE;
	}

	public static boolean beetlePushed( Winner winner ) {
		return winner == Winner.HERO;
	}

	public static boolean heroStunned( Winner winner ) {
		return winner != Winner.HERO;
	}

	public static boolean beetleStunned( Winner winner ) {
		return winner != Winner.BEETLE;
	}

	public static boolean damages( Winner winner ) {
		return winner != Winner.TIE;
	}

	//The cell a victim is knocked back to: one step straight away from the pusher, or -1 off the map.
	public static int pushCell( int pusher, int victim, int width, int length ) {
		if (pusher < 0 || victim < 0 || pusher == victim || width <= 0) return -1;
		int dx = Integer.signum( victim % width - pusher % width );
		int dy = Integer.signum( victim / width - pusher / width );
		int x = victim % width + dx;
		int cell = victim + dy * width + dx;
		if (x < 0 || x >= width || cell < 0 || cell >= length) return -1;
		return cell;
	}

	//The cell to push to, or -1 when there is none or it is a pit: a knockback never drops anyone into a chasm.
	public static int safePushCell( int cell, boolean[] pit ) {
		if (cell < 0 || pit == null || cell >= pit.length || pit[cell]) return -1;
		return cell;
	}

	//True when the hero charged within the last turn of game time.
	public static boolean recentlyCharged( float now, float chargedAt ) {
		float ago = now - chargedAt;
		return chargedAt > NEVER && ago >= 0f && ago < SAME_TURN;
	}
}
