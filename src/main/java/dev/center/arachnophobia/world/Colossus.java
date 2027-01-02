package dev.center.arachnophobia.world;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import dev.center.arachnophobia.Arachnophobia;
import dev.center.arachnophobia.Content;
import dev.center.arachnophobia.Critter;
import dev.center.arachnophobia.Kind;
import dev.center.arachnophobia.SpiderMob;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.state.property.Property;
import net.minecraft.structure.StructureContext;
import net.minecraft.structure.StructurePiece;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.structure.Structure;
import net.minecraft.world.gen.structure.StructureType;

/** Puts the great dungeons of Vast into the world, turned one of four ways. */
public class Colossus extends Structure {
	public static final MapCodec<Colossus> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(configCodecBuilder(i), Codec.STRING.fieldOf("shape").forGetter(s -> s.shape),
			Codec.INT.optionalFieldOf("y", 999).forGetter(s -> s.y)).apply(i, Colossus::new));
	private static final java.util.Set<String> SEA = java.util.Set.of("seacity", "grotto", "whalers", "wrecks", "lighthouse", "piratebay", "court_crab", "sunken");
	private static final java.util.Set<String> VOID = java.util.Set.of("nautilus", "chrysalis", "clockwork", "organ", "court_ender");
	private static boolean deep(String s) { return s.equals("court_atlantis") || s.equals("court_coral") || s.equals("court_vents"); }
	private final String shape;
	/** The floor, or 999: on the ground. */
	private final int y;
	public Colossus(Config config, String shape, int y) { super(config); this.shape = shape; this.y = y; }

	@Override
	protected Optional<StructurePosition> getStructurePosition(Context c) {
		if (!deep(shape)) return at(c, c.chunkPos().getCenterX(), c.chunkPos().getCenterZ()); int far = shape.equals("court_atlantis") ? 30 : 56; // the towns of the deep look round for a hollow large enough
		for (int i = 0; i < 9; i++) { int k = new int[] {4, 1, 3, 5, 7, 0, 2, 6, 8}[i]; int x = c.chunkPos().getCenterX() + (k % 3 - 1) * far, z = c.chunkPos().getCenterZ() + (k / 3 - 1) * far; if (Depths.basin(c.seed(), x, z) < .7) continue; var o = at(c, x, z); if (o.isPresent()) return o; } return Optional.empty();
	}
	/** Is there a basin of the deep sea about? Rooms that were dug for solid ground would hang in its water. */
	static boolean hollow(Context c, int x, int z, int step) { if (c.chunkGenerator().getSeaLevel() != 63) return false; for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) if (Depths.basin(c.seed(), x + a * step, z + b * step) > .02 && c.chunkGenerator().getHeightInGround(x + a * step, z + b * step, Heightmap.Type.OCEAN_FLOOR_WG, c.world(), c.noiseConfig()) < 48) return true; return false; }
	private Optional<StructurePosition> at(Context c, int x, int z) {
		int at = y; if (SEA.contains(shape) && hollow(c, x, z, 30)) return Optional.empty(); // the old places of the sea keep out of its basins
		if (y == 999) {
			int step = shape.equals("court_kingdom") ? 38 : shape.equals("court_titan") || shape.equals("court_atlantis") ? 33 : deep(shape) ? 22 : Court.is(shape) ? 27 : 21;
			 int[] h = new int[25]; for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) h[(a + 2) * 5 + b + 2] = c.chunkGenerator().getHeightInGround(x + a * step, z + b * step, Heightmap.Type.OCEAN_FLOOR_WG, c.world(), c.noiseConfig());
			int mid = h[12]; java.util.Arrays.sort(h);
			if (VOID.contains(shape)) { // islands: enough ground in the middle, the rest may hang over nothing on its own foundation
				if (mid < 52 || h[13] < 48) return Optional.empty(); return found(c, x, h[18], z);
			}
			int lo = h[3], hi = h[21]; long sum = 0; for (int k = 3; k < 22; k++) sum += h[k]; // a single pit or crag does not count
			int even = (int) (sum / 19);
			if (deep(shape)) { for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) h[(a + 2) * 5 + b + 2] = Depths.sea(c.seed(), x + a * step, z + b * step, c.chunkGenerator().getHeightInGround(x + a * step, z + b * step, Heightmap.Type.OCEAN_FLOOR_WG, c.world(), c.noiseConfig())); int m = h[12]; java.util.Arrays.sort(h); return h[21] > (shape.equals("court_atlantis") ? 6 : 9) || h[24] > (shape.equals("court_atlantis") ? 40 : 26) ? Optional.empty() : found(c, x, Math.min(m, h[14]), z); }
			if (shape.equals("sunken")) { if (hi > 43 || hi - lo > 18) return Optional.empty(); return found(c, x, Math.min(even, 40), z); }
			if (shape.equals("seacity")) { if (hi > 44 || hi - lo > 13) return Optional.empty(); return found(c, x, Math.min(even, 38), z); } if (shape.equals("grotto")) { if (mid > 43 || h[24] > 52) return Optional.empty(); return found(c, x, Math.min(mid, 42), z); }
			if (shape.equals("whalers") || shape.equals("wrecks") || Isle.is(shape)) { if (h[24] > 49 || mid > 46) return Optional.empty(); return found(c, x, 64, z); } // the open sea, deep enough to hide in
			int dry = switch (shape) { case "court_kingdom" -> 63; case "court_titan" -> 61; case "hamlet", "cattown", "oasis", "longhouses", "croft", "camp", "lodge", "burrows", "burgh", "bazaar", "tollgate", "stockade", "gallowsyard", "rookery", "slagworks", "blackkeep" -> 62; case "piles" -> 54; case "mastaba", "apiary", "lanternmine", "viaduct" -> 63; case "pride", "icering", "crater" -> 62; case "drowned" -> 62; case "coil" -> 56; case "court_crab" -> 44; case "court_creeper" -> 61; default -> 58; }, slope = switch (shape) { case "court_kingdom" -> 22; case "court_titan" -> 20; case "croft", "camp", "lodge", "burrows" -> 10; case "tollgate", "stockade", "gallowsyard", "rookery", "slagworks" -> 12; case "blackkeep" -> 19; case "hamlet", "cattown", "longhouses" -> 11; case "oasis", "burgh" -> 13; case "bazaar" -> 16; case "piles" -> 12; case "mastaba", "apiary" -> 17; case "lanternmine" -> 18; case "viaduct" -> 22; case "coil" -> 12; case "pride" -> 26; case "court_ice" -> 24; case "court_star" -> 16; case "court_wyrm" -> 26; case "court_creeper" -> 18; case "court_crab" -> 26; case "court_snow", "court_goblin" -> 12; case "court_sand", "court_gold", "court_knight", "court_bone", "court_flower", "court_stocks" -> 13; default -> 24; };
			if (shape.equals("court_crab") && even > 66 || lo < dry || hi - lo > slope || h[0] < dry - 6) return Optional.empty();
			at = shape.equals("piles") ? Math.max(even, 62) + 3 : shape.equals("coil") ? Math.max(even, 62) : shape.equals("court_crab") ? Math.max(even, 63) : even;
		}
		return found(c, x, at, z);
	}
	private Optional<StructurePosition> found(Context c, int x, int at, int z) {
		BlockPos o = new BlockPos(x, at, z);
		return Optional.of(new StructurePosition(o, p -> { p.addPiece(new Piece(shape, o, c.random().nextLong(), c.random().nextInt(4))); if (y == 999) round(p, c, o); }));
	}
	/** The neighbours: each looks for ground of its own that is even enough, its door to the middle. */
	private void round(net.minecraft.structure.StructurePiecesCollector p, Context c, BlockPos o) {
		String[] plan = Annex.plan(shape); if (plan == null) return; int[] b = Vast.box(shape); double R = Math.min(78, Math.max(b[0], (b[4] - b[3]) / 2.0) + 19), a0 = c.random().nextDouble() * 6.283; int n = Integer.parseInt(plan[1]), first = c.random().nextInt(plan.length - 2);
		for (int i = 0; i < n; i++) for (int t = 0; t < 4; t++) {
			double a = a0 + (i + (t == 0 ? 0 : (c.random().nextDouble() - .5) * .5)) * 6.283 / n, k = R + c.random().nextDouble() * 9; int x = o.getX() + (int) Math.round(Math.cos(a) * k), z = o.getZ() + (int) Math.round(Math.sin(a) * k), lo = 999, hi = -999, sum = 0;
			for (int[] q : new int[][] {{0, 0}, {11, 0}, {-11, 0}, {0, 11}, {0, -11}}) { int h = c.chunkGenerator().getHeightInGround(x + q[0], z + q[1], Heightmap.Type.OCEAN_FLOOR_WG, c.world(), c.noiseConfig()); lo = Math.min(lo, h); hi = Math.max(hi, h); sum += h; }
			if (lo < 62 || hi - lo > 9 || Math.abs(sum / 5 - o.getY()) > 26) continue;
			int dx = o.getX() - x, dz = o.getZ() - z; p.addPiece(new Piece("court_annex_" + plan[0] + "_" + plan[2 + (first + i) % (plan.length - 2)], new BlockPos(x, sum / 5, z), c.random().nextLong(), Math.abs(dz) >= Math.abs(dx) ? dz > 0 ? 0 : 2 : dx > 0 ? 3 : 1)); break;
		}
	}
	@Override public StructureType<?> getType() { return WorldGen.COLOSSUS; }

	private static final Map<String, BlockState> STATES = new ConcurrentHashMap<>();
	/** "name[key=value,...]" of ours or minecraft:. */
	public static BlockState state(String s) {
		return STATES.computeIfAbsent(s, k -> {
			int b = k.indexOf('['); String n = b < 0 ? k : k.substring(0, b);
			if (n.equals("air")) return Blocks.CAVE_AIR.getDefaultState();
			Identifier id = n.contains(":") ? Identifier.of(n) : Arachnophobia.id(n);
			if (!Registries.BLOCK.containsId(id)) { System.err.println("[Arachnophobia] FAIL No block " + id); return Blocks.CAVE_AIR.getDefaultState(); } // a wrong name must not stop a world
			BlockState st = Registries.BLOCK.get(id).getDefaultState();
			if (b > 0) for (String kv : k.substring(b + 1, k.length() - 1).split(",")) { int e = kv.indexOf('='); Property<?> p = st.getBlock().getStateManager().getProperty(kv.substring(0, e)); if (p == null) { System.err.println("[Arachnophobia] FAIL no property " + k); continue; } st = with(st, p, kv.substring(e + 1)); }
			return st;
		});
	}
	private static <T extends Comparable<T>> BlockState with(BlockState s, Property<T> p, String v) { java.util.Optional<T> t = p.parse(v); if (t.isEmpty()) System.err.println("[Arachnophobia] FAIL no value " + s + " " + p.getName() + " " + v); return t.map(q -> s.with(p, q)).orElse(s); }
	/** Places a block the way a chunk being born wants it. */
	static void put(StructureWorldAccess w, BlockPos p, BlockState s) {
		w.setBlockState(p, s, Block.NOTIFY_LISTENERS);
		if (s.isOf(Content.BROOD_NEST)) w.scheduleBlockTick(p.toImmutable(), Content.BROOD_NEST, 40);
		if (!s.getFluidState().isEmpty()) w.scheduleFluidTick(p.toImmutable(), s.getFluidState().getFluid(), 0);
		Block b = s.getBlock();
		if (b instanceof net.minecraft.block.PaneBlock || b instanceof net.minecraft.block.WallBlock || b instanceof net.minecraft.block.FenceBlock || b instanceof net.minecraft.block.StairsBlock) w.getChunk(p).markBlockForPostProcessing(p);
	}

	private static final Critter.Species[] FOLK = {Critter.Species.SPINNER, Critter.Species.CHITINSMITH, Critter.Species.HERBALIST, Critter.Species.TRAPPER, Critter.Species.NOMAD, Critter.Species.ELDER};
	public static class Piece extends StructurePiece {
		private final String shape;
		private final long seed;
		private final int cx, cy, cz, turn;
		private Vast vast;
		/** Raised when it is needed, not every time its chunk is read. */
		private Vast vast() { Vast v = vast; if (v == null) vast = v = new Vast(shape, seed); return v; }

		private static BlockBox box(String s, BlockPos o, int turn) {
			int[] b = Vast.box(s); BlockRotation r = BlockRotation.values()[turn]; int e = Court.lean(s) ? Grid.APRON : 0;
			return BlockBox.create(new BlockPos(-b[0] - e, b[1], b[3] - e).rotate(r).add(o), new BlockPos(b[0] + e, b[2], b[4] + e).rotate(r).add(o));
		}
		public Piece(String shape, BlockPos o, long seed, int turn) { super(WorldGen.COLOSSUS_PIECE, 0, box(shape, o, turn)); this.shape = shape; this.seed = seed; this.turn = turn; cx = o.getX(); cy = o.getY(); cz = o.getZ(); }
		public Piece(StructureContext c, NbtCompound n) { super(WorldGen.COLOSSUS_PIECE, n); shape = n.getString("Shape"); seed = n.getLong("Seed"); cx = n.getInt("X"); cy = n.getInt("Y"); cz = n.getInt("Z"); turn = n.getInt("Turn") & 3; }
		@Override protected void writeNbt(StructureContext c, NbtCompound n) { n.putString("Shape", shape); n.putLong("Seed", seed); n.putInt("X", cx); n.putInt("Y", cy); n.putInt("Z", cz); n.putInt("Turn", turn); }
		/** x, y, z of the plan's middle and its turn. */
		public Object[][] chests() { return vast().CHESTS; }
		public int[] origin() { return new int[] {cx, cy, cz, turn}; }
		private BlockPos spot(int x, int y, int z) { return new BlockPos(x, y, z).rotate(BlockRotation.values()[turn]).add(cx, cy, cz); }

		private static boolean soil(BlockState b) { return b.isOpaqueFullCube() && !b.isIn(net.minecraft.registry.tag.BlockTags.LOGS) && !b.isIn(net.minecraft.registry.tag.BlockTags.LEAVES) && !b.isOf(Blocks.RED_MUSHROOM_BLOCK) && !b.isOf(Blocks.BROWN_MUSHROOM_BLOCK) && !b.isOf(Blocks.MUSHROOM_STEM) && !b.isOf(Blocks.PUMPKIN) && !b.isOf(Blocks.MELON); }
		/** Where the land itself ends, under trees and grass; low: give up below it. */
		private static int skin(StructureWorldAccess w, BlockPos.Mutable p, int x, int z, int low) { /* what hangs in the sky above is not the land */ for (int y = Math.min(low + 100, w.getTopY(Heightmap.Type.MOTION_BLOCKING, x, z)); y > low; y--) if (soil(w.getBlockState(p.set(x, y, z)))) return y; return Integer.MIN_VALUE; }
		private static BlockState under(StructureWorldAccess w, BlockPos.Mutable p, int x, int y, int z) { BlockState b = w.getBlockState(p.set(x, y - 2, z)); return soil(b) ? b : Blocks.DIRT.getDefaultState(); }
		/** One column of the land brought to the height of the place, with its own skin on top. */
		private void even(StructureWorldAccess w, BlockPos.Mutable p, int x, int z) {
			int y = skin(w, p, x, z, cy - 40); BlockState top = y == Integer.MIN_VALUE ? Blocks.DIRT.getDefaultState() : w.getBlockState(p.set(x, y, z)); if (y == Integer.MIN_VALUE) y = cy - 40; BlockState under = under(w, p, x, y, z);
			for (int k = y; k > cy; k--) put(w, p.set(x, k, z), Blocks.CAVE_AIR.getDefaultState()); for (int k = y; k < cy; k++) put(w, p.set(x, k, z), under); put(w, p.set(x, cy, z), top); prop(w, p, x, Math.min(y, cy) - 1, z, under);
		}
		/** The land near a place is raised for it and may hang over a slope as a thin shelf: what is under the shelf is filled. */
		private static void prop(StructureWorldAccess w, BlockPos.Mutable p, int x, int from, int z, BlockState with) { int k = from; while (k > from - 9 && !w.getBlockState(p.set(x, k, z)).isAir()) k--; if (k == from - 9) return; for (int n = 0; n < 40 && k > w.getBottomY() && w.getBlockState(p.set(x, k, z)).isReplaceable(); n++, k--) put(w, p, with); }
		/** The land round the place leans towards it and carries its trees along; the nearer, the more. What has fallen off the place lies there. */
		private void blend(StructureWorldAccess w, BlockPos.Mutable p, int x, int z, int lx, int lz, int far) {
			int y = skin(w, p, x, z, cy - 40); if (y == Integer.MIN_VALUE) return; double t = Math.max(0, Math.min(1, (far - 1 + 5 * (Keep.soft(x * .13, 4, z * .13) - .5)) / (Grid.APRON - 3.0))); t = t * t * (3 - 2 * t); int to = (int) Math.round(cy + (y - cy) * t); boolean wet = !w.getFluidState(p.set(x, y + 1, z)).isEmpty(); BlockState top = w.getBlockState(p.set(x, y, z)), under = under(w, p, x, y, z);
			if (to > y) { if (!wet) for (int k = 26; k > 0; k--) move(w, p, x, y + k, to + k, z); for (int k = y; k < to; k++) put(w, p.set(x, k, z), under); put(w, p.set(x, to, z), top); }
			else if (to < y && !wet) { put(w, p.set(x, to, z), top); for (int k = 1; k <= 26 + y - to; k++) move(w, p, x, y + k, to + k, z); } else to = y; if (!wet) prop(w, p, x, Math.min(y, to) - 1, z, under);
			if (wet && to <= y) return; double roll = Dress.hash(seed, x, 7, z), thin = 1 - far / (double) Grid.APRON; int[] door = Vast.door(shape); String[] track = Court.track(shape); double bend = lx - door[0] - 5 * Math.sin((lz - door[2]) * .07);
			if (track != null && lz > door[2] - 20 && Math.abs(bend) < 1.6 + 1.2 * Keep.soft(x * .3, 1, z * .3)) { if (roll < .25 + .65 * thin) { put(w, p.set(x, to, z), state("minecraft:" + track[(int) (roll * 31 % 1 * track.length)])); BlockState on = w.getBlockState(p.set(x, to + 1, z)); if (!on.isAir() && on.isReplaceable()) put(w, p, Blocks.AIR.getDefaultState()); } }
			else if (roll < .07 * thin) { BlockState on = w.getBlockState(p.set(x, to + 1, z)), b = state(Court.litter(shape, Dress.hash(seed, x, 8, z), false)); if (on.isAir() || on.isReplaceable() && on.getFluidState().isEmpty()) if (b.canPlaceAt(w, p)) put(w, p, b); }
		}
		private static void move(StructureWorldAccess w, BlockPos.Mutable p, int x, int from, int to, int z) { if (to > w.getTopYInclusive() || from > w.getTopYInclusive()) return; BlockState b = w.getBlockState(p.set(x, from, z)); if (b.hasBlockEntity()) b = Blocks.AIR.getDefaultState(); if (w.getBlockState(p.set(x, to, z)) != b) put(w, p, b); }
		/** The noise that shapes the land asks with this whether the place is near, and in the next breath how low it sits: it is told the floor, not the cellar. */
		private static final ThreadLocal<Piece> ASKED = new ThreadLocal<>();
		@Override public boolean intersectsChunk(ChunkPos pos, int offset) { boolean yes = super.intersectsChunk(pos, offset); if (yes && Court.land(shape)) ASKED.set(this); return yes; }
		@Override public BlockBox getBoundingBox() { BlockBox b = super.getBoundingBox(); if (ASKED.get() != this) return b; ASKED.remove(); return new BlockBox(b.getMinX() + 28, cy + 1, b.getMinZ() + 28, b.getMaxX() - 28, b.getMaxY(), b.getMaxZ() - 28); }

		@Override
		public void generate(StructureWorldAccess w, StructureAccessor a, ChunkGenerator g, Random random, BlockBox chunk, ChunkPos cp, BlockPos pivot) {
			Vast vast = vast(); BlockBox q = super.getBoundingBox(); BlockPos.Mutable p = new BlockPos.Mutable();
			BlockRotation rot = BlockRotation.values()[turn]; boolean sunk = shape.equals("seacity") || shape.equals("grotto") || deep(shape); if (shape.equals("court_eden")) lift(w, chunk, spot(0, 0, 76));
			int y0 = Math.max(q.getMinY(), w.getBottomY() + 1), y1 = Math.min(q.getMaxY(), w.getTopYInclusive() - 1);
			for (int x = Math.max(q.getMinX(), chunk.getMinX()); x <= Math.min(q.getMaxX(), chunk.getMaxX()); x++) for (int z = Math.max(q.getMinZ(), chunk.getMinZ()); z <= Math.min(q.getMaxZ(), chunk.getMaxZ()); z++) {
				int wx = x - cx, wz = z - cz; // back into the plan
				int lx = switch (turn) { case 1 -> wz; case 2 -> -wx; case 3 -> -wz; default -> wx; }, lz = switch (turn) { case 1 -> -wx; case 2 -> -wz; case 3 -> wx; default -> wz; };
				if (Court.lean(shape)) { int far = vast.away(lx, lz); if (far == 99) continue; if (far > 0) blend(w, p, x, z, lx, lz, far); else if ("ground".equals(vast.at(lx, 0, lz))) even(w, p, x, z); }
				for (int y = y0; y <= y1; y++) {
					String s = vast.at(lx, y - cy, lz);
					if (s == null || s.equals("ground")) continue;
					p.set(x, y, z);
					if (s.charAt(0) == '?') { BlockState old = w.getBlockState(p); if (!old.isAir() && old.getFluidState().isEmpty() && !old.isReplaceable()) continue; s = s.substring(1); }
					if (sunk && !s.contains("waterlogged")) { BlockState st = state(s).rotate(rot); if (st.contains(net.minecraft.state.property.Properties.WATERLOGGED)) { put(w, p, st.with(net.minecraft.state.property.Properties.WATERLOGGED, w.getFluidState(p).isIn(net.minecraft.registry.tag.FluidTags.WATER))); continue; } }
					put(w, p, s.equals("minecraft:cobweb") ? dev.center.arachnophobia.Ware.web(shape, Dress.hash(seed, x, y, z)) : state(s).rotate(rot));
				}
			}
			// trees of the neighbours lean over the border: whatever they dropped into our rooms goes away
			int m = 7;
			for (int x = Math.max(q.getMinX(), chunk.getMinX() - m); x <= Math.min(q.getMaxX(), chunk.getMaxX() + m); x++) for (int z = Math.max(q.getMinZ(), chunk.getMinZ() - m); z <= Math.min(q.getMaxZ(), chunk.getMaxZ() + m); z++) {
				if (x >= chunk.getMinX() && x <= chunk.getMaxX() && z >= chunk.getMinZ() && z <= chunk.getMaxZ()) continue;
				int wx = x - cx, wz = z - cz, lx = switch (turn) { case 1 -> wz; case 2 -> -wx; case 3 -> -wz; default -> wx; }, lz = switch (turn) { case 1 -> -wx; case 2 -> -wz; case 3 -> wx; default -> wz; };
				for (int y = y0; y <= y1; y++) {
					p.set(x, y, z); BlockState old = w.getBlockState(p);
					if (old.isAir() || old.hasBlockEntity()) continue;
					if (Vast.AIR.equals(vast.at(lx, y - cy, lz))) w.setBlockState(p, Blocks.CAVE_AIR.getDefaultState(), Block.NOTIFY_LISTENERS);
				}
			}
			for (Object[] c : vast.CHESTS) { BlockPos at = spot((int) c[0], (int) c[1], (int) c[2]); dev.center.arachnophobia.Ware.chest(w, chunk, Random.create(seed ^ at.asLong()), at, RegistryKey.of(RegistryKeys.LOOT_TABLE, Arachnophobia.id("chests/" + c[3])), shape); }
			int n = 0; for (int[] f : vast.FOLK) mob(w, chunk, who(f[3], n++), spot(f[0], f[1], f[2]));
		}
		/** From the land to Paradise: a column of rising water in a pipe of glass, a ring of gold every sixteen blocks, a basin at its foot. */
		private void lift(StructureWorldAccess w, BlockBox chunk, BlockPos at) {
			var m = w.toServerWorld().getChunkManager(); int foot = Math.max(63, m.getChunkGenerator().getHeightInGround(at.getX(), at.getZ(), Heightmap.Type.OCEAN_FLOOR_WG, w, m.getNoiseConfig())); BlockPos.Mutable p = new BlockPos.Mutable(); BlockState rise = Blocks.BUBBLE_COLUMN.getDefaultState().with(net.minecraft.state.property.Properties.DRAG, false), glass = Blocks.WHITE_STAINED_GLASS.getDefaultState(), gold = state("gilt"), stone = state("cloud_bricks");
			for (int x = -7; x <= 7; x++) for (int z = -7; z <= 7; z++) { int X = at.getX() + x, Z = at.getZ() + z; if (X < chunk.getMinX() || X > chunk.getMaxX() || Z < chunk.getMinZ() || Z > chunk.getMaxZ()) continue; double c = Math.hypot(x, z); if (c > 7.4) continue;
				for (int y = foot - 6; y <= foot + 8; y++) put(w, p.set(X, y, Z), y <= foot ? c < 5.4 && y > foot - 2 && c > 1.5 ? Blocks.WATER.getDefaultState() : c <= 1.5 && y > foot - 2 ? rise : y == foot - 2 && c <= 1.5 ? Blocks.SOUL_SAND.getDefaultState() : stone : y == foot + 1 && c > 5.4 ? gold : c < 7.4 && y > foot + 3 && c > 1.5 && c < 2.6 ? glass : c <= 1.5 ? rise : Blocks.AIR.getDefaultState());
				if (c < 2.6) for (int y = foot + 1; y < cy + 2; y++) { if (c <= 1.5) put(w, p.set(X, y, Z), rise); else if (y > foot + 3) put(w, p.set(X, y, Z), y % 16 == 0 ? gold : glass); }
				if (Math.abs(x) == 5 && Math.abs(z) == 5) for (int y = foot + 1; y < foot + 7; y++) put(w, p.set(X, y, Z), y == foot + 6 ? Blocks.PEARLESCENT_FROGLIGHT.getDefaultState() : Blocks.QUARTZ_PILLAR.getDefaultState()); }
		}
		private static EntityType<?> c(Critter.Species s) { return Arachnophobia.CRITTERS.get(s); }
		private EntityType<?> who(int rank, int i) {
			if (Court.annex(shape)) return switch (rank) { case 1 -> i % 2 == 0 ? c(FOLK[(int) Math.floorMod(seed / 5 + i, 6)]) : EntityType.VILLAGER; case 2 -> c(Critter.Species.SILKGUARD); case 6 -> EntityType.CAT; case 10 -> EntityType.COW; case 11 -> EntityType.SHEEP; case 12 -> EntityType.PIG; case 13 -> c(Critter.Species.ALPACA); case 20 -> i % 2 == 0 ? EntityType.PILLAGER : EntityType.VINDICATOR; case 21 -> EntityType.SKELETON; default -> EntityType.VILLAGER; };
			if (Court.is(shape)) return switch (shape) { // those who keep the court until its lord wakes
				case "court_sand" -> rank == 1 ? EntityType.HUSK : Arachnophobia.type(Kind.SCARAB); case "court_gold", "court_flower" -> c(rank == 1 ? Critter.Species.ROOTWALKER : Critter.Species.THORNLING);
				case "court_star" -> rank == 1 ? EntityType.EVOKER : c(Critter.Species.WRAITH); case "court_knight" -> c(rank == 1 ? Critter.Species.EMPTYARMOR : Critter.Species.GRAVEGUARD); case "court_bone" -> c(rank == 1 ? Critter.Species.GRAVEGUARD : Critter.Species.BONEHOUND);
				case "court_kingdom", "court_titan" -> switch (rank) { case 0 -> EntityType.VILLAGER; case 2 -> c(Critter.Species.SILKGUARD); case 3 -> c(Critter.Species.ROYAL_GOLEM); case 4 -> c(Critter.Species.IRON_COLOSSUS); case 5 -> c(Critter.Species.OBSIDIAN_GOLEM); case 6 -> EntityType.CAT; case 7 -> c(Critter.Species.MOSS_GOLEM); default -> FOLK[i % FOLK.length] == null ? EntityType.VILLAGER : c(FOLK[i % FOLK.length]); };
				case "court_eden" -> c(rank == 1 ? Critter.Species.ANGELGUARD : rank == 2 ? Critter.Species.CHERUB : Critter.Species.ANGEL); case "court_coral" -> rank == 2 ? EntityType.DOLPHIN : rank == 3 ? EntityType.TURTLE : c(Critter.Species.TRITON); case "court_vents" -> rank == 2 ? c(Critter.Species.MANTA) : rank == 3 ? EntityType.DROWNED : c(i % 3 == 0 ? Critter.Species.HERBALIST : Critter.Species.CHITINSMITH); case "court_atlantis" -> c(rank == 2 ? Critter.Species.ABYSSAL : rank == 3 ? Critter.Species.MANTA : rank == 4 ? Critter.Species.WHALE_SHARK : Critter.Species.TRITON); case "court_voidnest" -> c(rank == 1 ? Critter.Species.VOIDWORM : Critter.Species.ENDER_SPIDER); case "court_hang" -> c(rank == 1 ? Critter.Species.SILKGUARD : rank == 2 ? Critter.Species.ELDER : FOLK[i % FOLK.length]);
				case "court_goblin" -> switch (rank) { case 2 -> c(Critter.Species.GOBLINHUNTER); case 3 -> c(Critter.Species.GOBLINCOOK); case 4 -> c(Critter.Species.GOBLINELDER); case 5 -> c(Critter.Species.GOBLINCUB); case 6 -> EntityType.PIG; default -> c(Critter.Species.GOBLINGUARD); };
				case "court_ice" -> c(Critter.Species.WHITE_BEAR); case "court_creeper" -> rank == 1 ? c(Critter.Species.BLOATER) : EntityType.CREEPER; case "court_ender" -> rank == 1 ? c(Critter.Species.VOIDWORM) : EntityType.ENDERMAN; case "court_piglin" -> rank == 2 ? EntityType.HOGLIN : rank == 1 ? EntityType.PIGLIN_BRUTE : EntityType.PIGLIN; case "court_crab" -> c(rank == 1 ? Critter.Species.DECKHAND : Critter.Species.STONECRAB); case "court_wyrm" -> c(rank == 1 ? Critter.Species.ASHKNIGHT : Critter.Species.BONE_SNAKE); case "court_heaven" -> c(rank == 2 ? Critter.Species.CHERUB : rank == 1 ? Critter.Species.ANGELGUARD : Critter.Species.ANGEL); case "court_snow" -> c(Critter.Species.WRAITH); case "court_stocks" -> c(rank == 1 ? Critter.Species.ROTVILLAGER : Critter.Species.ROTWALKER); case "court_forge" -> rank == 1 ? EntityType.WITHER_SKELETON : EntityType.BLAZE; case "court_hell" -> rank == 1 ? EntityType.WITHER_SKELETON : c(Critter.Species.EMBERLING);
				default -> EntityType.SKELETON; };
			if (Realm.is(shape)) {
				java.util.function.Function<Kind, EntityType<?>> k = Arachnophobia.TYPES::get; java.util.function.Function<Critter.Species, EntityType<?>> c = Arachnophobia.CRITTERS::get;
				if (rank >= 120) return c.apply(Critter.Species.values()[Critter.Species.IRON_COLOSSUS.ordinal() + rank - 120]);
				if (rank >= 110) return switch (rank) { case 110 -> EntityType.SHEEP; case 111 -> EntityType.COW; case 112 -> EntityType.CHICKEN; case 113 -> EntityType.PIG; case 114 -> c.apply(Critter.Species.ALPACA); default -> c.apply(Critter.Species.GOOSE); };
				if (rank >= 100) { // cats of the house
					Critter.Species[] all = Critter.Species.values(); int first = Critter.Species.TABBY_CAT.ordinal(), last = Critter.Species.SPIDER_CAT.ordinal(), roll = (int) Math.floorMod(seed / 7 + i * 7919L, 1 << 20);
					Critter.Species[] own = switch (shape) { case "oasis", "bazaar", "camp" -> new Critter.Species[] {Critter.Species.SPHYNX_CAT, Critter.Species.SCORPION_CAT, Critter.Species.CACTUS_CAT, Critter.Species.BANANA_CAT}; case "piles" -> new Critter.Species[] {Critter.Species.SLIME_CAT, Critter.Species.AXOLOTL_CAT, Critter.Species.BOBTAIL_CAT, Critter.Species.SNAIL_CAT}; case "longhouses", "lodge" -> new Critter.Species[] {Critter.Species.PERSIAN_CAT, Critter.Species.MAINE_COON, Critter.Species.STAR_CAT, Critter.Species.FOREST_LYNX}; default -> null; };
					return c.apply(own == null ? all[first + roll % (last - first + 1)] : own[roll % own.length]);
				}
				if (Fort.is(shape)) return switch (rank) {
					case 3 -> c.apply(shape.equals("blackkeep") ? Critter.Species.CHAINED_KING : shape.equals("gallowsyard") ? Critter.Species.NOOSE_CAPTAIN : shape.equals("rookery") ? Critter.Species.CROW_CAPTAIN : shape.equals("slagworks") ? new Critter.Species[] {Critter.Species.AXE_CAPTAIN, Critter.Species.NOOSE_CAPTAIN}[(int) Math.floorMod(seed / 11, 2)] : shape.equals("stockade") ? new Critter.Species[] {Critter.Species.AXE_CAPTAIN, Critter.Species.CROW_CAPTAIN}[(int) Math.floorMod(seed / 11, 2)] : Critter.Species.AXE_CAPTAIN);
					case 2 -> c.apply(Critter.Species.COCOONED); case 1 -> c.apply(i % 2 == 0 ? Critter.Species.SILKCALLER : Critter.Species.FIREBRAND);
					default -> switch (i % 4) { case 0 -> c.apply(Critter.Species.SHIELDBEARER); case 1 -> EntityType.PILLAGER; case 2 -> c.apply(Critter.Species.BOLTSMAN); default -> EntityType.VINDICATOR; };
				};
				if (rank >= 4) return c.apply(Critter.Species.values()[Critter.Species.SPINNER.ordinal() + rank - 4]);
				return switch (shape) {
					case "anthill" -> rank == 3 ? c.apply(Critter.Species.HERCULESBEETLE) : rank == 1 ? k.apply(Kind.STAGBEETLE) : rank == 2 ? k.apply(Kind.WORKER) : k.apply(i % 3 == 2 ? Kind.ANT : Kind.FIREANT);
					case "garden" -> rank == 3 ? c.apply(Critter.Species.SKYQUEEN) : rank == 1 ? c.apply(Critter.Species.STAREWEAVER) : c.apply(i % 2 == 0 ? Critter.Species.RAZORWING : Critter.Species.SPOREWING);
					case "pagoda" -> rank == 3 ? c.apply(Critter.Species.MIRRORKNIGHT) : k.apply(rank == 1 ? Kind.GHOSTMANTIS : i % 3 == 0 ? Kind.MANTIS : Kind.ORCHIDMANTIS);
					case "mastaba" -> rank == 2 ? c.apply(Critter.Species.EMPTYARMOR) : k.apply(rank == 1 ? Kind.STAGBEETLE : Kind.SCARAB);
					case "sunken" -> c.apply(rank == 1 ? Critter.Species.WATERSCORPION : i % 2 == 0 ? Critter.Species.BUBBLE_SPIDER : Critter.Species.WATERSCORPION);
					case "lanternmine" -> rank == 1 ? c.apply(Critter.Species.WHIPSPIDER) : i % 3 == 0 ? c.apply(Critter.Species.SCULKROACH) : c.apply(i % 3 == 1 ? Critter.Species.TAIL_SPIDER : Critter.Species.BONE_SNAKE);
					case "whalers", "wrecks" -> EntityType.DROWNED; case "lighthouse" -> rank == 1 ? c.apply(Critter.Species.WRAITH) : EntityType.DROWNED; case "piratebay" -> rank == 2 ? EntityType.PARROT : rank == 1 ? EntityType.VINDICATOR : i % 2 == 0 ? EntityType.PILLAGER : c.apply(Critter.Species.DECKHAND);
					case "seacity" -> rank == 2 ? EntityType.DROWNED : rank == 1 ? EntityType.GUARDIAN : i % 3 == 0 ? c.apply(Critter.Species.GIANT_SQUID) : EntityType.DROWNED; case "grotto" -> c.apply(rank == 1 ? Critter.Species.OCTOPUS : Critter.Species.SEAHORSE);
					case "icering" -> c.apply(rank == 1 ? Critter.Species.FROSTWIGHT : i % 3 == 0 ? Critter.Species.FROSTWIGHT : Critter.Species.REINDEER);
					case "drowned" -> c.apply(rank == 1 ? Critter.Species.EMPTYARMOR : i % 2 == 0 ? Critter.Species.CROCODILE : Critter.Species.KOMODO);
					case "crater" -> c.apply(rank == 1 ? Critter.Species.DILOPHOSAURUS : rank == 2 ? Critter.Species.TRICERATOPS : rank == 3 ? Critter.Species.COMPSOGNATHUS : Critter.Species.VELOCIRAPTOR);
					case "pride" -> c.apply(rank == 1 ? Critter.Species.GORILLA : i % 3 == 0 ? Critter.Species.TIGER : Critter.Species.LIONESS);
					case "coil" -> rank == 1 ? c.apply(Critter.Species.TWOHEAD_SNAKE) : i % 3 == 0 ? k.apply(Kind.COBRA) : c.apply(Critter.Species.ANACONDA);
					case "viaduct" -> rank == 1 ? c.apply(Critter.Species.BONE_MANTIS) : c.apply(i % 3 == 0 ? Critter.Species.BONE_SNAKE : i % 3 == 1 ? Critter.Species.RIBCRAWLER : Critter.Species.SIXEYE_SPIDER);
					case "pyrefort" -> rank == 1 ? c.apply(Critter.Species.EMBER_PEDE) : i % 4 == 3 ? c.apply(Critter.Species.MAGMAROACH) : k.apply(Kind.FIREANT);
					case "apiary" -> k.apply(rank == 1 ? Kind.HONEYGUARD : i % 3 == 0 ? Kind.HORNET : Kind.HONEYGUARD);
					case "clockwork" -> rank == 3 ? c.apply(Critter.Species.CLOCKMAKER) : rank == 1 ? c.apply(Critter.Species.CRYSTALMAN) : c.apply(i % 2 == 0 ? Critter.Species.VOIDMOTH : Critter.Species.ENDER_SPIDER);
					case "organ" -> rank == 3 ? c.apply(Critter.Species.ORGANIST) : rank == 1 ? c.apply(Critter.Species.STAREWEAVER) : c.apply(i % 2 == 0 ? Critter.Species.SHADOW_SPIDER : Critter.Species.VOIDMOTH);
					case "nautilus" -> rank == 3 ? c.apply(Critter.Species.VOIDHERALD) : rank == 1 ? c.apply(Critter.Species.CRYSTALMAN) : c.apply(i % 2 == 0 ? Critter.Species.VOIDMOTH : Critter.Species.ENDER_SPIDER);
					case "chrysalis" -> rank == 3 ? c.apply(Critter.Species.MOTHQUEEN) : rank == 1 ? c.apply(Critter.Species.STAREWEAVER) : c.apply(i % 2 == 0 ? Critter.Species.VOIDMOTH : Critter.Species.SHADOW_SPIDER);
					case "bed" -> rank == 3 ? c.apply(Critter.Species.ARTHROPLEURA) : rank == 1 ? c.apply(Critter.Species.RIBCRAWLER) : k.apply(i % 3 == 0 ? Kind.HOUSEPEDE : i % 3 == 1 ? Kind.TIGERPEDE : Kind.CENTIPEDE);
					default -> rank == 3 ? c.apply(Critter.Species.HYDRA) : k.apply(rank == 1 ? Kind.SERPENT : i % 2 == 0 ? Kind.COBRA : Kind.VIPER);
				};
			}
			boolean fire = shape.equals("citadel"), bone = shape.equals("titan"), well = shape.equals("well");
			return switch (rank) {
				case 1 -> fire ? Arachnophobia.type(Kind.BELLYMAW) : bone ? Arachnophobia.type(Kind.CENTIPEDE) : Arachnophobia.type(i % 2 == 0 ? Kind.SPINE : Kind.BELLYMAW);
				case 2 -> Arachnophobia.type(Kind.SPIDERLING);
				case 3 -> Arachnophobia.CRITTERS.get(fire ? Critter.Species.ASHLICH : bone ? Critter.Species.HEADSMAN : well ? Critter.Species.BUTCHER : Critter.Species.BRIDE);
				default -> {
					Critter.Species[] all = fire ? new Critter.Species[] {Critter.Species.EMBERLING, Critter.Species.GARGOYLE, Critter.Species.NETHER_SPIDER, Critter.Species.GRAVEGUARD, Critter.Species.LAVA_SPIDER, Critter.Species.SLAGGOLEM} : bone ? new Critter.Species[] {Critter.Species.BONEHOUND, Critter.Species.BONE_SPIDER, Critter.Species.GHOUL, Critter.Species.WRAITH}
						: well ? new Critter.Species[] {Critter.Species.SILK_SPIDER, Critter.Species.LURKER, Critter.Species.VENOM_SPIDER, Critter.Species.COCOONED, Critter.Species.WATCHER} : new Critter.Species[] {Critter.Species.WEBPRIEST, Critter.Species.WRAITH, Critter.Species.GRAVEGUARD, Critter.Species.PLAGUEMONK, Critter.Species.BLOOD_SPIDER, Critter.Species.COCOONED};
					yield Arachnophobia.CRITTERS.get(all[i % all.length]);
				}
			};
		}
		private void mob(StructureWorldAccess w, BlockBox chunk, EntityType<?> type, BlockPos at) {
			if (!chunk.contains(at) || !(type.create(w.toServerWorld(), SpawnReason.STRUCTURE) instanceof MobEntity m)) return;
			m.refreshPositionAndAngles(at.getX() + .5, at.getY(), at.getZ() + .5, (at.getX() * 31 + at.getZ() * 17) % 360, 0);
			m.setPersistent();
			if (!(m instanceof SpiderMob)) m.initialize(w, w.getLocalDifficulty(at), SpawnReason.STRUCTURE, null);
			if (m instanceof Critter c && c.species == Critter.Species.CHAINED_KING) c.addCommandTag(dev.center.arachnophobia.Banner.CAPTIVE);
			w.spawnEntityAndPassengers(m);
		}
	}
}
