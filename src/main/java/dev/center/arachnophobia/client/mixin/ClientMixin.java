package dev.center.arachnophobia.client.mixin;

import dev.center.arachnophobia.client.ArachnoMenu;
import dev.center.arachnophobia.client.Config;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(MinecraftClient.class)
abstract class ClientMixin {
	@Shadow public ClientWorld world;

	/** Only the plain vanilla title is replaced; FancyMenu or a client with its own menu keeps the last word. */
	@ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true)
	private Screen arachnophobia$menu(Screen screen) {
		boolean title = screen == null ? world == null : screen.getClass() == TitleScreen.class;
		return title && Config.I.menu && !FabricLoader.getInstance().isModLoaded("fancymenu") && System.getProperty("fabric.client.gametest") == null ? new ArachnoMenu() : screen;
	}
}
