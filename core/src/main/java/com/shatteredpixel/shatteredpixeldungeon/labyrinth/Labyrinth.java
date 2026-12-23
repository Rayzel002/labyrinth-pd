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
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Snake;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.Rankings;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.labyrinth.PowerLedger.Kind;
import com.shatteredpixel.shatteredpixeldungeon.levels.DeadEndLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndStory;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;

//The single entry point upstream code calls into, so every change to
//Shattered's own files stays a one-line hook.
public class Labyrinth {

	public static final String FOUND_KEY = "lab_found";

	private static final String EXPEDITION = "lab_expedition";
	private static final String PENDING = "lab_pending";
	private static final String REGION = "lab_region";
	private static final String POWER = "lab_power";
	private static final String ESSENCE = "lab_essence";
	private static final String PRIMER = "lab_primer";

	public static Expedition expedition = new Expedition();

	static PendingRemains pendingRemains = null;

	public static RegionState regions = new RegionState();

	public static PowerLedger power = new PowerLedger();

	public static EssenceState essences = new EssenceState();

	public static GuildPrimer primer = new GuildPrimer();

	public static StartState start = new StartState();

	public static ShopState shop = new ShopState();

	public static GuideState guide = new GuideState();

	static {
		//Hunter's mark was retired: an old save loads it as a buff that refuses to attach
		Bundle.addAlias( RetiredBuff.class, "com.shatteredpixel.shatteredpixeldungeon.labyrinth.HuntersMark" );
	}

	//LimitedDrops counts shown to the level being built; -1 when no level is being built.
	private static int presentedSou = -1;
	private static int presentedPos = -1;

	public static void reset() {
		expedition = new Expedition();
		pendingRemains = null;
		regions = new RegionState();
		power = new PowerLedger();
		essences = new EssenceState();
		primer = new GuildPrimer();
		start = new StartState();
		shop = new ShopState();
		guide = new GuideState();
		Guide.clearPending();
		presentedSou = presentedPos = -1;
		DiveDeath.clear();
	}

	public static void store( Bundle bundle ) {
		bundle.put( EXPEDITION, expedition );
		bundle.put( REGION, regions );
		bundle.put( POWER, power );
		bundle.put( ESSENCE, essences );
		bundle.put( PRIMER, primer );
		bundle.put( StartState.KEY, start );
		bundle.put( ShopState.KEY, shop );
		bundle.put( GuideState.KEY, guide );
		if (pendingRemains != null) {
			bundle.put( PENDING, pendingRemains );
		}
	}

	public static void restore( Bundle bundle ) {
		reset();
		expedition.restoreFromBundle( bundle.getBundle( EXPEDITION ) );
		if (bundle.contains( REGION )) {
			regions.restoreFromBundle( bundle.getBundle( REGION ) );
		}
		if (bundle.contains( POWER )) {
			power.restoreFromBundle( bundle.getBundle( POWER ) );
		} else {
			power.migrateFrom( Dungeon.LimitedDrops.UPGRADE_SCROLLS.count, Dungeon.LimitedDrops.STRENGTH_POTIONS.count );
		}
		//old saves: gear exists only in a region's first layout, so every reshuffled region is capped
		//(after both the regions and the ledger are restored)
		int[] cycles = new int[PowerLedger.REGIONS];
		for (int r = 0; r < cycles.length; r++) cycles[r] = regions.cycleOf( r );
		power.capFrom( cycles );
		if (bundle.contains( ESSENCE )) {
			essences.restoreFromBundle( bundle.getBundle( ESSENCE ) );
		}
		if (bundle.contains( PRIMER )) {
			primer.restoreFromBundle( bundle.getBundle( PRIMER ) );
		}
		//after the essences, which tell an old save with a core from one without
		start = StartState.load( bundle, hasCore() );
		shop = ShopState.load( bundle );
		guide = GuideState.load( bundle, migratedGuide() );
		//Shattered's restore gave the placeholder class's talents back; a hero without a class has none
		if (!start.classChosen && Dungeon.hero != null) StartKit.clearTalents( Dungeon.hero );
		if (bundle.contains( PENDING )) {
			pendingRemains = new PendingRemains();
			pendingRemains.restoreFromBundle( bundle.getBundle( PENDING ) );
		}
		//stats are fixed per type, so max HP follows the current table, not the saved one
		if (Dungeon.hero != null) Dungeon.hero.updateHT( false );
	}

	//The guide milestones of a save made before the guide existed, from what it already shows.
	private static boolean[] migratedGuide() {
		return GuideRules.migrate( start.killedBeast, start.lastLair, start.sanctuaryDone, hasCore(),
				expedition.divesStarted() );
	}

	//Runs on every level arrival, before the game is saved.
	public static void onSwitchLevel() {
		//the Sanctuary is depth 0 too, but it is not the town
		boolean town = Dungeon.depth == 0 && Dungeon.branch == 0;
		if (town) {
			Dungeon.hero.pos = TownGateRules.arrivalCell( expedition.inDive(),
					expedition.divesStarted() == 0 && !guide.reachedSanctuary,
					Dungeon.hero.pos, TownLayout.gateCell(), TownLayout.dungeonFrontCell(), TownLayout.spawnCell() );
		}
		if (DiveRules.onArrive( expedition, Dungeon.depth ) == DiveRules.Arrival.RETURNED_ALIVE) {
			for (Item item : Dungeon.hero.belongings) {
				item.foundQty = 0;
			}
			DiveDeath.clearHarmfulBuffs( Dungeon.hero, true );
		}
		if (town) {
			RegionReset.reshufflePending( regions, expedition, power );
		}
		RegionReset.onArrive( regions, Dungeon.level, Dungeon.depth, Dungeon.branch, expedition.divesStarted() );
		if (Dungeon.level instanceof TownLevel) {
			( (TownLevel) Dungeon.level ).restoreMissingNpcs();
			( (TownLevel) Dungeon.level ).removeOldShopHeaps();
			//loading a game also switches level, so only a real arrival refills the shelves
			if (InterlevelScene.mode != InterlevelScene.Mode.CONTINUE) shop.restock();
		}
		if (Dungeon.level instanceof SanctuaryHubLevel) {
			SanctuaryHubLevel hub = (SanctuaryHubLevel) Dungeon.level;
			hub.restoreMissingClerk();
			Dungeon.hero.pos = SanctuaryRules.hubArrival( Dungeon.hero.pos, SanctuaryLayout.gateCell( 0 ),
					start.lastLair, start.lastLair < 0 ? 0 : SanctuaryLayout.gateCell( start.lastLair ) );
			//from the town the hero steps off the stairs; an old hub rebuilt on load puts the hero at the foot of the nave
			Dungeon.hero.pos = SanctuaryRules.fromEntrance( Dungeon.hero.pos, SanctuaryLayout.entranceCell(),
					SanctuaryLayout.arrivalCell() );
			//only a load inside the rebuilt hub resets the spot; returning from a lair keeps that lair's gate (review)
			boolean rebuilt = hub.takeRebuiltOnLoad();
			if (rebuilt && InterlevelScene.mode == InterlevelScene.Mode.CONTINUE) Dungeon.hero.pos = SanctuaryLayout.arrivalCell();
		}
		//Order matters: the floor was already trimmed by afterCreateLevel, so the body's gear is
		//placed after the trim and survives it. Do not move this above the level creation.
		DiveDeath.placePending();
		EssenceHooks.onArrive();
		Guide.onArrive();
	}

	//True when the character has a core essence.
	public static boolean hasCore() {
		return !essences.wouldBecomeCore();
	}

	//Dungeon.init calls this instead of the class's own kit.
	public static void initHero( Hero hero ) {
		if (StartRules.STARTS_CLASSLESS) {
			StartKit.initHero( hero );
		} else {
			GamesInProgress.selectedClass.initHero( hero );
		}
	}

	//Called at the end of HeroSelectScene.create(): does what its start button does, with the placeholder class.
	public static void skipHeroSelect() {
		if (!StartRules.SKIP_HERO_SELECT) return;
		if (StartRules.clearsIntro( Rankings.INSTANCE.totalNumber )) SPDSettings.intro( false );
		GamesInProgress.selectedClass = startLooks()[0];
		Dungeon.hero = null;
		Dungeon.daily = Dungeon.dailyReplay = false;
		Dungeon.initSeed();
		ActionIndicator.clearAction();
		InterlevelScene.mode = InterlevelScene.Mode.DESCEND;
		Game.switchScene( InterlevelScene.class );
	}

	//The hero classes the start screen offers as looks: one placeholder until the looks are drawn.
	public static HeroClass[] startLooks() {
		return new HeroClass[]{ HeroClass.ROGUE };
	}

	//The hero's title in windows: "Adventurer" until a class is picked.
	public static String classlessTitle() {
		return Messages.get( Labyrinth.class, "adventurer" );
	}

	//The levels on branches Shattered does not know: the Sanctuary hub, else a dead end.
	public static Level extraLevel( int depth, int branch ) {
		if (SanctuaryRules.isHub( depth, branch )) return new SanctuaryHubLevel();
		if (SanctuaryRules.lairOf( depth, branch ) >= 0) return new LairLevel();
		return new DeadEndLevel();
	}

	//Debug-only: opens the Prison before its essences exist. Never saved.
	private static boolean prisonOpenOverride = false;

	//The last region that is built: the real constant, or one more while the debug override is on.
	public static int lastOpenRegion() {
		return prisonOpenOverride ? Math.max( RegionRules.LAST_OPEN_REGION, 1 ) : RegionRules.LAST_OPEN_REGION;
	}

	//Debug menu: flips the Prison override. Returns the new value.
	public static boolean togglePrisonOpen() {
		prisonOpenOverride = !prisonOpenOverride;
		return prisonOpenOverride;
	}

	//The regions the town gate can lead to right now.
	public static int[] unlockedRegions() {
		boolean[] cleared = new boolean[RegionState.REGIONS];
		for (int r = 0; r < cleared.length; r++) cleared[r] = regions.everCleared( r );
		return RegionRules.unlockedRegions( cleared, lastOpenRegion() );
	}

	//True when a stair up out of a new region's first floor is refused (the hero is told why).
	public static boolean refuseTransition( Hero hero, LevelTransition transition ) {
		if (!DiveRules.refusesClimb( Dungeon.depth, transition.type == LevelTransition.Type.REGULAR_ENTRANCE,
				transition.destDepth )) {
			return false;
		}
		Game.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				GameScene.show( new WndMessage( Messages.get( Labyrinth.class, "no_climb" ) ) );
			}
		} );
		return true;
	}

	//Runs when a region boss dies (Goo or Tengu): opens the way home beside its body.
	public static void onBossSlain( int pos ) {
		RegionReset.onBossSlain( regions, Dungeon.level, Dungeon.depth, Dungeon.branch, pos );
	}

	//The level seed, shifted by the region's cycle so a reshuffled region builds new floors.
	public static long cycleSeed( long seed, int depth, int branch ) {
		return branch == 0 ? RegionRules.cycleSeed( seed, regions.cycleOf( RegionRules.regionOf( depth ) ) ) : seed;
	}

	//True when the hero's death was turned into a trip home, so Hero.die must stop.
	public static boolean redirectDeath( Hero hero ) {
		return DiveDeath.redirect( hero );
	}

	//Runs at the start of the return trip, before the game is saved.
	public static void settleDeath() {
		DiveDeath.settle();
	}

	//True when a death is a trip home and must not be submitted to the rankings.
	public static boolean suppressRanking() {
		return !DiveRules.submitsRankingOnDeath( Dungeon.depth );
	}

	//Runs just before the hero tries to pick up a heap's top item.
	public static void onPickUp( Item item ) {
		if (Dungeon.depth > 0) {
			item.foundQty = item.quantity();
		}
	}

	//Runs after a successful pickup from the hero's cell.
	public static void onPickedUp() {
		int pos = Dungeon.hero.pos;
		if (DiveRules.bodyRecovered( expedition, Dungeon.depth, Dungeon.branch, pos, Dungeon.level.heaps.get( pos ) != null )) {
			expedition.recoverBody();
		}
	}

	private static boolean tracksPower() {
		int region = RegionRules.regionOf( Dungeon.depth );
		return Dungeon.branch == 0 && region >= 0 && region < PowerLedger.REGIONS;
	}

	//True on a character's first sewer run: the boss of the first region has never been beaten.
	public static boolean stagedRun() {
		return Dungeon.branch == 0 && RegionRules.regionOf( Dungeon.depth ) == 0
				&& VerbSpawnRules.staged( regions.everCleared( 0 ) );
	}

	//Runs on each mob Level.createMob makes: on a staged run's first floor a snake becomes a rat.
	public static Mob swapMob( Mob mob ) {
		if (mob != null && VerbSpawnRules.swapSnakeForRat( mob.getClass() == Snake.class, Dungeon.depth, stagedRun() )) {
			return scaleForCycle( new Rat() );
		}
		return scaleForCycle( mob );
	}

	//Debug-only override of the monster cycle tier; -1 means use the region's real cycle. Never saved.
	private static int cycleOverride = -1;

	//The cycle that scales regular monsters on the current floor.
	public static int monsterCycle() {
		if (cycleOverride >= 0) return cycleOverride;
		return regions.cycleOf( RegionRules.regionOf( Dungeon.depth ) );
	}

	//Debug menu: steps the override none, 0, 1 ... MAX_CYCLE, none. Returns the new value (-1 = none).
	public static int nextCycleOverride() {
		cycleOverride = cycleOverride >= CycleScaling.MAX_CYCLE ? -1 : cycleOverride + 1;
		return cycleOverride;
	}

	private static boolean scalable( Char ch ) {
		if (ch == null) return false;
		return CycleScaling.applies( tracksPower(), ch instanceof Mob, ch.alignment == Char.Alignment.ENEMY,
				Char.hasProp( ch, Char.Property.BOSS ) );
	}

	//Scales a freshly made mob's HP once. Only new mobs pass here; a loaded mob keeps its saved HT and HP,
	//so a reload never scales twice.
	public static <T extends Mob> T scaleForCycle( T mob ) {
		if (mob == null || !scalable( mob )) return mob;
		int cycle = monsterCycle();
		mob.HT = CycleScaling.scaledHp( mob.HT, cycle );
		mob.HP = CycleScaling.scaledHp( mob.HP, cycle );
		return mob;
	}

	//HP is fixed at spawn while damage reads the live cycle; safe because a cycle only changes on a Goo kill,
	//which reshuffles the whole region.
	//Damage a regular monster deals to the hero, scaled by the floor's cycle.
	public static int scaleDamage( Char attacker, int damage ) {
		return scalable( attacker ) ? CycleScaling.scaledDamage( damage, monsterCycle() ) : damage;
	}

	//True on a floor of a region's later layouts: no loot rooms, no secrets, no Potions of Experience.
	private static boolean reshuffledFloor() {
		return tracksPower() && LoadoutRules.reshuffled( regions.cycleOf( RegionRules.regionOf( Dungeon.depth ) ) );
	}

	//Runs in RegularLevel.initRooms: on a reshuffled floor drops banned special rooms, adds a standard
	//room for each one lost and returns how many special rooms remain.
	public static int trimSpecials( int specials, java.util.ArrayList<com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room> initRooms ) {
		return reshuffledFloor() ? LoadoutGuard.trimSpecials( specials, initRooms ) : specials;
	}

	//Runs in RegularLevel.initRooms: a reshuffled floor has no secret rooms.
	public static int secretCount( int secrets ) {
		return LoadoutRules.secretCount( secrets, reshuffledFloor() );
	}

	//Runs just before a new floor is built: Shattered sees how many power items this region has given.
	public static void beforeCreateLevel() {
		presentedSou = presentedPos = -1;
		if (reshuffledFloor()) LoadoutGuard.closeExperienceDeck();
		if (!tracksPower()) return;
		int region = RegionRules.regionOf( Dungeon.depth );
		presentedSou = power.presentedCount( Kind.UPGRADE, region );
		presentedPos = power.presentedCount( Kind.STRENGTH, region );
		Dungeon.LimitedDrops.UPGRADE_SCROLLS.count = presentedSou;
		Dungeon.LimitedDrops.STRENGTH_POTIONS.count = presentedPos;
	}

	//Runs just after a new floor is built: records what it placed, trims gear in a capped region and
	//drops floor gold piles in a reshuffled one (monster gold still drops).
	public static void afterCreateLevel( Level level ) {
		LoadoutGuard.reopenExperienceDeck();
		if (reshuffledFloor()) LoadoutGuard.swapExperience( level );
		VerbSpawns.onLevelCreated( level );
		if (tracksPower() && !RegionRules.goldPilesAllowed( regions.cycleOf( RegionRules.regionOf( Dungeon.depth ) ) )) {
			PowerScan.removeGoldPiles( level );
		}
		if (presentedSou < 0 || !tracksPower()) return;
		int region = RegionRules.regionOf( Dungeon.depth );
		power.recordSpawn( Kind.UPGRADE, region, Dungeon.LimitedDrops.UPGRADE_SCROLLS.count - presentedSou );
		power.recordSpawn( Kind.STRENGTH, region, Dungeon.LimitedDrops.STRENGTH_POTIONS.count - presentedPos );
		presentedSou = presentedPos = -1;
		if (!RegionRules.isBossDepth( Dungeon.depth )) {
			PowerScan.placeGear( power, level, Dungeon.depth );
		}
	}

	//Runs just before the game is saved: counts the power items still lying on the current floor.
	public static void beforeSave() {
		//Actor.fixTime() just shifted the game clock, so the instant guard's absolute turn is stale
		EssenceActives.resetInstants();
		//leaving a floor frees what the hero holds; a plain autosave (pause) keeps the hold
		if (Game.scene() instanceof InterlevelScene) HoldVerb.releaseAllHeld();
		if (Dungeon.level == null || !tracksPower()) return;
		int[] counts = PowerScan.countLevel( Dungeon.level, power.isCapped( RegionRules.regionOf( Dungeon.depth ) ) );
		for (Kind kind : Kind.values()) {
			power.setLying( kind, Dungeon.depth, counts[kind.ordinal()] );
		}
	}

	//Mob loot: before a region's first reshuffle gear drops as in Shattered; afterwards its
	//monsters drop no permanent gear. Gear is never recorded.
	public static Item filterLoot( Item loot ) {
		if (!SanctuaryRules.dropsLoot( Dungeon.depth, Dungeon.branch )) return null;
		if (loot != null && reshuffledFloor()) loot = LoadoutGuard.filter( loot );
		if (loot == null || !tracksPower() || !PowerScan.isGear( loot )) {
			return loot;
		}
		int region = RegionRules.regionOf( Dungeon.depth );
		if (power.isCapped( region )) {
			return null;
		}
		return loot;
	}

	//Runs as a mob starts dying: in a reshuffled region gear of statues and mimics turns into a potion or scroll.
	public static void beforeMobDeath( Mob mob ) {
		EssenceDrops.onMobDeath( mob );
		Sanctuary.onMobDeath( mob );
		Guide.refresh();
		ActiveContext.beforeMobDeath( mob );
		BoneVerb.onMobDeath( mob );
		if (reshuffledFloor()) LoadoutGuard.swapExperience( mob );
		if (Dungeon.level != null && tracksPower()) {
			PowerScan.beforeMobDeath( power, Dungeon.level, mob, Dungeon.depth );
		}
	}

	//A new character's short story, once, on their first arrival in the town.
	private static void showIntro() {
		if (!TownGateRules.showsIntro( start.introShown, Dungeon.depth, Dungeon.branch )) return;
		start.introShown = true;
		GameScene.show( new WndStory( new ItemSprite( ItemSpriteSheet.GUIDE_PAGE ), Messages.get( Labyrinth.class, "intro_title" ), Messages.get( Labyrinth.class, "intro_body" ) ) );
	}

	//Runs when the game scene is built: adds the essence button, then the debug button above it.
	public static void installUi() {
		showIntro();
		Guide.flushFlash();
		EssenceBar.install();
		DebugMenu.install();
	}
}
