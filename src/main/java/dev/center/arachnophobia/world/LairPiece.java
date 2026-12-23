package dev.center.arachnophobia.world;

import java.util.function.BiFunction;

import dev.center.arachnophobia.Arachnophobia;
import dev.center.arachnophobia.BiomeBlocks;
import dev.center.arachnophobia.Content;
import dev.center.arachnophobia.Critter;
import dev.center.arachnophobia.Kind;
import dev.center.arachnophobia.Materials;
import dev.center.arachnophobia.SpiderBlocks;
import dev.center.arachnophobia.SpiderMob;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CandleBlock;
import net.minecraft.block.LanternBlock;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.enums.SlabType;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootTable;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.state.property.Properties;
import net.minecraft.structure.StructureContext;
import net.minecraft.structure.StructurePiece;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.ChunkGenerator;

/** One room. Chunks may build it in any order, so every choice comes from the position hash, never from a shared random. */
public class LairPiece extends StructurePiece {
	public static final int ARENA = 0, HALL_X = 1, HALL_Z = 2, CRYPT = 3, NEST = 4, STAIRS = 5, LIBRARY = 6, PRISON = 7, FORGE = 8, TREASURY = 9, SHRINE = 10, GARDEN = 11, LARDER = 12, TRAPS = 13, WELL = 14, BARRACKS = 15, MINE = 16, THRONE = 17, ARMORY = 18, ALCHEMY = 19;
	private static final String[] LOOT = {"arena", null, null, "crypt", "nest", null, "library", "crypt", "forge", "treasury", "shrine", "garden", "larder", "traps", "well", "barracks", "mine", "throne", "armory", "alchemy"};
	private final String theme, kin;
	/** The eight newer stones borrow their people and customs from the older ones. */
	private static String kin(String t) { return switch (t) { case "rime" -> "crystal"; case "honey" -> "web"; case "tomb", "rust" -> "bone"; case "lunar" -> "end"; case "spore" -> "mire"; case "sang", "noct" -> "catacombs"; default -> t; }; }
	/** top: the surface for a stairwell; for a hall how far it goes down towards + (minus: towards -). */
	private final int kind, top;
	private final long seed;

	public LairPiece(String theme, int kind, int x, int y, int z, int sx, int sy, int sz, long seed, int top) {
		super(WorldGen.LAIR_PIECE, 0, new BlockBox(x, y, z, x + sx - 1, y + sy - 1, z + sz - 1));
		this.theme = theme; kin = kin(theme); this.kind = kind; this.seed = seed; this.top = top;
	}

	public LairPiece(StructureContext context, NbtCompound nbt) {
		super(WorldGen.LAIR_PIECE, nbt);
		theme = nbt.getString("Theme"); kin = kin(theme); kind = nbt.getInt("Room"); seed = nbt.getLong("Seed"); top = nbt.getInt("Top");
	}

	@Override protected void writeNbt(StructureContext context, NbtCompound nbt) { nbt.putString("Theme", theme); nbt.putInt("Room", kind); nbt.putLong("Seed", seed); nbt.putInt("Top", top); }

	private static double hash(long s, int x, int y, int z) {
		long h = s ^ x * 0x9E3779B97F4A7C15L ^ y * 0xC2B2AE3D27D4EB4FL ^ z * 0x165667B19E3779F9L;
		h ^= h >>> 32; h *= 0xD6E8FEB86659FD93L; h ^= h >>> 32; h *= 0xD6E8FEB86659FD93L; h ^= h >>> 32;
		return (h >>> 11) * 0x1.0p-53;
	}
	/** Smooth value noise, 0..1. */
	private double noise(double x, double y, double z) {
		int a = (int) Math.floor(x), b = (int) Math.floor(y), c = (int) Math.floor(z);
		double u = x - a, v = y - b, w = z - c, o = 0;
		u = u * u * (3 - 2 * u); v = v * v * (3 - 2 * v); w = w * w * (3 - 2 * w);
		for (int i = 0; i < 8; i++) o += hash(seed, a + (i & 1), b + (i >> 1 & 1), c + (i >> 2)) * ((i & 1) == 1 ? u : 1 - u) * ((i >> 1 & 1) == 1 ? v : 1 - v) * ((i >> 2) == 1 ? w : 1 - w);
		return o;
	}

	// ---- materials of the eight lairs

	private record Look(Block base, Block worn, Block plinth, Block trim, Block tile, Block tile2, Block pillar, Block lamp, Block stairs, Block slab, Block fence, Block rock, Block ore, Block soil, Block plant, Block plant2, Block planks) { }
	private Look look;
	private static Block b(String n) { return BiomeBlocks.get(n); }
	private Look look() { return look != null ? look : (look = make(theme)); }
	private static Look make(String theme) {
		String own = switch (theme) { case "sang" -> "blood_moss blood_soil blood_rose blood_grass bloodwood blood_lamp"; case "rime" -> "rime_moss rime_sand ice_bell frost_grass frostwood rime_lamp"; case "honey" -> "comb_moss wax_soil wax_flower honey_grass emberwood honey_lamp"; case "tomb" -> "grave_moss grave_soil mourning_lily grave_grass mournwood grave_lamp"; case "lunar" -> "lunar_moss lunar_dust moon_daisy lunar_grass palewood lunar_lamp"; case "noct" -> "noct_moss noct_soil night_allium night_grass nightwood noct_lamp"; case "rust" -> "rust_moss rust_sand rust_poppy rust_grass ironwood rust_lamp"; case "spore" -> "spore_moss spore_loam spore_cup spore_grass rotwood spore_lamp"; default -> null; };
		if (own != null) { String[] q = own.split(" "); String t = theme; Block ore = Materials.BLOCKS.get(switch (t) { case "sang" -> "bloodstone_ore"; case "rime", "lunar" -> "prismite_ore"; case "honey", "spore" -> "venomite_ore"; case "rust" -> "cinderite_ore"; case "noct" -> "voidsteel_ore"; default -> "moonsilver_ore"; });
			return new Look(b(t + "_bricks"), b("cracked_" + t + "_bricks"), b("polished_" + t), b("chiseled_" + t), b(t + "_tiles"), b("polished_" + t), b(t + "_pillar"), b(q[5]), b(t + "_brick_stairs"), b(t + "_brick_slab"), b(t + "_brick_wall"), b(t + "_rock"), ore, b(q[0]), b(q[2]), b(q[3]), b(q[4] + "_planks")); }
		return switch (theme) {
			case "nether" -> new Look(b("cinder_bricks"), b("cracked_cinder_bricks"), b("polished_cinder"), b("chiseled_cinder"), b("polished_cinder"), b("smoulder_stone"), b("cinder_pillar"), b("ember_lamp"), b("cinder_brick_stairs"), b("cinder_brick_slab"), b("cinder_brick_wall"), b("cinder_rock"), Materials.BLOCKS.get("cinderite_ore"), b("ember_moss"), b("fire_lily"), b("ash_grass"), b("emberwood_planks"));
			case "end" -> new Look(b("geode_bricks"), b("cracked_geode_bricks"), b("polished_geode"), b("chiseled_geode"), Blocks.OBSIDIAN, b("geode_tiles"), b("geode_pillar"), b("prism_lamp"), b("geode_brick_stairs"), b("geode_brick_slab"), b("geode_brick_wall"), Blocks.END_STONE, Materials.BLOCKS.get("voidsteel_ore"), b("crystal_moss"), b("star_tulip"), b("shard_grass"), b("shardwood_planks"));
			case "crystal" -> new Look(b("geode_bricks"), b("cracked_geode_bricks"), b("polished_geode"), b("chiseled_geode"), b("polished_geode"), b("geode_tiles"), b("geode_pillar"), b("prism_lamp"), b("geode_brick_stairs"), b("geode_brick_slab"), b("geode_brick_wall"), b("geode_rock"), Materials.BLOCKS.get("prismite_ore"), b("crystal_moss"), b("prism_orchid"), b("shard_grass"), b("shardwood_planks"));
			case "bone" -> new Look(b("fossil_bricks"), b("cracked_fossil_bricks"), b("polished_fossil"), b("chiseled_fossil"), b("bone_tiles"), b("polished_fossil"), b("fossil_pillar"), b("marrow_lamp"), b("fossil_brick_stairs"), b("fossil_brick_slab"), b("fossil_brick_wall"), b("fossil_rock"), Materials.BLOCKS.get("bloodstone_ore"), b("marrow_moss"), b("marrow_tulip"), b("dry_grass"), Content.BONEWOOD_PLANKS);
			case "mire" -> new Look(b("mire_bricks"), b("cracked_mire_bricks"), b("polished_mire"), b("chiseled_mire"), b("polished_mire"), b("mire_bricks"), b("mire_pillar"), b("mire_lamp"), b("mire_brick_stairs"), b("mire_brick_slab"), b("mire_brick_wall"), b("mire_rock"), Materials.BLOCKS.get("venomite_ore"), b("mire_moss"), b("bog_orchid"), b("mire_grass"), b("rotwood_planks"));
			case "web" -> new Look(b("silkstone_bricks"), b("cracked_silkstone_bricks"), b("polished_silkstone"), b("chiseled_silkstone"), b("silkstone_tiles"), b("silk_bricks"), b("silk_pillar"), b("silk_lamp"), b("silkstone_brick_stairs"), b("silkstone_brick_slab"), b("silkstone_brick_wall"), Content.SILKSTONE, Materials.BLOCKS.get("arachnite_ore"), Content.WEB_GRASS, Content.WIDOW_ROSE, Content.GLOOM_GRASS, Content.GLOAMWOOD_PLANKS);
			case "sleeper" -> new Look(Content.SILKSTONE, Content.WEBBED_SILKSTONE, Content.SILKSTONE, Content.SILKSTONE, Content.WEB_GRASS, Content.WEBBED_SOIL, b("silkstone_brick_wall"), Content.VENOM_LAMP, b("silkstone_brick_stairs"), b("silkstone_brick_slab"), b("silkstone_brick_wall"), Content.SILKSTONE, Materials.BLOCKS.get("arachnite_ore"), Content.WEB_GRASS, Content.MOON_BELLS, Content.GLOOM_GRASS, Content.GLOAMWOOD_PLANKS);
			default -> new Look(Content.CHITIN_BRICKS, Content.CRACKED_CHITIN_BRICKS, Blocks.POLISHED_DEEPSLATE, Content.CHISELED_CHITIN, Blocks.DEEPSLATE_TILES, Content.CHITIN_BRICKS, Content.CHITIN_PILLAR, Content.VENOM_LAMP, Content.CHITIN_BRICK_STAIRS, Content.CHITIN_BRICK_SLAB, Content.CHITIN_BRICK_WALL, Blocks.DEEPSLATE, Materials.BLOCKS.get("moonsilver_ore"), Content.WEB_GRASS, Content.WIDOW_ROSE, Content.WEB_FERN, Content.BONEWOOD_PLANKS);
		};
	}
	private static BlockState ware(String n) { return dev.center.arachnophobia.Ware.ALL.get(n).getDefaultState(); }
	private boolean cave() { return kin.equals("sleeper"); }
	private BlockState wall(int x, int y, int z, int up) {
		Look l = look();
		double age = noise(x * .34, y * .34, z * .34);
		if (cave()) return (age > .80 ? Content.VENOM_CRYSTAL : age > .60 ? l.worn : age < .24 ? Blocks.TUFF : l.base).getDefaultState();
		if (up == 1) return l.plinth.getDefaultState();
		if (up == 2 && Math.floorMod(x + z, 7) == 0) return Content.SKULL_WALL.getDefaultState();
		if (up == 4) return l.trim.getDefaultState();
		if (age < .17) return l.rock.getDefaultState();
		return (age > .66 ? l.worn : l.base).getDefaultState();
	}
	private BlockState lamp() { return look().lamp.getDefaultState(); }
	private static final BlockState AIR = Blocks.CAVE_AIR.getDefaultState(), WEB = Blocks.COBWEB.getDefaultState();
	private BlockState web(BlockState s, int x, int y, int z) { return s != null && s.isOf(Blocks.COBWEB) ? dev.center.arachnophobia.Ware.web(kin, hash(seed, x, y + 7, z)) : s; }

	@Override
	public void generate(StructureWorldAccess w, StructureAccessor accessor, ChunkGenerator generator, Random random, BlockBox chunk, ChunkPos chunkPos, BlockPos pivot) {
		BlockBox b = getBoundingBox();
		int cx = (b.getMinX() + b.getMaxX()) / 2, cz = (b.getMinZ() + b.getMaxZ()) / 2, y0 = b.getMinY(), hx = (b.getMaxX() - b.getMinX()) / 2, hy = b.getMaxY() - y0;
		BlockPos.Mutable p = new BlockPos.Mutable();
		for (int x = Math.max(b.getMinX(), chunk.getMinX()); x <= Math.min(b.getMaxX(), chunk.getMaxX()); x++)
			for (int z = Math.max(b.getMinZ(), chunk.getMinZ()); z <= Math.min(b.getMaxZ(), chunk.getMaxZ()); z++)
				for (int y = Math.max(y0, w.getBottomY() + 1); y <= b.getMaxY(); y++) {
					p.set(x, y, z);
					int dx = x - cx, dz = z - cz, up = y - y0;
					double h = hash(seed, x, y, z), n = noise(x * .23, y * .23, z * .23);
					BlockState s = switch (kind) {
						case ARENA -> arena(x, y, z, dx, dz, up, hx, hy, h, n);
						case HALL_X, HALL_Z -> hall(w, p, b, x, y, z, dx, dz, h, n);
						case STAIRS -> stairwell(x, y, z, dx, dz, up, n, h);
						default -> kind >= Halls.FIRST ? great(w, p, x, y, z, dx, dz, up - top, hx, hy - top) : room(w, p, x, y, z, dx, dz, up, hx, hy, h, n);
					};
					if (s == null) continue; // the terrain stays
					if (s == AIR && kind != HALL_X && kind != HALL_Z && kind != STAIRS && kind < Halls.FIRST && !cave()) s = dress(dx, up, dz, hx, hy, cx, y0, cz);
					s = web(s, x, y, z); w.setBlockState(p, s, Block.NOTIFY_LISTENERS);
					if (s.isOf(Content.BROOD_NEST)) w.scheduleBlockTick(p.toImmutable(), Content.BROOD_NEST, 40);
					if (!s.getFluidState().isEmpty()) w.scheduleFluidTick(p.toImmutable(), s.getFluidState().getFluid(), 0);
					if (s.getBlock() instanceof net.minecraft.block.PaneBlock || s.getBlock() instanceof net.minecraft.block.WallBlock || s.getBlock() instanceof net.minecraft.block.FenceBlock) w.getChunk(p).markBlockForPostProcessing(p);
				}
		inhabit(w, chunk, cx, y0 + 1, cz, hx, hy);
	}

	private static String zone(int kind) { return switch (kind) { case CRYPT -> "crypt"; case NEST, WELL -> "web"; case LIBRARY, THRONE -> "books"; case PRISON, TRAPS -> "jail"; case FORGE -> "forge"; case TREASURY -> "vault"; case SHRINE -> "altar"; case GARDEN -> "garden"; case LARDER -> "larder"; case BARRACKS, ARMORY -> "camp"; case MINE -> "mine"; case ALCHEMY -> "lab"; default -> "arena"; }; }
	/** Something of the room's own on an empty place. Doorways are not known here, so the middle of every wall counts as open. */
	private BlockState dress(int dx, int up, int dz, int hx, int hy, int cx, int y0, int cz) {
		int near = Math.min(Math.abs(dx), Math.abs(dz));
		if (up < 1 || near <= 1 && up < 5 || kind != ARENA && Math.abs(dx) <= 2 && Math.abs(dz) <= 2 && up < 4) return AIR;
		int e = hx - 1; // chests of the room
		if (kind != ARENA && up <= 2 && (Math.abs(dx) >= e - 1 && Math.abs(dz - 2) <= 1 || Math.abs(dz) >= e - 1 && Math.abs(dx + 2) <= 1 || kind == THRONE && dz < -hx + 4 || (kind == ARMORY || kind == BARRACKS) && Math.abs(Math.abs(dx) - 3) <= 1 && Math.abs(Math.abs(dz) - 3) <= 1)) return AIR;
		if (kind == ARENA && up <= 2 && (Math.abs(Math.abs(dx) - hx + 6) <= 1 && Math.abs(dz) <= 1 || Math.abs(Math.abs(dz) - hx + 6) <= 1 && Math.abs(dx) <= 1)) return AIR;
		String s = Dress.at((a, b, c) -> sketch(a, b, c, hx, hy, cx, y0, cz), dx, up, dz, zone(kind), seed);
		return s == null ? AIR : Colossus.state(s);
	}
	private String sketch(int dx, int up, int dz, int H, int hy, int cx, int y0, int cz) {
		int ax = Math.abs(dx), az = Math.abs(dz), far = Math.max(ax, az), near = Math.min(ax, az), x = cx + dx, y = y0 + up, z = cz + dz;
		if (far > H || up < 0 || up > hy) return "x";
		double h = hash(seed, x, y, z), n = noise(x * .23, y * .23, z * .23); BlockState s;
		if (kind == ARENA) s = arena(x, y, z, dx, dz, up, H, hy, h, n);
		else if (up == 0) s = ground(x, z, ax, az, far, H, h);
		else if (far == H || up == hy) return far == H && near <= 2 && up <= 6 ? "x" : "full";
		else { s = furnish(dx, dz, ax, az, far, near, up, H, hy, h, n); if (s == null && ax == H - 3 && az == H - 3 && kind != GARDEN && kind != WELL && kind != PRISON && kind != MINE) return "full"; }
		return s == null ? kind == ARENA ? "x" : "air" : s.isAir() ? "air" : s.isOpaqueFullCube() ? "full" : "x";
	}

	private BlockState great(StructureWorldAccess w, BlockPos p, int x, int y, int z, int dx, int dz, int up, int H, int hy) {
		String s = Halls.at(kind, dx, up, dz, H, hy, top, seed);
		if ((Math.max(Math.abs(dx), Math.abs(dz)) == H || up == hy) && !s.equals("air") && w.getBlockState(p).isOf(Blocks.CAVE_AIR)) return null;
		if (s.charAt(0) != '@') return Colossus.state(s);
		Look l = look(); int b = s.indexOf('['); String n = b < 0 ? s : s.substring(0, b);
		return switch (n) {
			case "@trim" -> l.trim.getDefaultState(); case "@tile" -> floor(x, z, 2, 9, false); case "@tile2" -> l.tile2.getDefaultState(); case "@pillar" -> l.pillar.getDefaultState(); case "@lamp" -> lamp();
			case "@slab" -> b < 0 ? l.slab.getDefaultState() : l.slab.getDefaultState().with(SlabBlock.TYPE, SlabType.TOP);
			case "@log" -> tree(l, true); case "@leaf" -> leaf(l); case "@soil" -> l.soil.getDefaultState(); case "@moss" -> !kin.equals(theme) ? l.soil.getDefaultState() : b(kin.equals("mire") ? "mire_moss" : kin.equals("nether") ? "ember_moss" : kin.equals("bone") ? "marrow_moss" : "dusk_moss").getDefaultState();
			case "@flower" -> l.plant.getDefaultState(); case "@grass" -> l.plant2.getDefaultState();
			case "@spikes" -> ware(switch (kin) { case "nether" -> "obsidian_spikes"; case "bone" -> "bone_spikes"; case "end", "crystal" -> "geode_spikes"; case "mire", "web", "sleeper" -> "thorn_spikes"; default -> "iron_spikes"; });
			case "@spikefloor" -> ware(switch (kin) { case "nether" -> "ember_spike_floor"; case "bone" -> "bone_spike_floor"; case "end", "crystal" -> "geode_spike_floor"; default -> "spike_floor"; });
			case "@crumble" -> ware(kin.equals("nether") ? "crumbling_cinder" : kin.equals("bone") ? "crumbling_bone" : "crumbling_bricks"); case "@fence" -> l.fence.getDefaultState(); case "@rock" -> l.rock.getDefaultState(); case "@plant" -> l.soil == null || l.plant2 == null ? AIR : Blocks.DECORATED_POT.getDefaultState();
			case "@planks" -> (l.planks == null ? l.tile2 : l.planks).getDefaultState(); case "@nest" -> nest(); case "@base" -> l.base.getDefaultState();
			case "@stairs" -> l.stairs.getDefaultState().with(StairsBlock.FACING, Direction.byName(s.substring(s.indexOf('=') + 1, s.length() - 1)));
			default -> wall(x, y, z, 3);
		};
	}

	private BlockState arena(int x, int y, int z, int dx, int dz, int up, int hx, int hy, double h, double n) {
		Look l = look();
		double r = Math.sqrt(dx * dx + dz * dz), R = hx - 1.5 + (cave() ? (n - .5) * 5 : 0), dome = up <= 0 ? -1 : (up - 1) / (double) (hy - 2);
		double wallR = R * Math.sqrt(Math.max(0, 1 - Math.pow(Math.max(0, dome * 1.25 - .25), 2)));
		BlockState s = null;
		if (up <= 0 && r < R + 1) s = floor(x, z, r, R, true);
		else if (up > 0 && up < hy && r < wallR) {
			s = AIR;
			double turn = Math.toDegrees(Math.atan2(dz, dx));
			boolean pillar = !cave() && Math.abs(r - R * .74) < 1.3 && Math.floorMod((int) Math.round(turn) + 11, 45) < 9;
			if (pillar) s = up == 4 && h < .5 ? lamp() : up == 1 ? l.plinth.getDefaultState() : l.pillar.getDefaultState();
			else if (!cave() && up == 1 && r > R * .86 && r < R - .4 && Math.floorMod((int) Math.round(turn) + 22, 90) > 24) s = l.stairs.getDefaultState().with(StairsBlock.FACING, Direction.getFacing(dx, 0, dz)); // benches for those who came to watch
			else if (!cave() && up == 1 && r > 5.5 && r < 6.6 && h < .55) s = Blocks.CANDLE.getDefaultState().with(CandleBlock.CANDLES, 1 + (int) (h * 7)).with(CandleBlock.LIT, true);
			else if (!cave() && Math.abs(r - R * .5) < .7 && Math.floorMod((int) Math.round(turn), 60) < 5 && up > hy * .45) s = up == (int) (hy * .45) + 1 ? Blocks.SOUL_LANTERN.getDefaultState().with(LanternBlock.HANGING, true) : Blocks.CHAIN.getDefaultState();
			else if (r > wallR - 1.6 && n > .78 && h < .45) s = WEB;
			else if (up > hy * .62 && n > .82 && h < .4) s = WEB;
			else if (up == 1 && r > 7 && h > .985) s = h > .993 ? Blocks.SKELETON_SKULL.getDefaultState() : Blocks.BONE_BLOCK.getDefaultState();
			else if (up == 1 && cave() && n > .80) s = Content.VENOM_CRYSTAL.getDefaultState();
		} else if (up > 0 && r < wallR + 1.8) s = up > 1 && h < .02 ? lamp() : wall(x, y, z, up);
		if (!cave()) {
			if (dx == 0 && dz == 0) s = up == 1 ? altar() : up == 0 ? l.trim.getDefaultState() : up < 6 ? AIR : s;
			if (up == 0 && r < 4.5 && r > 3) s = lamp();
		}
		return s;
	}

	/** Straight, or a flight of steps; ribs of stone, niches with candles, rubble, now and then an eye in the floor. */
	private BlockState hall(StructureWorldAccess w, BlockPos p, BlockBox b, int x, int y, int z, int dx, int dz, double h, double n) {
		Look l = look();
		boolean ax = kind == HALL_X;
		int side = Math.abs(ax ? dz : dx), along = ax ? x : z, from = along - (ax ? b.getMinX() : b.getMinZ()), len = ax ? b.getMaxX() - b.getMinX() : b.getMaxZ() - b.getMinZ();
		int drop = Math.abs(top), start = Math.max(1, (len - drop) / 2), t = Math.max(0, Math.min(drop, from - start)); // how many steps are behind
		int level = top >= 0 ? drop - t : t, up = y - b.getMinY() - level;
		boolean step = drop > 0 && from > start && from <= start + drop;
		BlockState s = null;
		int rib = Math.floorMod(along, 6), style = (int) (hash(seed, 1, 7, 1) * 4); // 1: robed, 2: overgrown with silk, 3: lit from the floor
		boolean inside = side <= 2 && up >= 1 && up <= 4 + (side < 2 ? 1 : 0) - (n > .7 ? 1 : 0);
		if (inside) {
			if (step && up == 1) s = l.stairs.getDefaultState().with(StairsBlock.FACING, ax ? (top >= 0 ? Direction.WEST : Direction.EAST) : top >= 0 ? Direction.NORTH : Direction.SOUTH);
			else if (rib == 0 && side == 2 && !step) s = l.pillar.getDefaultState();
			else if (rib == 0 && up == 5) s = l.trim.getDefaultState();
			else if (style == 1 && up == 1 && side <= 1 && !step && drop == 0) s = Blocks.RED_CARPET.getDefaultState();
			else if (style == 2 && n > .5 && side == 2 && up < 4 && h < .5) s = Content.SILK_BLOCK.getDefaultState();
			else if (style == 2 && up == 4 && h < .12) s = Content.COCOON.getDefaultState();
			else if (rib == 3 && side == 0 && up == 5 - (n > .7 ? 1 : 0) && h < .55) s = Blocks.LANTERN.getDefaultState().with(LanternBlock.HANGING, true);
			else if (rib == 3 && side == 2 && up == 3 && !step && drop == 0 && style != 3 && hash(seed, x, 9, z) < .5) s = Colossus.state("bone_sconce[facing=" + (ax ? dz > 0 ? "north" : "south" : dx > 0 ? "west" : "east") + "]");
			else if (up == 1 && side == 2 && rib != 3 && h > .90 && !step && drop == 0) s = Colossus.state((h > .98 ? "standing_coffin" : h > .96 ? "skull_pile" : h > .94 ? "tall_urn" : h > .92 ? "book_pile" : "urn") + "[facing=" + (ax ? dz > 0 ? "north" : "south" : dx > 0 ? "west" : "east") + "]");
			else if (up == 1 && side == 2 && h < .16 && !step) s = h < .05 ? Blocks.CANDLE.getDefaultState().with(CandleBlock.CANDLES, 3).with(CandleBlock.LIT, true) : h < .09 ? l.slab.getDefaultState() : h < .12 ? Blocks.SKELETON_SKULL.getDefaultState() : Blocks.DECORATED_POT.getDefaultState();
			else if (style != 1 && drop == 0 && up == 5 && side == 0 && rib == 0 && from > 3 && from < len - 3 && hash(seed, along, 3, 3) < .4) s = ware("swinging_blade").with(Properties.HORIZONTAL_FACING, ax ? Direction.EAST : Direction.NORTH);
			else if (up == 1 && side < 2 && !step && drop == 0 && h > .9875) s = ware(h > .994 ? "doom_rune" : "web_snare");
			else s = n > .82 && up > 2 && h < .38 ? WEB : AIR;
		} else if (up == 0 && side <= 2) {
			s = style == 3 && rib == 3 && side == 2 ? lamp() : side < 2 && h < .034 && !step && from > 2 && from < len - 2 ? (h < .012 ? Content.TRAP_TILE.getDefaultState() : h < .026 ? ware(kin.equals("nether") ? "ember_spike_floor" : kin.equals("bone") ? "bone_spike_floor" : kin.equals("end") || kin.equals("crystal") ? "geode_spike_floor" : "spike_floor") : ware("crumbling_bricks")) : floor(x, z, side, 4, false);
		} else if (side <= 3 && up >= -1 && up <= 6) {
			boolean niche = side == 3 && rib == 3 && !step && (up == 2 || up == 3);
			s = style == 1 && side == 3 && rib == 0 && (up == 2 || up == 3 || up == 4) ? b("crimson_silk").getDefaultState() : niche ? up == 2 ? (h < .35 ? Blocks.SKELETON_SKULL.getDefaultState() : h < .6 ? Blocks.CANDLE.getDefaultState().with(CandleBlock.CANDLES, 2).with(CandleBlock.LIT, true) : AIR) : AIR : wall(x, y, z, up);
			if (niche && w.getBlockState(p).isOf(Blocks.CAVE_AIR)) return null;
		}
		if (s != null && !inside && up != 0 && w.getBlockState(p).isOf(Blocks.CAVE_AIR)) return null; // do not wall off a room built before
		return s;
	}

	/** A square stairwell winding up to the daylight. */
	private BlockState stairwell(int x, int y, int z, int dx, int dz, int up, double n, double h) {
		Look l = look();
		int side = Math.max(Math.abs(dx), Math.abs(dz));
		if (up == 0) return null;
		if (y > top) return side == 4 && (y == top + 1 || h < .3 && y < top + 4) ? wall(x, y, z, 9) : side < 4 ? AIR : null;
		int turn = side == 0 ? -1 : step(dx, dz);
		if (up < 6 && side == 4 && (Math.abs(dx) < 2 || Math.abs(dz) < 2)) return up < 4 ? AIR : null;
		if (side == 4) return Math.floorMod(up, 9) == 6 && (dx == 0 || dz == 0) ? lamp() : wall(x, y, z, up);
		if (side <= 1) return l.pillar.getDefaultState();
		int at = Math.floorMod(up - 1 - turn, 16);
		return at == 0 ? l.base.getDefaultState() : at > 11 && n > .7 ? WEB : AIR;
	}

	/** Sixteen steps per turn around the core. */
	private static int step(int dx, int dz) { return Math.floorMod((int) Math.floor((Math.atan2(dz, dx) / Math.PI + 1) * 8), 16); }

	/** r: distance from the middle of the room or hall, R: its half size. */
	private BlockState floor(int x, int z, double r, double R, boolean round) {
		Look l = look();
		double age = noise(x * .21, 40, z * .21);
		if (cave()) return (age > .72 ? l.tile2 : age < .2 ? Content.SILKSTONE : l.tile).getDefaultState();
		if (age > .80) return l.soil.getDefaultState(); // earth breaking through in a few places
		if (round) {
			BlockBox b = getBoundingBox();
			int dx = Math.abs(x - (b.getMinX() + b.getMaxX()) / 2), dz = Math.abs(z - (b.getMinZ() + b.getMaxZ()) / 2);
			boolean ring = Math.abs(r - R * .74) < 1.6 || Math.abs(r - R * .42) < .55, spoke = r > 4 && (dx < 1 || dz < 1 || Math.abs(dx - dz) < 1);
			return (ring || spoke ? l.tile2 : l.tile).getDefaultState();
		}
		return (r < 1.5 || r > R - 1 ? l.tile2 : l.tile).getDefaultState();
	}

	// ---- rooms

	private BlockState room(StructureWorldAccess w, BlockPos p, int x, int y, int z, int dx, int dz, int up, int H, int hy, double h, double n) {
		int ax = Math.abs(dx), az = Math.abs(dz), far = Math.max(ax, az), near = Math.min(ax, az);
		if (far == H || up == 0 || up == hy) {
			if (up == 0) return ground(x, z, ax, az, far, H, h);
			if (w.getBlockState(p).isOf(Blocks.CAVE_AIR)) return null;
			return kind == MINE && far == H && up > 0 && up < hy ? (h < .10 ? look().ore : look().rock).getDefaultState() : up == hy && near < 2 && far < 2 && kind != MINE ? look().trim.getDefaultState() : wall(x, y, z, up);
		}
		BlockState s = furnish(dx, dz, ax, az, far, near, up, H, hy, h, n);
		if (s != null) return s;
		if (ax == H - 3 && az == H - 3 && kind != GARDEN && kind != WELL && kind != PRISON && kind != MINE) return up == 3 ? lamp() : up == 1 ? look().plinth.getDefaultState() : look().pillar.getDefaultState();
		if (n > (kind == NEST ? .74 : .86) && h < .33 && !(near <= 1 && up < 3)) return WEB;
		return AIR;
	}

	private BlockState ground(int x, int z, int ax, int az, int far, int H, double h) {
		Look l = look();
		return switch (kind) {
			case GARDEN -> far >= H - 1 || Math.min(ax, az) == 0 ? l.tile.getDefaultState() : ax == az && ax == H - 4 ? lamp() : l.soil.getDefaultState();
			case WELL -> far <= 3 ? l.plinth.getDefaultState() : floor(x, z, far, H, false);
			case TRAPS -> far < H - 1 && (ax + az) % 2 == 0 && h < .5 && far > 0 ? h < .16 ? Content.TRAP_TILE.getDefaultState() : h < .4 ? ware(kin.equals("nether") ? "ember_spike_floor" : kin.equals("bone") ? "bone_spike_floor" : "spike_floor") : ware("flame_vent") : ((ax + az) % 2 == 0 ? l.tile2 : l.tile).getDefaultState();
			case MINE -> (h < .3 ? l.soil : l.rock).getDefaultState();
			case SHRINE -> { double r = Math.hypot(ax, az); yield Math.abs(r - 4.5) < .6 ? l.trim.getDefaultState() : (Math.abs(r - 2.5) < .6 ? l.tile2 : l.tile).getDefaultState(); }
			case FORGE -> (ax + az) % 3 == 0 ? l.tile2.getDefaultState() : l.tile.getDefaultState();
			default -> floor(x, z, far, H, false);
		};
	}

	private static BlockState facing(Block b, int dx, int dz) { Direction in = Math.abs(dx) >= Math.abs(dz) ? (dx > 0 ? Direction.WEST : Direction.EAST) : dz > 0 ? Direction.NORTH : Direction.SOUTH; return b.getDefaultState().with(Properties.HORIZONTAL_FACING, in); }
	private static BlockState candles(double h) { return Blocks.CANDLE.getDefaultState().with(CandleBlock.CANDLES, 1 + (int) (h * 97) % 4).with(CandleBlock.LIT, true); }
	private static BlockState hang(int up, int from, int hy, Block lantern) { return up == from ? lantern.getDefaultState().with(LanternBlock.HANGING, true) : up > from && up < hy ? Blocks.CHAIN.getDefaultState() : null; }

	/** null: nothing of this room stands here. near: distance to the nearest axis, the axes themselves stay free, doors open there. */
	private BlockState furnish(int dx, int dz, int ax, int az, int far, int near, int up, int H, int hy, double h, double n) {
		Look l = look();
		boolean edge = far == H - 1 && near > 1, corner = ax == H - 1 && az == H - 1;
		switch (kind) {
			case CRYPT -> { // coffins in the walls, a row of tombs
				if (edge && Math.floorMod(dx + dz, 3) != 0) { if (up == 1) return (h < .4 ? Blocks.BONE_BLOCK : l.slab).getDefaultState(); if (up == 2) return h < .22 ? Blocks.SKELETON_SKULL.getDefaultState() : h < .4 ? candles(h) : null; }
				if (ax == 3 && (az == 3 || az == 4) && up == 1) return l.slab.getDefaultState().with(SlabBlock.TYPE, SlabType.DOUBLE);
				if (ax == 3 && (az == 3 || az == 4) && up == 2) return az == 4 && h < .5 ? Blocks.SKELETON_SKULL.getDefaultState() : l.slab.getDefaultState();
				if (up == hy - 1 && h < .05) return Content.COCOON.getDefaultState();
			}
			case NEST -> {
				if (up == 1 && h < .11 && far > 1) return Content.EGG_SAC.getDefaultState();
				if (up == 2 && corner || corner && up == 1) return Content.SILK_BLOCK.getDefaultState();
				if (far == H - 1 && near > 2 && up < 4 && n > .5) return Content.SILK_BLOCK.getDefaultState();
				if (up == hy - 1 && h < .09) return Content.COCOON.getDefaultState();
				if (ax == 3 && az == 3 && up == 1 && dx > 0 && dz > 0) return nest();
			}
			case LIBRARY -> {
				if (edge && up < Math.min(6, hy)) return up == 3 && h < .12 ? Blocks.CHISELED_BOOKSHELF.getDefaultState() : h > .93 ? WEB : up == 5 ? l.slab.getDefaultState() : Blocks.BOOKSHELF.getDefaultState();
				if (ax == 3 && az >= 3 && az <= H - 3 && up < 4) return up == 3 && h < .3 ? candles(h) : up == 3 ? l.slab.getDefaultState() : Blocks.BOOKSHELF.getDefaultState();
				if (dx == 2 && dz == 0 && up == 1) return facing(Blocks.LECTERN, 1, 0);
				if (far <= 1 && up == 1) return b("crimson_silk") == null ? null : Blocks.RED_CARPET.getDefaultState();
				if (ax == 0 && az == 3) return hang(up, hy - 2, hy, Blocks.LANTERN);
				if (up == 1 && h < .05 && far < H - 2) return Blocks.DECORATED_POT.getDefaultState();
			}
			case PRISON -> { // four cells
				boolean bars = (ax == 3 && az >= 3 || az == 3 && ax >= 3) && up < 5;
				if (bars) return up == 4 ? l.trim.getDefaultState() : ax == 3 && az == 3 ? l.pillar.getDefaultState() : ax == 3 && az == 5 && dx * dz > 0 && up < 3 ? null : Blocks.IRON_BARS.getDefaultState();
				if (ax > 3 && az > 3) {
					if (up == 1) return h < .10 ? Blocks.SKELETON_SKULL.getDefaultState() : h < .2 ? Blocks.BONE_BLOCK.getDefaultState() : h < .34 ? Blocks.HAY_BLOCK.getDefaultState() : dx > 0 && dz > 0 && ax == 5 && az == 5 ? nest() : corner ? Blocks.CAULDRON.getDefaultState() : null;
					if (up > 3 && h < .12) return Blocks.CHAIN.getDefaultState();
					if (up == 3 && ax == 4 && az == 4 && h < .6) return Content.COCOON.getDefaultState();
				}
				if (ax == 0 && az == 2) return hang(up, hy - 3, hy, Blocks.SOUL_LANTERN);
			}
			case FORGE -> {
				if (ax >= H - 3 && az >= H - 3) { boolean rim = ax == H - 3 || az == H - 3; if (dx * dz > 0) return up == 1 ? (rim ? l.plinth : Blocks.LAVA).getDefaultState() : up == hy - 1 && !rim ? l.fence.getDefaultState() : null; if (rim) return null; return up == 1 ? Blocks.COAL_BLOCK.getDefaultState() : up == 2 && h < .5 ? Blocks.COAL_BLOCK.getDefaultState() : null; }
				if (edge && up == 1) return h < .22 ? facing(Blocks.BLAST_FURNACE, dx, dz) : h < .38 ? facing(Blocks.DAMAGED_ANVIL, dz, dx) : h < .5 ? Blocks.SMITHING_TABLE.getDefaultState() : h < .62 ? Blocks.BARREL.getDefaultState() : h < .70 ? Blocks.CAULDRON.getDefaultState() : h < .78 ? l.ore.getDefaultState() : null;
				if (edge && up == 2 && h < .10) return l.ore.getDefaultState();
				if (up >= hy - 2 && h < .05) return Blocks.CHAIN.getDefaultState();
				if (ax == 2 && az == 2 && dx * dz < 0 && up == 1) return facing(Blocks.ANVIL, dx, dz);
			}
			case TREASURY -> {
				if (far <= 1) { if (up == 1) return dx == 0 && dz == 0 ? l.trim.getDefaultState() : l.stairs.getDefaultState().with(StairsBlock.FACING, near == 1 ? (dx > 0 ? Direction.WEST : Direction.EAST) : ax > az ? (dx > 0 ? Direction.WEST : Direction.EAST) : dz > 0 ? Direction.NORTH : Direction.SOUTH); if (up == 2 && far == 0) return Materials.SEALED_CHEST.getDefaultState(); }
				if (far == 0) return hang(up, hy - 2, hy, Blocks.LANTERN);
				double heap = 3.2 - Math.hypot(ax - (H - 1), az - (H - 1)) * .85 + (h - .5);
				if (near > 2 && up < heap) return h < .12 ? Blocks.GOLD_BLOCK.getDefaultState() : h < .5 ? Blocks.RAW_GOLD_BLOCK.getDefaultState() : h < .62 ? Blocks.GILDED_BLACKSTONE.getDefaultState() : h < .70 ? Materials.BLOCKS.get("moonsilver_block").getDefaultState() : l.rock.getDefaultState();
				if (up == 1 && edge && h < .4) return h < .25 ? Blocks.DECORATED_POT.getDefaultState() : candles(h);
			}
			case SHRINE -> { // an idol of her on a dais
				double r = Math.hypot(dx, dz);
				if (dz == -H + 3 || dz == -H + 4 || dz == -H + 2) {
					int k = dz + H - 3; // -1 0 1
					if (ax <= 1 && up == 3 + (ax + Math.abs(k) > 1 ? 9 : 0)) return Content.CHITIN_BRICKS.getDefaultState();
					if (ax <= 1 && up == 4 && Math.abs(k) + ax < 2) return k == 1 ? lamp() : Content.CHITIN_BRICKS.getDefaultState();
					if (ax == 2 && k != 0 && up == 4 || ax == 3 && k != 0 && (up == 3 || up == 2) || ax == 3 && k != 0 && up == 1) return Content.CHITIN_BRICK_WALL.getDefaultState();
					if (ax <= 1 && up <= 2 && k == 0) return up == 2 ? l.trim.getDefaultState() : l.pillar.getDefaultState();
				}
				if (up == 1 && Math.abs(r - 4.5) < .6 && h < .75 && near > 0) return candles(h);
				if (up == 1 && edge && h < .3) return h < .1 ? Blocks.BREWING_STAND.getDefaultState() : h < .2 ? Blocks.SKELETON_SKULL.getDefaultState() : Blocks.DECORATED_POT.getDefaultState();
				if (edge && Math.floorMod(dx + dz, 4) == 0 && up > 1 && up < 5) return b("crimson_silk").getDefaultState();
			}
			case GARDEN -> {
				if (near > 0 && far < H - 1) {
					if (ax == 4 && az == 4) return up < 4 ? tree(l, true) : up < 6 ? leaf(l) : null;
					if (Math.abs(ax - 4) + Math.abs(az - 4) <= 2 && up >= 4 && up < Math.min(hy, 7) && h < .8) return leaf(l);
					if (up == 1) return h < .10 ? l.plant.getDefaultState() : h < .42 ? l.plant2.getDefaultState() : h < .46 ? Content.GLOW_SPROUTS.getDefaultState() : null;
				}
				if (up == hy - 1 && h < .2) return Blocks.HANGING_ROOTS.getDefaultState();
				if (far == H - 1 && near > 1 && up == 1 && h < .5) return l.slab.getDefaultState();
			}
			case LARDER -> { // she keeps them for later
				if (near > 1 && (dx + dz) % 3 == 0 && (dx - dz) % 2 == 0) { int low = 2 + (int) (hash(seed, dx, 9, dz) * (hy - 4)); if (up == low) return Content.COCOON.getDefaultState(); if (up > low) return Blocks.CHAIN.getDefaultState(); }
				if (up == 1 && h < .10) return h < .03 ? Blocks.SKELETON_SKULL.getDefaultState() : Blocks.BONE_BLOCK.getDefaultState();
				if (edge && up == 1) return h < .3 ? Blocks.BARREL.getDefaultState() : h < .4 ? facing(Blocks.SMOKER, dx, dz) : h < .5 ? Blocks.CAULDRON.getDefaultState() : null;
				if (edge && up == 2 && h < .14) return Blocks.BARREL.getDefaultState();
			}
			case TRAPS -> {
				if (edge && up == 1 && h < .3) return Blocks.BONE_BLOCK.getDefaultState();
				if (edge && up == 2 && near % 3 == 0) return Content.SKULL_WALL.getDefaultState();
				if (up == 1 && h < .03) return Blocks.SKELETON_SKULL.getDefaultState();
				if (corner && up < 4) return l.pillar.getDefaultState();
			}
			case WELL -> { // black water, a light at the bottom
				if (far == 3 && up == 1) return l.base.getDefaultState();
				if (far < 3 && up == 1) return Blocks.WATER.getDefaultState();
				if (far == 3 && up == 2 && near > 0 && near < 3) return l.fence.getDefaultState();
				if (ax == 3 && az == 3 && up > 1) return l.pillar.getDefaultState();
				if (edge && up == 1 && h < .35) return h < .2 ? l.plant2.getDefaultState().isOf(Blocks.AIR) ? null : Blocks.DECORATED_POT.getDefaultState() : candles(h);
				if (far == 0) return hang(up, hy - 3, hy, Blocks.SOUL_LANTERN);
			}
			case BARRACKS -> {
				if (ax == H - 1 && near > 1 && az % 3 != 0) { boolean head = az % 3 == 1; if (up == 1 || up == 3) return l.planks == null ? null : (up == 1 ? l.planks.getDefaultState() : l.slab.getDefaultState().with(SlabBlock.TYPE, SlabType.TOP)); if (up == 2 || up == 4) return h < .8 ? (head ? Blocks.WHITE_CARPET : Blocks.RED_CARPET).getDefaultState() : null; }
				if (az == H - 1 && near > 1 && up == 1) return h < .35 ? Blocks.BARREL.getDefaultState() : h < .45 ? Blocks.CRAFTING_TABLE.getDefaultState() : h < .55 ? Blocks.TARGET.getDefaultState() : h < .62 ? Blocks.FLETCHING_TABLE.getDefaultState() : null;
				if (dx == 3 && dz == 3 && up == 1) return Blocks.CAMPFIRE.getDefaultState();
				if (Math.abs(dx - 3) + Math.abs(dz - 3) == 2 && up == 1 && h < .6 && near > 1) return l.slab.getDefaultState();
			}
			case MINE -> {
				if ((ax == H - 2 || ax == 2) && az % 4 == 2) { if (up < hy - 1) return ax == 2 ? null : l.planks == null ? null : Blocks.DARK_OAK_FENCE.getDefaultState(); return l.planks.getDefaultState(); }
				if (az % 4 == 2 && up == hy - 1) return l.planks.getDefaultState();
				double pile = 2.6 - Math.hypot(ax - (H - 1), az - (H - 1)) * .7 + h * .8;
				if (near > 2 && up < pile) return (h < .16 ? l.ore : h < .4 ? l.soil : l.rock).getDefaultState();
				if (dx == 0 && up == 1 && h < .85) return Blocks.RAIL.getDefaultState();
				if (up == 1 && edge && h < .25) return h < .15 ? Blocks.BARREL.getDefaultState() : Blocks.LANTERN.getDefaultState();
			}
			case THRONE -> {
				int back = H - 1 + dz; // 0 at the wall behind the throne
				if (back <= 3 && ax <= 3) {
					if (up == 1) return back == 3 ? l.stairs.getDefaultState().with(StairsBlock.FACING, Direction.NORTH) : l.tile2.getDefaultState();
					if (ax <= 1 && back == 0 && up < 7) return up == 6 ? (ax == 0 ? lamp() : l.fence.getDefaultState()) : up > 1 && ax == 0 ? l.trim.getDefaultState() : l.pillar.getDefaultState();
					if (ax == 0 && back == 1 && up == 2) return l.stairs.getDefaultState().with(StairsBlock.FACING, Direction.NORTH);
					if (ax == 1 && back == 1 && up == 2) return l.fence.getDefaultState();
					if (ax == 3 && back == 1 && up < 4) return up == 3 ? lamp() : l.fence.getDefaultState();
				}
				if (ax <= 1 && up == 1 && back > 3) return Blocks.RED_CARPET.getDefaultState();
				if (ax == 4 && dz % 3 == 0 && far < H) return up < hy - 1 ? up == 4 ? lamp() : l.pillar.getDefaultState() : l.trim.getDefaultState();
				if (ax == H - 1 && near > 1 && up > 1 && up < 6 && az % 3 == 1) return b("black_silk").getDefaultState();
			}
			case ARMORY -> {
				if (edge && up == 1) return h < .2 ? Blocks.SMITHING_TABLE.getDefaultState() : h < .32 ? facing(Blocks.GRINDSTONE, dx, dz).with(Properties.BLOCK_FACE, net.minecraft.block.enums.BlockFace.FLOOR) : h < .5 ? Blocks.BARREL.getDefaultState() : null;
				if (ax == 3 && az == 3 && up == 1) return l.slab.getDefaultState();
				if (far == H - 1 && up == 3 && near > 1 && near % 2 == 0) return Content.SKULL_WALL.getDefaultState();
				if (far == 0) return hang(up, hy - 2, hy, Blocks.LANTERN);
			}
			case ALCHEMY -> {
				if (edge && up == 1) return h < .5 ? l.slab.getDefaultState().with(SlabBlock.TYPE, SlabType.TOP) : h < .6 ? Blocks.CAULDRON.getDefaultState() : h < .7 ? Blocks.BARREL.getDefaultState() : h < .8 ? b("venom_slime").getDefaultState() : null;
				if (edge && up == 2 && hash(seed, dx + 0, 1, dz) >= 0) return h < .22 ? Blocks.BREWING_STAND.getDefaultState() : h < .4 ? candles(h) : h < .5 ? Blocks.SKELETON_SKULL.getDefaultState() : h < .58 ? Blocks.POTTED_WITHER_ROSE.getDefaultState() : null;
				if (ax == 2 && az == 2 && up < 4 && dx > 0) return up == 1 || up == 3 ? l.trim.getDefaultState() : (kin.equals("mire") ? b("venom_slime") : Blocks.GREEN_STAINED_GLASS).getDefaultState();
				if (up == hy - 1 && h < .12) return h < .06 ? Blocks.HANGING_ROOTS.getDefaultState() : Content.SILK_VINES.getDefaultState();
			}
			default -> { }
		}
		return null;
	}
	private String grove() { return switch (theme) { case "sang" -> "bloodwood"; case "rime" -> "frostwood"; case "tomb" -> "mournwood"; case "lunar" -> "palewood"; case "noct" -> "nightwood"; case "rust" -> "ironwood"; default -> null; }; }
	private BlockState tree(Look l, boolean trunk) { if (grove() != null) return b(grove() + "_log").getDefaultState(); return (switch (kin) { case "nether" -> b("emberwood_log"); case "end", "crystal" -> b("shardwood_log"); case "mire" -> b("rotwood_log"); case "web" -> Content.GLOAMWOOD_LOG; default -> Content.BONEWOOD_LOG; }).getDefaultState(); }
	private BlockState leaf(Look l) { if (grove() != null) return b(grove() + "_leaves").getDefaultState().with(LeavesBlock.PERSISTENT, true); return (switch (kin) { case "nether" -> b("emberwood_leaves"); case "end", "crystal" -> b("shardwood_leaves"); case "mire" -> b("rotwood_leaves"); case "web" -> Content.GLOAMWOOD_LEAVES; default -> Content.BONEWOOD_LEAVES; }).getDefaultState().with(LeavesBlock.PERSISTENT, true); }

	private BlockState nest() { return Content.BROOD_NEST.getDefaultState().with(SpiderBlocks.Nest.WHO, switch (kin) { case "nether" -> 1; case "bone" -> 2; case "mire" -> 3; case "end", "crystal" -> 4; default -> 0; }); }
	private BlockState altar() {
		double h = hash(seed, 1, 2, 3);
		int boss = switch (kin) { case "nether" -> h < .5 ? 3 : 7; case "end" -> h < .5 ? 2 : 8; case "crystal" -> h < .5 ? 2 : 6; case "bone" -> h < .5 ? 3 : 5; case "mire" -> h < .5 ? 1 : 4; case "web" -> (int) (h * 4); default -> new int[] {4, 5, 6, 0, 1}[(int) (h * 5)]; };
		return Content.ALTAR.getDefaultState().with(SpiderBlocks.Altar.BOSS, boss);
	}

	// ---- who lives here

	private EntityType<?>[] folk() {
		BiFunction<Kind, Critter.Species, EntityType<?>> t = (k, c) -> k != null ? Arachnophobia.TYPES.get(k) : Arachnophobia.CRITTERS.get(c);
		return switch (kin) {
			case "nether" -> new EntityType<?>[] {t.apply(Kind.EMBER, null), t.apply(Kind.BELLYMAW, null), t.apply(null, Critter.Species.EMBERLING), t.apply(null, Critter.Species.COCOONED), t.apply(null, Critter.Species.NETHER_SPIDER), t.apply(null, Critter.Species.LAVA_SPIDER), t.apply(null, Critter.Species.GARGOYLE), t.apply(null, Critter.Species.ASHKNIGHT), t.apply(null, Critter.Species.CANDLEHEAD), t.apply(null, Critter.Species.HELLHOUND), t.apply(null, Critter.Species.LAVASLUG)};
			case "end" -> new EntityType<?>[] {t.apply(Kind.CRYSTAL, null), t.apply(Kind.NIGHTMARE, null), t.apply(null, Critter.Species.RIFTWALKER), t.apply(null, Critter.Species.ENDER_SPIDER), t.apply(null, Critter.Species.WATCHER), t.apply(null, Critter.Species.AMETHYST_SPIDER), t.apply(null, Critter.Species.VOIDWORM), t.apply(null, Critter.Species.CURSEDBOOK), t.apply(null, Critter.Species.FACELESS), t.apply(null, Critter.Species.EYEBAT)};
			case "crystal" -> new EntityType<?>[] {t.apply(Kind.CRYSTAL, null), t.apply(Kind.ALBINO, null), t.apply(null, Critter.Species.RIFTWALKER), t.apply(null, Critter.Species.MARIONETTE), t.apply(null, Critter.Species.AMETHYST_SPIDER), t.apply(null, Critter.Species.FROST_SPIDER), t.apply(null, Critter.Species.WATCHER), t.apply(null, Critter.Species.CRYSTALMAN), t.apply(null, Critter.Species.FROSTWIGHT), t.apply(null, Critter.Species.MOONPRIEST)};
			case "bone" -> new EntityType<?>[] {t.apply(null, Critter.Species.BONEHOUND), t.apply(null, Critter.Species.MARIONETTE), t.apply(Kind.NIGHTMARE, null), t.apply(Kind.CENTIPEDE, null), t.apply(null, Critter.Species.BONE_SPIDER), t.apply(null, Critter.Species.GRAVEGUARD), t.apply(null, Critter.Species.GHOUL), t.apply(null, Critter.Species.WRAITH), t.apply(null, Critter.Species.EMPTYARMOR), t.apply(null, Critter.Species.GRAVEDIGGER), t.apply(null, Critter.Species.HANDBEAST), t.apply(null, Critter.Species.TWOHEAD), t.apply(null, Critter.Species.HARPY)};
			case "mire" -> new EntityType<?>[] {t.apply(null, Critter.Species.MIRELURK), t.apply(null, Critter.Species.HOODSNAKE), t.apply(Kind.PUSTULE, null), t.apply(null, Critter.Species.WEBPRIEST), t.apply(null, Critter.Species.VENOM_SPIDER), t.apply(null, Critter.Species.RAD_SPIDER), t.apply(null, Critter.Species.PLAGUEMONK), t.apply(null, Critter.Species.BLOATER), t.apply(null, Critter.Species.SAILOR), t.apply(null, Critter.Species.SURGEON), t.apply(null, Critter.Species.RATKING)};
			case "web", "sleeper" -> new EntityType<?>[] {t.apply(Kind.SPINE, null), t.apply(Kind.LANTERN, null), t.apply(Kind.BELLYMAW, null), t.apply(null, Critter.Species.COCOONED), t.apply(null, Critter.Species.WEBPRIEST), t.apply(null, Critter.Species.SILK_SPIDER), t.apply(null, Critter.Species.GHOST_SPIDER), t.apply(null, Critter.Species.LURKER), t.apply(null, Critter.Species.INVERT), t.apply(null, Critter.Species.HEADCRAWLER), t.apply(null, Critter.Species.CULTIST), t.apply(null, Critter.Species.DOLLGIRL), t.apply(null, Critter.Species.BLACKNUN)};
			default -> new EntityType<?>[] {t.apply(Kind.WIDOW, null), t.apply(Kind.ALBINO, null), t.apply(Kind.STALKER, null), t.apply(Kind.WEAVER, null), t.apply(null, Critter.Species.COCOONED), t.apply(null, Critter.Species.MARIONETTE), t.apply(null, Critter.Species.GHOUL), t.apply(null, Critter.Species.GRAVEGUARD), t.apply(null, Critter.Species.BLOOD_SPIDER), t.apply(null, Critter.Species.SHADOW_SPIDER), t.apply(null, Critter.Species.PLAGUEMONK), t.apply(null, Critter.Species.JESTER), t.apply(null, Critter.Species.SURGEON), t.apply(null, Critter.Species.CULTIST), t.apply(null, Critter.Species.BLACKNUN), t.apply(null, Critter.Species.INVERT), t.apply(null, Critter.Species.EMPTYARMOR), t.apply(null, Critter.Species.HANDBEAST), t.apply(null, Critter.Species.TWOHEAD), t.apply(null, Critter.Species.CURSEDBOOK), t.apply(null, Critter.Species.LONGNECK)};
		};
	}
	private Critter.Species lord() {
		Critter.Species[] of = switch (kin) { case "nether" -> new Critter.Species[] {Critter.Species.ASHLICH, Critter.Species.CINDERBULL, Critter.Species.CLOCKMAKER}; case "bone" -> new Critter.Species[] {Critter.Species.HEADSMAN, Critter.Species.GRAVEWARDEN, Critter.Species.ORGANIST}; case "mire" -> new Critter.Species[] {Critter.Species.BUTCHER, Critter.Species.MIREQUEEN, Critter.Species.HYDRA}; case "end" -> new Critter.Species[] {Critter.Species.VOIDHERALD, Critter.Species.PUPPETEER, Critter.Species.MIRRORKNIGHT}; case "crystal" -> new Critter.Species[] {Critter.Species.ICEGIANT, Critter.Species.MIRRORKNIGHT, Critter.Species.BRIDE}; case "web" -> new Critter.Species[] {Critter.Species.MOTHQUEEN, Critter.Species.BRIDE, Critter.Species.PUPPETEER}; default -> new Critter.Species[] {Critter.Species.HEADSMAN, Critter.Species.CHITINKNIGHT, Critter.Species.CLOCKMAKER, Critter.Species.ORGANIST}; };
		return of[(int) (hash(seed, 4, 4, 4) * of.length)];
	}


	private void inhabit(StructureWorldAccess w, BlockBox chunk, int cx, int y, int cz, int hx, int hy) {
		if (kind == ARENA) {
			if (cave()) mob(w, chunk, Arachnophobia.TYPES.get(Kind.SLEEPER), cx, y, cz, true);
			else for (int i = 0; i < 4; i++) chest(w, chunk, cx + (i < 2 ? (i * 2 - 1) * (hx - 6) : 0), y, cz + (i >= 2 ? (i * 2 - 5) * (hx - 6) : 0), "arena");
			return;
		}
		if (kind == HALL_X || kind == HALL_Z || kind == STAIRS) return;
		EntityType<?>[] who = folk();
		if (kind >= Halls.FIRST) {
			int f = y + top; // the floor lies this much higher than the bottom of the box
			mob(w, chunk, who[(int) (hash(seed, 5, 5, 5) * who.length)], cx + 3, f, cz - 1, false); mob(w, chunk, who[(int) (hash(seed, 6, 6, 6) * who.length)], cx - 3, f, cz + 1, false);
			if (kind == Halls.HATCHERY) for (int i = 0; i < 4; i++) mob(w, chunk, Arachnophobia.TYPES.get(Kind.SPIDERLING), cx - 1 + i, f, cz + 2, false);
			if (kind == Halls.GALLERY || kind == Halls.TEMPLE) mob(w, chunk, Arachnophobia.CRITTERS.get(lord()), cx, f, cz + 4, false);
			Critter.Species own = switch (kind) { case Chambers.DOLLS -> Critter.Species.DOLLGIRL; case Chambers.KENNEL -> kin.equals("nether") ? Critter.Species.HELLHOUND : kin.equals("mire") ? Critter.Species.TOOTHBEAST : Critter.Species.BONEHOUND; case Chambers.OSSUARY -> Critter.Species.GRAVEDIGGER; case Chambers.ORGAN -> Critter.Species.CULTIST; case Chambers.MIRRORS -> Critter.Species.FACELESS; case Chambers.OBSERVATORY -> Critter.Species.MOONPRIEST; case Chambers.BATHS -> Critter.Species.SAILOR; case Chambers.GALLOWS -> Critter.Species.BLACKNUN; case Chambers.WEAVERY -> Critter.Species.SILK_SPIDER; case Chambers.ROOTHALL -> Critter.Species.ROOTWALKER; case Chambers.CLOCKWORKS -> Critter.Species.EMPTYARMOR; case Chambers.GREATWEB -> Critter.Species.HEADCRAWLER; default -> null; };
			if (own != null) for (int i = 0; i < (own == Critter.Species.DOLLGIRL || own == Critter.Species.CULTIST || kind == Chambers.KENNEL || kind == Chambers.GREATWEB ? 3 : 1); i++) mob(w, chunk, Arachnophobia.CRITTERS.get(own), cx + (i == 1 ? 0 : 4 * (i - 1) + (i == 0 ? 0 : 0)), f, cz + (i == 1 ? 5 : 0), false);
			if (kind == Chambers.CLOCKWORKS || kind == Chambers.ROOTHALL || kind == Chambers.ORGAN && hash(seed, 4, 1, 4) < .5) mob(w, chunk, Arachnophobia.CRITTERS.get(kind == Chambers.CLOCKWORKS ? Critter.Species.CLOCKMAKER : kind == Chambers.ORGAN ? Critter.Species.ORGANIST : kin.equals("mire") ? Critter.Species.HYDRA : Critter.Species.ROTTREE), cx, f, cz + (kind == Chambers.ORGAN ? 3 : 7), false);
			for (int[] c : Halls.chests(kind)) chest(w, chunk, cx + c[0], y - 1 + top + c[1], cz + c[2], Halls.loot(kind));
			return;
		}
		EntityType<?> one = who[(int) (hash(seed, 5, 5, 5) * who.length)], two = who[(int) (hash(seed, 6, 6, 6) * who.length)];
		int guards = switch (kind) { case THRONE, WELL, GARDEN, TREASURY -> 0; case PRISON, BARRACKS -> 3; case LIBRARY, ALCHEMY, TRAPS -> 1; default -> 2; };
		if (guards > 0) mob(w, chunk, one, cx + 2, y, cz - 1, false);
		if (guards > 1) mob(w, chunk, two, cx - 2, y, cz + 1, false);
		if (guards > 2) mob(w, chunk, one, cx + 1, y, cz + 2, false);
		if (kind == NEST) for (int i = 0; i < 3; i++) mob(w, chunk, Arachnophobia.TYPES.get(Kind.SPIDERLING), cx - 2 + i, y, cz + 2, false);
		if ((kind == CRYPT || kind == LARDER || kind == NEST || kind == LIBRARY) && hash(seed, 9, 2, 9) < .6 && chunk.contains(cx + 1, y, cz + 1)) { // somebody waits under the ceiling
			SpiderMob s = Arachnophobia.TYPES.get(hash(seed, 9, 3, 9) < .6 ? Kind.WIDOW : Kind.JUMPER).create(w.toServerWorld(), SpawnReason.STRUCTURE);
			if (s != null) { s.refreshPositionAndAngles(cx + 1.5, y + hy - 1 - s.getHeight() - .1, cz + 1.5, 0, 0); s.setPersistent(); s.hang(y + hy - 1); w.spawnEntityAndPassengers(s); }
		}
		if (kind == THRONE) mob(w, chunk, Arachnophobia.CRITTERS.get(lord()), cx, y, cz + 1, false);
		if (kind == TREASURY) mob(w, chunk, Arachnophobia.CRITTERS.get(Critter.Species.MIMIC), cx + (hash(seed, 3, 3, 3) < .5 ? 3 : -3), y, cz, false);
		if (kind == GARDEN) { mob(w, chunk, Arachnophobia.CRITTERS.get(Critter.Species.GLOWSNAIL), cx + 2, y, cz + 2, false); mob(w, chunk, Arachnophobia.CRITTERS.get(kin.equals("mire") ? Critter.Species.SPINEBILL : kin.equals("nether") ? Critter.Species.EMBERTORT : kin.equals("end") || kin.equals("crystal") ? Critter.Species.CRYSTALBACK : Critter.Species.MOONSTAG), cx - 2, y, cz - 2, false); }
		if (kind == ARMORY || kind == BARRACKS) for (int i = 0; i < (kind == ARMORY ? 4 : 1); i++) stand(w, chunk, cx + (i % 2 == 0 ? 3 : -3), kind == ARMORY ? y + .5 : y, cz + (i < 2 ? 3 : -3) * (kind == ARMORY ? 1 : -1), i);
		String loot = LOOT[kind];
		if (loot == null) return;
		int e = hx - 1; boolean flip = hash(seed, 7, 7, 7) < .5;
		if (kind == THRONE) { chest(w, chunk, cx - 2, y + 1, cz - hx + 2, loot); chest(w, chunk, cx + 2, y + 1, cz - hx + 2, loot); return; }
		chest(w, chunk, cx + (flip ? e : -e), y, cz + 2, loot);
		if (kind != TREASURY && hash(seed, 8, 8, 8) < .45) chest(w, chunk, cx - 2, y, cz + (flip ? e : -e), loot);
	}

	private void mob(StructureWorldAccess w, BlockBox chunk, EntityType<?> type, int x, int y, int z, boolean dormant) {
		if (!chunk.contains(new BlockPos(x, y, z)) || !(type.create(w.toServerWorld(), SpawnReason.STRUCTURE) instanceof MobEntity m)) return;
		m.refreshPositionAndAngles(x + .5, y, z + .5, (float) (hash(seed, x, y, z) * 360), 0);
		m.setPersistent();
		if (m instanceof SpiderMob s) s.setDormant(dormant); else m.initialize(w, w.getLocalDifficulty(m.getBlockPos()), SpawnReason.STRUCTURE, null);
		w.spawnEntityAndPassengers(m);
	}

	/** One piece of a suit, dusty and yours. */
	private void stand(StructureWorldAccess w, BlockBox chunk, int x, double y, int z, int i) {
		if (!chunk.contains(new BlockPos(x, (int) y, z))) return;
		ArmorStandEntity a = new ArmorStandEntity(w.toServerWorld(), x + .5, y, z + .5);
		String[] sets = switch (kin) { case "nether" -> new String[] {"ember", "cinder"}; case "bone" -> new String[] {"bone", "blood"}; case "mire" -> new String[] {"venom", "wasp"}; case "end", "crystal" -> new String[] {"crystal", "prism"}; case "web" -> new String[] {"silk", "arachnite"}; default -> new String[] {"chitin", "moon"}; };
		Item[] set = Content.SETS.get(sets[hash(seed, x, 1, z) < .8 ? 0 : 1]);
		EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
		int k = (int) (hash(seed, x, 2, z) * 4);
		ItemStack s = new ItemStack(set[k]); s.setDamage((int) (s.getMaxDamage() * (.3 + hash(seed, x, 3, z) * .5)));
		a.equipStack(slots[k], s); a.setYaw((float) Math.toDegrees(Math.atan2(x - getBoundingBox().getCenter().getX(), -(z - getBoundingBox().getCenter().getZ()))));
		w.spawnEntity(a);
	}

	private void chest(StructureWorldAccess w, BlockBox chunk, int x, int y, int z, String loot) {
		RegistryKey<LootTable> table = RegistryKey.of(RegistryKeys.LOOT_TABLE, Arachnophobia.id("chests/" + loot));
		dev.center.arachnophobia.Ware.chest(w, chunk, Random.create(seed ^ x * 31L + z), new BlockPos(x, y, z), table, kin);
	}
}
