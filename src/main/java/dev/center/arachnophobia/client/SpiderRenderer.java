package dev.center.arachnophobia.client;

import java.io.IOException;
import java.util.List;

import org.joml.Matrix3f;
import org.joml.Matrix4f;

import dev.center.arachnophobia.Arachnophobia;
import dev.center.arachnophobia.Kind;
import dev.center.arachnophobia.SpiderMob;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class SpiderRenderer extends EntityRenderer<SpiderMob, SpiderRenderer.State> {
	public static class State extends EntityRenderState {
		List<Gait.Bone> bones = List.of();
		int lod;
		boolean hurt, sick; float age;
		float eyes, pulse, thread = Float.NaN, top;
	}

	private static final int FULL_BRIGHT = 15728880;
	private static final Identifier SHEEN = Arachnophobia.id("textures/entity/sheen.png");
	private final int rim;
	private final float gloss;

	/** Where the eyes are, from the middle of the body: forward, up; and how high the body is carried, blocks. */
	static final java.util.Map<Kind, double[]> FACE = new java.util.EnumMap<>(Kind.class);
	private final Kind kind;
	private final Mesh mesh;
	private final Identifier texture;
	private final double reach;
	private final int[] quads;

	@SuppressWarnings("unchecked") private static List<Gait.Bone> cast(Object o) { return (List<Gait.Bone>) o; }

	public SpiderRenderer(EntityRendererFactory.Context context, Kind kind) {
		super(context);
		this.kind = kind;
		this.rim = switch (kind) { case VOIDMOTHER -> 0xC4A0FF; case BONEKING, SKULLBACK -> 0x9FF0D0; case ABYSS, LEVIATHAN, SLEEPER, DIVER -> 0x9CD8FF; case EMBER -> 0xFFB070; case CRYSTAL, THOUSAND -> 0xD8B4FF; case BROODMOTHER, TWIN, REAPER, BELLYMAW, NIGHTMARE -> 0xE8B8B0; default -> 0xB8C6DC; };
		this.gloss = switch (kind) { case VOIDMOTHER, WIDOW, EMPEROR, ANT, BEETLE, CENTIPEDE, STINGER, CRYSTAL, HORNET, BULWARK, MANTIS, DIVER, BONEKING -> .62f; case TARANTULA, JUMPER, SPIDERLING, STALKER, DUSKWING -> .10f; default -> .32f; };
		this.texture = Arachnophobia.id("textures/entity/" + kind.id() + ".png");
		this.shadowRadius = kind.habitat == Kind.Habitat.GROUND ? Math.min(3.5f, kind.width * .55f) : 0;
		try {
			this.mesh = Mesh.read(context.getResourceManager().open(Arachnophobia.id("mesh/" + kind.id() + ".amsh")));
		} catch (IOException e) {
			throw new IllegalStateException("Cannot read the mesh of " + kind.id(), e);
		}
		double r = 0, ez = 0, ey = 0; int en = 0;
		for (String what : new String[] {"eyes", "head", "cheli", ""}) { // where to look it in the eye
			for (Mesh.Part p : mesh.lods[0]) if (p.name.startsWith(what) && !p.name.equals("eyesab") && !p.name.startsWith("leg")) for (int i = 0; i < p.pos.length; i += 3) { ey += p.pivot[1] + p.pos[i + 1]; ez += p.pivot[2] + p.pos[i + 2]; en++; }
			if (en > 0) break;
		}
		FACE.put(kind, new double[] {ez / Math.max(1, en) * mesh.scale, ey / Math.max(1, en) * mesh.scale, mesh.height * mesh.scale});
		for (Mesh.Leg l : mesh.legs) r = Math.max(r, l.reach);
		quads = new int[mesh.lods.length];
		for (int l = 0; l < quads.length; l++) for (Mesh.Part p : mesh.lods[l]) quads[l] += p.quads.length / 4 * (p.name.startsWith("leg") ? 2 : 1);
		this.reach = r * mesh.scale * (kind.centipede() ? 3 : 1.25);
	}

	@Override
	public State createRenderState() { return new State(); }
	@Override public boolean shouldRender(SpiderMob e, net.minecraft.client.render.Frustum f, double x, double y, double z) { return super.shouldRender(e, f, x, y, z) && Sight.of(e, x, y, z); }

	@Override
	protected Box getBoundingBox(SpiderMob entity) { return entity.getBoundingBox().expand(reach); }

	private static final ShapeContext NOBODY = ShapeContext.absent();

	private static double[] ray(World world, double[] a, double[] b) {
		BlockHitResult h = world.raycast(new RaycastContext(new Vec3d(a[0], a[1], a[2]), new Vec3d(b[0], b[1], b[2]), RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, NOBODY));
		if (h.getType() == HitResult.Type.MISS) return null;
		Vec3d p = h.getPos();
		Direction d = h.isInsideBlock() ? Direction.UP : h.getSide();
		return new double[] {p.x, p.y, p.z, d.getOffsetX(), d.getOffsetY(), d.getOffsetZ()};
	}

	/** Crowds share one polygon budget: the more of them on screen, the sooner the lighter meshes take over. */
	private static long spent;
	private static double pressure = 1;
	/** What the spiders of the last frame cost the processor. */
	static long nanos, thought, drawn; private static long corners; private static long took, mind; static final int[] LODS = new int[4], SEEN = new int[4];
	static void newFrame() { Shape.newFrame(); double most = Config.I.detail, want = spent > most ? spent / most : 1; nanos = took; took = 0; thought = mind; mind = 0; drawn = corners; corners = 0; for (int i = 0; i < 4; i++) { SEEN[i] = LODS[i]; LODS[i] = 0; } pressure += (want * pressure > 4 ? 4 : want > 1 ? want * pressure : Math.max(1, pressure * .97)) * .2 - pressure * .2; spent = 0; }

	@Override
	public void updateRenderState(SpiderMob entity, State state, float tickDelta) { long t = System.nanoTime(); think(entity, state, tickDelta); shape(entity, state); t = System.nanoTime() - t; took += t; mind += t; }
	private void think(SpiderMob entity, State state, float tickDelta) {
		super.updateRenderState(entity, state, tickDelta);
		if (!(entity.clientAnim instanceof Gait)) entity.clientAnim = new Gait(mesh, kind);
		Gait gait = (Gait) entity.clientAnim;
		double distance = Math.sqrt(state.squaredDistanceToCamera) * pressure, size = mesh.scale;
		state.lod = distance < 6 + size * 3.4 ? 0 : distance < 20 + size * 8 ? 1 : distance < 38 + size * 14 ? 2 : 3;
		spent += quads[state.lod];
		LODS[state.lod]++; if (state.lod >= 2 && entity.farBones != null && entity.deathTime == 0 && !entity.hangs() && Float.isNaN(entity.poseThread)) { float old = entity.age + tickDelta - entity.farAge; if (old >= 0 && old < (state.lod == 3 ? 1.9f : .95f)) { state.bones = cast(entity.farBones); state.hurt = entity.hurtTime > 0; state.age = entity.age + tickDelta; state.top = 0; state.thread = Float.NaN; return; } } // far away twenty or ten poses a second are enough, the body itself still glides

		Gait.Input in = new Gait.Input();
		float age = entity.age + tickDelta;
		if (gait.fallen && entity.deathTime == 0) gait.fallen = false;
		if (gait.fallen) { state.bones = List.of(); return; }
		in.lost = entity.lost(); state.sick = entity.sick(); state.age = age;
		in.width = entity.getWidth(); in.height = entity.getHeight(); in.tight = entity.isTight();
		in.hang = entity.poseHang > 0 || entity.hangs() ? 1 : 0;
		state.thread = !Float.isNaN(entity.poseThread) ? entity.poseThread : entity.hangs() ? entity.anchor() : Float.NaN;
		in.hurt = entity.woundAge < 0 ? 99 : (age - entity.woundAge) / 20;
		in.blow = entity.clientSkill != null && age - entity.skillAge < entity.clientSkill.warn + 16 ? 0 : entity.strikes;
		in.lookYaw = -Math.toRadians(MathHelper.wrapDegrees(MathHelper.lerpAngleDegrees(tickDelta, entity.prevHeadYaw, entity.headYaw) - MathHelper.lerpAngleDegrees(tickDelta, entity.prevBodyYaw, entity.bodyYaw))); in.lookPitch = Math.toRadians(entity.getPitch(tickDelta));
		in.airborne = entity.offGround > 3 && !entity.isTouchingWater() && !entity.hangs() && kind.habitat == Kind.Habitat.GROUND;
		in.climbing = entity.isClimbingWall() && !entity.isOnGround() && !entity.isTouchingWater();
		in.swimming = entity.isTouchingWater() && entity.getFluidHeight(net.minecraft.registry.tag.FluidTags.WATER) > kind.height * .5;
		in.flying = kind.habitat == Kind.Habitat.AIR && !entity.isOnGround();
		Vec3d pos = entity.getLerpedPos(tickDelta);
		in.time = age / 20.0; in.x = pos.x; in.y = pos.y; in.z = pos.z; in.inWorld = !entity.stage;
		in.yaw = -Math.toRadians(MathHelper.lerpAngleDegrees(tickDelta, entity.prevBodyYaw, entity.bodyYaw));
		in.aggressive = entity.isAttacking();
		in.attack = (age - entity.attackAge) / 20.0;
		if (entity.clientSkill != null) { // a warning pose held as long as the player has to react, then the blow
			double since = age - entity.skillAge, warn = entity.clientSkill.warn;
			if (since >= 0 && since < warn + 16) { in.attack = since < warn ? Math.min(.115, since / 20) : .12 + (since - warn) / 20; in.aggressive = true; }
		}
		in.sleep = entity.isDormant() ? 1 : entity.lullAge > 0 ? Math.min(.8, (age - entity.lullAge) / 30.0) : MathHelper.clamp(1 - (age - entity.wakeAge - 14) / 42.0, 0, 1);
		if (age - entity.wakeAge < 95 && age - entity.wakeAge > 52) { in.attack = .115; in.aggressive = true; }
		if (entity.fuseAge >= 0) in.fuse = Math.min(1.1, (age - entity.fuseAge) / SpiderMob.FUSE_TICKS);
		if (entity.deathTime > 0) in.death = (entity.deathTime + tickDelta) / 20.0;
		World world = entity.getWorld();
		double floor = pos.y; boolean plain = state.lod >= 2 && entity.isOnGround() && !in.climbing && in.hang == 0; // from afar nobody sees which pebble the foot stands on
		state.bones = gait.update(in, plain ? (a, b) -> a[1] < floor || b[1] > floor ? null : new double[] {a[0] + (b[0] - a[0]) * (a[1] - floor) / Math.max(1e-6, a[1] - b[1]), floor, a[2] + (b[2] - a[2]) * (a[1] - floor) / Math.max(1e-6, a[1] - b[1]), 0, 1, 0} : (a, b) -> ray(world, a, b), state.lod);
		if (entity.hasPassengers()) for (Gait.Bone b : state.bones) if (mesh.lods[state.lod][b.part].name.equals("ceph") && mesh.lods[state.lod][b.part].pos.length > 0) { Saddle.spider(entity, b, mesh.lods[state.lod][b.part], mesh.scale); break; }
		if (!entity.stage) remains(entity, gait, state, pos);
		state.top = (float) (state.thread - pos.y);
		entity.seenAge = entity.age;
		if (kind.heavy() && entity.isAlive()) steps(entity, gait, world); else gait.landed.clear();
		entity.farBones = state.lod >= 2 ? state.bones : null; entity.farAge = age;
		state.hurt = entity.hurtTime > 0 && entity.deathTime == 0;
		float alive = entity.isDormant() ? .12f : entity.deathTime > 0 ? Math.max(0, 1 - entity.deathTime / (dev.center.arachnophobia.Exit.of(kind).hit() + 22f)) : 1;
		state.pulse = alive * (.75f + .25f * MathHelper.sin(age * .17f));
		state.eyes = entity.actor ? 1 : alive * (kind == Kind.THOUSAND ? (in.aggressive ? 1f : .55f) : kind.tier == Kind.Tier.COLOSSAL ? .9f : kind.boss || kind == Kind.NIGHTMARE ? .55f : .26f);
	}

	/** What can be hit: every part where it is drawn. */
	private void shape(SpiderMob e, State s) {
		if (e.stage || !Shape.wanted(e, reach)) return; Shape h = Shape.fresh(e); Mesh.Part[] parts = mesh.lods[s.lod];
		for (Gait.Bone b : s.bones) {
			Mesh.Part p = parts[b.part]; String n = p.name; if (p.pos.length == 0 || n.startsWith("wing") || n.startsWith("veil") || n.startsWith("halo") || n.startsWith("petal")) continue;
			double[] q = p.box(), r = b.r; double k = mesh.scale * b.k; h.add(M3.add(M3.scale(M3.apply(r, q[0], q[1], q[2]), k), b.t), new double[] {r[0] * q[3] * k, r[3] * q[3] * k, r[6] * q[3] * k}, new double[] {r[1] * q[4] * k, r[4] * q[4] * k, r[7] * q[4] * k}, new double[] {r[2] * q[5] * k, r[5] * q[5] * k, r[8] * q[5] * k}, b.limb, n.startsWith("head") || n.startsWith("eyes") && !n.equals("eyesab") || n.startsWith("cheli") || n.startsWith("jaw"));
		}
	}

	private static final Identifier ROT = Arachnophobia.id("textures/entity/sick_shell.png");
	private void sick(State s, Mesh.Part[] parts, MatrixStack m, VertexConsumerProvider v, int light, int overlay) {
		VertexConsumer out = v.getBuffer(RenderLayer.getEntityCutoutNoCull(ROT)); MatrixStack.Entry entry = m.peek();
		for (Gait.Bone b : s.bones) if (b.limb < 0) draw(parts[b.part], b, entry, out, light, overlay, 1f, false);
		for (Gait.Bone b : s.bones) {
			Mesh.Part p = parts[b.part]; boolean back = p.name.equals("abdomen"); if (!back && !p.name.equals("head") && !p.name.equals("seg3")) continue;
			float top = -9, z0 = 9, z1 = -9; for (int i = 0; i < p.pos.length; i += 3) { top = Math.max(top, p.pos[i + 1]); z0 = Math.min(z0, p.pos[i + 2]); z1 = Math.max(z1, p.pos[i + 2]); }
			double k = mesh.scale * b.k; double[] r = b.r, t = b.t; m.push();
			m.peek().getPositionMatrix().mul(new Matrix4f((float) (r[0] * k), (float) (r[3] * k), (float) (r[6] * k), 0, (float) (r[1] * k), (float) (r[4] * k), (float) (r[7] * k), 0, (float) (r[2] * k), (float) (r[5] * k), (float) (r[8] * k), 0, (float) t[0], (float) t[1], (float) t[2], 1));
			for (int i = 0; i < (back ? 4 : 2); i++) { m.push(); m.translate(((i * 37 % 11) / 10f - .5f) * top * .7f, top * .86f, z0 + (z1 - z0) * (.25f + .16f * i)); m.scale(-1.1f, -1.1f, 1.1f); m.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Z.rotation(((i * 53 % 7) / 6f - .5f) * .9f + .05f * MathHelper.sin(s.age * .1f + i))); CritterRenderer.growth(i, m, v, light, overlay); m.pop(); }
			m.pop();
		}
	}

	/** Cut legs and, in the end, the whole shell go their own way. */
	private void remains(SpiderMob e, Gait gait, State state, Vec3d pos) {
		int lost = e.lost(), fresh = gait.seen < 0 ? 0 : lost & ~gait.seen; gait.seen = lost;
		int light = net.minecraft.client.render.WorldRenderer.getLightmapCoordinates(e.getWorld(), net.minecraft.util.math.BlockPos.ofFloored(pos.x, pos.y + .5, pos.z));
		if (fresh != 0 && gait.shown != null && e.isAlive()) for (Gait.Bone b : gait.shown) if (b.limb >= 0 && (fresh >> b.limb & 1) != 0) Gibs.bone(mesh.lods[gait.shownLod][b.part], b, mesh.scale, pos, texture, pos.add(0, kind.height * .4, 0), Gibs.Way.FALL, 1.5, light);
		gait.shown = state.bones; gait.shownLod = state.lod;
		Gibs.Way way = switch (kind) { case CRYSTAL -> Gibs.Way.SHATTER; case EMBER, PUSTULE, SPIDERLING, STAGBEETLE, SCARAB -> Gibs.Way.BURST; case VOIDMOTHER, NIGHTMARE, ABYSS, THOUSAND, GHOSTMANTIS -> Gibs.Way.DISSOLVE; case BONEKING, SKULLBACK, REAPER, COLOSSUS, SLEEPER -> Gibs.Way.COLLAPSE; default -> Gibs.Way.FALL; };
		int when = way == Gibs.Way.SHATTER || way == Gibs.Way.BURST ? 5 : Math.max(kind.tier.ordinal() >= 2 ? 58 : 32, dev.center.arachnophobia.Exit.of(kind).end() - 12);
		if (!Config.I.gibs || e.deathTime < when) return;
		gait.fallen = true;
		for (Gait.Bone b : state.bones) Gibs.bone(mesh.lods[state.lod][b.part], b, mesh.scale, pos, texture, pos.add(0, kind.height * .1, 0), way, Math.sqrt(kind.width), light);
		state.bones = List.of();
		net.minecraft.sound.SoundEvent s = way == Gibs.Way.SHATTER ? net.minecraft.sound.SoundEvents.BLOCK_AMETHYST_CLUSTER_BREAK : way == Gibs.Way.DISSOLVE ? net.minecraft.sound.SoundEvents.PARTICLE_SOUL_ESCAPE.value() : way == Gibs.Way.COLLAPSE ? net.minecraft.sound.SoundEvents.ENTITY_SKELETON_DEATH : Arachnophobia.sound("splat");
		e.getWorld().playSound(pos.x, pos.y, pos.z, s, e.getSoundCategory(), 1.1f, .8f, false);
	}

	@Override
	public void render(State state, MatrixStack matrices, VertexConsumerProvider consumers, int light) { long t = System.nanoTime(); paint(state, matrices, consumers, light); took += System.nanoTime() - t; }
	private void paint(State state, MatrixStack matrices, VertexConsumerProvider consumers, int light) {
		if (!state.invisible) {
			Mesh.Part[] parts = mesh.lods[state.lod];
			MatrixStack.Entry entry = matrices.peek();
			int overlay = OverlayTexture.packUv(OverlayTexture.getU(0), OverlayTexture.getV(state.hurt));
			if (kind.boss) { int block = Math.max(light >> 4 & 15, kind.tier == Kind.Tier.COLOSSAL ? 12 : kind.tier == Kind.Tier.BOSS ? 8 : 5); light = light & ~0xF0 | block << 4; } // a boss lost in the dark is only a shadow
			VertexConsumer solid = consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(texture));
			for (Gait.Bone b : state.bones) draw(parts[b.part], b, entry, solid, light, overlay, 1f, false);
			if (state.sick) sick(state, parts, matrices, consumers, light, overlay);
			if (!Float.isNaN(state.thread) && state.top > 0) thread(state, entry, consumers, light);
			VertexConsumer glow = null;
			for (Gait.Bone b : state.bones) {
				Mesh.Part p = parts[b.part];
				float g = p.name.startsWith("eyes") ? state.eyes : p.glow > 0 ? Math.min(1, p.glow * 6) * state.pulse : 0;
				if (g <= .01f || state.lod == 3 && pressure > 1.6 && !kind.boss) continue;
				if (glow == null) glow = consumers.getBuffer(RenderLayer.getEyes(texture));
				draw(p, b, entry, glow, FULL_BRIGHT, OverlayTexture.DEFAULT_UV, g, true);
			}
			if (kind == Kind.VOIDMOTHER && state.pulse > .01f) for (Gait.Bone b : state.bones) { // light in the joints
				Mesh.Part p = parts[b.part];
				if (p.glow > 0 || p.lit.length == 0) continue;
				if (glow == null) glow = consumers.getBuffer(RenderLayer.getEyes(texture));
				place(p, b, entry); emit(p, p.lit, glow, FULL_BRIGHT, OverlayTexture.DEFAULT_UV, state.pulse, true);
			}
			if (state.lod == 0 && pressure < 1.15 && spent < 80_000 && !Atmosphere.shaders()) {
				float bright = .30f + .70f * Math.max(light >> 4 & 15, (light >> 20 & 15) * .8f) / 15f;
				VertexConsumer sheen = consumers.getBuffer(RenderLayer.getEyes(SHEEN));
				for (Gait.Bone b : state.bones) { Mesh.Part p = parts[b.part]; if (!p.name.startsWith("eyes") && p.glow * 6 < .9f) { place(p, b, entry); sheen(p, sheen, bright); } }
			}
		}
		super.render(state, matrices, consumers, light);
	}

	/** Every foot of a big one is heard where it comes down. */
	private void steps(SpiderMob e, Gait gait, World world) {
		double[] f = gait.landed.poll();
		if (f == null) return;
		gait.landed.clear();
		if (e.age - e.stepAge < (kind.tier == Kind.Tier.COLOSSAL ? 4 : 3)) return;
		e.stepAge = e.age;
		e.footfall(f[0], f[1], f[2]);
		if (kind.tier == Kind.Tier.COLOSSAL) { double d = net.minecraft.client.MinecraftClient.getInstance().gameRenderer.getCamera().getPos().distanceTo(new Vec3d(f[0], f[1], f[2])); if (d < 34) Cinema.bump((float) (.34 * (1 - d / 34))); }
	}

	private static final Identifier ROPE = Arachnophobia.id("textures/entity/rope.png");
	/** Two crossed ribbons from the spinnerets to the ceiling. */
	private void thread(State s, MatrixStack.Entry entry, VertexConsumerProvider consumers, int light) {
		VertexConsumer v = consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(ROPE));
		float y0 = kind.height * .85f, y1 = s.top, w = .012f + .008f * kind.width, l = (y1 - y0) * 2;
		if (y1 <= y0) return;
		for (int k = 0; k < 2; k++) {
			float a = k == 0 ? w : 0, b = k == 0 ? 0 : w;
			float[][] q = {{-a, y0, -b, 0, 0}, {a, y0, b, 1, 0}, {a, y1, b, 1, l}, {-a, y1, -b, 0, l}};
			for (float[] p : q) v.vertex(entry, p[0], p[1], p[2]).color(-1).texture(p[3], p[4]).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 1, 0);
		}
	}

	private static float[] at = new float[0], nn = new float[0], shine = new float[0];

	/** Every corner is shared by four quads, so it is moved once and written four times. */
	private void place(Mesh.Part p, Gait.Bone b, MatrixStack.Entry entry) {
		double k = mesh.scale * b.k;
		double[] r = b.r, t = b.t;
		// JOML constructors take columns
		Matrix4f m = new Matrix4f(entry.getPositionMatrix()).mul(new Matrix4f((float) (r[0] * k), (float) (r[3] * k), (float) (r[6] * k), 0, (float) (r[1] * k), (float) (r[4] * k), (float) (r[7] * k), 0,
				(float) (r[2] * k), (float) (r[5] * k), (float) (r[8] * k), 0, (float) t[0], (float) t[1], (float) t[2], 1));
		Matrix3f n = new Matrix3f(entry.getNormalMatrix()).mul(new Matrix3f((float) r[0], (float) r[3], (float) r[6], (float) r[1], (float) r[4], (float) r[7], (float) r[2], (float) r[5], (float) r[8]));
		float a00 = m.m00(), a01 = m.m01(), a02 = m.m02(), a10 = m.m10(), a11 = m.m11(), a12 = m.m12(), a20 = m.m20(), a21 = m.m21(), a22 = m.m22(), a30 = m.m30(), a31 = m.m31(), a32 = m.m32();
		float n00 = n.m00() / 127f, n01 = n.m01() / 127f, n02 = n.m02() / 127f, n10 = n.m10() / 127f, n11 = n.m11() / 127f, n12 = n.m12() / 127f, n20 = n.m20() / 127f, n21 = n.m21() / 127f, n22 = n.m22() / 127f;
		int size = p.pos.length;
		if (at.length < size) { at = new float[size * 3 / 2]; nn = new float[size * 3 / 2]; shine = new float[size / 2 + 3]; }
		float[] pos = p.pos; byte[] nrm = p.nrm;
		for (int i = 0; i < size; i += 3) {
			float x = pos[i], y = pos[i + 1], z = pos[i + 2]; int u = nrm[i], v = nrm[i + 1], w = nrm[i + 2];
			at[i] = a00 * x + a10 * y + a20 * z + a30; at[i + 1] = a01 * x + a11 * y + a21 * z + a31; at[i + 2] = a02 * x + a12 * y + a22 * z + a32;
			nn[i] = n00 * u + n10 * v + n20 * w; nn[i + 1] = n01 * u + n11 * v + n21 * w; nn[i + 2] = n02 * u + n12 * v + n22 * w;
		}
	}

	private static void emit(Mesh.Part p, int[] quads, VertexConsumer out, int light, int overlay, float tint, boolean flat) {
		int alpha = (int) (tint * 255) << 24; // the eyes layer blends by alpha: 0 = world light, 1 = fully lit
		for (int i : quads) {
			int c = flat ? 255 : p.shade[i] & 255, j = i * 3;
			out.vertex(at[j], at[j + 1], at[j + 2], alpha | c << 16 | c << 8 | c, p.uv[i * 2], p.uv[i * 2 + 1], overlay, light, nn[j], nn[j + 1], nn[j + 2]);
		}
	}

	/** Light sliding over the shell: a rim against the background and a highlight from above. Vanilla has neither. */
	private void sheen(Mesh.Part p, VertexConsumer out, float bright) {
		int size = p.pos.length;
		for (int i = 0, k = 0; i < size; i += 3, k++) {
			float x = at[i], y = at[i + 1], z = at[i + 2], l = 1f / (float) Math.sqrt(x * x + y * y + z * z + 1e-6f), vx = -x * l, vy = -y * l, vz = -z * l, a = nn[i], b = nn[i + 1], c = nn[i + 2];
			float e = 1 - Math.abs(a * vx + b * vy + c * vz), hx = vx + .32f, hy = vy + .86f, hz = vz + .40f, h = (a * hx + b * hy + c * hz) / (float) Math.sqrt(hx * hx + hy * hy + hz * hz + 1e-6f);
			float s = h <= 0 ? 0 : h * h; s *= s; s *= s; s *= s; s *= s; // to the 32nd
			shine[k] = Math.min(.8f, (e * e * e * (.30f + .20f * Math.max(0, b)) + s * gloss) * bright * ((p.shade[k] & 255) / 255f));
		}
		int[] q = p.quads; float[] uv = p.uv;
		for (int f = 0; f + 3 < q.length; f += 4) {
			int a = q[f], b = q[f + 1], c = q[f + 2], d = q[f + 3];
			if (shine[a] + shine[b] + shine[c] + shine[d] < .10f || kind != Kind.VOIDMOTHER && uv[a * 2 + 1] > .875f && uv[a * 2] < .5f) continue; // tufts are cut out of the texture
			for (int k = 0; k < 4; k++) { int i = q[f + k], j = i * 3; out.vertex(at[j], at[j + 1], at[j + 2], (int) (shine[i] * 255) << 24 | rim, .5f, .5f, OverlayTexture.DEFAULT_UV, FULL_BRIGHT, nn[j], nn[j + 1], nn[j + 2]); }
		}
	}

	private void draw(Mesh.Part p, Gait.Bone b, MatrixStack.Entry entry, VertexConsumer out, int light, int overlay, float tint, boolean flat) { long t = System.nanoTime(); place(p, b, entry); emit(p, p.quads, out, light, overlay, tint, flat); corners += System.nanoTime() - t; }
}
