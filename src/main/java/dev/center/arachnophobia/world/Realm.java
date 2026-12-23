package dev.center.arachnophobia.world;

/**
 * The seats of the five queens and kings, plain arithmetic like {@link Vast}: a mountain the ants built, a glass garden of moths, the praying
 * colossus of the mantis, the bed of the great scolopendra and the gullet of the snake mother. Every floor is reached on foot.
 */
final class Realm {
	static final String[] SHAPES = {"anthill", "garden", "pagoda", "bed", "pit", "nautilus", "chrysalis", "hamlet", "womb"};
	static boolean is(String s) { for (String q : SHAPES) if (q.equals(s)) return true; return false; }
	private static final String AIR = "air";
	static int[] box(String s) { if (Keep.is(s)) return Keep.box(s); return switch (s) { case "anthill" -> new int[] {44, -30, 58, -44, 50}; case "garden" -> new int[] {42, -4, 46, -42, 48}; case "pagoda" -> new int[] {38, -4, 85, -52, 50}; case "bed" -> new int[] {46, -28, 26, -50, 56}; case "nautilus" -> new int[] {42, -5, 26, -38, 44}; case "chrysalis" -> new int[] {28, -6, 74, -26, 34}; default -> new int[] {42, -40, 42, -42, 54}; }; }
	static int[] door(String s) { if (Keep.is(s)) return Keep.door(s); return switch (s) { case "anthill" -> new int[] {0, 1, 46}; case "garden" -> new int[] {0, 1, 45}; case "pagoda" -> new int[] {0, 1, 38}; case "bed" -> new int[] {0, 1, 46}; case "nautilus" -> new int[] {-3, 1, 27}; case "chrysalis" -> new int[] {0, 1, 22}; default -> new int[] {0, 1, 49}; }; }
	static Object[][] chests(String s) {
		return switch (s) {
			case "anthill" -> new Object[][] {{14, 1, -14, "larder"}, {-14, 1, -14, "barracks"}, {5, 8, -30, "nest"}, {-5, 8, -30, "garden"}, {5, 15, -30, "armory"}, {-5, 15, -14, "shrine"}, {30, 1, 28, "treasury"}, {-7, -17, -16, "realm_anthill"}, {7, -17, -16, "treasury"}};
			case "garden" -> new Object[][] {{23, 1, -8, "garden"}, {-23, 1, -8, "alchemy"}, {23, 7, 4, "library"}, {-23, 7, 4, "shrine"}, {16, 13, 34, "nest"}, {-22, 13, 30, "crypt"}, {7, 4, -36, "realm_garden"}, {-7, 4, -36, "treasury"}};
			case "pagoda" -> new Object[][] {{16, 1, 24, "larder"}, {-16, 1, 24, "nest"}, {27, 1, -3, "garden"}, {-27, 1, -3, "alchemy"}, {16, 1, -30, "treasury"}, {-16, 1, -30, "crypt"}, {16, 11, 26, "library"}, {-16, 11, 26, "shrine"}, {16, 11, -28, "armory"}, {-16, 11, -28, "barracks"}, {7, 29, -12, "realm_pagoda"}, {-7, 29, -12, "treasury"}};
			case "bed" -> new Object[][] {{28, 1, -20, "forge"}, {-28, 1, -20, "mine"}, {28, 1, 20, "armory"}, {-28, 1, 20, "barracks"}, {14, 10, -20, "traps"}, {-14, 10, -20, "crypt"}, {-6, -21, -8, "treasury"}, {6, -21, -8, "realm_bed"}};
			case "womb" -> new Object[0][];
			case "hamlet" -> new Object[][] {{2, 2, -23, "library"}, {16, 2, -7, "larder"}};
			case "nautilus" -> new Object[][] {{23, 1, 23, "garden"}, {-23, 1, 23, "larder"}, {23, 1, -23, "library"}, {-23, 1, -23, "alchemy"}, {4, 12, -13, "realm_nautilus"}, {-4, 12, -13, "treasury"}, {0, 1, -20, "shrine"}};
			case "chrysalis" -> new Object[][] {{7, 1, -6, "nest"}, {-6, 17, 7, "library"}, {7, 33, 6, "armory"}, {6, 49, -7, "alchemy"}, {4, 66, -9, "realm_chrysalis"}, {-4, 66, -9, "treasury"}};
			default -> new Object[][] {{12, -11, -36, "larder"}, {-12, -11, -36, "nest"}, {0, -11, -40, "alchemy"}, {12, -5, -36, "crypt"}, {-12, -5, -36, "shrine"}, {0, -5, -40, "library"}, {12, 1, -36, "armory"}, {-12, 1, -36, "treasury"}, {-8, -23, -38, "realm_pit"}, {8, -23, -38, "treasury"}};
		};
	}
	static int[][] folk(String s) {
		return switch (s) {
			case "anthill" -> new int[][] {{6, 1, 20, 0}, {-6, 1, 16, 0}, {14, 1, 4, 2}, {-14, 1, 6, 2}, {28, 1, 0, 1}, {0, 1, -18, 1}, {6, 8, -18, 0}, {-6, 15, -18, 0}, {6, -17, 10, 0}, {-6, -17, 10, 0}, {0, -17, -5, 3}};
			case "garden" -> new int[][] {{0, 1, 34, 0}, {10, 1, 30, 1}, {22, 1, 6, 0}, {-22, 1, 6, 0}, {22, 7, 0, 0}, {-22, 13, 0, 0}, {0, 1, 12, 0}, {0, 4, -24, 3}};
			case "pagoda" -> new int[][] {{0, 1, 28, 0}, {1, 1, 18, 0}, {16, 1, 6, 0}, {-16, 1, -10, 1}, {0, 1, -20, 0}, {16, 11, 22, 0}, {-16, 11, 22, 0}, {16, 11, -24, 1}, {-16, 11, -24, 0}, {0, 29, 3, 3}};
			case "bed" -> new int[][] {{5, 1, 24, 0}, {-5, 1, 22, 0}, {21, 1, 16, 1}, {-21, 1, -14, 1}, {5, 1, -16, 0}, {-6, 1, -14, 2}, {14, 10, 10, 0}, {-14, 10, -8, 0}, {4, -21, 8, 0}, {0, -21, 4, 3}};
			case "womb" -> new int[0][];
			case "hamlet" -> new int[][] {{6, 1, 3, 4}, {13, 2, 10, 4}, {-13, 2, 10, 5}, {-14, 2, -9, 6}, {14, 2, -9, 7}, {0, 2, -18, 8}, {-2, 1, 22, 9}, {3, 1, 21, 9}, {-5, 1, -5, 10}, {5, 1, -10, 11}, {-6, 1, 4, 4}};
			case "nautilus" -> new int[][] {{6, 1, 8, 0}, {-6, 1, 8, 0}, {20, 1, 10, 1}, {-20, 1, 10, 0}, {10, 1, -18, 0}, {-10, 1, -18, 1}, {0, 1, 7, 3}};
			case "chrysalis" -> new int[][] {{0, 1, 6, 0}, {4, 17, 4, 0}, {-4, 17, -4, 1}, {4, 33, -4, 0}, {-3, 33, 5, 1}, {4, 49, 4, 0}, {0, 66, 8, 3}};
			default -> new int[][] {{0, 1, 36, 0}, {29, -5, 6, 0}, {-29, -5, -6, 0}, {24, -11, 0, 1}, {-24, -11, 8, 0}, {19, -17, 0, 0}, {0, -23, 9, 0}, {3, -11, -30, 1}, {-3, -5, -30, 0}, {4, 1, -30, 0}, {0, -23, -28, 3}};
		};
	}
	/** Which furniture belongs here: every room of a kingdom has its own. */
	static String zone(String s, int x, int y, int z) {
		switch (s) {
			case "anthill": return y < -3 ? "ant_queen" : y > 21 || z > -11 && Math.abs(x) < 31 ? "bare" : z > -11 ? "ant_way" : y < 8 ? x > 0 ? "ant_store" : "ant_guard" : y < 15 ? "ant_nurse" : x > 0 ? "ant_guard" : "ant_farm";
			case "garden": return y > 23 || z > 40 ? "bare" : z < -13 ? "moth_throne" : z > 25 ? "moth_lawn" : Math.hypot(x, z - 4) < 19 ? "bare" : y < 6 ? "moth_lawn" : x > 0 ? "moth_loom" : "moth_books";
			case "pagoda": return y > 44 || z > 32 ? "bare" : y > 27 ? "man_skull" : y >= 10 ? x > 0 ? "man_books" : "man_dojo" : Math.abs(x) > 11 ? z < -14 ? "man_belly" : "man_hall" : "man_garden";
			case "hamlet", "womb": return "bare";
			case "nautilus": if (y > 11 && Math.hypot(x, z) > 15 || z > 29 && Math.abs(x) < 8) return "bare"; if (Math.hypot(x, z) < 15) return y > 10 ? "end_stars" : "bare"; return x > 0 ? z > 0 ? "end_reef" : "end_stars" : z > 0 ? "end_shore" : "end_pearl";
			case "chrysalis": return z > 13 || y > 70 ? "bare" : y < 16 ? "end_hatch" : y < 32 ? "end_stars" : y < 48 ? "end_wings" : y < 64 ? "end_dusk" : "end_throne";
			case "bed": return y > 17 ? "bare" : y < -5 ? "leg_lair" : Math.abs(x) > 17 ? "leg_forge" : "leg_way";
			default: return z > -22 || y > 11 ? "snake_yard" : y < -12 && Math.abs(x) < 16 ? "snake_heart" : Math.abs(x) < 7 ? "snake_hoard" : y < -6 ? x > 0 ? "snake_wreck" : "snake_nest" : y < 0 ? x > 0 ? "snake_skins" : "snake_venom" : "snake_hoard";
		}
	}

	private final String shape; private final long seed; private final Keep keep;
	Realm(String shape, long seed) { this.shape = shape; this.seed = seed; keep = Keep.is(shape) ? Keep.of(shape) : null; }
	String at(int x, int y, int z) { return keep.at(x, y, z); }
}
