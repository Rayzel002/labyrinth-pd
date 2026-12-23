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

import com.shatteredpixel.shatteredpixeldungeon.labyrinth.ShopStock.Stall;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

//What each town stall has sold since its last restock: one bit per stock slot, set when sold.
//Saved under KEY; a save without it has full shelves.
public class ShopState implements Bundlable {

	public static final String KEY = "lab_shop";

	private static final String SMITH_SOLD = "smith_sold";
	private static final String TRADER_SOLD = "trader_sold";

	private int smithSold = 0;
	private int traderSold = 0;

	private int sold( Stall stall ) {
		int mask = ( 1 << ShopStock.slots( stall ).length ) - 1;
		return ( stall == Stall.SMITH ? smithSold : traderSold ) & mask;
	}

	//How many of this item the stall still has.
	public int left( Stall stall, String key ) {
		String[] slots = ShopStock.slots( stall );
		int sold = sold( stall );
		int left = 0;
		for (int i = 0; i < slots.length; i++) {
			if (slots[i].equals( key ) && ( sold >> i & 1 ) == 0) left++;
		}
		return left;
	}

	//Sells one of the item: marks its first unsold slot and returns it, or -1 when none is left.
	public int take( Stall stall, String key ) {
		String[] slots = ShopStock.slots( stall );
		int sold = sold( stall );
		for (int i = 0; i < slots.length; i++) {
			if (slots[i].equals( key ) && ( sold >> i & 1 ) == 0) {
				if (stall == Stall.SMITH) {
					smithSold = sold | 1 << i;
				} else {
					traderSold = sold | 1 << i;
				}
				return i;
			}
		}
		return -1;
	}

	//Every shelf full again.
	public void restock() {
		smithSold = 0;
		traderSold = 0;
	}

	public static ShopState load( Bundle parent ) {
		ShopState state = new ShopState();
		if (parent.contains( KEY )) {
			state.restoreFromBundle( parent.getBundle( KEY ) );
		}
		return state;
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		bundle.put( SMITH_SOLD, smithSold );
		bundle.put( TRADER_SOLD, traderSold );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		smithSold = bundle.contains( SMITH_SOLD ) ? bundle.getInt( SMITH_SOLD ) : 0;
		traderSold = bundle.contains( TRADER_SOLD ) ? bundle.getInt( TRADER_SOLD ) : 0;
	}
}
