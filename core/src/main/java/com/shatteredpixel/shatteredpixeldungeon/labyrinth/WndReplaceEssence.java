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
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;

//Shown when every open slot is taken: pick which essence to destroy for the new one. The
//core (slot 1) is not offered. Closing the window leaves the essence on the floor.
public class WndReplaceEssence extends WndOptions {

	private final EssenceItem item;
	private final int pos;

	//@param pos the cell of the heap holding the essence (not always the hero's cell).
	WndReplaceEssence( EssenceItem item, int openSlots, int pos ) {
		super( Messages.get( WndReplaceEssence.class, "title" ),
				Messages.get( WndReplaceEssence.class, "body", EssenceHooks.typeName( item.type() ), EssenceHooks.statLines( item.stats() ) ),
				labels( openSlots ) );
		this.item = item;
		this.pos = pos;
	}

	//One button per replaceable slot, slots 2 and up.
	private static String[] labels( int openSlots ) {
		String[] out = new String[openSlots - 1];
		for (int i = 0; i < out.length; i++) {
			EssenceSlot held = Labyrinth.essences.slot( i + 1 );
			out[i] = Messages.get( WndReplaceEssence.class, "slot", i + 2,
					held == null ? "-" : EssenceHooks.typeName( held.type() ) + " (" + EssenceHooks.statLines( held.stats() ) + ")" );
		}
		return out;
	}

	@Override
	protected void onSelect( int index ) {
		item.absorbIntoSlot( Dungeon.hero, index + 1, pos );
	}
}
