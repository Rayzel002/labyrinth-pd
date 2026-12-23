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

//One id per passive; the logic lives in EssenceEffects and EssenceHooks. Text: lowercase id.
public enum EssencePassive {
	GNAWING, SCURRY, COIL, FANG, TRACKER, FINISHER, HARD_SHELL, WHIRLWIND_STEP,
	HARD_SHELL_TWO, BUZZING, FEAST, SOFT_BODY, SEEP, SOFT_BODY_CAUSTIC, GOO_BODY, SUCTION, RUN_UP, TRACKER_WIDE, TICK_BITTEN;

	public String id() {
		return name().toLowerCase( java.util.Locale.ENGLISH );
	}
}
