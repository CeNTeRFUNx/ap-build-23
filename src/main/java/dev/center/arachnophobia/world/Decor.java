package dev.center.arachnophobia.world;

import dev.center.arachnophobia.BiomeBlocks;
import dev.center.arachnophobia.Content;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;

/** Everything the spiders leave behind. All shapes stay within 14 blocks of the origin. */
public class Decor extends Feature<DefaultFeatureConfig> {
	public enum Type { WEB_STRANDS, HANGING_COCOONS, EGG_PATCH, BROOD_MOUND, CRYSTAL_CLUSTER, RIBS, WEB_TREE, SOIL_PATCH, BONE_TREE, GLOAM_TREE, SILK_VINE_PATCH, /** a cave she has moved into */ DEN, /** a cave the miners broke into */ MINE_DEN }
	private final Type type;

	public Decor(Type type) { super(DefaultFeatureConfig.CODEC); this.type = type; }

	private static void put(StructureWorldAccess w, BlockPos p, BlockState s) { BlockState o = w.getBlockState(p); if (o.isAir() || o.isReplaceable() && o.getFluidState().isEmpty()) w.setBlockState(p, s, 2); }

	@Override
	public boolean generate(FeatureContext<DefaultFeatureConfig> c) {
		StructureWorldAccess w = c.getWorld();
		Random r = c.getRandom();
		BlockPos o = c.getOrigin();
		if (!w.isAir(o)) return false;
		BlockState web = dev.center.arachnophobia.Ware.web("web", r.nextDouble()), silk = Content.SILK_BLOCK.getDefaultState();
		switch (type) {
			case WEB_STRANDS -> { // cables between two walls, sagging, with rags of web
				for (int n = 0; n < 5; n++) {
					double a = r.nextDouble() * Math.PI * 2, e = (r.nextDouble() - .3) * .9;
					BlockPos p = ray(w, o, Math.cos(a), e, Math.sin(a), 12), q = ray(w, o, -Math.cos(a + .4), -e * .4 + .2, -Math.sin(a + .4), 12);
					if (p == null || q == null) continue;
					int len = (int) Math.sqrt(p.getSquaredDistance(q)) * 2 + 1;
					for (int i = 0; i <= len; i++) {
						double t = i / (double) len, sag = Math.sin(Math.PI * t) * len * .06;
						BlockPos b = BlockPos.ofFloored(p.getX() + (q.getX() - p.getX()) * t + .5, p.getY() + (q.getY() - p.getY()) * t - sag, p.getZ() + (q.getZ() - p.getZ()) * t + .5);
						put(w, b, r.nextInt(5) == 0 && (i < 3 || i > len - 3) ? silk : web);
					}
				}
			}
			case HANGING_COCOONS -> {
				for (int n = 0; n < 5; n++) {
					BlockPos p = o.add(r.nextInt(11) - 5, 0, r.nextInt(11) - 5);
					int up = 0;
					while (up < 14 && w.isAir(p)) { p = p.up(); up++; }
					if (up == 0 || up >= 14 || !w.getBlockState(p).isSolidBlock(w, p)) continue;
					int thread = r.nextInt(3) + 1;
					for (int i = 1; i <= thread; i++) put(w, p.down(i), i < thread ? Blocks.CHAIN.getDefaultState() : web);
					if (w.isAir(p.down(thread + 1)) && w.isAir(p.down(thread + 2))) { put(w, p.down(thread + 1), Content.COCOON.getDefaultState()); if (r.nextBoolean()) put(w, p.down(thread + 2), Content.COCOON.getDefaultState()); }
				}
			}
			case EGG_PATCH -> {
				BlockPos g = floor(w, o, 10);
				if (g == null) return false;
				for (int i = 0; i < 22; i++) {
					BlockPos p = floor(w, g.add((int) (r.nextGaussian() * 2.4), 3, (int) (r.nextGaussian() * 2.4)), 7);
					if (p != null) put(w, p, r.nextInt(3) == 0 ? web : Content.EGG_SAC.getDefaultState());
				}
			}
			case BROOD_MOUND -> { // a heap of silk as high as a man, open on one side, the nest glows inside
				BlockPos g = floor(w, o, 14);
				if (g == null || !w.getFluidState(g).isEmpty()) return false;
				String home = w.getBiome(g).getKey().map(k -> k.getValue().getPath()).orElse("");
				int who = home.contains("ember") || home.contains("ash") || home.contains("smoulder") ? 1 : home.contains("bone") ? 2 : home.contains("marsh") || home.contains("rot") ? 3 : home.contains("crystal") || home.contains("shard") ? 4 : 0;
				double R = 3.2 + r.nextDouble() * 1.3, open = r.nextDouble() * Math.PI * 2, wob = r.nextDouble() * 6; int n = (int) Math.ceil(R) + 2;
				BlockState crust = Content.WEBBED_SILKSTONE.getDefaultState(), soil = Content.WEBBED_SOIL.getDefaultState();
				for (int x = -n; x <= n; x++) for (int z = -n; z <= n; z++) { // a bowl of silk, low where they come out
					double d = Math.hypot(x, z), a = Math.atan2(z, x), turn = Math.abs(Math.atan2(Math.sin(a - open), Math.cos(a - open))), rim = R + .5 * Math.sin(a * 3 + wob);
					BlockPos b = floor(w, g.add(x, 4, z), 9); if (b == null || Math.abs(b.getY() - g.getY()) > 3) continue;
					double top = 2.7 * Math.exp(-Math.pow((d - rim) / (d < rim ? .9 : 1.25), 2)) * (turn < .75 ? .25 : 1) + r.nextDouble() * .5 - .35;
					if (d < n) w.setBlockState(b.down(), r.nextInt(4) == 0 ? soil : silk, net.minecraft.block.Block.NOTIFY_LISTENERS);
					for (int y = 0; b.getY() + y < g.getY() + top; y++) put(w, b.up(y), r.nextInt(7) == 0 ? crust : silk);
					BlockPos t = floor(w, b.up(5), 7); if (t == null) continue;
					if (d < rim - 1 && d > 1.2 && r.nextInt(3) == 0 || d > rim && d < rim + 2 && r.nextInt(6) == 0) put(w, t, Content.EGG_SAC.getDefaultState());
					else if (d > rim && d < rim + 2.4 && r.nextInt(5) == 0) put(w, t, web);
				}
				int claws = 5 + r.nextInt(3);
				for (int i = 0; i < claws; i++) { // horns of silk bending over the middle
					double a = open + (i + .5) * 6.283 / claws + r.nextGaussian() * .1, tall = 4.5 + r.nextDouble() * 2.5; BlockPos tip = null;
					for (double u = 0; u <= 1; u += .07) { double q = R + .6 - Math.pow(u, 2.2) * (R - .9); BlockPos p = BlockPos.ofFloored(g.getX() + .5 + Math.cos(a) * q, g.getY() + u * tall, g.getZ() + .5 + Math.sin(a) * q); put(w, p, u > .75 ? BiomeBlocks.get("silk_brick_wall").getDefaultState() : silk); if (u < .3) put(w, p.offset(Direction.fromHorizontalQuarterTurns(r.nextInt(4))), crust); tip = p; }
					if (tip != null) for (int k = 1; k <= 1 + r.nextInt(3); k++) put(w, tip.down(k), k == 1 && r.nextInt(3) == 0 ? Content.COCOON.getDefaultState() : web);
				}
				put(w, g, Content.BROOD_NEST.getDefaultState().with(dev.center.arachnophobia.SpiderBlocks.Nest.WHO, who));
				w.scheduleBlockTick(g, Content.BROOD_NEST, 40);
			}
			case MINE_DEN -> { // beside a drift: a hole in the wall, and they come out of it
				if (w.getChunk(o).getStructureReferences().keySet().stream().noneMatch(k -> k instanceof net.minecraft.world.gen.structure.MineshaftStructure)) return false;
				int x0 = o.getX() >> 4 << 4, z0 = o.getZ() >> 4 << 4; BlockPos m = null; BlockPos.Mutable p = new BlockPos.Mutable();
				for (int i = 0; i < 900 && m == null; i++) { BlockState t = w.getBlockState(p.set(x0 + r.nextInt(16), r.nextBetween(-50, 58), z0 + r.nextInt(16))); if (t.isOf(Blocks.RAIL) || t.isOf(Blocks.OAK_FENCE) || t.isOf(Blocks.DARK_OAK_FENCE) || t.isOf(Blocks.OAK_PLANKS)) m = p.toImmutable(); }
				if (m == null) return false; Direction d = Direction.fromHorizontalQuarterTurns(r.nextInt(4)); BlockPos c = m.offset(d, 5).up(1);
				for (int pass = 0; pass < 2; pass++) for (int x = -7; x <= 7; x++) for (int y = -3; y <= 5; y++) for (int z = -7; z <= 7; z++) {
					if (x * x / 42. + z * z / 42. + y * y / (y < 0 ? 8. : 20.) + r.nextDouble() * .12 > 1) continue; BlockState t = w.getBlockState(p.set(c.getX() + x, c.getY() + y, c.getZ() + z));
					if (pass == 0) { if (!t.getFluidState().isEmpty()) return false; } else if (t.isIn(net.minecraft.registry.tag.BlockTags.BASE_STONE_OVERWORLD) || t.isIn(net.minecraft.registry.tag.BlockTags.DIRT) || t.isOf(Blocks.GRAVEL) || t.isOf(Blocks.CALCITE)) w.setBlockState(p, Blocks.CAVE_AIR.getDefaultState(), 2);
				}
				return new Decor(Type.DEN).generate(new FeatureContext<>(ctx.getFeature(), w, ctx.getGenerator(), r, c, ctx.getConfig()));
			}
			case DEN -> { // silk on every wall, sacks on the floor, somebody's things in the corner
				BlockPos g = floor(w, o, 14); if (g == null || !w.getFluidState(g).isEmpty()) return false;
				double R = 7 + r.nextDouble() * 4, wob = r.nextDouble() * 6; int n = (int) Math.ceil(R), room = 0; BlockPos.Mutable p = new BlockPos.Mutable(), q = new BlockPos.Mutable();
				for (int x = -5; x <= 5; x++) for (int y = 0; y < 5; y++) for (int z = -5; z <= 5; z++) if (w.isAir(p.set(g.getX() + x, g.getY() + y, g.getZ() + z))) room++;
				if (room < 150) return false; // a crack, not a cave
				java.util.List<BlockPos> floor = new java.util.ArrayList<>(), roof = new java.util.ArrayList<>(), rim = new java.util.ArrayList<>();
				for (int x = -n; x <= n; x++) for (int z = -n; z <= n; z++) for (int y = -5; y <= 9; y++) {
					double d = Math.sqrt(x * x + z * z + y * y * 1.3) + Math.sin(x * .7 + wob) * .8 + Math.sin(z * .8 - wob) * .8; if (d > R) continue;
					p.set(g.getX() + x, g.getY() + y, g.getZ() + z); BlockState s = w.getBlockState(p); if (!s.isAir()) continue; int solid = 0;
					for (Direction k : Direction.values()) {
						q.set(p, k); BlockState t = w.getBlockState(q); if (!t.isSolidBlock(w, q) || t.hasBlockEntity()) continue; solid++;
						if (!t.isIn(net.minecraft.registry.tag.BlockTags.BASE_STONE_OVERWORLD) && !t.isIn(net.minecraft.registry.tag.BlockTags.DIRT) && !t.isOf(Blocks.GRAVEL) && !t.isIn(net.minecraft.registry.tag.BlockTags.BASE_STONE_NETHER)) continue;
						double h = r.nextDouble() + (d > R - 2 ? .45 : 0); if (h > 1) continue;
						w.setBlockState(q, (k == Direction.DOWN ? h < .30 ? silk : h < .62 ? Content.WEBBED_SOIL.getDefaultState() : Content.WEBBED_SILKSTONE.getDefaultState() : h < .22 ? silk : h < .7 ? Content.WEBBED_SILKSTONE.getDefaultState() : Content.SILKSTONE.getDefaultState()), 2);
					}
					if (solid == 0) continue; BlockPos at = p.toImmutable(); if (w.getBlockState(q.set(p, Direction.DOWN)).isSolidBlock(w, q)) floor.add(at); else if (w.getBlockState(q.set(p, Direction.UP)).isSolidBlock(w, q)) roof.add(at); else rim.add(at);
				}
				for (BlockPos b : rim) if (r.nextInt(3) == 0) put(w, b, dev.center.arachnophobia.Ware.web(w, b, r.nextDouble()));
				for (BlockPos b : roof) { int k = r.nextInt(14); if (k < 4) put(w, b, dev.center.arachnophobia.Ware.web(w, b, r.nextDouble())); else if (k == 4 && w.isAir(b.down()) && w.isAir(b.down(2))) { put(w, b, Blocks.CHAIN.getDefaultState()); put(w, b.down(), Content.COCOON.getDefaultState()); } else if (k == 5) put(w, b, Content.SILK_VINES.getDefaultState()); }
				BlockState clutch = dev.center.arachnophobia.Props.ALL.get("egg_clutch").getDefaultState(), skulls = dev.center.arachnophobia.Props.ALL.get("skull_pile").getDefaultState(); boolean chest = false;
				for (BlockPos b : floor) {
					double d = Math.sqrt(b.getSquaredDistance(g)); int k = r.nextInt(100); if (d < 1.5) continue;
					if (!chest && d > R * .5 && k < 12) { chest = true; w.setBlockState(b, dev.center.arachnophobia.Ware.CHESTS.get("cocoon_chest").getDefaultState().with(dev.center.arachnophobia.Ware.FACING, Direction.fromHorizontalQuarterTurns(r.nextInt(4))), 2); if (w.getBlockEntity(b) instanceof dev.center.arachnophobia.Ware.ChestEntity c0) c0.setLootTable(net.minecraft.registry.RegistryKey.of(net.minecraft.registry.RegistryKeys.LOOT_TABLE, dev.center.arachnophobia.Arachnophobia.id("chests/nest")), r.nextLong()); }
					else if (k < 11) put(w, b, Content.EGG_SAC.getDefaultState()); else if (k < 15) put(w, b, clutch); else if (k < 17) put(w, b, skulls); else if (k < 30) put(w, b, dev.center.arachnophobia.Ware.web(w, b, r.nextDouble())); else if (k < 32) put(w, b, dev.center.arachnophobia.Ware.ALL.get("web_snare").getDefaultState());
				}
				w.setBlockState(g, Content.BROOD_NEST.getDefaultState().with(dev.center.arachnophobia.SpiderBlocks.Nest.WHO, 0), 2); w.scheduleBlockTick(g, Content.BROOD_NEST, 40);
			}
			case CRYSTAL_CLUSTER -> {
				BlockPos g = floor(w, o, 12);
				if (g == null) return false;
				boolean big = r.nextInt(9) == 0;
				for (int n = 0; n < (big ? 5 : 3); n++) {
					double dx = r.nextGaussian() * .35, dz = r.nextGaussian() * .35;
					int h = (big ? 6 : 2) + r.nextInt(big ? 5 : 3);
					for (int i = -1; i < h; i++) {
						int rad = big && i < h * .4 ? 1 : 0;
						for (int x = -rad; x <= rad; x++) for (int z = -rad; z <= rad; z++) if (Math.abs(x) + Math.abs(z) <= rad) put(w, BlockPos.ofFloored(g.getX() + .5 + dx * i + x, g.getY() + i, g.getZ() + .5 + dz * i + z), Content.VENOM_CRYSTAL.getDefaultState());
					}
				}
			}
			case RIBS -> { // a ribcage of something that was bigger than you
				BlockPos g = floor(w, o, 12);
				if (g == null) return false;
				boolean ax = r.nextBoolean();
				for (int k = 0; k < 5; k++) for (int i = 0; i <= 16; i++) {
					double a = Math.PI * i / 16, rad = 5.2 - Math.abs(k - 2) * .8;
					if (r.nextInt(9) == 0) continue;
					int s = (int) Math.round(Math.cos(a) * rad), y = (int) Math.round(Math.sin(a) * rad * 1.15), z = (k - 2) * 3;
					put(w, g.add(ax ? s : z, y, ax ? z : s), Blocks.BONE_BLOCK.getDefaultState());
					if (y > 3 && r.nextInt(5) == 0) put(w, g.add(ax ? s : z, y - 1, ax ? z : s), web);
				}
				for (int z = -7; z <= 7; z++) put(w, g.add(ax ? 0 : z, 6, ax ? z : 0), Blocks.BONE_BLOCK.getDefaultState());
			}
			case WEB_TREE -> { // wraps whatever stands here in silk
				for (int i = 0; i < 150; i++) {
					BlockPos p = o.add((int) (r.nextGaussian() * 4), r.nextInt(14), (int) (r.nextGaussian() * 4));
					if (!w.isAir(p)) continue;
					int touch = 0;
					for (Direction d : Direction.values()) { BlockState q = w.getBlockState(p.offset(d)); if (q.isIn(net.minecraft.registry.tag.BlockTags.LOGS) || q.isIn(net.minecraft.registry.tag.BlockTags.LEAVES)) touch++; }
					if (touch > 0) put(w, p, r.nextInt(14) == 0 && w.getBlockState(p.up()).isSolidBlock(w, p.up()) ? Content.COCOON.getDefaultState() : web);
				}
			}
			case BONE_TREE -> { // bare ribs of wood that bend back towards the ground, red rags at the ends
				BlockPos g = ground(w, o);
				if (g == null) return false;
				int h = 5 + r.nextInt(4);
				for (int i = 1; i < h; i++) if (!free(w, g.up(i))) return false;
				for (int i = 0; i < h; i++) log(w, g.up(i), Content.BONEWOOD_LOG, Direction.Axis.Y);
				for (Direction d : Direction.Type.HORIZONTAL) if (r.nextInt(3) > 0) log(w, g.offset(d), Content.BONEWOOD_LOG, Direction.Axis.Y);
				double turn = r.nextDouble() * 6.28;
				int n = 4 + r.nextInt(3);
				for (int k = 0; k < n; k++) {
					double a = turn + k * 6.283 / n + r.nextGaussian() * .2, len = 3 + r.nextInt(3), up = h - 1 - r.nextInt(3);
					BlockPos tip = g;
					for (double u = 0; u <= 1; u += .12) {
						tip = BlockPos.ofFloored(g.getX() + .5 + Math.cos(a) * len * u, g.getY() + up + Math.sin(u * 2.5) * 2.4 - u * u * 1.6, g.getZ() + .5 + Math.sin(a) * len * u);
						log(w, tip, Content.BONEWOOD_LOG, Math.abs(Math.cos(a)) > Math.abs(Math.sin(a)) ? Direction.Axis.X : Direction.Axis.Z);
					}
					blob(w, r, tip, Content.BONEWOOD_LEAVES, 1.9, 1.3, 1);
					if (r.nextInt(3) == 0) put(w, tip.down(2), web);
				}
				blob(w, r, g.up(h), Content.BONEWOOD_LEAVES, 2.2, 1.5, 1);
			}
			case GLOAM_TREE -> { // crooked trunk, flat umbrellas of lilac leaves with silk hanging from the rims
				BlockPos g = ground(w, o);
				if (g == null) return false;
				int h = 6 + r.nextInt(6), room = 0;
				while (room < h + 2 && free(w, g.up(room))) room++;
				if (room < 6) return false;
				h = Math.min(h, room - 2);
				double x = 0, z = 0, a = r.nextDouble() * 6.28;
				boolean fat = h > 8;
				BlockPos top = g;
				for (int i = 0; i < h; i++) {
					top = BlockPos.ofFloored(g.getX() + .5 + x, g.getY() + i, g.getZ() + .5 + z);
					log(w, top, Content.GLOAMWOOD_LOG, Direction.Axis.Y);
					if (fat && i < h * .6) { log(w, top.east(), Content.GLOAMWOOD_LOG, Direction.Axis.Y); log(w, top.south(), Content.GLOAMWOOD_LOG, Direction.Axis.Y); log(w, top.east().south(), Content.GLOAMWOOD_LOG, Direction.Axis.Y); }
					if (i > 1) { x += Math.cos(a) * .34; z += Math.sin(a) * .34; a += r.nextGaussian() * .5; }
					if (i > 2 && i < h - 2 && r.nextInt(3) == 0) {
						double b = r.nextDouble() * 6.28; int len = 2 + r.nextInt(2);
						BlockPos e = top;
						for (int j = 1; j <= len; j++) { e = top.add((int) Math.round(Math.cos(b) * j), j / 2, (int) Math.round(Math.sin(b) * j)); log(w, e, Content.GLOAMWOOD_LOG, Math.abs(Math.cos(b)) > .7 ? Direction.Axis.X : Direction.Axis.Z); }
						umbrella(w, r, e.up(), 2.2);
					}
				}
				for (Direction d : Direction.Type.HORIZONTAL) if (r.nextBoolean()) log(w, g.offset(d), Content.GLOAMWOOD_LOG, Direction.Axis.Y);
				umbrella(w, r, top.up(), fat ? 4.4 : 3.3);
				if (fat) umbrella(w, r, top.up(2), 2.6);
			}
			case SILK_VINE_PATCH -> {
				for (int n = 0; n < 16; n++) {
					BlockPos p = o.add((int) (r.nextGaussian() * 3), 0, (int) (r.nextGaussian() * 3));
					if (!w.isAir(p)) continue;
					int up = 0;
					while (up < 12 && w.isAir(p.up())) { p = p.up(); up++; }
					if (up >= 12 || !w.getBlockState(p.up()).isSideSolidFullSquare(w, p.up(), Direction.DOWN)) continue;
					vine(w, r, p, 1 + r.nextInt(6));
				}
			}
			case SOIL_PATCH -> {
				for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) {
					if (x * x + z * z > 14 + r.nextInt(12)) continue;
					BlockPos p = floor(w, o.add(x, 3, z), 9);
					if (p == null) continue;
					w.setBlockState(p.down(), (r.nextInt(3) == 0 ? Content.WEBBED_SOIL : Content.WEB_GRASS).getDefaultState(), 2);
					if (r.nextInt(16) == 0) put(w, p, web);
				}
			}
		}
		return true;
	}

	private static boolean free(StructureWorldAccess w, BlockPos p) { BlockState s = w.getBlockState(p); return s.isAir() || s.isReplaceable() && s.getFluidState().isEmpty() || s.isIn(net.minecraft.registry.tag.BlockTags.LEAVES); }
	/** Earth or rock to root in; trees never grow from other trees. */
	private static BlockPos ground(StructureWorldAccess w, BlockPos o) {
		BlockPos g = floor(w, o, 12);
		if (g == null) return null;
		BlockState s = w.getBlockState(g.down());
		return s.isIn(net.minecraft.registry.tag.BlockTags.LOGS) || s.isOf(Content.SILK_BLOCK) || s.isOf(Content.COCOON) ? null : g;
	}
	private static void log(StructureWorldAccess w, BlockPos p, net.minecraft.block.Block b, Direction.Axis axis) { if (free(w, p) || w.getBlockState(p).getBlock() instanceof dev.center.arachnophobia.Ware.Web) w.setBlockState(p, b.getDefaultState().with(net.minecraft.block.PillarBlock.AXIS, axis), 2); }
	private static void leaf(StructureWorldAccess w, BlockPos p, net.minecraft.block.Block b, int distance) { if (w.isAir(p)) w.setBlockState(p, b.getDefaultState().with(net.minecraft.block.LeavesBlock.DISTANCE, Math.max(1, Math.min(6, distance))), 2); }
	private static void blob(StructureWorldAccess w, Random r, BlockPos c, net.minecraft.block.Block b, double rad, double high, int near) {
		int n = (int) Math.ceil(rad);
		for (int x = -n; x <= n; x++) for (int y = -n; y <= n; y++) for (int z = -n; z <= n; z++) {
			double d = (x * x + z * z) / (rad * rad) + y * y / (high * high);
			if (d <= 1 - r.nextDouble() * .35) leaf(w, c.add(x, y, z), b, Math.abs(x) + Math.abs(y) + Math.abs(z) + near);
		}
	}
	private static void umbrella(StructureWorldAccess w, Random r, BlockPos c, double rad) {
		int n = (int) Math.ceil(rad);
		for (int x = -n; x <= n; x++) for (int z = -n; z <= n; z++) {
			double d = Math.sqrt(x * x + z * z);
			if (d > rad - r.nextDouble() * .7) continue;
			boolean rim = d > rad - 1.3;
			BlockPos p = c.add(x, rim ? -1 : 0, z);
			leaf(w, p, Content.GLOAMWOOD_LEAVES, Math.abs(x) + Math.abs(z) + 1);
			if (d < rad * .55) leaf(w, p.up(), Content.GLOAMWOOD_LEAVES, Math.abs(x) + Math.abs(z) + 2);
			if (rim && r.nextInt(5) == 0) vine(w, r, p.down(), 1 + r.nextInt(3));
		}
	}
	private static void vine(StructureWorldAccess w, Random r, BlockPos p, int len) {
		for (int i = 0; i < len; i++) {
			if (!w.isAir(p.down(i))) return;
			if (i > 0) w.setBlockState(p.down(i - 1), Content.SILK_VINES.getDefaultState().with(dev.center.arachnophobia.SpiderBlocks.SilkVines.TIP, false), 2);
			w.setBlockState(p.down(i), Content.SILK_VINES.getDefaultState(), 2);
		}
	}

	private static BlockPos floor(StructureWorldAccess w, BlockPos p, int max) {
		for (int i = 0; i < max; i++) { if (!w.isAir(p) && !w.getBlockState(p).isReplaceable()) return null; if (w.getBlockState(p.down()).isSolidBlock(w, p.down())) return p; p = p.down(); }
		return null;
	}

	private static BlockPos ray(StructureWorldAccess w, BlockPos o, double x, double y, double z, int max) {
		BlockPos last = o;
		for (int i = 1; i <= max; i++) { BlockPos p = BlockPos.ofFloored(o.getX() + .5 + x * i, o.getY() + .5 + y * i, o.getZ() + .5 + z * i); if (!w.isAir(p)) return last; last = p; }
		return null;
	}
}
