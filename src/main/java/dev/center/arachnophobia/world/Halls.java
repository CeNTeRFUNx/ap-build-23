package dev.center.arachnophobia.world;

/** Great rooms of the catacombs, by role: "@base", "@pillar" and so on become the stone of the lair they stand in. up: above the floor, may be below zero. */
public final class Halls {
	private Halls() { }
	public static final int FIRST = 20, GALLERY = 20, CHASM = 21, CISTERN = 22, ROTUNDA = 23, HATCHERY = 24, TEMPLE = 25, AVIARY = 26, MAUSOLEUM = 27, FOUNDRY = 28, LAST = Chambers.LAST;
	/** half size, height above the floor, depth below it */
	public static int[] size(int kind) { if (kind >= Chambers.FIRST) return Chambers.size(kind); return switch (kind) { case GALLERY -> new int[] {13, 17, 1}; case CHASM -> new int[] {12, 13, 20}; case CISTERN -> new int[] {14, 12, 5}; case ROTUNDA -> new int[] {12, 21, 1}; case TEMPLE -> new int[] {14, 19, 1}; case AVIARY -> new int[] {12, 23, 1}; case MAUSOLEUM -> new int[] {14, 11, 1}; case FOUNDRY -> new int[] {13, 15, 4}; default -> new int[] {13, 14, 1}; }; }
	public static String loot(int kind) { if (kind >= Chambers.FIRST) return Chambers.loot(kind); return switch (kind) { case GALLERY -> "armory"; case CHASM -> "treasury"; case CISTERN -> "well"; case ROTUNDA -> "library"; case TEMPLE -> "shrine"; case AVIARY -> "treasury"; case MAUSOLEUM -> "crypt"; case FOUNDRY -> "forge"; default -> "nest"; }; }
	/** Two places for chests: dx, up, dz. */
	public static int[][] chests(int kind) { if (kind >= Chambers.FIRST) return Chambers.chests(kind); return switch (kind) { case GALLERY -> new int[][] {{12, 8, -6}, {-12, 8, 6}}; case CHASM -> new int[][] {{0, 1, 3}, {-3, -19, -3}}; case CISTERN -> new int[][] {{12, 1, 12}, {-12, 1, -12}}; case ROTUNDA -> new int[][] {{8, 1, 3}, {-3, 13, 8}}; case TEMPLE -> new int[][] {{4, 1, -12}, {-4, 1, -12}}; case AVIARY -> new int[][] {{7, 1, 5}, {-3, 11, 8}}; case MAUSOLEUM -> new int[][] {{12, 1, 6}, {-12, 1, -6}}; case FOUNDRY -> new int[][] {{12, 1, 8}, {-12, 1, -8}}; default -> new int[][] {{8, 1, 3}, {-3, 1, -8}}; }; }

	private static double hash(long s, int x, int y, int z) { long h = s ^ x * 0x9E3779B97F4A7C15L ^ y * 0xC2B2AE3D27D4EB4FL ^ z * 0x165667B19E3779F9L; h ^= h >>> 32; h *= 0xD6E8FEB86659FD93L; h ^= h >>> 32; h *= 0xD6E8FEB86659FD93L; h ^= h >>> 32; return (h >>> 11) * 0x1.0p-53; }
	private static String candle(double h) { return "minecraft:candle[candles=" + (1 + (int) (h * 971) % 4) + ",lit=true]"; }

	/** H: half size (the wall stands there), hy: the ceiling. */
	public static String at(int kind, int dx, int up, int dz, int H, int hy, int depth, long seed) {
		String s = raw(kind, dx, up, dz, H, hy, depth, seed);
		if (!s.equals("air") || kind == HATCHERY || up < 1 || Math.min(Math.abs(dx), Math.abs(dz)) <= 1 && up < 5) return s;
		if (kind == Chambers.ROOTHALL && up < 4 && Math.abs(Math.hypot(dx, dz) - 6.6) < 1.8) return s; // the way around the trunk
		for (int[] c : chests(kind)) if (Math.abs(c[0] - dx) <= 1 && Math.abs(c[1] - up) <= 1 && Math.abs(c[2] - dz) <= 1) return s;
		if (Math.abs(dx) == 3 && Math.abs(dz) == 1 && up < 4) return s; // somebody stands here
		String zone = kind >= Chambers.FIRST ? Chambers.zone(kind) : switch (kind) { case GALLERY -> "vault"; case CHASM -> "jail"; case CISTERN -> "church"; case ROTUNDA -> "books"; case TEMPLE -> "altar"; case AVIARY -> "jail"; case MAUSOLEUM -> "crypt"; default -> "forge"; };
		String d = Dress.at((x, y, z) -> Math.max(Math.abs(x), Math.abs(z)) > H || y > hy || y < -depth ? "x" : raw(kind, x, y, z, H, hy, depth, seed), dx, up, dz, zone, seed);
		return d == null ? s : d;
	}
	/** Distance from a point to a line between two points. */
	private static double rod(double x, double y, double z, double ax, double ay, double az, double bx, double by, double bz) {
		double ux = bx - ax, uy = by - ay, uz = bz - az, t = Math.max(0, Math.min(1, ((x - ax) * ux + (y - ay) * uy + (z - az) * uz) / (ux * ux + uy * uy + uz * uz)));
		return Math.sqrt(Math.pow(x - ax - ux * t, 2) + Math.pow(y - ay - uy * t, 2) + Math.pow(z - az - uz * t, 2));
	}
	private static String raw(int kind, int dx, int up, int dz, int H, int hy, int depth, long seed) {
		if (kind >= Chambers.FIRST) return Chambers.raw(kind, dx, up, dz, H, hy, depth, seed);
		int ax = Math.abs(dx), az = Math.abs(dz), far = Math.max(ax, az), near = Math.min(ax, az);
		double h = hash(seed, dx, up, dz), r = Math.hypot(dx, dz);
		boolean door = near <= 2 && up >= 1 && up <= 4;
		if (far == H || up == -depth || up == hy) return door && far == H && near <= 1 ? "air" : up == 2 && far == H && Math.floorMod(dx + dz, 6) == 0 ? "skull_wall" : far == H && (up == 1 || up == 7) ? "@trim" : "@wall";
		for (int[] c : chests(kind)) if (c[0] == dx && c[1] == up && c[2] == dz) return "air";
		switch (kind) {
			case GALLERY -> { // two floors of columns around a light
				if (up == 0) return r < 3.4 ? "@trim" : Math.abs(far - (H - 5)) == 0 || near == 0 ? "@tile2" : "@tile";
				boolean post = far == H - 5 && Math.floorMod(near, 4) == 0 && near > 0;
				if (post) return up == 1 || up == 7 || up == 13 ? "@trim" : up == 5 || up == 11 ? "@lamp" : up < 14 ? "@pillar" : "@base";
				if (far == H - 5 && (up == 6 && near % 4 != 2 || up == 13)) return "@trim";
				boolean steps = az >= H - 2 && dx * dz > 0 && ax >= 4 && ax <= 10;
				if (steps) { int s = ax - 3; if (up < s) return "@base"; if (up == s) return "@stairs[facing=" + (dx > 0 ? "east" : "west") + "]"; if (up <= 9) return "air"; }
				if (up == 7 && far >= H - 5) return "@planks";
				if (up == 8 && far == H - 5) return "@fence"; if (up == 8 && az == H - 3 && dx * dz > 0 && ax >= 4 && ax <= 9) return "@fence";
				if (up > 7 && up < 12 && far == H - 1 && near % 4 != 0 && !(near < 3)) return up == 11 ? "@slab" : h < .16 ? "minecraft:decorated_pot" : h < .8 ? "minecraft:bookshelf" : "air";
				if (r < 2.4 && up <= 2) return up == 1 ? r < 1.5 ? "@trim" : "@slab" : r < 1 ? "minecraft:campfire" : "air";
				if (up >= 13 && r < 2.6) return up == 13 ? r < 1 ? "@lamp" : "minecraft:lantern" : up == 14 ? "@fence" : r < 1 ? "minecraft:chain" : "air";
				if (far == H - 1 && up >= 2 && up <= 5 && near % 4 == 2 && near > 2) return "black_silk";
				if (up == 1 && far == H - 1 && h < .2 && near > 2) return h < .1 ? "minecraft:barrel" : candle(h);
			}
			case CHASM -> { // two bridges cross over the dark
				boolean rim = far >= H - 2, isle = r < 3.6, bridge = near <= 1;
				if (dx == H - 3 && dz == 5) { if (up == 0) return "minecraft:ladder[facing=west]"; if (up == 1 || up == 2) return "air"; } // the way down
				if (up == 0) return rim ? "@tile" : isle ? "@tile2" : bridge ? h < .05 ? "air" : near == 1 ? "@base" : "@planks" : "air";
				if (up == -1 && !rim && (isle || bridge && (far % 4 == 2))) return "@base";
				if (up < 0) {
					if (rim) return h < .02 ? "@lamp" : "@wall";
					if (r < 2.2 && up > -depth) return up % 6 == 0 ? "@trim" : "@pillar";
					if (dx == H - 3 && dz == 5) return "minecraft:ladder[facing=west]";
					if (up == -depth + 1) return h < .10 ? "minecraft:skeleton_skull" : h < .16 ? "minecraft:bone_block" : h < .19 ? "@lamp" : h < .22 ? "egg_sac" : "air";
					if (up == -9 && r > 3 && r < H - 2 && (Math.abs(Math.sin(Math.atan2(dz, dx) * 4)) * r < .7 || Math.abs(r % 3 - 1.5) < .5)) return "minecraft:cobweb";
					return "air";
				}
				if (up == 1 && !rim && !isle && near == 2) return "air";
				if (up == 1 && far == H - 3 && near > 1) return "@fence"; if (up == 2 && far == H - 3 && near > 1 && near % 4 == 2) return "@lamp";
				if (up >= 8 && Math.abs(r - 7) < .7 && Math.floorMod((int) Math.round(Math.toDegrees(Math.atan2(dz, dx))), 45) < 7) return up < 10 ? "cocoon" : "minecraft:chain";
				if (up > 9 && h < .06) return "minecraft:cobweb";
			}
			case CISTERN -> { // a forest of columns standing in black water
				boolean walk = near <= 1 || far >= H - 2 || r < 4.4;
				if (Math.floorMod(ax, 5) == 4 && Math.floorMod(az, 5) == 4) return up == 1 || up == 8 ? "@trim" : up == 5 ? "@lamp" : "@pillar";
				if (up == hy - 1 && (Math.floorMod(ax, 5) == 4 || Math.floorMod(az, 5) == 4) || up == hy - 2 && (Math.floorMod(ax, 5) == 4 && Math.floorMod(az, 5) % 3 == 0 || Math.floorMod(az, 5) == 4 && Math.floorMod(ax, 5) % 3 == 0)) return "@base";
				if (up == 0) return walk ? r < 4.4 ? r < 1.5 ? "@trim" : "@tile2" : "@tile" : "minecraft:water";
				if (up < 0) return walk ? "@base" : up == -depth + 1 ? h < .06 ? "@lamp" : "@rock" : "minecraft:water";
				if (up == 1 && walk && far < H - 2 && near == 1 && far % 5 == 1 && r > 5) return candle(h);
				if (up == 1 && !walk && h < .05) return "minecraft:lily_pad"; if (up == 1 && far == H - 1 && near > 2 && h < .2) return h < .08 ? "minecraft:decorated_pot" : "@plant";
				if (up == hy - 1 && h < .10) return "silk_vines";
			}
			case ROTUNDA -> { // a well of books under a dome
				double R = H - .6, dome = up <= 14 ? R : Math.sqrt(Math.max(0, R * R - Math.pow((up - 14) * 2.0, 2)));
				if (r > dome) return door ? "air" : up == 0 ? "@tile" : "@wall";
				if (up == 0) return r > R - 1.6 ? "@trim" : (((int) Math.floor((Math.atan2(dz, dx) / Math.PI + 1) * 8) & 1) == 0) != r < 6 ? "@tile" : "@tile2";
				if (r < 1.3) return up < 12 ? up % 4 == 0 ? "@lamp" : "@pillar" : up == 12 ? "@trim" : "air";
				if (dx == -9 && dz == 5) return up <= 12 ? "minecraft:ladder[facing=east]" : "air"; if (dx == -10 && dz >= 4 && dz <= 6 && up <= 12) return "@base";
				boolean ledge = up == 6 || up == 12;
				if (ledge && r > R - 4) return "@planks"; if ((up == 7 || up == 13) && r > R - 4.1 && r < R - 3) return dx < -5 && dz > 3 && dz < 7 ? "air" : "@fence";
				if (r > R - 1.3 && up < 14 && near > 2) return up == 5 || up == 11 ? "@slab" : h < .05 ? "minecraft:chiseled_bookshelf" : h < .09 ? "minecraft:cobweb" : "minecraft:bookshelf";
				if (up == 1 && Math.abs(r - 5.5) < .6 && h < .35) return h < .12 ? candle(h) : "@slab";
				if (up > 14 && up < hy && dx == 0 && dz == 0) return "minecraft:chain";
				if (up > 13 && h < .03) return "minecraft:cobweb";
			}
			case TEMPLE -> { // she stands over the way to the altar, cut from the rock; one walks between her legs
				if (up == 0) return near <= 1 ? "@tile2" : Math.floorMod(dx + dz, 4) == 0 ? "@tile2" : "@tile";
				if (up < 0) return "@base";
				double back = Math.sqrt(Math.pow(dx / 4.8, 2) + Math.pow((up - 10.6) / 3.8, 2) + Math.pow((dz + 8.4) / 4.6, 2)), head = Math.sqrt(dx * dx / 9.6 + Math.pow(up - 8.4, 2) / 6.8 + Math.pow(dz + 1.8, 2) / 9);
				if (head < 1 && dz >= 0 && (ax == 1 && up == 9 || ax == 2 && up == 8 || ax == 1 && up == 7)) return "minecraft:redstone_block"; // pale stone, red eyes, black fangs
				if (back < 1) return back > .72 && ax < 2 && (up + dz & 1) == 0 && up > 10 ? "minecraft:redstone_block" : back > .8 && h < .10 ? "minecraft:bone_block" : "minecraft:calcite"; if (head < 1) return h < .12 ? "minecraft:bone_block" : "minecraft:calcite";
				if (ax == (up >= 5 ? 2 : 1) && dz == (up >= 5 ? 0 : 1) && up >= 4 && up <= 6) return "minecraft:polished_blackstone";
				for (int i = 0; i < 4; i++) { double z0 = -4.4 + i * .7, z1 = -11.4 + i * 4.8, z2 = -12.6 + i * 6.2; double q = Math.min(rod(ax, up, dz, 2, 9, z0, 7, 14.4 - i % 2, z1), rod(ax, up, dz, 7, 14.4 - i % 2, z1, 10.4, 1, z2)); if (q < .9) return Math.hypot(ax - 7, up - 14.4 + i % 2) < 1.6 ? "minecraft:polished_blackstone" : up < 3 ? "minecraft:polished_blackstone" : "minecraft:calcite"; }
				if (dz >= 4 && dz <= 11 && ax >= 3 && ax <= 8 && dz % 2 == 0 && up == 1) return "@stairs[facing=south]";
				if (ax <= 1 && dz == -12 && up == 1) return "air";
				if (ax == 3 && dz == -10 && up <= 2) return up == 1 ? "@trim" : "minecraft:candle[candles=4,lit=true]";
				if (up == hy - 1 && (ax % 5 == 0 || az % 5 == 0) || up == hy - 2 && ax % 5 == 0 && az % 5 == 0) return "@base";
				if (up > 9 && h < .015) return "minecraft:cobweb";
			}
			case AVIARY -> { // a tall shaft full of cages, each on a chain of its own
				double R = H - .6; if (r > R) return door ? "air" : up == 0 ? "@tile" : up > 3 && up % 5 == 0 && Math.floorMod(dx * 3 + dz, 7) == 0 ? "@lamp" : "@wall";
				if (up == 0) return r < 2.4 ? "@trim" : Math.abs(r - 7) < .7 ? "@tile2" : "@tile";
				if (dx == -9 && dz == 5) return up <= 10 ? "minecraft:ladder[facing=east]" : "air"; if (dx == -10 && dz >= 4 && dz <= 6 && up <= 10) return "@base";
				if (up == 10 && r > R - 4) return "@planks"; if (up == 11 && r > R - 4.1 && r < R - 3) return dx < -5 && dz > 3 && dz < 7 ? "air" : "@fence";
				for (int i = 0; i < 9; i++) { double a = i * .698 + .35, q = i % 3 == 0 ? 3.2 : 6; int cx = (int) Math.round(Math.cos(a) * q), cz = (int) Math.round(Math.sin(a) * q), low = 5 + (i * 5) % 11; if (dx == cx && dz == cz) return up > low ? "minecraft:chain" : up == low ? (i % 4 == 3 ? "hanged_bones" : "hanging_cage") + "[facing=" + (i % 2 == 0 ? "north" : "east") + "]" : "air"; }
				double gx = dx - 1, gz = dz + 1; if (up >= 12 && up <= 16 && Math.max(Math.abs(gx), Math.abs(gz)) <= 2) return up == 12 || up == 16 ? "@slab" : Math.max(Math.abs(gx), Math.abs(gz)) == 2 ? "minecraft:iron_bars" : gx == 0 && gz == 0 && up == 13 ? "cocoon" : "air"; if (gx == 0 && gz == 0 && up > 16) return "minecraft:chain";
			}
			case MAUSOLEUM -> { // streets of the dead
				if (up == 0) return near <= 1 ? "@tile2" : Math.floorMod(ax, 5) == 2 || Math.floorMod(az, 6) == 1 ? "@tile" : "@tile2"; if (up < 0) return "@base";
				boolean post = ax % 6 == 0 && az % 6 == 0 && ax > 0 && az > 0 && far < H;
				if (post) return up == 1 || up == 6 ? "@trim" : up == 4 ? "@lamp" : "@pillar";
				if ((ax % 6 == 0 && ax > 0 || az % 6 == 0 && az > 0) && up >= 7) { int m = ax % 6 == 0 && ax > 0 ? az % 6 : ax % 6; if (up >= (m == 0 ? 6 : m == 1 || m == 5 ? 7 : 8)) return "@base"; }
				if (ax == 3 && (az == 3 || az == 9) && up == 1) return "sarcophagus[facing=" + (dz > 0 ? "north" : "south") + "]"; if (ax == 9 && (az == 3 || az == 9) && up == 1) return h < .25 ? "skull_pile[facing=north]" : "sarcophagus[facing=" + (dx > 0 ? "west" : "east") + "]";
				if (far == H - 1 && near > 2 && near % 4 != 0) return up == 1 || up == 4 ? "@base" : up == 3 || up == 6 ? "@slab" : up < 6 ? h < .3 ? "minecraft:skeleton_skull" : h < .4 ? candle(h) : h < .5 ? "minecraft:bone_block" : "air" : "air";
			}
			case FOUNDRY -> { // four kettles over four pools of fire
				boolean pool = ax >= 4 && ax <= 8 && az >= 4 && az <= 8; double kx = ax - 6, kz = az - 6, ky = up - 9.4, k = Math.sqrt(kx * kx + kz * kz + ky * ky * 1.1);
				if (pool && up <= 0) return up == -depth + 1 ? "@base" : "minecraft:lava";
				if (up == 0) return ax >= 3 && ax <= 9 && az >= 3 && az <= 9 ? "@trim" : near <= 1 ? "@tile2" : "@tile"; if (up < 0) return "@base";
				if (up == 1 && !pool && ax >= 3 && ax <= 9 && az >= 3 && az <= 9) return "@fence";
				if (up <= 11 && k < 3.3 && k > 2.1) return kx == 0 && kz == 0 && up < 8 ? "air" : up == 11 ? "@trim" : "@pillar"; if (k <= 2.1 && up <= 10) return up == 8 && kx == 0 && kz == 0 ? "minecraft:lava" : up >= 10 ? "air" : "minecraft:magma_block";
				if (up > 11 && Math.abs(kx) == 2 && Math.abs(kz) == 2) return "minecraft:chain";
				if (up == 12 && (ax == 6 || az == 6) && far < H) return "@slab"; 
				if (ax == H - 1 && az == H - 1 || ax == H - 2 && az == H - 2 && up > 10) return "@pillar";
				if (up == hy - 1 && (ax == 6 || az == 6)) return "@base";
			}
			default -> { // where they hatch: mounds of silk, eggs as tall as a man
				double wave = Math.sin(dx * .55 + seed % 7) * Math.cos(dz * .5 + seed % 5) + Math.sin((dx + dz) * .23), hill = near <= 1 ? 0 : (r - 5) * .16 + wave * .7;
				if (up == 0) return h < .5 ? "webbed_silkstone" : "webbed_soil";
				for (int i = 0; i < 7; i++) { double a = i * .9 + .45, q = 6.5 + i % 2 * 3; double ex = Math.cos(a) * q, ez = Math.sin(a) * q; if (Math.pow((dx - ex) / 1.5, 2) + Math.pow((dz - ez) / 1.5, 2) + Math.pow((up - 2.6) / (2.2 + i % 3 * .5), 2) < 1 && near > 1) return h < .10 ? "@lamp" : "silk_block"; }
				if (ax == 4 && az == 4 && up == 1) return "@nest"; if (ax == 4 && az == 4 && up < 4) return "air";
				if (up < hill && near > 1) return "silk_block"; if (up - 1 < hill && up == Math.floor(hill) + 1 && near > 1 && h < .22) return "egg_sac"; if (up == 1 && near > 1 && h < .10) return "egg_sac";
				double roof = hy - 1 - (r > 8 ? (r - 8) * .7 : 0) - Math.max(0, wave); if (up > roof && !(near < 3 && up < 5)) return h < .06 ? "@lamp" : "silk_block";
				if (up > roof - 1 && h < .12) return "cocoon"; if (up > roof - 3 && h < .10) return "minecraft:cobweb";
			}
		}
		return "air";
	}
}
