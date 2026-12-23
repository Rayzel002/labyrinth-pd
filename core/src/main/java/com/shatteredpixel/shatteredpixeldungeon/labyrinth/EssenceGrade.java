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

//The roll ranges of one essence grade (inclusive), from essence-set.md. Accuracy and evasion
//share a range. The penalty range is the size of the one negative line; 0 to 0 means none.
public enum EssenceGrade {

	G9( 6, 10, 1, 2, 1, 1, 1, 1, 1, 2 ),
	G8( 9, 15, 1, 3, 1, 2, 1, 2, 1, 2 ),
	G7_RARE( 14, 20, 2, 5, 2, 3, 2, 3, 1, 1 ),
	G7_GUARDIAN( 20, 30, 3, 8, 3, 5, 3, 5, 0, 0 );

	private final int[] mins;
	private final int[] maxes;
	private final int penaltyMin;
	private final int penaltyMax;

	EssenceGrade( int hpLo, int hpHi, int skillLo, int skillHi, int armorLo, int armorHi, int damageLo,
			int damageHi, int penaltyMin, int penaltyMax ) {
		//index order follows EssenceStat: HP, ACCURACY, EVASION, ARMOR, DAMAGE
		this.mins = new int[]{ hpLo, skillLo, skillLo, armorLo, damageLo };
		this.maxes = new int[]{ hpHi, skillHi, skillHi, armorHi, damageHi };
		this.penaltyMin = penaltyMin;
		this.penaltyMax = penaltyMax;
	}

	public int min( EssenceStat stat ) {
		return mins[stat.ordinal()];
	}

	public int max( EssenceStat stat ) {
		return maxes[stat.ordinal()];
	}

	public int penaltyMin() {
		return penaltyMin;
	}

	public int penaltyMax() {
		return penaltyMax;
	}

	public boolean hasPenalty() {
		return penaltyMax > 0;
	}
}
