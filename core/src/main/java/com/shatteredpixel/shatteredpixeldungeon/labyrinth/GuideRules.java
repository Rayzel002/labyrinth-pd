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

//Pure rules for the new-player guide: which step of the start flow a character is at, and how many
//guide pages that unlocks. No engine imports, so they are unit-tested.
//
//The six milestones, in order: reached the Sanctuary, talked to the clerk, entered a lair, killed the beast,
//absorbed a core, took the portal. The step is the next thing to do. Every character starts with a sword and
//armour, so there is no gear step.
public class GuideRules {

	public static final int GATE = 0;
	public static final int CLERK = 1;
	public static final int LAIR = 2;
	public static final int BEAST = 3;
	public static final int ABSORB = 4;
	public static final int PORTAL = 5;
	public static final int DONE = 6;

	public static final int MILESTONES = 6;

	//one journal page per step before DONE
	public static final int PAGES = 6;

	//The highest milestone reached, plus one: a later milestone alone implies its step.
	public static int step( boolean[] milestones ) {
		for (int i = Math.min( milestones.length, MILESTONES ) - 1; i >= 0; i--) {
			if (milestones[i]) return i + 1;
		}
		return GATE;
	}

	//Pages unlocked: the page of the current step too. Never fewer than before.
	public static int pages( int old, int step ) {
		return Math.max( old, Math.min( step + 1, PAGES ) );
	}

	//The milestones of a save that has no guide state, worked out from what it already shows.
	public static boolean[] migrate( int killedBeast, int lastLair, boolean sanctuaryDone,
	                                 boolean hasCore, int dives ) {
		boolean[] m = new boolean[MILESTONES];
		m[PORTAL] = dives > 0 && sanctuaryDone;
		m[ABSORB] = hasCore || sanctuaryDone;
		m[BEAST] = killedBeast >= 0 || m[ABSORB];
		m[LAIR] = lastLair >= 0 || m[BEAST];
		m[CLERK] = m[LAIR];
		m[GATE] = m[CLERK];
		return m;
	}
}
