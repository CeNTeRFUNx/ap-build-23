package dev.center.arachnophobia;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.IntProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.TeleportTarget;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.tick.ScheduledTickView;

public final class SpiderBlocks {
	private SpiderBlocks() { }

	private static final net.minecraft.registry.tag.TagKey<Block> GROUND = net.minecraft.registry.tag.TagKey.of(net.minecraft.registry.RegistryKeys.BLOCK, Arachnophobia.id("flora_ground"));

	/** Grass, flowers and mushrooms that do not mind the dark. */
	public static class Flora extends net.minecraft.block.PlantBlock {
		private final VoxelShape shape;
		public Flora(Settings s, double w, double h) { super(s); shape = createCuboidShape(8 - w / 2, 0, 8 - w / 2, 8 + w / 2, h, 8 + w / 2); }
		@Override protected com.mojang.serialization.MapCodec<? extends net.minecraft.block.PlantBlock> getCodec() { return createCodec(s -> new Flora(s, 12, 13)); }
		@Override protected boolean canPlantOnTop(BlockState floor, BlockView world, BlockPos pos) { return floor.isIn(GROUND); }
		@Override protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) { Vec3d o = state.getModelOffset(pos); return shape.offset(o.x, o.y, o.z); }
	}

	public static class TallFlora extends net.minecraft.block.TallPlantBlock {
		public TallFlora(Settings s) { super(s); }
		@Override protected boolean canPlantOnTop(BlockState floor, BlockView world, BlockPos pos) { return floor.isIn(GROUND); }
	}

	public static class Sapling extends net.minecraft.block.SaplingBlock {
		public Sapling(net.minecraft.block.SaplingGenerator g, Settings s) { super(g, s); }
		@Override protected boolean canPlantOnTop(BlockState floor, BlockView world, BlockPos pos) { return floor.isIn(GROUND); }
	}

	/** Hangs from ceilings, can be climbed. */
	public static class SilkVines extends Block {
		public static final BooleanProperty TIP = BooleanProperty.of("tip");
		private static final VoxelShape SHAPE = createCuboidShape(3, 0, 3, 13, 16, 13);
		public SilkVines(Settings s) { super(s); setDefaultState(getStateManager().getDefaultState().with(TIP, true)); }
		@Override protected void appendProperties(StateManager.Builder<Block, BlockState> b) { b.add(TIP); }
		@Override protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) { return SHAPE; }
		@Override protected boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) { BlockState up = world.getBlockState(pos.up()); return up.isOf(this) || up.isSideSolidFullSquare(world, pos.up(), Direction.DOWN) || up.isIn(net.minecraft.registry.tag.BlockTags.LEAVES); }
		@Override
		protected BlockState getStateForNeighborUpdate(BlockState state, WorldView world, ScheduledTickView ticks, BlockPos pos, Direction dir, BlockPos neighborPos, BlockState neighbor, Random random) {
			if (!canPlaceAt(state, world, pos)) return Blocks.AIR.getDefaultState();
			return state.with(TIP, !world.getBlockState(pos.down()).isOf(this));
		}
	}

	/** Somebody is still inside, more or less. */
	public static class Cocoon extends Block {
		private static final VoxelShape SHAPE = createCuboidShape(3, 0, 3, 13, 16, 13);
		public Cocoon(Settings s) { super(s); }
		@Override protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) { return SHAPE; }
		@Override
		public BlockState onBreak(World world, BlockPos pos, BlockState state, PlayerEntity player) {
			if (world instanceof ServerWorld w && !player.isCreative()) {
				Random r = w.random;
				if (r.nextInt(4) == 0) for (int i = 0; i < 2; i++) Fear.spawn(w, Kind.SPIDERLING, pos.getX() + .5, pos.getY() + .3, pos.getZ() + .5, player instanceof ServerPlayerEntity p ? p : null);
			}
			return super.onBreak(world, pos, state, player);
		}
	}

	public static class EggSac extends Block {
		private static final VoxelShape SHAPE = createCuboidShape(2, 0, 2, 14, 13, 14);
		public EggSac(Settings s) { super(s); }
		@Override protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) { return SHAPE; }
		@Override
		public BlockState onBreak(World world, BlockPos pos, BlockState state, PlayerEntity player) {
			if (world instanceof ServerWorld w && !player.isCreative()) for (int i = 2 + w.random.nextInt(3); i > 0; i--) Fear.spawn(w, Kind.SPIDERLING, pos.getX() + .5, pos.getY() + .3, pos.getZ() + .5, player instanceof ServerPlayerEntity p ? p : null);
			return super.onBreak(world, pos, state, player);
		}
		@Override
		public void onSteppedOn(World world, BlockPos pos, BlockState state, Entity entity) {
			if (world instanceof ServerWorld w && entity instanceof ServerPlayerEntity p && !p.isSneaking() && !p.isCreative()) { w.breakBlock(pos, false); for (int i = 0; i < 3; i++) Fear.spawn(w, Kind.SPIDERLING, pos.getX() + .5, pos.getY() + .3, pos.getZ() + .5, p); }
			super.onSteppedOn(world, pos, state, entity);
		}
	}

	/** Three broods, then it is empty. Wakes only when somebody comes close; breaking it is quieter than waiting. */
	public static class Nest extends Block {
		public static final IntProperty LEFT = IntProperty.of("left", 0, 3), WHO = IntProperty.of("who", 0, 4);
		public static final BooleanProperty RIPE = BooleanProperty.of("ripe");
		private static final VoxelShape SHAPE = createCuboidShape(1, 0, 1, 15, 14, 15);
		public Nest(Settings s) { super(s); setDefaultState(getStateManager().getDefaultState().with(LEFT, 3).with(WHO, 0).with(RIPE, false)); }
		@Override protected void appendProperties(StateManager.Builder<Block, BlockState> b) { b.add(LEFT, WHO, RIPE); }
		@Override protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) { return SHAPE; }
		@Override protected void onBlockAdded(BlockState state, World world, BlockPos pos, BlockState old, boolean notify) { if (!old.isOf(this)) world.scheduleBlockTick(pos, this, 40); }
		private static net.minecraft.entity.EntityType<?> who(BlockState s) {
			return switch (s.get(WHO)) { case 1 -> Arachnophobia.CRITTERS.get(Critter.Species.EMBERLING); case 2 -> Arachnophobia.CRITTERS.get(Critter.Species.GNAWER); case 3 -> Arachnophobia.CRITTERS.get(Critter.Species.HOODSNAKE); case 4 -> Arachnophobia.type(Kind.CRYSTAL); default -> Arachnophobia.type(Kind.SPIDERLING); };
		}
		/** Swells, glows for a second and a half, bursts. Three broods; an empty one grows back after ten to fifteen minutes. */
		@Override
		protected void scheduledTick(BlockState state, ServerWorld w, BlockPos pos, Random r) {
			int left = state.get(LEFT);
			if (left == 0) { w.setBlockState(pos, state.with(LEFT, 1).with(RIPE, false), Block.NOTIFY_LISTENERS); w.scheduleBlockTick(pos, this, 60); return; }
			PlayerEntity p = w.getClosestPlayer(pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5, 9, false);
			boolean ripe = state.get(RIPE);
			if (p == null || p.isCreative() || w.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) { if (ripe) w.setBlockState(pos, state.with(RIPE, false), Block.NOTIFY_LISTENERS); w.scheduleBlockTick(pos, this, 20 + r.nextInt(10)); return; }
			if (!ripe) {
				if (w.getEntitiesByType(who(state), new net.minecraft.util.math.Box(pos).expand(9), e -> e.isAlive()).size() > 3) { w.scheduleBlockTick(pos, this, 50 + r.nextInt(30)); return; }
				w.setBlockState(pos, state.with(RIPE, true), Block.NOTIFY_LISTENERS);
				w.playSound(null, pos, Arachnophobia.sound("splat"), SoundCategory.BLOCKS, .8f, .5f);
				w.scheduleBlockTick(pos, this, 30);
				return;
			}
			w.scheduleBlockTick(pos, this, left > 1 ? 70 + r.nextInt(50) : 12000 + r.nextInt(6000));
			net.minecraft.entity.EntityType<?> type = who(state);
			if (type == Arachnophobia.type(Kind.SPIDERLING) && r.nextInt(3) == 0) type = Arachnophobia.CRITTERS.get(new Critter.Species[] {Critter.Species.SILK_SPIDER, Critter.Species.SHADOW_SPIDER, Critter.Species.BONE_SPIDER, Critter.Species.VENOM_SPIDER, Critter.Species.MOSS_SPIDER}[r.nextInt(5)]); // a grown one among them
			int n = type == Arachnophobia.type(Kind.SPIDERLING) ? 4 : type == Arachnophobia.type(Kind.CRYSTAL) ? 1 : 2;
			for (int i = 0; i < n; i++) {
				net.minecraft.entity.Entity e = type.create(w, net.minecraft.entity.SpawnReason.SPAWNER);
				if (e == null) break;
				for (int k = 0; k < 8; k++) { e.refreshPositionAndAngles(pos.getX() + .5 + r.nextGaussian() * 1.4, pos.getY() + (k < 5 ? .1 : 1), pos.getZ() + .5 + r.nextGaussian() * 1.4, r.nextFloat() * 360, 0); if (w.isSpaceEmpty(e)) break; e = k == 7 ? null : e; if (e == null) break; }
				if (e instanceof net.minecraft.entity.mob.MobEntity m) { m.initialize(w, w.getLocalDifficulty(pos), net.minecraft.entity.SpawnReason.SPAWNER, null); m.setTarget(p); w.spawnEntity(m); }
			}
			w.setBlockState(pos, state.with(LEFT, left - 1).with(RIPE, false), Block.NOTIFY_LISTENERS);
			w.spawnParticles(new net.minecraft.particle.BlockStateParticleEffect(ParticleTypes.BLOCK, Content.EGG_SAC.getDefaultState()), pos.getX() + .5, pos.getY() + .7, pos.getZ() + .5, 45, .35, .3, .35, .12);
			w.playSound(null, pos, Arachnophobia.sound("egg_hatch"), SoundCategory.BLOCKS, 1.2f, .8f + r.nextFloat() * .2f);
			w.spawnParticles(ParticleTypes.WHITE_ASH, pos.getX() + .5, pos.getY() + .8, pos.getZ() + .5, 40, .5, .4, .5, .02);
		}
		@Override public BlockState onBreak(World world, BlockPos pos, BlockState state, PlayerEntity player) { if (world instanceof ServerWorld w && state.get(LEFT) > 0 && !player.isCreative()) { dropExperience(w, pos, 12 + 8 * state.get(LEFT)); w.playSound(null, pos, Arachnophobia.sound("splat"), SoundCategory.BLOCKS, 1, .7f); } return super.onBreak(world, pos, state, player); }
		@Override public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random r) { if (state.get(RIPE)) for (int i = 0; i < 3; i++) world.addParticle(ParticleTypes.CRIMSON_SPORE, pos.getX() + r.nextDouble(), pos.getY() + .6 + r.nextDouble() * .5, pos.getZ() + r.nextDouble(), 0, .05, 0);
			else if (state.get(LEFT) > 0 && r.nextInt(3) == 0) world.addParticle(ParticleTypes.WHITE_ASH, pos.getX() + r.nextDouble(), pos.getY() + .9, pos.getZ() + r.nextDouble(), 0, .02, 0); }
	}

	/** Smoke puts a nest out without waking anybody. */
	static boolean smother(ServerWorld w, BlockPos pos) {
		BlockState s = w.getBlockState(pos);
		if (!s.isOf(Content.BROOD_NEST) || s.get(Nest.LEFT) == 0) return false;
		w.breakBlock(pos, false); Block.dropStack(w, pos, new ItemStack(Content.STRONG_SILK, 2 + s.get(Nest.LEFT)));
		w.spawnParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, pos.getX() + .5, pos.getY() + .6, pos.getZ() + .5, 12, .3, .2, .3, .01);
		return true;
	}

	/** A floor tile with an eye in it. Sneak over it, or it wakes up. */
	public static class TrapTile extends Block {
		public static final BooleanProperty SPRUNG = BooleanProperty.of("sprung");
		public TrapTile(Settings s) { super(s); setDefaultState(getStateManager().getDefaultState().with(SPRUNG, false)); }
		@Override protected void appendProperties(StateManager.Builder<Block, BlockState> b) { b.add(SPRUNG); }
		@Override
		public void onSteppedOn(World world, BlockPos pos, BlockState state, net.minecraft.entity.Entity e) {
			super.onSteppedOn(world, pos, state, e);
			if (state.get(SPRUNG) || !(world instanceof ServerWorld w) || !(e instanceof net.minecraft.server.network.ServerPlayerEntity p) || p.isSneaking() || p.isCreative() || p.isSpectator()) return;
			w.setBlockState(pos, state.with(SPRUNG, true));
			w.playSound(null, pos, net.minecraft.sound.SoundEvents.BLOCK_TRIPWIRE_CLICK_ON, net.minecraft.sound.SoundCategory.BLOCKS, 1.4f, .6f);
			switch (Math.floorMod(pos.getX() * 31 + pos.getZ() * 17 + pos.getY(), 4)) {
				case 0 -> { for (int i = 0; i < 7; i++) { BlockPos q = pos.add(w.random.nextInt(5) - 2, 1 + w.random.nextInt(2), w.random.nextInt(5) - 2); if (w.getBlockState(q).isAir()) w.setBlockState(q, Ware.web(w, q, w.random.nextDouble())); } }
				case 1 -> { net.minecraft.entity.AreaEffectCloudEntity c = new net.minecraft.entity.AreaEffectCloudEntity(w, pos.getX() + .5, pos.getY() + 1, pos.getZ() + .5); c.setRadius(3); c.setDuration(120); c.setWaitTime(12); c.addEffect(new net.minecraft.entity.effect.StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.POISON, 100, 0)); w.spawnEntity(c); }
				case 2 -> { for (int i = 0; i < 8; i++) { double q = i * Math.PI / 4; net.minecraft.entity.projectile.ArrowEntity a = new net.minecraft.entity.projectile.ArrowEntity(w, pos.getX() + .5 + Math.sin(q) * 4, pos.getY() + 2.2, pos.getZ() + .5 + Math.cos(q) * 4, new ItemStack(net.minecraft.item.Items.ARROW), null); a.setVelocity(-Math.sin(q), -.05, -Math.cos(q), 1.3f, 5); a.pickupType = net.minecraft.entity.projectile.PersistentProjectileEntity.PickupPermission.DISALLOWED; w.spawnEntity(a); } }
				default -> { for (int i = 0; i < 3; i++) Fear.spawn(w, Kind.SPIDERLING, pos.getX() + .5 + w.random.nextGaussian(), pos.getY() + 1.2, pos.getZ() + .5 + w.random.nextGaussian(), p); w.playSound(null, pos, Arachnophobia.sound("egg_hatch"), net.minecraft.sound.SoundCategory.BLOCKS, 1, 1f); }
			}
		}
	}

	/** Boss altar: the first awakening is free, later ones cost ichor. */
	public static class Altar extends Block {
		public static final Kind[] BOSSES = {Kind.BROODMOTHER, Kind.TWIN, Kind.ABYSS, Kind.BONEKING, Kind.HIVE, Kind.SKULLBACK, Kind.COLOSSUS, Kind.REAPER, Kind.THOUSAND, Kind.ANTQUEEN, Kind.MANTISDRAGON, Kind.SCOLOMOTHER, Kind.SERPENTMOTHER};
		public static final IntProperty BOSS = IntProperty.of("boss", 0, 63);
		/** The numbers after the great kinds belong to lords built from boxes. */
		public static net.minecraft.entity.EntityType<? extends net.minecraft.entity.mob.MobEntity> who(int i) { return i == 50 ? Arachnophobia.type(Kind.VOIDMOTHER) : i < BOSSES.length ? Arachnophobia.type(BOSSES[i]) : Arachnophobia.CRITTERS.get(switch (i) { case 13 -> Critter.Species.PHARAOH; case 14 -> Critter.Species.SWARMQUEEN; case 15 -> Critter.Species.TIDELORD; case 16 -> Critter.Species.DEADLAMP; case 17 -> Critter.Species.ELDERPEDE; case 18 -> Critter.Species.PYREMARSHAL; case 19 -> Critter.Species.JUNGLE_KING; case 21 -> Critter.Species.SNOW_MOOSE; case 22 -> Critter.Species.CROC_KING; case 23 -> Critter.Species.TYRANT_REX; case 24 -> Critter.Species.MEGALODON; case 25 -> Critter.Species.KRAKEN; case 26 -> Critter.Species.KEEPER; case 27 -> Critter.Species.WRECKBACK; case 28 -> Critter.Species.SCARABLORD; case 29 -> Critter.Species.GOLDFACE; case 30 -> Critter.Species.TOWERKEEPER; case 33 -> Critter.Species.BLAZEKING; case 34 -> Critter.Species.SATAN; case 35 -> Critter.Species.GOBLINSHAMAN; case 36 -> Critter.Species.SNOWAPE; case 37 -> Critter.Species.DREAMFLOWER; case 38 -> Critter.Species.HOLLOWSNOWMAN; case 39 -> Critter.Species.STOCKGIANT; case 40 -> Critter.Species.CREEPERKING; case 41 -> Critter.Species.ENDERKING; case 42 -> Critter.Species.PIGLINKING; case 43 -> Critter.Species.RUBYCRAB; case 44 -> Critter.Species.DIAMONDCRAB; case 45 -> Critter.Species.GOLDCRAB; case 46 -> Critter.Species.WYRM; case 47 -> Critter.Species.SKYLORD; case 48 -> Critter.Species.ARCHANGEL; case 49 -> Critter.Species.SERAPH; case 31 -> Critter.Species.GREATKNIGHT; case 32 -> Critter.Species.SKELETONKING; default -> Critter.Species.TITANOBOA; }); }
		public static final BooleanProperty SPENT = BooleanProperty.of("spent");
		private static final VoxelShape SHAPE = createCuboidShape(0, 0, 0, 16, 14, 16);
		public Altar(Settings s) { super(s); setDefaultState(getStateManager().getDefaultState().with(BOSS, 0).with(SPENT, false)); }
		@Override protected void appendProperties(StateManager.Builder<Block, BlockState> b) { b.add(BOSS, SPENT); }
		@Override protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) { return SHAPE; }

		@Override
		protected ActionResult onUseWithItem(ItemStack stack, BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
			if (player.isCreative() && stack.isEmpty() && player.isSneaking()) { // builders choose whose altar it is
				if (!world.isClient) { BlockState next = state.cycle(BOSS); world.setBlockState(pos, next); player.sendMessage(who(next.get(BOSS)).getName(), true); }
				return ActionResult.SUCCESS;
			}
			if (state.get(SPENT)) {
				if (!stack.isOf(Content.ICHOR)) { if (!world.isClient) player.sendMessage(Text.translatable("message.arachnophobia_nightmare.altar_spent"), true); return ActionResult.SUCCESS; }
				if (!world.isClient) stack.decrementUnlessCreative(1, player);
			}
			if (world instanceof ServerWorld w) summon(w, pos, state, player);
			return ActionResult.SUCCESS;
		}

		private static void summon(ServerWorld w, BlockPos pos, BlockState state, PlayerEntity player) {
			w.setBlockState(pos, state.with(SPENT, true));
			w.playSound(null, pos, Arachnophobia.sound("altar"), SoundCategory.BLOCKS, 2f, 1f);
			net.minecraft.entity.EntityType<? extends net.minecraft.entity.mob.MobEntity> type = who(state.get(BOSS));
			Vec3d d = Vec3d.ofCenter(pos).subtract(player.getPos()).multiply(1, 0, 1).normalize(), at = Vec3d.ofBottomCenter(pos).add(d.multiply(type.getWidth() + 3));
			net.minecraft.entity.mob.MobEntity boss = type.create(w, net.minecraft.entity.SpawnReason.TRIGGERED);
			if (boss == null) return;
			boss.refreshPositionAndAngles(at.x, at.y, at.z, (float) Math.toDegrees(Math.atan2(d.x, -d.z)), 0);
			for (int i = 0; i < 12 && !w.isSpaceEmpty(boss); i++) { at = i < 4 ? at.add(0, .5, 0) : at.add(d.multiply(-1)); boss.setPosition(at); }
			if (boss instanceof Brute b && b.sea()) { // the lords of the sea come up out of the nearest deep water
				search: for (int r = 6; r < 40; r += 2) for (int i = 0; i < 24; i++) { double a = i * Math.PI / 12; BlockPos q = pos.add((int) Math.round(Math.cos(a) * r), 0, (int) Math.round(Math.sin(a) * r)); for (int k = 0; k < 8 && w.getBlockState(q).isAir(); k++) q = q.down(); boolean deep = true; for (int dx = -3; dx <= 3 && deep; dx += 3) for (int dz = -3; dz <= 3 && deep; dz += 3) for (int dy = 0; dy < 7 && deep; dy++) deep = w.getFluidState(q.add(dx, -dy, dz)).isIn(net.minecraft.registry.tag.FluidTags.WATER); if (deep) { boss.setPosition(q.getX() + .5, q.getY() - 6, q.getZ() + .5); break search; } }
			}
			boss.bodyYaw = boss.headYaw = boss.getYaw();
			w.spawnEntity(boss);
			Vec3d seat = boss.getPos(); Arsenal.later(t -> { if (!boss.isAlive()) return false; if (boss.getY() < seat.y - 24 && !(boss instanceof Brute b && b.sea())) { boss.requestTeleport(seat.x, seat.y, seat.z); boss.fallDistance = 0; w.playSound(null, pos, net.minecraft.sound.SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.HOSTILE, 3, .5f); } return true; }); // an island in the sky has an edge; shortcut: forgotten when the world is closed
			if (boss instanceof SpiderMob sm) sm.awaken(w, true);
			boss.setTarget(player);
			w.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME, pos.getX() + .5, pos.getY() + 1.1, pos.getZ() + .5, 60, .3, .6, .3, .05);
		}

		@Override
		public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random r) {
			if (!state.get(SPENT)) world.addParticle(ParticleTypes.SOUL_FIRE_FLAME, pos.getX() + .3 + r.nextDouble() * .4, pos.getY() + 1, pos.getZ() + .3 + r.nextDouble() * .4, 0, .02, 0);
		}
	}

	public static class Portal extends Block {
		public static final EnumProperty<Direction.Axis> AXIS = Properties.HORIZONTAL_AXIS;
		/** Lit with a fire charge: leads to the Smouldering Wilds instead of the web. */
		public static final BooleanProperty EMBER = BooleanProperty.of("ember"),
		/** Lit with a green heart: leads under the grass. */ LEAF = BooleanProperty.of("leaf");
		private static final VoxelShape X = createCuboidShape(0, 0, 6, 16, 16, 10), Z = createCuboidShape(6, 0, 0, 10, 16, 16);
		public Portal(Settings s) { super(s); setDefaultState(getStateManager().getDefaultState().with(AXIS, Direction.Axis.X).with(EMBER, false).with(LEAF, false)); }
		@Override protected void appendProperties(StateManager.Builder<Block, BlockState> b) { b.add(AXIS, EMBER, LEAF); }
		@Override protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) { return state.get(AXIS) == Direction.Axis.X ? X : Z; }

		@Override
		protected BlockState getStateForNeighborUpdate(BlockState state, WorldView world, ScheduledTickView ticks, BlockPos pos, Direction dir, BlockPos neighborPos, BlockState neighbor, Random random) {
			boolean inPlane = dir.getAxis() == Direction.Axis.Y || dir.getAxis() == state.get(AXIS);
			return inPlane && !neighbor.isOf(this) && !neighbor.isOf(Content.WEB_FRAME) ? Blocks.AIR.getDefaultState() : super.getStateForNeighborUpdate(state, world, ticks, pos, dir, neighborPos, neighbor, random);
		}

		@Override
		protected void onEntityCollision(BlockState state, World world, BlockPos pos, Entity entity) {
			if (!(world instanceof ServerWorld from) || entity.hasVehicle() || entity.hasPassengers() || entity instanceof SpiderMob s && s.kind.width > 2) return;
			if (entity.hasPortalCooldown()) { entity.resetPortalCooldown(); return; }
			ServerWorld to = from.getServer().getWorld(goal(from, way(state)));
			if (to == null) return;
			entity.setPortalCooldown(100);
			BlockPos exit = exit(to, pos, state.get(AXIS), way(state));
			from.playSound(null, pos, Arachnophobia.sound("void_blink"), SoundCategory.BLOCKS, 1f, .7f);
			entity.teleportTo(new TeleportTarget(to, Vec3d.ofBottomCenter(exit), Vec3d.ZERO, entity.getYaw(), entity.getPitch(), TeleportTarget.ADD_PORTAL_CHUNK_TICKET));
		}

		static int way(BlockState s) { return s.get(LEAF) ? 2 : s.get(EMBER) ? 1 : 0; }
		private static net.minecraft.registry.RegistryKey<World> goal(World from, int way) { net.minecraft.registry.RegistryKey<World> far = way == 2 ? Arachnophobia.UNDERGROWTH : way == 1 ? Arachnophobia.CINDER_WILDS : Arachnophobia.WEB_WORLD; return from.getRegistryKey() == far ? World.OVERWORLD : far; }

		@Override
		public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random r) {
			for (int i = 0; i < 2; i++) world.addParticle(state.get(LEAF) ? i == 0 ? ParticleTypes.HAPPY_VILLAGER : ParticleTypes.SPORE_BLOSSOM_AIR : state.get(EMBER) ? i == 0 ? ParticleTypes.SMALL_FLAME : ParticleTypes.ASH : i == 0 ? ParticleTypes.REVERSE_PORTAL : ParticleTypes.WHITE_ASH, pos.getX() + r.nextDouble(), pos.getY() + r.nextDouble(), pos.getZ() + r.nextDouble(), (r.nextDouble() - .5) * .1, 0, (r.nextDouble() - .5) * .1);
			if (r.nextInt(120) == 0) world.playSound(pos.getX(), pos.getY(), pos.getZ(), Arachnophobia.sound("h_whisper"), SoundCategory.BLOCKS, .5f, .8f, false);
		}
	}

	/** Fills any closed frame of web frame blocks up to 21 wide with the portal. */
	static boolean light(ServerWorld world, BlockPos start, int way) {
		for (Direction.Axis axis : List.of(Direction.Axis.X, Direction.Axis.Z)) {
			Set<BlockPos> inside = new HashSet<>();
			java.util.ArrayDeque<BlockPos> queue = new java.util.ArrayDeque<>(List.of(start));
			boolean ok = true;
			while (!queue.isEmpty() && ok) {
				BlockPos p = queue.poll();
				if (inside.contains(p) || world.getBlockState(p).isOf(Content.WEB_FRAME)) continue;
				if (!world.getBlockState(p).isReplaceable() || inside.size() > 21 * 21) { ok = false; break; }
				inside.add(p);
				for (Direction d : new Direction[] {Direction.UP, Direction.DOWN, Direction.from(axis, Direction.AxisDirection.POSITIVE), Direction.from(axis, Direction.AxisDirection.NEGATIVE)}) queue.add(p.offset(d));
			}
			if (!ok || inside.size() < 6) continue;
			for (BlockPos p : inside) world.setBlockState(p, Content.PORTAL.getDefaultState().with(Portal.AXIS, axis).with(Portal.EMBER, way == 1).with(Portal.LEAF, way == 2), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
			return true;
		}
		return false;
	}

	private static BlockPos exit(ServerWorld world, BlockPos near, Direction.Axis axis, int way) {
		BlockPos.Mutable m = new BlockPos.Mutable();
		int lo = world.getBottomY() + 6, hi = Math.min(world.getBottomY() + world.getDimension().logicalHeight() - 8, 200);
		for (int r = 0; r <= 14; r++) for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) {
			if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
			for (int y = lo; y < hi; y++) if (world.getBlockState(m.set(near.getX() + dx, y, near.getZ() + dz)).isOf(Content.PORTAL) && Portal.way(world.getBlockState(m)) == way && !world.getBlockState(m.down()).isOf(Content.PORTAL)) return m.toImmutable();
		}
		// no portal yet: clear a pocket and build one
		BlockPos base = null;
		for (int r = 0; r <= 12 && base == null; r += 3) for (int dx = -r; dx <= r && base == null; dx += 3) for (int dz = -r; dz <= r && base == null; dz += 3) {
			for (int y = hi - 6; y > lo; y--) {
				m.set(near.getX() + dx, y, near.getZ() + dz);
				if (world.getBlockState(m).isAir() && world.getBlockState(m.up(1)).isAir() && world.getBlockState(m.up(4)).isAir() && world.getBlockState(m.down()).isSolidBlock(world, m.down())) { base = m.toImmutable(); break; }
			}
		}
		if (base == null) base = new BlockPos(near.getX(), Math.max(lo + 10, Math.min(hi - 10, near.getY())), near.getZ());
		boolean x = axis == Direction.Axis.X;
		for (int a = -3; a <= 3; a++) for (int b = -3; b <= 3; b++) {
			world.setBlockState(base.add(a, -1, b), Content.CHITIN_BRICKS.getDefaultState());
			for (int y = 0; y < 5; y++) world.setBlockState(base.add(a, y, b), Blocks.AIR.getDefaultState());
		}
		for (int a = -1; a <= 2; a++) for (int y = -1; y <= 3; y++) {
			boolean edge = a == -1 || a == 2 || y == -1 || y == 3;
			world.setBlockState(base.add(x ? a : 0, y, x ? 0 : a), edge ? Content.WEB_FRAME.getDefaultState() : Content.PORTAL.getDefaultState().with(Portal.AXIS, axis).with(Portal.EMBER, way == 1).with(Portal.LEAF, way == 2), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
		}
		return base;
	}
}
