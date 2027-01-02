package dev.center.arachnophobia.client;

import dev.center.arachnophobia.Arachnophobia;
import dev.center.arachnophobia.Content;
import dev.center.arachnophobia.Net;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.FlyingItemEntityRenderer;

public class ArachnophobiaClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		Arachnophobia.TYPES.forEach((kind, type) -> EntityRendererRegistry.register(type, context -> new PixelBoss(context, kind)));
		Arachnophobia.CRITTERS.forEach((species, type) -> EntityRendererRegistry.register(type, context -> new CritterRenderer(context, species)));
		EntityRendererRegistry.register(net.minecraft.entity.EntityType.ENDER_DRAGON, DragonGuise::new);
		EntityRendererRegistry.register(dev.center.arachnophobia.Couch.SEAT, net.minecraft.client.render.entity.EmptyEntityRenderer::new);
		EntityRendererRegistry.register(Arachnophobia.WEB_SHOT, context -> new FlyingItemEntityRenderer<>(context, 1.3f, true));
		Gear.register(); Heavy.register(); Footwork.register(); Handy.register(); Cuddle.register(); Finery.register(); Heavens.register(); MotherSight.register(); ArachnoMenu.inGame(); Bench.register(); Yard.register();
		net.fabricmc.fabric.api.event.player.AttackEntityCallback.EVENT.register((p, w, hand, t, hit) -> { if (w.isClient) Shape.swing(t); return net.minecraft.util.ActionResult.PASS; });
		net.fabricmc.loader.api.FabricLoader.getInstance().getModContainer(Arachnophobia.ID).ifPresent(c -> net.fabricmc.fabric.api.resource.ResourceManagerHelper.registerBuiltinResourcePack(Arachnophobia.id("modern_blocks"), c, net.minecraft.text.Text.translatable("pack.arachnophobia_nightmare.modern_blocks"), net.fabricmc.fabric.api.resource.ResourcePackActivationType.NORMAL));
		BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutout(), net.minecraft.registry.Registries.BLOCK.get(Arachnophobia.id("snuffed_light")), Content.COCOON, Content.EGG_SAC, Content.ALTAR, Content.BONEWOOD_SAPLING, Content.GLOAMWOOD_SAPLING, Content.GLOOM_GRASS, Content.TALL_GLOOM_GRASS, Content.WEB_FERN, Content.THORN_BUSH, Content.BONE_STALK, Content.WIDOW_ROSE, Content.MOON_BELLS, Content.EMBER_BLOOM, Content.DIMPLECUP, Content.PLUMPHELM, Content.CRYSTAL_ROOTS, Content.GLOW_SPROUTS, Content.SILK_REED, Content.EMBER_VINE, Content.SILK_VINES);
		BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutoutMipped(), Content.BONEWOOD_LEAVES, Content.GLOAMWOOD_LEAVES);
		BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutout(), dev.center.arachnophobia.BiomeBlocks.CUTOUT.toArray(net.minecraft.block.Block[]::new));
		BlockRenderLayerMap.INSTANCE.putBlock(dev.center.arachnophobia.Materials.SEALED_CHEST, RenderLayer.getCutout());
		for (net.minecraft.block.Block b : net.minecraft.registry.Registries.BLOCK) if (b instanceof dev.center.arachnophobia.Ware.Chest) { BlockRenderLayerMap.INSTANCE.putBlock(b, RenderLayer.getCutout()); net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry.BLOCK.register((s, w, p, i) -> i == 0 && w != null && p != null && w.getBlockEntity(p) instanceof dev.center.arachnophobia.Ware.ChestEntity c ? c.dye : -1, b); }
		BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutoutMipped(), dev.center.arachnophobia.BiomeBlocks.LEAVES.toArray(net.minecraft.block.Block[]::new));
		BlockRenderLayerMap.INSTANCE.putBlock(dev.center.arachnophobia.BiomeBlocks.get("venom_slime"), RenderLayer.getTranslucent());
		BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutout(), dev.center.arachnophobia.Ware.ALL.values().toArray(new net.minecraft.block.Block[0])); BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutout(), dev.center.arachnophobia.Works.GREAT, dev.center.arachnophobia.Works.GRAND); dev.center.arachnophobia.Works.KILNS.values().forEach(b -> BlockRenderLayerMap.INSTANCE.putBlock(b, RenderLayer.getCutout()));
		net.minecraft.client.render.block.entity.BlockEntityRendererFactories.register(dev.center.arachnophobia.Ware.GEAR, GearRenderer::new); net.minecraft.client.render.block.entity.BlockEntityRendererFactories.register(dev.center.arachnophobia.Ware.CHEST, LidRenderer::new);
		net.minecraft.client.render.block.entity.BlockEntityRendererFactories.register(dev.center.arachnophobia.Stands.ENTITY, StandRenderer::new); BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutout(), dev.center.arachnophobia.Stands.MANNEQUIN, dev.center.arachnophobia.Stands.RACK, dev.center.arachnophobia.Stands.DOME);
		net.minecraft.client.render.block.entity.BlockEntityRendererFactories.register(dev.center.arachnophobia.Trophy.ENTITY, TrophyRenderer::new);
		BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutout(), dev.center.arachnophobia.Props.ALL.values().toArray(net.minecraft.block.Block[]::new));
		BlockRenderLayerMap.INSTANCE.putBlock(Content.PORTAL, RenderLayer.getTranslucent());

		ClientPlayNetworking.registerGlobalReceiver(Net.Omen.ID, (p, c) -> c.client().execute(() -> Atmosphere.omen = p.what())); ClientPlayNetworking.registerGlobalReceiver(Net.Tally.ID, (p, c) -> c.client().execute(() -> Guide.KILLS.putAll(p.kills())));
		ClientPlayNetworking.registerGlobalReceiver(Net.Works.ID, (p, c) -> c.client().execute(() -> c.client().setScreen(new FortScreen(p))));
		ClientPlayNetworking.registerGlobalReceiver(Net.Notes.ID, (p, c) -> c.client().execute(() -> c.client().setScreen(new NoticeScreen(p))));
		ClientPlayNetworking.registerGlobalReceiver(Net.Cine.ID, (p, c) -> c.client().execute(() -> Cinema.play(p.keys(), p.focus())));
		ClientPlayNetworking.registerGlobalReceiver(Net.Fear.ID, (p, c) -> c.client().execute(() -> { Atmosphere.sanity = p.sanity(); Atmosphere.threat = p.threat(); Audio.inLair = p.lair(); }));
		ClientPlayNetworking.registerGlobalReceiver(Net.Haunt.ID, (p, c) -> c.client().execute(() -> Audio.haunt(p.what())));
		ClientPlayNetworking.registerGlobalReceiver(Net.Tale.ID, (p, c) -> c.client().execute(() -> Pages.arrive(p.chapter(), p.why())));
		ClientPlayNetworking.registerGlobalReceiver(Net.Shake.ID, (p, c) -> c.client().execute(() -> {
			double d = c.player().getPos().distanceTo(new net.minecraft.util.math.Vec3d(p.x(), p.y(), p.z()));
			Cinema.bump((float) (p.power() * Math.max(0, 1 - d / 48)));
		}));
		ClientPlayNetworking.registerGlobalReceiver(Net.Stage.ID, (p, c) -> c.client().execute(() -> Stagecraft.play(p)));
		ClientPlayNetworking.registerGlobalReceiver(dev.center.arachnophobia.Fx.ID, (p, c) -> c.client().execute(() -> FxDraw.play(p)));
		WorldRenderEvents.AFTER_TRANSLUCENT.register(FxDraw::draw);
		WorldRenderEvents.AFTER_ENTITIES.register(Stagecraft::draw);
		WorldRenderEvents.AFTER_ENTITIES.register(Gibs::draw);
		ClientPlayConnectionEvents.DISCONNECT.register((h, c) -> { Cinema.stop(); FxDraw.stop(); Gibs.clear(); Cuddle.clear(); Audio.stop(); Pages.stop(); Atmosphere.sanity = 1; Atmosphere.threat = 0; });
		ClientTickEvents.END_CLIENT_TICK.register(c -> { Cinema.tick(); Atmosphere.tick(c); Stagecraft.tick(c); Audio.tick(c); Pages.tick(c); Gibs.tick(c); });
		EmberSky.register(); Panels.register(); Lore.register();
		WorldRenderEvents.START.register(c -> SpiderRenderer.newFrame());
	}
}
