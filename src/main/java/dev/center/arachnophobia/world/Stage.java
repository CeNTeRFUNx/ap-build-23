package dev.center.arachnophobia.world;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Finishes a raised building: half columns and cornices on bare walls, and groups of things on wide empty floors. A group always keeps a free ring
 * of two steps round itself, so it can never close a way. No Minecraft in here, like in {@link Vast}.
 */
final class Stage {
	interface Put { void p(int u, int y, int v, String b); }
	private static final String AIR = "air", M = "minecraft:";
	/** The stone of a place, its lamp and wood, what stands on its pedestals, what grows in its beds, and which groups belong here. */
	record Look(String stairs, String slab, String wall, String pillar, String block, String lamp, String wood, String cloth, String soil, String[] plants, String[] idols, String[] goods, String light, String[] groups) { }
	private static String[] l(String s) { return s.split(" "); }
	private static Look own(String f, String lamp, String wood, String cloth, String soil, String plants, String idols, String goods, String light, String groups) { return new Look(f + "_brick_stairs", f + "_brick_slab", f + "_brick_wall", f + "_pillar", "polished_" + f, lamp, M + wood, M + cloth, soil, l(plants), l(idols), l(goods), light, l(groups)); }
	private static Look old(String f, String block, String pillar, String lamp, String wood, String cloth, String plants, String idols, String goods, String light, String groups) { return new Look(M + f + "_stairs", M + f + "_slab", M + f + "_wall", pillar, block, lamp, M + wood, M + cloth, M + "moss_block", l(plants), l(idols), l(goods), light, l(groups)); }
	/** The catacombs, by their stone. */
	static Look lair(String t) {
		String f = switch (t) { case "nether" -> "cinder"; case "end", "crystal" -> "geode"; case "bone" -> "fossil"; case "mire" -> "mire"; case "web" -> "silkstone"; case "sang", "rime", "honey", "tomb", "lunar", "noct", "rust", "spore" -> t; default -> "chitin"; }, lamp = switch (f) { case "cinder" -> "ember_lamp"; case "geode" -> "prism_lamp"; case "fossil" -> "marrow_lamp"; case "silkstone" -> "silk_lamp"; case "sang" -> "blood_lamp"; case "tomb" -> "grave_lamp"; case "chitin" -> "venom_lamp"; default -> f + "_lamp"; };
		String cloth = switch (f) { case "cinder", "rust" -> "orange"; case "geode", "noct" -> "purple"; case "mire", "spore" -> "green"; case "honey" -> "yellow"; case "rime", "lunar" -> "light_blue"; case "fossil", "tomb" -> "brown"; default -> "red"; };
		return new Look(f + "_brick_stairs", f + "_brick_slab", f + "_brick_wall", f.equals("silkstone") ? "silk_pillar" : f + "_pillar", f.equals("chitin") ? M + "polished_deepslate" : "polished_" + f, lamp, M + "dark_oak", M + cloth, M + "moss_block", l("minecraft:fern"), l(switch (f) { case "cinder", "rust" -> "brazier gargoyle_statue weapon_rack"; case "geode", "rime", "lunar" -> "crystal_cluster_big moon_idol dusty_mirror"; case "mire", "spore" -> "venom_vat weeping_statue alchemy_set"; case "silkstone", "honey" -> "web_idol weeping_statue egg_clutch"; default -> "weeping_statue knight_statue gargoyle_statue"; }), l("old_crate urn old_crate tall_urn"), "bone_candelabra", l("dais"));
	}
	private static Look look(String s) {
		return switch (s) {
			case "anthill" -> own("formic", "honey_lamp", "dark_oak", "orange", "formic_moss", "formic_sprout comb_shroom", "swarm_idol scent_brazier jaw_rack", "leaf_stack old_crate mushroom_bed", "scent_brazier", "farm crates dais eggs table canopy ruin racks cage fire");
			case "garden" -> own("pollen", "pollen_lamp", "cherry", "pink", "pollen_moss", "pollen_grass star_tulip moth_bell", "moon_idol pollen_harp moth_mirror", "nectar_cup silk_loom book_pile", "nectar_cup", "rug bed dais table arch canopy cage");
			case "pagoda" -> own("jade", "jade_lamp", "dark_oak", "green", "jade_moss", "jade_reed orchid_shrine jade_reed", "orchid_shrine jade_gong blade_tree", "duel_dummy scroll_nest book_pile", "scent_brazier", "pool bed dais arch table shelves racks cage");
			case "bed" -> own("scarlet", "scarlet_lamp", "dark_oak", "red", "scarlet_moss", "scarlet_whip", "segment_drum venom_vat molt_husk", "venom_vat old_crate jaw_rack", "leg_candelabra", "crates racks hearth cage ruin dais table fire");
			case "pit" -> own("husk", "husk_lamp", "acacia", "lime", "husk_moss", "husk_reed husk_bloom", "serpent_idol hoard tall_urn", "egg_basket hoard urn", "coil_lamp", "pool dais ruin canopy bed rug eggs cage");
			case "nautilus" -> own("nacre", "prism_lamp", "birch", "light_blue", "nacre_moss", "nacre_bud nacre_fan", "moth_mirror crystal_cluster_big moon_idol", "scroll_nest book_pile nectar_cup", "nectar_cup", "crystal shelves table dais pool rug canopy cage");
			case "chrysalis" -> own("umbral", "umbral_lamp", "dark_oak", "purple", "umbral_moss", "umbral_grass star_bud", "moon_idol moth_mirror crystal_cluster_big", "scroll_nest book_pile larva_cradle", "bone_candelabra", "crystal shelves rug dais eggs cage");
			case "organ" -> own("umbral", "umbral_lamp", "dark_oak", "purple", "umbral_moss", "umbral_grass star_bud", "weeping_statue knight_statue moon_idol", "book_pile scroll_nest", "bone_candelabra", "rug dais shelves arch cage");
			case "clockwork" -> own("husk", "nacre_lamp", "spruce", "orange", "husk_moss", "husk_reed", "alchemy_set dusty_mirror moth_mirror", "old_crate book_pile alchemy_set", "bone_candelabra", "table shelves crates dais rug hearth cage");
			case "mastaba" -> own("husk", "husk_lamp", "acacia", "blue", "husk_moss", "husk_reed husk_bloom", "tall_urn weapon_rack hoard", "tall_urn hoard scroll_nest", "brazier", "tomb dais rug arch canopy pool cage");
			case "apiary" -> own("honey", "honey_lamp", "dark_oak", "yellow", "honey_rock", "wax_flower", "swarm_idol nectar_cup scent_brazier", "leaf_stack larva_cradle nectar_cup", "scent_brazier", "bed crates eggs dais table canopy cage");
			case "viaduct" -> own("fossil", "husk_lamp", "dark_oak", "brown", "marrow_moss", "marrow_tulip dry_grass", "beast skull_pile standing_coffin", "skull_pile urn old_crate", "brazier", "tomb crates ruin fire racks dais cage bones");
			case "pyrefort" -> own("pyre", "pyre_lamp", "dark_oak", "red", "pyre_moss", "pyre_bud pyre_thorn", "brazier gargoyle_statue jaw_rack", "weapon_rack duel_dummy old_crate", "brazier", "hearth racks crates fire cage table dais ruin");
			case "sunken" -> new Look(M + "dark_prismarine_stairs", M + "dark_prismarine_slab", M + "prismarine_wall", M + "prismarine_bricks", M + "dark_prismarine", M + "sea_lantern", M + "warped", M + "cyan", M + "moss_block", l("minecraft:fern minecraft:blue_orchid"), l("tall_urn venom_fount moth_mirror"), l("hoard egg_basket scroll_nest"), "coil_lamp", l("pool dais bed ruin table rug cage crates"));
			case "lanternmine" -> old("deepslate_brick", M + "polished_deepslate", M + "stripped_spruce_log", M + "shroomlight", "spruce", "orange", "minecraft:fern minecraft:brown_mushroom", "crystal_cluster_big old_crate", "old_crate minecraft:barrel wood_pile", "minecraft:lantern", "crates crystal fire table racks cage ruin");
			case "pride" -> old("mossy_stone_brick", M + "stone_bricks", M + "chiseled_stone_bricks", M + "shroomlight", "jungle", "red", "minecraft:fern minecraft:short_grass", "minecraft:gold_block tall_urn hoard", "fruit_crate grain_sacks water_jugs", "brazier", "bed ruin dais bones rug fire crates");
			case "coil" -> old("tuff_brick", M + "polished_tuff", M + "chiseled_tuff_bricks", M + "verdant_froglight", "mangrove", "green", "minecraft:fern minecraft:azalea", "serpent_idol tall_urn", "egg_basket skull_pile", "coil_lamp", "eggs ruin dais pool bones bed cage");
			case "drowned" -> old("sandstone", M + "cut_sandstone", M + "chiseled_sandstone", M + "sea_lantern", "acacia", "cyan", "minecraft:short_grass minecraft:blue_orchid", "tall_urn water_jugs", "water_jugs old_crate egg_basket", "brazier", "canopy bed dais ruin rug crates arch");
			case "icering" -> old("tuff_brick", M + "packed_ice", M + "blue_ice", M + "sea_lantern", "spruce", "light_blue", "minecraft:fern", "knight_statue skull_pile", "fur_rug ale_keg wood_pile", "brazier", "crates fire crystal ruin");
			case "whalers", "wrecks" -> old("cobblestone", M + "spruce_planks", M + "stripped_spruce_log[axis=y]", M + "sea_lantern", "spruce", "light_blue", "minecraft:fern", "fish_rack old_crate", "fish_trap buckets old_crate ale_keg fish_rack", "wood_lamp", "crates table racks");
			case "crater" -> old("polished_blackstone_brick", M + "blackstone", M + "polished_basalt", M + "shroomlight", "jungle", "orange", "minecraft:fern minecraft:azalea", "skull_pile", "egg_basket leaf_stack", "brazier", "bones ruin bones pond_wild fire eggs");
			case "tollgate", "gallowsyard" -> old("stone_brick", M + "cracked_stone_bricks", M + "stripped_dark_oak_log[axis=y]", M + "shroomlight", "dark_oak", "gray", "minecraft:fern minecraft:dead_bush", "skull_pile grave_cross", "old_crate minecraft:barrel wood_pile", "brazier", "crates fire racks table ruin");
			case "stockade", "rookery" -> old("cobblestone", M + "mossy_cobblestone", M + "stripped_spruce_log[axis=y]", M + "shroomlight", "spruce", "black", "minecraft:fern minecraft:sweet_berry_bush", "duel_dummy skull_pile", "old_crate minecraft:barrel wood_pile grain_sacks", "brazier", "fire crates table racks crates");
			case "slagworks" -> old("nether_brick", M + "nether_bricks", M + "polished_basalt", M + "magma_block", "dark_oak", "gray", "minecraft:dead_bush", "weapon_rack skull_pile", "old_crate minecraft:barrel wood_pile", "brazier", "crates hearth racks fire");
			case "blackkeep" -> old("polished_blackstone_brick", M + "polished_blackstone_bricks", M + "polished_basalt[axis=y]", M + "shroomlight", "dark_oak", "red", "minecraft:dead_bush minecraft:fern", "knight_statue skull_pile iron_maiden", "old_crate minecraft:barrel weapon_rack wood_pile", "brazier", "racks crates table cage fire shelves hearth");
			default -> null;
		};
	}
	private static final java.util.Map<String, int[]> SIZE = java.util.Map.ofEntries(java.util.Map.entry("dais", new int[] {1, 1, 3}), java.util.Map.entry("canopy", new int[] {2, 2, 6}), java.util.Map.entry("ruin", new int[] {3, 1, 4}), java.util.Map.entry("table", new int[] {2, 1, 3}), java.util.Map.entry("shelves", new int[] {2, 0, 4}), java.util.Map.entry("crates", new int[] {1, 1, 3}), java.util.Map.entry("fire", new int[] {2, 2, 3}), java.util.Map.entry("pool", new int[] {2, 2, 2}), java.util.Map.entry("bed", new int[] {2, 1, 5}), java.util.Map.entry("rug", new int[] {2, 1, 3}), java.util.Map.entry("arch", new int[] {2, 0, 6}), java.util.Map.entry("cage", new int[] {1, 1, 5}), java.util.Map.entry("hearth", new int[] {1, 1, 6}), java.util.Map.entry("racks", new int[] {2, 1, 3}), java.util.Map.entry("eggs", new int[] {2, 2, 4}), java.util.Map.entry("crystal", new int[] {1, 1, 6}), java.util.Map.entry("tomb", new int[] {2, 2, 4}), java.util.Map.entry("farm", new int[] {2, 2, 2}), java.util.Map.entry("bones", new int[] {2, 1, 5}), java.util.Map.entry("pond_wild", new int[] {2, 2, 2}));
	static int[] size(String what) { return SIZE.get(what); }

	private static String on(String b) { return b + "[facing=south]"; }
	private static String prop(String b) { return b.startsWith(M) ? b : on(b); }
	private static String pick(String[] a, Random r) { return a[r.nextInt(a.length)]; }
	private static String side(int u, int v) { return Math.abs(u) > Math.abs(v) ? u > 0 ? "west" : "east" : v > 0 ? "north" : "south"; }
	/** One group round (0, 0); y = 0 stands on the floor. */
	static void build(String what, Look l, Random r, Put g) {
		String idol = pick(l.idols, r); if (idol.equals("beast")) idol = "skull_pile"; String cloth = l.cloth + "_carpet", candle = M + "candle[candles=" + (1 + r.nextInt(4)) + ",lit=true]";
		switch (what) {
			case "dais" -> { for (int u = -1; u <= 1; u++) for (int v = -1; v <= 1; v++) g.p(u, 0, v, u == 0 && v == 0 ? l.lamp : u * v != 0 ? l.slab : l.stairs + "[facing=" + side(u, v) + "]"); g.p(0, 1, 0, prop(idol)); }
			case "canopy" -> {
				for (int u = -2; u <= 2; u++) for (int v = -2; v <= 2; v++) { boolean c = Math.abs(u) == 2 && Math.abs(v) == 2; int e = Math.max(Math.abs(u), Math.abs(v)); if (c) for (int y = 0; y < 4; y++) g.p(u, y, v, y == 0 ? l.block : l.wall); else if (e <= 1) g.p(u, 0, v, e == 0 ? l.block : cloth); g.p(u, 4, v, c ? l.block : e == 2 ? l.stairs + "[facing=" + side(u, v) + "]" : l.block); if (e <= 1) g.p(u, 5, v, e == 0 ? l.lamp : l.slab); }
				g.p(0, 1, 0, prop(idol)); g.p(0, 3, 0, M + "lantern[hanging=true]");
			}
			case "ruin" -> { g.p(-3, 0, 0, l.block); g.p(-3, 1, 0, l.pillar); if (r.nextBoolean()) g.p(-3, 2, 0, l.pillar); boolean ax = !l.pillar.startsWith(M); for (int u = -1; u <= 2; u++) if (u != 1 || r.nextInt(3) > 0) g.p(u, 0, 0, ax ? l.pillar + "[axis=x]" : l.pillar); g.p(3, 0, 0, l.slab); g.p(-2, 0, 1, l.slab); g.p(-3, 0, 1, l.stairs + "[facing=north]"); g.p(0, 0, -1, l.slab); if (r.nextBoolean()) g.p(1, 0, 1, "skull_pile[facing=south]"); }
			case "table" -> { for (int u = -2; u <= 2; u++) { g.p(u, 0, 0, Math.abs(u) == 2 ? l.wood + "_fence" : l.wood + "_slab[type=top]"); if (Math.abs(u) == 2) g.p(u, 1, 0, l.wood + "_slab"); if (Math.abs(u) < 2) for (int v = -1; v <= 1; v += 2) if (r.nextInt(5) > 0) g.p(u, 0, v, l.wood + "_stairs[facing=" + (v > 0 ? "south" : "north") + "]"); } g.p(-1, 1, 0, candle); g.p(1, 1, 0, prop(r.nextBoolean() ? "book_pile" : "urn")); }
			case "shelves" -> { for (int u = -2; u <= 2; u++) for (int y = 0; y < 3; y++) g.p(u, y, 0, Math.abs(u) == 2 ? l.pillar : y == 1 && u == 0 ? M + "chiseled_bookshelf" : M + "bookshelf"); for (int u = -2; u <= 2; u++) g.p(u, 3, 0, Math.abs(u) == 2 ? candle : l.wood + "_slab"); }
			case "crates" -> { for (int u = -1; u <= 1; u++) for (int v = -1; v <= 1; v++) { if (u * v != 0 && r.nextInt(3) == 0) continue; g.p(u, 0, v, u == 0 && v == 0 || r.nextInt(3) == 0 ? M + "barrel[facing=up]" : prop(pick(l.goods, r))); } g.p(0, 1, 0, prop(pick(l.goods, r))); }
			case "fire" -> { for (int u = -1; u <= 1; u++) for (int v = -1; v <= 1; v++) if (u == 0 || v == 0) g.p(u, 0, v, u == 0 && v == 0 ? M + "campfire[lit=true]" : l.slab); for (int q = -1; q <= 1; q++) if (q != 0 || r.nextBoolean()) { g.p(-2, 0, q, l.wood + "_stairs[facing=west]"); g.p(q, 0, -2, l.wood + "_stairs[facing=north]"); } g.p(2, 0, 0, prop(pick(l.goods, r))); }
			case "pool", "pond_wild" -> { boolean wild = what.equals("pond_wild"); for (int u = -2; u <= 2; u++) for (int v = -2; v <= 2; v++) { boolean rim = Math.abs(u) == 2 || Math.abs(v) == 2, c = Math.abs(u) == 2 && Math.abs(v) == 2; if (rim) { if (wild) { if (!c) g.p(u, -1, v, M + "moss_block"); continue; } g.p(u, 0, v, c ? l.block : l.slab); if (c) g.p(u, 1, v, r.nextBoolean() ? candle : prop(l.light)); } else { g.p(u, -1, v, M + "water"); g.p(u, -2, v, u == 0 && v == 0 ? l.lamp : l.block); if ((u + v & 1) != 0 && r.nextInt(3) == 0) g.p(u, 0, v, M + "lily_pad"); } } }
			case "bed" -> { for (int u = -2; u <= 2; u++) for (int v = -1; v <= 1; v++) { boolean rim = Math.abs(u) == 2 || v != 0; g.p(u, 0, v, rim ? Math.abs(u) == 2 && v != 0 ? l.block : l.stairs + "[facing=" + (Math.abs(u) == 2 ? u > 0 ? "west" : "east" : v > 0 ? "north" : "south") + "]" : l.soil.equals("honey_rock") ? M + "honeycomb_block" : l.soil); if (!rim) g.p(u, 1, v, u == 0 ? M + "flowering_azalea" : pick(l.plants, r)); } for (int q = -2; q <= 2; q += 4) g.p(q, 1, r.nextBoolean() ? 1 : -1, candle); }
			case "rug" -> { for (int u = -2; u <= 2; u++) for (int v = -1; v <= 1; v++) g.p(u, 0, v, Math.abs(u) == 2 && v != 0 ? prop(l.light) : Math.abs(u) == 2 || v != 0 ? cloth : M + "white_carpet"); g.p(0, 0, 0, prop(idol)); }
			case "arch" -> { for (int u = -2; u <= 2; u += 4) { for (int y = 0; y < 4; y++) g.p(u, y, 0, y == 0 ? l.block : y == 2 ? l.lamp : l.pillar); g.p(u, 5, 0, l.slab); } for (int u = -2; u <= 2; u++) g.p(u, 4, 0, l.block); g.p(-1, 3, 0, l.stairs + "[facing=west,half=top]"); g.p(1, 3, 0, l.stairs + "[facing=east,half=top]"); g.p(0, 5, 0, l.wall); g.p(0, 3, 0, M + "chain"); g.p(0, 2, 0, M + "lantern[hanging=true]"); }
			case "cage" -> { for (int u = -1; u <= 1; u++) for (int v = -1; v <= 1; v++) { boolean c = u * v != 0; for (int y = 0; y < 3; y++) g.p(u, y, v, c ? y == 0 ? l.block : l.wall : u == 0 && v == 0 ? y == 0 ? "?cache" : AIR : M + "iron_bars"); g.p(u, 3, v, u == 0 && v == 0 ? l.lamp : c ? l.block : l.slab); } g.p(0, 4, 0, l.slab); }
			case "hearth" -> { for (int u = -1; u <= 1; u++) for (int v = -1; v <= 1; v++) for (int y = 0; y < 3; y++) { boolean c = u * v != 0, m = u == 0 && v == 0; if (y == 2) g.p(u, y, v, m ? l.block : c ? l.slab : l.stairs + "[facing=" + side(u, v) + "]"); else g.p(u, y, v, m ? M + "magma_block" : c ? l.block : y == 0 ? l.block : M + "iron_bars"); } g.p(0, 3, 0, l.pillar); g.p(0, 4, 0, l.pillar); g.p(0, 5, 0, l.slab); }
			case "racks" -> { for (int u = -2; u <= 2; u++) { g.p(u, 0, 0, l.block); g.p(u, 1, 0, Math.abs(u) == 2 ? l.wall : l.block); g.p(u, 2, 0, u == 0 ? candle : Math.abs(u) == 2 ? l.slab : l.slab); if (Math.abs(u) <= 1) for (int v = -1; v <= 1; v += 2) if (u != 0 || r.nextBoolean()) g.p(u, 0, v, (u == 0 ? "old_crate" : "weapon_rack") + "[facing=" + (v > 0 ? "south" : "north") + "]"); } }
			case "eggs" -> { for (int u = -2; u <= 2; u++) for (int v = -2; v <= 2; v++) { double d = Math.hypot(u, v) + r.nextDouble() * .7; if (d < 1.2) { g.p(u, 0, v, "silk_block"); g.p(u, 1, v, d < .7 ? "silk_block" : "egg_clutch[facing=south]"); if (d < .7) g.p(u, 2, v, "egg_clutch[facing=south]"); } else if (d < 2.1) g.p(u, 0, v, r.nextInt(3) == 0 ? "silk_block" : "egg_clutch[facing=east]"); else if (d < 2.6) g.p(u, 0, v, M + "cobweb"); } }
			case "crystal" -> { int h = 3 + r.nextInt(2); for (int y = 0; y < h; y++) g.p(0, y, 0, y == 1 ? l.lamp : M + "amethyst_block"); g.p(0, h, 0, M + "amethyst_cluster[facing=up]"); for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) { if (r.nextInt(4) > 0) g.p(d[0], 0, d[1], M + "amethyst_block"); else { g.p(d[0], 0, d[1], "crystal_cluster_big[facing=south]"); continue; } g.p(d[0], 1, d[1], M + "large_amethyst_bud[facing=up]"); } }
			case "tomb" -> { for (int u = -2; u <= 2; u++) for (int v = -2; v <= 2; v++) { int e = Math.max(Math.abs(u), Math.abs(v)); boolean c = Math.abs(u) == 2 && Math.abs(v) == 2; g.p(u, 0, v, e < 2 ? l.block : c ? l.block : l.stairs + "[facing=" + side(u, v) + "]"); if (c) { g.p(u, 1, v, l.wall); g.p(u, 2, v, l.lamp); } } g.p(0, 1, 0, "sarcophagus[facing=south]"); g.p(-1, 1, -1, "tall_urn[facing=south]"); g.p(1, 1, -1, candle); }
			case "farm" -> { for (int u = -2; u <= 2; u++) for (int v = -2; v <= 2; v++) { boolean rim = Math.abs(u) == 2 || Math.abs(v) == 2; if (rim) { if (Math.abs(u) == 2 && Math.abs(v) == 2) g.p(u, 0, v, l.wall); else if (u != 0) g.p(u, 0, v, l.slab); } else { g.p(u, -1, v, l.soil); if (u != 0) g.p(u, 0, v, r.nextInt(4) == 0 ? "mushroom_bed[facing=south]" : pick(l.plants, r)); } } }
			case "bones" -> { for (int u = -2; u <= 2; u += 2) { int h = u == 0 ? 3 : 2; for (int v = -1; v <= 1; v += 2) for (int y = 0; y < h; y++) g.p(u, y, v, M + "bone_block"); if (r.nextInt(3) > 0) g.p(u, h, 0, M + "bone_block[axis=z]"); g.p(u, h, -1, M + "bone_block[axis=z]"); if (r.nextBoolean()) g.p(u, h, 1, M + "bone_block[axis=z]"); } g.p(-1, 0, 0, "skull_pile[facing=south]"); }
			default -> throw new IllegalStateException(what);
		}
	}

	// ---- into a finished building
	private final Keep k; private final String shape; private final Look l; private final Random r; private final int[] b; private final int X, Z; private final java.util.BitSet walk = new java.util.BitSet(); private final List<int[]> keepOff = new ArrayList<>();
	static final java.util.Map<String, String> LOG = new java.util.concurrent.ConcurrentHashMap<>();
	final List<Object[]> caches = new ArrayList<>(); int groups, columns;
	private Stage(Keep k, String shape, int variant) { this.k = k; this.shape = shape; l = look(shape); r = new Random(shape.hashCode() * 31L + variant * 7919L); for (int i = 0; i < 5; i++) r.nextInt(); b = Keep.box(shape); X = 2 * b[0] + 1; Z = b[4] - b[3] + 1; }
	static List<Object[]> set(Keep k, String shape, int variant, Object[][] chests, int[][] folk) {
		Stage s = new Stage(k, shape, variant); if (s.l == null) return s.caches;
		for (Object[] c : chests) s.keepOff.add(new int[] {(int) c[0], (int) c[1], (int) c[2], 2}); for (int[] f : folk) s.keepOff.add(new int[] {f[0], f[1], f[2], f[3] == 3 ? 8 : 1});
		s.walk(Keep.door(shape)); s.relief(); s.floors(); LOG.put(shape + (Lair.is(shape) ? "" : "#" + variant), s.groups + " groups " + s.columns + " columns"); return s.caches;
	}
	private int id(int x, int y, int z) { return ((y - b[1]) * Z + z - b[3]) * X + x + b[0]; }
	private boolean in(int x, int y, int z) { return x >= -b[0] && x <= b[0] && y >= b[1] && y <= b[2] && z >= b[3] && z <= b[4]; }
	private boolean reached(int x, int y, int z) { return in(x, y, z) && walk.get(id(x, y, z)); }
	private String at(int x, int y, int z) { return k.at(x, y, z); }
	private boolean air(int x, int y, int z) { return AIR.equals(at(x, y, z)); }
	private boolean full(int x, int y, int z) { return Dress.full(at(x, y, z)); }
	/** What one can stand on. */
	private boolean ground(int x, int y, int z) { String s = at(x, y, z); return Dress.full(s) || s != null && !s.startsWith("?") && (s.contains("moss_block") || s.contains("grass_block") || s.endsWith("fern_turf") || s.endsWith("dirt") || s.endsWith("podzol")); }
	private static boolean step(String s) { return s != null && (s.contains("_slab") || s.contains("stairs") || s.contains("carpet")); }
	/** Everywhere one gets from the door on foot. */
	private void walk(int[] d) {
		ArrayDeque<int[]> q = new ArrayDeque<>(); q.add(new int[] {d[0], d[1], d[2] - 2});
		while (!q.isEmpty()) { int[] p = q.poll(); if (!in(p[0], p[1], p[2]) || walk.get(id(p[0], p[1], p[2]))) continue; walk.set(id(p[0], p[1], p[2]));
			for (int e = 0; e < 4; e++) for (int up = 1; up >= -2; up--) { int x = p[0] + new int[] {1, -1, 0, 0}[e], y = p[1] + up, z = p[2] + new int[] {0, 0, 1, -1}[e]; String here = at(x, y, z); if (here == null || !air(x, y + 1, z) || up == 1 && !air(p[0], p[1] + 2, p[2])) break; if (!here.equals(AIR) && !step(here)) { if (up < 1) break; continue; } if (step(here) || ground(x, y - 1, z)) { q.add(new int[] {x, y, z}); break; } } }
	}
	private boolean off(int x, int y, int z, int w) { for (int[] c : keepOff) if (Math.abs(y - c[1]) < 6 && Math.max(Math.abs(x - c[0]), Math.abs(z - c[2])) <= c[3] + w) return true; return false; }
	private static final int[][] SIDES = {{0, -1}, {0, 1}, {-1, 0}, {1, 0}}; private static final String[] NAME = {"north", "south", "west", "east"};

	/** Half columns every sixth step of a bare wall, a cornice where a wall meets its ceiling. */
	private void relief() {
		List<Object[]> put = new ArrayList<>(); int[] door = Keep.door(shape);
		for (int y = b[1] + 1; y < b[2] - 4; y++) for (int z = b[3] + 1; z < b[4]; z++) for (int x = -b[0] + 1; x < b[0]; x++) {
			if (!reached(x, y, z) || !air(x, y, z) || Math.hypot(x - door[0], z - door[2]) < 6) continue;
			for (int e = 0; e < 4; e++) { int dx = SIDES[e][0], dz = SIDES[e][1], t = dx != 0 ? z : x; if (!full(x + dx, y, z + dz)) continue;
				int h = 0; while (h < 16 && air(x, y + h, z) && full(x + dx, y + h, z + dz)) h++; if (h < 4) continue; boolean roof = full(x, y + h, z);
				if (roof && h < 16 && !off(x, y + h - 1, z, 0)) put.add(new Object[] {x, y + h - 1, z, l.stairs + "[facing=" + NAME[e] + ",half=top]"});
				if (Math.floorMod(t, 6) != 3 || h < 5 || !roof || off(x, y, z, 1)) continue;
				boolean ok = true; for (int q = -2; q <= 2 && ok; q++) for (int i = 0; i < 4 && ok; i++) ok = full(x + dx + (dx == 0 ? q : 0), y + i, z + dz + (dz == 0 ? q : 0)) && air(x + (dx == 0 ? q : 0), y + i, z + (dz == 0 ? q : 0)); for (int q = 1; q <= 4 && ok; q++) ok = air(x - dx * q, y, z - dz * q) && air(x - dx * q, y + 1, z - dz * q);
				if (!ok) continue; columns++; for (int i = 0; i < h; i++) put.add(new Object[] {x, y + i, z, i == 0 ? l.block : i == h - 1 ? l.block : i == 3 && h > 6 && Math.floorMod(t, 12) == 3 ? l.lamp : l.pillar}); break;
			}
		}
		for (Object[] p : put) k.s((int) p[0], (int) p[1], (int) p[2], (String) p[3]);
	}

	/** A free ring of two steps, a whole floor, and headroom. */
	private boolean fits(int x, int y, int z, int w, int d, int h, boolean dig, int m) {
		for (int u = -w - m; u <= w + m; u++) for (int v = -d - m; v <= d + m; v++) { boolean inside = Math.abs(u) <= w && Math.abs(v) <= d; if (!reached(x + u, y, z + v) || !ground(x + u, y - 1, z + v) || at(x + u, y - 1, z + v).contains("lamp") && dig && inside || inside && dig && !ground(x + u, y - 2, z + v)) return false; for (int i = 0; i < (inside ? h + 1 : 3); i++) if (!air(x + u, y + i, z + v)) return false; }
		return !off(x, y, z, Math.max(w, d) + 1);
	}
	private void floors() {
		java.util.Map<Integer, List<int[]>> level = new java.util.TreeMap<>();
		for (int y = b[1] + 1; y < b[2]; y++) for (int z = b[3]; z <= b[4]; z++) for (int x = 0; x <= b[0]; x++) { String s = at(x, y, z); if (s != null && s.contains("altar")) keepOff.add(new int[] {x, y, z, 7}); if (reached(x, y, z) && air(x, y, z) && ground(x, y - 1, z)) level.computeIfAbsent(y, q -> new ArrayList<>()).add(new int[] {x, z}); }
		int cages = 0;
		for (var f : level.entrySet()) { List<int[]> c = f.getValue(); if (c.size() < 24) continue; int y = f.getKey(), quota = Math.min(14, 1 + c.size() / 70), done = 0; java.util.Collections.shuffle(c, r); List<String> bag = new ArrayList<>();
			for (int m = 2; m > 0; m--) { bag.clear(); // small rooms take small things
			for (int[] p : c) { if (done >= quota) break; if (bag.isEmpty()) { if (m == 2) bag.addAll(List.of(l.groups)); else bag.addAll(List.of("dais", "crates", "rug", "crates")); java.util.Collections.shuffle(bag, r); }
				for (int i = 0; i < Math.min(4, bag.size()); i++) { String what = bag.get(i); if (what.equals("cage") && cages > 0) continue; int[] n = size(what); int dir = r.nextInt(4), w = (dir & 1) == 0 ? n[0] : n[1], d = (dir & 1) == 0 ? n[1] : n[0]; boolean dig = what.equals("pool") || what.equals("farm") || what.equals("pond_wild"); if (p[0] < w + m || !fits(p[0], y, p[1], w, d, n[2], dig, m)) continue;
					long seed = r.nextLong(); place(what, seed, dir, p[0], y, p[1], false); done++; if (what.equals("cage")) cages++; if (!what.equals("cage") && fits(-p[0], y, p[1], w, d, n[2], dig, m)) place(what, seed, dir, p[0], y, p[1], true); bag.remove(i); break; } } }
		}
	}
	private void place(String what, long seed, int dir, int x, int y, int z, boolean mirror) {
		groups++; build(what, l, new Random(seed), (u, q, v, s) -> { int a = switch (dir) { case 0 -> u; case 1 -> -v; case 2 -> -u; default -> v; }, c = switch (dir) { case 0 -> v; case 1 -> u; case 2 -> -v; default -> -u; }; int gx = mirror ? -x - a : x + a, gz = z + c;
			if (s.equals("?cache")) { caches.add(new Object[] {gx, y + q, gz, r.nextBoolean() ? "treasury" : "armory"}); s = AIR; } s = turn(s, dir); if (mirror) s = s.contains("=east") ? s.replace("=east", "=west") : s.replace("=west", "=east"); k.s(gx, y + q, gz, s); });
	}
	private static String turn(String s, int dir) {
		if (s.contains("facing=")) for (int i = 0; i < 4; i++) if (s.contains("facing=" + Keep.FACES[i])) { s = s.replace("facing=" + Keep.FACES[i], "facing=" + Keep.FACES[(i + dir) & 3]); break; }
		return (dir & 1) == 0 ? s : s.contains("axis=x") ? s.replace("axis=x", "axis=z") : s.replace("axis=z", "axis=x");
	}
}
