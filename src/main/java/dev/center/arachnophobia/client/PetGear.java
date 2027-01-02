package dev.center.arachnophobia.client;

import dev.center.arachnophobia.Arachnophobia;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

/** Collar, armour and war tower of a beast of one's own, cut to the measure of its own body: a kitten, a cat and an elephant wear the same thing in their own size. */
final class PetGear extends FeatureRenderer<CritterRenderer.State, CritterRenderer.Model> {
	private static final ModelPart PLATE, NECK, TOWER;
	static {
		ModelData d = new ModelData(); d.getRoot().addChild("plate", ModelPartBuilder.create().uv(0, 0).cuboid(-8, -8, -8, 16, 16, 16), ModelTransform.NONE); PLATE = TexturedModelData.of(d, 64, 32).createModel().getChild("plate");
		d = new ModelData(); var n = d.getRoot().addChild("n", ModelPartBuilder.create().uv(0, 0).cuboid(-8, -8, -1, 16, 16, 2), ModelTransform.NONE); n.addChild("bell", ModelPartBuilder.create().uv(36, 0).cuboid(-1.5f, 7, -2.4f, 3, 3, 3), ModelTransform.NONE); NECK = TexturedModelData.of(d, 64, 32).createModel().getChild("n");
		d = new ModelData(); d.getRoot().addChild("t", ModelPartBuilder.create().uv(0, 0).cuboid(-12, -2, -12, 24, 2, 24).uv(0, 26).cuboid(-12, -12, -12, 24, 10, 2).uv(0, 26).cuboid(-12, -12, 10, 24, 10, 2).uv(0, 38).cuboid(-12, -12, -10, 2, 10, 20).uv(0, 38).cuboid(10, -12, -10, 2, 10, 20)
				.uv(52, 26).cuboid(-12, -32, -12, 2, 20, 2).uv(52, 26).cuboid(10, -32, -12, 2, 20, 2).uv(52, 26).cuboid(-12, -32, 10, 2, 20, 2).uv(52, 26).cuboid(10, -32, 10, 2, 20, 2).uv(0, 68).cuboid(-14, -34, -14, 28, 2, 28).uv(0, 98).cuboid(-9, -38, -9, 18, 4, 18).uv(60, 38).cuboid(-15, -1, -5, 3, 18, 10).uv(60, 38).cuboid(12, -1, -5, 3, 18, 10), ModelTransform.NONE); TOWER = TexturedModelData.of(d, 128, 128).createModel().getChild("t");
	}
	private static Identifier tex(String n) { return Arachnophobia.id("textures/entity/fauna/" + n + ".png"); }
	private static final Identifier COLLAR = tex("collar"), HOWDAH = tex("howdah");
	PetGear(FeatureRendererContext<CritterRenderer.State, CritterRenderer.Model> c) { super(c); }

	@Override public void render(MatrixStack m, VertexConsumerProvider v, int light, CritterRenderer.State s, float yaw, float pitch) {
		if (s.invisible || s.pet.isEmpty()) return; String plate = s.pet.getString("Plate"); boolean collar = s.pet.contains("Collar"), tower = s.pet.getBoolean("Howdah"); int bag = s.pet.getInt("Bag"); if (plate.isEmpty() && !collar && !tower && bag == 0) return;
		CritterRenderer.Model q = getContextModel(); ModelPart body = q.parts.get("body"); float[] t = q.trunk; if (body == null || t == null) return; float w = t[3] - t[0], h = t[4] - t[1], l = t[5] - t[2], x = (t[0] + t[3]) / 32, y = (t[1] + t[4]) / 32, z = (t[2] + t[5]) / 32;
		m.push(); q.getRootPart().rotate(m); body.rotate(m);
		if (!plate.isEmpty()) { m.push(); m.translate(x, y - h * .03f / 16, z + l * .02f / 16); m.scale((w + w * .10f + .5f) / 16, (h * 1.06f + .5f) / 16, (l * .86f) / 16); PLATE.render(m, v.getBuffer(RenderLayer.getEntityCutoutNoCull(tex("pet_" + plate.toLowerCase(java.util.Locale.ROOT)))), light, OverlayTexture.DEFAULT_UV); m.pop(); }
		if (collar) { m.push(); m.translate(x, y - h * .02f / 16, (t[2] + l * .07f) / 16); m.scale((w * 1.07f + .5f) / 16, (h * 1.04f + .5f) / 16, Math.max(.5f, l * .05f)); NECK.render(m, v.getBuffer(RenderLayer.getEntityCutoutNoCull(COLLAR)), light, OverlayTexture.DEFAULT_UV, 0xFF000000 | s.pet.getInt("Collar")); m.pop(); }
		if (bag > 0) { m.push(); float k = Math.max(.34f, Math.min(1.5f, w / 13f)); m.translate(x, (t[1] + h * .10f) / 16, z + l * .12f / 16); m.scale(k, -k, -k); m.translate(-.5f, 0, -.5f); net.minecraft.client.MinecraftClient.getInstance().getBlockRenderManager().renderBlockAsEntity(dev.center.arachnophobia.Satchel.LYING.getDefaultState().with(dev.center.arachnophobia.Satchel.Lying.SIZE, Math.min(5, bag - 1)), m, v, light, OverlayTexture.DEFAULT_UV); m.pop(); }
		if (tower) { m.push(); float k = Math.max(.6f, w / 22f); m.translate(x, t[1] / 16, z + .1f); m.scale(k, k, k); TOWER.render(m, v.getBuffer(RenderLayer.getEntityCutoutNoCull(HOWDAH)), light, OverlayTexture.DEFAULT_UV); m.pop(); }
		m.pop();
	}
}
