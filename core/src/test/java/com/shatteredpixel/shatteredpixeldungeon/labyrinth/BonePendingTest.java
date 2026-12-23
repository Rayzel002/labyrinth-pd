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

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class BonePendingTest {

	@AfterEach
	void clean() {
		BoneVerb.clearPending();
	}

	@Test
	void pendingAddsUpPerId() {
		BoneVerb.addPending( 7, 1 );
		BoneVerb.addPending( 7, 2 );
		BoneVerb.addPending( 8, 1 );
		assertEquals( 3, BoneVerb.takePending( 7 ) );
		assertEquals( 1, BoneVerb.takePending( 8 ) );
	}

	@Test
	void takingPendingEmptiesIt() {
		BoneVerb.addPending( 4, 2 );
		assertEquals( 2, BoneVerb.takePending( 4 ) );
		assertEquals( 0, BoneVerb.takePending( 4 ) );
	}

	@Test
	void unknownIdHasNone() {
		assertEquals( 0, BoneVerb.takePending( 123 ) );
	}

	@Test
	void nonPositiveAddsAreIgnored() {
		BoneVerb.addPending( 5, 0 );
		BoneVerb.addPending( 5, -3 );
		assertEquals( 0, BoneVerb.takePending( 5 ) );
	}
}
