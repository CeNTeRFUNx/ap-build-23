package dev.center.arachnophobia.client;

import java.util.List;

import dev.center.arachnophobia.Arachnophobia;
import dev.center.arachnophobia.Bench;
import dev.center.arachnophobia.Jewels;
import dev.center.arachnophobia.Net;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** The windows of the mod: what is worn, the Hive Bench, the Gene Table. */
final class Panels {
	private Panels() { }
	private static Identifier art(String n) { return Arachnophobia.id("textures/gui/" + n + ".png"); }
	private static Text say(String k) { return Text.translatable("gui." + Arachnophobia.ID + "." + k); }
	private static KeyBinding key;

	static void register() {
		HandledScreens.register(Jewels.PANEL_TYPE, Worn::new); HandledScreens.register(Bench.FORGE, Forge::new); HandledScreens.register(Bench.SPLICE, Splice::new); for (var t : dev.center.arachnophobia.Runes.TYPES) HandledScreens.register(t, Smithy::new);
		key = KeyBindingHelper.registerKeyBinding(new KeyBinding("key." + Arachnophobia.ID + ".jewels", org.lwjgl.glfw.GLFW.GLFW_KEY_B, "key.categories.inventory"));
		KeyBinding craft = KeyBindingHelper.registerKeyBinding(new KeyBinding("key." + Arachnophobia.ID + ".mastery", org.lwjgl.glfw.GLFW.GLFW_KEY_K, "key.categories.inventory")), snare = KeyBindingHelper.registerKeyBinding(new KeyBinding("key." + Arachnophobia.ID + ".snare", org.lwjgl.glfw.GLFW.GLFW_KEY_Z, "key.categories.gameplay"));
		ClientTickEvents.END_CLIENT_TICK.register(c -> { while (craft.wasPressed()) if (c.player != null && c.currentScreen == null && ClientPlayNetworking.canSend(Net.Learn.ID)) ClientPlayNetworking.send(new Net.Learn(Net.Learn.SHOW)); while (snare.wasPressed()) if (c.player != null && c.currentScreen == null && ClientPlayNetworking.canSend(Net.Learn.ID)) ClientPlayNetworking.send(new Net.Learn(Net.Learn.SNARE)); });
		ClientPlayNetworking.registerGlobalReceiver(Net.Learned.ID, (p, c) -> c.client().execute(() -> c.client().setScreen(new MasteryScreen(p))));
		ClientTickEvents.END_CLIENT_TICK.register(c -> { while (key.wasPressed()) if (c.player != null && c.currentScreen == null) ask(); });
		ScreenEvents.AFTER_INIT.register((c, screen, w, h) -> { // a small door next to the recipe book
			if (!(screen instanceof InventoryScreen s) || c.player == null || c.player.isCreative()) return;
			ButtonWidget b = new Door(w, h); net.fabricmc.fabric.api.client.screen.v1.Screens.getButtons(s).add(b);
		});
	}
	static void ask() { if (ClientPlayNetworking.canSend(Net.Open.ID)) ClientPlayNetworking.send(new Net.Open(Net.Open.JEWELS)); }

	private static final class Door extends ButtonWidget {
		private final int wide, high;
		Door(int w, int h) { super(0, 0, 18, 18, Text.empty(), b -> ask(), DEFAULT_NARRATION_SUPPLIER); wide = w; high = h; setTooltip(Tooltip.of(say("jewels"))); place(); }
		/** The book pushes the window aside: so must the door go. */
		private void place() { var s = MinecraftClient.getInstance().currentScreen; int x = (wide - 176) / 2; if (s instanceof InventoryScreen i && book(i)) x += 77; setPosition(x + 126, high / 2 - 22); }
		private static boolean book(InventoryScreen i) { return MinecraftClient.getInstance().player != null && MinecraftClient.getInstance().player.getRecipeBook().isGuiOpen(net.minecraft.recipe.book.RecipeBookType.CRAFTING) && i.width >= 379; }
		@Override protected void renderWidget(DrawContext d, int mx, int my, float delta) { place(); d.drawTexture(RenderLayer::getGuiTextured, art("door"), getX(), getY(), 0, isSelected() ? 18 : 0, 18, 18, 18, 36); }
	}

	private static final String[] KIN = {"formic", "lunamoth", "mantid", "scolo", "serpentine", "wild", "sea", "machine"};
	private static final class Worn extends HandledScreen<Jewels.Panel> {
		Worn(Jewels.Panel h, PlayerInventory inv, Text title) { super(h, inv, title); backgroundWidth = 236; backgroundHeight = 210; titleX = 8; titleY = 6; playerInventoryTitleY = 117; }
		@Override protected void drawBackground(DrawContext d, float delta, int mx, int my) {
			d.drawTexture(RenderLayer::getGuiTextured, art("jewels"), x, y, 0, 0, backgroundWidth, backgroundHeight, 256, 256);
			for (int i = 0; i < Jewels.PANEL.length; i++) if (!handler.getSlot(i).hasStack()) d.drawTexture(RenderLayer::getGuiTextured, art("jewels"), x + Jewels.slotX(i), y + Jewels.slotY(i), i * 16, 214, 16, 16, 256, 256);
			InventoryScreen.drawEntity(d, x + 27, y + 19, x + 77, y + 87, 30, .0625f, mx, my, client.player);
		}
		@Override protected void drawForeground(DrawContext d, int mx, int my) {
			d.drawText(textRenderer, title, titleX, titleY, 0xE8D6B0, false); d.drawText(textRenderer, playerInventoryTitle, 8, playerInventoryTitleY, 0xB8A488, false);
			int line = 21; // who favours you
			for (String kin : KIN) {
				int n = 0; for (int i = 0; i < Jewels.PANEL.length; i++) { ItemStack s = handler.getSlot(i).getStack(); for (Jewels.Jewel j : Jewels.Jewel.values()) if (j.kin.equals(kin) && (s.isOf(Jewels.get(j)) || Jewels.second(s) == j)) n++; }
				boolean on = n >= 3; d.drawText(textRenderer, Text.translatable("kin." + Arachnophobia.ID + "." + kin), 104, line, on ? 0xFFD68A : n > 0 ? 0xD8C8B0 : 0x7A6A62, false);
				for (int k = 0; k < 3; k++) d.fill(206 + k * 8, line + 1, 212 + k * 8, line + 7, k < n ? on ? 0xFFFFC85A : 0xFFB48A4A : 0xFF33262A); line += 8;
			}
		}
		@Override public void render(DrawContext d, int mx, int my, float delta) {
			super.render(d, mx, my, delta); drawMouseoverTooltip(d, mx, my);
			if (mx >= x + 104 && mx < x + 232 && my >= y + 19 && my < y + 85) { String[] kin = KIN; int i = (my - y - 19) / 8; if (i < KIN.length) d.drawOrderedTooltip(textRenderer, textRenderer.wrapLines(Text.translatable("favour." + Arachnophobia.ID + "." + kin[i]), 180), mx, my); }
			else for (int i = 0; i < Jewels.PANEL.length; i++) if (handler.getCursorStack().isEmpty() && !handler.getSlot(i).hasStack() && isPointWithinBounds(Jewels.slotX(i), Jewels.slotY(i), 16, 16, mx, my)) d.drawTooltip(textRenderer, Text.translatable("place." + Arachnophobia.ID + "." + Jewels.PANEL[i].name().toLowerCase(java.util.Locale.ROOT)), mx, my);
		}
	}

	/** Left the list, right the chosen thing turning in the light, below it the price. */
	private static final class Forge extends HandledScreen<Bench.Forge> {
		private static final int COLS = 5, ROWS = 6;
		private int chosen, top; private ArachnoMenu.Plate make;
		Forge(Bench.Forge h, PlayerInventory inv, Text title) { super(h, inv, title); backgroundWidth = 256; backgroundHeight = 224; titleX = 10; titleY = 7; playerInventoryTitleX = 48; playerInventoryTitleY = 131; }
		@Override protected void init() {
			super.init(); make = addDrawableChild(new ArachnoMenu.Plate(x + 172, y + 108, 74, 18, say("make"), null, () -> client.interactionManager.clickButton(handler.syncId, chosen)));
		}
		private int rows() { return (Bench.JOBS.size() + COLS - 1) / COLS; }
		@Override protected void drawBackground(DrawContext d, float delta, int mx, int my) {
			d.drawTexture(RenderLayer::getGuiTextured, art("hive_bench"), x, y, 0, 0, backgroundWidth, backgroundHeight, 256, 256); top = Math.clamp(top, 0, Math.max(0, rows() - ROWS));
			for (int r = 0; r < ROWS; r++) for (int c = 0; c < COLS; c++) {
				int i = (r + top) * COLS + c; if (i >= Bench.JOBS.size()) continue; int px = x + 11 + c * 18, py = y + 20 + r * 18; Bench.Job j = Bench.JOBS.get(i); boolean can = Bench.can(handler.bag, j);
				d.fill(px, py, px + 16, py + 16, i == chosen ? 0xFFB07A34 : can ? 0xFF4A3A30 : 0xFF2A2024); d.drawItem(j.result(), px, py); if (!can) d.fill(RenderLayer.getGuiOverlay(), px, py, px + 16, py + 16, 0x90201418);
			}
			if (rows() > ROWS) { int h = 106 * ROWS / rows(); d.fill(x + 103, y + 20, x + 106, y + 126, 0xFF1A1216); int t = y + 20 + (106 - h) * top / (rows() - ROWS); d.fill(x + 103, t, x + 106, t + h, 0xFFC89048); }
			Bench.Job j = Bench.JOBS.get(chosen); ItemStack s = j.result(); make.active = Bench.can(handler.bag, j);
			d.getMatrices().push(); d.getMatrices().translate(x + 124, y + 30, 100); d.getMatrices().scale(2.25f, 2.25f, 1); d.drawItem(s, 0, 0); d.getMatrices().pop();
			int line = y + 22; for (OrderedText t : textRenderer.wrapLines(s.getName(), 78)) { d.drawText(textRenderer, t, x + 172, line, 0xFFE8D6B0, false); line += 10; }
			List<ItemStack> need = j.need(); for (int i = 0; i < need.size(); i++) { ItemStack q = need.get(i); int px = x + 118 + i % 2 * 64, py = y + 72 + i / 2 * 18; int have = Bench.count(handler.bag, q.getItem()); d.drawItem(q.copyWithCount(1), px, py); d.drawText(textRenderer, have + "/" + q.getCount(), px + 19, py + 5, have >= q.getCount() ? 0xFFA8D878 : 0xFFE0705A, false); }
		}
		@Override protected void drawForeground(DrawContext d, int mx, int my) { d.drawText(textRenderer, title, titleX, titleY, 0xE8D6B0, false); d.drawText(textRenderer, playerInventoryTitle, playerInventoryTitleX, playerInventoryTitleY, 0xB8A488, false); }
		private int at(double mx, double my) { int c = (int) Math.floor((mx - x - 11) / 18), r = (int) Math.floor((my - y - 20) / 18); if (c < 0 || r < 0 || c >= COLS || r >= ROWS) return -1; int i = (r + top) * COLS + c; return i < Bench.JOBS.size() ? i : -1; }
		@Override public boolean mouseClicked(double mx, double my, int b) { int i = at(mx, my); if (i >= 0) { chosen = i; client.getSoundManager().play(net.minecraft.client.sound.PositionedSoundInstance.master(net.minecraft.sound.SoundEvents.UI_STONECUTTER_SELECT_RECIPE, 1)); return true; } return super.mouseClicked(mx, my, b); }
		@Override public boolean mouseScrolled(double mx, double my, double h, double v) { top = Math.clamp(top - (int) Math.signum(v), 0, Math.max(0, rows() - ROWS)); return true; }
		@Override public void render(DrawContext d, int mx, int my, float delta) {
			super.render(d, mx, my, delta); drawMouseoverTooltip(d, mx, my); int i = at(mx, my); if (i >= 0) d.drawItemTooltip(textRenderer, Bench.JOBS.get(i).result(), mx, my);
			List<ItemStack> need = Bench.JOBS.get(chosen).need(); for (int k = 0; k < need.size(); k++) if (isPointWithinBounds(118 + k % 2 * 64, 72 + k / 2 * 18, 16, 16, mx, my)) d.drawItemTooltip(textRenderer, need.get(k), mx, my);
			if (isPointWithinBounds(118, 24, 44, 44, mx, my)) d.drawItemTooltip(textRenderer, Bench.JOBS.get(chosen).result(), mx, my);
		}
	}

	private static final class Splice extends HandledScreen<Bench.Splice> {
		Splice(Bench.Splice h, PlayerInventory inv, Text title) { super(h, inv, title); backgroundWidth = 176; backgroundHeight = 170; titleY = 6; playerInventoryTitleY = 77; }
		@Override protected void drawBackground(DrawContext d, float delta, int mx, int my) {
			d.drawTexture(RenderLayer::getGuiTextured, art("gene_table"), x, y, 0, 0, backgroundWidth, backgroundHeight, 256, 256);
			if (handler.getSlot(3).hasStack()) { double t = System.currentTimeMillis() / 260.0; for (int i = 0; i < 20; i++) { int px = x + 84 + i * 2; d.fill(px, y + 44 + (int) (Math.sin(t + i * .5) * 5), px + 2, y + 46 + (int) (Math.sin(t + i * .5) * 5), 0xFFE0584A); d.fill(px, y + 44 - (int) (Math.sin(t + i * .5) * 5), px + 2, y + 46 - (int) (Math.sin(t + i * .5) * 5), 0xFFF0C860); } }
		}
		@Override protected void drawForeground(DrawContext d, int mx, int my) { d.drawText(textRenderer, title, titleX, titleY, 0xE8D6B0, false); d.drawText(textRenderer, playerInventoryTitle, playerInventoryTitleX, playerInventoryTitleY, 0xB8A488, false); }
		@Override public void render(DrawContext d, int mx, int my, float delta) {
			super.render(d, mx, my, delta); drawMouseoverTooltip(d, mx, my); if (!handler.getCursorStack().isEmpty()) return;
			String[] k = {"thing", "gene", "ichor"}; int[][] p = {{26, 36}, {62, 20}, {62, 52}}; for (int i = 0; i < 3; i++) if (!handler.getSlot(i).hasStack() && isPointWithinBounds(p[i][0], p[i][1], 16, 16, mx, my)) d.drawOrderedTooltip(textRenderer, textRenderer.wrapLines(say(k[i]), 190), mx, my);
		}
	}
}
