package dev.center.arachnophobia;

import java.util.Map;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;

/** The Rot: a fungus that wears other creatures. It passes with a bite, with the spores of the dead and from the hearts it grows in the dark. */
public final class Plague {
	private Plague() { }

	/** In a body that is still its own: weakness, then hunger, then slow death. Milk washes it out. */
	public static final RegistryEntry<StatusEffect> ROT = Registry.registerReference(Registries.STATUS_EFFECT, Arachnophobia.id("rot"), new StatusEffect(StatusEffectCategory.HARMFUL, 0x8FB04A) {
		@Override public boolean canApplyUpdateEffect(int duration, int amplifier) { return duration % 50 == 0; }
		@Override public boolean applyUpdateEffect(ServerWorld world, LivingEntity e, int amplifier) {
			if (e instanceof PlayerEntity p) p.addExhaustion(1.6f);
			if (e.getHealth() > 5) e.damage(world, world.getDamageSources().magic(), 1);
			world.spawnParticles(ParticleTypes.SPORE_BLOSSOM_AIR, e.getX(), e.getBodyY(.7), e.getZ(), 5, .3, .4, .3, 0);
			return true;
		}
	}.addAttributeModifier(EntityAttributes.MOVEMENT_SPEED, Arachnophobia.id("rot"), -.12, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));

	public static Block HEART;

	/** Anybody who can wear it. */
	public interface Host { boolean sick(); void sicken(); }

	private static final Map<EntityType<?>, Critter.Species> RISEN = Map.of(EntityType.COW, Critter.Species.ROTCOW, EntityType.PIG, Critter.Species.ROTPIG, EntityType.SHEEP, Critter.Species.ROTSHEEP, EntityType.WOLF, Critter.Species.ROTWOLF,
			EntityType.VILLAGER, Critter.Species.ROTVILLAGER, EntityType.ZOMBIE, Critter.Species.ROTWALKER, EntityType.HUSK, Critter.Species.ROTWALKER, EntityType.HORSE, Critter.Species.ROTHORSE, EntityType.CHICKEN, Critter.Species.ROTHEN);

	static void register() {
		HEART = Content.block("rot_heart", Heart::new, AbstractBlock.Settings.create().mapColor(net.minecraft.block.MapColor.TERRACOTTA_RED).strength(2.4f, 3).sounds(net.minecraft.sound.BlockSoundGroup.HONEY).luminance(s -> 6).ticksRandomly());
		ServerLivingEntityEvents.AFTER_DEATH.register((dead, source) -> {
			if (!(dead.getWorld() instanceof ServerWorld w)) return;
			if (dead instanceof Host h && h.sick()) spores(w, dead, 4, .30f);
			else if (dead.hasStatusEffect(ROT) || source.getAttacker() instanceof Host h && h.sick() && w.random.nextInt(2) == 0) rise(w, dead);
		});
		ServerLivingEntityEvents.AFTER_DAMAGE.register((e, source, base, taken, blocked) -> {
			if (blocked || taken <= 0 || !(source.getSource() instanceof Host h) || !h.sick() || e instanceof Host o && o.sick()) return;
			if (e.getRandom().nextInt(5) < 2) e.addStatusEffect(new StatusEffectInstance(ROT, 20 * 40, 0), source.getSource());
		});
	}

	/** A cloud over the body: whoever stands in it may carry it on. */
	static void spores(ServerWorld w, LivingEntity from, double r, float chance) {
		Fx.at(w, Fx.Kind.SMOKE, 0x9DB850, from.getPos().add(0, from.getHeight() * .5, 0), r * .5, 40);
		w.spawnParticles(ParticleTypes.SPORE_BLOSSOM_AIR, from.getX(), from.getBodyY(.5), from.getZ(), 60, r * .4, r * .3, r * .4, .02); w.playSound(null, from.getBlockPos(), Arachnophobia.sound("burst"), SoundCategory.HOSTILE, .7f, 1.5f);
		for (LivingEntity e : w.getEntitiesByClass(LivingEntity.class, from.getBoundingBox().expand(r), e -> e != from && e.isAlive())) {
			if (w.random.nextFloat() > chance) continue;
			if (e instanceof PlayerEntity p) { if (!p.isCreative()) p.addStatusEffect(new StatusEffectInstance(ROT, 20 * 25, 0), from); } else infect(w, e);
		}
	}
	/** true: it took. */
	public static boolean infect(ServerWorld w, LivingEntity e) {
		if (e instanceof Host h) { if (h.sick() || e instanceof Critter c && (c.isTame() || c.species.mini) || e instanceof SpiderMob s && (s.isTame() || s.kind.boss)) return false; h.sicken(); return true; }
		if (RISEN.containsKey(e.getType())) { e.addStatusEffect(new StatusEffectInstance(ROT, 20 * 30, 0)); return true; }
		return false;
	}
	/** The dead get up again, as something else. */
	static void rise(ServerWorld w, LivingEntity dead) {
		Critter.Species as = RISEN.get(dead.getType()); if (as == null) return;
		Entity n = Arachnophobia.CRITTERS.get(as).create(w, SpawnReason.CONVERSION); if (n == null) return;
		n.refreshPositionAndAngles(dead.getX(), dead.getY(), dead.getZ(), dead.getYaw(), 0); if (dead.hasCustomName()) n.setCustomName(dead.getCustomName());
		w.spawnEntity(n); dead.discard(); w.playSound(null, n.getBlockPos(), Arachnophobia.sound("splat"), SoundCategory.HOSTILE, 1, .6f); w.spawnParticles(ParticleTypes.SPORE_BLOSSOM_AIR, n.getX(), n.getBodyY(.5), n.getZ(), 30, .4, .5, .4, 0);
	}
	/** Stronger, faster, and always hungry. */
	static void strengthen(MobEntity m) {
		put(m, EntityAttributes.MAX_HEALTH, .35, EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE); put(m, EntityAttributes.MOVEMENT_SPEED, .14, EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE);
		EntityAttributeInstance a = m.getAttributeInstance(EntityAttributes.ATTACK_DAMAGE); if (a != null) put(m, EntityAttributes.ATTACK_DAMAGE, Math.max(1, 4 - a.getBaseValue()), EntityAttributeModifier.Operation.ADD_VALUE);
	}
	private static void put(MobEntity m, RegistryEntry<EntityAttribute> what, double by, EntityAttributeModifier.Operation how) { EntityAttributeInstance a = m.getAttributeInstance(what); if (a == null) return; a.removeModifier(Arachnophobia.id("sick")); a.addPersistentModifier(new EntityAttributeModifier(Arachnophobia.id("sick"), by, how)); }

	/** A knot of flesh in the dark. While it beats, everything around it slowly turns. */
	public static final class Heart extends Block {
		Heart(Settings s) { super(s); }
		@Override protected void randomTick(BlockState state, ServerWorld w, BlockPos p, Random r) { beat(w, p); }
		@Override protected void onBlockAdded(BlockState s, net.minecraft.world.World w, BlockPos p, BlockState old, boolean n) { if (!w.isClient) w.scheduleBlockTick(p, this, 60); }
		@Override protected void scheduledTick(BlockState s, ServerWorld w, BlockPos p, Random r) { if (w.isPlayerInRange(p.getX(), p.getY(), p.getZ(), 24)) beat(w, p); w.scheduleBlockTick(p, this, 60); }
		private static void beat(ServerWorld w, BlockPos p) {
			w.playSound(null, p, net.minecraft.sound.SoundEvents.ENTITY_WARDEN_HEARTBEAT, SoundCategory.BLOCKS, .8f, .7f); w.spawnParticles(ParticleTypes.SPORE_BLOSSOM_AIR, p.getX() + .5, p.getY() + .7, p.getZ() + .5, 12, 1.4, .8, 1.4, 0);
			for (LivingEntity e : w.getEntitiesByClass(LivingEntity.class, new net.minecraft.util.math.Box(p).expand(9), e -> !(e instanceof PlayerEntity))) if (w.random.nextInt(9) == 0) infect(w, e);
			for (PlayerEntity e : w.getPlayers()) if (e.squaredDistanceTo(p.toCenterPos()) < 12 && !e.isCreative() && !e.isSpectator()) e.addStatusEffect(new StatusEffectInstance(ROT, 20 * 12, 0));
		}
		@Override public void onStacksDropped(BlockState s, ServerWorld w, BlockPos p, net.minecraft.item.ItemStack tool, boolean xp) { super.onStacksDropped(s, w, p, tool, xp); for (LivingEntity e : w.getEntitiesByClass(LivingEntity.class, new net.minecraft.util.math.Box(p).expand(9), e -> e instanceof Host h && h.sick())) e.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 200, 1)); }
	}
}
