package dev.center.arachnophobia.world;

/** The quarry of the creeper king: benches cut round a pit, a way down that goes once round, and at the bottom the floor he keeps blowing deeper. */
final class PowderQuarry extends Grid {
	static final int[] BOX = {50, -32, 30, -50, 54};
	private static final double[] R = {42, 36, 31, 26}; private static final String[] BED = {"stone", "andesite", "stone", "tuff", "stone", "coal_ore", "deepslate", "deepslate", "tuff", "cobbled_deepslate"}, OLD = {"cobblestone", "stone_bricks", "mossy_cobblestone", "cracked_stone_bricks"}, WOOD = {"oak_planks", "stripped_oak_log[axis=x]", "oak_planks"}, CAVE = {"deepslate", "cobbled_deepslate", "tuff"}; private static final String LOG = "stripped_oak_log[axis=y]", POST = "oak_fence";
	PowderQuarry(long seed) { super(BOX, seed); pit(); ways(); scars(); crane(-30, 34, 1, -1); crane(34, -28, -1, 1); house(); adits(); rim(); }

	/** Distance from the middle with a ragged edge; straight where the ways go down. */
	private double e(int x, int z) { double a = Math.atan2(z, x); return Math.hypot(x, z) + 7 * (soft(x * .11, 2, z * .11) - .5) * Math.abs(sin(2 * a)); }
	private static int floor(double e) { int n = 0; while (n < 4 && e < R[n]) n++; return -5 * n; }
	private String bed(int x, int y, int z) { double b = soft(x * .035, y * .28, z * .035) * .8 + h(x, y, z) * .2; return BED[Math.min(BED.length - 1, (int) (b * BED.length))]; }
	private void pit() {
		for (int x = -50; x <= 50; x++) for (int z = -50; z <= 50; z++) { double e = e(x, z); if (e > 47) continue; int f = floor(e); for (int y = BOX[1]; y < f; y++) s(x, y, z, bed(x, y, z)); for (int y = f + 1; y <= 20; y++) s(x, y, z, "air"); double g = soft(x * .12, 7, z * .12) + .1 * h(x, 1, z); s(x, f, z, f == 0 ? "ground" : g > .68 ? "gravel" : g < .32 ? "coarse_dirt" : bed(x, f, z)); }
	}
	/** Four stairs, each a quarter further round than the one above. */
	private void ways() {
		int[][] D = {{0, 1}, {1, 0}, {0, -1}, {-1, 0}}; for (int n = 0; n < 4; n++) { int dx = D[n][0], dz = D[n][1], r = (int) R[n]; for (int i = 0; i < 5; i++) for (int u = -2; u <= 2; u++) { int d = r + 2 - i, x = dx * d + dz * u, z = dz * d + dx * u, f = -5 * n - i; for (int y = -5 * n - 5; y < f; y++) s(x, y, z, "cobblestone"); s(x, f, z, stair("cobblestone", dx, dz, false)); for (int k = 1; k < 6; k++) s(x, f + k, z, "air"); }
			for (int u : new int[] {-3, 3}) { int d = r + 2, x = dx * d + dz * u, z = dz * d + dx * u; for (int y = 1; y < 4; y++) s(x, -5 * n + y, z, POST); s(x, -5 * n + 4, z, "lantern"); s(x, -5 * n, z, "cobblestone"); } }
	}
	/** Where he has stood: a star of soot, and holes round it. */
	private void scars() {
		for (int x = -25; x <= 25; x++) for (int z = -25; z <= 25; z++) { if (e(x, z) > 25.5) continue; double d = Math.hypot(x, z), a = Math.atan2(z, x), ray = Math.pow(Math.abs(sin(a * 4.5 + .6 * sin(a * 2))), .5) * (1.1 - d / 24); if (d < 5 || ray + .25 * (h(x, 2, z) - .5) > .62) s(x, -20, z, d < 9 && h(x, 3, z) < .7 ? "black_concrete_powder" : "gray_concrete_powder"); }
		for (int[] c : new int[][] {{-15, 11, 5}, {16, 9, 4}, {12, -15, 5}, {-13, -13, 4}}) each(c[0] - 6, -23, c[1] - 6, c[0] + 6, -19, c[1] + 6, (x, y, z) -> { double d = Math.hypot(x - c[0], z - c[1]) / c[2], in = Math.hypot(d, (y + 20.4) / 2.6); if (y < -19 && in < 1) s(x, y, z, "air"); else if (y < -19 && in < 1.5) s(x, y, z, h(x, y, z) < .12 ? "magma_block" : h(x, y, z) < .6 ? "blackstone" : "gray_concrete_powder"); else if (y == -19 && d > 1 && d < 1.3 && h(x, 5, z) < .5) s(x, y, z, "cobbled_deepslate_slab[type=bottom]"); });
		s(0, -19, 0, "altar[boss=40]"); for (int i = 0; i < 9; i++) { double a = i * .698 + .3; int x = r(cos(a) * 22), z = r(sin(a) * 22); if (Math.abs(x) < 4 || Math.abs(z) < 4) continue; if (i % 3 == 0) { box(x, -19, z, x + 1, -18, z + 1, "barrel[facing=up]"); s(x, -17, z, "barrel[facing=up]"); } else if (i % 3 == 1) { s(x, -19, z, "~ale_keg"); s(x + 1, -19, z, "~old_crate"); } else s(x, -19, z, "~brazier"); } glow(-20, -17, -20, 20, -12, 20, 8, 6);
	}
	/** Two posts, a beam and a chain over the edge with a bucket of rock on it. */
	private void crane(int x, int z, int dx, int dz) { for (int q : new int[] {-2, 2}) { int px = x + (dz != 0 ? q : 0) * -dx, pz = z + q; rod(px, 0, pz, x, 15, z, .7, .6, LOG); } box(x - 1, 0, z - 1, x + 1, 1, z + 1, "cobblestone"); rod(x - dx * 5, 13, z - dz * 5, x + dx * 11, 18, z + dz * 11, .7, .6, "oak_log[axis=x]"); rod(x - dx * 5, 13, z - dz * 5, x - dx * 6, 1, z - dz * 6, .3, .3, "chain"); int bx = x + dx * 11, bz = z + dz * 11; for (int y = 17; y > -6; y--) s(bx, y, bz, "chain"); walls(bx - 1, -8, bz - 1, bx + 1, -7, bz + 1, 1, "oak_planks"); box(bx - 1, -9, bz - 1, bx + 1, -9, bz + 1, "oak_planks"); s(bx, -8, bz, "cobblestone"); s(bx, -7, bz, "coal_ore"); s(bx, -6, bz, "chain"); }
	/** Where the powder was kept, apart from everything, with half a roof. */
	private void house() {
		int X = -36, Z = -30; box(X - 6, 0, Z - 5, X + 6, 0, Z + 5, OLD); walls(X - 6, 1, Z - 5, X + 6, 5, Z + 5, 1, OLD); hollow(X - 5, 1, Z - 4, X + 5, 5, Z + 4); for (int q : new int[] {-6, 6}) gableWall(Z, 5, 6, X + q, true, 1, OLD); gable(Z, 5, 6, X - 6, X + 6, true, 1, "spruce", "spruce_planks", "spruce_planks"); each(X, 3, Z - 7, X + 9, 14, Z + 7, (x, y, z) -> { if (Math.hypot(Math.hypot(x - X - 7, y - 8), z - Z - 3) < 6.4 + 2 * (h(x, y, z) - .5)) s(x, y, z, "air"); });
		hollow(X + 6, 1, Z - 1, X + 6, 3, Z + 1); for (int i = 0; i < 4; i++) { box(X - 5 + i * 2, 1, Z - 4, X - 5 + i * 2, 1 + i % 2, Z - 4, "barrel[facing=up]"); s(X - 5 + i * 2, 1, Z + 4, "~ale_keg"); } s(X - 5, 1, Z, "anvil"); s(X - 3, 4, Z, "lantern[hanging=true]"); s(X - 3, 5, Z, "chain"); chest(X - 5, 1, Z + 2, "armory"); chest(X + 3, 1, Z - 3, "alchemy"); who(X + 1, 1, Z, 1);
	}
	/** Two drifts that follow the coal, each with its props and its end. */
	private void adits() {
		drift(-33, -10, 0, -1, "forge"); drift(27, -15, 8, 1, "treasury"); int y = -20; // the store behind the last wall
		room(-6, -40, 6, -30, y, 7, CAVE, new String[] {"cobblestone", "gravel", "polished_andesite"}); arch(0, y + 1, -30, -24, 2, 5, true, LOG); for (int z = -29; z <= -24; z++) for (int x = -2; x <= 2; x++) s(x, y, z, "gravel"); for (int i = 0; i < 5; i++) { s(-6, y + 1, -39 + i * 2, "~ale_keg"); s(6, y + 1, -39 + i * 2, i % 2 == 0 ? "barrel[facing=up]" : "~old_crate"); } s(0, y + 7, -35, "lantern[hanging=true]"); chest(-2, y + 1, -39, "throne"); chest(2, y + 1, -39, "crypt"); who(0, y + 1, -34, 1); light(0, y + 4, -33, 8);
	}
	private void drift(int x, int y, int z, int dx, String loot) { int n = 15; for (int i = 0; i < n; i++) { int px = x + dx * i; for (int u = -2; u <= 2; u++) for (int k = 0; k <= 5; k++) { boolean in = Math.abs(u) < 2 && k > 0 && k < 5; if (in) s(px, y + k, z + u, "air"); else if (!open(px, y + k, z + u)) s(px, y + k, z + u, k == 0 ? "gravel" : h(px, k, u) < .16 ? "coal_ore" : mix(CAVE, px, y + k, z + u)); } if (i % 4 == 1) { for (int k = 1; k < 4; k++) for (int u : new int[] {-1, 1}) s(px, y + k, z + u, POST); for (int u = -1; u <= 1; u++) s(px, y + 4, z + u, "oak_planks"); } else if (i < n - 2) s(px, y + 1, z, "rail[shape=east_west]"); if (i % 4 == 3) s(px, y + 4, z + 1, "lantern[hanging=true]"); } chest(x + dx * (n - 2), y + 1, z, loot); }
	private void rim() {
		for (int[] p : new int[][] {{40, 20}, {-20, -42}, {20, -43}, {-43, 8}}) { double px = p[0], pz = p[1]; for (int k = 0; k < 10; k++) { rod(px, k, pz, px + .25, k + 1, pz + .1, .9 - k * .05, .8 - k * .05, "dark_oak_wood"); px += .25; if (k > 4) rod(px, k, pz, px + cos(k * 2.4) * 3.6, k + 2.6, pz + sin(k * 2.4) * 3.6, .4, .3, "dark_oak_wood"); } }
		for (int q : new int[] {-1, 1}) { box(q * 4, 1, 46, q * 4, 7, 46, LOG); s(q * 4, 8, 46, "lantern"); } for (int x = -4; x <= 4; x++) s(x, 7, 46, "oak_log[axis=x]"); for (int x = -2; x <= 2; x++) s(x, 6, 46, x % 2 == 0 ? "oak_planks" : "chain"); s(8, 1, 45, "~hay_cart"); s(-9, 1, 44, "~wood_pile"); who(5, 1, 44, 0); who(28, -4, 27, 0); who(12, -14, -28, 0); who(-16, -19, 4, 0); who(15, -19, -4, 0); who(0, -19, 16, 1);
	}
}
