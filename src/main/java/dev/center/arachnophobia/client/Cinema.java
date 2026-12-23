package dev.center.arachnophobia.client;

import java.util.List;

import dev.center.arachnophobia.Net;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** Cutscene camera and the tremor of the ground. Everything glides: nothing here depends on the frame rate. */
public final class Cinema {
	private Cinema() { }

	private static List<Net.Key> keys = List.of();
	private static double start = -1, last;
	private static int focus = -1;
	private static Vec3d look, lookV = Vec3d.ZERO;
	private static float shake, shakeWas, sway;
	public static Vec3d pos = Vec3d.ZERO;
	public static float yaw, pitch, roll, fov = 70, bars, dark;

	/** For filming between ticks: the camera must know the moment the picture is taken for. */
	static float testDelta = -1;
	static boolean tour;
	static float delta() { return testDelta >= 0 ? testDelta : MinecraftClient.getInstance().getRenderTickCounter().getTickDelta(false); }
	public static double now() { MinecraftClient c = MinecraftClient.getInstance(); return c.world == null ? 0 : c.world.getTime() + (double) delta(); }

	/** With a focus the camera flies along the keys but keeps its eye on that entity. */
	static void play(List<Net.Key> k, int entity) { if (k.size() < 2) return; if (entity != focus || !active()) look = null; keys = k; focus = entity; start = now(); lookV = Vec3d.ZERO; }
	static void stop() { start = -1; keys = List.of(); shake = shakeWas = sway = 0; look = null; }
	/** A blow on the ground: 1 is the heaviest there is. */
	static void bump(float power) { if (Config.I.shake) shake = Math.min(1, shake + power * .30f); }
	static void tick() { shakeWas = shake; shake = Math.max(0, shake - .028f - shake * .06f); }

	public static boolean active() {
		if (start < 0) return false;
		double t = now() - start;
		if (t < -2 || t > keys.getLast().tick()) { start = -1; look = null; return false; }
		return true;
	}

	/** Runs once per frame before the world is drawn. */
	public static boolean frame() {
		boolean on = active();
		double real = now() / 20, dt = MathHelper.clamp(real - last, 0, .2); last = real;
		bars += ((on && !tour ? 1 : 0) - bars) * (float) (1 - Math.exp(-5 * dt));
		if (!on) { sway = 0; dark = Math.max(0, dark - (float) dt * 2); roll = 0; return false; }
		double t = now() - start;
		int i = 0;
		while (i < keys.size() - 2 && keys.get(i + 1).tick() <= t) i++;
		Net.Key a = keys.get(i), b = keys.get(i + 1);
		double span = Math.max(1, b.tick() - a.tick()), u = MathHelper.clamp((t - a.tick()) / span, 0, 1);
		pos = new Vec3d(glide(i, u, span, 0), glide(i, u, span, 1), glide(i, u, span, 2));
		double dx = glide(i, u, span, 3) - pos.x, dy = glide(i, u, span, 4) - pos.y, dz = glide(i, u, span, 5) - pos.z;
		fov = (float) glide(i, u, span, 6);
		net.minecraft.client.world.ClientWorld world = MinecraftClient.getInstance().world;
		Entity e = focus < 0 || world == null ? null : world.getEntityById(focus);
		if (e != null) {
			Vec3d at = e.getLerpedPos(delta()).add(0, e.getHeight() * .5, 0);
			if (at.y < a.ly() - 2) at = new Vec3d(at.x, a.ly() - 2, at.z); // whatever falls into a pit is watched over the rim
			if (look == null || look.squaredDistanceTo(at) > 1600) { look = at; lookV = Vec3d.ZERO; }
			double w = 5.5, k = Math.exp(-w * dt); Vec3d d = look.subtract(at), m = lookV.add(d.multiply(w)).multiply(dt); // follows like a heavy head on a tripod
			look = at.add(d.add(m).multiply(k)); lookV = lookV.subtract(m.multiply(w)).multiply(k);
		}
		if (focus >= 0 && look != null) { dx = look.x - pos.x; dy = look.y - pos.y; dz = look.z - pos.z; }
		yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
		pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.hypot(dx, dz)));
		sway = a.shake() + (b.shake() - a.shake()) * (float) u;
		dark = Math.max(0, Math.max(a.dark() > 0 && i == 0 ? 1 - (float) t / a.dark() : 0, b.dark() > 0 && i == keys.size() - 2 ? 1 - (float) (keys.getLast().tick() - t) / b.dark() : 0));
		return true;
	}

	private static double field(Net.Key k, int f) { return switch (f) { case 0 -> k.x(); case 1 -> k.y(); case 2 -> k.z(); case 3 -> k.lx(); case 4 -> k.ly(); case 5 -> k.lz(); default -> k.fov(); }; }
	/** Speed through a key: even on both sides of it whatever the spacing, half speed where a shot opens and closes. */
	private static double slope(int i, int f) {
		int n = keys.size() - 1;
		if (i == 0) return .55 * (field(keys.get(1), f) - field(keys.get(0), f)) / Math.max(1, keys.get(1).tick() - keys.get(0).tick());
		if (i == n) return .35 * (field(keys.get(n), f) - field(keys.get(n - 1), f)) / Math.max(1, keys.get(n).tick() - keys.get(n - 1).tick());
		double h0 = Math.max(1, keys.get(i).tick() - keys.get(i - 1).tick()), h1 = Math.max(1, keys.get(i + 1).tick() - keys.get(i).tick()), d0 = (field(keys.get(i), f) - field(keys.get(i - 1), f)) / h0, d1 = (field(keys.get(i + 1), f) - field(keys.get(i), f)) / h1;
		return (d0 * h1 + d1 * h0) / (h0 + h1);
	}
	private static double glide(int i, double u, double h, int f) {
		double a = field(keys.get(i), f), b = field(keys.get(i + 1), f), m0 = slope(i, f) * h, m1 = slope(i + 1, f) * h, u2 = u * u, u3 = u2 * u;
		return (2 * u3 - 3 * u2 + 1) * a + (u3 - 2 * u2 + u) * m0 + (-2 * u3 + 3 * u2) * b + (u3 - u2) * m1;
	}

	private static double hash(int n) { n = n * 374761393 ^ n >>> 13; n *= 1274126177; return ((n ^ n >>> 16) & 0xFFFF) / 32767.5 - 1; }
	private static double noise(double x, int seed) { int i = (int) Math.floor(x); double f = x - i, s = f * f * f * (10 - 15 * f + 6 * f * f); return hash(i * 7 + seed * 131) * (1 - s) + hash((i + 1) * 7 + seed * 131) * s; }

	/** Degrees. The tremor is a slow roll of under a degree; in a cutscene the camera only breathes. */
	public static float jitter(int axis) {
		if (!Config.I.shake || tour) return 0;
		double t = now() / 20, s = MathHelper.lerp(delta(), shakeWas, shake), hit = s * s * .85 * (axis == 0 ? .6 : 1) * noise(t * 3.6, 3 + axis);
		return (float) ((hit * (sway > 0 || start >= 0 ? .5 : 1) + (start < 0 ? 0 : (.10 + .22 * sway) * (noise(t * .55, 11 + axis) + .35 * noise(t * 1.4, 17 + axis)))) * Config.I.shakePower);
	}
}
