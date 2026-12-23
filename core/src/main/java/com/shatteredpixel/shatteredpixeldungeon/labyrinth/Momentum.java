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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;

//The hero's MOMENTUM: 1 for every tile walked in a straight line, up to 5 (rules in MomentumRules). Only the
//time of the last step is kept, so a pause is noticed the moment momentum is read, whatever order the actors run
//in; the turn tick only tidies the icon away. Not saved with a count: after a load it starts empty and removes
//itself. Saved by class name, so never rename this class (it is not Shattered's own Momentum buff).
public class Momentum extends Buff {

	private int count = 0;
	private int dir = MomentumRules.NO_DIR;
	private float lastStep = -1000f;

	{
		type = buffType.NEUTRAL;
	}

	//The live momentum of this character: 0 when it has none or has paused.
	public static int of( Char ch ) {
		Momentum momentum = ch == null ? null : ch.buff( Momentum.class );
		return momentum == null ? 0 : momentum.count();
	}

	//The way the live run is heading, NO_DIR when there is no live count.
	public static int dirOf( Char ch ) {
		Momentum momentum = ch == null ? null : ch.buff( Momentum.class );
		return momentum == null || momentum.count() <= 0 ? MomentumRules.NO_DIR : momentum.dir;
	}

	//Empties this character's momentum (spent, or a fight began).
	public static void clear( Char ch ) {
		if (ch != null) Buff.detach( ch, Momentum.class );
	}

	//A rider grants momentum after an active: added to what the hero has, up to the cap, counted from now.
	static void grant( Hero hero, int gain ) {
		if (hero == null || Winded.on( hero )) return;
		Momentum momentum = Buff.affect( hero, Momentum.class );
		if (momentum.count() <= 0) momentum.dir = MomentumRules.NO_DIR;
		momentum.count = MomentumRules.grant( momentum.count(), gain );
		momentum.lastStep = Actor.now();
		BuffIndicator.refreshHero();
		if (momentum.count > 0) PrimerCards.trigger( GuildPrimer.Card.MOMENTUM );
	}

	//The hero just moved from a cell (-1 when it was not a walk): gain more tiles' worth, a new line, or nothing.
	static void moved( Char hero, int from, int to, int gain ) {
		if (from < 0 || Winded.on( hero )) {
			clear( hero );
			return;
		}
		Momentum momentum = Buff.affect( hero, Momentum.class );
		momentum.step( MomentumRules.direction( from, to, Dungeon.level.width() ), gain );
		if (momentum.count <= 0) clear( hero );
		else PrimerCards.trigger( GuildPrimer.Card.MOMENTUM );
	}

	public int count() {
		return MomentumRules.valid( count, Actor.now() - lastStep, stepTime(), coil() );
	}

	private void step( int newDir, int gain ) {
		boolean continuing = MomentumRules.continuing( Actor.now() - lastStep, stepTime(), coil() );
		count = MomentumRules.advance( count, dir, newDir, continuing, gain );
		dir = newDir;
		lastStep = Actor.now();
		BuffIndicator.refreshHero();
	}

	//Coil keeps the hero's momentum through a few still turns.
	private boolean coil() {
		return target instanceof Hero && Labyrinth.essences.hasPassive( EssencePassive.COIL );
	}

	//Game time one step takes: Char.spend stretches it for Slow and Chill and shrinks it for Speed.
	private float stepTime() {
		return ActionTime.scaled( target, 1f / Math.max( 0.01f, target.speed() ) );
	}

	@Override
	public void fixTime( float decrement ) {
		super.fixTime( decrement );
		lastStep -= decrement;
	}

	@Override
	public boolean act() {
		if (count() <= 0 || !Labyrinth.essences.usesMomentum()) {
			detach();
			return true;
		}
		spend( TICK );
		return true;
	}

	@Override
	public int icon() {
		return count() > 0 ? BuffIndicator.MOMENTUM : BuffIndicator.NONE;
	}

	@Override
	public void tintIcon( Image icon ) {
		icon.hardlight( 1f, 0.7f, 0.3f );
	}

	@Override
	public String iconTextDisplay() {
		return Integer.toString( count() );
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc", count(), MomentumRules.MAX );
	}
}
