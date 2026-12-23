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
			m.lods = new Part[in.readInt()][];
			for (int l = 0; l < m.lods.length; l++) {
				m.lods[l] = new Part[in.readInt()];
				for (int i = 0; i < m.lods[l].length; i++) m.lods[l][i] = part(in);
			}
			return m;
		}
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
