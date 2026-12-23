package dev.center.arachnophobia;

import java.util.Map;
import java.util.TreeMap;

import net.fabricmc.fabric.api.registry.FabricBrewingRecipeRegistryBuilder;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.potion.Potion;
import net.minecraft.potion.Potions;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;

/** Six draughts out of what insects carry in themselves, each once more for longer. All are brewed on an ordinary stand from an awkward potion. */
public enum Brews {
	SMALL(0xB9D46A, 3600), LARGE(0xC46A3C, 1800), CLEAR_BLOOD(0xD8F2E4, 1200), SILK_STEP(0xE8E2F4, 3600), SPIDER_SENSE(0xE05A6A, 1800), HUSH(0x5A6478, 2400);

	private final int color, ticks;
	private RegistryEntry<StatusEffect> effect;
	public static final Map<String, RegistryEntry<Potion>> POTIONS = new TreeMap<>();
	Brews(int color, int ticks) { this.color = color; this.ticks = ticks; }
	private String id() { return name().toLowerCase(java.util.Locale.ROOT); }
	public boolean on(LivingEntity e) { return effect != null && e.hasStatusEffect(effect); }
	public RegistryEntry<StatusEffect> effect() { return effect; }

	private static final class Draught extends StatusEffect {
		private final Brews b;
		Draught(Brews b) { super(StatusEffectCategory.BENEFICIAL, b.color); this.b = b; }
		@Override public boolean canApplyUpdateEffect(int left, int level) { return b == CLEAR_BLOOD ? left % 5 == 0 : b == SPIDER_SENSE && left % 30 == 0; }
		@Override
		public boolean applyUpdateEffect(ServerWorld w, LivingEntity e, int level) {
			if (b == CLEAR_BLOOD) { e.removeStatusEffect(StatusEffects.POISON); e.removeStatusEffect(StatusEffects.WITHER); e.removeStatusEffect(StatusEffects.NAUSEA); e.removeStatusEffect(Plague.ROT); }
			if (b == SPIDER_SENSE) for (LivingEntity q : w.getEntitiesByClass(LivingEntity.class, e.getBoundingBox().expand(18), q -> q != e && (q instanceof net.minecraft.entity.mob.Monster || q instanceof SpiderMob || q instanceof Critter c && c.species.hostile))) q.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 45, 0, true, false));
			return true;
		}
	}

	private Item from() { return switch (this) { case SMALL -> Content.CHITIN; case LARGE -> Content.ROYAL_CHITIN; case CLEAR_BLOOD -> Content.VENOM_GLAND; case SILK_STEP -> Content.STRONG_SILK; case SPIDER_SENSE -> Content.FANG; case HUSH -> Registries.ITEM.get(Arachnophobia.id("moth_silk")); }; }

	static void register() {
		var mul = EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL; var add = EntityAttributeModifier.Operation.ADD_VALUE;
		for (Brews b : values()) {
			StatusEffect e = new Draught(b); var at = Arachnophobia.id("effect." + b.id());
			switch (b) {
				case SMALL -> { e.addAttributeModifier(EntityAttributes.SCALE, at, -.5, mul); e.addAttributeModifier(EntityAttributes.MOVEMENT_SPEED, at, .12, mul); e.addAttributeModifier(EntityAttributes.SAFE_FALL_DISTANCE, at, 5, add); }
				case LARGE -> { e.addAttributeModifier(EntityAttributes.SCALE, at, .6, mul); e.addAttributeModifier(EntityAttributes.ATTACK_DAMAGE, at, .25, mul); e.addAttributeModifier(EntityAttributes.ENTITY_INTERACTION_RANGE, at, 1, add); e.addAttributeModifier(EntityAttributes.STEP_HEIGHT, at, .5, add); }
				default -> { }
			}
			b.effect = Registry.registerReference(Registries.STATUS_EFFECT, Arachnophobia.id(b.id()), e);
			for (boolean l : new boolean[] {false, true}) { String n = (l ? "long_" : "") + b.id(); POTIONS.put(n, Registry.registerReference(Registries.POTION, Arachnophobia.id(n), new Potion(Arachnophobia.ID + "." + b.id(), new StatusEffectInstance(b.effect, l ? b.ticks * 8 / 3 : b.ticks)))); }
		}
		FabricBrewingRecipeRegistryBuilder.BUILD.register(r -> { for (Brews b : values()) { r.registerPotionRecipe(Potions.AWKWARD, b.from(), POTIONS.get(b.id())); r.registerPotionRecipe(POTIONS.get(b.id()), Items.REDSTONE, POTIONS.get("long_" + b.id())); } });
	}
}
