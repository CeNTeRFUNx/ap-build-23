package dev.center.arachnophobia;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import com.mojang.serialization.MapCodec;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.MapColor;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.entity.LootableContainerBlockEntity;
import net.minecraft.block.entity.ViewerCountManager;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootTable;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.IntProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.tick.ScheduledTickView;

/** What makes a dungeon a dungeon: chests of eight kinds, machines that kill, and webs that are not all the same. Models: tools/ware.py. */
public final class Ware {
	private Ware() { }
	public static final EnumProperty<Direction> FACING = Properties.HORIZONTAL_FACING;
	public static final Map<String, Block> ALL = new LinkedHashMap<>(), CHESTS = new LinkedHashMap<>(), GEARS = new LinkedHashMap<>(), WEBS = new LinkedHashMap<>();
	public static BlockEntityType<ChestEntity> CHEST;
	public static BlockEntityType<GearEntity> GEAR;

	private static AbstractBlock.Settings set(MapColor c, float hard, BlockSoundGroup g) { return AbstractBlock.Settings.create().mapColor(c).strength(hard, hard * 3).sounds(g).nonOpaque(); }
	static void register() {
		String[] names = {"bone_chest", "cocoon_chest", "ember_chest", "mire_chest", "geode_chest", "royal_chest", "arms_chest", "coffin_chest", "basket_chest", "caravan_chest", "creel_chest", "fur_chest", "painted_chest", "big_chest", "great_chest", "vault_chest"};
		int[] tint = {Fx.BONE, Fx.WEB, Fx.CINDER, Fx.VENOM, Fx.PRISM, Fx.GOLD, Fx.STORM, Fx.SOUL, 0xF0A8C0, 0xE8B060, 0x80B890, 0xC8D8E8, 0xE8C070, 0xC89860, 0xB0B8C8, Fx.GOLD};
		BlockSoundGroup[] snd = {BlockSoundGroup.BONE, BlockSoundGroup.WOOL, BlockSoundGroup.NETHER_BRICKS, BlockSoundGroup.MUD_BRICKS, BlockSoundGroup.AMETHYST_BLOCK, BlockSoundGroup.WOOD, BlockSoundGroup.METAL, BlockSoundGroup.WOOD, BlockSoundGroup.BAMBOO_WOOD, BlockSoundGroup.WOOL, BlockSoundGroup.BAMBOO_WOOD, BlockSoundGroup.WOOD, BlockSoundGroup.WOOD, BlockSoundGroup.WOOD, BlockSoundGroup.METAL, BlockSoundGroup.METAL};
		for (int i = 0; i < names.length; i++) { int k = i; CHESTS.put(names[i], Content.block(names[i], s -> new Chest(s, tint[k], switch (names[k]) { case "big_chest" -> 54; case "great_chest" -> 84; case "vault_chest" -> 108; default -> 27; }), set(MapColor.OAK_TAN, 2.5f, snd[i]).luminance(s -> k == 2 || k == 4 ? 7 : 0))); }
		for (Turn t : Turn.values()) GEARS.put(t.id, Content.block(t.id, s -> new Gear(s, t), set(MapColor.IRON_GRAY, 3, BlockSoundGroup.METAL).luminance(s -> s.get(Gear.HOT) ? 9 : 0)));
		CHEST = Registry.register(Registries.BLOCK_ENTITY_TYPE, Arachnophobia.id("chest"), FabricBlockEntityTypeBuilder.create(ChestEntity::new, CHESTS.values().toArray(new Block[0])).build());
		GEAR = Registry.register(Registries.BLOCK_ENTITY_TYPE, Arachnophobia.id("gear"), FabricBlockEntityTypeBuilder.create(GearEntity::new, GEARS.values().toArray(new Block[0])).build());
		ALL.putAll(CHESTS); ALL.putAll(GEARS);
		for (String n : new String[] {"spike_floor", "bone_spike_floor", "ember_spike_floor", "geode_spike_floor"}) ALL.put(n, Content.block(n, SpikeFloor::new, set(MapColor.STONE_GRAY, 3, BlockSoundGroup.DEEPSLATE_BRICKS)));
		for (String n : new String[] {"iron_spikes", "bone_spikes", "thorn_spikes", "geode_spikes", "obsidian_spikes"}) ALL.put(n, Content.block(n, Spikes::new, set(MapColor.STONE_GRAY, 1.5f, n.startsWith("bone") ? BlockSoundGroup.BONE : n.startsWith("thorn") ? BlockSoundGroup.WOOD : BlockSoundGroup.METAL).noCollision().pistonBehavior(PistonBehavior.DESTROY)));
		for (String n : new String[] {"crumbling_bricks", "crumbling_bone", "crumbling_cinder"}) ALL.put(n, Content.block(n, Crumble::new, set(MapColor.STONE_GRAY, 1, BlockSoundGroup.DEEPSLATE_BRICKS).suffocates((s, w, p) -> false).blockVision((s, w, p) -> false)));
		ALL.put("web_snare", Content.block("web_snare", s -> new Pad(s, true), set(MapColor.WHITE, .4f, BlockSoundGroup.COBWEB).noCollision().pistonBehavior(PistonBehavior.DESTROY)));
		ALL.put("doom_rune", Content.block("doom_rune", s -> new Pad(s, false), set(MapColor.DARK_RED, .4f, BlockSoundGroup.DEEPSLATE).noCollision().pistonBehavior(PistonBehavior.DESTROY).luminance(s -> s.get(Pad.ON) ? 12 : 4)));
		for (String n : new String[] {"web_veil", "web_torn", "web_thick", "web_eggs", "web_dew", "ember_web", "venom_web", "geode_web", "blood_web", "web_curtain", "web_corner", "web_sheet"}) {
			int light = n.equals("web_dew") || n.equals("ember_web") || n.equals("geode_web") ? 5 : 0;
			WEBS.put(n, Content.block(n, s -> new Web(s, n), AbstractBlock.Settings.create().mapColor(MapColor.WHITE_GRAY).strength(n.equals("web_thick") ? 1.6f : .7f).sounds(BlockSoundGroup.COBWEB).noCollision().nonOpaque().luminance(s -> light).pistonBehavior(PistonBehavior.DESTROY)));
		}
		ALL.putAll(WEBS);
	}

	// ---- for the builders

	/** A web in the air, of the lair's own make. */
	public static BlockState web(String theme, double h) {
		h = h * 977 % 1; String own = switch (theme) { case "nether", "citadel" -> "ember_web"; case "mire" -> "venom_web"; case "end", "crystal" -> "geode_web"; case "titan", "blood" -> "blood_web"; default -> "web_dew"; };
		return WEBS.get(h < .34 ? "web_veil" : h < .58 ? "web_torn" : h < .72 ? "web_thick" : h < .80 ? "web_eggs" : own).getDefaultState();
	}
	/** A web that knows what is around it: rags under a ceiling, a fan in a corner, a sheet on the ground. */
	public static BlockState web(BlockView w, BlockPos p, double h) {
		boolean up = w.getBlockState(p.up()).isOpaqueFullCube(), down = w.getBlockState(p.down()).isOpaqueFullCube(); Direction one = null, two = null;
		for (Direction d : new Direction[] {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST}) if (w.getBlockState(p.offset(d)).isOpaqueFullCube()) { if (one == null) one = d; else if (d.getAxis() != one.getAxis()) two = d; }
		if (one != null && two != null) return WEBS.get("web_corner").getDefaultState().with(FACING, one.rotateYClockwise() == two ? one.getOpposite() : two.getOpposite());
		if (one != null && h * 31 % 1 < .7) return WEBS.get("web_curtain").getDefaultState().with(FACING, one.getOpposite());
		if (down && !up && h * 31 % 1 < .7) return WEBS.get("web_sheet").getDefaultState();
		return web("web", h);
	}
	public static Block chest(String theme, String loot) {
		String home = switch (theme) { case "cattown" -> "basket_chest"; case "oasis", "bazaar", "camp" -> "caravan_chest"; case "piles" -> "creel_chest"; case "longhouses", "lodge" -> "fur_chest"; case "burgh", "croft", "burrows" -> "painted_chest"; default -> null; }; if (home != null) return CHESTS.get(home);
		String n = switch (loot) { case "treasury", "throne", "shrine", "library" -> "royal_chest"; case "armory", "barracks", "forge", "traps" -> "arms_chest"; case "crypt" -> "coffin_chest"; case "nest", "well" -> "cocoon_chest"; default -> null; };
		String own = switch (theme) { case "nether", "citadel" -> "ember_chest"; case "end", "crystal" -> "geode_chest"; case "bone", "titan" -> "bone_chest"; case "mire" -> "mire_chest"; case "web", "sleeper", "well" -> "cocoon_chest"; case "cathedral" -> "royal_chest"; default -> "arms_chest"; };
		return CHESTS.get(n == null || (loot.length() + theme.length()) % 3 == 0 ? own : n);
	}
	public static void chest(StructureWorldAccess w, BlockBox chunk, Random r, BlockPos p, RegistryKey<LootTable> loot, String theme) {
		if (!chunk.contains(p)) return;
		Direction face = Direction.NORTH; int best = -1; // look where there is the most room
		for (Direction d : new Direction[] {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST}) { int k = 0; while (k < 5 && !w.getBlockState(p.offset(d, k + 1)).isOpaqueFullCube()) k++; if (k > best) { best = k; face = d; } }
		w.setBlockState(p, chest(theme, loot.getValue().getPath().replace("chests/", "")).getDefaultState().with(FACING, face), Block.NOTIFY_LISTENERS);
		if (w.getBlockEntity(p) instanceof ChestEntity c) c.setLootTable(loot, r.nextLong());
	}
	static boolean spider(Entity e) { return e instanceof SpiderMob || e instanceof net.minecraft.entity.mob.SpiderEntity || e instanceof Critter c && c.species.hostile; }
	private static boolean prey(Entity e) { return e instanceof LivingEntity l && l.isAlive() && !spider(e) && !(e instanceof PlayerEntity p && (p.isCreative() || p.isSpectator())); }

	// ---- chests
	/** Where the lids turn, from the middle of the floor of the block. */
	public static final double HINGE_Y = 9 / 16., HINGE_Z = 6.6 / 16;

	public static class Chest extends BlockWithEntity {
		public static final BooleanProperty OPEN = Properties.OPEN, LID = BooleanProperty.of("lid"), DYED = BooleanProperty.of("dyed"); // LID: only ever drawn, never placed
		public static final EnumProperty<net.minecraft.block.enums.ChestType> TYPE = Properties.CHEST_TYPE;
		private static final VoxelShape SHAPE = VoxelShapes.cuboid(1 / 16., 0, 1 / 16., 15 / 16., 14 / 16., 15 / 16.); private static final Map<Direction, VoxelShape> WIDE = new java.util.EnumMap<>(Map.of(Direction.EAST, VoxelShapes.cuboid(1 / 16., 0, 1 / 16., 1, 14 / 16., 15 / 16.), Direction.WEST, VoxelShapes.cuboid(0, 0, 1 / 16., 15 / 16., 14 / 16., 15 / 16.), Direction.SOUTH, VoxelShapes.cuboid(1 / 16., 0, 1 / 16., 15 / 16., 14 / 16., 1), Direction.NORTH, VoxelShapes.cuboid(1 / 16., 0, 0, 15 / 16., 14 / 16., 15 / 16.)));
		final int tint, room;
		Chest(Settings s, int tint, int room) { super(s); this.tint = tint; this.room = room; setDefaultState(getDefaultState().with(FACING, Direction.NORTH).with(OPEN, false).with(LID, false).with(DYED, false).with(TYPE, net.minecraft.block.enums.ChestType.SINGLE)); }
		@Override protected MapCodec<? extends BlockWithEntity> getCodec() { return createCodec(s -> new Chest(s, tint, room)); }
		@Override protected void appendProperties(StateManager.Builder<Block, BlockState> b) { b.add(FACING, OPEN, LID, TYPE, DYED); }
		@Override protected BlockRenderType getRenderType(BlockState s) { return BlockRenderType.MODEL; }
		@Override protected VoxelShape getOutlineShape(BlockState s, BlockView w, BlockPos p, ShapeContext c) { Direction o = other(s); return o == null ? SHAPE : WIDE.get(o); }
		@Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new ChestEntity(p, s); }
		/** Where its other half stands, null: it has none. */
		public static Direction other(BlockState s) { return switch (s.get(TYPE)) { case LEFT -> s.get(FACING).rotateYClockwise(); case RIGHT -> s.get(FACING).rotateYCounterclockwise(); default -> null; }; }
		private boolean pairs(WorldView w, BlockPos p, Direction to, Direction face) { BlockState n = w.getBlockState(p.offset(to)); return n.isOf(this) && n.get(TYPE) == net.minecraft.block.enums.ChestType.SINGLE && n.get(FACING) == face; }
		@Override public BlockState getPlacementState(ItemPlacementContext c) {
			Direction f = c.getHorizontalPlayerFacing().getOpposite(); BlockState s = getDefaultState().with(FACING, f); if (c.shouldCancelInteraction()) return s;
			return pairs(c.getWorld(), c.getBlockPos(), f.rotateYClockwise(), f) ? s.with(TYPE, net.minecraft.block.enums.ChestType.LEFT) : pairs(c.getWorld(), c.getBlockPos(), f.rotateYCounterclockwise(), f) ? s.with(TYPE, net.minecraft.block.enums.ChestType.RIGHT) : s;
		}
		@Override protected BlockState getStateForNeighborUpdate(BlockState s, WorldView w, ScheduledTickView t, BlockPos p, Direction d, BlockPos q, BlockState n, Random r) {
			if (n.isOf(this) && d.getAxis().isHorizontal()) { if (s.get(TYPE) == net.minecraft.block.enums.ChestType.SINGLE && n.get(TYPE) != net.minecraft.block.enums.ChestType.SINGLE && n.get(FACING) == s.get(FACING) && other(n) == d.getOpposite()) return s.with(TYPE, n.get(TYPE).getOpposite()); }
			else if (other(s) == d) return s.with(TYPE, net.minecraft.block.enums.ChestType.SINGLE);
			return super.getStateForNeighborUpdate(s, w, t, p, d, q, n, r);
		}
		/** One box or both halves, the left one first. */
		static Inventory whole(World w, BlockPos p, ChestEntity c) { Direction o = other(c.getCachedState()); if (o == null || !(w.getBlockEntity(p.offset(o)) instanceof ChestEntity e) || !e.getCachedState().isOf(c.getCachedState().getBlock())) return c; return c.getCachedState().get(TYPE) == net.minecraft.block.enums.ChestType.RIGHT ? new net.minecraft.inventory.DoubleInventory(c, e) : new net.minecraft.inventory.DoubleInventory(e, c); }
		@Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World w, BlockState s, BlockEntityType<T> t) { return w.isClient ? validateTicker(t, CHEST, (a, p, q, c) -> c.swing()) : null; }
		@Override protected BlockState rotate(BlockState s, BlockRotation r) { return s.with(FACING, r.rotate(s.get(FACING))); }
		@Override protected BlockState mirror(BlockState s, BlockMirror m) { return s.rotate(m.getRotation(s.get(FACING))); }
		@Override protected boolean hasComparatorOutput(BlockState s) { return true; }
		@Override protected int getComparatorOutput(BlockState s, World w, BlockPos p) { return w.getBlockEntity(p) instanceof ChestEntity c ? ScreenHandler.calculateComparatorOutput(whole(w, p, c)) : 0; }
		@Override protected void scheduledTick(BlockState s, ServerWorld w, BlockPos p, Random r) { if (w.getBlockEntity(p) instanceof ChestEntity c) c.look(); }
		/** Taken by a crouching player the box keeps what is in it and remembers it as an item. */
		@Override public BlockState onBreak(World world, BlockPos p, BlockState s, PlayerEntity player) {
			if (world instanceof ServerWorld w && player.isSneaking() && w.getBlockEntity(p) instanceof ChestEntity c) { c.generateLoot(player); if (!c.isEmpty()) { ItemStack k = new ItemStack(this); k.applyComponentsFrom(c.createComponentMap()); c.clear(); taken = p.toImmutable(); Block.dropStack(w, p, k); } }
			return super.onBreak(world, p, s, player);
		}
		private static BlockPos taken;
		@Override public void onPlaced(World w, BlockPos p, BlockState s, net.minecraft.entity.LivingEntity by, ItemStack k) { super.onPlaced(w, p, s, by, k); if (!w.isClient && w.getBlockEntity(p) instanceof ChestEntity c && c.dye >= 0) c.paint(c.dye); }
		/** A dye colours it, both halves at once; a bucket of water washes it clean. */
		@Override protected ActionResult onUseWithItem(ItemStack k, BlockState s, World w, BlockPos p, PlayerEntity player, net.minecraft.util.Hand hand, BlockHitResult hit) {
			boolean wash = k.isOf(net.minecraft.item.Items.WATER_BUCKET) && s.get(DYED); if (!wash && !(k.getItem() instanceof net.minecraft.item.DyeItem)) return super.onUseWithItem(k, s, w, p, player, hand, hit); if (w.isClient) return ActionResult.SUCCESS;
			int c = wash ? -1 : ((net.minecraft.item.DyeItem) k.getItem()).getColor().getEntityColor() & 0xFFFFFF; boolean done = false; Direction o = other(s); for (BlockPos q : o == null ? new BlockPos[] {p} : new BlockPos[] {p, p.offset(o)}) if (w.getBlockEntity(q) instanceof ChestEntity e && e.dye != c) { e.paint(c); done = true; }
			if (done) { if (!wash) k.decrementUnlessCreative(1, player); w.playSound(null, p, wash ? SoundEvents.ITEM_BUCKET_EMPTY : SoundEvents.ITEM_DYE_USE, SoundCategory.BLOCKS, 1, 1); } return ActionResult.SUCCESS_SERVER;
		}
		@Override protected java.util.List<ItemStack> getDroppedStacks(BlockState s, net.minecraft.loot.context.LootWorldContext.Builder b) { Vec3d at = b.getOptional(net.minecraft.loot.context.LootContextParameters.ORIGIN); if (taken != null && at != null && BlockPos.ofFloored(at).equals(taken)) { taken = null; return java.util.List.of(); } java.util.List<ItemStack> l = super.getDroppedStacks(s, b); if (b.getOptional(net.minecraft.loot.context.LootContextParameters.BLOCK_ENTITY) instanceof ChestEntity c && c.dye >= 0) for (ItemStack k : l) if (k.isOf(asItem())) k.set(net.minecraft.component.DataComponentTypes.DYED_COLOR, new net.minecraft.component.type.DyedColorComponent(c.dye, true)); return l; }
		@Override protected void onStateReplaced(BlockState s, World w, BlockPos p, BlockState now, boolean moved) { ItemScatterer.onStateReplaced(s, now, w, p); super.onStateReplaced(s, w, p, now, moved); }
		@Override
		protected ActionResult onUse(BlockState s, World world, BlockPos p, PlayerEntity player, BlockHitResult hit) {
			if (!(world instanceof ServerWorld w) || !(w.getBlockEntity(p) instanceof ChestEntity c)) return ActionResult.SUCCESS;
			if (c.getLootTable() != null) { // nobody has opened it before
				Vec3d at = Vec3d.ofBottomCenter(p); Fx.at(w, Fx.Kind.PILLAR, tint, at.add(0, .5, 0), .8, 26); Fx.at(w, Fx.Kind.RUNE, tint, at.add(0, .05, 0), 1.6, 34); w.playSound(null, p, Arachnophobia.sound("pw_moon"), SoundCategory.BLOCKS, .9f, 1.2f);
				if (w.random.nextInt(6) == 0 && w.getDifficulty().getId() > 0) for (int i = 0; i < 3; i++) { // and somebody has moved in
					net.minecraft.entity.mob.MobEntity m = Arachnophobia.type(Kind.SPIDERLING).create(w, SpawnReason.TRIGGERED); if (m == null) continue;
					m.refreshPositionAndAngles(at.x, at.y + .9, at.z, w.random.nextFloat() * 360, 0); m.setVelocity(w.random.nextGaussian() * .16, .3, w.random.nextGaussian() * .16); w.spawnEntity(m); m.setTarget(player);
				}
			}
			Inventory all = whole(w, p, c); if (all == c) { player.openHandledScreen(c); return ActionResult.SUCCESS; }
			if (c.checkUnlocked(player)) player.openHandledScreen(new net.minecraft.screen.SimpleNamedScreenHandlerFactory((id, inv, who) -> { if (all instanceof net.minecraft.inventory.DoubleInventory) for (ChestEntity e : new ChestEntity[] {c, (ChestEntity) w.getBlockEntity(p.offset(other(s)))}) if (e != null) e.generateLoot(who); return screen(id, inv, all); }, Text.translatable("container.arachnophobia_nightmare.double", c.getDisplayName()))); return ActionResult.SUCCESS;
		}
	}

	/** A box that has something in it does not go into another one. */
	static boolean full(ItemStack s) { return s.getItem() instanceof net.minecraft.item.BlockItem b && b.getBlock() instanceof Chest && !s.getOrDefault(net.minecraft.component.DataComponentTypes.CONTAINER, net.minecraft.component.type.ContainerComponent.DEFAULT).equals(net.minecraft.component.type.ContainerComponent.DEFAULT); }
	static ScreenHandler screen(int id, PlayerInventory inv, Inventory in) { return in.size() > 108 ? new Works.Hoard(id, inv, new Works.Leaf(in), null) : in.size() > 54 ? new Works.Hoard(id, inv, in, null) : in.size() == 54 ? GenericContainerScreenHandler.createGeneric9x6(id, inv, in) : GenericContainerScreenHandler.createGeneric9x3(id, inv, in); }
	public static class ChestEntity extends LootableContainerBlockEntity {
		private DefaultedList<ItemStack> held;
		private final ViewerCountManager viewers = new ViewerCountManager() {
			@Override protected void onContainerOpen(World w, BlockPos p, BlockState s) { sound(s.getSoundGroup() == BlockSoundGroup.WOOL ? SoundEvents.BLOCK_WOOL_BREAK : s.getSoundGroup() == BlockSoundGroup.METAL ? SoundEvents.BLOCK_IRON_TRAPDOOR_OPEN : SoundEvents.BLOCK_CHEST_OPEN, .75f); w.setBlockState(p, s.with(Chest.OPEN, true), Block.NOTIFY_ALL); }
			@Override protected void onContainerClose(World w, BlockPos p, BlockState s) { sound(SoundEvents.BLOCK_CHEST_CLOSE, .7f); shut = w.getTime() + 11; w.scheduleBlockTick(p, s.getBlock(), 11); }
			@Override protected void onViewerCountUpdate(World w, BlockPos p, BlockState s, int before, int now) { w.addSyncedBlockEvent(p, s.getBlock(), 1, now); }
			@Override protected boolean isPlayerViewing(PlayerEntity p) { return p.currentScreenHandler instanceof GenericContainerScreenHandler g && mine(g.getInventory()) || p.currentScreenHandler instanceof Works.Hoard h && mine(h.inside()); }
		};
		public ChestEntity(BlockPos p, BlockState s) { super(CHEST, p, s); held = DefaultedList.ofSize(size(), ItemStack.EMPTY); }
		/** Its colour, -1: as it was made. */
		public int dye = -1;
		void paint(int c) { dye = c; markDirty(); BlockState s = getCachedState().with(Chest.DYED, c >= 0); world.setBlockState(pos, s, Block.NOTIFY_ALL); world.updateListeners(pos, s, s, Block.NOTIFY_ALL); }
		@Override protected void readComponents(ComponentsAccess c) { super.readComponents(c); var d = c.get(net.minecraft.component.DataComponentTypes.DYED_COLOR); dye = d == null ? -1 : d.rgb() & 0xFFFFFF; }
		@Override protected void addComponents(net.minecraft.component.ComponentMap.Builder b) { super.addComponents(b); if (dye >= 0) b.add(net.minecraft.component.DataComponentTypes.DYED_COLOR, new net.minecraft.component.type.DyedColorComponent(dye, true)); }
		@Override public net.minecraft.network.packet.Packet<net.minecraft.network.listener.ClientPlayPacketListener> toUpdatePacket() { return net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket.create(this); }
		@Override public NbtCompound toInitialChunkDataNbt(RegistryWrapper.WrapperLookup r) { NbtCompound n = new NbtCompound(); n.putInt("dye", dye); return n; } // what is inside is nobody's business
		private void sound(SoundEvent e, float pitch) { if (world != null) world.playSound(null, pos, e, SoundCategory.BLOCKS, .8f, pitch); }
		@Override protected Text getContainerName() { return Text.translatable(getCachedState().getBlock().getTranslationKey()); }
		@Override protected DefaultedList<ItemStack> getHeldStacks() { return held; }
		@Override protected void setHeldStacks(DefaultedList<ItemStack> l) { held = l; }
		@Override protected ScreenHandler createScreenHandler(int id, PlayerInventory inv) { return screen(id, inv, this); }
		@Override public int size() { return getCachedState().getBlock() instanceof Chest c ? c.room : 27; }
		@Override public boolean isValid(int slot, ItemStack s) { return !full(s) && super.isValid(slot, s); }
		@Override protected void writeNbt(NbtCompound n, RegistryWrapper.WrapperLookup r) { super.writeNbt(n, r); n.putInt("dye", dye); if (!writeLootTable(n)) Inventories.writeNbt(n, held, r); }
		@Override protected void readNbt(NbtCompound n, RegistryWrapper.WrapperLookup r) { super.readNbt(n, r); dye = n.contains("dye") ? n.getInt("dye") : -1; if (world != null && world.isClient) world.updateListeners(pos, getCachedState(), getCachedState(), Block.NOTIFY_ALL); held = DefaultedList.ofSize(size(), ItemStack.EMPTY); if (!readLootTable(n)) Inventories.readNbt(n, held, r); }
		@Override public void onOpen(PlayerEntity p) { if (!removed && !p.isSpectator()) viewers.openContainer(p, world, pos, getCachedState()); }
		@Override public void onClose(PlayerEntity p) { if (!removed && !p.isSpectator()) viewers.closeContainer(p, world, pos, getCachedState()); }
		private boolean mine(Inventory i) { return i == this || i instanceof net.minecraft.inventory.DoubleInventory d && d.isPart(this); }
		private long shut = -1;
		void look() {
			if (removed) return; viewers.updateViewerCount(world, pos, getCachedState()); if (viewers.getViewerCount() > 0 || !getCachedState().get(Chest.OPEN)) return;
			if (world.getTime() < shut) world.scheduleBlockTick(pos, getCachedState().getBlock(), (int) (shut - world.getTime())); else world.setBlockState(pos, getCachedState().with(Chest.OPEN, false), Block.NOTIFY_ALL); // the lid has fallen, the whole box is drawn again
		}
		/** Client: the lid. */
		private float lid, lidWas; private int eyes;
		@Override public boolean onSyncedBlockEvent(int type, int data) { if (type == 1) { eyes = data; return true; } return super.onSyncedBlockEvent(type, data); }
		void swing() { lidWas = lid; lid = MathHelper.clamp(lid + (eyes > 0 ? .1f : -.1f), 0, 1); }
		public float lid(float delta) { float o = 1 - MathHelper.lerp(delta, lidWas, lid); return 1 - o * o * o; }
	}

	// ---- machines

	public enum Turn {
		/** a blade under the ceiling */ PENDULUM("swinging_blade"), /** a saw that runs along a slit in the floor */ SAW("floor_saw"), /** a block of stone that comes down */ CRUSHER("crusher"), /** a face that spits */ FACE("spitting_face"), /** fire from the floor */ VENT("flame_vent");
		final String id; Turn(String id) { this.id = id; }
	}
	/** PART: the state only ever drawn, never placed: what moves. */
	public static class Gear extends BlockWithEntity {
		public static final BooleanProperty PART = BooleanProperty.of("part"), HOT = BooleanProperty.of("hot");
		public final Turn turn;
		Gear(Settings s, Turn t) { super(s); turn = t; setDefaultState(getDefaultState().with(FACING, Direction.NORTH).with(PART, false).with(HOT, false)); }
		@Override protected MapCodec<? extends BlockWithEntity> getCodec() { return createCodec(s -> new Gear(s, turn)); }
		@Override protected void appendProperties(StateManager.Builder<Block, BlockState> b) { b.add(FACING, PART, HOT); }
		@Override protected BlockRenderType getRenderType(BlockState s) { return BlockRenderType.MODEL; }
		@Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new GearEntity(p, s); }
		@Override public BlockState getPlacementState(ItemPlacementContext c) { return getDefaultState().with(FACING, turn == Turn.FACE && c.getSide().getAxis().isHorizontal() ? c.getSide() : c.getHorizontalPlayerFacing().getOpposite()); }
		@Override protected BlockState rotate(BlockState s, BlockRotation r) { return s.with(FACING, r.rotate(s.get(FACING))); }
		@Override protected BlockState mirror(BlockState s, BlockMirror m) { return s.rotate(m.getRotation(s.get(FACING))); }
		@Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World w, BlockState s, BlockEntityType<T> t) { return w.isClient ? null : validateTicker(t, GEAR, (a, p, q, g) -> g.tick((ServerWorld) a, p, q)); }
	}

	public static class GearEntity extends BlockEntity {
		private int reach = -1, count, aim; private long looked = -1000;
		public GearEntity(BlockPos p, BlockState s) { super(GEAR, p, s); }
		private Turn turn() { return ((Gear) getCachedState().getBlock()).turn; }
		/** Free blocks in front of the machine: under it for a blade and a stone, along the slit for a saw. */
		public int reach() {
			if (world == null) return 0;
			if (reach < 0 || world.getTime() - looked > 100) {
				looked = world.getTime(); reach = 0; Direction d = getCachedState().get(FACING);
				switch (turn()) {
					case PENDULUM, CRUSHER -> { while (reach < 8 && open(pos.down(reach + 1))) reach++; }
					case SAW -> { while (reach < 4 && open(pos.up().offset(d, reach + 1)) && open(pos.up().offset(d, -reach - 1)) && !open(pos.offset(d, reach + 1)) && !open(pos.offset(d, -reach - 1))) reach++; }
					default -> { }
				}
			}
			return reach;
		}
		private boolean open(BlockPos p) { BlockState s = world.getBlockState(p); return s.getCollisionShape(world, p).isEmpty() && s.getFluidState().isEmpty(); }
		private double phase() { return Math.floorMod(pos.getX() * 7 + pos.getZ() * 13 + pos.getY() * 3, 16) / 16.; }
		/** Length of the chain down to the middle of the blade. */
		public double length() { return Math.max(1.2, reach() - .75); }
		public double angle(double t) { return Math.sin(t * .10 / Math.sqrt(length() / 3) + phase() * 6.28) * 1.12; }
		public double slide(double t) { return Math.sin(t * .07 + phase() * 6.28) * reach(); }
		/** How far the stone has come down. */
		public double drop(double t) { double q = (t / 90 + phase()) % 1 * 90, full = Math.max(0, reach() - 1); return q < 50 ? 0 : q < 56 ? .06 * Math.sin(q * 6) : q < 60 ? full * Math.pow((q - 56) / 4, 2) : q < 68 ? full : full * (1 - (q - 68) / 22); }

		void tick(ServerWorld w, BlockPos p, BlockState s) {
			if (w.getDifficulty().getId() == 0) return;
			Direction d = s.get(FACING); long t = w.getTime(); Vec3d c = Vec3d.ofCenter(p);
			switch (((Gear) s.getBlock()).turn) {
				case PENDULUM -> {
					if (reach() < 2) return;
					double a = angle(t), v = Math.abs(a), l = length(); Vec3d side = Vec3d.of(d.rotateYClockwise().getVector()), at = c.add(side.multiply(Math.sin(a) * l)).add(0, .3 - Math.cos(a) * l, 0);
					if (v < .07) w.playSound(null, p.down(2), SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.BLOCKS, .5f, .45f);
					for (Entity e : w.getOtherEntities(null, new Box(at, at).expand(.62, .7, .62), Ware::prey)) if (e.damage(w, w.getDamageSources().generic(), 8)) { Vec3d k = side.multiply(Math.cos(t * .10 / Math.sqrt(l / 3) + phase() * 6.28) > 0 ? .9 : -.9); e.addVelocity(k.x, .3, k.z); e.velocityModified = true; Fx.at(w, Fx.Kind.SPLASH, Fx.BLOOD, Fx.middle(e), 1.2, 12); }
				}
				case SAW -> {
					Vec3d at = c.add(Vec3d.of(d.getVector()).multiply(slide(t))).add(0, .8, 0);
					if (t % 14 == 0) w.playSound(null, at.x, at.y, at.z, SoundEvents.BLOCK_GRINDSTONE_USE, SoundCategory.BLOCKS, .35f, 1.7f);
					if (t % 5 == 0) w.spawnParticles(net.minecraft.particle.ParticleTypes.CRIT, at.x, at.y - .25, at.z, 1, .1, 0, .1, .1);
					for (Entity e : w.getOtherEntities(null, new Box(at, at).expand(.5, .45, .5), Ware::prey)) if (e.damage(w, w.getDamageSources().generic(), 6)) { e.addVelocity(0, .32, 0); e.velocityModified = true; Fx.at(w, Fx.Kind.SPLASH, Fx.BLOOD, Fx.middle(e), 1, 12); }
				}
				case CRUSHER -> {
					if (reach() < 2) return;
					double now = drop(t), was = drop(t - 1);
					if (now > was && now > .5) for (Entity e : w.getOtherEntities(null, new Box(c.x - .55, c.y - 1.6 - now, c.z - .55, c.x + .55, c.y - .5 - was, c.z + .55), Ware::prey)) if (e.damage(w, w.getDamageSources().generic(), 14)) Fx.at(w, Fx.Kind.SPLASH, Fx.BLOOD, Fx.middle(e), 1.6, 14);
					if (now >= reach() - 1 && was < now) { Vec3d f = c.add(0, -now - 1.45, 0); Fx.at(w, Fx.Kind.RING, Fx.BONE, f, 2.2, 10); Fx.at(w, Fx.Kind.CRACK, Fx.BONE, f, 1.6, 30); w.playSound(null, f.x, f.y, f.z, SoundEvents.BLOCK_ANVIL_LAND, SoundCategory.BLOCKS, .6f, .5f); }
				}
				case FACE -> {
					if (count > 0) { count--; return; }
					Vec3d dir = Vec3d.of(d.getVector()), from = c.add(dir.multiply(.55)).add(0, -.1, 0);
					if (aim == 0) { if (t % 4 == 0) { Box b = new Box(from, from.add(dir.multiply(13))).expand(.7, 1.1, .7); for (Entity e : w.getOtherEntities(null, b, x -> x instanceof PlayerEntity && prey(x))) if (clear(w, from, Fx.middle(e))) { aim = 15; w.setBlockState(p, s.with(Gear.HOT, true), Block.NOTIFY_LISTENERS); w.playSound(null, p, SoundEvents.BLOCK_DISPENSER_FAIL, SoundCategory.BLOCKS, 1, .5f); break; } } return; }
					if (--aim > 0) return;
					Vec3d end = w.raycast(new net.minecraft.world.RaycastContext(from, from.add(dir.multiply(14)), net.minecraft.world.RaycastContext.ShapeType.COLLIDER, net.minecraft.world.RaycastContext.FluidHandling.NONE, ShapeContext.absent())).getPos();
					Fx.at(w, Fx.Kind.BEAM, Fx.VENOM, from, end, .16, 9); Fx.at(w, Fx.Kind.SPLASH, Fx.VENOM, end, .9, 14); w.playSound(null, p, SoundEvents.ENTITY_LLAMA_SPIT, SoundCategory.BLOCKS, 1.3f, .6f); w.setBlockState(p, s.with(Gear.HOT, false), Block.NOTIFY_LISTENERS); count = 45;
					for (Entity e : w.getOtherEntities(null, new Box(from, end).expand(.8), Ware::prey)) if (e.getBoundingBox().expand(.3).raycast(from, end).isPresent() && e.damage(w, w.getDamageSources().magic(), 5)) ((LivingEntity) e).addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 70, 0));
				}
				case VENT -> {
					long q = Math.floorMod(t + (long) (phase() * 110), 110); boolean hot = q >= 40 && q < 76;
					if (hot != s.get(Gear.HOT)) w.setBlockState(p, s.with(Gear.HOT, hot), Block.NOTIFY_LISTENERS);
					Vec3d top = c.add(0, .55, 0);
					if (q >= 40 && q < 52 && q % 3 == 0) w.spawnParticles(net.minecraft.particle.ParticleTypes.SMOKE, top.x, top.y, top.z, 3, .2, 0, .2, .02);
					if (q == 52) w.playSound(null, p, SoundEvents.ENTITY_BLAZE_SHOOT, SoundCategory.BLOCKS, .8f, .6f);
					if (q >= 52 && hot) { if (q % 4 == 0) Fx.at(w, Fx.Kind.CONE, Fx.CINDER, top, new Vec3d(0, 1, 0), 2.7, 9); if (q % 3 == 0) w.spawnParticles(net.minecraft.particle.ParticleTypes.FLAME, top.x, top.y, top.z, 4, .15, .1, .15, .06); for (Entity e : w.getOtherEntities(null, new Box(p.up()).stretch(0, 1.6, 0).contract(.1, 0, .1), Ware::prey)) { e.setOnFireFor(4); e.damage(w, w.getDamageSources().inFire(), 4); } }
				}
			}
		}
		private static boolean clear(ServerWorld w, Vec3d a, Vec3d b) { return w.raycast(new net.minecraft.world.RaycastContext(a, b, net.minecraft.world.RaycastContext.ShapeType.COLLIDER, net.minecraft.world.RaycastContext.FluidHandling.NONE, ShapeContext.absent())).getType() == net.minecraft.util.hit.HitResult.Type.MISS; }
	}

	/** A tile full of holes. A step, a click, and then the spikes. */
	public static class SpikeFloor extends Block {
		public static final BooleanProperty UP = Properties.EXTENDED;
		SpikeFloor(Settings s) { super(s); setDefaultState(getDefaultState().with(UP, false)); }
		@Override protected void appendProperties(StateManager.Builder<Block, BlockState> b) { b.add(UP); }
		@Override public void onSteppedOn(World world, BlockPos p, BlockState s, Entity e) {
			if (world instanceof ServerWorld w && prey(e) && !s.get(UP) && !w.getBlockTickScheduler().isQueued(p, this)) { w.scheduleBlockTick(p, this, 9); w.playSound(null, p, SoundEvents.BLOCK_STONE_PRESSURE_PLATE_CLICK_ON, SoundCategory.BLOCKS, 1, .6f); }
			super.onSteppedOn(world, p, s, e);
		}
		@Override protected void scheduledTick(BlockState s, ServerWorld w, BlockPos p, Random r) {
			if (s.get(UP)) { w.setBlockState(p, s.with(UP, false)); w.playSound(null, p, SoundEvents.BLOCK_PISTON_CONTRACT, SoundCategory.BLOCKS, .4f, 1.5f); return; }
			w.setBlockState(p, s.with(UP, true)); w.playSound(null, p, SoundEvents.ITEM_TRIDENT_HIT_GROUND, SoundCategory.BLOCKS, 1, .7f); w.scheduleBlockTick(p, this, 28);
			for (Entity e : w.getOtherEntities(null, new Box(p.up()).contract(.05, 0, .05), Ware::prey)) if (e.damage(w, w.getDamageSources().generic(), 7)) { ((LivingEntity) e).addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 50, 1)); Fx.at(w, Fx.Kind.SPLASH, Fx.BLOOD, e.getPos().add(0, .4, 0), 1.1, 12); }
		}
	}

	/** Spikes that never go back. Slow to walk through, deadly to fall on. */
	public static class Spikes extends Block {
		private static final VoxelShape SHAPE = VoxelShapes.cuboid(1 / 16., 0, 1 / 16., 15 / 16., 11 / 16., 15 / 16.);
		Spikes(Settings s) { super(s); }
		@Override protected VoxelShape getOutlineShape(BlockState s, BlockView w, BlockPos p, ShapeContext c) { return SHAPE; }
		@Override protected boolean canPlaceAt(BlockState s, net.minecraft.world.WorldView w, BlockPos p) { return Block.sideCoversSmallSquare(w, p.down(), Direction.UP); }
		@Override protected void onEntityCollision(BlockState s, World world, BlockPos p, Entity e) {
			if (spider(e) || !(e instanceof LivingEntity)) return;
			float fell = e.fallDistance; e.slowMovement(s, new Vec3d(.55, .9, .55));
			if (world instanceof ServerWorld w && prey(e) && fell > 1.2f) pierce(w, e, fell); else if (world instanceof ServerWorld w && prey(e) && e.getMovement().horizontalLengthSquared() > 1e-5) e.damage(w, w.getDamageSources().sweetBerryBush(), 2);
		}
		private static void pierce(ServerWorld w, Entity e, float fell) { e.damage(w, w.getDamageSources().stalagmite(), Math.min(24, 4 + fell * 2)); }
		/** Somebody fast comes down without ever being seen among the points. */
		@Override public void onLandedUpon(World world, BlockState s, BlockPos p, Entity e, float fell) {
			if (world instanceof ServerWorld w && e instanceof LivingEntity && !spider(e) && prey(e) && fell > 1.2f) pierce(w, e, fell); else super.onLandedUpon(world, s, p, e, spider(e) ? 0 : fell);
		}
	}

	/** Holds for half a breath. Grows back when nobody looks. */
	public static class Crumble extends Block {
		public static final IntProperty STAGE = IntProperty.of("stage", 0, 2);
		Crumble(Settings s) { super(s); setDefaultState(getDefaultState().with(STAGE, 0)); }
		@Override protected void appendProperties(StateManager.Builder<Block, BlockState> b) { b.add(STAGE); }
		private static VoxelShape shape(BlockState s) { return s.get(STAGE) == 2 ? VoxelShapes.empty() : VoxelShapes.fullCube(); }
		@Override protected VoxelShape getOutlineShape(BlockState s, BlockView w, BlockPos p, ShapeContext c) { return shape(s); }
		@Override protected VoxelShape getCollisionShape(BlockState s, BlockView w, BlockPos p, ShapeContext c) { return shape(s); }
		@Override protected BlockRenderType getRenderType(BlockState s) { return s.get(STAGE) == 2 ? BlockRenderType.INVISIBLE : BlockRenderType.MODEL; }
		@Override public void onSteppedOn(World world, BlockPos p, BlockState s, Entity e) {
			if (world instanceof ServerWorld w && prey(e) && s.get(STAGE) == 0) { w.setBlockState(p, s.with(STAGE, 1)); w.scheduleBlockTick(p, this, 11); w.playSound(null, p, SoundEvents.BLOCK_DEEPSLATE_BREAK, SoundCategory.BLOCKS, .8f, .6f); }
			super.onSteppedOn(world, p, s, e);
		}
		@Override protected void scheduledTick(BlockState s, ServerWorld w, BlockPos p, Random r) {
			if (s.get(STAGE) == 1) { w.spawnParticles(new net.minecraft.particle.BlockStateParticleEffect(net.minecraft.particle.ParticleTypes.BLOCK, s), p.getX() + .5, p.getY() + .5, p.getZ() + .5, 40, .4, .4, .4, .1); w.playSound(null, p, SoundEvents.BLOCK_DECORATED_POT_SHATTER, SoundCategory.BLOCKS, 1, .5f); w.setBlockState(p, s.with(STAGE, 2)); w.scheduleBlockTick(p, this, 160); }
			else if (s.get(STAGE) == 2) { if (!w.getOtherEntities(null, new Box(p)).isEmpty()) w.scheduleBlockTick(p, this, 40); else w.setBlockState(p, s.with(STAGE, 0)); }
		}
	}

	/** Lies on the floor and waits: a net that calls the spiders, or a sign that burns. */
	public static class Pad extends Block {
		public static final BooleanProperty ON = BooleanProperty.of("on");
		private static final VoxelShape SHAPE = VoxelShapes.cuboid(0, 0, 0, 1, 1 / 16., 1);
		private final boolean snare;
		Pad(Settings s, boolean snare) { super(s); this.snare = snare; setDefaultState(getDefaultState().with(ON, false)); }
		@Override protected void appendProperties(StateManager.Builder<Block, BlockState> b) { b.add(ON); }
		@Override protected VoxelShape getOutlineShape(BlockState s, BlockView w, BlockPos p, ShapeContext c) { return SHAPE; }
		@Override protected boolean canPlaceAt(BlockState s, net.minecraft.world.WorldView w, BlockPos p) { return Block.sideCoversSmallSquare(w, p.down(), Direction.UP); }
		@Override protected BlockState getStateForNeighborUpdate(BlockState s, net.minecraft.world.WorldView w, net.minecraft.world.tick.ScheduledTickView v, BlockPos p, Direction d, BlockPos q, BlockState o, Random r) { return d == Direction.DOWN && !canPlaceAt(s, w, p) ? net.minecraft.block.Blocks.AIR.getDefaultState() : s; }
		@Override protected void onEntityCollision(BlockState s, World world, BlockPos p, Entity e) {
			if (!(world instanceof ServerWorld w) || !prey(e) || s.get(ON)) return;
			w.setBlockState(p, s.with(ON, true)); Vec3d c = Vec3d.ofBottomCenter(p).add(0, .08, 0);
			if (!snare) { w.scheduleBlockTick(p, this, 17); Fx.at(w, Fx.Kind.RUNE, Fx.BLOOD, c, 2.2, 18); w.playSound(null, p, Arachnophobia.sound("pw_blood"), SoundCategory.BLOCKS, 1.4f, .6f); return; }
			w.scheduleBlockTick(p, this, 400); ((LivingEntity) e).addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 55, 6)); Fx.at(w, Fx.Kind.WEB, Fx.WEB, c, 2.4, 50); w.playSound(null, p, Arachnophobia.sound("web_shoot"), SoundCategory.BLOCKS, 1.4f, .7f);
			for (net.minecraft.entity.mob.MobEntity m : w.getEntitiesByClass(net.minecraft.entity.mob.MobEntity.class, new Box(p).expand(20, 8, 20), Ware::spider)) { if (m instanceof SpiderMob q && q.isDormant()) continue; m.setTarget((LivingEntity) e); }
		}
		@Override protected void scheduledTick(BlockState s, ServerWorld w, BlockPos p, Random r) {
			if (!s.get(ON)) return;
			if (!snare) {
				Vec3d c = Vec3d.ofBottomCenter(p); Fx.at(w, Fx.Kind.PILLAR, Fx.BLOOD, c, 1.3, 18); Fx.at(w, Fx.Kind.BURST, Fx.CINDER, c.add(0, .6, 0), 3, 14); w.playSound(null, p, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.BLOCKS, .8f, 1.3f);
				for (Entity e : w.getOtherEntities(null, new Box(p).expand(1.6, 1.5, 1.6), Ware::prey)) { e.damage(w, w.getDamageSources().magic(), 8); Vec3d k = e.getPos().subtract(c); e.addVelocity(MathHelper.clamp(k.x, -1, 1) * .5, .5, MathHelper.clamp(k.z, -1, 1) * .5); e.velocityModified = true; }
				w.removeBlock(p, false); return;
			}
			w.setBlockState(p, s.with(ON, false));
		}
	}

	/** Threads of the lair. Everybody sticks to them except those who made them. */
	public static class Web extends Block {
		private static final VoxelShape[] BACK = {VoxelShapes.cuboid(0, 0, 14 / 16., 1, 1, 1), VoxelShapes.cuboid(0, 0, 0, 2 / 16., 1, 1), VoxelShapes.cuboid(0, 0, 0, 1, 1, 2 / 16.), VoxelShapes.cuboid(14 / 16., 0, 0, 1, 1, 1)};
		private static final VoxelShape FLAT = VoxelShapes.cuboid(0, 0, 0, 1, 1 / 16., 1);
		private final String kind;
		Web(Settings s, String kind) { super(s); this.kind = kind; setDefaultState(getDefaultState().with(FACING, Direction.NORTH)); }
		@Override protected void appendProperties(StateManager.Builder<Block, BlockState> b) { b.add(FACING); }
		@Override protected VoxelShape getOutlineShape(BlockState s, BlockView w, BlockPos p, ShapeContext c) { return switch (kind) { case "web_curtain" -> BACK[switch (s.get(FACING)) { case EAST -> 1; case SOUTH -> 2; case WEST -> 3; default -> 0; }]; case "web_sheet" -> FLAT; default -> VoxelShapes.fullCube(); }; }
		@Override public BlockState getPlacementState(ItemPlacementContext c) { return getDefaultState().with(FACING, c.getSide().getAxis().isHorizontal() ? c.getSide() : c.getHorizontalPlayerFacing().getOpposite()); }
		@Override protected BlockState rotate(BlockState s, BlockRotation r) { return s.with(FACING, r.rotate(s.get(FACING))); }
		@Override protected BlockState mirror(BlockState s, BlockMirror m) { return s.rotate(m.getRotation(s.get(FACING))); }
		@Override protected float getAmbientOcclusionLightLevel(BlockState s, BlockView w, BlockPos p) { return 1; }
		@Override protected void onEntityCollision(BlockState s, World world, BlockPos p, Entity e) {
			if (spider(e)) return;
			switch (kind) {
				case "web_curtain", "web_sheet", "web_corner", "web_torn" -> { if (e.isOnGround()) e.setVelocity(e.getVelocity().multiply(.7, 1, .7)); return; }
				case "web_thick" -> e.slowMovement(s, new Vec3d(.12, .05, .12));
				default -> e.slowMovement(s, new Vec3d(.3, .06, .3));
			}
			if (!(world instanceof ServerWorld w) || !(e instanceof LivingEntity l) || e.age % 20 != 0) return;
			switch (kind) { case "ember_web" -> e.setOnFireFor(2); case "venom_web" -> l.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 50, 0)); case "geode_web" -> l.addStatusEffect(new StatusEffectInstance(StatusEffects.MINING_FATIGUE, 80, 1)); case "blood_web" -> l.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 80, 0)); default -> { } }
		}
	}
}
