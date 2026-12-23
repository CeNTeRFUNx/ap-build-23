package dev.center.arachnophobia.client;

import java.util.ArrayDeque;
import java.util.Iterator;

import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import dev.center.arachnophobia.Arachnophobia;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

/** What is left of the dead and what was cut from the living: every piece of the model flies, falls, lies down and fades. */
public final class Gibs {
	private Gibs() { }
	/** FALL drops where it stood, BURST is thrown apart, SHATTER breaks like glass, COLLAPSE goes straight down, DISSOLVE rises and thins out. */
	public enum Way { FALL, BURST, SHATTER, COLLAPSE, DISSOLVE }

	private static final int MOST = 420;
	private static final class Piece {
		Identifier texture; ModelPart.Cuboid box; Mesh.Part mesh; boolean glow;
		/** Its shape and turn as it was on the body, and the middle of it in its own numbers. */
		Matrix3f shape; Vector3f middle;
		double x, y, z, px, py, pz; float vx, vy, vz, ax, ay, az, spin, was, turn, half, scale = 1;
		int age, life, light; Way way; boolean lies;
	}
	private static final ArrayDeque<Piece> ALL = new ArrayDeque<>();
	private static final java.util.Random RND = new java.util.Random();

	private static void add(Piece p, Vec3d from, Way way, double force) {
		if (!Config.I.gibs) return;
		if (ALL.size() >= MOST) ALL.pollFirst();
		double dx = p.x - from.x, dy = p.y - from.y, dz = p.z - from.z, l = Math.max(.15, Math.sqrt(dx * dx + dy * dy + dz * dz));
		double out = switch (way) { case BURST -> .20; case SHATTER -> .13; case FALL -> .055; case COLLAPSE -> .022; case DISSOLVE -> .012; } * force, up = switch (way) { case BURST -> .24; case SHATTER -> .15; case FALL -> .09; case COLLAPSE -> 0; case DISSOLVE -> .02; } * Math.sqrt(force);
		p.vx = (float) (dx / l * out + RND.nextGaussian() * out * .35); p.vy = (float) (up * (.6 + RND.nextDouble() * .7) + dy / l * out * .4); p.vz = (float) (dz / l * out + RND.nextGaussian() * out * .35);
		Vector3f a = new Vector3f((float) RND.nextGaussian(), (float) RND.nextGaussian() * .4f, (float) RND.nextGaussian()).normalize(); p.ax = a.x; p.ay = a.y; p.az = a.z;
		p.turn = (float) ((way == Way.COLLAPSE ? .06 : way == Way.DISSOLVE ? .03 : .20 + RND.nextDouble() * .25) * (RND.nextBoolean() ? 1 : -1));
		p.px = p.x; p.py = p.y; p.pz = p.z; p.way = way; p.life = way == Way.DISSOLVE ? 34 + RND.nextInt(20) : 90 + RND.nextInt(70);
		ALL.addLast(p);
	}

	/** The body of a box mob as it stands on the screen right now. The matrices are the camera's. */
	public static void boxes(ModelPart root, MatrixStack m, Identifier texture, Vec3d from, Way way, double force, int light, String only, int lost) {
		Vec3d cam = MinecraftClient.getInstance().gameRenderer.getCamera().getPos();
		root.forEachCuboid(m, (e, path, i, box) -> {
			if (only != null && !java.util.Arrays.asList(path.split("/")).contains(only)) return;
			if (CritterRenderer.cut(path, lost)) return;
			float w = box.maxX - box.minX, h = box.maxY - box.minY, d = box.maxZ - box.minZ;
			if (w * h + h * d + w * d < 3) return; // crumbs
			Piece p = new Piece(); p.box = box; p.texture = texture; p.middle = new Vector3f((box.minX + box.maxX) / 32f, (box.minY + box.maxY) / 32f, (box.minZ + box.maxZ) / 32f);
			Matrix4f q = e.getPositionMatrix(); p.shape = new Matrix3f(q); Vector3f at = q.transformPosition(new Vector3f(p.middle));
			p.x = at.x + cam.x; p.y = at.y + cam.y; p.z = at.z + cam.z; p.half = Math.min(w, Math.min(h, d)) / 32f * p.shape.getColumn(0, new Vector3f()).length(); p.light = light;
			add(p, from, way, force);
		});
	}

	/** One bone of a spider: a leg that was cut, or a piece of the shell. */
	public static void bone(Mesh.Part part, Gait.Bone b, double scale, Vec3d body, Identifier texture, Vec3d from, Way way, double force, int light) {
		if (part.quads.length == 0) return;
		Piece p = new Piece(); p.mesh = part; p.texture = texture; p.glow = part.glow > .1f;
		double k = scale * b.k; double[] r = b.r; float cx = 0, cy = 0, cz = 0; int n = part.pos.length / 3; float lo = 99, hi = -99;
		for (int i = 0; i < part.pos.length; i += 3) { cx += part.pos[i]; cy += part.pos[i + 1]; cz += part.pos[i + 2]; lo = Math.min(lo, part.pos[i + 1]); hi = Math.max(hi, part.pos[i + 1]); }
		p.middle = new Vector3f(cx / n, cy / n, cz / n);
		p.shape = new Matrix3f((float) (r[0] * k), (float) (r[3] * k), (float) (r[6] * k), (float) (r[1] * k), (float) (r[4] * k), (float) (r[7] * k), (float) (r[2] * k), (float) (r[5] * k), (float) (r[8] * k));
		Vector3f at = p.shape.transform(new Vector3f(p.middle)); p.x = body.x + b.t[0] + at.x; p.y = body.y + b.t[1] + at.y; p.z = body.z + b.t[2] + at.z; p.half = (float) Math.min(.6, (hi - lo) * k * .3); p.light = light;
		add(p, from, way, force);
	}

	public static void clear() { ALL.clear(); }

	public static void tick(MinecraftClient c) {
		ClientWorld w = c.world; if (w == null) { ALL.clear(); return; }
		if (c.isPaused()) return;
		for (Iterator<Piece> it = ALL.iterator(); it.hasNext();) {
			Piece p = it.next(); p.px = p.x; p.py = p.y; p.pz = p.z; p.was = p.spin;
			if (++p.age >= p.life) { it.remove(); continue; }
			if (p.way == Way.DISSOLVE) { p.vy = Math.min(.06f, p.vy + .002f); p.x += p.vx; p.y += p.vy; p.z += p.vz; p.spin += p.turn; if (p.age % 5 == 0) w.addParticle(net.minecraft.particle.ParticleTypes.SOUL, p.x, p.y, p.z, 0, .02, 0); continue; }
			if (p.lies) { if ((p.age & 7) == 0 && w.getBlockState(BlockPos.ofFloored(p.x, p.y - p.half - .12, p.z)).isAir()) p.lies = false; continue; }
			p.vy -= .045f; p.vx *= .98f; p.vz *= .98f; p.vy *= .98f; p.spin += p.turn;
			Vec3d a = new Vec3d(p.x, p.y, p.z), b = a.add(p.vx, p.vy, p.vz), d = b.subtract(a); double l = d.length();
			Vec3d far = l < 1e-5 ? b : b.add(d.multiply(p.half / l));
			BlockHitResult h = w.raycast(new RaycastContext(a, far, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, net.minecraft.block.ShapeContext.absent()));
			if (h.getType() == HitResult.Type.MISS || h.isInsideBlock()) { p.x = b.x; p.y = b.y; p.z = b.z; if (h.isInsideBlock()) { p.vx = p.vz = 0; if (p.age > 6) p.lies = true; } continue; }
			Vec3d q = h.getPos().subtract(l < 1e-5 ? Vec3d.ZERO : d.multiply(p.half / l)); p.x = q.x; p.y = q.y; p.z = q.z;
			switch (h.getSide().getAxis()) { case X -> p.vx *= -.35f; case Z -> p.vz *= -.35f; default -> { boolean down = p.vy < 0; p.vy *= -.30f; p.vx *= .62f; p.vz *= .62f; p.turn *= .55f; if (down && Math.abs(p.vy) < .055f) { p.lies = true; p.y = h.getPos().y + p.half; } } }
		}
	}

	public static void draw(WorldRenderContext c) {
		if (ALL.isEmpty()) return;
		VertexConsumerProvider v = c.consumers(); if (v == null) return;
		Vec3d cam = c.camera().getPos(); float dt = c.tickCounter().getTickDelta(false); MatrixStack m = c.matrixStack(); ClientWorld w = c.world();
		for (Piece p : ALL) {
			double x = p.px + (p.x - p.px) * dt, y = p.py + (p.y - p.py) * dt, z = p.pz + (p.z - p.pz) * dt;
			if (cam.squaredDistanceTo(x, y, z) > 48 * 48 || !c.frustum().isVisible(new net.minecraft.util.math.Box(x - 1.5, y - 1.5, z - 1.5, x + 1.5, y + 1.5, z + 1.5))) continue;
			float left = p.life - p.age - dt, k = p.way == Way.DISSOLVE ? Math.max(0, left / p.life) : Math.min(1, left / 16f);
			if (k <= 0) continue;
			if (((p.age + System.identityHashCode(p)) & 7) == 0) p.light = WorldRenderer.getLightmapCoordinates(w, BlockPos.ofFloored(x, y + .2, z));
			m.push(); m.translate(x - cam.x, y - cam.y, z - cam.z);
			Matrix4f q = new Matrix4f().rotate(p.was + (p.spin - p.was) * dt, p.ax, p.ay, p.az).mul(new Matrix4f(p.shape)).scale(k).translate(-p.middle.x, -p.middle.y, -p.middle.z);
			m.peek().getPositionMatrix().mul(q); Matrix3f n = new Matrix3f(q); n.scale(1 / Math.max(1e-4f, n.getColumn(0, new Vector3f()).length())); m.peek().getNormalMatrix().mul(n);
			VertexConsumer out = v.getBuffer(RenderLayer.getEntityCutoutNoCull(p.texture));
			if (p.box != null) p.box.renderCuboid(m.peek(), out, p.light, OverlayTexture.DEFAULT_UV, -1); else mesh(p.mesh, m.peek(), out, p.light);
			m.pop();
		}
	}
	private static void mesh(Mesh.Part p, MatrixStack.Entry e, VertexConsumer out, int light) {
		Matrix4f m = e.getPositionMatrix(); Matrix3f n = e.getNormalMatrix(); Vector3f a = new Vector3f();
		for (int i : p.quads) {
			int j = i * 3, s = p.shade[i] & 255; m.transformPosition(p.pos[j], p.pos[j + 1], p.pos[j + 2], a); float x = a.x, y = a.y, z = a.z; n.transform(p.nrm[j] / 127f, p.nrm[j + 1] / 127f, p.nrm[j + 2] / 127f, a);
			out.vertex(x, y, z, 0xFF000000 | s << 16 | s << 8 | s, p.uv[i * 2], p.uv[i * 2 + 1], OverlayTexture.DEFAULT_UV, light, a.x, a.y, a.z);
		}
	}
}
