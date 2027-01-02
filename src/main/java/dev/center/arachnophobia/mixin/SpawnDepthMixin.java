package dev.center.arachnophobia.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.SpawnHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Nobody is born in the new depths while nobody is down there: otherwise the surface would be half empty. */
@Mixin(SpawnHelper.class)
abstract class SpawnDepthMixin {
	@ModifyExpressionValue(method = "getRandomPosInChunkSection", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getBottomY()I"))
	private static int arachnophobia$near(int y, @Local(argsOnly = true) World w, @Local(argsOnly = true) WorldChunk c) {
		int old = y == -256 ? -64 : y == -128 ? 0 : y; if (old == y) return y; int x = c.getPos().getCenterX(), z = c.getPos().getCenterZ();
		for (var p : w.getPlayers()) if (!p.isSpectator() && p.getY() < old + 24 && Math.abs(p.getX() - x) < 144 && Math.abs(p.getZ() - z) < 144) return y; return old;
	}
}
