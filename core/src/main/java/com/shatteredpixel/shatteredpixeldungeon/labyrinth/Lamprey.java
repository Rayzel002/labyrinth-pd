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
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Freezing;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.BlobImmunity;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

//Sewer Lamprey: lurks in water and latches onto the hero (HOLD), draining health until the hero breaks free.
//Not a Piranha, so it adds no piranha kills and does not die the moment it leaves water; it just takes damage.
//Saved by class name, so never rename this class.
public class Lamprey extends Mob {

	private static final String LATCH_CD = "latch_cd";

	{
		spriteClass = LampreySprite.class;

		HP = HT = 14;
		defenseSkill = 5;

		EXP = 4;
		maxLvl = 9;

		SLEEPING = new Sleeping();
		WANDERING = new Wandering();
		HUNTING = new Hunting();
		state = SLEEPING;

		for (Class c : new BlobImmunity().immunities()) {
			if (c != Electricity.class && c != Freezing.class) {
				immunities.add( c );
			}
		}
		immunities.add( Burning.class );
	}

	//Turns left before it may latch again; counts down only while it holds nothing.
	private int latchCooldown = 0;

	//Out of water it takes damage each turn. It marks that damage source.
	private static class Stranded {
	}

	@Override
	protected boolean act() {
		if (!Dungeon.level.water[pos] && !flying) {
			damage( LampreyRules.landDamage( HT ), new Stranded() );
			if (!isAlive()) return true;
		}
		if (latchCooldown > 0 && HoldVerb.heldBy( this ) == null) latchCooldown--;
		return super.act();
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 1, 4 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 12;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 1 );
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return HoldVerb.heldBy( this ) == null && super.canAttack( enemy );
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		if (enemy == Dungeon.hero && latchCooldown <= 0 && HoldVerb.holdOn( enemy ) == null
				&& HoldVerb.seize( this, enemy, LampreyRules.drain( Dungeon.depth ), false, null )) {
			latchCooldown = LampreyRules.LATCH_COOLDOWN;
			GLog.n( Messages.get( this, "latch" ) );
		}
		return damage;
	}

	@Override
	public void die( Object cause ) {
		HoldVerb.releaseAllBy( this );
		super.die( cause );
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
	protected boolean getCloser( int target ) {
		if (rooted || HoldVerb.heldBy( this ) != null) return false;
		int step = Dungeon.findStep( this, target, BArray.and( Dungeon.level.water, Dungeon.level.passable, null ),
				fieldOfView, true );
		if (step != -1) {
			move( step );
			return true;
		}
		return false;
	}

	@Override
	protected boolean getFurther( int target ) {
		if (rooted || HoldVerb.heldBy( this ) != null) return false;
		int step = Dungeon.flee( this, target, BArray.and( Dungeon.level.water, Dungeon.level.passable, null ),
				fieldOfView, true );
		if (step != -1) {
			move( step );
			return true;
		}
		return false;
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( LATCH_CD, latchCooldown );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		latchCooldown = bundle.getInt( LATCH_CD );
	}

	//like a piranha, it only notices an enemy it can reach through water
	private class Sleeping extends Mob.Sleeping {
		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			return super.act( reachable( enemyInFOV ), justAlerted );
		}
	}

	private class Wandering extends Mob.Wandering {
		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			return super.act( reachable( enemyInFOV ), justAlerted );
		}
	}

	private class Hunting extends Mob.Hunting {
		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			return super.act( reachable( enemyInFOV ), justAlerted );
		}
	}

	private boolean reachable( boolean enemyInFOV ) {
		if (!enemyInFOV) return false;
		PathFinder.buildDistanceMap( enemy.pos, Dungeon.level.water, viewDistance );
		return PathFinder.distance[pos] != Integer.MAX_VALUE;
	}
}
