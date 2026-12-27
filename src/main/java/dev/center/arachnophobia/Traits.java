package dev.center.arachnophobia;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.item.Item;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.registry.entry.RegistryEntry;

/** What makes one box creature different from another: habits, touch, voice, what it eats and how it is ridden. */
public final class Traits {
	public enum Habit {
		/** walks up walls */ CLIMB, /** leaps at the prey */ POUNCE, /** circles in company */ PACK, /** runs from people */ SHY, /** fights back, never starts */ CALM,
		/** a statue until you are near */ DORMANT, /** stands still while you look */ UNSEEN, /** steps through the void */ BLINK, /** spits venom */ SPIT, /** spits web */ WEB, /** throws vials */ VIAL, /** a beam from the eye */ BEAM,
		/** two blows of five go through it */ PHASE, /** cannot be seen from afar */ INVISIBLE, /** drinks what it takes */ LEECH, /** poisons the air around */ RADIATE, /** leaves fire behind */ TRAIL, /** lightning jumps to the next one */ SHOCK,
		/** hits the ground */ SLAM, /** thorns */ THORNS, /** runs away with its gold */ GREEDY, /** howls for help */ HOWL, /** steps on ice, brings frost */ FROST,
		/** bursts when it dies */ EXPLODE, /** heals its own from behind */ CHANT, /** a scream that freezes the blood */ SCREAM, /** raises the dead */ RAISE, /** drops its prey with a long tongue or arm */ GRAB,
		/** stands and glides on water */ SKATE, /** swims */ SWIM, /** walks on the bottom and breathes there */ BOTTOM, /** lives under the ground */ DEEP
	}
	record Touch(RegistryEntry<StatusEffect> what, int ticks, int level) { }

	int windup = 7, fire, freeze, near = 5;
	double armor, seat = -1;
	float ride = .28f, leap = .62f, size = 1, pitch = 1;
	boolean mount, fireproof;
	Supplier<Item> food;
	/** null: the voice of a common spider. */
	String voice;
	final EnumSet<Habit> habits = EnumSet.noneOf(Habit.class);
	final List<Touch> touch = new ArrayList<>();
	Supplier<ParticleEffect> aura; int auraEvery = 12;

	static Traits of(Consumer<Traits> c) { Traits t = new Traits(); c.accept(t); return t; }
	Traits be(Habit... h) { habits.addAll(List.of(h)); return this; }
	Traits size(double s) { size = (float) s; return this; }
	Traits wind(int ticks) { windup = ticks; return this; }
	Traits armor(double a) { armor = a; return this; }
	Traits like(String who, double p) { voice = who; pitch = (float) p; return this; }
	Traits pitch(double p) { pitch = (float) p; return this; }
	/** The pitch of a throat the game itself lends. */
	Traits tone(double p) { return pitch(p); }
	Traits eats(Supplier<Item> f) { food = f; return this; }
	Traits ride(double speed, double jump, double seat) { mount = true; ride = (float) speed; leap = (float) jump; this.seat = seat; return this; }
	Traits touch(RegistryEntry<StatusEffect> what, int ticks, int level) { touch.add(new Touch(what, ticks, level)); return this; }
	Traits burns(int seconds) { fire = seconds; return this; }
	Traits chills(int ticks) { freeze = ticks; return this; }
	Traits fireproof() { fireproof = true; return this; }
	Traits near(int blocks) { near = blocks; return this; }
	Traits aura(int every, Supplier<ParticleEffect> p) { aura = p; auraEvery = every; return this; }
	/** Born in the water or on it. */
	public boolean wet() { return is(Habit.SKATE) || is(Habit.SWIM) || is(Habit.BOTTOM); }
	boolean is(Habit h) { return habits.contains(h); }
}
