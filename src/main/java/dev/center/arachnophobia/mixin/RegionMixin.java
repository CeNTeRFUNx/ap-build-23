package dev.center.arachnophobia.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.nbt.NbtByte;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.scanner.NbtScanQuery;
import net.minecraft.world.storage.StorageIoWorker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Land saved before 3.1 has no mark of ours: the game is told to lean the new relief towards it, as it does with the land of old versions. */
@Mixin(StorageIoWorker.class)
abstract class RegionMixin {
	@ModifyArg(method = "method_42331", at = @At(value = "INVOKE", target = "Lnet/minecraft/nbt/scanner/SelectiveNbtCollector;<init>([Lnet/minecraft/nbt/scanner/NbtScanQuery;)V"))
	private NbtScanQuery[] arachnophobia$ask(NbtScanQuery[] q) { NbtScanQuery[] o = java.util.Arrays.copyOf(q, q.length + 1); o[q.length] = new NbtScanQuery(NbtByte.TYPE, "centraria_relief"); return o; }
	@ModifyReturnValue(method = "needsBlending(Lnet/minecraft/nbt/NbtCompound;)Z", at = @At("RETURN"))
	private boolean arachnophobia$old(boolean yes, NbtCompound n) { return yes || !n.contains("centraria_relief"); }
}
