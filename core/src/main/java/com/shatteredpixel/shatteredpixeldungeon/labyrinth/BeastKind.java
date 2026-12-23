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

//The six sacred beasts, one per lair, in lair order (DESIGN.md "Classes"). Pure data, so it is unit-tested.
//The id is used in text keys. route is the name of the hero class the beast leads to (a HeroClass constant).
//Every beast has the same placeholder body for now; the fights in slice 3 give each its own.
public enum BeastKind {

	HORNFATHER( "hornfather", "WARRIOR", EssenceType.HORNFATHER_CHARGING, EssenceType.HORNFATHER_BULWARK ),
	DROWNED_MOTHER( "drowned_mother", "CLERIC", EssenceType.DROWNED_LEECH, EssenceType.DROWNED_CLING ),
	HORNET_QUEEN( "hornet_queen", "HUNTRESS", EssenceType.HORNET_MARKED_PREY, EssenceType.HORNET_BLOOD_MEAL ),
	VEILED_SERPENT( "veiled_serpent", "ROGUE", EssenceType.SERPENT_SWAP, EssenceType.SERPENT_AMBUSH ),
	SACRED_DEER( "sacred_deer", "MAGE", EssenceType.DEER_BOLT, EssenceType.DEER_STATIC ),
	GREAT_CRANE( "great_crane", "DUELIST", EssenceType.CRANE_RIPOSTE, EssenceType.CRANE_FLURRY );

	private static final int HP = 50;
	private static final int MIN_DAMAGE = 2;
	private static final int MAX_DAMAGE = 6;
	private static final int MIN_ARMOR = 0;
	private static final int MAX_ARMOR = 2;

	private final String id;
	private final String route;
	private final EssenceType[] aspects;

	BeastKind( String id, String route, EssenceType first, EssenceType second ) {
		this.id = id;
		this.route = route;
		this.aspects = new EssenceType[]{ first, second };
	}

	public String id() {
		return id;
	}

	public String route() {
		return route;
	}

	//The lair this beast lives in (0..5).
	public int lair() {
		return ordinal();
	}

	//The Hornfather is hardened (balance round 1); the other five keep the placeholder body.
	public int hp() {
		return this == HORNFATHER ? 60 : HP;
	}

	public int minDamage() {
		return this == HORNFATHER ? 3 : MIN_DAMAGE;
	}

	public int maxDamage() {
		return this == HORNFATHER ? 8 : MAX_DAMAGE;
	}

	public int minArmor() {
		return MIN_ARMOR;
	}

	public int maxArmor() {
		return MAX_ARMOR;
	}

	public EssenceType[] aspects() {
		return aspects.clone();
	}

	public static BeastKind ofLair( int lair ) {
		return values()[lair];
	}

	//The beast an aspect belongs to, or null for any other essence.
	public static BeastKind ofAspect( EssenceType type ) {
		for (BeastKind kind : values()) {
			if (kind.aspects[0] == type || kind.aspects[1] == type) return kind;
		}
		return null;
	}

	//The other aspect of the same beast, or null when the essence is not an aspect.
	public static EssenceType twinOf( EssenceType type ) {
		BeastKind kind = ofAspect( type );
		if (kind == null) return null;
		return kind.aspects[0] == type ? kind.aspects[1] : kind.aspects[0];
	}
}
