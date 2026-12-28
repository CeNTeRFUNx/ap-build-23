package dev.center.arachnophobia.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.center.arachnophobia.Arachnophobia;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Fog;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

/** The sky of the ordinary world: a painted gradient, two sheets of soft cloud, a moon somebody has spun over, and now and then something very large walking along the horizon. */
public final class Heavens {
	private Heavens() { }
	private static Identifier pic(String n) { return Arachnophobia.id("textures/environment/" + n + ".png"); }
	private static final Identifier LOW = pic("cloud_low"), HIGH = pic("cloud_high"), NOISE = pic("sky_noise"), MOON = pic("great_moon"), SUN = pic("great_sun"), NIGHT = pic("night_sky");
	private static final net.minecraft.client.gl.ShaderProgramKey ALIVE = new net.minecraft.client.gl.ShaderProgramKey(Arachnophobia.id("core/heavens"), VertexFormats.POSITION, net.minecraft.client.gl.Defines.EMPTY); private static boolean broken;
	/** 0 an ordinary sky, 1 a night one should have stayed inside; glides. */
	static float dread; private static float day = 1, dusk, wet, reach;

	public static boolean active() { MinecraftClient c = MinecraftClient.getInstance(); return Config.I.sky && c.world != null && c.world.getRegistryKey() == World.OVERWORLD && !Atmosphere.shaders() && c.world.getDimensionEffects().getSkyType() == net.minecraft.client.render.DimensionEffects.SkyType.NORMAL; }
	/** One night in four, never the first. */
	static boolean badNight(ClientWorld w) { return dev.center.arachnophobia.Omens.dark(w.getTimeOfDay()) && w.getSkyAngleRadians(1) > 1.75f && w.getSkyAngleRadians(1) < 4.55f; }
	static float day() { return day; } static float dusk() { return dusk; }

	static void tick(MinecraftClient c) {
		if (c.world == null) { dread = 0; return; } float to = !active() ? 0 : Math.max(badNight(c.world) ? 1 : 0, Math.max(Atmosphere.omen == 6 ? 1 : Atmosphere.omen > 0 ? .7f : 0, Math.max(0, .5f - Atmosphere.sanity) * 1.6f)); dread += (MathHelper.clamp(to, 0, 1) - dread) * .006f;
		float a = c.world.getSkyAngleRadians(1), e = MathHelper.cos(a); day = smooth((e + .14f) / .44f); dusk = (float) Math.exp(-Math.pow((e - .03) / .19, 2));
	}
	private static float smooth(float x) { x = MathHelper.clamp(x, 0, 1); return x * x * (3 - 2 * x); }

	static void register() { WorldRenderEvents.BEFORE_ENTITIES.register(x -> { if (active() && !(Cinema.active() && !Cinema.tour) && (x.camera().getSubmersionType() != net.minecraft.block.enums.CameraSubmersionType.WATER || Atmosphere.below(x.camera()) < .12f)) draw(x); }); }

	private static void draw(WorldRenderContext x) {
		ClientWorld w = x.world(); double t = Cinema.now(); float a = w.getSkyAngleRadians(Cinema.delta()); reach = x.gameRenderer().getViewDistance() * 1.7f; wet = w.getRainGradient(Cinema.delta());
		Fog f = RenderSystem.getShaderFog(); float fr = f.red(), fg = f.green(), fb = f.blue(); double sx = -Math.sin(a), sy = Math.cos(a);
		RenderSystem.enableBlend(); RenderSystem.defaultBlendFunc(); RenderSystem.depthMask(false); RenderSystem.enableDepthTest(); RenderSystem.disableCull();
		gradient(sx, sy, fr, fg, fb);
		float night = (1 - day) * (1 - dusk * .8f) * (1 - smooth(dusk * 2)) * (1 - dread * .85f) * (1 - wet);
		if (night > .02f) { RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE); dome(NIGHT, a / (2 * Math.PI) * .35, night * (.92f + .08f * (float) Math.sin(t * .05))); }
		RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
		float clear = 1 - wet * .92f; if (sy > -.32) disc(SUN, sx, sy, .52, 1, 1 - .34f * dusk, .92f - .62f * dusk, clear * smooth((float) (sy + .30) / .25f));
		RenderSystem.defaultBlendFunc(); float full = .62f + .38f * Math.abs(4 - w.getMoonPhase()) / 4f; // the thinner the moon, the paler
		if (sy < .34) disc(MOON, -sx, -sy, .27, full, full * (1 - .16f * dread), full * (1 - .34f * dread), clear * smooth((float) (.34 - sy) / .4f) * (1 - .30f * dread));
		long night_ = Math.floorDiv(w.getTimeOfDay() - 6000, 24000L); float curtain = (night_ * 40503L >>> 3 & 7) < 3 ? (1 - day) * (1 - smooth(dusk * 2)) * (1 - wet) * (1 - dread) : 0, cover = .535f + .045f * (float) Math.sin(t * .00021 + night_) - .055f * dread * .8f - .23f * wet;
		if (Config.I.clouds > 0 && alive(t, sx, sy, fr, fg, fb, 0, curtain, cover, reach * .955)) RenderSystem.defaultBlendFunc(); else { RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
		sheet(HIGH, .11, t * .0000070, t * .0000022, .97, .62f * (1 - .5f * wet), sx, sy); sheet(LOW, .15, t * .0000210, t * .0000090, .955, .94f, sx, sy); }
		float giants = Math.max(dread, Math.max(wet * .6f, (1 - day) * .22f)); if (giants > .05f && Atmosphere.omen != 8) for (int i = 0; i < 2; i++) giant(i, t, giants, fr, fg, fb);
		haze(fr, fg, fb);
		RenderSystem.enableCull(); RenderSystem.depthMask(true); RenderSystem.disableBlend();
	}

	/** The living part, drawn by a shader of our own; false: it could not be had, let the painted sheets do. */
	static boolean alive(double t, double sx, double sy, float fr, float fg, float fb, int kind, float curtain, float cover, double r) {
		if (broken) return false; net.minecraft.client.gl.ShaderProgram p; try { p = MinecraftClient.getInstance().getShaderLoader().getOrCreateProgram(ALIVE); } catch (RuntimeException e) { p = null; } if (p == null) { broken = true; System.err.println("[Arachnophobia] the sky shader did not load, painted clouds are used"); return false; }
		RenderSystem.setShader(ALIVE); RenderSystem.setShaderTexture(0, NOISE); RenderSystem.enableBlend(); RenderSystem.blendFunc(GlStateManager.SrcFactor.ONE, GlStateManager.DstFactor.ONE_MINUS_SRC_ALPHA); double l = Math.sqrt(sx * sx + sy * sy);
		set(p, "Time", (float) (t % 720000 / 20)); set(p, "Sun", (float) (sx / l), (float) (sy / l), .0001f); set(p, "Hour", day, dusk, wet, dread); set(p, "Haze", fr, fg, fb); set(p, "Kind", kind, new int[] {6, 6, 10, 16}[MathHelper.clamp(Config.I.clouds, 0, 3)], curtain, cover);
		BufferBuilder b = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION); int n = 24; double[] el = {90, 60, 36, 18, 6, 0, -14}; for (int j = 0; j < el.length - 1; j++) for (int i = 0; i < n; i++) for (int k = 0; k < 4; k++) { double az = (i + (k == 1 || k == 2 ? 1 : 0)) * 2 * Math.PI / n, e = Math.toRadians(el[j + (k > 1 ? 1 : 0)]); b.vertex((float) (Math.cos(e) * Math.cos(az) * r), (float) (Math.sin(e) * r), (float) (Math.cos(e) * Math.sin(az) * r)); }
		BufferRenderer.drawWithGlobalProgram(b.end()); return true;
	}
	private static void set(net.minecraft.client.gl.ShaderProgram p, String n, float... v) { net.minecraft.client.gl.GlUniform u = p.getUniform(n); if (u == null) return; switch (v.length) { case 1 -> u.set(v[0]); case 3 -> u.set(v[0], v[1], v[2]); default -> u.set(v[0], v[1], v[2], v[3]); } }
	static void forget() { broken = false; }

	private static float[] mix(float[] a, float[] b, float k) { return new float[] {a[0] + (b[0] - a[0]) * k, a[1] + (b[1] - a[1]) * k, a[2] + (b[2] - a[2]) * k}; }
	private static int rgb(float r, float g, float b, float a) { return (int) (255 * MathHelper.clamp(a, 0, 1)) << 24 | (int) (255 * MathHelper.clamp(r, 0, 1)) << 16 | (int) (255 * MathHelper.clamp(g, 0, 1)) << 8 | (int) (255 * MathHelper.clamp(b, 0, 1)); }
	private static void point(BufferBuilder b, double az, double el, double r, int color) { double c = Math.cos(el); b.vertex((float) (Math.cos(az) * c * r), (float) (Math.sin(el) * r), (float) (Math.sin(az) * c * r)).color(color); }

	private static final double[] BANDS = {90, 66, 46, 31, 20, 12, 6, 0, -12, -90};
	private static void gradient(double sx, double sy, float fr, float fg, float fb) {
		float[] top = mix(new float[] {.012f, .020f, .052f}, new float[] {.17f, .37f, .62f}, day), mid = mix(new float[] {.030f, .046f, .095f}, new float[] {.44f, .63f, .78f}, day);
		top = mix(top, new float[] {.25f, .20f, .40f}, dusk * .55f); mid = mix(mid, new float[] {.72f, .46f, .42f}, dusk * .60f); float grey = .10f + .42f * day; top = mix(top, new float[] {grey * .72f, grey * .78f, grey * .88f}, wet * .9f); mid = mix(mid, new float[] {grey, grey * 1.04f, grey * 1.10f}, wet * .9f);
		top = mix(top, new float[] {.034f, .046f, .044f}, dread * .95f); mid = mix(mid, new float[] {.120f, .158f, .130f}, dread * .95f);
		float[] low = {fr, fg, fb}; int n = 32; int[][] c = new int[BANDS.length][n + 1];
		for (int j = 0; j < BANDS.length; j++) for (int i = 0; i <= n; i++) {
			float u = (float) smooth((float) (BANDS[j] / 34)), v = smooth((float) ((BANDS[j] - 24) / 60)); float[] q = mix(mix(low, mid, u), top, v); double az = i * 2 * Math.PI / n, el = Math.toRadians(BANDS[j]), near = Math.max(0, Math.cos(az) * Math.signum(sx)) ; // the side the sun is on burns
			float hot = dusk * (1 - wet) * (1 - dread) * (float) (Math.pow(near, 2.2) * Math.exp(-Math.pow((BANDS[j] - 3) / 17, 2))); q = mix(q, new float[] {1, .52f, .24f}, hot * .72f); c[j][i] = rgb(q[0], q[1], q[2], 1);
		}
		RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR); BufferBuilder b = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
		for (int j = 0; j < BANDS.length - 1; j++) for (int i = 0; i < n; i++) { double a0 = i * 2 * Math.PI / n, a1 = (i + 1) * 2 * Math.PI / n, e0 = Math.toRadians(BANDS[j]), e1 = Math.toRadians(BANDS[j + 1]); point(b, a0, e0, reach, c[j][i]); point(b, a1, e0, reach, c[j][i + 1]); point(b, a1, e1, reach, c[j + 1][i + 1]); point(b, a0, e1, reach, c[j + 1][i]); }
		BufferRenderer.drawWithGlobalProgram(b.end());
	}

	private static void dome(Identifier tex, double turn, float bright) {
		RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR); RenderSystem.setShaderTexture(0, tex); BufferBuilder b = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR); int n = 32, m = 14; double r = reach * .99, spin = turn * 2 * Math.PI;
		for (int j = 0; j < m; j++) for (int i = 0; i < n; i++) for (int k = 0; k < 4; k++) { int p = i + (k == 1 || k == 2 ? 1 : 0), e = j + (k > 1 ? 1 : 0); double u = p / (double) n, v = e / (double) m, el = Math.toRadians(90 - v * 100), az = u * 2 * Math.PI + spin; b.vertex((float) (Math.cos(el) * Math.cos(az) * r), (float) (Math.sin(el) * r), (float) (Math.cos(el) * Math.sin(az) * r)).texture((float) u, (float) v).color(rgb(bright, bright, bright, smooth((float) (Math.toDegrees(el) / 16)))); }
		BufferRenderer.drawWithGlobalProgram(b.end());
	}
	/** Sun and moon go round in the plane of the game's own. */
	private static void disc(Identifier tex, double x, double y, double half, float r, float g, float b, float a) {
		if (a <= .01f) return; RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR); RenderSystem.setShaderTexture(0, tex); BufferBuilder q = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR); double k = reach * .98; int c = rgb(r, g, b, a);
		for (int i = 0; i < 4; i++) { double u = i == 0 || i == 3 ? -1 : 1, v = i < 2 ? -1 : 1, px = x + y * u * half, py = y - x * u * half, pz = v * half, l = k / Math.sqrt(1 + 2 * half * half); q.vertex((float) (px * l), (float) (py * l), (float) (pz * l)).texture((float) (u + 1) / 2, (float) (v + 1) / 2).color(c); }
		BufferRenderer.drawWithGlobalProgram(q.end());
	}

	private static final double[] RINGS = {90, 72, 55, 41, 30, 22, 16, 11, 7.5, 5, 3};
	/** A flat sheet high above, bent down towards the horizon, coloured by where the light comes from. */
	private static void sheet(Identifier tex, double size, double du, double dv, double r, float thick, double sx, double sy) {
		RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR); RenderSystem.setShaderTexture(0, tex); BufferBuilder b = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR); int n = 28; double R = reach * r; du -= Math.floor(du); dv -= Math.floor(dv);
		float[] noon = {1, 1, 1}, dark = {.15f, .18f, .28f}, warm = {1.0f, .60f, .42f}, cold = {.58f, .47f, .60f}, storm = {.30f + .25f * day, .32f + .26f * day, .36f + .27f * day}, sick = {.20f, .245f, .20f};
		for (int j = 0; j < RINGS.length - 1; j++) for (int i = 0; i < n; i++) for (int k = 0; k < 4; k++) {
			int p = i + (k == 1 || k == 2 ? 1 : 0), e = j + (k > 1 ? 1 : 0); double az = p * 2 * Math.PI / n, el = Math.toRadians(RINGS[e]), far = Math.cos(el) / (Math.sin(el) + .10), u = Math.cos(az) * far * size + du, v = Math.sin(az) * far * size + dv; float side = (float) (Math.cos(az) * Math.cos(el) * Math.signum(sx) * .5 + .5);
			float[] c = mix(dark, noon, day); c = mix(c, mix(cold, warm, side * side), dusk * .85f); c = mix(c, storm, wet * .85f); c = mix(c, sick, dread * .9f); if (day < .5f && dusk < .4f) { float m = (float) Math.max(0, -sx * Math.cos(az) * Math.cos(el) - sy * Math.sin(el)); c = mix(c, new float[] {.42f, .47f, .60f}, m * m * m * .55f * (1 - dread)); } // silver round the moon
			b.vertex((float) (Math.cos(el) * Math.cos(az) * R), (float) (Math.sin(el) * R), (float) (Math.cos(el) * Math.sin(az) * R)).texture((float) u, (float) v).color(rgb(c[0], c[1], c[2], thick * smooth((float) ((RINGS[e] - 3) / 8))));
		}
		BufferRenderer.drawWithGlobalProgram(b.end());
	}

	/** Legs higher than hills, no sound at all. Nobody has ever come near one. */
	private static void giant(int no, double t, float strong, float fr, float fg, float fb) {
		double way = no == 0 ? 1 : -1, az = no * 2.6 + 1.1 + way * t * .000045, big = no == 0 ? .30 : .19, step = t * (no == 0 ? .021 : .028); float in = Math.min(.8f, strong * 1.25f) * (.52f + .16f * (float) Math.sin(t * .0021 + no * 2)); if (in <= .02f) return;
		int c = rgb(fr * (1 - in), fg * (1 - in * .97f), fb * (1 - in * .94f), 1); RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR); BufferBuilder b = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR); double r = reach * .94, h = big * (.62 + .02 * Math.sin(step * 2));
		for (int i = 0; i < 12; i++) { double q0 = i * Math.PI / 6, q1 = (i + 1) * Math.PI / 6; for (int k = 0; k < 2; k++) { double cx = az + way * (k == 0 ? -.11 : .06) * big / .2, w = (k == 0 ? .52 : .28) * big, v = (k == 0 ? .30 : .19) * big; point(b, cx, h, r, c); point(b, cx + Math.cos(q0) * w, h + Math.sin(q0) * v, r, c); point(b, cx + Math.cos(q1) * w, h + Math.sin(q1) * v, r, c); point(b, cx, h, r, c); } }
		for (int i = 0; i < 8; i++) {
			double ph = step + (i % 2) * Math.PI + (i / 2) * .7, sw = Math.sin(ph), up = Math.max(0, Math.cos(ph)) * .10 * big, root = az + way * (.10 - .05 * (i / 2)) * big / .2 * 1.2, foot = az + way * ((.95 - .62 * (i / 2)) + .16 * sw) * big * (i % 2 == 0 ? 1.12 : .92), knee = (root + foot) / 2 + (foot - root) * .18, high = big * (1.02 + .10 * (i % 2) + .05 * sw);
			line(b, root, h, knee, high, .052 * big, .034 * big, r, c); line(b, knee, high, foot, up - .012, .034 * big, .012 * big, r, c);
		}
		BufferRenderer.drawWithGlobalProgram(b.end());
	}
	private static void line(BufferBuilder b, double a0, double e0, double a1, double e1, double w0, double w1, double r, int c) { double dx = a1 - a0, dy = e1 - e0, l = Math.hypot(dx, dy) + 1e-6, nx = -dy / l, ny = dx / l; point(b, a0 + nx * w0, e0 + ny * w0, r, c); point(b, a1 + nx * w1, e1 + ny * w1, r, c); point(b, a1 - nx * w1, e1 - ny * w1, r, c); point(b, a0 - nx * w0, e0 - ny * w0, r, c); }

	private static void haze(float fr, float fg, float fb) {
		double[] el = {16, 9, 4, 0, -8, -90}; float[] a = {0, .16f + .3f * dread, .52f + .3f * dread, .92f, 1, 1}; int n = 32; RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR); BufferBuilder b = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
		for (int j = 0; j < el.length - 1; j++) for (int i = 0; i < n; i++) { double a0 = i * 2 * Math.PI / n, a1 = (i + 1) * 2 * Math.PI / n, e0 = Math.toRadians(el[j]), e1 = Math.toRadians(el[j + 1]); int c0 = rgb(fr, fg, fb, Math.min(1, a[j])), c1 = rgb(fr, fg, fb, Math.min(1, a[j + 1])); point(b, a0, e0, reach * .93, c0); point(b, a1, e0, reach * .93, c0); point(b, a1, e1, reach * .93, c1); point(b, a0, e1, reach * .93, c1); }
		BufferRenderer.drawWithGlobalProgram(b.end());
	}
}
