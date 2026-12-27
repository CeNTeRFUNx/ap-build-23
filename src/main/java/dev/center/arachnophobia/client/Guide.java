package dev.center.arachnophobia.client;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import dev.center.arachnophobia.Arachnophobia;
import dev.center.arachnophobia.Content;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.resource.Resource;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;

/** The Arachnologist's Handbook: chapters on ribbons, two leaves at a time; words, things, crafting grids, ink drawings and live specimens. */
final class Guide extends Screen {
	private static final int W = 384, H = 240, LEAF = 146, TOP = 24, BOTTOM = 198;
	private static final Identifier BOOK = Arachnophobia.id("textures/gui/journal/book.png");
	private static final float SMALL = .84f;
	private static int chapterAt, leafAt; // where it was closed
	private record Leaf(String title, JsonArray parts) { }
	private record Chapter(ItemStack icon, String name, int color, List<Leaf> leaves) { }
	private final List<Chapter> book = new ArrayList<>();
	private final Map<String, LivingEntity> specimens = new HashMap<>();
	private final Map<String, ItemStack> things = new HashMap<>();
	private long turnAt;
	private ItemStack hover = ItemStack.EMPTY;

	Guide() { super(Text.translatable("item." + Arachnophobia.ID + ".guide")); }
	@Override public boolean shouldPause() { return false; }

	@Override
	protected void init() {
		if (!book.isEmpty()) return;
		String lang = client.getLanguageManager().getLanguage();
		Resource r = client.getResourceManager().getResource(Arachnophobia.id("guide/" + (lang.startsWith("ru") || lang.startsWith("uk") || lang.startsWith("be") || lang.startsWith("kk") ? "ru_ru" : "en_us") + ".json")).orElseThrow();
		try (InputStreamReader in = new InputStreamReader(r.getInputStream(), StandardCharsets.UTF_8)) {
			for (JsonElement e : JsonParser.parseReader(in).getAsJsonArray()) {
				JsonObject o = e.getAsJsonObject(); List<Leaf> leaves = new ArrayList<>();
				for (JsonElement l : o.getAsJsonArray("l")) leaves.add(new Leaf(l.getAsJsonObject().get("h").getAsString(), l.getAsJsonObject().getAsJsonArray("x")));
				book.add(new Chapter(thing(o.get("i").getAsString()), o.get("n").getAsString(), 0xFF000000 | o.get("c").getAsInt(), leaves));
			}
		} catch (java.io.IOException x) { throw new java.io.UncheckedIOException(x); }
		chapterAt = Math.min(chapterAt, book.size() - 1); leafAt = Math.min(leafAt, book.get(chapterAt).leaves.size() - 1) & ~1;
	}
	private ItemStack thing(String id) { return things.computeIfAbsent(id, k -> k.isEmpty() ? ItemStack.EMPTY : new ItemStack(Registries.ITEM.get(Identifier.of(k)))); }
	static void open(int chapter, int leaf) { chapterAt = chapter; leafAt = leaf; MinecraftClient.getInstance().setScreen(new Guide()); }

	private float scale() { return Math.min(1.35f, Math.min(width / (W + 60f), height / (H + 34f))); }
	private void go(int chapter, int leaf) { if (chapter == chapterAt && leaf == leafAt) return; chapterAt = chapter; leafAt = leaf; turnAt = Util.getMeasuringTimeMs(); client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.ITEM_BOOK_PAGE_TURN, .9f + (float) Math.random() * .2f)); }
	private void turn(int d) {
		if (d > 0) { if (leafAt + 2 < book.get(chapterAt).leaves.size()) go(chapterAt, leafAt + 2); else if (chapterAt + 1 < book.size()) go(chapterAt + 1, 0); }
		else if (leafAt > 0) go(chapterAt, leafAt - 2); else if (chapterAt > 0) go(chapterAt - 1, book.get(chapterAt - 1).leaves.size() - 1 & ~1);
	}
	/** Ribbons hang on both sides of the book, half of the chapters each, so that none lies on another. */
	private int half() { return (book.size() + 1) / 2; }
	private boolean left(int i) { return i >= half(); }
	private int tabY(int i) { return 14 + (left(i) ? i - half() : i) * Math.max(20, Math.min(24, (H - 30) / Math.max(1, half()))); }
	private int tab(double x, double y) { if (x > 12 && x < W - 12) return -1; for (int i = 0; i < book.size(); i++) if (left(i) == x < W / 2.0 && x > -20 && x < W + 20 && y >= tabY(i) && y < tabY(i) + 19) return i; return -1; }
	@Override
	public boolean mouseClicked(double mx, double my, int b) {
		if (b != 0) return super.mouseClicked(mx, my, b);
		float k = scale(); double x = (mx - (width - W * k) / 2) / k, y = (my - (height - (H + 28) * k) / 2) / k;
		if (y > H + 1 && y < H + 17) { if (x >= 20 && x < 120) { turn(-1); return true; } if (x >= W - 120 && x < W - 20) { turn(1); return true; } if (x > W / 2.0 - 30 && x < W / 2.0 + 30) { go(0, 0); return true; } }
		int on = tab(x, y); if (on >= 0) { go(on, 0); return true; } if (x > W - 12 || x < 12) return true;
		turn(x > W / 2.0 ? 1 : -1); return true;
	}
	@Override public boolean mouseScrolled(double x, double y, double h, double v) { turn(v < 0 ? 1 : -1); return true; }
	@Override public boolean keyPressed(int k, int s, int m) { if (k == 262 || k == 68) { turn(1); return true; } if (k == 263 || k == 65) { turn(-1); return true; } if (k == 268) { go(0, 0); return true; } if (client.options.inventoryKey.matchesKey(k, s)) { close(); return true; } return super.keyPressed(k, s, m); }

	private static int ink(float a, int rgb) { return Math.max(5, Math.min(255, (int) (a * 255))) << 24 | rgb; }

	@Override
	public void render(DrawContext c, int mouseX, int mouseY, float delta) {
		renderInGameBackground(c);
		float k = scale(), t = Math.min(1, (Util.getMeasuringTimeMs() - turnAt) / 260f), a = t * t * (3 - 2 * t), ox = (width - W * k) / 2, oy = (height - (H + 28) * k) / 2;
		double mx = (mouseX - ox) / k, my = (mouseY - oy) / k; hover = ItemStack.EMPTY;
		c.getMatrices().push(); c.getMatrices().translate(ox, oy, 0); c.getMatrices().scale(k, k, 1);
		for (int i = 0; i < book.size(); i++) if (i != chapterAt) ribbon(c, i, mx, my);
		c.drawTexture(RenderLayer::getGuiTextured, BOOK, 0, 0, 0, 0, W, H, W, H, -1);
		ribbon(c, chapterAt, mx, my);
		Chapter ch = book.get(chapterAt);
		for (int i = 0; i < 2 && leafAt + i < ch.leaves.size(); i++) leaf(c, ch.leaves.get(leafAt + i), i == 0 ? 28 : 210, a, mx, my, ox, oy, k);
		c.drawText(textRenderer, ch.name, 100 - textRenderer.getWidth(ch.name) / 2, 206, ink(.65f, 0x7A6450), false);
		String n = leafAt / 2 + 1 + " / " + (ch.leaves.size() + 1) / 2; c.drawText(textRenderer, n, 283 - textRenderer.getWidth(n) / 2, 206, ink(.65f, 0x7A6450), false);
		boolean first = chapterAt == 0 && leafAt == 0, last = chapterAt == book.size() - 1 && leafAt + 2 >= ch.leaves.size();
		button(textRenderer, c, 20, 100, "guide.back", first, mx, my, -1); button(textRenderer, c, W - 120, 100, "guide.next", last, mx, my, 1); button(textRenderer, c, W / 2 - 30, 60, "guide.start", first, mx, my, 0);
		// a dog-ear on the corner under the cursor: this is where the leaf turns
		if (my > 14 && my < H - 8 && mx > 14 && mx < W - 14) { boolean right = mx > W / 2.0; if (right ? !last : !first) for (int i = 0; i < 13; i++) c.fill(right ? W - 30 + i : 17, H - 26 + i, right ? W - 17 : 30 - i, H - 25 + i, 0x907A5A3A); }
		c.getMatrices().pop();
		float small = Math.min(1, width / 420f); String tip = Text.translatable("guide." + Arachnophobia.ID + ".hint").getString(); int ty = (int) Math.min(height - 9 * small - 1, oy + (H + 20) * k);
		c.getMatrices().push(); c.getMatrices().translate(width / 2f, ty, 0); c.getMatrices().scale(small, small, 1); c.drawText(textRenderer, tip, -textRenderer.getWidth(tip) / 2, 0, 0xFFCBB99A, true); c.getMatrices().pop();
		if (!hover.isEmpty()) c.drawItemTooltip(textRenderer, hover, mouseX, mouseY);
	}

	static void button(net.minecraft.client.font.TextRenderer textRenderer, DrawContext c, int x, int wide, String key, boolean off, double mx, double my, int way) {
		boolean on = !off && mx >= x && mx < x + wide && my > H + 1 && my < H + 17; int y = H + 2, paper = off ? 0x60584A3A : on ? 0xFFF2DDB0 : 0xFFD9C193, ink = off ? 0x90352A20 : 0xFF4A1C14;
		c.fill(x, y, x + wide, y + 14, off ? 0x60201612 : 0xFF2A1812); c.fill(x + 1, y + 1, x + wide - 1, y + 13, paper); String t = Text.translatable("guide." + Arachnophobia.ID + key.substring(5)).getString();
		c.drawText(textRenderer, t, x + (wide - textRenderer.getWidth(t)) / 2 + (way < 0 ? 5 : way > 0 ? -5 : 0), y + 3, ink, false);
		if (way != 0) for (int i = 0; i < 5; i++) { int ax = way < 0 ? x + 6 + i : x + wide - 7 - i; c.fill(ax, y + 7 - i, ax + 1, y + 7 + i, ink); }
	}

	private void ribbon(DrawContext c, int i, double mx, double my) {
		Chapter ch = book.get(i); boolean on = i == chapterAt, over = tab(mx, my) == i, l = left(i); int y = tabY(i), out = on ? 14 : over ? 11 : 7, x0 = l ? -out : W - 16, x1 = l ? 16 : W + out, col = ch.color, dark = 0xFF000000 | (col >> 16 & 255) * 6 / 10 << 16 | (col >> 8 & 255) * 6 / 10 << 8 | (col & 255) * 6 / 10;
		c.fill(x0, y, x1, y + 18, dark); c.fill(l ? x0 + 1 : x0, y + 1, l ? x1 : x1 - 1, y + 17, col); c.fill(l ? x0 + 2 : x0, y + 2, l ? x1 : x1 - 2, y + 3, 0x30FFFFFF);
		c.getMatrices().push(); c.getMatrices().translate(l ? x0 + 2 : x1 - 16, y + 2, 0); c.getMatrices().scale(.86f, .86f, .86f); c.drawItem(ch.icon, 0, 0); c.getMatrices().pop();
		if (over) { int w = textRenderer.getWidth(ch.name), a = l ? 18 : W - 18 - w; c.getMatrices().push(); c.getMatrices().translate(0, 0, 400); c.fill(a - 3, y + 2, a + w + 3, y + 16, 0xF0140C0A); c.drawText(textRenderer, ch.name, a, y + 5, 0xFFE8D8B8, false); c.getMatrices().pop(); }
	}

	private int words(DrawContext c, String s, int x, int y, int wide, int color) {
		c.getMatrices().push(); c.getMatrices().translate(x, y, 0); c.getMatrices().scale(SMALL, SMALL, 1);
		int row = 0; for (OrderedText r : textRenderer.wrapLines(Text.literal(s), (int) (wide / SMALL))) { c.drawText(textRenderer, r, 0, row, color, false); row += 9; }
		c.getMatrices().pop();
		return (int) Math.ceil(row * SMALL);
	}
	private void item(DrawContext c, ItemStack s, int x, int y, double mx, double my) { c.drawItem(s, x, y); if (mx >= x && mx < x + 16 && my >= y && my < y + 16) hover = s; }

	/** Returns the height used, so the test can see what does not fit. */
	private int leaf(DrawContext c, Leaf l, int x, float a, double mx, double my, float ox, float oy, float k) {
		c.drawText(textRenderer, l.title, x + LEAF / 2 - textRenderer.getWidth(l.title) / 2, TOP - 2, ink(a, 0x5A1E18), false);
		c.fill(x + 18, TOP + 9, x + LEAF - 18, TOP + 10, ink(a * .45f, 0x7A3428)); c.fill(x + LEAF / 2 - 2, TOP + 8, x + LEAF / 2 + 2, TOP + 11, ink(a * .7f, 0x7A3428));
		int y = TOP + 16;
		for (JsonElement e : l.parts) {
			JsonObject o = e.getAsJsonObject(); String t = o.has("t") ? o.get("t").getAsString() : "";
			if (o.has("p")) { c.drawTexture(RenderLayer::getGuiTextured, Arachnophobia.id("textures/gui/guide/" + o.get("p").getAsString() + ".png"), x - 1, y - 3, 0, 0, 148, 90, 148, 90, net.minecraft.util.math.ColorHelper.getWhite(a)); y += 91; }
			else if (o.has("r")) { // a crafting grid scratched on the paper
				words(c, o.get("l").getAsString(), x, y, LEAF, ink(a, 0x5A1E18)); y += 10;
				JsonArray g = o.getAsJsonArray("r"); int gx = x + 14;
				for (int i = 0; i < 9; i++) { int sx = gx + i % 3 * 18, sy = y + i / 3 * 18; c.fill(sx, sy, sx + 17, sy + 17, ink(a * .16f, 0x4A2A18)); c.drawBorder(sx, sy, 17, 17, ink(a * .45f, 0x5A3A26)); ItemStack s = thing(g.get(i).getAsString()); if (!s.isEmpty()) item(c, s, sx, sy, mx, my); }
				int ax = gx + 60, ay = y + 26; c.fill(ax, ay, ax + 12, ay + 2, ink(a * .8f, 0x5A3A26)); for (int i = 0; i < 4; i++) c.fill(ax + 12 + i, ay - 3 + i, ax + 13 + i, ay + 5 - i, ink(a * .8f, 0x5A3A26));
				ItemStack out = thing(o.get("o").getAsString()); int n = o.get("n").getAsInt(); c.fill(gx + 82, y + 15, gx + 106, y + 39, ink(a * .16f, 0x4A2A18)); c.drawBorder(gx + 82, y + 15, 24, 24, ink(a * .7f, 0x7A3428)); item(c, out, gx + 86, y + 19, mx, my);
				if (n > 1) { c.getMatrices().push(); c.getMatrices().translate(0, 0, 200); c.drawText(textRenderer, "" + n, gx + 105 - textRenderer.getWidth("" + n), y + 30, 0xFFFFF4DC, true); c.getMatrices().pop(); }
				y += 60;
			} else if (o.has("b") || o.has("nx")) { // a lord: slain or not; "nx" is whoever comes next
				String id = o.has("b") ? o.get("b").getAsString() : dev.center.arachnophobia.Lords.next(KILLS); if (o.has("nx")) { int done = dev.center.arachnophobia.Lords.slain(KILLS); words(c, Text.translatable("guide." + Arachnophobia.ID + ".lords", done, dev.center.arachnophobia.Lords.all()).getString(), x, y, LEAF, ink(a, 0x5A1E18)); c.fill(x, y + 10, x + LEAF, y + 14, ink(a * .22f, 0x4A2A18)); c.fill(x, y + 10, x + LEAF * done / dev.center.arachnophobia.Lords.all(), y + 14, ink(a * .85f, 0xA8741C)); y += 19; }
				boolean dead = id == null || kills(id) > 0, next = !dead && id.equals(dev.center.arachnophobia.Lords.next(KILLS)); String name = id == null ? Text.translatable("guide." + Arachnophobia.ID + ".lords.none").getString() : Text.translatable("entity." + Arachnophobia.ID + "." + id).getString(), where = id == null ? "" : Text.translatable("lord." + Arachnophobia.ID + "." + id).getString();
				c.drawBorder(x, y, 9, 9, ink(a * .7f, next ? 0xB02A1C : 0x5A3A26)); if (dead) for (int i = 0; i < 5; i++) { c.fill(x + 2 + i, y + 2 + i, x + 3 + i, y + 3 + i, ink(a, 0x8A2A20)); c.fill(x + 6 - i, y + 2 + i, x + 7 - i, y + 3 + i, ink(a, 0x8A2A20)); }
				c.drawText(textRenderer, name, x + 13, y + 1, ink(a, next ? 0xB02A1C : dead ? 0x8C7A66 : 0x35261D), false); y += 11; if (!where.isEmpty()) y += words(c, where, x + 13, y, LEAF - 13, ink(a * (dead ? .6f : 1), 0x5A4636)) + 5;
			} else if (o.has("w")) { item(c, thing(o.get("w").getAsString()), x, y, mx, my); int h = words(c, t, x + 21, y + 1, LEAF - 21, ink(a, 0x35261D)); y += Math.max(18, h) + 5; }
			else if (o.has("s")) { Item[] set = Content.SETS.get(o.get("s").getAsString()); for (int i = 0; i < 4; i++) item(c, new ItemStack(set[i]), x + i * 19, y, mx, my); words(c, set[1].getName().getString(), x + 80, y + 4, LEAF - 80, ink(a, 0x5A1E18)); y += 19; y += words(c, t, x, y, LEAF, ink(a, 0x35261D)) + 7; }
			else if (o.has("m")) {
				String id = o.get("m").getAsString();
				LivingEntity m = specimens.computeIfAbsent(id, q -> Registries.ENTITY_TYPE.get(Identifier.of(q)).create(client.world, SpawnReason.LOAD) instanceof LivingEntity v ? v : null);
				int h = words(c, t, x + 62, y + 4, LEAF - 62, ink(a, 0x35261D));
				c.fill(x, y, x + 56, y + 48, ink(a * .10f, 0x4A2A18)); c.drawBorder(x, y, 56, 48, ink(a * .40f, 0x5A3A26));
				if (m != null && a > .5f) {
					float big = m instanceof dev.center.arachnophobia.SpiderMob ? Math.max(m.getWidth() * 2.7f, m.getHeight() * 1.7f) : Math.max(m.getWidth() * (m instanceof dev.center.arachnophobia.Critter who && who.species.flies ? 2.3f : 1.55f), m.getHeight() * 1.15f), size = 44 / big, yaw = 145 + (float) Math.sin(Util.getMeasuringTimeMs() / 2600.0 + x) * 28;
					m.setYaw(yaw); m.prevYaw = m.bodyYaw = m.prevBodyYaw = m.headYaw = m.prevHeadYaw = yaw; m.age = (int) (Util.getMeasuringTimeMs() / 50 % 100000);
					float foot = y + 24 + m.getHeight() * size * .5f;
					c.enableScissor(x + 1, y + 1, x + 55, y + 47);
					InventoryScreen.drawEntity(c, x + 28, Math.min(foot, y + 44), size, new Vector3f(), new Quaternionf().rotationZ((float) Math.PI).rotateX(-.22f), null, m);
					c.disableScissor();
				}
				int kills = kills(id); if (kills > 0) { int gr = dev.center.arachnophobia.Gift.grade(kills); c.drawText(textRenderer, "\u2620 " + kills, x + 3, y + 38, ink(a, 0x7A2018), false); for (int i = 0; i < 3; i++) c.fill(x + 34 + i * 7, y + 40, x + 39 + i * 7, y + 45, ink(a * (i < gr ? 1 : .25f), 0xA8741C)); }
				y += Math.max(50, h + 6) + 4;
			} else if (o.has("g")) { c.fill(x, y, x + LEAF, y + 1, ink(a * .35f, 0x7A3428)); y += 4; y += words(c, o.get("g").getAsString(), x, y, LEAF, ink(a, 0x8A2A20)) + 4; }
			else y += words(c, t, x, y, LEAF, ink(a, 0x35261D)) + 5;
		}
		if (y > BOTTOM + 5 && Boolean.getBoolean("arachnophobia.showcase") && turnAt >= 0 && over.add(l.title)) System.out.println("[Guide] too long by " + (y - BOTTOM) + ": " + l.title);
		return y;
	}
	private static final java.util.Set<String> over = new java.util.HashSet<>();
	int chapters() { return book.size(); }
	int leaves(int chapter) { return book.get(chapter).leaves.size(); }
	static final java.util.Map<String, Integer> KILLS = new java.util.HashMap<>();
	private static int kills(String id) { return KILLS.getOrDefault(id.substring(id.indexOf(':') + 1), 0); }
}
