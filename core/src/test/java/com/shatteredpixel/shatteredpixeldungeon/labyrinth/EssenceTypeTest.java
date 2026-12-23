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

import static com.shatteredpixel.shatteredpixeldungeon.labyrinth.EssenceStat.ACCURACY;
import static com.shatteredpixel.shatteredpixeldungeon.labyrinth.EssenceStat.ARMOR;
import static com.shatteredpixel.shatteredpixeldungeon.labyrinth.EssenceStat.DAMAGE;
import static com.shatteredpixel.shatteredpixeldungeon.labyrinth.EssenceStat.EVASION;
import static com.shatteredpixel.shatteredpixeldungeon.labyrinth.EssenceStat.HP;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

class EssenceTypeTest {

	private static final String[] IDS = {
			"RAT_GREY", "RAT_BROWN", "RAT_ALBINO", "SNAKE_GREEN", "SNAKE_BANDED", "GNOLL_TAN", "GNOLL_GREY",
			"GNOLL_EXILE", "CRAB_GREEN", "CRAB_RED", "CRAB_HERMIT", "SWARM_BLACK", "SWARM_GREEN",
			"SLIME_GREEN", "SLIME_BLUE", "SLIME_CAUSTIC", "GOO_RAINBOW", "LAMPREY_MOTTLED", "RAM_BEETLE_BROWN", "TICK_RUST" };

	@Test
	void firstTwentyIdsExact() {
		EssenceType[] values = EssenceType.values();
		assertEquals( 32, values.length );
		for (int i = 0; i < IDS.length; i++) {
			assertEquals( IDS[i], values[i].id() );
		}
	}

	@Test
	void idsRoundTrip() {
		for (EssenceType type : EssenceType.values()) {
			assertSame( type, EssenceType.fromId( type.id() ) );
		}
	}

	@Test
	void unknownIdIsNull() {
		assertNull( EssenceType.fromId( "NOT_A_TYPE" ) );
		assertNull( EssenceType.fromId( "" ) );
		assertNull( EssenceType.fromId( null ) );
	}

	@Test
	void legacyIdsAreUnknown() {
		for (String v1 : new String[]{ "RAT", "GNOLL", "SNAKE", "CRAB", "SWARM", "SLIME", "ALBINO", "HERMIT_CRAB", "CAUSTIC_SLIME", "GOO", "LAMPREY", "RAM_BEETLE" }) {
			assertNull( EssenceType.fromId( v1 ), v1 );
		}
	}

	@Test
	void variantsMatchSet() {
		assertEquals( List.of( EssenceType.RAT_GREY, EssenceType.RAT_BROWN ), EssenceSource.RAT.variants() );
		assertEquals( List.of( EssenceType.SNAKE_GREEN, EssenceType.SNAKE_BANDED ), EssenceSource.SNAKE.variants() );
		assertEquals( List.of( EssenceType.GNOLL_TAN, EssenceType.GNOLL_GREY ), EssenceSource.GNOLL.variants() );
		assertEquals( List.of( EssenceType.CRAB_GREEN, EssenceType.CRAB_RED ), EssenceSource.CRAB.variants() );
		assertEquals( List.of( EssenceType.SWARM_BLACK, EssenceType.SWARM_GREEN ), EssenceSource.SWARM.variants() );
		assertEquals( List.of( EssenceType.SLIME_GREEN, EssenceType.SLIME_BLUE ), EssenceSource.SLIME.variants() );
		assertEquals( List.of( EssenceType.RAT_ALBINO ), EssenceSource.ALBINO.variants() );
		assertEquals( List.of( EssenceType.GNOLL_EXILE ), EssenceSource.GNOLL_EXILE.variants() );
		assertEquals( List.of( EssenceType.CRAB_HERMIT ), EssenceSource.HERMIT_CRAB.variants() );
		assertEquals( List.of( EssenceType.SLIME_CAUSTIC ), EssenceSource.CAUSTIC_SLIME.variants() );
		assertEquals( List.of( EssenceType.GOO_RAINBOW ), EssenceSource.GOO.variants() );
		assertEquals( List.of( EssenceType.LAMPREY_MOTTLED ), EssenceSource.LAMPREY.variants() );
		assertEquals( List.of( EssenceType.RAM_BEETLE_BROWN ), EssenceSource.RAM_BEETLE.variants() );
		assertEquals( List.of( EssenceType.TICK_RUST ), EssenceSource.BRAND_TICK.variants() );
		for (EssenceType type : EssenceType.values()) {
			assertTrue( type.source().variants().contains( type ), type.id() );
		}
	}

	@Test
	void linesAndPenaltyMatchSet() {
		assertLines( EssenceType.RAT_GREY, EVASION, new EssenceStat[]{ HP } );
		assertLines( EssenceType.RAT_BROWN, null, new EssenceStat[]{ HP, ACCURACY } );
		assertLines( EssenceType.RAT_ALBINO, null, new EssenceStat[]{ HP, DAMAGE } );
		assertLines( EssenceType.SNAKE_GREEN, HP, new EssenceStat[]{ EVASION, EVASION } );
		assertLines( EssenceType.SNAKE_BANDED, null, new EssenceStat[]{ EVASION, EVASION } );
		assertLines( EssenceType.GNOLL_TAN, ARMOR, new EssenceStat[]{ ACCURACY } );
		assertLines( EssenceType.GNOLL_GREY, null, new EssenceStat[]{ DAMAGE, ACCURACY } );
		assertLines( EssenceType.GNOLL_EXILE, null, new EssenceStat[]{ ACCURACY, DAMAGE } );
		assertLines( EssenceType.CRAB_GREEN, EVASION, new EssenceStat[]{ ARMOR, ARMOR } );
		assertLines( EssenceType.CRAB_RED, null, new EssenceStat[]{ EVASION, ACCURACY } );
		assertLines( EssenceType.CRAB_HERMIT, null, new EssenceStat[]{ ARMOR, ARMOR, HP } );
		assertLines( EssenceType.SWARM_BLACK, HP, new EssenceStat[]{ EVASION } );
		assertLines( EssenceType.SWARM_GREEN, null, new EssenceStat[]{ ACCURACY, EVASION } );
		assertLines( EssenceType.SLIME_GREEN, ACCURACY, new EssenceStat[]{ HP, HP } );
		assertLines( EssenceType.SLIME_BLUE, null, new EssenceStat[]{ HP, ARMOR } );
		assertLines( EssenceType.SLIME_CAUSTIC, null, new EssenceStat[]{ HP, HP, ARMOR } );
		assertLines( EssenceType.LAMPREY_MOTTLED, ARMOR, new EssenceStat[]{ HP, DAMAGE } );
		assertLines( EssenceType.RAM_BEETLE_BROWN, EVASION, new EssenceStat[]{ ARMOR, DAMAGE } );
		assertEquals( 3, EssenceType.GOO_RAINBOW.lines().size() );
		assertNull( EssenceType.GOO_RAINBOW.penalty() );
	}

	@Test
	void passivesAndActivesForGnollAndCrab() {
		assertEquals( EssencePassive.COIL, EssenceType.SNAKE_GREEN.passive() );
		assertEquals( List.of( EssenceActive.STRIKE ), EssenceType.SNAKE_GREEN.actives() );
		assertEquals( EssencePassive.FANG, EssenceType.SNAKE_BANDED.passive() );
		assertEquals( List.of( EssenceActive.CONSTRICT ), EssenceType.SNAKE_BANDED.actives() );
		assertEquals( EssencePassive.TRACKER, EssenceType.GNOLL_TAN.passive() );
		assertEquals( List.of( EssenceActive.BRAND_THROW ), EssenceType.GNOLL_TAN.actives() );
		assertEquals( EssencePassive.FINISHER, EssenceType.GNOLL_GREY.passive() );
		assertEquals( List.of( EssenceActive.REND ), EssenceType.GNOLL_GREY.actives() );
		assertEquals( List.of( EssenceActive.BRAND_THROW_WIDE ), EssenceType.GNOLL_EXILE.actives() );
		assertEquals( EssencePassive.TRACKER_WIDE, EssenceType.GNOLL_EXILE.passive() );
		assertEquals( EssencePassive.TICK_BITTEN, EssenceType.TICK_RUST.passive() );
		assertEquals( List.of( EssenceActive.BRAND_LAYING ), EssenceType.TICK_RUST.actives() );
		assertEquals( EssencePassive.HARD_SHELL, EssenceType.CRAB_GREEN.passive() );
		assertEquals( List.of( EssenceActive.PINCER ), EssenceType.CRAB_GREEN.actives() );
		assertEquals( EssencePassive.WHIRLWIND_STEP, EssenceType.CRAB_RED.passive() );
		assertEquals( List.of( EssenceActive.CLAW_RUSH ), EssenceType.CRAB_RED.actives() );
		assertEquals( List.of( EssenceActive.PINCER ), EssenceType.CRAB_HERMIT.actives() );
		assertEquals( EssencePassive.SUCTION, EssenceType.LAMPREY_MOTTLED.passive() );
		assertEquals( List.of( EssenceActive.LATCH ), EssenceType.LAMPREY_MOTTLED.actives() );
		assertEquals( EssencePassive.RUN_UP, EssenceType.RAM_BEETLE_BROWN.passive() );
		assertEquals( List.of( EssenceActive.MOMENTUM_CHARGE ), EssenceType.RAM_BEETLE_BROWN.actives() );
		assertEquals( 2, EssenceType.GOO_RAINBOW.actives().size() );
	}

	@Test
	void hornfatherAspectsAreEqualPair() {
		EssenceType charging = EssenceType.HORNFATHER_CHARGING;
		assertEquals( Arrays.asList( EssenceStat.DAMAGE, EssenceStat.ACCURACY ), charging.lines() );
		assertEquals( EssencePassive.RUN_UP, charging.passive() );
		assertEquals( List.of( EssenceActive.MOMENTUM_CHARGE ), charging.actives() );
		EssenceType bulwark = EssenceType.HORNFATHER_BULWARK;
		assertEquals( Arrays.asList( EssenceStat.ARMOR, EssenceStat.HP ), bulwark.lines() );
		assertEquals( EssencePassive.HARD_SHELL, bulwark.passive() );
		assertEquals( List.of( EssenceActive.BRACE ), bulwark.actives() );
	}

	private static void assertLines( EssenceType type, EssenceStat penalty,
			EssenceStat[] lines ) {
		assertEquals( Arrays.asList( lines ), type.lines(), type.id() );
		assertEquals( penalty, type.penalty(), type.id() );
	}

	@Test
	void ratPassivesAndActives() {
		assertEquals( EssencePassive.GNAWING, EssenceType.RAT_GREY.passive() );
		assertEquals( List.of( EssenceActive.BURROW ), EssenceType.RAT_GREY.actives() );
		assertEquals( EssencePassive.SCURRY, EssenceType.RAT_BROWN.passive() );
		assertEquals( List.of( EssenceActive.SWAP ), EssenceType.RAT_BROWN.actives() );
		assertEquals( EssencePassive.GNAWING, EssenceType.RAT_ALBINO.passive() );
		assertEquals( List.of( EssenceActive.DRAG ), EssenceType.RAT_ALBINO.actives() );
	}

	@Test
	void ratActivesCostAndTarget() {
		assertEquals( 3, EssenceActive.BURROW.cost );
		assertEquals( 2, EssenceActive.SWAP.cost );
		assertEquals( 2, EssenceActive.SWAP.range );
		assertEquals( 2, EssenceActive.DRAG.cost );
		assertEquals( EssenceActive.Target.ADJACENT, EssenceActive.DRAG.target );
	}
}
