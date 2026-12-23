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
	static boolean is(String s) { return s.equals("pagoda") || s.equals("hamlet") || s.equals("bed") || s.equals("pit"); }
	static int[] box(String s) { return switch (s) { case "pagoda" -> new int[] {38, -6, 72, -60, 42}; case "bed" -> new int[] {42, -27, 46, -48, 48}; case "hamlet" -> new int[] {34, -10, 34, -34, 34}; default -> new int[] {42, -32, 30, -50, 50}; }; }
	static int[] door(String s) { return switch (s) { case "pagoda" -> new int[] {0, 1, 39}; case "bed" -> new int[] {0, 1, 44}; case "hamlet" -> new int[] {0, 1, 25}; default -> new int[] {0, 1, 47}; }; }

	private static final String AIR = "air";
	private final int bx, y0, y1, z0, z1, X, Z; private final String[] g;
	private Keep(String shape) {
		int[] b = box(shape); bx = b[0]; y0 = b[1]; y1 = b[2]; z0 = b[3]; z1 = b[4]; X = 2 * bx + 1; Z = z1 - z0 + 1; g = new String[X * Z * (y1 - y0 + 1)];
		switch (shape) { case "pagoda" -> conservatory(); case "bed" -> foundry(); case "hamlet" -> hamlet(); default -> stepwell(); }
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
}
