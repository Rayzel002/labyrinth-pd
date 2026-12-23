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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;

import com.watabou.utils.Callback;

//MAGIC delivery: a purple bolt from the hero that always hits. No hit roll, no armour, no weapon procs.
//Glue over MagicRules.
public class SoulBolt {

	private SoulBolt() {}

	//True when the hero really sees the cell (Tracker's mind vision widens heroFOV, so that alone is not
	//enough), it is within range, and the line to it is free of walls. Creatures do not block the line.
	public static boolean inSight( Hero hero, int cell, int range ) {
		Level level = Dungeon.level;
		if (hero == null || level == null || cell < 0 || cell >= level.length() || !level.heroFOV[cell]) return false;
		boolean clear = new Ballistica( hero.pos, cell, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID ).collisionPos == cell;
		return MagicRules.reaches( level.distance( hero.pos, cell ), range, clear );
	}

	//Fires the bolt at the target; the damage lands when the bolt arrives, then `after` runs (it may be null).
	public static void strike( final Hero hero, final Char target, final int damage, final Callback after ) {
		hero.sprite.zap( target.pos );
		MagicMissile.boltFromChar( hero.sprite.parent, MagicMissile.SHAMAN_PURPLE, hero.sprite, target.pos, new Callback() {
			@Override
			public void call() {
				if (target.isAlive() && damage > 0) target.damage( damage, hero );
				if (after != null) after.call();
			}
		} );
	}
}
