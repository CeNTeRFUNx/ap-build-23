package dev.center.arachnophobia.world;

/**
 * The great dungeons as plain arithmetic: what stands at a place, by name. No Minecraft in here on purpose, so the same code
 * can be drawn and walked through outside the game. Names: a block of ours or minecraft:*, "air", null = leave the terrain,
 * "?name" = only where nothing stands.
 */
public final class Vast {
	public static final String AIR = "air", WEB = "minecraft:cobweb";
	/** Half sizes and heights of the boxes: -x..x, down..up, z0..z1. */
	public static int[] box(String shape) {
		if (Court.is(shape)) return Court.box(shape);
		if (Realm.is(shape)) return Realm.box(shape);
		return switch (shape) {
			case "cathedral" -> new int[] {48, -14, 46, -58, 60};
			case "well" -> new int[] {46, -3, 104, -46, 46};
			case "citadel" -> new int[] {58, -22, 66, -58, 58};
			default -> new int[] {46, -24, 48, -86, 76};
		};
	}
	/** x, y, z, loot table. */
	public static Object[][] chests(String shape) {
		if (Realm.is(shape)) return Realm.chests(shape);
		return switch (shape) {
			case "cathedral" -> new Object[][] {{3, 3, -47, "treasury"}, {-3, 3, -47, "arena"}, {31, 1, -13, "shrine"}, {-31, 1, -9, "library"}, {15, 15, 20, "armory"}, {-15, 15, 2, "alchemy"}, {0, -10, -24, "crypt"}, {9, -10, 22, "treasury"}, {-9, -10, 6, "nest"}};
			case "well" -> { java.util.List<Object[]> o = new java.util.ArrayList<>(); String[] t = {"crypt", "library", "nest", "treasury", "larder", "armory"}; for (int i = 0; i < ROOMS; i++) { double q = roomAngle(i); if (i % 3 == 2) continue; o.add(new Object[] {(int) Math.round(Math.cos(q) * 33), roomFloor(i), (int) Math.round(Math.sin(q) * 33), t[i * 5 % 6]}); } o.add(new Object[] {3, 2, -2, "arena"}); o.add(new Object[] {-3, 2, 2, "throne"}); yield o.toArray(new Object[0][]); }
			case "citadel" -> new Object[][] {{3, 3, -17, "throne"}, {-3, 3, -17, "treasury"}, {13, 19, 13, "library"}, {-13, 19, -13, "library"}, {13, 29, -13, "armory"}, {-13, 29, 13, "barracks"}, {0, 39, 5, "arena"}, {-34, 1, 3, "forge"}, {36, 1, -5, "shrine"}, {13, -11, 0, "crypt"}, {-13, -11, 4, "treasury"}, {42, 1, -42, "traps"}, {-42, 1, -42, "nest"}};
			default -> new Object[][] {{5, 2, -65, "treasury"}, {-5, 2, -65, "arena"}, {11, -17, 0, "crypt"}, {-11, -17, 0, "treasury"}, {0, -17, 12, "nest"}, {9, 1, 34, "garden"}, {-9, 1, -34, "traps"}};
		};
	}
	/** x, y, z, who: 0 commoner, 1 heavy, 2 spiderling, 3 lord. */
	public static int[][] folk(String shape) {
		if (Realm.is(shape)) return Realm.folk(shape);
		return switch (shape) {
			case "cathedral" -> new int[][] {{0, 1, 28, 0}, {5, 1, 10, 0}, {-5, 1, -2, 1}, {24, 1, -12, 1}, {-24, 1, -12, 0}, {14, 15, 8, 0}, {-14, 15, 24, 0}, {0, -10, 3, 1}, {5, -10, -12, 2}, {-5, -10, -12, 2}, {0, 1, -30, 3}};
			case "well" -> { int[][] o = new int[ROOMS + 1][]; for (int i = 0; i < ROOMS; i++) { double q = roomAngle(i); o[i] = new int[] {(int) Math.round(Math.cos(q) * 29), roomFloor(i), (int) Math.round(Math.sin(q) * 29), i % 3 == 2 ? 2 : i % 4 == 1 ? 1 : 0}; } o[ROOMS] = new int[] {0, 2, 3, 3}; yield o; }
			case "citadel" -> new int[][] {{0, 1, 34, 0}, {-18, 1, 32, 0}, {20, 1, 28, 1}, {32, 1, -28, 0}, {-32, 1, -30, 1}, {0, 1, 8, 0}, {8, 1, 0, 0}, {0, 1, -11, 3}, {15, 19, -2, 0}, {6, 29, 4, 0}, {-6, 29, -4, 0}, {0, -11, 6, 1}, {0, -11, -6, 0}};
			default -> new int[][] {{0, 1, 26, 0}, {0, 1, -20, 0}, {8, 1, 4, 1}, {0, -17, 6, 0}, {4, -17, -5, 1}, {-5, -17, -3, 2}, {0, 2, -62, 3}};
		};
	}
	/** Where one walks in: the walk test starts here. */
	public static int[] door(String shape) { if (Court.is(shape)) return Court.door(shape); if (Realm.is(shape)) return Realm.door(shape); return switch (shape) { case "cathedral" -> new int[] {0, 1, 56}; case "well" -> new int[] {-40, 97, 0}; case "citadel" -> new int[] {0, 1, 54}; default -> new int[] {0, 1, 60}; }; }

	private final String shape;
	private final long seed;
	public Vast(String shape, long seed) { this.shape = shape; this.seed = seed; court = Court.is(shape) ? Court.of(shape, seed) : null; realm = Realm.is(shape) ? new Realm(shape, seed) : null; CHESTS = court != null ? court.chests.toArray(Object[][]::new) : realm == null ? chests(shape) : realm.chests(); FOLK = court != null ? court.folk.toArray(int[][]::new) : realm == null ? folk(shape) : realm.folk(); }
	private final Grid court;
	private byte[] near; private int[] bb;
	/** As in {@link Grid#away}, for the places that are no grids. */
	synchronized int away(int x, int z) {
		if (court != null) return court.away(x, z); if (!Court.lean(shape)) return 99; final int A = Grid.APRON; if (bb == null) bb = box(shape); int W = 2 * bb[0] + 1 + 2 * A, D = bb[4] - bb[3] + 1 + 2 * A;
		if (near == null) { double[] v = new double[W * D]; for (int j = 0; j < D; j++) for (int i = 0; i < W; i++) { int X = i - A - bb[0], Z = j - A + bb[3]; boolean in = i >= A && j >= A && i < W - A && j < D - A && (raw(X, 0, Z) != null || raw(X, 1, Z) != null); v[j * W + i] = in ? 0 : 99; }
			for (int j = 1; j < D; j++) for (int i = 1; i < W - 1; i++) { int k = j * W + i; v[k] = Math.min(Math.min(v[k], v[k - 1] + 1), Math.min(v[k - W] + 1, Math.min(v[k - W - 1], v[k - W + 1]) + 1.414)); }
			for (int j = D - 2; j >= 0; j--) for (int i = W - 2; i > 0; i--) { int k = j * W + i; v[k] = Math.min(Math.min(v[k], v[k + 1] + 1), Math.min(v[k + W] + 1, Math.min(v[k + W - 1], v[k + W + 1]) + 1.414)); }
			byte[] n = new byte[W * D]; for (int k = 0; k < n.length; k++) n[k] = (byte) Math.min(99, Math.ceil(v[k])); near = n; }
		int i = x + bb[0] + A, j = z - bb[3] + A; return i < 0 || j < 0 || i >= W || j >= D || near[j * W + i] > A ? 99 : near[j * W + i];
	}
	/** The shell with everything that stands, hangs and burns in it. */
	public String at(int x, int y, int z) {
		if (court != null) return court.at(x, y, z);
		String s = raw(x, y, z);
		if (!AIR.equals(s) || !indoors(x, y, z) || busy(x, y, z)) return s;
		String d = Dress.at(this::raw, x, y, z, zone(x, y, z), seed);
		return d == null ? s : d;
	}
	private boolean indoors(int x, int y, int z) { if (realm != null && !shape.equals("garden")) return true; for (int k = 1; k < 48; k++) { String s = raw(x, y + k, z); if (s == null) return false; if (Dress.full(s)) return true; } return false; }
	private String zone(int x, int y, int z) { if (realm != null) return Realm.zone(shape, x, y, z); return switch (shape) { case "cathedral" -> y < -2 ? "crypt" : "church"; case "well" -> "web"; case "citadel" -> y < -1 ? "jail" : "fort"; default -> y < -4 ? "crypt" : "bones"; }; }
	private boolean busy(int x, int y, int z) {
		int[] d = door(shape); if (Math.abs(x - d[0]) + Math.abs(z - d[2]) < 7 && Math.abs(y - d[1]) < 5) return true;
		for (Object[] c : CHESTS) if (Math.abs(x - (int) c[0]) <= 1 && Math.abs(y - (int) c[1]) <= 1 && Math.abs(z - (int) c[2]) <= 1) return true;
		for (int[] f : FOLK) if (Math.abs(x - f[0]) <= 1 && y >= f[1] - 1 && y <= f[1] + 3 && Math.abs(z - f[2]) <= 1) return true;
		return false;
	}
	private final Realm realm;
	final Object[][] CHESTS; final int[][] FOLK;
	private String raw(int x, int y, int z) { if (realm != null) return realm.at(x, y, z); return switch (shape) { case "cathedral" -> cathedral(x, y, z); case "well" -> well(x, y, z); case "citadel" -> citadel(x, y, z); default -> titan(x, y, z); }; }

	private double hash(int x, int y, int z) { long h = seed ^ x * 0x9E3779B97F4A7C15L ^ y * 0xC2B2AE3D27D4EB4FL ^ z * 0x165667B19E3779F9L; h ^= h >>> 32; h *= 0xD6E8FEB86659FD93L; h ^= h >>> 32; h *= 0xD6E8FEB86659FD93L; h ^= h >>> 32; return (h >>> 11) * 0x1.0p-53; }
	private double noise(double x, double y, double z) {
		int a = (int) Math.floor(x), b = (int) Math.floor(y), c = (int) Math.floor(z); double u = x - a, v = y - b, w = z - c, o = 0;
		u = u * u * (3 - 2 * u); v = v * v * (3 - 2 * v); w = w * w * (3 - 2 * w);
		for (int i = 0; i < 8; i++) o += hash(a + (i & 1), b + (i >> 1 & 1), c + (i >> 2)) * ((i & 1) == 1 ? u : 1 - u) * ((i >> 1 & 1) == 1 ? v : 1 - v) * ((i >> 2) == 1 ? w : 1 - w);
		return o;
	}
	private static int mod(int a, int b) { return Math.floorMod(a, b); }
	/** Height of a pointed arch of half width w at distance d from its middle, drawn with radius r. */
	private static double ogive(double d, double w, double r) { double q = d + r - w; return d > w || q > r ? -99 : Math.sqrt(r * r - q * q); }
	private static String stair(String b, int dx, int dz) { return b + "_stairs[facing=" + (Math.abs(dx) >= Math.abs(dz) ? dx > 0 ? "east" : "west" : dz > 0 ? "south" : "north") + "]"; }
	private static String candle(double h) { return "minecraft:candle[candles=" + (1 + (int) (h * 971) % 4) + ",lit=true]"; }
	private String aged(String base, String worn, String rock, int x, int y, int z) { double a = noise(x * .19, y * .19, z * .19); return a > .68 ? worn : a < .24 ? rock : base; }
	/** A winding stair between floors: one turn from each floor to the next, starting and ending at the angle of the door. */
	private static boolean winds(int y, double a, double door, int... floors) {
		double u = (a - door) / (2 * Math.PI) + 10; u -= Math.floor(u);
		for (int i = 0; i + 1 < floors.length; i++) { int H = floors[i + 1] - floors[i]; if (y >= floors[i] && y < floors[i + 1]) return y == floors[i] + (int) (((u + .5 / H) % 1) * H); }
		return y == floors[floors.length - 1] && u * 16 < 1.6;
	}
	/** An orb web: spokes and rings around a middle. */
	private static boolean orb(double u, double v, double R) { double d = Math.hypot(u, v), a = Math.atan2(v, u); return d < R && (Math.abs(Math.sin(a * 4)) * d < .62 || Math.abs(d % 3.4 - 1.7) < .5 + .12 * Math.cos(a * 8)); }

	// ------------------------------------------------------------------ the Cathedral of Silence

	private static boolean nave(int x, int y, int z) {
		int ax = Math.abs(x);
		if (y < 1) return false;
		if (z >= -38 && z <= 44 && ax <= 8 && y <= 20 + ogive(ax, 9.4, 15)) return true;
		boolean cross = z >= -21 && z <= -5;
		if (cross && ax <= 34 && y <= 18 + ogive(Math.abs(z + 13), 9.4, 15)) return true;
		if (Math.hypot(x, z + 13) < 9.5 && y < 41 - Math.pow(Math.hypot(x, z + 13), 2) * .09) return true; // the lantern over the crossing
		double ap = Math.hypot(x, z + 38); if (z < -37 && ap <= 13.4 && y <= 14 + Math.sqrt(Math.max(0, 180 - ap * ap))) return true;
		if (ax >= 11 && ax <= 17 && z >= -38 && z <= 43) { if (y <= 5 + ogive(Math.abs(ax - 14), 4, 6)) return true; if (y >= 15 && y <= 21 && !(cross && ax < 11)) return true; }
		if ((ax == 9 || ax == 10) && z >= -36 && z <= 42 && !cross) { int t = Math.abs(mod(z + 4, 8) - 4); if (t <= 3 && y <= 10 - t * t * .4 || t <= 2 && y >= 15 && y <= 20 - t) return true; }
		if (Math.hypot(ax - 14, z - 39) < 4.4 && y <= 21) return true;
		if (ax <= 2 && z > 44 && y <= 4 + ogive(ax, 3, 4)) return true;
		if (Math.abs(z + 13) <= 2 && ax > 34 && y <= 3 + ogive(Math.abs(z + 13), 3, 4)) return true;
		return false;
	}
	private static boolean crypt(int x, int y, int z) {
		int ax = Math.abs(x);
		if (y <= -4 && y >= -10 && ax <= 11 && z >= -30 && z <= 34) return y <= -7 + ogive(Math.abs(mod(x + 3, 6) - 3), 3.6, 4.4);
		return ax >= 13 && ax <= 15 && z >= 17 && z <= 31 && y <= 5 && y >= 21 - z - 12 + 0 && y > -11 && y >= z - 31 - 0 + 1 - 1 + 1 - 0 || ax >= 11 && ax <= 15 && z >= 17 && z <= 20 && y >= -10 && y <= -6;
	}
	private String cathedral(int x, int y, int z) {
		int ax = Math.abs(x);
		boolean in = nave(x, y, z), low = crypt(x, y, z);
		if (!in && !low) {
			if (y == 0 && (nave(x, 1, z))) { // the floor: a carpet of tiles with a rosette under the lantern
				double r = Math.hypot(x, z + 13);
				if (r < 9) return Math.abs(r - 6) < .6 ? "silk_lamp" : r < 2 ? "chiseled_silkstone" : ((int) Math.floor(Math.atan2(z + 13, x) * 8 / Math.PI + 8) & 1) == 0 ? "silk_bricks" : "polished_silkstone";
				return ax == 2 && z > -34 ? "silk_bricks" : (mod(x, 4) == 0) != (mod(z, 4) == 0) ? "silkstone_bricks" : noise(x * .2, 3, z * .2) > .74 ? "webbed_soil" : "silkstone_tiles";
			}
			boolean wall = false;
			for (int k = 1; k <= 2 && !wall; k++) wall = nave(x + k, y, z) || nave(x - k, y, z) || nave(x, y + k, z) || nave(x, y - k, z) || nave(x, y, z + k) || nave(x, y, z - k);
			if (!wall) { boolean c = crypt(x + 1, y, z) || crypt(x - 1, y, z) || crypt(x, y + 1, z) || crypt(x, y - 1, z) || crypt(x, y, z + 1) || crypt(x, y, z - 1); return !c ? null : y == -11 ? "silkstone_tiles" : (y == -8 || y == -7) && mod(z, 4) != 0 && ax > 10 ? "skull_wall" : aged("silkstone_bricks", "cracked_silkstone_bricks", "grey_silkstone", x, y, z); }
			if (z >= 45 && z <= 46 && y > 12 && ax <= 8) { double r = Math.hypot(x, y - 23), a = Math.atan2(y - 23, x); if (r < 7.6) return r > 6.6 || Math.abs(r - 3) < .5 ? "chiseled_silkstone" : z == 46 ? "silk_lamp" : Math.abs(Math.sin(a * 4)) * r < .55 ? "silk_pillar" : r < 3 ? "minecraft:red_stained_glass" : "minecraft:light_gray_stained_glass"; }
			if (y == 21 && ax >= 9 && ax <= 10 || y == 13 || y == 14 && ax < 11) return "chiseled_silkstone";
			if (ax >= 9 && ax <= 10 && y > 22 && y < 29 && z < 44 && Math.abs(mod(z + 4, 8) - 4) <= 1) return ax == 10 ? "silk_lamp" : "minecraft:light_gray_stained_glass";
			if (ax >= 18 && y >= 4 && y <= 8 && Math.abs(mod(z + 4, 8) - 4) == 0) return ax == 19 ? "silk_lamp" : "minecraft:red_stained_glass";
			if (y == 14) return "silkstone_tiles";
			return aged("silkstone_bricks", "cracked_silkstone_bricks", "grey_silkstone", x, y, z);
		}
		double h = hash(x, y, z);
		if (low) return cryptInside(x, y, z, h);
		// stairs up to the galleries, one in each western corner
		double tw = Math.hypot(ax - 14, z - 39);
		if (z >= 34 && ax >= 10 && y <= 14 && tw < 5.6) {
			if (tw < 1) return "silk_pillar";
			if (tw >= 3 && z < 39 && Math.abs(ax - 14) <= 1) return y == 14 ? "silkstone_tiles" : AIR;
			return tw < 4.4 && winds(y, Math.atan2(z - 39, ax - 14), -Math.PI / 2, 0, 14) ? "silkstone_bricks" : AIR;
		}
		if (y <= 14 && ax >= 13 && ax <= 15 && z >= 19 && z <= 31 && y == 0) return AIR;
		// clustered columns and the ribs above them
		boolean cross = z >= -21 && z <= -5;
		int bay = mod(z + 4, 8) - 4;
		if (ax == 8 && mod(z, 8) == 4 && !cross && z > -38 && z < 44) return y == 1 || y == 20 ? "chiseled_silkstone" : "silk_pillar";
		if (z >= -38 && z <= 44 && !cross && mod(z, 8) == 4 && ax <= 8 && y > 19 + ogive(ax, 9.4, 15) - 1) return "polished_silkstone";
		if (Math.hypot(ax - 8, Math.abs(z + 13) - 8) < 1.6) return y == 1 ? "chiseled_silkstone" : y % 9 == 0 ? "silk_lamp" : "silk_pillar";
		// the thing in the lantern: a cocoon the size of a house
		double c = Math.pow(x / 4.2, 2) + Math.pow((z + 13) / 4.2, 2) + Math.pow((y - 23) / 7.5, 2);
		if (c < 1) return c < .30 ? "crimson_silk" : Math.sin(y * 1.1 + Math.atan2(z + 13, x) * 2) > .72 ? "silk_bricks" : "silk_block";
		if (y > 29 && x == 0 && z == -13) return "minecraft:chain";
		if (y > 26 && y < 40 && Math.abs(Math.hypot(x, z + 13) - (y - 26) * .85) < .6 && Math.abs(Math.sin(Math.atan2(z + 13, x) * 3)) < .25) return WEB;
		// apse: steps, altar, a ring of candles
		double ap = Math.hypot(x, z + 42);
		if (z < -33) {
			if (y == 1 && ap < 8.5) return ap > 7.4 ? stair("silkstone_brick", -x, -z - 42) : "silkstone_tiles";
			if (y == 2 && ap < 6.5) return ap > 5.4 ? stair("silk_brick", -x, -z - 42) : "silk_bricks";
			if (y == 3 && x == 0 && z == -42) return "altar[boss=" + (int) (hash(1, 2, 3) * 4) + "]";
			if (y == 3 && Math.abs(ap - 4.6) < .5 && h < .6) return candle(h);
			if (Math.hypot(x, z + 38) > 11.6 && mod((int) Math.round(Math.toDegrees(Math.atan2(z + 38, x))), 30) < 6) return y == 13 ? "silk_lamp" : "silk_pillar";
		}
		// sheets of web across the nave
		if (y > 14 && ax <= 8 && (z == 28 || z == 4) && orb(x, y - 24, 12)) return Math.hypot(x, y - 24) < 1 ? "egg_sac" : WEB;
		if (z == -13 - 0 && ax > 12 && ax < 33 && y > 9 && ax % 10 == 2 && y < 26) return AIR;
		if (ax % 12 == 11 && ax > 11 && ax < 34 && cross && y > 9 && orb(z + 13, y - 19, 10)) return WEB;
		// chandeliers
		if (ax <= 2 && !cross && z > -34 && mod(z, 16) == 12) { if (y == 14 && ax == 0) return "silk_lamp"; if (y == 14 && ax <= 2) return "minecraft:soul_lantern"; if (y == 15) return ax == 2 ? "silkstone_brick_wall" : "polished_silkstone"; if (y > 15 && ax == 0) return "minecraft:chain"; }
		// pews, half of them broken
		if (y == 1) {
			if (ax <= 1 && z > -33 && z < 45) return "minecraft:red_carpet";
			if (ax >= 3 && ax <= 6 && z >= -2 && z <= 38 && mod(z, 3) == 0 && noise(x * .3, 9, z * .3) < .62) return "gloamwood_stairs[facing=south]";
			if (ax >= 16 && ax <= 17 && !cross && mod(z, 8) == 0) return "silkstone_brick_slab"; if (ax == 17 && h < .10) return h < .05 ? candle(h) : "minecraft:decorated_pot";
			if (ax > 22 && ax < 33 && Math.abs(z + 13) == 6 && ax % 4 == 0) return "silkstone_brick_slab[type=double]";
		}
		if (y == 2 && (ax >= 16 && ax <= 17 && !cross && mod(z, 8) == 0 || ax > 22 && ax < 33 && Math.abs(z + 13) == 6 && ax % 4 == 0)) return h < .5 ? "minecraft:skeleton_skull" : candle(h);
		if (y == 15 && ax == 11 && Math.abs(bay) <= 2 && !cross && z < 40) return "silkstone_brick_wall";
		if (y == 15 && ax > 12 && z < 34 && h < .035) return h < .02 ? "egg_sac" : "minecraft:barrel";
		if (y == 15 && ax == 14 && z == 12) return "brood_nest[who=0]";
		if (y == 20 && ax == 14 && mod(z, 8) == 0 && z < 34) return "cocoon";
		if (ax > 11 && y > 8 && noise(x * .3, y * .3, z * .3) > .76 && h < .4) return WEB;
		return AIR;
	}
	private String cryptInside(int x, int y, int z, double h) {
		int ax = Math.abs(x);
		if (ax >= 11 && z >= 17 && z <= 32) { // the flight down from the aisle
			int s = z - 31; // y of the step at this z
			return y == s && ax >= 13 && s > -11 ? "silkstone_brick_stairs[facing=south]" : y < s && ax >= 13 ? "silkstone_bricks" : AIR;
		}
		if (mod(x + 3, 6) == 0 && mod(z, 7) == 0 && ax < 11) return y == -10 ? "chiseled_silkstone" : "silk_pillar";
		if (y == -10) {
			if (mod(x, 6) == 0 && Math.abs(mod(z, 7) - 3) <= 1 && ax > 0) return "polished_silkstone";
			if (ax == 0 && mod(z, 14) == 10) return "brood_nest[who=0]";
			if (h < .03) return h < .012 ? "minecraft:skeleton_skull" : h < .02 ? "egg_sac" : candle(h);
		}
		if (y == -9 && mod(x, 6) == 0 && Math.abs(mod(z, 7) - 3) <= 1 && ax > 0) return mod(z, 7) == 3 && h < .5 ? "minecraft:skeleton_skull" : "silkstone_brick_slab";
		if (y == -4 && mod(x, 6) == 0 && mod(z, 7) == 0) return "silk_lamp";
		return y > -7 && h < .05 ? WEB : AIR;
	}

	// ------------------------------------------------------------------ the Well of Mothers

	private static final int ROOMS = 15, TURN = 16;
	private static double roomAngle(int i) { return i * 2 * Math.PI * .4 + .55; }
	private static double ramp(double q) { return ((q + Math.PI) / (2 * Math.PI)) % 1 * TURN; }
	private static final double[] COS = new double[ROOMS], SIN = new double[ROOMS]; private static final int[] FLOOR = new int[ROOMS];
	static { for (int i = 0; i < ROOMS; i++) { COS[i] = Math.cos(roomAngle(i)); SIN[i] = Math.sin(roomAngle(i)); FLOOR[i] = floorOf(i); } }
	private static int roomFloor(int i) { return FLOOR[i]; }
	private static int floorOf(int i) { double q = Math.atan2(Math.sin(roomAngle(i)), Math.cos(roomAngle(i))); return (int) Math.round(1 + ramp(q)) + TURN * (i / 3); }
	private static double shaft(int y) { return 20 + 1.6 * Math.sin(y * .21) - (y > 98 ? (y - 98) * (y - 98) * .7 : 0); }
	/** The room behind the wall: 1 inside, 0 not. */
	private static int chamber(int x, int y, int z) {
		int dd = x * x + z * z; if (dd < 289 || dd > 1444) return -1;
		for (int i = 0; i < ROOMS; i++) {
			int f = roomFloor(i); if (y < f || y > f + 8) continue;
			double u = x * COS[i] + z * SIN[i], v = -x * SIN[i] + z * COS[i];
			if (u > 0 && Math.hypot(u - 30, v) < 6.2 && y - f <= 3 + Math.sqrt(Math.max(0, 28 - (u - 30) * (u - 30) - v * v)) * .8) return i;
			if (u > 17 && u < 26 && Math.abs(v) <= 1.6 && y - f <= 3) return i;
		}
		return -1;
	}
	private static boolean hollow(int x, int y, int z) {
		if (y < 1 || y > 102) return false;
		double d = Math.hypot(x, z);
		if (d <= shaft(y)) return true;
		if (Math.abs(z) <= 1 && x < 0 && y >= 97 - 0 && y <= 100) return true;
		return chamber(x, y, z) >= 0;
	}
	private String well(int x, int y, int z) {
		double d = Math.hypot(x, z), q = Math.atan2(z, x);
		if (!hollow(x, y, z)) {
			if (y <= 0 && d < 22) return y == 0 ? d > 6 && d < 13.5 ? "minecraft:water" : d < 5 ? "chiseled_silkstone" : "silkstone_tiles" : "silkstone";
			for (int k = 1; k <= 2; k++) if (hollow(x + k, y, z) || hollow(x - k, y, z) || hollow(x, y, z + k) || hollow(x, y, z - k) || k == 1 && (hollow(x, y + 1, z) || hollow(x, y - 1, z)) || k == 2 && d < 21 && hollow(x, y - 2, z)) {
				if (d < shaft(y) + 2.5) { int band = mod(y, 16); if (band == 0) return "chiseled_silkstone"; if (Math.abs(Math.sin(q * 8)) < .09) return "silk_pillar"; if (band == 9 && Math.abs(Math.sin(q * 8 + 1.57)) < .12) return "silk_lamp"; if (noise(x * .13, y * .10, z * .13) > .70) return "silk_block"; }
				return aged("silkstone_bricks", "cracked_silkstone_bricks", "silkstone", x, y, z);
			}
			return null;
		}
		double h = hash(x, y, z), R = shaft(y);
		int room = chamber(x, y, z);
		if (room >= 0 && d > R) return cell(room, x, y, z, h);
		if (x < -R && y >= 97) return AIR;
		String s = ledge(x, y, z, d, q, R, h); if (!s.equals(AIR)) return s;
		// bridges that climb half a turn
		for (int k = 1; k < 6; k++) {
			boolean ax = k % 2 == 1; int a = ax ? x : z, b = ax ? z : x; if (Math.abs(a) > 17 || Math.abs(b) > 2) continue;
			double S = 1 + TURN * k + (ax ? 0 : 4) + 8 * Math.max(0, Math.min(1, (a + 14.5) / 29)); int f = (int) Math.floor(S);
			if (Math.abs(b) <= 1) { if (y == f - 1) return "gloamwood_planks"; if (y == f && S - f >= .5) return "gloamwood_slab"; }
			else { if (y == f - 1) return "gloamwood_log[axis=" + (ax ? "x" : "z") + "]"; if (y == f || y == f + 1 && mod(a, 4) == 0) return mod(a, 4) == 0 ? y == f ? "minecraft:dark_oak_fence" : "minecraft:lantern" : AIR; }
		}
		// two webs from wall to wall, soft enough to break a fall
		for (int lv : new int[] {38, 70}) { double sag = lv - 3 * Math.cos(Math.min(1, d / 16) * Math.PI / 2); if (d < 15.4 && y == (int) Math.floor(sag) && (orb(x, z, 15.6) || d < 4)) return d < 3 ? "silk_block" : WEB; if (d < 3 && y == (int) Math.floor(sag) + 1) return x == 0 && z == 0 ? "brood_nest[who=0]" : h < .5 ? "egg_sac" : AIR; }
		// the long cocoons
		for (int i = 0; i < 9; i++) { double a = i * 2.4, r = 5 + i % 3 * 3; int px = (int) Math.round(Math.cos(a) * r), pz = (int) Math.round(Math.sin(a) * r), top = 30 + i * 8 % 60, len = 7 + i % 3 * 3; if (x == px && z == pz && y > top && y < 94) return y > 68 && top < 66 || y > 36 && top < 34 ? AIR : "minecraft:chain"; if (Math.pow((x - px) / 1.7, 2) + Math.pow((z - pz) / 1.7, 2) + Math.pow((y - top + len / 2.0) / (len / 2.0), 2) < 1) return h < .12 ? "webbed_silkstone" : "silk_block"; }
		if (y == 1) { if (d < 5.6) return d > 4.6 ? stair("silkstone_brick", -x, -z) : "silk_bricks"; if (Math.abs(z) <= 1 && d < 14) return "silkstone_brick_slab"; if (d >= 13.5 && h < .05) return h < .02 ? "egg_sac" : h < .035 ? "minecraft:skeleton_skull" : candle(h); }
		if (y == 2 && x == 0 && z == 0) return "altar[boss=" + (hash(4, 4, 4) < .5 ? 1 : 0) + "]";
		if (y >= 2 && y < 9 && Math.abs(Math.abs(x) - 9) < 1 && Math.abs(Math.abs(z) - 9) < 1) return y == 8 ? "silk_lamp" : "silk_pillar";
		return AIR;
	}
	/** The way along the wall: one turn is sixteen blocks, half a block at a time. */
	private String ledge(int x, int y, int z, double d, double q, double R, double h) {
		if (d < R - 5.2) return AIR;
		double t = ramp(q);
		for (int k = 0; k < 7; k++) {
			double S = 1 + t + TURN * k; if (S > 97.4) break;
			int f = (int) Math.floor(S); boolean half = S - f >= .5; int feet = half ? f + 1 : f;
			if (y == f - 1) return d > R - 1 ? "silkstone_bricks" : "silkstone_tiles";
			if (y == f && half) return "silkstone_brick_slab";
			if (y == f - 2 && y > 0) return h < .05 ? "silk_lamp" : "silkstone_bricks";
			if (y == feet && d < R - 4.2 && !bridgeMouth(x, z)) return Math.abs(q % .3927) < .07 ? "silkstone_brick_wall" : h < .7 ? "silkstone_brick_slab" : AIR;
			if (y == feet && d > R - 1.5 && d < R - .4 && h < .10) return h < .05 ? "minecraft:decorated_pot" : candle(h);
		}
		return AIR;
	}
	private static boolean bridgeMouth(int x, int z) { return Math.min(Math.abs(x), Math.abs(z)) <= 2; }
	private String cell(int i, int x, int y, int z, double h) {
		int f = y - roomFloor(i); double q = roomAngle(i), u = x * Math.cos(q) + z * Math.sin(q) - 30, v = -x * Math.sin(q) + z * Math.cos(q), r = Math.hypot(u, v);
		if (u < -4.5) return AIR;
		boolean edge = r > 4.7 && !(u < -3 && Math.abs(v) < 2.2) && !(u > 1.6 && Math.abs(v) < 2);
		switch (i % 6) {
			case 0 -> { if (edge && f < 3) return f == 1 && h < .4 ? "minecraft:skeleton_skull" : f == 0 ? "bone_tiles" : AIR; }
			case 1 -> { if (edge && f < 5) return h < .1 ? "minecraft:chiseled_bookshelf" : "minecraft:bookshelf"; }
			case 2 -> { if (f == 0 && x == (int) Math.round(Math.cos(q) * 30) && z == (int) Math.round(Math.sin(q) * 30)) return "brood_nest[who=0]"; if (f == 0 && h < .22 && r > 1.8) return "egg_sac"; if (edge && f < 4 && h < .7) return "silk_block"; }
			case 3 -> { if (edge && f <= (h * 3)) return h < .3 ? "minecraft:gold_block" : "minecraft:raw_gold_block"; }
			case 4 -> { if (f == 4 && h < .3 && r > 1.5) return "cocoon"; if (edge && f == 0 && h < .5) return "minecraft:barrel"; }
			default -> { if (edge && f == 0 && h < .6) return h < .3 ? "minecraft:smithing_table" : "polished_silkstone"; if (edge && f == 2 && h < .4) return "skull_wall"; }
		}
		if (r < .8 && f == 6) return "silk_lamp";
		return f > 4 && h < .16 ? WEB : AIR;
	}

	// ------------------------------------------------------------------ the Citadel of Ash

	private String cinder(int x, int y, int z) { return aged("cinder_bricks", "cracked_cinder_bricks", "smoulder_stone", x, y, z); }
	private String citadel(int x, int y, int z) {
		int ax = Math.abs(x), az = Math.abs(z), m = Math.max(ax, az);
		double h = hash(x, y, z), corner = Math.hypot(ax - 46, az - 46), gate = Math.hypot(ax - 9, z - 47), turret = Math.hypot(ax - 21, az - 21);
		// towers of the wall
		if (corner < 9.6) return tower(x, y, z, corner, 32, 9, Math.atan2(az - 46, ax - 46), h, ax < 46 && az < 46 && Math.abs(ax - az) <= 1);
		if (gate < 6.2 && z > 40) { String t = tower(x, y, z, gate, 24, 5.6, Math.atan2(z - 47, ax - 9), h, false); if (t != null) return t; }
		// the wall itself, with a walk on top and a flight of steps inside
		if (m >= 44 && m <= 49) {
			if (z > 0 && ax <= 4 && y >= 1 && y <= 6 + ogive(ax, 5, 6)) return z == 47 && y > 6 ? "minecraft:iron_bars" : AIR;
			if (y < 0) return "?cinder_rock"; if (y == 0) return "polished_cinder";
			int along = ax > az ? z : x;
			if (y <= 15) return m == 49 && mod(along, 8) == 0 || y == 14 ? "polished_cinder" : y == 7 && m == 44 && mod(along, 8) == 4 ? "ember_lamp" : cinder(x, y, z);
			if (m == 49) return y <= 17 && mod(along, 4) < 2 || y == 16 ? cinder(x, y, z) : AIR;
			return y == 16 && m == 44 ? "cinder_brick_wall" : y == 16 && m == 48 && h < .02 ? "minecraft:barrel" : y < 34 ? AIR : null;
		}
		if (m > 49) { // outside: a road and a few stakes
			if (z > 0 && ax <= 3) return y == 0 ? h < .3 ? "charred_soil" : "polished_cinder" : y < 0 && y > -5 ? "?cinder_rock" : y > 0 && y < 12 ? AIR : null;
			if (y <= 0) return y > -3 && m < 53 ? "?charred_soil" : null;
			return m < 53 && y < 12 ? h < .9 ? AIR : null : null;
		}
		// the keep
		if (ax <= 21 && az <= 21 || turret < 5.6) return keep(x, y, z, ax, az, turret, h);
		if (y < -10) return null;
		if (y < 0) return "?" + (y > -3 ? "charred_soil" : "cinder_rock");
		if (y > 40) return null;
		// steps to the wall walk
		if (x >= 41 && x <= 43 && z >= -8 && z <= 8) { int s = z + 8; if (y <= s && y > 0) return y == s ? "cinder_brick_stairs[facing=south]" : "cinder_bricks"; }
		if (x >= 41 && x <= 43 && z >= 9 && z <= 11 && y > 0 && y <= 15) return y == 15 ? "polished_cinder" : cinder(x, y, z);
		if (y == 0) { if (ax <= 3 && z > 0) return ax == 3 ? "chiseled_cinder" : "polished_cinder"; double n = noise(x * .12, 1, z * .12); return Math.abs(m - 32) <= 1 && n < .7 ? "smoulder_stone" : n > .66 ? "ember_moss" : n > .5 ? "charred_soil" : n > .34 ? "ash_block" : "ember_gravel"; }
		// a smithy to the west, a chapel to the east
		int sx = x + 34, sz = z; if (Math.abs(sx) <= 7 && Math.abs(sz) <= 7) return house(sx, y, sz, h, true);
		sx = x - 34; if (Math.abs(sx) <= 7 && Math.abs(sz) <= 7) return house(-sx, y, sz, h, false);
		// lamps along the road, statues, dead trees, graves
		if (ax == 6 && z > 23 && z < 43 && mod(z, 7) == 0) return y == 1 ? "polished_cinder" : y < 5 ? "cinder_brick_wall" : y == 5 ? "ember_lamp" : AIR;
		for (int i = 0; i < 2; i++) { String s = idol(ax - 14, y, z - 34 + 0); if (s != null) return s; }
		for (int i = 0; i < 6; i++) { double a = 2.2 + i * .75; String t = snag(x - (int) (Math.cos(a) * 34), y, z - (int) (Math.sin(a) * -34 * .9) + 2, i); if (t != null && !(ax < 5 && z > 0)) return t; }
		if (z < -26 && z > -40 && ax > 6 && ax < 30 && mod(x, 5) == 0 && mod(z, 5) == 0) { if (y == 1) return "cinder_bricks"; if (y == 2) return h < .7 ? "cinder_brick_wall" : AIR; }
		if (z < -26 && z > -40 && ax > 6 && ax < 30 && mod(x, 5) == 0 && mod(z, 5) == 1 && y == 1 && h < .25) return "minecraft:skeleton_skull";
		if (y == 1 && (x == 38 && z == -38 || x == -38 && z == -38)) return "brood_nest[who=1]";
		if (y <= 2 && Math.hypot(ax - 38, z + 38) < 4 && h < .3) return y == 1 ? h < .15 ? "egg_sac" : "silk_block" : WEB;
		if (y == 1) { double n = noise(x * .12, 1, z * .12); if (h < .10 && n > .5) return h < .06 ? "ash_grass" : h < .08 ? "coal_fern" : "fire_lily"; }
		return AIR;
	}
	/** Round tower: rooms of eight, a stair along the wall, a pointed roof. */
	private String tower(int x, int y, int z, double d, int top, double R, double a, double h, boolean door) {
		if (d > R + .5) return y > 0 && y < top && d < R + 1.2 ? null : y > top && y < top + 3 && d < R + 1 ? "polished_cinder" : null;
		if (y < 0) return "?cinder_rock"; if (y == 0) return "polished_cinder";
		if (y > top) { double r = (R + 1) * (1 - (y - top) / (R * 2.1)); return d <= r ? d > r - 1.7 ? (Math.abs(Math.sin(a * 4)) < .2 ? "polished_cinder" : "minecraft:deepslate_tiles") : AIR : d < R + .5 && y == top + 1 ? "polished_cinder" : d < R ? AIR : null; }
		boolean way = door && d > 4 && (y >= 1 && y <= 4 || y >= 16 && y <= 19) || Math.min(Math.abs(Math.abs(x) - 46), Math.abs(Math.abs(z) - 46)) <= 1 && R > 6 && d > 4 && y >= 16 && y <= 18;
		if (way) return AIR;
		if (d > R - 1.7) { if (mod(y, 8) == 5 && Math.abs(Math.sin(a * 2)) < .12) return "minecraft:iron_bars"; return mod(y, 8) == 0 ? "polished_cinder" : cinder(x, y, z); }
		if (R < 6) return y == 0 || mod(y, 8) == 0 && y < top ? "cinder_bricks" : AIR;
		if (d < .9) return "cinder_pillar";
		if (d < 4.2 && y <= 25) return winds(y, a, -Math.PI * .75, 0, 15, 25) ? "cinder_bricks" : AIR;
		if (d >= 4.2 && (y == 15 || y == 25)) return "emberwood_planks";
		if (d < 4.2 && y == 26) return AIR;
		if ((y == 1 || y == 16 || y == 26) && h < .10 && d > 5.4) return h < .04 ? "minecraft:barrel" : h < .07 ? "minecraft:hay_block" : "egg_sac";
		if ((y == 14 || y == 24 || y == 31) && h < .06) return h < .03 ? "ember_lamp" : "cocoon";
		return AIR;
	}
	private String keep(int x, int y, int z, int ax, int az, double turret, double h) {
		// four corner stairs; the back two go down to the cells
		if (turret < 5.6) {
			boolean deep = z < 0; if (y < (deep ? -12 : 0)) return "?cinder_rock"; if (y == (deep ? -12 : 0)) return "polished_cinder";
			if (y > 52) { double r = 6.4 * (1 - (y - 52) / 13.0); return turret <= r ? turret > r - 1.6 ? "minecraft:deepslate_tiles" : AIR : null; }
			boolean in = ax < 21 && az < 21 && Math.abs(ax - az) <= 1 && turret > 2.9;
			for (int f : new int[] {-12, 0, 18, 28, 38}) if (in && (deep || f >= 0) && y > f && y <= f + 3) return AIR;
			if (turret > 4) return Math.abs(Math.sin(Math.atan2(az - 21, ax - 21) * 2)) < .15 && mod(y, 9) == 5 && y > 0 ? "minecraft:iron_bars" : mod(y, 10) == 8 ? "polished_cinder" : cinder(x, y, z);
			if (turret < .9) return "cinder_pillar"; if (y > 38) return y == 51 ? "ember_lamp" : AIR;
			for (int f : new int[] {0, 18, 28, 38}) if (y == f && in) return "cinder_bricks";
			double a = Math.atan2(az - 21, ax - 21), w = -Math.PI * .75;
			return (deep ? winds(y, a, w, -12, 0, 18, 28, 38) : winds(y, a, w, 0, 18, 28, 38)) ? "cinder_bricks" : AIR;
		}
		int m = Math.max(ax, az);
		if (y < -12) return "?cinder_rock";
		if (y < 0) { // the cells
			if (m > 17 || y == -12 || y >= -4) return y == -12 ? "smoulder_stone" : cinder(x, y, z);
			if (ax >= 7 && mod(z + 3, 6) == 0 && ax > 6) return cinder(x, y, z);
			if (ax == 6 && Math.abs(z) < 16) return mod(z + 3, 6) == 0 ? "cinder_pillar" : mod(z, 6) == 0 && y < -8 ? AIR : "minecraft:iron_bars";
			if (y == -11 && ax > 6) { if (ax == 16 && mod(z, 6) == 1) return "minecraft:hay_block"; if (h < .06) return h < .03 ? "minecraft:skeleton_skull" : "minecraft:bone_block"; if (x == -14 && z == -12) return "brood_nest[who=1]"; }
			if (y == -5 && ax > 7 && h < .10) return h < .05 ? "cocoon" : "minecraft:chain"; if (y == -5 && ax == 0 && mod(z, 6) == 0) return "ember_lamp";
			return AIR;
		}
		if (y == 0) return m > 19 ? "polished_cinder" : ax <= 1 ? "ash_stone" : (mod(x, 5) == 0 || mod(z, 5) == 0) ? "chiseled_cinder" : "polished_cinder";
		if (y > 41) return null;
		if (m >= 20) { // outer wall, high windows, the door
			if (z > 0 && ax <= 2 && y <= 5 + ogive(ax, 3, 4)) return AIR;
			if (y >= 39) return m == 21 && (y == 39 || mod(x + z, 4) < 2 && y == 40) ? cinder(x, y, z) : AIR;
			int along = ax > az ? z : x, t = Math.abs(mod(along + 4, 8) - 4);
			if (y >= 7 && y <= 13 && t <= 1 && Math.abs(along) < 15) return y == 13 && t == 1 ? cinder(x, y, z) : m == 21 ? "minecraft:orange_stained_glass" : AIR;
			if ((y >= 21 && y <= 24 || y >= 31 && y <= 34) && t == 0 && Math.abs(along) < 15) return m == 21 ? "minecraft:iron_bars" : AIR;
			return y == 17 || y == 27 || y == 37 || y == 1 ? "polished_cinder" : m == 21 && t == 4 ? "cinder_pillar" : cinder(x, y, z);
		}
		if (y < 18) return hall(x, y, z, ax, az, h);
		if (y == 18 || y == 28 || y == 38) return y == 18 && ax <= 7 && az <= 11 ? AIR : y == 38 ? m > 17 ? "polished_cinder" : (Math.abs(Math.hypot(x, z) - 9) < .7 ? "ember_lamp" : "cinder_bricks") : (x + z & 3) == 0 ? "cinder_bricks" : "emberwood_planks";
		if (y < 28) { // a library around the opening over the hall
			int f = y - 18; boolean rim = ax == 8 && az <= 12 || az == 12 && ax <= 8;
			if (rim && f == 1) return mod(x + z, 4) == 0 ? "ember_lamp" : "cinder_brick_wall";
			if (m == 19 && f < 7 && Math.min(ax, az) < 14 && mod(ax > az ? z : x, 8) != 0) return f == 6 ? "emberwood_slab" : h < .04 ? WEB : "minecraft:bookshelf";
			if (ax >= 12 && ax <= 13 && az >= 4 && az <= 10 && az != 7 && f < 4) return f == 3 && h < .5 ? "emberwood_slab" : "minecraft:bookshelf";
			if (f == 1 && ax == 16 && az == 0) return "minecraft:lectern[facing=" + (x > 0 ? "west" : "east") + "]";
			return f > 6 && h < .06 ? WEB : AIR;
		}
		if (y < 38) { // where the garrison slept
			int f = y - 28; if (ax % 9 == 0 && az % 9 == 0 && m > 0 && m < 19) return f == 9 ? "polished_cinder" : f == 4 ? "ember_lamp" : "cinder_pillar";
			if (ax >= 17 && az < 13 && mod(z, 3) != 0) return f == 1 ? "emberwood_planks" : f == 2 && h < .8 ? mod(z, 3) == 1 ? "minecraft:white_carpet" : "minecraft:red_carpet" : AIR;
			if (f == 1 && ax < 3 && az < 6) return h < .7 ? "emberwood_slab[type=top]" : AIR; if (f == 1 && az == 19 && ax < 13 && h < .4) return h < .2 ? "minecraft:barrel" : "minecraft:smithing_table";
			if (f == 2 && ax < 3 && az < 6 && h < .15) return candle(h);
			return f == 8 && h < .05 ? "cocoon" : AIR;
		}
		// roof: the ring where somebody is called
		if (y == 39 && x == 0 && z == 0) return "altar[boss=" + (hash(8, 8, 8) < .5 ? 3 : 7) + "]";
		if (ax == 9 && az == 9 && y < 42) return y == 41 ? "ember_lamp" : "cinder_pillar";
		return AIR;
	}
	private String hall(int x, int y, int z, int ax, int az, double h) {
		if (ax == 11 && mod(z, 7) == 0 && az < 18) return y == 1 || y == 13 ? "chiseled_cinder" : y == 6 ? "ember_lamp" : "cinder_pillar";
		if (y >= 14 && mod(z, 7) == 0 && (ax >= 9 || y >= 16 && ax >= 8)) return "polished_cinder";
		int back = z + 19;
		if (z < -12 && ax <= 5) { if (y == 1 && z < -13) return z == -14 ? "cinder_brick_stairs[facing=north]" : "polished_cinder"; if (y == 2 && z < -15 && ax < 5) return z == -16 ? "cinder_brick_stairs[facing=north]" : "cinder_bricks"; }
		if (back <= 1 && ax <= 2 && y > 2 && y < 12) return ax == 0 && y == 9 ? "ember_lamp" : y > 9 + (2 - ax) ? AIR : back == 0 ? ax == 0 ? "chiseled_cinder" : "cinder_pillar" : y == 3 ? ax == 0 ? "cinder_brick_stairs[facing=north]" : ax == 1 ? "cinder_brick_wall" : AIR : AIR;
		if (ax >= 14 && ax <= 17 && az < 14 && y == 1 && mod(z, 7) == 3) return "emberwood_stairs[facing=" + (x > 0 ? "east" : "west") + "]";
		if (y == 1 && ax >= 4 && ax <= 6 && az <= 9) return "emberwood_slab[type=top]"; if (y == 2 && ax == 5 && az <= 9 && h < .5) return h < .3 ? candle(h) : "minecraft:decorated_pot";
		if (y == 1 && ax <= 1 && z > -13) return "minecraft:red_carpet";
		if (ax == 0 && mod(z, 7) == 0 && az < 10 && z != 0) return y == 11 ? "ember_lamp" : AIR;
		if (ax == 19 && az < 17 && y >= 3 && y <= 12 && mod(z + 4, 8) == 0) return y == 12 ? "polished_cinder" : "black_silk";
		if (y > 11 && noise(x * .25, y * .25, z * .25) > .74 && h < .45) return WEB;
		return AIR;
	}
	private String house(int x, int y, int z, double h, boolean forge) {
		int ax = Math.abs(x), az = Math.abs(z), m = Math.max(ax, az); int roof = 6 + (7 - az);
		if (y > roof) return AIR; if (y == roof || y == roof - 1 && y > 5) return m == 7 && y < roof ? "emberwood_planks" : az == 0 ? "polished_cinder" : "minecraft:deepslate_tiles";
		if (m == 7) { if (x == 7 && az <= 1 && y <= 3) return AIR; return ax == 7 && az == 7 || y == 5 ? "emberwood_log" : y == 3 && (ax < 7 && ax % 4 == 0 && ax > 0) ? "minecraft:orange_stained_glass" : y > 5 ? "emberwood_planks" : cinder(x, y, z); }
		if (forge) {
			if (x <= -4 && az <= 1) return y == 1 ? (x == -4 ? "cinder_bricks" : az == 0 && x == -5 ? "minecraft:lava" : "cinder_bricks") : x == -6 ? "cinder_bricks" : y > 3 ? "cinder_bricks" : AIR;
			if (y == 1) { if (x == -1 && z == 0) return "minecraft:anvil"; if (az == 6 && ax < 6 && h < .7) return h < .2 ? "minecraft:blast_furnace[facing=" + (z > 0 ? "north" : "south") + "]" : h < .4 ? "minecraft:barrel" : h < .5 ? "minecraft:smithing_table" : "minecraft:coal_block"; }
		} else {
			if (y == 1) { if (x == -4 && az <= 1) return "chiseled_cinder"; if (x == -4 && z == 3) return "brood_nest[who=0]"; if (az >= 2 && az <= 4 && x > -2 && x < 5 && x % 2 == 0) return "emberwood_stairs[facing=east]"; }
			if (y == 2 && x == -4 && az <= 1) return candle(h); if (x == -6 && y < 6 && az % 2 == 0) return "crimson_silk";
		}
		return y == 7 && x % 3 == 0 && z == 0 ? "ember_lamp" : y > 7 && h < .10 ? WEB : AIR;
	}
	/** A spider of stone on a plinth. */
	private static String idol(int x, int y, int z) {
		int ax = Math.abs(x), az = Math.abs(z); if (ax > 5 || az > 5) return null;
		if (y <= 3) return ax <= 2 && az <= 2 && y > 0 ? y == 3 || y == 1 ? "polished_cinder" : "chiseled_cinder" : null;
		if (y == 5 || y == 6) { if (ax <= 1 && z >= -2 && z <= 0) return "cinder_bricks"; if (y == 5 && ax == 0 && z == 1) return "cinder_bricks"; if (y == 5 && ax == 1 && z == 1) return "ember_lamp"; }
		if (ax >= 2 && ax <= 4 && (z == 1 || z == -1 || z == -3)) { int e = ax == 2 ? 6 : ax == 3 ? 7 : -1; if (y == e) return "cinder_brick_slab"; if (ax == 4 && y >= 4 && y <= 6) return "cinder_brick_wall"; }
		return null;
	}
	/** A burnt tree. */
	private String snag(int x, int y, int z, int i) {
		if (Math.abs(x) > 6 || Math.abs(z) > 6 || y > 13) return null;
		if (x == 0 && z == 0 && y < 9 + i % 3) return "emberwood_log";
		for (int k = 0; k < 4; k++) { double a = k * 1.57 + i, l = 2 + (k + i) % 3; int b = 4 + k * 2; double u = x * Math.cos(a) + z * Math.sin(a), v = Math.abs(-x * Math.sin(a) + z * Math.cos(a)); if (u > .3 && u <= l && v < .6 && y == b + (int) (u * .5)) return "emberwood_log[axis=" + (Math.abs(Math.cos(a)) > .7 ? "x" : "z") + "]"; if (Math.hypot(u - l, v) < 2.1 && Math.abs(y - b - 2) < 1.4 && hash(x, y + i * 9, z) < .55) return "emberwood_leaves[persistent=true]"; }
		return null;
	}

	// ------------------------------------------------------------------ the bones of the Titan

	private static double capsule(double x, double y, double z, double ax, double ay, double az, double bx, double by, double bz) { double vx = bx - ax, vy = by - ay, vz = bz - az, t = Math.max(0, Math.min(1, ((x - ax) * vx + (y - ay) * vy + (z - az) * vz) / (vx * vx + vy * vy + vz * vz))); return Math.sqrt(Math.pow(x - ax - vx * t, 2) + Math.pow(y - ay - vy * t, 2) + Math.pow(z - az - vz * t, 2)); }
	private String bone(int x, int y, int z) { double n = noise(x * .22, y * .22, z * .22); return n > .72 ? "fossil_cobble" : n < .26 ? "bone_gravel" : n > .55 ? "polished_fossil" : "fossil_rock"; }
	private String titan(int x, int y, int z) {
		int ax = Math.abs(x); double h = hash(x, y, z);
		// skull: a hall with two windows
		double kx = x / 15.0, ky = (y - 11) / 14.5, kz = (z + 62) / 19.0, k = kx * kx + ky * ky + kz * kz;
		if (z < -40 && k < 1.02) {
			boolean socket = Math.hypot(ax - 7, y - 13) < 4.3 && z > -52, nose = ax <= 1.5 - 0 && y > 5 && y < 10 && z > -50, mouth = ax <= 5 && y >= 1 && y <= 4 && z > -60;
			double in = Math.pow(x / 12.4, 2) + Math.pow((y - 11) / 12.0, 2) + Math.pow((z + 62) / 16.2, 2);
			if (y == 0) return "bone_tiles"; if (y < 0) return "?fossil_soil";
			if (mouth) { if (y == 4 && z > -47 && ax % 2 == 1) return "silk_pillar"; return AIR; }
			if (socket) return Math.hypot(ax - 7, y - 13) > 3.4 ? "polished_fossil" : z < -50 && z >= -52 ? "marrow_lamp" : in < 1 || z > -52 ? AIR : bone(x, y, z);
			if (nose) return AIR;
			if (in < 1) return skull(x, y, z, ax, h);
			return bone(x, y, z);
		}
		if (z < -40 && z > -47 && ax <= 7 && y >= 5 && y <= 6 && k < 1.35) return ax % 2 == 1 ? "silk_pillar" : null; // teeth
		double t = z / 60.0, W = 27 * Math.sqrt(Math.max(.02, 1 - t * t)), H = 33 * Math.sqrt(Math.max(.02, 1 - t * t * .9));
		// ribs lean back; two of them are broken
		if (z > -44 && z < 52) for (int i = -4; i <= 4; i++) {
			double rz = i * 10 + (H - y) * .16, off = z - rz; if (Math.abs(off) > 2.3 || y < -6) continue;
			double e = Math.hypot(x / W, (y - H * .36) / (H * .64)); double dist = Math.abs(e - 1) * Math.min(W, H * .64);
			if (y < H * .36 && ax < W * .62) continue;
			if (i == 2 && x > 0 && y < H * .62 && y > 6 || i == -3 && x < 0 && y < H * .5) continue;
			double th = 1.9 + .5 * Math.sin(y * .3); if (dist * dist / (th * th) + off * off / 4.4 < 1) return bone(x, y, z);
		}
		// spine
		if (z > -48 && z < 74) { double sy = z < 52 ? H : Math.max(2, 33 * Math.sqrt(.02 + Math.max(0, 1 - .75 * .9)) - (z - 52) * .7), v = mod(z, 5) / 5.0, r = (z < 40 ? 3.4 : 3.4 - (z - 40) * .06) - (v < .2 ? 1 : 0); if (Math.hypot(x, y - sy) < r) return v < .2 ? "marrow_block" : bone(x, y, z); if (mod(z, 10) < 3 && ax < 1.3 && y > sy && y < sy + 9 - mod(z, 10) * 1.6 && z < 50) return bone(x, y, z); if (mod(z, 10) < 2 && ax < 8 && Math.abs(y - sy - 1 + ax * .2) < 1.1) return bone(x, y, z); }
		// arms reaching forward along the ground
		double arm = Math.min(capsule(ax, y, z, 22, 24, -36, 38, 17, -8), capsule(ax, y, z, 38, 17, -8, 33, 1, 26)); if (arm < 2.3) return bone(x, y, z); if (Math.hypot(Math.hypot(ax - 38, y - 17), z + 8) < 3.6 || Math.hypot(Math.hypot(ax - 22, y - 24), z + 36) < 4) return "polished_fossil";
		for (int f = 0; f < 4; f++) { double a = .5 + f * .32; double c = capsule(ax, y, z, 33, 1, 27, 33 + Math.cos(a) * 9 - 3, 3.5, 27 + Math.sin(a) * 7), q = capsule(ax, y, z, 33 + Math.cos(a) * 9 - 3, 3.5, 27 + Math.sin(a) * 7, 33 + Math.cos(a) * 13 - 4, 0, 27 + Math.sin(a) * 12); if (Math.min(c, q) < 1.15) return bone(x, y, z); }
		String o = ossuary(x, y, z, ax, h); if (o != null) return o;
		// the processional way under the ribs
		double body = Math.hypot(ax / 19.0, z / 47.0);
		if (y == 0) { if (ax <= 9 && z > -46 && z < 62) return ax <= 1 ? "polished_fossil" : ax == 9 ? "chiseled_fossil" : noise(x * .2, 5, z * .2) > .7 ? "ossuary_sand" : "bone_tiles"; if (body < 1.15) return noise(x * .15, 5, z * .15) > .55 ? "marrow_moss" : "fossil_soil"; return null; }
		if (y < 0) return body < 1.2 || ax <= 9 && z > -46 && z < 62 ? "?fossil_soil" : null;
		if (body < 1.1 || ax <= 9 && z > -47 && z < 62 && y < 14) {
			if (ax == 8 && mod(z, 10) == 5 && z < 50) { if (y < 10) return y == 1 || y == 9 ? "chiseled_fossil" : "fossil_pillar"; if (y == 10) return "marrow_lamp"; }
			if (z > -42 && z < 44) { // webs hung between the ribs
				int c = mod(z + 5, 10) - 5; double wy = y - 17; if ((mod(Math.floorDiv(z + 5, 10), 2) == 0) && Math.abs(x - (H - y) * 0) < 99 && mod(z, 20) == 0 && y > 11 && orb(x, wy, 11)) return Math.hypot(x, wy) < 1.5 ? "silk_block" : WEB;
			}
			if (y == 1) {
				if (ax == 14 && (z == 10 || z == -20)) return "brood_nest[who=2]"; if (Math.hypot(ax - 14, z - 10) < 3.4 && h < .4 || Math.hypot(ax - 14, z + 20) < 3.4 && h < .4) return h < .2 ? "egg_sac" : "silk_block";
				if (ax > 9 && h < .12) return h < .05 ? "dry_grass" : h < .08 ? "fossil_fern" : h < .1 ? "marrow_tulip" : "minecraft:skeleton_skull";
				if (ax == 7 && mod(z, 10) == 0 && h < .8) return candle(h);
			}
			if (y < 40 && y < H + 4) { double n = noise(x * .2, y * .2, z * .2); if (y > 14 && n > .80 && h < .3) return WEB; return y < 24 && body < 1 || y < 12 ? AIR : null; }
		}
		return null;
	}
	private String skull(int x, int y, int z, int ax, double h) {
		double d = Math.hypot(x, z + 65);
		if (y == 1 && d < 6.4) return d > 5.4 ? stair("fossil_brick", -x, -z - 65) : "bone_tiles";
		if (y == 2 && x == 0 && z == -65) return "altar[boss=" + (hash(6, 6, 6) < .5 ? 5 : 3) + "]"; if (y == 2 && Math.abs(d - 4) < .5 && h < .5) return candle(h);
		if (ax == 9 && (z == -58 || z == -68) && y < 14) return y == 7 ? "marrow_lamp" : "fossil_pillar";
		if (y > 6 && x == 0 && z == -65) return y < 10 ? "crimson_silk" : "minecraft:chain"; if (y == 1 && ax > 8 && h < .3) return h < .12 ? "minecraft:skeleton_skull" : h < .2 ? "egg_sac" : "minecraft:bone_block";
		if (z == -62 && y > 9 && orb(x, y - 15, 9)) return WEB;
		return AIR;
	}
	/** Below the seventh vertebra: stairs down into a round room walled with skulls. */
	private String ossuary(int x, int y, int z, int ax, double h) {
		if (y > 0 || y < -20) return null;
		double d = Math.hypot(x, z);
		if (ax <= 2 && z >= 14 && z <= 36) { int s = -(36 - z) + 0; // the flight comes down from z=36 to z=18
			int st = Math.max(-18, s); if (y == st && st > -18) return "fossil_brick_stairs[facing=south]"; if (y > st && y <= Math.min(0, st + 6)) return AIR; if (y == st || y < st && y > st - 2) return "fossil_bricks"; }
		if (ax == 3 && z >= 15 && z <= 37 && y > -20 && y < 0) return d > 15.5 && y <= -(36 - z) + 6 ? "fossil_bricks" : d > 15.5 ? null : ossIn(x, y, z, d, h);
		if (d < 17.4 && y < -4) return ossIn(x, y, z, d, h);
		return null;
	}
	private String ossIn(int x, int y, int z, double d, double h) {
		double a = Math.atan2(z, x), dome = -6 - d * d * .012;
		if (y == -18 && d < 16) return Math.abs(d - 9) < .6 ? "marrow_lamp" : d < 3 ? "marrow_block" : ((int) Math.floor(a * 8 / Math.PI + 8) & 1) == 0 ? "bone_tiles" : "polished_fossil";
		if (d >= 15.4 || y < -18 || y > dome) return y == -14 || y == -11 ? "skull_wall" : y <= -19 && d > 16 ? null : aged("fossil_bricks", "cracked_fossil_bricks", "fossil_cobble", x, y, z);
		if (Math.abs(d - 12) < 1.1 && Math.abs(Math.sin(a * 4 + .39)) < .16) return y == -17 ? "chiseled_fossil" : y == -9 ? "marrow_lamp" : "fossil_pillar";
		if (d < .5) return y == -17 ? "brood_nest[who=2]" : AIR; if (y == -17 && d < 5 && h < .3) return h < .2 ? "egg_sac" : "silk_block";
		if (y == -17 && d > 13.6 && h < .4) return h < .2 ? "minecraft:bone_block" : "minecraft:skeleton_skull"; if (y == -16 && d > 14.4 && h < .2) return "minecraft:skeleton_skull";
		return y > -10 && h < .06 ? h < .02 ? "cocoon" : WEB : AIR;
	}
}
