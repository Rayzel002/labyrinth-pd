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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

//Glue for the head-on clash (rules in ClashRules). Two ways a clash starts, both only for the Momentum charge:
//(a) the hero's charge reaches a Ram Beetle that is rearing to charge; (b) a beetle's charge hits a hero who
//charged within the last turn. The hero's run-up is the momentum they had built; the beetle's is its charge line.
//Not unit tested; checked in play.
public class ClashVerb {

	private static int heroRunUp = 0;
	private static int heroTiles = 0;
	private static float chargedAt = ClashRules.NEVER;

	//The hero just landed a Momentum charge: remember it for a beetle that charges back this turn.
	static void recordCharge( int runUp, int tiles ) {
		heroRunUp = runUp;
		heroTiles = tiles;
		chargedAt = Actor.now();
	}

	//The game clock restarts on a new floor.
	static void clear() {
		chargedAt = ClashRules.NEVER;
	}

	//(a) The hero's charge has landed beside the beetle. True when it was a clash (the caller makes no normal attack).
	static boolean heroInto( Hero hero, RamBeetle beetle, int runUp, int tiles ) {
		if (!beetle.rearing()) return false;
		ClashRules.Winner winner = ClashRules.decide( runUp, tiles );
		beetle.spentCharge();
		if (winner == ClashRules.Winner.HERO) {
			MomentumVerb.chargeAttack( hero, beetle, MomentumRules.chargeDamage( tiles ) );
		} else if (winner == ClashRules.Winner.BEETLE) {
			beetle.chargeStrike( hero, tiles );
		}
		finish( hero, beetle, winner );
		return true;
	}

	//(b) The beetle's charge has reached the hero. True when it was a clash (the caller makes no normal blow).
	static boolean beetleInto( RamBeetle beetle, Hero hero, int tiles ) {
		if (!ClashRules.recentlyCharged( Actor.now(), chargedAt )) return false;
		ClashRules.Winner winner = ClashRules.decide( heroRunUp, tiles );
		if (winner == ClashRules.Winner.BEETLE) {
			beetle.chargeStrike( hero, tiles );
		} else if (winner == ClashRules.Winner.HERO) {
			beetle.damage( MomentumRules.chargeDamage( heroTiles ), hero );
		}
		chargedAt = ClashRules.NEVER;
		finish( hero, beetle, winner );
		return true;
	}

	//(c) A beetle's charge has stopped beside another beetle that is rearing straight at it. True when it was a
	//clash. The charger takes the HERO slot of the rules and the rearing beetle the BEETLE slot; the run-up of
	//each is the distance to the cell it aimed at.
	static boolean beetleIntoBeetle( RamBeetle charger, RamBeetle other, int chargerRunUp, int chargerDir ) {
		int width = Dungeon.level.width();
		if (!other.rearing() || !other.isAlive()) return false;
		if (!ClashRules.headOn( chargerDir, MomentumRules.heading( other.pos, other.aimCell(), width ) )) return false;
		int otherRunUp = ClashRules.runUp( other.pos, other.aimCell(), width );
		other.spentCharge();
		ClashRules.Winner winner = ClashRules.decide( chargerRunUp, otherRunUp );
		if (winner == ClashRules.Winner.HERO) {
			charger.chargeStrike( other, chargerRunUp );
		} else if (winner == ClashRules.Winner.BEETLE) {
			other.chargeStrike( charger, otherRunUp );
		}
		GLog.w( Messages.get( ClashVerb.class, "beetles" ) );
		if (winner == ClashRules.Winner.TIE) GLog.w( Messages.get( ClashVerb.class, "beetles_tie" ) );
		finish( charger, other, winner, null );
		return true;
	}

	private static void finish( Hero hero, RamBeetle beetle, ClashRules.Winner winner ) {
		finish( hero, beetle, winner, winner.name().toLowerCase( java.util.Locale.ENGLISH ) );
	}

	//first stands in the rules' HERO slot, second in the BEETLE slot; msgKey is null when the caller logged already.
	private static void finish( Char first, Char second, ClashRules.Winner winner, String msgKey ) {
		if (msgKey != null) GLog.w( Messages.get( ClashVerb.class, msgKey ) );
		//the pushes are worked out before anyone moves
		int heroTo = ClashRules.heroPushed( winner ) ? ClashRules.pushCell( second.pos, first.pos,
				Dungeon.level.width(), Dungeon.level.length() ) : -1;
		int beetleTo = ClashRules.beetlePushed( winner ) ? ClashRules.pushCell( first.pos, second.pos,
				Dungeon.level.width(), Dungeon.level.length() ) : -1;
		heroTo = ClashRules.safePushCell( heroTo, Dungeon.level.pit );
		beetleTo = ClashRules.safePushCell( beetleTo, Dungeon.level.pit );
		if (heroTo != -1 && first.isAlive()) push( first, heroTo );
		if (beetleTo != -1 && second.isAlive()) push( second, beetleTo );
		if (ClashRules.heroStunned( winner ) && first.isAlive()) {
			Buff.prolong( first, Paralysis.class, ClashRules.STUN_TURNS );
		}
		if (ClashRules.beetleStunned( winner ) && second.isAlive()) {
			Buff.prolong( second, Paralysis.class, ClashRules.STUN_TURNS );
		}
	}

	//One tile straight on, using the game's own knockback (no wall damage; a blocked tile means no move).
	private static void push( Char ch, int cell ) {
		Ballistica path = new Ballistica( ch.pos, cell, Ballistica.MAGIC_BOLT );
		WandOfBlastWave.throwChar( ch, path, ClashRules.KNOCKBACK_TILES, false, false, ClashVerb.class );
	}
}
