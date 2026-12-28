package dev.center.arachnophobia;

import java.util.List;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleFactory;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameRules;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

/** Nights and days on which the insects do something together. Both switches are game rules, so every world decides for itself. */
public final class Omens {
	private Omens() { }
	public static final GameRules.Key<GameRules.BooleanRule> EVENTS = GameRuleRegistry.register("arachnophobiaEvents", GameRules.Category.SPAWNING, GameRuleFactory.createBooleanRule(true)), CAVES = GameRuleRegistry.register("arachnophobiaCaves", GameRules.Category.MISC, GameRuleFactory.createBooleanRule(true));
	public enum Omen { NONE, SWARM, BLOOD_MOON, SPIDER_RAIN, MOTH_ECLIPSE, GREAT_MOLT, COLOSSUS, BLACK_NIGHT, LAST_NIGHT }
	/** One night in four, never the first, the sky goes bad; both sides count it for themselves. */
	public static boolean dark(long time) { long d = Math.floorDiv(time - 6000, 24000L); return d > 1 && (d * 2654435761L >>> 9 & 3) == 0; }
	public static Omen now = Omen.NONE;
	private static int left;

	static void register() {
		ServerTickEvents.END_WORLD_TICK.register(w -> { if (w.getRegistryKey() == World.OVERWORLD) tick(w); });
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STARTED.register(s -> { now = Omen.NONE; left = 0; });
		ServerPlayConnectionEvents.JOIN.register((h, sender, server) -> server.execute(() -> Net.send(h.player, new Net.Omen(now.ordinal()))));
		CommandRegistrationCallback.EVENT.register((d, access, env) -> { var root = CommandManager.literal("arachnophobia").requires(s -> s.hasPermissionLevel(2)); var omen = CommandManager.literal("omen"); root.then(CommandManager.literal("hunter").executes(c -> { ServerPlayerEntity p = c.getSource().getPlayerOrThrow(); return Nemesis.come(p, true) ? 1 : 0; }).then(CommandManager.literal("attack").executes(c -> { ServerPlayerEntity p = c.getSource().getPlayerOrThrow(); return Nemesis.come(p, false) ? 1 : 0; }))); for (Omen o : Omen.values()) omen.then(CommandManager.literal(o.name().toLowerCase(java.util.Locale.ROOT)).executes(c -> { begin(c.getSource().getServer().getOverworld(), o); return 1; })); d.register(root.then(omen).then(CommandManager.literal("siege").executes(c -> Siege.begin(c.getSource().getServer().getOverworld(), BlockPos.ofFloored(c.getSource().getPosition())) ? 1 : 0))); });
	}
	private static void tick(ServerWorld w) {
		long t = w.getTimeOfDay() % 24000, day = w.getTimeOfDay() / 24000;
		if (LastNight.due(w) || LastNight.on(w)) { if (now != Omen.LAST_NIGHT) begin(w, Omen.LAST_NIGHT); }
		if (now == Omen.LAST_NIGHT) { if (!LastNight.tick(w)) end(w); return; }
		if (now == Omen.NONE) {
			if (!w.getGameRules().getBoolean(EVENTS) || w.getPlayers().isEmpty() || day < 3) return;
			if (t == 2400 && w.random.nextInt(100) < 18) caravan(w, w.getPlayers().get(w.random.nextInt(w.getPlayers().size())));
			if (t == 13000 && dark(w.getTimeOfDay()) && w.random.nextInt(100) < 55) begin(w, Omen.COLOSSUS);
			else if (t == 13000 && day >= 5 && w.random.nextInt(100) < 9) begin(w, Omen.BLACK_NIGHT);
			else if (t == 13000 && w.random.nextInt(100) < 24) begin(w, w.getMoonPhase() == 0 || w.random.nextInt(3) == 0 ? Omen.BLOOD_MOON : w.random.nextBoolean() ? Omen.SWARM : Omen.SPIDER_RAIN);
			else if (t == 1200 && w.random.nextInt(100) < 9) begin(w, w.random.nextBoolean() ? Omen.MOTH_ECLIPSE : Omen.GREAT_MOLT);
			return;
		}
		if (--left <= 0 || (now == Omen.SWARM || now == Omen.BLOOD_MOON || now == Omen.SPIDER_RAIN || now == Omen.COLOSSUS || now == Omen.BLACK_NIGHT) && t > 23000) { end(w); return; }
		if (left % 50 == 0) for (ServerPlayerEntity p : w.getPlayers()) if (p.isAlive() && !p.isSpectator() && !p.isCreative() || p.isCreative() && Boolean.getBoolean("arachnophobia.showcase")) act(w, p);
	}
	public static void begin(ServerWorld w, Omen o) {
		if (now == Omen.LAST_NIGHT && o != Omen.LAST_NIGHT) LastNight.stop(w); if (now != Omen.NONE) end(w); if (o == Omen.NONE) return; if (o == Omen.LAST_NIGHT) LastNight.start(w); now = o; left = o == Omen.GREAT_MOLT ? 6000 : o == Omen.MOTH_ECLIPSE ? 5000 : 9600;
		for (ServerPlayerEntity p : w.getServer().getPlayerManager().getPlayerList()) { Net.send(p, new Net.Omen(o.ordinal())); if (p.getServerWorld() != w) continue; p.sendMessage(Text.translatable("omen.arachnophobia_nightmare." + id(o)).formatted(o == Omen.GREAT_MOLT ? Formatting.GOLD : Formatting.DARK_RED, Formatting.BOLD), true); p.sendMessage(Text.translatable("omen.arachnophobia_nightmare." + id(o) + ".hint").formatted(Formatting.GRAY, Formatting.ITALIC), false); w.playSound(null, p.getBlockPos(), Arachnophobia.sound(o == Omen.GREAT_MOLT ? "whisper" : "nova"), SoundCategory.AMBIENT, 1.4f, .6f); }
	}
	/** A nomad with two beetles of burden comes by and goes his way. */
	public static Folk caravan(ServerWorld w, ServerPlayerEntity p) {
		double a = w.random.nextDouble() * 6.283; BlockPos b = w.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, BlockPos.ofFloored(p.getX() + Math.cos(a) * 26, 0, p.getZ() + Math.sin(a) * 26)); if (!w.getFluidState(b.down()).isEmpty()) return null;
		if (!(Arachnophobia.CRITTERS.get(Critter.Species.NOMAD).create(w, SpawnReason.EVENT) instanceof Folk f)) return null; f.refreshPositionAndAngles(b.getX() + .5, b.getY(), b.getZ() + .5, 0, 0); f.addCommandTag("caravan"); w.spawnEntity(f);
		for (int i = 0; i < 2; i++) { Critter c = Arachnophobia.CRITTERS.get(Critter.Species.LONGHORN).create(w, SpawnReason.EVENT); if (c == null) continue; c.refreshPositionAndAngles(b.getX() + .5 + i * 2 - 1, b.getY(), b.getZ() + 2.5, 0, 0); c.addCommandTag("caravan"); w.spawnEntity(c); c.attachLeash(f, true); }
		p.sendMessage(Text.translatable("omen.arachnophobia_nightmare.caravan").formatted(Formatting.GOLD), true); return f;
	}
	private static String id(Omen o) { return o.name().toLowerCase(java.util.Locale.ROOT); }
	private static void end(ServerWorld w) {
		Omen was = now; now = Omen.NONE; left = 0;
		for (ServerPlayerEntity p : w.getServer().getPlayerManager().getPlayerList()) { Net.send(p, new Net.Omen(0)); if (p.getServerWorld() != w || !p.isAlive() || was == Omen.GREAT_MOLT || was == Omen.MOTH_ECLIPSE) continue; p.sendMessage(Text.translatable("omen.arachnophobia_nightmare.over").formatted(Formatting.GRAY), true); p.addExperience(was == Omen.LAST_NIGHT ? 0 : was == Omen.BLOOD_MOON || was == Omen.BLACK_NIGHT ? 120 : 70); if (was == Omen.BLACK_NIGHT) { p.giveOrDropStack(new ItemStack(Content.CALMING_TEA, 2)); Fear.add(p, .3f); } p.giveOrDropStack(new ItemStack(Content.ICHOR, was == Omen.BLOOD_MOON ? 2 : 1)); }
	}
	/** The shadow first, then the foot. It does not break anything: it does not even know that somebody lives here. */
	public static void tread(ServerWorld w, ServerPlayerEntity p, double far, double way) {
		double x = p.getX() + Math.cos(way) * far, z = p.getZ() + Math.sin(way) * far; int y = w.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(z)); if (Math.abs(y - p.getY()) > 24) return; net.minecraft.util.math.Vec3d at = new net.minecraft.util.math.Vec3d(x, y, z); float yaw = w.random.nextFloat() * 6.283f;
		for (ServerPlayerEntity q : w.getPlayers(q -> q.squaredDistanceTo(at) < 128 * 128)) Net.send(q, new Net.Tread(x, y, z, yaw)); Fx.at(w, Fx.Kind.RING, 0x15181A, at.add(0, .12, 0), 3.4, 30);
		Arsenal.later(t -> {
			if (t < 30) return true; w.playSound(null, x, y, z, Arachnophobia.sound("heavy_slam"), SoundCategory.AMBIENT, 4.5f, .5f); for (ServerPlayerEntity q : w.getPlayers(q -> q.squaredDistanceTo(at) < 4000)) Net.send(q, new Net.Shake(x, y, z, 2.4f));
			Fx.at(w, Fx.Kind.CRACK, 0x2A2622, at, 4.4, 160); Fx.at(w, Fx.Kind.SMOKE, 0x6A6058, at.add(0, .3, 0), 4, 40); Fx.at(w, Fx.Kind.RING, 0x8A8070, at.add(0, .2, 0), 7, 14); var s = w.getBlockState(BlockPos.ofFloored(x, y - .5, z)); if (!s.isAir()) w.spawnParticles(new net.minecraft.particle.BlockStateParticleEffect(ParticleTypes.BLOCK, s), x, y + .3, z, 160, 2.2, .4, 2.2, .4);
			for (LivingEntity e : w.getEntitiesByClass(LivingEntity.class, new net.minecraft.util.math.Box(at, at).expand(6, 4, 6), LivingEntity::isAlive)) { double d = Math.hypot(e.getX() - x, e.getZ() - z); if (d < 2.2) e.damage(w, w.getDamageSources().fallingBlock(e), 16); if (d < 6) { double k = 1 - d / 6; Arsenal.push(e, d < .1 ? net.minecraft.util.math.Vec3d.ZERO : e.getPos().subtract(at).multiply(1 / d, 0, 1 / d).multiply(k * 1.1), .25 + k * .5); } }
			if (w.random.nextInt(100) < 45) w.spawnEntity(new net.minecraft.entity.ItemEntity(w, x + 1.5, y + 3, z + 1.5, new ItemStack(Titan.BRISTLE, 1 + w.random.nextInt(2)))); return false;
		});
	}
	private static final Object[] BLACK = {Kind.NIGHTMARE, Kind.STALKER, Kind.ALBINO, Kind.WOLFSPIDER, Kind.WIDOW, Critter.Species.SHADOW_SPIDER, Kind.WOLFSPIDER, Kind.HARVESTER};
	/** The lamps go out one after another, from the far ones to the near ones; what was waiting behind them comes for the house. */
	private static void black(ServerWorld w, ServerPlayerEntity p) {
		BlockPos bed = p.getSpawnPointDimension() == World.OVERWORLD ? p.getSpawnPointPosition() : null, home = bed != null && bed.getSquaredDistance(p.getPos()) < 56 * 56 ? bed : p.getBlockPos();
		for (int i = 0; i < 2; i++) if (!Snuffed.snuff(w, p.getBlockPos(), 22) && !home.equals(p.getBlockPos())) Snuffed.snuff(w, home, 18);
		if (w.random.nextInt(5) == 0) Net.send(p, new Net.Haunt(new int[] {Net.Haunt.RUN, Net.Haunt.SCRATCH, Net.Haunt.KNOCK, Net.Haunt.WHISPER, Net.Haunt.BREATH}[w.random.nextInt(5)])); Fear.add(p, -.012f);
		if (9600 - left < 700) return; // first only the dark
		if (w.getEntitiesByClass(MobEntity.class, new net.minecraft.util.math.Box(home).expand(60), e -> e.getCommandTags().contains("omen")).size() >= 11 + 3 * Math.min(4, w.getPlayers().size())) return;
		for (int i = 0; i < 2; i++) {
			double a = w.random.nextDouble() * 6.283, d = 20 + w.random.nextInt(12); BlockPos b = w.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, new BlockPos((int) (home.getX() + Math.cos(a) * d), 0, (int) (home.getZ() + Math.sin(a) * d))); if (!w.getFluidState(b.down()).isEmpty()) continue;
			Object k = BLACK[w.random.nextInt(BLACK.length)]; EntityType<?> type = k instanceof Kind q ? Arachnophobia.TYPES.get(q) : Arachnophobia.CRITTERS.get((Critter.Species) k); if (type == null || !(type.create(w, SpawnReason.EVENT) instanceof MobEntity m)) continue;
			m.refreshPositionAndAngles(b.getX() + .5, b.getY(), b.getZ() + .5, w.random.nextFloat() * 360, 0); if (!w.isSpaceEmpty(m)) continue; m.addCommandTag("omen"); m.setTarget(p); w.spawnEntity(m);
		}
	}
	private static final List<Critter.Species> MOTHS = List.of(Critter.Species.DEATHHEAD, Critter.Species.RAZORWING, Critter.Species.SOULMOTH);
	private static void act(ServerWorld w, ServerPlayerEntity p) {
		if (!w.isSkyVisible(p.getBlockPos()) && w.getTopY(Heightmap.Type.MOTION_BLOCKING, p.getBlockX(), p.getBlockZ()) - p.getBlockY() > 12) return; // deep down nobody notices
		if (now == Omen.BLACK_NIGHT) { black(w, p); return; }
		if (now == Omen.COLOSSUS) { if (w.random.nextInt(4) == 0) tread(w, p, 8 + w.random.nextInt(22), w.random.nextDouble() * 6.283); return; }
		if (now == Omen.GREAT_MOLT) { for (LivingEntity e : w.getEntitiesByClass(LivingEntity.class, p.getBoundingBox().expand(40), e -> e instanceof SpiderMob s && !s.kind.boss || e instanceof Critter c && !c.species.mini && !c.species.folk())) { e.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 120, 1, true, false)); if (w.random.nextInt(14) == 0) { e.dropStack(w, new ItemStack(w.random.nextInt(5) == 0 ? Content.STRONG_SILK : Content.CHITIN)); w.spawnParticles(ParticleTypes.WHITE_ASH, e.getX(), e.getBodyY(.6), e.getZ(), 20, .4, .4, .4, .02); } } return; }
		int have = w.getEntitiesByClass(MobEntity.class, p.getBoundingBox().expand(56), e -> e.getCommandTags().contains("omen")).size(), most = now == Omen.SWARM ? 18 : 12; if (have >= most) return;
		int n = now == Omen.SWARM ? 5 : 3;
		for (int i = 0; i < n; i++) {
			double a = w.random.nextDouble() * 6.283, d = now == Omen.SPIDER_RAIN ? 4 + w.random.nextInt(14) : 22 + w.random.nextInt(12); int x = (int) (p.getX() + Math.cos(a) * d), z = (int) (p.getZ() + Math.sin(a) * d); BlockPos b = w.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z)); if (!w.getFluidState(b.down()).isEmpty()) continue;
			EntityType<?> type = switch (now) { case SWARM -> i == 0 ? Arachnophobia.TYPES.get(Kind.FIREANT) : i == 1 ? Arachnophobia.TYPES.get(Kind.HORNET) : Arachnophobia.TYPES.get(Kind.ANT); case SPIDER_RAIN -> i == 0 && w.random.nextInt(3) == 0 ? Arachnophobia.CRITTERS.get(Critter.Species.SILK_SPIDER) : Arachnophobia.TYPES.get(Kind.SPIDERLING); case MOTH_ECLIPSE -> Arachnophobia.CRITTERS.get(MOTHS.get(w.random.nextInt(3))); default -> i == 0 ? Arachnophobia.CRITTERS.get(Critter.Species.BLOOD_SPIDER) : i == 1 ? EntityType.ZOMBIE : EntityType.SPIDER; };
			if (type == null || !(type.create(w, SpawnReason.EVENT) instanceof MobEntity m)) continue;
			m.refreshPositionAndAngles(b.getX() + .5, now == Omen.SPIDER_RAIN ? b.getY() + 14 + w.random.nextInt(8) : b.getY(), b.getZ() + .5, w.random.nextFloat() * 360, 0); if (!w.isSpaceEmpty(m)) continue; m.addCommandTag("omen");
			if (now == Omen.SPIDER_RAIN) m.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 400, 0, true, false)); if (now == Omen.BLOOD_MOON) m.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 12000, 0, true, false));
			if (now != Omen.MOTH_ECLIPSE) m.setTarget(p); w.spawnEntity(m);
		}
		if (now == Omen.BLOOD_MOON) for (HostileEntity e : w.getEntitiesByClass(HostileEntity.class, p.getBoundingBox().expand(40), e -> true)) { e.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 120, 0, true, false)); if (e.getTarget() == null) e.setTarget(p); }
	}
}
