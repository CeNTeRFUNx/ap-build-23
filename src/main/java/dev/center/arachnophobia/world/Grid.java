package dev.center.arachnophobia.world;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** A box of blocks to build in, and the hands that build: walls, vaults, towers, roofs, statues. No Minecraft in here, like in {@link Vast}. */
class Grid {
	static final String M = "arachnophobia_nightmare:", GILT = M + "gilt";
	final int x0, y0, z0, w, h, d; private final short[] id; private final List<String> names = new ArrayList<>(List.of("")); private final Map<String, Short> ids = new HashMap<>(); final int salt;
	final List<Object[]> chests = new ArrayList<>(); final List<int[]> folk = new ArrayList<>();
	/** box as in {@link Vast#box}: half width, down, up, z from, z to. */
	Grid(int[] b, long seed) { x0 = -b[0]; y0 = b[1]; z0 = b[3]; w = 2 * b[0] + 1; h = b[2] - b[1] + 1; d = b[4] - b[3] + 1; id = new short[w * h * d]; salt = (int) (seed & 4095); }
	private int at_(int x, int y, int z) { x -= x0; y -= y0; z -= z0; return x < 0 || y < 0 || z < 0 || x >= w || y >= h || z >= d ? -1 : (y * d + z) * w + x; }
	String at(int x, int y, int z) { int i = at_(x, y, z); return i < 0 || id[i] == 0 ? null : names.get(id[i]); }
	/** Plain names are the game's own; those of the mod carry a colon. */
	void s(int x, int y, int z, String b) {
		int i = at_(x, y, z); if (i < 0) return; if (b == null) { id[i] = 0; return; } Short q = ids.get(b); if (q == null) { String n = b.charAt(0) == '~' ? M + b.substring(1) : b.startsWith("?~") ? "?" + M + b.substring(2) : b.equals("air") || b.equals("ground") || b.startsWith("altar") || b.indexOf(':') >= 0 ? b : b.charAt(0) == '?' ? "?minecraft:" + b.substring(1) : "minecraft:" + b; names.add(n); ids.put(b, q = (short) (names.size() - 1)); } id[i] = q;
	}
	boolean air(int x, int y, int z) { String b = at(x, y, z); return b == null || b.equals("air") || b.startsWith("minecraft:light["); }
	boolean open(int x, int y, int z) { String b = at(x, y, z); return b != null && (b.equals("air") || b.startsWith("minecraft:light[")); }

	// ---- chance that is always the same
	double h(int x, int y, int z) { return Keep.hash(x + salt, y, z); }
	double soft(double x, double y, double z) { return Keep.soft(x + salt, y, z); }
	static int r(double v) { return (int) Math.round(v); }
	static double cos(double a) { return Math.cos(a); }
	static double sin(double a) { return Math.sin(a); }
	/** One of the stones of a wall: patches, not pepper. */
	String mix(String[] p, int x, int y, int z) { return p.length == 1 ? p[0] : p[Math.min(p.length - 1, Math.max(0, (int) ((soft(x * .27, y * .27, z * .27) * .72 + h(x, y, z) * .28) * p.length * 1.06 - .03 * p.length)))]; }
	static String face(double dx, double dz) { return Math.abs(dx) >= Math.abs(dz) ? dx > 0 ? "east" : "west" : dz > 0 ? "south" : "north"; }
	static String stair(String b, double dx, double dz, boolean top) { return b + "_stairs[facing=" + face(dx, dz) + (top ? ",half=top]" : "]"); }
	static String slab(String b, boolean top) { return b + "_slab[type=" + (top ? "top]" : "bottom]"); }

	/** Light without a lamp: a room this high stays black with torches on its walls. */
	void light(int x, int y, int z, int level) { if (open(x, y, z)) s(x, y, z, "light[level=" + level + "]"); }
	void glow(int ax, int ay, int az, int bx, int by, int bz, int step, int level) { for (int y = ay; y <= by; y += step) for (int z = az; z <= bz; z += step) for (int x = ax; x <= bx; x += step) light(x, y, z, level); }
	static final int APRON = 20; private byte[] near;
	/** How far a spot outside is from the place, up to APRON; 0: it belongs to it; 99: far away. */
	synchronized int away(int x, int z) {
		int W = w + 2 * APRON, D = d + 2 * APRON; if (near == null) { double[] v = new double[W * D]; for (int j = 0; j < D; j++) for (int i = 0; i < W; i++) v[j * W + i] = at(i - APRON + x0, 0, j - APRON + z0) != null ? 0 : 99;
			for (int j = 1; j < D; j++) for (int i = 1; i < W - 1; i++) { int k = j * W + i; v[k] = Math.min(Math.min(v[k], v[k - 1] + 1), Math.min(v[k - W] + 1, Math.min(v[k - W - 1], v[k - W + 1]) + 1.414)); } for (int j = D - 2; j >= 0; j--) for (int i = W - 2; i > 0; i--) { int k = j * W + i; v[k] = Math.min(Math.min(v[k], v[k + 1] + 1), Math.min(v[k + W] + 1, Math.min(v[k + W - 1], v[k + W + 1]) + 1.414)); }
			byte[] n = new byte[W * D]; for (int k = 0; k < n.length; k++) n[k] = (byte) Math.min(99, Math.ceil(v[k])); near = n; }
		int i = x - x0 + APRON, j = z - z0 + APRON; return i < 0 || j < 0 || i >= W || j >= D || near[j * W + i] > APRON ? 99 : near[j * W + i];
	}
	interface Spot { boolean at(int x, int z); }
	/** The land as it is, only even: its own grass or sand stays; what stands on it up to a height goes. */
	void land(Spot in, int clear) { for (int z = z0; z < z0 + d; z++) for (int x = x0; x < x0 + w; x++) if (in.at(x, z)) { s(x, 0, z, "ground"); for (int y = 1; y <= clear; y++) s(x, y, z, "air"); } }
	/** A room under the ground: floor at y. Walls are only put where nothing has been opened before, so rooms join. */
	void room(int ax, int az, int bx, int bz, int y, int tall, String[] wall, String[] floor) {
		int x1 = Math.min(ax, bx), x2 = Math.max(ax, bx), z1 = Math.min(az, bz), z2 = Math.max(az, bz);
		each(x1 - 1, y, z1 - 1, x2 + 1, y + tall + 1, z2 + 1, (x, b, z) -> { boolean in = x >= x1 && x <= x2 && z >= z1 && z <= z2; if (in && b > y && b <= y + tall) s(x, b, z, "air"); else if (!open(x, b, z)) s(x, b, z, mix(in && b == y ? floor : wall, x, b, z)); });
	}
	/** A passage with one corner, first along x. */
	void way(int ax, int az, int bx, int bz, int y, int half, int tall, String[] wall, String[] floor) { room(ax - (ax < bx ? half : -half), az - half, bx + (ax < bx ? half : -half), az + half, y, tall, wall, floor); room(bx - half, az, bx + half, bz, y, tall, wall, floor); }
	/** Steps down from (x, y, z) towards (dx, dz), roofed: n of them, half wide. */
	void down(int x, int y, int z, int dx, int dz, int half, int n, int tall, String brick, String[] wall) {
		for (int i = 0; i < n; i++) for (int u = -half - 1; u <= half + 1; u++) { int px = x + dx * i + (dx == 0 ? u : 0), pz = z + dz * i + (dz == 0 ? u : 0), f = y - i; for (int k = -1; k <= tall + 1; k++) { boolean in = Math.abs(u) <= half; if (in && k > 0 && k <= tall) s(px, f + k, pz, "air"); else if (in && k == 0) s(px, f, pz, stair(brick, -dx, -dz, false)); else if (f + k <= 0 && !open(px, f + k, pz)) s(px, f + k, pz, mix(wall, px, f + k, pz)); } }
	}

	// ---- solids
	interface Put { void at(int x, int y, int z); }
	static void each(int ax, int ay, int az, int bx, int by, int bz, Put f) { for (int y = Math.min(ay, by); y <= Math.max(ay, by); y++) for (int z = Math.min(az, bz); z <= Math.max(az, bz); z++) for (int x = Math.min(ax, bx); x <= Math.max(ax, bx); x++) f.at(x, y, z); }
	void box(int ax, int ay, int az, int bx, int by, int bz, String... p) { each(ax, ay, az, bx, by, bz, (x, y, z) -> s(x, y, z, mix(p, x, y, z))); }
	void hollow(int ax, int ay, int az, int bx, int by, int bz) { box(ax, ay, az, bx, by, bz, "air"); }
	/** Walls of a room, without floor and ceiling. */
	void walls(int ax, int ay, int az, int bx, int by, int bz, int t, String... p) { each(ax, ay, az, bx, by, bz, (x, y, z) -> { if (x < ax + t || x > bx - t || z < az + t || z > bz - t) s(x, y, z, mix(p, x, y, z)); }); }
	/** A ring or a drum: between two radii. */
	void drum(double cx, double cz, double in, double out, int ya, int yb, String... p) { int q = (int) Math.ceil(out); each(r(cx) - q, ya, r(cz) - q, r(cx) + q, yb, r(cz) + q, (x, y, z) -> { double c = Math.hypot(x - cx, z - cz); if (c <= out && c >= in) s(x, y, z, mix(p, x, y, z)); }); }
	void cone(double cx, double cz, double R, int y, double tall, double curve, String... p) { for (int k = 0; k <= tall; k++) { double q = R * Math.pow(1 - k / tall, curve); int g = y + k; drum(cx, cz, Math.max(0, q - 1.7), q, g, g, p); } }
	void dome(double cx, double cy, double cz, double R, double flat, double thick, String... p) { int q = (int) Math.ceil(R); each(r(cx) - q, r(cy), r(cz) - q, r(cx) + q, r(cy + R * flat) + 1, r(cz) + q, (x, y, z) -> { double c = Math.sqrt((x - cx) * (x - cx) + (y - cy) * (y - cy) / flat / flat + (z - cz) * (z - cz)); if (c <= R && c > R - thick) s(x, y, z, mix(p, x, y, z)); else if (c <= R - thick) s(x, y, z, "air"); }); }
	void blob(double cx, double cy, double cz, double rx, double ry, double rz, String... p) { each(r(cx - rx), r(cy - ry), r(cz - rz), r(cx + rx), r(cy + ry), r(cz + rz), (x, y, z) -> { double a = (x - cx) / rx, b = (y - cy) / ry, c = (z - cz) / rz; if (a * a + b * b + c * c <= 1.02) s(x, y, z, mix(p, x, y, z)); }); }
	void rod(double ax, double ay, double az, double bx, double by, double bz, double ra, double rb, String... p) {
		double q = Math.max(ra, rb), vx = bx - ax, vy = by - ay, vz = bz - az, n = vx * vx + vy * vy + vz * vz;
		each(r(Math.min(ax, bx) - q), r(Math.min(ay, by) - q), r(Math.min(az, bz) - q), r(Math.max(ax, bx) + q), r(Math.max(ay, by) + q), r(Math.max(az, bz) + q), (x, y, z) -> { double t = Math.max(0, Math.min(1, ((x - ax) * vx + (y - ay) * vy + (z - az) * vz) / n)), dx = x - ax - vx * t, dy = y - ay - vy * t, dz = z - az - vz * t, e = ra + (rb - ra) * t; if (dx * dx + dy * dy + dz * dz <= e * e + .2) s(x, y, z, mix(p, x, y, z)); });
	}
	/** Down to whatever is there. */
	void foot(int x, int z, int from, String... p) { for (int y = from; y >= y0; y--) { String b = mix(p, x, y, z); s(x, y, z, y < from - 3 ? "?" + b : b); } }

	// ---- parts of buildings
	/** A pointed or round arch cut through a wall that faces z; deep: from za to zb. */
	void arch(int cx, int y, int za, int zb, int half, int tall, boolean point, String... rim) { cut(cx, y, za, zb, half, tall, point, false, rim); }
	void archX(int cz, int y, int xa, int xb, int half, int tall, boolean point, String... rim) { cut(cz, y, xa, xb, half, tall, point, true, rim); }
	private void cut(int c, int y, int a, int b, int half, int tall, boolean point, boolean x, String... rim) {
		for (int u = -half - 1; u <= half + 1; u++) for (int v = 0; v <= tall + 1; v++) { boolean in = in(u, v, half, tall, point), edge = !in && (in(u - 1, v, half, tall, point) || in(u + 1, v, half, tall, point) || in(u, v - 1, half, tall, point)); if (!in && (!edge || rim.length == 0)) continue;
			for (int k = Math.min(a, b); k <= Math.max(a, b); k++) { int px = x ? k : c + u, pz = x ? c + u : k; s(px, y + v, pz, in ? "air" : mix(rim, px, y + v, pz)); } }
	}
	static boolean in(int u, int v, int half, int tall, boolean point) { if (Math.abs(u) > half || v < 0) return false; if (!point) { double k = half + .4; return v <= tall - half || Math.hypot(u, v - (tall - half)) <= k; } double R = half * 1.7 + .5, base = tall - Math.sqrt(Math.max(0, R * R - (R - half - .5) * (R - half - .5))); return v <= base || Math.hypot(Math.abs(u) + R - half - .5, v - base) <= R; }
	/** Glass with mullions in a wall that faces x (true) or z. */
	void window(int cx, int y, int cz, int half, int tall, boolean facesX, String rim, String... glass) {
		for (int u = -half - 1; u <= half + 1; u++) for (int v = -1; v <= tall + 1; v++) { boolean in = in(u, v, half, tall, true), edge = !in && (in(u - 1, v, half, tall, true) || in(u + 1, v, half, tall, true) || in(u, v - 1, half, tall, true) || v == -1 && Math.abs(u) <= half); if (!in && !edge) continue; int px = facesX ? cx : cx + u, pz = facesX ? cz + u : cz; s(px, y + v, pz, edge ? rim : half > 1 && u == 0 || half > 2 && v % 6 == 5 ? rim : glass[Math.floorMod((v / 2 + Math.abs(u)) * 7 + (u < 0 ? 1 : 0), glass.length)]); }
	}
	/** A round window full of petals. */
	void rose(int cx, int cy, int cz, double R, boolean facesX, String rim, String... glass) { int q = (int) Math.ceil(R); for (int u = -q; u <= q; u++) for (int v = -q; v <= q; v++) { double c = Math.hypot(u, v), a = Math.atan2(v, u); if (c > R) continue; boolean bar = c > R - 1.1 || Math.abs(c - R * .52) < .5 || c > R * .52 && Math.abs(Math.sin(a * 6)) < .9 / c * 3 || c < 1.3; int px = facesX ? cx : cx + u, pz = facesX ? cz + u : cz; s(px, cy + v, pz, bar ? rim : glass[c < R * .52 ? (int) Math.floorMod((long) Math.floor(a / .785), 2L) : Math.min(glass.length - 1, 1 + (int) Math.floorMod((long) Math.floor(a / .524), (long) Math.max(1, glass.length - 1)))]); } }
	/** Foot, shaft and head; round enough from r 2 on. */
	void column(double cx, double cz, int y, int top, double R, String brick, String line, String... p) {
		drum(cx, cz, 0, R, y, top, p); drum(cx, cz, 0, R + 1, y, y, line); drum(cx, cz, 0, R + 1, top, top, line); drum(cx, cz, 0, R + 2, top + 1, top + 1, line);
		int q = (int) Math.ceil(R + 2); for (int x = r(cx) - q; x <= r(cx) + q; x++) for (int z = r(cz) - q; z <= r(cz) + q; z++) { double c = Math.hypot(x - cx, z - cz); if (c > R && c <= R + 1 && air(x, y + 1, z)) s(x, y + 1, z, stair(brick, cx - x, cz - z, false)); if (c > R && c <= R + 1 && air(x, top - 1, z)) s(x, top - 1, z, stair(brick, cx - x, cz - z, true)); }
	}
	/** Steps that climb towards (dx, dz), n of them, half blocks to each side; what is above them is cleared. */
	void steps(int x, int y, int z, int dx, int dz, int half, int n, String brick, String... under) { for (int i = 0; i < n; i++) for (int u = -half; u <= half; u++) { int px = x + dx * i + (dx == 0 ? u : 0), pz = z + dz * i + (dz == 0 ? u : 0); for (int k = y; k < y + i; k++) s(px, k, pz, mix(under, px, k, pz)); s(px, y + i, pz, stair(brick, dx, dz, false)); for (int k = 1; k < 5; k++) s(px, y + i + k, pz, "air"); } }
	/** A stair that winds round a newel, one block up with every step. */
	void winder(double cx, double cz, double in, double out, int y, int top, double a0, String slab, String newel) {
		int q = (int) Math.ceil(out); double per = .5 / Math.max(.2, (in + out) * .5); for (int x = r(cx) - q; x <= r(cx) + q; x++) for (int z = r(cz) - q; z <= r(cz) + q; z++) { double c = Math.hypot(x - cx, z - cz); if (c > out) continue; if (c < in) { for (int k = y; k <= top; k++) s(x, k, z, newel); continue; } double a = Math.atan2(z - cz, x - cx) - a0; a -= Math.floor(a / 6.2832) * 6.2832; for (double t = a; ; t += 6.2832) { double up = t / per * .5; int k = y + (int) Math.floor(up); if (k >= top) break; s(x, k, z, up - Math.floor(up) < .5 ? slab(slab, false) : slab(slab, true)); for (int j = 1; j < 4; j++) if (k + j <= top + 3) s(x, k + j, z, "air"); } }
	}
	/** Battlements along the edge of a flat top: a predicate says where the edge is. */
	void teeth(int x, int y, int z, int n, String wall, String cap) { s(x, y, z, wall); if (Math.floorMod(n, 4) < 2) { s(x, y + 1, z, wall); s(x, y + 2, z, slab(cap, false)); } }
	void tower(double cx, double cz, double R, int y, int top, String brick, String line, String[] wall) { // a drum with bands, slits and a wider crown
		drum(cx, cz, R - 1.6, R, y, top, wall); for (int k = y + 8; k < top - 4; k += 9) drum(cx, cz, R - .7, R + .55, k, k, line); drum(cx, cz, R - 1.6, R + 1.2, top + 1, top + 1, wall); int q = (int) Math.ceil(R + 2); for (int x = r(cx) - q; x <= r(cx) + q; x++) for (int z = r(cz) - q; z <= r(cz) + q; z++) { double c = Math.hypot(x - cx, z - cz); if (c > R && c <= R + 1.2) s(x, top, z, stair(brick, cx - x, cz - z, true)); }
		for (int i = 0; i < 8; i++) { double a = i * Math.PI / 4 + .39; for (int k = y + 4 + i % 2 * 4; k < top - 3; k += 9) for (int j = 0; j < 3; j++) for (double e = R - 1.9; e <= R + .6; e += .5) { int x = r(cx + cos(a) * e), z = r(cz + sin(a) * e); if (at(x, k + j, z) != null && !open(x, k + j, z)) s(x, k + j, z, e > R - .8 && e < R + .1 ? "iron_bars" : "air"); } }
	}
	/** Merlons on the crown of a round tower. */
	void crown(double cx, double cz, double R, int y, String wall, String cap) { int n = r(R * 6.283), last = -9999; for (int i = 0; i < n * 2; i++) { double a = i * Math.PI / n; int x = r(cx + cos(a) * R), z = r(cz + sin(a) * R); if (x * 4096 + z == last) continue; last = x * 4096 + z; teeth(x, y, z, i / 2, wall, cap); } }
	/** A pitched roof along z (or x) with its ridge; eaves reach out by one. */
	void gable(int ca, int half, int y, int from, int to, boolean alongX, double pitch, String stairs, String ridge, String... p) {
		for (int u = -half - 1; u <= half + 1; u++) { double v = (half + 1 - Math.abs(u)) * pitch; int top = y + (int) Math.floor(v), low = y + (int) Math.floor(Math.max(0, v - pitch)); for (int k = Math.min(from, to) - 1; k <= Math.max(from, to) + 1; k++) for (int j = Math.min(low, top); j <= top; j++) { int x = alongX ? k : ca + u, z = alongX ? ca + u : k; s(x, j, z, u == 0 ? ridge : j == top && pitch <= 1 ? stair(stairs, alongX ? 0 : -u, alongX ? -u : 0, false) : mix(p, x, j, z)); } }
	}
	void gableWall(int ca, int half, int y, int at, boolean alongX, double pitch, String... p) { for (int u = -half; u <= half; u++) for (int j = y; j < y + (int) Math.floor((half + 1 - Math.abs(u)) * pitch); j++) { int x = alongX ? at : ca + u, z = alongX ? ca + u : at; s(x, j, z, mix(p, x, j, z)); } }
	/** The ceiling of a hall along z: a pointed vault with ribs every so many blocks. */
	void vault(int cx, int half, int y, int rise, int za, int zb, int every, int thick, String rib, String... p) {
		for (int u = -half - thick; u <= half + thick; u++) { double R = half * 1.25, q = Math.abs(u) + R - half, in = q > R ? -1 : Math.sqrt(R * R - q * q) * rise / Math.sqrt(R * R - (R - half) * (R - half)), R2 = R + thick, out = q > R2 ? -1 : Math.sqrt(R2 * R2 - q * q) * rise / Math.sqrt(R * R - (R - half) * (R - half)) + thick * .4;
			for (int z = Math.min(za, zb); z <= Math.max(za, zb); z++) for (int k = 0; k <= out; k++) { int m = Math.floorMod(z - za, every); if (k > in) s(cx + u, y + k, z, k <= in + 1 && Math.abs(u) < 2 ? rib : mix(p, cx + u, y + k, z)); else s(cx + u, y + k, z, k > in - 1.3 && m == 0 ? rib : k > in - 1 && Math.abs(u) == r(Math.abs(m - every / 2.0) / (every / 2.0) * half) ? rib : "air"); } }
	}
	/** Chains, a wheel of lights under them. */
	void chandelier(int x, int y, int z, int R, String wood, String light) { for (int k = y + 1; k < y + 40 && air(x, k, z); k++) s(x, k, z, "chain"); s(x, y, z, wood); for (int i = 0; i < 64; i++) { double a = i * Math.PI / 32; int px = x + r(cos(a) * R), pz = z + r(sin(a) * R); if (air(px, y, pz)) s(px, y, pz, wood); if (i % (R > 3 ? 4 : 8) == 0) { s(px, y - 1, pz, light + "[hanging=true]"); if (i % 16 == 0) for (int k = 1; k < R; k++) s(x + r(cos(a) * k), y, z + r(sin(a) * k), wood); } } }
	void cloth(int x, int y, int z, boolean facesX, int half, int len, String color, String mark) { for (int u = -half; u <= half; u++) for (int v = 0; v < len - (Math.abs(u) == half && half > 0 ? 1 : 0); v++) s(x + (facesX ? 0 : u), y - v, z + (facesX ? u : 0), u == 0 && v > 1 && v < len - 2 && v % 3 != 1 ? mark : color); }
	void chest(int x, int y, int z, String loot) { s(x, y, z, "air"); s(x, y + 1, z, "air"); chests.add(new Object[] {x, y, z, loot}); }
	void who(int x, int y, int z, int rank) { folk.add(new int[] {x, y, z, rank}); }
	/** Stands on the floor here, if there is one and nothing is in the way. */
	void put(int x, int y, int z, String b) { if (air(x, y, z) && !air(x, y - 1, z)) s(x, y, z, b); }
	/** Plants that hang on walls. */
	void overgrow(double much, int from, int to, String hang) { String[] f = {"north", "south", "west", "east"}; int[][] q = {{0, 1}, {0, -1}, {1, 0}, {-1, 0}}; for (int y = to; y >= from; y--) for (int z = z0 + 1; z < z0 + d - 1; z++) for (int x = x0 + 1; x < x0 + w - 1; x++) { String b = at(x, y, z); if (b == null || b.equals("air") || b.contains("vine") || b.contains("[") || b.contains("lantern") || h(x, y, z) * (.5 + soft(x * .1, y * .1, z * .1)) > much) continue; int i = (int) (h(z, x, y) * 4); int px = x + q[i][0], pz = z + q[i][1]; if (!open(px, y, pz)) continue; for (int n = 0; n < 2 + h(x, z, y) * 7 && open(px, y - n, pz); n++) s(px, y - n, pz, hang + "[" + f[i] + "=true]"); } }
}
