package dev.center.arachnophobia.world;

/**
 * The seats of the five queens and kings, plain arithmetic like {@link Vast}: a mountain the ants built, a glass garden of moths, the pagoda
 * of the mantis, the bed of the great scolopendra and the pit of the snake mother. Every floor is reached on foot.
 */
final class Realm {
	static final String[] SHAPES = {"anthill", "garden", "pagoda", "bed", "pit"};
	static boolean is(String s) { for (String q : SHAPES) if (q.equals(s)) return true; return false; }
	private static final String AIR = "air";
	static int[] box(String s) { return switch (s) { case "anthill" -> new int[] {44, -30, 58, -44, 50}; case "garden" -> new int[] {42, -4, 46, -42, 48}; case "pagoda" -> new int[] {34, -6, 74, -44, 46}; case "bed" -> new int[] {46, -28, 12, -50, 50}; default -> new int[] {40, -40, 16, -40, 46}; }; }
	static int[] door(String s) { return switch (s) { case "anthill" -> new int[] {0, 1, 46}; case "garden" -> new int[] {0, 1, 45}; case "pagoda" -> new int[] {0, 1, 42}; case "bed" -> new int[] {0, 1, 46}; default -> new int[] {0, 1, 42}; }; }
	static Object[][] chests(String s) {
		return switch (s) {
			case "anthill" -> new Object[][] {{-24, 1, 6, "larder"}, {24, 1, 4, "barracks"}, {-3, -20, -16, "treasury"}, {3, -20, -16, "realm_anthill"}, {22, -11, -6, "nest"}, {-22, -11, -4, "garden"}, {0, 13, -9, "armory"}, {9, 25, 0, "treasury"}, {-8, 13, 4, "shrine"}};
			case "garden" -> new Object[][] {{-26, 1, -14, "garden"}, {26, 1, -14, "alchemy"}, {4, 7, -24, "realm_garden"}, {-4, 7, -24, "treasury"}, {-28, 14, 8, "library"}, {28, 14, 8, "shrine"}, {0, 14, 31, "nest"}};
			case "pagoda" -> new Object[][] {{-12, 1, -12, "armory"}, {12, 1, -12, "barracks"}, {11, 15, 9, "library"}, {-11, 15, 9, "shrine"}, {8, 28, -7, "treasury"}, {-8, 28, -7, "arena"}, {3, 41, -4, "realm_pagoda"}, {-3, 41, -4, "treasury"}, {20, 1, 22, "garden"}, {-20, 1, 22, "larder"}};
			case "bed" -> new Object[][] {spot(.30, 2.4, "crypt"), spot(.44, -2.4, "forge"), spot(.56, 2.4, "mine"), spot(.68, -2.2, "arena"), spot(.80, 2.2, "traps"), {-5, -21, 5, "treasury"}, {5, -21, 5, "realm_bed"}};
			default -> new Object[][] {{-4, -31, -19, "realm_pit"}, {4, -31, -19, "treasury"}, {35, -8, 0, "crypt"}, {-35, -14, 0, "shrine"}, {0, -17, -35, "nest"}, {0, -23, 35, "alchemy"}, {12, -34, 2, "larder"}};
		};
	}
	static int[][] folk(String s) {
		return switch (s) {
			case "anthill" -> new int[][] {{0, 1, 30, 0}, {4, 1, 12, 0}, {-1, 1, 20, 0}, {-20, 1, 2, 2}, {20, 1, 0, 1}, {18, -11, -4, 0}, {-18, -11, -4, 2}, {8, -21, 4, 0}, {-8, -21, 4, 0}, {0, 13, 6, 1}, {0, -21, -6, 3}};
			case "garden" -> new int[][] {{8, 1, 24, 0}, {-8, 1, 24, 0}, {20, 1, 0, 0}, {-20, 1, 0, 1}, {24, 14, 14, 0}, {-24, 14, 14, 0}, {0, 7, -14, 3}};
			case "pagoda" -> new int[][] {{0, 1, 30, 0}, {8, 1, 18, 0}, {-8, 1, 18, 1}, {0, 1, -4, 0}, {6, 15, 0, 0}, {-6, 15, 0, 1}, {0, 28, 4, 0}, {4, 28, -2, 0}, {0, 41, 0, 3}};
			case "bed" -> new int[][] {{0, 0, 46, 0}, foe(.22, 0), foe(.36, 1), foe(.50, 0), foe(.62, 2), foe(.74, 1), foe(.86, 0), {0, -21, -5, 3}};
			default -> new int[][] {{0, 1, 36, 0}, {33, -8, 2, 0}, {-33, -14, 2, 1}, {2, -17, -33, 0}, {2, -23, 33, 0}, {10, -34, 0, 0}, {-10, -34, 0, 1}, {0, -34, -9, 3}};
		};
	}
	static String zone(String s, int y) { return switch (s) { case "anthill" -> y < -16 ? "hive" : "hive"; case "garden" -> "moth"; case "pagoda" -> "dojo"; case "bed" -> "scar"; default -> "snake"; }; }

	private final String shape; private final long seed;
	Realm(String shape, long seed) { this.shape = shape; this.seed = seed; }
	String at(int x, int y, int z) { return switch (shape) { case "anthill" -> anthill(x, y, z); case "garden" -> garden(x, y, z); case "pagoda" -> pagoda(x, y, z); case "bed" -> bed(x, y, z); default -> pit(x, y, z); }; }

	private double hash(int x, int y, int z) { return Dress.hash(seed, x, y, z); }
	private double noise(double x, double y, double z) {
		int a = (int) Math.floor(x), b = (int) Math.floor(y), c = (int) Math.floor(z); double u = x - a, v = y - b, w = z - c, o = 0;
		u = u * u * (3 - 2 * u); v = v * v * (3 - 2 * v); w = w * w * (3 - 2 * w);
		for (int i = 0; i < 8; i++) o += hash(a + (i & 1), b + (i >> 1 & 1), c + (i >> 2)) * ((i & 1) == 1 ? u : 1 - u) * ((i >> 1 & 1) == 1 ? v : 1 - v) * ((i >> 2) == 1 ? w : 1 - w);
		return o;
	}
	private static int mod(int a, int b) { return Math.floorMod(a, b); }
	private static double turn(double a) { return a - Math.floor(a); }
	private String mix(String a, String b, String c, int x, int y, int z) { double n = noise(x * .17, y * .17, z * .17); return n > .66 ? b : n < .27 ? c : a; }

	// ------------------------------------------------------------------ the Anthill: a clay mountain, a hall as high as a church, stairs around it, wards on every floor

	/** Middle of a room: x, y of the floor, z, half width, height, half depth. */
	private static final double[][] WARDS = {{-24, 1, 3, 9, 8, 8}, {24, 1, 2, 9, 8, 8}, {20, -11, -4, 9, 7, 8}, {-20, -11, -4, 9, 7, 8}, {0, -21, -4, 17, 14, 15}, {0, 13, -2, 13, 8, 12}, {4, 25, 0, 9, 7, 8}};
	private static boolean ward(double x, double y, double z, double grow) {
		for (double[] w : WARDS) { double u = (x - w[0]) / (w[3] + grow), v = (y - w[1]) / (w[4] + grow), k = (z - w[2]) / (w[5] + grow); if (y >= w[1] - grow && u * u + k * k + (v > 0 ? v * v : 0) < 1) return true; }
		return false;
	}
	/** Shafts and tunnels as fat lines: from, to, radius. The floor of a slope is cut into steps. */
	private static final double[][] WAYS = {{0, 1, 46, 0, 1, 12, 3.2}, {0, 1, 12, -24, 1, 3, 2.6}, {0, 1, 12, 24, 1, 2, 2.6}, {24, 1, -2, 20, -11, -18, 2.6}, {20, -11, -18, 20, -11, -8, 2.6}, {-24, 1, -2, -20, -11, -18, 2.6}, {-20, -11, -18, -20, -11, -8, 2.6}, {20, -11, 2, 14, -21, 16, 2.6}, {14, -21, 16, 5, -21, 4, 2.6}, {-20, -11, 2, -14, -21, 16, 2.6}, {-14, -21, 16, -5, -21, 4, 2.6}, {24, 1, 6, 18, 13, 22, 2.6}, {18, 13, 22, 4, 13, 6, 2.6}, {-8, 13, -4, -12, 25, -20, 2.4}, {-12, 25, -20, 3, 25, -4, 2.4}};
	/** How far under (minus) or over the walking surface of the nearest tunnel this place is: {inside, floor height, slope along x, along z}. */
	private static double[] way(double[][] ways, double x, double y, double z, double grow) {
		for (double[] w : ways) {
			double dx = w[3] - w[0], dz = w[5] - w[2], l2 = dx * dx + dz * dz, u = Math.max(0, Math.min(1, ((x - w[0]) * dx + (z - w[2]) * dz) / l2)), px = w[0] + dx * u, pz = w[2] + dz * u, d = Math.hypot(x - px, z - pz), f = w[1] + (w[4] - w[1]) * u;
			double r = w[6] + grow; if (d > r) continue;
			double floor = Math.floor(f + .001), top = floor + 1 + (w[6] + .8 + grow) * Math.sqrt(Math.max(0, 1 - d * d / (r * r))) + 1.6;
			if (y >= floor - grow && y <= top) return new double[] {1, floor, Math.signum(w[4] - w[1]) * dx, Math.signum(w[4] - w[1]) * dz, d, f - floor};
		}
		return null;
	}
	/** The foot of a stair that starts inside a ward: solid under its steps. */
	private static boolean ramp(int x, int y, int z) {
		for (double[] w : WAYS) {
			if (w[1] == w[4]) continue; double dx = w[3] - w[0], dz = w[5] - w[2], l2 = dx * dx + dz * dz, u = ((x - w[0]) * dx + (z - w[2]) * dz) / l2; if (u < 0 || u > 1) continue;
			double d = Math.hypot(x - w[0] - dx * u, z - w[2] - dz * u), f = Math.floor(w[1] + (w[4] - w[1]) * u + .001); if (d < w[6] * .8 && y < f && y >= Math.min(w[1], w[4])) return true;
		}
		return false;
	}
	private double mound(int x, int y, int z) { // <1 inside the hill
		double r = Math.hypot(x, z), a = Math.atan2(z, x), h = 56 - 7 * noise(a * 2.2 + 9, 1, 3), k = 39 + 4 * Math.sin(a * 5 + seed % 7) + 3 * noise(x * .12, y * .12, z * .12);
		if (y < 0) return y < -27 ? 2 : r / (k * .98);
		double t = y / h; double side = k * Math.pow(Math.max(0, 1 - t), .62) + 2.2 * Math.sin(a * 9 + y * .22) * (1 - t);
		for (int i = 0; i < 5; i++) { double q = i * 1.2566 + .5, sx = Math.cos(q) * 27, sz = Math.sin(q) * 27, sh = 30 + i * 3; if (sz > 18 || y >= sh - 2) continue; double sr = 7.5 * Math.pow(Math.max(0, 1 - y / sh), .7) + .6 * Math.sin(a * 7 + y * .4) * (1 - y / sh); if (Math.hypot(x - sx, z - sz) < sr) return .5; } // chimneys
		return r / Math.max(.01, side);
	}
	private String anthill(int x, int y, int z) {
		double m = mound(x, y, z); double[] t = way(WAYS, x, y, z, 0);
		boolean room = ward(x, y, z, 0), in = room || t != null;
		if (!in && m >= 1) { if (z > 34 && z < 50 && Math.abs(x) <= 4 && y == 0) return mix("formic_tiles", "formic_soil", "formic_bricks", x, y, z); return null; }
		double h = hash(x, y, z);
		if (room && ramp(x, y, z)) return "formic_bricks";
		if (in) {
			double[] w = nearest(x, y, z);
			if (room && w != null) { String s = wardInside(x, y, z, w, h); if (s != null) return s; }
			if (t != null && !room && y == t[1] && t[4] > 2 && h < .06) return h < .02 ? "ant_store" : h < .04 ? "egg_sac" : "formic_sprout";
			return AIR;
		}
		// walls: combs behind the nurseries, clay everywhere else
		boolean near = ward(x, y, z, 1.2) || way(WAYS, x, y, z, 1.1) != null;
		if (near) {
			double[] w = nearest(x, y, z); boolean floor = ward(x, y + 1, z, 0) || way(WAYS, x, y + 1, z, 0) != null;
			if (floor) { if (w == WARDS[4] && Math.hypot(x, z + 4) < 13) { double r = Math.hypot(x, z + 4); return Math.abs(r - 9) < .6 ? "chiseled_formic" : Math.abs(Math.sin(Math.atan2(z + 4, x) * 4)) * r < .7 ? "polished_formic" : "formic_tiles"; } return mix("formic_tiles", "formic_bricks", "formic_soil", x, y, z); }
			if (w == WARDS[3] || w == WARDS[2]) return h < .16 ? "formic_lamp" : "nursery_comb";
			if (h < .035) return "formic_lamp";
			return mix("formic_bricks", "formic_rock", "cracked_formic_bricks", x, y, z);
		}
		if (y < 0) return m > .93 ? null : mix("formic_rock", "formic_soil", "formic_rock", x, y, z);
		if (m > .90) { // the skin of the hill, with holes that glow at night
			double a = Math.atan2(z, x); if (y > 6 && y < 44 && mod((int) Math.round(a * 9) + y / 7 * 3, 11) == 0 && mod(y, 7) < 2) return h < .5 ? "formic_lamp" : "nursery_comb";
			return m > .955 && y < 30 && noise(x * .2, y * .1, z * .2) > .62 ? "formic_moss" : mix("formic_rock", "formic_soil", "formic_bricks", x, y, z);
		}
		return mix("formic_rock", "formic_soil", "formic_rock", x, y, z);
	}
	private static double[] nearest(double x, double y, double z) { double[] b = null; double d = 1.9; for (double[] w : WARDS) { double u = (x - w[0]) / w[3], v = (y - w[1]) / w[4], k = (z - w[2]) / w[5], q = u * u + v * v + k * k; if (q < d) { d = q; b = w; } } return b; }
	private String wardInside(int x, int y, int z, double[] w, double h) {
		int f = (int) w[1]; double r = Math.hypot(x - w[0], z - w[2]);
		if (w == WARDS[4]) { // the queen's hall: columns, a dais of amber, eggs in rows
			double q = Math.hypot(x, z + 16); if (y == f && q < 5) return q > 4 ? "formic_brick_slab" : "polished_formic";
			if (y == f + 1 && q < 1 && x == 0) return "altar[boss=9]"; if (y == f + 1 && Math.abs(q - 3) < .5 && Math.abs(x) == 3) return "minecraft:candle[candles=4,lit=true]";
			for (int i = 0; i < 6; i++) { double a = i * 1.0472 + .52; if (Math.hypot(x - Math.cos(a) * 11.6, z + 4 - Math.sin(a) * 10.2) < 1.25) return y == f + 5 ? "formic_lamp" : y == f || y > f + 9 ? "chiseled_formic" : "formic_pillar"; }
			if (y == f && r > 13.2 && mod(x + z, 2) == 0) return h < .5 ? "egg_sac" : "royal_jelly_block";
			return null;
		}
		if (w == WARDS[2] || w == WARDS[3]) { if (y == f && r > 3.4 && r < 7.2 && Math.abs(z - w[2]) > 1.6 && Math.abs(x - w[0]) > 1.6 && mod(x, 2) == 0 && mod(z, 2) == 0) return h < .6 ? "egg_sac" : h < .7 ? "brood_nest[who=0]" : "royal_jelly_block"; return null; }
		if (w == WARDS[0]) { if (r > 4 && Math.abs(z - w[2]) > 1.8 && x < w[0] + 5 && y < f + 1 + (int) (3.4 * noise(x * .4, 5, z * .4)) && y < f + 3) return h < .8 ? "ant_store" : "minecraft:honey_block"; return null; }
		if (w == WARDS[1]) { if (y == f && r > 6.2 && Math.abs(z - w[2]) > 3 && mod(z, 3) == 0) return "weapon_rack[facing=" + (z > w[2] ? "north" : "south") + "]"; return null; }
		if (w == WARDS[5]) { if (y == f && r > 5 && r < 10 && mod(x, 4) == 0 && mod(z, 4) == 0) return h < .5 ? "minecraft:brown_mushroom_block" : "plumpcap_block"; if (y == f && r < 10 && h < .10 && mod(x, 4) != 0) return h < .05 ? "formic_sprout" : null; return null; }
		return null;
	}

	// ------------------------------------------------------------------ the Moth Garden: a dome of wing silk over a flowering bowl, a gallery half way up, a throne in the light

	private String garden(int x, int y, int z) {
		double r = Math.hypot(x, z), a = Math.atan2(z, x), h = hash(x, y, z), R = 39; double dome = Math.sqrt(Math.max(0, R * R - r * r)) * 1.04;
		boolean gate = Math.abs(x) <= 3 && z > 30 && y >= 1 && y <= 6 - Math.abs(x) * .6;
		if (gate && z <= 47) return z == 38 && y == 6 ? "chiseled_pollen" : AIR;
		if (z > 38 && z <= 47 && Math.abs(x) <= 5) { if (y == 0) return Math.abs(x) <= 2 ? "pollen_tiles" : "polished_pollen"; if (y >= 1 && y <= 7 - (Math.abs(x) - 4) && Math.abs(x) >= 4) return mod(z, 4) == 2 ? "pollen_pillar" : y <= 1 ? "pollen_brick_wall" : null; if (y == 7 && Math.abs(x) <= 4 && mod(z, 4) == 2) return "pollen_bricks"; if (y > 0) return null; }
		if (r > R + 1.6 || y > dome + 1.6 && y > 0) return null;
		if (y < 0) return y < -3 ? null : r < R ? mix("pollen_rock", "pollen_dust", "pollen_rock", x, y, z) : null;
		// the shell: ribs of stone, silk between them, a painted eye in every second field
		if (y > 0 && y > dome - 1.2 || y > 0 && r > R - 1.2) {
			double rib = Math.abs(turn(a * 12 / (2 * Math.PI)) - .5); int band = (int) Math.round(Math.toDegrees(Math.atan2(y, r)));
			if (rib > .5 - 1.3 / Math.max(4, r)) return y % 9 == 0 ? "pollen_lamp" : "pollen_pillar"; if (y < 4) return y == 3 ? "chiseled_pollen" : "pollen_bricks"; if (band == 30 || band == 31 || band == 62) return "polished_pollen";
			double mid = (turn(a * 12 / (2 * Math.PI)) - .5) * 2 * Math.PI * r / 12, up = y - 13; if (((int) Math.floor(a * 12 / (2 * Math.PI)) & 1) == 0 && Math.hypot(mid, up) < 4.4) { double q = Math.hypot(mid, up); return q < 1.2 ? "minecraft:black_stained_glass" : q < 2.6 ? "wing_eye" : q < 3.6 ? "minecraft:yellow_stained_glass" : "minecraft:magenta_stained_glass"; }
			return noise(x * .3, y * .3, z * .3) > .56 ? "minecraft:pink_stained_glass" : noise(x * .2, y * .2, z * .2) > .5 ? "wing_silk" : "minecraft:white_stained_glass";
		}
		// a gallery along the wall, two stairs up to it
		boolean ring = r > 24.5 && r < R - 1.2;
		if (ring && y == 13) return stairwell(x, z) ? AIR : r < 26 ? "chiseled_pollen" : "pollen_tiles";
		if (ring && y == 14 && r < 25.6 && !stairwell(x, z)) return "pollen_brick_wall"; if (ring && y == 12 && r < 26 && !stairwell(x, z)) return "pollen_brick_slab[type=top]";
		if (r > 24.4 && r < 26.2 && Math.abs(turn(a * 12 / (2 * Math.PI) + .5) - .5) < .055 && y < 13 && y > 0) return y == 1 || y == 12 ? "chiseled_pollen" : "pollen_pillar";
		for (int s = -1; s <= 1; s += 2) { // straight flights hugging the wall
			int u = z + 9; if (x * s >= 30 && x * s <= 32 && u >= 0 && u <= 13) { if (y == 13 - u) return "pollen_brick_stairs[facing=north]"; if (y < 13 - u && y > 0) return "pollen_bricks"; if (y > 13 - u && y < 18 - u + 1) return AIR; }
		}
		// the throne mound: petals of stone around a pool of light
		double tr = Math.hypot(x, z + 22);
		if (z < -8 && tr < 14) { int st = (int) Math.min(6, Math.floor(14.6 - tr)); if (y <= st && y > 0) { boolean path = Math.abs(x) <= 3 && z > -22; if (path && y == st && st < 6) return "pollen_brick_stairs[facing=north]"; return y == st ? tr < 8 ? "pollen_tiles" : "pollen_moss" : "pollen_rock"; } if (y == 7 && x == 0 && z == -28) return "pollen_lamp"; if (y == 7 && tr > 5.6 && tr < 6.6 && Math.abs(x) > 3 && h < .4) return "moth_bell"; }
		if (tr < 14 && z < -30 && y > 6 && y < 24) { double q = Math.abs(x) - 2 - (y - 7) * .75; if (z == -33 && Math.abs(q) < 5 + 0 && y < 7 + 16 && Math.abs(x) < 15 && Math.abs(x) > 1) { double e = Math.hypot(Math.abs(x) - 8, y - 16); return e < 1.2 ? "minecraft:black_concrete" : e < 2.4 ? "wing_eye" : e < 3.4 ? "pollen_lamp" : "wing_silk"; } }
		if (y == 0) { double p = Math.abs(Math.sin(a * 3)) * r; if (Math.abs(x) <= 3 && z > -9 || Math.abs(r - 16) < 1.2 || Math.abs(z) < 2 && r > 16) return h < .2 ? "polished_pollen" : "pollen_tiles"; if (r < 8 && z > -9) return "minecraft:water"; return "pollen_moss"; }
		// trees of petals and beds of flowers
		String tree = petals(x, y, z, 14, 20); if (tree == null) tree = petals(x, y, z, -14, 20); if (tree == null) tree = petals(x, y, z, 17, -2); if (tree == null) tree = petals(x, y, z, -17, -2); if (tree != null) return tree;
		if (y == 1 && r > 9 && r < 24 && Math.abs(x) > 3 && Math.abs(r - 16) > 1.4 && !(Math.abs(z) < 2 && r > 16) && tr > 14.6 && h < .42) return h < .10 ? "moth_bell" : h < .16 ? "mantis_orchid" : h < .20 ? "dawn_lily" : h < .21 ? "egg_sac" : "pollen_grass";
		// cocoons on threads under the light
		if (y > 20 && r < 26 && mod(x, 7) == 3 && mod(z, 7) == 3 && hash(x, 0, z) < .6) { int low = 22 + (int) (hash(x, 1, z) * 8); if (y == low) return hash(x, 2, z) < .5 ? "pollen_lamp" : "cocoon"; if (y > low) return "minecraft:chain"; }
		return AIR;
	}
	private static boolean stairwell(int x, int z) { return Math.abs(x) >= 29 && Math.abs(x) <= 33 && z >= -8 && z <= 3; }
	private String petals(int x, int y, int z, int cx, int cz) {
		int dx = x - cx, dz = z - cz; if (Math.abs(dx) > 7 || Math.abs(dz) > 7 || y < 1 || y > 13) return null;
		double lean = Math.sin(y * .5 + cx) * .8; if (y < 9 && Math.hypot(dx - lean, dz) < (y < 2 ? 1.5 : .9)) return "petalwood_log[axis=y]";
		double q = Math.pow(dx / 6.2, 2) + Math.pow(dz / 6.2, 2) + Math.pow((y - 9.5) / 3.2, 2); return q < 1 && q > .30 + .35 * hash(x, y, z) - .3 && hash(x, y, z) < .9 ? "petalwood_leaves[persistent=true]" : null;
	}

	// ------------------------------------------------------------------ the Mantis Pagoda: four roofs over four floors of duels, a walled court with a pond in front

	private static final int[] FLOORS = {0, 14, 27, 40, 53}, HALF = {17, 14, 11, 8};
	private String pagoda(int x, int y, int z) {
		int ax = Math.abs(x), az = Math.abs(z); double h = hash(x, y, z);
		if (y < 0) return y < -3 || ax > 31 || z < -30 || z > 42 ? null : "jade_rock";
		// the court
		if (y == 0 && (ax <= 30 && z >= -28 && z <= 42) && !(ax <= 17 && az <= 17)) {
			if (ax <= 2 && z > 0) return mod(z, 3) == 0 ? "chiseled_jade" : "jade_tiles"; double p = Math.hypot((ax - 17) / 8.0, (z - 30) / 7.0); if (p < 1) return p > .82 ? "jade_brick_slab[type=double]" : "minecraft:water"; return h < .3 ? "jade_gravel" : "jade_moss";
		}
		if (y > 0 && y < 7 && (ax == 30 && z >= -28 && z <= 42 || (z == -28 || z == 42) && ax <= 30)) {
			if (z == 42 && ax <= 3 && y < 6) return AIR; if (y == 1) return "jade_bricks"; if (y <= 4) return mod(x + z, 6) == 0 ? "jade_pillar" : "paper_wall"; if (y == 5) return "jade_lacquer"; return "jade_brick_slab";
		}
		if (z >= 41 && z <= 43 && ax >= 4 && ax <= 5 && y < 9 && y > 0) return "jade_lacquer"; if (z >= 40 && z <= 44 && ax <= 8 - (y - 9) && y >= 9 && y <= 10) return y == 9 ? "jade_brick_slab[type=double]" : "jade_tiles";
		if (y == 1 && ax > 4 && ax < 29 && z > 18 && z < 41 && Math.hypot((ax - 17) / 8.0, (z - 30) / 7.0) > 1.15 && h < .12) return h < .04 ? "mantis_orchid" : "jade_reed";
		if (y >= 1 && y <= 4 && ax == 6 && z > 18 && z < 40 && mod(z, 7) == 0) return y == 4 ? "jade_brick_slab" : y == 3 ? "jade_lamp" : "jade_brick_wall";
		if (ax > 17 + 6 && !(y > 5)) return y > 0 && ax < 30 && z > -28 && z < 42 ? AIR : null;
		// the tower
		int f = 3; while (f > 0 && y < FLOORS[f]) f--;
		int H = HALF[f], base = FLOORS[f], up = y - base, top = FLOORS[f + 1] - base;
		if (y >= FLOORS[3] + 13) { int k = y - 53; int w = 10 - k; if (k < 10 && ax <= w && az <= w) return k < 9 && ax < w - 1 && az < w - 1 ? "jade_lacquer" : "jade_tiles"; if (k >= 9 && k < 20 && ax == 0 && az == 0) return k == 19 ? "jade_lamp" : k % 3 == 0 ? "minecraft:gold_block" : "jade_brick_wall"; return null; }
		int roof = top - 3; // each roof hangs out over the floor below, its corners turn up
		if (up >= roof - 1) {
			int out = H + 5 - (up - roof) * 2, m = Math.max(ax, az), n = Math.min(ax, az); double lift = Math.pow(n / (double) Math.max(1, H + 5), 4) * 2.4;
			int line = up - (int) Math.round(lift);
			if (m > H && line >= roof - 1 && line <= roof + 1) { int o = H + 5 - (line - roof + 1) * 2 + 1; if (m <= o && m > o - 3) return line == roof - 1 && m == o ? mod(x + z, 4) == 0 ? "jade_lamp" : "jade_brick_slab[type=top]" : "jade_tiles"; }
		}
		if (ax > H || az > H) return y > 0 && ax < 30 && z > -28 && z < 42 && y < 7 ? AIR : null;
		if (up == 0) { if (f > 0 && stairHole(f, x, z)) return AIR; double q = Math.max(ax, az); return q == H ? "jade_lacquer" : f == 3 && q < 6 ? (q == 5 ? "chiseled_jade" : Math.abs(ax - az) < 1 ? "polished_jade" : "jade_tiles") : (mod(x, 4) == 0 || mod(z, 4) == 0) ? "jade_lacquer" : "scaleswood_planks"; }
		if (ax == H || az == H) { // walls of paper between red posts; a door in front on the ground, balconies above
			int t = ax == H ? z : x; boolean front = z == H; if (front && ax <= 2 && up <= 5 && (f == 0)) return up == 5 && ax == 2 ? "jade_lacquer" : AIR;
			if (Math.abs(t) == H || mod(t + 100, 5) == 0) return "jade_lacquer"; if (up == 1 || up == top - 1) return "jade_bricks"; if (up == 6) return "scaleswood_planks"; return up > 7 ? "minecraft:green_stained_glass" : "paper_wall";
		}
		String st = flight(f, x, up, z); if (st != null) return st;
		if (up == top - 1 && (mod(x, 5) == 0 || mod(z, 5) == 0)) return f < 3 && stairHole(f + 1, x, z) ? AIR : "jade_lacquer";
		for (int sx = -1; sx <= 1; sx += 2) if (ax == H - 4 && az == H - 4) return up == 1 || up == top - 1 ? "chiseled_jade" : "jade_pillar";
		if (f == 0 && z < -9 && ax <= 4 && up <= 9) return ax == 0 && z == -13 && up == 1 ? "altar[boss=10]" : z == -14 && up <= 8 ? up == 8 ? "minecraft:gold_block" : ax <= 1 && up > 2 ? "jade_lacquer" : "polished_jade" : up == 1 && z == -12 && ax == 2 ? "minecraft:candle[candles=3,lit=true]" : AIR;
		if (up == top - 2 && mod(x, 8) == 4 && mod(z, 8) == 4) return "jade_lamp"; if (up == top - 1 && mod(x, 8) == 4 && mod(z, 8) == 4) return "minecraft:chain";
		if (f == 3 && up == 1 && Math.max(ax, az) == 6 && h < .12) return "minecraft:candle[candles=2,lit=true]";
		if (f == 1 && up <= 3 && ax == H - 1 && Math.abs(z) < 8 && mod(z, 3) != 0 && z < 4) return "minecraft:bookshelf";
		return AIR;
	}
	/** Flights climb along the side walls, right and left in turn; the hole above each is as long as a tall one needs. */
	private static int along(int f, int x, int z) { int H = HALF[f + 1], s = (f & 1) == 0 ? 1 : -1; return x * s < H - 4 || x * s > H - 3 ? -1 : z * s + H - 2; }
	private static boolean stairHole(int f, int x, int z) { int u = along(f - 1, x, z), t = FLOORS[f] - FLOORS[f - 1]; return u >= t - 7 && u <= t - 2; }
	private static String flight(int f, int x, int up, int z) {
		if (f > 2) return null; int u = along(f, x, z), t = FLOORS[f + 1] - FLOORS[f]; if (u < 0 || u > t - 2) return null;
		int step = u + 1; return up == step ? "scaleswood_stairs[facing=" + ((f & 1) == 0 ? "south" : "north") + "]" : up == step - 1 ? "scaleswood_planks" : up > step && up < step + 5 ? AIR : null;
	}

	// ------------------------------------------------------------------ the Bed: a dry river cut by something with a hundred legs, winding down to where it sleeps

	private static final double[][] COURSE = new double[640][]; // x, floor, z of a shrinking spiral
	static { for (int i = 0; i < COURSE.length; i++) { double u = i / (COURSE.length - 1.0), a = Math.PI / 2 - Math.max(0, u - .02) * 2 * Math.PI * 2.09, r = 42 - 33 * Math.pow(u, .92) + 8 * Math.max(0, 1 - u * 45); COURSE[i] = new double[] {Math.cos(a) * r, 1 - 22 * Math.min(1, u * 1.08), Math.sin(a) * r}; } }
	private static int[] on(double u, double aside) { int k = (int) (u * (COURSE.length - 1)); double[] a = COURSE[Math.max(0, k - 4)], b = COURSE[Math.min(COURSE.length - 1, k + 4)], c = COURSE[k]; double dx = b[0] - a[0], dz = b[2] - a[2], l = Math.hypot(dx, dz); int x = (int) Math.round(c[0] - dz / l * aside), z = (int) Math.round(c[2] + dx / l * aside); return new int[] {x, (int) Math.floor(find(x, z)[1]), z}; }
	private static Object[] spot(double u, double aside, String loot) { int[] p = on(u, aside); return new Object[] {p[0], p[1], p[2], loot}; }
	private static int[] foe(double u, int who) { int[] p = on(u, 0); return new int[] {p[0], p[1], p[2], who}; }
	private final double[][] near = new double[128 * 128][];
	private double[] course(int x, int z) { int at = (x & 127) << 7 | z & 127; double[] o = near[at]; if (o == null) near[at] = o = find(x, z); return o; }
	private static double[] find(int x, int z) { double b = 1e9; int k = 0; for (int i = 0; i < COURSE.length; i++) { double d = Math.pow(COURSE[i][0] - x, 2) + Math.pow(COURSE[i][2] - z, 2); if (d < b) { b = d; k = i; } } return new double[] {Math.sqrt(b), COURSE[k][1], k / 4.0, COURSE[Math.min(COURSE.length - 1, k + 6)][0] - COURSE[Math.max(0, k - 6)][0], COURSE[Math.min(COURSE.length - 1, k + 6)][2] - COURSE[Math.max(0, k - 6)][2]}; }
	private String bed(int x, int y, int z) {
		double r = Math.hypot(x, z), h = hash(x, y, z); if (r > 49) return null;
		double[] c = course(x, z); double wide = 3.6 + .5 * Math.sin(c[2] * .7); boolean lair = r < 11;
		int floor = lair ? -22 : (int) Math.floor(c[1]) - 1;
		if (lair) { // the chamber in the middle, open to the sky through a ring of ribs
			if (y < -24) return null; if (y <= floor) return y == floor ? r < 3.4 ? "scarlet_lamp" : Math.abs(r - 7) < .6 ? "chiseled_scarlet" : "scarlet_tiles" : "scarlet_rock";
			double a = Math.atan2(z, x), rib = Math.abs(Math.sin(a * 5)); if (y > floor + 1 && rib * r < 1.0 + .1 * r * 0 && Math.abs(r - (10.4 - Math.pow(Math.max(0, y + 14) / 15.0, 2) * 5)) < 1.1 && y < 3) return "minecraft:bone_block";
			if (y == floor + 1 && r > 8.6 && h < .10) return h < .04 ? "skull_pile[facing=north]" : "scarlet_whip"; if (x == 0 && z == 0 && y == floor + 1) return "altar[boss=11]";
			return y < 2 ? AIR : y < 12 && r < 11 ? AIR : null;
		}
		double top = 4 + 2.5 * noise(x * .1, 2, z * .1) * Math.max(0, 1 - Math.max(0, r - 40) / 9);
		boolean in = c[0] < wide && y > floor && c[2] >= 0; double roof = floor + 7 + 0; boolean arch = mod((int) c[2], 11) < 2 && c[2] > 6; // shells it has shed, standing over the way
		if (in) {
			if (arch) { double q = Math.hypot(c[0] / wide, (y - floor) / 6.4); if (q > .86 && y < floor + 7) return h < .9 ? "scolo_shell" : "scarlet_lamp"; }
			if (y == floor + 1 && c[0] > wide - 1.4 && h < .22) return h < .06 ? "scarlet_whip" : h < .09 ? "skull_pile[facing=east]" : h < .12 ? "egg_sac" : "scarlet_whip";
			if (y > roof && y <= top) return y > -4 || noise(x * .15, y * .2, z * .15) < .30 ? AIR : wall(x, y, z, h, 9); // an open canyon above, a tunnel further down
			return y <= Math.max(top, roof) + 6 ? AIR : null;
		}
		if (c[0] < wide && y == floor) return c[0] < 1.3 ? h < .5 ? "polished_scarlet" : "scarlet_tiles" : mix("scarlet_ash", "scarlet_bricks", "scarlet_rock", x, y, z);
		if (y < -26) return null; if (y > top) { if (y < top + 5 && c[0] < wide + 1.2 && c[0] > wide && mod((int) c[2], 5) == 0) { return "minecraft:bone_block"; } return c[0] < wide + 2 && y < 10 ? AIR : null; }
		if (r > 45 + 2 * noise(x * .2, 1, z * .2) && y < 1) return null;
		if (y > top - 1) return noise(x * .15, 4, z * .15) > .5 ? "scarlet_moss" : "scarlet_ash";
		return wall(x, y, z, h, c[0] - wide);
	}
	private String wall(int x, int y, int z, double h, double deep) { if (deep < 1.4) { if (h < .03) return "scarlet_lamp"; if (mod(y, 5) == 0) return "scolo_shell"; return mix("scarlet_bricks", "scarlet_rock", "cracked_scarlet_bricks", x, y, z); } return mix("scarlet_rock", "scarlet_ash", "scarlet_rock", x, y, z); }

	// ------------------------------------------------------------------ the Pit: a stepped well under a snake of stone, a ramp around the wall, water and gold at the bottom

	private static double slope(double a) { return turn((a + Math.PI * 1.5) / (2 * Math.PI)); }
	/** Rooms cut into the rock behind the ramp: which way (0 east, 1 west, 2 north, 3 south) and the height of the floor. */
	private static final int[][] CELLS = {{0, -9}, {1, -15}, {2, -18}, {3, -24}};
	private static boolean cell(int x, int y, int z, int g) {
		for (int[] c : CELLS) { int out = c[0] == 0 ? x : c[0] == 1 ? -x : c[0] == 2 ? -z : z, side = c[0] < 2 ? z : x; if (out >= 29 - g && out <= 37 + g && Math.abs(side) <= 4 + g && y > c[1] - g && y <= c[1] + 5 + g && (out > 31 || Math.abs(side) <= 1 + g)) return true; }
		return false;
	}
	private String pit(int x, int y, int z) {
		double r = Math.hypot(x, z), a = Math.atan2(z, x), h = hash(x, y, z); if (r > 39.5 && !(Math.abs(x) <= 5 && z > 0 && z < 46)) return null;
		int L = 12, bottom = -35; double R = 25; // one turn of the ramp takes twelve blocks down; three turns to the floor
		if (y > 0) { // the temple over the mouth: columns wound with snakes, a roof with a hole for the sun
			if (r > 32 && r < 35 && y < 13) { double k = turn(a * 14 / (2 * Math.PI)); if (Math.abs(k - .5) < .11 && !(Math.abs(x) <= 4 && z > 0)) { double w = Math.sin(y * .9 + Math.floor(a * 14 / (2 * Math.PI)) * 2); return Math.abs(w) > .55 && r > 33.6 ? "snake_skin" : y == 1 || y == 12 ? "chiseled_serpent" : "serpent_pillar"; } return y == 1 && r > 33 && r < 34 && !(Math.abs(x) <= 4 && z > 0) ? "serpent_brick_wall" : AIR; }
			if (y >= 13 && y <= 15 && r > 29 - (y - 13) * 3 && r < 37 - (y - 13)) return y == 13 && r > 35.4 ? "serpent_brick_slab[type=top]" : y == 15 ? "serpent_tiles" : "serpent_bricks";
			return r < 39 && y < 13 || r < 30 || Math.abs(x) <= 4 && z > 0 && y < 7 ? AIR : null;
		}
		if (y < -38) return null;
		if (r <= 30.4 || cell(x, y, z, 0)) {
			if (cell(x, y, z, 0) && r > 30.4) { int f = 0; for (int[] c : CELLS) if (y > c[1] && y <= c[1] + 5 && (c[0] == 0 ? x > 28 : c[0] == 1 ? x < -28 : c[0] == 2 ? z < -28 : z > 28)) f = c[1]; return y == f + 5 && (x + z) % 5 == 0 ? "serpent_lamp" : y == f + 1 && h < .08 && Math.max(Math.abs(x), Math.abs(z)) > 35 ? "egg_sac" : AIR; }
			if (y <= bottom) {
				if (y < bottom) return "serpent_rock"; double q = Math.hypot(x, z + 10);
				if (r > 15 && r < 21 && Math.abs(x) > 3 && Math.abs(z) > 3) return "minecraft:water";
				return q < 9 ? Math.abs(q - 6) < .6 ? "chiseled_serpent" : Math.abs(Math.sin(Math.atan2(z + 10, x) * 3 + q * .5)) < .25 ? "minecraft:gold_block" : "serpent_tiles" : mix("serpent_tiles", "polished_serpent", "serpent_bricks", x, y, z);
			}
			double t = slope(a); int above = 99;
			if (r >= R - 1) for (int k = 0; k < 3; k++) {
				int f = Math.max(bottom, (int) Math.floor(-(t + k) * L));
				if (y == f) return r < R + .8 || r > R + 4.4 ? "chiseled_serpent" : mix("serpent_tiles", "serpent_bricks", "serpent_sand", x, y, z);
				if (y > f) {
					if (above < 99 && y >= above - 1) return "serpent_bricks";
					if (r < R) return y == f + 1 && f > bottom + 1 ? mod((int) Math.round(a * 26), 5) == 0 ? "serpent_lamp" : "serpent_brick_wall" : Math.abs(turn(a * 12 / (2 * Math.PI)) - .5) < .10 && above < 99 ? "serpent_pillar" : AIR;
					return y == f + 1 && r > R + 4.2 && h < .05 ? h < .02 ? "egg_sac" : "serpent_tongue" : AIR;
				}
				above = f;
			}
			if (r >= R - 1) return "serpent_bricks";
			// the open shaft: a dais under the great snake of stone
			if (y <= bottom + 3 && z < -13 && Math.abs(x) < 9 && r < 24) { int st = Math.min(3, -13 - z); if (y - bottom <= st) return y - bottom == st && st < 3 ? "serpent_brick_stairs[facing=north]" : "polished_serpent"; }
			if (y == bottom + 4 && x == 0 && z == -19) return "altar[boss=12]";
			if (y > bottom + 8 && y < bottom + 30) { double u = (y - bottom - 8) / 22.0, sx = Math.sin(u * 9) * (8 - 4 * u), sz = -19 - Math.cos(u * 9) * 1.5, w = 2.6 - 1.0 * u; if (Math.hypot(x - sx, z - sz) < w && r < R - 1) return h < .08 ? "serpent_lamp" : "snake_skin"; }
			return AIR;
		}
		if (y == 0) return r < 39 || z > 0 ? mix("serpent_tiles", "serpent_sand", "serpent_bricks", x, y, z) : null;
		if (cell(x, y, z, 1) || r < 32) return h < .02 ? "serpent_lamp" : mix("serpent_bricks", "serpent_rock", "cracked_serpent_bricks", x, y, z);
		return r < 39 ? "serpent_rock" : null;
	}
}
