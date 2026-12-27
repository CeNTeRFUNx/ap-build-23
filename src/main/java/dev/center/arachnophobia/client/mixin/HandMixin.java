package dev.center.arachnophobia.client.mixin;

import dev.center.arachnophobia.client.Heavy;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
abstract class HandMixin {
	@org.spongepowered.asm.mixin.Shadow private void renderArmHoldingItem(MatrixStack matrices, VertexConsumerProvider consumers, int light, float equip, float swing, net.minecraft.util.Arm arm) { throw new AssertionError(); }
	@Inject(method = "renderFirstPersonItem", at = @At("HEAD"), cancellable = true)
	private void arachnophobia$heavy(AbstractClientPlayerEntity player, float delta, float pitch, Hand hand, float swing, ItemStack item, float equip, MatrixStack matrices, VertexConsumerProvider consumers, int light, CallbackInfo ci) {
		if (Heavy.inHand(player, delta, item, equip, matrices, consumers, light, hand == Hand.MAIN_HAND)) ci.cancel();
		else if (hand == Hand.OFF_HAND && dev.center.arachnophobia.Arms.holds(player)) { if (item.isEmpty()) { matrices.push(); renderArmHoldingItem(matrices, consumers, light, 0, 0, player.getMainArm().getOpposite()); matrices.pop(); } dev.center.arachnophobia.client.Cuddle.inHand(player, delta, matrices, consumers, light); }
	}
}
