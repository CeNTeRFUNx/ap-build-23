package dev.center.arachnophobia.mixin;

import dev.center.arachnophobia.Content;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The royal set climbs walls the way its previous owner did. */
@Mixin(LivingEntity.class)
abstract class LivingEntityMixin {
	@Inject(method = "isClimbing", at = @At("RETURN"), cancellable = true)
	private void arachnophobia$climb(CallbackInfoReturnable<Boolean> cir) {
		if (!cir.getReturnValueZ() && (Object) this instanceof PlayerEntity p && p.horizontalCollision && !p.isSpectator() && !p.getAbilities().flying && (Content.wears(p, Content.ROYAL_SET) || Content.wears(p, Content.SETS.get("scolo")) || dev.center.arachnophobia.Gift.step(p, dev.center.arachnophobia.Gift.SPIDER) > 0 || dev.center.arachnophobia.Brews.SILK_STEP.on(p) || dev.center.arachnophobia.Jewels.has(p, dev.center.arachnophobia.Jewels.Jewel.SCOLO_LEGS))) cir.setReturnValue(true);
	}

	/** Whoever is in armour lands softer: three hundredths for every point of it, at most seven tenths. */
	@Inject(method = "computeFallDamage", at = @At("RETURN"), cancellable = true)
	private void arachnophobia$land(float distance, float multiplier, CallbackInfoReturnable<Integer> cir) { if ((Object) this instanceof PlayerEntity p && cir.getReturnValueI() > 0) cir.setReturnValue(Math.max(0, Math.round(cir.getReturnValueI() * (1 - Math.min(.7f, p.getArmor() * .03f))) - (p.getArmor() > 0 ? 1 : 0))); }

	/** A cloak of leaves: seen from half as far. */
	@Inject(method = "getAttackDistanceScalingFactor", at = @At("RETURN"), cancellable = true)
	private void arachnophobia$leaves(net.minecraft.entity.Entity by, CallbackInfoReturnable<Double> cir) { if (dev.center.arachnophobia.Brews.HUSH.on((LivingEntity) (Object) this)) cir.setReturnValue(cir.getReturnValueD() * .4); if (dev.center.arachnophobia.Jewels.soft((LivingEntity) (Object) this)) cir.setReturnValue(cir.getReturnValueD() * .5); }
}
