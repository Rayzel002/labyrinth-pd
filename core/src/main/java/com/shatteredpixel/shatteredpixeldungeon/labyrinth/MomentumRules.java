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

//The numbers behind MOMENTUM (essence-plan-v3, slice 3): every tile walked in a straight line stores 1
//momentum, up to MAX. A turn restarts the count at 1, standing still, fighting or being moved clears it.
//A diagonal line counts: three steps north-east in a row are straight. Pure: callers pass plain values.
public class MomentumRules {

	public static final int MAX = 5;
	//Returned by direction when two cells are not one step apart.
	public static final int NO_DIR = -1;
	//Straight tiles walked before Run-up adds momentum to a melee hit.
	public static final int RUN_UP_TILES = 3;
	public static final int CHARGE_MIN_TILES = 2;
	public static final int CHARGE_DAMAGE_PER_TILE = 2;
	//Turns the hero is stunned after charging into a wall.
	public static final int CHARGE_STUN_TURNS = 1;
	public static final int CLAW_RUSH_MAX_HITS = 4;
	public static final int CLAW_RUSH_MIN_HITS = 2;
	public static final float CLAW_RUSH_HIT = 0.6f;
	//A charge that ends in open space leaves the hero winded this many turns: evasion halved, no momentum.
	public static final int WINDED_TURNS = 2;
	public static final float WINDED_EVASION = 0.5f;
	static final float FULL_TURN = 1f;

	//True when any held passive (Run-up, Scurry, Coil) or active (Strike, Momentum charge, Claw rush) reads momentum.
	public static boolean usesMomentum( java.util.Collection<EssencePassive> passives,
			java.util.Collection<EssenceActive> actives ) {
		if (passives != null) {
			for (EssencePassive passive : passives) {
				if (passive == EssencePassive.RUN_UP || passive == EssencePassive.SCURRY
						|| passive == EssencePassive.COIL) return true;
			}
		}
		if (actives != null) {
			for (EssenceActive active : actives) {
				if (active == EssenceActive.STRIKE || active == EssenceActive.MOMENTUM_CHARGE
						|| active == EssenceActive.CLAW_RUSH) return true;
			}
		}
		return false;
	}

	//What a cell on a charge path is: open ground, an enemy to hit, a wall that stuns, or a hazard to stop at.
	public static final int OPEN = 0;
	public static final int CHAR = 1;
	public static final int WALL = 2;
	public static final int STOP = 3;

	//Extra turns of standing still a Coil keeps momentum through.
	public static final float COIL_PAUSE = 5f;

	private static final float TIME_SLACK = 0.01f;

	//How a charge ended. END: it ran its whole distance.
	public enum Outcome { END, HIT, WALL, STOP }

	//What a charge along a path does. moved: cells entered. tiles: distance covered, counting the enemy's cell.
	public static final class ChargePlan {
		public final Outcome outcome;
		public final int moved;
		public final int tiles;

		ChargePlan( Outcome outcome, int moved, int tiles ) {
			this.outcome = outcome;
			this.moved = moved;
			this.tiles = tiles;
		}

		//True when the charge would go nowhere and hit nothing.
		public boolean refused() {
			return moved == 0 && outcome != Outcome.HIT;
		}
	}

	//The direction of one step (a king move), the same number for the same direction; NO_DIR when it is not one step.
	public static int direction( int from, int to, int width ) {
		if (from < 0 || to < 0 || from == to) return NO_DIR;
		int dx = to % width - from % width;
		int dy = to / width - from / width;
		if (Math.abs( dx ) > 1 || Math.abs( dy ) > 1) return NO_DIR;
		return ( dx + 1 ) * 3 + ( dy + 1 );
	}

	//The direction from one cell toward another when they lie on a straight or diagonal line, however far apart
	//(the same numbers as direction); NO_DIR for any other offset, such as a knight's move.
	public static int heading( int from, int to, int width ) {
		if (from < 0 || to < 0 || from == to) return NO_DIR;
		int dx = to % width - from % width;
		int dy = to / width - from / width;
		if (dx != 0 && dy != 0 && Math.abs( dx ) != Math.abs( dy )) return NO_DIR;
		return ( Integer.signum( dx ) + 1 ) * 3 + ( Integer.signum( dy ) + 1 );
	}

	//Momentum only pays forward: the count when the run and the attack point the same way (or the run has no
	//stored way, as after a rider's grant), else 0.
	public static int forward( int count, int storedDir, int attackDir ) {
		if (count <= 0) return 0;
		if (storedDir == NO_DIR) return count;
		return storedDir == attackDir ? count : 0;
	}

	//A lunge hits only when it moved at least one tile first.
	public static boolean lungeHits( ChargePlan plan ) {
		return plan.outcome == Outcome.HIT && plan.moved >= 1;
	}

	//Momentum one step stores: whole tiles covered per turn (at least 1), times the Scurry gain, up to MAX.
	public static int stepGain( float tilesPerTurn, int scurryGain ) {
		int tiles = Math.max( 1, Math.round( tilesPerTurn ) );
		return Math.min( MAX, tiles * Math.max( 1, scurryGain ) );
	}

	//True when a step follows the last one closely enough to keep the run going: one step's time, no more.
	public static boolean continuing( float elapsed, float stepTime ) {
		return elapsed >= 0f && elapsed <= stepTime + TIME_SLACK;
	}

	//As continuing, for a hero with Coil: standing still for a few turns does not break the run.
	public static boolean continuing( float elapsed, float stepTime, boolean coil ) {
		return continuing( elapsed, coil ? stepTime + COIL_PAUSE : stepTime );
	}

	public static int valid( int count, float elapsed, float stepTime, boolean coil ) {
		return continuing( elapsed, stepTime, coil ) ? count : 0;
	}

	//The count that is still alive after this much time since the last step; 0 when the hero paused.
	public static int valid( int count, float elapsed, float stepTime ) {
		return continuing( elapsed, stepTime ) ? count : 0;
	}

	//The count after one more step in newDir. A turn, a pause or a non-step restarts the run.
	public static int advance( int count, int lastDir, int newDir, boolean continuing ) {
		if (newDir == NO_DIR) return 0;
		if (!continuing || count <= 0 || newDir != lastDir) return 1;
		return Math.min( MAX, count + 1 );
	}

	//As advance, for a character that stores gain tiles' worth per step (Scurry stores 2).
	public static int advance( int count, int lastDir, int newDir, boolean continuing, int gain ) {
		if (newDir == NO_DIR) return 0;
		int step = Math.max( 1, gain );
		if (!continuing || count <= 0 || newDir != lastDir) return Math.min( MAX, step );
		return Math.min( MAX, count + step );
	}

	//Momentum granted by a rider: added to what is there, never above MAX. Needs no direction.
	public static int grant( int count, int granted ) {
		return Math.min( MAX, Math.max( 0, count ) + Math.max( 0, granted ) );
	}

	public static int afterAttack( int count ) {
		return 0;
	}

	//What Run-up adds to a melee hit: the whole count after enough straight tiles, else nothing.
	public static int runUpBonus( int count ) {
		return count >= RUN_UP_TILES ? count : 0;
	}

	//How far a Momentum charge goes: all the momentum, at least 2.
	public static int chargeTiles( int count ) {
		return Math.max( CHARGE_MIN_TILES, Math.min( MAX, count ) );
	}

	//Time a Momentum charge takes: the active's own (half a turn) when it hit, a full turn otherwise.
	public static float chargeTime( boolean hit, float hitTime ) {
		return hit ? hitTime : FULL_TURN;
	}

	//True when a charge ended in open space or at a hazard: the hero is left winded. A wall stuns instead.
	public static boolean winds( Outcome outcome ) {
		return outcome == Outcome.END || outcome == Outcome.STOP;
	}

	public static float evasionFactor( boolean winded ) {
		return winded ? WINDED_EVASION : 1f;
	}

	public static int chargeDamage( int tiles ) {
		return Math.max( 0, tiles ) * CHARGE_DAMAGE_PER_TILE;
	}

	//Claw rush: one quick hit per momentum, at least 2, at most 4.
	public static int clawRushHits( int count ) {
		return Math.max( CLAW_RUSH_MIN_HITS, Math.min( CLAW_RUSH_MAX_HITS, count ) );
	}

	//Whirlwind step: the hero moved from one cell next to the enemy to another cell next to it.
	public static boolean circles( int from, int to, int enemy, int width ) {
		if (from < 0 || to < 0 || enemy < 0 || from == to) return false;
		return HoldRules.adjacent( from, enemy, width ) && HoldRules.adjacent( to, enemy, width );
	}

	//Walks a charge along a path. kinds[0] is the start cell and is not looked at; kinds[i] is the i-th cell on
	//the line. The charge goes up to maxTiles and stops beside the first enemy, wall or hazard.
	public static ChargePlan planCharge( int[] kinds, int maxTiles ) {
		int last = kinds == null ? 0 : Math.min( maxTiles, kinds.length - 1 );
		for (int i = 1; i <= last; i++) {
			switch (kinds[i]) {
				case CHAR:
					return new ChargePlan( Outcome.HIT, i - 1, i );
				case WALL:
					return new ChargePlan( Outcome.WALL, i - 1, i - 1 );
				case STOP:
					return new ChargePlan( Outcome.STOP, i - 1, i - 1 );
				default:
					break;
			}
		}
		return new ChargePlan( Outcome.END, Math.max( 0, last ), Math.max( 0, last ) );
	}

	//How much of a stun has run, 0 when it starts to 1 when it ends. A stun of no length has not run at all.
	public static float stunFade( float full, float left ) {
		if (full <= 0) return 0f;
		return Math.min( 1f, Math.max( 0f, ( full - left ) / full ) );
	}

	//A stunned mob cannot see a blow coming: the hero's hits on it are surprise hits, whether or not the mob
	//has had a turn since it was stunned. canSurprise is the hero's own Char.canSurpriseAttack.
	public static boolean stunnedSurprise( boolean paralysed, boolean byHero, boolean attacking, boolean canSurprise ) {
		return paralysed && byHero && ( !attacking || canSurprise );
	}
}
