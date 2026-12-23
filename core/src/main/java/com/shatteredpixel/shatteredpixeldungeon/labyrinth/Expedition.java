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

//What a character carries between dives: how many dives they have started,
//whether one is in progress, and where their body lies after a death.
//
//Follows Shattered's Bundlable convention, so it is mutable and is saved
//inside the normal game bundle.
public class Expedition implements Bundlable {

	private static final int NO_BODY = -1;

	private static final String DIVES_STARTED = "dives_started";
	private static final String IN_DIVE       = "in_dive";
	private static final String BODY_DEPTH    = "body_depth";
	private static final String BODY_BRANCH   = "body_branch";
	private static final String BODY_CELL     = "body_cell";

	private int divesStarted = 0;
	private boolean inDive = false;

	private int bodyDepth = NO_BODY;
	private int bodyBranch = 0;
	private int bodyCell = NO_BODY;

	public int divesStarted() {
		return divesStarted;
	}

	public boolean inDive() {
		return inDive;
	}

	public boolean hasBody() {
		return bodyDepth != NO_BODY;
	}

	public int bodyDepth() {
		return bodyDepth;
	}

	public int bodyBranch() {
		return bodyBranch;
	}

	public int bodyCell() {
		return bodyCell;
	}

	public void startDive() {
		if (inDive) {
			throw new IllegalStateException( "a dive is already in progress" );
		}
		divesStarted++;
		inDive = true;
	}

	public void returnAlive() {
		requireDive();
		inDive = false;
	}

	//Ends the dive by death. Any earlier body is replaced by this one.
	public void die( int depth, int branch, int cell ) {
		requireDive();
		inDive = false;
		bodyDepth = depth;
		bodyBranch = branch;
		bodyCell = cell;
	}

	//Records a body without ending the current dive, for remains placed after a rebuild.
	public void placeBody( int depth, int branch, int cell ) {
		bodyDepth = depth;
		bodyBranch = branch;
		bodyCell = cell;
	}

	public void recoverBody() {
		bodyDepth = NO_BODY;
		bodyBranch = 0;
		bodyCell = NO_BODY;
	}

	private void requireDive() {
		if (!inDive) {
			throw new IllegalStateException( "no dive is in progress" );
		}
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		bundle.put( DIVES_STARTED, divesStarted );
		bundle.put( IN_DIVE, inDive );
		bundle.put( BODY_DEPTH, bodyDepth );
		bundle.put( BODY_BRANCH, bodyBranch );
		bundle.put( BODY_CELL, bodyCell );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		divesStarted = bundle.contains( DIVES_STARTED ) ? bundle.getInt( DIVES_STARTED ) : 0;
		inDive = bundle.contains( IN_DIVE ) && bundle.getBoolean( IN_DIVE );
		bodyDepth = bundle.contains( BODY_DEPTH ) ? bundle.getInt( BODY_DEPTH ) : NO_BODY;
		bodyBranch = bundle.contains( BODY_BRANCH ) ? bundle.getInt( BODY_BRANCH ) : 0;
		bodyCell = bundle.contains( BODY_CELL ) ? bundle.getInt( BODY_CELL ) : NO_BODY;
	}
}
