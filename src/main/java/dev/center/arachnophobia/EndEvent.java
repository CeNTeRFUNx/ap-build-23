package dev.center.arachnophobia;

import java.util.List;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.boss.dragon.EnderDragonFight;
import net.minecraft.entity.boss.dragon.phase.PhaseType;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.EndSpikeFeature;

/**
 * The dragon never gets its last breath. One black sun over the island, five shots under it: the hunter against the light,
 * the cables and the long fall, eight eyes opening at the bottom, the blades on the rim, and the one who wears the eclipse.
 * The dragon counts as killed (exit portal, egg), the crystals come back and heal the new owner of the End.
 */
public final class EndEvent {
	private static final int CAUGHT = 44, DRAG = 92, GONE = 150, RISE = 206, SHOW = 262, OUT = 356, FACE = OUT + 6, WIDE = OUT + 78, LENGTH = OUT + 164, HOLE = 13;
	private static final double DEPTH = 30;
	/** Between two obsidian pillars, 60 blocks from the exit portal. */
	private static final Vec3d DIR = new Vec3d(Math.cos(Math.PI / 10), 0, Math.sin(Math.PI / 10)), SIDE = new Vec3d(-DIR.z, 0, DIR.x);
	private static EnderDragonEntity dragon;
	private static SpiderMob mother;
	private static Vec3d from = Vec3d.ZERO, pit = Vec3d.ZERO;
	private static List<EndSpikeFeature.Spike> spikes = List.of();
	private static int tick = -1;

	private EndEvent() { }

	static void register() { ServerTickEvents.END_WORLD_TICK.register(world -> { if (world.getRegistryKey() == World.END) { tick(world); if (!running()) for (EnderDragonEntity d : world.getAliveEnderDragons()) wrath(world, d); } }); }

	/** 3.0: the dragon is as strong as it looks: three times the life, stones that fall where you stand, a beat of wings that throws you, and those it calls. */
	private static void wrath(ServerWorld w, EnderDragonEntity d) {
		var hp = d.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.MAX_HEALTH); if (hp.getBaseValue() < 500) { float part = d.getHealth() / d.getMaxHealth(); hp.setBaseValue(620); d.setHealth(620 * part); } if (d.getHealth() <= 0) return; List<ServerPlayerEntity> near = w.getPlayers(p -> !p.isCreative() && !p.isSpectator() && p.isAlive() && p.squaredDistanceTo(d) < 110 * 110); if (near.isEmpty()) return; boolean angry = d.getHealth() < d.getMaxHealth() * .5f; int t = d.age;
		if (t % (angry ? 110 : 170) == 60) for (ServerPlayerEntity p : near) for (int i = 0; i < (angry ? 5 : 3); i++) { double a = w.random.nextDouble() * 6.283, r = i == 0 ? 0 : 3 + w.random.nextDouble() * 7; Vec3d at = w.getTopPosition(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING, BlockPos.ofFloored(p.getX() + Math.cos(a) * r, 0, p.getZ() + Math.sin(a) * r)).toBottomCenterPos(); if (Math.abs(at.y - p.getY()) > 14) continue; int k0 = i * 5; Fx.at(w, Fx.Kind.RUNE, Fx.VOID, at, 3.2, 34 + k0);
			Arsenal.later(k -> { if (k < 28 + k0) return true; Fx.at(w, Fx.Kind.COMET, Fx.VOID, at.add(6, 24, 3), at, 1.4, 7); Fx.at(w, Fx.Kind.BURST, Fx.VOID, at.add(0, .6, 0), 3.4, 14); Fx.at(w, Fx.Kind.CRACK, Fx.VOID, at, 3, 60); w.playSound(null, at.x, at.y, at.z, Arachnophobia.sound("slam"), net.minecraft.sound.SoundCategory.HOSTILE, 1.6f, .8f); for (ServerPlayerEntity q : w.getPlayers(q -> q.getPos().squaredDistanceTo(at) < 11)) q.damage(w, w.getDamageSources().mobAttack(d), 11); return false; }); }
		if (t % 240 == 120) for (ServerPlayerEntity p : near) if (p.distanceTo(d) < 26) { Vec3d v = p.getPos().subtract(d.getPos()).multiply(1, 0, 1).normalize(); p.addVelocity(v.x * 1.3, .55, v.z * 1.3); p.velocityModified = true; Fx.at(w, Fx.Kind.RING, Fx.VOID, p.getPos(), 5, 14); w.playSound(null, p.getBlockPos(), SoundEvents.ENTITY_ENDER_DRAGON_FLAP, net.minecraft.sound.SoundCategory.HOSTILE, 3, .5f); }
		if (angry && t % 620 == 300 && w.getEntitiesByClass(Critter.class, d.getBoundingBox().expand(90), c -> c.species == Critter.Species.ENDER_SPIDER).size() < 5) for (int i = 0; i < 3; i++) { ServerPlayerEntity p = near.get(w.random.nextInt(near.size())); double a = i * 2.1; BlockPos b = w.getTopPosition(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, BlockPos.ofFloored(p.getX() + Math.cos(a) * 8, 0, p.getZ() + Math.sin(a) * 8)); Critter c = Arachnophobia.CRITTERS.get(Critter.Species.ENDER_SPIDER).create(w, net.minecraft.entity.SpawnReason.MOB_SUMMONED); if (c == null || b.getY() < 30) continue; c.refreshPositionAndAngles(b.getX() + .5, b.getY(), b.getZ() + .5, 0, 0); w.spawnEntity(c); c.setTarget(p); Fx.at(w, Fx.Kind.BURST, Fx.VOID, c.getPos().add(0, 1, 0), 2, 12); }
	}
	public static boolean running() { return tick >= 0; }

	private static void tick(ServerWorld world) {
		if (tick < 0) {
			if (world.getTime() % 5 == 0) for (EnderDragonEntity d : world.getAliveEnderDragons()) if (d.getHealth() > 0 && d.getHealth() < d.getMaxHealth() * .18f && d.getFight() != null && d.getFight().hasPreviouslyKilled()) { start(world, d); break; }
			heal(world);
			return;
		}
		tick++;
		if (tick >= 6 && tick < 46) dig(world);
		if (dragon != null && !dragon.isRemoved()) drag(world);
		if (tick > GONE && tick < RISE) quiet(world);
		if (tick == RISE) rise(world);
		if (mother != null && tick > RISE && tick <= OUT) climb(world);
		else if (mother != null && tick > OUT) { mother.setVelocity(Vec3d.ZERO); mother.setOnGround(true); }
		// she comes up against the light: the ring behind her head closes around the black sun
		if (tick == SHOW) shot(world, key(0, -HOLE - 27, 2.2, 4.5, .25f, -2, 5, 0, 52, 5), key(44, -HOLE - 30, 2.6, 2, .30f, -2, 9.5, 0, 50, 0), key(OUT - SHOW + 7, -HOLE - 42, 3.4, 0, .15f, -HOLE - 4, 10.5, 0, 47, 0));
		if (tick == FACE) shot(world, key(0, -HOLE - 31, 4.2, 4.5, .10f, -HOLE - 10, 8.0, .4, 46, 0), key(34, -HOLE - 27, 4.8, 2.6, .15f, -HOLE - 10, 7.6, .2, 42, 0), key(WIDE - FACE + 1, -HOLE - 25, 5.2, 1.2, .35f, -HOLE - 10, 7.4, 0, 40, 0));
		if (tick == FACE + 20 && mother != null) { world.sendEntityStatus(mother, (byte) (SpiderMob.SKILL + Kind.Skill.ROAR.ordinal())); }
		if (tick == FACE + 36 && mother != null) {
			sound(world, mother.getPos(), Arachnophobia.sound("roar_voidmother"), 12f, 1f); sound(world, mother.getPos(), SoundEvents.ENTITY_WARDEN_SONIC_BOOM, 8f, .5f);
			for (ServerPlayerEntity p : world.getPlayers()) Net.send(p, new Net.Stage(Net.Stage.TITLE, mother.getId(), 0, 0, 0));
			ring(world, mother.getPos().add(0, 13.4, 0).add(DIR.multiply(2)), 5.4);
		}
		if (tick == WIDE) shot(world, key(0, -HOLE - 34, 3.6, -2.5, .15f, -HOLE - 6, 9, 0, 56, 0), key(40, -HOLE - 42, 9, -1.5, .08f, -HOLE - 4, 10, 0, 60, 0), key(LENGTH - WIDE - 2, -HOLE - 50, 21, 0, .05f, -6, 13, 0, 64, 10)); // back through the ring of pillars, everything lights up
		if (tick >= WIDE + 14 && (tick - WIDE - 14) % 9 == 0) crystal(world, (tick - WIDE - 14) / 9);
		if (tick >= LENGTH) {
			for (int i = 0; i < spikes.size(); i++) crystal(world, i);
			if (mother != null) { mother.setNoGravity(false); mother.setAiDisabled(false); mother.setInvulnerable(false); }
			for (ServerPlayerEntity p : world.getPlayers()) Story.reach(p, Story.LID);
			tick = -1; mother = null; dragon = null;
		}
	}

	private static Vec3d hold() { return pit.add(0, 17, 0); }

	private static void drag(ServerWorld world) {
		double k = Math.max(0, tick - DRAG) / (double) (GONE - DRAG), pull = ease(Math.max(0, tick - CAUGHT) / (double) (DRAG - CAUGHT));
		// caught in flight, hauled over the pit, one last fight against the cables, gone
		double fight = Math.sin(Math.PI * Math.min(1, k / .60)), sink = Math.max(0, k - .46) / .54, hover = 1 - pull;
		Vec3d hold = hold(), at = from.lerp(hold, pull).add(0, Math.sin(tick * .16) * .9 * hover, 0).add(SIDE.multiply(Math.sin((tick - DRAG) * .17) * 3.0 * fight)).add(DIR.multiply(Math.sin((tick - DRAG) * .11) * 1.4 * fight)).add(0, 3.6 * fight - 80 * sink * sink * sink, 0);
		float yaw = (float) (Math.toDegrees(Math.atan2(DIR.x, -DIR.z)) + Math.sin((tick - DRAG) * .17 + .6) * 20 * fight + 10 * Math.sin(tick * .07) * hover);
		dragon.setVelocity(Vec3d.ZERO);
		dragon.refreshPositionAndAngles(at.x, at.y, at.z, yaw, (float) (-16 * fight + 46 * sink));
		dragon.setHealth(Math.max(1, dragon.getHealth()));
		if (tick == CAUGHT) { sound(world, at, SoundEvents.ENTITY_ENDER_DRAGON_HURT, 9f, .6f); sound(world, at, Arachnophobia.sound("web_shoot"), 9f, .6f); }
		if (tick > CAUGHT && tick % 17 == 0) sound(world, at, tick < DRAG ? SoundEvents.ENTITY_ENDER_DRAGON_GROWL : SoundEvents.ENTITY_ENDER_DRAGON_HURT, 9f, .6f + .2f * (float) k);
		if (sink > .3 && tick % 3 == 0) far(world, ParticleTypes.REVERSE_PORTAL, pit.add(0, 1, 0), 40, HOLE * .7, .2);
		if (tick == GONE) {
			EnderDragonFight fightOf = dragon.getFight();
			if (fightOf != null) fightOf.dragonKilled(dragon);
			dragon.discard();
			dragon = null;
			sound(world, pit, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), 7f, .4f);
			// over the edge, looking down; something at the bottom looks back
			shot(world, key(0, -HOLE - 3, 9.0, 1.5, .10f, -1, -8, 0, 62, 6), key(RISE - GONE + 1, -HOLE + 3, 6.5, 0, .10f, 0, -22, 0, 46, 5));
			for (ServerPlayerEntity p : world.getPlayers()) Net.send(p, new Net.Stage(Net.Stage.EYES, RISE - GONE, pit.x, pit.y - 24, pit.z));
		}
	}

	/** Nothing. Then something breathes. */
	private static void quiet(ServerWorld world) {
		if (tick % 3 == 0) far(world, ParticleTypes.REVERSE_PORTAL, pit.add(0, -12, 0), 14, HOLE * .5, .02);
		if (tick == GONE + 14) sound(world, pit, Arachnophobia.sound("heart"), 9f, .8f);
		if (tick == GONE + 28) sound(world, pit, Arachnophobia.sound("heart"), 9f, .7f);
		if (tick == GONE + 42) sound(world, pit, Arachnophobia.sound("h_breath"), 10f, .5f);
	}

	private static void rise(ServerWorld world) {
		SpiderMob v = Arachnophobia.TYPES.get(Kind.VOIDMOTHER).create(world, SpawnReason.EVENT);
		if (v != null) {
			float yaw = (float) Math.toDegrees(Math.atan2(DIR.x, -DIR.z)); // towards the middle of the island
			v.refreshPositionAndAngles(pit.x, pit.y - DEPTH, pit.z, yaw, 0);
			v.bodyYaw = v.headYaw = yaw;
			v.setAiDisabled(true); v.setInvulnerable(true); v.setNoGravity(true); v.setOnGround(true);
			world.spawnEntity(v);
			mother = v;
		}
		shot(world, key(0, -HOLE - 9, 1.9, 4.5, .15f, -HOLE + 3, 1.2, 1.5, 58, 5), key(34, -HOLE - 10, 1.8, 4.0, .35f, -HOLE + 4, 2.4, 1, 54, 0), key(SHOW - RISE + 1, -HOLE - 11, 1.8, 3.4, .35f, -HOLE + 5, 4.2, .5, 52, 4)); // blades on the rim
	}

	/** Up in three long heaves, a breath with the forelegs on the rim, then out of the pit on her own feet. */
	private static double height(double u) { return u < .30 ? -DEPTH + (DEPTH - 8.5) * ease(u / .30) : u < .42 ? -8.5 + .5 * Math.sin((u - .30) / .12 * Math.PI) : -8.5 + 9.5 * ease((u - .42) / .34); }
	private static void climb(ServerWorld world) {
		double u = (tick - RISE) / (double) (OUT - RISE), out = ease(Math.max(0, (u - .62) / .38));
		Vec3d at = pit.add(DIR.multiply(-(HOLE + 6) * out)).add(0, height(u), 0);
		mother.setVelocity(Vec3d.ZERO);
		mother.setPosition(at);
		mother.setOnGround(true);
		mother.setYaw(mother.bodyYaw = mother.headYaw = (float) Math.toDegrees(Math.atan2(DIR.x, -DIR.z)));
		mother.fallDistance = 0;
		if (tick % 4 == 0) far(world, ParticleTypes.REVERSE_PORTAL, at.add(0, 6, 0), 20, 5, .12);
		if (tick == RISE + 14 || tick == RISE + 25 || tick == RISE + 37) { double s = tick == RISE + 25 ? -5 : 5; Vec3d rim = pit.add(DIR.multiply(-HOLE - 1)).add(SIDE.multiply(s)).add(0, 1, 0); sound(world, rim, Arachnophobia.sound("step_colossal"), 9f, .8f); far(world, new BlockStateParticleEffect(ParticleTypes.BLOCK, Blocks.END_STONE.getDefaultState()), rim, 50, 1.6, .3); }
		if (tick > SHOW && tick % 14 == 0) sound(world, at, Arachnophobia.sound("step_colossal"), 9f, .8f);
	}

	/** One pillar after another takes her side. */
	private static void crystal(ServerWorld world, int i) {
		if (i < 0 || i >= spikes.size()) return;
		EndSpikeFeature.Spike s = spikes.get(i);
		if (!world.getEntitiesByClass(EndCrystalEntity.class, s.getBoundingBox(), c -> true).isEmpty()) return;
		EndCrystalEntity c = EntityType.END_CRYSTAL.create(world, SpawnReason.EVENT);
		if (c == null) return;
		c.refreshPositionAndAngles(s.getCenterX() + .5, s.getHeight() + 1, s.getCenterZ() + .5, 0, 0);
		if (mother != null) c.setBeamTarget(mother.getBlockPos().up(9));
		world.spawnEntity(c);
		far(world, ParticleTypes.REVERSE_PORTAL, c.getPos().add(0, 1, 0), 80, 1, .4);
		sound(world, c.getPos(), SoundEvents.BLOCK_END_PORTAL_FRAME_FILL, 9f, .6f + .06f * i);
	}

	/** The island gives way, from the middle outwards, down to the void. */
	private static void dig(ServerWorld world) {
		double r = HOLE * Math.sqrt((tick - 5) / 40.0), before = HOLE * Math.sqrt((tick - 6) / 40.0);
		BlockPos.Mutable p = new BlockPos.Mutable();
		for (int x = -HOLE - 1; x <= HOLE + 1; x++) for (int z = -HOLE - 1; z <= HOLE + 1; z++) {
			double d = Math.sqrt(x * x + z * z) + Math.sin(Math.atan2(z, x) * 5) * .9 + Math.sin(Math.atan2(z, x) * 11 + 1) * .5;
			if (d >= r || d < before && tick > 6) continue;
			for (int y = (int) pit.y + 14; y > 0; y--) if (!world.getBlockState(p.set(pit.x + x, y, pit.z + z)).isAir()) world.setBlockState(p, Blocks.AIR.getDefaultState(), net.minecraft.block.Block.NOTIFY_LISTENERS | net.minecraft.block.Block.FORCE_STATE);
		}
		far(world, new BlockStateParticleEffect(ParticleTypes.BLOCK, Blocks.END_STONE.getDefaultState()), pit.add(0, 1, 0), 90, r * .6, .3);
		if (tick % 5 == 0) sound(world, pit, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), 6f, .5f);
	}

	private static void ring(ServerWorld world, Vec3d at, double r) { for (int i = 0; i < 40; i++) { double a = i * Math.PI / 20; far(world, ParticleTypes.END_ROD, at.add(SIDE.multiply(Math.cos(a) * r)).add(0, Math.sin(a) * r, 0), 1, .1, .25); } }
	private static void sound(ServerWorld world, Vec3d at, SoundEvent s, float volume, float pitch) { world.playSound(null, at.x, at.y, at.z, s, SoundCategory.HOSTILE, volume, pitch); }
	/** The camera is far from the player, so the usual 32 block limit must not apply. */
	private static void far(ServerWorld world, ParticleEffect what, Vec3d at, int n, double spread, double speed) { for (ServerPlayerEntity p : world.getPlayers()) world.spawnParticles(p, what, true, true, at.x, at.y, at.z, n, spread, Math.min(spread, 1), spread, speed); }
	private static double ease(double x) { x = Math.max(0, Math.min(1, x)); return x * x * (3 - 2 * x); }

	/** Camera place next to the pit (along the line to the portal, up, sideways), then the point it looks at, same axes; lens; fade. */
	private static Net.Key key(int t, double along, double up, double side, float shake, double lookAlong, double lookUp, double lookSide, float fov, float dark) {
		Vec3d p = pit.add(DIR.multiply(along)).add(SIDE.multiply(side)).add(0, up, 0), l = pit.add(DIR.multiply(lookAlong)).add(SIDE.multiply(lookSide)).add(0, lookUp, 0);
		int i = (int) -along;
		if (i >= 0 && i < over.length) p = new Vec3d(p.x, Math.max(p.y, over[i] + 1.7), p.z); // never under the grass
		return new Net.Key(t, p.x, p.y, p.z, l.x, l.y, l.z, shake, fov, dark);
	}
	private static void shot(ServerWorld world, Net.Key... keys) { for (ServerPlayerEntity p : world.getPlayers()) Net.send(p, new Net.Cine(List.of(keys))); }

	private static int[] over = new int[0];
	/** Outside the ring of pillars if the island reaches that far, otherwise between them. */
	private static int range(ServerWorld world) {
		for (int r = 78; r > 60; r -= 3) {
			boolean land = true;
			for (int a = -HOLE; a <= HOLE + 4 && land; a += 6) for (int b = -HOLE; b <= HOLE && land; b += 6) land = world.getTopPosition(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING, BlockPos.ofFloored(DIR.multiply(r + a).add(SIDE.multiply(b)))).getY() > 40;
			if (land) return r;
		}
		return 60;
	}

	public static void start(ServerWorld world, EnderDragonEntity d) {
		dragon = d; tick = 0;
		spikes = EndSpikeFeature.getSpikes(world);
		BlockPos top = world.getTopPosition(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING, BlockPos.ofFloored(DIR.multiply(range(world))));
		pit = new Vec3d(top.getX() + .5, top.getY() < 30 ? 60 : top.getY(), top.getZ() + .5);
		over = new int[90]; // the lie of the land along the line to the portal, for the camera
		for (int i = 0; i < over.length; i++) { Vec3d q = pit.subtract(DIR.multiply(i)); int y = (int) pit.y; for (int side = -4; side <= 4; side += 4) { int h = world.getTopPosition(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING, BlockPos.ofFloored(q.add(SIDE.multiply(side)))).getY(); if (h < pit.y + 12) y = Math.max(y, h); } over[i] = y; }
		from = pit.add(DIR.multiply(-24)).add(0, 17, 0); // it was always going to pass here
		d.getPhaseManager().setPhase(PhaseType.HOVER);
		// from the middle of the island, low, down the avenue of pillars: the hunter is a shape in front of the black sun
		List<Net.Key> keys = List.of(key(0, -62, 5.5, 2.5, .10f, -24, 18, 0, 46, 8), key(CAUGHT, -56, 5.6, 1.5, .12f, -24, 18, 0, 42, 0), key(DRAG, -HOLE - 27, 4.4, 5, .25f, 0, 18, 0, 50, 0), key(DRAG + 26, -HOLE - 19, 4.0, 6, .35f, 0, 20, 0, 56, 0), key(GONE + 1, -HOLE - 13, 4.6, 4, .30f, 0, 2, 0, 58, 5));
		for (ServerPlayerEntity p : world.getPlayers()) { Fear.protect(p, LENGTH + 30); Net.send(p, new Net.Cine(keys, d.getId())); Net.send(p, new Net.Stage(Net.Stage.CABLES, d.getId(), pit.x, pit.y, pit.z)); }
	}

	/** Crystals feed the Mother exactly like they fed the dragon. */
	private static void heal(ServerWorld world) {
		if (world.getTime() % 20 != 0) return;
		for (ServerPlayerEntity p : world.getPlayers()) for (SpiderMob v : world.getEntitiesByClass(SpiderMob.class, p.getBoundingBox().expand(128), e -> e.kind == Kind.VOIDMOTHER && e.isAlive())) {
			EndCrystalEntity best = null;
			for (EndCrystalEntity c : world.getEntitiesByClass(EndCrystalEntity.class, v.getBoundingBox().expand(48), c -> true)) { if (best == null || c.squaredDistanceTo(v) < best.squaredDistanceTo(v)) best = c; c.setBeamTarget(null); }
			if (best != null) { v.heal(3f); best.setBeamTarget(v.getBlockPos().up(9)); }
			return;
		}
	}
}
