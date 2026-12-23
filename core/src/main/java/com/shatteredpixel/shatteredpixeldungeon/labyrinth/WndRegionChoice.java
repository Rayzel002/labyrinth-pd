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

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;

import java.util.function.IntConsumer;

//Asked at the town gate once more than one region is open: which region to dive into.
public class WndRegionChoice extends WndOptions {

	private final int[] choices;
	private final IntConsumer onPick;

	public WndRegionChoice( int[] choices, RegionState state, Expedition expedition, IntConsumer onPick ) {
		super( Messages.get( WndRegionChoice.class, "title" ), Messages.get( WndRegionChoice.class, "body" ),
				labels( choices, state, expedition ) );
		this.choices = choices;
		this.onPick = onPick;
	}

	private static String[] labels( int[] choices, RegionState state, Expedition expedition ) {
		String[] out = new String[choices.length];
		for (int i = 0; i < choices.length; i++) {
			int region = choices[i];
			String label = Messages.get( WndRegionChoice.class, "row", name( region ), state.cycleOf( region ) );
			if (expedition.hasBody() && RegionRules.regionOf( expedition.bodyDepth() ) == region) {
				label += Messages.get( WndRegionChoice.class, "body_here" );
			}
			out[i] = label;
		}
		return out;
	}

	private static String name( int region ) {
		return Messages.get( WndRegionChoice.class, "region_" + region );
	}

	@Override
	protected void onSelect( int index ) {
		onPick.accept( choices[index] );
	}
}
