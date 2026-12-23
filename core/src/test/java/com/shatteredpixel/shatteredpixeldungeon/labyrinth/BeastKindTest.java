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
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

class BeastKindTest {

	@Test
	void thereAreSixBeastsOnePerLair() {
		assertEquals( SanctuaryRules.LAIRS, BeastKind.values().length );
		for (int lair = 0; lair < SanctuaryRules.LAIRS; lair++) {
			assertEquals( lair, BeastKind.ofLair( lair ).lair() );
		}
	}

	@Test
	void twelveAspectsAreAllDistinct() {
		Set<EssenceType> seen = new HashSet<>();
		for (BeastKind kind : BeastKind.values()) {
			assertEquals( 2, kind.aspects().length );
			for (EssenceType aspect : kind.aspects()) {
				assertTrue( seen.add( aspect ), aspect.id() );
			}
		}
		assertEquals( 12, seen.size() );
	}

	@Test
	void sixDifferentClassesAreOffered() {
		Set<String> routes = new HashSet<>();
		for (BeastKind kind : BeastKind.values()) routes.add( kind.route() );
		assertEquals( 6, routes.size() );
		assertTrue( routes.contains( "WARRIOR" ) && routes.contains( "DUELIST" ) && routes.contains( "CLERIC" ) );
	}

	@Test
	void twinOfIsAnInvolution() {
		for (BeastKind kind : BeastKind.values()) {
			EssenceType a = kind.aspects()[0], b = kind.aspects()[1];
			assertSame( b, BeastKind.twinOf( a ) );
			assertSame( a, BeastKind.twinOf( b ) );
			assertSame( a, BeastKind.twinOf( BeastKind.twinOf( a ) ) );
		}
	}

	@Test
	void ordinaryEssencesHaveNoTwinAndNoBeast() {
		assertNull( BeastKind.twinOf( EssenceType.RAT_GREY ) );
		assertNull( BeastKind.ofAspect( EssenceType.GOO_RAINBOW ) );
		assertNull( BeastKind.twinOf( null ) );
	}

	@Test
	void ofAspectFindsTheBeast() {
		for (BeastKind kind : BeastKind.values()) {
			for (EssenceType aspect : kind.aspects()) assertSame( kind, BeastKind.ofAspect( aspect ) );
		}
	}

	@Test
	void aspectsNeverComeFromTheNormalDropMap() {
		for (BeastKind kind : BeastKind.values()) {
			for (EssenceType aspect : kind.aspects()) {
				assertFalse( EssenceSources.available().contains( aspect ), aspect.id() );
				assertTrue( aspect.source().name().equals( kind.name() ) || aspect.source().variants().contains( aspect ) );
			}
		}
	}

	@Test
	void onlyTheHornfatherIsHardened() {
		for (BeastKind kind : BeastKind.values()) {
			boolean horn = kind == BeastKind.HORNFATHER;
			assertEquals( horn ? 60 : 50, kind.hp(), kind.id() );
			assertEquals( horn ? 3 : 2, kind.minDamage(), kind.id() );
			assertEquals( horn ? 8 : 6, kind.maxDamage(), kind.id() );
			assertEquals( 0, kind.minArmor(), kind.id() );
			assertEquals( 2, kind.maxArmor(), kind.id() );
		}
	}

	@Test
	void idsAreDistinctLowerCaseWords() {
		Set<String> ids = new HashSet<>();
		for (BeastKind kind : BeastKind.values()) {
			assertTrue( ids.add( kind.id() ) );
			assertEquals( kind.id().toLowerCase(), kind.id() );
		}
		assertNotEquals( "", BeastKind.HORNFATHER.id() );
	}

	@Test
	void aspectsNeverFade() {
		assertFalse( EssenceRules.isExpired( 1_000_000, EssenceRules.NEVER ) );
		assertFalse( EssenceRules.isExpired( Integer.MAX_VALUE - 1, EssenceRules.NEVER ) );
	}
}
