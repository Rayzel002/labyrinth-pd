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
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Swarm;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.watabou.utils.Random;

//The essence roll when a mob dies. Called from Labyrinth.beforeMobDeath, so no upstream line.
public class EssenceDrops {

	//Dungeon enemies of a listed class only; the first kill of a source uses the raised chance.
	public static void onMobDeath( Mob mob ) {
		if (mob.alignment != Char.Alignment.ENEMY || Dungeon.depth <= 0 || Dungeon.level == null) return;
		EssenceSource source = EssenceSources.sourceOf( mob.getClass() );
		if (source == null || !EssenceRules.rolls( mob instanceof Swarm, mob.EXP )) return;
		boolean first = Labyrinth.essences.markKilled( source );
		if (Random.Float() < EssenceRules.dropChance( source, first )) {
			dropAt( EssenceRoller.pickVariant( source ), mob.pos );
		}
	}

	//Lays a fresh essence on the floor: a full fade timer.
	static void dropAt( EssenceType type, int cell ) {
		EssenceItem item = new EssenceItem( type,
				EssenceRules.expiresAt( Labyrinth.essences.clock() ) );
		Heap heap = Dungeon.level.drop( item, cell );
		if (Dungeon.level.heroFOV[cell]) PrimerCards.trigger( GuildPrimer.Card.ESSENCE_FLOOR );
		if (heap != null && heap.sprite != null) {
			heap.sprite.drop();
		}
	}
}
