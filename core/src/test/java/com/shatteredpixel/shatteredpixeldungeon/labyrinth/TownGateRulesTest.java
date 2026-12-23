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

class TownGateRulesTest {

	private static final int SHRINE = 100, GUILD = 200, SPAWN = 300;

	@Test
	void theShrineGateOpensOnlyWhileTheHeroHasNoCore() {
		assertTrue( TownGateRules.shrineOpen( false, false ) );
		assertFalse( TownGateRules.shrineOpen( true, true ) );
		assertFalse( TownGateRules.shrineOpen( true, false ) );
	}

	@Test
	void anOldSaveThatFinishedTheSanctuaryIsTreatedAsHavingACore() {
		assertFalse( TownGateRules.shrineOpen( false, true ) );
		assertTrue( TownGateRules.guildOpen( false, true ) );
	}

	@Test
	void theWellOpensOnlyWithACore() {
		assertFalse( TownGateRules.guildOpen( false, false ) );
		assertTrue( TownGateRules.guildOpen( true, true ) );
		assertTrue( TownGateRules.guildOpen( true, false ) );
	}

	@Test
	void exactlyOneOfTheTwoGatesIsOpenForEveryCharacter() {
		for (boolean core : new boolean[]{ false, true }) {
			for (boolean done : new boolean[]{ false, true }) {
				assertTrue( TownGateRules.shrineOpen( core, done ) != TownGateRules.guildOpen( core, done ) );
			}
		}
	}

	@Test
	void aBrandNewCharacterAppearsOnThePlazaNotAtTheShrine() {
		assertEquals( SPAWN, TownGateRules.arrivalCell( false, true, SHRINE, SHRINE, GUILD, SPAWN ) );
	}

	@Test
	void comingBackFromTheSanctuaryKeepsTheHeroAtTheShrineGate() {
		assertEquals( SHRINE, TownGateRules.arrivalCell( false, false, SHRINE, SHRINE, GUILD, SPAWN ) );
	}

	@Test
	void comingBackFromTheDungeonLandsOnTheGivenWellCell() {
		assertEquals( GUILD, TownGateRules.arrivalCell( true, false, SHRINE, SHRINE, GUILD, SPAWN ) );
	}

	@Test
	void anyOtherArrivalCellIsKept() {
		assertEquals( 250, TownGateRules.arrivalCell( false, true, 250, SHRINE, GUILD, SPAWN ) );
		assertEquals( 250, TownGateRules.arrivalCell( true, false, 250, SHRINE, GUILD, SPAWN ) );
		assertEquals( SPAWN, TownGateRules.arrivalCell( true, false, SPAWN, SHRINE, GUILD, SPAWN ) );
	}

	@Test
	void theIntroShowsOnceInTheTownOnly() {
		assertTrue( TownGateRules.showsIntro( false, 0, 0 ) );
		assertFalse( TownGateRules.showsIntro( true, 0, 0 ) );
		assertFalse( TownGateRules.showsIntro( false, 0, SanctuaryRules.HUB_BRANCH ) );
		assertFalse( TownGateRules.showsIntro( false, 1, 0 ) );
	}

	@Test
	void theWellLooksShutExactlyWhenItRefusesEntry() {
		for (boolean core : new boolean[]{ false, true }) {
			for (boolean done : new boolean[]{ false, true }) {
				assertTrue( TownGateRules.guildShut( core, done ) != TownGateRules.guildOpen( core, done ) );
			}
		}
		assertTrue( TownGateRules.guildShut( false, false ) );
	}

	@Test
	void theBarricadeCoversTheWholeWellColumns18To20Rows17To19() {
		assertEquals( 3, TownGateRules.SHUT_WIDTH );
		assertEquals( 3, TownGateRules.SHUT_HEIGHT );
		assertEquals( 18, TownLayout.wellLeft() );
		assertEquals( 17, TownLayout.wellTop() );
		int exit = TownLayout.dungeonCell();
		assertEquals( 19, exit % TownLayout.WIDTH );
		assertEquals( 19, exit / TownLayout.WIDTH );
		assertTrue( exit % TownLayout.WIDTH >= TownLayout.wellLeft() && exit % TownLayout.WIDTH < TownLayout.wellLeft() + 3 );
		assertTrue( exit / TownLayout.WIDTH >= TownLayout.wellTop() && exit / TownLayout.WIDTH < TownLayout.wellTop() + 3 );
	}

	@Test
	void placeMovesAnOldSavedPictureOntoTheWell() {
		GuildShutTilemap old = new GuildShutTilemap();
		old.setRect( 24, 2, 3, 2 );

		old.place();

		assertEquals( 18, old.tileX );
		assertEquals( 17, old.tileY );
		assertEquals( 3, old.tileW );
		assertEquals( 3, old.tileH );
	}

	@Test
	void comingBackFromTheDungeonLandsOnTheFrontCellBelowTheWell() {
		int front = TownLayout.dungeonFrontCell();
		assertEquals( 20 * TownLayout.WIDTH + 19, front );
		assertEquals( TownLayout.spawnCell(), front );
		assertEquals( front, TownGateRules.arrivalCell( true, false, TownLayout.gateCell(), TownLayout.gateCell(),
				front, TownLayout.spawnCell() ) );
	}
}
