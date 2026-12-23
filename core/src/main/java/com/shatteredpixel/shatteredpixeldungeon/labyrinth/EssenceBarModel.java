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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

//What the essence bar shows: one entry per active of each filled slot, in slot order, with the
//cost it displays and whether it can be used now. Pure, so it is tested without the game.
public final class EssenceBarModel {

	//What a button reads while the hero holds something.
	public enum Follow { NONE, THROW, LET_GO }

	//Why a button is grey; NONE when it can be used.
	public enum Reason { NONE, NOT_BUILT, HOLDING, TOWN, BUSY, SHORT, INSTANT_USED }

	//The inputs of the bar, kept so a frame can ask "did anything change?" without building
	//entries. Holds no allocation per call.
	public static final class Key {
		private final int[] slots = new int[EssenceRules.MAX_SLOTS];
		private int points = -1;
		private int max = -1;
		private int depth = -1;
		private boolean ready;
		private boolean holding;
		private EssenceActive origin;
		private boolean throwable;
		private boolean instantUsed;
		private boolean first = true;

		//Stores the new inputs and returns true when they differ from the last call.
		public boolean update( EssenceState state, int points, int max, int depth, boolean ready,
				boolean holding, EssenceActive origin, boolean throwable, boolean instantUsed ) {
			boolean changed = first || this.points != points || this.max != max || this.depth != depth
					|| this.ready != ready || this.holding != holding || this.origin != origin || this.throwable != throwable
					|| this.instantUsed != instantUsed;
			for (int slot = 0; slot < slots.length; slot++) {
				EssenceSlot held = state.slot( slot );
				int id = held == null ? 0 : held.type().ordinal() + 1;
				if (slots[slot] != id) changed = true;
				slots[slot] = id;
			}
			first = false;
			this.points = points;
			this.max = max;
			this.depth = depth;
			this.ready = ready;
			this.holding = holding;
			this.origin = origin;
			this.throwable = throwable;
			this.instantUsed = instantUsed;
			return changed;
		}
	}

	//One bar button. A follow-up tap costs nothing.
	public static final class Entry {
		public final int slot;
		public final EssenceType type;
		public final EssenceActive active;
		public final int cost;
		public final boolean usable;
		public final Reason reason;
		public final Follow follow;
		//Text key suffix of the active's time, for the corner tag.
		public final String timeKey;

		Entry( int slot, EssenceType type, EssenceActive active, int cost, Reason reason, Follow follow ) {
			this.slot = slot;
			this.type = type;
			this.active = active;
			this.cost = cost;
			this.reason = reason;
			this.usable = reason == Reason.NONE;
			this.follow = follow;
			this.timeKey = ActiveTimes.labelKey( active.time );
		}
	}

	private EssenceBarModel() {
	}

	//@param holding   the hero holds an enemy
	//@param origin   the active that started the hold (null when unknown); only its button reads let go / throw
	//@param throwable   what the hero holds can be thrown (otherwise the follow-up is a let go)
	//@param instantUsed an instant power was already used this game turn
	public static List<Entry> entries( EssenceState state, int points, int depth, boolean ready,
			boolean holding, EssenceActive origin, boolean throwable, boolean instantUsed ) {
		List<Entry> out = new ArrayList<Entry>();
		for (EssenceOrder.Ref ref : EssenceOrder.all( state )) {
			out.add( entry( ref.slot, ref.type, ref.active, points, depth, ready, holding, origin, throwable, instantUsed ) );
		}
		return Collections.unmodifiableList( out );
	}

	private static Entry entry( int slot, EssenceType type, EssenceActive active, int points, int depth,
			boolean ready, boolean holding, EssenceActive origin, boolean throwable, boolean instantUsed ) {
		boolean followUp = holding && HoldRules.releases( origin, active );
		boolean blocked = holding && HoldRules.holdCapable( active ) && !followUp;
		Follow follow = Follow.NONE;
		if (followUp) {
			follow = active == EssenceActive.LATCH || active == EssenceActive.CONSTRICT || !throwable ? Follow.LET_GO : Follow.THROW;
		}
		int cost = followUp ? 0 : active.cost;
		Reason reason = Reason.NONE;
		if (!EssenceActives.implemented( active )) reason = Reason.NOT_BUILT;
		else if (blocked) reason = Reason.HOLDING;
		else if (depth <= 0) reason = Reason.TOWN;
		else if (!ready) reason = Reason.BUSY;
		else if (instantUsed && ActiveTimes.instant( active )) reason = Reason.INSTANT_USED;
		else if (points < cost) reason = Reason.SHORT;
		return new Entry( slot, type, active, cost, reason, follow );
	}
}
