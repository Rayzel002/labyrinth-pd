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

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

//Where each essence and power icon sits in custom/items_custom.png (16x16 cells, 16 per row),
//written by art/items/export_icons.py. Frame names follow the art files, in file order. Pure data.
public final class EssenceIcons {

	public static final int NONE = -1;
	//First cell of the power icons; the essence icons fill cells 0..23.
	public static final int POWER_ROW = 32;

	public static final List<String> ESSENCE_FRAMES = Collections.unmodifiableList( Arrays.asList(
			"frame_common", "frame_rare", "frame_named", "frame_guardian",
			"grey_rat", "banded_snake", "albino_rat", "brown_rat", "green_snake", "tan_gnoll", "grey_gnoll",
			"gnoll_exile", "green_crab", "red_crab", "hermit_crab", "black_swarm", "green_swarm", "green_slime",
			"blue_slime", "caustic_slime", "goo", "lamprey", "ram_beetle", "brand_tick" ) );

	public static final List<String> POWER_FRAMES = Collections.unmodifiableList( Arrays.asList(
			"grab", "throw", "charge", "brand", "rend", "swap", "latch", "drag", "constrict" ) );

	//First cell of the Soul Power bottle frames: empty to full in eighths.
	public static final int BOTTLE_ROW = 48;

	public static final List<String> BOTTLE_FRAMES = Collections.unmodifiableList( Arrays.asList(
			"sp_0", "sp_1", "sp_2", "sp_3", "sp_4", "sp_5", "sp_6", "sp_7", "sp_8" ) );

	private static final int BOTTLE_FULL = 8;

	private EssenceIcons() {
	}

	private static String nameOf( EssenceType type ) {
		switch (type) {
			case RAT_GREY: return "grey_rat";
			case RAT_BROWN: return "brown_rat";
			case RAT_ALBINO: return "albino_rat";
			case SNAKE_GREEN: return "green_snake";
			case SNAKE_BANDED: return "banded_snake";
			case GNOLL_TAN: return "tan_gnoll";
			case GNOLL_GREY: return "grey_gnoll";
			case GNOLL_EXILE: return "gnoll_exile";
			case CRAB_GREEN: return "green_crab";
			case CRAB_RED: return "red_crab";
			case CRAB_HERMIT: return "hermit_crab";
			case SWARM_BLACK: return "black_swarm";
			case SWARM_GREEN: return "green_swarm";
			case SLIME_GREEN: return "green_slime";
			case SLIME_BLUE: return "blue_slime";
			case SLIME_CAUSTIC: return "caustic_slime";
			case GOO_RAINBOW: return "goo";
			case LAMPREY_MOTTLED: return "lamprey";
			case RAM_BEETLE_BROWN: return "ram_beetle";
			case TICK_RUST: return "brand_tick";
			//the beasts' aspects borrow the icon of the creature they stand in for; both aspects share it
			case HORNFATHER_CHARGING: case HORNFATHER_BULWARK: return "ram_beetle";
			case DROWNED_LEECH: case DROWNED_CLING: return "lamprey";
			case HORNET_MARKED_PREY: case HORNET_BLOOD_MEAL: return "brand_tick";
			case SERPENT_SWAP: case SERPENT_AMBUSH: return "green_snake";
			case DEER_BOLT: case DEER_STATIC: return "blue_slime";
			case CRANE_RIPOSTE: case CRANE_FLURRY: return "red_crab";
			default: throw new IllegalArgumentException( "No essence icon for " + type );
		}
	}

	//The cell of this type's icon.
	public static int essenceFrame( EssenceType type ) {
		return ESSENCE_FRAMES.indexOf( nameOf( type ) );
	}

	//The cell of the power icon for this active (a follow-up tap of throw shows the throw icon), or NONE
	//when the active has no power icon of its own.
	public static int powerFrame( EssenceActive active, EssenceBarModel.Follow follow ) {
		String name = powerName( active, follow );
		return name == null ? NONE : POWER_ROW + POWER_FRAMES.indexOf( name );
	}

	private static String powerName( EssenceActive active, EssenceBarModel.Follow follow ) {
		if (follow == EssenceBarModel.Follow.THROW) return "throw";
		switch (active) {
			case PINCER:
			case BRACE:
				return "grab";
			case LATCH:
				return "latch";
			case DRAG:
				return "drag";
			case CONSTRICT:
				return "constrict";
			case MOMENTUM_CHARGE:
			case STRIKE:
				return "charge";
			case BRAND_THROW:
			case BRAND_THROW_WIDE:
			case BRAND_LAYING:
				return "brand";
			case REND:
				return "rend";
			case SWAP:
				return "swap";
			default:
				return HoldRules.holdCapable( active ) ? "grab" : null;
		}
	}

	//How full the bottle looks, 0..8: empty only at 0 points, full only at the maximum, never rounded to either.
	public static int bottleFill( int points, int max ) {
		if (points <= 0 || max <= 0) return 0;
		if (points >= max) return BOTTLE_FULL;
		return Math.max( 1, Math.min( BOTTLE_FULL - 1, (int) Math.ceil( points * (float) BOTTLE_FULL / max ) ) );
	}

	//The cell of the bottle showing these points out of this maximum.
	public static int bottleFrame( int points, int max ) {
		return BOTTLE_ROW + bottleFill( points, max );
	}

	//The cell a bar button shows: the power icon, or the essence's own icon when the active has none.
	public static int barFrame( EssenceType type, EssenceActive active, EssenceBarModel.Follow follow ) {
		int power = powerFrame( active, follow );
		return power == NONE ? essenceFrame( type ) : power;
	}
}
