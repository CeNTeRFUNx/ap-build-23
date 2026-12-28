package dev.center.arachnophobia;

import java.util.List;
import java.util.UUID;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.GameRules;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

/** What comes to the house at night: tracks round it, claws on the wall, a neighbour gone, something at the window. It never harms what is built. */
public final class Dread {
	private Dread() { }
	/** x, z of the nest, whether it stands yet, who hangs in it (empty: somebody from a village), where he lived, on which day it happened. */
	private static final AttachmentType<NbtCompound> NEST = AttachmentRegistry.<NbtCompound>builder().persistent(NbtCompound.CODEC).copyOnDeath().buildAndRegister(Arachnophobia.id("nest"));
	private static final AttachmentType<Integer> VISITS = AttachmentRegistry.<Integer>builder().persistent(com.mojang.serialization.Codec.INT).copyOnDeath().buildAndRegister(Arachnophobia.id("visits"));
	private static final String HELD = "a_held", GUARD = "a_nest_guard", OF = "a_nest_of:";
	public static final int TRACKS = 0, CLAWS = 1, STOLEN = 2;

	static void register() {
		ServerTickEvents.END_WORLD_TICK.register(w -> { if (w.getRegistryKey() == World.OVERWORLD && w.getTime() % 20 == 0) for (ServerPlayerEntity p : List.copyOf(w.getPlayers())) if (p.isAlive() && !p.isSpectator()) tick(w, p); });
		UseEntityCallback.EVENT.register((p, world, hand, e, hit) -> { if (!(world instanceof ServerWorld w) || !e.getCommandTags().contains(HELD)) return ActionResult.PASS; free(w, (ServerPlayerEntity) p, (MobEntity) e); return ActionResult.SUCCESS; });
		EntitySleepEvents.START_SLEEPING.register((e, bed) -> { if (e instanceof ServerPlayerEntity p && p.getWorld().getRegistryKey() == World.OVERWORLD && p.getServerWorld().getTimeOfDay() / 24000 >= 4 && p.getServerWorld().getGameRules().getBoolean(Omens.EVENTS) && p.getRandom().nextInt(100) < 12) Arsenal.later(t -> { if (t < 45) return p.isSleeping(); window(p, bed); return false; }); });
	}
	private static void tick(ServerWorld w, ServerPlayerEntity p) {
		Tasks.road(w, p); nest(w, p); long t = w.getTimeOfDay(); BlockPos bed = bed(p);
		if (t % 24000 < 14000 || t % 24000 >= 14020 || t / 24000 < 4 || bed == null || Omens.now != Omens.Omen.NONE || !w.getGameRules().getBoolean(Omens.EVENTS) || p.getRandom().nextInt(100) >= 30) return;
		int v = p.getAttachedOrElse(VISITS, 0); p.setAttached(VISITS, v + 1); visit(w, p, bed, v < 3 ? v : p.getRandom().nextInt(3));
	}
	private static BlockPos bed(ServerPlayerEntity p) { BlockPos b = p.getSpawnPointDimension() == World.OVERWORLD ? p.getSpawnPointPosition() : null; return b != null && b.isWithinDistance(p.getPos(), 48) ? b : null; }
	/** An arrow in words over the hotbar. */
	static void way(ServerPlayerEntity p, BlockPos to, Text what) {
		double dx = to.getX() + .5 - p.getX(), dz = to.getZ() + .5 - p.getZ(); int way = Math.floorMod((int) Math.round(Math.atan2(dx, -dz) / Math.PI * 4), 8);
		p.sendMessage(Text.translatable("task.arachnophobia_nightmare.way", what, (int) Math.hypot(dx, dz), Text.translatable("way.arachnophobia_nightmare." + way)).formatted(Formatting.GRAY), true);
	}

	// ---- the visits
	/** Answers how many marks were left, for the tests. */
	public static int visit(ServerWorld w, ServerPlayerEntity p, BlockPos bed, int what) {
		if (what == STOLEN && steal(w, p, bed)) return 1; int n = tracks(w, bed, w.random.nextDouble() * 6.283, 20, 3); if (what != TRACKS) n += claws(w, bed);
		for (int i = 0; i < (what == TRACKS ? 2 : 5); i++) { int at = 30 + i * 170, h = what == TRACKS ? Net.Haunt.RUN : i % 2 == 0 ? Net.Haunt.SCRATCH : Net.Haunt.KNOCK; Arsenal.later(t -> { if (t < at) return true; if (!p.isRemoved() && p.getWorld() == w) { Net.send(p, new Net.Haunt(h)); Fear.add(p, -.02f); } return false; }); }
		return n;
	}
	/** Eight feet leave a crooked line in the grass, up to the wall. */
	private static int tracks(ServerWorld w, BlockPos to, double a, int far, int near) {
		int n = 0; Direction d = Direction.getFacing(-Math.cos(a), 0, -Math.sin(a)); Block b = Props.ALL.get("spider_tracks");
		for (int r = far; r >= near; r -= 2) { double q = a + Math.sin(r * .7) * .16; BlockPos at = top(w, (int) Math.round(to.getX() + Math.cos(q) * r), (int) Math.round(to.getZ() + Math.sin(q) * r)); if (Math.abs(at.getY() - to.getY()) > 7 || !lies(w, at)) continue; w.setBlockState(at, b.getDefaultState().with(Props.Prop.FACING, d)); n++; }
		return n;
	}
	private static BlockPos top(ServerWorld w, int x, int z) { return w.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z)); }
	private static boolean lies(ServerWorld w, BlockPos p) { return w.getBlockState(p).isAir() && w.getBlockState(p.down()).isSideSolidFullSquare(w, p.down(), Direction.UP); }
	private static int claws(ServerWorld w, BlockPos bed) {
		int n = 0; for (int i = 0; i < 700 && n < 4; i++) { BlockPos p = bed.add(w.random.nextInt(21) - 10, w.random.nextInt(4), w.random.nextInt(21) - 10); if (!w.getBlockState(p).isAir() || !w.isSkyVisible(p)) continue; for (Direction d : Direction.Type.HORIZONTAL) { BlockPos q = p.offset(d.getOpposite()); if (!w.getBlockState(q).isSideSolidFullSquare(w, q, d) || w.isSkyVisible(q.up())) continue; w.setBlockState(p, Props.ALL.get("claw_marks").getDefaultState().with(Props.Prop.FACING, d)); n++; break; } }
		return n;
	}
	/** Somebody who lives near the house is carried off. Three days nobody comes: then he comes home by himself. */
	private static boolean steal(ServerWorld w, ServerPlayerEntity p, BlockPos bed) {
		if (p.hasAttached(NEST)) return false; List<MobEntity> l = w.getEntitiesByClass(MobEntity.class, new Box(bed).expand(56, 24, 56), e -> e.isAlive() && !e.isBaby() && !e.hasVehicle() && !e.isLeashed() && (e instanceof VillagerEntity || e instanceof Folk f && f.mate == null && f.species != Critter.Species.ELDER && !f.getCommandTags().contains(Tasks.ESCORT) && !f.getCommandTags().contains("caravan"))); if (l.isEmpty()) return false;
		MobEntity e = l.get(w.random.nextInt(l.size())); NbtCompound who = new NbtCompound(); if (e instanceof VillagerEntity v && v.hasCustomer() || !e.saveSelfNbt(who)) return false;
		double a = w.random.nextDouble() * 6.283; int r = 100 + w.random.nextInt(50); BlockPos at = bed.add((int) (Math.cos(a) * r), 0, (int) (Math.sin(a) * r)); if (w.getBlockState(e.getBlockPos()).isAir()) w.setBlockState(e.getBlockPos(), Blocks.COBWEB.getDefaultState());
		tracks(w, bed, a, 26, 4); record(p, at, who, e.getBlockPos()); w.playSound(null, e.getBlockPos(), Arachnophobia.sound("h_scream"), SoundCategory.HOSTILE, 3, 1); Text name = e.getDisplayName(); e.discard();
		p.sendMessage(Text.translatable("message.arachnophobia_nightmare.stolen", name).formatted(Formatting.DARK_RED), false); return true;
	}
	/** The bed stands by a window. */
	private static void window(ServerPlayerEntity p, BlockPos bed) {
		ServerWorld w = p.getServerWorld(); if (!p.isSleeping()) return;
		for (BlockPos b : BlockPos.iterateOutwards(bed, 5, 3, 5)) {
			if (!w.getBlockState(b).getBlock().getTranslationKey().contains("glass")) continue;
			for (Direction d : Direction.Type.HORIZONTAL) { BlockPos out = b.offset(d); if (!w.getBlockState(out).isAir() || !w.isSkyVisible(out)) continue; BlockPos g = b.toImmutable(); p.wakeUp(false, true); if (w.getGameRules().getBoolean(GameRules.DO_MOB_GRIEFING)) w.breakBlock(g, false); else w.playSound(null, g, SoundEvents.BLOCK_GLASS_BREAK, SoundCategory.BLOCKS, 1, 1);
				if (Arachnophobia.TYPES.get(Kind.WOLFSPIDER).create(w, SpawnReason.EVENT) instanceof MobEntity m) { m.refreshPositionAndAngles(out.getX() + .5, out.getY(), out.getZ() + .5, d.getOpposite().getPositiveHorizontalDegrees(), 0); w.spawnEntity(m); m.setTarget(p); } Fear.add(p, -.1f); Net.send(p, new Net.Scare(0)); p.sendMessage(Text.translatable("message.arachnophobia_nightmare.window").formatted(Formatting.DARK_RED), true); return; }
		}
	}

	// ---- the nest in the woods
	private static void record(ServerPlayerEntity p, BlockPos at, NbtCompound who, BlockPos home) { NbtCompound n = new NbtCompound(); n.putInt("x", at.getX()); n.putInt("z", at.getZ()); n.put("who", who); n.putLong("home", home.asLong()); n.putLong("day", p.getWorld().getTimeOfDay() / 24000); p.setAttached(NEST, n); }
	/** For the board: somebody of the six-eyed. False: there is a nest to be found already. */
	static boolean quest(ServerPlayerEntity p) { if (p.hasAttached(NEST)) return false; double a = p.getRandom().nextDouble() * 6.283; int r = 110 + p.getRandom().nextInt(50); record(p, p.getBlockPos().add((int) (Math.cos(a) * r), 0, (int) (Math.sin(a) * r)), new NbtCompound(), p.getBlockPos()); return true; }
	static void forget(ServerPlayerEntity p) { NbtCompound n = p.getAttached(NEST); if (n != null && n.getCompound("who").isEmpty()) p.removeAttached(NEST); }
	public static BlockPos nest(ServerPlayerEntity p) { NbtCompound n = p.getAttached(NEST); return n == null ? null : new BlockPos(n.getInt("x"), 0, n.getInt("z")); }
	private static void home(ServerWorld w, ServerPlayerEntity p, NbtCompound n) { NbtCompound who = n.getCompound("who"); p.removeAttached(NEST); if (who.isEmpty()) return; EntityType.getEntityFromNbt(who, w, SpawnReason.EVENT).ifPresent(e -> { BlockPos b = BlockPos.fromLong(n.getLong("home")); e.refreshPositionAndAngles(b.getX() + .5, b.getY(), b.getZ() + .5, 0, 0); w.spawnEntity(e); p.sendMessage(Text.translatable("message.arachnophobia_nightmare.returned", e.getDisplayName()).formatted(Formatting.GRAY), false); }); }
	private static void nest(ServerWorld w, ServerPlayerEntity p) {
		NbtCompound n = p.getAttached(NEST); if (n == null) return; BlockPos at = nest(p); double d = Math.hypot(at.getX() - p.getX(), at.getZ() - p.getZ());
		if (!n.getBoolean("set")) { if (d < 44) build(w, p, n, at); else if (!n.getCompound("who").isEmpty() && w.getTimeOfDay() / 24000 > n.getLong("day") + 3) { home(w, p, n); return; } }
		else if (d < 20) { int miss = w.getEntitiesByClass(MobEntity.class, new Box(top(w, at.getX(), at.getZ())).expand(24, 40, 24), e -> e.getCommandTags().contains(HELD)).isEmpty() ? n.getInt("miss") + 1 : 0; if (miss != n.getInt("miss")) { n = n.copy(); n.putInt("miss", miss); if (miss > 10) { p.removeAttached(NEST); return; } p.setAttached(NEST, n); } } // somebody else was quicker
		if (p.age / 20 % 6 == 3 && d > 14) way(p, at, Text.translatable("task.arachnophobia_nightmare.goal.nest"));
	}
	private static void build(ServerWorld w, ServerPlayerEntity p, NbtCompound n, BlockPos at) {
		BlockPos c = top(w, at.getX(), at.getZ()); for (int i = 0; i < 24 && !w.getFluidState(c.down()).isEmpty(); i++) c = top(w, at.getX() + w.random.nextInt(33) - 16, at.getZ() + w.random.nextInt(33) - 16);
		MobEntity e = n.getCompound("who").isEmpty() ? null : EntityType.getEntityFromNbt(n.getCompound("who"), w, SpawnReason.EVENT).orElse(null) instanceof MobEntity m ? m : null; if (e == null) e = (MobEntity) Arachnophobia.CRITTERS.get(w.random.nextBoolean() ? Critter.Species.HERBALIST : Critter.Species.SPINNER).create(w, SpawnReason.EVENT); if (e == null) return;
		for (int i = 0; i < 90; i++) { double a = w.random.nextDouble() * 6.283, r = 1.6 + w.random.nextDouble() * 5; BlockPos b = top(w, (int) Math.round(c.getX() + Math.cos(a) * r), (int) Math.round(c.getZ() + Math.sin(a) * r)); if (b.equals(c) || Math.abs(b.getY() - c.getY()) > 4 || !lies(w, b)) continue; int k = w.random.nextInt(10); w.setBlockState(b, (k < 5 ? Blocks.COBWEB : k < 8 ? Content.COCOON : Props.ALL.get(k == 8 ? "skull_pile" : "spider_tracks")).getDefaultState()); if (k == 0 && w.isAir(b.up())) w.setBlockState(b.up(), Blocks.COBWEB.getDefaultState()); }
		e.refreshPositionAndAngles(c.getX() + .5, c.getY(), c.getZ() + .5, w.random.nextFloat() * 360, 0); e.setAiDisabled(true); e.setInvulnerable(true); e.setPersistent(); e.addCommandTag(HELD); e.addCommandTag(OF + p.getUuid()); w.spawnEntity(e);
		Kind[] all = {Kind.TARANTULA, Kind.WOLFSPIDER, Kind.WOLFSPIDER, Kind.SPIDERLING, Kind.SPIDERLING}; for (int i = 0; i < all.length; i++) { if (!(Arachnophobia.TYPES.get(all[i]).create(w, SpawnReason.EVENT) instanceof MobEntity g)) continue; double a = i * 1.257; BlockPos b = top(w, (int) Math.round(c.getX() + Math.cos(a) * 5), (int) Math.round(c.getZ() + Math.sin(a) * 5)); g.refreshPositionAndAngles(b.getX() + .5, b.getY() + .1, b.getZ() + .5, 0, 0); if (!w.isSpaceEmpty(g)) g.refreshPositionAndAngles(c.getX() + .5, c.getY() + .1, c.getZ() + .5, 0, 0); g.addCommandTag(GUARD); g.setPersistent(); w.spawnEntity(g); }
		n = n.copy(); n.putBoolean("set", true); n.putInt("x", c.getX()); n.putInt("z", c.getZ()); p.setAttached(NEST, n);
	}
	private static void free(ServerWorld w, ServerPlayerEntity p, MobEntity e) {
		if (!w.getEntitiesByClass(LivingEntity.class, e.getBoundingBox().expand(20), g -> g.isAlive() && g.getCommandTags().contains(GUARD)).isEmpty()) { p.sendMessage(Text.translatable("message.arachnophobia_nightmare.nest.guards").formatted(Formatting.RED), true); return; }
		ServerPlayerEntity whose = p; for (String s : List.copyOf(e.getCommandTags())) if (s.startsWith(OF)) { e.removeCommandTag(s); whose = w.getServer().getPlayerManager().getPlayer(UUID.fromString(s.substring(OF.length()))); }
		NbtCompound n = whose == null ? null : whose.getAttached(NEST); if (whose != null) whose.removeAttached(NEST); w.spawnParticles(ParticleTypes.CLOUD, e.getX(), e.getY() + 1, e.getZ(), 24, .4, .8, .4, .02); w.playSound(null, e.getBlockPos(), SoundEvents.BLOCK_WOOL_BREAK, SoundCategory.NEUTRAL, 1.4f, .7f);
		p.sendMessage(Text.translatable("message.arachnophobia_nightmare.freed", e.getDisplayName()).formatted(Formatting.GOLD), false); e.removeCommandTag(HELD); e.setAiDisabled(false); e.setInvulnerable(false);
		if (n != null && !n.getCompound("who").isEmpty()) { BlockPos b = BlockPos.fromLong(n.getLong("home")); e.refreshPositionAndAngles(b.getX() + .5, b.getY(), b.getZ() + .5, 0, 0); p.giveOrDropStack(new ItemStack(Items.EMERALD, 6)); p.addExperience(60); Folk.fame(p, 4); }
		else if (n != null) e.discard(); // whom nobody misses any more stays where he is
		if (Tasks.task(p).startsWith("r:")) Tasks.finish(p); if (whose != null && whose != p && Tasks.task(whose).startsWith("r:")) Tasks.finish(whose);
	}
}
