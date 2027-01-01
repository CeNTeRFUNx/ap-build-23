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

/** Nights and days that are not like the others. Both switches are game rules, so every world decides for itself. */
public final class Omens {
	private Omens() { }
	public static final GameRules.Key<GameRules.BooleanRule> EVENTS = GameRuleRegistry.register("arachnophobiaEvents", GameRules.Category.SPAWNING, GameRuleFactory.createBooleanRule(true)), CAVES = GameRuleRegistry.register("arachnophobiaCaves", GameRules.Category.MISC, GameRuleFactory.createBooleanRule(true));
	public enum Omen { NONE, BLOOD_MOON, MOTH_ECLIPSE, GREAT_MOLT, BLACK_NIGHT, LAST_NIGHT }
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
			if (t == 13000 && day >= 5 && w.random.nextInt(100) < 9) begin(w, Omen.BLACK_NIGHT);
			else if (t == 13000 && w.random.nextInt(100) < (w.getMoonPhase() == 0 ? 24 : 8)) begin(w, Omen.BLOOD_MOON);
			else if (t == 1200 && w.random.nextInt(100) < 9) begin(w, w.random.nextBoolean() ? Omen.MOTH_ECLIPSE : Omen.GREAT_MOLT);
			return;
		}
		if (--left <= 0 || (now == Omen.BLOOD_MOON || now == Omen.BLACK_NIGHT) && t > 23000) { end(w); return; }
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
	private static final Critter.Species[] BLACK = {Critter.Species.FACELESS, Critter.Species.LONGNECK, Critter.Species.CANDLEHEAD, Critter.Species.BLACKNUN, Critter.Species.RIBCRAWLER, Critter.Species.MARIONETTE, Critter.Species.ROTWALKER, Critter.Species.ROTWALKER};
	/** The lamps go out one after another, from the far ones to the near ones; what was waiting behind them comes for the house. */
	private static void black(ServerWorld w, ServerPlayerEntity p) {
		BlockPos bed = p.getSpawnPointDimension() == World.OVERWORLD ? p.getSpawnPointPosition() : null, home = bed != null && bed.getSquaredDistance(p.getPos()) < 56 * 56 ? bed : p.getBlockPos();
		for (int i = 0; i < 2; i++) if (!Snuffed.snuff(w, p.getBlockPos(), 22) && !home.equals(p.getBlockPos())) Snuffed.snuff(w, home, 18);
		if (w.random.nextInt(5) == 0) Net.send(p, new Net.Haunt(new int[] {Net.Haunt.RUN, Net.Haunt.SCRATCH, Net.Haunt.KNOCK, Net.Haunt.WHISPER, Net.Haunt.BREATH}[w.random.nextInt(5)])); Fear.add(p, -.012f);
		if (9600 - left < 700) return; // first only the dark
		if (w.getEntitiesByClass(MobEntity.class, new net.minecraft.util.math.Box(home).expand(60), e -> e.getCommandTags().contains("omen")).size() >= 11 + 3 * Math.min(4, w.getPlayers().size())) return;
		for (int i = 0; i < 2; i++) {
			double a = w.random.nextDouble() * 6.283, d = 20 + w.random.nextInt(12); BlockPos b = w.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, new BlockPos((int) (home.getX() + Math.cos(a) * d), 0, (int) (home.getZ() + Math.sin(a) * d))); if (!w.getFluidState(b.down()).isEmpty()) continue;
			EntityType<?> type = Arachnophobia.CRITTERS.get(BLACK[w.random.nextInt(BLACK.length)]); if (type == null || !(type.create(w, SpawnReason.EVENT) instanceof MobEntity m)) continue;
			m.refreshPositionAndAngles(b.getX() + .5, b.getY(), b.getZ() + .5, w.random.nextFloat() * 360, 0); if (!w.isSpaceEmpty(m)) continue; m.addCommandTag("omen"); m.setTarget(p); w.spawnEntity(m);
		}
	}
	private static final List<Critter.Species> MOTHS = List.of(Critter.Species.DEATHHEAD, Critter.Species.RAZORWING, Critter.Species.SOULMOTH);
	private static void act(ServerWorld w, ServerPlayerEntity p) {
		if (!w.isSkyVisible(p.getBlockPos()) && w.getTopY(Heightmap.Type.MOTION_BLOCKING, p.getBlockX(), p.getBlockZ()) - p.getBlockY() > 12) return; // deep down nobody notices
		if (now == Omen.BLACK_NIGHT) { black(w, p); return; }
		if (now == Omen.GREAT_MOLT) { for (LivingEntity e : w.getEntitiesByClass(LivingEntity.class, p.getBoundingBox().expand(40), e -> e instanceof SpiderMob s && !s.kind.boss || e instanceof Critter c && !c.species.mini && !c.species.folk())) { e.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 120, 1, true, false)); if (w.random.nextInt(14) == 0) { e.dropStack(w, new ItemStack(w.random.nextInt(5) == 0 ? Content.STRONG_SILK : Content.CHITIN)); w.spawnParticles(ParticleTypes.WHITE_ASH, e.getX(), e.getBodyY(.6), e.getZ(), 20, .4, .4, .4, .02); } } return; }
		int have = w.getEntitiesByClass(MobEntity.class, p.getBoundingBox().expand(56), e -> e.getCommandTags().contains("omen")).size(), n = 3; if (have >= 12) return;
		for (int i = 0; i < n; i++) {
			double a = w.random.nextDouble() * 6.283, d = 22 + w.random.nextInt(12); int x = (int) (p.getX() + Math.cos(a) * d), z = (int) (p.getZ() + Math.sin(a) * d); BlockPos b = w.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z)); if (!w.getFluidState(b.down()).isEmpty()) continue;
			EntityType<?> type = now == Omen.MOTH_ECLIPSE ? Arachnophobia.CRITTERS.get(MOTHS.get(w.random.nextInt(3))) : i == 0 ? Arachnophobia.CRITTERS.get(Critter.Species.RIBCRAWLER) : i == 1 ? EntityType.ZOMBIE : EntityType.SKELETON;
			if (type == null || !(type.create(w, SpawnReason.EVENT) instanceof MobEntity m)) continue;
			m.refreshPositionAndAngles(b.getX() + .5, b.getY(), b.getZ() + .5, w.random.nextFloat() * 360, 0); if (!w.isSpaceEmpty(m)) continue; m.addCommandTag("omen");
			if (now == Omen.BLOOD_MOON) m.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 12000, 0, true, false));
			if (now != Omen.MOTH_ECLIPSE) m.setTarget(p); w.spawnEntity(m);
		}
		if (now == Omen.BLOOD_MOON) for (HostileEntity e : w.getEntitiesByClass(HostileEntity.class, p.getBoundingBox().expand(40), e -> true)) { e.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 120, 0, true, false)); if (e.getTarget() == null) e.setTarget(p); }
	}
}
