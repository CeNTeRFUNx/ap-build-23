package dev.center.arachnophobia.world;

import java.util.ArrayList;
import java.util.List;

/** 1.18: the rock with the lighthouse, the bay of the pirates, and the hall where the Weaver sits. No Minecraft in here, like in {@link Vast}. */
final class Isle {
	static final String[] KINDS = {"lighthouse", "piratebay", "loom"};
	static boolean is(String s) { for (String q : KINDS) if (q.equals(s)) return true; return false; }
	static int[] box(String s) { return switch (s) { case "lighthouse" -> new int[] {46, -38, 66, -46, 46}; case "piratebay" -> new int[] {54, -38, 36, -54, 54}; default -> new int[] {48, -26, 66, -48, 58}; }; }
	static int[] door(String s) { return switch (s) { case "lighthouse" -> new int[] {30, 1, 8}; case "piratebay" -> new int[] {0, 1, 40}; default -> new int[] {0, 1, 48}; }; }
	private static final String A = "air", M = "minecraft:";
	final List<Object[]> chests = new ArrayList<>(); final List<int[]> folk = new ArrayList<>();
	private final Keep k;
	Isle(Keep k) { this.k = k; }
	private void s(int x, int y, int z, String b) { k.s(x, y, z, b.equals(A) || b.startsWith("?") ? b : b.startsWith("!") ? b.substring(1) : M + b); }
	private String at(int x, int y, int z) { return k.at(x, y, z); }
	private boolean free(int x, int y, int z) { String b = at(x, y, z); return b == null || b.equals(A); }
	private boolean floor(int x, int y, int z) { return free(x, y, z) && !free(x, y - 1, z); }
	private static double h(int x, int y, int z) { return Keep.hash(x, y, z); }
	private static double soft(double x, double y, double z) { return Keep.soft(x, y, z); }
	private static int r(double v) { return (int) Math.round(v); }
	private static String mix(String[] p, int x, int y, int z) { return p[Math.min(p.length - 1, Math.max(0, (int) ((soft(x * .3, y * .3, z * .3) * .7 + h(x, y, z) * .3) * p.length)))]; }
	private void put(int x, int y, int z, String b) { if (floor(x, y, z)) s(x, y, z, b); }
	private void chest(int x, int y, int z, String loot) { s(x, y, z, A); chests.add(new Object[] {x, y, z, loot}); }
	private void who(int x, int y, int z, int rank) { for (int i = 0; i < 6 && !free(x, y, z); i++) y++; for (int i = 0; i < 5 && free(x, y - 1, z); i++) y--; folk.add(new int[] {x, y, z, rank}); }

	void raise(String kind) { switch (kind) { case "lighthouse" -> lighthouse(); case "piratebay" -> bay(); default -> loom(); } }

	// ---- what both islands use
	private interface Rise { double at(int x, int z); }
	private static final String[] ROCK = {"stone", "andesite", "tuff", "cobblestone", "stone", "mossy_cobblestone"}, SAND = {"sand", "sand", "sand", "sandstone", "sand"}, PLANK = {"spruce_planks", "spruce_planks", "dark_oak_planks", "oak_planks", "spruce_planks"}, HULL = {"dark_oak_planks", "stripped_dark_oak_wood", "dark_oak_planks", "spruce_planks"};
	/** Land by its height; what hangs under the sea goes down as a cone until it meets the real floor. */
	private void land(int X, int Z, int top, Rise g, String[] beach, String grass) {
		for (int x = -X; x <= X; x++) for (int z = -Z; z <= Z; z++) { double q = g.at(x, z); if (q < -37) continue; int t = r(q);
			for (int y = t; y >= -38; y--) { boolean shore = t <= 1, deep = y < t - 2; String b = deep ? mix(ROCK, x, y, z) : shore ? mix(beach, x, y, z) : y == t ? grass : "dirt"; s(x, y, z, t < -3 || deep ? "?" + M + b : b); }
			if (t >= -1) for (int y = t + 1; y <= top; y++) if (y > -2) s(x, y, z, A); }
	}
	private void pile(int x, int z, int top, String log) { for (int y = top; y >= -38; y--) s(x, y, z, y < 0 ? "?" + M + log : log); }
	private void lamp(int x, int y, int z) { if (!floor(x, y, z)) return; s(x, y, z, "spruce_fence"); s(x, y + 1, z, "spruce_fence"); s(x, y + 2, z, "lantern"); }
	/** A palm that leans; its fronds hang. */
	private void palm(int x, int y, int z, int n, double dir) {
		double px = x, pz = z; for (int i = 0; i <= n; i++) { double k = i / (double) n * .55; px += Math.cos(dir) * k; pz += Math.sin(dir) * k; s(r(px), y + i, r(pz), i % 3 == 2 ? "stripped_jungle_wood" : "jungle_wood"); if (i > 0 && (r(px) != r(px - Math.cos(dir) * k) || r(pz) != r(pz - Math.sin(dir) * k))) s(r(px), y + i - 1, r(pz), "jungle_wood"); }
		int cx = r(px), cy = y + n + 1, cz = r(pz); String lf = "jungle_leaves[persistent=true]"; s(cx, cy, cz, lf); for (int j = 0; j < 8; j++) { double a = j * Math.PI / 4 + .2; for (int i = 1; i <= 5; i++) { int fx = cx + r(Math.cos(a) * i), fz = cz + r(Math.sin(a) * i), fy = cy + (i < 3 ? 0 : i == 3 ? 0 : i == 4 ? -1 : -2); if (free(fx, fy, fz)) s(fx, fy, fz, lf); if (i == 4 && free(fx, fy + 1, fz)) s(fx, fy + 1, fz, lf); } }
		if (free(cx + 1, cy - 1, cz)) s(cx + 1, cy - 1, cz, "cocoa[age=2,facing=west]");
	}
	/** Four walls on a stone foot, a gable roof along z, a door towards dz. */
	private void hut(int cx, int y, int cz, int w, int d, int tall, String[] wall, String post, String foot, String roof, int dz) {
		for (int x = -w - 1; x <= w + 1; x++) for (int z = -d - 1; z <= d + 1; z++) { int ax = Math.abs(x), az = Math.abs(z); boolean in = ax < w && az < d, edge = ax <= w && az <= d && !in; int top = tall + (w + 1 - ax);
			if (ax <= w && az <= d) { for (int q = y - 1; q > y - 5; q--) s(cx + x, q, cz + z, foot); s(cx + x, y, cz + z, edge ? foot : mix(PLANK, cx + x, y, cz)); for (int q = 1; q < top; q++) s(cx + x, y + q, cz + z, in || q > tall && az < d ? A : ax == w && az == d ? post : q == 1 ? foot : q == 3 && (ax == w ? az % 3 == 1 : ax == 2) ? "glass_pane" : mix(wall, cx + x, y + q, cz + z)); }
			for (int q = y + top + 1; q < y + tall + w + 5; q++) if (at(cx + x, q, cz + z) == null) s(cx + x, q, cz + z, A);
			s(cx + x, y + top, cz + z, x == 0 ? post.replace("[axis=y]", "") : roof + "_stairs[facing=" + (x < 0 ? "east" : "west") + "]"); if (ax > 0 && ax <= w && az <= d) s(cx + x, y + top - 1, cz + z, az == d ? mix(wall, cx + x, y + top, cz + z) : roof + "_stairs[facing=" + (x < 0 ? "west" : "east") + ",half=top]"); }
		for (int q = 1; q <= 2; q++) s(cx, y + q, cz + dz * d, A); s(cx, y + tall + 1, cz, "chain"); s(cx, y + tall, cz, "lantern[hanging=true]");
	}

	// ------------------------------------------------------------------ the rock with the lighthouse
	private static final int TZ = -16, TY = 7, STEP = 8, ROOMS = 4;
	private static final double START = Math.PI / 2 + .42;
	private static double rock(int x, int z) {
		double d = Math.hypot(x * .96, z) + 5 * soft(x * .13, 1, z * .13) - 2.5, b = d < 21 ? .6 + 1.6 * soft(x * .2, 4, z * .2) * Math.min(1, Math.max(0, (d - 11) / 5)) : d < 27 ? 1 - (d - 21) * .75 : -3.5 - (d - 27) * 1.9;
		double q = Math.hypot(x, z - TZ) + 2.4 * soft(x * .24, 6, z * .24) - 1.2, hill = q < 11 ? TY : q < 17 ? TY * (1 - (q - 11) / 6) : -99; if (Math.hypot(x, z - 9) < 10.5) return 0; return Math.max(b, d > 25 ? b : hill);
	}
	private void lighthouse() {
		land(45, 45, 64, Isle::rock, new String[] {"gravel", "stone", "andesite", "gravel", "cobblestone"}, "grass_block");
		for (int x = -26; x <= 26; x++) for (int z = -28; z <= 27; z++) { int t = r(rock(x, z)); if (t < 0) continue; double n = soft(x * .22, 9, z * .22); if (t > 0 && n > .52) s(x, t, z, mix(new String[] {"stone", "andesite", "tuff", "mossy_cobblestone", "gravel"}, x, t, z)); else if (t > 0 && h(x, 7, z) < .34) s(x, t + 1, z, h(x, 8, z) < .75 ? "short_grass" : h(x, 8, z) < .9 ? "fern" : "dead_bush"); }
		// the round of flagstones: a wind rose, the altar in its middle
		for (int x = -10; x <= 10; x++) for (int z = -10; z <= 10; z++) { double d = Math.hypot(x, z), a = Math.atan2(z, x); if (d > 9.6) continue; double ray = Math.abs(Math.IEEEremainder(a, Math.PI / 2)) * d, half = Math.abs(Math.IEEEremainder(a - Math.PI / 4, Math.PI / 2)) * d; for (int y = 1; y < 5; y++) s(x, y, 9 + z, A);
			s(x, 0, 9 + z, d > 8.6 ? "polished_deepslate" : ray < (8 - d) * .24 ? (Math.IEEEremainder(a, Math.PI / 2) > 0 ? "polished_blackstone" : "calcite") : half < (5.6 - d) * .24 ? "red_terracotta" : Math.abs(d - 6.6) < .55 ? "deepslate_tiles" : mix(new String[] {"stone_bricks", "polished_andesite", "stone_bricks", "cracked_stone_bricks", "mossy_stone_bricks"}, x, 0, z)); }
		s(0, 1, 9, "!altar[boss=26]");
		for (int i = 0; i < 8; i++) { double a = i * Math.PI / 4 + Math.PI / 8; int x = r(Math.cos(a) * 9.6), z = 9 + r(Math.sin(a) * 9.6); if (i == 5 || i == 6) continue; int t = i == 2 ? 1 : 3; for (int y = 0; y <= t; y++) s(x, y, z, y == 0 ? "polished_deepslate" : y == t && t > 1 ? "chiseled_stone_bricks" : "stone_brick_wall"); if (t > 1) s(x, t + 1, z, i % 2 == 0 ? "soul_lantern" : "lantern"); }
		tower();
		// steps down to the round
		for (int z = -7; z <= 1; z++) { int y = Math.min(TY, Math.max(0, -z)); for (int x = -3; x <= 3; x++) { boolean rim = Math.abs(x) == 3; for (int q = y - 1; q > y - 5; q--) s(x, q, z, "stone_bricks"); s(x, y, z, rim ? "mossy_stone_bricks" : y > 0 && z > -7 ? "stone_brick_stairs[facing=north]" : "stone_bricks"); for (int q = y + 1; q < y + 6; q++) s(x, q, z, A); if (rim) s(x, y + 1, z, "cobblestone_wall"); } if (z == -5 || z == -1) for (int x = -3; x <= 3; x += 6) s(x, y + 2, z, "lantern"); }
		// the keeper's house, his garden, the bell
		hut(-15, 1, -1, 4, 5, 4, new String[] {"cobblestone", "stone_bricks", "cobblestone", "mossy_cobblestone"}, "stripped_spruce_log[axis=y]", "cobblestone", "dark_oak", 1);
		put(-18, 2, -5, "red_bed[facing=north,part=head]"); s(-18, 2, -4, "red_bed[facing=north,part=foot]"); put(-12, 2, -5, "smoker[facing=south]"); put(-13, 2, -5, "furnace[facing=south]"); put(-16, 2, -5, "bookshelf"); put(-15, 2, -5, "lectern[facing=south]"); put(-18, 2, 2, "!tea_table[facing=east]"); put(-12, 2, 0, "crafting_table"); put(-12, 2, 1, "barrel[facing=up]"); put(-12, 3, 1, "candle[candles=3,lit=true]"); chest(-18, 2, 0, "realm_lighthouse"); for (int x = -16; x <= -14; x++) for (int z = -3; z <= 1; z++) put(x, 2, z, x == -15 ? "blue_carpet" : "light_gray_carpet");
		for (int y = 1; y <= 9; y++) s(-20, y, -3, y > 7 ? "cobblestone_wall" : "cobblestone"); s(-20, 10, -3, "campfire[lit=true]");
		for (int x = 11; x <= 16; x++) for (int z = -6; z <= -2; z++) { int t = Math.max(0, r(rock(x, z))); boolean rim = x == 11 || x == 16 || z == -6 || z == -2; s(x, t + 1, z, A); if (rim) { s(x, t + 1, z, x == 13 && z == -2 ? A : h(x, 2, z) < .2 ? A : "cobblestone_wall"); } }
		for (int[] g : new int[][] {{12, -5}, {14, -5}, {13, -3}, {15, -3}}) { int t = Math.max(0, r(rock(g[0], g[1]))); s(g[0], t, g[1], "coarse_dirt"); s(g[0], t + 1, g[1], "!grave_cross[facing=south]"); }
		for (int q = 0; q < 2; q++) for (int y = 1; y <= 4; y++) s(13 + q * 3, y, 13, "stripped_spruce_log"); for (int x = 13; x <= 16; x++) s(x, 5, 13, "spruce_slab"); s(14, 4, 13, "bell[attachment=ceiling,facing=north]"); s(15, 4, 13, "chain");
		// the landing: planks on piles, a crane, a boat pulled up, nets
		for (int x = 17; x <= 36; x++) for (int z = 6; z <= 10; z++) { boolean rim = z == 6 || z == 10; s(x, 0, z, rim ? "stripped_dark_oak_wood" : mix(PLANK, 1, x, z)); for (int y = 1; y < 6; y++) s(x, y, z, A); if (x > 22 && rim && x % 4 == 0) { pile(x, z, 2, "spruce_log"); if (x % 8 == 0) s(x, 3, z, "lantern"); } }
		for (int z = 4; z <= 14; z++) for (int x = 33; x <= 37; x++) { s(x, 0, z, x == 33 || x == 37 || z == 4 || z == 14 ? "stripped_dark_oak_wood" : mix(PLANK, z, 2, x)); for (int y = 1; y < 6; y++) s(x, y, z, A); if ((x == 33 || x == 37) && z % 5 == 4) pile(x, z, 1, "spruce_log"); }
		for (int y = 1; y <= 7; y++) s(35, y, 13, "dark_oak_log"); for (int z = 14; z <= 18; z++) s(35, 7, z, "dark_oak_log[axis=z]"); for (int y = 6; y >= 2; y--) s(35, y, 18, "chain"); s(35, 1, 18, "barrel[facing=up]"); s(35, 6, 14, "dark_oak_fence"); put(34, 1, 5, "!fish_trap[facing=south]"); put(35, 1, 5, "barrel[facing=up]"); put(36, 1, 12, "!net_floats[facing=south]"); put(34, 1, 12, "barrel[facing=south]"); put(20, 1, 10, "!fish_rack[facing=north]"); put(21, 1, 6, "barrel[facing=up]");
		for (int y = -5; y <= 0; y++) { s(38, y, 9, "ladder[facing=east" + (y <= -2 ? ",waterlogged=true]" : "]")); s(37, y, 9, "spruce_log"); }
		wreckedBow(-25, 12); stacks();
		for (int[] t : new int[][] {{9, -9, 5}, {-10, 14, 6}, {17, 1, 4}}) bent(t[0], Math.max(0, r(rock(t[0], t[1]))) + 1, t[1], t[2]);
		for (int[] f : new int[][] {{-6, 1, 13, 0}, {8, 1, 4, 0}, {-11, 1, 8, 0}, {0, 8, -16, 1}, {2, 24, -16, 0}, {24, 1, 8, 1}}) who(f[0], f[1], f[2], f[3]);
	}
	/** Trees that grew up in the wind. */
	private void bent(int x, int y, int z, int n) { double px = x; for (int i = 0; i < n; i++) { px += i * .28; s(r(px), y + i, z, "spruce_wood"); if (i > 1) s(r(px) - 1, y + i, z, "spruce_wood"); } for (int a = 0; a <= 6; a++) for (int c = -2; c <= 2; c++) for (int e = 0; e < 2; e++) if (h(x + a, e, z + c) < .74 - a * .04 && Math.abs(c) <= 2 - e) { int qx = r(px) + a - 1; if (free(qx, y + n - 1 + e + a / 4, z + c)) s(qx, y + n - 1 + e + a / 4, z + c, "spruce_leaves[persistent=true]"); } }
	/** Teeth of stone in the water round the rock. */
	private void stacks() {
		for (int i = 0; i < 9; i++) { double a = i * .72 + .9, q = 33 + 6 * h(i, 1, 9); int cx = r(Math.cos(a) * q), cz = r(Math.sin(a) * q); if (cx > 14 && cz > -4 && cz < 24) continue; int t = (int) (h(i, 2, 9) * 9); double w = 1.6 + h(i, 3, 9) * 1.6;
			for (int y = -38; y <= t; y++) { double b = w + Math.max(0, -y) * .12 - Math.max(0, y) * .16 + soft(i, y * .5, 3) - .5; for (int x = -7; x <= 7; x++) for (int z = -7; z <= 7; z++) if (Math.hypot(x, z) < b + soft(x * .6 + i, y * .4, z * .6) * .9) s(cx + x, y, cz + z, y < -3 ? "?" + M + mix(ROCK, x, y, z) : y < 0 ? h(x, y, z) < .4 ? "prismarine" : "mossy_cobblestone" : mix(ROCK, x + i, y, z)); } }
	}
	/** Half of a ship on the stones. */
	private void wreckedBow(int cx, int cz) {
		for (int u = 0; u <= 13; u++) { double w = 5.2 * (1 - Math.pow(u / 13.5, 2.2)); for (int y = -4; y <= 4; y++) for (int v = -6; v <= 6; v++) { double t = (y + 4) / 8., b = w * (.35 + .65 * Math.sqrt(t)); if (Math.abs(v) > b) continue; boolean shell = Math.abs(v) > b - 1.2 || y == -4; if (soft(u * .3, y * .35, v * .3 + 4) > .66 && u < 9) continue; int x = cx - u + 6, yy = y + u / 4, z = cz + v + u / 3; if (shell) s(x, yy, z, u % 4 == 0 ? "dark_oak_log" : mix(HULL, x, y * 3, z)); else if (y == 1 && h(u, 3, v) < .7) s(x, yy, z, "spruce_slab"); else if (y > 1) s(x, yy, z, A); } }
		for (int i = 0; i < 6; i++) s(cx - 8 - i, 4 + i / 2 + 3, cz + 4, "dark_oak_log[axis=x]"); int by = 1; while (by > -2 && free(cx + 2, by - 1, cz + 1)) by--; chest(cx + 2, by, cz + 1, "realm_lighthouse");
	}
	private static double wide(int y) { return 8.9 - (y - TY) * .062; }
	private void tower() {
		int top = TY + STEP * ROOMS; String[] red = {"red_concrete", "red_terracotta", "red_concrete", "red_nether_bricks", "red_concrete"}, white = {"white_concrete", "calcite", "white_concrete", "smooth_quartz", "diorite"}, room = {"spruce_planks", "stripped_spruce_wood", "spruce_planks"};
		for (int x = -12; x <= 12; x++) for (int z = -12; z <= 12; z++) { double d = Math.hypot(x, z), an = Math.atan2(z, x), f = ((an - START) / (2 * Math.PI) % 1 + 2) % 1; int X = x, Z = TZ + z;
			for (int y = TY - 9; y < TY; y++) if (d < 10.2) s(X, y, Z, "stone_bricks");
			for (int y = TY; y <= top; y++) { double w = wide(y), in = w - 1.5; int q = (y - TY) % STEP, fl = (y - TY) / STEP; boolean cut = d > in - 2.1 && f > .50 && f < .985 && y > TY && y < top + 1;
				if (d > w + (y < TY + 3 ? 1.1 : 0)) { if (y > TY && at(X, y, Z) == null) s(X, y, Z, A); continue; }
				if (d > in) { boolean win = q >= 3 && q <= 4 && Math.abs(Math.IEEEremainder(an, Math.PI / 2)) * d < .8 && !(fl == 0 && z > 0); int band = (y - TY - 3) / 6; s(X, y, Z, y < TY + 3 ? mix(new String[] {"stone_bricks", "cobblestone", "stone_bricks", "mossy_stone_bricks"}, X, y, Z) : win ? "glass_pane" : y == top ? "polished_deepslate" : band % 2 == 0 ? mix(white, X, y, Z) : mix(red, X, y, Z)); continue; }
				if (q == 0) { s(X, y, Z, cut ? A : y == top ? "polished_deepslate" : d < 1.2 ? "dark_oak_planks" : mix(room, X, y, Z)); continue; }
				s(X, y, Z, A); }
			// the stair along the wall: a whole turn from floor to floor, half a block at a time
			for (int fl = 0; fl < ROOMS; fl++) { double y = f * STEP; int half = (int) Math.floor(y * 2 + .5); int by = TY + fl * STEP + (half + 1) / 2; double in = wide(by) - 1.5; if (half < 1 || d > in || d <= in - 2.1) continue; s(X, by, Z, half % 2 == 1 ? "spruce_slab[type=bottom]" : "spruce_slab[type=top]"); if (half > 14) s(X, by, Z, "spruce_slab[type=top]"); }
			// rails where the floor is open
			for (int fl = 1; fl <= ROOMS; fl++) { int y = TY + fl * STEP; double in = wide(y) - 1.5; if (d <= in - 2.1 && d > in - 3.1 && f > .50 && f < .94) s(X, y + 1, Z, fl == ROOMS ? "polished_deepslate_wall" : "spruce_fence"); }
		}
		for (int y = 1; y <= 3; y++) for (int z = 5; z <= 10; z++) for (int x = -1; x <= 1; x++) if (y < 3 || x == 0) s(x, TY + y, TZ + z, A); for (int x = -2; x <= 2; x++) { s(x, TY + 4, TZ + 10, x == 0 ? "lantern[hanging=true]" : A); s(x, TY + 5, TZ + 10, "dark_oak_slab"); s(x, TY + 5, TZ + 9, "dark_oak_planks"); }
		int[] F = {TY + 1, TY + 1 + STEP, TY + 1 + 2 * STEP, TY + 1 + 3 * STEP}; // oil and rope, kitchen, bed and books, the workshop of the lens
		String[][] what = {{"barrel[facing=up]", "!old_crate[facing=south]", "barrel[facing=up]", "!net_floats[facing=south]", "!wood_pile[facing=south]", "barrel[facing=south]", "!buckets[facing=north]"}, {"smoker[facing=east]", "crafting_table", "!tea_table[facing=south]", "water_cauldron[level=3]", "!fish_rack[facing=south]", "barrel[facing=up]"}, {"bookshelf", "bookshelf", "lectern[facing=south]", "bookshelf", "!scroll_nest[facing=south]", "cartography_table"}, {"smithing_table", "!alchemy_set[facing=south]", "anvil[facing=east]", "tinted_glass", "!old_crate[facing=south]", "blast_furnace[facing=south]"}};
		for (int f = 0; f < 4; f++) { double in = wide(F[f]) - 4.4; for (int i = 0; i < what[f].length; i++) { double a = START + (.03 + i * .155) * 2 * Math.PI; int x = r(Math.cos(a) * in), z = TZ + r(Math.sin(a) * in); String b = what[f][i]; if (f == 0 && x > -3 && x < 3 && z > TZ) continue; put(x, F[f], z, b); } s(0, F[f] + STEP - 2, TZ, "lantern[hanging=true]"); }
		put(0, F[2], TZ, "blue_carpet"); put(1, F[2], TZ, "blue_carpet"); put(-1, F[2], TZ, "blue_carpet"); chest(0, F[1], TZ - 2, "realm_lighthouse"); chest(1, F[3], TZ + 1, "realm_lighthouse");
		// the gallery and the lamp
		for (int x = -11; x <= 11; x++) for (int z = -11; z <= 11; z++) { double d = Math.hypot(x, z); int X = x, Z = TZ + z; if (d > 10.4) continue; double in = wide(top) - 1.5;
			if (d > wide(top) - .2) { s(X, top, Z, d > 9.4 ? "polished_deepslate" : "deepslate_tiles"); if (d <= 9.3) s(X, top - 1, Z, "polished_deepslate"); s(X, top + 1, Z, d > 9.4 ? "iron_bars" : A); }
			for (int y = top + 1; y <= top + 20; y++) { if (d > 9.4 && y == top + 1) continue; int q = y - top; boolean ring = d > in - .3 && d <= in + .9; double an = Math.atan2(z, x); boolean post = Math.abs(Math.IEEEremainder(an + Math.PI / 8, Math.PI / 4)) * d < .75;
				if (q <= 9) { if (ring) s(X, y, Z, q == 1 || q == 9 ? "polished_deepslate" : post ? "waxed_weathered_copper" : "glass"); else if (d < in + 1 && at(X, y, Z) == null) s(X, y, Z, A); else if (d > in + .9) s(X, y, Z, A); }
				else { double dome = 8.2 * Math.sqrt(Math.max(0, 1 - Math.pow((q - 10) / 6.5, 2))); if (q < 17 && d <= dome && d > dome - 1.6) s(X, y, Z, q == 10 ? "waxed_cut_copper" : post ? "waxed_oxidized_cut_copper" : "waxed_weathered_cut_copper"); else if (at(X, y, Z) == null || d < 2) s(X, y, Z, A); } }
			// the light: a core of glowstone behind rings of glass, on an iron foot
			if (d < 3.4) for (int q = 1; q <= 9; q++) { double core = q < 3 ? 1.6 : 2.9 - Math.abs(q - 5.5) * .38; if (d > core) continue; s(X, top + q, Z, q < 3 ? "iron_block" : d < 1.2 ? "shroomlight" : (q & 1) == 1 ? "yellow_stained_glass" : "white_stained_glass"); } }
		for (int y = top + 17; y <= top + 21; y++) s(0, y, TZ, y == top + 17 ? "waxed_copper_block" : y == top + 21 ? "lightning_rod" : "iron_bars");
		int d0 = r(wide(top) - 1.5); for (int y = 1; y <= 2; y++) { s(0, top + y, TZ + d0, A); s(0, top + y, TZ + d0 + 1, A); } chest(-4, top + 1, TZ - 2, "realm_lighthouse");
	}

	// ------------------------------------------------------------------ the bay of the pirates
	private static double bayland(int x, int z) {
		double d = Math.hypot(x, z) + 4 * soft(x * .11, 2, z * .11) - 2, a = Math.abs(Math.atan2(x, -z)), w = 13.5 - 8.5 * Math.pow(Math.min(1, a / 2.55), 2.2), c = 31 + (a < .8 ? 2 : 0), e = Math.abs(d - c);
		double land = a > 2.62 ? -99 : e < w ? Math.min(2.2, (w - e) * .55 - 1.6) : -1.6 - (e - w) * (d < c ? 1.1 : 1.7); if (d < c && land < -9) land = d < 22 ? -9 : land;
		double hill = Math.hypot((x - 24) * .9, z + 25) + 3 * soft(x * .2, 3, z * .2) - 1.5; if (hill < 14) land = Math.max(land, 11 * Math.pow(Math.max(0, 1 - hill / 14), .55)); // the rock over the cave
		double bar = Math.hypot(x, z - 33) + 2 * soft(x * .2, 5, z * .2) - 1; land = Math.max(land, bar < 12 ? 0 : -(bar - 12) * .8); if (a > 2.62 && land < -9 && d < 30) land = -9; return land;
	}
	private void bay() {
		land(53, 53, 34, Isle::bayland, SAND, "grass_block");
		for (int x = -52; x <= 52; x++) for (int z = -52; z <= 52; z++) { int t = r(bayland(x, z)); if (t < 1) { if (t < -2 && t > -12 && h(x, 1, z) < .06 && at(x, t, z) != null) s(x, t + 1, z, "seagrass"); continue; } double n = soft(x * .15, 9, z * .15); if (t >= 3) { s(x, t, z, n > .5 ? mix(ROCK, x, t, z) : "moss_block"); if (t < 11 && h(x, 3, z) < .2) s(x, t + 1, z, h(x, 4, z) < .7 ? "short_grass" : "fern"); } else { s(x, t, z, t == 1 || n < .42 ? mix(SAND, x, t, z) : "grass_block"); if (n >= .42 && t > 1 && h(x, 3, z) < .4) s(x, t + 1, z, h(x, 4, z) < .7 ? "short_grass" : h(x, 4, z) < .85 ? "fern" : "dead_bush"); } }
		int[][] P = {{-14, -24, 9}, {-20, -30, 11}, {-28, -20, 10}, {-34, -8, 9}, {-31, 14, 8}, {-24, 24, 9}, {32, -6, 10}, {33, 8, 9}, {29, 20, 8}, {12, -38, 10}, {-8, -42, 11}, {-38, 3, 9}, {36, 1, 8}, {-26, -34, 9}, {20, 28, 7}};
		for (int i = 0; i < P.length; i++) { int t = r(bayland(P[i][0], P[i][1])); if (t >= 0) palm(P[i][0], t + 1, P[i][1], P[i][2], h(i, 7, 7) * 6.28); }
		// the sand bar: where the beast comes ashore. Ribs of what it has already eaten stand round it
		s(0, 1, 33, "!altar[boss=27]"); for (int i = 0; i < 9; i++) { double a = i * .7 + .2; int x = r(Math.cos(a) * 10.5), z = 33 + r(Math.sin(a) * 10.5), n = 3 + (int) (h(i, 1, 4) * 4); for (int y = 0; y <= n; y++) { int in = y > 1 ? (y - 1) / 2 : 0; int px = x - r(Math.cos(a) * in), pz = z - r(Math.sin(a) * in); s(px, y, pz, i % 3 == 0 ? "bone_block" : "stripped_dark_oak_wood"); } }
		for (int i = 0; i < 26; i++) { int x = r((h(i, 2, 4) - .5) * 20), z = 33 + r((h(i, 3, 4) - .5) * 20); if (Math.hypot(x, z - 33) > 4) put(x, 1, z, i % 4 == 0 ? "dark_oak_slab" : i % 4 == 1 ? "!net_floats[facing=south]" : i % 4 == 2 ? "dead_fire_coral_fan[waterlogged=false]" : "spruce_slab"); }
		// a walk of planks from the western horn to the bar
		for (int i = 0; i <= 26; i++) { double u = i / 26.; int x = r(-26 + 16 * u), z = r(20 + 12 * u + 2 * Math.sin(u * 6)); for (int e = -1; e <= 1; e++) { if (h(x, 5, z + e) > .9) continue; if (r(bayland(x, z + e)) < 0) s(x, 0, z + e, mix(PLANK, x * 3, 1, e)); for (int y = 1; y < 4; y++) s(x, y, z + e, A); } if (i % 6 == 3 && r(bayland(x, z + 2)) < 0) { pile(x, z + 2, 1, "spruce_log"); s(x, 2, z + 2, "lantern"); } }
		// the pier and the ship at it
		for (int z = -20; z <= 11; z++) for (int x = -5; x <= -1; x++) { boolean rim = x == -5 || x == -1; s(x, 0, z, rim ? "stripped_dark_oak_wood" : mix(PLANK, x * 3, 1, z)); for (int y = 1; y < 6; y++) s(x, y, z, A); if (rim && Math.floorMod(z, 6) == 5) { pile(x, z, z % 4 == 3 ? 3 : 2, "spruce_log"); s(x, z % 4 == 3 ? 4 : 3, z, "lantern"); } }
		for (int[] b : new int[][] {{-4, -14}, {-4, -13}, {-2, -5}, {-4, 2}, {-4, 9}, {-2, 10}}) { put(b[0], 1, b[1], b[1] % 2 == 0 ? "barrel[facing=up]" : "!old_crate[facing=south]"); if (b[1] == -14) put(b[0], 2, b[1], "barrel[facing=south]"); }
		ship(7, -2);
		for (int x = 0; x <= 2; x++) for (int z = -3; z <= -1; z++) { s(x, 1, z, x == 0 ? "spruce_slab" : "spruce_planks"); for (int y = 2; y < 5; y++) s(x, y, z, A); }
		slip(-36, -4); tavern(-3, -33); watch(-24, -27); cave();
		// tents, fires, the big table, somebody's X
		tent(-14, -36, "red_wool", "white_wool"); tent(-22, -16, "black_wool", "gray_wool"); tent(31, 14, "orange_wool", "white_wool"); tent(12, -30, "blue_wool", "white_wool");
		for (int[] f : new int[][] {{-15, -29}, {-27, -12}, {28, 9}}) { int t = Math.max(0, r(bayland(f[0], f[1]))); s(f[0], t, f[1], "stone"); s(f[0], t + 1, f[1], "campfire[lit=true]"); for (int j = 0; j < 4; j++) { int x = f[0] + (j < 2 ? 2 - j * 4 : 0), z = f[1] + (j > 1 ? 2 - (j - 2) * 4 : 0), g = Math.max(0, r(bayland(x, z))); s(x, g + 1, z, j < 2 ? "spruce_log[axis=z]" : "spruce_log[axis=x]"); } }
		int gx = 32, gz = -12, gt = 0; for (int e = -2; e <= 2; e++) for (int q = -1; q <= 1; q += 2) { gt = Math.max(0, r(bayland(gx + e, gz + e * q))); s(gx + e, gt, gz + e * q, "red_terracotta"); } gt = Math.max(0, r(bayland(gx, gz))); s(gx, gt - 1, gz, "sand"); chest(gx, gt - 2, gz, "realm_piratebay"); s(gx + 3, r(bayland(gx + 3, gz)) + 1, gz, "!grave_cross[facing=south]");
		for (int[] f : new int[][] {{-3, 1, -24, 0}, {-3, 1, -8, 0}, {9, 2, -7, 1}, {8, 2, 5, 0}, {-14, 2, -31, 0}, {-24, 2, -14, 0}, {29, 2, 11, 0}, {-3, 2, -34, 1}, {21, -7, -27, 1}, {21, -7, -22, 0}, {-34, 2, 0, 0}, {-12, 2, -21, 2}, {10, 2, -33, 2}}) who(f[0], f[1], f[2], f[3]);
	}
	private void tent(int cx, int cz, String a, String b) { int t = Math.max(0, r(bayland(cx, cz))); for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) { int ax = Math.abs(x), top = 4 - ax; s(cx + x, t, cz + z, "coarse_dirt"); for (int y = t - 1; y > t - 4; y--) s(cx + x, y, cz + z, "sand"); for (int y = 1; y <= 5; y++) s(cx + x, t + y, cz + z, y == Math.max(1, top) && ax < 4 ? Math.floorMod(z, 2) == 0 ? a : b : y < top && z == -3 ? a : A); } s(cx, t + 5, cz + 3, "spruce_fence"); put(cx - 1, t + 1, cz - 2, "red_bed[facing=north,part=head]"); s(cx - 1, t + 1, cz - 1, "red_bed[facing=north,part=foot]"); put(cx + 1, t + 1, cz - 2, "barrel[facing=south]"); s(cx + 1, t + 2, cz - 2, "lantern"); }
	/** A brig at anchor: whole, with her sails set and a cabin one can walk into. */
	private void ship(int cx, int cz) {
		int L = 17, D = 7; double W = 5.6; String trim = "stripped_dark_oak_wood";
		for (int u = -L; u <= L; u++) for (int v = -7; v <= 7; v++) { double f = Math.abs(u) / (double) L, w = u > 0 ? W * (1 - Math.pow(f, 2.4)) : W * (1 - .28 * Math.pow(f, 3)); double a = Math.abs(v); if (a > w + .3) continue; int x = cx + v, z = cz - u; boolean stern = u < -8, bow = u > 11; int deck = stern ? 6 : bow ? 3 : 1;
			for (int y = -D; y <= 1; y++) { double t = (y + D) / (double) D, b = w * (.40 + .60 * Math.sqrt(Math.min(1, t))) + .3; if (a > b) continue; boolean shell = a > b - 1.3 || u == L || u == -L || y == -D; s(x, y, z, y == 1 ? stern || bow || a > b - 1.2 ? trim : (u == 2 || u == 3 || u == 4) && a < 1.5 ? A : mix(PLANK, v * 3, 2, u) : shell ? y == 0 ? "red_terracotta" : y == -2 ? trim : mix(HULL, x, y * 3, z) : A); if (y == -3 && !shell) s(x, y, z, (u == 1 || u == 0 || u == -1) && a < 1.5 ? A : "spruce_planks"); }
			boolean rail = a > w - .9 || Math.abs(u) == L; if (stern) { boolean wall = a > w - .9 || u == -L || u == -9; for (int y = 2; y <= 5; y++) s(x, y, z, wall ? u == -9 && a < 1 && y < 4 ? A : y == 4 && (u == -L && a % 2 == 1 || u > -L && u < -9 && u % 2 == 0) ? "yellow_stained_glass" : y == 2 || y == 5 ? trim : mix(HULL, x, y * 3, z) : A); s(x, 6, z, wall ? trim : mix(PLANK, v * 3, 3, u)); }
			else if (bow) { s(x, 2, z, u == 12 || rail ? trim : "spruce_planks"); s(x, 3, z, rail ? trim : mix(PLANK, v * 3, 4, u)); }
			for (int y = deck + 1; y <= deck + 4; y++) if (at(x, y, z) == null) s(x, y, z, A);
			if (rail) { s(x, deck + 1, z, !stern && !bow && u % 4 == 0 ? "dark_oak_fence_gate[facing=" + (v < 0 ? "west" : "east") + "]" : u % 3 == 0 ? trim : "dark_oak_fence"); if (!stern && !bow && u % 4 == 0) { s(x, 0, z, "dark_oak_trapdoor[facing=" + (v < 0 ? "west" : "east") + ",open=true]"); int q = v < 0 ? 1 : -1; s(x + q, 2, z, "polished_blackstone"); s(x + 2 * q, 2, z, "blackstone"); } } }
		for (int i = 0; i < 4; i++) for (int e = 2; e <= 3; e++) for (int q = -1; q <= 1; q += 2) { s(cx + e * q, 2 + i, cz + 7 - 3 + i, "dark_oak_stairs[facing=south]"); for (int y = 3 + i; y < 7 + i; y++) if (y > 2 + i) s(cx + e * q, y, cz + 4 + i, A); if (i > 0) s(cx + e * q, 1 + i, cz + 4 + i, trim); } // up to the poop
		for (int i = 0; i < 5; i++) for (int e = -1; e <= 1; e++) { s(cx + e, -i, cz - 4 + i, "spruce_stairs[facing=north]"); for (int y = 1 - i; y <= 1; y++) s(cx + e, y, cz - 4 + i, A); if (i == 0) s(cx + e, 1, cz - 4, A); }
		int[][] mast = {{9, 21}, {-3, 26}}; for (int[] m : mast) { int mz = cz - m[0]; for (int y = -D + 1; y <= m[1]; y++) s(cx, y, mz, y % 7 == 0 ? "stripped_dark_oak_log" : "dark_oak_log"); for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) { double d = Math.hypot(x, z); if (d < 2.4) { if (d > .5) s(cx + x, m[1] - 5, mz + z, "dark_oak_planks"); if (d > 1.4) s(cx + x, m[1] - 4, mz + z, "dark_oak_fence"); } } s(cx, m[1] + 1, mz, "dark_oak_fence"); for (int e = 1; e <= 4; e++) for (int y = 0; y < 3; y++) s(cx, m[1] + 1 - y, mz + e, e == 2 && y == 1 ? "white_wool" : "black_wool");
			for (int j = 0; j < 2; j++) { int y = m[1] - 7 - j * 8, half = 5 + j * 2; if (y < 9) continue; for (int v = -half; v <= half; v++) { s(cx + v, y, mz - 1, "dark_oak_log[axis=x]"); if (Math.abs(v) < half) for (int e = 1; e <= 6; e++) { int belly = e > 1 && e < 6 && Math.abs(v) < half - 1 ? 2 : 1; if (y - e > (m[0] > 0 ? 3 : 2)) s(cx + v, y - e, mz - belly, e == 3 || e == 4 ? "red_wool" : "white_wool"); } } } }
		for (int i = 0; i < 8; i++) s(cx, 4 + i / 2, cz - L - i, "dark_oak_log[axis=z]");
		for (int[] g : new int[][] {{-2, 14}, {2, 14}, {0, 15}}) put(cx + g[0], 2, cz + g[1], g[0] == 0 ? "cartography_table" : g[0] < 0 ? "bookshelf" : "red_bed[facing=north,part=head]"); s(cx, 5, cz + 12, "lantern[hanging=true]"); chest(cx - 3, 2, cz + 12, "realm_piratebay"); s(cx, 7, cz + 11, "dark_oak_fence"); s(cx, 8, cz + 11, "spruce_trapdoor[facing=south,open=true]"); for (int q = -1; q <= 1; q += 2) { s(cx + 4 * q, 8, cz + L - 1, "lantern"); s(cx + 4 * q, 7, cz + L - 1, trim); }
		for (int i = 0; i < 10; i++) { int x = cx + (i % 2 == 0 ? -2 : 2), z = cz + 7 - i * 2 + (i > 4 ? -1 : 0); put(x, -2, z, i % 3 == 0 ? "barrel[facing=up]" : i % 3 == 1 ? "!old_crate[facing=south]" : "hay_block"); } chest(cx, -6, cz - 9, "realm_piratebay"); s(cx, -1, cz + 6, "lantern[hanging=true]"); s(cx, -1, cz - 8, "lantern[hanging=true]");
		for (int y = -6; y <= 1; y++) { s(cx - 6, y, cz + 2, y <= -2 ? "ladder[facing=west,waterlogged=true]" : "ladder[facing=west]"); }
	}
	/** A hull on the slip: keel, ribs, the first planks. */
	private void slip(int cx, int cz) {
		for (int u = -13; u <= 13; u++) { double w = 5 * (1 - Math.pow(Math.abs(u) / 13.5, 2.4)); int z = cz + u; s(cx, 3, z, "stripped_dark_oak_log[axis=z]"); for (int x = -7; x <= 7; x++) { int g = r(bayland(cx + x, z)); if (g < 0 && g > -5) { s(cx + x, 0, z, mix(PLANK, x, 1, z)); if (x % 5 == 0) pile(cx + x, z, -1, "spruce_log"); } }
			if (u % 5 == 0) for (int y = Math.max(0, r(bayland(cx, z))); y < 3; y++) s(cx, y, z, "spruce_log"); if (Math.abs(u) % 3 == 0) for (double t = 0; t <= 1; t += .05) for (int q = -1; q <= 1; q += 2) s(cx + r(q * w * Math.sqrt(t)), 3 + r(t * 6), z, "stripped_oak_wood"); else if (u > -9 && u < 5) for (int y = 3; y <= (u < -2 ? 6 : 5); y++) for (int q = -1; q <= 1; q += 2) if (h(u, y, q) < .85) s(cx + r(q * w * Math.sqrt((y - 3) / 6.)), y, z, "oak_planks"); }
		for (int q = -1; q <= 1; q += 2) for (int z = cz - 9; z <= cz + 9; z++) { int g = Math.max(0, r(bayland(cx + 7 * q, z))); if (z % 6 == 0) for (int y = g; y <= 6; y++) s(cx + 7 * q, y, z, "spruce_fence"); s(cx + 7 * q, 7, z, "spruce_slab"); } s(cx - 7, 8, cz, "lantern"); s(cx + 7, 8, cz + 5, "lantern"); put(cx + 6, 3, cz + 11, "!wood_pile[facing=south]");
	}
	/** The tavern under a ship's bottom: somebody turned a hull over and moved in. */
	private void tavern(int cx, int cz) {
		int g = 2; for (int x = -8; x <= 8; x++) for (int z = -7; z <= 7; z++) { boolean edge = Math.abs(x) == 8 || Math.abs(z) == 7; for (int y = g - 1; y > -4; y--) s(cx + x, y, cz + z, "cobblestone"); s(cx + x, g, cz + z, edge ? "cobblestone" : mix(PLANK, x, 1, z * 3)); for (int y = 1; y <= 4; y++) s(cx + x, g + y, cz + z, !edge ? A : Math.abs(x) == 8 && Math.abs(z) == 7 || Math.abs(x) == 8 && z % 7 == 0 ? "dark_oak_log" : y == 1 ? "cobblestone" : y == 3 && (Math.abs(z) == 7 ? Math.abs(x) % 3 == 2 && Math.abs(x) > 2 : Math.abs(z) % 3 == 2) ? "yellow_stained_glass_pane" : mix(HULL, x, y, z)); }
		for (int u = -12; u <= 12; u++) { double f = Math.abs(u) / 12.5, w = 9.6 * (1 - .75 * Math.pow(f, 2.6)); for (int v = -10; v <= 10; v++) for (int y = 0; y <= 8; y++) { double b = w * Math.sqrt(Math.max(0, 1 - Math.pow(y / 8.4, 1.8))); double a = Math.abs(v); if (a > b) continue; boolean shell = a > b - 1.4 || y >= 7 || Math.abs(u) == 12; if (shell) s(cx + u, g + 5 + y, cz + v, v == 0 && y >= 7 ? "stripped_dark_oak_log[axis=x]" : u % 4 == 0 ? "stripped_dark_oak_wood" : soft(u * .3, y, v * .3) > .74 ? "mossy_cobblestone" : mix(HULL, u, y * 3, v)); else if (Math.abs(u) < 12) s(cx + u, g + 5 + y, cz + v, y == 0 && Math.abs(u) < 9 && (v < -2 || u % 4 == 0) && Math.abs(v) < 8 ? v < -2 ? "spruce_planks" : "dark_oak_log[axis=z]" : A); } for (int y = 0; y < 2; y++) s(cx + u, g + 13 + y, cz, y == 0 ? "stripped_dark_oak_log[axis=x]" : Math.abs(u) < 3 ? "dark_oak_slab" : A); }
		for (int y = 1; y <= 3; y++) for (int x = -1; x <= 1; x++) s(cx + x, g + y, cz + 7, y == 3 && x != 0 ? "dark_oak_planks" : A); for (int x = -1; x <= 1; x++) for (int z = 8; z <= 12; z++) { int t = Math.max(0, r(bayland(cx + x, cz + z))); int y = Math.max(t, g - (z - 8)); for (int q = y; q > y - 3; q--) s(cx + x, q, cz + z, "spruce_planks"); for (int q = y + 1; q < y + 4; q++) s(cx + x, q, cz + z, A); }
		for (int x = -6; x <= 0; x++) { s(cx + x, g + 1, cz - 4, x == 0 ? A : "dark_oak_planks"); if (x < 0 && x % 2 == 0) s(cx + x, g + 2, cz - 4, "candle[candles=3,lit=true]"); s(cx + x, g + 1, cz - 6, x % 2 == 0 ? "barrel[facing=south]" : "!ale_keg[facing=south]"); s(cx + x, g + 2, cz - 6, x % 2 == 0 ? "barrel[facing=south]" : "bookshelf"); } put(cx - 7, g + 1, cz - 6, "smoker[facing=east]");
		for (int[] t : new int[][] {{-5, 1}, {5, 1}, {5, -3}, {-4, 4}}) { put(cx + t[0], g + 1, cz + t[1], "!tea_table[facing=south]"); put(cx + t[0] - 1, g + 1, cz + t[1], "spruce_stairs[facing=west]"); put(cx + t[0] + 1, g + 1, cz + t[1], "spruce_stairs[facing=east]"); s(cx + t[0], g + 4, cz + t[1], "lantern[hanging=true]"); }
		for (int i = 0; i < 5; i++) { s(cx + 7 - i, g + 1 + i, cz - 6, "spruce_stairs[facing=west]"); s(cx + 7 - i, g + 1 + i, cz - 5, "spruce_stairs[facing=west]"); for (int y = g + 2 + i; y <= g + 8; y++) for (int z = -6; z <= -5; z++) s(cx + 7 - i, y, cz + z, A); if (i > 0) for (int z = -6; z <= -5; z++) s(cx + 7 - i, g + i, cz + z, "dark_oak_planks"); }
		for (int i = 0; i < 3; i++) { put(cx - 6 + i * 3, g + 6, cz - 5, "red_bed[facing=north,part=head]"); s(cx - 6 + i * 3, g + 6, cz - 4, "red_bed[facing=north,part=foot]"); } chest(cx - 7, g + 6, cz - 3, "realm_piratebay"); s(cx - 3, g + 9, cz - 4, "lantern[hanging=true]"); chest(cx + 2, g + 1, cz - 2, "realm_piratebay");
		s(cx + 2, g + 5, cz + 9, "lantern[hanging=true]"); s(cx - 2, g + 5, cz + 9, "lantern[hanging=true]");
	}
	/** Four poles, a ladder, a crow's nest. */
	private void watch(int cx, int cz) { int g = Math.max(0, r(bayland(cx, cz))); for (int y = g; y <= g + 17; y++) for (int q = 0; q < 4; q++) { int x = q % 2 == 0 ? -2 : 2, z = q < 2 ? -2 : 2; s(cx + x, y, cz + z, "spruce_log"); if (y > g && (y - g) % 5 == 0) for (int e = -1; e <= 1; e++) { s(cx + e, y, cz + z, "spruce_log[axis=x]"); s(cx + x, y, cz + e, "spruce_log[axis=z]"); } } for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) { s(cx + x, g + 14, cz + z, "spruce_planks"); if (Math.max(Math.abs(x), Math.abs(z)) == 3) s(cx + x, g + 15, cz + z, "spruce_fence"); s(cx + x, g + 18, cz + z, Math.max(Math.abs(x), Math.abs(z)) == 3 ? "dark_oak_slab" : "dark_oak_planks"); } for (int y = g + 1; y <= g + 14; y++) { s(cx, y, cz + 1, "spruce_log"); s(cx, y, cz, "ladder[facing=north]"); } s(cx, g + 17, cz, "lantern[hanging=true]"); put(cx - 1, g + 15, cz - 1, "barrel[facing=up]"); s(cx + 1, g + 15, cz + 1, "bell[attachment=floor,facing=north]"); }
	/** Under the rock: a way in from the beach, a pool that is open to the sea, and what they have been hiding. */
	private void cave() {
		int cx = 24, cz = -25; for (int x = -13; x <= 13; x++) for (int z = -13; z <= 13; z++) for (int y = -10; y <= 3; y++) { double d = Math.sqrt(x * x * .9 + z * z + (y + 6) * (y + 6) * 2.2) + 3 * soft(x * .25, y * .3, z * .25) - 1.5; if (d > 12.4) continue; int X = cx + x, Z = cz + z; boolean pool = Math.hypot(x - 3, z + 2) < 4.2; if (d > 10) { s(X, y, Z, mix(new String[] {"stone", "tuff", "andesite", "mossy_cobblestone", "dripstone_block"}, X, y, Z)); continue; } s(X, y, Z, y < -8 ? pool && y > -10 ? "water" : "stone" : y == -8 ? pool ? "water" : mix(new String[] {"gravel", "sand", "stone", "sand"}, X, y, Z) : A); }
		for (int i = 0; i <= 15; i++) { int z = cz + 7 + i, fy = -8 + Math.min(9, i); int x = cx - 5 - i / 3; for (int e = -2; e <= 2; e++) for (int y = -1; y <= 5; y++) { boolean in = Math.abs(e) < 2 && y > 0 && y < 5; int X = x + e, Y = fy + y; if (in) s(X, Y, z, A); else if (y == 0 && Math.abs(e) < 2) s(X, Y, z, i < 9 ? "spruce_stairs[facing=south]" : "gravel"); else if (Y < r(bayland(X, z)) + 1 && Y <= 12 && !free(X, Y, z)) s(X, Y, z, y % 3 == 2 && Math.abs(e) == 2 ? "spruce_log" : mix(ROCK, X, Y, z)); } if (i % 5 == 2) s(x, fy + 4, z, "lantern[hanging=true]"); }
		for (int[] t : new int[][] {{-5, -4, 0}, {-6, -3, 1}, {-4, -6, 2}, {-6, 0, 0}, {-2, -7, 3}, {1, -7, 1}, {-7, -1, 3}, {-3, -5, 4}, {0, 5, 2}, {3, 5, 3}}) { String[] b = {"gold_block", "raw_gold_block", "!hoard[facing=south]", "barrel[facing=up]", "gold_block"}; put(cx + t[0], -7, cz + t[1], b[t[2]]); if (t[2] == 0) put(cx + t[0], -6, cz + t[1], "!hoard[facing=south]"); }
		for (int i = 0; i < 40; i++) put(cx - 5 + r((h(i, 1, 3) - .5) * 9), -7, cz - 3 + r((h(i, 2, 3) - .5) * 9), i % 2 == 0 ? "light_weighted_pressure_plate" : "yellow_carpet"); chest(cx - 6, -7, cz - 2, "realm_piratebay"); chest(cx - 3, -7, cz - 7, "realm_piratebay"); chest(cx, -7, cz - 6, "realm_piratebay"); s(cx - 4, 0, cz - 3, "chain"); s(cx - 4, -1, cz - 3, "lantern[hanging=true]"); s(cx + 3, -9, cz - 2, "sea_lantern");
	}

	// ------------------------------------------------------------------ the hall of the Weaver: a loom as large as a cathedral over nothing
	private static final String[] FLOOR = {"dark_oak_planks", "stripped_dark_oak_wood", "dark_oak_planks", "polished_blackstone", "dark_oak_planks"};
	/** What the cloths tell, from the first to the last: a king, his crown, the chain, the hand that pulls, the web, her. # dark, r red, g gold, w white, . ground */
	private static final String[][] CLOTH = {
		{"...........", "..g..g..g..", "..gg.g.gg..", "..ggggggg..", "..grgrgrg..", "..ggggggg..", "...........", "...wwwww...", "..ww#w#ww..", "..wwwwwww..", "...wwwww...", "..rrrrrrr..", ".rrrgrgrrr.", ".rrrrgrrrr.", ".rrrrrrrrr.", ".rrrrrrrrr.", "...........", "..#######..", "...#...#...", "..........."},
		{"...........", ".w.......w.", "..w.....w..", "...w...w...", "....w.w....", ".....w.....", "..g..w..g..", "..gg.w.gg..", "..ggggggg..", "..ggggggg..", "...........", "....www....", "....w#w....", "....www....", "...##.##...", "...#...#...", "..##...##..", "..#.....#..", ".##.....##.", "..........."},
		{"...........", "..##...##..", ".#..#.#..#.", ".#...#...#.", ".#..#.#..#.", "..##...##..", "..##...##..", ".#..#.#..#.", ".#...#...#.", ".#..#.#..#.", "..##.w.##..", ".....w.....", "...wwwww...", "...w#w#w...", "...wwwww...", "....www....", "...rrrrr...", "..rrrrrrr..", "..rrrrrrr..", "..........."},
		{"...........", ".....r.....", ".....r.....", ".....r.....", "..#..r..#..", "..##.r.##..", "...#.r.#...", "...##r##...", "....###....", "...#####...", "..#######..", "..#######..", "...#####...", "....###....", "...##r##...", "...#.r.#...", "..##.r.##..", "..#..r..#..", ".....r.....", "..........."},
		{"...........", ".w...w...w.", "..w..w..w..", "...w.w.w...", ".wwwwwwwww.", "...w.w.w...", "..w..w..w..", ".w..www..w.", "....w#w....", ".wwww#wwww.", "....w#w....", ".w..www..w.", "..w..w..w..", "...w.w.w...", ".wwwwwwwww.", "...w.w.w...", "..w..w..w..", ".w...w...w.", ".....w.....", "..........."},
		{"...........", "....g.g....", "...ggggg...", "...wwwww...", "..wwwwwww..", "..w#w#w#w..", "..wwwwwww..", "...w#w#w...", "...wwwww...", "...w#w#w...", "....www....", "....www....", ".#...w...#.", ".##.###.##.", "..#######..", "...#####...", "..#######..", ".##.###.##.", ".#...#...#.", "..........."}};
	private void loom() {
		int R = 34, H = 46; String silk = "white_wool", lit = "ochre_froglight";
		for (int x = -R - 2; x <= R + 2; x++) for (int z = -R - 2; z <= R + 2; z++) { double d = Math.hypot(x, z), a = Math.atan2(z, x); if (d > R + 1.5) continue; double ray = Math.abs(Math.IEEEremainder(a, Math.PI / 8)) * d; boolean thread = d > 7 && ray < .55, ring = false; for (double q = 7; q < R; q += 6.4) { double sag = q + Math.abs(Math.sin(a * 8)) * -1.5; if (Math.abs(d - sag) < .55) ring = true; }
			s(x, 0, z, d > R - .5 ? "polished_blackstone_bricks" : d < 2.2 ? "gold_block" : d < 3.4 ? "red_nether_bricks" : d < 6.6 ? (int) Math.round(a * 16 / Math.PI) % 2 == 0 ? "polished_blackstone" : "red_nether_bricks" : thread || ring ? "calcite" : mix(FLOOR, x, 0, z));
			int thick = 2 + (int) Math.max(0, (R - d) * .42 + 3 * soft(x * .2, 1, z * .2)); for (int y = 1; y < thick; y++) s(x, -y, z, y == 1 ? "dark_oak_planks" : y > thick - 3 ? h(x, y, z) < .5 ? silk : "bone_block" : mix(new String[] {"blackstone", "deepslate", "polished_blackstone_bricks"}, x, y, z));
			if (h(x, 5, z) < .018) for (int y = thick; y < thick + 3 + h(x, 6, z) * 7; y++) s(x, -y, z, silk);
			for (int y = 1; y <= H + 4; y++) s(x, y, z, A); }
		// eight spindles as thick as towers; the thread on each has its own colour
		String[] dye = {"red", "white", "black", "yellow", "red", "light_gray", "brown", "white"};
		for (int i = 0; i < 8; i++) { double a = i * Math.PI / 4 + Math.PI / 8; int cx = r(Math.cos(a) * 31), cz = r(Math.sin(a) * 31);
			for (int y = 0; y <= H; y++) { double w = y < 3 ? 3.9 - y * .4 : y < 6 ? 1.9 : y < 20 ? 2.2 + 1.7 * Math.sin((y - 6) / 14. * Math.PI) : y < 23 ? 1.9 : y < 37 ? 2.1 + 1.3 * Math.sin((y - 23) / 14. * Math.PI) : y < H - 3 ? 1.6 : 1.6 + (y - H + 3) * .8; boolean wound = y >= 6 && y < 20 || y >= 23 && y < 37; for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) { double d = Math.hypot(x, z); if (d > w) continue; s(cx + x, y, cz + z, wound ? (y + (x + z) / 3) % 4 == 0 ? dye[i] + "_terracotta" : dye[i] + "_wool" : y == 6 || y == 22 || y == 3 || y == H - 3 ? "gold_block" : y < 3 ? "polished_blackstone_bricks" : d > w - 1.1 && y % 3 == 0 ? "stripped_dark_oak_wood" : "dark_oak_wood"); } }
			// warp: threads from the head of every spindle to the ball of light, and down to the floor
			for (int j = 0; j < 3; j++) { double b = a + (j - 1) * .05; for (double t = 0; t <= 1; t += .01) { double q = 29.5 * (1 - t) + 5 * t; int y = r(H - 2 + 4 * t - Math.sin(t * Math.PI) * (4 + j * 2)); s(r(Math.cos(b) * q), y, r(Math.sin(b) * q), j == 1 ? silk : "white_stained_glass"); } }
			double g = a + Math.PI / 8, c = Math.cos(g), n = Math.sin(g); // cloths hang between them from a beam
			if (i != 1 && i != 5) { String[] art = CLOTH[(i > 5 ? i - 2 : i > 1 ? i - 1 : i) % CLOTH.length]; for (int u = -8; u <= 8; u++) { int px = r(c * 32.4 - n * u), pz = r(n * 32.4 + c * u); s(px, 34, pz, "dark_oak_log"); s(px, 35, pz, "dark_oak_slab"); }
				for (double u = -5.5; u <= 5.5; u += .4) for (int y = 0; y < 20; y++) { int col = Math.min(10, Math.max(0, (int) Math.floor(u + 5.5))); char k = art[y].charAt(col); boolean torn = y > 16 && soft(u * .7 + i * 5, y * .5, 1) > .60; if (torn) continue; double wave = .8 * Math.sin(u * .7 + i); int px = r(c * (32.2 + wave) - n * u * 1.18), pz = r(n * (32.2 + wave) + c * u * 1.18); boolean rim = col == 0 || col == 10 || y == 0; s(px, 33 - y, pz, (rim ? "yellow" : switch (k) { case '#' -> "black"; case 'r' -> "red"; case 'g' -> "yellow"; case 'w' -> "white"; default -> i % 2 == 0 ? "gray" : "brown"; }) + (rim ? "_terracotta" : "_wool")); } } }
		// the ring that carries it all, the ball of light
		for (double a = 0; a < Math.PI * 2; a += .01) for (int e = 0; e < 3; e++) for (int w = 0; w < 2; w++) s(r(Math.cos(a) * (31 + w)), H - 1 + e, r(Math.sin(a) * (31 + w)), e == 1 ? "polished_blackstone_bricks" : "dark_oak_log");
		for (int x = -7; x <= 7; x++) for (int y = -7; y <= 7; y++) for (int z = -7; z <= 7; z++) { double d = Math.sqrt(x * x + y * y + z * z); if (d > 6.4) continue; s(x, H + 4 + y, z, d > 5.3 ? Math.floorMod(x + y * 2 + z, 5) == 0 ? "bone_block" : Math.floorMod(x - y + z * 2, 4) == 0 ? lit : silk : lit); }
		for (int i = 0; i < 34; i++) { double a = h(i, 1, 8) * 6.28, q = 9 + h(i, 2, 8) * 19; int x = r(Math.cos(a) * q), z = r(Math.sin(a) * q), l = 6 + (int) (h(i, 3, 8) * 12); int y0 = H - 6; for (int y = y0; y > y0 - l; y--) if (free(x, y, z)) s(x, y, z, "chain"); if (free(x, y0 - l, z)) { s(x, y0 - l, z, i % 3 == 0 ? "!cocoon" : i % 3 == 1 ? "lantern[hanging=true]" : "!cocoon"); if (i % 3 != 1) s(x, y0 - l - 1, z, "!cocoon"); } }
		// her seat at the north: a heddle of gold wires, bobbins, a heap of what she has cut off
		for (int x = -9; x <= 9; x++) { for (int z = -30; z <= -27; z++) { int st = z == -27 ? 1 : z == -28 ? 2 : 3; if (Math.abs(x) <= 9 - st) for (int y = 1; y <= st; y++) s(x, y, z, y == st ? "red_nether_bricks" : "polished_blackstone_bricks"); } if (Math.abs(x) <= 7 && x % 2 != 0) for (int y = 4; y <= 15 - Math.abs(x) / 2; y++) s(x, y, -30, y % 6 == 0 ? "gold_block" : "waxed_copper_grate"); if (Math.abs(x) <= 7) for (int y = 15 - Math.abs(x) / 2; y <= 16 - Math.abs(x) / 2; y++) s(x, y, -30, "gold_block"); }
		String[] stuff = {"!cocoon", "!silk_loom[facing=south]", "loom[facing=south]", "red_wool", "!silk_loom[facing=south]", "white_wool", "!bone_candelabra[facing=south]", "!skull_pile[facing=south]"};
		for (int i = 0; i < 46; i++) { double a = h(i, 4, 8) * 6.28, q = 24.5 + h(i, 5, 8) * 3; int x = r(Math.cos(a) * q), z = r(Math.sin(a) * q); if (Math.abs(x) < 6 && z > 0) continue; String b = stuff[(int) (h(i, 6, 8) * stuff.length)]; put(x, 1, z, b); if (b.endsWith("_wool") && h(i, 7, 8) < .5) put(x, 2, z, b.replace("_wool", "_carpet")); }
		// the way in: a strip of cloth over the void, held by its own threads
		for (int z = 34; z <= 50; z++) for (int x = -3; x <= 3; x++) { boolean rim = Math.abs(x) == 3; if (z > 47 && Math.abs(x) > 50 - z) continue; s(x, 0, z, rim ? "yellow_terracotta" : Math.floorMod(z, 6) == 0 ? "black_wool" : (Math.abs(x) + z) % 4 == 0 ? "white_wool" : "red_wool"); s(x, -1, z, "dark_oak_planks"); for (int y = 1; y < 8; y++) s(x, y, z, A); if (rim && z % 6 == 4) { s(x, 1, z, "polished_blackstone_wall"); s(x, 2, z, "polished_blackstone_wall"); s(x, 3, z, "lantern"); for (int y = 4; y < 26; y++) s(x, y, z, "chain"); } }
	}
}
