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

//The numbers of the Brand verb. Pure.
public class BrandRules {

	public static final int MAX_STACKS = 3;
	public static final int DURATION = 10;
	//Rend on an enemy with no brands rakes it instead: a normal hit and this many gnoll brands.
	public static final int RAKE_BRANDS = 2;
	static final int PER_STACK_GNOLL = 5;

	static final int HERO_BURST = 3;
	static final int CRIPPLE_TURNS = 2;
	static final int POISON_PER_STACK = 3;
	//Snake venom loses one stack this often; a new stack does not restart the wait.
	public static final int SNAKE_DECAY_TURNS = 3;
	static final int COMBO_BLEED_PER_STACK = 3;
	static final int SNAKE_BLEED = 3;
	static final int TICK_RUN_TURNS = 2;
	static final int TICK_FULL_RUN_TURNS = 3;
	//The Brand Tick moves at speed 2, so a fleeing step takes half a turn.
	static final int TICK_SPEED = 2;

	public enum RendMode { RAKE, DETONATE }

	//Rend rakes an enemy that carries no brands and detonates one that does.
	public static RendMode rendMode( int totalStacks ) {
		return totalStacks <= 0 ? RendMode.RAKE : RendMode.DETONATE;
	}

	//Fangs only brand a target that carries no snake stacks yet.
	public static int fangsBrands( int snakeStacks ) {
		return snakeStacks <= 0 ? 1 : 0;
	}

	//Stacks after adding n, never above MAX_STACKS.
	public static int add( int stacks, int n ) {
		return Math.max( 0, Math.min( MAX_STACKS, stacks + n ) );
	}

	//Venom: each snake stack hurts its carrier 1 per turn on its own. A sewer rat (8 HP) carrying one stack
	//loses 1 per turn, three stacks 3 per turn (dead in 3 turns), so it is clearly felt but a lone stack
	//still lets the hero fight; venom loses a stack every SNAKE_DECAY_TURNS, so three stacks deal 18 in all.
	public static int venomPerTurn( int stacks ) {
		return Math.max( 0, Math.min( MAX_STACKS, stacks ) );
	}

	//Snake brands poison: 5 per stack.
	public static int poisonTurns( BrandFamily family, int stacks ) {
		return family == BrandFamily.SNAKE ? Math.max( 0, stacks ) * POISON_PER_STACK : 0;
	}

	//Full snake stacks also bleed.
	public static boolean bleeds( BrandFamily family, int stacks ) {
		return family == BrandFamily.SNAKE && stacks >= MAX_STACKS;
	}

	//Mixed brands at a detonation: snake and gnoll together bleed 3 per shared stack. Swarm and caustic are empty.
	public static int combo( int[] stacks ) {
		if (stacks == null || stacks.length < BrandFamily.values().length) return 0;
		int snake = stacks[BrandFamily.SNAKE.ordinal()];
		int gnoll = stacks[BrandFamily.GNOLL.ordinal()];
		return Math.max( 0, Math.min( snake, gnoll ) ) * COMBO_BLEED_PER_STACK;
	}

	//Damage of detonating a family on a monster.
	public static int detonateDamage( BrandFamily family, int stacks ) {
		if (stacks <= 0) return 0;
		return family == BrandFamily.GNOLL ? PER_STACK_GNOLL * stacks : 0;
	}

	public static boolean cripples( BrandFamily family, int stacks ) {
		return family == BrandFamily.GNOLL && stacks >= MAX_STACKS;
	}

	//Finisher: x1.5 when the target is under half health.
	public static int finisher( int damage, int hp, int ht, boolean has ) {
		return has && hp * 2 < ht ? damage * 3 / 2 : damage;
	}

	//Flee steps of a Brand Tick after a bite that left the hero with this many gnoll stacks: 2 turns, 3 at full stacks.
	public static int tickRunSteps( int stacks ) {
		return ( stacks >= MAX_STACKS ? TICK_FULL_RUN_TURNS : TICK_RUN_TURNS ) * TICK_SPEED;
	}

	//Extra damage a gnoll deals to a branded hero.
	public static int heroBurst( int stacks ) {
		return Math.max( 0, stacks ) * HERO_BURST;
	}

	//The part of a burst the hero really felt: armour soaks some of it, so never more than the HP lost.
	public static int burstTaken( int burst, int hpLost ) {
		return Math.max( 0, Math.min( burst, hpLost ) );
	}
}
