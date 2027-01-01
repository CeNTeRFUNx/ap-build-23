package dev.center.arachnophobia.world;

import java.util.LinkedHashMap;
import java.util.Map;

/** 2.5: the seats of the giants. Each is a building of its own, large enough for its lord to stand up and swing in. */
final class Court {
	private Court() { }
	static boolean is(String s) { return s.startsWith("court_"); }
	/** Places that lie in the open and keep the land they lie on. */
	static boolean land(String s) { return switch (s) { case "court_bone", "court_sand", "court_goblin", "court_ice", "court_flower", "court_snow", "court_stocks" -> true; default -> false; }; }
	static int[] box(String s) { return switch (s) { case "court_knight" -> Castle.BOX; case "court_star" -> StarTower.BOX; case "court_sand" -> SunkenCourt.BOX; case "court_gold" -> FaceTemple.BOX; case "court_bone" -> RibValley.BOX; case "court_forge" -> FireForge.BOX; case "court_hell" -> NineRings.BOX; case "court_goblin" -> GoblinVillage.BOX; case "court_ice" -> IceGorge.BOX; case "court_flower" -> Glasshouse.BOX; case "court_snow" -> Yards.SNOW; case "court_stocks" -> Yards.GAOL; default -> throw new IllegalArgumentException(s); }; }
	static int[] door(String s) { return switch (s) { case "court_knight" -> new int[] {0, 1, 66}; case "court_star" -> new int[] {0, 1, 58}; case "court_sand" -> new int[] {0, 1, 52}; case "court_gold" -> new int[] {0, 1, 92}; case "court_bone" -> new int[] {0, 1, 64}; case "court_forge" -> new int[] {0, 1, 70}; case "court_hell" -> new int[] {0, 1, 68}; case "court_goblin" -> new int[] {0, 1, 50}; case "court_ice" -> new int[] {0, 1, 52}; case "court_flower" -> new int[] {0, 1, 44}; case "court_snow" -> new int[] {0, 1, 24}; case "court_stocks" -> new int[] {0, 1, 30}; default -> new int[] {0, 1, 60}; }; }
	/** A building is asked for chunk by chunk, sometimes by several hands at once: it is raised once and kept for a while. */
	private static final Map<String, Grid> KEPT = new LinkedHashMap<>(8, .75f, true) { @Override protected boolean removeEldestEntry(Map.Entry<String, Grid> e) { return size() > 3; } };
	static Grid of(String shape, long seed) { synchronized (KEPT) { return KEPT.computeIfAbsent(shape + seed, k -> switch (shape) { case "court_knight" -> new Castle(seed); case "court_star" -> new StarTower(seed); case "court_sand" -> new SunkenCourt(seed); case "court_gold" -> new FaceTemple(seed); case "court_bone" -> new RibValley(seed); case "court_forge" -> new FireForge(seed); case "court_hell" -> new NineRings(seed); case "court_goblin" -> new GoblinVillage(seed); case "court_ice" -> new IceGorge(seed); case "court_flower" -> new Glasshouse(seed); case "court_snow" -> new Yards(true, seed); case "court_stocks" -> new Yards(false, seed); default -> throw new IllegalArgumentException(shape); }); } }
}
