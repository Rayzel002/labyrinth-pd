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

//At most one instant (0 time) power per whole game turn, so powers cannot be chained for free.
//A turn is floor(now + 0.001). Not saved: EssenceHooks.onArrive resets it, because the game clock
//restarts on a new floor. Pure.
public final class InstantGuard {

	private static final float EPSILON = 0.001f;

	private int usedTurn = Integer.MIN_VALUE;

	private static int turn( float now ) {
		return (int) Math.floor( now + EPSILON );
	}

	//False when an instant power was already used in the turn that contains now.
	public boolean allowed( float now ) {
		return turn( now ) != usedTurn;
	}

	public void mark( float now ) {
		usedTurn = turn( now );
	}

	public void reset() {
		usedTurn = Integer.MIN_VALUE;
	}
}
