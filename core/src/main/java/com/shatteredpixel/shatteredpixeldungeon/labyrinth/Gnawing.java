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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;

//Remembers the hero's last hit for Gnawing: which enemy, how many hits in a row, and when. Has no icon. Only
//the time of the last hit is kept, so a missed turn shows as a gap whatever order the actors run in. Not saved
//with its numbers: after a load it starts empty. Saved by class name, so never rename this class.
public class Gnawing extends Buff {

	private int target = -1;
	private int stacks = 0;
	private float lastHit = -1000f;

	{
		type = buffType.NEUTRAL;
	}

	//Records a hit on an enemy and returns the extra damage Gnawing adds to it.
	int hit( int enemyId, float attackTime, boolean albino ) {
		boolean continuing = GnawRules.continuing( target, enemyId, Actor.now() - lastHit, attackTime );
		int bonus = GnawRules.bonus( continuing ? stacks : 0, albino );
		stacks = GnawRules.advance( stacks, continuing );
		target = enemyId;
		lastHit = Actor.now();
		return bonus;
	}

	@Override
	public void fixTime( float decrement ) {
		super.fixTime( decrement );
		lastHit -= decrement;
	}
}
