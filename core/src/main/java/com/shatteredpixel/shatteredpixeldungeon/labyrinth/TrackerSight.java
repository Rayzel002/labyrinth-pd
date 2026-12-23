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

import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TalismanOfForesight;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;

//The Tracker's sight on one branded monster: Level shows the 3x3 around any CharAwareness, so this subclass
//needs no upstream change. Silent (no icon). Saved by class name, so never rename this class.
public class TrackerSight extends TalismanOfForesight.CharAwareness {

	//Keeps the sight alive for two more turns.
	void keepAlive() {
		postpone( LIFE );
	}

	static final float LIFE = 2f;

	//Removes the sight without CharAwareness' own observe, so a batch of removals observes once.
	void quietDetach() {
		target.remove( this );
	}

	@Override
	public int icon() {
		return BuffIndicator.NONE;
	}
}
