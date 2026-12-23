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

//The one order in which essences and their actives are listed: by slot (the core first), then each
//essence's actives as declared. The bar and the essence window both read it, so they never disagree.
public final class EssenceOrder {

	//One active of one filled slot.
	public static final class Ref {
		public final int slot;
		public final EssenceType type;
		public final EssenceActive active;

		Ref( int slot, EssenceType type, EssenceActive active ) {
			this.slot = slot;
			this.type = type;
			this.active = active;
		}
	}

	private EssenceOrder() {
	}

	//The actives of one essence, in the order its type declares them.
	public static List<EssenceActive> activesOf( EssenceType type ) {
		return type.actives();
	}

	//Every active of every filled slot, slot 0 first.
	public static List<Ref> all( EssenceState state ) {
		List<Ref> out = new ArrayList<Ref>();
		for (int slot = 0; slot < EssenceRules.MAX_SLOTS; slot++) {
			EssenceSlot held = state.slot( slot );
			if (held == null) continue;
			for (EssenceActive active : activesOf( held.type() )) out.add( new Ref( slot, held.type(), active ) );
		}
		return Collections.unmodifiableList( out );
	}
}
