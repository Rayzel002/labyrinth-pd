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
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.SpellSprite;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;

//The active abilities that work in this build. Each costs Soul Power and some turns. Off in
//town. Start one with start(); a targeted one asks the player for a cell first.
public class EssenceActives {

	static final int LATCH_DRAIN = 1;
	static final int DRAG_DRAIN = 1;

	//One instant (0 time) power per whole game turn. Not saved; EssenceHooks.onArrive resets it.
	private static final InstantGuard INSTANT = new InstantGuard();

	//False when an instant power was already used this game turn.
	public static boolean instantAllowed() {
		return INSTANT.allowed( Actor.now() );
	}

	static void resetInstants() {
		INSTANT.reset();
	}

	//The one way an active ends the hero's turn: marks the instant guard, then spends the active's time.
	//A 0 time active still ends with spendAndNext, so the hero acts again at once and input never locks.
	static void finish( Hero hero, EssenceActive active ) {
		finish( hero, active, active.time );
	}

	//As finish, for an active whose time depends on how it went (a charge that missed takes a full turn).
	static void finish( Hero hero, EssenceActive active, float time ) {
		RiderVerb.onFinish( hero, active );
		ActiveContext.close();
		if (ActiveTimes.instant( active )) INSTANT.mark( Actor.now() );
		hero.spendAndNext( time );
		PrimerCards.trigger( GuildPrimer.Card.FIRST_ACTIVE );
	}

	private static void warnUnusable( EssenceActive active ) {
		boolean instantBlocked = ActiveTimes.instant( active ) && !instantAllowed();
		GLog.w( Messages.get( EssenceActives.class, instantBlocked ? "instant_used" : "unavailable" ) );
	}

	//True for the actives this build can run.
	public static boolean implemented( EssenceActive active ) {
		switch (active) {
			case STRIKE:
			case CONSTRICT:
			case BRAND_THROW:
			case BRAND_THROW_WIDE:
			case REND:
			case BRAND_LAYING:
			case PINCER:
			case LATCH:
			case CLAW_RUSH:
			case MOMENTUM_CHARGE:
			case BURROW:
			case SWAP:
			case DRAG:
			case BRACE:
				return true;
			default:
				return false;
		}
	}

	//True while the hero holds something and this active is the follow-up tap: Pincer throws, Latch lets go.
	public static boolean isFollowUp( EssenceActive active ) {
		Char held = Dungeon.hero == null ? null : HoldVerb.heldBy( Dungeon.hero );
		return held != null && HoldRules.releases( originOf( held ), active );
	}

	//The active that started the hero's current hold, or null when unknown.
	private static EssenceActive originOf( Char held ) {
		Held buff = HoldVerb.holdOn( held );
		return buff == null ? null : buff.link().origin();
	}

	//True while the hero holds something and this is a different hold active: it waits for the let go.
	private static boolean blockedByHold( EssenceActive active ) {
		return HoldRules.holdCapable( active ) && Dungeon.hero != null && HoldVerb.heldBy( Dungeon.hero ) != null
				&& !isFollowUp( active );
	}

	//True when the follow-up tap is a let go: Latch and Drag always, Pincer when what it holds is too big to throw.
	public static boolean isLetGo( EssenceActive active ) {
		if (!isFollowUp( active )) return false;
		if (active == EssenceActive.LATCH || active == EssenceActive.DRAG || active == EssenceActive.CONSTRICT) return true;
		Held held = HoldVerb.holdOn( HoldVerb.heldBy( Dungeon.hero ) );
		return held == null || !held.link().throwable();
	}

	//True when the hero could use this active right now. A follow-up tap costs nothing.
	public static boolean usable( EssenceActive active ) {
		Hero hero = Dungeon.hero;
		return implemented( active ) && hero != null && !blockedByHold( active ) && hero.ready && hero.isAlive() && Dungeon.depth > 0
				&& ( !ActiveTimes.instant( active ) || instantAllowed() )
				&& ( isFollowUp( active ) || Labyrinth.essences.pool().points() >= active.cost );
	}

	//Runs a self active at once, or asks for a cell for a targeted one.
	public static void start( final int slotIndex, final EssenceActive active ) {
		if (!usable( active )) {
			warnUnusable( active );
			return;
		}
		if (active.target == EssenceActive.Target.SELF) {
			use( slotIndex, active, -1 );
			return;
		}
		final boolean followUp = isFollowUp( active );
		if (isLetGo( active )) {
			HoldVerb.letGo( Dungeon.hero );
			return;
		}
		final String prompt = followUp ? "prompt_throw" : active == EssenceActive.MOMENTUM_CHARGE || active == EssenceActive.STRIKE ? "prompt_charge"
				: active == EssenceActive.BURROW ? "prompt_burrow"
				: "prompt_" + active.target.name().toLowerCase( java.util.Locale.ENGLISH );
		GameScene.selectCell( new CellSelector.Listener() {
			@Override
			public void onSelect( Integer cell ) {
				if (cell == null || cell < 0) return;
				if (followUp && isFollowUp( active )) {
					Char heldNow = HoldVerb.heldBy( Dungeon.hero );
					int tiles = ThrowRules.reach( heldNow == null ? 1 : Dungeon.level.distance( heldNow.pos, cell ) );
					HoldVerb.throwHeld( Dungeon.hero, cell, tiles );
				} else {
					use( slotIndex, active, cell );
				}
			}

			@Override
			public String prompt() {
				return Messages.get( EssenceActives.class, prompt );
			}
		} );
	}

	//Checks the target, spends the cost and runs the active. Does nothing when it cannot run.
	static void use( int slotIndex, EssenceActive active, int cell ) {
		EssenceSlot slot = Labyrinth.essences.slot( slotIndex );
		ActiveContext.arm( slot );
		Hero hero = Dungeon.hero;
		if (!usable( active )) {
			warnUnusable( active );
			return;
		}
		if (active == EssenceActive.MOMENTUM_CHARGE) {
			MomentumVerb.charge( hero, cell, active.cost );
			return;
		}
		if (active == EssenceActive.STRIKE) {
			SnakeVerb.strike( hero, cell, active.cost );
			return;
		}
		if (active == EssenceActive.BURROW) {
			RatVerb.burrow( hero, cell, active.cost );
			return;
		}
		if (active == EssenceActive.BRACE) {
			if (!Labyrinth.essences.pool().trySpend( active.cost )) return;
			ActiveContext.open( slot, active );
			Brace.start( hero, slotIndex == 0 );
			finish( hero, active );
			return;
		}
		Char enemy = null;
		if (active.target != EssenceActive.Target.SELF) {
			enemy = validTarget( hero, active, cell );
			if (enemy == null) {
				GLog.w( Messages.get( EssenceActives.class, "no_target" ) );
				return;
			}
		}
		if (active == EssenceActive.SWAP) {
			RatVerb.swap( hero, enemy, active.cost );
			return;
		}
		boolean seizing = active == EssenceActive.CONSTRICT || active == EssenceActive.PINCER || active == EssenceActive.LATCH || active == EssenceActive.DRAG;
		if (seizing && !HoldVerb.canSeize( enemy )) {
			GLog.w( Messages.get( HoldVerb.class, "too_big" ) );
			return;
		}
		if (!Labyrinth.essences.pool().trySpend( active.cost )) return;
		//read before the touch: a venom brand must not turn a rake into a detonation
		BrandRules.RendMode rendMode = active == EssenceActive.REND ? BrandRules.rendMode( BrandVerb.stackTotal( enemy ) ) : null;
		ActiveContext.open( slot, active );
		RiderVerb.touch( hero, enemy, active );
		switch (active) {
			case BRAND_THROW:
				BrandVerb.brandThrow( hero, enemy, 2 );
				finish( hero, active );
				break;
			case BRAND_THROW_WIDE:
				BrandVerb.brandThrow( hero, enemy, 3 );
				finish( hero, active );
				break;
			case REND:
				if (rendMode == BrandRules.RendMode.RAKE) {
					BrandVerb.rake( hero, enemy );
				} else {
					BrandVerb.rend( hero, enemy );
					finish( hero, active );
				}
				break;
			case BRAND_LAYING:
				BrandVerb.startLaying( enemy, BrandVerb.LAY_TURNS );
				BrandVerb.layingCast( hero, enemy );
				finish( hero, active );
				break;
			case CONSTRICT:
				SnakeVerb.constrict( hero, enemy );
				break;
			case PINCER:
				seize( hero, enemy, active, 0, true );
				break;
			case LATCH:
				seize( hero, enemy, active, LATCH_DRAIN, false );
				break;
			case DRAG:
				seize( hero, enemy, active, DRAG_DRAIN, false );
				break;
			default:
				MomentumVerb.clawRush( hero, enemy );
				break;
		}
		ActiveContext.closeIfIdle( hero );
	}

	//A living enemy the hero can see, inside the active's range (adjacent for melee actives).
	private static Char validTarget( Hero hero, EssenceActive active, int cell ) {
		Level level = Dungeon.level;
		if (cell < 0 || cell >= level.length() || !level.heroFOV[cell]) return null;
		Char enemy = Actor.findChar( cell );
		if (enemy == null || !enemy.isAlive() || enemy.alignment != Char.Alignment.ENEMY) return null;
		if (level.distance( hero.pos, cell ) > active.range) return null;
		if (active.target == EssenceActive.Target.ADJACENT && !level.adjacent( hero.pos, cell )) return null;
		//Tracker's mind vision widens heroFOV, so brand shots also need a clear line
		boolean shot = active == EssenceActive.BRAND_THROW || active == EssenceActive.BRAND_THROW_WIDE;
		if (shot && new Ballistica( hero.pos, cell, Ballistica.PROJECTILE ).collisionPos != cell) return null;
		//laying is MAGIC: it flies over creatures, only walls stop it
		if (active == EssenceActive.BRAND_LAYING && !SoulBolt.inSight( hero, cell, active.range )) return null;
		return enemy;
	}

	//Takes hold of the enemy: no hit, and the active's own time.
	private static void seize( final Hero hero, final Char enemy, final EssenceActive active, final int drain,
			final boolean throwable ) {
		hero.busy();
		hero.sprite.attack( enemy.pos, new Callback() {
			@Override
			public void call() {
				AttackIndicator.target( enemy );
				HoldVerb.seize( hero, enemy, drain, throwable, active );
				Invisibility.dispel();
				finish( hero, active );
			}
		} );
	}
}
