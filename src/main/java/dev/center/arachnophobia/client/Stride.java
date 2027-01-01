package dev.center.arachnophobia.client;

import static dev.center.arachnophobia.client.M3.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Feet for the box mobs: planted in the world, moved in turns, each inside its own wedge of ground; and spines that are dragged behind
 * the head. Knows nothing of Minecraft: lengths of a rig are pixels with y down as in the models, the world is blocks with y up.
 */
public final class Stride {
	/** One part of a model: where it hangs, how it is turned (pitch, yaw, roll) and its boxes. */
	public record Part(String name, String parent, double[] pivot, double[] rot, List<double[]> boxes) { }
	/** Height of the ground at a spot, seen from about the height y; NaN: nothing there to stand on. */
	public interface Ground { double at(double x, double y, double z); }

	/** The rotation of a model part: z after y after x. */
	static double[] turn(double pitch, double yaw, double roll) { return mul(rz(roll), mul(ry(yaw), rx(pitch))); }
	/** The same back to pitch, yaw, roll. */
	static double[] angles(double[] r) { double s = clamp(-r[6], -1, 1); return Math.abs(s) > .9999 ? new double[] {Math.atan2(-r[5], r[4]), Math.asin(s), 0} : new double[] {Math.atan2(r[7], r[8]), Math.asin(s), Math.atan2(r[3], r[0])}; }

	// ---- what the model is made of
	public static final class Rig {
		public final class Leg {
			public final String name, shin; final String parent; public final int side; final double[] hip, knee, foot, r0, r1; final double l1, l2; int wedge; double lo, hi, angle, reach, hx, hz;
			Leg(Part p, Part s, double[] foot) { name = p.name; shin = s == null ? null : s.name; parent = p.parent; hip = p.pivot; r0 = turn(p.rot[0], p.rot[1], p.rot[2]); knee = s == null ? foot : s.pivot; r1 = s == null ? ID : turn(s.rot[0], s.rot[1], s.rot[2]); this.foot = s == null ? new double[] {0, 0, 0} : foot; l1 = len(knee); l2 = len(this.foot); side = 0; }
			Leg(Leg o, int side) { name = o.name; shin = o.shin; parent = o.parent; hip = o.hip; knee = o.knee; foot = o.foot; r0 = o.r0; r1 = o.r1; l1 = o.l1; l2 = o.l2; this.side = side; }
		}
		public final List<Leg> legs = new ArrayList<>();
		/** Joints of the spine from the head to the tail, and how far each is from the next, pixels. */
		public final List<String> spine = new ArrayList<>(); public final List<Double> links = new ArrayList<>(); double[] front;
		final int[] group;

		public Rig(List<Part> parts, boolean flies) {
			Map<String, Part> by = new HashMap<>(); for (Part p : parts) by.put(p.name, p);
			List<Leg> raw = new ArrayList<>(); int n = 0; while (by.containsKey("leg" + n)) n++;
			if (n >= 6 && !flies) for (int i = 0; i < n; i++) {
				Part p = by.get("leg" + i), s = by.get("shin" + i); if (p.parent.startsWith("seg") || s == null || !s.parent.equals(p.name)) continue;
				double[] f = tip(s); Leg l = new Leg(p, s, f); double[] hip = at(by, p.parent, p.pivot), knee = sub(at(by, p.name, s.pivot), hip), foot = sub(at(by, s.name, f), hip); double whole = l.l1 + l.l2, high = 24 - hip[1];
				if (hip[1] + foot[1] < 14) continue; // folded over the back: an oar, not a leg to stand on
				l = new Leg(l, Math.abs(hip[0]) > .2 ? hip[0] > 0 ? 1 : -1 : knee[0] > 0 ? 1 : -1); l.hx = Math.abs(hip[0]); l.hz = -hip[2];
				boolean good = foot[0] * l.side > .25 * whole; double[] way = good ? foot : knee; l.angle = Math.atan2(Math.max(.05, way[0] * l.side), -way[2]);
				l.reach = good ? Math.hypot(foot[0], foot[2]) : high < .8 * whole ? Math.sqrt(.64 * whole * whole - high * high) : .4 * whole; raw.add(l);
			}
			if (raw.size() >= 6) for (int side = -1; side <= 1; side += 2) { // front to back
				int q = side; List<Leg> row = new ArrayList<>(); for (Leg l : raw) if (l.side == q) row.add(l); row.sort((a, b) -> Double.compare(b.hz, a.hz)); int q_ = row.size(); if (q_ < 2) { legs.addAll(row); continue; }
				double[] fan = row.stream().mapToDouble(l -> l.angle).sorted().toArray(); double gap = Math.min(.40, 2.1 / q_), mid = clamp((fan[0] + fan[q_ - 1]) / 2, 1.25, 1.75); // the foremost hip reaches foremost, and nobody stands in his neighbour's way
				for (int i = 1; i < q_; i++) fan[i] = Math.max(fan[i], fan[i - 1] + gap); double by_ = mid - (fan[0] + fan[q_ - 1]) / 2; for (int i = 0; i < q_; i++) row.get(i).angle = clamp(fan[i] + by_, .12 + i * .1, Math.PI - .12 - (q_ - 1 - i) * .1);
				for (int i = 0; i < row.size(); i++) { Leg l = row.get(i); l.wedge = i; l.lo = i == 0 ? Math.max(-.05, l.angle - .6) : (l.angle + row.get(i - 1).angle) / 2 + .02; l.hi = i == row.size() - 1 ? Math.min(Math.PI, l.angle + .6) : (l.angle + row.get(i + 1).angle) / 2 - .02; if (l.hi < l.lo + .1) { double m = (l.hi + l.lo) / 2; l.lo = m - .05; l.hi = m + .05; } }
				legs.addAll(row);
			}
			group = new int[legs.size()]; for (int i = 0; i < group.length; i++) group[i] = (legs.get(i).wedge + (legs.get(i).side > 0 ? 1 : 0)) & 1;
			int k = 0; while (by.containsKey("seg" + k)) k++;
			if (k >= 5 && !flies && by.containsKey("body") && "body".equals(by.get("seg0").parent) && by.get("body").pivot[2] < -1) {
				spine.add("body"); front = by.get("body").pivot; for (int i = 0; i < k; i++) { spine.add("seg" + i); links.add(Math.max(.5, len(by.get("seg" + i).pivot))); }
				links.add(links.get(k - 1));
			}
		}
		/** The far end of the furthest box. */
		private static double[] tip(Part p) {
			double[] best = {0, 0, 0};
			for (double[] b : p.boxes) for (int a = 0; a < 3; a++) for (int e = 0; e < 2; e++) { double[] c = {b[0] + b[3] / 2, b[1] + b[4] / 2, b[2] + b[5] / 2}; c[a] = b[a] + e * b[a + 3]; if (len(c) > len(best)) best = c; }
			return best;
		}
		static double[] at(Map<String, Part> by, String part, double[] v) { for (Part p = by.get(part); p != null; p = by.get(p.parent)) v = add(p.pivot, apply(turn(p.rot[0], p.rot[1], p.rot[2]), v)); return v; }
	}

	private final Rig rig;
	/** Feet and joints in the world. */
	private final double[][] foot, from, aim; private final double[] time, dur, aimAge; private final int n;
	private double[][] joint; private final double[] rise, riseV, curve;
	private double clock, cycle = .5, vx, vz, spin, lastYaw, lx, ly, lz, weight, probe; private boolean born;
	private static final double SWING = .42;

	public Stride(Rig rig) { this.rig = rig; n = rig.legs.size(); foot = new double[n][]; from = new double[n][]; aim = new double[n][]; time = new double[n]; dur = new double[n]; aimAge = new double[n]; rise = new double[rig.links.size() + 1]; riseV = new double[rise.length]; curve = new double[rise.length]; }

	private static double[] out(double x, double z, double yaw) { return new double[] {x * Math.cos(yaw) - z * Math.sin(yaw), 0, x * Math.sin(yaw) + z * Math.cos(yaw)}; }
	private static double ease(double u) { u = clamp(u, 0, 1); return u * u * u * (10 - 15 * u + 6 * u * u); }
	/** Foot of a leg as angle and distance around its hip. */
	private double[] polar(Rig.Leg l, double[] w, double k) { double[] v = out(w[0] - lx, w[2] - lz, -lastYaw); double x = l.side * v[0] / k - l.hx, z = v[2] / k - l.hz; return new double[] {l.angle + Math.IEEEremainder(Math.atan2(x, z) - l.angle, 2 * Math.PI), Math.hypot(x, z)}; }
	private double[] spot(Rig.Leg l, double a, double r, double y, double k) { double[] v = out(l.side * (l.hx + Math.sin(a) * r) * k, (l.hz + Math.cos(a) * r) * k, lastYaw); return new double[] {lx + v[0], y, lz + v[2]}; }
	private double hold(Ground g, double[] p, double y) { double h = g.at(p[0], y, p[2]); return Double.isNaN(h) ? y - .12 : h; }

	/** One frame. scale: blocks a pixel; walks: stands on its own feet (not in water, not in the air, alive). */
	public void step(double dt, double x, double y, double z, double yaw, double scale, boolean walks, Ground g) {
		if (n == 0 && joint == null && rig.spine.isEmpty()) return;
		double ox = lx, oy = ly, oz = lz, turn = Math.IEEEremainder(yaw - lastYaw, 2 * Math.PI);
		boolean fresh = !born || !(dt >= 0 && dt < .6) || Math.abs(x - lx) + Math.abs(y - ly) + Math.abs(z - lz) > 4; born = true; lx = x; ly = y; lz = z; lastYaw = yaw;
		if (fresh) { dt = 0; vx = vz = spin = 0; for (int i = 0; i < n; i++) { Rig.Leg l = rig.legs.get(i); foot[i] = spot(l, l.angle, l.reach, y, scale); foot[i][1] = hold(g, foot[i], y); from[i] = aim[i] = null; } weight = walks ? 1 : 0; }
		else if (dt > 1e-4) { double e = Math.min(1, dt * 14); vx += ((x - ox) / dt - vx) * e; vz += ((z - oz) / dt - vz) * e; spin += (turn / dt - spin) * Math.min(1, dt * 10); }
		weight += ((walks ? 1 : 0) - weight) * Math.min(1, dt * 9);
		if (!rig.spine.isEmpty()) drag(dt, scale, fresh, walks, g);
		if (n == 0) return;
		double reach = 0; for (Rig.Leg l : rig.legs) reach += l.reach / n; reach *= scale;
		double speed = Math.hypot(vx, vz), pace = speed + Math.abs(spin) * reach * .6; boolean moving = pace > .14;
		double want = clamp(1.05 * reach * (.8 + .3 * Math.min(1, pace / (3 * reach))) / Math.max(pace, .05), .24, 1.1); cycle += (want - cycle) * Math.min(1, dt * 8);
		double before = clock; if (moving) clock += dt / cycle; int busy = 0; for (double[] f : from) if (f != null) busy++;
		for (int i = 0; i < n; i++) {
			Rig.Leg l = rig.legs.get(i); double shift = .5 * rig.group[i] + .07 * l.wedge;
			if (from[i] != null) {
				time[i] += dt; double u = Math.min(1, time[i] / dur[i]), rest = Math.max(0, dur[i] - time[i]);
				if (aim[i] == null || u < .65 && (aimAge[i] += dt) > .05) { // where the hip will be in the middle of the stance to come
					double t = rest + (moving ? cycle * (1 - SWING) * .45 : 0), a = l.angle, r = l.reach; double[] p = spot(l, a, r, y, scale), v = out(p[0] - x, p[2] - z, clamp(spin * t, -.6, .6));
					double[] q = polar(l, new double[] {x + v[0] + vx * t, y, z + v[2] + vz * t}, scale), to = spot(l, clamp(q[0], l.lo + .04, l.hi - .04), clamp(q[1], l.reach * .55, l.reach * 1.25), y, scale); to[1] = hold(g, to, y); aim[i] = aim[i] == null ? to : lerp(aim[i], to, .6); aimAge[i] = 0;
				}
				double[] a = polar(l, from[i], scale), b = polar(l, aim[i], scale); double go = ease(u), up = aim[i][1] - from[i][1], climb = ease(up > .2 ? u / .7 : up < -.2 ? (u - .3) / .7 : u), ang = clamp(a[0], l.lo, l.hi) + (clamp(b[0], l.lo, l.hi) - clamp(a[0], l.lo, l.hi)) * go, r = Math.max(l.reach * .4, a[1]) + (Math.max(l.reach * .4, b[1]) - Math.max(l.reach * .4, a[1])) * go;
				foot[i] = spot(l, ang, r, from[i][1] + up * climb + Math.sin(Math.PI * u) * (reach * (.12 + .10 * Math.min(1, pace / (3 * reach))) + .15 * Math.abs(up)), scale);
				if (u >= 1) { foot[i] = aim[i]; from[i] = aim[i] = null; }
			} else {
				double[] q = polar(l, foot[i], scale), home = spot(l, l.angle, l.reach, y, scale); double off = Math.hypot(foot[i][0] - home[0], foot[i][2] - home[2]);
				boolean out_ = q[0] < l.lo || q[0] > l.hi || q[1] < l.reach * .35 || q[1] > l.reach * 1.45 || Math.abs(foot[i][1] - y) > 1.4, due = moving && Math.floor(clock + shift) > Math.floor(before + shift) && off > reach * .05;
				if (out_ || due || !moving && off > reach * .16 && busy < Math.max(1, n / 4)) { from[i] = foot[i].clone(); time[i] = 0; dur[i] = out_ ? .11 : due ? clamp(cycle * SWING, .09, .34) : .22; aim[i] = null; aimAge[i] = 0; busy++; }
			}
		}
	}

	private void drag(double dt, double k, boolean fresh, boolean walks, Ground g) {
		int m = rig.spine.size() + 1; double[] head = out(rig.front[0] * k, -rig.front[2] * k, lastYaw), fwd = out(0, 1, lastYaw);
		if (joint == null || fresh) { joint = new double[m][]; double u = 0; for (int i = 0; i < m; i++) { if (i > 0) u += rig.links.get(i - 1) * k; joint[i] = new double[] {lx + head[0] - fwd[0] * u, ly, lz + head[2] - fwd[2] * u}; } }
		joint[0] = new double[] {lx + head[0], joint[0][1], lz + head[2]}; double[] prev = scale(fwd, -1); boolean look = (probe += dt) > .04 || fresh; if (look) probe = 0;
		for (int i = 0; i < m; i++) {
			if (i > 0) {
				double[] d = {joint[i][0] - joint[i - 1][0], 0, joint[i][2] - joint[i - 1][2]}; d = len(d) < 1e-5 ? prev : unit(d); double a = Math.atan2(prev[0] * d[2] - prev[2] * d[0], prev[0] * d[0] + prev[2] * d[2]), most = i == 1 ? .30 : .42;
				if (Math.abs(a) > 2.4 && a * curve[i] < 0) a = -a; // half way round: it goes on turning the way it began
				double b = clamp(a, -most, most); b = dt <= 0 ? b : curve[i] + clamp(b - curve[i], -6 * dt, 6 * dt); curve[i] = b;
				if (b != a) { d = new double[] {prev[0] * Math.cos(b) - prev[2] * Math.sin(b), 0, prev[0] * Math.sin(b) + prev[2] * Math.cos(b)}; }
				double l = rig.links.get(i - 1) * k; joint[i] = new double[] {joint[i - 1][0] + d[0] * l, joint[i][1], joint[i - 1][2] + d[2] * l}; prev = d;
			}
			if (i < rise.length) {
				if (!walks) rise[i] = 0; else if (look) { double h = g.at(joint[i][0], ly, joint[i][2]); rise[i] = Double.isNaN(h) ? Math.max(-1, rise[i] - .2) : clamp(h - ly, -1.2, 1.2); }
				double to = ly + rise[i]; if (dt <= 0) { joint[i][1] = to; riseV[i] = 0; } else { double w = 13, e = Math.exp(-w * dt), o = joint[i][1] - to; if (Math.abs(o) > 2.2) { joint[i][1] = to; riseV[i] = 0; } else { double q = (riseV[i] + w * o) * dt; joint[i][1] = to + (o + q) * e; riseV[i] = (riseV[i] - w * q) * e; } }
			}
		}
	}

	public double weight() { return weight; }
	/** How much higher than its feet the front end lies, pixels. */
	public double front(double k) { return joint == null ? 0 : (joint[0][1] - ly) / k; }
	/** The world point of a foot in model pixels, y down, of a model that stands where the mob does. */
	private double[] pixel(double[] w, double k) { double[] v = out(w[0] - lx, w[2] - lz, -lastYaw); return new double[] {v[0] / k, 24.016 - (w[1] - ly) / k, -v[2] / k}; }

	/** Angles of leg and shin (pitch, yaw, roll of each) that bring the tip to its foothold. frame, at: where the parent of the leg is now, pixels. */
	public double[] solve(int i, double k, double[] frame, double[] at) {
		Rig.Leg l = rig.legs.get(i); double[] own = polar(l, foot[i], k), t = sub(apply(transpose(frame), sub(pixel(spot(l, clamp(own[0], l.lo, l.hi), Math.max(own[1], l.reach * .4), foot[i][1], k), k), at)), l.hip), hinge0 = cross(apply(l.r0, l.knee), sub(apply(l.r0, add(l.knee, apply(l.r1, l.foot))), apply(l.r0, l.knee)));
		double d = clamp(len(t), Math.abs(l.l1 - l.l2) + .3, (l.l1 + l.l2) * .985); double[] rest = apply(l.r0, add(l.knee, apply(l.r1, l.foot))), hinge = len(hinge0) < .04 * l.l1 * l.l2 ? unit(cross(apply(l.r0, l.knee), new double[] {0, 1, 0})) : unit(hinge0);
		double d0 = clamp(len(rest), .1, l.l1 + l.l2 - 1e-3), a0 = Math.acos(clamp((l.l1 * l.l1 + l.l2 * l.l2 - d0 * d0) / (2 * l.l1 * l.l2), -1, 1)), a1 = Math.acos(clamp((l.l1 * l.l1 + l.l2 * l.l2 - d * d) / (2 * l.l1 * l.l2), -1, 1));
		double[] bend = axis(hinge, a0 - a1), r1 = mul(transpose(l.r0), mul(bend, mul(l.r0, l.r1))), now = apply(l.r0, add(l.knee, apply(r1, l.foot)));
		// the plane of the leg stays upright, with the knee on the upper, outer side of it
		double[] e1 = unit(now), kn = apply(l.r0, l.knee), off = mad(kn, e1, -dot(kn, e1)), e2 = len(off) < 1e-3 ? unit(cross(hinge, e1)) : unit(off), f1 = unit(t); double th = Math.hypot(t[0], t[2]);
		double[] h = th < 1e-3 ? new double[] {l.side, 0, 0} : new double[] {t[0] / th, 0, t[2] / th}, f2 = unit(new double[] {h[0] * f1[1], -Math.hypot(f1[0], f1[2]), h[2] * f1[1]});
		double[] e3 = cross(e1, e2), f3 = cross(f1, f2), q = mul(new double[] {f1[0], f2[0], f3[0], f1[1], f2[1], f3[1], f1[2], f2[2], f3[2]}, new double[] {e1[0], e1[1], e1[2], e2[0], e2[1], e2[2], e3[0], e3[1], e3[2]});
		double[] a = angles(mul(q, l.r0)), b = angles(r1); return new double[] {a[0], a[1], a[2], b[0], b[1], b[2]};
	}
	/** How each joint of the spine is turned against the one before it: pitch, yaw. */
	public double[][] bends(double k) {
		int m = rig.spine.size(); double[][] o = new double[m][2]; if (joint == null) return o; double[] was = ID;
		for (int i = 0; i < m; i++) { double[] d = sub(pixel(joint[i + 1], k), pixel(joint[i], k)); d = unit(d); double[] r = mul(ry(Math.atan2(d[0], d[2])), rx(Math.asin(clamp(-d[1], -.9, .9)))), a = angles(mul(transpose(was), r)); o[i] = a; was = r; }
		return o;
	}
	/** For tests. */
	double[][] feet() { return foot; } double[][] joints() { return joint; } Rig rig() { return rig; }
}
