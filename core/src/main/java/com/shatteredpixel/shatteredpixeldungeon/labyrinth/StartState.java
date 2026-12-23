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

import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

//What this character has done at the start of the game: picked a class or not, and how far
//through the Sanctuary they are. Saved under KEY. The fields are read and set by Labyrinth,
//StartKit and (later) the Sanctuary code.
public class StartState implements Bundlable {

	public static final String KEY = "lab_start";

	private static final String CLASS_CHOSEN = "class_chosen";
	private static final String SANCTUARY_DONE = "sanctuary_done";
	private static final String KILLED_BEAST = "killed_beast";
	private static final String CORE_BEAST = "core_beast";
	private static final String CORE_ASPECT = "core_aspect";
	private static final String LAST_LAIR = "last_lair";
	private static final String EXP_PAID = "exp_paid";
	private static final String EXP_EARNED = "exp_earned";
	private static final String INTRO_SHOWN = "intro_shown";

	//false while the character has no class yet
	public boolean classChosen = true;
	//true once the character has a core and the town gate leads to the regions
	public boolean sanctuaryDone = false;
	//the beast killed in the Sanctuary (0..5), -1 for none
	public int killedBeast = -1;
	//the beast and aspect the core came from, -1 and "" for none
	public int coreBeast = -1;
	public String coreAspect = "";
	//the lair the hero last went into, so they come back out at its hub gate; -1 for none
	public int lastLair = -1;
	//Bit masks by lair. A lair pays experience only until a Sanctuary reset: kills made since the last reset are
	//"earned" and become "paid" when the Sanctuary resets, so dying on purpose cannot farm them again.
	public int expPaid = 0;
	public int expEarned = 0;
	//the short town story was shown; a new character has not seen it, a save without the flag has
	public boolean introShown = false;

	//The experience a kill in this lair gives: nothing once the lair is paid.
	public int expFor( int lair, int base ) {
		return ( expPaid >> lair & 1 ) != 0 ? 0 : base;
	}

	public void recordExpEarned( int lair ) {
		expEarned |= 1 << lair;
	}

	//A beast died: only its lair stays open.
	public void recordKill( int lair ) {
		killedBeast = lair;
	}

	//The kill's essence was absorbed as the core: the Sanctuary is done.
	public void recordCore( int beast, String aspect ) {
		coreBeast = beast;
		coreAspect = aspect;
		sanctuaryDone = true;
	}

	//Back to a fresh Sanctuary (a death before any core): every lair open, nothing killed. The class stays as it is.
	public void resetSanctuary() {
		killedBeast = -1;
		lastLair = -1;
		coreBeast = -1;
		coreAspect = "";
		sanctuaryDone = false;
		expPaid |= expEarned;
		expEarned = 0;
	}

	//Reads the saved state. A save from before the Sanctuary has no key: its character has a class,
	//and the Sanctuary counts as done when it already has a core.
	public static StartState load( Bundle parent, boolean hasCore ) {
		StartState state = new StartState();
		if (parent.contains( KEY )) {
			state.restoreFromBundle( parent.getBundle( KEY ) );
		} else {
			state.sanctuaryDone = hasCore;
			state.introShown = true;
		}
		return state;
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		bundle.put( CLASS_CHOSEN, classChosen );
		bundle.put( SANCTUARY_DONE, sanctuaryDone );
		bundle.put( KILLED_BEAST, killedBeast );
		bundle.put( CORE_BEAST, coreBeast );
		bundle.put( CORE_ASPECT, coreAspect );
		bundle.put( LAST_LAIR, lastLair );
		bundle.put( EXP_PAID, expPaid );
		bundle.put( EXP_EARNED, expEarned );
		bundle.put( INTRO_SHOWN, introShown );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		classChosen = !bundle.contains( CLASS_CHOSEN ) || bundle.getBoolean( CLASS_CHOSEN );
		sanctuaryDone = bundle.getBoolean( SANCTUARY_DONE );
		killedBeast = bundle.contains( KILLED_BEAST ) ? bundle.getInt( KILLED_BEAST ) : -1;
		coreBeast = bundle.contains( CORE_BEAST ) ? bundle.getInt( CORE_BEAST ) : -1;
		coreAspect = bundle.contains( CORE_ASPECT ) ? bundle.getString( CORE_ASPECT ) : "";
		lastLair = bundle.contains( LAST_LAIR ) ? bundle.getInt( LAST_LAIR ) : -1;
		expPaid = bundle.contains( EXP_PAID ) ? bundle.getInt( EXP_PAID ) : 0;
		expEarned = bundle.contains( EXP_EARNED ) ? bundle.getInt( EXP_EARNED ) : 0;
		introShown = !bundle.contains( INTRO_SHOWN ) || bundle.getBoolean( INTRO_SHOWN );
	}
}
