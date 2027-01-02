package dev.center.arachnophobia;

import net.minecraft.entity.LivingEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** 3.0: how the whale of the lava seas moves. It swims under the fire and now and then throws itself out of it. */
final class Deeps {
	private Deeps() { }
	private static boolean fire(ServerWorld w, double x, double y, double z) { FluidState f = w.getFluidState(BlockPos.ofFloored(x, y, z)); return f.isIn(FluidTags.LAVA); }
	static void whale(ServerWorld w, Critter c) {
		c.setAir(c.getMaxAir()); boolean in = fire(w, c.getX(), c.getY() + .6, c.getZ()); Vec3d v = c.getVelocity(); if (v.y > .3) { c.setNoGravity(false); return; } c.setNoGravity(in); LivingEntity t = c.getTarget();
		if (!in) { if (c.isOnGround() && c.age % 30 == 0) { Vec3d to = Vec3d.fromPolar(0, w.random.nextFloat() * 360); for (int i = 0; i < 12; i++) { Vec3d d = Vec3d.fromPolar(0, i * 30); if (fire(w, c.getX() + d.x * 7, c.getY() - .5, c.getZ() + d.z * 7)) to = d; } c.setVelocity(to.multiply(.7).add(0, .45, 0)); } return; }
		double top = c.getY(); while (top < c.getY() + 12 && fire(w, c.getX(), top + 1, c.getZ())) top++; Vec3d go = c.getRotationVec(1).multiply(1, 0, 1).normalize(); if (go.lengthSquared() < .1) go = new Vec3d(1, 0, 0);
		if (t != null && t.isAlive()) go = t.getPos().subtract(c.getPos()).multiply(1, 0, 1).normalize(); else go = go.rotateY((float) (Math.sin((c.age + c.getId() * 31) * .013) * .05));
		for (int i = 0; i < 9 && !fire(w, c.getX() + go.x * 7, c.getY() + .5, c.getZ() + go.z * 7); i++) go = go.rotateY((c.getId() & 1) == 0 ? .4f : -.4f);
		double want = top - 2.6 + Math.sin(c.age * .03) * 1.2, up = MathHelper.clamp((want - c.getY()) * .06, -.12, .12); v = v.multiply(.9).add(go.multiply(t != null ? .09 : .06)).add(0, up * .3, 0);
		if ((c.age + c.getId() * 17) % 340 == 0 && w.isPlayerInRange(c.getX(), c.getY(), c.getZ(), 72)) { c.setNoGravity(false); c.setPosition(c.getX(), top - .2, c.getZ()); v = go.multiply(.75).add(0, 1.15, 0); c.playSound(SoundEvents.ENTITY_ELDER_GUARDIAN_AMBIENT_LAND, 3, .5f); w.spawnParticles(ParticleTypes.LAVA, c.getX(), top + 1, c.getZ(), 60, 2.5, .5, 2.5, 0); w.spawnParticles(ParticleTypes.LARGE_SMOKE, c.getX(), top + 1, c.getZ(), 30, 2.5, .5, 2.5, .05); }
		c.setVelocity(v); c.velocityModified = true; c.setYaw(MathHelper.lerpAngleDegrees(.08f, c.getYaw(), (float) (Math.atan2(go.z, go.x) * 180 / Math.PI) - 90)); c.bodyYaw = c.headYaw = c.getYaw(); if (c.age % 50 == 0) w.spawnParticles(ParticleTypes.FLAME, c.getX(), top + 1.4, c.getZ(), 12, .3, .9, .3, .03);
		if (t != null && c.age % 30 == 0 && c.squaredDistanceTo(t) < 30) { t.damage(w, w.getDamageSources().mobAttack(c), (float) c.species.damage); Arsenal.push(t, go.multiply(1.2), .6); w.sendEntityStatus(c, (byte) 100); }
	}
}
