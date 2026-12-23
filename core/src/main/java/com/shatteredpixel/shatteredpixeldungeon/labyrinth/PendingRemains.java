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

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

//Loot waiting to be placed as remains on a floor that had to be rebuilt,
//because the hero died while it was sealed. It is placed the next time
//that floor is entered.
class PendingRemains implements Bundlable {

	private static final String DEPTH  = "depth";
	private static final String BRANCH = "branch";
	private static final String ITEMS  = "items";

	int depth;
	int branch;
	ArrayList<Item> items = new ArrayList<>();

	PendingRemains() {
	}

	PendingRemains( int depth, int branch, ArrayList<Item> items ) {
		this.depth = depth;
		this.branch = branch;
		this.items = items;
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		bundle.put( DEPTH, depth );
		bundle.put( BRANCH, branch );
		bundle.put( ITEMS, items );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		depth = bundle.getInt( DEPTH );
		branch = bundle.getInt( BRANCH );
		items = new ArrayList<>();
		for (Bundlable b : bundle.getCollection( ITEMS )) {
			if (b instanceof Item) items.add( (Item) b );
		}
	}
}
