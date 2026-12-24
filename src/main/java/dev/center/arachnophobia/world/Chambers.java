package dev.center.arachnophobia.world;

/** The second book of rooms: four great ones and fourteen small, most of them with a trick of their own. Same rules as in {@link Halls}. */
final class Chambers {
	private Chambers() { }
	static final int FIRST = 29, ABYSS = 29, CLOCKWORKS = 30, GREATWEB = 31, ROOTHALL = 32, SMALL = 33, BLADES = 33, SAWS = 34, CRUSHERS = 35, VENTS = 36, ORGAN = 37, MIRRORS = 38, OSSUARY = 39, BATHS = 40, DOLLS = 41, OBSERVATORY = 42, GALLOWS = 43, KENNEL = 44, SPIKES = 45, WEAVERY = 46, LAST = 46;
	static int[] size(int k) { return switch (k) { case ABYSS -> new int[] {13, 13, 12}; case CLOCKWORKS -> new int[] {13, 17, 1}; case GREATWEB -> new int[] {13, 14, 11}; case ROOTHALL -> new int[] {14, 16, 3}; case BATHS -> new int[] {8, 9, 3}; case CRUSHERS -> new int[] {8, 9, 1}; case OBSERVATORY -> new int[] {9, 10, 1}; case ORGAN, OSSUARY -> new int[] {8, 10, 1}; default -> new int[] {8, 8, 1}; }; }
	static String loot(int k) { return switch (k) { case ABYSS, CRUSHERS, BLADES -> "treasury"; case SAWS, VENTS, SPIKES -> "traps"; case CLOCKWORKS -> "forge"; case GREATWEB, WEAVERY -> "nest"; case ROOTHALL -> "garden"; case ORGAN -> "shrine"; case MIRRORS, OBSERVATORY -> "library"; case BATHS -> "alchemy"; case OSSUARY -> "crypt"; case DOLLS -> "larder"; case KENNEL -> "barracks"; default -> "arena"; }; }
	static int[][] chests(int k) { return switch (k) {
		case ABYSS -> new int[][] {{2, 1, 2}, {6, -11, 6}}; case CLOCKWORKS -> new int[][] {{11, 1, 11}, {-11, 1, -11}}; case GREATWEB -> new int[][] {{12, 1, 9}, {-5, -10, 5}}; case ROOTHALL -> new int[][] {{12, 1, 12}, {-12, 1, 10}};
		case OBSERVATORY -> new int[][] {{5, 1, 5}, {-5, 1, -5}}; case GALLOWS -> new int[][] {{5, 2, -5}, {-7, 1, 6}}; case BATHS -> new int[][] {{7, 1, 7}, {-7, 1, -7}}; default -> new int[][] {{6, 1, 6}, {-6, 1, -6}}; }; }
	static String zone(int k) { return switch (k) { case ABYSS, SPIKES, BLADES, GALLOWS -> "jail"; case CLOCKWORKS, SAWS, CRUSHERS, VENTS -> "forge"; case GREATWEB, WEAVERY -> "web"; case ROOTHALL -> "garden"; case ORGAN, BATHS -> "church"; case MIRRORS, OBSERVATORY, DOLLS -> "books"; case OSSUARY -> "bones"; default -> "camp"; }; }
	private static String candle(double h) { return "minecraft:candle[candles=" + (1 + (int) (h * 971) % 4) + ",lit=true]"; }
	private static String in(int dx, int dz) { return Math.abs(dx) >= Math.abs(dz) ? (dx > 0 ? "west" : "east") : dz > 0 ? "north" : "south"; }

	static String raw(int kind, int dx, int up, int dz, int H, int hy, int depth, long seed) {
		int ax = Math.abs(dx), az = Math.abs(dz), far = Math.max(ax, az), near = Math.min(ax, az);
		double h = Dress.hash(seed, dx, up, dz), r = Math.hypot(dx, dz), turn = Math.atan2(dz, dx);
		boolean axis = near <= 1, edge = far == H - 1 && near > 1;
		if (kind == SPIKES && far == H && up == 2 && (near == 3 || near == 5) && dx * dz > 0) return "spitting_face[facing=" + in(dx, dz) + "]";
		if (kind == OBSERVATORY && up > 0 && Math.sqrt(dx * dx + dz * dz + up * up * .8) > 8.6 && !(axis && up <= 4)) return h < .07 ? "@lamp" : "@base";
		if (far == H || up == -depth || up == hy) return axis && up >= 1 && up <= 4 && far == H ? "air" : up == 2 && far == H && Math.floorMod(dx + dz, 6) == 0 ? "skull_wall" : far == H && (up == 1 || up == 6) ? "@trim" : "@wall";
		for (int[] c : chests(kind)) if (c[0] == dx && c[1] == up && c[2] == dz) return "air";
		for (int[] c : chests(kind)) if (c[0] == dx && c[1] - 1 == up && c[2] == dz) return "@trim";
		switch (kind) {
			case ABYSS -> { // four bridges that do not like guests, and what waits below
				if (up <= 0) {
					if (far >= H - 2) return up == 0 ? "@tile" : "@wall";
					if (r < 3.6) return up == 0 ? r < 1.6 ? "@lamp" : "@tile2" : r < 3.6 + up * .12 ? "@wall" : "air";
					if (dx == H - 3 && dz == 5) return "minecraft:ladder[facing=west]";
					if (axis && up == 0) return near == 0 ? "@tile" : h < .8 ? "@crumble" : "@tile";
					if (near == 0 && up == -1) return "@base";
					if (near == 0 && up == -2 && far % 4 == 1) return "@fence";
					if (up == -depth + 1) return h < .55 && !(dx == H - 4 && Math.abs(dz - 5) < 2) ? "@spikes" : h < .58 ? "minecraft:bone_block" : "air";
					return h < .004 ? "minecraft:cobweb" : "air";
				}
				if (far == H - 2 && !axis && up == 1) return near % 4 == 0 ? "@pillar" : "@fence";
				if (far == H - 2 && near % 4 == 0 && near > 0 && up == 2) return "@lamp";
				if (far == 7 && near == 0) { if (up == 8) return "swinging_blade[facing=" + (dx == 0 ? "north" : "east") + "]"; if (up > 8) return "minecraft:chain"; }
				if (up == hy - 1 && h < .06) return "minecraft:cobweb";
			}
			case CLOCKWORKS -> { // inside a clock nobody winds any more
				if (up == 0) return Math.abs(r - 8) < .7 || Math.abs(r - 5) < .5 || r > 8 && r < 10 && Math.floorMod((int) Math.round(Math.toDegrees(turn)), 30) < 8 ? "minecraft:waxed_cut_copper" : r < 5 && Math.abs(Math.sin(turn * 4)) < .25 ? "@tile2" : "@tile";
				if (r < 2.9) { // the tower with four dials
					if (r < 1.9 || up == 1 || up == 6 || up == 14) return up == 6 || up == 14 || up == 1 ? "@trim" : r < 1.9 && (up == 3 || up == 16) ? "@lamp" : "@pillar";
					if (up > 6 && up < 14) { double q = Math.hypot(near, up - 10); return q < .6 ? "minecraft:gold_block" : near == 0 && up > 10 && up < 13 || up == 10 && near == 1 ? "minecraft:polished_blackstone" : q < 3 ? "minecraft:smooth_quartz" : "@base"; }
				}
				if (far == H - 1 && near >= 2) { // wheels on the walls
					double q = Math.hypot(near - 7, up - 7), a = Math.atan2(up - 7, near - 7), q2 = Math.hypot(near - 11.6, up - 13), a2 = Math.atan2(up - 13, near - 11.6);
					if (Math.abs(q - 4) < .6 || q < 1.2 || q < 4 && Math.abs(Math.sin(a * 2)) < .16 || q > 4 && q < 5.6 && Math.floorMod((int) Math.round(Math.toDegrees(a)), 36) < 16) return q < 1.2 ? "minecraft:waxed_oxidized_copper" : h < .3 ? "minecraft:waxed_exposed_cut_copper" : "minecraft:waxed_cut_copper";
					if (Math.abs(q2 - 2) < .6 || q2 > 2 && q2 < 3.4 && Math.floorMod((int) Math.round(Math.toDegrees(a2)), 45) < 18) return "minecraft:waxed_weathered_cut_copper";
				}
				if (ax == 6 && az == 6) { if (up == 8) return "swinging_blade[facing=" + (dx * dz > 0 ? "north" : "east") + "]"; if (up > 8) return "minecraft:chain"; }
				if (up == 12 && (dx == 0 || dz == 0) && far > 2) return "@fence"; if (up == 11 && (dx == 0 || dz == 0) && far % 4 == 3) return "minecraft:lantern[hanging=true]";
			}
			case GREATWEB -> { // she has spun it over the hole. It holds
				boolean thread = axis || Math.abs(ax - az) <= 1 || Math.abs(r - 5) < .75 || Math.abs(r - 9) < .75;
				if (up <= 0) {
					if (far >= H - 2) return up == 0 ? "@tile" : "@wall";
					if (dx == -H + 3 && dz == -6) return "minecraft:ladder[facing=east]";
					if (up == 0) return thread ? "silk_block" : h < .5 ? "web_thick" : "web_veil";
					if (up == -1 && r < 2) return "silk_block";
					if (dx == -H + 3 && dz == -6) return "minecraft:ladder[facing=east]";
					if (up == -depth + 1) return Math.hypot(ax - 5, az - 5) < 3 ? h < .5 ? "egg_sac" : "air" : h < .10 ? "minecraft:bone_block" : h < .16 ? "web_eggs" : "air";
					if (Math.floorMod(dx, 5) == 2 && Math.floorMod(dz, 5) == 2 && up >= -5) { int low = -2 - (int) (Dress.hash(seed, dx, 7, dz) * 3); return up == low ? "cocoon" : up > low ? "minecraft:chain" : "air"; }
					return "air";
				}
				if (up == 1 && r < .5) return "@nest";
				if (up == 1 && r > 2 && r < 11 && thread && !axis && h < .12) return h < .06 ? "egg_sac" : "cocoon";
				if (far == H - 1 && up < 6 && near % 5 == 3) return up == 5 ? "@lamp" : "silk_block";
				if (up > 6 && Math.abs(r - (hy - up) * 1.7) < .5 && Math.abs(Math.sin(turn * 4)) < .35) return "silk_block"; // the tent under the roof
				if (up == hy - 1 && h < .22 || far == H - 1 && up > 6 && h < .2) return "minecraft:cobweb";
			}
			case ROOTHALL -> { // the tree grew down here and never saw the sun
				double w = 2.6 + .7 * Math.sin(turn * 3 + up * .35) + (up < 4 ? (4 - up) * .55 : up > 9 ? (up - 9) * .4 : 0);
				double arm = Math.abs(Math.sin(turn * 2.5 + .6 + r * .06)) * r;
				if (up <= 0) { boolean pond = !axis && r > 5 && Math.hypot(ax - 8, az - 8) < 3.4; if (pond) return up == 0 ? h < .1 ? "minecraft:water" : "minecraft:water" : up == -1 ? "minecraft:water" : "@moss"; return up == 0 ? axis && r > 4 ? "@tile" : h < .3 ? "@moss" : "@soil" : "@rock"; }
				if (ax == 3 && az == 1 && up < 4 || up < 4 && Math.abs(r - 6.6) < 1.35) return "air"; // a way around the trunk, under the roots
				if (r < w) return "@log"; if (r < 11.5 && !axis && arm < 1.1 && up <= 3.4 - (r - w) * .36) return "@log";
				if (r > 3 && r < 11 && Math.abs(up - 9 - (r - 3) * .45) < .8 && Math.abs(Math.sin(turn * 3 + 1)) * r < 1.2) return "@log";
				if (up >= 9 && Math.pow((r - 6) / 6.5, 2) + Math.pow((up - 13) / 3.2, 2) < .7 + h * .3 + .12 * Math.sin(turn * 5)) return h < .02 ? "@lamp" : "@leaf";
				if (up >= 5 && up < 11 && far > 4 && Math.floorMod(dx * 3 + dz * 5, 11) == 0) return up > 5 + Dress.hash(seed, dx, 5, dz) * 6 ? "minecraft:hanging_roots" : "air";
				if (up == 1 && !axis && far < H - 1 && Math.hypot(ax - 8, az - 8) > 3.8) return h < .10 ? "@flower" : h < .34 ? "@grass" : h < .36 ? "glow_sprouts" : "air";
			}
			case BLADES -> {
				if (up == 0) return axis ? "@tile2" : near == 2 ? "@trim" : "@tile";
				if (up == hy - 1 && near == 0 && (far == 3 || far == 6)) return "swinging_blade[facing=" + (dx == 0 ? "north" : "east") + "]";
				if (up == 1 && near >= 2 && far < H - 1 && h < .42) return "@spikes";
				if (ax == 5 && az == 5) return up == 4 ? "@lamp" : "@pillar";
				if (up == hy - 1 && near == 2) return "@fence";
			}
			case SAWS -> {
				if (up == 0) { if (dx == 0 && (az == 3 || az == 6)) return "floor_saw[facing=east]"; if (dz == 0 && ax == 5) return "floor_saw[facing=north]"; return near == 0 || az == 3 || az == 6 ? "@tile2" : "@tile"; }
				if (ax == 6 && az == 1 && up == 1) return "air"; if (ax == H - 1 && az == 4 && up < 5) return up == 4 ? "@lamp" : "@pillar";
				if (up == 1 && edge && h < .3) return h < .1 ? "minecraft:barrel" : h < .2 ? "minecraft:bone_block" : "minecraft:stonecutter[facing=" + in(dx, dz) + "]";
				if (up == hy - 1 && ax == 3) return "@planks";
			}
			case CRUSHERS -> {
				if (up == 0) return ax % 3 == 0 && az % 3 == 0 ? "@trim" : (ax + az) % 2 == 0 ? "@tile" : "@tile2";
				if (up >= 6) return up == 6 && ax % 3 == 0 && az % 3 == 0 && far < H - 1 && far > 0 ? "crusher[facing=north]" : up == 6 ? far % 3 == 0 ? "@trim" : "@base" : "@base";
				if (edge && up < 6 && near % 3 == 2) return up == 4 ? "@lamp" : "@pillar";
				if (up == 1 && h < .05 && near > 1) return h < .025 ? "minecraft:skeleton_skull" : "minecraft:bone_block";
			}
			case VENTS -> {
				if (up == 0) return far < H - 1 && far > 1 && Math.floorMod(dx + 2 * dz, 5) == 0 ? "flame_vent[facing=north]" : edge ? h < .6 ? "minecraft:magma_block" : "@rock" : Math.floorMod(dx + 2 * dz, 5) == 2 ? "@tile2" : "@tile";
				if (ax == 4 && az == 4) return up == 1 || up == 5 ? "@trim" : up == 3 ? "@lamp" : "@pillar";
				if (up == 1 && edge && h < .2) return "minecraft:coal_block"; if (up == hy - 1 && far % 3 == 0 && near % 3 == 0 && far > 0) return "minecraft:chain";
			}
			case ORGAN -> {
				if (up == 0) return axis ? "@tile2" : "@tile"; int back = dz + H; // 1 at the wall of pipes
				if (back <= 2 && ax >= 2 && far < H) { int tall = 4 + (ax * 5 + back) % 4 + (ax < 5 ? 1 : 0); return up == 1 ? "@planks" : up == 2 ? "minecraft:polished_blackstone" : up < tall ? ax % 2 == 0 ? "minecraft:waxed_cut_copper" : "minecraft:waxed_exposed_cut_copper" : up == tall ? "minecraft:lightning_rod" : "air"; }
				if (back == 3 && ax >= 3 && ax <= 5) return up == 1 ? "@planks" : up == 2 ? h < .5 ? "minecraft:polished_blackstone_button[face=floor,facing=north]" : candle(h) : "air";
				if (back == 5 && ax == 4 && up == 1) return "@stairs[facing=south]";
				if (dz >= 3 && dz <= 6 && dz % 2 == 1 && ax >= 3 && ax <= 6 && up == 1 && h < .9) return "@stairs[facing=south]";
				if (axis && near == 0 && ax == 0 && up == 1 && back > 2) return "minecraft:red_carpet";
				if (ax == H - 1 && az % 3 == 2 && up > 2 && up < 7) return "crimson_silk";
			}
			case MIRRORS -> {
				if (up == 0) return (Math.floorDiv(dx, 2) + Math.floorDiv(dz, 2)) % 2 == 0 ? "@tile" : "@tile2";
				boolean gx = ax % 3 == 0 && ax > 0, gz = az % 3 == 0 && az > 0;
				if (gx && gz && far < H - 1) return up == 5 ? "@lamp" : up == hy - 1 || up == 1 ? "@trim" : "@pillar";
				if (up == hy - 1 && (gx || gz)) return "@slab[type=top]";
				if (up == 1 && gz && !gx && near > 1 && far < H - 1 && ax % 3 == 1) return "dusty_mirror[facing=" + (h < .5 ? "north" : "south") + "]"; if (up == 1 && gx && !gz && near > 1 && far < H - 1 && az % 3 == 2) return "dusty_mirror[facing=" + (h < .5 ? "east" : "west") + "]";
			}
			case OSSUARY -> {
				if (up == 0) return near == 0 || far == 4 ? "@trim" : "@tile";
				if (edge && up <= 6) { if (near % 3 == 1 || up == 1 || up % 2 == 1) return "minecraft:bone_block" + (near % 3 == 1 ? "" : "[axis=" + (ax > az ? "z" : "x") + "]"); return h < .75 ? "minecraft:skeleton_skull[rotation=" + (dz == H - 1 ? 0 : dz == -H + 1 ? 8 : dx > 0 ? 12 : 4) + "]" : candle(h); }
				if (Math.floorMod(dz, 4) == 0 && up > 4 && Math.abs(Math.hypot(ax, (up - 3) * 1.05) - 6.4) < .62) return "minecraft:bone_block[axis=" + (ax > 4 ? "y" : "x") + "]";
				if (near >= 3 && near <= 4 && far <= 5 && up <= 1 + (h < .4 ? 1 : 0) && ax == 4 && az == 4) return "minecraft:bone_block";
			}
			case BATHS -> {
				boolean pool = near >= 2 && far <= 6;
				if (up <= 0) { if (!pool) return up == 0 ? axis ? "@tile" : "@trim" : "@wall"; return up == 0 || up == -1 ? "minecraft:water" : ax == 4 && az == 4 ? "@lamp" : "@tile2"; }
				if (ax == H - 1 && az == H - 1) return "air"; if (near == H - 1 || ax == 7 && az == 2 || az == 7 && ax == 2) return up == 5 ? "@lamp" : "@pillar";
				if (pool && up == 1 && h < .05) return "minecraft:lily_pad"; if (up == hy - 1 && pool && h < .15) return "minecraft:cobweb";
			}
			case DOLLS -> {
				if (up == 0) return "@planks"; int qx = ax - 4, qz = az - 4; boolean house = dx * dz < 0;
				if (Math.abs(qx) <= 1 && Math.abs(qz) <= 1 && house) { if (up == 1) return qx == 0 && qz == -1 ? "air" : "@planks"; if (up == 2) return qx == 0 || qz == 0 ? qx == 0 && qz == 0 ? "@lamp" : "minecraft:red_stained_glass" : "@planks"; if (up == 3) return qx == 0 && qz == 0 ? "@trim" : "@slab"; }
				if (!house && up == 1 && near >= 3 && near <= 5 && far <= 5) return ax == 4 && az == 4 ? "@planks" : h < .35 ? "@stairs[facing=" + (Math.abs(qx) > Math.abs(qz) ? qx * dx > 0 ? "east" : "west" : qz * dz > 0 ? "south" : "north") + "]" : "minecraft:pink_carpet";
				if (!house && up == 2 && ax == 4 && az == 4) return candle(h);
				if (far <= 1 && up == 1 || axis && up == 1) return "minecraft:red_carpet";
				if (edge && up < 5) return up == 4 ? "@slab" : h < .5 ? "minecraft:bookshelf" : h < .7 ? "minecraft:pink_wool" : h < .85 ? "minecraft:chiseled_bookshelf" : "@planks";
				if (up == hy - 1 && h < .1) return "web_veil";
			}
			case OBSERVATORY -> {
				if (up == 0) return Math.abs(r - 3) < .5 || Math.abs(r - 6) < .5 ? "minecraft:waxed_cut_copper" : h < .09 && far > 1 ? "minecraft:sea_lantern" : "minecraft:black_concrete";
				if (dx == 0 && dz == 0) return up == 1 ? "@pillar" : up == 2 ? "@trim" : up == 9 ? "@lamp" : up > 6 ? "minecraft:chain" : "air";
				if (up >= 2 && up <= 5 && dx == up - 2 && dz == 0) return up == 5 ? "minecraft:tinted_glass" : "minecraft:waxed_cut_copper";
				if (up == 7 && Math.abs(r - 3) < .5) return "minecraft:waxed_exposed_cut_copper"; if (up == 6 && ax == 2 && az == 2) return "minecraft:lantern[hanging=true]";
				if (up == 1 && Math.abs(r - 6) < .6 && !axis && Math.floorMod((int) Math.round(Math.toDegrees(turn)), 45) < 10) return "minecraft:lectern[facing=" + in(-dx, -dz) + "]";
			}
			case GALLOWS -> {
				if (up == 0) return axis ? "@tile2" : h < .25 ? "@rock" : "@tile"; boolean deck = dz <= -3 && dz >= -6 && ax >= 3 && ax <= 6;
				if (deck && up == 1) return "@planks"; if (dz == -2 && ax >= 4 && ax <= 5 && up == 1) return "@stairs[facing=north]";
				if (dz == -4 && ax >= 2 && ax <= 7) { if (up == 6) return "@planks"; if ((ax == 2 || ax == 7) && up < 6) return ax == 2 ? "@fence" : "@log"; if (up == 5 && (ax == 4 || ax == 6)) return "hanged_bones[facing=south]"; }
				if (dz >= 2 && dz <= 6 && dz % 2 == 0 && ax >= 3 && ax <= 5 && up == 1) return "@stairs[facing=south]";
				if (dz == 4 && ax == 6 && up < 4) return up == 3 ? "@lamp" : "@pillar";
			}
			case KENNEL -> {
				if (up == 0) return near >= 3 ? h < .5 ? "@soil" : "@rock" : "@tile";
				boolean bars = (ax == 3 && az >= 3 || az == 3 && ax >= 3) && up < 5;
				if (bars) return ax == 3 && az == 3 ? up == 4 ? "@lamp" : "@pillar" : up == 4 ? "@trim" : ax == 3 && az == 5 && up < 3 ? "air" : "minecraft:iron_bars";
				if (near > 3) { if (up == 1) return h < .18 ? "minecraft:hay_block" : h < .28 ? "minecraft:bone_block" : h < .34 ? "minecraft:skeleton_skull" : ax == H - 1 && az == 4 ? "minecraft:cauldron" : "air"; if (up == 4 && h < .2) return "minecraft:chain"; }
			}
			case SPIKES -> {
				if (up == 0) return far < H - 1 && far > 1 && Math.floorMod(ax * 2 + az, 3) == 0 ? "@spikefloor" : (ax + az) % 2 == 0 ? "@tile" : "@tile2";
				if (edge && up == 1 && h < .5) return "@spikes"; if (ax == 5 && az == 2 && up < 3) return up == 2 ? "@slab" : "@base";
				if (up == 1 && h < .03 && !axis) return "minecraft:skeleton_skull"; if (ax == 4 && az == 4) return up == 4 ? "@lamp" : "@pillar";
			}
			case WEAVERY -> {
				if (up == 0) return h < .3 ? "silk_block" : "@tile";
				if (ax == 4 && near >= 2 && az <= 6) return up < 5 && up >= 2 && h < .8 ? "web_thick" : up == 5 ? "@planks" : up == 1 && az == 4 ? "@fence" : "air";
				if (ax == 2 && (az == 3 || az == 5) && up == 1) return "minecraft:loom[facing=" + (dz > 0 ? "north" : "south") + "]";
				if (edge && up < 4 && near % 2 == 0) return up == 3 ? "@fence" : h < .5 ? "minecraft:white_wool" : h < .75 ? "minecraft:light_gray_wool" : "silk_block";
				if (ax == 6 && az % 3 == 0 && near >= 2 && up >= 3) return up == 3 ? "cocoon" : "minecraft:chain"; if (ax == 0 && az == 4 && up == hy - 1) return "web_lantern[facing=north]";
			}
			default -> { }
		}
		return "air";
	}
}
