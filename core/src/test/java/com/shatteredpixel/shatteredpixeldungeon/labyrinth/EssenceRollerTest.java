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

import com.watabou.utils.Random;

import org.junit.jupiter.api.Test;

class EssenceRollerTest {

	@Test
	void variantSplitNearFiftyFifty() {
		int tan = 0;
		for (long seed = 0; seed < 1000; seed++) {
			Random.pushGenerator( seed );
			try {
				if (EssenceRoller.pickVariant( EssenceSource.GNOLL ) == EssenceType.GNOLL_TAN) tan++;
			} finally {
				Random.popGenerator();
			}
		}
		assertTrue( tan > 400 && tan < 600, "tan=" + tan );
	}

	@Test
	void rareSourceAlwaysSameVariant() {
		for (long seed = 0; seed < 50; seed++) {
			Random.pushGenerator( seed );
			try {
				assertEquals( EssenceType.CRAB_HERMIT, EssenceRoller.pickVariant( EssenceSource.HERMIT_CRAB ) );
			} finally {
				Random.popGenerator();
			}
		}
	}
}
