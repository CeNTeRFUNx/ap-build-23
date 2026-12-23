package dev.center.arachnophobia.client;

import dev.center.arachnophobia.Stands;
import dev.center.arachnophobia.Ware;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ModelTransformationMode;
import net.minecraft.util.math.EulerAngle;
import net.minecraft.util.math.RotationAxis;

/** What stands on a stand: a suit nobody wears, one weapon, or somebody small under glass. */
public class StandRenderer implements BlockEntityRenderer<Stands.Entity> {
	private record Shown(int stamp, Entity who) { }
	private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND};
	public StandRenderer(BlockEntityRendererFactory.Context c) { }

	private static Entity who(Stands.Entity e) {
		if (e.shown instanceof Shown s && s.stamp == e.stamp) return s.who;
		Entity made = null;
		if (e.mode() == Stands.Mode.MANNEQUIN) {
			ArmorStandEntity a = new ArmorStandEntity(e.getWorld(), 0, 0, 0); a.setInvisible(true); a.setRightArmRotation(new EulerAngle(-24, 0, 12)); a.setLeftArmRotation(new EulerAngle(-8, 0, -12)); a.setLeftLegRotation(new EulerAngle(0, 0, 0)); a.setRightLegRotation(new EulerAngle(0, 0, 0));
			boolean any = false; for (int i = 0; i < 5; i++) { a.equipStack(SLOTS[i], e.held.get(i)); any |= !e.held.get(i).isEmpty(); } made = any ? a : null;
		} else if (e.mode() == Stands.Mode.DOME) { EntityType<?> t = Stands.who(e.held.get(4)); made = t == null ? null : t.create(e.getWorld(), SpawnReason.LOAD); }
		if (made instanceof LivingEntity l) { l.bodyYaw = l.prevBodyYaw = l.headYaw = l.prevHeadYaw = 0; l.setYaw(0); l.prevYaw = 0; l.setOnGround(true); }
		e.shown = new Shown(e.stamp, made); return made;
	}

	@Override
	public void render(Stands.Entity e, float delta, MatrixStack m, VertexConsumerProvider v, int light, int overlay) {
		if (e.getWorld() == null) return; MinecraftClient mc = MinecraftClient.getInstance(); float turn = 180 - e.getCachedState().get(Ware.FACING).getPositiveHorizontalDegrees();
		int lit = WorldRenderer.getLightmapCoordinates(e.getWorld(), e.getPos().up()); if (lit == 0) lit = light;
		m.push(); m.translate(.5, 0, .5); m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(turn));
		switch (e.mode()) {
			case RACK -> { ItemStack k = e.held.get(4); if (!k.isEmpty()) { m.translate(0, .72, 0); m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(90)); m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90)); m.scale(.8f, .8f, .8f); mc.getItemRenderer().renderItem(k, ModelTransformationMode.NONE, lit, overlay, m, v, e.getWorld(), 0); } }
			case MANNEQUIN -> { Entity a = who(e); if (a != null) { m.translate(0, .125, 0); m.scale(.94f, .94f, .94f); m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180)); mc.getEntityRenderDispatcher().render(a, 0, 0, 0, 0, m, v, lit); } }
			case DOME -> { Entity a = who(e); if (a != null) { float k = Math.min(.62f / Math.max(.4f, a.getWidth()), .6f / Math.max(.4f, a.getHeight())); m.translate(0, .2, 0); if (a instanceof dev.center.arachnophobia.Critter c && c.species.flies) k *= .62f; m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180 + (float) ((e.getWorld().getTime() + delta) * .4 % 360))); m.scale(k, k, k); var d = mc.getEntityRenderDispatcher(); d.setRenderShadows(false); d.render(a, 0, 0, 0, 0, m, v, lit); d.setRenderShadows(true); } }
		}
		m.pop();
	}
	@Override public boolean rendersOutsideBoundingBox(Stands.Entity e) { return true; }
	@Override public int getRenderDistance() { return 48; }
}
