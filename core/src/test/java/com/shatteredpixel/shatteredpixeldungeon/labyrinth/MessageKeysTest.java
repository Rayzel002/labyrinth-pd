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

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Properties;

//Every text key our code builds from an enum value must exist, or the game shows "!!!NO TEXT FOUND!!!".
//Messages lowercases keys, so the check does too.
class MessageKeysTest {

	private static final String FILE = "src/main/assets/messages/custom/custom.properties";

	private static final Properties TEXT = new Properties();

	@BeforeAll
	static void load() throws IOException {
		try (InputStreamReader in = new InputStreamReader( new FileInputStream( FILE ), StandardCharsets.UTF_8 )) {
			TEXT.load( in );
		}
	}

	private static boolean has( String key ) {
		return TEXT.containsKey( key.toLowerCase( Locale.ENGLISH ) );
	}

	private static void assertAll( List<String> missing ) {
		assertTrue( missing.isEmpty(), "missing text keys: " + missing );
	}

	@Test
	void everyEssenceTypeHasAName() {
		List<String> missing = new ArrayList<>();
		for (EssenceType type : EssenceType.values()) {
			String key = "labyrinth.essencetype." + type.id() + "_name";
			if (!has( key )) missing.add( key );
		}
		assertAll( missing );
	}

	@Test
	void everyPassiveHasText() {
		List<String> missing = new ArrayList<>();
		for (EssencePassive passive : EssencePassive.values()) {
			String key = "labyrinth.essencepassive." + passive.id();
			if (!has( key )) missing.add( key );
		}
		assertAll( missing );
	}

	@Test
	void everyActiveHasANameAndDescription() {
		List<String> missing = new ArrayList<>();
		for (EssenceActive active : EssenceActive.values()) {
			for (String suffix : new String[]{ "_name", "_desc" }) {
				String key = "labyrinth.essenceactive." + active.id() + suffix;
				if (!has( key )) missing.add( key );
			}
		}
		for (String key : new String[]{ "labyrinth.essenceactive.throw_name", "labyrinth.essenceactive.let_go_name" }) {
			if (!has( key )) missing.add( key );
		}
		assertAll( missing );
	}

	@Test
	void everyStatAndThemeHasText() {
		List<String> missing = new ArrayList<>();
		for (EssenceStat stat : EssenceStat.values()) {
			String key = "labyrinth.essencestat." + stat.name();
			if (!has( key )) missing.add( key );
		}
		if (!has( "labyrinth.essencestat.none" )) missing.add( "labyrinth.essencestat.none" );
		for (EssenceFamily family : EssenceFamily.values()) {
			String key = "labyrinth.essencefamily." + family.theme;
			if (!has( key )) missing.add( key );
		}
		assertAll( missing );
	}

	//DebugEssenceMenu has no parent class, so a missing key here has no fallback (seen in play as NO TEXT FOUND).
	@Test
	void debugEssenceMenuHasItsTexts() {
		List<String> missing = new ArrayList<>();
		for (String k : new String[]{ "body", "give_title", "remove_title", "not_yet", "slot", "slot_core",
				"none_held", "removed" }) {
			String key = "labyrinth.debugessencemenu." + k;
			if (!has( key )) missing.add( key );
		}
		assertAll( missing );
	}

	@Test
	void everySwapRefusalAndGreyedReasonHasText() {
		List<String> missing = new ArrayList<>();
		for (SwapRules.Result result : SwapRules.Result.values()) {
			if (result == SwapRules.Result.OK) continue;
			String key = "labyrinth.ratverb.swap_" + result.name();
			if (!has( key )) missing.add( key );
		}
		for (EssenceBarModel.Reason reason : EssenceBarModel.Reason.values()) {
			if (reason == EssenceBarModel.Reason.NONE) continue;
			String key = "labyrinth.essencebarbutton.reason_" + reason.name();
			if (!has( key )) missing.add( key );
		}
		assertAll( missing );
	}

	@Test
	void everyTimeLabelAndTheInstantRefusalHaveText() {
		List<String> missing = new ArrayList<>();
		for (float time : new float[]{ 0f, 0.5f, 1f, 2f }) {
			for (String group : new String[]{ "essencebarbutton", "essenceactive" }) {
				String key = "labyrinth." + group + "." + ActiveTimes.labelKey( time );
				if (!has( key )) missing.add( key );
			}
		}
		for (String key : new String[]{ "labyrinth.essenceactives.instant_used" }) {
			if (!has( key )) missing.add( key );
		}
		assertAll( missing );
	}

	@Test
	void everyRiderHasNameDescriptionAndFiredLine() {
		List<String> missing = new ArrayList<>();
		for (CoreRider rider : CoreRider.values()) {
			for (String suffix : new String[]{ "_name", "_desc", "_fired" }) {
				String key = "labyrinth.corerider." + rider.id() + suffix;
				if (!has( key )) missing.add( key );
			}
		}
		for (String key : new String[]{ "labyrinth.corerider.strong", "labyrinth.corerider.pinned_status",
				"labyrinth.corerider.cunning_relay", "labyrinth.wndessences.rider", "labyrinth.holdverb.throw_cost",
				"labyrinth.holdverb.throw_short", "labyrinth.brandverb.raked" }) {
			if (!has( key )) missing.add( key );
		}
		assertAll( missing );
	}

	@Test
	void everyBeastHasANameAndDescription() {
		List<String> missing = new ArrayList<>();
		for (BeastKind kind : BeastKind.values()) {
			for (String suffix : new String[]{ "_name", "_desc" }) {
				String key = "labyrinth.sacredbeast." + kind.id() + suffix;
				if (!has( key )) missing.add( key );
			}
			String glimpse = "labyrinth.sanctuaryclerk.glimpse_" + kind.lair();
			if (!has( glimpse )) missing.add( glimpse );
		}
		assertAll( missing );
	}

	@Test
	void sanctuaryTextsExist() {
		List<String> missing = new ArrayList<>();
		for (String key : new String[]{ "labyrinth.sanctuaryclerk.name", "labyrinth.sanctuaryclerk.desc",
				"labyrinth.sanctuaryclerk.line", "labyrinth.sanctuaryhublevel.closed", "labyrinth.sanctuaryhublevel.sealed",
				"labyrinth.sanctuary.beast_falls", "labyrinth.sanctuary.twin_fades", "labyrinth.sanctuary.portal_opens",
				"labyrinth.sanctuary.reset", "labyrinth.essenceitem.desc_aspect", "labyrinth.portal.body_dungeon",
				"labyrinth.debugmenu.jump_hub", "labyrinth.debugmenu.sanctuary_reset" }) {
			if (!has( key )) missing.add( key );
		}
		assertAll( missing );
	}

	@Test
	void shopWindowTextsExist() {
		List<String> missing = new ArrayList<>();
		for (String k : new String[]{ "buy", "left", "no_gold", "sold_out", "bag_full" }) {
			String key = "labyrinth.wndshop." + k;
			if (!has( key )) missing.add( key );
		}
		assertAll( missing );
	}

	@Test
	void closedShopLinesExist() {
		List<String> missing = new ArrayList<>();
		for (String key : new String[]{ "labyrinth.townsmith.closed", "labyrinth.towntrader.closed" }) {
			if (!has( key )) missing.add( key );
		}
		assertAll( missing );
	}

	@Test
	void townGateAndIntroTextsExist() {
		List<String> missing = new ArrayList<>();
		String[] keys = { "labyrinth.townlevel.shrine_shut", "labyrinth.townlevel.guild_shut",
				"labyrinth.labyrinth.intro_title", "labyrinth.labyrinth.intro_body" };
		for (String key : keys) {
			if (!has( key )) missing.add( key );
		}
		assertAll( missing );
	}

	@Test
	void mentorAndGuideTextsExist() {
		List<String> missing = new ArrayList<>();
		for (String k : new String[]{ "name", "desc" }) {
			String key = "labyrinth.mentor." + k;
			if (!has( key )) missing.add( key );
		}
		for (int step = 0; step <= GuideRules.DONE; step++) {
			String key = "labyrinth.mentor.step_" + step;
			if (!has( key )) missing.add( key );
		}
		if (!has( "labyrinth.guide.journal_title" )) missing.add( "labyrinth.guide.journal_title" );
		if (!has( "labyrinth.guide.filed" )) missing.add( "labyrinth.guide.filed" );
		for (int page = 0; page < GuideRules.PAGES; page++) {
			for (String k : new String[]{ "title", "body" }) {
				String key = "labyrinth.guide.step_" + page + "." + k;
				if (!has( key )) missing.add( key );
			}
		}
		assertAll( missing );
	}

	@Test
	void quarryTextsExist() {
		List<String> missing = new ArrayList<>();
		for (String key : new String[]{ "labyrinth.lairlevel.pillars", "labyrinth.lairlevel.pillar_name",
				"labyrinth.lairlevel.pillar_desc", "labyrinth.sanctuary.door_opens" }) {
			if (!has( key )) missing.add( key );
		}
		assertAll( missing );
	}
}
