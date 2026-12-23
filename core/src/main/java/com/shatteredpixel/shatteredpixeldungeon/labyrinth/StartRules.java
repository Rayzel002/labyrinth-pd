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

//Pure rules for how a new character starts: no class, some gold and the basics.
//No engine imports, so they are unit-tested.
public class StartRules {

	//false only for debugging: a new game then starts with the picked class's kit as in Shattered
	public static final boolean STARTS_CLASSLESS = true;

	//true: New Game goes straight to the town, the hero select screen only flashes by.
	//The class is a placeholder while characters start classless.
	public static final boolean SKIP_HERO_SELECT = true;

	//Skipping the select screen ends Shattered's first-run intro at once. The intro hides the
	//toolbar and only ends on the depth-1 guide page, which the town never reaches; our mentor
	//and guide pages teach instead. (rankedRuns kept for the select screen's own rule.)
	public static boolean clearsIntro( int rankedRuns ) {
		return SKIP_HERO_SELECT || rankedRuns > 0;
	}

	//Nothing is for sale yet (ShopStock.OPEN), so a new hero has no gold.
	public static final int STARTING_GOLD = 0;

	//Every character enters with the old sword equipped and cloth armour worn (Ray, 2026-12-23).
	public static final String WEAPON = "WornShortsword";
	public static final String ARMOR = "ClothArmor";

	//What a new hero carries besides the weapon and armour, by item class name: water, the pouch and one ration.
	public static String[] kitItems() {
		return new String[]{ "Waterskin", "VelvetPouch", "Food" };
	}

	//classChosen is the saved flag; a hero without a class has not picked one yet.
	public static boolean isClassless( boolean classChosen ) {
		return !classChosen;
	}
}
