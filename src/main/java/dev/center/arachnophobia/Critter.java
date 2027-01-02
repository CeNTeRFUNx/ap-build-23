package dev.center.arachnophobia;

import java.util.Locale;

import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import dev.center.arachnophobia.Traits.Habit;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.EscapeDangerGoal;
import net.minecraft.entity.ai.goal.FleeEntityGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.PounceAtTargetGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.TemptGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

/** The rest of the food chain: gentle and not so gentle locals of the spider biomes. */
public class Critter extends PathAwareEntity implements Combat.Limbed, Plague.Host, Tamed, Instinct.Narrow, net.minecraft.entity.JumpingMount {
	public enum Species {
		SILKWORM(false, false, 12, 0, .17, 1.0f, .9f), MOONSTAG(false, false, 22, 0, .27, 1.1f, 1.7f), SPOREBACK(false, false, 34, 5, .20, 1.2f, 1.1f), EMBERTORT(false, false, 70, 8, .12, 2.0f, 1.7f), VOIDRAY(false, true, 34, 0, .16, 2.2f, .7f),
		BONEHOUND(true, false, 26, 5, .33, .9f, 1.0f), MIRELURK(true, false, 40, 7, .24, 1.2f, .9f), SHRIEKER(true, true, 22, 5, .28, 1.0f, 1.8f),
		GLOWSNAIL(false, false, 16, 0, .09, 1.1f, 1.2f), DRIFTER(false, true, 14, 0, .08, 1.2f, 1.6f), SKULLCRAB(false, false, 24, 4, .22, 1.2f, 1.1f), THORNBOAR(false, false, 32, 6, .25, 1.3f, 1.4f), SPINEBILL(false, false, 30, 7, .28, 1.0f, 2.4f), CRYSTALBACK(false, false, 80, 12, .17, 1.7f, 2.3f),
		COCOONED(true, false, 28, 5, .23, .7f, 1.95f), MARIONETTE(true, false, 24, 6, .30, .7f, 2.2f), WEBPRIEST(true, false, 34, 4, .21, .8f, 2.4f), HOODSNAKE(true, false, 22, 5, .28, 1.0f, 1.1f), EMBERLING(true, false, 16, 4, .27, .8f, 1.0f), RIFTWALKER(true, false, 46, 9, .30, 1.2f, 3.1f), MIMIC(true, false, 40, 8, .30, 1.0f, 1.2f), GNAWER(true, false, 10, 3, .33, .7f, .7f),
		MIREQUEEN(230, 10, .22, 2.7f, 2.3f), GRAVEWARDEN(270, 12, .24, 1.8f, 3.9f), CHITINKNIGHT(250, 13, .23, 1.3f, 3.1f), PUPPETEER(210, 9, .22, 1.2f, 3.5f), CINDERBULL(290, 13, .26, 2.4f, 2.7f),
		// ---- the blocky spiders
		DUST_SPIDER(true, 6, 2, .36, .6f, .4f, t -> t.size(.42).pitch(1.9).wind(4).be(Habit.CLIMB, Habit.PACK, Habit.POUNCE)),
		ENDER_SPIDER(true, 34, 6, .33, 1.5f, 1.0f, t -> t.size(1.1).pitch(.75).be(Habit.CLIMB, Habit.BLINK).aura(6, () -> ParticleTypes.PORTAL)),
		NETHER_SPIDER(true, 30, 6, .32, 1.6f, 1.0f, t -> t.size(1.15).pitch(.8).fireproof().burns(4).be(Habit.CLIMB, Habit.POUNCE).aura(14, () -> ParticleTypes.CRIMSON_SPORE)),
		BLOOD_SPIDER(true, 28, 5, .34, 1.45f, .95f, t -> t.size(1.05).pitch(.9).touch(StatusEffects.WITHER, 60, 0).be(Habit.CLIMB, Habit.LEECH, Habit.POUNCE)),
		VENOM_SPIDER(true, 20, 3, .32, 1.3f, .85f, t -> t.size(.95).pitch(1.2).touch(StatusEffects.POISON, 120, 1).be(Habit.CLIMB, Habit.SPIT)),
		RAD_SPIDER(true, 36, 4, .27, 1.7f, 1.1f, t -> t.size(1.2).pitch(.7).touch(StatusEffects.HUNGER, 200, 2).be(Habit.CLIMB, Habit.RADIATE).aura(8, () -> ParticleTypes.ITEM_SLIME)),
		LAVA_SPIDER(true, 52, 7, .23, 1.9f, 1.25f, t -> t.size(1.35).pitch(.55).armor(8).wind(9).fireproof().burns(6).be(Habit.CLIMB, Habit.TRAIL).aura(10, () -> ParticleTypes.LAVA)),
		FROST_SPIDER(true, 30, 5, .30, 1.55f, 1.0f, t -> t.size(1.1).pitch(1.1).chills(160).touch(StatusEffects.SLOWNESS, 80, 1).be(Habit.CLIMB, Habit.FROST).aura(8, () -> ParticleTypes.SNOWFLAKE)),
		SHADOW_SPIDER(true, 26, 7, .35, 1.6f, 1.0f, t -> t.size(1.15).pitch(.6).touch(StatusEffects.BLINDNESS, 50, 0).be(Habit.CLIMB, Habit.INVISIBLE, Habit.POUNCE)),
		BONE_SPIDER(true, 32, 5, .30, 1.55f, 1.0f, t -> t.size(1.1).like("skullcrab", .8).armor(10).be(Habit.CLIMB, Habit.PACK)),
		AMETHYST_SPIDER(true, 38, 5, .26, 1.6f, 1.05f, t -> t.size(1.15).like("crystalback", 1.5).armor(6).be(Habit.CLIMB, Habit.THORNS)),
		GILDED_SPIDER(false, 24, 3, .40, 1.2f, .8f, t -> t.size(.85).pitch(1.4).armor(6).be(Habit.CLIMB, Habit.GREEDY, Habit.CALM).aura(9, () -> ParticleTypes.WAX_ON)),
		MOSS_SPIDER(false, 46, 5, .22, 1.8f, 1.2f, t -> t.size(1.3).pitch(.65).eats(() -> Items.BROWN_MUSHROOM).touch(StatusEffects.POISON, 60, 0).be(Habit.CLIMB, Habit.CALM).aura(20, () -> ParticleTypes.SPORE_BLOSSOM_AIR)),
		SAND_SPIDER(true, 24, 6, .33, 1.45f, .95f, t -> t.size(1.05).pitch(1.05).wind(5).near(5).be(Habit.CLIMB, Habit.DORMANT, Habit.POUNCE)),
		STORM_SPIDER(true, 34, 5, .34, 1.6f, 1.05f, t -> t.size(1.15).pitch(1.3).be(Habit.CLIMB, Habit.SHOCK, Habit.POUNCE).aura(5, () -> ParticleTypes.ELECTRIC_SPARK)),
		SILK_SPIDER(true, 26, 4, .28, 1.45f, .95f, t -> t.size(1.05).pitch(1.15).touch(StatusEffects.SLOWNESS, 60, 2).be(Habit.CLIMB, Habit.WEB)),
		GHOST_SPIDER(true, 24, 5, .32, 1.55f, 1.0f, t -> t.size(1.1).pitch(.5).be(Habit.CLIMB, Habit.PHASE).aura(7, () -> ParticleTypes.SOUL)),
		TITAN_SPIDER(true, 120, 11, .24, 3.4f, 2.4f, t -> t.size(2.7).pitch(.35).armor(6).wind(11).be(Habit.CLIMB, Habit.SLAM)),
		SCULK_SPIDER(true, 44, 7, .28, 1.7f, 1.1f, t -> t.size(1.2).pitch(.45).touch(StatusEffects.DARKNESS, 120, 0).be(Habit.CLIMB, Habit.BEAM).aura(16, () -> ParticleTypes.SCULK_SOUL)),
		STEED_SPIDER(false, 44, 6, .30, 1.9f, 1.4f, t -> t.size(1.55).pitch(.7).eats(() -> Items.BEEF).ride(.33, .95, 1.25).touch(StatusEffects.POISON, 60, 0).be(Habit.CLIMB, Habit.CALM)),
		// ---- to ride
		DIREWOLF(false, 40, 8, .31, 1.3f, 1.6f, t -> t.like("bonehound", .7).wind(6).eats(() -> Items.MUTTON).ride(.37, .75, 1.3).be(Habit.CALM, Habit.PACK, Habit.HOWL)),
		CRAGRAM(false, 46, 8, .25, 1.4f, 1.8f, t -> t.like("thornboar", 1.1).eats(() -> Items.WHEAT).ride(.27, 1.35, 1.45).be(Habit.CALM)),
		BONESTEED(false, 36, 5, .30, 1.4f, 2.2f, t -> t.like("moonstag", .55).eats(() -> Items.BONE_MEAL).ride(.40, .8, 1.5).be(Habit.CALM).aura(7, () -> ParticleTypes.SOUL_FIRE_FLAME)),
		WYVERN(false, true, 70, 9, .22, 1.9f, 2.1f, t -> t.like("shrieker", .55).armor(6).eats(() -> Content.VENISON).ride(.72, 0, 1.2).be(Habit.CALM)),
		DREADBAT(false, true, 46, 7, .22, 1.7f, 1.8f, t -> t.like("shrieker", .85).eats(() -> Items.GLOW_BERRIES).ride(.62, 0, .95).be(Habit.CALM)),
		MOONMOTH(false, true, 34, 0, .16, 1.8f, 1.6f, t -> t.like("silkworm", .7).eats(() -> Content.GLOW_SPROUTS.asItem()).ride(.50, 0, .9).aura(6, () -> ParticleTypes.END_ROD)),
		// ---- gentle
		QUILLHARE(false, 10, 0, .30, .7f, .8f, t -> t.like("glowsnail", 1.8).eats(() -> Items.CARROT).be(Habit.SHY, Habit.THORNS)),
		GLIMMERFOX(false, 18, 5, .32, .8f, 1.0f, t -> t.like("bonehound", 1.6).wind(5).eats(() -> Items.SWEET_BERRIES).be(Habit.CALM).aura(12, () -> ParticleTypes.GLOW)),
		WOOLBACK(false, 26, 0, .20, 1.2f, 1.4f, t -> t.like("sporeback", 1.2)),
		ASHCROW(false, true, 8, 3, .24, .6f, .7f, t -> t.like("shrieker", 1.9).wind(3).eats(() -> Items.WHEAT_SEEDS).aura(18, () -> ParticleTypes.ASH)),
		MUDLING(false, 20, 0, .22, .8f, .9f, t -> t.like("mirelurk", 1.7).be(Habit.SHY)),
		// ---- horrors
		WENDIGO(true, 70, 12, .30, 1.0f, 3.0f, t -> t.like("riftwalker", .7).wind(9).touch(StatusEffects.DARKNESS, 80, 0).be(Habit.UNSEEN, Habit.LEECH)),
		SCARECROW(true, 32, 7, .27, .8f, 2.2f, t -> t.like("marionette", .8).near(4).be(Habit.DORMANT, Habit.UNSEEN)),
		GHOUL(true, 24, 5, .34, .8f, 1.5f, t -> t.like("mirelurk", .8).wind(6).touch(StatusEffects.HUNGER, 120, 1).be(Habit.PACK, Habit.POUNCE)),
		LURKER(true, 28, 7, .36, 1.0f, 1.2f, t -> t.like("riftwalker", 1.3).wind(5).touch(StatusEffects.BLINDNESS, 40, 0).be(Habit.CLIMB, Habit.INVISIBLE, Habit.POUNCE)),
		PLAGUEMONK(true, 36, 4, .22, .8f, 2.1f, t -> t.like("webpriest", .85).wind(13).be(Habit.VIAL)),
		GARGOYLE(true, true, 44, 8, .24, 1.2f, 1.9f, t -> t.like("crystalback", 1.15).armor(12).near(7).be(Habit.DORMANT)),
		GRAVEGUARD(true, 36, 7, .25, .8f, 2.2f, t -> t.like("cocooned", .75).armor(12).wind(9).be(Habit.PACK)),
		WRAITH(true, true, 26, 6, .15, .9f, 2.2f, t -> t.like("webpriest", 1.45).wind(8).touch(StatusEffects.WEAKNESS, 100, 0).be(Habit.PHASE).aura(5, () -> ParticleTypes.SOUL)),
		WATCHER(true, true, 32, 7, .13, 1.4f, 1.4f, t -> t.like("mirelurk", .55).wind(11).be(Habit.BEAM)),
		SLAGGOLEM(true, 110, 14, .19, 1.8f, 2.6f, t -> t.like("crystalback", .7).armor(14).wind(12).fireproof().burns(3).be(Habit.SLAM).aura(6, () -> ParticleTypes.LARGE_SMOKE)),
		LEECH(true, 8, 2, .26, .7f, .5f, t -> t.like("glowsnail", 1.3).wind(4).be(Habit.LEECH, Habit.PACK)),
		BLOODBAT(true, true, 8, 3, .30, .6f, .6f, t -> t.like("shrieker", 2).wind(3).be(Habit.LEECH)),
		// ---- lords
		BUTCHER(300, 14, .23, 1.9f, 3.0f, t -> t.like("mirequeen", .8).armor(4)), BRIDE(230, 10, .25, 1.1f, 3.0f, t -> t.like("puppeteer", 1.35).aura(6, () -> ParticleTypes.WHITE_ASH)),
		HEADSMAN(280, 14, .25, 1.5f, 3.2f, t -> t.like("chitinknight", .8).armor(14).aura(6, () -> ParticleTypes.SOUL_FIRE_FLAME)), ASHLICH(240, 11, .20, 1.2f, 3.2f, t -> t.like("puppeteer", .7).armor(6).fireproof().aura(4, () -> ParticleTypes.FLAME)),
		// ======== third generation: to ride
		PANTHER(false, 38, 9, .33, 1.3f, 1.4f, t -> t.like("bonehound", .6).wind(5).eats(() -> Items.CHICKEN).ride(.42, .85, 1.15).be(Habit.CALM, Habit.POUNCE)),
		MAMMOTH(false, 120, 13, .19, 2.5f, 2.9f, t -> t.like("sporeback", .5).armor(8).wind(9).eats(() -> Items.HAY_BLOCK).ride(.24, .5, 2.6).be(Habit.CALM, Habit.SLAM)),
		GECKO(false, 30, 5, .30, 1.5f, 1.0f, t -> t.like("hoodsnake", .8).eats(() -> Items.SPIDER_EYE).ride(.34, .8, .85).be(Habit.CALM, Habit.CLIMB)),
		GRIFFIN(false, true, 60, 9, .22, 1.7f, 2.0f, t -> t.like("spinebill", .7).eats(() -> Items.RABBIT).ride(.78, 0, 1.25).be(Habit.CALM)),
		EMBERDRAKE(false, true, 48, 8, .22, 1.5f, 1.7f, t -> t.like("cinderbull", 1.5).fireproof().burns(4).eats(() -> Content.EMBER_GLOB).ride(.66, 0, 1.05).be(Habit.CALM).aura(9, () -> ParticleTypes.FLAME)),
		DRAGONFLY(false, true, 28, 4, .30, 1.7f, 1.2f, t -> t.like("wing", 1.1).eats(() -> Items.SLIME_BALL).ride(.88, 0, 1.0).be(Habit.CALM)),
		// gentle
		LANTERNTOAD(false, 14, 0, .24, .9f, .8f, t -> t.like("mirelurk", 1.8).eats(() -> Items.SPIDER_EYE).aura(20, () -> ParticleTypes.GLOW)), BLINDMOLE(false, 12, 0, .24, .8f, .7f, t -> t.like("gnawer", .8).eats(() -> Items.BEETROOT)),
		OWLCAT(false, 16, 4, .30, .7f, 1.0f, t -> t.like("spinebill", 1.6).wind(5).eats(() -> Items.RABBIT).be(Habit.CALM)), BOGBARA(false, 22, 0, .20, 1.0f, 1.1f, t -> t.like("sporeback", 1.4).eats(() -> Items.MELON_SLICE)), TREELING(false, 18, 0, .22, .8f, 1.3f, t -> t.like("marionette", 1.5).be(Habit.SHY)),
		SOOTCAT(false, 14, 3, .33, .6f, .7f, t -> t.like("gnawer", 1.3).wind(4).fireproof().burns(2).eats(() -> Items.COD).be(Habit.CALM)), STONECRAB(false, 26, 4, .20, 1.1f, .8f, t -> t.like("skullcrab", .9).armor(12).be(Habit.CALM)), KITEEEL(false, true, 14, 0, .18, .8f, .7f, t -> t.like("glowsnail", .8)), CANDLEBUG(false, 8, 0, .22, .6f, .6f, t -> t.like("skullcrab", 1.8).fireproof().aura(6, () -> ParticleTypes.SMALL_FLAME)),
		// horrors
		FACELESS(true, 56, 10, .32, .7f, 2.5f, t -> t.like("riftwalker", .6).wind(8).touch(StatusEffects.DARKNESS, 100, 0).be(Habit.UNSEEN, Habit.BLINK)), BLACKNUN(true, 40, 7, .26, .8f, 2.2f, t -> t.like("webpriest", 1.25).touch(StatusEffects.WEAKNESS, 100, 0).be(Habit.SCREAM, Habit.UNSEEN)),
		SURGEON(true, 38, 9, .28, .8f, 2.2f, t -> t.like("cocooned", 1.2).wind(6).touch(StatusEffects.POISON, 60, 0).touch(StatusEffects.SLOWNESS, 40, 1).be(Habit.LEECH)), SAILOR(true, 34, 7, .24, .9f, 2.1f, t -> t.like("mirelurk", .7).wind(8).touch(StatusEffects.SLOWNESS, 50, 1).be(Habit.GRAB)),
		BLOATER(true, 46, 6, .18, 1.3f, 2.0f, t -> t.like("mirequeen", 1.4).wind(9).touch(StatusEffects.POISON, 80, 0).be(Habit.EXPLODE, Habit.SPIT)), CULTIST(true, 28, 5, .26, .7f, 2.1f, t -> t.like("webpriest", 1).wind(7).be(Habit.CHANT, Habit.PACK)),
		ASHKNIGHT(true, 64, 11, .24, 1.0f, 2.5f, t -> t.like("chitinknight", 1.2).armor(14).wind(10).fireproof().burns(5).aura(9, () -> ParticleTypes.FLAME)), DOLLGIRL(true, 18, 6, .33, .6f, 1.4f, t -> t.like("puppeteer", 1.8).wind(4).be(Habit.UNSEEN, Habit.DORMANT, Habit.PACK).near(4)),
		JESTER(true, 36, 7, .34, .7f, 2.2f, t -> t.like("puppeteer", 1.5).wind(5).be(Habit.BLINK, Habit.POUNCE)), TWOHEAD(true, 90, 12, .24, 1.3f, 2.7f, t -> t.like("mirequeen", .9).wind(9).be(Habit.SLAM)), INVERT(true, 26, 6, .36, 1.2f, 1.1f, t -> t.like("cocooned", 1.35).wind(5).be(Habit.CLIMB, Habit.POUNCE)),
		HANDBEAST(true, 22, 6, .34, 1.1f, 1.0f, t -> t.like("mirelurk", 1.1).wind(5).touch(StatusEffects.SLOWNESS, 40, 3).be(Habit.CLIMB, Habit.POUNCE)), HEADCRAWLER(true, 14, 5, .37, .8f, .9f, t -> t.like("marionette", 1.3).wind(4).be(Habit.CLIMB, Habit.POUNCE, Habit.PACK)), TOOTHBEAST(true, 20, 8, .35, .9f, .9f, t -> t.like("mirelurk", 1.4).wind(5).be(Habit.POUNCE, Habit.PACK, Habit.LEECH)),
		LONGNECK(true, 40, 8, .27, .9f, 3.0f, t -> t.like("riftwalker", 1.1).wind(8).be(Habit.SCREAM, Habit.GRAB)), CANDLEHEAD(true, 30, 5, .25, .7f, 2.2f, t -> t.like("cocooned", .9).fireproof().burns(4).be(Habit.TRAIL).aura(4, () -> ParticleTypes.SMALL_FLAME)), EMPTYARMOR(true, 48, 9, .24, .9f, 2.2f, t -> t.like("chitinknight", 1.35).armor(16).wind(9).near(5).be(Habit.DORMANT)),
		FROSTWIGHT(true, 34, 6, .25, .8f, 2.2f, t -> t.like("cocooned", .8).chills(180).touch(StatusEffects.SLOWNESS, 60, 1).be(Habit.FROST, Habit.PACK).aura(8, () -> ParticleTypes.SNOWFLAKE)), CRYSTALMAN(true, 100, 12, .19, 1.6f, 2.7f, t -> t.like("crystalback", .9).armor(14).wind(12).be(Habit.SLAM, Habit.THORNS)), GRAVEDIGGER(true, 50, 8, .25, .9f, 2.2f, t -> t.like("gravewarden", 1.3).wind(9).be(Habit.RAISE)),
		RATKING(true, 54, 6, .31, 1.4f, 1.0f, t -> t.like("gnawer", .55).wind(5).touch(StatusEffects.HUNGER, 200, 1).touch(StatusEffects.POISON, 60, 0).be(Habit.RAISE, Habit.POUNCE)), HELLHOUND(true, 36, 8, .37, 1.0f, 1.3f, t -> t.like("bonehound", .75).wind(5).fireproof().burns(5).be(Habit.PACK, Habit.POUNCE).aura(7, () -> ParticleTypes.FLAME)),
		MOSQUITO(true, true, 12, 4, .28, .9f, .9f, t -> t.like("wing", 1.6).wind(4).be(Habit.LEECH)), EYEBAT(true, true, 14, 5, .26, .8f, .8f, t -> t.like("shrieker", 1.5).wind(8).be(Habit.BEAM)), CURSEDBOOK(true, true, 20, 5, .18, .8f, .8f, t -> t.like("webpriest", 1.7).wind(8).be(Habit.BEAM).aura(6, () -> ParticleTypes.ENCHANT)),
		ROOTWALKER(true, 80, 10, .20, 1.4f, 2.8f, t -> t.like("gravewarden", .9).armor(6).wind(10).touch(StatusEffects.SLOWNESS, 60, 3).near(5).be(Habit.DORMANT)), THORNLING(true, 16, 4, .28, .8f, .9f, t -> t.like("gnawer", 1.6).wind(4).be(Habit.THORNS, Habit.PACK, Habit.DORMANT)), LAVASLUG(true, 34, 6, .19, 1.0f, .8f, t -> t.like("glowsnail", .55).armor(8).fireproof().burns(5).be(Habit.TRAIL, Habit.SPIT)),
		VOIDWORM(true, 60, 10, .12, 1.2f, 2.4f, t -> t.like("hoodsnake", .5).armor(6).wind(9).touch(StatusEffects.WITHER, 60, 1).be(Habit.BLINK, Habit.SPIT)), HARPY(true, true, 30, 7, .26, 1.0f, 1.9f, t -> t.like("shrieker", .75).wind(5).be(Habit.SCREAM)), MOONPRIEST(true, 32, 6, .24, .8f, 2.3f, t -> t.like("webpriest", .7).wind(10).be(Habit.CHANT, Habit.BEAM)),
		// lords
		CLOCKMAKER(290, 12, .23, 1.3f, 3.3f, t -> t.like("chitinknight", 1.15).armor(8)), MOTHQUEEN(250, 11, .27, 1.6f, 3.0f, t -> t.like("puppeteer", 1.6).aura(5, () -> ParticleTypes.WHITE_ASH)), ICEGIANT(380, 16, .20, 2.2f, 3.9f, t -> t.like("gravewarden", .65).armor(10).chills(160).aura(4, () -> ParticleTypes.SNOWFLAKE)), HYDRA(400, 14, .22, 2.6f, 2.9f, t -> t.like("mirequeen", .6).armor(6)),
		MIRRORKNIGHT(300, 14, .27, 1.2f, 3.0f, t -> t.like("chitinknight", 1.4).armor(14)), ROTTREE(420, 15, .16, 2.2f, 4.0f, t -> t.like("gravewarden", .55).armor(10).aura(8, () -> ParticleTypes.SPORE_BLOSSOM_AIR)), VOIDHERALD(300, 13, .24, 1.4f, 3.4f, t -> t.like("puppeteer", .55).aura(3, () -> ParticleTypes.REVERSE_PORTAL)), ORGANIST(280, 12, .21, 1.8f, 3.3f, t -> t.like("puppeteer", .85)),
		// ======== 1.0: wings and what became of them
		MONARCH(false, true, 4, 0, .16, .5f, .5f, t -> t.size(.32).pitch(0)), MORPHO(false, true, 4, 0, .16, .5f, .5f, t -> t.size(.38).pitch(0)), SWALLOWTAIL(false, true, 4, 0, .17, .5f, .5f, t -> t.size(.36).pitch(0)), GLASSWING(false, true, 4, 0, .15, .5f, .5f, t -> t.size(.30).pitch(0)), PEACOCKEYE(false, true, 4, 0, .16, .5f, .5f, t -> t.size(.34).pitch(0)),
		DEATHHEAD(false, true, 8, 0, .14, .7f, .6f, t -> t.size(.50).pitch(0)), EMBERWING(false, true, 6, 0, .16, .6f, .5f, t -> t.size(.40).pitch(0).fireproof().aura(9, () -> ParticleTypes.SMALL_FLAME)), PAPERWING(false, true, 4, 0, .13, .5f, .5f, t -> t.size(.34).pitch(0)),
		RAZORWING(true, true, 26, 7, .32, 1.3f, 1.1f, t -> t.like("wing", .8).wind(5).armor(6)), RIBWING(true, true, 34, 8, .24, 1.5f, 1.2f, t -> t.like("shrieker", .6).wind(6).be(Habit.LEECH)), STAREWEAVER(true, true, 30, 6, .20, 1.5f, 1.2f, t -> t.like("webpriest", 1.1).wind(9).be(Habit.BEAM)), SPOREWING(true, true, 28, 5, .22, 1.4f, 1.1f, t -> t.like("wing", .6).wind(7).touch(StatusEffects.POISON, 100, 0).be(Habit.RADIATE).aura(4, () -> ParticleTypes.SPORE_BLOSSOM_AIR)),
		LEAFCRAWLER(false, 8, 0, .10, .6f, .4f, t -> t.size(.62).pitch(0).eats(() -> Items.WHEAT)), WOOLCRAWLER(false, 10, 0, .11, .7f, .5f, t -> t.size(.7).pitch(0).eats(() -> Items.WHEAT).be(Habit.THORNS)), GLOWCRAWLER(false, 8, 0, .10, .6f, .5f, t -> t.size(.62).pitch(0).eats(() -> Items.GLOW_BERRIES)), SPIKECRAWLER(false, 12, 0, .11, .7f, .6f, t -> t.size(.7).pitch(0).fireproof().be(Habit.THORNS)), PEARLCRAWLER(false, 8, 0, .10, .6f, .5f, t -> t.size(.62).pitch(0).eats(() -> Items.WHEAT)),
		CHRYSALING(false, 20, 0, 0, .6f, 1.2f, t -> t.pitch(0).armor(10)), MAWCRAWLER(true, 60, 9, .20, 1.5f, 1.2f, t -> t.like("gnawer", .5).wind(8).be(Habit.SPIT)),
		CICADA(false, 6, 0, .16, .6f, .4f, t -> t.size(.7).like("cicada", 1).be(Habit.SHY)), LOCUST(false, 8, 0, .26, .7f, .6f, t -> t.size(.8).pitch(0).be(Habit.SHY)), STICKBUG(false, 10, 0, .10, .8f, .8f, t -> t.pitch(0)), WATERSTRIDER(false, 6, 0, .34, .8f, .4f, t -> t.size(.8).pitch(0).be(Habit.SHY, Habit.SKATE)), DUNGBEETLE(false, 12, 0, .13, .7f, .7f, t -> t.size(.8).pitch(0).armor(6)),
		EARWIG(true, 14, 4, .32, .8f, .4f, t -> t.size(.9).pitch(1.8).wind(5).be(Habit.CLIMB, Habit.PACK)), BLOODTICK(true, 16, 3, .26, .8f, .6f, t -> t.size(.85).pitch(1.7).wind(4).be(Habit.CLIMB, Habit.LEECH, Habit.POUNCE)), FIREFLY(false, true, 2, 0, .12, .3f, .3f, t -> t.size(.35).pitch(0).aura(26, () -> ParticleTypes.GLOW)),
		MEGANEURA(false, true, 54, 7, .30, 2.2f, 1.5f, t -> t.like("wing", .7).wind(6).eats(() -> Items.RABBIT).ride(.92, 0, 1.35).be(Habit.CALM)), ARTHROPLEURA(false, 130, 10, .19, 2.0f, 1.1f, t -> t.like("crystalback", .8).armor(14).wind(9).eats(() -> Items.BROWN_MUSHROOM).ride(.26, .3, .85).be(Habit.CALM, Habit.CLIMB)),
		HERCULESBEETLE(false, 90, 12, .22, 1.9f, 1.5f, t -> t.like("thornboar", .7).armor(16).wind(8).eats(() -> Items.MELON_SLICE).ride(.28, .7, 1.25).be(Habit.CALM, Habit.SLAM)), EURYPTERID(true, 56, 9, .26, 1.9f, .9f, t -> t.like("skullcrab", .6).armor(10).wind(8).touch(StatusEffects.POISON, 80, 0).be(Habit.GRAB)),
		SKYQUEEN(620, 13, .26, 3.0f, 4.4f, t -> t.like("skyqueen", 1).aura(2, () -> ParticleTypes.END_ROD)),
		// ======== the Rot: farm animals that got up again
		ROTCOW(true, 34, 7, .24, 1.0f, 1.5f, t -> t.like("rotcow", 1).wind(8)), ROTPIG(true, 22, 5, .29, 1.0f, 1.0f, t -> t.like("rotpig", 1).wind(6).be(Habit.POUNCE)), ROTSHEEP(true, 24, 5, .26, 1.0f, 1.4f, t -> t.like("rotcow", 1.5).wind(7)), ROTWOLF(true, 26, 6, .36, .8f, 1.0f, t -> t.like("splitjaw", 1.2).wind(5).be(Habit.PACK, Habit.POUNCE)),
		ROTHORSE(true, 44, 8, .34, 1.4f, 2.0f, t -> t.like("rotcow", .8).wind(7)), ROTHEN(true, 8, 3, .32, .6f, .9f, t -> t.like("gnawer", 1.8).wind(4).be(Habit.PACK, Habit.POUNCE)), ROTWALKER(true, 30, 6, .27, .7f, 2.0f, t -> t.like("rotwalker", 1).wind(8).be(Habit.PACK, Habit.CLIMB)), ROTVILLAGER(true, 28, 5, .28, .7f, 2.1f, t -> t.like("rotwalker", 1.2).wind(8).be(Habit.SCREAM)),
		// flesh without an owner
		SPLITJAW(true, 42, 9, .34, 1.2f, 1.3f, t -> t.like("splitjaw", 1).wind(6).be(Habit.PACK, Habit.POUNCE)), GUTWALKER(true, 60, 10, .24, 1.1f, 2.0f, t -> t.like("rotcow", .6).wind(9).touch(StatusEffects.HUNGER, 200, 1).be(Habit.GRAB)), OCULAR(true, true, 38, 7, .16, 1.3f, 1.4f, t -> t.like("mirelurk", .5).wind(11).be(Habit.BEAM)),
		TOOTHWORM(true, 48, 9, .30, 1.3f, 1.0f, t -> t.like("gnawer", .45).wind(6).be(Habit.POUNCE, Habit.LEECH)), LUNGBAG(true, true, 34, 5, .14, 1.3f, 1.5f, t -> t.like("lungbag", 1).wind(10).be(Habit.SCREAM, Habit.RADIATE)), HEARTROOT(true, 40, 6, .28, 1.2f, 1.4f, t -> t.like("heartroot", 1).wind(7).be(Habit.CHANT, Habit.LEECH)),
		RIBCRAWLER(true, 36, 8, .33, 1.4f, 1.1f, t -> t.like("skullcrab", .7).wind(6).armor(8).be(Habit.CLIMB, Habit.POUNCE)), FLESHPILLAR(true, 90, 11, .08, 1.5f, 2.4f, t -> t.like("rotcow", .45).wind(11).be(Habit.SPIT, Habit.SCREAM)), WOMBFLY(true, true, 30, 5, .24, 1.4f, 1.2f, t -> t.like("wing", .55).wind(7).be(Habit.SPIT)),
		MAWKING(540, 15, .21, 3.0f, 3.6f, t -> t.like("mawking", 1).armor(4)),
		// ======== the last one
		PROGENITOR(1600, 25, .30, 6.4f, 7.6f, t -> t.like("mawking", 1).armor(8).size(1.85).pitch(.7)),
		// ======== 1.0: one for every biome. Water
		DIVINGBEETLE(false, 26, 5, .34, 1.1f, .7f, t -> t.size(1.1).pitch(0).armor(6).be(Habit.SWIM, Habit.CALM)), BACKSWIMMER(false, 6, 0, .30, .7f, .5f, t -> t.size(.9).pitch(0).be(Habit.SWIM, Habit.SHY)), WATERSCORPION(true, 32, 6, .22, 1.4f, .8f, t -> t.like("skullcrab", .9).wind(6).touch(StatusEffects.POISON, 60, 0).be(Habit.BOTTOM, Habit.GRAB)),
		SEASTRIDER(true, 36, 6, .46, 2.0f, 1.0f, t -> t.size(1.25).pitch(.7).wind(6).be(Habit.SKATE)), ISOPOD(false, 44, 3, .15, 1.2f, .8f, t -> t.size(1.1).pitch(0).armor(14).be(Habit.BOTTOM, Habit.CALM)), SEASPIDER(true, 30, 5, .20, 1.5f, 1.6f, t -> t.size(1.15).pitch(.5).wind(9).be(Habit.BOTTOM, Habit.LEECH)), MANTISSHRIMP(true, 54, 12, .26, 1.4f, 1.1f, t -> t.like("skullcrab", 1.3).armor(8).wind(5).be(Habit.BOTTOM, Habit.SLAM)),
		// sand
		ANTLION(true, 40, 8, .24, 1.4f, .8f, t -> t.size(1.2).like("gnawer", .8).wind(6).near(5).be(Habit.DORMANT, Habit.GRAB)), TARANTULAHAWK(true, true, 34, 8, .32, 1.4f, 1.2f, t -> t.like("wing", .7).wind(6).touch(StatusEffects.SLOWNESS, 60, 3)), FOGBEETLE(false, 14, 0, .15, .9f, .8f, t -> t.pitch(0).armor(8)),
		KARAKURT(true, 16, 3, .30, .8f, .6f, t -> t.size(.85).pitch(1.5).wind(6).touch(StatusEffects.POISON, 220, 1).touch(StatusEffects.WEAKNESS, 200, 0).be(Habit.CLIMB)), SIDEWINDER(false, 26, 8, .30, 1.2f, .6f, t -> t.like("hoodsnake", 1.2).wind(4).touch(StatusEffects.POISON, 140, 1).be(Habit.CALM, Habit.POUNCE)),
		// snow and stone
		ICECRAWLER(false, 10, 0, .24, .7f, .6f, t -> t.size(.8).like("cicada", 1.5).be(Habit.SHY)), GIANTWETA(false, 60, 9, .24, 1.7f, 1.4f, t -> t.like("cicada", .4).armor(8).wind(7).be(Habit.CALM, Habit.POUNCE)), CAVECRICKET(false, 12, 0, .28, 1.0f, 1.0f, t -> t.like("cicada", .8).be(Habit.SHY, Habit.DEEP)), CHORUSHOPPER(false, 16, 0, .28, .9f, .9f, t -> t.like("cicada", .6).be(Habit.SHY).aura(14, () -> ParticleTypes.PORTAL)),
		MOLECRICKET(false, 22, 5, .24, 1.1f, .7f, t -> t.like("cicada", .7).be(Habit.CALM)), SNOWFLY(false, 3, 0, .26, .4f, .4f, t -> t.size(.7).pitch(0).be(Habit.SHY)), FROSTMOTH(false, true, 16, 0, .15, 1.2f, .9f, t -> t.size(.9).pitch(0).aura(12, () -> ParticleTypes.SNOWFLAKE)), SOULMOTH(false, true, 10, 0, .16, .8f, .7f, t -> t.size(.6).pitch(0).fireproof().aura(9, () -> ParticleTypes.SOUL)),
		VOIDMOTH(true, true, 40, 8, .27, 1.5f, 1.2f, t -> t.like("shrieker", .7).wind(6).touch(StatusEffects.LEVITATION, 40, 0).be(Habit.BLINK).aura(6, () -> ParticleTypes.REVERSE_PORTAL)),
		// bark, grass, jungle
		LONGHORN(false, 40, 8, .22, 1.2f, .9f, t -> t.like("thornboar", 1.5).armor(12).wind(6).be(Habit.CALM)), BARKBEETLE(false, 5, 0, .20, .5f, .4f, t -> t.size(.8).pitch(0)), WOODWASP(true, true, 26, 6, .30, 1.3f, 1.1f, t -> t.like("wing", .85).wind(6).touch(StatusEffects.HUNGER, 100, 1)), TERMITE(true, 14, 4, .32, .7f, .7f, t -> t.like("gnawer", 1.7).wind(4).be(Habit.PACK)),
		ASSASSINBUG(true, 32, 8, .33, 1.1f, 1.0f, t -> t.like("skullcrab", 1.5).wind(5).touch(StatusEffects.WITHER, 60, 0).be(Habit.POUNCE, Habit.LEECH)), LEAFINSECT(false, 12, 0, .12, .9f, .6f, t -> t.pitch(0)),
		// under the earth, in the fire, among the spores
		WHIPSPIDER(true, 34, 7, .32, 1.9f, .9f, t -> t.size(1.05).pitch(.85).wind(6).be(Habit.CLIMB, Habit.GRAB, Habit.DEEP)), SCULKROACH(true, 14, 4, .36, 1.0f, .6f, t -> t.size(.9).pitch(1.3).wind(4).touch(StatusEffects.DARKNESS, 60, 0).be(Habit.CLIMB, Habit.PACK).aura(20, () -> ParticleTypes.SCULK_SOUL)), MAGMAROACH(true, 20, 5, .32, 1.2f, .7f, t -> t.pitch(1.1).fireproof().burns(3).wind(4).armor(6).be(Habit.CLIMB, Habit.PACK).aura(14, () -> ParticleTypes.SMALL_FLAME)),
		SPOREANT(true, 22, 5, .24, .9f, 1.1f, t -> t.like("rotwalker", 1.6).wind(7).touch(StatusEffects.NAUSEA, 120, 0).be(Habit.PACK, Habit.EXPLODE).aura(12, () -> ParticleTypes.SPORE_BLOSSOM_AIR)), SANDHOPPER(false, 3, 0, .28, .5f, .4f, t -> t.size(.7).pitch(0).be(Habit.SHY)),
		// ======== people
		SPINNER(false, 24, 2, .28, .7f, 1.9f, t -> t.pitch(0)), CHITINSMITH(false, 34, 4, .26, .7f, 1.9f, t -> t.pitch(0).armor(4)), HERBALIST(false, 24, 2, .28, .7f, 1.9f, t -> t.pitch(0)), TRAPPER(false, 32, 6, .30, .7f, 1.9f, t -> t.pitch(0).wind(5)), ELDER(false, 40, 4, .22, .7f, 2.1f, t -> t.pitch(0)), SILKGUARD(false, 60, 9, .29, .8f, 2.0f, t -> t.pitch(0).armor(10).wind(7)), NOMAD(false, 30, 4, .30, .7f, 1.9f, t -> t.pitch(0)), SPOREHERMIT(false, 26, 3, .24, .7f, 1.9f, t -> t.pitch(0)),
		// ======== dead chitin with a seat in it
		EXO_SPIDER(false, 180, 9, .30, 2.4f, 2.4f, t -> t.pitch(0).armor(10).ride(.34, .95, 1.14).be(Habit.CLIMB, Habit.CALM)), EXO_BEETLE(false, 260, 12, .24, 2.3f, 2.5f, t -> t.pitch(0).armor(18).ride(.27, .3, 1.08).be(Habit.CALM)), EXO_DRAGONFLY(false, true, 120, 7, .30, 2.4f, 2.3f, t -> t.pitch(0).armor(6).ride(.95, 0, 1.02).be(Habit.CALM)),
		EXO_SCORPION(false, 200, 14, .26, 2.6f, 2.4f, t -> t.pitch(0).armor(14).ride(.29, .4, .98).be(Habit.CALM)), EXO_MANTIS(false, 150, 16, .30, 2.0f, 3.2f, t -> t.pitch(0).armor(8).ride(.36, .5, 1.52).be(Habit.CALM)),
		// ======== 1.1: the lords of the tomb and of the hive
		PHARAOH(640, 16, .25, 2.6f, 3.6f, t -> t.like("chitinknight", .6).armor(12)), SWARMQUEEN(580, 14, .30, 2.4f, 3.2f, t -> t.like("skyqueen", 1.35).armor(4).touch(StatusEffects.POISON, 80, 0)),
		TIDELORD(620, 15, .24, 3.0f, 2.2f, t -> t.like("skullcrab", .5).armor(14).be(Habit.BOTTOM)), DEADLAMP(560, 14, .27, 2.2f, 3.4f, t -> t.like("shrieker", .5).aura(4, () -> ParticleTypes.SMOKE)), ELDERPEDE(780, 17, .25, 3.0f, 2.2f, t -> t.like("gnawer", .4).armor(16)), PYREMARSHAL(660, 17, .27, 2.4f, 3.4f, t -> t.like("cinderbull", .8).armor(12).fireproof()),
		LEAFCUTTER_ANT(false, 18, 4, .30, 1.0f, 1.2f, t -> t.like("gnawer", 1.9).wind(4).be(Habit.CALM, Habit.PACK)),
		// ======== 1.1: more real spiders and their neighbours
		ZEBRA_SPIDER(true, 16, 4, .34, 1.0f, .8f, t -> t.size(.9).pitch(1.6).wind(5).be(Habit.CLIMB, Habit.POUNCE)), HARVESTMAN(false, 30, 3, .26, 2.0f, 2.2f, t -> t.size(1.2).pitch(.6).be(Habit.CLIMB, Habit.CALM)), SPADE_SPIDER(true, 44, 8, .22, 1.3f, .9f, t -> t.size(1.15).pitch(.8).armor(10).wind(8).near(6).be(Habit.DORMANT, Habit.POUNCE)),
		BUBBLE_SPIDER(true, 22, 5, .28, 1.0f, .8f, t -> t.pitch(1.2).wind(6).touch(StatusEffects.SLOWNESS, 60, 1).be(Habit.BOTTOM, Habit.GRAB)), SIXEYE_SPIDER(true, 26, 6, .30, 1.4f, .5f, t -> t.pitch(1.1).wind(5).near(4).touch(StatusEffects.WITHER, 80, 0).be(Habit.DORMANT)), ANT_SPIDER(true, 18, 5, .36, .9f, .8f, t -> t.size(.9).like("gnawer", 1.8).wind(4).be(Habit.CLIMB, Habit.POUNCE)),
		VELVET_SPIDER(true, 20, 4, .26, .9f, .7f, t -> t.size(.9).pitch(1.4).wind(6).touch(StatusEffects.WEAKNESS, 100, 0).be(Habit.CLIMB)), BARK_SPIDER(true, 28, 6, .40, 1.7f, .5f, t -> t.size(1.1).pitch(.9).wind(4).be(Habit.CLIMB, Habit.POUNCE)), TAIL_SPIDER(true, 26, 6, .28, 1.1f, 1.1f, t -> t.pitch(1.2).wind(7).touch(StatusEffects.POISON, 100, 1).be(Habit.CLIMB, Habit.WEB)),
		TREE_PYTHON(false, 44, 7, .24, 1.6f, .7f, t -> t.size(1.25).like("hoodsnake", .8).wind(6).be(Habit.CALM, Habit.GRAB, Habit.CLIMB)), TWOHEAD_SNAKE(true, 36, 8, .30, 1.4f, .7f, t -> t.size(1.1).like("hoodsnake", 1.1).wind(5).touch(StatusEffects.POISON, 120, 0).touch(StatusEffects.SLOWNESS, 60, 1)), BONE_SNAKE(true, 32, 8, .32, 1.5f, .8f, t -> t.size(1.1).like("bonehound", 1.3).wind(5).touch(StatusEffects.WITHER, 60, 0).be(Habit.DEEP)),
		AZURE_PEDE(true, 28, 6, .34, 1.3f, .6f, t -> t.like("gnawer", 1.4).wind(5).touch(StatusEffects.POISON, 90, 0).be(Habit.CLIMB)), EMBER_PEDE(true, 40, 8, .32, 1.5f, .7f, t -> t.size(1.15).like("gnawer", .9).armor(6).wind(5).burns(4).fireproof().aura(8, () -> ParticleTypes.FLAME).be(Habit.CLIMB)), SNOW_PEDE(true, 28, 5, .30, 1.2f, .7f, t -> t.like("gnawer", 1.6).wind(5).chills(140).be(Habit.CLIMB)),
		LEAF_MANTIS(true, 32, 9, .28, 1.3f, 1.6f, t -> t.size(1.1).pitch(.9).wind(6).near(5).be(Habit.DORMANT, Habit.POUNCE)), BONE_MANTIS(true, 46, 11, .30, 1.4f, 1.8f, t -> t.size(1.15).like("bonehound", .8).armor(6).wind(6).touch(StatusEffects.WITHER, 50, 0).be(Habit.POUNCE)),
		HONEYPOT_ANT(false, 26, 2, .14, 1.2f, 1.1f, t -> t.pitch(0).be(Habit.CALM)), BULLET_ANT(true, 30, 9, .33, 1.2f, .9f, t -> t.size(1.1).like("gnawer", 1.2).armor(6).wind(5).touch(StatusEffects.NAUSEA, 120, 0).touch(StatusEffects.POISON, 100, 1).be(Habit.PACK)), WINGED_ANT(true, true, 14, 4, .32, 1.2f, 1.1f, t -> t.size(.9).like("wing", 1.2).wind(4).be(Habit.PACK)), BOMBARDIER(true, 30, 5, .24, 1.1f, .9f, t -> t.size(1.1).like("skullcrab", 1.4).armor(8).wind(8).burns(2).be(Habit.SPIT)),
		// ======== 1.7: cats
		TABBY_CAT(false, 12, 3, 0.3, 0.6f, 0.7f, t -> t.size(0.88).tone(1.0).wind(4).eats(() -> Items.COD).be(Habit.CALM, Habit.POUNCE)), GINGER_CAT(false, 14, 3, 0.28, 0.65f, 0.75f, t -> t.size(0.95).tone(0.9).wind(4).eats(() -> Items.COD).be(Habit.CALM, Habit.POUNCE)), SIAMESE_CAT(false, 10, 3, 0.33, 0.6f, 0.75f, t -> t.size(0.88).tone(1.2).wind(4).eats(() -> Items.COD).be(Habit.CALM, Habit.POUNCE)), MAINE_COON(false, 20, 5, 0.3, 0.8f, 0.95f, t -> t.size(1.14).tone(0.75).wind(4).eats(() -> Items.COD).be(Habit.CALM, Habit.POUNCE)),
		SPHYNX_CAT(false, 10, 3, 0.32, 0.55f, 0.7f, t -> t.size(0.88).tone(1.15).wind(4).eats(() -> Items.COD).be(Habit.CALM, Habit.POUNCE)), SCOTTISH_FOLD(false, 14, 3, 0.26, 0.65f, 0.7f, t -> t.size(0.88).tone(0.95).wind(4).eats(() -> Items.COD).be(Habit.CALM, Habit.POUNCE)), MUNCHKIN_CAT(false, 10, 2, 0.24, 0.55f, 0.5f, t -> t.size(0.75).tone(1.3).wind(4).eats(() -> Items.COD).be(Habit.CALM, Habit.POUNCE)), BENGAL_CAT(false, 16, 5, 0.36, 0.65f, 0.8f, t -> t.size(0.96).tone(1.0).wind(4).eats(() -> Items.COD).be(Habit.CALM, Habit.POUNCE)),
		CALICO_CAT(false, 12, 3, 0.3, 0.6f, 0.7f, t -> t.size(0.88).tone(1.0).wind(4).eats(() -> Items.COD).be(Habit.CALM, Habit.POUNCE)), PERSIAN_CAT(false, 14, 2, 0.24, 0.7f, 0.7f, t -> t.size(0.91).tone(0.9).wind(4).eats(() -> Items.COD).be(Habit.CALM, Habit.POUNCE)), BLACK_CAT(false, 12, 4, 0.34, 0.6f, 0.75f, t -> t.size(0.88).tone(1.0).wind(4).eats(() -> Items.COD).be(Habit.CALM, Habit.POUNCE)), RUSSIAN_BLUE(false, 12, 3, 0.32, 0.6f, 0.75f, t -> t.size(0.88).tone(1.0).wind(4).eats(() -> Items.COD).be(Habit.CALM, Habit.POUNCE)),
		BOBTAIL_CAT(false, 12, 3, 0.31, 0.6f, 0.7f, t -> t.size(0.88).tone(1.0).wind(4).eats(() -> Items.COD).be(Habit.CALM, Habit.POUNCE)), MANUL(false, 18, 5, 0.26, 0.75f, 0.7f, t -> t.size(0.93).tone(0.7).wind(4).eats(() -> Items.COD).be(Habit.CALM, Habit.POUNCE)), FOREST_LYNX(false, 26, 7, 0.34, 0.9f, 1.15f, t -> t.size(1.31).tone(0.6).wind(4).eats(() -> Items.COD).be(Habit.CALM, Habit.POUNCE)), CARACAL(false, 24, 7, 0.38, 0.85f, 1.05f, t -> t.size(1.19).tone(0.7).wind(4).eats(() -> Items.COD).be(Habit.CALM, Habit.POUNCE)),
		SHLEPA(false, 40, 8, .24, .95f, 1.0f, t -> t.size(1.31).tone(.45).armor(2).wind(5).eats(() -> Items.COD).be(Habit.CALM)), SERVAL(false, 22, 6, 0.38, 0.8f, 1.2f, t -> t.size(1.19).tone(0.8).wind(4).eats(() -> Items.COD).be(Habit.CALM, Habit.POUNCE)), SNOW_LEOPARD(false, 36, 8, .34, 1.1f, 1.2f, t -> t.size(1.42).tone(.5).wind(5).eats(() -> Items.COD).be(Habit.CALM, Habit.POUNCE)), BONE_CAT(false, 16, 5, 0.33, 0.6f, 0.75f, t -> t.size(0.88).tone(0.6).wind(4).eats(() -> Items.COD).be(Habit.CALM, Habit.POUNCE)), GHOST_CAT(false, 14, 4, 0.34, 0.6f, 0.75f, t -> t.size(0.88).tone(0.7).wind(4).eats(() -> Items.COD).aura(14, () -> ParticleTypes.SOUL).be(Habit.CALM, Habit.POUNCE)),
		MOSS_CAT(false, 18, 3, 0.28, 0.65f, 0.75f, t -> t.size(0.88).tone(0.9).wind(4).eats(() -> Items.COD).aura(22, () -> ParticleTypes.SPORE_BLOSSOM_AIR).be(Habit.CALM, Habit.POUNCE)), MOTH_CAT(false, 12, 3, 0.32, 0.65f, 0.75f, t -> t.size(0.88).tone(1.3).wind(4).eats(() -> Items.COD).aura(16, () -> ParticleTypes.END_ROD).be(Habit.CALM, Habit.POUNCE)), NEKOMATA(false, 24, 7, 0.36, 0.7f, 0.8f, t -> t.size(0.98).tone(0.8).wind(4).eats(() -> Items.COD).fireproof().burns(3).be(Habit.CALM, Habit.POUNCE)),
		// the odd ones and the famous ones
		BEE_CAT(false, 12, 4, 0.33, 0.65f, 0.75f, t -> t.size(0.88).tone(1.4).wind(4).eats(() -> Items.COD).touch(StatusEffects.POISON, 60, 0).aura(20, () -> ParticleTypes.FALLING_HONEY).be(Habit.CALM, Habit.POUNCE)),
		SHROOM_CAT(false, 18, 3, 0.27, 0.7f, 0.95f, t -> t.size(0.91).tone(0.9).wind(4).eats(() -> Items.COD).aura(24, () -> ParticleTypes.MYCELIUM).be(Habit.CALM, Habit.POUNCE)),
		AXOLOTL_CAT(false, 16, 3, 0.3, 0.65f, 0.7f, t -> t.size(0.88).tone(1.35).wind(4).eats(() -> Items.COD).aura(24, () -> ParticleTypes.SPLASH).be(Habit.CALM, Habit.POUNCE)),
		DRAGON_CAT(false, 30, 8, 0.35, 0.8f, 0.85f, t -> t.size(1.01).tone(0.7).wind(4).eats(() -> Items.COD).fireproof().burns(3).armor(3).be(Habit.CALM, Habit.POUNCE)),
		SLIME_CAT(false, 20, 3, 0.28, 0.7f, 0.75f, t -> t.size(0.91).tone(1.1).wind(4).eats(() -> Items.COD).touch(StatusEffects.SLOWNESS, 60, 1).aura(22, () -> ParticleTypes.ITEM_SLIME).be(Habit.CALM, Habit.POUNCE)),
		MAGMA_CAT(false, 26, 7, 0.31, 0.7f, 0.8f, t -> t.size(0.95).tone(0.6).wind(4).eats(() -> Items.COD).fireproof().burns(4).aura(12, () -> ParticleTypes.FLAME).be(Habit.CALM, Habit.POUNCE)),
		STAR_CAT(false, 18, 5, 0.36, 0.65f, 0.8f, t -> t.size(0.88).tone(1.5).wind(4).eats(() -> Items.COD).aura(9, () -> ParticleTypes.END_ROD).be(Habit.CALM, Habit.POUNCE)),
		BAT_CAT(false, 14, 5, 0.37, 0.65f, 0.8f, t -> t.size(0.88).tone(1.6).wind(4).eats(() -> Items.COD).be(Habit.CALM, Habit.POUNCE)),
		SNAIL_CAT(false, 28, 2, 0.17, 0.75f, 0.95f, t -> t.size(0.91).tone(0.8).wind(4).eats(() -> Items.COD).armor(8).be(Habit.CALM)),
		SCORPION_CAT(false, 20, 6, 0.33, 0.75f, 0.85f, t -> t.size(0.91).tone(0.9).wind(4).eats(() -> Items.COD).touch(StatusEffects.POISON, 80, 1).armor(4).be(Habit.CALM, Habit.POUNCE)),
		CACTUS_CAT(false, 22, 4, 0.26, 0.7f, 0.75f, t -> t.size(0.88).tone(0.9).wind(4).eats(() -> Items.COD).be(Habit.CALM, Habit.THORNS)),
		LONG_CAT(false, 16, 3, 0.29, 0.9f, 0.6f, t -> t.size(0.88).tone(0.85).wind(4).eats(() -> Items.COD).be(Habit.CALM)),
		CHONK_CAT(false, 44, 6, 0.2, 1.0f, 0.9f, t -> t.size(1.08).tone(0.5).wind(4).eats(() -> Items.COD).be(Habit.CALM)),
		TOAST_CAT(false, 14, 3, 0.3, 0.75f, 0.85f, t -> t.size(0.91).tone(1.1).wind(4).eats(() -> Items.COD).be(Habit.CALM, Habit.POUNCE)),
		LOAF_CAT(false, 20, 2, 0.18, 0.75f, 0.65f, t -> t.size(0.91).tone(0.8).wind(4).eats(() -> Items.COD).be(Habit.CALM)),
		DONUT_CAT(false, 14, 3, 0.29, 0.75f, 0.8f, t -> t.size(0.91).tone(1.2).wind(4).eats(() -> Items.COD).be(Habit.CALM, Habit.POUNCE)),
		BANANA_CAT(false, 12, 3, 0.32, 0.6f, 0.95f, t -> t.size(0.88).tone(1.4).wind(4).eats(() -> Items.COD).be(Habit.CALM, Habit.POUNCE)),
		CRYING_CAT(false, 12, 2, 0.28, 0.65f, 0.75f, t -> t.size(0.91).tone(1.45).wind(4).eats(() -> Items.COD).aura(16, () -> ParticleTypes.FALLING_WATER).be(Habit.CALM)),
		POP_CAT(false, 14, 4, 0.33, 0.65f, 0.75f, t -> t.size(0.91).tone(1.3).wind(4).eats(() -> Items.COD).be(Habit.CALM, Habit.POUNCE)),
		BOSS_CAT(false, 24, 6, 0.31, 0.65f, 0.75f, t -> t.size(0.95).tone(0.75).wind(4).eats(() -> Items.COD).be(Habit.CALM, Habit.POUNCE)),
		COOL_CAT(false, 20, 6, 0.35, 0.65f, 0.75f, t -> t.size(0.95).tone(0.7).wind(4).eats(() -> Items.COD).be(Habit.CALM, Habit.POUNCE)),
		SPIDER_CAT(false, 18, 5, .34, .8f, .7f, t -> t.size(0.5).tone(.8).wind(4).eats(() -> Items.COD).be(Habit.CALM, Habit.POUNCE, Habit.CLIMB)),
		// the savanna, the jungle, the snow
		LION_CUB(false, 14, 3, .30, .65f, .7f, t -> t.size(0.88).tone(1.2).wind(4).eats(() -> Items.BEEF).be(Habit.CALM, Habit.POUNCE)), LION(false, 70, 12, .33, 1.4f, 1.6f, t -> t.tone(.8).armor(4).wind(6).eats(() -> Items.BEEF).ride(.38, .85, 1.32).be(Habit.CALM, Habit.POUNCE, Habit.PACK)),
		LIONESS(false, 46, 9, .35, 1.3f, 1.45f, t -> t.tone(1).wind(5).eats(() -> Items.BEEF).be(Habit.CALM, Habit.POUNCE, Habit.PACK)), TIGER(false, 54, 11, .34, 1.4f, 1.55f, t -> t.tone(.9).wind(5).eats(() -> Items.BEEF).ride(.40, .8, 1.26).be(Habit.CALM, Habit.POUNCE)),
		ELEPHANT(false, 140, 14, .20, 2.6f, 3.1f, t -> t.tone(.7).armor(6).wind(12).eats(() -> Items.MELON_SLICE).ride(.24, .4, 2.75).be(Habit.CALM, Habit.PACK, Habit.SLAM)), GIRAFFE(false, 60, 7, .27, 1.6f, 4.4f, t -> t.tone(.8).wind(8).eats(() -> Items.APPLE).ride(.32, .6, 2.5).be(Habit.CALM)),
		ZEBRA(false, 30, 4, .32, 1.3f, 1.7f, t -> t.tone(1.1).wind(6).eats(() -> Items.WHEAT).ride(.36, .85, 1.38).be(Habit.CALM, Habit.PACK)), RHINO(false, 100, 13, .24, 2.0f, 1.9f, t -> t.tone(.8).armor(10).wind(9).eats(() -> Items.HAY_BLOCK).ride(.30, .4, 1.62).be(Habit.CALM, Habit.SLAM)),
		HIPPO(false, 90, 12, .22, 2.0f, 1.6f, t -> t.tone(.9).armor(4).wind(8).be(Habit.CALM)), MOOSE(false, 56, 9, .28, 1.6f, 2.3f, t -> t.tone(.7).wind(7).eats(() -> Items.SWEET_BERRIES).ride(.33, .8, 1.85).be(Habit.CALM)),
		CROCODILE(false, 44, 10, .22, 1.7f, .8f, t -> t.tone(.6).armor(8).wind(4).be(Habit.CALM, Habit.POUNCE)), GORILLA(false, 60, 11, .28, 1.4f, 1.8f, t -> t.tone(.8).armor(2).wind(7).eats(() -> Items.MELON_SLICE).be(Habit.CALM, Habit.PACK)),
		MACAQUE(false, 14, 3, .32, .7f, .9f, t -> t.tone(1.3).wind(4).eats(() -> Items.APPLE).be(Habit.CALM)), OSTRICH(false, 26, 5, .34, 1.0f, 2.5f, t -> t.tone(.6).wind(4).eats(() -> Items.WHEAT_SEEDS).ride(.44, .6, 1.62).be(Habit.CALM)),
		FLAMINGO(false, 12, 0, .22, .6f, 1.7f, t -> t.tone(.9).eats(() -> Items.WHEAT_SEEDS)), PEAFOWL(false, 12, 2, .24, .7f, 1.1f, t -> t.tone(1.2).eats(() -> Items.WHEAT_SEEDS).be(Habit.CALM)),
		PENGUIN(false, 12, 0, .18, .6f, 1.0f, t -> t.tone(1.2).eats(() -> Items.COD)), KANGAROO(false, 28, 6, .34, .9f, 1.8f, t -> t.tone(.9).wind(5).eats(() -> Items.WHEAT).be(Habit.CALM)),
		RED_PANDA(false, 14, 2, .28, .65f, .7f, t -> t.size(0.96).tone(1.4).eats(() -> Items.BAMBOO)), HEDGEHOG(false, 8, 0, .18, .5f, .45f, t -> t.tone(1.6).eats(() -> Items.SPIDER_EYE).be(Habit.THORNS)),
		ANACONDA(false, 34, 8, .26, 1.4f, .8f, t -> t.like("hoodsnake", .9).wind(5).touch(StatusEffects.SLOWNESS, 50, 2).be(Habit.CALM, Habit.GRAB)), JUNGLE_KING(620, 16, .30, 2.4f, 2.9f, t -> t.like("cinderbull", .8).armor(6).size(1.75)),
		TITANOBOA(780, 15, .25, 3.2f, 2.9f, t -> t.like("hoodsnake", .45).armor(10)),
		// ======== 1.8: beasts and birds of the woods, the steppe and the shore
		RACCOON(false, 14, 3, 0.29, 0.7f, 0.7f, t -> t.size(.5).tone(1.3).eats(() -> Items.SWEET_BERRIES).be(Habit.CALM)), BADGER(false, 20, 5, 0.25, 0.8f, 0.7f, t -> t.size(.5).tone(0.8).eats(() -> Items.BEETROOT).be(Habit.CALM)), OTTER(false, 14, 3, 0.29, 0.7f, 0.6f, t -> t.size(.5).tone(1.4).eats(() -> Items.COD).be(Habit.CALM)),
		BEAVER(false, 18, 3, 0.22, 0.8f, 0.8f, t -> t.size(.5).tone(1).eats(() -> Items.STICK).be(Habit.CALM)), SQUIRREL(false, 6, 0, 0.33, 0.45f, 0.5f, t -> t.size(.5).tone(1.8).eats(() -> Items.WHEAT_SEEDS).be(Habit.CLIMB)), SKUNK(false, 12, 2, 0.24, 0.6f, 0.6f, t -> t.size(.5).tone(1.2).eats(() -> Items.APPLE).touch(StatusEffects.NAUSEA, 160, 0).be(Habit.CALM)),
		MEERKAT(false, 8, 2, 0.31, 0.45f, 0.8f, t -> t.size(.5).tone(1.7).eats(() -> Items.SPIDER_EYE).be(Habit.CALM, Habit.PACK)), LEMUR(false, 12, 2, 0.32, 0.55f, 0.9f, t -> t.size(.5).tone(1.4).eats(() -> Items.APPLE).be(Habit.CLIMB, Habit.CALM)), KOALA(false, 14, 0, 0.14, 0.65f, 0.7f, t -> t.size(.5).tone(1).eats(() -> Items.JUNGLE_LEAVES).be(Habit.CLIMB)),
		SLOTH(false, 16, 0, 0.07, 0.8f, 0.7f, t -> t.size(.5).tone(0.8).eats(() -> Items.MELON_SLICE).pitch(.5).be(Habit.CLIMB)), ANTEATER(false, 28, 5, 0.22, 0.9f, 1.1f, t -> t.size(.5).tone(0.8).eats(() -> Items.SUGAR).be(Habit.CALM)), TAPIR(false, 28, 0, 0.24, 1f, 1.1f, t -> t.size(.5).tone(0.9).eats(() -> Items.MELON_SLICE)),
		OKAPI(false, 34, 5, 0.29, 1.1f, 1.7f, t -> t.size(.5).tone(0.9).eats(() -> Items.WHEAT).ride(.32, .8, 1.35).be(Habit.CALM)), GAZELLE(false, 18, 0, 0.38, 0.8f, 1.3f, t -> t.size(.5).tone(1.2).eats(() -> Items.WHEAT).be(Habit.SHY)), BISON(false, 70, 9, 0.24, 1.5f, 1.8f, t -> t.size(.5).tone(0.6).eats(() -> Items.WHEAT).wind(8).armor(4).ride(.27, .7, 1.55).be(Habit.CALM, Habit.PACK)),
		REINDEER(false, 34, 5, 0.3, 1.1f, 1.7f, t -> t.size(.5).tone(1).eats(() -> Items.CARROT).ride(.36, .85, 1.35).be(Habit.CALM)), HYENA(false, 26, 6, 0.33, 1f, 1.1f, t -> t.size(.5).tone(0.8).eats(() -> Items.ROTTEN_FLESH).wind(5).be(Habit.CALM, Habit.PACK)), KOMODO(false, 38, 7, 0.24, 1.4f, 0.7f, t -> t.size(.5).tone(0.7).eats(() -> Items.CHICKEN).wind(5).touch(StatusEffects.POISON, 100, 0).be(Habit.CALM)),
		GIANT_TORTOISE(false, 70, 0, 0.08, 1.3f, 1.1f, t -> t.size(.5).tone(0.6).eats(() -> Items.CACTUS).armor(16).ride(.11, .3, 1.05)), ALPACA(false, 24, 2, 0.25, 0.9f, 1.5f, t -> t.size(.5).tone(1.1).eats(() -> Items.HAY_BLOCK).ride(.27, .7, 1.15).be(Habit.CALM)), CHAMELEON(false, 10, 0, 0.12, 0.6f, 0.5f, t -> t.size(.5).tone(1.4).eats(() -> Items.SPIDER_EYE).be(Habit.CLIMB)),
		TURKEY(false, 14, 0, 0.24, 0.9f, 1.2f, t -> t.size(.5).tone(0.8).eats(() -> Items.WHEAT_SEEDS)), PHEASANT(false, 8, 0, 0.29, 0.6f, 0.8f, t -> t.size(.5).tone(1.1).eats(() -> Items.WHEAT_SEEDS)), SPARROW(false, true, 4, 0, 0.2, 0.35f, 0.35f, t -> t.size(.5).tone(1.9).eats(() -> Items.WHEAT_SEEDS)),
		BULLFINCH(false, true, 4, 0, 0.18, 0.35f, 0.4f, t -> t.size(.5).tone(1.7).eats(() -> Items.SWEET_BERRIES)), TITMOUSE(false, true, 4, 0, 0.2, 0.32f, 0.32f, t -> t.size(.5).tone(2).eats(() -> Items.WHEAT_SEEDS)), WOODPECKER(false, true, 6, 0, 0.19, 0.4f, 0.45f, t -> t.size(.5).tone(1.6).eats(() -> Items.SPIDER_EYE)),
		MAGPIE(false, true, 8, 0, 0.2, 0.5f, 0.5f, t -> t.size(.5).tone(1.2).eats(() -> Items.GOLD_NUGGET)), CROW(false, true, 8, 0, 0.2, 0.55f, 0.55f, t -> t.size(.5).tone(0.7).eats(() -> Items.CARROT)), BARN_OWL(false, true, 12, 0, 0.18, 0.6f, 0.7f, t -> t.size(.5).tone(0.8).eats(() -> Items.RABBIT)),
		SNOWY_OWL(false, true, 14, 0, 0.18, 0.7f, 0.8f, t -> t.size(.5).tone(0.7).eats(() -> Items.RABBIT)), EAGLE(false, true, 24, 0, 0.26, 0.9f, 0.9f, t -> t.size(.5).tone(0.6).eats(() -> Items.SALMON)), FALCON(false, true, 16, 0, 0.32, 0.55f, 0.6f, t -> t.size(.5).tone(0.9).eats(() -> Items.CHICKEN)),
		SEAGULL(false, true, 8, 0, 0.2, 0.6f, 0.6f, t -> t.size(.5).tone(1).eats(() -> Items.COD)), PELICAN(false, true, 16, 0, 0.16, 0.9f, 1.1f, t -> t.size(.5).tone(0.6).eats(() -> Items.COD)), TOUCAN(false, true, 10, 0, 0.18, 0.55f, 0.6f, t -> t.size(.5).tone(0.9).eats(() -> Items.MELON_SLICE)),
		MACAW(false, true, 10, 0, 0.2, 0.55f, 0.7f, t -> t.size(.5).tone(1).eats(() -> Items.MELON_SEEDS)), HUMMINGBIRD(false, true, 2, 0, 0.24, 0.25f, 0.25f, t -> t.size(.5).tone(2).eats(() -> Items.SUGAR)), KINGFISHER(false, true, 6, 0, 0.24, 0.4f, 0.4f, t -> t.size(.5).tone(1.6).eats(() -> Items.TROPICAL_FISH)),
		STORK(false, true, 16, 0, 0.17, 0.9f, 1.5f, t -> t.size(.5).tone(0.6).eats(() -> Items.COD)), CRANE(false, true, 16, 0, 0.17, 0.9f, 1.6f, t -> t.size(.5).tone(0.6).eats(() -> Items.WHEAT_SEEDS)), HERON(false, true, 14, 0, 0.17, 0.7f, 1.4f, t -> t.size(.5).tone(0.7).eats(() -> Items.SALMON)),
		SWAN(false, true, 18, 0, 0.17, 1f, 1.2f, t -> t.size(.5).tone(0.7).eats(() -> Items.KELP)), MALLARD(false, true, 8, 0, 0.2, 0.6f, 0.6f, t -> t.size(.5).tone(1).eats(() -> Items.WHEAT_SEEDS)), GOOSE(false, true, 16, 0, 0.18, 0.8f, 1f, t -> t.size(.5).tone(0.8).eats(() -> Items.WHEAT)),
		// ======== 1.9: deep time, and three lords
		VELOCIRAPTOR(true, 30, 8, .37, .9f, 1.5f, t -> t.size(.75).like("splitjaw", 1.5).wind(5).eats(() -> Items.BEEF).be(Habit.PACK, Habit.POUNCE)),
		DILOPHOSAURUS(true, 44, 8, .32, 1.1f, 1.9f, t -> t.size(.72).like("hoodsnake", .7).wind(7).touch(StatusEffects.POISON, 90, 1).eats(() -> Items.CHICKEN).be(Habit.SPIT)),
		SPINOSAURUS(true, 190, 15, .28, 2.4f, 3.4f, t -> t.size(1.05).like("cinderbull", .7).armor(8).wind(9).eats(() -> Items.SALMON).ride(.32, .6, 2.1).be(Habit.SLAM)),
		COMPSOGNATHUS(false, 10, 3, .38, .45f, .6f, t -> t.size(.55).like("gnawer", 1.9).wind(4).eats(() -> Items.CHICKEN).be(Habit.CALM, Habit.PACK, Habit.POUNCE)),
		PARASAUROLOPHUS(false, 70, 6, .30, 1.4f, 2.4f, t -> t.size(.85).like("moonstag", .5).wind(7).eats(() -> Items.MELON_SLICE).ride(.36, .75, 1.5).be(Habit.CALM)),
		TRICERATOPS(false, 150, 14, .25, 2.2f, 2.3f, t -> t.size(1.0).like("thornboar", .55).armor(10).wind(8).eats(() -> Items.WHEAT).ride(.30, .5, 1.6).be(Habit.CALM, Habit.SLAM)),
		STEGOSAURUS(false, 130, 12, .20, 2.0f, 2.4f, t -> t.size(.9).like("sporeback", .5).armor(8).wind(9).eats(() -> Items.FERN).be(Habit.CALM, Habit.THORNS)),
		ANKYLOSAURUS(false, 140, 16, .19, 2.2f, 1.5f, t -> t.size(.95).like("crystalback", .7).armor(20).wind(11).eats(() -> Items.BEETROOT).ride(.22, .4, 1.2).be(Habit.CALM, Habit.SLAM, Habit.THORNS)),
		BRACHIOSAURUS(false, 320, 18, .17, 3.4f, 5.4f, t -> t.size(1.15).like("sporeback", .32).armor(6).wind(13).eats(() -> Items.HAY_BLOCK).ride(.22, .4, 3.4).be(Habit.CALM, Habit.SLAM)),
		PTERANODON(false, true, 48, 7, .24, 1.6f, 1.2f, t -> t.size(.85).like("shrieker", .6).eats(() -> Items.COD).ride(.85, 0, 1.0).be(Habit.CALM)),
		SNOW_MOOSE(860, 17, .28, 2.6f, 4.9f, t -> t.like("moonstag", .35).armor(8).chills(160).size(1.15).aura(5, () -> ParticleTypes.SNOWFLAKE)), CROC_KING(920, 18, .27, 3.4f, 2.6f, t -> t.like("mawking", .7).armor(14).size(1.25)), TYRANT_REX(980, 21, .31, 3.0f, 4.8f, t -> t.like("cinderbull", .5).armor(10).size(1.35)),
		// ======== 1.10: bears, and everything that lives in the sea
		BROWN_BEAR(false, 56, 9, 0.3, 1.4f, 1.5f, t -> t.size(0.5).like("rotcow", .7).armor(4).wind(7).eats(() -> Items.SALMON).ride(.32, .7, 1.45).be(Habit.CALM)),
		BLACK_BEAR(false, 40, 7, 0.32, 1.2f, 1.3f, t -> t.size(0.5).like("rotcow", .85).wind(6).eats(() -> Items.SALMON).be(Habit.CALM, Habit.CLIMB)),
		WHITE_BEAR(false, 72, 11, 0.3, 1.6f, 1.7f, t -> t.size(0.52).like("rotcow", .6).armor(5).wind(7).eats(() -> Items.SALMON).ride(.33, .7, 1.65).be(Habit.CALM, Habit.POUNCE)),
		ORCA(false, 90, 12, 0.34, 2.0f, 1.6f, t -> t.size(0.56).pitch(0).eats(() -> Items.SALMON).armor(4).ride(.62, .5, 1.35).be(Habit.SWIM, Habit.CALM, Habit.PACK)),
		HUMPBACK(false, 220, 10, 0.2, 3.6f, 3.0f, t -> t.size(0.72).pitch(0).eats(() -> Items.KELP).armor(6).be(Habit.SWIM, Habit.CALM)),
		SPERM_WHALE(false, 240, 14, 0.2, 3.4f, 3.0f, t -> t.size(0.7).pitch(0).eats(() -> Items.INK_SAC).armor(8).be(Habit.SWIM, Habit.CALM)),
		NARWHAL(false, 60, 8, 0.28, 1.5f, 1.3f, t -> t.size(0.55).pitch(0).eats(() -> Items.COD).be(Habit.SWIM, Habit.CALM)),
		GREAT_WHITE(true, 80, 12, 0.36, 2.0f, 1.6f, t -> t.size(0.56).pitch(0).eats(() -> Items.SALMON).armor(4).wind(6).touch(StatusEffects.SLOWNESS, 40, 1).be(Habit.SWIM, Habit.PACK)),
		TIGER_SHARK(true, 64, 10, 0.38, 1.8f, 1.4f, t -> t.size(0.54).pitch(0).eats(() -> Items.SALMON).wind(6).touch(StatusEffects.SLOWNESS, 40, 1).be(Habit.SWIM, Habit.PACK)),
		HAMMERHEAD(true, 56, 9, 0.38, 1.7f, 1.3f, t -> t.size(0.54).pitch(0).eats(() -> Items.COD).wind(6).be(Habit.SWIM, Habit.PACK)),
		WHALE_SHARK(false, 180, 0, 0.18, 3.2f, 2.2f, t -> t.size(0.66).pitch(0).eats(() -> Items.KELP).armor(6).be(Habit.SWIM, Habit.CALM)),
		SWORDFISH(false, 30, 8, 0.46, 1.1f, 0.8f, t -> t.size(0.5).pitch(0).eats(() -> Items.COD).be(Habit.SWIM, Habit.CALM)),
		TUNA(false, 14, 0, 0.42, 0.9f, 0.7f, t -> t.size(0.5).pitch(0).eats(() -> Items.COD).be(Habit.SWIM, Habit.SHY)),
		BARRACUDA(false, 14, 5, 0.44, 0.9f, 0.5f, t -> t.size(0.5).pitch(0).eats(() -> Items.COD).be(Habit.SWIM, Habit.CALM, Habit.PACK)),
		LIONFISH(false, 8, 2, 0.16, 0.7f, 0.7f, t -> t.size(0.5).pitch(0).eats(() -> Items.COD).touch(StatusEffects.POISON, 80, 0).be(Habit.CALM, Habit.SWIM, Habit.THORNS)),
		CLOWNFISH(false, 3, 0, 0.22, 0.4f, 0.4f, t -> t.size(0.5).pitch(0).eats(() -> Items.KELP).be(Habit.SWIM, Habit.SHY)),
		PARROTFISH(false, 6, 0, 0.24, 0.6f, 0.6f, t -> t.size(0.5).pitch(0).eats(() -> Items.KELP).be(Habit.SWIM, Habit.SHY)),
		BLUE_TANG(false, 4, 0, 0.24, 0.5f, 0.5f, t -> t.size(0.5).pitch(0).eats(() -> Items.KELP).be(Habit.SWIM, Habit.SHY)),
		MOORISH_IDOL(false, 4, 0, 0.22, 0.45f, 0.6f, t -> t.size(0.5).pitch(0).eats(() -> Items.KELP).be(Habit.SWIM, Habit.SHY)),
		PIRANHA(true, 8, 4, 0.4, 0.45f, 0.45f, t -> t.size(0.5).pitch(0).eats(() -> Items.BEEF).wind(3).be(Habit.SWIM, Habit.PACK, Habit.LEECH)),
		CATFISH(false, 22, 4, 0.22, 1.0f, 0.7f, t -> t.size(0.5).pitch(0).eats(() -> Items.COD).be(Habit.SWIM, Habit.CALM)),
		SUNFISH(false, 40, 0, 0.14, 1.2f, 1.7f, t -> t.size(0.55).pitch(0).eats(() -> Items.KELP).be(Habit.SWIM, Habit.SHY)),
		ANGLERFISH(true, 30, 8, 0.2, 0.9f, 0.9f, t -> t.size(0.6).pitch(0).eats(() -> Items.COD).wind(6).touch(StatusEffects.DARKNESS, 60, 0).aura(18, () -> ParticleTypes.GLOW).be(Habit.SWIM, Habit.PACK)),
		MANTA(false, 60, 0, 0.22, 2.6f, 0.7f, t -> t.size(0.62).pitch(0).eats(() -> Items.KELP).ride(.44, .5, .5).be(Habit.SWIM, Habit.SHY)),
		STINGRAY(false, 18, 5, 0.2, 1.2f, 0.4f, t -> t.size(0.5).pitch(0).eats(() -> Items.COD).touch(StatusEffects.POISON, 100, 1).be(Habit.SWIM, Habit.CALM)),
		SEAL(false, 24, 3, 0.2, 1.0f, 0.8f, t -> t.size(0.5).tone(1.2).eats(() -> Items.COD).be(Habit.CALM)),
		WALRUS(false, 60, 8, 0.16, 1.6f, 1.4f, t -> t.size(0.5).like("rotcow", .8).armor(6).eats(() -> Items.COD).be(Habit.CALM)),
		OCTOPUS(false, 22, 4, 0.24, 0.9f, 0.9f, t -> t.size(0.5).pitch(0).eats(() -> Items.COD).touch(StatusEffects.BLINDNESS, 60, 0).be(Habit.SWIM, Habit.CALM, Habit.GRAB)),
		GIANT_SQUID(true, 90, 10, 0.26, 1.8f, 2.2f, t -> t.size(0.62).pitch(0).eats(() -> Items.SALMON).wind(7).touch(StatusEffects.BLINDNESS, 60, 0).be(Habit.SWIM, Habit.PACK)),
		JELLYFISH(false, 8, 3, 0.08, 0.8f, 1.2f, t -> t.size(0.4).pitch(0).eats(() -> Items.KELP).touch(StatusEffects.POISON, 100, 0).aura(30, () -> ParticleTypes.GLOW).be(Habit.SWIM, Habit.THORNS)),
		SEAHORSE(false, 3, 0, 0.1, 0.35f, 0.6f, t -> t.size(0.5).pitch(0).eats(() -> Items.KELP).be(Habit.SWIM, Habit.SHY)),
		MEGALODON(1100, 22, .34, 3.6f, 3.4f, t -> t.like("mawking", .5).armor(12).size(.62).be(Habit.SWIM)), KRAKEN(1200, 21, .20, 4.6f, 4.8f, t -> t.like("mirelurk", .4).armor(10).size(1.3).be(Habit.SWIM)),
		/** One arm of it, through the planks: cut it and the whole beast feels it. */
		KRAKEN_ARM(true, 45, 12, 0, 1.1f, 4.2f, t -> t.like("squid", .8).armor(4).wind(12)),
		/** It has chosen somebody. See Nemesis. */
		HUNTER(true, 120, 9, .34, 2.0f, 1.5f, t -> t.size(1.5).pitch(.55).armor(6).wind(7).touch(StatusEffects.SLOWNESS, 50, 1).be(Habit.CLIMB, Habit.POUNCE)),
		/** What goes by where no light comes. */
		ABYSSAL(true, 130, 14, .34, 2.6f, 1.9f, t -> t.size(.62).pitch(0).armor(6).wind(8).touch(StatusEffects.DARKNESS, 100, 0).be(Habit.SWIM)),
		/** The crew of the ship that has no shore. See GhostShip. */
		DECKHAND(true, 34, 6, .29, .8f, 2.3f, t -> t.size(1).pitch(.6).armor(4).touch(StatusEffects.MINING_FATIGUE, 80, 0)), GHOST_CAPTAIN(true, 170, 12, .30, .9f, 2.6f, t -> t.size(1.25).pitch(.45).armor(12).wind(8).touch(StatusEffects.WITHER, 60, 0)),
		/** They stand guard over the great towns. See Banner. */
		IRON_COLOSSUS(false, 320, 19, .23, 2.2f, 4.5f, t -> t.wind(12).armor(12)), SAND_GUARDIAN(false, 280, 17, .24, 2.3f, 4.8f, t -> t.wind(12).armor(10).touch(StatusEffects.SLOWNESS, 60, 1).touch(StatusEffects.BLINDNESS, 40, 0)),
		SNOW_TITAN(false, 260, 16, .22, 2.4f, 4.7f, t -> t.wind(12).armor(4).chills(200).touch(StatusEffects.SLOWNESS, 100, 2)), COPPER_SENTINEL(false, 260, 15, .26, 2.0f, 4.8f, t -> t.wind(12).armor(8)),
		/** The Black Banner. */
		SHIELDBEARER(true, 46, 8, .27, .9f, 2.3f, t -> t.wind(8).armor(8)), BOLTSMAN(true, 30, 7, .28, .7f, 2.3f, t -> t.wind(11).armor(2).be(Habit.VIAL)), FIREBRAND(true, 32, 7, .29, .8f, 2.3f, t -> t.wind(12).burns(3).fireproof().be(Habit.VIAL)), SILKCALLER(true, 38, 6, .25, .8f, 2.6f, t -> t.wind(8).be(Habit.WEB)),
		AXE_CAPTAIN(280, 14, .28, 1.3f, 3.0f, t -> t.like("chitinknight", .9).armor(12)), CROW_CAPTAIN(230, 12, .30, 1.1f, 3.2f, t -> t.like("puppeteer", .8).armor(6)), NOOSE_CAPTAIN(250, 13, .28, 1.1f, 3.4f, t -> t.like("gravewarden", 1.2).armor(8)),
		SIEGEBREAKER(850, 20, .27, 3.6f, 4.6f, t -> t.like("mawking", .55).armor(14)), CHAINED_KING(1100, 19, .27, 3.0f, 5.0f, t -> t.like("gravewarden", .55).armor(12)),
		/** the islands and the hall at the end of the thread */
		KEEPER(700, 18, .27, 1.7f, 4.4f, t -> t.like("ashlich", .8).armor(9)), WRECKBACK(1000, 20, .26, 4.6f, 4.6f, t -> t.like("mawking", .6).armor(16)), FATEWEAVER(1900, 23, .29, 3.8f, 6.4f, t -> t.like("mawking", 1.2).armor(12)),
		FALSEFACE(true, 64, 9, .345, .8f, 1.95f, t -> t.like("riftwalker", .7).armor(4).wind(7).touch(StatusEffects.SLOWNESS, 30, 0).be(Habit.CLIMB)),
		// 1.20
		FUR_SEAL(false, 28, 5, .24, 1.1f, 1.1f, t -> t.size(.5).tone(1.35).eats(() -> Items.COD).be(Habit.CALM)), LEOPARD_SEAL(true, 56, 10, .24, 1.5f, 1.0f, t -> t.size(.5).tone(.7).armor(4).eats(() -> Items.COD).wind(6).touch(StatusEffects.SLOWNESS, 40, 1)),
		ELEPHANT_SEAL(false, 130, 13, .15, 2.4f, 1.9f, t -> t.size(.5).tone(.5).armor(8).eats(() -> Items.COD).be(Habit.CALM)), SEA_COW(false, 80, 0, .14, 1.8f, 1.4f, t -> t.size(.5).pitch(0).eats(() -> Items.KELP).be(Habit.SWIM, Habit.SHY)),
		// 2.5: the mutants, their kings, the lords of the arc; what they do is in Titans
		MUTANTZOMBIE(480, 15, 0.29, 3.8f, 10.6f, t -> t.like("butcher", 0.62).armor(6).size(1.174)),
		MUTANTSKELETON(420, 13, 0.3, 3.3f, 11.3f, t -> t.like("headsman", 0.8).armor(8).size(1.065)),
		SKELETONKING(950, 19, 0.28, 4.5f, 14.5f, t -> t.like("gravewarden", 0.6).armor(12).size(1.161)),
		MUTANTCREEPER(440, 14, 0.27, 4.3f, 10.4f, t -> t.like("rottree", 0.9).armor(6).size(1.391)),
		CREEPERKING(900, 18, 0.27, 5.3f, 13.7f, t -> t.like("rottree", 0.7).armor(12).size(1.334)),
		MUTANTENDER(520, 16, 0.33, 3.6f, 12.8f, t -> t.like("voidherald", 0.7).armor(6).size(1.287)),
		ENDERKING(1100, 20, 0.29, 4.6f, 15.7f, t -> t.like("voidherald", 0.55).armor(12).size(1.207)),
		MUTANTRAIDER(700, 17, 0.28, 4.6f, 11.0f, t -> t.like("axe_captain", 0.65).armor(14).size(1.039)),
		WYRM(1500, 24, 0.3, 5.5f, 16.5f, t -> t.like("chitinknight", 0.55).armor(16).size(2.076)),
		GREATKNIGHT(1150, 19, 0.29, 4.6f, 13.9f, t -> t.like("mirrorknight", 0.7).armor(16).size(1.511)),
		STOCKGIANT(620, 18, 0.25, 5.4f, 10.5f, t -> t.like("icegiant", 0.8).armor(10).size(1.283)),
		SCARABLORD(1200, 20, 0.28, 5.0f, 13.5f, t -> t.like("pharaoh", 0.65).armor(16).size(1.393)),
		GOLDFACE(1250, 21, 0.24, 6.2f, 12.9f, t -> t.like("icegiant", 0.55).armor(18).size(1.321)),
		TOWERKEEPER(1050, 18, 0.27, 4.4f, 13.3f, t -> t.like("keeper", 0.9).armor(10).size(1.13)),
		GOBLINSHAMAN(460, 12, 0.28, 3.5f, 7.6f, t -> t.like("puppeteer", 1.1).armor(5).size(1.08)),
		DREAMFLOWER(900, 16, 0.02, 4.8f, 12.7f, t -> t.like("mirequeen", 0.8).armor(6).size(1.274)),
		SNOWAPE(640, 17, 0.3, 5.6f, 10.3f, t -> t.like("jungle_king", 0.85).armor(8).size(1.356)),
		HOLLOWSNOWMAN(480, 13, 0.22, 4.5f, 9.4f, t -> t.like("puppeteer", 0.75).armor(6).size(1.233)),
		RUBYCRAB(520, 15, 0.27, 6.4f, 4.8f, t -> t.like("wreckback", 1.1).armor(14).size(1.436)),
		DIAMONDCRAB(640, 16, 0.25, 6.7f, 5.5f, t -> t.like("wreckback", 0.95).armor(18).size(1.357)),
		GOLDCRAB(700, 17, 0.25, 6.7f, 5.8f, t -> t.like("wreckback", 0.8).armor(16).size(1.322)),
		MUTANTBLAZE(520, 15, 0.3, 3.8f, 10.1f, t -> t.like("cinderbull", 1).armor(8).size(1.033).fireproof()),
		BLAZEKING(1050, 20, 0.29, 4.9f, 13.9f, t -> t.like("pyremarshal", 0.75).armor(12).size(1.177).fireproof()),
		PIGLINKING(1150, 22, 0.28, 5.6f, 13.2f, t -> t.like("butcher", 0.8).armor(14).size(1.21).fireproof()),
		SATAN(2400, 27, 0.3, 6.8f, 17.5f, t -> t.like("chained_king", 0.6).armor(16).size(1.456).fireproof()),
		MUTANTANGEL(500, 15, 0.31, 3.6f, 11.3f, t -> t.like("bride", 1.1).armor(8).size(1.26)),
		ARCHANGEL(1100, 21, 0.3, 4.6f, 14.7f, t -> t.like("mirrorknight", 0.9).armor(16).size(1.44)),
		SERAPH(1300, 21, 0.29, 5.9f, 14.1f, t -> t.like("organist", 1.1).armor(12).size(1.63)),
		SKYLORD(2600, 27, 0.27, 6.0f, 18.0f, t -> t.like("organist", 0.7).armor(16).size(1.02)),
		ABYSSLORD(2100, 25, 0.28, 6.7f, 16.8f, t -> t.like("tidelord", 0.55).armor(14).size(1.694)),
		ISLEKAIJU(2200, 26, 0.24, 8.1f, 10.8f, t -> t.like("kraken", 0.6).armor(18).size(1.349)),
		ENDDRAGON(2200, 26, 0.31, 7.2f, 10.5f, t -> t.like("hydra", 0.6).armor(14).size(1.164)),
		// the people of the goblin village
		GOBLINGUARD(false, 34, 6, .29, .8f, 1.9f, t -> t.like("gnawer", 1.1).armor(6).wind(9).size(.42).be(Habit.CALM, Habit.PACK)), GOBLINHUNTER(false, 24, 5, .30, .7f, 1.8f, t -> t.like("gnawer", 1.2).armor(2).wind(12).size(.4).be(Habit.CALM, Habit.PACK, Habit.VIAL)),
		GOBLINCOOK(false, 26, 4, .25, .8f, 1.8f, t -> t.like("gnawer", .9).wind(8).size(.42).be(Habit.CALM)), GOBLINELDER(false, 22, 3, .20, .7f, 1.6f, t -> t.like("gnawer", .8).wind(8).size(.4).be(Habit.CALM)), GOBLINCUB(false, 10, 1, .33, .5f, 1.0f, t -> t.like("gnawer", 1.7).wind(8).size(.25).be(Habit.CALM)),
		// the people of heaven
		ANGELGUARD(false, 80, 9, .30, .8f, 2.5f, t -> t.like("bride", 1.5).armor(12).wind(10).size(.44).be(Habit.CALM, Habit.PACK)), ANGEL(false, 46, 4, .27, .7f, 2.4f, t -> t.like("bride", 1.7).armor(4).wind(9).size(.42).be(Habit.CALM, Habit.PACK)), CHERUB(false, 20, 2, .33, .6f, 1.2f, t -> t.like("bride", 2).wind(9).size(.33).be(Habit.CALM)),
		// 2.7: of two parents, and what is pushed against a wall
		SMOKE_CAT(false, 18, 4, .31, 0.65f, 0.75f, t -> t.size(0.88).tone(0.9).wind(4).eats(() -> Items.COD).be(Habit.CALM, Habit.POUNCE)),
		MARBLE_CAT(false, 16, 4, .31, 0.6f, 0.72f, t -> t.size(0.88).tone(1.05).wind(4).eats(() -> Items.COD).be(Habit.CALM, Habit.POUNCE)),
		SUNSET_CAT(false, 16, 4, .31, 0.62f, 0.72f, t -> t.size(0.88).tone(1).wind(4).eats(() -> Items.COD).be(Habit.CALM, Habit.POUNCE)),
		SNOWLYNX_CAT(false, 22, 4, .31, 0.72f, 0.85f, t -> t.size(0.88).tone(0.8).wind(4).eats(() -> Items.COD).be(Habit.CALM, Habit.POUNCE)),
		LEOPARD_CAT(false, 20, 4, .31, 0.65f, 0.75f, t -> t.size(0.88).tone(0.9).wind(4).eats(() -> Items.COD).be(Habit.CALM, Habit.POUNCE)),
		NIGHT_CAT(false, 18, 4, .31, 0.6f, 0.72f, t -> t.size(0.88).tone(1.1).wind(4).eats(() -> Items.COD).be(Habit.CALM, Habit.POUNCE)),
		WHITE_SEAL(false, 24, 0, .22, 1f, .8f, t -> t.size(.5).tone(1.3).eats(() -> Items.COD).be(Habit.CALM)), LIGER(false, 90, 14, .33, 1.5f, 1.7f, t -> t.tone(.7).armor(5).wind(6).eats(() -> Items.BEEF).ride(.39, .9, 1.42).be(Habit.CALM, Habit.POUNCE)),
		SIEGE_RAM(false, 340, 30, .20, 2.4f, 2.5f, t -> t.pitch(0).armor(14).ride(.24, .2, 1.15).be(Habit.CALM)), SIEGE_BALLISTA(false, 220, 26, .20, 2.4f, 2.1f, t -> t.pitch(0).armor(10).ride(.22, .2, 1.15).be(Habit.CALM)), SIEGE_CATAPULT(false, 240, 34, .18, 2.5f, 2.4f, t -> t.pitch(0).armor(10).ride(.19, .2, 1.15).be(Habit.CALM)),
		// 3.0: the machine that digs, the giants of the kingdoms, those of the Abyss and of the drowned city
		DRILL_CAR(false, 300, 18, .20, 2.4f, 2.6f, t -> t.pitch(0).armor(16).fireproof().ride(.21, .2, 1.3).be(Habit.CALM)),
		ROYAL_GOLEM(false, 640, 25, .25, 3.3f, 7.2f, t -> t.pitch(.6).size(1.25).wind(12).armor(18)), OBSIDIAN_GOLEM(false, 560, 27, .22, 3.5f, 6.2f, t -> t.pitch(.6).size(1.2).wind(13).armor(20)), MOSS_GOLEM(false, 600, 22, .21, 3.8f, 6.6f, t -> t.pitch(.6).size(1.2).wind(13).armor(14)),
		IMP(true, 22, 6, .33, .7f, 1.5f, t -> t.like("gnawer", 1.5).size(.85).wind(6).fireproof().burns(3).be(Habit.POUNCE, Habit.PACK)), DEVIL(420, 17, .27, 1.7f, 5.2f, t -> t.like("hellhound", .55).armor(14).size(1.15).fireproof().burns(5).aura(6, () -> ParticleTypes.FLAME)),
		TRITON(false, 70, 10, .28, .9f, 2.7f, t -> t.like("mirelurk", .8).size(.9).armor(12).wind(9).be(Habit.CALM, Habit.PACK)), LAVA_WHALE(false, 380, 16, .2, 5.4f, 4.6f, t -> t.pitch(0).size(1.35).armor(12).fireproof().be(Habit.CALM));

		public boolean goblin() { return ordinal() >= GOBLINGUARD.ordinal() && ordinal() <= GOBLINCUB.ordinal(); }
		public boolean angel() { return ordinal() >= ANGELGUARD.ordinal() && ordinal() <= CHERUB.ordinal(); }
		/** One of the great guards. */
		public boolean golem() { return ordinal() >= IRON_COLOSSUS.ordinal() && ordinal() <= COPPER_SENTINEL.ordinal() || ordinal() >= ROYAL_GOLEM.ordinal() && ordinal() <= MOSS_GOLEM.ordinal(); }
		/** Marches under the Black Banner. */
		public boolean banner() { return ordinal() >= SHIELDBEARER.ordinal() && ordinal() <= CHAINED_KING.ordinal(); }

		/** Whom the sea keeps: they come and go with it. */
		public boolean sea() { return ordinal() >= ORCA.ordinal() && ordinal() <= SEAHORSE.ordinal() && this != SEAL && this != WALRUS || this == ABYSSAL || this == SEA_COW; }
		/** At home in the water and on the shore: an hour of this, an hour of that. */
		public boolean hauls() { return switch (this) { case SEAL, WHITE_SEAL, WALRUS, FUR_SEAL, LEOPARD_SEAL, ELEPHANT_SEAL -> true; default -> false; }; }
		/** Carries a chest on its back. */
		public boolean porter() { return this == BROWN_BEAR || this == BLACK_BEAR || this == WHITE_BEAR || this == ELEPHANT || this == GIANT_TORTOISE; }
		public boolean fish() { return sea() && !hostile && height < .75f && this != MANTA && this != STINGRAY; }
		public final boolean hostile, flies, mini;
		public final double health, damage, speed;
		public final float width, height;
		Species(boolean hostile, boolean flies, double health, double damage, double speed, float width, float height) { this(hostile, flies, false, health, damage, speed, width, height); }
		Species(double health, double damage, double speed, float width, float height) { this(true, false, true, health, damage, speed, width, height); }
		Species(boolean hostile, boolean flies, boolean mini, double health, double damage, double speed, float width, float height) { this.hostile = hostile; this.flies = flies; this.mini = mini; this.health = health; this.damage = damage; this.speed = speed; this.width = width; this.height = height; }
		private Traits traits;
		Species(boolean hostile, double health, double damage, double speed, float width, float height, java.util.function.Consumer<Traits> t) { this(hostile, false, false, health, damage, speed, width, height); traits = Traits.of(t); }
		Species(boolean hostile, boolean flies, double health, double damage, double speed, float width, float height, java.util.function.Consumer<Traits> t) { this(hostile, flies, false, health, damage, speed, width, height); traits = Traits.of(t); }
		Species(double health, double damage, double speed, float width, float height, java.util.function.Consumer<Traits> t) { this(true, false, true, health, damage, speed, width, height); traits = Traits.of(t); }
		/** null for the first generation, whose habits are written out below. */
		public Traits traits() { return traits; }
		public boolean is(Traits.Habit h) { return traits != null && traits.is(h); }
		public float size() { return traits == null ? 1 : traits.size; }
		/** Whose throat it borrows; null: the voice of an ordinary spider. */
		public String voice() { return traits == null ? id() : traits.voice; }
		public boolean arachnid() { return name().endsWith("_SPIDER") || this == HARVESTMAN || this == KARAKURT || this == BLOODTICK || this == SEASPIDER; }
		public boolean folk() { return ordinal() >= SPINNER.ordinal() && ordinal() <= SPOREHERMIT.ordinal(); }
		public boolean fireproof() { if (traits != null) return traits.fireproof; return this == EMBERTORT || this == EMBERLING || this == CINDERBULL; }
		public double armor() { if (traits != null) return traits.armor; return switch (this) { case EMBERTORT, CRYSTALBACK -> 12; case CHITINKNIGHT -> 14; case SKULLCRAB, CINDERBULL -> 9; case MIMIC, GRAVEWARDEN, MIREQUEEN -> 5; default -> 0; }; }
		/** Ticks between the start of the swing and the blow, 0: the old way, at once. */
		public int windup() { if (traits != null) return traits.windup; return switch (this) { case BONEHOUND, MIRELURK, SPOREBACK, SILKWORM, MOONSTAG, VOIDRAY, GLOWSNAIL, DRIFTER -> 0; case CRYSTALBACK -> 12; case RIFTWALKER, MARIONETTE -> 10; case GNAWER -> 5; case WEBPRIEST -> 14; default -> 8; }; }
		/** What it takes from your hand, null: it cannot be tamed. */
		public net.minecraft.item.Item food() {
			if (traits != null) return traits.food == null ? null : traits.food.get();
			return switch (this) {
				case THORNBOAR -> Content.PLUMPHELM.asItem(); case MOONSTAG -> Content.MOON_BELLS.asItem(); case EMBERTORT -> Content.EMBER_BLOOM.asItem(); case VOIDRAY -> Items.CHORUS_FRUIT; case SPINEBILL -> Items.SPIDER_EYE; case CRYSTALBACK -> Items.AMETHYST_SHARD;
				case BONEHOUND -> Items.BONE; case SPOREBACK -> Items.RED_MUSHROOM; case SKULLCRAB -> Content.FANG; case HOODSNAKE -> Content.VENOM_GLAND; case GLOWSNAIL -> Items.BROWN_MUSHROOM; case DRIFTER -> Content.PEARL_BUBBLE; default -> null;
			};
		}
		public boolean mount() { if (traits != null) return traits.mount; return switch (this) { case THORNBOAR, MOONSTAG, EMBERTORT, VOIDRAY, SPINEBILL, CRYSTALBACK, SPOREBACK -> true; default -> false; }; }
		float saddled() { if (traits != null) return traits.ride; return switch (this) { case THORNBOAR -> .30f; case MOONSTAG -> .34f; case EMBERTORT -> .20f; case SPINEBILL -> .36f; case CRYSTALBACK -> .24f; default -> .26f; }; }
		float leap() { if (traits != null) return traits.leap; return switch (this) { case MOONSTAG -> 1.05f; case SPINEBILL -> .85f; case EMBERTORT, CRYSTALBACK -> .45f; default -> .62f; }; }
		/** A cat, whatever its size. */
		public boolean cat() { return ordinal() >= TABBY_CAT.ordinal() && ordinal() <= SPIDER_CAT.ordinal() || ordinal() >= SMOKE_CAT.ordinal() && ordinal() <= NIGHT_CAT.ordinal(); }
		/** Small and friendly enough to be carried in one's arms. */
		public boolean lap() { return cat() || this == LION_CUB || this == RED_PANDA || this == HEDGEHOG || this == MACAQUE || this == SOOTCAT || this == OWLCAT || switch (this) { case RACCOON, OTTER, SQUIRREL, SKUNK, MEERKAT, LEMUR, KOALA, CHAMELEON -> true; default -> false; }; }
		/** Goes on one's arms: every friend that is small enough and nobody's saddle beast. */
		public boolean carried() { return lap() || this == SEAL || this == WHITE_SEAL || this == FUR_SEAL || !hostile && !mini && !exo() && !mount() && !folk() && !golem() && !sea() && food() != null && width <= .95f && height <= 1.1f; }
		/** One that folds its wings and sits down. */
		public boolean bird() { return ordinal() >= SPARROW.ordinal() && ordinal() <= GOOSE.ordinal(); }
		boolean floats() { return switch (this) { case SWAN, MALLARD, GOOSE, PELICAN, SEAGULL -> true; default -> false; }; }
		/** How near it lets a stranger come before it loses its temper, squared; 0: it never does. */
		double temper() { return switch (this) { case TRICERATOPS, ANKYLOSAURUS -> 9; case CROCODILE, LIONESS -> 49; case TIGER -> 64; case LION, SNOW_LEOPARD, ANACONDA -> 30; case RHINO, HIPPO -> 20; case GORILLA -> 8; default -> 0; }; }
		/** A voice made for it, and how high: null for all the others. */
		String own() { return switch (this) { case BROWN_BEAR, BLACK_BEAR, WHITE_BEAR -> "bear"; case LION, LIONESS, TIGER, SNOW_LEOPARD -> "bigcat"; case ELEPHANT, RHINO -> "tusker"; case GORILLA -> "ape"; case SEAL, FUR_SEAL, LEOPARD_SEAL -> "seal"; case WALRUS, ELEPHANT_SEAL -> "walrus"; case SEA_COW -> "whale"; case ORCA, NARWHAL -> "orca"; case HUMPBACK -> "whale"; case SPERM_WHALE -> "sperm";
			case GREAT_WHITE, TIGER_SHARK, HAMMERHEAD, WHALE_SHARK -> "shark"; case OCTOPUS, GIANT_SQUID, KRAKEN_ARM -> "squid"; case VELOCIRAPTOR, COMPSOGNATHUS, DILOPHOSAURUS, PTERANODON -> "raptor"; case TRICERATOPS, STEGOSAURUS, ANKYLOSAURUS, HIPPO, BISON -> "horned"; case BRACHIOSAURUS, PARASAUROLOPHUS -> "longneck"; case CROCODILE, KOMODO, SPINOSAURUS -> "croc";
			case ABYSSAL -> "whale"; case MEGALODON -> "megalodon"; case KRAKEN -> "kraken"; case TYRANT_REX -> "tyrant"; case CROC_KING -> "nileking"; case SNOW_MOOSE -> "wintermoose"; default -> lord() ? id() : sea() ? "fish" : null; }; }
		/** Has recordings of its own: calls, a cry, a last breath, a roar and the sound of its blow. */
		boolean lord() { return ordinal() >= MUTANTZOMBIE.ordinal() && ordinal() <= ENDDRAGON.ordinal() || switch (this) { case DEVIL, BUTCHER, BRIDE, HEADSMAN, ASHLICH, CLOCKMAKER, MOTHQUEEN, ICEGIANT, HYDRA, MIRRORKNIGHT, ROTTREE, VOIDHERALD, ORGANIST, PHARAOH, SWARMQUEEN, TIDELORD, DEADLAMP, ELDERPEDE, PYREMARSHAL, JUNGLE_KING, TITANOBOA, AXE_CAPTAIN, CROW_CAPTAIN, NOOSE_CAPTAIN, SIEGEBREAKER, CHAINED_KING, PROGENITOR, KEEPER, WRECKBACK, FATEWEAVER -> true; default -> false; }; }
		float key() { return switch (this) { case GOBLINGUARD -> 1.25f; case GOBLINHUNTER -> 1.4f; case GOBLINCOOK -> 1.15f; case GOBLINELDER -> .95f; case GOBLINCUB -> 1.9f; case ANGELGUARD -> .7f; case ANGEL -> .85f; case CHERUB -> 1.35f; case FALSEFACE -> .6f; case FUR_SEAL -> 1.3f; case LEOPARD_SEAL, ELEPHANT_SEAL -> .7f; case SEA_COW -> 1.8f; case BLACK_BEAR -> 1.15f; case WHITE_BEAR -> .88f; case ABYSSAL -> .5f; case LIONESS -> 1.1f; case TIGER -> .95f; case SNOW_LEOPARD -> 1.35f; case RHINO -> .72f; case NARWHAL -> 1.35f; case TIGER_SHARK -> 1.1f; case HAMMERHEAD -> 1.2f; case WHALE_SHARK -> .7f; case GIANT_SQUID -> .75f; case OCTOPUS -> 1.3f; case COMPSOGNATHUS -> 1.7f; case DILOPHOSAURUS -> .85f; case PTERANODON -> 1.2f;
			case STEGOSAURUS -> .85f; case ANKYLOSAURUS -> .78f; case PARASAUROLOPHUS -> 1.45f; case KOMODO -> 1.35f; case SPINOSAURUS -> .8f; default -> 1; }; }
		/** What it does besides biting. */
		public Feat feat() { return switch (this) { case BISON, RHINO, MOOSE, TRICERATOPS, REINDEER, ELEPHANT, OKAPI -> Feat.GORE; case BROWN_BEAR, BLACK_BEAR, WHITE_BEAR, LION, LIONESS, TIGER, GORILLA, SNOW_LEOPARD, HYENA, WALRUS, ELEPHANT_SEAL, LEOPARD_SEAL, HUNTER -> Feat.MAUL; case ANKYLOSAURUS, STEGOSAURUS, CROCODILE, KOMODO, BRACHIOSAURUS, SPINOSAURUS -> Feat.TAIL;
			case GREAT_WHITE, TIGER_SHARK, HAMMERHEAD, ORCA, NARWHAL, SWORDFISH, BARRACUDA, ABYSSAL -> Feat.DASH; case SPERM_WHALE, HUMPBACK -> Feat.SONIC; case OCTOPUS, GIANT_SQUID -> Feat.INK; default -> null; }; }
		/** Throats the game itself has. */
		SoundEvent[] throat() {
			if (cat()) return this == NEKOMATA || this == GHOST_CAT ? new SoundEvent[] {SoundEvents.ENTITY_CAT_STRAY_AMBIENT, SoundEvents.ENTITY_CAT_HISS, SoundEvents.ENTITY_CAT_DEATH} : new SoundEvent[] {SoundEvents.ENTITY_CAT_AMBIENT, SoundEvents.ENTITY_CAT_HURT, SoundEvents.ENTITY_CAT_DEATH};
			if (goblin()) return new SoundEvent[] {SoundEvents.ENTITY_PIGLIN_AMBIENT, SoundEvents.ENTITY_PIGLIN_HURT, SoundEvents.ENTITY_PIGLIN_DEATH};
			if (angel()) return new SoundEvent[] {SoundEvents.ENTITY_ALLAY_AMBIENT_WITHOUT_ITEM, SoundEvents.ENTITY_ALLAY_HURT, SoundEvents.ENTITY_ALLAY_DEATH};
			if (golem()) return new SoundEvent[] {SoundEvents.ENTITY_IRON_GOLEM_STEP, SoundEvents.ENTITY_IRON_GOLEM_HURT, SoundEvents.ENTITY_IRON_GOLEM_DEATH};
			return switch (this) {
				case SHIELDBEARER, AXE_CAPTAIN, NOOSE_CAPTAIN -> new SoundEvent[] {SoundEvents.ENTITY_VINDICATOR_AMBIENT, SoundEvents.ENTITY_VINDICATOR_HURT, SoundEvents.ENTITY_VINDICATOR_DEATH}; case BOLTSMAN, FIREBRAND, CROW_CAPTAIN -> new SoundEvent[] {SoundEvents.ENTITY_PILLAGER_AMBIENT, SoundEvents.ENTITY_PILLAGER_HURT, SoundEvents.ENTITY_PILLAGER_DEATH};
				case SILKCALLER -> new SoundEvent[] {SoundEvents.ENTITY_EVOKER_AMBIENT, SoundEvents.ENTITY_EVOKER_HURT, SoundEvents.ENTITY_EVOKER_DEATH}; case SIEGEBREAKER -> new SoundEvent[] {SoundEvents.ENTITY_RAVAGER_AMBIENT, SoundEvents.ENTITY_RAVAGER_HURT, SoundEvents.ENTITY_RAVAGER_DEATH};
				case LION_CUB -> new SoundEvent[] {SoundEvents.ENTITY_OCELOT_AMBIENT, SoundEvents.ENTITY_OCELOT_HURT, SoundEvents.ENTITY_OCELOT_DEATH}; case LION, LIONESS, TIGER -> new SoundEvent[] {SoundEvents.ENTITY_POLAR_BEAR_AMBIENT, SoundEvents.ENTITY_POLAR_BEAR_HURT, SoundEvents.ENTITY_POLAR_BEAR_DEATH};
				case ELEPHANT, RHINO -> new SoundEvent[] {SoundEvents.ENTITY_RAVAGER_AMBIENT, SoundEvents.ENTITY_RAVAGER_HURT, SoundEvents.ENTITY_RAVAGER_DEATH}; case HIPPO, GORILLA -> new SoundEvent[] {SoundEvents.ENTITY_HOGLIN_AMBIENT, SoundEvents.ENTITY_HOGLIN_HURT, SoundEvents.ENTITY_HOGLIN_DEATH};
				case ZEBRA -> new SoundEvent[] {SoundEvents.ENTITY_DONKEY_AMBIENT, SoundEvents.ENTITY_DONKEY_HURT, SoundEvents.ENTITY_DONKEY_DEATH}; case GIRAFFE, MOOSE -> new SoundEvent[] {SoundEvents.ENTITY_CAMEL_AMBIENT, SoundEvents.ENTITY_CAMEL_HURT, SoundEvents.ENTITY_CAMEL_DEATH};
				case CROCODILE -> new SoundEvent[] {SoundEvents.ENTITY_STRIDER_AMBIENT, SoundEvents.ENTITY_STRIDER_HURT, SoundEvents.ENTITY_STRIDER_DEATH}; case MACAQUE, RED_PANDA -> new SoundEvent[] {SoundEvents.ENTITY_PANDA_AMBIENT, SoundEvents.ENTITY_PANDA_HURT, SoundEvents.ENTITY_PANDA_DEATH};
				case OSTRICH, FLAMINGO, PEAFOWL, PENGUIN -> new SoundEvent[] {SoundEvents.ENTITY_PARROT_AMBIENT, SoundEvents.ENTITY_PARROT_HURT, SoundEvents.ENTITY_PARROT_DEATH}; case KANGAROO, HEDGEHOG -> new SoundEvent[] {SoundEvents.ENTITY_RABBIT_AMBIENT, SoundEvents.ENTITY_RABBIT_HURT, SoundEvents.ENTITY_RABBIT_DEATH};
				case RACCOON, SKUNK, MEERKAT, LEMUR, HYENA -> new SoundEvent[] {SoundEvents.ENTITY_FOX_AMBIENT, SoundEvents.ENTITY_FOX_HURT, SoundEvents.ENTITY_FOX_DEATH};
				case BADGER, KOALA, SLOTH, ANTEATER -> new SoundEvent[] {SoundEvents.ENTITY_PANDA_AMBIENT, SoundEvents.ENTITY_PANDA_HURT, SoundEvents.ENTITY_PANDA_DEATH};
				case OTTER -> new SoundEvent[] {SoundEvents.ENTITY_DOLPHIN_AMBIENT, SoundEvents.ENTITY_DOLPHIN_HURT, SoundEvents.ENTITY_DOLPHIN_DEATH};
				case BEAVER, SQUIRREL -> new SoundEvent[] {SoundEvents.ENTITY_RABBIT_AMBIENT, SoundEvents.ENTITY_RABBIT_HURT, SoundEvents.ENTITY_RABBIT_DEATH};
				case FALSEFACE -> new SoundEvent[] {SoundEvents.ENTITY_WANDERING_TRADER_AMBIENT, SoundEvents.ENTITY_VILLAGER_HURT, SoundEvents.ENTITY_VILLAGER_DEATH};
				case TAPIR -> new SoundEvent[] {SoundEvents.ENTITY_PIG_AMBIENT, SoundEvents.ENTITY_PIG_HURT, SoundEvents.ENTITY_PIG_DEATH};
				case ALPACA, GAZELLE -> new SoundEvent[] {SoundEvents.ENTITY_LLAMA_AMBIENT, SoundEvents.ENTITY_LLAMA_HURT, SoundEvents.ENTITY_LLAMA_DEATH};
				case OKAPI, REINDEER -> new SoundEvent[] {SoundEvents.ENTITY_CAMEL_AMBIENT, SoundEvents.ENTITY_CAMEL_HURT, SoundEvents.ENTITY_CAMEL_DEATH};
				case BISON -> new SoundEvent[] {SoundEvents.ENTITY_HOGLIN_AMBIENT, SoundEvents.ENTITY_HOGLIN_HURT, SoundEvents.ENTITY_HOGLIN_DEATH};
				case KOMODO -> new SoundEvent[] {SoundEvents.ENTITY_STRIDER_AMBIENT, SoundEvents.ENTITY_STRIDER_HURT, SoundEvents.ENTITY_STRIDER_DEATH};
				case TURKEY, PHEASANT, MALLARD, GOOSE, SWAN, PELICAN -> new SoundEvent[] {SoundEvents.ENTITY_CHICKEN_AMBIENT, SoundEvents.ENTITY_CHICKEN_HURT, SoundEvents.ENTITY_CHICKEN_DEATH};
				case GIANT_TORTOISE, CHAMELEON -> new SoundEvent[] {SoundEvents.ENTITY_TURTLE_AMBIENT_LAND, SoundEvents.ENTITY_TURTLE_HURT, SoundEvents.ENTITY_TURTLE_DEATH};
				default -> bird() ? new SoundEvent[] {SoundEvents.ENTITY_PARROT_AMBIENT, SoundEvents.ENTITY_PARROT_HURT, SoundEvents.ENTITY_PARROT_DEATH} : null;
			};
		}
		/** Fish of any kind for a cat, otherwise the one thing it likes. */
		public boolean eats(ItemStack s) { if (food() == null) return false; if (s.isOf(food())) return true; // who likes one fish likes them all, raw or cooked; so with meat
			ItemStack f = new ItemStack(food()); var meat = net.minecraft.registry.tag.ItemTags.MEAT; var fish = net.minecraft.registry.tag.ItemTags.FISHES; return s.isIn(fish) && (cat() || f.isIn(fish)) || s.isIn(meat) && (cat() || f.isIn(meat)) && !s.isOf(Items.ROTTEN_FLESH); }
		/** Born of the Rot: it carries it from the first breath. */
		public boolean rot() { return ordinal() >= ROTCOW.ordinal() && ordinal() <= PROGENITOR.ordinal(); }
		/** A frame to sit in, not a beast. */
		public boolean exo() { return ordinal() >= EXO_SPIDER.ordinal() && ordinal() <= EXO_MANTIS.ordinal() || engine(); }
		/** Pushed against walls: ram, ballista, catapult. */
		public boolean engine() { return ordinal() >= SIEGE_RAM.ordinal() && ordinal() <= DRILL_CAR.ordinal(); }
		public String id() { return name().toLowerCase(Locale.ROOT); }
	}

	public final Species species;
	public int attackAge = -100;
	/** The move before this one, so that the client can let it fade. */
	public int clipWas, clipAge = -1000;
	/** Client: weight and nerves of the body, owned by the renderer. */
	public Object clientAnim; public float sit; public long sitAt;
	private Vec3d goal = Vec3d.ZERO;
	private int cooldown, sheared, scream = 100, hush, swing;
	private LivingEntity prey;
	protected static final net.minecraft.entity.data.TrackedData<Boolean> ASLEEP = net.minecraft.entity.data.DataTracker.registerData(Critter.class, net.minecraft.entity.data.TrackedDataHandlerRegistry.BOOLEAN);

	public Critter(EntityType<? extends Critter> type, World world, Species species) {
		super(type, world);
		this.species = species; if (species == Species.DRILL_CAR) car = new Drill.Car(cargo);
		this.experiencePoints = species.hostile ? 5 : 2;
		if (species.flies) setNoGravity(true);
		if (wet() || species.hauls()) { setPathfindingPenalty(net.minecraft.entity.ai.pathing.PathNodeType.WATER, 0); setPathfindingPenalty(net.minecraft.entity.ai.pathing.PathNodeType.WATER_BORDER, 0); }
		if (!world.isClient) goals();
	}

	@Override protected void initDataTracker(net.minecraft.entity.data.DataTracker.Builder builder) { super.initDataTracker(builder); builder.add(ASLEEP, false); builder.add(OWNER, java.util.Optional.empty()); builder.add(FLAGS, (byte) 0); builder.add(CLIMBS, false); builder.add(LOST, 0); }
	private static final net.minecraft.entity.data.TrackedData<Integer> LOST = net.minecraft.entity.data.DataTracker.registerData(Critter.class, net.minecraft.entity.data.TrackedDataHandlerRegistry.INTEGER);
	private static final float[] EIGHT = {40, 70, 106, 136};
	private final float[] wounds = new float[8];
	/** Client: what the renderer has already thrown away. */
	public int lostSeen = -1; public boolean gone;
	@Override public boolean sick() { return species != null && species.rot() || (dataTracker.get(FLAGS) & 8) != 0; }
	@Override public void sicken() {
		if (sick() || species.exo()) return;
		flag(8, true); Plague.strengthen(this); setHealth(getMaxHealth()); crave();
	}
	private void crave() {
		if (getWorld().isClient) return;
		goalSelector.clear(g -> true); targetSelector.clear(g -> true);
		if (!species.flies) { goalSelector.add(0, new SwimGoal(this)); goalSelector.add(3, new MeleeAttackGoal(this, 1.25, true)); goalSelector.add(6, new WanderAroundFarGoal(this, .8, .001f)); }
		goalSelector.add(7, new net.minecraft.entity.ai.goal.LookAroundGoal(this));
		targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, true)); targetSelector.add(2, new ActiveTargetGoal<>(this, LivingEntity.class, 20, true, false, (e, w) -> !(e instanceof Plague.Host h && h.sick()) && !(e instanceof net.minecraft.entity.mob.Monster) && !(e instanceof PlayerEntity)));
	}
	@Override public int lost() { return dataTracker.get(LOST); }
	@Override public void lose(int mask) { dataTracker.set(LOST, mask); }
	@Override public float[] pairs() { return species != null && species.arachnid() ? EIGHT : null; }
	@Override public int arms() { return 0; }
	@Override public float[] wounds() { return wounds; }
	@Override public int regrows() { return switch (species) { case MOSS_SPIDER, BLOOD_SPIDER, ENDER_SPIDER, GHOST_SPIDER -> 200; case TITAN_SPIDER, AMETHYST_SPIDER, FROST_SPIDER -> 280; default -> isTame() ? 400 : 0; }; }
	private static final net.minecraft.entity.data.TrackedData<Boolean> CLIMBS = net.minecraft.entity.data.DataTracker.registerData(Critter.class, net.minecraft.entity.data.TrackedDataHandlerRegistry.BOOLEAN);
	@Override public boolean isClimbing() { return species != null && species.is(Habit.CLIMB) ? horizontalCollision || dataTracker.get(CLIMBS) : super.isClimbing(); }
	public boolean asleep() { return dataTracker.get(ASLEEP); }

	@Override
	public net.minecraft.entity.EntityData initialize(net.minecraft.world.ServerWorldAccess world, net.minecraft.world.LocalDifficulty difficulty, net.minecraft.entity.SpawnReason reason, net.minecraft.entity.EntityData data) {
		if (species == Species.MIMIC || species.is(Habit.DORMANT)) { dataTracker.set(ASLEEP, true); setYaw(Math.round(getYaw() / 90) * 90); bodyYaw = headYaw = getYaw(); }
		net.minecraft.entity.EntityData d = super.initialize(world, difficulty, reason, data);
		if (species.mini) addCommandTag(reason == net.minecraft.entity.SpawnReason.NATURAL || reason == net.minecraft.entity.SpawnReason.CHUNK_GENERATION ? Brute.WANDERER : Brute.LORD);
		boolean deep = world.toServerWorld().getRegistryKey() == Arachnophobia.WEB_WORLD || world.toServerWorld().getRegistryKey() == Arachnophobia.CINDER_WILDS || world.toServerWorld().getRegistryKey() == Arachnophobia.UNDERGROWTH;
		if ((reason == net.minecraft.entity.SpawnReason.NATURAL || reason == net.minecraft.entity.SpawnReason.CHUNK_GENERATION) && Kindred.grows(species) && random.nextInt(8) == 0) { Kindred.infant(this, Kindred.CHILDHOOD); return d; } // a litter now and then
		if (!species.mini && species.width > .55f && reason == net.minecraft.entity.SpawnReason.NATURAL && random.nextInt(species.hostile ? deep ? 13 : 22 : 70) == 0) sicken();
		return d;
	}
	@Override public void writeCustomDataToNbt(net.minecraft.nbt.NbtCompound nbt) { super.writeCustomDataToNbt(nbt); if (!bag.isEmpty()) nbt.put("Bag", bag.toNbt(getRegistryManager())); if (car != null) nbt.put("Car", car.write(getRegistryManager())); if (grown > 0) nbt.putInt("Grown", grown); if (adult != null) nbt.putString("Adult", adult.id()); nbt.putBoolean("Asleep", asleep()); if (lost() != 0) nbt.putInt("Lost", lost()); if (owner() != null) nbt.putUuid("Owner", owner()); nbt.putByte("Flags", dataTracker.get(FLAGS)); nbt.putInt("Leaves", leaves); nbt.putInt("Trust", trust); if (post != null) nbt.putLong("Post", post.asLong()); if (laden()) nbt.put("Cargo", cargo.toNbtList(getRegistryManager())); }
	@Override public void readCustomDataFromNbt(net.minecraft.nbt.NbtCompound nbt) { super.readCustomDataFromNbt(nbt); bag = nbt.contains("Bag") ? ItemStack.fromNbt(getRegistryManager(), nbt.get("Bag")).orElse(ItemStack.EMPTY) : ItemStack.EMPTY; if (car != null && nbt.contains("Car")) car.read(nbt.getCompound("Car"), getRegistryManager()); grown = nbt.getInt("Grown"); if (nbt.contains("Adult")) for (Species q : Species.values()) if (q.id().equals(nbt.getString("Adult"))) adult = q; dataTracker.set(ASLEEP, nbt.getBoolean("Asleep")); if (nbt.contains("Lost") && pairs() != null) { lose(nbt.getInt("Lost")); Combat.limp(this, this); } dataTracker.set(FLAGS, nbt.getByte("Flags")); leaves = nbt.getInt("Leaves"); trust = nbt.getInt("Trust"); if (nbt.contains("Post")) post = BlockPos.fromLong(nbt.getLong("Post")); if (laden()) cargo.readNbtList(nbt.getList("Cargo", net.minecraft.nbt.NbtElement.COMPOUND_TYPE), getRegistryManager()); if (sick()) crave(); if (nbt.containsUuid("Owner")) { dataTracker.set(OWNER, java.util.Optional.of(nbt.getUuid("Owner"))); settle(); } }

	// ---- tamed

	private static final net.minecraft.entity.data.TrackedData<java.util.Optional<java.util.UUID>> OWNER = net.minecraft.entity.data.DataTracker.registerData(Critter.class, net.minecraft.entity.data.TrackedDataHandlerRegistry.OPTIONAL_UUID);
	/** 1 waits, 2 saddled. */
	private static final net.minecraft.entity.data.TrackedData<Byte> FLAGS = net.minecraft.entity.data.DataTracker.registerData(Critter.class, net.minecraft.entity.data.TrackedDataHandlerRegistry.BYTE);
	private int leaves, trust;
	private float charge;
	private Vec3d lastPos = Vec3d.ZERO;
	@Override public java.util.UUID owner() { return dataTracker.get(OWNER).orElse(null); }
	public boolean isTame() { return owner() != null; }
	@Override public boolean stays() { return (dataTracker.get(FLAGS) & 1) != 0; }
	@Override public void stay(boolean on) { flag(1, on); if (on) { getNavigation().stop(); setTarget(null); } }
	private int struck;
	boolean strikeReady() { if (age - struck < 9) return false; struck = age; return true; }
	/** The spider frame under a ceiling: it holds on by itself until the rider jumps. */
	public boolean hangs() { return species == Species.EXO_SPIDER && getControllingPassenger() != null && !isOnGround() && letGo <= 0 && !getWorld().isSpaceEmpty(this, getBoundingBox().offset(0, .4, 0)); }
	private int letGo; public float hang; public long hangAt;
	public boolean saddled() { return species != null && species.exo() || (dataTracker.get(FLAGS) & 2) != 0; }
	@Override protected net.minecraft.entity.ai.pathing.EntityNavigation createNavigation(net.minecraft.world.World world) { return new Instinct.Paths(this, world); }
	// ---- egg, caterpillar, chrysalis, wings
	/** Ticks lived in this skin; a caterpillar eats for half a day, a chrysalis hangs for a quarter. */
	private int grown;
	private Species adult;
	public boolean larva() { return switch (species) { case LEAFCRAWLER, WOOLCRAWLER, GLOWCRAWLER, SPIKECRAWLER, PEARLCRAWLER, CHRYSALING -> true; default -> false; }; }
	public void hurryUp(int ticks) { grown += ticks; if (getWorld() instanceof ServerWorld w) { w.spawnParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getBodyY(1), getZ(), 6, .3, .2, .3, 0); grow(w, 0); } }
	private void grow(ServerWorld world, int by) {
		grown += by;
		if (species == Species.CHRYSALING ? grown < 6000 : grown < 12000) return;
		Species into = species == Species.CHRYSALING ? adult != null ? adult : new Species[] {Species.MONARCH, Species.MORPHO, Species.SWALLOWTAIL, Species.PEACOCKEYE}[random.nextInt(4)] : Species.CHRYSALING;
		Critter next = (Critter) Arachnophobia.CRITTERS.get(into).create(world, net.minecraft.entity.SpawnReason.CONVERSION);
		if (next == null) return;
		if (into == Species.CHRYSALING) {
			boolean wrong = (world.getRegistryKey() == Arachnophobia.WEB_WORLD || world.getRegistryKey() == Arachnophobia.CINDER_WILDS) && random.nextInt(3) == 0;
			next.adult = wrong ? new Species[] {Species.RAZORWING, Species.RIBWING, Species.STAREWEAVER, Species.SPOREWING}[random.nextInt(4)] : switch (species) { case LEAFCRAWLER -> random.nextBoolean() ? Species.SWALLOWTAIL : Species.MONARCH; case WOOLCRAWLER -> Species.DEATHHEAD; case GLOWCRAWLER -> Species.MORPHO; case SPIKECRAWLER -> Species.EMBERWING; default -> random.nextBoolean() ? Species.PAPERWING : random.nextBoolean() ? Species.GLASSWING : Species.PEACOCKEYE; };
		}
		next.refreshPositionAndAngles(getX(), getY() + (species == Species.CHRYSALING ? .6 : 0), getZ(), getYaw(), 0);
		if (isPersistent() || hasCustomName() || isTame()) next.setPersistent();
		next.setCustomName(getCustomName());
		world.spawnEntity(next);
		world.spawnParticles(species == Species.CHRYSALING ? ParticleTypes.END_ROD : ParticleTypes.WHITE_ASH, getX(), getBodyY(.6), getZ(), 24, .3, .4, .3, .04);
		playSound(Arachnophobia.sound("egg_hatch"), 1, 1.3f); discard();
	}
	/** Half an hour of play, less if it is well fed. */
	private void grownUp(ServerWorld world) {
		if (!(Arachnophobia.CRITTERS.get(Species.LION).create(world, net.minecraft.entity.SpawnReason.CONVERSION) instanceof Critter lion)) return; lion.refreshPositionAndAngles(getX(), getY(), getZ(), getYaw(), 0);
		if (!world.isSpaceEmpty(lion)) { grown = 35000; return; } // it waits for room
		lion.dataTracker.set(OWNER, dataTracker.get(OWNER)); lion.settle(); lion.setCustomName(getCustomName()); lion.stay(stays()); world.spawnEntity(lion); world.spawnParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getBodyY(1), getZ(), 30, .8, .8, .8, 0); lion.playSound(SoundEvents.ENTITY_POLAR_BEAR_WARNING, 1.6f, .8f);
		if (Tamed.master(this) instanceof PlayerEntity p) p.sendMessage(net.minecraft.text.Text.translatable("message.arachnophobia_nightmare.lion_grown", getName()), false); discard();
	}
	// ---- bent double under a low beam
	private int narrow;
	@Override public boolean isTight() { return (dataTracker.get(FLAGS) & 4) != 0; }
	@Override public void relax() { narrow = 0; }
	@Override public void keepNarrow() { if (isTight()) narrow = Math.max(narrow, 36); }
	@Override public boolean narrow() { if (species.mini || species.golem() || species.flies || isTight() || hasPassengers() || species.width <= .95f && species.height <= 1.95f) return false; flag(4, true); narrow = 50; getNavigation().stop(); return true; }
	private void tickNarrow() { if (!isTight() || --narrow > 0) return; if (getWorld().isSpaceEmpty(this, getType().getDimensions().getBoxAt(getPos().add(0, .02, 0)))) flag(4, false); else narrow = 12; }
	@Override
	public net.minecraft.entity.EntityDimensions getBaseDimensions(net.minecraft.entity.EntityPose pose) {
		net.minecraft.entity.EntityDimensions d = super.getBaseDimensions(pose);
		return species == null || !isTight() ? d : net.minecraft.entity.EntityDimensions.changing(Math.min(.9f, species.width), Math.min(species.height, species.height < 1.3f ? .95f : 1.9f));
	}
	@Override public void onTrackedDataSet(net.minecraft.entity.data.TrackedData<?> data) { super.onTrackedDataSet(data); if (FLAGS.equals(data)) calculateDimensions(); }
	/** What the bear carries. */
	/** The pack on its back, empty if it has none. */
	ItemStack bag = ItemStack.EMPTY;
	private final net.minecraft.inventory.SimpleInventory cargo = new net.minecraft.inventory.SimpleInventory(27) { @Override public boolean canPlayerUse(PlayerEntity p) { return isAlive() && p.squaredDistanceTo(Critter.this) < 64; } };
	/** The machine's own things; null in everybody else. */
	Drill.Car car;
	public boolean laden() { return (dataTracker.get(FLAGS) & 16) != 0; }
	@Override protected void dropLoot(ServerWorld w, DamageSource s, boolean byPlayer) {
		if (!bag.isEmpty()) { dropStack(w, bag); bag = ItemStack.EMPTY; } if (Kindred.young(this)) return; if (Kindred.howdah(this)) dropStack(w, new ItemStack(net.minecraft.registry.Registries.ITEM.get(Arachnophobia.id("war_howdah")))); if (Kindred.plate(this) != null) dropStack(w, new ItemStack(net.minecraft.registry.Registries.ITEM.get(Arachnophobia.id(Kindred.plate(this).id()))));
		super.dropLoot(w, s, byPlayer); if (species.mini) for (int i = Lords.company(this); i > 1; i--) super.dropLoot(w, s, byPlayer); // everybody who came gets his share
		if (species.mini) Materials.spoils(this, w, s, species.id(), this instanceof Brute b ? b.broken() : 0, getAttributeBaseValue(net.minecraft.entity.attribute.EntityAttributes.MAX_HEALTH) > 500);
		if (car != null) { net.minecraft.util.ItemScatterer.spawn(w, this, cargo); dropStack(w, car.head); }
		if (laden()) { net.minecraft.util.ItemScatterer.spawn(w, this, cargo); dropStack(w, new ItemStack(Items.CHEST)); cargo.clear(); }
	}
	/** One that only stands there turns the head and nothing else. */
	@Override protected float turnHead(float body, float walked) { return species == Species.FALSEFACE && isAiDisabled() ? walked : super.turnHead(body, walked); }
	@Override public boolean shouldSave() { return species != Species.HUNTER && species != Species.FALSEFACE && super.shouldSave(); }
	private void flag(int bit, boolean on) { byte b = dataTracker.get(FLAGS); dataTracker.set(FLAGS, (byte) (on ? b | bit : b & ~bit)); }

	public void tame(PlayerEntity p) { dataTracker.set(OWNER, java.util.Optional.of(p.getUuid())); settle(); if (getWorld() instanceof ServerWorld w_) Hardship.apply(this, w_); }
	/** Summoned help goes back where it came from. */
	public void leaveAfter(int ticks) { leaves = ticks; }
	void settle() {
		setPersistent();
		if (getWorld().isClient) return;
		goalSelector.clear(g -> true); targetSelector.clear(g -> true); setTarget(null);
		var step = getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.STEP_HEIGHT); if (step != null) step.setBaseValue(1.1);
		if (!species.flies) { goalSelector.add(0, new SwimGoal(this)); goalSelector.add(5, new Follow(this, species.speed > .25 ? 1.1 : 1.5)); goalSelector.add(6, new WanderAroundFarGoal(this, .7, .001f)); }
		goalSelector.add(1, new Wait(this)); if (!species.flies && !species.exo()) goalSelector.add(4, new Kindred.Nest(this));
		if (getAttributeValue(net.minecraft.entity.attribute.EntityAttributes.ATTACK_DAMAGE) > 0) { if (!species.flies) goalSelector.add(3, new MeleeAttackGoal(this, 1.25, true)); targetSelector.add(1, new Guard(this)); mouser(); }
		goalSelector.add(7, new LookAtEntityGoal(this, PlayerEntity.class, 8f)); goalSelector.add(8, new LookAroundGoal(this));
	}
	/** A pet lifts no paw against a player, a cat never does, a seal only against one who has struck it. */
	private boolean friendly(LivingEntity t) { return t instanceof PlayerEntity && (isTame() || species.cat() || species.hauls() && !(getAttacker() == t && age - getLastAttackedTime() < 200)); }
	@Override public boolean canTarget(LivingEntity t) { return !friendly(t) && (!isTame() || !t.getUuid().equals(owner())) && !Tasks.spares(this, t) && super.canTarget(t); }

	/** Food tames and heals, a saddle makes a mount of it, an empty hand rides it, sneaking tells it to wait. */
	private ActionResult hand(PlayerEntity player, Hand hand, ItemStack s) {
		if (species.exo()) return Exo.touch(this, player, hand);
		if (species.food() == null) return null; ActionResult kin = Kindred.touch(this, player, hand, s); if (kin != null) return kin;
		boolean mine = player.getUuid().equals(owner());
		if (species.eats(s) && (!isTame() || mine && (getHealth() < getMaxHealth() || species == Species.LION_CUB))) {
			if (getWorld() instanceof ServerWorld w) {
				s.decrementUnlessCreative(1, player); playSound(SoundEvents.ENTITY_GENERIC_EAT.value(), 1, 1);
				if (mine) { heal(Math.max(8, getMaxHealth() * .3f)); addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 100, 0)); if (species == Species.LION_CUB) grown += 1800; w.spawnParticles(ParticleTypes.HEART, getX(), getBodyY(1), getZ(), 3, .4, .2, .4, 0); }
				else if (++trust >= 3 + random.nextInt(3) || player.isCreative()) { tame(player); w.spawnParticles(ParticleTypes.HEART, getX(), getBodyY(1), getZ(), 9, .5, .3, .5, 0); playSound(SoundEvents.ENTITY_PLAYER_LEVELUP, .5f, 1.4f); player.sendMessage(net.minecraft.text.Text.translatable(species.mount() ? "message.arachnophobia_nightmare.tamed_mount" : species.carried() ? "message.arachnophobia_nightmare.tamed_lap" : "message.arachnophobia_nightmare.tamed", getName()), true); }
				else { setTarget(null); w.spawnParticles(ParticleTypes.SMOKE, getX(), getBodyY(1), getZ(), 6, .3, .2, .3, 0); }
			}
			return ActionResult.SUCCESS;
		}
		if (!mine || hand != Hand.MAIN_HAND) return null;
		ActionResult packed = Satchel.beast(this, player, s); if (packed != null) return packed;
		if (s.isOf(Materials.SADDLE) && species.mount() && !saddled() && !laden()) { if (!getWorld().isClient) { flag(2, true); s.decrementUnlessCreative(1, player); playSound(SoundEvents.ENTITY_HORSE_SADDLE, 1, 1); } return ActionResult.SUCCESS; }
		if (species.porter() && !saddled() && !laden() && (s.isOf(Items.CHEST) || s.isOf(Items.BARREL))) { if (!getWorld().isClient) { flag(16, true); s.decrementUnlessCreative(1, player); playSound(SoundEvents.ENTITY_DONKEY_CHEST, 1, .8f); } return ActionResult.SUCCESS; }
		if (laden() && s.isEmpty() && !player.isSneaking()) { if (!getWorld().isClient) player.openHandledScreen(new net.minecraft.screen.SimpleNamedScreenHandlerFactory((id, inv, who) -> new net.minecraft.screen.GenericContainerScreenHandler(net.minecraft.screen.ScreenHandlerType.GENERIC_9X3, id, inv, cargo, 3), getDisplayName())); return ActionResult.SUCCESS; }
		if (player.isSneaking()) { if (!getWorld().isClient) { stay(!stays()); player.sendMessage(net.minecraft.text.Text.translatable(stays() ? "message.arachnophobia_nightmare.waits" : "message.arachnophobia_nightmare.follows", getName()), true); } return ActionResult.SUCCESS; }
		if (s.isEmpty() && (hasVehicle() || !species.carried() && !saddled())) { Kindred.stroke(this, player); return ActionResult.SUCCESS; }
		if (species.carried() && !saddled() && s.isEmpty() && !player.isSneaking()) { if (!getWorld().isClient) { int since = age - touched; touched = age; if (since >= 0 && since < 12) { if (!held) { held = true; stay(!stays()); } Kindred.stroke(this, player); return ActionResult.SUCCESS; } held = false; stay(!stays()); if (stays()) Kindred.settled(this); player.sendMessage(net.minecraft.text.Text.translatable(stays() ? "message.arachnophobia_nightmare.sits" : "message.arachnophobia_nightmare.follows", getName()), true); if (random.nextInt(3) == 0) playSound(species.cat() ? SoundEvents.ENTITY_CAT_PURREOW : SoundEvents.ENTITY_FOX_SNIFF, .7f, 1); } return ActionResult.SUCCESS; }
		if (s.isEmpty() && saddled() && !hasPassengers()) { if (!getWorld().isClient) { stay(false); setTarget(null); player.setYaw(getYaw()); player.startRiding(this); } return ActionResult.SUCCESS; }
		return null;
	}

	/** Held down, the button strokes; a single click tells it to sit. */
	private int touched = -99; private boolean held; public int stroked = -99; public float leap; public double leapY;
	/** A seat without a saddle: a tower, a back as broad as a hill. */
	void harness() { flag(2, true); }
	@Override protected boolean canAddPassenger(Entity e) { return Kindred.howdah(this) ? getPassengerList().size() < 3 : super.canAddPassenger(e); }
	@Override public LivingEntity getControllingPassenger() { return saddled() && getFirstPassenger() instanceof PlayerEntity p ? p : super.getControllingPassenger(); }
	/** Client: where the back is drawn just now, and when that was measured. */
	public Vec3d seat; public int seatAge = -99;
	/** How high one sits. */
	public double saddle() { return species.traits() != null && species.traits().seat > 0 ? species.traits().seat : switch (species) { case MOONSTAG -> 1.15; case SPINEBILL -> 1.35; case VOIDRAY -> .55; case CRYSTALBACK -> 1.75; case EMBERTORT -> 1.45; case THORNBOAR -> 1.2; default -> getHeight() * .9; }; }
	@Override protected Vec3d getPassengerAttachmentPos(Entity passenger, net.minecraft.entity.EntityDimensions d, float scale) { if (getWorld().isClient && seat != null && age - seatAge < 4 && !hangs() && !species.exo() && !Kindred.howdah(this)) return seat; int n = getPassengerList().indexOf(passenger); double up = Kindred.howdah(this) ? n > 0 ? 1.15 : .05 : 0, back = Kindred.howdah(this) ? n > 0 ? -.2 : .95 : species == Species.MOONSTAG ? -.15 : species.engine() ? species == Species.SIEGE_CATAPULT ? -1.25 : -.78 : 0; return new Vec3d(n > 0 ? n == 1 ? .4 : -.4 : 0, hangs() ? .25 : saddle() * (species.exo() ? 1 : getScale()) + up, back).rotateY(-getYaw() * net.minecraft.util.math.MathHelper.RADIANS_PER_DEGREE); }
	@Override
	protected void tickControlled(PlayerEntity rider, Vec3d input) {
		super.tickControlled(rider, input);
		setRotation(rider.getYaw(), rider.getPitch() * .5f);
		prevYaw = bodyYaw = headYaw = getYaw();
		if (species.exo() && isLogicalSideForUpdatingMovement()) {
			if (letGo > 0) letGo--;
			if (charge > 0) { Vec3d look = rider.getRotationVec(1), flat = Arsenal.flat(rider); switch (species) { case EXO_BEETLE, EXO_MANTIS -> { setVelocity(flat.multiply((species == Species.EXO_BEETLE ? 1.9 : 2.3) * charge).add(0, .22, 0)); charge = 0; } case EXO_DRAGONFLY -> { setVelocity(look.multiply(2.7 * charge)); charge = 0; } case EXO_SPIDER -> { if (hangs()) { letGo = 14; charge = 0; } } default -> charge = 0; } velocityDirty = true; }
			if (hangs()) { Vec3d v = getVelocity(); setVelocity(v.x, .09, v.z); fallDistance = 0; }
		}
		if (species.sea()) {
			if (!getWorld().isClient && age % 20 == 0) rider.addStatusEffect(new StatusEffectInstance(StatusEffects.WATER_BREATHING, 60, 0, true, false, false));
			if (isLogicalSideForUpdatingMovement() && isTouchingWater()) { double q = rider.forwardSpeed > 0 ? species.saddled() * (rider.isSprinting() ? 1.35 : 1) : rider.forwardSpeed < 0 ? -.12 : 0; Vec3d want = rider.getRotationVec(1).multiply(q); boolean top = !getWorld().getFluidState(BlockPos.ofFloored(getX(), getY() + getHeight() * .8, getZ())).isIn(net.minecraft.registry.tag.FluidTags.WATER); if (top && charge > 0) { setVelocity(want.x * 1.5, .75 * charge, want.z * 1.5); charge = 0; } else { if (top && want.y > 0) want = want.multiply(1, 0, 1); setVelocity(getVelocity().lerp(want, .14)); } velocityDirty = true; }
			return;
		}
		if (species.flies || !isLogicalSideForUpdatingMovement()) return;
		if (charge > 0 && isOnGround()) {
			Vec3d v = getVelocity(); setVelocity(v.x, species.leap() * charge + getJumpBoostVelocityModifier(), v.z); velocityDirty = true;
			if (input.z > 0) { double q = Math.toRadians(getYaw()); setVelocity(getVelocity().add(-.4 * Math.sin(q) * charge, 0, .4 * Math.cos(q) * charge)); }
		}
		if (species.is(Habit.CLIMB) && horizontalCollision && rider.forwardSpeed > 0) { Vec3d v = getVelocity(); setVelocity(v.x, .24, v.z); fallDistance = 0; }
		charge = 0;
	}
	@Override protected Vec3d getControlledMovementInput(PlayerEntity rider, Vec3d input) { float f = rider.forwardSpeed; return new Vec3d(rider.sidewaysSpeed * .5f, 0, f <= 0 ? f * .3f : f); }
	@Override protected float getSaddledSpeed(PlayerEntity rider) { return Kindred.giant(this) ? Math.max(.3f, species.saddled()) : species.saddled(); }
	@Override public void setJumpStrength(int strength) { charge = strength >= 90 ? 1 : .4f + .4f * Math.max(0, strength) / 90f; }
	@Override public boolean canJump() { return saddled() && (!species.flies || species == Species.WYVERN || species == Species.DREADBAT || species == Species.MOONMOTH || species == Species.GRIFFIN || species == Species.EMBERDRAKE || species == Species.DRAGONFLY || species == Species.EXO_DRAGONFLY || species == Species.MEGANEURA); }
	/** On the ground the bar is a leap; in the air it is what the beast has in its throat. */
	@Override
	public void startJumping(int height) {
		if (species.exo()) { if (getWorld() instanceof ServerWorld w && getControllingPassenger() instanceof PlayerEntity p && cooldown <= 0) { cooldown = species == Species.EXO_SPIDER || car != null ? 8 : 50; Exo.power(w, this, p, height); } return; }
		if (!species.flies) { playSound(SoundEvents.ENTITY_HORSE_JUMP, .4f, 1); return; }
		if (!(getWorld() instanceof ServerWorld w) || !(getControllingPassenger() instanceof PlayerEntity p) || cooldown > 0) return;
		cooldown = 60; Vec3d look = p.getRotationVec(1), from = getEyePos(); w.sendEntityStatus(this, (byte) 100);
		switch (species) {
			case GRIFFIN, DRAGONFLY -> { // a gust: forward, and whoever is near is thrown
				playSound(SoundEvents.ENTITY_BREEZE_SHOOT, 1.6f, species == Species.GRIFFIN ? .8f : 1.4f); Fx.at(w, Fx.Kind.CONE, Fx.WEB, from, look.negate(), 5, 12); Fx.at(w, Fx.Kind.RING, Fx.WEB, getPos(), 6, 12); setVelocity(look.multiply(species == Species.GRIFFIN ? 1.9 : 2.6)); velocityModified = true;
				for (LivingEntity e : w.getEntitiesByClass(LivingEntity.class, getBoundingBox().expand(5), Arsenal.foe(p))) { e.damage(w, getDamageSources().mobAttack(this), 6); Vec3d d = e.getPos().subtract(getPos()).normalize(); e.addVelocity(d.x, .6, d.z); e.velocityModified = true; }
			}
			case WYVERN, EMBERDRAKE -> { // dusk fire
				playSound(SoundEvents.ENTITY_BLAZE_SHOOT, 1.6f, .5f);
				Fx.at(w, Fx.Kind.CONE, Fx.SOUL, from, look, 13, 18); Fx.at(w, Fx.Kind.CONE, Fx.CINDER, from, look, 9, 14);
				for (LivingEntity e : w.getEntitiesByClass(LivingEntity.class, getBoundingBox().expand(14), Arsenal.foe(p))) { Vec3d d = e.getBoundingBox().getCenter().subtract(from); if (d.length() < 14 && d.normalize().dotProduct(look) > .86) { e.damage(w, getDamageSources().mobAttack(this), 12); e.setOnFireFor(6); } }
			}
			case DREADBAT -> { // a scream that shows and stuns
				playSound(Arachnophobia.sound("h_scream"), 1.4f, .8f); Fx.at(w, Fx.Kind.SHELL, Fx.BLOOD, from, 5, 14); Fx.at(w, Fx.Kind.RING, Fx.BLOOD, getPos(), 14, 18);
				for (LivingEntity e : w.getEntitiesByClass(LivingEntity.class, getBoundingBox().expand(18), Arsenal.foe(p))) { e.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 160, 0), this); e.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 70, 3), this); e.damage(w, getDamageSources().mobAttack(this), 4); }
			}
			default -> { // silver dust
				playSound(Arachnophobia.sound("pw_moon"), 1.4f, 1.2f); Fx.at(w, Fx.Kind.BURST, Fx.MOON, getPos(), 5, 24); Fx.at(w, Fx.Kind.RUNE, Fx.MOON, getPos().add(0, -.4, 0), 5, 40);
				for (LivingEntity e : w.getEntitiesByClass(LivingEntity.class, getBoundingBox().expand(9), e -> e instanceof PlayerEntity || e instanceof Critter c && c.isTame())) { e.heal(5); e.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 100, 1), this); if (e instanceof net.minecraft.server.network.ServerPlayerEntity q) Fear.add(q, .15f); }
			}
		}
	}
	@Override public void stopJumping() { }

	@Override protected void initGoals() { }

	protected void goals() {
		if (!species.flies) {
			if (!wet()) goalSelector.add(0, new SwimGoal(this) { @Override public boolean canStart() { return !dives() && super.canStart(); } });
			goalSelector.add(6, new WanderAroundFarGoal(this, .8, .002f));
		}
		goalSelector.add(7, new LookAtEntityGoal(this, PlayerEntity.class, 8f));
		goalSelector.add(8, new LookAroundGoal(this));
		if (species.traits() != null) { habits(); return; }
		switch (species) {
			case SILKWORM -> { goalSelector.add(1, new EscapeDangerGoal(this, 1.7)); goalSelector.add(3, new TemptGoal(this, 1.1, s -> s.isIn(net.minecraft.registry.tag.ItemTags.LEAVES), false)); }
			case MOONSTAG -> { goalSelector.add(1, new EscapeDangerGoal(this, 1.6)); goalSelector.add(2, new FleeEntityGoal<>(this, PlayerEntity.class, 9f, 1.1, 1.5, e -> !e.isSneaking())); goalSelector.add(2, new FleeEntityGoal<>(this, SpiderMob.class, 12f, 1.2, 1.6)); }
			case SPOREBACK, EMBERTORT -> { goalSelector.add(2, new MeleeAttackGoal(this, 1.2, false)); targetSelector.add(1, new RevengeGoal(this)); }
			case BONEHOUND -> { goalSelector.add(2, new PounceAtTargetGoal(this, .4f)); goalSelector.add(3, pack(1.0)); hunt(); }
			case MIRELURK -> { goalSelector.add(2, new PounceAtTargetGoal(this, .55f)); goalSelector.add(3, pack(1.1)); hunt(); }
			case SHRIEKER -> hunt();
			case GLOWSNAIL -> goalSelector.add(3, new TemptGoal(this, 1.2, s -> s.isOf(Items.BROWN_MUSHROOM) || s.isOf(Items.RED_MUSHROOM), false));
			case SKULLCRAB, CRYSTALBACK -> { goalSelector.add(2, new MeleeAttackGoal(this, 1.2, false)); targetSelector.add(1, new RevengeGoal(this)); }
			case THORNBOAR -> { goalSelector.add(2, new MeleeAttackGoal(this, 1.5, false)); targetSelector.add(1, new RevengeGoal(this).setGroupRevenge()); targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, 10, true, false, (e, w) -> squaredDistanceTo(e) < 20 && !e.isSneaking())); }
			case SPINEBILL -> { // eats spiders, tolerates people
				goalSelector.add(2, new MeleeAttackGoal(this, 1.35, true)); targetSelector.add(1, new RevengeGoal(this));
				targetSelector.add(2, new ActiveTargetGoal<>(this, SpiderMob.class, 10, true, false, (e, w) -> e instanceof SpiderMob s && s.kind.width < 1.4f && !s.kind.boss));
				targetSelector.add(3, new ActiveTargetGoal<>(this, net.minecraft.entity.mob.SpiderEntity.class, true));
			}
			case COCOONED, MARIONETTE, GNAWER -> { goalSelector.add(3, pack(1.0)); hunt(); }
			case HOODSNAKE, EMBERLING, RIFTWALKER, MIMIC -> { goalSelector.add(2, new PounceAtTargetGoal(this, .42f)); goalSelector.add(3, pack(1.1)); hunt(); }
			case WEBPRIEST -> { goalSelector.add(2, new FleeEntityGoal<>(this, PlayerEntity.class, 6f, 1.1, 1.3)); hunt(); }
			default -> { }
		}
	}

	private void mouser() { if (species.cat()) targetSelector.add(3, new ActiveTargetGoal<>(this, LivingEntity.class, 20, true, false, (e, w) -> e instanceof SpiderMob q && q.kind == Kind.SPIDERLING || e instanceof Critter c && !c.isTame() && (c.species == Species.DUST_SPIDER || c.species == Species.BARKBEETLE || c.species == Species.GNAWER) || e instanceof net.minecraft.entity.mob.SilverfishEntity)); }
	private void habits() {
		Traits t = species.traits(); mouser();
		if (species.golem()) { goalSelector.add(3, new MeleeAttackGoal(this, 1.5, true)); goalSelector.add(5, new net.minecraft.entity.ai.goal.GoToWalkTargetGoal(this, .9)); targetSelector.add(1, new RevengeGoal(this) { @Override public boolean canStart() { return !Folk.excused(Critter.this) && super.canStart(); } }); targetSelector.add(2, new ActiveTargetGoal<>(this, LivingEntity.class, 5, true, false, (e, w) -> Folk.foe(e) && !(e instanceof Critter c && (c.isTame() || c.getCommandTags().contains(Banner.CAPTIVE))))); return; }
		if (species.temper() > 0) targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, 10, true, false, (e, w) -> squaredDistanceTo(e) < species.temper() && !e.isSneaking()));
		if (t.is(Habit.SHY) || t.is(Habit.GREEDY)) { goalSelector.add(1, new EscapeDangerGoal(this, 1.6)); goalSelector.add(2, new FleeEntityGoal<>(this, PlayerEntity.class, 8f, 1.2, 1.6, e -> !e.isSneaking())); }
		if (species.flies) { if (species.hostile || sick()) hunt(); return; }
		if (species.damage <= 0) { goalSelector.add(1, new EscapeDangerGoal(this, 1.5)); if (t.food != null) goalSelector.add(3, new TemptGoal(this, 1.1, s -> s.isOf(t.food.get()), false)); return; }
		if (t.is(Habit.POUNCE)) goalSelector.add(2, new PounceAtTargetGoal(this, .42f));
		if (t.is(Habit.CALM)) {
			if (t.is(Habit.GREEDY)) return;
			goalSelector.add(3, new MeleeAttackGoal(this, 1.3, true)); targetSelector.add(1, t.is(Habit.PACK) ? new RevengeGoal(this).setGroupRevenge() : new RevengeGoal(this));
			return;
		}
		if (t.is(Habit.VIAL)) goalSelector.add(2, new FleeEntityGoal<>(this, PlayerEntity.class, 5f, 1.1, 1.3));
		goalSelector.add(3, pack(species.is(Habit.PACK) ? 1.05 : 1.15)); hunt();
	}

	private net.minecraft.entity.ai.goal.Goal pack(double speed) { return new Instinct.Hunt(this, speed) { @Override protected boolean busy() { return swing > 0; } }; }
	protected void hunt() {
		targetSelector.add(1, new RevengeGoal(this).setGroupRevenge());
		targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
		if (species.banner()) targetSelector.add(3, new ActiveTargetGoal<>(this, LivingEntity.class, 15, true, false, (e, w) -> Banner.hated(e)));
	}
	/** Where a golem was set to stand. */
	private BlockPos post;

	@Override
	protected void mobTick(ServerWorld world) {
		super.mobTick(world);
		if (age % 20 == 0 && larva()) grow(world, 20);
		if (age % 20 == 0 && species == Species.LION_CUB && isTame() && (grown += 20) >= 36000) { grownUp(world); return; }
		if (age % 20 == 0 && (isTame() || hasAttached(Kindred.PET))) Kindred.tick(this, world);
		if (pairs() != null) Combat.heal(this, world, this);
		if (Combat.stunned(this)) { swing = 0; getNavigation().stop(); setVelocity(getVelocity().multiply(.5, species.flies ? .5 : 1, .5)); return; }
		if (leaves > 0 && --leaves == 0) { world.spawnParticles(ParticleTypes.POOF, getX(), getBodyY(.5), getZ(), 16, .3, .3, .3, .03); discard(); return; }
		if (species.exo() && !hasPassengers()) { getNavigation().stop(); setTarget(null); if (species.flies && !isOnGround()) setVelocity(getVelocity().multiply(.8).add(0, -.05, 0)); return; }
		if (saddled()) { if (age % 4 == 0) trample(world, (float) Math.max(3, species.damage)); }
		if (isTame() && age % 100 == 0 && getHealth() < getMaxHealth()) heal(1); if (isTame() && age % 20 == 0 && !species.exo()) Tamed.catchUp(this);
		if (car != null) Drill.drive(world, this, car); if (species == Species.LAVA_WHALE) { Deeps.whale(world, this); return; }
		if (getFirstPassenger() instanceof PlayerEntity rider) { if (species.fireproof() && age % 20 == 0) rider.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 60, 0, true, false)); if (cooldown > 0) cooldown--; return; }
		tickNarrow();
		if (cooldown > 0) cooldown--;
		if (sheared > 0) sheared--;
		if (species.golem()) { if (post == null) post = getBlockPos(); if (age % 40 == 1) setPositionTarget(post, 34); if (age % 60 == 0 && getHealth() < getMaxHealth() && getTarget() == null) heal(2); }
		if (species.traits() != null) live(world, species.traits());
		if (species == Species.SILKCALLER && getTarget() != null && age % 180 == 0 && world.getEntitiesByClass(Critter.class, getBoundingBox().expand(14), e -> e.species == Species.DUST_SPIDER).size() < 5) { world.sendEntityStatus(this, (byte) 100); playSound(SoundEvents.ENTITY_EVOKER_PREPARE_SUMMON, 1, 1.2f); Fx.at(world, Fx.Kind.RUNE, Fx.WEB, getPos(), 2.4, 20); for (int i = 0; i < 2; i++) { net.minecraft.entity.mob.MobEntity s = Fear.spawn(world, Kind.SPIDERLING, getX() + random.nextDouble() * 2 - 1, getY() + .3, getZ() + random.nextDouble() * 2 - 1, null); if (s != null) s.setTarget(getTarget()); } }
		if (species == Species.KRAKEN_ARM) { arm(world); return; }
		if (feat(world)) return;
		if (nature(world)) return;
		if (species.flies && !asleep()) fly(world);
		if ((wet() && !species.is(Habit.BOTTOM) || dives()) && afloat()) paddle(world); else if (dives() && (age + getId()) % 40 == 0 && getTarget() == null && !stays() && !isTame() && getNavigation().isIdle()) BlockPos.findClosest(getBlockPos(), 16, 4, p -> world.getFluidState(p).isIn(net.minecraft.registry.tag.FluidTags.WATER)).ifPresent(p -> { Vec3d d = p.toCenterPos().subtract(getPos()).multiply(1, 0, 1); if (d.length() < getWidth() * .5 + 2 && isOnGround()) { setVelocity(d.normalize().multiply(.42).add(0, .3, 0)); velocityModified = true; } /* slides in */ else getNavigation().startMovingTo(p.getX() + .5, p.getY(), p.getZ() + .5, 1); });
		if (swing > 0 && --swing == 0 && prey != null && prey.isAlive()) land(world, prey);
		switch (species) {
			case MIMIC -> { if (asleep()) { getNavigation().stop(); setTarget(null); PlayerEntity p = world.getClosestPlayer(this, 2.6); if (p != null && !p.isCreative() && !p.isSpectator()) wake(world, p); } }
			case MARIONETTE -> { // only moves while nobody looks
				LivingEntity t = getTarget();
				if (t instanceof PlayerEntity p && watchedBy(p)) { getNavigation().stop(); setVelocity(0, Math.min(0, getVelocity().y), 0); swing = 0; }
			}
			case WEBPRIEST -> {
				LivingEntity t = getTarget();
				if (t != null) {
					getLookControl().lookAt(t, 30f, 30f);
					double d = squaredDistanceTo(t);
					if (d > 160 || !canSee(t)) { if (age % 10 == 0) { net.minecraft.entity.ai.pathing.Path p = getNavigation().findPathTo(t, 0); if (p != null && p.reachesTarget()) keepNarrow(); else narrow(); if (p != null) getNavigation().startMovingAlong(p, 1); } } else if (d < 220 && cooldown == 0 && canSee(t)) { cooldown = 70; swing = species.windup(); prey = t; world.sendEntityStatus(this, (byte) 100); playSound(Arachnophobia.sound(species.id() + "_idle"), 1.2f, .85f); }
				}
			}
			case RIFTWALKER -> { LivingEntity t = getTarget(); if (t != null && cooldown == 0 && squaredDistanceTo(t) > 36 && random.nextInt(30) == 0) blink(world, t); }
			case EMBERLING -> { if (age % 12 == 0) world.spawnParticles(ParticleTypes.FLAME, getX(), getY() + 1, getZ(), 1, .2, .1, .2, .01); if (isTouchingWaterOrRain()) damage(world, getDamageSources().drown(), 1); }
			case DRIFTER, GLOWSNAIL -> { if (age % 16 == 0) world.spawnParticles(ParticleTypes.GLOW, getX(), getY() + getHeight() * .8, getZ(), 1, .4, .3, .4, 0); }
			default -> { }
		}
		if (species == Species.EMBERTORT && age % 24 == 0) world.spawnParticles(ParticleTypes.SMALL_FLAME, getX(), getY() + 1.2, getZ(), 2, .4, .1, .4, .005);
		if (species == Species.MOONSTAG && age % 10 == 0) world.spawnParticles(ParticleTypes.GLOW, getX(), getY() + 1.9, getZ(), 1, .3, .3, .3, 0);
	}

	/** Everything the second generation does besides walking and biting. */
	private void live(ServerWorld world, Traits t) {
		if (t.is(Habit.CLIMB)) { dataTracker.set(CLIMBS, horizontalCollision); fallDistance = 0; }
		if (t.aura != null && !asleep() && !isInvisible() && age % t.auraEvery == 0) world.spawnParticles(t.aura.get(), getX(), getBodyY(.65), getZ(), 1, getWidth() * .35, getHeight() * .25, getWidth() * .35, .01);
		if (asleep()) {
			getNavigation().stop(); setTarget(null); setVelocity(0, species.flies && !isOnGround() ? -.3 : getVelocity().y, 0);
			PlayerEntity p = world.getClosestPlayer(this, t.near); if (p != null && !p.isCreative() && !p.isSpectator() && canSee(p)) wake(world, p);
			return;
		}
		LivingEntity foe = getTarget();
		if (t.is(Habit.INVISIBLE)) setInvisible(foe != null ? squaredDistanceTo(foe) > 42 && hurtTime == 0 : world.getClosestPlayer(this, 7) == null);
		if (t.is(Habit.TRAIL) && isOnGround() && age % 9 == 0 && foe != null && world.getGameRules().getBoolean(net.minecraft.world.GameRules.DO_MOB_GRIEFING)) { BlockPos b = getBlockPos(); if (world.getBlockState(b).isAir() && !world.getBlockState(b.down()).isBurnable() && BlockPos.stream(b.add(-1, 0, -1), b.add(1, 2, 1)).noneMatch(q -> world.getBlockState(q).isBurnable()) && net.minecraft.block.AbstractFireBlock.canPlaceAt(world, b, net.minecraft.util.math.Direction.UP)) world.setBlockState(b, net.minecraft.block.AbstractFireBlock.getState(world, b)); }
		if (t.is(Habit.FROST) && age % 10 == 0) for (BlockPos b : BlockPos.iterate(getBlockPos().add(-1, -1, -1), getBlockPos().add(1, -1, 1))) if (world.getBlockState(b).isOf(net.minecraft.block.Blocks.WATER) && world.getFluidState(b).isStill() && world.isAir(b.up())) world.setBlockState(b, net.minecraft.block.Blocks.FROSTED_ICE.getDefaultState());
		if (t.is(Habit.RADIATE) && age % 20 == 0) {
			world.spawnParticles(ParticleTypes.ITEM_SLIME, getX(), getBodyY(.5), getZ(), 10, 2.2, .4, 2.2, 0);
			for (PlayerEntity p : world.getPlayers(p -> p.squaredDistanceTo(this) < 14 && !p.isCreative() && !p.isSpectator())) { p.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 50, 0), this); p.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 90, 0), this); }
		}
		if (foe == null || !foe.isAlive()) return;
		if (t.is(Habit.UNSEEN) && foe instanceof PlayerEntity p && distanceTo(p) > 2.4 && watchedBy(p)) { getNavigation().stop(); setVelocity(0, Math.min(0, getVelocity().y), 0); swing = 0; return; }
		double d = squaredDistanceTo(foe);
		if (t.is(Habit.CLIMB) && getNavigation().isIdle() && d > 3 && age % 5 == 0) getMoveControl().moveTo(foe.getX(), foe.getY(), foe.getZ(), 1.1); // straight at it, walls are floor
		if (hush > 0) hush--;
		if (cooldown > 0) return;
		if (t.is(Habit.BLINK) && d > 30 && random.nextInt(24) == 0) blink(world, foe);
		if (t.is(Habit.HOWL) && isTame() && random.nextInt(40) == 0) { cooldown = 500; playSound(Arachnophobia.sound("bonehound_idle"), 2.4f, .5f); for (Critter c : world.getEntitiesByClass(Critter.class, getBoundingBox().expand(16), c -> c.isTame() && c.owner().equals(owner()))) c.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 200, 0)); if (Tamed.master(this) != null) Tamed.master(this).addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 200, 0)); }
		if (t.is(Habit.SCREAM) && hush == 0 && d < 90 && random.nextInt(30) == 0) {
			hush = 200; cooldown = species.flies ? 14 : 200; /* a flyer stoops upon the one it has just frozen */ world.sendEntityStatus(this, (byte) 100); playSound(Arachnophobia.sound("h_scream"), 1.3f, t.pitch); Fx.at(world, Fx.Kind.SHELL, tone(), getEyePos(), 5, 14); Fx.at(world, Fx.Kind.RING, tone(), getPos(), 9, 16);
			for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, getBoundingBox().expand(9), this::prey)) { e.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 50, 3), this); e.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 90, 0), this); if (e instanceof net.minecraft.server.network.ServerPlayerEntity q) Fear.add(q, -.10f); }
			return;
		}
		if (t.is(Habit.CHANT) && random.nextInt(30) == 0) {
			List<Critter> hurt = world.getEntitiesByClass(Critter.class, getBoundingBox().expand(12), c -> c != this && c.species.hostile && !c.species.mini && c.getHealth() < c.getMaxHealth());
			if (!hurt.isEmpty()) { cooldown = 110; world.sendEntityStatus(this, (byte) 100); Fx.at(world, Fx.Kind.RUNE, tone(), getPos(), 2, 30); for (Critter c : hurt) { c.heal(8); c.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 80, 0)); Fx.at(world, Fx.Kind.THREAD, tone(), getEyePos(), Fx.middle(c), .10, 14); } playSound(Arachnophobia.sound("h_whisper"), 1.4f, 1); return; }
		}
		if (t.is(Habit.RAISE) && random.nextInt(50) == 0) {
			Species what = species == Species.RATKING ? Species.GNAWER : Species.GHOUL; cooldown = 260;
			if (world.getEntitiesByClass(Critter.class, getBoundingBox().expand(16), c -> c.species == what).size() < 4) for (int i = 0; i < 2; i++) { Critter c = Arachnophobia.CRITTERS.get(what).create(world, net.minecraft.entity.SpawnReason.MOB_SUMMONED); if (c == null) continue; double a = random.nextDouble() * 6.28; c.refreshPositionAndAngles(getX() + Math.cos(a) * 2, getY(), getZ() + Math.sin(a) * 2, 0, 0); if (!world.isSpaceEmpty(c)) continue; c.setTarget(foe); world.spawnEntity(c); Fx.at(world, Fx.Kind.PILLAR, tone(), c.getPos(), .6, 20); }
			world.sendEntityStatus(this, (byte) 100); return;
		}
		if (t.is(Habit.GRAB) && d > 12 && d < 120 && canSee(foe) && random.nextInt(24) == 0) { cooldown = 120; world.sendEntityStatus(this, (byte) 100); Fx.at(world, Fx.Kind.THREAD, tone(), getEyePos(), Fx.middle(foe), .14, 12); playSound(SoundEvents.ENTITY_FROG_TONGUE, 1.4f, .7f); Vec3d v = getPos().subtract(foe.getPos()); foe.addVelocity(v.x * .15, .25, v.z * .15); foe.velocityModified = true; foe.damage(world, getDamageSources().mobAttack(this), (float) species.damage * .5f); return; }
		if (d < 9 || d > 260 || !canSee(foe) || swing > 0) return;
		if (t.is(Habit.SPIT) || t.is(Habit.WEB)) { cooldown = 70 + random.nextInt(40); world.sendEntityStatus(this, (byte) 100); throwAt(world, foe, t.is(Habit.WEB) ? WebShot.Type.WEB : WebShot.Type.VENOM); }
		else if (t.is(Habit.VIAL)) { cooldown = species == Species.BOLTSMAN || species == Species.GOBLINHUNTER ? 42 : 75; swing = t.windup; far = true; prey = foe; thrown = foe.getPos(); if (species == Species.FIREBRAND) Fx.at(world, Fx.Kind.RUNE, Fx.CINDER, thrown, 2.4, t.windup + 4); world.sendEntityStatus(this, (byte) 100); getNavigation().stop(); }
		else if (t.is(Habit.BEAM)) { cooldown = 95; Fx.at(world, Fx.Kind.BURST, species.arachnid() ? 0x39D6E0 : 0xE8323A, getEyePos(), 1, 12); swing = Math.max(11, t.windup); far = true; prey = foe; world.sendEntityStatus(this, (byte) 100); playSound(SoundEvents.ENTITY_WARDEN_SONIC_CHARGE, .7f, 1.6f); }
	}
	private boolean prey(LivingEntity e) { return e != this && e.isAlive() && !(e instanceof SpiderMob) && !(e instanceof Critter c && c.species.hostile) && !(e instanceof PlayerEntity p && (p.isCreative() || p.isSpectator())); }
	/** The swing under way ends in a throw, not in a bite. */
	private boolean far;
	private Vec3d thrown = Vec3d.ZERO;
	private void throwAt(ServerWorld world, LivingEntity t, WebShot.Type type) {
		WebShot s = new WebShot(world, this, type); Vec3d d = t.getEyePos().add(0, -.3, 0).subtract(getEyePos());
		s.setPosition(getEyePos()); s.damage = (float) species.damage * .7f; s.setVelocity(d.x, d.y + d.horizontalLength() * .11, d.z, 1.3f, 3); world.spawnEntity(s); playSound(Arachnophobia.sound("web_shoot"), .9f, 1.1f);
	}
	private void release(ServerWorld world, LivingEntity t) {
		far = false;
		if (species == Species.BOLTSMAN || species == Species.GOBLINHUNTER) { if (canSee(t)) Banner.bolt(world, this, t, species.damage, species == Species.BOLTSMAN ? 2.2f : 1.7f, 5); return; }
		if (species == Species.FIREBRAND) { // it lands where you stood when he drew back his arm
			Fx.at(world, Fx.Kind.COMET, Fx.CINDER, getEyePos(), thrown.add(0, .3, 0), .5, 6); Fx.at(world, Fx.Kind.BURST, Fx.CINDER, thrown.add(0, .5, 0), 2.6, 14); world.spawnParticles(ParticleTypes.LAVA, thrown.x, thrown.y + .3, thrown.z, 18, .8, .2, .8, 0); world.playSound(null, BlockPos.ofFloored(thrown), SoundEvents.ENTITY_FIREWORK_ROCKET_BLAST, net.minecraft.sound.SoundCategory.HOSTILE, 1.4f, .6f);
			for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, net.minecraft.util.math.Box.of(thrown.add(0, 1, 0), 4.8, 3, 4.8), this::prey)) if (e.damage(world, getDamageSources().mobAttack(this), (float) species.damage)) e.setOnFireFor(4); return;
		}
		if (species.is(Habit.VIAL)) { // a green glass that breaks into a cloud where you stood
			net.minecraft.entity.AreaEffectCloudEntity c = new net.minecraft.entity.AreaEffectCloudEntity(world, t.getX(), t.getY(), t.getZ()); boolean sick = random.nextBoolean();
			c.setOwner(this); c.setRadius(2.6f); c.setDuration(110); c.setWaitTime(14); c.setRadiusGrowth(-.012f); c.addEffect(new StatusEffectInstance(sick ? StatusEffects.POISON : StatusEffects.WEAKNESS, 90, sick ? 1 : 0)); c.addEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 1));
			world.spawnEntity(c); world.playSound(null, t.getBlockPos(), SoundEvents.ENTITY_SPLASH_POTION_BREAK, net.minecraft.sound.SoundCategory.HOSTILE, 1, .8f); return;
		}
		Vec3d a = getEyePos(), b = t.getBoundingBox().getCenter(); if (!canSee(t) || a.distanceTo(b) > 18) return;
		Fx.at(world, Fx.Kind.BEAM, species.arachnid() ? 0x39D6E0 : 0xE8323A, a, b, .20, 12);
		playSound(SoundEvents.ENTITY_WARDEN_SONIC_BOOM, .6f, 1.7f);
		if (t.damage(world, getDamageSources().indirectMagic(this, this), (float) species.damage)) { for (Traits.Touch q : species.traits().touch) t.addStatusEffect(new StatusEffectInstance(q.what(), q.ticks(), q.level()), this); Vec3d d = b.subtract(a).normalize(); t.addVelocity(d.x * .5, .25, d.z * .5); t.velocityModified = true; }
	}

	/** The colour its blows leave in the air. */
	int tone() {
		String n = species.name();
		if (n.startsWith("ENDER") || n.startsWith("AMETHYST") || n.equals("RIFTWALKER")) return Fx.VOID; if (n.startsWith("NETHER") || n.startsWith("LAVA") || n.startsWith("EMBER") || n.startsWith("SLAG") || n.startsWith("ASHKN") || n.startsWith("CANDLEH") || n.startsWith("HELL") || n.startsWith("SOOT")) return Fx.CINDER; if (n.startsWith("VENOM") || n.startsWith("RAD") || n.startsWith("MOSS") || n.startsWith("PLAGUE") || n.startsWith("MIRE") || n.startsWith("HOOD") || n.startsWith("BLOATER") || n.startsWith("ROOT") || n.startsWith("THORNL") || n.startsWith("GECKO")) return Fx.VENOM; if (n.startsWith("CRYSTALM") || n.startsWith("VOIDW") || n.startsWith("PANTHER") || n.startsWith("FACELESS")) return Fx.VOID;
		if (n.startsWith("FROST")) return Fx.ICE; if (n.startsWith("STORM")) return Fx.STORM; if (n.startsWith("EMPTY") || n.startsWith("MOONP") || n.startsWith("SAILOR")) return Fx.SOUL; if (n.startsWith("GHOST") || n.startsWith("SCULK") || n.equals("WRAITH") || n.startsWith("BONESTEED")) return Fx.SOUL; if (n.startsWith("SHADOW") || n.equals("LURKER")) return Fx.SHADOW; if (n.startsWith("GILDED")) return Fx.GOLD; if (n.startsWith("SILK") || n.startsWith("WEB")) return Fx.WEB; if (n.startsWith("BONE") || n.startsWith("GRAVE")) return Fx.BONE;
		return Fx.BLOOD;
	}
	private void wake(ServerWorld world, PlayerEntity by) {
		if (species != Species.MIMIC) {
			dataTracker.set(ASLEEP, false); if (species.flies) { setNoGravity(true); setVelocity(0, .5, 0); }
			world.sendEntityStatus(this, (byte) 100); playSound(getAmbientSound(), 1.8f, .7f); setTarget(by);
			world.spawnParticles(ParticleTypes.CLOUD, getX(), getBodyY(.4), getZ(), 14, getWidth() * .4, .3, getWidth() * .4, .03);
			return;
		}
		dataTracker.set(ASLEEP, false);
		world.sendEntityStatus(this, (byte) 100);
		playSound(SoundEvents.BLOCK_CHEST_OPEN, 1, .5f);
		playSound(Arachnophobia.sound("mimic_idle"), 1.6f, .8f);
		setTarget(by); prey = by; swing = 7;
	}

	private boolean watchedBy(PlayerEntity p) {
		Vec3d look = p.getRotationVec(1), to = getEyePos().subtract(p.getEyePos());
		return look.dotProduct(to.normalize()) > .80 && p.canSee(this);
	}

	private void blink(ServerWorld world, LivingEntity t) {
		cooldown = 90;
		Vec3d behind = t.getPos().subtract(t.getRotationVec(1).multiply(1, 0, 1).normalize().multiply(2.6));
		world.spawnParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY() + 1.5, getZ(), 50, .4, 1, .4, .1);
		if (teleport(behind.x, t.getY(), behind.z, false)) { playSound(Arachnophobia.sound("void_blink"), 1, 1); world.spawnParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY() + 1.5, getZ(), 50, .4, 1, .4, .1); }
	}

	private void trample(ServerWorld w, float damage) { double moved = getPos().subtract(lastPos).horizontalLength() / 4; lastPos = getPos(); if (species == Species.THORNBOAR || species == Species.CRYSTALBACK || species == Species.EMBERTORT) Tamed.trample(w, this, moved * (species == Species.THORNBOAR ? 1.2 : 2.2), damage); }

	/** The blow itself, after the wind-up. */
	private void land(ServerWorld world, LivingEntity t) {
		if (species.golem()) { // two fists on the ground: nobody in front of them walks away
			Vec3d f = t.getPos().subtract(getPos()).multiply(1, 0, 1); double far = Math.min(getWidth() * .5 + 1.4, f.length()); Vec3d at = getPos().add(f.normalize().multiply(far)); boolean any = false;
			for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, new net.minecraft.util.math.Box(at, at).expand(2.6, 2.4, 2.6), e -> e == t || e != this && e.isAlive() && Folk.foe(e) && !(e instanceof Critter c && c.isTame()))) { e.timeUntilRegen = 0; strike(world, e); any = true; }
			if (any || squaredDistanceTo(t) < 64) { playSound(Arachnophobia.sound("slam"), 1.3f, 1.1f); Fx.at(world, Fx.Kind.CRACK, tone(), at, 2.2, 60); Fx.at(world, Fx.Kind.RING, tone(), at, 2.8, 10); }
			return;
		}
		if (species == Species.WEBPRIEST) {
			for (int i = -1; i <= 1; i++) {
				WebShot s = new WebShot(world, this, i == 0 ? WebShot.Type.VENOM : WebShot.Type.WEB);
				Vec3d d = t.getEyePos().add(0, -.2, 0).subtract(getEyePos());
				s.setPosition(getEyePos()); s.damage = (float) species.damage; s.setVelocity(d.x, d.y + d.horizontalLength() * .11, d.z, 1.35f, 1.5f);
				s.setVelocity(s.getVelocity().rotateY(i * .16f));
				world.spawnEntity(s);
			}
			return;
		}
		if (far) { release(world, t); return; }
		if (species.is(Habit.SLAM)) { playSound(Arachnophobia.sound("slam"), 1.4f, 1); for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, getBoundingBox().expand(2.6, 1, 2.6), e -> e != this && e.isOnGround() && !(e instanceof Critter c && c.species.hostile) && !(e instanceof SpiderMob))) { strike(world, e); e.addVelocity(0, .45, 0); e.velocityModified = true; } Fx.at(world, Fx.Kind.RING, tone(), getPos(), 4.2, 12); Fx.at(world, Fx.Kind.CRACK, tone(), getPos(), 3, 60); return; }
		double reach = getWidth() + t.getWidth() + (species == Species.RIFTWALKER || species == Species.CRYSTALBACK ? 2.2 : 1.2);
		if (squaredDistanceTo(t) > reach * reach) return;
		strike(world, t);
	}

	/** Hunger and the hours: hunters take the small and peaceful, butterflies sleep at night, moths by day. True: it rests. */
	private int hunger = 1200, rest;
	/** Down on the grass or the water for a while, up again when somebody comes too near. */
	private boolean perches(ServerWorld world) {
		boolean owl = species == Species.BARN_OWL || species == Species.SNOWY_OWL, water = isTouchingWater(); PlayerEntity p = world.getClosestPlayer(this, 4.5);
		if (hurtTime > 0 || p != null && !p.isSneaking() && !p.isSpectator() || water && !species.floats()) { if (rest > 0 || isOnGround() || water) { goal = getPos().add(random.nextGaussian() * 6, 6, random.nextGaussian() * 6); setVelocity(getVelocity().add(0, .22, 0)); } rest = 0; return false; }
		if (rest <= 0) { if (random.nextInt(world.isNight() != owl ? 40 : 420) != 0) return false; rest = 260 + random.nextInt(420); }
		if (rest < 3 && world.isNight() != owl) rest = 200; // the whole night through
		if (--rest == 0) { goal = getPos().add(random.nextGaussian() * 8, 5, random.nextGaussian() * 8); setVelocity(getVelocity().add(0, .3, 0)); return false; }
		getNavigation().stop(); Vec3d v = getVelocity();
		if (water) setVelocity(v.x * .9, getFluidHeight(net.minecraft.registry.tag.FluidTags.WATER) > getHeight() * .3 ? .05 : -.02, v.z * .9); else setVelocity(isOnGround() ? new Vec3d(0, -.06, 0) : new Vec3d(v.x * .94, Math.max(-.16, v.y - .03), v.z * .94));
		return true;
	}
	private boolean nature(ServerWorld world) {
		if (species.mini || species.folk() || species.exo() || isTame() || hasPassengers()) return false;
		if (hunger > 0) hunger--;
		else if (species.hostile && !species.rot() && getTarget() == null && age % 80 == getId() % 80) {
			java.util.List<Critter> l = world.getEntitiesByClass(Critter.class, getBoundingBox().expand(12, 4, 12), c -> !c.species.hostile && !c.species.mini && !c.species.folk() && !c.species.exo() && !c.isTame() && !c.hasCustomName() && c.species.width <= species.width && !c.getCommandTags().contains("caravan"));
			if (l.size() > 2) setTarget(l.get(random.nextInt(l.size()))); else hunger = 400; // the last ones are left alone
		}
		if (species.bird()) return perches(world);
		if (!species.flies || species.hostile || world.getRegistryKey() != World.OVERWORLD || hurtTime > 0) return false;
		boolean moth = switch (species) { case DEATHHEAD, SOULMOTH, FROSTMOTH, MOONMOTH, FIREFLY, EMBERWING, VOIDMOTH, DREADBAT -> true; default -> false; };
		if (world.isNight() == moth || world.isRaining() && moth || world.getClosestPlayer(this, 4) != null) return false;
		getNavigation().stop(); goal = Vec3d.ZERO; setVelocity(isOnGround() ? new Vec3d(0, -.04, 0) : getVelocity().multiply(.8, 0, .8).add(0, -.09, 0)); return true; // down it glides, and there it stays
	}
	@Override public boolean onKilledOther(ServerWorld world, LivingEntity other) { if (!(other instanceof PlayerEntity)) { hunger = 9000 + random.nextInt(6000); heal(6); } return super.onKilledOther(world, other); }

	private void fly(ServerWorld world) {
		LivingEntity target = getTarget();
		double speed = species.speed * .55;
		if (target != null && species.hostile) {
			speed = species.speed;
			getLookControl().lookAt(target, 30f, 30f);
			goal = species.is(Habit.BEAM) ? target.getPos().add(getPos().subtract(target.getPos()).multiply(1, 0, 1).normalize().multiply(9)).add(0, 4, 0) : cooldown > 10 && swing == 0 ? target.getPos().add(getPos().subtract(target.getPos()).normalize().multiply(5)).add(0, 3, 0) : target.getEyePos().add(0, -.4, 0);
			if (species == Species.HARPY && cooldown <= 10) speed *= squaredDistanceTo(target) > 9 ? 1.9 : 1.3; // the stoop
			if (!species.is(Habit.BEAM) && (squaredDistanceTo(target) < 3.2 + species.width * species.width || getBoundingBox().expand(.6).intersects(target.getBoundingBox())) && cooldown == 0) { tryAttack(world, target); cooldown = 34; }
			if (species == Species.SHRIEKER && --scream <= 0 && squaredDistanceTo(target) < 144) { scream = 190; playSound(Arachnophobia.sound("h_scream"), 1f, 1.1f); target.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 90, 0), this); }
		} else if (isTame() && Tamed.master(this) != null) {
			PlayerEntity m = Tamed.master(this); double far = squaredDistanceTo(m);
			if (stays()) { setVelocity(getVelocity().multiply(.8)); return; }
			if (far > 1600) requestTeleport(m.getX(), m.getY() + 3, m.getZ());
			goal = far > 30 ? m.getPos().add(0, 2.6, 0) : age % 60 == 0 ? m.getPos().add(random.nextGaussian() * 4, 2.6, random.nextGaussian() * 4) : goal; if (far > 100) speed *= 2.2;
		} else if (goal == Vec3d.ZERO || squaredDistanceTo(goal) < 3 || horizontalCollision || random.nextInt(160) == 0) {
			goal = getPos().add(random.nextGaussian() * 12, random.nextGaussian() * 3, random.nextGaussian() * 12);
			if (world.getBlockState(BlockPos.ofFloored(goal)).isOpaque()) goal = getPos().add(0, 2, 0);
			int below = 0;
			while (below < 14 && world.isAir(getBlockPos().down(below + 1))) below++;
			if (below >= 14) goal = goal.add(0, -5, 0); else if (below < 3) goal = goal.add(0, 3, 0);
		}
		Vec3d d = goal.subtract(getPos());
		if (d.lengthSquared() < .2) return;
		Vec3d v = getVelocity(), want = d.normalize().multiply(speed);
		setVelocity(v.add(want.subtract(v).multiply(.10)));
		setYaw(net.minecraft.util.math.MathHelper.stepUnwrappedAngleTowards(getYaw(), (float) Math.toDegrees(Math.atan2(-d.x, d.z)), 9));
		bodyYaw = getYaw();
	}

	/** Its hour of the sea, or its prey or its friend is in there. */
	private boolean dives() { return species.hauls() && !hasVehicle() && (getTarget() != null ? getTarget().isTouchingWater() : isTame() ? Tamed.master(this) != null && Tamed.master(this).isTouchingWater() : (age + getId() * 37 & 0xFFF) < 2700); }
	public boolean wet() { return species != null && species.traits() != null && species.traits().wet(); }
	/** In the water, or for a strider on it. */
	public boolean afloat() { return isTouchingWater() || species.is(Habit.SKATE) && getWorld().getFluidState(BlockPos.ofFloored(getX(), getY() - .3, getZ())).isIn(net.minecraft.registry.tag.FluidTags.WATER); }
	@Override public boolean isPushedByFluids() { return !wet() && super.isPushedByFluids(); }
	private boolean water(ServerWorld w, Vec3d p) { return w.getFluidState(BlockPos.ofFloored(p)).isIn(net.minecraft.registry.tag.FluidTags.WATER); }
	/** Strokes: a push, a glide, another push. Striders stay in the plane of the surface, swimmers go anywhere the water is. */
	/** Stands where it broke through, turns after its prey, and comes down on it. */
	private void arm(ServerWorld w) {
		getNavigation().stop(); setVelocity(0, Math.min(0, getVelocity().y), 0); LivingEntity foe = getTarget() instanceof PlayerEntity p && p.isAlive() ? p : w.getClosestPlayer(this, 24); if (foe instanceof PlayerEntity p && (p.isCreative() || p.isSpectator())) foe = null;
		if (foe == null) return; Vec3d d = foe.getPos().subtract(getPos()).multiply(1, 0, 1); if (swing == 0 || swing > 6) { float yaw = net.minecraft.util.math.MathHelper.stepUnwrappedAngleTowards(getYaw(), (float) Math.toDegrees(Math.atan2(-d.x, d.z)), 9); setYaw(yaw); bodyYaw = headYaw = yaw; }
		if (swing > 0) { if (--swing == 0) { double a = Math.toRadians(getYaw()); Vec3d f = new Vec3d(-Math.sin(a), 0, Math.cos(a)); playSound(Arachnophobia.sound("slam"), 1.1f, 1.1f); Vec3d at = getPos().add(f.multiply(2.6)); Fx.at(w, Fx.Kind.CRACK, 0xD0407A, at, 2.4, 50); Fx.at(w, Fx.Kind.RING, 0xD0407A, at, 3, 10);
			for (LivingEntity e : w.getEntitiesByClass(LivingEntity.class, getBoundingBox().expand(5, .5, 5), this::mine)) if (!(e instanceof Critter)) { Vec3d v = e.getPos().subtract(getPos()).multiply(1, 0, 1); double along = v.dotProduct(f); if (along > -.2 && along < 5.2 && v.subtract(f.multiply(along)).length() < 1.3) blow(w, e, 1, .7, .4); } cooldown = 26 + random.nextInt(14); } }
		else if (cooldown == 0 && d.length() < 5) { swing = 13; w.sendEntityStatus(this, (byte) 100); playSound(Arachnophobia.sound("squid_idle"), 1.2f, .7f); }
	}

	private void paddle(ServerWorld world) {
		if (this instanceof Brute b) { b.swim(world); return; }
		boolean flat = species.is(Habit.SKATE); LivingEntity foe = getTarget(); if (foe != null && (!foe.isAlive() || !foe.isTouchingWater() && !(foe.getVehicle() instanceof net.minecraft.entity.vehicle.AbstractBoatEntity) && squaredDistanceTo(foe) > 9)) foe = null;
		getNavigation().stop(); double y = flat ? getY() - .3 : getY();
		PlayerEntity near = species.is(Habit.SHY) ? world.getClosestPlayer(this, 6) : null;
		if (foe != null) { goal = foe.getPos().add(0, foe.getHeight() * .4, 0); getLookControl().lookAt(foe, 30, 30); double r = getWidth() * .7 + foe.getWidth() + .9; if (squaredDistanceTo(foe) < r * r && cooldown == 0) { cooldown = 26; tryAttack(world, foe); } }
		else if (near != null && !near.isSneaking() && age % 6 == 0) goal = getPos().add(getPos().subtract(near.getPos()).multiply(1, flat ? 0 : .3, 1).normalize().multiply(8));
		else if (goal == Vec3d.ZERO || squaredDistanceTo(goal.x, flat ? getY() : goal.y, goal.z) < 1.4 || horizontalCollision || random.nextInt(120) == 0) {
			Critter mate = species.fish() && random.nextInt(4) != 0 ? world.getEntitiesByClass(Critter.class, getBoundingBox().expand(9), c -> c != this && c.species == species && c.goal != Vec3d.ZERO).stream().findFirst().orElse(null) : null; // a shoal has one mind
			if (mate != null && squaredDistanceTo(mate.goal) > 3) goal = mate.goal.add(random.nextGaussian() * .8, random.nextGaussian() * .5, random.nextGaussian() * .8);
			else for (int i = 0; i < 8; i++) { Vec3d q = new Vec3d(getX() + random.nextGaussian() * (7 + getWidth() * 3), flat ? y : getY() + random.nextGaussian() * 2.4, getZ() + random.nextGaussian() * 7); if (water(world, q) && water(world, getPos().lerp(q, .5).add(0, flat ? -.3 : 0, 0))) { goal = q; break; } }
		}
		if (foe == null && isTame() && !stays() && Tamed.master(this) instanceof PlayerEntity m && m.isTouchingWater() && squaredDistanceTo(m) > 40 && squaredDistanceTo(m) < 4000) goal = m.getPos().add(0, m.getHeight() * .3, 0); // where its friend swims, it swims
		if (getCommandTags().contains(SHADE)) { goal = getPos().add(way.multiply(9)); if (age > 260) { discard(); return; } }
		Vec3d d = goal.subtract(getPos()); if (flat) d = d.multiply(1, 0, 1); if (d.lengthSquared() < .1) return;
		float yaw = net.minecraft.util.math.MathHelper.stepUnwrappedAngleTowards(getYaw(), (float) Math.toDegrees(Math.atan2(-d.x, d.z)), 14); setYaw(yaw); bodyYaw = yaw;
		if (Combat.stunned(this)) return;
		int beat = foe != null ? 9 : near != null ? 8 : 24; if ((age + getId()) % beat != 0) return;
		Vec3d push = d.normalize().multiply(species.speed * (foe != null || near != null ? 1.15 : .6)), ahead = getPos().add(push.normalize().multiply(getWidth() * .5 + .8));
		if (!water(world, new Vec3d(ahead.x, flat ? y : ahead.y, ahead.z))) { goal = Vec3d.ZERO; return; }
		setVelocity(getVelocity().add(push)); if (flat) world.spawnParticles(ParticleTypes.SPLASH, getX(), getY() + .05, getZ(), 3, getWidth() * .4, 0, getWidth() * .4, 0);
	}

	@Override
	public void travel(Vec3d input) {
		if ((wet() && !species.is(Habit.BOTTOM) || dives()) && isLogicalSideForUpdatingMovement() && afloat()) {
			Vec3d v = getVelocity();
			if (species.is(Habit.SKATE)) {
				BlockPos b = BlockPos.ofFloored(getX(), getY() - .3, getZ()); while (getWorld().getFluidState(b.up()).isIn(net.minecraft.registry.tag.FluidTags.WATER) && b.getY() < getY() + 3) b = b.up();
				double top = b.getY() + getWorld().getFluidState(b).getHeight(getWorld(), b); v = new Vec3d(v.x, net.minecraft.util.math.MathHelper.clamp((top + .02 - getY()) * .4, -.2, .25), v.z);
			} else if (!(this instanceof Brute) && !isSubmergedInWater() && v.y > -.02) v = v.add(0, -.02, 0);
			setVelocity(v); move(net.minecraft.entity.MovementType.SELF, v); v = getVelocity(); setVelocity(v.x * .93, v.y * .86, v.z * .93); fallDistance = 0; updateLimbs(false);
			return;
		}
		if (species.is(Habit.BOTTOM) && isTouchingWater() && isLogicalSideForUpdatingMovement()) { // heavy enough to walk down there as we do here
			updateVelocity((float) (getMovementSpeed() * .11 / .1 * .1), input); move(net.minecraft.entity.MovementType.SELF, getVelocity()); Vec3d v = getVelocity(); double up = horizontalCollision ? .24 : v.y - .035; setVelocity(v.x * .62, Math.max(-.22, up), v.z * .62); fallDistance = 0; updateLimbs(false);
			return;
		}
		if (!species.flies) {
			super.travel(input);
			if (species == Species.EMBERTORT && saddled() && isInLava() && getControllingPassenger() != null) { Vec3d v = getVelocity(); double q = Math.toRadians(getYaw()); setVelocity(v.x * .6 - Math.sin(q) * input.z * .16, Math.min(.12, v.y + .06), v.z * .6 + Math.cos(q) * input.z * .16); } // it swims in fire as others do in water
			return;
		}
		if (getControllingPassenger() instanceof PlayerEntity rider) { // up and down with the eyes
			Vec3d look = rider.getRotationVec(1), side = new Vec3d(Math.cos(Math.toRadians(getYaw())), 0, Math.sin(Math.toRadians(getYaw())));
			Vec3d want = look.multiply(input.z > 0 ? species.traits() != null ? species.traits().ride : .62 : input.z < 0 ? -.15 : 0).add(side.multiply(Math.signum(input.x) * .2));
			setVelocity(getVelocity().lerp(want, .12)); move(net.minecraft.entity.MovementType.SELF, getVelocity()); updateLimbs(false); fallDistance = 0; rider.fallDistance = 0;
			return;
		}
		move(net.minecraft.entity.MovementType.SELF, getVelocity());
		setVelocity(getVelocity().multiply(.95));
		updateLimbs(false);
	}

	@Override
	public boolean tryAttack(ServerWorld world, Entity target) {
		if (species.windup() == 0 || !(target instanceof LivingEntity e)) { world.sendEntityStatus(this, (byte) 100); return strike(world, target); }
		if (swing > 0) return false;
		world.sendEntityStatus(this, (byte) 100);
		swing = species.windup(); prey = e;
		return true;
	}

	private boolean strike(ServerWorld world, Entity target) {
		boolean hit = super.tryAttack(world, target);
		if (hit) Fx.at(world, species.arachnid() || species.width < .8 ? Fx.Kind.SPLASH : Fx.Kind.CLAWS, tone(), Fx.middle(target), Fx.middle(target).subtract(getPos()).normalize(), .6 + getWidth() * .5, 9);
		if (hit && target instanceof LivingEntity e && species.traits() != null) {
			Traits t = species.traits();
			for (Traits.Touch q : t.touch) e.addStatusEffect(new StatusEffectInstance(q.what(), q.ticks(), q.level()), this);
			if (t.fire > 0) e.setOnFireFor(t.fire); if (t.freeze > 0) e.setFrozenTicks(Math.min(400, e.getFrozenTicks() + t.freeze));
			if (t.is(Habit.LEECH)) { heal((float) species.damage); world.spawnParticles(ParticleTypes.DAMAGE_INDICATOR, e.getX(), e.getBodyY(.6), e.getZ(), 5, .2, .2, .2, .05); }
			if (t.is(Habit.SHOCK)) { Fx.at(world, Fx.Kind.BOLT, Fx.STORM, Fx.middle(this), Fx.middle(e), .10, 9); playSound(SoundEvents.ENTITY_LIGHTNING_BOLT_IMPACT, .5f, 1.8f); for (LivingEntity n : world.getEntitiesByClass(LivingEntity.class, e.getBoundingBox().expand(4), n -> n != e && n != this && !(n instanceof Critter c && c.species.hostile))) { n.damage(world, getDamageSources().indirectMagic(this, this), 3); Fx.at(world, Fx.Kind.BOLT, Fx.STORM, Fx.middle(e), Fx.middle(n), .08, 9); } }
		}
		if (hit && target instanceof LivingEntity e) switch (species) {
			case IRON_COLOSSUS, SAND_GUARDIAN, SNOW_TITAN, COPPER_SENTINEL, ROYAL_GOLEM, OBSIDIAN_GOLEM, MOSS_GOLEM -> { e.addVelocity(0, species == Species.IRON_COLOSSUS ? .62 : .32, 0); e.velocityModified = true; playSound(SoundEvents.ENTITY_IRON_GOLEM_ATTACK, 1, .7f); playSound(Arachnophobia.sound("slam"), .7f, 1.2f); if (species == Species.COPPER_SENTINEL) { int n = 0; for (LivingEntity q : world.getEntitiesByClass(LivingEntity.class, e.getBoundingBox().expand(6), q -> q != e && Folk.foe(q))) { if (n++ == 3) break; Fx.at(world, Fx.Kind.BOLT, Fx.STORM, Fx.middle(e), Fx.middle(q), .10, 9); q.damage(world, getDamageSources().indirectMagic(this, this), 6); } } }
			case MIRELURK, HOODSNAKE -> e.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 80, 0), this);
			case EMBERTORT, EMBERLING -> e.setOnFireFor(4);
			case SPOREBACK -> e.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 100, 0), this);
			case COCOONED -> e.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 1), this);
			case GNAWER -> { if (random.nextInt(4) == 0) e.addStatusEffect(new StatusEffectInstance(StatusEffects.HUNGER, 160, 0), this); }
			case CRYSTALBACK -> { e.addVelocity(0, .55, 0); e.velocityModified = true; playSound(Arachnophobia.sound("slam"), .8f, 1.4f); }
			case RIFTWALKER -> e.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 80, 0), this);
			default -> { }
		}
		return hit;
	}

	/** Client: up to which tick of its end the noises have been made. */
	public int cued;
	/** Those whose end is a scene of its own: see endings.py, where it is a hundred ticks long; here it is played faster. */
	public static final int SCENE = 60;
	public boolean staged() { return species.mini || species == Species.HUNTER || species == Species.ABYSSAL || species == Species.GHOST_CAPTAIN; }
	@Override protected void updatePostDeath() { if (!staged()) { if (deathTime < 12) deathTime = 12; super.updatePostDeath(); return; } if (++deathTime >= SCENE && !getWorld().isClient && !isRemoved()) { getWorld().sendEntityStatus(this, (byte) 60); remove(net.minecraft.entity.Entity.RemovalReason.KILLED); } }
	@Override
	public void onDeath(DamageSource source) {
		super.onDeath(source);
		if (species == Species.KRAKEN_ARM && getWorld() instanceof ServerWorld w) for (Critter c : w.getEntitiesByClass(Critter.class, getBoundingBox().expand(48), c -> c.species == Species.KRAKEN && c.isAlive())) { c.damage(w, getDamageSources().magic(), c.getMaxHealth() * .03f); c.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 2)); c.playSound(Arachnophobia.sound("kraken_hurt"), 3, 1); }
		if (species.is(Habit.EXPLODE) && getWorld() instanceof ServerWorld w) { Fx.at(w, Fx.Kind.BURST, tone(), Fx.middle(this), 4, 16); Fx.at(w, Fx.Kind.SPLASH, tone(), Fx.middle(this), 2.6, 22); Fx.at(w, Fx.Kind.SMOKE, 0x4E6A2C, getPos().add(0, .5, 0), 3, 50); playSound(SoundEvents.ENTITY_GENERIC_EXPLODE.value(), 1, 1.2f); for (LivingEntity e : w.getEntitiesByClass(LivingEntity.class, getBoundingBox().expand(3.2), this::prey)) { e.damage(w, getDamageSources().mobAttack(this), 10); e.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 120, 1)); } }
		if (species.is(Habit.RADIATE) && getWorld() instanceof ServerWorld w) { net.minecraft.entity.AreaEffectCloudEntity c = new net.minecraft.entity.AreaEffectCloudEntity(w, getX(), getY(), getZ()); c.setRadius(3); c.setDuration(160); c.setRadiusGrowth(-.01f); c.addEffect(new StatusEffectInstance(StatusEffects.WITHER, 80, 1)); w.spawnEntity(c); }
		if (species == Species.COCOONED && getWorld() instanceof ServerWorld w) for (int i = 0; i < 2; i++) Fear.spawn(w, Kind.SPIDERLING, getX(), getY() + .6, getZ(), source.getAttacker() instanceof net.minecraft.server.network.ServerPlayerEntity p ? p : null);
	}

	/** Client side: which clip plays and since when. */
	public int clip;
	/** Head down and forward; three blows and a shove; the tail all around; a rush through the water; a shout that stuns; a cloud and away. */
	public enum Feat { GORE, MAUL, TAIL, DASH, SONIC, INK }
	private int art, act; private Vec3d way = Vec3d.ZERO; private Feat doing; private final java.util.Set<Integer> felt = new java.util.HashSet<>();
	/** It only goes by: straight on, looking at nobody. */
	static final String SHADE = "a_shade";
	void pass(Vec3d d) { way = d.normalize(); goal = getPos().add(way.multiply(9)); addCommandTag(SHADE); setYaw((float) Math.toDegrees(Math.atan2(-d.x, d.z))); bodyYaw = headYaw = getYaw(); }
	/** For the tests: how often it has used it. */
	public int feats;
	private void begin(ServerWorld w, Feat f, LivingEntity foe) { doing = f; act = 0; art = 90 + random.nextInt(60); feats++; swing = 0; felt.clear(); way = foe.getPos().subtract(getPos()).multiply(1, f == Feat.DASH ? 1 : 0, 1).normalize(); w.sendEntityStatus(this, (byte) 101); playSound(getAmbientSound() == null ? SoundEvents.ENTITY_GENERIC_SPLASH : getAmbientSound(), 1.6f, .9f * species.key()); }
	private boolean mine(LivingEntity e) { return e != this && e.isAlive() && !e.getUuid().equals(owner()) && !(isTame() && e instanceof Critter c && c.isTame()) && !(e instanceof PlayerEntity p && (p.isCreative() || p.isSpectator())); }
	private void blow(ServerWorld w, LivingEntity e, double power, double far, double up) { e.timeUntilRegen = 0; if (e.damage(w, getDamageSources().mobAttack(this), (float) (species.damage * power))) { Vec3d d = e.getPos().subtract(getPos()).multiply(1, 0, 1).normalize(); e.addVelocity(d.x * far, up, d.z * far); e.velocityModified = true; Fx.at(w, Fx.Kind.CLAWS, tone(), Fx.middle(e), d, .7 + getWidth() * .4, 9); } }
	/** True while it is busy with it. */
	private boolean feat(ServerWorld w) {
		if (species == Species.ABYSSAL && getCommandTags().contains(SHADE)) { setTarget(null); return false; }
		Feat f = species.feat(); if (f == null || species.mini) return false; if (art > 0) art--;
		LivingEntity foe = getTarget(); if (f == Feat.INK && hurtTime == 9 && art == 0 && getAttacker() != null && isTouchingWater()) { begin(w, f, getAttacker()); foe = getAttacker(); }
		if (doing == null) {
			if (art > 0 || foe == null || !foe.isAlive() || !mine(foe) || !canSee(foe) || asleep() || hasPassengers()) return false; double d = distanceTo(foe) - getWidth() * .5 - foe.getWidth() * .5;
			boolean go = switch (f) { case GORE -> d < 13 && isOnGround() && Math.abs(foe.getY() - getY()) < 2.5; case MAUL -> d < 1.8; case TAIL -> d < 2.4; case DASH -> d < 15 && foe.isTouchingWater() && isTouchingWater(); case SONIC -> d < 14 && isTouchingWater(); case INK -> false; };
			if (go && random.nextInt(f == Feat.MAUL || f == Feat.TAIL ? 6 : 12) == 0) begin(w, f, foe); else return false;
		}
		act++; getNavigation().stop(); float yaw = (float) Math.toDegrees(Math.atan2(-way.x, way.z));
		if (foe != null && (doing == Feat.GORE && act < 11 || doing == Feat.DASH && act < 7 || doing == Feat.MAUL && act < 22)) { way = foe.getPos().add(0, foe.getHeight() * .3, 0).subtract(getPos()).multiply(1, doing == Feat.DASH ? 1 : 0, 1).normalize(); }
		if (doing != Feat.TAIL && doing != Feat.INK) { setYaw(yaw); bodyYaw = headYaw = yaw; }
		int end = switch (doing) {
			case GORE -> { if (act < 13) { if (act % 4 == 1) w.spawnParticles(ParticleTypes.CLOUD, getX(), getY() + .1, getZ(), 6, .4, .05, .4, .03); setVelocity(0, getVelocity().y, 0); }
				else if (act < 30) { setVelocity(way.x * .62, getVelocity().y, way.z * .62); velocityModified = true; if (act % 3 == 0) w.spawnParticles(ParticleTypes.CLOUD, getX(), getY() + .1, getZ(), 5, .5, .05, .5, .03);
					for (LivingEntity e : w.getEntitiesByClass(LivingEntity.class, getBoundingBox().expand(.7, .2, .7), this::mine)) if (felt.add(e.getId())) { blow(w, e, 1.4, 1.3, .5); playSound(Arachnophobia.sound("heavy_hit"), 1.2f, 1); }
					if (horizontalCollision && act > 16) { playSound(Arachnophobia.sound("slam"), .9f, 1.2f); addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 50, 6)); act = 38; } }
				yield 38; }
			case MAUL -> { if (act == 8 || act == 14 || act == 22) { boolean last = act == 22; playSound(Arachnophobia.sound("pw_slash"), .9f, .8f); for (LivingEntity e : w.getEntitiesByClass(LivingEntity.class, getBoundingBox().expand(1.5, .4, 1.5), this::mine)) if (e.getPos().subtract(getPos()).horizontalLength() < getWidth() * .6 || e.getPos().subtract(getPos()).multiply(1, 0, 1).normalize().dotProduct(way) > .2) blow(w, e, last ? .8 : .5, last ? .9 : .12, last ? .35 : .05); } if (act > 5 && act < 22 && foe != null && distanceTo(foe) > getWidth() * .5 + 1.4) { setVelocity(way.x * .16, getVelocity().y, way.z * .16); velocityModified = true; } yield 30; }
			case TAIL -> { if (act == 11) { playSound(Arachnophobia.sound("heavy_swing"), 1.2f, .9f); Fx.at(w, Fx.Kind.WHIRL, tone(), getPos().add(0, getHeight() * .4, 0), 2.6 + getWidth() * .5, 9); for (LivingEntity e : w.getEntitiesByClass(LivingEntity.class, getBoundingBox().expand(2.6, .3, 2.6), this::mine)) blow(w, e, .9, 1.1, .3); } yield 26; }
			case DASH -> { if (act >= 7 && act < 16) { setVelocity(way.multiply(.72)); velocityModified = true; w.spawnParticles(ParticleTypes.BUBBLE, getX(), getBodyY(.5), getZ(), 10, getWidth() * .4, getHeight() * .3, getWidth() * .4, .02); for (LivingEntity e : w.getEntitiesByClass(LivingEntity.class, getBoundingBox().expand(.6), this::mine)) if (felt.add(e.getId())) { blow(w, e, 1.25, .5, .1); e.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 40, 1), this); playSound(Arachnophobia.sound("bite"), 1.4f, .7f); } } yield 24; }
			case SONIC -> { if (act == 12 && foe != null) { Fx.at(w, Fx.Kind.RING, 0x9AE0F0, getPos().add(0, getHeight() * .4, 0), 7, 16); Fx.at(w, Fx.Kind.BEAM, 0x9AE0F0, getEyePos(), Fx.middle(foe), .4, 10); playSound(SoundEvents.ENTITY_WARDEN_SONIC_BOOM, 1.4f, .7f); blow(w, foe, .8, 1.2, .2); foe.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 4), this); foe.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 120, 0), this); } yield 26; }
			case INK -> { if (act == 4) { Fx.at(w, Fx.Kind.SMOKE, 0x14101E, getPos().add(0, getHeight() * .5, 0), 3.4, 60); w.spawnParticles(ParticleTypes.SQUID_INK, getX(), getBodyY(.5), getZ(), 60, .8, .8, .8, .12); playSound(SoundEvents.ENTITY_SQUID_SQUIRT, 1.4f, .7f); for (LivingEntity e : w.getEntitiesByClass(LivingEntity.class, getBoundingBox().expand(4), this::mine)) if (!(e instanceof Critter c && c.species == species)) { e.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 90, 0), this); e.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 1), this); } setVelocity(way.multiply(-.9)); velocityModified = true; } yield 20; }
		};
		if (act >= end) doing = null;
		return true;
	}

	@Override public void handleStatus(byte status) { if (status == 101) { stroked = age; return; } if (status == 60) return; if (status >= 100 && status < 110) { clipWas = clip; clipAge = attackAge; attackAge = age; clip = status - 100; } else super.handleStatus(status); }

	@Override
	public boolean damage(ServerWorld world, DamageSource source, float amount) {
		if (isTame() && !species.exo() && source.getAttacker() instanceof PlayerEntity by && !(by.isSneaking() && source.getSource() == by)) return false; // no spell and no wide swing hurts a pet, only a hand that means it
		amount = Gift.edge(source, this, amount);
		if (species.fireproof() && source.isIn(DamageTypeTags.IS_FIRE)) return false;
		if (asleep() && source.getAttacker() instanceof PlayerEntity p) wake(world, p);
		if (species.is(Habit.PHASE) && random.nextInt(5) < 2 && !source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) { world.spawnParticles(ParticleTypes.SOUL, getX(), getBodyY(.5), getZ(), 10, .4, .4, .4, .03); playSound(Arachnophobia.sound("void_blink"), .5f, 1.6f); return false; }
		if (species == Species.SHIELDBEARER && swing == 0 && source.getSource() != null && random.nextInt(10) < 7) { double a = Math.toRadians(bodyYaw); Vec3d d = source.getSource().getPos().subtract(getPos()).multiply(1, 0, 1).normalize(); if (d.dotProduct(new Vec3d(-Math.sin(a), 0, Math.cos(a))) > .3) { playSound(SoundEvents.ITEM_SHIELD_BLOCK, 1, .9f + random.nextFloat() * .2f); return false; } } // behind the door: go round him, or wait for the axe
		boolean stung = source.isOf(net.minecraft.entity.damage.DamageTypes.THORNS); // thorns never answer thorns: two jellyfish would sting each other for ever
		if (!stung && species.is(Habit.THORNS) && source.getSource() instanceof LivingEntity e && !e.getUuid().equals(owner())) e.damage(world, getDamageSources().thorns(this), 3);
		if (!stung && species == Species.THORNBOAR && source.getSource() instanceof LivingEntity e) e.damage(world, getDamageSources().thorns(this), 2);
		if (species == Species.DRIFTER && source.getSource() instanceof LivingEntity e) e.addStatusEffect(new StatusEffectInstance(StatusEffects.LEVITATION, 40, 1), this);
		if (species == Species.EMBERTORT && source.getAttacker() instanceof LivingEntity e && !e.getUuid().equals(owner()) && e.distanceTo(this) < 4 && random.nextInt(3) == 0) e.setOnFireFor(2);
		return super.damage(world, source, Hardship.cap(this, world, source, Combat.strike(this, world, source, amount, this, species.mini)));
	}

	/** Shear the silkworm, milk the sporeback. */
	@Override
	protected ActionResult interactMob(PlayerEntity player, Hand hand) {
		ItemStack s = player.getStackInHand(hand);
		if (larva() && species.food() != null && s.isOf(species.food())) { if (!getWorld().isClient) { s.decrementUnlessCreative(1, player); setPersistent(); playSound(SoundEvents.ENTITY_GENERIC_EAT.value(), .7f, 1.8f); hurryUp(1800); } return ActionResult.SUCCESS; } // a fed caterpillar hurries
		if (species.goblin() && Titans.barter(this, player, s)) return ActionResult.SUCCESS;
		ActionResult tamed = hand(player, hand, s);
		if (tamed != null) return tamed;
		if (species.golem() && s.isOf(Banner.mends(species)) && getHealth() < getMaxHealth()) { if (!getWorld().isClient) { heal(30); s.decrementUnlessCreative(1, player); playSound(SoundEvents.ENTITY_IRON_GOLEM_REPAIR, 1, 1); } return ActionResult.SUCCESS; }
		if (species == Species.SILKWORM && s.isOf(Items.SHEARS) && sheared == 0) {
			if (getWorld() instanceof ServerWorld w) {
				sheared = 20 * 60 * 4;
				dropStack(w, new ItemStack(Content.STRONG_SILK, 1 + random.nextInt(3)), .5f);
				playSound(SoundEvents.ENTITY_SHEEP_SHEAR, 1, 1);
				s.damage(1, player, hand == Hand.MAIN_HAND ? net.minecraft.entity.EquipmentSlot.MAINHAND : net.minecraft.entity.EquipmentSlot.OFFHAND);
			}
			return ActionResult.SUCCESS;
		}
		if (species == Species.WOOLBACK && s.isOf(Items.SHEARS) && sheared == 0) {
			if (getWorld() instanceof ServerWorld w) { sheared = 20 * 60 * 5; dropStack(w, new ItemStack(Content.SILK_BLOCK, 1 + random.nextInt(2)), .8f); dropStack(w, new ItemStack(Content.STRONG_SILK, 2 + random.nextInt(3)), .8f); playSound(SoundEvents.ENTITY_SHEEP_SHEAR, 1, 1); s.damage(1, player, LivingEntity.getSlotForHand(hand)); }
			return ActionResult.SUCCESS;
		}
		if (species == Species.MUDLING && (s.isOf(Items.RED_MUSHROOM) || s.isOf(Items.BROWN_MUSHROOM)) && sheared == 0) { // it pays for a meal with whatever it has found
			if (getWorld() instanceof ServerWorld w) {
				sheared = 20 * 60 * 4; s.decrementUnlessCreative(1, player); playSound(SoundEvents.ENTITY_GENERIC_EAT.value(), 1, 1.4f); w.spawnParticles(ParticleTypes.HEART, getX(), getBodyY(1), getZ(), 3, .3, .2, .3, 0);
				Item[] gift = {Items.CLAY_BALL, Items.EMERALD, Items.GOLD_NUGGET, Content.PEARL_BUBBLE, Content.ICHOR, Content.VENOM_GLAND, Items.AMETHYST_SHARD, Content.PLUMPHELM.asItem()}; dropStack(w, new ItemStack(gift[random.nextInt(gift.length)], 1 + random.nextInt(2)), .6f);
			}
			return ActionResult.SUCCESS;
		}
		if (species == Species.SPOREBACK && s.isOf(Items.BOWL) && sheared == 0) {
			if (!getWorld().isClient) { sheared = 20 * 60 * 3; s.decrementUnlessCreative(1, player); player.giveOrDropStack(new ItemStack(Content.CALMING_TEA)); playSound(SoundEvents.ENTITY_MOOSHROOM_MILK, 1, 1); }
			return ActionResult.SUCCESS;
		}
		return super.interactMob(player, hand);
	}

	@Override protected boolean isDisallowedInPeaceful() { return species.hostile && !species.exo() && !isTame(); }
	@Override public boolean canImmediatelyDespawn(double d) { return (species.hostile || species.sea()) && !isTame() && !species.mini; }
	@Override public boolean isPushable() { return !species.mini && super.isPushable(); }
	@Override public float getPathfindingFavor(BlockPos pos, WorldView world) { return 0; }
	/** Whoever lives in water may also begin there: by default the game refuses every mob whose place is wet. */
	@Override public boolean canSpawn(WorldView world) { return wet() ? world.doesNotIntersectEntities(this) : super.canSpawn(world); }
	@Override public boolean handleFallDamage(float distance, float multiplier, DamageSource source) { return !species.flies && species != Species.CRAGRAM && !species.is(Habit.CLIMB) && species != Species.MIRELURK && super.handleFallDamage(distance, multiplier, source); }

	/** Each of them has a throat of its own; only the size of the individual shifts it a little. */
	@Override protected SoundEvent getAmbientSound() { return species == Species.MIMIC && getTarget() == null || asleep() ? null : species.own() != null ? Arachnophobia.sound(species.own() + "_idle") : mute() ? null : species.throat() != null ? species.throat()[0] : species.voice() == null ? SoundEvents.ENTITY_SPIDER_AMBIENT : Arachnophobia.sound(species.voice() + "_idle"); }
	@Override protected SoundEvent getHurtSound(DamageSource source) { return species.own() != null ? Arachnophobia.sound(species.own() + "_hurt") : mute() ? SoundEvents.ENTITY_SILVERFISH_HURT : species.throat() != null ? species.throat()[1] : species.voice() == null ? SoundEvents.ENTITY_SPIDER_HURT : Arachnophobia.sound(species.voice() + "_hurt"); }
	@Override protected SoundEvent getDeathSound() { return species.own() != null ? Arachnophobia.sound(species.own() + "_death") : mute() ? SoundEvents.ENTITY_SILVERFISH_DEATH : species.throat() != null ? species.throat()[2] : species.voice() == null ? SoundEvents.ENTITY_SPIDER_DEATH : Arachnophobia.sound(species.voice() + "_death"); }
	@Override public int getMinAmbientSoundDelay() { return species.mini ? 130 : species.fish() ? 700 : species.hostile ? 180 : 320; }
	@Override protected float getSoundVolume() { return species.mini ? 2.2f : species == Species.HUMPBACK || species == Species.SPERM_WHALE || species == Species.ORCA ? 2.4f : species.fish() ? .5f : .9f; }
	private boolean mute() { return species.traits() != null && species.traits().pitch == 0; }
	@Override public float getSoundPitch() { if (species.own() != null) return species.key() * (.95f + random.nextFloat() * .1f); if (mute()) return 1.7f; return (species.traits() == null ? 1 : species.traits().pitch) * (.94f + ((getId() * 37) % 13) * .008f + random.nextFloat() * .06f); }
}
