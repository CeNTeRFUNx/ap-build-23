package dev.center.arachnophobia.mixin;

import dev.center.arachnophobia.Angling;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A big fish does not come out at the first pull. */
@Mixin(FishingBobberEntity.class)
abstract class BobberMixin {
	@Shadow private int hookCountdown;
	@Inject(method = "use", at = @At("HEAD"), cancellable = true)
	private void arachnophobia$fight(ItemStack rod, CallbackInfoReturnable<Integer> cir) { if (Angling.pull((FishingBobberEntity) (Object) this, hookCountdown)) cir.setReturnValue(0); }
	@Inject(method = "tick", at = @At("TAIL"))
	private void arachnophobia$tug(CallbackInfo ci) { Angling.tick((FishingBobberEntity) (Object) this); }
}
