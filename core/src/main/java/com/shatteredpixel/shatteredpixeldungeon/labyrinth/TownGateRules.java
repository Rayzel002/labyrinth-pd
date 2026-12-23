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

//Pure rules for the town's two ways out. The old shrine gate (central, with the gargoyles) leads to the
//Sanctuary and opens only for a hero who has no core yet. The old well in the plaza leads to the
//dungeon and opens only for a hero who has one. No engine imports, so they are unit-tested.
public class TownGateRules {

	public static boolean shrineOpen( boolean hasCore, boolean sanctuaryDone ) {
		return SanctuaryRules.gateLeadsToSanctuary( hasCore, sanctuaryDone );
	}

	public static boolean guildOpen( boolean hasCore, boolean sanctuaryDone ) {
		return !shrineOpen( hasCore, sanctuaryDone );
	}

	//The well shows a barricade exactly while it refuses entry.
	public static boolean guildShut( boolean hasCore, boolean sanctuaryDone ) {
		return !guildOpen( hasCore, sanctuaryDone );
	}

	//The barricade picture is 3x3 tiles, over the whole well (TownLayout.wellLeft/wellTop).
	public static final int SHUT_WIDTH = 3, SHUT_HEIGHT = 3;

	//The cell a hero arrives on in the town. The engine puts them on the first exit (the shrine gate).
	//Coming back from the dungeon they stand just below the well; a brand new character is moved to the
	//plaza; everyone else, including a hero back from the Sanctuary, keeps the given cell.
	public static int arrivalCell( boolean fromDungeon, boolean newCharacter, int currentPos, int shrineCell,
	                               int guildCell, int spawnCell ) {
		if (currentPos != shrineCell) return currentPos;
		if (fromDungeon) return guildCell;
		return newCharacter ? spawnCell : currentPos;
	}

	//The short story shows once, on a new character's first arrival in the town itself.
	public static boolean showsIntro( boolean introShown, int depth, int branch ) {
		return !introShown && depth == 0 && branch == 0;
	}
}
