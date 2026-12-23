package dev.center.arachnophobia.client;

import dev.center.arachnophobia.Arachnophobia;
import dev.center.arachnophobia.Kind;
import dev.center.arachnophobia.Net;
import dev.center.arachnophobia.SpiderMob;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.joml.Matrix4f;

/** What the End scene needs besides mobs: ropes of silk with real thickness and the eclipse that opens in the sky. */
public final class Stagecraft {
	private Stagecraft() { }

	private static final Identifier ROPE = Arachnophobia.id("textures/entity/rope.png"), DISC = Arachnophobia.id("textures/environment/eclipse.png"), HAZE = Arachnophobia.id("textures/environment/eclipse_haze.png");
	private static final Identifier EYE = Arachnophobia.id("textures/environment/void_eye.png");
	/** Across, up, size, and the tick each pair opens. */
	private static final double[][] EYES = {{.9, 0, 1.0, 12}, {2.2, .7, .62, 20}, {.85, 1.9, .5, 26}, {1.9, 2.3, .38, 31}};
	private static double eyesAt, eyesFor = -1;
	private static Vec3d eyes = Vec3d.ZERO;
	private static int prey = -1;
	private static double since;
	private static Vec3d pit = Vec3d.ZERO;
	private static float eclipse;
	private static boolean mother;

	static void play(Net.Stage p) {
		MinecraftClient c = MinecraftClient.getInstance();
		if (p.what() == Net.Stage.CABLES) { prey = p.entity(); pit = new Vec3d(p.x(), p.y(), p.z()); since = Cinema.now(); }
		else if (p.what() == Net.Stage.EYES) { eyes = new Vec3d(p.x(), p.y(), p.z()); eyesAt = Cinema.now(); eyesFor = p.entity(); }
		else if (c.world != null) { Entity e = c.world.getEntityById(p.entity()); if (e != null) Overlay.title(e.getType().getName()); }
	}

	static void tick(MinecraftClient c) {
		if (c.world == null || c.player == null) { eclipse = 0; mother = false; prey = -1; return; }
		boolean end = c.world.getRegistryKey() == World.END;
		if (c.world.getTime() % 10 == 0) mother = end && !c.world.getEntitiesByClass(SpiderMob.class, c.player.getBoundingBox().expand(160), e -> e.kind == Kind.VOIDMOTHER && e.isAlive()).isEmpty();
		float want = end && (Cinema.active() || mother) ? 1 : 0;
		eclipse += Math.max(-.01f, Math.min(.022f, want - eclipse));
	}

	static void draw(WorldRenderContext x) {
		MatrixStack m = x.matrixStack();
		if (m == null || x.consumers() == null) return;
		Vec3d cam = x.camera().getPos();
		if (eclipse > .01f) {
			double t = Cinema.now(), far = Math.max(96, x.gameRenderer().getViewDistance() * .93);
			m.push();
			m.multiply(new org.joml.Quaternionf().rotationY((float) (Math.PI / 2 - Math.PI / 10))); // the sky behind the pit
			m.multiply(new org.joml.Quaternionf().rotationX(-.30f));
			float s = (float) far * (.50f + .02f * (float) Math.sin(t * .02));
			quad(m, x, HAZE, s * 2.1f, (float) far, (float) (t * .0012), .85f * eclipse);
			quad(m, x, HAZE, s * 1.5f, (float) far - .4f, (float) (-t * .0021), .6f * eclipse);
			quad(m, x, DISC, s * (.4f + .6f * eclipse), (float) far - .8f, (float) (t * .0035), eclipse);
			m.pop();
		}
		if (prey >= 0) ropes(x, m, cam);
		double t = Cinema.now() - eyesAt;
		if (eyesFor > 0 && t >= 0 && t < eyesFor) { // eight lights at the bottom, pair by pair; they watch the camera and come closer
			for (double[] e : EYES) for (int s = -1; s <= 1; s += 2) {
				double open = Math.max(0, Math.min(1, (t - e[3]) / 7)), blink = t > 38 && t < 43 ? Math.abs(t - 40.5) / 2.5 : 1, near = Math.max(0, t - 46) * .6;
				float h = (float) (open * open * (3 - 2 * open) * blink);
				if (h < .02f) continue;
				m.push();
				m.translate(eyes.x - cam.x, eyes.y - cam.y + near, eyes.z - cam.z);
				m.multiply(x.camera().getRotation());
				Matrix4f p = m.peek().getPositionMatrix();
				VertexConsumer v = x.consumers().getBuffer(RenderLayer.getGuiTextured(EYE));
				float cx = (float) (s * e[0] * 1.5), cy = (float) (e[1] * 1.5), r = (float) e[2] * 1.7f, g = r * h;
				v.vertex(p, cx - r, cy - g, 0).texture(0, 1).color(-1); v.vertex(p, cx + r, cy - g, 0).texture(1, 1).color(-1); v.vertex(p, cx + r, cy + g, 0).texture(1, 0).color(-1); v.vertex(p, cx - r, cy + g, 0).texture(0, 0).color(-1);
				m.pop();
			}
		}
	}

	private static void quad(MatrixStack m, WorldRenderContext x, Identifier tex, float r, float z, float turn, float alpha) {
		m.push();
		m.multiply(new org.joml.Quaternionf().rotationZ(turn));
		Matrix4f p = m.peek().getPositionMatrix();
		VertexConsumer v = x.consumers().getBuffer(RenderLayer.getGuiTextured(tex));
		int c = (int) (255 * Math.min(1, alpha)) << 24 | 0xFFFFFF;
		v.vertex(p, -r, -r, z).texture(0, 1).color(c); v.vertex(p, r, -r, z).texture(1, 1).color(c); v.vertex(p, r, r, z).texture(1, 0).color(c); v.vertex(p, -r, r, z).texture(0, 0).color(c);
		v.vertex(p, -r, r, z).texture(0, 0).color(c); v.vertex(p, r, r, z).texture(1, 0).color(c); v.vertex(p, r, -r, z).texture(1, 1).color(c); v.vertex(p, -r, -r, z).texture(0, 1).color(c);
		m.pop();
	}

	private static void ropes(WorldRenderContext x, MatrixStack m, Vec3d cam) {
		Entity e = x.world().getEntityById(prey);
		double t = Cinema.now() - since;
		if (e == null || t < 0 || t > 400) { if (t > 60) prey = -1; return; }
		if (t < 12) return;
		Vec3d at = e.getLerpedPos(x.tickCounter().getTickDelta(false));
		VertexConsumer v = x.consumers().getBuffer(RenderLayer.getEntityCutoutNoCull(ROPE));
		m.push();
		m.translate(-cam.x, -cam.y, -cam.z);
		MatrixStack.Entry entry = m.peek();
		for (int i = 0; i < 9; i++) {
			double a = i * 2.399, r = 4 + i % 3 * 3, shot = Math.min(1, Math.max(0, (t - 12 - i * 1.7) / 16)); // each one flies out on its own
			if (shot <= 0) continue;
			Vec3d root = pit.add(Math.cos(a) * r, -26, Math.sin(a) * r), hook = at.add(Math.cos(a * 1.7) * 3.2, 1.6 + Math.sin(a * 2.3) * 1.4, Math.sin(a * 1.7) * 3.2), d = hook.subtract(root), side = d.crossProduct(new Vec3d(.3, 1, .2)).normalize(), other = side.crossProduct(d).normalize();
			double slack = (1 - Math.min(1, Math.max(0, t - 34) / 10)) * 5, len = d.length();
			int n = 26;
			float w = .26f + .10f * (i % 3);
			Vec3d prev = null;
			for (int k = 0; k <= n; k++) {
				double u = shot * k / n, wave = Math.sin(u * 9 - t * .5 + i) * slack * Math.sin(Math.PI * u) + Math.sin(t * 2.1 + i * 2 + u * 14) * .10;
				Vec3d p = root.add(d.multiply(u)).add(side.multiply(wave)).add(0, -slack * Math.sin(Math.PI * u), 0);
				if (prev != null) for (int s = 0; s < 3; s++) { // three crossed ribbons read as a round rope from anywhere
					double g = s * Math.PI / 3 + u * 5, c = Math.cos(g) * w, q = Math.sin(g) * w;
					Vec3d o = side.multiply(c).add(other.multiply(q));
					float v0 = (float) (len * shot * (k - 1) / n / 2), v1 = (float) (len * shot * k / n / 2);
					put(v, entry, prev.subtract(o), 0, v0); put(v, entry, prev.add(o), 1, v0); put(v, entry, p.add(o), 1, v1); put(v, entry, p.subtract(o), 0, v1);
				}
				prev = p;
			}
		}
		m.pop();
	}
	private static void put(VertexConsumer v, MatrixStack.Entry e, Vec3d p, float u, float w) { v.vertex(e, (float) p.x, (float) p.y, (float) p.z).color(-1).texture(u, w).overlay(OverlayTexture.DEFAULT_UV).light(15728880).normal(e, 0, 1, 0); }
}
