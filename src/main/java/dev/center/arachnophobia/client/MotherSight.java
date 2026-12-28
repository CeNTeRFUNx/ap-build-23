package dev.center.arachnophobia.client;

import java.util.concurrent.CompletableFuture;

import com.mojang.blaze3d.systems.RenderSystem;

import dev.center.arachnophobia.Net;
import dev.center.arachnophobia.world.Colossus;
import dev.center.arachnophobia.world.Mother;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.block.BlockState;
import net.minecraft.client.gl.GlUsage;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.gl.VertexBuffer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.EmptyBlockView;
import org.joml.Matrix4f;

/** The Mother while she walks: the same blocks she will stand in, drawn as one far body with eight moving legs. */
@Environment(EnvType.CLIENT)
final class MotherSight {
	private MotherSight() { }
	/** Faces of one part, dull and shining: six numbers a face (x, y, z, side, colour, 0). */
	private record Shell(int look, int[][] dull, int[][] shine, double[][][] legs) { }
	private static CompletableFuture<Shell> shell; private static VertexBuffer[] dull, shine; private static int ready, look = -1;
	private static Net.Mother was, now; private static double at; private static double step; private static double last;
	private static final int PARTS = 9;

	static void register() {
		ClientPlayNetworking.registerGlobalReceiver(Net.Mother.ID, (m, c) -> c.client().execute(() -> { was = now == null || m.state() == 0 || Math.hypot(now.x() - m.x(), now.z() - m.z()) > 20 ? m : now; now = m; at = Cinema.now(); }));
		ClientPlayConnectionEvents.DISCONNECT.register((h, c) -> { now = was = null; });
		WorldRenderEvents.AFTER_ENTITIES.register(MotherSight::draw);
	}
	private static final int[][] D = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}}; private static final float[] LIGHT = {.72f, .72f, 1, .45f, .84f, .84f};
	/** A leg is shin and thigh together; 8 is the body. */
	private static int part(Mother m, int x, int y, int z) { int p = m.part(x, y, z); return p < 16 ? p & 7 : 8; }
	private static Shell build(int look) {
		Mother m = Mother.of(look); int[][] a = new int[PARTS][4096], b = new int[PARTS][256]; int[] na = new int[PARTS], nb = new int[PARTS];
		for (int y = 1; y <= Mother.Y1; y++) for (int x = -Mother.X; x <= Mother.X; x++) for (int z = -Mother.X; z <= Mother.X; z++) {
			String s = m.at(x, y, z); if (s == null || s.equals("air") || s.equals("minecraft:short_grass") || s.equals("minecraft:fern")) continue; int p = part(m, x, y, z), color = 0; boolean lit = false, got = false;
			for (int d = 0; d < 6; d++) { String o = m.at(x + D[d][0], y + D[d][1], z + D[d][2]); if (o != null && !o.equals("air") && !o.contains("slab") && !o.contains("wall") && !o.contains("chain") && !o.contains("lantern")) continue;
				if (!got) { BlockState q = Colossus.state(s); lit = q.getLuminance() > 5 || s.contains("redstone_block"); color = q.getMapColor(EmptyBlockView.INSTANCE, BlockPos.ORIGIN).color; if (s.contains("glass")) color = 0x8A1C22; if (s.contains("lantern")) color = 0x6AD8E0; got = true; }
				int[][] t = lit ? b : a; int[] n = lit ? nb : na; if (n[p] + 5 > t[p].length) t[p] = java.util.Arrays.copyOf(t[p], t[p].length * 2); int i = n[p]; t[p][i] = x; t[p][i + 1] = y; t[p][i + 2] = z; t[p][i + 3] = d; t[p][i + 4] = color; n[p] = i + 5; }
		}
		for (int p = 0; p < PARTS; p++) { a[p] = java.util.Arrays.copyOf(a[p], na[p]); b[p] = java.util.Arrays.copyOf(b[p], nb[p]); } return new Shell(look, a, b, m.legs);
	}
	private static VertexBuffer load(int[] f, boolean lit) {
		if (f.length == 0) return null; BufferBuilder b = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
		for (int i = 0; i < f.length; i += 5) {
			int x = f[i], y = f[i + 1], z = f[i + 2], d = f[i + 3], c = f[i + 4]; float k = (lit ? 1 : LIGHT[d]) * (.9f + .1f * ((x * 31 + y * 17 + z * 13 & 7) / 7f)); int color = 0xFF000000 | (int) ((c >> 16 & 255) * k) << 16 | (int) ((c >> 8 & 255) * k) << 8 | (int) ((c & 255) * k);
			int axis = d >> 1, on = 1 - (d & 1); for (int v = 0; v < 4; v++) { int u = v == 1 || v == 2 ? 1 : 0, w = v > 1 ? 1 : 0; b.vertex(x + (axis == 0 ? on : u), y + (axis == 1 ? on : axis == 0 ? u : w), z + (axis == 2 ? on : w)).color(color); }
		}
		BuiltBuffer q = b.end(); VertexBuffer o = new VertexBuffer(GlUsage.STATIC_WRITE); o.bind(); o.upload(q); VertexBuffer.unbind(); return o;
	}
	private static void drop() { if (dull != null) for (int i = 0; i < PARTS; i++) { if (dull[i] != null) dull[i].close(); if (shine[i] != null) shine[i].close(); } dull = shine = null; ready = 0; }

	private static void draw(WorldRenderContext x) {
		Net.Mother n = now; if (n == null || n.state() == 0 || n.state() == 3 || x.world().getRegistryKey() != net.minecraft.world.World.OVERWORLD) return;
		if (look != n.look() || shell == null) { drop(); look = n.look(); int l = look; shell = CompletableFuture.supplyAsync(() -> build(l)); } if (!shell.isDone() || shell.isCompletedExceptionally()) return; Shell s = shell.join();
		if (dull == null) { dull = new VertexBuffer[PARTS]; shine = new VertexBuffer[PARTS]; } if (ready < PARTS) { dull[ready] = load(s.dull[ready], false); shine[ready] = load(s.shine[ready], true); ready++; if (ready < PARTS) return; } // a part a frame, so that nothing stutters
		double t = Cinema.now(), k = MathHelper.clamp((t - at) / 5, 0, 1.4), px = was.x() + (n.x() - was.x()) * k, py = was.y() + (n.y() - was.y()) * k, pz = was.z() + (n.z() - was.z()) * k; float yaw = was.yaw() + MathHelper.wrapDegrees(n.yaw() - was.yaw()) * (float) k;
		double dt = MathHelper.clamp(t - last, 0, 4); last = t; step += dt * (n.state() == 1 ? 1 : 0); double sway = n.state() == 1 ? 1 : Math.max(0, 1 - (t - at) / 5); Vec3d eye = x.camera().getPos(); double far = Math.hypot(px - eye.x, pz - eye.z);
		ShaderProgram q = RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR); if (q == null) return; RenderSystem.enableDepthTest(); RenderSystem.depthMask(true); RenderSystem.disableCull(); RenderSystem.disableBlend(); float dim = (float) MathHelper.clamp(.34 - far / 900, .16, .34);
		Matrix4f base = new Matrix4f(RenderSystem.getModelViewMatrix()).translate((float) (px - eye.x), (float) (py - eye.y + (n.state() == 1 ? Math.sin(step * .137) * .6 : 0)), (float) (pz - eye.z)).rotateY((float) Math.toRadians(-yaw)).translate(-.5f, 0, -.5f);
		for (int p = 0; p < PARTS; p++) {
			Matrix4f m = new Matrix4f(base); if (p < 8 && sway > .01) { double[] h = s.legs[p][0]; double ph = step * .0683 + (p % 2 + p / 2) % 2 * Math.PI; float a = (float) (Math.sin(ph) * .11 * sway) * (p % 2 == 0 ? 1 : -1), up = (float) (Math.max(0, Math.cos(ph)) * .10 * sway); double l = Math.hypot(s.legs[p][2][0] - h[0], s.legs[p][2][2] - h[2]); m.translate((float) h[0], (float) h[1], (float) h[2]).rotateY(a).rotate(up, (float) ((h[2] - s.legs[p][2][2]) / l) * -1, 0, (float) ((s.legs[p][2][0] - h[0]) / l)).translate((float) -h[0], (float) -h[1], (float) -h[2]); }
			if (dull[p] != null) { RenderSystem.setShaderColor(dim * 1.05f, dim * .92f, dim, 1); dull[p].bind(); dull[p].draw(m, RenderSystem.getProjectionMatrix(), q); } if (shine[p] != null) { RenderSystem.setShaderColor(1, 1, 1, 1); shine[p].bind(); shine[p].draw(m, RenderSystem.getProjectionMatrix(), q); }
		}
		VertexBuffer.unbind(); RenderSystem.setShaderColor(1, 1, 1, 1); RenderSystem.enableCull();
	}
	/** For the tests. */
	static boolean drawn() { return ready == PARTS; }
}
