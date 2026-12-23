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

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SoulMark;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;

//The brands on a character, every family in one BrandSet. A branded monster shows the MARKED glow; a branded
//hero gets a negative icon with the stack count (a trip home clears it). Timers count turns, so no fixTime
//override. Saved by class name, so never rename this class.
public class Brand extends Buff {

	private final BrandSet set = new BrandSet();

	{
		type = buffType.NEUTRAL;
	}

	BrandSet set() {
		return set;
	}

	@Override
	public boolean attachTo( Char target ) {
		if (target instanceof Hero) type = buffType.NEGATIVE;
		if (!super.attachTo( target )) return false;
		if (target instanceof Hero) PrimerCards.trigger( GuildPrimer.Card.BRANDED );
		spend( TICK );
		return true;
	}

	@Override
	public boolean act() {
		if (set.laying()) BrandVerb.layTick( target, this );
		if (!BrandVerb.venomTick( target, this )) {
			//always spend, as Poison does: a hero saved from death keeps the buff, and an act with no
			//spend would run again at the same time forever
			spend( TICK );
			return true;
		}
		if (set.tick() && !set.laying()) {
			detach();
		} else {
			spend( TICK );
		}
		return true;
	}

	@Override
	public int icon() {
		return target instanceof Hero ? BuffIndicator.MARK : BuffIndicator.NONE;
	}

	@Override
	public String iconTextDisplay() {
		return Integer.toString( set.total() );
	}

	@Override
	public void fx( boolean on ) {
		if (target instanceof Hero) return;
		if (on) {
			target.sprite.add( CharSprite.State.MARKED );
		} else if (target.buff( SoulMark.class ) == null) {
			target.sprite.remove( CharSprite.State.MARKED );
		}
	}

	@Override
	public String desc() {
		if (target instanceof Hero) {
			return Messages.get( this, "desc_hero", set.stacks( BrandFamily.GNOLL ), BrandRules.MAX_STACKS,
					BrandRules.HERO_BURST, BrandRules.CRIPPLE_TURNS, BrandRules.DURATION, set.turnsLeft( BrandFamily.GNOLL ) );
		}
		int bone = set.stacks( BrandFamily.BONE );
		if (bone > 0 && set.total() == bone) return Messages.get( this, "desc_bone", bone, BoneRules.burst( bone ) );
		String text = Messages.get( this, "desc", set.stacks( BrandFamily.GNOLL ), set.stacks( BrandFamily.SNAKE ),
				BrandRules.PER_STACK_GNOLL, BrandRules.POISON_PER_STACK, BrandRules.MAX_STACKS, BrandRules.DURATION,
				BrandRules.CRIPPLE_TURNS );
		if (bone > 0) text += "\n\n" + Messages.get( this, "desc_bone", bone, BoneRules.burst( bone ) );
		return text;
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		set.writeTo( bundle );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		set.readFrom( bundle );
	}
}
