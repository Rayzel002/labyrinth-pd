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

//Which depths the debug menu may jump to. Pure logic, no engine calls.
final class DebugJump {

	private static final int TOWN = 0;
	private static final int[] TARGETS = { TOWN, 1, 2, 3, 4, 5 };

	private DebugJump() {}

	//A fresh copy: town first, then the sewer floors up to the boss.
	static int[] targets() {
		return TARGETS.clone();
	}

	static boolean isTarget( int depth ) {
		for (int target : TARGETS) {
			if (target == depth) return true;
		}
		return false;
	}

	//Message key suffix for the button label of a depth.
	static String labelKey( int depth ) {
		if (depth == TOWN) return "town";
		return RegionRules.isBossDepth( depth ) ? "boss" : "floor";
	}

	private static final int BOSS_BONUS = 1_000_000;

	//Menu keys: F9, and the backtick key for laptops where F-keys need Fn.
	static boolean isOpenKey( int code ) {
		return code == com.badlogic.gdx.Input.Keys.F9 || code == com.badlogic.gdx.Input.Keys.GRAVE;
	}

	//Strength score of a mob: its max HP, with bosses always ahead of ordinary mobs.
	static int score( int maxHp, boolean boss ) {
		return boss ? BOSS_BONUS + maxHp : maxHp;
	}

	//Index of the highest score (first on a tie), or -1 when there is none.
	static int strongest( int[] scores ) {
		int best = -1;
		for (int i = 0; i < scores.length; i++) {
			if (best == -1 || scores[i] > scores[best]) best = i;
		}
		return best;
	}

	//Teleport button text: "boss" only when a real boss is on the floor, otherwise the strongest enemy.
	static String strongestLabelKey( boolean bossPresent ) {
		return bossPresent ? "tp_boss" : "tp_strongest";
	}
}
