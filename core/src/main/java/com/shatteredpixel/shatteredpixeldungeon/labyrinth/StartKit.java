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

import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.QuickSlot;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Waterskin;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.VelvetPouch;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfIdentify;

import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;

import java.util.LinkedHashMap;

//What a new hero starts with. It replaces HeroClass.initHero: the hero has no class, no talents,
//the old sword and cloth armour, the basics and no gold. The class stays Shattered's placeholder
//(Rogue) underneath; StartState.classChosen says the hero has not really picked one.
class StartKit {

	static void initHero( Hero hero ) {
		Labyrinth.start.classChosen = false;
		clearTalents( hero );

		Dungeon.gold = StartRules.STARTING_GOLD;

		Waterskin waterskin = null;
		for (String key : StartRules.kitItems()) {
			Item item = StartItems.make( key );
			if (Challenges.isItemBlocked( item )) continue;
			item.collect();
			if (item instanceof VelvetPouch) Dungeon.LimitedDrops.VELVET_POUCH.drop();
			if (item instanceof Waterskin) waterskin = (Waterskin) item;
		}

		Item sword = StartItems.make( StartRules.WEAPON );
		sword.identify();
		hero.belongings.weapon = (Weapon) sword;
		hero.belongings.weapon.activate( hero );

		Item cloth = StartItems.make( StartRules.ARMOR );
		cloth.identify();
		hero.belongings.armor = (Armor) cloth;

		new ScrollOfIdentify().identify();

		if (waterskin != null && SPDSettings.quickslotWaterskin()) {
			for (int s = 0; s < QuickSlot.SIZE; s++) {
				if (Dungeon.quickslot.getItem( s ) == null) {
					Dungeon.quickslot.setSlot( s, waterskin );
					break;
				}
			}
		}
	}

	//Four empty talent tiers: the hero has no talents to spend points on until a class is picked.
	static void clearTalents( Hero hero ) {
		hero.talents.clear();
		while (hero.talents.size() < Talent.MAX_TALENT_TIERS) {
			hero.talents.add( new LinkedHashMap<Talent, Integer>() );
		}
	}
}
