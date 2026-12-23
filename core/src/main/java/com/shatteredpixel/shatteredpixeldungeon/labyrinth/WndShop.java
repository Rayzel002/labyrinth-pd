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
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.labyrinth.ShopStock.Purchase;
import com.shatteredpixel.shatteredpixeldungeon.labyrinth.ShopStock.Stall;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.CurrencyIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.ItemButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoItem;

//The town stalls' buy window: one row per item with its icon, what is left and a buy button.
//Nothing lies on the ground. Prices come from ShopStock (the same as Shopkeeper.sellPrice at depth 0).
public class WndShop extends Window {

	//the width of Shattered's service windows in portrait (WndBlacksmith)
	private static final int WIDTH = 120;
	private static final int GAP = 2;
	private static final int ROW_HEIGHT = 22; //two lines of size-6 text fit
	private static final int ICON = 18;
	private static final int BUTTON_WIDTH = 48;
	private static final int BUTTON_HEIGHT = 18;

	private final Stall stall;
	private final TownNpc keeper;

	public WndShop( Stall stall, TownNpc keeper ) {
		super();
		this.stall = stall;
		this.keeper = keeper;
		CurrencyIndicator.showGold = true;

		IconTitle titlebar = new IconTitle();
		titlebar.icon( keeper.sprite() );
		titlebar.label( Messages.titleCase( keeper.name() ) );
		titlebar.setRect( 0, 0, WIDTH, 0 );
		add( titlebar );

		RenderedTextBlock message = PixelScene.renderTextBlock( keeper.line(), 6 );
		message.maxWidth( WIDTH );
		message.setPos( 0, titlebar.bottom() + GAP );
		add( message );

		float pos = message.bottom() + GAP * 2;
		for (String key : ShopStock.keys( stall )) {
			addRow( key, pos );
			pos += ROW_HEIGHT;
		}
		resize( WIDTH, (int) pos );
	}

	private void addRow( String key, float y ) {
		Item shown = StartItems.make( key ).identify();
		int left = Labyrinth.shop.left( stall, key );
		int price = ShopStock.priceOf( key );
		Purchase purchase = ShopStock.check( Dungeon.gold, price, left );

		ItemButton icon = new ItemButton() {
			@Override
			protected void onClick() {
				GameScene.show( new WndInfoItem( shown ) );
			}
		};
		icon.item( shown );
		icon.setRect( 0, y, ICON, ICON );
		add( icon );

		RedButton buy = new RedButton( buttonLabel( purchase, price ), 6 ) {
			@Override
			protected void onClick() {
				if (buy( stall, key )) {
					hide();
					GameScene.show( new WndShop( stall, keeper ) );
				}
			}
		};
		if (purchase == Purchase.OK) buy.icon( new ItemSprite( ItemSpriteSheet.GOLD ) );
		buy.enable( purchase == Purchase.OK );
		buy.setRect( WIDTH - BUTTON_WIDTH, y, BUTTON_WIDTH, BUTTON_HEIGHT );
		add( buy );

		String text = Messages.titleCase( shown.name() ) + "\n" + Messages.get( WndShop.class, "left", left );
		RenderedTextBlock name = PixelScene.renderTextBlock( text, 6 );
		name.maxWidth( WIDTH - ICON - BUTTON_WIDTH - GAP * 2 );
		name.setPos( ICON + GAP, y + ( ICON - name.height() ) / 2 );
		add( name );
	}

	private static String buttonLabel( Purchase purchase, int price ) {
		switch (purchase) {
			case SOLD_OUT: return Messages.get( WndShop.class, "sold_out" );
			case NO_GOLD: return Messages.get( WndShop.class, "no_gold" );
			default: return Messages.get( WndShop.class, "buy", price );
		}
	}

	//Sells one of the item to the hero; true when it was sold. The gold is taken only once the pack
	//can hold the item (a full pack keeps the gold). Same as WndTradeItem.buy: gold off, uses counted, picked up
	//(dropped at the hero's feet if the pickup still fails).
	static boolean buy( Stall stall, String key ) {
		int price = ShopStock.priceOf( key );
		if (ShopStock.check( Dungeon.gold, price, Labyrinth.shop.left( stall, key ) ) != Purchase.OK) return false;
		Item item = StartItems.make( key ).identify();
		if (!Dungeon.hero.belongings.backpack.canHold( item )) {
			GLog.w( Messages.get( WndShop.class, "bag_full" ) );
			return false;
		}
		Labyrinth.shop.take( stall, key );
		Dungeon.gold -= price;
		Catalog.countUses( Gold.class, price );
		if (!item.doPickUp( Dungeon.hero )) {
			Dungeon.level.drop( item, Dungeon.hero.pos ).sprite.drop();
		}
		return true;
	}

	@Override
	public void hide() {
		super.hide();
		//as WndTradeItem.hide: let the gold counter fade again
		CurrencyIndicator.showGold = false;
	}
}
