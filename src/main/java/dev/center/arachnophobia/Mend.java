package dev.center.arachnophobia;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.mojang.serialization.Codec;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.village.raid.Raid;
import net.minecraft.world.World;

/** 3.0: after a raid the people put back what the raid has broken, block by block. What a player has ever built or taken apart in their town is his, and they leave it alone. */
public final class Mend {
	private Mend() { }
	private static final int R = 52, LOW = 12, HIGH = 44;
	/** In every chunk of a town: the places a player has had his hands on. */
	private static final AttachmentType<List<Long>> HANDS = AttachmentRegistry.<List<Long>>builder().persistent(Codec.LONG.listOf()).buildAndRegister(Arachnophobia.id("hands"));
	private record Town(BlockPos middle, BlockState[] was) { }
	private record Gap(BlockPos at, BlockState was) { }
	private static final Map<Integer, Town> RAIDS = new HashMap<>();
	// shortcut: the list of repairs is lost if the server stops in the middle of them, keep it in the world if somebody minds
	private static final ArrayDeque<Gap> WORK = new ArrayDeque<>();
	private static Town siege;

	static void register() {
		ServerLifecycleEvents.SERVER_STARTED.register(s -> { RAIDS.clear(); WORK.clear(); siege = null; });
		PlayerBlockBreakEvents.AFTER.register((w, p, at, s, be) -> { if (w instanceof ServerWorld sw) touch(sw, at); });
		UseBlockCallback.EVENT.register((p, w, hand, hit) -> { if (w instanceof ServerWorld sw && p.getStackInHand(hand).getItem() instanceof BlockItem) { touch(sw, hit.getBlockPos().offset(hit.getSide())); touch(sw, hit.getBlockPos().offset(hit.getSide()).up()); } return ActionResult.PASS; });
		ServerTickEvents.END_WORLD_TICK.register(w -> { if (w.getRegistryKey() == World.OVERWORLD) tick(w); });
	}
	private static boolean town(ServerWorld w, BlockPos p) { return w.getChunk(p).hasStructureReferences() && w.getStructureAccessor().getStructureContaining(p, e -> { String k = e.getKey().map(q -> q.getValue().getPath()).orElse(""); return k.startsWith("village") || java.util.Set.of("hamlet", "cattown", "oasis", "longhouses", "croft", "camp", "lodge", "burrows", "burgh", "bazaar", "piles", "court_kingdom", "court_titan").contains(k); }).hasChildren(); }
	private static void touch(ServerWorld w, BlockPos p) { if (!town(w, p)) return; var c = w.getChunk(p); List<Long> l = c.getAttachedOrElse(HANDS, List.of()); if (l.contains(p.asLong()) || l.size() > 6000) return; l = new ArrayList<>(l); l.add(p.asLong()); c.setAttached(HANDS, l); }
	static boolean his(ServerWorld w, BlockPos p) { return w.getChunk(p).getAttachedOrElse(HANDS, List.of()).contains(p.asLong()); }

	private static Town look(ServerWorld w, BlockPos m) { int n = 2 * R + 1; BlockState[] s = new BlockState[n * n * (LOW + HIGH + 1)]; BlockPos.Mutable p = new BlockPos.Mutable(); int i = 0; for (int y = -LOW; y <= HIGH; y++) for (int z = -R; z <= R; z++) for (int x = -R; x <= R; x++, i++) { p.set(m.getX() + x, m.getY() + y, m.getZ() + z); s[i] = w.isChunkLoaded(p.getX() >> 4, p.getZ() >> 4) ? w.getBlockState(p) : null; } return new Town(m.toImmutable(), s); }
	private static void plan(ServerWorld w, Town t) {
		if (t == null) return; List<Gap> l = new ArrayList<>(); int i = 0; BlockPos m = t.middle; for (int y = -LOW; y <= HIGH; y++) for (int z = -R; z <= R; z++) for (int x = -R; x <= R; x++, i++) { BlockState was = t.was[i]; if (was == null || was.isAir() || was.hasBlockEntity() || !was.getFluidState().isEmpty() && was.getCollisionShape(w, m).isEmpty()) continue; BlockPos p = m.add(x, y, z); if (!w.isChunkLoaded(p.getX() >> 4, p.getZ() >> 4)) continue; BlockState now = w.getBlockState(p); if (now == was || !now.isAir() && !now.isReplaceable() || his(w, p) || !town(w, p)) continue; l.add(new Gap(p, was)); }
		l.sort(Comparator.comparingInt((Gap g) -> g.was.isOpaqueFullCube() ? 0 : 1).thenComparingInt(g -> g.at.getY())); if (l.size() < 9000) WORK.addAll(l);
	}
	/** Called by {@link Siege} when it begins and when it is over. */
	static void siege(ServerWorld w, BlockPos middle) { if (middle != null) siege = look(w, middle); else { plan(w, siege); siege = null; } }
	/** For the tests: look at a town, or send its people to work. */
	public static void trial(ServerWorld w, BlockPos middle, boolean before) { siege(w, before ? middle : null); }
	public static int left() { return WORK.size(); }

	private static void tick(ServerWorld w) {
		if (w.getTime() % 40 == 0) { for (var p : w.getPlayers()) { Raid r = w.getRaidAt(p.getBlockPos()); if (r != null && !r.hasStopped() && !r.isFinished() && !RAIDS.containsKey(r.getRaidId())) RAIDS.put(r.getRaidId(), look(w, r.getCenter())); } if (!RAIDS.isEmpty()) RAIDS.entrySet().removeIf(e -> { Raid r = w.getRaidManager().getRaid(e.getKey()); if (r != null && !r.hasStopped() && !r.isFinished()) return false; plan(w, e.getValue()); return true; }); }
		if (WORK.isEmpty() || w.getTime() % 5 != 0) return; Gap g = WORK.peek(); MobEntity who = null; double d = 1e9;
		if (w.isChunkLoaded(g.at.getX() >> 4, g.at.getZ() >> 4)) for (MobEntity m : w.getEntitiesByClass(MobEntity.class, new Box(g.at).expand(60, 30, 60), e -> e.isAlive() && (e instanceof VillagerEntity v && !v.isBaby() || e instanceof Folk))) { double q = m.squaredDistanceTo(g.at.toCenterPos()); if (q < d) { d = q; who = m; } }
		if (who == null) { if (w.getTime() % 1200 == 0) WORK.clear(); return; } // nobody is left to build
		if (d > 144) { if (w.getTime() % 20 == 0) who.getNavigation().startMovingTo(g.at.getX() + .5, g.at.getY(), g.at.getZ() + .5, .9); if (d > 700 || w.getTime() % 60 != 0) return; }
		for (int i = 0; i < 6 && !WORK.isEmpty(); i++) { Gap q = WORK.poll(); BlockState now = w.getBlockState(q.at); if (!now.isAir() && !now.isReplaceable() || his(w, q.at) || !w.getOtherEntities(null, new Box(q.at), e -> e instanceof LivingEntity).isEmpty()) continue; w.setBlockState(q.at, q.was, Block.NOTIFY_LISTENERS | Block.FORCE_STATE); w.spawnParticles(ParticleTypes.HAPPY_VILLAGER, q.at.getX() + .5, q.at.getY() + .5, q.at.getZ() + .5, 2, .3, .3, .3, 0); if (i == 0) w.playSound(null, q.at, q.was.getSoundGroup().getPlaceSound(), SoundCategory.BLOCKS, .8f, .9f); }
		who.getLookControl().lookAt(g.at.toCenterPos()); who.swingHand(Hand.MAIN_HAND);
	}
}
