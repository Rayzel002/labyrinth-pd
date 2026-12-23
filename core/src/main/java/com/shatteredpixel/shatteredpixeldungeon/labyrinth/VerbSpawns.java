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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gnoll;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Snake;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.entrance.EntranceRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.exit.ExitRoom;

//Adds the verb monsters (Sewer Lamprey, Ram Beetle) on top of Shattered's own rotation. Called from our own level hooks, so
//Shattered's spawning code is untouched. Mobs added to level.mobs here are registered later by Actor.init.
public class VerbSpawns {

	static final int MIN_HERO_DISTANCE = 8;

	//A floor was just built: Dungeon.level is not set yet, so only the parameter is used.
	public static void onLevelCreated( Level level ) {
		if (Dungeon.branch != 0) return;
		place( level, VerbSpawnRules.lampreysWanted( Dungeon.depth, waterCells( level ) ), level.entrance() );
		placeBeetles( level, VerbSpawnRules.beetlesWanted( Dungeon.depth, floorCells( level ) ), level.entrance() );
		boolean staged = Labyrinth.stagedRun();
		swapSnakes( level, staged );
		if (!addStagedPack( level, staged, level.entrance() )) {
			placeTicks( level, tickPacks( level, staged ), level.entrance() );
		}
	}

	//A stale floor was refilled: top the Lampreys and Beetles back up, away from the hero.
	public static void topUp( Level level, int heroPos ) {
		if (Dungeon.branch != 0) return;
		int wanted = VerbSpawnRules.lampreysWanted( Dungeon.depth, waterCells( level ) );
		int alive = 0;
		for (Mob mob : level.mobs) {
			if (mob instanceof Lamprey && mob.isAlive()) alive++;
		}
		int avoid = heroPos >= 0 ? heroPos : level.entrance();
		place( level, VerbSpawnRules.toAdd( wanted, alive ), avoid );
		int beetles = 0;
		for (Mob mob : level.mobs) {
			if (mob instanceof RamBeetle && mob.isAlive()) beetles++;
		}
		placeBeetles( level, VerbSpawnRules.toAdd( VerbSpawnRules.beetlesWanted( Dungeon.depth, floorCells( level ) ),
				beetles ), avoid );
		//a refill brings a tick for each pack only when the floor has none left
		boolean staged = Labyrinth.stagedRun();
		swapSnakes( level, staged );
		if (count( level, BrandTick.class ) == 0 && !addStagedPack( level, staged, avoid )) {
			placeTicks( level, tickPacks( level, staged ), avoid );
		}
	}

	//On a staged run's first floor no snake may stay: each becomes a rat on the same cell.
	private static void swapSnakes( Level level, boolean staged ) {
		if (VerbSpawnRules.snakesAllowed( Dungeon.depth, staged )) return;
		java.util.ArrayList<Mob> snakes = new java.util.ArrayList<>();
		for (Mob mob : level.mobs) {
			if (mob.getClass() == Snake.class) snakes.add( mob );
		}
		for (Mob snake : snakes) {
			Rat rat = Labyrinth.scaleForCycle( new Rat() );
			rat.pos = snake.pos;
			level.mobs.remove( snake );
			level.mobs.add( rat );
		}
	}

	//The staged floor 4 must show the Brand Tick: when no gnoll pack exists, adds two gnolls and a tick far from
	//the avoided cell. Returns true when it added them.
	private static boolean addStagedPack( Level level, boolean staged, int avoid ) {
		int[] cells = gnollCells( level );
		int packs = VerbSpawnRules.packs( cells, rooms( level, cells ), level.width() ).length;
		if (!VerbSpawnRules.forcePack( Dungeon.depth, staged, packs )) return false;
		boolean[] ok = VerbSpawnRules.both( floor( level ), ordinaryRooms( level ) );
		int first = VerbSpawnRules.pickCell( ok, occupied( level ), avoid, MIN_HERO_DISTANCE, level.width() );
		if (first == -1) return false;
		Gnoll one = Labyrinth.scaleForCycle( new Gnoll() );
		one.pos = first;
		level.mobs.add( one );
		int second = VerbSpawnRules.pickCellNear( ok, occupied( level ), new int[]{ first }, 1, avoid, MIN_HERO_DISTANCE,
				level.width() );
		if (second != -1) {
			Gnoll two = Labyrinth.scaleForCycle( new Gnoll() );
			two.pos = second;
			level.mobs.add( two );
		}
		int tickCell = VerbSpawnRules.pickCellNear( ok, occupied( level ), new int[]{ first }, 3, avoid,
				MIN_HERO_DISTANCE, level.width() );
		if (tickCell != -1) {
			BrandTick tick = Labyrinth.scaleForCycle( new BrandTick() );
			tick.pos = tickCell;
			level.mobs.add( tick );
		}
		return true;
	}

	//Cells in ordinary rooms the hero can walk into freely: not vaults, secret rooms, or the entrance and exit rooms.
	//A level without rooms allows every cell.
	private static boolean[] ordinaryRooms( Level level ) {
		boolean[] ok = new boolean[level.length()];
		if (!( level instanceof RegularLevel )) {
			java.util.Arrays.fill( ok, true );
			return ok;
		}
		for (int cell = 0; cell < ok.length; cell++) {
			Room room = ( (RegularLevel) level ).room( cell );
			ok[cell] = room instanceof StandardRoom && !( room instanceof EntranceRoom ) && !( room instanceof ExitRoom );
		}
		return ok;
	}

	private static boolean[] occupied( Level level ) {
		boolean[] occupied = new boolean[level.length()];
		for (Mob mob : level.mobs) {
			occupied[mob.pos] = true;
		}
		return occupied;
	}

	private static int[] gnollCells( Level level ) {
		int[] cells = new int[level.mobs.size()];
		int n = 0;
		for (Mob mob : level.mobs) {
			if (mob instanceof Gnoll && mob.isAlive()) cells[n++] = mob.pos;
		}
		return java.util.Arrays.copyOf( cells, n );
	}

	private static int[] rooms( Level level, int[] cells ) {
		int[] rooms = new int[cells.length];
		for (int i = 0; i < cells.length; i++) {
			rooms[i] = roomId( level, cells[i] );
		}
		return rooms;
	}

	private static int count( Level level, Class<? extends Mob> type ) {
		int alive = 0;
		for (Mob mob : level.mobs) {
			if (type.isInstance( mob ) && mob.isAlive()) alive++;
		}
		return alive;
	}

	//The packs (2+ gnolls in one room) that get a tick this time; see VerbSpawnRules.tickPacks.
	private static int[][] tickPacks( Level level, boolean staged ) {
		int[] cells = gnollCells( level );
		return VerbSpawnRules.tickPacks( Dungeon.depth, cells, rooms( level, cells ), level.width(), staged );
	}

	//A room's top-left cell number (rooms never overlap, so it is unique); -1 for levels without rooms.
	private static int roomId( Level level, int cell ) {
		if (!( level instanceof RegularLevel )) return -1;
		Room room = ( (RegularLevel) level ).room( cell );
		return room == null ? -1 : room.top * level.width() + room.left;
	}

	//One Brand Tick per pack, asleep within 3 tiles of the pack's gnolls.
	private static void placeTicks( Level level, int[][] packs, int avoid ) {
		boolean[] ok = floor( level );
		for (int[] pack : packs) {
			boolean[] occupied = new boolean[level.length()];
			for (Mob mob : level.mobs) {
				occupied[mob.pos] = true;
			}
			int cell = VerbSpawnRules.pickCellNear( ok, occupied, pack, 3, avoid, MIN_HERO_DISTANCE, level.width() );
			if (cell == -1) continue;
			BrandTick tick = Labyrinth.scaleForCycle( new BrandTick() );
			tick.pos = cell;
			level.mobs.add( tick );
		}
	}

	private static int waterCells( Level level ) {
		int count = 0;
		for (boolean water : level.water) {
			if (water) count++;
		}
		return count;
	}

	//Cells a beetle or tick can start on: walkable, not a trap, chasm or any door.
	private static boolean[] floor( Level level ) {
		boolean[] ok = new boolean[level.length()];
		for (int cell = 0; cell < ok.length; cell++) {
			int terrain = level.map[cell];
			boolean door = terrain == Terrain.DOOR || terrain == Terrain.OPEN_DOOR;
			ok[cell] = level.passable[cell] && !level.avoid[cell] && !level.solid[cell] && !door;
		}
		return ok;
	}

	private static int floorCells( Level level ) {
		int count = 0;
		for (boolean ok : floor( level )) {
			if (ok) count++;
		}
		return count;
	}

	private static void placeBeetles( Level level, int count, int avoid ) {
		boolean[] ok = floor( level );
		for (int i = 0; i < count; i++) {
			boolean[] occupied = new boolean[level.length()];
			for (Mob mob : level.mobs) {
				occupied[mob.pos] = true;
			}
			int cell = VerbSpawnRules.pickCell( ok, occupied, avoid, MIN_HERO_DISTANCE, level.width() );
			if (cell == -1) return;
			RamBeetle beetle = Labyrinth.scaleForCycle( new RamBeetle() );
			beetle.pos = cell;
			level.mobs.add( beetle );
		}
	}

	private static void place( Level level, int count, int avoid ) {
		for (int i = 0; i < count; i++) {
			boolean[] occupied = new boolean[level.length()];
			for (Mob mob : level.mobs) {
				occupied[mob.pos] = true;
			}
			int cell = VerbSpawnRules.pickWaterCell( level.water, level.passable, occupied, avoid, MIN_HERO_DISTANCE,
					level.width() );
			if (cell == -1) return;
			Lamprey lamprey = Labyrinth.scaleForCycle( new Lamprey() );
			lamprey.pos = cell;
			level.mobs.add( lamprey );
		}
	}
}
