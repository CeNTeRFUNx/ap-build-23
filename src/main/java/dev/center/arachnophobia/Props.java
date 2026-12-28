package dev.center.arachnophobia;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/** Furniture of the dungeons: statues, coffins, chandeliers, engines of torture. The models are drawn by tools/props.py. */
public final class Props {
	private Props() { }
	/** how: floor, wall or hang. shape: sixteenths of a block, front to the north. puff: where the flames are. */
	private record Row(String name, String how, int light, double[] shape, String puff, String sound) { }
	private static final Row[] ROWS = {
		// rows
		new Row("bone_candelabra", "floor", 13, new double[] {4, 0, 4, 12, 16, 12}, "candle3", "bone"),
		new Row("brazier", "floor", 15, new double[] {2, 0, 2, 14, 14, 14}, "fire", "metal"),
		new Row("bone_chandelier", "hang", 15, new double[] {2, 0, 2, 14, 16, 14}, "chandelier", "bone"),
		new Row("web_lantern", "hang", 14, new double[] {4, 0, 4, 12, 16, 12}, "", "wool"),
		new Row("bone_sconce", "wall", 13, new double[] {4, 2, 8, 12, 14, 16}, "sconce", "bone"),
		new Row("soul_censer", "hang", 10, new double[] {4, 0, 4, 12, 16, 12}, "soul", "metal"),
		new Row("sarcophagus", "floor", 0, new double[] {0, 0, 0, 16, 13, 16}, "", "stone"),
		new Row("standing_coffin", "floor", 0, new double[] {1, 0, 6, 15, 16, 16}, "", "wood"),
		new Row("skull_pile", "floor", 0, new double[] {1, 0, 1, 15, 10, 15}, "", "bone"),
		new Row("hanged_bones", "hang", 0, new double[] {3, 0, 5, 13, 16, 11}, "", "bone"),
		new Row("hanging_cage", "hang", 0, new double[] {1, 0, 1, 15, 16, 15}, "", "metal"),
		new Row("grave_cross", "floor", 0, new double[] {3, 0, 3, 13, 14, 13}, "", "stone"),
		new Row("iron_maiden", "floor", 0, new double[] {1, 0, 6, 15, 16, 16}, "", "metal"),
		new Row("torture_rack", "floor", 0, new double[] {0, 0, 0, 16, 11, 16}, "", "wood"),
		new Row("meat_hooks", "hang", 0, new double[] {1, 0, 5, 15, 16, 11}, "", "metal"),
		new Row("stocks", "floor", 0, new double[] {0, 0, 5, 16, 16, 11}, "", "wood"),
		new Row("shackles", "wall", 0, new double[] {2, 0, 12, 14, 16, 16}, "", "metal"),
		new Row("web_idol", "floor", 5, new double[] {1, 0, 1, 15, 16, 15}, "", "stone"),
		new Row("weeping_statue", "floor", 0, new double[] {2, 0, 2, 14, 16, 14}, "", "stone"),
		new Row("knight_statue", "floor", 0, new double[] {2, 0, 2, 14, 16, 14}, "", "stone"),
		new Row("gargoyle_statue", "floor", 0, new double[] {2, 0, 2, 14, 16, 14}, "", "stone"),
		new Row("bone_throne", "floor", 0, new double[] {0, 0, 0, 16, 14, 16}, "", "bone"),
		new Row("ritual_table", "floor", 8, new double[] {0, 0, 0, 16, 13, 16}, "table", "stone"),
		new Row("urn", "floor", 0, new double[] {3, 0, 3, 13, 13, 13}, "", "pot"),
		new Row("tall_urn", "floor", 0, new double[] {3, 0, 3, 13, 16, 13}, "", "pot"),
		new Row("old_crate", "floor", 0, new double[] {1, 0, 1, 15, 14, 15}, "", "wood"),
		new Row("book_pile", "floor", 6, new double[] {1, 0, 1, 15, 11, 15}, "books", "wool"),
		new Row("alchemy_set", "floor", 7, new double[] {0, 0, 1, 16, 13, 15}, "alchemy", "wood"),
		new Row("weapon_rack", "floor", 0, new double[] {0, 0, 10, 16, 16, 16}, "", "wood"),
		new Row("dusty_mirror", "floor", 0, new double[] {1, 0, 8, 15, 16, 14}, "", "glass"),
		new Row("tapestry", "wall", 0, new double[] {1, 0, 14, 15, 16, 16}, "", "wool"),
		new Row("beast_trophy", "wall", 0, new double[] {3, 1, 9, 13, 14, 16}, "", "wood"),
		new Row("crossed_blades", "wall", 0, new double[] {2, 1, 13, 14, 15, 16}, "", "metal"),
		new Row("crystal_cluster_big", "floor", 9, new double[] {2, 0, 2, 14, 16, 14}, "", "glass"),
		new Row("egg_clutch", "floor", 4, new double[] {1, 0, 1, 15, 7, 15}, "", "wool"),
		new Row("stone_well_mouth", "floor", 0, new double[] {0, 0, 0, 16, 2.4, 16}, "", "stone"),
		new Row("honey_ant", "hang", 13, new double[] {3, 0, 3, 13, 16, 13}, "", "wool"),
		new Row("larva_cradle", "floor", 3, new double[] {0, 0, 2, 16, 8, 14}, "", "wool"),
		new Row("scent_brazier", "floor", 14, new double[] {2, 0, 2, 14, 14, 14}, "fire", "stone"),
		new Row("leaf_stack", "floor", 0, new double[] {1, 0, 1, 15, 10, 15}, "", "wool"),
		new Row("jaw_rack", "floor", 0, new double[] {0, 0, 9, 16, 16, 15}, "", "bone"),
		new Row("mushroom_bed", "floor", 5, new double[] {0, 0, 0, 16, 6, 16}, "", "wool"),
		new Row("swarm_idol", "floor", 8, new double[] {1, 0, 1, 15, 16, 15}, "", "stone"),
		new Row("comb_banner", "wall", 9, new double[] {1, 0, 13, 15, 16, 16}, "", "wool"),
		new Row("wing_banner", "wall", 0, new double[] {0, 0, 14, 16, 16, 16}, "", "wool"),
		new Row("chrysalis_lamp", "hang", 14, new double[] {4, 0, 4, 12, 16, 12}, "", "wool"),
		new Row("nectar_cup", "floor", 9, new double[] {3, 0, 3, 13, 14, 13}, "", "wool"),
		new Row("pollen_harp", "floor", 0, new double[] {1, 0, 4, 15, 16, 12}, "", "wool"),
		new Row("moth_mirror", "floor", 0, new double[] {2, 0, 7, 14, 16, 14}, "", "glass"),
		new Row("silk_loom", "floor", 0, new double[] {0, 0, 2, 16, 16, 14}, "", "wood"),
		new Row("moon_idol", "floor", 8, new double[] {2, 0, 2, 14, 16, 14}, "", "wool"),
		new Row("mantis_mask", "wall", 7, new double[] {2, 0, 10, 14, 16, 16}, "", "bone"),
		new Row("blade_tree", "floor", 0, new double[] {3, 0, 3, 13, 16, 13}, "", "metal"),
		new Row("orchid_shrine", "floor", 0, new double[] {3, 0, 3, 13, 14, 13}, "", "wool"),
		new Row("duel_dummy", "floor", 0, new double[] {3, 0, 3, 13, 16, 13}, "", "wool"),
		new Row("jade_gong", "floor", 0, new double[] {0, 0, 6, 16, 16, 10}, "", "metal"),
		new Row("oothec_lamp", "hang", 14, new double[] {4, 0, 4, 12, 16, 12}, "", "wool"),
		new Row("scroll_nest", "floor", 0, new double[] {0, 0, 8, 16, 16, 16}, "", "wood"),
		new Row("leg_candelabra", "floor", 14, new double[] {4, 0, 4, 12, 16, 12}, "candle3", "bone"),
		new Row("segment_drum", "floor", 0, new double[] {1, 0, 1, 15, 12, 15}, "", "bone"),
		new Row("claw_trophy", "wall", 0, new double[] {3, 0, 10, 13, 15, 16}, "", "bone"),
		new Row("venom_vat", "floor", 10, new double[] {1, 0, 1, 15, 13, 15}, "alchemy", "metal"),
		new Row("molt_husk", "floor", 0, new double[] {2, 0, 3, 14, 16, 13}, "", "bone"),
		new Row("hanging_leg", "hang", 0, new double[] {0, 0, 5, 16, 16, 11}, "", "bone"),
		new Row("serpent_idol", "floor", 9, new double[] {1, 0, 1, 15, 16, 15}, "", "stone"),
		new Row("egg_basket", "floor", 0, new double[] {1, 0, 1, 15, 11, 15}, "", "wool"),
		new Row("coil_lamp", "floor", 14, new double[] {4, 0, 4, 12, 16, 12}, "", "stone"),
		new Row("hoard", "floor", 0, new double[] {1, 0, 1, 15, 8, 15}, "", "metal"),
		new Row("skin_curtain", "wall", 0, new double[] {0, 0, 14, 16, 16, 16}, "", "wool"),
		new Row("fang_gate", "wall", 4, new double[] {1, 0, 11, 15, 14, 16}, "", "bone"),
		new Row("venom_fount", "floor", 11, new double[] {0, 0, 0, 16, 15, 16}, "", "stone"),
		new Row("street_lamp", "floor", 15, new double[] {5, 0, 5, 11, 16, 11}, "", "metal"),
		new Row("wood_lamp", "floor", 15, new double[] {5, 0, 5, 11, 16, 11}, "", "wood"),
		new Row("flower_cart", "floor", 0, new double[] {0, 0, 0, 16, 12, 16}, "", "wood"),
		new Row("king_lock", "floor", 6, new double[] {2, 0, 2, 14, 16, 14}, "", "metal"),
		new Row("hay_cart", "floor", 0, new double[] {0, 0, 0, 16, 16, 16}, "", "wood"),
		new Row("fruit_crate", "floor", 0, new double[] {1, 0, 1, 15, 9, 15}, "", "wood"),
		new Row("veg_crate", "floor", 0, new double[] {1, 0, 1, 15, 10, 15}, "", "wood"),
		new Row("grain_sacks", "floor", 0, new double[] {1, 0, 1, 15, 9, 15}, "", "wool"),
		new Row("signpost", "floor", 0, new double[] {5, 0, 5, 11, 16, 11}, "", "wood"),
		new Row("garden_bench", "floor", 0, new double[] {0, 0, 3, 16, 8, 13}, "", "wood"),
		new Row("hand_pump", "floor", 0, new double[] {1, 0, 0, 15, 14, 15}, "", "metal"),
		new Row("wood_pile", "floor", 0, new double[] {0, 0, 0, 16, 12, 16}, "", "wood"),
		new Row("bird_house", "floor", 0, new double[] {6, 0, 6, 10, 16, 10}, "", "wood"),
		new Row("barrel_planter", "floor", 0, new double[] {2, 0, 2, 14, 12, 14}, "", "wood"),
		new Row("window_box", "wall", 0, new double[] {0, 2, 10, 16, 12, 16}, "", "wood"),
		new Row("shop_sign", "wall", 0, new double[] {6, 1, 0, 10, 14, 16}, "", "wood"),
		new Row("buckets", "floor", 0, new double[] {1, 0, 3, 15, 8, 13}, "", "wood"),
		new Row("straw_skep", "floor", 0, new double[] {1, 0, 1, 15, 13, 15}, "", "wool"),
		new Row("cat_bed", "floor", 0, new double[] {0, 0, 0, 16, 4, 16}, "", "wool"),
		new Row("scratching_post", "floor", 0, new double[] {1, 0, 1, 15, 16, 15}, "", "wool"),
		new Row("cat_bowls", "floor", 0, new double[] {1, 0, 5, 15, 3, 11}, "", "wood"),
		new Row("yarn_basket", "floor", 0, new double[] {2, 0, 2, 14, 9, 14}, "", "wool"),
		new Row("water_jugs", "floor", 0, new double[] {1, 0, 2, 15, 11, 15}, "", "pot"),
		new Row("spice_sacks", "floor", 0, new double[] {0, 0, 0, 16, 8, 16}, "", "wool"),
		new Row("rug_rolls", "floor", 0, new double[] {0, 0, 2, 16, 9, 16}, "", "wool"),
		new Row("incense_burner", "floor", 7, new double[] {4, 0, 4, 12, 14, 12}, "sconce", "metal"),
		new Row("fish_rack", "floor", 0, new double[] {0, 0, 3, 16, 16, 13}, "", "wood"),
		new Row("fish_trap", "floor", 0, new double[] {1, 0, 2, 15, 9, 14}, "", "wood"),
		new Row("oars", "wall", 0, new double[] {2, 0, 12, 14, 16, 16}, "", "wood"),
		new Row("net_floats", "wall", 0, new double[] {0, 0, 13, 16, 16, 16}, "", "wool"),
		new Row("fur_rug", "floor", 0, new double[] {0, 0, 0, 16, 1, 16}, "", "wool"),
		new Row("round_shield", "wall", 0, new double[] {1, 1, 13, 15, 15, 16}, "", "wood"),
		new Row("sled", "floor", 0, new double[] {1, 0, 0, 15, 10, 16}, "", "wood"),
		new Row("ale_keg", "floor", 0, new double[] {1, 0, 1, 15, 14, 15}, "", "wood"),
		new Row("tea_table", "floor", 0, new double[] {1, 0, 1, 15, 10, 15}, "", "wood"),
		new Row("kitchen_shelf", "wall", 0, new double[] {0, 0, 9, 16, 16, 16}, "", "wood"),
		new Row("drying_herbs", "hang", 0, new double[] {0, 3, 5, 16, 16, 11}, "", "wool"),
		new Row("hanging_pots", "hang", 0, new double[] {0, 3, 4, 16, 16, 12}, "", "metal"),
		new Row("wall_clock", "wall", 0, new double[] {3, 1, 12, 13, 16, 16}, "", "wood"),
		new Row("iron_stove", "floor", 9, new double[] {1, 0, 1, 15, 16, 15}, "", "metal"),
		new Row("spinning_wheel", "floor", 0, new double[] {1, 0, 5, 15, 16, 11}, "", "wood"),
		new Row("notice_board", "floor", 0, new double[] {0, 0, 6, 16, 16, 10}, "", "wood"),
		new Row("claw_marks", "wall", 0, new double[] {1, 1, 15.6, 15, 15, 16}, "", "stone"),
		new Row("spider_tracks", "floor", 0, new double[] {0, 0, 0, 16, 0.3, 16}, "", "wool"),
		new Row("war_table", "floor", 8, new double[] {0, 0, 0, 16, 13, 16}, "", "wood"),
		new Row("fate_spindle", "floor", 9, new double[] {3, 0, 3, 13, 16, 13}, "", "wood"),
		new Row("ballista", "floor", 0, new double[] {2, 0, 0, 14, 14, 16}, "", "wood")
		// end
	};
	public static final Map<String, Block> ALL = new LinkedHashMap<>();
	static List<Block> register() {
		for (Row r : ROWS) {
			BlockSoundGroup g = switch (r.sound) { case "bone" -> BlockSoundGroup.BONE; case "metal" -> BlockSoundGroup.CHAIN; case "wool" -> BlockSoundGroup.WOOL; case "wood" -> BlockSoundGroup.WOOD; case "glass" -> BlockSoundGroup.AMETHYST_BLOCK; case "pot" -> BlockSoundGroup.DECORATED_POT; default -> BlockSoundGroup.DEEPSLATE_BRICKS; };
			ALL.put(r.name, Content.block(r.name, s -> r.name.equals("sarcophagus") || r.name.equals("standing_coffin") ? new Tomb(s, r) : r.name.equals("signpost") ? new Sign(s, r) : r.name.equals("king_lock") ? new Lock(s, r) : r.name.equals("notice_board") ? new Board(s, r) : r.name.equals("war_table") ? new Table(s, r) : new Prop(s, r), AbstractBlock.Settings.create().mapColor(MapColor.STONE_GRAY).strength(r.sound.equals("pot") ? .2f : 1.4f, r.sound.equals("pot") ? .2f : 5).sounds(g).nonOpaque().luminance(s -> r.light).pistonBehavior(PistonBehavior.DESTROY)));
		}
		return new ArrayList<>(ALL.values());
	}

	public static class Prop extends Block {
		public static final EnumProperty<Direction> FACING = Properties.HORIZONTAL_FACING;
		private final VoxelShape[] shapes = new VoxelShape[4];
		final Row row;
		Prop(Settings s, Row r) {
			super(s); row = r; double[] q = r.shape;
			for (int i = 0; i < 4; i++) { shapes[i] = VoxelShapes.cuboid(q[0] / 16, q[1] / 16, q[2] / 16, q[3] / 16, q[4] / 16, q[5] / 16); q = new double[] {16 - q[5], q[1], q[0], 16 - q[2], q[4], q[3]}; } // north, east, south, west
			setDefaultState(getDefaultState().with(FACING, Direction.NORTH));
		}
		@Override protected void appendProperties(StateManager.Builder<Block, BlockState> b) { b.add(FACING); }
		private VoxelShape shape(BlockState s) { return shapes[switch (s.get(FACING)) { case EAST -> 1; case SOUTH -> 2; case WEST -> 3; default -> 0; }]; }
		@Override protected VoxelShape getOutlineShape(BlockState s, BlockView w, BlockPos p, ShapeContext c) { return shape(s); }
		@Override protected VoxelShape getCollisionShape(BlockState s, BlockView w, BlockPos p, ShapeContext c) { return row.how.equals("floor") ? shape(s) : VoxelShapes.empty(); }
		@Override public BlockState getPlacementState(ItemPlacementContext c) {
			Direction side = c.getSide(); if (row.how.equals("wall") && side.getAxis().isHorizontal()) return getDefaultState().with(FACING, side);
			return getDefaultState().with(FACING, c.getHorizontalPlayerFacing().getOpposite());
		}
		@Override protected BlockState rotate(BlockState s, BlockRotation r) { return s.with(FACING, r.rotate(s.get(FACING))); }
		@Override protected BlockState mirror(BlockState s, BlockMirror m) { return s.rotate(m.getRotation(s.get(FACING))); }
		@Override protected float getAmbientOcclusionLightLevel(BlockState s, BlockView w, BlockPos p) { return 1; }

		@Override
		public void randomDisplayTick(BlockState s, World w, BlockPos p, Random r) {
			ParticleEffect f = ParticleTypes.SMALL_FLAME;
			switch (row.puff) { // coordinates in the model's own sixteenths, the front looks at -z
				case "candle3" -> { puff(w, p, s, 0, 28.6, 0, f); puff(w, p, s, -6.6, 24, 0, f); puff(w, p, s, 6.6, 24.6, 0, f); }
				case "chandelier" -> { int k = r.nextInt(4); puff(w, p, s, new double[] {-12, 12, 0, 0}[k], 8, new double[] {0, 0, -12, 12}[k], f); puff(w, p, s, new double[] {-6.5, 6.5, 0, 0}[k], 8.6, new double[] {0, 0, 6.5, -6.5}[k], f); }
				case "sconce" -> puff(w, p, s, 0, 15.4, 1.4, f);
				case "fire" -> { for (int i = 0; i < 3; i++) puff(w, p, s, r.nextDouble() * 7 - 3.5, 15, r.nextDouble() * 7 - 3.5, i == 0 ? ParticleTypes.SMOKE : ParticleTypes.FLAME); if (r.nextInt(18) == 0) w.playSound(p.getX() + .5, p.getY() + .5, p.getZ() + .5, net.minecraft.sound.SoundEvents.BLOCK_CAMPFIRE_CRACKLE, SoundCategory.BLOCKS, .6f, r.nextFloat() * .5f + .7f, false); }
				case "soul" -> { if (r.nextInt(3) == 0) puff(w, p, s, 0, 7, 0, ParticleTypes.SOUL); puff(w, p, s, r.nextDouble() * 4 - 2, 7, 0, ParticleTypes.WHITE_ASH); }
				case "table" -> { puff(w, p, s, 5.4, 17.4, -5.4, f); puff(w, p, s, 5.4, 16.4, 5, f); }
				case "books" -> puff(w, p, s, 5.4, 7, 3.6, f);
				case "alchemy" -> { if (r.nextInt(3) == 0) puff(w, p, s, -4.2, 20, -1.8, ParticleTypes.WITCH); if (r.nextInt(4) == 0) puff(w, p, s, .7, 20, 2.7, ParticleTypes.SMOKE); }
				default -> { }
			}
		}
		private static void puff(World w, BlockPos p, BlockState s, double x, double y, double z, ParticleEffect f) { Vec3d v = switch (s.get(FACING)) { case EAST -> new Vec3d(-z, y, x); case SOUTH -> new Vec3d(-x, y, -z); case WEST -> new Vec3d(z, y, -x); default -> new Vec3d(x, y, z); }; w.addParticle(f, p.getX() + .5 + v.x / 16, p.getY() + v.y / 16, p.getZ() + .5 + v.z / 16, 0, 0, 0); }
	}

	/** The post of a village tells where the nearest evil place is. */
	public static class Sign extends Prop {
		private static final net.minecraft.registry.tag.TagKey<net.minecraft.world.gen.structure.Structure> FEARED = net.minecraft.registry.tag.TagKey.of(net.minecraft.registry.RegistryKeys.STRUCTURE, Arachnophobia.id("feared"));
		Sign(Settings s, Row r) { super(s, r); }
		@Override protected net.minecraft.util.ActionResult onUse(BlockState s, World world, BlockPos p, net.minecraft.entity.player.PlayerEntity user, net.minecraft.util.hit.BlockHitResult hit) {
			if (!(world instanceof net.minecraft.server.world.ServerWorld w)) return net.minecraft.util.ActionResult.SUCCESS;
			if (user.getItemCooldownManager().isCoolingDown(new net.minecraft.item.ItemStack(this))) return net.minecraft.util.ActionResult.CONSUME; user.getItemCooldownManager().set(new net.minecraft.item.ItemStack(this), 60); // the search is not free
			var list = w.getRegistryManager().getOrThrow(net.minecraft.registry.RegistryKeys.STRUCTURE).getOptional(FEARED); var at = list.isEmpty() ? null : w.getChunkManager().getChunkGenerator().locateStructure(w, list.get(), p, 30, false);
			if (at == null) { user.sendMessage(net.minecraft.text.Text.translatable("message.arachnophobia_nightmare.sign_none"), true); return net.minecraft.util.ActionResult.SUCCESS; }
			int dx = at.getFirst().getX() - p.getX(), dz = at.getFirst().getZ() - p.getZ(), way = Math.floorMod((int) Math.round(Math.atan2(dx, -dz) / Math.PI * 4), 8); var id = at.getSecond().getKey().orElseThrow().getValue();
			user.sendMessage(net.minecraft.text.Text.translatable("message.arachnophobia_nightmare.sign", net.minecraft.text.Text.translatable(id.toTranslationKey("structure")), Math.round(Math.hypot(dx, dz) / 10) * 10, net.minecraft.text.Text.translatable("way.arachnophobia_nightmare." + way)), false);
			w.playSound(null, p, net.minecraft.sound.SoundEvents.ITEM_BOOK_PAGE_TURN, SoundCategory.BLOCKS, 1, .9f); return net.minecraft.util.ActionResult.SUCCESS;
		}
	}

	/** Where a village writes down what it needs. Somebody has to live near it. */
	public static class Board extends Prop {
		Board(Settings s, Row r) { super(s, r); }
		@Override protected ActionResult onUse(BlockState s, World world, BlockPos p, net.minecraft.entity.player.PlayerEntity user, BlockHitResult hit) {
			if (!(user instanceof ServerPlayerEntity q)) return ActionResult.SUCCESS;
			if (q.getServerWorld().getEntitiesByClass(net.minecraft.entity.LivingEntity.class, new net.minecraft.util.math.Box(p).expand(48, 20, 48), e -> e.isAlive() && (e instanceof Folk || e instanceof net.minecraft.entity.passive.VillagerEntity)).isEmpty()) { user.sendMessage(net.minecraft.text.Text.translatable("message.arachnophobia_nightmare.board_empty"), true); return ActionResult.SUCCESS; }
			if (Folk.fame(q) <= -10) { user.sendMessage(net.minecraft.text.Text.translatable("message.arachnophobia_nightmare.board_foe"), true); return ActionResult.SUCCESS; }
			Tasks.show(q, p); world.playSound(null, p, net.minecraft.sound.SoundEvents.ITEM_BOOK_PAGE_TURN, SoundCategory.BLOCKS, 1, .8f); return ActionResult.SUCCESS;
		}
	}

	/** From here an outpost is made into a fortress. */
	public static class Table extends Prop {
		Table(Settings s, Row r) { super(s, r); }
		@Override protected ActionResult onUse(BlockState s, World world, BlockPos p, PlayerEntity user, BlockHitResult hit) { if (user instanceof ServerPlayerEntity q) War.show(q, p); return ActionResult.SUCCESS; }
	}

	/** What holds the king. It wants three seals. */
	public static class Lock extends Prop {
		Lock(Settings s, Row r) { super(s, r); }
		@Override protected ActionResult onUse(BlockState s, World world, BlockPos p, PlayerEntity user, BlockHitResult hit) { if (world instanceof ServerWorld w) Banner.free(w, p, user); return ActionResult.SUCCESS; }
	}

	/** Opens once. Something may be lying on the gold. */
	public static class Tomb extends Prop {
		public static final BooleanProperty LOOTED = BooleanProperty.of("looted");
		Tomb(Settings s, Row r) { super(s, r); setDefaultState(getDefaultState().with(LOOTED, false)); }
		@Override protected void appendProperties(StateManager.Builder<Block, BlockState> b) { super.appendProperties(b); b.add(LOOTED); }
		/** One made by hand is empty. */
		@Override public BlockState getPlacementState(ItemPlacementContext c) { return super.getPlacementState(c).with(LOOTED, true); }
		@Override
		protected ActionResult onUse(BlockState s, World world, BlockPos p, PlayerEntity player, BlockHitResult hit) {
			if (s.get(LOOTED)) return ActionResult.PASS;
			if (!(world instanceof ServerWorld w) || !(player instanceof ServerPlayerEntity who)) return ActionResult.SUCCESS;
			w.setBlockState(p, s.with(LOOTED, true)); w.playSound(null, p, net.minecraft.sound.SoundEvents.BLOCK_GRINDSTONE_USE, SoundCategory.BLOCKS, 1.2f, .45f); w.playSound(null, p, Arachnophobia.sound("h_creak"), SoundCategory.BLOCKS, 1.4f, .8f);
			w.spawnParticles(ParticleTypes.WHITE_ASH, p.getX() + .5, p.getY() + 1, p.getZ() + .5, 50, .5, .3, .5, .02); w.spawnParticles(ParticleTypes.CLOUD, p.getX() + .5, p.getY() + 1, p.getZ() + .5, 10, .4, .1, .4, .02);
			if (w.random.nextInt(5) < 2) {
				Critter c = Arachnophobia.CRITTERS.get(w.random.nextInt(3) == 0 ? Critter.Species.WRAITH : w.random.nextBoolean() ? Critter.Species.GHOUL : Critter.Species.GRAVEGUARD).create(w, SpawnReason.TRIGGERED);
				if (c != null) { BlockPos at = p.offset(s.get(FACING)); c.refreshPositionAndAngles(at.getX() + .5, at.getY(), at.getZ() + .5, s.get(FACING).getPositiveHorizontalDegrees(), 0); w.spawnEntity(c); c.setTarget(who); Fear.add(who, -.12f); }
			}
			for (ItemStack i : Materials.roll(w, "chests/crypt", Vec3d.ofCenter(p), who)) Block.dropStack(w, p.up(), i);
			return ActionResult.SUCCESS;
		}
	}
}
