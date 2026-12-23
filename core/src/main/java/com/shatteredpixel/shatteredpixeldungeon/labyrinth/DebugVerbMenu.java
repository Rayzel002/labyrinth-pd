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
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Crab;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gnoll;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Slime;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Snake;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Swarm;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Reflection;

//The "Spawn monster" tool of the debug menu (debug builds only; DebugMenu checks that before opening anything).
final class DebugVerbMenu {

	private static final Class<? extends Mob>[] MONSTERS = monsters();

	private DebugVerbMenu() {
	}

	@SuppressWarnings( "unchecked" )
	private static Class<? extends Mob>[] monsters() {
		return new Class[]{ Lamprey.class, RamBeetle.class, BrandTick.class, Rat.class, Snake.class, Gnoll.class, Crab.class, Swarm.class, Slime.class };
	}

	static void open() {
		int count = MONSTERS.length + 3;
		String[] labels = new String[count];
		Runnable[] actions = new Runnable[count];
		for (int i = 0; i < MONSTERS.length; i++) {
			final Class<? extends Mob> type = MONSTERS[i];
			labels[i] = Messages.get( type, "name" );
			actions[i] = () -> spawn( type );
		}
		labels[MONSTERS.length] = Messages.get( DebugVerbMenu.class, "brand" );
		actions[MONSTERS.length] = () -> BrandVerb.brand( Dungeon.hero, BrandFamily.GNOLL, BrandRules.MAX_STACKS );
		labels[MONSTERS.length + 1] = Messages.get( DebugVerbMenu.class, "brand_snake" );
		actions[MONSTERS.length + 1] = () -> BrandVerb.brand( Dungeon.hero, BrandFamily.SNAKE, BrandRules.MAX_STACKS );
		labels[MONSTERS.length + 2] = Messages.get( DebugVerbMenu.class, "bone" );
		actions[MONSTERS.length + 2] = DebugVerbMenu::pickBoneTarget;
		DebugPager.show( Messages.get( DebugVerbMenu.class, "title" ), Messages.get( DebugVerbMenu.class, "body" ), labels, actions );
	}

	//Taps an enemy to put 3 bone brands on it (the Prison's bone family can be tried before its essences exist).
	private static void pickBoneTarget() {
		GameScene.selectCell( new CellSelector.Listener() {
			@Override
			public void onSelect( Integer cell ) {
				if (cell == null || cell < 0) return;
				Char target = Actor.findChar( cell );
				if (target == null || !target.isAlive() || target.alignment != Char.Alignment.ENEMY) {
					GLog.w( Messages.get( DebugVerbMenu.class, "bone_none" ) );
					return;
				}
				BrandVerb.brand( target, BrandFamily.BONE, BrandRules.MAX_STACKS );
			}

			@Override
			public String prompt() {
				return Messages.get( DebugVerbMenu.class, "bone_prompt" );
			}
		} );
	}

	//Puts the monster on a free cell beside the hero and wakes it. A Lamprey goes in the nearest free water
	//(or nothing spawns and a message says so); a Ram Beetle starts three tiles away in a straight, clear line.
	private static void spawn( Class<? extends Mob> type ) {
		boolean lamprey = type == Lamprey.class;
		int cell = lamprey ? nearestWater() : type == RamBeetle.class ? freeCellInLine( 3 ) : -1;
		if (cell == -1 && !lamprey) cell = freeCellBesideHero();
		if (cell == -1) {
			GLog.w( Messages.get( DebugVerbMenu.class, lamprey ? "no_water" : "no_room" ) );
			return;
		}
		Mob mob = Reflection.newInstance( type );
		if (mob == null) {
			GLog.w( Messages.get( DebugVerbMenu.class, "failed" ) );
			return;
		}
		mob.pos = cell;
		GameScene.add( mob );
		mob.beckon( Dungeon.hero.pos );
	}

	//The free water cell nearest the hero, or -1 when the floor has none.
	private static int nearestWater() {
		Level level = Dungeon.level;
		int best = -1;
		int bestDistance = Integer.MAX_VALUE;
		for (int cell = 0; cell < level.length(); cell++) {
			if (!level.water[cell] || !DebugMenu.isFree( cell )) continue;
			int distance = level.distance( Dungeon.hero.pos, cell );
			if (distance < bestDistance) {
				best = cell;
				bestDistance = distance;
			}
		}
		return best;
	}

	//A free cell this many steps from the hero in one of the eight directions, with free cells in between; -1 if none.
	private static int freeCellInLine( int steps ) {
		Level level = Dungeon.level;
		int width = level.width();
		for (int offset : PathFinder.NEIGHBOURS8) {
			int cell = Dungeon.hero.pos;
			boolean clear = true;
			for (int i = 0; i < steps && clear; i++) {
				int next = cell + offset;
				boolean wraps = next < 0 || next >= level.length() || Math.abs( next % width - cell % width ) > 1;
				clear = !wraps && DebugMenu.isFree( next );
				cell = next;
			}
			if (clear) return cell;
		}
		return -1;
	}

	//A free neighbour of the hero, or -1.
	private static int freeCellBesideHero() {
		Level level = Dungeon.level;
		for (int offset : PathFinder.NEIGHBOURS8) {
			int near = Dungeon.hero.pos + offset;
			if (near >= 0 && near < level.length() && level.adjacent( Dungeon.hero.pos, near ) && DebugMenu.isFree( near )) {
				return near;
			}
		}
		return -1;
	}
}
