package dev.center.arachnophobia;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.mojang.serialization.MapCodec;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.AbstractFurnaceBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PickaxeItem;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.recipe.CraftingRecipe;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.resource.featuretoggle.FeatureFlags;
import net.minecraft.screen.FurnaceScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/** The workshop: benches four and five wide, furnaces that hurry, chests and bags wider than any window of the game, tools that take more than one block. */
public final class Works {
	private Works() { }

	// ---- what the large benches make

	/** The pattern is as wide as the bench. A key that begins with # is a tag. */
	public record Plan(String make, int count, int size, String[] rows, Map<Character, String> key) {
		public ItemStack result() { return new ItemStack(item(make), count); }
		/** What lies in this cell, null for nothing. */
		public String at(int i) { return key.get(rows[i / size].charAt(i % size)); }
		boolean fits(Inventory in, int n) {
			int[] a = frame(n, i -> !in.getStack(i).isEmpty()), b = frame(size, i -> at(i) != null); if (a[2] != b[2] || a[3] != b[3]) return false;
			for (int y = 0; y < a[3]; y++) for (int x = 0; x < a[2]; x++) if (!is(in.getStack((a[1] + y) * n + a[0] + x), at((b[1] + y) * size + b[0] + x))) return false;
			return true;
		}
	}
	/** Left, top, width and height of what is not empty. */
	private static int[] frame(int n, java.util.function.IntPredicate full) {
		int l = n, t = n, r = -1, b = -1; for (int i = 0; i < n * n; i++) if (full.test(i)) { l = Math.min(l, i % n); r = Math.max(r, i % n); t = Math.min(t, i / n); b = Math.max(b, i / n); } return new int[] {l, t, r - l + 1, b - t + 1};
	}
	private static Item item(String n) { return Registries.ITEM.get(n.indexOf(':') < 0 ? Arachnophobia.id(n) : Identifier.of(n)); }
	public static boolean is(ItemStack s, String need) { return need == null ? s.isEmpty() : need.charAt(0) == '#' ? s.isIn(TagKey.of(RegistryKeys.ITEM, Identifier.of(need.substring(1)))) : s.isOf(item(need)); }
	/** A picture of what is wanted. */
	public static ItemStack show(String need) { return new ItemStack(switch (need) { case "#minecraft:planks" -> net.minecraft.item.Items.OAK_PLANKS; case "#minecraft:logs" -> net.minecraft.item.Items.OAK_LOG; case "#minecraft:wool" -> net.minecraft.item.Items.WHITE_WOOL; default -> item(need); }); }
	private static Plan plan(int size, String make, int count, String rows, Object... key) { Map<Character, String> k = new HashMap<>(); for (int i = 0; i < key.length; i += 2) k.put((Character) key[i], (String) key[i + 1]); return new Plan(make, count, size, rows.split("/"), k); }
	private static final String I = "minecraft:iron_ingot", IB = "minecraft:iron_block", P = "#minecraft:planks", L = "#minecraft:logs", W = "#minecraft:wool", G = "minecraft:gold_ingot", D = "minecraft:diamond";
	public static final List<Plan> PLANS = List.of(
		plan(4, "grand_bench", 1, "GPPG/IBBI/LTTL/L  L", 'G', "minecraft:gold_block", 'P', P, 'I', IB, 'B', "royal_chitin", 'L', L, 'T', "minecraft:crafting_table"),
		plan(4, "master_rune", 1, " DI /IRCI/ICRI/ ID ", 'D', D, 'I', "moonsilver_ingot", 'R', "royal_chitin", 'C', "ichor"),
		plan(4, "brisk_furnace", 1, "BIIB/BFFB/BLLB/BBBB", 'B', "minecraft:polished_blackstone_bricks", 'I', I, 'F', "minecraft:furnace", 'L', "ember_glob"),
		plan(4, "bone_smokehouse", 1, "LLLL/BMMB/BFFB/BBBB", 'L', "minecraft:dark_oak_log", 'B', "minecraft:bone_block", 'M', "strong_silk", 'F', "minecraft:smoker"),
		plan(4, "chitin_forge", 1, "CCCC/CIIC/CFFC/BBBB", 'C', "chitin", 'I', IB, 'F', "minecraft:blast_furnace", 'B', "minecraft:polished_blackstone_bricks"),
		plan(4, "geode_furnace", 1, "AAAA/APPA/AFFA/BBBB", 'A', "minecraft:amethyst_block", 'P', "prismite", 'F', "brisk_furnace", 'B', "minecraft:polished_blackstone_bricks"),
		plan(4, "great_chest", 1, "PIIP/ICCI/PPPP/PIIP", 'P', P, 'I', I, 'C', "big_chest"),
		plan(4, "pack_voyager", 1, "LSSL/LVVL/LPCL/LLLL", 'L', "minecraft:leather", 'S', "strong_silk", 'V', "royal_chitin", 'P', "pack_chitin", 'C', "great_chest"),
		plan(4, "sailboat", 1, " W  / WWL/P  P/PPPP", 'W', W, 'L', L, 'P', P),
		plan(4, "cannonball", 16, " II /IGGI/IGGI/ II ", 'I', I, 'G', "minecraft:gunpowder"),
		plan(4, "quarry_pick", 1, "IDDI/D CI/  S /  S ", 'I', IB, 'D', D, 'C', "royal_chitin", 'S', "minecraft:blaze_rod"),
		plan(4, "timber_axe", 1, "IDI /DCI /IS  / S  ", 'I', IB, 'D', D, 'C', "royal_chitin", 'S', "minecraft:blaze_rod"),
		plan(5, "ship", 1, "WW WW/WWLWW/C L C/PBPBP/PPPPP", 'W', "sailcloth", 'L', L, 'C', "ship_cannon", 'P', "ship_hull", 'B', "minecraft:barrel"),
		plan(5, "ship_plating", 1, "CCCCC/CIHIC/CHGHC/CIHIC/CCCCC", 'C', "minecraft:copper_block", 'I', IB, 'H', "ship_hull", 'G', "minecraft:gold_block"),
		plan(4, "sailcloth", 4, "WWWW/WSSW/WSSW/WWWW", 'W', W, 'S', "strong_silk"),
		plan(4, "ship_hull", 2, "LIIL/PPPP/PPPP/LIIL", 'L', L, 'I', I, 'P', P),
		plan(4, "ship_cannon", 1, "III /IGB /III /P P ", 'I', I, 'G', "minecraft:gunpowder", 'B', IB, 'P', P),
		plan(5, "infernal_furnace", 1, "GOOOG/OBFBO/OFVFO/OBFBO/GOOOG", 'G', "minecraft:gold_block", 'O', "minecraft:obsidian", 'B', "minecraft:blaze_rod", 'F', "brisk_furnace", 'V', "ember_heart"),
		plan(5, "heart_furnace", 1, "NOOON/OSHSO/OGFGO/OSISO/NOOON", 'N', "minecraft:netherite_ingot", 'O', "minecraft:crying_obsidian", 'S', "lord_seal", 'H', "colossus_heart", 'G', "geode_furnace", 'F', "infernal_furnace", 'I', "ichor"),
		plan(5, "night_reaper", 1, " NNNN/NNSRN/N  B /  B  / B   ", 'N', "night_shard", 'S', "lord_seal", 'R', "colossus_heart", 'B', "minecraft:netherite_ingot"),
		plan(5, "fate_shears", 1, "T   T/TT TT/ TST /GTRTG/GG GG", 'T', "fate_thread", 'S', "lord_seal", 'R', "loom_needle", 'G', "minecraft:gold_block"),
		plan(5, "vault_chest", 1, "GIIIG/IC CI/I V I/IC CI/GIIIG", 'G', "minecraft:gold_block", 'I', I, 'C', "great_chest", 'V', "lord_seal"),
		plan(5, "pack_titan", 1, "KSSSK/SBBBS/SBPBS/SBCBS/KSSSK", 'K', "royal_chitin", 'S', "strong_silk", 'B', "giant_bristle", 'P', "pack_voyager", 'C', "vault_chest"),
		plan(5, "lord_greatblade", 1, "   VV/  VDV/N VDV/ NLV /RL N ", 'V', "voidsteel_ingot", 'D', "minecraft:diamond_block", 'N', "minecraft:netherite_ingot", 'L', "lord_seal", 'R', "colossus_heart"),
		plan(5, "lord_maul", 1, "VNNNV/VDLDV/VNRNV/  B  /  B  ", 'V', "voidsteel_ingot", 'N', "minecraft:netherite_scrap", 'D', "minecraft:diamond_block", 'L', "lord_seal", 'R', "colossus_heart", 'B', "minecraft:blaze_rod"),
		// ---- 2.6
		plan(4, "salvage_bench", 1, "SFFS/IBBI/PPPP/P  P", 'S', "minecraft:shears", 'F', "minecraft:flint", 'I', I, 'B', IB, 'P', P),
		plan(5, "rune_altar", 1, " RER /EOOOE/ BTB / BOB /GGOGG", 'R', "master_rune", 'E', "minecraft:lapis_block", 'O', "minecraft:obsidian", 'B', "minecraft:bookshelf", 'T', "minecraft:enchanting_table", 'G', "minecraft:gold_block"),
		plan(5, "master_anvil", 1, "NNANN/ NLN /  N  / GNG /NNNNN", 'N', IB, 'A', "minecraft:anvil", 'L', "lord_seal", 'G', "minecraft:gold_block"),
		plan(5, "house_scroll", 1, "GSSSG/SPPPS/SPRPS/SPPPS/GSSSG", 'G', G, 'S', "strong_silk", 'P', "minecraft:paper", 'R', "voidsteel_ingot"),
		plan(5, "drill_rig", 1, " IGI / ICI /BPSPB/I P I/B P B", 'I', I, 'G', "old_gear", 'C', "steam_core", 'B', IB, 'P', "minecraft:chain", 'S', "minecraft:blast_furnace"), plan(5, "drill_car", 1, "WWWWB/I  CF/IGSFF/BBBBB/GIGIG", 'W', W, 'B', IB, 'I', I, 'C', "steam_core", 'F', "minecraft:copper_block", 'G', "old_gear", 'S', "beast_saddle"),
		plan(4, "drill_head_iron", 1, " BB /BIIB/ II / I  ", 'B', IB, 'I', I), plan(4, "drill_head_prism", 1, " RR /RDDR/ DD / D  ", 'R', "prismite", 'D', D), plan(4, "drill_head_heart", 1, " HH /HNNH/ NN / N  ", 'H', "heartite", 'N', "minecraft:netherite_scrap"), plan(4, "core_pick", 1, "HHHH/H SH/  S /  S ", 'H', "heartite", 'S', "minecraft:blaze_rod"),
		plan(4, "twin_pick", 1, "IIII/I SI/  S /  S ", 'I', I, 'S', "minecraft:stick"),
		plan(4, "luck_pick", 1, "GEEG/G SG/  S /  S ", 'G', "minecraft:gold_block", 'E', "minecraft:emerald_block", 'S', "minecraft:blaze_rod"),
		plan(4, "swift_axe", 1, "DPD /DSP / S  / S  ", 'D', D, 'P', "prismite", 'S', "minecraft:bone"),
		plan(4, "quarry_spade", 1, " BB / BB / S  / S  ", 'B', IB, 'S', "minecraft:blaze_rod"),
		plan(4, "bone_longbow", 1, " BBT/B  T/B  T/ BBT", 'B', "minecraft:bone_block", 'T', "strong_silk"),
		plan(4, "twin_bow", 1, " SGT/S  T/S  T/ SGT", 'S', "serpent_scale", 'G', "minecraft:gold_ingot", 'T', "strong_silk"),
		plan(5, "star_bow", 1, "  PMT/ PV T/MV  T/ PV T/  PMT", 'P', "prismite", 'V', "voidsteel_ingot", 'M', "moonsilver_ingot", 'T', "strong_silk"),
		plan(4, "siege_crossbow", 1, "IBBI/TSLT/ SL / S  ", 'I', I, 'B', IB, 'T', "minecraft:string", 'S', P, 'L', "minecraft:crossbow"),
		plan(4, "hive_crossbow", 1, "AQQA/TSLT/ SA / S  ", 'A', "queen_amber", 'Q', "royal_chitin", 'T', "strong_silk", 'S', P, 'L', "minecraft:crossbow"),
		plan(5, "ember_crossbow", 1, "CCECC/T L T/T S T/ CSC /  S  ", 'C', "cinderite_ingot", 'E', "ember_heart", 'T', "strong_silk", 'L', "minecraft:crossbow", 'S', "minecraft:blaze_rod"),
		plan(4, "tower_shield", 1, "IPPI/PBBP/PBBP/IPPI", 'I', I, 'P', P, 'B', IB),
		plan(4, "thorn_shield", 1, "FCCF/CSSC/CSSC/FCCF", 'F', "fang", 'C', "chitin", 'S', "serpent_scale"),
		plan(4, "frost_shield", 1, "IAAI/ABBA/IABI/ II ", 'I', "minecraft:blue_ice", 'A', "winter_antler", 'B', IB),
		plan(5, "sun_shield", 1, "G G G/ GVG /GVSVG/ GVG /G G G", 'G', "minecraft:gold_block", 'V', "voidsteel_ingot", 'S', "lord_seal"),
		plan(5, "sun_greatsword", 1, "   NG/  NVG/G NV /GGN  /RGG  ", 'N', "minecraft:netherite_ingot", 'V', "voidsteel_ingot", 'G', "minecraft:gold_block", 'R', "lord_seal"),
		plan(5, "heaven_mace", 1, " GMMG/ MSMG/  BMM/ B   /B    ", 'G', "minecraft:gold_block", 'M', "moonsilver_ingot", 'S', "lord_seal", 'B', "minecraft:bone"),
		plan(5, "star_spear", 1, "   PP/  PVP/  BP / B   /B    ", 'P', "prismite", 'V', "lord_seal", 'B', "minecraft:blaze_rod"),
		plan(5, "archon_helmet", 1, "G G G/GVSVG/VHFHV/V   V/     ", 'G', "minecraft:gold_block", 'V', "voidsteel_ingot", 'S', "lord_seal", 'H', "colossus_heart", 'F', "fate_helmet"),
		plan(5, "archon_chestplate", 1, "VG GV/GVSVG/VHFHV/GVSVG/VVVVV", 'G', "minecraft:gold_block", 'V', "voidsteel_ingot", 'S', "lord_seal", 'H', "colossus_heart", 'F', "fate_chestplate"),
		plan(5, "archon_leggings", 1, "VGSGV/VHFHV/VG GV/VG GV/V   V", 'G', "minecraft:gold_block", 'V', "voidsteel_ingot", 'S', "lord_seal", 'H', "colossus_heart", 'F', "fate_leggings"),
		plan(5, "archon_boots", 1, "     /V   V/GSFSG/VH HV/VG GV", 'G', "minecraft:gold_block", 'V', "voidsteel_ingot", 'S', "lord_seal", 'H', "colossus_heart", 'F', "fate_boots"),
		plan(5, "seraph_helmet", 1, "GGGGG/M S M/MHNHM/M   M/     ", 'G', "minecraft:gold_block", 'M', "moonsilver_block", 'S', "lord_seal", 'H', "colossus_heart", 'N', "night_helmet"),
		plan(5, "seraph_chestplate", 1, "WM MW/WMSMW/MHNHM/WMSMW/WGGGW", 'G', "minecraft:gold_block", 'M', "moonsilver_block", 'S', "lord_seal", 'H', "colossus_heart", 'N', "night_chestplate", 'W', "great_feather"),
		plan(5, "seraph_leggings", 1, "MGSGM/MHNHM/MG GM/MG GM/M   M", 'G', "minecraft:gold_block", 'M', "moonsilver_block", 'S', "lord_seal", 'H', "colossus_heart", 'N', "night_leggings"),
		plan(5, "seraph_boots", 1, "     /W   W/GSNSG/MH HM/MG GM", 'G', "minecraft:gold_block", 'M', "moonsilver_block", 'S', "lord_seal", 'H', "colossus_heart", 'N', "night_boots", 'W', "great_feather"),
		plan(4, "jewel_ram_arm", 1, "GIIG/OCCO/ II / OO ", 'G', "old_gear", 'I', IB, 'O', "minecraft:copper_block", 'C', "steam_core"),
		plan(4, "jewel_hook_arm", 1, "GCIG/OIIO/ HH /H  H", 'G', "old_gear", 'I', I, 'O', "minecraft:copper_block", 'C', "steam_core", 'H', "minecraft:chain"),
		plan(4, "jewel_saw_arm", 1, "GCDG/OIID/ IDD/  D ", 'G', "old_gear", 'I', I, 'O', "minecraft:copper_block", 'C', "steam_core", 'D', D),
		plan(4, "jewel_piston_legs", 1, "GCCG/P  P/O  O/II I", 'G', "old_gear", 'I', I, 'O', "minecraft:copper_block", 'C', "steam_core", 'P', "minecraft:piston"),
		plan(4, "jewel_wheel_legs", 1, "GCCG/I  I/O  O/GR G", 'G', "old_gear", 'I', I, 'O', "minecraft:copper_block", 'C', "steam_core", 'R', "minecraft:redstone_block"),
		plan(4, "jewel_steam_heart", 1, "OGGO/GCSG/GCCG/OGGO", 'G', "old_gear", 'O', "minecraft:copper_block", 'C', "steam_core", 'S', "lord_seal"),
		// ---- 2.7
		plan(5, "siege_ram", 1, "PWWWP/L   L/LIIIB/LPPPL/O   O", 'P', P, 'W', W, 'L', L, 'I', L, 'B', IB, 'O', "minecraft:oak_trapdoor"),
		plan(5, "siege_ballista", 1, "SL LS/ SBS /PPIPP/LPPPL/O   O", 'S', "minecraft:string", 'L', L, 'B', "minecraft:crossbow", 'I', IB, 'P', P, 'O', "minecraft:oak_trapdoor"),
		plan(5, "siege_catapult", 1, "  C  /L L L/LPLPL/LSISL/O   O", 'C', "minecraft:cauldron", 'L', L, 'P', P, 'S', "strong_silk", 'I', IB, 'O', "minecraft:oak_trapdoor"),
		plan(4, "war_howdah", 1, "WWWW/L  L/LCCL/PGGP", 'W', W, 'L', L, 'C', "minecraft:crossbow", 'P', P, 'G', "minecraft:gold_block"),
		plan(4, "titan_serum", 1, " GG /IHHI/ISSI/ GG ", 'G', "minecraft:glass", 'I', "ichor", 'H', "venom_heart", 'S', "lord_seal")
	);
	/** The ones this bench can make: the wider one does everything the narrow one does. */
	public static List<Plan> plans(int size) { return size == 5 ? PLANS : PLANS.stream().filter(p -> p.size == 4).toList(); }

	public static Block GREAT, GRAND;
	public static final Map<Integer, Block> KILNS = new java.util.LinkedHashMap<>();
	public static BlockEntityType<KilnEntity> KILN;
	public static ScreenHandlerType<Desk> DESK4, DESK5;
	public static ScreenHandlerType<Hoard> HOARD14, HOARD18;
	private static AbstractBlock.Settings set(MapColor c, float hard, BlockSoundGroup g) { return AbstractBlock.Settings.create().mapColor(c).strength(hard, 6).sounds(g).nonOpaque(); }

	static void register() {
		GREAT = Content.block("great_bench", s -> new Bench(s, 4), set(MapColor.OAK_TAN, 2.5f, BlockSoundGroup.WOOD)); GRAND = Content.block("grand_bench", s -> new Bench(s, 5), set(MapColor.OAK_TAN, 3, BlockSoundGroup.WOOD).luminance(s -> 8));
		KILNS.put(3, Content.block("brisk_furnace", s -> new Kiln(s, 3), set(MapColor.STONE_GRAY, 3.5f, BlockSoundGroup.STONE).requiresTool().luminance(s -> s.get(AbstractFurnaceBlock.LIT) ? 13 : 0))); KILNS.put(8, Content.block("infernal_furnace", s -> new Kiln(s, 8), set(MapColor.BLACK, 5, BlockSoundGroup.NETHERITE).requiresTool().luminance(s -> s.get(AbstractFurnaceBlock.LIT) ? 15 : 0)));
		KILNS.put(101, Content.block("bone_smokehouse", s -> new Kiln(s, 3, 2, 0), set(MapColor.PALE_YELLOW, 3.5f, BlockSoundGroup.BONE).requiresTool().luminance(s -> s.get(AbstractFurnaceBlock.LIT) ? 12 : 0))); KILNS.put(102, Content.block("chitin_forge", s -> new Kiln(s, 3, 1, 15), set(MapColor.BLACK, 4, BlockSoundGroup.NETHERITE).requiresTool().luminance(s -> s.get(AbstractFurnaceBlock.LIT) ? 14 : 0)));
		KILNS.put(103, Content.block("geode_furnace", s -> new Kiln(s, 5, 0, 30), set(MapColor.PURPLE, 4, BlockSoundGroup.AMETHYST_BLOCK).requiresTool().luminance(s -> s.get(AbstractFurnaceBlock.LIT) ? 14 : 5))); KILNS.put(104, Content.block("heart_furnace", s -> new Kiln(s, 16, 0, 60), set(MapColor.DARK_RED, 6, BlockSoundGroup.NETHERITE).requiresTool().luminance(s -> s.get(AbstractFurnaceBlock.LIT) ? 15 : 7)));
		KILN = Registry.register(Registries.BLOCK_ENTITY_TYPE, Arachnophobia.id("kiln"), FabricBlockEntityTypeBuilder.create(KilnEntity::new, KILNS.values().toArray(new Block[0])).build());
		DESK4 = type("great_bench", (id, inv) -> new Desk(4, id, inv, ScreenHandlerContext.EMPTY)); DESK5 = type("grand_bench", (id, inv) -> new Desk(5, id, inv, ScreenHandlerContext.EMPTY));
		HOARD14 = type("hoard_14", (id, inv) -> new Hoard(id, inv, new SimpleInventory(84), null)); HOARD18 = type("hoard_18", (id, inv) -> new Hoard(id, inv, new SimpleInventory(108), null));
		Content.item("master_rune", Item::new, new Item.Settings().rarity(Rarity.RARE)); for (String n : new String[] {"sailcloth", "ship_hull", "ship_cannon"}) Content.item(n, Item::new, new Item.Settings());
		Content.item("quarry_pick", s -> new PickaxeItem(Arsenal.Ore.PRISMITE.tool, 1, -2.8f, s), new Item.Settings().rarity(Rarity.RARE)); Content.item("timber_axe", s -> new AxeItem(Arsenal.Ore.PRISMITE.tool, 6, -3.1f, s), new Item.Settings().rarity(Rarity.RARE));
		PlayerBlockBreakEvents.AFTER.register((w, p, at, s, e) -> { if (!busy && p instanceof ServerPlayerEntity q && !q.isSneaking()) { busy = true; try { more(q, at, s); } finally { busy = false; } } });
	}
	private static <T extends ScreenHandler> ScreenHandlerType<T> type(String n, ScreenHandlerType.Factory<T> f) { return Registry.register(Registries.SCREEN_HANDLER, Arachnophobia.id(n), new ScreenHandlerType<>(f, FeatureFlags.VANILLA_FEATURES)); }

	// ---- tools

	private static boolean busy;
	/** Each further block goes the way the first one went: claims, wear and drops are the game's own. */
	private static void more(ServerPlayerEntity p, BlockPos at, BlockState was) {
		ItemStack tool = p.getMainHandStack(); World w = p.getWorld();
		if (tool.isOf(item("quarry_pick")) && was.isIn(BlockTags.PICKAXE_MINEABLE)) {
			float hard = was.getHardness(w, at); Direction.Axis a = Direction.getFacing(p.getRotationVec(1)).getAxis();
			for (int i = 0; i < 9; i++) {
				if (i == 4) continue; int u = i % 3 - 1, v = i / 3 - 1; BlockPos q = a == Direction.Axis.X ? at.add(0, u, v) : a == Direction.Axis.Y ? at.add(u, 0, v) : at.add(u, v, 0); BlockState s = w.getBlockState(q); float h = s.getHardness(w, q);
				if (h >= 0 && h <= hard + 2 && s.isIn(BlockTags.PICKAXE_MINEABLE) && !s.hasBlockEntity() && tool.isSuitableFor(s)) p.interactionManager.tryBreakBlock(q); if (p.getMainHandStack() != tool || tool.isEmpty()) return;
			}
		} else if ((tool.isOf(item("twin_pick")) || tool.isOf(item("core_pick"))) && was.isIn(BlockTags.PICKAXE_MINEABLE) || tool.isOf(item("quarry_spade")) && was.isIn(BlockTags.SHOVEL_MINEABLE)) {
			boolean two = tool.isOf(item("twin_pick")); var kind = !tool.isOf(item("quarry_spade")) ? BlockTags.PICKAXE_MINEABLE : BlockTags.SHOVEL_MINEABLE; float hard = was.getHardness(w, at); Direction.Axis a = Direction.getFacing(p.getRotationVec(1)).getAxis();
			for (int u = two ? 0 : -1; u <= 1; u++) for (int v = two ? 0 : -1; v <= 1; v++) {
				if (u == 0 && v == 0) continue; BlockPos q = a == Direction.Axis.X ? at.add(0, -v, u) : a == Direction.Axis.Y ? at.add(u, 0, v) : at.add(u, -v, 0); BlockState s = w.getBlockState(q); float h = s.getHardness(w, q);
				if (h >= 0 && h <= hard + 2 && s.isIn(kind) && !s.hasBlockEntity() && (!s.isToolRequired() || tool.isSuitableFor(s))) p.interactionManager.tryBreakBlock(q); if (p.getMainHandStack() != tool || tool.isEmpty()) return;
			}
		} else if (tool.isOf(item("timber_axe")) && was.isIn(BlockTags.LOGS)) {
			java.util.ArrayDeque<BlockPos> next = new java.util.ArrayDeque<>(List.of(at)); java.util.Set<BlockPos> seen = new java.util.HashSet<>(next); int cut = 0;
			while (!next.isEmpty() && cut < 160) for (BlockPos q : BlockPos.iterate(next.peek().add(-1, 0, -1), next.poll().add(1, 1, 1))) if (w.getBlockState(q).isOf(was.getBlock()) && seen.add(q.toImmutable())) { next.add(q.toImmutable()); cut++; p.interactionManager.tryBreakBlock(q.toImmutable()); if (p.getMainHandStack() != tool || tool.isEmpty()) return; }
		}
	}

	// ---- benches

	public static final class Bench extends HorizontalFacingBlock {
		private final int size;
		Bench(Settings s, int size) { super(s); this.size = size; setDefaultState(getDefaultState().with(FACING, Direction.NORTH)); }
		@Override protected MapCodec<? extends HorizontalFacingBlock> getCodec() { return createCodec(s -> new Bench(s, size)); }
		@Override protected void appendProperties(StateManager.Builder<Block, BlockState> b) { b.add(FACING); }
		@Override public BlockState getPlacementState(ItemPlacementContext c) { return getDefaultState().with(FACING, c.getHorizontalPlayerFacing().getOpposite()); }
		@Override protected ActionResult onUse(BlockState s, World w, BlockPos p, PlayerEntity player, BlockHitResult hit) {
			if (!w.isClient) player.openHandledScreen(new SimpleNamedScreenHandlerFactory((id, inv, q) -> new Desk(size, id, inv, ScreenHandlerContext.create(w, p)), Text.translatable(getTranslationKey()))); return ActionResult.SUCCESS;
		}
	}

	/** A grid, a list of plans to the left of it. A button is a plan: the bench lays it out from the bag. Whatever an ordinary bench can do, it can too. */
	public static final class Desk extends ScreenHandler {
		public static final int GX = 118, GY = 20;
		public final int size; public final PlayerInventory bag; private final ScreenHandlerContext at; private boolean laying;
		private final Inventory in, out = new SimpleInventory(1);
		private RecipeEntry<CraftingRecipe> plain; private CraftingRecipeInput.Positioned laid;
		Desk(int size, int id, PlayerInventory inv, ScreenHandlerContext at) {
			super(size == 5 ? DESK5 : DESK4, id); this.size = size; this.at = at; bag = inv;
			in = new SimpleInventory(size * size) { @Override public void markDirty() { super.markDirty(); if (!laying) onContentChanged(this); } };
			int off = (5 - size) * 9; for (int i = 0; i < size * size; i++) addSlot(new Slot(in, i, GX + off + i % size * 18, GY + off + i / size * 18));
			addSlot(new Slot(out, 0, 232, GY + 36) { @Override public boolean canInsert(ItemStack s) { return false; } @Override public void onTakeItem(PlayerEntity p, ItemStack s) { eat(p); super.onTakeItem(p, s); } });
			addPlayerSlots(inv, 48, 132);
		}
		@Override public void onContentChanged(Inventory i) {
			if (i != in) return; if (bag.player.getWorld() instanceof ServerWorld w) out.setStack(0, make(w)); super.onContentChanged(i);
		}
		private ItemStack make(ServerWorld w) {
			plain = null; laid = null; if (in.isEmpty()) return ItemStack.EMPTY;
			for (Plan p : plans(size)) if (p.fits(in, size)) { ItemStack r = p.result(); if (r.getItem() instanceof Satchel.Pack) for (int i = 0; i < in.size(); i++) if (in.getStack(i).getItem() instanceof Satchel.Pack) r.set(DataComponentTypes.CONTAINER, in.getStack(i).get(DataComponentTypes.CONTAINER)); return r; }
			List<ItemStack> all = new ArrayList<>(); for (int i = 0; i < in.size(); i++) all.add(in.getStack(i)); laid = CraftingRecipeInput.createPositioned(size, size, all);
			var found = w.getRecipeManager().getFirstMatch(RecipeType.CRAFTING, laid.input(), w); if (found.isEmpty()) return ItemStack.EMPTY; plain = found.get(); return plain.value().craft(laid.input(), w.getRegistryManager());
		}
		/** What it was made of is gone, buckets and bottles come back. */
		private void eat(PlayerEntity p) {
			if (!(p.getWorld() instanceof ServerWorld w)) return; laying = true;
			if (plain == null) for (int i = 0; i < in.size(); i++) in.getStack(i).decrement(1);
			else {
				DefaultedList<ItemStack> left = plain.value().getRecipeRemainders(laid.input()); int wide = laid.input().getWidth(), high = laid.input().getHeight();
				for (int y = 0; y < high; y++) for (int x = 0; x < wide; x++) { int i = (laid.top() + y) * size + laid.left() + x; in.getStack(i).decrement(1); ItemStack r = left.get(y * wide + x); if (r.isEmpty()) continue; if (in.getStack(i).isEmpty()) in.setStack(i, r); else p.getInventory().offerOrDrop(r); }
			}
			laying = false; in.markDirty(); at.run((q, b) -> { q.playSound(null, b, SoundEvents.BLOCK_SMITHING_TABLE_USE, SoundCategory.BLOCKS, .7f, 1.1f); w.spawnParticles(ParticleTypes.WAX_OFF, b.getX() + .5, b.getY() + 1.1, b.getZ() + .5, 8, .4, .1, .4, .1); });
		}
		@Override public boolean onButtonClick(PlayerEntity p, int n) {
			List<Plan> all = plans(size); if (n < 0 || n >= all.size() || !(p.getWorld() instanceof ServerWorld)) return false; Plan j = all.get(n); laying = true;
			for (int i = 0; i < in.size(); i++) if (!in.getStack(i).isEmpty()) p.getInventory().offerOrDrop(in.removeStack(i));
			if (can(p.getInventory(), j)) for (int i = 0; i < j.size * j.size; i++) { String need = j.at(i); if (need == null) continue; int from = find(p.getInventory(), need); if (from >= 0) in.setStack(i / j.size * size + i % j.size, p.getInventory().removeStack(from, 1)); }
			laying = false; in.markDirty(); sendContentUpdates(); return true;
		}
		private static int find(PlayerInventory v, String need) { for (int i = 0; i < v.main.size(); i++) if (!v.main.get(i).isEmpty() && is(v.main.get(i), need)) return i; return -1; }
		/** Is there enough of everything? */
		public static boolean can(PlayerInventory v, Plan j) {
			Map<String, Integer> n = new HashMap<>(); for (int i = 0; i < j.size * j.size; i++) if (j.at(i) != null) n.merge(j.at(i), 1, Integer::sum);
			for (var e : n.entrySet()) { int have = 0; for (ItemStack s : v.main) if (!s.isEmpty() && is(s, e.getKey())) have += s.getCount(); if (have < e.getValue()) return false; } return true;
		}
		@Override public boolean canUse(PlayerEntity p) { return canUse(at, p, size == 5 ? GRAND : GREAT); }
		@Override public boolean canInsertIntoSlot(ItemStack s, Slot slot) { return slot.inventory != out && super.canInsertIntoSlot(s, slot); }
		@Override public void onClosed(PlayerEntity p) { super.onClosed(p); at.run((w, b) -> dropInventory(p, in)); }
		@Override public ItemStack quickMove(PlayerEntity p, int n) {
			Slot slot = slots.get(n); if (!slot.hasStack()) return ItemStack.EMPTY; int cells = size * size; ItemStack s = slot.getStack(), was = s.copy();
			if (n == cells) { s.getItem().onCraftByPlayer(s, p.getWorld(), p); if (!insertItem(s, cells + 1, slots.size(), true)) return ItemStack.EMPTY; slot.onQuickTransfer(s, was); }
			else if (n < cells ? !insertItem(s, cells + 1, slots.size(), false) : !insertItem(s, 0, cells, false)) return ItemStack.EMPTY;
			if (s.isEmpty()) slot.setStack(ItemStack.EMPTY); else slot.markDirty(); if (s.getCount() == was.getCount()) return ItemStack.EMPTY;
			slot.onTakeItem(p, s); if (n == cells) p.dropItem(s, false); return was;
		}
	}

	// ---- furnaces

	/** Everything a furnace does, so many times a tick: the fuel lasts for as many things as ever. */
	public static final class Kiln extends AbstractFurnaceBlock {
		/** kind: 0 everything, 1 ores and metal, 2 food. gift: in so many of a hundred an ore gives one more. */
		final int haste, kind, gift;
		Kiln(Settings s, int haste) { this(s, haste, 0, 0); }
		Kiln(Settings s, int haste, int kind, int gift) { super(s); this.haste = haste; this.kind = kind; this.gift = gift; }
		@Override protected MapCodec<? extends AbstractFurnaceBlock> getCodec() { return createCodec(s -> new Kiln(s, haste, kind, gift)); }
		@Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new KilnEntity(p, s); }
		@Override protected void openScreen(World w, BlockPos p, PlayerEntity player) { if (w.getBlockEntity(p) instanceof KilnEntity k) player.openHandledScreen(k); }
		@Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> t) {
			return world instanceof ServerWorld w ? validateTicker(t, KILN, (a, p, s, k) -> { for (int i = 0; i < haste && !k.isRemoved(); i++) k.work(w, p); }) : null;
		}
		@Override public void randomDisplayTick(BlockState s, World w, BlockPos p, net.minecraft.util.math.random.Random r) {
			if (!s.get(LIT)) return; Direction d = s.get(FACING); double x = p.getX() + .5, z = p.getZ() + .5; if (r.nextInt(10) == 0) w.playSound(x, p.getY(), z, SoundEvents.BLOCK_FURNACE_FIRE_CRACKLE, SoundCategory.BLOCKS, 1, haste > 3 ? .7f : 1, false);
			w.addParticle(ParticleTypes.SMOKE, x, p.getY() + 1.35, z, 0, .03, 0); w.addParticle(haste > 3 ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME, x + d.getOffsetX() * .56 + (r.nextDouble() - .5) * .5 * Math.abs(d.getOffsetZ()), p.getY() + .1 + r.nextDouble() * .3, z + d.getOffsetZ() * .56 + (r.nextDouble() - .5) * .5 * Math.abs(d.getOffsetX()), 0, 0, 0);
		}
	}
	public static final class KilnEntity extends AbstractFurnaceBlockEntity {
		public KilnEntity(BlockPos p, BlockState s) { super(KILN, p, s, kind(s) == 1 ? RecipeType.BLASTING : kind(s) == 2 ? RecipeType.SMOKING : RecipeType.SMELTING); }
		private static int kind(BlockState s) { return s.getBlock() instanceof Kiln k ? k.kind : 0; }
		void work(ServerWorld w, BlockPos p) {
			int gift = getCachedState().getBlock() instanceof Kiln k ? k.gift : 0; ItemStack in = getStack(0); boolean ore = gift > 0 && !in.isEmpty() && Registries.ITEM.getId(in.getItem()).getPath().matches("raw_.*|.*_ore"); int had = getStack(2).getCount();
			AbstractFurnaceBlockEntity.tick(w, p, w.getBlockState(p), this); ItemStack out = getStack(2); if (ore && out.getCount() > had && out.getCount() < out.getMaxCount() && w.random.nextInt(100) < gift) { out.increment(1); w.spawnParticles(ParticleTypes.WAX_ON, p.getX() + .5, p.getY() + 1.1, p.getZ() + .5, 6, .3, .1, .3, .1); }
		}
		@Override protected int getFuelTime(net.minecraft.item.FuelRegistry r, ItemStack s) { return super.getFuelTime(r, s) / (kind(getCachedState()) == 0 ? 1 : 2); }
		@Override protected Text getContainerName() { return Text.translatable(getCachedState().getBlock().getTranslationKey()); }
		@Override protected ScreenHandler createScreenHandler(int id, PlayerInventory inv) { return switch (kind(getCachedState())) { case 1 -> new net.minecraft.screen.BlastFurnaceScreenHandler(id, inv, this, propertyDelegate); case 2 -> new net.minecraft.screen.SmokerScreenHandler(id, inv, this, propertyDelegate); default -> new FurnaceScreenHandler(id, inv, this, propertyDelegate); }; }
	}

	// ---- large boxes

	/** Two great boxes side by side are read like a book: one half at a time. */
	static final class Leaf implements Inventory {
		final Inventory all; int page; Leaf(Inventory all) { this.all = all; }
		private int at(int i) { return page * size() + i; }
		@Override public int size() { return all.size() / 2; } @Override public boolean isEmpty() { return all.isEmpty(); } @Override public ItemStack getStack(int i) { return all.getStack(at(i)); } @Override public ItemStack removeStack(int i, int n) { return all.removeStack(at(i), n); } @Override public ItemStack removeStack(int i) { return all.removeStack(at(i)); }
		@Override public void setStack(int i, ItemStack s) { all.setStack(at(i), s); } @Override public void markDirty() { all.markDirty(); } @Override public boolean canPlayerUse(PlayerEntity p) { return all.canPlayerUse(p); } @Override public void onOpen(PlayerEntity p) { all.onOpen(p); } @Override public void onClose(PlayerEntity p) { all.onClose(p); } @Override public void clear() { all.clear(); }
	}

	/** Six rows of fourteen or eighteen. With a bag: nobody moves the bag he is looking into, nor puts a bag into a bag. */
	public static final class Hoard extends ScreenHandler {
		public final int wide; private final Inventory in; private final ItemStack held;
		Hoard(int id, PlayerInventory inv, Inventory in, ItemStack held) {
			super(in.size() == 108 ? HOARD18 : HOARD14, id); wide = in.size() / 6; this.in = in; this.held = held; in.onOpen(inv.player); leaf = new net.minecraft.screen.ArrayPropertyDelegate(2); if (in instanceof Leaf) leaf.set(0, 1); addProperties(leaf);
			for (int i = 0; i < in.size(); i++) addSlot(new Slot(in, i, 8 + i % wide * 18, 18 + i / wide * 18) { @Override public boolean canInsert(ItemStack s) { return !Ware.full(s) && (held == null || s.getItem().canBeNested()); } });
			addPlayerSlots(inv, 8 + (wide - 9) * 9, 140);
		}
		private final net.minecraft.screen.PropertyDelegate leaf;
		/** Which half is open, -1: there is only one. */
		public int page() { return leaf.get(0) == 0 ? -1 : leaf.get(1); }
		@Override public boolean onButtonClick(PlayerEntity p, int id) { if (!(in instanceof Leaf l) || id < 0 || id > 1) return false; l.page = id; leaf.set(1, id); sendContentUpdates(); return true; }
		public Inventory inside() { return in instanceof Leaf l ? l.all : in; }
		@Override public boolean canUse(PlayerEntity p) { if (held == null) return in.canPlayerUse(p); if (Satchel.reach(held, p)) return true; for (int i = 0; i < p.getInventory().size(); i++) if (p.getInventory().getStack(i) == held) return true; return false; }
		@Override public void onSlotClick(int slot, int button, SlotActionType action, PlayerEntity p) {
			if (held != null && (slot >= 0 && slot < slots.size() && slots.get(slot).getStack() == held || action == SlotActionType.SWAP && button >= 0 && button <= PlayerInventory.OFF_HAND_SLOT && p.getInventory().getStack(button) == held)) { syncState(); return; }
			super.onSlotClick(slot, button, action, p);
		}
		@Override public void onClosed(PlayerEntity p) { super.onClosed(p); in.onClose(p); }
		@Override public ItemStack quickMove(PlayerEntity p, int n) {
			Slot slot = slots.get(n); if (!slot.hasStack()) return ItemStack.EMPTY; ItemStack s = slot.getStack(), was = s.copy(); int k = in.size();
			if (n < k ? !insertItem(s, k, slots.size(), true) : !insertItem(s, 0, k, false)) return ItemStack.EMPTY; if (s.isEmpty()) slot.setStack(ItemStack.EMPTY); else slot.markDirty(); return was;
		}
	}
}
