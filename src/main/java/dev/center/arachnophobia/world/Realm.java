package dev.center.arachnophobia.world;

/**
 * The seats of the five queens and kings, plain arithmetic like {@link Vast}: a mountain the ants built, a glass garden of moths, the praying
 * colossus of the mantis, the bed of the great scolopendra and the gullet of the snake mother. Every floor is reached on foot.
 */
final class Realm {
	static final String[] SHAPES = {"anthill", "garden", "pagoda", "bed", "pit", "nautilus", "chrysalis", "hamlet", "womb", "mastaba", "apiary", "sunken", "lanternmine", "viaduct", "pyrefort", "clockwork", "organ", "pride", "coil", "cattown", "oasis", "piles", "longhouses"};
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
			case "sunken" -> new Object[][] {{7, 1, 7, "library"}, {-7, 1, -7, "shrine"}, {4, 1, -34, "treasury"}, {-4, 1, -34, "alchemy"}, {4, 1, 34, "larder"}, {3, -22, 20, "realm_sunken"}, {-3, -22, 20, "treasury"}, {3, -22, -20, "armory"}};
			case "lanternmine" -> new Object[][] {{6, 1, -6, "larder"}, {-6, 1, -6, "barracks"}, {40, -30, -31, "mine"}, {40, -30, -37, "forge"}, {-40, -30, -31, "mine"}, {-40, -30, -37, "realm_lanternmine"}, {-38, -30, -38, "treasury"}};
			case "pride" -> new Object[][] {{22, 1, -35, "treasury"}, {22, 1, -20, "armory"}, {-22, 1, -35, "library"}, {-22, 1, -20, "larder"}, {4, 3, -37, "realm_pride"}, {-4, 3, -37, "treasury"}, {19, 7, 1, "garden"}, {-19, 1, 8, "garden"}};
			case "coil" -> new Object[][] {{35, -31, 0, "alchemy"}, {-35, -31, 0, "treasury"}, {0, -31, -35, "realm_coil"}, {3, -31, -35, "crypt"}, {-3, -31, -35, "nest"}};
			case "viaduct" -> new Object[][] {{17, -14, 26, "crypt"}, {-17, -14, 4, "barracks"}, {17, -7, -4, "library"}, {-17, -7, 26, "shrine"}, {17, -14, -28, "armory"}, {-17, -7, -28, "alchemy"}, {4, -14, -57, "realm_viaduct"}, {-4, -14, -57, "treasury"}};
			case "pyrefort" -> new Object[][] {{11, 1, 4, "larder"}, {-11, 1, 4, "barracks"}, {11, 9, 3, "forge"}, {-11, 9, 3, "armory"}, {11, 17, 3, "library"}, {-11, 17, 3, "treasury"}, {5, 25, 10, "realm_pyrefort"}, {-5, 25, 10, "treasury"}};
			case "mastaba" -> new Object[][] {{-18, 1, -6, "library"}, {18, 1, -6, "alchemy"}, {-17, 1, 30, "barracks"}, {17, 1, 30, "larder"}, {5, 1, -36, "crypt"}, {4, 18, -26, "shrine"}, {-31, -22, 2, "armory"}, {-31, -22, 10, "treasury"}, {31, -22, 2, "forge"}, {31, -22, 10, "treasury"}, {4, -20, 23, "realm_mastaba"}, {-4, -20, 23, "treasury"}};
			case "apiary" -> new Object[][] {{12, 1, 25, "larder"}, {-12, 1, 25, "garden"}, {12, 1, -25, "alchemy"}, {-12, 1, -25, "library"}, {12, 11, 25, "nest"}, {-12, 11, 25, "armory"}, {12, 11, -25, "shrine"}, {-12, 11, -25, "barracks"}, {0, 21, -12, "treasury"}, {0, -17, -18, "realm_apiary"}, {3, -17, -18, "treasury"}};
			case "hamlet" -> new Object[][] {{2, 2, -23, "library"}, {16, 2, -7, "larder"}};
			case "cattown" -> new Object[][] {{2, 2, -24, "larder"}, {17, 2, 14, "library"}, {-17, 2, 8, "larder"}};
			case "oasis" -> new Object[][] {{2, 2, -24, "treasury"}, {16, 2, 14, "larder"}, {-16, 2, 8, "alchemy"}};
			case "piles" -> new Object[][] {{1, 2, -23, "alchemy"}, {16, 2, 11, "larder"}};
			case "longhouses" -> new Object[][] {{2, 2, -26, "armory"}, {16, 2, 14, "larder"}, {-16, 2, 8, "library"}};
			case "clockwork" -> new Object[][] {{10, 1, 3, "larder"}, {-10, 1, 3, "library"}, {11, 9, 5, "forge"}, {-11, 9, 5, "alchemy"}, {10, 17, 7, "armory"}, {-10, 17, 7, "library"}, {4, 25, 11, "realm_clockwork"}, {-4, 25, 11, "treasury"}};
			case "organ" -> new Object[][] {{14, 1, 10, "library"}, {-14, 1, 10, "shrine"}, {14, 1, -8, "larder"}, {-14, 1, -8, "alchemy"}, {14, 9, -4, "library"}, {-14, 9, -4, "armory"}, {13, 3, -26, "realm_organ"}, {-13, 3, -26, "treasury"}};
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
			case "sunken" -> new int[][] {{6, 1, 0, 0}, {-6, 1, 3, 0}, {30, 1, 5, 1}, {-30, 1, 5, 0}, {0, 1, -28, 1}, {8, -22, 0, 0}, {-8, -22, 0, 0}, {0, -22, 8, 1}, {0, -22, -8, 1}, {19, -22, 0, 0}, {4, 1, 28, 0}};
			case "lanternmine" -> new int[][] {{5, 1, 3, 0}, {8, -30, -34, 0}, {-8, -30, -34, 0}, {0, -30, -24, 1}, {0, -30, -44, 1}, {37, -30, -34, 0}, {-37, -30, -34, 1}, {9, -30, -40, 0}, {-9, -30, -28, 0}};
			case "pride" -> new int[][] {{0, 1, 34, 0}, {2, 1, 24, 0}, {12, 1, 4, 0}, {-12, 1, -4, 1}, {0, 1, -22, 0}, {18, 1, -28, 1}, {-18, 1, -26, 0}, {3, 1, -30, 0}};
			case "coil" -> new int[][] {{20, 1, 6, 0}, {-19, 1, -8, 0}, {5, -19, 20, 1}, {12, -31, 6, 0}, {-12, -31, -6, 0}, {6, -31, -13, 1}, {32, -31, 2, 0}, {-32, -31, -2, 1}};
			case "viaduct" -> new int[][] {{0, -14, 34, 0}, {-3, -14, 20, 0}, {0, -14, 2, 1}, {-3, -14, -12, 0}, {14, -14, 20, 0}, {-14, -14, -18, 0}, {13, -7, 8, 0}, {-13, -7, 0, 1}, {0, 1, 5, 0}, {7, -14, -44, 1}, {-7, -14, -44, 1}, {0, -14, -36, 0}};
			case "pyrefort" -> new int[][] {{0, 1, 38, 0}, {0, 1, 22, 0}, {31, 1, 4, 0}, {-31, 1, 4, 0}, {4, 1, 4, 1}, {-4, 1, 4, 0}, {4, 9, 6, 0}, {-4, 9, 6, 1}, {4, 17, 6, 1}, {-4, 17, 6, 0}, {31, 12, 0, 0}, {-31, 12, 0, 0}, {8, 25, 2, 0}, {-8, 25, 2, 0}};
			case "mastaba" -> new int[][] {{3, 1, 29, 0}, {-3, 1, 20, 0}, {9, 1, 4, 0}, {-9, 1, -2, 1}, {0, 1, 5, 0}, {0, 1, -31, 1}, {3, 1, -28, 0}, {0, 18, -29, 2}, {0, -22, -8, 1}, {7, -22, -2, 0}, {-7, -22, 0, 0}, {-5, -22, 13, 2}, {5, -22, 13, 2}, {24, -22, 6, 0}, {-24, -22, 6, 0}};
			case "apiary" -> new int[][] {{2, 1, 27, 0}, {-2, 1, 24, 0}, {0, 1, 11, 1}, {8, 1, 0, 0}, {-8, 1, 0, 0}, {12, 1, 21, 0}, {-12, 11, -21, 0}, {0, 11, 12, 1}, {0, 11, -12, 0}, {0, 21, 12, 1}, {8, -17, 8, 0}, {-8, -17, 8, 0}, {8, -17, -8, 1}, {-8, -17, -8, 1}};
			case "hamlet" -> new int[][] {{6, 1, 3, 4}, {13, 2, 10, 4}, {-13, 2, 10, 5}, {-14, 2, -9, 6}, {14, 2, -9, 7}, {0, 2, -18, 8}, {-2, 1, 22, 9}, {3, 1, 21, 9}, {-5, 1, -5, 10}, {5, 1, -10, 11}, {-6, 1, 4, 4}};
			case "cattown" -> new int[][] {{7, 1, 3, 4}, {12, 1, 9, 5}, {-12, 1, 9, 6}, {-7, 1, 3, 7}, {0, 2, -19, 8}, {2, 1, 22, 9}, {-2, 1, 21, 10}, {6, 1, 8, 100}, {-6, 1, 8, 100}, {6, 1, -7, 100}, {-6, 1, -7, 100}, {0, 1, 12, 100}, {3, 1, 16, 100}, {-3, 1, 14, 100}, {0, 1, -12, 100}, {10, 1, 0, 100}, {-10, 1, 0, 100}, {18, 2, 11, 100}, {-18, 2, 11, 100}, {-19, 2, -9, 100}, {19, 2, -9, 100}};
			case "oasis" -> new int[][] {{9, 1, 8, 4}, {-9, 1, 8, 5}, {9, 1, -12, 6}, {-9, 1, -12, 7}, {0, 2, -19, 8}, {2, 1, 22, 9}, {-2, 1, 21, 9}, {0, 1, 11, 10}, {8, 1, 19, 11}, {4, 1, 11, 101}, {-11, 1, 1, 101}, {11, 1, -3, 101}, {-19, 2, -9, 101}};
			case "piles" -> new int[][] {{3, 1, 1, 4}, {-3, 1, -1, 5}, {18, 2, 10, 6}, {-18, 2, 10, 7}, {0, 2, -21, 8}, {1, 1, 24, 9}, {-1, 1, 22, 9}, {-7, 1, 19, 10}, {9, 1, 19, 11}, {0, 1, 7, 101}, {0, 1, -11, 101}, {-19, 2, -9, 101}, {19, 2, -9, 101}};
			case "longhouses" -> new int[][] {{6, 1, 3, 4}, {-6, 1, 3, 5}, {12, 1, 7, 6}, {-12, 1, 7, 7}, {0, 2, -19, 8}, {2, 1, 22, 9}, {-2, 1, 21, 9}, {5, 1, -8, 10}, {-5, 1, -8, 11}, {0, 1, 10, 101}, {7, 1, -3, 101}, {-19, 2, -9, 101}, {19, 2, -9, 101}};
			case "clockwork" -> new int[][] {{0, 1, 20, 0}, {5, 1, 5, 0}, {-5, 1, 5, 0}, {9, 9, 3, 1}, {-9, 9, 3, 0}, {8, 17, 5, 0}, {-8, 17, 5, 1}, {0, 25, 5, 3}};
			case "organ" -> new int[][] {{0, 1, 24, 0}, {0, 1, 8, 0}, {13, 1, 2, 0}, {-13, 1, 2, 1}, {13, 9, 12, 0}, {-13, 9, 12, 0}, {13, 9, 2, 1}, {0, 3, -22, 3}};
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
			case "hamlet", "womb", "cattown", "oasis", "piles", "longhouses": return "bare";
			case "sunken": { if (y < -4) return Math.hypot(x, z) < 12 || Math.abs(x) > 23 ? "bare" : "sea_hall"; double c = Math.hypot(x, z); return c < 12 ? "sea_books" : c > 38 ? "bare" : Math.abs(x) > 22 ? "sea_rest" : z < 0 ? "sea_works" : "bare"; }
			case "lanternmine": return y < 0 ? Math.abs(x) > 32 ? "mine_store" : "bare" : Math.abs(x) < 8 && Math.abs(z) < 8 && y < 5 && Math.hypot(x, z) > 5.4 ? "mine_house" : "bare";
			case "pride": return z < -17 && Math.abs(x) > 12 && y < 7 ? x > 0 ? "man_dojo" : "man_books" : "bare";
			case "coil": return y < -20 && Math.max(Math.abs(x), Math.abs(z)) > 28 ? x > 0 ? "snake_venom" : x < 0 && Math.abs(z) < 6 ? "snake_hoard" : "snake_heart" : "bare";
			case "viaduct": return y > 1 ? "bare" : z < -30 ? Math.abs(x) > 6 && y < -10 ? "bone_pump" : "bare" : Math.abs(x) > 11 ? y < -8 ? "bone_bank" : "bone_walk" : "bare";
			case "pyrefort": { double c = Math.hypot(x, z); if (y > 23 || y < 0) return "bare"; if (c > 29.8 && c < 32 && y < 10) return "pyre_ring"; return c > 13.4 || Math.hypot(x, z + 9) < 5 ? "bare" : y < 8 ? "pyre_hall" : y < 16 ? "pyre_arms" : "pyre_lore"; }
			case "mastaba": return y < -5 ? Math.abs(x) > 21 ? "tomb_hoard" : z < -13 ? "bare" : "tomb_king" : z > 12 ? "bare" : z > -10 ? y > 12 ? "bare" : "tomb_hall" : y > 14 ? "tomb_sun" : Math.abs(x) > 6 ? "bare" : "tomb_wake";
			case "apiary": { double c = Math.hypot(x, z); if (y < 0) return c < 19 ? "hive_heart" : "bare"; if (c > 15.2 && Math.abs(z) < 8 || y > 29) return "bare"; if (c < 14.5) return y > 9 ? "hive_gallery" : "bare"; if (Math.hypot(Math.abs(x) - 12.5, Math.abs(z) - 21.7) > 5.6) return "bare"; return y > 20 ? "bare" : y > 10 ? z > 0 ? "hive_nurse" : "hive_guard" : z > 0 ? "hive_store" : "hive_lore"; }
			case "clockwork": { double c = Math.hypot(x, z); return c > 13.4 || Math.hypot(x, z + 9) < 5 || y > 23 ? "bare" : c < 7.5 ? "bare" : y < 8 ? "end_dusk" : y < 16 ? "end_stars" : "end_wings"; }
			case "organ": return z > 27 || z < -24 || Math.abs(x) < 10 || Math.abs(x) > 16 ? "bare" : y > 8 ? x > 0 ? "end_wings" : "end_stars" : x > 0 ? "end_dusk" : "end_throne";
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
