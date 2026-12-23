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

//Permanent power a region gives per character, ever. Pure counting, no engine calls.
//
//Per region and kind: limit (the most it can ever give), claimed (gone for good: carried
//home, used, destroyed) and spawned (placed in the current cycle). Upgrade scrolls and
//strength potions have Shattered's fixed quota as limit. Gear has no quota and is not
//counted: it exists only in a region's first layout (cycle 0, as in Shattered). Once the
//region is reshuffled it is capped for good and later cycles place no gear at all.
//Lying counts, per floor, are what still sits unclaimed in the region (heaps, chests,
//mimics, remains); at reshuffle everything spawned but no longer lying becomes claimed.
public class PowerLedger implements Bundlable {

	public enum Kind {
		UPGRADE( 3 ), STRENGTH( 2 ), WEAPON( 0 ), ARMOR( 0 ), RING( 0 ), WAND( 0 ), ARTIFACT( 0 );

		final int quota;

		Kind( int quota ) {
			this.quota = quota;
		}

		boolean isGear() {
			return quota == 0;
		}
	}

	static final int REGIONS = RegionState.REGIONS;
	static final int MAX_DEPTH = RegionState.MAX_DEPTH;

	private static final int KINDS = Kind.values().length;

	private static final String LIMIT = "limit_";
	private static final String CLAIMED = "claimed_";
	private static final String SPAWNED = "spawned_";
	private static final String LYING = "lying_";
	private static final String CAPPED = "gear_capped";
	private static final String TRACKED = "gear_tracked";

	private int[][] limit = new int[KINDS][REGIONS];
	private int[][] claimed = new int[KINDS][REGIONS];
	private int[][] spawned = new int[KINDS][REGIONS];
	private int[][] lying = new int[KINDS][MAX_DEPTH];
	private boolean[] capped = new boolean[REGIONS];
	//False while a region's gear was not counted from its cycle start (old saves).
	private boolean[] tracked = new boolean[REGIONS];

	public PowerLedger() {
		reset();
	}

	private void reset() {
		limit = new int[KINDS][REGIONS];
		claimed = new int[KINDS][REGIONS];
		spawned = new int[KINDS][REGIONS];
		lying = new int[KINDS][MAX_DEPTH];
		capped = new boolean[REGIONS];
		tracked = new boolean[REGIONS];
		for (Kind kind : Kind.values()) {
			for (int r = 0; r < REGIONS; r++) {
				limit[kind.ordinal()][r] = kind.quota;
			}
		}
		java.util.Arrays.fill( tracked, true );
	}

	private static boolean validRegion( int region ) {
		return region >= 0 && region < REGIONS;
	}

	private static boolean validDepth( int depth ) {
		return depth > 0 && depth < MAX_DEPTH;
	}

	private static int clamp( int value, int min, int max ) {
		return Math.max( min, Math.min( max, value ) );
	}

	public int limit( Kind kind, int region ) {
		return validRegion( region ) ? limit[kind.ordinal()][region] : 0;
	}

	public int claimed( Kind kind, int region ) {
		return validRegion( region ) ? claimed[kind.ordinal()][region] : 0;
	}

	public int spawned( Kind kind, int region ) {
		return validRegion( region ) ? spawned[kind.ordinal()][region] : 0;
	}

	public int lying( Kind kind, int depth ) {
		return validDepth( depth ) ? lying[kind.ordinal()][depth] : 0;
	}

	public boolean isCapped( int region ) {
		return validRegion( region ) && capped[region];
	}

	//The LimitedDrops count Shattered should see for this region: earlier regions full, then ours.
	public int presentedCount( Kind kind, int region ) {
		if (!validRegion( region )) return 0;
		return region * kind.quota + claimed( kind, region ) + spawned( kind, region );
	}

	//Records items placed in the current cycle. Gear is never counted.
	public void recordSpawn( Kind kind, int region, int delta ) {
		if (!validRegion( region ) || delta == 0 || kind.isGear()) return;
		spawned[kind.ordinal()][region] += delta;
	}

	//What one floor currently holds unclaimed; replaces the floor's earlier count.
	public void setLying( Kind kind, int depth, int n ) {
		if (validDepth( depth )) {
			lying[kind.ordinal()][depth] = Math.max( 0, n );
		}
	}

	//How much gear of this kind a newly built floor may keep: unlimited in the region's
	//first layout, none once the region has been reshuffled. 0 for other kinds.
	public int gearAllowance( Kind kind, int depth ) {
		int region = RegionRules.regionOf( depth );
		if (!validRegion( region ) || !kind.isGear()) return 0;
		return capped[region] ? 0 : Integer.MAX_VALUE;
	}

	//Old saves: a region that was already reshuffled (cycle > 0) is capped, as gear
	//was only ever meant to exist in the first layout.
	public void capFrom( int[] cycles ) {
		if (cycles == null) return;
		for (int r = 0; r < REGIONS && r < cycles.length; r++) {
			if (cycles[r] > 0) capped[r] = true;
		}
	}

	//The region is rebuilt: everything spawned but no longer lying is claimed for good.
	//extraLying (by Kind ordinal) counts unclaimed items outside the floors' heaps,
	//such as pending remains and items that fell down a chasm. Lying never counts for
	//more than was spawned, so the hero's own items left behind never unclaim anything.
	//A region whose counts did not start with its cycle (old saves) claims nothing once.
	//Gear is not counted, so this changes only upgrade scrolls and strength potions.
	public void reshuffle( int region, int[] extraLying ) {
		if (!validRegion( region )) return;
		int[] floors = RegionRules.floorsOf( region );
		for (Kind kind : Kind.values()) {
			int k = kind.ordinal();
			int stillLying = extraLying != null && k < extraLying.length ? extraLying[k] : 0;
			for (int depth : floors) {
				stillLying += lying( kind, depth );
				setLying( kind, depth, 0 );
			}
			if (!tracked[region]) {
				if (kind.isGear()) {
					limit[k][region] = 0;
					claimed[k][region] = 0;
				}
			} else {
				int lost = spawned[k][region] - Math.min( stillLying, spawned[k][region] );
				claimed[k][region] = clamp( claimed[k][region] + lost, 0, limit[k][region] );
			}
			spawned[k][region] = 0;
		}
		capped[region] = true;
		tracked[region] = true;
	}

	//Old saves had only LimitedDrops' global counts: split them into full regions. Nothing was
	//counted as lying, so the first reshuffle claims nothing.
	public void migrateFrom( int souCount, int posCount ) {
		reset();
		java.util.Arrays.fill( tracked, false );
		for (int r = 0; r < REGIONS; r++) {
			spawned[Kind.UPGRADE.ordinal()][r] = clamp( souCount - r * Kind.UPGRADE.quota, 0, Kind.UPGRADE.quota );
			spawned[Kind.STRENGTH.ordinal()][r] = clamp( posCount - r * Kind.STRENGTH.quota, 0, Kind.STRENGTH.quota );
		}
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		for (Kind kind : Kind.values()) {
			String name = kind.name().toLowerCase( java.util.Locale.ROOT );
			bundle.put( LIMIT + name, limit[kind.ordinal()] );
			bundle.put( CLAIMED + name, claimed[kind.ordinal()] );
			bundle.put( SPAWNED + name, spawned[kind.ordinal()] );
			bundle.put( LYING + name, lying[kind.ordinal()] );
		}
		bundle.put( CAPPED, capped );
		bundle.put( TRACKED, tracked );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		reset();
		for (Kind kind : Kind.values()) {
			String name = kind.name().toLowerCase( java.util.Locale.ROOT );
			copy( bundle, LIMIT + name, limit[kind.ordinal()] );
			copy( bundle, CLAIMED + name, claimed[kind.ordinal()] );
			copy( bundle, SPAWNED + name, spawned[kind.ordinal()] );
			copy( bundle, LYING + name, lying[kind.ordinal()] );
		}
		if (bundle.contains( CAPPED )) {
			boolean[] saved = bundle.getBooleanArray( CAPPED );
			System.arraycopy( saved, 0, capped, 0, Math.min( saved.length, REGIONS ) );
		}
		if (bundle.contains( TRACKED )) {
			boolean[] saved = bundle.getBooleanArray( TRACKED );
			System.arraycopy( saved, 0, tracked, 0, Math.min( saved.length, REGIONS ) );
		}
	}

	private static void copy( Bundle bundle, String key, int[] into ) {
		if (bundle.contains( key )) {
			int[] saved = bundle.getIntArray( key );
			System.arraycopy( saved, 0, into, 0, Math.min( saved.length, into.length ) );
		}
	}
}
