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

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.shatteredpixel.shatteredpixeldungeon.labyrinth.ShopStock.Stall;
import com.watabou.utils.Bundle;

import org.junit.jupiter.api.Test;

class ShopStateTest {

	@Test
	void aNewShopIsFull() {
		ShopState state = new ShopState();

		assertEquals( 1, state.left( Stall.SMITH, "Dagger" ) );
		assertEquals( 4, state.left( Stall.TRADER, "Food" ) );
	}

	@Test
	void takeLowersWhatIsLeftAndReturnsAnUnsoldSlot() {
		ShopState state = new ShopState();

		int first = state.take( Stall.TRADER, "Food" );
		int second = state.take( Stall.TRADER, "Food" );

		assertEquals( 0, first );
		assertEquals( 1, second );
		assertEquals( 2, state.left( Stall.TRADER, "Food" ) );
	}

	@Test
	void takeReturnsMinusOneWhenSoldOut() {
		ShopState state = new ShopState();
		state.take( Stall.SMITH, "Rapier" );

		assertEquals( -1, state.take( Stall.SMITH, "Rapier" ) );
		assertEquals( 0, state.left( Stall.SMITH, "Rapier" ) );
	}

	@Test
	void takeOfAnItemTheStallDoesNotSellIsMinusOne() {
		ShopState state = new ShopState();

		assertEquals( -1, state.take( Stall.SMITH, "Food" ) );
		assertEquals( 0, state.left( Stall.SMITH, "Food" ) );
		assertEquals( -1, state.take( Stall.TRADER, null ) );
	}

	@Test
	void stallsAreIndependent() {
		ShopState state = new ShopState();
		state.take( Stall.SMITH, "Dagger" );

		assertEquals( 0, state.left( Stall.SMITH, "Dagger" ) );
		assertEquals( 4, state.left( Stall.TRADER, "Food" ) );
	}

	@Test
	void restockRefillsEverything() {
		ShopState state = new ShopState();
		state.take( Stall.SMITH, "Dagger" );
		state.take( Stall.TRADER, "Food" );

		state.restock();

		assertEquals( 1, state.left( Stall.SMITH, "Dagger" ) );
		assertEquals( 4, state.left( Stall.TRADER, "Food" ) );
	}

	@Test
	void soldSlotsSurviveABundle() {
		ShopState state = new ShopState();
		state.take( Stall.SMITH, "Gloves" );
		state.take( Stall.TRADER, "Food" );
		state.take( Stall.TRADER, "Food" );
		Bundle bundle = new Bundle();
		bundle.put( ShopState.KEY, state );

		ShopState loaded = ShopState.load( bundle );

		assertEquals( 0, loaded.left( Stall.SMITH, "Gloves" ) );
		assertEquals( 1, loaded.left( Stall.SMITH, "Dagger" ) );
		assertEquals( 2, loaded.left( Stall.TRADER, "Food" ) );
	}

	@Test
	void aMissingBundleKeyMeansFullStock() {
		ShopState loaded = ShopState.load( new Bundle() );

		assertEquals( 4, loaded.left( Stall.TRADER, "Food" ) );
		assertEquals( 1, loaded.left( Stall.SMITH, "Cudgel" ) );
	}

	@Test
	void bitsBeyondTheSlotCountAreIgnored() {
		ShopState state = new ShopState();
		Bundle inner = new Bundle();
		inner.put( "smith_sold", -1 );
		inner.put( "trader_sold", -1 );
		state.restoreFromBundle( inner );

		assertEquals( 0, state.left( Stall.SMITH, "Dagger" ) );
		assertEquals( 0, state.left( Stall.TRADER, "Food" ) );
		state.restock();
		assertEquals( 4, state.left( Stall.TRADER, "Food" ) );
	}
}
