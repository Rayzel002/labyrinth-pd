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

//Mild sewer scaling: each region cycle cleared makes regular monsters tougher (bosses are never scaled).
//Whole percents keep the rounding exact: +15% HP and +10% damage per cycle, capped at cycle 4.
public final class CycleScaling {

	public static final int MAX_CYCLE = 4;
	static final int HP_PERCENT_PER_CYCLE = 15;
	static final int DMG_PERCENT_PER_CYCLE = 10;

	private CycleScaling() {
	}

	private static int effective( int cycle ) {
		return Math.max( 0, Math.min( cycle, MAX_CYCLE ) );
	}

	//True when a character is scaled: a mob on a tracked floor that is an enemy and not a boss.
	public static boolean applies( boolean tracksPower, boolean isMob, boolean isEnemy, boolean isBoss ) {
		return tracksPower && isMob && isEnemy && !isBoss;
	}

	public static double hpMult( int cycle ) {
		return ( 100 + HP_PERCENT_PER_CYCLE * effective( cycle ) ) / 100.0;
	}

	public static double dmgMult( int cycle ) {
		return ( 100 + DMG_PERCENT_PER_CYCLE * effective( cycle ) ) / 100.0;
	}

	//Cycle 0 returns the base untouched; later cycles round half up and never go below the base or 1.
	public static int scaledHp( int base, int cycle ) {
		int c = effective( cycle );
		if (c == 0) return base;
		int scaled = ( base * ( 100 + HP_PERCENT_PER_CYCLE * c ) + 50 ) / 100;
		return Math.max( Math.max( base, 1 ), scaled );
	}

	//Damage of 0 or less is left alone; otherwise rounds half up and never shrinks.
	public static int scaledDamage( int damage, int cycle ) {
		int c = effective( cycle );
		if (damage <= 0 || c == 0) return damage;
		return Math.max( damage, ( damage * ( 100 + DMG_PERCENT_PER_CYCLE * c ) + 50 ) / 100 );
	}
}
