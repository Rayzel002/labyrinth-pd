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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import org.junit.jupiter.api.Test;

class HornfatherRulesTest {

	private static final int O = MomentumRules.OPEN;
	private static final int C = MomentumRules.CHAR;
	private static final int WL = MomentumRules.WALL;

	@Test
	void windUpRangeIsTwoToSix() {
		assertEquals( 2, HornfatherRules.WINDUP_MIN );
		assertEquals( 6, HornfatherRules.WINDUP_MAX );
		assertEquals( 3, HornfatherRules.BEST_MIN );
		assertEquals( 4, HornfatherRules.BEST_MAX );
		assertEquals( 8, HornfatherRules.MAX_CHARGE );
	}

	@Test
	void chargeBonusIsOnePerTileCappedAtSix() {
		assertEquals( 0, HornfatherRules.chargeBonus( 0 ) );
		assertEquals( 3, HornfatherRules.chargeBonus( 3 ) );
		assertEquals( 6, HornfatherRules.chargeBonus( 8 ) );
		assertEquals( 0, HornfatherRules.chargeBonus( -2 ) );
	}

	@Test
	void blockerIndexIsTheCellAfterTheLastMove() {
		MomentumRules.ChargePlan wall = MomentumRules.planCharge( new int[]{ O, O, O, O, WL }, 8 );
		assertEquals( MomentumRules.Outcome.WALL, wall.outcome );
		assertEquals( 3, wall.moved );
		assertEquals( 4, HornfatherRules.blockerIndex( wall ) );
		MomentumRules.ChargePlan hit = MomentumRules.planCharge( new int[]{ O, O, C }, 8 );
		assertEquals( -1, HornfatherRules.blockerIndex( hit ) );
	}

	@Test
	void pillarImpactOnlyWhenTheBlockerIsAPillar() {
		assertEquals( HornfatherRules.Impact.PILLAR, HornfatherRules.impact( MomentumRules.Outcome.WALL, true ) );
		assertEquals( HornfatherRules.Impact.WALL, HornfatherRules.impact( MomentumRules.Outcome.WALL, false ) );
	}

	@Test
	void hitStopAndEndAreNoImpact() {
		assertEquals( HornfatherRules.Impact.HIT, HornfatherRules.impact( MomentumRules.Outcome.HIT, false ) );
		assertEquals( HornfatherRules.Impact.NONE, HornfatherRules.impact( MomentumRules.Outcome.STOP, true ) );
		assertEquals( HornfatherRules.Impact.NONE, HornfatherRules.impact( MomentumRules.Outcome.END, false ) );
	}

	@Test
	void pillarStunsFourTurnsEvenInRage() {
		assertEquals( 3, HornfatherRules.stunTurns( HornfatherRules.Impact.PILLAR, false ) );
		assertEquals( 3, HornfatherRules.stunTurns( HornfatherRules.Impact.PILLAR, true ) );
	}

	@Test
	void wallStunsOneTurnEvenInRage() {
		assertEquals( 1, HornfatherRules.stunTurns( HornfatherRules.Impact.WALL, false ) );
		assertEquals( 1, HornfatherRules.stunTurns( HornfatherRules.Impact.WALL, true ) );
		assertEquals( 0, HornfatherRules.stunTurns( HornfatherRules.Impact.HIT, false ) );
		assertEquals( 0, HornfatherRules.stunTurns( HornfatherRules.Impact.NONE, false ) );
	}

	@Test
	void cooldownIsThreeThenOneInRage() {
		assertEquals( 2, HornfatherRules.cooldown( false ) );
		assertEquals( 1, HornfatherRules.cooldown( true ) );
	}

	@Test
	void rageStartsAtHalfHp() {
		assertTrue( HornfatherRules.raged( 25, 50 ) );
		assertFalse( HornfatherRules.raged( 26, 50 ) );
		assertTrue( HornfatherRules.raged( 1, 50 ) );
	}

	@Test
	void previewRunsPastTheHeroToThePillar() {
		int[] preview = HornfatherRules.previewKinds( new int[]{ O, C, O, WL } );
		assertEquals( O, preview[1] );
		assertEquals( WL, preview[3] );
		MomentumRules.ChargePlan plan = MomentumRules.planCharge( preview, HornfatherRules.MAX_CHARGE );
		assertEquals( MomentumRules.Outcome.WALL, plan.outcome );
		assertEquals( 2, plan.moved );
	}

	@Test
	void chargeIsGentlerThanGoosPump() {
		int maxCharge = 6 + HornfatherRules.chargeBonus( HornfatherRules.MAX_CHARGE );
		assertEquals( 12, maxCharge );
		assertTrue( maxCharge < 24 );
	}

	@Test
	void windedAfterAChargeThatHitsOrEndsInOpenFloor() {
		assertTrue( HornfatherRules.windedAfter( HornfatherRules.Impact.HIT ) );
		assertTrue( HornfatherRules.windedAfter( HornfatherRules.Impact.NONE ) );
	}

	@Test
	void notWindedAfterAPillarOrWall() {
		assertFalse( HornfatherRules.windedAfter( HornfatherRules.Impact.PILLAR ) );
		assertFalse( HornfatherRules.windedAfter( HornfatherRules.Impact.WALL ) );
	}

	@Test
	void windedLastsOneTurnAndZeroesDefence() {
		assertEquals( 1, HornfatherRules.WINDED_TURNS );
		assertEquals( 0, HornfatherRules.defence( 6, true ) );
		assertEquals( 6, HornfatherRules.defence( 6, false ) );
	}

	@Test
	void pillarsOnlyCrackInRage() {
		assertEquals( Terrain.STATUE, HornfatherRules.pillarAfterStun( Terrain.STATUE, false ) );
		assertEquals( Terrain.STATUE_SP, HornfatherRules.pillarAfterStun( Terrain.STATUE_SP, false ) );
	}

	@Test
	void ragedStunCracksAWholePillarThenBreaksIt() {
		assertEquals( Terrain.STATUE_SP, HornfatherRules.pillarAfterStun( Terrain.STATUE, true ) );
		assertEquals( Terrain.EMPTY_DECO, HornfatherRules.pillarAfterStun( Terrain.STATUE_SP, true ) );
	}

	@Test
	void brokenPillarIsPassableAndOtherTerrainIsUntouched() {
		int rubble = HornfatherRules.pillarAfterStun( Terrain.STATUE_SP, true );
		assertTrue( ( Terrain.flags[rubble] & Terrain.PASSABLE ) != 0 );
		assertFalse( ( Terrain.flags[rubble] & Terrain.SOLID ) != 0 );
		assertEquals( Terrain.WALL, HornfatherRules.pillarAfterStun( Terrain.WALL, true ) );
		assertEquals( Terrain.EMPTY, HornfatherRules.pillarAfterStun( Terrain.EMPTY, true ) );
	}
}
