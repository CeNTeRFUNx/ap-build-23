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
		ServerTickEvents.END_WORLD_TICK.register(w -> { if (w.getTime() % 10 == 0) for (ServerPlayerEntity p : w.getPlayers()) { ItemStack s = find(p); int is = s.isEmpty() ? 0 : ((Pack) s.getItem()).size.ordinal() + 1; if (p.getAttachedOrElse(WORN, 0) != is) p.setAttached(WORN, is); } });
	}
	/** The largest one he has. */
	static ItemStack find(PlayerEntity p) {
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
		@Override public void markDirty() { super.markDirty(); bag.set(DataComponentTypes.CONTAINER, ContainerComponent.fromStacks(heldStacks)); }
	}
	/** An ordinary chest to the client; the server lets nobody move the bag he is looking into, nor put a bag into a bag. */
	private static final class Bag extends GenericContainerScreenHandler {
		private final ItemStack bag;
		Bag(Size z, int id, PlayerInventory inv, Inside in, ItemStack bag) {
			super(z.type(), id, inv, in, z.room / 9); this.bag = bag;
			for (int i = 0; i < z.room; i++) { Slot old = slots.get(i), s = new Slot(in, i, old.x, old.y) { @Override public boolean canInsert(ItemStack q) { return q.getItem().canBeNested(); } }; s.id = i; slots.set(i, s); }
		}
		@Override public boolean canUse(PlayerEntity p) { PlayerInventory v = p.getInventory(); for (int i = 0; i < v.size(); i++) if (v.getStack(i) == bag) return true; return false; }
		@Override public void onSlotClick(int slot, int button, SlotActionType action, PlayerEntity p) {
			if (slot >= 0 && slot < slots.size() && slots.get(slot).getStack() == bag || action == SlotActionType.SWAP && button >= 0 && button <= PlayerInventory.OFF_HAND_SLOT && p.getInventory().getStack(button) == bag) { syncState(); return; }
			super.onSlotClick(slot, button, action, p);
		}
	}

	public static final class Pack extends Item {
		public final Size size;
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
