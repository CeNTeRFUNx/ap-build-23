package dev.center.arachnophobia.world;

import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import dev.center.arachnophobia.Arachnophobia;
import dev.center.arachnophobia.BiomeBlocks;
import dev.center.arachnophobia.Content;
import dev.center.arachnophobia.Kind;
import dev.center.arachnophobia.SpiderBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.PillarBlock;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.structure.StructureContext;
import net.minecraft.structure.StructurePiece;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.structure.Structure;
import net.minecraft.world.gen.structure.StructureType;

/** Things on the horizon of the Smouldering Wilds: a hollow giant tree, a cocoon tower, a hollow hill, a thorn maze. */
public class Landmark extends Structure {
	public static final MapCodec<Landmark> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(configCodecBuilder(i), Codec.STRING.fieldOf("shape").forGetter(s -> s.shape)).apply(i, Landmark::new));
	private final String shape;
	public Landmark(Config config, String shape) { super(config); this.shape = shape; }

	@Override
	protected Optional<StructurePosition> getStructurePosition(Context c) {
		int x = c.chunkPos().getCenterX(), z = c.chunkPos().getCenterZ(), lo = 999, hi = -999, r = shape.equals("tree") ? 4 : 14;
		for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) { int h = c.chunkGenerator().getHeightInGround(x + a * r, z + b * r, Heightmap.Type.OCEAN_FLOOR_WG, c.world(), c.noiseConfig()); lo = Math.min(lo, h); hi = Math.max(hi, h); }
		if (lo < 60 || hi - lo > 14) return Optional.empty();
		BlockPos at = new BlockPos(x, (lo + hi) / 2, z);
		return Optional.of(new StructurePosition(at, p -> p.addPiece(new Piece(shape, at, c.random().nextLong()))));
	}
	@Override public StructureType<?> getType() { return WorldGen.LANDMARK; }

	/** Every block is a function of its place, so chunks may be built in any order. */
	public static class Piece extends StructurePiece {
		private final String shape;
		private final long seed;
		private final int cx, cy, cz;

		private static BlockBox box(String s, BlockPos o) {
			int r = switch (s) { case "tree" -> 22; case "tower" -> 14; case "hill" -> 24; default -> 23; }, up = switch (s) { case "tree" -> 62; case "tower" -> 52; case "hill" -> 18; default -> 9; };
			return new BlockBox(o.getX() - r, o.getY() - 9, o.getZ() - r, o.getX() + r, o.getY() + up, o.getZ() + r);
		}
		Piece(String shape, BlockPos o, long seed) { super(WorldGen.LANDMARK_PIECE, 0, box(shape, o)); this.shape = shape; this.seed = seed; cx = o.getX(); cy = o.getY(); cz = o.getZ(); }
		public Piece(StructureContext c, NbtCompound n) { super(WorldGen.LANDMARK_PIECE, n); shape = n.getString("Shape"); seed = n.getLong("Seed"); cx = n.getInt("X"); cy = n.getInt("Y"); cz = n.getInt("Z"); }
		@Override protected void writeNbt(StructureContext c, NbtCompound n) { n.putString("Shape", shape); n.putLong("Seed", seed); n.putInt("X", cx); n.putInt("Y", cy); n.putInt("Z", cz); }

		private double hash(int x, int y, int z) { long h = seed ^ x * 0x9E3779B97F4A7C15L ^ y * 0xC2B2AE3D27D4EB4FL ^ z * 0x165667B19E3779F9L; h ^= h >>> 32; h *= 0xD6E8FEB86659FD93L; h ^= h >>> 32; h *= 0xD6E8FEB86659FD93L; h ^= h >>> 32; return (h >>> 11) * 0x1.0p-53; }
		private static BlockState b(String n) { return BiomeBlocks.get(n).getDefaultState(); }
		private static BlockState leaf(Block l) { return l.getDefaultState().with(LeavesBlock.PERSISTENT, true); }
		private static final BlockState AIR = Blocks.CAVE_AIR.getDefaultState();
		private static BlockState nest(int who) { return Content.BROOD_NEST.getDefaultState().with(SpiderBlocks.Nest.WHO, who); }
		private static BlockState altar(int boss) { return Content.ALTAR.getDefaultState().with(SpiderBlocks.Altar.BOSS, boss); }

		@Override
		public void generate(StructureWorldAccess w, StructureAccessor a, ChunkGenerator g, Random random, BlockBox chunk, ChunkPos cp, BlockPos pivot) {
			BlockBox q = getBoundingBox();
			BlockPos.Mutable p = new BlockPos.Mutable();
			for (int x = Math.max(q.getMinX(), chunk.getMinX()); x <= Math.min(q.getMaxX(), chunk.getMaxX()); x++) for (int z = Math.max(q.getMinZ(), chunk.getMinZ()); z <= Math.min(q.getMaxZ(), chunk.getMaxZ()); z++) for (int y = q.getMinY(); y <= q.getMaxY(); y++) {
				int dx = x - cx, dy = y - cy, dz = z - cz;
				BlockState s = switch (shape) { case "tree" -> tree(dx, dy, dz); case "tower" -> tower(dx, dy, dz); case "hill" -> hill(dx, dy, dz); default -> maze(dx, dy, dz); };
				if (s == null) continue;
				p.set(x, y, z);
				if (s.getBlock() instanceof LeavesBlock && !w.isAir(p)) continue;
				if ((s.getBlock() instanceof dev.center.arachnophobia.Ware.Web) && !w.isAir(p) && !shape.equals("hill")) continue;
				w.setBlockState(p, s, Block.NOTIFY_LISTENERS);
			}
			switch (shape) {
				case "tree" -> { chest(w, chunk, 1, 1, 0, "garden"); chest(w, chunk, -1, 37, 0, "treasury"); }
				case "tower" -> { chest(w, chunk, 5, 1, 0, "larder"); chest(w, chunk, -5, 9, 0, "library"); chest(w, chunk, 5, 17, 0, "alchemy"); chest(w, chunk, -5, 25, 0, "armory"); chest(w, chunk, 0, 33, 5, "arena"); chest(w, chunk, 0, 33, -5, "treasury"); }
				case "hill" -> { chest(w, chunk, 6, -3, 6, "mine"); chest(w, chunk, -7, -3, 4, "nest"); chest(w, chunk, 0, -3, -9, "treasury"); }
				default -> { chest(w, chunk, 2, 1, 2, "arena"); chest(w, chunk, -2, 1, -2, "treasury"); chest(w, chunk, 18, 1, -18, "traps"); chest(w, chunk, -18, 1, 18, "garden"); }
			}
		}
		private void chest(StructureWorldAccess w, BlockBox chunk, int x, int y, int z, String loot) { dev.center.arachnophobia.Ware.chest(w, chunk, Random.create(seed ^ x * 31L + z * 17L + y), new BlockPos(cx + x, cy + y, cz + z), RegistryKey.of(RegistryKeys.LOOT_TABLE, Arachnophobia.id("chests/" + loot)), "web"); }

		/** Hollow trunk with a winding stair of planks, roots, five crowns, a web house at the top. */
		private BlockState tree(int x, int y, int z) {
			double d = Math.hypot(x, z), a = Math.atan2(z, x), t = Math.max(0, y) / 44.0, r = 5.2 - 1.5 * t + (y < 7 ? (7 - y) * .32 * (1 + .8 * Math.cos(a * 5 + seed % 7)) : 0) + .35 * Math.sin(a * 7 + y * .22);
			BlockState log = Content.GLOAMWOOD_LOG.getDefaultState(), wood = Content.GLOAMWOOD_PLANKS.getDefaultState();
			if (y < 0) return d < r + (-y) * .25 && hash(x, y, z) > .12 * -y ? log : null;
			if (y <= 44) {
				if (d <= r) {
					if (y == 0) return d < 3 ? wood : log;
					boolean door = Math.abs(z) <= 1 && x > 0 && y >= 1 && y <= 3;
					if (door) return AIR;
					if (y >= 36 && y <= 40 && Math.abs(a - Math.PI * .5) < .5) return AIR; // the way out onto the platform
					if (d > 2.9) return y > 6 && hash(x, y / 2, z) < .012 ? b("ember_lamp") : log;
					if (y == 36) return Math.floorMod((int) Math.floor((a + Math.PI) / (Math.PI / 4)), 8) == Math.floorMod(y, 8) || Math.floorMod((int) Math.floor((a + Math.PI) / (Math.PI / 4)), 8) == Math.floorMod(y + 1, 8) ? AIR : wood;
					if (y < 36) { // eight steps to a turn
						int s = Math.floorMod((int) Math.floor((a + Math.PI) / (Math.PI / 4)), 8);
						if (d < .8) return log;
						return s == Math.floorMod(y, 8) ? wood : hash(x, y, z) < .02 ? dev.center.arachnophobia.Ware.web("web", hash(x, y + 5, z)) : AIR;
					}
					return y == 41 && d < 1 ? b("ember_lamp") : AIR;
				}
				if (y == 35 && d <= 8.5) return wood;
				if (y == 36 && d > 7.6 && d <= 8.5 && Math.floorMod((int) (a * 6), 2) == 0) return log;
				if (y == 36 && d > 6.5 && d < 7.5 && hash(x, 1, z) < .10) return hash(x, 2, z) < .4 ? nest(0) : Content.EGG_SAC.getDefaultState();
			}
			for (int i = 0; i < 6; i++) { // boughs and crowns
				double b = i * 1.047 + seed % 5, h = 24 + (i * 7) % 18, l = 13 + i % 3 * 2, bx = Math.cos(b) * l, bz = Math.sin(b) * l;
				double u = (x * Math.cos(b) + z * Math.sin(b)) / l;
				if (u > .2 && u < 1) { double yy = h + u * u * 6, off = Math.hypot(x - bx * u, z - bz * u); if (Math.hypot(off, y - yy) < 1.7 - u * .8) return log.with(PillarBlock.AXIS, Math.abs(bx) > Math.abs(bz) ? Direction.Axis.X : Direction.Axis.Z); }
				if (crown(x - bx, y - h - 7, z - bz, 7.5, 3.6)) return hang(x, y, z, y - h - 7 < -1);
			}
			if (crown(x, y - 48, z, 13, 6)) return hang(x, y, z, y < 45);
			return null;
		}
		private boolean crown(double x, double y, double z, double r, double h) { double d = (x * x + z * z) / (r * r) + (y > 0 ? y * y / (h * h) : y * y / (h * h * .25)); return d < 1 - .35 * hash((int) Math.floor(x + 900), (int) y, (int) Math.floor(z + 900)); }
		private BlockState hang(int x, int y, int z, boolean under) { double h = hash(x, y, z); return under && h < .10 ? Content.COCOON.getDefaultState() : under && h < .22 ? dev.center.arachnophobia.Ware.web("web", hash(x, y + 5, z)) : h > .985 ? b("ember_lamp") : leaf(Content.GLOAMWOOD_LEAVES); }

		/** Five floors of brick wrapped in silk; the ladder of silk goes up the wall, the altar waits under the open roof. */
		private BlockState tower(int x, int y, int z) {
			double d = Math.hypot(x, z), a = Math.atan2(z, x), swell = 9 + 1.6 * Math.sin(y * .16), ring = Math.abs(Math.sin(a * 5 + y * .28));
			BlockState brick = hash(x, y, z) < .16 ? b("cracked_cinder_bricks") : b("cinder_bricks");
			if (y < 0) return d < 9 ? brick : null;
			if (y > 40) return d < swell + 1 && d > swell - 2 && y < 44 + 5 * Math.abs(Math.cos(a * 3)) ? b("cinder_pillar") : null;
			if (d > swell) { if (d < swell + 1.3 && ring < .16) return Content.SILK_BLOCK.getDefaultState(); return d < swell + 2.4 && hash(x, y, z) < .05 ? dev.center.arachnophobia.Ware.web("web", hash(x, y + 5, z)) : null; }
			if (d > swell - 1.4) { if (y >= 1 && y <= 4 && x > 0 && Math.abs(z) <= 1) return AIR; return y % 8 >= 3 && y % 8 <= 5 && Math.abs(Math.sin(a * 4)) < .16 ? dev.center.arachnophobia.Ware.web("web", hash(x, y + 5, z)) : brick; }
			int floor = Math.floorMod(y, 8);
			boolean stair = d > 4.2 && y < 32;
			if (stair) { double turn = Math.floorMod((long) Math.floor((a + Math.PI) / (2 * Math.PI) * 16), 16L) / 2.0; int step = (int) Math.floor(turn); if (floor == step && z > -20 && d > 5.4) return b("cinder_bricks"); if (d > 5.4 && (floor > step && floor <= step + 4 || floor + 8 <= step + 4)) return AIR; }
			if (floor == 0 && y <= 32) return ((x ^ z) & 1) == 0 ? b("polished_cinder") : b("cinder_bricks");
			if (y == 33 && x == 0 && z == 0) return altar(1);
			if (y < 32 && floor == 1 && d < 4) { if (x == 0 && z == 0) return nest(1); if (hash(x, y, z) < .10) return Content.EGG_SAC.getDefaultState(); }
			if (y < 40 && floor == 7) { double h = hash(x, y, z); if (h < .07) return b("ember_lamp"); if (h < .20) return Content.COCOON.getDefaultState(); }
			return AIR;
		}

		/** From outside a green mound; inside a hall of crystals around a sunken floor. */
		private BlockState hill(int x, int y, int z) {
			double d = Math.hypot(x, z), out = 13 * Math.sqrt(Math.max(0, 1 - d * d / 520)) + 1.3 * Math.sin(x * .31) * Math.cos(z * .27), in = 11 * Math.sqrt(Math.max(0, 1 - d * d / 330));
			if (d <= 22 && y > out && y - 1 <= out && y > 0) { double h = hash(x, 3, z); return h < .22 ? b("shard_grass") : h < .26 ? b("prism_orchid") : null; }
			if (d > 22.8 || y > out) return null;
			if (y < -4) return y == -5 && d < 18 ? b("geode_rock") : null;
			boolean way = Math.abs(z) <= 1.5 && x > 12 && y >= -3 + Math.max(0, (x - 13) / 3) && y <= 1 + Math.max(0, (x - 13) / 3);
			if (way) return AIR;
			if (y == -4 && d < 18) return hash(x, 0, z) < .5 ? b("crystal_moss") : b("geode_rock");
			if (y < in && d < 18) {
				double h = hash(x, 7, z);
				if (y == -3 && x == 0 && z == 0) return altar(8);
				if (h < .035 && d > 4) { int l = (int) (h * 200) + 1; if (y < -3 + l) return b(h < .012 ? "rose_crystal" : "prism_crystal"); }
				if (h > .965 && d > 3) { int l = (int) ((1 - h) * 170) + 1; if (y > in - 1.5 - l) return b(h > .985 ? "prism_lamp" : "prism_crystal"); }
				if (y == -3 && h > .5 && h < .508) return nest(4);
				return AIR;
			}
			return y > out - 1 ? hash(x >> 1, 4, z >> 1) < .75 ? b("crystal_moss") : b("geode_rock") : y > out - 3 ? Content.WEBBED_SOIL.getDefaultState() : b("geode_rock");
		}

		/** Living walls four high, every way leads to the middle sooner or later. */
		private BlockState maze(int x, int y, int z) {
			if (Math.abs(x) > 22 || Math.abs(z) > 22) return null;
			if (y < 0) return y > -4 ? Content.WEBBED_SOIL.getDefaultState() : null;
			int m = Math.max(Math.abs(x), Math.abs(z));
			if (y == 0) return m < 6 ? b("cinder_bricks") : hash(x, 0, z) < .3 ? b("ember_moss") : Content.WEBBED_SOIL.getDefaultState();
			if (m <= 5) { if (y == 1 && x == 0 && z == 0) return altar(7); if (m == 5 && !(x == 0 || z == 0) || Math.abs(x) == 4 && Math.abs(z) == 4) return y < 6 ? b("cinder_pillar") : y == 6 ? b("ember_lamp") : AIR; return AIR; }
			int gx = x + 22, gz = z + 22; // cells of four: one of wall, three of path
			boolean px = gx % 4 == 0, pz = gz % 4 == 0;
			boolean wall = px || pz;
			if (wall && m < 22 && px != pz) { // binary tree: every cell opens north or west, plus a few extra holes
				int i = gx / 4, j = gz / 4; boolean west = hash(i, 50, j) < .5;
				if (px && west || pz && !west || hash(i, px ? 51 : 52, j) < .22) wall = false;
				if (px && j == 0 || pz && i == 0) wall = false;
			}
			if (m == 22) wall = !(Math.abs(z) <= 1 && x > 0) && !(Math.abs(z) <= 1 && x < 0);
			if (wall) { if (y > 5) return null; double h = hash(x, y, z); return y == 5 && h < .5 ? AIR : h < .07 ? Content.COCOON.getDefaultState() : h < .13 ? b("ember_lamp") : leaf(BiomeBlocks.get("emberwood_leaves")); }
			double h = hash(x, 9, z);
			return y == 1 && h < .012 ? nest(0) : y <= 2 && h > .97 ? dev.center.arachnophobia.Ware.web("web", hash(x, y + 5, z)) : AIR;
		}
	}
}
