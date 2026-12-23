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

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;

//Left by a Momentum charge into open space: for MomentumRules.WINDED_TURNS turns the hero's evasion is halved and
//momentum cannot build. A flavour buff: its time left is the buff's own time, which the game saves. Saved by class
//name, so never rename this class.
public class Winded extends FlavourBuff {

	{
		type = buffType.NEGATIVE;
		announced = true;
	}

	public static boolean on( com.shatteredpixel.shatteredpixeldungeon.actors.Char ch ) {
		return ch != null && ch.buff( Winded.class ) != null;
	}

	@Override
	public int icon() {
		return BuffIndicator.WEAKNESS;
	}

	@Override
	public void tintIcon( Image icon ) {
		icon.hardlight( 0.6f, 0.8f, 1f );
	}

	@Override
	public float iconFadePercent() {
		return Math.max( 0, ( MomentumRules.WINDED_TURNS - visualcooldown() ) / MomentumRules.WINDED_TURNS );
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc", dispTurns() );
	}
}
