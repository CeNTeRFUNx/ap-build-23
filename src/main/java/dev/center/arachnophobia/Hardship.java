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
		double k = foe(m) ? w.getGameRules().getInt(RULE) / 100. : 0; boolean boss = boss(m); float part = m.getHealth() / m.getMaxHealth();
		put(m, EntityAttributes.MAX_HEALTH, k * (boss ? .75 : .60), EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL); put(m, EntityAttributes.ATTACK_DAMAGE, k * (boss ? .45 : .40), EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL); put(m, EntityAttributes.ARMOR, k * (boss ? 6 : 4), EntityAttributeModifier.Operation.ADD_VALUE); put(m, EntityAttributes.MOVEMENT_SPEED, k * (boss ? .05 : .06), EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
		if (m.isAlive()) m.setHealth(part * m.getMaxHealth());
	}
	private static void put(MobEntity m, RegistryEntry<EntityAttribute> a, double v, EntityAttributeModifier.Operation o) { var i = m.getAttributeInstance(a); if (i == null) return; i.removeModifier(MARK); if (v != 0) i.addPersistentModifier(new EntityAttributeModifier(MARK, v, o)); }
	/** No single blow of a player ends a fight: three for the small, five for the strong, some thirty for a lord. */
	public static float cap(MobEntity e, ServerWorld w, DamageSource source, float amount) {
		int rule = w.getGameRules().getInt(RULE); if (rule <= 0 || amount > 1e5f || !(source.getAttacker() instanceof PlayerEntity) || !foe(e)) return amount;
		float most = e.getMaxHealth() * (boss(e) ? .034f : e.getMaxHealth() > 110 ? .20f : .36f) * Math.max(1, 100f / rule); return Math.min(amount, Math.max(most, 6));
	}
}
