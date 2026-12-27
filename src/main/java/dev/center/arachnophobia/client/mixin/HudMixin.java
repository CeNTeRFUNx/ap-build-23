package dev.center.arachnophobia.client.mixin;

import dev.center.arachnophobia.client.Cinema;
import dev.center.arachnophobia.client.Overlay;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
abstract class HudMixin {
	@Inject(method = "render", at = @At("HEAD"), cancellable = true)
	private void arachnophobia$cutscene(DrawContext context, RenderTickCounter counter, CallbackInfo ci) { if (Cinema.active() || dev.center.arachnophobia.client.Pages.covering()) { Overlay.render(context); ci.cancel(); } }
	/** A second row of plates, and a third, each in its own metal. */
	@Inject(method = "renderArmor", at = @At("TAIL"))
	private static void arachnophobia$rows(DrawContext context, net.minecraft.entity.player.PlayerEntity player, int i, int j, int k, int x, CallbackInfo ci) {
		int armor = player.getArmor(), y = i - (j - 1) * k - 10;
		for (int row = 1; armor > row * 20 && row < 4; row++) for (int n = 0; n < 10; n++) {
			int left = armor - row * 20 - n * 2; if (left <= 0) break;
			context.drawGuiTexture(net.minecraft.client.render.RenderLayer::getGuiTextured, net.minecraft.util.Identifier.ofVanilla(left == 1 ? "hud/armor_half" : "hud/armor_full"), x + n * 8, y - row * 10, 9, 9, row == 1 ? 0xFFFFD27A : row == 2 ? 0xFF8FE4F0 : 0xFFE08AF0);
		}
	}
	@Inject(method = "render", at = @At("TAIL"))
	private void arachnophobia$overlay(DrawContext context, RenderTickCounter counter, CallbackInfo ci) { Overlay.render(context); }
}
