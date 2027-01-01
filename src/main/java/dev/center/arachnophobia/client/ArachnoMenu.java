package dev.center.arachnophobia.client;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import dev.center.arachnophobia.Arachnophobia;
import dev.center.arachnophobia.Hardship;
import dev.center.arachnophobia.Omens;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.world.GameRules;

/** The castle behind the main menu. It extends the vanilla title screen so other mods still recognise it. */
public class ArachnoMenu extends TitleScreen {
	/** The picture is painted for this many pixels; layers that move are EDGE wider on both sides. See tools/menu24.py. */
	private static final int W = 640, H = 360, EDGE = 48;
	private static final Identifier SKY = layer("sky"), FAR_CLOUDS = layer("clouds_far"), FAR = layer("far"), CLOUDS = layer("clouds_near"), MID = layer("mid"), GLOW = layer("glow"), NEAR = layer("near"), LOGO = layer("logo");
	private static final long BORN = Util.getMeasuringTimeMs();
	private static float mx, my;
	private final long opened = Util.getMeasuringTimeMs();

	private static Identifier layer(String n) { return Arachnophobia.id("textures/gui/menu/" + n + ".png"); }

	@Override
	protected void init() {
		boolean mods = FabricLoader.getInstance().isModLoaded("modmenu"); int n = mods ? 6 : 5;
		int w = Math.min(190, width / 2), x = Math.max(14, width / 16), h = Math.min(24, (height - 96) / n - 3), gap = h + 4, y = Math.max(74, (height + 70 - n * gap) / 2);
		add(x, y, w, h, "menu.singleplayer", Items.GRASS_BLOCK, c -> c.setScreen(new SelectWorldScreen(this)));
		add(x, y += gap, w, h, "menu.multiplayer", Items.ENDER_EYE, c -> c.setScreen(new MultiplayerScreen(this)));
		if (mods) add(x, y += gap, w, h, "menu.arachnophobia.mods", Items.BOOKSHELF, this::openMods);
		add(x, y += gap, w, h, "menu.options", Items.COMPARATOR, c -> c.setScreen(new OptionsScreen(this, c.options)));
		add(x, y += gap, w, h, "menu.arachnophobia.settings", Items.NETHER_STAR, c -> c.setScreen(new Settings(this)));
		add(x, y + gap, w, h, "menu.quit", Items.OAK_DOOR, MinecraftClient::scheduleStop);
	}

	private void openMods(MinecraftClient c) {
		try { c.setScreen((Screen) Class.forName("com.terraformersmc.modmenu.api.ModMenuApi").getMethod("createModsScreen", Screen.class).invoke(null, this)); } // optional dependency
		catch (ReflectiveOperationException e) { System.err.println("[Centraria] Mod Menu did not open: " + e); }
	}
	private void add(int x, int y, int w, int h, String key, Item icon, Consumer<MinecraftClient> action) { addDrawableChild(new Plate(x, y, w, h, Text.translatable(key), icon, () -> action.accept(client))); }

	@Override public void tick() { }

	@Override
	public void render(DrawContext c, int mouseX, int mouseY, float delta) {
		scene(c, width, height, mouseX, mouseY);
		int panel = Math.min(width, Math.max(14, width / 16) + Math.min(190, width / 2) + 60); for (int i = 0; i < panel; i += 2) c.fill(i, 0, i + 2, height, ColorHelper.getArgb((int) (96 * (1 - i / (float) panel)), 18, 12, 34)); // the buttons are read against a calm side
		int lw = Math.min(264, (int) (width * .56)), lh = lw * 86 / 440;
		c.drawTexture(RenderLayer::getGuiTextured, LOGO, Math.max(8, width / 16 - 6), 14, 0, 0, lw, lh, lw, lh, -1);
		c.drawText(textRenderer, "Centraria " + FabricLoader.getInstance().getModContainer(Arachnophobia.ID).map(m -> m.getMetadata().getVersion().getFriendlyString()).orElse("") + "  ·  Minecraft 1.21.4", 6, height - 11, 0xB0FFF0DC, true);
		children().forEach(e -> { if (e instanceof Plate b) b.render(c, mouseX, mouseY, delta); });
		float in = Math.min(1, (Util.getMeasuringTimeMs() - opened) / 700f); if (in < 1) c.fill(0, 0, width, height, ColorHelper.getArgb((int) (255 * (1 - in)), 18, 12, 30));
	}

	/** The evening over the castle, for any screen that wants it behind itself. */
	static void scene(DrawContext c, int width, int height, int mouseX, int mouseY) {
		double t = (Util.getMeasuringTimeMs() - BORN) / 1000.0; mx += ((mouseX / (float) width - .5f) - mx) * .05f; my += ((mouseY / (float) height - .5f) - my) * .05f;
		float k = Math.max(width / (float) W, height / (float) H); var m = c.getMatrices(); m.push(); m.translate((width - W * k) / 2, (height - H * k) / 2, 0); m.scale(k, k, 1);
		draw(c, SKY, 0, 0, W, H, -1); drift(c, FAR_CLOUDS, 40, 110, t * 1.1); put(c, FAR, .16f, -1); drift(c, CLOUDS, 120, 120, t * 2.6);
		for (int i = 0; i < 5; i++) { double q = (t * 5 + i * 9) % (W + 220) - 110, y = 118 + Math.sin(t * .4 + i) * 5 + (i % 2) * 6 + i * 2; int wing = (int) (t * 5 + i * 1.7) % 4; bird(c, (int) q, (int) y, wing == 1 ? -1 : wing == 3 ? 1 : 0); }
		put(c, MID, .42f, -1); float lamp = .72f + .16f * (float) Math.sin(t * 1.7) + .08f * (float) Math.sin(t * 5.3); put(c, GLOW, .42f, ColorHelper.getWhite(lamp));
		m.push(); m.translate(mx * -EDGE * .42f, my * -8 * .42f, 0); falls(c, 338, 104, 87, t); falls(c, 535, 78, 64, t + 3); m.pop();
		for (int i = 0; i < 34; i++) { double q = i * .6180339 % 1, x = (q * W + Math.sin(t * .35 + i) * 22 + W) % W, y = 236 + (i * .3819 % 1) * 112 + Math.sin(t * .6 + i * 2) * 9, on = Math.sin(t * 1.3 + i * 2.4); if (on > 0) c.fill((int) x, (int) y, (int) x + 1, (int) y + 1, ColorHelper.getArgb((int) (230 * on), 255, 232, 140)); } // fireflies
		put(c, NEAR, 1, -1); m.pop();
	}
	private static void draw(DrawContext c, Identifier tex, int x, int y, int w, int h, int color) { c.drawTexture(RenderLayer::getGuiTextured, tex, x, y, 0, 0, w, h, w, h, color); }
	private static void put(DrawContext c, Identifier tex, float depth, int color) { var m = c.getMatrices(); m.push(); m.translate(mx * -EDGE * depth, my * -8 * depth, 0); draw(c, tex, -EDGE, 0, W + EDGE * 2, H, color); m.pop(); if (tex == NEAR) c.fill(0, H - 2, W, H + 8, 0xFF0C1128); }
	private static void drift(DrawContext c, Identifier tex, int y, int h, double by) { var m = c.getMatrices(); m.push(); m.translate((float) (by % W) - W, 0, 0); draw(c, tex, 0, y, W, h, -1); draw(c, tex, W, y, W, h, -1); m.pop(); }
	private static void bird(DrawContext c, int x, int y, int wing) { c.fill(x, y, x + 1, y + 1, 0xFF3A2748); c.fill(x - 2, y + wing, x, y + wing + 1, 0xFF3A2748); c.fill(x + 1, y + wing, x + 3, y + wing + 1, 0xFF3A2748); }
	private static void falls(DrawContext c, int x, int y, int h, double t) {
		for (int j = 0; j < h; j++) { float fade = j < h * .55f ? 1 : 1 - (j - h * .55f) / (h * .45f); for (int i = 0; i < 4; i++) { double v = Math.sin((j - t * 46) * .33 + i * 1.9) * .5 + Math.sin((j - t * 60) * .11 + i * 4.1) * .5; int a = (int) (210 * fade * (.62 + .38 * v)); if (a > 8) c.fill(x + i, y + j, x + i + 1, y + j + 1, v > .35 ? ColorHelper.getArgb(a, 255, 244, 232) : ColorHelper.getArgb(a, 190, 176, 226)); } }
	}

	// ---- the hand all our plates are drawn with
	static final int INK = 0xFF171022, EDGE_LOW = 0xFF4A3550, EDGE_HIGH = 0xFF8C6A6E, GOLD = 0xFFFFC560, GOLD_LOW = 0xFFC9783C, TEXT = 0xFFF6E9D8, FAINT = 0xFFB7A3B4;
	/** A plate with a bevel and cut corners; lit: how much it is chosen, 0..1. */
	static void plate(DrawContext c, int x, int y, int w, int h, float lit, int body) {
		int hi = ColorHelper.lerp(lit, EDGE_HIGH, GOLD), lo = ColorHelper.lerp(lit, EDGE_LOW, GOLD_LOW), in = ColorHelper.lerp(lit, body, 0xF0563347);
		c.fill(x + 1, y, x + w - 1, y + h, INK); c.fill(x, y + 1, x + w, y + h - 1, INK); c.fill(x + 1, y + 1, x + w - 1, y + h - 1, lo); c.fill(x + 1, y + 1, x + w - 2, y + 2, hi); c.fill(x + 1, y + 1, x + 2, y + h - 2, hi); c.fill(x + 2, y + 2, x + w - 2, y + h - 2, in); c.fill(x + 2, y + 2, x + w - 2, y + 3 + (h - 4) / 3, 0x14FFFFFF);
	}

	/** A button: a picture on the left, the words beside it. */
	static class Plate extends PressableWidget {
		private final Runnable action; private final ItemStack icon; private float glow;
		Plate(int x, int y, int w, int h, Text text, Item icon, Runnable action) { super(x, y, w, h, text); this.action = action; this.icon = icon == null ? ItemStack.EMPTY : new ItemStack(icon); }
		@Override public void onPress() { action.run(); }
		@Override protected void appendClickableNarrations(NarrationMessageBuilder b) { appendDefaultNarrations(b); }
		@Override
		protected void renderWidget(DrawContext c, int mouseX, int mouseY, float delta) {
			glow += ((isSelected() ? 1 : 0) - glow) * Math.min(1, .35f * Math.max(.4f, delta)); int x = getX() + Math.round(glow * 4), y = getY(), h = getHeight(); var font = MinecraftClient.getInstance().textRenderer;
			plate(c, x, y, getWidth(), h, glow, 0xD8261A36); int tx = x + 12;
			if (!icon.isEmpty()) { c.fill(x + 3, y + 3, x + h - 1, y + h - 3, 0x50000000); c.drawItem(icon, x + (h + 2 - 16) / 2, y + (h - 16) / 2); tx = x + h + 7; } else tx = x + (getWidth() - font.getWidth(getMessage())) / 2;
			c.drawText(font, getMessage(), tx, y + (h - 8) / 2, ColorHelper.lerp(glow, TEXT, 0xFFFFE9A8), true);
		}
	}

	/** The same settings from the pause screen. */
	static void inGame() {
		net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AFTER_INIT.register((c, screen, w, h) -> {
			if (screen instanceof net.minecraft.client.gui.screen.GameMenuScreen m && m.shouldShowMenu()) net.fabricmc.fabric.api.client.screen.v1.Screens.getButtons(screen).add(new Plate(8, h - 32, 130, 24, Text.translatable("menu.arachnophobia.settings"), Items.NETHER_STAR, () -> c.setScreen(new Settings(screen))));
		});
	}

	/** What can be set in the mod itself: a tab for the picture, one for the fight, one for the world. */
	static class Settings extends Screen {
		private static final String[] TABS = {"view", "fight", "world"};
		private final Screen parent; private static int tab; private int x, y, w, h, line;
		private final List<Row> rows = new ArrayList<>();
		Settings(Screen parent) { super(Text.translatable("menu.arachnophobia.settings")); this.parent = parent; }

		@Override
		protected void init() {
			Config g = Config.I; MinecraftServer server = client.getServer(); rows.clear(); w = Math.min(380, width - 16); h = Math.min(236, height - 12); x = (width - w) / 2; y = (height - h) / 2; line = Math.min(29, (h - 82) / 5);
			for (int i = 0; i < 3; i++) { int k = i, tw = (w - 16) / 3; Plate p = new Plate(x + 8 + i * tw, y + 25, tw - 4, 20, Text.translatable("menu.arachnophobia.tab." + TABS[i]), new Item[] {Items.SPYGLASS, Items.IRON_SWORD, Items.COMPASS}[i], () -> { tab = k; clearAndInit(); }) { @Override public boolean isSelected() { return tab == k || super.isSelected(); } }; addDrawableChild(p); }
			switch (tab) {
				case 0 -> {
					flag("sky", g.sky, v -> g.sky = v); pick("clouds", Text.translatable("menu.arachnophobia.clouds." + Math.clamp(g.clouds, 0, 3)), () -> g.clouds = (g.clouds + 1) % 4);
					flag("fog", g.fog, v -> g.fog = v); flag("shake", g.shake, v -> g.shake = v); flag("menu", g.menu, v -> g.menu = v);
				}
				case 1 -> {
					pick("bars", g.barRange == 0 ? Text.translatable("menu.arachnophobia.bars.off") : Text.translatable("menu.arachnophobia.bars.near", g.barRange), () -> { g.bossBars = true; g.barRange = g.barRange == 32 ? 16 : g.barRange == 16 ? 0 : 32; });
					flag("music", g.music, v -> g.music = v); flag("gibs", g.gibs, v -> g.gibs = v); pick("effects", Text.literal("" + g.maxEffects), () -> g.maxEffects = g.maxEffects >= 400 ? 60 : g.maxEffects >= 200 ? 400 : g.maxEffects >= 120 ? 200 : 120);
				}
				default -> { if (server != null) { // rules of the world: only its host may touch them
					int hard = server.getGameRules().getInt(Hardship.RULE); pick("hardship", Text.literal(hard + "%"), () -> { int n = hard >= 200 ? 0 : hard >= 150 ? 200 : hard >= 100 ? 150 : hard >= 50 ? 100 : 50; server.submitAndJoin(() -> server.getGameRules().get(Hardship.RULE).set(n, server)); });
					rule(server, "events", Omens.EVENTS); rule(server, "caves", Omens.CAVES);
				} }
			}
			addDrawableChild(new Plate(x + w / 2 - 70, y + h - 28, 140, 20, Text.translatable("gui.done"), null, this::close));
		}
		private void rule(MinecraftServer server, String key, GameRules.Key<GameRules.BooleanRule> rule) { flag(key, server.getGameRules().getBoolean(rule), v -> server.submitAndJoin(() -> server.getGameRules().get(rule).set(v, server))); }
		private void flag(String key, boolean now, Consumer<Boolean> set) { row(new Row(key, now, null, () -> set.accept(!now))); }
		private void pick(String key, Text now, Runnable next) { row(new Row(key, null, now, next)); }
		private void row(Row r) { r.setPosition(x + 8, y + 50 + rows.size() * line); rows.add(r); addDrawableChild(r); }

		@Override public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) { if (client.world == null) scene(c, width, height, mouseX, mouseY); c.fill(0, 0, width, height, client.world == null ? 0x58120C1E : 0x90120C1E); plate(c, x, y, w, h, 0, 0xEE1E142C); c.drawCenteredTextWithShadow(textRenderer, title, width / 2, y + 10, GOLD); c.fill(x + w / 2 - 60, y + 21, x + w / 2 + 60, y + 22, 0x60FFC560); if (tab == 2 && client.getServer() == null) c.drawCenteredTextWithShadow(textRenderer, Text.translatable("menu.arachnophobia.world.none"), width / 2, y + h / 2, FAINT); }
		@Override public void close() { client.setScreen(client.world != null || Config.I.menu ? parent : new TitleScreen()); }

		/** One setting: its name, what it does, and a lever or a value. */
		private final class Row extends PressableWidget {
			private final Boolean on; private final Text value, hint; private final Runnable act; private float glow;
			Row(String key, Boolean on, Text value, Runnable act) { super(0, 0, Settings.this.w - 16, line - 3, Text.translatable("menu.arachnophobia." + key)); this.on = on; this.value = value; this.act = act; hint = Text.translatable("menu.arachnophobia." + key + ".hint"); }
			@Override public void onPress() { act.run(); Config.I.save(); Settings.this.clearAndInit(); }
			@Override protected void appendClickableNarrations(NarrationMessageBuilder b) { appendDefaultNarrations(b); }
			@Override
			protected void renderWidget(DrawContext c, int mouseX, int mouseY, float delta) {
				glow += ((isSelected() ? 1 : 0) - glow) * .4f; int x = getX(), y = getY(), w = getWidth(), h = getHeight(), r = x + w - 8; c.fill(x, y, x + w, y + h, ColorHelper.lerp(glow, 0x40100A1A, 0x70563347)); c.fill(x, y, x + 2, y + h, ColorHelper.lerp(glow, 0xFF6B4F66, GOLD));
				boolean two = h >= 22; c.drawText(textRenderer, getMessage(), x + 9, y + (two ? h / 2 - 9 : (h - 8) / 2), TEXT, true); if (two) c.drawText(textRenderer, textRenderer.trimToWidth(hint.getString(), w - 100), x + 9, y + h / 2 + 2, FAINT, false);
				if (on != null) { int a = r - 30, b = y + h / 2 - 6; c.fill(a, b, r, b + 12, INK); c.fill(a + 1, b + 1, r - 1, b + 11, on ? 0xFF5E9C58 : 0xFF4A3A52); int k = on ? r - 13 : a + 1; c.fill(k, b + 1, k + 12, b + 11, on ? 0xFFFFE293 : 0xFF9A8698); c.fill(k, b + 10, k + 12, b + 11, on ? 0xFFC9783C : 0xFF6A5668); }
				else { int tw = textRenderer.getWidth(value) + 14; c.fill(r - tw, y + h / 2 - 7, r, y + h / 2 + 7, INK); c.fill(r - tw + 1, y + h / 2 - 6, r - 1, y + h / 2 + 6, 0xFF3A2748); c.drawText(textRenderer, value, r - tw + 7, y + h / 2 - 4, 0xFFFFE293, true); }
			}
		}
	}
}
