package dev.center.arachnophobia;

import static dev.center.arachnophobia.Kind.Habitat.*;
import static dev.center.arachnophobia.Kind.Skill.*;
import static dev.center.arachnophobia.Kind.Tier.*;

/** Every creature of the mod: stats live here, geometry lives in assets/.../mesh. */
public enum Kind {
	SPIDERLING(COMMON, GROUND, 4, 1, .34, .45f, .3f, 16), STALKER(COMMON, GROUND, 28, 6, .36, 1.5f, .7f, 40), WIDOW(COMMON, GROUND, 18, 4, .30, .9f, .7f, 24),
	TARANTULA(COMMON, GROUND, 44, 7, .25, 1.7f, 1.0f, 24), JUMPER(COMMON, GROUND, 16, 4, .34, .8f, .5f, 28), WEAVER(COMMON, GROUND, 22, 5, .28, 1.2f, .9f, 28, WEB),
	ALBINO(COMMON, GROUND, 26, 6, .36, 1.1f, .7f, 32), NIGHTMARE(COMMON, GROUND, 60, 9, .36, 1.6f, 2.0f, 48),
	BELLYMAW(COMMON, GROUND, 60, 9, .27, 1.7f, 1.6f, 28), SPINE(COMMON, GROUND, 46, 7, .37, 1.2f, .9f, 36), PUSTULE(COMMON, GROUND, 24, 3, .27, 1.4f, 1.2f, 28),
	DUSKWING(COMMON, AIR, 20, 5, .30, 1.0f, .8f, 32), DIVER(COMMON, WATER, 30, 6, .30, 1.4f, .8f, 28), STINGER(COMMON, GROUND, 40, 7, .30, 1.5f, 1.1f, 28, VENOM),
	BULWARK(COMMON, GROUND, 90, 9, .20, 2.2f, 1.5f, 20), LANTERN(COMMON, GROUND, 34, 7, .28, 1.4f, 1.5f, 24, ROAR), HARVESTER(COMMON, GROUND, 36, 6, .32, 1.6f, 3.6f, 32),
	CRYSTAL(COMMON, GROUND, 38, 7, .30, 1.4f, 1.1f, 28), EMBER(COMMON, GROUND, 40, 7, .29, 1.6f, 1.2f, 28, FIRE),
	ANT(COMMON, GROUND, 16, 4, .33, .8f, .7f, 28), CENTIPEDE(COMMON, GROUND, 36, 6, .38, 1.2f, .8f, 32), MANTIS(COMMON, GROUND, 44, 10, .31, 1.5f, 2.4f, 32, LEAP), BEETLE(COMMON, GROUND, 70, 8, .22, 1.9f, 1.4f, 20, CHARGE), HORNET(COMMON, AIR, 18, 5, .34, .9f, .8f, 36),
	EMPEROR(MINI, GROUND, 230, 11, .28, 3.4f, 2.0f, 40, VENOM, SLAM, CHARGE),
	COLOSSUS(MINI, GROUND, 230, 11, .26, 4.0f, 4.6f, 40, SLAM, CHARGE), REAPER(MINI, GROUND, 250, 12, .33, 1.8f, 1.9f, 40, LEAP, CHARGE),
	THOUSAND(MINI, GROUND, 260, 11, .38, 1.8f, 1.7f, 48, ROAR, BLINK), HIVE(MINI, GROUND, 220, 9, .22, 3.4f, 4.0f, 40, BROOD, VENOM), SKULLBACK(MINI, GROUND, 250, 10, .30, 2.4f, 2.0f, 40, CHARGE, ROAR),
	BROODMOTHER(BOSS, GROUND, 340, 11, .28, 3.2f, 3.4f, 56, BROOD, WEB, LEAP, SLAM), TWIN(BOSS, GROUND, 360, 11, .29, 4.0f, 3.6f, 56, VENOM, WEB, CHARGE, SLAM),
	ABYSS(BOSS, GROUND, 320, 11, .30, 2.4f, 6.5f, 64, WEB, BLINK, ROAR, PULL), BONEKING(BOSS, GROUND, 420, 13, .27, 3.2f, 4.0f, 56, SLAM, RAIN, CHARGE, ROAR),
	LEVIATHAN(COLOSSAL, WATER, 800, 17, .34, 7.0f, 5.5f, 96, CHARGE, PULL, ROAR, BROOD), SLEEPER(COLOSSAL, GROUND, 900, 18, .24, 6.0f, 6.0f, 80, SLAM, RAIN, LEAP, ROAR, BROOD),
	VOIDMOTHER(COLOSSAL, GROUND, 1300, 22, .30, 5.0f, 11.0f, 128, RAIN, SLAM, WEB, BLINK),
	// ---- 1.0, after photographs
	SHELLSPIDER(COMMON, GROUND, 40, 4, .20, 1.2f, .9f, 14), WASPSPIDER(COMMON, GROUND, 24, 5, .28, 1.3f, .9f, 24, WEB), GOLDORB(COMMON, GROUND, 26, 5, .29, 1.5f, 1.0f, 26, WEB), LYNX(COMMON, GROUND, 18, 5, .36, 1.0f, .8f, 30, LEAP), FLOWERCRAB(COMMON, GROUND, 20, 6, .24, 1.0f, .6f, 10, VENOM),
	REDRUMP(COMMON, GROUND, 48, 7, .26, 1.8f, 1.0f, 24), PONDSPIDER(COMMON, GROUND, 28, 6, .33, 1.4f, .7f, 28), WOLFSPIDER(COMMON, GROUND, 30, 6, .37, 1.3f, .8f, 36, LEAP), PEACOCK(COMMON, GROUND, 12, 3, .34, .7f, .5f, 16),
	SERPENT(COMMON, GROUND, 46, 8, .36, 1.2f, .8f, 32, VENOM), VIPER(COMMON, GROUND, 22, 6, .30, .8f, .5f, 14, VENOM), COBRA(COMMON, GROUND, 30, 7, .30, .9f, .7f, 20, VENOM), MILLIPEDE(COMMON, GROUND, 34, 2, .20, 1.0f, .6f, 10), TIGERPEDE(COMMON, GROUND, 44, 8, .39, 1.3f, .8f, 34), HOUSEPEDE(COMMON, GROUND, 26, 5, .44, 1.2f, .9f, 28),
	WORKER(COMMON, GROUND, 10, 2, .31, .6f, .5f, 18), FIREANT(COMMON, GROUND, 16, 5, .34, .7f, .6f, 28), ORCHIDMANTIS(COMMON, GROUND, 30, 8, .30, 1.1f, 1.8f, 20, LEAP), GHOSTMANTIS(COMMON, GROUND, 38, 10, .32, 1.2f, 2.0f, 30, LEAP),
	LADYBIRD(COMMON, GROUND, 14, 1, .22, .7f, .5f, 12), SCARAB(COMMON, GROUND, 36, 5, .24, 1.0f, .8f, 18, CHARGE), STAGBEETLE(COMMON, GROUND, 60, 9, .23, 1.4f, 1.0f, 18, CHARGE), BUMBLEBEE(COMMON, AIR, 14, 3, .28, .8f, .8f, 18), HONEYGUARD(COMMON, AIR, 24, 6, .34, .9f, .8f, 32, VENOM),
	ANTQUEEN(BOSS, GROUND, 460, 12, .26, 3.6f, 3.0f, 56, BROOD, CHARGE, SLAM, VENOM), MANTISDRAGON(BOSS, GROUND, 420, 16, .33, 3.0f, 5.4f, 64, LEAP, FIRE, CHARGE, ROAR), SCOLOMOTHER(BOSS, GROUND, 480, 13, .38, 2.8f, 2.0f, 64, CHARGE, VENOM, ROAR, BROOD), SERPENTMOTHER(BOSS, GROUND, 440, 13, .34, 2.6f, 2.0f, 60, VENOM, PULL, WEB, SLAM);

	public enum Tier { COMMON, MINI, BOSS, COLOSSAL }
	public enum Habitat { GROUND, AIR, WATER }
	/** Special attacks; the number is how long the warning pose lasts, ticks. */
	public enum Skill {
		SLAM(18), WEB(12), VENOM(12), FIRE(12), LEAP(14), BROOD(20), ROAR(14), CHARGE(16), RAIN(20), BLINK(12), PULL(16), NOVA(26), RIFT(16), ECLIPSE(30);
		public final int warn;
		Skill(int warn) { this.warn = warn; }
	}

	/** The lifelike spiders went to a mod of their own; whoever asks for one gets this box spider. Null: still an animal of this mod. */
	public Critter.Species heir() {
		return switch (this) {
			case SPIDERLING, JUMPER, PEACOCK, FLOWERCRAB -> Critter.Species.DUST_SPIDER; case STALKER, NIGHTMARE, WOLFSPIDER -> Critter.Species.SHADOW_SPIDER; case WIDOW, REDRUMP, BELLYMAW -> Critter.Species.BLOOD_SPIDER;
			case TARANTULA, LYNX -> Critter.Species.MOSS_SPIDER; case WEAVER, GOLDORB, WASPSPIDER -> Critter.Species.SILK_SPIDER; case ALBINO, SHELLSPIDER -> Critter.Species.BONE_SPIDER; case PUSTULE -> Critter.Species.VENOM_SPIDER;
			case DUSKWING, HARVESTER -> Critter.Species.STORM_SPIDER; case DIVER, PONDSPIDER -> Critter.Species.BUBBLE_SPIDER; case BULWARK -> Critter.Species.TITAN_SPIDER; case LANTERN -> Critter.Species.GHOST_SPIDER; case CRYSTAL -> Critter.Species.AMETHYST_SPIDER; case EMBER -> Critter.Species.NETHER_SPIDER;
			default -> null; };
	}
	/** Lords who were spiders keep their halls and their tricks and wear the coat of a box spider. */
	public Critter.Species coat() {
		return switch (this) {
			case BROODMOTHER -> Critter.Species.TITAN_SPIDER; case TWIN -> Critter.Species.VENOM_SPIDER; case ABYSS -> Critter.Species.SCULK_SPIDER; case BONEKING -> Critter.Species.BONE_SPIDER; case HIVE -> Critter.Species.GILDED_SPIDER; case SKULLBACK -> Critter.Species.GHOST_SPIDER;
			case COLOSSUS -> Critter.Species.MOSS_SPIDER; case REAPER -> Critter.Species.SHADOW_SPIDER; case THOUSAND -> Critter.Species.BLOOD_SPIDER; case LEVIATHAN -> Critter.Species.FROST_SPIDER; case SLEEPER -> Critter.Species.AMETHYST_SPIDER; case VOIDMOTHER -> Critter.Species.ENDER_SPIDER;
			default -> null; };
	}
	/** Everybody who is still here. */
	public static final java.util.List<Kind> HERE = java.util.Arrays.stream(values()).filter(k -> k.heir() == null).toList();

	/** Which throat it has. */
	public String voice() {
		if (tier != Tier.COMMON) return "boss";
		return switch (this) { case STALKER, NIGHTMARE, LANTERN, HARVESTER, PUSTULE, CRYSTAL -> "haunt"; case TARANTULA, BULWARK, BELLYMAW, BEETLE, STINGER, DIVER, EMBER -> "large"; case CENTIPEDE, SPINE, MANTIS, SERPENT, VIPER, COBRA, TIGERPEDE, HOUSEPEDE, ORCHIDMANTIS, GHOSTMANTIS -> "long"; case REDRUMP, STAGBEETLE -> "large"; case DUSKWING, HORNET, BUMBLEBEE, HONEYGUARD -> "wing"; default -> "small"; };
	}
	/** Steps heavy enough to hear every foot come down. */
	public boolean heavy() { return width >= 2.3f && habitat == Habitat.GROUND && !centipede(); }

	/** Leaves you alone until you hurt it or its kin. */
	public boolean calm() { return switch (this) { case ANT, BEETLE, SHELLSPIDER, PEACOCK, VIPER, COBRA, MILLIPEDE, WORKER, LADYBIRD, SCARAB, STAGBEETLE, BUMBLEBEE -> true; default -> false; }; }
	/** Thirteen segments, one pair of legs each. */
	/** Ticks between the first twitch of a blow and the blow: the time to step back. */
	public int windup() { return this == SPIDERLING ? 3 : habitat == Habitat.AIR ? 3 : switch (tier) { case COMMON -> width > 1.6f ? 6 : 5; case MINI -> 7; default -> 8; }; }
	public boolean centipede() { return switch (this) { case SPINE, CENTIPEDE, SERPENT, VIPER, COBRA, MILLIPEDE, TIGERPEDE, HOUSEPEDE, SCOLOMOTHER, SERPENTMOTHER -> true; default -> false; }; }
	/** How many of the thirteen links walk. */
	public int walking() { return switch (this) { case VIPER, COBRA -> 0; case SERPENT, SERPENTMOTHER -> 4; default -> 13; }; }

	public final double health, damage, speed, follow;
	public final float width, height;
	public final Tier tier;
	public final Habitat habitat;
	public final Skill[] skills;
	/** Has a health bar. */
	public final boolean boss;

	Kind(Tier tier, Habitat habitat, double health, double damage, double speed, float width, float height, double follow, Skill... skills) {
		this.tier = tier; this.habitat = habitat; this.health = health; this.damage = damage; this.speed = speed; this.width = width; this.height = height; this.follow = follow; this.skills = skills;
		this.boss = tier != COMMON;
	}

	public String id() { return name().toLowerCase(java.util.Locale.ROOT); }
}
