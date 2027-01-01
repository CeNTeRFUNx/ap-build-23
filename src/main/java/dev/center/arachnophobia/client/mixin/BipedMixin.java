package dev.center.arachnophobia.client.mixin;

import dev.center.arachnophobia.client.Heavy;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BipedEntityModel.class)
abstract class BipedMixin {
	@Inject(method = "setAngles(Lnet/minecraft/client/render/entity/state/BipedEntityRenderState;)V", at = @At("TAIL"))
	private void arachnophobia$heavy(BipedEntityRenderState state, CallbackInfo ci) { dev.center.arachnophobia.client.Saddle.pose((BipedEntityModel<?>) (Object) this, state); Heavy.pose((BipedEntityModel<?>) (Object) this, state); dev.center.arachnophobia.client.Cuddle.pose((BipedEntityModel<?>) (Object) this, state); dev.center.arachnophobia.client.Footwork.pose((BipedEntityModel<?>) (Object) this, state); }
}
