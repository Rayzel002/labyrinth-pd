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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Callback;

//Glue for the Rat essences: Gnawing (passive), Burrow and Swap (actives). Drag is a plain HoldVerb seize,
//started from EssenceActives. The numbers are in GnawRules, BurrowRules and SwapRules; nothing here is unit
//tested, it is checked in play.
public class RatVerb {

	//Hero.attackProc, through EssenceHooks: Gnawing adds damage to a melee hit on the enemy hit last turn.
	public static int onHeroHit( Hero hero, Char enemy, int damage ) {
		if (enemy == null || Dungeon.depth <= 0 || !Labyrinth.essences.hasPassive( EssencePassive.GNAWING )
				|| hero.belongings.attackingWeapon() instanceof MissileWeapon) {
			return damage;
		}
		boolean albino = Labyrinth.essences.has( EssenceType.RAT_ALBINO );
		int bonus = Buff.affect( hero, Gnawing.class ).hit( enemy.id(), ActionTime.scaled( hero, hero.attackDelay() ), albino );
		return damage + bonus;
	}

	//Burrow: tunnel through the wall tile next to the hero. The wall stays; the hero comes out behind it.
	public static void burrow( final Hero hero, int wall, int cost ) {
		Level level = Dungeon.level;
		if (hero.rooted) {
			GLog.w( Messages.get( RatVerb.class, "rooted" ) );
			return;
		}
		final int exit = BurrowRules.exit( hero.pos, wall, level.width(), level.map );
		if (exit < 0) {
			GLog.w( Messages.get( RatVerb.class, "no_wall" ) );
			return;
		}
		if (Actor.findChar( exit ) != null) {
			GLog.w( Messages.get( RatVerb.class, "blocked" ) );
			return;
		}
		if (sealed( level, exit ) || sealed( level, hero.pos )) {
			GLog.w( Messages.get( RatVerb.class, "sealed" ) );
			return;
		}
		if (!Labyrinth.essences.pool().trySpend( cost )) return;
		ActiveContext.openArmed( EssenceActive.BURROW );
		hero.busy();
		hero.sprite.jump( hero.pos, exit, 0f, 0.1f, new Callback() {
			@Override
			public void call() {
				hero.move( exit );
				Dungeon.observe();
				GameScene.updateFog();
				Invisibility.dispel();
				EssenceActives.finish( hero, EssenceActive.BURROW );
			}
		} );
	}

	//True for a sealed boss fight or a vault whose door is still locked: burrowing in or out is refused.
	static boolean sealed( Level level, int cell ) {
		if (level.locked) return true;
		if (!( level instanceof RegularLevel )) return false;
		Room room = ( (RegularLevel) level ).room( cell );
		return room != null && BurrowRules.sealedRoom( level.map, level.width(), room.left, room.top, room.right,
				room.bottom );
	}

	//True when the hero would land on a pit, trap or other avoided cell (a flying hero is fine).
	private static boolean landingHazard( Hero hero, int cell ) {
		Level level = Dungeon.level;
		if (hero.flying) return false;
		Trap trap = level.traps.get( cell );
		return level.pit[cell] || level.avoid[cell] || (trap != null && trap.active);
	}

	//Swap: trade places with a visible enemy up to 2 tiles away; the enemy loses a turn.
	public static void swap( Hero hero, Char enemy, int cost ) {
		Level level = Dungeon.level;
		boolean sight = new Ballistica( hero.pos, enemy.pos, Ballistica.PROJECTILE ).collisionPos == enemy.pos;
		boolean heroStuck = hero.rooted || hero.paralysed > 0 || hero.buff( Vertigo.class ) != null
				|| HoldVerb.holdOn( hero ) != null;
		boolean targetStuck = enemy.paralysed > 0 || enemy.rooted || enemy.buff( Vertigo.class ) != null
				|| HoldVerb.holdOn( enemy ) != null;
		SwapRules.Result result = SwapRules.check( level.distance( hero.pos, enemy.pos ), sight,
				enemy.alignment == Char.Alignment.ENEMY, Char.hasProp( enemy, Char.Property.BOSS ),
				Char.hasProp( enemy, Char.Property.MINIBOSS ), Char.hasProp( enemy, Char.Property.IMMOVABLE ), heroStuck,
				targetStuck, landingHazard( hero, enemy.pos ),
				Char.hasProp( enemy, Char.Property.LARGE ) && !level.openSpace[hero.pos] );
		if (result != SwapRules.Result.OK) {
			GLog.w( Messages.get( RatVerb.class, "swap_" + result.name().toLowerCase( java.util.Locale.ENGLISH ) ) );
			return;
		}
		if (!Labyrinth.essences.pool().trySpend( cost )) return;
		ActiveContext.openArmed( EssenceActive.SWAP );
		RiderVerb.touch( hero, enemy, EssenceActive.SWAP );
		int oldPos = hero.pos;
		int newPos = enemy.pos;
		//the characters are never on one cell when occupyCell runs, so park the enemy on the hero's old cell first
		enemy.pos = oldPos;
		hero.sprite.move( oldPos, newPos );
		hero.move( newPos );
		enemy.pos = newPos;
		enemy.sprite.move( newPos, oldPos );
		enemy.move( oldPos );
		Actor.delayChar( enemy, SwapRules.TARGET_DELAY / enemy.speed() );
		GLog.i( Messages.get( RatVerb.class, "swapped", enemy.name() ) );
		Invisibility.dispel();
		Dungeon.observe();
		GameScene.updateFog();
		EssenceActives.finish( hero, EssenceActive.SWAP );
	}
}
