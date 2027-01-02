package dev.center.arachnophobia.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.world.HeightLimitView;
import net.minecraft.world.chunk.SerializedChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The other half of {@link RegionMixin}: every chunk saved from 3.1 on bears the mark, one without it carries what is needed to lean the new land towards it. */
@Mixin(SerializedChunk.class)
abstract class ChunkMixin {
	@ModifyReturnValue(method = "serialize", at = @At("RETURN"))
	private NbtCompound arachnophobia$mark(NbtCompound n) { if (!Boolean.getBoolean("centraria.oldworld")) n.putByte("centraria_relief", (byte) 1); return n; }
	@Inject(method = "fromNbt", at = @At("HEAD"))
	private static void arachnophobia$old(HeightLimitView w, DynamicRegistryManager r, NbtCompound n, CallbackInfoReturnable<SerializedChunk> cir) {
		if (w.getBottomY() != -256 || n.contains("centraria_relief") || n.contains("blending_data") || !n.getString("Status").endsWith("full")) return; NbtCompound b = new NbtCompound(); b.putInt("min_section", -4); b.putInt("max_section", 20); n.put("blending_data", b);
	}
}
