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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;

//The Hornfather's fight. Between charges it walks and gores like any beast. When it is off cooldown and the hero
//is lined up 2-6 tiles away it lowers its horns for a turn (the wind-up, shown by red markers along the whole
//path), then charges in a locked line: a hit is certain, a wall staggers it briefly, a pillar for long enough to
//take a few free hits. At half health it rages: no wall stagger and almost no rest. Checked in play.
public class HornfatherBehaviour implements BeastBehaviour {

	private static final int RAGE_TINT = 0xFF2020;
	private static final float RAGE_TINT_STRENGTH = 0.4f;

	private final HornfatherState state = new HornfatherState();

	@Override
	public boolean act( SacredBeast beast ) {
		if ((beast.state != beast.HUNTING || beast.paralysed > 0) && state.windingUp()) {
			state.takeAim();
			if (beast.paralysed == 0 && beast.sprite != null) beast.sprite.idle();
		}
		if (!state.raged && HornfatherRules.raged( beast.HP, beast.HT )) {
			state.raged = true;
			BossHealthBar.bleed( true );
			PixelScene.shake( 3, 0.7f );
			Sample.INSTANCE.play( Assets.Sounds.ROCKS );
			if (Dungeon.level.heroFOV[beast.pos]) {
				if (beast.sprite != null) beast.sprite.showStatus( CharSprite.NEGATIVE, Messages.get( this, "enraged" ) );
				GLog.w( Messages.get( this, "rage" ) );
				GLog.w( Messages.get( this, "rage_hint" ) );
			}
		}
		showRage( beast );
		return false;
	}

	@Override
	public boolean enraged( SacredBeast beast ) {
		return state.raged;
	}

	@Override
	public int attackProc( SacredBeast beast, Char enemy, int damage ) {
		return damage;
	}

	@Override
	public int defenseProc( SacredBeast beast, Char enemy, int damage ) {
		return damage;
	}

	@Override
	public boolean hunt( SacredBeast beast, Char enemy, boolean enemyInFOV ) {
		if (state.windingUp()) return charge( beast );
		//the cooldown counts hunting turns only: stunned turns never reach here
		boolean ready = state.ready();
		state.tick();
		if (!ready || enemy == null || !enemyInFOV || beast.rooted || beast.isCharmedBy( enemy )) return false;
		if (canCharge( beast, beast.pos, enemy.pos )) {
			windUp( beast, enemy );
			return true;
		}
		return lineUp( beast, enemy );
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		state.storeInBundle( bundle );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		state.restoreFromBundle( bundle );
	}

	@Override
	public void updateSprite( SacredBeast beast ) {
		if (state.windingUp() && beast.sprite instanceof HornfatherSprite) {
			( (HornfatherSprite) beast.sprite ).windUp( state.aim );
		}
		showRage( beast );
	}

	//Enraged = a red cast on the sprite for the rest of the fight. Re-applied every turn because hit flashes reset colours.
	private void showRage( SacredBeast beast ) {
		if (state.raged && beast.sprite != null) beast.sprite.tint( RAGE_TINT, RAGE_TINT_STRENGTH );
	}

	//Lined up 2-6 tiles away with a clear line from the cell.
	private static boolean canCharge( SacredBeast beast, int from, int enemyPos ) {
		return ChargeLineRules.linedUp( from, enemyPos, Dungeon.level.width(), HornfatherRules.WINDUP_MIN,
				HornfatherRules.WINDUP_MAX )
				&& MomentumVerb.lineReaches( beast, from, enemyPos, HornfatherRules.WINDUP_MAX );
	}

	//Steps to a neighbouring cell that lines it up (3-4 tiles best), backing off once from an adjacent hero and
	//goring if it is followed. False when it should just walk and gore.
	private boolean lineUp( final SacredBeast beast, Char enemy ) {
		final int enemyPos = enemy.pos;
		boolean adjacent = Dungeon.level.adjacent( beast.pos, enemyPos );
		if (!adjacent) {
			state.backoffs = 0;
		} else if (HornfatherRules.goresUpClose( true, state.backoffs )) {
			state.backoffs = 0;
			return false;
		}
		int cell = ChargeLineRules.bestLineUpCell( beast.pos, enemyPos, Dungeon.level.width(), Dungeon.level.length(),
				HornfatherRules.WINDUP_MIN, HornfatherRules.WINDUP_MAX, HornfatherRules.BEST_MIN,
				HornfatherRules.BEST_MAX,
				new Fn.CellTest() {
					@Override
					public boolean test( int c ) {
						return Dungeon.level.passable[c] && !Dungeon.level.avoid[c] && Actor.findChar( c ) == null;
					}
				},
				new Fn.CellTest() {
					@Override
					public boolean test( int c ) {
						return canCharge( beast, c, enemyPos );
					}
				} );
		if (cell == -1) return false;
		if (!beast.stepToward( cell )) return false;
		if (adjacent) state.backoffs++;
		return true;
	}

	//One visible turn of warning: the horns go down and every cell the charge will cross is marked in red.
	private void windUp( SacredBeast beast, Char enemy ) {
		state.windUp( enemy.pos );
		beast.aimAt( enemy.pos );
		if (Dungeon.level.heroFOV[beast.pos]) {
			if (beast.sprite instanceof HornfatherSprite) ( (HornfatherSprite) beast.sprite ).windUp( enemy.pos );
			beast.sprite.showAlert();
			beast.sprite.showStatus( CharSprite.WARNING, Messages.get( this, "rear" ) );
			GLog.w( Messages.get( this, "windup" ) );
			for (int cell : MomentumVerb.previewCells( beast, enemy.pos, HornfatherRules.MAX_CHARGE )) {
				GameScene.targetedCell( cell, Actor.TICK );
			}
		} else if (enemy == Dungeon.hero) {
			//out of sight: a sound cue so the charge is never a total surprise
			Sample.INSTANCE.play( Assets.Sounds.ROCKS );
			GLog.w( Messages.get( this, "windup_unseen" ) );
		}
		if (enemy == Dungeon.hero) Dungeon.hero.interrupt();
		beast.spendTurn( Actor.TICK );
	}

	private boolean charge( final SacredBeast beast ) {
		int aim = state.takeAim();
		state.startCooldown( state.raged );
		if (beast.rooted || aim == beast.pos) {
			beast.spendTurn( Actor.TICK );
			return true;
		}
		final int[] cells = MomentumVerb.line( beast.pos, aim, HornfatherRules.MAX_CHARGE );
		final MomentumRules.ChargePlan plan = MomentumRules.planCharge( MomentumVerb.kinds( beast, cells ),
				HornfatherRules.MAX_CHARGE );
		if (plan.refused() && plan.outcome != MomentumRules.Outcome.WALL) {
			beast.spendTurn( Actor.TICK );
			return true;
		}
		final int dest = cells[plan.moved];
		final Char victim = plan.outcome == MomentumRules.Outcome.HIT ? Actor.findChar( cells[plan.tiles] ) : null;
		final int blocker = HornfatherRules.blockerIndex( plan ) >= 0 ? cells[HornfatherRules.blockerIndex( plan )] : -1;
		beast.spendTurn( Actor.TICK );
		Callback land = new Callback() {
			@Override
			public void call() {
				finishCharge( beast, plan, victim, blocker );
			}
		};
		if (dest == beast.pos) {
			land.call();
			return true;
		}
		if (beast.sprite instanceof HornfatherSprite) ( (HornfatherSprite) beast.sprite ).charge();
		beast.awaitingAnimation = true;
		MomentumVerb.rush( beast, dest, plan.moved, land );
		return false;
	}

	private void finishCharge( SacredBeast beast, MomentumRules.ChargePlan plan, Char victim, int blocker ) {
		if (victim != null && victim.isAlive()) {
			beast.chargeStrike( victim, HornfatherRules.chargeBonus( plan.tiles ) );
			wind( beast, HornfatherRules.Impact.HIT );
			return;
		}
		boolean pillar = blocker >= 0 && (Dungeon.level.map[blocker] == Terrain.STATUE || Dungeon.level.map[blocker] == Terrain.STATUE_SP);
		HornfatherRules.Impact impact = HornfatherRules.impact( plan.outcome, pillar );
		int stun = HornfatherRules.stunTurns( impact, state.raged );
		if (impact == HornfatherRules.Impact.PILLAR || impact == HornfatherRules.Impact.WALL) {
			PixelScene.shake( impact == HornfatherRules.Impact.PILLAR ? 2 : 1, 0.5f );
			Sample.INSTANCE.play( Assets.Sounds.ROCKS );
		}
		wind( beast, impact );
		if (impact == HornfatherRules.Impact.PILLAR && blocker >= 0) crackPillar( beast, blocker );
		if (stun > 0) {
			Staggered.apply( beast, stun );
			if (beast.sprite instanceof HornfatherSprite) ( (HornfatherSprite) beast.sprite ).stagger();
			if (Dungeon.level.heroFOV[beast.pos]) {
				GLog.p( Messages.get( this, pillar ? "pillar" : "wall" ) );
			}
		}
	}

	//A charge that hit or ran out into open floor leaves it winded for a turn: it still acts, but defends at 0.
	private void wind( SacredBeast beast, HornfatherRules.Impact impact ) {
		if (!beast.isAlive() || !HornfatherRules.windedAfter( impact )) return;
		Buff.prolong( beast, Winded.class, HornfatherRules.WINDED_TURNS );
		if (Dungeon.level.heroFOV[beast.pos] && beast.sprite != null) {
			GLog.p( Messages.get( this, "winded_log" ) );
		}
	}

	//Once raged, each pillar stun cracks a whole pillar and then shatters a cracked one into passable rubble.
	private void crackPillar( SacredBeast beast, int cell ) {
		int before = Dungeon.level.map[cell];
		int after = HornfatherRules.pillarAfterStun( before, state.raged );
		if (after == before) return;
		Level.set( cell, after );
		GameScene.updateMap( cell );
		Dungeon.observe();
		boolean seen = Dungeon.level.heroFOV[cell];
		if (seen) {
			CellEmitter.get( cell ).burst( Speck.factory( Speck.ROCK ), after == Terrain.STATUE_SP ? 4 : 10 );
			GLog.w( Messages.get( this, after == Terrain.STATUE_SP ? "crack" : "shatter" ) );
		}
	}
}
