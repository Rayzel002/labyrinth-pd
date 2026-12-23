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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import com.watabou.utils.PathFinder;

import java.util.HashMap;
import java.util.Map;

//The bone brand's death burst: a branded enemy that dies hurts every enemy next to it. Inert while the
//enemy lives. Separate from Skeleton's own burst. Glue over BoneRules.
public class BoneVerb {

	private static final int NO_TURN = -1;

	//Extra stacks queued for a mob that is about to die (by mob id). Not saved.
	private static final Map<Integer, Integer> pending = new HashMap<>();
	//The turn of the last chain link, and whether a burst is running right now.
	private static int lastChainTurn = NO_TURN;
	private static int bursting = 0;
	private static Level chainLevel = null;

	//Queues n extra stacks for the mob with this id; they count when it dies.
	public static void addPending( int id, int n ) {
		if (n <= 0) return;
		Integer have = pending.get( id );
		pending.put( id, ( have == null ? 0 : have ) + n );
	}

	//Takes (and forgets) the pending stacks of a mob.
	public static int takePending( int id ) {
		Integer have = pending.remove( id );
		return have == null ? 0 : have;
	}

	public static void clearPending() {
		pending.clear();
		lastChainTurn = NO_TURN;
		bursting = 0;
		chainLevel = null;
	}

	//Runs as a mob starts dying (its buffs are still on). A bone-branded enemy bursts on its enemy neighbours,
	//the hero gets the credit. A death caused by a burst is a chain link; only one link happens per turn.
	public static void onMobDeath( Mob mob ) {
		if (mob == null || mob.alignment != Char.Alignment.ENEMY) return;
		Hero hero = Dungeon.hero;
		Level level = Dungeon.level;
		int pendingStacks = takePending( mob.id() );
		Brand brand = mob.buff( Brand.class );
		int bone = brand == null ? 0 : brand.set().stacks( BrandFamily.BONE );
		if (hero == null || level == null || bone + pendingStacks <= 0) return;
		int now = (int)Actor.now();
		if (bursting > 0) {
			//keyed to the level object too: a loaded save builds a new one, so a stale turn never matches
			if (level == chainLevel && !BoneRules.chainAllowed( lastChainTurn, now )) return;
			lastChainTurn = now;
			chainLevel = level;
		}
		int bonus = ActiveContext.cunningBonus();
		int burst = BoneRules.burst( BoneRules.stacks( bone, pendingStacks, bonus ) );
		if (burst <= 0) return;
		if (bonus > 0 && bursting == 0) RiderVerb.cunningCounted( hero, bonus );
		BrandVerb.burstEffect( mob, burst / BoneRules.PER_STACK, false );
		bursting++;
		try {
			int total = 0;
			for (int offset : PathFinder.NEIGHBOURS8) {
				int cell = mob.pos + offset;
				if (cell < 0 || cell >= level.length() || !level.adjacent( mob.pos, cell )) continue;
				Char ch = Actor.findChar( cell );
				if (ch == null || ch == mob || ch.HP <= 0 || !ch.isAlive()) continue;
				if (!BoneRules.hits( ch.alignment == Char.Alignment.ENEMY, ch instanceof Hero )) continue;
				int damage = BoneRules.afterArmour( burst, ch.drRoll(), ch.drRoll() );
				if (damage > 0) {
					ch.damage( damage, hero );
					total += damage;
				}
			}
			GLog.i( Messages.get( BoneVerb.class, "burst", total ) );
		} finally {
			bursting--;
		}
	}
}
