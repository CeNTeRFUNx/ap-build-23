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
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.Box;

/** A lord of the lairs in the coat of a box spider: a double walks where he walks, and the ordinary renderer draws the double. */
public class PixelBoss extends EntityRenderer<SpiderMob, CritterRenderer.State> {
	private final CritterRenderer inner;
	private final Critter.Species coat;
	private final float scale;
	private final Map<SpiderMob, Critter> doubles = new WeakHashMap<>();

	public PixelBoss(EntityRendererFactory.Context context, Kind kind) {
		super(context);
		coat = kind.coat(); inner = new CritterRenderer(context, coat); scale = kind.width / coat.width * 1.15f; shadowRadius = kind.width * .5f;
	}

	@Override public CritterRenderer.State createRenderState() { return new CritterRenderer.State(); } // the parent asks for one before the inner renderer exists
	@Override protected Box getBoundingBox(SpiderMob e) { return e.getBoundingBox().expand(e.kind.width * .7); }

	@Override
	public void updateRenderState(SpiderMob e, CritterRenderer.State s, float delta) {
		Critter c = doubles.get(e);
		if (c == null || c.getWorld() != e.getWorld()) { c = Arachnophobia.CRITTERS.get(coat).create(e.getWorld(), net.minecraft.entity.SpawnReason.LOAD); if (c == null) return; c.setId(e.getId()); doubles.put(e, c); }
		follow(e, c);
		inner.updateRenderState(c, s, delta);
	}

	private static void follow(MobEntity e, Critter c) {
		SpiderMob m = (SpiderMob) e;
		c.setPosition(e.getPos()); c.prevX = e.prevX; c.prevY = e.prevY; c.prevZ = e.prevZ; c.lastRenderX = e.lastRenderX; c.lastRenderY = e.lastRenderY; c.lastRenderZ = e.lastRenderZ;
		c.setYaw(e.getYaw()); c.prevYaw = e.prevYaw; c.setPitch(e.getPitch()); c.prevPitch = e.prevPitch; c.bodyYaw = e.bodyYaw; c.prevBodyYaw = e.prevBodyYaw; c.headYaw = e.headYaw; c.prevHeadYaw = e.prevHeadYaw;
		c.setVelocity(e.getVelocity()); c.setOnGround(e.isOnGround()); c.age = e.age; c.hurtTime = e.hurtTime; c.setAttacking(e.isAttacking()); c.setInvisible(e.isInvisible());
		c.deathTime = Math.max(0, e.deathTime - 24); c.attackAge = Math.max(m.attackAge, m.skillAge); // he stands for a second, then falls apart
	}

	@Override
	public void render(CritterRenderer.State s, MatrixStack m, VertexConsumerProvider v, int light) {
		if (s.species == null) return;
		m.push(); m.scale(scale, scale, scale); inner.render(s, m, v, light); m.pop();
	}
}
