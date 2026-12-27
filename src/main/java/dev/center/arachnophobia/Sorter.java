package dev.center.arachnophobia;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.RangedWeaponItem;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.screen.Generic3x3ContainerScreenHandler;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.HopperScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ShulkerBoxScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.network.ServerPlayerEntity;

/** Puts a chest or a bag in order. All of it happens on the server, out of the very stacks that were there. */
public final class Sorter {
	private Sorter() { }
	public static final int CHEST = 0, MINE = 1, STASH = 2;

	/** Only plain boxes: a furnace or a bench has places with a meaning. */
	public static boolean box(ScreenHandler h) { return h instanceof Works.Hoard || h instanceof GenericContainerScreenHandler || h instanceof ShulkerBoxScreenHandler || h instanceof HopperScreenHandler || h instanceof Generic3x3ContainerScreenHandler; }
	private static List<Slot> slots(ScreenHandler h, boolean mine) { List<Slot> l = new ArrayList<>(); for (Slot s : h.slots) if (s.inventory instanceof PlayerInventory ? mine && s.getIndex() >= 9 && s.getIndex() < 36 : !mine) l.add(s); return l; }

	static void run(ServerPlayerEntity p, int what) {
		ScreenHandler h = p.currentScreenHandler; if (p.isSpectator() || !h.canUse(p) || what != MINE && !box(h)) return;
		if (what == STASH) stash(p, h); else sort(p, slots(h, what == MINE));
		h.sendContentUpdates();
	}

	private static void sort(ServerPlayerEntity p, List<Slot> slots) {
		slots.removeIf(s -> s.hasStack() && !s.canTakeItems(p));
		if (p.currentScreenHandler instanceof GenericContainerScreenHandler || p.currentScreenHandler instanceof Works.Hoard) slots.removeIf(s -> s.getStack().getItem() instanceof Satchel.Pack); // the open bag knows its own stack: it stays where it is
		List<ItemStack> all = new ArrayList<>();
		for (Slot s : slots) { ItemStack k = s.getStack().copy(); for (ItemStack o : all) { if (k.isEmpty()) break; if (!ItemStack.areItemsAndComponentsEqual(o, k)) continue; int n = Math.min(k.getCount(), o.getMaxCount() - o.getCount()); if (n > 0) { o.increment(n); k.decrement(n); } } if (!k.isEmpty()) all.add(k); }
		all.sort(ORDER);
		for (int i = 0; i < slots.size(); i++) slots.get(i).setStack(i < all.size() ? all.get(i) : ItemStack.EMPTY);
	}
	/** Everything of mine that the chest already has some of. */
	private static void stash(ServerPlayerEntity p, ScreenHandler h) {
		List<Slot> to = slots(h, false);
		for (Slot s : slots(h, true)) {
			ItemStack k = s.getStack(); if (k.isEmpty() || !s.canTakeItems(p) || to.stream().noneMatch(t -> t.getStack().isOf(k.getItem()))) continue;
			for (Slot t : to) if (t.hasStack() && ItemStack.areItemsAndComponentsEqual(t.getStack(), k)) t.insertStack(k);
			for (Slot t : to) if (!k.isEmpty() && !t.hasStack()) t.insertStack(k);
			if (k.isEmpty()) s.setStack(ItemStack.EMPTY); else s.markDirty();
		}
	}

	private static int kind(ItemStack s) {
		Item i = s.getItem();
		if (s.isIn(ItemTags.SWORDS) || s.isIn(ItemTags.AXES)) return 0; if (s.contains(DataComponentTypes.TOOL)) return 1; if (i instanceof RangedWeaponItem || s.isIn(ItemTags.ARROWS)) return 2; if (s.contains(DataComponentTypes.EQUIPPABLE) && !(i instanceof BlockItem)) return 3;
		if (s.contains(DataComponentTypes.FOOD)) return 4; if (s.contains(DataComponentTypes.POTION_CONTENTS)) return 5; if (i instanceof SpawnEggItem) return 9; return i instanceof BlockItem ? 8 : s.getMaxCount() == 1 ? 6 : 7;
	}
	static final Comparator<ItemStack> ORDER = Comparator.<ItemStack>comparingInt(Sorter::kind).thenComparing(s -> Registries.ITEM.getId(s.getItem()).getPath()).thenComparingInt(ItemStack::getDamage).thenComparing(s -> s.getName().getString()).thenComparingInt(s -> -s.getCount());
}
