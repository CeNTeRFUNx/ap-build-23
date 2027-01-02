package dev.center.arachnophobia.world;

import java.util.function.Predicate;

import dev.center.arachnophobia.Arachnophobia;
import dev.center.arachnophobia.Critter;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.BiomeTags;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeKeys;
import net.minecraft.world.gen.GenerationStep;

/** 3.0: where the great trees, the land in the sky and the rest of {@link Groves} grow, and who came to live with them. */
final class Greens {
	private Greens() { }
	private static void put(Predicate<BiomeSelectionContext> where, Groves.Type t, int chance) { BiomeModifications.addFeature(where, t.ordinal() >= Groves.Type.SKY_ISLE.ordinal() && t.ordinal() <= Groves.Type.BOULDERS.ordinal() ? GenerationStep.Feature.LOCAL_MODIFICATIONS : GenerationStep.Feature.VEGETAL_DECORATION, RegistryKey.of(RegistryKeys.PLACED_FEATURE, Arachnophobia.id(t.id() + "_" + chance))); }
	@SafeVarargs private static Predicate<BiomeSelectionContext> in(RegistryKey<Biome>... k) { return BiomeSelectors.includeByKey(k); }
	static void grow() {
		Predicate<BiomeSelectionContext> land = BiomeSelectors.foundInOverworld().and(c -> !c.hasTag(BiomeTags.IS_OCEAN) && !c.hasTag(BiomeTags.IS_RIVER) && !c.hasTag(BiomeTags.IS_BEACH)), wood = land.and(c -> c.hasTag(BiomeTags.IS_FOREST)), taiga = land.and(c -> c.hasTag(BiomeTags.IS_TAIGA)), jungle = land.and(c -> c.hasTag(BiomeTags.IS_JUNGLE)), dry = land.and(c -> c.hasTag(BiomeTags.IS_SAVANNA)), hill = land.and(c -> c.hasTag(BiomeTags.IS_MOUNTAIN) || c.hasTag(BiomeTags.IS_HILL)), bad = land.and(c -> c.hasTag(BiomeTags.IS_BADLANDS));
		put(in(BiomeKeys.OLD_GROWTH_PINE_TAIGA, BiomeKeys.OLD_GROWTH_SPRUCE_TAIGA), Groves.Type.SEQUOIA, 2); put(in(BiomeKeys.TAIGA, BiomeKeys.WINDSWEPT_FOREST), Groves.Type.SEQUOIA, 14); put(in(BiomeKeys.SNOWY_TAIGA, BiomeKeys.GROVE), Groves.Type.SNOW_PINE, 3); put(in(BiomeKeys.SNOWY_PLAINS, BiomeKeys.SNOWY_SLOPES), Groves.Type.SNOW_PINE, 14);
		put(dry, Groves.Type.BAOBAB, 7); put(dry, Groves.Type.UMBRELLA, 5); put(in(BiomeKeys.SWAMP, BiomeKeys.RIVER, BiomeKeys.MANGROVE_SWAMP), Groves.Type.WILLOW, 5); put(in(BiomeKeys.PLAINS, BiomeKeys.MEADOW), Groves.Type.WILLOW, 40); put(jungle, Groves.Type.GREAT_JUNGLE, 3); put(jungle, Groves.Type.BANYAN, 5);
		put(in(BiomeKeys.FOREST, BiomeKeys.WINDSWEPT_FOREST, BiomeKeys.DARK_FOREST), Groves.Type.MAPLE, 7); put(in(BiomeKeys.FLOWER_FOREST), Groves.Type.GREAT_CHERRY, 7); put(in(BiomeKeys.CHERRY_GROVE), Groves.Type.GREAT_CHERRY, 2); put(in(BiomeKeys.PLAINS, BiomeKeys.SUNFLOWER_PLAINS, BiomeKeys.MEADOW), Groves.Type.MAPLE, 40); put(in(BiomeKeys.BIRCH_FOREST, BiomeKeys.OLD_GROWTH_BIRCH_FOREST), Groves.Type.GREAT_BIRCH, 3);
		put(land, Groves.Type.SKY_ISLE, 150); put(hill.or(in(BiomeKeys.MEADOW, BiomeKeys.CHERRY_GROVE, BiomeKeys.SUNFLOWER_PLAINS, BiomeKeys.SAVANNA_PLATEAU)), Groves.Type.SKY_ISLE, 14);
		put(bad.or(in(BiomeKeys.DESERT, BiomeKeys.WINDSWEPT_SAVANNA, BiomeKeys.WINDSWEPT_HILLS, BiomeKeys.WINDSWEPT_GRAVELLY_HILLS, BiomeKeys.STONY_SHORE)), Groves.Type.ROCK_ARCH, 14); put(bad.or(in(BiomeKeys.DESERT, BiomeKeys.WINDSWEPT_HILLS, BiomeKeys.WINDSWEPT_GRAVELLY_HILLS, BiomeKeys.ICE_SPIKES)), Groves.Type.ROCK_SPIRE, 12);
		put(land, Groves.Type.BOULDERS, 7); put(wood.or(taiga), Groves.Type.FALLEN, 2); put(wood.or(taiga).or(in(BiomeKeys.PLAINS, BiomeKeys.MEADOW, BiomeKeys.SUNFLOWER_PLAINS)), Groves.Type.THICKET, 2); put(land.and(bad.or(in(BiomeKeys.DESERT)).negate()), Groves.Type.POND, 24);
		put(in(BiomeKeys.THE_END), Groves.Type.END_THORNS, 3); put(in(BiomeKeys.THE_END), Groves.Type.END_RIBS, 14); put(in(BiomeKeys.END_HIGHLANDS, BiomeKeys.END_MIDLANDS), Groves.Type.END_THORNS, 9); put(in(BiomeKeys.END_HIGHLANDS), Groves.Type.END_RIBS, 26);
		put(in(BiomeKeys.CRIMSON_FOREST, BiomeKeys.WARPED_FOREST), Groves.Type.HELL_TREE, 2); put(in(BiomeKeys.NETHER_WASTES), Groves.Type.HELL_TREE, 9); put(in(BiomeKeys.NETHER_WASTES, BiomeKeys.BASALT_DELTAS), Groves.Type.HELL_HORNS, 6); put(in(BiomeKeys.SOUL_SAND_VALLEY), Groves.Type.HELL_RIBS, 5); put(in(WorldGen.biome("gilded_hollow")), Groves.Type.HELL_GOLD, 2); put(in(WorldGen.biome("ghost_fen")), Groves.Type.HELL_GHOST, 2); put(in(WorldGen.biome("ghost_fen")), Groves.Type.HELL_RIBS, 9); put(in(WorldGen.biome("glass_waste")), Groves.Type.HELL_GLASS, 2); put(in(WorldGen.biome("glass_waste")), Groves.Type.HELL_HORNS, 7);
		BiomeModifications.addSpawn(BiomeSelectors.foundInTheNether(), SpawnGroup.MONSTER, Arachnophobia.CRITTERS.get(Critter.Species.IMP), 6, 2, 4); BiomeModifications.addSpawn(BiomeSelectors.foundInTheNether(), SpawnGroup.CREATURE, Arachnophobia.CRITTERS.get(Critter.Species.LAVA_WHALE), 30, 1, 1);
	}
}
