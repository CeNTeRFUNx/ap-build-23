package dev.center.arachnophobia.world;

import java.util.HashMap;
import java.util.Map;

import dev.center.arachnophobia.Arachnophobia;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;

/**
 * 3.0: what lies under the old bottom of the worlds. Under the overworld (-65 to -256) four belts: dark slate, crystal, basalt, and the core with its sea of fire.
 * Under the Nether (-1 to -128) the Abyss. Everything is arithmetic of the seed and the place, so chunks of an old world get the same as new ones when they are loaded.
 */
public final class Depths {
	private Depths() { }
	public static final int LOW = -256, FIRE = -243, HELL = -128, LAKE = -106;
	/** What it costs, for the tests. */
	public static final java.util.concurrent.atomic.AtomicLong NANOS = new java.util.concurrent.atomic.AtomicLong(), CHUNKS = new java.util.concurrent.atomic.AtomicLong();

	private static double h(long s, int x, int y, int z) { long q = s ^ x * 0x9E3779B97F4A7C15L ^ y * 0xC2B2AE3D27D4EB4FL ^ z * 0x165667B19E3779F9L; q ^= q >>> 32; q *= 0xD6E8FEB86659FD93L; q ^= q >>> 32; q *= 0xD6E8FEB86659FD93L; q ^= q >>> 32; return (q >>> 11) * 0x1.0p-53; }
	static double n(long s, double x, double y, double z) {
		int a = (int) Math.floor(x), b = (int) Math.floor(y), c = (int) Math.floor(z); double u = x - a, v = y - b, w = z - c; u = u * u * (3 - 2 * u); v = v * v * (3 - 2 * v); w = w * w * (3 - 2 * w); double o = 0;
		for (int i = 0; i < 8; i++) o += h(s, a + (i & 1), b + (i >> 1 & 1), c + (i >> 2)) * ((i & 1) == 1 ? u : 1 - u) * ((i >> 1 & 1) == 1 ? v : 1 - v) * ((i >> 2) == 1 ? w : 1 - w); return o;
	}
	private static final Map<String, BlockState> NAMES = new HashMap<>();
	private static synchronized BlockState b(String n) { return NAMES.computeIfAbsent(n, Colossus::state); }
	private static BlockState[] row(String s) { String[] k = s.split(" "); BlockState[] o = new BlockState[k.length]; for (int i = 0; i < k.length; i++) o[i] = b(k[i].indexOf(':') < 0 && !k[i].startsWith("~") ? "minecraft:" + k[i] : k[i].startsWith("~") ? k[i].substring(1) : k[i]); return o; }

	/** One belt: its rock from common to rare, what the floor is made of, what grows on it, what hangs, what shines, its ores. */
	private record Belt(BlockState[] rock, BlockState floor, BlockState[] grow, BlockState[] hang, BlockState lamp, BlockState[] ore, double grows, double hangs) { }
	private static Belt belt(String rock, String floor, String grow, String hang, String lamp, String ore, double a, double c) { return new Belt(row(rock), row(floor)[0], row(grow), row(hang), row(lamp)[0], row(ore), a, c); }
	private static Belt[] land, hell;
	private static synchronized void ready() {
		if (land != null) return;
		hell = new Belt[] {
			belt("crimson_nylium ~sang_rock netherrack ~marrow_block", "~blood_soil", "~blood_grass ~blood_rose ~scarlet_whip crimson_roots crimson_fungus ~blood_grass", "weeping_vines_plant ~marrow_vein chain", "~blood_lamp", "nether_gold_ore ~bloodstone_ore ancient_debris", .24, .05),
			belt("soul_soil ~tomb_rock bone_block ~fossil_rock", "soul_sand", "~bone_stalk ~grave_grass wither_rose ~bone_spikes ~skull_pile ~bone_stalk", "chain ~hanged_bones soul_lantern[hanging=true]", "~grave_lamp", "nether_quartz_ore nether_gold_ore ancient_debris", .10, .05),
			belt("blackstone ~cinder_rock basalt magma_block", "~hot_cinder", "~ember_bloom ~pyre_thorn ~iron_thorn fire ~ember_moss ~pyre_thorn", "~ember_vine chain ~ember_vine", "~pyre_lamp", "~cinderite_ore nether_gold_ore ancient_debris", .08, .06)};
		land = new Belt[] {
			belt("deepslate tuff deepslate dripstone_block", "deepslate", "pointed_dripstone ~lichen_rock pointed_dripstone", "pointed_dripstone[vertical_direction=down] hanging_roots", "~noct_lamp", "deepslate_diamond_ore deepslate_redstone_ore deepslate_lapis_ore deepslate_gold_ore ~moonsilver_ore deepslate_iron_ore ~deepslate_arachnite_ore", .03, .05),
			belt("~geode_rock calcite smooth_basalt ~pale_geode", "amethyst_block", "amethyst_cluster ~prism_crystal ~crystal_cluster_big ~rose_crystal large_amethyst_bud ~geode_spikes", "amethyst_cluster[facing=down] ~crystal_roots", "~prism_lamp", "~prismite_ore deepslate_diamond_ore deepslate_emerald_ore ~prismite_ore ~moonsilver_ore", .10, .07),
			belt("smooth_basalt blackstone ~cinder_rock magma_block", "~ember_gravel", "~ember_bloom ~pyre_thorn ~ember_moss", "~ember_vine chain", "~ember_lamp", "~cinderite_ore deepslate_diamond_ore deepslate_gold_ore ~cinderite_ore ancient_debris", .05, .03),
			belt("blackstone ~hot_cinder obsidian crying_obsidian", "magma_block", "fire ~ember_bloom", "chain ~ember_vine", "shroomlight", "~heartite_ore ~cinderite_ore ancient_debris ~heartite_ore", .03, .02)};
	}
	private static final BlockState AIR = Blocks.CAVE_AIR.getDefaultState(), LAVA = Blocks.LAVA.getDefaultState(), BED = Blocks.BEDROCK.getDefaultState();

	// ---- the shape, below zero is open

	static int which(double y) { return y > -112 ? 0 : y > -164 ? 1 : y > -212 ? 2 : 3; }
	private static double earth(long s, double x, double y, double z) {
		double a = n(s ^ 101, x / 34, y / 20, z / 34) - .5, b = n(s ^ 103, x / 34, y / 20, z / 34) - .5, way = Math.hypot(a, b) - .052;
		double hall = .70 - n(s ^ 107, x / 62, y / 24, z / 62) * .72 - n(s ^ 109, x / 23, y / 13, z / 23) * .28, edge = Math.max(0, (y + 74) / 10) * .30; // closed under the old bottom, but for the shafts
		double o = Math.min(way, hall * .8) + edge;
		if (y < -206) { double mid = -231 + 5 * (n(s ^ 113, x / 50, 0, z / 50) - .5), half = 12 + 9 * n(s ^ 127, x / 44, 0, z / 44), core = (Math.abs(y - mid) - half) * .03; double pillar = n(s ^ 131, x / 21, y / 90, z / 21); if (pillar > .74) core = Math.max(core, (pillar - .74) * 2); o = Math.min(o, core); double isle = n(s ^ 133, x / 26, 0, z / 26) - .58; if (isle > 0 && y < -240 + isle * 42) o = Math.max(o, isle * .6 + .02); }
		if (y < -249) o = Math.max(o, (-249 - y) * .05); return o;
	}
	private static double abyss(long s, double x, double y, double z) {
		double floor = -104 + 30 * (n(s ^ 211, x / 70, 0, z / 70) - .35) + 9 * (n(s ^ 213, x / 19, 0, z / 19) - .5), roof = -22 - 16 * n(s ^ 217, x / 46, 0, z / 46) - 6 * n(s ^ 219, x / 11, 0, z / 11), pillar = n(s ^ 223, x / 24, y / 120, z / 24), pinch = Math.abs(y - (floor + roof) / 2) / Math.max(4, (roof - floor) / 2);
		double o = Math.max(floor - y, y - roof) * .03; if (pillar > .72 - .06 * pinch) o = Math.max(o, (pillar - .72 + .06 * pinch) * 2.5); return o;
	}
	/** Round holes that lead down: x, z, radius, or null. */
	static double[] shaft(long s, int cx, int cz, boolean nether) { int k = nether ? 112 : 96; if (h(s ^ 301, cx, nether ? 1 : 0, cz) > (nether ? .62 : .48)) return null; return new double[] {cx * k + 16 + h(s ^ 303, cx, 2, cz) * (k - 32), cz * k + 16 + h(s ^ 305, cx, 3, cz) * (k - 32), nether ? 5 + 3 * h(s ^ 307, cx, 4, cz) : 3.2 + 2.2 * h(s ^ 307, cx, 4, cz)}; }
	/** The nearest way down, for the compass and the tests. */
	public static BlockPos way(long s, BlockPos from, boolean nether) { int k = nether ? 112 : 96; BlockPos best = null; double d = 9e9; for (int i = -4; i <= 4; i++) for (int j = -4; j <= 4; j++) { double[] q = shaft(s, Math.floorDiv(from.getX(), k) + i, Math.floorDiv(from.getZ(), k) + j, nether); if (q == null) continue; double e = Math.hypot(q[0] - from.getX(), q[1] - from.getZ()); if (e < d) { d = e; best = BlockPos.ofFloored(q[0], nether ? 24 : -40, q[1]); } } return best; }
	/** The hearts of the earth: shells of black stone round a sun, one in a cell of 176. */
	static double[] heart(long s, int cx, int cz) { if (h(s ^ 401, cx, 0, cz) > .6) return null; return new double[] {cx * 176 + 30 + h(s ^ 403, cx, 1, cz) * 116, -229, cz * 176 + 30 + h(s ^ 405, cx, 2, cz) * 116, 11 + 4 * h(s ^ 407, cx, 3, cz)}; }
	public static BlockPos heart(long s, BlockPos from) { BlockPos best = null; double d = 9e9; for (int i = -2; i <= 2; i++) for (int j = -2; j <= 2; j++) { double[] q = heart(s, Math.floorDiv(from.getX(), 176) + i, Math.floorDiv(from.getZ(), 176) + j); if (q == null) continue; double e = Math.hypot(q[0] - from.getX(), q[2] - from.getZ()); if (e < d) { d = e; best = BlockPos.ofFloored(q[0], q[1], q[2]); } } return best; }

	// ---- the deep of the sea

	/** How much of a hole the sea has here: 0 none, 1 the bottom of a basin. */
	public static double basin(long s, double x, double z) { double v = (n(s ^ 901, x / 210, 0, z / 210) - .50) / .10; v = Math.max(0, Math.min(1, v)); return v * v * (3 - 2 * v); }
	/** The floor of the sea at a place where the land made by noise ends at the given height. */
	public static int sea(long s, int x, int z, int floor) { if (floor > 47) return floor; double k = basin(s, x, z) * Math.min(1, (48 - floor) / 9.0); if (k <= 0) return floor; double deep = -22 + 7 * (n(s ^ 903, x / 60., 0, z / 60.) - .5) + 3 * (n(s ^ 905, x / 14., 0, z / 14.) - .5); return (int) Math.round(floor + (Math.min(floor, deep) - floor) * k); }
	/** Lets the sea down into its basins, before anything is built in it. */
	private static void sink(StructureWorldAccess w, Chunk c, long s) {
		int x0 = c.getPos().getStartX(), z0 = c.getPos().getStartZ(); if (basin(s, x0, z0) + basin(s, x0 + 15, z0) + basin(s, x0, z0 + 15) + basin(s, x0 + 15, z0 + 15) + basin(s, x0 + 8, z0 + 8) <= 0) return; ready(); boolean low = false; int[] cut = new int[256], to_ = new int[256]; BlockState water = Blocks.WATER.getDefaultState();
		for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) { if (!get(c, x, 60, z).getFluidState().isIn(net.minecraft.registry.tag.FluidTags.WATER)) continue; int y = 60; while (y > 0 && !get(c, x, y, z).isOpaqueFullCube()) y--; int to = sea(s, x0 + x, z0 + z, y); if (to >= y - 1) continue; BlockState top = get(c, x, y, z), under = get(c, x, y - 2, z); if (!under.isOpaqueFullCube() || !under.getFluidState().isEmpty()) under = Blocks.STONE.getDefaultState(); double v = n(s ^ 907, (x0 + x) / 17., 1, (z0 + z) / 17.);
			cut[x * 16 + z] = y; to_[x * 16 + z] = to; for (int k = y; k > to; k--) put(c, x, k, z, water); BlockState bed = to > 24 ? top : v > .62 ? b("umbral_soil") : v > .48 ? Blocks.GRAVEL.getDefaultState() : v > .30 ? Blocks.SAND.getDefaultState() : Blocks.DEEPSLATE.getDefaultState(); for (int k = 0; k < 7; k++) { BlockState was = get(c, x, to - k, z); put(c, x, to - k, z, k < 2 ? bed.isOf(Blocks.SAND) && k == 1 ? Blocks.SANDSTONE.getDefaultState() : bed : to - k < 4 ? Blocks.DEEPSLATE.getDefaultState() : under); }
			if (to < 24) { low = true; double r = h(s ^ 909, x0 + x, 1, z0 + z), g = n(s ^ 911, (x0 + x) / 12., 2, (z0 + z) / 12.); if (r < .012) { int H = 2 + (int) (h(s, x0 + x, 2, z0 + z) * 7); for (int k = 1; k <= H; k++) put(c, x, to + k, z, k == H ? Blocks.SEA_LANTERN.getDefaultState() : b("umbral_rock")); } else if (r < .03 * g + .012) put(c, x, to + 1, z, Colossus.state("minecraft:sea_pickle[pickles=4,waterlogged=true]")); else if (r > .93 && g > .5) { int H = 4 + (int) (h(s, x0 + x, 3, z0 + z) * 26); for (int k = 1; k <= H; k++) put(c, x, to + k, z, Colossus.state(k == H ? "minecraft:kelp[age=25]" : "minecraft:kelp_plant")); } else if (r > .91 && g < .4) put(c, x, to, z, Blocks.MAGMA_BLOCK.getDefaultState()); } }
		// caves that the water would open to are walled up
		BlockPos.Mutable p = new BlockPos.Mutable(); for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) for (int k = cut[x * 16 + z]; k > to_[x * 16 + z]; k--) for (Direction f : Direction.Type.HORIZONTAL) { p.set(x0 + x + f.getOffsetX(), k, z0 + z + f.getOffsetZ()); if (w.getBlockState(p).isAir()) w.setBlockState(p, (k < 4 ? Blocks.DEEPSLATE : Blocks.STONE).getDefaultState(), Block.NOTIFY_LISTENERS); }
		if (low) { var e = w.getRegistryManager().getOrThrow(net.minecraft.registry.RegistryKeys.BIOME).getOrThrow(net.minecraft.registry.RegistryKey.of(net.minecraft.registry.RegistryKeys.BIOME, Arachnophobia.id("sunless_deep"))); for (int Y = -32; Y < 32; Y += 16) { int y = Y; var was = c.getSection(c.getSectionIndex(Y)).getBiomeContainer(); c.getSection(c.getSectionIndex(Y)).populateBiomes((qx, qy, qz, q) -> basin(s, qx << 2, qz << 2) > .5 && qy << 2 < 24 ? e : was.get(qx & 3, qy & 3, qz & 3), null, x0 >> 2, y >> 2, z0 >> 2); } }
		net.minecraft.world.Heightmap.populateHeightmaps(c, java.util.EnumSet.of(net.minecraft.world.Heightmap.Type.OCEAN_FLOOR_WG, net.minecraft.world.Heightmap.Type.WORLD_SURFACE_WG, net.minecraft.world.Heightmap.Type.OCEAN_FLOOR, net.minecraft.world.Heightmap.Type.MOTION_BLOCKING));
	}

	// ---- laying it down

	/** True if the bottom of this chunk is still empty and the world is one of the two. */
	public static boolean wants(Chunk c, boolean nether) { return c.getBottomY() == (nether ? HELL : LOW) && c.getSection(0).isEmpty() && !c.getSection(c.getSectionIndex(nether ? 8 : -60)).isEmpty(); }

	public static void fill(net.minecraft.server.world.ServerWorld w, Chunk c, long s, boolean nether) {
		long t0 = System.nanoTime(); ready(); int x0 = c.getPos().getStartX(), z0 = c.getPos().getStartZ(), lo = nether ? HELL : LOW, H = -lo - (nether ? 0 : 64), NY = H / 4 + 1; double[] g = new double[25 * NY];
		for (int i = 0; i < 5; i++) for (int j = 0; j < 5; j++) for (int k = 0; k < NY; k++) { double x = x0 + i * 4, y = lo + k * 4, z = z0 + j * 4; g[(i * 5 + j) * NY + k] = nether ? abyss(s, x, y, z) : earth(s, x, y, z); }
		int cell = nether ? 112 : 96; java.util.List<double[]> shafts = new java.util.ArrayList<>(), hearts = new java.util.ArrayList<>();
		for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) { double[] q = shaft(s, Math.floorDiv(x0, cell) + i, Math.floorDiv(z0, cell) + j, nether); if (q != null && Math.abs(q[0] - x0 - 8) < 22 && Math.abs(q[1] - z0 - 8) < 22) shafts.add(q); if (!nether) { double[] e = heart(s, Math.floorDiv(x0, 176) + i, Math.floorDiv(z0, 176) + j); if (e != null && Math.abs(e[0] - x0 - 8) < 34 && Math.abs(e[2] - z0 - 8) < 34) hearts.add(e); } }
		boolean[] open = new boolean[H];
		for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) {
			int X = x0 + x, Z = z0 + z, i = x >> 2, j = z >> 2; double fx = (x & 3) / 4., fz = (z & 3) / 4., wave = (n(s ^ 501, X / 37., 0, Z / 37.) - .5) * 16, near = 99; for (double[] q : shafts) near = Math.min(near, Math.hypot(X - q[0], Z - q[1]) - q[2] - 1.4 * (n(s ^ 503, X / 5., 0, Z / 5.) - .5));
			double reg = n(s ^ 505, X / 130., 0, Z / 130.) + .12 * (n(s ^ 507, X / 17., 0, Z / 17.) - .5); int part = reg < .44 ? 0 : reg < .57 ? 1 : 2;
			for (int y = 0; y < H; y++) {
				int k = y >> 2, Y = lo + y; double fy = (y & 3) / 4., d = 0; for (int e = 0; e < 8; e++) d += g[((i + (e & 1)) * 5 + j + (e >> 1 & 1)) * NY + k + (e >> 2)] * ((e & 1) == 1 ? fx : 1 - fx) * ((e >> 1 & 1) == 1 ? fz : 1 - fz) * ((e >> 2) == 1 ? fy : 1 - fy);
				open[y] = d < 0 || near < 0 && Y > (nether ? -40 : -112);
			}
			for (int y = 0; y < H; y++) {
				int Y = lo + y; BlockState st; Belt b = nether ? hell[part] : land[which(Y + wave)];
				if (y < 1 || y < 4 && h(s ^ 509, X, Y, Z) < .7 - y * .18) st = BED;
				else if (open[y]) {
					boolean under = !open[y - 1], over = y == H - 1 || !open[y + 1]; double r = h(s ^ 511, X, Y, Z); st = Y <= (nether ? LAKE : FIRE) ? LAVA : AIR;
					if (st == AIR && near > 1.5) { if (under && !over && Y - 1 > (nether ? LAKE : FIRE) && r < b.grows * (.4 + 1.4 * n(s ^ 513, X / 9., Y / 9., Z / 9.))) st = b.grow[(int) (r * 7919 % 1 * b.grow.length)]; else if (over && !under && r < b.hangs) st = b.hang[(int) (r * 6271 % 1 * b.hang.length)]; }
				} else {
					double m = n(s ^ 515, X / 11., Y / 7., Z / 11.); boolean top = y < H - 1 && open[y + 1], bot = open[y - 1]; st = b.rock[m > .74 ? 3 : m > .60 ? 2 : m > .42 ? 0 : 1];
					if (top && Y > (nether ? LAKE : FIRE) && n(s ^ 517, X / 8., 3, Z / 8.) > .38) st = b.floor; if ((top || bot) && h(s ^ 519, X, Y, Z) < .014) st = b.lamp;
					if (near < 1.6 && near >= 0 && Y > (nether ? -40 : -112)) st = nether ? row0("blackstone") : row0(h(s, X, Y, Z) < .3 ? "cracked_deepslate_bricks" : "deepslate_bricks");
				}
				if (!nether) for (double[] e : hearts) st = core(s, e, X, Y, Z, st);
				put(c, x, Y, z, st);
			}
			// the old bottom is a floor no longer
			for (int Y = nether ? 0 : -64; Y < (nether ? 30 : -28); Y++) { BlockState was = c.getSection(c.getSectionIndex(Y)).getBlockState(x, Y & 15, z); boolean hole = near < 0; if (hole && (nether ? Y < 30 : Y < -28)) { if (!was.isAir() && !was.hasBlockEntity()) put(c, x, Y, z, AIR); } else if (near < 1.6 && !was.getFluidState().isEmpty()) put(c, x, Y, z, row0(nether ? "blackstone" : "deepslate_bricks")); else if (was == BED && Y < (nether ? 6 : -58)) put(c, x, Y, z, nether ? Blocks.NETHERRACK.getDefaultState() : Blocks.DEEPSLATE.getDefaultState()); }
		}
		if (w != null) { var reg = w.getRegistryManager().getOrThrow(net.minecraft.registry.RegistryKeys.BIOME); String[] names = nether ? new String[] {"abyss_flesh", "abyss_bone", "abyss_fire"} : new String[] {"slate_deep", "crystal_deep", "ember_deep", "earth_core"}; var all = new java.util.ArrayList<net.minecraft.registry.entry.RegistryEntry<net.minecraft.world.biome.Biome>>(); for (String k : names) all.add(reg.getOrThrow(net.minecraft.registry.RegistryKey.of(net.minecraft.registry.RegistryKeys.BIOME, Arachnophobia.id(k))));
			for (int Y = lo; Y < (nether ? 0 : -64); Y += 16) { c.getSection(c.getSectionIndex(Y)).populateBiomes((qx, qy, qz, q) -> { int X = qx << 2, Z = qz << 2; if (!nether) return all.get(which((qy << 2) + (n(s ^ 501, X / 37., 0, Z / 37.) - .5) * 16)); double g0 = n(s ^ 505, X / 130., 0, Z / 130.); return all.get(g0 < .44 ? 0 : g0 < .57 ? 1 : 2); }, null, x0 >> 2, Y >> 2, z0 >> 2); } }
		veins(c, s, nether, x0, z0, lo); if (nether) horrors(c, s, x0, z0); c.markNeedsSaving(); NANOS.addAndGet(System.nanoTime() - t0); CHUNKS.incrementAndGet();
	}
	private static BlockState row0(String n) { return b("minecraft:" + n); }
	private static void put(Chunk c, int x, int Y, int z, BlockState st) { ChunkSection q = c.getSection(c.getSectionIndex(Y)); q.setBlockState(x & 15, Y & 15, z & 15, st, false); }
	private static BlockState get(Chunk c, int x, int Y, int z) { return c.getSection(c.getSectionIndex(Y)).getBlockState(x & 15, Y & 15, z & 15); }

	/** A broken black shell, a gap one can walk in, a sun of ore in the middle, rings of obsidian round it all. */
	private static BlockState core(long s, double[] e, int X, int Y, int Z, BlockState was) {
		double x = X - e[0], y = Y - e[1], z = Z - e[2], R = e[3], d = Math.sqrt(x * x + y * y + z * z); if (d > R + 9) return was; double crack = n(s ^ 601, X / 5., Y / 5., Z / 5.);
		if (d < R * .46) return d > R * .46 - 1.4 && crack > .36 ? b("heartite_ore") : Blocks.SHROOMLIGHT.getDefaultState(); if (d < R - 2.4) return AIR; if (d < R) return crack > .60 || Math.abs(y) < 2 && Math.abs(x) < 3 ? AIR : crack > .5 ? Blocks.MAGMA_BLOCK.getDefaultState() : b(h(s, X, Y, Z) < .3 ? "cracked_cinder_bricks" : "polished_cinder");
		double ring = Math.hypot(Math.hypot(x, z) - R - 5, y - x * .32); return ring < 1.3 ? h(s, X, Y, Z) < .2 ? Blocks.CRYING_OBSIDIAN.getDefaultState() : Blocks.OBSIDIAN.getDefaultState() : was == AIR || was == LAVA || d > R + 2 ? was : AIR;
	}
	/** One lump of ore in every cell of eight that is lucky. */
	private static void veins(Chunk c, long s, boolean nether, int x0, int z0, int lo) {
		for (int i = 0; i < 2; i++) for (int j = 0; j < 2; j++) for (int y = lo + 4; y < (nether ? -8 : -66); y += 8) {
			int X = x0 + i * 8, Z = z0 + j * 8; double r = h(s ^ 701, X, y, Z); if (r > (nether ? .20 : .34)) continue; Belt b = nether ? hell[(int) (h(s ^ 703, X >> 5, 0, Z >> 5) * 3)] : land[which(y)]; double q = h(s ^ 705, X, y, Z); BlockState ore = b.ore[(int) (q * q * b.ore.length * .999)]; if (nether) ore = b.ore[(int) (Math.pow(q, 1.6) * b.ore.length)];
			boolean rare = ore.isOf(Blocks.ANCIENT_DEBRIS); double cx = X + 2 + h(s ^ 707, X, y, Z) * 4, cy = y + 2 + h(s ^ 709, X, y, Z) * 4, cz = Z + 2 + h(s ^ 711, X, y, Z) * 4, R = rare ? 1 : 1.2 + h(s ^ 713, X, y, Z) * 1.1;
			for (int a = 0; a < 8; a++) for (int k = 0; k < 8; k++) for (int e = 0; e < 8; e++) if (Math.hypot(Math.hypot(X + a - cx, y + k - cy), Z + e - cz) < R * (.7 + .5 * h(s, X + a, y + k, Z + e))) { BlockState was = get(c, a + i * 8, y + k, e + j * 8); if (!was.isAir() && was.isOpaqueFullCube() && was != BED && !was.isOf(Blocks.SHROOMLIGHT)) put(c, a + i * 8, y + k, e + j * 8, ore); }
		}
	}
	/** Ribs of something huge, horns out of the ground, obelisks, falls of fire: each in its own cell of 48, drawn by every chunk it touches. */
	private static void horrors(Chunk c, long s, int x0, int z0) {
		for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) {
			int cx = Math.floorDiv(x0, 48) + i, cz = Math.floorDiv(z0, 48) + j; double r = h(s ^ 801, cx, 0, cz); if (r > .8) continue; double X = cx * 48 + 12 + h(s ^ 803, cx, 1, cz) * 24, Z = cz * 48 + 12 + h(s ^ 805, cx, 2, cz) * 24, a = h(s ^ 807, cx, 3, cz) * Math.PI; double f = -104 + 30 * (n(s ^ 211, X / 70, 0, Z / 70) - .35) + 9 * (n(s ^ 213, X / 19, 0, Z / 19) - .5); if (f < LAKE - 3) { f = LAKE - 2; }
			double ca = Math.cos(a), sa = Math.sin(a); BlockState bone = Blocks.BONE_BLOCK.getDefaultState(), dark = Blocks.BLACKSTONE.getDefaultState(), red = b("marrow_block");
			if (r < .26) for (int k = -3; k <= 3; k++) { double R = 13 - Math.abs(k) * 1.3; for (double t = .12; t < 3.02; t += .035) line(c, X + ca * k * 5.5 - sa * Math.cos(t) * R, f - 1 + Math.sin(t) * R * 1.25, Z + sa * k * 5.5 + ca * Math.cos(t) * R, 1.5 - .9 * Math.abs(t - 1.57) / 1.57 * 0 - (t > 2.6 || t < .5 ? .5 : 0), bone); for (double t = -2.8; t < 2.8; t += .5) line(c, X + ca * (k * 5.5 + t), f - 1 + R * 1.25, Z + sa * (k * 5.5 + t), 1.7, bone); }
			else if (r < .46) for (int k = 0; k < 5; k++) { double q = k * 1.257 + a, L = 12 + 9 * h(s, cx, k, cz); for (double t = 0; t < 1; t += .02) line(c, X + Math.cos(q) * (5 + t * t * 9), f - 2 + t * L, Z + Math.sin(q) * (5 + t * t * 9), 2.4 * (1 - t) + .3, t > .75 ? bone : dark); }
			else if (r < .62) { int T = 20 + (int) (12 * h(s, cx, 9, cz)); for (int y = 0; y < T; y++) line(c, X, f - 2 + y, Z, 3.4 - y * 2.4 / T, y % 7 == 0 ? red : y % 7 == 3 && y < T - 4 ? Blocks.CRYING_OBSIDIAN.getDefaultState() : Blocks.POLISHED_BLACKSTONE_BRICKS.getDefaultState()); line(c, X, f + T - 1, Z, 1.8, Blocks.SHROOMLIGHT.getDefaultState()); }
			else { double top = -22 - 16 * n(s ^ 217, X / 46, 0, Z / 46); for (double y = top + 4; y > Math.min(f, LAKE + 1); y--) for (int k = -1; k <= 1; k++) line(c, X + ca * k, y, Z + sa * k, .8, LAVA); }
		}
	}
	private static void line(Chunk c, double X, double Y, double Z, double R, BlockState st) {
		int bx = c.getPos().getStartX(), bz = c.getPos().getStartZ(); if (X + R < bx || X - R > bx + 16 || Z + R < bz || Z - R > bz + 16) return;
		for (int x = (int) Math.ceil(Math.max(bx, X - R)); x <= Math.min(bx + 15, X + R); x++) for (int z = (int) Math.ceil(Math.max(bz, Z - R)); z <= Math.min(bz + 15, Z + R); z++) for (int y = (int) Math.ceil(Math.max(HELL + 4, Y - R)); y <= Math.min(-3, Y + R); y++) if (Math.hypot(Math.hypot(x - X, y - Y), z - Z) <= R) { BlockState was = get(c, x, y, z); if (st == LAVA ? was.isAir() : was.isAir() || was == LAVA || !was.isOpaqueFullCube()) put(c, x, y, z, st); }
	}

	/** In a new world: once for every chunk of the Nether, before anything else. The overworld is filled by the Warren, which digs in it right after. */
	public static final class Hole extends Feature<DefaultFeatureConfig> {
		public Hole() { super(DefaultFeatureConfig.CODEC); }
		@Override public boolean generate(FeatureContext<DefaultFeatureConfig> c) { return lay(c.getWorld(), c.getOrigin(), c.getRandom()); }
	}
	static boolean lay(StructureWorldAccess w, BlockPos at, Random r) {
		boolean nether = w.toServerWorld().getRegistryKey() == net.minecraft.world.World.NETHER; if (!nether && w.toServerWorld().getRegistryKey() != net.minecraft.world.World.OVERWORLD) return false; Chunk c = w.getChunk(at); if (!wants(c, nether)) return false; fill(w.toServerWorld(), c, w.getSeed(), nether); if (!nether) sink(w, c, w.getSeed());
		// somebody was here before: a chest where the floor is dry
		if (r.nextInt(nether ? 9 : 7) == 0) for (int t = 0; t < 12; t++) { BlockPos p = new BlockPos(c.getPos().getStartX() + 2 + r.nextInt(12), nether ? -100 + r.nextInt(60) : -200 + r.nextInt(120), c.getPos().getStartZ() + 2 + r.nextInt(12)); if (!w.getBlockState(p).isAir()) continue; for (int k = 0; k < 24 && w.getBlockState(p.down()).isAir(); k++) p = p.down(); BlockState f = w.getBlockState(p.down()); if (!f.isOpaqueFullCube() || !w.getBlockState(p).isAir()) continue;
			w.setBlockState(p, Blocks.CHEST.getDefaultState().with(net.minecraft.block.ChestBlock.FACING, Direction.fromHorizontalQuarterTurns(r.nextInt(4))), Block.NOTIFY_LISTENERS); if (w.getBlockEntity(p) instanceof net.minecraft.block.entity.LootableContainerBlockEntity e) e.setLootTable(net.minecraft.registry.RegistryKey.of(net.minecraft.registry.RegistryKeys.LOOT_TABLE, Arachnophobia.id(nether ? "chests/abyss" : p.getY() < -164 ? "chests/deep_core" : "chests/deep")), r.nextLong()); for (Direction d : Direction.Type.HORIZONTAL) if (r.nextBoolean() && w.getBlockState(p.offset(d)).isAir() && w.getBlockState(p.offset(d).down()).isOpaqueFullCube()) w.setBlockState(p.offset(d), (r.nextBoolean() ? Blocks.LANTERN : Blocks.BARREL).getDefaultState(), Block.NOTIFY_LISTENERS); break; }
		return true;
	}

	/** Chunks that were made before the worlds grew. */
	public static void old(net.minecraft.server.world.ServerWorld w, net.minecraft.world.chunk.WorldChunk c) {
		boolean nether = w.getRegistryKey() == net.minecraft.world.World.NETHER; if (!nether && w.getRegistryKey() != net.minecraft.world.World.OVERWORLD || !(w.getChunkManager().getChunkGenerator() instanceof net.minecraft.world.gen.chunk.NoiseChunkGenerator) || !wants(c, nether)) return;
		fill(w, c, w.getSeed(), nether); c.setLightOn(false); net.minecraft.world.Heightmap.populateHeightmaps(c, java.util.EnumSet.allOf(net.minecraft.world.Heightmap.Type.class)); var light = w.getChunkManager().getLightingProvider(); w.getServer().execute(() -> { light.initializeLight(c, false); light.light(c, false); });
	}
}
