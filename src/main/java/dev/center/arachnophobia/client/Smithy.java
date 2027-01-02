package dev.center.arachnophobia.client;

import java.util.ArrayList;
import java.util.List;

import dev.center.arachnophobia.Arachnophobia;
import dev.center.arachnophobia.Jewels;
import dev.center.arachnophobia.Runes;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

/** The windows of the three benches of 2.6. */
final class Smithy extends HandledScreen<Runes.Smith> {
	private static final int ROWS = 5, LX = 44, LY = 22, LW = 196, LH = 21;
	private int top; private ArachnoMenu.Plate go; private List<Runes.Choice> list = List.of(); private ItemStack seen = ItemStack.EMPTY;
	Smithy(Runes.Smith h, PlayerInventory inv, Text title) { super(h, inv, title); backgroundWidth = 256; backgroundHeight = 224; titleX = 10; titleY = 7; playerInventoryTitleX = 48; playerInventoryTitleY = 131; }
	private static Text say(String k, Object... a) { return Text.translatable("gui." + Arachnophobia.ID + "." + k, a); }
	@Override protected void init() { super.init(); if (handler.kind == Runes.Kind.SALVAGE) go = addDrawableChild(new ArachnoMenu.Plate(x + 166, y + 56, 78, 20, say("salvage"), null, () -> client.interactionManager.clickButton(handler.syncId, 0))); }
	private boolean pays(Runes.Choice c) { return client.player.isCreative() || client.player.experienceLevel >= c.levels() && handler.getSlot(1).getStack().getCount() >= c.lapis(); }
	private static String roman(int n) { String k = "enchantment.level." + n; return net.minecraft.util.Language.getInstance().hasTranslation(k) ? Text.translatable(k).getString() : "" + n; }

	@Override protected void drawBackground(DrawContext d, float delta, int mx, int my) {
		d.drawTexture(RenderLayer::getGuiTextured, Identifier.of(Arachnophobia.ID, "textures/gui/" + handler.kind.id() + ".png"), x, y, 0, 0, backgroundWidth, backgroundHeight, 256, 256); ItemStack s = handler.thing();
		if (handler.kind == Runes.Kind.SALVAGE) { go.active = handler.price() > 0; note(d, say(s.isEmpty() ? "salvage.put" : handler.price() == 0 ? "salvage.no" : "salvage.back"), 166, 24, 80, s.isEmpty() || handler.price() > 0 ? 0xFFD8C8A8 : 0xFFE0705A); note(d, say("salvage.book"), 166, 82, 80, 0xFF9A8A70); return; }
		if (handler.kind == Runes.Kind.ALTAR) {
			if (!ItemStack.areEqual(seen, s)) { seen = s.copy(); list = Runes.choices(s, client.world.getRegistryManager()); } top = Math.clamp(top, 0, Math.max(0, list.size() - ROWS));
			if (list.isEmpty()) { note(d, say(s.isEmpty() ? "altar.put" : "altar.no"), LX + 12, LY + 34, LW - 24, 0xFFD8C8A8); return; } int over = at(mx, my);
			for (int r = 0; r < ROWS && r + top < list.size(); r++) {
				Runes.Choice c = list.get(r + top); int py = y + LY + r * LH, px = x + LX; boolean can = pays(c), hot = over == r + top;
				d.fill(px, py, px + LW, py + LH - 2, can ? hot ? 0xFF8A6030 : 0xFF4C382A : 0xFF2C2422); d.fill(px, py, px + 2, py + LH - 2, c.what().isIn(net.minecraft.registry.tag.EnchantmentTags.TREASURE) ? 0xFFC060E0 : 0xFFD8A048);
				String cost = String.valueOf(c.levels()); d.drawText(textRenderer, trim(c.what().value().description().getString() + " " + roman(c.now() + 1), LW - 62), px + 7, py + 6, can ? 0xFFF2E2BC : 0xFF8C7E6C, false);
				d.drawText(textRenderer, cost, px + LW - 50 - textRenderer.getWidth(cost), py + 6, can ? 0xFF9AE860 : 0xFF7C5A50, true); d.drawItem(new ItemStack(net.minecraft.item.Items.EXPERIENCE_BOTTLE), px + LW - 49, py + 1); d.drawText(textRenderer, String.valueOf(c.lapis()), px + LW - 30, py + 6, can ? 0xFF8CA8FF : 0xFF7C5A50, true); d.drawItem(new ItemStack(net.minecraft.item.Items.LAPIS_LAZULI), px + LW - 18, py + 1);
			}
			if (list.size() > ROWS) { int h = (ROWS * LH - 2) * ROWS / list.size(), full = ROWS * LH - 2 - h; d.fill(x + 243, y + LY, x + 246, y + LY + ROWS * LH - 2, 0xFF1A1216); int t = y + LY + full * top / (list.size() - ROWS); d.fill(x + 243, t, x + 246, t + h, 0xFFC89048); }
			return;
		}
		ItemStack b = handler.getSlot(1).getStack(), out = handler.getSlot(2).getStack();
		if (!out.isEmpty()) { boolean can = client.player.isCreative() || client.player.experienceLevel >= handler.price(); Text t = say("anvil.cost", handler.price()); d.drawText(textRenderer, t, x + 128 - textRenderer.getWidth(t) / 2, y + 92, can ? 0xFF9AE860 : 0xFFE0705A, true); }
		List<Text> h = hints(s); int py = 20; for (Text t : h) py = note(d, t, 14, py, 230, 0xFFD8C8A8) + 2; if (!s.isEmpty() && !b.isEmpty() && out.isEmpty()) { Text t = say("anvil.no"); d.drawText(textRenderer, t, x + 128 - textRenderer.getWidth(t) / 2, y + 92, 0xFFE0705A, false); }
		// what the next stage asks for, to be seen and not only read
		String[] want = s.isEmpty() ? null : Jewels.is(s) ? Jewels.level(s) < 3 ? new String[] {Jewels.TOLL[Jewels.level(s)]} : null : Runes.stages(s) && Runes.stage(s) < Runes.STAGES ? Runes.TOLL[Runes.stage(s)] : null; if (want == null) return; int much = Jewels.is(s) ? Jewels.MUCH[Jewels.level(s)] : Runes.MUCH[Runes.stage(s)];
		Text t = say("anvil.next"); int px = x + 14; d.drawText(textRenderer, t, px, y + 112, 0xFFB8A488, false); px += textRenderer.getWidth(t) + 6; for (String k : want) { ItemStack q = new ItemStack(Registries.ITEM.get(Arachnophobia.id(k)), much); d.drawItem(q, px, y + 107); d.drawStackOverlay(textRenderer, q, px, y + 107); px += 20; }
	}
	private List<Text> hints(ItemStack s) {
		List<Text> l = new ArrayList<>(); if (s.isEmpty()) { l.add(say("anvil.put")); return l; } if (Jewels.is(s)) { l.add(say("anvil.jewel", Jewels.level(s))); if (Jewels.second(s) == null) l.add(say("anvil.merge")); return l; }
		if (Runes.stages(s)) l.add(say(Runes.suit(s) ? "anvil.stage.suit" : "anvil.stage.arm", Runes.stage(s), Runes.STAGES)); l.add(say("anvil.book")); return l;
	}
	private String trim(String s, int w) { return textRenderer.getWidth(s) <= w ? s : textRenderer.trimToWidth(s, w - 6) + "…"; }
	private int note(DrawContext d, Text t, int px, int py, int w, int color) { TextRenderer r = textRenderer; for (var o : r.wrapLines(t, w)) { d.drawText(r, o, x + px, y + py, color, false); py += 10; } return py; }
	@Override protected void drawForeground(DrawContext d, int mx, int my) { d.drawText(textRenderer, title, titleX, titleY, 0xE8D6B0, false); d.drawText(textRenderer, playerInventoryTitle, playerInventoryTitleX, playerInventoryTitleY, 0xB8A488, false); }
	private int at(double mx, double my) { if (handler.kind != Runes.Kind.ALTAR || mx < x + LX || mx >= x + LX + LW || my < y + LY) return -1; int r = (int) ((my - y - LY) / LH); return r < ROWS && r + top < list.size() ? r + top : -1; }
	@Override public boolean mouseClicked(double mx, double my, int b) { int i = at(mx, my); if (i >= 0) { if (pays(list.get(i))) client.interactionManager.clickButton(handler.syncId, i); return true; } return super.mouseClicked(mx, my, b); }
	@Override public boolean mouseScrolled(double mx, double my, double h, double v) { if (handler.kind == Runes.Kind.ALTAR) top = Math.clamp(top - (int) Math.signum(v), 0, Math.max(0, list.size() - ROWS)); return true; }
	@Override public void render(DrawContext d, int mx, int my, float delta) {
		super.render(d, mx, my, delta); drawMouseoverTooltip(d, mx, my); int i = at(mx, my);
		if (i >= 0) { var c = list.get(i); List<Text> t = new ArrayList<>(); t.add(c.what().value().description().copy().append(" " + roman(c.now() + 1) + " / " + roman(c.what().value().getMaxLevel())).formatted(Formatting.GOLD)); Text about = Lore.about(c.what()); if (about != null) for (String line : Lore.wrap(about.getString(), 44)) t.add(Text.literal(line).formatted(Formatting.GRAY)); d.drawTooltip(textRenderer, t, mx, my); }
	}
}
