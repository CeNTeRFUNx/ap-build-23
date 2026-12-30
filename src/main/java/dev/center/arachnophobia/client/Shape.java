package dev.center.arachnophobia.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import dev.center.arachnophobia.Combat;
import dev.center.arachnophobia.Critter;
import dev.center.arachnophobia.Net;
import dev.center.arachnophobia.SpiderMob;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * The body as it is seen this very frame: a turned box for every part of every leg. The crosshair is held against it, not against one
 * upright box around the middle, so a blow lands where it is aimed and a leg is a leg.
 */
public final class Shape {
	/** Centre from the position of the mob, three half axes (blocks), which leg it belongs to or -1, head or not. */
	record Bone(double[] c, double[] u, double[] v, double[] w, int limb, boolean head) { }
	final List<Bone> bones = new ArrayList<>(); long frame;
	private static final Map<Entity, Shape> ALL = new WeakHashMap<>();
	private static long now; static int aimed = -1, limb = -1; static boolean head; private static Entity target;

	static void newFrame() { now++; }
	/** Worth the trouble? Only what is near and close to the line of sight, or everything while hitboxes are shown. */
	static boolean wanted(Entity e, double far) {
		MinecraftClient c = MinecraftClient.getInstance(); if (c.player == null || c.world != e.getWorld() || !e.isAlive()) return false;
		if (c.getEntityRenderDispatcher().shouldRenderHitboxes()) return e.squaredDistanceTo(c.player) < 48 * 48;
		if (e == c.player.getVehicle()) return false; double reach = c.player.getEntityInteractionRange() + 1; Vec3d a = c.player.getCameraPosVec(1), b = a.add(c.player.getRotationVec(1).multiply(reach));
		return e.squaredDistanceTo(c.player) < (reach + far + 2) * (reach + far + 2) && e.getBoundingBox().expand(far + .5).raycast(a, b).isPresent() || e.getBoundingBox().expand(far + .5).contains(a) && e.squaredDistanceTo(c.player) < (reach + far + 2) * (reach + far + 2);
	}
	static Shape fresh(Entity e) { Shape s = ALL.computeIfAbsent(e, k -> new Shape()); s.bones.clear(); s.frame = now; return s; }
	/** The mob is drawn as somebody else: his body counts for it. */
	static void lend(Entity drawn, Entity real) { Shape s = ALL.get(drawn); if (s != null) ALL.put(real, s); }
	void add(double[] c, double[] u, double[] v, double[] w, int limb, boolean head) { bones.add(new Bone(c, u, v, w, limb, head)); }
	/** A box of a model under the matrix it is drawn with, pixels. */
	void add(Matrix4f m, float x0, float y0, float z0, float x1, float y1, float z1, int limb, boolean head) {
		Vector3f c = m.transformPosition(new Vector3f((x0 + x1) / 32, (y0 + y1) / 32, (z0 + z1) / 32)), u = m.transformDirection(new Vector3f((x1 - x0) / 32, 0, 0)), v = m.transformDirection(new Vector3f(0, (y1 - y0) / 32, 0)), w = m.transformDirection(new Vector3f(0, 0, (z1 - z0) / 32));
		add(new double[] {c.x, c.y, c.z}, new double[] {u.x, u.y, u.z}, new double[] {v.x, v.y, v.z}, new double[] {w.x, w.y, w.z}, limb, head);
	}

	/** Way along the ray to one box grown by so much, or -1. */
	private static double hit(Bone b, double[] o, double[] d, double grow) {
		double[] p = M3.sub(b.c, o); double in = 0, out = 1e9;
		for (double[] a : new double[][] {b.u, b.v, b.w}) {
			double half = M3.len(a); double[] n = half < 1e-6 ? new double[] {0, 1, 0} : M3.scale(a, 1 / half); double e = M3.dot(n, p), f = M3.dot(n, d), h = half + grow;
			if (Math.abs(f) < 1e-7) { if (Math.abs(e) > h) return -1; continue; }
			double t0 = (e - h) / f, t1 = (e + h) / f; if (t0 > t1) { double q = t0; t0 = t1; t1 = q; } in = Math.max(in, t0); out = Math.min(out, t1); if (in > out) return -1;
		}
		return in;
	}

	/** After the game has made up its mind what the crosshair is on. */
	public static void pick(float delta) {
		MinecraftClient c = MinecraftClient.getInstance(); limb = -1; head = false; target = null; if (c.player == null || c.world == null || c.getCameraEntity() != c.player || c.player.isSpectator() || Cinema.active()) return;
		Vec3d eye = c.player.getCameraPosVec(delta), look = c.player.getRotationVec(delta); double reach = c.player.getEntityInteractionRange(), best = reach; HitResult was = c.crosshairTarget;
		if (was != null && was.getType() != HitResult.Type.MISS && !(was instanceof EntityHitResult w && ours(w.getEntity()))) best = Math.min(best, was.getPos().distanceTo(eye));
		BlockHitResult wall = null; if (was instanceof EntityHitResult w && ours(w.getEntity())) { HitResult h = c.player.raycast(Math.max(reach, c.player.getBlockInteractionRange()), delta, false); if (h instanceof BlockHitResult b) { wall = b; if (b.getType() != HitResult.Type.MISS) best = Math.min(best, b.getPos().distanceTo(eye)); } }
		double[] d = {look.x, look.y, look.z}; Entity on = null; Bone part = null;
		for (int pass = 0; pass < 2 && on == null; pass++) for (Map.Entry<Entity, Shape> q : ALL.entrySet()) { // exactly first, then with a finger's breadth to spare
			Entity e = q.getKey(); Shape s = q.getValue(); if (e == null || now - s.frame > 2 || !e.isAlive() || e.isInvisibleTo(c.player) || e == c.player.getVehicle() || e.getWorld() != c.world) continue;
			Vec3d p = e.getLerpedPos(delta); double[] o = {eye.x - p.x, eye.y - p.y, eye.z - p.z};
			for (Bone b : s.bones) { double t = hit(b, o, d, pass == 0 ? .03 : .13); if (t >= 0 && t < best) { best = t; on = e; part = b; } }
		}
		if (on != null) { c.crosshairTarget = new EntityHitResult(on, eye.add(look.multiply(best))); c.targetedEntity = on; target = on; limb = part.limb; head = part.head; aimed = on.getId(); return; }
		if (was instanceof EntityHitResult w && ours(w.getEntity()) && ALL.containsKey(w.getEntity()) && now - ALL.get(w.getEntity()).frame <= 2 && w.getEntity().getWidth() > 1.1f && wall != null) { // between the legs, through thin air
			double hand = c.player.getBlockInteractionRange(); c.targetedEntity = null; c.crosshairTarget = wall.getType() == HitResult.Type.MISS || wall.getPos().distanceTo(eye) <= hand ? wall : BlockHitResult.createMissed(wall.getPos(), wall.getSide(), wall.getBlockPos());
		}
	}
	/** For tests. */
	static List<Bone> of(Entity e) { Shape s = ALL.get(e); return s == null || now - s.frame > 3 ? List.of() : List.copyOf(s.bones); }
	private static boolean ours(Entity e) { return e instanceof SpiderMob || e instanceof Critter; }
	/** Tells the server which part the blow is meant for. */
	static void swing(Entity e) { if (e == target && ClientPlayNetworking.canSend(Net.Aimed.ID)) ClientPlayNetworking.send(new Net.Aimed(e.getId(), limb, (head ? Combat.Spot.HEAD : limb >= 0 ? Combat.Spot.LEG : Combat.Spot.BODY).ordinal())); }

	private static final int[][] EDGES = {{0, 1}, {1, 3}, {3, 2}, {2, 0}, {4, 5}, {5, 7}, {7, 6}, {6, 4}, {0, 4}, {1, 5}, {2, 6}, {3, 7}};
	/** F3 + B: the real shape in green, legs in orange, the head in red. */
	public static void show(Entity e, MatrixStack m, VertexConsumer v) {
		Shape s = ALL.get(e); if (s == null || now - s.frame > 2) return; MatrixStack.Entry q = m.peek();
		for (Bone b : s.bones) {
			float r = b.head ? 1 : b.limb >= 0 ? 1 : .3f, g = b.head ? .25f : b.limb >= 0 ? .65f : 1, l = b.head ? .2f : b.limb >= 0 ? .15f : .4f; double[][] p = new double[8][];
			for (int i = 0; i < 8; i++) p[i] = M3.mad(M3.mad(M3.mad(b.c, b.u, (i & 1) * 2 - 1), b.v, (i >> 1 & 1) * 2 - 1), b.w, (i >> 2) * 2 - 1);
			for (int[] k : EDGES) { double[] n = M3.unit(M3.sub(p[k[1]], p[k[0]])); for (int j = 0; j < 2; j++) v.vertex(q, (float) p[k[j]][0], (float) p[k[j]][1], (float) p[k[j]][2]).color(r, g, l, 1f).normal(q, (float) n[0], (float) n[1], (float) n[2]); }
		}
	}
}
