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

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

//Sits on the character that is being held. Only the grab turn stuns a monster (paralysed); after that it is
//pinned: rooted so it cannot move, with half its defence, but it still acts and fights its holder. A held hero
//cannot move or take stairs (rooted) but can still fight. Each turn it drains, then rolls to break free.
//Negative, so a trip home clears it. Saved by class name, so never rename this class.
public class Held extends Buff {

	private HoldLink link = new HoldLink();
	private boolean applied;
	private boolean restored;
	//the grab turn's paralysis is still on the target
	private boolean stunned;

	{
		type = buffType.NEGATIVE;
	}

	public HoldLink link() {
		return link;
	}

	void setLink( HoldLink link ) {
		this.link = link;
	}

	//The character doing the holding, or null when it is gone.
	Char holder() {
		Actor actor = Actor.findById( link.holderId() );
		return actor instanceof Char ? (Char) actor : null;
	}

	@Override
	public boolean attachTo( Char target ) {
		//the first drain and struggle come one turn after the seize
		if (!restored) spend( TICK );
		if (!super.attachTo( target )) return false;
		applied = true;
		if (target instanceof Hero && !restored) PrimerCards.trigger( GuildPrimer.Card.HELD );
		target.rooted = true;
		if (!( target instanceof Hero )) {
			if (link.turns() == 0) {
				target.paralysed++;
				stunned = true;
			}
		}
		return true;
	}

	private void endStun() {
		if (!stunned) return;
		stunned = false;
		if (target.paralysed > 0) target.paralysed--;
	}

	@Override
	public void detach() {
		super.detach();
		if (!applied) return;
		applied = false;
		if (target instanceof Hero) {
			HoldVerb.refreshRooted( (Hero) target );
			return;
		}
		endStun();
		target.rooted = target.buff( Roots.class ) != null;
	}

	@Override
	public boolean act() {
		endStun();
		Char holder = holder();
		if (holder == null || HoldRules.holdEnds( holder.isAlive(), Dungeon.level.adjacent( holder.pos, target.pos ),
				holder.alignment != target.alignment )) {
			detach();
			return true;
		}
		if (link.drain() > 0) {
			drain( holder );
			if (!target.isAlive() || !Dungeon.hero.isAlive()) return true;
		}
		boolean suction = holder instanceof Hero && Labyrinth.essences.hasPassive( EssencePassive.SUCTION );
		if (link.tick( Random.Float(), target.HT, holder.HT, suction )) {
			breakFree();
			return true;
		}
		//Roots.detach clears rooted while this hold remains
		target.rooted = true;
		spend( TICK );
		return true;
	}

	//The hero's own drain scales with the target and the region, and shrinks each turn (DrainRules); a crush or
	//a monster's drain keeps its number. All of it goes through damage(), so kill credit, death hooks and aggro
	//work. The hero heals half of the HP really removed (a shield that soaks some of it heals less), up to a
	//fifth of their max HP per hold; a monster holder heals all of it.
	private void drain( Char holder ) {
		int amount = link.damage();
		boolean hero = holder instanceof Hero;
		if (!link.crushing() && hero) {
			amount = DrainRules.amount( amount, target.HT, RegionRules.regionOf( Dungeon.depth ), link.turns() );
		}
		int before = target.HP;
		target.damage( amount, holder );
		if (link.crushing()) return;
		int gain = DrainRules.healed( before, target.HP );
		if (hero) {
			gain = DrainRules.heal( gain, link.healed(), holder.HT );
			link.addHealed( gain );
		}
		holder.HP = Math.min( holder.HT, holder.HP + gain );
		if (gain > 0 && holder.sprite != null && holder.sprite.visible) {
			holder.sprite.emitter().burst( Speck.factory( Speck.HEALING ), 1 );
		}
	}

	private void breakFree() {
		boolean hero = target instanceof Hero;
		if (hero) {
			GLog.p( Messages.get( HoldVerb.class, "broke_free" ) );
		} else if (Dungeon.level.heroFOV[target.pos]) {
			GLog.i( Messages.get( HoldVerb.class, "struggled_free", target.name() ) );
		}
		detach();
	}

	@Override
	public int icon() {
		return BuffIndicator.ROOTS;
	}

	@Override
	public void tintIcon( Image icon ) {
		icon.hardlight( 0.6f, 1f, 0.6f );
	}

	@Override
	public String desc() {
		int left = Math.max( 0, HoldRules.MAX_TURNS - link.turns() );
		return target instanceof Hero
				? Messages.get( this, "desc_hero", left, Math.round( HoldRules.HIT_BONUS * 100 ) )
				: Messages.get( this, "desc", left );
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		link.writeTo( bundle );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		link = new HoldLink();
		link.readFrom( bundle );
		restored = true;
	}
}
