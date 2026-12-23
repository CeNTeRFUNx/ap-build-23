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
		return pair -> {
			MultiNoiseUtil.NoiseHypercube q = pair.getFirst();
			if (pair.getSecond() == BiomeKeys.LUKEWARM_OCEAN && q.weirdness().min() < 0 && q.weirdness().max() > 0) { // the sea is one piece: cut it in two
				out.accept(Pair.of(new MultiNoiseUtil.NoiseHypercube(q.temperature(), q.humidity(), q.continentalness(), q.erosion(), q.depth(), new MultiNoiseUtil.ParameterRange(q.weirdness().min(), 0), q.offset()), WorldGen.REEF));
				out.accept(Pair.of(new MultiNoiseUtil.NoiseHypercube(q.temperature(), q.humidity(), q.continentalness(), q.erosion(), q.depth(), new MultiNoiseUtil.ParameterRange(0, q.weirdness().max()), q.offset()), BiomeKeys.LUKEWARM_OCEAN)); return;
			}
			RegistryKey<Biome> now = arachnophobia$old(pair.getSecond(), pair.getFirst().weirdness().min() < 0); out.accept(now == null ? pair : Pair.of(pair.getFirst(), now)); };
	}
	/** Which half of a land is still as it was before there were birds. */
	private static RegistryKey<Biome> arachnophobia$old(RegistryKey<Biome> was, boolean strange) {
		if (!strange) return null;
		return was == BiomeKeys.OLD_GROWTH_PINE_TAIGA ? WorldGen.FUNGUS : was == BiomeKeys.DARK_FOREST ? WorldGen.WEBBED_FOREST : was == BiomeKeys.SPARSE_JUNGLE || was == BiomeKeys.JUNGLE ? WorldGen.FERNS : was == BiomeKeys.SWAMP ? WorldGen.MARSH : was == BiomeKeys.SAVANNA ? WorldGen.TAR : was == BiomeKeys.DESERT ? WorldGen.BONES : null;
	}

	@Inject(method = "writeCaveBiomes", at = @At("TAIL"))
	private void arachnophobia$caves(Consumer<Pair<MultiNoiseUtil.NoiseHypercube, RegistryKey<Biome>>> out, CallbackInfo ci) {
		MultiNoiseUtil.ParameterRange all = MultiNoiseUtil.ParameterRange.of(-1f, 1f);
		out.accept(Pair.of(MultiNoiseUtil.createNoiseHypercube(all, MultiNoiseUtil.ParameterRange.of(-1f, -.55f), all, all, MultiNoiseUtil.ParameterRange.of(.2f, .9f), all, 0f), WorldGen.SILK_CAVES));
	}
}
