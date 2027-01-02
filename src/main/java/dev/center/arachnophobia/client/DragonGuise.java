package dev.center.arachnophobia.client;

import dev.center.arachnophobia.Arachnophobia;
import dev.center.arachnophobia.Critter;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** 3.0: the dragon of the End flies as it always did, in a body of its own, half as large again. */
final class DragonGuise extends EntityRenderer<EnderDragonEntity, DragonGuise.State> {
	static final class State extends EntityRenderState { Critter body; float yaw, pitch, die, hurt; }
	private Critter body;
	DragonGuise(EntityRendererFactory.Context c) { super(c); shadowRadius = 4; }
	@Override public State createRenderState() { return new State(); }
	@Override public boolean shouldRender(EnderDragonEntity e, net.minecraft.client.render.Frustum f, double x, double y, double z) { return true; }
	@Override public void updateRenderState(EnderDragonEntity e, State s, float delta) {
		super.updateRenderState(e, s, delta); if (body == null || body.getWorld() != e.getWorld()) body = Arachnophobia.CRITTERS.get(Critter.Species.ENDDRAGON).create(e.getWorld(), SpawnReason.LOAD); if (body == null) return;
		float yaw = MathHelper.lerpAngleDegrees(delta, e.prevYaw, e.getYaw()) + 180; double up = e.getY() - e.prevY, go = Math.hypot(e.getX() - e.prevX, e.getZ() - e.prevZ); s.pitch = MathHelper.lerp(.08f, s.pitch, (float) MathHelper.clamp(Math.toDegrees(Math.atan2(up, Math.max(.05, go))), -35, 35)); s.yaw = yaw; s.die = e.ticksSinceDeath; s.hurt = e.hurtTime; s.body = body;
		body.age = e.age; body.setPosition(e.getPos()); body.prevX = body.getX(); body.prevY = body.getY(); body.prevZ = body.getZ(); body.bodyYaw = body.prevBodyYaw = body.headYaw = body.prevHeadYaw = 0; body.setYaw(0); body.prevYaw = 0; body.setOnGround(false); body.hurtTime = e.hurtTime;
	}
	@Override public void render(State s, MatrixStack m, VertexConsumerProvider v, int light) {
		if (s.body == null) return; m.push(); m.translate(0, -2, 0); m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-s.yaw)); m.translate(0, 4, 0); m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-s.pitch + 24)); m.translate(0, -4, 0); float k = 1.5f * (s.die > 0 ? 1 + s.die * .0015f : 1); m.scale(k, k, k); if (s.die > 0) m.translate(Math.sin(s.die * 1.7) * .1, 0, Math.cos(s.die * 1.3) * .1);
		MinecraftClient.getInstance().getEntityRenderDispatcher().render(s.body, 0, 0, 0, 1, m, v, light); m.pop(); super.render(s, m, v, light);
	}
}
