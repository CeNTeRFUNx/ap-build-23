package dev.center.arachnophobia;

import java.util.EnumMap;
import java.util.Map;

/** Where the legs of every kind stand: degrees from straight ahead, one number a pair. Written by tools from the same numbers the meshes are grown from. */
final class Limbs {
	static final Map<Kind, float[]> SET = new EnumMap<>(Kind.class);
	/** So many of the first pairs are weapons, not feet. */
	static final Map<Kind, Integer> ARMS = new EnumMap<>(Kind.class);
	static {
		SET.put(Kind.SPIDERLING, new float[] {24.0f, 66.0f, 110.0f, 150.0f}); ARMS.put(Kind.SPIDERLING, 0);
		SET.put(Kind.STALKER, new float[] {32.0f, 74.0f, 104.0f, 140.0f}); ARMS.put(Kind.STALKER, 0);
		SET.put(Kind.WIDOW, new float[] {24.0f, 66.0f, 110.0f, 150.0f}); ARMS.put(Kind.WIDOW, 0);
		SET.put(Kind.TARANTULA, new float[] {24.0f, 66.0f, 110.0f, 150.0f}); ARMS.put(Kind.TARANTULA, 0);
		SET.put(Kind.JUMPER, new float[] {24.0f, 66.0f, 110.0f, 150.0f}); ARMS.put(Kind.JUMPER, 0);
		SET.put(Kind.WEAVER, new float[] {24.0f, 66.0f, 110.0f, 150.0f}); ARMS.put(Kind.WEAVER, 0);
		SET.put(Kind.ALBINO, new float[] {24.0f, 66.0f, 110.0f, 150.0f}); ARMS.put(Kind.ALBINO, 0);
		SET.put(Kind.NIGHTMARE, new float[] {24.0f, 66.0f, 110.0f, 150.0f}); ARMS.put(Kind.NIGHTMARE, 0);
		SET.put(Kind.BELLYMAW, new float[] {24.0f, 66.0f, 110.0f, 150.0f}); ARMS.put(Kind.BELLYMAW, 0);
		SET.put(Kind.SPINE, new float[] {24.0f, 66.0f, 110.0f, 150.0f}); ARMS.put(Kind.SPINE, 0);
		SET.put(Kind.PUSTULE, new float[] {24.0f, 66.0f, 110.0f, 150.0f}); ARMS.put(Kind.PUSTULE, 0);
		SET.put(Kind.DUSKWING, new float[] {24.0f, 66.0f, 110.0f, 150.0f}); ARMS.put(Kind.DUSKWING, 0);
		SET.put(Kind.DIVER, new float[] {24.0f, 66.0f, 110.0f, 150.0f}); ARMS.put(Kind.DIVER, 0);
		SET.put(Kind.STINGER, new float[] {38.0f, 72.0f, 106.0f, 142.0f}); ARMS.put(Kind.STINGER, 0);
		SET.put(Kind.BULWARK, new float[] {24.0f, 66.0f, 110.0f, 150.0f}); ARMS.put(Kind.BULWARK, 0);
		SET.put(Kind.LANTERN, new float[] {24.0f, 66.0f, 110.0f, 150.0f}); ARMS.put(Kind.LANTERN, 0);
		SET.put(Kind.HARVESTER, new float[] {28.0f, 68.0f, 108.0f, 148.0f}); ARMS.put(Kind.HARVESTER, 0);
		SET.put(Kind.CRYSTAL, new float[] {24.0f, 66.0f, 110.0f, 150.0f}); ARMS.put(Kind.CRYSTAL, 0);
		SET.put(Kind.EMBER, new float[] {24.0f, 66.0f, 110.0f, 150.0f}); ARMS.put(Kind.EMBER, 0);
		SET.put(Kind.ANT, new float[] {34.0f, 88.0f, 146.0f}); ARMS.put(Kind.ANT, 0);
		SET.put(Kind.CENTIPEDE, new float[] {24.0f, 66.0f, 110.0f, 150.0f}); ARMS.put(Kind.CENTIPEDE, 0);
		SET.put(Kind.MANTIS, new float[] {14.0f, 82.0f, 142.0f}); ARMS.put(Kind.MANTIS, 1);
		SET.put(Kind.BEETLE, new float[] {40.0f, 90.0f, 142.0f}); ARMS.put(Kind.BEETLE, 0);
		SET.put(Kind.HORNET, new float[] {36.0f, 88.0f, 146.0f}); ARMS.put(Kind.HORNET, 0);
		SET.put(Kind.EMPEROR, new float[] {42.0f, 76.0f, 110.0f, 146.0f}); ARMS.put(Kind.EMPEROR, 0);
		SET.put(Kind.COLOSSUS, new float[] {24.0f, 66.0f, 110.0f, 150.0f}); ARMS.put(Kind.COLOSSUS, 0);
		SET.put(Kind.REAPER, new float[] {14.0f, 48.0f, 82.0f, 116.0f, 152.0f}); ARMS.put(Kind.REAPER, 1);
		SET.put(Kind.THOUSAND, new float[] {20.0f, 52.0f, 86.0f, 120.0f, 156.0f}); ARMS.put(Kind.THOUSAND, 0);
		SET.put(Kind.HIVE, new float[] {24.0f, 66.0f, 110.0f, 150.0f}); ARMS.put(Kind.HIVE, 0);
		SET.put(Kind.SKULLBACK, new float[] {24.0f, 66.0f, 110.0f, 150.0f}); ARMS.put(Kind.SKULLBACK, 0);
		SET.put(Kind.BROODMOTHER, new float[] {24.0f, 66.0f, 110.0f, 150.0f}); ARMS.put(Kind.BROODMOTHER, 0);
		SET.put(Kind.TWIN, new float[] {22.0f, 48.0f, 76.0f, 102.0f, 130.0f, 158.0f}); ARMS.put(Kind.TWIN, 0);
		SET.put(Kind.ABYSS, new float[] {20.0f, 54.0f, 90.0f, 124.0f, 158.0f}); ARMS.put(Kind.ABYSS, 0);
		SET.put(Kind.BONEKING, new float[] {14.0f, 46.0f, 82.0f, 118.0f, 154.0f}); ARMS.put(Kind.BONEKING, 1);
		SET.put(Kind.LEVIATHAN, new float[] {26.0f, 56.0f, 88.0f, 120.0f, 150.0f}); ARMS.put(Kind.LEVIATHAN, 0);
		SET.put(Kind.SLEEPER, new float[] {24.0f, 66.0f, 110.0f, 150.0f}); ARMS.put(Kind.SLEEPER, 0);
		SET.put(Kind.VOIDMOTHER, new float[] {36.0f, 70.0f, 108.0f, 146.0f}); ARMS.put(Kind.VOIDMOTHER, 0);
		SET.put(Kind.SHELLSPIDER, new float[] {24.0f, 66.0f, 110.0f, 150.0f}); ARMS.put(Kind.SHELLSPIDER, 0);
		SET.put(Kind.WASPSPIDER, new float[] {24.0f, 66.0f, 110.0f, 150.0f}); ARMS.put(Kind.WASPSPIDER, 0);
		SET.put(Kind.GOLDORB, new float[] {24.0f, 66.0f, 110.0f, 150.0f}); ARMS.put(Kind.GOLDORB, 0);
		SET.put(Kind.LYNX, new float[] {24.0f, 66.0f, 110.0f, 150.0f}); ARMS.put(Kind.LYNX, 0);
		SET.put(Kind.FLOWERCRAB, new float[] {42.0f, 70.0f, 112.0f, 146.0f}); ARMS.put(Kind.FLOWERCRAB, 0);
		SET.put(Kind.REDRUMP, new float[] {24.0f, 66.0f, 110.0f, 150.0f}); ARMS.put(Kind.REDRUMP, 0);
		SET.put(Kind.PONDSPIDER, new float[] {24.0f, 66.0f, 110.0f, 150.0f}); ARMS.put(Kind.PONDSPIDER, 0);
		SET.put(Kind.WOLFSPIDER, new float[] {24.0f, 66.0f, 110.0f, 150.0f}); ARMS.put(Kind.WOLFSPIDER, 0);
		SET.put(Kind.PEACOCK, new float[] {24.0f, 66.0f, 110.0f, 150.0f}); ARMS.put(Kind.PEACOCK, 0);
		SET.put(Kind.SERPENT, new float[] {30.0f, 66.0f, 104.0f, 140.0f}); ARMS.put(Kind.SERPENT, 0);
		SET.put(Kind.VIPER, new float[] {24.0f, 66.0f, 110.0f, 150.0f}); ARMS.put(Kind.VIPER, 0);
		SET.put(Kind.COBRA, new float[] {24.0f, 66.0f, 110.0f, 150.0f}); ARMS.put(Kind.COBRA, 0);
		SET.put(Kind.MILLIPEDE, new float[] {24.0f, 66.0f, 110.0f, 150.0f}); ARMS.put(Kind.MILLIPEDE, 0);
		SET.put(Kind.TIGERPEDE, new float[] {24.0f, 66.0f, 110.0f, 150.0f}); ARMS.put(Kind.TIGERPEDE, 0);
		SET.put(Kind.HOUSEPEDE, new float[] {24.0f, 66.0f, 110.0f, 150.0f}); ARMS.put(Kind.HOUSEPEDE, 0);
		SET.put(Kind.WORKER, new float[] {34.0f, 88.0f, 146.0f}); ARMS.put(Kind.WORKER, 0);
		SET.put(Kind.FIREANT, new float[] {34.0f, 88.0f, 146.0f}); ARMS.put(Kind.FIREANT, 0);
		SET.put(Kind.ORCHIDMANTIS, new float[] {14.0f, 82.0f, 142.0f}); ARMS.put(Kind.ORCHIDMANTIS, 1);
		SET.put(Kind.GHOSTMANTIS, new float[] {14.0f, 82.0f, 142.0f}); ARMS.put(Kind.GHOSTMANTIS, 1);
		SET.put(Kind.LADYBIRD, new float[] {40.0f, 90.0f, 142.0f}); ARMS.put(Kind.LADYBIRD, 0);
		SET.put(Kind.SCARAB, new float[] {40.0f, 90.0f, 142.0f}); ARMS.put(Kind.SCARAB, 0);
		SET.put(Kind.STAGBEETLE, new float[] {40.0f, 90.0f, 142.0f}); ARMS.put(Kind.STAGBEETLE, 0);
		SET.put(Kind.BUMBLEBEE, new float[] {36.0f, 88.0f, 146.0f}); ARMS.put(Kind.BUMBLEBEE, 0);
		SET.put(Kind.HONEYGUARD, new float[] {36.0f, 88.0f, 146.0f}); ARMS.put(Kind.HONEYGUARD, 0);
		SET.put(Kind.ANTQUEEN, new float[] {34.0f, 88.0f, 146.0f}); ARMS.put(Kind.ANTQUEEN, 0);
		SET.put(Kind.MANTISDRAGON, new float[] {14.0f, 82.0f, 142.0f}); ARMS.put(Kind.MANTISDRAGON, 1);
		SET.put(Kind.SCOLOMOTHER, new float[] {24.0f, 66.0f, 110.0f, 150.0f}); ARMS.put(Kind.SCOLOMOTHER, 0);
		SET.put(Kind.SERPENTMOTHER, new float[] {30.0f, 66.0f, 104.0f, 140.0f}); ARMS.put(Kind.SERPENTMOTHER, 0);
	}
	private Limbs() { }
}
