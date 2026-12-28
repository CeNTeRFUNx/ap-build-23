package dev.center.arachnophobia.client;

import static dev.center.arachnophobia.client.M3.*;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

import dev.center.arachnophobia.Kind;

/**
 * Procedural animation. Feet are planted in the world and only step when the body has moved away from them;
 * two alternating groups of legs, 3-segment IK, plus species specific attack and death poses.
 */
public final class Gait {
	/** Collision ray: {x, y, z, nx, ny, nz} of the first surface between two points, or null. */
	public interface Ground { double[] ray(double[] from, double[] to); }

	public static final class Input {
		public double time, x, y, z, yaw; // yaw in model convention: forward = (sin, 0, cos)
		public boolean aggressive, inWorld, climbing, swimming, flying;
		public double width = 1, height = 1; // hitbox, blocks
		public double attack = 99, fuse = -1, death = -1, sleep; // seconds, 0..1, seconds, 1 = dormant and curled
		public double hang, hurt = 99, lookYaw, lookPitch; // 1 = head down on a thread, seconds since the last wound, where the prey is, relative to the body
		public boolean tight, airborne; public int blow, lost, stun; // legs folded in a gap, off the ground, which of the three blows
	}

	/** Part index, rotation (row-major), translation; already scaled and relative to the entity position. */
	public static final class Bone { public int part; public double[] r, t; public double k; /** pair * 2 + side of a leg, -1: anything else. */ public int limb = -1; }
	/** What the screen showed last, for whatever falls off. */
	public List<Bone> shown; public int shownLod, seen = -1; public boolean fallen;

	private enum Role { HEAD, JAW, HALO, VEIL, SWAY, CORE, WING, TAIL, FIXED, ABDOMEN, CHELICERA, PALP, PETAL, NONE }
	private static final class Layout { Role[] role; int[] side, head; int[][] leg; int[] seg = new int[13]; int abdomen = -1, headPart = -1; int[][] probe; }

	private final Mesh mesh;
	private final Kind kind;
	private final Layout[] layouts;
	private final int legs;
	private final double[][][] foot, from;
	private final double[][] stepTime, stepLen;
	private final double[][][] normal, aim, aimNormal;
	private final double[][] aimAge;
	private double[] up = {0, 1, 0}, origin = {0, 0, 0}, frame = ID;
	private double step, free, climb, roll, wingPhase;
	private double last = Double.NaN, lastX, lastY, lastZ, vx, vy, vz, bodyDrop, pitch, aggro, arch, open, lag, lagV, sway, swayV, lastSpeed, lastYaw, phase;
	/** Room for the body, blocks: raised over what is below, moved off what is beside, tail curled up. */
	private double lift, bend, shoveX, shoveZ, roomAge;
	/** Per leg: how far the knee swings around the hip-foot line and how much the shin leans, so neither cuts a block. */
	private final double[][] knee, lean, kneeTo, leanTo, kneeAge;
	private final int[][] stuck;
	private Ground ground;
	/** Blocks per model unit; a giant forcing itself through a gap pulls itself together. */
	private double S;
	/** Eased states: folded for a gap, on a thread, in a jump; springs: knees after a landing, lean into a turn, shock of a wound. */
	private double fit = 1, squeeze, hang, air, crouch, crouchV, leaning, flinch, side = 1, lastHurt = 99, gaze, gazeP, stride;
	/** What a waiting spider does with itself: 0 nothing, 1 cleans a leg, 2 taps the ground, 3 stretches the abdomen. */
	private int habit, habitSide = 1; private double habitT, habitNext = 3;
	private final java.util.Random rnd = new java.util.Random();
	/** Feet that came down since the renderer last looked: x, y, z. */
	public final ArrayDeque<double[]> landed = new ArrayDeque<>();
	private boolean crowded;

	/** Critically damped, exact for any frame time: glides to the target and never rings or snaps. */
	private static final class Glide {
		double x, v;
		double to(double target, double w, double dt) { double e = Math.exp(-w * dt), d = x - target, k = (v + w * d) * dt; x = target + (d + k) * e; v = (v - w * k) * e; return x; }
		void set(double at) { x = at; v = 0; }
	}
	private final Glide gPitch = new Glide(), gRoll = new Glide(), gLift = new Glide(), gBend = new Glide(), gShoveX = new Glide(), gShoveZ = new Glide(), gYaw = new Glide();
	private final Glide[] gUp = {new Glide(), new Glide(), new Glide()};
	private final Glide[][] gKnee, gLean;
	private double[] originV = {0, 0, 0};
	private double liftTo, bendTo, shoveXTo, shoveZTo, yawTo, yawNow, climbHold, turning;
	/** The clock all feet walk by; one turn is one full cycle of steps. */
	private double clock, cycle = .5;
	private final double[][][] aimSoft;
	private final double[][][] pole, footing;
	private static final double SWING_PART = .40;
	/** How this kind carries itself: stride length, height of a step, weight of the body, how low it keeps to the ground. */
	private record Manner(double stride, double lift, double weight, double low) { }
	private final Manner manner;
	private static Manner manner(Kind k) {
		return switch (k) {
			case TARANTULA, BULWARK, BELLYMAW, COLOSSUS, SLEEPER, HIVE -> new Manner(1.12, .85, 1.7, .04);
			case BROODMOTHER, TWIN, BONEKING, VOIDMOTHER, EMPEROR, ANTQUEEN, MANTISDRAGON -> new Manner(1.16, 1.1, 1.5, 0);
			case WIDOW, WEAVER, ABYSS, HARVESTER, LANTERN -> new Manner(1.0, 1.45, .55, 0);
			case STALKER, REAPER, NIGHTMARE, ALBINO -> new Manner(1.22, .9, .9, .14);
			case JUMPER, SPIDERLING, ANT -> new Manner(.86, .8, .7, .05);
			case PUSTULE, BEETLE, SKULLBACK, SHELLSPIDER, SCARAB, STAGBEETLE, LADYBIRD -> new Manner(.92, .9, 1.5, 0);
			default -> new Manner(1, 1, 1, .03);
		};
	}
	/** Where each leg pointed last, seen from its hip; neighbours never pass each other. */
	private final double[] order = new double[2];
	private static final double GAP = .17;

	public Gait(Mesh mesh, Kind kind) {
		this.mesh = mesh; this.kind = kind; manner = manner(kind); S = mesh.scale; this.legs = mesh.legs.length;
		foot = new double[legs][2][]; from = new double[legs][2][]; stepTime = new double[legs][2]; stepLen = new double[legs][2];
		normal = new double[legs][2][]; aim = new double[legs][2][]; aimNormal = new double[legs][2][]; aimAge = new double[legs][2];
		knee = new double[legs][2]; lean = new double[legs][2]; kneeTo = new double[legs][2]; leanTo = new double[legs][2]; kneeAge = new double[legs][2]; stuck = new int[legs][2];
		gKnee = new Glide[legs][2]; gLean = new Glide[legs][2]; aimSoft = new double[legs][2][]; pole = new double[legs][2][3]; footing = new double[legs][2][];
		for (int i = 0; i < legs; i++) for (int q = 0; q < 2; q++) { gKnee[i][q] = new Glide(); gLean[i][q] = new Glide(); }
		layouts = new Layout[mesh.lods.length];
		for (int l = 0; l < layouts.length; l++) layouts[l] = layout(mesh.lods[l]);
	}

	private Layout layout(Mesh.Part[] parts) {
		Layout o = new Layout();
		o.role = new Role[parts.length]; o.side = new int[parts.length]; o.head = new int[parts.length]; o.leg = new int[legs][3];
		for (int[] a : o.leg) java.util.Arrays.fill(a, -1);
		for (int i = 0; i < parts.length; i++) {
			String n = parts[i].name; o.role[i] = Role.FIXED; o.head[i] = -1;
			if (n.startsWith("leg")) {
				int u = n.indexOf('_'); String s = n.substring(u + 1);
				o.leg[Integer.parseInt(n.substring(3, u))][s.equals("femur") ? 0 : s.equals("tibia") ? 1 : 2] = i; o.role[i] = Role.NONE;
			} else if (n.startsWith("seg")) { o.seg[Integer.parseInt(n.substring(3))] = i; o.role[i] = Role.NONE; }
			else if (n.startsWith("head") || n.startsWith("eyes_h")) { o.role[i] = Role.HEAD; if (o.headPart < 0) o.headPart = i; }
			else if (n.startsWith("jaw")) { o.role[i] = Role.JAW; o.side[i] = n.length() < 4 ? 0 : n.charAt(3) == 'L' ? 1 : -1; }
			else if (n.startsWith("halo")) o.role[i] = Role.HALO;
			else if (n.startsWith("core")) o.role[i] = Role.CORE;
			else if (n.startsWith("veil") || n.startsWith("sway")) { o.role[i] = n.startsWith("veil") ? Role.VEIL : Role.SWAY; o.side[i] = (n.charAt(4) == 'L' ? 1 : -1) * (1 + n.charAt(5) - '0'); }
			else if (n.equals("abdomen") || n.startsWith("abx") || n.equals("eyesab")) { o.role[i] = Role.ABDOMEN; if (n.equals("abdomen")) o.abdomen = i; }
			else if (n.startsWith("cheli")) { o.role[i] = Role.CHELICERA; o.side[i] = n.charAt(5) == 'L' ? 1 : -1; }
			else if (n.startsWith("palp")) { o.role[i] = Role.PALP; o.side[i] = n.charAt(4) == 'L' ? 1 : -1; }
			else if (n.startsWith("wing")) { o.role[i] = Role.WING; o.side[i] = n.charAt(4) == 'L' ? 1 : -1; o.head[i] = -1 - (n.charAt(5) - '0'); }
			else if (n.startsWith("tail")) { o.role[i] = Role.TAIL; o.head[i] = -1 - (n.charAt(4) - '0'); }
			else if (n.startsWith("petal")) o.role[i] = Role.PETAL;
			if (kind == Kind.TWIN && !n.startsWith("ab") && (n.endsWith("0") || n.endsWith("1"))) o.head[i] = n.endsWith("0") ? 0 : 1;
		}
		o.probe = new int[parts.length][];
		for (int i = 0; i < parts.length; i++) o.probe[i] = o.role[i] == Role.NONE || o.role[i] == Role.VEIL || o.role[i] == Role.HALO || o.role[i] == Role.WING || o.role[i] == Role.PETAL || parts[i].pos.length == 0 ? new int[0] : extremes(parts[i].pos);
		return o;
	}

	/** The outermost corners of a part; hair-thin threads hanging off it do not count. */
	private static int[] extremes(float[] pos) {
		int n = pos.length / 3;
		int[] out = new int[5];
		for (int k = 0; k < 5; k++) {
			int ax = k < 2 ? 0 : k < 4 ? 2 : 1, sg = k == 0 || k == 2 ? 1 : -1;
			Integer[] order = new Integer[n];
			for (int i = 0; i < n; i++) order[i] = i;
			java.util.Arrays.sort(order, (a, b) -> Float.compare(sg * pos[b * 3 + ax], sg * pos[a * 3 + ax]));
			out[k] = order[Math.min(n - 1, n * 3 / 100)];
		}
		return out;
	}

	private double[] rest(int i, int q) {
		Mesh.Leg l = mesh.legs[i];
		if (l.arm) return new double[] {q * mesh.armRest[0], mesh.height + mesh.armRest[1], mesh.cephZ * 2 + mesh.armRest[2]};
		return new double[] {q * Math.sin(l.angle) * l.reach * (1 - .52 * squeeze), 0, Math.cos(l.angle) * l.reach * (1 + .10 * squeeze) + mesh.cephZ};
	}

	private double meanReach() { double s = 0; int n = 0; for (Mesh.Leg l : mesh.legs) if (!l.arm) { s += l.reach; n++; } return s / n * S; }

	private double[] local(double[] world) { return scale(apply(transpose(frame), sub(world, origin)), 1 / S); }
	private double[] world(double[] local) { return add(apply(frame, scale(local, S)), origin); }

	/** Mean of where the feet stand or are about to stand, and the slope they make; null while too few of them hold. */
	private double[] footing() {
		double[] c = {0, 0, 0}; int n = 0;
		for (int i = 0; i < legs; i++) for (int q = 0; q < 2; q++) {
			if (mesh.legs[i].arm || gone(i, q)) continue;
			double[] p = from[i][q] != null ? aimNormal[i][q] == null ? null : aimSoft[i][q] : normal[i][q] == null ? null : foot[i][q];
			if (p != null) { c = add(c, p); n++; }
		}
		return n < 3 ? null : scale(c, 1.0 / n);
	}

	private static final int RING = 8;
	private final double[] lay = new double[RING * 2];
	private int layNext;

	/** Height of the ground at one spot around the body, felt from the body outwards; the old value when there is no telling. */
	private double feel(Ground g, double[] c, double a, double far, double y) {
		double sx = Math.sin(a), sz = Math.cos(a), high = Math.max(1.25, far * 1.1), low = 1.2 + far * 1.3;
		double[] out = {c[0] + sx * far, y + high, c[2] + sz * far}, h = g.ray(c, out);
		if (h != null && Math.abs(h[4]) < .5) { double[] over = g.ray(new double[] {h[0] + sx * .12, y + high + .4, h[2] + sz * .12}, new double[] {h[0] + sx * .12, y, h[2] + sz * .12}); double t = over == null ? h[1] : over[1]; return S > 2 && t > y + far * .8 ? y : t; } // a step or a wall on that side: how high is it
		double[] top = h == null ? out : new double[] {h[0], h[1] - .05, h[2]}, d = g.ray(top, new double[] {top[0], y - low, top[2]});
		return d == null ? S > 2 ? y : y - low : d[1]; // a giant does not bow to a cliff or a pillar
	}

	/** The lie of the land under the whole animal: it leans into a slope before its feet get there. */
	private double[] slope(Input in, Ground g, boolean fresh) {
		double far = clamp(meanReach() * .9, .5, 4.5), y = in.y, gx = 0, gz = 0;
		double[] c = {in.x, in.y + Math.min(in.height * .7, Math.max(.3, mesh.height * S)), in.z};
		for (int k = 0; k < (fresh ? RING * 2 : 2); k++) { int n = layNext++ % (RING * 2); lay[n] = feel(g, c, yawNow + n * Math.PI * 2 / RING, n < RING ? far : far * .5, y); }
		double mid = 0; for (double q : lay) mid += q / lay.length;
		for (int n = 0; n < RING * 2; n++) {
			double a = yawNow + n * Math.PI * 2 / RING, d = n < RING ? far : far * .5, h = clamp(lay[n] - mid, -1.05 * d - .1, 1.05 * d + .1);
			gx += h * Math.sin(a) * d; gz += h * Math.cos(a) * d;
		}
		double w = RING / 2.0 * far * far * 1.25; gx /= w; gz /= w;
		double m = Math.hypot(gx, gz), top = (S > 2 ? .42 : .80) * (1 - .7 * squeeze); // up to about 39 degrees
		if (m < .06) return new double[] {0, 1, 0};
		double k = Math.min(top, (m - .06) * 1.05) / m;
		return unit(new double[] {-gx * k, 1, -gz * k});
	}

	/** Which way is "up" for this spider, and where its belly point is: floor, wall, or anything between. */
	private void orient(Input in, Ground g, double dt, boolean fresh) {
		if (fresh) { yawTo = yawNow = in.yaw; gYaw.set(in.yaw); climbHold = 0; }
		yawTo += Math.IEEEremainder(in.yaw - yawTo, 2 * Math.PI);
		if (!fresh) yawNow = gYaw.to(yawTo, 13, dt);
		climbHold = in.climbing ? .35 : climbHold - dt;
		boolean afloat = in.flying || in.swimming;
		double[] floor = {in.x, in.y, in.z}, want = {0, 1, 0}, base = floor;
		if ((in.climbing || climbHold > 0) && in.inWorld) {
			double[] c = {in.x, in.y + Math.min(in.height * .5, .9 * in.width), in.z};
			double far = in.width * .5 + .75, best = far;
			double[] sum = {0, 0, 0}, at = null;
			for (int k = 0; k < 8; k++) {
				double a = in.yaw + k * Math.PI / 4;
				double[] h = g.ray(c, new double[] {c[0] + Math.sin(a) * far, c[1], c[2] + Math.cos(a) * far});
				if (h == null || Math.abs(h[4]) > .5) continue;
				double d = Math.hypot(h[0] - c[0], h[2] - c[2]), w = far - d + .05;
				sum = add(sum, new double[] {h[3] * w, 0, h[5] * w});
				if (d < best) { best = d; at = h; }
			}
			if (at == null) want = slope(in, g, fresh);
			if (at != null && len(sum) > .05) {
				double[] n = unit(sum);
				want = unit(add(n, new double[] {0, .06, 0}));
				base = mad(c, n, -dot(sub(c, new double[] {at[0], at[1], at[2]}), n));
			}
		} else if (in.inWorld && !afloat && in.death < 0 && legs > 0) want = slope(in, g, fresh);
		climb += ((base != floor ? 1 : 0) - climb) * (fresh ? 1 : Math.min(1, dt * 7));
		double slow = 1 / Math.sqrt(Math.max(.35, S));
		for (int k = 0; k < 3; k++) if (fresh) gUp[k].set(want[k]); else gUp[k].to(want[k] + (k == 0 ? 1e-6 : 0), 8.5 * clamp(slow, .55, 1.3), dt);
		up = unit(new double[] {gUp[0].x, gUp[1].x, gUp[2].x});
		double[] feet = fresh || afloat || air > .5 ? null : footing(), goal = base; // the feet carry the body: it rises before the step, not because of it
		if (feet != null) goal = mad(base, up, clamp(dot(sub(feet, base), up), -.95 * mesh.height * S, .9 + .25 * mesh.height * S));
		if (fresh || len(sub(goal, origin)) > 6) { origin = goal; originV = new double[] {0, 0, 0}; }
		else { // quick along the ground, heavy across it
			double across = afloat ? 14 : clamp(9.5 * slow, 5, 13), along = 24;
			double[] lead = {vx * 2 / along, afloat ? 0 : vy * 2 / along * climb, vz * 2 / along}, d = sub(origin, add(goal, mad(lead, up, -dot(lead, up))));
			double[] du = scale(up, dot(d, up)), vu = scale(up, dot(originV, up)), df = sub(d, du), vf = sub(originV, vu), to = sub(origin, d);
			double e1 = Math.exp(-across * dt), e2 = Math.exp(-along * dt);
			double[] ku = scale(mad(vu, du, across), dt), kf = scale(mad(vf, df, along), dt);
			origin = add(to, add(scale(add(du, ku), e1), scale(add(df, kf), e2)));
			originV = add(scale(mad(vu, ku, -across), e1), scale(mad(vf, kf, -along), e2));
		}
		double[] ax = {up[2], 0, -up[0]}; // cross(worldUp, up)
		double sin = len(ax), ang = Math.atan2(sin, up[1]);
		frame = sin < 1e-5 ? ry(yawNow) : mul(axis(ax, ang), ry(yawNow));
	}

	private static double[] hit(double[] h, double[][] normalOut) { normalOut[0] = new double[] {h[3], h[4], h[5]}; return new double[] {h[0], h[1], h[2]}; }

	/** Looks for a foothold the way a leg would: wall ahead, floor below, the edge under the body, closer in. */
	private double[] seek(Input in, Ground g, int i, int q, double[] lead, double[][] n) {
		double[] r = rest(i, q);
		double h = mesh.height, reach = Math.hypot(r[0], r[2]), total = mesh.legs[i].len[0] + mesh.legs[i].len[1] + mesh.legs[i].len[2], low = Math.max(h * 1.15, Math.min(2.1 / S, total * .62)), high = Math.max(h * 1.1, Math.min(1.35 / S, h * 2.4));
		n[0] = up;
		double[] flat = add(world(r), lead);
		if (!in.inWorld) return flat;
		int s_ = q < 0 ? 0 : 1;
		if (stuck[i][s_] > 0) for (int k = (stuck[i][s_] * 2) % SPREAD.length, m = 0; m < SPREAD.length; m += 2, k = (k + 2) % SPREAD.length) {
			double c = Math.cos(SPREAD[k] * q), z = Math.sin(SPREAD[k] * q), f = SPREAD[k + 1] * .8, x0 = r[0], z0 = r[2] - mesh.cephZ;
			double[] near = world(new double[] {(x0 * c + z0 * z) * f, h, (z0 * c - x0 * z) * f + mesh.cephZ}), from = world(new double[] {r[0] * .12, h, mesh.cephZ});
			if (g.ray(from, near) != null) continue;
			double[] d = g.ray(near, mad(near, up, -(h + low) * S));
			if (d != null && d[4] * up[1] + d[3] * up[0] + d[5] * up[2] > .3) return hit(d, n);
		}
		double[] hip = world(new double[] {r[0] * .12, h * 1.05, r[2] * .12 + mesh.cephZ * .8}), over = add(world(new double[] {r[0], high, r[2]}), lead);
		double[] w = g.ray(hip, over);
		if (w != null) { // something tall in the way: put the foot on it, a little lower than the ray
			double[] on = mad(new double[] {w[0], w[1], w[2]}, new double[] {w[3], w[4], w[5]}, .02);
			double[] top = g.ray(on, mad(on, up, -high * S * .55));
			if (top != null) return hit(top, n);
			double[] side = g.ray(mad(mad(on, up, -high * S * .5), new double[] {w[3], w[4], w[5]}, .15), mad(mad(on, up, -high * S * .5), new double[] {w[3], w[4], w[5]}, -.25));
			return hit(side != null ? side : w, n);
		}
		double[] d = g.ray(over, mad(flat, up, -low * S));
		if (d != null) return hit(d, n);
		double[] under = mad(flat, up, -.30 * Math.min(1, S)); // past an edge: feel back for the side of the block
		double[] e = g.ray(under, mad(origin, up, -.30 * Math.min(1, S)));
		if (e != null) return hit(e, n);
		double depth = Math.min(low * 1.25, total * .8);
		for (int k = 0; k < SPREAD.length; k += 2) { // swing the leg aside or pull it in until something holds
			double c = Math.cos(SPREAD[k] * q), z = Math.sin(SPREAD[k] * q), m = SPREAD[k + 1], x0 = r[0], z0 = r[2] - mesh.cephZ;
			double[] near = world(new double[] {(x0 * c + z0 * z) * m, h, (z0 * c - x0 * z) * m + mesh.cephZ});
			d = g.ray(near, mad(near, up, -(h + depth) * S));
			if (d != null && d[4] * up[1] + d[3] * up[0] + d[5] * up[2] > .3) return hit(d, n);
		}
		n[0] = null;
		return mad(flat, up, -.22 * reach * S); // nothing: the leg dangles
	}

	/** Angle offset, reach factor. */
	private static final double[] SPREAD = {0, .72, .42, .95, -.42, .95, .42, .68, -.42, .68, .8, .85, -.8, .85, 0, .48, 0, 1.18};

	private double[] target(Input in, Ground g, int i, int s, double[] lead, double[][] n) {
		return seek(in, g, i, s == 0 ? -1 : 1, lead, n);
	}

	/** Slow, fast, slow: no jerk at either end. */
	private static double ease(double u) { u = clamp(u, 0, 1); return u * u * u * (10 - 15 * u + 6 * u * u); }

	/** Where the spot under a hip will have moved to after a while: straight on, and around when it turns. */
	private double[] ahead(int i, int s, double[] v, double time) {
		double[] at = sub(world(rest(i, s == 0 ? -1 : 1)), origin), flat = mad(at, up, -dot(at, up));
		return add(scale(v, time), sub(apply(axis(up, clamp(turning * time, -.7, .7)), flat), flat));
	}

	/** A lead that stays inside the wedge: hurrying or spinning, a leg reaches only as far as its own ground goes. */
	private double[] within(int i, int s, double[] lead) {
		int q = s == 0 ? -1 : 1; double[] rest = world(rest(i, q)), to = local(add(rest, lead)), p = polar(i, s, to), k = keep(i, p, .06); double r = mesh.legs[i].reach; k[1] = Math.min(k[1], r * 1.22);
		return sub(world(flat(i, s, k)), rest);
	}
	private void lift(int i, int s, double time) { from[i][s] = foot[i][s].clone(); stepTime[i][s] = 0; stepLen[i][s] = time; aim[i][s] = null; aimSoft[i][s] = null; aimAge[i][s] = 0; }

	/** Legs that were cut off: 1 whole, 0 a stump; what grows back grows slowly. */
	private double[][] whole; private int lost; private double limp, sag;
	private boolean gone(int i, int s) { return (lost >> i * 2 + s & 1) != 0; }
	private void count(Input in, double dt) {
		if (whole == null) { whole = new double[legs][2]; for (int i = 0; i < legs; i++) for (int s = 0; s < 2; s++) whole[i][s] = (in.lost >> i * 2 + s & 1) != 0 ? 0 : 1; }
		lost = in.lost; double side_ = 0, all = 0;
		for (int i = 0; i < legs; i++) for (int s = 0; s < 2; s++) { if (gone(i, s)) { whole[i][s] = 0; side_ += s == 0 ? -1 : 1; all++; } else whole[i][s] = Math.min(1, whole[i][s] + dt / 2.6); }
		limp += (clamp(side_ * .10, -.32, .32) - limp) * Math.min(1, dt * 5); sag += (clamp(all * .055, 0, .42) - sag) * Math.min(1, dt * 5);
	}

	private void walk(Input in, Ground g, double dt, int lod) {
		double reach = meanReach();
		double[] v = {vx, vy, vz};
		v = mad(v, up, -dot(v, up));
		double speed = len(v), pace = speed + Math.abs(turning) * reach * .55;
		boolean moving = pace > .12 * Math.sqrt(S);
		double want = clamp(manner.stride * reach * (.86 + .30 * Math.min(1, pace / (3.2 * reach))) / Math.max(pace, .05), .26 + .07 * Math.min(2, S), 1.35);
		cycle += (want - cycle) * Math.min(1, dt * 8);
		double before = clock;
		if (moving) clock += dt / cycle;
		int up_ = 0;
		for (int i = 0; i < legs; i++) for (int s = 0; s < 2; s++) if (from[i][s] != null) up_++;
		double front = 0, back = 0, left = 0, right = 0; int nf = 0, nb = 0, nl = 0, nr = 0;
		double[][] n = new double[1][];
		for (int i = 0; i < legs; i++) {
			if (mesh.legs[i].arm) continue;
			double total = (mesh.legs[i].len[0] + mesh.legs[i].len[1] + mesh.legs[i].len[2]) * S;
			for (int s = 0; s < 2; s++) {
				if (gone(i, s)) { foot[i][s] = world(rest(i, s == 0 ? -1 : 1)); from[i][s] = null; aim[i][s] = null; aimSoft[i][s] = null; normal[i][s] = null; continue; }
				double shift = .5 * ((i + s) & 1) + .085 * (legs - 1 - i); // a wave from the last pair to the first, left against right
				if (from[i][s] != null) {
					stepTime[i][s] += dt;
					double u = Math.min(1, stepTime[i][s] / stepLen[i][s]), left_ = stepLen[i][s] - stepTime[i][s];
					if (aim[i][s] == null || u < .62 && (aimAge[i][s] += dt) > .05) {
						aim[i][s] = target(in, g, i, s, within(i, s, ahead(i, s, v, Math.max(0, left_) + (moving ? cycle * (1 - SWING_PART) * .46 : 0))), n);
						aimNormal[i][s] = n[0]; aimAge[i][s] = 0;
						if (aimSoft[i][s] == null) aimSoft[i][s] = aim[i][s].clone();
					}
					aimSoft[i][s] = lerp(aimSoft[i][s], aim[i][s], left_ <= dt ? 1 : Math.min(1, dt * 1.9 / left_));
					double[] a = from[i][s], t = aimSoft[i][s], d = sub(t, a);
					double rise = dot(d, up), high = Math.abs(rise);
					double[] flat = mad(d, up, -rise);
					double go = ease(high > .25 ? rise > 0 ? (u - .16) / .84 : u / .84 : u), climb_ = ease(high > .25 ? rise > 0 ? u / .72 : (u - .28) / .72 : u); // up first, then over; over first, then down
					double arc = Math.pow(Math.sin(Math.PI * u), 1.25) * (manner.lift * reach * (.10 + .10 * Math.min(1, len(flat) / (reach * .8))) + high * .16);
					double[] pa = keep(i, polar(i, s, local(a)), 0), pt = keep(i, polar(i, s, local(t)), 0), round = world(flat(i, s, new double[] {pa[0] + (pt[0] - pa[0]) * go, pa[1] + (pt[1] - pa[1]) * go, 0})); // around the hip, never through the middle
					double[] p = mad(round, up, dot(sub(a, round), up) + rise * climb_ + arc);
					if (high > .3 && normal[i][s] != null && aimNormal[i][s] != null) { double[] out = lerp(normal[i][s], aimNormal[i][s], u); out = mad(out, up, -dot(out, up)); p = mad(p, out, Math.sin(Math.PI * u) * reach * .16); }
					foot[i][s] = p;
					if (u >= 1) { if (aimNormal[i][s] != null && landed.size() < 8) landed.add(aim[i][s]); foot[i][s] = aim[i][s]; normal[i][s] = aimNormal[i][s]; from[i][s] = null; aim[i][s] = null; }
				} else if (normal[i][s] == null) { // no foothold: follow the body, keep feeling around
					foot[i][s] = lerp(foot[i][s], add(mad(world(rest(i, s == 0 ? -1 : 1)), up, -.22 * reach), scale(up, .06 * reach * Math.sin(last * 3.2 + i * 2 + s))), Math.min(1, dt * 8));
					if ((aimAge[i][s] += dt) > .10) {
						aimAge[i][s] = 0;
						double[] t = target(in, g, i, s, ahead(i, s, v, .1), n);
						if (n[0] != null) { lift(i, s, .22); aim[i][s] = t; aimSoft[i][s] = t.clone(); aimNormal[i][s] = n[0]; normal[i][s] = up; }
					}
				} else {
					double[] d = sub(foot[i][s], world(rest(i, s == 0 ? -1 : 1)));
					double vert = dot(d, up), flat = len(mad(d, up, -vert)), stretch = len(sub(foot[i][s], world(new double[] {0, mesh.height, mesh.cephZ})));
					double e = flat + Math.max(0, Math.abs(vert) - mesh.height * S) * .6;
					double[] mine = polar(i, s, local(foot[i][s])), own = wedge(i);
					boolean over = mine[0] < own[0] || mine[0] > own[1] || mine[1] < mesh.legs[i].reach * .30;
					boolean turn = moving && Math.floor(clock + shift) > Math.floor(before + shift) && e > reach * .05;
					boolean torn = over || stretch > total * .985 || e > reach * 1.02 || (aimAge[i][s] += dt) > .55 + .07 * i && footLost(in, g, i, s);
					if (aimAge[i][s] > 1) aimAge[i][s] = 0;
					if (turn) { lift(i, s, clamp(cycle * SWING_PART, .085, .42)); up_++; }
					else if (torn && (over || up_ < legs + 1)) { lift(i, s, clamp(cycle * SWING_PART, .10, .20)); up_++; }
					else if (!moving && e > reach * .15 && up_ < Math.max(1, legs / 2)) { lift(i, s, .24 + .05 * Math.min(2, S)); up_++; }
				}
				double[] stand = from[i][s] != null && aimSoft[i][s] != null ? aimSoft[i][s] : foot[i][s];
				double y = dot(sub(stand, origin), up);
				if (i < legs / 2.0) { front += y; nf++; } else { back += y; nb++; }
				if (s == 0) { left += y; nl++; } else { right += y; nr++; }
			}
		}
		if (nf > 0 && nb > 0 && nl > 0 && nr > 0) {
			double soft = clamp(8 / Math.sqrt(Math.max(.4, S)), 4.5, 11);
			pitch = gPitch.to(clamp(-(front / nf - back / nb) / (reach * 1.25) * .72, -.62, .62), soft, dt);
			roll = gRoll.to(clamp((right / nr - left / nl) / (reach * 1.55) * .62, -.42, .42), soft, dt);
		}
	}

	/** Every leg owns a wedge of ground around its hip, up to half way to its neighbours. Hips stand in a row, so feet that keep to their wedges can never cross. */
	private double[] wedge(int i) {
		double me = mesh.legs[i].angle, a = i == 0 || mesh.legs[i - 1].arm ? Math.max(-.12, me - .62) : (me + mesh.legs[i - 1].angle) * .5 + .035, b = i == legs - 1 ? Math.min(Math.PI + .06, me + .62) : (me + mesh.legs[i + 1].angle) * .5 - .035;
		return new double[] {a, b};
	}
	/** Around the hip: angle, distance, height. The angle is counted from the resting one, so that it never wraps on the side the leg is on. */
	private double[] polar(int i, int s, double[] f) { int q = s == 0 ? -1 : 1; Mesh.Leg l = mesh.legs[i]; double x = q * f[0] - l.attach[0], z = f[2] - l.attach[2]; return new double[] {l.angle + Math.IEEEremainder(Math.atan2(x, z) - l.angle, 2 * Math.PI), Math.hypot(x, z), f[1]}; }
	private double[] flat(int i, int s, double[] p) { int q = s == 0 ? -1 : 1; Mesh.Leg l = mesh.legs[i]; return new double[] {q * (l.attach[0] + Math.sin(p[0]) * p[1]), p[2], l.attach[2] + Math.cos(p[0]) * p[1]}; }
	/** Into the wedge, and not under the belly. */
	private double[] keep(int i, double[] p, double slack) { double[] w = wedge(i); double r = mesh.legs[i].reach; return new double[] {clamp(p[0], w[0] + slack, w[1] - slack), Math.max(p[1], r * .34 * (1 - .5 * squeeze)), p[2]}; }

	/** Angle of a foot around its hip: 0 straight ahead, growing backwards. */
	private double sector(int i, int s) {
		int q = s == 0 ? -1 : 1; Mesh.Leg l = mesh.legs[i]; double[] f = local(from[i][s] != null && aimSoft[i][s] != null ? aimSoft[i][s] : foot[i][s]);
		double a = Math.atan2(q * f[0] - l.attach[0], f[2] - l.attach[2]);
		return a < -1.7 ? a + 2 * Math.PI : a;
	}

	/** The block under a planted foot was mined. */
	private boolean footLost(Input in, Ground g, int i, int s) {
		aimAge[i][s] = 0;
		return in.inWorld && g.ray(mad(foot[i][s], normal[i][s], .12), mad(foot[i][s], normal[i][s], -.12)) == null;
	}

	private void ik(double[] a, double[] f, double[] l, double[] out, double[] arm, double[] ground, double[][] res) { ik(a, f, l, out, arm, ground, res, 0, 0); }
	private void ik(double[] a, double[] f, double[] l, double[] out, double[] arm, double[] ground, double[][] res, double swing, double tilt) { ik(a, f, l, out, arm, ground, res, swing, tilt, null, 1); }
	/** Hip, knee, ankle, tip. {@code keep} remembers which way the knee pointed, so it swings over instead of flipping over. */
	private void ik(double[] a, double[] f, double[] l, double[] out, double[] arm, double[] ground, double[][] res, double swing, double tilt, double[] keep, double follow) {
		double[] ank, plane = out;
		double l1 = l[0], l2 = l[1], l3 = l[2];
		if (arm != null) ank = mad(f, unit(arm), -l3);
		else {
			double[] h = {f[0] - a[0], 0, f[2] - a[2]};
			double flat = len(h), side = clamp(flat / (l1 * .5), 0, 1);
			h = unit(lerp(out, flat > 1e-3 ? unit(h) : out, side)); plane = h;
			double gy = ground == null ? 1 : clamp(ground[1], 0, 1), w = clamp((f[1] - a[1] + .25) / .45, 0, 1) * smooth((gy - .5) / .45);
			double[] n = ground == null ? new double[] {0, 1, 0} : ground, d0 = unit(new double[] {n[0] * .94 + h[0] * (-.34 - tilt * gy), n[1] * .94 + .25 * (1 - gy), n[2] * .94 + h[2] * (-.34 - tilt * gy)}), d1 = unit(sub(a, f));
			d1[1] += .35;
			ank = mad(f, unit(lerp(d0, d1, w)), l3);
		}
		double[] v = sub(ank, a);
		double dist = clamp(len(v), Math.abs(l1 - l2) + .02, (l1 + l2) * .985);
		v = unit(v); ank = mad(a, v, dist);
		double an = Math.acos(clamp((l1 * l1 + dist * dist - l2 * l2) / (2 * l1 * dist), -1, 1));
		if (arm == null) { // a femur does not fold back over the body: the whole leg opens outwards instead
			double vo = v[0] * plane[0] + v[2] * plane[2], tilt_ = Math.atan2(v[1], vo), much = tilt_ + an - 1.48 - .42 * smooth((-v[1] - .05) / .35);
			if (much > 0 && tilt_ > -1.9) { double e = tilt_ - much; double[] side_ = {v[0] - plane[0] * vo, 0, v[2] - plane[2] * vo}; double k = Math.hypot(vo, v[1]); v = unit(new double[] {plane[0] * Math.cos(e) * k + side_[0], Math.sin(e) * k, plane[2] * Math.cos(e) * k + side_[2]}); double[] was = ank; ank = mad(a, v, dist); f = add(f, sub(ank, was)); }
		}
		double[] up = unit(new double[] {Math.signum(out[0]) * .75, 1, -.15});
		double[] pole = arm != null ? unit(mad(up, v, -dot(up, v))) : unit(cross(cross(plane, new double[] {0, 1, 0}), v)); // in the plane of the leg: up when it reaches out, outwards when it stands under the hip, never a flip between the two
		if (swing != 0) pole = apply(axis(v, swing), pole);
		if (keep != null) {
			if (len(keep) > .5) { double[] was = mad(keep, v, -dot(keep, v)); if (len(was) > .2) { was = unit(was); double c = clamp(dot(was, pole), -1, 1), ang = Math.acos(c) * Math.signum(dot(cross(was, pole), v)); pole = apply(axis(v, ang * follow), was); } }
			keep[0] = pole[0]; keep[1] = pole[1]; keep[2] = pole[2];
		}
		res[0] = mad(mad(a, v, Math.cos(an) * l1), pole, Math.sin(an) * l1);
		res[1] = ank;
		res[2] = mad(ank, unit(sub(f, ank)), l3);
	}

	private void bone(List<Bone> out, int part, double[] r, double[] t, double stretch) {
		if (part < 0) return;
		Bone b = new Bone(); b.part = part; b.r = r; b.t = scale(t, S); b.k = stretch * S / mesh.scale; out.add(b);
	}

	public List<Bone> update(Input in, Ground g, int lod) {
		double dt = in.time - last, t = in.time;
		boolean fresh = !(dt >= 0 && dt < .6) || Math.abs(in.x - lastX) + Math.abs(in.y - lastY) + Math.abs(in.z - lastZ) > 4;
		if (fresh) {
			dt = 0; vx = vy = vz = 0; bodyDrop = pitch = roll = turning = 0; gPitch.set(0); gRoll.set(0); lastYaw = in.yaw;
			free = in.flying || in.swimming ? 1 : 0; squeeze = in.tight ? 1 : 0; fit = in.tight ? clamp(in.height / kind.height * 1.12, .58, 1) : 1; S = mesh.scale * (1 - squeeze * (1 - fit)); hang = in.hang; air = 0; crouch = crouchV = leaning = flinch = 0; lastHurt = in.hurt; landed.clear();
			orient(in, g, 0, true);
			double[][] n = new double[1][];
			for (int i = 0; i < legs; i++) for (int s = 0; s < 2; s++) { foot[i][s] = target(in, g, i, s, new double[] {0, 0, 0}, n); normal[i][s] = n[0]; from[i][s] = null; aim[i][s] = null; aimAge[i][s] = i * .07 + s * .03; }
		} else if (dt > 1e-5) {
			double k = Math.min(1, dt * 12);
			vx += ((in.x - lastX) / dt - vx) * k; vy += ((in.y - lastY) / dt - vy) * k; vz += ((in.z - lastZ) / dt - vz) * k;
			boolean afloat = in.flying || in.swimming;
			free += ((afloat ? 1 : 0) - free) * Math.min(1, dt * 5);
			wingPhase += dt * (in.flying ? 34 + 10 * clamp(vy, -1, 1.5) : 6);
			double spin = Math.IEEEremainder(in.yaw - lastYaw, 2 * Math.PI) / dt; turning += (clamp(spin, -7, 7) - turning) * Math.min(1, dt * 10);
			orient(in, g, dt, false);
			double speed = Math.hypot(vx, vz), acc = clamp((speed - lastSpeed) / dt, -25, 25), turn = turning;
			lagV += (-lag * 90 - lagV * 9 + acc * 1.1) * Math.min(dt, .03); lag = clamp(lag + lagV * Math.min(dt, .03), -.5, .5); // the heavy abdomen trails behind the body
			swayV += (-sway * 70 - swayV * 8 - clamp(turn, -6, 6) * 6) * Math.min(dt, .03); sway = clamp(sway + swayV * Math.min(dt, .03), -.5, .5);
			lastSpeed = speed; lastYaw = in.yaw; phase += ((kind.centipede() ? Math.sqrt(vx * vx + vy * vy + vz * vz) : speed) / S * 6 + .4) * dt;
			aggro += ((in.aggressive ? 1 : 0) - aggro) * Math.min(1, dt * 4);
			arch += ((in.aggressive ? 1 : 0) - arch) * Math.min(1, dt * 2.5);
			open += ((in.aggressive ? .66 + .04 * Math.sin(t * 9) : .04) - open) * Math.min(1, dt * 6);
			squeeze += ((in.tight ? 1 : 0) - squeeze) * Math.min(1, dt * 5);
			if (in.tight) fit = clamp(in.height / kind.height * 1.12, .58, 1);
			S = mesh.scale * (1 - squeeze * (1 - fit));
			hang += (in.hang - hang) * Math.min(1, dt * 6);
			double wasAir = air;
			air += ((in.airborne && in.death < 0 ? 1 : 0) - air) * Math.min(1, dt * (in.airborne ? 9 : 16));
			if (wasAir > .5 && !in.airborne) crouchV -= clamp(-vy * .32, .8, 3.2);
			if (in.hurt < lastHurt - .05 && in.hurt < .3) { side = rnd.nextBoolean() ? 1 : -1; flinch = 1; crouchV -= 1.4; lagV += 5; swayV += side * 7; }
			lastHurt = in.hurt; flinch *= Math.exp(-dt * 7);
			double q = Math.min(dt, .03); crouchV += (-crouch * 150 - crouchV * 15) * q; crouch = clamp(crouch + crouchV * q, -.45, .25);
			leaning += (clamp(-turn * Math.min(1.2, speed / S) * .055, -.20, .20) - leaning) * Math.min(1, dt * 6);
			gaze += (clamp(in.lookYaw, -.9, .9) - gaze) * Math.min(1, dt * 5); gazeP += (clamp(in.lookPitch, -.6, .6) - gazeP) * Math.min(1, dt * 5);
			stride = clock * 1.3963;
			boolean waiting = speed < .06 && !in.aggressive && in.sleep < .1 && in.death < 0 && !in.climbing && !afloat && hang < .1 && !in.airborne;
			if (!waiting) { habit = 0; habitNext = .8 + rnd.nextDouble() * 2; }
			else if (habit == 0) { if ((habitNext -= dt) < 0) { habit = 1 + rnd.nextInt(3); habitSide = rnd.nextBoolean() ? 1 : -1; habitT = 0; } }
			else if ((habitT += dt) > (habit == 1 ? 2.4 : habit == 2 ? 1.5 : 1.8)) { habit = 0; habitNext = 1.2 + rnd.nextDouble() * 4; }
			if (!kind.centipede()) count(in, dt);
			if (in.death < 0 && !kind.centipede()) walk(in, g, dt, lod);
		}
		last = in.time; lastX = in.x; lastY = in.y; lastZ = in.z; ground = g; step = dt;
		if (fresh) { lift = bend = shoveX = shoveZ = liftTo = bendTo = shoveXTo = shoveZTo = 0; gLift.set(0); gBend.set(0); gShoveX.set(0); gShoveZ.set(0); for (int i = 0; i < legs; i++) for (int s = 0; s < 2; s++) { gKnee[i][s].set(0); gLean[i][s].set(0); aimSoft[i][s] = null; } for (int i = 0; i < legs; i++) for (int s = 0; s < 2; s++) { knee[i][s] = lean[i][s] = kneeTo[i][s] = leanTo[i][s] = 0; stuck[i][s] = 0; } }
		return kind.centipede() ? spine(in, g, lod, fresh) : pose(in, lod, t);
	}

	private List<Bone> pose(Input in, int lod, double t) {
		List<Bone> out = new ArrayList<>(64);
		Layout lay = layouts[lod];
		Mesh.Part[] parts = mesh.lods[lod];
		double a = in.attack, h0 = mesh.height, z = mesh.cephZ * 2, big = mesh.legs[mesh.legs[0].arm ? 1 : 0].len[0] / .62;
		double W = kind.windup() / 20.0, fall = .045 + W * .27, rest = .30 + W * .75, up = smooth(a / (W * .84)) * (1 - smooth((a - W + fall * .4) / fall)), hit = smooth((a - W + fall * .4) / fall) * (1 - smooth((a - W - fall * 1.1) / rest)); // raise, hold, strike, stay, let go
		dev.center.arachnophobia.Exit exit = dev.center.arachnophobia.Exit.of(kind); double gone = in.death < 0 ? -1 : Math.max(0, in.death - exit.still()), dying = in.death < 0 || exit.still() == 0 ? 0 : clamp(in.death / exit.still(), 0, 1);
		double flip = gone < 0 ? 0 : smooth(gone / exit.fall()), dead = gone < 0 ? 0 : smooth(gone / (exit.fall() + 1.1)), live = 1 - flip;
		double sl = smooth(in.sleep), swim = Math.max(free, hang), hung = smooth(hang), pace = Math.min(1, lastSpeed / (1.4 * S)), leap = smooth(air) * (1 - swim), wait = habit == 0 ? 0 : Math.sin(Math.PI * clamp(habitT / (habit == 1 ? 2.4 : habit == 2 ? 1.5 : 1.8), 0, 1));
		int blow = mesh.legs[0].arm || kind.centipede() || kind == Kind.BELLYMAW || in.fuse >= 0 ? 0 : in.blow % 3;
		double bite = blow == 1 ? hit : 0, slash = blow == 2 ? 1 : 0, hand = (in.blow / 3 & 1) == 0 ? 1 : -1;
		double h = h0 * (1 + .035 * Math.sin(t * 3)) + bodyDrop / S * live * (1 - swim) + (.10 * up - .06 * hit) * big;
		double pit = (pitch * (1 - swim) + (in.flying ? -.18 : in.swimming ? clamp(-vy * .25, -.8, .8) : 0) * swim - .10 * aggro - .28 * up + .20 * hit) * live, roll = Math.PI * exit.over() * flip + this.roll * live * (1 - swim) + exit.sway() * Math.sin(in.death * 5.5) * dying * live; pit -= exit.rear() * smooth(dying) * live * .8;
		h = h * live + Math.min(h0, exit.over() == 0 ? .30 : .42) * flip + (.45 * big * exit.over() * Math.sin(Math.PI * clamp(gone / exit.fall(), 0, 1)) + exit.lift() * big * smooth(dying) * live) * (gone >= 0 ? 1 : 0);
		h = h * (1 - .24 * squeeze) + (crouch * big + .026 * manner.weight * Math.sin(stride * 9) * pace * big - manner.low * h0 * Math.max(pace * .6, aggro) - .16 * leap * h0 - .05 * flinch * big) * live;
		pit += (clamp(-lag * .30, -.12, .12) + .018 * Math.sin(stride * 9 + 1.2) * pace - clamp(vy * .05, -.35, .35) * leap + .16 * bite) * live; roll += (leaning + .030 * manner.weight * Math.sin(stride * 4.5) * pace + .16 * side * flinch) * live * (1 - swim);
		h *= 1 - sag * live * (1 - swim); roll += limp * live * (1 - swim); pit += in.stun * .20 * live;
		pit = pit * (1 - hung) - .62 * hung; roll += Math.PI * hung * live;
		h = h * (1 - .62 * sl) + (swim > 0 ? swim * (in.height * (hung > .5 ? .5 : .45) / S - h0 * (hung > .5 ? 1 : .5) + .07 * Math.sin(t * (in.flying ? 5 : 2))) : 0);
		double chel = .12 + .08 * Math.sin(t * 7) + .40 * aggro + .6 * up + .3 * hit, palp = .35 + .3 * Math.sin(t * 6) + .3 * aggro;
		double abd = .04 * Math.sin(t * 3.1) + lag + .25 * up, sw = .04 * Math.sin(t * 2.3) + sway, swell = 1, maw = 0;
		if (habit == 3) abd += .30 * wait; abd += .10 * Math.abs(Math.sin(stride * 4.5)) * pace * .4 + .25 * leap;
		switch (kind) {
			case BELLYMAW -> { double snap = a < .5 ? Math.sin(Math.PI * clamp(a / .4, 0, 1)) : 0; abd = lag * .4 + 2.42 * arch * live; maw = open * (1 - .75 * snap) * live + .3 * dead; h += .12 * h0 * arch * live; pit = pitch * live; }
			case ABYSS -> { abd = .14 * Math.sin(t * 1.9) + lag * .6; sw = .12 * Math.sin(t * 1.4) + sway; }
			case HIVE -> abd = -.12 + .05 * Math.sin(t * 2.4) + lag * .5;
			case PUSTULE -> { if (in.fuse >= 0) { swell = 1 + .32 * in.fuse * in.fuse + .035 * Math.sin(t * (12 + 26 * in.fuse)) * in.fuse; h -= .06 * in.fuse; } }
			default -> { }
		}
		boolean solid = in.inWorld && lod < 2 && in.death < 0 && hang < .1;
		double calm = live * (1 - swim);
		h += lift / S * calm; abd += bend * live;
		double[] body = mul(ry((clamp(gaze * .34, -.3, .3) - .30 * hand * slash * (up - hit)) * live * (1 - hung)), mul(rz(roll), rx(pit))), yaw = frame, shift = scale(sub(origin, new double[] {in.x, in.y, in.z}), 1 / S), abR = mul(ry(sw), rx(abd)), bt = add(new double[] {0, h, 0}, scale(apply(transpose(frame), shoveX, 0, shoveZ), live / S));
		bt = add(bt, new double[] {-.05 * side * flinch * big, 0, (.42 * bite + .20 * slash * hit - .16 * up - .10 * flinch) * big * live});
		double look = (.16 * Math.sin(t * .63) * (1 - .6 * aggro) + .5 * sway + gaze * .55) * live, nod = (gazeP * .5 -.03 + .06 * Math.sin(t * 1.1) + .05 * Math.sin(t * 13) * aggro - .55 * up + .42 * hit) * live;
		double[] headR = lay.headPart < 0 ? ID : mul(ry(look), rx(nod)), headP = lay.headPart < 0 ? new double[] {0, 0, 0} : parts[lay.headPart].pivot;
		double gape = clamp(.10 + .06 * Math.sin(t * 1.9) + .30 * aggro + .75 * up + .35 * hit * Math.abs(Math.sin(t * 22)), 0, 1.1) * live + .5 * dead;

		for (int i = 0; i < parts.length; i++) {
			Role role = lay.role[i];
			if (role == Role.NONE) continue;
			Mesh.Part p = parts[i];
			double[] r = ID;
			double k = 1;
			switch (role) {
				case ABDOMEN -> { r = abR; k = swell; }
				case CHELICERA -> r = mul(rz(lay.side[i] * chel * .45), rx(-chel * .9));
				case PALP -> r = rx(-palp * (lay.side[i] > 0 ? 1 : .7));
				case HEAD, JAW, HALO, VEIL, SWAY, CORE -> {
					double[] own = p.pivot, turn = ID;
					int side = Integer.signum(lay.side[i]), no = Math.abs(lay.side[i]) - 1;
					switch (role) {
						case HEAD -> { }
						case JAW -> { double tw = 1 + .12 * Math.sin(t * 5 + side); turn = side == 0 ? rx(gape * .8) : mul(ry(side * gape * .75 * tw), rz(side * gape * .25)); }
						case HALO -> turn = axis(p.dir, t * p.open * (1 + .4 * aggro));
						case CORE -> k = 1 + .10 * Math.sin(t * 3.4) + .22 * up + .10 * aggro * Math.sin(t * 17);
						case VEIL -> turn = mul(rz(side * (.10 * Math.sin(t * 1.25 - no * .7) + .10 * aggro + .34 * up - .20 * hit)), mul(rx(.07 * Math.sin(t * 1.6 + no) - lag * .5), ry(side * (.12 * Math.sin(t * 1.25 - no * .7 - .9) - .16 * up))));
						default -> { double ph = no * 1.9 + side; turn = mul(rz(.09 * Math.sin(t * 1.3 + ph) + sway * .4), rx(.11 * Math.sin(t * 1.05 + ph * 1.7) + lag * .6 - (own[2] > 0 ? .85 * up - .55 * hit : 0))); }
					}
					if (role == Role.HEAD || role == Role.JAW) {
						double[] at = lay.headPart < 0 ? own : add(apply(headR, sub(own, headP)), headP);
						bone(out, i, mul(yaw, mul(body, mul(headR, turn))), add(apply(yaw, add(apply(body, at), bt)), shift), k);
					} else if (own[2] < 0 && role != Role.HALO) bone(out, i, mul(yaw, mul(body, mul(abR, turn))), add(apply(yaw, add(apply(body, apply(abR, own)), bt)), shift), k);
					else bone(out, i, mul(yaw, mul(body, turn)), add(apply(yaw, add(apply(body, own), bt)), shift), k);
					continue;
				}
				case PETAL -> r = mul(abR, axis(cross(new double[] {0, 0, -1}, p.dir), maw * p.open));
				case WING -> { // two pairs beat slightly out of step; folded over the back when walking
					int pair = -1 - lay.head[i]; double beat = Math.sin(wingPhase - pair * .7) * .95 * swim, fold = 1 - swim;
					r = mul(ry(lay.side[i] * (1.15 - .25 * pair) * fold), mul(rz(lay.side[i] * (beat + .10 * swim + .22 * fold)), rx(.35 * Math.cos(wingPhase - pair * .7) * swim)));
				}
				case TAIL -> { // each joint bends relative to the previous one
					int j = -1 - lay.head[i];
					double bend = (.50 + .05 * Math.sin(t * 2.2 + j * .6) + .10 * aggro + .16 * up - .52 * hit) * live;
					double[] tr = ID, at = parts[tail(lay, 0)].pivot;
					for (int m = 0; m <= j; m++) {
						tr = mul(tr, mul(ry(.07 * Math.sin(t * 1.7 + m * .5) + sway * .25), rx(bend)));
						if (m < j) at = add(at, apply(tr, sub(parts[tail(lay, m + 1)].pivot, parts[tail(lay, m)].pivot)));
					}
					bone(out, i, mul(yaw, mul(body, tr)), add(apply(yaw, add(apply(body, at), bt)), shift), 1);
					continue;
				}
				default -> { }
			}
			if (p.frame != null) r = mul(mul(p.frame, r), transpose(p.frame));
			double[] piv = p.pivot;
			if (lay.head[i] >= 0 && role != Role.WING && role != Role.TAIL) { // two heads, two tempers
				int s = lay.head[i] == 0 ? -1 : 1; double ph = lay.head[i] * 2.1;
				double[] hr = mul(ry(.22 * Math.sin(t * 2.3 + ph) + s * .12 * aggro), rx(-.05 + .14 * Math.sin(t * 3.7 + ph * 1.7) - .22 * aggro * Math.max(0, Math.sin(t * 7 + ph))));
				double[] c = {s * .50, s > 0 ? .34 : .10, .98};
				r = mul(hr, r); piv = add(apply(hr, sub(piv, c)), c);
			}
			bone(out, i, mul(yaw, mul(body, r)), add(apply(yaw, add(apply(body, piv), bt)), shift), k);
		}

		if (solid) room(in, lay, parts, out, add(apply(yaw, bt), shift), swim);

		double[][] res = new double[3][];
		double[] inv = transpose(frame);
		for (int i = 0; i < legs; i++) {
			Mesh.Leg l = mesh.legs[i];
			for (int s = 0; s < 2; s++) {
				int q = s == 0 ? -1 : 1;
				double sn = Math.sin(l.angle), cs = Math.cos(l.angle);
				double[] dir = {q * sn, 0, cs}, at = {q * l.attach[0] + dir[0] * l.attach[0] * .2, l.attach[1], l.attach[2] + dir[2] * l.attach[0] * .2};
				at = add(apply(body, at), bt);
				double[] f, arm = null, gn = null;
				if (l.arm) {
					double[][] w = weapon(q, a, t, h, z);
					f = w[0]; arm = new double[] {w[1][0] * q, w[1][1], w[1][2]};
				} else {
					f = local(foot[i][s]);
					gn = from[i][s] == null && normal[i][s] != null ? apply(inv, normal[i][s]) : null;
					if (swim > .01) {
						double ph = t * (in.flying ? 3 : 5 + 5 * Math.min(1, lastSpeed)) - i * .8 + s * Math.PI * (in.flying ? .4 : 0);
						double[] air = in.flying ? new double[] {q * (.35 + .55 * sn) * l.reach * .62, h - l.reach * (.30 + .05 * Math.sin(ph)), (cs * .55 - .30) * l.reach}
								: new double[] {q * l.reach * (.55 + .38 * sn + .10 * Math.sin(ph)), h + l.reach * (.06 + .16 * Math.sin(ph + 1.2)), (cs * .75 + .42 * Math.cos(ph)) * l.reach};
						f = lerp(f, air, smooth(swim)); if (swim > .4) gn = null;
					}
					if (hung > .01) { // the last pair holds the thread, the others grope below
						boolean hold = i == legs - 1; double gr = Math.sin(t * 1.7 + i * 1.3 + s * 2);
						f = lerp(f, hold ? new double[] {q * .05 * big, h + l.reach * .95, -.10 * big} : new double[] {q * l.reach * (.42 + .10 * gr), h + l.reach * (-.22 + .16 * Math.cos(t * 1.3 + i)), (cs * .62 + .10 * gr) * l.reach}, hung); gn = null;
					}
					if (leap > .02) { double st = clamp(vy * .12, -.5, .5); f = lerp(f, new double[] {q * l.reach * (.62 + .20 * sn), h - l.reach * (.34 + .25 * st), (cs * (.86 + .3 * st) - .16) * l.reach + mesh.cephZ}, leap); gn = null; }
					if (sl > 0) { f = lerp(f, new double[] {q * l.reach * (.30 + .18 * sn), 0, cs * l.reach * .46 + mesh.cephZ}, sl); gn = null; }
					if (i == 0) { // front legs threaten and strike
						if (up + hit > .05) gn = null;
						if (habit == 1 && q == habitSide) { gn = null; f = lerp(f, new double[] {q * .06 * big, h + (.02 + .10 * Math.sin(t * 9)) * big, z + (.42 + .08 * Math.cos(t * 9)) * big}, smooth(Math.min(1, wait * 1.6))); }
						if (habit == 2 && q == habitSide) { gn = null; double tap = Math.max(0, Math.sin(habitT * 12)); f = add(f, new double[] {q * .05 * wait * l.reach, (.05 + .20 * tap) * wait * l.reach, .22 * wait * l.reach}); }
						double still = (1 - pace) * (1 - pace), mine = slash == 0 ? blow == 1 ? .5 : 1 : q == hand ? 1 : 0, w = clamp(up * mine + (.20 + .10 * Math.sin(t * 1.3 + q)) * aggro * still * (1 - up - hit) * (kind == Kind.STALKER || kind == Kind.ALBINO ? .4 : 1), 0, 1);
						double[] hi = {q * l.reach * .46, h + l.len[0] * 1.10 * (1 - .8 * squeeze) + .06 * Math.sin(t * 10 + q), z + l.reach * .35}, low = {(slash > 0 ? .13 * q : blow == 1 ? .60 * q : .30 * q) * l.reach, .10 + (blow == 1 ? .22 : 0), z + l.reach * (blow == 1 ? .50 : .74)};
						f = lerp(f, hi, w); f = lerp(f, low, clamp(hit * mine, 0, 1)); double own = q * f[0]; if (up + hit > .05 && own < .16 * l.reach) f = new double[] {q * .16 * l.reach, f[1], f[2]};
					}
				}
				if (!l.arm && flip == 0 && hung < .01 && swim < .01) { // whatever the foot is doing, the leg that is drawn stays in its own wedge
					double[] w = wedge(i), hub = {q * at[0], at[2]}; double a_ = l.angle + Math.IEEEremainder(Math.atan2(q * f[0] - hub[0], f[2] - hub[1]) - l.angle, 2 * Math.PI), far_ = Math.hypot(q * f[0] - hub[0], f[2] - hub[1]);
					boolean busy = i == 0 && (up + hit > .05 || habit == 1 || habit == 2); double b_ = clamp(a_, w[0], w[1]), r_ = busy ? far_ : Math.max(far_, l.reach * .30 * (1 - .5 * squeeze) * (1 - sl));
					if (b_ != a_ || r_ != far_) f = new double[] {q * (hub[0] + Math.sin(b_) * r_), f[1], hub[1] + Math.cos(b_) * r_};
				}
				if (flip > 0) { // a dead spider curls: no blood pressure left to hold the legs open
					double tw = .05 * exit.twitch() * Math.sin(t * 38 + i) * Math.exp(-Math.max(0, gone - .9) * 1.6);
					double[] cur = {-q * .13 * big, h + (.55 + .05 * i) * big, (.32 + .16 * cs) * big}, wide = {-q * sn * .95 * big, h + .75 * big, (.3 + cs * .95) * big};
					gn = null; double[] g = lerp(wide, cur, dead * exit.curl()); if (exit.over() < 1) g = lerp(new double[] {q * sn * (1.15 - .5 * exit.curl() * dead) * big, .05, (.1 + cs * 1.1) * big}, g, exit.over()); g[0] += tw; g[1] += tw;
					f = lerp(f, g, flip); if (dead > .3) arm = null;
				}
				if (solid && !(swim > .4)) {
					double[] hip = place(at, yaw, shift, in);
					if (l.arm) { // a blade that would sink into a wall is held back
						double[] h_ = ground.ray(hip, place(f, yaw, shift, in));
						if (h_ != null && up + hit < .05) f = lerp(at, f, clamp(len(sub(new double[] {h_[0], h_[1], h_[2]}, hip)) / Math.max(.1, len(sub(place(f, yaw, shift, in), hip))) - .04, .25, 1));
					} else bendKnee(i, s, at, f, l.len, dir, gn, hip, yaw, shift, in);
				}
				if (arm == null) { // the sole turns to the surface it is about to touch, not at the moment it touches it
					double[] n = gn != null ? gn : from[i][s] != null && aimNormal[i][s] != null && stepTime[i][s] > stepLen[i][s] * .45 ? apply(inv, aimNormal[i][s]) : new double[] {0, 1, 0};
					footing[i][s] = footing[i][s] == null || step <= 0 ? n : unit(add(lerp(footing[i][s], n, 1 - Math.exp(-11 * step)), new double[] {0, 1e-6, 0})); gn = footing[i][s];
				}
				if (step <= 0) pole[i][s][0] = pole[i][s][1] = pole[i][s][2] = 0;
				double have = whole == null ? 1 : whole[i][s], size = have >= 1 ? 1 : have < .06 ? .5 : .5 + .5 * smooth(have);
				if (have < .06) { double[] st = add(at, new double[] {dir[0] * .5, -.12 + .10 * Math.sin(t * 9 + i * 2 + s), dir[2] * .5}); bone(out, lay.leg[i][0], mul(yaw, basis(sub(st, at))), add(apply(yaw, at), shift), .5); out.get(out.size() - 1).limb = i * 2 + s; continue; } // a stump that still tries to walk
				double[] len = size >= 1 ? l.len : scale(l.len, size); if (size < 1) f = lerp(add(at, scale(dir, .4)), f, size);
				ik(at, f, len, dir, arm, gn, res, knee[i][s], lean[i][s], pole[i][s], 1);
				double[] start = at;
				for (int k = 0; k < 3; k++) {
					bone(out, lay.leg[i][k], mul(yaw, basis(sub(res[k], start))), add(apply(yaw, start), shift), size); if (!out.isEmpty()) out.get(out.size() - 1).limb = i * 2 + s;
					start = res[k];
				}
			}
		}
		return out;
	}

	private double[] place(double[] v, double[] yaw, double[] shift, Input in) { return add(scale(add(apply(yaw, v), shift), S), new double[] {in.x, in.y, in.z}); }

	/** Feels the space around the finished pose and remembers how to stand next frame so that nothing sits inside a block. */
	private void room(Input in, Layout lay, Mesh.Part[] parts, List<Bone> bones, double[] centre, double swim) {
		double soft = clamp(11 / Math.sqrt(Math.max(.4, S)), 6, 13);
		lift = gLift.to(liftTo, soft, step); bend = gBend.to(bendTo, 8, step); shoveX = gShoveX.to(shoveXTo, soft, step); shoveZ = gShoveZ.to(shoveZTo, soft, step);
		if ((roomAge += step) < .045) return;
		double dt = Math.min(roomAge, .1); roomAge = 0;
		double[] pos = {in.x, in.y, in.z}, c = add(scale(centre, S), pos);
		double margin = .10 + .05 * S, raise = -margin, curl = -margin, xp = 0, xn = 0, zp = 0, zn = 0;
		boolean any = false;
		double[] inside = ground.ray(c, mad(c, up, .05));
		if (squeeze > .4 && (inside != null || liftTo > 0)) { liftTo = Math.max(0, liftTo - 4 * dt * S); if (inside != null) return; }
		if (inside != null) { liftTo = Math.min(Math.max(liftTo, lift) + 3 * dt * S, mesh.height * S * 1.3); return; }
		for (Bone b : bones) {
			int[] probe = lay.probe[b.part];
			if (probe.length == 0) continue;
			float[] v = parts[b.part].pos;
			boolean tail = lay.role[b.part] == Role.ABDOMEN || lay.role[b.part] == Role.TAIL;
			for (int i : probe) {
				double k = mesh.scale * b.k;
				double[] q = add(add(apply(b.r, v[i * 3] * k, v[i * 3 + 1] * k, v[i * 3 + 2] * k), b.t), pos), d = sub(q, c);
				double l = len(d);
				if (l < .05) continue;
				double[] h = ground.ray(c, mad(q, d, margin / l));
				if (h == null) continue;
				double[] n = {h[3], h[4], h[5]};
				double deep = dot(sub(new double[] {h[0], h[1], h[2]}, q), n), rise = dot(n, this.up);
				any = true;
				if (rise > .5) { raise = Math.max(raise, tail && d[0] * frame[2] + d[2] * frame[8] < 0 ? deep * .6 : deep); if (tail) curl = Math.max(curl, deep); }
				else if (rise < -.5) raise = Math.min(raise, -Math.max(0, deep));
				else { deep += .04; if (n[0] > .5) xp = Math.max(xp, deep); if (n[0] < -.5) xn = Math.max(xn, deep); if (n[2] > .5) zp = Math.max(zp, deep); if (n[2] < -.5) zn = Math.max(zn, deep); if (tail) curl = Math.max(curl, deep * .8); }
			}
		}
		double max = mesh.height * S, half = in.width * .45 + .25;
		if (raise > 0) liftTo = Math.max(liftTo, lift + raise + .03); else if (raise <= -margin * .98) liftTo -= .9 * dt * (1 + S * .3); else if (raise < 0 && raise > -margin * .5) liftTo = Math.min(liftTo, lift + .02);
		liftTo = clamp(liftTo, 0, max * 1.3);
		bendTo = clamp(curl > 0 ? Math.max(bendTo, bend + curl * .55) : curl <= -margin * .98 ? bendTo - .5 * dt : bendTo, 0, 1.05);
		double gx = xp > 0 && xn > 0 ? (xp - xn) * .5 : xp - xn, gz = zp > 0 && zn > 0 ? (zp - zn) * .5 : zp - zn, slow = Math.max(0, 1 - .9 * dt);
		shoveXTo = clamp(gx != 0 ? shoveX + gx : shoveXTo * slow, -half, half);
		shoveZTo = clamp(gz != 0 ? shoveZ + gz : shoveZTo * slow, -half, half);
		crowded = any;
	}

	private static final double[] SWING = {0, .25, -.25}, TILT = {0, .30, -.45, -.95};

	/** Segments of a leg that run through blocks, 0 = clean. The last bit of the foot stands on the block, that is fine. */
	private double cuts(double[] a, double[] hip, double[][] res, double[] yaw, double[] shift, Input in) {
		double[] k = place(res[0], yaw, shift, in), n = place(res[1], yaw, shift, in), f = place(res[2], yaw, shift, in);
		double c = 0;
		if (ground.ray(hip, k) != null) c += 1;
		if (ground.ray(k, n) != null) c += 1;
		if (ground.ray(n, lerp(n, f, .90)) != null) c += .8;
		return c;
	}

	private void bendKnee(int i, int s, double[] at, double[] f, double[] l, double[] dir, double[] gn, double[] hip, double[] yaw, double[] shift, Input in) {
		knee[i][s] = gKnee[i][s].to(kneeTo[i][s], 9, step); lean[i][s] = gLean[i][s].to(leanTo[i][s], 9, step);
		if ((kneeAge[i][s] += step) < .13 + .012 * i || from[i][s] != null) return;
		kneeAge[i][s] = 0;
		double[][] res = new double[3][];
		ik(at, f, l, dir, null, gn, res, kneeTo[i][s], leanTo[i][s]);
		double now = cuts(at, hip, res, yaw, shift, in);
		if (now == 0) {
			stuck[i][s] = Math.max(0, stuck[i][s] - 1);
			if (kneeTo[i][s] == 0 && leanTo[i][s] == 0) return;
			ik(at, f, l, dir, null, gn, res, kneeTo[i][s] * .5, leanTo[i][s] * .5); // relax towards the natural stance when there is room again
			if (cuts(at, hip, res, yaw, shift, in) == 0) { kneeTo[i][s] *= Math.abs(kneeTo[i][s]) < .15 ? 0 : .5; leanTo[i][s] *= Math.abs(leanTo[i][s]) < .15 ? 0 : .5; }
			return;
		}
		double best = now, bs = kneeTo[i][s], bl = leanTo[i][s];
		search: for (double tilt : TILT) for (double swing : SWING) {
			ik(at, f, l, dir, null, gn, res, swing, tilt);
			double c = cuts(at, hip, res, yaw, shift, in);
			if (c < best - .01) { best = c; bs = swing; bl = tilt; if (c == 0) break search; }
		}
		kneeTo[i][s] = bs; leanTo[i][s] = bl;
		if (best > 0 && from[i][s] == null && normal[i][s] != null && ++stuck[i][s] > 3) lift(i, s, .24); // no good angle: another foothold
	}

	private static int tail(Layout lay, int joint) {
		for (int i = 0; i < lay.role.length; i++) if (lay.role[i] == Role.TAIL && lay.head[i] == -1 - joint) return i;
		return 0;
	}

	/** Scythes and lances: foot target plus blade direction. */
	private double[][] weapon(int q, double a, double t, double h, double z) {
		boolean king = kind == Kind.BONEKING;
		if ((kind == Kind.MANTIS || kind == Kind.ORCHIDMANTIS || kind == Kind.GHOSTMANTIS || kind == Kind.MANTISDRAGON)) { // folded in prayer, then faster than you see
			double e = a, hit = smooth((e - .12) / .05) * (1 - smooth((e - .34) / .3)), lift = smooth(e / .12) * (1 - smooth((e - .12) / .05));
			if (a > 3) hit = lift = 0;
			double[] p = {q * (mesh.armRest[0] + .10 * lift), h + mesh.armRest[1] + .04 * Math.sin(t * 1.7 + q) + .25 * lift, z + mesh.armRest[2] - .15 * lift};
			return new double[][] {lerp(p, new double[] {q * .20, h - .25, z + 2.0}, hit), lerp(mesh.armDir, new double[] {-.12, -.35, .95}, hit)};
		}
		double d = king ? 0 : q > 0 ? 0 : .14, e = a - d;
		double up = smooth(e / .16) * (a < 5 ? 1 : 0), st = smooth((e - .18) / .09), rc = smooth((e - .55) / .45);
		if (e < 0 || a > 3) { up = st = 0; rc = 1; }
		double[] idle = {q * mesh.armRest[0], h + mesh.armRest[1] + .05 * Math.sin(t * 2.1 + q) + .10 * aggro, z + mesh.armRest[2]};
		double[] raise = king ? new double[] {q * 1.0, h + 2.0, z + .7} : new double[] {q * 1.05, h + 1.75, z + .55};
		double[] strike = king ? new double[] {q * .50, .02, z + 1.65} : new double[] {-q * .6, .20, z + 1.6};
		double[] d0 = mesh.armDir, d1 = king ? new double[] {.10, .95, .22} : new double[] {.12, .9, .35}, d2 = king ? new double[] {-.06, -.96, .25} : new double[] {-.45, -.75, .6};
		double[] p = lerp(lerp(lerp(idle, raise, up), strike, st), idle, rc), v = lerp(lerp(lerp(d0, d1, up), d2, st), d0, rc);
		return new double[][] {p, v};
	}

	// ---- the centipede: vertebrae follow the exact path of the head
	private static final int SEGMENTS = 13;
	private static final double SPACING = .40;

	/** The body is a chain: every link hangs on the one before it at a fixed distance, lies on what is under it and bends only so far. Nothing can part it. */
	private double[][] link, linkUp;
	private double gapTo(int i) { return (i == 1 ? .22 : SPACING) * S; }
	private static double[] bent(double[] d, double[] to, double most) { // d, but no more than so far from the other
		double c = clamp(dot(d, to), -1, 1), a = Math.acos(c); if (a <= most) return d;
		double[] side = mad(d, to, -c); if (len(side) < 1e-4) side = cross(to, new double[] {.1, 1, .05}); side = unit(side);
		return add(scale(to, Math.cos(most)), scale(side, Math.sin(most)));
	}
	private void drag(Input in, Ground g, boolean fresh) {
		int n = SEGMENTS + 1; double H = mesh.height * S, dt = step; double[] fwd = apply(frame, 0, 0, 1);
		if (link == null || fresh) { link = new double[n][]; linkUp = new double[n][]; double u = 0; for (int i = 0; i < n; i++) { if (i > 0) u += gapTo(i); link[i] = add(mad(origin, fwd, -u), scale(up, H)); linkUp[i] = up.clone(); } }
		link[0] = mad(origin, up, H); linkUp[0] = up;
		boolean afloat = in.swimming || in.flying; double most = kind.walking() > 4 ? .44 : .40;
		for (int i = 1; i < n; i++) {
			double L = gapTo(i); double[] prev = link[i - 1], d = unit(sub(link[i], prev));
			d = bent(d, i == 1 ? scale(fwd, -1) : unit(sub(prev, link[i - 2])), i == 1 ? .60 : most);
			double[] c = mad(prev, d, L), u = linkUp[i], to = c, lie = i == 1 ? up : linkUp[i - 1];
			if (in.inWorld && !afloat) {
				double[] h = g.ray(prev, mad(c, d, H * .5));
				if (h == null) h = g.ray(c, mad(c, u, -H * 2.4));
				if (h == null && u[1] < .8) h = g.ray(mad(c, u, -H * 1.6), mad(prev, u, -H * 1.6)); // round the edge of a block
				if (h == null) h = g.ray(c, add(c, new double[] {0, -H * 2.6, 0}));
				if (h != null) { double[] nn = {h[3], h[4], h[5]}; double deep = dot(sub(c, new double[] {h[0], h[1], h[2]}), nn); to = mad(c, nn, H - deep); lie = nn; }
				else to = add(c, new double[] {0, -.5 * S, 0});
			}
			c = lerp(c, to, dt <= 0 ? 1 : 1 - Math.exp(-(h(to, c) > H ? 9 : 16) * dt)); d = unit(sub(c, prev)); link[i] = mad(prev, d, L);
			linkUp[i] = unit(add(lerp(u, lie, dt <= 0 ? 1 : 1 - Math.exp(-8 * dt)), new double[] {1e-6, 1e-6, 0}));
		}
	}
	private static double h(double[] a, double[] b) { return len(sub(a, b)); }
	/** The chain as it is shown: a snake lies in curves, a centipede rears; the links keep their distance all the same. */
	private double[][] shape(Input in, double rear) {
		int n = link.length; double[][] p = new double[n][]; double u = 0;
		for (int i = 0; i < n; i++) {
			if (i > 0) u += gapTo(i) / S; p[i] = link[i];
			if (kind.walking() < 13 && in.death < 0 && i > 0) { double[] side = cross(linkUp[i], unit(sub(link[i], link[i - 1]))); double l = len(side); if (l > 1e-6) p[i] = mad(p[i], side, S * .21 / l * clamp((u - (kind.walking() > 0 ? 1.1 : .15)) / .7, 0, 1) * Math.sin((phase / 6 - u) * 3.6)); }
			p[i] = mad(p[i], linkUp[i], S * rear * Math.pow(clamp(1 - u / 1.9, 0, 1), 1.5));
		}
		if (kind.walking() < 13) for (int i = 1; i < n; i++) p[i] = mad(p[i - 1], unit(sub(p[i], p[i - 1])), gapTo(i));
		else if (rear > .001) for (int i = Math.min(6, n - 1) - 1; i >= 0; i--) p[i] = mad(p[i + 1], unit(sub(p[i], p[i + 1])), gapTo(i + 1));
		return p;
	}

	private static double[] basisUp(double[] d, double[] upHint) {
		d = unit(d);
		double[] x = cross(upHint, d);
		x = len(x) < 1e-3 ? new double[] {1, 0, 0} : unit(x);
		double[] y = cross(d, x);
		return new double[] {x[0], y[0], d[0], x[1], y[1], d[1], x[2], y[2], d[2]};
	}

	/** One of the 26 feet: where it stands in the world, and the step it is in the middle of. */
	private static final class Foot { final double[] pole = new double[3]; double[] at, from, aim, soft; double u, len, age, wave = Double.NaN; }
	private Foot[][] feet;

	/** Ground for a foot of one segment: straight out from the hip first, then down past the edge. */
	private static double[] sole(Ground g, double[] hip, double[] base, double[] n) {
		double[] over = mad(base, n, .75), w = g.ray(hip, over);
		if (w == null) w = g.ray(over, mad(base, n, -.9));
		return w == null ? mad(base, n, -.12) : new double[] {w[0], w[1], w[2]};
	}

	/** Planted feet that step in a wave running along the body. Returns the foot in world space. */
	private double[] creep(Ground g, Foot o, double wave, double[] hip, double[] base, double[] n, double[] ahead, double reach, double speed) {
		double cyc = 1.05 * S / Math.max(speed, .02);
		boolean turn = Double.isNaN(o.wave) || Math.floor(wave) != Math.floor(o.wave); o.wave = wave;
		if (o.at == null || len(sub(o.at, base)) > reach * 1.6) { o.at = sole(g, hip, base, n); o.from = null; return o.at; }
		if (o.from == null) {
			double off = len(sub(o.at, base));
			if (turn && off > .06 * S || off > reach * .62 || len(sub(o.at, hip)) > reach * 1.02) { o.from = o.at; o.u = 0; o.len = clamp(.40 * cyc, .08, .34); o.aim = null; o.age = 0; }
			else return o.at;
		}
		o.u += step; double u = Math.min(1, o.u / o.len), rest = o.len - o.u;
		if (o.aim == null || u < .6 && (o.age += step) > .06) { o.age = 0; o.aim = sole(g, hip, add(base, scale(ahead, Math.min(.30 * S, speed * (Math.max(0, rest) + .28 * cyc)))), n); if (o.soft == null || u <= step / o.len + 1e-6) o.soft = o.aim.clone(); }
		o.soft = lerp(o.soft, o.aim, rest <= step ? 1 : Math.min(1, step * 1.9 / rest));
		double[] d = sub(o.soft, o.from); double rise = dot(d, n), high = Math.abs(rise); double[] flat = mad(d, n, -rise);
		double go = ease(high > .25 ? rise > 0 ? (u - .16) / .84 : u / .84 : u), hop = ease(high > .25 ? rise > 0 ? u / .72 : (u - .28) / .72 : u);
		o.at = mad(mad(o.from, flat, go), n, rise * hop + Math.pow(Math.sin(Math.PI * u), 1.25) * (.17 * S + high * .15));
		if (u >= 1) { o.at = o.aim; o.from = null; o.soft = null; }
		return o.at;
	}

	/** Feet of a chain stand as far out as its legs are long. */
	private double wideOf() { return switch (kind) { case MILLIPEDE -> .36; case HOUSEPEDE -> 1.45; case SERPENT, SERPENTMOTHER -> 1.15; default -> 1; }; }
	private List<Bone> spine(Input in, Ground g, int lod, boolean fresh) {
		if (feet == null || fresh) { feet = new Foot[SEGMENTS][2]; for (Foot[] f : feet) { f[0] = new Foot(); f[1] = new Foot(); } }
		double going = Math.sqrt(vx * vx + vy * vy + vz * vz);
		List<Bone> out = new ArrayList<>(128);
		Layout lay = layouts[lod];
		Mesh.Part[] parts = mesh.lods[lod];
		double[] pos0 = {in.x, in.y, in.z}; drag(in, g, fresh);
		double a = in.attack, rear = smooth(a / .2) * (1 - smooth((a - .5) / .5)) * (kind == Kind.HOUSEPEDE ? .45 : .9) + .12 * aggro, dead = in.death < 0 ? 0 : smooth(in.death / 1.4), h = mesh.height * (1 - .72 * dead), t = in.time;
		double chel = .2 + .55 * aggro + .4 * rear * Math.sin(t * 26);
		double[][] pos = new double[SEGMENTS + 1][], rot = new double[SEGMENTS + 1][], ups = new double[SEGMENTS + 1][];
		double[][] chain = shape(in, rear); double H = mesh.height * S;
		for (int k = 0; k <= SEGMENTS; k++) {
			double[] f = k == 0 ? add(chain[0], add(scale(unit(sub(chain[0], chain[1])), .5), scale(apply(frame, 0, 0, 1), .5))) : chain[k - 1], q = k == SEGMENTS ? chain[k] : k == 0 ? chain[0] : chain[k + 1];
			ups[k] = k == 0 ? linkUp[0] : bent(unit(add(linkUp[k], scale(ups[k - 1], .6))), ups[k - 1], .42); // neighbours never twist far apart
			rot[k] = basisUp(sub(f, q), ups[k]); pos[k] = scale(sub(mad(chain[k], new double[] {rot[k][1], rot[k][4], rot[k][7]}, -H), pos0), 1 / S); // the plate turns round the joint, not beside it
		}
		double[] r0 = mul(rot[0], rx(-.5 * rear));
		for (int i = 0; i < parts.length; i++) {
			if (lay.role[i] == Role.NONE || lay.role[i] == Role.ABDOMEN) continue;
			Mesh.Part p = parts[i];
			double[] r = lay.role[i] == Role.CHELICERA ? mul(rz(lay.side[i] * chel * .45), rx(-chel * .9)) : lay.role[i] == Role.PALP ? rx(-.4 - .3 * Math.sin(t * 6) - .5 * rear) : ID;
			bone(out, i, mul(r0, r), add(apply(r0, p.pivot[0], p.pivot[1] + h, p.pivot[2]), pos[0]), 1);
		}
		double[][] res = new double[3][];
		for (int k = 0; k < SEGMENTS; k++) {
			double s = 1 - .35 * (k / 13.0) * (k / 13.0), hh = h * (1 + .05 * Math.sin(phase * 2 - k * .9));
			double[] p = pos[k + 1], r = rot[k + 1], ri = transpose(r);
			bone(out, lay.seg[k], r, add(p, apply(r, 0, hh, 0)), 1);
			int li = Math.min(3, k / 3);
			double m = (.86 + .10 * Math.sin(k * .5)) * Math.sqrt(s);
			double[] len = scale(mesh.legs[li].len, m);
			if (k >= kind.walking()) continue;
			for (int q = -1; q <= 1; q += 2) {
				double ph = phase - k * .62 + (q > 0 ? Math.PI : 0), spread = 1 - .62 * dead;
				double[] at = {q * .21 * s, hh - .03, 0}, f = {q * (1.18 + .16 * Math.sin(k * 1.3)) * s * spread * wideOf(), 0, .30 * Math.cos(ph) * (1 - dead) + .10 * (4 - k) / 6};
				if (in.inWorld && lod < 2 && dead == 0) { // every one of the 26 feet finds its own ground and stays on it
					f[2] = .10 * (4 - k) / 6;
					double[] base = add(scale(add(p, apply(r, f)), S), pos0), n = apply(r, 0, 1, 0), hip = add(scale(add(p, apply(r, 0, hh, 0)), S), pos0);
					double[] w = creep(g, feet[k][q > 0 ? 1 : 0], phase / (2 * Math.PI) - k * .10 + (q > 0 ? .5 : 0), hip, base, n, apply(r, 0, 0, 1), (len[0] + len[1] + len[2]) * S, going);
					f = apply(ri, sub(scale(sub(w, pos0), 1 / S), p));
				} else
				f[1] += Math.max(0, Math.sin(ph)) * .20 * (1 - dead) + .25 * dead;
				ik(at, f, len, new double[] {q, 0, 0}, null, null, res, 0, 0, feet[k][q > 0 ? 1 : 0].pole, 1);
				double[] start = at;
				for (int j = 0; j < 3; j++) {
					double[] d = sub(res[j], start);
					bone(out, lay.leg[li][j], mul(r, basis(d)), add(p, apply(r, start)), m);
					start = res[j];
				}
			}
		}
		if (lay.abdomen >= 0) bone(out, lay.abdomen, rot[SEGMENTS], add(pos[SEGMENTS], apply(rot[SEGMENTS], 0, h, -SPACING * .7)), 1);
		return out;
	}

	String debug() { StringBuilder b = new StringBuilder(String.format("up %.2f %.2f %.2f pitch %.2f org %.2f lift %.2f |", up[0], up[1], up[2], pitch, origin[1], lift)); for (int i = 0; i < legs; i++) b.append(String.format(" %.2f,%.2f%s", foot[i][0][2] - origin[2], foot[i][0][1] - origin[1], from[i][0] != null ? "^" : normal[i][0] == null ? "!" : "")); for (int n = 0; n < 16; n++) b.append(String.format(" %.1f", lay[n] - lastY)); return b.toString(); }

	/** For tests: worst distance between a planted foot and the nearest surface, blocks. */
	double[] audit(Ground g) {
		double worst = 0, sum = 0; int n = 0, lost = 0;
		for (int i = 0; i < legs; i++) for (int s = 0; s < 2; s++) {
			if (mesh.legs[i].arm || from[i][s] != null) continue;
			if (normal[i][s] == null) { lost++; continue; }
			double[] h = g.ray(mad(foot[i][s], normal[i][s], .3), mad(foot[i][s], normal[i][s], -.3));
			if (h == null) { lost++; continue; }
			double e = len(sub(foot[i][s], new double[] {h[0], h[1], h[2]}));
			worst = Math.max(worst, e); sum += e; n++;
		}
		return new double[] {worst, n == 0 ? 0 : sum / n, lost, n};
	}
}
