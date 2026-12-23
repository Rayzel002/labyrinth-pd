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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

import com.watabou.utils.Random;

import java.util.ArrayList;

//Thin glue between the game and the pure essence classes: reads the hero and level, then
//asks EssenceRules and EssenceEffects. Nothing here is unit tested; it is checked in play.
//The stat hooks are called from Hero.java and each return a bonus to add to the base stat.
public class EssenceHooks {

	private static int total( EssenceStat stat ) {
		return Labyrinth.essences.totalStats().get( stat );
	}

	//Hero.updateHT: flat max HP from every held essence, less what a level no longer gives.
	public static int maxHpBonus( Hero hero ) {
		return total( EssenceStat.HP ) + LevelRules.hpOffset( hero.lvl );
	}

	//Hero.attackSkill: a multiplier on accuracy (+10% per line); infinite while a charge blow is struck.
	public static float accuracyMult( Hero hero, Char target, int base ) {
		if (MomentumVerb.chargeBlow()) return Float.POSITIVE_INFINITY;
		return EssenceStatRules.mult( total( EssenceStat.ACCURACY ) );
	}

	//Hero.defenseSkill: a multiplier on evasion (+10% per line), halved while winded.
	public static float evasionMult( Hero hero, Char enemy ) {
		return EssenceStatRules.mult( total( EssenceStat.EVASION ) ) * MomentumRules.evasionFactor( Winded.on( hero ) );
	}

	//Hero.drRoll: armor that rolls 0..total like Shattered armour (a penalty is flat); the caller floors the sum at 0.
	public static int armorBonus( Hero hero ) {
		int total = total( EssenceStat.ARMOR );
		return Random.NormalIntRange( EssenceStatRules.armorRollMin( total ), EssenceStatRules.armorRollMax( total ) )
				+ Brace.armorOf( hero );
	}

	//Hero.damageRoll: flat damage before the floor at 0.
	public static int damageBonus( Hero hero ) {
		return total( EssenceStat.DAMAGE );
	}

	//Hero.attackProc: passives that change the damage the hero deals.
	public static int onHeroHit( Hero hero, Char enemy, int damage ) {
		Held held = HoldVerb.holdOn( hero );
		if (held != null && enemy != null && enemy.id() == held.link().holderId()) {
			held.link().addBonus( HoldRules.HIT_BONUS );
		}
		damage = MomentumVerb.onHeroHit( hero, enemy, damage );
		damage = RatVerb.onHeroHit( hero, enemy, damage );
		damage = SnakeVerb.onHeroHit( hero, enemy, damage );
		return damage;
	}

	//Hero.move: the hero stepped from a cell (-1 when it was not a walk); what they hold is dragged along.
	public static void onHeroMoved( Hero hero, int from ) {
		HoldVerb.onHolderMoved( hero, from );
		MomentumVerb.onHeroMoved( hero, from );
		Footprints.onHeroMoved( hero, from );
		LairLevel.onHeroMoved( hero );
	}

	//Hero.defenseProc: passives that change the damage the hero takes (Hard shell).
	public static int onHeroHurt( Hero hero, Char enemy, int damage ) {
		damage = Labyrinth.scaleDamage( enemy, damage );
		damage = BrandVerb.onHeroHurt( hero, enemy, damage );
		Brace.onHeroHit( hero, enemy );
		EssenceState state = Labyrinth.essences;
		int free = state.hasPassive( EssencePassive.HARD_SHELL_TWO ) ? 2
				: state.hasPassive( EssencePassive.HARD_SHELL ) ? 1 : 0;
		if (free == 0 || enemy == null || damage <= 0) return damage;
		return Buff.affect( hero, ShellTracker.class ).reduce( enemy.id(), damage, free,
				Random.NormalIntRange( ShellRules.MIN_ROLL, ShellRules.MAX_ROLL ) );
	}

	//Called from Hero.speed(): 1 until an essence that changes the speed exists again.
	public static float speedMult( Hero hero ) {
		return 1f;
	}

	public static int openSlots( Hero hero ) {
		return EssenceRules.slotsFor( hero.lvl );
	}

	public static int poolMax() {
		return EssencePool.maxFor( Dungeon.hero == null ? 1 : openSlots( Dungeon.hero ) );
	}

	//Runs on every level arrival: makes sure the ticker exists, refills in town, clears faded essences.
	public static void onArrive() {
		Hero hero = Dungeon.hero;
		if (hero == null) return;
		if (hero.buff( EssenceTicker.class ) == null) {
			Buff.affect( hero, EssenceTicker.class );
		}
		//Hard shell counts hits per enemy on one visit; mob ids repeat when a kept floor is re-entered
		Buff.detach( hero, ShellTracker.class );
		//a hold does not survive a change of floor
		Buff.detach( hero, Held.class );
		Buff.detach( hero, Brand.class );
		BrandVerb.clearTracker( hero );
		//the game clock restarts on a new floor, so a run does not carry over
		Momentum.clear( hero );
		ClashVerb.clear();
		Buff.detach( hero, Gnawing.class );
		EssenceActives.resetInstants();
		ActiveContext.reset();
		BoneVerb.clearPending();
		if (Dungeon.depth == 0) {
			Labyrinth.essences.pool().fill( poolMax() );
			//Pacifist means "left a floor without killing"; a walk from town to a new region's first floor skips
			//floors, so whatever was pending from the last dive must not carry into the next one
			com.shatteredpixel.shatteredpixeldungeon.Statistics.qualifiedForNoKilling = false;
			com.shatteredpixel.shatteredpixeldungeon.Statistics.completedWithNoKilling = false;
		}
		sweepFloor();
	}

	//Removes every faded essence (and every slice 1 essence with an unknown type) from the floor.
	public static void sweepFloor() {
		Level level = Dungeon.level;
		if (level == null) return;
		for (Heap heap : new ArrayList<>( level.heaps.valueList() )) {
			for (Item item : new ArrayList<>( heap.items )) {
				if (item instanceof EssenceItem && ( (EssenceItem) item ).isExpired()) {
					heap.remove( item );
				}
			}
		}
	}

	public static String typeName( EssenceType type ) {
		return Messages.get( EssenceType.class, type.id() + "_name" );
	}

	public static String themeName( EssenceFamily family ) {
		return Messages.get( EssenceFamily.class, family.theme.toLowerCase( java.util.Locale.ENGLISH ) );
	}

	public static String passiveText( EssenceType type ) {
		return Messages.get( EssencePassive.class, type.passive().id() );
	}

	public static String activeName( EssenceActive active ) {
		if (EssenceActives.isFollowUp( active )) {
			return Messages.get( EssenceActive.class, EssenceActives.isLetGo( active ) ? "let_go_name" : "throw_name" );
		}
		return Messages.get( EssenceActive.class, active.id() + "_name" );
	}

	public static String activeText( EssenceActive active ) {
		return Messages.get( EssenceActive.class, ActiveTimes.labelKey( active.time ) ) + " "
				+ Messages.get( EssenceActive.class, active.id() + "_desc", active.cost );
	}

	//The rolled lines as text, for example "+7 max HP, +2 accuracy, -1 armor".
	public static String statLines( EssenceStats stats ) {
		StringBuilder out = new StringBuilder();
		for (EssenceStat stat : EssenceStat.values()) {
			int value = stats.get( stat );
			if (value == 0) continue;
			if (out.length() > 0) out.append( ", " );
			String key = stat.name().toLowerCase( java.util.Locale.ENGLISH );
			out.append( Messages.get( EssenceStat.class, key,
					EssenceStatRules.isPercent( stat ) ? EssenceStatRules.percent( value ) : value ) );
		}
		return out.length() == 0 ? Messages.get( EssenceStat.class, "none" ) : out.toString();
	}

	//"Rider: Name: what it does" for a later slot; says so when its core gives none.
	public static String riderLine( EssenceSlot slot ) {
		CoreRider rider = CoreRider.of( slot );
		String text = Messages.get( CoreRider.class, rider.id() + "_name" ) + ": " + Messages.get( CoreRider.class, rider.id() + "_desc" );
		if (CoreRider.strong( slot )) text += " " + Messages.get( CoreRider.class, "strong" );
		return Messages.get( WndEssences.class, "rider", text );
	}

	//What a core of this type gives to the essences absorbed after it.
	public static String coreRiderText( EssenceType type ) {
		CoreRider rider = CoreRider.of( type.source() );
		String text = Messages.get( CoreRider.class, rider.id() + "_name" ) + ": " + Messages.get( CoreRider.class, rider.id() + "_desc" );
		return type.source().strongRider() ? text + " " + Messages.get( CoreRider.class, "strong" ) : text;
	}

	//Every active of a type as "Name (cost): text" lines.
	public static String activesText( EssenceType type ) {
		StringBuilder out = new StringBuilder();
		for (EssenceActive active : type.actives()) {
			if (out.length() > 0) out.append( "\n" );
			out.append( activeName( active ) ).append( ": " ).append( activeText( active ) );
		}
		return out.toString();
	}

	//A held monster fights with half its defence. Read on the spot, so nothing is stored on the monster
	//and a save and load cannot leave it changed.
	public static int heldDefence( Mob mob, int defenseSkill ) {
		return HoldVerb.holdOn( mob ) == null ? defenseSkill : HoldRules.heldDefence( defenseSkill );
	}
}
