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


//Pure rules for when a dive starts and ends. No engine imports, so they are unit-tested.
public class DiveRules {

	public enum Arrival {
		NONE,
		DIVE_STARTED,
		RETURNED_ALIVE
	}

	//Called every time the hero arrives on a level. Depth 0 is the town.
	//Arriving below the town without a dive in progress starts one, which also
	//covers saves made before this feature existed.
	public static Arrival onArrive( Expedition expedition, int depth ) {
		if (depth == 0 && expedition.inDive()) {
			expedition.returnAlive();
			return Arrival.RETURNED_ALIVE;
		}
		if (depth > 0 && !expedition.inDive()) {
			expedition.startDive();
			return Arrival.DIVE_STARTED;
		}
		return Arrival.NONE;
	}

	public enum DeathPlan {
		//Shattered's own death; only for the unplayable depth before a game exists.
		NORMAL,
		//Send the hero home and leave the dive's loot behind.
		REDIRECT,
		//Death in the town: wake at the plaza healed, nothing lost, no body.
		SAFE_RETURN,
		//A redirect is already under way; the hero was hit again before the scene switched.
		IGNORE
	}

	public static DeathPlan planDeath( int depth, boolean redirectPending ) {
		if (depth < 0) return DeathPlan.NORMAL;
		if (redirectPending) return DeathPlan.IGNORE;
		return depth == 0 ? DeathPlan.SAFE_RETURN : DeathPlan.REDIRECT;
	}

	public static boolean isBodyCell( Expedition expedition, int depth, int branch, int cell ) {
		return expedition.hasBody()
				&& expedition.bodyDepth() == depth
				&& expedition.bodyBranch() == branch
				&& expedition.bodyCell() == cell;
	}

	//Ends the dive by death, first starting one if the save predates dives.
	public static void recordDeath( Expedition expedition, int depth, int branch, int cell ) {
		if (!expedition.inDive()) {
			expedition.startDive();
		}
		expedition.die( depth, branch, cell );
	}

	//Every death at a playable depth is a trip home, so none reaches the rankings.
	public static boolean submitsRankingOnDeath( int depth ) {
		return depth < 0;
	}

	//The lost-inventory state is only undone together with the backpack heap that goes with it.
	public static boolean shouldRestoreLostPack( boolean hasLostInventory, boolean packHeapOnThisFloor ) {
		return hasLostInventory && packHeapOnThisFloor;
	}

	//A locked floor stays locked on return, so it has to be rebuilt instead of left behind.
	public static boolean isSealedDeath( boolean floorLocked, int depth ) {
		return floorLocked && depth > 0;
	}

	public static boolean isPendingFloor( boolean hasPending, int pendingDepth, int pendingBranch, int depth, int branch ) {
		return hasPending && pendingDepth == depth && pendingBranch == branch;
	}

	public static boolean bodyRecovered( Expedition expedition, int depth, int branch, int cell, boolean heapLeftOnCell ) {
		return !heapLeftOnCell && isBodyCell( expedition, depth, branch, cell );
	}

	//First candidate (nearest first) that is passable and holds no heap, or -1.
	public static int firstFreeCell( int[] candidates, Fn.CellTest passable, Fn.CellTest hasHeap ) {
		for (int cell : candidates) {
			if (passable.test( cell ) && !hasHeap.test( cell )) {
				return cell;
			}
		}
		return -1;
	}

	//Like firstFreeCell, but never gives up: the fallback is used when no cell is free.
	public static int firstFreeCellOr( int[] candidates, Fn.CellTest passable, Fn.CellTest hasHeap, int fallback ) {
		int cell = firstFreeCell( candidates, passable, hasHeap );
		return cell == -1 ? fallback : cell;
	}

	//Climbing back up out of a region's first floor into the boss floor above it is refused:
	//a dive into a later region starts at the gate. The portal home (destination depth 0) is let through.
	public static boolean refusesClimb( int depth, boolean regularEntrance, int destDepth ) {
		return regularEntrance && destDepth > 0 && depth > 1 && ( depth - 1 ) % RegionRules.FLOORS_PER_REGION == 0;
	}
}
