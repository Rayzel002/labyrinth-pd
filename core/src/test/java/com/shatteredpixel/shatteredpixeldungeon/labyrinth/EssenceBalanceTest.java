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
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

class EssenceBalanceTest {

	@Test
	void midpointRoundsHalfUp() {
		assertEquals( 6, EssenceBalance.midpoint( 4, 8 ) );
		assertEquals( 2, EssenceBalance.midpoint( 1, 2 ) );
		assertEquals( 1, EssenceBalance.midpoint( 1, 1 ) );
		assertEquals( 5, EssenceBalance.midpoint( 4, 5 ) );
		assertEquals( 12, EssenceBalance.midpoint( 9, 15 ) );
	}

	@Test
	void fixedStatsAreMidpointsExceptPercentLinesWhichCountOneEach() {
		for (EssenceType type : EssenceType.values()) {
			EssenceGrade grade = type.source().grade;
			EssenceStats stats = EssenceBalance.statsOf( type );
			for (EssenceStat stat : EssenceStat.values()) {
				int count = Collections.frequency( type.lines(), stat );
				boolean penalised = type.penalty() == stat && grade.hasPenalty();
				boolean percent = EssenceStatRules.isPercent( stat );
				int line = percent ? 1 : EssenceBalance.midpoint( grade.min( stat ), grade.max( stat ) );
				int penalty = percent ? 1 : EssenceBalance.midpoint( grade.penaltyMin(), grade.penaltyMax() );
				int expected = count * line - ( penalised ? penalty : 0 );
				assertEquals( expected, stats.get( stat ), type.id() + " " + stat );
			}
		}
	}

	@Test
	void penaltyIsNegativeOnListedStatOnly() {
		EssenceStats tan = EssenceBalance.statsOf( EssenceType.GNOLL_TAN );
		assertTrue( tan.get( EssenceStat.ARMOR ) < 0 );
		assertTrue( tan.get( EssenceStat.ACCURACY ) > 0 );
		assertEquals( 0, tan.get( EssenceStat.HP ) );
		assertEquals( 0, tan.get( EssenceStat.EVASION ) );
		assertEquals( 0, tan.get( EssenceStat.DAMAGE ) );
	}

	@Test
	void doubleLineSums() {
		assertEquals( 2, EssenceBalance.statsOf( EssenceType.SNAKE_GREEN ).get( EssenceStat.EVASION ) );
	}

	@Test
	void noPenaltyWhenNoneListed() {
		for (EssenceType type : new EssenceType[]{ EssenceType.GNOLL_GREY, EssenceType.CRAB_HERMIT,
				EssenceType.RAT_ALBINO, EssenceType.GNOLL_EXILE }) {
			for (EssenceStat stat : EssenceStat.values()) {
				assertTrue( EssenceBalance.statsOf( type ).get( stat ) >= 0, type.id() + " " + stat );
			}
		}
	}

	@Test
	void sameTypeSameStats() {
		for (EssenceType type : EssenceType.values()) {
			assertEquals( EssenceBalance.statsOf( type ), EssenceBalance.statsOf( type ), type.id() );
		}
	}

	@Test
	void overrideWins() {
		Map<EssenceType, EssenceStats> overrides = new EnumMap<>( EssenceType.class );
		EssenceStats tuned = EssenceStats.of( 1, 2, 3, 4, 5 );
		overrides.put( EssenceType.GNOLL_TAN, tuned );
		assertEquals( tuned, EssenceBalance.statsOf( EssenceType.GNOLL_TAN, overrides ) );
		assertEquals( EssenceBalance.defaultStats( EssenceType.CRAB_RED ),
				EssenceBalance.statsOf( EssenceType.CRAB_RED, overrides ) );
	}

	@Test
	void itemAndSlotShowTheTableStats() {
		EssenceItem item = new EssenceItem( EssenceType.CRAB_GREEN, 50 );
		assertEquals( EssenceBalance.statsOf( EssenceType.CRAB_GREEN ), item.stats() );
		assertEquals( EssenceBalance.statsOf( EssenceType.CRAB_GREEN ),
				new EssenceSlot( EssenceType.CRAB_GREEN, null ).stats() );
	}
}
