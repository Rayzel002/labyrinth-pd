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

import static com.shatteredpixel.shatteredpixeldungeon.labyrinth.EssenceActive.*;
import static com.shatteredpixel.shatteredpixeldungeon.labyrinth.EssencePassive.*;
import static com.shatteredpixel.shatteredpixeldungeon.labyrinth.EssenceSource.*;
import static com.shatteredpixel.shatteredpixeldungeon.labyrinth.EssenceStat.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

//Every essence colour the game can know (essence-set.md). The id is name() and is saved as
//text, so never rename a constant. A repeated stat in the lines means a double line ("++").
//The penalty is one stat that gets a negative roll, or null for none. Pure data.
public enum EssenceType {

	RAT_GREY( RAT, 0x9C9C9C, new EssenceStat[]{ HP }, EVASION, GNAWING, BURROW ),
	RAT_BROWN( RAT, 0x8B5E3C, new EssenceStat[]{ HP, ACCURACY }, null, SCURRY, SWAP ),
	RAT_ALBINO( ALBINO, 0xF0E4E4, new EssenceStat[]{ HP, DAMAGE }, null, GNAWING, DRAG ),
	SNAKE_GREEN( SNAKE, 0x58B050, new EssenceStat[]{ EVASION, EVASION }, HP, COIL, STRIKE ),
	SNAKE_BANDED( SNAKE, 0xC0A030, new EssenceStat[]{ EVASION, EVASION }, null, FANG, CONSTRICT ),
	GNOLL_TAN( GNOLL, 0xC8A66A, new EssenceStat[]{ ACCURACY }, ARMOR, TRACKER, BRAND_THROW ),
	GNOLL_GREY( GNOLL, 0x9AA0A6, new EssenceStat[]{ DAMAGE, ACCURACY }, null, FINISHER, REND ),
	GNOLL_EXILE( EssenceSource.GNOLL_EXILE, 0xE0C060, new EssenceStat[]{ ACCURACY, DAMAGE }, null, TRACKER_WIDE,
			BRAND_THROW_WIDE ),
	CRAB_GREEN( CRAB, 0x4FA85A, new EssenceStat[]{ ARMOR, ARMOR }, EVASION, HARD_SHELL, PINCER ),
	CRAB_RED( CRAB, 0xC8503C, new EssenceStat[]{ EVASION, ACCURACY }, null, WHIRLWIND_STEP, CLAW_RUSH ),
	CRAB_HERMIT( HERMIT_CRAB, 0x8C6B4A, new EssenceStat[]{ ARMOR, ARMOR, HP }, null, HARD_SHELL_TWO, PINCER ),
	SWARM_BLACK( SWARM, 0x303030, new EssenceStat[]{ EVASION }, HP, BUZZING, FLY_SWARM ),
	SWARM_GREEN( SWARM, 0x90C040, new EssenceStat[]{ ACCURACY, EVASION }, null, FEAST, CLOUD ),
	SLIME_GREEN( SLIME, 0x70C050, new EssenceStat[]{ HP, HP }, ACCURACY, SOFT_BODY, OOZE_OUT ),
	SLIME_BLUE( SLIME, 0x4A7FD0, new EssenceStat[]{ HP, ARMOR }, null, SEEP, ENGULF ),
	SLIME_CAUSTIC( CAUSTIC_SLIME, 0xB0D040, new EssenceStat[]{ HP, HP, ARMOR }, null, SOFT_BODY_CAUSTIC,
			OOZE_OUT_WIDE ),
	GOO_RAINBOW( EssenceSource.GOO, 0xD070D0, new EssenceStat[]{ HP, ARMOR, DAMAGE }, null, GOO_BODY, PUMP_UP,
			CAUSTIC_SPIT ),
	LAMPREY_MOTTLED( LAMPREY, 0x6E7F5A, new EssenceStat[]{ HP, DAMAGE }, ARMOR, SUCTION, LATCH ),
	RAM_BEETLE_BROWN( RAM_BEETLE, 0x7A5230, new EssenceStat[]{ ARMOR, DAMAGE }, EVASION, RUN_UP, MOMENTUM_CHARGE ),
	TICK_RUST( BRAND_TICK, 0xA0522D, new EssenceStat[]{ ACCURACY, EVASION }, HP, TICK_BITTEN, BRAND_LAYING ),

	//The twelve aspects of the six sacred beasts, two each (see BeastKind). PLACEHOLDERS: every one borrows the
	//lines, penalty, passive and actives of an existing essence until the beast fights give them their own.
	//Borrowed from the brown ram beetle:
	//(the Hornfather pair is now its own: charging is the offence, the bulwark the defence)
	HORNFATHER_CHARGING( HORNFATHER, 0x7A5230, new EssenceStat[]{ DAMAGE, ACCURACY }, EVASION, RUN_UP, MOMENTUM_CHARGE ),
	HORNFATHER_BULWARK( HORNFATHER, 0x4FA85A, new EssenceStat[]{ ARMOR, HP }, EVASION, HARD_SHELL, BRACE ),
	//from the mottled lamprey:
	DROWNED_LEECH( DROWNED_MOTHER, 0x6E7F5A, new EssenceStat[]{ HP, DAMAGE }, ARMOR, SUCTION, LATCH ),
	//from the banded snake:
	DROWNED_CLING( DROWNED_MOTHER, 0x5A8FA0, new EssenceStat[]{ EVASION, EVASION }, null, FANG, CONSTRICT ),
	//from the rust tick:
	HORNET_MARKED_PREY( HORNET_QUEEN, 0xA0522D, new EssenceStat[]{ ACCURACY, EVASION }, HP, TICK_BITTEN, BRAND_LAYING ),
	//from the grey gnoll:
	HORNET_BLOOD_MEAL( HORNET_QUEEN, 0xB03030, new EssenceStat[]{ DAMAGE, ACCURACY }, null, FINISHER, REND ),
	//from the brown rat:
	SERPENT_SWAP( VEILED_SERPENT, 0x8060A0, new EssenceStat[]{ HP, ACCURACY }, null, SCURRY, SWAP ),
	//from the green snake:
	SERPENT_AMBUSH( VEILED_SERPENT, 0x305060, new EssenceStat[]{ EVASION, EVASION }, HP, COIL, STRIKE ),
	//from the tan gnoll:
	DEER_BOLT( SACRED_DEER, 0x60A0E0, new EssenceStat[]{ ACCURACY }, ARMOR, TRACKER, BRAND_THROW ),
	//from the black swarm:
	DEER_STATIC( SACRED_DEER, 0xE0E070, new EssenceStat[]{ EVASION }, HP, BUZZING, FLY_SWARM ),
	//from the red crab:
	CRANE_RIPOSTE( GREAT_CRANE, 0xC8503C, new EssenceStat[]{ EVASION, ACCURACY }, null, WHIRLWIND_STEP, CLAW_RUSH ),
	//from the albino rat:
	CRANE_FLURRY( GREAT_CRANE, 0x90D090, new EssenceStat[]{ HP, DAMAGE }, null, GNAWING, DRAG );

	private final EssenceSource source;
	private final int tint;
	private final List<EssenceStat> lines;
	private final EssenceStat penalty;
	private final EssencePassive passive;
	private final List<EssenceActive> actives;

	EssenceType( EssenceSource source, int tint, EssenceStat[] lines, EssenceStat penalty, EssencePassive passive,
			EssenceActive... actives ) {
		this.source = source;
		this.tint = tint;
		this.lines = Collections.unmodifiableList( Arrays.asList( lines ) );
		this.penalty = penalty;
		this.passive = passive;
		this.actives = Collections.unmodifiableList( Arrays.asList( actives ) );
	}

	public EssenceSource source() {
		return source;
	}

	public EssenceFamily family() {
		return source.family;
	}

	public int tint() {
		return tint;
	}

	public List<EssenceStat> lines() {
		return lines;
	}

	public EssenceStat penalty() {
		return penalty;
	}

	public EssencePassive passive() {
		return passive;
	}

	public List<EssenceActive> actives() {
		return actives;
	}

	public String id() {
		return name();
	}

	//The type with this saved id, or null when the id is unknown (a newer or older save).
	public static EssenceType fromId( String id ) {
		if (id == null) return null;
		for (EssenceType type : values()) {
			if (type.name().equals( id )) return type;
		}
		return null;
	}
}
