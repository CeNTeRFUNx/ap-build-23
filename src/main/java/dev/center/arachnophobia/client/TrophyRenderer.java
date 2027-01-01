package dev.center.arachnophobia.client;

import dev.center.arachnophobia.SpiderMob;
import dev.center.arachnophobia.Trophy;
import dev.center.arachnophobia.Ware;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.util.math.RotationAxis;

/** A head on a shield. */
public class TrophyRenderer implements BlockEntityRenderer<Trophy.Entity> {
	public TrophyRenderer(BlockEntityRendererFactory.Context c) { }

	private static Entity who(Trophy.Entity e) {
		if (e.shown instanceof Entity q && q.getWorld() == e.getWorld()) return q; EntityType<?> t = Trophy.who(e.id); if (t == null) return null; Entity made = t.create(e.getWorld(), SpawnReason.LOAD);
		if (made instanceof LivingEntity l) { l.bodyYaw = l.prevBodyYaw = l.headYaw = l.prevHeadYaw = 0; l.setYaw(0); l.prevYaw = 0; l.setOnGround(true); } e.shown = made; return made;
	}
	@Override
	public void render(Trophy.Entity e, float delta, MatrixStack m, VertexConsumerProvider v, int light, int overlay) {
		if (e.getWorld() == null) return; Entity a = who(e); if (a == null) return; var d = MinecraftClient.getInstance().getEntityRenderDispatcher(); int lit = WorldRenderer.getLightmapCoordinates(e.getWorld(), e.getPos());
		m.push(); m.translate(.5, .5, .5); m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180 - e.getCachedState().get(Ware.FACING).getPositiveHorizontalDegrees())); // out of the wall is -z now
		Object r = d.getRenderer(a); CritterRenderer head = r instanceof CritterRenderer q ? q : r instanceof PixelBoss q ? q.inner() : null; if (head != null) { m.translate(0, .08, .40); head.bust(m, v, lit, OverlayTexture.DEFAULT_UV, a instanceof SpiderMob ? 1.7f : 1.4f); } // the great lords look down from higher
		m.pop();
	}
	@Override public boolean rendersOutsideBoundingBox(Trophy.Entity e) { return true; }
	@Override public int getRenderDistance() { return 48; }
}
