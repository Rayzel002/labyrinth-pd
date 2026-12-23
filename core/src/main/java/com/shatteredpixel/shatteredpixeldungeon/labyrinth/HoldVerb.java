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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Thief;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Door;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Callback;

//Glue for the HOLD verb: seize, drag, let go and throw. The numbers are in HoldRules, HoldLink and
//ThrowRules; nothing here is unit tested, it is checked in play.
public class HoldVerb {

	//The Held buff on this character, or null when nobody holds it.
	public static Held holdOn( Char victim ) {
		return victim == null ? null : victim.buff( Held.class );
	}

	//The character this holder is holding, or null.
	public static Char heldBy( Char holder ) {
		for (Char ch : Actor.chars()) {
			Held held = ch.buff( Held.class );
			if (held != null && held.link().holderId() == holder.id()) return ch;
		}
		return null;
	}

	public static boolean canSeize( Char victim ) {
		return victim != null && victim.isAlive() && HoldRules.canHold( Char.hasProp( victim, Char.Property.BOSS ),
				Char.hasProp( victim, Char.Property.MINIBOSS ), Char.hasProp( victim, Char.Property.IMMOVABLE ) );
	}

	public static boolean canThrow( Char victim ) {
		return HoldRules.canThrow( Char.hasProp( victim, Char.Property.LARGE ),
				Char.hasProp( victim, Char.Property.IMMOVABLE ) );
	}

	//The holder takes hold of the victim. Seizing the one who holds you frees you first; whoever held the
	//victim before loses it. False when the victim cannot be held.
	//origin is the hero active that starts the hold (null for a monster's hold).
	public static boolean seize( Char holder, Char victim, int drain, boolean throwable, EssenceActive origin ) {
		HoldLink link = new HoldLink( holder.id(), drain, throwable && canThrow( victim ) );
		link.setOrigin( origin );
		return seize( holder, victim, link );
	}

	//The hero is rooted while Roots is on them, something holds them, they are constricting something, or bracing.
	public static void refreshRooted( Hero hero ) {
		hero.rooted = HoldRules.heroRooted( hero.buff( Roots.class ) != null, holdOn( hero ) != null )
				|| hero.buff( Brace.class ) != null;
	}

	//Constrict: seize and crush for more each turn. The coil never roots the one who coils; it ends when
	//they step out of reach.
	public static boolean constrict( Char holder, Char victim ) {
		HoldLink link = HoldLink.crush( holder.id() );
		link.setOrigin( EssenceActive.CONSTRICT );
		return seize( holder, victim, link );
	}

	private static boolean seize( Char holder, Char victim, HoldLink link ) {
		if (!canSeize( victim )) return false;
		Held own = holdOn( holder );
		if (own != null && own.link().holderId() == victim.id()) release( holder );
		release( victim );
		Held held = Buff.affect( victim, Held.class );
		if (victim.buff( Held.class ) == null) return false;
		held.setLink( link );
		//the hold is announced here, once, not by every attach of the buff
		if (victim.sprite != null && victim.sprite.visible) {
			victim.sprite.showStatus( CharSprite.WARNING, Messages.titleCase( held.name() ) );
		}
		if (holder == Dungeon.hero) {
			GLog.i( Messages.get( HoldVerb.class, "seized", victim.name() ) );
		}
		return true;
	}

	public static void release( Char victim ) {
		if (holdOn( victim ) != null) Buff.detach( victim, Held.class );
	}

	//Frees whatever this holder holds (it died or was dragged away).
	public static void releaseAllBy( Char holder ) {
		Char held = heldBy( holder );
		if (held != null) release( held );
	}

	//Frees everything the hero holds: a hold does not survive leaving the floor.
	public static void releaseAllHeld() {
		if (Dungeon.hero != null && Dungeon.level != null) releaseAllBy( Dungeon.hero );
	}

	//The hero lets go of what they hold. Costs nothing.
	public static void letGo( Hero hero ) {
		Char held = heldBy( hero );
		if (held == null) return;
		release( held );
		GLog.i( Messages.get( HoldVerb.class, "released", held.name() ) );
	}

	//The holder just stepped from {@code from}: the held one is pulled into that cell, or breaks free if too far.
	public static void onHolderMoved( Char holder, int from ) {
		Char held = heldBy( holder );
		if (held == null || from < 0) return;
		Held buff = holdOn( held );
		if (buff != null && HoldRules.coilBreaks( buff.link().crushing(), holder.pos, held.pos, Dungeon.level.width() )) {
			release( held );
			if (holder == Dungeon.hero) GLog.i( Messages.get( HoldVerb.class, "uncoiled", held.name() ) );
			return;
		}
		int to = HoldRules.dragTo( from, holder.pos, held.pos, Dungeon.level.width() );
		if (to == -1) return;
		if (to == HoldRules.BREAK || Actor.findChar( to ) != null) {
			release( held );
			return;
		}
		slide( held, held.pos, to );
		held.move( to, false );
		//dragging is hard work: the holder loses half a turn and the held one struggles harder
		if (buff != null) buff.link().addBonus( HoldRules.DRAG_BONUS );
		if (holder instanceof Hero) ( (Hero) holder ).spend( HoldRules.DRAG_EXTRA_TURNS );
	}

	private static void slide( Char ch, int from, int to ) {
		CharSprite sprite = ch.sprite;
		if (sprite == null) return;
		if (sprite.isVisible() && sprite.parent != null && ( Dungeon.level.heroFOV[from] || Dungeon.level.heroFOV[to] )) {
			sprite.move( from, to );
		} else {
			sprite.turnTo( from, to );
			sprite.place( to );
		}
	}

	//The hero throws what they hold along the line toward {@code target}, up to maxTiles. False (and nothing
	//happens) when nothing throwable is held or there is no room to throw.
	public static boolean throwHeld( final Hero hero, int target, int maxTiles ) {
		final Char held = heldBy( hero );
		Held buff = holdOn( held );
		if (held == null || buff == null || !buff.link().throwable()) {
			GLog.w( Messages.get( HoldVerb.class, "too_big" ) );
			return false;
		}
		if (target < 0 || target >= Dungeon.level.length() || target == held.pos) {
			GLog.w( Messages.get( HoldVerb.class, "no_line" ) );
			return false;
		}
		final ThrowRules.ThrowPlan plan = planThrow( hero, held, target, maxTiles );
		if (plan.refused()) {
			GLog.w( Messages.get( HoldVerb.class, "no_line" ) );
			return false;
		}
		int cost = ThrowRules.cost( plan.tiles );
		if (!Labyrinth.essences.pool().trySpend( cost )) {
			GLog.w( Messages.get( HoldVerb.class, "throw_short", plan.tiles, cost, Labyrinth.essences.pool().points(),
					ThrowRules.affordableTiles( Labyrinth.essences.pool().points() ) ) );
			return false;
		}
		if (cost > 0) GLog.i( Messages.get( HoldVerb.class, "throw_cost", plan.tiles, cost ) );
		final EssenceActive origin = buff.link().origin();
		final int damage = ThrowRules.damage( plan.tiles, plan.impact, ThrowRules.roll( plan.tiles ) );
		final int start = held.pos;
		final boolean fromDoor = Dungeon.level.map[start] == Terrain.OPEN_DOOR;
		hero.sprite.zap( start );
		if (plan.tiles == 0) {
			landWithRiders( hero, held, start, plan, damage, origin );
		} else {
			Actor.add( new Pushing( held, start, plan.landCell, new Callback() {
				@Override
				public void call() {
					if (held.pos != start || !held.isAlive()) {
						if (held.sprite != null) held.sprite.place( held.pos );
						return;
					}
					if (plan.tiles > 0 && Actor.findChar( plan.landCell ) != null) {
						//something stepped into the landing cell during the flight: stay put
						if (held.sprite != null) held.sprite.place( held.pos );
						release( held );
						return;
					}
					if (fromDoor) Door.leave( start );
					landWithRiders( hero, held, start, plan, damage, origin );
				}
			} ) );
		}
		//The throw is the follow-up to the hold, not an active: no instant guard, no SWIFT. FERAL refunding the
		//hold cost on a throw kill is intended (landWithRiders reopens the context).
		hero.spendAndNext( 1f );
		return true;
	}

	private static ThrowRules.ThrowPlan planThrow( Hero hero, Char held, int target, int maxTiles ) {
		Level level = Dungeon.level;
		Ballistica line = new Ballistica( held.pos, target, Ballistica.WONT_STOP );
		int size = Math.min( line.path.size(), maxTiles + 1 );
		int[] path = new int[size];
		boolean[] solid = new boolean[level.length()];
		boolean[] occupied = new boolean[level.length()];
		for (int i = 0; i < size; i++) {
			int cell = line.path.get( i );
			path[i] = cell;
			solid[cell] = !level.passable[cell] && !level.avoid[cell];
			occupied[cell] = i > 0 && Actor.findChar( cell ) != null;
		}
		return ThrowRules.plan( path, maxTiles, solid, occupied, hero.pos );
	}

	//The landing, with the rider context of the active that began the hold reopened, so a kill by the throw counts.
	private static void landWithRiders( Hero hero, Char held, int start, ThrowRules.ThrowPlan plan, int damage,
			EssenceActive origin ) {
		boolean reopened = ActiveContext.reopenForThrow( origin );
		try {
			land( hero, held, start, plan, damage );
		} finally {
			if (reopened) ActiveContext.close();
		}
	}

	//The flight is over: the held one is freed, lands, takes the damage and meets what is on that cell.
	private static void land( Hero hero, Char held, int start, ThrowRules.ThrowPlan plan, int damage ) {
		Level level = Dungeon.level;
		boolean collided = false;
		release( held );
		held.pos = plan.landCell;
		if (level.pit[held.pos] && !held.flying && held instanceof Mob) {
			GLog.i( Messages.get( HoldVerb.class, "fell", held.name() ) );
			fall( (Mob) held );
			return;
		}
		if (plan.impact == ThrowRules.Impact.CHAR) {
			Char other = Actor.findChar( plan.hitCell );
			if (other != null && other.isAlive()) {
				GLog.i( Messages.get( HoldVerb.class, "collide", held.name(), other.name() ) );
				if (ThrowRules.collisionHurts( other.alignment == Char.Alignment.ALLY )) other.damage( damage, hero );
				if (other.isAlive()) Buff.prolong( other, Paralysis.class, ThrowRules.COLLISION_STUN_TURNS );
				collided = true;
			}
		} else if (plan.impact == ThrowRules.Impact.WALL) {
			GLog.i( Messages.get( HoldVerb.class, "wall", held.name() ) );
		}
		held.damage( damage, hero );
		if (held.isAlive()) {
			if (plan.impact == ThrowRules.Impact.WALL) {
				Buff.prolong( held, Paralysis.class, ThrowRules.WALL_STUN_TURNS );
			} else if (collided) {
				Buff.prolong( held, Paralysis.class, ThrowRules.COLLISION_STUN_TURNS );
			}
			if (level.water[held.pos] && !( held instanceof Lamprey ) && !held.flying) {
				GLog.i( Messages.get( HoldVerb.class, "sank", held.name() ) );
				Buff.prolong( held, Paralysis.class, 1f );
			}
			level.occupyCell( held );
		}
		if (level.heroFOV[start] != level.heroFOV[held.pos]) Dungeon.observe();
	}

	//A mob thrown into a chasm vanishes: no experience, loot or essence. What it carried is dropped where it
	//fell, and it is destroyed with its experience zeroed, because a kill would pay out experience and loot.
	static void fall( Mob mob ) {
		int cell = mob.pos;
		if (mob instanceof Thief && ( (Thief) mob ).item != null) {
			Dungeon.level.drop( ( (Thief) mob ).item, cell ).sprite.drop();
			( (Thief) mob ).item = null;
		}
		if (mob instanceof Mimic && ( (Mimic) mob ).items != null) {
			for (Item item : ( (Mimic) mob ).items) Dungeon.level.drop( item, cell ).sprite.drop();
			( (Mimic) mob ).items = null;
		}
		mob.EXP = 0;
		mob.destroy();
		if (mob.sprite instanceof MobSprite) ( (MobSprite) mob.sprite ).fall();
	}
}
