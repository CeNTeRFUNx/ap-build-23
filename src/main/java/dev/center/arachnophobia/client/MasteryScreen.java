package dev.center.arachnophobia.client;

import dev.center.arachnophobia.Arachnophobia;
import dev.center.arachnophobia.Mastery;
import dev.center.arachnophobia.Net;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Three threads hang from one knot; the lit part of each is what the hunter knows. */
final class MasteryScreen extends Screen {
	private static final Identifier ART = Arachnophobia.id("textures/gui/mastery.png");
	private static final int W = 300, H = 212; private static final int[] X = {54, 150, 246}, TONE = {0xFFE8C46A, 0xFFE9E2F4, 0xFF9BE04A};
	private final Net.Learned l; private final int[] rank;
	MasteryScreen(Net.Learned l) { super(say("title")); this.l = l; rank = new int[] {l.blade(), l.snare(), l.venom()}; }
	private static Text say(String k, Object... a) { return Text.translatable("mastery." + Arachnophobia.ID + "." + k, a); }
	@Override public boolean shouldPause() { return false; }
	private int left() { return (width - W) / 2; }
	private int top() { return (height - H) / 2; }
	private static int y(int step) { return 56 + step * 27; }
	/** branch * 8 + step, or -1. */
	private int over(double mx, double my) { for (int b = 0; b < 3; b++) for (int s = 0; s < Mastery.STEPS; s++) if (Math.abs(mx - left() - X[b]) < 12 && Math.abs(my - top() - y(s)) < 12) return b * 8 + s; return -1; }
	private boolean can(int b) { return rank[b] < Mastery.STEPS && l.points() >= Mastery.COST[rank[b]]; }
	@Override public boolean mouseClicked(double x, double y, int k) { int o = over(x, y); if (k != 0 || o < 0) return super.mouseClicked(x, y, k); if (o % 8 == rank[o / 8] && can(o / 8)) ClientPlayNetworking.send(new Net.Learn(o / 8)); return true; }
	@Override public boolean keyPressed(int k, int s, int m) { if (client.options.inventoryKey.matchesKey(k, s) || k == org.lwjgl.glfw.GLFW.GLFW_KEY_K) { close(); return true; } return super.keyPressed(k, s, m); }
	@Override public void renderBackground(DrawContext c, int mx, int my, float delta) { }

	@Override
	public void render(DrawContext c, int mx, int my, float delta) {
		renderInGameBackground(c); int x0 = left(), y0 = top(), on = over(mx, my); c.drawTexture(RenderLayer::getGuiTextured, ART, x0, y0, 0, 0, W, H, 512, 256);
		Text pts = say("points", l.points()); c.drawText(textRenderer, title, x0 + (W - textRenderer.getWidth(title)) / 2, y0 + 10, 0xFFE8D8B4, true); c.drawText(textRenderer, pts, x0 + (W - textRenderer.getWidth(pts)) / 2, y0 + 22, l.points() > 0 ? 0xFFFFD268 : 0xFF8C8078, true);
		for (int b = 0; b < 3; b++) {
			Text n = say("branch." + b); c.drawText(textRenderer, n, x0 + X[b] - textRenderer.getWidth(n) / 2, y0 + 36, TONE[b], true);
			for (int s = 0; s < Mastery.STEPS; s++) {
				int x = x0 + X[b], y = y0 + y(s); boolean has = s < rank[b], next = s == rank[b] && can(b); if (s > 0) c.fill(x - 1, y - 17, x + 1, y - 10, has ? TONE[b] : 0xFF3A3038);
				c.drawTexture(RenderLayer::getGuiTextured, ART, x - 11, y - 11, 302 + (has ? 44 : next ? 22 : 0), 0, 22, 22, 512, 256); c.drawTexture(RenderLayer::getGuiTextured, ART, x - 8, y - 8, 302 + s * 16, 24 + b * 16, 16, 16, 512, 256, has ? -1 : next ? 0xFFC8C0B8 : 0xFF605860); if (on == b * 8 + s) c.fill(x - 9, y - 9, x + 9, y + 9, 0x30FFFFFF);
			}
		}
		if (on >= 0) { int b = on / 8, s = on % 8; java.util.List<Text> t = new java.util.ArrayList<>(); t.add(say("step." + b + "." + s).copy().withColor(TONE[b])); t.add(say("step." + b + "." + s + ".text")); if (s >= rank[b]) t.add(say(s > rank[b] ? "later" : "cost", Mastery.COST[s]).copy().withColor(s == rank[b] && can(b) ? 0xFFD268 : 0xA05048)); c.drawTooltip(textRenderer, t, mx, my); }
	}
}
