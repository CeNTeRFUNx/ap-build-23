package dev.center.arachnophobia;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Rarity;
import net.minecraft.world.World;

/** What a brew of ichor makes of a player: four ways to stop being human, three steps each, every step with its price. And the count of what he has killed. */
public enum Gift {
	SPIDER(0x9B7FD0), BEETLE(0x6E8C4A), MOTH(0xE8C8D8), SCORPION(0xD0803A);

	private final int color; private RegistryEntry<StatusEffect> effect;
	Gift(int color) { this.color = color; }
	public String id() { return "gift_" + name().toLowerCase(java.util.Locale.ROOT); }
	private static final AttachmentType<Integer> BODY = AttachmentRegistry.create(Arachnophobia.id("gift"), b -> b.persistent(Codec.INT).copyOnDeath()); // gift * 4 + step
	private static final AttachmentType<Map<String, Integer>> TALLY = AttachmentRegistry.create(Arachnophobia.id("tally"), b -> b.persistent(Codec.unboundedMap(Codec.STRING, Codec.INT)).copyOnDeath());
	private static StatusEffect with(StatusEffect e, String id, RegistryEntry<EntityAttribute> a, double v, EntityAttributeModifier.Operation o) { return e.addAttributeModifier(a, Arachnophobia.id(id + "_" + a.getIdAsString().replace("minecraft:", "")), v, o); }
	private static final class Body extends StatusEffect { Body(int c) { super(StatusEffectCategory.NEUTRAL, c); } }

	static void register() {
		var add = EntityAttributeModifier.Operation.ADD_VALUE; var mul = EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL;
		for (Gift g : values()) {
			StatusEffect e = new Body(g.color); String n = g.id();
			switch (g) {
				case SPIDER -> { with(e, n, EntityAttributes.MOVEMENT_SPEED, .05, mul); with(e, n, EntityAttributes.SAFE_FALL_DISTANCE, 4, add); with(e, n, EntityAttributes.BURNING_TIME, .5, mul); }
				case BEETLE -> { with(e, n, EntityAttributes.ARMOR, 3, add); with(e, n, EntityAttributes.KNOCKBACK_RESISTANCE, .2, add); with(e, n, EntityAttributes.MAX_HEALTH, 2, add); with(e, n, EntityAttributes.MOVEMENT_SPEED, -.06, mul); }
				case MOTH -> { with(e, n, EntityAttributes.JUMP_STRENGTH, .07, add); with(e, n, EntityAttributes.GRAVITY, -.012, add); with(e, n, EntityAttributes.SAFE_FALL_DISTANCE, 5, add); with(e, n, EntityAttributes.MAX_HEALTH, -2, add); }
				case SCORPION -> { with(e, n, EntityAttributes.ATTACK_DAMAGE, 1.5, add); with(e, n, EntityAttributes.ENTITY_INTERACTION_RANGE, .3, add); with(e, n, EntityAttributes.SNEAKING_SPEED, .1, add); }
			}
			g.effect = Registry.registerReference(Registries.STATUS_EFFECT, Arachnophobia.id(n), e);
			Content.item("mutagen_" + g.name().toLowerCase(java.util.Locale.ROOT), s -> new Mutagen(s, g), new Item.Settings().rarity(Rarity.RARE).maxCount(16));
		}
		Content.item("cleansing_tea", s -> new Mutagen(s, null), new Item.Settings().rarity(Rarity.UNCOMMON).maxCount(16));
		ServerLivingEntityEvents.AFTER_DAMAGE.register((e, source, base, taken, blocked) -> { if (source.getAttacker() instanceof ServerPlayerEntity p && source.getSource() == p && step(p, SCORPION) > 0 && !blocked) e.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 40 + 30 * step(p, SCORPION), step(p, SCORPION) > 2 ? 1 : 0), p); });
		ServerPlayerEvents.AFTER_RESPAWN.register((old, p, alive) -> apply(p));
		ServerPlayConnectionEvents.JOIN.register((h, sender, server) -> server.execute(() -> { apply(h.player); Net.send(h.player, new Net.Tally(tally(h.player))); }));
		ServerLivingEntityEvents.AFTER_DEATH.register((e, source) -> { if (source.getAttacker() instanceof ServerPlayerEntity p) count(p, e.getType()); });
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(s -> { if (s.getTicks() % 40 == 0) for (ServerPlayerEntity p : s.getPlayerManager().getPlayerList()) live(p); });
	}
	public static int step(PlayerEntity p, Gift g) { StatusEffectInstance i = p.getStatusEffect(g.effect); return i == null ? 0 : i.getAmplifier() + 1; }
	/** Milk does not wash out what one has become. */
	private static void apply(ServerPlayerEntity p) { int b = p.getAttachedOrElse(BODY, 0); for (Gift g : values()) if (b == 0 || g.ordinal() != b / 4) p.removeStatusEffect(g.effect); if (b > 0) { Gift g = values()[b / 4]; if (step(p, g) != b % 4) { p.removeStatusEffect(g.effect); p.addStatusEffect(new StatusEffectInstance(g.effect, StatusEffectInstance.INFINITE, b % 4 - 1, true, false, true)); } if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth()); } }
	private static void live(ServerPlayerEntity p) {
		if (p.getAttachedOrElse(BODY, 0) == 0) return; apply(p);
		if (step(p, SPIDER) > 1 && p.getServerWorld().getLightLevel(p.getBlockPos()) < 6) p.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 260, 0, true, false, false));
		if (step(p, SCORPION) > 0) p.addExhaustion(.12f * step(p, SCORPION));
		if (step(p, MOTH) > 1 && p.isSneaking() && !p.isOnGround()) p.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 50, 0, true, false, false));
	}

	public static class Mutagen extends Item {
		private final Gift gift; Mutagen(Settings s, Gift gift) { super(s); this.gift = gift; }
		@Override public ActionResult use(World world, PlayerEntity player, Hand hand) {
			if (!(player instanceof ServerPlayerEntity p)) return ActionResult.SUCCESS; int b = p.getAttachedOrElse(BODY, 0); ServerWorld w = p.getServerWorld();
			if (gift == null) { if (b == 0) return ActionResult.FAIL; p.setAttached(BODY, 0); apply(p); p.sendMessage(Text.translatable("message.arachnophobia_nightmare.gift.gone").formatted(Formatting.GRAY), true); }
			else {
				if (b > 0 && b / 4 != gift.ordinal()) { p.sendMessage(Text.translatable("message.arachnophobia_nightmare.gift.other").formatted(Formatting.RED), true); return ActionResult.FAIL; }
				int step = b == 0 ? 1 : b % 4 + 1; if (step > 3) { p.sendMessage(Text.translatable("message.arachnophobia_nightmare.gift.full").formatted(Formatting.GOLD), true); return ActionResult.FAIL; }
				p.setAttached(BODY, gift.ordinal() * 4 + step); apply(p); p.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 120)); p.damage(w, w.getDamageSources().magic(), 2); p.sendMessage(Text.translatable("message.arachnophobia_nightmare.gift." + step, Text.translatable("effect.arachnophobia_nightmare." + gift.id())).formatted(Formatting.DARK_PURPLE), true);
				w.spawnParticles(ParticleTypes.WITCH, p.getX(), p.getBodyY(.6), p.getZ(), 40, .4, .7, .4, .1);
			}
			w.playSound(null, p.getBlockPos(), Arachnophobia.sound("altar"), SoundCategory.PLAYERS, .8f, 1.5f); p.getStackInHand(hand).decrementUnlessCreative(1, p); return ActionResult.SUCCESS;
		}
		@Override public void appendTooltip(ItemStack s, TooltipContext c, List<Text> t, TooltipType type) { String k = gift == null ? "tooltip.arachnophobia_nightmare.cleansing_tea" : "tooltip.arachnophobia_nightmare." + gift.id(); t.add(Text.translatable(k).formatted(Formatting.GRAY)); if (gift != null) t.add(Text.translatable(k + ".price").formatted(Formatting.RED)); }
	}

	// ---- what one knows of a creature by killing it
	public static final int[] STEPS = {10, 40, 120};
	public static Map<String, Integer> tally(ServerPlayerEntity p) { return p.getAttachedOrElse(TALLY, Map.of()); }
	public static int grade(int kills) { int g = 0; for (int s : STEPS) if (kills >= s) g++; return g; }
	private static void count(ServerPlayerEntity p, EntityType<?> type) {
		var id = Registries.ENTITY_TYPE.getId(type); if (!id.getNamespace().equals(Arachnophobia.ID)) return; Map<String, Integer> m = new HashMap<>(tally(p)); int n = m.merge(id.getPath(), 1, Integer::sum); p.setAttached(TALLY, Map.copyOf(m)); Net.send(p, new Net.Tally(Map.of(id.getPath(), n)));
		for (int i = 0; i < 3; i++) if (n == STEPS[i]) { p.sendMessage(Text.translatable("message.arachnophobia_nightmare.known." + (i + 1), type.getName()).formatted(Formatting.GOLD), false); p.addExperience(20 * (i + 1)); }
	}
	/** Five, ten, twenty per cent more against what one knows well. */
	public static float edge(DamageSource s, LivingEntity e, float amount) { if (!(s.getAttacker() instanceof ServerPlayerEntity p)) return amount; int g = grade(tally(p).getOrDefault(Registries.ENTITY_TYPE.getId(e.getType()).getPath(), 0)); return amount * (g == 0 ? 1 : g == 1 ? 1.05f : g == 2 ? 1.1f : 1.2f); }
}
