package dev.center.arachnophobia;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.MapColor;
import net.minecraft.block.PillarBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.WallBlock;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.AxeItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.ShovelItem;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.item.equipment.ArmorMaterial;
import net.minecraft.item.equipment.EquipmentAssetKeys;
import net.minecraft.item.equipment.EquipmentType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Rarity;

/** Blocks, items and the creative tab. */
public final class Content {
	private Content() { }

	public static final TagKey<Item> COLOSSUS_SLAYERS = tag("colossus_slayers"), CHITIN_REPAIR = tag("repairs_chitin"), ROYAL_REPAIR = tag("repairs_royal");
	private static final Map<String, Item> ITEMS = new LinkedHashMap<>();
	private static final List<Item> BLOCK_ITEMS = new ArrayList<>(), EGGS = new ArrayList<>();

	private static TagKey<Item> tag(String name) { return TagKey.of(RegistryKeys.ITEM, Arachnophobia.id(name)); }

	static Block block(String name, Function<AbstractBlock.Settings, Block> make, AbstractBlock.Settings settings) {
		RegistryKey<Block> key = RegistryKey.of(RegistryKeys.BLOCK, Arachnophobia.id(name));
		Block b = Registry.register(Registries.BLOCK, key, make.apply(settings.registryKey(key)));
		if (!name.equals("portal")) {
			RegistryKey<Item> ik = RegistryKey.of(RegistryKeys.ITEM, Arachnophobia.id(name));
			BLOCK_ITEMS.add(Registry.register(Registries.ITEM, ik, new BlockItem(b, new Item.Settings().registryKey(ik).useBlockPrefixedTranslationKey())));
		}
		return b;
	}

	static Item item(String name, Function<Item.Settings, Item> make, Item.Settings settings) {
		RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, Arachnophobia.id(name));
		Item i = Registry.register(Registries.ITEM, key, make.apply(settings.registryKey(key)));
		ITEMS.put(name, i);
		return i;
	}
	private static Item item(String name, Rarity rarity) { return item(name, Item::new, new Item.Settings().rarity(rarity)); }
	static AbstractBlock.Settings stone(MapColor color, float hard) { return AbstractBlock.Settings.create().mapColor(color).requiresTool().strength(hard, 6).sounds(BlockSoundGroup.DEEPSLATE); }

	// ---- blocks
	public static final Block
		SILKSTONE = block("silkstone", Block::new, stone(MapColor.TERRACOTTA_BLACK, 2)),
		GILT = block("gilt", Block::new, AbstractBlock.Settings.create().mapColor(MapColor.GOLD).requiresTool().strength(3, 6).sounds(BlockSoundGroup.METAL)),
		WEBBED_SOIL = block("webbed_soil", Block::new, AbstractBlock.Settings.create().mapColor(MapColor.TERRACOTTA_WHITE).strength(.7f).sounds(BlockSoundGroup.ROOTED_DIRT)),
		SILK_BLOCK = block("silk_block", Block::new, AbstractBlock.Settings.create().mapColor(MapColor.WHITE_GRAY).strength(.8f).sounds(BlockSoundGroup.WOOL).slipperiness(.7f)),
		CHITIN_BRICKS = block("chitin_bricks", Block::new, stone(MapColor.DARK_RED, 2.5f)),
		CRACKED_CHITIN_BRICKS = block("cracked_chitin_bricks", Block::new, stone(MapColor.DARK_RED, 2.5f)),
		CHITIN_BRICK_STAIRS = block("chitin_brick_stairs", s -> new StairsBlock(CHITIN_BRICKS.getDefaultState(), s), stone(MapColor.DARK_RED, 2.5f)),
		CHITIN_BRICK_SLAB = block("chitin_brick_slab", SlabBlock::new, stone(MapColor.DARK_RED, 2.5f)),
		CHITIN_BRICK_WALL = block("chitin_brick_wall", WallBlock::new, stone(MapColor.DARK_RED, 2.5f)),
		CHITIN_PILLAR = block("chitin_pillar", PillarBlock::new, stone(MapColor.DARK_RED, 2.5f)),
		SKULL_WALL = block("skull_wall", Block::new, stone(MapColor.PALE_YELLOW, 2.5f)),
		VENOM_LAMP = block("venom_lamp", Block::new, stone(MapColor.LICHEN_GREEN, 1).luminance(s -> 14)),
		VENOM_CRYSTAL = block("venom_crystal", Block::new, AbstractBlock.Settings.create().mapColor(MapColor.PURPLE).strength(1).sounds(BlockSoundGroup.AMETHYST_BLOCK).luminance(s -> 9)),
		COCOON = block("cocoon", s -> new SpiderBlocks.Cocoon(s), AbstractBlock.Settings.create().mapColor(MapColor.WHITE_GRAY).strength(.6f).sounds(BlockSoundGroup.WOOL).nonOpaque()),
		EGG_SAC = block("egg_sac", s -> new SpiderBlocks.EggSac(s), AbstractBlock.Settings.create().mapColor(MapColor.OFF_WHITE).strength(.4f).sounds(BlockSoundGroup.HONEY).nonOpaque().luminance(s -> 3)),
		WEB_FRAME = block("web_frame", Block::new, stone(MapColor.TERRACOTTA_PURPLE, 6).luminance(s -> 4)),
		PORTAL = block("portal", s -> new SpiderBlocks.Portal(s), AbstractBlock.Settings.create().noCollision().strength(-1).sounds(BlockSoundGroup.GLASS).luminance(s -> 10).pistonBehavior(PistonBehavior.BLOCK).dropsNothing()),
		BROOD_NEST = block("brood_nest", s -> new SpiderBlocks.Nest(s), AbstractBlock.Settings.create().mapColor(MapColor.OFF_WHITE).strength(2.5f, 6).sounds(BlockSoundGroup.HONEY).nonOpaque().luminance(s -> s.get(SpiderBlocks.Nest.LEFT) == 0 ? 0 : s.get(SpiderBlocks.Nest.RIPE) ? 11 : 4)),
		TRAP_TILE = block("trap_tile", s -> new SpiderBlocks.TrapTile(s), stone(MapColor.TERRACOTTA_BLACK, 3)),
		ALTAR = block("altar", s -> new SpiderBlocks.Altar(s), stone(MapColor.DARK_RED, 40).luminance(s -> s.get(SpiderBlocks.Altar.SPENT) ? 0 : 7).nonOpaque());

	// ---- woods and plants
	static AbstractBlock.Settings wood(MapColor c) { return AbstractBlock.Settings.create().mapColor(c).strength(2, 3).sounds(BlockSoundGroup.NETHER_WOOD).burnable(); }
	static AbstractBlock.Settings leaves(MapColor c) { return AbstractBlock.Settings.create().mapColor(c).strength(.2f).ticksRandomly().sounds(BlockSoundGroup.AZALEA_LEAVES).nonOpaque().allowsSpawning((s, w, p, t) -> false).suffocates((s, w, p) -> false).blockVision((s, w, p) -> false).burnable().pistonBehavior(PistonBehavior.DESTROY).solidBlock((s, w, p) -> false); }
	static AbstractBlock.Settings plant(MapColor c, int light) { return AbstractBlock.Settings.create().mapColor(c).noCollision().breakInstantly().sounds(BlockSoundGroup.NETHER_SPROUTS).pistonBehavior(PistonBehavior.DESTROY).offset(AbstractBlock.OffsetType.XZ).luminance(s -> light); }
	private static Block flora(String name, MapColor c, int light, double w, double h, boolean replace) { return block(name, s -> new SpiderBlocks.Flora(s, w, h), replace ? plant(c, light).replaceable() : plant(c, light)); }
	static net.minecraft.block.SaplingGenerator grower(String tree) { return new net.minecraft.block.SaplingGenerator(Arachnophobia.ID + "_" + tree, java.util.Optional.empty(), java.util.Optional.of(RegistryKey.of(RegistryKeys.CONFIGURED_FEATURE, Arachnophobia.id(tree))), java.util.Optional.empty()); }
	static AbstractBlock.Settings sapling(MapColor c) { return AbstractBlock.Settings.create().mapColor(c).noCollision().ticksRandomly().breakInstantly().sounds(BlockSoundGroup.GRASS).pistonBehavior(PistonBehavior.DESTROY); }

	public static final Block
		WEB_GRASS = block("web_grass", Block::new, AbstractBlock.Settings.create().mapColor(MapColor.TERRACOTTA_PURPLE).strength(.6f).sounds(BlockSoundGroup.MOSS_BLOCK)),
		WEB_DIRT = block("web_dirt", Block::new, AbstractBlock.Settings.create().mapColor(MapColor.TERRACOTTA_BROWN).strength(.5f).sounds(BlockSoundGroup.ROOTED_DIRT)),
		WEBBED_SILKSTONE = block("webbed_silkstone", Block::new, stone(MapColor.TERRACOTTA_BLACK, 2)),
		CHISELED_CHITIN = block("chiseled_chitin", Block::new, stone(MapColor.DARK_RED, 2.5f)),
		SILK_PLANKS = block("silk_planks", Block::new, wood(MapColor.WHITE_GRAY)),
		BONEWOOD_LOG = block("bonewood_log", PillarBlock::new, wood(MapColor.PALE_YELLOW)), STRIPPED_BONEWOOD_LOG = block("stripped_bonewood_log", PillarBlock::new, wood(MapColor.PALE_YELLOW)),
		BONEWOOD_PLANKS = block("bonewood_planks", Block::new, wood(MapColor.PALE_YELLOW)), BONEWOOD_LEAVES = block("bonewood_leaves", net.minecraft.block.LeavesBlock::new, leaves(MapColor.DARK_RED)),
		BONEWOOD_SAPLING = block("bonewood_sapling", s -> new SpiderBlocks.Sapling(grower("bone_tree"), s), sapling(MapColor.DARK_RED)),
		GLOAMWOOD_LOG = block("gloamwood_log", PillarBlock::new, wood(MapColor.TERRACOTTA_BLUE)), STRIPPED_GLOAMWOOD_LOG = block("stripped_gloamwood_log", PillarBlock::new, wood(MapColor.TERRACOTTA_BLUE)),
		GLOAMWOOD_PLANKS = block("gloamwood_planks", Block::new, wood(MapColor.TERRACOTTA_BLUE)), GLOAMWOOD_LEAVES = block("gloamwood_leaves", net.minecraft.block.LeavesBlock::new, leaves(MapColor.PURPLE)),
		GLOAMWOOD_SAPLING = block("gloamwood_sapling", s -> new SpiderBlocks.Sapling(grower("gloam_tree"), s), sapling(MapColor.PURPLE)),
		GLOOM_GRASS = flora("gloom_grass", MapColor.TERRACOTTA_PURPLE, 0, 12, 13, true), WEB_FERN = flora("web_fern", MapColor.TERRACOTTA_PURPLE, 0, 12, 13, true),
		TALL_GLOOM_GRASS = block("tall_gloom_grass", s -> new SpiderBlocks.TallFlora(s), plant(MapColor.TERRACOTTA_PURPLE, 0).replaceable()),
		THORN_BUSH = flora("thorn_bush", MapColor.TERRACOTTA_BLUE, 0, 12, 13, false), BONE_STALK = flora("bone_stalk", MapColor.PALE_YELLOW, 0, 10, 14, false), WIDOW_ROSE = flora("widow_rose", MapColor.RED, 0, 6, 11, false),
		MOON_BELLS = flora("moon_bells", MapColor.TEAL, 8, 7, 11, false), EMBER_BLOOM = flora("ember_bloom", MapColor.ORANGE, 9, 8, 13, false), DIMPLECUP = flora("dimplecup", MapColor.TEAL, 7, 12, 13, false), PLUMPHELM = flora("plumphelm", MapColor.BROWN, 0, 13, 14, false),
		CRYSTAL_ROOTS = flora("crystal_roots", MapColor.PURPLE, 5, 12, 13, false), GLOW_SPROUTS = flora("glow_sprouts", MapColor.CYAN, 5, 13, 6, true), SILK_REED = flora("silk_reed", MapColor.WHITE_GRAY, 0, 12, 16, false), EMBER_VINE = flora("ember_vine", MapColor.ORANGE, 4, 10, 12, false),
		SILK_VINES = block("silk_vines", s -> new SpiderBlocks.SilkVines(s), AbstractBlock.Settings.create().mapColor(MapColor.WHITE_GRAY).noCollision().strength(.2f).sounds(BlockSoundGroup.WEEPING_VINES).pistonBehavior(PistonBehavior.DESTROY));

	// ---- materials
	public static final Item
		CHITIN = item("chitin", Rarity.COMMON), STRONG_SILK = item("strong_silk", Rarity.COMMON), FANG = item("fang", Rarity.COMMON), VENOM_GLAND = item("venom_gland", Rarity.COMMON),
		WEB_BALL = item("web_ball", Rarity.COMMON), EMBER_GLOB = item("ember_glob", Rarity.COMMON), CRYSTAL_SHARD = item("crystal_shard", Rarity.UNCOMMON), DUSK_WING = item("dusk_wing", Rarity.COMMON), PEARL_BUBBLE = item("pearl_bubble", Rarity.UNCOMMON),
		VENISON = item("venison", Item::new, new Item.Settings().food(new net.minecraft.component.type.FoodComponent.Builder().nutrition(3).saturationModifier(.3f).build())), COOKED_VENISON = item("cooked_venison", Item::new, new Item.Settings().food(new net.minecraft.component.type.FoodComponent.Builder().nutrition(8).saturationModifier(.8f).build())),
		ICHOR = item("ichor", Rarity.UNCOMMON), FATE_THREAD = item("fate_thread", Rarity.EPIC), NIGHT_SHARD = item("night_shard", Rarity.EPIC), ROYAL_CHITIN = item("royal_chitin", Rarity.RARE), COLOSSUS_HEART = item("colossus_heart", Rarity.EPIC),
		VENOM_HEART = item("venom_heart", s -> new SpiderItems.VenomHeart(s), new Item.Settings().maxCount(16).rarity(Rarity.RARE)),
		ABYSSAL_LURE = item("abyssal_lure", s -> new SpiderItems.Lure(s), new Item.Settings().maxCount(16).rarity(Rarity.RARE)),
		CALMING_TEA = item("calming_tea", s -> new SpiderItems.Tea(s), new Item.Settings().maxCount(16)),
		LULLABY_EGG = item("lullaby_egg", s -> new SpiderItems.LullabyEgg(s), new Item.Settings().maxCount(1).rarity(Rarity.EPIC)),
		JOURNAL = item("journal", s -> new Story.Journal(s), new Item.Settings().maxCount(1).rarity(Rarity.UNCOMMON)),
		GUIDE = item("guide", s -> new SpiderItems.Guide(s), new Item.Settings().maxCount(1).rarity(Rarity.UNCOMMON)),
		EMBER_HEART = item("ember_heart", s -> new SpiderItems.EmberHeart(s, 1), new Item.Settings().maxCount(16).rarity(Rarity.RARE)), LEAF_HEART = item("leaf_heart", s -> new SpiderItems.EmberHeart(s, 2), new Item.Settings().maxCount(16).rarity(Rarity.RARE)),
		SMOKE_CENSER = item("smoke_censer", s -> new SpiderItems.Censer(s), new Item.Settings().maxDamage(48).rarity(Rarity.UNCOMMON)),
		SILK_BANDAGE = item("silk_bandage", s -> new SpiderItems.Bandage(s), new Item.Settings().maxCount(16)),
		LULLABY_BOX = item("lullaby_box", s -> new Story.LullabyBox(s), new Item.Settings().maxCount(1).rarity(Rarity.EPIC)),
		SILK_COMPASS = item("silk_compass", s -> new SpiderItems.SilkCompass(s), new Item.Settings().maxCount(1).rarity(Rarity.UNCOMMON));

	private static final ToolMaterial CHITIN_TOOL = new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, 780, 7, 2.5f, 14, CHITIN_REPAIR), ROYAL_TOOL = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 2200, 9.5f, 4.5f, 17, ROYAL_REPAIR);

	// ---- weapons and tools
	public static final Item
		CHITIN_SWORD = item("chitin_sword", s -> new SwordItem(CHITIN_TOOL, 6, -2.4f, s), new Item.Settings()),
		CHITIN_PICKAXE = item("chitin_pickaxe", s -> new PickaxeItem(CHITIN_TOOL, 1, -2.8f, s), new Item.Settings()),
		CHITIN_AXE = item("chitin_axe", s -> new AxeItem(CHITIN_TOOL, 9, -3.0f, s), new Item.Settings()),
		CHITIN_SHOVEL = item("chitin_shovel", s -> new ShovelItem(CHITIN_TOOL, 1.5f, -3.0f, s), new Item.Settings()),
		FANG_DAGGER = item("fang_dagger", s -> new SpiderItems.Dagger(CHITIN_TOOL.applySwordSettings(s, 4, -1.6f)), new Item.Settings()),
		REAPER_SCYTHE = item("reaper_scythe", s -> new SpiderItems.Scythe(ROYAL_TOOL.applySwordSettings(s, 11, -2.8f)), new Item.Settings().rarity(Rarity.RARE)),
		BONE_LANCE = item("bone_lance", s -> new SpiderItems.Lance(ROYAL_TOOL.applySwordSettings(s, 3, -2.6f).attributeModifiers(reach(14, -2.6, 2.0))), new Item.Settings().rarity(Rarity.RARE)),
		ROYAL_BLADE = item("royal_blade", s -> new SwordItem(ROYAL_TOOL, 10, -2.4f, s), new Item.Settings().rarity(Rarity.RARE)),
		COLOSSUS_BANE = item("colossus_bane", s -> new SpiderItems.Bane(ROYAL_TOOL.applySwordSettings(s, 7, -2.7f).attributeModifiers(reach(21, -2.7, 1.0))), new Item.Settings().rarity(Rarity.EPIC)),
		WEB_CASTER = item("web_caster", s -> new SpiderItems.Caster(s, WebShot.Type.WEB, 14, 2), new Item.Settings().maxDamage(320)),
		VENOM_CASTER = item("venom_caster", s -> new SpiderItems.Caster(s, WebShot.Type.VENOM, 12, 7), new Item.Settings().maxDamage(420).rarity(Rarity.RARE)),
		SILK_GRAPPLE = item("silk_grapple", s -> new SpiderItems.Grapple(s), new Item.Settings().maxDamage(480).rarity(Rarity.UNCOMMON));

	static AttributeModifiersComponent reach(double damage, double speed, double reach) {
		return AttributeModifiersComponent.builder()
				.add(EntityAttributes.ATTACK_DAMAGE, new EntityAttributeModifier(Item.BASE_ATTACK_DAMAGE_MODIFIER_ID, damage, EntityAttributeModifier.Operation.ADD_VALUE), AttributeModifierSlot.MAINHAND)
				.add(EntityAttributes.ATTACK_SPEED, new EntityAttributeModifier(Item.BASE_ATTACK_SPEED_MODIFIER_ID, speed, EntityAttributeModifier.Operation.ADD_VALUE), AttributeModifierSlot.MAINHAND)
				.add(EntityAttributes.ENTITY_INTERACTION_RANGE, new EntityAttributeModifier(Arachnophobia.id("reach"), reach, EntityAttributeModifier.Operation.ADD_VALUE), AttributeModifierSlot.MAINHAND).build();
	}

	/** What a whole suit is worth by its rarity: 22, 27, 34, 42 points; the shape of its four numbers stays. */
	private static int[] worth(int[] def, Rarity r) { if (def[1] > 10) return def.clone(); int sum = 0; for (int q : def) sum += q; double k = switch (r) { case COMMON -> 20; case UNCOMMON -> 25; case RARE -> 31; default -> 38; } * (.8 + .2 * sum / 20.) / sum; int[] out = new int[4]; for (int i = 0; i < 4; i++) out[i] = (int) Math.round(def[i] * k); return out; }
	private static ArmorMaterial strong(String name, int durability, int[] def, int ench, float tough, float knock, TagKey<Item> repair, Rarity r) { int up = r.ordinal(); return armor(name, durability * 2, worth(def, r), ench, tough * 1.5f + up, knock + up * .03f, repair); }
	private static ArmorMaterial armor(String name, int durability, int[] def, int ench, float tough, float knock, TagKey<Item> repair) {
		return new ArmorMaterial(durability, Map.of(EquipmentType.HELMET, def[0], EquipmentType.CHESTPLATE, def[1], EquipmentType.LEGGINGS, def[2], EquipmentType.BOOTS, def[3], EquipmentType.BODY, def[1]),
				ench, SoundEvents.ITEM_ARMOR_EQUIP_TURTLE, tough, knock, repair, RegistryKey.of(EquipmentAssetKeys.REGISTRY_KEY, Arachnophobia.id(name)));
	}
	private static Item[] set(String name, ArmorMaterial m, Rarity rarity) {
		EquipmentType[] t = {EquipmentType.HELMET, EquipmentType.CHESTPLATE, EquipmentType.LEGGINGS, EquipmentType.BOOTS};
		String[] n = {"helmet", "chestplate", "leggings", "boots"};
		Item[] out = new Item[4];
		for (int i = 0; i < 4; i++) { EquipmentType type = t[i]; out[i] = item(name + "_" + n[i], s -> new ArmorItem(m, type, s) { @Override public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, net.minecraft.item.tooltip.TooltipType t2) { tooltip.add(Text.translatable("armor." + Arachnophobia.ID + "." + name + ".tip").formatted(net.minecraft.util.Formatting.GRAY)); } }, new Item.Settings().rarity(rarity)); }
		return out;
	}
	/** Chitin: webs and spat venom do not hold you. Royal: that, and walls become ladders. */
	public static final Item[] CHITIN_SET = set("chitin", strong("chitin", 24, new int[] {3, 7, 6, 3}, 12, 1, 0, CHITIN_REPAIR, Rarity.COMMON), Rarity.COMMON);
	public static final Item[] ROYAL_SET = set("royal", strong("royal", 38, new int[] {3, 8, 6, 3}, 16, 3.5f, .1f, ROYAL_REPAIR, Rarity.RARE), Rarity.RARE);

	private static TagKey<Item> repairs(String name) { return TagKey.of(RegistryKeys.ITEM, Arachnophobia.id("repairs_" + name)); }
	public static final Item[]
		SILK_SET = set("silk", strong("silk", 20, new int[] {2, 6, 5, 2}, 24, 0, 0, repairs("silk"), Rarity.UNCOMMON), Rarity.UNCOMMON),
		BONE_SET = set("bone", strong("bone", 28, new int[] {3, 7, 6, 3}, 10, 1.5f, 0, repairs("bone"), Rarity.UNCOMMON), Rarity.UNCOMMON),
		EMBER_SET = set("ember", strong("ember", 34, new int[] {3, 8, 6, 3}, 10, 2.5f, .05f, repairs("ember"), Rarity.RARE), Rarity.RARE),
		CRYSTAL_SET = set("crystal", strong("crystal", 32, new int[] {3, 8, 6, 3}, 20, 2, 0, repairs("crystal"), Rarity.RARE), Rarity.RARE);
	public static final java.util.Map<String, Item[]> SETS = new LinkedHashMap<>(java.util.Map.of("chitin", CHITIN_SET, "royal", ROYAL_SET, "silk", SILK_SET, "bone", BONE_SET, "ember", EMBER_SET, "crystal", CRYSTAL_SET));
	/** Name, durability, four defences, enchantability, toughness, knockback resistance. */
	private static void more(String name, int uses, int a, int b, int c, int d, int ench, float tough, float knock, Rarity r) { SETS.put(name, set(name, strong(name, uses, new int[] {a, b, c, d}, ench, tough, knock, repairs(name), r), r)); }
	static {
		more("moon", 30, 3, 7, 6, 3, 22, 1, 0, Rarity.UNCOMMON); more("arachnite", 32, 3, 8, 6, 3, 14, 1.5f, 0, Rarity.UNCOMMON); more("blood", 31, 3, 7, 6, 3, 18, 1.5f, 0, Rarity.RARE); more("venom", 30, 3, 7, 6, 3, 15, 1, 0, Rarity.UNCOMMON);
		more("prism", 36, 3, 8, 6, 3, 26, 2.5f, 0, Rarity.RARE); more("cinder", 44, 4, 9, 7, 4, 9, 3.5f, .15f, Rarity.RARE); more("void", 48, 4, 9, 7, 4, 18, 4, .1f, Rarity.EPIC);
		more("diver", 30, 3, 7, 5, 3, 10, 1.5f, .05f, Rarity.RARE); more("plague", 26, 3, 7, 5, 2, 20, 1, 0, Rarity.RARE); more("puppet", 27, 3, 7, 5, 3, 20, 1, 0, Rarity.RARE); more("wasp", 28, 3, 7, 6, 3, 16, 1, 0, Rarity.RARE); more("mother", 52, 4, 9, 7, 4, 22, 4.5f, .15f, Rarity.EPIC);
		more("wolf", 26, 2, 6, 5, 2, 18, .5f, 0, Rarity.UNCOMMON); more("gargoyle", 40, 4, 8, 6, 4, 8, 3, .2f, Rarity.RARE); more("bride", 28, 3, 7, 5, 3, 24, 1, 0, Rarity.RARE); more("lich", 36, 3, 8, 7, 4, 28, 2.5f, 0, Rarity.EPIC); more("headsman", 42, 4, 9, 7, 3, 14, 3, .1f, Rarity.EPIC);
		// ---- 1.9: off the backs of beasts and monsters, and of three lords
		more("grave", 22, 2, 6, 5, 2, 14, 0, 0, Rarity.UNCOMMON); more("powder", 24, 2, 7, 5, 2, 12, .5f, .05f, Rarity.UNCOMMON); more("eagle", 26, 3, 6, 5, 3, 22, .5f, 0, Rarity.UNCOMMON); more("bear", 30, 3, 8, 6, 3, 10, 2, .1f, Rarity.UNCOMMON); more("stag", 28, 3, 7, 6, 3, 24, 1, 0, Rarity.UNCOMMON);
		more("croc", 36, 3, 8, 6, 3, 10, 2.5f, .08f, Rarity.RARE); more("ivory", 42, 4, 9, 7, 3, 9, 3, .15f, Rarity.RARE); more("raptor", 32, 3, 7, 6, 4, 18, 1.5f, 0, Rarity.RARE); more("ender", 34, 3, 8, 6, 3, 26, 1.5f, 0, Rarity.RARE); more("guardian", 36, 3, 8, 6, 3, 14, 2.5f, .05f, Rarity.RARE); more("blaze", 34, 3, 8, 6, 3, 20, 2, 0, Rarity.RARE);
		more("orca", 30, 3, 7, 6, 3, 16, 2, .1f, Rarity.RARE); more("shark", 34, 3, 8, 6, 3, 14, 2, .05f, Rarity.RARE); more("mega", 58, 5, 10, 8, 4, 14, 4.5f, .2f, Rarity.EPIC); more("kraken", 54, 4, 10, 8, 4, 24, 4, .15f, Rarity.EPIC);
		more("fate", 66, 9, 18, 15, 8, 28, 5.5f, .20f, Rarity.EPIC); more("night", 74, 10, 20, 16, 9, 20, 6.5f, .24f, Rarity.EPIC); // the Weaver and the Mother of Night
		more("archon", 82, 11, 22, 18, 10, 24, 7.5f, .25f, Rarity.EPIC); more("seraph", 78, 11, 21, 17, 10, 32, 7, .15f, Rarity.EPIC); // 2.6: made of the two before them
		more("banner", 46, 4, 9, 7, 4, 16, 3.5f, .15f, Rarity.EPIC);
		more("winter", 50, 4, 9, 7, 4, 20, 3.5f, .12f, Rarity.EPIC); more("nile", 52, 4, 10, 7, 4, 18, 4, .15f, Rarity.EPIC); more("tyrant", 56, 5, 10, 8, 4, 14, 4.5f, .2f, Rarity.EPIC);
		more("formic", 44, 4, 9, 7, 4, 16, 3, .1f, Rarity.EPIC); more("mantid", 40, 4, 8, 7, 4, 24, 3, 0, Rarity.EPIC); more("scolo", 46, 4, 9, 7, 4, 14, 3.5f, .1f, Rarity.EPIC); more("serpentine", 40, 4, 8, 7, 4, 28, 3, 0, Rarity.EPIC); more("lunamoth", 36, 3, 8, 7, 3, 30, 2.5f, 0, Rarity.EPIC);
	}

	/** The whole suit, nothing borrowed. */
	public static boolean suited(LivingEntity e, Item[] set) {
		EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
		for (int i = 0; i < 4; i++) if (!e.getEquippedStack(slots[i]).isOf(set[i])) return false;
		return true;
	}

	public static boolean wears(LivingEntity e, Item[] set) {
		EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
		boolean all = true, royal = true;
		for (int i = 0; i < 4; i++) { ItemStack s = e.getEquippedStack(slots[i]); all &= s.isOf(set[i]); royal &= s.isOf(ROYAL_SET[i]); }
		return all || royal;
	}

	static void register() {
		int plain = BLOCK_ITEMS.size();
		BiomeBlocks.register();
		List<Item> biome = new ArrayList<>(BLOCK_ITEMS.subList(plain, BLOCK_ITEMS.size()));
		BLOCK_ITEMS.subList(plain, BLOCK_ITEMS.size()).clear();
		Materials.register();
		Props.register(); Ware.register(); Plague.register();
		Arsenal.register(); Titan.register(); Jewels.register(); Satchel.register(); Arms.register(); Bench.register(); Works.register(); Armoury.register(); Runes.register(); Fold.register(); Kindred.register(); Breeds.register(); Couch.register(); Angling.register(); Vessel.register(); Treasure.register(); Exo.register(); Stands.register(); Colony.register();
		net.fabricmc.fabric.api.registry.StrippableBlockRegistry.register(BONEWOOD_LOG, STRIPPED_BONEWOOD_LOG);
		net.fabricmc.fabric.api.registry.StrippableBlockRegistry.register(GLOAMWOOD_LOG, STRIPPED_GLOAMWOOD_LOG);
		for (Kind kind : Kind.HERE) {
			RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, Arachnophobia.id(kind.id() + "_spawn_egg"));
			EGGS.add(Registry.register(Registries.ITEM, key, new Egg(Arachnophobia.TYPES.get(kind), new Item.Settings().registryKey(key))));
		}
		for (Critter.Species sp : Critter.Species.values()) {
			RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, Arachnophobia.id(sp.id() + "_spawn_egg"));
			EGGS.add(Registry.register(Registries.ITEM, key, new Egg(Arachnophobia.CRITTERS.get(sp), new Item.Settings().registryKey(key))));
		}
		tab("eggs", EGGS.get(Kind.HERE.indexOf(Kind.BROODMOTHER)), EGGS);
		List<Item> all = new ArrayList<>(ITEMS.values());
		tab("gear", COLOSSUS_BANE, all);
		tab("blocks", ALTAR.asItem(), BLOCK_ITEMS);
		tab("biomes", BiomeBlocks.get("prism_lamp").asItem(), biome);
	}

	private static void tab(String name, Item icon, List<Item> items) {
		ItemGroup g = FabricItemGroup.builder().displayName(Text.translatable("itemGroup.arachnophobia." + name)).icon(() -> new ItemStack(icon)).entries((context, entries) -> items.forEach(entries::add)).build();
		Registry.register(Registries.ITEM_GROUP, Arachnophobia.id(name), g);
	}

	/** Not for cages: a spider of ten thousand polygons inside a spawner breaks mods that bake the little figure into the chunk (CenterOpt does). Use a brood nest. */
	private static final class Egg extends SpawnEggItem {
		Egg(net.minecraft.entity.EntityType<? extends net.minecraft.entity.mob.MobEntity> type, Settings s) { super(type, s); }
		@Override public net.minecraft.util.ActionResult useOnBlock(net.minecraft.item.ItemUsageContext c) { return c.getWorld().getBlockEntity(c.getBlockPos()) instanceof net.minecraft.block.entity.Spawner ? net.minecraft.util.ActionResult.FAIL : super.useOnBlock(c); }
	}
}
