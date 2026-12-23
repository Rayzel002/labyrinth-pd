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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

//A monster form that can drop essences. The key is name() and is saved in "killed", so never
//rename a constant (the keys equal the slice 1 type names, so old saves keep their kills).
//Chances are fractions: normal for a repeat kill, first for the first kill of the source. The numbers live
//in EssenceRules (REPEAT_CHANCE, FIRST_CHANCE, BOSS_CHANCE) so they can be tuned in one place.
public enum EssenceSource {

	RAT( EssenceFamily.RAT, EssenceGrade.G9, EssenceRules.REPEAT_CHANCE, EssenceRules.FIRST_CHANCE ),
	SNAKE( EssenceFamily.SNAKE, EssenceGrade.G9, EssenceRules.REPEAT_CHANCE, EssenceRules.FIRST_CHANCE ),
	GNOLL( EssenceFamily.GNOLL, EssenceGrade.G8, EssenceRules.REPEAT_CHANCE, EssenceRules.FIRST_CHANCE ),
	CRAB( EssenceFamily.CRAB, EssenceGrade.G8, EssenceRules.REPEAT_CHANCE, EssenceRules.FIRST_CHANCE ),
	SWARM( EssenceFamily.SWARM, EssenceGrade.G8, EssenceRules.REPEAT_CHANCE, EssenceRules.FIRST_CHANCE ),
	SLIME( EssenceFamily.SLIME, EssenceGrade.G8, EssenceRules.REPEAT_CHANCE, EssenceRules.FIRST_CHANCE ),
	ALBINO( EssenceFamily.RAT, EssenceGrade.G7_RARE, EssenceRules.REPEAT_CHANCE, EssenceRules.FIRST_CHANCE ),
	GNOLL_EXILE( EssenceFamily.GNOLL, EssenceGrade.G7_RARE, EssenceRules.REPEAT_CHANCE, EssenceRules.FIRST_CHANCE ),
	HERMIT_CRAB( EssenceFamily.CRAB, EssenceGrade.G7_RARE, EssenceRules.REPEAT_CHANCE, EssenceRules.FIRST_CHANCE ),
	CAUSTIC_SLIME( EssenceFamily.SLIME, EssenceGrade.G7_RARE, EssenceRules.REPEAT_CHANCE, EssenceRules.FIRST_CHANCE ),
	GOO( EssenceFamily.GOO, EssenceGrade.G7_GUARDIAN, EssenceRules.BOSS_CHANCE, EssenceRules.BOSS_CHANCE ),
	LAMPREY( EssenceFamily.SNAKE, EssenceGrade.G8, EssenceRules.REPEAT_CHANCE, EssenceRules.FIRST_CHANCE ),
	RAM_BEETLE( EssenceFamily.CRAB, EssenceGrade.G8, EssenceRules.REPEAT_CHANCE, EssenceRules.FIRST_CHANCE ),
	BRAND_TICK( EssenceFamily.GNOLL, EssenceGrade.G9, EssenceRules.REPEAT_CHANCE, EssenceRules.FIRST_CHANCE ),
	//The six sacred beasts of the Sanctuary. They are not in EssenceSources, so nothing drops them by chance:
	//only BeastKind's death drop makes them. The family is a placeholder until their own families exist.
	HORNFATHER( EssenceFamily.CRAB, EssenceGrade.G8, EssenceRules.REPEAT_CHANCE, EssenceRules.FIRST_CHANCE ),
	DROWNED_MOTHER( EssenceFamily.SNAKE, EssenceGrade.G8, EssenceRules.REPEAT_CHANCE, EssenceRules.FIRST_CHANCE ),
	HORNET_QUEEN( EssenceFamily.GNOLL, EssenceGrade.G8, EssenceRules.REPEAT_CHANCE, EssenceRules.FIRST_CHANCE ),
	VEILED_SERPENT( EssenceFamily.SNAKE, EssenceGrade.G8, EssenceRules.REPEAT_CHANCE, EssenceRules.FIRST_CHANCE ),
	SACRED_DEER( EssenceFamily.SLIME, EssenceGrade.G8, EssenceRules.REPEAT_CHANCE, EssenceRules.FIRST_CHANCE ),
	GREAT_CRANE( EssenceFamily.CRAB, EssenceGrade.G8, EssenceRules.REPEAT_CHANCE, EssenceRules.FIRST_CHANCE );

	public final EssenceFamily family;
	public final EssenceGrade grade;
	public final float normalChance;
	public final float firstChance;

	EssenceSource( EssenceFamily family, EssenceGrade grade, float normalChance, float firstChance ) {
		this.family = family;
		this.grade = grade;
		this.normalChance = normalChance;
		this.firstChance = firstChance;
	}

	public String key() {
		return name();
	}

	//True for a rare form: its core rider is the base rider made stronger.
	public boolean strongRider() {
		return grade == EssenceGrade.G7_RARE;
	}

	//The colours this source can drop, in the set's order. Computed on demand to avoid an enum cycle.
	public List<EssenceType> variants() {
		List<EssenceType> out = new ArrayList<>();
		for (EssenceType type : EssenceType.values()) {
			if (type.source() == this) out.add( type );
		}
		return Collections.unmodifiableList( out );
	}

	//The source with this saved key, or null when unknown.
	public static EssenceSource fromKey( String key ) {
		if (key == null) return null;
		for (EssenceSource source : values()) {
			if (source.name().equals( key )) return source;
		}
		return null;
	}
}
