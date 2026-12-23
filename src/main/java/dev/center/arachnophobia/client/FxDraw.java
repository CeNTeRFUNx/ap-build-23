package dev.center.arachnophobia.client;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.center.arachnophobia.Arachnophobia;
import dev.center.arachnophobia.Fx;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** Paints the strokes of battle: cuts, waves, beams, lightning, signs on the ground. One sheet of white shapes, two draw calls a frame, nothing at all when nobody fights. */
public final class FxDraw {
	private FxDraw() { }
	private static final Identifier SHEET = Arachnophobia.id("textures/fx/sheet.png");
	private static final int GLOW = 0, ARC = 1, RINGS = 2, SIGN = 3, STRIP = 4, STAR = 5, CLAW = 6, ORB = 7, HEX = 8, SWIRL = 9, PUFF = 10, FLAME = 11, SHARD = 12, SPLIT = 13, TAIL = 14, DISC = 15;
	private static final class Live { final Fx f; final double born; final long seed; Live(Fx f, double born) { this.f = f; this.born = born; seed = Double.doubleToLongBits(f.x() * 31 + f.z() * 17 + born); } }
	private static final List<Live> ALIVE = new ArrayList<>();

	static void play(Fx f) { while (ALIVE.size() > Math.max(40, Config.I.maxEffects)) ALIVE.remove(0); ALIVE.add(new Live(f, Cinema.now())); }
	static void stop() { ALIVE.clear(); }

	private static BufferBuilder out; private static Vec3d eye, right, up; private static boolean light;

	static void draw(WorldRenderContext x) {
		if (ALIVE.isEmpty()) return;
		double now = Cinema.now(); ALIVE.removeIf(l -> now - l.born > l.f.life() || now < l.born - 5);
		if (ALIVE.isEmpty()) return;
		eye = x.camera().getPos(); org.joml.Quaternionf q = x.camera().getRotation(); org.joml.Vector3f r = new org.joml.Vector3f(1, 0, 0).rotate(q), u = new org.joml.Vector3f(0, 1, 0).rotate(q); right = new Vec3d(r.x, r.y, r.z); up = new Vec3d(u.x, u.y, u.z);
		RenderSystem.enableBlend(); RenderSystem.depthMask(false); RenderSystem.enableDepthTest(); RenderSystem.disableCull(); RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR); RenderSystem.setShaderTexture(0, SHEET); RenderSystem.enablePolygonOffset(); RenderSystem.polygonOffset(-3, -3);
		for (int pass = 0; pass < 2; pass++) { // dark things cover, bright things add up
			light = pass == 1;
			if (light) RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE); else RenderSystem.defaultBlendFunc();
			out = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
			for (Live l : ALIVE) paint(l, (float) MathHelper.clamp((now - l.born) / l.f.life(), 0, 1), now - l.born);
			BuiltBuffer b = out.endNullable(); if (b != null) BufferRenderer.drawWithGlobalProgram(b);
		}
		RenderSystem.polygonOffset(0, 0); RenderSystem.disablePolygonOffset(); RenderSystem.enableCull(); RenderSystem.depthMask(true); RenderSystem.defaultBlendFunc(); RenderSystem.disableBlend();
	}

	// ---- strokes
	private static double rnd(long s, int i) { long h = s + i * 0x9E3779B97F4A7C15L; h ^= h >>> 30; h *= 0xBF58476D1CE4E5B9L; h ^= h >>> 27; h *= 0x94D049BB133111EBL; h ^= h >>> 31; return (h >>> 11) * 0x1.0p-53; }
	/** An effect one stands in does not blind. */
	private static double veil = 1;
	private static int argb(int rgb, double a) { a *= veil; return (int) (MathHelper.clamp(a, 0, 1) * 255) << 24 | rgb & 0xFFFFFF; }
	/** Towards white: the hot middle of a stroke. */
	private static int hot(int c, double k) { int r = c >> 16 & 255, g = c >> 8 & 255, b = c & 255; return (int) (r + (255 - r) * k) << 16 | (int) (g + (255 - g) * k) << 8 | (int) (b + (255 - b) * k); }
	private static int dark(int c, double k) { return (int) ((c >> 16 & 255) * k) << 16 | (int) ((c >> 8 & 255) * k) << 8 | (int) ((c & 255) * k); }
	private static void put(Vec3d p, float u, float v, int cell, int col) { out.vertex((float) (p.x - eye.x), (float) (p.y - eye.y), (float) (p.z - eye.z)).texture((cell % 4 + .004f + u * .992f) / 4f, (cell / 4 + .004f + v * .992f) / 4f).color(col); }
	/** A square of half sizes a and b around c. */
	private static void quad(Vec3d c, Vec3d a, Vec3d b, int cell, int col) { put(c.subtract(a).add(b), 0, 0, cell, col); put(c.subtract(a).subtract(b), 0, 1, cell, col); put(c.add(a).subtract(b), 1, 1, cell, col); put(c.add(a).add(b), 1, 0, cell, col); }
	private static void bill(Vec3d c, double s, double turn, int cell, int col) { double k = Math.cos(turn) * s, n = Math.sin(turn) * s; quad(c, right.multiply(k).add(up.multiply(n)), up.multiply(k).subtract(right.multiply(n)), cell, col); }
	private static void flat(Vec3d c, double s, double turn, int cell, int col) { double k = Math.cos(turn) * s, n = Math.sin(turn) * s; quad(c, new Vec3d(k, 0, n), new Vec3d(-n, 0, k), cell, col); }
	/** A strip from a to b that always shows its broad side. */
	private static void strip(Vec3d a, Vec3d b, double wide, int cell, int col, float u0, float u1) {
		Vec3d d = b.subtract(a), s = d.crossProduct(eye.subtract(a.lerp(b, .5))); if (s.lengthSquared() < 1e-9) return; s = s.normalize().multiply(wide);
		put(a.add(s), u0, 0, cell, col); put(a.subtract(s), u0, 1, cell, col); put(b.subtract(s), u1, 1, cell, col); put(b.add(s), u1, 0, cell, col);
	}
	private static double ease(double t) { return 1 - Math.pow(1 - t, 3); }

	private static void paint(Live l, float t, double age) {
		Fx f = l.f; Vec3d p = new Vec3d(f.x(), f.y(), f.z()), q = new Vec3d(f.u(), f.v(), f.w()); int c = f.color(); double s = f.size(), fade = 1 - t; long seed = l.seed;
		double near = p.distanceTo(eye) / Math.max(.8, s); veil = near >= 2.2 ? 1 : switch (f.kind()) { case BURST, SHELL, SMOKE, VORTEX, PILLAR, WHIRL, CONE, SPLASH -> .12 + .88 * Math.max(0, near - .6) / 1.6; default -> 1; };
		switch (f.kind()) {
			case SLASH, CLAWS -> { // a blade's path in the plane across the look, opened by the swing
				Vec3d d = q.lengthSquared() < 1e-6 ? new Vec3d(0, 0, 1) : q.normalize(), side = Math.abs(d.y) > .95 ? new Vec3d(1, 0, 0) : new Vec3d(-d.z, 0, d.x).normalize(), over = side.crossProduct(d).normalize();
				double lean = (rnd(seed, 1) - .5) * 1.1, turn = f.kind() == Fx.Kind.SLASH ? 2.3 - ease(Math.min(1, t * 1.7)) * 3.6 : 0; Vec3d flat = side.multiply(Math.cos(lean)).add(over.multiply(Math.sin(lean)));
				if (f.kind() == Fx.Kind.SLASH) {
					Vec3d a = d.multiply(Math.cos(turn)).add(flat.multiply(Math.sin(turn))), b = flat.multiply(Math.cos(turn)).subtract(d.multiply(Math.sin(turn))); double k = s * (.86 + .2 * t);
					if (light) { quad(p, a.multiply(k), b.multiply(k), ARC, argb(c, fade * 1.2)); quad(p, a.multiply(k * .97), b.multiply(k * .97), ARC, argb(hot(c, .75), fade * fade)); } else quad(p, a.multiply(k * 1.03), b.multiply(k * 1.03), ARC, argb(dark(c, .22), fade * .75));
				} else {
					double k = s * (.7 + .5 * ease(t)); Vec3d a = right.multiply(Math.cos(lean + .8)).add(up.multiply(Math.sin(lean + .8))), b = up.multiply(Math.cos(lean + .8)).subtract(right.multiply(Math.sin(lean + .8)));
					quad(p, a.multiply(k), b.multiply(k), CLAW, light ? argb(hot(c, .5), fade * 1.4) : argb(dark(c, .15), fade * .9));
				}
			}
			case WHIRL -> { for (int i = 0; i < 3; i++) { double y = (i - 1) * .55, k = s * (.8 + .12 * i), a = age * .85 + i * 2.1; flat(p.add(0, y, 0), k, -a, ARC, light ? argb(hot(c, i == 1 ? .5 : 0), Math.min(1, fade * 2)) : argb(dark(c, .2), Math.min(.6, fade))); } }
			case RING -> { double k = s * ease(t); if (light) { flat(p.add(0, .06, 0), k, 0, RINGS, argb(c, fade * 1.1)); flat(p.add(0, .10, 0), k * .72, 1, RINGS, argb(hot(c, .4), fade * .6)); wall(p, k * .88, .35 + s * .10 * fade, c, fade * .7, age); } else flat(p.add(0, .05, 0), k * 1.02, 0, RINGS, argb(dark(c, .2), fade * .6)); }
			case RUNE -> { // it fills up: when the bright disc touches the rim, the blow falls
				double in = Math.min(1, age / 4), blink = t > .8 ? .6 + .4 * Math.sin(age * 2.4) : 1;
				if (light) { flat(p.add(0, .07, 0), s * in, age * .03, SIGN, argb(c, blink * .95)); flat(p.add(0, .06, 0), s * t * 1.35, 0, DISC, argb(c, .22)); flat(p.add(0, .08, 0), s * t * 1.05, 0, RINGS, argb(hot(c, .5), .55 * blink)); wall(p, s * .95 * in, .25 + .5 * t, c, .45 * blink, age); } else flat(p.add(0, .05, 0), s * 1.5 * in, 0, DISC, argb(dark(c, .12), .38));
			}
			case BEAM -> { double w = s * (t < .15 ? t / .15 : fade * 1.15); int n = Math.max(1, (int) (p.distanceTo(q) / 2)); if (light) for (int i = 0; i < n; i++) { Vec3d a = p.lerp(q, i / (double) n), b = p.lerp(q, (i + 1.0) / n); strip(a, b, w * 2.1, STRIP, argb(c, fade * .8), 0, 1); strip(a, b, w * .8, STRIP, argb(hot(c, .85), fade * 1.3), 0, 1); } if (light) { bill(p, w * 3, age * .3, STAR, argb(hot(c, .4), fade)); bill(q, w * 4.5, -age * .3, STAR, argb(hot(c, .4), fade)); } }
			case THREAD -> { int n = 10; double sag = p.distanceTo(q) * .06 * fade; Vec3d a = p; for (int i = 1; i <= n; i++) { double g = i / (double) n; Vec3d b = p.lerp(q, g).add(0, -Math.sin(g * Math.PI) * sag, 0); if (light) strip(a, b, s, STRIP, argb(c, fade), 0, 1); else strip(a, b, s * .8, STRIP, argb(dark(c, .5), fade * .6), 0, 1); a = b; } }
			case BOLT -> { if (light) { long j = seed + (long) (age / 2) * 7919; bolt(p, q, s, c, fade, j, 0); bolt(p, q, s * .5, c, fade * .7, j + 31, 0); bill(q, s * 9, rnd(j, 3) * 6, STAR, argb(hot(c, .5), fade)); } }
			case COMET -> { Vec3d h = p.lerp(q, t); Vec3d d = q.subtract(p).normalize(); if (light) { strip(h.subtract(d.multiply(s * 5 * Math.min(1, t * 4))), h, s * 1.1, TAIL, argb(c, 1), 0, 1); strip(h.subtract(d.multiply(s * 3 * Math.min(1, t * 4))), h, s * .55, TAIL, argb(hot(c, .7), 1), 0, 1); bill(h, s * 1.9, age * .2, GLOW, argb(c, .9)); bill(h, s * 1.3, age * .5, STAR, argb(hot(c, .7), 1)); for (int i = 0; i < 6; i++) { double g = t - .02 - rnd(seed, i) * .16; if (g > 0) bill(p.lerp(q, g).add((rnd(seed, i + 9) - .5) * s, (rnd(seed, i + 19) - .5) * s, (rnd(seed, i + 29) - .5) * s), s * .22, i, SHARD, argb(c, .8)); } } else strip(h.subtract(d.multiply(s * 6 * Math.min(1, t * 4))), h, s * 1.3, TAIL, argb(dark(c, .15), .55), 0, 1); }
			case BURST -> {
				if (light) { bill(p, s * (.5 + 1.1 * ease(t)), rnd(seed, 0) * 6, STAR, argb(hot(c, .6), fade * 1.3)); bill(p, s * (.4 + ease(t)), 0, GLOW, argb(c, fade * .9)); bill(p, s * ease(t) * 1.25, 0, RINGS, argb(c, fade * fade)); }
				for (int i = 0; i < 12; i++) { double a = rnd(seed, i) * 6.283, e = (rnd(seed, i + 40) - .35) * 1.8, k = s * ease(t) * (.6 + rnd(seed, i + 80)); Vec3d o = p.add(Math.cos(a) * k, e * k * .8 - t * t * s * .5, Math.sin(a) * k); if (light) bill(o, s * .14 * fade + .02, a + age * .4, SHARD, argb(hot(c, .3), fade * 1.5)); else if (i < 6) bill(o.lerp(p, .5), s * (.35 + .5 * t), a, PUFF, argb(dark(c, .20), fade * .5)); }
			}
			case PILLAR -> { double w = s * (t < .2 ? t / .2 : fade * 1.2), h = 7 * ease(Math.min(1, t * 2)); if (light) { strip(p, p.add(0, h, 0), w * 1.6, STRIP, argb(c, fade), 0, 1); strip(p, p.add(0, h, 0), w * .6, STRIP, argb(hot(c, .8), fade * 1.2), 0, 1); flat(p.add(0, .06, 0), w * 2.4, age * .1, SIGN, argb(c, fade)); for (int i = 0; i < 8; i++) { double g = (rnd(seed, i) + age * .05) % 1, a = rnd(seed, i + 20) * 6.28 + age * .1; bill(p.add(Math.cos(a) * w, g * h, Math.sin(a) * w), .10, a, SHARD, argb(hot(c, .4), fade)); } } }
			case SHELL -> { double a = t < .1 ? t * 10 : fade * 1.1; for (int j = 0; j < 5; j++) for (int i = 0; i < 10; i++) { Vec3d[] v = new Vec3d[4]; for (int k = 0; k < 4; k++) { double el = Math.PI * ((j + (k == 1 || k == 2 ? 1 : 0)) / 5.0 - .5), az = Math.PI * 2 * (i + (k > 1 ? 1 : 0)) / 10 + age * .02; v[k] = p.add(Math.cos(el) * Math.cos(az) * s, Math.sin(el) * s, Math.cos(el) * Math.sin(az) * s); } if (light) { int col = argb(c, a * .55); put(v[0], i % 2 * .5f, 0, HEX, col); put(v[1], i % 2 * .5f, .5f, HEX, col); put(v[2], i % 2 * .5f + .5f, .5f, HEX, col); put(v[3], i % 2 * .5f + .5f, 0, HEX, col); } } }
			case VORTEX -> { double in = Math.min(1, age / 6) * Math.min(1, fade * 6), k = s * in; if (light) { bill(p, k * 2.1, -age * .22, SWIRL, argb(c, .95)); bill(p, k * 1.5, -age * .35 + 1, SWIRL, argb(hot(c, .5), .7)); flat(p, k * 2.6, age * .25, SWIRL, argb(c, .55)); bill(p, k * 2.4, 0, GLOW, argb(c, .35)); } else { bill(p, k * 1.9, 0, PUFF, argb(0x08040E, .8)); bill(p, k * .72, 0, DISC, argb(0x020104, 1)); } }
			case CRACK -> { double k = s * ease(Math.min(1, t * 3)), a = Math.min(1, fade * 2.5); if (light) flat(p.add(0, .06, 0), k, rnd(seed, 2) * 6, SPLIT, argb(c, a * a)); else { flat(p.add(0, .04, 0), k * 1.04, rnd(seed, 2) * 6, SPLIT, argb(0x0A0608, a)); for (int i = 0; i < 9; i++) { double b = i * .698, g = s * (.5 + .5 * ease(t)); bill(p.add(Math.cos(b) * g, .3 + t * .8, Math.sin(b) * g), s * (.18 + .2 * t), b, PUFF, argb(0x3A3236, fade * .7)); } } }
			case CONE -> { Vec3d d = q.normalize(), side = new Vec3d(-d.z, 0, d.x).normalize(); for (int i = 0; i < 16; i++) { double g = (rnd(seed, i) + t * 1.2); if (g > 1.15) continue; double w = (rnd(seed, i + 30) - .5) * g * .75; Vec3d o = p.add(d.multiply(g * s)).add(side.multiply(w * s)).add(0, (rnd(seed, i + 60) - .4) * g * s * .22, 0); double k = s * (.05 + .13 * g), a = Math.min(1, fade * 1.6) * (1.15 - g); if (light) { bill(o, k * 1.6, 0, FLAME, argb(c, a)); bill(o, k, 0, FLAME, argb(hot(c, .6), a * .9)); } else if (i % 3 == 0) bill(o.add(0, k, 0), k * 2, i, PUFF, argb(dark(c, .12), a * .55)); } }
			case SPLASH -> { Vec3d d = q.lengthSquared() < 1e-6 ? new Vec3d(0, 1, 0) : q.normalize(); for (int i = 0; i < 14; i++) { Vec3d v = d.add((rnd(seed, i) - .5) * 1.4, rnd(seed, i + 20) * .9, (rnd(seed, i + 40) - .5) * 1.4).multiply(s * 2); Vec3d o = p.add(v.multiply(t)).add(0, -2.6 * t * t * s, 0), b = p.add(v.multiply(Math.max(0, t - .09))).add(0, -2.6 * Math.pow(Math.max(0, t - .09), 2) * s, 0); if (light) strip(b, o, .05 * s + .02, TAIL, argb(hot(c, .25), fade * .8), 0, 1); else strip(b, o, .09 * s + .03, TAIL, argb(dark(c, .75), fade * 1.5), 0, 1); } }
			case WEB -> { double k = s * ease(Math.min(1, t * 4)); Vec3d d = q.lengthSquared() < 1e-6 ? new Vec3d(0, 1, 0) : q.normalize(), a = Math.abs(d.y) > .9 ? new Vec3d(1, 0, 0) : new Vec3d(-d.z, 0, d.x).normalize(), b = a.crossProduct(d).normalize(); Vec3d o = p.add(d.multiply(.07)); if (light) quad(o, a.multiply(k), b.multiply(k), ORB, argb(c, Math.min(1, fade * 2) * .7)); else quad(o, a.multiply(k), b.multiply(k), ORB, argb(hot(c, .2), Math.min(1, fade * 2))); }
			case SMOKE -> { if (!light) for (int i = 0; i < 12; i++) { double a = rnd(seed, i) * 6.28, k = s * (.2 + .8 * rnd(seed, i + 20)) * (.4 + .6 * ease(t)); bill(p.add(Math.cos(a) * k, (rnd(seed, i + 40) - .3) * s + t * .7, Math.sin(a) * k), s * (.35 + .4 * t), a + t, PUFF, argb(c, fade * .85)); } }
			case SHARDS -> { for (int i = 0; i < 16; i++) { double a = i * .3927 + rnd(seed, i) * .3, k = s * (.5 + .5 * rnd(seed, i + 20)), h = (.5 + rnd(seed, i + 40)) * s * .55 * (t < .25 ? ease(t * 4) : Math.min(1, fade * 2.4)); Vec3d b = p.add(Math.cos(a) * k, 0, Math.sin(a) * k), top = b.add(Math.cos(a) * h * .4, h, Math.sin(a) * h * .4); if (light) strip(b, top, h * .16, STRIP, argb(hot(c, .3), Math.min(1, fade * 2) * .9), 0, 1); else strip(b, top, h * .2, STRIP, argb(dark(c, .4), Math.min(1, fade * 2)), 0, 1); } }
		}
	}
	/** A low burning curtain along a circle. */
	private static void wall(Vec3d p, double r, double h, int c, double a, double age) { int n = 18; for (int i = 0; i < n; i++) { double b = i * Math.PI * 2 / n, e = (i + 1) * Math.PI * 2 / n; Vec3d x = p.add(Math.cos(b) * r, .04, Math.sin(b) * r), y = p.add(Math.cos(e) * r, .04, Math.sin(e) * r); int bot = argb(c, a), top = argb(c, 0); double g = h * (.8 + .3 * Math.sin(i * 2.2 + age * .7)); put(x.add(0, g, 0), .1f, .5f, STRIP, top); put(x, .1f, .5f, STRIP, bot); put(y, .9f, .5f, STRIP, bot); put(y.add(0, g, 0), .9f, .5f, STRIP, top); } }
	private static void bolt(Vec3d a, Vec3d b, double s, int c, double fade, long seed, int deep) {
		int n = Math.max(3, (int) (a.distanceTo(b) * 1.4)); double jit = Math.min(.9, a.distanceTo(b) * .09); Vec3d last = a;
		for (int i = 1; i <= n; i++) { double g = i / (double) n; Vec3d p = i == n ? b : a.lerp(b, g).add((rnd(seed, i) - .5) * jit * 2, (rnd(seed, i + 50) - .5) * jit * 2, (rnd(seed, i + 90) - .5) * jit * 2); strip(last, p, s * 1.8, STRIP, argb(c, fade * .8), 0, 1); strip(last, p, s * .6, STRIP, argb(hot(c, .9), fade * 1.4), 0, 1); if (deep < 1 && rnd(seed, i + 130) < .22) bolt(p, p.add((rnd(seed, i + 7) - .5) * 2.4, (rnd(seed, i + 8) - .6) * 2, (rnd(seed, i + 6) - .5) * 2.4), s * .55, c, fade * .7, seed + i, deep + 1); last = p; }
	}
}
