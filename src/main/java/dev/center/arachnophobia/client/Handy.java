package dev.center.arachnophobia.client;

import dev.center.arachnophobia.Arachnophobia;
import dev.center.arachnophobia.Net;
import dev.center.arachnophobia.Sorter;
import dev.center.arachnophobia.client.mixin.ScreenBox;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;

/** Small buttons that put a box in order, the wheel button that does the same, and the key of the backpack. */
final class Handy {
	private Handy() { }
	private static KeyBinding pack;
	private static void ask(int what) { if (ClientPlayNetworking.canSend(Net.Open.ID)) ClientPlayNetworking.send(new Net.Open(what)); }
	private static void sort(int what) { MinecraftClient c = MinecraftClient.getInstance(); if (c.player != null && c.player.currentScreenHandler.getCursorStack().isEmpty()) { ask(Net.Open.SORT + what); c.player.playSound(net.minecraft.sound.SoundEvents.ITEM_BUNDLE_INSERT, .5f, 1.4f); } }

	static void register() {
		pack = KeyBindingHelper.registerKeyBinding(new KeyBinding("key." + Arachnophobia.ID + ".pack", org.lwjgl.glfw.GLFW.GLFW_KEY_G, "key.categories.inventory"));
		ClientTickEvents.END_CLIENT_TICK.register(c -> { while (pack.wasPressed()) if (c.player != null && c.currentScreen == null) ask(Net.Open.PACK); });
		ScreenEvents.AFTER_INIT.register((c, screen, w, h) -> {
			if (!(screen instanceof HandledScreen<?> s) || screen instanceof CreativeInventoryScreen || c.player == null || c.player.isSpectator()) return;
			Slot mine = null, box = null; int right = 0;
			for (Slot q : s.getScreenHandler().slots) if (q.inventory instanceof PlayerInventory) { if (q.getIndex() == 17) mine = q; } else { if (box == null || q.y < box.y) box = q; right = Math.max(right, q.x); }
			if (mine != null) Screens.getButtons(screen).add(new Small(s, Sorter.MINE, mine.x + 7, mine.y - 12));
			if (box != null && Sorter.box(s.getScreenHandler())) { int x = Math.max(right, mine == null ? 0 : mine.x); Screens.getButtons(screen).add(new Small(s, Sorter.CHEST, x + 7, box.y - 12)); Screens.getButtons(screen).add(new Small(s, Sorter.STASH, x - 4, box.y - 12)); }
			ScreenMouseEvents.allowMouseClick(screen).register((q, mx, my, b) -> {
				if (b != 2 || c.player.isCreative()) return true; Slot at = ((ScreenBox) s).arachnophobia$slot(); if (at == null) return true;
				if (at.inventory instanceof PlayerInventory) { if (at.getIndex() >= 36) return true; sort(Sorter.MINE); } else if (Sorter.box(s.getScreenHandler())) sort(Sorter.CHEST); else return true; return false;
			});
		});
	}

	/** Nine by nine: three bars of falling length, or an arrow into a box. */
	private static final class Small extends ButtonWidget {
		private final HandledScreen<?> in; private final int what, dx, dy;
		Small(HandledScreen<?> in, int what, int dx, int dy) { super(0, 0, 9, 9, Text.translatable("gui." + Arachnophobia.ID + ".sort" + what), b -> sort(what), DEFAULT_NARRATION_SUPPLIER); this.in = in; this.what = what; this.dx = dx; this.dy = dy; setTooltip(Tooltip.of(getMessage())); place(); }
		/** The recipe book pushes the window aside. */
		private void place() { ScreenBox b = (ScreenBox) in; setPosition(b.arachnophobia$x() + dx, b.arachnophobia$y() + dy); }
		@Override protected void renderWidget(DrawContext d, int mx, int my, float delta) {
			place(); int x = getX(), y = getY(), ink = isSelected() ? 0xFF7A2E22 : 0xFF4A4038; d.fill(x, y, x + 9, y + 9, 0xFF2E2824); d.fill(x + 1, y + 1, x + 8, y + 8, isSelected() ? 0xFFF0DDB4 : 0xFFD2C8B8);
			if (what == Sorter.STASH) { d.fill(x + 4, y + 1, x + 5, y + 5, ink); d.fill(x + 3, y + 4, x + 6, y + 5, ink); d.fill(x + 2, y + 3, x + 7, y + 4, ink); d.fill(x + 2, y + 7, x + 7, y + 8, ink); }
			else { d.fill(x + 2, y + 2, x + 7, y + 3, ink); d.fill(x + 2, y + 4, x + 6, y + 5, ink); d.fill(x + 2, y + 6, x + 4, y + 7, ink); }
		}
	}
}
