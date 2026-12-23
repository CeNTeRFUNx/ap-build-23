package dev.center.arachnophobia.mixin;

import net.minecraft.block.Blocks;
import net.minecraft.world.gen.chunk.AquiferSampler;
import net.minecraft.world.gen.chunk.ChunkGeneratorSettings;
import net.minecraft.world.gen.chunk.NoiseChunkGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The game pours lava into everything under -54, whatever the depth of the world. In a deeper world the lava lies deeper too. */
@Mixin(NoiseChunkGenerator.class)
abstract class DepthsMixin {
	@Inject(method = "createFluidLevelSampler", at = @At("RETURN"), cancellable = true)
	private static void arachnophobia$deeper(ChunkGeneratorSettings s, CallbackInfoReturnable<AquiferSampler.FluidLevelSampler> cir) {
		int bottom = s.generationShapeConfig().minimumY(); if (bottom > -128 || s.seaLevel() < 0) return;
		AquiferSampler.FluidLevelSampler was = cir.getReturnValue(); int lava = bottom + 10; AquiferSampler.FluidLevel fire = new AquiferSampler.FluidLevel(lava, Blocks.LAVA.getDefaultState());
		cir.setReturnValue((x, y, z) -> y < lava ? fire : was.getFluidLevel(x, Math.max(y, -53), z));
	}
}
