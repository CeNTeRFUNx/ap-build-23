package dev.center.arachnophobia.mixin;

import net.minecraft.entity.attribute.ClampedEntityAttribute;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The game stops counting armour at 30: these suits go beyond. */
@Mixin(ClampedEntityAttribute.class)
abstract class ClampMixin {
	@Shadow @Final @Mutable private double maxValue;
	@Inject(method = "<init>", at = @At("TAIL"))
	private void arachnophobia$more(String key, double fallback, double min, double max, CallbackInfo ci) { if (key.equals("attribute.name.armor") || key.equals("attribute.name.armor_toughness")) maxValue = Math.max(max, 100); if (key.equals("attribute.name.max_health")) maxValue = Math.max(max, 4096); /* the last lords have more than a thousand */ }
}
