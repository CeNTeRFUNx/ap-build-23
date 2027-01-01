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

/** The title: a town of the mod at dusk, taken in the game itself. It extends the vanilla title screen so other mods still recognise it. */
public class ArachnoMenu extends TitleScreen {
	private static final net.minecraft.client.gui.CubeMapRenderer TOWN = new net.minecraft.client.gui.CubeMapRenderer(Arachnophobia.id("textures/gui/menu/panorama"));
	private static final Identifier LOGO = Arachnophobia.id("textures/gui/menu/logo.png"), PLATE = Arachnophobia.id("menu/plate"), LIT = Arachnophobia.id("menu/plate_lit"), PANEL = Arachnophobia.id("menu/panel");
	private static final int LOGO_W = 284, LOGO_H = 53;
	private static final long BORN = Util.getMeasuringTimeMs();
	private final long opened = Util.getMeasuringTimeMs();

	@Override
	protected void init() {
		boolean mods = FabricLoader.getInstance().isModLoaded("modmenu"); int n = mods ? 5 : 4, w = Math.min(240, width - 24), x = (width - w) / 2, h = Math.clamp((height - sign() - 34) / n - 6, 16, 24), gap = h + 6, y = sign() + Math.max(8, (height - sign() - n * gap) / 3);
		add(x, y, w, h, "menu.singleplayer", c -> c.setScreen(new SelectWorldScreen(this)));
		add(x, y += gap, w, h, "menu.multiplayer", c -> c.setScreen(new MultiplayerScreen(this)));
		if (mods) add(x, y += gap, w, h, "menu.arachnophobia.mods", this::openMods);
		add(x, y += gap, w / 2 - 3, h, "menu.options", c -> c.setScreen(new OptionsScreen(this, c.options)));
		add(x + w / 2 + 3, y, w / 2 - 3, h, "menu.arachnophobia.tab.mod", c -> c.setScreen(new Settings(this)));
		add(x, y + gap, w, h, "menu.quit", MinecraftClient::scheduleStop);
	}
	/** Where the sign ends: on a low window it is drawn at half its size. */
	private boolean small() { return height < 230 || width < LOGO_W + 20; }
	private int sign() { return small() ? 12 + LOGO_H / 2 : height / 14 + LOGO_H; }

	private void openMods(MinecraftClient c) {
		try { c.setScreen((Screen) Class.forName("com.terraformersmc.modmenu.api.ModMenuApi").getMethod("createModsScreen", Screen.class).invoke(null, this)); } // optional dependency
		catch (ReflectiveOperationException e) { System.err.println("[Centraria] Mod Menu did not open: " + e); }
	}
	private void add(int x, int y, int w, int h, String key, Consumer<MinecraftClient> action) { addDrawableChild(new Plate(x, y, w, h, Text.translatable(key), null, () -> action.accept(client))); }

	@Override public void tick() { }

	@Override
	public void render(DrawContext c, int mouseX, int mouseY, float delta) {
		scene(c, width, height); int k = small() ? 2 : 1, w = LOGO_W / k, h = LOGO_H / k;
		c.drawTexture(RenderLayer::getGuiTextured, LOGO, (width - w) / 2, sign() - h, 0, 0, w, h, w, h, -1);
		String v = "Centraria " + FabricLoader.getInstance().getModContainer(Arachnophobia.ID).map(m -> m.getMetadata().getVersion().getFriendlyString()).orElse("") + " · Minecraft 1.21.4"; c.drawText(textRenderer, v, width - textRenderer.getWidth(v) - 5, height - 11, 0xC0FFF0DC, true);
		children().forEach(e -> { if (e instanceof Plate b) b.render(c, mouseX, mouseY, delta); });
		float in = Math.min(1, (Util.getMeasuringTimeMs() - opened) / 700f); if (in < 1) c.fill(0, 0, width, height, ColorHelper.getArgb((int) (255 * (1 - in)), 14, 9, 8));
	}

	/** The town, slowly looked over from left to right and back, with sparks from the lanterns in the air. */
	static void scene(DrawContext c, int width, int height) {
		double t = (Util.getMeasuringTimeMs() - BORN) / 1000.0; c.draw(); TOWN.draw(MinecraftClient.getInstance(), -5 + (float) Math.sin(t * .031) * 1.5f, (float) Math.sin(t * .05) * 13, 1); c.draw();
		c.fillGradient(0, 0, width, height / 3, 0x30100A14, 0x00100A14); c.fillGradient(0, height / 2, width, height, 0x000E0806, 0x700E0806);
		for (int i = 0; i < 26; i++) { double q = i * .6180339 % 1, life = (t * (.03 + q * .03) + i * .3819) % 1, x = (q * 1.7 % 1) * width + Math.sin(t * .5 + i * 2.1) * 14, y = height * (1.02 - life * .75); int a = (int) (200 * Math.sin(Math.PI * life) * (.65 + .35 * Math.sin(t * 3 + i * 4))); if (a > 8) c.fill((int) x, (int) y, (int) x + 1, (int) y + 1, ColorHelper.getArgb(a, 255, 190 + (int) (q * 40), 100)); }
	}

	static final int TEXT = 0xFFFFEFD2, FAINT = 0xFFC9AE8C, GOLD = 0xFFFFC560;

	/** A button: a picture on the left, the words beside it. */
	static class Plate extends PressableWidget {
		private final Runnable action; private final ItemStack icon;
		Plate(int x, int y, int w, int h, Text text, Item icon, Runnable action) { super(x, y, w, h, text); this.action = action; this.icon = icon == null ? ItemStack.EMPTY : new ItemStack(icon); }
		@Override public void onPress() { action.run(); }
		@Override protected void appendClickableNarrations(NarrationMessageBuilder b) { appendDefaultNarrations(b); }
		@Override
		protected void renderWidget(DrawContext c, int mouseX, int mouseY, float delta) {
			boolean on = isSelected(); int x = getX(), y = getY(), w = getWidth(), h = getHeight(), tx; var font = MinecraftClient.getInstance().textRenderer; c.drawGuiTexture(RenderLayer::getGuiTextured, on ? LIT : PLATE, x, y, w, h);
			if (!icon.isEmpty()) { c.drawItem(icon, x + 6, y + (h - 16) / 2); tx = x + 26; } else tx = x + (w - font.getWidth(getMessage())) / 2;
			c.drawText(font, getMessage(), tx, y + (h - 8) / 2, !active ? 0xFF9A8468 : on ? 0xFFFFFFFF : TEXT, true); if (!active) c.fill(x + 2, y + 2, x + w - 2, y + h - 2, 0x60100A08);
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

		@Override public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) { if (client.world == null) scene(c, width, height); c.fill(0, 0, width, height, client.world == null ? 0x50100A08 : 0x90100A08); c.drawGuiTexture(RenderLayer::getGuiTextured, PANEL, x, y, w, h); c.drawCenteredTextWithShadow(textRenderer, title, width / 2, y + 10, GOLD); c.fill(x + w / 2 - 60, y + 21, x + w / 2 + 60, y + 22, 0x60FFC560); if (tab == 2 && client.getServer() == null) c.drawCenteredTextWithShadow(textRenderer, Text.translatable("menu.arachnophobia.world.none"), width / 2, y + h / 2, FAINT); }
		@Override public void close() { client.setScreen(client.world != null || Config.I.menu ? parent : new TitleScreen()); }

		/** One setting: its name, what it does, and a lever or a value. */
		private final class Row extends PressableWidget {
			private final Boolean on; private final Text value, hint; private final Runnable act; private float glow;
			Row(String key, Boolean on, Text value, Runnable act) { super(0, 0, Settings.this.w - 16, line - 3, Text.translatable("menu.arachnophobia." + key)); this.on = on; this.value = value; this.act = act; hint = Text.translatable("menu.arachnophobia." + key + ".hint"); }
			@Override public void onPress() { act.run(); Config.I.save(); Settings.this.clearAndInit(); }
			@Override protected void appendClickableNarrations(NarrationMessageBuilder b) { appendDefaultNarrations(b); }
			@Override
			protected void renderWidget(DrawContext c, int mouseX, int mouseY, float delta) {
				glow += ((isSelected() ? 1 : 0) - glow) * .4f; int x = getX(), y = getY(), w = getWidth(), h = getHeight(), r = x + w - 8; c.fill(x, y, x + w, y + h, ColorHelper.lerp(glow, 0x50100905, 0x809C5F24)); c.fill(x, y, x + 2, y + h, ColorHelper.lerp(glow, 0xFF6B4A2C, GOLD));
				boolean two = h >= 22; c.drawText(textRenderer, getMessage(), x + 9, y + (two ? h / 2 - 9 : (h - 8) / 2), TEXT, true); if (two) c.drawText(textRenderer, textRenderer.trimToWidth(hint.getString(), w - 100), x + 9, y + h / 2 + 2, FAINT, false);
				if (on != null) { int a = r - 30, b = y + h / 2 - 6; c.fill(a, b, r, b + 12, 0xFF120A05); c.fill(a + 1, b + 1, r - 1, b + 11, on ? 0xFF5E9C58 : 0xFF4A3524); int k = on ? r - 13 : a + 1; c.fill(k, b + 1, k + 12, b + 11, on ? 0xFFFFE293 : 0xFFA88A6A); c.fill(k, b + 10, k + 12, b + 11, on ? 0xFFC9783C : 0xFF6B4F35); }
				else { int tw = textRenderer.getWidth(value) + 14; c.fill(r - tw, y + h / 2 - 7, r, y + h / 2 + 7, 0xFF120A05); c.fill(r - tw + 1, y + h / 2 - 6, r - 1, y + h / 2 + 6, 0xFF4A3018); c.drawText(textRenderer, value, r - tw + 7, y + h / 2 - 4, 0xFFFFE293, true); }
			}
		}
	}
}
