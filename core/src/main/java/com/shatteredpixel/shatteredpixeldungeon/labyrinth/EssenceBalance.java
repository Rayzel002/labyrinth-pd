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

import java.util.EnumMap;
import java.util.Map;

//The one table of fixed essence stats, the lever for balancing. Default: for each listed line
//the midpoint of the grade's range (rounded half up, repeated lines summed), and the penalty as
//the negative midpoint of the penalty range. Accuracy and evasion lines count 1 each (EssenceStatRules turns
//lines into percent). To tune one essence, add it to OVERRIDES.
public class EssenceBalance {

	//Per-type numbers that replace the default. Example: OVERRIDES.put( EssenceType.GNOLL_TAN, EssenceStats.of( 0, 3, 0, -1, 0 ) ).
	private static final Map<EssenceType, EssenceStats> OVERRIDES = new EnumMap<>( EssenceType.class );

	public static EssenceStats statsOf( EssenceType type ) {
		return statsOf( type, OVERRIDES );
	}

	//The override when there is one, else the grade midpoints.
	public static EssenceStats statsOf( EssenceType type, Map<EssenceType, EssenceStats> overrides ) {
		EssenceStats override = overrides.get( type );
		return override != null ? override : defaultStats( type );
	}

	public static EssenceStats defaultStats( EssenceType type ) {
		EssenceGrade grade = type.source().grade;
		int[] v = new int[EssenceStat.values().length];
		for (EssenceStat stat : type.lines()) {
			v[stat.ordinal()] += EssenceStatRules.isPercent( stat ) ? 1 : midpoint( grade.min( stat ), grade.max( stat ) );
		}
		EssenceStat penalty = type.penalty();
		if (penalty != null && grade.hasPenalty()) {
			v[penalty.ordinal()] -= EssenceStatRules.isPercent( penalty ) ? 1 : midpoint( grade.penaltyMin(), grade.penaltyMax() );
		}
		return EssenceStats.of( v[0], v[1], v[2], v[3], v[4] );
	}

	//Halves round up: 1 to 2 is 2, 4 to 8 is 6.
	static int midpoint( int min, int max ) {
		return ( min + max + 1 ) / 2;
	}
}
