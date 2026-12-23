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
	@Inject(method = "render", at = @At("TAIL"))
	private void arachnophobia$overlay(DrawContext context, RenderTickCounter counter, CallbackInfo ci) { Overlay.render(context); }
}
