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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.watabou.utils.Bundle;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LabyrinthTest {

	@BeforeEach
	void freshState() {
		Labyrinth.reset();
	}

	@Test
	void storeThenRestoreKeepsExpedition() {
		Labyrinth.expedition.startDive();
		Labyrinth.expedition.die( 3, 0, 42 );
		Bundle bundle = new Bundle();

		Labyrinth.store( bundle );
		Labyrinth.reset();
		Labyrinth.restore( bundle );

		assertEquals( 1, Labyrinth.expedition.divesStarted() );
		assertTrue( Labyrinth.expedition.hasBody() );
		assertEquals( 42, Labyrinth.expedition.bodyCell() );
	}

	@Test
	void restoreWithoutKeyGivesFreshExpedition() {
		Labyrinth.expedition.startDive();

		Labyrinth.restore( new Bundle() );

		assertNotNull( Labyrinth.expedition );
		assertEquals( 0, Labyrinth.expedition.divesStarted() );
		assertFalse( Labyrinth.expedition.inDive() );
		assertFalse( Labyrinth.expedition.hasBody() );
	}

	@Test
	void resetClearsDiveAndBody() {
		Labyrinth.expedition.startDive();
		Labyrinth.expedition.die( 2, 0, 7 );
		Expedition before = Labyrinth.expedition;

		Labyrinth.reset();

		assertNotSame( before, Labyrinth.expedition );
		assertEquals( 0, Labyrinth.expedition.divesStarted() );
		assertFalse( Labyrinth.expedition.hasBody() );
	}
}
