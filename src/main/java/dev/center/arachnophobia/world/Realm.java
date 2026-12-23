package dev.center.arachnophobia.world;

/**
 * The seats of the five queens and kings, plain arithmetic like {@link Vast}: a mountain the ants built, a glass garden of moths, the praying
 * colossus of the mantis, the bed of the great scolopendra and the gullet of the snake mother. Every floor is reached on foot.
 */
final class Realm {
	static final String[] SHAPES = {"anthill", "garden", "pagoda", "bed", "pit", "nautilus", "chrysalis"};
	static boolean is(String s) { for (String q : SHAPES) if (q.equals(s)) return true; return false; }
	private static final String AIR = "air";
	static int[] box(String s) { return switch (s) { case "anthill" -> new int[] {44, -30, 58, -44, 50}; case "garden" -> new int[] {42, -4, 46, -42, 48}; case "pagoda" -> new int[] {38, -4, 85, -52, 50}; case "bed" -> new int[] {46, -28, 26, -50, 56}; case "nautilus" -> new int[] {42, -5, 26, -38, 44}; case "chrysalis" -> new int[] {28, -6, 74, -26, 34}; default -> new int[] {42, -40, 42, -42, 54}; }; }
	static int[] door(String s) { return switch (s) { case "anthill" -> new int[] {0, 1, 46}; case "garden" -> new int[] {0, 1, 45}; case "pagoda" -> new int[] {0, 1, 38}; case "bed" -> new int[] {0, 1, 46}; case "nautilus" -> new int[] {-3, 1, 27}; case "chrysalis" -> new int[] {0, 1, 22}; default -> new int[] {0, 1, 49}; }; }
	static Object[][] chests(String s) {
		return switch (s) {
			case "anthill" -> new Object[][] {{-24, 1, 6, "larder"}, {24, 1, 4, "barracks"}, {-3, -20, -16, "treasury"}, {3, -20, -16, "realm_anthill"}, {22, -11, -6, "nest"}, {-22, -11, -4, "garden"}, {0, 13, -9, "armory"}, {9, 25, 0, "treasury"}, {-8, 13, 4, "shrine"}};
			case "garden" -> new Object[][] {{-26, 1, -14, "garden"}, {26, 1, -14, "alchemy"}, {4, 7, -24, "realm_garden"}, {-4, 7, -24, "treasury"}, {-28, 14, 8, "library"}, {28, 14, 8, "shrine"}, {0, 14, 31, "nest"}};
			case "pagoda" -> new Object[][] {{9, 1, -13, "nest"}, {-9, 1, -21, "larder"}, {9, 1, -29, "garden"}, {7, 1, -31, "realm_pagoda"}, {-7, 1, -31, "treasury"}, {-8, 14, 2, "library"}, {8, 14, 6, "shrine"}, {8, 27, 2, "armory"}, {-8, 40, 2, "barracks"}, {6, 53, 9, "realm_pagoda"}, {-6, 53, 9, "treasury"}};
			case "bed" -> new Object[][] {spot(.30, 2.4, "crypt"), spot(.44, -2.4, "forge"), spot(.56, 2.4, "mine"), spot(.68, -2.2, "arena"), spot(.80, 2.2, "traps"), {-5, -21, 5, "treasury"}, {5, -21, 5, "realm_bed"}};
			case "nautilus" -> new Object[][] {pearl(.9, .5, "garden"), pearl(1.9, -.5, "larder"), pearl(2.8, .4, "library"), pearl(3.7, .1, "alchemy"), {-3, 1, -5, "realm_nautilus"}, {3, 1, -5, "treasury"}, {5, 1, 2, "shrine"}};
			case "chrysalis" -> new Object[][] {{7, 1, 5, "nest"}, {-7, 14, 5, "library"}, {7, 27, 5, "armory"}, {-7, 40, 5, "alchemy"}, {4, 53, -6, "realm_chrysalis"}, {-6, 53, 9, "treasury"}};
			default -> new Object[][] {left(.17, 5, "larder"), left(.33, 0, "nest"), left(.50, -5, "alchemy"), left(.66, 5, "crypt"), left(.81, 0, "treasury"), left(.78, 0, "shrine"), {-5, -36, -9, "realm_pit"}, {5, -36, -9, "treasury"}};
		};
	}
	static int[][] folk(String s) {
		return switch (s) {
			case "anthill" -> new int[][] {{0, 1, 30, 0}, {4, 1, 12, 0}, {-1, 1, 20, 0}, {-20, 1, 2, 2}, {20, 1, 0, 1}, {18, -11, -4, 0}, {-18, -11, -4, 2}, {8, -21, 4, 0}, {-8, -21, 4, 0}, {0, 13, 6, 1}, {0, -21, -6, 3}};
			case "garden" -> new int[][] {{8, 1, 24, 0}, {-8, 1, 24, 0}, {20, 1, 0, 0}, {-20, 1, 0, 1}, {24, 14, 14, 0}, {-24, 14, 14, 0}, {0, 7, -14, 3}};
			case "pagoda" -> new int[][] {{0, 1, 30, 0}, {3, 1, 24, 0}, {0, 1, -14, 1}, {4, 1, -24, 0}, {-4, 1, -28, 0}, {0, 14, 6, 0}, {2, 27, 6, 1}, {-2, 27, 0, 0}, {0, 40, 7, 0}, {0, 53, 5, 3}};
			case "bed" -> new int[][] {{0, 0, 46, 0}, foe(.22, 0), foe(.36, 1), foe(.50, 0), foe(.62, 2), foe(.74, 1), foe(.86, 0), {0, -21, -5, 3}};
			case "nautilus" -> new int[][] {drift(.5, 0), drift(1.2, 1), drift(2.0, 0), drift(2.9, 0), drift(3.6, 1), {0, 1, 1, 3}};
			case "chrysalis" -> new int[][] {{0, 1, 15, 0}, {3, 14, 8, 0}, {-3, 14, -4, 1}, {-3, 27, 8, 0}, {3, 40, 8, 1}, {1, 40, 10, 0}, {0, 53, 2, 3}};
			default -> new int[][] {{0, 1, 42, 0}, lurk(.11, 0, 0), lurk(.24, 0, 0), lurk(.36, 1, 1), lurk(.42, 0, 0), lurk(.52, 1, 0), lurk(.58, 0, 1), lurk(.70, 0, 0), lurk(.76, 0, 1), {5, -36, 4, 0}, {0, -36, 2, 3}};
		};
	}
	/** Which furniture belongs here: every room of a kingdom has its own. */
	static String zone(String s, int x, int y, int z) {
		switch (s) {
			case "anthill": { double[] w = nearest(x, y, z); if (w == null || !ward(x, y, z, 0)) return "ant_way"; int i = 0; while (WARDS[i] != w) i++; return new String[] {"ant_store", "ant_guard", "ant_nurse", "ant_nurse", "ant_queen", "ant_farm", "ant_guard"}[i]; }
			case "garden": return y > 12 ? x > 0 ? "moth_loom" : "moth_books" : z < -8 && y > 6 ? "moth_throne" : "moth_lawn";
			case "pagoda": return y > 51 ? "man_skull" : y < 12 && z < -5 ? "man_belly" : y < 13 ? "man_hall" : y < 26 ? "man_books" : y < 39 ? "man_dojo" : "man_garden";
			case "nautilus": { if (Math.hypot(x, z) < 9) return "end_pearl"; int c = (int) (theta(x, z) / .8); return new String[] {"end_shore", "end_reef", "end_pearl", "end_stars", "end_reef", "end_pearl", "end_stars", "end_stars"}[Math.min(7, c)]; }
			case "chrysalis": return y < 13 ? "end_hatch" : y < 26 ? "end_stars" : y < 39 ? "end_wings" : y < 52 ? "end_dusk" : "end_throne";
			case "bed": return Math.hypot(x, z) < 11 ? "leg_lair" : (x + 60) / 14 % 2 == 0 ? "leg_way" : "leg_forge";
			default: { if (y < -20 && Math.hypot(x, z) < 14.5) return "snake_heart"; double b = 1e9, u = 0; for (int i = 0; i < GUT.length; i += 3) { double[] g = GUT[i]; double d = Math.pow(g[0] - x, 2) + Math.pow(g[2] - z, 2) + Math.pow(g[1] - y, 2); if (d < b) { b = d; u = g[4]; } } int i = roomOf(u); return i < 0 ? "snake_way" : new String[] {"snake_wreck", "snake_nest", "snake_venom", "snake_skins", "snake_hoard"}[i]; }
		}
	}

	private final String shape; private final long seed;
	Realm(String shape, long seed) { this.shape = shape; this.seed = seed; }
	String at(int x, int y, int z) { return switch (shape) { case "anthill" -> anthill(x, y, z); case "garden" -> garden(x, y, z); case "pagoda" -> pagoda(x, y, z); case "bed" -> bed(x, y, z); case "nautilus" -> nautilus(x, y, z); case "chrysalis" -> chrysalis(x, y, z); default -> pit(x, y, z); }; }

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

	// ------------------------------------------------------------------ the Bed: a dry river cut by something with a hundred legs, winding down to where it sleeps

	private static final double[][] COURSE = new double[640][]; // x, floor, z of a shrinking spiral
	static { for (int i = 0; i < COURSE.length; i++) { double u = i / (COURSE.length - 1.0), a = Math.PI / 2 - Math.max(0, u - .02) * 2 * Math.PI * 2.09, r = 42 - 33 * Math.pow(u, .92) + 8 * Math.max(0, 1 - u * 45); COURSE[i] = new double[] {Math.cos(a) * r, 1 - 22 * Math.min(1, u * 1.08), Math.sin(a) * r}; } }
	private static int[] on(double u, double aside) { int k = (int) (u * (COURSE.length - 1)); double[] a = COURSE[Math.max(0, k - 4)], b = COURSE[Math.min(COURSE.length - 1, k + 4)], c = COURSE[k]; double dx = b[0] - a[0], dz = b[2] - a[2], l = Math.hypot(dx, dz); int x = (int) Math.round(c[0] - dz / l * aside), z = (int) Math.round(c[2] + dx / l * aside); return new int[] {x, (int) Math.floor(find(x, z)[1]), z}; }
	private static Object[] spot(double u, double aside, String loot) { int[] p = on(u, aside); return new Object[] {p[0], p[1], p[2], loot}; }
	private static int[] foe(double u, int who) { int[] p = on(u, 0); return new int[] {p[0], p[1], p[2], who}; }
	private final double[][] near = new double[128 * 128][];
	private double[] course(int x, int z) { int at = (x & 127) << 7 | z & 127; double[] o = near[at]; if (o == null) near[at] = o = find(x, z); return o; }
	private static double[] find(int x, int z) { double b = 1e9; int k = 0; for (int i = 0; i < COURSE.length; i++) { double d = Math.pow(COURSE[i][0] - x, 2) + Math.pow(COURSE[i][2] - z, 2); if (d < b) { b = d; k = i; } } return new double[] {Math.sqrt(b), COURSE[k][1], k / 4.0, COURSE[Math.min(COURSE.length - 1, k + 6)][0] - COURSE[Math.max(0, k - 6)][0], COURSE[Math.min(COURSE.length - 1, k + 6)][2] - COURSE[Math.max(0, k - 6)][2]}; }
	/** The great scolopendra herself, turned to stone where she lay down: plates over the gorge, golden legs along its walls. */
	private String carcass(int x, int y, int z, double[] c, int floor, double h) {
		int ax = Math.abs(x); double back = floor + 9.5 + 1.2 * Math.sin(c[2] * .35), f = mod((int) Math.round(c[2] * 2), 7) / 7.0;
		if (z > 40 && c[2] < 5) { // the head: a low helmet, four eyes a side, jaws for a gate, feelers
			double e = Math.pow(x / 6.4, 2) + Math.pow((y - 11) / 3.4, 2) + Math.pow((z - 47) / 5.4, 2); if (e < 1) return e > .72 && ax > 3 && z > 48 && y > 11 && (x + y + z) % 2 == 0 ? "scarlet_lamp" : ax < 1 ? "chiseled_scarlet" : z % 3 == 0 ? "scolo_shell" : "scarlet_tiles";
			double jaw = Math.min(limb(ax, y, z, 4.5, 9, 50, 8.4, 5.5, 52.5, 1.9, 1.5), limb(ax, y, z, 8.4, 5.5, 52.5, 4.4, 1.6, 54.5, 1.4, .5)); if (jaw < 0) return y < 4 ? "bone_tiles" : "polished_honey"; double t = (z - 51) / 5.0; if (t >= 0 && t <= 1 && Math.hypot(ax - 3 - 13 * t, y - 13 - 9 * Math.sin(t * 2)) < 1.5) return (ax + y) % 4 == 0 ? "scolo_shell" : "polished_scarlet";
		}
		double w = 3.6 - (f < .18 ? .7 : 0), e = Math.pow(c[0] / w, 2) + Math.pow((y - back) / (y > back ? 2.3 : 1.6), 2);
		if (c[2] > 1.5 && e < 1) return f < .18 ? "chiseled_scarlet" : y < back - .9 ? c[0] < .9 && f > .5 && f < .66 ? "scarlet_lamp" : "scarlet_tiles" : c[0] < .8 ? "polished_scarlet" : "scolo_shell";
		if (c[2] > 2.5 && f > .5 && f < .8) { // a leg on each side: out, over the knee, down to the ground
			if (c[0] >= w - .6 && c[0] < 5.2 && Math.abs(y - back - .8 - (c[0] - 3) * .5) < .9) return "polished_honey"; if (c[0] >= 4.3 && c[0] < 5.5 && y > floor && y <= back + 2) return y <= floor + 2 ? "bone_tiles" : y == Math.floor(back - 3) ? "chiseled_honey" : "polished_honey"; }
		return null;
	}
	private String bed(int x, int y, int z) {
		double r = Math.hypot(x, z), h = hash(x, y, z); double[] c = course(x, z); double wide = 5.4 + .4 * Math.sin(c[2] * .7); boolean lair = r < 11.5; int floor = lair ? -22 : (int) Math.floor(c[1]) - 1;
		if (r > 49 && !(z > 40 && Math.abs(x) < 18)) return null;
		if (lair) { // where the spiral ends: her last legs closed over the chamber, the tail stands up in the light
			if (y < -24) return null; if (y <= floor) return y == floor ? r < 3.4 ? "scarlet_lamp" : Math.abs(r - 7) < .6 ? "chiseled_scarlet" : Math.abs(Math.sin(Math.atan2(z, x) * 5)) * r < .7 ? "polished_honey" : "scarlet_tiles" : "scarlet_rock";
			double a = Math.atan2(z, x), rib = Math.abs(Math.sin(a * 5)); if (y > floor + 1 && rib * r < 1.0 && Math.abs(r - (10.6 - Math.pow(Math.max(0, y + 14) / 15.0, 2) * 5)) < 1.1 && y < 6) return y > 1 ? "bone_tiles" : mod(y, 6) == 0 ? "chiseled_honey" : "polished_honey";
			if (y == floor + 1 && r > 8.6 && h < .10) return h < .04 ? "skull_pile[facing=north]" : "scarlet_whip"; if (x == 0 && z == 0 && y == floor + 1) return "altar[boss=11]";
			return y < 2 ? AIR : y < 12 && r < 11 ? AIR : null;
		}
		double top = 4 + 2.5 * noise(x * .1, 2, z * .1) * Math.max(0, 1 - Math.max(0, r - 40) / 9);
		if (y > floor) { String b = carcass(x, y, z, c, floor, h); if (b != null && (r < 47 || z > 40)) return b; }
		if (r > 49) return y > 0 && y < 9 && Math.abs(x) < 4 ? AIR : null;
		boolean in = c[0] < wide && y > floor && c[2] >= 0;
		if (in) {
			if (y == floor + 1 && c[0] > wide - 1.4 && h < .22) return h < .06 ? "scarlet_whip" : h < .09 ? "skull_pile[facing=east]" : h < .12 ? "egg_sac" : "scarlet_whip";
			return y <= Math.max(top, floor + 14) + 3 ? AIR : null;
		}
		if (c[0] < wide && y == floor) return c[0] < 1.3 ? h < .5 ? "polished_scarlet" : "scarlet_tiles" : mix("scarlet_ash", "scarlet_bricks", "scarlet_rock", x, y, z);
		if (y < -26) return null; if (y > top) return c[0] < wide + 2 && y < 12 ? AIR : null;
		if (r > 45 + 2 * noise(x * .2, 1, z * .2) && y < 1) return null;
		if (y > top - 1) return noise(x * .15, 4, z * .15) > .5 ? "scarlet_moss" : "scarlet_ash";
		return wall(x, y, z, h, c[0] - wide);
	}
	private String wall(int x, int y, int z, double h, double deep) { if (deep < 1.4) { if (h < .03) return "scarlet_lamp"; if (mod(y, 5) == 0) return "scolo_shell"; return mix("scarlet_bricks", "scarlet_rock", "cracked_scarlet_bricks", x, y, z); } return mix("scarlet_rock", "scarlet_ash", "scarlet_rock", x, y, z); }

	// ------------------------------------------------------------------ the Praying One: a mantis of jade as high as a cathedral. One walks in under her blades, prays in her belly, climbs her breast, duels in her skull

	/** Distance to the skin of a limb that thins from one joint to the next; below zero is inside. */
	private static double limb(double x, double y, double z, double ax, double ay, double az, double bx, double by, double bz, double ra, double rb) {
		double dx = bx - ax, dy = by - ay, dz = bz - az, u = Math.max(0, Math.min(1, ((x - ax) * dx + (y - ay) * dy + (z - az) * dz) / (dx * dx + dy * dy + dz * dz)));
		return Math.sqrt(Math.pow(x - ax - dx * u, 2) + Math.pow(y - ay - dy * u, 2) + Math.pow(z - az - dz * u, 2)) - ra - (rb - ra) * u;
	}
	private static final int STOREY = 13;
	/** How far one has climbed on the stair of this storey: 0 at the front, 1 at the back, -1 beside it. East and west in turn. */
	private static double climb(int k, int x, int z) {
		int s = (k & 1) == 0 ? 1 : -1; double r = Math.hypot(x, z - 2); if (r < 5.6 || r > 10.2 || k > 3) return -1;
		double a = Math.toDegrees(Math.atan2(z - 2, x * s)), u = (68 - a) / 136; return u < 0 || u >= 1 ? -1 : u;
	}
	private String jade(int x, int y, int z, int band) { double n = noise(x * .23 + 40, y * .23, z * .23); return band == 0 ? "chiseled_jade" : n > .68 ? "jade_moss" : n > .42 ? "polished_jade" : n > .24 ? "jade_tiles" : "jade_bricks"; }
	private static double pod(double x, double y, double z, double cx, double cz) { return Math.pow((x - cx) / 3.2, 2) + Math.pow((y - 3.4) / 5.4, 2) + Math.pow((z - cz) / 3.2, 2); }
	private String pagoda(int x, int y, int z) {
		int ax = Math.abs(x); double h = hash(x, y, z), ground = Math.hypot(x, z - 4) / 38.0;
		double belly = Math.pow(x / 14.6, 2) + Math.pow((y - 9) / 14.0, 2) + Math.pow((z + 20) / 23.5, 2), hide = Math.pow(x / 17.0, 2) + Math.pow((y - 9.5) / 16.4, 2) + Math.pow((z + 20) / 27.0, 2);
		double r = Math.hypot(x, z - 2), chest = 11.6 + 2.4 * Math.max(0, Math.sin((y - 6) / 44.0 * Math.PI)) + 1.6 * mod(y, 9) / 8.0 + (y < 9 ? (9 - y) * .35 : 0), skin = Math.hypot(x, z - 2 - Math.max(0, y - 18) * .05);
		if (y < 0) return ground < 1 && y >= -4 + 3 * ground ? "jade_rock" : null;
		boolean shaft = r < 10.2 && y < 52, mouth = ax <= 2 && z > 8 && z < 20 && y <= 6 - (ax == 2 ? 1 : 0), arch = ax <= 4 && z <= -5 && z > -14 && y < 10 - ax * .7;
		if (y == 0) {
			if (belly < .93 || arch && belly < 1.4) return ax <= 1 ? mod(z, 4) == 0 ? "jade_lamp" : "chiseled_jade" : Math.abs(Math.sin(x * .45) * Math.cos(z * .45)) > .55 ? "polished_jade" : "jade_tiles";
			if (r < 13) return Math.abs(r - 6) < .5 ? "chiseled_jade" : Math.abs(Math.sin(Math.atan2(z - 2, x) * 4 + r * .35)) < .3 ? "polished_jade" : "jade_tiles";
			if (ground >= 1) return null; if (ax <= 2 && z > 0) return mod(z + ax, 4) == 0 ? "chiseled_jade" : "jade_tiles";
			double p = Math.min(Math.hypot((ax - 20) / 6.5, (z - 24) / 5.0), Math.hypot((ax - 24) / 5.0, (z + 4) / 8.0)); if (p < 1) return p > .8 ? "polished_jade" : "minecraft:water";
			return mod((int) (Math.min(Math.hypot(ax - 11, z - 34), Math.hypot(ax - 27, z - 12)) * 1.0), 3) == 0 ? "jade_moss" : "jade_gravel"; // raked round the stones
		}
		// the head: a wedge with two lanterns for eyes
		if (y >= 52 && y < 72 || y == 51 && !shaft) {
			double v = (y - 52) / 17.0, wide = 10.5 + 8.0 * Math.sqrt(Math.max(0, Math.min(1, v))) - Math.max(0, v - .72) * 26, deep = 11.5 - Math.max(0, v - .6) * 12 + (v > .1 && v < .6 ? 1 : 0), cz = 4, q = Math.pow(ax / wide, 2.4) + Math.pow(Math.abs(z - cz) / deep, 2.4);
			double e = Math.pow((ax - 15.5) / 5.6, 2) + Math.pow((y - 62) / 7.2, 2) + Math.pow((z - 7) / 6.6, 2);
			if (e < 1) { if (e > .72) return mod(x + y, 3) == 0 && mod(z - y, 3) == 0 ? "polished_jade" : Math.hypot(ax - 21, y - 62) < 2.4 && z > 9 ? "minecraft:black_stained_glass" : "minecraft:orange_stained_glass"; return ax > 14 && e < .10 ? "honey_lamp" : q < .8 && y > 52 || ax < 17 ? AIR : "minecraft:yellow_stained_glass"; }
			if (q < .80 && v < .84) {
				if (y < 52) return "jade_bricks"; if (y == 52) return climb(3, x, z) > .62 ? AIR : Math.abs(Math.hypot(x, z - 4) - 7) < .5 ? "chiseled_jade" : mod(ax, 5) == 0 || mod(z, 5) == 4 ? "jade_lacquer" : "jade_tiles";
				if (y == 53 && climb(3, x, z) < 0 && Math.abs(r - 5.4) < .4 && x < 0 && z > -4 && z < 7) return "jade_brick_wall";
				double m = Math.hypot(x, z + 3.5); if (y >= 53 && m < 1.6 && y <= 54) return y == 53 ? "chiseled_jade" : m < .5 ? "bone_throne[facing=south]" : null == null && m < 1.1 ? AIR : AIR;
				if (ax == 8 && (z == -2 || z == 10) && y < 66) return y == 53 || y == 62 ? "chiseled_jade" : "jade_pillar";
				return AIR;
			}
			if (q < 1 && v < 1.06) { if (z > 12 && ax < 2 && y > 60 && y < 66) return "jade_lamp"; if (z > 10 && y < 58 && mod(ax, 3) == 1) return "jade_lacquer"; return jade(x, y, z, mod(y, 8)); }
		}
		for (int s = -1; s <= 1; s += 2) { // feelers, jaws
			double t = (y - 68) / 16.0; if (t >= 0 && t <= 1 && Math.hypot(x - s * (4 + 13 * t * t), z - 8 - 10 * Math.sin(t * 2.2)) < 1.3 - .7 * t) return mod(y, 4) == 0 ? "jade_lamp" : "jade_lacquer";
			if (y > 44 && y < 54 && limb(x, y, z, s * 6, 54, 14, s * 1.5, 45, 17, 2.3, .6) < 0 && z > 12) return y < 47 ? "bone_tiles" : "jade_lacquer";
		}
		// the blades: folded before the breast, their tips are the gate
		if (y < 50 && z > 0) {
			double c = limb(ax, y, z, 11, 44, 8, 20, 27, 20, 4.2, 3.6), f = limb(ax, y, z, 20, 27, 20, 17, 46, 36, 4.0, 3.2), t = limb(ax, y, z, 17, 46, 36, 9 + 4 * Math.sin((46 - y) / 44.0 * Math.PI), 2, 43, 3.3, .9);
			if (f < 0) return f < -1.2 ? "jade_bricks" : z < 27 && mod(y, 4) == 0 ? "jade_lacquer" : jade(x, y, z, 1); if (c < 0) return jade(x, y, z, 1);
			if (t < 0) return Math.abs(z - 37 - (46 - y) * .15) > 1.4 ? "jade_lacquer" : y < 8 ? "minecraft:quartz_block" : "polished_jade";
			double in = 9 + 4 * Math.sin((46 - y) / 44.0 * Math.PI) + (y - 2) / 44.0 * 8, pz = 43 - (y - 2) / 44.0 * 7; // thorns along the inner edge, each thinner to its tip
			if (t < 4.2 && y > 6 && y < 44 && ax < in - 1 && Math.abs(z - pz) < 1.1 && mod(y, 5) <= (t < 1.6 ? 1 : 0) + 0) return "bone_tiles";
		}
		for (int s = -1; s <= 1; s += 2) { // four legs to stand on
			double kz = s > 0 ? 14 : -30, a = limb(ax, y, z, 9, 17, s > 0 ? 6 : -10, 25, 33, kz, 2.8, 1.9), b = limb(ax, y, z, 25, 33, kz, 32, 0, s > 0 ? 26 : -40, 1.9, 1.3); if ((a < 0 || b < 0) && belly > 1) return y > 30 && b < 0 && a < 0 ? "chiseled_jade" : mod(y, 7) == 0 ? "jade_lacquer" : jade(x, y, z, 1);
		}
		// inside the belly
		if ((belly < 1 || arch && hide < 1.2 && belly < 1.5) && z < -4 && !(r < 10.2)) {
			for (int i = 0; i < 6; i++) { // the cases her daughters came out of
				double cx = (i & 1) == 0 ? 9.4 : -9.4, cz = -13 - (i >> 1) * 8, d = pod(x, y, z, cx, cz); if (d >= 1) continue; boolean gap = ax < 9.4 && Math.abs(z - cz) <= 1 && y <= 4;
				return gap ? AIR : d > .62 ? mod(y, 2) == 0 ? "wax_block" : "nursery_comb" : y == 6 && x == Math.round(cx) && z == cz ? "honey_lamp" : AIR;
			}
			double q = Math.hypot(x, z + 35); if (y == 1 && q < 6.4 || y == 2 && q < 4.4) { if (y == 1 && z > -31 && ax <= 2) return "jade_brick_stairs[facing=north]"; if (y == 2 && z > -33 && ax <= 1) return "jade_brick_stairs[facing=north]"; return y == 1 ? q > 5.6 ? "chiseled_jade" : "jade_tiles" : "polished_jade"; }
			if (y == 3 && x == 0 && z == -36) return "altar[boss=10]"; if (y == 3 && ax == 3 && z == -35) return "minecraft:candle[candles=4,lit=true]"; if (y == 2 && ax == 5 && z == -36) return "minecraft:candle[candles=3,lit=true]";
			double sc = Math.abs(ax - (1.4 + 6.5 * Math.sin(Math.min(1, (y - 2) / 13.0) * Math.PI))); if (z <= -39 && z >= -40 && y > 1 && y < 16 && sc < 1.3 - y * .03) return y > 13 ? "bone_tiles" : sc < .5 ? "minecraft:quartz_block" : "polished_jade"; // two scythes crossed over the altar
			boolean rib = mod(z, 6) == 1; if (rib && belly > .84) return y == 4 ? "jade_lamp" : "jade_lacquer"; if (belly > .93 && y > 2 && y < 17) return h < .10 ? "honey_lamp" : "nursery_comb";
			if (y > 20 && ax == 0 && mod(z, 6) == 4) return "minecraft:chain"; if (y == 20 && ax == 0 && mod(z, 6) == 4) return "oothec_lamp[facing=north]";
			return AIR;
		}
		// inside the breast: a stair along the wall, three rooms over each other
		if (mouth) return AIR;
		if (shaft) {
			int k = y / STOREY, up = y - k * STOREY; double now = climb(k, x, z), below = k > 0 ? climb(k - 1, x, z) : -1;
			if (k == 1 && up == 1 && r > 9.3 && z < -4 && belly < 1.05 && now < 0) return "jade_brick_wall"; if (up == 0 && k > 0) return below * STOREY > 7.6 ? AIR : k == 2 && r < 5 ? "jade_gravel" : Math.abs(r - 5) < .5 ? "chiseled_jade" : mod(x + z, 2) == 0 ? "jade_lacquer" : "polished_jade";
			if (now >= 0) { int st = 1 + (int) (now * (STOREY - .01)); if (up == st) return "jade_tiles"; if (up == st - 1 && up > 0) return "jade_bricks"; if (up == st + 1 && r < 6.4 && now > .16 && now < .93) return mod(st, 4) == 0 ? "jade_lamp" : "jade_brick_wall"; if (up > st) return AIR; }
			if (up == STOREY - 1 && !(now * STOREY > 7.6)) return Math.abs(Math.sin(Math.atan2(z - 2, x) * 4)) * r < .8 ? "jade_lacquer" : "scaleswood_planks";
			String m = middle(k, x, up, z, r, h); return m != null ? m : AIR;
		}
		if (skin < chest && y < 54) return z > 9 && ax < 6 && y > 12 && mod(y, 5) == 0 ? "jade_lacquer" : ax <= 1 && z > 10 && mod(y, 10) == 3 ? "jade_lamp" : jade(x, y, z, mod(y + ax / 3, 13));
		if (hide < 1 + .05 * Math.floorMod(z, 6) / 6) { double w = Math.atan2(y - 9, ax); return w > .75 ? ax < 1 || mod((int) (z * .5 + ax * 1.2), 5) == 0 ? "leaf_rib" : "blade_block" : mod(z, 6) == 1 ? "jade_lacquer" : jade(x, y, z, 1); }
		double tail = (-z - 34) / 16.0; if (tail > 0 && tail < 1 && Math.abs(y - (21 - 8 * tail - ax * .55)) < 1.1 && ax < 10 * Math.sqrt(1 - tail)) return ax < 1 || mod((int) (z * .5 + ax * 1.2), 5) == 0 ? "leaf_rib" : "blade_block"; // the wings reach over her tail
		// the ring of thorns she drew round herself
		double g = Math.atan2(z - 4, x), gr = Math.hypot(x, z - 4); int n = (int) Math.floor(g * 18 / (2 * Math.PI)); double tall = 8 + 8 * hash(n, 3, 5), mid = (turn(g * 18 / (2 * Math.PI)) - .5) * 2 * Math.PI * gr / 18, lean = 35.5 - 5 * Math.pow(y / tall, 2);
		if (y <= tall && Math.hypot(mid, gr - lean) < 1.9 * (1 - y / (tall + 1)) + .3 && !(ax < 6 && z > 30) && !(ax > 26 && (Math.abs(z - 26) < 6 || Math.abs(z + 40) < 6))) return y > tall - 3 ? "bone_tiles" : y == 2 ? "jade_lamp" : jade(x, y, z, 1);
		if (y == 1 && ground < .84 && hide > 1.1 && skin > chest + 1 && ax > 3) { double p = Math.min(Math.hypot((ax - 20) / 6.5, (z - 24) / 5.0), Math.hypot((ax - 24) / 5.0, (z + 4) / 8.0)); if (p > .8 && p < 1.35 && h < .4) return h < .2 ? "jade_reed" : "mantis_orchid"; if (ax == 5 && z > 18 && mod(z, 6) == 0) return z % 12 == 0 ? "orchid_shrine[facing=" + (x > 0 ? "west" : "east") + "]" : "blade_tree[facing=" + (x > 0 ? "west" : "east") + "]"; if (p > 1.5 && h < .03) return "jade_reed"; }
		return ground < 1.1 && y < 50 && (hide < 1.6 && z < 0 || y < 8 && ax < 5 && z > 0) ? AIR : null;
	}
	/** What stands in the middle of each room of the breast. */
	private String middle(int k, int x, int up, int z, double r, double h) {
		int ax = Math.abs(x), az = Math.abs(z - 2);
		return switch (k) {
			case 0 -> up <= 9 && r < 1.6 ? up == 1 || up == 9 ? "chiseled_jade" : up == 5 ? "jade_lamp" : "jade_pillar" : up == 1 && r > 2.6 && r < 3.6 && ax == az ? "blade_tree[facing=" + (z > 2 ? "south" : "north") + "]" : null;
			case 1 -> up <= 3 && Math.abs(r - 4.2) < .6 && ax > 1 && az > 1 ? up == 3 && h < .3 ? "minecraft:candle[candles=3,lit=true]" : up == 3 ? null : "scroll_nest[facing=" + (ax > az ? x > 0 ? "west" : "east" : z > 2 ? "north" : "south") + "]" : up == 1 && r < 1 ? "ritual_table[facing=south]" : null;
			case 2 -> up == 1 && ax == 3 && az == 3 ? "duel_dummy[facing=" + (z > 2 ? "north" : "south") + "]" : up == 1 && x == 0 && z == -2 ? "jade_gong[facing=south]" : up == 1 && r < 5 && h < .05 ? "jade_reed" : null;
			default -> up <= 6 && r < 2.2 ? up == 6 ? "chiseled_jade" : r < 1.2 ? "honey_lamp" : "minecraft:orange_stained_glass" : up == 1 && r > 3 && r < 4 && (ax == 0 || az == 0) ? "orchid_shrine[facing=south]" : null;
		};
	}

	// ------------------------------------------------------------------ the Swallowed: a cobra half under the sand. Her open mouth is the door, her gullet winds down past everything she ever ate to the heart

	private static final double[][] GUT = new double[900][]; // x, floor, z, half width, share, length so far
	private static final double[] ROOMS = {.17, .33, .50, .66, .82};
	static { double len = 0; for (int i = 0; i < GUT.length; i++) {
		double u = i / (GUT.length - 1.0), a = Math.PI / 2 + Math.max(0, u - .05) * 2 * Math.PI * 2.12, r = 28 - 17 * u + 16 * Math.max(0, 1 - u / .05), f = u < .05 ? 1 : u < .30 ? 1 + 7 * Math.sin((u - .05) / .25 * Math.PI) : 1 - 38 * Math.min(1, (u - .30) / .62), w = 3.7; for (double q : ROOMS) w += 4.4 * Math.exp(-Math.pow((u - q) / .032, 2));
		GUT[i] = new double[] {Math.cos(a) * r, f, Math.sin(a) * r, u < .05 ? 4 : w, u, len}; if (i > 0) len += Math.hypot(GUT[i][0] - GUT[i - 1][0], GUT[i][2] - GUT[i - 1][2]); GUT[i][5] = len; } }
	private static int[] down(double u, double aside) { int k = (int) (u * (GUT.length - 1)); double[] a = GUT[Math.max(0, k - 4)], b = GUT[Math.min(GUT.length - 1, k + 4)], c = GUT[k]; double dx = b[0] - a[0], dz = b[2] - a[2], l = Math.hypot(dx, dz); int x = (int) Math.round(c[0] - dz / l * aside), z = (int) Math.round(c[2] + dx / l * aside); double best = 1e9; int f = 0; for (double[] g : GUT) { double d = Math.hypot(g[0] - x, g[2] - z) + Math.abs(g[1] - c[1]) * .5; if (d < best) { best = d; f = (int) Math.floor(g[1]); } } return new int[] {x, f, z}; }
	private static Object[] left(double u, double aside, String loot) { int[] p = down(u, aside); return new Object[] {p[0], p[1], p[2], loot}; }
	private static int[] lurk(double u, double aside, int who) { int[] p = down(u, aside); return new int[] {p[0], p[1], p[2], who}; }
	private final int[][] coils = new int[128 * 128][];
	/** The nearest point of every coil that passes this column. */
	private int[] coil(int x, int z) {
		int at = (x & 127) << 7 | z & 127; int[] o = coils[at]; if (o != null) return o; int[] t = new int[8]; int n = 0; double before = 1e9; boolean falling = true;
		for (int i = 0; i <= GUT.length; i++) { double d = i == GUT.length ? 1e9 : Math.hypot(GUT[i][0] - x, GUT[i][2] - z); if (d > before && falling) { if (before < 11.5 && n < 8) t[n++] = i - 1; falling = false; } else if (d < before) falling = true; before = d; }
		return coils[at] = java.util.Arrays.copyOf(t, n);
	}
	private String pit(int x, int y, int z) {
		double h = hash(x, y, z), r = Math.hypot(x, z); int ax = Math.abs(x);
		// the heart at the bottom
		double hr = Math.pow(r / 14.5, 2) + Math.pow((y + 37) / 17.0, 2);
		if (y > -37 && hr < 1) return heart(x, y, z, r, h, hr);
		if (y <= -37 && y > -40 && r < 14.5) return y < -37 ? "serpent_rock" : Math.abs(Math.sin(Math.atan2(z, x) * 3 + r * .45)) < .22 ? "honey_tiles" : Math.abs(r - 11) < .6 ? "chiseled_serpent" : "serpent_tiles";
		int in = -1; double out = 9; int skin = -1; double pd = 0;
		for (int k : coil(x, z)) {
			double[] g = GUT[k]; double d = Math.hypot(g[0] - x, g[2] - z), w = g[3], f = Math.floor(g[1]) - 1, tall = w * 1.15 + 2.6, v = y - f; if (v < -3 || v > tall + 4) continue;
			double q = Math.pow(d / w, 2) + (v > 2 ? Math.pow((v - 2) / (tall - 2), 2) : 0); if (v > 0 && q < 1) { in = k; pd = d; break; }
			if (v > 0 && Math.pow(d / (w + 1.2), 2) + (v > 2 ? Math.pow((v - 2) / (tall - .8), 2) : 0) < 1) { skin = k; out = .5; continue; } double e = Math.pow(d / (w + 2.4), 2) + Math.pow((v - 2) / (tall + (v > 2 ? .4 : 0) + (v < 2 ? -tall + 5 : 0)), 2); if (e < out) { out = Math.max(e, .73); skin = k; }
		}
		if (in >= 0 && (GUT[in][4] > .045 || z < 38)) return gullet(x, y, z, GUT[in], in, pd, h);
		// her head on the sand: jaws, fangs, the hood with its two eyes
		String c = cobra(x, y, z, ax, h); if (c != null) return c;
		if (hr < 1.28 && y > -40) return h < .05 ? "marrow_vein" : mix("sang_rock", "marrow_block", "sang_bricks", x, y, z);
		if (out < 1 && GUT[skin][4] > .03) {
			double[] g = GUT[skin]; double d = Math.hypot(g[0] - x, g[2] - z); int v = y - (int) Math.floor(g[1]) + 1; double lim = g[3] + 1.2;
			boolean deep = out < .72 || y < -1 && out < .8; if (deep) return y == Math.floor(g[1]) - 1 ? floorOf(g, d, x, z, h) : lining(x, y, z, g, h);
			if (y == Math.floor(g[1]) - 1 && d < lim) return floorOf(g, d, x, z, h);
			int s = (int) (g[5] * .9), row = (int) (d * .9); boolean stripe = d < 1.4 + 1.8 * Math.abs(mod(s, 12) - 6) / 6.0 && v > 4; // diamonds down her back
			return stripe ? mod(s, 12) == 6 ? "chiseled_serpent" : "serpent_moss" : v < 3 ? "serpent_tiles" : mod(s + row * 2, 5) == 0 ? "serpent_bricks" : mod(s + row, 4) == 0 ? "shed_skin" : "snake_skin";
		}
		if (y > 0) { // the rattle stands up out of the sand in the middle of her coils
			double t = y / 40.0, cx = 7 * Math.sin(t * 4.2), cz = 6 * Math.cos(t * 3.4) - 4, w = 4.6 - 2.6 * t; if (t < 1) { double d = Math.hypot(x - cx, z - cz); boolean ring = y > 20; if (ring) w = 4.4 - 2.4 * (t - .5) * 2 + (mod(y, 4) < 2 ? .9 : -.5); if (d < w) return ring ? mod(y, 4) == 3 ? "serpent_lamp" : "bone_tiles" : mod(y + (int) (Math.atan2(z - cz, x - cx) * 3), 5) == 0 ? "serpent_moss" : "snake_skin"; }
			return z > 30 && ax < 5 && y < 8 ? AIR : null;
		}
		if (y == 0 && (r < 8 || z > 36 && ax < 9 && z < 52)) return mix("serpent_sand", "serpent_tiles", "serpent_sand", x, y, z);
		return null;
	}
	private String cobra(int x, int y, int z, int ax, double h) {
		if (z < 28 || y < -2) return null;
		double along = (z - 36) / 15.0; // back of the skull to the lip
		double hx = ax / 19.0, hy = (y - 13) / 17.0, bow = 34 - Math.pow(ax / 19.0, 2) * -5; boolean pass = ax < 5 && y < 9;
		if (z < 41 && hx * hx + hy * hy < 1 && y > 0 && Math.abs(z - bow) < 1.7 && !pass) { double e = Math.hypot((ax - 10) / 4.6, (y - 16) / 5.4); return e < .35 ? "minecraft:black_concrete" : e < .7 ? "serpent_lamp" : e < 1 ? "chiseled_serpent" : hx * hx + hy * hy > .86 ? "serpent_moss" : mod(ax + y, 4) == 0 ? "serpent_bricks" : mod(ax - y, 4) == 0 ? "shed_skin" : "snake_skin"; }
		if (y == 0 && z >= 33 && z < 37 && ax < 6) return ax <= 1 ? "sang_tiles" : "polished_sang";
		if (along < 0 || along > 1) return along > 1 && z < 52 && y == 0 && Math.abs(ax - (z - 48)) < 1.2 ? "sang_tiles" : null;
		double wide = 9.6 - 3.4 * along * along, top = 17 - 5.5 * along * along, lip = 8.4 + 1.2 * along;
		if (ax <= wide && y >= lip && y <= top - Math.pow(ax / wide, 3) * 3.4) { // the upper jaw
			double e = Math.pow((z - 43) / 2.6, 2) + Math.pow((y - 12.4) / 1.9, 2); if (ax > wide - 1.8 && e < 1) return Math.abs(z - 43) < .6 ? "minecraft:black_concrete" : "minecraft:shroomlight";
			if (y < lip + 1) return "polished_sang"; if (z == 50 && ax == 2 && y == 12) return "minecraft:black_concrete"; return mod(z + ax, 4) == 0 ? "serpent_bricks" : ax < 2 ? "serpent_moss" : "snake_skin";
		}
		if (ax <= wide - .4 && y <= 0) return y < 0 ? "serpent_rock" : ax <= 1 ? "sang_tiles" : ax > wide - 1.6 ? "serpent_tiles" : "polished_sang"; // the lower jaw with the tongue for a carpet
		if (y > 0 && y < 3 && ax > wide - 1.6 && ax <= wide - .4) return y == 1 ? "sang_bricks" : mod(z, 3) == 0 ? "minecraft:quartz_block" : null;
		double fang = Math.hypot(ax - 4.2, z - 47 + (lip - y) * .28); if (y < lip && y > 1.4 && fang < 1.5 - (lip - y) * .15) return y < 4 ? "venom_lamp" : "minecraft:quartz_block";
		if (z < 40 && y > 0 && y < lip && ax > 3.6 + along * 6 && ax < wide) return "sang_rock";
		return y > 0 && y < lip && ax < wide ? AIR : null;
	}
	private String lining(int x, int y, int z, double[] g, double h) {
		int room = roomOf(g[4]); int s = mod((int) g[5], 6);
		if (s == 0) return "minecraft:bone_block"; if (h < .035) return room == 2 ? "venom_lamp" : "serpent_lamp";
		return switch (room) { case 1 -> h < .3 ? "nursery_comb" : "shed_skin"; case 2 -> mix("mire_rock", "venom_web", "sang_rock", x, y, z); case 3 -> mix("shed_skin", "snake_skin", "serpent_sand", x, y, z); case 4 -> mix("serpent_bricks", "chiseled_serpent", "serpent_tiles", x, y, z); default -> mix("sang_rock", "marrow_block", "sang_bricks", x, y, z); };
	}
	private String floorOf(double[] g, double d, int x, int z, double h) {
		int room = roomOf(g[4]); if (d < 1.2) return mod((int) g[5], 4) == 0 ? "chiseled_serpent" : "serpent_tiles";
		return switch (room) { case 1 -> h < .4 ? "wax_block" : "serpent_sand"; case 2 -> d > 3 && noise(x * .35, 3, z * .35) > .5 ? "minecraft:lime_stained_glass" : "mire_bricks"; case 3 -> "serpent_sand"; case 4 -> h < .25 ? "honey_tiles" : "serpent_tiles"; case 0 -> h < .5 ? "scaleswood_planks" : "serpent_sand"; default -> mix("sang_tiles", "polished_sang", "serpent_tiles", x, 0, z); };
	}
	private static int roomOf(double u) { for (int i = 0; i < ROOMS.length; i++) if (Math.abs(u - ROOMS[i]) < .052) return i; return -1; }
	private String gullet(int x, int y, int z, double[] g, int k, double d, double h) {
		int f = (int) Math.floor(g[1]) - 1, v = y - f, room = roomOf(g[4]); double w = g[3], tall = w * 1.15 + 2.6; int s = mod((int) g[5], 6);
		double[] a = GUT[Math.max(0, k - 5)], b = GUT[Math.min(GUT.length - 1, k + 5)]; double tx = b[0] - a[0], tz = b[2] - a[2], l = Math.hypot(tx, tz), side = (-(x - g[0]) * tz + (z - g[2]) * tx) / l; // plus is the outer wall
		double edge = Math.pow(d / w, 2) + (v > 2 ? Math.pow((v - 2) / (tall - 2), 2) : 0);
		if (s == 0 && edge > .80 && (v > 3 || d > 2.4)) return "minecraft:bone_block"; // ribs
		if (room < 0) return s == 3 && edge > .84 && v > 3 && h < .25 ? "marrow_lamp" : AIR;
		double c = g[5] - GUT[(int) (ROOMS[room] * (GUT.length - 1))][5]; // along the room, zero in its middle
		switch (room) {
			case 0 -> { // a caravan went in here: half a hut, a cart, the mast of a boat
				if (side > 2.4 && side < 7.4 && Math.abs(c) < 4) { boolean wall = side > 6.4 || Math.abs(c) > 3 || side < 3.4; if (v <= 4 && wall && !(side < 3.4 && Math.abs(c) < 1.2) && h > .12) return v == 2 && h < .4 ? "minecraft:glass_pane" : "scaleswood_planks"; if (v == 5 && h > .25) return "scaleswood_slab"; if (v == 4 && !wall && h < .06) return "web_lantern[facing=north]"; }
				if (side < -4 && side > -6 && Math.abs(c - 2) < .7 && v < 9) return "stripped_scaleswood_log"; if (side < -2.6 && side > -7 && Math.abs(c - 2) < .6 && v == 7) return "silk_block";
				if (side < -3 && v == 1 && c < -2 && h < .4) return h < .2 ? "old_crate[facing=north]" : "urn[facing=east]"; }
			case 1 -> { // eggs as high as a man, warm
				for (int q = 0; q < 6; q++) { double cs = (q & 1) == 0 ? 4.9 : -4.9, cc = -5 + (q >> 1) * 5, e = Math.pow((side - cs) / 1.9, 2) + Math.pow((c - cc) / 1.9, 2) + Math.pow((v - 2.3) / 2.9, 2); if (e < 1) return e < .25 ? "honey_lamp" : v < 2 ? "wax_block" : h < .12 ? "honey_lamp" : "minecraft:smooth_quartz"; }
				if (v == 1 && Math.abs(side) > 2.4 && h < .22) return h < .12 ? "egg_sac" : "egg_basket[facing=north]"; }
			case 2 -> { // her glands hang from the roof and drip
				for (int q = 0; q < 5; q++) { double cs = (q & 1) == 0 ? 3.6 : -3.6, cc = -6 + q * 3, e = Math.pow((side - cs) / 1.8, 2) + Math.pow((c - cc) / 1.8, 2) + Math.pow((v - tall + 3.4) / 2.6, 2); if (e < 1) return e < .3 ? "venom_lamp" : "minecraft:lime_stained_glass"; }
				if (v == 1 && Math.abs(side) > 3.4 && h < .16) return h < .05 ? "venom_vat[facing=north]" : h < .09 ? "venom_fount[facing=" + (side > 0 ? "west" : "east") + "]" : "toxic_cap"; }
			case 3 -> { // every skin she ever shed, hung up like flags
				if (mod((int) Math.round(c), 4) == 2 && v > 1) { double gapAt = mod((int) Math.round(c), 8) == 2 ? 2.5 : -2.5; if (Math.abs(side - gapAt) > 2.2 && v > 1 + 2 * noise(x * .8, 3, z * .8) && h > .1) return h < .6 ? "shed_skin" : "snake_skin"; } }
			default -> { // the hoard
				double pile = 3.6 * noise(x * .3, 7, z * .3) + (d - 4) * .7; if (d > 2.6 && v <= pile) return h < .06 ? "minecraft:gold_block" : h < .3 ? "honey_tiles" : h < .5 ? "chiseled_honey" : "honey_bricks"; if (d > 2.6 && v <= pile + 1 && v > 0 && h < .16) return h < .10 ? "hoard[facing=north]" : "tall_urn[facing=north]"; }
		}
		return AIR;
	}
	private String heart(int x, int y, int z, double r, double h, double hr) {
		int v = y + 37; double a = Math.atan2(z, x), rib = Math.abs(Math.sin(a * 5 + .3)) * r;
		double b = 1 + .12 * Math.sin(y * 1.3), e = Math.pow(x / (4.2 * b), 2) + Math.pow((v - 11) / 4.0, 2) + Math.pow(z / (3.6 * b), 2); if (e < 1) return e < .45 ? "blood_lamp" : h < .3 ? "marrow_vein" : h < .45 ? "blood_lamp" : "marrow_block"; // it still beats
		if (v > 12 && (Math.hypot(x - 1.5, z) < 1.2 || Math.hypot(x + 2, z - 1) < .9)) return "marrow_vein";
		if (hr > .80 && rib < 1.3 && v > 1) return v == 5 ? "serpent_lamp" : "minecraft:bone_block"; if (hr > .90 && v > 3) return h < .06 ? "marrow_lamp" : "sang_rock";
		double q = Math.hypot(x, z + 7); if (v == 1 && q < 4.6) return z > -5 && Math.abs(x) <= 1 ? "serpent_brick_stairs[facing=north]" : q > 3.8 ? "chiseled_serpent" : "polished_serpent"; if (v == 2 && x == 0 && z == -8) return "altar[boss=12]"; if (v == 2 && Math.abs(x) == 3 && z == -8) return "coil_lamp[facing=south]";
		return AIR;
	}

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
