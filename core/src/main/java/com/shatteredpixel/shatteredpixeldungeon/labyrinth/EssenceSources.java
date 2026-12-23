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

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Albino;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Crab;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gnoll;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Goo;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Snake;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GnollExile;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.HermitCrab;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

//Which mob class drops from which source. Exact class match only, so a subclass such as
//Albino never counts as its base form. Only sources with working effects are listed.
public class EssenceSources {

	private static final Map<Class<?>, EssenceSource> SOURCES = new LinkedHashMap<>();

	static {
		SOURCES.put( Rat.class, EssenceSource.RAT );
		SOURCES.put( Albino.class, EssenceSource.ALBINO );
		SOURCES.put( Gnoll.class, EssenceSource.GNOLL );
		SOURCES.put( GnollExile.class, EssenceSource.GNOLL_EXILE );
		SOURCES.put( Snake.class, EssenceSource.SNAKE );
		SOURCES.put( BrandTick.class, EssenceSource.BRAND_TICK );
		SOURCES.put( Crab.class, EssenceSource.CRAB );
		SOURCES.put( HermitCrab.class, EssenceSource.HERMIT_CRAB );
		//The boss always drops (EssenceRules.BOSS_CHANCE); it dies in Mob.die, so the essence lies on its death cell.
		SOURCES.put( Goo.class, EssenceSource.GOO );
		SOURCES.put( Lamprey.class, EssenceSource.LAMPREY );
		SOURCES.put( RamBeetle.class, EssenceSource.RAM_BEETLE );
	}

	public static EssenceSource sourceOf( Class<?> mobClass ) {
		return mobClass == null ? null : SOURCES.get( mobClass );
	}

	//Every colour that can drop in the current build, in a fixed order.
	public static List<EssenceType> available() {
		List<EssenceType> out = new ArrayList<>();
		for (EssenceType type : EssenceType.values()) {
			if (SOURCES.containsValue( type.source() )) out.add( type );
		}
		return out;
	}
}
