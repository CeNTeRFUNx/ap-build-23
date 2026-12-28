package dev.center.arachnophobia;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

import dev.center.arachnophobia.world.Mother;

/** Every thirtieth night the sun waits. She walks along the horizon until somebody comes close; then she stands, and one climbs her: four veins on the knees, then the heart. */
public final class LastNight {
	private LastNight() { }
	/** 0 the mountain, 1 the reaper, 2 the brood. */
	public static final int LOOK = 0, EVERY = 30, WALKS = 1, SETTLES = 2, STANDS = 3;
	private static final int SET = Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS, PER = 900;
	private static final float VEIN = 200, HEART = 850;
	/** on, day (the last one that was answered), x y z, state, hp0..hp4; kept with the world, so a night survives a restart. */
	private static final AttachmentType<NbtCompound> NIGHT = AttachmentRegistry.<NbtCompound>builder().persistent(NbtCompound.CODEC).buildAndRegister(Arachnophobia.id("last_night"));
	private static final class Her { double x, y, z, yaw, aim; int state = WALKS, clock, away, shake = 300; final float[] hp = new float[5]; int[] order; int laid; boolean falls; ServerBossBar bar; }
	private static Her her; private static CompletableFuture<Mother> body;

	static void register() {
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STARTED.register(s -> { her = null; });
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STOPPING.register(s -> { if (her != null) { if (her.falls) { while (!clear(s.getOverworld(), PER * 8)) { } } save(s.getOverworld()); if (her.bar != null) her.bar.clearPlayers(); her = null; } });
		EntitySleepEvents.ALLOW_SLEEPING.register((p, at) -> { if (Omens.now != Omens.Omen.LAST_NIGHT || p.getWorld().isClient) return null; p.sendMessage(Text.translatable("last_night.arachnophobia_nightmare.awake").formatted(Formatting.DARK_RED), true); return PlayerEntity.SleepFailureReason.OTHER_PROBLEM; });
		PlayerBlockBreakEvents.BEFORE.register((w, p, b, s, e) -> !hers(w, b, s));
		AttackBlockCallback.EVENT.register((p, w, hand, at, side) -> { if (!(w instanceof ServerWorld sw) || !(p instanceof ServerPlayerEntity q) || !hers(w, at, w.getBlockState(at))) return ActionResult.PASS; strike(sw, q, at); return ActionResult.PASS; });
	}
	private static NbtCompound data(ServerWorld w) { NbtCompound n = w.getAttached(NIGHT); return n == null ? new NbtCompound() : n.copy(); }
	private static long day(ServerWorld w) { return w.getTimeOfDay() / 24000; }
	static boolean on(ServerWorld w) { NbtCompound n = w.getAttached(NIGHT); return n != null && n.getBoolean("on"); }
	static boolean due(ServerWorld w) { long t = w.getTimeOfDay() % 24000; if (t < 13000 || t > 13200 || day(w) % EVERY != EVERY - 1 || w.getPlayers().isEmpty() || !w.getGameRules().getBoolean(Omens.EVENTS) || w.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) return false; NbtCompound n = w.getAttached(NIGHT); return n == null || n.getLong("day") != day(w); }
	private static Mother mother() { if (body == null) body = CompletableFuture.supplyAsync(() -> Mother.of(LOOK)); return body.isDone() ? body.join() : null; }

	static void start(ServerWorld w) {
		if (her != null) return; mother(); Her h = new Her(); NbtCompound n = data(w);
		if (n.getBoolean("on")) { h.x = n.getDouble("x"); h.y = n.getDouble("y"); h.z = n.getDouble("z"); h.state = n.getInt("state"); for (int i = 0; i < 5; i++) h.hp[i] = n.getFloat("hp" + i); if (h.state == STANDS) h.laid = Integer.MAX_VALUE; }
		else { ServerPlayerEntity p = w.getPlayers().isEmpty() ? null : w.getPlayers().getFirst(); double a = w.random.nextDouble() * 6.283; h.x = (p == null ? 0 : p.getX()) + Math.cos(a) * 130; h.z = (p == null ? 0 : p.getZ()) + Math.sin(a) * 130; h.y = p == null ? 64 : p.getY(); for (int i = 0; i < 5; i++) h.hp[i] = i < 4 ? VEIN : HEART; }
		h.bar = new ServerBossBar(Text.translatable("last_night.arachnophobia_nightmare.name"), BossBar.Color.RED, BossBar.Style.NOTCHED_6); her = h; save(w);
	}
	private static void save(ServerWorld w) { NbtCompound n = data(w); n.putBoolean("on", her != null && !her.falls); if (her != null) { n.putDouble("x", her.x); n.putDouble("y", her.y); n.putDouble("z", her.z); n.putInt("state", her.state == SETTLES ? WALKS : her.state); for (int i = 0; i < 5; i++) n.putFloat("hp" + i, her.hp[i]); } n.putLong("day", day(w)); w.setAttached(NIGHT, n); }
	/** By hand or by the rule: she goes, the morning comes. */
	static void stop(ServerWorld w) { if (her == null) { NbtCompound n = data(w); n.putBoolean("on", false); w.setAttached(NIGHT, n); return; } if (her.state == STANDS) { mother0(); while (!clear(w, PER * 8)) { } } her.falls = true; gone(w); }
	private static Mother mother0() { mother(); return body.join(); }
	private static void gone(ServerWorld w) { her.bar.clearPlayers(); save(w); for (ServerPlayerEntity p : w.getPlayers()) Net.send(p, new Net.Mother(0, LOOK, 0, 0, 0, 0)); her = null; }

	/** False: the night is over. */
	static boolean tick(ServerWorld w) {
		if (her == null) return false; Her h = her; h.clock++; if (!w.getGameRules().getBoolean(Omens.EVENTS)) { stop(w); return false; }
		if (w.getTimeOfDay() % 24000 >= 18000 || w.getTimeOfDay() % 24000 < 12000) w.setTimeOfDay(day(w) * 24000 + 18000 - (w.getTimeOfDay() % 24000 < 12000 && day(w) > 0 ? 24000 : 0));
		Mother m = mother(); if (m == null) return true; if (h.falls) { if (!fall(w, m)) return true; gone(w); w.setTimeOfDay((day(w) + 1) * 24000 - 600); return false; }
		ServerPlayerEntity near = null; double d = 1e9; for (ServerPlayerEntity p : w.getPlayers()) { if (!p.isAlive() || p.isSpectator()) continue; double q = Math.hypot(p.getX() - h.x, p.getZ() - h.z); if (q < d) { d = q; near = p; } }
		switch (h.state) { case WALKS -> walk(w, h, near, d); case SETTLES -> { h.yaw *= .94; if (Math.abs(h.yaw) < .4) h.yaw = 0; if (--h.away <= 0) { h.state = STANDS; h.laid = 0; h.yaw = 0; save(w); } } default -> stand(w, m, h, d); }
		if (h.clock % 5 == 0) { Net.Mother n = new Net.Mother(h.state == STANDS && h.laid < order(m).length ? SETTLES : h.state, LOOK, h.x, h.y, h.z, (float) h.yaw); for (ServerPlayerEntity p : w.getPlayers()) Net.send(p, n); }
		if (h.clock % 20 == 0) { float sum = 0; for (int i = 0; i < 5; i++) sum += Math.max(0, h.hp[i]); h.bar.setPercent(Math.min(1, sum / (VEIN * 4 + HEART))); for (ServerPlayerEntity p : w.getServer().getPlayerManager().getPlayerList()) if (h.state == STANDS && p.getWorld() == w && inside(h, p.getPos(), 40)) h.bar.addPlayer(p); else h.bar.removePlayer(p); }
		return true;
	}
	private static boolean inside(Her h, Vec3d p, double more) { return Math.abs(p.x - h.x) < Mother.X + more && Math.abs(p.z - h.z) < Mother.X + more; }
	private static boolean home(ServerWorld w, double x, double z, double r) { for (ServerPlayerEntity p : w.getPlayers()) { BlockPos b = p.getSpawnPointDimension() == World.OVERWORLD ? p.getSpawnPointPosition() : null; if (b != null && Math.hypot(b.getX() - x, b.getZ() - z) < r) return true; } return false; }
	/** Round the nearest one, far off, slower than a man; never over a bed. */
	private static void walk(ServerWorld w, Her h, ServerPlayerEntity p, double d) {
		if (p == null) return; d = Math.max(1, d); if (d > 420) { double a = w.random.nextDouble() * 6.283; h.x = p.getX() + Math.cos(a) * 150; h.z = p.getZ() + Math.sin(a) * 150; h.y = p.getY(); d = 150; }
		double ox = (h.x - p.getX()) / d, oz = (h.z - p.getZ()) / d, pull = Math.max(-1, Math.min(1, (128 - d) / 40)), vx = -oz + ox * pull * 1.4, vz = ox + oz * pull * 1.4; if (home(w, h.x, h.z, 90)) { vx = ox; vz = oz; } double l = Math.hypot(vx, vz), s = d < 110 ? .07 : .13; h.x += vx / l * s; h.z += vz / l * s; float to = (float) Math.toDegrees(Math.atan2(-vx, vz)) + 180; h.yaw = net.minecraft.util.math.MathHelper.wrapDegrees(net.minecraft.util.math.MathHelper.stepUnwrappedAngleTowards((float) h.yaw, to, .4f));
		if (h.clock % 20 == 0 && w.isChunkLoaded((int) h.x >> 4, (int) h.z >> 4)) h.aim = w.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, (int) h.x, (int) h.z) - 2; else if (h.aim == 0) h.aim = h.y; h.y += Math.max(-.08, Math.min(.08, h.aim - h.y));
		if (h.clock % 46 == 0) { for (ServerPlayerEntity q : w.getPlayers()) { double e = Math.hypot(q.getX() - h.x, q.getZ() - h.z); if (e > 260) continue; Vec3d at = q.getPos().add(new Vec3d(h.x - q.getX(), 0, h.z - q.getZ()).normalize().multiply(14)); w.playSound(null, at.x, at.y, at.z, Arachnophobia.sound("heavy_slam"), SoundCategory.AMBIENT, (float) Math.max(.5, 2.4 - e / 90), .5f); Net.send(q, new Net.Shake(q.getX(), q.getY(), q.getZ(), (float) Math.max(.12, .9 - e / 180))); } }
		if (h.clock % 1200 == 600) for (ServerPlayerEntity q : w.getPlayers()) Dread.way(q, BlockPos.ofFloored(h.x, h.y, h.z), Text.translatable("last_night.arachnophobia_nightmare.name"));
		if (d < 62 && !home(w, h.x, h.z, 74)) settle(w, h);
	}
	private static int ground(ServerWorld w, int x, int z) { w.getChunk(x >> 4, z >> 4); BlockPos b = new BlockPos(x, w.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z) - 1, z); while (b.getY() > w.getBottomY() && w.getBlockState(b).isIn(BlockTags.LOGS)) b = b.down(); return b.getY() + 1; }
	private static void settle(ServerWorld w, Her h) {
		Mother m = mother0(); h.x = Math.floor(h.x) + .5; h.z = Math.floor(h.z) + .5; int low = 999; for (int i : new int[] {0, 1, 6, 7}) low = Math.min(low, ground(w, (int) Math.floor(h.x + m.legs[i][2][0]), (int) Math.floor(h.z + m.legs[i][2][2]))); h.y = Math.max(w.getBottomY() + 8, Math.min(low, 319 - Mother.Y1 - 2)); h.state = SETTLES; h.away = 80; order(m);
		for (ServerPlayerEntity p : w.getPlayers()) if (inside(h, p.getPos(), 80)) { p.sendMessage(Text.translatable("last_night.arachnophobia_nightmare.stands").formatted(Formatting.DARK_RED, Formatting.BOLD), true); p.sendMessage(Text.translatable("last_night.arachnophobia_nightmare.how").formatted(Formatting.GRAY, Formatting.ITALIC), false); }
		w.playSound(null, h.x, h.y + 30, h.z, Arachnophobia.sound("h_scream"), SoundCategory.HOSTILE, 8, .4f);
	}
	/** From the ground up, so that she grows. */
	private static int[] order(Mother m) {
		if (her.order != null) return her.order; int[] o = new int[90000]; int n = 0; for (int y = Mother.Y0; y <= Mother.Y1; y++) for (int x = -Mother.X; x <= Mother.X; x++) for (int z = -Mother.X; z <= Mother.X; z++) { String b = m.at(x, y, z); if (b == null || b.equals("air")) continue; if (n == o.length) o = java.util.Arrays.copyOf(o, n * 2); o[n++] = (y - Mother.Y0) << 16 | (x + 64) << 8 | z + 64; } return her.order = java.util.Arrays.copyOf(o, n);
	}
	private static int ox(int k) { return (k >> 8 & 255) - 64; } private static int oy(int k) { return (k >> 16) + Mother.Y0; } private static int oz(int k) { return (k & 255) - 64; }
	private static BlockPos at(Her h, int x, int y, int z) { return BlockPos.ofFloored(h.x + x, h.y + y, h.z + z); }
	private static BlockState made(Mother m, int x, int y, int z) { return dev.center.arachnophobia.world.Colossus.state(m.at(x, y, z)); }
	/** Which soft place this is: 0-3 a vein, 4 the heart, -1 none. */
	private static int soft(Mother m, int x, int y, int z) { for (int i = 0; i < 5; i++) { int[] v = i < 4 ? m.veins[i] : m.heart; double r = i < 4 ? 1.9 : 2.7; int dx = x - v[0], dy = y - v[1], dz = z - v[2]; if (dy >= 0 && Math.sqrt(dx * dx + dy * dy * .7 + dz * dz) < r) return i; } return -1; }
	private static boolean hers(World w, BlockPos b, BlockState s) {
		if (her == null || her.state != STANDS || w.isClient || w.getRegistryKey() != World.OVERWORLD || body == null || !body.isDone()) return false; Mother m = body.join(); int x = (int) Math.floor(b.getX() + .5 - her.x + .5), y = (int) Math.floor(b.getY() - her.y + .01), z = (int) Math.floor(b.getZ() + .5 - her.z + .5); if (Math.abs(x) > Mother.X || Math.abs(z) > Mother.X || y < Mother.Y0 || y > Mother.Y1) return false;
		if (soft(m, x, y, z) >= 0 && (s.isOf(Blocks.SHROOMLIGHT) || s.isOf(Blocks.RED_NETHER_BRICKS) || s.isOf(Blocks.REDSTONE_BLOCK) || s.isOf(Blocks.BLACKSTONE))) return true; String k = m.at(x, y, z); return k != null && !k.equals("air") && s.isOf(made(m, x, y, z).getBlock());
	}
	private static void bulb(ServerWorld w, Mother m, Her h, int i) {
		int[] v = i < 4 ? m.veins[i] : m.heart; boolean dead = h.hp[i] <= 0, shut = false; if (i == 4) for (int k = 0; k < 4; k++) shut |= h.hp[k] > 0;
		for (int x = -3; x <= 3; x++) for (int y = 0; y <= 4; y++) for (int z = -3; z <= 3; z++) if (soft(m, v[0] + x, v[1] + y, v[2] + z) == i) w.setBlockState(at(h, v[0] + x, v[1] + y, v[2] + z), (dead ? Blocks.BLACKSTONE : shut ? Blocks.RED_NETHER_BRICKS : (x + y + z + h.clock / 12 & 3) == 0 ? Blocks.REDSTONE_BLOCK : Blocks.SHROOMLIGHT).getDefaultState(), SET);
	}
	private static void stand(ServerWorld w, Mother m, Her h, double d) {
		int[] o = order(m); if (h.laid < o.length) { for (int i = 0; i < PER && h.laid < o.length; i++) { int k = o[h.laid++]; BlockPos b = at(h, ox(k), oy(k), oz(k)); BlockState s = w.getBlockState(b); if (s.isAir() || s.isReplaceable() && s.getFluidState().isEmpty() || s.isIn(BlockTags.LEAVES)) w.setBlockState(b, made(m, ox(k), oy(k), oz(k)), SET); } if (h.laid % (PER * 6) < PER) for (ServerPlayerEntity p : w.getPlayers()) if (inside(h, p.getPos(), 20)) { Net.send(p, new Net.Shake(p.getX(), p.getY(), p.getZ(), .7f)); if (!w.isSpaceEmpty(p)) p.requestTeleport(p.getX(), p.getY() + 1.2, p.getZ()); } if (h.laid >= o.length) for (int i = 0; i < 5; i++) bulb(w, m, h, i); return; }
		if (d > Mother.X + 120) { if (++h.away > 1200) { while (!clear(w, PER * 8)) { } h.state = WALKS; h.away = 0; save(w); return; } } else h.away = 0;
		boolean angry = h.hp[0] <= 0 && h.hp[1] <= 0 && h.hp[2] <= 0 && h.hp[3] <= 0; if (h.clock % 100 == 0) save(w);
		if (h.clock % 12 == 0 && d < Mother.X) for (int i = 0; i < 5; i++) if (h.hp[i] > 0 && (i < 4 || angry)) bulb(w, m, h, i); // it beats
		List<ServerPlayerEntity> on = w.getPlayers(p -> p.isAlive() && !p.isSpectator() && inside(h, p.getPos(), 4)); for (ServerPlayerEntity p : on) if (p.fallDistance > 5 && !p.isOnGround()) p.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 60, 0, true, false)); // her own silk is everywhere
		if (--h.shake == 46) for (ServerPlayerEntity p : on) { p.sendMessage(Text.translatable("last_night.arachnophobia_nightmare.hold").formatted(Formatting.GOLD, Formatting.BOLD), true); w.playSound(null, p.getBlockPos(), Arachnophobia.sound("h_creak"), SoundCategory.HOSTILE, 2, .5f); }
		if (h.shake <= 0) { h.shake = angry ? 260 : 420; for (ServerPlayerEntity p : on) { Net.send(p, new Net.Shake(p.getX(), p.getY(), p.getZ(), 1.8f)); w.playSound(null, p.getBlockPos(), Arachnophobia.sound("heavy_slam"), SoundCategory.HOSTILE, 2.4f, .5f); if (p.isSneaking() || p.getY() < h.y + 6 || p.isCreative()) continue; Vec3d q = p.getPos().subtract(h.x, p.getY(), h.z); double l = Math.max(.1, q.length()); p.setVelocity(q.x / l * 1.1, .55, q.z / l * 1.1); p.velocityModified = true; } }
		if (h.clock % (angry ? 70 : 130) == 0 && !on.isEmpty()) { ServerPlayerEntity p = on.get(w.random.nextInt(on.size())); if (!p.isCreative() || Boolean.getBoolean("arachnophobia.showcase")) brood(w, h, p, angry); }
	}
	private static void brood(ServerWorld w, Her h, ServerPlayerEntity p, boolean angry) {
		if (w.getEntitiesByClass(MobEntity.class, p.getBoundingBox().expand(24), e -> e.getCommandTags().contains("omen")).size() >= 7) return;
		for (int i = 0, n = 0; i < 30 && n < 2; i++) { BlockPos b = p.getBlockPos().add(w.random.nextInt(13) - 6, w.random.nextInt(5) - 2, w.random.nextInt(13) - 6); if (!w.getBlockState(b).isAir() || !w.getBlockState(b.down()).isSolidBlock(w, b.down()) || b.isWithinDistance(p.getPos(), 3)) continue; if (!(Arachnophobia.TYPES.get(angry && n == 0 ? Kind.WOLFSPIDER : Kind.SPIDERLING).create(w, SpawnReason.EVENT) instanceof MobEntity m)) return; m.refreshPositionAndAngles(b.getX() + .5, b.getY(), b.getZ() + .5, 0, 0); if (!w.isSpaceEmpty(m)) continue; m.addCommandTag("omen"); m.setTarget(p); w.spawnEntity(m); n++; }
	}
	/** A blow with whatever is in the hand; the heart is shut while a vein still beats. */
	private static void strike(ServerWorld w, ServerPlayerEntity p, BlockPos b) {
		Mother m = body.join(); Her h = her; if (h.falls || h.laid < order(m).length) return; int i = soft(m, (int) Math.floor(b.getX() + 1 - h.x), (int) Math.floor(b.getY() - h.y + .01), (int) Math.floor(b.getZ() + 1 - h.z)); if (i < 0 || h.hp[i] <= 0) return; float ready = p.getAttackCooldownProgress(.5f); if (ready < .35f) return; p.resetLastAttackedTicks();
		int left = 0; for (int k = 0; k < 4; k++) if (h.hp[k] > 0) left++; if (i == 4 && left > 0) { p.sendMessage(Text.translatable("last_night.arachnophobia_nightmare.shut", left).formatted(Formatting.GRAY), true); return; }
		float hit = (float) p.getAttributeValue(EntityAttributes.ATTACK_DAMAGE) * (.2f + ready * ready * .8f) / (1 + .5f * (Math.max(1, w.getPlayers(q -> inside(h, q.getPos(), 20)).size()) - 1)); hurt(w, i, Math.min(hit, 34)); w.spawnParticles(ParticleTypes.DAMAGE_INDICATOR, b.getX() + .5, b.getY() + .8, b.getZ() + .5, Math.min(12, 2 + (int) (hit / 3)), .5, .4, .5, .1); w.playSound(null, b, net.minecraft.sound.SoundEvents.ENTITY_SLIME_HURT, SoundCategory.HOSTILE, 1.4f, .6f);
	}
	/** Public for the tests. */
	public static void hurt(ServerWorld w, int i, float hit) {
		Her h = her; if (h == null || h.state != STANDS || h.falls || h.hp[i] <= 0) return; Mother m = body.join(); h.hp[i] -= hit; if (h.hp[i] > 0) return; bulb(w, m, h, i); save(w); int[] v = i < 4 ? m.veins[i] : m.heart; BlockPos b = at(h, v[0], v[1] + 1, v[2]); w.spawnParticles(ParticleTypes.EXPLOSION, b.getX(), b.getY(), b.getZ(), 6, 1.5, 1, 1.5, 0); w.playSound(null, b, Arachnophobia.sound("h_scream"), SoundCategory.HOSTILE, 6, i < 4 ? .55f : .35f); h.shake = Math.min(h.shake, 60);
		int left = 0; for (int k = 0; k < 4; k++) if (h.hp[k] > 0) left++; if (i < 4) { if (left == 0) bulb(w, m, h, 4); for (ServerPlayerEntity p : w.getPlayers(q -> inside(h, q.getPos(), 60))) p.sendMessage(Text.translatable(left == 0 ? "last_night.arachnophobia_nightmare.open" : "last_night.arachnophobia_nightmare.vein", left).formatted(Formatting.GOLD), true); return; }
		h.falls = true; h.away = 0; h.bar.clearPlayers();
		for (ServerPlayerEntity p : w.getPlayers(q -> inside(h, q.getPos(), 60))) { p.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 900, 0, true, false)); p.sendMessage(Text.translatable("last_night.arachnophobia_nightmare.falls").formatted(Formatting.GOLD, Formatting.BOLD), true); p.giveOrDropStack(new ItemStack(Items.NETHER_STAR)); p.giveOrDropStack(new ItemStack(Items.NETHERITE_INGOT, 3)); p.giveOrDropStack(new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, 2)); p.giveOrDropStack(new ItemStack(Items.DIAMOND, 16)); p.giveOrDropStack(new ItemStack(Content.ICHOR, 12)); p.giveOrDropStack(new ItemStack(Content.NIGHT_SHARD, 26)); p.addExperience(3000); Fear.add(p, 1); }
	}
	private static boolean fall(ServerWorld w, Mother m) {
		Her h = her; if (h.away++ < 50) { if (h.away % 10 == 0) for (ServerPlayerEntity p : w.getPlayers(q -> inside(h, q.getPos(), 60))) Net.send(p, new Net.Shake(p.getX(), p.getY(), p.getZ(), 1.2f)); return false; }
		if (h.away % 8 == 0) { w.playSound(null, h.x, h.y + 20, h.z, Arachnophobia.sound("heavy_slam"), SoundCategory.HOSTILE, 5, .4f + w.random.nextFloat() * .2f); for (int i = 0; i < 6; i++) w.spawnParticles(new net.minecraft.particle.BlockStateParticleEffect(ParticleTypes.FALLING_DUST, Blocks.DEEPSLATE.getDefaultState()), h.x + w.random.nextInt(70) - 35, h.y + 50, h.z + w.random.nextInt(70) - 35, 60, 6, 12, 6, 0); }
		return clear(w, PER / 2);
	}
	/** Takes away what is hers, from the top down. True when nothing is left. */
	private static boolean clear(ServerWorld w, int n) {
		Mother m = mother0(); Her h = her; int[] o = order(m); if (h.laid > o.length) h.laid = o.length; if (h.laid == o.length) for (int i = 0; i < 5; i++) { int[] v = i < 4 ? m.veins[i] : m.heart; for (int x = -3; x <= 3; x++) for (int y = 0; y <= 4; y++) for (int z = -3; z <= 3; z++) if (soft(m, v[0] + x, v[1] + y, v[2] + z) == i) w.setBlockState(at(h, v[0] + x, v[1] + y, v[2] + z), Blocks.AIR.getDefaultState(), SET); }
		for (int i = 0; i < n && h.laid > 0; i++) { int k = o[--h.laid]; BlockPos b = at(h, ox(k), oy(k), oz(k)); BlockState s = w.getBlockState(b); if (s.isOf(made(m, ox(k), oy(k), oz(k)).getBlock()) || soft(m, ox(k), oy(k), oz(k)) >= 0) w.setBlockState(b, Blocks.AIR.getDefaultState(), SET); } return h.laid == 0;
	}
	/** For the tests: state, laid, place. */
	public static double[] where() { return her == null ? null : new double[] {her.state, her.laid >= (her.order == null ? 1 : her.order.length) ? 1 : 0, her.x, her.y, her.z}; }
}
