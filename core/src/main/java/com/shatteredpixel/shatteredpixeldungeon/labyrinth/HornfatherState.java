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

import com.watabou.utils.Bundle;

//What the Hornfather remembers between turns: its locked charge aim, how long until it may wind up again, and
//whether it has raged. Pure data; saved with the beast.
public class HornfatherState {

	private static final String AIM = "hf_aim";
	private static final String COOLDOWN = "hf_cooldown";
	private static final String BACKOFFS = "hf_backoffs";
	private static final String RAGED = "hf_raged";

	//The cell it will charge toward after winding up; -1 when it is not winding up.
	int aim = -1;
	int cooldown = 0;
	//Times in a row it backed off from an adjacent enemy.
	int backoffs = 0;
	boolean raged = false;

	boolean windingUp() {
		return aim != -1;
	}

	boolean ready() {
		return cooldown <= 0;
	}

	void windUp( int aimCell ) {
		aim = aimCell;
	}

	//The locked aim, once; -1 when there is none.
	int takeAim() {
		int taken = aim;
		aim = -1;
		return taken;
	}

	void startCooldown( boolean ragedNow ) {
		cooldown = HornfatherRules.cooldown( ragedNow );
	}

	void tick() {
		if (cooldown > 0) cooldown--;
	}

	void storeInBundle( Bundle bundle ) {
		bundle.put( AIM, aim );
		bundle.put( COOLDOWN, cooldown );
		bundle.put( BACKOFFS, backoffs );
		bundle.put( RAGED, raged );
	}

	//Missing keys (an old save) leave a fresh state.
	void restoreFromBundle( Bundle bundle ) {
		aim = bundle.contains( AIM ) ? bundle.getInt( AIM ) : -1;
		cooldown = bundle.contains( COOLDOWN ) ? bundle.getInt( COOLDOWN ) : 0;
		backoffs = bundle.contains( BACKOFFS ) ? bundle.getInt( BACKOFFS ) : 0;
		raged = bundle.contains( RAGED ) && bundle.getBoolean( RAGED );
	}
}
