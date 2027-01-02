package dev.center.arachnophobia.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.gen.chunk.FlatChunkGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** A flat world keeps its ground where it was: it is counted from the bottom, and the bottom went down. */
@Mixin(FlatChunkGenerator.class)
abstract class FlatMixin {
	@ModifyExpressionValue(method = "populateNoise", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/chunk/Chunk;getBottomY()I"))
	private int arachnophobia$lay(int y) { return y == -256 ? -64 : y; }
	@ModifyExpressionValue(method = {"getHeight", "getColumnSample", "getSpawnHeight"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/HeightLimitView;getBottomY()I"))
	private int arachnophobia$see(int y) { return y == -256 ? -64 : y; }
}
