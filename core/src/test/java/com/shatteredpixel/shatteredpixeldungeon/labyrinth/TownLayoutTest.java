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
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

class TownLayoutTest {

	private static final Set<Integer> WALKABLE = Set.of(
			Terrain.EMPTY, Terrain.EXIT );

	private static boolean walkable( int tile ) {
		return WALKABLE.contains( tile );
	}

	@Test
	void mapIs40WideAnd28Tall() {
		assertEquals( 40, TownLayout.WIDTH );
		assertEquals( 28, TownLayout.HEIGHT );
		assertEquals( 40 * 28, TownLayout.tiles().length );
	}

	@Test
	void outerRingIsSolid() {
		int[] tiles = TownLayout.tiles();
		int w = TownLayout.WIDTH, h = TownLayout.HEIGHT;
		for (int x = 0; x < w; x++) {
			assertEquals( Terrain.CUSTOM_DECO, tiles[x] );
			assertEquals( Terrain.CUSTOM_DECO, tiles[(h - 1) * w + x] );
		}
		for (int y = 0; y < h; y++) {
			assertEquals( Terrain.CUSTOM_DECO, tiles[y * w] );
			assertEquals( Terrain.CUSTOM_DECO, tiles[y * w + w - 1] );
		}
	}

	@Test
	void theShrineGateAndTheWellAreTheOnlyExits() {
		int[] tiles = TownLayout.tiles();
		int exits = 0;
		for (int t : tiles) {
			if (t == Terrain.EXIT) exits++;
		}

		assertEquals( 2, exits );
		assertEquals( Terrain.EXIT, tiles[TownLayout.gateCell()] );
		assertEquals( Terrain.EXIT, tiles[TownLayout.dungeonCell()] );
		assertNotEquals( TownLayout.gateCell(), TownLayout.dungeonCell() );
		assertEquals( 3, TownLayout.gateCell() / TownLayout.WIDTH );
	}

	@Test
	void theWellExitIsTheLandingAtColumn19Row19() {
		assertEquals( 19, TownLayout.dungeonCell() % TownLayout.WIDTH );
		assertEquals( 19, TownLayout.dungeonCell() / TownLayout.WIDTH );
	}

	@Test
	void theWholeWellIsSolidExceptTheLandingExit() {
		int[] tiles = TownLayout.tiles();
		int w = TownLayout.WIDTH;
		int d = TownLayout.dungeonCell();
		int front = TownLayout.dungeonFrontCell();

		assertEquals( d + w, front );
		assertTrue( walkable( tiles[front] ) );
		assertEquals( Terrain.EXIT, tiles[d] );
		int solid = 0;
		for (int y = TownLayout.wellTop(); y < TownLayout.wellTop() + 3; y++) {
			for (int x = TownLayout.wellLeft(); x < TownLayout.wellLeft() + 3; x++) {
				int c = y * w + x;
				if (c == d) continue;
				assertEquals( Terrain.CUSTOM_DECO, tiles[c], "well open at " + x + "," + y );
				solid++;
			}
		}
		assertEquals( 8, solid );
	}

	@Test
	void theArrivalCellBelowTheLandingIsTheWalkableSpawn() {
		assertEquals( 20 * TownLayout.WIDTH + 19, TownLayout.dungeonFrontCell() );
		assertEquals( TownLayout.spawnCell(), TownLayout.dungeonFrontCell() );
		assertTrue( walkable( TownLayout.tiles()[TownLayout.dungeonFrontCell()] ) );
	}

	@Test
	void theLandingExitIsReachableFromTheSpawn() {
		assertTrue( flood( TownLayout.tiles(), TownLayout.spawnCell() )[TownLayout.dungeonCell()] );
	}

	@Test
	void everyWalkableCellIsReachableFromTheSpawn() {
		int[] tiles = TownLayout.tiles();
		boolean[] seen = flood( tiles, TownLayout.spawnCell() );
		for (int c = 0; c < tiles.length; c++) {
			if (walkable( tiles[c] )) assertTrue( seen[c], "unreachable cell " + c % TownLayout.WIDTH + "," + c / TownLayout.WIDTH );
		}
	}

	@Test
	void theWellFrontCellIsReachableFromTheSpawn() {
		assertTrue( flood( TownLayout.tiles(), TownLayout.spawnCell() )[TownLayout.dungeonFrontCell()] );
	}

	@Test
	void everyChimneyTopCellIsWalkable() {
		int[] tiles = TownLayout.tiles();
		for (int[] chimney : CHIMNEY_TOPS) {
			int cell = chimney[1] * TownLayout.WIDTH + chimney[0];
			assertTrue( walkable( tiles[cell] ), "chimney top blocks at " + chimney[0] + "," + chimney[1] );
		}
	}

	@Test
	void theRoofUnderEachChimneyTopStaysSolid() {
		int[] tiles = TownLayout.tiles();
		for (int[] chimney : CHIMNEY_TOPS) {
			int below = ( chimney[1] + 1 ) * TownLayout.WIDTH + chimney[0];
			assertEquals( Terrain.CUSTOM_DECO, tiles[below], "roof open under chimney " + chimney[0] );
		}
	}

	@Test
	void usesNoDoorTiles() {
		for (int t : TownLayout.tiles()) {
			assertNotEquals( Terrain.DOOR, t );
			assertNotEquals( Terrain.OPEN_DOOR, t );
			assertNotEquals( Terrain.LOCKED_DOOR, t );
			assertNotEquals( Terrain.SECRET_DOOR, t );
		}
	}

	@Test
	void everyWalkableCellIsReachableFromTheGate() {
		int[] tiles = TownLayout.tiles();
		boolean[] seen = flood( tiles );
		for (int i = 0; i < tiles.length; i++) {
			if (walkable( tiles[i] )) {
				assertTrue( seen[i], "unreachable cell " + i );
			}
		}
	}

	@Test
	void npcAndSpawnCellsAreDistinctWalkableAndReachable() {
		int[] tiles = TownLayout.tiles();
		boolean[] seen = flood( tiles );
		int[] cells = {
				TownLayout.traderCell(), TownLayout.smithCell(),
				TownLayout.clerkCell(), TownLayout.spawnCell(), TownLayout.mentorCell() };

		Set<Integer> distinct = new HashSet<>();
		for (int c : cells) {
			distinct.add( c );
			assertTrue( walkable( tiles[c] ), "not walkable " + c );
			assertTrue( seen[c], "not reachable " + c );
		}
		assertEquals( 5, distinct.size() );
		assertNotEquals( TownLayout.gateCell(), TownLayout.spawnCell() );
	}

	@Test
	void everyCellIsEitherSolidDecoOrPlainFloorOrTheExit() {
		for (int t : TownLayout.tiles()) {
			assertTrue( t == Terrain.CUSTOM_DECO || t == Terrain.EMPTY || t == Terrain.EXIT, "unexpected terrain " + t );
		}
	}

	@Test
	void eachNpcStandsInFrontOfASolidBuildingCell() {
		int[] tiles = TownLayout.tiles();
		int w = TownLayout.WIDTH;
		int[] npcs = { TownLayout.traderCell(), TownLayout.smithCell(), TownLayout.clerkCell() };
		for (int c : npcs) {
			assertEquals( Terrain.CUSTOM_DECO, tiles[c - w], "no door north of npc at " + c );
		}
	}

	@Test
	void spawnIsInsideTheTownSouthOfTheGate() {
		int w = TownLayout.WIDTH;
		assertTrue( TownLayout.spawnCell() / w > TownLayout.gateCell() / w + 3 );
	}

	private static boolean[] flood( int[] tiles ) {
		return flood( tiles, TownLayout.gateCell() );
	}

	private static boolean[] flood( int[] tiles, int start ) {
		int w = TownLayout.WIDTH;
		boolean[] seen = new boolean[tiles.length];
		ArrayDeque<Integer> queue = new ArrayDeque<>();
		queue.add( start );
		seen[start] = true;
		int[] steps = { 1, -1, w, -w };
		while (!queue.isEmpty()) {
			int c = queue.poll();
			for (int s : steps) {
				int n = c + s;
				if (n < 0 || n >= tiles.length || seen[n] || !walkable( tiles[n] )) continue;
				seen[n] = true;
				queue.add( n );
			}
		}
		return seen;
	}

	@Test
	void everyWalkableCellStaysReachableWhenTheNpcCellsAreBlocked() {
		int[] tiles = TownLayout.tiles();
		int w = TownLayout.WIDTH;
		Set<Integer> blocked = Set.of( TownLayout.traderCell(), TownLayout.smithCell(), TownLayout.clerkCell(), TownLayout.mentorCell() );
		boolean[] seen = new boolean[tiles.length];
		ArrayDeque<Integer> queue = new ArrayDeque<>();
		queue.add( TownLayout.gateCell() );
		seen[TownLayout.gateCell()] = true;
		int[] steps = { 1, -1, w, -w };
		while (!queue.isEmpty()) {
			int c = queue.poll();
			for (int s : steps) {
				int n = c + s;
				if (n < 0 || n >= tiles.length || seen[n] || !walkable( tiles[n] ) || blocked.contains( n )) continue;
				seen[n] = true;
				queue.add( n );
			}
		}
		for (int i = 0; i < tiles.length; i++) {
			if (walkable( tiles[i] ) && !blocked.contains( i )) {
				assertTrue( seen[i], "cut off by an npc: cell " + i );
			}
		}
	}

	@Test
	void mentorStandsOnOpenGroundAwayFromTheGateAndTheOtherNpcs() {
		int mentor = TownLayout.mentorCell();

		assertEquals( Terrain.EMPTY, TownLayout.tiles()[mentor] );
		assertNotEquals( TownLayout.gateCell(), mentor );
		assertNotEquals( TownLayout.spawnCell(), mentor );
		assertNotEquals( TownLayout.traderCell(), mentor );
		assertNotEquals( TownLayout.smithCell(), mentor );
		assertNotEquals( TownLayout.clerkCell(), mentor );
		assertEquals( TownLayout.spawnCell() + 2, mentor );
	}

	// the cell above each roof's north edge, where the chimney top is drawn: { x, y }
	private static final int[][] CHIMNEY_TOPS = {
			{ 5, 7 }, { 34, 7 }, { 6, 17 }, { 13, 17 }, { 26, 17 }, { 36, 17 } };

	// house foot rows: { first x, width, y }, from art/town/make_town1.py
	private static final int[][] FOOT_ROWS = {
			{ 4, 7, 13 }, { 28, 8, 13 }, { 2, 6, 23 }, { 9, 6, 23 }, { 24, 8, 23 }, { 33, 5, 23 } };

	@Test
	void everyCellOfEveryHouseFootRowIsWalkable() {
		int[] tiles = TownLayout.tiles();
		for (int[] row : FOOT_ROWS) {
			for (int x = row[0]; x < row[0] + row[1]; x++) {
				int cell = row[2] * TownLayout.WIDTH + x;
				assertTrue( walkable( tiles[cell] ), "foot row blocked at " + x + "," + row[2] );
			}
		}
	}

	@Test
	void barrelsBesideTheFootRowsStaySolid() {
		int[] tiles = TownLayout.tiles();
		int[][] barrels = { { 8, 23 }, { 16, 23 }, { 32, 23 } };
		for (int[] b : barrels) {
			assertEquals( Terrain.CUSTOM_DECO, tiles[b[1] * TownLayout.WIDTH + b[0]], "barrel at " + b[0] );
		}
	}

	//footprints are for snow only (Ray, 2026-12-23): the road mask comes from the same generator as the image
	@Test
	void theMainRoadThePlazaAndBothCrossRoadsAreRoad() {
		assertTrue( TownLayout.isRoad( 19, 10 ) );  //main road
		assertTrue( TownLayout.isRoad( 5, 14 ) );   //road A
		assertTrue( TownLayout.isRoad( 30, 25 ) );  //road B
		assertTrue( TownLayout.isRoad( 17, 18 ) );  //plaza beside the well
		assertTrue( TownLayout.isRoad( 19, 20 ) );  //the spawn on the plaza
	}

	@Test
	void openSnowIsNotRoad() {
		assertFalse( TownLayout.isRoad( 5, 13 ) );
		assertFalse( TownLayout.isRoad( 30, 16 ) );
		assertFalse( TownLayout.isRoad( 26, 23 ) );
	}

	@Test
	void cellsOutsideTheMapAreNotRoad() {
		assertFalse( TownLayout.isRoad( -1, 10 ) );
		assertFalse( TownLayout.isRoad( TownLayout.WIDTH, 10 ) );
		assertFalse( TownLayout.isRoad( 10, TownLayout.HEIGHT ) );
	}

	@Test
	void theRoadMaskCoversTheWholeRoadNetwork() {
		int[] tiles = TownLayout.tiles();
		int road = 0;
		for (int y = 0; y < TownLayout.HEIGHT; y++) {
			for (int x = 0; x < TownLayout.WIDTH; x++) {
				if (TownLayout.isRoad( x, y )) road++;
			}
		}
		assertTrue( road > 150, "road cells: " + road );
		assertEquals( TownLayout.WIDTH * TownLayout.HEIGHT, tiles.length );
	}
}
