package dev.center.arachnophobia;

import java.util.List;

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
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventories;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/** For the home: a mannequin for a whole suit, a cradle for one weapon, a glass bell for a creature caught with a pin. */
public final class Stands {
	private Stands() { }
	public enum Mode { MANNEQUIN, RACK, DOME }
	public static Block MANNEQUIN, RACK, DOME;
	public static Item PIN, SPECIMEN;
	public static BlockEntityType<Entity> ENTITY;

	static void register() {
		AbstractBlock.Settings wood = AbstractBlock.Settings.create().mapColor(MapColor.BROWN).strength(1.5f, 4).sounds(BlockSoundGroup.WOOD).nonOpaque();
		MANNEQUIN = Content.block("mannequin", s -> new Stand(s, Mode.MANNEQUIN), wood);
		RACK = Content.block("weapon_cradle", s -> new Stand(s, Mode.RACK), AbstractBlock.Settings.create().mapColor(MapColor.BROWN).strength(1.5f, 4).sounds(BlockSoundGroup.WOOD).nonOpaque());
		DOME = Content.block("specimen_dome", s -> new Stand(s, Mode.DOME), AbstractBlock.Settings.create().mapColor(MapColor.BROWN).strength(.8f, 1).sounds(BlockSoundGroup.GLASS).nonOpaque());
		ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, Arachnophobia.id("stand"), FabricBlockEntityTypeBuilder.create(Entity::new, MANNEQUIN, RACK, DOME).build());
		SPECIMEN = Content.item("specimen", Specimen::new, new Item.Settings().maxCount(1));
		PIN = Content.item("specimen_pin", Pin::new, new Item.Settings().maxCount(16));
	}

	public static class Stand extends BlockWithEntity {
		public final Mode mode;
		private final VoxelShape shape;
		Stand(Settings s, Mode m) { super(s); mode = m; shape = switch (m) { case MANNEQUIN -> createCuboidShape(3, 0, 3, 13, 28, 13); case RACK -> createCuboidShape(1, 0, 4, 15, 12, 12); case DOME -> createCuboidShape(1, 0, 1, 15, 16, 15); }; setDefaultState(getDefaultState().with(Ware.FACING, Direction.NORTH)); }
		@Override protected MapCodec<? extends BlockWithEntity> getCodec() { return createCodec(s -> new Stand(s, mode)); }
		@Override protected void appendProperties(StateManager.Builder<Block, BlockState> b) { b.add(Ware.FACING); }
		@Override protected BlockRenderType getRenderType(BlockState s) { return BlockRenderType.MODEL; }
		@Override protected VoxelShape getOutlineShape(BlockState s, BlockView w, BlockPos p, ShapeContext c) { return s.get(Ware.FACING).getAxis() == Direction.Axis.X && mode == Mode.RACK ? createCuboidShape(4, 0, 1, 12, 12, 15) : shape; }
		@Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new Entity(p, s); }
		@Override public BlockState getPlacementState(ItemPlacementContext c) { return getDefaultState().with(Ware.FACING, c.getHorizontalPlayerFacing().getOpposite()); }
		@Override protected BlockState rotate(BlockState s, BlockRotation r) { return s.with(Ware.FACING, r.rotate(s.get(Ware.FACING))); }
		@Override protected BlockState mirror(BlockState s, BlockMirror m) { return s.rotate(m.getRotation(s.get(Ware.FACING))); }
		@Override protected boolean hasComparatorOutput(BlockState s) { return true; }
		@Override protected int getComparatorOutput(BlockState s, World w, BlockPos p) { return w.getBlockEntity(p) instanceof Entity e ? (int) e.held.stream().filter(k -> !k.isEmpty()).count() * 3 : 0; }
		@Override protected void onStateReplaced(BlockState s, World w, BlockPos p, BlockState now, boolean moved) {
			if (!s.isOf(now.getBlock()) && w.getBlockEntity(p) instanceof Entity e) ItemScatterer.spawn(w, p, e.held);
			super.onStateReplaced(s, w, p, now, moved);
		}

		/** Which place a thing takes: 0 head, 1 chest, 2 legs, 3 feet, 4 the hand; -1: it does not belong here. */
		private int place(ItemStack k) {
			if (mode == Mode.DOME) return k.isOf(SPECIMEN) ? 4 : -1;
			if (mode == Mode.RACK) return 4;
			var worn = k.get(DataComponentTypes.EQUIPPABLE);
			return worn == null ? 4 : switch (worn.slot()) { case HEAD -> 0; case CHEST -> 1; case LEGS -> 2; case FEET -> 3; default -> 4; };
		}
		@Override
		protected ActionResult onUseWithItem(ItemStack k, BlockState s, World w, BlockPos p, PlayerEntity player, Hand hand, BlockHitResult hit) {
			if (hand != Hand.MAIN_HAND || !(w.getBlockEntity(p) instanceof Entity e)) return ActionResult.PASS;
			if (mode == Mode.MANNEQUIN && player.isSneaking()) { if (!w.isClient) { swap(e, player); sound(w, p, true); } return ActionResult.SUCCESS; } // the whole suit at once
			int at = -1; boolean put = !k.isEmpty();
			if (put) at = place(k); else for (int i : new int[] {4, 0, 1, 2, 3}) if (!e.held.get(i).isEmpty()) { at = i; break; }
			if (at < 0) return put ? ActionResult.PASS_TO_DEFAULT_BLOCK_ACTION : ActionResult.SUCCESS;
			if (w.isClient) return ActionResult.SUCCESS;
			ItemStack was = e.held.get(at); e.held.set(at, put ? k.split(1) : ItemStack.EMPTY);
			if (!was.isEmpty()) { if (player.getStackInHand(hand).isEmpty()) player.setStackInHand(hand, was); else player.giveOrDropStack(was); }
			e.changed(); sound(w, p, put); return ActionResult.SUCCESS;
		}
		private static final EquipmentSlot[] SUIT = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
		private static void swap(Entity e, PlayerEntity p) {
			for (int i = 0; i < 4; i++) {
				ItemStack mine = p.getEquippedStack(SUIT[i]);
				if (net.minecraft.enchantment.EnchantmentHelper.hasAnyEnchantmentsWith(mine, net.minecraft.component.EnchantmentEffectComponentTypes.PREVENT_ARMOR_CHANGE)) continue; // what is cursed stays on
				p.equipStack(SUIT[i], e.held.get(i)); e.held.set(i, mine);
			}
			e.changed();
		}
		private static void sound(World w, BlockPos p, boolean put) { w.playSound(null, p, put ? SoundEvents.ENTITY_ITEM_FRAME_ADD_ITEM : SoundEvents.ENTITY_ITEM_FRAME_REMOVE_ITEM, SoundCategory.BLOCKS, 1, .9f); }
	}

	public static class Entity extends BlockEntity {
		public final DefaultedList<ItemStack> held = DefaultedList.ofSize(5, ItemStack.EMPTY);
		/** The client keeps here whoever it draws. */
		public Object shown; public int stamp;
		public Entity(BlockPos p, BlockState s) { super(ENTITY, p, s); }
		public Mode mode() { return getCachedState().getBlock() instanceof Stand s ? s.mode : Mode.RACK; }
		void changed() { markDirty(); if (world != null) { world.updateListeners(pos, getCachedState(), getCachedState(), Block.NOTIFY_ALL); world.updateComparators(pos, getCachedState().getBlock()); } }
		@Override protected void writeNbt(NbtCompound n, RegistryWrapper.WrapperLookup r) { super.writeNbt(n, r); Inventories.writeNbt(n, held, r); }
		@Override protected void readNbt(NbtCompound n, RegistryWrapper.WrapperLookup r) { super.readNbt(n, r); held.clear(); Inventories.readNbt(n, held, r); stamp++; }
		@Override public Packet<ClientPlayPacketListener> toUpdatePacket() { return BlockEntityUpdateS2CPacket.create(this); }
		@Override public NbtCompound toInitialChunkDataNbt(RegistryWrapper.WrapperLookup r) { return createNbt(r); }
	}

	/** Who sits in the glass. */
	public static EntityType<?> who(ItemStack k) {
		NbtComponent c = k.get(DataComponentTypes.CUSTOM_DATA); if (c == null) return null;
		Identifier id = Identifier.tryParse(c.copyNbt().getString("specimen")); return id == null || !Registries.ENTITY_TYPE.containsId(id) ? null : Registries.ENTITY_TYPE.get(id);
	}
	public static ItemStack specimen(EntityType<?> t) { ItemStack k = new ItemStack(SPECIMEN); NbtCompound n = new NbtCompound(); n.putString("specimen", Registries.ENTITY_TYPE.getId(t).toString()); k.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(n)); return k; }

	static class Specimen extends Item {
		Specimen(Settings s) { super(s); }
		@Override public Text getName(ItemStack k) { EntityType<?> t = who(k); return t == null ? super.getName(k) : Text.translatable("item.arachnophobia_nightmare.specimen.of", t.getName()); }
	}
	/** Small things only, and only tired or tiny ones. */
	static class Pin extends Item {
		Pin(Settings s) { super(s); }
		@Override
		public ActionResult useOnEntity(ItemStack k, PlayerEntity p, LivingEntity e, Hand hand) {
			boolean ours = e instanceof Critter c && !c.species.mini && !c.species.folk() || e instanceof SpiderMob s && !s.kind.boss; if (!ours) return ActionResult.PASS;
			if (!(p.getWorld() instanceof ServerWorld w)) return ActionResult.SUCCESS;
			if (e instanceof net.minecraft.entity.mob.MobEntity m && (m.hasPassengers() || m.isPersistent() && m.hasCustomName()) || e.getWidth() > 1.7f || e.getHealth() > Math.max(8, e.getMaxHealth() * .35f)) { p.sendMessage(Text.translatable("message.arachnophobia_nightmare.pin." + (e.getWidth() > 1.7f ? "big" : "strong")), true); return ActionResult.FAIL; }
			k.decrementUnlessCreative(1, p); p.giveOrDropStack(specimen(e.getType())); w.playSound(null, e.getBlockPos(), SoundEvents.ENTITY_ITEM_FRAME_PLACE, SoundCategory.PLAYERS, 1, 1.4f);
			w.spawnParticles(net.minecraft.particle.ParticleTypes.POOF, e.getX(), e.getBodyY(.5), e.getZ(), 8, .2, .2, .2, .02); e.discard(); return ActionResult.SUCCESS;
		}
		@Override public void appendTooltip(ItemStack k, TooltipContext c, List<Text> l, TooltipType t) { l.add(Text.translatable("tooltip.arachnophobia_nightmare.specimen_pin").formatted(Formatting.GRAY)); }
	}
}
