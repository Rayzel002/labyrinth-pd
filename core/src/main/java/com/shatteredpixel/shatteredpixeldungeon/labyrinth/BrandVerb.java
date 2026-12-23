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
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gnoll;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

//The Brand verb: put brands on a character and cash them in. Glue over BrandRules and BrandSet.
public class BrandVerb {

	static final int LAY_TURNS = 6;

	//Puts n stacks of a family on the target (capped at 3) and refreshes that family's timer.
	public static void brand( Char target, BrandFamily family, int n ) {
		if (target == null || !target.isAlive() || n <= 0) return;
		//bones are for enemies only: they would burst on the hero's own side
		if (family == BrandFamily.BONE && ( target instanceof Hero || target.alignment != Char.Alignment.ENEMY )) return;
		Brand brand = Buff.affect( target, Brand.class );
		int before = brand.set().stacks( family );
		brand.set().add( family, n );
		int gained = brand.set().stacks( family ) - before;
		if (gained > 0 && target.sprite != null && target.sprite.visible) {
			target.sprite.showStatus( CharSprite.WARNING, "+" + gained );
		}
		if (target instanceof Hero) GLog.w( Messages.get( BrandVerb.class, "branded" ) );
	}

	//Cashes in every brand on the target for damage. Returns the damage dealt (0 when nothing was branded).
	//extraStacks is the CUNNING rider's bonus: every family present counts that many more stacks.
	public static int detonate( Hero hero, Char target, int extraStacks ) {
		Brand brand = target == null ? null : target.buff( Brand.class );
		if (brand == null) return 0;
		//bone brands stay: they are inert while the enemy lives
		int[] cleared = brand.set().clearExcept( BrandFamily.BONE );
		if (brand.set().total() == 0) {
			brand.detach();
		} else {
			brand.set().startLaying( 0 );
		}
		if (extraStacks > 0) {
			cleared = RiderRules.cunningStacks( cleared, extraStacks );
			RiderVerb.cunningCounted( hero, extraStacks );
		}
		int damage = 0;
		int poison = 0;
		int bleed = BrandRules.combo( cleared );
		boolean cripple = false;
		for (BrandFamily family : BrandFamily.values()) {
			int stacks = cleared[family.ordinal()];
			damage += BrandRules.detonateDamage( family, stacks );
			poison += BrandRules.poisonTurns( family, stacks );
			if (BrandRules.bleeds( family, stacks )) bleed += BrandRules.SNAKE_BLEED;
			cripple |= BrandRules.cripples( family, stacks );
		}
		if (damage <= 0 && poison <= 0 && bleed <= 0) {
			GLog.i( Messages.get( BrandVerb.class, "no_brands" ) );
			return 0;
		}
		boolean finisher = Labyrinth.essences.hasPassive( EssencePassive.FINISHER );
		damage = BrandRules.finisher( damage, target.HP, target.HT, finisher );
		burstEffect( target, total( cleared ), false );
		GLog.i( damage > 0 ? Messages.get( BrandVerb.class, "detonated", damage )
				: Messages.get( BrandVerb.class, "detonated_dot" ) );
		if (damage > 0) target.damage( damage, hero );
		if (target.isAlive() && poison > 0) Buff.affect( target, Poison.class ).set( poison );
		if (target.isAlive() && bleed > 0) Buff.affect( target, Bleeding.class ).set( bleed );
		if (cripple && target.isAlive()) Buff.prolong( target, Cripple.class, BrandRules.CRIPPLE_TURNS );
		return damage;
	}

	//Snake brands hurt their carrier every turn by themselves. False when the venom killed it (the brand is
	//gone with it, so Brand.act must not spend). Monsters die to the hero's venom, so the kill is credited to them.
	static boolean venomTick( Char target, Brand brand ) {
		int damage = BrandRules.venomPerTurn( brand.set().stacks( BrandFamily.SNAKE ) );
		//monsters immune to poison (golems, statues, undead...) shrug venom off too
		if (damage <= 0 || target == null || !target.isAlive() || target.isImmune( Poison.class )) return true;
		//Char.damage shows the number itself
		target.damage( damage, target instanceof Hero ? brand : Dungeon.hero );
		return target.isAlive();
	}

	//A gnoll hits a branded hero: extra damage per gnoll brand, then those brands clear.
	public static int onHeroHurt( Hero hero, Char enemy, int damage ) {
		//only melee: a Trickster's dart reaches here too
		if (enemy == null || !Dungeon.level.adjacent( enemy.pos, hero.pos )) return damage;
		if (enemy.isAlive() && Labyrinth.essences.hasPassive( EssencePassive.TICK_BITTEN )) {
			brand( enemy, BrandFamily.GNOLL, 1 );
		}
		if (!( enemy instanceof Gnoll )) return damage;
		Brand brand = hero.buff( Brand.class );
		int stacks = brand == null ? 0 : brand.set().stacks( BrandFamily.GNOLL );
		if (stacks <= 0) return damage;
		brand.set().clear( BrandFamily.GNOLL );
		if (brand.set().total() == 0 && !brand.set().laying()) brand.detach();
		burstEffect( hero, stacks, true );
		if (BrandRules.cripples( BrandFamily.GNOLL, stacks )) Buff.prolong( hero, Cripple.class, BrandRules.CRIPPLE_TURNS );
		//the hit is still being resolved here (armour comes off after), so report once it has landed
		final int burst = BrandRules.heroBurst( stacks );
		final int hpBefore = hero.HP;
		Actor.add( new Actor() {
			{
				actPriority = VFX_PRIO;
			}

			@Override
			protected boolean act() {
				GLog.n( Messages.get( BrandVerb.class, "hero_detonated", BrandRules.burstTaken( burst, hpBefore - hero.HP ) ) );
				Actor.remove( this );
				return true;
			}
		} );
		return damage + burst;
	}

	private static int total( int[] stacks ) {
		int sum = 0;
		for (int s : stacks) sum += s;
		return sum;
	}

	//A detonation you can see and hear: status text, a blast at the cell, a sound, and a shake for the hero.
	static void burstEffect( Char target, int stacks, boolean onHero ) {
		if (target.sprite != null && target.sprite.visible) {
			target.sprite.showStatus( onHero ? CharSprite.NEGATIVE : CharSprite.WARNING,
					Messages.get( BrandVerb.class, "burst_status", stacks ) );
			CellEmitter.center( target.pos ).burst( BlastParticle.FACTORY, onHero ? 12 : 8 );
			Sample.INSTANCE.play( onHero ? Assets.Sounds.BLAST : Assets.Sounds.HIT_STRONG );
			//PixelScene.shake reads Camera.main unchecked; only shake while the hero's sprite is on screen
			if (onHero) PixelScene.shake( 2, 0.5f );
		}
	}

	//Every brand stack on the target that a detonation cashes in (bone waits for the death burst instead).
	static int stackTotal( Char target ) {
		Brand brand = target == null ? null : target.buff( Brand.class );
		return brand == null ? 0 : brand.set().total() - brand.set().stacks( BrandFamily.BONE );
	}

	//True when the target carries at least one brand.
	static boolean hasBrands( Char target ) {
		Brand brand = target == null ? null : target.buff( Brand.class );
		return brand != null && brand.set().total() > 0;
	}

	//Brand throw: n gnoll brands on a visible enemy in range.
	public static void brandThrow( Hero hero, Char target, int n ) {
		brand( target, BrandFamily.GNOLL, n );
		GLog.i( Messages.get( BrandVerb.class, "thrown", target.name() ) );
	}

	//Rend on a branded enemy: detonate every brand on it (the CUNNING rider adds stacks).
	public static int rend( Hero hero, Char target ) {
		return detonate( hero, target, ActiveContext.cunningBonus() );
	}

	//Rend on an enemy with no brands rakes it: a normal weapon hit, then 2 gnoll brands if it still stands.
	//No detonation, so the CUNNING bonus does not apply. Ends the active itself.
	static void rake( final Hero hero, final Char target ) {
		hero.busy();
		hero.sprite.attack( target.pos, new Callback() {
			@Override
			public void call() {
				AttackIndicator.target( target );
				hero.attack( target, 1f, 0f, 1f );
				if (target.isAlive()) {
					brand( target, BrandFamily.GNOLL, BrandRules.RAKE_BRANDS );
					GLog.i( Messages.get( BrandVerb.class, "raked", target.name() ) );
				}
				Invisibility.dispel();
				EssenceActives.finish( hero, EssenceActive.REND );
			}
		} );
	}

	static void layingCast( Hero hero, Char target ) {
		GLog.i( Messages.get( BrandVerb.class, "laying", target.name() ) );
	}

	//Every turn: one TrackerSight per branded monster inside the Tracker's radius (none without the passive).
	public static void refreshTracker( Hero hero ) {
		Level level = Dungeon.level;
		if (level == null || Dungeon.depth <= 0 || hero.pos < 0 || hero.pos >= level.length()) return;
		EssenceState essences = Labyrinth.essences;
		int radius = TrackerRules.radius( essences.hasPassive( EssencePassive.TRACKER ),
				essences.hasPassive( EssencePassive.TRACKER_WIDE ) );
		Set<Integer> wanted = new HashSet<>();
		for (Mob mob : level.mobs) {
			Brand brand = mob.isAlive() ? mob.buff( Brand.class ) : null;
			if (brand != null && TrackerRules.reveals( level.distance( hero.pos, mob.pos ), radius,
					brand.set().total() )) {
				wanted.add( mob.id() );
			}
		}
		Set<Integer> have = new HashSet<>();
		for (TrackerSight sight : hero.buffs( TrackerSight.class )) have.add( sight.charID );
		if (wanted.equals( have )) {
			for (TrackerSight sight : hero.buffs( TrackerSight.class )) sight.keepAlive();
			return;
		}
		clearTracker( hero );
		for (int id : wanted) Buff.append( hero, TrackerSight.class, TrackerSight.LIFE ).charID = id;
		Dungeon.observe();
		GameScene.updateFog();
	}

	//Drops every TrackerSight.
	static void clearTracker( Hero hero ) {
		for (TrackerSight sight : new ArrayList<>( hero.buffs( TrackerSight.class ) )) sight.quietDetach();
	}

	//Starts a laying run on a character: +1 gnoll brand on every second turn for 6 turns.
	public static void startLaying( Char target, int turns ) {
		Brand brand = Buff.affect( target, Brand.class );
		brand.set().startLaying( turns );
	}

	//One laying turn for the brand (called from Brand.act); a brand that lands shows its "+1".
	static void layTick( Char target, Brand brand ) {
		if (brand.set().layTick() > 0 && target.sprite != null && target.sprite.visible) {
			target.sprite.showStatus( CharSprite.WARNING, "+1" );
		}
	}

	static boolean visible( Char target ) {
		return target != null && Dungeon.level != null && Dungeon.level.heroFOV[target.pos];
	}
}
