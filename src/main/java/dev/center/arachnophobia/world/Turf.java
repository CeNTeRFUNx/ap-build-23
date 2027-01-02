package dev.center.arachnophobia.world;

import java.util.Map;

import dev.center.arachnophobia.Arachnophobia;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;

/** The skin of our lands in the End and the Nether, whose ground the game does not let a mod paint: runs once per chunk, before anything grows. */
public class Turf extends Feature<DefaultFeatureConfig> {
	public Turf() { super(DefaultFeatureConfig.CODEC); }
	/** turf, loose ground in patches, stone. */
	private static final Map<String, String[]> SKIN = Map.ofEntries(Map.entry("husk_shores", new String[] {"husk_moss", "husk_sand", "husk_rock"}),
		Map.entry("nacre_reef", new String[] {"nacre_moss", "nacre_sand", "nacre_rock"}),
		Map.entry("void_orchard", new String[] {"umbral_moss", "umbral_soil", "umbral_rock"}),
		Map.entry("silent_molt", new String[] {"webbed_soil", "husk_sand", "webbed_silkstone"}),
		Map.entry("star_hive", new String[] {"comb_moss", "wax_soil", "honey_rock"}),
		Map.entry("pyre_hive", new String[] {"pyre_moss", "pyre_ash", "pyre_rock"}),
		Map.entry("gilded_hollow", new String[] {"minecraft:blackstone", "minecraft:gilded_blackstone", "minecraft:blackstone"}), Map.entry("ghost_fen", new String[] {"minecraft:soul_soil", "minecraft:soul_sand", "minecraft:soul_soil"}), Map.entry("glass_waste", new String[] {"minecraft:smooth_basalt", "minecraft:obsidian", "cinder_rock"}),
		Map.entry("brood_gardens", new String[] {"brood_moss", "brood_loam", "brood_rock"}),
		Map.entry("carrion_flats", new String[] {"bone_gravel", "ossuary_sand", "crumbling_bone"}),
		Map.entry("horsetail_marsh", new String[] {"minecraft:moss_block", "minecraft:mud", "minecraft:mud"}),
		Map.entry("tar_flats", new String[] {"minecraft:coarse_dirt", "minecraft:packed_mud", "tar_block"}),
		Map.entry("fungus_wood", new String[] {"minecraft:podzol", "minecraft:mycelium", "minecraft:rooted_dirt"}),
		Map.entry("bone_steppe", new String[] {"ossuary_sand", "bone_gravel", "minecraft:sand"}),
		Map.entry("fern_lowland", new String[] {"minecraft:grass_block", "minecraft:moss_block", "minecraft:mud"}));
	private static BlockState of(String n) { return Registries.BLOCK.get(n.contains(":") ? net.minecraft.util.Identifier.of(n) : Arachnophobia.id(n)).getDefaultState(); }
	private static double wave(int x, int z) { return Math.sin(x * .13 + Math.sin(z * .07) * 2) * Math.cos(z * .11 + Math.sin(x * .05) * 2) + .35 * Math.sin(x * .41 + z * .37); }

	@Override
	public boolean generate(FeatureContext<DefaultFeatureConfig> c) {
		StructureWorldAccess w = c.getWorld(); int x0 = c.getOrigin().getX() & ~15, z0 = c.getOrigin().getZ() & ~15; BlockPos.Mutable p = new BlockPos.Mutable(); boolean hell = w.toServerWorld().getRegistryKey() == net.minecraft.world.World.NETHER; int hi = hell ? 124 : 120, lo = hell ? 5 : 4; boolean any = false, earth = w.toServerWorld().getRegistryKey() == net.minecraft.world.World.OVERWORLD;
		for (int x = x0; x < x0 + 16; x++) for (int z = z0; z < z0 + 16; z++) {
			var key = w.getBiome(p.set(x, hell ? 60 : 64, z)).getKey().orElse(null); if (key == null || !key.getValue().getNamespace().equals(Arachnophobia.ID)) continue;
			String[] skin = SKIN.get(key.getValue().getPath()); if (skin == null) continue;
			double v = wave(x, z); BlockState top = of(v > .62 ? skin[1] : v < -.78 ? skin[2] : skin[0]), under = of(v > .62 ? skin[1] : skin[2]); int depth = 0; boolean open = true; any = true;
			if (earth) { // only the skin of the ground, and never under water
				int y = w.getTopY(net.minecraft.world.Heightmap.Type.OCEAN_FLOOR_WG, x, z) - 1; if (!w.getFluidState(p.set(x, y + 1, z)).isEmpty()) { if (skin[1].contains("mud")) w.setBlockState(p.set(x, y, z), of(skin[1]), Block.NOTIFY_LISTENERS); continue; }
				for (int k = 0; k < 4; k++) { BlockState s = w.getBlockState(p.set(x, y - k, z)); if (!s.isIn(BlockTags.DIRT) && !s.isIn(BlockTags.SAND)) break; boolean tar = v < -.78 && skin[2].equals("tar_block"); if (tar && v > -.9) break; w.setBlockState(p, k == 0 ? top : skin[0].contains("sand") ? of("minecraft:sand") : Blocks.DIRT.getDefaultState(), Block.NOTIFY_LISTENERS); }
				continue;
			}
			for (int y = hi; y >= lo; y--) {
				BlockState s = w.getBlockState(p.set(x, y, z)); boolean stone = s.isOf(Blocks.END_STONE) || hell && (s.isIn(BlockTags.BASE_STONE_NETHER) || s.isIn(BlockTags.NYLIUM) || s.isOf(Blocks.SOUL_SAND) || s.isOf(Blocks.SOUL_SOIL) || s.isOf(Blocks.GRAVEL) || s.isOf(Blocks.MAGMA_BLOCK));
				if (!stone) { open = s.isAir(); depth = 0; continue; }
				if (depth < 4 + (int) (v * 1.5)) { w.setBlockState(p, depth == 0 && open ? top : under, Block.NOTIFY_LISTENERS); }
				else if (hell && w.getBlockState(p.set(x, y - 1, z)).isAir()) w.setBlockState(p.set(x, y, z), under, Block.NOTIFY_LISTENERS); // ceilings
				depth++;
			}
		}
		return any;
	}
}
