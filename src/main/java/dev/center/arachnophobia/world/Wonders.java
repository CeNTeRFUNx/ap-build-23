package dev.center.arachnophobia.world;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import dev.center.arachnophobia.Arachnophobia;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeavesBlock;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;

/** Puts the shapes of {@link Marvel} into the world, each made of the stuff of the land it stands in. */
public class Wonders extends Feature<DefaultFeatureConfig> {
	/** What has grown since the start and where; the tests ask. */
	public static final java.util.List<Object[]> SEEN = java.util.Collections.synchronizedList(new java.util.ArrayList<>());
	private final Marvel.Type type;
	public Wonders(Marvel.Type type) { super(DefaultFeatureConfig.CODEC); this.type = type; }

	private static Marvel.Stuff s(String soil, String rock, String rough, String moss, String log, String leaf, String lamp) { return new Marvel.Stuff(soil, rock, rough, moss, log, leaf, lamp, "minecraft:bone_block"); }
	private static final Marvel.Stuff EARTH = s("minecraft:rooted_dirt", "minecraft:mossy_cobblestone", "minecraft:coarse_dirt", "minecraft:moss_block", "minecraft:oak_wood", "minecraft:oak_leaves", "honey_lamp"), DARK = s("minecraft:rooted_dirt", "minecraft:mossy_cobblestone", "minecraft:podzol", "minecraft:moss_block", "minecraft:dark_oak_wood", "minecraft:dark_oak_leaves", "spore_lamp"),
		TAIGA = s("minecraft:podzol", "minecraft:mossy_cobblestone", "minecraft:coarse_dirt", "minecraft:moss_block", "minecraft:spruce_wood", "minecraft:spruce_leaves", "honey_lamp"), JUNGLE = s("minecraft:mud", "minecraft:mossy_cobblestone", "minecraft:rooted_dirt", "minecraft:moss_block", "minecraft:jungle_wood", "minecraft:jungle_leaves", "spore_lamp"),
		SWAMP = s("minecraft:mud", "minecraft:mossy_cobblestone", "minecraft:packed_mud", "minecraft:moss_block", "minecraft:mangrove_wood", "minecraft:mangrove_leaves", "mire_lamp"), SAND = s("minecraft:sandstone", "minecraft:smooth_sandstone", "minecraft:cut_sandstone", "minecraft:sandstone", "minecraft:acacia_wood", "minecraft:acacia_leaves", "honey_lamp"),
		MESA = s("minecraft:terracotta", "minecraft:red_sandstone", "minecraft:orange_terracotta", "minecraft:brown_terracotta", "minecraft:acacia_wood", "minecraft:acacia_leaves", "rust_lamp"), SAVANNA = s("minecraft:packed_mud", "minecraft:coarse_dirt", "minecraft:granite", "minecraft:rooted_dirt", "minecraft:acacia_wood", "minecraft:acacia_leaves", "honey_lamp"),
		SNOW = s("minecraft:packed_ice", "minecraft:stone", "minecraft:snow_block", "minecraft:snow_block", "minecraft:spruce_wood", "minecraft:spruce_leaves", "rime_lamp"), STONE = s("minecraft:stone", "minecraft:andesite", "minecraft:cobblestone", "minecraft:mossy_cobblestone", "minecraft:spruce_wood", "minecraft:spruce_leaves", "lunar_lamp"),
		BLOSSOM = s("minecraft:rooted_dirt", "minecraft:mossy_cobblestone", "minecraft:coarse_dirt", "minecraft:moss_block", "minecraft:cherry_wood", "minecraft:cherry_leaves", "pollen_lamp"), PALE = s("minecraft:pale_moss_block", "minecraft:tuff", "minecraft:rooted_dirt", "minecraft:pale_moss_block", "minecraft:pale_oak_wood", "minecraft:pale_oak_leaves", "grave_lamp"),
		CAPS = s("minecraft:mycelium", "minecraft:tuff", "minecraft:rooted_dirt", "minecraft:mycelium", "minecraft:mushroom_stem", "minecraft:red_mushroom_block", "spore_lamp"), SEA = s("minecraft:gravel", "minecraft:stone", "minecraft:tuff", "minecraft:moss_block", "minecraft:stripped_spruce_wood", "", "minecraft:sea_lantern"),
		HELL = s("minecraft:netherrack", "minecraft:blackstone", "minecraft:basalt", "minecraft:crimson_nylium", "minecraft:crimson_hyphae", "minecraft:nether_wart_block", "minecraft:shroomlight"), WARP = s("minecraft:netherrack", "minecraft:blackstone", "minecraft:basalt", "minecraft:warped_nylium", "minecraft:warped_hyphae", "minecraft:warped_wart_block", "minecraft:shroomlight"), SOUL = s("minecraft:soul_soil", "minecraft:basalt", "minecraft:soul_sand", "minecraft:soul_soil", "bonewood_log[axis=y]", "", "marrow_lamp"),
		END = s("minecraft:end_stone", "minecraft:obsidian", "minecraft:end_stone", "minecraft:purpur_block", "shardwood_log[axis=y]", "shardwood_leaves[persistent=true]", "prism_lamp");
	private static Marvel.Stuff own(String kin, String soil, String wood) { return s(soil, kin + "_rock", soil, kin + "_moss", wood + "_log[axis=y]", wood + "_leaves[persistent=true]", kin + "_lamp"); }
	private static final Map<String, Marvel.Stuff> OURS = Map.ofEntries(
		Map.entry("blade_sea", s("minecraft:rooted_dirt", "trilobite_stone", "minecraft:coarse_dirt", "fern_turf", "fernwood_log[axis=y]", "fernwood_leaves[persistent=true]", "honey_lamp")), Map.entry("anthill_steppe", own("formic", "formic_soil", "fernwood")), Map.entry("jade_grove", own("jade", "jade_gravel", "scaleswood")), Map.entry("scarlet_litter", own("scarlet", "scarlet_ash", "bloodwood")),
		Map.entry("serpent_dunes", own("serpent", "serpent_sand", "scaleswood")), Map.entry("pollen_meadow", own("pollen", "pollen_dust", "petalwood")), Map.entry("cap_forest", own("spore", "spore_loam", "gloamwood")), Map.entry("amber_bog", s("minecraft:packed_mud", "fossil_rock", "fossil_soil", "fern_turf", "fernwood_log[axis=y]", "fernwood_leaves[persistent=true]", "honey_lamp")),
		Map.entry("fern_lowland", s("minecraft:rooted_dirt", "minecraft:mossy_cobblestone", "minecraft:mud", "minecraft:moss_block", "fernwood_log[axis=y]", "fernwood_leaves[persistent=true]", "honey_lamp")), Map.entry("horsetail_marsh", s("minecraft:mud", "minecraft:mossy_cobblestone", "minecraft:packed_mud", "minecraft:moss_block", "fernwood_log[axis=y]", "fernwood_leaves[persistent=true]", "mire_lamp")), Map.entry("tar_flats", s("minecraft:packed_mud", "trilobite_stone", "minecraft:coarse_dirt", "minecraft:coarse_dirt", "fernwood_log[axis=y]", "fernwood_leaves[persistent=true]", "husk_lamp")),
		Map.entry("fungus_wood", s("minecraft:podzol", "minecraft:mossy_cobblestone", "minecraft:mycelium", "minecraft:moss_block", "minecraft:mushroom_stem", "minecraft:brown_mushroom_block", "spore_lamp")), Map.entry("bone_steppe", s("minecraft:sandstone", "fossil_rock", "fossil_cobble", "ossuary_sand", "bonewood_log[axis=y]", "bonewood_leaves[persistent=true]", "husk_lamp")), Map.entry("trilobite_reef", s("minecraft:gravel", "trilobite_stone", "minecraft:tuff", "minecraft:moss_block", "minecraft:tube_coral_block", "minecraft:brain_coral_block", "minecraft:sea_lantern")),
		Map.entry("webbed_forest", s("webbed_soil", "webbed_silkstone", "web_dirt", "web_grass", "gloamwood_log[axis=y]", "gloamwood_leaves[persistent=true]", "silk_lamp")), Map.entry("web_hollows", s("webbed_soil", "silkstone", "webbed_silkstone", "web_dirt", "gloamwood_log[axis=y]", "gloamwood_leaves[persistent=true]", "silk_lamp")), Map.entry("bone_fields", s("bone_gravel", "crumbling_bone", "ossuary_sand", "marrow_moss", "bonewood_log[axis=y]", "bonewood_leaves[persistent=true]", "marrow_lamp")),
		Map.entry("venom_marsh", s("mire_mud", "mire_rock", "mire_gravel", "mire_moss", "rotwood_log[axis=y]", "rotwood_leaves[persistent=true]", "mire_lamp")), Map.entry("crystal_depths", s("shard_sand", "geode_rock", "geode_cobble", "crystal_moss", "shardwood_log[axis=y]", "shardwood_leaves[persistent=true]", "prism_lamp")), Map.entry("ember_nest", s("charred_soil", "cinder_rock", "ember_gravel", "ember_moss", "emberwood_log[axis=y]", "emberwood_leaves[persistent=true]", "ember_lamp")), Map.entry("crystal_web", END),
		Map.entry("ash_barrens", s("ash_block", "cinder_rock", "smoulder_stone", "ash_grass", "emberwood_log[axis=y]", "emberwood_leaves[persistent=true]", "ember_lamp")), Map.entry("smoulder_canopy", s("charred_soil", "cinder_rock", "smoulder_stone", "ember_moss", "emberwood_log[axis=y]", "emberwood_leaves[persistent=true]", "ember_lamp")), Map.entry("blood_garden", s("blood_soil", "sang_rock", "cracked_sang_bricks", "blood_moss", "bloodwood_log[axis=y]", "bloodwood_leaves[persistent=true]", "blood_lamp")),
		Map.entry("rot_thicket", s("rot_loam", "mire_rock", "mire_mud", "mire_moss", "rotwood_log[axis=y]", "rotwood_leaves[persistent=true]", "mire_lamp")), Map.entry("shard_heath", s("shard_sand", "geode_rock", "geode_cobble", "shard_grass", "shardwood_log[axis=y]", "shardwood_leaves[persistent=true]", "prism_lamp")), Map.entry("frozen_silk", own("rime", "rime_sand", "frostwood")), Map.entry("amber_combs", s("wax_soil", "honey_rock", "wax_block", "comb_moss", "palewood_log[axis=y]", "palewood_leaves[persistent=true]", "honey_lamp")),
		Map.entry("sunken_graves", s("grave_soil", "tomb_rock", "grave_gravel", "grave_moss", "mournwood_log[axis=y]", "mournwood_leaves[persistent=true]", "grave_lamp")), Map.entry("moon_steppe", own("lunar", "lunar_dust", "palewood")), Map.entry("night_orchard", own("noct", "noct_soil", "nightwood")), Map.entry("husk_shores", s("husk_sand", "husk_rock", "cracked_husk_bricks", "husk_moss", "bonewood_log[axis=y]", "bonewood_leaves[persistent=true]", "husk_lamp")), Map.entry("nacre_reef", s("nacre_sand", "nacre_rock", "polished_nacre", "nacre_moss", "palewood_log[axis=y]", "petalwood_leaves[persistent=true]", "nacre_lamp")), Map.entry("void_orchard", s("umbral_soil", "umbral_rock", "cracked_umbral_bricks", "umbral_moss", "nightwood_log[axis=y]", "nightwood_leaves[persistent=true]", "umbral_lamp")), Map.entry("silent_molt", s("webbed_soil", "webbed_silkstone", "husk_rock", "husk_moss", "gloamwood_log[axis=y]", "gloamwood_leaves[persistent=true]", "silk_lamp")), Map.entry("star_hive", s("wax_soil", "honey_rock", "wax_block", "comb_moss", "palewood_log[axis=y]", "palewood_leaves[persistent=true]", "honey_lamp")),
		Map.entry("pyre_hive", s("pyre_ash", "pyre_rock", "smoulder_stone", "pyre_moss", "emberwood_log[axis=y]", "emberwood_leaves[persistent=true]", "pyre_lamp")), Map.entry("brood_gardens", s("brood_loam", "brood_rock", "brood_rock", "brood_moss", "bloodwood_log[axis=y]", "bloodwood_leaves[persistent=true]", "brood_lamp")), Map.entry("carrion_flats", s("ossuary_sand", "crumbling_bone", "bone_gravel", "pyre_ash", "bonewood_log[axis=y]", "", "marrow_lamp")),
		Map.entry("rust_canyons", own("rust", "rust_sand", "ironwood")), Map.entry("spore_lowlands", own("spore", "spore_loam", "gloamwood")));

	static Marvel.Stuff stuff(StructureWorldAccess w, BlockPos p) {
		RegistryKey<net.minecraft.world.biome.Biome> k = w.getBiome(p).getKey().orElse(null); if (k == null) return EARTH;
		String n = k.getValue().getPath(); if (k.getValue().getNamespace().equals(Arachnophobia.ID)) return OURS.getOrDefault(n, EARTH);
		if (n.contains("ocean")) return SEA; if (n.contains("badlands")) return MESA; if (n.equals("desert") || n.equals("beach")) return SAND; if (n.contains("savanna")) return SAVANNA; if (n.contains("snow") || n.contains("ice") || n.contains("frozen") || n.equals("grove") || n.equals("jagged_peaks")) return SNOW; if (n.contains("windswept") || n.contains("stony")) return STONE;
		if (n.contains("taiga")) return TAIGA; if (n.contains("jungle")) return JUNGLE; if (n.contains("swamp")) return SWAMP; if (n.contains("cherry") || n.equals("flower_forest")) return BLOSSOM; if (n.equals("pale_garden")) return PALE; if (n.equals("dark_forest")) return DARK; if (n.contains("mushroom")) return CAPS;
		if (n.equals("warped_forest")) return WARP; if (n.equals("soul_sand_valley")) return SOUL; if (n.equals("nether_wastes") || n.equals("crimson_forest") || n.equals("basalt_deltas")) return HELL; if (n.contains("end")) return END; return EARTH;
	}

	private static final Map<String, BlockState> CACHE = new ConcurrentHashMap<>();
	private static BlockState state(String n) {
		return CACHE.computeIfAbsent(n, q -> {
			int i = q.indexOf('['); String id = i < 0 ? q : q.substring(0, i); Block b = Registries.BLOCK.get(id.contains(":") ? Identifier.of(id) : Arachnophobia.id(id)); BlockState s = b.getDefaultState();
			if (s.contains(LeavesBlock.PERSISTENT)) s = s.with(LeavesBlock.PERSISTENT, true); if (s.isAir() && !id.endsWith("air")) System.err.println("[Arachnophobia] no block for a wonder: " + n);
			return s;
		});
	}

	/** Tall, middle and low growth of a land. */
	private static final Map<String, String> BLOOM = new java.util.HashMap<>();
	static {
		for (String q : ("blade_sea primeval_fern minecraft:fern minecraft:short_grass|anthill_steppe formic_sprout sand_grass sand_grass|jade_grove jade_reed mantis_orchid primeval_fern|scarlet_litter scarlet_whip serpent_tongue formic_sprout|serpent_dunes sand_grass serpent_tongue sand_grass|pollen_meadow moth_bell dawn_lily pollen_grass|cap_forest glow_sprouts spore_grass spore_grass|amber_bog horsetail primeval_fern cycad_bloom|"
			+ "webbed_forest night_fern gloom_grass gloom_grass|web_hollows web_fern gloom_grass gloom_grass|bone_fields bone_stalk grave_grass dry_grass|venom_marsh mire_grass bog_orchid mire_grass|crystal_depths crystal_roots shard_grass shard_grass|crystal_web prism_orchid shard_grass shard_grass|ash_barrens coal_fern dry_grass ember_bloom|smoulder_canopy fire_lily coal_fern ember_bloom|blood_garden blood_rose blood_grass blood_grass|rot_thicket grave_fern mire_grass mire_grass|shard_heath prism_orchid shard_grass shard_grass|frozen_silk ice_bell frost_grass frost_fern|"
			+ "amber_combs wax_flower honey_grass honey_grass|sunken_graves mourning_lily grave_grass grave_fern|moon_steppe moon_bells lunar_grass moon_daisy|night_orchard night_allium night_grass night_grass|rust_canyons rust_poppy rust_grass rust_grass|spore_lowlands spore_cup spore_grass spore_grass|husk_shores husk_reed husk_bloom husk_bloom|nacre_reef nacre_fan nacre_bud nacre_bud|void_orchard star_bud umbral_grass umbral_grass|silent_molt husk_reed umbral_grass husk_bloom|star_hive star_tulip honey_grass honey_grass|pyre_hive pyre_thorn pyre_bud pyre_bud|brood_gardens brood_sprout brood_sprout brood_pod|carrion_flats bone_stalk grave_grass grave_grass|"
			+ "forest minecraft:lily_of_the_valley minecraft:fern minecraft:short_grass|birch_forest minecraft:lily_of_the_valley minecraft:dandelion minecraft:short_grass|dark_forest minecraft:fern minecraft:brown_mushroom minecraft:short_grass|flower_forest minecraft:allium minecraft:azure_bluet minecraft:pink_tulip|cherry_grove minecraft:pink_tulip minecraft:pink_petals minecraft:pink_petals|taiga primeval_fern minecraft:fern minecraft:fern|jungle primeval_fern minecraft:fern minecraft:azalea|swamp minecraft:blue_orchid minecraft:fern minecraft:short_grass|desert minecraft:dead_bush sand_grass sand_grass|badlands minecraft:dead_bush sand_grass sand_grass|savanna sand_grass minecraft:short_grass minecraft:short_grass|snowy_plains frost_fern frost_grass frost_grass|meadow minecraft:cornflower minecraft:oxeye_daisy minecraft:short_grass|pale_garden minecraft:closed_eyeblossom minecraft:pale_moss_carpet minecraft:short_grass").split("\\|")) { int i = q.indexOf(' '); BLOOM.put(q.substring(0, i), q.substring(i + 1)); }
	}
	private static String[] bloom(StructureWorldAccess w, BlockPos p) {
		String n = w.getBiome(p).getKey().map(k -> k.getValue().getPath()).orElse("plains"), v = BLOOM.get(n);
		if (v == null) for (String k : new String[] {"birch_forest", "taiga", "jungle", "swamp", "badlands", "savanna", "snowy", "forest"}) if (n.contains(k)) { v = BLOOM.get(k.equals("snowy") ? "snowy_plains" : k); break; }
		return (v == null ? "minecraft:cornflower minecraft:oxeye_daisy minecraft:short_grass" : v).split(" ");
	}
	private static boolean plant(StructureWorldAccess w, BlockPos p, String n) { BlockState s = state(n); if (!w.isAir(p) && !(w.getBlockState(p).isReplaceable() && w.getFluidState(p).isEmpty()) || !s.canPlaceAt(w, p)) return false; w.setBlockState(p, s, Block.NOTIFY_LISTENERS); return true; }
	private static int ground(StructureWorldAccess w, int x, int z) { return w.getTopY(net.minecraft.world.Heightmap.Type.OCEAN_FLOOR_WG, x, z); }
	private boolean reserved(StructureWorldAccess w, BlockPos o) { for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) for (var e : w.getChunk((o.getX() >> 4) + x, (o.getZ() >> 4) + z, ChunkStatus.STRUCTURE_REFERENCES).getStructureReferences().entrySet()) if (!e.getValue().isEmpty() && e.getKey().getFeatureGenerationStep() != GenerationStep.Feature.UNDERGROUND_STRUCTURES) return true; return false; }
	/** A meadow of few kinds that thins out towards its edge, or a stand of trees: both follow the ground. */
	private boolean spread(StructureWorldAccess w, Random r, BlockPos o) {
		String[] b = bloom(w, o); int done = 0;
		if (type == Marvel.Type.DRIFT) {
			double a = r.nextDouble() * 6.28, lx = 7 + r.nextDouble() * 6, lz = 4 + r.nextDouble() * 4;
			for (int x = -13; x <= 13; x++) for (int z = -13; z <= 13; z++) { double u = (x * Math.cos(a) + z * Math.sin(a)) / lx, v = (z * Math.cos(a) - x * Math.sin(a) + 2.4 * Math.sin(u * 3)) / lz, d = u * u + v * v; if (d > 1.25 || r.nextDouble() > .92 - d * .62) continue; BlockPos p = new BlockPos(o.getX() + x, ground(w, o.getX() + x, o.getZ() + z), o.getZ() + z); if (Math.abs(p.getY() - o.getY()) < 7 && plant(w, p, d < .30 ? b[0] : d < .75 ? r.nextInt(4) == 0 ? b[0] : b[1] : b[2])) done++; }
			return done > 0;
		}
		if (reserved(w, o)) return false; Marvel.Stuff stuff = stuff(w, o); if (stuff.leaf().isEmpty()) return false; double a = r.nextDouble() * 6.28; int n = 3 + r.nextInt(3);
		for (int i = 0; i < n; i++) { double g = a + i * 6.28 / n, d = i == 0 ? 0 : 5.5 + r.nextDouble() * 3; int x = o.getX() + (int) Math.round(Math.cos(g) * d), z = o.getZ() + (int) Math.round(Math.sin(g) * d); BlockPos p = new BlockPos(x, ground(w, x, z), z); BlockState u = w.getBlockState(p.down()); if (Math.abs(p.getY() - o.getY()) > 6 || !w.getFluidState(p).isEmpty() || !u.isSolidBlock(w, p.down()) || u.isIn(BlockTags.LOGS) || u.isIn(BlockTags.LEAVES)) continue; draw(w, r, p, Marvel.Type.YOUNG, stuff, false); done++; }
		return done > 0;
	}

	private static int[] draw(StructureWorldAccess w, Random r, BlockPos o, Marvel.Type t, Marvel.Stuff stuff, boolean wet) { return draw(w, r, o, t, stuff, wet, r.nextInt(4)); }
	private static int[] draw(StructureWorldAccess w, Random r, BlockPos o, Marvel.Type t, Marvel.Stuff stuff, boolean wet, int turn) {
		String[] bloom = bloom(w, o); BlockPos.Mutable m = new BlockPos.Mutable();
		String wood = "stripped_" + stuff.log().replace("minecraft:", ""); String bare = stuff.log().startsWith("minecraft:stripped") ? stuff.log() : stuff.log().startsWith("minecraft:mushroom") ? stuff.log() : (stuff.log().startsWith("minecraft:") ? "minecraft:" : "") + wood;
		return Marvel.draw(t, new java.util.Random(r.nextLong()), stuff, (x, y, z, name, firm) -> {
			for (int k = 0; k < turn; k++) { int q = x; x = -z; z = q; }
			m.set(o.getX() + x, o.getY() + y, o.getZ() + z); if (name.startsWith("flora:")) { plant(w, m.toImmutable(), bloom[name.charAt(6) - '0']); return; } BlockState was = w.getBlockState(m); if (was.isOf(Blocks.BEDROCK) || was.hasBlockEntity()) return;
			boolean air = name.startsWith("air"); BlockState now = air ? wet ? Blocks.WATER.getDefaultState() : Blocks.AIR.getDefaultState() : state(name.equals("stripped") ? bare : name);
			if (firm || was.isAir() || was.isReplaceable() || was.isIn(BlockTags.LEAVES)) { if (!air && name.equals("minecraft:cobweb") && wet) return; w.setBlockState(m, now, Block.NOTIFY_LISTENERS); }
		});
	}

	@Override
	public boolean generate(FeatureContext<DefaultFeatureConfig> c) {
		StructureWorldAccess w = c.getWorld(); Random r = c.getRandom(); BlockPos o = c.getOrigin(); BlockState under = w.getBlockState(o.down());
		if (type == Marvel.Type.GROVE || type == Marvel.Type.DRIFT) return under.isSolidBlock(w, o.down()) && spread(w, r, o);
		boolean wet = w.getFluidState(o).isIn(FluidTags.WATER);
		if (!w.isAir(o) && !w.getBlockState(o).isReplaceable() || w.getFluidState(o).isIn(FluidTags.LAVA) || !under.isSolidBlock(w, o.down()) || under.isIn(BlockTags.LEAVES) || under.isIn(BlockTags.LOGS) || under.isIn(BlockTags.ICE)) return false;
		for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) for (var e : w.getChunk((o.getX() >> 4) + x, (o.getZ() >> 4) + z, ChunkStatus.STRUCTURE_REFERENCES).getStructureReferences().entrySet()) if (!e.getValue().isEmpty() && e.getKey().getFeatureGenerationStep() != GenerationStep.Feature.UNDERGROUND_STRUCTURES) return false;
		// level enough to stand on: a thing this wide must not hang over a cliff
		BlockPos.Mutable m = new BlockPos.Mutable(); int bad = 0;
		for (int i = 0; i < 8; i++) { double g = i * .7854; int x = o.getX() + (int) Math.round(Math.cos(g) * 7), z = o.getZ() + (int) Math.round(Math.sin(g) * 7); boolean ok = false; for (int y = 2; y >= -4 && !ok; y--) ok = w.getBlockState(m.set(x, o.getY() + y, z)).isReplaceable() && !w.getBlockState(m.set(x, o.getY() + y - 1, z)).isReplaceable(); if (!ok) bad++; }
		if (bad > 1) return false;
		int crowd = 0; for (int i = 0; i < 24; i++) { double g = i * .2618, far = i % 2 == 0 ? 7 : 12; BlockState b = w.getBlockState(m.set(o.getX() + (int) Math.round(Math.cos(g) * far), o.getY() + 4 + i % 3 * 2, o.getZ() + (int) Math.round(Math.sin(g) * far))); if (!b.isAir() && b.getFluidState().isEmpty() && !b.isReplaceable()) crowd++; }
		if (crowd > 3) return false; // another one stands here already
		Marvel.Stuff stuff = stuff(w, o); int turn = r.nextInt(4); int[] chest = draw(w, r, o, type, stuff, wet, turn);
		if (chest != null && !wet && r.nextInt(3) != 0) { int x = chest[0], z = chest[2]; for (int k = 0; k < turn; k++) { int q = x; x = -z; z = q; } BlockPos p = o.add(x, chest[1], z); if (w.getBlockState(p).isReplaceable()) dev.center.arachnophobia.Ware.chest(w, new BlockBox(p), r, p, RegistryKey.of(RegistryKeys.LOOT_TABLE, Arachnophobia.id("chests/" + new String[] {"nest", "larder", "mine", "crypt"}[r.nextInt(4)])), "web"); }
		if (SEEN.size() < 5000) SEEN.add(new Object[] {type, o.toImmutable(), w.toServerWorld().getRegistryKey()});
		return true;
	}
}
