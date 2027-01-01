package dev.center.arachnophobia.world;

import java.util.LinkedHashMap;
import java.util.Map;

/** 2.5: the seats of the giants. Each is a building of its own, large enough for its lord to stand up and swing in. */
final class Court {
	private Court() { }
	static boolean is(String s) { return s.startsWith("court_"); }
	static int[] box(String s) { return switch (s) { case "court_knight" -> Castle.BOX; case "court_star" -> StarTower.BOX; case "court_sand" -> SunTemple.BOX; case "court_gold" -> FaceTemple.BOX; case "court_bone" -> BoneCathedral.BOX; default -> throw new IllegalArgumentException(s); }; }
	static int[] door(String s) { return switch (s) { case "court_knight" -> new int[] {0, 1, 66}; case "court_star" -> new int[] {0, 1, 58}; case "court_sand" -> new int[] {0, 1, 86}; case "court_gold" -> new int[] {0, 1, 62}; case "court_bone" -> new int[] {0, 1, 68}; default -> new int[] {0, 1, 60}; }; }
	/** A building is asked for chunk by chunk, sometimes by several hands at once: it is raised once and kept for a while. */
	private static final Map<String, Grid> KEPT = new LinkedHashMap<>(8, .75f, true) { @Override protected boolean removeEldestEntry(Map.Entry<String, Grid> e) { return size() > 3; } };
	static Grid of(String shape, long seed) { synchronized (KEPT) { return KEPT.computeIfAbsent(shape + seed, k -> switch (shape) { case "court_knight" -> new Castle(seed); case "court_star" -> new StarTower(seed); case "court_sand" -> new SunTemple(seed); case "court_gold" -> new FaceTemple(seed); case "court_bone" -> new BoneCathedral(seed); default -> throw new IllegalArgumentException(shape); }); } }
}
