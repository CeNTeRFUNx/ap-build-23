package dev.center.arachnophobia.client;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/** Rigid-part mesh with three levels of detail, exported by tools/togame.py. */
public final class Mesh {
	public static final class Leg {
		public double[] attach = new double[3], len = new double[3];
		public double angle, reach;
		public boolean arm;
	}

	public static final class Part {
		public String name;
		public double[] pivot = new double[3], frame, dir = new double[3];
		public float open, glow;
		public float[] pos, uv;
		public byte[] nrm, shade;
		public int[] quads;
		/** Middle and half size of the part without its hairs. */
		private double[] box; public double[] box() {
			if (box == null) { int n = pos.length / 3; box = new double[6]; if (n > 0) for (int a = 0; a < 3; a++) { float[] v = new float[n]; for (int i = 0; i < n; i++) v[i] = pos[i * 3 + a]; java.util.Arrays.sort(v); double lo = v[n * 3 / 100], hi = v[n - 1 - n * 3 / 100]; box[a] = (lo + hi) / 2; box[a + 3] = (hi - lo) / 2; } }
			return box;
		}
		/** Quads painted with pure light. */
		public int[] lit;
	}

	public double height, scale, cephZ, abdomenY;
	public Leg[] legs;
	public double[] armRest = new double[3], armDir = new double[3];
	public Part[][] lods;
	public final Map<String, Integer> index = new HashMap<>();

	private static double[] vec(DataInputStream in, int n) throws IOException {
		double[] v = new double[n];
		for (int i = 0; i < n; i++) v[i] = in.readFloat();
		return v;
	}

	public static Mesh read(InputStream raw) throws IOException {
		try (DataInputStream in = new DataInputStream(new BufferedInputStream(raw, 1 << 16))) {
			if (in.readInt() != 0x414D5348) throw new IOException("Not an AMSH mesh");
			Mesh m = new Mesh();
			m.height = in.readFloat(); m.scale = in.readFloat(); m.cephZ = in.readFloat(); m.abdomenY = in.readFloat();
			m.legs = new Leg[in.readInt()];
			for (int i = 0; i < m.legs.length; i++) {
				Leg l = m.legs[i] = new Leg();
				l.attach = vec(in, 3); l.len = vec(in, 3); l.angle = in.readFloat(); l.reach = in.readFloat(); l.arm = in.readInt() != 0;
			}
			m.armRest = vec(in, 3); m.armDir = vec(in, 3);
			int levels = in.readInt(); m.lods = new Part[levels + 1][];
			for (int l = 0; l < levels; l++) {
				m.lods[l] = new Part[in.readInt()];
				for (int i = 0; i < m.lods[l].length; i++) m.lods[l][i] = part(in);
			}
			m.lods[levels] = new Part[m.lods[levels - 1].length]; for (int i = 0; i < m.lods[levels].length; i++) m.lods[levels][i] = plain(m.lods[levels - 1][i]); // for crowds and the horizon
			return m;
		}
	}

	/** The same part from far away: corners that fall into one cell become one. */
	private static Part plain(Part a) {
		int n = a.pos.length / 3; if (a.quads.length / 4 < 14) return a;
		float[] lo = {9e9f, 9e9f, 9e9f}, hi = {-9e9f, -9e9f, -9e9f}; for (int i = 0; i < a.pos.length; i++) { lo[i % 3] = Math.min(lo[i % 3], a.pos[i]); hi[i % 3] = Math.max(hi[i % 3], a.pos[i]); }
		float big = Math.max(hi[0] - lo[0], Math.max(hi[1] - lo[1], hi[2] - lo[2])); float[] cell = new float[3]; for (int k = 0; k < 3; k++) cell[k] = Math.max(1e-6f, (hi[k] - lo[k]) / Math.max(2, Math.round(4 * (hi[k] - lo[k]) / Math.max(1e-6f, big))));
		Map<Integer, Integer> cells = new HashMap<>(); int[] to = new int[n]; java.util.List<Integer> first = new java.util.ArrayList<>(); float[] sum = new float[a.pos.length]; int[] count = new int[n], normal = new int[a.pos.length], shade = new int[n];
		for (int i = 0; i < n; i++) {
			int key = 0; for (int k = 0; k < 3; k++) key = key * 32 + Math.round((a.pos[i * 3 + k] - lo[k]) / cell[k]); final int me = i; int c = cells.computeIfAbsent(key, q -> { first.add(me); return first.size() - 1; });
			to[i] = c; count[c]++; shade[c] += a.shade[i] & 255; for (int k = 0; k < 3; k++) { sum[c * 3 + k] += a.pos[i * 3 + k]; normal[c * 3 + k] += a.nrm[i * 3 + k]; }
		}
		int m = first.size(); Part p = new Part(); p.name = a.name; p.pivot = a.pivot; p.frame = a.frame; p.dir = a.dir; p.open = a.open; p.glow = a.glow; p.pos = new float[m * 3]; p.nrm = new byte[m * 3]; p.uv = new float[m * 2]; p.shade = new byte[m];
		for (int c = 0; c < m; c++) {
			double l = Math.sqrt((double) normal[c * 3] * normal[c * 3] + (double) normal[c * 3 + 1] * normal[c * 3 + 1] + (double) normal[c * 3 + 2] * normal[c * 3 + 2]); int f = first.get(c);
			for (int k = 0; k < 3; k++) { p.pos[c * 3 + k] = sum[c * 3 + k] / count[c]; p.nrm[c * 3 + k] = l < 1 ? a.nrm[f * 3 + k] : (byte) (normal[c * 3 + k] / l * 127); }
			p.uv[c * 2] = a.uv[f * 2]; p.uv[c * 2 + 1] = a.uv[f * 2 + 1]; p.shade[c] = (byte) (shade[c] / count[c]);
		}
		java.util.Set<String> seen = new java.util.HashSet<>(); int[] out = new int[a.quads.length], lit = new int[a.quads.length]; int o = 0, q = 0;
		for (int f = 0; f + 3 < a.quads.length; f += 4) {
			int[] v = {to[a.quads[f]], to[a.quads[f + 1]], to[a.quads[f + 2]], to[a.quads[f + 3]]}, s = v.clone(); java.util.Arrays.sort(s); int kinds = 1; for (int k = 1; k < 4; k++) if (s[k] != s[k - 1]) kinds++;
			if (kinds < 3 || !seen.add(java.util.Arrays.toString(s))) continue; boolean all = true; for (int k = 0; k < 4; k++) all &= p.uv[v[k] * 2] >= .75f && p.uv[v[k] * 2 + 1] >= .875f; for (int k = 0; k < 4; k++) { out[o++] = v[k]; if (all) lit[q++] = v[k]; }
		}
		if (o == 0) return a; p.quads = java.util.Arrays.copyOf(out, o); p.lit = java.util.Arrays.copyOf(lit, q); return p;
	}

	private static Part part(DataInputStream in) throws IOException {
		Part p = new Part();
		p.name = new String(in.readNBytes(in.readInt()), StandardCharsets.UTF_8);
		p.pivot = vec(in, 3);
		if (in.readInt() != 0) p.frame = vec(in, 9);
		p.dir = vec(in, 3); p.open = in.readFloat(); p.glow = in.readFloat();
		int n = in.readInt();
		p.pos = new float[n * 3]; ByteBuffer.wrap(in.readNBytes(n * 12)).asFloatBuffer().get(p.pos);
		p.nrm = in.readNBytes(n * 3);
		p.uv = new float[n * 2]; ByteBuffer.wrap(in.readNBytes(n * 8)).asFloatBuffer().get(p.uv);
		p.shade = in.readNBytes(n);
		p.quads = new int[in.readInt() * 4]; ByteBuffer.wrap(in.readNBytes(p.quads.length * 4)).asIntBuffer().get(p.quads);
		int n2 = 0; int[] lit = new int[p.quads.length];
		for (int f = 0; f + 3 < p.quads.length; f += 4) { boolean all = true; for (int k = 0; k < 4; k++) { int i = p.quads[f + k] * 2; all &= p.uv[i] >= .75f && p.uv[i + 1] >= .875f; } if (all) for (int k = 0; k < 4; k++) lit[n2++] = p.quads[f + k]; }
		p.lit = java.util.Arrays.copyOf(lit, n2);
		return p;
	}
}
