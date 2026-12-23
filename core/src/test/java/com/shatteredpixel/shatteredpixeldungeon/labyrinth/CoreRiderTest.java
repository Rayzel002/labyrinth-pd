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

import org.junit.jupiter.api.Test;

class CoreRiderTest {

	@Test
	void everySourceMapsToItsRider() {
		assertEquals( CoreRider.FERAL, CoreRider.of( EssenceSource.RAT ) );
		assertEquals( CoreRider.FERAL, CoreRider.of( EssenceSource.ALBINO ) );
		assertEquals( CoreRider.VENOM, CoreRider.of( EssenceSource.SNAKE ) );
		assertEquals( CoreRider.CUNNING, CoreRider.of( EssenceSource.GNOLL ) );
		assertEquals( CoreRider.CUNNING, CoreRider.of( EssenceSource.GNOLL_EXILE ) );
		assertEquals( CoreRider.SWIFT, CoreRider.of( EssenceSource.CRAB ) );
		assertEquals( CoreRider.SWIFT, CoreRider.of( EssenceSource.HERMIT_CRAB ) );
		assertEquals( CoreRider.CLING, CoreRider.of( EssenceSource.LAMPREY ) );
		assertEquals( CoreRider.PINNED, CoreRider.of( EssenceSource.RAM_BEETLE ) );
		assertEquals( CoreRider.BLOOD_MEAL, CoreRider.of( EssenceSource.BRAND_TICK ) );
	}

	@Test
	void unbuiltFamiliesHaveNoRider() {
		assertEquals( CoreRider.NONE, CoreRider.of( EssenceSource.SWARM ) );
		assertEquals( CoreRider.NONE, CoreRider.of( EssenceSource.SLIME ) );
		assertEquals( CoreRider.NONE, CoreRider.of( EssenceSource.CAUSTIC_SLIME ) );
		assertEquals( CoreRider.NONE, CoreRider.of( EssenceSource.GOO ) );
		assertEquals( CoreRider.NONE, CoreRider.of( (EssenceSource) null ) );
	}

	@Test
	void everySourceHasAMapping() {
		for (EssenceSource source : EssenceSource.values()) {
			assertTrue( CoreRider.of( source ) != null );
		}
	}

	@Test
	void theCoreItselfNeverCarriesARider() {
		EssenceSlot core = new EssenceSlot( EssenceType.RAT_GREY, null );
		assertEquals( CoreRider.NONE, CoreRider.of( core ) );
		assertFalse( CoreRider.strong( core ) );
	}

	@Test
	void aLaterSlotCarriesTheRiderOfTheCoreItWasAbsorbedAfter() {
		EssenceSlot later = new EssenceSlot( EssenceType.CRAB_GREEN, EssenceType.SNAKE_GREEN );
		assertEquals( CoreRider.VENOM, CoreRider.of( later ) );
		assertFalse( CoreRider.strong( later ) );
	}

	@Test
	void rareCoresGiveTheStrongRider() {
		EssenceSlot later = new EssenceSlot( EssenceType.CRAB_GREEN, EssenceType.GNOLL_EXILE );
		assertEquals( CoreRider.CUNNING, CoreRider.of( later ) );
		assertTrue( CoreRider.strong( later ) );
	}

	@Test
	void nullSlotHasNoRider() {
		assertEquals( CoreRider.NONE, CoreRider.of( (EssenceSlot) null ) );
		assertFalse( CoreRider.strong( null ) );
	}

	@Test
	void firesTruthTable() {
		assertTrue( CoreRider.FERAL.fires( CoreRider.Trigger.KILL ) );
		assertFalse( CoreRider.FERAL.fires( CoreRider.Trigger.TOUCH ) );
		assertTrue( CoreRider.VENOM.fires( CoreRider.Trigger.TOUCH ) );
		assertFalse( CoreRider.VENOM.fires( CoreRider.Trigger.KILL ) );
		assertTrue( CoreRider.CUNNING.fires( CoreRider.Trigger.DETONATE ) );
		assertTrue( CoreRider.CUNNING.fires( CoreRider.Trigger.KILL ) );
		assertFalse( CoreRider.CUNNING.fires( CoreRider.Trigger.ACTIVE_END ) );
		assertTrue( CoreRider.SWIFT.fires( CoreRider.Trigger.ACTIVE_END ) );
		assertFalse( CoreRider.SWIFT.fires( CoreRider.Trigger.HOLDING ) );
		assertTrue( CoreRider.CLING.fires( CoreRider.Trigger.HOLDING ) );
		assertFalse( CoreRider.CLING.fires( CoreRider.Trigger.TOUCH ) );
		assertTrue( CoreRider.PINNED.fires( CoreRider.Trigger.TOUCH ) );
		assertTrue( CoreRider.BLOOD_MEAL.fires( CoreRider.Trigger.TOUCH ) );
		for (CoreRider.Trigger trigger : CoreRider.Trigger.values()) {
			assertFalse( CoreRider.NONE.fires( trigger ) );
		}
	}
}
