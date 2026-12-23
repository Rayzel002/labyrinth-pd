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

import org.junit.jupiter.api.Test;

class EssenceStatRulesTest {

	@Test
	void eachLineIsTenPercent() {
		assertEquals( 0, EssenceStatRules.percent( 0 ) );
		assertEquals( 10, EssenceStatRules.percent( 1 ) );
		assertEquals( 20, EssenceStatRules.percent( 2 ) );
		assertEquals( -10, EssenceStatRules.percent( -1 ) );
	}

	@Test
	void multiplierFollowsThePercent() {
		assertEquals( 1f, EssenceStatRules.mult( 0 ), 0.0001f );
		assertEquals( 1.1f, EssenceStatRules.mult( 1 ), 0.0001f );
		assertEquals( 1.4f, EssenceStatRules.mult( 4 ), 0.0001f );
		assertEquals( 0.9f, EssenceStatRules.mult( -1 ), 0.0001f );
	}

	@Test
	void multiplierNeverDropsBelowATenth() {
		assertEquals( 0.1f, EssenceStatRules.mult( -50 ), 0.0001f );
	}

	@Test
	void onlyAccuracyAndEvasionArePercent() {
		assertEquals( true, EssenceStatRules.isPercent( EssenceStat.ACCURACY ) );
		assertEquals( true, EssenceStatRules.isPercent( EssenceStat.EVASION ) );
		assertEquals( false, EssenceStatRules.isPercent( EssenceStat.HP ) );
		assertEquals( false, EssenceStatRules.isPercent( EssenceStat.ARMOR ) );
		assertEquals( false, EssenceStatRules.isPercent( EssenceStat.DAMAGE ) );
	}

	@Test
	void evasionAndAccuracyLinesCountOneEachWhateverTheGrade() {
		for (EssenceType type : EssenceType.values()) {
			int evasionLines = java.util.Collections.frequency( type.lines(), EssenceStat.EVASION );
			int expected = evasionLines - ( type.penalty() == EssenceStat.EVASION && type.source().grade.hasPenalty() ? 1 : 0 );
			assertEquals( expected, EssenceBalance.statsOf( type ).get( EssenceStat.EVASION ), type.id() );
		}
	}

	@Test
	void positiveArmourRollsFromZeroToTheTotal() {
		assertEquals( 0, EssenceStatRules.armorRollMin( 5 ) );
		assertEquals( 5, EssenceStatRules.armorRollMax( 5 ) );
	}

	@Test
	void noArmourRollsNothing() {
		assertEquals( 0, EssenceStatRules.armorRollMin( 0 ) );
		assertEquals( 0, EssenceStatRules.armorRollMax( 0 ) );
	}

	@Test
	void armourPenaltyStaysFlat() {
		assertEquals( -2, EssenceStatRules.armorRollMin( -2 ) );
		assertEquals( -2, EssenceStatRules.armorRollMax( -2 ) );
	}
}
