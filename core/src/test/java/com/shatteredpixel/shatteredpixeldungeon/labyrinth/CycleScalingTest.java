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

class CycleScalingTest {

	@Test
	void cycleZeroChangesNothing() {
		assertEquals( 1.0, CycleScaling.hpMult( 0 ), 1e-9 );
		assertEquals( 1.0, CycleScaling.dmgMult( 0 ), 1e-9 );
		assertEquals( 0, CycleScaling.scaledHp( 0, 0 ) );
		assertEquals( 7, CycleScaling.scaledHp( 7, 0 ) );
		assertEquals( 5, CycleScaling.scaledDamage( 5, 0 ) );
	}

	@Test
	void multipliersGrowPerCycle() {
		assertEquals( 1.15, CycleScaling.hpMult( 1 ), 1e-9 );
		assertEquals( 1.30, CycleScaling.hpMult( 2 ), 1e-9 );
		assertEquals( 1.10, CycleScaling.dmgMult( 1 ), 1e-9 );
		assertEquals( 1.30, CycleScaling.dmgMult( 3 ), 1e-9 );
	}

	@Test
	void capsAtCycleFour() {
		assertEquals( 1.6, CycleScaling.hpMult( 4 ), 1e-9 );
		assertEquals( 1.4, CycleScaling.dmgMult( 4 ), 1e-9 );
		assertEquals( 1.6, CycleScaling.hpMult( 99 ), 1e-9 );
		assertEquals( 1.4, CycleScaling.dmgMult( 99 ), 1e-9 );
		assertEquals( CycleScaling.scaledHp( 20, 4 ), CycleScaling.scaledHp( 20, 50 ) );
	}

	@Test
	void negativeCycleActsAsZero() {
		assertEquals( 1.0, CycleScaling.hpMult( -3 ), 1e-9 );
		assertEquals( 9, CycleScaling.scaledHp( 9, -3 ) );
	}

	@Test
	void hpRoundsHalfUp() {
		assertEquals( 12, CycleScaling.scaledHp( 10, 1 ) ); //11.5
		assertEquals( 5, CycleScaling.scaledHp( 3, 4 ) ); //4.8
		assertEquals( 16, CycleScaling.scaledHp( 10, 4 ) );
	}

	@Test
	void hpNeverBelowBaseOrZero() {
		for (int cycle = 0; cycle <= 6; cycle++) {
			for (int base = 1; base <= 50; base++) {
				int scaled = CycleScaling.scaledHp( base, cycle );
				assertTrue( scaled >= base && scaled >= 1, base + " at " + cycle );
			}
		}
		assertEquals( 1, CycleScaling.scaledHp( 1, 1 ) );
		assertEquals( 1, CycleScaling.scaledHp( 0, 2 ) );
	}

	@Test
	void damageRoundsHalfUpAndNeverShrinks() {
		assertEquals( 6, CycleScaling.scaledDamage( 5, 1 ) ); //5.5
		assertEquals( 3, CycleScaling.scaledDamage( 3, 1 ) ); //3.3
		assertEquals( 7, CycleScaling.scaledDamage( 5, 4 ) );
		assertEquals( 0, CycleScaling.scaledDamage( 0, 4 ) );
		assertEquals( -2, CycleScaling.scaledDamage( -2, 4 ) );
	}

	@Test
	void appliesOnlyToTrackedEnemyNonBossMobs() {
		assertTrue( CycleScaling.applies( true, true, true, false ) );
		assertFalse( CycleScaling.applies( false, true, true, false ), "town or untracked floor" );
		assertFalse( CycleScaling.applies( true, true, false, false ), "ally" );
		assertFalse( CycleScaling.applies( true, true, true, true ), "boss" );
		assertFalse( CycleScaling.applies( true, false, true, false ), "not a mob" );
	}

	@Test
	void cycleZeroReturnsInputUnchangedForManyValues() {
		for (int v = -5; v <= 500; v++) {
			assertEquals( v, CycleScaling.scaledHp( v, 0 ) );
			assertEquals( v, CycleScaling.scaledDamage( v, 0 ) );
		}
	}
}
