package dev.center.arachnophobia.client;

import java.util.function.Consumer;

import dev.center.arachnophobia.Arachnophobia;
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
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.registry.Registries;
import net.minecraft.sound.MusicSound;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.math.ColorHelper;

/** The cave behind the main menu. It extends the vanilla title screen so other mods still recognise it. */
public class ArachnoMenu extends TitleScreen {
	private static final Identifier BACK = Arachnophobia.id("textures/gui/menu/back.png"), FRONT = Arachnophobia.id("textures/gui/menu/front.png"), LOGO = Arachnophobia.id("textures/gui/menu/logo.png"), HANGER = Arachnophobia.id("textures/gui/menu/hanger.png"), EYES = Arachnophobia.id("textures/gui/menu/eyes.png"), BUTTON = Arachnophobia.id("textures/gui/menu/button.png");
	private final long born = Util.getMeasuringTimeMs();
	private float mx, my;

	@Override
	protected void init() {
		int w = Math.min(210, width / 2), h = 24, x = Math.max(18, width / 14), y = Math.max(height / 2 - 34, 78), gap = Math.min(28, (height - y - 14) / 6);
		boolean mods = FabricLoader.getInstance().isModLoaded("modmenu");
		add(x, y, w, h, "menu.singleplayer", c -> c.setScreen(new SelectWorldScreen(this)));
		add(x, y += gap, w, h, "menu.multiplayer", c -> c.setScreen(new MultiplayerScreen(this)));
		if (mods) add(x, y += gap, w, h, "menu.arachnophobia.mods", this::openMods);
		add(x, y += gap, w, h, "menu.options", c -> c.setScreen(new OptionsScreen(this, c.options)));
		add(x, y += gap, w, h, "menu.arachnophobia.settings", c -> c.setScreen(new Settings(this)));
		add(x, y + gap, w, h, "menu.quit", MinecraftClient::scheduleStop);
	}

	private void openMods(MinecraftClient c) {
		try { c.setScreen((Screen) Class.forName("com.terraformersmc.modmenu.api.ModMenuApi").getMethod("createModsScreen", Screen.class).invoke(null, this)); } // optional dependency
		catch (ReflectiveOperationException e) { System.err.println("[Arachnophobia] Mod Menu did not open: " + e); }
	}

	private void add(int x, int y, int w, int h, String key, Consumer<MinecraftClient> action) { addDrawableChild(new SilkButton(x, y, w, h, Text.translatable(key), () -> action.accept(client))); }

	@Override public void tick() { }
	@Override public MusicSound getMusic() { return new MusicSound(Registries.SOUND_EVENT.getEntry(Arachnophobia.sound("menu")), 20, 100, true); }

	@Override
	public void render(DrawContext c, int mouseX, int mouseY, float delta) {
		double t = (Util.getMeasuringTimeMs() - born) / 1000.0;
		mx += ((mouseX / (float) width - .5f) - mx) * .06f; my += ((mouseY / (float) height - .5f) - my) * .06f;
		cover(c, BACK, 1.06f, mx * -10, my * -7, -1);
		int s = height; // eyes open in the dark and close when you look straight at them
		for (int i = 0; i < 5; i++) {
			double ex = width * new double[] {.60, .82, .70, .93, .52}[i], ey = height * new double[] {.40, .30, .66, .58, .74}[i], blink = Math.sin(t * .37 + i * 1.9);
			double look = Math.hypot(ex - mouseX, ey - mouseY) / height;
			float a = (float) Math.max(0, Math.min(1, (blink - .15) * 4)) * (float) Math.max(0, Math.min(1, look * 6 - .4));
			int z = Math.max(12, s / (13 + i * 3));
			if (a > .02f) c.drawTexture(RenderLayer::getGuiTextured, EYES, (int) (ex + mx * -16) - z, (int) ey - z / 2, 0, 0, z * 2, z, z * 2, z, ColorHelper.getWhite(a * .9f));
		}
		double drop = .5 - .5 * Math.cos(t * .23), sway = Math.sin(t * .9) * 3; // somebody comes down on a thread, thinks, goes back
		int hs = Math.round(height * .46f), hx = (int) (width * .76 + sway + mx * -26), hy = (int) (-hs + drop * height * .98) + (int) (Math.sin(t * 2.3) * 2);
		c.fill(hx - 1, 0, hx, hy + hs / 8, 0x90D8D4CC);
		c.drawTexture(RenderLayer::getGuiTextured, HANGER, hx - hs / 2, hy, 0, 0, hs, hs, hs, hs, -1);
		cover(c, FRONT, 1.12f, mx * -30, my * -18, -1);
		for (int i = 0; i < 46; i++) { // dust
			double q = (i * .6180339) % 1, px = ((q + t * .006 * (1 + i % 3)) % 1) * width, py = ((i * .3819 + t * .011 * (1 + i % 4) + Math.sin(t * .4 + i) * .01) % 1) * height;
			int size = i % 7 == 0 ? 2 : 1;
			c.fill((int) px, (int) py, (int) px + size, (int) py + size, ColorHelper.getArgb(40 + (int) (50 * Math.sin(t + i)), 220, 214, 200) );
		}
		int lw = Math.min(330, (int) (width * .60)), lh = lw * 96 / 384;
		c.drawTexture(RenderLayer::getGuiTextured, LOGO, Math.max(10, width / 14 - 8), Math.max(8, height / 2 - 50 - lh), 0, 0, lw, lh, lw, lh, -1);
		c.drawText(textRenderer, "Arachnophobia " + FabricLoader.getInstance().getModContainer(Arachnophobia.ID).map(m -> m.getMetadata().getVersion().getFriendlyString()).orElse("") + "  ·  Minecraft 1.21.4", 6, height - 11, 0x88D8D0C4, false);
		children().forEach(e -> { if (e instanceof SilkButton b) b.render(c, mouseX, mouseY, delta); });
		float in = (float) Math.min(1, t / 1.2);
		if (in < 1) c.fill(0, 0, width, height, ColorHelper.getArgb((int) (255 * (1 - in)), 0, 0, 0));
	}

	private void cover(DrawContext c, Identifier tex, float zoom, float dx, float dy, int color) {
		float k = Math.max(width / 16f, height / 9f) * zoom;
		int w = Math.round(k * 16), h = Math.round(k * 9);
		c.drawTexture(RenderLayer::getGuiTextured, tex, Math.round((width - w) / 2f + dx), Math.round((height - h) / 2f + dy), 0, 0, w, h, w, h, color);
	}

	/** A strip of torn silk; it lights up from inside when the cursor is near. */
	static class SilkButton extends PressableWidget {
		private final Runnable action;
		private float glow;
		SilkButton(int x, int y, int w, int h, Text text, Runnable action) { super(x, y, w, h, text); this.action = action; }
		@Override public void onPress() { action.run(); }
		@Override public void playDownSound(net.minecraft.client.sound.SoundManager m) { m.play(PositionedSoundInstance.master(Arachnophobia.sound("thread"), 1f, .5f)); }
		@Override protected void appendClickableNarrations(NarrationMessageBuilder b) { appendDefaultNarrations(b); }
		@Override
		protected void renderWidget(DrawContext c, int mouseX, int mouseY, float delta) {
			glow += ((isSelected() ? 1 : 0) - glow) * .18f;
			int x = getX() + Math.round(glow * 7), y = getY(), w = getWidth(), h = getHeight();
			c.drawTexture(RenderLayer::getGuiTextured, BUTTON, x, y, 0, 0, w, h, 420, 48, 420, 96, -1);
			if (glow > .02f) c.drawTexture(RenderLayer::getGuiTextured, BUTTON, x, y, 0, 48, w, h, 420, 48, 420, 96, ColorHelper.getWhite(glow));
			int k = (int) (glow * 40);
			c.drawText(MinecraftClient.getInstance().textRenderer, getMessage(), x + 22, y + (h - 8) / 2, ColorHelper.getArgb(255, 214 + k, 204 - k, 190 - k), true);
		}
	}

	/** The same switches from the pause screen. */
	static void inGame() {
		net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AFTER_INIT.register((c, screen, w, h) -> {
			if (screen instanceof net.minecraft.client.gui.screen.GameMenuScreen m && m.shouldShowMenu()) net.fabricmc.fabric.api.client.screen.v1.Screens.getButtons(screen).add(new SilkButton(8, h - 32, 170, 24, Text.translatable("menu.arachnophobia.settings"), () -> c.setScreen(new Settings(screen))));
		});
	}

	/** Switches of the mod itself. */
	static class Settings extends Screen {
		private final Screen parent; private int wide;
		Settings(Screen parent) { super(Text.translatable("menu.arachnophobia.settings")); this.parent = parent; }
		@Override
		protected void init() {
			Config g = Config.I;
			wide = Math.min(240, (width - 24) / 2); int x = width / 2 - wide - 4, z = width / 2 + 4, y = height / 2 - 96;
			toggle(x, y, "scares", g.scares, v -> g.scares = v); toggle(x, y + 27, "fog", g.fog, v -> g.fog = v); toggle(x, y + 54, "shake", g.shake, v -> g.shake = v);
			strip(x, y + 81, Text.translatable("menu.arachnophobia.bars").append(": ").append(g.barRange == 0 ? Text.translatable("menu.arachnophobia.bars.off") : Text.translatable("menu.arachnophobia.bars.near", g.barRange)), () -> { g.bossBars = true; g.barRange = g.barRange == 32 ? 16 : g.barRange == 16 ? 0 : 32; g.save(); clearAndInit(); }); toggle(x, y + 108, "music", g.music, v -> g.music = v);
			toggle(z, y, "menu", g.menu, v -> g.menu = v); toggle(z, y + 27, "gibs", g.gibs, v -> g.gibs = v);
			strip(z, y + 54, Text.translatable("menu.arachnophobia.effects").append(": " + g.maxEffects), () -> { g.maxEffects = g.maxEffects >= 400 ? 60 : g.maxEffects >= 200 ? 400 : g.maxEffects >= 120 ? 200 : 120; g.save(); clearAndInit(); });
			strip(z, y + 81, Text.translatable("menu.arachnophobia.detail").append(": ").append(Text.translatable("menu.arachnophobia.detail." + (g.detail < 100_000 ? "low" : g.detail < 200_000 ? "mid" : "high"))), () -> { g.detail = g.detail < 100_000 ? 110_000 : g.detail < 200_000 ? 240_000 : 45_000; g.save(); clearAndInit(); });
			toggle(z, y + 135, "sky", g.sky, v -> g.sky = v);
			strip(server(client) ? width / 2 - wide / 2 : x, y + (server(client) ? 162 : 135), Text.translatable("menu.arachnophobia.clouds").append(": ").append(Text.translatable("menu.arachnophobia.clouds." + Math.clamp(g.clouds, 0, 3))), () -> { g.clouds = (g.clouds + 1) % 4; g.save(); clearAndInit(); });
			var server = client.getServer(); // rules of the world: only its host may touch them
			if (server != null) { rule(server, z, y + 108, "events", dev.center.arachnophobia.Omens.EVENTS); rule(server, x, y + 135, "caves", dev.center.arachnophobia.Omens.CAVES); }
			strip(width / 2 - wide / 2, y + (server(client) ? 192 : 170), Text.translatable("gui.done"), this::close);
		}
		private static boolean server(MinecraftClient c) { return c.getServer() != null; }
		private void rule(net.minecraft.server.MinecraftServer server, int x, int y, String key, net.minecraft.world.GameRules.Key<net.minecraft.world.GameRules.BooleanRule> rule) { toggle(x, y, key, server.getGameRules().getBoolean(rule), v -> server.execute(() -> server.getGameRules().get(rule).set(v, server))); }
		private void strip(int x, int y, Text text, Runnable run) { addDrawableChild(new SilkButton(x, y, wide, 24, text, run)); }
		private void toggle(int x, int y, String key, boolean now, Consumer<Boolean> set) {
			addDrawableChild(new SilkButton(x, y, wide, 24, Text.translatable("menu.arachnophobia." + key).append(": ").append(Text.translatable(now ? "options.on" : "options.off")), () -> { set.accept(!now); Config.I.save(); clearAndInit(); }));
		}
		@Override public void render(DrawContext c, int mouseX, int mouseY, float delta) { super.render(c, mouseX, mouseY, delta); c.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 116, 0xFFE6DDD2); }
		@Override public void close() { client.setScreen(client.world != null || Config.I.menu ? parent : new TitleScreen()); }
	}
}
