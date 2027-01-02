package dev.center.arachnophobia;

import java.util.ArrayList;
import java.util.List;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.registry.tag.BiomeTags;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameRules;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

/** 3.0: the great ones have enemies of their own. Now and then two of them meet where a player can see it; whoever wants may take a side. And the sea hears ships. */
public final class Feuds {
	private Feuds() { }
	private static final class Duel { final Critter a, b; int clock, hits; Duel(Critter a, Critter b) { this.a = a; this.b = b; } }
	private static final List<Duel> DUELS = new ArrayList<>();
	public static int count() { return DUELS.size(); }

	static void register() {
		ServerTickEvents.END_WORLD_TICK.register(w -> { if (w.getRegistryKey() != World.OVERWORLD) return; for (int i = DUELS.size() - 1; i >= 0; i--) if (!fight(w, DUELS.get(i))) DUELS.remove(i);
			if (w.getTime() % 1200 != 77 || !w.getGameRules().getBoolean(Omens.EVENTS) || !w.getGameRules().getBoolean(GameRules.DO_MOB_SPAWNING) || w.getTimeOfDay() < 48000 || !DUELS.isEmpty()) return;
			for (ServerPlayerEntity p : w.getPlayers()) if (!p.isSpectator() && w.random.nextInt(11) == 0 && begin(w, p)) return; });
	}
	private static Critter.Species[] pair(ServerWorld w, BlockPos p) {
		var b = w.getBiome(p); String n = b.getKey().map(k -> k.getValue().getPath()).orElse(""); int r = w.random.nextInt(2); Critter.Species[][] l = b.isIn(BiomeTags.IS_OCEAN) ? new Critter.Species[][] {{Critter.Species.MEGALODON, Critter.Species.KRAKEN}, {Critter.Species.MEGALODON, Critter.Species.SPERM_WHALE}}
			: b.isIn(BiomeTags.IS_JUNGLE) ? new Critter.Species[][] {{Critter.Species.TYRANT_REX, Critter.Species.SPINOSAURUS}, {Critter.Species.TITANOBOA, Critter.Species.TYRANT_REX}} : n.contains("swamp") || n.contains("marsh") ? new Critter.Species[][] {{Critter.Species.HYDRA, Critter.Species.CROC_KING}, {Critter.Species.TITANOBOA, Critter.Species.CROC_KING}}
			: b.value().getTemperature() < .2f ? new Critter.Species[][] {{Critter.Species.ICEGIANT, Critter.Species.MAMMOTH}, {Critter.Species.SNOW_TITAN, Critter.Species.ICEGIANT}} : b.isIn(BiomeTags.IS_SAVANNA) || n.contains("desert") || n.contains("badlands") ? new Critter.Species[][] {{Critter.Species.TYRANT_REX, Critter.Species.TRICERATOPS}, {Critter.Species.SAND_GUARDIAN, Critter.Species.SPINOSAURUS}}
			: new Critter.Species[][] {{Critter.Species.MOSS_GOLEM, Critter.Species.GRAVEWARDEN}, {Critter.Species.TYRANT_REX, Critter.Species.TRICERATOPS}}; return l[r];
	}
	/** Two of them, forty to sixty blocks away, face to face. */
	public static boolean begin(ServerWorld w, ServerPlayerEntity p) {
		boolean sea = w.getBiome(p.getBlockPos()).isIn(BiomeTags.IS_OCEAN); if (!sea && !w.isSkyVisible(p.getBlockPos())) return false; Critter.Species[] k = pair(w, p.getBlockPos());
		for (int t = 0; t < 12; t++) { double a = w.random.nextDouble() * 6.283, r = 40 + w.random.nextInt(22); BlockPos at = top(w, p.getX() + Math.cos(a) * r, p.getZ() + Math.sin(a) * r), to = top(w, p.getX() + Math.cos(a + .25) * r, p.getZ() + Math.sin(a + .25) * r); if (at == null || to == null || Math.abs(at.getY() - to.getY()) > 5 || sea != w.getFluidState(at.down()).isIn(FluidTags.WATER) || sea != w.getFluidState(to.down()).isIn(FluidTags.WATER) || w.getStructureAccessor().hasStructureReferences(at)) continue;
			Critter x = put(w, k[0], sea ? at.down(5) : at), y = put(w, k[1], sea ? to.down(5) : to); if (x == null || y == null) { if (x != null) x.discard(); if (y != null) y.discard(); continue; } DUELS.add(new Duel(x, y)); x.playAmbientSound(); w.playSound(null, at, Arachnophobia.sound("slam"), SoundCategory.HOSTILE, 5, .6f);
			for (ServerPlayerEntity q : w.getPlayers(q -> q.squaredDistanceTo(at.toCenterPos()) < 110 * 110)) q.sendMessage(Text.translatable("feud." + Arachnophobia.ID, x.getType().getName(), y.getType().getName()).formatted(Formatting.GOLD), true); return true; }
		return false;
	}
	private static BlockPos top(ServerWorld w, double x, double z) { BlockPos q = BlockPos.ofFloored(x, 0, z); return w.isChunkLoaded(q.getX() >> 4, q.getZ() >> 4) ? w.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, q) : null; }
	private static Critter put(ServerWorld w, Critter.Species s, BlockPos at) { Critter c = Arachnophobia.CRITTERS.get(s).create(w, SpawnReason.EVENT); if (c == null) return null; c.refreshPositionAndAngles(at.getX() + .5, at.getY() + .1, at.getZ() + .5, w.random.nextFloat() * 360, 0); c.addCommandTag("feud"); return w.spawnEntity(c) ? c : null; }

	private static boolean fight(ServerWorld w, Duel d) {
		d.clock++; Critter a = d.a, b = d.b; boolean done = d.clock > 20 * 150 || a.isRemoved() || b.isRemoved(); if (!a.isAlive() || !b.isAlive()) { Critter won = a.isAlive() ? a : b.isAlive() ? b : null, lost = won == a ? b : a; grave(w, lost.getBlockPos()); if (won != null) { won.setTarget(null); won.playAmbientSound(); } return false; } if (done) return false;
		LivingEntity ta = a.getTarget(), tb = b.getTarget(); if (!(ta instanceof ServerPlayerEntity p && p.squaredDistanceTo(a) < 100)) a.setTarget(b); if (!(tb instanceof ServerPlayerEntity p && p.squaredDistanceTo(b) < 100)) b.setTarget(a);
		double reach = (a.getWidth() + b.getWidth()) * .5 + 3.4; Vec3d gap = b.getPos().subtract(a.getPos()); boolean wet = a.isTouchingWater() && b.isTouchingWater();
		if (gap.length() > reach) { a.getMoveControl().moveTo(b.getX(), b.getY(), b.getZ(), 1.2); b.getMoveControl().moveTo(a.getX(), a.getY(), a.getZ(), 1.2); if (d.clock % 20 == 0) { a.getNavigation().startMovingTo(b, 1.25); b.getNavigation().startMovingTo(a, 1.25); } if (wet || d.clock > 100) { Vec3d v = gap.normalize().multiply(.05); a.addVelocity(v.x, wet ? v.y : 0, v.z); b.addVelocity(-v.x, wet ? -v.y : 0, -v.z); } return true; }
		if (d.clock % 26 != 0) return true; Critter by = d.hits++ % 2 == 0 ? a : b, at = by == a ? b : a; w.sendEntityStatus(by, (byte) 100); float part = at.getMaxHealth() * (.045f + w.random.nextFloat() * .05f); Vec3d push = at.getPos().subtract(by.getPos()).multiply(1, 0, 1).normalize(); Vec3d mid = by.getPos().lerp(at.getPos(), .5);
		if (at.getHealth() - part <= 0) at.damage(w, w.getDamageSources().mobAttack(by), 1e5f); else { at.setHealth(at.getHealth() - part); w.sendEntityDamage(at, w.getDamageSources().mobAttack(by)); } at.addVelocity(push.x * .55, .18, push.z * .55); at.velocityModified = true;
		Fx.at(w, Fx.Kind.RING, Fx.BONE, mid, 4, 12); w.playSound(null, BlockPos.ofFloored(mid), Arachnophobia.sound(d.hits % 3 == 0 ? "heavy_slam" : "slam"), SoundCategory.HOSTILE, 3, .7f); if (!wet) trample(w, BlockPos.ofFloored(mid), 3 + w.random.nextInt(2)); return true;
	}
	/** Grass torn up, bushes and crowns broken; never a log, a plank or anything a man would have put there. */
	private static void trample(ServerWorld w, BlockPos c, int r) {
		if (!w.getGameRules().getBoolean(GameRules.DO_MOB_GRIEFING) || w.getStructureAccessor().hasStructureReferences(c)) return;
		for (BlockPos p : BlockPos.iterate(c.add(-r, -2, -r), c.add(r, 6, r))) { if (p.getSquaredDistance(c) > r * r + 9 || w.random.nextInt(5) == 0) continue; BlockState s = w.getBlockState(p); if (s.isIn(BlockTags.LEAVES) && !(s.contains(net.minecraft.block.LeavesBlock.PERSISTENT) && s.get(net.minecraft.block.LeavesBlock.PERSISTENT) && !s.isOf(Blocks.OAK_LEAVES)) || s.isIn(BlockTags.FLOWERS) || s.isIn(BlockTags.REPLACEABLE_BY_TREES) && s.getFluidState().isEmpty() && !s.isAir()) w.breakBlock(p, false); else if (s.isOf(Blocks.GRASS_BLOCK) && w.random.nextInt(3) != 0) w.setBlockState(p, (w.random.nextInt(3) == 0 ? Blocks.ROOTED_DIRT : Blocks.COARSE_DIRT).getDefaultState(), Block.NOTIFY_LISTENERS); else if (s.isOf(Blocks.SNOW)) w.removeBlock(p, false); }
	}
	/** Where one of them fell: a shallow pit and bones. */
	private static void grave(ServerWorld w, BlockPos c) {
		if (!w.getGameRules().getBoolean(GameRules.DO_MOB_GRIEFING) || w.getStructureAccessor().hasStructureReferences(c) || !w.getFluidState(c).isEmpty()) return; trample(w, c, 6);
		for (BlockPos p : BlockPos.iterate(c.add(-4, -2, -4), c.add(4, 0, 4))) { BlockState s = w.getBlockState(p); double e = Math.hypot(p.getX() - c.getX(), p.getZ() - c.getZ()); if (e < 3.6 && p.getY() == c.getY() - 1 && s.isIn(BlockTags.DIRT) && w.getBlockState(p.up()).isAir()) w.setBlockState(p, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS); }
		for (int i = 0; i < 5; i++) for (int k = 0; k < 2 + i % 3; k++) { BlockPos p = top(w, c.getX() + i * 2 - 4, c.getZ() + (i % 2 == 0 ? 2 : -2)); if (p != null && Math.abs(p.getY() - c.getY()) < 5) w.setBlockState(p, Blocks.BONE_BLOCK.getDefaultState(), Block.NOTIFY_LISTENERS); }
	}

	// ---- the sea hears

	static final class Wake { double noise; Critter held; float since; int grip; }
	/** Every tick of a ship under way, and every shot of its cannon. */
	static void sail(ServerWorld w, Vessel v, Wake k, double loud) {
		if (k.held != null) { drag(w, v, k); return; } k.noise = Math.max(0, k.noise + loud - .004); if (k.noise < 340 || w.getTime() % 40 != 0 || !w.getGameRules().getBoolean(Omens.EVENTS)) return; BlockPos p = v.getBlockPos(); if (!w.getBiome(p).isIn(BiomeTags.IS_DEEP_OCEAN)) { k.noise = 250; return; }
		int deep = 0; while (deep < 40 && w.getFluidState(p.down(deep + 1)).isIn(FluidTags.WATER)) deep++; if (deep < 14 || !w.getEntitiesByClass(Critter.class, v.getBoundingBox().expand(110), e -> e.species == Critter.Species.MEGALODON || e.species == Critter.Species.KRAKEN).isEmpty()) return; k.noise = -500;
		summon(w, v, k, w.random.nextInt(5) < 3 ? Critter.Species.MEGALODON : Critter.Species.KRAKEN);
	}
	public static Critter summon(ServerWorld w, Vessel v, Critter.Species s) { return summon(w, v, v.wake, s); }
	private static Critter summon(ServerWorld w, Vessel v, Wake k, Critter.Species s) {
		boolean arms = s == Critter.Species.KRAKEN; Vec3d back = Vec3d.fromPolar(0, v.getYaw()).multiply(arms ? 0 : -34); BlockPos at = BlockPos.ofFloored(v.getX() + back.x, v.getY() - (arms ? 11 : 5), v.getZ() + back.z); Critter c = put(w, s, at); if (c == null) return null;
		for (Entity e : v.getPassengerList()) if (e instanceof ServerPlayerEntity p) { c.setTarget(p); p.sendMessage(Text.translatable("sail." + Arachnophobia.ID + (arms ? ".kraken" : ".shark")).formatted(Formatting.DARK_AQUA, Formatting.BOLD), true); } w.playSound(null, v.getBlockPos(), Arachnophobia.sound(arms ? "roar_kraken" : "roar_megalodon"), SoundCategory.HOSTILE, 3, .7f);
		if (arms) { k.held = c; k.grip = 20 * 26; } return c;
	}
	/** It has the keel and pulls. A tenth of its blood makes it let go; planks nailed in time keep the hull whole. */
	private static void drag(ServerWorld w, Vessel v, Wake k) {
		Critter c = k.held; if (k.grip > 20 * 25) k.since = c.getHealth(); // its strength is set in the first moments
		if (!c.isAlive() || c.isRemoved() || --k.grip <= 0 || c.getHealth() < k.since - c.getMaxHealth() * .1f) { k.held = null; k.noise = -900; v.pulled = 0; for (Entity e : v.getPassengerList()) if (e instanceof ServerPlayerEntity p) p.sendMessage(Text.translatable("sail." + Arachnophobia.ID + ".free").formatted(Formatting.GREEN), true); return; }
		c.setPosition(MathHelper.lerp(.1, c.getX(), v.getX()), MathHelper.lerp(.1, c.getY(), v.getY() - 7), MathHelper.lerp(.1, c.getZ(), v.getZ())); v.pulled = Math.min(3.6f, v.pulled + .012f); v.setVelocity(v.getVelocity().multiply(.8, 1, .8)); if (k.grip % 20 == 0) { v.hurt(w, 5); w.spawnParticles(net.minecraft.particle.ParticleTypes.BUBBLE_COLUMN_UP, v.getX(), v.getY(), v.getZ(), 60, 3, .6, 4, .2); w.spawnParticles(net.minecraft.particle.ParticleTypes.SPLASH, v.getX(), v.getY() + 1, v.getZ(), 60, 3, .4, 4, .2); w.playSound(null, v.getBlockPos(), net.minecraft.sound.SoundEvents.BLOCK_WOOD_BREAK, SoundCategory.HOSTILE, 1.4f, .5f); }
	}
}
