package dev.center.arachnophobia.client.mixin;

import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The game's own beasts are no longer all alike: each has a coat of its own shade, always the same one. */
@Mixin(LivingEntityRenderer.class)
abstract class CoatMixin {
	@Unique private static final Map<LivingEntityRenderState, Integer> COAT = new WeakHashMap<>();
	@Unique private static final int[] FUR = {-1, -1, -1, 0xFFD2AC86, 0xFF8E8A90, 0xFFFFE6C2, 0xFFBDBCC6, 0xFFE0A684, 0xFF6E6268}, DEAD = {-1, -1, -1, 0xFFC6D2A8, 0xFFB4BCC8, 0xFFD8C0A8, 0xFF9CA690}, LEAF = {-1, -1, -1, 0xFFD8E8A0, 0xFFA8C8A0, 0xFFE0D098, 0xFFB0D0C8};
	@Inject(method = "updateRenderState(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;F)V", at = @At("TAIL"))
	private void arachnophobia$coat(LivingEntity e, LivingEntityRenderState s, float delta, CallbackInfo ci) {
		dev.center.arachnophobia.client.Finery.note(e, s); EntityType<?> t = e.getType(); int[] of = t == EntityType.COW || t == EntityType.PIG || t == EntityType.CHICKEN || t == EntityType.GOAT || t == EntityType.DONKEY || t == EntityType.WOLF || t == EntityType.CAMEL || t == EntityType.HOGLIN ? FUR : t == EntityType.ZOMBIE || t == EntityType.HUSK || t == EntityType.DROWNED || t == EntityType.SKELETON || t == EntityType.STRAY || t == EntityType.ZOMBIE_VILLAGER || t == EntityType.PIGLIN ? DEAD : t == EntityType.CREEPER || t == EntityType.SPIDER ? LEAF : null;
		if (of == null) { if (!COAT.isEmpty()) COAT.remove(s); } else COAT.put(s, of[Math.floorMod(e.getUuid().hashCode() >> 3, of.length)]);
	}
	@Inject(method = "getMixColor", at = @At("RETURN"), cancellable = true)
	private void arachnophobia$shade(LivingEntityRenderState s, CallbackInfoReturnable<Integer> cir) { if (cir.getReturnValueI() == -1) { Integer c = COAT.get(s); if (c != null) cir.setReturnValue(c); } }
}
