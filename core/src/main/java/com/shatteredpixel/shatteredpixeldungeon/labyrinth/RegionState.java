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

//Per floor, the dive in which its monsters were last topped up (0 = fresh).
public class RegionState implements Bundlable {

	static final int MAX_DEPTH = 27;

	private static final String REFILL_STAMP = "refill_stamp";

	static final int REGIONS = 5;

	private static final String CYCLE = "cycle";
	private static final String CLEARED = "cleared";
	private static final String PENDING = "pending";

	private int[] refillStamp = new int[MAX_DEPTH];
	private int[] cycle = new int[REGIONS];
	private boolean[] cleared = new boolean[REGIONS];
	private boolean[] pending = new boolean[REGIONS];

	private static boolean validRegion( int region ) {
		return region >= 0 && region < REGIONS;
	}

	public int cycleOf( int region ) {
		return validRegion( region ) ? cycle[region] : 0;
	}

	public boolean isCleared( int region ) {
		return validRegion( region ) && cleared[region];
	}

	//True once the region's boss has ever been beaten, even if the region has since been reshuffled.
	public boolean everCleared( int region ) {
		return isCleared( region ) || cycleOf( region ) > 0;
	}

	//Marks the region's boss as beaten and queues one reshuffle for the next arrival in town.
	public void markCleared( int region ) {
		if (validRegion( region )) {
			cleared[region] = true;
			pending[region] = true;
		}
	}

	//Returns the regions waiting to reshuffle and empties the queue.
	public int[] takePending() {
		int count = 0;
		for (boolean p : pending) {
			if (p) count++;
		}
		int[] regions = new int[count];
		int next = 0;
		for (int r = 0; r < REGIONS; r++) {
			if (pending[r]) {
				regions[next++] = r;
				pending[r] = false;
			}
		}
		return regions;
	}

	//Starts the region's next seed cycle: floors forgotten, boss open again.
	public void completeReshuffle( int region ) {
		if (validRegion( region )) {
			cycle[region]++;
			cleared[region] = false;
			pending[region] = false;
			forgetFloors( region );
		}
	}

	public int stampOf( int depth ) {
		return depth >= 0 && depth < MAX_DEPTH ? refillStamp[depth] : 0;
	}

	public void stamp( int depth, int dive ) {
		if (depth >= 0 && depth < MAX_DEPTH) {
			refillStamp[depth] = dive;
		}
	}

	public void forgetFloors( int region ) {
		for (int depth : RegionRules.floorsOf( region )) {
			stamp( depth, 0 );
		}
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		bundle.put( REFILL_STAMP, refillStamp );
		bundle.put( CYCLE, cycle );
		bundle.put( CLEARED, cleared );
		bundle.put( PENDING, pending );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		refillStamp = new int[MAX_DEPTH];
		cycle = new int[REGIONS];
		cleared = new boolean[REGIONS];
		pending = new boolean[REGIONS];
		if (bundle.contains( CYCLE )) {
			int[] saved = bundle.getIntArray( CYCLE );
			System.arraycopy( saved, 0, cycle, 0, Math.min( saved.length, REGIONS ) );
		}
		if (bundle.contains( CLEARED )) {
			boolean[] saved = bundle.getBooleanArray( CLEARED );
			System.arraycopy( saved, 0, cleared, 0, Math.min( saved.length, REGIONS ) );
		}
		if (bundle.contains( PENDING )) {
			boolean[] saved = bundle.getBooleanArray( PENDING );
			System.arraycopy( saved, 0, pending, 0, Math.min( saved.length, REGIONS ) );
		}
		if (bundle.contains( REFILL_STAMP )) {
			int[] saved = bundle.getIntArray( REFILL_STAMP );
			System.arraycopy( saved, 0, refillStamp, 0, Math.min( saved.length, MAX_DEPTH ) );
		}
	}
}
