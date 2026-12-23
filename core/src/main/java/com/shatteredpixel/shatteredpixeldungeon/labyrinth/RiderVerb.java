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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.util.ArrayList;
import java.util.List;

//Glue for the core riders: what each rider does when it fires, and the text that makes it visible
//(the rider's name over the hero plus a green log line). Numbers are in RiderRules.
final class RiderVerb {

	private RiderVerb() {}

	//The rider's name over the hero and a log line. n fills the line's number.
	static void announce( Hero hero, CoreRider rider, int n ) {
		announce( hero, rider, rider.id() + "_fired", n );
	}

	private static void announce( Hero hero, CoreRider rider, String firedKey, int n ) {
		if (hero.sprite != null && hero.sprite.visible) {
			hero.sprite.showStatus( CharSprite.POSITIVE, Messages.get( CoreRider.class, rider.id() + "_name" ) );
		}
		GLog.p( Messages.get( CoreRider.class, firedKey, n ) );
		PrimerCards.trigger( GuildPrimer.Card.FIRST_RIDER );
	}

	//The active reached an enemy, before its effect is applied: VENOM, BLOOD MEAL, PINNED.
	static void touch( Hero hero, Char enemy, EssenceActive active ) {
		CoreRider rider = ActiveContext.rider();
		if (enemy == null || !enemy.isAlive() || !rider.fires( CoreRider.Trigger.TOUCH )) return;
		switch (rider) {
			case VENOM:
				BrandVerb.brand( enemy, BrandFamily.SNAKE, 1 );
				announce( hero, rider, 1 );
				break;
			case BLOOD_MEAL:
				int refund = RiderRules.bloodMeal( BrandVerb.stackTotal( enemy ), ActiveContext.cost() );
				int gained = refund > 0 ? Labyrinth.essences.pool().refund( refund, EssenceHooks.poolMax() ) : 0;
				if (gained > 0) announce( hero, rider, gained );
				break;
			case PINNED:
				pin( hero, enemy, active );
				break;
			default:
				break;
		}
	}

	private static void pin( Hero hero, Char enemy, EssenceActive active ) {
		if (!RiderRules.damaging( active )) return;
		Level level = Dungeon.level;
		int behind = RiderRules.behindCell( hero.pos, enemy.pos, level.width(), level.length() );
		if (behind < 0 || level.passable[behind] || level.avoid[behind]) return;
		Buff.prolong( enemy, Paralysis.class, RiderRules.PIN_TURNS );
		if (enemy.sprite != null && enemy.sprite.visible) {
			enemy.sprite.showStatus( CharSprite.WARNING, Messages.get( CoreRider.class, "pinned_status" ) );
		}
		announce( hero, CoreRider.PINNED, 1 );
	}

	//A detonation counted extra stacks (CUNNING).
	static void cunningCounted( Hero hero, int bonus ) {
		announce( hero, CoreRider.CUNNING, bonus );
	}

	//Riders that fire when an active ends: SWIFT grants momentum, CLING drains what the hero holds.
	static void onFinish( Hero hero, EssenceActive active ) {
		CoreRider rider = ActiveContext.rider();
		if (rider.fires( CoreRider.Trigger.ACTIVE_END )) {
			int gain = RiderRules.swiftGain( ActiveContext.strong() );
			Momentum.grant( hero, gain );
			announce( hero, rider, gain );
		}
		if (rider.fires( CoreRider.Trigger.HOLDING )) cling( hero, rider );
	}

	private static void cling( Hero hero, CoreRider rider ) {
		Char held = HoldVerb.heldBy( hero );
		if (held == null || !held.isAlive()) return;
		int amount = DrainRules.amount( 1, held.HT, RegionRules.regionOf( Dungeon.depth ), 0 );
		Held buff = HoldVerb.holdOn( held );
		int before = held.HP;
		held.damage( amount, hero );
		int gain = RiderRules.clingHeal( DrainRules.healed( before, held.HP ), buff == null ? 0 : buff.link().healed(), hero.HT );
		if (buff != null) buff.link().addHealed( gain );
		hero.HP = Math.min( hero.HT, hero.HP + gain );
		announce( hero, rider, gain );
	}

	//A monster died while the active ran: FERAL refunds the cost, CUNNING relays damage to a second enemy.
	static void onKill( Hero hero, Mob dying ) {
		CoreRider rider = ActiveContext.rider();
		if (!rider.fires( CoreRider.Trigger.KILL )) return;
		if (rider == CoreRider.FERAL) {
			if (!ActiveContext.takeRefund()) return;
			int refund = RiderRules.feralRefund( ActiveContext.cost(), ActiveContext.strong() );
			int gained = Labyrinth.essences.pool().refund( refund, EssenceHooks.poolMax() );
			if (gained > 0) announce( hero, rider, gained );
		} else if (rider == CoreRider.CUNNING && !ActiveContext.relaying()) {
			relay( hero, dying );
		}
	}

	//The hero really sees it: in view and a clear line (mind vision and tracker cells do not count).
	private static boolean seen( Hero hero, Mob mob ) {
		return Dungeon.level.heroFOV[mob.pos] && new Ballistica( hero.pos, mob.pos, Ballistica.PROJECTILE ).collisionPos == mob.pos;
	}

	private static void relay( Hero hero, Mob dying ) {
		Level level = Dungeon.level;
		List<Mob> others = new ArrayList<>();
		for (Mob mob : new ArrayList<>( level.mobs )) {
			if (mob != dying && mob.isAlive() && mob.alignment == Char.Alignment.ENEMY && seen( hero, mob )) others.add( mob );
		}
		int[] distances = new int[others.size()];
		for (int i = 0; i < distances.length; i++) distances[i] = level.distance( dying.pos, others.get( i ).pos );
		int pick = RiderRules.relayTarget( distances );
		int damage = RiderRules.relayDamage( ActiveContext.cost(), ActiveContext.strong() );
		if (pick < 0 || damage <= 0) return;
		Mob target = others.get( pick );
		announce( hero, CoreRider.CUNNING, "cunning_relay", damage );
		ActiveContext.setRelaying( true );
		try {
			target.damage( damage, hero );
		} finally {
			ActiveContext.setRelaying( false );
		}
	}
}
