package dev.center.arachnophobia;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/** Things to sit on, one to lie on. What sits is a small entity nobody sees. */
public final class Couch extends Block {
	public static final Map<String, Couch> ALL = new LinkedHashMap<>();
	public static EntityType<Seat> SEAT;
	private final boolean lie; private final double high;
	private Couch(Settings s, double high, boolean lie) { super(s); this.high = high; this.lie = lie; setDefaultState(getStateManager().getDefaultState().with(Properties.HORIZONTAL_FACING, Direction.NORTH)); }

	static void register() {
		RegistryKey<EntityType<?>> k = RegistryKey.of(RegistryKeys.ENTITY_TYPE, Arachnophobia.id("seat")); SEAT = Registry.register(Registries.ENTITY_TYPE, k, EntityType.Builder.<Seat>create(Seat::new, SpawnGroup.MISC).dropsNothing().disableSummon().dimensions(.2f, .2f).maxTrackingRange(8).build(k));
		for (String n : new String[] {"chair_oak", "chair_bone", "armchair_red", "armchair_gold", "armchair_cream", "sofa_red", "sofa_gold", "sofa_cream", "lounge_red", "lounge_gold"}) {
			boolean chair = n.startsWith("chair"), lie = n.startsWith("lounge"); ALL.put(n, (Couch) Content.block(n, s -> new Couch(s, chair ? .5 : .44, lie), AbstractBlock.Settings.create().mapColor(chair ? MapColor.OAK_TAN : MapColor.RED).strength(1.5f, 3).sounds(chair ? BlockSoundGroup.WOOD : BlockSoundGroup.WOOL).nonOpaque().burnable()));
		}
		UseBlockCallback.EVENT.register((p, w, hand, hit) -> { // what stood in the houses before, one can sit on now
			if (hand != net.minecraft.util.Hand.MAIN_HAND || p.isSneaking() || p.isSpectator() || !p.getMainHandStack().isEmpty() || p.hasVehicle()) return ActionResult.PASS; String n = Registries.BLOCK.getId(w.getBlockState(hit.getBlockPos()).getBlock()).getPath(); boolean throne = n.equals("bone_throne"); if (!throne && !n.equals("garden_bench")) return ActionResult.PASS;
			BlockState s = w.getBlockState(hit.getBlockPos()); return sit(w, hit.getBlockPos(), p, .44, false, s.contains(Properties.HORIZONTAL_FACING) ? s.get(Properties.HORIZONTAL_FACING) : p.getHorizontalFacing().getOpposite());
		});
	}
	@Override protected void appendProperties(StateManager.Builder<Block, BlockState> b) { b.add(Properties.HORIZONTAL_FACING); }
	@Override public BlockState getPlacementState(ItemPlacementContext c) { return getDefaultState().with(Properties.HORIZONTAL_FACING, c.getHorizontalPlayerFacing().getOpposite()); }
	@Override protected VoxelShape getOutlineShape(BlockState s, BlockView w, BlockPos p, ShapeContext c) { VoxelShape seat = createCuboidShape(0, 0, 0, 16, high * 16, 16); if (lie) return seat; return VoxelShapes.union(seat, switch (s.get(Properties.HORIZONTAL_FACING)) { case NORTH -> createCuboidShape(0, 0, 12, 16, 16, 16); case SOUTH -> createCuboidShape(0, 0, 0, 16, 16, 4); case WEST -> createCuboidShape(12, 0, 0, 16, 16, 16); default -> createCuboidShape(0, 0, 0, 4, 16, 16); }); }
	@Override protected ActionResult onUse(BlockState s, World w, BlockPos at, PlayerEntity p, BlockHitResult hit) { return p.isSneaking() ? ActionResult.PASS : sit(w, at, p, high, lie, s.get(Properties.HORIZONTAL_FACING)); }

	static ActionResult sit(World w, BlockPos at, PlayerEntity p, double high, boolean lie, Direction face) {
		if (p.hasVehicle() || p.squaredDistanceTo(at.toCenterPos()) > 16) return ActionResult.PASS; if (!(w instanceof ServerWorld sw)) return ActionResult.SUCCESS;
		if (!sw.getEntitiesByClass(Seat.class, new net.minecraft.util.math.Box(at), e -> e.hasPassengers()).isEmpty() || !sw.getBlockState(at.up()).getCollisionShape(sw, at.up()).isEmpty()) return ActionResult.FAIL;
		Seat e = new Seat(SEAT, sw); e.getDataTracker().set(Seat.LIES, lie); e.refreshPositionAndAngles(at.getX() + .5, at.getY() + high, at.getZ() + .5, face.getPositiveHorizontalDegrees(), 0); sw.spawnEntity(e); p.setYaw(e.getYaw()); p.startRiding(e, true); w.playSound(null, at, net.minecraft.sound.SoundEvents.BLOCK_WOOL_PLACE, net.minecraft.sound.SoundCategory.BLOCKS, .6f, .9f); return ActionResult.SUCCESS;
	}

	public static final class Seat extends Entity {
		static final TrackedData<Boolean> LIES = DataTracker.registerData(Seat.class, TrackedDataHandlerRegistry.BOOLEAN);
		Seat(EntityType<? extends Seat> t, World w) { super(t, w); noClip = true; setNoGravity(true); }
		public boolean lies() { return dataTracker.get(LIES); }
		@Override protected void initDataTracker(DataTracker.Builder b) { b.add(LIES, false); }
		@Override public boolean damage(ServerWorld w, DamageSource s, float a) { return false; }
		@Override protected void readCustomDataFromNbt(NbtCompound n) { dataTracker.set(LIES, n.getBoolean("Lies")); }
		@Override protected void writeCustomDataToNbt(NbtCompound n) { n.putBoolean("Lies", lies()); }
		@Override public void tick() {
			super.tick(); if (getWorld().isClient) return; boolean man = false; for (Entity e : getPassengerList()) man |= e instanceof PlayerEntity; if (!man || age % 10 == 0 && getWorld().getBlockState(getBlockPos()).isAir()) { removeAllPassengers(); discard(); return; }
			if (lies() && age % 100 == 0 && getFirstPassenger() instanceof LivingEntity p) p.heal(1); // rest
		}
		@Override protected boolean canAddPassenger(Entity e) { return getPassengerList().size() < 2 && (getPassengerList().isEmpty() || e instanceof Critter); }
		/** A cat lies on the knees of whoever sits. */
		@Override protected Vec3d getPassengerAttachmentPos(Entity e, EntityDimensions d, float scale) { return e instanceof Critter ? new Vec3d(0, lies() ? .42 : .16, lies() ? .1 : .34).rotateY(-getYaw() * net.minecraft.util.math.MathHelper.RADIANS_PER_DEGREE) : new Vec3d(0, lies() ? .12 : -.04, 0); }
		@Override public Vec3d updatePassengerForDismount(LivingEntity p) { Vec3d f = Vec3d.fromPolar(0, getYaw()); for (Vec3d q : new Vec3d[] {f, f.rotateY(1.57f), f.rotateY(-1.57f), f.negate(), Vec3d.ZERO}) { Vec3d at = new Vec3d(getX() + q.x, Math.floor(getY()) + (q == Vec3d.ZERO ? 1 : 0), getZ() + q.z); if (getWorld().isSpaceEmpty(p, p.getDimensions(net.minecraft.entity.EntityPose.STANDING).getBoxAt(at).contract(1e-3))) return at; } return super.updatePassengerForDismount(p); }
	}
}
