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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.labyrinth.GuildPrimer.Card;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollingListPane;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndStory;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;

//Shows each Guild Primer card once, the first time its mechanic hits, and lists the seen cards in the journal.
public class PrimerCards {

	private PrimerCards() {}

	//Shows the card when it has not been seen. Quiet while a game loads and in town.
	public static void trigger( Card card ) {
		if (!( Game.scene() instanceof GameScene ) || Dungeon.depth <= 0) return;
		if (!Labyrinth.primer.markSeen( card )) return;
		Game.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				GameScene.show( window( card ) );
			}
		} );
		GLog.p( Messages.get( PrimerCards.class, "filed" ) );
	}

	private static WndStory window( Card card ) {
		String key = card.name().toLowerCase( java.util.Locale.ROOT );
		return new WndStory( new ItemSprite( ItemSpriteSheet.GUIDE_PAGE ),
				Messages.get( PrimerCards.class, key + ".title" ),
				Messages.get( PrimerCards.class, key + ".body" ) );
	}

	//Adds the Guild Primer section to the guide list: one entry per card seen so far.
	public static void addToJournal( ScrollingListPane list ) {
		if (Dungeon.hero == null) return;
		Guide.addToJournal( list );
		list.addTitle( Messages.get( PrimerCards.class, "journal_title" ) );
		for (Card card : Labyrinth.primer.seenInOrder()) {
			String key = card.name().toLowerCase( java.util.Locale.ROOT );
			list.addItem( new ScrollingListPane.ListItem( new ItemSprite( ItemSpriteSheet.GUIDE_PAGE ), null,
					Messages.titleCase( Messages.get( PrimerCards.class, key + ".title" ) ) ) {
				@Override
				public boolean onClick( float x, float y ) {
					if (!inside( x, y )) return false;
					Sample.INSTANCE.play( Assets.Sounds.CLICK );
					Game.scene().addToFront( window( card ) );
					return true;
				}
			} );
		}
	}
}
