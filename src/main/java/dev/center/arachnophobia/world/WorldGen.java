package dev.center.arachnophobia.world;

import java.util.function.Predicate;

import dev.center.arachnophobia.Arachnophobia;
import dev.center.arachnophobia.Critter;
import dev.center.arachnophobia.Kind;
import dev.center.arachnophobia.SpiderMob;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.biome.v1.NetherBiomes;
import net.fabricmc.fabric.api.biome.v1.TheEndBiomes;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.SpawnLocationTypes;
import net.minecraft.entity.SpawnRestriction;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.BiomeTags;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.structure.StructurePieceType;
import net.minecraft.world.Difficulty;
import net.minecraft.world.Heightmap;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeKeys;
import net.minecraft.world.biome.source.util.MultiNoiseUtil;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.structure.StructureType;

public final class WorldGen {
	private WorldGen() { }

	public static RegistryKey<Biome> biome(String name) { return RegistryKey.of(RegistryKeys.BIOME, Arachnophobia.id(name)); }
	/** The ordinary world as it was long ago. */
	public static final RegistryKey<Biome> FERNS = biome("fern_lowland"), MARSH = biome("horsetail_marsh"), TAR = biome("tar_flats"), FUNGUS = biome("fungus_wood"), BONES = biome("bone_steppe"), REEF = biome("trilobite_reef");
	public static final RegistryKey<Biome> WEBBED_FOREST = biome("webbed_forest"), SILK_CAVES = biome("silk_caves"), EMBER_NEST = biome("ember_nest"), CRYSTAL_WEB = biome("crystal_web");

	public static StructureType<LairStructure> LAIR;
	public static StructurePieceType LAIR_PIECE, LANDMARK_PIECE, COLOSSUS_PIECE;
	public static StructureType<Landmark> LANDMARK;
	public static StructureType<Colossus> COLOSSUS;

	public static void register() {
		LAIR = Registry.register(Registries.STRUCTURE_TYPE, Arachnophobia.id("lair"), () -> LairStructure.CODEC);
		LAIR_PIECE = Registry.register(Registries.STRUCTURE_PIECE, Arachnophobia.id("lair"), LairPiece::new);
		LANDMARK = Registry.register(Registries.STRUCTURE_TYPE, Arachnophobia.id("landmark"), () -> Landmark.CODEC);
		LANDMARK_PIECE = Registry.register(Registries.STRUCTURE_PIECE, Arachnophobia.id("landmark"), Landmark.Piece::new);
		COLOSSUS = Registry.register(Registries.STRUCTURE_TYPE, Arachnophobia.id("colossus"), () -> Colossus.CODEC);
		COLOSSUS_PIECE = Registry.register(Registries.STRUCTURE_PIECE, Arachnophobia.id("colossus"), Colossus.Piece::new);
		for (Giants.Type t : Giants.Type.values()) Registry.register(Registries.FEATURE, Arachnophobia.id("giant_" + t.name().toLowerCase(java.util.Locale.ROOT)), (Feature<DefaultFeatureConfig>) new Giants(t));
		Registry.register(Registries.FEATURE, Arachnophobia.id("warren"), (Feature<DefaultFeatureConfig>) new Warren()); Registry.register(Registries.FEATURE, Arachnophobia.id("turf"), (Feature<DefaultFeatureConfig>) new Turf());
		for (Marvel.Type t : Marvel.Type.values()) Registry.register(Registries.FEATURE, Arachnophobia.id("marvel_" + t.name().toLowerCase(java.util.Locale.ROOT)), (Feature<DefaultFeatureConfig>) new Wonders(t));
		for (Decor.Type t : Decor.Type.values()) Registry.register(Registries.FEATURE, Arachnophobia.id(t.name().toLowerCase(java.util.Locale.ROOT)), (Feature<DefaultFeatureConfig>) new Decor(t));

		for (Kind k : Kind.values()) {
			EntityType<SpiderMob> type = Arachnophobia.TYPES.get(k);
			if (k.habitat == Kind.Habitat.WATER) SpawnRestriction.register(type, SpawnLocationTypes.IN_WATER, Heightmap.Type.OCEAN_FLOOR_WG, (t, world, reason, pos, random) -> world.getDifficulty() != Difficulty.PEACEFUL && pos.getY() < 58 && world.getFluidState(pos).isIn(FluidTags.WATER));
			else SpawnRestriction.register(type, SpawnLocationTypes.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, HostileEntity::canSpawnInDark);
		}

		// striders are put on the water, swimmers and walkers of the bottom into it, everybody else on the ground
		net.minecraft.entity.SpawnLocation onWater = (world, pos, type) -> type != null && world.getWorldBorder().contains(pos) && world.getFluidState(pos.down()).isIn(FluidTags.WATER) && world.getBlockState(pos).isAir();
		for (Critter.Species sp : Critter.Species.values()) {
			boolean skate = sp.is(dev.center.arachnophobia.Traits.Habit.SKATE), swim = sp.is(dev.center.arachnophobia.Traits.Habit.SWIM) || sp.is(dev.center.arachnophobia.Traits.Habit.BOTTOM), deep = sp.is(dev.center.arachnophobia.Traits.Habit.DEEP);
			if (skate) SpawnRestriction.register(Arachnophobia.CRITTERS.get(sp), onWater, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, (t, world, reason, pos, random) -> !sp.hostile || world.getDifficulty() != Difficulty.PEACEFUL);
			else if (swim) SpawnRestriction.register(Arachnophobia.CRITTERS.get(sp), SpawnLocationTypes.IN_WATER, Heightmap.Type.OCEAN_FLOOR, (t, world, reason, pos, random) -> !sp.hostile || world.getDifficulty() != Difficulty.PEACEFUL);
			else SpawnRestriction.register(Arachnophobia.CRITTERS.get(sp), SpawnLocationTypes.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
				(t, world, reason, pos, random) -> !(deep && reason == net.minecraft.entity.SpawnReason.NATURAL && world.isSkyVisible(pos)) && (!sp.hostile || world.getDifficulty() != Difficulty.PEACEFUL && (sp.mini ? world.getEntitiesByClass(dev.center.arachnophobia.Critter.class, new net.minecraft.util.math.Box(pos).expand(96, 48, 96), c -> c.species.mini).isEmpty() : world.getLightLevel(pos) < 9)));
		}

		NetherBiomes.addNetherBiome(EMBER_NEST, MultiNoiseUtil.createNoiseHypercube(.35f, .35f, 0, 0, 0, 0, .1f));
		NetherBiomes.addNetherBiome(biome("pyre_hive"), MultiNoiseUtil.createNoiseHypercube(.62f, -.30f, 0, 0, 0, 0, .05f)); NetherBiomes.addNetherBiome(biome("brood_gardens"), MultiNoiseUtil.createNoiseHypercube(-.42f, .50f, 0, 0, 0, 0, .05f)); NetherBiomes.addNetherBiome(biome("carrion_flats"), MultiNoiseUtil.createNoiseHypercube(-.12f, -.62f, 0, 0, 0, 0, .05f));
		TheEndBiomes.addHighlandsBiome(CRYSTAL_WEB, 1.1); TheEndBiomes.addMidlandsBiome(CRYSTAL_WEB, CRYSTAL_WEB, 2);
		for (String b : new String[] {"husk_shores", "nacre_reef", "void_orchard", "silent_molt", "star_hive"}) { RegistryKey<Biome> k = biome(b); TheEndBiomes.addHighlandsBiome(k, .8); TheEndBiomes.addMidlandsBiome(k, k, 3); TheEndBiomes.addBarrensBiome(k, k, 3); }

		net.fabricmc.fabric.api.biome.v1.BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), net.minecraft.world.gen.GenerationStep.Feature.UNDERGROUND_DECORATION, RegistryKey.of(net.minecraft.registry.RegistryKeys.PLACED_FEATURE, Arachnophobia.id("den")));
		net.fabricmc.fabric.api.biome.v1.BiomeModifications.addFeature(BiomeSelectors.foundInOverworld().or(BiomeSelectors.includeByKey(biome("web_hollows"), biome("venom_marsh"))), net.minecraft.world.gen.GenerationStep.Feature.UNDERGROUND_DECORATION, RegistryKey.of(net.minecraft.registry.RegistryKeys.PLACED_FEATURE, Arachnophobia.id("rot_heart")));
		critter(BiomeSelectors.tag(BiomeTags.IS_FOREST), dev.center.arachnophobia.Critter.Species.THORNBOAR, 5, 1, 3); critter(BiomeSelectors.includeByKey(BiomeKeys.SWAMP, BiomeKeys.MANGROVE_SWAMP), dev.center.arachnophobia.Critter.Species.HOODSNAKE, 16, 1, 2);
		critter(BiomeSelectors.includeByKey(BiomeKeys.SWAMP, BiomeKeys.SAVANNA), dev.center.arachnophobia.Critter.Species.SPINEBILL, 6, 1, 2); critter(BiomeSelectors.tag(BiomeTags.IS_BEACH), dev.center.arachnophobia.Critter.Species.SKULLCRAB, 8, 1, 2);
		critter(BiomeSelectors.foundInOverworld(), dev.center.arachnophobia.Critter.Species.GNAWER, 6, 2, 4); critter(BiomeSelectors.foundInTheNether(), dev.center.arachnophobia.Critter.Species.EMBERLING, 10, 1, 3); critter(BiomeSelectors.includeByKey(BiomeKeys.LUSH_CAVES), dev.center.arachnophobia.Critter.Species.GLOWSNAIL, 8, 1, 2);
		critter(BiomeSelectors.tag(BiomeTags.IS_FOREST), dev.center.arachnophobia.Critter.Species.FACELESS, 1, 1, 1);
		critter(BiomeSelectors.tag(BiomeTags.IS_FOREST), dev.center.arachnophobia.Critter.Species.OWLCAT, 3, 1, 2);
		critter(BiomeSelectors.tag(BiomeTags.IS_FOREST), dev.center.arachnophobia.Critter.Species.TREELING, 3, 1, 2);
		critter(BiomeSelectors.tag(BiomeTags.IS_FOREST), dev.center.arachnophobia.Critter.Species.TOOTHBEAST, 3, 1, 2);
		critter(BiomeSelectors.foundInOverworld(), dev.center.arachnophobia.Critter.Species.HEADCRAWLER, 4, 1, 2);
		critter(BiomeSelectors.foundInOverworld(), dev.center.arachnophobia.Critter.Species.LONGNECK, 2, 1, 1);
		critter(BiomeSelectors.foundInOverworld(), dev.center.arachnophobia.Critter.Species.INVERT, 3, 1, 1);
		critter(BiomeSelectors.foundInOverworld(), dev.center.arachnophobia.Critter.Species.CULTIST, 2, 2, 3);
		critter(BiomeSelectors.foundInOverworld(), dev.center.arachnophobia.Critter.Species.RATKING, 1, 1, 1);
		critter(BiomeSelectors.includeByKey(BiomeKeys.JUNGLE, BiomeKeys.SPARSE_JUNGLE, BiomeKeys.BAMBOO_JUNGLE), dev.center.arachnophobia.Critter.Species.PANTHER, 4, 1, 1);
		critter(BiomeSelectors.includeByKey(BiomeKeys.JUNGLE, BiomeKeys.SPARSE_JUNGLE, BiomeKeys.BAMBOO_JUNGLE), dev.center.arachnophobia.Critter.Species.DRAGONFLY, 4, 1, 2);
		critter(BiomeSelectors.includeByKey(BiomeKeys.JUNGLE, BiomeKeys.SPARSE_JUNGLE, BiomeKeys.BAMBOO_JUNGLE), dev.center.arachnophobia.Critter.Species.GECKO, 4, 1, 2);
		critter(BiomeSelectors.includeByKey(BiomeKeys.JUNGLE, BiomeKeys.SPARSE_JUNGLE, BiomeKeys.BAMBOO_JUNGLE), dev.center.arachnophobia.Critter.Species.THORNLING, 10, 1, 3);
		critter(BiomeSelectors.includeByKey(BiomeKeys.SNOWY_PLAINS, BiomeKeys.ICE_SPIKES, BiomeKeys.SNOWY_TAIGA, BiomeKeys.FROZEN_PEAKS), dev.center.arachnophobia.Critter.Species.FROSTWIGHT, 22, 1, 2);
		critter(BiomeSelectors.includeByKey(BiomeKeys.SNOWY_PLAINS, BiomeKeys.ICE_SPIKES, BiomeKeys.SNOWY_TAIGA, BiomeKeys.FROZEN_PEAKS), dev.center.arachnophobia.Critter.Species.MAMMOTH, 2, 1, 1);
		critter(BiomeSelectors.includeByKey(BiomeKeys.WINDSWEPT_HILLS, BiomeKeys.STONY_PEAKS, BiomeKeys.JAGGED_PEAKS, BiomeKeys.MEADOW), dev.center.arachnophobia.Critter.Species.GRIFFIN, 2, 1, 1);
		critter(BiomeSelectors.includeByKey(BiomeKeys.WINDSWEPT_HILLS, BiomeKeys.STONY_PEAKS, BiomeKeys.JAGGED_PEAKS, BiomeKeys.MEADOW), dev.center.arachnophobia.Critter.Species.HARPY, 6, 1, 2);
		critter(BiomeSelectors.includeByKey(BiomeKeys.SWAMP, BiomeKeys.MANGROVE_SWAMP), dev.center.arachnophobia.Critter.Species.MOSQUITO, 10, 1, 3);
		critter(BiomeSelectors.includeByKey(BiomeKeys.SWAMP, BiomeKeys.MANGROVE_SWAMP), dev.center.arachnophobia.Critter.Species.BLOATER, 8, 1, 1);
		critter(BiomeSelectors.includeByKey(BiomeKeys.SWAMP, BiomeKeys.MANGROVE_SWAMP), dev.center.arachnophobia.Critter.Species.BOGBARA, 8, 1, 3);
		critter(BiomeSelectors.includeByKey(BiomeKeys.SWAMP, BiomeKeys.MANGROVE_SWAMP), dev.center.arachnophobia.Critter.Species.LANTERNTOAD, 8, 1, 3);
		critter(BiomeSelectors.tag(BiomeTags.IS_BEACH), dev.center.arachnophobia.Critter.Species.SAILOR, 10, 1, 2);
		critter(BiomeSelectors.tag(BiomeTags.IS_BEACH), dev.center.arachnophobia.Critter.Species.STONECRAB, 6, 1, 2);
		critter(BiomeSelectors.foundInTheNether(), dev.center.arachnophobia.Critter.Species.HELLHOUND, 5, 1, 3);
		critter(BiomeSelectors.foundInTheNether(), dev.center.arachnophobia.Critter.Species.SOOTCAT, 3, 1, 1);
		critter(BiomeSelectors.includeByKey(BiomeKeys.BASALT_DELTAS), dev.center.arachnophobia.Critter.Species.LAVASLUG, 24, 1, 2);
		critter(BiomeSelectors.includeByKey(BiomeKeys.BASALT_DELTAS), dev.center.arachnophobia.Critter.Species.ASHKNIGHT, 5, 1, 1);
		critter(BiomeSelectors.includeByKey(BiomeKeys.BASALT_DELTAS), dev.center.arachnophobia.Critter.Species.EMBERDRAKE, 3, 1, 1);
		critter(BiomeSelectors.includeByKey(BiomeKeys.END_HIGHLANDS), dev.center.arachnophobia.Critter.Species.VOIDWORM, 3, 1, 1);
		critter(BiomeSelectors.includeByKey(BiomeKeys.END_HIGHLANDS), dev.center.arachnophobia.Critter.Species.KITEEEL, 4, 1, 2);
		critter(BiomeSelectors.includeByKey(BiomeKeys.DRIPSTONE_CAVES), dev.center.arachnophobia.Critter.Species.HANDBEAST, 10, 1, 1);
		critter(BiomeSelectors.includeByKey(BiomeKeys.DRIPSTONE_CAVES), dev.center.arachnophobia.Critter.Species.CANDLEHEAD, 8, 1, 1);
		critter(BiomeSelectors.tag(BiomeTags.IS_FOREST), dev.center.arachnophobia.Critter.Species.BLOOD_SPIDER, 7, 1, 1);
		critter(BiomeSelectors.tag(BiomeTags.IS_FOREST), dev.center.arachnophobia.Critter.Species.MOSS_SPIDER, 5, 1, 2);
		critter(BiomeSelectors.tag(BiomeTags.IS_FOREST), dev.center.arachnophobia.Critter.Species.WENDIGO, 1, 1, 1);
		critter(BiomeSelectors.tag(BiomeTags.IS_FOREST), dev.center.arachnophobia.Critter.Species.QUILLHARE, 5, 2, 3);
		critter(BiomeSelectors.tag(BiomeTags.IS_FOREST), dev.center.arachnophobia.Critter.Species.DIREWOLF, 2, 1, 3);
		critter(BiomeSelectors.tag(BiomeTags.IS_FOREST), dev.center.arachnophobia.Critter.Species.BLOODBAT, 4, 1, 3);
		critter(BiomeSelectors.includeByKey(BiomeKeys.PLAINS, BiomeKeys.SUNFLOWER_PLAINS, BiomeKeys.MEADOW), dev.center.arachnophobia.Critter.Species.SCARECROW, 3, 1, 1);
		critter(BiomeSelectors.includeByKey(BiomeKeys.PLAINS, BiomeKeys.SUNFLOWER_PLAINS, BiomeKeys.MEADOW), dev.center.arachnophobia.Critter.Species.STEED_SPIDER, 1, 1, 1);
		critter(BiomeSelectors.includeByKey(BiomeKeys.PLAINS, BiomeKeys.SUNFLOWER_PLAINS, BiomeKeys.MEADOW), dev.center.arachnophobia.Critter.Species.MOONMOTH, 1, 1, 1);
		critter(BiomeSelectors.foundInOverworld(), dev.center.arachnophobia.Critter.Species.DUST_SPIDER, 9, 3, 5);
		critter(BiomeSelectors.foundInOverworld(), dev.center.arachnophobia.Critter.Species.SHADOW_SPIDER, 4, 1, 1);
		critter(BiomeSelectors.foundInOverworld(), dev.center.arachnophobia.Critter.Species.GHOUL, 6, 1, 3);
		critter(BiomeSelectors.foundInOverworld(), dev.center.arachnophobia.Critter.Species.GILDED_SPIDER, 1, 1, 1);
		critter(BiomeSelectors.foundInOverworld(), dev.center.arachnophobia.Critter.Species.STORM_SPIDER, 2, 1, 1);
		critter(BiomeSelectors.includeByKey(BiomeKeys.DESERT, BiomeKeys.BADLANDS, BiomeKeys.ERODED_BADLANDS), dev.center.arachnophobia.Critter.Species.SAND_SPIDER, 28, 1, 2);
		critter(BiomeSelectors.includeByKey(BiomeKeys.DESERT, BiomeKeys.BADLANDS, BiomeKeys.ERODED_BADLANDS), dev.center.arachnophobia.Critter.Species.BONE_SPIDER, 10, 1, 2);
		critter(BiomeSelectors.includeByKey(BiomeKeys.SNOWY_PLAINS, BiomeKeys.ICE_SPIKES, BiomeKeys.SNOWY_TAIGA, BiomeKeys.GROVE, BiomeKeys.SNOWY_SLOPES, BiomeKeys.FROZEN_PEAKS), dev.center.arachnophobia.Critter.Species.FROST_SPIDER, 26, 1, 2);
		critter(BiomeSelectors.includeByKey(BiomeKeys.SNOWY_PLAINS, BiomeKeys.ICE_SPIKES, BiomeKeys.SNOWY_TAIGA, BiomeKeys.GROVE, BiomeKeys.SNOWY_SLOPES, BiomeKeys.FROZEN_PEAKS), dev.center.arachnophobia.Critter.Species.CRAGRAM, 4, 1, 2);
		critter(BiomeSelectors.includeByKey(BiomeKeys.SNOWY_PLAINS, BiomeKeys.ICE_SPIKES, BiomeKeys.SNOWY_TAIGA, BiomeKeys.GROVE, BiomeKeys.SNOWY_SLOPES, BiomeKeys.FROZEN_PEAKS), dev.center.arachnophobia.Critter.Species.DIREWOLF, 4, 2, 3);
		critter(BiomeSelectors.includeByKey(BiomeKeys.WINDSWEPT_HILLS, BiomeKeys.STONY_PEAKS, BiomeKeys.JAGGED_PEAKS), dev.center.arachnophobia.Critter.Species.CRAGRAM, 8, 1, 3);
		critter(BiomeSelectors.includeByKey(BiomeKeys.WINDSWEPT_HILLS, BiomeKeys.STONY_PEAKS, BiomeKeys.JAGGED_PEAKS), dev.center.arachnophobia.Critter.Species.GARGOYLE, 6, 1, 1);
		critter(BiomeSelectors.includeByKey(BiomeKeys.SWAMP, BiomeKeys.MANGROVE_SWAMP), dev.center.arachnophobia.Critter.Species.VENOM_SPIDER, 18, 1, 2);
		critter(BiomeSelectors.includeByKey(BiomeKeys.SWAMP, BiomeKeys.MANGROVE_SWAMP), dev.center.arachnophobia.Critter.Species.LEECH, 16, 1, 3);
		critter(BiomeSelectors.includeByKey(BiomeKeys.SWAMP, BiomeKeys.MANGROVE_SWAMP), dev.center.arachnophobia.Critter.Species.PLAGUEMONK, 6, 1, 1);
		critter(BiomeSelectors.includeByKey(BiomeKeys.SWAMP, BiomeKeys.MANGROVE_SWAMP), dev.center.arachnophobia.Critter.Species.MUDLING, 8, 1, 2);
		critter(BiomeSelectors.includeByKey(BiomeKeys.DEEP_DARK), dev.center.arachnophobia.Critter.Species.SCULK_SPIDER, 10, 1, 1);
		critter(BiomeSelectors.includeByKey(BiomeKeys.DRIPSTONE_CAVES), dev.center.arachnophobia.Critter.Species.AMETHYST_SPIDER, 18, 1, 2);
		critter(BiomeSelectors.includeByKey(BiomeKeys.DRIPSTONE_CAVES), dev.center.arachnophobia.Critter.Species.DREADBAT, 3, 1, 1);
		critter(BiomeSelectors.includeByKey(BiomeKeys.LUSH_CAVES), dev.center.arachnophobia.Critter.Species.GLIMMERFOX, 6, 1, 2);
		critter(BiomeSelectors.foundInTheNether(), dev.center.arachnophobia.Critter.Species.NETHER_SPIDER, 9, 1, 2);
		critter(BiomeSelectors.foundInTheNether(), dev.center.arachnophobia.Critter.Species.ASHCROW, 4, 1, 3);
		critter(BiomeSelectors.includeByKey(BiomeKeys.BASALT_DELTAS), dev.center.arachnophobia.Critter.Species.LAVA_SPIDER, 30, 1, 2);
		critter(BiomeSelectors.includeByKey(BiomeKeys.BASALT_DELTAS), dev.center.arachnophobia.Critter.Species.SLAGGOLEM, 5, 1, 1);
		critter(BiomeSelectors.includeByKey(BiomeKeys.SOUL_SAND_VALLEY), dev.center.arachnophobia.Critter.Species.GHOST_SPIDER, 10, 1, 2);
		critter(BiomeSelectors.includeByKey(BiomeKeys.SOUL_SAND_VALLEY), dev.center.arachnophobia.Critter.Species.BONESTEED, 10, 1, 2);
		critter(BiomeSelectors.foundInTheEnd(), dev.center.arachnophobia.Critter.Species.ENDER_SPIDER, 2, 1, 2);
		critter(BiomeSelectors.includeByKey(BiomeKeys.END_HIGHLANDS), dev.center.arachnophobia.Critter.Species.WYVERN, 2, 1, 1);

		// strangers in ordinary biomes, every species in its own
		critter(BiomeSelectors.includeByKey(BiomeKeys.PLAINS, BiomeKeys.MEADOW, BiomeKeys.SUNFLOWER_PLAINS, BiomeKeys.FLOWER_FOREST), dev.center.arachnophobia.Critter.Species.MONARCH, 16, 2, 4);
		critter(BiomeSelectors.includeByKey(BiomeKeys.JUNGLE, BiomeKeys.BAMBOO_JUNGLE, BiomeKeys.SPARSE_JUNGLE, BiomeKeys.LUSH_CAVES), dev.center.arachnophobia.Critter.Species.MORPHO, 14, 2, 4);
		critter(BiomeSelectors.includeByKey(BiomeKeys.FOREST, BiomeKeys.BIRCH_FOREST, BiomeKeys.FLOWER_FOREST, BiomeKeys.MEADOW), dev.center.arachnophobia.Critter.Species.SWALLOWTAIL, 12, 1, 3);
		critter(BiomeSelectors.includeByKey(BiomeKeys.CHERRY_GROVE, BiomeKeys.MEADOW), dev.center.arachnophobia.Critter.Species.GLASSWING, 12, 2, 4);
		critter(BiomeSelectors.includeByKey(BiomeKeys.FLOWER_FOREST, BiomeKeys.SUNFLOWER_PLAINS, BiomeKeys.BIRCH_FOREST), dev.center.arachnophobia.Critter.Species.PEACOCKEYE, 12, 1, 3);
		critter(BiomeSelectors.includeByKey(BiomeKeys.DARK_FOREST, BiomeKeys.SWAMP), dev.center.arachnophobia.Critter.Species.DEATHHEAD, 12, 1, 2);
		critter(BiomeSelectors.includeByKey(BiomeKeys.PLAINS, BiomeKeys.FOREST, BiomeKeys.BIRCH_FOREST), dev.center.arachnophobia.Critter.Species.LEAFCRAWLER, 9, 1, 2);
		critter(BiomeSelectors.includeByKey(BiomeKeys.TAIGA, BiomeKeys.DARK_FOREST), dev.center.arachnophobia.Critter.Species.WOOLCRAWLER, 9, 1, 2);
		critter(BiomeSelectors.includeByKey(BiomeKeys.LUSH_CAVES, BiomeKeys.JUNGLE), dev.center.arachnophobia.Critter.Species.GLOWCRAWLER, 10, 1, 2);
		critter(BiomeSelectors.includeByKey(BiomeKeys.CHERRY_GROVE, BiomeKeys.FLOWER_FOREST), dev.center.arachnophobia.Critter.Species.PEARLCRAWLER, 10, 1, 2);
		critter(BiomeSelectors.includeByKey(BiomeKeys.SAVANNA, BiomeKeys.FOREST, BiomeKeys.WINDSWEPT_FOREST), dev.center.arachnophobia.Critter.Species.CICADA, 10, 1, 3);
		critter(BiomeSelectors.includeByKey(BiomeKeys.SAVANNA, BiomeKeys.PLAINS, BiomeKeys.DESERT), dev.center.arachnophobia.Critter.Species.LOCUST, 14, 3, 6);
		critter(BiomeSelectors.includeByKey(BiomeKeys.JUNGLE, BiomeKeys.BAMBOO_JUNGLE, BiomeKeys.FOREST), dev.center.arachnophobia.Critter.Species.STICKBUG, 8, 1, 1);
		critter(BiomeSelectors.includeByKey(BiomeKeys.SWAMP, BiomeKeys.MANGROVE_SWAMP), dev.center.arachnophobia.Critter.Species.WATERSTRIDER, 16, 2, 4);
		critter(BiomeSelectors.includeByKey(BiomeKeys.SAVANNA, BiomeKeys.DESERT, BiomeKeys.SAVANNA_PLATEAU), dev.center.arachnophobia.Critter.Species.DUNGBEETLE, 12, 1, 2);
		critter(BiomeSelectors.includeByKey(BiomeKeys.SWAMP, BiomeKeys.MANGROVE_SWAMP, BiomeKeys.DARK_FOREST, BiomeKeys.FOREST), dev.center.arachnophobia.Critter.Species.FIREFLY, 22, 3, 6);
		critter(BiomeSelectors.includeByKey(BiomeKeys.OLD_GROWTH_PINE_TAIGA, BiomeKeys.OLD_GROWTH_SPRUCE_TAIGA, BiomeKeys.JUNGLE), dev.center.arachnophobia.Critter.Species.HERCULESBEETLE, 5, 1, 1);
		critter(BiomeSelectors.includeByKey(BiomeKeys.MANGROVE_SWAMP, BiomeKeys.SWAMP), dev.center.arachnophobia.Critter.Species.MEGANEURA, 4, 1, 1);
		critter(BiomeSelectors.includeByKey(BiomeKeys.JUNGLE, BiomeKeys.OLD_GROWTH_PINE_TAIGA, BiomeKeys.LUSH_CAVES), dev.center.arachnophobia.Critter.Species.ARTHROPLEURA, 4, 1, 1);
		critter(BiomeSelectors.includeByKey(BiomeKeys.DRIPSTONE_CAVES, BiomeKeys.DARK_FOREST), dev.center.arachnophobia.Critter.Species.EARWIG, 14, 1, 3);
		critter(BiomeSelectors.includeByKey(BiomeKeys.TAIGA, BiomeKeys.DARK_FOREST, BiomeKeys.SWAMP), dev.center.arachnophobia.Critter.Species.BLOODTICK, 9, 1, 2);
		critter(BiomeSelectors.includeByKey(BiomeKeys.BEACH, BiomeKeys.STONY_SHORE, BiomeKeys.MANGROVE_SWAMP), dev.center.arachnophobia.Critter.Species.EURYPTERID, 10, 1, 1);
		spawn(BiomeSelectors.tag(BiomeTags.IS_FOREST), Kind.SHELLSPIDER, 7, 1, 1);
		spawn(BiomeSelectors.includeByKey(BiomeKeys.PLAINS, BiomeKeys.SUNFLOWER_PLAINS, BiomeKeys.MEADOW), Kind.WASPSPIDER, 10, 1, 2);
		spawn(BiomeSelectors.tag(BiomeTags.IS_JUNGLE), Kind.GOLDORB, 14, 1, 2);
		spawn(BiomeSelectors.includeByKey(BiomeKeys.FOREST, BiomeKeys.BIRCH_FOREST, BiomeKeys.LUSH_CAVES), Kind.LYNX, 11, 1, 1);
		spawn(BiomeSelectors.includeByKey(BiomeKeys.FLOWER_FOREST, BiomeKeys.SUNFLOWER_PLAINS, BiomeKeys.MEADOW), Kind.FLOWERCRAB, 16, 1, 2);
		spawn(BiomeSelectors.includeByKey(BiomeKeys.SAVANNA, BiomeKeys.SAVANNA_PLATEAU, BiomeKeys.WOODED_BADLANDS), Kind.REDRUMP, 12, 1, 1);
		spawn(BiomeSelectors.includeByKey(BiomeKeys.SWAMP, BiomeKeys.MANGROVE_SWAMP, BiomeKeys.RIVER), Kind.PONDSPIDER, 16, 1, 2);
		spawn(BiomeSelectors.includeByKey(BiomeKeys.TAIGA, BiomeKeys.PLAINS, BiomeKeys.DARK_FOREST, BiomeKeys.WINDSWEPT_HILLS), Kind.WOLFSPIDER, 11, 1, 2);
		spawn(BiomeSelectors.includeByKey(BiomeKeys.CHERRY_GROVE, BiomeKeys.FLOWER_FOREST, BiomeKeys.JUNGLE), Kind.PEACOCK, 13, 1, 3);
		spawn(BiomeSelectors.includeByKey(BiomeKeys.JUNGLE, BiomeKeys.BAMBOO_JUNGLE, BiomeKeys.DARK_FOREST), Kind.SERPENT, 9, 1, 1);
		spawn(BiomeSelectors.includeByKey(BiomeKeys.DESERT, BiomeKeys.BADLANDS), Kind.VIPER, 16, 1, 1);
		spawn(BiomeSelectors.includeByKey(BiomeKeys.SAVANNA, BiomeKeys.DESERT), Kind.COBRA, 10, 1, 1);
		spawn(BiomeSelectors.tag(BiomeTags.IS_FOREST), Kind.MILLIPEDE, 12, 1, 2);
		spawn(BiomeSelectors.includeByKey(BiomeKeys.BADLANDS, BiomeKeys.SAVANNA, BiomeKeys.DRIPSTONE_CAVES), Kind.TIGERPEDE, 9, 1, 1);
		spawn(BiomeSelectors.includeByKey(BiomeKeys.DARK_FOREST, BiomeKeys.DRIPSTONE_CAVES), Kind.HOUSEPEDE, 9, 1, 1);
		spawn(BiomeSelectors.includeByKey(BiomeKeys.PLAINS, BiomeKeys.FOREST, BiomeKeys.BIRCH_FOREST, BiomeKeys.MEADOW), Kind.WORKER, 22, 3, 6);
		spawn(BiomeSelectors.includeByKey(BiomeKeys.DESERT, BiomeKeys.SAVANNA, BiomeKeys.BADLANDS), Kind.FIREANT, 20, 3, 5);
		spawn(BiomeSelectors.includeByKey(BiomeKeys.CHERRY_GROVE, BiomeKeys.FLOWER_FOREST, BiomeKeys.JUNGLE), Kind.ORCHIDMANTIS, 10, 1, 1);
		spawn(BiomeSelectors.includeByKey(BiomeKeys.DARK_FOREST, BiomeKeys.OLD_GROWTH_SPRUCE_TAIGA), Kind.GHOSTMANTIS, 9, 1, 1);
		spawn(BiomeSelectors.includeByKey(BiomeKeys.PLAINS, BiomeKeys.MEADOW, BiomeKeys.FLOWER_FOREST, BiomeKeys.SUNFLOWER_PLAINS), Kind.LADYBIRD, 18, 1, 3);
		spawn(BiomeSelectors.includeByKey(BiomeKeys.DESERT), Kind.SCARAB, 18, 1, 3);
		spawn(BiomeSelectors.includeByKey(BiomeKeys.OLD_GROWTH_PINE_TAIGA, BiomeKeys.FOREST, BiomeKeys.DARK_FOREST), Kind.STAGBEETLE, 10, 1, 1);
		spawn(BiomeSelectors.includeByKey(BiomeKeys.MEADOW, BiomeKeys.FLOWER_FOREST, BiomeKeys.CHERRY_GROVE, BiomeKeys.SUNFLOWER_PLAINS), Kind.BUMBLEBEE, 18, 2, 4);
		spawn(BiomeSelectors.includeByKey(BiomeKeys.BIRCH_FOREST, BiomeKeys.FLOWER_FOREST), Kind.HONEYGUARD, 8, 2, 3);
		spawn(BiomeSelectors.foundInOverworld(), Kind.SPIDERLING, 14, 2, 4); spawn(BiomeSelectors.foundInOverworld(), Kind.JUMPER, 9, 1, 1);
		spawn(BiomeSelectors.tag(BiomeTags.IS_FOREST), Kind.TARANTULA, 10, 1, 1); spawn(BiomeSelectors.tag(BiomeTags.IS_FOREST), Kind.DUSKWING, 12, 1, 2);
		spawn(BiomeSelectors.tag(BiomeTags.IS_TAIGA), Kind.STALKER, 10, 1, 1); spawn(BiomeSelectors.tag(BiomeTags.IS_JUNGLE), Kind.WEAVER, 16, 1, 1);
		spawn(BiomeSelectors.includeByKey(BiomeKeys.DESERT, BiomeKeys.BADLANDS, BiomeKeys.ERODED_BADLANDS), Kind.STINGER, 22, 1, 1);
		spawn(BiomeSelectors.includeByKey(BiomeKeys.DESERT, BiomeKeys.BADLANDS), Kind.EMPEROR, 2, 1, 1); spawn(BiomeSelectors.tag(BiomeTags.IS_SAVANNA), Kind.ANT, 26, 3, 5); spawn(BiomeSelectors.tag(BiomeTags.IS_FOREST), Kind.BEETLE, 7, 1, 1);
		spawn(BiomeSelectors.tag(BiomeTags.IS_JUNGLE), Kind.MANTIS, 12, 1, 1); spawn(BiomeSelectors.tag(BiomeTags.IS_JUNGLE), Kind.CENTIPEDE, 14, 1, 1); spawn(BiomeSelectors.includeByKey(BiomeKeys.FLOWER_FOREST, BiomeKeys.MEADOW, BiomeKeys.SUNFLOWER_PLAINS), Kind.HORNET, 14, 2, 3);
		spawn(BiomeSelectors.includeByKey(BiomeKeys.SWAMP, BiomeKeys.MANGROVE_SWAMP), Kind.PUSTULE, 18, 1, 2);
		spawn(BiomeSelectors.includeByKey(BiomeKeys.PLAINS, BiomeKeys.SUNFLOWER_PLAINS, BiomeKeys.SAVANNA), Kind.HARVESTER, 9, 1, 1);
		spawn(BiomeSelectors.tag(BiomeTags.IS_MOUNTAIN), Kind.BULWARK, 9, 1, 1);
		spawn(BiomeSelectors.includeByKey(BiomeKeys.DRIPSTONE_CAVES, BiomeKeys.DEEP_DARK), Kind.ALBINO, 20, 1, 1); spawn(BiomeSelectors.includeByKey(BiomeKeys.LUSH_CAVES), Kind.LANTERN, 20, 1, 1);
		spawn(BiomeSelectors.tag(BiomeTags.IS_OCEAN), Kind.DIVER, 6, 1, 2);
		spawn(BiomeSelectors.foundInTheNether(), Kind.EMBER, 8, 1, 1); spawn(BiomeSelectors.includeByKey(BiomeKeys.END_HIGHLANDS, BiomeKeys.END_MIDLANDS), Kind.CRYSTAL, 6, 1, 1);
		// ---- 1.0: nowhere without somebody with six legs
		var fresh = BiomeSelectors.includeByKey(BiomeKeys.RIVER, BiomeKeys.FROZEN_RIVER, BiomeKeys.SWAMP, BiomeKeys.MANGROVE_SWAMP); var sea = BiomeSelectors.tag(BiomeTags.IS_OCEAN);
		var sand = BiomeSelectors.includeByKey(BiomeKeys.DESERT, BiomeKeys.BADLANDS, BiomeKeys.ERODED_BADLANDS, BiomeKeys.WOODED_BADLANDS); var snow = BiomeSelectors.includeByKey(BiomeKeys.SNOWY_PLAINS, BiomeKeys.ICE_SPIKES, BiomeKeys.SNOWY_TAIGA, BiomeKeys.GROVE, BiomeKeys.SNOWY_SLOPES, BiomeKeys.FROZEN_PEAKS, BiomeKeys.JAGGED_PEAKS, BiomeKeys.SNOWY_BEACH);
		var rock = BiomeSelectors.includeByKey(BiomeKeys.WINDSWEPT_HILLS, BiomeKeys.WINDSWEPT_GRAVELLY_HILLS, BiomeKeys.WINDSWEPT_FOREST, BiomeKeys.STONY_PEAKS, BiomeKeys.STONY_SHORE); var steppe = BiomeSelectors.includeByKey(BiomeKeys.SAVANNA, BiomeKeys.SAVANNA_PLATEAU, BiomeKeys.WINDSWEPT_SAVANNA);
		var shore = BiomeSelectors.includeByKey(BiomeKeys.BEACH, BiomeKeys.SNOWY_BEACH, BiomeKeys.STONY_SHORE); var meadow = BiomeSelectors.includeByKey(BiomeKeys.PLAINS, BiomeKeys.SUNFLOWER_PLAINS, BiomeKeys.MEADOW, BiomeKeys.CHERRY_GROVE); var wood = BiomeSelectors.tag(BiomeTags.IS_FOREST).or(BiomeSelectors.tag(BiomeTags.IS_TAIGA)).or(BiomeSelectors.includeByKey(BiomeKeys.PALE_GARDEN));
		// ---- 1.7: cats, and beasts without a drop of venom
		var jungle = BiomeSelectors.includeByKey(BiomeKeys.JUNGLE, BiomeKeys.SPARSE_JUNGLE, BiomeKeys.BAMBOO_JUNGLE); var marsh = BiomeSelectors.includeByKey(BiomeKeys.SWAMP, BiomeKeys.MANGROVE_SWAMP); var taiga = BiomeSelectors.tag(BiomeTags.IS_TAIGA);
		critter(meadow, dev.center.arachnophobia.Critter.Species.TABBY_CAT, 5, 1, 3);
		critter(meadow, dev.center.arachnophobia.Critter.Species.GINGER_CAT, 4, 1, 2);
		critter(meadow, dev.center.arachnophobia.Critter.Species.CALICO_CAT, 3, 1, 2);
		critter(meadow, dev.center.arachnophobia.Critter.Species.MUNCHKIN_CAT, 2, 1, 2);
		critter(meadow, dev.center.arachnophobia.Critter.Species.SCOTTISH_FOLD, 2, 1, 1);
		critter(meadow, dev.center.arachnophobia.Critter.Species.HEDGEHOG, 5, 1, 2);
		critter(wood, dev.center.arachnophobia.Critter.Species.BLACK_CAT, 3, 1, 1);
		critter(wood, dev.center.arachnophobia.Critter.Species.RUSSIAN_BLUE, 2, 1, 1);
		critter(wood, dev.center.arachnophobia.Critter.Species.HEDGEHOG, 5, 1, 2);
		critter(wood, dev.center.arachnophobia.Critter.Species.MOSS_CAT, 2, 1, 1);
		critter(wood, dev.center.arachnophobia.Critter.Species.FOREST_LYNX, 2, 1, 1);
		critter(wood, dev.center.arachnophobia.Critter.Species.SPIDER_CAT, 2, 1, 1);
		critter(taiga, dev.center.arachnophobia.Critter.Species.MAINE_COON, 4, 1, 2);
		critter(taiga, dev.center.arachnophobia.Critter.Species.MOOSE, 6, 1, 2);
		critter(taiga, dev.center.arachnophobia.Critter.Species.FOREST_LYNX, 4, 1, 2);
		critter(steppe, dev.center.arachnophobia.Critter.Species.ELEPHANT, 7, 2, 3);
		critter(steppe, dev.center.arachnophobia.Critter.Species.GIRAFFE, 8, 2, 3);
		critter(steppe, dev.center.arachnophobia.Critter.Species.ZEBRA, 12, 3, 5);
		critter(steppe, dev.center.arachnophobia.Critter.Species.RHINO, 5, 1, 2);
		critter(steppe, dev.center.arachnophobia.Critter.Species.LION, 2, 1, 1);
		critter(steppe, dev.center.arachnophobia.Critter.Species.LIONESS, 4, 1, 3);
		critter(steppe, dev.center.arachnophobia.Critter.Species.OSTRICH, 7, 2, 3);
		critter(steppe, dev.center.arachnophobia.Critter.Species.SERVAL, 4, 1, 1);
		critter(steppe, dev.center.arachnophobia.Critter.Species.CARACAL, 4, 1, 1);
		critter(steppe, dev.center.arachnophobia.Critter.Species.SHLEPA, 3, 1, 1); critter(meadow, dev.center.arachnophobia.Critter.Species.SHLEPA, 1, 1, 1);
		critter(sand, dev.center.arachnophobia.Critter.Species.SPHYNX_CAT, 4, 1, 2);
		critter(sand, dev.center.arachnophobia.Critter.Species.CARACAL, 3, 1, 1);
		critter(sand, dev.center.arachnophobia.Critter.Species.KANGAROO, 6, 2, 3);
		critter(sand, dev.center.arachnophobia.Critter.Species.MANUL, 2, 1, 1);
		critter(jungle, dev.center.arachnophobia.Critter.Species.ELEPHANT, 5, 1, 2);
		critter(jungle, dev.center.arachnophobia.Critter.Species.TIGER, 4, 1, 1);
		critter(jungle, dev.center.arachnophobia.Critter.Species.GORILLA, 7, 2, 3);
		critter(jungle, dev.center.arachnophobia.Critter.Species.MACAQUE, 10, 2, 4);
		critter(jungle, dev.center.arachnophobia.Critter.Species.PEAFOWL, 6, 1, 2);
		critter(jungle, dev.center.arachnophobia.Critter.Species.BENGAL_CAT, 5, 1, 2);
		critter(jungle, dev.center.arachnophobia.Critter.Species.SIAMESE_CAT, 4, 1, 2);
		critter(jungle, dev.center.arachnophobia.Critter.Species.ANACONDA, 4, 1, 1);
		critter(marsh, dev.center.arachnophobia.Critter.Species.CROCODILE, 10, 1, 2);
		critter(marsh, dev.center.arachnophobia.Critter.Species.HIPPO, 6, 1, 3);
		critter(marsh, dev.center.arachnophobia.Critter.Species.FLAMINGO, 9, 3, 5);
		critter(marsh, dev.center.arachnophobia.Critter.Species.ANACONDA, 5, 1, 1);
		critter(marsh, dev.center.arachnophobia.Critter.Species.BOBTAIL_CAT, 3, 1, 1);
		critter(snow, dev.center.arachnophobia.Critter.Species.SNOW_LEOPARD, 3, 1, 1);
		critter(snow, dev.center.arachnophobia.Critter.Species.PENGUIN, 10, 3, 5);
		critter(snow, dev.center.arachnophobia.Critter.Species.PERSIAN_CAT, 2, 1, 1);
		critter(snow, dev.center.arachnophobia.Critter.Species.MOOSE, 4, 1, 1);
		critter(rock, dev.center.arachnophobia.Critter.Species.MANUL, 5, 1, 1);
		critter(rock, dev.center.arachnophobia.Critter.Species.SNOW_LEOPARD, 2, 1, 1);
		critter(BiomeSelectors.includeByKey(BiomeKeys.CHERRY_GROVE, BiomeKeys.BAMBOO_JUNGLE), dev.center.arachnophobia.Critter.Species.RED_PANDA, 10, 1, 2);
		critter(BiomeSelectors.includeByKey(BiomeKeys.CHERRY_GROVE, BiomeKeys.BAMBOO_JUNGLE), dev.center.arachnophobia.Critter.Species.NEKOMATA, 3, 1, 1);
		critter(BiomeSelectors.includeByKey(BiomeKeys.CHERRY_GROVE), dev.center.arachnophobia.Critter.Species.BOBTAIL_CAT, 4, 1, 2);
		critter(BiomeSelectors.includeByKey(BiomeKeys.PALE_GARDEN, BiomeKeys.DARK_FOREST), dev.center.arachnophobia.Critter.Species.GHOST_CAT, 5, 1, 1);
		critter(BiomeSelectors.includeByKey(BiomeKeys.PALE_GARDEN, BiomeKeys.DARK_FOREST), dev.center.arachnophobia.Critter.Species.MOTH_CAT, 4, 1, 2);
		critter(BiomeSelectors.includeByKey(BiomeKeys.PALE_GARDEN, BiomeKeys.DARK_FOREST), dev.center.arachnophobia.Critter.Species.BONE_CAT, 4, 1, 1);
		critter(BiomeSelectors.includeByKey(BiomeKeys.SOUL_SAND_VALLEY), dev.center.arachnophobia.Critter.Species.BONE_CAT, 8, 1, 2);
		critter(fresh.or(sea), dev.center.arachnophobia.Critter.Species.WATERSTRIDER, 30, 2, 5);
		critter(meadow, dev.center.arachnophobia.Critter.Species.ZEBRA_SPIDER, 12, 1, 2);
		critter(meadow, dev.center.arachnophobia.Critter.Species.WINGED_ANT, 8, 3, 5);
		critter(meadow, dev.center.arachnophobia.Critter.Species.VELVET_SPIDER, 8, 1, 1);
		critter(steppe, dev.center.arachnophobia.Critter.Species.VELVET_SPIDER, 12, 1, 2);
		critter(steppe, dev.center.arachnophobia.Critter.Species.SPADE_SPIDER, 8, 1, 1);
		critter(steppe, dev.center.arachnophobia.Critter.Species.BOMBARDIER, 12, 1, 2);
		critter(wood, dev.center.arachnophobia.Critter.Species.HARVESTMAN, 10, 1, 2);
		critter(wood, dev.center.arachnophobia.Critter.Species.BARK_SPIDER, 12, 1, 1);
		critter(wood, dev.center.arachnophobia.Critter.Species.LEAF_MANTIS, 8, 1, 1);
		critter(wood, dev.center.arachnophobia.Critter.Species.ANT_SPIDER, 10, 1, 2);
		critter(fresh, dev.center.arachnophobia.Critter.Species.BUBBLE_SPIDER, 20, 1, 2);
		critter(sand, dev.center.arachnophobia.Critter.Species.SIXEYE_SPIDER, 18, 1, 2);
		critter(sand, dev.center.arachnophobia.Critter.Species.TWOHEAD_SNAKE, 9, 1, 1);
		critter(sand, dev.center.arachnophobia.Critter.Species.HONEYPOT_ANT, 10, 2, 4);
		critter(sand, dev.center.arachnophobia.Critter.Species.SPADE_SPIDER, 10, 1, 1);
		critter(snow, dev.center.arachnophobia.Critter.Species.SNOW_PEDE, 18, 1, 2);
		critter(rock, dev.center.arachnophobia.Critter.Species.TAIL_SPIDER, 12, 1, 1);
		critter(rock, dev.center.arachnophobia.Critter.Species.ZEBRA_SPIDER, 10, 1, 1);
		critter(BiomeSelectors.includeByKey(BiomeKeys.JUNGLE, BiomeKeys.SPARSE_JUNGLE, BiomeKeys.BAMBOO_JUNGLE), dev.center.arachnophobia.Critter.Species.TREE_PYTHON, 12, 1, 1);
		critter(BiomeSelectors.includeByKey(BiomeKeys.JUNGLE, BiomeKeys.SPARSE_JUNGLE, BiomeKeys.BAMBOO_JUNGLE), dev.center.arachnophobia.Critter.Species.BULLET_ANT, 16, 2, 4);
		critter(BiomeSelectors.includeByKey(BiomeKeys.JUNGLE, BiomeKeys.SPARSE_JUNGLE, BiomeKeys.BAMBOO_JUNGLE, BiomeKeys.FOREST, BiomeKeys.FLOWER_FOREST, FERNS, FUNGUS), dev.center.arachnophobia.Critter.Species.LEAFCUTTER_ANT, 12, 3, 5);
		critter(BiomeSelectors.includeByKey(BiomeKeys.JUNGLE, BiomeKeys.SPARSE_JUNGLE, BiomeKeys.BAMBOO_JUNGLE), dev.center.arachnophobia.Critter.Species.AZURE_PEDE, 14, 1, 2);
		critter(BiomeSelectors.includeByKey(BiomeKeys.JUNGLE, BiomeKeys.SPARSE_JUNGLE, BiomeKeys.BAMBOO_JUNGLE), dev.center.arachnophobia.Critter.Species.ANT_SPIDER, 10, 1, 2);
		critter(BiomeSelectors.foundInOverworld(), dev.center.arachnophobia.Critter.Species.BONE_SNAKE, 4, 1, 1);
		critter(BiomeSelectors.includeByKey(BiomeKeys.DRIPSTONE_CAVES), dev.center.arachnophobia.Critter.Species.BONE_MANTIS, 12, 1, 1);
		critter(BiomeSelectors.includeByKey(BiomeKeys.SOUL_SAND_VALLEY), dev.center.arachnophobia.Critter.Species.BONE_MANTIS, 12, 1, 1);
		critter(BiomeSelectors.foundInTheNether(), dev.center.arachnophobia.Critter.Species.EMBER_PEDE, 12, 1, 2);
		critter(fresh, dev.center.arachnophobia.Critter.Species.DIVINGBEETLE, 22, 1, 2);
		critter(fresh, dev.center.arachnophobia.Critter.Species.BACKSWIMMER, 24, 2, 5);
		critter(fresh, dev.center.arachnophobia.Critter.Species.WATERSCORPION, 26, 1, 2);
		critter(sea, dev.center.arachnophobia.Critter.Species.SEASTRIDER, 10, 1, 2);
		critter(sea, dev.center.arachnophobia.Critter.Species.BACKSWIMMER, 10, 2, 4);
		critter(BiomeSelectors.includeByKey(BiomeKeys.DEEP_OCEAN, BiomeKeys.DEEP_COLD_OCEAN, BiomeKeys.DEEP_FROZEN_OCEAN, BiomeKeys.DEEP_LUKEWARM_OCEAN, BiomeKeys.COLD_OCEAN), dev.center.arachnophobia.Critter.Species.ISOPOD, 24, 1, 3);
		critter(BiomeSelectors.includeByKey(BiomeKeys.COLD_OCEAN, BiomeKeys.DEEP_COLD_OCEAN, BiomeKeys.FROZEN_OCEAN, BiomeKeys.DEEP_FROZEN_OCEAN, BiomeKeys.OCEAN, BiomeKeys.DEEP_OCEAN), dev.center.arachnophobia.Critter.Species.SEASPIDER, 14, 1, 2);
		critter(BiomeSelectors.includeByKey(BiomeKeys.WARM_OCEAN, BiomeKeys.LUKEWARM_OCEAN, BiomeKeys.DEEP_LUKEWARM_OCEAN), dev.center.arachnophobia.Critter.Species.MANTISSHRIMP, 18, 1, 2);
		critter(shore, dev.center.arachnophobia.Critter.Species.SANDHOPPER, 40, 4, 8);
		critter(sand, dev.center.arachnophobia.Critter.Species.KARAKURT, 26, 1, 3);
		critter(sand, dev.center.arachnophobia.Critter.Species.SIDEWINDER, 16, 1, 2);
		critter(sand, dev.center.arachnophobia.Critter.Species.ANTLION, 16, 1, 2);
		critter(sand, dev.center.arachnophobia.Critter.Species.TARANTULAHAWK, 10, 1, 1);
		critter(sand, dev.center.arachnophobia.Critter.Species.FOGBEETLE, 20, 2, 4);
		critter(steppe, dev.center.arachnophobia.Critter.Species.TERMITE, 34, 3, 6);
		critter(steppe, dev.center.arachnophobia.Critter.Species.KARAKURT, 10, 1, 1);
		critter(steppe, dev.center.arachnophobia.Critter.Species.ASSASSINBUG, 10, 1, 1);
		critter(steppe, dev.center.arachnophobia.Critter.Species.MOLECRICKET, 10, 1, 2);
		critter(snow, dev.center.arachnophobia.Critter.Species.SNOWFLY, 26, 4, 7);
		critter(snow, dev.center.arachnophobia.Critter.Species.ICECRAWLER, 18, 2, 4);
		critter(snow, dev.center.arachnophobia.Critter.Species.FROSTMOTH, 10, 1, 3);
		critter(rock, dev.center.arachnophobia.Critter.Species.GIANTWETA, 12, 1, 2);
		critter(rock, dev.center.arachnophobia.Critter.Species.CICADA, 12, 1, 3);
		critter(meadow, dev.center.arachnophobia.Critter.Species.MOLECRICKET, 14, 1, 2);
		critter(wood, dev.center.arachnophobia.Critter.Species.BARKBEETLE, 20, 3, 6);
		critter(wood, dev.center.arachnophobia.Critter.Species.LONGHORN, 9, 1, 1);
		critter(wood, dev.center.arachnophobia.Critter.Species.WOODWASP, 10, 1, 2);
		critter(BiomeSelectors.includeByKey(BiomeKeys.JUNGLE, BiomeKeys.SPARSE_JUNGLE, BiomeKeys.BAMBOO_JUNGLE, BiomeKeys.DARK_FOREST, BiomeKeys.PALE_GARDEN), dev.center.arachnophobia.Critter.Species.ASSASSINBUG, 16, 1, 1);
		critter(BiomeSelectors.includeByKey(BiomeKeys.JUNGLE, BiomeKeys.SPARSE_JUNGLE, BiomeKeys.BAMBOO_JUNGLE), dev.center.arachnophobia.Critter.Species.LEAFINSECT, 18, 1, 3);
		critter(BiomeSelectors.includeByKey(BiomeKeys.JUNGLE, BiomeKeys.SPARSE_JUNGLE, BiomeKeys.BAMBOO_JUNGLE), dev.center.arachnophobia.Critter.Species.LONGHORN, 10, 1, 1);
		critter(BiomeSelectors.includeByKey(BiomeKeys.PALE_GARDEN), dev.center.arachnophobia.Critter.Species.DEATHHEAD, 20, 2, 4);
		critter(BiomeSelectors.includeByKey(BiomeKeys.MUSHROOM_FIELDS), dev.center.arachnophobia.Critter.Species.SPOREANT, 14, 2, 4);
		critter(BiomeSelectors.includeByKey(BiomeKeys.MUSHROOM_FIELDS), dev.center.arachnophobia.Critter.Species.GLOWCRAWLER, 10, 1, 3);
		critter(BiomeSelectors.foundInOverworld(), dev.center.arachnophobia.Critter.Species.CAVECRICKET, 8, 1, 3);
		critter(BiomeSelectors.foundInOverworld(), dev.center.arachnophobia.Critter.Species.WHIPSPIDER, 7, 1, 1);
		critter(BiomeSelectors.includeByKey(BiomeKeys.DRIPSTONE_CAVES, BiomeKeys.LUSH_CAVES), dev.center.arachnophobia.Critter.Species.WHIPSPIDER, 18, 1, 2);
		critter(BiomeSelectors.includeByKey(BiomeKeys.DEEP_DARK), dev.center.arachnophobia.Critter.Species.SCULKROACH, 30, 2, 5);
		critter(BiomeSelectors.foundInTheNether(), dev.center.arachnophobia.Critter.Species.MAGMAROACH, 12, 2, 4);
		critter(BiomeSelectors.includeByKey(BiomeKeys.SOUL_SAND_VALLEY, BiomeKeys.WARPED_FOREST), dev.center.arachnophobia.Critter.Species.SOULMOTH, 20, 2, 5);
		critter(BiomeSelectors.includeByKey(BiomeKeys.CRIMSON_FOREST, BiomeKeys.WARPED_FOREST), dev.center.arachnophobia.Critter.Species.SPOREANT, 8, 2, 3);
		critter(BiomeSelectors.includeByKey(BiomeKeys.NETHER_WASTES, BiomeKeys.BASALT_DELTAS), dev.center.arachnophobia.Critter.Species.EMBERWING, 14, 2, 4);
		critter(BiomeSelectors.includeByKey(BiomeKeys.END_HIGHLANDS, BiomeKeys.END_MIDLANDS, BiomeKeys.END_BARRENS, BiomeKeys.SMALL_END_ISLANDS), dev.center.arachnophobia.Critter.Species.CHORUSHOPPER, 16, 2, 4);
		critter(BiomeSelectors.includeByKey(BiomeKeys.END_HIGHLANDS, BiomeKeys.END_MIDLANDS, BiomeKeys.THE_END), dev.center.arachnophobia.Critter.Species.VOIDMOTH, 3, 1, 1);
		// marvels of the ordinary lands
		marvels(BiomeSelectors.includeByKey(BiomeKeys.PLAINS, BiomeKeys.SUNFLOWER_PLAINS, BiomeKeys.MEADOW), "plains", "drift boulder pool grove tree ribs");
		marvels(BiomeSelectors.includeByKey(BiomeKeys.FOREST, BiomeKeys.BIRCH_FOREST, BiomeKeys.OLD_GROWTH_BIRCH_FOREST, BiomeKeys.WINDSWEPT_FOREST), "forest", "drift boulder pool tree stump log roots");
		marvels(BiomeSelectors.includeByKey(BiomeKeys.FLOWER_FOREST, BiomeKeys.CHERRY_GROVE), "blossom", "drift boulder pool tree rafflesia");
		marvels(BiomeSelectors.includeByKey(BiomeKeys.DARK_FOREST, BiomeKeys.PALE_GARDEN), "dark", "drift boulder tree roots log cocoons");
		marvels(BiomeSelectors.includeByKey(BiomeKeys.TAIGA, BiomeKeys.OLD_GROWTH_PINE_TAIGA, BiomeKeys.OLD_GROWTH_SPRUCE_TAIGA, BiomeKeys.SNOWY_TAIGA), "taiga", "drift boulder pool tree log stump");
		marvels(BiomeSelectors.includeByKey(BiomeKeys.JUNGLE, BiomeKeys.SPARSE_JUNGLE, BiomeKeys.BAMBOO_JUNGLE), "jungle", "drift boulder pool tree pitcher flytrap rafflesia");
		marvels(BiomeSelectors.includeByKey(BiomeKeys.SWAMP, BiomeKeys.MANGROVE_SWAMP), "swamp", "drift tar pitcher sundew roots");
		marvels(BiomeSelectors.includeByKey(BiomeKeys.DESERT), "desert", "drift hoodoo boulder arch funnel chimney spine");
		marvels(BiomeSelectors.includeByKey(BiomeKeys.BADLANDS, BiomeKeys.ERODED_BADLANDS, BiomeKeys.WOODED_BADLANDS), "mesa", "hoodoo arch boulder spine");
		marvels(BiomeSelectors.includeByKey(BiomeKeys.SAVANNA, BiomeKeys.SAVANNA_PLATEAU, BiomeKeys.WINDSWEPT_SAVANNA), "savanna", "drift boulder grove chimney ribs");
		marvels(BiomeSelectors.includeByKey(BiomeKeys.SNOWY_PLAINS, BiomeKeys.ICE_SPIKES, BiomeKeys.GROVE, BiomeKeys.SNOWY_SLOPES, BiomeKeys.FROZEN_PEAKS, BiomeKeys.JAGGED_PEAKS), "snow", "drift boulder crystals tusks");
		marvels(BiomeSelectors.includeByKey(BiomeKeys.WINDSWEPT_HILLS, BiomeKeys.WINDSWEPT_GRAVELLY_HILLS, BiomeKeys.STONY_PEAKS, BiomeKeys.STONY_SHORE), "stone", "boulder hoodoo arch crystals");
		marvels(BiomeSelectors.includeByKey(BiomeKeys.MUSHROOM_FIELDS), "caps", "boulder stump tubes");
		marvels(BiomeSelectors.includeByKey(BiomeKeys.BEACH, BiomeKeys.SNOWY_BEACH), "shore", "boulder arch ribs");
		marvels(BiomeSelectors.tag(BiomeTags.IS_OCEAN), "sea", "boulder tubes arch ribs spine");
		marvels(BiomeSelectors.includeByKey(BiomeKeys.NETHER_WASTES), "waste", "hoodoo ribs");
		marvels(BiomeSelectors.includeByKey(BiomeKeys.CRIMSON_FOREST, BiomeKeys.WARPED_FOREST), "fungus", "roots tubes");
		marvels(BiomeSelectors.includeByKey(BiomeKeys.SOUL_SAND_VALLEY), "soul", "ribs spine");
		marvels(BiomeSelectors.includeByKey(BiomeKeys.BASALT_DELTAS), "basalt", "hoodoo");
		marvels(BiomeSelectors.includeByKey(BiomeKeys.END_HIGHLANDS, BiomeKeys.END_MIDLANDS, BiomeKeys.END_BARRENS), "end", "crystals hoodoo arch tree");
		// end of marvels
		for (String n : new String[] {"gold", "diamond", "arachnite", "amber", "jelly", "marrow"}) BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), net.minecraft.world.gen.GenerationStep.Feature.UNDERGROUND_ORES, RegistryKey.of(net.minecraft.registry.RegistryKeys.PLACED_FEATURE, Arachnophobia.id("depth_" + n))); // under -64 there is only the deep world
		BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), net.minecraft.world.gen.GenerationStep.Feature.RAW_GENERATION, RegistryKey.of(net.minecraft.registry.RegistryKeys.PLACED_FEATURE, Arachnophobia.id("warren")));
	}

	private static void marvels(Predicate<BiomeSelectionContext> where, String land, String kinds) {
		for (String t : kinds.split(" ")) BiomeModifications.addFeature(where, net.minecraft.world.gen.GenerationStep.Feature.SURFACE_STRUCTURES, RegistryKey.of(net.minecraft.registry.RegistryKeys.PLACED_FEATURE, Arachnophobia.id("marvel_" + land + "_" + t)));
	}

	private static void critter(Predicate<BiomeSelectionContext> where, dev.center.arachnophobia.Critter.Species sp, int weight, int min, int max) {
		BiomeModifications.addSpawn(where.and(c -> !c.getBiomeKey().getValue().getNamespace().equals(Arachnophobia.ID)), sp.hostile ? SpawnGroup.MONSTER : SpawnGroup.CREATURE, Arachnophobia.CRITTERS.get(sp), weight, min, max);
	}

	private static void spawn(Predicate<BiomeSelectionContext> where, Kind kind, int weight, int min, int max) {
		Predicate<BiomeSelectionContext> notOurs = c -> !c.getBiomeKey().getValue().getNamespace().equals(Arachnophobia.ID) && c.getBiomeKey() != BiomeKeys.MUSHROOM_FIELDS;
		BiomeModifications.addSpawn(where.and(notOurs), SpawnGroup.MONSTER, Arachnophobia.TYPES.get(kind), weight, min, max);
	}
}
