package dev.center.arachnophobia.world;

import java.lang.ref.SoftReference;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Buildings put together the way a builder does it: plinth, buttress, column, arch, cornice, vault. A whole building is raised once into a box of
 * names and read from there. No Minecraft in here, like in {@link Vast}.
 */
final class Keep {
	private static final ConcurrentHashMap<String, SoftReference<Keep>> READY = new ConcurrentHashMap<>();
	static Keep of(String shape) {
		SoftReference<Keep> r = READY.get(shape); Keep k = r == null ? null : r.get(); if (k != null) return k;
		synchronized (Keep.class) { r = READY.get(shape); k = r == null ? null : r.get(); if (k == null) { k = new Keep(shape); READY.put(shape, new SoftReference<>(k)); } return k; }
	}
	static boolean is(String s) { return true; }
	static int[] box(String s) { return switch (s) { case "pride" -> new int[] {31, -8, 34, -46, 47}; case "coil" -> new int[] {38, -35, 13, -38, 42}; case "clockwork" -> new int[] {26, -10, 63, -26, 28}; case "organ" -> new int[] {28, -10, 58, -42, 42}; case "anthill" -> new int[] {42, -26, 42, -44, 50}; case "garden" -> new int[] {32, -6, 52, -46, 52}; case "nautilus" -> new int[] {42, -10, 44, -40, 44}; case "chrysalis" -> new int[] {34, -12, 104, -34, 36}; case "pagoda" -> new int[] {38, -6, 72, -60, 42}; case "bed" -> new int[] {42, -27, 46, -48, 48}; case "womb" -> new int[] {42, -4, 50, -42, 42}; case "sunken" -> new int[] {42, -26, 26, -42, 50}; case "lanternmine" -> new int[] {44, -36, 40, -64, 24}; case "viaduct" -> new int[] {24, -24, 26, -62, 56}; case "pyrefort" -> new int[] {41, -9, 46, -41, 44}; case "mastaba" -> new int[] {34, -27, 43, -56, 54}; case "apiary" -> new int[] {36, -22, 66, -36, 44}; case "hamlet", "cattown", "oasis", "piles", "longhouses" -> new int[] {34, -10, 34, -34, 34}; default -> new int[] {42, -32, 30, -50, 50}; }; }
	static int[] door(String s) { return switch (s) { case "pride" -> new int[] {0, 1, 46}; case "coil" -> new int[] {0, 1, 40}; case "clockwork" -> new int[] {0, 1, 27}; case "organ" -> new int[] {0, 1, 40}; case "anthill" -> new int[] {0, 1, 45}; case "garden" -> new int[] {0, 1, 44}; case "nautilus" -> new int[] {0, 1, 35}; case "chrysalis" -> new int[] {0, 1, 26}; case "pagoda" -> new int[] {0, 1, 39}; case "bed" -> new int[] {0, 1, 44}; case "womb" -> new int[] {0, 1, 30}; case "sunken" -> new int[] {4, 1, 30}; case "lanternmine" -> new int[] {0, 1, 18}; case "viaduct" -> new int[] {0, 1, 55}; case "pyrefort" -> new int[] {0, 1, 40}; case "mastaba" -> new int[] {0, 1, 52}; case "apiary" -> new int[] {0, 1, 40}; case "hamlet" -> new int[] {0, 1, 25}; case "cattown", "oasis", "longhouses" -> new int[] {0, 1, 27}; case "piles" -> new int[] {0, 1, 28}; default -> new int[] {0, 1, 47}; }; }

	private static final String AIR = "air";
	private final int bx, y0, y1, z0, z1, X, Z; private final String[] g;
	private Keep(String shape) {
		int[] b = box(shape); bx = b[0]; y0 = b[1]; y1 = b[2]; z0 = b[3]; z1 = b[4]; X = 2 * bx + 1; Z = z1 - z0 + 1; g = new String[X * Z * (y1 - y0 + 1)];
		switch (shape) { case "pride" -> pride(); case "coil" -> coil(); case "pagoda" -> conservatory(); case "bed" -> foundry(); case "hamlet" -> hamlet(); case "cattown" -> cattown(); case "oasis" -> oasis(); case "piles" -> piles(); case "longhouses" -> longhouses(); case "womb" -> womb(); case "sunken" -> sunken(); case "lanternmine" -> lanternmine(); case "viaduct" -> viaduct(); case "pyrefort" -> pyrefort(); case "clockwork" -> clockwork(); case "organ" -> organ(); case "mastaba" -> mastaba(); case "apiary" -> apiary(); case "anthill" -> fortress(); case "garden" -> theatre(); case "nautilus" -> observatory(); case "chrysalis" -> belltower(); default -> stepwell(); }
	}
	String at(int x, int y, int z) { return x < -bx || x > bx || y < y0 || y > y1 || z < z0 || z > z1 ? null : g[((y - y0) * Z + z - z0) * X + x + bx]; }

	// ------------------------------------------------------------------ the tool box
	private void s(int x, int y, int z, String b) { if (x >= -bx && x <= bx && y >= y0 && y <= y1 && z >= z0 && z <= z1) g[((y - y0) * Z + z - z0) * X + x + bx] = b; }
	/** The same on both sides of the axis. */
	private void m(int x, int y, int z, String b) { s(x, y, z, b); s(-x, y, z, b == null ? null : b.contains("=east") ? b.replace("=east", "=west") : b.replace("=west", "=east")); }
	private void box(int xa, int ya, int za, int xb, int yb, int zb, String b) { for (int y = ya; y <= yb; y++) for (int z = za; z <= zb; z++) for (int x = xa; x <= xb; x++) s(x, y, z, b); }
	private void mbox(int xa, int ya, int za, int xb, int yb, int zb, String b) { for (int y = ya; y <= yb; y++) for (int z = za; z <= zb; z++) for (int x = xa; x <= xb; x++) m(x, y, z, b); }
	private static double hash(int x, int y, int z) { return Dress.hash(90417, x, y, z); }
	private static double soft(double x, double y, double z) {
		int a = (int) Math.floor(x), b = (int) Math.floor(y), c = (int) Math.floor(z); double u = x - a, v = y - b, w = z - c, o = 0; u = u * u * (3 - 2 * u); v = v * v * (3 - 2 * v); w = w * w * (3 - 2 * w);
		for (int i = 0; i < 8; i++) o += hash(a + (i & 1), b + (i >> 1 & 1), c + (i >> 2)) * ((i & 1) == 1 ? u : 1 - u) * ((i >> 1 & 1) == 1 ? v : 1 - v) * ((i >> 2) == 1 ? w : 1 - w); return o;
	}
	private static int mod(int a, int b) { return Math.floorMod(a, b); }
	private static double oct(double x, double z) { x = Math.abs(x); z = Math.abs(z); return Math.max(Math.max(x, z), (x + z) * .7071); }
	private static String stair(String b, String f) { return b + "_stairs[facing=" + f + "]"; }
	private static String brow(String b, String f) { return b + "_stairs[facing=" + f + ",half=top]"; }
	/** Masonry: whole stretches of the second stone, a few cracks, heavier stone near the ground. */
	private static String stone(String[] p, int x, int y, int z) { double n = soft(x * .16, y * .16, z * .16); return y <= 1 && n > .3 ? p[3] : n > .68 ? p[1] : hash(x, y, z) < .05 ? p[2] : p[0]; }
	private static double ogive(double d, double w, double r) { double q = d + r - w; return d > w || q > r ? -99 : Math.sqrt(r * r - q * q); }
	/** A column with foot and head. */
	private void column(int x, int z, int a, int b, String shaft, String cap, String trim) {
		for (int y = a; y <= b; y++) s(x, y, z, y == a || y == b ? cap : shaft);
		String[] f = {"south", "north", "east", "west"}; int[][] d = {{0, -1}, {0, 1}, {-1, 0}, {1, 0}};
		for (int i = 0; i < 4; i++) { if (AIR.equals(at(x + d[i][0], a, z + d[i][1]))) s(x + d[i][0], a, z + d[i][1], stair(trim, f[i])); if (AIR.equals(at(x + d[i][0], b, z + d[i][1]))) s(x + d[i][0], b, z + d[i][1], brow(trim, f[i])); }
	}
	/** Winding stair: a newel, steps that rise one block every eighth of a turn, a round wall. */
	private void spiral(int cx, int cz, int a, int b, double r, String[] wall, String step, String newel, String lamp) {
		int R = (int) Math.ceil(r + 1.4);
		for (int x = -R; x <= R; x++) for (int z = -R; z <= R; z++) {
			double d = Math.hypot(x, z); if (d > r + 1.35) continue; int k = (int) Math.floor((Math.atan2(z, x) / (2 * Math.PI) + 1) * 8 + 1e-6) % 8;
			for (int y = a - 1; y <= b + 4; y++) {
				if (d > r + .35) { s(cx + x, y, cz + z, mod(y, 6) == 0 && y > a ? wall[1] : stone(wall, cx + x, y, cz + z)); continue; }
				if (d < .8) { s(cx + x, y, cz + z, mod(y, 5) == 2 ? lamp : newel); continue; }
				if (y < a) { s(cx + x, y, cz + z, step); continue; }
				boolean on = mod(y - a, 8) == k && y < b; if (y == b - 1 && mod(k - (b - 1 - a), 8) >= 1 && mod(k - (b - 1 - a), 8) <= 4) on = true; s(cx + x, y, cz + z, on ? step : AIR);
			}
		}
	}
	private void opening(int xa, int ya, int za, int xb, int yb, int zb) { box(Math.min(xa, xb), ya, Math.min(za, zb), Math.max(xa, xb), yb, Math.max(za, zb), AIR); }

	// ------------------------------------------------------------------ the Conservatory of the mantis: a cathedral of glass and old copper with a garden for a nave
	private static final String[] TUFF = {"minecraft:tuff_bricks", "minecraft:polished_tuff", "minecraft:tuff", "minecraft:polished_tuff"};
	private static final String CU = "minecraft:waxed_oxidized_cut_copper", CUB = "minecraft:waxed_oxidized_copper", TT = "minecraft:tuff_brick", PT = "minecraft:polished_tuff";
	private static final int CZ = -3;
	private static boolean hi(int x, int z) { x = Math.abs(x); return x <= 11 && z >= -34 && z <= 32 || x <= 29 && Math.abs(z - CZ) <= 11 || z < -34 && Math.hypot(x, z + 34) <= 11.3; }
	private static boolean low(int x, int z) { x = Math.abs(x); return x <= 20 && z >= -34 && z <= 32 || hi(x, z) || z < -34 && Math.hypot(x, z + 34) <= 20.3; }
	/** The place along a wall, so that every bay is six long. */
	private static int bay(int x, int z, double r) { return z < -34 ? (int) Math.round(Math.atan2(-(z + 34), Math.abs(x)) * r) : Math.abs(x) > 20 || Math.abs(z - CZ) == 11 && Math.abs(x) > 11 || z == 32 && Math.abs(x) > 11 ? Math.abs(x) - 11 + (z == 32 ? 1 : 0) : 32 - z; }
	private void conservatory() {
		int top = 28; String glass = "minecraft:glass", green = "minecraft:lime_stained_glass", tint = "minecraft:green_stained_glass";
		for (int x = -bx; x <= bx; x++) for (int z = z0; z <= z1; z++) {
			if (!low(x, z)) continue; boolean H = hi(x, z), eL = false, eH = false; int out = 99;
			for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) { eL |= !low(x + i, z + j); if (i == 0 || j == 0) eH |= H && !hi(x + i, z + j); }
			if (!H) for (int r = 1; r <= 10 && out == 99; r++) for (int[] d : new int[][] {{r, 0}, {-r, 0}, {0, r}, {0, -r}}) if (!low(x + d[0], z + d[1])) out = r;
			for (int y = y0; y < 0; y++) s(x, y, z, y > -3 ? "minecraft:polished_tuff" : "jade_rock");
			int t = bay(x, z, eH && !eL ? 11 : 20), d = Math.abs(mod(t, 6) - 3); boolean col = d == 3; double oc = oct(x, z - CZ);
			// floors
			boolean seam = mod(x, 4) == 0 || mod(z, 4) == 0; s(x, 0, z, Math.abs(x) <= 2 && z > 6 ? Math.abs(x) == 2 ? "polished_jade" : mod(x + z, 2) == 0 ? "jade_tiles" : PT : seam ? "polished_jade" : mod(x / 4 + z / 4, 2) == 0 ? "minecraft:tuff_bricks" : "jade_tiles");
			for (int y = 1; y <= (H ? top : 17); y++) s(x, y, z, AIR);
			if (!H) { s(x, 10, z, seam ? "polished_jade" : "minecraft:tuff_bricks"); int lean = 18 + (int) Math.round(4 * Math.min(1, out / 9.)); s(x, 18, z, AIR); for (int y = 18; y < lean; y++) s(x, y, z, AIR); s(x, lean, z, col || out <= 1 ? CU : mod(x + z, 5) == 0 ? tint : glass); }
			if (eL && !H) for (int y = 1; y <= 18; y++) { // the outer wall: one tall window over another in every bay
				int hA = d == 0 ? 8 : d == 1 ? 7 : 0, hB = d == 0 ? 16 : d == 1 ? 15 : 0; String b;
				if (y >= 3 && y <= hA || y >= 12 && y <= hB) b = d == 0 && (y == 5 || y == 14) ? CUB : mod(y, 5) == 1 ? green : glass;
				else if (d <= 2 && (y == 2 || y == 11)) b = "polished_jade"; else if (d == 2 && y > 2 && y < 17 && y != 10) b = "jade_pillar"; else if (y == 10 || y == 18) b = "chiseled_jade"; else if (d <= 1 && (y == hA + 1 || y == hB + 1)) b = PT; else b = stone(TUFF, x, y, z);
				s(x, y, z, b);
			}
			if (eH && !eL) for (int y = 1; y <= top; y++) { // the arcade: columns, arches, a gallery, windows over it
				String b; int a1 = d == 0 ? 8 : d == 1 ? 8 : d == 2 ? 7 : 0, a2 = d == 0 ? 16 : d == 1 ? 16 : d == 2 ? 15 : 0;
				if (y <= a1) b = AIR; else if (y >= 11 && y <= a2) b = y == 11 ? "minecraft:tuff_brick_wall" : AIR; else if (y >= 23 && y <= (d == 0 ? 27 : d == 1 ? 26 : 0)) b = y == 24 && d == 0 ? CUB : mod(y, 3) == 0 ? green : glass;
				else if (col) b = y == 1 || y == 9 || y == 17 ? "chiseled_jade" : y < 20 ? "jade_pillar" : "minecraft:tuff_bricks"; else if (y == 10 || y == 18 || y == 22 || y == top) b = "polished_jade"; else b = stone(TUFF, x, y, z);
				s(x, y, z, b);
			}
			if (eH && eL) for (int y = 1; y <= top; y++) s(x, y, z, y == 10 || y == 18 || y == top ? "chiseled_jade" : col && Math.abs(z - CZ) == 11 ? "jade_pillar" : Math.abs(z - CZ) == 11 && d <= 1 && (y > 2 && y < 9 || y > 11 && y < 17 || y > 19 && y < 26) ? mod(y, 5) == 1 ? green : glass : stone(TUFF, x, y, z));
		}
		// the high roof: a pointed vault of glass between copper ribs
		java.util.function.IntBinaryOperator roof = (x, z) -> { int a = Math.abs(x); double h = -99; if (a <= 11 && z >= -34 && z <= 32) h = ogive(a, 12, 17); if (a <= 29 && Math.abs(z - CZ) <= 11) h = Math.max(h, ogive(Math.abs(z - CZ), 12, 17)); if (z < -34) h = Math.max(h, ogive(Math.hypot(x, z + 34), 12.2, 17)); return h < 0 ? -1 : top + 1 + (int) Math.round(h); };
		for (int x = -bx; x <= bx; x++) for (int z = z0; z <= z1; z++) {
			int h = roof.applyAsInt(x, z); if (h < 0) continue; int n = h; for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) { int q = roof.applyAsInt(x + d[0], z + d[1]); n = Math.min(n, q < 0 ? top : q); }
			boolean trans = Math.abs(x) > 11, end = z == 32 || Math.abs(x) == 29; int a = trans ? Math.abs(x) - 11 : 32 - z; boolean rib = z < -34 ? Math.abs(Math.sin(Math.atan2(z + 34, x) * 4)) * Math.hypot(x, z + 34) < .8 : mod(a, 6) == 0, ridge = (trans ? z == CZ : x == 0);
			for (int y = top + 1; y <= h; y++) { boolean skin = y > n || y == h; s(x, y, z, end ? y == h ? CU : stone(TUFF, x, y, z) : skin ? rib || ridge ? CU : mod(y, 7) == 0 ? CUB : mod(x + y + z, 7) == 0 ? tint : glass : AIR); }
			if (ridge && !end) s(x, h + 1, z, mod(a, 6) == 0 ? "minecraft:lightning_rod" : "minecraft:waxed_oxidized_cut_copper_slab");
		}
		// rose windows in the three gables
		for (int u = -6; u <= 6; u++) for (int y = 20; y <= 38; y++) { double r = Math.hypot(u, y - 29), a = Math.atan2(y - 29, u); if (r > 6.4) continue; String b = r > 5.4 ? "polished_jade" : r < 1.3 ? "jade_lamp" : Math.abs(Math.sin(a * 4)) * r < .62 ? CUB : r > 3.4 && r < 4.2 ? CUB : r < 3.4 ? "minecraft:yellow_stained_glass" : green; s(u, y, 32, b); m(29, y, CZ + u, b); }
		// buttresses with flying arches
		for (int z = 32; z >= -34; z -= 6) { if (Math.abs(z - CZ) < 15) continue; for (int y = y0; y <= 21; y++) { m(21, y, z, y > 19 ? y == 21 ? "minecraft:tuff_brick_wall" : "chiseled_jade" : stone(TUFF, 21, y, z)); if (y <= 14) m(22, y, z, stone(TUFF, 22, y, z)); if (y <= 7) m(23, y, z, y == 7 ? stair(TT, "west") : stone(TUFF, 23, y, z)); } m(22, 15, z, stair(TT, "west")); for (int i = 0; i < 9; i++) { int x = 20 - i, y = 20 + i * 6 / 8; if (x > 11) { m(x, y + 1, z, stair(TT, "west")); m(x, y, z, "minecraft:tuff_bricks"); } } }
		for (int i = 0; i <= 8; i++) { double a = Math.PI * i / 8; for (int k = 0; k < 2; k++) { int x = (int) Math.round(Math.cos(a) * (21.4 + k)), z = -34 - (int) Math.round(Math.sin(a) * (21.4 + k)); for (int y = y0; y <= 20 - k * 6; y++) s(x, y, z, stone(TUFF, x, y, z)); s(x, 21 - k * 6, z, "minecraft:tuff_brick_wall"); } }
		for (int sx = 0; sx < 2; sx++) for (int e = 0; e < 2; e++) { int z = CZ + (e == 0 ? 12 : -12), x = sx == 0 ? 26 : 30; for (int y = y0; y <= 24; y++) m(x, y, z, stone(TUFF, x, y, z)); m(x, 25, z, "chiseled_jade"); m(x, 26, z, "minecraft:tuff_brick_wall"); m(x, 27, z, "jade_lamp"); }
		for (int k = -1; k <= 1; k += 2) { for (int u = -1; u <= 1; u++) for (int y = 4; y <= 17 - Math.abs(u); y++) s(9 * k + u - k, y, 32, y == 11 ? CUB : mod(y, 5) == 1 ? green : glass); for (int y = 3; y <= 17; y++) { s(6 * k, y, 32, "jade_pillar"); s(10 * k, y, 32, "jade_pillar"); }
			for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) { double o = oct(x, z); if (o > 3.3) continue; for (int y = y0; y <= 40; y++) { boolean belfry = y > 31 && y < 38; if (belfry && (x == 0 || z == 0)) { s(20 * k + x, y, 34 + z, x == 0 && z == 0 && y == 37 ? "jade_lamp" : AIR); continue; } if (y > 30 && o > 2.9 && y < 38) { s(20 * k + x, y, 34 + z, "jade_pillar"); continue; } if (belfry && o < 2.5) { s(20 * k + x, y, 34 + z, AIR); continue; } s(20 * k + x, y, 34 + z, y == 40 || y == 31 || y == 18 || y == 10 ? "polished_jade" : o > 2.5 && (x == 0 || z == 0) && mod(y, 9) > 3 && mod(y, 9) < 7 && y > 3 ? glass : stone(TUFF, x + 20, y, z)); } for (int i = 0; i < 14; i++) if (o < 3.9 - i * .29) s(20 * k + x, 41 + i, 34 + z, i == 0 ? CUB : CU); } s(20 * k, 55, 34, "minecraft:lightning_rod"); }
		tower(top); portal();
		// winding stairs in the corners between nave and transept, a bridge of glass from their head to the lantern
		for (int k = -1; k <= 1; k += 2) {
			spiral(16 * k, 14, 1, top + 1, 2.8, TUFF, "polished_jade", "jade_pillar", "jade_lamp");
			opening(16 * k - 1, 1, 18, 16 * k + 1, 3, 17); opening(13 * k, 1, 14, 12 * k, 3, 14); opening(16 * k + 1, 11, 17, 16 * k + 2, 13, 18);
			for (int x = 0; x <= 5; x++) for (int z = -5; z <= 5; z++) { double r = Math.hypot(x, z); for (int q = -1; q <= 1; q += 2) for (int y = 0; y < 9; y++) if (r < 4.6 - y * .52) s(16 * k + x * q, top + 6 + y, 14 + z, y == 0 ? "polished_jade" : CU); }
			for (int x = 2; x <= 17; x++) for (int z = CZ + 2; z <= 14; z++) { double u = (30 - x - z) * .7071, c = Math.abs((x - 2 - z) * .7071), r = Math.hypot(x - 16, z - 14), o = oct(x, z - CZ); if (c > 2.7 || u < 1 || o < 13.4 || r < 3.1) continue; boolean cut = r < 4.3 || o < 14.7; if (cut && c > 1.5) continue;
				for (int y = top; y <= top + 5; y++) s(x * k, y, z, y == top ? "polished_jade" : c <= 1.7 ? y < top + 5 && !(cut && y > top + 3) ? AIR : CU : y == top + 1 ? "minecraft:tuff_bricks" : y == top + 5 ? CU : "minecraft:glass"); }
		}
		for (int k = -1; k <= 1; k += 2) { spiral(16 * k, -20, 1, 11, 2.6, TUFF, "polished_jade", "jade_pillar", "jade_lamp"); for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) { double r = Math.hypot(x, z); if (r > 2.95 && r < 3.95 && at(16 * k + x, 14, -20 + z) != null) for (int y = 11; y <= 15; y++) s(16 * k + x, y, -20 + z, y == 11 && Math.abs(x) > 1 ? "minecraft:tuff_brick_wall" : AIR); } opening(16 * k - 1, 1, -23, 16 * k + 1, 3, -24); opening(13 * k, 1, -20, 12 * k, 3, -20); }
		garden();
	}
	/** The lantern over the crossing: eight sides, tall windows, a copper crown. Its floor is a ring of glass over the fountain. */
	private void tower(int top) {
		int wall = top + 16;
		for (int x = -15; x <= 15; x++) for (int z = CZ - 15; z <= CZ + 15; z++) {
			double o = oct(x, z - CZ); if (o > 14.6) continue; boolean edge = o > 13.5; double a = Math.atan2(z - CZ, x), side = Math.abs(((a / (Math.PI / 4)) % 1 + 1.5) % 1 - .5) * 2; // 1 at the corners of the octagon turned by half a side
			double along = Math.abs(Math.IEEEremainder(a, Math.PI / 4)) * 14; boolean corner = along > 4.3;
			for (int y = top + 1; y <= wall; y++) s(x, y, z, !edge ? AIR : corner ? y == wall || y == top + 1 ? "chiseled_jade" : "jade_pillar" : y > top + 2 && y < wall - 1 - along * .8 ? along < .6 ? CUB : mod(y, 6) == 0 ? CUB : mod(y, 6) == 3 ? "minecraft:lime_stained_glass" : "minecraft:glass" : y == wall ? "polished_jade" : stone(TUFF, x, y, z));
			double r = Math.hypot(x, z - CZ); s(x, top, z, r < 4.4 ? r > 3.5 ? "chiseled_jade" : "minecraft:lime_stained_glass" : edge || Math.abs(r - 9) < .6 ? "polished_jade" : corner && r > 9 ? "jade_tiles" : mod(x + z, 2) == 0 ? "jade_tiles" : PT);
			for (int i = 0; i <= 15; i++) { double w = 14.7 * Math.sqrt(Math.max(0, 1 - Math.pow(i / 15.5, 1.7))), w2 = 14.7 * Math.sqrt(Math.max(0, 1 - Math.pow((i + 1) / 15.5, 1.7))); if (o > w) continue; int y = wall + 1 + i; boolean skin = o > w - 1.15 || o > w2; s(x, y, z, !skin ? AIR : i == 0 || corner || along < .7 ? CU : mod(i, 5) == 4 ? CUB : "minecraft:green_stained_glass"); }
		}
		for (int y = 0; y < 11; y++) { double w = y < 5 ? 2.3 : 1.5 - (y - 5) * .3; for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) if (oct(x, z) <= w) s(x, wall + 15 + y, CZ + z, y == 0 || y == 5 ? CU : y < 5 ? oct(x, z) > 1.4 ? (x == 0 || z == 0 ? "jade_lamp" : CUB) : "jade_lamp" : CUB); }
		s(0, wall + 25, CZ, "minecraft:lightning_rod");
		for (int i = 0; i < 8; i++) { double a = Math.PI / 8 + i * Math.PI / 4; int x = (int) Math.round(Math.cos(a) * 15.4), z = CZ + (int) Math.round(Math.sin(a) * 15.4); for (int y = top + 1; y <= wall + 4; y++) s(x, y, z, y == wall + 4 ? "jade_lamp" : y > wall + 1 ? "minecraft:tuff_brick_wall" : y == wall + 1 ? "chiseled_jade" : stone(TUFF, x, y, z)); }
		// the arena: eight columns, a dais at the north wall
		for (int i = 0; i < 8; i++) { double a = i * Math.PI / 4 + Math.PI / 8; column((int) Math.round(Math.cos(a) * 11), CZ + (int) Math.round(Math.sin(a) * 11), top + 1, top + 14, "jade_pillar", "chiseled_jade", "jade_brick"); }
		for (int x = -4; x <= 4; x++) for (int z = CZ - 12; z <= CZ - 8; z++) if (oct(x, z - CZ) <= 13.4) s(x, top + 1, z, z == CZ - 8 ? "jade_brick_stairs[facing=north]" : Math.abs(x) == 4 ? "jade_brick_stairs[facing=" + (x < 0 ? "east" : "west") + "]" : "polished_jade");
		s(0, top + 2, CZ - 10, "altar[boss=10]"); m(3, top + 2, CZ - 11, "jade_lamp");
	}
	private void portal() {
		for (int z = 33; z <= 37; z++) for (int x = -7; x <= 7; x++) { int a = Math.abs(x), h = 12 - Math.max(0, a - 1); for (int y = y0; y <= Math.max(1, h); y++) { double in = ogive(a, 3.6, 6); boolean door = a <= 3 && y >= 1 && y <= 4 + in; if (y < 0) s(x, y, z, PT); else if (y == 0) s(x, y, z, a <= 3 ? "jade_tiles" : PT); else if (y > h) continue; else if (door) s(x, y, z, AIR); else if (y == h) s(x, y, z, x == 0 ? "chiseled_jade" : stair("minecraft:waxed_oxidized_cut_copper", x < 0 ? "east" : "west")); else s(x, y, z, a == 4 && z == 37 && y < 6 ? "jade_pillar" : a == 6 && y > 1 && y < 6 && z == 35 ? "minecraft:lime_stained_glass" : stone(TUFF, x, y, z)); } }
		s(0, 13, 37, "minecraft:lightning_rod");
		for (int x = -3; x <= 3; x++) for (int y = 1; y <= 4 + ogive(Math.abs(x), 3.6, 6); y++) s(x, y, 32, AIR);
		for (int z = 38; z <= 42; z++) for (int x = -3; x <= 3; x++) { s(x, 0, z, Math.abs(x) == 3 ? "polished_jade" : "jade_tiles"); for (int y = 1; y < 6; y++) s(x, y, z, AIR); for (int y = -1; y > -4; y--) s(x, y, z, PT); }
		m(4, 0, 40, PT); m(4, 1, 40, "minecraft:tuff_brick_wall"); m(4, 2, 40, "minecraft:tuff_brick_wall"); m(4, 3, 40, "jade_lamp");
	}
	private void garden() {
		String[] low = {"minecraft:fern", "minecraft:azalea", "minecraft:short_grass", "jade_reed", "minecraft:flowering_azalea", "mantis_orchid", "minecraft:fern", "minecraft:moss_carpet"};
		// beds along the nave, with a low wall of stone around them and a tree or a pool in each
		for (int b = 0; b < 3; b++) for (int k = -1; k <= 1; k += 2) { int za = 29 - b * 7; if (za - 4 < 11) continue; bed(k * 6, za - 2, 3, 2, b % 2 == (k > 0 ? 0 : 1), low); }
		for (int b = 0; b < 2; b++) for (int k = -1; k <= 1; k += 2) bed(k * 6, -19 - b * 8, 3, 3, b % 2 == (k > 0 ? 1 : 0), low);
		for (int k = -1; k <= 1; k += 2) { bed(k * 22, CZ - 5, 4, 3, false, low); bed(k * 22, CZ + 5, 4, 3, true, low); }
		for (int x = -7; x <= 7; x++) for (int z = CZ - 7; z <= CZ + 7; z++) { double r = Math.hypot(x, z - CZ); if (r > 6.4) continue; if (r > 5.4) s(x, 1, z, "jade_brick_slab"); else { s(x, 0, z, r > 4.6 ? "polished_jade" : "minecraft:water"); s(x, -1, z, r < 1.5 ? "jade_lamp" : "minecraft:prismarine_bricks"); if (r > 2 && hash(x, 3, z) < .14) s(x, 1, z, "minecraft:lily_pad"); } }
		for (int y = 0; y <= 9; y++) for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) { double r = Math.hypot(x, z), w = y == 4 ? 2.4 : y == 8 ? 1.5 : .5; if (r <= w) s(x, y, CZ + z, y == 9 ? "jade_lamp" : r < .5 ? "jade_pillar" : "polished_jade"); }
		s(0, 9, CZ, "jade_lamp");
		// the choir: a great old tree under glass
		for (int x = -8; x <= 8; x++) for (int z = -44; z <= -33; z++) { double r = Math.hypot(x, z + 38); if (r > 5.2) continue; s(x, 1, z, r > 4.2 ? "polished_jade" : "minecraft:moss_block"); if (r > 1.8 && r < 4.2) s(x, 2, z, low[(int) (hash(x, 8, z) * low.length)]); }
		tree(0, 2, -38, 16, 8.4, "fernwood_log", "fernwood_leaves[persistent=true]", "minecraft:flowering_azalea_leaves[persistent=true]");
		// vines and lamps from the ribs
		for (int z = 29; z >= -31; z -= 6) for (int k = -1; k <= 1; k += 2) if (Math.abs(z - CZ) > 15) { for (int y = 22; y <= 38; y++) if (AIR.equals(at(4 * k, y, z))) s(4 * k, y, z, y == 22 ? "jade_lamp" : "minecraft:chain"); }
	}
	private void bed(int cx, int cz, int w, int d, boolean pool, String[] low) {
		for (int x = -w; x <= w; x++) for (int z = -d; z <= d; z++) { boolean rim = Math.abs(x) == w || Math.abs(z) == d, corner = Math.abs(x) == w && Math.abs(z) == d; int X = cx + x, Q = cz + z; if (hi(X, Q) && at(X, 1, Q) != null && !AIR.equals(at(X, 1, Q))) continue;
			if (rim) { s(X, 1, Q, corner ? "chiseled_jade" : "polished_jade"); if (corner) s(X, 2, Q, "minecraft:lantern"); } else if (pool) { s(X, 1, Q, "minecraft:water"); s(X, 0, Q, "minecraft:mud"); if (hash(X, 1, Q) < .3) s(X, 2, Q, "minecraft:lily_pad"); } else { s(X, 1, Q, "minecraft:moss_block"); if (hash(X, 2, Q) < .75) s(X, 2, Q, low[(int) (hash(X, 4, Q) * low.length)]); } }
		if (!pool) tree(cx, 2, cz, 7, 3.2, hash(cx, 0, cz) < .5 ? "fernwood_log" : "petalwood_log", hash(cx, 0, cz) < .5 ? "fernwood_leaves[persistent=true]" : "petalwood_leaves[persistent=true]", null);
	}
	/** A tree with a bent trunk, boughs and a crown of several cushions. */
	private void tree(int x, int y, int z, int h, double r, String log, String leaf, String other) {
		int n = r > 5 ? 7 : 3; double[][] c = new double[n + 1][]; c[n] = new double[] {x, y + h, z, r * .62};
		for (int i = 0; i < n; i++) { double a = i * 2.4 + hash(x, 5, z) * 6; c[i] = new double[] {x + Math.cos(a) * r * .56, y + h - 1.5 - (i % 3) * r * .22, z + Math.sin(a) * r * .56, r * .48}; }
		for (int i = 0; i <= n; i++) { double q = c[i][3]; for (int a = (int) -q - 1; a <= q + 1; a++) for (int b = (int) -q; b <= q + 1; b++) for (int e = (int) -q - 1; e <= q + 1; e++) { double d = Math.sqrt(a * a + b * b * 2.2 + e * e) + hash(x + a, y + b, z + e) * .9; int X = (int) Math.round(c[i][0]) + a, Y = (int) Math.round(c[i][1]) + b, Q = (int) Math.round(c[i][2]) + e; if (d <= q && AIR.equals(at(X, Y, Q))) s(X, Y, Q, other != null && hash(X, Y, Q) < .3 ? other : leaf); } }
		int wide = r > 5 ? 1 : 0; for (int k = -1; k < h; k++) for (int a = -wide; a <= wide; a++) for (int b = -wide; b <= wide; b++) if (Math.abs(a) + Math.abs(b) <= (k < h * .7 ? wide : 0)) s(x + a, y + k, z + b, log);
		for (int i = 0; i < n; i++) for (int k = 0; k <= 8; k++) { double u = k / 8.; s((int) Math.round(x + (c[i][0] - x) * u), (int) Math.round(y + h * .55 + (c[i][1] - y - h * .55) * u), (int) Math.round(z + (c[i][2] - z) * u), log); }
	}

	// ------------------------------------------------------------------ the Foundry of the scolopendra: a hall of brick and iron over a casting pit
	private static final String[] IRON = {"minecraft:deepslate_bricks", "minecraft:deepslate_tiles", "minecraft:cracked_deepslate_bricks", "minecraft:polished_deepslate"}, RED = {"scarlet_bricks", "polished_scarlet", "cracked_scarlet_bricks", "minecraft:deepslate_bricks"};
	private static final int PZ = 2, DEEP = -21;
	private void foundry() {
		String DB = "minecraft:deepslate_brick", glow = "minecraft:orange_stained_glass", rust = "minecraft:waxed_weathered_cut_copper";
		for (int x = -31; x <= 31; x++) for (int z = -40; z <= 36; z++) {
			int a = Math.abs(x); boolean wing = a > 17; if (wing && (z < -28 || z > 28)) continue; int hTop = wing ? 9 : 17;
			for (int y = -5; y < 0; y++) s(x, y, z, "minecraft:deepslate_bricks");
			s(x, 0, z, a <= 1 && z > 14 ? "polished_scarlet" : mod(x, 5) == 0 || mod(z, 5) == 0 ? "minecraft:polished_deepslate" : (hash(x / 5, 0, z / 5) < .3 ? "scarlet_tiles" : "minecraft:deepslate_tiles"));
			boolean out = wing ? a == 31 || Math.abs(z) == 28 : z == 36 || z == -40 || a == 17; int t = mod(wing && a == 31 || !wing && a == 17 ? z + 28 : a, 7), d = Math.abs(t - 3); // d: 0 in the middle of a bay, 3 at a pier
			for (int y = 1; y <= hTop; y++) {
				String b = AIR;
				if (out) {
					boolean inner = !wing && a == 17 && Math.abs(z) <= 28, end = !wing && a < 17;
					if (inner && y <= (d <= 1 ? 6 : d == 2 ? 5 : 0)) b = AIR; // arches into the wings
					else if (d == 3 && y > 1) b = y == hTop ? "chiseled_scarlet" : "scarlet_pillar";
					else if (!inner && !wing && y >= 4 && y <= 13 + (d == 0 ? 1 : 0) && d <= 1 || inner && y >= 11 && y <= 15 && d <= 1 || wing && y >= 3 && y <= 6 && d <= 1) b = mod(y, 4) == 2 ? "minecraft:iron_bars" : glow;
					else if (y == hTop || y == 10 && !wing) b = "polished_scarlet"; else b = stone(IRON, x, y, z);
				}
				s(x, y, z, b);
			}
			if (wing) { int q = 10 + (31 - a) * 5 / 14; for (int y = 10; y <= q; y++) s(x, y, z, Math.abs(z) == 28 ? stone(IRON, x, y, z) : AIR); s(x, q, z, mod(z + 28, 7) == 6 ? "polished_scarlet" : rust); }
			else { // a saw of glass and copper
				int k = mod(z + 40, 11), q = 18 + (k * 8) / 10; for (int y = 18; y <= q; y++) s(x, y, z, a == 17 || z == 36 || z == -40 ? y == q ? "polished_scarlet" : stone(RED, x, y, z) : AIR); if (a < 17) s(x, q, z, mod(x + 17, 6) == 5 ? "polished_scarlet" : rust);
				if (k == 10) for (int y = 18; y <= 25; y++) if (a < 17) s(x, y, z, y == 25 || y == 18 ? "polished_scarlet" : mod(x + 17, 6) == 5 ? "minecraft:waxed_copper_block" : mod(y, 4) == 0 ? "minecraft:iron_bars" : glow);
			}
		}
		// piers outside, stepped
		for (int z = -25 + 0; z <= 28; z += 7) { for (int y = -5; y <= 9; y++) { m(32, y, z - 1, y == 9 ? stair(DB, "west") : stone(IRON, 32, y, z)); if (y <= 4) m(33, y, z - 1, y == 4 ? stair(DB, "west") : stone(IRON, 33, y, z)); } }
		// iron columns and trusses inside, a catwalk on them
		for (int z = -32; z <= 31; z += 9) for (int k = -1; k <= 1; k += 2) { if (Math.abs(z - PZ) < 4) continue; column(11 * k, z, 1, 17, "minecraft:waxed_oxidized_copper".equals("") ? "" : "scarlet_pillar", "chiseled_scarlet", DB); }
		for (int z = -39; z <= 35; z++) for (int x = 12; x <= 16; x++) { boolean rail = x == 12; if (z < -36 || z > 32) rail = false; m(x, 9, z, mod(z, 9) == 4 || x == 12 ? "minecraft:polished_deepslate" : "minecraft:waxed_weathered_copper_grate"); if (x == 12) m(x, 10, z, mod(z, 9) == 4 ? "minecraft:lantern" : "minecraft:iron_bars"); }
		for (int x = -11; x <= 11; x++) for (int z = 27; z <= 31; z++) { s(x, 9, z, z == 27 || z == 31 || mod(x, 6) == 0 ? "minecraft:polished_deepslate" : "minecraft:waxed_weathered_copper_grate"); if (z == 27 || z == 31) s(x, 10, z, "minecraft:iron_bars"); } mbox(12, 10, 28, 12, 10, 30, AIR);
		for (int k = -1; k <= 1; k += 2) for (int i = 0; i < 9; i++) for (int w = 0; w < 3; w++) { int z = 34 - w, x = (3 + i) * k; if (i < 9) { s(x, 1 + i, 34 - w, stair(DB, k > 0 ? "east" : "west")); for (int y = 1; y < 1 + i; y++) s(x, y, z, w == 2 ? stone(IRON, x, y, z) : "minecraft:deepslate_bricks"); for (int y = 2 + i; y < 6 + i; y++) s(x, y, z, AIR); } }
		mbox(12, 10, 32, 12, 10, 34, AIR); mbox(12, 9, 32, 12, 9, 34, "minecraft:polished_deepslate");
		// the crane over the pit
		for (int x = -16; x <= 16; x++) for (int q = -1; q <= 1; q += 2) { s(x, 15, PZ + 3 * q, "minecraft:waxed_weathered_copper"); if (mod(x, 4) == 0) for (int w = -2; w <= 2; w++) s(x, 15, PZ + w, "minecraft:iron_bars"); }
		for (int y = 6; y < 15; y++) s(0, y, PZ, "minecraft:chain"); for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) { double r = Math.hypot(x, z); if (r < 2.4) { s(x, 5, PZ + z, r > 1.5 ? "minecraft:waxed_copper_block" : "minecraft:lava"); s(x, 4, PZ + z, "minecraft:waxed_copper_block"); if (r < 1.6) s(x, 3, PZ + z, "minecraft:waxed_cut_copper"); } }
		// the furnace at the far end: a round tower of brick with a burning mouth, pipes up into the roof
		for (int x = -9; x <= 9; x++) for (int z = -39; z <= -22; z++) { double r = Math.hypot(x, z + 31); for (int y = 1; y <= 26; y++) { double w = y < 4 ? 8.4 : y < 16 ? 7.6 - (y - 4) * .12 : 6.2 - (y - 16) * .3; if (r > w) continue; boolean skin = r > w - 1.6, mouth = Math.abs(x) <= 2 && z > -31 && y >= 2 && y <= 5 - (Math.abs(x) == 2 ? 1 : 0); s(x, y, z, mouth ? r > w - 1.2 ? "minecraft:iron_bars" : "minecraft:lava" : y == 4 || y == 10 || y == 16 ? "minecraft:waxed_copper_block" : !skin && y < 6 ? "minecraft:magma_block" : mod((int) Math.round(Math.atan2(x, z + 31) * 7), 11) == 0 && y > 6 && y < 9 ? "scarlet_lamp" : stone(RED, x, y, z)); } }
		for (int y = 26; y <= 40; y++) for (int x = -3; x <= 3; x++) for (int z = -34; z <= -28; z++) { double r = Math.hypot(x, z + 31); if (r < 3.4) s(x, y, z, r < 2.2 ? y < 39 ? AIR : "minecraft:campfire[lit=true]" : y == 40 || y == 33 ? "polished_scarlet" : stone(RED, x, y, z)); }
		box(-1, 38, -32, 1, 38, -30, "minecraft:hay_block"); box(-1, 39, -32, 1, 39, -30, "minecraft:campfire[lit=true]");
		// the runnel of molten metal from the mouth to the pit
		for (int z = -23; z <= PZ - 9; z++) { s(0, 0, z, "minecraft:lava"); s(0, -1, z, "minecraft:magma_block"); m(1, 0, z, "chiseled_scarlet"); if (mod(z, 6) == 0) { m(0, 0, z, "minecraft:polished_deepslate"); } m(2, 0, z, "polished_scarlet"); }
		// four chimneys
		for (int k = -1; k <= 1; k += 2) for (int c = -1; c <= 1; c += 2) for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) for (int y = y0 + 20; y <= 38 + c * 4; y++) { double w = y < 8 ? 3.4 : y < 24 ? 2.9 : 2.4; int e = 38 + c * 4; double r = oct(x, z); if (y > e - 3 && y < e) w = 3.3; if (r > w + .3) continue; s(36 * k + x, y, c * 20 + z, r < 1.3 && y > 2 ? y > e - 2 ? "minecraft:magma_block" : AIR : y == e - 3 || y == 8 || y == 24 ? "polished_scarlet" : stone(RED, x + 36, y, z + c)); }
		// the casting pit: a round shaft, under it the hall of the great one
		for (int x = -18; x <= 18; x++) for (int z = PZ - 18; z <= PZ + 18; z++) {
			double r = Math.hypot(x, z - PZ), o = oct(x, z - PZ);
			if (r < 9.6) for (int y = 0; y >= -5; y--) s(x, y, z, r > 8.5 ? y == 0 ? "chiseled_scarlet" : stone(RED, x, y, z) : AIR); if (r >= 8.5 && r < 9.6) s(x, 1, z, mod((int) Math.round(Math.atan2(z - PZ, x) * 9), 5) == 0 ? "minecraft:lantern" : "minecraft:iron_bars");
			if (o > 17.6) continue; double cone = -6 - Math.max(0, r - 8.5) * .55; double al = Math.abs(Math.IEEEremainder(Math.atan2(z - PZ, x), Math.PI / 4)) * 16.5;
			for (int y = DEEP - 1; y <= -6 + 1; y++) { String b; boolean roof = r > 8.5 && y > cone; if (y > -5) continue; if (y == DEEP - 1) b = o > 16.4 ? "minecraft:deepslate_bricks" : r < 3 ? "scarlet_lamp" : Math.abs(r - 7) < .6 || Math.abs(r - 13) < .6 ? "chiseled_scarlet" : r > 13.6 && al < 1.6 ? "minecraft:lava" : Math.abs(Math.sin(Math.atan2(z - PZ, x) * 4)) * r < .8 ? "polished_scarlet" : mod(x + z, 2) == 0 ? "scarlet_tiles" : "minecraft:deepslate_tiles";
				else if (o > 16.4) b = al > 5.4 ? "scarlet_pillar" : al < 1.7 && y > DEEP + 1 && y < DEEP + 9 ? "minecraft:lava" : y == DEEP + 9 ? "chiseled_scarlet" : stone(IRON, x, y, z); else if (roof) b = al > 5.2 || Math.abs(r - 12) < .6 ? "polished_scarlet" : stone(RED, x, y, z); else b = r < 8.5 && y >= -5 ? AIR : AIR; s(x, y, z, b); }
			s(x, DEEP - 2, z, "minecraft:polished_deepslate");
		}
		for (int i = 0; i < 8; i++) { double a = Math.PI / 8 + i * Math.PI / 4; int x = (int) Math.round(Math.cos(a) * 12.4), z = PZ + (int) Math.round(Math.sin(a) * 12.4); column(x, z, DEEP, -10, "scarlet_pillar", "chiseled_scarlet", DB); s(x, DEEP + 4, z, "scarlet_lamp"); }
		for (int i = 0; i < 4; i++) { double a = i * Math.PI / 2 + Math.PI / 4; int x = (int) Math.round(Math.cos(a) * 7), z = PZ + (int) Math.round(Math.sin(a) * 7); for (int y = 1; y >= -14; y--) if (AIR.equals(at(x, y, z))) s(x, y, z, "minecraft:chain"); s(x, -14, z, "minecraft:lantern[hanging=true]"); }
		for (int x = -3; x <= 3; x++) for (int z = PZ - 13; z <= PZ - 9; z++) s(x, DEEP, z, z == PZ - 9 ? "scarlet_brick_stairs[facing=north]" : Math.abs(x) == 3 ? "scarlet_brick_stairs[facing=" + (x < 0 ? "east" : "west") + "]" : "polished_scarlet"); s(0, DEEP + 1, PZ - 11, "altar[boss=11]");
		// down on both sides
		for (int k = -1; k <= 1; k += 2) { spiral(24 * k, PZ, DEEP, 1, 3.2, IRON, "minecraft:polished_deepslate", "scarlet_pillar", "scarlet_lamp"); for (int y = 1; y <= 9; y++) for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) if (Math.hypot(x, z) < 4.7) { boolean on = Math.hypot(x, z) > 3.6; s(24 * k + x, y, PZ + z, !on ? AIR : y == 1 ? "minecraft:iron_bars" : AIR); }
			opening(24 * k - k * 4, 1, PZ - 1, 24 * k - k * 5, 1, PZ + 1); for (int x = 16; x <= 21; x++) for (int z = -3; z <= 3; z++) for (int y = DEEP - 1; y <= DEEP + 5; y++) { boolean in = Math.abs(z) <= 1 && y >= DEEP && y <= DEEP + 3; if (in || Math.hypot(x - 24, z) > 3.4) s(x * k, y, PZ + z, in ? AIR : y == DEEP - 1 ? "polished_scarlet" : stone(IRON, x, y, z)); } }
		// the gate
		for (int x = -8; x <= 8; x++) for (int z = 37; z <= 41; z++) { int a = Math.abs(x); for (int y = -5; y <= 13 - a / 2; y++) { boolean way = a <= 3 && y >= 1 && y <= 7 - (a == 3 ? 1 : 0); s(x, y, z, way ? AIR : y == 0 ? "polished_scarlet" : a == 4 && z == 41 && y > 0 && y < 8 ? "scarlet_pillar" : y == 13 - a / 2 ? stair(DB, x == 0 ? "north" : x < 0 ? "east" : "west") : a == 6 && y == 5 && z == 41 ? "scarlet_lamp" : stone(IRON, x, y, z)); } }
		box(-3, 1, 36, 3, 6, 36, AIR); for (int z = 42; z <= 48; z++) for (int x = -3; x <= 3; x++) { s(x, 0, z, Math.abs(x) == 3 ? "polished_scarlet" : "minecraft:deepslate_tiles"); s(x, -1, z, "minecraft:deepslate_bricks"); s(x, -2, z, "minecraft:deepslate_bricks"); for (int y = 1; y < 6; y++) s(x, y, z, AIR); }
		// machines in the wings: anvils, vats, stacks of ingots
		for (int z = -24; z <= 24; z += 7) for (int k = -1; k <= 1; k += 2) { if (Math.abs(z - PZ) < 8) continue; int x = 24 * k; box(x - 1, 1, z - 1, x + 1, 1, z + 1, "minecraft:polished_deepslate"); String w = new String[] {"minecraft:anvil", "minecraft:blast_furnace[lit=true]", "minecraft:waxed_copper_block", "minecraft:smithing_table"}[mod(z / 7 + (k > 0 ? 1 : 0), 4)]; s(x, 2, z, w); if (w.contains("copper")) { s(x - 1, 2, z, w); s(x, 2, z + 1, w); s(x, 3, z, w); } }
	}

	// ------------------------------------------------------------------ the Stepwell of the snake mother: four belts of stairs down to black water, a palace of galleries on the north side
	private static final String[] SAND = {"husk_bricks", "minecraft:cut_sandstone", "cracked_husk_bricks", "fossil_bricks"}; private static final int BOT = -24;
	private void stepwell() {
		String HB = "husk_brick", FB = "fossil_brick";
		for (int x = -40; x <= 40; x++) for (int z = -44; z <= 40; z++) {
			int q = Math.max(Math.abs(x), Math.abs(z)); boolean rim = q > 32; int k = rim ? 0 : q > 27 ? 1 : q > 22 ? 2 : q > 17 ? 3 : 4, f = -6 * k;
			String[] sides = {"east", "west", "south", "north"}; boolean ew = Math.abs(x) >= Math.abs(z); int t = ew ? z : x;
			for (int y = Math.max(y0, f - 4); y < f; y++) s(x, y, z, y > f - 3 ? "fossil_bricks" : "fossil_rock");
			s(x, f, z, rim ? mod(x, 6) == 0 || mod(z, 6) == 0 ? "polished_husk" : "husk_tiles" : mod(x + z, 2) == 0 ? "husk_tiles" : "minecraft:smooth_sandstone");
			for (int y = f + 1; y <= 14; y++) s(x, y, z, AIR);
			if (rim) { if (q == 33 && Math.abs(mod(t + 7, 14) - 7) > 1) s(x, 1, z, mod(t, 7) == 0 ? "chiseled_husk" : "husk_brick_wall"); if (q == 33 && mod(t, 14) == 7) s(x, 2, z, "husk_lamp"); continue; }
			int edge = 32 - 5 * (k - 1) - q; if (k == 4) edge = 17 - q; // steps away from the wall of this belt
			if (edge <= 1) { // the pointed flights that climb both ways
				int d = Math.abs(mod(t + 7, 14) - 7), h = 6 - d; boolean corner = Math.abs(t) > q - 2;
				if (!corner && h >= 1) { for (int y = f + 1; y < f + h; y++) s(x, y, z, stone(SAND, x, y, z)); boolean plus = mod(t + 7, 14) < 7; s(x, f + h, z, d == 0 ? "polished_husk" : stair(HB, ew ? plus ? "south" : "north" : plus ? "east" : "west")); }
			}
		}
		// the walls between the belts: cornice, niches with lamps between the flights
		for (int k = 0; k < 4; k++) { int q0 = 33 - 5 * k, f = -6 * k; for (int t = -q0; t <= q0; t++) for (int y = f - 6; y <= f; y++) for (int e = 0; e < 4; e++) { int x = e == 0 ? q0 : e == 1 ? -q0 : t, z = e == 2 ? q0 : e == 3 ? -q0 : t; if (y == f && k == 0) continue; int d = Math.abs(mod(t + 7, 14) - 7); boolean niche = d == 7 && y > f - 6 && y < f - 2 && Math.abs(t) < q0 - 3; if (y == f) s(x, y, z, "polished_husk"); else s(x, y, z, niche ? y == f - 5 ? "husk_lamp" : AIR : y == f - 1 ? "chiseled_husk" : d == 6 ? "husk_pillar" : stone(SAND, x, y, z)); if (niche) { int bxx = e == 0 ? x + 1 : e == 1 ? x - 1 : x, bz = e == 2 ? z + 1 : e == 3 ? z - 1 : z; s(bxx, y, bz, "serpent_bricks"); } } }
		// black water on the bottom, a cross of paths, an island
		for (int x = -13; x <= 13; x++) for (int z = -11; z <= 13; z++) { boolean path = Math.abs(x) <= 2 || Math.abs(z) <= 2 && Math.abs(x) > 2, isle = Math.hypot(x, z) < 6.4; if (isle) { double r = Math.hypot(x, z); s(x, BOT, z, r > 5.4 ? "polished_serpent" : r < 1.5 ? "serpent_lamp" : Math.abs(r - 3.5) < .6 ? "chiseled_serpent" : "serpent_tiles"); continue; } if (path) { s(x, BOT, z, Math.abs(x) == 2 || Math.abs(z) == 2 && Math.abs(x) > 2 ? "polished_serpent" : "serpent_tiles"); continue; } boolean rim = Math.abs(x) == 13 || z == -11 || z == 13 || Math.abs(x) == 3 || Math.abs(z) == 3; if (rim) { s(x, BOT, z, "polished_husk"); continue; } s(x, BOT, z, "minecraft:water"); s(x, BOT - 1, z, "minecraft:water"); s(x, BOT - 2, z, hash(x, 0, z) < .06 ? "serpent_lamp" : "serpent_bricks"); if (hash(x, 1, z) < .10) s(x, BOT + 1, z, "minecraft:lily_pad"); }
		palace(); for (int k = -1; k <= 1; k += 2) { kiosk(37 * k, 36, 1); kiosk(37 * k, 0, 1); }
		// the gate
		for (int x = -9; x <= 9; x++) for (int z = 38; z <= 42; z++) { int a = Math.abs(x); int h = a > 5 ? 13 : 10; for (int y = y0 + 28; y <= h; y++) { double arch = 4 + ogive(a, 3.6, 5); boolean way = a <= 3 && y >= 1 && y <= arch; s(x, y, z, way ? AIR : y == 0 ? "husk_tiles" : y == h || y == h - 3 ? "chiseled_husk" : a == 4 && y < 8 ? "husk_pillar" : a == 7 && y > 2 && y < 7 && z != 40 ? y == 3 ? "husk_lamp" : "serpent_bricks" : stone(SAND, x, y, z)); } if (a > 5) { double r = Math.hypot(a - 7.5, z - 40); for (int y = 14; y < 18; y++) if (r < 2.6 - (y - 14) * .6) s(x, y, z, "polished_nacre"); } else if (z == 38 || z == 42) s(x, h + 1, z, mod(x, 2) == 0 ? "husk_brick_wall" : "husk_brick_slab"); }
		m(7, 18, 40, "minecraft:lightning_rod"); for (int z = 43; z <= 50; z++) for (int x = -3; x <= 3; x++) { s(x, 0, z, Math.abs(x) == 3 ? "polished_husk" : "husk_tiles"); s(x, -1, z, "fossil_bricks"); s(x, -2, z, "fossil_bricks"); for (int y = 1; y < 6; y++) s(x, y, z, AIR); }
	}
	private void dome(int cx, int y, int cz, double r, double h, String skin, String rib) { for (int i = 0; i <= h; i++) { double w = i < 1 ? r + .3 : r * Math.pow(Math.max(0, 1 - Math.pow(i / h, 2.1)), .62) + (i < h * .35 ? .35 : 0), n = r * Math.pow(Math.max(0, 1 - Math.pow((i + 1) / h, 2.1)), .62); int R = (int) Math.ceil(r + 1); for (int x = -R; x <= R; x++) for (int z = -R; z <= R; z++) { double d = Math.hypot(x, z); if (d <= w) s(cx + x, y + i, cz + z, d > w - 1.2 || d > n - .2 ? i == 0 ? "chiseled_husk" : Math.abs(Math.sin(Math.atan2(z, x) * 4)) * d < .5 ? rib : skin : AIR); } } s(cx, y + (int) h + 1, cz, rib); s(cx, y + (int) h + 2, cz, "minecraft:lightning_rod"); }
	/** Four posts and a small dome. */
	private void kiosk(int cx, int cz, int y) { for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) { s(cx + x, y, cz + z, Math.abs(x) == 3 || Math.abs(z) == 3 ? "husk_brick_slab" : "polished_husk"); if (Math.abs(x) == 2 && Math.abs(z) == 2) for (int i = 1; i < 6; i++) s(cx + x, y + i, cz + z, i == 1 || i == 5 ? "chiseled_husk" : "husk_pillar"); if (Math.max(Math.abs(x), Math.abs(z)) <= 3) s(cx + x, y + 6, cz + z, Math.max(Math.abs(x), Math.abs(z)) == 3 ? "husk_brick_slab" : "polished_husk"); } dome(cx, y + 7, cz, 2.6, 3, "polished_nacre", "polished_serpent"); s(cx, y + 5, cz, "husk_lamp"); }
	/** Five floors of columns, balconies and rooms over the water. */
	private void palace() {
		int front0 = -17, zb = -46, w = 22; // front, back, half width
		for (int x = -w; x <= w; x++) for (int z = zb; z <= front0; z++) {
			int a = Math.abs(x);
			for (int y = BOT - 4; y <= 13; y++) {
				int wide = y > 6 ? 13 : w, zf = y > 6 ? -21 : -17; if (a > wide || z > zf) { s(x, y, z, y == 7 && (a == w || z == -17) ? mod(x + z, 6) == 0 ? "chiseled_husk" : "husk_brick_wall" : AIR); continue; }
				boolean side = a == wide, back = z == zb, front = z == zf;
				int fl = Math.floorDiv(y - BOT, 6), h = mod(y - BOT, 6); String b = AIR; // h 0 is the floor itself
				boolean hall = y > BOT && y < BOT + 12 && a <= 15 && z > zb + 3 && z < zf - 3;
				if (y < BOT) b = "fossil_bricks";
				else if (h == 0 && !hall) b = y == BOT ? mod(a, 6) == 0 || mod(z, 6) == 0 ? "polished_serpent" : "serpent_tiles" : mod(a, 6) == 3 || mod(z, 6) == 5 ? "polished_husk" : "husk_tiles";
				else if (side || back) b = side && z > zf - 5 && z < zf - 1 && h <= 3 && h > 0 && fl > 0 ? AIR : mod(side ? z : x, 6) == 0 ? "husk_pillar" : h == 3 && mod(side ? z : x, 6) == 3 ? "husk_lamp" : stone(SAND, x, y, z);
				else if (front) { int t = Math.abs(mod(a, 6) - 3); b = t == 3 && a > 0 || a == wide - 1 ? h == 1 || h == 5 ? "chiseled_husk" : "husk_pillar" : h == 5 || h == 4 && t >= 2 ? h == 5 ? "polished_husk" : brow("husk_brick", mod(a, 6) < 3 == x > 0 ? "west" : "east") : h == 1 && fl > 0 ? "husk_brick_wall" : AIR; }
				else if (!hall && z == zf - 5 && h > 0) b = Math.abs(mod(a, 11) - 4) <= 1 && h <= 4 || a <= 2 && h <= 4 ? AIR : mod(a, 11) == 1 ? "serpent_pillar" : h == 5 ? "chiseled_husk" : stone(SAND, x, y, z); // rooms behind the gallery
				else if (!hall && z < zf - 5 && (a == 7 || a == 16) && h > 0) b = z > -32 && z < -28 && h <= 3 ? AIR : stone(SAND, x, y, z);
				if (y >= 12 && y <= 13 && h > 0) b = side || back || front ? mod(x + z, 2) == 0 ? "husk_brick_wall" : y == 13 ? AIR : "husk_brick_slab" : AIR; if (y == 13) b = AIR;
				s(x, y, z, b);
			}
		}
		// the middle bay comes forward: a porch as high as the palace with a gable of carved stone
		int zf = -17; for (int x = -7; x <= 7; x++) for (int z = -16; z <= -13; z++) for (int y = BOT + 1; y <= 12; y++) { int a = Math.abs(x), h = mod(y - BOT, 6); boolean post = (a == 7 || a == 3) && z == -13; int gable = 12 - a * 5 / 7; if (y > gable) continue; s(x, y, z, y >= 7 ? y == gable ? stair("husk_brick", x == 0 ? "north" : x < 0 ? "east" : "west") : z == -13 ? Math.hypot(x, (y - 8) * 1.4) < 2 ? "serpent_lamp" : stone(SAND, x, y, z) : "husk_bricks" : h == 0 ? "polished_husk" : post ? h == 1 || h == 5 ? "chiseled_husk" : "husk_pillar" : z == -13 || a == 7 ? h == 5 ? "polished_husk" : h == 1 && y > BOT + 6 ? "husk_brick_wall" : AIR : AIR); }
		for (int f = 1; f < 5; f++) box(-6, BOT + 6 * f + 1, zf, 6, BOT + 6 * f + 1, zf, AIR);
		// the hall of the serpent: a wide door, columns, a dais with water on both sides
		box(-4, BOT + 1, zf, 4, BOT + 5, zf, AIR); for (int x = -4; x <= 4; x++) s(x, BOT + 6 - (Math.abs(x) == 4 ? 1 : 0), zf, "chiseled_serpent"); box(-4, BOT + 1, zf - 5, 4, BOT + 5, zf - 4, AIR);
		for (int x = -15; x <= 15; x++) for (int z = zb + 4; z < zf - 5; z++) { int a = Math.abs(x); s(x, BOT, z, a <= 1 ? "polished_serpent" : a == 2 ? "chiseled_serpent" : a == 14 || a == 15 ? "minecraft:water" : mod(x + z, 2) == 0 ? "serpent_tiles" : "serpent_bricks"); if (a >= 14) s(x, BOT - 1, z, mod(z, 5) == 0 ? "serpent_lamp" : "serpent_bricks"); s(x, BOT + 12, z, mod(a, 6) == 0 || mod(z, 6) == 0 ? "polished_serpent" : "serpent_bricks"); }
		for (int z = -26; z >= -40; z -= 7) for (int k = -1; k <= 1; k += 2) { column(10 * k, z, BOT + 1, BOT + 11, "serpent_pillar", "chiseled_serpent", "serpent_brick"); s(10 * k, BOT + 5, z, "serpent_lamp"); }
		for (int x = -5; x <= 5; x++) for (int z = -42; z <= -37; z++) s(x, BOT + 1, z, z == -37 ? "serpent_brick_stairs[facing=north]" : Math.abs(x) == 5 ? "serpent_brick_stairs[facing=" + (x < 0 ? "east" : "west") + "]" : "polished_serpent"); s(0, BOT + 2, -40, "altar[boss=12]");
		for (int x = -3; x <= 3; x++) for (int y = BOT + 2; y <= BOT + 10; y++) { double r = Math.pow(x / 3.6, 2) + Math.pow((y - BOT - 2) / 8.4, 2); if (r < 1) s(x, y, zb + 3, r > .62 ? "chiseled_serpent" : mod(x + y, 3) == 0 ? "serpent_lamp" : "serpent_bricks"); }
		// stairs from floor to floor behind the gallery at both ends
		for (int f = 1; f < 6; f++) for (int k = -1; k <= 1; k += 2) { int y = BOT + 6 * f; if (f == 1) { for (int i = 0; i < 6; i++) step(k, 19, BOT + 1 + i, -26 - i); continue; } for (int i = 0; i < 6; i++) if (f % 2 == 0) step(k, 19, y - 5 + i, -38 + i); else step(k, 19, y - 5 + i, -26 - i); }
		// the roof terrace: a great dome and four small ones
		int R = BOT + 36; for (int i = 0; i < 12; i++) { double a = i * Math.PI / 6 + Math.PI / 12; int x = (int) Math.round(Math.cos(a) * 7), z = -32 + (int) Math.round(Math.sin(a) * 7); for (int y = R + 1; y <= R + 6; y++) s(x, y, z, y == R + 1 || y == R + 6 ? "chiseled_husk" : "husk_pillar"); }
		for (int x = -8; x <= 8; x++) for (int z = -40; z <= -24; z++) { double r = Math.hypot(x, z + 32); if (r < 8.5) s(x, R + 7, z, r > 7.6 ? "husk_brick_slab" : "polished_husk"); if (r < 5.6) s(x, R + 7, z, AIR); } dome(0, R + 8, -32, 7, 8, "polished_nacre", "polished_serpent"); s(0, R + 1, -32, "polished_serpent"); s(0, R + 2, -32, "husk_lamp");
		for (int k = -1; k <= 1; k += 2) { kiosk(18 * k, zf - 4, R - 6); }
	}
	private void step(int k, int x, int y, int z) { boolean north = true; for (int w = -1; w <= 1; w++) { for (int i = 1; i <= 3; i++) if (!String.valueOf(at((x + w) * k, y + i, z)).contains("stairs")) s((x + w) * k, y + i, z, AIR); s((x + w) * k, y, z, "polished_husk"); } }

	// ------------------------------------------------------------------ the hamlet of the Spinners: steep roofs round a square, threads from the great spindle to every ridge
	private static final String TURF = "minecraft:grass_block", LOG = "gloamwood_log", PLANK = "gloamwood_planks", TILE = "nightwood", PATH = "minecraft:dirt_path";
	private static final String[] FACES = {"south", "west", "north", "east"};
	/** Into the world out of the frame of a house: u to the right, v out of its door; its front looks south, west, north or east. */
	private void in(int dir, int cx, int cz, int u, int y, int v, String b) {
		int x = switch (dir) { case 0 -> u; case 1 -> -v; case 2 -> -u; default -> v; }, z = switch (dir) { case 0 -> v; case 1 -> u; case 2 -> -v; default -> -u; };
		if (b.contains("facing=")) { int i = b.indexOf("facing=") + 7, j = i; while (Character.isLetter(b.charAt(j))) j++; String f = b.substring(i, j); for (int k = 0; k < 4; k++) if (FACES[k].equals(f)) { b = b.substring(0, i) + FACES[(k + dir) & 3] + b.substring(j); break; } }
		if (b.contains("axis=") && (dir & 1) == 1) b = b.contains("axis=x") ? b.replace("axis=x", "axis=z") : b.replace("axis=z", "axis=x");
		s(cx + x, y, cz + z, b);
	}
	private static boolean trodden(int x, int z) { double r = Math.hypot(x, z), a = Math.atan2(z, x); if (r < 7.6) return true; if (Math.abs(x) + .8 * Math.sin(z * .35) < 1.8 && z > 0) return true; if (r > 21) return false; for (int i = 0; i < 6; i++) { double g = i * Math.PI / 3 + Math.PI / 6 * 0 + Math.PI / 6, d = Math.IEEEremainder(a - g, 2 * Math.PI); if (Math.abs(d) * r < 1.3 + .4 * Math.sin(r)) return true; } return false; }
	private void hamlet() {
		for (int x = -34; x <= 34; x++) for (int z = -34; z <= 34; z++) { // the ground: level in the middle, meeting the land around it in a soft slope
			double r = Math.hypot(x, z) + 1.6 * soft(x * .15, 2, z * .15); if (r > 34) continue; int slope = r < 26 ? 0 : (int) Math.round((r - 26) * .9);
			for (int y = slope + 1; y <= 16; y++) s(x, y, z, AIR);
			if (slope == 0) { boolean p = trodden(x, z); double q = Math.hypot(x, z); s(x, 0, z, p ? q < 7 ? Math.abs(q - 5.4) < .6 ? "polished_silkstone" : mod(x + z, 2) == 0 ? "silkstone_tiles" : "silkstone_bricks" : hash(x, 0, z) < .25 ? "minecraft:coarse_dirt" : PATH : TURF); for (int y = -1; y >= -9; y--) s(x, y, z, "?" + (y > -4 ? "minecraft:dirt" : "minecraft:stone")); if (!p && hash(x, 1, z) < .22) s(x, 1, z, hash(x, 2, z) < .7 ? "minecraft:short_grass" : hash(x, 3, z) < .5 ? "minecraft:cornflower" : "minecraft:azure_bluet"); }
			else for (int y = -slope; y >= -10; y--) s(x, y, z, "?" + (y == -slope ? TURF : y > -slope - 3 ? "minecraft:dirt" : "minecraft:stone"));
		}
		// the great spindle in the middle of the square
		for (int y = 1; y <= 15; y++) { s(0, y, 0, LOG); double w = y == 1 ? 3.3 : y >= 5 && y <= 11 ? 2.6 * Math.sin((y - 4) / 8. * Math.PI) + .4 : 0; for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) { double r = Math.hypot(x, z); if (r > 0 && r <= w) s(x, y, z, y == 1 ? r > 2.3 ? "silkstone_brick_slab" : "polished_silkstone" : mod(y, 3) == 0 ? "wing_silk" : "silk_block"); } }
		for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) { s(d[0], 2, d[1], "minecraft:lantern"); s(d[0], 13, d[1], "gloamwood_slab"); } s(0, 16, 0, "silk_lamp"); s(0, 17, 0, "minecraft:lightning_rod");
		// six houses, each of another trade
		int[][] H = {{17, 10}, {0, 0}, {-17, 10}, {-18, -9}, {0, -20}, {18, -9}}; int[] D = {1, 0, 3, 3, 0, 1}, W = {4, 0, 4, 4, 5, 4}, L = {5, 0, 5, 5, 5, 5};
		for (int i = 0; i < 6; i++) if (i != 1) { house(H[i][0], H[i][1], D[i], W[i], L[i], i); thread(0, 14, 0, H[i][0], 6 + W[i], H[i][1]); }
		// two posts and a beam: the gate; a low hedge of stakes on both sides
		for (int k = -1; k <= 1; k += 2) { for (int y = 0; y <= 6; y++) s(4 * k, y, 24, y == 0 ? "silkstone_bricks" : LOG); s(4 * k, 7, 24, "silk_lamp"); s(3 * k, 5, 24, brow("gloamwood", k > 0 ? "east" : "west")); }
		for (int x = -5; x <= 5; x++) s(x, 6, 24, Math.abs(x) == 4 ? LOG : LOG + "[axis=x]"); for (int x = -2; x <= 2; x += 2) { s(x, 5, 24, "minecraft:chain"); s(x, 4, 24, "minecraft:lantern[hanging=true]"); }
		for (int i = 0; i < 180; i++) { double a = i * Math.PI / 90; int x = (int) Math.round(Math.cos(a) * 24.4), z = (int) Math.round(Math.sin(a) * 24.4); if (z > 20 && Math.abs(x) < 6) continue; if (AIR.equals(at(x, 1, z)) || String.valueOf(at(x, 1, z)).contains("grass")) { s(x, 1, z, mod(i, 12) == 0 ? LOG : "minecraft:dark_oak_fence"); if (mod(i, 12) == 0) { s(x, 2, z, LOG); s(x, 3, z, mod(i, 24) == 0 ? "minecraft:lantern" : "gloamwood_slab"); } } }
		field(-9, 17); field(10, 19); rack(9, -13, 0); rack(-8, -13, 0); rack(8, 10, 1); watch(-20, 1); watch(21, 1);
	}
	/** A sagging thread with a lamp half way. */
	private void thread(int xa, int ya, int za, int xb, int yb, int zb) { int n = 40; int lx = 99, lz = 99, ly = 99; for (int i = 2; i < n; i++) { double t = i / (double) n; int x = (int) Math.round(xa + (xb - xa) * t), z = (int) Math.round(za + (zb - za) * t), y = (int) Math.round(ya + (yb - ya) * t - 2.4 * Math.sin(t * Math.PI)); if (x == lx && y == ly && z == lz) continue; if (AIR.equals(at(x, y, z))) s(x, y, z, "minecraft:cobweb"); if (i == n / 2 && AIR.equals(at(x, y - 1, z))) { s(x, y - 1, z, "minecraft:chain"); s(x, y - 2, z, "minecraft:lantern[hanging=true]"); } lx = x; ly = y; lz = z; } }
	private void field(int cx, int cz) { for (int x = -3; x <= 3; x++) for (int z = -2; z <= 2; z++) { boolean rim = Math.abs(x) == 3 || Math.abs(z) == 2; s(cx + x, 0, cz + z, rim ? "gloamwood_log[axis=" + (Math.abs(z) == 2 ? "x" : "z") + "]" : x == 0 ? "minecraft:water" : "minecraft:farmland[moisture=7]"); s(cx + x, 1, cz + z, rim || x == 0 ? AIR : (z == 0 ? "minecraft:beetroots[age=3]" : cx < 0 ? "minecraft:wheat[age=7]" : "minecraft:carrots[age=7]")); } }
	/** Cloth drying between two posts. */
	private void rack(int cx, int cz, int dir) { for (int u = -2; u <= 2; u++) { boolean post = Math.abs(u) == 2; for (int y = 1; y <= 3; y++) in(dir, cx, cz, u, y, 0, post ? "minecraft:dark_oak_fence" : y == 3 ? "gloamwood_slab" : AIR); if (!post) in(dir, cx, cz, u, 2, 0, new String[] {"minecraft:pink_carpet", "minecraft:light_gray_carpet", "minecraft:purple_carpet"}[u + 1].replace("carpet", "wool")); } }
	private void watch(int cx, int cz) { for (int y = 1; y <= 9; y++) for (int a = -1; a <= 1; a += 2) for (int b = -1; b <= 1; b += 2) s(cx + a, y, cz + b, y < 7 ? LOG : "minecraft:dark_oak_fence"); for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) { s(cx + x, 7, cz + z, PLANK); if (Math.max(Math.abs(x), Math.abs(z)) == 2) s(cx + x, 8, cz + z, "minecraft:dark_oak_fence"); int q = Math.max(Math.abs(x), Math.abs(z)); s(cx + x, 10 + 2 - q, cz + z, q == 0 ? TILE + "_planks" : stair(TILE, Math.abs(x) >= Math.abs(z) ? x > 0 ? "west" : "east" : z > 0 ? "north" : "south")); } for (int y = 1; y <= 7; y++) s(cx, y, cz, "minecraft:ladder[facing=south]"); for (int y = 1; y <= 7; y++) s(cx, y, cz - 1, y == 7 ? PLANK : LOG); s(cx, 11, cz, "silk_lamp"); s(cx, 8, cz, AIR); }
	private void house(int cx, int cz, int dir, int w, int l, int kind) {
		int h = 4; String wall = kind % 2 == 0 ? "silk_bricks" : "paper_wall", base = "silkstone_bricks";
		for (int u = -w; u <= w; u++) for (int v = -l; v <= l; v++) {
			boolean ex = Math.abs(u) == w, ez = Math.abs(v) == l, post = (ex && (ez || mod(v + l, 5) == 0)) || ez && Math.abs(u) == 2 && v == l || ez && u == 0 && v == -l;
			for (int y = -3; y <= 0; y++) in(dir, cx, cz, u, y, v, base); in(dir, cx, cz, u, 1, v, ex || ez ? base : PLANK);
			for (int y = 2; y <= 1 + h; y++) { String b = AIR; if (ex || ez) { boolean win = y >= 3 && y <= 4 && (ex && mod(v + l, 5) >= 2 && mod(v + l, 5) <= 3 || v == -l && Math.abs(u) == 2); b = post ? LOG : y == 1 + h ? LOG + (ex ? "[axis=z]" : "[axis=x]") : win ? "minecraft:light_gray_stained_glass_pane" : y == 2 ? base : wall; if (v == l && Math.abs(u) <= 1 && y <= 4) b = u == 0 ? AIR : y <= 4 ? wall : b; if (v == l && u == 0 && y == 4) b = wall; } in(dir, cx, cz, u, y, v, b); }
		}
		// the roof: steep, wide over the walls, the gables timbered
		for (int i = 0; i <= w + 1; i++) for (int v = -l - 1; v <= l + 1; v++) { int u = w + 1 - i, y = h + 1 + i; boolean edge = Math.abs(v) == l + 1;
			for (int k = -1; k <= 1; k += 2) { in(dir, cx, cz, u * k, y, v, u == 0 ? TILE + "_planks" : stair(edge ? "gloamwood" : TILE, k > 0 ? "west" : "east")); if (edge && u > 0 && i > 0) in(dir, cx, cz, u * k, y - 1, v, brow("gloamwood", k > 0 ? "east" : "west")); }
			if (u == 0) in(dir, cx, cz, 0, y + 1, v, edge ? "gloamwood_slab" : TILE + "_slab");
			if (Math.abs(v) == l) for (int q = -u + 1; q < u; q++) in(dir, cx, cz, q, y, v, q == 0 ? i >= 1 && i <= 2 ? "minecraft:light_gray_stained_glass_pane" : LOG : i == 0 ? LOG + "[axis=x]" : wall);
			else if (Math.abs(v) < l) for (int q = -u + 1; q < u; q++) in(dir, cx, cz, q, y, v, i == 1 && mod(v + l, 5) == 0 ? LOG + "[axis=x]" : AIR); }
		// porch, steps, lamps
		in(dir, cx, cz, 0, 1, l + 1, "silkstone_brick_stairs[facing=north]"); in(dir, cx, cz, 0, 2, l, AIR); in(dir, cx, cz, 0, 3, l, AIR);
		for (int k = -1; k <= 1; k += 2) { in(dir, cx, cz, k, 1, l + 1, "silkstone_brick_slab"); in(dir, cx, cz, 2 * k, 4, l + 1, "minecraft:chain"); in(dir, cx, cz, 2 * k, 3, l + 1, "minecraft:lantern[hanging=true]"); in(dir, cx, cz, 2 * k, 1, l + 1, "urn[facing=south]"); }
		for (int v = -l + 2; v <= l - 1; v += 5) for (int k = -1; k <= 1; k += 2) { in(dir, cx, cz, (w + 1) * k, 2, v, "minecraft:dark_oak_trapdoor[facing=" + (k > 0 ? "east" : "west") + ",half=bottom,open=false]"); in(dir, cx, cz, (w + 1) * k, 2, v + 1, "minecraft:dark_oak_trapdoor[facing=" + (k > 0 ? "east" : "west") + ",half=bottom,open=false]"); }
		// hearth and chimney
		for (int y = 1; y <= h + w + 4; y++) for (int a = 0; a < 2; a++) if (a == 0 || y < 5) in(dir, cx, cz, w - a, y, -l + 1, a == 1 && y == 2 ? "minecraft:campfire[lit=true]" : a == 1 && y == 3 ? AIR : a == 1 && y > h + 3 ? y > h + 2 + 3 ? AIR : base : y == h + w + 4 ? "silkstone_brick_wall" : a == 0 || y > 3 ? base : base);
		in(dir, cx, cz, 0, h + 2, 0, "minecraft:lantern[hanging=true]"); in(dir, cx, cz, 0, h + 3, 0, "gloamwood_log[axis=x]"); for (int q = -w + 1; q < w; q++) in(dir, cx, cz, q, h + 3, 0, "gloamwood_log[axis=x]");
		for (int u = -1; u <= 1; u++) for (int v = -2; v <= 2; v++) in(dir, cx, cz, u, 2, v, "minecraft:" + (Math.abs(u) == 1 || Math.abs(v) == 2 ? "purple" : "light_gray") + "_carpet");
		// what they live from
		String[] a = switch (kind) { case 0 -> new String[] {"silk_loom", "minecraft:loom", "pollen_harp", "old_crate"}; case 2 -> new String[] {"weapon_rack", "minecraft:smithing_table", "jaw_rack", "minecraft:anvil"}; case 3 -> new String[] {"alchemy_set", "mushroom_bed", "tall_urn", "minecraft:brewing_stand"}; case 4 -> new String[] {"book_pile", "swarm_idol", "minecraft:lectern", "bone_candelabra"}; default -> new String[] {"old_crate", "minecraft:barrel", "weapon_rack", "minecraft:composter"}; };
		for (int i = 0; i < 4; i++) in(dir, cx, cz, -w + 1, 2, -l + 1 + i * 2, a[i].startsWith("minecraft:barrel") || a[i].startsWith("minecraft:composter") || a[i].contains("table") || a[i].contains("stand") ? a[i] : a[i] + "[facing=east]");
		in(dir, cx, cz, w - 1, 2, 2, "minecraft:purple_bed[facing=north,part=foot]"); in(dir, cx, cz, w - 1, 2, 1, "minecraft:purple_bed[facing=north,part=head]"); in(dir, cx, cz, w - 1, 2, l - 1, "minecraft:bookshelf"); in(dir, cx, cz, w - 1, 3, l - 1, "minecraft:potted_fern");
	}

	// ------------------------------------------------------------------ four more villages: the cats' town, the oasis, the houses on piles, the longhouses in the snow
	/** What a house is made of: base, wall, post, floor, roof family, trim family, pane, cloth colour. */
	private record Stuff(String base, String wall, String post, String floor, String roof, String trim, String pane, String cloth) { }
	private static final String MC = "minecraft:";
	/** Level ground in the middle, a soft slope to the land around; the path runs from the gate round the square to every door. */
	private void ground(String top, String under, String[] road, String[] grown, int size) {
		for (int x = -34; x <= 34; x++) for (int z = -34; z <= 34; z++) {
			double r = Math.hypot(x, z) + 1.6 * soft(x * .15, 2, z * .15); if (r > 34) continue; int slope = r < 27 ? 0 : (int) Math.round((r - 27) * .9);
			for (int y = slope + 1; y <= 20; y++) s(x, y, z, AIR);
			if (slope == 0) { boolean p = trodden(x, z) || Math.hypot(x, z) < size; s(x, 0, z, p ? road[(int) (hash(x, 0, z) * road.length)] : top); for (int y = -1; y >= -9; y--) s(x, y, z, "?" + (y > -4 ? under : MC + "stone")); if (!p && hash(x, 1, z) < .16) s(x, 1, z, grown[(int) (hash(x, 2, z) * grown.length)]); }
			else for (int y = -slope; y >= -10; y--) s(x, y, z, "?" + (y == -slope ? top : y > -slope - 3 ? under : MC + "stone"));
		}
	}
	/** A house of one or two floors. roof: 0 steep gable, 1 flat with a parapet and an awning, 2 thatch, 3 down to the ground. */
	private void home(int cx, int cz, int dir, int w, int l, int floors, int roof, Stuff q, String[] things) {
		int top = 1 + 4 * floors;
		for (int u = -w; u <= w; u++) for (int v = -l; v <= l; v++) {
			boolean ex = Math.abs(u) == w, ez = Math.abs(v) == l, post = ex && ez; for (int y = -3; y <= 0; y++) in(dir, cx, cz, u, y, v, roof == 2 ? y == 0 ? q.floor : "?" + MC + "mud" : q.base); in(dir, cx, cz, u, 1, v, ex || ez ? q.base : q.floor);
			for (int y = 2; y <= top; y++) {
				int h = (y - 2) % 4; String b = AIR; boolean deck = h == 3;
				if (ex || ez) { boolean win = (h == 1 || h == 2 && floors > 1) && (ex && mod(v, 3) == 0 && Math.abs(v) < l - 1 || ez && Math.abs(u) == 2 && w > 3 && v < 0 || v == l && y > 5 && Math.abs(u) == 2 && w > 3); b = post ? q.post : deck ? q.post + (ex ? "[axis=z]" : "[axis=x]") : win ? q.pane : q.wall; if (v == l && u == 0 && y <= 3) b = AIR; }
				else if (deck && y < top) b = u == -w + 1 && v == l - 1 ? AIR : q.floor;
				in(dir, cx, cz, u, y, v, b);
			}
		}
		if (floors > 1) for (int y = 2; y <= top - 4; y++) in(dir, cx, cz, -w + 1, y, l - 1, MC + "ladder[facing=east]");
		if (roof == 0 || roof == 3) { int over = roof == 3 ? 3 : 1, at = roof == 3 ? 1 : top;
			for (int i = 0; i <= w + over; i++) for (int v = -l - 1; v <= l + 1; v++) { int u = w + over - i, y = at + i; boolean edge = Math.abs(v) == l + 1;
				for (int k = -1; k <= 1; k += 2) { in(dir, cx, cz, u * k, y, v, u == 0 ? q.roof + "_planks" : stair(edge ? q.trim : q.roof, k > 0 ? "west" : "east")); if (edge && u > 0 && i > 0) in(dir, cx, cz, u * k, y - 1, v, brow(q.trim, k > 0 ? "east" : "west")); }
				if (u == 0) in(dir, cx, cz, 0, y + 1, v, (edge ? q.trim : q.roof) + "_slab");
				if (y < top && roof == 3 && u > w) { if (Math.abs(v) <= l) for (int d = w + 1; d < u; d++) for (int k = -1; k <= 1; k += 2) in(dir, cx, cz, d * k, y, v, q.wall); continue; }
				if (y >= top) for (int d = -u + 1; d < u; d++) if (Math.abs(v) == l) in(dir, cx, cz, d, y, v, d == 0 && y == top + 1 ? q.pane : y == top ? q.post + "[axis=x]" : q.wall); else if (Math.abs(v) < l) in(dir, cx, cz, d, y, v, AIR); } }
		if (roof == 1) { for (int u = -w; u <= w; u++) for (int v = -l; v <= l; v++) { boolean rim = Math.abs(u) == w || Math.abs(v) == l; in(dir, cx, cz, u, top, v, rim ? q.wall : q.floor); if (rim) in(dir, cx, cz, u, top + 1, v, (u + v) % 2 == 0 ? q.wall : q.roof + "_slab"); }
			for (int u = -2; u <= 2; u++) for (int v = l + 1; v <= l + 3; v++) in(dir, cx, cz, u, v == l + 3 ? 4 : 5, v, MC + (mod(u, 2) == 0 ? q.cloth : "white") + "_wool"); for (int k = -2; k <= 2; k += 4) for (int y = 1; y <= 3; y++) in(dir, cx, cz, k, y, l + 3, q.trim + "_fence");
			for (int k = -1; k <= 1; k += 2) for (int v = -l + 1; v < l; v += 3) in(dir, cx, cz, (w + 1) * k, top - 1, v, q.post + "[axis=x]"); }
		if (roof == 2) for (int i = 0; i <= w + 2; i++) for (int u = -w - 1 + i; u <= w + 1 - i; u++) for (int v = -l - 1 + i; v <= l + 1 - i; v++) { boolean rim = Math.abs(u) == w + 1 - i || Math.abs(v) == l + 1 - i; in(dir, cx, cz, u, top + i, v, rim || i >= w ? MC + "hay_block" : i == 0 && Math.abs(u) < w && Math.abs(v) < l ? AIR : AIR); }
		// the door: a step, lamps
		if (roof != 2) in(dir, cx, cz, 0, 1, l + 1, stair(q.trim, "north")); else in(dir, cx, cz, 0, 1, l + 1, stair(q.trim, "north")); for (int y = 2; y <= 3; y++) in(dir, cx, cz, 0, y, l + 1, AIR);
		if (roof == 3) for (int u = -1; u <= 1; u++) for (int y = 1; y <= 3; y++) if (u != 0 || y > 1) in(dir, cx, cz, u, y, l + 1, AIR);
		for (int k = -1; k <= 1; k += 2) { if (roof != 3) in(dir, cx, cz, k, 1, l + 1, q.trim + "_slab"); in(dir, cx, cz, k, 4, l + 1, roof == 1 ? AIR : MC + "lantern[hanging=true]"); if (roof == 1) in(dir, cx, cz, k, 4, l + 1, MC + "lantern[hanging=true]"); if (roof != 1) in(dir, cx, cz, k, 5, l + 1, q.post + "[axis=x]"); }
		// what stands inside
		for (int u = -1; u <= 1; u++) for (int v = -2; v <= 1; v++) in(dir, cx, cz, u, 2, v, MC + (Math.abs(u) == 1 ? q.cloth : "white") + "_carpet");
		in(dir, cx, cz, w - 1, 2, -l + 2, MC + q.cloth + "_bed[facing=north,part=foot]"); in(dir, cx, cz, w - 1, 2, -l + 1, MC + q.cloth + "_bed[facing=north,part=head]");
		for (int i = 0; i < things.length; i++) in(dir, cx, cz, -w + 1, 2, -l + 1 + i, things[i]);
		in(dir, cx, cz, w - 1, 2, l - 1, MC + "bookshelf"); in(dir, cx, cz, w - 1, 3, l - 1, MC + "potted_" + (roof == 1 ? "cactus" : roof == 3 ? "spruce_sapling" : "fern")); in(dir, cx, cz, 0, 4, -l + 1, MC + "wall_torch[facing=south]"); if (floors > 1) { in(dir, cx, cz, 0, 8, -l + 1, MC + "wall_torch[facing=south]"); in(dir, cx, cz, w - 1, 6, -l + 1, MC + "chest"); in(dir, cx, cz, w - 1, 6, -l + 2, MC + "barrel"); in(dir, cx, cz, w - 1, 6, 1, MC + q.cloth + "_bed[facing=north,part=foot]"); in(dir, cx, cz, w - 1, 6, 0, MC + q.cloth + "_bed[facing=north,part=head]"); if (floors > 1) in(dir, cx, cz, w - 1, 6, -l + 1, MC + "crafting_table"); }
	}
	private void gate(String post, String beam, String lamp) { for (int k = -1; k <= 1; k += 2) { for (int y = 0; y <= 5; y++) s(4 * k, y, 26, post); s(4 * k, 7, 26, lamp); } for (int x = -5; x <= 5; x++) s(x, 6, 26, beam + "[axis=x]"); for (int x = -2; x <= 2; x += 2) { s(x, 5, 26, MC + "chain"); s(x, 4, 26, MC + "lantern[hanging=true]"); } }
	private void fence(String post, String rail, String lamp) { for (int i = 0; i < 200; i++) { double a = i * Math.PI / 100; int x = (int) Math.round(Math.cos(a) * 26.2), z = (int) Math.round(Math.sin(a) * 26.2); if (z > 21 && Math.abs(x) < 6) continue; String b = at(x, 1, z); if (b == null || b.equals(AIR) || b.contains("grass") || b.contains("snow") || b.contains("bush") || b.contains("flower") || b.contains("tulip") || b.contains("petals")) { s(x, 1, z, i % 10 == 0 ? post : rail); if (i % 10 == 0) s(x, 2, z, i % 20 == 0 ? lamp : post); } } }
	private void plot(int cx, int cz, String rim, String crop) { for (int x = -3; x <= 3; x++) for (int z = -2; z <= 2; z++) { boolean r = Math.abs(x) == 3 || Math.abs(z) == 2; s(cx + x, 0, cz + z, r ? rim : x == 0 ? MC + "water" : MC + "farmland[moisture=7]"); s(cx + x, 1, cz + z, r || x == 0 ? AIR : crop); } }

	/** Pastel town houses round a climbing tower nobody but a cat could want. */
	private void cattown() {
		ground(TURF, MC + "dirt", new String[] {MC + "calcite", MC + "polished_diorite", MC + "calcite", MC + "smooth_quartz"}, new String[] {MC + "short_grass", MC + "pink_petals[flower_amount=4]", MC + "pink_tulip", MC + "short_grass", MC + "white_tulip", MC + "allium"}, 8);
		String[][] c = {{"pink_terracotta", "magenta"}, {"white_terracotta", "light_blue"}, {"light_blue_terracotta", "yellow"}, {"yellow_terracotta", "orange"}, {"white_terracotta", "pink"}, {"lime_terracotta", "lime"}}; String[] roofs = {"cherry", "dark_oak", "cherry", "mangrove", "cherry", "dark_oak"};
		int[][] H = {{18, 11}, {0, 0}, {-18, 11}, {-19, -9}, {0, -21}, {19, -9}}; int[] D = {1, 0, 3, 3, 0, 1};
		for (int i = 0; i < 6; i++) if (i != 1) home(H[i][0], H[i][1], D[i], 4, i == 4 ? 4 : 5, i % 2 == 0 ? 2 : 1, 0, new Stuff(MC + "polished_diorite", MC + c[i][0], MC + "stripped_cherry_log", MC + "birch_planks", MC + roofs[i], MC + "cherry", MC + "glass_pane", c[i][1]), new String[] {MC + "barrel", MC + "loom", MC + "hay_block", MC + "flower_pot"});
		// the climbing tower: three posts bound with rope, cushions going round and round
		int[][] T = {{0, 0, 17}, {4, -3, 11}, {-4, -2, 9}, {1, 5, 7}}; String[] W = {"pink", "light_blue", "yellow", "lime", "magenta", "orange", "white"};
		for (int[] t : T) { for (int y = 1; y <= t[2]; y++) s(t[0], y, t[1], y % 4 == 0 ? MC + "stripped_birch_wood" : MC + "hay_block"); s(t[0], t[2] + 1, t[1], MC + W[t[2] % 7] + "_carpet"); }
		for (int i = 0; i < 16; i++) { double a = i * Math.PI / 4; int y = 1 + i, x = (int) Math.round(Math.cos(a) * 2), z = (int) Math.round(Math.sin(a) * 2); for (int k = 0; k <= 1; k++) for (int j = 0; j <= 1; j++) { int px = x + (x > 0 ? -k : k), pz = z + (z > 0 ? -j : j); if ((px != 0 || pz != 0) && (at(px, y, pz) == null || AIR.equals(at(px, y, pz)))) s(px, y, pz, MC + W[i % 7] + "_wool"); } }
		for (int[] t : new int[][] {{4, -3, 11}, {-4, -2, 9}, {1, 5, 7}}) for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) if (x != 0 || z != 0) { s(t[0] + x, t[2], t[1] + z, MC + "birch_slab[type=top]"); s(t[0] + x, t[2] + 1, t[1] + z, MC + W[(t[2] + 2) % 7] + "_carpet"); if (AIR.equals(at(t[0] + x, t[2] - 1, t[1] + z)) && x * z != 0) { s(t[0] + x, t[2] - 1, t[1] + z, MC + "chain"); s(t[0] + x, t[2] - 2, t[1] + z, MC + "lantern[hanging=true]"); } }
		// balls of wool, a fish pond, a bench of cushions
		int[][] B = {{9, 6, 1}, {-9, 5, 3}, {-8, -9, 5}, {9, -10, 0}}; for (int[] b : B) for (int x = -1; x <= 1; x++) for (int y = -1; y <= 1; y++) for (int z = -1; z <= 1; z++) if (Math.abs(x) + Math.abs(y) + Math.abs(z) < 3) s(b[0] + x, 2 + y, b[1] + z, MC + W[(x + y + z & 1) == 0 ? b[2] : 6] + "_wool");
		for (int x = -4; x <= 4; x++) for (int z = -3; z <= 3; z++) { double r = Math.hypot(x / 4.4, z / 3.4); if (r <= 1) { s(-9 + x, 0, 19 + z, r > .78 ? MC + "polished_diorite" : MC + "water"); s(-9 + x, 1, 19 + z, r <= .7 && hash(x, 7, z) < .14 ? MC + "lily_pad" : AIR); if (r <= .78) { s(-9 + x, -1, 19 + z, MC + "water"); s(-9 + x, -2, 19 + z, MC + "sand"); } } }
		tree(10, 20, "cherry"); tree(-22, 1, "cherry"); tree(22, 1, "cherry"); fence(MC + "stripped_cherry_log", MC + "cherry_fence", MC + "lantern"); gate(MC + "stripped_cherry_log", MC + "cherry_log", MC + "pearlescent_froglight");
	}
	private void tree(int cx, int cz, String k) { for (int y = 1; y <= 6; y++) s(cx, y, cz, MC + k + "_log"); for (int x = -4; x <= 4; x++) for (int y = 5; y <= 9; y++) for (int z = -4; z <= 4; z++) { double r = Math.hypot(Math.hypot(x, z), (y - 6.4) * 1.5); if (r < 3.9 + soft(x * .7, y, z * .7) * .8 && AIR.equals(at(cx + x, y, cz + z))) s(cx + x, y, cz + z, MC + k + "_leaves[persistent=true]"); } }

	/** Mud and sandstone round deep water, striped cloth over every door, palms. */
	private void oasis() {
		ground(MC + "sand", MC + "sandstone", new String[] {MC + "smooth_sandstone", MC + "cut_sandstone", MC + "smooth_sandstone", MC + "sand"}, new String[] {MC + "dead_bush", MC + "short_grass", MC + "dead_bush"}, 9);
		String[] wall = {MC + "smooth_sandstone", MC + "mud_bricks", MC + "sandstone", MC + "packed_mud", MC + "smooth_sandstone", MC + "mud_bricks"}, cloth = {"red", "", "blue", "orange", "cyan", "purple"};
		int[][] H = {{18, 11}, {0, 0}, {-18, 11}, {-19, -9}, {0, -21}, {19, -9}}; int[] D = {1, 0, 3, 3, 0, 1}, F = {1, 0, 2, 1, 2, 2};
		for (int i = 0; i < 6; i++) if (i != 1) home(H[i][0], H[i][1], D[i], i == 4 ? 5 : 4, 4, F[i], 1, new Stuff(MC + "cut_sandstone", wall[i], MC + "stripped_jungle_log", MC + "acacia_planks", i % 2 == 0 ? MC + "smooth_sandstone" : MC + "mud_brick", MC + "acacia", MC + "orange_stained_glass_pane", cloth[i]), new String[] {MC + "decorated_pot", MC + "barrel", MC + "cartography_table", MC + "decorated_pot"});
		for (int x = -8; x <= 8; x++) for (int z = -8; z <= 8; z++) { double r = Math.hypot(x, z) + 1.4 * soft(x * .3, 1, z * .3); if (r > 7.6) continue; boolean rim = r > 6.3; s(x, 1, z, rim && hash(x, 4, z) < .5 ? MC + "short_grass" : !rim && hash(x, 4, z) < .10 ? MC + "lily_pad" : AIR); s(x, 0, z, rim ? TURF : MC + "water"); for (int y = -1; y >= -3; y--) s(x, y, z, !rim && r < 7.2 + y ? MC + "water" : MC + "sand"); if (!rim && r < 4) s(x, -4, z, hash(x, 9, z) < .2 ? MC + "sea_lantern" : MC + "sand"); }
		palm(8, 1, 9, 1, 0); datePalm(-8, 3, 11, -1, 0); datePalm(-3, -8, 10, 0, -1); datePalm(11, 19, 9, 1, 0); datePalm(-10, 20, 12, 0, 1); datePalm(23, 2, 8, 1, 0);
		// the market: three stalls
		stall(9, -14, "red"); stall(-9, -14, "blue"); stall(8, 17, "orange"); plot(-23, 1, MC + "cut_sandstone", MC + "wheat[age=7]");
		fence(MC + "sandstone_wall", MC + "sandstone_wall", MC + "lantern"); gate(MC + "cut_sandstone", MC + "stripped_jungle_log", MC + "ochre_froglight");
	}
	private void datePalm(int cx, int cz, int h, int dx, int dz) { int x = cx, z = cz; for (int y = 1; y <= h; y++) { if (y == h / 2 || y == h - 1) { s(x, y, z, MC + "jungle_wood"); x += dx; z += dz; } s(x, y, z, MC + "jungle_wood"); } String lf = MC + "jungle_leaves[persistent=true]"; s(x, h + 1, z, lf); for (int k = 0; k < 8; k++) { double a = k * Math.PI / 4; for (int i = 1; i <= 4; i++) { int px = x + (int) Math.round(Math.cos(a) * i), pz = z + (int) Math.round(Math.sin(a) * i), y = h + 1 - (i > 3 ? 2 : i > 2 ? 1 : 0); if (AIR.equals(at(px, y, pz))) s(px, y, pz, lf); if (i == 3 && AIR.equals(at(px, y + 1, pz))) s(px, y + 1, pz, lf); } } }
	private void stall(int cx, int cz, String c) { for (int x = -2; x <= 2; x++) for (int z = -1; z <= 1; z++) { boolean p = Math.abs(x) == 2 && Math.abs(z) == 1; for (int y = 1; y <= 3; y++) s(cx + x, y, cz + z, p ? MC + "acacia_fence" : AIR); s(cx + x, 4, cz + z, MC + (mod(x, 2) == 0 ? c : "white") + "_wool"); } for (int x = -1; x <= 1; x++) s(cx + x, 1, cz, x == 0 ? MC + "barrel" : x < 0 ? MC + "melon" : MC + "decorated_pot"); s(cx, 3, cz, MC + "lantern[hanging=true]"); }

	/** Round decks on piles over the swamp, bridges between them, thatch, fires in iron baskets. */
	private void piles() {
		int[][] H = {{18, 10}, {-18, 10}, {-19, -9}, {0, -21}, {19, -9}}; int[] D = {1, 3, 3, 0, 1}; String plank = MC + "mangrove_planks", post = MC + "mangrove_log", rail = MC + "mangrove_fence";
		deck(0, 0, 9, plank, post); for (int[] h : H) deck(h[0], h[1], 7, plank, post); deck(-7, 19, 4, plank, post); deck(9, 20, 4, plank, post);
		for (int[] h : H) bridge(0, 0, h[0], h[1], plank, post, rail); bridge(0, 0, 0, 29, plank, post, rail); bridge(0, 18, -7, 19, plank, post, rail); bridge(0, 19, 9, 20, plank, post, rail); bridge(18, 10, 19, -9, plank, post, rail); bridge(-18, 10, -19, -9, plank, post, rail);
		for (int i = 0; i < 5; i++) for (int k = -1; k <= 1; k++) { s(k, -i, 30 + i - (i > 3 ? 1 : 0), i == 4 ? "?" + plank : MC + "mangrove_stairs[facing=north]"); for (int y = 1; y <= 4; y++) s(k, y - i, 30 + i - (i > 3 ? 1 : 0), AIR); }
		String[] cloth = {"green", "brown", "cyan", "lime", "purple"}; for (int i = 0; i < 5; i++) home(H[i][0], H[i][1], D[i], 3, 3, 1, 2, new Stuff(plank, i % 2 == 0 ? MC + "stripped_mangrove_wood" : MC + "bamboo_mosaic", post, MC + "bamboo_planks", MC + "bamboo", MC + "mangrove", MC + "green_stained_glass_pane", cloth[i]), new String[] {MC + "barrel", MC + "cauldron", MC + "composter"});
		// the common fire under a roof on eight legs
		for (int k = 0; k < 8; k++) { double a = k * Math.PI / 4 + Math.PI / 8; int x = (int) Math.round(Math.cos(a) * 5), z = (int) Math.round(Math.sin(a) * 5); for (int y = 1; y <= 4; y++) s(x, y, z, post); }
		for (int i = 0; i <= 6; i++) for (int x = -7; x <= 7; x++) for (int z = -7; z <= 7; z++) { double r = Math.hypot(x, z); if (r <= 6.6 - i && r > 5.2 - i && r > 1.6) s(x, 5 + i, z, MC + "hay_block"); }
		s(0, 0, 0, MC + "mud_bricks"); s(0, 1, 0, MC + "campfire[lit=true]"); for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) { s(d[0], 0, d[1], MC + "mud_bricks"); s(d[0] * 3, 1, d[1] * 3, stair(MC + "mangrove", d[0] > 0 ? "east" : d[0] < 0 ? "west" : d[1] > 0 ? "south" : "north")); }
		// nets, a garden on a raft, barrels of catch
		for (int[] b : new int[][] {{-8, 20}, {-6, 17}, {10, 21}, {8, 18}}) { s(b[0], 1, b[1], MC + "barrel"); s(b[0], 2, b[1], MC + "lantern"); } for (int x = -2; x <= 2; x++) { s(9 + x, 1, 23, rail); if (x % 2 == 0) s(9 + x, 2, 23, MC + "cobweb"); }
	}
	private void deck(int cx, int cz, int r, String plank, String post) { for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) { double d = Math.hypot(x, z); if (d > r + .3) continue; for (int y = 1; y <= 13; y++) if (at(cx + x, y, cz + z) == null) s(cx + x, y, cz + z, AIR); boolean rim = d > r - .8; s(cx + x, 0, cz + z, rim ? MC + "stripped_mangrove_log[axis=" + (Math.abs(x) > Math.abs(z) ? "z" : "x") + "]" : plank); if (rim && mod(x * 3 + z * 5, 7) == 0) for (int y = -1; y >= -10; y--) s(cx + x, y, cz + z, "?" + post); if (rim) s(cx + x, 1, cz + z, mod(x + z * 3, 9) == 0 ? post : MC + "mangrove_fence"); if (rim && mod(x + z * 3, 9) == 0) s(cx + x, 2, cz + z, MC + "lantern"); } }
	/** A bridge takes the railings out of its way. */
	private void bridge(int xa, int za, int xb, int zb, String plank, String post, String rail) {
		double len = Math.hypot(xb - xa, zb - za), ux = (xb - xa) / len, uz = (zb - za) / len;
		for (int x = Math.min(xa, xb) - 3; x <= Math.max(xa, xb) + 3; x++) for (int z = Math.min(za, zb) - 3; z <= Math.max(za, zb) + 3; z++) {
			double t = (x - xa) * ux + (z - za) * uz, d = Math.abs((x - xa) * uz - (z - za) * ux); if (t < 2 || t > len + .5 || d > 2.2) continue; String was = at(x, 0, z); boolean solid = was != null && !was.equals(AIR);
			if (d <= 1.5) { s(x, 0, z, plank); String up = at(x, 1, z); if (up == null || up.contains("fence") || up.equals(post)) s(x, 1, z, AIR); if (at(x, 2, z) == null || at(x, 2, z).contains("lantern")) s(x, 2, z, AIR); for (int y = 3; y <= 5; y++) if (at(x, y, z) == null) s(x, y, z, AIR); if (d < .6 && mod((int) t, 6) == 0) for (int y = -1; y >= -10; y--) s(x, y, z, "?" + post); }
			else if (!solid) { s(x, 0, z, MC + "stripped_mangrove_log"); s(x, 1, z, rail); for (int y = 2; y <= 5; y++) if (at(x, y, z) == null) s(x, y, z, AIR); }
		}
	}

	/** Longhouses whose roofs touch the snow, a great fire, hot water under the ice. */
	private void longhouses() {
		ground(MC + "snow_block", MC + "dirt", new String[] {MC + "cobblestone", MC + "stone_bricks", MC + "gravel", MC + "packed_ice"}, new String[] {MC + "snow[layers=2]", MC + "snow[layers=1]", MC + "snow[layers=3]"}, 7);
		int[][] H = {{18, 11}, {-18, 11}, {-19, -9}, {0, -21}, {19, -9}}; int[] D = {1, 3, 3, 0, 1}; String[] cloth = {"red", "light_blue", "white", "red", "blue"};
		for (int i = 0; i < 5; i++) home(H[i][0], H[i][1], D[i], 4, i == 3 ? 6 : 5, 1, 3, new Stuff(MC + "cobblestone", MC + "spruce_planks", MC + "stripped_spruce_log", MC + "spruce_planks", i % 2 == 0 ? MC + "dark_oak" : MC + "spruce", MC + "spruce", MC + "light_blue_stained_glass_pane", cloth[i]), new String[] {MC + "smoker", MC + "barrel", MC + "fletching_table", MC + "blast_furnace"});
		// the great fire: a cage of logs, benches round it
		for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) { double r = Math.hypot(x, z); if (r > 2.6) continue; s(x, 0, z, r > 1.8 ? MC + "stone_bricks" : MC + "cobblestone"); if (r < 1.6) s(x, 1, z, MC + "campfire[lit=true,signal_fire=true]"); }
		for (int k = 0; k < 8; k++) { double a = k * Math.PI / 4; for (int y = 1; y <= 7; y++) { double r = 3.2 - y * .42; s((int) Math.round(Math.cos(a) * r), y, (int) Math.round(Math.sin(a) * r), y < 3 ? MC + "spruce_log" : MC + "spruce_fence"); } int x = (int) Math.round(Math.cos(a + .39) * 5.4), z = (int) Math.round(Math.sin(a + .39) * 5.4); s(x, 1, z, stair(MC + "spruce", Math.abs(x) > Math.abs(z) ? x > 0 ? "east" : "west" : z > 0 ? "south" : "north")); }
		// the hot spring
		for (int x = -5; x <= 5; x++) for (int z = -4; z <= 4; z++) { double r = Math.hypot(x / 5.2, z / 4.2); if (r > 1) continue; boolean rim = r > .74; s(-9 + x, 0, 19 + z, rim ? MC + "smooth_basalt" : MC + "water"); s(-9 + x, 1, 19 + z, rim && hash(x, 3, z) < .35 ? MC + "cobblestone_wall" : AIR); if (!rim) { s(-9 + x, -1, 19 + z, MC + "water"); s(-9 + x, -2, 19 + z, hash(x, 8, z) < .3 ? MC + "sea_lantern" : MC + "smooth_basalt"); } }
		// stacks of firewood, a sled road of ice, firs
		for (int[] p : new int[][] {{9, 17}, {-9, -13}, {9, -14}}) for (int x = -2; x <= 2; x++) for (int y = 1; y <= 3 - Math.abs(x) / 2; y++) s(p[0] + x, y, p[1], MC + "spruce_log[axis=z]");
		for (int[] p : new int[][] {{23, 1, 9}, {-23, 1, 10}, {12, 21, 8}, {-12, -21, 9}, {12, -20, 10}}) { for (int y = 1; y <= p[2]; y++) s(p[0], y, p[1], MC + "spruce_log"); for (int y = 3; y <= p[2] + 2; y++) { double w = (p[2] + 2.4 - y) * .42 * (mod(y, 2) == 0 ? 1 : .62); for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) if (Math.hypot(x, z) <= w && AIR.equals(at(p[0] + x, y, p[1] + z))) { s(p[0] + x, y, p[1] + z, MC + "spruce_leaves[persistent=true]"); if (mod(y, 2) == 0 && Math.hypot(x, z) > w - 1 && AIR.equals(at(p[0] + x, y + 1, p[1] + z))) s(p[0] + x, y + 1, p[1] + z, MC + "snow[layers=2]"); } } }
		fence(MC + "spruce_log", MC + "spruce_fence", MC + "lantern"); gate(MC + "stripped_spruce_log", MC + "spruce_log", MC + "verdant_froglight");
	}

	// ------------------------------------------------------------------ the Fortress of the ant queen: a town of clay with beams in its walls, a hall of a hundred columns under the court
	private static final String[] CLAY = {"formic_bricks", "minecraft:mud_bricks", "cracked_formic_bricks", "minecraft:packed_mud"}, MUD = {"minecraft:packed_mud", "minecraft:mud_bricks", "minecraft:packed_mud", "formic_bricks"};
	private static final String BEAM = "minecraft:stripped_dark_oak_log";
	/** A buttress of clay that ends in a rounded point, with beams sticking out of it. */
	private void cone(int cx, int cz, int h, double w, int dx, int dz) {
		for (int y = -6; y <= h; y++) { double q = Math.max(0, y / (double) h), r = w * (q > .8 ? Math.sqrt(Math.max(0, 1 - Math.pow((q - .8) / .2, 2))) * .8 : 1.12 - .4 * q); int R = (int) Math.ceil(r); for (int x = -R; x <= R; x++) for (int z = -R; z <= R; z++) if (Math.hypot(x, z) <= r + .2) s(cx + x, y, cz + z, stone(MUD, cx + x, y, cz + z)); }
		for (int y = 5; y < h * .8; y += 4) { int r = (int) Math.round(w * (1.12 - .4 * y / h)) + 1; if (dx != 0) s(cx + dx * r, y, cz, BEAM + "[axis=x]"); if (dz != 0) s(cx, y, cz + dz * r, BEAM + "[axis=z]"); }
		s(cx, h + 1, cz, "minecraft:mud_brick_wall");
	}
	private void fortress() {
		int W = 34, N = -36, S = 36, T = 11;
		for (int x = -W - 1; x <= W + 1; x++) for (int z = N - 1; z <= S + 1; z++) {
			int e = Math.max(Math.abs(x) - W, z > 0 ? z - S : N - z); if (e > 1) continue; // e: 1 outside skin at the foot, 0 the wall, below: the court
			for (int y = -6; y < 0; y++) s(x, y, z, "formic_rock"); for (int y = 1; y <= 30; y++) if (e <= 0) s(x, y, z, AIR);
			if (e == 1) { for (int y = 0; y <= 3; y++) s(x, y, z, stone(CLAY, x, y, z)); continue; }
			s(x, 0, z, e >= -3 ? "minecraft:packed_mud" : mod(x, 6) == 0 || mod(z, 6) == 0 ? "polished_formic" : mod(x / 6 + z / 6, 2) == 0 ? "formic_tiles" : "minecraft:mud_bricks");
			if (e >= -3) { for (int y = 1; y <= T; y++) { boolean arch = e < 0 && y <= 6 && e > -3; s(x, y, z, e == 0 ? y == T - 1 ? "polished_formic" : stone(CLAY, x, y, z) : e == -3 ? (mod(Math.abs(x) > W - 4 ? z : x, 7) == 0 ? "formic_pillar" : y <= (mod(Math.abs(x) > W - 4 ? z : x, 7) == 1 || mod(Math.abs(x) > W - 4 ? z : x, 7) == 6 ? 4 : 5) ? AIR : y == 6 ? "chiseled_formic" : y < 9 ? stone(CLAY, x, y, z) : AIR) : arch ? AIR : y == 7 ? "minecraft:stripped_dark_oak_wood" : y == 8 ? "formic_tiles" : AIR); }
				if (e == 0) { int t = Math.abs(x) >= W ? z : x; if (mod(t, 4) < 2) s(x, T + 1, z, "minecraft:mud_bricks"); if (mod(t, 4) == 0) s(x, T + 2, z, "minecraft:mud_brick_slab"); } if (e == -3 && AIR.equals(at(x, 9, z))) s(x, 9, z, "minecraft:mud_brick_wall"); }
		}
		for (int z = -30; z <= 30; z += 10) { cone(W + 1, z, 17, 2, 1, 0); cone(-W - 1, z, 17, 2, -1, 0); } for (int x = -24; x <= 24; x += 12) { cone(x, N - 1, 17, 2, 0, -1); if (Math.abs(x) > 10) cone(x, S + 1, 17, 2, 0, 1); }
		for (int a = -1; a <= 1; a += 2) for (int b = 0; b < 2; b++) { int cx = W * a, cz = b == 0 ? N : S; for (int y = -6; y <= 20; y++) for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) { double r = Math.hypot(x, z), w = 5 - Math.max(0, y) * .07; if (r > w) continue; s(cx + x, y, cz + z, y == 20 || y == 12 ? "polished_formic" : y > 14 && y < 18 && (x == 0 || z == 0) && r > 2 ? AIR : stone(CLAY, cx + x, y, cz + z)); } for (int i = 0; i < 6; i++) { double a2 = i * Math.PI / 3; s(cx + (int) Math.round(3.4 * Math.cos(a2)), 21, cz + (int) Math.round(3.4 * Math.sin(a2)), "minecraft:mud_brick_wall"); } s(cx, 21, cz, "formic_lamp"); }
		// up to the walk on the walls
		for (int k = -1; k <= 1; k += 2) for (int i = 0; i < 8; i++) for (int w = 0; w < 2; w++) { int x = (W - 4 - w) * k, z = 8 + i; for (int y = 1; y <= i; y++) s(x, y, z, "minecraft:mud_bricks"); s(x, 1 + i, z, stair("minecraft:mud_brick", "south")); if (i == 7) for (int y = 9; y < 12; y++) { s((W - 3) * k, y, z, AIR); s((W - 3) * k, y, z + 1, AIR); s(x, 8, z + 1, "minecraft:mud_bricks"); } }
		// the gate
		for (int x = -9; x <= 9; x++) for (int z = S - 4; z <= S + 4; z++) { int a = Math.abs(x); int top = 17 - Math.max(0, a - 5) * 2; for (int y = -6; y <= top; y++) { double ar = 5 + ogive(a, 3.6, 5); boolean way = a <= 3 && y >= 1 && y <= ar; s(x, y, z, way ? AIR : y == 0 ? a <= 3 ? "formic_tiles" : "formic_bricks" : z == S + 4 && y > 10 && y < 14 && a < 4 ? mod(x + y, 2) == 0 ? "honey_lamp" : "chiseled_honey" : a == 4 && y < 10 ? "polished_formic" : stone(CLAY, x, y, z)); } if (z == S + 4 && a > 4 && mod(a, 2) == 1) for (int y = 5; y < 13; y += 4) s(x, y, S + 5, BEAM + "[axis=z]"); }
		cone(-7, S + 2, 23, 2.4, 0, 1); cone(7, S + 2, 23, 2.4, 0, 1); for (int z = S + 5; z <= S + 14; z++) for (int x = -3; x <= 3; x++) { s(x, 0, z, Math.abs(x) == 3 ? "polished_formic" : "formic_tiles"); s(x, -1, z, "formic_rock"); s(x, -2, z, "formic_rock"); for (int y = 1; y < 6; y++) s(x, y, z, AIR); }
		// granaries on feet, like fat jars, with ladders to their hatches
		int[][] G = {{20, 22}, {-20, 22}, {22, -2}, {-22, -2}, {24, -22}, {-24, -22}}; for (int i = 0; i < 6; i++) { int cx = G[i][0], cz = G[i][1]; double R = 4.6; for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) { double r = Math.hypot(x, z); if (Math.abs(x) == 2 && Math.abs(z) == 2) for (int y = 1; y < 3; y++) s(cx + x, y, cz + z, "formic_pillar"); for (int y = 3; y <= 15; y++) { double q = (y - 3) / 7., w = q < 1 ? R * (.82 + .3 * Math.sin(q * 2.6)) : (R + 1.1) * (1 - (y - 10) / 5.6); if (r > w) continue; boolean skin = r > w - 1.3 || y == 3 || y > 10 && r > (R + 1.1) * (1 - (y - 9) / 5.6); s(cx + x, y, cz + z, !skin ? y < 6 ? hash(cx + x, y, cz + z) < .7 ? "ant_store" : "minecraft:hay_block" : AIR : y > 10 ? mod(y, 2) == 0 ? "minecraft:hay_block" : "minecraft:stripped_dark_oak_wood" : y == 7 ? "chiseled_formic" : stone(MUD, cx + x, y, cz + z)); } } s(cx, 16, cz, "minecraft:mud_brick_wall"); int f = cx > 0 ? -1 : 1; for (int y = 1; y <= 6; y++) s(cx + f * 5, y, cz, y < 6 ? "minecraft:ladder[facing=" + (f < 0 ? "west" : "east") + "]" : AIR); for (int y = 6; y <= 7; y++) for (int q = 2; q <= 5; q++) s(cx + f * q, y, cz, AIR); for (int y = 1; y <= 5; y++) s(cx + f * 4, y, cz, "minecraft:mud_bricks"); }
		// the keep: three towers in front, four floors, a terrace
		for (int x = -17; x <= 17; x++) for (int z = -34; z <= -10; z++) { int a = Math.abs(x); boolean wall = a == 17 || z == -34 || z == -10; for (int y = 1; y <= 23; y++) { int h = mod(y - 1, 7); int t = a == 17 ? mod(z, 6) : mod(x, 6); String b = y == 22 ? "formic_tiles" : wall ? h == 6 ? "polished_formic" : h >= 2 && h <= 4 && t == 3 ? h == 4 ? "chiseled_formic" : "honey_lamp".equals("") ? "" : "minecraft:orange_stained_glass_pane" : stone(CLAY, x, y, z) : h == 6 ? mod(z, 4) == 0 ? BEAM + "[axis=x]" : "formic_tiles" : AIR; if (y == 23) b = wall ? mod(x + z, 2) == 0 ? "minecraft:mud_brick_wall" : "minecraft:mud_bricks" : AIR; s(x, y, z, b); } if (z == -22 && (a == 7 || a == 11)) for (int f = 0; f < 3; f++) column(x, z, 1 + 7 * f, 6 + 7 * f, "formic_pillar", "chiseled_formic", "formic_brick"); }
		for (int i = -1; i <= 1; i++) { int cx = i * 10; for (int y = -6; y <= (i == 0 ? 33 : 28); y++) for (int x = -4; x <= 4; x++) for (int z = 0; z <= 3; z++) { double w = 4 - Math.max(0, y) * .06; if (Math.abs(x) > w || z > 3 - y * .04) continue; boolean way = i == 0 && Math.abs(x) <= 1 && y >= 1 && y <= 4; s(cx + x, y, -10 + z, way ? AIR : stone(MUD, cx + x, y, z)); } int h = i == 0 ? 33 : 28; for (int k = 0; k < 6; k++) for (int x = -2; x <= 2; x++) for (int z = 0; z <= 2; z++) if (Math.abs(x) <= 2 - k * .5 && z <= 2 - k * .3) s(cx + x, h + k, -10 + z, stone(MUD, x, k, z)); for (int y = 6; y < h; y += 4) for (int x = -2; x <= 2; x += 2) s(cx + x, y, y < 25 ? -6 : -7, BEAM + "[axis=z]"); s(cx, h + 6, -9, "formic_lamp"); }
		box(-1, 1, -10, 1, 4, -10, AIR); for (int k = -1; k <= 1; k += 2) { spiral(13 * k, -30, -17, 22, 2.4, CLAY, "polished_formic", "formic_pillar", "formic_lamp"); for (int f = -17; f <= 15; f += 8) { } }
		for (int k = -1; k <= 1; k += 2) for (int f : new int[] {1, 8, 15, 22}) { int c = mod(f - 1 + 17, 8); double an = (c + .5) * Math.PI / 4; for (double r = 2; r <= 5; r += .4) for (int y = f; y <= f + 2; y++) for (int w = 0; w < 2; w++) { int x = 13 * k + (int) Math.round(Math.cos(an) * r) + 0, z = -30 + (int) Math.round(Math.sin(an) * r); if (r > 2.5 && z > -34 && Math.abs(x) < 17) { s(x, y, z, AIR); if (at(x, f - 1, z) == null || AIR.equals(at(x, f - 1, z))) s(x, f - 1, z, "polished_formic"); } } }
		// under the court: the throne hall
		int F = -17; for (int x = -21; x <= 21; x++) for (int z = -24; z <= 24; z++) { int a = Math.abs(x); double r = Math.hypot(x, z * .92); if (r > 21.4) continue; boolean edge = r > 20; for (int y = F - 2; y <= -4; y++) { double roof = -5 - Math.max(0, r - 9) * .16; s(x, y, z, y < F ? y == F - 1 && !edge ? Math.abs(r - 8) < .6 || Math.abs(r - 15) < .6 ? "polished_honey" : r < 2.5 ? "honey_lamp" : mod(x + z, 2) == 0 ? "formic_tiles" : "polished_formic" : "formic_rock" : edge ? y == F + 7 ? "chiseled_honey" : stone(CLAY, x, y, z) : y > roof ? mod(z, 4) == 0 ? BEAM + "[axis=x]" : "formic_bricks" : AIR); } }
		for (int i = 0; i < 20; i++) { boolean in = i < 8; double an = in ? i * Math.PI / 4 + Math.PI / 8 : (i - 8) * Math.PI / 6 + Math.PI / 12, r = in ? 10.6 : 17; int x = (int) Math.round(Math.cos(an) * r), z = (int) Math.round(Math.sin(an) * r / .92); column(x, z, F, -7, "formic_pillar", "chiseled_honey", "formic_brick"); s(x, F + 4, z, "honey_lamp"); }
		for (int x = -4; x <= 4; x++) for (int z = -17; z <= -12; z++) s(x, F, z, z == -12 ? "honey_brick_stairs[facing=north]" : Math.abs(x) == 4 ? "honey_brick_stairs[facing=" + (x < 0 ? "east" : "west") + "]" : "polished_honey"); s(0, F + 1, -15, "altar[boss=9]");
		for (int x = -5; x <= 5; x++) for (int y = F; y <= F + 8; y++) { double q = Math.pow(x / 5.4, 2) + Math.pow((y - F) / 8.6, 2); if (q < 1) s(x, y, -20, q > .7 ? "chiseled_honey" : q > .45 ? "honeycomb_wall" : mod(x + y, 3) == 0 ? "honey_lamp" : "amber_fossil"); }
		for (int k = -1; k <= 1; k += 2) { for (int z = -30; z <= -16; z++) for (int q = -2; q <= 2; q++) for (int y = F - 1; y <= F + 4; y++) { int x = (13 + 0) * k + q; if (Math.hypot(x - 13 * k, z + 30) < 2.9 || Math.hypot(x, z * .92) < 19.6) continue; boolean in = Math.abs(q) < 2 && y >= F && y < F + 4; s(x, y, z, in ? AIR : y == F - 1 ? "polished_formic" : Math.abs(q) == 2 && y == F + 2 && mod(z, 5) == 0 ? "formic_lamp" : stone(CLAY, x, y, z)); } }
		// an open well over the throne: light falls from the court into the hall
		for (int x = -6; x <= 6; x++) for (int z = -5; z <= 7; z++) { double r = Math.hypot(x, z - 1); if (r > 5.4) continue; for (int y = -8; y <= 0; y++) s(x, y, z, r > 4.3 ? y == 0 ? "chiseled_formic" : "formic_bricks" : AIR); if (r > 4.3) s(x, 1, z, "minecraft:mud_brick_wall"); }
		for (int i = 0; i < 3; i++) { double an = i * 2.1 + .4; int x = (int) Math.round(Math.cos(an) * 2.6), z = 1 + (int) Math.round(Math.sin(an) * 2.6); }
		for (int y = -11; y <= 5; y++) s(0, y, 1, "minecraft:chain"); s(0, 6, 1, BEAM + "[axis=x]"); for (int x = -5; x <= 5; x++) { s(x, 6, 1, BEAM + "[axis=x]"); if (Math.abs(x) == 5) for (int y = 1; y < 6; y++) s(x, y, 1, "formic_pillar"); } s(0, -12, 1, "honey_lamp");
		// awnings in the court
		int[][] A = {{10, 12}, {-10, 12}, {11, 24}, {-11, 24}}; for (int i = 0; i < 4; i++) { String c = i % 2 == 0 ? "amber_silk" : "crimson_silk"; for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) { int X = A[i][0] + x, Z = A[i][1] + z; if (Math.abs(x) == 2 && Math.abs(z) == 2) for (int y = 1; y < 4; y++) s(X, y, Z, "minecraft:dark_oak_fence"); s(X, 4, Z, mod(x, 2) == 0 ? c : "silk_block"); } s(A[i][0], 1, A[i][1] - 1, "old_crate[facing=south]"); s(A[i][0] - 1, 1, A[i][1] - 1, "tall_urn[facing=south]"); s(A[i][0] + 1, 1, A[i][1] - 1, "minecraft:barrel"); s(A[i][0], 3, A[i][1], "minecraft:lantern[hanging=true]"); }
	}

	// ------------------------------------------------------------------ the Theatre of Wings: foyer, four rings of boxes under a painted dome, and a stage where the last act is a fight
	private static final String[] CREAM = {"silk_bricks", "silk_bricks", "silk_bricks", "polished_pollen"}; private static final String GOLD = "polished_honey", ROOF = "noct_brick";
	private void theatre() {
		int CZ0 = 4; for (int x = -25; x <= 25; x++) for (int z = -40; z <= 40; z++) {
			int a = Math.abs(x); boolean stage = z < -13, foyer = z > 24; int w = stage ? 19 : 25; if (a > w) continue; boolean wall = a == w || z == -40 || z == 40 || stage && z == -14 && false; double r = Math.hypot(x, z - CZ0); int H = stage ? 34 : 24;
			for (int y = -6; y < 0; y++) s(x, y, z, "silkstone_bricks");
			int t = a == w ? mod(z, 6) : mod(x, 6), d = Math.abs(t - 3); // 3: a pilaster
			for (int y = 0; y <= H; y++) {
				String b; if (y == 0) b = mod(x, 4) == 0 || mod(z, 4) == 0 ? "polished_pollen" : mod(x / 4 + z / 4, 2) == 0 ? "silkstone_tiles" : "pollen_tiles";
				else if (wall) { int q = mod(y - 1, 12); b = y == H || y == 12 ? GOLD : y == H - 1 ? "chiseled_pollen" : d == 3 ? y == 1 || y == 11 ? "chiseled_pollen" : "pollen_pillar" : !stage && d <= 1 && q >= 2 && q <= (d == 0 ? 8 : 7) ? q == 5 ? GOLD : d == 0 && q == 8 ? "minecraft:pink_stained_glass" : "minecraft:white_stained_glass" : d == 2 && q == 1 ? "polished_pollen" : stone(CREAM, x, y, z); }
				else b = y == H ? "silk_planks" : AIR; s(x, y, z, b); }
			// mansard
			int in = Math.min(w - a, Math.min(z + 40, 40 - z)); if (stage) in = Math.min(w - a, z + 40); else if (a > 19) in = Math.min(in, z + 13); int h = Math.min(7, in * 2 + 1); for (int y = H + 1; y <= H + h; y++) s(x, y, z, in > 3 && y < H + h ? AIR : y == H + h && in < 4 && in > 0 ? stair(ROOF, a == w - in ? x > 0 ? "west" : "east" : z > 0 ? "north" : "south") : "noct_tiles");
			if (wall && !stage && d == 0 && in == 0) { for (int y = H + 1; y <= H + 3; y++) s(x, y, z, y == H + 3 ? GOLD : "minecraft:white_stained_glass"); s(x, H + 4, z, "honey_brick_slab"); }
		}
		// rings of corridors round the house, boxes looking down
		for (int x = -24; x <= 24; x++) for (int z = -13; z <= 24; z++) {
			double r = Math.hypot(x, z - CZ0); double an = Math.atan2(z - CZ0, x); int seg = mod((int) Math.round(an * 18 / 3.6), 1000); double al = Math.abs(Math.IEEEremainder(an - Math.PI / 2, Math.PI / 11)) * 18; // al: 0 middle of a box, 2.5 at its side
			for (int y = 1; y <= 23; y++) { int h = mod(y, 6), f = y / 6; String b;
				if (r > 19.2) b = h == 0 ? "polished_pollen" : AIR;
				else if (r > 17.9) b = h == 0 ? "polished_pollen" : al < .8 && h <= 3 && !(z < -8) ? AIR : h == 5 ? "chiseled_pollen" : h == 3 && al > 1.6 && al < 2.3 ? "pollen_lamp" : "silk_bricks";
				else if (r > 13.6 && f > 0 && z > -9) b = r > 17.9 - 0 ? AIR : h == 0 ? r < 14.6 ? GOLD : "crimson_silk" : r < 14.6 ? al > 2.1 ? h == 5 ? GOLD : "pollen_pillar" : h == 1 ? "honey_brick_wall" : h == 5 ? "chiseled_honey" : AIR : al > 2.2 && r < 17.9 ? h == 5 || h == 4 ? "crimson_silk" : "gloamwood_planks" : AIR;
				else b = AIR; s(x, y, z, b); }
			if (r <= 17.9 && z > -13) s(x, 0, z, Math.abs(x) <= 1 ? "crimson_silk" : r > 16.6 ? GOLD : "gloamwood_planks");
			// the dome
			if (r <= 19.4) for (int y = 24; y <= 46; y++) { double dome = r > 17.6 ? 27 : 27 + 17 * Math.sqrt(Math.max(0, 1 - Math.pow(r / 17.6, 2))); double inner = r > 16.4 ? 0 : 26 + 15.6 * Math.sqrt(Math.max(0, 1 - Math.pow(r / 16.4, 2))); if (y > dome) { if (y > 31) s(x, y, z, r > 18 ? at(x, y, z) : null); continue; } boolean rib = Math.abs(Math.sin(an * 5.5)) * r < .8; s(x, y, z, y < inner ? AIR : y >= dome - 1 ? rib ? GOLD : "noct_tiles" : rib ? GOLD : hash(x, y, z) < .05 ? "lunar_lamp" : y < 30 ? "minecraft:blue_terracotta" : "polished_noct"); }
		}
		for (int y = 44; y <= 50; y++) for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) { double r = Math.hypot(x, z); if (r < (y == 44 || y == 48 ? 2.6 : y < 48 ? 2.3 : 1.5 - (y - 49) * .6)) s(x, y, CZ0 + z, y == 44 || y >= 48 ? GOLD : r > 1.4 ? "honey_lamp" : GOLD); }
		// the great chandelier
		for (int y = 25; y <= 41; y++) if (AIR.equals(at(0, y, CZ0))) s(0, y, CZ0, "minecraft:chain"); for (int k = 0; k < 3; k++) { double R = 5 - k * 1.6; int y = 21 + k * 2; for (int x = -6; x <= 6; x++) for (int z = -6; z <= 6; z++) { double r = Math.hypot(x, z); if (Math.abs(r - R) < .55) { s(x, y, CZ0 + z, "honey_brick_slab"); if (mod(x + z, 2) == 0) s(x, y + 1, CZ0 + z, "minecraft:candle[candles=4,lit=true]"); else s(x, y - 1, CZ0 + z, "prism_crystal".equals("") ? "" : "minecraft:lantern[hanging=true]"); } else if (r < R && (x == 0 || z == 0)) s(x, y, CZ0 + z, "honey_brick_slab"); } } s(0, 20, CZ0, "honey_lamp");
		// stalls: rows of seats with an aisle in the middle
		for (int z = 0; z <= 16; z += 2) for (int x = 3; x <= 13; x++) if (Math.hypot(x, z - CZ0) < 12.6 && x != 8) m(x, 1, z, "bloodwood_stairs[facing=south]");
		// proscenium, curtain, stage
		for (int x = -19; x <= 19; x++) for (int z = -39; z <= -9; z++) { int a = Math.abs(x); boolean apron = z > -14; if (apron && (a > 12 || Math.hypot(x, (z + 14) * 2.4) > 12.4)) continue; if (!apron && a == 19) continue; for (int y = 1; y <= 2; y++) s(x, y, z, "gloamwood_planks"); s(x, 3, z, mod(x, 5) == 0 && !apron ? "gloamwood_planks" : apron && Math.hypot(x, (z + 14) * 2.4) > 11 ? "honey_lamp" : "nightwood_planks"); }
		for (int x = -19; x <= 19; x++) for (int y = 1; y <= 33; y++) for (int z = -14; z <= -13; z++) { int a = Math.abs(x); double ar = 13 + ogive(a, 12.5, 26) * .55; boolean open = a <= 12 && y >= 4 && y <= ar; if (open) { if (y > ar - 3.2 + 1.3 * Math.sin(a * 1.05) && z == -14) s(x, y, z, "crimson_silk"); else s(x, y, z, AIR); continue; } if (y > 3 || a > 12) s(x, y, z, a <= 14 && y <= ar + 2.4 && y > 3 ? mod(x + y, 4) == 0 ? "chiseled_honey" : GOLD : y < 24 ? "silk_bricks" : at(x, y, z) == null || z == -13 && y > 24 ? at(x, y, z) : "silk_bricks"); }
		for (int k = -1; k <= 1; k += 2) { for (int z = -16; z >= -30; z -= 7) for (int y = 4; y <= 26; y++) for (int x = 14; x <= 18; x++) s(x * k, y, z, x < 17 ? "crimson_silk" : AIR); for (int i = 0; i < 4; i++) for (int x = 9; x <= 10; x++) s(x * k, i == 3 ? 3 : 1 + i, -9 + 0 + 2 - i, i == 3 ? "nightwood_planks" : "honey_brick_stairs[facing=north]"); }
		for (int x = -18; x <= 18; x++) for (int y = 4; y <= 30; y++) { double mo = Math.hypot(x - 5, y - 20); s(x, y, -39, mo < 5.5 ? mo < 4.4 ? "lunar_lamp" : "polished_lunar" : y < 9 + 3 * Math.sin(x * .3) ? "gloamwood_planks" : hash(x, y, 1) < .04 ? "lunar_lamp" : "noct_tiles"); } // painted night behind the last act
		for (int x = -4; x <= 4; x++) for (int z = -37; z <= -33; z++) s(x, 4, z, z == -33 ? "honey_brick_stairs[facing=north]" : Math.abs(x) == 4 ? "honey_brick_stairs[facing=" + (x < 0 ? "east" : "west") + "]" : GOLD); s(0, 5, -35, "moon_idol[facing=south]");
		for (int z = -36; z <= -18; z += 6) for (int x = -18; x <= 18; x++) s(x, 28, z, "gloamwood_log[axis=x]"); for (int i = 0; i < 6; i++) { int x = -15 + i * 6, z = -36 + (i % 4) * 6; for (int y = 22 - i % 3 * 2; y < 28; y++) s(x, y, z, "minecraft:chain"); s(x, 21 - i % 3 * 2, z, "lunar_lamp"); }
		// foyer: a stair that parts in two
		for (int z = 25; z <= 39; z++) for (int x = -24; x <= 24; x++) { for (int y = 1; y <= 23; y++) s(x, y, z, y == 12 && (Math.abs(x) > 12 || z < 28) ? "polished_pollen" : AIR); if (Math.abs(x) == 12 && z >= 28) s(x, 13, z, "honey_brick_wall"); if (z == 28 && Math.abs(x) < 12) s(x, 13, z, "honey_brick_wall"); }
		for (int x = -24; x <= 24; x++) for (int y = 1; y <= 23; y++) { int a = Math.abs(x); boolean dr = y <= 4 && a <= 2 || y <= 4 && (a == 20 || a == 21) || y >= 13 && y <= 16 && (a == 20 || a == 21); s(x, y, 25, dr ? AIR : y == 12 ? GOLD : mod(x, 6) == 3 ? "pollen_pillar" : y == 11 || y == 23 ? "chiseled_pollen" : stone(CREAM, x, y, 25)); } box(-2, 1, 21, 2, 4, 25, AIR);
		for (int k = -1; k <= 1; k += 2) for (int i = 0; i < 12; i++) for (int w = 0; w < 4; w++) { int x = (5 + i) * k, z = 35 + w - 0; for (int y = 1; y <= i; y++) s(x, y, z, "silk_bricks"); s(x, 1 + i, z, stair("honey_brick", k > 0 ? "east" : "west")); for (int y = 2 + i; y < 6 + i; y++) s(x, y, z, AIR); if (w == 0) { s(x, 1 + i, z - 1, "honey_brick_wall"); for (int y = 1; y <= i; y++) s(x, y, z - 1, "polished_pollen"); } } for (int z = 35; z <= 38; z++) { m(12, 13, z, AIR); m(17, 12, z, "polished_pollen"); for (int x = 13; x <= 16; x++) m(x, 12, z, at(x, 12, z).contains("stairs") ? at(x, 12, z) : AIR); }
		for (int y = 18; y < 24; y++) s(0, y, 33, "minecraft:chain"); for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) if (Math.abs(Math.hypot(x, z) - 2) < .5) { s(x, 17, 33 + z, "honey_brick_slab"); s(x, 18, 33 + z, "minecraft:candle[candles=3,lit=true]"); } s(0, 17, 33, "honey_lamp");
		// front: six columns, a gable with a moth
		for (int x = -14; x <= 14; x++) for (int z = 41; z <= 46; z++) { int a = Math.abs(x); s(x, 0, z, "polished_pollen"); for (int y = -6; y < 0; y++) s(x, y, z, "silkstone_bricks"); for (int y = 1; y <= 14; y++) s(x, y, z, AIR); s(x, 15, z, GOLD); int g = 16 + (14 - a) / 2; for (int y = 16; y <= g; y++) s(x, y, z, y == g ? stair(ROOF, x == 0 ? "north" : x < 0 ? "east" : "west") : z == 46 ? stone(CREAM, x, y, z) : "silk_bricks"); } for (int i = 0; i < 6; i++) column(-13 + i * 5 + (i > 2 ? 1 : 0), 45, 1, 14, "pollen_pillar", "chiseled_honey", "honey_brick"); for (int x = -3; x <= 3; x++) for (int y = 17; y <= 20; y++) if (Math.abs(x) >= (y - 17) * 0 && Math.abs(x) + Math.abs(y - 18) <= 3) s(x, y, 46, x == 0 ? GOLD : "pollen_lamp");
		box(-2, 1, 40, 2, 5, 40, AIR); for (int k = 0; k < 4; k++) for (int x = -8 - k; x <= 8 + k; x++) { s(x, -k, 47 + k, "pollen_brick_stairs[facing=north]"); for (int y = -k - 1; y >= -6; y--) s(x, y, 47 + k, "silkstone_bricks"); for (int y = 1 - k; y < 6; y++) s(x, y, 47 + k, AIR); }
		for (int k = -1; k <= 1; k += 2) { spiral(21 * k, 20, 1, 19, 2.1, CREAM, GOLD, "pollen_pillar", "pollen_lamp"); for (int f = 1; f <= 19; f += 6) for (int y = f; y <= f + 2; y++) { for (int z = 21; z <= 25; z++) for (int x = 20; x <= 21; x++) if (Math.hypot(x - 21, z - 20) > 2.2) s(x * k, y, z, f == 1 || f == 13 || z < 25 ? AIR : at(x * k, y, z)); for (int x = 16; x <= 19; x++) for (int z = 16; z <= 18; z++) if (Math.hypot(x - 21, z - 20) > 2.2 && Math.hypot(x, z - CZ0) > 19.2) s(x * k, y, z, AIR); } }
	}

	// ------------------------------------------------------------------ the Observatory at the edge of the End: a dome cut open, a telescope as long as a ship, a ring of halls round a clockwork of worlds
	private static final String[] PEARL = {"nacre_bricks", "minecraft:end_stone_bricks", "cracked_nacre_bricks", "nacre_tiles"}; private static final String BRASS = "minecraft:waxed_cut_copper", BRS = "minecraft:waxed_copper_block";
	private void observatory() {
		for (int x = -41; x <= 41; x++) for (int z = -40; z <= 43; z++) {
			double r = Math.hypot(x, z), an = Math.atan2(z, x); boolean pav = false; double pr = 99; int pi = -1; for (int i = 0; i < 4; i++) { double g = Math.PI / 4 + i * Math.PI / 2, q = Math.hypot(x - 31 * Math.cos(g) * .92, z - 31 * Math.sin(g) * .92); if (q < pr) { pr = q; pi = i; } } pav = pr < 8.4;
			boolean porch = Math.abs(x) <= 7 && z > 25 && z <= 36; if (r > 27.4 && !pav && !porch) continue; double bay = Math.abs(Math.IEEEremainder(an, Math.PI / 12)) * 26; // 0 middle of a bay, 3.4 a pilaster
			for (int y = -9; y < 0; y++) { double tap = 27.4 + y * 1.6; if (r < tap || pav && pr < 8.4 + y || porch && y > -4) s(x, y, z, y > -3 ? "polished_nacre" : "nacre_rock"); }
			s(x, 0, z, r < 15 ? Math.abs(r - 13) < .6 || Math.abs(r - 9) < .5 ? BRASS : Math.abs(Math.sin(an * 6)) * r < .7 ? "polished_umbral" : "umbral_tiles" : Math.abs(r - 21.5) < .7 ? BRASS : mod(x, 3) == 0 || mod(z, 3) == 0 ? "polished_nacre" : "nacre_tiles");
			if (r <= 27.4) { // the ring of halls
				boolean out = r > 26.2, in = r > 14.8 && r <= 16.4; for (int y = 1; y <= 12; y++) { String b = AIR;
					if (out) b = bay > 2.6 ? y == 1 || y == 9 ? "chiseled_nacre" : "nacre_pillar" : bay < 1.4 && y > 2 && y < 9 - bay ? y == 5 ? BRASS : y == 8 ? "minecraft:magenta_stained_glass" : "minecraft:light_blue_stained_glass" : y == 10 ? BRASS : stone(PEARL, x, y, z);
					else if (in) b = bay * 16 / 26 < 1.4 && y < 7 && mod((int) Math.round(an / (Math.PI / 12)), 3) == 0 ? AIR : y == 10 ? BRASS : y == 9 ? "chiseled_nacre" : bay > 2.4 ? "minecraft:purpur_pillar" : stone(PEARL, x, y, z);
					if (y == 11 && r > 15) b = r > 26.2 ? "polished_nacre" : "nacre_tiles"; if (y == 12) b = out ? bay > 2.6 ? "chiseled_nacre" : "nacre_brick_wall" : in ? stone(PEARL, x, y, z) : AIR; s(x, y, z, b); }
				// the drum and its dome with a slit to the south
				if (r <= 16.4) { boolean w = r > 14.8; for (int y = 12; y <= 18; y++) s(x, y, z, !w ? AIR : y == 18 ? BRASS : bay * 16 / 26 < 1 && y > 13 && y < 17 ? "minecraft:light_blue_stained_glass" : bay > 2.4 ? "minecraft:purpur_pillar" : stone(PEARL, x, y, z)); for (int y = 19; y <= 36; y++) { double o = Math.hypot(r, y - 18.5), sl = Math.abs(x); boolean slit = sl <= 2.6 && z > -4; if (o > 17) { continue; } boolean rib = Math.abs(Math.sin(an * 6)) * r < .8; s(x, y, z, o < 15.6 ? AIR : slit ? AIR : sl <= 3.8 && z > -4 ? BRASS : rib ? BRASS : hash(x, y, z) < .06 ? "prism_lamp" : "umbral_tiles"); } }
			}
			if (pav && r > 26.2) { boolean out = pr > 7.2; for (int y = 1; y <= 12; y++) { double pa = Math.atan2(z - 28.5 * Math.signum(z) * .7071, x - 28.5 * Math.signum(x) * .7071); s(x, y, z, !out ? y == 12 ? "nacre_tiles" : AIR : y == 12 ? BRASS : y == 1 || y == 11 ? "chiseled_nacre" : Math.abs(Math.sin(pa * 4)) * 7.6 < 1.3 && y > 2 && y < 9 ? y == 8 ? "minecraft:magenta_stained_glass" : "minecraft:light_blue_stained_glass" : stone(PEARL, x, y, z)); } for (int y = 13; y <= 20; y++) { double o = Math.hypot(pr, (y - 12.5) * 1.05); if (o < 7.8 && o > 6.5) s(x, y, z, y == 13 ? BRASS : "umbral_tiles"); } }
		}
		for (int i = 0; i < 4; i++) { double g = Math.PI / 4 + i * Math.PI / 2; int cx = (int) Math.round(28.5 * Math.cos(g)), cz = (int) Math.round(28.5 * Math.sin(g)); s(cx, 20, cz, BRS); s(cx, 21, cz, "minecraft:lightning_rod"); for (double r = 20; r < 30; r += .4) for (int q = -1; q <= 1; q++) for (int y = 1; y <= 5; y++) { int x = (int) Math.round(Math.cos(g) * r - Math.sin(g) * q), z = (int) Math.round(Math.sin(g) * r + Math.cos(g) * q); if (y < 5 || q == 0) s(x, y, z, AIR); } }
		// porch
		for (int x = -7; x <= 7; x++) for (int z = 26; z <= 36; z++) { int a = Math.abs(x); if (Math.hypot(x, z) < 26.2) continue; for (int y = 1; y <= 9; y++) s(x, y, z, a <= 5 && (z > 28 || a <= 2 && y < 6) ? AIR : a >= 6 && z > 28 ? AIR : at(x, y, z)); if (z > 27) s(x, 10, z, BRASS); int gb = 11 + (7 - a) / 2; if (z > 27) for (int y = 11; y <= gb; y++) s(x, y, z, y == gb ? stair("umbral_brick", x == 0 ? "north" : x < 0 ? "east" : "west") : stone(PEARL, x, y, z)); if (a == 0 && z == 36) s(0, 12, 36, "prism_lamp"); } for (int z = 30; z <= 35; z += 5) for (int k = 0; k < 4; k++) column(-6 + k * 4, z, 1, 9, "minecraft:purpur_pillar", "chiseled_nacre", "nacre_brick");
		box(-2, 1, 25, 2, 5, 29, AIR); for (int k = 0; k < 7; k++) for (int x = -5; x <= 5; x++) { s(x, -k / 2, 37 + k, k % 2 == 0 ? "nacre_brick_slab[type=double]".equals("") ? "" : "polished_nacre" : "nacre_brick_stairs[facing=north]"); for (int y = -k / 2 - 1; y > -6; y--) s(x, y, 37 + k, "nacre_bricks"); for (int y = 1 - k / 2; y < 7; y++) s(x, y, 37 + k, AIR); }
		// the clockwork of worlds: three rings of copper round a star
		for (int k = 0; k < 3; k++) for (int i = 0; i < 260; i++) { double t = i * Math.PI / 130, R = 5.2 + k * 2.3, tilt = .35 + k * .5, turn = k * 1.1; double px = Math.cos(t) * R, py = Math.sin(t) * R * Math.sin(tilt), pz = Math.sin(t) * R * Math.cos(tilt); int x = (int) Math.round(px * Math.cos(turn) - pz * Math.sin(turn)), z = (int) Math.round(px * Math.sin(turn) + pz * Math.cos(turn)), y = 13 + (int) Math.round(py); if (y > 4) s(x, y, z, BRS); if (i == 40 + k * 60) for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) for (int c = -1; c <= 1; c++) if (Math.abs(a) + Math.abs(b) + Math.abs(c) <= 2 && y > 5) s(x + a, y + b, z + c, k == 0 ? "crimson_silk" : k == 1 ? "teal_silk" : "violet_silk"); }
		for (int x = -2; x <= 2; x++) for (int y = -2; y <= 2; y++) for (int z = -2; z <= 2; z++) if (x * x + y * y + z * z < 5.5) s(x, 13 + y, z, x * x + y * y + z * z < 2 ? "honey_lamp" : "prism_lamp"); for (int y = 15; y <= 34; y++) if (AIR.equals(at(0, y, 0))) s(0, y, 0, "minecraft:chain");
		// the gallery in the drum and the telescope that leans out of the slit
		for (int x = -15; x <= 15; x++) for (int z = -15; z <= 15; z++) { double r = Math.hypot(x, z); if (r > 11.3 && r <= 14.8 && !(z > 11 && Math.abs(x) < 3 && false)) { s(x, 11, z, r < 12.3 ? BRASS : "umbral_tiles"); if (r < 12.3) s(x, 12, z, "minecraft:iron_bars"); } }
		for (int i = 0; i < 100; i++) { double t = i / 99.; double y = 15 + t * 20, z = -9 + t * 28, w = i < 20 ? 1.4 : i < 60 ? 2 : 2.6; if (i > 3 && i < 8) w = 2.2; for (int a = -3; a <= 3; a++) for (int b = -3; b <= 3; b++) { double q = Math.hypot(a, b); if (q <= w && q > w - 1.3) s(a, (int) Math.round(y + b * .82), (int) Math.round(z - b * .57), i % 24 < 3 || i > 95 ? BRS : i > 92 ? "minecraft:light_blue_stained_glass" : "minecraft:waxed_oxidized_copper"); } }
		for (int y = 12; y <= 20; y++) m(3, y, -4, y < 19 ? "umbral_pillar" : BRS); for (int x = -3; x <= 3; x++) for (int z = -12; z <= -9; z++) s(x, 11, z, "umbral_tiles");
		for (int k = -1; k <= 1; k += 2) { spiral(21 * k, 0, 1, 12, 2.2, PEARL, "polished_nacre", "minecraft:purpur_pillar", "nacre_lamp"); for (int y = 1; y <= 3; y++) for (int z = 3; z <= 4; z++) for (int x = -1; x <= 1; x++) s(21 * k + x, y, z, AIR); for (int y = 12; y <= 14; y++) { for (int x = 13; x <= 18; x++) for (int z = 1; z <= 2; z++) if (Math.hypot(x - 21, z) > 2.2 || x < 17) s(x * k, y, z, AIR); for (int a = 0; a <= 4; a++) for (int b = -4; b <= 4; b++) if (Math.hypot(a, b) > 2.5 && Math.hypot(a, b) < 3.6 && Math.abs(b) >= 2) s((21 - a) * k, y, b, AIR); } for (int x = 13; x <= 18; x++) for (int z = 1; z <= 2; z++) s(x * k, 11, z, "umbral_tiles"); for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) if (Math.hypot(x, z) < 3.6) for (int y = 17; y < 20; y++) s(21 * k + x, y - 0, z, Math.hypot(x, z) < 3.6 - (y - 17) * 1.2 ? "umbral_tiles" : at(21 * k + x, y, z)); }
		s(0, 1, 0, "polished_umbral"); s(0, 2, 0, "prism_lamp"); for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) s(d[0], 1, d[1], "umbral_brick_slab");
	}

	// ------------------------------------------------------------------ the Belfry over nothing: eight flying arches hold a tower of black stone, and something else has made its home beside the bell
	private static final String[] NIGHT = {"umbral_bricks", "polished_umbral", "cracked_umbral_bricks", "polished_umbral"};
	private void belltower() {
		int ST = 16, TOP = 65, SPIRE = 100; double R = 12.6;
		for (int x = -14; x <= 14; x++) for (int z = -14; z <= 14; z++) {
			double o = oct(x, z), an = Math.atan2(z, x), al = Math.abs(Math.IEEEremainder(an, Math.PI / 4)) * 12, r = Math.hypot(x, z); if (o > R + .4) continue; boolean wall = o > R - 1.1, corner = al > 3.9;
			for (int y = -11; y < 0; y++) if (o < R + y * .7) s(x, y, z, y > -3 ? "polished_umbral" : "umbral_rock");
			for (int y = 0; y <= TOP + 14; y++) { int f = y / ST, h = mod(y, ST); String b; boolean belfry = y > TOP;
				if (y > TOP) b = wall ? corner ? "umbral_pillar" : y > TOP + 1 && y < TOP + 12 - al * .9 ? AIR : y == TOP + 1 ? "umbral_brick_wall" : y == TOP + 14 ? "chiseled_umbral" : stone(NIGHT, x, y, z) : AIR;
				else if (y == TOP) b = "umbral_tiles";
				else if (wall) b = corner ? h == 0 ? "chiseled_umbral" : "umbral_pillar" : h == 0 || h == 15 ? "polished_umbral" : h > 2 && h < 13 - al * 1.0 && al < 2.7 ? al < .6 ? "minecraft:crying_obsidian" : h == 7 ? "polished_umbral" : h > 9 ? "minecraft:magenta_stained_glass" : "minecraft:purple_stained_glass" : stone(NIGHT, x, y, z);
				else if (h == 0) b = r < 2.6 && y > 0 ? r < 1.6 ? "minecraft:purple_stained_glass" : "chiseled_umbral" : Math.abs(r - 7.5) < .6 ? "polished_umbral" : mod(x + z, 2) == 0 ? "umbral_tiles" : "minecraft:deepslate_tiles";
				else if (h == 15 && (Math.abs(Math.sin(an * 4)) * r < .9)) b = "umbral_pillar"; else if (h == 14 && r > 9 && Math.abs(Math.sin(an * 4)) * r < .9) b = "umbral_bricks"; else b = AIR; s(x, y, z, b); }
			for (int y = TOP + 15; y <= SPIRE; y++) { double q = (y - TOP - 15) / (double) (SPIRE - TOP - 15), w = (R + .8) * Math.pow(1 - q, 1.25); if (o > w + .2) continue; s(x, y, z, o > w - 1.4 ? corner || q > .8 ? "minecraft:obsidian" : mod(y, 6) == 0 ? "umbral_pillar" : mod(y, 6) == 3 && al < .8 ? "umbral_lamp" : "umbral_tiles" : AIR); }
		}
		for (int i = 0; i < 8; i++) { double g = Math.PI / 8 + i * Math.PI / 4, c = Math.cos(g), n = Math.sin(g); int px = (int) Math.round(c * 26), pz = (int) Math.round(n * 26); // piers, two arches each, pinnacles
			for (int y = -11; y <= 38; y++) for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) { double w = y < 0 ? 2.4 + y * .12 : y < 26 ? 2.2 : 2.2 - (y - 26) * .17; if (oct(a, b) <= w) s(px + a, y, pz + b, y == 0 || y == 14 || y == 26 ? "chiseled_umbral" : stone(NIGHT, px + a, y, pz + b)); } s(px, 39, pz, "umbral_lamp"); s(px, 40, pz, "minecraft:end_rod");
			for (int k = 0; k < 2; k++) for (double t = 0; t <= 1; t += .02) { double q = 25 - 12 * t, y = (k == 0 ? 14 : 27) + 15 * Math.sin(t * Math.PI / 2); int x = (int) Math.round(c * q), z = (int) Math.round(n * q); for (int d = -2; d <= 0; d++) if (oct(x, z) > R + .2) s(x, (int) Math.round(y) + d, z, d == 0 ? "polished_umbral" : "umbral_bricks"); }
			int tx = (int) Math.round(c * 13.4), tz = (int) Math.round(n * 13.4); for (int y = TOP + 1; y <= TOP + 24; y++) { double w = y < TOP + 16 ? 1.3 : 1.3 - (y - TOP - 16) * .15; for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) if (Math.hypot(a, b) <= w) s(tx + a, y, tz + b, y == TOP + 16 ? "chiseled_umbral" : "umbral_bricks"); } s(tx, TOP + 25, tz, "minecraft:end_rod"); }
		s(0, SPIRE, 0, "minecraft:obsidian"); s(0, SPIRE + 1, 0, "umbral_lamp"); s(0, SPIRE + 2, 0, "minecraft:end_rod");
		// the stair turret on the west side
		spiral(-15, 0, 1, TOP + 1, 2.3, NIGHT, "polished_umbral", "umbral_pillar", "umbral_lamp"); for (int y = -9; y < 0; y++) for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) if (Math.hypot(x, z) < 3.7 + y * .4) s(-15 + x, y, z, "umbral_rock"); for (int i = 0; i < 10; i++) for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) if (Math.hypot(x, z) < 4.2 - i * .42) s(-15 + x, TOP + 5 + i, z, i == 0 ? "chiseled_umbral" : "umbral_tiles");
		for (int f = 0; f <= 4; f++) { int y0 = f * ST + 1; for (int y = y0; y <= y0 + 2; y++) for (int x = -13; x <= -10; x++) for (int z = f == 0 ? 0 : -2; z <= (f == 0 ? 1 : -1); z++) if (Math.hypot(x + 15, z) > 2.2) { s(x, y, z, AIR); if (y == y0) s(x, y0 - 1, z, "polished_umbral"); } }
		// the bell
		for (int y = TOP + 3; y <= TOP + 10; y++) { double q = (TOP + 10 - y) / 7., w = 1.6 + 3.2 * Math.pow(q, 1.6) + (q > .85 ? .7 : 0); for (int x = -6; x <= 6; x++) for (int z = -6; z <= 6; z++) { double r = Math.hypot(x, z); if (r <= w && r > w - 1.25 || y == TOP + 10 && r <= w) s(x, y, z, q > .85 || y == TOP + 7 ? BRS : "minecraft:waxed_weathered_copper"); } } for (int y = TOP + 2; y < TOP + 10; y++) s(0, y, 0, y < TOP + 4 ? BRS : "minecraft:chain"); for (int x = -12; x <= 12; x++) if (AIR.equals(at(x, TOP + 12, 0))) s(x, TOP + 12, 0, "nightwood_log[axis=x]"); s(0, TOP + 11, 0, "nightwood_log");
		// silk and cocoons under the bell, chains into the void
		for (int i = 0; i < 9; i++) { double g = i * .7 + .3, q = 6 + i % 3 * 1.6; int x = (int) Math.round(Math.cos(g) * q), z = (int) Math.round(Math.sin(g) * q), l = 2 + i % 4; for (int y = TOP + 13; y > TOP + 13 - l; y--) if (AIR.equals(at(x, y, z))) s(x, y, z, "minecraft:chain"); if (AIR.equals(at(x, TOP + 13 - l, z))) { s(x, TOP + 13 - l, z, "cocoon"); s(x, TOP + 12 - l, z, "cocoon"); } }
		// door and causeway
		for (int x = -5; x <= 5; x++) for (int z = 12; z <= 17; z++) { int a = Math.abs(x), gb = 12 - a; for (int y = -3; y <= gb; y++) { boolean way = a <= 2 && y >= 1 && y <= 4 + ogive(a, 2.6, 4); if (z < 13 && y > 8) continue; s(x, y, z, way ? AIR : y == gb ? stair("umbral_brick", x == 0 ? "north" : x < 0 ? "east" : "west") : a == 3 && y > 0 && z == 17 ? "umbral_pillar" : stone(NIGHT, x, y, z)); } } box(-1, 1, 11, 1, 5, 12, AIR); s(0, 9, 17, "umbral_lamp");
		for (int z = 18; z <= 36; z++) for (int x = -3; x <= 3; x++) { boolean rim = Math.abs(x) == 3; s(x, 0, z, rim ? "polished_umbral" : "umbral_tiles"); s(x, -1, z, "umbral_bricks"); if (mod(z, 6) < 2) s(x, -2, z, "umbral_bricks"); for (int y = 1; y < 7; y++) s(x, y, z, AIR); if (rim) s(x, 1, z, mod(z, 6) == 0 ? "chiseled_umbral" : "umbral_brick_wall"); if (rim && mod(z, 6) == 0) s(x, 2, z, "umbral_lamp"); }
	}

	// ------------------------------------------------------------------ inside the Progenitor: a church of bone that nobody built
	private static final String[] FLESH = {"brood_rock", "marrow_block", "brood_loam", "marrow_block"};
	private void womb() {
		for (int x = -42; x <= 42; x++) for (int z = -42; z <= 42; z++) {
			double r = Math.hypot(x, z), an = Math.atan2(z, x), al = Math.abs(Math.IEEEremainder(an, Math.PI / 6)); if (r > 41.5) continue;
			for (int y = -4; y <= 50; y++) {
				double w = 38 * Math.sqrt(Math.max(0, 1 - Math.pow(Math.max(0, y - 8) / 41., 2))) + 1.4 * soft(x * .16, y * .16, z * .16); String b = null;
				if (y <= 0) { if (r < 40) b = y < 0 ? "brood_rock" : r > 34.5 ? stone(FLESH, x, y, z) : Math.abs(r - 31) < .7 || Math.abs(r - 17) < .6 ? "chiseled_brood" : r < 3 ? "chiseled_brood" : Math.abs(Math.sin(an * 6)) * r < .8 && r > 17 ? "bone_tiles" : r < 17 ? mod(x + z, 2) == 0 ? "brood_tiles" : "polished_brood" : soft(x * .2, 0, z * .2) > .6 ? "marrow_block" : "brood_tiles"; }
				else if (r < w) b = AIR; else if (r < w + 2.6) b = hash(x, y, z) < .012 ? "brood_lamp" : stone(FLESH, x, y + 2, z);
				s(x, y, z, b); }
		}
		for (int i = 0; i < 12; i++) { double g = i * Math.PI / 6 + Math.PI / 12, c = Math.cos(g), n = Math.sin(g); // piers, ribs that meet in a ring, smaller arches between them
			for (double t = 0; t <= 1; t += .008) { double y = t < .4 ? t / .4 * 18 : 18 + 27 * Math.sin((t - .4) / .6 * Math.PI / 2), r = t < .4 ? 34 : 34 - 28.5 * (1 - Math.cos((t - .4) / .6 * Math.PI / 2)); double k = t < .4 ? 1.5 : 1.3 - (t - .4) * .7; for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) for (int e = -1; e <= 1; e++) if (Math.sqrt(a * a + b * b + e * e) <= k + .2) s((int) Math.round(c * r) + a, (int) Math.round(y) + e, (int) Math.round(n * r) + b, hash((int) (t * 40), i, 3) < .12 ? "fossil_bricks" : "minecraft:bone_block"); }
			int px = (int) Math.round(c * 34), pz = (int) Math.round(n * 34); for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) { double o = oct(a, b); if (o < 2.6) for (int y = 1; y <= 2; y++) s(px + a, y, pz + b, y == 1 ? "chiseled_fossil" : o < 2.1 ? "fossil_bricks" : at(px + a, y, pz + b)); } s((int) Math.round(c * 31.6), 7, (int) Math.round(n * 31.6), "marrow_lamp");
			double g2 = g + Math.PI / 6; for (double t = 0; t <= 1; t += .02) { double q = g + (g2 - g) * t; int y = 11 + (int) Math.round(6 * Math.sin(t * Math.PI)); for (int e = 0; e < 2; e++) s((int) Math.round(Math.cos(q) * 34), y + e, (int) Math.round(Math.sin(q) * 34), "minecraft:bone_block"); } }
		for (int x = -7; x <= 7; x++) for (int z = -7; z <= 7; z++) { double r = Math.hypot(x, z); if (r > 4.6 && r < 6.4) for (int y = 43; y <= 45; y++) s(x, y, z, y == 44 ? "chiseled_fossil" : "minecraft:bone_block"); else if (r <= 4.6) for (int y = 44; y <= 50; y++) if (at(x, y, z) != null && !AIR.equals(at(x, y, z))) s(x, y, z, "marrow_lamp"); }
		for (int i = 0; i < 4; i++) { int cx = i % 2 == 0 ? 20 : -20, cz = i < 2 ? 20 : -20; for (int a = -3; a <= 3; a++) for (int b = -3; b <= 3; b++) { double o = oct(a, b); if (o < 3.3) s(cx + a, 1, cz + b, o > 2.4 ? "brood_brick_slab" : "polished_brood"); if (o < 1.3) s(cx + a, 2, cz + b, "chiseled_brood"); } for (int y = 14; y < 40; y++) if (AIR.equals(at(cx, y, cz))) s(cx, y, cz, "minecraft:chain"); s(cx, 13, cz, "marrow_lamp"); }
		for (int i = 0; i < 40; i++) { double g = hash(i, 1, 1) * 6.28, r = 27 + hash(i, 2, 1) * 5; int x = (int) Math.round(Math.cos(g) * r), z = (int) Math.round(Math.sin(g) * r); if (Math.hypot(Math.abs(x) - 20, Math.abs(z) - 20) < 5) continue; if (AIR.equals(at(x, 1, z))) s(x, 1, z, i % 3 == 0 ? "skull_pile[facing=north]" : i % 3 == 1 ? "egg_clutch[facing=east]" : "blood_grass"); }
	}

	// ------------------------------------------------------------------ the House of the Sun: pylon, court of columns, hypostyle hall, a stepped pyramid, and a buried hall under all of it
	private static final String[] DUNE = {"husk_bricks", "minecraft:cut_sandstone", "cracked_husk_bricks", "minecraft:smooth_sandstone"};
	private static final String TEAL = "minecraft:waxed_oxidized_cut_copper", CS = "minecraft:chiseled_sandstone", SS = "minecraft:smooth_sandstone";
	/** A thick papyrus column: a banded shaft and a bell of a capital. */
	private void papyrus(int cx, int cz, int a, int b, boolean fat) {
		for (int y = a; y <= b; y++) for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
			double r = Math.hypot(x, z), w = y == a ? fat ? 2.3 : 1.5 : y >= b - 1 ? fat ? y == b ? 2.9 : 2.3 : 1.5 : fat ? 1.5 : .5; if (r > w) continue;
			s(cx + x, y, cz + z, y == a ? SS : y >= b - 1 ? y == b ? GOLD : TEAL : y == b - 2 || y == a + 1 ? GOLD : mod(y - a, 5) == 0 ? fat && (x == 0 || z == 0) ? "husk_lamp" : CS : fat && r < 1 ? SS : "husk_pillar");
		}
	}
	private void mastaba() {
		final int PZ = -31;
		// the pyramid: seven steps with niches, a gilt point
		for (int y = -6; y <= 34; y++) { int i = Math.max(0, (y - 1) / 5), h = 23 - 3 * i, q = mod(y - 1, 5); for (int x = -h; x <= h; x++) for (int z = -h; z <= h; z++) {
			int d = h - Math.max(Math.abs(x), Math.abs(z)), t = Math.abs(x) == h ? z : x; String b = d > 2 ? "minecraft:sandstone" : y > 0 && q == 4 ? d == 0 ? "minecraft:smooth_sandstone_slab" : SS : d == 0 && y > 0 ? q == 3 ? i % 2 == 0 ? CS : TEAL : mod(t, 4) == 2 && q > 0 && Math.abs(t) < h - 1 ? "?" : stone(DUNE, x, y, z) : stone(DUNE, x, y, z);
			if (b.equals("?")) continue; if (d == 1 && y > 0 && q > 0 && q < 3 && mod(Math.abs(x) == h - 1 ? z : x, 4) == 2) b = TEAL; s(x, y, PZ + z, b); } }
		for (int k = 0; k < 5; k++) for (int x = -4 + k; x <= 4 - k; x++) for (int z = -4 + k; z <= 4 - k; z++) s(x, 35 + k, PZ + z, k == 0 ? "chiseled_honey" : GOLD); s(0, 40, PZ, "honey_lamp"); s(0, 41, PZ, "minecraft:lightning_rod");
		// ground under everything in front of it
		for (int x = -21; x <= 21; x++) for (int z = -9; z <= 38; z++) { for (int y = -6; y < 0; y++) s(x, y, z, "minecraft:sandstone"); int a = Math.abs(x); s(x, 0, z, a <= 2 ? a == 2 ? GOLD : TEAL : mod(x, 5) == 0 || mod(z, 5) == 0 ? "polished_husk" : "husk_tiles"); }
		// the hall of columns: a high nave with light from its sides, low aisles
		for (int x = -20; x <= 20; x++) for (int z = -9; z <= 12; z++) { int a = Math.abs(x), H = a <= 7 ? 20 : 14; boolean wall = a == 20 || z == 12 || z == -9;
			for (int y = 1; y <= H + 1; y++) { int t = a == 20 ? z : x; String b = y == H ? mod(z, 3) == 0 ? "minecraft:stripped_dark_oak_log[axis=x]" : TEAL : y == H + 1 ? z == 12 || a == 20 || a == 7 && H == 20 ? brow("minecraft:smooth_sandstone", z == 12 ? "north" : x > 0 ? "west" : "east") : SS : wall ? y == H - 1 ? CS : y == 5 ? TEAL : y == 6 ? GOLD : a == 20 && mod(t, 5) == 0 && y > 8 && y < 12 ? AIR : stone(DUNE, x, y, z) : a == 7 && y > 14 ? mod(z, 3) == 0 ? "husk_pillar" : y == 15 || y == 19 ? SS : AIR : AIR; s(x, y, z, b); } }
		for (int z = -5; z <= 8; z += 6) for (int k = -1; k <= 1; k += 2) { papyrus(6 * k, z + 1, 1, 14, true); papyrus(12 * k, z + 1, 1, 13, false); papyrus(17 * k, z + 1, 1, 13, false); s(9 * k, 13, z + 1, "minecraft:chain"); s(9 * k, 12, z + 1, "minecraft:chain"); s(9 * k, 11, z + 1, "honey_lamp"); }
		for (int x = -3; x <= 3; x++) for (int y = 1; y <= 9; y++) for (int z = 12; z >= -9; z -= 21) { int a = Math.abs(x); boolean way = a <= 2 && y <= 7 - (a == 2 ? 1 : 0); s(x, y, z, way ? AIR : y == 9 || a == 3 ? GOLD : TEAL); }
		// the court: a pool, two needles, roofed walks along the sides
		for (int x = -20; x <= 20; x++) for (int z = 13; z <= 31; z++) { int a = Math.abs(x); for (int y = 1; y <= 26; y++) s(x, y, z, AIR); if (a == 20) for (int y = 1; y <= 12; y++) s(x, y, z, y == 12 ? SS : y == 10 ? CS : y == 5 ? TEAL : stone(DUNE, x, y, z)); else if (a >= 14) { s(x, 10, z, a == 14 ? CS : mod(z, 3) == 0 ? "minecraft:stripped_dark_oak_log[axis=x]" : TEAL); s(x, 11, z, a == 14 ? GOLD : SS); if (a == 14) s(x, 12, z, "minecraft:smooth_sandstone_slab"); } }
		for (int z = 14; z <= 30; z += 4) for (int k = -1; k <= 1; k += 2) { papyrus(14 * k, z, 1, 9, false); if (mod(z, 8) == 2) s(17 * k, 9, z, "minecraft:lantern[hanging=true]"); }
		for (int k = -1; k <= 1; k += 2) { int c = 8 * k; for (int x = -3; x <= 3; x++) for (int z = 16; z <= 27; z++) { boolean rim = Math.abs(x) == 3 || z == 16 || z == 27, bed = z > 21 && z < 27; if (z == 21) rim = true; s(c + x, 1, z, rim ? "minecraft:smooth_sandstone_slab" : bed ? "minecraft:grass_block" : AIR); if (!rim && !bed) { s(c + x, 0, z, "minecraft:water"); s(c + x, -1, z, TEAL); if (hash(c + x, 0, z) < .2) s(c + x, 1, z, "minecraft:lily_pad"); } else if (bed && !rim) { double q = hash(c + x, 2, z); if (q < .75) s(c + x, 2, z, q < .3 ? "husk_reed" : q < .5 ? "husk_bloom" : "minecraft:short_grass"); } } palm(c, 2, 24, 9 + (k > 0 ? 1 : 0), k); }
		// the pylon
		for (int z = 32; z <= 38; z++) for (int x = -21; x <= 21; x++) { int a = Math.abs(x); boolean mid = a <= 5; int H = mid ? 15 : 24;
			for (int y = 1; y <= H + 1; y++) { double in = y * .09; int zi = Math.min(z - 32, 38 - z); if (!mid && (a > 21.4 - in || a < 5.6 + in * .6 && y > 15 || zi < in - .4) || mid && zi < 1) { if (y > 0 && at(x, y, z) == null) s(x, y, z, AIR); continue; }
				boolean way = a <= 3 && y <= 9 + ogive(a, 3.4, 5) * .5; int face = zi < in + .8 ? 1 : 0; String b = way ? AIR : y == H + 1 ? "minecraft:smooth_sandstone_slab" : y == H ? GOLD : y == H - 1 ? TEAL : y == H - 2 ? CS : a >= 4 && a <= 5 && y < 13 ? "polished_husk" : face == 1 && y > 3 && y < H - 4 && (a == 10 || a == 16) && z > 34 ? TEAL : face == 1 && y == 13 ? CS : stone(DUNE, x, y, z); s(x, y, z, b); } }
		for (int x = -5; x <= 5; x++) for (int y = 11; y <= 17; y++) { double r = Math.hypot(x, y - 13.5); if (r < 2.7) s(x, y, 38, r < 1.6 ? "honey_lamp" : GOLD); else if (y >= 13 && y <= 14) s(x, y, 38, y == 13 ? TEAL : GOLD); }
		for (int k = -1; k <= 1; k += 2) for (int a : new int[] {10, 16}) { for (int y = 1; y <= 28; y++) s(a * k, y, 39, y == 1 || y == 28 ? GOLD : "minecraft:stripped_dark_oak_log"); for (int y = 19; y <= 27; y++) for (int w = 1; w <= 2; w++) if (y > 19 + w) s((a + w) * k, y, 39, a == 10 ? "teal_silk" : "crimson_silk"); }
		// the avenue: pedestals with fire, a pair of needles
		for (int z = 39; z <= 54; z++) for (int x = -7; x <= 7; x++) { int a = Math.abs(x); if (z == 39 && a > 7) continue; for (int y = -5; y < 0; y++) s(x, y, z, "minecraft:sandstone"); for (int y = 1; y <= 9; y++) s(x, y, z, AIR); s(x, 0, z, a <= 2 ? a == 2 ? GOLD : TEAL : a == 7 ? "polished_husk" : hash(x, 0, z) < .25 ? "minecraft:sand" : "husk_tiles"); if (a == 5 && mod(z, 4) == 2) { s(x, 1, z, CS); s(x, 2, z, SS); s(x, 3, z, "brazier"); } }
		for (int k = -1; k <= 1; k += 2) for (int y = -6; y <= 19; y++) for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) { boolean mid = x == 0 || z == 0; if (y > 13 && (x != 0 || z != 0) || y > 2 && !mid && y > 2) continue; s(10 * k + x, y, 43 + z, y <= 1 ? SS : y >= 17 ? GOLD : y == 8 || y == 3 ? TEAL : x == 0 && z == 0 || mod(y, 3) != 0 ? "polished_husk" : CS); }
		// inside the pyramid: passage, a corbelled chamber, a stair up to the sun, a stair down to the king
		for (int z = -24; z <= -9; z++) for (int x = -2; x <= 2; x++) for (int y = 0; y <= 7; y++) { int a = Math.abs(x); boolean in = a <= 1 && y > 0 && y <= 5 - (a == 1 ? 0 : -1); s(x, y, z, in ? AIR : y == 0 ? a == 0 ? TEAL : GOLD : y == 3 && a == 2 && mod(z, 4) == 0 ? "husk_lamp" : stone(DUNE, x, y, z)); }
		for (int x = -7; x <= 7; x++) for (int z = -8; z <= 8; z++) for (int y = 0; y <= 14; y++) { int a = Math.abs(x), b = Math.abs(z), in = y < 7 ? 0 : (y - 5) / 2; boolean air = y > 0 && y < 14 && a < 7 - in && b < 8 - in; if (air) s(x, y, PZ + z, AIR); else s(x, y, PZ + z, y == 0 ? a + b < 3 ? "honey_lamp" : mod(x + z, 2) == 0 ? "husk_tiles" : "polished_husk" : y == 4 ? TEAL : y == 5 ? GOLD : y > 6 && mod(y, 2) == 1 ? CS : stone(DUNE, x, y, z)); }
		box(-1, 1, -23, 1, 5, -22, AIR);
		for (int k = -1; k <= 1; k += 2) for (int z = -8; z <= 8; z += 16) { s(5 * k, 1, PZ + z + (z > 0 ? -2 : 2), CS); s(5 * k, 2, PZ + z + (z > 0 ? -2 : 2), "brazier"); }
		for (int i = 0; i <= 17; i++) for (int w = 8; w <= 9; w++) { int z = PZ - 8 + i; s(-w, i, z, i == 0 ? "husk_tiles" : i == 17 ? "husk_tiles" : stair("husk_brick", "south")); for (int y = i + 1; y <= i + 4; y++) s(-w, y, z, AIR); if (i > 0) s(-w, i - 1, z, "husk_bricks"); if (mod(i, 5) == 2) s(-10, i + 3, z, "husk_lamp"); }
		box(-9, 1, PZ - 9, -6, 4, PZ - 8, AIR); box(-7, 1, PZ - 7, -6, 4, PZ - 6, AIR); box(-9, 0, PZ - 9, -6, 0, PZ - 6, "husk_tiles"); s(-7, 0, PZ - 7, GOLD); // up
		box(-6, 17, PZ - 5, 6, 17, PZ + 9, "husk_tiles"); for (int x = -6; x <= 6; x++) for (int z = PZ - 5; z <= PZ + 9; z++) for (int y = 18; y <= 24; y++) { int a = Math.abs(x), in = Math.max(0, y - 21); boolean ed = z == PZ + 9 && a > 0; if (z > PZ + 6 && a > 5) continue; s(x, y, z, a <= 6 - in && z > PZ - 5 + in - 1 && z < PZ + 9 - in - 1 ? AIR : y == 21 ? GOLD : stone(DUNE, x, y, z)); }
		box(-9, 17, PZ + 9, -7, 17, PZ + 9, "husk_tiles"); box(-9, 18, PZ + 7, -6, 20, PZ + 9, AIR); box(-7, 17, PZ + 7, -6, 17, PZ + 9, "husk_tiles"); box(-6, 18, PZ + 7, -5, 20, PZ + 7, AIR);
		for (int x = -2; x <= 2; x++) for (int y = 18; y <= 22; y++) { double r = Math.hypot(x, y - 20); if (r < 2.4) s(x, y, PZ - 5, r < 1.3 ? "honey_lamp" : GOLD); } for (int k = -1; k <= 1; k += 2) { s(3 * k, 18, PZ - 2, CS); s(3 * k, 19, PZ - 2, "brazier"); }
		final int F = -22; box(6, 1, PZ - 9, 10, 4, PZ - 6, AIR); box(6, 0, PZ - 9, 10, 0, PZ - 6, "husk_tiles");
		for (int i = 0; i <= 23; i++) { int z = PZ - 6 + i, f = -i; for (int x = 7; x <= 11; x++) for (int y = f - 1; y <= f + 6; y++) { boolean in = x > 7 && x < 11 && y > f - 1 + 0 && y < f + 6 && y > f; s(x, y, z, in ? AIR : y == f && x > 7 && x < 11 ? stair("husk_brick", "north") : x == 7 || x == 11 ? y == f + 3 && mod(i, 4) == 1 ? "husk_lamp" : y == f + 5 ? TEAL : stone(DUNE, x, y, z) : y == f + 6 ? CS : "husk_bricks"); } }
		box(8, 1, PZ - 7, 10, 5, PZ - 6, AIR); s(8, 0, PZ - 6, "husk_tiles"); s(9, 0, PZ - 6, "husk_tiles"); s(10, 0, PZ - 6, "husk_tiles");
		// the buried hall
		for (int x = -21; x <= 21; x++) for (int z = -13; z <= 25; z++) { int a = Math.abs(x); boolean wall = a == 21 || z == -13 || z == 25; double v = a > 11 ? -11 : -11 + ogive(a, 11.4, 14) * .42; for (int y = F - 2; y <= -5; y++) { int t = a == 21 ? z : x; boolean top = y > v; s(x, y, z, y < F ? y == F - 1 ? a <= 1 && z < 6 ? GOLD : a == 2 && z < 6 ? TEAL : mod(x, 6) == 0 || mod(z - 1, 6) == 0 ? "polished_husk" : "husk_tiles" : "minecraft:sandstone" : wall ? y == F + 3 ? TEAL : y == F + 4 ? GOLD : y == F + 8 ? CS : mod(t, 6) == 3 && y < F + 9 ? "husk_pillar" : stone(DUNE, x, y, z) : top ? y - v < 1 ? hash(x, y, z) < .05 ? "lunar_lamp" : a > 11 ? mod(z - 1, 6) == 0 ? GOLD : TEAL : mod(z - 1, 6) == 0 ? GOLD : "minecraft:blue_terracotta" : "minecraft:sandstone" : AIR); } }
		for (int z = -11; z <= 19; z += 6) for (int k = -1; k <= 1; k += 2) { papyrus(12 * k, z, F, -11, true); s(18 * k, F + 9, z, "minecraft:chain"); s(18 * k, F + 8, z, "honey_lamp"); }
		box(8, F, -15, 10, F + 4, -13, AIR); box(8, F - 1, -15, 10, F - 1, -14, "husk_tiles");
		for (int x = -4; x <= 4; x++) for (int z = 2; z <= 10; z++) { double r = Math.max(Math.abs(x), Math.abs(z - 6)); s(x, F, z, r == 4 ? Math.abs(x) == 4 ? Math.abs(z - 6) == 4 ? "honey_lamp" : stair("minecraft:smooth_sandstone", x > 0 ? "west" : "east") : stair("minecraft:smooth_sandstone", z > 6 ? "north" : "south") : r == 3 ? GOLD : TEAL); } s(0, F + 1, 6, "altar[boss=13]");
		for (int x = -8; x <= 8; x++) for (int z = 18; z <= 24; z++) { int a = Math.abs(x); boolean st = z < 20; if (st && a > 4) { s(x, F, z, z == 18 ? AIR : SS); continue; } s(x, F, z, z == 18 ? stair("minecraft:smooth_sandstone", "south") : SS); if (z >= 19) s(x, F + 1, z, z == 19 ? stair("minecraft:smooth_sandstone", "south") : a == 8 ? GOLD : "husk_tiles"); }
		for (int x = -9; x <= 9; x++) for (int y = F + 2; y <= -9; y++) { int a = Math.abs(x); double r = Math.hypot(x, y - (F + 8)); if (a > 8) continue; s(x, y, 25, r < 3 ? "honey_lamp" : r < 4.2 ? GOLD : Math.abs(y - (F + 8)) <= 3 - a * .25 + 0 && a > 3 ? mod(a + y, 2) == 0 ? TEAL : GOLD : at(x, y, 25)); }
		for (int k = -1; k <= 1; k += 2) { for (int y = F + 2; y <= F + 6; y++) s(7 * k, y, 23, y == F + 6 ? "brazier" : y == F + 5 ? GOLD : "husk_pillar"); }
		// two treasuries beside it
		for (int k = -1; k <= 1; k += 2) for (int x = 21; x <= 33; x++) for (int z = -2; z <= 14; z++) for (int y = F - 2; y <= F + 9; y++) { boolean wall = x == 21 || x == 33 || z == -2 || z == 14; boolean dr = x == 21 && z >= 5 && z <= 7 && y >= F && y <= F + 4; s(x * k, y, z, dr ? AIR : y < F ? y == F - 1 ? mod(x + z, 3) == 0 ? GOLD : "husk_tiles" : "minecraft:sandstone" : wall ? y == F + 4 ? TEAL : y == F + 7 ? CS : stone(DUNE, x, y, z) : y > F + 7 ? mod(z, 4) == 2 ? GOLD : TEAL : AIR); }
		for (int k = -1; k <= 1; k += 2) { for (int z = 2; z <= 10; z += 8) papyrus(27 * k, z, F, F + 7, false); s(24 * k, F + 7, 6, "honey_lamp"); }
	}
	private void palm(int x, int y, int z, int h, int lean) {
		int px = x; for (int i = 0; i < h; i++) { px = x + (int) Math.round(lean * i * i * .02); s(px, y + i, z, "minecraft:stripped_jungle_log"); }
		int t = y + h; s(px, t, z, "minecraft:jungle_leaves[persistent=true]"); for (int a = 0; a < 8; a++) { double an = a * Math.PI / 4; for (int r = 1; r <= (a % 2 == 0 ? 5 : 4); r++) { int d = (int) Math.round(r * r * .13 - r * .25); s(px + (int) Math.round(Math.cos(an) * r), t - d, z + (int) Math.round(Math.sin(an) * r), "minecraft:jungle_leaves[persistent=true]"); } }
	}

	// ------------------------------------------------------------------ the Wax Citadel: a six-sided hall with rings of galleries, six towers on bridges, copper roofs, and the brood hall below
	private static final String[] WAX = {"honey_bricks", "minecraft:honeycomb_block", "cracked_honey_bricks", "honey_rock"};
	private static final String COP = "minecraft:waxed_cut_copper", OAK = "minecraft:stripped_dark_oak_wood";
	/** Distance in a six-sided measure, flat sides towards +z and -z. */
	private static double hexa(double x, double z) { x = Math.abs(x); z = Math.abs(z); return Math.max(z, x * .8660254 + z * .5); }
	/** How far along its side a point stands, from the middle of the side. */
	private static double along(double x, double z) { double b = -1, o = 0; for (int k = 0; k < 6; k++) { double a = Math.PI / 6 + k * Math.PI / 3, n = x * Math.cos(a) + z * Math.sin(a); if (n > b) { b = n; o = -x * Math.sin(a) + z * Math.cos(a); } } return o; }
	private static boolean cell(double a, double y, double r) { a = Math.abs(a); y = Math.abs(y); return Math.max(a, a * .5 + y * .8660254) <= r; }
	private void hextower(int cx, int cz, double R, int a, int b, int storey, String floor) {
		int Q = (int) Math.ceil(R + 2); double side = R * .577;
		for (int x = -Q; x <= Q; x++) for (int z = -Q; z <= Q; z++) { double h = hexa(x, z), t = along(x, z); if (h > R + 1.1) continue;
			for (int y = a; y <= b; y++) { int q = mod(y - 1, storey); boolean belt = y > 0 && q == storey - 1; if (h > R) { if (belt || y <= 1 && y >= a) s(cx + x, y, cz + z, belt ? GOLD : WAX[3]); continue; }
				if (h <= R - 1.25) { if (y == 0) s(cx + x, y, cz + z, floor); else if (y > 0) s(cx + x, y, cz + z, belt ? "polished_honey" : AIR); else s(cx + x, y, cz + z, "honey_rock"); continue; }
				boolean corner = Math.abs(t) > side - 1; double wy = q - storey * .48, wr = Math.min(side - 2, storey * .33); boolean win = y > 0 && cell(t, wy, wr);
				s(cx + x, y, cz + z, y <= 0 ? "honey_rock" : corner ? "honey_pillar" : belt ? "chiseled_honey" : win ? cell(t, wy, wr - .9) ? hash(cx + x, y, cz + z) < .5 ? "minecraft:yellow_stained_glass" : "minecraft:orange_stained_glass" : OAK : stone(WAX, cx + x, y, cz + z)); } }
	}
	private void hexroof(int cx, int cz, double R, int y, int h, double pow, boolean hollow) {
		int Q = (int) Math.ceil(R + 2); for (int i = 0; i <= h; i++) { double w = (R + 1.4) * Math.pow(1 - i / (h + 1.), pow), n = (R + 1.4) * Math.pow(1 - Math.min(h, i + 1) / (h + 1.), pow); for (int x = -Q; x <= Q; x++) for (int z = -Q; z <= Q; z++) { double e = hexa(x, z); if (e > w) continue; double t = Math.abs(along(x, z)); boolean skin = e > Math.min(n - .9, w - 1.2) || !hollow || i == 0 && e > R - 1.3; boolean rib = t > e * .577 - .8; s(cx + x, y + i, cz + z, !skin ? AIR : i == 0 ? e > R ? "honey_brick_slab[type=top]" : "chiseled_honey" : rib ? OAK : mod(i, 4) == 0 ? "minecraft:waxed_exposed_cut_copper" : COP); } }
		s(cx, y + h + 1, cz, "honey_lamp"); s(cx, y + h + 2, cz, "minecraft:waxed_copper_block"); s(cx, y + h + 3, cz, "minecraft:lightning_rod");
	}
	private void apiary() {
		final int F = -17;
		// the terrace with its beds of flowers
		for (int x = -36; x <= 36; x++) for (int z = -36; z <= 36; z++) { double h = hexa(x, z), t = along(x, z); if (h > 32) continue; for (int y = -6; y < 0; y++) s(x, y, z, h > 30.8 ? stone(WAX, x, y, z) : "honey_rock"); boolean path = Math.abs(x) <= 3 || Math.abs(h - 20) < 2.2 || h > 29.4; boolean bed = !path && h < 29 && h > 17;
			for (int y = 1; y <= 9; y++) s(x, y, z, AIR); s(x, 0, z, bed ? "minecraft:grass_block" : h > 30.8 ? GOLD : Math.abs(Math.abs(x) - 3) < 1 || mod((int) Math.floor(h), 6) == 0 ? "polished_honey" : "honey_tiles"); if (bed) { double q = hash(x, 3, z); if (q < .5) s(x, 1, z, q < .06 ? "pollen_bricks".equals("") ? "" : "nectar_cup" : q < .12 ? "minecraft:sunflower".equals("") ? "" : "minecraft:dandelion" : q < .18 ? "minecraft:cornflower" : q < .24 ? "minecraft:oxeye_daisy" : q < .30 ? "wax_flower" : "minecraft:short_grass"); }
			if (h > 30.8 && !(Math.abs(x) <= 4 && z > 0)) s(x, 1, z, mod((int) Math.round(t), 5) == 0 ? "honey_pillar" : "honey_brick_wall"); if (h > 30.8 && !(Math.abs(x) <= 4 && z > 0) && mod((int) Math.round(t), 5) == 0) s(x, 2, z, mod((int) Math.round(t), 10) == 0 ? "honey_lamp" : "honey_brick_slab"); }
		// gate and steps
		for (int k = -1; k <= 1; k += 2) for (int y = -6; y <= 12; y++) for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) s(6 * k + x, y, 32 + z, y == 12 ? GOLD : x == 0 && z == 0 || y < 2 || y > 9 ? stone(WAX, x, y, z) : Math.abs(x) + Math.abs(z) == 2 ? "honey_pillar" : y == 6 ? "chiseled_honey" : "honey_bricks"); for (int k = -1; k <= 1; k += 2) { s(6 * k, 13, 32, "honey_lamp"); s(6 * k, 14, 32, "honey_brick_slab"); }
		for (int x = -5; x <= 5; x++) for (int y = 7; y <= 12; y++) { double q = Math.max(Math.abs(x), Math.abs(x) * .5 + Math.abs(y - 6) * 1.1); if (q > 5.2 || q < 4) continue; for (int z = 31; z <= 33; z++) s(x, y, z, z == 32 ? OAK : GOLD); }
		for (int z = 33; z <= 43; z++) for (int x = -4; x <= 4; x++) { s(x, 0, z, Math.abs(x) == 4 ? GOLD : "honey_tiles"); for (int y = -4; y < 0; y++) s(x, y, z, "honey_rock"); for (int y = 1; y < 8; y++) s(x, y, z, Math.abs(x) == 4 && mod(z, 5) == 2 && y < 3 ? y == 1 ? "honey_pillar" : "honey_lamp" : AIR); }
		// six towers and their bridges
		for (int k = 0; k < 6; k++) { double an = k * Math.PI / 3; int cx = (int) Math.round(Math.cos(an) * 25), cz = (int) Math.round(Math.sin(an) * 25); boolean st = k % 3 == 0; int top = st ? 30 : 20; hextower(cx, cz, 7, -6, top, 10, "honey_tiles"); hexroof(cx, cz, 7, top + 1, st ? 13 : 11, .85, true); }
		hextower(0, 0, 15.6, -6, 30, 10, "honey_tiles"); hexroof(0, 0, 15.6, 31, 24, .62, true);
		// the hall: open to the roof, galleries on columns
		for (int x = -15; x <= 15; x++) for (int z = -15; z <= 15; z++) { double h = hexa(x, z); if (h > 14.3) continue; int kx = (int) Math.round(along(x, z));
			s(x, 0, z, h < 5.5 ? h > 4.5 ? "chiseled_honey" : AIR : mod((int) Math.floor(h), 4) == 0 ? OAK : mod((int) Math.floor(h), 4) == 2 ? COP : "honey_tiles"); if (h < 4.5) for (int y = -6; y < 0; y++) s(x, y, z, AIR); else if (h < 5.5) for (int y = -6; y < 0; y++) s(x, y, z, "honey_bricks"); if (h >= 4.5 && h < 5.5) s(x, 1, z, "honey_brick_wall");
			for (int f = 10; f <= 30; f += 10) { boolean fl = h > 8.6; s(x, f, z, fl ? h < 9.7 ? GOLD : f == 30 ? "chiseled_honey" : mod(kx, 4) == 0 ? OAK : "honey_tiles" : AIR); if (f < 30 && h > 8.6 && h < 9.7) s(x, f + 1, z, "honey_brick_wall"); } }
		for (int k = 0; k < 6; k++) { double an = k * Math.PI / 3; int x = (int) Math.round(Math.cos(an) * 10.6), z = (int) Math.round(Math.sin(an) * 10.6); for (int y = 1; y < 30; y++) if (mod(y, 10) != 0) s(x, y, z, mod(y, 10) == 1 || mod(y, 10) == 9 ? COP : OAK); for (int f = 8; f <= 28; f += 10) s((int) Math.round(Math.cos(an + .52) * 11.4), f + 1, (int) Math.round(Math.sin(an + .52) * 11.4), "honey_lamp"); }
		for (int y = -7; y <= 53; y++) if (y > 30 ? AIR.equals(at(0, y, 0)) : true) s(0, y, 0, "minecraft:chain"); for (int q = 0; q < 3; q++) for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) { double h = hexa(x, z), r = 4.4 - q * 1.5; if (h <= r && h > r - 1) { s(x, 18 + q * 2, z, "honey_brick_slab"); s(x, 19 + q * 2, z, mod(x + z, 2) == 0 ? "minecraft:candle[candles=3,lit=true]" : AIR); if (mod(x, 2) == 0 && mod(z, 2) == 0) s(x, 17 + q * 2, z, "minecraft:lantern[hanging=true]"); } else if (h <= r && (x == 0 || z == 0)) s(x, 18 + q * 2, z, "honey_brick_slab"); } s(0, 16, 0, "honey_lamp"); s(0, 6, 0, "honey_lamp"); s(0, -8, 0, "honey_lamp");
		for (int x = -2; x <= 2; x++) for (int y = 1; y <= 7; y++) for (int z = 13; z <= 17; z++) if (cell(x, y - 3.4, 4.2) || y < 4) s(x, y, z, Math.abs(x) == 2 && y == 7 ? OAK : AIR); for (int z = 14; z <= 18; z++) for (int x = -2; x <= 2; x++) s(x, 0, z, GOLD);
		for (int k = 0; k < 6; k++) { double an = k * Math.PI / 3, c = Math.cos(an), n = Math.sin(an); boolean st = k % 3 == 0; for (int f = 1; f <= (st ? 21 : 11); f += 10) for (double r = 12.6; r <= 20.4; r += .25) for (double w = -2.6; w <= 2.6; w += .25) for (int y = f - 1; y <= f + 5; y++) { int x = (int) Math.round(c * r - n * w), z = (int) Math.round(n * r + c * w); boolean in = Math.abs(w) < 1.7; boolean open = r > 15.8 && r < 18.2; String b = in ? y == f - 1 ? "honey_tiles" : y == f + 5 ? open ? COP : null : y == f + 4 && !open ? null : AIR : y == f - 1 ? OAK : y == f + 5 && open ? COP : open && y == f ? "honey_bricks" : open && y < f + 4 ? mod((int) Math.round(r * 2), 4) == 0 ? OAK : AIR : null; if (b != null && (in || !AIR.equals(b) || open)) if (in || open) if (!(b.equals(OAK) && AIR.equals(b))) s(x, y, z, b); } }
		// the brood hall
		for (int x = -24; x <= 24; x++) for (int z = -21; z <= 21; z++) { double h = hexa(x, z), t = along(x, z); if (h > 21) continue; for (int y = F - 2; y <= -5; y++) { if (hexa(x, z) < 5.5 && y >= -6) continue; double roof = -7 - Math.max(0, h - 12) * .28; boolean wall = h > 19.6; double wy = y - (F + 5); int col = (int) Math.floor((t + 12) / 5); double cc = t + 12 - col * 5 - 2.5; s(x, y, z, y < F ? y < F - 1 ? "honey_rock" : cell(mod(x, 8) - 4, mod(z, 8) - 4, 2.6) ? "honey_tiles" : mod((int) Math.floor(h), 7) == 6 ? Math.abs(mod((int) Math.round(t), 6)) == 0 ? "honey_lamp" : COP : hash(x, 9, z) < .5 ? "minecraft:dark_oak_planks" : OAK : wall ? cell(cc, wy + (mod(col, 2) == 0 ? 2 : 0), 2.4) ? cell(cc, wy + (mod(col, 2) == 0 ? 2 : 0), 1.4) ? hash(col, 3, (int) Math.round(Math.atan2(z, x))) < .4 ? "honey_lamp" : "royal_jelly_block" : "honeycomb_wall" : stone(WAX, x, y, z) : y > roof ? h < 6 && y > -7 && h < 4.5 ? AIR : t * t < 1.2 || Math.abs(t) > h * .577 - .8 ? OAK : hash(x, y, z) < .04 ? "honey_lamp" : "minecraft:honeycomb_block" : AIR); } }
		// two towers carry the stairs
		for (int k = -1; k <= 1; k += 2) { int cx = 25 * k; for (int y = F - 1; y < 0; y++) for (int x = -7; x <= 7; x++) for (int z = -7; z <= 7; z++) { double h = hexa(x, z); if (h > 7) continue; s(cx + x, y, z, h > 5.7 || y == F - 1 || y > F + 6 ? y == F + 3 && h > 5.7 ? "chiseled_honey" : stone(WAX, cx + x, y, z) : AIR); }
			spiral(cx, 0, F, 21, 2.1, WAX, "polished_honey", "honey_pillar", "honey_lamp"); for (int f : new int[] {F, 1, 11, 21}) { int c = mod(f - F, 8); double an = (c + .5) * Math.PI / 4; for (double r = 1.6; r <= 4; r += .3) for (int y = f; y <= f + 2; y++) { int x = (int) Math.round(Math.cos(an) * r), z = (int) Math.round(Math.sin(an) * r); if (Math.hypot(x, z) > 2.4) { s(cx + x, y, z, AIR); int zz = Math.abs(Math.cos(an)) > .5 ? z + 1 : z, xx = Math.abs(Math.cos(an)) > .5 ? x : x + 1; if (Math.hypot(xx, zz) > 2.4 && Math.hypot(xx, zz) < 4) s(cx + xx, y, zz, AIR); } } } }
		for (int k = 0; k < 6; k++) { double an = k * Math.PI / 3 + Math.PI / 6; int cx = (int) Math.round(Math.cos(an) * 13), cz = (int) Math.round(Math.sin(an) * 13); for (int y = F; y <= -6; y++) for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) { double r = Math.hypot(x, z), w = y == F || y > -9 ? 2.3 : y == F + 1 || y > -10 ? 1.6 : 1.1; if (r <= w) s(cx + x, y, cz + z, y == F || y == -9 ? GOLD : y == F + 5 ? "chiseled_honey" : r < .5 ? "honey_lamp" : r > 1.3 ? COP : OAK); } }
		for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) { double h = hexa(x, z); if (h <= 5) s(x, F, z, h > 4 ? "honey_brick_slab" : h > 3 && mod(x + z, 3) == 0 ? "honey_lamp" : GOLD); if (h <= 3) s(x, F + 1, z, h > 2 ? "honey_brick_slab" : "chiseled_honey"); } s(0, F + 2, 0, "altar[boss=14]");
		for (int k = -1; k <= 1; k += 2) for (int x = 15; x <= 21; x++) for (int z = -1; z <= 1; z++) for (int y = F; y <= F + 3; y++) s(x * k, y, z, AIR); for (int k = -1; k <= 1; k += 2) for (int x = 15; x <= 21; x++) for (int z = -1; z <= 1; z++) s(x * k, F - 1, z, "honey_tiles");
	}

	// ------------------------------------------------------------------ 1.2: the Drowned Observatory: domes of glass on the floor of the sea, dry inside, and a flooded hall of columns under them
	private static final String[] SEA = {"minecraft:prismarine_bricks", "minecraft:prismarine", "minecraft:dark_prismarine", "minecraft:dark_prismarine"};
	private static final String LANT = "minecraft:sea_lantern", DP = "minecraft:dark_prismarine";
	/** Ways out of a winding stair: at each floor a gap in its wall where the step comes up. */
	private void doors(int cx, int cz, int base, double far, int... floors) {
		for (int f : floors) { double an = (mod(f - base, 8) + .5) * Math.PI / 4; for (double r = 1.6; r <= far; r += .3) for (double w = -.6; w <= .7; w += .6) for (int y = f; y <= f + 2; y++) { int x = (int) Math.round(Math.cos(an) * r - Math.sin(an) * w), z = (int) Math.round(Math.sin(an) * r + Math.cos(an) * w); if (Math.hypot(x, z) > 2.5) s(cx + x, y, cz + z, AIR); } }
	}
	/** A dome of ribs and glass over a dry floor. */
	private void bell(int cx, int cz, double R, int wall, int ribs) {
		int Q = (int) Math.ceil(R + 2); for (int x = -Q; x <= Q; x++) for (int z = -Q; z <= Q; z++) { double r = Math.hypot(x, z), an = Math.atan2(z, x); if (r > R + 1.2) continue; for (int y = -6; y <= wall + R + 1; y++) {
			double d = y <= wall ? r : Math.sqrt(r * r + (y - wall) * (y - wall)); if (d > R + (y <= 1 ? 1.2 : .2)) continue; double seg = Math.abs(Math.IEEEremainder(an, 2 * Math.PI / ribs)) * Math.max(r, 1); boolean rib = seg < .75 || r < 1.6 && y > wall;
			s(cx + x, y, cz + z, y < 0 ? stone(SEA, cx + x, y, cz + z) : d <= R - 1.1 ? y == 0 ? r < 2 ? LANT : mod((int) Math.floor(r), 5) == 0 ? CUB : rib && r > 3 ? DP : "minecraft:prismarine_bricks" : AIR : y <= 1 ? DP : y == wall ? CU : rib ? y > wall ? CUB : DP : y > 1 && (y > wall || seg > 1.4) ? mod((int) (an * 9) + y, 7) == 0 ? "minecraft:light_blue_stained_glass" : "minecraft:cyan_stained_glass" : stone(SEA, cx + x, y, cz + z)); } }
		s(cx, (int) (wall + R) + 1, cz, LANT);
	}
	private void sunken() {
		final int F = -22; bell(0, 0, 16, 5, 12); int[][] D = {{30, 0}, {-30, 0}, {0, 30}, {0, -30}}; for (int[] d : D) bell(d[0], d[1], 9, 3, 8);
		// glass tunnels
		for (int k = 0; k < 4; k++) for (int v = 13; v <= 23; v++) for (int u = -3; u <= 3; u++) for (int y = -2; y <= 5; y++) { double r = Math.hypot(u, y < 2 ? 0 : (y - 2) * 1.05); if (r > 3.3) continue; boolean in = Math.abs(u) <= 2 && y >= 1 && r < 2.6; int x = D[k][0] == 0 ? u : v * Integer.signum(D[k][0]), z = D[k][0] == 0 ? v * Integer.signum(D[k][1]) : u; if (!in && AIR.equals(at(x, y, z))) continue; s(x, y, z, in ? AIR : y < 0 ? DP : y == 0 ? u == 0 ? CUB : "minecraft:prismarine_bricks" : mod(v, 3) == 0 ? CUB : "minecraft:cyan_stained_glass"); }
		// the way in: a trench outside, a passage under the wall, a pool in the southern dome
		for (int x = -3; x <= 3; x++) for (int z = 26; z <= 49; z++) for (int y = -7; y <= 1; y++) { boolean pool = Math.abs(x) <= 2 && z >= 28 && z <= 32, pass = Math.abs(x) <= 1 && y >= -5 && y <= -3 && z <= 42 && z >= 28, pit = z > 40 && z < 49 && Math.abs(x) < 3 && y > -6; if (z < 41 && y > 0) continue; if (pool && y > -6 && y <= 0 || pass || pit) s(x, y, z, "minecraft:water"); else if (y <= 0 && (z > 39 || y < 0 || pool == false && Math.abs(x) <= 3 && z >= 27 && z <= 33)) s(x, y, z, y == 0 && z < 40 ? CUB : stone(SEA, x, y, z)); }
		// the great orrery of brass under the middle dome
		for (int y = 1; y <= 9; y++) s(0, y, 0, y < 3 ? DP : y == 9 ? LANT : CUB); for (int q = 0; q < 3; q++) { double R = 4 + q * 1.7; for (double an = 0; an < 6.28; an += .08) { int x = (int) Math.round(Math.cos(an) * R), z = (int) Math.round(Math.sin(an) * R), y = 9 + (int) Math.round(Math.sin(an + q * 2.1) * (2 + q)); if (AIR.equals(at(x, y, z))) s(x, y, z, GOLD); } int x = (int) Math.round(Math.cos(q * 2.) * R), z = (int) Math.round(Math.sin(q * 2.) * R); s(x, 9 + (int) Math.round(Math.sin(q * 4.1) * (2 + q)), z, q == 1 ? "honey_lamp" : LANT); }
		for (int i = 0; i < 12; i++) { double an = i * Math.PI / 6 + .26; column((int) Math.round(Math.cos(an) * 11.6), (int) Math.round(Math.sin(an) * 11.6), 1, 7, "minecraft:prismarine_bricks", CUB, "minecraft:dark_prismarine"); }
		// down: two stairs, passages, the hall
		for (int k = -1; k <= 1; k += 2) { int cx = 30 * k; for (int y = F - 2; y < 0; y++) for (int x = -6; x <= 6; x++) for (int z = -6; z <= 6; z++) if (Math.hypot(x, z) < 6.3) s(cx + x, y, z, Math.hypot(x, z) < 5 && y >= F && y < F + 5 ? AIR : stone(SEA, cx + x, y, z)); spiral(cx, 0, F, 1, 2.2, SEA, DP, CUB, LANT); doors(cx, 0, F, 4.6, F, 1); }
		for (int x = -24; x <= 24; x++) for (int z = -24; z <= 24; z++) { double r = Math.hypot(x, z), an = Math.atan2(z, x); if (r > 23.2) continue; boolean moat = r > 12.4 && r < 18.4 && Math.abs(z) > 1; for (int y = F - 4; y <= -6; y++) { double roof = -9 + Math.sqrt(Math.max(0, 1 - r * r / 520.)) * 3 - (r > 18 ? 2 : 0); boolean wall = r > 21.6; s(x, y, z, y < F ? y == F - 1 ? moat ? "minecraft:water" : mod((int) Math.floor(r), 4) == 0 ? CUB : mod((int) (an * 12 / Math.PI + 24), 2) == 0 ? DP : "minecraft:prismarine_bricks" : y == F - 2 && moat ? "minecraft:water" : moat && y == F - 3 && hash(x, 1, z) < .08 ? LANT : stone(SEA, x, y, z) : wall ? y == F + 4 ? CUB : mod((int) Math.round(an * 24 / Math.PI), 4) == 0 && y < F + 9 ? DP : y > F && y < F + 4 && mod((int) Math.round(an * 24 / Math.PI), 4) == 2 ? LANT : stone(SEA, x, y, z) : y > roof ? Math.abs(Math.IEEEremainder(an, Math.PI / 6)) * r < .8 ? CUB : stone(SEA, x, y, z) : AIR); } }
		for (int i = 0; i < 12; i++) { double an = i * Math.PI / 6 + Math.PI / 12; int x = (int) Math.round(Math.cos(an) * 19.6), z = (int) Math.round(Math.sin(an) * 19.6); if (Math.abs(z) < 3) continue; for (int y = F; y <= -10; y++) for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) if (Math.abs(a) + Math.abs(b) < 2) s(x + a, y, z + b, y == F || y > -12 ? CUB : y == F + 5 ? LANT : "minecraft:prismarine_bricks"); }
		for (int k = -1; k <= 1; k += 2) for (int x = 20; x <= 27; x++) for (int z = -2; z <= 2; z++) for (int y = F - 1; y <= F + 4; y++) { if (Math.hypot(x - 30, z) < 3.6) continue; boolean in = Math.abs(z) < 2 && y >= F && y < F + 4; s(x * k, y, z, in ? AIR : y == F - 1 ? CUB : stone(SEA, x, y, z)); }
		for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) { double r = Math.hypot(x, z); if (r < 4.5) s(x, F, z, r > 3.4 ? "minecraft:dark_prismarine_slab" : r < 1.5 ? LANT : CU); } s(0, F + 1, 0, "altar[boss=15]");
		for (int k = -1; k <= 1; k += 2) for (int z = 14; z <= 17; z++) for (int x = -1; x <= 1; x++) s(x, F - 1, z * k, CUB);
		for (int[] d : D) for (int i = 0; i < 8; i++) { double an = i * Math.PI / 4 + .39; int x = d[0] + (int) Math.round(Math.cos(an) * 6), z = d[1] + (int) Math.round(Math.sin(an) * 6); if (!"minecraft:water".equals(at(x, 0, z)) && at(x, 0, z) != null) s(x, 0, z, LANT); }
	}

	// ------------------------------------------------------------------ the Lantern Mine: a winding house, a shaft, a cave full of lamps nobody lights any more
	private static final String[] ORE = {"minecraft:deepslate", "minecraft:tuff", "minecraft:cobbled_deepslate", "minecraft:deepslate"};
	private static final String SPR = "minecraft:spruce_planks", BEA = "minecraft:stripped_spruce_log", LTN = "minecraft:lantern[hanging=true]";
	private String wild(int x, int y, int z) { double h = hash(x, y, z); return h < .006 ? "minecraft:deepslate_gold_ore" : h < .016 ? "deepslate_arachnite_ore" : h < .022 ? "minecraft:deepslate_diamond_ore" : h < .05 ? "amber_fossil" : stone(ORE, x, y, z); }
	private void frame(int cx, int cz, boolean alongX, int y, int w, int h) { for (int q = -w; q <= w; q += 2 * w) for (int i = 0; i < h; i++) s(cx + (alongX ? 0 : q), y + i, cz + (alongX ? q : 0), BEA); for (int q = -w; q <= w; q++) s(cx + (alongX ? 0 : q), y + h, cz + (alongX ? q : 0), BEA + (alongX ? "[axis=z]" : "[axis=x]")); s(cx, y + h - 1, cz, LTN); }
	private void lanternmine() {
		final int F = -30, CZ1 = -34;
		// the yard and the winding house
		for (int x = -14; x <= 14; x++) for (int z = -13; z <= 21; z++) { double r = Math.max(Math.abs(x) - 11, Math.abs(z - 4) - 14); if (r > 2 + hash(x, 0, z)) continue; for (int y = -4; y < 0; y++) s(x, y, z, "minecraft:coarse_dirt"); s(x, 0, z, Math.abs(x) < 2 && z > 6 ? "minecraft:gravel" : hash(x, 1, z) < .3 ? "minecraft:coarse_dirt" : hash(x, 1, z) < .5 ? "minecraft:gravel" : "minecraft:podzol"); for (int y = 1; y <= 7; y++) s(x, y, z, AIR); }
		String[] cob = {"minecraft:stone_bricks", "minecraft:cobblestone", "minecraft:mossy_stone_bricks", "minecraft:cobblestone"};
		for (int x = -8; x <= 8; x++) for (int z = -8; z <= 8; z++) { int a = Math.abs(x), b = Math.abs(z); boolean wall = a == 8 || b == 8, post = wall && (a == 8 && mod(z, 4) == 0 || b == 8 && mod(x, 4) == 0); for (int y = -4; y <= 9; y++) s(x, y, z, y < 0 ? stone(cob, x, y, z) : y == 0 ? mod(x + z, 2) == 0 ? "minecraft:polished_andesite" : "minecraft:stone_bricks" : !wall ? AIR : y <= 3 ? stone(cob, x, y, z) : post || y == 9 || y == 4 ? BEA : y > 5 && y < 8 && !post ? "minecraft:orange_stained_glass_pane" : SPR); if (a <= 2 && z == 8) for (int y = 1; y <= 4 - (a == 2 ? 1 : 0); y++) s(x, y, z, AIR); }
		for (int i = 0; i <= 9; i++) for (int z = -9; z <= 9; z++) for (int k = -1; k <= 1; k += 2) { int x = (9 - i) * k; if (i == 9 && k > 0) break; s(x, 10 + i, z, i == 9 ? "minecraft:deepslate_tile_slab" : stair("minecraft:deepslate_tile", k > 0 ? "west" : "east")); if (Math.abs(z) == 8) for (int y = 10; y < 10 + i; y++) s(x, y, z, SPR); else if (Math.abs(z) < 8) for (int y = 10; y < 10 + i; y++) if (at(x, y, z) == null) s(x, y, z, AIR); }
		for (int an = 0; an < 48; an++) { double q = an * Math.PI / 24; s((int) Math.round(Math.cos(q) * 3.4), 12 + (int) Math.round(Math.sin(q) * 3.4), 0, "minecraft:waxed_weathered_copper"); if (an % 8 == 0) for (double r = 0; r < 3; r += .5) s((int) Math.round(Math.cos(q) * r), 12 + (int) Math.round(Math.sin(q) * r), 0, BEA); } for (int x = -7; x <= 7; x++) s(x, 9, 0, BEA + "[axis=x]"); s(0, 12, -1, BEA + "[axis=z]"); s(0, 12, 1, BEA + "[axis=z]");
		for (int k = -1; k <= 1; k += 2) { s(6 * k, 5, 5, "minecraft:lantern"); s(6 * k, 4, 5, BEA); for (int y = 1; y < 4; y++) s(6 * k, y, 5, BEA); for (int y = 1; y <= 4; y++) s(4 * k, y, 14, y == 4 ? "formic_lamp" : BEA); s(9 * k, 1, 15, "old_crate[facing=south]"); s(10 * k, 1, 13, "minecraft:barrel"); }
		// the headframe over the ridge, its wheel in the open, a chimney, two lean-to sheds and a porch
		for (int k = -1; k <= 1; k += 2) for (int m = -1; m <= 1; m += 2) { for (int y = 12; y <= 30; y++) { int w = y < 20 ? 4 : y < 26 ? 3 : 2; s(w * k, y, w * m, BEA); if (y == 20 || y == 26) s((w + 1) * k, y, (w + 1) * m, BEA); } }
		for (int y : new int[] {19, 25, 30}) { int w = y < 20 ? 4 : y < 26 ? 3 : 2; for (int q = -w; q <= w; q++) for (int k = -1; k <= 1; k += 2) { s(q, y, w * k, BEA + "[axis=x]"); s(w * k, y, q, BEA + "[axis=z]"); } }
		for (int y = 21; y <= 24; y++) for (int k = -1; k <= 1; k += 2) { int q = y - 23; s(q, y, 3 * k, "minecraft:spruce_fence"); s(3 * k, y, q, "minecraft:spruce_fence"); }
		for (int an = 0; an < 64; an++) { double q = an * Math.PI / 32; s((int) Math.round(Math.cos(q) * 5.4), 32 + (int) Math.round(Math.sin(q) * 5.4), 0, an % 8 < 4 ? "minecraft:waxed_weathered_copper" : "minecraft:waxed_exposed_copper"); if (an % 8 == 0) for (double r = 0; r < 5; r += .5) s((int) Math.round(Math.cos(q) * r), 32 + (int) Math.round(Math.sin(q) * r), 0, r < 1 ? "minecraft:shroomlight" : BEA); }
		for (int k = -1; k <= 1; k += 2) { s(0, 31, k, BEA + "[axis=z]"); s(0, 32, k, BEA + "[axis=z]"); s(0, 31, 2 * k, BEA); s(2 * k, 29, 2, LTN); s(2 * k, 29, -2, LTN); }
		for (int y = 1; y <= 24; y++) for (int x = 5; x <= 7; x++) for (int z = -11; z <= -9; z++) s(x, y, z, y == 24 ? x == 6 && z == -10 ? "minecraft:campfire" : "minecraft:cobblestone_wall" : x == 6 && z == -10 && y > 20 ? AIR : stone(cob, x, y, z));
		for (int k = -1; k <= 1; k += 2) for (int x = 9; x <= 12; x++) for (int z = -7; z <= 5; z++) { int top = 6 - (x - 9) / 2; boolean edge = x == 12 || z == -7 || z == 5; s(x * k, 0, z, "minecraft:spruce_planks"); for (int y = 1; y < top; y++) s(x * k, y, z, edge ? mod(z + 7, 4) == 0 && (x == 12 || z == -7 || z == 5) ? BEA : y < 2 ? stone(cob, x, y, z) : y == 3 && x == 12 ? "minecraft:orange_stained_glass_pane" : SPR : AIR); s(x * k, top, z, "minecraft:deepslate_tile_slab" + ((x - 9) % 2 == 0 ? "[type=top]" : "")); if (!edge && x == 10 && z == -1) s(x * k, top - 1, z, LTN); if (z == -5 && x < 12) s(x * k, 1, z, "minecraft:barrel"); if (z == 3 && x == 11) s(x * k, 1, z, "minecraft:blast_furnace"); if (z == 3 && x == 10) s(x * k, 1, z, "minecraft:anvil"); }
		for (int k = -1; k <= 1; k += 2) for (int z = -1; z <= 0; z++) for (int y = 1; y <= 2; y++) s(8 * k, y, z, AIR);
		for (int x = -3; x <= 3; x++) for (int z = 9; z <= 12; z++) { s(x, 5, z, z == 12 ? "minecraft:deepslate_tile_slab" : "minecraft:deepslate_tile_slab[type=top]"); if (Math.abs(x) == 3 && z == 11) for (int y = 1; y < 5; y++) s(x, y, z, BEA); } s(0, 4, 11, LTN);
		spiral(0, 0, F, 1, 3.6, new String[] {"minecraft:deepslate_bricks", "minecraft:deepslate_tiles", "minecraft:cracked_deepslate_bricks", "minecraft:deepslate_bricks"}, "minecraft:spruce_planks", BEA, "minecraft:shroomlight"); doors(0, 0, F, 6, 1);
		for (int y = 5; y <= 8; y++) for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) if (Math.hypot(x, z) < 5.2 && !(x == 0 && z == 0)) s(x, y, z, AIR); for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) { double r = Math.hypot(x, z); if (r > 4 && r < 5.3) for (int y = 2; y <= 4; y++) if (!AIR.equals(at(x, y, z))) s(x, y, z, y == 2 ? "minecraft:iron_bars" : AIR); }
		// the cave
		for (int x = -36; x <= 36; x++) for (int z = CZ1 - 28; z <= CZ1 + 28; z++) { double n = soft(x * .13, 4, z * .13), r = Math.sqrt(Math.pow(x / 30., 2) + Math.pow((z - CZ1) / 25., 2)) + (n - .5) * .22; if (r > 1.12) continue; double top = F + 5 + 19 * Math.sqrt(Math.max(0, 1 - r * r)) + (soft(x * .3, 9, z * .3) - .5) * 4; double floor = F - 1 + Math.max(0, r - .72) * 14 + (r > .5 ? soft(x * .2, 2, z * .2) * 1.2 : 0);
			for (int y = F - 5; y <= -3; y++) { boolean in = r < 1 && y > floor && y < top; if (y > top + 3 || y < floor - 4) continue; s(x, y, z, in ? AIR : y <= floor && y > floor - 1 ? r < .5 ? hash(x, 2, z) < .4 ? "minecraft:gravel" : "minecraft:tuff" : hash(x, 2, z) < .22 ? "minecraft:moss_block" : wild(x, y, z) : wild(x, y, z)); }
			if (r < .96) { double h = hash(x, 77, z); int t = (int) Math.floor(top - .01); while (t > F && !AIR.equals(at(x, t, z))) t--; if (h < .02 && top - floor > 7) { int len = 2 + (int) (h * 200); for (int i = 0; i < len; i++) s(x, t - i, z, i == len - 1 ? hash(z, 3, x) < .5 ? "formic_lamp" : "minecraft:shroomlight" : "minecraft:chain"); } else if (h > .985) for (int i = 0; i < 3 + (h > .993 ? 2 : 0); i++) s(x, t - i, z, i < 2 ? "minecraft:tuff" : "minecraft:tuff_wall"); } }
		// passage from the shaft
		for (int z = -14; z <= 2; z++) for (int x = -3; x <= 3; x++) for (int y = F - 1; y <= F + 5; y++) { if (Math.hypot(x, z) < 5.1 && !(z < -3 && Math.abs(x) < 2 && y >= F && y < F + 3)) continue; boolean in = Math.abs(x) < 2 && y >= F && y < F + 4; if (z > -4) continue; if (!in && AIR.equals(at(x, y, z))) continue; s(x, y, z, in ? AIR : y == F - 1 ? x == 0 ? SPR : "minecraft:gravel" : wild(x, y, z)); } doors(0, 0, F, 5, F); for (double an = -Math.PI / 2; an < Math.PI / 8 + .1; an += .08) for (double r = 5; r <= 7; r += .5) for (int y = F; y <= F + 2; y++) { int x = (int) Math.round(Math.cos(an) * r), z = (int) Math.round(Math.sin(an) * r); s(x, y, z, AIR); if (y == F) s(x, F - 1, z, SPR); } for (int y = F; y <= F + 2; y++) for (int z = -6; z <= -4; z++) for (int x = -1; x <= 1; x++) if (z < -5) s(x, y, z, AIR);
		for (int z = -9; z >= -14; z -= 4) frame(0, z, false, F, 2, 3);
		// rails round the turntable, props, two side galleries
		for (double an = 0; an < 6.28; an += .03) { int x = (int) Math.round(Math.cos(an) * 15), z = CZ1 + (int) Math.round(Math.sin(an) * 12); int y = F + 3; while (y > F - 3 && AIR.equals(at(x, y - 1, z))) y--; if (AIR.equals(at(x, y, z))) { s(x, y - 1, z, SPR); } } for (int i = 0; i < 8; i++) { double an = i * Math.PI / 4 + .4; int x = (int) Math.round(Math.cos(an) * 12), z = CZ1 + (int) Math.round(Math.sin(an) * 9.6); for (int y = F; y < F + 14 && AIR.equals(at(x, y, z)); y++) s(x, y, z, y == F + 4 ? "formic_lamp" : BEA); }
		for (int k = -1; k <= 1; k += 2) { for (int x = 24; x <= 42; x++) for (int z = CZ1 - 5; z <= CZ1 + 5; z++) for (int y = F - 1; y <= F + 6; y++) { boolean room = x > 32, in = room ? x < 42 && Math.abs(z - CZ1) < 5 && y >= F && y < F + 5 : Math.abs(z - CZ1) < 2 && y >= F && y < F + 4; if (!room && Math.abs(z - CZ1) > 2) continue; if (!in && AIR.equals(at(x * k, y, z))) continue; s(x * k, y, z, in ? AIR : y == F - 1 ? SPR : room ? y == F + 5 ? BEA : stone(new String[] {"minecraft:deepslate_bricks", "minecraft:deepslate_tiles", "minecraft:cracked_deepslate_bricks", "minecraft:polished_deepslate"}, x, y, z) : wild(x, y, z)); } for (int x = 26; x <= 32; x += 3) frame(x * k, CZ1, true, F, 2, 3); s(37 * k, F + 4, CZ1, LTN); }
		for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) { double r = Math.hypot(x, z); if (r < 5.4) { s(x, F - 1, CZ1 + z, r > 4.4 ? "minecraft:waxed_weathered_copper" : r < 1.5 ? "minecraft:shroomlight" : Math.abs(x) < 1 || Math.abs(z) < 1 ? "minecraft:waxed_weathered_copper" : SPR); for (int y = F; y < F + 6; y++) s(x, y, CZ1 + z, AIR); } } s(0, F, CZ1, "altar[boss=16]");
	}

	// ------------------------------------------------------------------ the Dry Viaduct: a walled river without water, galleries in its banks, bridges, a round pump house at the end
	private static final String[] BONEY = {"fossil_bricks", "minecraft:bricks", "cracked_fossil_bricks", "minecraft:mud_bricks"};
	private void viaduct() {
		final int F = -14, G = -7;
		for (int z = -34; z <= 42; z++) for (int x = -20; x <= 20; x++) { int a = Math.abs(x), t = mod(z, 7); // t 3: the middle of an arch, 0: a pier
			for (int y = F - 3; y <= 9; y++) { String b; if (y > 1) { if (a <= 20) s(x, y, z, AIR); continue; }
				if (a <= 9) b = y < F ? y == F - 1 ? hash(x, 1, z) < .5 ? "minecraft:gravel" : hash(x, 2, z) < .4 ? "bone_gravel" : "minecraft:coarse_dirt" : "minecraft:packed_mud" : AIR;
				else { int base = y >= G ? G : F, h = y - base; boolean slab = y == F - 1 || y == G - 1 || y == 0; if (y < F - 1 || a >= 19) b = stone(BONEY, x, y, z); else if (y == 1) b = a == 10 ? t == 0 ? "polished_fossil" : "fossil_brick_wall" : AIR; else if (slab) b = a == 10 ? "polished_fossil" : y == 0 ? mod(x + z, 5) == 0 ? "fossil_cobble" : "minecraft:bricks" : mod(x + z, 2) == 0 ? "fossil_bricks" : "minecraft:mud_bricks"; else if (a <= 11) { double ar = 3.3 + (t == 0 ? -9 : t == 1 || t == 6 ? 0 : t == 2 || t == 5 ? 1.2 : 1.7); b = t == 0 ? h == 5 || h == 0 ? "chiseled_fossil" : "fossil_pillar" : h > ar ? h == 5 ? "minecraft:bricks" : stone(BONEY, x, y, z) : h == 0 && y >= G && a == 10 ? "fossil_brick_wall" : AIR; } else b = t == 0 && a == 18 ? "fossil_pillar" : h == 5 && t == 0 ? "minecraft:stripped_dark_oak_log[axis=x]" : AIR; }
				s(x, y, z, b); } }
		// the river of bones: ribs over the bed, a spine along it
		for (int z = -26; z <= 26; z += 9) { double R = 7.6 - Math.abs(z) * .05; for (double an = .25; an < 2.9; an += .04) { int x = (int) Math.round(Math.cos(an) * R), y = F + (int) Math.round(Math.sin(an) * 9.4) - 1; if (y >= F - 1 && !(an > 1.3 && an < 1.86 && mod(z, 18) != 1)) { s(x, y, z, "minecraft:bone_block"); if (Math.sin(an) < .6) s(x, y, z + 1, "minecraft:bone_block"); } } }
		for (int z = -28; z <= 30; z++) if (mod(z, 3) != 0) { s(3, F, z, "minecraft:bone_block[axis=z]"); if (mod(z, 6) == 1) { s(3, F + 1, z, "minecraft:bone_block"); s(2, F, z, "minecraft:bone_block[axis=x]"); s(4, F, z, "minecraft:bone_block[axis=x]"); } }
		// bridges and stairs between the storeys
		for (int c : new int[] {-20, 5, 28}) { for (int x = -10; x <= 10; x++) for (int z = c - 2; z <= c + 2; z++) { boolean rim = Math.abs(z - c) == 2; s(x, 0, z, rim ? "polished_fossil" : "minecraft:bricks"); s(x, 1, z, rim ? mod(x, 5) == 0 ? "husk_lamp" : "fossil_brick_wall" : AIR); double ar = -1.5 - 5 * (1 - Math.sqrt(Math.max(0, 1 - Math.pow(x / 9.6, 2)))) ; for (int y = -1; y >= F + 3; y--) if (y > ar) s(x, y, z, stone(BONEY, x, y, z)); } for (int k = -1; k <= 1; k += 2) for (int z = c - 1; z <= c + 1; z++) s(10 * k, 1, z, AIR); }
		for (int k = -1; k <= 1; k += 2) { stairs(k, 14, 38, F, G); stairs(k, 14, 16, G, 0); stairs(k, 14, -8, F, G); }
		// the way down at the southern end
		for (int z = 39; z <= 55; z++) for (int x = -9; x <= 9; x++) { int a = Math.abs(x), step = Math.min(0, -(54 - z)); if (z > 54) step = 0; if (a > 7) { for (int y = F - 2; y <= 1; y++) if (z > 42 || a > 9) s(x, y, z, y == 1 ? "fossil_brick_wall" : stone(BONEY, x, y, z)); continue; } int f = Math.max(F, step); for (int y = F - 2; y <= 8; y++) s(x, y, z, y < f ? stone(BONEY, x, y, z) : y == f && f > F && z < 55 ? stair("fossil_brick", "south") : y == f && z == 55 ? "polished_fossil" : AIR); }
		for (int k = -1; k <= 1; k += 2) for (int y = -2; y <= 10; y++) for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) s(10 * k + x, y, 53 + z, y == 10 ? x == 0 && z == 0 ? "husk_lamp" : "fossil_brick_slab" : y == 9 || y == 2 ? "chiseled_fossil" : stone(BONEY, x, y, z)); for (int x = -9; x <= 9; x++) for (int y = 6; y <= 9; y++) { double ar = 5.5 + 3 * Math.sqrt(Math.max(0, 1 - Math.pow(x / 9., 2))); if (y > ar - 1.2 && y <= ar + .8) for (int z = 52; z <= 54; z++) s(x, y, z, x == 0 ? "chiseled_fossil" : "polished_fossil"); }
		// the pump house
		int C = -44; for (int x = -20; x <= 20; x++) for (int z = C - 18; z <= C + 18; z++) { double r = Math.hypot(x, z - C), an = Math.atan2(z - C, x); if (r > 18.3) continue; int sg = mod((int) Math.round(an * 24 / Math.PI), 4);
			for (int y = F - 3; y <= 24; y++) { double dome = 6 + 16 * Math.sqrt(Math.max(0, 1 - r * r / 320.)); if (y > dome + .5) continue; boolean wall = r > 16.4, shell = wall || y > 6 && y > dome - 1.6; String b = y < F ? y == F - 1 ? r < 3 ? "husk_lamp" : mod((int) Math.floor(r), 4) == 0 ? "polished_fossil" : mod((int) (an * 12 / Math.PI + 24) + (int) (r / 4), 2) == 0 ? "minecraft:bricks" : "fossil_bricks" : "minecraft:packed_mud" : !shell ? AIR : wall && y <= 6 ? y == -1 || y == 6 ? "chiseled_fossil" : sg == 0 ? "fossil_pillar" : sg == 2 && y > 1 && y < 5 ? "minecraft:orange_stained_glass" : sg == 2 && y > F + 2 && y < F + 6 ? "husk_lamp" : stone(BONEY, x, y, z) : Math.abs(Math.IEEEremainder(an, Math.PI / 6)) * r < .8 || r < 2 ? "minecraft:waxed_exposed_copper" : "minecraft:waxed_exposed_cut_copper"; s(x, y, z, b); } }
		for (int x = -4; x <= 4; x++) for (int z = -30; z <= -26; z++) for (int y = F; y <= F + 7; y++) { double ar = F + 4 + ogive(Math.abs(x), 4.4, 5) * .8; if (y <= ar) s(x, y, z, AIR); else if (z <= -27) s(x, y, z, y > ar + 1 ? stone(BONEY, x, y, z) : "polished_fossil"); } for (int x = -10; x <= 10; x++) for (int y = F; y <= 0; y++) if (Math.abs(x) > 4 || y > F + 7) for (int z = -34; z <= -28; z++) if (Math.hypot(x, z - C) > 16.4 && AIR.equals(at(x, y, z))) s(x, y, z, stone(BONEY, x, y, z));
		for (int i = 0; i < 6; i++) { double an = i * Math.PI / 3 + Math.PI / 6; int x = (int) Math.round(Math.cos(an) * 11), z = C + (int) Math.round(Math.sin(an) * 11); for (int y = F; y <= 14; y++) for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) if (Math.abs(a) + Math.abs(b) < 2 && AIR.equals(at(x + a, y, z + b))) s(x + a, y, z + b, mod(y - F, 6) == 5 ? "minecraft:waxed_exposed_copper" : y == F + 3 ? "husk_lamp" : "minecraft:waxed_weathered_cut_copper"); }
		for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) { double r = Math.hypot(x, z); if (r < 4.6) s(x, F, C + z, r > 3.5 ? "fossil_brick_slab" : r < 1.5 ? "husk_lamp" : "polished_fossil"); } s(0, F + 1, C, "altar[boss=17]"); for (int y = 8; y < 21; y++) s(0, y, C, "minecraft:chain"); s(0, 7, C, "husk_lamp");
	}
	/** A straight stair in the gallery behind the arches, from one storey to the next. */
	private void stairs(int k, int x0, int z0, int a, int b) { for (int i = 0; i <= b - a; i++) for (int w = 0; w < 3; w++) { int z = z0 - i, x = (x0 + w) * k; for (int y = a; y < a + i; y++) s(x, y, z, "fossil_bricks"); s(x, a + i, z, i == b - a ? "fossil_bricks" : stair("fossil_brick", "north")); for (int y = a + i + 1; y <= a + i + 4; y++) s(x, y, z, AIR); if (i == b - a) s(x, b - 1 + 0, z, "fossil_bricks"); } for (int w = 0; w < 3; w++) { int x = (x0 + w) * k; s(x, b, z0 - (b - a), b == 0 ? "minecraft:bricks" : AIR); s(x, b - 1, z0 - (b - a), "fossil_bricks"); } }

	// ------------------------------------------------------------------ the Ember Bastion: a ring of towers over a lake of lava, bridges, a drum of black stone and an arena on its roof
	private static final String[] CIN = {"pyre_bricks", "minecraft:polished_blackstone_bricks", "cracked_pyre_bricks", "minecraft:blackstone"}, BLK = {"minecraft:polished_blackstone_bricks", "minecraft:blackstone", "minecraft:cracked_polished_blackstone_bricks", "minecraft:basalt"};
	private void pyrefort() {
		final int T = 25; for (int x = -41; x <= 41; x++) for (int z = -41; z <= 44; z++) { double r = Math.hypot(x, z), an = Math.atan2(z, x); if (r > 40.6 && !(Math.abs(x) < 6 && z > 0)) continue; double cap = r > 40.6 ? 9 : 9 + 34 * Math.sqrt(Math.max(0, 1 - Math.pow(r / 41, 2)));
			for (int y = -9; y <= 45; y++) { String b; if (y > cap) continue; boolean moat = r > 15.6 && r < 28.6;
				if (y < 0) b = moat ? y >= -5 && y <= -2 ? "minecraft:lava" : y == -1 ? AIR : "minecraft:blackstone" : stone(BLK, x, y, z); else if (y == 0) b = moat ? AIR : r > 33.6 ? hash(x, 0, z) < .5 ? "minecraft:basalt" : "minecraft:blackstone" : mod((int) Math.floor(r), 3) == 0 ? "polished_pyre" : "pyre_tiles";
				else b = AIR; s(x, y, z, b); }
			// curtain
			if (r > 28.6 && r < 33.6) { int sg = mod((int) Math.round(an * 48 / Math.PI), 4); for (int y = 1; y <= 13; y++) { boolean out = r > 32.2, in = r < 29.8; s(x, y, z, y == 11 ? "polished_pyre" : y > 11 ? out ? y == 12 || sg < 2 ? "minecraft:polished_blackstone_bricks" : AIR : in && y == 12 ? "minecraft:polished_blackstone_brick_wall" : AIR : out ? y == 8 ? "chiseled_pyre" : stone(CIN, x, y, z) : in ? sg == 0 ? "pyre_pillar" : y > 7 ? stone(CIN, x, y, z) : AIR : y == 10 && sg == 0 ? "minecraft:polished_basalt" : AIR); } } }
		for (int i = 0; i < 8; i++) { double an = i * Math.PI / 4 + Math.PI / 8; int cx = (int) Math.round(Math.cos(an) * 32), cz = (int) Math.round(Math.sin(an) * 32); for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) { double r = Math.hypot(x, z); if (r > 5.2) continue; for (int y = -6; y <= 26; y++) { double w = y > 19 ? 5.2 * (1 - (y - 19) / 8.) : y > 17 ? 5.2 : 4.6; if (r > w) continue; boolean skin = r > 3.4 || y > 19; boolean pass = y > 11 && y < 15 && Math.abs(Math.hypot(cx + x, cz + z) - 31) < 1.4; s(cx + x, y, cz + z, pass ? AIR : y == 11 && !skin ? "pyre_tiles" : !skin && y > 0 ? AIR : y > 19 ? hash(x, y, z) < .12 ? "hot_cinder" : "pyre_bricks" : y == 18 || y == 4 ? "polished_pyre" : y > 13 && y < 17 && (x == 0 || z == 0) ? "pyre_lamp" : stone(BLK, cx + x, y, cz + z)); } } s(cx, 27, cz, "pyre_lamp"); }
		// gates and bridges
		for (int k = 0; k < 4; k++) for (int v = 13; v <= 36; v++) for (int u = -3; u <= 3; u++) { if (v > 28 && k != 0) continue; if (k > 0 && v > 29) continue; int x = k == 0 ? u : k == 1 ? -u : k == 2 ? v : -v, z = k == 0 ? v : k == 1 ? -v : u; int a = Math.abs(u); s(x, 0, z, a == 3 ? "polished_pyre" : a == 0 ? "minecraft:magma_block".equals("") ? "" : "pyre_tiles" : "minecraft:polished_blackstone_bricks"); s(x, -1, z, "minecraft:polished_blackstone_bricks"); if (mod(v, 5) == 0 && v < 28 && v > 16) for (int y = -6; y < -1; y++) if (a < 3) s(x, y, z, "minecraft:polished_blackstone_bricks"); if (a == 3 && v > 16 && v < 28) s(x, 1, z, mod(v, 4) == 0 ? "pyre_lamp" : "pyre_brick_wall"); if (a < 3) for (int y = 1; y <= 7; y++) if (v > 28 || y < 6) { double ar = 4 + ogive(a, 2.6, 4); s(x, y, z, y <= ar ? AIR : at(x, y, z)); } }
		for (int k = -1; k <= 1; k += 2) for (int y = -6; y <= 17; y++) for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) { double w = 2.6 - Math.max(0, y - 13) * .5; if (Math.hypot(x, z) < w) s(6 * k + x, y, 33 + z, y == 12 ? "polished_pyre" : y == 9 && z == 2 ? "pyre_lamp" : stone(BLK, x, y, z)); } for (int x = -5; x <= 5; x++) for (int y = 9; y <= 13; y++) for (int z = 32; z <= 34; z++) s(x, y, z, y == 13 ? mod(x, 2) == 0 ? "minecraft:polished_blackstone_bricks" : AIR : y == 11 ? "chiseled_pyre" : stone(CIN, x, y, z)); for (int z = 37; z <= 44; z++) for (int x = -3; x <= 3; x++) { s(x, 0, z, Math.abs(x) == 3 ? "polished_pyre" : "pyre_tiles"); for (int y = -4; y < 0; y++) s(x, y, z, "minecraft:blackstone"); for (int y = 1; y < 7; y++) s(x, y, z, AIR); }
		// the drum
		for (int x = -16; x <= 16; x++) for (int z = -16; z <= 16; z++) { double r = Math.hypot(x, z), an = Math.atan2(z, x); if (r > 16.4) continue; int sg = mod((int) Math.round(an * 24 / Math.PI), 6); boolean wall = r > 13.6; for (int y = -7; y <= T + 3; y++) { if (r > 15.4 && y > 1 && mod(y, 8) != 0) continue; int h = mod(y, 8); String b = y < 0 ? stone(BLK, x, y, z) : y > T - 1 ? wall ? y == T ? sg % 2 == 0 ? "pyre_lamp" : "minecraft:polished_blackstone_bricks" : y == T + 1 && sg % 2 == 0 ? "minecraft:polished_blackstone_brick_wall" : AIR : AIR : h == 0 ? wall ? "polished_pyre" : y == 24 ? mod((int) Math.floor(r), 4) == 0 ? "polished_pyre" : mod((int) (an * 12 / Math.PI + 24), 2) == 0 ? "pyre_tiles" : "minecraft:polished_blackstone_bricks" : mod(x, 4) == 0 || mod(z, 4) == 0 ? "minecraft:polished_basalt[axis=" + (mod(x, 4) == 0 ? "z" : "x") + "]" : "pyre_tiles" : !wall ? AIR : sg == 0 ? "pyre_pillar" : sg == 3 && h > 2 && h < 6 ? h == 5 ? "chiseled_pyre" : "minecraft:orange_stained_glass" : stone(CIN, x, y, z); s(x, y, z, b); } }
		for (int k = 0; k < 4; k++) for (int v = 12; v <= 16; v++) for (int u = -2; u <= 2; u++) for (int y = 1; y <= 5; y++) { int x = k == 0 ? u : k == 1 ? -u : k == 2 ? v : -v, z = k == 0 ? v : k == 1 ? -v : u; s(x, y, z, y <= 3 + (Math.abs(u) < 2 ? 1 : 0) ? AIR : "polished_pyre"); }
		for (int i = 0; i < 6; i++) { double an = i * Math.PI / 3 + .3; int x = (int) Math.round(Math.cos(an) * 8.4), z = (int) Math.round(Math.sin(an) * 8.4); if (z < -5) continue; for (int f = 1; f <= 17; f += 8) column(x, z, f, f + 6, "pyre_pillar", "chiseled_pyre", "pyre_brick"); }
		for (int f = 7; f <= 23; f += 8) for (int k = -1; k <= 1; k += 2) { s(5 * k, f, 2, "minecraft:chain"); s(5 * k, f - 1, 2, "pyre_lamp"); }
		spiral(0, -9, 1, 25, 2.2, BLK, "polished_pyre", "pyre_pillar", "pyre_lamp"); doors(0, -9, 1, 4.4, 1, 9, 17, 25); for (int y = 28; y <= 30; y++) for (int x = -4; x <= 4; x++) for (int z = -13; z <= -5; z++) if (Math.hypot(x, z + 9) < 3.9) s(x, y, z, y == 28 ? Math.hypot(x, z + 9) < 2.6 ? "polished_pyre" : "pyre_bricks" : y == 29 && Math.hypot(x, z + 9) > 2.8 ? "pyre_brick_wall" : y == 29 && x == 0 && z == -9 ? "pyre_lamp" : AIR);
		for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) { double r = Math.hypot(x, z); if (r < 3.5) s(x, T, 4 + z, r > 2.5 ? "pyre_brick_slab" : "polished_pyre"); } s(0, T + 1, 4, "altar[boss=18]");
	}

	// ------------------------------------------------------------------ the Court of the King: a causeway between pools, a gate with a sun, a yard the trees have taken, a stepped mountain with a throne inside
	private static final String[] JUN = {"minecraft:mossy_stone_bricks", "minecraft:stone_bricks", "minecraft:cracked_stone_bricks", "minecraft:mossy_cobblestone"}, SUN = {"minecraft:cut_sandstone", "minecraft:smooth_sandstone", "minecraft:chiseled_sandstone", "minecraft:sandstone"};
	private static final String JL = "minecraft:jungle_leaves[persistent=true]", CSB = "minecraft:chiseled_stone_bricks";
	private void pride() {
		for (int x = -30; x <= 30; x++) for (int z = -46; z <= 46; z++) { // the ground everything stands on
			int a = Math.abs(x); boolean way = z > 14 && a <= 15, yard = z <= 14 && z >= -13 && a <= 21, hall = z < -11 && z >= -44 && a <= 29; if (!way && !yard && !hall) continue; int up = z > 14 ? 14 : 24;
			for (int y = -8; y < 0; y++) s(x, y, z, stone(JUN, x, y, z)); if (!hall) for (int y = 1; y <= up; y++) s(x, y, z, AIR);
			if (way) { boolean pool = a >= 7 && a <= 13 && z < 43, rim = a == 6 || a == 14 || pool && z == 42;
				if (pool && !rim) { s(x, -3, z, hash(x, 3, z) < .4 ? "minecraft:clay" : "minecraft:gravel"); s(x, -2, z, "minecraft:water"); s(x, -1, z, "minecraft:water"); s(x, 0, z, hash(x, 5, z) < .12 ? "minecraft:lily_pad" : AIR); }
				else { s(x, 0, z, a <= 1 ? mod(z, 6) == 0 ? "minecraft:shroomlight" : SUN[1] : a <= 3 ? mod(x + z, 2) == 0 ? SUN[0] : SUN[3] : rim ? "minecraft:polished_andesite" : stone(JUN, x, 0, z)); if (rim && a == 14 && soft(x * .3, 1, z * .3) > .52) { s(x, 1, z, JL); if (hash(x, 7, z) < .4) s(x, 2, z, JL); } } }
			if (yard) { double r = Math.hypot(x, z), an = Math.atan2(z, x); int ray = mod((int) Math.round(an * 24 / Math.PI), 6); s(x, 0, z, r < 2.6 ? "minecraft:gold_block" : r < 4 ? SUN[2] : r < 13 ? ray < 2 ? SUN[1] : ray == 3 ? "minecraft:orange_terracotta" : SUN[0] : r < 14.2 ? CSB : soft(x * .2, 2, z * .2) > .6 ? "minecraft:moss_block" : stone(JUN, x, 0, z)); if (r > 15 && a < 17 && soft(x * .2, 2, z * .2) > .6 && hash(x, 4, z) < .35) s(x, 1, z, hash(x, 5, z) < .5 ? "minecraft:fern" : "minecraft:moss_carpet"); }
		}
		for (int k = -1; k <= 1; k += 2) for (int z = 20; z <= 42; z += 7) { int top = 5 + (int) (hash(k, 1, z) * 4); column(5 * k, z, 1, top, "minecraft:chiseled_sandstone", "minecraft:cut_sandstone", "minecraft:sandstone"); if (top > 6) s(5 * k, top + 1, z, "minecraft:lantern"); else s(5 * k, top + 1, z, JL); }
		// the gate: two leaning towers, the sun between them
		for (int x = -13; x <= 13; x++) for (int z = 13; z <= 18; z++) for (int y = 1; y <= 19; y++) { int a = Math.abs(x); double lean = y * .16; boolean tower = a >= 5 + lean * .2 && a <= 12 - lean && z >= 13 + lean * .4 && z <= 18 - lean * .4 && y <= 16, beam = a < 6 && y >= 9 && y <= 12 && z >= 14 && z <= 17; double disc = Math.hypot(x, y - 14.5);
			if (tower) s(x, y, z, y == 16 || y == 1 ? CSB : a == 8 && z == 18 && y > 3 && y < 14 ? mod(y, 3) == 0 ? "minecraft:gold_block" : SUN[2] : stone(JUN, x, y, z)); else if (beam) s(x, y, z, y == 9 ? SUN[2] : y == 12 ? CSB : stone(JUN, x, y, z)); else if (disc < 4.4 && z >= 15 && z <= 16 && y > 12) s(x, y, z, disc < 2 ? "minecraft:gold_block" : disc < 3.2 ? "minecraft:shroomlight" : SUN[1]); }
		for (int i = 0; i < 9; i++) { double an = Math.PI * i / 8; for (double q = 5; q < 7.6; q += .5) { int x = (int) Math.round(Math.cos(an) * q), y = 14 + (int) Math.round(Math.sin(an) * q); if (y > 12) s(x, y, 15, "minecraft:gold_block"); } }
		// the arcade round the yard: two storeys, eaten by time
		for (int k = -1; k <= 1; k += 2) for (int z = -12; z <= 13; z++) { double worn = z > -3 && k > 0 ? 11 : 11 - 9 * Math.max(0, soft(k * 9, 5, z * .17) - .42) * 2; int t = Math.abs(mod(z, 6) - 3); for (int a = 17; a <= 21; a++) for (int y = 1; y <= 11; y++) { if (y > worn) break; String b; boolean front = a == 17, back = a == 21;
				if (back) b = y == 6 || y == 11 ? CSB : t == 0 && y > 2 && y < 5 || t == 0 && y > 7 && y < 10 ? "minecraft:mossy_stone_brick_wall" : stone(JUN, a, y, z); else if (front) b = t == 3 ? y == 6 || y == 11 ? CSB : SUN[2] : y == 6 || y == 11 ? SUN[0] : y == 5 && t == 2 || y == 10 && t == 2 ? brow("minecraft:sandstone", mod(z, 6) < 3 ? "north" : "south") : y == 7 ? "minecraft:sandstone_wall" : AIR; else b = y == 6 ? "minecraft:jungle_planks" : AIR;
				s(a * k, y, z, b); } if (worn < 8 && t != 3) s(16 * k, 1, z, hash(k, 8, z) < .5 ? "minecraft:mossy_cobblestone" : AIR); }
		for (int i = 0; i <= 5; i++) for (int a = 18; a <= 20; a++) for (int k = -1; k <= 1; k += 2) { s(a * k, 1 + i, 12 - i, stair("minecraft:sandstone", "north")); for (int y = 2 + i; y <= 6; y++) s(a * k, y, 12 - i, AIR); }
		s(0, 1, 0, "altar[boss=19]");
		// the mountain in steps, and what is inside it
		for (int x = -30; x <= 30; x++) for (int z = -45; z <= -11; z++) for (int y = 0; y <= 34; y++) { int a = Math.abs(x), st = Math.max(0, y - 1) / 5, hx = 28 - 4 * st, za = -44 + 2 * st, zb = -12 - 3 * st; if (a > hx || z < za || z > zb || hx < 4) continue; boolean edge = a == hx || z == za || z == zb, brim = mod(y - 1, 5) == 4;
			double vault = 8 + Math.max(0, ogive(a, 9.6, 11)); boolean nave = a <= 9 && z <= -14 && z >= -41 && y >= 1 && y <= vault, side = a >= 13 && a <= 23 && z <= -18 && z >= -37 && y >= 1 && y <= 6 - (a == 13 || a == 23 ? 1 : 0), door = a > 9 && a < 13 && Math.abs(z + 27) <= 1 && y >= 1 && y <= 3, mouth = a <= 3 && z > -15 && y >= 1 && y <= 6 - (a == 3 ? 1 : 0); String b;
			if (nave || side || door || mouth) b = AIR; else if (y == 0) b = a <= 2 && z > -34 ? mod(z, 5) == 0 ? "minecraft:shroomlight" : "minecraft:red_terracotta" : a <= 9 ? mod(x + z, 2) == 0 ? SUN[0] : SUN[1] : a >= 13 && a <= 23 ? mod(x / 2 + z / 2, 2) == 0 ? "minecraft:jungle_planks" : "minecraft:stone_bricks" : stone(JUN, x, y, z);
			else if (z == zb && a <= 6 && a >= 4 && y <= 8) b = y == 8 ? CSB : SUN[2]; else if (z == zb && a <= 3 && y == 7) b = "minecraft:gold_block"; else if (edge && brim) b = CSB; else if (nave || a == 10 && z >= -41 && z <= -14 && y < 9) b = mod(z, 6) == 0 ? SUN[2] : y == 5 ? "minecraft:orange_terracotta" : SUN[0]; else b = stone(JUN, x, y, z);
			s(x, y, z, b); }
		for (int x = -28; x <= 28; x++) for (int z = -44; z <= -12; z++) for (int y = 5; y <= 30; y++) if (at(x, y, z) == null) { String u = at(x, y - 1, z); s(x, y, z, u != null && !AIR.equals(u) && !u.equals(JL) && soft(x * .22, y * .4, z * .22) > .60 ? JL : AIR); }
		for (int k = -1; k <= 1; k += 2) for (int z = -38; z <= -16; z += 6) { column(7 * k, z, 1, 8, "minecraft:cut_sandstone", "minecraft:chiseled_sandstone", "minecraft:sandstone"); if (z != -28) { s(4 * k, 9, z + 3, "minecraft:lantern[hanging=true]"); for (int y = 10; y <= 20 && AIR.equals(at(4 * k, y, z + 3)); y++) s(4 * k, y, z + 3, "minecraft:chain"); } }
		for (int st = 0; st < 4; st++) for (int x = -8; x <= 8; x++) for (int z = -41; z <= -34 - st; z++) if (AIR.equals(at(x, st + 1, z)) || st == 0 && Math.abs(x) < 7) { if (st == 3 && (Math.abs(x) > 3 || z > -38)) continue; s(x, st + 1, z, z == -34 - st ? stair("minecraft:smooth_sandstone", "north") : st == 3 ? "minecraft:gold_block" : SUN[1]); }
		for (int y = 5; y <= 9; y++) for (int x = -3; x <= 3; x++) if (Math.abs(x) + y < 11) s(x, y, -41, y == 9 || Math.abs(x) == 3 ? "minecraft:gold_block" : "minecraft:red_wool"); for (int k = -1; k <= 1; k += 2) { s(5 * k, 4, -39, "minecraft:bone_block"); s(5 * k, 5, -39, "minecraft:lantern"); }
		for (int k = -1; k <= 1; k += 2) for (int z = -34; z <= -20; z += 7) { s(18 * k, 6, z, "minecraft:lantern[hanging=true]"); }
		// two old trees that will not leave
		tree(-14, -7, 17, 6.4); tree(15, 6, 15, 5.6); tree(-24, -20, 26, 5);
	}
	private void tree(int cx, int cz, int h, double crown) {
		for (int y = -2; y <= h; y++) for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) { double r = Math.hypot(x, z), an = Math.atan2(z, x), w = 1.5 + (y < 5 ? (5 - y) * .55 * Math.max(0, Math.cos(an * 4 + cx)) : 0); if (r <= w) s(cx + x, y, cz + z, "minecraft:jungle_wood"); }
		int R = (int) Math.ceil(crown); for (int x = -R; x <= R; x++) for (int z = -R; z <= R; z++) for (int y = -2; y <= 4; y++) { double d = Math.hypot(x, z) / crown, e = y / (y > 0 ? 4. : 2.4); if (d * d + e * e < 1 - .4 * hash(cx + x, y, cz + z)) { String o = at(cx + x, h + y, cz + z); if (o == null || o.equals(AIR) || o.equals("?air")) s(cx + x, h + y, cz + z, JL); } }
	}

	// ------------------------------------------------------------------ the Coil: a well in the marsh, a road that winds down its wall, the hall where the great snake sleeps
	private static final String[] MUDB = {"minecraft:mud_bricks", "minecraft:packed_mud", "minecraft:mossy_cobblestone", "minecraft:mud_bricks"}, DEEPM = {"minecraft:tuff_bricks", "minecraft:tuff", "minecraft:mud_bricks", "minecraft:tuff"};
	private static double round(double x, double z) { double a = (Math.atan2(z, x) - Math.PI / 2) / (2 * Math.PI); return a - Math.floor(a); }
	private void coil() {
		final int F = -32; for (int x = -38; x <= 38; x++) for (int z = -38; z <= 40; z++) { double r = Math.hypot(x, z), an = Math.atan2(z, x), t = round(x, z);
			if (r <= 28.4 || Math.abs(x) <= 4 && z > 0) for (int y = -6; y <= 12; y++) { if (r < 15) break; String b; boolean door = Math.abs(x) <= 3 && z > 0; if (y < 0) b = stone(MUDB, x, y, z); else if (y == 0) b = r < 17 ? "minecraft:chiseled_tuff_bricks" : mod((int) Math.floor(r), 4) == 0 ? "minecraft:polished_tuff" : soft(x * .22, 1, z * .22) > .55 ? "minecraft:moss_block" : stone(MUDB, x, 0, z); else if (y == 1 && r < 16.2 && !door) b = "minecraft:mud_brick_wall"; else if (y == 1 && r > 19 && soft(x * .22, 1, z * .22) > .55 && hash(x, 2, z) < .3) b = "minecraft:fern"; else b = AIR; s(x, y, z, b); }
			if (r < 15) for (int y = -20; y <= 12; y++) s(x, y, z, AIR); if (r >= 15 && r < 18) for (int y = -20; y < 0; y++) s(x, y, z, mod(y, 5) == 0 ? "minecraft:polished_tuff" : mod((int) Math.round(an * 24 / Math.PI), 8) == 0 && r < 16 ? "minecraft:chiseled_tuff" : stone(MUDB, x, y, z));
			if (r >= 10.4 && r < 15) for (int turn = 0; turn < 2; turn++) ramp(x, z, -(t + turn) * 10, r < 11.4);
			// the hall
			if (r < 28.4) for (int y = F - 2; y <= -13; y++) { double roof = r < 15 ? 99 : -15 - Math.pow(Math.max(0, r - 20) / 6.2, 2) * 2; if (y > -20 && r < 15) continue; boolean shell = r >= 26, bed = y < F, floor = y == F; String b;
				if (shell || y > roof) b = mod(y - F, 6) == 5 && r < 27 ? "minecraft:polished_tuff" : mod((int) Math.round(an * 24 / Math.PI), 6) == 0 && r < 27 ? y == F + 4 || y == F + 10 ? "minecraft:verdant_froglight" : "minecraft:chiseled_tuff_bricks" : stone(DEEPM, x, y, z);
				else if (bed) b = stone(DEEPM, x, y, z); else if (floor) b = r < 3.4 ? "minecraft:chiseled_tuff_bricks" : Math.abs(r - 9 - 3 * Math.sin(an * 3)) < .9 ? "minecraft:moss_block" : soft(x * .17, 3, z * .17) > .68 && r > 6 && r < 20 ? "minecraft:water" : soft(x * .3, 9, z * .3) > .5 ? "minecraft:mud" : "minecraft:tuff_bricks"; else b = AIR; s(x, y, z, b); }
		}
		for (int x = -26; x <= 26; x++) for (int z = -26; z <= 26; z++) { double r = Math.hypot(x, z), t = round(x, z); if (r >= 21.4 && r < 26 && t < .75) ramp(x, z, -20 - t * 16, r < 22.4); }
		for (int z = 10; z <= 25; z++) for (int x = -2; x <= 2; x++) { if (Math.hypot(x, z) < 10.4) continue; s(x, -20, z, Math.abs(x) == 2 ? "minecraft:polished_tuff" : "minecraft:mud_bricks"); for (int y = -19; y <= -16; y++) s(x, y, z, y == -19 && Math.abs(x) == 2 && z > 14 && z < 22 ? "minecraft:tuff_brick_wall" : AIR); }
		// pillars with a stone snake round each
		for (int i = 0; i < 6; i++) { double an = i * Math.PI / 3; int cx = (int) Math.round(Math.cos(an) * 17), cz = (int) Math.round(Math.sin(an) * 17); for (int y = F + 1; y <= -14; y++) for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) { double r = Math.hypot(x, z), q = Math.atan2(z, x) - y * .55 - i; q = Math.abs(Math.IEEEremainder(q, 2 * Math.PI)); if (r < 1.6) s(cx + x, y, cz + z, y == F + 1 || y > -16 ? "minecraft:polished_tuff" : "minecraft:tuff_bricks"); else if (r < 2.7 && q < .75) s(cx + x, y, cz + z, mod(y, 3) == 0 ? "minecraft:oxidized_cut_copper" : "minecraft:waxed_oxidized_cut_copper"); } }
		// what is left of the last one: ribs along the wall, eggs between them
		for (int i = 0; i < 9; i++) { double an = Math.PI * .62 + i * .16; for (double q = 0; q < 1; q += .05) { double rr = 24.4 - 5 * Math.sin(q * Math.PI * .9), y = F + 1 + q * 7; int x = (int) Math.round(Math.cos(an) * rr), z = (int) Math.round(Math.sin(an) * rr); if (AIR.equals(at(x, (int) y, z))) s(x, (int) y, z, "minecraft:bone_block"); } if (i % 3 == 1) for (int e = 0; e < 4; e++) { int x = (int) Math.round(Math.cos(an + e * .05) * (20 - e)), z = (int) Math.round(Math.sin(an + e * .05) * (20 - e)); s(x, F + 1, z, e % 2 == 0 ? "minecraft:ochre_froglight" : "minecraft:bone_block"); } }
		for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) if (Math.abs(x) + Math.abs(z) < 4) s(x, F, z, "minecraft:chiseled_tuff_bricks"); s(0, F + 1, 0, "altar[boss=20]");
		// three stores behind the wall
		for (int k = 0; k < 3; k++) for (int u = -5; u <= 5; u++) for (int v = 25; v <= 37; v++) for (int y = F - 1; y <= F + 6; y++) { int x = k == 0 ? v : k == 1 ? -v : u, z = k == 2 ? -v : u; boolean way = v < 29 && Math.abs(u) <= 1 && y > F && y <= F + 3, room = v >= 29 && v <= 36 && Math.abs(u) <= 4 && y > F && y <= F + 5; if (v < 28 && !way) continue; s(x, y, z, way || room ? AIR : y == F ? mod(x + z, 2) == 0 ? "minecraft:polished_tuff" : "minecraft:mud_bricks" : stone(DEEPM, x, y, z)); }
		for (int k = 0; k < 3; k++) { int x = k == 0 ? 32 : k == 1 ? -32 : 0, z = k == 2 ? -32 : 0; s(x, F + 5, z, "minecraft:verdant_froglight"); }
		// above: leaning stones, an arch at the head of the road
		for (int i = 0; i < 10; i++) { double an = i * Math.PI / 5 + .31; int h = 5 + (int) (hash(i, 4, 4) * 6); if (Math.abs(Math.cos(an) * 22) < 5 && Math.sin(an) > 0) continue; for (int y = 1; y <= h; y++) { double rr = 22.5 - y * .32; int cx = (int) Math.round(Math.cos(an) * rr), cz = (int) Math.round(Math.sin(an) * rr); for (int x = 0; x <= 1; x++) for (int z = 0; z <= 1; z++) s(cx + x, y, cz + z, y == h ? "minecraft:moss_block" : y % 4 == 3 ? "minecraft:chiseled_tuff" : stone(MUDB, cx + x, y, cz + z)); } }
		for (int k = -1; k <= 1; k += 2) for (int y = 1; y <= 9; y++) for (int x = 0; x <= 1; x++) for (int z = 27; z <= 29; z++) s((4 + x) * k, y, z, y == 9 || y == 1 ? "minecraft:polished_tuff" : y == 6 ? "minecraft:verdant_froglight" : stone(MUDB, x, y, z)); for (int x = -7; x <= 7; x++) for (int z = 27; z <= 29; z++) { s(x, 10, z, "minecraft:polished_tuff"); if (Math.abs(x) < 6) s(x, 11, z, stone(MUDB, x, 11, z)); }
	}
	/** A road one may walk up as well: half steps. */
	private void ramp(int x, int z, double h, boolean rim) { int b = (int) Math.floor(h + .5); boolean half = h + .5 - b >= .5; s(x, b, z, rim ? "minecraft:polished_tuff" : "minecraft:mud_bricks"); s(x, b - 1, z, "minecraft:mud_bricks"); s(x, b + 1, z, rim ? mod(x + z, 4) == 0 ? "minecraft:mud_brick_wall" : half ? "minecraft:mud_brick_slab" : AIR : half ? "minecraft:mud_brick_slab" : AIR); for (int y = b + 2; y <= b + 4; y++) s(x, y, z, AIR); }

	// ------------------------------------------------------------------ the Clock of the Void: twelve hours of stone round a drum, wheels on three galleries, an arena behind four lit dials
	private static final String[] HSK = {"husk_bricks", "polished_husk", "cracked_husk_bricks", "husk_bricks"};
	private static final String CUPR = "minecraft:waxed_cut_copper", BRZ = "minecraft:waxed_exposed_cut_copper";
	/** A cogwheel: axis y (flat), x or z. */
	private void wheel(int cx, int cy, int cz, char ax, double R, String rim, String spoke) {
		int Q = (int) Math.ceil(R + 1.5), teeth = (int) Math.round(R * 1.6) * 2; for (int a = -Q; a <= Q; a++) for (int b = -Q; b <= Q; b++) { double r = Math.hypot(a, b), an = Math.atan2(b, a); boolean tooth = r > R && r < R + 1.2 && mod((int) Math.floor(an * teeth / Math.PI), 2) == 0, ring = r <= R && r > R - 1.6, arm = r <= R - 1.6 && Math.abs(Math.IEEEremainder(an, Math.PI / 3)) * r < .6 || r < 1.3; if (!tooth && !ring && !arm) continue;
			int x = ax == 'x' ? 0 : a, y = ax == 'y' ? 0 : ax == 'x' ? a : b, z = ax == 'z' ? 0 : b; if (AIR.equals(at(cx + x, cy + y, cz + z))) s(cx + x, cy + y, cz + z, r < 1.3 ? "chiseled_husk" : arm ? spoke : rim); }
	}
	/** A dial in the wall: k 0 south, 1 north, 2 east, 3 west. */
	private void dial(int k, int cy, double dist, double R) {
		int Q = (int) Math.ceil(R + 1); for (int u = -Q; u <= Q; u++) for (int v = -Q; v <= Q; v++) { double r = Math.hypot(u, v); if (r > R + .7) continue; for (int deep = 0; deep < 5; deep++) { double d = dist - deep; int w = (int) Math.round(d), x = k < 2 ? u : k == 2 ? w : -w, z = k < 2 ? k == 0 ? w : -w : u;
			boolean rim = r > R - .6, mark = r > R - 2.2 && Math.abs(Math.IEEEremainder(Math.atan2(v, u), Math.PI / 6)) * r < .55, hand = u == 0 && v >= 0 && v < R - 2.4 || v == -(int) Math.round(u * .5) && u > 0 && u < R * .55 || r < 1.2;
			s(x, cy + v, z, deep == 0 ? rim ? CUPR : AIR : deep == 1 ? rim ? CUPR : hand ? "minecraft:polished_blackstone_bricks" : mark ? BRZ : AIR : deep == 2 ? rim ? CUPR : r < 2 || (u + v & 3) == 0 ? "nacre_lamp" : "minecraft:white_stained_glass" : AIR); } }
	}
	private void clockwork() {
		final int T = 25;
		// the plaza and its twelve hours
		for (int x = -26; x <= 26; x++) for (int z = -26; z <= 28; z++) { double r = Math.hypot(x, z), an = Math.atan2(z, x); if (r > 25.4 && !(Math.abs(x) < 4 && z > 0)) continue; for (int y = -10; y < 0; y++) if (r < 25.4 + y * .9 || Math.abs(x) < 4 && z > 0 && y > -4) s(x, y, z, stone(HSK, x, y, z)); boolean mark = r > 18 && r < 23.4 && Math.abs(Math.IEEEremainder(an, Math.PI / 6)) * r < .8; s(x, 0, z, r > 24.2 && r <= 25.4 ? "chiseled_husk" : mark || Math.abs(r - 17.6) < .6 ? CUPR : mod(x + z, 2) == 0 ? "husk_tiles" : "polished_husk"); for (int y = 1; y <= 12; y++) s(x, y, z, AIR); }
		for (int i = 0; i < 12; i++) { double an = i * Math.PI / 6 + Math.PI / 12; int x = (int) Math.round(Math.cos(an) * 22), z = (int) Math.round(Math.sin(an) * 22), h = 5 + i % 3 * 2; for (int y = 1; y <= h + 1; y++) { s(x, y, z, y == h ? "nacre_lamp" : y == h + 1 ? "husk_brick_slab" : y == 1 ? "chiseled_husk" : "husk_pillar"); if (y == 1) for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) s(x + d[0], 1, z + d[1], "husk_brick_slab"); } }
		// the drum
		for (int x = -18; x <= 18; x++) for (int z = -18; z <= 18; z++) { double r = Math.hypot(x, z), an = Math.atan2(z, x); if (r > 18.2) continue; double seg = Math.abs(Math.IEEEremainder(an + Math.PI / 4, Math.PI / 6)) * r; boolean pil = seg < 1.1, wall = r > 13.6; for (int y = 0; y <= 60; y++) {
				double cap = y <= 43 ? 16.4 : 16.4 * Math.sqrt(Math.max(0, 1 - Math.pow((y - 43) / 12., 2))); int h = mod(y, 8); boolean band = h == 0 && y > 0; if (r > cap + (y <= 43 ? band ? 1 : pil && r < 17.6 ? 1.2 : 0 : 0)) continue; if (y > 43) { if (r > cap - 1.7) s(x, y, z, pil ? CUPR : mod(y, 4) == 0 ? "polished_husk" : "minecraft:waxed_weathered_cut_copper"); else s(x, y, z, AIR); continue; }
				String b; if (wall) b = band ? r > 15.6 ? "chiseled_husk" : "polished_husk" : pil && r > 15.4 ? "husk_pillar" : r > 15.6 && !pil && r <= 16.4 ? h > 2 && h < 7 && seg > 2 && y < 24 ? AIR : stone(HSK, x, y, z) : h > 2 && h < 7 && seg > 2.2 && y < 24 ? r > 14.6 ? "minecraft:orange_stained_glass" : AIR : stone(HSK, x, y, z);
				else if (y == 0) { boolean m = r > 9 && Math.abs(Math.IEEEremainder(an, Math.PI / 6)) * r < .7; b = r < 2 ? "nacre_lamp" : m || Math.abs(r - 8.4) < .6 || Math.abs(r - 13) < .6 ? CUPR : r < 8 ? "minecraft:polished_blackstone" : "husk_tiles"; }
				else if (y == 8 || y == 16) b = r < 6 ? AIR : r < 7 ? CUPR : mod(x + z, 2) == 0 ? "husk_tiles" : "polished_husk"; else if (y == 9 || y == 17) b = r >= 6 && r < 7 ? "husk_brick_wall" : AIR;
				else if (y == T - 1) b = r < 6 ? r > 5 ? CUPR : "minecraft:orange_stained_glass" : Math.abs(r - 10) < .6 ? CUPR : mod((int) Math.floor(an * 6 / Math.PI + 24), 2) == 0 ? "husk_tiles" : "polished_husk"; else b = AIR; s(x, y, z, b); } }
		// the gate
		for (int z = 13; z <= 19; z++) for (int x = -5; x <= 5; x++) for (int y = 1; y <= 9; y++) { double ar = 3 + ogive(Math.abs(x), 3.4, 4.4); if (y <= ar && Math.abs(x) <= 2) s(x, y, z, AIR); else if (z > 15 && z < 19 && y <= 9 - Math.max(0, Math.abs(x) - 1)) s(x, y, z, y <= ar + 1.4 ? CUPR : stone(HSK, x, y, z)); }
		// the works: a pendulum down the middle, wheels round it
		for (int y = 10; y < T - 1; y++) s(0, y, 0, y > 12 ? "minecraft:chain" : "minecraft:waxed_copper_block"); for (int u = -3; u <= 3; u++) for (int v = -3; v <= 3; v++) if (Math.hypot(u, v) < 3.4) { s(u, 9 + v, 0, Math.hypot(u, v) > 2.5 ? BRZ : Math.hypot(u, v) < 1.2 ? "nacre_lamp" : CUPR); }
		wheel(9, 5, 9, 'y', 3.2, CUPR, BRZ); wheel(-9, 5, 8, 'y', 3.2, BRZ, CUPR); wheel(-12, 12, 0, 'x', 2.4, CUPR, BRZ); wheel(12, 12, 0, 'x', 2.4, BRZ, CUPR); wheel(-12, 20, 3, 'x', 2.4, BRZ, CUPR); wheel(12, 20, 3, 'x', 2.4, CUPR, BRZ); wheel(0, 21, 0, 'y', 5, CUPR, BRZ); for (int[] q : new int[][] {{9, 9}, {-9, 8}}) for (int y = 1; y < 8; y++) s(q[0], y, q[1], "husk_pillar");
		spiral(0, -9, 1, T, 2.2, HSK, "polished_husk", "husk_pillar", "nacre_lamp"); doors(0, -9, 1, 4.4, 1, 9, 17, T);
		for (int y = T + 3; y <= T + 5; y++) for (int x = -4; x <= 4; x++) for (int z = -13; z <= -5; z++) if (Math.hypot(x, z + 9) < 3.9) s(x, y, z, y == T + 3 ? "polished_husk" : y == T + 4 && Math.hypot(x, z + 9) > 2.8 ? "husk_brick_wall" : y == T + 4 && x == 0 && z == -9 ? "nacre_lamp" : AIR);
		// four dials light the arena, a ring of copper hangs over it
		for (int k = 0; k < 4; k++) dial(k, 34, 17, 7); for (double an = 0; an < 6.28; an += .05) s((int) Math.round(Math.cos(an) * 6), 40, (int) Math.round(Math.sin(an) * 6), mod((int) (an * 6 / Math.PI + .01), 3) == 0 ? "nacre_lamp" : CUPR); for (int k = -1; k <= 1; k += 2) for (int y = 41; y < 53; y++) { s(6 * k, y, 0, "minecraft:chain"); s(0, y, 6 * k, "minecraft:chain"); }
		// the finial
		for (int y = 54; y <= 62; y++) for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) { double r = Math.hypot(x, z); if (y < 57 ? r < 2.4 : y == 59 ? r < 1.6 : r < .5) s(x, y, z, y == 59 || y == 62 ? "nacre_lamp" : CUPR); }
	}

	// ------------------------------------------------------------------ the Silent Organ: a long hall under a pointed vault, galleries on both sides, a wall of pipes as tall as the house
	private void organ() {
		final int N = -34, S = 30;
		for (int x = -26; x <= 26; x++) for (int z = N - 8; z <= S + 12; z++) { int a = Math.abs(x); boolean porch = z > S + 2; if (porch && a > 7) continue; for (int y = -10; y < 0; y++) if (a <= 26 + y / 2) s(x, y, z, stone(NIGHT, x, y, z)); s(x, 0, z, a > 23 || porch && a == 7 ? "chiseled_umbral" : mod(x + z, 2) == 0 ? "umbral_tiles" : "polished_umbral"); for (int y = 1; y <= 9; y++) s(x, y, z, AIR); }
		for (int z = N; z <= S; z++) for (int x = -19; x <= 19; x++) { int a = Math.abs(x), t = mod(z - S, 8); boolean end = z <= N + 1 || z >= S - 1; double top = 14 + ogive(a, 18.4, 30) * .98; // a pointed vault
			for (int y = 0; y <= 44; y++) { if (y > 14 && y > top || y <= 14 && a > 18) continue; boolean shell = y > 14 ? y > top - 1.9 : a > 16; String b;
				if (y == 0) b = a < 2 ? "minecraft:purple_wool" : a == 2 ? "chiseled_umbral" : mod(x + z, 4) == 0 ? "minecraft:deepslate_tiles" : "umbral_tiles";
				else if (end) b = y > 14 && y > top - 1.9 || t == 0 && false ? "polished_umbral" : stone(NIGHT, x, y, z);
				else if (shell) b = t == 0 ? "umbral_pillar" : y > 14 ? y > 26 ? mod(z, 2) == 0 ? "minecraft:deepslate_tiles" : "umbral_tiles" : t > 1 && t < 7 && a > 12 && y > 16 && y < 23 ? "minecraft:purple_stained_glass" : stone(NIGHT, x, y, z) : t > 2 && t < 6 && y > 2 && y < 8 || t > 1 && t < 7 && y > 10 && y < 14 ? a == 18 ? y < 9 ? "minecraft:magenta_stained_glass" : "minecraft:purple_stained_glass" : AIR : y == 9 || y == 14 ? "polished_umbral" : stone(NIGHT, x, y, z);
				else b = AIR; s(x, y, z, b); } }
		// buttresses, spires, the ridge
		for (int z = S; z > N; z -= 8) for (int k = -1; k <= 1; k += 2) { for (int y = 0; y <= 30; y++) { int w = y < 9 ? 24 : y < 18 ? 22 : 20; for (int x = 19; x <= w; x++) for (int q = 0; q <= 1; q++) if (z - q > N) { double arch = 19 + (y - 4) * .5; if (y < 9 && x < 22 && y > 1 && y < 7) continue; s(x * k, y, z - q, y == 8 || y == 17 ? "chiseled_umbral" : x == w ? "umbral_pillar" : stone(NIGHT, x, y, z)); } } s(20 * k, 31, z, "umbral_brick_wall"); s(20 * k, 32, z, "umbral_lamp"); s(23 * k, 10, z, "umbral_brick_wall"); s(23 * k, 11, z, "umbral_lamp"); }
		for (int z = N; z <= S; z++) if (mod(z, 4) == 2) for (int y = 40; y <= 44; y++) if (at(0, y, z) != null && AIR.equals(at(0, y, z)) == false && at(0, y + 1, z) == null) { s(0, y + 1, z, "umbral_brick_wall"); s(0, y + 2, z, "minecraft:end_rod"); break; }
		// the south front: a rose of glass over the doors, two towers
		for (int x = -9; x <= 9; x++) for (int v = -9; v <= 9; v++) { double r = Math.hypot(x, v), an = Math.atan2(v, x); if (r > 8.6) continue; boolean bar = Math.abs(Math.IEEEremainder(an, Math.PI / 6)) * r < .6 || Math.abs(r - 4.4) < .5; for (int z = S - 1; z <= S; z++) s(x, 22 + v, z, r > 7.6 ? Math.abs(Math.IEEEremainder(an, Math.PI / 6)) * r < .7 ? "umbral_lamp" : "chiseled_umbral" : z == S ? Math.abs(r - 4.4) < .5 && Math.abs(Math.IEEEremainder(an, Math.PI / 3)) * r < .8 ? "umbral_lamp" : bar ? "polished_umbral" : r < 1.4 ? "umbral_lamp" : r < 4.4 ? "minecraft:magenta_stained_glass" : mod((int) Math.floor(an * 6 / Math.PI + 24), 2) == 0 ? "minecraft:purple_stained_glass" : "minecraft:blue_stained_glass" : bar ? "polished_umbral" : AIR); }
		for (int z = S - 1; z <= S + 2; z++) for (int x = -6; x <= 6; x++) for (int y = 1; y <= 11; y++) { double ar = 4 + ogive(Math.abs(x), 3.4, 4.6); if (Math.abs(x) <= 3 && y <= ar) s(x, y, z, AIR); else if (z > S && y <= 11 - Math.max(0, Math.abs(x) - 1)) s(x, y, z, y <= ar + 1.4 ? "chiseled_umbral" : stone(NIGHT, x, y, z)); }
		for (int k = -1; k <= 1; k += 2) { int cx = 21 * k, cz = S + 1; for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) { double r = oct(x, z); if (r > 5.3) continue; for (int y = -6; y <= 56; y++) { double w = y > 40 ? 5.4 * (1 - (y - 40) / 16.) : 5.3; if (r > w) continue; boolean skin = r > w - 1.3, cor = Math.min(Math.abs(x), Math.abs(z)) == 2; if (!skin && y < 41 && y > 0) { s(cx + x, y, cz + z, AIR); continue; } s(cx + x, y, cz + z, y > 40 ? mod(y, 5) == 0 ? "polished_umbral" : "minecraft:deepslate_tiles" : mod(y, 13) == 12 && (x == 0 || z == 0) ? "umbral_lamp" : y == 40 || mod(y, 13) == 12 ? "chiseled_umbral" : cor ? "umbral_pillar" : y > 30 && y < 38 && (x == 0 || z == 0) ? AIR : stone(NIGHT, x, y, z)); } } s(cx, 57, cz, "umbral_lamp"); s(cx, 34, cz, "minecraft:bell[attachment=ceiling]"); s(cx, 35, cz, "polished_umbral"); for (int x = -4; x <= 4; x++) s(cx + x, 36, cz, "umbral_pillar[axis=x]");
			spiral(cx, cz, 1, 9, 2.2, NIGHT, "polished_umbral", "umbral_pillar", "umbral_lamp"); }
		for (int k = -1; k <= 1; k += 2) for (int z = S + 4; z <= S + 11; z += 7) { for (int y = 1; y <= 4; y++) s(7 * k, y, z, y == 4 ? "umbral_lamp" : "umbral_pillar"); s(5 * k, 7, S + 2, "umbral_lamp"); }
		// a way from the hall into each tower, below and above
		for (int k = -1; k <= 1; k += 2) for (int f = 1; f <= 9; f += 8) for (int y = f - 1; y <= f + 2; y++) for (int x = 14; x <= 21; x++) for (int z = S - 4; z <= S + 1; z++) { boolean in = x >= 15 && x <= 16 && false; double d = Math.hypot(x - 21, z - S - 1); boolean lane = z >= S - 4 && z <= S - 3 && x < 21 || x >= 20 && z >= S - 4 && z < S; if (!lane || d < 1.4) continue; if (y == f - 1) { if (f == 9 || at(x * k, y, z) == null) s(x * k, y, z, "polished_umbral"); } else s(x * k, y, z, AIR); }
		for (int k = -1; k <= 1; k += 2) for (int f = 0; f <= 8; f += 8) for (int z = S - 5; z < S - 1; z++) for (int y = f; y <= f + 4; y++) { if (z == S - 5 || y == f + 4 || y == f) for (int x = 19; x <= 23; x++) { if (y > f && y < f + 4 && z > S - 5) continue; s(x * k, y, z, y == f ? "polished_umbral" : stone(NIGHT, x, y, z)); } if (y > f && y < f + 4) { s(23 * k, y, z, stone(NIGHT, 23, y, z)); } }
		// galleries
		for (int k = -1; k <= 1; k += 2) for (int z = N + 14; z <= S - 2; z++) { for (int x = 10; x <= 16; x++) { s(x * k, 8, z, x == 10 ? "chiseled_umbral" : mod(x + z, 2) == 0 ? "umbral_tiles" : "minecraft:deepslate_tiles"); if (x == 10 || z == N + 14) s(x * k, 9, z, "umbral_brick_wall"); } if (mod(z - S, 8) == 0 && z > N + 14) { column(11 * k, z, 1, 7, "umbral_pillar", "chiseled_umbral", "umbral_brick"); for (int y = 9; y <= 20; y++) s(11 * k, y, z, y == 12 ? "umbral_lamp" : "umbral_pillar"); } if (mod(z - S, 8) == 4) s(13 * k, 7, z, "umbral_lamp"); }
		// benches
		for (int z = -12; z <= S - 8; z += 3) for (int k = -1; k <= 1; k += 2) for (int x = 4; x <= 8; x++) s(x * k, 1, z, stair("minecraft:dark_oak", "south"));
		// the dais and the organ
		for (int x = -15; x <= 15; x++) for (int z = N + 2; z <= -17; z++) { int a = Math.abs(x); int h = z <= -20 ? 2 : z <= -18 ? 1 : 0; if (z == -17) continue; for (int y = 1; y <= h; y++) s(x, y, z, y == h && (z == -20 || z == -18) && a < 15 ? stair("umbral_brick", "north") : mod(x + z, 2) == 0 ? "umbral_tiles" : "polished_umbral"); }
		for (int x = -15; x <= 15; x++) { int a = Math.abs(x); int tall = 14 + (int) (12 * Math.pow(Math.cos(a * Math.PI / 10), 2) * (1 - a / 40.)) + (a > 12 ? -2 : 4); int zf = N + (mod(x + 45, 10) < 5 ? 5 : 4) + (a < 3 ? 1 : 0) + mod(x, 2); double lim = 14 + ogive(a, 18.4, 30) * .98 - 3; tall = (int) Math.min(tall, lim);
			for (int z = N + 2; z <= zf; z++) for (int y = 3; y <= tall; y++) { boolean front = z == zf; s(x, y, z, y < 8 ? front ? y == 7 ? "minecraft:gold_block" : mod(x, 5) == 0 ? "minecraft:stripped_dark_oak_log" : "minecraft:dark_oak_planks" : "minecraft:dark_oak_planks" : front ? y == 9 ? "minecraft:polished_blackstone" : y >= tall ? "minecraft:gold_block" : mod(x, 2) == 0 ? CUPR : "minecraft:waxed_copper_block" : "minecraft:polished_blackstone"); } }
		for (int x = -4; x <= 4; x++) { int a = Math.abs(x); s(x, 3, N + 8, a == 4 ? "minecraft:stripped_dark_oak_log" : "minecraft:dark_oak_planks"); s(x, 4, N + 8, a == 4 ? "umbral_lamp" : mod(x, 2) == 0 ? "minecraft:quartz_slab" : "minecraft:polished_blackstone_slab"); } for (int x = -1; x <= 1; x++) s(x, 3, N + 10, stair("minecraft:dark_oak", "south"));
		for (int k = -1; k <= 1; k += 2) for (int q = 0; q < 3; q++) { int x = (8 + q * 3) * k, z = -23; s(x, 3, z, "chiseled_umbral"); s(x, 4, z, "umbral_lamp"); }
		// chandeliers
		for (int z = -10; z <= S - 6; z += 8) { for (int y = 19; y <= 41; y++) if (AIR.equals(at(0, y, z))) s(0, y, z, "minecraft:chain"); for (double an = 0; an < 6.28; an += .2) { int x = (int) Math.round(Math.cos(an) * 3), q = (int) Math.round(Math.sin(an) * 3); s(x, 18, z + q, mod((int) (an * 5), 4) == 0 ? "umbral_lamp" : CUPR); } for (int q = -3; q <= 3; q++) { s(q, 18, z, CUPR); s(0, 18, z + q, CUPR); } }
	}
}
