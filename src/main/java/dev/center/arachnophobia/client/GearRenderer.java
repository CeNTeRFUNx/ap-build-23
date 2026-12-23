package dev.center.arachnophobia.client;

import dev.center.arachnophobia.Ware;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;

/** Draws the part of a machine that moves: the blade, the saw, the falling stone. */
public class GearRenderer implements BlockEntityRenderer<Ware.GearEntity> {
	public GearRenderer(BlockEntityRendererFactory.Context c) { }

	@Override
	public void render(Ware.GearEntity g, float delta, MatrixStack m, VertexConsumerProvider v, int light, int overlay) {
		if (g.getWorld() == null || !(g.getCachedState().getBlock() instanceof Ware.Gear b)) return;
		double t = g.getWorld().getTime() + delta; Direction d = g.getCachedState().get(Ware.FACING); BlockState part = g.getCachedState().with(Ware.Gear.PART, true).with(Ware.FACING, Direction.NORTH);
		BlockPos p = g.getPos(); m.push(); m.translate(.5, .5, .5); m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180 - d.getPositiveHorizontalDegrees()));
		switch (b.turn) {
			case PENDULUM -> {
				double l = g.length(), a = g.angle(t); m.translate(0, .3, 0); m.multiply(RotationAxis.POSITIVE_Z.rotation((float) a));
				for (double y = 0; y < l - .4; y += 1) { m.push(); m.translate(-.5, -y - 1, -.5); draw(Blocks.CHAIN.getDefaultState(), m, v, light(g, p.down((int) y + 1)), overlay); m.pop(); }
				m.translate(-.5, -l - .5, -.5); draw(part, m, v, light(g, p.down((int) Math.max(1, l - .5))), overlay);
			}
			case SAW -> { double s = g.slide(t); m.translate(0, .62, -s); m.multiply(RotationAxis.POSITIVE_X.rotation((float) (-t * .9))); m.translate(-.5, -.5, -.5); draw(part, m, v, light(g, p.up()), overlay); }
			case CRUSHER -> {
				double y = g.drop(t); m.translate(-.5, -1.5 - y, -.5); draw(part, m, v, light(g, p.down(1 + (int) Math.round(y))), overlay);
				for (double q = 0; q < y; q += 1) { m.translate(0, 1, 0); draw(Blocks.CHAIN.getDefaultState(), m, v, light(g, p.down()), overlay); }
			}
			default -> { }
		}
		m.pop();
	}
	private static int light(Ware.GearEntity g, BlockPos p) { return WorldRenderer.getLightmapCoordinates(g.getWorld(), p); }
	private static void draw(BlockState s, MatrixStack m, VertexConsumerProvider v, int light, int overlay) { MinecraftClient.getInstance().getBlockRenderManager().renderBlockAsEntity(s, m, v, light, overlay); }
	@Override public boolean rendersOutsideBoundingBox(Ware.GearEntity g) { return true; }
	@Override public int getRenderDistance() { return 64; }
}
