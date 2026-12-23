package dev.center.arachnophobia.world;

/**
 * Furnishes a finished shell. Looks at an empty place and its neighbours and decides, always the same way, what stands along the wall,
 * hangs from the ceiling or on the wall there. Nothing it puts may close a passage: a thing on the floor needs a whole wall behind it and
 * two free steps in front. No Minecraft in here, like in {@link Vast}.
 */
public final class Dress {
	private Dress() { }
	public interface Plan { String at(int x, int y, int z); }
	/** Along the walls, on the walls, under the ceiling, in the middle of large floors. */
	private record Set(String[] floor, String[] wall, String[] hang, String[] open) { }
	private static String[] l(String s) { return s.isEmpty() ? new String[0] : s.split(" "); }
	private static Set s(String floor, String wall, String hang, String open) { return new Set(l(floor), l(wall), l(hang), l(open)); }
	private static final java.util.Map<String, Set> SETS = java.util.Map.ofEntries(
		java.util.Map.entry("church", s("weeping_statue bone_candelabra knight_statue weeping_statue standing_coffin bone_candelabra", "bone_sconce tapestry", "bone_chandelier soul_censer", "")),
		java.util.Map.entry("crypt", s("sarcophagus standing_coffin urn skull_pile tall_urn sarcophagus bone_candelabra", "bone_sconce shackles", "soul_censer hanged_bones", "sarcophagus")),
		java.util.Map.entry("web", s("egg_clutch web_idol skull_pile urn egg_clutch standing_coffin", "bone_sconce shackles", "web_lantern hanging_cage hanged_bones", "egg_clutch")),
		java.util.Map.entry("fort", s("brazier weapon_rack gargoyle_statue iron_maiden knight_statue old_crate torture_rack brazier", "bone_sconce crossed_blades tapestry beast_trophy", "bone_chandelier hanging_cage meat_hooks", "brazier stocks")),
		java.util.Map.entry("bones", s("skull_pile brazier crystal_cluster_big urn egg_clutch skull_pile", "bone_sconce shackles", "hanged_bones web_lantern", "skull_pile brazier")),
		java.util.Map.entry("jail", s("iron_maiden stocks torture_rack skull_pile", "shackles bone_sconce", "hanging_cage hanged_bones", "stocks")),
		java.util.Map.entry("forge", s("weapon_rack brazier old_crate", "crossed_blades bone_sconce", "meat_hooks hanging_cage", "brazier")),
		java.util.Map.entry("vault", s("knight_statue tall_urn urn gargoyle_statue", "bone_sconce crossed_blades", "bone_chandelier", "")),
		java.util.Map.entry("altar", s("web_idol bone_candelabra weeping_statue", "tapestry bone_sconce", "soul_censer", "bone_candelabra")),
		java.util.Map.entry("larder", s("old_crate urn old_crate ritual_table", "shackles bone_sconce", "meat_hooks hanged_bones", "")),
		java.util.Map.entry("lab", s("alchemy_set ritual_table tall_urn book_pile", "bone_sconce beast_trophy", "soul_censer web_lantern", "ritual_table")),
		java.util.Map.entry("books", s("book_pile dusty_mirror bone_candelabra weeping_statue", "bone_sconce tapestry", "bone_chandelier", "book_pile")),
		java.util.Map.entry("camp", s("weapon_rack old_crate brazier", "crossed_blades beast_trophy bone_sconce", "web_lantern", "old_crate")),
		java.util.Map.entry("mine", s("old_crate crystal_cluster_big skull_pile", "shackles bone_sconce", "web_lantern", "crystal_cluster_big")),
		java.util.Map.entry("garden", s("weeping_statue tall_urn grave_cross", "bone_sconce", "web_lantern", "grave_cross")),
		java.util.Map.entry("ant_way", s("scent_brazier leaf_stack egg_clutch urn", "comb_banner", "honey_ant", "scent_brazier")),
		java.util.Map.entry("ant_store", s("leaf_stack old_crate urn mushroom_bed", "comb_banner", "honey_ant", "leaf_stack")),
		java.util.Map.entry("ant_guard", s("jaw_rack weapon_rack scent_brazier jaw_rack", "comb_banner crossed_blades", "honey_ant", "scent_brazier")),
		java.util.Map.entry("ant_nurse", s("larva_cradle larva_cradle egg_clutch scent_brazier", "comb_banner", "honey_ant web_lantern", "larva_cradle")),
		java.util.Map.entry("ant_queen", s("swarm_idol scent_brazier larva_cradle jaw_rack", "comb_banner", "honey_ant", "scent_brazier larva_cradle")),
		java.util.Map.entry("ant_farm", s("mushroom_bed mushroom_bed leaf_stack", "comb_banner", "honey_ant", "mushroom_bed")),
		java.util.Map.entry("moth_lawn", s("nectar_cup moon_idol pollen_harp nectar_cup", "wing_banner", "chrysalis_lamp", "nectar_cup moon_idol")),
		java.util.Map.entry("moth_loom", s("silk_loom egg_clutch pollen_harp silk_loom", "wing_banner", "chrysalis_lamp", "silk_loom nectar_cup")),
		java.util.Map.entry("moth_books", s("moth_mirror book_pile pollen_harp moon_idol", "wing_banner", "chrysalis_lamp", "moth_mirror nectar_cup")),
		java.util.Map.entry("moth_throne", s("moon_idol nectar_cup moth_mirror", "wing_banner", "chrysalis_lamp", "moon_idol nectar_cup")),
		java.util.Map.entry("man_hall", s("blade_tree orchid_shrine jade_gong", "mantis_mask", "oothec_lamp", "")),
		java.util.Map.entry("man_belly", s("orchid_shrine blade_tree duel_dummy orchid_shrine", "mantis_mask", "oothec_lamp", "orchid_shrine blade_tree")),
		java.util.Map.entry("man_books", s("scroll_nest book_pile orchid_shrine scroll_nest", "mantis_mask", "oothec_lamp", "")),
		java.util.Map.entry("man_dojo", s("weapon_rack blade_tree duel_dummy", "mantis_mask crossed_blades", "oothec_lamp", "")),
		java.util.Map.entry("man_garden", s("orchid_shrine jade_gong scroll_nest", "mantis_mask", "oothec_lamp", "")),
		java.util.Map.entry("man_skull", s("blade_tree scroll_nest jade_gong orchid_shrine", "mantis_mask", "oothec_lamp", "orchid_shrine blade_tree")),
		java.util.Map.entry("leg_way", s("molt_husk segment_drum leg_candelabra skull_pile", "claw_trophy", "hanging_leg", "segment_drum molt_husk")),
		java.util.Map.entry("leg_forge", s("venom_vat leg_candelabra jaw_rack molt_husk", "claw_trophy", "hanging_leg", "venom_vat leg_candelabra")),
		java.util.Map.entry("leg_lair", s("leg_candelabra molt_husk venom_vat segment_drum", "claw_trophy", "hanging_leg", "leg_candelabra molt_husk segment_drum")),
		java.util.Map.entry("bare", s("", "", "", "")), java.util.Map.entry("snake_yard", s("coil_lamp urn egg_basket tall_urn", "", "", "")),
		java.util.Map.entry("snake_way", s("coil_lamp egg_basket skull_pile urn", "fang_gate", "hanged_bones", "coil_lamp")),
		java.util.Map.entry("snake_wreck", s("old_crate urn book_pile coil_lamp weapon_rack", "skin_curtain", "web_lantern", "old_crate")),
		java.util.Map.entry("snake_nest", s("egg_basket coil_lamp", "skin_curtain", "chrysalis_lamp", "egg_basket")),
		java.util.Map.entry("snake_venom", s("venom_vat venom_fount alchemy_set", "fang_gate", "hanged_bones", "venom_vat")),
		java.util.Map.entry("snake_skins", s("serpent_idol coil_lamp egg_basket", "skin_curtain", "hanged_bones", "coil_lamp")),
		java.util.Map.entry("snake_hoard", s("hoard tall_urn hoard serpent_idol", "fang_gate", "bone_chandelier", "hoard")),
		java.util.Map.entry("snake_heart", s("serpent_idol coil_lamp hoard venom_fount", "fang_gate", "hanged_bones", "coil_lamp hoard")),
		java.util.Map.entry("end_shore", s("crystal_cluster_big nectar_cup coil_lamp", "claw_trophy wing_banner", "chrysalis_lamp", "crystal_cluster_big nectar_cup")),
		java.util.Map.entry("end_reef", s("crystal_cluster_big nectar_cup egg_basket", "comb_banner", "chrysalis_lamp", "nectar_cup crystal_cluster_big")),
		java.util.Map.entry("end_pearl", s("moth_mirror hoard egg_basket crystal_cluster_big", "wing_banner", "soul_censer chrysalis_lamp", "hoard nectar_cup")),
		java.util.Map.entry("end_stars", s("scroll_nest book_pile moth_mirror pollen_harp", "wing_banner tapestry", "soul_censer", "moth_mirror scroll_nest")),
		java.util.Map.entry("end_hatch", s("larva_cradle egg_clutch egg_basket molt_husk", "skin_curtain", "web_lantern", "larva_cradle")),
		java.util.Map.entry("end_wings", s("moon_idol silk_loom moth_mirror", "wing_banner", "chrysalis_lamp", "moon_idol")),
		java.util.Map.entry("end_dusk", s("alchemy_set nectar_cup orchid_shrine", "mantis_mask wing_banner", "chrysalis_lamp", "nectar_cup")),
		java.util.Map.entry("end_throne", s("moon_idol moth_mirror hoard pollen_harp", "wing_banner", "chrysalis_lamp soul_censer", "moon_idol nectar_cup")),
		java.util.Map.entry("tomb_hall", s("tall_urn brazier scroll_nest urn", "crossed_blades tapestry", "", "")),
		java.util.Map.entry("tomb_wake", s("standing_coffin tall_urn alchemy_set", "tapestry", "", "")),
		java.util.Map.entry("tomb_sun", s("scroll_nest hoard tall_urn", "tapestry", "", "")),
		java.util.Map.entry("tomb_king", s("standing_coffin tall_urn weapon_rack hoard brazier", "crossed_blades tapestry", "", "sarcophagus tall_urn")),
		java.util.Map.entry("tomb_hoard", s("hoard tall_urn weapon_rack hoard sarcophagus", "crossed_blades", "", "hoard hoard")),
		java.util.Map.entry("hive_store", s("leaf_stack old_crate urn nectar_cup", "comb_banner", "honey_ant", "leaf_stack")),
		java.util.Map.entry("hive_nurse", s("larva_cradle larva_cradle egg_clutch", "comb_banner", "honey_ant", "larva_cradle")),
		java.util.Map.entry("hive_guard", s("jaw_rack weapon_rack scent_brazier duel_dummy", "comb_banner crossed_blades", "honey_ant", "scent_brazier")),
		java.util.Map.entry("hive_lore", s("scroll_nest alchemy_set book_pile scent_brazier", "comb_banner", "honey_ant", "")),
		java.util.Map.entry("hive_gallery", s("nectar_cup scent_brazier scroll_nest", "comb_banner", "", "")),
		java.util.Map.entry("hive_heart", s("larva_cradle egg_clutch swarm_idol scent_brazier", "comb_banner", "honey_ant", "larva_cradle egg_clutch")),
		java.util.Map.entry("sea_hall", s("tall_urn hoard egg_basket venom_fount", "wing_banner", "", "")),
		java.util.Map.entry("sea_books", s("scroll_nest book_pile moth_mirror", "", "", "scroll_nest")),
		java.util.Map.entry("sea_rest", s("nectar_cup old_crate scroll_nest tall_urn", "", "", "nectar_cup")),
		java.util.Map.entry("sea_works", s("alchemy_set venom_vat old_crate", "", "", "alchemy_set")),
		java.util.Map.entry("mine_store", s("old_crate weapon_rack hoard urn old_crate", "crossed_blades", "", "old_crate hoard")),
		java.util.Map.entry("mine_house", s("old_crate weapon_rack leaf_stack", "crossed_blades", "", "")),
		java.util.Map.entry("bone_bank", s("standing_coffin skull_pile urn sarcophagus", "beast_trophy claw_trophy", "hanged_bones", "")),
		java.util.Map.entry("bone_walk", s("scroll_nest tall_urn brazier old_crate", "tapestry crossed_blades", "", "")),
		java.util.Map.entry("bone_pump", s("skull_pile hoard standing_coffin brazier", "beast_trophy", "", "skull_pile")),
		java.util.Map.entry("pyre_ring", s("weapon_rack old_crate jaw_rack", "crossed_blades", "", "")),
		java.util.Map.entry("pyre_hall", s("brazier jaw_rack tall_urn", "tapestry crossed_blades", "", "brazier")),
		java.util.Map.entry("pyre_arms", s("weapon_rack duel_dummy jaw_rack", "crossed_blades", "", "duel_dummy")),
		java.util.Map.entry("pyre_lore", s("scroll_nest book_pile alchemy_set hoard", "tapestry", "", "")),
		java.util.Map.entry("arena", s("gargoyle_statue brazier skull_pile stocks", "shackles tapestry bone_sconce", "", "")));
	private static final java.util.Set<String> LONG = java.util.Set.of("sarcophagus", "torture_rack");

	static double hash(long s, int x, int y, int z) { long h = s ^ x * 0x9E3779B97F4A7C15L ^ y * 0xC2B2AE3D27D4EB4FL ^ z * 0x165667B19E3779F9L; h ^= h >>> 32; h *= 0xD6E8FEB86659FD93L; h ^= h >>> 32; h *= 0xD6E8FEB86659FD93L; h ^= h >>> 32; return (h >>> 11) * 0x1.0p-53; }
	private static final String[] THIN = {"air", "candle", "lantern", "chain", "fence", "slab", "stairs", "water", "lava", "cobweb", "vines", "pot", "campfire", "plant", "cocoon", "egg_sac", "skeleton_skull", "wither_skel", "pane", "brick_wall", "silkstone_wall", "ladder", "torch", "carpet", "lily", "grass", "fern", "tulip", "orchid", "bells", "rose", "nest", "altar", "bars", "black_silk", "crimson_silk", "barrel", "crystal", "rail", "flower", "moss_", "bloom", "sprouts"};
	/** A whole block one can lean a statue on. */
	public static boolean full(String s) {
		if (s == null || s.charAt(0) == '?' || s.equals("x")) return false;
		for (String t : THIN) if (s.contains(t)) return s.contains("lamp") && !s.contains("lantern");
		return true;
	}
	private static boolean open(String s) { return s != null && s.equals("air"); }
	private static final int[][] SIDES = {{0, -1}, {0, 1}, {-1, 0}, {1, 0}};
	private static String name(int dx, int dz) { return dz < 0 ? "north" : dz > 0 ? "south" : dx < 0 ? "west" : "east"; }

	/** The five kingdoms are furnished twice as thick as the dungeons above. */
	private static boolean own(String zone) { return zone.startsWith("ant_") || zone.startsWith("moth_") || zone.startsWith("man_") || zone.startsWith("leg_") || zone.startsWith("snake_") || zone.startsWith("end_") || zone.startsWith("tomb_") || zone.startsWith("hive_") || zone.startsWith("sea_") || zone.startsWith("mine_") || zone.startsWith("bone_") || zone.startsWith("pyre_"); }

	/** Called where the plan says "air". */
	public static String at(Plan p, int x, int y, int z, String zone, long seed) {
		if (zone.equals("bare")) return null;
		Set set = SETS.get(zone);
		String under = p.at(x, y - 1, z);
		if (full(under)) return floor(p, x, y, z, set, seed, own(zone));
		// on the wall, three above the floor; tapestries once more higher up
		for (int[] d : SIDES) {
			if (!full(p.at(x + d[0], y, z + d[1])) || !full(p.at(x + d[0], y - 1, z + d[1]))) continue;
			if (!open(p.at(x - d[0], y, z - d[1])) || !open(p.at(x - 2 * d[0], y, z - 2 * d[1])) || !open(p.at(x - d[1], y, z - d[0])) || !open(p.at(x + d[1], y, z + d[0]))) return null;
			int t = Math.abs(d[0] != 0 ? z : x), k = 1; while (k < 10 && open(p.at(x, y - k, z))) k++;
			if (k < 10 && !full(p.at(x, y - k, z))) return null;
			String f = "[facing=" + name(-d[0], -d[1]) + "]";
			if (own(zone)) return (k == 3 && t % 4 == 1 || k == 7 && t % 6 == 3) && set.wall.length > 0 ? set.wall[(int) (hash(seed, x / 3, y, z / 3) * set.wall.length)] + f : null;
			if (k == 3 && t % 6 == 2) return "bone_sconce" + f;
			if (k == 3 && t % 6 == 5 && set.wall.length > 0) { String w = set.wall[(int) (hash(seed, x / 3, y, z / 3) * set.wall.length)]; return w.equals("bone_sconce") ? null : w + f; }
			if (k == 8 && t % 10 == 0) for (String w : set.wall) if (w.equals("tapestry") || w.equals("crossed_blades")) return w + f;
			return null;
		}
		return hang(p, x, y, z, set, seed, own(zone));
	}

	private static String floor(Plan p, int x, int y, int z, Set set, long seed, boolean own) {
		if (!open(p.at(x, y + 1, z)) || !open(p.at(x, y + 2, z))) return null;
		for (int[] d : SIDES) {
			int bx = d[0], bz = d[1], lx = d[1], lz = d[0];
			if (!full(p.at(x + bx, y, z + bz)) || !full(p.at(x + bx, y + 1, z + bz))) continue;
			for (int k = 1; k <= 2; k++) if (!open(p.at(x - bx * k, y, z - bz * k)) || !open(p.at(x - bx * k, y + 1, z - bz * k)) || !full(p.at(x - bx * k, y - 1, z - bz * k))) return null;
			boolean corner = false, tight = false;
			for (int q = -1; q <= 1; q += 2) { // no doorway right beside it
				String side = p.at(x + lx * q, y, z + lz * q);
				if (full(side)) { corner = true; continue; }
				if (!open(side) || !full(p.at(x + lx * q, y - 1, z + lz * q)) || !full(p.at(x + bx + lx * q, y, z + bz + lz * q)) || !full(p.at(x + bx + lx * q, y + 1, z + bz + lz * q))) return null;
				tight |= !open(p.at(x + lx * q * 2, y, z + lz * q * 2));
			}
			int t = Math.abs(bx != 0 ? z : x);
			if (set.floor.length == 0 || !corner && t % (own ? 3 : 4) != 0 || corner && hash(seed, x, y, z) > (own ? .9 : .75)) return null;
			String w = set.floor[(int) (hash(seed, x / 2, y, z / 2) * set.floor.length)];
			if (LONG.contains(w)) return corner || tight ? "urn[facing=north]" : w + "[facing=" + name(lx, lz) + "]";
			return w + "[facing=" + name(-bx, -bz) + "]";
		}
		if (set.open.length == 0 || Math.floorMod(Math.abs(x) + (int) (hash(seed, x < 0 ? 1 : 2, 5, Math.floorDiv(z, 8)) * 5), 9) != 4 || Math.floorMod(z, 8) != 5 || hash(seed, x, y + 9, z) < .35) return null;
		int m = own ? 1 : 2; for (int i = -m; i <= m; i++) for (int j = -m; j <= m; j++) if ((i != 0 || j != 0) && (!open(p.at(x + i, y, z + j)) || !open(p.at(x + i, y + 1, z + j)) || !full(p.at(x + i, y - 1, z + j)))) return null;
		return set.open[(int) (hash(seed, x, y, z) * set.open.length)] + "[facing=" + name(x > 0 ? -1 : 1, 0) + "]";
	}

	private static String hang(Plan p, int x, int y, int z, Set set, long seed, boolean own) {
		if (set.hang.length == 0 || Math.floorMod(Math.abs(x), 6) != 3 || Math.floorMod(Math.abs(z) + (Math.abs(x) / 6) * 3, 6) != 3 || hash(seed, x, 77, z) > (own ? .9 : .62)) return null;
		int up = 1; while (up <= 9 && open(p.at(x, y + up, z))) up++;
		if (up > 9 || !full(p.at(x, y + up, z))) return null;
		int top = y + up - 1, room = 1; while (room < 26 && open(p.at(x, top - room, z))) room++; // how much air there is under this ceiling
		if (room < 5) return null;
		int len = room < 7 ? 1 : Math.min(9, 1 + (int) ((room - 5) * (.35 + .4 * hash(seed, x, 78, z))));
		if (up > len) return null;
		if (up < len) return "minecraft:chain";
		for (int[] d : SIDES) if (!open(p.at(x + d[0], y, z + d[1]))) return "minecraft:chain";
		String w = set.hang[(int) (hash(seed, x, 79, z) * set.hang.length)];
		return w + "[facing=" + (hash(seed, x, 80, z) < .5 ? "north" : "east") + "]";
	}
}
