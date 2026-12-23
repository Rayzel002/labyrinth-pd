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
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.utils.Bundle;

//A charger's stun after it smashes into something (the Hornfather, the ram beetles): a paralysis that damage
//cannot break, so hitting it is how you use the opening. It extends Paralysis so the game already skips the beast's turns and zeroes
//its defence; Char.damage only calls processDamage on the exact Paralysis class, and the no-op below is a
//second guard. Saved by class name, so never rename this class.
public class Staggered extends Paralysis {

	private static final String FULL = "full";

	//How long the stun was when it began (turns left plus the one shown), so the icon fades from 0 for any
	//length. A save from before this field was kept reads as the pillar stun.
	private float full = 0;

	//Staggers a charger for some turns; a longer stun that is still running is never cut short.
	public static Staggered apply( Char target, int turns ) {
		Staggered stagger = Buff.prolong( target, Staggered.class, turns );
		stagger.full = Math.max( stagger.full, stagger.visualcooldown() );
		return stagger;
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( FULL, full );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		full = bundle.contains( FULL ) ? bundle.getFloat( FULL ) : HornfatherRules.PILLAR_STUN;
	}

	@Override
	public void processDamage( int damage ) {
		//damage never ends a stagger
	}

	@Override
	public float iconFadePercent() {
		return MomentumRules.stunFade( full, visualcooldown() );
	}

	@Override
	public void fx( boolean on ) {
		super.fx( on );
		if (on && target != null && target.sprite != null && Dungeon.level != null
				&& Dungeon.level.heroFOV[target.pos]) {
			CellEmitter.get( target.pos ).burst( Speck.factory( Speck.STAR ), 6 );
			target.sprite.showStatus( CharSprite.NEUTRAL, Messages.get( this, "stunned" ) );
		}
	}
}
