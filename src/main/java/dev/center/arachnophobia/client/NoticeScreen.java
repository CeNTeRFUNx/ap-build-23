package dev.center.arachnophobia.client;

import java.util.List;

import dev.center.arachnophobia.Arachnophobia;
import dev.center.arachnophobia.Net;
import dev.center.arachnophobia.Tasks;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Three sheets of paper on a board; under them what the reader has promised already. */
final class NoticeScreen extends Screen {
	private static final Identifier ART = Arachnophobia.id("textures/gui/notices.png");
	private static final int W = 316, H = 190, PW = 88, PH = 118; private static final int[] PX = {17, 114, 211}, PY = {17, 24, 14};
	private final Net.Notes notes;
	NoticeScreen(Net.Notes n) { super(Text.translatable("block." + Arachnophobia.ID + ".notice_board")); notes = n; }
	@Override public boolean shouldPause() { return false; }
	private static Text say(String k, Object... a) { return Text.translatable("notice." + Arachnophobia.ID + "." + k, a); }
	private int left() { return (width - W) / 2; }
	private int top() { return (height - H) / 2; }
	private boolean busy() { return !notes.mine().isEmpty(); }
	private boolean handed() { return notes.mine().startsWith("k:") || notes.mine().startsWith("b:"); }
	/** 0-2 the sheets, 3 and 4 the buttons below, -1 nothing. */
	private int over(double mx, double my) {
		double x = mx - left(), y = my - top(); if (!busy()) { for (int i = 0; i < Math.min(3, notes.notes().size()); i++) if (x >= PX[i] && x < PX[i] + PW && y >= PY[i] && y < PY[i] + PH) return i; return -1; }
		return y < 162 || y >= 180 ? -1 : handed() && x >= 150 && x < 224 ? 3 : x >= 228 && x < 302 ? 4 : -1;
	}
	@Override public boolean mouseClicked(double x, double y, int b) {
		int i = over(x, y); if (b != 0 || i < 0) return super.mouseClicked(x, y, b); ClientPlayNetworking.send(new Net.Pick(notes.at(), i)); client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.ITEM_BOOK_PAGE_TURN, 1)); if (i < 3) close(); return true;
	}
	@Override public boolean keyPressed(int k, int s, int m) { if (client.options.inventoryKey.matchesKey(k, s)) { close(); return true; } return super.keyPressed(k, s, m); }

	@Override
	public void render(DrawContext c, int mx, int my, float delta) {
		renderInGameBackground(c); int x0 = left(), y0 = top(), on = over(mx, my); c.drawTexture(RenderLayer::getGuiTextured, ART, x0, y0, 0, 0, W, H, 512, 256);
		List<String> l = notes.notes();
		for (int i = 0; i < Math.min(3, l.size()); i++) {
			String t = l.get(i); int x = x0 + PX[i], y = y0 + PY[i]; char k = t.startsWith("k:captain") ? 'c' : t.charAt(0); if (on == i) c.fill(x, y, x + PW, y + PH, 0x28FFF2C0); int in = 0xFF35261D;
			Text head = say("head." + k); c.drawText(textRenderer, head, x + (PW - textRenderer.getWidth(head)) / 2, y + 10, 0xFF7A231C, false); int yy = y + 24;
			for (OrderedText r : textRenderer.wrapLines(say("text." + k, k == 'k' || k == 'b' ? Tasks.line(t, 0) : ""), PW - 14)) { if (yy > y + PH - 30) break; c.drawText(textRenderer, r, x + 7, yy, in, false); yy += 9; }
			c.drawItem(new ItemStack(Items.EMERALD), x + PW / 2 - 18, y + PH - 21); c.drawText(textRenderer, "× " + Tasks.pay(t), x + PW / 2 + 1, y + PH - 16, in, false); if (busy()) c.fill(x, y, x + PW, y + PH, 0x66120C08);
		}
		if (!busy()) { Text q = say("choose"); c.drawText(textRenderer, q, x0 + (W - textRenderer.getWidth(q)) / 2, y0 + 167, 0xFFE8D8B4, true); return; }
		int y = y0 + 148; for (OrderedText r : textRenderer.wrapLines(Tasks.line(notes.mine(), Math.max(0, notes.done())), W - 34)) { c.drawText(textRenderer, r, x0 + 17, y, 0xFFE8D8B4, true); y += 9; if (y > y0 + 158) break; }
		if (handed()) button(c, x0 + 150, y0 + 162, say("hand"), on == 3); button(c, x0 + 228, y0 + 162, say("drop"), on == 4);
	}
	private void button(DrawContext c, int x, int y, Text t, boolean on) { c.fill(x, y, x + 74, y + 18, 0xFF1C120B); c.fill(x + 1, y + 1, x + 73, y + 17, on ? 0xFF7A5230 : 0xFF553720); c.fill(x + 1, y + 1, x + 73, y + 2, 0x40FFFFFF); c.drawText(textRenderer, t, x + (74 - textRenderer.getWidth(t)) / 2, y + 5, 0xFFF4E6C4, true); }
	@Override public void renderBackground(DrawContext c, int mx, int my, float delta) { }
}
