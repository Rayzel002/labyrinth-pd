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

import java.util.LinkedHashMap;
import java.util.Map;

//Hard shell memory: how many hits each enemy has landed on the hero. Pure; ShellTracker saves it.
public class ShellMemory {

	private final Map<Integer, Integer> hits = new LinkedHashMap<>();

	//Registers a hit from this enemy and returns the damage to take: lowered by the rolled flat amount
	//(ShellRules) while the enemy has landed fewer than freeHits hits so far, else unchanged.
	public int reduce( int enemyId, int damage, int freeHits, int roll ) {
		Integer seen = hits.get( enemyId ); //no getOrDefault: Android 5/6 (API 21-23) lack it
		int before = seen == null ? 0 : seen;
		hits.put( enemyId, before + 1 );
		if (before >= freeHits || damage <= 0) return Math.max( 0, damage );
		return ShellRules.reduce( damage, roll );
	}

	public void clear() {
		hits.clear();
	}

	//plain loops, no streams: Android 5/6 (API 21-23) lack java.util.stream
	public int[] ids() {
		return toArray( hits.keySet() );
	}

	public int[] counts() {
		return toArray( hits.values() );
	}

	private static int[] toArray( java.util.Collection<Integer> values ) {
		int[] out = new int[values.size()];
		int i = 0;
		for (Integer v : values) out[i++] = v;
		return out;
	}

	public void restore( int[] ids, int[] counts ) {
		hits.clear();
		for (int i = 0; i < Math.min( ids.length, counts.length ); i++) {
			hits.put( ids[i], counts[i] );
		}
	}
}
