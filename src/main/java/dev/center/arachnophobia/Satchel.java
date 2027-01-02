package dev.center.arachnophobia;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Rarity;
import net.minecraft.world.World;

/** Backpacks: six sizes, worn on the back, opened with a key. What lies in one is written into its item at once. */
public final class Satchel {
	private Satchel() { }
	public enum Size {
		LEATHER(2, Rarity.COMMON), SILK(3, Rarity.UNCOMMON), CHITIN(5, Rarity.RARE), LORD(6, Rarity.EPIC), VOYAGER(84, Rarity.EPIC), TITAN(108, Rarity.EPIC);
		public final int room; private final Rarity rarity; Size(int n, Rarity r) { room = n > 6 ? n : n * 9; rarity = r; }
		public String id() { return "pack_" + name().toLowerCase(java.util.Locale.ROOT); }
		private ScreenHandlerType<GenericContainerScreenHandler> type() { return switch (this) { case LEATHER -> ScreenHandlerType.GENERIC_9X2; case SILK -> ScreenHandlerType.GENERIC_9X3; case CHITIN -> ScreenHandlerType.GENERIC_9X5; default -> ScreenHandlerType.GENERIC_9X6; }; }
	}
	public static final Map<Size, Item> ALL = new EnumMap<>(Size.class);
	/** What hangs on the back, for everybody to see: 0 nothing, otherwise size + 1. */
	public static final AttachmentType<Integer> WORN = AttachmentRegistry.create(Arachnophobia.id("pack"), b -> b.syncWith(PacketCodecs.VAR_INT, AttachmentSyncPredicate.all()));

	static void register() {
		for (Size z : Size.values()) ALL.put(z, Content.item(z.id(), s -> new Pack(z, s), new Item.Settings().maxCount(1).rarity(z.rarity).component(DataComponentTypes.CONTAINER, ContainerComponent.DEFAULT)));
		var key = net.minecraft.registry.RegistryKey.of(net.minecraft.registry.RegistryKeys.BLOCK, Arachnophobia.id("lying_pack")); LYING = net.minecraft.registry.Registry.register(net.minecraft.registry.Registries.BLOCK, key, new Lying(net.minecraft.block.AbstractBlock.Settings.create().strength(.6f).sounds(net.minecraft.sound.BlockSoundGroup.WOOL).nonOpaque().pistonBehavior(net.minecraft.block.piston.PistonBehavior.BLOCK).registryKey(key)));
		LYING_TYPE = net.minecraft.registry.Registry.register(net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, Arachnophobia.id("lying_pack"), net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder.create(LyingEntity::new, LYING).build());
		ServerTickEvents.END_WORLD_TICK.register(w -> { if (w.getTime() % 10 == 0) for (ServerPlayerEntity p : w.getPlayers()) { ItemStack s = find(p); int is = s.isEmpty() ? 0 : ((Pack) s.getItem()).size.ordinal() + 1; if (p.getAttachedOrElse(WORN, 0) != is) p.setAttached(WORN, is); } });
	}
	/** The largest one he has. */
	static ItemStack find(PlayerEntity p) {
		for (ItemStack s : Jewels.worn(p)) if (s.getItem() instanceof Pack) return s; // the one in its own place comes first
		ItemStack best = ItemStack.EMPTY; PlayerInventory v = p.getInventory();
		for (int i = 0; i < v.size(); i++) if (v.getStack(i).getItem() instanceof Pack a && (best.isEmpty() || a.size.ordinal() > ((Pack) best.getItem()).size.ordinal())) best = v.getStack(i);
		return best;
	}
	static void open(ServerPlayerEntity p) { ItemStack s = find(p); if (s.isEmpty()) p.sendMessage(Text.translatable("message.arachnophobia_nightmare.no_pack"), true); else open(p, s); }
	private static void open(ServerPlayerEntity p, ItemStack s) {
		if (!p.isAlive() || p.isSpectator()) return; Size z = ((Pack) s.getItem()).size;
		p.getServerWorld().playSound(null, p.getBlockPos(), SoundEvents.ITEM_BUNDLE_INSERT, SoundCategory.PLAYERS, 1, .8f);
		p.openHandledScreen(new SimpleNamedScreenHandlerFactory((id, inv, who) -> z.room > 54 ? new Works.Hoard(id, inv, new Inside(z, s), s) : new Bag(z, id, inv, new Inside(z, s), s), s.getName()));
	}

	private static final class Inside extends SimpleInventory {
		private final ItemStack bag;
		Inside(Size z, ItemStack bag) { super(z.room); this.bag = bag; bag.getOrDefault(DataComponentTypes.CONTAINER, ContainerComponent.DEFAULT).copyTo(heldStacks); }
		@Override public void markDirty() { super.markDirty(); bag.set(DataComponentTypes.CONTAINER, ContainerComponent.fromStacks(heldStacks)); LyingEntity e = OPEN.get(bag); if (e != null) e.markDirty(); }
	}
	/** An ordinary chest to the client; the server lets nobody move the bag he is looking into, nor put a bag into a bag. */
	private static final class Bag extends GenericContainerScreenHandler {
		private final ItemStack bag;
		Bag(Size z, int id, PlayerInventory inv, Inside in, ItemStack bag) {
			super(z.type(), id, inv, in, z.room / 9); this.bag = bag;
			for (int i = 0; i < z.room; i++) { Slot old = slots.get(i), s = new Slot(in, i, old.x, old.y) { @Override public boolean canInsert(ItemStack q) { return q.getItem().canBeNested(); } }; s.id = i; slots.set(i, s); }
		}
		@Override public boolean canUse(PlayerEntity p) { if (lies(bag, p) || on(p, bag)) return true; PlayerInventory v = p.getInventory(); for (int i = 0; i < v.size(); i++) if (v.getStack(i) == bag) return true; return false; }
		@Override public void onSlotClick(int slot, int button, SlotActionType action, PlayerEntity p) {
			if (slot >= 0 && slot < slots.size() && slots.get(slot).getStack() == bag || action == SlotActionType.SWAP && button >= 0 && button <= PlayerInventory.OFF_HAND_SLOT && p.getInventory().getStack(button) == bag) { syncState(); return; }
			super.onSlotClick(slot, button, action, p);
		}
	}

	/** A beast of one's own carries a pack: put it on with the pack in the hand, look into it crouching with an empty hand, take it off crouching with shears. Null: none of these. */
	static ActionResult beast(Critter c, PlayerEntity p, ItemStack s) {
		boolean has = Kindred.of(c).getInt("Bag") > 0;
		if (!has && s.getItem() instanceof Pack k && !c.laden() && !Kindred.young(c) && !Kindred.howdah(c) && !c.species.exo()) { if (p instanceof ServerPlayerEntity q) { c.bag = s.copyWithCount(1); s.decrement(1); Kindred.set(c, n -> n.putInt("Bag", k.size.ordinal() + 1)); c.setPersistent(); c.playSound(SoundEvents.ENTITY_DONKEY_CHEST, 1, 1.1f); q.sendMessage(Text.translatable("message.arachnophobia_nightmare.pack_on", c.getName()), true); } return ActionResult.SUCCESS; }
		if (!has || !p.isSneaking()) return null;
		if (s.isOf(net.minecraft.item.Items.SHEARS)) { if (p instanceof ServerPlayerEntity q) { if (busy(c)) { q.sendMessage(Text.translatable("message.arachnophobia_nightmare.pack_taken"), true); return ActionResult.SUCCESS; } ItemStack b = c.bag; c.bag = ItemStack.EMPTY; Kindred.set(c, n -> n.remove("Bag")); q.getInventory().offerOrDrop(b); c.playSound(SoundEvents.ENTITY_SHEEP_SHEAR, 1, 1); } return ActionResult.SUCCESS; }
		if (!s.isEmpty()) return null;
		if (p instanceof ServerPlayerEntity q && !c.bag.isEmpty()) { if (busy(c)) q.sendMessage(Text.translatable("message.arachnophobia_nightmare.pack_taken"), true); else { BORNE.put(c.bag, c); open(q, c.bag); LOOKS.put(c, java.util.Map.entry(q, q.currentScreenHandler)); } } return ActionResult.SUCCESS;
	}
	private static final Map<ItemStack, Critter> BORNE = new java.util.WeakHashMap<>(); private static final Map<Critter, Map.Entry<ServerPlayerEntity, net.minecraft.screen.ScreenHandler>> LOOKS = new java.util.WeakHashMap<>();
	private static boolean busy(Critter c) { var e = LOOKS.get(c); return e != null && !e.getKey().isDisconnected() && e.getKey().currentScreenHandler == e.getValue() && e.getValue() != e.getKey().playerScreenHandler; }
	private static boolean on(PlayerEntity p, ItemStack bag) { for (ItemStack s : Jewels.worn(p)) if (s == bag) return true; return false; }
	/** Set down on the ground: one looks into it at a time. */
	private static final Map<ItemStack, LyingEntity> OPEN = new java.util.WeakHashMap<>();
	private static boolean lies(ItemStack bag, PlayerEntity p) { Critter c = BORNE.get(bag); if (c != null && c.bag == bag && c.isAlive() && c.squaredDistanceTo(p) < 64) return true; for (LyingEntity e : OPEN.values()) if (e.bag == bag && !e.isRemoved() && e.getPos().isWithinDistance(p.getPos(), 8)) return true; return false; }
	/** For the great window, whose own rules know only the inventory. */
	static boolean reach(ItemStack bag, PlayerEntity p) { return lies(bag, p) || on(p, bag); }
	public static net.minecraft.block.Block LYING; public static net.minecraft.block.entity.BlockEntityType<LyingEntity> LYING_TYPE;
	public static final class Lying extends net.minecraft.block.Block implements net.minecraft.block.BlockEntityProvider {
		public static final net.minecraft.state.property.IntProperty SIZE = net.minecraft.state.property.IntProperty.of("size", 0, 5); private static final net.minecraft.util.shape.VoxelShape SHAPE = createCuboidShape(2, 0, 2, 14, 13, 14);
		Lying(Settings s) { super(s); setDefaultState(getStateManager().getDefaultState().with(SIZE, 0).with(net.minecraft.state.property.Properties.HORIZONTAL_FACING, net.minecraft.util.math.Direction.NORTH)); }
		@Override protected void appendProperties(net.minecraft.state.StateManager.Builder<net.minecraft.block.Block, net.minecraft.block.BlockState> b) { b.add(SIZE, net.minecraft.state.property.Properties.HORIZONTAL_FACING); }
		@Override protected net.minecraft.util.shape.VoxelShape getOutlineShape(net.minecraft.block.BlockState s, net.minecraft.world.BlockView w, net.minecraft.util.math.BlockPos p, net.minecraft.block.ShapeContext c) { return SHAPE; }
		@Override public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) { return new LyingEntity(p, s); }
		@Override protected ActionResult onUse(net.minecraft.block.BlockState s, World w, net.minecraft.util.math.BlockPos at, PlayerEntity p, net.minecraft.util.hit.BlockHitResult hit) {
			if (!(p instanceof ServerPlayerEntity q) || !(w.getBlockEntity(at) instanceof LyingEntity e)) return ActionResult.SUCCESS; if (e.taken()) { q.sendMessage(Text.translatable("message.arachnophobia_nightmare.pack_taken"), true); return ActionResult.SUCCESS; }
			if (q.isSneaking() && q.getMainHandStack().isEmpty()) { q.setStackInHand(Hand.MAIN_HAND, e.bag); e.bag = ItemStack.EMPTY; w.removeBlock(at, false); return ActionResult.SUCCESS; }
			OPEN.put(e.bag, e); Satchel.open(q, e.bag); e.by = q; e.window = q.currentScreenHandler; return ActionResult.SUCCESS;
		}
		@Override protected void onStateReplaced(net.minecraft.block.BlockState s, World w, net.minecraft.util.math.BlockPos at, net.minecraft.block.BlockState now, boolean moved) { if (!s.isOf(now.getBlock()) && w.getBlockEntity(at) instanceof LyingEntity e) { if (e.taken()) e.by.closeHandledScreen(); if (!e.bag.isEmpty()) dropStack(w, at, e.bag); e.bag = ItemStack.EMPTY; } super.onStateReplaced(s, w, at, now, moved); }
		@Override protected ItemStack getPickStack(net.minecraft.world.WorldView w, net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s, boolean data) { return new ItemStack(ALL.get(Size.values()[s.get(SIZE)])); }
	}
	public static final class LyingEntity extends net.minecraft.block.entity.BlockEntity implements net.minecraft.util.Clearable {
		ItemStack bag = ItemStack.EMPTY; private ServerPlayerEntity by; private net.minecraft.screen.ScreenHandler window;
		LyingEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) { super(LYING_TYPE, p, s); }
		boolean taken() { return by != null && !by.isDisconnected() && window != null && by.currentScreenHandler == window && window != by.playerScreenHandler; }
		@Override public void clear() { bag = ItemStack.EMPTY; }
		@Override protected void writeNbt(net.minecraft.nbt.NbtCompound n, net.minecraft.registry.RegistryWrapper.WrapperLookup r) { super.writeNbt(n, r); if (!bag.isEmpty()) n.put("Bag", bag.toNbt(r)); }
		@Override protected void readNbt(net.minecraft.nbt.NbtCompound n, net.minecraft.registry.RegistryWrapper.WrapperLookup r) { super.readNbt(n, r); bag = n.contains("Bag") ? ItemStack.fromNbt(r, n.get("Bag")).orElse(ItemStack.EMPTY) : ItemStack.EMPTY; }
	}

	public static final class Pack extends Item {
		public final Size size;
		/** Crouching: down on the ground. */
		@Override public ActionResult useOnBlock(net.minecraft.item.ItemUsageContext c) {
			PlayerEntity p = c.getPlayer(); if (p == null || !p.isSneaking()) return ActionResult.PASS; World w = c.getWorld(); var pc = new net.minecraft.item.ItemPlacementContext(c); var at = pc.getBlockPos();
			if (!pc.canPlace() || !p.canModifyAt(w instanceof net.minecraft.server.world.ServerWorld sw ? sw : null, at) || !w.getBlockState(at.down()).isSideSolidFullSquare(w, at.down(), net.minecraft.util.math.Direction.UP)) return ActionResult.FAIL; if (w.isClient) return ActionResult.SUCCESS;
			w.setBlockState(at, LYING.getDefaultState().with(Lying.SIZE, size.ordinal()).with(net.minecraft.state.property.Properties.HORIZONTAL_FACING, c.getHorizontalPlayerFacing().getOpposite())); if (!(w.getBlockEntity(at) instanceof LyingEntity e)) return ActionResult.FAIL;
			e.bag = c.getStack().copyWithCount(1); e.markDirty(); c.getStack().decrement(1); w.playSound(null, at, SoundEvents.BLOCK_WOOL_PLACE, SoundCategory.BLOCKS, 1, .8f); return ActionResult.SUCCESS;
		}
		/** The right button on it in the inventory. */
		@Override public boolean onClicked(ItemStack s, ItemStack other, Slot slot, net.minecraft.util.ClickType click, PlayerEntity p, net.minecraft.inventory.StackReference cursor) {
			if (click != net.minecraft.util.ClickType.RIGHT || !other.isEmpty() || !(slot.inventory instanceof PlayerInventory) || p.currentScreenHandler != p.playerScreenHandler) return false;
			if (p instanceof ServerPlayerEntity q) Arsenal.later(t -> { if (slot.getStack() == s) open(q, s); return false; }); return true;
		}
		Pack(Size z, Settings s) { super(s); size = z; }
		@Override public boolean canBeNested() { return false; }
		@Override public ActionResult use(World w, PlayerEntity p, Hand hand) { if (p instanceof ServerPlayerEntity q) open(q, q.getStackInHand(hand)); return ActionResult.SUCCESS; }
		@Override public void onItemEntityDestroyed(ItemEntity e) { ContainerComponent c = e.getStack().set(DataComponentTypes.CONTAINER, ContainerComponent.DEFAULT); if (c != null) net.minecraft.item.ItemUsage.spawnItemContents(e, c.iterateNonEmptyCopy()); }
		@Override public void appendTooltip(ItemStack s, TooltipContext c, List<Text> t, TooltipType type) {
			t.add(Text.translatable("tooltip.arachnophobia_nightmare.pack", size.room).formatted(Formatting.GRAY)); List<ItemStack> in = new ArrayList<>(); s.getOrDefault(DataComponentTypes.CONTAINER, ContainerComponent.DEFAULT).iterateNonEmptyCopy().forEach(in::add);
			for (int i = 0; i < Math.min(5, in.size()); i++) t.add(Text.literal(" ").append(in.get(i).getName()).append(" x" + in.get(i).getCount()).formatted(Formatting.DARK_GRAY)); if (in.size() > 5) t.add(Text.translatable("container.shulkerBox.more", in.size() - 5).formatted(Formatting.DARK_GRAY));
		}
	}
}
