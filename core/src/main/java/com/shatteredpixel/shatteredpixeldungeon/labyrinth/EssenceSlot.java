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

//One filled slot: the essence, its fixed stats, and the core that was in slot 0 when it was
//absorbed (null for the core itself). The later rider comes from that core, fixed at absorb.
public final class EssenceSlot {

	private final EssenceType type;
	private final EssenceType coreAtAbsorb;

	public EssenceSlot( EssenceType type, EssenceType coreAtAbsorb ) {
		this.type = type;
		this.coreAtAbsorb = coreAtAbsorb;
	}

	public EssenceType type() {
		return type;
	}

	public EssenceStats stats() {
		return EssenceBalance.statsOf( type );
	}

	public EssenceType coreAtAbsorb() {
		return coreAtAbsorb;
	}
}
