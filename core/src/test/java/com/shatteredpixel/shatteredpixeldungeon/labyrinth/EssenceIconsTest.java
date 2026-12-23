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

import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

class EssenceIconsTest {

	private static List<String> frameNames( String file ) throws Exception {
		List<String> names = new ArrayList<>();
		for (String line : Files.readAllLines( Paths.get( file ), StandardCharsets.ISO_8859_1 )) {
			if (line.startsWith( "frame " )) names.add( line.substring( 6 ).trim() );
		}
		return names;
	}

	@Test
	void everyTypeHasADistinctFrameInTheEssenceRows() {
		Set<Integer> seen = new HashSet<>();
		for (EssenceType type : EssenceType.values()) {
			int frame = EssenceIcons.essenceFrame( type );
			assertTrue( frame >= 0 && frame < 32, type + " frame " + frame );
			//the two aspects of a beast share the stand-in icon of the creature they borrow
			if (BeastKind.ofAspect( type ) == null) assertTrue( seen.add( frame ), type + " shares a frame" );
		}
	}

	@Test
	void essenceFramesFollowTheArtFile() throws Exception {
		assertEquals( frameNames( "../art/items/essence_icons.px" ), EssenceIcons.ESSENCE_FRAMES );
	}

	@Test
	void powerFramesFollowTheArtFile() throws Exception {
		assertEquals( frameNames( "../art/items/power_icons.px" ), EssenceIcons.POWER_FRAMES );
	}

	@Test
	void mappedActivesGiveTheirPowerCell() {
		int grab = EssenceIcons.POWER_ROW;
		assertEquals( grab, EssenceIcons.powerFrame( EssenceActive.PINCER, EssenceBarModel.Follow.NONE ) );
		assertEquals( grab + 7, EssenceIcons.powerFrame( EssenceActive.DRAG, EssenceBarModel.Follow.NONE ) );
		assertEquals( grab + 7, EssenceIcons.powerFrame( EssenceActive.DRAG, EssenceBarModel.Follow.LET_GO ) );
		assertEquals( grab + 6, EssenceIcons.powerFrame( EssenceActive.LATCH, EssenceBarModel.Follow.NONE ) );
		assertEquals( grab + 8, EssenceIcons.powerFrame( EssenceActive.CONSTRICT, EssenceBarModel.Follow.NONE ) );
		assertEquals( grab + 1, EssenceIcons.powerFrame( EssenceActive.PINCER, EssenceBarModel.Follow.THROW ) );
		assertEquals( grab + 2, EssenceIcons.powerFrame( EssenceActive.STRIKE, EssenceBarModel.Follow.NONE ) );
		assertEquals( grab + 2, EssenceIcons.powerFrame( EssenceActive.MOMENTUM_CHARGE, EssenceBarModel.Follow.NONE ) );
		assertEquals( grab + 3, EssenceIcons.powerFrame( EssenceActive.BRAND_LAYING, EssenceBarModel.Follow.NONE ) );
		assertEquals( grab + 4, EssenceIcons.powerFrame( EssenceActive.REND, EssenceBarModel.Follow.NONE ) );
		assertEquals( grab + 5, EssenceIcons.powerFrame( EssenceActive.SWAP, EssenceBarModel.Follow.NONE ) );
	}

	@Test
	void unmappedActivesGiveNoneAndNothingThrows() {
		assertEquals( -1, EssenceIcons.powerFrame( EssenceActive.BURROW, EssenceBarModel.Follow.NONE ) );
		for (EssenceActive active : EssenceActive.values()) {
			for (EssenceBarModel.Follow follow : EssenceBarModel.Follow.values()) {
				int frame = EssenceIcons.powerFrame( active, follow );
				assertTrue( frame == -1 || frame >= EssenceIcons.POWER_ROW );
			}
		}
	}

	@Test
	void bottleFramesFollowTheArtFile() throws Exception {
		assertEquals( frameNames( "../art/items/sp_bottle.px" ), EssenceIcons.BOTTLE_FRAMES );
	}

	@Test
	void bottleFillShowsPointsInEighths() {
		assertEquals( 0, EssenceIcons.bottleFill( 0, 5 ) );
		assertEquals( 1, EssenceIcons.bottleFill( 1, 100 ) );
		assertEquals( 7, EssenceIcons.bottleFill( 4, 5 ) );
		assertEquals( 7, EssenceIcons.bottleFill( 19, 20 ) );
		assertEquals( 8, EssenceIcons.bottleFill( 5, 5 ) );
		assertEquals( 8, EssenceIcons.bottleFill( 6, 5 ) );
		assertEquals( 0, EssenceIcons.bottleFill( 3, 0 ) );
		assertEquals( 0, EssenceIcons.bottleFill( -2, 5 ) );
		assertEquals( EssenceIcons.BOTTLE_ROW + 3, EssenceIcons.bottleFrame( 3, 8 ) );
	}

	@Test
	void theBottleRowClearsThePowerRow() {
		assertTrue( EssenceIcons.BOTTLE_ROW >= EssenceIcons.POWER_ROW + EssenceIcons.POWER_FRAMES.size() );
	}
}
