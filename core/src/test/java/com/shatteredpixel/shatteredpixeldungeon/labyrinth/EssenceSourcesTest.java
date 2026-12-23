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
import static org.junit.jupiter.api.Assertions.assertNull;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Albino;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Crab;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gnoll;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GnollExile;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.HermitCrab;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;

import org.junit.jupiter.api.Test;

class EssenceSourcesTest {

	@Test
	void mapsBuiltSourcesToTheirSources() {
		assertEquals( EssenceSource.GNOLL, EssenceSources.sourceOf( Gnoll.class ) );
		assertEquals( EssenceSource.CRAB, EssenceSources.sourceOf( Crab.class ) );
	}

	@Test
	void mapsSnake() {
		assertEquals( EssenceSource.SNAKE, EssenceSources.sourceOf( com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Snake.class ) );
	}

	@Test
	void mapsBrandTick() {
		assertEquals( EssenceSource.BRAND_TICK, EssenceSources.sourceOf( BrandTick.class ) );
	}

	@Test
	void mapsRamBeetle() {
		assertEquals( EssenceSource.RAM_BEETLE, EssenceSources.sourceOf( RamBeetle.class ) );
	}

	@Test
	void mapsGooBossToItsAlwaysDroppingSource() {
		assertEquals( EssenceSource.GOO, EssenceSources.sourceOf( com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Goo.class ) );
	}

	@Test
	void mapsLamprey() {
		assertEquals( EssenceSource.LAMPREY, EssenceSources.sourceOf( Lamprey.class ) );
	}

	@Test
	void rareFormsMapToTheirOwnSource() {
		assertEquals( EssenceSource.GNOLL_EXILE, EssenceSources.sourceOf( GnollExile.class ) );
		assertEquals( EssenceSource.HERMIT_CRAB, EssenceSources.sourceOf( HermitCrab.class ) );
	}

	@Test
	void mapsRatAndAlbinoExactly() {
		assertEquals( EssenceSource.RAT, EssenceSources.sourceOf( Rat.class ) );
		assertEquals( EssenceSource.ALBINO, EssenceSources.sourceOf( Albino.class ) );
	}

	@Test
	void unbuiltSourcesAreNotListed() {
		assertNull( EssenceSources.sourceOf( com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Swarm.class ) );
	}

	@Test
	void exactClassOnly() {
		assertNull( EssenceSources.sourceOf( null ) );
		assertNull( EssenceSources.sourceOf( Object.class ) );
	}

	@Test
	void availableTypesAreRatGnollCrabLampreyAndBeetleColours() {
		assertEquals( java.util.List.of( EssenceType.RAT_GREY, EssenceType.RAT_BROWN, EssenceType.RAT_ALBINO, EssenceType.SNAKE_GREEN, EssenceType.SNAKE_BANDED, EssenceType.GNOLL_TAN, EssenceType.GNOLL_GREY, EssenceType.GNOLL_EXILE,
				EssenceType.CRAB_GREEN, EssenceType.CRAB_RED, EssenceType.CRAB_HERMIT, EssenceType.GOO_RAINBOW, EssenceType.LAMPREY_MOTTLED, EssenceType.RAM_BEETLE_BROWN, EssenceType.TICK_RUST ),
				EssenceSources.available() );
	}
}
