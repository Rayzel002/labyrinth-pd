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

import com.shatteredpixel.shatteredpixeldungeon.labyrinth.PowerLedger.Kind;
import com.watabou.utils.Bundle;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PowerLedgerTest {

	private static int[] noExtra() {
		return new int[Kind.values().length];
	}

	private static int[] extra( Kind kind, int n ) {
		int[] extra = noExtra();
		extra[kind.ordinal()] = n;
		return extra;
	}

	// ---- upgrade scrolls and strength potions ----

	@Test
	void freshLedgerPresentsShatteredCounts() {
		PowerLedger ledger = new PowerLedger();

		assertEquals( 0, ledger.presentedCount( Kind.UPGRADE, 0 ) );
		assertEquals( 0, ledger.presentedCount( Kind.STRENGTH, 0 ) );
		assertEquals( 3, ledger.presentedCount( Kind.UPGRADE, 1 ) );
		assertEquals( 2, ledger.presentedCount( Kind.STRENGTH, 1 ) );
	}

	@Test
	void spawnsAreRecordedPerRegion() {
		PowerLedger ledger = new PowerLedger();
		ledger.recordSpawn( Kind.UPGRADE, 0, 1 );
		ledger.recordSpawn( Kind.UPGRADE, 0, 1 );
		ledger.recordSpawn( Kind.STRENGTH, 1, 1 );

		assertEquals( 2, ledger.presentedCount( Kind.UPGRADE, 0 ) );
		assertEquals( 3, ledger.presentedCount( Kind.UPGRADE, 1 ) );
		assertEquals( 3, ledger.presentedCount( Kind.STRENGTH, 1 ) );
		assertEquals( 0, ledger.presentedCount( Kind.STRENGTH, 0 ) );
	}

	@Test
	void reshuffleClaimsWhatIsNoLongerLying() {
		PowerLedger ledger = new PowerLedger();
		ledger.recordSpawn( Kind.UPGRADE, 0, 3 );
		ledger.setLying( Kind.UPGRADE, 2, 1 );

		ledger.reshuffle( 0, noExtra() );

		assertEquals( 2, ledger.claimed( Kind.UPGRADE, 0 ) );
		assertEquals( 2, ledger.presentedCount( Kind.UPGRADE, 0 ) );
	}

	@Test
	void unclaimedItemsAreOfferedAgainAfterReshuffle() {
		PowerLedger ledger = new PowerLedger();
		ledger.recordSpawn( Kind.STRENGTH, 0, 2 );
		ledger.setLying( Kind.STRENGTH, 3, 2 );

		ledger.reshuffle( 0, noExtra() );

		assertEquals( 0, ledger.claimed( Kind.STRENGTH, 0 ) );
		assertEquals( 0, ledger.presentedCount( Kind.STRENGTH, 0 ) );
		assertEquals( 0, ledger.lying( Kind.STRENGTH, 3 ) );
	}

	@Test
	void claimedNeverExceedsQuotaEvenIfLyingIsMiscounted() {
		PowerLedger ledger = new PowerLedger();
		ledger.recordSpawn( Kind.UPGRADE, 0, 5 );
		ledger.reshuffle( 0, noExtra() );
		assertEquals( 3, ledger.claimed( Kind.UPGRADE, 0 ) );

		PowerLedger other = new PowerLedger();
		other.recordSpawn( Kind.UPGRADE, 0, 1 );
		other.setLying( Kind.UPGRADE, 1, 4 );
		other.reshuffle( 0, noExtra() );
		assertEquals( 0, other.claimed( Kind.UPGRADE, 0 ) );
	}

	@Test
	void lyingCountForAFloorIsReplacedNotAdded() {
		PowerLedger ledger = new PowerLedger();
		ledger.recordSpawn( Kind.UPGRADE, 0, 3 );
		ledger.setLying( Kind.UPGRADE, 2, 2 );
		ledger.setLying( Kind.UPGRADE, 2, 1 );

		assertEquals( 1, ledger.lying( Kind.UPGRADE, 2 ) );
		ledger.reshuffle( 0, noExtra() );
		assertEquals( 2, ledger.claimed( Kind.UPGRADE, 0 ) );
	}

	@Test
	void extraLyingFromRemainsAndChasmCounts() {
		PowerLedger ledger = new PowerLedger();
		ledger.recordSpawn( Kind.UPGRADE, 0, 3 );
		ledger.setLying( Kind.UPGRADE, 1, 1 );

		ledger.reshuffle( 0, extra( Kind.UPGRADE, 1 ) );

		assertEquals( 1, ledger.claimed( Kind.UPGRADE, 0 ) );
	}

	@Test
	void lyingBeyondSpawnedNeverUnclaimsEarlierClaims() {
		PowerLedger ledger = new PowerLedger();
		ledger.recordSpawn( Kind.UPGRADE, 0, 3 );
		ledger.setLying( Kind.UPGRADE, 2, 1 );
		ledger.reshuffle( 0, noExtra() );
		ledger.recordSpawn( Kind.UPGRADE, 0, 1 );
		ledger.setLying( Kind.UPGRADE, 3, 3 );

		ledger.reshuffle( 0, noExtra() );

		assertEquals( 2, ledger.claimed( Kind.UPGRADE, 0 ) );
	}

	@Test
	void oldSaveDoesNotClaimUnseenScrollsAtTheFirstReshuffle() {
		PowerLedger ledger = new PowerLedger();
		ledger.migrateFrom( 3, 2 );

		ledger.reshuffle( 0, noExtra() );

		assertEquals( 0, ledger.claimed( Kind.UPGRADE, 0 ) );
		assertEquals( 0, ledger.claimed( Kind.STRENGTH, 0 ) );
		assertEquals( 0, ledger.presentedCount( Kind.UPGRADE, 0 ) );

		ledger.recordSpawn( Kind.UPGRADE, 0, 3 );
		ledger.setLying( Kind.UPGRADE, 1, 1 );
		ledger.reshuffle( 0, noExtra() );
		assertEquals( 2, ledger.claimed( Kind.UPGRADE, 0 ) );
	}

	@Test
	void lyingInOtherRegionsIsKeptAtReshuffle() {
		PowerLedger ledger = new PowerLedger();
		ledger.recordSpawn( Kind.UPGRADE, 1, 1 );
		ledger.setLying( Kind.UPGRADE, 7, 1 );

		ledger.reshuffle( 0, noExtra() );

		assertEquals( 1, ledger.lying( Kind.UPGRADE, 7 ) );
	}

	@Test
	void oldSaveMigratesFromLimitedDropCounts() {
		PowerLedger ledger = new PowerLedger();
		ledger.migrateFrom( 5, 1 );

		assertEquals( 3, ledger.spawned( Kind.UPGRADE, 0 ) );
		assertEquals( 2, ledger.spawned( Kind.UPGRADE, 1 ) );
		assertEquals( 0, ledger.spawned( Kind.UPGRADE, 2 ) );
		assertEquals( 1, ledger.spawned( Kind.STRENGTH, 0 ) );
		assertEquals( 5, ledger.presentedCount( Kind.UPGRADE, 1 ) );
	}

	@Test
	void ledgerSurvivesSaveAndLoad() {
		PowerLedger ledger = new PowerLedger();
		ledger.recordSpawn( Kind.UPGRADE, 0, 3 );
		ledger.setLying( Kind.UPGRADE, 2, 1 );
		ledger.reshuffle( 0, noExtra() );
		ledger.recordSpawn( Kind.STRENGTH, 0, 1 );
		ledger.setLying( Kind.STRENGTH, 4, 1 );
		ledger.setLying( Kind.RING, 6, 1 );

		Bundle bundle = new Bundle();
		ledger.storeInBundle( bundle );
		PowerLedger loaded = new PowerLedger();
		loaded.restoreFromBundle( bundle );

		assertEquals( 2, loaded.claimed( Kind.UPGRADE, 0 ) );
		assertEquals( 1, loaded.spawned( Kind.STRENGTH, 0 ) );
		assertEquals( 1, loaded.lying( Kind.STRENGTH, 4 ) );
		assertEquals( 1, loaded.lying( Kind.RING, 6 ) );
		assertTrue( loaded.isCapped( 0 ) );
		assertFalse( loaded.isCapped( 1 ) );
	}

	@Test
	void emptyBundleGivesFreshLedger() {
		PowerLedger ledger = new PowerLedger();
		ledger.recordSpawn( Kind.UPGRADE, 0, 2 );

		ledger.restoreFromBundle( new Bundle() );

		assertEquals( 0, ledger.spawned( Kind.UPGRADE, 0 ) );
	}

	// ---- permanent gear ----

	@Test
	void gearIsUnlimitedInCycleZero() {
		PowerLedger ledger = new PowerLedger();

		assertFalse( ledger.isCapped( 0 ) );
		assertEquals( Integer.MAX_VALUE, ledger.gearAllowance( Kind.WEAPON, 1 ) );
	}

	@Test
	void gearIsNeverCountedAsSpawned() {
		PowerLedger ledger = new PowerLedger();
		ledger.recordSpawn( Kind.WEAPON, 0, 3 );

		assertEquals( 0, ledger.spawned( Kind.WEAPON, 0 ) );
		assertEquals( 0, ledger.limit( Kind.WEAPON, 0 ) );
	}

	@Test
	void everyLaterCycleGivesNoGear() {
		PowerLedger ledger = new PowerLedger();
		for (Kind kind : Kind.values()) {
			if (!kind.isGear()) continue;
			for (int depth = 1; depth <= 5; depth++) {
				assertEquals( Integer.MAX_VALUE, ledger.gearAllowance( kind, depth ) );
			}
		}
		ledger.reshuffle( 0, noExtra() );
		ledger.reshuffle( 0, noExtra() );

		for (Kind kind : Kind.values()) {
			for (int depth = 1; depth <= 5; depth++) {
				assertEquals( 0, ledger.gearAllowance( kind, depth ) );
			}
		}
	}

	@Test
	void anUnchosenCrystalItemLyingAtReshuffleGivesNothingNextCycle() {
		PowerLedger ledger = new PowerLedger();
		ledger.recordSpawn( Kind.RING, 0, 2 );
		ledger.setLying( Kind.RING, 3, 1 );

		ledger.reshuffle( 0, noExtra() );

		assertEquals( 0, ledger.gearAllowance( Kind.RING, 3 ) );
		assertEquals( 0, ledger.gearAllowance( Kind.RING, 1 ) );
		assertEquals( 0, ledger.gearAllowance( Kind.RING, 5 ) );
	}

	@Test
	void gearInRemainsAndChasmIsNotBroughtBack() {
		PowerLedger ledger = new PowerLedger();

		ledger.reshuffle( 0, extra( Kind.ARTIFACT, 1 ) );

		assertEquals( 0, ledger.gearAllowance( Kind.ARTIFACT, 2 ) );
	}

	@Test
	void upgradeAndStrengthQuotaIsUnchangedByTheGearRule() {
		PowerLedger ledger = new PowerLedger();
		ledger.recordSpawn( Kind.UPGRADE, 0, 3 );
		ledger.recordSpawn( Kind.STRENGTH, 0, 2 );
		ledger.setLying( Kind.UPGRADE, 2, 1 );
		ledger.setLying( Kind.STRENGTH, 3, 1 );

		ledger.reshuffle( 0, noExtra() );

		assertEquals( 2, ledger.claimed( Kind.UPGRADE, 0 ) );
		assertEquals( 1, ledger.claimed( Kind.STRENGTH, 0 ) );
		assertEquals( 2, ledger.presentedCount( Kind.UPGRADE, 0 ) );
		assertEquals( 3, ledger.limit( Kind.UPGRADE, 0 ) );
		assertEquals( 2, ledger.limit( Kind.STRENGTH, 0 ) );
	}

	@Test
	void reshuffleCapsAnUntrackedRegionAtItsFirstReshuffle() {
		PowerLedger ledger = new PowerLedger();
		ledger.migrateFrom( 3, 2 );
		assertFalse( ledger.isCapped( 0 ) );
		assertEquals( Integer.MAX_VALUE, ledger.gearAllowance( Kind.WEAPON, 1 ) );

		ledger.reshuffle( 0, noExtra() );

		assertTrue( ledger.isCapped( 0 ) );
		assertEquals( 0, ledger.gearAllowance( Kind.WEAPON, 1 ) );
	}

	@Test
	void capFromCapsExactlyTheRegionsThatWereReshuffled() {
		PowerLedger ledger = new PowerLedger();

		ledger.capFrom( new int[] { 2, 0, 1 } );

		assertTrue( ledger.isCapped( 0 ) );
		assertFalse( ledger.isCapped( 1 ) );
		assertTrue( ledger.isCapped( 2 ) );
		assertFalse( ledger.isCapped( 3 ) );
		assertEquals( 0, ledger.gearAllowance( Kind.WAND, 1 ) );
		assertEquals( Integer.MAX_VALUE, ledger.gearAllowance( Kind.WAND, 6 ) );
	}

	@Test
	void capFromIgnoresNullAndLongArraysAndNeverUncaps() {
		PowerLedger ledger = new PowerLedger();
		ledger.reshuffle( 1, noExtra() );

		ledger.capFrom( null );
		ledger.capFrom( new int[] { 0, 0, 0, 0, 0, 0, 0, 0, 0, 5 } );

		assertTrue( ledger.isCapped( 1 ) );
		assertFalse( ledger.isCapped( 0 ) );
	}

	@Test
	void cappedFlagSurvivesSaveAndLoadAfterCapFrom() {
		PowerLedger ledger = new PowerLedger();
		ledger.capFrom( new int[] { 1 } );
		Bundle bundle = new Bundle();
		ledger.storeInBundle( bundle );
		PowerLedger loaded = new PowerLedger();
		loaded.restoreFromBundle( bundle );

		assertTrue( loaded.isCapped( 0 ) );
	}

	@Test
	void goldPilesExistOnlyInTheFirstLayout() {
		assertTrue( RegionRules.goldPilesAllowed( 0 ) );
		assertFalse( RegionRules.goldPilesAllowed( 1 ) );
		assertFalse( RegionRules.goldPilesAllowed( 7 ) );
		assertTrue( RegionRules.goldPilesAllowed( -1 ) );
	}

	@Test
	void outOfRangeRegionsAndDepthsAreIgnored() {
		PowerLedger ledger = new PowerLedger();
		ledger.recordSpawn( Kind.UPGRADE, -1, 1 );
		ledger.recordSpawn( Kind.UPGRADE, 9, 1 );
		ledger.setLying( Kind.UPGRADE, 0, 1 );
		ledger.setLying( Kind.UPGRADE, 99, 1 );
		ledger.reshuffle( -1, noExtra() );

		assertEquals( 0, ledger.lying( Kind.UPGRADE, 99 ) );
		assertEquals( 0, ledger.presentedCount( Kind.UPGRADE, -1 ) );
		assertFalse( ledger.isCapped( -1 ) );
		assertEquals( 0, ledger.gearAllowance( Kind.WEAPON, 0 ) );
	}
}
