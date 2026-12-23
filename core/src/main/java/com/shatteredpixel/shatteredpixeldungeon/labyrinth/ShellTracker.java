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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.watabou.utils.Bundle;

//Hidden buff on the hero that holds the hard shell memory (which enemy has already hit us).
//Cleared when the hero changes floor. Saved by class name, so never rename this class.
public class ShellTracker extends Buff {

	private static final String IDS = "shell_ids";
	private static final String COUNTS = "shell_counts";
	private static final String DEPTH = "shell_depth";

	{
		type = buffType.NEUTRAL;
	}

	private final ShellMemory memory = new ShellMemory();
	private int depth = Integer.MIN_VALUE;

	//Damage to take from this enemy's hit after the shell; the memory restarts on a new floor.
	public int reduce( int enemyId, int damage, int freeHits, int roll ) {
		if (depth != Dungeon.depth) {
			memory.clear();
			depth = Dungeon.depth;
		}
		return memory.reduce( enemyId, damage, freeHits, roll );
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( IDS, memory.ids() );
		bundle.put( COUNTS, memory.counts() );
		bundle.put( DEPTH, depth );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		memory.restore( bundle.contains( IDS ) ? bundle.getIntArray( IDS ) : new int[0],
				bundle.contains( COUNTS ) ? bundle.getIntArray( COUNTS ) : new int[0] );
		depth = bundle.contains( DEPTH ) ? bundle.getInt( DEPTH ) : Integer.MIN_VALUE;
	}
}
