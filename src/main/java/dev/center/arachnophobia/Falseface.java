package dev.center.arachnophobia;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.mojang.serialization.Codec;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

/** Somebody you know calls from the dark. He stands with his back to you and his feet do not touch the ground. Come near and he turns his head; run and he runs too. */
public final class Falseface {
	private Falseface() { }
	/** Overworld time before which nobody calls. */
	private static final AttachmentType<Long> NEXT = AttachmentRegistry.create(Arachnophobia.id("falseface"), b -> b.persistent(Codec.LONG).copyOnDeath());
	public static final int LINES = 10;
	private static final class Visit { final Critter it; final Text name; int age, calls, turning = -1; boolean chase; Visit(Critter c, Text n) { it = c; name = n; } }
	private static final Map<UUID, Visit> HERE = new HashMap<>();

	static void register() {
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(s -> { if (s.getTicks() % 5 == 0) for (ServerPlayerEntity p : List.copyOf(s.getPlayerManager().getPlayerList())) tick(p); });
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STARTED.register(s -> HERE.clear());
	}
	private static void tick(ServerPlayerEntity p) {
		ServerWorld w = p.getServerWorld(); Visit v = HERE.get(p.getUuid()); if (v != null) { follow(p, w, v); return; }
		if (p.age % 10 >= 5 || p.isCreative() || p.isSpectator() || !p.isAlive() || p.isSleeping() || w.getRegistryKey() != World.OVERWORLD || Omens.now != Omens.Omen.NONE || !w.getGameRules().getBoolean(Omens.EVENTS) || w.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) return;
		long t = w.getTimeOfDay(); if (t / 24000 < 3 || t % 24000 < 13500 || t % 24000 > 21500 || w.getTime() < p.getAttachedOrElse(NEXT, 0L) || p.getRandom().nextInt(900) != 0) return;
		if (w.getTopY(Heightmap.Type.MOTION_BLOCKING, p.getBlockX(), p.getBlockZ()) - p.getBlockY() < 12) come(p);
	}
	/** Whose voice: a companion or a neighbour close by, else a friend who plays along, else nobody in particular. */
	private static Text voice(ServerWorld w, ServerPlayerEntity p) {
		List<LivingEntity> l = w.getEntitiesByClass(LivingEntity.class, p.getBoundingBox().expand(96, 40, 96), e -> e.isAlive() && (e instanceof VillagerEntity || e instanceof Folk)); for (LivingEntity e : l) if (e instanceof Folk f && f.mate != null) return e.getDisplayName(); if (!l.isEmpty()) return l.get(w.random.nextInt(l.size())).getDisplayName();
		var o = w.getServer().getPlayerManager().getPlayerList().stream().filter(q -> q != p).toList(); return o.isEmpty() ? Text.translatable("falseface.arachnophobia_nightmare.somebody") : o.get(w.random.nextInt(o.size())).getDisplayName();
	}
	/** Null: no room for him. */
	public static Critter come(ServerPlayerEntity p) {
		ServerWorld w = p.getServerWorld(); Critter c = make(w, voice(w, p)); if (c == null || !place(w, p, c, 26, 34)) return null;
		c.leaveAfter(20 * 60 * 6); w.spawnEntity(c); HERE.put(p.getUuid(), new Visit(c, c.getCustomName())); return c;
	}
	/** Folded up and quite still. */
	static Critter make(ServerWorld w, Text name) { Critter c = Arachnophobia.CRITTERS.get(Critter.Species.FALSEFACE).create(w, SpawnReason.EVENT); if (c == null) return null; c.setCustomName(name); c.stay(true); c.setAiDisabled(true); c.setSilent(true); return c; }
	private static boolean place(ServerWorld w, ServerPlayerEntity p, Critter c, double near, double far) {
		var r = p.getRandom(); for (int i = 0; i < 40; i++) {
			double a = Math.toRadians(p.getYaw()) + Math.PI + r.nextGaussian() * (i < 20 ? .7 : 2), d = near + r.nextDouble() * (far - near); BlockPos b = w.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, BlockPos.ofFloored(p.getX() - Math.sin(a) * d, 0, p.getZ() + Math.cos(a) * d));
			if (!w.getFluidState(b.down()).isEmpty() || Math.abs(b.getY() - p.getY()) > 14) continue; float away = (float) Math.toDegrees(Math.atan2(p.getX() - b.getX(), -(p.getZ() - b.getZ())));
			c.refreshPositionAndAngles(b.getX() + .5, b.getY(), b.getZ() + .5, away, 0); c.bodyYaw = c.headYaw = c.prevHeadYaw = c.prevBodyYaw = away; if (w.isSpaceEmpty(c)) return true;
		}
		return false;
	}
	private static void follow(ServerPlayerEntity p, ServerWorld w, Visit v) {
		v.age++; Critter c = v.it; if (c.isRemoved() || c.getWorld() != w || c.isDead()) { if (c.isDead()) { p.sendMessage(Text.translatable("falseface.arachnophobia_nightmare.dead").formatted(Formatting.GOLD), true); p.addExperience(40); } over(p); return; }
		double d = c.distanceTo(p); boolean day = w.getTimeOfDay() % 24000 < 12500 || w.getTimeOfDay() % 24000 > 23200;
		if (v.chase) {
			if (day || d > 56 || !p.isAlive()) { vanish(w, c); over(p); return; }
			if (c.getTarget() == null) c.setTarget(p); if (p.isSprinting()) c.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 30, 0, true, false)); return;
		}
		if (day || !p.isAlive()) { vanish(w, c); over(p); return; }
		if (v.turning >= 0) { // first only the head, all the way round
			float to = (float) Math.toDegrees(Math.atan2(-(p.getX() - c.getX()), p.getZ() - c.getZ())); c.setHeadYaw(net.minecraft.util.math.MathHelper.stepUnwrappedAngleTowards(c.getHeadYaw(), to, 45)); if (v.turning++ < 6 && d > 3) return;
			v.chase = true; unfold(w, c, p); p.sendMessage(Text.translatable("falseface.arachnophobia_nightmare.not", v.name).formatted(Formatting.DARK_RED, Formatting.ITALIC), true); return;
		}
		if (d < 9 && p.canSee(c) || c.hurtTime > 0 || c.getHealth() < c.getMaxHealth()) { v.turning = 0; w.playSound(null, c.getBlockPos(), Arachnophobia.sound("h_creak"), SoundCategory.HOSTILE, 1.4f, .7f); return; }
		if (v.age % 36 != 2) return;
		if (v.calls == 6) { Vec3d to = c.getEyePos().subtract(p.getEyePos()).normalize(); if ((p.getRotationVec(1).dotProduct(to) < .3 || !p.canSee(c)) && d > 18) place(w, p, c, 13, 17); } // you did not come, so he did
		if (v.calls++ >= 12) { vanish(w, c); over(p); return; }
		w.playSound(null, c.getBlockPos(), v.calls % 3 == 0 ? SoundEvents.ENTITY_VILLAGER_YES : SoundEvents.ENTITY_VILLAGER_AMBIENT, SoundCategory.HOSTILE, 2.6f, .62f + w.random.nextFloat() * .1f);
		p.sendMessage(Text.translatable("falseface.arachnophobia_nightmare.say", v.name, Text.translatable("falseface.arachnophobia_nightmare.line." + w.random.nextInt(LINES), p.getDisplayName())).formatted(Formatting.GRAY, Formatting.ITALIC), true); Fear.add(p, -.01f);
	}
	/** What was folded under the coat comes out. */
	static void unfold(ServerWorld w, Critter c, ServerPlayerEntity p) {
		if (c.isSleeping()) c.wakeUp(); c.stay(false); c.setAiDisabled(false); c.setSilent(false); c.setCustomName(null); c.setTarget(p); w.playSound(null, c.getBlockPos(), Arachnophobia.sound("h_scream"), SoundCategory.HOSTILE, 1.8f, .8f); Net.send(p, new Net.Shake(c.getX(), c.getY(), c.getZ(), .8f)); Fear.add(p, -.12f);
	}
	private static void over(ServerPlayerEntity p) { HERE.remove(p.getUuid()); p.setAttached(NEXT, p.getServerWorld().getTime() + 30000 + p.getRandom().nextInt(30000)); }
	private static void vanish(ServerWorld w, Critter c) { w.spawnParticles(ParticleTypes.LARGE_SMOKE, c.getX(), c.getBodyY(.5), c.getZ(), 24, .3, .7, .3, .01); c.discard(); }
}
