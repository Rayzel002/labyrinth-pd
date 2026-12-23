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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Properties;

class StartRulesTest {

	@Test
	void startingGoldIsZeroBecauseNothingIsForSale() {
		assertEquals( 0, StartRules.STARTING_GOLD );
		assertFalse( ShopStock.OPEN );
	}

	@Test
	void kitHasNoClassItem() {
		for (String key : StartRules.kitItems()) {
			assertFalse( ShopStock.isClassKit( key ), key );
		}
	}

	@Test
	void kitIsTheOldSwordClothAndOneRationPlusTheBags() {
		assertEquals( java.util.Arrays.asList( "Waterskin", "VelvetPouch", "Food" ),
				java.util.Arrays.asList( StartRules.kitItems() ) );
		assertEquals( "WornShortsword", StartRules.WEAPON );
		assertEquals( "ClothArmor", StartRules.ARMOR );
	}

	@Test
	void classlessCheckFollowsTheSavedFlag() {
		assertTrue( StartRules.isClassless( false ) );
		assertFalse( StartRules.isClassless( true ) );
	}

	@Test
	void newGamesStartClassless() {
		assertTrue( StartRules.STARTS_CLASSLESS );
	}

	@Test
	void newTextKeysExist() throws IOException {
		Properties text = new Properties();
		try (InputStreamReader in = new InputStreamReader(
				new FileInputStream( "src/main/assets/messages/custom/custom.properties" ), StandardCharsets.UTF_8 )) {
			text.load( in );
		}
		for (String key : new String[]{ "labyrinth.labyrinth.adventurer", "labyrinth.sanctuaryhublevel.sealed",
				"labyrinth.townsmith.line", "labyrinth.towntrader.line" }) {
			assertTrue( text.containsKey( key.toLowerCase( Locale.ENGLISH ) ), key );
		}
	}
 
	@Test
	void newGameSkipsTheHeroSelectScreen() {
		assertTrue( StartRules.SKIP_HERO_SELECT );
	}

	@Test
	void skippingTheSelectScreenAlwaysClearsTheIntro() {
		//the town never reaches the depth-1 guide page that ends Shattered's intro, and the
		//intro hides the toolbar, so a fresh install must not keep it (review, 2026-12-23)
		assertTrue( StartRules.clearsIntro( 0 ) );
		assertTrue( StartRules.clearsIntro( 1 ) );
		assertTrue( StartRules.clearsIntro( 12 ) );
	}
}
