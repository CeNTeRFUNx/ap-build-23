package dev.center.arachnophobia;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.mojang.serialization.Codec;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.SpawnReason;
import net.minecraft.registry.tag.BiomeTags;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;

/** Sanity, sleep, things that drop on your face. Scares are rare: never two within ten minutes. */
public final class Fear {
	private static final AttachmentType<Float> SANITY = AttachmentRegistry.<Float>builder().persistent(Codec.FLOAT).copyOnDeath().initializer(() -> 1f).buildAndRegister(Arachnophobia.id("sanity"));
	private static final Map<UUID, Long> SAFE = new HashMap<>();
	private static final Map<UUID, Integer> LEVIATHAN = new HashMap<>(), LAST = new HashMap<>();
	private static final net.minecraft.registry.tag.TagKey<net.minecraft.world.gen.structure.Structure> LAIRS = net.minecraft.registry.tag.TagKey.of(net.minecraft.registry.RegistryKeys.STRUCTURE, Arachnophobia.id("lairs"));

	private Fear() { }

	static void register() {
		ServerTickEvents.END_SERVER_TICK.register(Fear::tick);
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> !(entity instanceof ServerPlayerEntity p && SAFE.getOrDefault(p.getUuid(), 0L) > p.getServerWorld().getTime()));
	}

	/** Nobody dies while watching a cutscene. */
	public static void protect(ServerPlayerEntity p, int ticks) { SAFE.put(p.getUuid(), p.getServerWorld().getTime() + ticks); }
	public static float get(ServerPlayerEntity p) { return p.getAttachedOrCreate(SANITY); }
	public static void add(ServerPlayerEntity p, float d) { p.setAttached(SANITY, Math.max(0, Math.min(1, get(p) + d))); }



	/** Never the same one twice in a row; the quiet ones come as often as the loud. */

	private static void tick(MinecraftServer server) {
		for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
			ServerWorld world = p.getServerWorld();
			Random r = p.getRandom();
			if (p.isSleeping() && p.getSleepTimer() == 45) sleep(p, world, r);
			if (p.age % 20 != 0) continue;
			boolean inside = world.getStructureAccessor().getStructureContaining(p.getBlockPos(), LAIRS).hasChildren();
			if (!p.isSpectator()) Story.tick(p, world, inside);
			if (p.isSpectator() || p.isCreative()) { Net.send(p, new Net.Fear(1, 0, inside)); continue; }
			List<SpiderMob> near = world.getEntitiesByClass(SpiderMob.class, p.getBoundingBox().expand(24), e -> !e.isDormant() && !e.isTame());
			boolean lair = inside || world.getRegistryKey() == Arachnophobia.WEB_WORLD;
			int light = world.getLightLevel(p.getBlockPos());
			float d = near.size() * -.0012f + (light < 4 ? -.0016f : light > 9 ? .004f : .0008f) + (lair ? -.0008f : 0);
			add(p, d);
			float sanity = get(p), threat = 0;
			for (SpiderMob s : near) threat = Math.max(threat, (1 - s.distanceTo(p) / 24) * (s.hangs() ? .4f : 1));
			Net.send(p, new Net.Fear(sanity, threat, inside));
			boolean home = lair || world.getBiome(p.getBlockPos()).getKey().map(k -> k.getValue().getNamespace().equals(Arachnophobia.ID)).orElse(false), cave = p.getY() < world.getSeaLevel() - 8 && !world.isSkyVisible(p.getBlockPos());
			if ((home || cave && light < 7 || sanity < .6f) && r.nextInt((int) (home ? 55 + sanity * 60 : 60 + sanity * 260)) == 0) haunt(p, r, sanity, near.isEmpty());
			ocean(p, world, r); if (p.age % 40 == 0) Nemesis.scent(p, world);
			if (p.isSubmergedInWater() && p.getY() < world.getSeaLevel() - 20 && world.getBiome(p.getBlockPos()).isIn(BiomeTags.IS_OCEAN) && r.nextInt(50) == 0) shade(p, world, r);
		}
	}

	/** What the dark says. The worse it goes, the closer it stands. */
	private static void haunt(ServerPlayerEntity p, Random r, float sanity, boolean alone) {
		int n = r.nextInt(100), what = sanity > .7f ? (n < 40 ? Net.Haunt.CREAK : n < 70 ? Net.Haunt.MOAN : n < 85 ? Net.Haunt.RUN : Net.Haunt.KNOCK)
				: sanity > .4f ? (n < 18 ? Net.Haunt.RUN : n < 34 ? Net.Haunt.SCRATCH : n < 48 ? Net.Haunt.KNOCK : n < 62 ? Net.Haunt.WHISPER : n < 76 ? Net.Haunt.FOLLOW : n < 88 ? Net.Haunt.CRY : Net.Haunt.CREAK)
				: n < 20 ? Net.Haunt.BREATH : n < 38 ? Net.Haunt.WHISPER : n < 54 ? Net.Haunt.FOLLOW : n < 66 ? Net.Haunt.LAUGH : n < 78 ? Net.Haunt.CRY : n < 88 ? Net.Haunt.RUN : Net.Haunt.SCREAM;
		if (alone || what != Net.Haunt.FOLLOW) Net.send(p, new Net.Haunt(what));
	}

	private static void sleep(ServerPlayerEntity p, ServerWorld world, Random r) { add(p, .35f); }


	static net.minecraft.entity.mob.MobEntity spawn(ServerWorld world, Kind kind, double x, double y, double z, ServerPlayerEntity target) {
		net.minecraft.entity.mob.MobEntity s = Arachnophobia.type(kind).create(world, SpawnReason.EVENT);
		if (s == null) return null;
		s.refreshPositionAndAngles(x, y, z, target == null ? 0 : (float) Math.toDegrees(Math.atan2(-(target.getX() - x), target.getZ() - z)), 0);
		s.bodyYaw = s.headYaw = s.getYaw();
		if (target != null) s.setTarget(target);
		world.spawnEntity(s);
		return s;
	}

	/** Deep water at night is somebody's home. About once per forty minutes of swimming or rowing. */
	private static void ocean(ServerPlayerEntity p, ServerWorld world, Random r) {
		if (!world.getBiome(p.getBlockPos()).isIn(BiomeTags.IS_DEEP_OCEAN) || !(p.isTouchingWater() || p.hasVehicle()) || world.isDay()) return;
		if (LEVIATHAN.merge(p.getUuid(), 1, Integer::sum) < 600 || r.nextInt(1200) != 0) return;
		LEVIATHAN.put(p.getUuid(), 0);
		leviathan(p, world);
	}

	private static final Map<UUID, Integer> SHADES = new HashMap<>();
	/** Something long goes by at the edge of what can be seen. The fourth time it does not go by. */
	public static boolean shade(ServerPlayerEntity p, ServerWorld world, Random r) {
		if (!world.getEntitiesByClass(Critter.class, p.getBoundingBox().expand(64), c -> c.species == Critter.Species.ABYSSAL).isEmpty()) return false;
		for (int i = 0; i < 20; i++) {
			double a = Math.toRadians(p.getYaw()) + r.nextGaussian() * .5, side = r.nextBoolean() ? 1 : -1; net.minecraft.util.math.Vec3d f = new net.minecraft.util.math.Vec3d(-Math.sin(a), 0, Math.cos(a)), s = new net.minecraft.util.math.Vec3d(-f.z * side, 0, f.x * side), at = p.getPos().add(f.multiply(9 + r.nextDouble() * 3)).add(s.multiply(-16)).add(0, r.nextDouble() * 3 - 1, 0);
			boolean wet = true; for (int k = 0; k < 5 && wet; k++) { BlockPos b = BlockPos.ofFloored(at.add(s.multiply(k * 5))); wet = world.getFluidState(b).isIn(net.minecraft.registry.tag.FluidTags.WATER) && world.getFluidState(b.up(2)).isIn(net.minecraft.registry.tag.FluidTags.WATER); } if (!wet) continue;
			Critter c = Arachnophobia.CRITTERS.get(Critter.Species.ABYSSAL).create(world, SpawnReason.EVENT); if (c == null) return false; c.refreshPositionAndAngles(at.x, at.y, at.z, 0, 0); if (!world.isSpaceEmpty(c)) continue;
			int n = SHADES.merge(p.getUuid(), 1, Integer::sum); if (n % 4 == 0) { c.setTarget(p); c.leaveAfter(2400); } else c.pass(s);
			world.spawnEntity(c); add(p, -.05f); world.playSound(null, p.getX() + f.x * 12, p.getY(), p.getZ() + f.z * 12, Arachnophobia.sound("whale_idle"), net.minecraft.sound.SoundCategory.HOSTILE, 1.6f, .5f); return true;
		}
		return false;
	}
	/** Rises from the dark under the player. */
	public static boolean leviathan(ServerPlayerEntity p, ServerWorld world) {
		int depth = 0;
		BlockPos.Mutable m = new BlockPos.Mutable(p.getBlockX(), world.getSeaLevel() - 1, p.getBlockZ());
		while (depth < 48 && !world.getFluidState(m).isEmpty()) { m.move(0, -1, 0); depth++; }
		if (depth < 16 || !world.getEntitiesByClass(SpiderMob.class, p.getBoundingBox().expand(96), e -> e.kind == Kind.LEVIATHAN).isEmpty()) return false;
		double x = p.getX() + 14, y = world.getSeaLevel() - Math.min(depth - 1, 24), z = p.getZ() + 14, top = world.getSeaLevel();
		SpiderMob s = (SpiderMob) spawn(world, Kind.LEVIATHAN, x, y, z, p);
		if (s == null) return false;
		s.awaken(world, false);
		List<Net.Key> keys = List.of( // from the swimmer's feet down into the dark, then face to face
				new Net.Key(0, p.getX() - 3, top + 4, p.getZ() - 3, p.getX(), top, p.getZ(), 0), new Net.Key(36, p.getX() - 2, top - 3, p.getZ() - 2, x, y + 3, z, .2f),
				new Net.Key(70, x - 11, y + 5, z - 11, x, y + 3, z, .9f), new Net.Key(105, x - 16, y + 12, z - 9, x, y + 2, z, .5f));
		for (ServerPlayerEntity q : world.getPlayers(q -> q.squaredDistanceTo(p) < 60 * 60)) { protect(q, 125); Net.send(q, new Net.Cine(keys)); }
		return true;
	}
}
