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
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.Game;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.RectF;

import java.util.ArrayList;
import java.util.List;

//The essence bar on the screen edge: a Soul Power bottle whose fill shows the points, with the numbers beside it
//(a tap opens the details window), then a button per active. Rebuilt only when its signature changes, never every frame.
public class EssenceBar extends Component {

	private IconButton bottle;
	private RenderedTextBlock points;
	private final List<EssenceBarButton> buttons = new ArrayList<EssenceBarButton>();
	private final boolean flipped;
	private final EssenceBarModel.Key key = new EssenceBarModel.Key();
	private final int interfaceSize = SPDSettings.interfaceSize();

	private EssenceBar( boolean flipped ) {
		super();
		this.flipped = flipped;
	}

	//Called from Labyrinth.installUi each time the game scene is built.
	public static void install() {
		if (!( Game.scene() instanceof GameScene ) || PixelScene.uiCamera == null) return;
		RectF insets = ( (PixelScene) Game.scene() ).getCommonInsets();
		boolean flip = SPDSettings.flipTags();
		EssenceBar bar = new EssenceBar( flip );
		bar.camera = PixelScene.uiCamera;
		float width = EssenceBarLayout.PILL_WIDTH;
		float x = EssenceBarLayout.xFor( flip, PixelScene.uiCamera.width, insets.left, insets.right, width );
		bar.setRect( x, EssenceBarLayout.topFor( SPDSettings.interfaceSize(), flip ), width, EssenceBarLayout.PILL_HEIGHT );
		Game.scene().add( bar );
		bar.refresh();
	}

	@Override
	protected void createChildren() {
		bottle = new IconButton( new Image( Assets.Custom.ITEMS_CUSTOM ) ) {
			@Override
			protected void onClick() {
				if (!GameScene.showingWindow() && Dungeon.hero != null) GameScene.show( new WndEssences() );
			}
		};
		bottle.icon().frame( ItemSpriteSheet.getFrame( ItemSpriteSheet.CUST + EssenceIcons.BOTTLE_ROW ) );
		add( bottle );
		points = PixelScene.renderTextBlock( "", 5 );
		add( points );
	}

	@Override
	protected void layout() {
		if (bottle == null || points == null) return;
		float bottleX = EssenceBarLayout.iconX( flipped, x, width, 0 );
		bottle.setRect( bottleX, y, EssenceBarLayout.ICON_SIZE, EssenceBarLayout.PILL_HEIGHT );
		float textX = flipped ? bottleX - EssenceBarLayout.GAP - points.width()
				: bottleX + EssenceBarLayout.ICON_SIZE + EssenceBarLayout.GAP;
		points.setPos( textX, y + ( EssenceBarLayout.PILL_HEIGHT - points.height() ) / 2f );
		PixelScene.align( points );
		float limit = EssenceBarLayout.bottomLimit( PixelScene.uiCamera.height, interfaceSize );
		int perColumn = EssenceBarLayout.maxIcons( y, limit );
		for (int i = 0; i < buttons.size(); i++) {
			float iconX = EssenceBarLayout.iconX( flipped, x, width, EssenceBarLayout.columnOf( i, perColumn ) );
			float iconY = EssenceBarLayout.iconTop( y, EssenceBarLayout.rowOf( i, perColumn ) );
			buttons.get( i ).setRect( iconX, iconY, EssenceBarLayout.ICON_SIZE, EssenceBarLayout.ICON_SIZE );
		}
	}

	@Override
	public void update() {
		super.update();
		refresh();
	}

	private void refresh() {
		Hero hero = Dungeon.hero;
		if (hero == null || Labyrinth.essences == null) return;
		Char holder = HoldVerb.heldBy( hero );
		Held held = holder == null ? null : HoldVerb.holdOn( holder );
		boolean holding = holder != null;
		boolean throwable = held != null && held.link().throwable();
		EssenceActive origin = held == null ? null : held.link().origin();
		int points = Labyrinth.essences.pool().points();
		int max = EssenceHooks.poolMax();
		boolean ready = hero.ready && hero.isAlive();
		boolean instantUsed = !EssenceActives.instantAllowed();
		if (!key.update( Labyrinth.essences, points, max, Dungeon.depth, ready, holding, origin, throwable, instantUsed )) return;
		bottle.icon().frame( ItemSpriteSheet.getFrame( ItemSpriteSheet.CUST + EssenceIcons.bottleFrame( points, max ) ) );
		this.points.text( Messages.get( this, "pill", points, max ) );
		layout();
		rebuild( EssenceBarModel.entries( Labyrinth.essences, points, Dungeon.depth, ready, holding, origin, throwable, instantUsed ) );
	}

	//Reuses the buttons when the count is unchanged; otherwise removes and rebuilds them.
	private void rebuild( List<EssenceBarModel.Entry> entries ) {
		if (entries.size() == buttons.size()) {
			for (int i = 0; i < entries.size(); i++) buttons.get( i ).set( entries.get( i ) );
			return;
		}
		for (EssenceBarButton old : buttons) {
			remove( old );
			old.destroy();
		}
		buttons.clear();
		for (EssenceBarModel.Entry entry : entries) {
			EssenceBarButton button = new EssenceBarButton( entry );
			button.camera = camera;
			add( button );
			buttons.add( button );
		}
		layout();
	}
}
