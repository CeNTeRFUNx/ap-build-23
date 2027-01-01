package dev.center.arachnophobia.client;

import dev.center.arachnophobia.Arachnophobia;
import dev.center.arachnophobia.Critter;
import dev.center.arachnophobia.Kind;
import dev.center.arachnophobia.SpiderMob;

import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;

/** Insects, snakes and lords as box mobs: a double walks where the mob walks, and the ordinary renderer draws the double with the body from fauna/(kind).json. */
public class PixelBoss extends EntityRenderer<SpiderMob, CritterRenderer.State> {
	/** Scale of a pixel, as in tools/kin20.py. */
	private static final Map<Kind, Float> SIZE = Map.ofEntries(Map.entry(Kind.WORKER, 0.62f), Map.entry(Kind.ANT, 0.86f), Map.entry(Kind.FIREANT, 0.74f), Map.entry(Kind.ANTQUEEN, 2.1f), Map.entry(Kind.BEETLE, 1.7f), Map.entry(Kind.LADYBIRD, 0.72f), Map.entry(Kind.SCARAB, 1.0f), Map.entry(Kind.STAGBEETLE, 1.35f), Map.entry(Kind.HORNET, 0.95f), Map.entry(Kind.BUMBLEBEE, 0.8f), Map.entry(Kind.HONEYGUARD, 1.05f), Map.entry(Kind.MANTIS, 1.2f), Map.entry(Kind.ORCHIDMANTIS, 0.9f), Map.entry(Kind.GHOSTMANTIS, 1.1f), Map.entry(Kind.MANTISDRAGON, 2.5f), Map.entry(Kind.STINGER, 1.15f), Map.entry(Kind.EMPEROR, 2.1f), Map.entry(Kind.SPINE, 1.05f), Map.entry(Kind.CENTIPEDE, 1.05f), Map.entry(Kind.TIGERPEDE, 1.15f), Map.entry(Kind.HOUSEPEDE, 0.9f), Map.entry(Kind.MILLIPEDE, 0.85f), Map.entry(Kind.SCOLOMOTHER, 2.3f), Map.entry(Kind.VIPER, 1.15f), Map.entry(Kind.COBRA, 0.85f), Map.entry(Kind.SERPENT, 1.15f), Map.entry(Kind.SERPENTMOTHER, 2.1f), Map.entry(Kind.COLOSSUS, 1.75f), Map.entry(Kind.REAPER, 1.45f), Map.entry(Kind.THOUSAND, 1.5f), Map.entry(Kind.HIVE, 1.9f), Map.entry(Kind.SKULLBACK, 1.55f), Map.entry(Kind.BROODMOTHER, 2.05f), Map.entry(Kind.TWIN, 2.05f), Map.entry(Kind.ABYSS, 1.7f), Map.entry(Kind.BONEKING, 1.55f), Map.entry(Kind.LEVIATHAN, 3.1f), Map.entry(Kind.SLEEPER, 2.55f), Map.entry(Kind.VOIDMOTHER, 2.55f));
	private final CritterRenderer inner;
	private final Kind kind;
	private final Critter.Species gait;
	private static final class Climb { float k; }
	private final Map<SpiderMob, Climb> walls = new WeakHashMap<>();
	private final Map<SpiderMob, Critter> doubles = new WeakHashMap<>();

	public PixelBoss(EntityRendererFactory.Context context, Kind kind) {
		super(context); this.kind = kind;
		gait = kind.habitat == Kind.Habitat.AIR ? Critter.Species.TARANTULAHAWK : Critter.Species.HERCULESBEETLE; inner = new CritterRenderer(context, gait, kind.id()); inner.sheds(SpiderMob.comesOff(kind)); shadowRadius = kind.width * .5f;
	}

	CritterRenderer inner() { return inner; }
	private Gibs.Way way() {
		return switch (kind) { case VOIDMOTHER, REAPER, THOUSAND, GHOSTMANTIS -> Gibs.Way.DISSOLVE; case ABYSS, SLEEPER -> Gibs.Way.SHATTER; case BONEKING, SKULLBACK, COLOSSUS, HIVE -> Gibs.Way.COLLAPSE; default -> Gibs.Way.FALL; };
	}

	@Override public CritterRenderer.State createRenderState() { return new CritterRenderer.State(); } // the parent asks for one before the inner renderer exists
	@Override protected Box getBoundingBox(SpiderMob e) { return e.getBoundingBox().expand(e.kind.width * (e.kind.centipede() || e.kind == Kind.LEVIATHAN ? 3 : 1)); }

	@Override
	public void updateRenderState(SpiderMob e, CritterRenderer.State s, float delta) {
		Critter c = doubles.get(e);
		if (c == null || c.getWorld() != e.getWorld()) {
			c = Arachnophobia.CRITTERS.get(gait).create(e.getWorld(), net.minecraft.entity.SpawnReason.LOAD); if (c == null) return; c.setId(e.getId()); doubles.put(e, c);
			CritterRenderer.Motion m = new CritterRenderer.Motion(e.getId()); m.size = SIZE.get(kind); m.grown = kind.width / gait.width; m.way = way(); m.scene = kind.boss; m.limbs = e.pairs() == null ? 0 : e.pairs().length * 2; c.clientAnim = m;
		}
		follow(e, c);
		inner.updateRenderState(c, s, delta); Shape.lend(c, e); s.asleep = e.isDormant(); s.sick = e.sick(); s.broken = e.broken();
		Climb w = walls.computeIfAbsent(e, k -> new Climb()); w.k += ((!kind.boss && kind.habitat == Kind.Habitat.GROUND && e.isClimbingWall() && !e.isOnGround() && !e.isTouchingWater() ? 1 : 0) - w.k) * .16f; s.climb = w.k;
		if (kind.boss && e.deathTime > 0) s.death = scene(e, delta);
		if (e.skillAge > e.attackAge && e.clientSkill != null) { s.since *= 7f / e.clientSkill.warn; float a = s.since / 9; s.attack = a >= 0 && a < 1 ? MathHelper.sin(a * MathHelper.PI) : 0; } // the blow falls when the warning is over
		s.limbFrequency = e.limbAnimator.getPos(delta); s.limbAmplitudeMultiplier = e.limbAnimator.getSpeed(delta);
	}

	private static void follow(SpiderMob e, Critter c) {
		c.setPosition(e.getPos()); c.prevX = e.prevX; c.prevY = e.prevY; c.prevZ = e.prevZ; c.lastRenderX = e.lastRenderX; c.lastRenderY = e.lastRenderY; c.lastRenderZ = e.lastRenderZ;
		c.setYaw(e.getYaw()); c.prevYaw = e.prevYaw; c.setPitch(e.getPitch()); c.prevPitch = e.prevPitch; c.bodyYaw = e.bodyYaw; c.prevBodyYaw = e.prevBodyYaw; c.headYaw = e.headYaw; c.prevHeadYaw = e.prevHeadYaw;
		c.setVelocity(e.getVelocity()); c.setOnGround(e.isOnGround()); c.age = e.age; c.hurtTime = e.hurtTime; c.setAttacking(e.isAttacking()); c.setInvisible(e.isInvisible());
		c.attackAge = Math.max(e.attackAge, e.skillAge); if (c.lost() != e.lost()) c.lose(e.lost());
		c.deathTime = e.deathTime == 0 ? 0 : e.kind.boss ? Math.max(1, (int) scene(e, 0)) : e.deathTime;
		c.clip = e.skillAge <= e.attackAge || e.clientSkill == null ? 1 : switch (e.clientSkill) { case SLAM, LEAP, RAIN, NOVA -> 2; case CHARGE -> 4; default -> 3; }; // the order in tools/kin20.py: hit, slam, cast, charge
	}
	/** Tick of the death scene: it is drawn with the fall at 60, the server shakes the ground when it likes. */
	private static float scene(SpiderMob e, float delta) {
		float t = e.deathTime + delta, hit = dev.center.arachnophobia.Exit.of(e.kind).hit(); return t < hit ? t / hit * 60 : 60 + (t - hit) * 1.45f;
	}

	@Override
	public void render(CritterRenderer.State s, MatrixStack m, VertexConsumerProvider v, int light) {
		if (s.species == null) return;
		if (kind.boss) { int block = Math.max(light >> 4 & 15, kind.tier == Kind.Tier.COLOSSAL ? 12 : kind.tier == Kind.Tier.BOSS ? 8 : 5); light = light & ~0xF0 | block << 4; } // a boss lost in the dark is only a shadow
		inner.render(s, m, v, light);
	}
}
