package dev.center.arachnophobia.client.mixin;

import dev.center.arachnophobia.client.Shape;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderDispatcher.class)
abstract class HitboxMixin {
	@Inject(method = "renderHitbox", at = @At("TAIL"))
	private static void arachnophobia$shape(MatrixStack matrices, VertexConsumer vertices, Entity entity, float delta, float red, float green, float blue, CallbackInfo ci) { Shape.show(entity, matrices, vertices); }
}
