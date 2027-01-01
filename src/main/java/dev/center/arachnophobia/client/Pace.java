package dev.center.arachnophobia.client;

import static dev.center.arachnophobia.client.M3.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * How anyone on two or four legs walks: the foot on the ground goes back exactly as fast as the body goes forward, the other one is lifted
 * over, knees bend the way they are built. Slowly the feet fall one by one, faster in diagonal pairs. Knows nothing of Minecraft: pixels, y down, the front at -z.
 */
public final class Pace {
	/** One leg, seen from the side: angles of its bones from straight down, backwards positive. */
	public static final class Leg {
		public final String leg, shin, paw; final double up, low, upA, lowA, y, z, walk, run; final int knee; public double a, b, c;
		Leg(String leg, String shin, String paw, double[] hip, double[] knee, double[] foot, double walk, double run, int bends) {
			this.leg = leg; this.shin = shin; this.paw = paw; double[] u = sub(knee, hip), l = sub(foot, knee); up = Math.hypot(u[1], u[2]); low = Math.hypot(l[1], l[2]); upA = Math.atan2(u[2], u[1]); lowA = Math.atan2(l[2], l[1]); y = foot[1] - hip[1]; z = foot[2] - hip[2]; this.walk = walk; this.run = run;
			double out = u[2] - z * u[1] / Math.max(.5, y); this.knee = Math.abs(out) > .04 * y ? out > 0 ? 1 : -1 : bends; // where the knee already points, there it goes on
		}
	}
	public final List<Leg> legs = new ArrayList<>();
	/** How high the hips are, pixels; where the clock stands, in strides; how much of a run it is; by how much the body sinks. */
	private double high = 99, sink; private double clock, turns; public double drop; private double run, on; private final boolean hops;

	/** hind: which way the knees of straight hind legs go, 1 backwards like a cat's, -1 forwards like an elephant's, 0 as it is usual for so many legs; hops: both feet at once, and off the ground between. */
	public Pace(List<Stride.Part> parts, int hind, boolean hops) {
		this.hops = hops;
		Map<String, Stride.Part> by = new HashMap<>(); for (Stride.Part p : parts) by.put(p.name(), p); int n = 0; while (by.containsKey("leg" + n)) n++; if (n != 2 && n != 4) return;
		double mean = 0; List<double[]> hips = new ArrayList<>(); for (int i = 0; i < n; i++) { double[] h = Stride.Rig.at(by, by.get("leg" + i).parent(), by.get("leg" + i).pivot()); hips.add(h); mean += h[2] / n; }
		for (int i = 0; i < n; i++) {
			Stride.Part leg = by.get("leg" + i), shin = by.get("shin" + i), paw = by.get("paw" + i); if (shin != null && !shin.parent().equals(leg.name())) shin = null; if (paw != null && (shin == null || !paw.parent().equals(shin.name()))) paw = null;
			double[] hip = hips.get(i), knee, foot; if (shin == null) { foot = low(by, leg); knee = new double[] {foot[0], (hip[1] + foot[1]) / 2, (hip[2] + foot[2]) / 2}; } else { knee = Stride.Rig.at(by, leg.name(), shin.pivot()); foot = paw != null ? Stride.Rig.at(by, shin.name(), paw.pivot()) : low(by, shin); }
			double whole = foot[1] - hip[1]; if (whole < 1 || Math.abs(foot[0] - hip[0]) > whole * .6) { legs.clear(); return; } // it sprawls: not a walker of this kind
			boolean front = n == 4 && hip[2] < mean, left = hip[0] > 0; double walk = n == 2 ? left ? 0 : .5 : (left ? 0 : .5) + (front ? .25 : 0), trot = n == 2 ? walk : (left ? 0 : .5) + (front ? .5 : 0);
			if (hops) walk = trot = 0; legs.add(new Leg(leg.name(), shin == null ? null : shin.name(), paw == null ? null : paw.name(), hip, knee, foot, walk, trot, front ? -1 : hind != 0 ? hind : n == 2 ? -1 : 1)); high = Math.min(high, whole);
		}
	}
	/** The lowest corner of a part, in the space of the model; of several the middle. */
	private static double[] low(Map<String, Stride.Part> by, Stride.Part p) {
		double most = -1e9, x = 0, z = 0; int n = 0; for (int pass = 0; pass < 2; pass++) for (double[] b : p.boxes()) for (int i = 0; i < 8; i++) { double[] q = Stride.Rig.at(by, p.name(), new double[] {b[0] + (i & 1) * b[3], b[1] + (i >> 1 & 1) * b[4], b[2] + (i >> 2) * b[5]}); if (pass == 0) most = Math.max(most, q[1]); else if (q[1] > most - .6) { x += q[0]; z += q[2]; n++; } }
		return n == 0 ? Stride.Rig.at(by, p.name(), new double[] {0, 1, 0}) : new double[] {x / n, most, z / n};
	}

	public boolean walks() { return !legs.isEmpty(); }
	/** How much the steps have to say, 0..1. */
	public double weight() { return on; }
	/** Strides made since it was first seen. */
	public double turns() { return turns; }
	private static double smooth(double t) { t = clamp(t, 0, 1); return t * t * (3 - 2 * t); }

	/** speed: forward in blocks a second; turn: radians a second; k: blocks in a pixel; held: 0 when nothing stands on the ground. */
	public void step(double dt, double speed, double turn, double k, double held) {
		if (!(dt > 0 && dt < .5)) return; double tall = high * k, go = speed + Math.signum(speed == 0 ? 1 : speed) * Math.min(Math.abs(turn) * tall * .35, .5), fast = Math.abs(go) / Math.sqrt(9.8 * tall); // the same measure for a mouse and a mammoth
		double e = Math.min(1, dt * 8); run += (smooth((fast - .55) / .7) - run) * e; on += (held * smooth(Math.abs(go) / Math.max(.15, tall * .5)) - on) * Math.min(1, dt * 10);
		double rate = go / (span() * k / duty()), most = 3.6; clock += Math.max(-most, Math.min(most, rate)) * dt; turns = clock;
	}
	private double duty() { return .64 - .20 * run; }
	/** What a foot on the ground goes back, pixels. */
	private double span() { return 2 * high * (.32 + .17 * run); }

	/** The angles to add to every leg, and by how much the body sinks so that the feet reach. */
	public void solve() {
		double duty = duty(), span = span(); drop = 0; double bob = Math.cos(clock * 4 * Math.PI) * high * (.006 + .014 * run); double[] ys = new double[legs.size()], zs = new double[legs.size()], air = new double[legs.size()], up = {0};
		for (int i = 0; i < legs.size(); i++) {
			Leg l = legs.get(i); double q = clock + l.walk + (l.run - l.walk) * run; q -= Math.floor(q); double z, lift = 0;
			if (q < duty) z = -span / 2 + span * q / duty; else { double t = (q - duty) / (1 - duty); z = span / 2 - span * smooth(t); lift = Math.sin(Math.PI * t) * high * (.075 + .085 * run); air[i] = Math.sin(Math.PI * t); if (hops) up[0] = air[i]; }
			zs[i] = l.z + z * on; ys[i] = l.y - lift * on; if (l.shin != null) { double reach = (l.up + l.low) * .992, far = Math.abs(l.z) + span / 2 * on; drop = Math.max(drop, Math.min(l.y * .045, l.y - Math.sqrt(Math.max(0, reach * reach - far * far)))); }
		}
		drop = Math.max(0, drop) * on + (bob + high * .02) * on; sink = drop; drop -= up[0] * high * .55 * on;
		for (int i = 0; i < legs.size(); i++) {
			Leg l = legs.get(i); double y = ys[i] - sink, z = zs[i], way = Math.atan2(z, Math.max(.2, y));
			if (l.shin == null) { l.a = (way - Math.atan2(l.z, l.y)) * smooth(on * 3); l.b = l.c = 0; continue; }
			double d = clamp(Math.hypot(y, z), Math.max(Math.abs(l.up - l.low) + .05, (l.up + l.low) * .62), l.up + l.low - .001), bend = Math.acos(clamp((l.up * l.up + d * d - l.low * l.low) / (2 * l.up * d), -1, 1)), u = way + l.knee * bend, w = Math.atan2(d * Math.sin(way) - l.up * Math.sin(u), d * Math.cos(way) - l.up * Math.cos(u));
			double k = smooth(on * 3); l.a = (u - l.upA) * k; l.b = (w - l.lowA) * k - l.a; l.c = -(w - l.lowA) * k + air[i] * on * .55; // the sole stays flat and hangs a little in the air
		}
	}
}
