package dev.center.arachnophobia.mixin;

import java.util.function.Consumer;

import com.mojang.datafixers.util.Pair;
import dev.center.arachnophobia.world.WorldGen;
import net.minecraft.registry.RegistryKey;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeKeys;
import net.minecraft.world.biome.source.util.MultiNoiseUtil;
import net.minecraft.world.biome.source.util.VanillaBiomeParameters;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Half of the dark forests belong to the spiders now, and so does a slice of the underground. */
@Mixin(VanillaBiomeParameters.class)
abstract class VanillaBiomeParametersMixin {
	@ModifyVariable(method = "writeOverworldBiomeParameters", at = @At("HEAD"), argsOnly = true)
	private Consumer<Pair<MultiNoiseUtil.NoiseHypercube, RegistryKey<Biome>>> arachnophobia$webs(Consumer<Pair<MultiNoiseUtil.NoiseHypercube, RegistryKey<Biome>>> out) {
		return pair -> out.accept(pair.getSecond() == BiomeKeys.DARK_FOREST && pair.getFirst().weirdness().min() < 0 ? Pair.of(pair.getFirst(), WorldGen.WEBBED_FOREST) : pair);
	}

	@Inject(method = "writeCaveBiomes", at = @At("TAIL"))
	private void arachnophobia$caves(Consumer<Pair<MultiNoiseUtil.NoiseHypercube, RegistryKey<Biome>>> out, CallbackInfo ci) {
		MultiNoiseUtil.ParameterRange all = MultiNoiseUtil.ParameterRange.of(-1f, 1f);
		out.accept(Pair.of(MultiNoiseUtil.createNoiseHypercube(all, MultiNoiseUtil.ParameterRange.of(-1f, -.55f), all, all, MultiNoiseUtil.ParameterRange.of(.2f, .9f), all, 0f), WorldGen.SILK_CAVES));
	}
}
