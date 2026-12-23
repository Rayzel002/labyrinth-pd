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

import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

//Which one-time Guild Primer cards this character has seen, in the order they were seen. Saved as card names,
//so a card may be reordered but never renamed.
public class GuildPrimer implements Bundlable {

	public enum Card { ESSENCE_FLOOR, FIRST_ACTIVE, HELD, MOMENTUM, BRANDED, FIRST_RIDER }

	private static final String SEEN = "seen";

	private final ArrayList<Card> seen = new ArrayList<>();

	//Records the card; true only the first time.
	public boolean markSeen( Card card ) {
		if (card == null || seen.contains( card )) return false;
		seen.add( card );
		return true;
	}

	public Card[] seenInOrder() {
		return seen.toArray( new Card[0] );
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		String[] names = new String[seen.size()];
		for (int i = 0; i < names.length; i++) {
			names[i] = seen.get( i ).name();
		}
		bundle.put( SEEN, names );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		seen.clear();
		if (!bundle.contains( SEEN )) return;
		for (String name : bundle.getStringArray( SEEN )) {
			try {
				markSeen( Card.valueOf( name ) );
			} catch (IllegalArgumentException unknown) {
				//a card from another version: skip it
			}
		}
	}
}
