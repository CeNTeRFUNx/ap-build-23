package dev.center.arachnophobia.world;

import dev.center.arachnophobia.Arachnophobia;
import dev.center.arachnophobia.Critter;
import dev.center.arachnophobia.Kind;
import dev.center.arachnophobia.Omens;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;

/** What the insects dug under the overworld: smooth galleries, halls between them, each people with its own lining. Runs once per chunk before anything else. */
public class Warren extends Feature<DefaultFeatureConfig> {
	public Warren() { super(DefaultFeatureConfig.CODEC); }
	private record Home(String[] wall, String floor, String lamp, String[] grow, String[] hang, String loot) { }
	private static Home h(String wall, String floor, String lamp, String grow, String hang, String loot) { return new Home(wall.split(" "), floor, lamp, grow.split(" "), hang.split(" "), loot); }
	private static final Home[] HOMES = {
		h("formic_rock formic_soil nursery_comb", "formic_soil", "formic_lamp", "formic_sprout minecraft:brown_mushroom formic_sprout egg_sac", "minecraft:hanging_roots", "larder"),
		h("silkstone webbed_silkstone silk_block", "webbed_soil", "silk_lamp", "gloom_grass web_fern minecraft:cobweb egg_sac gloom_grass", "minecraft:cobweb", "nest"),
		h("honey_rock honeycomb_wall wax_block", "wax_soil", "honey_lamp", "honey_grass wax_flower honey_grass", "minecraft:cobweb", "larder"),
		h("minecraft:rooted_dirt minecraft:moss_block minecraft:mossy_cobblestone", "minecraft:moss_block", "mire_lamp", "glow_sprouts minecraft:fern night_fern minecraft:azalea minecraft:moss_carpet", "minecraft:hanging_roots", "garden"),
		h("spore_rock spore_loam giant_cap", "spore_loam", "spore_lamp", "spore_grass spore_cup minecraft:red_mushroom spore_grass", "minecraft:hanging_roots", "alchemy"),
		h("fossil_rock fossil_cobble minecraft:bone_block", "fossil_soil", "marrow_lamp", "grave_grass bone_stalk grave_fern", "minecraft:pointed_dripstone[vertical_direction=down]", "crypt")};

	private static double noise(long s, double x, double y, double z) {
		int a = (int) Math.floor(x), b = (int) Math.floor(y), c = (int) Math.floor(z); double u = x - a, v = y - b, w = z - c, o = 0; u = u * u * (3 - 2 * u); v = v * v * (3 - 2 * v); w = w * w * (3 - 2 * w);
		for (int i = 0; i < 8; i++) o += Dress.hash(s, a + (i & 1), b + (i >> 1 & 1), c + (i >> 2)) * ((i & 1) == 1 ? u : 1 - u) * ((i >> 1 & 1) == 1 ? v : 1 - v) * ((i >> 2) == 1 ? w : 1 - w);
		return o;
	}
	/** Below zero is air. */
	private static double field(long s, int x, int y, int z) {
		double a = noise(s ^ 11, x / 36., y / 24., z / 36.) - .5, b = noise(s ^ 23, x / 36., y / 24., z / 36.) - .5, g = noise(s ^ 5, x / 170., 0, z / 170.);
		double d = Math.hypot(a, b) - (.040 + .05 * noise(s ^ 7, x / 60., y / 40., z / 60.)) + Math.max(0, .42 - g) * 1.6;
		int cx = Math.floorDiv(x, 64), cz = Math.floorDiv(z, 64);
		for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) { double[] k = y < -58 ? deep(s, cx + i, cz + j) : hall(s, cx + i, cz + j); if (k == null) continue; double q = Math.sqrt(Math.pow((x - k[0]) / k[3], 2) + Math.pow((y - k[1]) / (k[3] * (y < k[1] ? .34 : .62)), 2) + Math.pow((z - k[2]) / k[3], 2)) - 1 + .22 * (noise(s ^ 9, x / 7., y / 7., z / 7.) - .5); d = Math.min(d, q * .16); }
		return d;
	}
	/** x, y, z, radius of the hall of a cell of 64 by 64, or null. */
	private static double[] hall(long s, int cx, int cz) { if (Dress.hash(s, cx, 1, cz) > .62) return null; return new double[] {cx * 64 + 16 + Dress.hash(s, cx, 2, cz) * 32, -44 + Dress.hash(s, cx, 3, cz) * 62, cz * 64 + 16 + Dress.hash(s, cx, 4, cz) * 32, 10 + Dress.hash(s, cx, 5, cz) * 7}; }
	/** The halls of a deeper world. */
	private static double[] deep(long s, int cx, int cz) { double[] k = hall(s ^ 0x5DEE7L, cx, cz); if (k != null) { k[1] = -112 + (k[1] + 44) * .6; k[3] += 2; } return k; }
	/** Middle of the hall nearest to the origin, for the tests. */
	public static BlockPos anyHall(long s, int cx) { for (int i = cx; i < cx + 40; i++) { double[] k = hall(s, i, 2); if (k != null && k[1] < 0 && noise(s ^ 5, k[0] / 170., 0, k[2] / 170.) > .45) return BlockPos.ofFloored(k[0], k[1], k[2]); } return null; }
	private static Home home(long s, int x, int z) { return HOMES[(int) (Dress.hash(s, Math.floorDiv(x + (int) (18 * Math.sin(z * .04)), 128), 77, Math.floorDiv(z + (int) (18 * Math.sin(x * .04)), 128)) * HOMES.length)]; }

	/** What it costs, for the tests. */
	public static final java.util.concurrent.atomic.AtomicLong NANOS = new java.util.concurrent.atomic.AtomicLong(), CHUNKS = new java.util.concurrent.atomic.AtomicLong();
	@Override public boolean generate(FeatureContext<DefaultFeatureConfig> c) { Depths.lay(c.getWorld(), c.getOrigin(), c.getRandom()); long t = System.nanoTime(); boolean b = grow(c); NANOS.addAndGet(System.nanoTime() - t); CHUNKS.incrementAndGet(); return b; }
	private boolean grow(FeatureContext<DefaultFeatureConfig> c) {
		StructureWorldAccess w = c.getWorld(); if (!w.toServerWorld().getGameRules().getBoolean(Omens.CAVES)) return false;
		int x0 = c.getOrigin().getX() & ~15, z0 = c.getOrigin().getZ() & ~15, lo = w.getBottomY() < -64 ? -118 : -54, NY = lo < -60 ? 43 : 27; long s = w.getSeed(); Random r = c.getRandom(); BlockPos.Mutable p = new BlockPos.Mutable(), q = new BlockPos.Mutable();
		double[] g = new double[5 * 5 * NY]; double min = 9; for (int i = 0; i < 5; i++) for (int j = 0; j < 5; j++) for (int k = 0; k < NY; k++) { double v = field(s, x0 + i * 4, lo + k * 4, z0 + j * 4); g[(i * 5 + j) * NY + k] = v; min = Math.min(min, v); }
		if (min > .05) return false;
		boolean any = false; java.util.BitSet dug = new java.util.BitSet(16 * 16 * NY * 4); int H = (NY - 1) * 4;
		for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) {
			int top = Math.min(lo + H, w.getTopY(Heightmap.Type.OCEAN_FLOOR_WG, x0 + x, z0 + z) - 9) - lo; int i = x >> 2, j = z >> 2; double fx = (x & 3) / 4., fz = (z & 3) / 4.; Home home = home(s, x0 + x, z0 + z);
			for (int y = 0; y < top; y++) {
				int k = y >> 2; double fy = (y & 3) / 4., d = 0; for (int e = 0; e < 8; e++) d += g[((i + (e & 1)) * 5 + j + (e >> 1 & 1)) * NY + k + (e >> 2)] * ((e & 1) == 1 ? fx : 1 - fx) * ((e >> 1 & 1) == 1 ? fz : 1 - fz) * ((e >> 2) == 1 ? fy : 1 - fy);
				if (d > .034) continue; p.set(x0 + x, lo + y, z0 + z); BlockState was = w.getBlockState(p); if (!was.isIn(BlockTags.OVERWORLD_CARVER_REPLACEABLES) || !was.getFluidState().isEmpty()) continue;
				if (d < 0) { boolean wet = false; for (Direction f : Direction.values()) wet |= !w.getFluidState(q.set(p, f)).isEmpty(); if (!wet) { w.setBlockState(p, Blocks.CAVE_AIR.getDefaultState(), Block.NOTIFY_LISTENERS); dug.set((x * 16 + z) * H + y); any = true; continue; } }
				double n = noise(s ^ 31, (x0 + x) / 9., (lo + y) / 6., (z0 + z) / 9.); if (n < .34 && d >= 0) continue; w.setBlockState(p, Colossus.state(home.wall[n > .72 ? 2 : n > .55 ? 1 : 0]), Block.NOTIFY_LISTENERS);
			}
		}
		if (!any) return false;
		for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) { Home home = home(s, x0 + x, z0 + z); for (int y = 1; y < H - 1; y++) { int at = (x * 16 + z) * H + y; if (!dug.get(at)) continue; boolean floor = !dug.get(at - 1), roof = !dug.get(at + 1); if (!floor && !roof) continue; p.set(x0 + x, lo + y, z0 + z);
			if (floor) { q.set(p, Direction.DOWN); if (!w.getBlockState(q).isSolidBlock(w, q)) continue; double n = noise(s ^ 41, (x0 + x) / 11., y / 5., (z0 + z) / 11.); if (n > .36) w.setBlockState(q, Colossus.state(home.floor), Block.NOTIFY_LISTENERS); if (r.nextFloat() < (n > .5 ? .30f : .05f)) { BlockState b = Colossus.state(home.grow[r.nextInt(home.grow.length)]); if (b.canPlaceAt(w, p)) w.setBlockState(p, b, Block.NOTIFY_LISTENERS); } }
			else { q.set(p, Direction.UP); if (!w.getBlockState(q).isSolidBlock(w, q)) continue; int t = r.nextInt(100); if (t < 2) w.setBlockState(q, Colossus.state(home.lamp), Block.NOTIFY_LISTENERS); else if (t < 9) { BlockState b = Colossus.state(home.hang[r.nextInt(home.hang.length)]); if (b.canPlaceAt(w, p)) w.setBlockState(p, b, Block.NOTIFY_LISTENERS); } } } }
		for (double[] k : new double[][] {hall(s, Math.floorDiv(x0, 64), Math.floorDiv(z0, 64)), lo < -60 ? deep(s, Math.floorDiv(x0, 64), Math.floorDiv(z0, 64)) : null}) // the middle of a hall: somebody lives here, and he keeps something
		if (k != null && (int) k[0] >> 4 == x0 >> 4 && (int) k[2] >> 4 == z0 >> 4) {
			BlockPos m = floor(w, (int) k[0], (int) k[1], (int) k[2]); if (m != null) { Home home = home(s, m.getX(), m.getZ()); if (r.nextInt(3) != 0) dev.center.arachnophobia.Ware.chest(w, new BlockBox(m), r, m, RegistryKey.of(RegistryKeys.LOOT_TABLE, Arachnophobia.id("chests/" + home.loot)), "web");
				int who = java.util.Arrays.asList(HOMES).indexOf(home); for (int i = 0; i < 3 + r.nextInt(3); i++) { BlockPos b = floor(w, m.getX() + r.nextBetween(-5, 5), (int) k[1], m.getZ() + r.nextBetween(-5, 5)); if (b != null && b.getX() >> 4 == x0 >> 4 && b.getZ() >> 4 == z0 >> 4) mob(w, who(who, i, r), b); } }
		}
		return true;
	}
	private static BlockPos floor(StructureWorldAccess w, int x, int y, int z) { BlockPos.Mutable p = new BlockPos.Mutable(x, y, z); if (!w.isAir(p)) return null; for (int i = 0; i < 14; i++) { p.move(0, -1, 0); if (w.getBlockState(p).isSolidBlock(w, p)) return p.up().toImmutable(); } return null; }
	private static EntityType<?> who(int home, int i, Random r) {
		return switch (home) {
			case 0 -> Arachnophobia.type(i % 3 == 0 ? Kind.FIREANT : Kind.ANT); case 1 -> i % 2 == 0 ? Arachnophobia.CRITTERS.get(Critter.Species.SILK_SPIDER) : Arachnophobia.type(Kind.SPIDERLING);
			case 2 -> Arachnophobia.type(Kind.HONEYGUARD); case 3 -> Arachnophobia.CRITTERS.get(i % 2 == 0 ? Critter.Species.CAVECRICKET : Critter.Species.WHIPSPIDER);
			case 4 -> Arachnophobia.CRITTERS.get(i == 0 && r.nextInt(3) == 0 ? Critter.Species.SPOREHERMIT : i % 2 == 0 ? Critter.Species.SPOREANT : Critter.Species.BLOATER); default -> Arachnophobia.CRITTERS.get(i % 2 == 0 ? Critter.Species.BONE_SPIDER : Critter.Species.GHOUL); };
	}
	private static void mob(StructureWorldAccess w, EntityType<?> type, BlockPos at) { if (type == null || !(type.create(w.toServerWorld(), SpawnReason.STRUCTURE) instanceof MobEntity m)) return; m.refreshPositionAndAngles(at.getX() + .5, at.getY(), at.getZ() + .5, w.getRandom().nextFloat() * 360, 0); w.spawnEntityAndPassengers(m); }
}
