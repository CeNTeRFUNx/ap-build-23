package dev.center.arachnophobia.client;

import java.util.Locale;

import dev.center.arachnophobia.Arachnophobia;
import dev.center.arachnophobia.Critter;
import dev.center.arachnophobia.world.Depths;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

/** 3.0: looks at real land, made as the player gets it, and answers whether it is what it should be. */
final class Worlds {
	private Worlds() { }
	static final String[] ALL = {"under", "abyss", "heights", "realms", "seas", "voids"};
	private static int good, bad;
	private static void say(boolean ok, String what) { if (ok) good++; else bad++; System.out.println("[Proof] " + (ok ? "PASS " : "FAIL ") + what); }

	static void run(ClientGameTestContext c, TestServerContext t, String scene) {
		good = bad = 0; c.runOnClient(q -> { q.options.hudHidden = true; q.options.getGamma().setValue(1.0); q.options.getViewDistance().setValue(10); });
		for (String s : new String[] {"gamerule doDaylightCycle false", "gamerule doWeatherCycle false", "gamerule sendCommandFeedback false", "difficulty hard", "time set 5000", "gamemode spectator @a", "effect give @a night_vision infinite 0 true"}) t.runCommand(s);
		switch (scene) { case "under" -> under(c, t); case "abyss" -> abyss(c, t); default -> { } }
		System.out.println("[Proof] TOTAL " + scene + " good " + good + " bad " + bad);
	}
	static void look(ClientGameTestContext c, TestServerContext t, double x, double y, double z, double ax, double ay, double az, String name) {
		t.runCommand(String.format(Locale.ROOT, "tp @a %.2f %.2f %.2f facing %.2f %.2f %.2f", x, y - 1.6, z, ax, ay, az)); c.waitTicks(30); for (int i = 0; i < 60 && !c.computeOnClient(q -> q.worldRenderer.isTerrainRenderComplete()); i++) c.waitTicks(4); c.takeScreenshot(name);
	}
	/** The roomiest open place between two heights, and where one sees farthest from it. */
	static double[] hollow(ServerWorld w, int x0, int z0, int lo, int hi, int reach) {
		double[] best = null; double room = 0; for (int a = -reach; a <= reach; a += 6) for (int b = -reach; b <= reach; b += 6) for (int y = lo; y <= hi; y += 4) {
			BlockPos p = new BlockPos(x0 + a, y, z0 + b); if (!w.getBlockState(p).isAir() || !w.getBlockState(p.up()).isAir()) continue; double sum = 0, far = 0; Vec3d to = null;
			for (int k = 0; k < 12; k++) { Vec3d d = Vec3d.fromPolar(8, k * 30); int n = 0; while (n < 46 && w.getBlockState(BlockPos.ofFloored(p.toCenterPos().add(d.multiply(n + 1)))).isAir()) n++; sum += n; if (n > far) { far = n; to = d; } }
			if (sum > room) { room = sum; best = new double[] {p.getX() + .5, y + 1.2, p.getZ() + .5, p.getX() + .5 + to.x * 20, y + 1.2 + to.y * 20, p.getZ() + .5 + to.z * 20, sum / 12}; } } return best;
	}
	private static void spend(String what) { long n = Depths.CHUNKS.getAndSet(0), ns = Depths.NANOS.getAndSet(0); say(n > 50 && ns / Math.max(1, n) < 40_000_000L, what + ": " + n + " chunks filled, " + String.format(Locale.ROOT, "%.1f", ns / 1e6 / Math.max(1, n)) + " ms each"); }

	private static void under(ClientGameTestContext c, TestServerContext t) {
		c.waitTicks(100); int[] at = t.computeOnServer(s -> { var p = s.getPlayerManager().getPlayerList().get(0); return new int[] {p.getBlockX(), p.getBlockZ()}; });
		say(t.computeOnServer(s -> s.getOverworld().getBottomY() == -256 && s.getOverworld().getTopYInclusive() == 511), "the overworld is -256 to 511"); spend("under the overworld");
		String bed = t.computeOnServer(s -> { var w = s.getOverworld(); int old = 0, now = 0, bare = 0; for (int i = 0; i < 64; i++) { int x = at[0] + i % 8 * 5, z = at[1] + i / 8 * 5; for (int y = -64; y < -58; y++) if (w.getBlockState(new BlockPos(x, y, z)).isOf(net.minecraft.block.Blocks.BEDROCK)) old++; if (w.getBlockState(new BlockPos(x, -256, z)).isOf(net.minecraft.block.Blocks.BEDROCK)) now++; if (w.getBlockState(new BlockPos(x, -255, z)).isAir()) bare++; } return old + " " + now + " " + bare; }); say(bed.equals("0 64 0"), "bedrock old/new/holes: " + bed);
		int[][] belts = {{-104, -76}, {-158, -118}, {-206, -170}, {-238, -222}}; String[] n = {"slate", "crystal", "ember", "core"}, biome = {"slate_deep", "crystal_deep", "ember_deep", "earth_core"};
		for (int i = 0; i < 4; i++) { int k = i; double[] v = t.computeOnServer(s -> hollow(s.getOverworld(), at[0], at[1], belts[k][0], belts[k][1], 72)); String b = v == null ? "none" : t.computeOnServer(s -> s.getOverworld().getBiome(BlockPos.ofFloored(v[0], (belts[k][0] + belts[k][1]) / 2., v[2])).getIdAsString()); say(v != null && v[6] > 9 && b.endsWith(biome[i]), n[i] + " cave room " + (v == null ? 0 : (int) v[6]) + " biome " + b); if (v != null) { look(c, t, v[0], v[1], v[2], v[3], v[4], v[5], "under_" + n[i]); double[] u = v; look(c, t, u[0], u[1], u[2], 2 * u[0] - u[3], u[4], 2 * u[2] - u[5], "under_" + n[i] + "_2"); } }
		BlockPos h = t.computeOnServer(s -> { BlockPos q = Depths.heart(s.getOverworld().getSeed(), new BlockPos(at[0], 0, at[1])); for (int i = -2; i <= 2; i++) for (int j = -2; j <= 2; j++) s.getOverworld().getChunk((q.getX() >> 4) + i, (q.getZ() >> 4) + j); return q; }); look(c, t, h.getX() + 22, h.getY() + 7, h.getZ() + 14, h.getX(), h.getY(), h.getZ(), "under_heart"); look(c, t, h.getX() + 8, h.getY(), h.getZ(), h.getX(), h.getY(), h.getZ(), "under_heart_in");
		BlockPos way = t.computeOnServer(s -> { BlockPos q = Depths.way(s.getOverworld().getSeed(), new BlockPos(at[0], 0, at[1]), false); s.getOverworld().getChunk(q); return q; }); say(t.computeOnServer(s -> { int air = 0; for (int y = -110; y < -62; y++) if (s.getOverworld().getBlockState(new BlockPos(way.getX(), y, way.getZ())).getCollisionShape(s.getOverworld(), way).isEmpty()) air++; return air; }) > 44, "the shaft at " + way.toShortString() + " is open"); look(c, t, way.getX() + .5, -50, way.getZ() + .5, way.getX() + 1.5, -80, way.getZ() + .5, "under_shaft");
		t.runCommand("gamemode survival @a"); t.runCommand("effect give @a resistance infinite 4 true"); String life = t.computeOnServer(s -> { var w = s.getOverworld(); double[] v = hollow(w, at[0], at[1], -158, -118, 40); var p = s.getPlayerManager().getPlayerList().get(0); BlockPos b = BlockPos.ofFloored(v[0], v[1], v[2]); while (w.getBlockState(b.down()).isAir()) b = b.down(); p.requestTeleport(v[0], b.getY(), v[2]); return ""; }); c.waitTicks(500);
		String who = t.computeOnServer(s -> { var p = s.getPlayerManager().getPlayerList().get(0); var set = new java.util.TreeMap<String, Integer>(); for (MobEntity m : s.getOverworld().getEntitiesByClass(MobEntity.class, p.getBoundingBox().expand(100, 50, 100), e -> true)) set.merge(net.minecraft.entity.EntityType.getId(m.getType()).getPath(), 1, Integer::sum); return set.toString(); }); say(who.length() > 4, "who lives in the crystal belt: " + who);
	}
	private static void abyss(ClientGameTestContext c, TestServerContext t) {
		t.runCommand("execute in minecraft:the_nether run tp @a 8 70 8"); c.waitTicks(160); spend("under the Nether"); int[] land = new int[3]; String[] n = {"flesh", "bone", "fire"}; boolean[] seen = new boolean[3];
		for (int i = 0; i < 24 && !(seen[0] && seen[1] && seen[2]); i++) { int x = 8 + (i % 5) * 130, z = 8 + i / 5 * 130; String b = t.computeOnServer(s -> { var w = s.getWorld(World.NETHER); w.getChunk(x >> 4, z >> 4); return w.getBiome(new BlockPos(x, -70, z)).getIdAsString(); }); int k = b.endsWith("flesh") ? 0 : b.endsWith("bone") ? 1 : b.endsWith("fire") ? 2 : -1; if (k < 0 || seen[k]) continue; seen[k] = true;
			double[] v = t.computeOnServer(s -> { var w = s.getWorld(World.NETHER); for (int a = -4; a <= 4; a++) for (int e = -4; e <= 4; e++) w.getChunk((x >> 4) + a, (z >> 4) + e); return hollow(w, x, z, -92, -48, 48); }); say(v != null && v[6] > 14, n[k] + " room " + (v == null ? 0 : (int) v[6])); if (v == null) continue; c.waitTicks(5); t.runCommand(String.format(Locale.ROOT, "execute in minecraft:the_nether run tp @a %.1f %.1f %.1f", v[0], v[1], v[2])); look(c, t, v[0], v[1], v[2], v[3], v[4], v[5], "abyss_" + n[k]); look(c, t, v[0], v[1], v[2], 2 * v[0] - v[3], v[4] - 4, 2 * v[2] - v[5], "abyss_" + n[k] + "_2"); }
		say(seen[0] && seen[1] && seen[2], "three lands of the Abyss");
		t.runCommand("gamemode survival @a"); t.runCommand("effect give @a resistance infinite 4 true"); t.runCommand("effect give @a fire_resistance infinite 0 true"); c.waitTicks(400); String who = t.computeOnServer(s -> { var p = s.getPlayerManager().getPlayerList().get(0); var set = new java.util.TreeMap<String, Integer>(); for (MobEntity m : p.getServerWorld().getEntitiesByClass(MobEntity.class, p.getBoundingBox().expand(110, 50, 110), e -> true)) set.merge(net.minecraft.entity.EntityType.getId(m.getType()).getPath(), 1, Integer::sum); return set.toString(); }); say(who.length() > 4, "who lives in the Abyss: " + who);
		// the whale of the lava seas, where the lava is wide
		t.runCommand("gamemode spectator @a"); String whale = t.computeOnServer(s -> { var w = s.getWorld(World.NETHER); for (int r = 0; r < 40; r++) for (int a = 0; a < 8; a++) { int x = (int) (Math.cos(a * .785) * r * 24), z = (int) (Math.sin(a * .785) * r * 24); w.getChunk(x >> 4, z >> 4); int wide = 0; for (int i = -24; i <= 24; i += 8) for (int j = -24; j <= 24; j += 8) { w.getChunk((x + i) >> 4, (z + j) >> 4); if (w.getFluidState(new BlockPos(x + i, 30, z + j)).isStill() && w.getBlockState(new BlockPos(x + i, 34, z + j)).isAir() && w.getFluidState(new BlockPos(x + i, 26, z + j)).isStill()) wide++; } if (wide < 46) continue; Critter k = Arachnophobia.CRITTERS.get(Critter.Species.LAVA_WHALE).create(w, net.minecraft.entity.SpawnReason.COMMAND); k.refreshPositionAndAngles(x, 27, z, 40, 0); k.setPersistent(); w.spawnEntity(k); s.getPlayerManager().getPlayerList().get(0).requestTeleport(x + 18, 39, z + 12); return x + " " + z; } return ""; });
		say(!whale.isEmpty(), "a lava sea at " + whale); if (whale.isEmpty()) return; int X = Integer.parseInt(whale.split(" ")[0]), Z = Integer.parseInt(whale.split(" ")[1]); double high = -99, way = 0; Vec3d last = null;
		for (int i = 0; i < 60; i++) { c.waitTicks(8); double[] q = t.computeOnServer(s -> { for (Entity e : s.getWorld(World.NETHER).iterateEntities()) if (e instanceof Critter k && k.species == Critter.Species.LAVA_WHALE) return new double[] {k.getX(), k.getY(), k.getZ(), k.getHealth()}; return null; }); if (q == null) break; Vec3d now = new Vec3d(q[0], q[1], q[2]); if (last != null) way += now.distanceTo(last); last = now; if (q[1] > 31.5 && high < 31.5) { look0(t, now); c.waitTicks(1); c.takeScreenshot("abyss_whale_leap"); } high = Math.max(high, q[1]); } say(way > 20 && high > 31.5 && last != null, String.format(Locale.ROOT, "the whale swam %.0f blocks, leapt to %.1f", way, high)); if (last != null) { look0(t, last); c.waitTicks(3); c.takeScreenshot("abyss_whale"); }
	}
	private static void look0(TestServerContext t, Vec3d at) { t.runCommand(String.format(Locale.ROOT, "tp @a %.2f %.2f %.2f facing %.2f %.2f %.2f", at.x + 13, 40., at.z + 9, at.x, at.y, at.z)); }
}
