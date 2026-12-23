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

//Pure rules for the Sanctuary: a hub and six lairs stored as depth 0 levels on branches 2 to 8
//(branch 1 is Shattered's own side branch). No engine imports, so they are unit-tested.
public class SanctuaryRules {

	public static final int LAIRS = 6;
	public static final int HUB_BRANCH = 2;
	public static final int FIRST_LAIR_BRANCH = 3;

	public static boolean isSanctuary( int depth, int branch ) {
		return depth == 0 && branch >= HUB_BRANCH && branch < FIRST_LAIR_BRANCH + LAIRS;
	}

	public static boolean isHub( int depth, int branch ) {
		return depth == 0 && branch == HUB_BRANCH;
	}

	//The lair (0..5) a level is, or -1 when it is not a lair.
	public static int lairOf( int depth, int branch ) {
		return isSanctuary( depth, branch ) && branch >= FIRST_LAIR_BRANCH ? branch - FIRST_LAIR_BRANCH : -1;
	}

	public static int branchOf( int lair ) {
		return FIRST_LAIR_BRANCH + lair;
	}

	//The town gate goes to the Sanctuary until the character has a core; after that it goes to the regions.
	public static boolean gateLeadsToSanctuary( boolean hasCore, boolean sanctuaryDone ) {
		return !hasCore && !sanctuaryDone;
	}

	//Nothing in the Sanctuary drops loot or gold: only essences may be farmed there.
	public static boolean dropsLoot( int depth, int branch ) {
		return !isSanctuary( depth, branch );
	}

	//A death before the character has a core wipes the Sanctuary so any beast can be picked again.
	public static boolean resetsOnDeath( boolean hasCore ) {
		return !hasCore;
	}

	//The generatedLevels keys (depth 0 + 1000 * branch) of every Sanctuary level, hub and lairs.
	public static int[] sanctuaryKeys() {
		int[] keys = new int[FIRST_LAIR_BRANCH + LAIRS - HUB_BRANCH];
		for (int i = 0; i < keys.length; i++) keys[i] = 1000 * ( HUB_BRANCH + i );
		return keys;
	}

	//The portal in a lair goes to the first floor of the dungeon; anywhere else it goes home.
	public static boolean portalLeadsToDungeon( int depth, int branch ) {
		return isSanctuary( depth, branch );
	}

	//Coming back into the hub the hero stands on the first gate by default; put them at the gate of the lair they left.
	public static int hubArrival( int heroPos, int defaultGate, int lastLair, int lastLairGate ) {
		return lastLair >= 0 && heroPos == defaultGate ? lastLairGate : heroPos;
	}

	//A hero who arrives on the way back to the town (coming in from it) steps off the stairs onto the arrival cell.
	public static int fromEntrance( int heroPos, int entranceCell, int arrivalCell ) {
		return heroPos == entranceCell ? arrivalCell : heroPos;
	}

	//Up to count free cells nearest the origin (a square ring grows outward, lowest cell first). Free cells are
	//the true entries of free; the origin counts when it is free.
	public static int[] dropCells( int origin, int width, boolean[] free, int count ) {
		int height = free.length / width;
		int[] found = new int[count];
		int n = 0;
		int ox = origin % width, oy = origin / width;
		for (int r = 0; r <= Math.max( width, height ) && n < count; r++) {
			for (int y = Math.max( 0, oy - r ); y <= Math.min( height - 1, oy + r ) && n < count; y++) {
				for (int x = Math.max( 0, ox - r ); x <= Math.min( width - 1, ox + r ) && n < count; x++) {
					if (Math.max( Math.abs( x - ox ), Math.abs( y - oy ) ) != r) continue;
					if (free[y * width + x]) found[n++] = y * width + x;
				}
			}
		}
		return java.util.Arrays.copyOf( found, n );
	}

	//Every lair is open until a beast dies; then only that beast's lair stays open.
	public static boolean lairOpen( int lair, int killedBeast ) {
		if (lair < 0 || lair >= LAIRS) return false;
		return killedBeast < 0 || killedBeast == lair;
	}

	//The quarry's locked door (lair 0) opens when the last ram beetle dies. otherLivingBeetles excludes the dying one.
	public static boolean opensQuarryDoor( int lair, boolean isRamBeetle, int otherLivingBeetles, boolean doorLocked ) {
		return lair == 0 && isRamBeetle && otherLivingBeetles == 0 && doorLocked;
	}
}
