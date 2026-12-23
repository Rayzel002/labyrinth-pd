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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.LeafParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

//An essence lying on the floor, with the fixed stats of its type. It is never carried:
//picking it up absorbs it into a slot, or opens the replace window when the slots are full.
//It fades after EssenceRules.FADE_TURNS. Saved by class name, so never rename this class.
//A slice 1 essence loads with a null type and is swept from the floor.
public class EssenceItem extends Item {

	private static final String TYPE = "ess_type";
	private static final String EXPIRES = "ess_expires";
	private static final float GLOW_PERIOD = 1.6f;
	private static final int LEGACY_GLOW = 0x5FB24A;
	private static final float PARTICLE_INTERVAL = 0.45f;

	{
		image = ItemSpriteSheet.ENERGY;
		stackable = false;
		unique = true;
	}

	private EssenceType type;
	private int expiresAt = 0;

	//Needed by the save system.
	public EssenceItem() {
	}

	public EssenceItem( EssenceType type, int expiresAt ) {
		this.type = type;
		this.expiresAt = expiresAt;
	}

	@Override
	public int image() {
		return type == null ? ItemSpriteSheet.ENERGY : ItemSpriteSheet.CUST + EssenceIcons.essenceFrame( type );
	}

	//Null only for a slice 1 essence loaded from an old save.
	public EssenceType type() {
		return type;
	}

	public EssenceStats stats() {
		return type == null ? EssenceStats.ZERO : EssenceBalance.statsOf( type );
	}

	public boolean isExpired() {
		return type == null || EssenceRules.isExpired( Labyrinth.essences.clock(), expiresAt );
	}

	@Override
	public String name() {
		if (type == null) return Messages.get( this, "legacy_name" );
		return Messages.get( this, "name", EssenceHooks.typeName( type ) );
	}

	@Override
	public String desc() {
		if (type == null) return Messages.get( this, "legacy_desc" );
		if (expiresAt == EssenceRules.NEVER) {
			return Messages.get( this, "desc_aspect", EssenceHooks.typeName( type ), EssenceHooks.statLines( stats() ),
					EssenceHooks.passiveText( type ), EssenceHooks.activesText( type ) );
		}
		int left = EssenceRules.turnsLeft( Labyrinth.essences.clock(), expiresAt );
		return Messages.get( this, "desc", EssenceHooks.typeName( type ), left, EssenceHooks.statLines( stats() ),
				EssenceHooks.passiveText( type ), EssenceHooks.activesText( type ) );
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		return new ArrayList<>();
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return new ItemSprite.Glowing( type == null ? LEGACY_GLOW : type.tint(), GLOW_PERIOD );
	}

	@Override
	public Emitter emitter() {
		Emitter emitter = new Emitter();
		emitter.pos( 4, 2, 8, 4 );
		emitter.fillTarget = false;
		emitter.pour( LeafParticle.GENERAL, PARTICLE_INTERVAL );
		return emitter;
	}

	//An essence never goes into the backpack.
	@Override
	public boolean collect( Bag container ) {
		return false;
	}

	@Override
	public boolean doPickUp( Hero hero, int pos ) {
		if (type == null) return false;
		if (Labyrinth.essences.wouldBecomeCore() && !Labyrinth.essences.has( type )) {
			confirmCore( pos );
			return false;
		}
		int open = EssenceHooks.openSlots( hero );
		switch (Labyrinth.essences.absorb( type, open )) {
			case ABSORBED:
				finishAbsorb( hero, pos );
				return true;
			case DUPLICATE:
				GLog.w( Messages.get( this, "duplicate", EssenceHooks.typeName( type ) ) );
				return false;
			default:
				if (open < 2) {
					GLog.w( Messages.get( this, "core_locked" ) );
				} else if (Dungeon.level.getTransition( pos ) != null) {
					//a refused pickup on stairs is thrown aside (Hero.throwItems), so the window would lose it
					GLog.w( Messages.get( this, "on_stairs" ) );
				} else {
					showReplaceWindow( open, pos );
				}
				return false;
		}
	}

	private void finishAbsorb( Hero hero, int pos ) {
		if (pos >= 0) GameScene.pickUp( this, pos );
		Sample.INSTANCE.play( Assets.Sounds.ITEM );
		//max HP changed: raise it now; true also heals the hero by the gain
		hero.updateHT( true );
		GLog.p( Messages.get( this, "absorbed", EssenceHooks.typeName( type ) ) );
		hero.spendAndNext( pickupDelay() );
	}

	//The first essence is permanent: ask first. A refused pickup on stairs is thrown aside, so the window would lose it.
	private void confirmCore( final int pos ) {
		if (Dungeon.level.getTransition( pos ) != null) {
			GLog.w( Messages.get( this, "on_stairs" ) );
			return;
		}
		final EssenceItem item = this;
		com.watabou.noosa.Game.runOnRenderThread( new com.watabou.utils.Callback() {
			@Override
			public void call() {
				GameScene.show( new WndCoreEssence( item, pos ) );
			}
		} );
	}

	//Pickup runs on the actor thread; windows must be built on the render thread (as Hero.java does for WndTradeItem).
	private void showReplaceWindow( final int open, final int pos ) {
		final EssenceItem item = this;
		com.watabou.noosa.Game.runOnRenderThread( new com.watabou.utils.Callback() {
			@Override
			public void call() {
				GameScene.show( new WndReplaceEssence( item, open, pos ) );
			}
		} );
	}

	//Called by the replace window once the player picked a slot; the old essence is destroyed.
	//The heap is checked first: the essence may have been moved (stairs throw items aside) or
	//picked from a distance (Telekinetic Grab), and replacing without removing it would duplicate it.
	void absorbIntoSlot( Hero hero, int slot, int pos ) {
		Heap heap = Dungeon.level.heaps.get( pos );
		if (heap == null || !heap.items.contains( this )) return;
		if (!Labyrinth.essences.replace( slot, type, EssenceHooks.openSlots( hero ) )) return;
		heap.remove( this );
		//the replaced essence may have had different max HP: update without healing
		hero.updateHT( false );
		GLog.p( Messages.get( this, "replaced", EssenceHooks.typeName( type ) ) );
		Sample.INSTANCE.play( Assets.Sounds.ITEM );
		hero.spendAndNext( pickupDelay() );
	}

	//Called by the core window on "Absorb as core". Same heap check as absorbIntoSlot, and the core
	//must still be empty (it may have been filled while the window was open).
	void absorbAsCore( Hero hero, int pos ) {
		Heap heap = Dungeon.level.heaps.get( pos );
		if (heap == null || !heap.items.contains( this ) || !Labyrinth.essences.wouldBecomeCore()) return;
		if (Labyrinth.essences.absorb( type, EssenceHooks.openSlots( hero ) ) != EssenceState.Result.ABSORBED) return;
		heap.remove( this );
		finishAbsorb( hero, -1 );
		Sanctuary.onCoreChosen( type, pos );
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( TYPE, type == null ? "" : type.id() );
		bundle.put( EXPIRES, expiresAt );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		type = EssenceType.fromId( bundle.getString( TYPE ) );
		expiresAt = bundle.getInt( EXPIRES );
	}
}
