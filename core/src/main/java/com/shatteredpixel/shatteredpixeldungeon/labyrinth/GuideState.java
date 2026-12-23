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

//What this character has done of the new-player guide's steps, and how many guide pages are unlocked.
//Saved under KEY. Killing a beast and holding a core are read live, so they are not stored here.
public class GuideState implements Bundlable {

	public static final String KEY = "lab_guide";

	private static final String REACHED_SANCTUARY = "reached_sanctuary";
	private static final String TALKED_CLERK = "talked_clerk";
	private static final String ENTERED_LAIR = "entered_lair";
	private static final String TOOK_PORTAL = "took_portal";
	private static final String PAGES = "pages";
	//set once saved without the old gear page; an older save has pages counted from the gear page
	private static final String NO_GEAR_PAGE = "no_gear_page";

	public boolean reachedSanctuary = false;
	public boolean talkedClerk = false;
	public boolean enteredLair = false;
	public boolean tookPortal = false;
	//guide pages unlocked, at least the first
	public int pages = 1;

	//The milestones in GuideRules order; the beast and the core are live facts the caller passes in.
	public boolean[] milestones( boolean killedBeast, boolean hasCore ) {
		return new boolean[]{ reachedSanctuary, talkedClerk, enteredLair, killedBeast, hasCore, tookPortal };
	}

	//Reads the saved state. A save without it takes the given migrated milestones (GuideRules.migrate).
	public static GuideState load( Bundle parent, boolean[] migrated ) {
		GuideState state = new GuideState();
		if (parent.contains( KEY )) {
			state.restoreFromBundle( parent.getBundle( KEY ) );
		} else {
			state.reachedSanctuary = migrated[GuideRules.GATE];
			state.talkedClerk = migrated[GuideRules.CLERK];
			state.enteredLair = migrated[GuideRules.LAIR];
			state.tookPortal = migrated[GuideRules.PORTAL];
			state.pages = GuideRules.pages( 1, GuideRules.step( migrated ) );
		}
		return state;
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		bundle.put( REACHED_SANCTUARY, reachedSanctuary );
		bundle.put( TALKED_CLERK, talkedClerk );
		bundle.put( ENTERED_LAIR, enteredLair );
		bundle.put( TOOK_PORTAL, tookPortal );
		bundle.put( PAGES, pages );
		bundle.put( NO_GEAR_PAGE, true );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		reachedSanctuary = bundle.getBoolean( REACHED_SANCTUARY );
		talkedClerk = bundle.getBoolean( TALKED_CLERK );
		enteredLair = bundle.getBoolean( ENTERED_LAIR );
		tookPortal = bundle.getBoolean( TOOK_PORTAL );
		int saved = bundle.contains( PAGES ) ? bundle.getInt( PAGES ) : 1;
		if (!bundle.getBoolean( NO_GEAR_PAGE )) saved--;
		pages = Math.min( GuideRules.PAGES, Math.max( 1, saved ) );
	}
}
