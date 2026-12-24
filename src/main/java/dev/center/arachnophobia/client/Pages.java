package dev.center.arachnophobia.client;

import java.util.List;

import dev.center.arachnophobia.Arachnophobia;
import dev.center.arachnophobia.Story;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;

/** The notebook that writes itself: the screen, the note about a new page, words at the edge of hearing and the last page. */
public final class Pages {
	private Pages() { }

	private static final String KEY = "story." + Arachnophobia.ID + ".";
	private static final Identifier BOOK = Arachnophobia.id("textures/gui/journal/book.png");
	private static final int NOTE_MS = 7200, WORD_MS = 3400, LAST_MS = 33_000, LINES = 6;
	static int chapter;
	private static long noteAt = -100_000, wordAt = -100_000, lastAt = -100_000;
	private static int word;
	private static double wordX, wordY;

	static void stop() { chapter = 0; noteAt = wordAt = lastAt = -100_000; }

	static void arrive(int n, int why) {
		chapter = n;
		MinecraftClient c = MinecraftClient.getInstance();
		if (why == 1 || why == 3) { noteAt = Util.getMeasuringTimeMs() + (why == 3 ? LAST_MS : 0); if (why == 1) Audio.flat("quest", .8f, 1); }
		if (why == 4) c.setScreen(new Guide());
		if (why == 2) c.setScreen(new Journal(Math.max(1, n)));
		if (why == 3) { lastAt = Util.getMeasuringTimeMs() + 2500; Audio.flat("lullaby", 1, 1); }
	}
	static void tick(MinecraftClient c) { if (c.player != null && c.player.isSneaking() && Util.getMeasuringTimeMs() - lastAt > 4000 && Util.getMeasuringTimeMs() - lastAt < LAST_MS) { noteAt = Util.getMeasuringTimeMs(); lastAt = -100_000; } }

	/** The last page covers everything else on the screen. */
	public static boolean covering() { long t = Util.getMeasuringTimeMs() - lastAt; return t > 900 && t < LAST_MS - 700; }
	static void whisper(int line) { word = line; wordAt = Util.getMeasuringTimeMs(); wordX = .28 + Math.random() * .44; wordY = .30 + Math.random() * .34; }

	private static int ink(float a, int rgb) { return Math.max(5, Math.min(255, (int) (a * 255))) << 24 | rgb; }
	private static float in(float t, float rise, float fall) { return Math.max(0, Math.min(1, Math.min(t / rise, (1 - t) / fall))); }

	static void overlay(DrawContext c, int w, int h) {
		TextRenderer f = MinecraftClient.getInstance().textRenderer;
		long now = Util.getMeasuringTimeMs();
		float t = (now - wordAt) / (float) WORD_MS;
		if (t >= 0 && t < 1) { // not quite there
			Text s = Text.translatable(KEY + "whisper." + word);
			float a = in(t, .3f, .45f) * .55f;
			c.getMatrices().push(); c.getMatrices().translate(w * wordX, h * wordY - t * 5, 0); c.getMatrices().scale(1 + t * .06f, 1 + t * .06f, 1);
			int x = -f.getWidth(s) / 2;
			c.drawText(f, s, x + 1, 1, ink(a * .35f, 0xB8A8A0), false); c.drawText(f, s, x, 0, ink(a, 0xE8E0D8), false);
			c.getMatrices().pop();
		}
		float e = (now - lastAt) / (float) LAST_MS;
		if (e >= 0 && e < 1) {
			float dark = in(e, .06f, .05f);
			c.fill(0, 0, w, h, ink(dark * .62f, 0x040206));
			int bar = Math.round(h * .115f * dark); c.fill(0, 0, w, bar, 0xFF000000); c.fill(0, h - bar, w, h, 0xFF000000);
			for (int i = 0; i < LINES; i++) {
				float u = (e - .05f - i * .145f) / .175f;
				if (u < 0 || u >= 1) continue;
				Text s = Text.translatable(KEY + "last." + i); boolean name = i == LINES - 1;
				float k = name ? Math.max(2, h / 100f) : Math.max(1, h / 240f), a = in(u, .18f, .22f);
				c.getMatrices().push(); c.getMatrices().translate(w / 2f, h * .5f - 4 * k - u * 4, 0); c.getMatrices().scale(k, k, 1);
				int y = 0;
				for (OrderedText r : f.wrapLines(s, (int) (w * .8f / k))) { int x = -f.getWidth(r) / 2; c.drawText(f, r, x + 1, y + 1, ink(a * .8f, 0x1A0A16), false); c.drawText(f, r, x, y, ink(a, name ? 0xE8C87A : 0xEDE6DC), false); y += 12; }
				c.getMatrices().pop();
			}
			return;
		}
		float n = (now - noteAt) / (float) NOTE_MS;
		if (n >= 0 && n < 1 && chapter > 0) {
			float a = in(n, .08f, .14f), slide = (1 - Math.min(1, n * 12)) * 14;
			Text title = Text.translatable(KEY + chapter + ".title"), goal = Text.translatable(KEY + chapter + ".goal");
			List<OrderedText> rows = f.wrapLines(goal, Math.min(170, w / 3));
			int wide = f.getWidth(title); for (OrderedText r : rows) wide = Math.max(wide, f.getWidth(r));
			int x = w - wide - 16 + Math.round(slide), y = Math.round(h * .34f);
			c.fill(x - 8, y - 6, w, y + 15 + rows.size() * 10, ink(a * .58f, 0x0C0709)); c.fill(x - 8, y - 6, x - 7, y + 15 + rows.size() * 10, ink(a, 0xB04A3C));
			c.drawText(f, title, x, y, ink(a, 0xE8C87A), false);
			for (int i = 0; i < rows.size(); i++) c.drawText(f, rows.get(i), x, y + 13 + i * 10, ink(a, 0xD8CFC4), false);
		}
	}

	/** Two pages: a drawing on the left, handwriting on the right. */
	static final class Journal extends Screen {
		private static final int W = 384, H = 240;
		private int page, turning; private long turnAt;
		Journal(int page) { super(Text.translatable("item." + Arachnophobia.ID + ".journal")); this.page = Math.min(page, Story.LULLABY); }
		@Override public boolean shouldPause() { return false; }
		private float scale() { return Math.min(1.25f, Math.min(width / (W + 12f), height / (H + 34f))); }

		private void turn(int d) {
			if (page + d < 1 || page + d > Math.max(1, chapter)) return;
			page += d; turning = d; turnAt = Util.getMeasuringTimeMs();
			client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.ITEM_BOOK_PAGE_TURN, .9f + (float) Math.random() * .2f));
		}
		@Override public boolean mouseClicked(double x, double y, int b) { if (b == 0) { turn(x > width / 2.0 ? 1 : -1); return true; } return super.mouseClicked(x, y, b); }
		@Override public boolean mouseScrolled(double x, double y, double h, double v) { turn(v < 0 ? 1 : -1); return true; }
		@Override public boolean keyPressed(int k, int s, int m) { if (k == 262 || k == 68) { turn(1); return true; } if (k == 263 || k == 65) { turn(-1); return true; } if (client.options.inventoryKey.matchesKey(k, s)) { close(); return true; } return super.keyPressed(k, s, m); }

		@Override
		public void render(DrawContext c, int mouseX, int mouseY, float delta) {
			renderInGameBackground(c);
			float k = scale(), t = Math.min(1, (Util.getMeasuringTimeMs() - turnAt) / 320f);
			c.getMatrices().push(); c.getMatrices().translate((width - W * k) / 2, (height - (H + 28) * k) / 2, 0); c.getMatrices().scale(k, k, 1); double mx = (mouseX - (width - W * k) / 2) / k, my = (mouseY - (height - (H + 28) * k) / 2) / k;
			c.drawTexture(RenderLayer::getGuiTextured, BOOK, 0, 0, 0, 0, W, H, W, H, -1);
			float a = turning == 0 ? 1 : t * t;
			c.drawTexture(RenderLayer::getGuiTextured, Arachnophobia.id("textures/gui/journal/page" + page + ".png"), 28, 40, 0, 0, 144, 144, 144, 144, net.minecraft.util.math.ColorHelper.getWhite(a));
			Text title = Text.translatable(KEY + page + ".title");
			c.drawText(textRenderer, title, 100 - textRenderer.getWidth(title) / 2, 22, ink(a, 0x5A1E18), false);
			int y = 24;
			for (String par : Text.translatable(KEY + page + ".text").getString().split("\n")) {
				for (OrderedText r : textRenderer.wrapLines(Text.literal(par), 146)) { c.drawText(textRenderer, r, 210, y, ink(a, 0x35261D), false); y += 9; }
				y += 4;
			}
			y = Math.max(y + 2, 184);
			c.fill(210, y - 4, 210 + 146, y - 3, ink(a * .5f, 0x7A3428));
			for (OrderedText r : textRenderer.wrapLines(Text.translatable(KEY + page + ".goal"), 146)) { c.drawText(textRenderer, r, 210, y, ink(a, page < chapter ? 0x8C7A66 : 0x8A2A20), false); y += 9; }
			String n = page + " / " + Story.LULLABY;
			c.drawText(textRenderer, n, 100 - textRenderer.getWidth(n) / 2, 196, ink(.75f, 0x7A6450), false);
			Guide.button(textRenderer, c, 20, 100, "guide.back", page <= 1, mx, my, -1); Guide.button(textRenderer, c, W - 120, 100, "guide.next", page >= Math.max(1, chapter), mx, my, 1);
			c.getMatrices().pop();
			String tip = Text.translatable("guide." + Arachnophobia.ID + (page >= chapter && page < Story.LULLABY ? ".more" : ".hint2")).getString(); float small = Math.min(1, width / 420f);
			c.getMatrices().push(); c.getMatrices().translate(width / 2f, Math.min(height - 9 * small - 1, (height - (H + 28) * k) / 2 + (H + 20) * k), 0); c.getMatrices().scale(small, small, 1); c.drawText(textRenderer, tip, -textRenderer.getWidth(tip) / 2, 0, 0xFFCBB99A, true); c.getMatrices().pop();
		}
	}
}
