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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

//Brand Tick: teaches BRAND. Each bite that lands puts a gnoll brand on the hero, then it runs off for 2 turns (3 at three brands)
//and comes back. Moves at speed 2. Saved by class name, so never rename this class.
public class BrandTick extends Mob {

	private static final String FLEE_TURNS = "flee_turns";
	

	{
		spriteClass = BrandTickSprite.class;

		HP = HT = 8;
		defenseSkill = 8;
		baseSpeed = BrandRules.TICK_SPEED;

		EXP = 3;
		maxLvl = 8;

		state = SLEEPING;
	}

	private int fleeTurns = 0;

	@Override
	protected boolean act() {
		if (fleeTurns > 0 && --fleeTurns == 0 && state == FLEEING) state = HUNTING;
		return super.act();
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 1, 3 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 11;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 1 );
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		if (enemy instanceof Hero) {
			BrandVerb.brand( enemy, BrandFamily.GNOLL, 1 );
			if (BrandVerb.visible( this )) GLog.n( Messages.get( this, "brand_bite" ) );
			Brand brand = enemy.buff( Brand.class );
			if (brand != null && brand.set().stacks( BrandFamily.GNOLL ) > 0) {
				//hit and run: bite, brand, retreat, then come back
				state = FLEEING;
				fleeTurns = BrandRules.tickRunSteps( brand.set().stacks( BrandFamily.GNOLL ) );
			}
		}
		return damage;
	}

	@Override
	public float spawningWeight() {
		return 0;
	}

	@Override
	public boolean reset() {
		return true;
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( FLEE_TURNS, fleeTurns );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		fleeTurns = bundle.getInt( FLEE_TURNS );
	}
}
