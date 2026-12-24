package dev.center.arachnophobia.client;

import dev.center.arachnophobia.Arachnophobia;
import dev.center.arachnophobia.Net;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;

/** On the night of the Colossus one sees no more of it than a leg that comes down out of the fog. */
final class Giant {
	private Giant() { }
	static final int FALL = 30, STAND = 78, GONE = 124;
	private static final Identifier SKIN = Arachnophobia.id("textures/entity/giant_leg.png");
	private record Step(Vec3d at, float yaw, double from) { }
	private static final List<Step> STEPS = new ArrayList<>();
	/** Along the leg: out from the foot, up, half the thickness. */
	private static final double[][] LEG = {{0, -.4, .10}, {.25, 1.6, .42}, {1.1, 6.5, .62}, {1.3, 7.2, .92}, {3.6, 20, 1.05}, {4.1, 22, 1.55}, {13, 35, 1.7}, {24, 46, 2.3}, {38, 53, 2.8}};

	static void register() {
		ClientPlayNetworking.registerGlobalReceiver(Net.Tread.ID, (s, c) -> c.client().execute(() -> { if (c.client().world != null && STEPS.size() < 12) STEPS.add(new Step(new Vec3d(s.x(), s.y(), s.z()), s.yaw(), c.client().world.getTime())); }));
		WorldRenderEvents.AFTER_ENTITIES.register(Giant::draw);
	}
	private static void draw(WorldRenderContext x) {
		if (STEPS.isEmpty() || x.consumers() == null || x.matrixStack() == null) return; double now = Cinema.now(); STEPS.removeIf(s -> now - s.from > GONE || now < s.from - 1);
		for (Step s : STEPS) leg(s, now - s.from, x);
	}
	private static void leg(Step s, double t, WorldRenderContext x) {
		double k = t < FALL ? 1 - Math.pow(t / FALL, 2.4) : t < STAND ? 0 : Math.pow((t - STAND) / (GONE - STAND), 1.7), sink = t < FALL ? 0 : -.35 * Math.min(1, (t - FALL) / 2) * (1 - k), shiver = t > FALL && t < FALL + 14 ? Math.sin((t - FALL) * 1.9) * .10 * (1 - (t - FALL) / 14) : 0;
		MatrixStack m = x.matrixStack(); Vec3d eye = x.camera().getPos(); VertexConsumer v = x.consumers().getBuffer(RenderLayer.getEntityCutoutNoCull(SKIN)); int light = WorldRenderer.getLightmapCoordinates(x.world(), BlockPos.ofFloored(s.at.add(0, 2, 0)));
		m.push(); m.translate(s.at.x - eye.x, s.at.y - eye.y, s.at.z - eye.z); double c = Math.cos(s.yaw), n = Math.sin(s.yaw); Vector3f[][] ring = new Vector3f[LEG.length][6];
		for (int i = 0; i < LEG.length; i++) {
			double up = LEG[i][1] + sink + k * 44, out = LEG[i][0] * (1 + k * .35) + k * k * 9 + shiver * i, w = LEG[i][2]; int a = Math.max(0, i - 1), b = Math.min(LEG.length - 1, i + 1); double tx = LEG[b][0] - LEG[a][0], ty = LEG[b][1] - LEG[a][1], l = Math.hypot(tx, ty); tx /= l; ty /= l;
			for (int j = 0; j < 6; j++) { double q = j * Math.PI / 3, u = Math.cos(q) * w, side = Math.sin(q) * w * .86, ox = out + u * ty, oy = up - u * tx; ring[i][j] = new Vector3f((float) (ox * c - side * n), (float) oy, (float) (ox * n + side * c)); }
		}
		for (int i = 0; i + 1 < LEG.length; i++) for (int j = 0; j < 6; j++) {
			Vector3f p = ring[i][j], q = ring[i][(j + 1) % 6], r = ring[i + 1][(j + 1) % 6], o = ring[i + 1][j]; Vector3f nn = new Vector3f(q).sub(p).cross(new Vector3f(o).sub(p)).normalize(); float u0 = j / 6f, u1 = (j + 1) / 6f, h = (float) Math.min(1, LEG[i + 1][1] - LEG[i][1]), v0 = i % 4 / 4f, v1 = v0 + .25f * Math.max(.3f, h);
			put(v, m, p, u0, v1, light, nn); put(v, m, q, u1, v1, light, nn); put(v, m, r, u1, v0, light, nn); put(v, m, o, u0, v0, light, nn);
		}
		for (int i = 2; i + 1 < LEG.length; i++) for (int j = 0; j < 14; j++) { // hairs as long as a man
			double f = ((j * 37 + i * 11) % 14) / 14.0; int e = (j * 5 + i) % 6; Vector3f p = new Vector3f(ring[i][e]).lerp(ring[i + 1][e], (float) f), mid = new Vector3f(ring[i][(e + 3) % 6]).lerp(ring[i + 1][(e + 3) % 6], (float) f), d = new Vector3f(p).sub(mid).normalize(), tip = new Vector3f(d).mul(.9f + i * .16f).add(p).add(0, .7f, 0), w = new Vector3f(0, .06f + i * .012f, 0);
			put(v, m, new Vector3f(p).sub(w), .02f, .02f, light, d); put(v, m, new Vector3f(p).add(w), .05f, .02f, light, d); put(v, m, tip, .05f, .05f, light, d); put(v, m, tip, .02f, .05f, light, d);
		}
		m.pop();
	}
	private static void put(VertexConsumer v, MatrixStack m, Vector3f p, float tu, float tv, int light, Vector3f n) { v.vertex(m.peek(), p.x, p.y, p.z).color(255, 255, 255, 255).texture(tu, tv).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(m.peek(), n.x, n.y, n.z); }
}
