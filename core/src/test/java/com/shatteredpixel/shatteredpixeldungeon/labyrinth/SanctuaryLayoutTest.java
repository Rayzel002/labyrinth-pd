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

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;

import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

class SanctuaryLayoutTest {

	private static boolean walkable( int tile ) {
		return tile == Terrain.EMPTY || tile == Terrain.EMPTY_SP || tile == Terrain.EXIT || tile == Terrain.ENTRANCE
				|| tile == Terrain.DOOR;
	}

	private static Set<Integer> reachableFromEntrance() {
		int[] tiles = SanctuaryLayout.tiles();
		int w = SanctuaryLayout.WIDTH;
		Set<Integer> seen = new HashSet<>();
		ArrayDeque<Integer> queue = new ArrayDeque<>();
		queue.add( SanctuaryLayout.entranceCell() );
		seen.add( SanctuaryLayout.entranceCell() );
		int[] steps = { 1, -1, w, -w };
		while (!queue.isEmpty()) {
			int cell = queue.poll();
			for (int step : steps) {
				int next = cell + step;
				if (next < 0 || next >= tiles.length || seen.contains( next ) || !walkable( tiles[next] )) continue;
				//no wrapping across a row edge
				if (Math.abs( step ) == 1 && next / w != cell / w) continue;
				seen.add( next );
				queue.add( next );
			}
		}
		return seen;
	}

	@Test
	void sizeMatchesTheTileArray() {
		assertEquals( SanctuaryLayout.WIDTH * SanctuaryLayout.HEIGHT, SanctuaryLayout.tiles().length );
	}

	@Test
	void hasSixDistinctGatesAllMarkedAsExits() {
		Set<Integer> gates = new HashSet<>();
		int[] tiles = SanctuaryLayout.tiles();
		for (int lair = 0; lair < SanctuaryRules.LAIRS; lair++) {
			int cell = SanctuaryLayout.gateCell( lair );
			assertTrue( gates.add( cell ), "gate " + lair + " repeats a cell" );
			assertEquals( Terrain.EXIT, tiles[cell] );
		}
		assertEquals( 6, gates.size() );
	}

	@Test
	void gatesAreTheOnlyExitTiles() {
		int exits = 0;
		for (int t : SanctuaryLayout.tiles()) {
			if (t == Terrain.EXIT) exits++;
		}
		assertEquals( SanctuaryRules.LAIRS, exits );
	}

	@Test
	void entranceIsPassableAndAlone() {
		int[] tiles = SanctuaryLayout.tiles();
		int entrances = 0;
		for (int t : tiles) {
			if (t == Terrain.ENTRANCE) entrances++;
		}

		assertEquals( 1, entrances );
		assertEquals( Terrain.ENTRANCE, tiles[SanctuaryLayout.entranceCell()] );
	}

	@Test
	void everyGateCanBeReachedFromTheEntrance() {
		Set<Integer> reachable = reachableFromEntrance();
		for (int lair = 0; lair < SanctuaryRules.LAIRS; lair++) {
			assertTrue( reachable.contains( SanctuaryLayout.gateCell( lair ) ), "gate " + lair );
		}
	}

	@Test
	void gatesAreNotTheEntrance() {
		for (int lair = 0; lair < SanctuaryRules.LAIRS; lair++) {
			assertNotEquals( SanctuaryLayout.entranceCell(), SanctuaryLayout.gateCell( lair ) );
		}
	}

	@Test
	void outerRingHoldsNoOpenGround() {
		int[] tiles = SanctuaryLayout.tiles();
		int w = SanctuaryLayout.WIDTH, h = SanctuaryLayout.HEIGHT;
		for (int x = 0; x < w; x++) {
			assertEquals( Terrain.WALL, tiles[x] );
			assertEquals( Terrain.WALL, tiles[(h - 1) * w + x] );
		}
	}

	@Test
	void arrivalCellIsOpenGroundDirectlyAboveTheEntrance() {
		int cell = SanctuaryLayout.arrivalCell();

		assertEquals( Terrain.EMPTY, SanctuaryLayout.tiles()[cell] );
		assertEquals( SanctuaryLayout.entranceCell() - SanctuaryLayout.WIDTH, cell );
	}

	@Test
	void hubIsATallNaveThatFitsAPhone() {
		assertTrue( SanctuaryLayout.WIDTH >= 9 && SanctuaryLayout.WIDTH <= 11, "width " + SanctuaryLayout.WIDTH );
		assertTrue( SanctuaryLayout.HEIGHT >= 20 && SanctuaryLayout.HEIGHT <= 24, "height " + SanctuaryLayout.HEIGHT );
	}

	@Test
	void entranceIsAtTheBottomCentreInsideTheBorder() {
		int w = SanctuaryLayout.WIDTH;
		int entrance = SanctuaryLayout.entranceCell();

		assertEquals( w / 2, entrance % w );
		assertEquals( SanctuaryLayout.HEIGHT - 2, entrance / w );
		//the arrival cell is the lowest open ground of the nave
		assertEquals( SanctuaryLayout.HEIGHT - 3, SanctuaryLayout.arrivalCell() / w );
	}

	@Test
	void gatesSitInTheSideWallsInPairsAtRisingHeights() {
		int w = SanctuaryLayout.WIDTH;
		int[] tiles = SanctuaryLayout.tiles();
		for (int lair = 0; lair < SanctuaryRules.LAIRS; lair++) {
			int cell = SanctuaryLayout.gateCell( lair );
			int x = cell % w, y = cell / w;
			boolean left = lair % 2 == 0;
			//a niche one step inside the border (never on it), walled behind
			assertEquals( left ? 1 : w - 2, x, "gate " + lair + " side" );
			assertEquals( Terrain.WALL, tiles[y * w + ( left ? 0 : w - 1 )] );
			//the pair shares a height, and each pair is higher than the last
			int partner = SanctuaryLayout.gateCell( lair ^ 1 );
			assertEquals( y, partner / w, "pair " + lair );
			if (lair >= 2) assertTrue( y < SanctuaryLayout.gateCell( lair - 2 ) / w, "gate " + lair + " rises" );
			//walls above and below the niche
			assertEquals( Terrain.WALL, tiles[cell - w] );
			assertEquals( Terrain.WALL, tiles[cell + w] );
		}
	}

	@Test
	void clerkStandsAtTheTopCentreAboveEveryGate() {
		int w = SanctuaryLayout.WIDTH;
		int clerk = SanctuaryLayout.clerkCell();

		assertEquals( w / 2, clerk % w );
		for (int lair = 0; lair < SanctuaryRules.LAIRS; lair++) {
			assertTrue( clerk / w < SanctuaryLayout.gateCell( lair ) / w );
		}
	}

	@Test
	void everyGateAndTheClerkCanBeReachedFromTheArrivalCell() {
		int[] tiles = SanctuaryLayout.tiles();
		int w = SanctuaryLayout.WIDTH;
		Set<Integer> seen = new HashSet<>();
		ArrayDeque<Integer> queue = new ArrayDeque<>();
		queue.add( SanctuaryLayout.arrivalCell() );
		seen.add( SanctuaryLayout.arrivalCell() );
		int[] steps = { 1, -1, w, -w };
		while (!queue.isEmpty()) {
			int cell = queue.poll();
			for (int step : steps) {
				int next = cell + step;
				if (next < 0 || next >= tiles.length || seen.contains( next ) || !walkable( tiles[next] )) continue;
				if (Math.abs( step ) == 1 && next / w != cell / w) continue;
				seen.add( next );
				queue.add( next );
			}
		}
		for (int lair = 0; lair < SanctuaryRules.LAIRS; lair++) {
			assertTrue( seen.contains( SanctuaryLayout.gateCell( lair ) ), "gate " + lair );
		}
		assertTrue( seen.contains( SanctuaryLayout.clerkCell() ) );
		assertTrue( seen.contains( SanctuaryLayout.entranceCell() ) );
	}

	@Test
	void aSavedHubOfAnotherSizeIsRecognisedAsOld() {
		assertTrue( SanctuaryLayout.hasCurrentSize( SanctuaryLayout.WIDTH, SanctuaryLayout.HEIGHT ) );
		assertFalse( SanctuaryLayout.hasCurrentSize( 25, 13 ) );
	}

	@Test
	void clerkStandsOnOpenGroundReachableFromTheEntrance() {
		int cell = SanctuaryLayout.clerkCell();

		assertEquals( Terrain.EMPTY, SanctuaryLayout.tiles()[cell] );
		assertTrue( reachableFromEntrance().contains( cell ) );
	}

	private static final int W = SanctuaryLayout.lairWidth( 0 );

	private static int cell( int x, int y ) {
		return y * W + x;
	}

	private static int h( int lair ) {
		return SanctuaryLayout.lairHeight( lair );
	}

	//Cells the hero can walk to from the lair's entrance; a locked door counts as a wall unless doorOpen.
	private static Set<Integer> lairReachable( int lair, boolean doorOpen ) {
		int[] tiles = SanctuaryLayout.lairTiles( lair );
		Set<Integer> seen = new HashSet<>();
		ArrayDeque<Integer> queue = new ArrayDeque<>();
		queue.add( SanctuaryLayout.lairEntranceCell( lair ) );
		seen.add( SanctuaryLayout.lairEntranceCell( lair ) );
		int[] steps = { 1, -1, W, -W };
		while (!queue.isEmpty()) {
			int cell = queue.poll();
			for (int step : steps) {
				int next = cell + step;
				if (next < 0 || next >= tiles.length || seen.contains( next )) continue;
				boolean open = walkable( tiles[next] ) || ( doorOpen && tiles[next] == Terrain.LOCKED_DOOR );
				if (!open) continue;
				if (Math.abs( step ) == 1 && next / W != cell / W) continue;
				seen.add( next );
				queue.add( next );
			}
		}
		return seen;
	}

	@Test
	void everyLairHasOneEntranceAndNoOtherTransition() {
		for (int lair = 0; lair < SanctuaryRules.LAIRS; lair++) {
			int entrances = 0;
			for (int t : SanctuaryLayout.lairTiles( lair )) {
				if (t == Terrain.ENTRANCE) entrances++;
				assertNotEquals( Terrain.EXIT, t );
			}
			assertEquals( 1, entrances );
			assertEquals( Terrain.ENTRANCE, SanctuaryLayout.lairTiles( lair )[SanctuaryLayout.lairEntranceCell( lair )] );
			assertEquals( SanctuaryLayout.lairWidth( lair ) * h( lair ), SanctuaryLayout.lairTiles( lair ).length );
		}
	}

	@Test
	void onlyTheQuarryGrows() {
		assertEquals( 15, SanctuaryLayout.lairWidth( 0 ) );
		assertEquals( 24, SanctuaryLayout.lairHeight( 0 ) );
		for (int lair = 1; lair < SanctuaryRules.LAIRS; lair++) {
			assertEquals( 15, SanctuaryLayout.lairWidth( lair ) );
			assertEquals( 16, SanctuaryLayout.lairHeight( lair ) );
		}
	}

	@Test
	void beastAndDescendantsStandOnDistinctReachableOpenGround() {
		for (int lair = 0; lair < SanctuaryRules.LAIRS; lair++) {
			Set<Integer> cells = new HashSet<>();
			cells.add( SanctuaryLayout.beastCell( lair ) );
			for (int cell : SanctuaryLayout.descendantCells( lair )) {
				assertTrue( cells.add( cell ), "cell repeats in lair " + lair );
			}
			assertEquals( lair == 0 ? 3 : 4, cells.size() );
			Set<Integer> reachable = lairReachable( lair, true );
			for (int cell : cells) {
				assertEquals( Terrain.EMPTY, SanctuaryLayout.lairTiles( lair )[cell] );
				assertTrue( reachable.contains( cell ) );
			}
			assertNotEquals( SanctuaryLayout.lairEntranceCell( lair ), SanctuaryLayout.beastCell( lair ) );
		}
	}

	@Test
	void thePortalFindsASiteNextToTheBeast() {
		for (int lair = 0; lair < SanctuaryRules.LAIRS; lair++) {
			int[] tiles = SanctuaryLayout.lairTiles( lair );
			int w = SanctuaryLayout.lairWidth( lair );
			boolean[] wall = new boolean[tiles.length];
			boolean[] open = new boolean[tiles.length];
			for (int i = 0; i < tiles.length; i++) {
				wall[i] = tiles[i] == Terrain.WALL;
				open[i] = walkable( tiles[i] );
			}

			int site = PortalSite.choose( wall, open, new boolean[tiles.length], w, SanctuaryLayout.beastCell( lair ) );

			assertTrue( site >= 0 );
			assertTrue( wall[site] && wall[site + 1] );
			assertTrue( open[site + w] );
		}
	}

	private static void assertNoTransitionOnBorder( int[] tiles, int w, int h ) {
		for (int y = 0; y < h; y++) {
			for (int x = 0; x < w; x++) {
				if (x != 0 && y != 0 && x != w - 1 && y != h - 1) continue;
				int t = tiles[y * w + x];
				assertTrue( t != Terrain.ENTRANCE && t != Terrain.EXIT, "transition on the border at " + x + "," + y );
			}
		}
	}

	@Test
	void noTransitionSitsOnTheMapBorder() {
		assertNoTransitionOnBorder( SanctuaryLayout.tiles(), SanctuaryLayout.WIDTH, SanctuaryLayout.HEIGHT );
		for (int lair = 0; lair < SanctuaryRules.LAIRS; lair++) {
			assertNoTransitionOnBorder( SanctuaryLayout.lairTiles( lair ), SanctuaryLayout.lairWidth( lair ), h( lair ) );
		}
	}

	@Test
	void otherLairsKeepTheSharedTemplate() {
		for (int lair = 2; lair < SanctuaryRules.LAIRS; lair++) {
			assertArrayEquals( SanctuaryLayout.lairTiles( 1 ), SanctuaryLayout.lairTiles( lair ) );
			assertEquals( SanctuaryLayout.beastCell( 1 ), SanctuaryLayout.beastCell( lair ) );
		}
		for (int lair = 1; lair < SanctuaryRules.LAIRS; lair++) {
			for (int t : SanctuaryLayout.lairTiles( lair )) {
				assertNotEquals( Terrain.DOOR, t );
				assertNotEquals( Terrain.LOCKED_DOOR, t );
			}
			assertEquals( -1, SanctuaryLayout.lockedDoorCell( lair ) );
		}
	}

	@Test
	void quarryIsTwoRoomsJoinedByOneLockedDoor() {
		int locked = 0;
		for (int t : SanctuaryLayout.lairTiles( 0 )) {
			assertNotEquals( Terrain.DOOR, t );
			if (t == Terrain.LOCKED_DOOR) locked++;
		}
		assertEquals( 1, locked );
		assertEquals( cell( 7, 14 ), SanctuaryLayout.lockedDoorCell( 0 ) );
		assertEquals( Terrain.LOCKED_DOOR, SanctuaryLayout.lairTiles( 0 )[SanctuaryLayout.lockedDoorCell( 0 )] );
		Set<Integer> closed = lairReachable( 0, false );
		Set<Integer> open = lairReachable( 0, true );
		assertFalse( closed.contains( SanctuaryLayout.beastCell( 0 ) ) );
		for (int cell : SanctuaryLayout.descendantCells( 0 )) assertTrue( closed.contains( cell ) );
		assertTrue( open.contains( SanctuaryLayout.beastCell( 0 ) ) );
	}

	@Test
	void quarryPillarsAreFourTwoByTwoBlocksWithFreeRings() {
		int[] tiles = SanctuaryLayout.lairTiles( 0 );
		int statues = 0;
		int blocks = 0;
		for (int i = 0; i < tiles.length; i++) {
			if (tiles[i] != Terrain.STATUE) continue;
			statues++;
			int x = i % W, y = i / W;
			if (tiles[cell( x - 1, y )] == Terrain.STATUE || tiles[cell( x, y - 1 )] == Terrain.STATUE) continue;
			blocks++;
			assertEquals( Terrain.STATUE, tiles[cell( x + 1, y )] );
			assertEquals( Terrain.STATUE, tiles[cell( x, y + 1 )] );
			assertEquals( Terrain.STATUE, tiles[cell( x + 1, y + 1 )] );
			for (int rx = x - 1; rx <= x + 2; rx++) {
				for (int ry = y - 1; ry <= y + 2; ry++) {
					if (rx >= x && rx <= x + 1 && ry >= y && ry <= y + 1) continue;
					assertEquals( Terrain.EMPTY, tiles[cell( rx, ry )], "ring of the pillar at " + x + "," + y );
				}
			}
		}
		assertEquals( 4, blocks );
		assertEquals( 16, statues );
	}

	@Test
	void everyDiagonalFromTheBeastEndsInAPillar() {
		int[] tiles = SanctuaryLayout.lairTiles( 0 );
		int beast = SanctuaryLayout.beastCell( 0 );
		for (int dx = -1; dx <= 1; dx += 2) {
			for (int dy = -1; dy <= 1; dy += 2) {
				int x = beast % W, y = beast / W, steps = 0;
				do {
					x += dx;
					y += dy;
					steps++;
				} while (tiles[cell( x, y )] == Terrain.EMPTY);
				assertEquals( Terrain.STATUE, tiles[cell( x, y )], "diagonal " + dx + "," + dy );
				assertEquals( 3, steps );
			}
		}
	}

	@Test
	void theDoorColumnIsWalledOff() {
		int[] tiles = SanctuaryLayout.lairTiles( 0 );
		int door = SanctuaryLayout.lockedDoorCell( 0 );
		assertEquals( Terrain.WALL, tiles[door - 2 * W] );
		assertEquals( Terrain.EMPTY, tiles[door - W] );
	}

	@Test
	void beetleRoomCornersAreCut() {
		int[] tiles = SanctuaryLayout.lairTiles( 0 );
		int[][] corners = { { 1, 1 }, { 13, 1 }, { 1, 13 }, { 13, 13 }, { 1, 15 }, { 13, 15 }, { 1, 21 }, { 13, 21 } };
		for (int[] c : corners) {
			assertEquals( Terrain.WALL, tiles[cell( c[0], c[1] )], "corner " + c[0] + "," + c[1] );
		}
	}

	@Test
	void aHeroBetweenTheBeetlesIsLinedUpWithBoth() {
		int[] beetles = SanctuaryLayout.descendantCells( 0 );
		int hero = cell( 7, 19 );
		assertEquals( 2, beetles.length );
		for (int beetle : beetles) {
			assertEquals( 3, Math.abs( beetle % W - hero % W ) );
			assertTrue( RamBeetleRules.linedUp( beetle, hero, W ) );
		}
	}

	@Test
	void aDodgedBeetleChargeEndsInTheOuterWall() {
		int[] tiles = SanctuaryLayout.lairTiles( 0 );
		int start = cell( 4, 16 );
		int[] cells = ChargeLineRules.path( start, cell( 7, 19 ), W, h( 0 ), RamBeetleRules.MAX_CHARGE );
		int[] kinds = new int[cells.length];
		for (int i = 0; i < cells.length; i++) {
			kinds[i] = tiles[cells[i]] == Terrain.EMPTY ? MomentumRules.OPEN : MomentumRules.WALL;
		}
		MomentumRules.ChargePlan plan = MomentumRules.planCharge( kinds, RamBeetleRules.MAX_CHARGE );
		assertEquals( MomentumRules.Outcome.WALL, plan.outcome );
		assertEquals( 5, plan.moved );
		assertEquals( cell( 10, 22 ), cells[plan.moved + 1] );
	}

	@Test
	void quarryRespawnCellIsOpenGround() {
		assertEquals( Terrain.EMPTY, SanctuaryLayout.lairTiles( 0 )[SanctuaryLayout.lairEntranceCell( 0 ) - W] );
		assertEquals( cell( 7, 21 ), SanctuaryLayout.lairEntranceCell( 0 ) - W );
		assertEquals( cell( 7, 22 ), SanctuaryLayout.lairEntranceCell( 0 ) );
	}

	@Test
	void theBeastRoomIsEverythingNorthOfTheDoor() {
		assertTrue( SanctuaryLayout.inBeastRoom( 0, SanctuaryLayout.beastCell( 0 ) ) );
		assertTrue( SanctuaryLayout.inBeastRoom( 0, cell( 7, 13 ) ) );
		assertFalse( SanctuaryLayout.inBeastRoom( 0, cell( 7, 15 ) ) );
		assertFalse( SanctuaryLayout.inBeastRoom( 0, SanctuaryLayout.lairEntranceCell( 0 ) ) );
		assertFalse( SanctuaryLayout.inBeastRoom( 1, SanctuaryLayout.beastCell( 1 ) ) );
	}
}
