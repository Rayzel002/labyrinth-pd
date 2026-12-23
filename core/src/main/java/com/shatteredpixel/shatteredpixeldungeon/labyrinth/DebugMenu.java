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
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.MailArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Sword;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.input.KeyEvent;
import com.watabou.noosa.Game;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Signal;

import java.util.ArrayList;

//Debug-only window for play-testing: jump between floors, level up, clear a floor, map it, get items.
//Opened with F9 from the game scene. Does nothing unless DeviceCompat.isDebug().
public class DebugMenu {

	private static final int TEST_KIT_UPGRADES = 3;
	private static final int BUTTON_WIDTH = 30;
	private static final int BUTTON_HEIGHT = 14;

	private static Signal.Listener<KeyEvent> keyListener;
	private static final TeleportBack back = new TeleportBack();
	private static Level backLevel;

	//Registers the F9 and backtick listener and adds the on-screen DEBUG button to the game scene.
	//Called from GameScene.create after the UI camera exists. Calling it again replaces the old
	//listener, so entering the game scene many times never stacks listeners.
	public static void install() {
		if (!DeviceCompat.isDebug()) return;
		if (keyListener != null) KeyEvent.removeKeyListener( keyListener );
		keyListener = new Signal.Listener<KeyEvent>() {
			@Override
			public boolean onSignal( KeyEvent event ) {
				if (event.pressed || !DebugJump.isOpenKey( event.code )) return false;
				return open();
			}
		};
		KeyEvent.addKeyListener( keyListener );
		addButton();
	}

	//Left edge, beside the essence bar's pill: clear of the status pane (top left), quickslots (bottom) and menu (top right).
	private static void addButton() {
		if (!(Game.scene() instanceof GameScene) || PixelScene.uiCamera == null) return;
		RedButton button = new RedButton( Messages.get( DebugMenu.class, "button" ), 6 ) {
			@Override
			protected void onClick() {
				open();
			}
		};
		button.camera = PixelScene.uiCamera;
		float insetLeft = ( (PixelScene) Game.scene() ).getCommonInsets().left;
		button.setRect( EssenceBarLayout.debugX( SPDSettings.flipTags(), insetLeft ),
				EssenceBarLayout.topFor( SPDSettings.interfaceSize(), SPDSettings.flipTags() ), BUTTON_WIDTH, BUTTON_HEIGHT );
		Game.scene().add( button );
	}

	private static boolean open() {
		if (!DeviceCompat.isDebug() || !(Game.scene() instanceof GameScene)) return false;
		if (GameScene.showingWindow() || Dungeon.hero == null || Dungeon.level == null) return false;
		page( "title", mainLabels(), mainActions(), null );
		return true;
	}

	private static String[] mainLabels() {
		return new String[]{ msg( "page_floors" ), msg( "page_travel" ), msg( "page_hero" ), msg( "page_monsters" ) };
	}

	private static Runnable[] mainActions() {
		return new Runnable[]{
				() -> page( "page_floors", floorLabels(), floorActions(), null ),
				DebugMenu::openTravel,
				() -> page( "page_hero", heroLabels(), heroActions(), null ),
				DebugVerbMenu::open };
	}

	private static void page( String titleKey, String[] labels, Runnable[] actions, boolean[] enabled ) {
		DebugPager.show( msg( titleKey ), msg( "body" ), labels, actions, enabled );
	}

	private static void openTravel() {
		boolean[] flags = { true, backAvailable(), true, hasExit(), strongest() != null, portalCell() != -1 };
		page( "travel", travelLabels(), travelActions(), flags );
	}

	private static String msg( String key, Object... args ) {
		return Messages.get( DebugMenu.class, key, args );
	}

	private static String[] floorLabels() {
		ArrayList<String> out = new ArrayList<>();
		for (int depth : DebugJump.targets()) {
			out.add( msg( "jump_" + DebugJump.labelKey( depth ), depth ) );
		}
		out.add( msg( "jump_hub" ) );
		out.add( msg( "sanctuary_reset" ) );
		return out.toArray( new String[0] );
	}

	private static Runnable[] floorActions() {
		int[] targets = DebugJump.targets();
		Runnable[] out = new Runnable[targets.length];
		for (int i = 0; i < targets.length; i++) {
			final int depth = targets[i];
			out[i] = () -> jumpTo( depth );
		}
		//the two Sanctuary entries come last
		out = java.util.Arrays.copyOf( out, targets.length + 2 );
		out[targets.length] = DebugMenu::jumpToHub;
		out[targets.length + 1] = DebugMenu::resetSanctuary;
		return out;
	}

	private static String[] travelLabels() {
		return new String[]{ msg( "tp_tap" ), msg( "tp_back" ), msg( "tp_start" ), msg( "tp_exit" ),
				msg( DebugJump.strongestLabelKey( bossPresent() ) ), msg( "tp_portal" ) };
	}

	private static Runnable[] travelActions() {
		return new Runnable[]{
				DebugMenu::pickCell,
				DebugMenu::teleportBack,
				() -> teleportNear( Dungeon.level.entrance() ),
				() -> teleportNear( Dungeon.level.exit() ),
				() -> teleportNear( bossCell() ),
				() -> teleportTo( portalCell() ) };
	}

	private static String[] heroLabels() {
		return new String[]{ msg( "level1" ), msg( "level5" ), msg( "heal" ), msg( "kill" ), msg( "reveal" ),
				msg( "upgrade" ), msg( "strength" ), msg( "kit" ), msg( "essence" ), msg( "random_essence" ), msg( "remove_essence" ),
				msg( "pool" ), msg( "pool_empty" ), msg( "clear_essences" ), msg( "cycle_tier" ), msg( "open_prison" ) };
	}

	private static Runnable[] heroActions() {
		return new Runnable[]{
				() -> levelUp( Dungeon.hero, 1 ),
				() -> levelUp( Dungeon.hero, 5 ),
				() -> heal( Dungeon.hero ),
				DebugMenu::killAll,
				DebugMenu::reveal,
				() -> give( new ScrollOfUpgrade() ),
				() -> give( new PotionOfStrength() ),
				DebugMenu::giveKit,
				DebugEssenceMenu::give,
				DebugEssenceMenu::random,
				DebugEssenceMenu::remove,
				DebugEssenceMenu::fillPool,
				DebugEssenceMenu::emptyPool,
				DebugEssenceMenu::clearAll,
				DebugMenu::nextCycleTier,
				DebugMenu::togglePrison };
	}

	//Same path as DiveDeath's trip home: RETURN mode, arriving on the entrance (pos -1) of dungeon floors.
	private static void jumpTo( int depth ) {
		if (!DebugJump.isTarget( depth )) return;
		Hero hero = Dungeon.hero;
		hero.interrupt();
		Level.beforeTransition();
		InterlevelScene.returnDepth = depth;
		InterlevelScene.returnBranch = 0;
		InterlevelScene.returnPos = depth == 0 ? TownLayout.spawnCell() : -1;
		InterlevelScene.mode = InterlevelScene.Mode.RETURN;
		Game.switchScene( InterlevelScene.class );
	}

	//Same trip, into the Sanctuary hub (depth 0, branch 2).
	private static void jumpToHub() {
		Hero hero = Dungeon.hero;
		hero.interrupt();
		Level.beforeTransition();
		InterlevelScene.returnDepth = 0;
		InterlevelScene.returnBranch = SanctuaryRules.HUB_BRANCH;
		InterlevelScene.returnPos = SanctuaryLayout.arrivalCell();
		InterlevelScene.mode = InterlevelScene.Mode.RETURN;
		Game.switchScene( InterlevelScene.class );
	}

	//Forgets the Sanctuary (every lair open, beasts rebuilt) and walks to the town so nothing stale stays loaded.
	private static void resetSanctuary() {
		Sanctuary.resetAll();
		jumpTo( 0 );
	}

	// ---- teleport ----

	private static boolean hasExit() {
		return Dungeon.level.getTransition( LevelTransition.Type.REGULAR_EXIT ) != null;
	}

	//The strongest living enemy (a real boss always outranks the rest), or null.
	private static Mob strongest() {
		ArrayList<Mob> mobs = new ArrayList<>();
		for (Mob mob : Dungeon.level.mobs) {
			if (mob.alignment == Char.Alignment.ENEMY && mob.isAlive()) mobs.add( mob );
		}
		int[] scores = new int[mobs.size()];
		for (int i = 0; i < scores.length; i++) {
			Mob mob = mobs.get( i );
			scores[i] = DebugJump.score( mob.HT, Char.hasProp( mob, Char.Property.BOSS ) );
		}
		int best = DebugJump.strongest( scores );
		return best == -1 ? null : mobs.get( best );
	}

	private static boolean bossPresent() {
		Mob mob = strongest();
		return mob != null && Char.hasProp( mob, Char.Property.BOSS );
	}

	private static int bossCell() {
		Mob mob = strongest();
		return mob == null ? -1 : mob.pos;
	}

	//A new level object (new floor, regenerated floor, new run or a load) forgets the old cell.
	private static boolean backAvailable() {
		if (backLevel != Dungeon.level) {
			back.clear();
			backLevel = Dungeon.level;
		}
		return back.has( Dungeon.depth );
	}

	//Returns to the cell before the last debug teleport on this floor; pressing it again goes forward again.
	private static void teleportBack() {
		backAvailable();
		int cell = back.peek( Dungeon.depth );
		if (cell == -1 || !canStandOn( cell )) {
			GLog.w( msg( cell == -1 ? "tp_none" : "tp_blocked" ) );
			return;
		}
		back.take( Dungeon.depth, Dungeon.hero.pos );
		moveHero( cell );
	}

	//A free cell beside the labyrinth portal (Portal's own stand-cell rule), or -1 when no portal is open.
	private static int portalCell() {
		Level level = Dungeon.level;
		for (int cell = 0; cell < level.length(); cell++) {
			if (Portal.isPortal( cell )) {
				int stand = Portal.standCell( cell );
				if (stand != -1) return stand;
			}
		}
		return -1;
	}

	private static void pickCell() {
		GameScene.selectCell( new CellSelector.Listener() {
			@Override
			public void onSelect( Integer cell ) {
				if (cell == null || cell < 0) return;
				teleportTo( cell );
			}

			@Override
			public String prompt() {
				return msg( "tp_prompt" );
			}
		} );
	}

	//Moves the hero to a free cell next to the target (the target itself may be stairs or a mob).
	private static void teleportNear( int target ) {
		Level level = Dungeon.level;
		if (target < 0 || target >= level.length()) {
			GLog.w( msg( "tp_none" ) );
			return;
		}
		for (int offset : PathFinder.NEIGHBOURS8) {
			int cell = target + offset;
			if (cell >= 0 && cell < level.length() && level.adjacent( target, cell ) && isFree( cell )) {
				teleportTo( cell );
				return;
			}
		}
		GLog.w( msg( "tp_none" ) );
	}

	static boolean isFree( int cell ) {
		Level level = Dungeon.level;
		return level.passable[cell] && !level.avoid[cell] && Actor.findChar( cell ) == null
				&& level.getTransition( cell ) == null;
	}

	//Mirrors ScrollOfTeleportation.teleportToLocation without its reachability check: any passable cell.
	private static void teleportTo( int cell ) {
		if (!canStandOn( cell )) {
			GLog.w( msg( "tp_blocked" ) );
			return;
		}
		backAvailable();
		back.remember( Dungeon.depth, Dungeon.hero.pos );
		moveHero( cell );
	}

	//Inside the map, passable, and free of any character but the hero.
	private static boolean canStandOn( int cell ) {
		Level level = Dungeon.level;
		return cell >= 0 && cell < level.length() && level.passable[cell]
				&& (Actor.findChar( cell ) == null || Actor.findChar( cell ) == Dungeon.hero);
	}

	private static void moveHero( int cell ) {
		Level level = Dungeon.level;
		Hero hero = Dungeon.hero;
		hero.interrupt();
		ScrollOfTeleportation.appear( hero, cell );
		level.occupyCell( hero );
		Buff.detach( hero, Roots.class );
		Dungeon.observe();
		GameScene.updateFog();
	}

	private static void levelUp( Hero hero, int levels ) {
		for (int i = 0; i < levels; i++) {
			hero.earnExp( hero.maxExp(), DebugMenu.class );
		}
		heal( hero );
	}

	private static void heal( Hero hero ) {
		hero.HP = hero.HT;
		hero.updateHT( false );
		hero.HP = hero.HT;
	}

	//Enemies the hero can see only, so town NPCs, allies and anything behind a closed door (a lair's beast) survive.
	//die() runs each mob's own death hooks, Goo's included.
	private static void killAll() {
		Hero hero = Dungeon.hero;
		for (Mob mob : new ArrayList<>( Dungeon.level.mobs )) {
			if (mob.alignment == Char.Alignment.ENEMY && mob.isAlive() && Dungeon.level.heroFOV[mob.pos]) {
				mob.die( hero );
			}
		}
	}

	//Steps the monster cycle tier used for scaling new monsters (none, 0..4); affects floors built afterwards.
	//Opens or shuts the Prison for play-testing. Never saved: a restart shuts it again.
	private static void togglePrison() {
		GLog.i( msg( Labyrinth.togglePrisonOpen() ? "open_prison_on" : "open_prison_off" ) );
	}

	private static void nextCycleTier() {
		int tier = Labyrinth.nextCycleOverride();
		GLog.i( msg( tier < 0 ? "cycle_tier_none" : "cycle_tier_set", tier ) );
	}

	private static void reveal() {
		Level level = Dungeon.level;
		for (int i = 0; i < level.length(); i++) {
			if (level.discoverable[i]) {
				level.mapped[i] = true;
			}
		}
		GameScene.updateMap();
		GameScene.updateFog();
	}

	private static void give( Item item ) {
		Item known = item.identify();
		if (!known.collect()) {
			Dungeon.level.drop( known, Dungeon.hero.pos );
		}
		GLog.p( Messages.get( DebugMenu.class, "given", known.name() ) );
	}

	private static void giveKit() {
		give( new Sword().identify().upgrade( TEST_KIT_UPGRADES ) );
		give( new MailArmor().identify().upgrade( TEST_KIT_UPGRADES ) );
	}
}
