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

//Shown before the first absorb: the essence would become the permanent core. "Absorb as core"
//takes it; "Leave it" or closing the window leaves it on the floor, still fading.
public class WndCoreEssence extends WndOptions {

	private final EssenceItem item;
	private final int pos;

	//@param pos the cell of the heap holding the essence (not always the hero's cell).
	WndCoreEssence( EssenceItem item, int pos ) {
		super( Messages.get( WndCoreEssence.class, "title" ), body( item ),
				Messages.get( WndCoreEssence.class, "absorb" ), Messages.get( WndCoreEssence.class, "leave" ) );
		this.item = item;
		this.pos = pos;
	}

	private static String body( EssenceItem item ) {
		EssenceType type = item.type();
		return Messages.get( WndCoreEssence.class, "body", EssenceHooks.typeName( type ),
				EssenceHooks.themeName( type.family() ), EssenceHooks.statLines( item.stats() ),
				EssenceHooks.passiveText( type ), EssenceHooks.activesText( type ),
				EssenceHooks.coreRiderText( type ) );
	}

	@Override
	protected void onSelect( int index ) {
		if (index == 0) item.absorbAsCore( Dungeon.hero, pos );
	}
}
