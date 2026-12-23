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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Callback;

//Glue for the snakes' powers: Fangs, Strike (Green Snake) and Constrict (Banded Snake). Numbers are in the rules.
public class SnakeVerb {

	//Fangs: a melee hit leaves one snake brand, but only on a target with no snake stacks. Called from EssenceHooks.onHeroHit.
	public static int onHeroHit( Hero hero, Char enemy, int damage ) {
		if (enemy == null || !Labyrinth.essences.hasPassive( EssencePassive.FANG )
				|| hero.belongings.attackingWeapon() instanceof MissileWeapon) {
			return damage;
		}
		Brand brand = enemy.buff( Brand.class );
		int stacks = brand == null ? 0 : brand.set().stacks( BrandFamily.SNAKE );
		int fresh = BrandRules.fangsBrands( stacks );
		if (fresh > 0) BrandVerb.brand( enemy, BrandFamily.SNAKE, fresh );
		return damage;
	}

	//Strike: spend all forward momentum (at least 2 tiles, and at least 1 must be moved) to lunge in a straight line toward the cell and bite the first
	//enemy, leaving a snake brand per two tiles covered (at most two). Nothing is spent when the line does not end on an enemy.
	public static void strike( final Hero hero, int cell, int cost ) {
		Level level = Dungeon.level;
		if (hero.rooted) {
			PixelScene.shake( 1, 1f );
			GLog.w( Messages.get( MomentumVerb.class, "rooted" ) );
			return;
		}
		if (cell < 0 || cell >= level.length() || cell == hero.pos) {
			GLog.w( Messages.get( SnakeVerb.class, "no_line" ) );
			return;
		}
		int[] full = MomentumVerb.line( hero.pos, cell, MomentumRules.MAX );
		int tiles = StrikeRules.tiles( MomentumVerb.forwardCount( hero, MomentumVerb.firstStep( hero, full ) ) );
		final int[] cells = java.util.Arrays.copyOf( full, Math.min( full.length, tiles + 1 ) );
		final MomentumRules.ChargePlan plan = MomentumRules.planCharge( MomentumVerb.kinds( hero, cells ), tiles );
		if (!StrikeRules.bites( plan )) {
			GLog.w( Messages.get( SnakeVerb.class, plan.outcome == MomentumRules.Outcome.HIT ? "too_close" : "no_line" ) );
			return;
		}
		if (!Labyrinth.essences.pool().trySpend( cost )) return;
		ActiveContext.openArmed( EssenceActive.STRIKE );
		Momentum.clear( hero );
		final int dest = cells[plan.moved];
		final Char victim = Actor.findChar( cells[plan.tiles] );
		final int brands = StrikeRules.brands( plan.tiles );
		hero.busy();
		Callback land = new Callback() {
			@Override
			public void call() {
				if (dest != hero.pos) {
					hero.move( dest );
					Dungeon.observe();
					GameScene.updateFog();
				}
				if (victim != null && victim.isAlive() && Dungeon.level.adjacent( hero.pos, victim.pos )) {
					AttackIndicator.target( victim );
					RiderVerb.touch( hero, victim, EssenceActive.STRIKE );
					if (brands > 0) BrandVerb.brand( victim, BrandFamily.SNAKE, brands );
					MomentumVerb.chargeAttack( hero, victim, 0f );
				}
				Invisibility.dispel();
				EssenceActives.finish( hero, EssenceActive.STRIKE );
			}
		};
		if (dest == hero.pos) {
			land.call();
		} else {
			hero.sprite.jump( hero.pos, dest, 0f, 0.04f * plan.moved + 0.04f, land );
		}
	}

	//Constrict: coil round an adjacent enemy. It is crushed harder each turn; stepping out of reach lets it go.
	public static void constrict( final Hero hero, final Char enemy ) {
		hero.busy();
		hero.sprite.attack( enemy.pos, new Callback() {
			@Override
			public void call() {
				AttackIndicator.target( enemy );
				if (HoldVerb.constrict( hero, enemy )) {
					GLog.i( Messages.get( SnakeVerb.class, "coiled", enemy.name() ) );
				}
				Invisibility.dispel();
				EssenceActives.finish( hero, EssenceActive.CONSTRICT );
			}
		} );
	}
}
