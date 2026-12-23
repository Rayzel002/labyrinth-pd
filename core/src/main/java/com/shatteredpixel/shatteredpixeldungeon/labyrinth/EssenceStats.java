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

import java.util.Arrays;

//Five stat numbers, immutable. Not saved: each essence's stats come from the EssenceBalance table.
public final class EssenceStats {

	public static final EssenceStats ZERO = new EssenceStats( new int[EssenceStat.values().length] );

	private final int[] values;

	private EssenceStats( int[] values ) {
		this.values = values;
	}

	public static EssenceStats of( int hp, int accuracy, int evasion, int armor, int damage ) {
		return new EssenceStats( new int[]{ hp, accuracy, evasion, armor, damage } );
	}

	public int get( EssenceStat stat ) {
		return values[stat.ordinal()];
	}

	public EssenceStats plus( EssenceStats other ) {
		int[] sum = new int[values.length];
		for (int i = 0; i < sum.length; i++) {
			sum[i] = values[i] + other.values[i];
		}
		return new EssenceStats( sum );
	}

	//The same stats as the core counts them: each line x1.5 (EssenceStatRules.coreValue).
	public EssenceStats coreBoosted() {
		int[] out = new int[values.length];
		for (int i = 0; i < out.length; i++) {
			out[i] = EssenceStatRules.coreValue( values[i] );
		}
		return new EssenceStats( out );
	}

	@Override
	public boolean equals( Object other ) {
		return other instanceof EssenceStats && Arrays.equals( values, ( (EssenceStats) other ).values );
	}

	@Override
	public int hashCode() {
		return Arrays.hashCode( values );
	}

	@Override
	public String toString() {
		return Arrays.toString( values );
	}
}
