package dev.center.arachnophobia.client;

import dev.center.arachnophobia.Arachnophobia;
import dev.center.arachnophobia.Kind;
import dev.center.arachnophobia.SpiderMob;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Fog;
import net.minecraft.client.render.FogShape;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import org.joml.Vector4f;

/** Fog, drifting ash and what the dark sounds like. Values glide, so crossing a border is never a cut. */
public final class Atmosphere {
	private Atmosphere() { }

	private static float r, g, b, end = 512, power;
	static float sanity = 1, threat;
	/** See Omens.Omen. */
	static int omen;
	private static float shownSanity = 1;
	private static java.util.List<SpiderMob> giants = java.util.List.of();

	private static java.lang.reflect.Method inUse;
	private static Object iris;
	private static boolean pack, asked;
	/** A shader pack lights everything itself, so our own highlights step back. */
	static boolean shaders() {
		if (!asked) { asked = true; try { Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi"); iris = api.getMethod("getInstance").invoke(null); inUse = api.getMethod("isShaderPackInUse"); } catch (ReflectiveOperationException | LinkageError e) { inUse = null; } }
		return pack;
	}

	static void tick(MinecraftClient client) {
		if (inUse != null && client.world != null && client.world.getTime() % 20 == 0) try { pack = (boolean) inUse.invoke(iris); } catch (ReflectiveOperationException e) { inUse = null; }
		ClientPlayerEntity p = client.player;
		if (p == null || client.world == null) { power = 0; giants = java.util.List.of(); return; }
		Identifier biome = client.world.getBiome(p.getBlockPos()).getKey().map(k -> k.getValue()).orElse(null);
		float tr = r, tg = g, tb = b, te = 512, tp = 0;
		if (biome != null && biome.getNamespace().equals(Arachnophobia.ID)) {
			tp = 1;
			switch (biome.getPath()) {
				case "webbed_forest" -> { boolean day = client.world.getSkyAngleRadians(1f) < 1.6f || client.world.getSkyAngleRadians(1f) > 4.7f; tr = day ? .27f : .07f; tg = day ? .27f : .07f; tb = day ? .28f : .09f; te = day ? 64 : 42; }
				case "silk_caves" -> { tr = .10f; tg = .10f; tb = .11f; te = 46; }
				case "ember_nest" -> { tr = .27f; tg = .115f; tb = .07f; te = 88; }
				case "crystal_web" -> { tr = .14f; tg = .095f; tb = .20f; te = 120; }
				case "web_hollows" -> { tr = .11f; tg = .10f; tb = .12f; te = 58; }
				case "bone_fields" -> { tr = .20f; tg = .175f; tb = .145f; te = 84; }
				case "venom_marsh" -> { tr = .095f; tg = .135f; tb = .10f; te = 60; }
				case "smoulder_canopy" -> { tr = .20f; tg = .085f; tb = .06f; te = 118; }
				case "ash_barrens" -> { tr = .30f; tg = .125f; tb = .065f; te = 170; }
				case "rot_thicket" -> { tr = .15f; tg = .11f; tb = .055f; te = 92; }
				case "shard_heath" -> { tr = .19f; tg = .085f; tb = .12f; te = 150; }
				case "blood_garden" -> { tr = .165f; tg = .06f; tb = .085f; te = 72; }
				case "frozen_silk" -> { tr = .19f; tg = .25f; tb = .31f; te = 88; }
				case "amber_combs" -> { tr = .22f; tg = .155f; tb = .06f; te = 78; }
				case "sunken_graves" -> { tr = .085f; tg = .15f; tb = .165f; te = 58; }
				case "moon_steppe" -> { tr = .18f; tg = .20f; tb = .27f; te = 176; }
				case "night_orchard" -> { tr = .095f; tg = .08f; tb = .19f; te = 96; }
				case "rust_canyons" -> { tr = .245f; tg = .14f; tb = .095f; te = 164; }
				case "spore_lowlands" -> { tr = .205f; tg = .14f; tb = .18f; te = 92; }
				case "husk_shores" -> { tr = .34f; tg = .31f; tb = .27f; te = 150; } case "nacre_reef" -> { tr = .30f; tg = .37f; tb = .42f; te = 160; } case "void_orchard" -> { tr = .13f; tg = .10f; tb = .21f; te = 130; } case "silent_molt" -> { tr = .20f; tg = .19f; tb = .22f; te = 96; } case "star_hive" -> { tr = .32f; tg = .25f; tb = .15f; te = 150; }
				case "slate_deep" -> { tr = .05f; tg = .06f; tb = .09f; te = 90; } case "crystal_deep" -> { tr = .16f; tg = .10f; tb = .24f; te = 120; } case "ember_deep" -> { tr = .17f; tg = .08f; tb = .05f; te = 110; } case "earth_core" -> { tr = .42f; tg = .16f; tb = .05f; te = 150; }
				case "abyss_flesh" -> { tr = .20f; tg = .03f; tb = .04f; te = 190; } case "abyss_bone" -> { tr = .11f; tg = .13f; tb = .14f; te = 190; } case "abyss_fire" -> { tr = .24f; tg = .07f; tb = .03f; te = 210; }
				case "gilded_hollow" -> { tr = .29f; tg = .20f; tb = .05f; te = 120; } case "ghost_fen" -> { tr = .05f; tg = .23f; tb = .24f; te = 96; } case "glass_waste" -> { tr = .35f; tg = .09f; tb = .04f; te = 150; }
				case "pyre_hive" -> { tr = .36f; tg = .17f; tb = .08f; te = 120; } case "brood_gardens" -> { tr = .22f; tg = .13f; tb = .19f; te = 100; } case "carrion_flats" -> { tr = .23f; tg = .18f; tb = .15f; te = 110; }
				case "womb" -> { tr = .20f; tg = .065f; tb = .06f; te = 300; }
				case "blade_sea" -> { tr = 0.6f; tg = 0.68f; tb = 0.46f; te = 232; }
				case "anthill_steppe" -> { tr = 0.7f; tg = 0.56f; tb = 0.4f; te = 263; }
				case "jade_grove" -> { tr = 0.48f; tg = 0.62f; tb = 0.54f; te = 192; }
				case "scarlet_litter" -> { tr = 0.5f; tg = 0.33f; tb = 0.27f; te = 170; }
				case "serpent_dunes" -> { tr = 0.76f; tg = 0.69f; tb = 0.5f; te = 279; }
				case "pollen_meadow" -> { tr = 0.74f; tg = 0.64f; tb = 0.66f; te = 248; }
				case "cap_forest" -> { tr = 0.4f; tg = 0.36f; tb = 0.42f; te = 148; }
				case "amber_bog" -> { tr = 0.58f; tg = 0.49f; tb = 0.28f; te = 161; }
				default -> { tr = .13f; tg = .095f; tb = .185f; te = 76; }
			}
		}
		Heavens.tick(client);
		if (tp == 0 && Heavens.active()) { // the air of the ordinary lands: a warm haze by day, long light in the evening, now and then a night like a bad dream
			float day = Heavens.day(), dusk = Heavens.dusk(), bad = Heavens.dread, wet = client.world.getRainGradient(1); tr = .045f + .585f * day; tg = .062f + .643f * day; tb = .105f + .635f * day; tr += (.86f - tr) * dusk * .55f; tg += (.55f - tg) * dusk * .55f; tb += (.42f - tb) * dusk * .55f; float grey = .10f + .42f * day; tr += (grey - tr) * wet * .8f; tg += (grey * 1.03f - tg) * wet * .8f; tb += (grey * 1.08f - tb) * wet * .8f;
			tr += (.092f - tr) * bad; tg += (.120f - tg) * bad; tb += (.102f - tb) * bad; tp = .62f + .36f * bad; boolean open = client.world.getLightLevel(net.minecraft.world.LightType.SKY, p.getBlockPos()) > 0; te = open ? 512 + (72 - 512) * bad : 512; if (!open) tp = 0;
		}
		if (omen > 0 && client.world.getRegistryKey() == net.minecraft.world.World.OVERWORLD && client.world.getLightLevel(net.minecraft.world.LightType.SKY, p.getBlockPos()) > 0) switch (dev.center.arachnophobia.Omens.Omen.values()[omen]) { case LAST_NIGHT -> { tp = 1; tr = .060f; tg = .030f; tb = .042f; te = 420; } case BLACK_NIGHT -> { tp = 1; tr = .012f; tg = .013f; tb = .019f; te = 24; } case BLOOD_MOON -> { tp = Math.max(tp, .85f); tr = .27f; tg = .03f; tb = .04f; te = 130; } case MOTH_ECLIPSE -> { tp = 1; tr = .075f; tg = .06f; tb = .11f; te = 80; } default -> { tp = Math.max(tp, .4f); tr = .62f; tg = .50f; tb = .28f; te = 200; } }
		if (p.age % 10 == 0) giants = client.world.getEntitiesByClass(SpiderMob.class, p.getBoundingBox().expand(72), e -> e.kind.tier == Kind.Tier.COLOSSAL && !e.isDormant());
		for (SpiderMob s : giants) {
			if (s.isRemoved()) continue;
			tp = Math.max(tp, .8f); if (s.kind != Kind.VOIDMOTHER) te = Math.min(te, 96);
			switch (s.kind) { case LEVIATHAN -> { tr = .02f; tg = .10f; tb = .13f; } case VOIDMOTHER -> { tr = .075f; tg = .03f; tb = .12f; } default -> { tr = .09f; tg = .11f; tb = .13f; } }
		}
		if (sanity < .5f) { float k = (.5f - sanity) * 2; tp = Math.max(tp, k * .7f); te = Math.min(te, 90 - k * 58); if (biome == null || !biome.getNamespace().equals(Arachnophobia.ID)) { tr *= 1 - k * .8f; tg *= 1 - k * .8f; tb *= 1 - k * .8f; } }
		float k = .035f;
		if (power < .02f) { r = tr; g = tg; b = tb; }
		r += (tr - r) * k; g += (tg - g) * k; b += (tb - b) * k; end += (te - end) * k; power += (tp - power) * k;
		shownSanity += (sanity - shownSanity) * .05f;

		if (power > .3f && !client.isPaused()) {
			Random n = client.world.random;
			if (client.world.getRegistryKey() == Arachnophobia.CINDER_WILDS) for (int i = 0; i < 2; i++) { // sparks go up
				double x = p.getX() + n.nextGaussian() * 14, y = p.getY() + n.nextGaussian() * 4 + 1, z = p.getZ() + n.nextGaussian() * 14;
				if (client.world.getBlockState(BlockPos.ofFloored(x, y, z)).isAir()) client.world.addParticle(ParticleTypes.SMALL_FLAME, x, y, z, (n.nextDouble() - .5) * .02, .02 + n.nextDouble() * .03, (n.nextDouble() - .5) * .02);
			}
			for (int i = 0; i < 5; i++) {
				double x = p.getX() + n.nextGaussian() * 11, y = p.getY() + n.nextGaussian() * 5 + 2, z = p.getZ() + n.nextGaussian() * 11;
				if (client.world.getBlockState(BlockPos.ofFloored(x, y, z)).isAir()) client.world.addParticle(biome != null && (biome.getPath().equals("ember_nest") || client.world.getRegistryKey() == Arachnophobia.CINDER_WILDS) ? ParticleTypes.ASH : biome != null && biome.getPath().equals("venom_marsh") ? ParticleTypes.SPORE_BLOSSOM_AIR : ParticleTypes.WHITE_ASH, x, y, z, 0, 0, 0);
			}
		}
	}

	/** 0 where the sun still reaches, 1 where it never did. Eyes that see in the dark help by half. */
	static float below(Camera camera) {
		MinecraftClient c = MinecraftClient.getInstance(); if (c.world == null || c.player == null || c.world.getRegistryKey() != net.minecraft.world.World.OVERWORLD || !c.world.getBiome(camera.getBlockPos()).isIn(net.minecraft.registry.tag.BiomeTags.IS_OCEAN)) return 0;
		float k = Math.max(0, Math.min(1, (float) (c.world.getSeaLevel() - 13 - camera.getPos().y) / 13)); return c.player.hasStatusEffect(net.minecraft.entity.effect.StatusEffects.NIGHT_VISION) || c.player.hasStatusEffect(net.minecraft.entity.effect.StatusEffects.CONDUIT_POWER) ? k * .45f : k;
	}
	private static boolean stage() { MinecraftClient c = MinecraftClient.getInstance(); return Cinema.active() && c.world != null && c.world.getRegistryKey() == net.minecraft.world.World.END; }

	private static boolean skip(Camera camera) { return !Config.I.fog || Cinema.active() && !Cinema.tour || power < .02f || camera.getSubmersionType() != CameraSubmersionType.NONE; }

	public static Vector4f color(Camera camera, Vector4f c) {
		if (stage()) return new Vector4f(.13f, .06f, .20f, c.w);
		if (camera.getSubmersionType() == CameraSubmersionType.WATER && Config.I.fog) { float k = below(camera); return k <= 0 ? c : new Vector4f(c.x * (1 - k * .86f), c.y * (1 - k * .82f), c.z * (1 - k * .74f), c.w); }
		if (skip(camera)) return c;
		float k = power * .92f;
		net.minecraft.client.network.ClientPlayerEntity me = MinecraftClient.getInstance().player; // a little lighter for those who see in the dark, never neon
		if (me != null && me.hasStatusEffect(net.minecraft.entity.effect.StatusEffects.NIGHT_VISION)) { return new Vector4f(c.x + (Math.min(1, r * 1.5f) - c.x) * k, c.y + (Math.min(1, g * 1.5f) - c.y) * k, c.z + (Math.min(1, b * 1.5f) - c.z) * k, c.w); }
		return new Vector4f(c.x + (r - c.x) * k, c.y + (g - c.y) * k, c.z + (b - c.z) * k, c.w);
	}

	public static Fog fog(Camera camera, Fog f) {
		if (stage()) return new Fog(40, 230, FogShape.SPHERE, f.red(), f.green(), f.blue(), f.alpha()); // the dragon fight thickens the fog, the camera needs to see
		if (camera.getSubmersionType() == CameraSubmersionType.WATER && Config.I.fog) { float k = below(camera); if (k > 0) { float far = Math.min(f.end(), f.end() + (26 - f.end()) * k); return new Fog(Math.min(f.start(), far * .1f), far, FogShape.SPHERE, f.red() * (1 - k * .86f), f.green() * (1 - k * .82f), f.blue() * (1 - k * .74f), f.alpha()); } }
		if (skip(camera)) return f;
		float e = f.end() + (Math.min(f.end(), end) - f.end()) * power, clear = MinecraftClient.getInstance().world != null && MinecraftClient.getInstance().world.getRegistryKey() == Arachnophobia.UNDERGROWTH ? .34f : .06f, s = f.start() + (Math.min(f.start(), e * clear) - f.start()) * power;
		return new Fog(s, e, FogShape.SPHERE, f.red(), f.green(), f.blue(), f.alpha());
	}

	static float fear() { return Math.max(0, 1 - shownSanity); }
}
