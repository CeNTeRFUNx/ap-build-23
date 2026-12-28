package dev.center.arachnophobia.world;

/** The Mother of Night, block by block: eight legs as high as a keep, a back one can walk on. Four of the legs have steps, a vein on each of those knees, the heart in a pit on top. No Minecraft in here. */
public final class Mother {
	public static final int X = 62, Y0 = -5, Y1 = 92;
	private static final String A = "air", M = "minecraft:";
	/** What she is made of; how the back looks. */
	private final int look;
	private final Keep k; private final byte[] part = new byte[(2 * X + 1) * (2 * X + 1) * (Y1 - Y0 + 1)]; private byte now;
	/** The four knees and the pit: where the soft places are. */
	public final int[][] veins = new int[4][]; public int[] heart;
	/** Hip, knee and foot of every leg, for whoever wants to move them. */
	public final double[][][] legs = new double[8][][];
	Mother(Keep k, int look) { this.k = k; this.look = look; }
	/** 0 the mountain, 1 the reaper, 2 the brood. */
	public static Mother of(int look) { return Keep.of("mother#" + look).mother; }
	static int[] box() { return new int[] {X, Y0, Y1, -X, X}; }

	private static int r(double v) { return (int) Math.round(v); }
	private static double h(int x, int y, int z) { return Keep.hash(x, y, z); }
	private static double soft(double x, double y, double z) { return Keep.soft(x, y, z); }
	private static String mix(String[] p, int x, int y, int z) { return p[Math.min(p.length - 1, Math.max(0, (int) ((soft(x * .28, y * .28, z * .28) * .75 + h(x, y, z) * .25) * p.length)))]; }
	private int id(int x, int y, int z) { return ((y - Y0) * (2 * X + 1) + z + X) * (2 * X + 1) + x + X; }
	private void s(int x, int y, int z, String b) { if (Math.abs(x) > X || Math.abs(z) > X || y < Y0 || y > Y1) return; k.s(x, y, z, b == null ? null : b.equals(A) ? null : b.startsWith("!") ? b.substring(1) : M + b); part[id(x, y, z)] = now; }
	private boolean free(int x, int y, int z) { return k.at(x, y, z) == null; }
	/** 0-7 a shin, 8-15 a thigh, 16 the body. */
	public int part(int x, int y, int z) { return Math.abs(x) > X || Math.abs(z) > X || y < Y0 || y > Y1 ? 16 : part[id(x, y, z)]; }
	public String at(int x, int y, int z) { return k.at(x, y, z); }

	private static final String[][] HIDE = {{"deepslate", "cobbled_deepslate", "tuff", "deepslate", "mossy_cobblestone"}, {"blackstone", "polished_blackstone", "black_concrete", "obsidian", "blackstone"}, {"bone_block", "calcite", "smooth_sandstone", "white_terracotta", "bone_block"}},
		BACK = {{"moss_block", "coarse_dirt", "podzol", "moss_block", "tuff"}, {"black_concrete", "obsidian", "polished_blackstone", "black_terracotta", "blackstone"}, {"pink_terracotta", "white_terracotta", "red_terracotta", "terracotta", "bone_block"}};
	private static final String[] STEP = {"cobbled_deepslate", "polished_blackstone", "smooth_sandstone"}, EYE = {"ochre_froglight", "redstone_block", "shroomlight"}, JOINT = {"mossy_cobblestone", "crying_obsidian", "red_terracotta"};

	void raise() {
		body();
		for (int i = 0; i < 8; i++) { int side = i % 2 == 0 ? 1 : -1, j = i / 2; double a = Math.toRadians(-52 + j * 36), c = Math.cos(a) * side, n = Math.sin(a); boolean steps = j == 0 || j == 3; double far = j == 0 || j == 3 ? 38 : 34, high = steps ? 58 : 64 + (look == 1 ? 10 : 0);
			double[] hip = {c * 9, 55, -12 + n * 9}, knee = {c * far, high, -8 + n * far}, foot = {c * (far + 11), 0, -8 + n * (far + 13)}; legs[i] = new double[][] {hip, knee, foot}; now = (byte) (8 + i); thigh(hip, knee, steps); now = (byte) i; shin(knee, foot, steps, i); }
		now = 16; back();
	}
	private void ball(double cx, double cy, double cz, double rx, double ry, double rz, String[] p, double rough) {
		for (int x = r(cx - rx - 2); x <= cx + rx + 2; x++) for (int y = r(cy - ry - 2); y <= cy + ry + 2; y++) for (int z = r(cz - rz - 2); z <= cz + rz + 2; z++) { double q = Math.sqrt(Math.pow((x - cx) / rx, 2) + Math.pow((y - cy) / ry, 2) + Math.pow((z - cz) / rz, 2)); if (q < 1 + rough * (soft(x * .22, y * .22, z * .22) - .5)) s(x, y, z, mix(p, x, y, z)); }
	}
	private void body() {
		now = 16; ball(0, 50, -14, 14, 10, 15, HIDE[look], look == 0 ? .16 : .04); // where the legs sit
		if (look == 1) ball(0, 54, 18, 12, 13, 24, HIDE[look], .03); else ball(0, 55, 18, 18, 16, 23, look == 2 ? new String[] {"red_stained_glass", "red_stained_glass", "pink_stained_glass", "red_stained_glass"} : HIDE[look], look == 0 ? .22 : .05);
		if (look == 2) { ball(0, 55, 18, 15, 13, 20, new String[] {"shroomlight", "red_concrete", "red_nether_bricks", "shroomlight", "red_concrete"}, .3); for (int i = 0; i < 6; i++) for (double a = 0; a < 6.283; a += .02) { double z = 18 - 18 + i * 7.2, w = Math.sqrt(Math.max(0, 1 - Math.pow((z - 18) / 23, 2))); for (int e = 0; e < 2; e++) s(r(Math.cos(a) * (18.6 * w + e * .6)), r(55 + Math.sin(a) * (16.6 * w + e * .6)), r(z) + e, "bone_block"); } }
		// a head low between the front legs: eight lights, two fangs
		ball(0, 47, -30, 8.5, 7.5, 7, HIDE[look], .05); double[][] e = {{2.6, 50, 1.7}, {6, 51.4, 1.2}, {4.4, 46.6, 1.1}, {7.4, 47.6, .9}}; for (int q = -1; q <= 1; q += 2) { for (double[] o : e) for (int x = -2; x <= 2; x++) for (int y = -2; y <= 2; y++) { if (Math.hypot(x, y) > o[2]) continue; int X = r(q * o[0]) + x, Y = r(o[1]) + y; for (int z = -40; z < -20; z++) if (!free(X, Y, z)) { s(X, Y, z, EYE[look]); break; } }
			for (double t = 0; t <= 1; t += .03) { double w = 2.4 * (1 - t * .8); for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) for (int y = -1; y <= 1; y++) if (Math.hypot(x, z) <= w) s(r(q * (4.2 - 1.5 * t * t)) + x, r(43 - 15 * t) + y, r(-34 - 3 * Math.sin(t * 2.6)) + z, t > .8 ? "bone_block" : mix(new String[] {"polished_blackstone", "blackstone", "polished_deepslate"}, x, r(t * 30), z)); } }
	}
	private void tube(double[] a, double[] b, double wa, double wb, double sag, String[] p) {
		double l = Math.sqrt(Math.pow(b[0] - a[0], 2) + Math.pow(b[1] - a[1], 2) + Math.pow(b[2] - a[2], 2)); int n = (int) (l * 1.6);
		for (int i = 0; i <= n; i++) { double t = i / (double) n, x = a[0] + (b[0] - a[0]) * t, y = a[1] + (b[1] - a[1]) * t + Math.sin(t * Math.PI) * sag, z = a[2] + (b[2] - a[2]) * t, w = wa + (wb - wa) * t; int c = (int) Math.ceil(w); for (int u = -c; u <= c; u++) for (int v = -c; v <= c; v++) for (int q = -c; q <= c; q++) if (Math.sqrt(u * u + v * v + q * q) <= w + .25) s(r(x) + u, r(y) + v, r(z) + q, mix(p, r(x) + u, r(y) + v, r(z) + q)); }
	}
	/** The way over it is three wide and has no gaps. */
	private void thigh(double[] hip, double[] knee, boolean steps) {
		tube(hip, knee, steps ? 3.4 : 2.6, steps ? 3 : 2, steps ? 1.5 : 4, HIDE[look]); if (!steps) return;
		int n = 90; for (int i = 0; i <= n; i++) { double t = i / (double) n, x = hip[0] + (knee[0] - hip[0]) * t, z = hip[2] + (knee[2] - hip[2]) * t; int y = r(hip[1] + (knee[1] - hip[1]) * t + Math.sin(t * Math.PI) * 1.5) + 4; for (int u = -1; u <= 1; u++) for (int v = -1; v <= 1; v++) { int X = r(x) + u, Z = r(z) + v; for (int q = y - 2; q < y; q++) s(X, q, Z, mix(BACK[look], X, 0, Z)); for (int q = y; q < y + 4; q++) if (!free(X, q, Z)) s(X, q, Z, A); } }
	}
	private void shin(double[] knee, double[] foot, boolean steps, int i) {
		tube(knee, foot, steps ? 3.6 : 2.4, steps ? 2.4 : 1, 0, HIDE[look]); double[] toe = {foot[0], -3, foot[2]}; tube(foot, toe, steps ? 3.4 : 2, steps ? 4 : 2.4, 0, HIDE[look]);
		if (look != 0) for (double t = .08; t < 1; t += .115) { double x = knee[0] + (foot[0] - knee[0]) * t, z = knee[2] + (foot[2] - knee[2]) * t, l = Math.hypot(x, z), y = knee[1] * (1 - t); for (int e = 0; e < 4 + (steps ? 1 : 0); e++) s(r(x + x / l * (2.2 + e)), r(y + e * .7), r(z + z / l * (2.2 + e)), look == 1 ? "polished_blackstone_wall" : "bone_block"); }
		if (!steps) { ball(knee[0], knee[1], knee[2], 3.6, 3.4, 3.6, new String[] {JOINT[look]}, .1); return; }
		// steps that go round, half a block at a time
		for (int half = 1; half <= r(knee[1] + 5) * 2; half++) { double y = half / 2., t = Math.max(0, 1 - y / knee[1]), x = knee[0] + (foot[0] - knee[0]) * t, z = knee[2] + (foot[2] - knee[2]) * t, w = 3.6 - 1.2 * t; for (double f = 0; f < 1; f += .34) { double a = (half + f) * .215 + i; for (double q = w; q < w + 2.9; q += .45) { int X = r(x + Math.cos(a) * q), Z = r(z + Math.sin(a) * q), by = (half + 1) / 2 - 1; for (int c = by + 1; c < by + 4; c++) if (!free(X, c, Z) && !k.at(X, c, Z).contains("slab")) s(X, c, Z, A); if (free(X, by, Z) || !k.at(X, by, Z).contains("slab")) s(X, by, Z, STEP[look] + "_slab[type=" + (half % 2 == 1 ? "bottom]" : "top]")); } } }
		int kx = r(knee[0]), ky = r(knee[1]) + 4, kz = r(knee[2]); for (int x = -6; x <= 6; x++) for (int z = -6; z <= 6; z++) { double d = Math.hypot(x, z); if (d > 6.2) continue; for (int y = -3; y <= 0; y++) if (d < 6.4 + y * .8 && !(y == 0 && d > 5.4)) if (free(kx + x, ky - 1 + y, kz + z) || !k.at(kx + x, ky - 1 + y, kz + z).contains("slab")) s(kx + x, ky - 1 + y, kz + z, d < 1.8 ? "red_nether_bricks" : mix(BACK[look], kx + x, y, kz + z)); for (int y = 0; y < 4; y++) if (d < 5.4 && !free(kx + x, ky + y, kz + z)) s(kx + x, ky + y, kz + z, A); }
		veins[(i / 2 == 0 ? 0 : 2) + i % 2] = new int[] {kx, ky, kz};
	}
	private int top(int x, int z) { for (int y = Y1; y > 40; y--) if (!free(x, y, z)) return y; return 0; }
	/** The ridge from the front to the pit, and what has settled on her in a thousand years. */
	private void back() {
		int hz = 20, up = look == 1 ? 68 : 71; for (int z = -24; z <= hz; z++) { double t = Math.max(0, Math.min(1, (z + 6) / 20.)); int y = r(60 + (up - 60) * t * t * (3 - 2 * t)); for (int x = -2; x <= 2; x++) { for (int q = y; q > y - 8; q--) if (q == y || free(x, q, z)) s(x, q, z, mix(BACK[look], x, q, z)); for (int q = y + 1; q < y + 5; q++) if (!free(x, q, z)) s(x, q, z, A); } }
		for (int x = -6; x <= 6; x++) for (int z = -6; z <= 6; z++) { double d = Math.hypot(x, z); if (d > 6.4) continue; for (int y = up; y > up - 7; y--) if (y >= up - 1 || free(x, y, hz + z)) s(x, y, hz + z, d < 2.4 && y > up - 2 ? "red_nether_bricks" : mix(BACK[look], x, y, z)); for (int y = up + 1; y < up + 6; y++) if (!free(x, y, hz + z)) s(x, y, hz + z, A); if (d > 5.2 && z > -4 && (x + z) % 3 == 0) for (int y = 1; y < 3 + h(x, 1, z) * 4; y++) s(x, up + y, hz + z, look == 0 ? "mossy_cobblestone_wall" : look == 1 ? "polished_blackstone_wall" : "bone_block"); }
		heart = new int[] {0, up + 1, hz};
		for (int q = -1; q <= 1; q += 2) for (int j = 0; j < 4; j += 3) { double[] p = legs[j * 2 + (q > 0 ? 0 : 1)][0]; for (double t = 0; t <= 1; t += .02) { double x = p[0] * (1 - t), z = p[2] + ((j == 0 ? -14 : -6) - p[2]) * t; int y = r(58 + 2 * t); for (int u = -1; u <= 1; u++) for (int v = -1; v <= 1; v++) { int X = r(x) + u, Z = r(z) + v; for (int c = y; c > y - 3; c--) s(X, c, Z, mix(BACK[look], X, c, Z)); for (int c = y + 1; c < y + 5; c++) if (!free(X, c, Z)) s(X, c, Z, A); } } }
		if (look == 0) { for (int i = 0; i < 26; i++) { int x = r((h(i, 1, 1) - .5) * 30), z = r(18 + (h(i, 2, 1) - .5) * 40), y = top(x, z); if (y < 50 || Math.abs(x) < 4 && z < 28 || Math.hypot(x, z - hz) < 8) continue; int n = 3 + (int) (h(i, 3, 1) * 6); if (i % 3 != 0) { for (int e = 1; e <= n; e++) s(x, y + e, z, "dark_oak_log"); for (int e = 0; e < 3; e++) s(x + (e == 0 ? 1 : e == 1 ? -1 : 0), y + n - e, z + (e == 2 ? 1 : 0), "dark_oak_wood"); } else for (int e = 1; e < 3; e++) s(x, y + e, z, "mossy_cobblestone"); }
			int cx = 9, cz = 30; for (int x = -3; x <= 3; x++) for (int z = -4; z <= 4; z++) { int y = top(cx + x, cz + z); boolean w = Math.abs(x) == 3 || Math.abs(z) == 4; if (y > 50 && w && h(x, 3, z) < .8) for (int e = 1; e < 2 + h(x, 4, z) * 5; e++) s(cx + x, y + e, cz + z, e % 3 == 2 && x % 2 == 0 ? "cracked_stone_bricks" : "mossy_stone_bricks"); } for (int x = -X; x <= X; x += 1) for (int z = -X; z <= X; z += 1) if (h(x, 9, z) < .035) { int y = Y1; while (y > 30 && free(x, y, z)) y--; if (y > 48 && k.at(x, y, z).contains("moss")) s(x, y + 1, z, h(x, 8, z) < .5 ? "fern" : "short_grass"); } }
		// what hangs under her
		for (int i = 0; i < (look == 1 ? 60 : 34); i++) { double a = h(i, 5, 1) * 6.283, q = Math.sqrt(h(i, 6, 1)); int x = r(Math.cos(a) * q * 15), z = r(18 + Math.sin(a) * q * 20); int y = 60; while (y > 30 && free(x, y, z)) y--; while (y > 30 && !free(x, y, z)) y--; if (y < 32) continue; int n = 3 + (int) (h(i, 7, 1) * (look == 1 ? 24 : 9)); for (int e = 0; e < n; e++) s(x, y - e, z, look == 0 ? "mangrove_roots" : look == 1 ? "white_wool" : "chain"); if (i % 3 == 0 || look == 2) { s(x, y - n, z, "!cocoon"); s(x, y - n - 1, z, look == 1 ? "soul_lantern[hanging=true]" : "!cocoon"); } }
		if (look == 2) for (int i = 0; i < 14; i++) { double t = i / 13.; int z = r(-20 + 58 * t), y = top(4, z), y2 = top(-4, z); for (int e = 1; e < 3 + 5 * Math.sin(t * 3.1); e++) { if (y > 50 && z < hz - 8 | z > hz + 8) s(4 + e / 2, y + e, z, "bone_block"); if (y2 > 50 && z < hz - 8 | z > hz + 8) s(-4 - e / 2, y2 + e, z, "bone_block"); } }
	}
}
