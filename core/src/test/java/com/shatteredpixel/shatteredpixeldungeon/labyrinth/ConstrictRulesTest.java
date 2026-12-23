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

import com.watabou.utils.Bundle;

import org.junit.jupiter.api.Test;

class ConstrictRulesTest {

	@Test
	void crushGrowsOnePerTurn() {
		assertEquals( 1, HoldRules.crushDamage( 1 ) );
		assertEquals( 2, HoldRules.crushDamage( 2 ) );
		assertEquals( 3, HoldRules.crushDamage( 3 ) );
	}

	@Test
	void crushCapsAtFour() {
		assertEquals( 4, HoldRules.crushDamage( 4 ) );
		assertEquals( 4, HoldRules.crushDamage( 8 ) );
	}

	@Test
	void crushNeverBelowOne() {
		assertEquals( 1, HoldRules.crushDamage( 0 ) );
		assertEquals( 1, HoldRules.crushDamage( -3 ) );
	}

	@Test
	void crushLinkGrowsWithTurnsAndIsNotThrowable() {
		HoldLink link = HoldLink.crush( 7 );
		assertTrue( link.crushing() );
		assertFalse( link.throwable() );
		assertEquals( 1, link.damage() );
		link.tick( 0.99f, 10, 10, false );
		assertEquals( 2, link.damage() );
		link.tick( 0.99f, 10, 10, false );
		assertEquals( 3, link.damage() );
	}

	@Test
	void plainLinkDamageIsItsDrain() {
		assertEquals( 2, new HoldLink( 7, 2, false ).damage() );
		assertFalse( new HoldLink( 7, 2, false ).crushing() );
	}

	@Test
	void crushSurvivesTheBundle() {
		HoldLink link = HoldLink.crush( 9 );
		Bundle bundle = new Bundle();
		link.writeTo( bundle );
		HoldLink loaded = new HoldLink();
		loaded.readFrom( bundle );
		assertTrue( loaded.crushing() );
		assertEquals( 9, loaded.holderId() );
	}

	@Test
	void coilEndsWhenHeroStepsAwayFromVictim() {
		//width 10, victim on 12
		assertFalse( HoldRules.coilBreaks( true, 13, 12, 10 ) );
		assertTrue( HoldRules.coilBreaks( true, 14, 12, 10 ) );
		assertTrue( HoldRules.coilBreaks( true, 32, 12, 10 ) );
	}

	@Test
	void coilKeepsWhileDiagonalNeighbour() {
		assertFalse( HoldRules.coilBreaks( true, 23, 12, 10 ) );
	}

	@Test
	void ordinaryHoldIsDraggedNotBroken() {
		assertFalse( HoldRules.coilBreaks( false, 14, 12, 10 ) );
	}

	@Test
	void heroIsRootedOnlyByRootsOrBeingHeld() {
		assertFalse( HoldRules.heroRooted( false, false ) );
		assertTrue( HoldRules.heroRooted( true, false ) );
		assertTrue( HoldRules.heroRooted( false, true ) );
	}
}
