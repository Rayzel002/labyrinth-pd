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

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

import org.junit.jupiter.api.Test;

class ActiveTextTest {

	private static Properties load() throws Exception {
		Properties props = new Properties();
		try (InputStream in = new FileInputStream( "src/main/assets/messages/custom/custom.properties" )) {
			props.load( new InputStreamReader( in, StandardCharsets.UTF_8 ) );
		}
		return props;
	}

	@Test
	void everyImplementedActiveStatesItsCostAndAnExample() throws Exception {
		Properties props = load();
		int checked = 0;
		for (EssenceActive active : EssenceActive.values()) {
			if (!EssenceActives.implemented( active )) continue;
			String text = props.getProperty( "labyrinth.essenceactive." + active.id() + "_desc" );
			assertTrue( text != null, active.id() + " has no text" );
			assertTrue( text.contains( "Costs %d Soul Power." ), active.id() + " must say Soul Power" );
			assertTrue( text.contains( "Example:" ), active.id() + " must give an example" );
			assertTrue( !text.contains( "—" ), active.id() + " has an em dash" );
			checked++;
		}
		assertTrue( checked == 14, "14 implemented actives, found " + checked );
	}
}
