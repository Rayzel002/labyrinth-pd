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

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Speed;

//The one copy of how Char.spend scales time (Slow, Chill, Speed), shared by Momentum and Gnawing.
public class ActionTime {

	//Char.spend divides every action's time by this. Slow and Chill do not stack.
	public static float timeScale( Char ch ) {
		float scale = 1f;
		if (ch.buff( Slow.class ) != null) {
			scale *= 0.5f;
		} else if (ch.buff( Chill.class ) != null) {
			scale *= ch.buff( Chill.class ).speedFactor();
		}
		if (ch.buff( Speed.class ) != null) scale *= 2f;
		return scale;
	}

	//Game time an action of the given base length really takes this character.
	public static float scaled( Char ch, float baseTime ) {
		return baseTime / Math.max( 0.01f, timeScale( ch ) );
	}
}
