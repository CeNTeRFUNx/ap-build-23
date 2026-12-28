package dev.center.arachnophobia.client;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import dev.center.arachnophobia.Arachnophobia;
import dev.center.arachnophobia.Kind;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.math.ColorHelper;

/** Everything drawn over the world: scares, sanity vignette, cutscene bars, boss bars. */
public final class Overlay {
	private Overlay() { }

	private static final Identifier VIGNETTE = Arachnophobia.id("textures/gui/vignette.png"), WEB = Arachnophobia.id("textures/gui/web_corner.png");
	private static final int SCARE_MS = 950;
	private static long scareAt = -10_000;
	private static int face;
	private static final Map<UUID, float[]> SHOWN = new HashMap<>();

	private static long titleAt = -10_000;
	private static Text title;
	static void title(Text t) { title = t; titleAt = Util.getMeasuringTimeMs(); }

	static void scare(int f) {
		if (!Config.I.scares) return;
		face = Math.floorMod(f, 4); scareAt = Util.getMeasuringTimeMs();
		MinecraftClient.getInstance().getSoundManager().play(PositionedSoundInstance.master(Arachnophobia.sound("scare"), 1f, Config.I.scareVolume));
		Cinema.bump(1.6f);
	}

	static void whisper(int line) { Pages.whisper(line); }

	private static int white(float a) { return ColorHelper.getWhite(Math.max(0, Math.min(1, a))); }

	public static void render(DrawContext c) {
		int w = c.getScaledWindowWidth(), h = c.getScaledWindowHeight();
		float fear = Atmosphere.fear();
		if (fear > .25f) {
			float beat = (float) Math.pow(Math.max(0, Math.sin(Util.getMeasuringTimeMs() / 1000.0 * (4 + fear * 4))), 6);
			c.drawTexture(RenderLayer::getGuiTexturedOverlay, VIGNETTE, 0, 0, 0, 0, w, h, w, h, white((fear - .25f) * (.95f + .3f * beat)));
			if (fear > .55f) { int s = h / 2; c.drawTexture(RenderLayer::getGuiTexturedOverlay, WEB, 0, 0, 0, 0, s, s, s, s, white((fear - .55f) * 1.5f)); }
		}
		if (Cinema.bars > .01f) { int bar = Math.round(h * .115f * Cinema.bars); c.fill(0, 0, w, bar, 0xFF000000); c.fill(0, h - bar, w, h, 0xFF000000); }
		if (Cinema.dark > .01f) c.fill(0, 0, w, h, (int) (Math.min(1, Cinema.dark) * 255) << 24);
		float n = (Util.getMeasuringTimeMs() - titleAt) / 3600f;
		if (n >= 0 && n < 1 && title != null) { // the name of the thing, letter by letter closer together
			float a = Math.min(1, n * 6) * Math.min(1, (1 - n) * 4);
			TextRenderer font = MinecraftClient.getInstance().textRenderer;
			String s = title.getString().toUpperCase(java.util.Locale.ROOT);
			float size = Math.max(2, h / 90f), gap = 6 - 4 * Math.min(1, n * 1.6f), wide = -gap;
			for (int i = 0; i < s.length(); i++) wide += font.getWidth(s.substring(i, i + 1)) + gap;
			c.getMatrices().push();
			c.getMatrices().translate(w / 2f, h * .70f, 0); c.getMatrices().scale(size, size, 1);
			int alpha = Math.max(8, (int) (a * 255)) << 24;
			float x = -wide / 2;
			for (int i = 0; i < s.length(); i++) { String l = s.substring(i, i + 1); c.drawText(font, l, Math.round(x) + 1, 1, alpha | 0x2A0838, false); c.drawText(font, l, Math.round(x), 0, alpha | 0xF0E4FF, false); x += font.getWidth(l) + gap; }
			int line = Math.round(wide * .62f * Math.min(1, n * 2.4f));
			c.fill(-line, 12, line, 13, alpha | 0xB060F0);
			c.getMatrices().pop();
		}
		Pages.overlay(c, w, h);
		Scares.overlay(c, w, h);
		float t = (Util.getMeasuringTimeMs() - scareAt) / (float) SCARE_MS;
		if (t >= 0 && t < 1) { // it does not fade in: it is simply there
			float in = Math.min(1, t * 9), zoom = .72f + .55f * (float) Math.pow(in, .5) + t * .22f, a = t > .72f ? 1 - (t - .72f) / .28f : 1;
			c.fill(0, 0, w, h, ColorHelper.getArgb((int) (a * 235), 2, 0, 0));
			int s = Math.round(Math.max(w, h) * zoom), jx = Math.round((float) Math.sin(t * 60) * 3 * (1 - t)), jy = Math.round((float) Math.cos(t * 73) * 3 * (1 - t));
			c.drawTexture(RenderLayer::getGuiTexturedOverlay, Arachnophobia.id("textures/gui/scare" + face + ".png"), (w - s) / 2 + jx, (h - s) / 2 + jy, 0, 0, s, s, s, s, white(a));
		}
	}

	// ---- boss bars

	/** What a boss bar should look like: picture and tier (0 mini, 1 boss, 2 colossal). */
	public record Style(String id, int tier) { }
	public static Style styleOf(BossBar bar) { return styleOf(bar, false); }
	static Style styleOf(BossBar bar, boolean always) {
		if (!always && !Config.I.bossBars || !(bar.getName().getContent() instanceof TranslatableTextContent t) || !t.getKey().startsWith("entity." + Arachnophobia.ID + ".")) return null;
		String id = t.getKey().substring(t.getKey().lastIndexOf('.') + 1);
		for (Kind k : Kind.values()) if (k.boss && k.id().equals(id)) return new Style(id, k.tier == Kind.Tier.COLOSSAL ? 2 : k.tier == Kind.Tier.BOSS ? 1 : 0);
		for (dev.center.arachnophobia.Critter.Species s : dev.center.arachnophobia.Critter.Species.values()) if (s.mini && s.id().equals(id)) return new Style(id, switch (s) { case PROGENITOR, FATEWEAVER -> 2; case WRECKBACK -> 1; default -> 0; });
		return null;
	}

	/** The nearest one this bar can belong to, or null if none is close enough to matter. */
	public static net.minecraft.entity.Entity owner(Style k) {
		MinecraftClient c = MinecraftClient.getInstance(); if (c.world == null || c.player == null) return null; net.minecraft.entity.Entity best = null; double far = Config.I.barRange + 16; // shortcut: two bosses of one kind share the nearer place, send the id with the bar if that ever matters
		for (net.minecraft.entity.Entity e : c.world.getEntities()) if (e.isAlive() && e.distanceTo(c.player) < far && net.minecraft.registry.Registries.ENTITY_TYPE.getId(e.getType()).equals(Arachnophobia.id(k.id))) { best = e; far = e.distanceTo(c.player); }
		return best;
	}
	private static String where(net.minecraft.entity.Entity e) {
		var p = MinecraftClient.getInstance().player; double turn = Math.toDegrees(Math.atan2(e.getZ() - p.getZ(), e.getX() - p.getX())) - 90 - p.getYaw();
		return "  " + "↑↗→↘↓↙←↖".charAt(Math.floorMod((int) Math.round(turn / 45), 8)) + " " + Math.round(e.distanceTo(p));
	}

	public static int line(DrawContext c, int y, BossBar bar, net.minecraft.entity.Entity owner) {
		TextRenderer font = MinecraftClient.getInstance().textRenderer; Text t = bar.getName().copy().append(" " + Math.round(bar.getPercent() * 100) + "%").append(owner == null ? "" : where(owner));
		c.drawText(font, t, (c.getScaledWindowWidth() - font.getWidth(t)) / 2, y, 0xFFCFC3A4, true); return 11;
	}

	/** Texture 320x840: eight animation frames, the fill, the empty trough, 84 rows each, one texel per gui pixel. Returns the height used. */
	public static int bar(DrawContext c, int y, BossBar bar, Style kind, net.minecraft.entity.Entity owner) {
		int inner = switch (kind.tier) { case 2 -> 220; case 1 -> 182; default -> 150; }, l = 160 - inner / 2;
		float k = barScale(c);
		int x = Math.round(c.getScaledWindowWidth() / 2f / k) - 160, top = y;
		c.getMatrices().push(); c.getMatrices().scale(k, k, 1);
		y = Math.round(y / k);
		Identifier tex = Arachnophobia.id("textures/gui/bossbar/" + kind.id + ".png");
		float p = Math.max(0, Math.min(1, bar.getPercent()));
		if (SHOWN.size() > 24) SHOWN.clear();
		float[] s = SHOWN.computeIfAbsent(bar.getUuid(), u -> new float[] {0, 0, p, 0});
		if (p < s[2] - .002f) s[3] = Math.min(1, s[3] + .35f + (s[2] - p) * 6); // it feels the hit
		s[2] = p; s[3] *= .90f;
		s[0] += (p - s[0]) * .12f; // the fill glides
		s[1] = s[1] < s[0] ? s[0] : s[1] + (s[0] - s[1]) * .025f; // lost health lingers as a pale trail
		boolean low = p < .3f; // wounded: everything moves faster and the line pulses
		long ms = Util.getMeasuringTimeMs();
		int dx = Math.round((float) Math.sin(ms * .06) * 3 * s[3]), dy = Math.round((float) Math.cos(ms * .083) * 2 * s[3]);
		x += dx; y += dy;
		int g = (int) (255 - 120 * s[3]), hit = 0xFF000000 | 255 << 16 | g << 8 | g;
		layer(c, tex, x, y, 756, 0, 320, -1);
		layer(c, tex, x, y, 672, l, Math.round(inner * s[1]), 0x90FFE8D8);
		layer(c, tex, x, y, 672, l, Math.round(inner * s[0]), low && (ms / 260 & 1) == 0 ? 0xFFFFC0B8 : -1);
		layer(c, tex, x, y, (int) (ms / (low ? 65 : 115) % 8) * 84, 0, 320, hit);
		y -= dy;
		c.getMatrices().pop();
		TextRenderer font = MinecraftClient.getInstance().textRenderer;
		Text name = owner == null ? bar.getName() : bar.getName().copy().append(where(owner));
		int under = Math.round((kind.tier == 0 ? 74 : 84) * k);
		c.drawText(font, name, (c.getScaledWindowWidth() - font.getWidth(name)) / 2, top + under, kind.tier == 2 ? 0xFFF6D466 : 0xFFEEE2BA, true);
		return under + 11;
	}

	/** The picture keeps its pixels whole on the monitor and never takes more than a fifth of the screen. */
	private static float barScale(DrawContext c) {
		float gui = (float) MinecraftClient.getInstance().getWindow().getScaleFactor(), want = Math.min(Config.I.barSize, c.getScaledWindowHeight() * .2f / 84);
		return Math.max(1, Math.round(gui * want)) / gui;
	}

	private static void layer(DrawContext c, Identifier tex, int x, int y, int v, int from, int width, int color) {
		if (width > 0) c.drawTexture(RenderLayer::getGuiTextured, tex, x + from, y, from, v, width, 84, width, 84, 320, 840, color);
	}
}
