package dev.center.arachnophobia;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.Waterloggable;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.tick.ScheduledTickView;

/** A shell with a light in it. Take the pearl and it closes; in water it grows another. */
public class Clam extends Block implements Waterloggable {
	public static final BooleanProperty OPEN = Properties.OPEN, WET = Properties.WATERLOGGED;
	public static final EnumProperty<Direction> FACING = Properties.HORIZONTAL_FACING;
	private static final VoxelShape SHAPE = createCuboidShape(1, 0, 1, 15, 8, 15);
	static Block BLOCK;
	static void register() { BLOCK = Content.block("pearl_clam", Clam::new, AbstractBlock.Settings.create().mapColor(MapColor.OFF_WHITE).strength(1.2f, 3).sounds(BlockSoundGroup.CORAL).nonOpaque().ticksRandomly().luminance(s -> s.get(OPEN) ? 9 : 0)); }
	Clam(Settings s) { super(s); setDefaultState(getStateManager().getDefaultState().with(OPEN, true).with(WET, false).with(FACING, Direction.NORTH)); }
	@Override protected void appendProperties(StateManager.Builder<Block, BlockState> b) { b.add(OPEN, WET, FACING); }
	@Override protected VoxelShape getOutlineShape(BlockState s, BlockView w, BlockPos p, ShapeContext c) { return SHAPE; }
	@Override protected FluidState getFluidState(BlockState s) { return s.get(WET) ? Fluids.WATER.getStill(false) : super.getFluidState(s); }
	@Override public BlockState getPlacementState(ItemPlacementContext c) { return getDefaultState().with(OPEN, false).with(FACING, c.getHorizontalPlayerFacing().getOpposite()).with(WET, c.getWorld().getFluidState(c.getBlockPos()).isOf(Fluids.WATER)); }
	@Override protected BlockState getStateForNeighborUpdate(BlockState s, WorldView w, ScheduledTickView t, BlockPos p, Direction d, BlockPos q, BlockState n, Random r) { if (s.get(WET)) t.scheduleFluidTick(p, Fluids.WATER, Fluids.WATER.getTickRate(w)); return super.getStateForNeighborUpdate(s, w, t, p, d, q, n, r); }
	@Override protected net.minecraft.block.BlockState rotate(BlockState s, net.minecraft.util.BlockRotation r) { return s.with(FACING, r.rotate(s.get(FACING))); }
	@Override protected void randomTick(BlockState s, ServerWorld w, BlockPos p, Random r) { if (!s.get(OPEN) && s.get(WET) && r.nextInt(14) == 0) w.setBlockState(p, s.with(OPEN, true)); }
	@Override protected ActionResult onUse(BlockState s, World world, BlockPos p, PlayerEntity player, BlockHitResult hit) {
		if (!s.get(OPEN)) return ActionResult.PASS;
		if (world instanceof ServerWorld w) {
			w.setBlockState(p, s.with(OPEN, false)); dropStack(w, p.up(), new ItemStack(Content.PEARL_BUBBLE)); if (w.random.nextInt(9) == 0) dropStack(w, p.up(), new ItemStack(Items.NAUTILUS_SHELL));
			w.spawnParticles(ParticleTypes.BUBBLE, p.getX() + .5, p.getY() + .6, p.getZ() + .5, 14, .2, .2, .2, .05); w.playSound(null, p, SoundEvents.ENTITY_SHULKER_CLOSE, SoundCategory.BLOCKS, .8f, 1.4f);
		}
		return ActionResult.SUCCESS;
	}
}
