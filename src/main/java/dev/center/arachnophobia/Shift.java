package dev.center.arachnophobia;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import dev.center.arachnophobia.world.LairPiece;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.structure.StructurePiece;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

/** The catacombs move while nobody looks: the way one came is a wall for a minute, and in another wall there is a way that was not there. Nobody is ever shut in: whatever closes opens again, and nothing but air is ever filled. */
public final class Shift {
	private Shift() { }
	private static final class Walk { StructurePiece here, before; long since; long next; }
	private record Shut(ServerWorld world, List<BlockPos> cells, BlockState with, long until) { }
	private static final Map<ServerPlayerEntity, Walk> WALKS = new WeakHashMap<>();
	private static final List<Shut> SHUT = new ArrayList<>();

	static void register() {
		ServerTickEvents.END_WORLD_TICK.register(w -> { if (w.getTime() % 10 != 0) return; open(w); if (w.getTime() % 20 == 0 && w.getGameRules().getBoolean(Omens.EVENTS)) for (ServerPlayerEntity p : w.getPlayers()) if (p.isAlive() && !p.isSpectator()) walk(w, p); });
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STOPPING.register(s -> { for (Shut q : SHUT) free(q); SHUT.clear(); }); // a wall that was only meant to stand a minute is not saved with the world
	}
	private static void free(Shut q) { for (BlockPos b : q.cells) if (q.world.getBlockState(b) == q.with) q.world.setBlockState(b, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS); }
	private static void open(ServerWorld w) { for (Shut q : List.copyOf(SHUT)) if (q.world == w && w.getTime() > q.until && (w.getTime() > q.until + 600 || unseen(w, q.cells))) { free(q); SHUT.remove(q); grind(w, q.cells.getFirst(), .8f); } }
	private static void grind(ServerWorld w, BlockPos b, float pitch) { w.playSound(null, b, Arachnophobia.sound("h_creak"), SoundCategory.AMBIENT, 2.2f, .45f * pitch); w.playSound(null, b, net.minecraft.sound.SoundEvents.BLOCK_GRINDSTONE_USE, SoundCategory.AMBIENT, 1.6f, .5f * pitch); for (ServerPlayerEntity p : w.getPlayers(p -> p.squaredDistanceTo(b.toCenterPos()) < 1600)) Net.send(p, new Net.Shake(b.getX(), b.getY(), b.getZ(), .5f)); }
	/** Nobody near has any of these before his eyes. */
	private static boolean unseen(ServerWorld w, List<BlockPos> cells) {
		for (ServerPlayerEntity p : w.getPlayers(p -> p.squaredDistanceTo(cells.getFirst().toCenterPos()) < 56 * 56)) { if (p.isSpectator()) continue; Vec3d eye = p.getEyePos(), look = p.getRotationVec(1); for (int i = 0; i < cells.size(); i += Math.max(1, cells.size() / 6)) { Vec3d c = cells.get(i).toCenterPos(), d = c.subtract(eye); double far = d.length(); if (far < 4) return false; if (d.dotProduct(look) < far * .25) continue; if (w.raycast(new RaycastContext(eye, c.subtract(d.multiply(.9 / far)), RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, p)).getType() == HitResult.Type.MISS) return false; } }
		return true;
	}
	private static List<StructurePiece> pieces(ServerWorld w, BlockPos p) { var s = w.getStructureAccessor().getStructureContaining(p, k -> k.getKey().isPresent() && k.getKey().get().getValue().getNamespace().equals(Arachnophobia.ID)); if (!s.hasChildren()) return List.of(); List<StructurePiece> l = s.getChildren(); return l.stream().allMatch(q -> q instanceof LairPiece) ? l : List.of(); }
	private static StructurePiece at(List<StructurePiece> l, BlockPos p) { for (StructurePiece q : l) if (q.getBoundingBox().contains(p)) return q; return null; }

	private static void walk(ServerWorld w, ServerPlayerEntity p) {
		Walk k = WALKS.computeIfAbsent(p, q -> new Walk()); BlockPos b = p.getBlockPos(); List<StructurePiece> l = pieces(w, b); if (l.size() < 5) { k.here = k.before = null; return; }
		StructurePiece now = at(l, b); if (now == null) return; if (k.here == null || !k.here.getBoundingBox().equals(now.getBoundingBox())) { k.before = k.here; k.here = now; k.since = w.getTime(); if (k.next == 0) k.next = w.getTime() + 700; }
		if (w.getTime() < k.next || w.getTime() - k.since < 60 || !SHUT.isEmpty() && SHUT.stream().anyMatch(q -> q.world == w)) return;
		boolean dug = dig(w, l, now, p), closed = k.before != null && close(w, k.before, now); if (dug || closed) { k.next = w.getTime() + 900 + p.getRandom().nextInt(900); if (closed && p.getRandom().nextInt(3) == 0) p.sendMessage(Text.translatable("message.arachnophobia_nightmare.shift").formatted(Formatting.DARK_GRAY, Formatting.ITALIC), true); Fear.add(p, -.03f); } else k.next = w.getTime() + 100;
	}
	private static boolean solid(ServerWorld w, BlockPos p) { return w.getBlockState(p).isOpaqueFullCube() && !w.getBlockState(p).hasBlockEntity(); }
	/** Fills the mouth between the piece one came from and the one he is in. */
	public static boolean close(ServerWorld w, StructurePiece from, StructurePiece here) {
		BlockBox a = from.getBoundingBox(), b = here.getBoundingBox(); boolean hall = Math.min(a.getBlockCountX(), a.getBlockCountZ()) <= Math.min(b.getBlockCountX(), b.getBlockCountZ()); BlockBox h = hall ? a : b, r = hall ? b : a; Direction d = null; int gap = 99;
		for (Direction q : Direction.Type.HORIZONTAL) { int g = switch (q) { case EAST -> r.getMinX() - h.getMaxX(); case WEST -> h.getMinX() - r.getMaxX(); case SOUTH -> r.getMinZ() - h.getMaxZ(); default -> h.getMinZ() - r.getMaxZ(); }; if (g >= 0 && g < gap) { gap = g; d = q; } } if (d == null || gap > 2) return false;
		List<BlockPos> cells = new ArrayList<>(); Map<BlockState, Integer> kinds = new HashMap<>(); int x0 = d == Direction.EAST ? h.getMaxX() : h.getMinX(), x1 = d == Direction.WEST ? h.getMinX() : h.getMaxX(), z0 = d == Direction.SOUTH ? h.getMaxZ() : h.getMinZ(), z1 = d == Direction.NORTH ? h.getMinZ() : h.getMaxZ(); if (d.getAxis() == Direction.Axis.X) x1 = x0 = d == Direction.EAST ? h.getMaxX() : h.getMinX(); else z1 = z0 = d == Direction.SOUTH ? h.getMaxZ() : h.getMinZ();
		for (BlockPos q : BlockPos.iterate(x0, h.getMinY(), z0, x1, h.getMaxY(), z1)) { BlockState s = w.getBlockState(q); if (s.isAir()) cells.add(q.toImmutable()); else if (solid(w, q)) kinds.merge(s, 1, Integer::sum); }
		return shut(w, cells, kinds);
	}
	private static boolean shut(ServerWorld w, List<BlockPos> cells, Map<BlockState, Integer> kinds) {
		if (cells.size() < 4 || cells.size() > 60 || kinds.isEmpty() || !unseen(w, cells)) return false; for (var e : w.getOtherEntities(null, net.minecraft.util.math.Box.enclosing(cells.getFirst(), cells.getLast()).expand(1))) if (e instanceof net.minecraft.entity.LivingEntity) return false;
		BlockState with = kinds.entrySet().stream().max(Map.Entry.comparingByValue()).get().getKey(); for (BlockPos q : cells) w.setBlockState(q, with, Block.NOTIFY_LISTENERS); SHUT.add(new Shut(w, cells, with, w.getTime() + 1000)); grind(w, cells.getFirst(), 1); return true;
	}
	/** The first floor one could stand on in the middle of this side of a room, or a very low number. */
	private static int floor(ServerWorld w, int x, int z, int y0, int y1) { for (int y = y0; y < y1 - 2; y++) if (solid(w, new BlockPos(x, y, z)) && w.getBlockState(new BlockPos(x, y + 1, z)).isAir() && w.getBlockState(new BlockPos(x, y + 2, z)).isAir()) return y; return -9999; }
	/** A passage three wide between two rooms that had none. */
	private static boolean dig(ServerWorld w, List<StructurePiece> all, StructurePiece here, ServerPlayerEntity p) {
		BlockBox a = here.getBoundingBox(); if (Math.min(a.getBlockCountX(), a.getBlockCountZ()) < 7) return false; List<StructurePiece> l = new ArrayList<>(all); java.util.Collections.shuffle(l, new java.util.Random(p.getRandom().nextLong()));
		for (StructurePiece q : l) {
			BlockBox b = q.getBoundingBox(); if (q == here || b.equals(a) || Math.min(b.getBlockCountX(), b.getBlockCountZ()) < 7) continue;
			for (Direction d : Direction.Type.HORIZONTAL) {
				boolean ax = d.getAxis() == Direction.Axis.X; int gap = switch (d) { case EAST -> b.getMinX() - a.getMaxX(); case WEST -> a.getMinX() - b.getMaxX(); case SOUTH -> b.getMinZ() - a.getMaxZ(); default -> a.getMinZ() - b.getMaxZ(); }; if (gap < 1 || gap > 18) continue;
				int lo = ax ? Math.max(a.getMinZ(), b.getMinZ()) + 3 : Math.max(a.getMinX(), b.getMinX()) + 3, hi = ax ? Math.min(a.getMaxZ(), b.getMaxZ()) - 3 : Math.min(a.getMaxX(), b.getMaxX()) - 3; if (hi < lo) continue; int c = lo + p.getRandom().nextInt(hi - lo + 1), sa = ax ? d == Direction.EAST ? a.getMaxX() : a.getMinX() : d == Direction.SOUTH ? a.getMaxZ() : a.getMinZ(), sb = sa + d.getDirection().offset() * gap, e = d.getDirection().offset();
				int fa = floor(w, ax ? sa - e * 2 : c, ax ? c : sa - e * 2, a.getMinY(), a.getMaxY()), fb = floor(w, ax ? sb + e * 2 : c, ax ? c : sb + e * 2, b.getMinY(), b.getMaxY()); if (fa < -999 || fa != fb) continue;
				BlockBox way = ax ? new BlockBox(Math.min(sa, sb) + 1, fa, c - 2, Math.max(sa, sb) - 1, fa + 4, c + 2) : new BlockBox(c - 2, fa, Math.min(sa, sb) + 1, c + 2, fa + 4, Math.max(sa, sb) - 1); if (gap > 1 && all.stream().anyMatch(o -> o != here && o != q && o.getBoundingBox().intersects(way))) continue;
				if (carve(w, ax, Math.min(sa, sb) - 1, Math.max(sa, sb) + 1, c, fa)) return true;
			}
		}
		return false;
	}
	public static boolean carve(ServerWorld w, boolean ax, int from, int to, int c, int floor) {
		List<BlockPos> hole = new ArrayList<>(), skin = new ArrayList<>(); Map<BlockState, Integer> kinds = new HashMap<>();
		for (int i = from; i <= to; i++) for (int s = -2; s <= 2; s++) for (int y = 0; y <= 4; y++) { BlockPos b = ax ? new BlockPos(i, floor + y, c + s) : new BlockPos(c + s, floor + y, i); BlockState o = w.getBlockState(b); if (o.hasBlockEntity() || o.getHardness(w, b) < 0 || !o.getFluidState().isEmpty()) return false; boolean in = Math.abs(s) < 2 && y > 0 && y < 4; if (in) { if (!o.isAir()) hole.add(b); } else if (!o.isOpaqueFullCube()) skin.add(b); if ((i <= from + 1 || i >= to - 1) && solid(w, b)) kinds.merge(o, 1, Integer::sum); }
		if (hole.size() < 9 || kinds.isEmpty()) return false; List<BlockPos> look = new ArrayList<>(hole); look.addAll(skin); if (!unseen(w, look)) return false; BlockState with = kinds.entrySet().stream().max(Map.Entry.comparingByValue()).get().getKey();
		for (int i = from + 1; i < to; i++) for (int s = -2; s <= 2; s++) for (int y = 0; y <= 4; y++) if (Math.abs(s) == 2 || y == 0 || y == 4) { BlockPos b = ax ? new BlockPos(i, floor + y, c + s) : new BlockPos(c + s, floor + y, i); if (i > from + 1 && i < to - 1 || skin.contains(b) && y == 0) w.setBlockState(b, with, Block.NOTIFY_LISTENERS); }
		for (BlockPos b : hole) w.setBlockState(b, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS); BlockPos mid = hole.get(hole.size() / 2); w.setBlockState(ax ? new BlockPos((from + to) / 2, floor + 1, c + 1) : new BlockPos(c + 1, floor + 1, (from + to) / 2), Props.ALL.get(w.random.nextBoolean() ? "skull_pile" : "spider_tracks").getDefaultState(), Block.NOTIFY_LISTENERS); grind(w, mid, 1.2f); return true;
	}
}
