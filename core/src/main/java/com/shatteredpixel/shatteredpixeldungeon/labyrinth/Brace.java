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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

//The BRACE active: for BraceRules.TURNS turns the hero is rooted, has flat extra armour and shoves every melee
//attacker back one tile. A flavour buff, so its time left is saved by the game; the armour it gives is saved
//here. Saved by class name, so never rename this class.
public class Brace extends FlavourBuff {

	private static final String ARMOR = "armor";

	{
		type = buffType.POSITIVE;
		announced = true;
	}

	private int armor = BraceRules.ARMOR;

	static void start( Hero hero, boolean fromCore ) {
		Brace brace = Buff.prolong( hero, Brace.class, BraceRules.TURNS );
		brace.armor = BraceRules.armor( fromCore );
	}

	//The flat armour the hero has from a brace right now (0 when not braced).
	static int armorOf( Char ch ) {
		Brace brace = ch == null ? null : ch.buff( Brace.class );
		return brace == null ? 0 : brace.armor;
	}

	//Called when an enemy hits the hero: a braced hero shoves a melee attacker back one tile, never into a pit.
	static void onHeroHit( Hero hero, Char enemy ) {
		if (hero == null || enemy == null || !enemy.isAlive() || hero.buff( Brace.class ) == null) return;
		boolean melee = Dungeon.level.adjacent( hero.pos, enemy.pos );
		if (!BraceRules.knocksBack( true, melee )) return;
		int to = ClashRules.safePushCell( ClashRules.pushCell( hero.pos, enemy.pos, Dungeon.level.width(),
				Dungeon.level.length() ), Dungeon.level.pit );
		if (to == -1) return;
		WandOfBlastWave.throwChar( enemy, new Ballistica( enemy.pos, to, Ballistica.MAGIC_BOLT ),
				BraceRules.KNOCKBACK_TILES, false, false, Brace.class );
	}

	@Override
	public boolean attachTo( Char target ) {
		if (!super.attachTo( target )) return false;
		target.rooted = true;
		return true;
	}

	@Override
	public void detach() {
		Char braced = target;
		super.detach();
		if (braced instanceof Hero) HoldVerb.refreshRooted( (Hero) braced );
		else if (braced != null && braced.buff( Roots.class ) == null) braced.rooted = false;
	}

	@Override
	public int icon() {
		return BuffIndicator.ARMOR;
	}

	@Override
	public void tintIcon( Image icon ) {
		icon.hardlight( 0.8f, 0.7f, 0.5f );
	}

	@Override
	public float iconFadePercent() {
		return Math.max( 0, ( BraceRules.TURNS - visualcooldown() ) / BraceRules.TURNS );
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc", armor, dispTurns() );
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( ARMOR, armor );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		armor = bundle.contains( ARMOR ) ? bundle.getInt( ARMOR ) : BraceRules.ARMOR;
	}
}
