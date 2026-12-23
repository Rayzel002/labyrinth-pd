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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;

//Which essence active is running right now, so a core rider can tell what it belongs to. Opened when an
//active is paid for, closed in EssenceActives.finish. A kill (beforeMobDeath) only counts while it is open,
//so a hold tick or a poison tick that kills later is not credited. Not saved: a floor change closes it.
final class ActiveContext {

	private static boolean open;
	private static EssenceSlot slot;
	private static EssenceActive active;
	private static int cost;
	private static boolean refunded;
	private static boolean relaying;

	//The hold the hero last started, so the throw that ends it can reopen the context.
	private static EssenceSlot holdSlot;
	private static EssenceActive holdActive;
	private static int holdCost;

	private ActiveContext() {}

	//The slot of the power the hero just chose; a verb that pays for itself opens the context after paying.
	private static EssenceSlot armed;

	static void arm( EssenceSlot from ) {
		armed = from;
	}

	//Opens the context for the armed slot; called by a verb right after trySpend succeeded.
	static void openArmed( EssenceActive power ) {
		open( armed, power );
	}

	static void open( EssenceSlot from, EssenceActive power ) {
		open = true;
		slot = from;
		active = power;
		cost = power.cost;
		refunded = false;
		relaying = false;
		if (power.target != EssenceActive.Target.SELF && HoldRules.holdCapable( power )) {
			holdSlot = from;
			holdActive = power;
			holdCost = power.cost;
		}
	}

	static void close() {
		open = false;
		slot = null;
		active = null;
		cost = 0;
		relaying = false;
	}

	//Closes the context when the active did not start (it was refused) and the hero can still act.
	static void closeIfIdle( Hero hero ) {
		if (hero == null || hero.ready) close();
	}

	//A new floor or a new game starts clean.
	static void reset() {
		close();
		holdSlot = null;
		holdActive = null;
	}

	//Reopens the context of the active that started the hold, for the damage of the throw that ends it.
	//True when it was reopened (the caller closes it again).
	static boolean reopenForThrow( EssenceActive origin ) {
		if (origin == null || origin != holdActive || holdSlot == null) return false;
		open = true;
		slot = holdSlot;
		active = holdActive;
		cost = holdCost;
		refunded = false;
		relaying = false;
		return true;
	}

	static boolean isOpen() {
		return open;
	}

	static CoreRider rider() {
		return open ? CoreRider.of( slot ) : CoreRider.NONE;
	}

	static boolean strong() {
		return open && CoreRider.strong( slot );
	}

	static int cost() {
		return cost;
	}

	//Extra stacks a detonation counts: the CUNNING bonus while a cunning active runs, else 0.
	static int cunningBonus() {
		return rider().fires( CoreRider.Trigger.DETONATE ) ? RiderRules.cunningBonus( strong() ) : 0;
	}

	//True once per active: the cost may be refunded only on the first kill.
	static boolean takeRefund() {
		if (refunded) return false;
		refunded = true;
		return true;
	}

	static boolean relaying() {
		return relaying;
	}

	static void setRelaying( boolean value ) {
		relaying = value;
	}

	//Called from Labyrinth.beforeMobDeath: a monster is dying while an active runs.
	static void beforeMobDeath( Mob mob ) {
		if (!open || mob == null || mob.alignment != Char.Alignment.ENEMY) return;
		if (Dungeon.hero == null || !Dungeon.hero.isAlive() || Dungeon.level == null) return;
		RiderVerb.onKill( Dungeon.hero, mob );
	}
}
