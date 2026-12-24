package dev.center.arachnophobia.client;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;

/** What stands behind a wall need not be drawn. A few thin rays against solid blocks, each creature asked only several times a second. */
final class Sight {
	private Sight() { }
	private static final class Seen { boolean out = true; long next; int hint; }
	private static final Int2ObjectOpenHashMap<Seen> KNOWN = new Int2ObjectOpenHashMap<>();
	private static final BlockPos.Mutable AT = new BlockPos.Mutable();
	private static ClientWorld world; static int hidden;

	/** x, y, z: the eye. */
	static boolean of(Entity e, double x, double y, double z) {
		MinecraftClient c = MinecraftClient.getInstance(); ClientWorld w = c.world; if (w == null || Cinema.active() || Atmosphere.shaders() || c.hasOutline(e)) return true; if (w != world || KNOWN.size() > 2000) { KNOWN.clear(); world = w; }
		double dx = e.getX() - x, dy = e.getY() - y, dz = e.getZ() - z; if (dx * dx + dy * dy + dz * dz < 100) return true; long now = w.getTime(); Seen s = KNOWN.get(e.getId()); if (s == null) KNOWN.put(e.getId(), s = new Seen());
		if (now >= s.next || s.next - now > 20) { s.next = now + (s.out ? 8 + (e.getId() & 3) : 2); s.out = look(w, s, e, x, y, z); if (!s.out) hidden++; } return s.out;
	}
	private static boolean look(ClientWorld w, Seen s, Entity e, double x, double y, double z) {
		Box b = e.getBoundingBox(); double g = Math.max(.8, e.getWidth() * .75); b = b.expand(g, .5, g); double cx = (b.minX + b.maxX) / 2, cy = (b.minY + b.maxY) / 2, cz = (b.minZ + b.maxZ) / 2; AT.set(x, y, z); if (w.getBlockState(AT).isOpaqueFullCube()) return true;
		for (int i = 0; i < 9; i++) { int k = (i + s.hint) % 9; // the ray that got through last time goes first
			double tx = k == 8 ? cx : (k & 1) == 0 ? b.minX + .1 : b.maxX - .1, ty = k == 8 ? cy : (k & 2) == 0 ? b.minY + .6 : b.maxY - .1, tz = k == 8 ? cz : (k & 4) == 0 ? b.minZ + .1 : b.maxZ - .1; if (clear(w, x, y, z, tx, ty, tz)) { s.hint = k; return true; } }
		return false;
	}
	private static boolean clear(ClientWorld w, double x, double y, double z, double tx, double ty, double tz) {
		double dx = tx - x, dy = ty - y, dz = tz - z; int bx = MathHelper.floor(x), by = MathHelper.floor(y), bz = MathHelper.floor(z), sx = dx > 0 ? 1 : -1, sy = dy > 0 ? 1 : -1, sz = dz > 0 ? 1 : -1; double ix = Math.abs(1 / dx), iy = Math.abs(1 / dy), iz = Math.abs(1 / dz), mx = (dx > 0 ? bx + 1 - x : x - bx) * ix, my = (dy > 0 ? by + 1 - y : y - by) * iy, mz = (dz > 0 ? bz + 1 - z : z - bz) * iz;
		for (int n = 0; n < 220; n++) { double t; if (mx < my && mx < mz) { t = mx; mx += ix; bx += sx; } else if (my < mz) { t = my; my += iy; by += sy; } else { t = mz; mz += iz; bz += sz; } if (t >= 1) return true; BlockState q = w.getBlockState(AT.set(bx, by, bz)); if (q.isOpaqueFullCube()) return false; }
		return true;
	}
}
