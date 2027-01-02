package dev.center.arachnophobia.client.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Deep under the land there is no sky at the end of a cave. */
@Mixin(WorldRenderer.class)
abstract class SkyMixin {
	@Unique private static boolean arachnophobia$buried() { MinecraftClient c = MinecraftClient.getInstance(); return c.world != null && c.world.getBottomY() == -256 && c.gameRenderer.getCamera().getPos().y < -56; }
	@Inject(method = "renderSky", at = @At("HEAD"), cancellable = true) private void arachnophobia$sky(CallbackInfo ci) { if (arachnophobia$buried()) ci.cancel(); }
	@Inject(method = "renderClouds", at = @At("HEAD"), cancellable = true) private void arachnophobia$clouds(CallbackInfo ci) { if (arachnophobia$buried()) ci.cancel(); }
}
