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

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

//The guild clerk of the Sanctuary hub: tells, in one short line per lair, what its beast leads to.
public class SanctuaryClerk extends TownNpc {

	{
		spriteClass = GuildClerkSprite.class;
	}

	@Override
	protected void onTalk() {
		Guide.onClerkTalked();
	}

	@Override
	protected String line() {
		StringBuilder text = new StringBuilder( Messages.get( this, "line" ) );
		for (int lair = 0; lair < SanctuaryRules.LAIRS; lair++) {
			text.append( "\n\n" ).append( Messages.get( this, "glimpse_" + lair ) );
		}
		return text.toString();
	}
}
