package dev.center.arachnophobia.client;

import dev.center.arachnophobia.Ware;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;

/** The lid of an open chest. Its model lies with the hinge in the middle of the block. A closed chest is one piece and costs nothing here. */
public class LidRenderer implements BlockEntityRenderer<Ware.ChestEntity> {
	public LidRenderer(BlockEntityRendererFactory.Context c) { }
	@Override public void render(Ware.ChestEntity e, float delta, MatrixStack m, VertexConsumerProvider v, int light, int overlay) {
		BlockState s = e.getCachedState(); if (e.getWorld() == null || !(s.getBlock() instanceof Ware.Chest) || !s.get(Ware.Chest.OPEN)) return;
		m.push(); m.translate(.5, 0, .5); m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180 - s.get(Ware.FACING).getPositiveHorizontalDegrees())); m.translate(0, Ware.HINGE_Y, Ware.HINGE_Z); m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(e.lid(delta) * 74)); m.translate(-.5, -.5, -.5);
		BlockState d = s.with(Ware.Chest.LID, true).with(Ware.FACING, Direction.NORTH); var all = MinecraftClient.getInstance().getBlockRenderManager(); int c = e.dye < 0 ? 0xFFFFFF : e.dye;
		all.getModelRenderer().render(m.peek(), v.getBuffer(net.minecraft.client.render.RenderLayers.getEntityBlockLayer(d)), d, all.getModel(d), (c >> 16 & 255) / 255f, (c >> 8 & 255) / 255f, (c & 255) / 255f, light, overlay); m.pop();
	}
}
