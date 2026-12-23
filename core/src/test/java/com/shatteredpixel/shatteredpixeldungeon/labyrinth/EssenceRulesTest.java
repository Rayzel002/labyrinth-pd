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

class EssenceRulesTest {

	@Test
	void oneSlotAtLevelOne() {
		assertEquals( 1, EssenceRules.slotsFor( 1 ) );
		assertEquals( 1, EssenceRules.slotsFor( 0 ) );
	}

	@Test
	void slotsOpenAtLevels1_3_6_10_15() {
		assertEquals( 1, EssenceRules.slotsFor( 2 ) );
		assertEquals( 2, EssenceRules.slotsFor( 3 ) );
		assertEquals( 2, EssenceRules.slotsFor( 5 ) );
		assertEquals( 3, EssenceRules.slotsFor( 6 ) );
		assertEquals( 3, EssenceRules.slotsFor( 9 ) );
		assertEquals( 4, EssenceRules.slotsFor( 10 ) );
		assertEquals( 4, EssenceRules.slotsFor( 14 ) );
		assertEquals( 5, EssenceRules.slotsFor( 15 ) );
		assertEquals( 5, EssenceRules.slotsFor( 30 ) );
	}

	@Test
	void levelForSlotListsTheCurve() {
		assertEquals( 1, EssenceRules.levelForSlot( 0 ) );
		assertEquals( 3, EssenceRules.levelForSlot( 1 ) );
		assertEquals( 6, EssenceRules.levelForSlot( 2 ) );
		assertEquals( 10, EssenceRules.levelForSlot( 3 ) );
		assertEquals( 15, EssenceRules.levelForSlot( 4 ) );
	}

	@Test
	void firstKillUsesRaisedChance() {
		assertEquals( 0.08f, EssenceRules.dropChance( EssenceSource.GNOLL, false ), 0.0001f );
		assertEquals( 0.50f, EssenceRules.dropChance( EssenceSource.GNOLL, true ), 0.0001f );
	}

	@Test
	void everyNonBossSourceSharesOneChancePair() {
		for (EssenceSource source : EssenceSource.values()) {
			if (source == EssenceSource.GOO) continue;
			assertEquals( EssenceRules.REPEAT_CHANCE, EssenceRules.dropChance( source, false ), 0.0001f, source.key() );
			assertEquals( EssenceRules.FIRST_CHANCE, EssenceRules.dropChance( source, true ), 0.0001f, source.key() );
		}
	}

	@Test
	void bossAlwaysDrops() {
		assertEquals( 1f, EssenceRules.dropChance( EssenceSource.GOO, true ), 0f );
		assertEquals( 1f, EssenceRules.dropChance( EssenceSource.GOO, false ), 0f );
		for (long seed = 0; seed < 200; seed++) {
			com.watabou.utils.Random.pushGenerator( seed );
			try {
				assertTrue( com.watabou.utils.Random.Float() < EssenceRules.dropChance( EssenceSource.GOO, false ) );
			} finally {
				com.watabou.utils.Random.popGenerator();
			}
		}
	}

	@Test
	void swarmClonesNeverRoll() {
		assertFalse( EssenceRules.rolls( true, 0 ) );
		assertTrue( EssenceRules.rolls( true, 1 ) );
		assertTrue( EssenceRules.rolls( false, 0 ) );
		assertTrue( EssenceRules.rolls( false, 5 ) );
	}

	@Test
	void fadesAfter300Turns() {
		int expires = EssenceRules.expiresAt( 100 );
		assertEquals( 400, expires );
		assertFalse( EssenceRules.isExpired( 399, expires ) );
		assertTrue( EssenceRules.isExpired( 400, expires ) );
		assertEquals( 300, EssenceRules.turnsLeft( 100, expires ) );
		assertEquals( 0, EssenceRules.turnsLeft( 900, expires ) );
	}
}
