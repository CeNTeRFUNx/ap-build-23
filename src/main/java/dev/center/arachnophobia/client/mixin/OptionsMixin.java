package dev.center.arachnophobia.client.mixin;

import dev.center.arachnophobia.client.Heavens;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameOptions.class)
abstract class OptionsMixin {
	/** Two kinds of clouds in one sky are one too many. */
	@Inject(method = "getCloudRenderModeValue", at = @At("RETURN"), cancellable = true)
	private void arachnophobia$ownClouds(CallbackInfoReturnable<CloudRenderMode> cir) { if (Heavens.active()) cir.setReturnValue(CloudRenderMode.OFF); }
}
