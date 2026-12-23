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

import com.watabou.utils.Bundle;

import org.junit.jupiter.api.Test;

//Rend's two modes, the pool refund, granted momentum and the core's x1.5.
class RakeAndGrantTest {

	@Test
	void rendOnAnUnbrandedEnemyRakes() {
		assertEquals( BrandRules.RendMode.RAKE, BrandRules.rendMode( 0 ) );
		assertEquals( BrandRules.RendMode.RAKE, BrandRules.rendMode( -1 ) );
		assertEquals( 2, BrandRules.RAKE_BRANDS );
	}

	@Test
	void rendOnABrandedEnemyDetonates() {
		assertEquals( BrandRules.RendMode.DETONATE, BrandRules.rendMode( 1 ) );
		assertEquals( BrandRules.RendMode.DETONATE, BrandRules.rendMode( 9 ) );
		assertEquals( 5, BrandRules.detonateDamage( BrandFamily.GNOLL, 1 ) );
	}

	@Test
	void poolRefundNeverExceedsTheMax() {
		EssencePool pool = new EssencePool();
		assertTrue( pool.trySpend( 6 ) );
		assertEquals( 4, pool.points() );
		assertEquals( 3, pool.refund( 3, 10 ) );
		assertEquals( 7, pool.points() );
		assertEquals( 3, pool.refund( 9, 10 ) );
		assertEquals( 10, pool.points() );
		assertEquals( 0, pool.refund( 2, 10 ) );
		assertEquals( 0, pool.refund( -2, 10 ) );
		assertEquals( 10, pool.points() );
	}

	@Test
	void poolRefundSurvivesABundleRoundTrip() {
		EssencePool pool = new EssencePool();
		pool.trySpend( 5 );
		pool.refund( 2, 10 );
		Bundle bundle = new Bundle();
		pool.storeInBundle( bundle );
		EssencePool back = new EssencePool();
		back.restoreFromBundle( bundle );
		assertEquals( 7, back.points() );
	}

	@Test
	void grantedMomentumAddsAndCapsAtFive() {
		assertEquals( 2, MomentumRules.grant( 0, 2 ) );
		assertEquals( 5, MomentumRules.grant( 4, 3 ) );
		assertEquals( 5, MomentumRules.grant( 5, 2 ) );
		assertEquals( 3, MomentumRules.grant( 3, 0 ) );
		assertEquals( 3, MomentumRules.grant( 3, -2 ) );
		assertEquals( 0, MomentumRules.grant( -1, 0 ) );
	}

	@Test
	void coreStatsCountOneAndAHalf() {
		assertEquals( 2, EssenceStatRules.coreValue( 1 ) );
		assertEquals( 3, EssenceStatRules.coreValue( 2 ) );
		assertEquals( 11, EssenceStatRules.coreValue( 7 ) );
		assertEquals( 0, EssenceStatRules.coreValue( 0 ) );
		assertEquals( -1, EssenceStatRules.coreValue( -1 ) );
		assertEquals( -3, EssenceStatRules.coreValue( -2 ) );
	}

	@Test
	void totalStatsBoostOnlySlotZero() {
		EssenceState state = new EssenceState();
		state.absorb( EssenceType.RAT_GREY, 3 );
		EssenceStats core = EssenceBalance.statsOf( EssenceType.RAT_GREY );
		assertEquals( core.coreBoosted(), state.totalStats() );
		assertEquals( core.coreBoosted(), state.effectiveStats( 0 ) );
		state.absorb( EssenceType.SNAKE_GREEN, 3 );
		EssenceStats snake = EssenceBalance.statsOf( EssenceType.SNAKE_GREEN );
		assertEquals( core.coreBoosted().plus( snake ), state.totalStats() );
		assertEquals( snake, state.effectiveStats( 1 ) );
	}

	@Test
	void usesMomentumWhenALaterSlotCarriesSwift() {
		EssenceState state = new EssenceState();
		state.absorb( EssenceType.CRAB_GREEN, 3 );
		state.absorb( EssenceType.GNOLL_TAN, 3 );
		assertTrue( state.slot( 1 ).coreAtAbsorb() != null );
		assertTrue( state.usesMomentum() );
		EssenceState plain = new EssenceState();
		plain.absorb( EssenceType.GNOLL_TAN, 3 );
		plain.absorb( EssenceType.GNOLL_GREY, 3 );
		assertFalse( plain.usesMomentum() );
	}

	@Test
	void slotsKeepTheirRiderCoreAcrossABundleRoundTrip() {
		EssenceState state = new EssenceState();
		state.absorb( EssenceType.LAMPREY_MOTTLED, 3 );
		state.absorb( EssenceType.GNOLL_TAN, 3 );
		Bundle bundle = new Bundle();
		state.storeInBundle( bundle );
		EssenceState back = new EssenceState();
		back.restoreFromBundle( bundle );
		assertEquals( CoreRider.CLING, CoreRider.of( back.slot( 1 ) ) );
		assertEquals( CoreRider.NONE, CoreRider.of( back.slot( 0 ) ) );
	}
}
