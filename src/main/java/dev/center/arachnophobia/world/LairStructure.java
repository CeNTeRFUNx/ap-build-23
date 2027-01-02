package dev.center.arachnophobia.world;

import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.structure.StructurePiecesCollector;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.gen.structure.Structure;
import net.minecraft.world.gen.structure.StructureType;

/** Catacombs: a boss arena, halls in four directions, crypts at their ends, and a stairwell if the surface is above. */
public class LairStructure extends Structure {
	public static final MapCodec<LairStructure> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(configCodecBuilder(i),
			Codec.STRING.fieldOf("theme").forGetter(s -> s.theme), Codec.INT.fieldOf("min_y").forGetter(s -> s.minY), Codec.INT.fieldOf("max_y").forGetter(s -> s.maxY),
			Codec.INT.fieldOf("rooms").forGetter(s -> s.rooms), Codec.BOOL.fieldOf("stairs").forGetter(s -> s.stairs)).apply(i, LairStructure::new));

	private final String theme;
	private final int minY, maxY, rooms;
	private final boolean stairs;

	public LairStructure(Config config, String theme, int minY, int maxY, int rooms, boolean stairs) { super(config); this.theme = theme; this.minY = minY; this.maxY = maxY; this.rooms = rooms; this.stairs = stairs; }

	@Override
	protected Optional<StructurePosition> getStructurePosition(Context context) {
		Random r = context.random();
		int x = context.chunkPos().getCenterX(), z = context.chunkPos().getCenterZ(), top = context.chunkGenerator().getHeightInGround(x, z, Heightmap.Type.WORLD_SURFACE_WG, context.world(), context.noiseConfig());
		if (Colossus.hollow(context, x, z, 30)) return Optional.empty();
		int y = minY + r.nextInt(Math.max(1, maxY - minY + 1));
		if (theme.equals("end")) { if (top < 50) return Optional.empty(); y = top - 26; }
		if (stairs && top < y + 24) return Optional.empty();
		BlockPos at = new BlockPos(x, y, z);
		return Optional.of(new StructurePosition(at, c -> build(c, at, r, context)));
	}

	/** Rooms every theme likes to have, in the order of taste. */
	private static int[] pool(String theme) {
		if (theme.equals("honey")) return pool("web"); if (theme.equals("rime")) return pool("crystal"); if (theme.equals("lunar")) return pool("end"); if (theme.equals("spore")) return pool("mire"); if (theme.equals("tomb") || theme.equals("rust")) return pool("bone");
		return switch (theme) {
			case "nether" -> new int[] {LairPiece.FORGE, LairPiece.THRONE, LairPiece.TREASURY, LairPiece.ARMORY, LairPiece.PRISON, LairPiece.MINE, LairPiece.NEST, LairPiece.BARRACKS, LairPiece.TRAPS, LairPiece.GARDEN, LairPiece.FORGE, LairPiece.CRYPT, Chambers.VENTS, Chambers.CRUSHERS, Chambers.SAWS, Chambers.KENNEL, Chambers.OSSUARY, Chambers.SPIKES};
			case "end" -> new int[] {LairPiece.LIBRARY, LairPiece.THRONE, LairPiece.TREASURY, LairPiece.SHRINE, LairPiece.GARDEN, LairPiece.MINE, LairPiece.ALCHEMY, LairPiece.ARMORY, LairPiece.TRAPS, LairPiece.NEST, Chambers.MIRRORS, Chambers.OBSERVATORY, Chambers.BLADES, Chambers.SPIKES, Chambers.CRUSHERS};
			case "crystal" -> new int[] {LairPiece.MINE, LairPiece.THRONE, LairPiece.TREASURY, LairPiece.GARDEN, LairPiece.LIBRARY, LairPiece.ALCHEMY, LairPiece.WELL, LairPiece.ARMORY, LairPiece.NEST, LairPiece.TRAPS, Chambers.OBSERVATORY, Chambers.MIRRORS, Chambers.SPIKES, Chambers.BATHS, Chambers.BLADES};
			case "bone" -> new int[] {LairPiece.CRYPT, LairPiece.THRONE, LairPiece.TREASURY, LairPiece.PRISON, LairPiece.SHRINE, LairPiece.CRYPT, LairPiece.LARDER, LairPiece.TRAPS, LairPiece.MINE, LairPiece.BARRACKS, Chambers.OSSUARY, Chambers.GALLOWS, Chambers.BLADES, Chambers.CRUSHERS, Chambers.KENNEL, Chambers.SPIKES};
			case "mire" -> new int[] {LairPiece.ALCHEMY, LairPiece.THRONE, LairPiece.TREASURY, LairPiece.WELL, LairPiece.GARDEN, LairPiece.LARDER, LairPiece.NEST, LairPiece.MINE, LairPiece.SHRINE, LairPiece.PRISON, Chambers.BATHS, Chambers.KENNEL, Chambers.SAWS, Chambers.GALLOWS, Chambers.WEAVERY};
			case "web" -> new int[] {LairPiece.LARDER, LairPiece.THRONE, LairPiece.TREASURY, LairPiece.SHRINE, LairPiece.NEST, LairPiece.LIBRARY, LairPiece.ARMORY, LairPiece.MINE, LairPiece.GARDEN, LairPiece.TRAPS, Chambers.WEAVERY, Chambers.DOLLS, Chambers.MIRRORS, Chambers.ORGAN, Chambers.SPIKES};
			case "sleeper" -> new int[] {LairPiece.NEST, LairPiece.LARDER, LairPiece.TREASURY, LairPiece.MINE, LairPiece.SHRINE};
			default -> new int[] {LairPiece.LIBRARY, LairPiece.THRONE, LairPiece.TREASURY, LairPiece.PRISON, LairPiece.CRYPT, LairPiece.ARMORY, LairPiece.ALCHEMY, LairPiece.BARRACKS, LairPiece.LARDER, LairPiece.WELL, LairPiece.TRAPS, LairPiece.SHRINE, LairPiece.FORGE, LairPiece.MINE, LairPiece.GARDEN, Chambers.BLADES, Chambers.SAWS, Chambers.CRUSHERS, Chambers.VENTS, Chambers.ORGAN, Chambers.MIRRORS, Chambers.OSSUARY, Chambers.BATHS, Chambers.DOLLS, Chambers.OBSERVATORY, Chambers.GALLOWS, Chambers.KENNEL, Chambers.SPIKES, Chambers.WEAVERY};
		};
	}
	private record Door(BlockPos at, Direction dir, int depth, boolean side) { }
	private static Door door(BlockPos end, Direction dir, int w, Door from, boolean side) { return new Door(end.offset(dir, w / 2 - 1), dir, from.depth + 1, side); }

	private void build(StructurePiecesCollector c, BlockPos o, Random r, Context context) {
		boolean cave = theme.equals("sleeper");
		int ar = cave ? 27 : 20 + r.nextInt(4), ah = cave ? 23 : 18 + r.nextInt(3) * 2, plan = cave ? 0 : r.nextInt(5);
		// how it is laid out. 0: rooms around the middle, 1: one long axis with chapels on both sides, 2: down and down, the lord at the bottom, 3: a road that keeps turning the same way, 4: a warren
		java.util.List<net.minecraft.util.math.BlockBox> taken = new java.util.ArrayList<>();
		c.addPiece(new LairPiece(theme, LairPiece.ARENA, o.getX() - ar - 1, o.getY() - 1, o.getZ() - ar - 1, ar * 2 + 3, ah + 3, ar * 2 + 3, r.nextLong(), 0));
		taken.add(new net.minecraft.util.math.BlockBox(o.getX() - ar - 1, o.getY() - 1, o.getZ() - ar - 1, o.getX() + ar + 1, o.getY() + ah + 1, o.getZ() + ar + 1));
		// treasury and throne room always, the rest in a new order every time
		java.util.List<Integer> kinds = new java.util.ArrayList<>();
		for (int k : pool(theme)) kinds.add(k);
		for (int i = kinds.size() - 1; i > 3; i--) { int j = 3 + r.nextInt(i - 2); int t = kinds.get(i); kinds.set(i, kinds.get(j)); kinds.set(j, t); }
		java.util.ArrayDeque<Door> doors = new java.util.ArrayDeque<>();
		int turn = r.nextInt(4);
		for (int d = 0; d < (plan == 1 ? 1 : plan == 2 || plan == 3 ? 2 : 4); d++) { Direction dir = Direction.fromHorizontalQuarterTurns(d + turn); doors.add(new Door(o.offset(dir, ar - 1), dir, 0, false)); }
		java.util.List<int[]> plain = new java.util.ArrayList<>(); int made = 0, used = 0; boolean stair = !stairs;
		java.util.List<Integer> great = new java.util.ArrayList<>(java.util.List.of(Halls.GALLERY, Halls.CHASM, Halls.CISTERN, Halls.ROTUNDA, Halls.HATCHERY, Halls.TEMPLE, Halls.AVIARY, Halls.MAUSOLEUM, Halls.FOUNDRY, Chambers.ABYSS, Chambers.CLOCKWORKS, Chambers.GREATWEB, Chambers.ROOTHALL));
		if (cave) great = new java.util.ArrayList<>(java.util.List.of(Halls.HATCHERY, Halls.CHASM));
		java.util.Collections.shuffle(great, new java.util.Random(r.nextLong()));
		while (!doors.isEmpty() && made < rooms) {
			Door door = doors.poll();
			boolean spine = plan == 1 && !door.side; int len = plan == 4 ? 9 + r.nextInt(3) : 9 + r.nextInt(8), drop = plan == 2 ? -(4 + r.nextInt(4)) : r.nextInt(plan == 1 ? 6 : 3) == 0 ? (3 + r.nextInt(4)) * (r.nextBoolean() ? 1 : -1) : 0, w = 13 + (plan == 4 ? r.nextInt(2) : r.nextInt(3) + (r.nextInt(4) == 0 ? 2 : 0)) * 2, h = 9 + r.nextInt(5) + (w > 17 ? 3 : 0), deep = 0;
			if (door.at.getY() - drop < o.getY() - 14 || door.at.getY() - drop > o.getY() + (plan == 2 ? 26 : 8)) drop = 0;
			boolean up = !stair && (plan == 2 ? made > 2 : drop == 0 && (plan != 1 || door.depth > 1)); if (up) drop = 0;
			int hall = !up && (plan == 1 ? spine && door.depth % 2 == 0 && used < great.size() : made % (plan == 4 ? 5 : 3) == 0 && used < great.size()) ? great.get(used) : -1; // every third room is a great one
			int first = hall; if (hall < 0 && !up && kinds.get(made % kinds.size()) >= Halls.FIRST) hall = kinds.get(made % kinds.size());
			if ((hall == Chambers.ABYSS || hall == Chambers.GREATWEB) && door.at.getY() - drop < -48) hall = Chambers.CLOCKWORKS;
			if (hall == Halls.CHASM && door.at.getY() - drop < -39) hall = Halls.HATCHERY; // no room for the depth
			if (hall > 0) { int[] g = Halls.size(hall); w = g[0] * 2 + 1; h = g[1] + 1; deep = g[2] - 1; }
			BlockPos end = door.at.offset(door.dir, len + w / 2).add(0, -drop, 0);
			net.minecraft.util.math.BlockBox box = new net.minecraft.util.math.BlockBox(end.getX() - w / 2, end.getY() - 2 - deep, end.getZ() - w / 2, end.getX() + w / 2, end.getY() + h - 2, end.getZ() + w / 2), wide = box.expand(1);
			if (Math.abs(end.getX() - o.getX()) > 108 || Math.abs(end.getZ() - o.getZ()) > 108 || taken.stream().anyMatch(t -> t.intersects(wide))) continue;
			BlockPos to = door.at.offset(door.dir, len);
			net.minecraft.util.math.BlockBox way = net.minecraft.util.math.BlockBox.create(door.at.offset(door.dir, 4).add(-5, -9, -5), to.offset(door.dir, -4).add(5, 12, 5));
			boolean cut = false; for (net.minecraft.util.math.BlockBox t : taken) if (t.intersects(way) && !t.contains(door.at)) cut = true;
			if (cut) continue;
			taken.add(box); taken.add(way);
			if (hall > 0 && used < great.size() && first == great.get(used)) used++; hall(c, door.at, door.dir, len, drop, r);
			int kind = up ? LairPiece.CRYPT : kinds.get(made % kinds.size());
			if (hall > 0) c.addPiece(new LairPiece(theme, hall, end.getX() - w / 2, end.getY() - 2 - deep, end.getZ() - w / 2, w, h + 1 + deep, w, r.nextLong(), deep + 1));
			else { c.addPiece(new LairPiece(theme, kind, end.getX() - w / 2, end.getY() - 1, end.getZ() - w / 2, w, h, w, r.nextLong(), 0)); if (!up && !cave && h >= 7) plain.add(new int[] {end.getX(), end.getY(), end.getZ(), w / 2, door.dir.getHorizontalQuarterTurns()}); }
			if (up) { stair = true; int top = context.chunkGenerator().getHeightInGround(end.getX(), end.getZ(), Heightmap.Type.WORLD_SURFACE_WG, context.world(), context.noiseConfig()); if (top < end.getY() + 14) top = end.getY() + 14;
				c.addPiece(new LairPiece(theme, LairPiece.STAIRS, end.getX() - 4, end.getY() - 1, end.getZ() - 4, 9, top - end.getY() + 5, 9, r.nextLong(), top)); c.addPiece(new LairPiece(theme, LairPiece.GATE, end.getX() - 9, top - 5, end.getZ() - 9, 19, 29, 19, r.nextLong(), top)); }
			else made++;
			Direction ahead = door.dir, right = ahead.rotateYClockwise(), left = ahead.rotateYCounterclockwise();
			switch (plan) {
				case 1 -> { if (door.side) { if (r.nextInt(4) == 0) doors.add(door(end, right, w, door, true)); } else { doors.add(door(end, right, w, door, true)); doors.add(door(end, left, w, door, true)); if (door.depth < 9) doors.addFirst(door(end, ahead, w, door, false)); } }
				case 3 -> { doors.addFirst(door(end, ahead, w, door, false)); if (made % 2 == 0) doors.addFirst(door(end, right, w, door, false)); doors.add(door(end, left, w, door, false)); }
				default -> { for (Direction dir : new Direction[] {ahead, right, left}) if (plan == 4 || dir == ahead || r.nextInt(3) > 0) doors.add(door(end, dir, w, door, false)); }
			}
		}
		int hidden = 0; for (int[] p : plain) for (int t = 0; t < 3 && hidden < 3; t++) { // behind a wall without a door
			Direction dir = Direction.fromHorizontalQuarterTurns(p[4] + new int[] {1, 3, 0}[t]); BlockPos m = new BlockPos(p[0], p[1], p[2]).offset(dir, p[3] + 4); boolean ax = dir.getAxis() == Direction.Axis.X; int a = ax ? 4 : 3, b = ax ? 3 : 4;
			net.minecraft.util.math.BlockBox box = new net.minecraft.util.math.BlockBox(m.getX() - a, m.getY() - 1, m.getZ() - b, m.getX() + a, m.getY() + 5, m.getZ() + b), own = new net.minecraft.util.math.BlockBox(p[0] - p[3], p[1] - 2, p[2] - p[3], p[0] + p[3], p[1] + 40, p[2] + p[3]);
			boolean cut = false; for (net.minecraft.util.math.BlockBox q : taken) if (q.intersects(box) && !(q.contains(new BlockPos(p[0], p[1], p[2])) && own.contains(new BlockPos(q.getMinX(), q.getMinY() + 1, q.getMinZ())))) cut = true;
			if (cut || r.nextInt(3) == 0) continue; taken.add(box); hidden++; c.addPiece(new LairPiece(theme, LairPiece.SECRET, box.getMinX(), box.getMinY(), box.getMinZ(), a * 2 + 1, 7, b * 2 + 1, r.nextLong(), dir.getHorizontalQuarterTurns())); break;
		}
	}

	/** drop: how much lower the far end lies. */
	private void hall(StructurePiecesCollector c, BlockPos from, Direction dir, int len, int drop, Random r) {
		BlockPos a = from, b = from.offset(dir, len);
		int x0 = Math.min(a.getX(), b.getX()), z0 = Math.min(a.getZ(), b.getZ()), x1 = Math.max(a.getX(), b.getX()), z1 = Math.max(a.getZ(), b.getZ()), y = Math.min(from.getY(), from.getY() - drop) - 1;
		boolean alongX = dir.getAxis() == Direction.Axis.X;
		long seed = r.nextLong(); int form = drop != 0 || len < 10 ? -1 : LairPiece.passage(theme, seed), wide = LairPiece.wide(form);
		if (form >= 0) { int low = LairPiece.below(LairPiece.WAYS + form); c.addPiece(new LairPiece(theme, alongX ? LairPiece.HALL_X : LairPiece.HALL_Z, x0 - (alongX ? 0 : wide), y - low, z0 - (alongX ? wide : 0), x1 - x0 + 1 + (alongX ? 0 : wide * 2), LairPiece.high(form) + low + 1, z1 - z0 + 1 + (alongX ? wide * 2 : 0), seed, LairPiece.WAYS + form)); return; }
		int down = dir.getDirection() == Direction.AxisDirection.POSITIVE ? drop : -drop;
		c.addPiece(new LairPiece(theme, alongX ? LairPiece.HALL_X : LairPiece.HALL_Z, x0 - (alongX ? 0 : 3), y, z0 - (alongX ? 3 : 0), x1 - x0 + 1 + (alongX ? 0 : 6), 7 + Math.abs(drop), z1 - z0 + 1 + (alongX ? 6 : 0), seed, down));
	}

	@Override public StructureType<?> getType() { return WorldGen.LAIR; }
}
