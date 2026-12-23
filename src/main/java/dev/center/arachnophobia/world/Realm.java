package dev.center.arachnophobia.world;

/**
 * The seats of the five queens and kings, plain arithmetic like {@link Vast}: a mountain the ants built, a glass garden of moths, the praying
 * colossus of the mantis, the bed of the great scolopendra and the gullet of the snake mother. Every floor is reached on foot.
 */
final class Realm {
	static final String[] SHAPES = {"anthill", "garden", "pagoda", "bed", "pit", "nautilus", "chrysalis", "hamlet"};
	static boolean is(String s) { for (String q : SHAPES) if (q.equals(s)) return true; return false; }
	private static final String AIR = "air";
	static int[] box(String s) { if (Keep.is(s)) return Keep.box(s); return switch (s) { case "anthill" -> new int[] {44, -30, 58, -44, 50}; case "garden" -> new int[] {42, -4, 46, -42, 48}; case "pagoda" -> new int[] {38, -4, 85, -52, 50}; case "bed" -> new int[] {46, -28, 26, -50, 56}; case "nautilus" -> new int[] {42, -5, 26, -38, 44}; case "chrysalis" -> new int[] {28, -6, 74, -26, 34}; default -> new int[] {42, -40, 42, -42, 54}; }; }
	static int[] door(String s) { if (Keep.is(s)) return Keep.door(s); return switch (s) { case "anthill" -> new int[] {0, 1, 46}; case "garden" -> new int[] {0, 1, 45}; case "pagoda" -> new int[] {0, 1, 38}; case "bed" -> new int[] {0, 1, 46}; case "nautilus" -> new int[] {-3, 1, 27}; case "chrysalis" -> new int[] {0, 1, 22}; default -> new int[] {0, 1, 49}; }; }
	static Object[][] chests(String s) {
		return switch (s) {
			case "anthill" -> new Object[][] {{-24, 1, 6, "larder"}, {24, 1, 4, "barracks"}, {-3, -20, -16, "treasury"}, {3, -20, -16, "realm_anthill"}, {25, -11, -8, "nest"}, {-25, -11, -8, "garden"}, {0, 13, -9, "armory"}, {9, 25, 0, "treasury"}, {-8, 13, 4, "shrine"}};
			case "garden" -> new Object[][] {{-26, 1, -14, "garden"}, {26, 1, -14, "alchemy"}, {4, 7, -24, "realm_garden"}, {-4, 7, -24, "treasury"}, {-28, 14, 8, "library"}, {28, 14, 8, "shrine"}, {0, 14, 31, "nest"}};
			case "pagoda" -> new Object[][] {{16, 1, 24, "larder"}, {-16, 1, 24, "nest"}, {27, 1, -3, "garden"}, {-27, 1, -3, "alchemy"}, {16, 1, -30, "treasury"}, {-16, 1, -30, "crypt"}, {16, 11, 26, "library"}, {-16, 11, 26, "shrine"}, {16, 11, -28, "armory"}, {-16, 11, -28, "barracks"}, {7, 29, -12, "realm_pagoda"}, {-7, 29, -12, "treasury"}};
			case "bed" -> new Object[][] {{28, 1, -20, "forge"}, {-28, 1, -20, "mine"}, {28, 1, 20, "armory"}, {-28, 1, 20, "barracks"}, {14, 10, -20, "traps"}, {-14, 10, -20, "crypt"}, {-6, -21, -8, "treasury"}, {6, -21, -8, "realm_bed"}};
			case "hamlet" -> new Object[][] {{2, 2, -23, "library"}, {16, 2, -7, "larder"}};
			case "nautilus" -> new Object[][] {pearl(.9, .5, "garden"), pearl(1.9, -.5, "larder"), pearl(2.8, .4, "library"), pearl(3.7, .1, "alchemy"), {-3, 1, -5, "realm_nautilus"}, {3, 1, -5, "treasury"}, {5, 1, 2, "shrine"}};
			case "chrysalis" -> new Object[][] {{7, 1, 5, "nest"}, {-7, 14, 5, "library"}, {7, 27, 5, "armory"}, {-7, 40, 5, "alchemy"}, {4, 53, -6, "realm_chrysalis"}, {-6, 53, 9, "treasury"}};
			default -> new Object[][] {{12, -11, -36, "larder"}, {-12, -11, -36, "nest"}, {0, -11, -40, "alchemy"}, {12, -5, -36, "crypt"}, {-12, -5, -36, "shrine"}, {0, -5, -40, "library"}, {12, 1, -36, "armory"}, {-12, 1, -36, "treasury"}, {-8, -23, -38, "realm_pit"}, {8, -23, -38, "treasury"}};
		};
	}
	static int[][] folk(String s) {
		return switch (s) {
			case "anthill" -> new int[][] {{0, 1, 30, 0}, {4, 1, 12, 0}, {-1, 1, 20, 0}, {-20, 1, 2, 2}, {20, 1, 0, 1}, {18, -11, -4, 0}, {-18, -11, -4, 2}, {8, -21, 4, 0}, {-8, -21, 4, 0}, {0, 13, 6, 1}, {0, -21, -6, 3}};
			case "garden" -> new int[][] {{8, 1, 24, 0}, {-8, 1, 24, 0}, {20, 1, 0, 0}, {-20, 1, 0, 1}, {24, 14, 14, 0}, {-24, 14, 14, 0}, {0, 7, -14, 3}};
			case "pagoda" -> new int[][] {{0, 1, 28, 0}, {1, 1, 18, 0}, {16, 1, 6, 0}, {-16, 1, -10, 1}, {0, 1, -20, 0}, {16, 11, 22, 0}, {-16, 11, 22, 0}, {16, 11, -24, 1}, {-16, 11, -24, 0}, {0, 29, 3, 3}};
			case "bed" -> new int[][] {{5, 1, 24, 0}, {-5, 1, 22, 0}, {21, 1, 16, 1}, {-21, 1, -14, 1}, {5, 1, -16, 0}, {-6, 1, -14, 2}, {14, 10, 10, 0}, {-14, 10, -8, 0}, {4, -21, 8, 0}, {0, -21, 4, 3}};
			case "hamlet" -> new int[][] {{6, 1, 3, 4}, {13, 2, 10, 4}, {-13, 2, 10, 5}, {-14, 2, -9, 6}, {14, 2, -9, 7}, {0, 2, -18, 8}, {-2, 1, 22, 9}, {3, 1, 21, 9}, {-5, 1, -5, 10}, {5, 1, -10, 11}, {-6, 1, 4, 4}};
			case "nautilus" -> new int[][] {drift(.5, 0), drift(1.2, 1), drift(2.0, 0), drift(2.9, 0), drift(3.6, 1), {0, 1, 1, 3}};
			case "chrysalis" -> new int[][] {{0, 1, 15, 0}, {3, 14, 8, 0}, {-3, 14, -4, 1}, {-3, 27, 8, 0}, {3, 40, 8, 1}, {1, 40, 10, 0}, {0, 53, 2, 3}};
			default -> new int[][] {{0, 1, 36, 0}, {29, -5, 6, 0}, {-29, -5, -6, 0}, {24, -11, 0, 1}, {-24, -11, 8, 0}, {19, -17, 0, 0}, {0, -23, 9, 0}, {3, -11, -30, 1}, {-3, -5, -30, 0}, {4, 1, -30, 0}, {0, -23, -28, 3}};
		};
	}
	/** Which furniture belongs here: every room of a kingdom has its own. */
	static String zone(String s, int x, int y, int z) {
		switch (s) {
			case "anthill": { double[] w = nearest(x, y, z); if (w == null || !ward(x, y, z, 0)) return "ant_way"; int i = 0; while (WARDS[i] != w) i++; return new String[] {"ant_store", "ant_guard", "ant_nurse", "ant_nurse", "ant_queen", "ant_farm", "ant_guard"}[i]; }
			case "garden": return y > 12 ? x > 0 ? "moth_loom" : "moth_books" : z < -8 && y > 6 ? "moth_throne" : "moth_lawn";
			case "pagoda": return y > 44 || z > 32 ? "bare" : y > 27 ? "man_skull" : y >= 10 ? x > 0 ? "man_books" : "man_dojo" : Math.abs(x) > 11 ? z < -14 ? "man_belly" : "man_hall" : "man_garden";
			case "hamlet": return "bare";
			case "nautilus": { if (Math.hypot(x, z) < 9) return "end_pearl"; int c = (int) (theta(x, z) / .8); return new String[] {"end_shore", "end_reef", "end_pearl", "end_stars", "end_reef", "end_pearl", "end_stars", "end_stars"}[Math.min(7, c)]; }
			case "chrysalis": return y < 13 ? "end_hatch" : y < 26 ? "end_stars" : y < 39 ? "end_wings" : y < 52 ? "end_dusk" : "end_throne";
			case "bed": return y > 17 ? "bare" : y < -5 ? "leg_lair" : Math.abs(x) > 17 ? "leg_forge" : "leg_way";
			default: return z > -22 || y > 11 ? "snake_yard" : y < -12 && Math.abs(x) < 16 ? "snake_heart" : Math.abs(x) < 7 ? "snake_hoard" : y < -6 ? x > 0 ? "snake_wreck" : "snake_nest" : y < 0 ? x > 0 ? "snake_skins" : "snake_venom" : "snake_hoard";
		}
	}

	private final String shape; private final long seed; private final Keep keep;
	Realm(String shape, long seed) { this.shape = shape; this.seed = seed; keep = Keep.is(shape) ? Keep.of(shape) : null; }
	String at(int x, int y, int z) { if (keep != null) return keep.at(x, y, z); return switch (shape) { case "anthill" -> anthill(x, y, z); case "garden" -> garden(x, y, z); case "nautilus" -> nautilus(x, y, z); case "chrysalis" -> chrysalis(x, y, z); default -> null; }; }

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
			if (floor) { if (w == WARDS[4] && Math.hypot(x, z + 4) < 13) { double r = Math.hypot(x, z + 4); return Math.abs(r - 9) < 1.1 ? Math.abs(r - 9) < .6 ? "honey_lamp" : "chiseled_honey" : Math.abs(Math.sin(Math.atan2(z + 4, x) * 4)) * r < .9 ? "polished_honey" : "formic_tiles"; } if (hash(x >> 1, 9, z >> 1) < .10 && y != 0) return "honeycomb_wall"; return mix("formic_tiles", "formic_bricks", "formic_soil", x, y, z); }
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
			for (int i = 0; i < 4; i++) { double a = i * 1.571 + .2, cx = Math.cos(a) * 7, cz = -4 + Math.sin(a) * 6.4, low = f + 8 + (i % 2) * 1.6, d = Math.pow((x - cx) / 1.4, 2) + Math.pow((y - low) / 1.9, 2) + Math.pow((z - cz) / 1.4, 2); if (d < 1) return d < .4 ? "honey_lamp" : "amber_fossil"; if (Math.hypot(x - cx, z - cz) < .6 && y > low) return "wax_block"; } // drops of amber as big as a man, still growing
			if (y >= f + 2 && y < f + 9 && Math.abs(x) <= 5 && z <= -17 && z >= -19) { double e = Math.pow(x / 5.2, 2) + Math.pow((y - f - 1) / 8.0, 2); if (e < 1) return e > .74 ? "chiseled_honey" : e > .5 ? "honeycomb_wall" : mod(x + y, 3) == 0 ? "honey_lamp" : "amber_fossil"; } // the wall behind her
			if (y == f && r > 13.2 && mod(x + z, 2) == 0) return h < .5 ? "egg_sac" : "royal_jelly_block";
			return null;
		}
		if (w == WARDS[2] || w == WARDS[3]) { for (int i = 0; i < 4; i++) { double a = i * 1.571 + .78, cx = w[0] + Math.cos(a) * 5, cz = w[2] + Math.sin(a) * 4.6, d = Math.pow((x - cx) / 1.5, 2) + Math.pow((y - f - .8) / 1.7, 2) + Math.pow((z - cz) / 2.3, 2); if (d < 1) return d < .3 ? "honey_lamp" : mod(z, 2) == 0 ? "minecraft:smooth_quartz" : "wax_block"; } if (y == f && r > 3.4 && r < 7.2 && Math.abs(z - w[2]) > 1.6 && Math.abs(x - w[0]) > 1.6 && mod(x, 2) == 0 && mod(z, 2) == 0) return h < .6 ? "egg_sac" : h < .7 ? "brood_nest[who=0]" : "royal_jelly_block"; return null; }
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
		double q = Math.pow(dx / 6.2, 2) + Math.pow(dz / 6.2, 2) + Math.pow((y - 9.5) / 3.2, 2); return q < 1 && q > .30 + .35 * hash(x, y, z) - .3 && hash(x, y, z) < .9 ? hash(y, x, z) < .55 ? "minecraft:cherry_leaves[persistent=true]" : "petalwood_leaves[persistent=true]" : null;
	}

	private static double limb(double x, double y, double z, double ax, double ay, double az, double bx, double by, double bz, double ra, double rb) {
		double dx = bx - ax, dy = by - ay, dz = bz - az, u = Math.max(0, Math.min(1, ((x - ax) * dx + (y - ay) * dy + (z - az) * dz) / (dx * dx + dy * dy + dz * dz)));
		return Math.sqrt(Math.pow(x - ax - dx * u, 2) + Math.pow(y - ay - dy * u, 2) + Math.pow(z - az - dz * u, 2)) - ra - (rb - ra) * u;
	}
	private static double climb(int k, int x, int z) {
		int s = (k & 1) == 0 ? 1 : -1; double r = Math.hypot(x, z - 2); if (r < 5.6 || r > 10.2 || k > 3) return -1;
		double a = Math.toDegrees(Math.atan2(z - 2, x * s)), u = (68 - a) / 136; return u < 0 || u >= 1 ? -1 : u;
	}
	private static final int STOREY = 13;
	// ------------------------------------------------------------------ the Nautilus: an empty shell on the reef of the End, one chamber after another, each smaller, to the pearl

	private static final double COIL = Math.log(3) / (2 * Math.PI);
	/** How far into the shell, in radians from the mouth. */
	private static double theta(double x, double z) { double a = (Math.PI / 2 - Math.atan2(z, x)) % (2 * Math.PI); return a < 0 ? a + 2 * Math.PI : a; }
	private static int[] inShell(double t, double aside) { double o = 40 * Math.exp(-COIL * t), in = Math.max(o / 3, 9.7), c = (o + in) / 2, r = c + aside * (o - in) * .32, a = Math.PI / 2 - t; return new int[] {(int) Math.round(Math.cos(a) * r), 1, (int) Math.round(Math.sin(a) * r)}; }
	private static Object[] pearl(double t, double aside, String loot) { int[] p = inShell(t, aside); return new Object[] {p[0], p[1], p[2], loot}; }
	private static int[] drift(double t, int who) { int[] p = inShell(t, 0); return new int[] {p[0], p[1], p[2], who}; }
	private String nautilus(int x, int y, int z) {
		double r = Math.hypot(x, z), t = theta(x, z), o = 40 * Math.exp(-COIL * t), in = o / 3, c = (o + in) / 2, w = (o - in) / 2, h = hash(x, y, z), tall = w * 1.02 + 3;
		if (y < 0) return y > -4 && r < o + 1 ? "nacre_rock" : null;
		if (r < 9.7) { // the pearl hall
			double d = Math.pow(r / 9.7, 2) + Math.pow(y / 15.0, 2); if (d >= 1) return d < 1.25 ? "polished_nacre" : null; boolean door = t > 5.2 && t < 5.75 && y < 5; if (y == 0) return r < 2.6 ? "nacre_lamp" : Math.abs(r - 5) < .5 ? "chiseled_nacre" : Math.abs(Math.sin(t * 4 + r * .5)) < .28 ? "polished_nacre" : "nacre_tiles";
			if (r > 8.3 || d > .80) return door ? AIR : y == 4 && (int) (t * 5) % 4 == 0 ? "nacre_lamp" : y % 5 == 0 ? "chiseled_nacre" : "nacre_bricks";
			double q = Math.pow(x / 2.6, 2) + Math.pow((y - 8.5) / 2.6, 2) + Math.pow(z / 2.6, 2); if (q < 1) return q > .6 ? "minecraft:pearlescent_froglight" : "nacre_lamp"; return AIR; // the pearl hangs where nothing holds it
		}
		double e = Math.pow((r - c) / w, 2) + Math.pow(y / tall, 2), inner = Math.pow((r - c) / Math.max(.5, w - 1.6), 2) + Math.pow(y / Math.max(1, tall - 1.7), 2);
		if (t > 5.1 && t < 5.85 && r < 12 && y > 0 && y < 5) return t > 5.2 && t < 5.75 ? AIR : "nacre_bricks";
		if (r <= o && e < 1) {
			boolean mouth = t < .06; if (y == 0) return Math.abs(r - c) < 1.3 ? (int) (t * r) % 4 == 0 ? "nacre_lamp" : "chiseled_nacre" : (int) (t / .8) % 2 == 0 ? mix("nacre_tiles", "polished_nacre", "nacre_sand", x, y, z) : mix("umbral_tiles", "polished_umbral", "nacre_tiles", x, y, z);
			if (inner < 1 && r > 9.7) {
				double f = t % .8, arc = f * r; if (t > .5 && arc < 1.1 && !(Math.abs(r - (c + (r < 12 ? 1 : 0))) < 1.8 && y < 5 - Math.abs(r - c) * .5)) return y == 6 && Math.abs(r - c) < 1 ? "nacre_lamp" : inner > .8 ? "chiseled_nacre" : h < .3 ? "minecraft:light_blue_stained_glass" : (y + (int) r) % 3 == 0 ? "polished_nacre" : "minecraft:white_stained_glass"; // walls the animal left behind it, thin as nails
				int room = (int) (t / .8); double mid = (t - (room + .5) * .8) * r;
				if (room == 1) for (int i = 0; i < 4; i++) { double cr = c + ((i & 1) == 0 ? w * .5 : -w * .5), cm = (i < 2 ? -1 : 1) * 4.6, d = Math.hypot(r - cr, mid - cm), top = 4 + i * 1.7; if (d < 1.7 && y < top) return d > .8 ? y % 4 == 3 ? "polished_nacre" : "nacre_bricks" : y > top - 2 ? "nacre_lamp" : "nacre_bricks"; if (d < 2.2 && y >= top && y < top + 2 && h < .5) return "vein_coral"; }
				if (room == 2) for (int i = 0; i < 3; i++) { double d = Math.pow((r - c - w * .5 * (i - 1)) / 2.2, 2) + Math.pow((mid - (i == 1 ? 5 : -4)) / 2.2, 2) + Math.pow((y - 2) / 2.4, 2); if (d < 1 && i != 1) return d < .3 ? "nacre_lamp" : "minecraft:pearlescent_froglight"; }
				if (room == 3) { double d = Math.hypot(r - c, mid); if (y == (int) (6 + 1.5 * Math.sin(t * 9)) && Math.abs(d - 3.4) < .6) return h < .4 ? "minecraft:end_rod" : "umbral_brick_slab"; if (d < 1 && y < 3) return y == 2 ? "umbral_lamp" : "umbral_pillar"; }
				return AIR;
			}
			if (mouth) return AIR; double flame = Math.sin(t * 13 + Math.sin(y * .35 + r * .2) * 1.3); return e > .74 && flame > .45 ? y > tall * .3 ? "brood_tiles" : "polished_brood" : h < .03 && y > 2 ? "nacre_lamp" : mix("polished_nacre", "nacre_tiles", "husk_tiles", x, y, z);
		}
		if (x <= 0 && x > -17 && z > 12 && z < 42) { // what is left of the animal: a hood, two eyes, arms that feel the ground
			for (int i = 0; i < 9; i++) { double b = (i - 4) * .30, y0 = 5 + 4 * Math.cos(b * 1.5), sx = -13 - 2 * Math.cos(i * 2.1), ez = 27 + (i - 4) * 3.2; if (Math.abs(i - 4) > 0 && (limb(x, y, z, 1, y0 + 3, 27 + (i - 4) * 2.2, sx * .55, y0 + 4.5, ez, 1.5, 1.1) < 0 || limb(x, y, z, sx * .55, y0 + 4.5, ez, sx, 0, ez + (i - 4) * .7, 1.1, .5) < 0)) return (x + y) % 4 == 0 ? "polished_brood" : "brood_rock"; }
			for (int q = -1; q <= 1; q += 2) { double d = Math.pow((x + 1) / 2.0, 2) + Math.pow((y - 9) / 2.4, 2) + Math.pow((z - 27 - q * 10.5) / 2.4, 2); if (d < 1) return x < -1 && Math.abs(z - 27 - q * 10.5) < 1.2 ? "minecraft:black_concrete" : "honey_lamp"; }
			if (y == 0 && Math.abs(z - 27) < 9 && x > -13) return mix("nacre_sand", "nacre_moss", "nacre_sand", x, y, z); if (Math.abs(z - 27) < 5 && y > 0 && y < 7) return AIR;
		}
		return null;
	}

	// ------------------------------------------------------------------ the Chrysalis: what hangs in it has not hatched since the void had stars. Five rooms over each other inside a cocoon as high as a tower

	private String chrysalis(int x, int y, int z) {
		double dx = x, dz = z - 2, r = Math.hypot(dx, dz), a = Math.atan2(dz, dx), h = hash(x, y, z), v = Math.abs(y - 30) / 34.0, wide = v >= 1 ? 0 : 20.5 * Math.pow(1 - Math.pow(v, 3), .45);
		if (y > 60) wide = Math.min(wide, 14 - (y - 60) * 1.1); if (y < 14) wide = Math.max(wide, 12.4);
		if (y <= 0) return y == 0 ? r < 21 + 3 * Math.sin(a * 5) ? r < 12 ? Math.abs(r - 8) < .6 ? "chiseled_umbral" : "umbral_tiles" : mix("umbral_moss", "umbral_soil", "umbral_rock", x, y, z) : null : y > -5 && r < 19 + y ? "umbral_rock" : null;
		for (int i = 0; i < 7; i++) { double g = i * .8976 + .45, d = limb(dx, y, dz, Math.cos(g) * 11, 17, Math.sin(g) * 11, Math.cos(g + .25) * 24, 0, Math.sin(g + .25) * 24, 2.0, .9); if (d < 0 && r > 11.6 && !(Math.abs(x) < 4 && z > 0 && y < 8)) return hash(x >> 1, y >> 1, z >> 1) < .3 ? "silk_block" : "umbral_pillar"; } // roots of silk
		if (Math.abs(x) <= 2 && z > 8 && z < 24 && y < 7 - Math.abs(x)) return AIR;
		if (y > 66) return r < 1.6 - (y - 66) * .12 ? y % 4 == 0 ? "umbral_lamp" : "silk_block" : null;
		if (r > wide + 1.4 || wide < 1) return Math.abs(x) < 4 && z > 0 && z < 26 && y < 7 ? AIR : null;
		boolean in = y < 62 && (r < Math.min(10.2, wide - 1.6) || y > 51 && r < wide - 1.8);
		if (in) {
			int k = Math.min(4, y / STOREY), up = y - k * STOREY; double now = climb(k, x, z), below = k > 0 ? climb(k - 1, x, z) : -1;
			if (up == 0 && k > 0) return below * STOREY > 7.6 ? AIR : k == 1 ? h < .06 ? "nacre_lamp" : "umbral_tiles" : k == 4 && Math.abs(r - 7) < .6 ? "umbral_lamp" : Math.abs(Math.sin(a * 3 + r * .4)) < .3 ? "polished_umbral" : "umbral_tiles";
			if (now >= 0) { int st = 1 + (int) (now * (STOREY - .01)); if (up == st) return "polished_umbral"; if (up == st - 1 && up > 0) return "umbral_bricks"; if (up == st + 1 && r < 6.4 && now > .16 && now < .93) return st % 4 == 0 ? "umbral_lamp" : "umbral_brick_wall"; if (up > st) return AIR; }
			if (up == STOREY - 1 && k < 4 && !(now * STOREY > 7.6)) return Math.abs(Math.sin(a * 5)) * r < .8 ? "umbral_pillar" : "nightwood_planks";
			int ax = Math.abs(x), az = Math.abs(z - 2);
			switch (k) {
				case 0 -> { for (int i = 0; i < 4; i++) { double g = i * 1.571 + .785, d = Math.pow((dx - Math.cos(g) * 4) / 1.3, 2) + Math.pow((y - 7.6) / 2.8, 2) + Math.pow((dz - Math.sin(g) * 4) / 1.3, 2); if (d < 1) return d < .3 ? "umbral_lamp" : h < .6 ? "silk_block" : "cocoon"; } if (up == 1 && r < 3 && h < .5) return "egg_sac"; }
				case 1 -> { double ring = Math.abs(Math.hypot(r - 4.2, (up - 6 - Math.sin(a) * 2.4))); if (ring < .7) return h < .3 ? "minecraft:end_rod" : "nacre_brick_slab"; double q = Math.hypot(r, up - 6); if (q < 1.7) return q < 1 ? "nacre_lamp" : "minecraft:pearlescent_froglight"; if (r < 1 && up < 4) return "umbral_pillar"; } // the sky as the moths know it
				case 2 -> { if (up >= 2 && up <= 9 && ax < 1 && az < 1) return "silk_pillar"; if (az == 0 && ax > 0 && ax < 5.4 && up > 2 && Math.hypot((ax - 2.8) / 2.7, (up - 6.4) / 3.4) < 1) { double q = Math.hypot(ax - 3, up - 7); return q < .8 ? "minecraft:black_concrete" : q < 1.8 ? "wing_eye" : "wing_silk"; } if (up == 1 && ax < 1 && az < 1) return "chiseled_umbral"; }
				case 3 -> { if (r < 2.4 && up == 1) return "umbral_moss"; double q = Math.pow(dx / 3.6, 2) + Math.pow((up - 7) / 2.6, 2) + Math.pow(dz / 3.6, 2); if (r < .8 && up < 7) return "nightwood_log[axis=y]"; if (q < 1 && h < .72) return h < .06 ? "umbral_lamp" : "nightwood_leaves[persistent=true]"; if (up == 1 && r > 2.4 && r < 3.6 && h < .5) return h < .2 ? "star_bud" : "umbral_grass"; }
				default -> { if (z == -8 && up == 1 && x == 0) return "bone_throne[facing=south]"; if (z <= -9 && z >= -10 && up < 9) { double q = Math.hypot((ax - 4.4) / 4.2, (up - 5) / 4.0); if (q < 1) { double g = Math.hypot(ax - 4.6, up - 5.4); return g < .9 ? "minecraft:black_concrete" : g < 2 ? "wing_eye" : g < 2.7 ? "umbral_lamp" : "wing_silk"; } } }
			}
			return AIR;
		}
		// the skin: ribs that turn, windows of violet glass between them, light behind
		double tw = turn(a * 9 / (2 * Math.PI) + y * .035), seg = mod(y, 9); if (r < wide - 1.2) return y % STOREY == 0 ? "umbral_bricks" : r < 11.4 ? h < .05 ? "umbral_lamp" : "umbral_bricks" : "umbral_rock";
		if (r > wide + .5) return tw < .12 || seg == 0 ? "umbral_pillar" : null; if (tw < .18 || seg == 0) return seg == 0 && tw < .18 ? "umbral_lamp" : "chiseled_umbral";
		return Math.abs(tw - .59) < .16 && seg > 2 && seg < 8 ? r > wide - .6 ? "minecraft:purple_stained_glass" : "umbral_lamp" : seg % 3 == 1 ? "silk_block" : mix("polished_umbral", "umbral_tiles", "silk_block", x, y, z);
	}
}
