package dev.center.arachnophobia;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.mojang.serialization.Codec;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

/** One of them has chosen you. It looks from afar three times, then it comes; run, and it comes again, stronger. It ends when one of you ends it. */
public final class Nemesis {
	private Nemesis() { }
	/** level, times seen, world time of the next visit, tenths of a minute played before the first. Empty: nobody hunts. */
	private static final AttachmentType<List<Long>> HUNT = AttachmentRegistry.create(Arachnophobia.id("hunt"), b -> b.persistent(Codec.LONG.listOf()).copyOnDeath());
	private static final int MAX = 6, LOOKS = 3;
	private static final class Visit { final Critter it; final boolean watching; int stared, age; Visit(Critter c, boolean w) { it = c; watching = w; } }
	private static final Map<UUID, Visit> HERE = new HashMap<>();
	private static final String PREY = "prey:";

	static void register() {
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(s -> { if (s.getTicks() % 10 == 0) for (ServerPlayerEntity p : s.getPlayerManager().getPlayerList()) tick(p); });
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STARTED.register(s -> HERE.clear());
		ServerLivingEntityEvents.AFTER_DEATH.register((dead, source) -> { if (dead instanceof Critter c && c.species == Critter.Species.HUNTER && dead.getWorld() instanceof ServerWorld w) slain(w, c); else if (dead instanceof ServerPlayerEntity p && HERE.containsKey(p.getUuid()) && !HERE.get(p.getUuid()).watching) lost(p, "message.arachnophobia_nightmare.hunter.fed"); });
	}
	public static int level(ServerPlayerEntity p) { List<Long> h = p.getAttachedOrElse(HUNT, List.of()); return h.isEmpty() ? 0 : h.get(0).intValue(); }
	private static void write(ServerPlayerEntity p, long level, long seen, long next) { p.setAttached(HUNT, List.of(level, seen, next)); }

	private static void tick(ServerPlayerEntity p) {
		ServerWorld w = p.getServerWorld(); Visit v = HERE.get(p.getUuid()); long now = w.getServer().getOverworld().getTime();
		if (v != null) { follow(p, w, v); return; }
		if (p.isCreative() || p.isSpectator() || !p.isAlive() || w.getRegistryKey() != World.OVERWORLD || !w.getGameRules().getBoolean(Omens.EVENTS) || w.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) return;
		boolean dark = w.isNight() && w.isSkyVisible(p.getBlockPos()); List<Long> h = p.getAttachedOrElse(HUNT, List.of());
		if (h.isEmpty() || h.get(0) == 0) { long from = h.isEmpty() ? 0 : h.get(2); if (dark && w.getTimeOfDay() / 24000 >= 4 && now > from && p.getRandom().nextInt(2400) == 0) write(p, 1, 0, now); return; }
		if (!dark || now < h.get(2) || p.getRandom().nextInt(16) != 0) return;
		if (h.get(1) < LOOKS) come(p, true); else come(p, false);
	}
	/** watching: it only stands there. True if it found a place to stand. */
	public static boolean come(ServerPlayerEntity p, boolean watching) {
		ServerWorld w = p.getServerWorld(); var r = p.getRandom(); int level = Math.max(1, level(p));
		for (int i = 0; i < 40; i++) {
			double a = Math.toRadians(p.getYaw()) + (watching ? (r.nextBoolean() ? 1 : -1) * (.35 + r.nextDouble() * .6) : Math.PI + r.nextGaussian() * .5), d = watching ? 24 + r.nextDouble() * 14 : 16 + r.nextDouble() * 6; if (i > 26) { a = r.nextDouble() * 6.283; }
			BlockPos b = w.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, BlockPos.ofFloored(p.getX() - Math.sin(a) * d, 0, p.getZ() + Math.cos(a) * d)); if (!w.getFluidState(b.down()).isEmpty() || Math.abs(b.getY() - p.getY()) > 14) continue;
			Critter c = Arachnophobia.CRITTERS.get(Critter.Species.HUNTER).create(w, SpawnReason.EVENT); if (c == null) return false;
			c.refreshPositionAndAngles(b.getX() + .5, b.getY(), b.getZ() + .5, (float) Math.toDegrees(Math.atan2(-(p.getX() - b.getX()), p.getZ() - b.getZ())), 0); c.bodyYaw = c.headYaw = c.getYaw();
			grow(c, EntityAttributes.MAX_HEALTH, 80 + 45 * level); grow(c, EntityAttributes.ATTACK_DAMAGE, 5 + 1.5 * level); grow(c, EntityAttributes.SCALE, 1 + .07 * (level - 1)); grow(c, EntityAttributes.MOVEMENT_SPEED, .33 + .012 * level); c.setHealth(c.getMaxHealth());
			if (!w.isSpaceEmpty(c) || watching && !p.canSee(c)) continue;
			c.addCommandTag(PREY + p.getUuid()); c.leaveAfter(watching ? 900 : 20 * 60 * 6); if (watching) c.setAiDisabled(true); else { c.setTarget(p); if (level > 2) c.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 12000, 0, true, false)); if (level > 4) c.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 12000, 0, true, false)); }
			w.spawnEntity(c); HERE.put(p.getUuid(), new Visit(c, watching)); Net.send(p, new Net.Haunt(watching ? Net.Haunt.BREATH : Net.Haunt.SCREAM));
			if (!watching) { p.sendMessage(Text.translatable("message.arachnophobia_nightmare.hunter.comes").formatted(Formatting.DARK_RED, Formatting.ITALIC), true); w.playSound(null, c.getBlockPos(), Arachnophobia.sound("h_scream"), SoundCategory.HOSTILE, 2, .5f); }
			return true;
		}
		return false;
	}
	private static void grow(Critter c, RegistryEntry<EntityAttribute> a, double v) { var i = c.getAttributeInstance(a); if (i != null) i.setBaseValue(v); }

	private static void follow(ServerPlayerEntity p, ServerWorld w, Visit v) {
		v.age++; long now = w.getServer().getOverworld().getTime(); boolean gone = v.it.isRemoved() || v.it.getWorld() != w;
		if (v.watching) {
			Vec3d to = v.it.getEyePos().subtract(p.getEyePos()); double d = to.length(); if (!gone && d < 60 && p.getRotationVec(1).dotProduct(to.normalize()) > .97 && p.canSee(v.it)) v.stared++;
			if (!gone) { float yaw = (float) Math.toDegrees(Math.atan2(-(p.getX() - v.it.getX()), p.getZ() - v.it.getZ())); v.it.setYaw(yaw); v.it.bodyYaw = v.it.headYaw = yaw; }
			if (!gone && d > 15 && v.stared < 6 && v.age < 80 && w.isNight()) return;
			if (!gone) vanish(w, v.it); HERE.remove(p.getUuid()); List<Long> h = p.getAttachedOrElse(HUNT, List.of()); if (h.isEmpty() || h.get(0) == 0) return;
			long seen = h.get(1) + (v.stared > 0 ? 1 : 0); write(p, h.get(0), seen, now + 900 + p.getRandom().nextInt(2400)); Fear.add(p, -.06f); if (v.stared > 0 && seen == 1) p.sendMessage(Text.translatable("message.arachnophobia_nightmare.hunter.seen").formatted(Formatting.GRAY, Formatting.ITALIC), true); return;
		}
		if (!gone && p.isAlive() && v.it.squaredDistanceTo(p) < 60 * 60) { if (v.it.getTarget() == null) v.it.setTarget(p); return; }
		if (v.it.isDead()) { HERE.remove(p.getUuid()); return; }
		if (!gone) vanish(w, v.it); lost(p, "message.arachnophobia_nightmare.hunter.fled");
	}
	/** You ran, or you died: either way it has learned something. */
	private static void lost(ServerPlayerEntity p, String what) {
		Visit v = HERE.remove(p.getUuid()); if (v != null && !v.it.isRemoved() && v.it.getWorld() instanceof ServerWorld w) vanish(w, v.it);
		write(p, Math.min(MAX, level(p) + 1), 1, p.getServer().getOverworld().getTime() + 9000 + p.getRandom().nextInt(9000)); p.sendMessage(Text.translatable(what).formatted(Formatting.DARK_RED, Formatting.ITALIC), true);
	}
	private static void vanish(ServerWorld w, Critter c) { w.spawnParticles(ParticleTypes.LARGE_SMOKE, c.getX(), c.getBodyY(.5), c.getZ(), 40, .8, .6, .8, .01); w.playSound(null, c.getBlockPos(), Arachnophobia.sound("void_blink"), SoundCategory.HOSTILE, .8f, .6f); c.discard(); }
	private static void slain(ServerWorld w, Critter c) {
		String who = c.getCommandTags().stream().filter(s -> s.startsWith(PREY)).findFirst().orElse(null); ServerPlayerEntity p = who == null ? null : w.getServer().getPlayerManager().getPlayer(UUID.fromString(who.substring(PREY.length()))); if (p == null) return;
		int level = Math.max(1, level(p)); HERE.remove(p.getUuid()); write(p, 0, 0, w.getServer().getOverworld().getTime() + 24000L * 6); p.addExperience(150 * level);
		c.dropStack(w, new ItemStack(Jewels.get(Jewels.Jewel.HUNTER_EYE))); c.dropStack(w, new ItemStack(Content.ICHOR, 1 + level / 2)); c.dropStack(w, new ItemStack(Items.DIAMOND, level)); if (level >= MAX) c.dropStack(w, new ItemStack(Items.NETHERITE_SCRAP, 2));
		p.sendMessage(Text.translatable("message.arachnophobia_nightmare.hunter.slain").formatted(Formatting.GOLD), true);
	}

	// ---- noses: a cat or a wolf knows before you do
	static void scent(ServerPlayerEntity p, ServerWorld w) {
		List<net.minecraft.entity.LivingEntity> noses = w.getEntitiesByClass(net.minecraft.entity.LivingEntity.class, p.getBoundingBox().expand(12), e -> e.isAlive() && (e instanceof net.minecraft.entity.passive.TameableEntity t && t.isOwner(p) && (t instanceof net.minecraft.entity.passive.WolfEntity || t instanceof net.minecraft.entity.passive.CatEntity) || e instanceof Critter c && p.getUuid().equals(c.owner()) && (c.species.cat() || c.species == Critter.Species.DIREWOLF)));
		if (noses.isEmpty() && !Jewels.has(p, Jewels.Jewel.HUNTER_EYE)) return;
		List<net.minecraft.entity.mob.MobEntity> foes = w.getEntitiesByClass(net.minecraft.entity.mob.MobEntity.class, p.getBoundingBox().expand(20, 10, 20), e -> e.isAlive() && !e.isAiDisabled() && (e instanceof SpiderMob s && !s.isTame() && !s.kind.calm() || e instanceof Critter c && !c.isTame() && c.species.hostile || e instanceof net.minecraft.entity.mob.SpiderEntity && !(e instanceof SpiderMob)));
		if (foes.isEmpty()) return; boolean hidden = false; for (var f : foes) { if (!p.canSee(f)) hidden = true; f.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 70, 0, true, false)); }
		if (!hidden || noses.isEmpty()) return; var n = noses.get(w.random.nextInt(noses.size())); if (w.random.nextInt(3) != 0) return;
		if (n instanceof net.minecraft.entity.mob.MobEntity m) m.getLookControl().lookAt(foes.getFirst()); n.playSound(n instanceof net.minecraft.entity.passive.WolfEntity || n instanceof Critter c && !c.species.cat() ? net.minecraft.sound.SoundEvents.ENTITY_RAVAGER_AMBIENT : net.minecraft.sound.SoundEvents.ENTITY_CAT_HISS, .7f, 1.3f);
		p.sendMessage(Text.translatable("message.arachnophobia_nightmare.scent", n.getDisplayName()).formatted(Formatting.YELLOW), true);
	}
}
