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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Callback;

import java.util.ArrayList;

//Glue for the MOMENTUM verb: the hero's passives (Run-up, Whirlwind step) and actives (Momentum charge, Claw
//rush), and the line-walking the Ram Beetle shares. The numbers are in MomentumRules; nothing here is unit
//tested, it is checked in play.
public class MomentumVerb {

	//True while a hit is part of a Whirlwind step: such a hit neither spends nor clears momentum.
	private static boolean striking = false;

	//True only while a charge's blow is struck: EssenceHooks.accuracyMult then gives infinite accuracy, so the
	//wind-up (not evasion) is the dodge.
	private static boolean chargeBlow = false;

	static boolean chargeBlow() {
		return chargeBlow;
	}

	//The hero's charge blow: a Momentum charge or Strike that reaches its target always hits.
	static boolean chargeAttack( Hero hero, Char victim, float damageBonus ) {
		chargeBlow = true;
		try {
			return hero.attack( victim, 1f, damageBonus, 1f );
		} finally {
			chargeBlow = false;
		}
	}

	//Hero.move, through EssenceHooks: counts the step, then Whirlwind step strikes whoever the hero circled.
	public static void onHeroMoved( Hero hero, int from ) {
		if (hero == null || Dungeon.level == null || Dungeon.depth <= 0) return;
		if (Labyrinth.essences.usesMomentum()) {
			float tilesPerTurn = hero.speed() * ActionTime.timeScale( hero );
			Momentum.moved( hero, from, hero.pos, MomentumRules.stepGain( tilesPerTurn, scurryGain( hero, from ) ) );
		} else {
			Momentum.clear( hero );
		}
		if (from >= 0 && Labyrinth.essences.hasPassive( EssencePassive.WHIRLWIND_STEP )) {
			whirlwind( hero, from );
		}
	}

	//Hero.attackProc, through EssenceHooks: a hit ends the run; Run-up turns it into extra damage first, but only
	//when the enemy lies the way the hero was running.
	public static int onHeroHit( Hero hero, Char enemy, int damage ) {
		if (striking || Dungeon.depth <= 0) return damage;
		int count = forwardCount( hero, enemy == null ? MomentumRules.NO_DIR
				: MomentumRules.heading( hero.pos, enemy.pos, Dungeon.level.width() ) );
		Momentum.clear( hero );
		if (count <= 0 || !Labyrinth.essences.hasPassive( EssencePassive.RUN_UP )
				|| hero.belongings.attackingWeapon() instanceof MissileWeapon) {
			return damage;
		}
		int bonus = MomentumRules.runUpBonus( count );
		if (bonus > 0) GLog.p( Messages.get( MomentumVerb.class, "run_up", bonus ) );
		return damage + bonus;
	}

	//The hero's momentum as a payoff aimed along attackDir reads it (see MomentumRules.forward).
	static int forwardCount( Hero hero, int attackDir ) {
		return MomentumRules.forward( Momentum.of( hero ), Momentum.dirOf( hero ), attackDir );
	}

	//The way the first step of a line from the hero to a cell points.
	static int firstStep( Hero hero, int[] cells ) {
		return cells.length < 2 ? MomentumRules.NO_DIR
				: MomentumRules.direction( hero.pos, cells[1], Dungeon.level.width() );
	}

	//Scurry: a step away from an adjacent enemy stores 2 instead of 1.
	private static int scurryGain( Hero hero, int from ) {
		if (from < 0 || !Labyrinth.essences.hasPassive( EssencePassive.SCURRY )) return 1;
		ArrayList<Mob> mobs = new ArrayList<>();
		for (Mob mob : Dungeon.level.mobs) {
			if (mob.isAlive() && mob.alignment == Char.Alignment.ENEMY) mobs.add( mob );
		}
		int[] cells = new int[mobs.size()];
		for (int i = 0; i < cells.length; i++) cells[i] = mobs.get( i ).pos;
		return ScurryRules.gain( from, hero.pos, Dungeon.level.width(), cells );
	}

	private static void whirlwind( Hero hero, int from ) {
		Level level = Dungeon.level;
		for (Mob mob : new ArrayList<>( level.mobs )) {
			if (!mob.isAlive() || mob.alignment != Char.Alignment.ENEMY || !hero.isAlive()) continue;
			if (!MomentumRules.circles( from, hero.pos, mob.pos, level.width() )) continue;
			striking = true;
			try {
				AttackIndicator.target( mob );
				hero.attack( mob, 1f, 0f, 1f );
			} finally {
				striking = false;
			}
			Invisibility.dispel();
		}
	}

	//Momentum charge: spend all momentum (at least 2 tiles' worth) to rush in a straight line toward the cell. The
	//first enemy in the way takes 2 damage per tile; a wall stuns the hero. Costs nothing and does nothing when the
	//line is blocked at once.
	public static void charge( final Hero hero, int cell, int cost ) {
		Level level = Dungeon.level;
		if (hero.rooted) {
			PixelScene.shake( 1, 1f );
			GLog.w( Messages.get( MomentumVerb.class, "rooted" ) );
			return;
		}
		if (cell < 0 || cell >= level.length() || cell == hero.pos) {
			GLog.w( Messages.get( MomentumVerb.class, "no_line" ) );
			return;
		}
		int[] full = line( hero.pos, cell, MomentumRules.MAX );
		final int runUp = forwardCount( hero, firstStep( hero, full ) );
		int tiles = MomentumRules.chargeTiles( runUp );
		final int[] cells = java.util.Arrays.copyOf( full, Math.min( full.length, tiles + 1 ) );
		final MomentumRules.ChargePlan plan = MomentumRules.planCharge( kinds( hero, cells ), tiles );
		if (plan.refused() || ( plan.outcome == MomentumRules.Outcome.HIT && !MomentumRules.lungeHits( plan ) )) {
			GLog.w( Messages.get( MomentumVerb.class, plan.outcome == MomentumRules.Outcome.HIT ? "too_close" : "no_line" ) );
			return;
		}
		if (!Labyrinth.essences.pool().trySpend( cost )) return;
		ActiveContext.openArmed( EssenceActive.MOMENTUM_CHARGE );
		Momentum.clear( hero );
		final int dest = cells[plan.moved];
		final Char victim = plan.outcome == MomentumRules.Outcome.HIT ? Actor.findChar( cells[plan.tiles] ) : null;
		hero.busy();
		Callback land = new Callback() {
			@Override
			public void call() {
				if (dest != hero.pos) {
					hero.move( dest );
					Dungeon.observe();
					GameScene.updateFog();
				}
				boolean hit = false;
				if (victim != null && victim.isAlive() && Dungeon.level.adjacent( hero.pos, victim.pos )) {
					hit = true;
					AttackIndicator.target( victim );
					RiderVerb.touch( hero, victim, EssenceActive.MOMENTUM_CHARGE );
					ClashVerb.recordCharge( runUp, plan.tiles );
					if (!( victim instanceof RamBeetle ) || !ClashVerb.heroInto( hero, (RamBeetle) victim, runUp, plan.tiles )) {
						chargeAttack( hero, victim, MomentumRules.chargeDamage( plan.tiles ) );
					}
				} else if (plan.outcome == MomentumRules.Outcome.WALL) {
					Buff.prolong( hero, Paralysis.class, MomentumRules.CHARGE_STUN_TURNS );
					GLog.w( Messages.get( MomentumVerb.class, "wall" ) );
				} else if (MomentumRules.winds( plan.outcome )) {
					Buff.prolong( hero, Winded.class, MomentumRules.WINDED_TURNS );
					GLog.w( Messages.get( MomentumVerb.class, "winded" ) );
				}
				Invisibility.dispel();
				EssenceActives.finish( hero, EssenceActive.MOMENTUM_CHARGE,
						MomentumRules.chargeTime( hit, EssenceActive.MOMENTUM_CHARGE.time ) );
			}
		};
		if (dest == hero.pos) {
			land.call();
		} else {
			hero.sprite.jump( hero.pos, dest, 0f, 0.04f * plan.moved + 0.04f, land );
		}
	}

	//Claw rush: one quick hit per momentum (at most 4) on the adjacent enemy, each at 60% damage.
	public static void clawRush( Hero hero, Char enemy ) {
		int hits = MomentumRules.clawRushHits( forwardCount( hero,
				MomentumRules.heading( hero.pos, enemy.pos, Dungeon.level.width() ) ) );
		Momentum.clear( hero );
		hero.busy();
		rush( hero, enemy, hits );
	}

	private static void rush( final Hero hero, final Char enemy, final int left ) {
		hero.sprite.attack( enemy.pos, new Callback() {
			@Override
			public void call() {
				AttackIndicator.target( enemy );
				hero.attack( enemy, MomentumRules.CLAW_RUSH_HIT, 0f, 1f );
				if (left > 1 && enemy.isAlive()) {
					rush( hero, enemy, left - 1 );
				} else {
					Invisibility.dispel();
					EssenceActives.finish( hero, EssenceActive.CLAW_RUSH );
				}
			}
		} );
	}

	//The cells of the straight line from a cell toward another, the start first, at most maxTiles further.
	static int[] line( int from, int to, int maxTiles ) {
		return ChargeLineRules.path( from, to, Dungeon.level.width(), Dungeon.level.height(), maxTiles );
	}

	//A charge from a cell would reach the enemy: a clear line up to range tiles, ending on the enemy. The
	//charger's own cell counts as open (it is about to leave it).
	static boolean lineReaches( Char self, int from, int enemyPos, int range ) {
		int[] cells = line( from, enemyPos, range );
		int[] kinds = kinds( self, cells );
		for (int i = 1; i < cells.length; i++) {
			if (cells[i] == self.pos) kinds[i] = MomentumRules.OPEN;
		}
		MomentumRules.ChargePlan plan = MomentumRules.planCharge( kinds, range );
		return plan.outcome == MomentumRules.Outcome.HIT && cells[plan.tiles] == enemyPos;
	}

	//The cells a charge from self toward aim would enter if nobody stood in the way, up to max tiles.
	static int[] previewCells( Char self, int aim, int max ) {
		int[] cells = line( self.pos, aim, max );
		int[] kinds = HornfatherRules.previewKinds( kinds( self, cells ) );
		MomentumRules.ChargePlan plan = MomentumRules.planCharge( kinds, max );
		return java.util.Arrays.copyOfRange( cells, 1, plan.moved + 1 );
	}

	//Moves a charger along a jump to dest, then runs land on arrival and lets its turn finish.
	static void rush( final Char self, final int dest, int moved, final Callback land ) {
		self.sprite.visible = Dungeon.level.heroFOV[self.pos] || Dungeon.level.heroFOV[dest];
		self.sprite.jump( self.pos, dest, 0f, 0.04f * moved + 0.04f, new Callback() {
			@Override
			public void call() {
				self.pos = dest;
				Dungeon.level.occupyCell( self );
				self.sprite.idle();
				land.call();
				self.next();
			}
		} );
	}

	//What each cell of a line is for a charging character (see MomentumRules.planCharge).
	static int[] kinds( Char self, int[] cells ) {
		int[] kinds = new int[cells.length];
		for (int i = 1; i < cells.length; i++) {
			kinds[i] = kind( self, cells[i] );
		}
		return kinds;
	}

	private static int kind( Char self, int cell ) {
		Level level = Dungeon.level;
		Char other = Actor.findChar( cell );
		if (other != null) {
			return other.isAlive() && hostile( self, other ) ? MomentumRules.CHAR : MomentumRules.STOP;
		}
		if (!level.passable[cell] && !level.avoid[cell]) return MomentumRules.WALL;
		if (level.avoid[cell] || level.solid[cell] || level.pit[cell]) return MomentumRules.STOP;
		return MomentumRules.OPEN;
	}

	//The hero's side and the monsters' side fight each other; neutral characters are only obstacles.
	private static boolean hostile( Char self, Char other ) {
		if (self.alignment == Char.Alignment.ENEMY) return other.alignment == Char.Alignment.ALLY;
		return other.alignment == Char.Alignment.ENEMY;
	}
}
