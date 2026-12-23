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

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;

//Hidden buff on the hero that runs our own turn clock: it refills the pool and, every few
//turns, removes faded essences from the floor. Neutral, so a trip home keeps it.
//Saved by class name, so never rename this class.
public class EssenceTicker extends Buff {

	private static final int SWEEP_EVERY = 10;

	{
		type = buffType.NEUTRAL;
	}

	@Override
	public boolean act() {
		EssenceState state = Labyrinth.essences;
		state.advance();
		state.pool().tick( 1, EssenceHooks.poolMax() );
		if (state.clock() % SWEEP_EVERY == 0) {
			EssenceHooks.sweepFloor();
		}
		if (target instanceof Hero) BrandVerb.refreshTracker( (Hero) target );
		spend( TICK );
		return true;
	}
}
