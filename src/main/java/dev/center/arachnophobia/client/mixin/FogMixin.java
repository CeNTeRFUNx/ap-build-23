package dev.center.arachnophobia.client.mixin;

import dev.center.arachnophobia.client.Atmosphere;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Fog;
import net.minecraft.client.world.ClientWorld;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Changes only the returned value, so Sodium, Iris and client fog modules keep working. */
@Mixin(BackgroundRenderer.class)
abstract class FogMixin {
	@Inject(method = "getFogColor", at = @At("RETURN"), cancellable = true)
	private static void arachnophobia$color(Camera camera, float delta, ClientWorld world, int view, float sky, CallbackInfoReturnable<Vector4f> cir) { cir.setReturnValue(Atmosphere.color(camera, cir.getReturnValue())); }
	@Inject(method = "applyFog", at = @At("RETURN"), cancellable = true)
	private static void arachnophobia$fog(Camera camera, BackgroundRenderer.FogType type, Vector4f color, float view, boolean thick, float delta, CallbackInfoReturnable<Fog> cir) { cir.setReturnValue(Atmosphere.fog(camera, cir.getReturnValue())); }
}
