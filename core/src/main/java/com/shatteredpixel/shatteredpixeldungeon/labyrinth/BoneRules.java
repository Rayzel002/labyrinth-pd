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

//The numbers of the bone brand. Pure.
public class BoneRules {

	public static final int PER_STACK = 4;
	public static final int MAX_STACKS = 3;

	//Burst damage before armour: 4 per stack, at most 3 stacks count.
	public static int burst( int stacks ) {
		return PER_STACK * Math.max( 0, Math.min( MAX_STACKS, stacks ) );
	}

	//Armour counts twice against a burst (two rolls), as with Skeleton's own burst. Never below zero.
	public static int afterArmour( int raw, int dr1, int dr2 ) {
		return Math.max( 0, raw - ( dr1 + dr2 ) );
	}

	//Only enemies are hit: the hero and allies never are.
	public static boolean hits( boolean isEnemy, boolean isHero ) {
		return isEnemy && !isHero;
	}

	//One chain link per turn: a link is allowed when none happened yet this turn.
	public static boolean chainAllowed( int lastChainTurn, int now ) {
		return lastChainTurn != now;
	}

	//Stacks a death counts: bone on the body plus pending bonus plus the CUNNING bonus. Nothing without
	//a bone or a pending bonus (CUNNING only adds to a burst that already happens).
	public static int stacks( int bone, int pending, int cunning ) {
		int base = Math.max( 0, bone ) + Math.max( 0, pending );
		return base <= 0 ? 0 : base + Math.max( 0, cunning );
	}
}
