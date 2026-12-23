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
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;

import java.util.Locale;

//One 16x16 button for one active: the power icon (or the type's icon), the time in the top corner, the cost in the corner
//(a short word for a follow-up tap). A tap uses it; a long press or right click opens the details.
//Greyed, but still tappable, when it cannot be used, so the tap can say why.
public class EssenceBarButton extends StyledButton {

	static final float GREYED_ALPHA = 0.4f;

	private EssenceBarModel.Entry entry;
	private final RenderedTextBlock cost;
	private final RenderedTextBlock time;

	public EssenceBarButton( EssenceBarModel.Entry entry ) {
		super( Chrome.Type.GREY_BUTTON_TR, "", 5 );
		icon( new Image( Assets.Custom.ITEMS_CUSTOM ) );
		cost = PixelScene.renderTextBlock( "", 5 );
		add( cost );
		time = PixelScene.renderTextBlock( "", 5 );
		add( time );
		set( entry );
	}

	//Shows another entry on this same button, so the bar need not rebuild its buttons.
	public void set( EssenceBarModel.Entry entry ) {
		this.entry = entry;
		icon.frame( ItemSpriteSheet.getFrame( ItemSpriteSheet.CUST + EssenceIcons.barFrame( entry.type, entry.active, entry.follow ) ) );
		cost.text( label( entry ) );
		time.text( Messages.get( EssenceBarButton.class, entry.timeKey ) );
		float alpha = entry.usable ? 1f : GREYED_ALPHA;
		bg.alpha( alpha );
		icon.alpha( alpha );
		cost.alpha( alpha );
		time.alpha( alpha );
		layout();
	}

	//The cost digit, or a short word for a follow-up tap.
	static String label( EssenceBarModel.Entry entry ) {
		switch (entry.follow) {
			case THROW:
				return Messages.get( EssenceBarButton.class, "throw_short" );
			case LET_GO:
				return Messages.get( EssenceBarButton.class, "let_go_short" );
			default:
				return Integer.toString( entry.cost );
		}
	}

	@Override
	protected void layout() {
		super.layout();
		if (cost == null || time == null) return;
		icon.x = x + ( width() - icon.width() ) / 2f;
		icon.y = y + ( height() - icon.height() ) / 2f;
		cost.setPos( x + width() - cost.width() - 2, y + height() - cost.height() - 1 );
		time.setPos( x + width() - time.width() - 2, y + 1 );
		PixelScene.align( icon );
		PixelScene.align( time );
		PixelScene.align( cost );
	}

	@Override
	protected void onClick() {
		if (GameScene.interfaceBlockingHero()) return;
		if (!entry.usable) {
			GLog.w( Messages.get( EssenceBarButton.class, "reason_" + entry.reason.name().toLowerCase( Locale.ENGLISH ) ) );
			return;
		}
		EssenceActives.start( entry.slot, entry.active );
	}

	@Override
	protected void onRightClick() {
		openDetails();
	}

	@Override
	protected boolean onLongClick() {
		openDetails();
		return true;
	}

	private static void openDetails() {
		if (!GameScene.showingWindow()) GameScene.show( new WndEssences() );
	}
}
