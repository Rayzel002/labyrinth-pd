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

class HornfatherStateTest {

	@Test
	void freshStateIsReadyWithNoAim() {
		HornfatherState state = new HornfatherState();
		assertFalse( state.windingUp() );
		assertEquals( -1, state.aim );
		assertEquals( 0, state.cooldown );
		assertTrue( state.ready() );
		assertEquals( 0, state.backoffs );
		assertFalse( state.raged );
	}

	@Test
	void takeAimReturnsTheAimOnceAndClearsIt() {
		HornfatherState state = new HornfatherState();
		state.windUp( 42 );
		assertTrue( state.windingUp() );
		assertEquals( 42, state.takeAim() );
		assertFalse( state.windingUp() );
		assertEquals( -1, state.takeAim() );
	}

	@Test
	void cooldownTicksDownButNeverBelowZero() {
		HornfatherState state = new HornfatherState();
		state.startCooldown( false );
		assertEquals( 2, state.cooldown );
		assertFalse( state.ready() );
		state.tick();
		state.tick();
		assertEquals( 0, state.cooldown );
		assertTrue( state.ready() );
		state.tick();
		assertEquals( 0, state.cooldown );
		state.startCooldown( true );
		assertEquals( 1, state.cooldown );
	}

	@Test
	void bundleRoundTripKeepsAimCooldownBackoffsAndRage() {
		HornfatherState state = new HornfatherState();
		state.windUp( 77 );
		state.cooldown = 2;
		state.backoffs = 1;
		state.raged = true;
		Bundle bundle = new Bundle();
		state.storeInBundle( bundle );
		HornfatherState loaded = new HornfatherState();
		loaded.restoreFromBundle( bundle );
		assertEquals( 77, loaded.aim );
		assertEquals( 2, loaded.cooldown );
		assertEquals( 1, loaded.backoffs );
		assertTrue( loaded.raged );
	}

	@Test
	void missingKeysRestoreAFreshState() {
		HornfatherState loaded = new HornfatherState();
		loaded.windUp( 5 );
		loaded.cooldown = 3;
		loaded.raged = true;
		loaded.restoreFromBundle( new Bundle() );
		assertEquals( -1, loaded.aim );
		assertEquals( 0, loaded.cooldown );
		assertEquals( 0, loaded.backoffs );
		assertFalse( loaded.raged );
	}
}
