package dev.center.arachnophobia.world;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.util.dynamic.CodecHolder;
import net.minecraft.world.gen.densityfunction.DensityFunction;

/** 3.1: how much higher or lower the land lies than the game would have it, in its own measure: a block is 1/128. Broad uplands, tables with steep sides, gorges the sea runs into, greater mountains. Rivers, shores and swamps keep their level. */
public record Relief(DensityFunction coast, DensityFunction erosion, DensityFunction river, DensityFunction hills, DensityFunction tables, DensityFunction gorges, DensityFunction where) implements DensityFunction.Base {
	public static final MapCodec<Relief> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(f("continents", i, Relief::coast), f("erosion", i, Relief::erosion), f("ridges", i, Relief::river), f("hills", i, Relief::hills), f("tables", i, Relief::tables), f("gorges", i, Relief::gorges), f("where", i, Relief::where)).apply(i, Relief::new));
	private static final CodecHolder<Relief> HOLDER = CodecHolder.of(CODEC);
	private static com.mojang.datafixers.kinds.App<RecordCodecBuilder.Mu<Relief>, DensityFunction> f(String n, RecordCodecBuilder.Instance<Relief> i, java.util.function.Function<Relief, DensityFunction> g) { return DensityFunction.FUNCTION_CODEC.fieldOf(n).forGetter(g); }
	private static double clamp(double v) { return v < 0 ? 0 : v > 1 ? 1 : v; }
	/** 0 to 1 with soft ends. */
	private static double ease(double v) { v = clamp(v); return v * v * (3 - 2 * v); }

	@Override public double sample(NoisePos p) {
		if (Boolean.getBoolean("centraria.oldworld")) return 0; double inland = ease(coast.sample(p) * 7), dry = ease((river.sample(p) + .62) * 3.2); if (inland <= 0) return 0;
		double e = erosion.sample(p), firm = ease((.52 - e) * 6), w = where.sample(p), g = Math.abs(gorges.sample(p));
		double up = .17 * ease((hills.sample(p) + .05) * 1.7) + .115 * ease((tables.sample(p) - .22) * 16) * ease(.9 + w), tall = .26 * ease((-.34 - e) * 5) * ease(w * 2.2);
		double down = .215 * ease(1.35 - g * 27) * ease((w - .02) * 9); // only some of the lines of this noise are gorges
		return inland * firm * dry * (up + tall) * (1 - ease(1.6 - g * 22) * ease((w - .02) * 9)) - inland * firm * down;
	}
	@Override public DensityFunction apply(DensityFunctionVisitor v) { return v.apply(new Relief(coast.apply(v), erosion.apply(v), river.apply(v), hills.apply(v), tables.apply(v), gorges.apply(v), where.apply(v))); }
	@Override public double minValue() { return -.22; }
	@Override public double maxValue() { return .55; }
	@Override public CodecHolder<? extends DensityFunction> getCodecHolder() { return HOLDER; }
}
