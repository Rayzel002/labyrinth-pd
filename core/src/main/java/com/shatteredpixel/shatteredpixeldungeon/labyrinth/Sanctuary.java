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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

//The glue for the Sanctuary: what happens when a beast dies, when its essence becomes the core, and when
//the character dies before having a core. The rules are in SanctuaryRules and StartState.
class Sanctuary {

	//A sacred beast is dying: both its aspects drop on free cells beside it, and the other lairs close.
	static void onMobDeath( Mob mob ) {
		payExperience( mob );
		openQuarryDoor( mob );
		if (!( mob instanceof SacredBeast ) || Dungeon.level == null
				|| !SanctuaryRules.isSanctuary( Dungeon.depth, Dungeon.branch )) {
			return;
		}
		BeastKind kind = ( (SacredBeast) mob ).kind();
		Level level = Dungeon.level;
		Labyrinth.start.recordKill( kind.lair() );
		int[] cells = SanctuaryRules.dropCells( mob.pos, level.width(), freeCells( level ), 2 );
		EssenceType[] aspects = kind.aspects();
		for (int i = 0; i < aspects.length && i < cells.length; i++) {
			EssenceItem item = new EssenceItem( aspects[i], EssenceRules.NEVER );
			Heap heap = level.drop( item, cells[i] );
			if (heap != null && heap.sprite != null) heap.sprite.drop();
		}
		GLog.p( Messages.get( Sanctuary.class, "beast_falls" ) );
	}

	//The quarry's locked door opens by itself when the last ram beetle dies (Shattered's own seal and unseal
	//pattern: an event sets the terrain). This runs at the start of the beetle's death, so it is not yet gone.
	private static void openQuarryDoor( Mob mob ) {
		Level level = Dungeon.level;
		int lair = SanctuaryRules.lairOf( Dungeon.depth, Dungeon.branch );
		if (level == null || lair != 0) return;
		int door = SanctuaryLayout.lockedDoorCell( lair );
		int others = 0;
		for (Mob other : level.mobs) {
			if (other != mob && other instanceof RamBeetle && other.isAlive()) others++;
		}
		if (!SanctuaryRules.opensQuarryDoor( lair, mob instanceof RamBeetle, others,
				door >= 0 && level.map[door] == Terrain.LOCKED_DOOR )) {
			return;
		}
		Level.set( door, Terrain.DOOR );
		GameScene.updateMap( door );
		Dungeon.observe();
		Sample.INSTANCE.play( Assets.Sounds.UNLOCK );
		GLog.p( Messages.get( Sanctuary.class, "door_opens" ) );
	}

	//Experience in a lair is paid once per character: a rebuilt lair gives none (this runs before the award).
	private static void payExperience( Mob mob ) {
		int lair = SanctuaryRules.lairOf( Dungeon.depth, Dungeon.branch );
		if (lair < 0 || mob.EXP <= 0) return;
		mob.EXP = Labyrinth.start.expFor( lair, mob.EXP );
		if (mob.EXP > 0) Labyrinth.start.recordExpEarned( lair );
	}

	//Cells where an aspect may lie: open ground, no stairs, no heap, nobody standing there.
	private static boolean[] freeCells( Level level ) {
		boolean[] free = new boolean[level.length()];
		for (int i = 0; i < free.length; i++) {
			free[i] = level.passable[i] && !level.avoid[i] && level.heaps.get( i ) == null
					&& level.getTransition( i ) == null
					&& level.map[i] != Terrain.DOOR && level.map[i] != Terrain.OPEN_DOOR;
		}
		for (LevelTransition transition : level.transitions) {
			free[transition.cell()] = false;
		}
		return free;
	}

	//The hero absorbed an aspect as the core (EssenceItem.absorbAsCore, after the essence left the heap at pos):
	//the twin vanishes everywhere on the level, the choice is recorded and the portal to the dungeon opens.
	static void onCoreChosen( EssenceType type, int pos ) {
		Level level = Dungeon.level;
		BeastKind kind = BeastKind.ofAspect( type );
		if (kind == null || level == null || SanctuaryRules.lairOf( Dungeon.depth, Dungeon.branch ) < 0) return;
		removeEverywhere( level, BeastKind.twinOf( type ) );
		Labyrinth.start.recordCore( kind.lair(), type.id() );
		GLog.p( Messages.get( Sanctuary.class, "twin_fades" ) );
		if (Portal.open( level, pos ) || Portal.open( level, Dungeon.hero.pos )) {
			GLog.p( Messages.get( Sanctuary.class, "portal_opens" ) );
		}
		Guide.refresh();
	}

	//Removes every essence of this type from every heap of the level (the heap may have been moved).
	private static void removeEverywhere( Level level, EssenceType type ) {
		if (type == null) return;
		for (Heap heap : new ArrayList<>( level.heaps.valueList() )) {
			for (Item item : new ArrayList<>( heap.items )) {
				if (item instanceof EssenceItem && ( (EssenceItem) item ).type() == type) {
					heap.remove( item );
				}
			}
		}
	}

	//Runs when a death sends the hero home, before the game is saved: with no core the whole Sanctuary resets.
	static void settleDeath() {
		if (SanctuaryRules.isSanctuary( Dungeon.depth, Dungeon.branch ) && SanctuaryRules.resetsOnDeath( Labyrinth.hasCore() )) {
			resetAll();
			GLog.n( Messages.get( Sanctuary.class, "reset" ) );
		}
	}

	//Forgets the hub and every lair so they are built again from the same seed (beasts at full health, every lair
	//open) and clears the kill. A saved level file is overwritten when its level is built again.
	static void resetAll() {
		for (int key : SanctuaryRules.sanctuaryKeys()) {
			Dungeon.generatedLevels.remove( Integer.valueOf( key ) );
		}
		Labyrinth.start.resetSanctuary();
	}
}
