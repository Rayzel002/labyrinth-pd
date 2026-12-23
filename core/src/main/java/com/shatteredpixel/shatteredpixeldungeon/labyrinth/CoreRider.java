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

//The rider a core gives to every essence absorbed after it (slots 2 and up). The core's own active never
//carries it. Fixed when the later essence is absorbed (EssenceSlot.coreAtAbsorb). Pure data.
public enum CoreRider {

	NONE, FERAL, VENOM, CUNNING, SWIFT, CLING, PINNED, BLOOD_MEAL;

	//What can set a rider off. The glue decides when each happens; this says which rider listens to which.
	public enum Trigger {
		//an active has just finished
		ACTIVE_END,
		//a monster died while the active was running
		KILL,
		//the active reached an enemy
		TOUCH,
		//brands were cashed in
		DETONATE,
		//an active was used while the hero holds an enemy
		HOLDING
	}

	//The rider a core of this source gives. Families that are not built yet give none.
	public static CoreRider of( EssenceSource source ) {
		if (source == null) return NONE;
		switch (source) {
			case RAT:
			case ALBINO:
				return FERAL;
			case SNAKE:
				return VENOM;
			case GNOLL:
			case GNOLL_EXILE:
				return CUNNING;
			case CRAB:
			case HERMIT_CRAB:
				return SWIFT;
			case LAMPREY:
				return CLING;
			case RAM_BEETLE:
				return PINNED;
			case BRAND_TICK:
				return BLOOD_MEAL;
			default:
				return NONE;
		}
	}

	//The rider this slot's actives carry: that of the core it was absorbed after. The core itself has none.
	public static CoreRider of( EssenceSlot slot ) {
		if (slot == null || slot.coreAtAbsorb() == null) return NONE;
		return of( slot.coreAtAbsorb().source() );
	}

	//True when the slot's core was a rare form: the strong version of the rider.
	public static boolean strong( EssenceSlot slot ) {
		return slot != null && slot.coreAtAbsorb() != null && slot.coreAtAbsorb().source().strongRider();
	}

	//The text key stem: blood_meal.
	public String id() {
		return name().toLowerCase( java.util.Locale.ENGLISH );
	}

	public boolean fires( Trigger trigger ) {
		switch (this) {
			case FERAL:
				return trigger == Trigger.KILL;
			case VENOM:
			case PINNED:
			case BLOOD_MEAL:
				return trigger == Trigger.TOUCH;
			case CUNNING:
				return trigger == Trigger.DETONATE || trigger == Trigger.KILL;
			case SWIFT:
				return trigger == Trigger.ACTIVE_END;
			case CLING:
				return trigger == Trigger.HOLDING;
			default:
				return false;
		}
	}
}
