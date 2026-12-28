package dev.center.arachnophobia;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LanternBlock;
import net.minecraft.block.MapColor;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.WallTorchBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.IntProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.tick.ScheduledTickView;

/** What a black night leaves of a torch. It stays where it was and burns again by itself when the night is over, so nobody's house is lost. */
public class Snuffed extends Block {
	/** 0 torch, 1 torch on a wall, 2 lantern, 3 hanging lantern. */
	public static final IntProperty WAS = IntProperty.of("was", 0, 3);
	public static final EnumProperty<Direction> FACING = Properties.HORIZONTAL_FACING;
	private static final VoxelShape TORCH = createCuboidShape(6, 0, 6, 10, 10, 10), LAMP = createCuboidShape(5, 0, 5, 11, 9, 11);
	static Block BLOCK;
	static void register() { BLOCK = Content.block("snuffed_light", Snuffed::new, AbstractBlock.Settings.create().mapColor(MapColor.BLACK).noCollision().breakInstantly().sounds(BlockSoundGroup.WOOD).nonOpaque()); }

	Snuffed(Settings s) { super(s); setDefaultState(getStateManager().getDefaultState().with(WAS, 0).with(FACING, Direction.NORTH)); }
	@Override protected void appendProperties(StateManager.Builder<Block, BlockState> b) { b.add(WAS, FACING); }
	@Override protected VoxelShape getOutlineShape(BlockState s, BlockView w, BlockPos p, ShapeContext c) { return s.get(WAS) == 1 ? WallTorchBlock.getBoundingShape(s) : s.get(WAS) == 0 ? TORCH : LAMP; }
	private static BlockState lit(BlockState s) { return switch (s.get(WAS)) { case 0 -> Blocks.TORCH.getDefaultState(); case 1 -> Blocks.WALL_TORCH.getDefaultState().with(WallTorchBlock.FACING, s.get(FACING)); default -> Blocks.LANTERN.getDefaultState().with(LanternBlock.HANGING, s.get(WAS) == 3); }; }
	/** Null: this one does not go out. Soul fire never does. */
	private static BlockState out(BlockState s) {
		if (s.isOf(Blocks.TORCH)) return BLOCK.getDefaultState(); if (s.isOf(Blocks.WALL_TORCH)) return BLOCK.getDefaultState().with(WAS, 1).with(FACING, s.get(WallTorchBlock.FACING));
		return s.isOf(Blocks.LANTERN) && !s.get(LanternBlock.WATERLOGGED) ? BLOCK.getDefaultState().with(WAS, s.get(LanternBlock.HANGING) ? 3 : 2) : null;
	}
	/** Puts out the light that is farthest from here: the dark comes nearer. True if there was one. */
	static boolean snuff(ServerWorld w, BlockPos at, int r) {
		BlockPos best = null; double far = -1; for (BlockPos p : BlockPos.iterate(at.add(-r, -7, -r), at.add(r, 7, r))) { BlockState s = w.getBlockState(p); if (s.getLuminance() < 10 || out(s) == null) continue; double d = p.getSquaredDistance(at); if (d > far) { far = d; best = p.toImmutable(); } }
		if (best == null) return false; w.setBlockState(best, out(w.getBlockState(best)), Block.NOTIFY_LISTENERS | Block.FORCE_STATE); w.scheduleBlockTick(best, BLOCK, 200 + w.random.nextInt(80));
		w.spawnParticles(ParticleTypes.LARGE_SMOKE, best.getX() + .5, best.getY() + .7, best.getZ() + .5, 8, .08, .1, .08, .01); w.playSound(null, best, SoundEvents.BLOCK_CANDLE_EXTINGUISH, SoundCategory.BLOCKS, 1.4f, .6f); return true;
	}
	@Override protected void scheduledTick(BlockState s, ServerWorld w, BlockPos p, Random r) { if (Omens.now == Omens.Omen.BLACK_NIGHT || Arena.dark(w, p)) w.scheduleBlockTick(p, this, 200 + r.nextInt(80)); else light(w, p, s); }
	private static void light(ServerWorld w, BlockPos p, BlockState s) { w.setBlockState(p, lit(s), Block.NOTIFY_LISTENERS | Block.FORCE_STATE); w.spawnParticles(ParticleTypes.FLAME, p.getX() + .5, p.getY() + .7, p.getZ() + .5, 5, .1, .1, .1, .01); w.playSound(null, p, SoundEvents.ITEM_FLINTANDSTEEL_USE, SoundCategory.BLOCKS, .5f, 1.2f); }
	@Override protected ActionResult onUseWithItem(ItemStack st, BlockState s, World world, BlockPos p, PlayerEntity player, Hand hand, BlockHitResult hit) {
		if (!st.isOf(Items.FLINT_AND_STEEL) && !st.isOf(Items.TORCH) && !st.isOf(Items.FIRE_CHARGE) && !st.isOf(Items.SOUL_TORCH)) return super.onUseWithItem(st, s, world, p, player, hand, hit);
		if (world instanceof ServerWorld w) light(w, p, s); return ActionResult.SUCCESS;
	}
	@Override protected BlockState getStateForNeighborUpdate(BlockState s, WorldView w, ScheduledTickView t, BlockPos p, Direction d, BlockPos q, BlockState n, Random r) { return lit(s).canPlaceAt(w, p) ? s : Blocks.AIR.getDefaultState(); }
	@Override protected ItemStack getPickStack(WorldView w, BlockPos p, BlockState s, boolean data) { return new ItemStack(s.get(WAS) < 2 ? Items.TORCH : Items.LANTERN); }
}
