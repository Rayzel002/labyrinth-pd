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

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class InstantGuardTest {

	@Test
	void freshGuardAllowsAnything() {
		assertTrue( new InstantGuard().allowed( 0f ) );
	}

	@Test
	void markBlocksTheWholeTurnAndAllowsTheNext() {
		InstantGuard guard = new InstantGuard();
		guard.mark( 3.0f );
		assertFalse( guard.allowed( 3.0f ) );
		assertFalse( guard.allowed( 3.5f ) );
		assertTrue( guard.allowed( 4.0f ) );
	}

	@Test
	void floatNoiseJustBelowAWholeTurnCountsAsThatTurn() {
		InstantGuard guard = new InstantGuard();
		guard.mark( 2.9995f );
		assertFalse( guard.allowed( 3.0f ) );
		assertTrue( guard.allowed( 4.0f ) );
	}

	@Test
	void resetAllowsAgain() {
		InstantGuard guard = new InstantGuard();
		guard.mark( 3.0f );
		guard.reset();
		assertTrue( guard.allowed( 3.0f ) );
	}

	@Test
	void aSmallerClockIsAllowed() {
		InstantGuard guard = new InstantGuard();
		guard.mark( 40f );
		assertTrue( guard.allowed( 2f ) );
	}
}
