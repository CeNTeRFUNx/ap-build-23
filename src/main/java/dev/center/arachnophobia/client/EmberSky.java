package dev.center.arachnophobia.client;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.center.arachnophobia.Arachnophobia;
import net.fabricmc.fabric.api.client.rendering.v1.DimensionRenderingRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.DimensionEffects;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

/** A sky of banked embers over the Smouldering Wilds: two painted domes turning against each other, no shader, next to nothing for the video card. */
final class EmberSky {
	private EmberSky() { }
	private static final Identifier SKY = Arachnophobia.id("textures/environment/ember_sky.png"), SMOKE = Arachnophobia.id("textures/environment/ember_smoke.png"), GRASS = Arachnophobia.id("textures/environment/grass_sky.png"), MOTES = Arachnophobia.id("textures/environment/grass_motes.png");

	static void register() {
		for (String far : new String[] {"cinder_wilds", "undergrowth"}) DimensionRenderingRegistry.registerDimensionEffects(Arachnophobia.id(far), new DimensionEffects(Float.NaN, true, DimensionEffects.SkyType.NONE, false, false) {
			@Override public Vec3d adjustFogColor(Vec3d color, float sunHeight) { return color; }
			@Override public boolean useThickFog(int x, int z) { return false; }
		});
		WorldRenderEvents.BEFORE_ENTITIES.register(x -> { if (x.world().getRegistryKey() == Arachnophobia.CINDER_WILDS) draw(x, SKY, SMOKE); else if (x.world().getRegistryKey() == Arachnophobia.UNDERGROWTH) draw(x, GRASS, MOTES); }); // after the solid ground: what the hills cover is never painted
	}

	private static void draw(WorldRenderContext x, Identifier far, Identifier near) {
		double t = Cinema.now();
		float reach = x.gameRenderer().getViewDistance() * 1.7f;
		RenderSystem.enableBlend(); RenderSystem.defaultBlendFunc(); RenderSystem.depthMask(false); RenderSystem.enableDepthTest(); RenderSystem.disableCull();
		RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
		float breath = .90f + .10f * (float) Math.sin(t * .021) * (float) Math.sin(t * .008);
		if (far == SKY && Config.I.sky && Config.I.clouds > 0) { net.minecraft.client.render.Fog f = RenderSystem.getShaderFog(); if (Heavens.alive(t, 0, 1, f.red(), f.green(), f.blue(), 1, 0, 0, reach)) { RenderSystem.defaultBlendFunc(); haze(reach * .96f); RenderSystem.enableCull(); RenderSystem.depthMask(true); RenderSystem.disableBlend(); return; } }
		dome(far, far == GRASS ? .004 * Math.sin(t * .012) : t * .000006, breath, reach); dome(near, -t * (far == GRASS ? .00012 : .000030), 1, reach * .98f); haze(reach * .96f);
		RenderSystem.enableCull(); RenderSystem.depthMask(true); RenderSystem.disableBlend();
	}

	/** The colour of the fog climbs a little way up the sky, so that far hills melt into it instead of standing before a painted wall. */
	private static void haze(float r) {
		net.minecraft.client.render.Fog f = RenderSystem.getShaderFog(); int rgb = (int) (255 * Math.min(1, f.red())) << 16 | (int) (255 * Math.min(1, f.green())) << 8 | (int) (255 * Math.min(1, f.blue()));
		RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR); BufferBuilder b = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
		double[] el = {24, 12, 5, 0, -8, -90}; int[] a = {0, 50, 130, 205, 250, 255}; int n = 32;
		for (int j = 0; j < el.length - 1; j++) for (int i = 0; i < n; i++) for (int k = 0; k < 4; k++) { double az = (i + (k == 1 || k == 2 ? 1 : 0)) * 2 * Math.PI / n, e = Math.toRadians(el[j + (k > 1 ? 1 : 0)]); b.vertex((float) (Math.cos(e) * Math.cos(az) * r), (float) (Math.sin(e) * r), (float) (Math.cos(e) * Math.sin(az) * r)).color(a[j + (k > 1 ? 1 : 0)] << 24 | rgb); }
		BufferRenderer.drawWithGlobalProgram(b.end());
	}

	private static void dome(Identifier tex, double turn, float bright, float r) {
		RenderSystem.setShaderTexture(0, tex);
		BufferBuilder b = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
		int n = 32, m = 16, c = (int) (255 * bright), color = 0xFF000000 | c << 16 | c << 8 | c;
		double spin = turn * 2 * Math.PI;
		for (int j = 0; j < m; j++) for (int i = 0; i < n; i++) for (int k = 0; k < 4; k++) {
			int a = i + (k == 1 || k == 2 ? 1 : 0), e = j + (k > 1 ? 1 : 0);
			double u = a / (double) n, v = e / (double) m, el = Math.toRadians(90 - v * 115), az = u * 2 * Math.PI + spin;
			b.vertex((float) (Math.cos(el) * Math.cos(az) * r), (float) (Math.sin(el) * r), (float) (Math.cos(el) * Math.sin(az) * r)).texture((float) u, (float) v).color(color);
		}
		for (int i = 0; i < n; i++) for (int k = 0; k < 4; k++) { // what lies under the horizon
			int a = i + (k == 1 || k == 2 ? 1 : 0); double u = a / (double) n, el = Math.toRadians(k > 1 ? -90 : -25), az = u * 2 * Math.PI + spin;
			b.vertex((float) (Math.cos(el) * Math.cos(az) * r), (float) (Math.sin(el) * r), (float) (Math.cos(el) * Math.sin(az) * r)).texture((float) u, .998f).color(color);
		}
		BufferRenderer.drawWithGlobalProgram(b.end());
	}
}
