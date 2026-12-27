package dev.center.arachnophobia.client.mixin;

import java.util.Map;
import java.util.UUID;

import dev.center.arachnophobia.client.Cinema;
import dev.center.arachnophobia.client.Overlay;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.BossBarHud;
import net.minecraft.client.gui.hud.ClientBossBar;
import net.minecraft.entity.boss.BossBar;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Takes over only while one of our bosses is on screen; other bars are still drawn by vanilla code. */
@Mixin(BossBarHud.class)
abstract class BossBarHudMixin implements dev.center.arachnophobia.client.Audio.Bars {
	@Override public Map<UUID, ClientBossBar> arachnophobia$bars() { return bossBars; }
	@Shadow @Final private MinecraftClient client;
	@Shadow @Final Map<UUID, ClientBossBar> bossBars;
	@Shadow protected abstract void renderBossBar(DrawContext context, int x, int y, BossBar bar);

	/** The scene in the End needs its sky; the bar of the dragon would switch it off. */
	@Inject(method = {"shouldThickenFog", "shouldDarkenSky"}, at = @At("HEAD"), cancellable = true)
	private void arachnophobia$sky(org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> cir) { if (Cinema.active()) cir.setReturnValue(false); }

	@Inject(method = "render", at = @At("HEAD"), cancellable = true)
	private void arachnophobia$bars(DrawContext context, CallbackInfo ci) {
		if (Cinema.active()) { ci.cancel(); return; }
		boolean ours = false;
		for (ClientBossBar b : bossBars.values()) ours |= Overlay.styleOf(b) != null;
		if (!ours) return;
		ci.cancel();
		int y = 3, shown = 0, mid = context.getScaledWindowWidth() / 2;
		java.util.List<ClientBossBar> all = new java.util.ArrayList<>(bossBars.values()); all.sort(java.util.Comparator.comparingDouble(b -> { Overlay.Style k = Overlay.styleOf(b); net.minecraft.entity.Entity e = k == null ? null : Overlay.owner(k); return e == null ? 0 : e.distanceTo(client.player); }));
		for (int pass = 0; pass < 2; pass++) for (ClientBossBar b : all) {
			Overlay.Style k = Overlay.styleOf(b);
			if (y > context.getScaledWindowHeight() / 3 || (k != null) != (pass == 0)) continue;
			if (k != null) {
				net.minecraft.entity.Entity e = Overlay.owner(k); if (dev.center.arachnophobia.client.Config.I.barRange == 0 || e == null && k.tier() < 2) continue;
				y += shown++ == 0 ? Overlay.bar(context, y, b, k, e) : Overlay.line(context, y, b, e); continue; // the nearest one gets the picture, the others a line
			}
			renderBossBar(context, mid - 91, y + 11, b);
			context.drawTextWithShadow(client.textRenderer, b.getName(), mid - client.textRenderer.getWidth(b.getName()) / 2, y + 2, 0xFFFFFF);
			y += 19;
		}
	}
}
