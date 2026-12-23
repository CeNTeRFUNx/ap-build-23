package dev.center.arachnophobia.client;

/** Tiny row-major 3x3 / vec3 helpers, kept free of Minecraft types so the solver can be tested alone. */
final class M3 {
	private M3() { }
	static final double[] ID = {1, 0, 0, 0, 1, 0, 0, 0, 1};

	static double[] mul(double[] a, double[] b) {
		double[] o = new double[9];
		for (int r = 0; r < 3; r++) for (int c = 0; c < 3; c++) o[r * 3 + c] = a[r * 3] * b[c] + a[r * 3 + 1] * b[3 + c] + a[r * 3 + 2] * b[6 + c];
		return o;
	}
	static double[] transpose(double[] a) { return new double[] {a[0], a[3], a[6], a[1], a[4], a[7], a[2], a[5], a[8]}; }
	static double[] apply(double[] m, double... v) {
		return new double[] {m[0] * v[0] + m[1] * v[1] + m[2] * v[2], m[3] * v[0] + m[4] * v[1] + m[5] * v[2], m[6] * v[0] + m[7] * v[1] + m[8] * v[2]};
	}
	static double[] rx(double a) { double c = Math.cos(a), s = Math.sin(a); return new double[] {1, 0, 0, 0, c, -s, 0, s, c}; }
	static double[] ry(double a) { double c = Math.cos(a), s = Math.sin(a); return new double[] {c, 0, s, 0, 1, 0, -s, 0, c}; }
	static double[] rz(double a) { double c = Math.cos(a), s = Math.sin(a); return new double[] {c, -s, 0, s, c, 0, 0, 0, 1}; }
	static double[] axis(double[] k, double t) {
		k = unit(k);
		double c = Math.cos(t), s = Math.sin(t), v = 1 - c, x = k[0], y = k[1], z = k[2];
		return new double[] {c + x * x * v, x * y * v - z * s, x * z * v + y * s, y * x * v + z * s, c + y * y * v, y * z * v - x * s, z * x * v - y * s, z * y * v + x * s, c + z * z * v};
	}
	static double[] add(double[] a, double[] b) { return new double[] {a[0] + b[0], a[1] + b[1], a[2] + b[2]}; }
	static double[] sub(double[] a, double[] b) { return new double[] {a[0] - b[0], a[1] - b[1], a[2] - b[2]}; }
	static double[] scale(double[] a, double k) { return new double[] {a[0] * k, a[1] * k, a[2] * k}; }
	static double[] mad(double[] a, double[] b, double k) { return new double[] {a[0] + b[0] * k, a[1] + b[1] * k, a[2] + b[2] * k}; }
	static double[] lerp(double[] a, double[] b, double t) { return new double[] {a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t}; }
	static double dot(double[] a, double[] b) { return a[0] * b[0] + a[1] * b[1] + a[2] * b[2]; }
	static double[] cross(double[] a, double[] b) { return new double[] {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]}; }
	static double len(double[] a) { return Math.sqrt(dot(a, a)); }
	static double[] unit(double[] a) { return scale(a, 1 / (len(a) + 1e-12)); }
	/** Columns: x = up x d, y = d x x, z = d. */
	static double[] basis(double[] d) {
		d = unit(d);
		double[] x = {d[2], 0, -d[0]};
		x = len(x) < 1e-4 ? new double[] {1, 0, 0} : unit(x);
		double[] y = cross(d, x);
		return new double[] {x[0], y[0], d[0], x[1], y[1], d[1], x[2], y[2], d[2]};
	}
	static double clamp(double v, double a, double b) { return v < a ? a : Math.min(v, b); }
	static double smooth(double x) { x = clamp(x, 0, 1); return x * x * (3 - 2 * x); }
}
