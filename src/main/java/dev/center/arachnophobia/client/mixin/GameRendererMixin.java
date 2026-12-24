package dev.center.arachnophobia.client.mixin;

import dev.center.arachnophobia.client.Cinema;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
abstract class GameRendererMixin {
	@Inject(method = "updateCrosshairTarget", at = @At("TAIL"))
	private void arachnophobia$aim(float delta, CallbackInfo ci) { dev.center.arachnophobia.client.Shape.pick(delta); }

	@Inject(method = "renderHand", at = @At("HEAD"), cancellable = true)
	private void arachnophobia$noHand(Camera camera, float delta, Matrix4f matrix, CallbackInfo ci) { if (Cinema.active()) ci.cancel(); }

	@Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
	private void arachnophobia$lens(Camera camera, float delta, boolean changing, org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Float> cir) { if (changing && Cinema.active()) cir.setReturnValue(Cinema.fov); }
}
