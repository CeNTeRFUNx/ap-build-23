package dev.center.arachnophobia.world;

import java.util.List;
import java.util.Random;

/**
 * The large things one finds between the trees: growths of the ground, giant trees, bones, carcasses of insects, plants that eat. Pure
 * arithmetic, no Minecraft in here, so that every one of them can be looked at before it is ever generated. Nothing leaves a radius of 15.
 */
public final class Marvel {
	public enum Type { SPIRES, CHIMNEY, RIBS, SKULL, SPINE, HAND, TREE, STUMP, LOG, ARCH, FUNNEL, EGGS, CARAPACE, CORPSE, CRYSTALS, TAR, TUSKS, NEEDLES, PITCHER, FLYTRAP, RAFFLESIA, ROOTS, SUNDEW, TUBES, COCOONS, CLAW, BOULDER, POOL, HOODOO, YOUNG, GROVE, DRIFT }
	/** What a land is made of. */
	public record Stuff(String soil, String rock, String rough, String moss, String log, String leaf, String lamp, String bone) { }
	/** firm: may replace the ground itself. */
	public interface Sink { void put(int x, int y, int z, String block, boolean firm); }

	private final Random r; private final Sink s; private final Stuff m; private final double a;
	private Marvel(Random r, Stuff m, Sink s) { this.r = r; this.m = m; this.s = s; a = r.nextDouble() * Math.PI * 2; }

	private interface Skin { String at(int x, int y, int z, double edge); }
	private static double hash(int x, int y, int z) { long h = x * 0x9E3779B97F4A7C15L ^ y * 0xC2B2AE3D27D4EB4FL ^ z * 0x165667B19E3779F9L; h ^= h >>> 32; h *= 0xD6E8FEB86659FD93L; h ^= h >>> 32; return (h >>> 11) * 0x1.0p-53; }
	private void put(double x, double y, double z, String b) { put(x, y, z, b, false); }
	private void put(double x, double y, double z, String b, boolean firm) { int i = (int) Math.floor(x + .5), j = (int) Math.floor(y + .5), k = (int) Math.floor(z + .5); if (b != null && i * i + k * k <= 225) s.put(i, j, k, b, firm || j <= 0 && !b.equals("air")); }
	/** hollow: share of the radius left empty; 0 is solid. */
	private void ball(double x, double y, double z, double rx, double ry, double rz, double hollow, Skin k) {
		for (int i = (int) Math.floor(x - rx); i <= Math.ceil(x + rx); i++) for (int j = (int) Math.floor(y - ry); j <= Math.ceil(y + ry); j++) for (int l = (int) Math.floor(z - rz); l <= Math.ceil(z + rz); l++) {
			double d = Math.sqrt(Math.pow((i - x) / rx, 2) + Math.pow((j - y) / ry, 2) + Math.pow((l - z) / rz, 2)); if (d <= 1.02 && d >= hollow) put(i, j, l, k.at(i, j, l, d));
		}
	}
	private void ball(double x, double y, double z, double q, String b) { ball(x, y, z, q, q, q, 0, (i, j, k, e) -> b); }
	private interface Path { double[] at(double t); }
	/** A limb along a curve, thinning from one radius to the other. */
	private void tube(Path p, double len, double r0, double r1, Skin k) { double step = .5 / len; for (double t = 0; t <= 1; t += step) { double[] c = p.at(t); double q = r0 + (r1 - r0) * t; if (q < .6) put(c[0], c[1], c[2], k.at((int) Math.floor(c[0] + .5), (int) Math.floor(c[1] + .5), (int) Math.floor(c[2] + .5), 0)); else ball(c[0], c[1], c[2], q, q, q, 0, k); } }
	private static Path line(double... v) { return t -> new double[] {v[0] + (v[3] - v[0]) * t, v[1] + (v[4] - v[1]) * t, v[2] + (v[5] - v[2]) * t}; }
	private static Path bend(double... v) { return t -> { double u = 1 - t; return new double[] {u * u * v[0] + 2 * u * t * v[3] + t * t * v[6], u * u * v[1] + 2 * u * t * v[4] + t * t * v[7], u * u * v[2] + 2 * u * t * v[5] + t * t * v[8]}; }; }
	private double rnd(double from, double to) { return from + (to - from) * r.nextDouble(); }
	private static double soft(double x, double y, double z) {
		int a = (int) Math.floor(x), b = (int) Math.floor(y), c = (int) Math.floor(z); double u = x - a, v = y - b, w = z - c, o = 0; u = u * u * (3 - 2 * u); v = v * v * (3 - 2 * v); w = w * w * (3 - 2 * w);
		for (int i = 0; i < 8; i++) o += hash(a + (i & 1), b + (i >> 1 & 1), c + (i >> 2)) * ((i & 1) == 1 ? u : 1 - u) * ((i >> 1 & 1) == 1 ? v : 1 - v) * ((i >> 2) == 1 ? w : 1 - w); return o;
	}
	/** One stone, a second one in long stains, a third in thin layers. */
	private Skin rocky(String x, String y, String z) { return (i, j, k, e) -> { double h = soft(i * .19 + 7, j * .30, k * .19); int l = Math.floorMod(j + (int) (soft(i * .1, 3, k * .1) * 4), 9); return l == 0 ? z : h > .62 ? y : x; }; }
	private Skin all(String b) { return (i, j, k, e) -> b; }
	private Skin boned() { return (i, j, k, e) -> hash(i, j, k) < .12 ? "crumbling_bone" : m.bone; }

	/** Draws one; the answer is where a chest may stand, or null. */
	public static int[] draw(Type t, Random r, Stuff m, Sink s) {
		java.util.LinkedHashMap<Long, Cell> all = new java.util.LinkedHashMap<>(); int[] chest = new Marvel(r, m, (x, y, z, b, f) -> { all.put(key(x, y, z), new Cell(x, y, z, b, f)); }).go(t);
		hold(all); for (Cell c : all.values()) s.put(c.x, c.y, c.z, c.b, c.firm); return chest;
	}
	private record Cell(int x, int y, int z, String b, boolean firm) { boolean solid() { return !b.equals("air") && !b.equals("minecraft:air"); } }
	private static long key(int x, int y, int z) { return (x + 512L) << 40 | (y + 512L) << 20 | z + 512L; }
	private static final int[][] SIDES = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
	private static List<Cell> spread(java.util.Map<Long, Cell> all, java.util.Set<Long> seen, Cell from) {
		List<Cell> part = new java.util.ArrayList<>(); if (!seen.add(key(from.x, from.y, from.z))) return part; part.add(from);
		for (int i = 0; i < part.size(); i++) { Cell c = part.get(i); for (int[] d : SIDES) { long k = key(c.x + d[0], c.y + d[1], c.z + d[2]); Cell n = all.get(k); if (n != null && n.solid() && seen.add(k)) part.add(n); } }
		return part;
	}
	/** Nothing hangs in the air: what does not touch the rest is tied to it by a step or two of its own stuff, and what is too far is left out. */
	private static void hold(java.util.LinkedHashMap<Long, Cell> all) {
		java.util.Set<Long> held = new java.util.HashSet<>(), seen = new java.util.HashSet<>(); List<Cell> body = new java.util.ArrayList<>(), cells = new java.util.ArrayList<>(all.values()); List<List<Cell>> loose = new java.util.ArrayList<>();
		for (Cell c : cells) if (c.y <= 0 && c.solid()) body.addAll(spread(all, held, c)); seen.addAll(held);
		for (Cell c : cells) if (c.solid()) { List<Cell> part = spread(all, seen, c); if (!part.isEmpty()) loose.add(part); }
		for (boolean more = true; more && !loose.isEmpty(); ) {
			more = false;
			for (var it = loose.iterator(); it.hasNext(); ) {
				List<Cell> part = it.next(); Cell from = null, to = null; int best = part.size() > 5 ? 7 : 3;
				for (Cell c : part) for (int i = -2; i <= 2; i++) for (int j = -3; j <= 3; j++) for (int k = -2; k <= 2; k++) { int d = Math.abs(i) + Math.abs(j) + Math.abs(k); if (d < best && held.contains(key(c.x + i, c.y + j, c.z + k))) { best = d; from = c; to = all.get(key(c.x + i, c.y + j, c.z + k)); } }
				if (from == null) continue;
				int x = from.x, y = from.y, z = from.z; while (Math.abs(x - to.x) + Math.abs(y - to.y) + Math.abs(z - to.z) > 1) { if (y != to.y) y += Integer.signum(to.y - y); else if (x != to.x) x += Integer.signum(to.x - x); else z += Integer.signum(to.z - z); Cell n = new Cell(x, y, z, from.b, from.firm); long k = key(x, y, z); if (all.get(k) == null || !all.get(k).solid()) all.put(k, n); held.add(k); body.add(n); }
				for (Cell c : part) held.add(key(c.x, c.y, c.z)); body.addAll(part); it.remove(); more = true;
			}
		}
		for (List<Cell> part : loose) for (Cell c : part) all.remove(key(c.x, c.y, c.z));
	}

	private int[] go(Type type) {
		double cs = Math.cos(a), sn = Math.sin(a);
		switch (type) {
			case SPIRES -> { // the ground has grown horns: twisted, full of pores that glow from inside
				int n = 4 + r.nextInt(4); Skin k = rocky(m.soil, m.rock, m.rough);
				for (int i = 0; i < n; i++) {
					double g = a + i * 2.4, d = i == 0 ? 0 : rnd(3, 8), h = (i == 0 ? rnd(15, 24) : rnd(5, 14)), lean = rnd(2, 5), w = 1.6 + h * .11, x = Math.cos(g) * d, z = Math.sin(g) * d, tw = rnd(2, 4), bo = g + rnd(-1, 1);
					tube(t -> new double[] {x + Math.cos(bo) * lean * t * t + Math.cos(t * tw * 3) * .9 * t, -2 + (h + 2) * t, z + Math.sin(bo) * lean * t * t + Math.sin(t * tw * 3) * .9 * t}, h, w, .4, (p, q, l, e) -> e > .72 && hash(p * 3, q, l * 3) < .035 ? m.lamp : q > h * .82 ? m.bone : k.at(p, q, l, e));
				}
			}
			case CHIMNEY -> { // a city of termites: ribs of clay round a dark shaft
				double h = rnd(15, 24), w = rnd(4.2, 5.6); int n = 7 + r.nextInt(3); Skin k = rocky(m.soil, m.rough, m.rock);
				for (int y = -2; y <= h; y++) { double q = Math.max(0, y / h), rr = w * (1 - .72 * Math.pow(q, 1.4)); for (int x = -8; x <= 8; x++) for (int z = -8; z <= 8; z++) { double d = Math.hypot(x, z), g = Math.atan2(z, x) + a, e = rr * (1 + .28 * Math.max(0, Math.sin(g * n + y * .12))); if (d <= e && !(d < rr * .34 && y > 0)) put(x, y, z, d > e - 1.1 && hash(x, y, z) < .03 && y > 2 ? m.lamp : y % 5 == 0 && d > e - 1 ? m.rock : k.at(x, y, z, d)); } }
				for (int i = 0; i < 4; i++) { double g = a + i * 1.7, d = rnd(5.5, 9), hh = rnd(3, 9); tube(line(Math.cos(g) * d, -2, Math.sin(g) * d, Math.cos(g) * (d - 1), hh, Math.sin(g) * (d - 1)), hh, 2, .6, k); }
				for (int y = 1; y <= 2; y++) for (double d = 0; d < 9; d += .5) put(cs * d, y, sn * d, "air", true);
				return new int[] {0, 1, 0};
			}
			case RIBS -> { // half a ribcage standing out of the ground, a man walks through it upright
				double len = rnd(21, 26), hh = rnd(9, 12); int n = 6 + r.nextInt(2); Skin k = boned();
				tube(t -> new double[] {cs * (t - .5) * len, hh + 1.4 * Math.sin(t * Math.PI) - 3.4 * Math.pow(Math.abs(t - .45) * 2, 3), sn * (t - .5) * len}, len, 1.5, 1.1, k);
				for (int i = 0; i < n; i++) { double t = (i + .5) / n, c = (t - .5) * len * .92, wide = 7.4 * Math.sin(Math.PI * (.2 + t * .66)), top = hh + 1.2 * Math.sin(t * Math.PI) - 2.4 * Math.pow(Math.abs(t - .45) * 2, 3); boolean broken = r.nextInt(6) == 0; for (int q = -1; q <= 1; q += 2) { double w = wide * q; tube(bend(cs * c, top, sn * c, cs * c - sn * w * 1.75, top * .8, sn * c + cs * w * 1.75, cs * (c + 1) - sn * w * .75, broken ? top * .5 : -2, sn * (c + 1) + cs * w * .75), top * 1.6, .8, .4, k); } }
				for (int i = 0; i < 26; i++) { double u = rnd(-.45, .45) * len, v = rnd(-4, 4); put(cs * u - sn * v, 0, sn * u + cs * v, r.nextInt(3) == 0 ? "bone_gravel" : m.moss, true); }
				return new int[] {0, 1, 0};
			}
			case SKULL -> { // of nothing that has a name: four sockets, a jaw of tusks
				double w = rnd(5, 6.6); Skin k = boned();
				ball(0, w * .55, 0, w, w * .95, w * 1.15, .74, (x, y, z, e) -> hash(x, y, z) < .10 ? "crumbling_bone" : m.bone);
				double fx = 0, fz = w * 1.1; // looks south in its own frame
				for (int q = -1; q <= 1; q += 2) { ball(q * w * .46, w * .74, fz * .82, w * .27, w * .25, w * .5, 0, all("air!")); ball(q * w * .46, w * .74, fz * .42, .7, .7, .7, 0, all(m.lamp)); ball(q * w * .80, w * 1.0, fz * .52, w * .15, w * .15, w * .4, 0, all("air!")); double o = q; tube(bend(o * w * .7, w * 1.2, -w * .2, o * w * 1.9, w * 1.5, -w * .1, o * w * 1.8, w * 2.3, w * .7), w * 2.4, 1.3, .4, k); tube(bend(o * w * .5, w * .3, fz * .9, o * w * .75, -.6, fz * 1.25, o * w * .2, -1, fz * 1.45), w, .9, .4, k); }
				ball(0, w * .42, fz * .95, w * .12, w * .2, w * .4, 0, all("air!")); for (int i = -3; i <= 3; i++) for (int y = -1; y <= 1; y++) if (i != 0) put(i * w * .17, y + .4, fz * (1.02 - Math.abs(i) * .05), m.bone);
				for (double d = fz * .4; d < fz * 1.5; d += .5) for (int x = -1; x <= 1; x++) for (int y = 1; y <= 2; y++) put(x, y, d, "air", true);
				return new int[] {0, 1, (int) (-w * .4)};
			}
			case SPINE -> { // it dives and comes up again, link by link
				double loops = 1 + r.nextInt(2), hh = rnd(6, 9); int n = 15; Skin k = boned();
				for (int i = 0; i < n; i++) { double t = i / (n - 1.0), u = (t - .5) * 28, v = 3 * Math.sin(t * 5 + a), y = hh * Math.sin(t * Math.PI * (loops * 2 - .6) + .2) , x = cs * u - sn * v, z = sn * u + cs * v; if (y < -3) continue; double q = 1.5 + .7 * Math.sin(t * Math.PI); ball(x, y, z, q, q, q, 0, k); for (int o = -1; o <= 1; o += 2) { int oo = o; double yy = y, qq = q; tube(line(x, y, z, x - sn * oo * (q + 2.4), yy - 1, z + cs * oo * (qq + 2.4)), 4, .8, .4, k); } tube(line(x, y + q - .5, z, x - cs * 1.5, y + q + 2.4, z - sn * 1.5), 3, .7, .4, k); }
			}
			case HAND -> { // five fingers and a palm; it was not reaching for the sky, it was being pulled down
				Skin k = boned(); double h = rnd(9, 13); ball(0, 1.6, 0, 4, 2.6, 3, 0, k);
				for (int i = 0; i < 5; i++) { double g = (i - 2) * .42, w = i == 0 ? 5.4 : 0, bx = (i - 2) * 1.9, l = h * (i == 0 ? .55 : i == 2 ? 1.08 : i == 4 ? .74 : 1), x1 = bx * 1.5 - (i == 0 ? 2.4 : 0), x2 = bx * 1.9 - (i == 0 ? 2.4 : 0), x3 = bx * 1.7 + (i == 0 ? 0 : 0), f = 1.6;
					double[][] j = {{bx, 2, 0}, {x1, l * .52 + 1, -f}, {x2, l * .84 + 1, 1.2}, {x3, l * .9, 4.8}}; for (int q = 0; q < 3; q++) { double[] p = j[q], o = j[q + 1]; tube(line(turn(p, o)), 5, q == 0 ? 1.15 : .95, q == 2 ? .4 : .8, k); double[] v = turn(o, o); if (q < 2) ball(v[0], v[1], v[2], 1.35, m.bone); } }
			}
			case BOULDER -> { // rounded by rain, bedded in the grass, moss where the sun does not reach
				Skin k = rocky(m.rock, m.rough, m.rock); int n = 2 + r.nextInt(3);
				for (int i = 0; i < n; i++) { double g = a + i * 2.2, d = i == 0 ? 0 : rnd(4, 7), q = i == 0 ? rnd(2.8, 4.4) : rnd(1.1, 2.2), x = Math.cos(g) * d, z = Math.sin(g) * d, fx = rnd(.85, 1.3), fz = rnd(.85, 1.2), y = q * .30; ball(x, y, z, q * fx, q * .82, q * fz, 0, (u, v, w, e) -> { double w2 = e + .16 * soft(u * .6, v * .6, w * .6); return w2 > 1.06 ? null : v > y + q * .30 && soft(u * .4, 4, w * .4) > .36 && e > .55 ? m.moss : k.at(u, v, w, e); }); for (int t = 0; t < 9; t++) { double f = rnd(0, 6.28), c = q * 1.15 + rnd(0, 1.6); put(x + Math.cos(f) * c, 1, z + Math.sin(f) * c, "flora:" + r.nextInt(3)); } }
			}
			case POOL -> { // clear water with a shore of loose stones, reeds on one side
				double w = rnd(4.5, 7.5); for (int x = -11; x <= 11; x++) for (int z = -11; z <= 11; z++) { double d = Math.hypot(x, z), g = Math.atan2(z, x), e = w * (1 + .20 * Math.sin(g * 2 + a) + .10 * Math.sin(g * 5 + a * 3)); if (d > e + 1.8) continue;
					if (d <= e) { int deep = 1 + (int) Math.round((1 - d / e) * 2.6); for (int y = 5; y > 0; y--) put(x, y, z, "air", true); for (int y = 0; y > -deep; y--) put(x, y, z, "minecraft:water", true); put(x, -deep, z, m.soil, true); put(x, -deep - 1, z, m.rock, true); if (d > e * .45 && hash(x, 2, z) < .10) put(x, 1, z, "minecraft:lily_pad"); }
					else { double h = soft(x * .5, 1, z * .5); put(x, 0, z, h > .6 ? m.rock : h > .35 ? m.moss : m.soil, true); put(x, -1, z, m.soil, true); if (h > .72) put(x, 1, z, m.rock); else if (hash(x, 5, z) < .5) put(x, 1, z, "flora:" + (Math.sin(g + a) > 0 ? 0 : 1)); } }
			}
			case HOODOO -> { // soft rock washed away under hard caps: a family of pillars in layers
				int n = 3 + r.nextInt(3); double big = rnd(12, 19); for (int i = 0; i < n; i++) { double g = a + i * 2.4, d = i == 0 ? 0 : rnd(4.5, 9), h = i == 0 ? big : big * rnd(.35, .75), x0 = Math.cos(g) * d, z0 = Math.sin(g) * d, w = 1.5 + h * .11; for (int y = -3; y <= h; y++) { double q = Math.max(0, y / h), cap = q > .86 ? 1.25 : q > .78 ? .72 : 1 - .30 * q + .13 * Math.sin(y * 1.25 + i) + (q < .16 ? (.16 - q) * 3.4 : 0), e = w * cap; int l = Math.floorMod(y + i, 7); String b = q > .86 ? m.rock : l < 1 ? m.rough : l < 4 ? m.soil : m.rock; for (int x = -7; x <= 7; x++) for (int z = -7; z <= 7; z++) if (Math.hypot(x, z) <= e + .5 * soft((x0 + x) * .5, y * .2, (z0 + z) * .5)) put(x0 + x, y, z0 + z, b); } }
			}
			case YOUNG -> { // a tree of the size the game likes, but with boughs and a crown of cushions
				double h = rnd(7, 12), lean = rnd(.4, 2.4), tx = cs * lean, tz = sn * lean; Path p = bend(0, -1, 0, 0, h * .6, 0, tx, h, tz); tube(p, h + 1, .5, .5, all(m.log)); for (int i = 0; i < 3; i++) { double g = a + i * 2.1; put(Math.cos(g) * .9, 0, Math.sin(g) * .9, m.log); if (h > 9) put(Math.cos(g) * .9, 1, Math.sin(g) * .9, i == 0 ? m.log : null); }
				crown(tx, h + .6, tz, rnd(2.6, 3.4)); int n = 3 + r.nextInt(2); for (int i = 0; i < n; i++) { double g = a + .5 + i * 6.283 / n, d = rnd(2.2, 3.4), y = h - rnd(1, 3.4); double[] f = p.at(.55 + .1 * i); tube(line(f[0], f[1], f[2], tx + Math.cos(g) * d, y, tz + Math.sin(g) * d), 4, .4, .4, all(m.log)); crown(tx + Math.cos(g) * d, y + .4, tz + Math.sin(g) * d, rnd(1.9, 2.7)); }
			}
			case GROVE, DRIFT -> { } // these follow the ground: see Wonders
			case TREE -> tree();
			case STUMP -> { // of a tree older than the hill; somebody lives in it
				double w = rnd(6.2, 8.4), h = rnd(6, 10); String bark = m.log;
				for (int y = -2; y <= h + 3; y++) for (int x = -13; x <= 13; x++) for (int z = -13; z <= 13; z++) { double d = Math.hypot(x, z), g = Math.atan2(z, x), e = w + 1.1 * Math.sin(g * 5 + a) + .5 * Math.sin(g * 11) + Math.max(0, 3 - y) * (1.1 + .9 * Math.sin(g * 5 + a)), top = h + 2.6 * Math.sin(g * 7 + a * 3) * Math.cos(g * 3); if (d > e || y > top) continue; boolean wall = d > w - 1.8 || y <= 0; if (wall) put(x, y, z, d > e - 1.2 ? hash(x >> 1, y >> 1, z >> 1) < .22 && y < h * .7 ? m.moss : bark : y <= 0 ? m.moss : "stripped"); else put(x, y, z, "air", true); }
				for (int y = 1; y <= 3; y++) for (double d = w - 4; d < w + 5; d += .5) for (int q = -1; q <= 1; q++) put(cs * d - sn * q, y, sn * d + cs * q, "air", true);
				for (int i = 0; i < 9; i++) { double g = a + 1 + i * .55, y = rnd(1, h - 1), d = w + .8 + Math.max(0, 3 - y); for (double u = -1.6; u <= 1.6; u += .5) for (double v = 0; v <= 1.9 - Math.abs(u) * .6; v += .5) put(Math.cos(g) * (d + v) - Math.sin(g) * u, y, Math.sin(g) * (d + v) + Math.cos(g) * u, "minecraft:brown_mushroom_block"); }
				for (int i = 0; i < 5; i++) { double g = a + 2 + i, d = rnd(2, w - 3); put(Math.cos(g) * d, 1, Math.sin(g) * d, i == 0 ? m.lamp : "egg_sac"); }
				return new int[] {(int) Math.round(-cs * (w - 3.4)), 1, (int) Math.round(-sn * (w - 3.4))};
			}
			case LOG -> { // fallen, hollow, long enough for a street
				double w = rnd(3.4, 4.6), len = 28; for (double u = -len / 2; u <= len / 2; u += .5) for (int i = -7; i <= 7; i++) for (int y = -1; y <= 10; y++) { double d = Math.hypot(i, y - w * .72), e = w + .4 * Math.sin(Math.atan2(y - w, i) * 6 + u * .3); double end = len / 2 - 2.5 * hash(i, y, u > 0 ? 1 : 2); if (d > e || Math.abs(u) > end) continue; double x = cs * u - sn * i, z = sn * u + cs * i; if (d > w - 1.5) { if (hash((int) u >> 2, i >> 1, 7) < .05 && y > w) continue; put(x, y, z, d > e - 1 && y > w ? hash((int) u, i, y) < .5 ? m.moss : m.log : m.log); } else if (y > 0) put(x, y, z, "air", true); }
				for (int i = 0; i < 5; i++) { double u = rnd(-11, 11), q = r.nextBoolean() ? 1 : -1; tube(line(cs * u, w * 1.4, sn * u, cs * (u + 2) - sn * q * 5, w * 1.4 + rnd(2, 6), sn * (u + 2) + cs * q * 5), 6, 1, .5, all(m.log)); }
				for (double u = -10; u < 11; u += 5) put(cs * u, w * 1.62, sn * u, m.lamp); return new int[] {0, 1, 0};
			}
			case ARCH -> { // a gate the wind cut, hung with silk
				double wide = rnd(9, 12.5), h = rnd(10, 16); Skin k = rocky(m.rock, m.rough, m.soil);
				tube(t -> new double[] {cs * Math.cos(Math.PI * t) * wide, -2 + (h + 2) * Math.pow(Math.sin(Math.PI * t), .7), sn * Math.cos(Math.PI * t) * wide}, wide * 3, 2.6, 2.2, (x, y, z, e) -> y > h - .5 && e > .6 ? m.moss : k.at(x, y, z, e));
				for (double u = -wide + 2; u <= wide - 2; u += 1) { double top = h * Math.pow(Math.max(0, 1 - Math.pow(u / wide, 2)), .35) - 2; int l = 1 + (int) (hash((int) (u * 3), 5, 1) * 6); for (int i = 0; i < l; i++) put(cs * u, top - i, sn * u, i == l - 1 && l > 4 ? "cocoon" : "minecraft:cobweb"); }
				for (int q = -1; q <= 1; q += 2) for (int i = 0; i < 4; i++) { double g = rnd(0, 6.28), d = rnd(2, 4); ball(cs * wide * q + Math.cos(g) * d, 0, sn * wide * q + Math.sin(g) * d, rnd(1, 2), rnd(1, 2), rnd(1, 2), 0, k); }
			}
			case FUNNEL -> { // smooth walls, loose edges, and at the bottom something waits
				double w = rnd(7, 10); for (int x = -13; x <= 13; x++) for (int z = -13; z <= 13; z++) { double d = Math.hypot(x, z); if (d > w + 3) continue; int deep = d < w ? (int) Math.round((w - d) * .62) : 0, rim = d >= w - 1 && d < w + 2 && hash(x, 1, z) < .7 ? 1 : 0; for (int y = 6; y > -deep; y--) if (d < w) put(x, y, z, "air", true); put(x, -deep, z, d < 1.6 ? "bone_gravel" : m.soil, true); put(x, -deep - 1, z, m.soil, true); if (rim > 0) put(x, 1, z, m.soil); }
				int b = (int) Math.round(w * .62); for (int i = 0; i < 5; i++) { double g = a + i * 1.3, d = rnd(2, w - 2); put(Math.cos(g) * d, 1 - Math.round((w - d) * .62), Math.sin(g) * d, "skull_pile"); } return new int[] {0, 1 - b, 0};
			}
			case EGGS -> { // as high as a man and warm to the hand
				int n = 7 + r.nextInt(6); for (int i = 0; i < n; i++) { double g = a + i * 2.4, d = 1.9 * Math.sqrt(i) * 1.7, q = rnd(1.3, 2.7), x = Math.cos(g) * d, z = Math.sin(g) * d; boolean open = r.nextInt(4) == 0; ball(x, q * 1.05, z, q, q * 1.45, q, .55, (p, y, l, e) -> open && y > q * 1.5 + hash(p, 1, l) ? null : hash(p, y, l) < .13 ? m.lamp : i(p, y, l)); if (!open) put(x, q, z, m.lamp); }
				for (int x = -9; x <= 9; x++) for (int z = -9; z <= 9; z++) if (Math.hypot(x, z) < 8 + hash(x, 2, z) * 2) put(x, 0, z, hash(x, 3, z) < .6 ? "webbed_soil" : "silk_block", true); return new int[] {0, 1, 0};
			}
			case CARAPACE -> { // the beetle is long gone, its back is a roof
				double w = rnd(6, 8), len = w * 1.45; for (int x = -14; x <= 14; x++) for (int z = -14; z <= 14; z++) for (int y = 0; y <= 13; y++) { double u = cs * x + sn * z, v = -sn * x + cs * z, d = Math.sqrt(Math.pow(u / len, 2) + Math.pow(v / w, 2) + Math.pow(y / (w * .86), 2)); if (d > 1 || d < .82) { if (d < .82 && y > 0) put(x, y, z, "air", true); continue; } boolean seam = Math.abs(v) < .7, stripe = Math.floorMod((int) Math.round(v * 1.2), 4) == 0, neck = Math.abs(u - len * .38) < .8; if (y < 3 + 1.5 * Math.sin(u) && u > len * .55 && Math.abs(v) < 2.2) continue; put(x, y, z, seam ? "chitin_pillar" : neck ? "chiseled_chitin" : stripe ? "chitin_bricks" : hash(x, y, z) < .05 ? null : "cracked_chitin_bricks"); }
				tube(bend(cs * len * .8, w * .4, sn * len * .8, cs * len * 1.3, w * .5, sn * len * 1.3, cs * len * 1.25, w * 1.7, sn * len * 1.25), 10, 1.5, .5, all("chitin_bricks")); // the horn
				for (int i = 0; i < 6; i++) { double u = (i / 2 - 1) * w * .8, q = i % 2 == 0 ? 1 : -1, v = w * .85 * q; tube(bend(cs * u - sn * v, 1.5, sn * u + cs * v, cs * u - sn * v * 1.4, 3.6, sn * u + cs * v * 1.4, cs * (u - 1) - sn * v * 1.62, -1, sn * (u - 1) + cs * v * 1.62), 7, .9, .5, all("chitin_pillar")); }
				put(0, w * .6, 0, m.lamp); return new int[] {0, 1, 0};
			}
			case CORPSE -> { // she died on her back; the legs closed over her like a cage
				Skin k = (x, y, z, e) -> hash(x >> 1, y, z >> 1) < .22 ? "webbed_silkstone" : hash(x, y, z) < .1 ? null : "chitin_bricks"; ball(-cs * 5, 2.6, -sn * 5, 5.6, 4.4, 5.6, .74, (x, y, z, e) -> y > 5 && hash(x, y, z) < .3 ? null : k.at(x, y, z, e)); ball(cs * 3.6, 2, sn * 3.6, 3.6, 2.8, 3.6, 0, k);
				for (int i = 0; i < 8; i++) { int q = i % 2 == 0 ? 1 : -1, j = i / 2; double u = 5.4 - j * 1.7, v = 3 * q, x = cs * u - sn * v, z = sn * u + cs * v, out = 6.4 + (j == 1 || j == 2 ? 1.6 : 0), top = 10 + (j % 2) * 3 + r.nextInt(2), fan = (1.5 - j) * 2.4; tube(bend(x, 3, z, cs * (u + fan) - sn * (out * 1.5 * q), 6, sn * (u + fan) + cs * (out * 1.5 * q), cs * (u + fan) - sn * (out * q), top, sn * (u + fan) + cs * (out * q)), 12, 1.25, .9, all("chitin_pillar")); tube(bend(cs * (u + fan) - sn * (out * q), top, sn * (u + fan) + cs * (out * q), cs * (u + fan * .6) - sn * (out * .5 * q), top + 3, sn * (u + fan * .6) + cs * (out * .5 * q), cs * u - sn * (1.2 * q), top - 3.5, sn * u + cs * (1.2 * q)), 9, .9, .4, all("chitin_bricks")); }
				for (int q = -1; q <= 1; q += 2) tube(bend(cs * 6.6 - sn * q, 2, sn * 6.6 + cs * q, cs * 10 - sn * q * 1.6, 3.6, sn * 10 + cs * q * 1.6, cs * 10.6 - sn * q * .4, 0, sn * 10.6 + cs * q * .4), 5, 1.1, .4, all(m.bone)); for (int y = 1; y <= 3; y++) for (double d = 3; d < 8; d += .5) for (int q = -1; q <= 1; q++) put(-cs * 5 - sn * d + cs * q, y, -sn * 5 + cs * d + sn * q, "air", true);
				put(-cs * 5, 5, -sn * 5, "web_eggs"); return new int[] {(int) Math.round(-cs * 6), 1, (int) Math.round(-sn * 6)};
			}
			case CRYSTALS -> { int n = 6 + r.nextInt(5); for (int i = 0; i < n; i++) { double g = a + i * 2.4, tilt = i == 0 ? .1 : rnd(.3, .9), h = i == 0 ? rnd(11, 17) : rnd(4, 11), w = i == 0 ? 2.1 : rnd(.9, 1.6); tube(line(0, -2, 0, Math.cos(g) * Math.sin(tilt) * h, Math.cos(tilt) * h, Math.sin(g) * Math.sin(tilt) * h), h, w, .4, (x, y, z, e) -> hash(x, y, z) < .16 ? "prism_lamp" : hash(x, y, z) < .5 ? "rose_crystal" : "prism_crystal"); } ball(0, -.4, 0, 5, 1.6, 5, 0, rocky("geode_cobble", m.rock, "crystal_moss")); }
			case TAR -> { // it does not dry and it does not give back
				double w = rnd(6, 9); for (int x = -13; x <= 13; x++) for (int z = -13; z <= 13; z++) { double d = Math.hypot(x, z) + 1.6 * Math.sin(Math.atan2(z, x) * 3 + a) + hash(x, 1, z); if (d < w) { put(x, 0, z, d < w - 1.4 ? "tar_block" : m.rough, true); put(x, -1, z, "tar_block", true); } else if (d < w + 1.6) put(x, hash(x, 4, z) < .4 ? 1 : 0, z, m.rough, true); }
				Skin k = boned(); for (int i = 0; i < 5; i++) { double g = a + i * 1.26, d = rnd(1, w - 2), h = rnd(2, 6), x = Math.cos(g) * d, z = Math.sin(g) * d; tube(bend(x, -1, z, x + 1, h, z + 1, x + rnd(-3, 3), h * .8, z + rnd(-3, 3)), h * 1.4, 1, .4, k); } for (int i = 0; i < 4; i++) { double g = a + i * 1.6 + .5, d = rnd(0, w - 3); ball(Math.cos(g) * d, .4, Math.sin(g) * d, 1.1, "tar_block"); }
			}
			case TUSKS -> { // two and two, curved towards each other, ice in the grooves
				Skin k = (x, y, z, e) -> y > 9 ? m.bone : hash(x, y, z) < .16 ? "minecraft:packed_ice" : m.bone; int n = 2 + r.nextInt(2); for (int i = 0; i < n; i++) for (int q = -1; q <= 1; q += 2) { double u = (i - (n - 1) / 2.0) * 7, w = 7.5 - i, h = rnd(9, 15) - i * 2; tube(bend(cs * u - sn * w * q, -2, sn * u + cs * w * q, cs * (u + 1) - sn * (w + 3) * q, h * .8, sn * (u + 1) + cs * (w + 3) * q, cs * (u + 4) - sn * 1.6 * q, h, sn * (u + 4) + cs * 1.6 * q), h * 1.6, 1.9, .4, k); } }
			case NEEDLES -> { // stones on stones; who balanced them?
				int n = 4 + r.nextInt(3); Skin k = rocky(m.rock, m.rough, m.moss); for (int i = 0; i < n; i++) { double g = a + i * 2.4, d = i == 0 ? 0 : rnd(4, 10), h = i == 0 ? rnd(14, 22) : rnd(5, 13), x = Math.cos(g) * d, z = Math.sin(g) * d; for (int y = -2; y <= h; y++) { double q = (y + 2) / (h + 2), w = (i == 0 ? 2.6 : 1.8) * (1 - .55 * Math.sin(q * 2.6)) + .3; ball(x + .5 * Math.sin(y * .5 + i), y, z + .4 * Math.cos(y * .4), w, .6, w, 0, k); } double c = i == 0 ? 4 : 2.6; ball(x + .5 * Math.sin(h * .5 + i), h + c * .5, z, c, c * .62, c * .9, 0, (p, y, l, e) -> y > h + c * .75 && e > .7 ? m.moss : k.at(p, y, l, e)); } }
			case PITCHER -> { // the lid is open, the smell is sweet, the walls are slippery
				int n = 2 + r.nextInt(3); for (int i = 0; i < n; i++) { double g = a + i * 2.3, d = i == 0 ? 0 : 7, h = i == 0 ? rnd(8, 11) : rnd(4.5, 7), w = h * .30, x0 = Math.cos(g) * d, z0 = Math.sin(g) * d; for (int y = 0; y <= h; y++) { double q = y / h, rr = w * (.55 + .75 * Math.sin(Math.min(1, q * 1.15) * 2.3)); boolean lip = y >= h - 1; if (lip) rr += .8; for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) { double e = Math.hypot(x, z); if (e > rr + .3) continue; if (y < 1 || e > rr - 1) put(x0 + x, y, z0 + z, lip ? "petal_rose" : hash(x, y >> 1, z) < .24 ? "petal_blush" : "blade_block", false); else put(x0 + x, y, z0 + z, y < h * .45 ? "venom_slime" : "air", true); } } double f = g + Math.PI; for (double u = 0; u <= w * 2.6; u += .5) { double e = w * 1.1 * Math.sin(Math.PI * Math.min(1, u / (w * 2.6) * .8 + .2)); for (double v = -e; v <= e; v += .5) put(x0 + Math.cos(f) * (w + .6 - u) - Math.sin(f) * v, h + 1 + Math.min(3.4, u * .8 + .4) - .05 * v * v, z0 + Math.sin(f) * (w + .6 - u) + Math.cos(f) * v, Math.abs(v) < .4 ? "blade_vein" : "petal_rose"); } leaf(x0, z0, g, h * .2, 7); leaf(x0, z0, g + 2, h * .1, 6); }
			}
			case FLYTRAP -> { // a flower, not a head: a rosette on the ground, every trap lies on it open to the sky like a book
				int n = 3 + r.nextInt(3);
				for (int i = 0; i < n; i++) {
					double g = a + i * 6.283 / n + rnd(-.25, .25), h = i == 0 ? rnd(6, 8) : rnd(2.5, 5.5), out = i == 0 ? 1.5 : rnd(6, 7.5), cg = Math.cos(g), sg = Math.sin(g), w = i == 0 ? 4.2 : rnd(2.8, 3.8), open = rnd(.75, 1.0);
					tube(bend(cg * .6, -1, sg * .6, cg * out * .35, h * 1.05, sg * out * .35, cg * out, h, sg * out), h + out, 1.1, .8, (x, y, z, e) -> hash(x, y, z) < .2 ? "blade_vein" : "blade_block");
					for (int side = -1; side <= 1; side += 2) for (double u = -w; u <= w; u += .4) {
						double top = w * 1.15 * Math.sqrt(Math.max(0, 1 - Math.pow(u / w, 2)));
						for (double v = 0; v <= top; v += .4) { // v runs from the hinge to the rim, the lobe bends inwards
							double f = v / (w * 1.15), side_ = side * (.4 + Math.sin(f * 1.5) * w * open), y = h + .6 + v * .86, cup = .5 * Math.pow(u / w, 2), x = side_ + side * cup * -.6;
							double px = cg * out + cg * u - sg * x, pz = sg * out + sg * u + cg * x; boolean rim = v > top - .5;
							put(px, y, pz, rim ? "blade_block" : v < 1 ? "petal_blush" : "petal_rose"); put(px - sg * side, y - .5, pz + cg * side, "blade_block");
							if (rim && Math.floorMod((int) Math.floor(u * 2.5 + 40), 5) == 0) for (int q = 1; q <= 2; q++) if (q == 1 || w > 3.4) put(px, Math.floor(y + .5) + q, pz, "minecraft:birch_fence");
						}
					}
				}
				for (int i = 0; i < 7; i++) leaf(0, 0, a + i * .9 + .4, 0, 8);
			}
			case RAFFLESIA -> { double w = rnd(6.5, 9); for (int i = 0; i < 5; i++) { double g = a + i * 1.2566; for (double u = 1; u <= w; u += .5) { double e = w * .43 * Math.sin(Math.PI * Math.min(1, u / w * .84 + .12)); for (double v = -e; v <= e; v += .5) { double y = 1 + 2.4 * Math.sin(u / w * 2.7) - .06 * v * v; int px = (int) Math.floor(u), pv = (int) Math.floor(v); put(Math.cos(g) * u - Math.sin(g) * v, y, Math.sin(g) * u + Math.cos(g) * v, hash(px, i, pv) < .2 ? "petal_white" : "minecraft:red_terracotta"); put(Math.cos(g) * u - Math.sin(g) * v, y - 1, Math.sin(g) * u + Math.cos(g) * v, "petal_blush"); } } } ball(0, 2.4, 0, 3.3, 2.7, 3.3, .7, (x, y, z, e) -> y > 3.6 && Math.hypot(x, z) < 2.4 ? null : "marrow_block"); put(0, 1, 0, m.lamp); for (int i = 0; i < 5; i++) { double g = a + i * 1.3; put(Math.cos(g) * 1.4, 2, Math.sin(g) * 1.4, m.bone); } }
			case ROOTS -> { // of what, nobody has seen the tree
				int n = 5 + r.nextInt(3); for (int i = 0; i < n; i++) { double g = a + i * 6.283 / n + rnd(-.4, .4), d0 = rnd(1, 5), d1 = rnd(9, 13), h = rnd(5, 13), g1 = g + rnd(-.8, .8); tube(bend(Math.cos(g) * d0, -2, Math.sin(g) * d0, Math.cos(g) * (d0 + d1) * .5, h * 2, Math.sin(g) * (d0 + d1) * .5, Math.cos(g1) * d1, -2, Math.sin(g1) * d1), h * 2.6, rnd(1.4, 2.4), .8, (x, y, z, e) -> y > h * .55 && e > .8 && hash(x, y, z) < .55 ? m.moss : m.log); if (i % 2 == 0) for (int q = 0; q < 4; q++) put(Math.cos(g) * (d0 + d1) * .5, h * .9 - 2 - q, Math.sin(g) * (d0 + d1) * .5, q == 3 ? "cocoon" : "minecraft:cobweb"); } }
			case SUNDEW -> { int n = 7 + r.nextInt(5); for (int i = 0; i < n; i++) { double g = a + i * 2.4, h = rnd(5, 14), out = rnd(2, 8), x = Math.cos(g) * out, z = Math.sin(g) * out; tube(bend(0, -1, 0, x * .1, h * .9, z * .1, x, h, z), h * 1.3, .6, .5, all("stalk_block")); double w = rnd(1.4, 2.3); ball(x, h, z, w, w * .8, w, 0, all("petal_rose")); int bx = (int) Math.floor(x + .5), by = (int) Math.floor(h + .5), bz = (int) Math.floor(z + .5), far = (int) Math.floor(w) + 1; int[][] way = {{1, 0, 0}, {-1, 0, 0}, {0, 0, 1}, {0, 0, -1}, {0, 1, 0}, {1, 1, 0}, {-1, 1, 0}, {0, 1, 1}, {0, 1, -1}};
				for (int q = 0; q < way.length; q++) { int[] v = way[q]; int go = v[0] * v[1] != 0 || v[2] * v[1] != 0 ? far - 1 : far; for (int t = 1; t <= go; t++) if (t > go - 1) put(bx + v[0] * t, by + v[1] * t, bz + v[2] * t, "petal_blush"); put(bx + v[0] * (go + (v[1] == 0 ? 1 : 0)), by + v[1] * go + (v[1] == 0 ? 0 : 1), bz + v[2] * (go + (v[1] == 0 ? 1 : 0)), hash(bx + q, by, bz) < .7 ? "dew_block" : "petal_blush"); } } }
			case TUBES -> { // worms in chalk, a reef of chimneys
				int n = 9 + r.nextInt(7); for (int i = 0; i < n; i++) { double g = a + i * 2.4, d = 2.1 * Math.sqrt(i) * 1.2, h = rnd(4, 14) * (1 - d / 22), w = rnd(1.1, 2), x0 = Math.cos(g) * d, z0 = Math.sin(g) * d; int red = r.nextInt(3); for (int y = -1; y <= h; y++) for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) { double e = Math.hypot(x, z); if (e <= w + .3 && (e > w - .8 || y < 1)) put(x0 + x, y, z0 + z, y % 4 == 3 ? "polished_fossil" : hash(x, y, z) < .2 ? m.rough : "fossil_bricks"); } for (int q = 0; q < 7; q++) { double b = q * .9; put(x0 + Math.cos(b) * (q % 2) * 1.2, h + 1 + (q % 3), z0 + Math.sin(b) * (q % 2) * 1.2, red == 0 ? "vein_coral" : red == 1 ? "marrow_block" : m.lamp); } } }
			case COCOONS -> { // the pantry
				int n = 5 + r.nextInt(4); double[][] c = new double[n][]; for (int i = 0; i < n; i++) { double g = a + i * 6.283 / n, d = rnd(5, 10), h = rnd(6, 12); c[i] = new double[] {Math.cos(g) * d, h, Math.sin(g) * d}; double x = c[i][0], z = c[i][2]; tube(line(x, -2, z, x * .92, h, z * .92), h, 1, .8, (p, y, l, e) -> hash(p, y, l) < .45 ? "silk_block" : m.log); double q = rnd(1.3, 2.1); ball(x * .8, h * .5, z * .8, q, q * 1.7, q, 0, (p, y, l, e) -> e < .4 ? "crumbling_bone" : hash(p, y, l) < .1 ? "blood_web" : "silk_block"); }
				for (int i = 0; i < n; i++) { double[] p = c[i], o = c[(i + 1) % n], q = c[(i + 2) % n]; tube(t -> new double[] {p[0] + (o[0] - p[0]) * t, p[1] + (o[1] - p[1]) * t - 2.4 * Math.sin(Math.PI * t), p[2] + (o[2] - p[2]) * t}, 14, .3, .3, all("minecraft:cobweb")); tube(t -> new double[] {p[0] + (q[0] - p[0]) * t, p[1] + (q[1] - p[1]) * t - 3 * Math.sin(Math.PI * t), p[2] + (q[2] - p[2]) * t}, 18, .3, .3, all("minecraft:cobweb")); } return new int[] {0, 1, 0};
			}
			case CLAW -> { // up to the elbow in the ground
				double h = rnd(11, 16); Skin k = (x, y, z, e) -> y % 4 == 0 && e > .7 ? "chiseled_chitin" : hash(x >> 1, y >> 1, z >> 1) < .25 ? "cracked_chitin_bricks" : "chitin_bricks"; tube(bend(0, -2, 0, cs * 2, h * .3, sn * 2, 0, h * .42, 0), h * .5, 2, 2.4, k); ball(0, h * .58, 0, 4.2, 4.6, 3.4, 0, k);
				tube(bend(cs * 2.4, h * .7, sn * 2.4, cs * 6.6, h * 1.0, sn * 6.6, cs * 1.4, h * 1.45, sn * 1.4), h * .9, 2, .4, (x, y, z, e) -> y > h * 1.3 ? m.bone : k.at(x, y, z, e)); tube(bend(-cs * 2.2, h * .72, -sn * 2.2, -cs * 5.2, h * 1.0, -sn * 5.2, -cs * .8, h * 1.36, -sn * .8), h * .8, 1.6, .4, (x, y, z, e) -> y > h * 1.24 ? m.bone : k.at(x, y, z, e)); for (int i = 0; i < 7; i++) { double g = a + i * .9; ball(Math.cos(g) * 3.4, .2, Math.sin(g) * 3.4, 1.3, m.rough); }
			}
		}
		return null;
	}
	private String i(int x, int y, int z) { double h = hash(x, y, z); return h < .5 ? "silk_block" : h < .8 ? "wax_block" : "minecraft:smooth_quartz"; }
	/** The hand is drawn facing one way and turned as a whole. */
	private double[] turn(double[] p, double[] o) { double c = Math.cos(a), n = Math.sin(a); return new double[] {p[0] * c - p[2] * n, p[1], p[0] * n + p[2] * c, o[0] * c - o[2] * n, o[1], o[0] * n + o[2] * c}; }
	private void leaf(double x, double z, double g, double h, double len) { for (double u = 0; u <= len; u += .5) { double e = len * .24 * Math.sin(Math.PI * Math.min(1, u / len * .9 + .1)), y = h + 1 + Math.sin(u / len * 2.5) * len * .32; for (double v = -e; v <= e; v += .5) put(x + Math.cos(g) * u - Math.sin(g) * v, y + Math.abs(v) * .4, z + Math.sin(g) * u + Math.cos(g) * v, Math.abs(v) < .3 ? "blade_vein" : "blade_block"); } }

	/** Forty blocks and more: roots like walls, a trunk that turns, boughs with their own crowns, silk and lamps under them. */
	private void tree() {
		double h = rnd(32, 44), w = rnd(2.6, 3.6), tw = rnd(-1.4, 1.4), lean = rnd(0, 4);
		Path trunk = t -> new double[] {Math.cos(a) * lean * t * t + Math.sin(t * 5) * .9, -2 + (h + 2) * t, Math.sin(a) * lean * t * t + Math.cos(t * 4) * .9};
		for (double t = 0; t <= 1; t += .4 / h) { double[] c = trunk.at(t); double q = w * (1 - .62 * t); for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) { double d = Math.hypot(x, z), g = Math.atan2(z, x), e = q * (1 + .16 * Math.sin(g * 5 + t * tw * 6)); if (d <= e) put(c[0] + x, c[1], c[2] + z, d > e - .9 && hash(x, (int) c[1], z) < .10 && t < .45 ? m.moss : m.log); } }
		int n = 7; for (int i = 0; i < n; i++) { double g = a + i * 6.283 / n + rnd(-.25, .25), out = rnd(7, 12), up = rnd(5, 10); tube(bend(Math.cos(g) * w * .7, up, Math.sin(g) * w * .7, Math.cos(g) * w * 1.5, 1.6, Math.sin(g) * w * 1.5, Math.cos(g + .3) * out, -2, Math.sin(g + .3) * out), out * 1.8, 1.7, .8, (x, y, z, e) -> y > 1 && e > .85 && hash(x, y, z) < .3 ? m.moss : m.log); }
		int boughs = 8 + r.nextInt(3); for (int i = 0; i < boughs; i++) { double t0 = .45 + .5 * i / (boughs - 1.0), g = a + i * 2.4, len = 11.5 * (1.05 - .45 * (t0 - .45) / .5); double[] c = trunk.at(t0); double ex = Math.cos(g) * len, ez = Math.sin(g) * len, ey = c[1] + rnd(2, 6); tube(bend(c[0], c[1], c[2], ex * .5 + c[0] * .5, c[1] + 1, ez * .5 + c[2] * .5, ex, ey, ez), len * 1.2, 1.3, .7, all(m.log)); crown(ex * .92, ey + .6, ez * .92, rnd(4, 5.4)); crown(ex * .5 + c[0] * .4, ey + 1.6, ez * .5 + c[2] * .4, rnd(3, 4.2)); int drop = 3 + r.nextInt(7); if (i % 2 == 0) for (int q = 1; q <= drop; q++) put(ex * .7, ey - 2 - q, ez * .7, q == drop ? i % 4 == 0 ? "web_lantern" : "cocoon" : "minecraft:cobweb"); }
		double[] c = trunk.at(1); crown(c[0], c[1] + 1, c[2], 6.4); crown(c[0] + 3, c[1] - 2, c[2] - 2, 5); crown(c[0] - 3, c[1] - 1, c[2] + 3, 4.6);
		for (int i = 0; i < 40; i++) { double t = rnd(0, .55), g = rnd(0, 6.28); double[] p = trunk.at(t); double q = w * (1 - .62 * t) + .4; for (int k = 0; k < 3; k++) put(p[0] + Math.cos(g) * q, p[1] + k, p[2] + Math.sin(g) * q, m.moss); } // moss climbs the bark
	}
	private void crown(double x, double y, double z, double w) { if (m.leaf.isEmpty()) return; ball(x, y, z, w, w * .56, w, 0, (i, j, k, e) -> e > .62 + .38 * hash(i, j, k) || j < y - w * .3 && hash(i, 0, k) < .4 ? null : m.leaf); }
}
