package dev.center.arachnophobia.world;

import dev.center.arachnophobia.BiomeBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.registry.Registries;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;

/** What grows under the grass, at the size an ant sees it. Nothing leaves a radius of 15 blocks round its root. */
public class Giants extends Feature<DefaultFeatureConfig> {
	public enum Type { BLADE, DRY_BLADE, ROSE, DAISY, BELL, DANDELION, CAP, CLOVER, PEBBLE, LEAF, FERN, HORSETAIL, SHELL, TWIG, ACORN, DEW }
	private final Type type;
	public Giants(Type type) { super(DefaultFeatureConfig.CODEC); this.type = type; }

	/** One plant under construction. */
	private static final class Bed {
		final StructureWorldAccess w; final Random r; final BlockPos o; final BlockPos.Mutable m = new BlockPos.Mutable();
		Bed(StructureWorldAccess w, Random r, BlockPos o) { this.w = w; this.r = r; this.o = o; }
		void put(double x, double y, double z, BlockState s) {
			int a = (int) Math.floor(x + .5), b = (int) Math.floor(y + .5), c = (int) Math.floor(z + .5); if (a * a + c * c > 225) return;
			m.set(o.getX() + a, o.getY() + b, o.getZ() + c); BlockState was = w.getBlockState(m);
			if (was.isAir() || was.isReplaceable() || b <= 0 && !was.hasBlockEntity() && !was.isOf(Blocks.BEDROCK)) w.setBlockState(m, s, 2);
		}
		void ball(double x, double y, double z, double rx, double ry, double rz, BlockState s, double hollow) {
			for (double i = -Math.ceil(rx); i <= Math.ceil(rx); i++) for (double j = -Math.ceil(ry); j <= Math.ceil(ry); j++) for (double k = -Math.ceil(rz); k <= Math.ceil(rz); k++) {
				double d = i * i / (rx * rx) + j * j / (ry * ry) + k * k / (rz * rz); if (d <= 1.05 && d >= hollow) put(x + i, y + j, z + k, s);
			}
		}
		/** A stalk bending from the root to the given lean; returns its tip. */
		double[] stalk(double h, double lean, double a, double thick, BlockState s) {
			double x = 0, z = 0;
			for (double t = -2; t <= h; t += .5) { double q = Math.max(0, t / h), d = lean * q * q; x = Math.cos(a) * d; z = Math.sin(a) * d; if (thick < 1) put(x, t, z, s); else ball(x, t, z, thick * (1.15 - .3 * q), .6, thick * (1.15 - .3 * q), s, 0); }
			return new double[] {x, h, z};
		}
	}
	private static BlockState of(String n) { BlockState s = BiomeBlocks.ALL.containsKey(n) ? BiomeBlocks.ALL.get(n).getDefaultState() : Registries.BLOCK.get(dev.center.arachnophobia.Arachnophobia.id(n)).getDefaultState(); return s; }

	@Override
	public boolean generate(FeatureContext<DefaultFeatureConfig> c) {
		StructureWorldAccess w = c.getWorld(); Random r = c.getRandom(); BlockPos o = c.getOrigin();
		if (!w.getBlockState(o).isReplaceable() && !w.isAir(o) || !w.getBlockState(o.down()).isSolidBlock(w, o.down()) || Registries.BLOCK.getId(w.getBlockState(o.down()).getBlock()).getPath().matches("blade_.*|petal_.*|giant_cap|stalk_block|.*leaves|fluff_block|leaf_.*")) return false;
		for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) if (w.getChunk((o.getX() >> 4) + x, (o.getZ() >> 4) + z, net.minecraft.world.chunk.ChunkStatus.STRUCTURE_REFERENCES).hasStructureReferences()) return false; // nothing sprouts through a roof
		Bed b = new Bed(w, r, o); double a = r.nextDouble() * Math.PI * 2;
		switch (type) {
			case BLADE, DRY_BLADE -> { // a tuft: every blade is a folded ribbon that rises, thins and tips over
				BlockState body = of(type == Type.BLADE ? "blade_block" : "blade_dry"), vein = of(type == Type.BLADE ? "blade_vein" : "blade_dry");
				int n = 2 + r.nextInt(3);
				for (int i = 0; i < n; i++) {
					double dir = a + i * Math.PI * 2 / n + r.nextDouble() * .7, h = (type == Type.BLADE ? 17 : 10) + r.nextDouble() * (i == 0 ? 20 : 11), reach = 3 + r.nextDouble() * 7, ox = Math.cos(dir) * 1.6, oz = Math.sin(dir) * 1.6, len = h * 1.35;
					for (double t = 0; t <= 1; t += .5 / len) {
						double out = reach * Math.pow(t, 2.6), y = h * Math.sin(t * 1.72) - 1.5, wide = 1.9 * Math.sin(Math.min(1, t * 2.2 + .35) * 1.5708) * Math.pow(1 - t, .55) + .1;
						for (double s = -wide; s <= wide; s += .5) b.put(ox + Math.cos(dir) * (out + Math.abs(s) * .45) - Math.sin(dir) * s, y, oz + Math.sin(dir) * (out + Math.abs(s) * .45) + Math.cos(dir) * s, Math.abs(s) < .3 ? vein : body);
					}
				}
			}
			case ROSE, DAISY -> { // an open flower on a stalk, petals in two rings
				double h = 12 + r.nextDouble() * 12; double[] t = b.stalk(h, 3 + r.nextDouble() * 4, a, 1, of("stalk_block")); leaf(b, a + 2, h * .35, 7); leaf(b, a + 4.4, h * .55, 5);
				boolean rose = type == Type.ROSE; BlockState p = of(rose ? "petal_rose" : "petal_white"), q = of(rose ? "petal_blush" : "petal_white"); int n = rose ? 6 : 11; double len = rose ? 6.2 : 7.4, wide = rose ? 2.7 : 1.15;
				for (int ring = 0; ring < 2; ring++) for (int i = 0; i < n; i++) {
					double d = a + (i + ring * .5) * Math.PI * 2 / n, up = rose ? ring == 0 ? .35 : 1.0 : ring == 0 ? -.08 : .16, l = len * (ring == 0 ? 1 : .78);
					for (double u = 0; u <= l; u += .5) { double e = wide * Math.sin(Math.PI * Math.min(1, .12 + u / l * .88)); for (double s = -e; s <= e; s += .5) b.put(t[0] + Math.cos(d) * u - Math.sin(d) * s, t[1] + 1 + up * u + (rose ? .05 * u * u : -.05 * u * u) , t[2] + Math.sin(d) * u + Math.cos(d) * s, ring == 0 ? p : q); }
				}
				b.ball(t[0], t[1] + 1.4, t[2], 2.4, 1.5, 2.4, of("pollen_lamp"), .4); b.ball(t[0], t[1] + 1.4, t[2], 1.6, 1, 1.6, of("pollen_dust"), 0);
			}
			case BELL -> { // a bent stalk hung with bells that glow
				double h = 16 + r.nextDouble() * 8;
				for (double t = -1; t <= h * 1.25; t += .4) {
					double q = t / (h * 1.25), out = 9 * q * q, y = h * Math.sin(Math.max(0, q) * 1.9) - (q < 0 ? 1 : 0), x = Math.cos(a) * out, z = Math.sin(a) * out; b.put(x, y, z, of("stalk_block"));
					if (t > h * .6 && (int) (t * 2.5) % 11 == 0) { double y0 = y - 2; for (int k = 0; k < 5; k++) { double rr = new double[] {.8, 1.6, 2, 2.1, 2.7}[k]; for (double g = 0; g < 6.28; g += .3) if (k < 4 || (int) (g * 10) % 12 < 8) b.put(x + Math.cos(g) * rr, y0 - k, z + Math.sin(g) * rr, of("petal_blue")); } b.put(x, y - 1, z, of("stalk_block")); b.put(x, y0 - 1, z, of("petal_blue")); b.put(x, y0 - 2, z, of("jade_lamp")); }
				}
				leaf(b, a + 2.6, 3, 8); leaf(b, a + 4, 4, 7);
			}
			case DANDELION -> { // a ball of seeds, each on its own thread
				double h = 18 + r.nextDouble() * 12; double[] t = b.stalk(h, 2 + r.nextDouble() * 3, a, 1, of("stalk_block")); b.ball(t[0], t[1] + 1, t[2], 1.7, 1.5, 1.7, of("seed_shell"), 0);
				for (int i = 0; i < 46; i++) { double y = 1 - 2 * (i + .5) / 46, s = Math.sqrt(1 - y * y), g = i * 2.39996, R = 7; for (double u = 2; u < R - 1; u += 1) b.put(t[0] + Math.cos(g) * s * u, t[1] + 1 + y * u, t[2] + Math.sin(g) * s * u, Blocks.COBWEB.getDefaultState()); double x = t[0] + Math.cos(g) * s * R, yy = t[1] + 1 + y * R, z = t[2] + Math.sin(g) * s * R; b.put(x, yy, z, of("fluff_block")); if (i % 2 == 0) { b.put(x + 1, yy, z, of("fluff_block")); b.put(x, yy, z + 1, of("fluff_block")); } }
				for (int i = 0; i < 6; i++) leaf(b, a + i * 1.05, 1, 9);
			}
			case CAP -> { // a toadstool with gills and a ring; small ones crowd its foot
				int n = 1 + r.nextInt(3);
				for (int i = 0; i < n; i++) {
					double k = i == 0 ? 1 : .35 + r.nextDouble() * .2, h = (11 + r.nextDouble() * 11) * k, rr = (6.5 + r.nextDouble() * 2.5) * k, ox = i == 0 ? 0 : Math.cos(a + i * 2.4) * 6, oz = i == 0 ? 0 : Math.sin(a + i * 2.4) * 6, th = 1.8 * k;
					for (double t = -3; t <= h; t += 1) b.ball(ox, t, oz, th * (1.3 - .4 * Math.max(0, t) / h), .6, th * (1.3 - .4 * Math.max(0, t) / h), Blocks.MUSHROOM_STEM.getDefaultState(), 0);
					if (k == 1) for (double g = 0; g < 6.28; g += .22) b.put(ox + Math.cos(g) * 3, h * .62, oz + Math.sin(g) * 3, of("paper_wall"));
					for (double x = -rr; x <= rr; x++) for (double z = -rr; z <= rr; z++) { double d = Math.sqrt(x * x + z * z) / rr; if (d > 1) continue; double top = h + rr * .62 * Math.sqrt(1 - d * d * .98) - 1, low = h - 1 + (d > .86 ? -1 : 0);
						for (double y = Math.max(low, top - 1.6); y <= top; y++) b.put(ox + x, y, oz + z, y > top - 1 && ((int) (x * 1.7 + 50) % 5 == 0 && (int) (z * 1.7 + 50) % 4 == 0) ? of("paper_wall") : of("giant_cap")); if (d < .86 && d > .2 && (int) (Math.atan2(z, x) * 9 + 60) % 3 == 0) b.put(ox + x, low, oz + z, of("spore_lamp")); }
				}
			}
			case CLOVER -> {
				for (int i = 0; i < 3 + r.nextInt(3); i++) { double h = 5 + r.nextDouble() * 7, ox = r.nextGaussian() * 4, oz = r.nextGaussian() * 4; int n = r.nextInt(12) == 0 ? 4 : 3; for (double t = -3; t <= h; t++) b.put(ox, t, oz, of("stalk_block")); for (int k = 0; k < n; k++) { double g = a + i + k * 6.283 / n; for (double x = -2.6; x <= 2.6; x += .5) for (double z = 0; z <= 5; z += .5) { double q = Math.abs(x); if (z > 5 - (q < .6 ? 1.1 : 0) - Math.max(0, q - 1.3) * 1.3 || q > z * .85 + .3) continue; b.put(ox + Math.cos(g) * z - Math.sin(g) * x, h + .2 + z * .16, oz + Math.sin(g) * z + Math.cos(g) * x, of(Math.abs(z - 2.6) < .6 ? "blade_vein" : "blade_block")); } } }
			}
			case PEBBLE -> { for (int i = 0; i < 3 + r.nextInt(4); i++) { double R = 1.6 + r.nextDouble() * (i == 0 ? 5 : 2.4), x = i == 0 ? 0 : r.nextGaussian() * 6, z = i == 0 ? 0 : r.nextGaussian() * 6; b.ball(x, R * .3, z, R, R * .68, R * (.7 + r.nextDouble() * .4), of(r.nextInt(3) == 0 ? "trilobite_stone" : "pebble_block"), 0); } }
			case LEAF -> { // fallen: curled at the rim, the rib standing out
				double len = 9 + r.nextDouble() * 4; String dead = r.nextBoolean() ? "leaf_dead" : "leaf_gold";
				for (double u = -len; u <= len; u += .5) { double q = (u + len) / (2 * len), wide = len * .55 * Math.sin(Math.PI * Math.pow(q, .8)); for (double s = -wide; s <= wide; s += .5) { double e = Math.abs(s) / Math.max(.1, wide); if (e > .8 && ((int) (u * 2 + 99) % 5 == 0)) continue; b.put(Math.cos(a) * u - Math.sin(a) * s, 1 + e * e * 3.2 + Math.pow(Math.abs(q - .5) * 2, 3) * 3, Math.sin(a) * u + Math.cos(a) * s, Math.abs(s) < .4 || Math.abs((u + Math.abs(s)) % 4) < .4 ? of("leaf_rib") : of(dead)); } }
			}
			case FERN -> { // fronds in a crown, each with its leaflets
				double h = 4 + r.nextDouble() * 9; for (double t = -3; t <= h; t++) b.ball(0, t, 0, 1.3, .6, 1.3, of("fernwood_log"), 0);
				for (int i = 0; i < 9; i++) { double g = a + i * .698; for (double u = 0; u <= 13; u += .5) { double y = h + 5.4 * Math.sin(u / 13 * 2.55); b.put(Math.cos(g) * u, y, Math.sin(g) * u, of("stalk_block")); if (u > 2 && (int) (u * 2) % 3 != 0) { double e = 3.2 * Math.sin(Math.PI * u / 14); for (double s = .6; s <= e; s += .6) for (int k = -1; k <= 1; k += 2) b.put(Math.cos(g) * (u + s * .4) - Math.sin(g) * s * k, y - s * .22, Math.sin(g) * (u + s * .4) + Math.cos(g) * s * k, of("blade_block")); } } }
			}
			case HORSETAIL -> { double h = 16 + r.nextDouble() * 14; for (double t = -3; t <= h; t++) { boolean knot = Math.floorMod((int) t, 5) == 0 && t > 0; double q = t / h; b.ball(0, t, 0, knot ? 1.8 : 1.35 - q * .5, .6, knot ? 1.8 : 1.35 - q * .5, of(knot ? "stalk_block" : "horsetail_stem"), 0); if (knot) for (int i = 0; i < 10; i++) { double g = a + i * .628 + t, l = 6.5 * (1.05 - q); for (double u = 1; u <= l; u += .5) b.put(Math.cos(g) * u, t + u * u * .07, Math.sin(g) * u, of("blade_block")); } } b.ball(0, h + 1.5, 0, 1.5, 2.6, 1.5, of("seed_shell"), 0); }
			case SHELL -> { // an empty snail shell on its side
				double R = 5 + r.nextDouble() * 2; for (double g = 0; g < 6.283 * 2.6; g += .09) { double q = g / 16.3, rr = R * (.16 + .84 * q), tube = R * (.12 + .42 * q), up = R * .9 + Math.sin(g) * rr * .78, along = Math.cos(g) * rr * .78, side = (1 - q) * R * .55; for (double e = 0; e < 6.283; e += .42) { double u = along + Math.cos(g) * Math.cos(e) * tube, y = up + Math.sin(g) * Math.cos(e) * tube, s = side + Math.sin(e) * tube; b.put(Math.cos(a) * u - Math.sin(a) * s, y - 1, Math.sin(a) * u + Math.cos(a) * s, of((int) (g * 4) % 7 < 2 ? "serpent_tiles" : (int) (e * 2) % 5 == 0 ? "polished_pollen" : "shed_skin")); } }
			}
			case TWIG -> { double up = r.nextDouble() * .22; for (double u = -13; u <= 13; u += .5) { double y = 1 + (u + 13) * up + Math.sin(u * .3) * .7; b.ball(Math.cos(a) * u, y, Math.sin(a) * u, 1.3, 1.3, 1.3, Blocks.DARK_OAK_WOOD.getDefaultState(), 0); if (Math.abs(u % 6) < .3 && Math.abs(u) > 1) { double g = a + (u > 0 ? .9 : -.9); for (double v = 1; v < 5; v += .5) b.put(Math.cos(a) * u + Math.cos(g) * v, y + v * .8, Math.sin(a) * u + Math.sin(g) * v, Blocks.DARK_OAK_WOOD.getDefaultState()); } if (r.nextInt(5) == 0) b.put(Math.cos(a) * u, y + 2, Math.sin(a) * u, Blocks.MOSS_CARPET.getDefaultState()); } }
			case ACORN -> { double R = 3 + r.nextDouble() * 1.4; b.ball(0, R, 0, R, R * 1.35, R, of("seed_shell"), .45); b.ball(0, R * 1.9, 0, R * 1.18, R * .62, R * 1.18, of("leaf_rib"), 0); for (int i = 0; i < 3; i++) b.put(0, R * 2.5 + i, 0, Blocks.DARK_OAK_WOOD.getDefaultState()); }
			case DEW -> { double R = 1.8 + r.nextDouble() * 1.8; b.ball(0, R - .6, 0, R, R * .92, R, of("dew_block"), 0); if (R > 2.6) b.put(0, R - .6, 0, Blocks.SEA_LANTERN.getDefaultState()); }
		}
		return true;
	}

	/** A leaf growing out of the stalk at a height. */
	private static void leaf(Bed b, double g, double h, double len) {
		for (double u = 0; u <= len; u += .5) { double e = len * .24 * Math.sin(Math.PI * Math.min(1, u / len * .9 + .1)), y = h + Math.sin(u / len * 2.5) * len * .32; for (double s = -e; s <= e; s += .5) b.put(Math.cos(g) * u - Math.sin(g) * s, y + Math.abs(s) * .4, Math.sin(g) * u + Math.cos(g) * s, of(Math.abs(s) < .3 ? "blade_vein" : "blade_block")); }
	}
}
