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
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;

//The essence details: Soul Power, the total bonus, then one block per slot with its rolled
//lines, passive and a button per active. Locked slots show their level.
public class WndEssences extends Window {

	private static final int WIDTH = 130;
	private static final int MARGIN = 3;
	private static final int BUTTON_HEIGHT = 14;
	private static final int GAP = 3;

	private float pos = MARGIN;

	public WndEssences() {
		super();
		addText( Messages.get( this, "title" ), 9, TITLE_COLOR );
		addText( Messages.get( this, "pool", Labyrinth.essences.pool().points(), EssenceHooks.poolMax() ), 6, 0xFFFFFF );
		addText( Messages.get( this, "total", EssenceHooks.statLines( Labyrinth.essences.totalStats() ) ), 5, 0xAAAAAA );
		pos += GAP;
		int open = EssenceHooks.openSlots( Dungeon.hero );
		for (int slot = 0; slot < EssenceRules.MAX_SLOTS; slot++) {
			if (slot >= open) {
				addText( Messages.get( this, "locked", slot + 1, EssenceRules.levelForSlot( slot ) ), 5, 0x888888 );
			} else if (Labyrinth.essences.slot( slot ) == null) {
				addText( Messages.get( this, "empty", slot + 1 ), 6, 0xCCCCCC );
			} else {
				addRow( slot, Labyrinth.essences.slot( slot ) );
			}
			pos += GAP;
		}
		resize( WIDTH, (int) pos + MARGIN );
	}

	private void addText( String text, int size, int color ) {
		RenderedTextBlock block = PixelScene.renderTextBlock( text, size );
		block.hardlight( color );
		block.maxWidth( WIDTH - MARGIN * 2 );
		block.setPos( MARGIN, pos );
		add( block );
		pos = block.bottom() + 1;
	}

	private void addRow( final int slot, EssenceSlot held ) {
		EssenceType type = held.type();
		addText( Messages.get( this, slot == 0 ? "core_row" : "row", slot + 1, EssenceHooks.typeName( type ) ), 6, type.tint() );
		addText( EssenceHooks.statLines( Labyrinth.essences.effectiveStats( slot ) ), 5, 0xFFFFFF );
		addText( EssenceHooks.passiveText( type ), 5, 0xAAAAAA );
		if (slot > 0) addText( EssenceHooks.riderLine( held ), 5, 0x99DD99 );
		for (final EssenceActive ability : EssenceOrder.activesOf( type )) {
			RedButton button = new RedButton( Messages.get( this, "active", EssenceHooks.activeName( ability ), EssenceActives.isFollowUp( ability ) ? 0 : ability.cost ), 6 ) {
				@Override
				protected void onClick() {
					hide();
					EssenceActives.start( slot, ability );
				}
			};
			button.enable( EssenceActives.usable( ability ) );
			button.setRect( MARGIN, pos, WIDTH - MARGIN * 2, BUTTON_HEIGHT );
			add( button );
			pos = button.bottom() + 1;
		}
	}
}
