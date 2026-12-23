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
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

//Ram Beetle: teaches MOMENTUM. Slow, tough and weak up close: it keeps its distance, steps to a cell that lines it
//up with its enemy 2-5 tiles away, rears for one turn, then charges in a straight line until something stops it:
//+2 damage per tile on a hit, and a wall stuns it for 2 turns. After a charge it backs off to line up again; it
//only bites when cornered. Saved by class name, so never rename this class.
public class RamBeetle extends Mob {

	private static final String CHARGE_CELL = "charge_cell";
	private static final String COOLDOWN = "cooldown";
	private static final String BACKOFFS = "backoffs";

	{
		spriteClass = RamBeetleSprite.class;

		HP = HT = RamBeetleRules.HP;
		baseSpeed = RamBeetleRules.SPEED;
		defenseSkill = 6;

		EXP = 4;
		maxLvl = 10;

		HUNTING = new Hunting();
	}

	//The cell it will charge toward after rearing; -1 when it is not rearing.
	private int chargeCell = -1;
	private int cooldown = 0;
	//Times in a row it backed off from an adjacent enemy; see RamBeetleRules.bitesUpClose.
	private int backoffs = 0;
	//True only while the charge's blow is being struck, so it uses the charge's stronger damage.
	private boolean chargeBlow = false;

	@Override
	protected boolean act() {
		if (state != HUNTING || paralysed > 0) chargeCell = -1;
		if (paralysed <= 0 && cooldown > 0) cooldown--;
		return super.act();
	}

	@Override
	public int damageRoll() {
		return chargeBlow ? Random.NormalIntRange( RamBeetleRules.CHARGE_MIN, RamBeetleRules.CHARGE_MAX )
				: Random.NormalIntRange( RamBeetleRules.MELEE_MIN, RamBeetleRules.MELEE_MAX );
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( RamBeetleRules.ARMOR_MIN, RamBeetleRules.ARMOR_MAX );
	}

	@Override
	public int attackSkill( Char target ) {
		//the wind-up is the dodge: a charge blow that reaches its target cannot be evaded by stats
		return chargeBlow ? INFINITE_ACCURACY : 12;
	}

	//True while it is rearing up for a charge.
	boolean rearing() {
		return chargeCell != -1 && state == HUNTING && paralysed <= 0;
	}

	//The cell it is rearing toward, or -1.
	int aimCell() {
		return chargeCell;
	}

	//A clash used up its charge: no more rearing, and it must recover before the next one.
	void spentCharge() {
		chargeCell = -1;
		cooldown = RamBeetleRules.COOLDOWN;
	}

	//The charge's blow: stronger damage, 2 per tile, and it always hits.
	void chargeStrike( Char victim, int tiles ) {
		chargeBlow = true;
		try {
			attack( victim, 1f, RamBeetleRules.chargeBonus( tiles ), 1f );
		} finally {
			chargeBlow = false;
		}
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
		bundle.put( CHARGE_CELL, chargeCell );
		bundle.put( COOLDOWN, cooldown );
		bundle.put( BACKOFFS, backoffs );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		chargeCell = bundle.getInt( CHARGE_CELL );
		cooldown = bundle.getInt( COOLDOWN );
		backoffs = bundle.getInt( BACKOFFS );
	}

	private class Hunting extends Mob.Hunting {
		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			if (chargeCell != -1) return charge();
			if (enemyInFOV && !rooted && cooldown <= 0 && !isCharmedBy( enemy ) && canRamFrom( enemy.pos )) {
				rear( enemy );
				return true;
			}
			if (enemyInFOV && !rooted && !isCharmedBy( enemy ) && keepDistance( enemy )) return true;
			return super.act( enemyInFOV, justAlerted );
		}
	}

	//Prefers a charge to a bite: steps to a cell that lines it up (3-4 tiles best), or holds still while it
	//recovers and the hero is already lined up. False when it is cornered or the hero is adjacent with no
	//way to line up, so the normal attack runs.
	private boolean keepDistance( Char enemy ) {
		final int width = Dungeon.level.width();
		final int enemyPos = enemy.pos;
		boolean adjacent = Dungeon.level.adjacent( pos, enemyPos );
		if (!adjacent) {
			backoffs = 0;
		} else if (RamBeetleRules.bitesUpClose( true, backoffs )) {
			backoffs = 0;
			return false;
		}
		if (!adjacent && cooldown > 0 && RamBeetleRules.linedUp( pos, enemyPos, width )) {
			spend( TICK );
			return true;
		}
		int cell = RamBeetleRules.bestLineUpCell( pos, enemyPos, width, Dungeon.level.length(),
				new Fn.CellTest() {
					@Override
					public boolean test( int c ) {
						return Dungeon.level.passable[c] && !Dungeon.level.avoid[c] && Actor.findChar( c ) == null;
					}
				},
				new Fn.CellTest() {
					@Override
					public boolean test( int c ) {
						return lineIsClear( c, enemyPos );
					}
				} );
		if (cell == -1) return false;
		int oldPos = pos;
		if (!getCloser( cell )) return false;
		if (adjacent) backoffs++;
		//a step costs time and moves the sprite, as in Shattered's own Mob.Hunting
		spend( 1 / speed() );
		return moveSprite( oldPos, pos );
	}

	//Lined up 2-5 tiles away with nothing in between.
	private boolean canRamFrom( int enemyPos ) {
		return RamBeetleRules.linedUp( pos, enemyPos, Dungeon.level.width() ) && lineIsClear( pos, enemyPos );
	}

	//A charge from the cell would reach the enemy.
	private boolean lineIsClear( int from, int enemyPos ) {
		return MomentumVerb.lineReaches( this, from, enemyPos, RamBeetleRules.MAX_RANGE );
	}

	//One visible turn of warning before the charge.
	private void rear( Char target ) {
		chargeCell = target.pos;
		enemySeen = true;
		this.target = target.pos;
		if (Dungeon.level.heroFOV[pos]) {
			sprite.showAlert();
			sprite.showStatus( CharSprite.WARNING, Messages.get( this, "rear" ) );
			GLog.w( Messages.get( this, "windup" ) );
		} else if (target == Dungeon.hero) {
			//out of sight: a sound cue so the charge is never a total surprise
			Sample.INSTANCE.play( Assets.Sounds.ROCKS );
			GLog.w( Messages.get( this, "windup_unseen" ) );
		}
		spend( TICK );
	}

	private boolean charge() {
		int aim = chargeCell;
		chargeCell = -1;
		cooldown = RamBeetleRules.COOLDOWN;
		if (rooted || aim == pos) {
			spend( TICK );
			return true;
		}
		final int start = pos;
		final int[] cells = MomentumVerb.line( pos, aim, RamBeetleRules.MAX_CHARGE );
		final MomentumRules.ChargePlan plan = MomentumRules.planCharge( MomentumVerb.kinds( this, cells ),
				RamBeetleRules.MAX_CHARGE );
		if (plan.refused() && plan.outcome != MomentumRules.Outcome.WALL) {
			spend( TICK );
			return true;
		}
		final int dest = cells[plan.moved];
		final Char victim = plan.outcome == MomentumRules.Outcome.HIT ? Actor.findChar( cells[plan.tiles] ) : null;
		spend( TICK );
		if (dest == pos) {
			finishCharge( plan, victim, cells, start, aim );
			return true;
		}
		MomentumVerb.rush( this, dest, plan.moved, new Callback() {
			@Override
			public void call() {
				finishCharge( plan, victim, cells, start, aim );
			}
		} );
		return false;
	}

	private void finishCharge( MomentumRules.ChargePlan plan, Char victim, int[] cells, int start, int aim ) {
		if (victim != null && victim.isAlive()) {
			if (victim instanceof Hero && ClashVerb.beetleInto( this, (Hero) victim, plan.tiles )) return;
			chargeStrike( victim, plan.tiles );
		} else if (plan.outcome == MomentumRules.Outcome.STOP && clashWithBeetle( plan, cells, start, aim )) {
			return;
		} else if (plan.outcome == MomentumRules.Outcome.WALL) {
			Staggered.apply( this, RamBeetleRules.WALL_STUN_TURNS );
			if (Dungeon.level.heroFOV[pos]) {
				GLog.i( Messages.get( this, "crash" ) );
			}
		}
	}

	//The charge stopped beside another ram beetle: a clash when that one is rearing straight at this one.
	private boolean clashWithBeetle( MomentumRules.ChargePlan plan, int[] cells, int start, int aim ) {
		if (plan.moved + 1 >= cells.length) return false;
		Char blocker = Actor.findChar( cells[plan.moved + 1] );
		if (!( blocker instanceof RamBeetle ) || !blocker.isAlive()) return false;
		int width = Dungeon.level.width();
		return ClashVerb.beetleIntoBeetle( this, (RamBeetle) blocker, ClashRules.runUp( start, aim, width ),
				MomentumRules.heading( start, aim, width ) );
	}

	//A stunned beetle cannot see a blow coming, so the hero's hit is a surprise hit even on the swing right after
	//the crash, before the beetle has had a turn to notice anyone.
	@Override
	public boolean surprisedBy( Char enemy, boolean attacking ) {
		if (MomentumRules.stunnedSurprise( paralysed > 0, enemy == Dungeon.hero, attacking, enemy.canSurpriseAttack() )) {
			return true;
		}
		return super.surprisedBy( enemy, attacking );
	}
}
