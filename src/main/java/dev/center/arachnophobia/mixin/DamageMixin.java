package dev.center.arachnophobia.mixin;

import net.minecraft.entity.DamageUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Every point of armour above twenty takes its share of what is left. */
@Mixin(DamageUtil.class)
abstract class DamageMixin {
	@Inject(method = "getDamageLeft", at = @At("RETURN"), cancellable = true)
	private static void arachnophobia$beyond(LivingEntity who, float amount, DamageSource source, float armor, float toughness, CallbackInfoReturnable<Float> cir) { if (armor > 20) cir.setReturnValue(cir.getReturnValueF() / (1 + (armor - 20) * .017f)); }
}
