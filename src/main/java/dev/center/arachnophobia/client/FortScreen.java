package dev.center.arachnophobia.client;

import dev.center.arachnophobia.Arachnophobia;
import dev.center.arachnophobia.Banner;
import dev.center.arachnophobia.Net;
import dev.center.arachnophobia.War;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;

/** The war table: walls, ballistas, men; each sheet says what the next one costs. */
final class FortScreen extends Screen {
	private static final int W = 316, H = 190, PW = 88, PH = 118; private static final int[] PX = {17, 114, 211}, PY = {17, 24, 14};
	private final Net.Works has; private final int[] have;
	FortScreen(Net.Works w) { super(Text.translatable("block." + Arachnophobia.ID + ".war_table")); has = w; have = new int[] {w.walls(), w.ballistas(), w.men()}; }
	private static Text say(String k, Object... a) { return Text.translatable("fort." + Arachnophobia.ID + "." + k, a); }
	@Override public boolean shouldPause() { return false; }
	private int over(double mx, double my) { double x = mx - (width - W) / 2, y = my - (height - H) / 2; for (int i = 0; i < 3; i++) if (x >= PX[i] && x < PX[i] + PW && y >= PY[i] && y < PY[i] + PH) return i; return -1; }
	private boolean rich(int i) { int[] c = War.price(i, have[i]); return client.player != null && (client.player.isCreative() || client.player.getInventory().count(Items.EMERALD) >= c[0] && client.player.getInventory().count(Banner.STEEL) >= c[1]); }
	@Override public boolean mouseClicked(double x, double y, int b) { int i = over(x, y); if (b != 0 || i < 0) return super.mouseClicked(x, y, b); if (have[i] < War.MOST[i]) ClientPlayNetworking.send(new Net.Order(has.at(), i)); return true; }
	@Override public boolean keyPressed(int k, int s, int m) { if (client.options.inventoryKey.matchesKey(k, s)) { close(); return true; } return super.keyPressed(k, s, m); }
	@Override public void renderBackground(DrawContext c, int mx, int my, float delta) { }

	@Override
	public void render(DrawContext c, int mx, int my, float delta) {
		renderInGameBackground(c); int x0 = (width - W) / 2, y0 = (height - H) / 2, on = over(mx, my), ink = 0xFF35261D; c.drawTexture(RenderLayer::getGuiTextured, Arachnophobia.id("textures/gui/notices.png"), x0, y0, 0, 0, W, H, 512, 256);
		for (int i = 0; i < 3; i++) {
			int x = x0 + PX[i], y = y0 + PY[i]; boolean full = have[i] >= War.MOST[i]; if (on == i && !full) c.fill(x, y, x + PW, y + PH, 0x28FFF2C0); Text head = say("head." + i); c.drawText(textRenderer, head, x + (PW - textRenderer.getWidth(head)) / 2, y + 10, 0xFF7A231C, false);
			int yy = y + 24; for (OrderedText r : textRenderer.wrapLines(say("text." + i), PW - 14)) { if (yy > y + PH - 42) break; c.drawText(textRenderer, r, x + 7, yy, ink, false); yy += 9; }
			for (int k = 0; k < War.MOST[i]; k++) { int q = x + (PW - War.MOST[i] * 11) / 2 + k * 11; c.fill(q, y + PH - 36, q + 8, y + PH - 28, 0xFF7A5230); c.fill(q + 1, y + PH - 35, q + 7, y + PH - 29, k < have[i] ? 0xFF7A231C : 0xFFCDB98A); }
			if (full) { Text t = say("full"); c.drawText(textRenderer, t, x + (PW - textRenderer.getWidth(t)) / 2, y + PH - 16, 0xFF4C6A2C, false); continue; }
			int[] p = War.price(i, have[i]); int tone = rich(i) ? ink : 0xFFA03028; c.drawItem(new ItemStack(Items.EMERALD), x + 6, y + PH - 21); c.drawText(textRenderer, "" + p[0], x + 23, y + PH - 16, tone, false); if (p[1] > 0) { c.drawItem(new ItemStack(Banner.STEEL), x + 42, y + PH - 21); c.drawText(textRenderer, "" + p[1], x + 60, y + PH - 16, tone, false); }
		}
		Text a = say("might", has.might()), b = has.rest() > 0 ? say("wait", has.rest()) : say("ready"); c.drawText(textRenderer, a, x0 + 18, y0 + 151, 0xFFE8D8B4, true); c.drawText(textRenderer, b, x0 + 18, y0 + 165, 0xFFC8B890, true);
	}
}
