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
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollingListPane;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndJournal;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndStory;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;

//The glue for the new-player guide: tracks the steps of the start flow (GuideRules, GuideState), unlocks a
//journal page per step and makes the journal button flash when one unlocks. The pages are our own section
//of the guide tab (PrimerCards.addToJournal calls addToJournal), not a Shattered Document.
public class Guide {

	private Guide() {}

	//a page unlocked while there was no game scene (or the intro was running): flashed when the scene is built
	private static boolean pendingFlash = false;

	//a new character must not inherit a flash still waiting from the last one
	static void clearPending() {
		pendingFlash = false;
	}

	//An unknown page name: tapping the flashing journal button opens the journal on the guide tab.
	private static final String FLASH_PAGE = "lab_guide";

	private static boolean[] milestones() {
		boolean core = Labyrinth.hasCore() || Labyrinth.start.sanctuaryDone;
		return Labyrinth.guide.milestones( Labyrinth.start.killedBeast >= 0, core );
	}

	//The character's current step (GuideRules.GATE to DONE).
	public static int step() {
		return GuideRules.step( milestones() );
	}

	//Unlocks the page of the current step if it is new, and flashes the journal button for it.
	public static void refresh() {
		int pages = GuideRules.pages( Labyrinth.guide.pages, step() );
		if (pages == Labyrinth.guide.pages) return;
		Labyrinth.guide.pages = pages;
		pendingFlash = true;
		flushFlash();
	}

	//Runs on every level arrival: notes where the hero is, then refreshes.
	public static void onArrive() {
		GuideState guide = Labyrinth.guide;
		if (SanctuaryRules.isHub( Dungeon.depth, Dungeon.branch )) guide.reachedSanctuary = true;
		if (SanctuaryRules.lairOf( Dungeon.depth, Dungeon.branch ) >= 0) guide.enteredLair = true;
		if (Dungeon.depth > 0 && Labyrinth.start.sanctuaryDone) guide.tookPortal = true;
		refresh();
	}

	public static void onClerkTalked() {
		Labyrinth.guide.talkedClerk = true;
		refresh();
	}

	//Flashes the journal button for a page that unlocked earlier. Needs a game scene, and never runs during
	//Shattered's intro (only a real guide page ends it).
	public static void flushFlash() {
		if (!pendingFlash || !( Game.scene() instanceof GameScene ) || SPDSettings.intro()
				|| Dungeon.hero == null || Dungeon.hero.sprite == null) {
			return;
		}
		pendingFlash = false;
		WndJournal.last_index = 1;
		GLog.p( Messages.get( Guide.class, "filed" ) );
		GameScene.flashForDocument( Document.ADVENTURERS_GUIDE, FLASH_PAGE );
	}

	//Adds the guide section to the guide list: one entry per unlocked page.
	public static void addToJournal( ScrollingListPane list ) {
		if (Dungeon.hero == null) return;
		list.addTitle( Messages.get( Guide.class, "journal_title" ) );
		for (int page = 0; page < Labyrinth.guide.pages && page < GuideRules.PAGES; page++) {
			String key = "step_" + page;
			list.addItem( new ScrollingListPane.ListItem( new ItemSprite( ItemSpriteSheet.GUIDE_PAGE ), null,
					Messages.titleCase( Messages.get( Guide.class, key + ".title" ) ) ) {
				@Override
				public boolean onClick( float x, float y ) {
					if (!inside( x, y )) return false;
					Sample.INSTANCE.play( Assets.Sounds.CLICK );
					Game.scene().addToFront( new WndStory( new ItemSprite( ItemSpriteSheet.GUIDE_PAGE ),
							Messages.get( Guide.class, key + ".title" ), Messages.get( Guide.class, key + ".body" ) ) );
					return true;
				}
			} );
		}
	}
}
