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

//One id per active ability with its Soul Power cost, targeting, time in turns and flags the
//core riders read later. Range 0 means no cell is needed. Text: lowercase id.
public enum EssenceActive {

	BURROW( 3, Target.RANGE, 1, BurrowRules.TIME, false, false ),
	SWAP( 2, Target.RANGE, SwapRules.RANGE, 0f, false, true ),
	DRAG( 2, Target.ADJACENT, 1, 1f, true, true ),
	STRIKE( 3, Target.RANGE, MomentumRules.MAX, 0.5f, true, true ),
	BRAND_THROW( 3, Target.RANGE, 5, 0f, false, true ),
	BRAND_THROW_WIDE( 3, Target.RANGE, 5, 0f, false, true ),
	REND( 4, Target.ADJACENT, 1, 1f, true, true ),
	PINCER( 3, Target.ADJACENT, 1, 1f, true, true ),
	CLAW_RUSH( 3, Target.ADJACENT, 1, 0.5f, true, true ),
	FLY_SWARM( 6, Target.SELF, 0, 1f, false, false ),
	CLOUD( 4, Target.SELF, 1, 1f, false, true ),
	OOZE_OUT( 2, Target.SELF, 1, 1f, false, false ),
	ENGULF( 4, Target.ADJACENT, 1, 1f, true, true ),
	OOZE_OUT_WIDE( 2, Target.SELF, 2, 1f, false, false ),
	PUMP_UP( 8, Target.SELF, 1, 2f, true, true ),
	CAUSTIC_SPIT( 5, Target.RANGE, 4, 1f, true, true ),
	LATCH( 3, Target.ADJACENT, 1, 1f, true, true ),
	MOMENTUM_CHARGE( 3, Target.RANGE, MomentumRules.MAX, 0.5f, true, true ),
	BRAND_LAYING( 3, Target.RANGE, 3, 0f, false, true ),
	CONSTRICT( 3, Target.ADJACENT, 1, 1f, true, true ),
	BRACE( 3, Target.SELF, 0, 1f, false, false );

	public enum Target { SELF, ADJACENT, RANGE }

	public final int cost;
	public final Target target;
	public final int range;
	public final float time;
	public final boolean damaging;
	public final boolean touchesEnemy;

	EssenceActive( int cost, Target target, int range, float time, boolean damaging, boolean touchesEnemy ) {
		this.cost = cost;
		this.target = target;
		this.range = range;
		this.time = time;
		this.damaging = damaging;
		this.touchesEnemy = touchesEnemy;
	}

	public String id() {
		return name().toLowerCase( java.util.Locale.ENGLISH );
	}
}
