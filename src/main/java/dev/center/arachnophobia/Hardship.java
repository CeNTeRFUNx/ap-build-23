package dev.center.arachnophobia;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleFactory;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleRegistry;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.world.GameRules;

/** How hard they are. Everything here is a share on top of what a creature is, so the rule can be turned at any time and nothing has to be bred again. */
public final class Hardship {
	private Hardship() { }
	/** 0: as it was before 1.20, 100: heavy, more if somebody wants it. */
	public static final GameRules.Key<GameRules.IntRule> RULE = GameRuleRegistry.register("arachnophobiaHardship", GameRules.Category.MOBS, GameRuleFactory.createIntRule(100, 0, 300));
	private static final Identifier MARK = Arachnophobia.id("hardship");

	static void register() { ServerEntityEvents.ENTITY_LOAD.register((e, w) -> { if (e instanceof MobEntity m) apply(m, w); }); }
	private static boolean foe(MobEntity m) { return m instanceof SpiderMob s ? !s.isTame() && !s.kind.calm() : m instanceof Critter c && c.species.hostile && !c.isTame() && !c.species.folk() && !c.species.exo(); }
	static boolean on(ServerWorld w) { return w.getGameRules().getInt(RULE) > 0; }
	static boolean boss(MobEntity m) { return m instanceof SpiderMob s ? s.kind.boss : m instanceof Critter c && c.species.mini; }
	/** Sets the share anew; whole ones stay whole, wounded ones keep their share of wounds. */
	public static void apply(MobEntity m, ServerWorld w) {
		double k = foe(m) || m instanceof Critter q && q.species.golem() ? w.getGameRules().getInt(RULE) / 100. : 0; boolean boss = boss(m), golem = m instanceof Critter g && g.species.golem(); float part = m.getHealth() / m.getMaxHealth();
		put(m, EntityAttributes.MAX_HEALTH, k * (golem ? 1.5 : boss ? .75 : .60), EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL); put(m, EntityAttributes.ATTACK_DAMAGE, k * (boss ? m.getAttributeBaseValue(EntityAttributes.MAX_HEALTH) <= 310 ? .22 : .45 : .40), EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL); put(m, EntityAttributes.ARMOR, k * (golem ? 10 : boss ? 6 : 4), EntityAttributeModifier.Operation.ADD_VALUE); put(m, EntityAttributes.MOVEMENT_SPEED, k * (boss ? .05 : .06), EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
		if (m.isAlive()) m.setHealth(part * m.getMaxHealth());
	}
	private static void put(MobEntity m, RegistryEntry<EntityAttribute> a, double v, EntityAttributeModifier.Operation o) { var i = m.getAttributeInstance(a); if (i == null) return; i.removeModifier(MARK); if (v != 0) i.addPersistentModifier(new EntityAttributeModifier(MARK, v, o)); }
	/** What a creature has lost lately; it is forgiven at a steady pace. */
	private static final java.util.Map<MobEntity, float[]> LOST = new java.util.WeakHashMap<>();
	/** What a blow does after the hide has given way: a heavier weapon always takes more, but not in proportion. worn: how much was taken lately, hide: how soon it tells. */
	static double give(double blow, double worn, double hide) { double a = hide + worn; return Math.sqrt(a * a + 2 * hide * blow) - a; }
	/** Nobody falls to one careless stroke, and a lord not in a few seconds; yet every point of damage counts. */
	public static float cap(MobEntity e, ServerWorld w, DamageSource source, float amount) {
		int rule = w.getGameRules().getInt(RULE); if (rule <= 0 || amount > 1e5f || source.getAttacker() == null) return amount; boolean golem = e instanceof Critter g && g.species.golem(); if (!golem && !foe(e)) return amount; float max = e.getMaxHealth(), ease = Math.max(1, 100f / rule);
		if (!boss(e) && !golem) { float free = max * (max > 110 ? .10f : .20f) * ease; return source.getAttacker() instanceof PlayerEntity && amount > free ? free + (float) give(amount - free, 0, max * (max > 110 ? .08f : .15f) * ease) : amount; }
		if (!golem && source.getAttacker() instanceof MobEntity by && !(by instanceof Tamed t && t.owner() != null) && !boss(by) && !(by instanceof Critter c && c.species.golem())) amount *= .3f; // ants do not bring down a lord
		float[] l = LOST.computeIfAbsent(e, k -> new float[2]); float now = w.getTime() % 1_000_000; if (now > l[1]) l[0] *= (float) Math.exp((l[1] - now) / 100); l[1] = now;
		float hit = (float) give(amount, l[0], max * (golem ? .06f : .03f) * ease); l[0] += hit; return hit;
	}
}
