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
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;

//Every debug list goes through here: a WndOptions with at most DebugPaging.PAGE_SIZE entries, plus Previous and
//Next rows when the list is longer, so nothing runs off a phone screen. Debug builds only (callers check that).
final class DebugPager extends WndOptions {

	//enabled() runs inside WndOptions' constructor, before our fields exist, so the flags travel in a static.
	private static boolean[] building;

	private final Runnable[] actions;
	private final int shown;

	static void show( String title, String body, String[] labels, Runnable[] actions ) {
		show( title, body, labels, actions, null, 0 );
	}

	//enabled may be null (everything on) or hold one flag per entry.
	static void show( String title, String body, String[] labels, Runnable[] actions, boolean[] enabled ) {
		show( title, body, labels, actions, enabled, 0 );
	}

	private static void show( String title, String body, String[] labels, Runnable[] actions, boolean[] enabled, int wanted ) {
		int total = labels.length;
		int page = DebugPaging.clamp( wanted, total, DebugPaging.PAGE_SIZE );
		int from = DebugPaging.start( page, DebugPaging.PAGE_SIZE );
		int to = DebugPaging.end( page, total, DebugPaging.PAGE_SIZE );
		boolean prev = DebugPaging.hasPrev( page );
		boolean next = DebugPaging.hasNext( page, total, DebugPaging.PAGE_SIZE );
		int pages = DebugPaging.pageCount( total, DebugPaging.PAGE_SIZE );

		int rows = ( to - from ) + ( prev ? 1 : 0 ) + ( next ? 1 : 0 );
		String[] shownLabels = new String[rows];
		Runnable[] shownActions = new Runnable[rows];
		boolean[] shownEnabled = new boolean[rows];
		int n = 0;
		final int target = page;
		for (int i = from; i < to; i++) {
			shownLabels[n] = labels[i];
			shownActions[n] = actions[i];
			shownEnabled[n++] = enabled == null || enabled[i];
		}
		if (prev) {
			shownLabels[n] = Messages.get( DebugMenu.class, "page_prev" );
			shownActions[n] = () -> show( title, body, labels, actions, enabled, target - 1 );
			shownEnabled[n++] = true;
		}
		if (next) {
			shownLabels[n] = Messages.get( DebugMenu.class, "page_next" );
			shownActions[n] = () -> show( title, body, labels, actions, enabled, target + 1 );
			shownEnabled[n] = true;
		}
		String heading = pages > 1 ? Messages.get( DebugMenu.class, "page_of", title, page + 1, pages ) : title;
		building = shownEnabled;
		GameScene.show( new DebugPager( heading, body, shownLabels, shownActions ) );
		building = null;
	}

	private DebugPager( String title, String body, String[] labels, Runnable[] actions ) {
		super( title, body, labels );
		this.actions = actions;
		this.shown = labels.length;
	}

	@Override
	protected boolean enabled( int index ) {
		return building == null || building[index];
	}

	@Override
	protected void onSelect( int index ) {
		if (index >= 0 && index < shown) actions[index].run();
	}
}
