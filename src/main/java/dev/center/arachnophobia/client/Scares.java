package dev.center.arachnophobia.client;

import dev.center.arachnophobia.Arachnophobia;
import dev.center.arachnophobia.Kind;
import dev.center.arachnophobia.SpiderMob;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Scares that are staged in the world with the real animals. The actor is never spawned: only this client sees it. */
public final class Scares {
	private Scares() { }

	public static final int LUNGE = 4, BEHIND = 5, THREAD = 6, LIGHTS = 7, CRAWL = 8;
	private static final Identifier EYES = Arachnophobia.id("textures/gui/menu/eyes.png");
	private static int type = -1;
	private static double start; // game ticks with fraction
	private static SpiderMob actor;
	private static final SpiderMob[] small = new SpiderMob[7];
	private static float yaw0; private static double far, floor; private static boolean screamed, armed;
	private static long blackAt = -10_000;

	private static double now() { MinecraftClient c = MinecraftClient.getInstance(); return c.world == null ? 0 : c.world.getTime() + (double) c.getRenderTickCounter().getTickDelta(false); }
	public static boolean active() { return type >= 0; }
	static void stop() { type = -1; actor = null; armed = false; java.util.Arrays.fill(small, null); }

	static void play(int what) { play(what, -1); }
	static void play(int what, int pick) {
		MinecraftClient c = MinecraftClient.getInstance();
		if (!Config.I.scares || c.world == null || c.player == null) return;
		if (what < 4 || Cinema.active()) { Overlay.scare(what & 3); return; }
		stop(); type = what; start = now(); screamed = false; yaw0 = c.player.getYaw();
		int r = pick >= 0 ? pick : c.world.random.nextInt(4);
		switch (what) {
			case LUNGE -> {
				Vec3d eye = c.player.getEyePos(), look = Vec3d.fromPolar(0, yaw0);
				far = 11; HitResult h = ray(c, eye, eye.add(look.multiply(11))); if (h.getType() != HitResult.Type.MISS) far = h.getPos().distanceTo(eye) - .8;
				if (far < 3) { stop(); Overlay.scare(r); return; }
				actor = make(c, new Kind[] {Kind.STALKER, Kind.NIGHTMARE, Kind.NIGHTMARE, Kind.STALKER}[r]);
				Audio.flat("h_run", .8f, 1);
			}
			case BEHIND -> { actor = make(c, new Kind[] {Kind.JUMPER, Kind.STALKER, Kind.ALBINO, Kind.NIGHTMARE}[r]); armed = true; Audio.haunt(dev.center.arachnophobia.Net.Haunt.BREATH); }
			case THREAD -> { actor = make(c, new Kind[] {Kind.JUMPER, Kind.NIGHTMARE, Kind.STALKER, Kind.JUMPER}[r]); Audio.flat("thread", .5f, .8f); }
			case LIGHTS -> Audio.flat("h_moan", .7f, .7f);
			case CRAWL -> { for (int i = 0; i < small.length; i++) { small[i] = make(c, Kind.SPIDERLING); small[i].stage = true; small[i].age = 40 + i * 31; } Audio.flat("h_run", .9f, 1.3f); }
			default -> stop();
		}
	}

	private static HitResult ray(MinecraftClient c, Vec3d a, Vec3d b) { return c.world.raycast(new RaycastContext(a, b, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, c.player)); }
	private static SpiderMob make(MinecraftClient c, Kind k) { SpiderMob s = new SpiderMob(Arachnophobia.TYPES.get(k), c.world, k); s.age = 200; s.actor = true; s.setAttacking(true); return s; }

	static void tick(MinecraftClient c) {
		if (type < 0) return;
		if (c.world == null || c.player == null || !c.player.isAlive()) { stop(); return; }
		if (actor != null) actor.age++;
		for (SpiderMob s : small) if (s != null) s.age++;
		double t = now() - start;
		if (type == BEHIND && armed) {
			if (Math.abs(MathHelper.wrapDegrees(c.player.getYaw() - yaw0)) > 115) { armed = false; start = now(); yaw0 = c.player.getYaw(); scream(1); }
			else if (t > 20 * 16) stop();
		}
		if (type == LIGHTS) { if ((int) t % 17 == 0 && t < 66) Audio.flat("heart", .7f, .9f); if (t > 24 && !screamed) { screamed = true; Audio.flat("h_whisper", 1, .8f); } if (t > 84) { Audio.flat("bite", .9f, .8f); stop(); } }
		if (type == CRAWL && t > 74) stop();
	}

	private static void scream(float volume) { if (screamed) return; screamed = true; Audio.flat("scare", volume * Config.I.scareVolume, 1); Cinema.bump(1.7f); }
	private static void cut() { blackAt = Util.getMeasuringTimeMs(); stop(); }

	static void draw(WorldRenderContext x) {
		if (actor == null || armed || x.matrixStack() == null || x.consumers() == null) return;
		MinecraftClient c = MinecraftClient.getInstance();
		double t = now() - start; float td = x.tickCounter().getTickDelta(false);
		Vec3d cam = x.camera().getPos(), look = Vec3d.fromPolar(0, x.camera().getYaw()), at;
		float yaw = x.camera().getYaw() + 180;
		Kind k = actor.kind; double[] face = SpiderRenderer.FACE.getOrDefault(k, new double[] {1, 0, .6}); double hz = .814 * face[0] - .581 * face[1], hy = .581 * face[0] + .814 * face[1]; // eyes of a hanging one: forward, below the middle
		switch (type) {
			case LUNGE -> { // it was standing in the corridor all along
				double run = Math.min(1, t / 9), leap = MathHelper.clamp((t - 9) / 4.5, 0, 1);
				if (t > 7) scream(1);
				if (t > 14.5) { cut(); return; }
				double near = face[0] + .62, d = far + (near + .9 - far) * run * run; d += (near - d) * leap;
				Vec3d dir = Vec3d.fromPolar(0, yaw0); at = cam.add(dir.multiply(d)); yaw = yaw0 + 180;
				HitResult h = ray(c, at, at.add(0, -5, 0)); double ground = h.getType() == HitResult.Type.MISS ? cam.y - 1.62 : h.getPos().y;
				at = new Vec3d(at.x, ground + (cam.y - face[2] - face[1] - .14 - ground) * leap, at.z);
				if (t > 6) actor.attackAge = actor.age - 2; // reared up, the blow itself never comes
			}
			case BEHIND -> { // face to face, upside down
				if (t > 11) { cut(); return; }
				double d = hz + .80 - .28 * smooth(t / 9);
				at = cam.add(Vec3d.fromPolar(0, yaw0).multiply(d)).add(Math.sin(t * 2.7) * .02, hy - k.height * .5, 0); yaw = yaw0 + 180; actor.poseHang = 1;
			}
			case THREAD -> {
				double down = smooth(t / 30), jump = MathHelper.clamp((t - 50) / 4, 0, 1);
				if (t > 49) scream(1);
				if (t > 55) { cut(); return; }
				double d = hz + 1.05 - .55 * jump, y = cam.y + 3.4 * (1 - down) + hy - .05 - k.height * .5 + .05 * Math.sin(t * .22);
				at = new Vec3d(cam.x + look.x * d, y, cam.z + look.z * d); yaw += (float) (Math.sin(t * .13) * 26 * (1 - jump)); actor.poseHang = 1; actor.poseThread = (float) (cam.y + 7);
			}
			default -> { return; }
		}
		actor.setPosition(at); actor.prevX = actor.lastRenderX = at.x; actor.prevY = actor.lastRenderY = at.y; actor.prevZ = actor.lastRenderZ = at.z;
		actor.setYaw(yaw); actor.prevYaw = yaw; actor.bodyYaw = actor.prevBodyYaw = actor.headYaw = actor.prevHeadYaw = yaw;
		int light = c.getEntityRenderDispatcher().getLight(actor, td), block = Math.max(light >> 4 & 15, 11);
		c.getEntityRenderDispatcher().setRenderShadows(false);
		c.getEntityRenderDispatcher().render(actor, at.x - cam.x, at.y - cam.y, at.z - cam.z, td, x.matrixStack(), x.consumers(), light & ~0xF0 | block << 4);
		c.getEntityRenderDispatcher().setRenderShadows(true);
	}

	private static double smooth(double u) { u = MathHelper.clamp(u, 0, 1); return u * u * (3 - 2 * u); }

	static void overlay(DrawContext c, int w, int h) {
		long cut = Util.getMeasuringTimeMs() - blackAt;
		if (cut >= 0 && cut < 420) c.fill(0, 0, w, h, ColorHelper.getArgb((int) (255 * Math.min(1, (420 - cut) / 200f)), 0, 0, 0));
		if (type == LIGHTS) {
			double t = now() - start; float dark = (float) (smooth(t / 12) * (1 - smooth((t - 80) / 4)));
			c.fill(0, 0, w, h, ColorHelper.getArgb((int) (dark * 252), 1, 0, 2));
			for (int i = 0; i < 15; i++) { // one pair, three, all of them
				double open = 22 + 9 * Math.sqrt(i) * 1.6, a = smooth((t - open) / 3) * (1 - smooth((t - 77) / 1.5)) * (Math.floorMod((int) (t * .9) + i * 7, 31) == 0 ? .1 : 1);
				if (a < .02) continue;
				int z = (int) (h * (.05 + .055 * ((i * 7) % 5) / 4.0) * (1 + .10 * smooth((t - 60) / 16)));
				double ex = w * (.5 + .44 * Math.cos(i * 2.399) * Math.sqrt((i + .6) / 15)), ey = h * (.5 + .42 * Math.sin(i * 2.399) * Math.sqrt((i + .6) / 15));
				c.drawTexture(RenderLayer::getGuiTextured, EYES, (int) ex - z, (int) ey - z / 2, 0, 0, z * 2, z, z * 2, z, ColorHelper.getWhite((float) a));
			}
		}
		if (type == CRAWL) {
			double t = now() - start;
			for (int i = 0; i < small.length; i++) { // across the glass of your eyes
				SpiderMob s = small[i]; double u = (t - i * 4.5) / (34 + i % 3 * 5);
				if (s == null || u < 0 || u > 1.15) continue;
				double pause = u + .05 * Math.sin(u * 15 + i);
				double[] p = path(i, pause, w, h), n = path(i, pause + .01, w, h);
				float size = h * new float[] {.30f, .52f, .24f, .74f, .36f, .28f, .46f}[i], yaw = (float) Math.toDegrees(Math.atan2(-(n[0] - p[0]), n[1] - p[1]));
				s.setPosition(p[0] / size, 0, p[1] / size); // feet hold on to the glass
				s.prevX = s.lastRenderX = s.getX(); s.prevY = s.lastRenderY = 0; s.prevZ = s.lastRenderZ = s.getZ();
				s.setYaw(yaw); s.prevYaw = s.bodyYaw = s.prevBodyYaw = s.headYaw = s.prevHeadYaw = yaw;
				InventoryScreen.drawEntity(c, (float) p[0], (float) p[1], size, new Vector3f(), new Quaternionf().rotationX((float) Math.PI * -.5f), null, s);
			}
		}
	}

	private static double[] path(int i, double u, int w, int h) {
		double dir = (i * 2.399) % (Math.PI * 2), cx = Math.cos(dir), cy = Math.sin(dir), bend = Math.sin(u * 4 + i) * h * .09;
		return new double[] {w * .5 + (i % 3 - 1) * w * .20 + cx * (u - .5) * w * 1.35 - cy * bend, h * .5 + (i % 4 - 1.5) * h * .16 + cy * (u - .5) * h * 1.7 + cx * bend};
	}
}
