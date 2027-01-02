package dev.center.arachnophobia;

import java.util.List;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.EvokerFangsEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** Mini-bosses built from boxes. Each has a handful of moves with a readable wind-up, a blow and an opening afterwards. */
public class Brute extends Critter {
	enum Act { ARC, SLAM, LEAP, TONGUE, SPIT, SUMMON, SPIKES, CHARGE, GUARD, SPIN, PULL, BLINK, BREATH, METEOR, BOMB, HOURS, VORTEX, BEAM, ROOTS, SHARDS, CLONE, DUST, DARK, ROAR, COIL, ARMS, RAM, BLAST, ARROWS, FIRE }
	/** hit: tick of the blow, len: whole clip. The numbers match the clips in assets/.../fauna. */
	record Move(Act act, int hit, int until, int len, double min, double max, int cooldown, float power) { }

	private static List<Move> moves(Species s) {
		if (Titans.of(s) != null) return Titans.of(s).moves();
		return switch (s) {
			case MIREQUEEN -> List.of(new Move(Act.TONGUE, 12, 12, 26, 2.5, 9, 60, 1), new Move(Act.LEAP, 23, 23, 34, 4, 14, 110, 1.3f), new Move(Act.SPIT, 16, 28, 36, 4, 20, 120, .5f), new Move(Act.SUMMON, 12, 12, 42, 0, 24, 520, 0));
			case GRAVEWARDEN -> List.of(new Move(Act.ARC, 14, 14, 32, 0, 5.5, 46, 1), new Move(Act.SLAM, 18, 18, 38, 0, 6.5, 100, 1.4f), new Move(Act.SPIKES, 17, 32, 44, 3, 18, 130, .7f), new Move(Act.SUMMON, 12, 12, 46, 0, 24, 560, 0));
			case CHITINKNIGHT -> List.of(new Move(Act.SLAM, 17, 17, 36, 0, 5, 50, 1.4f), new Move(Act.SPIN, 13, 20, 30, 0, 5, 100, 1), new Move(Act.CHARGE, 12, 22, 30, 3, 11, 110, .8f), new Move(Act.GUARD, 6, 40, 46, 0, 16, 190, 0));
			case PUPPETEER -> List.of(new Move(Act.SUMMON, 20, 20, 40, 0, 24, 420, 0), new Move(Act.ARC, 13, 13, 28, 0, 6.5, 46, 1), new Move(Act.PULL, 15, 30, 40, 4, 18, 120, .5f), new Move(Act.BLINK, 8, 8, 34, 0, 24, 200, 0));
			case BUTCHER -> List.of(new Move(Act.ARC, 13, 13, 28, 0, 5.6, 46, 1), new Move(Act.SLAM, 17, 17, 38, 0, 6, 100, 1.3f), new Move(Act.TONGUE, 14, 14, 38, 4, 14, 110, 1), new Move(Act.CHARGE, 14, 44, 56, 6, 22, 150, 1.1f));
			case BRIDE -> List.of(new Move(Act.ARC, 13, 13, 28, 0, 5.4, 44, 1), new Move(Act.PULL, 13, 29, 40, 4, 20, 110, .5f), new Move(Act.BLINK, 8, 8, 34, 0, 24, 150, 0), new Move(Act.SUMMON, 12, 12, 44, 0, 24, 520, 0));
			case HEADSMAN, DEVIL -> List.of(new Move(Act.ARC, 13, 13, 28, 0, 5.8, 46, 1), new Move(Act.SLAM, 17, 17, 38, 0, 6.5, 100, 1.3f), new Move(Act.SPIN, 13, 21, 30, 0, 5.5, 110, .9f), new Move(Act.BOMB, 16, 16, 36, 5, 22, 120, 1));
			case ASHLICH -> List.of(new Move(Act.METEOR, 20, 34, 44, 3, 26, 130, 1), new Move(Act.BREATH, 18, 34, 46, 0, 11, 140, .4f), new Move(Act.BLINK, 8, 8, 34, 0, 24, 170, 0), new Move(Act.SUMMON, 12, 12, 44, 0, 24, 560, 0));
			case CLOCKMAKER -> List.of(new Move(Act.ARC, 13, 13, 28, 0, 5.6, 44, 1), new Move(Act.HOURS, 12, 48, 60, 2, 20, 150, .9f), new Move(Act.BLINK, 8, 8, 34, 6, 24, 140, 0), new Move(Act.SLAM, 17, 17, 38, 0, 6, 100, 1.2f));
			case MOTHQUEEN -> List.of(new Move(Act.ARC, 13, 13, 28, 0, 5.4, 44, 1), new Move(Act.DUST, 14, 30, 44, 0, 12, 150, .4f), new Move(Act.SUMMON, 12, 12, 44, 0, 24, 460, 0), new Move(Act.BLINK, 8, 8, 34, 5, 24, 130, 0));
			case SKYQUEEN -> List.of(new Move(Act.ARC, 13, 13, 28, 0, 7.5, 40, 1), new Move(Act.DUST, 14, 34, 44, 0, 16, 130, .5f), new Move(Act.SLAM, 18, 18, 38, 0, 9, 90, 1.3f), new Move(Act.SUMMON, 12, 12, 44, 0, 28, 420, 0), new Move(Act.VORTEX, 12, 52, 60, 3, 26, 200, 1.1f));
			case MAWKING -> List.of(new Move(Act.ARC, 13, 13, 28, 0, 6.8, 44, 1), new Move(Act.TONGUE, 14, 14, 38, 4, 16, 110, 1), new Move(Act.SLAM, 17, 17, 38, 0, 8, 100, 1.3f), new Move(Act.SUMMON, 12, 12, 44, 0, 28, 440, 0), new Move(Act.BREATH, 18, 34, 46, 0, 12, 150, .45f));
			case PROGENITOR -> List.of(new Move(Act.ARC, 13, 13, 28, 0, 7.5, 40, 1), new Move(Act.TONGUE, 14, 14, 38, 5, 22, 110, 1), new Move(Act.SLAM, 17, 17, 38, 0, 11, 100, 1.3f), new Move(Act.SUMMON, 12, 12, 44, 0, 48, 460, 0), new Move(Act.BREATH, 18, 34, 46, 0, 16, 170, .4f), new Move(Act.ROOTS, 17, 17, 50, 5, 40, 150, .9f), new Move(Act.METEOR, 20, 40, 50, 6, 48, 170, 1), new Move(Act.BEAM, 14, 44, 56, 6, 40, 190, .5f), new Move(Act.VORTEX, 12, 52, 60, 8, 40, 260, 1));
			case ICEGIANT -> List.of(new Move(Act.ARC, 13, 13, 28, 0, 6.6, 50, 1), new Move(Act.SLAM, 17, 17, 44, 0, 7.5, 110, 1.3f), new Move(Act.SHARDS, 17, 38, 48, 0, 14, 150, .8f), new Move(Act.CHARGE, 14, 44, 56, 6, 22, 160, 1.1f));
			case HYDRA -> List.of(new Move(Act.ARC, 13, 13, 28, 0, 6.4, 40, 1), new Move(Act.SPIT, 16, 34, 44, 5, 24, 110, .5f), new Move(Act.BREATH, 18, 34, 46, 0, 12, 140, .4f), new Move(Act.SLAM, 17, 17, 38, 0, 7, 120, 1.2f));
			case MIRRORKNIGHT -> List.of(new Move(Act.ARC, 13, 13, 28, 0, 6, 42, 1), new Move(Act.CLONE, 12, 12, 44, 0, 24, 420, 0), new Move(Act.GUARD, 8, 50, 60, 2, 12, 180, 0), new Move(Act.BEAM, 14, 44, 56, 3, 22, 170, .5f));
			case ROTTREE -> List.of(new Move(Act.ARC, 13, 13, 28, 0, 7, 50, 1), new Move(Act.SLAM, 17, 17, 44, 0, 8, 110, 1.3f), new Move(Act.ROOTS, 17, 17, 50, 3, 24, 130, .8f), new Move(Act.SUMMON, 12, 12, 44, 0, 24, 480, 0));
			case VOIDHERALD -> List.of(new Move(Act.VORTEX, 12, 52, 60, 3, 22, 190, 1.1f), new Move(Act.BEAM, 14, 44, 56, 3, 22, 150, .5f), new Move(Act.BLINK, 8, 8, 34, 0, 24, 130, 0), new Move(Act.ARC, 13, 13, 28, 0, 5.6, 46, 1));
			case PHARAOH -> List.of(new Move(Act.ARC, 13, 13, 28, 0, 6.2, 42, 1), new Move(Act.SLAM, 17, 17, 38, 0, 8, 100, 1.3f), new Move(Act.SUMMON, 12, 12, 44, 0, 28, 480, 0), new Move(Act.SPIKES, 17, 33, 44, 3, 20, 120, .7f), new Move(Act.BEAM, 14, 44, 56, 4, 26, 150, .5f), new Move(Act.DUST, 14, 30, 44, 0, 13, 170, .4f));
			case TIDELORD -> List.of(new Move(Act.ARC, 13, 13, 28, 0, 6.4, 42, 1), new Move(Act.SLAM, 17, 17, 38, 0, 8, 100, 1.3f), new Move(Act.CHARGE, 14, 34, 46, 5, 22, 130, 1.2f), new Move(Act.SHARDS, 17, 38, 48, 0, 14, 150, .8f), new Move(Act.VORTEX, 12, 52, 60, 3, 22, 190, 1), new Move(Act.SUMMON, 12, 12, 44, 0, 28, 480, 0));
			case DEADLAMP -> List.of(new Move(Act.ARC, 13, 13, 28, 0, 5.8, 40, 1), new Move(Act.DARK, 12, 12, 44, 0, 28, 260, 0), new Move(Act.BLINK, 8, 8, 34, 3, 28, 120, 0), new Move(Act.BEAM, 14, 44, 56, 4, 26, 140, .55f), new Move(Act.SUMMON, 12, 12, 44, 0, 28, 460, 0), new Move(Act.HOURS, 12, 48, 60, 2, 24, 160, .9f));
			case ELDERPEDE -> List.of(new Move(Act.ARC, 13, 13, 28, 0, 6.6, 38, 1.1f), new Move(Act.CHARGE, 18, 44, 56, 6, 30, 110, 1.4f), new Move(Act.SLAM, 17, 17, 38, 0, 9, 100, 1.3f), new Move(Act.SPIKES, 17, 33, 44, 3, 22, 120, .8f), new Move(Act.DUST, 18, 34, 46, 0, 13, 180, .4f));
			case PYREMARSHAL -> List.of(new Move(Act.ARC, 13, 13, 28, 0, 6.6, 42, 1.1f), new Move(Act.SLAM, 17, 17, 38, 0, 8, 100, 1.3f), new Move(Act.SPIN, 13, 21, 30, 0, 6.4, 110, .9f), new Move(Act.SUMMON, 12, 12, 44, 0, 28, 480, 0), new Move(Act.BREATH, 18, 34, 46, 0, 13, 140, .4f), new Move(Act.METEOR, 20, 36, 44, 4, 28, 150, 1));
			case SWARMQUEEN -> List.of(new Move(Act.ARC, 13, 13, 28, 0, 5.6, 40, 1), new Move(Act.CHARGE, 14, 26, 34, 4, 20, 90, 1.4f), new Move(Act.SUMMON, 12, 12, 44, 0, 28, 400, 0), new Move(Act.SPIT, 16, 28, 36, 4, 24, 80, .5f), new Move(Act.SLAM, 17, 17, 38, 0, 7, 110, 1.2f));
			case ORGANIST -> List.of(new Move(Act.ARC, 13, 13, 28, 0, 5.4, 46, 1), new Move(Act.HOURS, 12, 48, 60, 2, 24, 140, .9f), new Move(Act.BEAM, 14, 44, 56, 3, 24, 160, .5f), new Move(Act.SUMMON, 12, 12, 44, 0, 24, 500, 0));
			case JUNGLE_KING -> List.of(new Move(Act.ARC, 13, 13, 28, 0, 6.2, 36, 1), new Move(Act.LEAP, 22, 22, 34, 4, 18, 90, 1.3f), new Move(Act.CHARGE, 14, 34, 46, 6, 24, 120, 1.1f), new Move(Act.ROAR, 18, 18, 48, 0, 16, 220, .4f), new Move(Act.SLAM, 17, 17, 38, 0, 7.5, 90, 1.2f), new Move(Act.SUMMON, 12, 12, 44, 0, 26, 620, 0));
			case SNOW_MOOSE -> List.of(new Move(Act.ARC, 13, 13, 28, 0, 7.6, 36, 1.1f), new Move(Act.CHARGE, 14, 44, 56, 6, 30, 120, 1.4f), new Move(Act.SLAM, 17, 17, 38, 0, 9, 100, 1.3f), new Move(Act.SHARDS, 17, 38, 48, 0, 15, 150, .9f), new Move(Act.ROAR, 18, 18, 48, 0, 16, 240, .4f), new Move(Act.BREATH, 18, 34, 46, 0, 14, 150, .4f), new Move(Act.SUMMON, 12, 12, 44, 0, 28, 620, 0));
			case CROC_KING -> List.of(new Move(Act.ARC, 13, 13, 28, 0, 7.6, 34, 1.2f), new Move(Act.LEAP, 22, 22, 34, 4, 16, 100, 1.3f), new Move(Act.SPIN, 8, 21, 30, 0, 7.6, 110, .8f), new Move(Act.SLAM, 17, 17, 38, 0, 9, 100, 1.3f), new Move(Act.VORTEX, 12, 52, 60, 3, 24, 210, 1.2f), new Move(Act.SUMMON, 12, 12, 44, 0, 28, 620, 0));
			case TYRANT_REX -> List.of(new Move(Act.ARC, 13, 13, 28, 0, 8, 32, 1.2f), new Move(Act.CHARGE, 13, 36, 48, 6, 30, 110, 1.4f), new Move(Act.ROAR, 18, 18, 48, 0, 18, 230, .5f), new Move(Act.SPIN, 13, 21, 30, 0, 8.6, 110, 1f), new Move(Act.SLAM, 17, 17, 38, 0, 10, 100, 1.4f), new Move(Act.SUMMON, 12, 12, 44, 0, 28, 620, 0));
			case MEGALODON -> List.of(new Move(Act.ARC, 13, 13, 28, 0, 8.5, 34, 1.2f), new Move(Act.LEAP, 22, 22, 34, 5, 26, 120, 1.5f), new Move(Act.CHARGE, 14, 34, 46, 5, 28, 110, 1.4f), new Move(Act.SPIN, 13, 21, 30, 0, 9, 110, 1f), new Move(Act.VORTEX, 12, 52, 60, 4, 28, 220, 1.2f), new Move(Act.SUMMON, 12, 12, 44, 0, 30, 640, 0), new Move(Act.RAM, 17, 17, 40, 0, 32, 150, 1.3f));
			case KRAKEN -> List.of(new Move(Act.ARC, 13, 13, 28, 0, 11, 38, 1f), new Move(Act.SLAM, 17, 17, 38, 0, 12, 90, 1.3f), new Move(Act.TONGUE, 14, 14, 38, 5, 26, 120, 1f), new Move(Act.ARMS, 17, 17, 50, 0, 34, 170, 1.1f), new Move(Act.VORTEX, 12, 52, 60, 4, 28, 220, 1.2f), new Move(Act.DUST, 18, 34, 44, 0, 18, 190, .5f), new Move(Act.SUMMON, 12, 12, 44, 0, 30, 660, 0));
			case TITANOBOA -> List.of(new Move(Act.ARC, 13, 13, 28, 0, 7.4, 36, 1.1f), new Move(Act.CHARGE, 18, 40, 50, 6, 28, 120, 1.2f), new Move(Act.SPIN, 13, 21, 30, 0, 7.6, 110, .9f), new Move(Act.SPIT, 16, 34, 44, 6, 26, 100, .5f), new Move(Act.COIL, 13, 33, 40, 0, 9, 170, .4f), new Move(Act.SUMMON, 12, 12, 44, 0, 28, 620, 0), new Move(Act.SLAM, 17, 17, 38, 0, 9, 100, 1.3f));
			case AXE_CAPTAIN -> List.of(new Move(Act.ARC, 13, 13, 28, 0, 5.2, 40, 1), new Move(Act.SLAM, 17, 17, 38, 0, 6, 100, 1.3f), new Move(Act.CHARGE, 14, 34, 46, 5, 18, 130, 1.1f), new Move(Act.SUMMON, 12, 12, 44, 0, 24, 520, 0), new Move(Act.SPIN, 13, 21, 30, 0, 5.2, 110, .9f), new Move(Act.GUARD, 6, 40, 46, 0, 14, 220, 0));
			case CROW_CAPTAIN -> List.of(new Move(Act.ARC, 13, 13, 28, 0, 4.6, 50, 1), new Move(Act.SLAM, 17, 17, 38, 0, 5, 140, 1.1f), new Move(Act.DUST, 14, 34, 46, 2, 12, 190, .4f), new Move(Act.SUMMON, 12, 12, 44, 0, 28, 560, 0), new Move(Act.BLINK, 8, 8, 30, 0, 7, 170, 0), new Move(Act.DARK, 12, 12, 46, 6, 28, 420, 0), new Move(Act.SPIT, 12, 32, 44, 5, 28, 70, .5f));
			case NOOSE_CAPTAIN -> List.of(new Move(Act.ARC, 13, 13, 28, 0, 5.6, 44, 1), new Move(Act.SLAM, 17, 17, 38, 0, 6, 110, 1.2f), new Move(Act.CHARGE, 14, 34, 46, 6, 18, 150, 1), new Move(Act.SUMMON, 12, 12, 44, 0, 24, 560, 0), new Move(Act.SPIN, 13, 21, 30, 0, 6, 110, .9f), new Move(Act.GUARD, 6, 40, 46, 0, 14, 320, 0), new Move(Act.TONGUE, 14, 14, 38, 4, 18, 90, 1), new Move(Act.PULL, 13, 29, 40, 5, 20, 150, .5f));
			case SIEGEBREAKER -> List.of(new Move(Act.ARC, 13, 13, 28, 0, 7.6, 34, 1.1f), new Move(Act.SLAM, 17, 17, 38, 0, 10, 100, 1.3f), new Move(Act.CHARGE, 13, 36, 48, 6, 34, 110, 1.4f), new Move(Act.ROAR, 18, 18, 48, 0, 16, 240, .5f), new Move(Act.METEOR, 20, 34, 44, 7, 40, 130, 1), new Move(Act.SUMMON, 12, 12, 44, 0, 32, 520, 0));
			case CHAINED_KING -> List.of(new Move(Act.ARC, 13, 13, 28, 0, 7.4, 34, 1.1f), new Move(Act.SLAM, 17, 17, 38, 0, 9, 100, 1.3f), new Move(Act.SUMMON, 12, 12, 44, 0, 30, 480, 0), new Move(Act.SPIKES, 17, 33, 44, 3, 22, 120, .8f), new Move(Act.PULL, 13, 29, 40, 5, 24, 120, .5f), new Move(Act.SPIN, 13, 21, 30, 0, 8, 100, 1), new Move(Act.DARK, 12, 12, 44, 0, 30, 360, 0));
			case KEEPER -> List.of(new Move(Act.ARC, 13, 13, 28, 0, 6.8, 38, 1), new Move(Act.SLAM, 17, 17, 38, 0, 8, 100, 1.3f), new Move(Act.BEAM, 14, 44, 56, 4, 28, 130, .55f), new Move(Act.SUMMON, 12, 12, 44, 0, 28, 480, 0), new Move(Act.CHARGE, 14, 34, 46, 5, 24, 120, 1.1f), new Move(Act.DARK, 12, 12, 44, 0, 30, 380, 0));
			case WRECKBACK -> List.of(new Move(Act.ARC, 13, 13, 28, 0, 8, 36, 1.1f), new Move(Act.SLAM, 17, 17, 38, 0, 10, 95, 1.3f), new Move(Act.CHARGE, 14, 34, 46, 6, 30, 115, 1.3f), new Move(Act.METEOR, 14, 38, 50, 6, 36, 120, 1), new Move(Act.SUMMON, 12, 12, 44, 0, 30, 500, 0), new Move(Act.VORTEX, 12, 52, 60, 4, 26, 220, 1.1f));
			case FATEWEAVER -> List.of(new Move(Act.ARC, 13, 13, 28, 0, 8, 32, 1.1f), new Move(Act.SLAM, 17, 17, 38, 0, 10, 95, 1.3f), new Move(Act.SPIT, 14, 38, 50, 6, 34, 90, .5f), new Move(Act.SUMMON, 12, 12, 46, 0, 40, 460, 0), new Move(Act.CHARGE, 14, 34, 46, 6, 34, 115, 1.3f), new Move(Act.SPIKES, 17, 33, 44, 3, 24, 120, .8f), new Move(Act.PULL, 13, 32, 46, 6, 34, 120, .5f), new Move(Act.METEOR, 14, 38, 50, 5, 36, 140, 1), new Move(Act.DARK, 12, 12, 46, 0, 40, 420, 0));
			default -> List.of(new Move(Act.ARC, 13, 13, 28, 0, 5.2, 46, 1), new Move(Act.CHARGE, 16, 46, 56, 5, 26, 130, 1.5f), new Move(Act.SLAM, 19, 19, 30, 0, 7, 100, 1), new Move(Act.BREATH, 16, 36, 46, 2, 11, 150, .35f));
		};
	}

	private final List<Move> moves;
	private final int[] ready;
	private int seen;
	private final ServerBossBar bar = new ServerBossBar(getDisplayName(), BossBar.Color.RED, BossBar.Style.PROGRESS);
	private Move move;
	private int tick, rest = 20;
	private Vec3d dash = Vec3d.ZERO;
	private boolean enraged;
	/** Ticks a reflection has left; one blow and it is glass. */
	private int ghost; private Vec3d hole;
	/** One that came out of the night by itself goes with the night; one that was put into a hall stays there. */
	static final String WANDERER = "a_wanderer", LORD = "a_lord", RETINUE = "a_retinue";
	private boolean leaves() { return seen == 0 && getCommandTags().contains(WANDERER); }
	@Override public boolean isPersistent() { return !leaves() && super.isPersistent(); }
	@Override public boolean canImmediatelyDespawn(double d) { return leaves(); }
	private boolean heavenly() { return species == Species.MUTANTANGEL || species == Species.ARCHANGEL || species == Species.SERAPH || species == Species.SKYLORD; }
	private boolean meat(LivingEntity e) { return e != this && e.isAlive() && !e.getCommandTags().contains(RETINUE) && !(e instanceof SpiderMob) && !(e instanceof Critter c && (c.species.hostile || c.species.goblin() && species == Species.GOBLINSHAMAN || c.species.angel() && heavenly())) && !(e instanceof PlayerEntity p && (p.isCreative() || p.isSpectator())); }
	private void shatter(ServerWorld w) { Fx.at(w, Fx.Kind.BURST, tone(), Fx.middle(this), 3, 14); Fx.at(w, Fx.Kind.SHARDS, tone(), getPos(), 1.6, 14); playSound(SoundEvents.BLOCK_GLASS_BREAK, 1.6f, .8f); discard(); }
	/** Where something is about to land: x, y, z, ticks left. */
	private final List<double[]> falls = new java.util.ArrayList<>();

	public Brute(EntityType<? extends Critter> type, World world, Species species) {
		super(type, world, species);
		moves = moves(species); ready = new int[moves.size()];
		experiencePoints = 60;
		setPersistent(); size(stature());
	}

	@Override
	protected void goals() {
		if (!sea()) goalSelector.add(0, new SwimGoal(this));
		goalSelector.add(6, new WanderAroundFarGoal(this, .7, .002f));
		goalSelector.add(7, new LookAtEntityGoal(this, PlayerEntity.class, 12f));
		goalSelector.add(8, new LookAroundGoal(this));
		hunt();
	}

	/** What a lord leaves behind does not burn in the lava of his own hall. */
	@Override public net.minecraft.entity.ItemEntity dropStack(ServerWorld w, net.minecraft.item.ItemStack k, float up) { net.minecraft.entity.ItemEntity i = super.dropStack(w, k, up); if (i != null) { i.setInvulnerable(true); i.setGlowing(true); } return i; }
	private int lone;
	@Override
	protected void mobTick(ServerWorld world) {
		grow(world);
		if (getCommandTags().contains(Banner.CAPTIVE)) { setTarget(null); getNavigation().stop(); setVelocity(0, getVelocity().y, 0); bar.setVisible(false); if (age % 160 == 0) playSound(SoundEvents.BLOCK_CHAIN_HIT, 2, .5f); if (age % 700 == 0) playSound(roar(), 1.2f, .5f); return; }
		super.mobTick(world);
		if (age % 20 == 0 && Hardship.on(world)) { lone = world.getClosestPlayer(getX(), getY(), getZ(), 52, q -> q.isAlive() && !q.isSpectator()) == null ? lone + 1 : 0; if (lone > 10 && getHealth() < getMaxHealth()) heal(getMaxHealth() * .025f); } // left alone, it licks its wounds: nobody is worn down one death at a time
		if (getTarget() != null) seen = 600; else if (seen > 0 && --seen % 15 == 0) { PlayerEntity p = world.getClosestPlayer(getX(), getY(), getZ(), 36, true); if (p != null && canTarget(p) && Math.abs(p.getY() - getY()) < 14) setTarget(p); } // once woken it does not forget you behind a column
		if (ghost > 0 && --ghost == 0) { shatter(world); return; }
		if (age == 40 && !getCommandTags().contains(LORD) && !world.getStructureAccessor().hasStructureReferences(getBlockPos())) addCommandTag(WANDERER); // from worlds where nobody wrote down who belongs to a lair
		Combat.bar(bar, this, false);
		bar.setPercent(getHealth() / getMaxHealth());
		LivingEntity t = getTarget();
		bar.setVisible(ghost == 0 && (t != null || getHealth() < getMaxHealth()));
		for (int i = 0; i < ready.length; i++) if (ready[i] > 0) ready[i]--;
		if (species == Species.CINDERBULL && age % 5 == 0) world.spawnParticles(ParticleTypes.LAVA, getX(), getY() + 2.4, getZ(), 1, .5, .2, .8, 0);
		if (!enraged && getHealth() < getMaxHealth() * .5f) { // second half: shorter rests, everything recharges
			enraged = true; rest = 0; chain = 0; java.util.Arrays.fill(ready, 0);
			shake(world, .6f); playSound(roar(), 3, 1);
			if (!sea() && ghost == 0) { move = null; waking = WAKE; for (int i = 0; i < moves.size(); i++) if (moves.get(i).act == Act.ROAR || moves.get(i).act == Act.SUMMON) { world.sendEntityStatus(this, (byte) (101 + i)); break; } }
		}
		if (enraged && !desperate && waking == 0 && getHealth() < getMaxHealth() * .22f) { // the end is near, and it knows
			desperate = true; rest = chain = 0; java.util.Arrays.fill(ready, 0); playSound(roar(), 4, .6f); if (!sea() && ghost == 0) { move = null; waking = WAKE; }
			for (ServerPlayerEntity p : world.getPlayers(p -> p.squaredDistanceTo(this) < 1600)) p.sendMessage(net.minecraft.text.Text.translatable("say.arachnophobia_nightmare.desperate", getDisplayName()).formatted(net.minecraft.util.Formatting.RED), true);
		}
		if (!met && ghost == 0 && !sea() && waking == 0 && t instanceof ServerPlayerEntity p && distanceTo(p) < 24 && canSee(p)) meet(world, p);
		if (!sea() && ghost == 0) Arena.tick(world, this, tone());
		for (java.util.Iterator<double[]> i = falls.iterator(); i.hasNext();) {
			double[] f = i.next(); boolean soul = species == Species.HEADSMAN;
			if (f.length < 5 || f[4] == 0) { Fx.at(world, Fx.Kind.RUNE, tone(), new Vec3d(f[0], f[1], f[2]), 2.6, (int) f[3]); if (f.length < 6 || f[5] == 0) Fx.at(world, Fx.Kind.COMET, tone(), soul ? getPos().add(0, 3, 0) : new Vec3d(f[0] + 3, f[1] + 15, f[2] + 2), new Vec3d(f[0], f[1] + .3, f[2]), soul ? .7 : 1.1, (int) f[3]); f[4] = 1; }
			if (--f[3] > 0) continue;
			i.remove(); int how = f.length > 5 ? (int) f[5] : 0; if (how == 0) Fx.at(world, Fx.Kind.BURST, tone(), new Vec3d(f[0], f[1] + .6, f[2]), 3, 14); else Fx.at(world, how == 1 ? Fx.Kind.PILLAR : Fx.Kind.SHARDS, tone(), new Vec3d(f[0], f[1], f[2]), how == 1 ? 1 : 1.8, 16); Fx.at(world, Fx.Kind.CRACK, tone(), new Vec3d(f[0], f[1], f[2]), 2.2, 60); world.playSound(null, f[0], f[1], f[2], SoundEvents.ENTITY_GENERIC_EXPLODE.value(), net.minecraft.sound.SoundCategory.HOSTILE, 1.1f, 1.1f);
			if (how == 3) { sprout(world, f[0], f[1], f[2]); }
			if (how == 4) { world.spawnParticles(ParticleTypes.SPLASH, f[0], f[1] + .3, f[2], 120, 1.6, .6, 1.6, .4); world.spawnParticles(ParticleTypes.CLOUD, f[0], f[1] + .4, f[2], 20, 1.2, .3, 1.2, .1); shake(world, .9f); }
			for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, new net.minecraft.util.math.Box(f[0] - 2.6, f[1] - 1, f[2] - 2.6, f[0] + 2.6, f[1] + 2.5, f[2] + 2.6), e -> e != this && !(e instanceof Critter c && (c.species.hostile || c.species.goblin() && species == Species.GOBLINSHAMAN || c.species.angel() && heavenly())) && !(e instanceof SpiderMob))) { hit(world, e, .9f); if (how == 4) { push(e, .3, 1.05); continue; } if (how == 5) { e.addStatusEffect(new StatusEffectInstance(StatusEffects.LEVITATION, 26, 3), this); e.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 50, 2), this); Fx.at(world, Fx.Kind.THREAD, tone(), Fx.middle(e).add(0, 9, 0), Fx.middle(e), .16, 26); world.playSound(null, e.getBlockPos(), SoundEvents.BLOCK_CHAIN_PLACE, net.minecraft.sound.SoundCategory.HOSTILE, 2, .5f); continue; } if (how == 2) { e.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 5), this); continue; } if (tone() == Fx.CINDER) e.setOnFireFor(4); push(e, .5, .4); }
		}
		if (species == Species.PROGENITOR) { // at two thirds and one third it feeds from its hearts until they are torn out
			float part = getHealth() / getMaxHealth(); if (phase < 1 && part < .66f || phase < 2 && part < .33f) { phase++; Womb.hearts(world, true); Fx.at(world, Fx.Kind.RUNE, tone(), getPos(), 9, 40); shake(world, 1); playSound(roar(), 4, .6f); for (ServerPlayerEntity p : world.getPlayers(p -> p.squaredDistanceTo(this) < 4096)) p.sendMessage(net.minecraft.text.Text.translatable("message.arachnophobia_nightmare.womb.hearts").formatted(net.minecraft.util.Formatting.RED), true); }
			if (age % 20 == 0) { fed = Womb.beating(world); if (fed > 0) { heal(2.5f * fed); for (BlockPos h : Womb.HEARTS) if (world.getBlockState(h).isOf(Plague.HEART) && age % 40 == 0) Fx.at(world, Fx.Kind.THREAD, tone(), h.toCenterPos(), Fx.middle(this).subtract(h.toCenterPos()), 1, 20); } }
		}
		if (species == Species.FATEWEAVER) { // at two thirds and one third her life goes onto four spindles; cut them all and she falls out of her own web
			float part = getHealth() / getMaxHealth(); if (phase < 1 && part < .66f || phase < 2 && part < .33f) { phase++; spools.addAll(Loom.wind(world, this)); bound = !spools.isEmpty(); Fx.at(world, Fx.Kind.RUNE, tone(), getPos(), 9, 40); shake(world, 1); playSound(roar(), 4, .8f); for (ServerPlayerEntity p : world.getPlayers(p -> p.squaredDistanceTo(this) < 4096)) p.sendMessage(net.minecraft.text.Text.translatable("message.arachnophobia_nightmare.loom.bound").formatted(net.minecraft.util.Formatting.DARK_RED), true); }
			if (bound && age % 10 == 0) { if (Loom.whole(world, spools) == 0) { bound = false; move = null; chain = 0; waking = 0; rest = 100; addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 100, 6)); shake(world, 1.4f); playSound(Arachnophobia.sound("fateweaver_hurt"), 4, .6f); Fx.at(world, Fx.Kind.BURST, tone(), Fx.middle(this), 7, 20); } else if (age % 20 == 0) for (BlockPos h : spools) Fx.at(world, Fx.Kind.THREAD, tone(), h.toCenterPos(), Fx.middle(this).subtract(h.toCenterPos()), .3, 22); }
		}
		if (waking > 0) { wake(world, t); return; }
		dread(world, t);
		if (enraged && t != null && t.isAlive() && ghost == 0 && age % (desperate ? 80 : 130) == 0) fury(world, t);
		if (move != null) { getNavigation().stop(); perform(world, t); return; }
		if (t == null || !t.isAlive()) { if (sea() && !isTouchingWater()) flop(); return; }
		getLookControl().lookAt(t, 30f, 30f);
		double d = distanceTo(t) - getWidth() * .5;
		if (rest > 0) rest--;
		else if (canSee(t) || sea()) { // planks hide nobody from those below
			int best = -1;
			for (int i = 0; i < moves.size(); i++) { Move m = moves.get(i); if (ready[i] == 0 && able(m.act) && d >= m.min && d <= m.max && (best < 0 || random.nextInt(2) == 0)) best = i; }
			if (best >= 0) { start(world, best, t); return; }
		}
		if (sea()) { if (!isTouchingWater()) flop(); return; }
		if (Titans.is(species)) { // too tall to count every block of the way: it goes straight, and the woods give way
			if (horizontalCollision && age % 6 == 0) Titans.trample(world, this); boolean stuck = d > 3 && getPos().squaredDistanceTo(spot) < .02; spot = getPos(); walled = stuck ? walled + 1 : Math.max(0, walled - 3);
			if (walled > 24 && age % 8 == 0) { Instinct.breach(world, this, 3); if (isOnGround() && walled > 50) { setVelocity(getVelocity().add(0, .7, 0)); walled = 24; } }
			getNavigation().stop(); if (d > 1.6) getMoveControl().moveTo(t.getX(), t.getY(), t.getZ(), desperate ? 1.35 : enraged ? 1.2 : 1); return;
		}
		boolean held = d > 3 && getPos().squaredDistanceTo(spot) < .02; spot = getPos();
		walled = held ? walled + 1 : Math.max(0, walled - 3);
		if (walled > 40 && age % 6 == 0) { Instinct.breach(world, this, 3); if (walled > 90) walled = 30; }
		if (walled > 40) { getNavigation().stop(); getMoveControl().moveTo(t.getX(), t.getY(), t.getZ(), 1); return; }
		if (age % 8 == 0) { if (d > 1.6) getNavigation().startMovingTo(t, desperate ? 1.35 : enraged ? 1.2 : 1); else getNavigation().stop(); }
	}

	/** How much larger than its model it stands. What lives in water keeps its measure: the ships were built for it. */
	private double stature() { return sea() || ghost > 0 || Titans.is(species) ? 1 : switch (species) { case SIEGEBREAKER -> 2; case CHAINED_KING -> 1.4; case AXE_CAPTAIN, CROW_CAPTAIN, NOOSE_CAPTAIN -> 1.35; default -> species.height > 5 || species.width > 4 ? 1.12 : 1.25; }; }
	/** It is born as large as it stays; only where that does not fit does it keep the measure of its model. */
	private void size(double k) { var a = getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.SCALE); if (a != null && a.getBaseValue() != k) a.setBaseValue(k); }
	private void grow(ServerWorld w) { if (grown) return; grown = true; double want = stature(); size(w.isSpaceEmpty(this, getType().getDimensions().scaled((float) want).getBoxAt(getPos().add(0, .05, 0))) ? want : 1); }
	private boolean grown;
	/** Long arms on a tall body. */
	private double reach(double r) { return r * (1 + (getScale() - 1) * .6); }

	/** What can be broken off: parts of its armour, parts of its weapon, and what it cannot do without the one and without the other. */
	private record Worn(List<String> plate, List<String> arm, java.util.Set<Act> bare, java.util.Set<Act> unarmed) { }
	private static List<String> of(String s) { return s.isEmpty() ? List.of() : List.of(s.split(" ")); }
	private static Worn worn(String plate, String arm, java.util.Set<Act> bare, java.util.Set<Act> unarmed) { return new Worn(of(plate), of(arm), bare, unarmed); }
	private static final java.util.Map<Species, Worn> WORN = new java.util.EnumMap<>(Species.class);
	static {
		var no = java.util.EnumSet.noneOf(Act.class); java.util.function.Function<Act, java.util.Set<Act>> a = x -> java.util.EnumSet.of(x);
		WORN.put(Species.CHITINKNIGHT, worn("shield tasset hornL hornR horn2L horn2R", "blade", a.apply(Act.GUARD), a.apply(Act.SPIN)));
		WORN.put(Species.BUTCHER, worn("cn0 cn1 cn2 shL shR hkb", "blade", no, a.apply(Act.SLAM)));
		WORN.put(Species.HEADSMAN, worn("shL shR co0 co1 co2 co3 co4 co5 co6", "blade", no, java.util.EnumSet.of(Act.SLAM, Act.SPIN)));
		WORN.put(Species.ASHLICH, worn("crest cape", "staff", no, a.apply(Act.METEOR)));
		WORN.put(Species.CLOCKMAKER, worn("gear gear2", "blade", a.apply(Act.HOURS), a.apply(Act.SLAM)));
		WORN.put(Species.ICEGIANT, worn("hmL hmR hnL hnR bd0 bd1 bd2 bd3 bd4", "club", no, a.apply(Act.SLAM)));
		WORN.put(Species.MIRRORKNIGHT, worn("shield padL padR", "blade", a.apply(Act.GUARD), a.apply(Act.BEAM)));
		WORN.put(Species.PHARAOH, worn("sun ur", "staff", no, a.apply(Act.BEAM)));
		WORN.put(Species.PYREMARSHAL, worn("cpe cp0 cp1 cp2 cp3 cp4", "halberd", no, java.util.EnumSet.of(Act.SPIN, Act.SLAM)));
		WORN.put(Species.DEADLAMP, worn("caseL caseR", "lantern", no, a.apply(Act.BEAM)));
		WORN.put(Species.AXE_CAPTAIN, worn("shL shR p0 p1 p2", "axe", a.apply(Act.GUARD), java.util.EnumSet.of(Act.SPIN, Act.SLAM)));
		WORN.put(Species.CROW_CAPTAIN, worn("hat", "bow", no, a.apply(Act.SPIT)));
		WORN.put(Species.NOOSE_CAPTAIN, worn("shL shR", "ch0 hk", a.apply(Act.GUARD), java.util.EnumSet.of(Act.TONGUE, Act.PULL)));
		WORN.put(Species.SIEGEBREAKER, worn("tower crew bal blL blR", "ram tkL tkR", a.apply(Act.METEOR), a.apply(Act.CHARGE)));
		WORN.put(Species.CHAINED_KING, worn("shL shR", "ball", no, a.apply(Act.SPIN)));
		WORN.put(Species.KEEPER, worn("", "pole", no, a.apply(Act.BEAM)));
		WORN.put(Species.WRECKBACK, worn("mast", "", a.apply(Act.METEOR), no));
		WORN.put(Species.ORGANIST, worn("pipes", "", a.apply(Act.BEAM), no));
		WORN.put(Species.JUNGLE_KING, worn("crown guardL guardR", "", no, no));
		WORN.put(Species.CROC_KING, worn("crown", "", no, no)); WORN.put(Species.MIREQUEEN, worn("crown", "", no, no)); WORN.put(Species.BRIDE, worn("crest cape", "", no, no)); WORN.put(Species.PUPPETEER, worn("hat", "", no, no));
		WORN.put(Species.SNOW_MOOSE, worn("", "palmL palmR", no, a.apply(Act.CHARGE))); WORN.put(Species.CINDERBULL, worn("", "hornL hornR horn2L horn2R horn3L horn3R", no, a.apply(Act.CHARGE)));
		WORN.put(Species.MUTANTSKELETON, worn("shL shR", "bow", no, a.apply(Act.ARROWS)));
		WORN.put(Species.SKELETONKING, worn("shL shR", "grip", a.apply(Act.DARK), a.apply(Act.SPIN)));
		WORN.put(Species.MUTANTCREEPER, worn("sp0 sp1 sp2 sp3 sp4 sp5", "", no, no));
		WORN.put(Species.CREEPERKING, worn("paL paR", "keg", no, a.apply(Act.BLAST)));
		WORN.put(Species.ENDERKING, worn("paL paR", "grip", no, a.apply(Act.BEAM)));
		WORN.put(Species.MUTANTRAIDER, worn("paL paR", "grip", no, a.apply(Act.SLAM)));
		WORN.put(Species.WYRM, worn("shL shR gem", "blad0", a.apply(Act.METEOR), a.apply(Act.SPIN)));
		WORN.put(Species.GREATKNIGHT, worn("shL shR su", "blade", a.apply(Act.BEAM), a.apply(Act.SPIN)));
		WORN.put(Species.STOCKGIANT, worn("yk", "blad0", no, a.apply(Act.SLAM)));
		WORN.put(Species.SCARABLORD, worn("shpL shpR disc", "blL blR", a.apply(Act.BEAM), a.apply(Act.SPIN)));
		WORN.put(Species.GOLDFACE, worn("co", "", a.apply(Act.BEAM), no));
		WORN.put(Species.TOWERKEEPER, worn("paL paR", "grip", a.apply(Act.VORTEX), a.apply(Act.METEOR)));
		WORN.put(Species.GOBLINSHAMAN, worn("hat", "blade", a.apply(Act.SUMMON), a.apply(Act.FIRE)));
		WORN.put(Species.HOLLOWSNOWMAN, worn("hat", "handR", no, a.apply(Act.BOMB)));
		WORN.put(Species.RUBYCRAB, worn("", "clawL", no, a.apply(Act.SPIN)));
		WORN.put(Species.DIAMONDCRAB, worn("", "clawL", no, a.apply(Act.GUARD)));
		WORN.put(Species.GOLDCRAB, worn("pile", "clawL", a.apply(Act.METEOR), a.apply(Act.SPIN)));
		WORN.put(Species.MUTANTBLAZE, worn("paL paR", "", no, no));
		WORN.put(Species.BLAZEKING, worn("paL paR", "grip", a.apply(Act.BREATH), a.apply(Act.SLAM)));
		WORN.put(Species.PIGLINKING, worn("paL paR", "grip", no, a.apply(Act.SPIN)));
		WORN.put(Species.SATAN, worn("paL paR", "grip", a.apply(Act.DARK), a.apply(Act.SPIKES)));
		WORN.put(Species.MUTANTANGEL, worn("ha", "grip", a.apply(Act.GUARD), a.apply(Act.SPIN)));
		WORN.put(Species.ARCHANGEL, worn("paL paR ha", "grip", a.apply(Act.HOURS), a.apply(Act.SPIN)));
		WORN.put(Species.SERAPH, worn("wh0", "", a.apply(Act.HOURS), no));
		WORN.put(Species.SKYLORD, worn("paL paR su", "grip", a.apply(Act.HOURS), a.apply(Act.BEAM)));
		WORN.put(Species.ISLEKAIJU, worn("ship", "", a.apply(Act.METEOR), no));
		WORN.put(Species.MUTANTZOMBIE, worn("brL fxL brR fxR", "", no, no));
		WORN.put(Species.MUTANTENDER, worn("hnL hnL1 hnL2 hnR hnR1 hnR2", "armL2 foreL2 handL2 armR2 foreR2 handR2", no, a.apply(Act.BEAM)));
		WORN.put(Species.SNOWAPE, worn("bd0 bd1 bd2 bd3 bd4", "", no, no));
		WORN.put(Species.ABYSSLORD, worn("paL pc0L pc1L pc2L pc3L paR pc0R pc1R pc2R pc3R", "", a.apply(Act.VORTEX), no));
		WORN.put(Species.ENDDRAGON, worn("hoL0 hoL1 hoL2 hoL3 hoL4 hoR0 hoR1 hoR2 hoR3 hoR4", "", a.apply(Act.METEOR), no));
		WORN.put(Species.GRAVEWARDEN, worn("antL ant2L ant3L atL abL acL adL aeL antR ant2R ant3R atR abR acR adR aeR", "", a.apply(Act.SPIKES), no));
		WORN.put(Species.TIDELORD, worn("cr0 cr1 cr2 cr3", "oarL oarR", a.apply(Act.VORTEX), a.apply(Act.CHARGE)));
		WORN.put(Species.SWARMQUEEN, worn("antL antR", "hindL hindR", a.apply(Act.SUMMON), a.apply(Act.CHARGE)));
		WORN.put(Species.MOTHQUEEN, worn("antL antR", "hindL tr0 tr0b hindR tr1 tr1b", a.apply(Act.SUMMON), a.apply(Act.DUST)));
		WORN.put(Species.SKYQUEEN, worn("gem", "streamL streamR", a.apply(Act.VORTEX), no));
		WORN.put(Species.TITANOBOA, worn("hornL hornR", "fangL fangR", no, a.apply(Act.SPIT)));
		WORN.put(Species.TYRANT_REX, worn("cl0 nc0 nc1 nc2 nc3", "", no, no));
		WORN.put(Species.MEGALODON, worn("", "fin", no, a.apply(Act.RAM)));
		WORN.put(Species.PROGENITOR, worn("rgL0 rgL1 rgL2 rgR0 rgR1 rgR2", "", a.apply(Act.METEOR), no));
		WORN.put(Species.ROTTREE, worn("b0 b01 b02 b1 b11 b12 b2 b21 b22 b3 b31 b4 b41 nr", "", a.apply(Act.SUMMON), no));
		WORN.put(Species.ELDERPEDE, worn("", "jawL jawR", no, a.apply(Act.SPIKES)));
		WORN.put(Species.FATEWEAVER, worn("", "asL asfL asR asfR", no, no));
		WORN.put(Species.DREAMFLOWER, worn("pa0 pb0 pc0 pd0 pa2 pb2 pc2 pd2 pa4 pb4 pc4 pd4 pa6 pb6 pc6 pd6", "", a.apply(Act.DUST), no));
		WORN.put(Species.VOIDHERALD, worn("ring0 ring1 ring2 spL spR", "orb", no, a.apply(Act.BEAM)));
	}
	/** Parts of the model that come off: first those of the armour, then those of the weapon. */
	public static List<List<String>> comesOff(Species s) { Worn w = WORN.get(s); return w == null ? List.of() : List.of(w.plate, w.arm); }
	public static final int PLATE = 1, ARM = 2;
	private static final net.minecraft.entity.data.TrackedData<Integer> BROKEN = net.minecraft.entity.data.DataTracker.registerData(Brute.class, net.minecraft.entity.data.TrackedDataHandlerRegistry.INTEGER);
	@Override protected void initDataTracker(net.minecraft.entity.data.DataTracker.Builder b) { super.initDataTracker(b); b.add(BROKEN, 0); }
	public int broken() { return dataTracker.get(BROKEN); }
	private float plate, grip; private boolean met, desperate;
	private boolean able(Act a) { Worn w = WORN.get(species); return w == null || !((broken() & PLATE) != 0 && w.bare.contains(a)) && !((broken() & ARM) != 0 && w.unarmed.contains(a)); }
	@Override public void writeCustomDataToNbt(net.minecraft.nbt.NbtCompound n) { super.writeCustomDataToNbt(n); n.putInt("Broken", broken()); n.putBoolean("Met", met); }
	@Override public void readCustomDataFromNbt(net.minecraft.nbt.NbtCompound n) { super.readCustomDataFromNbt(n); dataTracker.set(BROKEN, n.getInt("Broken")); met = n.getBoolean("Met"); bear(); }
	/** Lighter without its armour, weaker without its weapon. */
	private void bear() {
		put(net.minecraft.entity.attribute.EntityAttributes.ARMOR, (broken() & PLATE) != 0 ? -.85 : 0); put(net.minecraft.entity.attribute.EntityAttributes.MOVEMENT_SPEED, (broken() & PLATE) != 0 ? .14 : 0); put(net.minecraft.entity.attribute.EntityAttributes.ATTACK_DAMAGE, (broken() & ARM) != 0 ? -.28 : 0);
	}
	private void put(net.minecraft.registry.entry.RegistryEntry<net.minecraft.entity.attribute.EntityAttribute> what, double by) { put(this, what, by); }
	static void put(LivingEntity e, net.minecraft.registry.entry.RegistryEntry<net.minecraft.entity.attribute.EntityAttribute> what, double by) { var a = e.getAttributeInstance(what); if (a == null) return; a.removeModifier(Arachnophobia.id("broken")); if (by != 0) a.addTemporaryModifier(new net.minecraft.entity.attribute.EntityAttributeModifier(Arachnophobia.id("broken"), by, net.minecraft.entity.attribute.EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)); }
	@Override protected void applyDamage(ServerWorld w, DamageSource source, float amount) {
		float had = getHealth(); super.applyDamage(w, source, amount); float lost = had - getHealth(); Worn g = WORN.get(species); if (lost <= 0 || g == null || ghost > 0 || !isAlive() || !(source.getAttacker() instanceof LivingEntity by)) return;
		if (by.getMainHandStack().getItem() instanceof net.minecraft.item.AxeItem) lost *= 1.6f; if (by instanceof PlayerEntity p && Vigor.heavy(p)) lost *= 1.5f;
		if (!g.arm.isEmpty() && (broken() & ARM) == 0 && move != null && tick <= move.hit) { grip += lost; if (grip > getMaxHealth() * .13f) smash(w, ARM); } // struck while it swings: the hand gives way
		else if (!g.plate.isEmpty() && (broken() & PLATE) == 0) { plate += lost; if (plate > getMaxHealth() * .24f) smash(w, PLATE); }
	}
	void smash(ServerWorld w, int what) {
		dataTracker.set(BROKEN, broken() | what); bear(); move = null; chain = 0; rest = 46; w.sendEntityStatus(this, (byte) 100); shake(w, .8f); shatter(this, w, what, tone());
	}
	/** What everybody near sees and hears when a lord loses a piece of itself. */
	static void shatter(net.minecraft.entity.mob.MobEntity e, ServerWorld w, int what, int tone) {
		Vec3d at = Fx.middle(e); float wide = e.getWidth();
		Fx.at(w, Fx.Kind.SHARDS, tone, e.getPos(), 2 + wide * .5, 18); Fx.at(w, Fx.Kind.BURST, Fx.GOLD, at, 2 + wide * .6, 14); w.spawnParticles(new net.minecraft.particle.BlockStateParticleEffect(ParticleTypes.BLOCK, net.minecraft.block.Blocks.IRON_BLOCK.getDefaultState()), at.x, at.y, at.z, 60, wide * .4, e.getHeight() * .25, wide * .4, .2);
		e.playSound(SoundEvents.ENTITY_IRON_GOLEM_DAMAGE, 2, .6f); e.playSound(SoundEvents.ITEM_SHIELD_BREAK, 2, .6f); e.dropStack(w, new net.minecraft.item.ItemStack(Content.CHITIN, 2 + e.getRandom().nextInt(3)), e.getHeight() * .5f);
		for (ServerPlayerEntity p : w.getPlayers(p -> p.squaredDistanceTo(e) < 1024)) p.sendMessage(net.minecraft.text.Text.translatable("say.arachnophobia_nightmare." + (what == ARM ? "disarmed" : "cracked"), e.getDisplayName()).formatted(net.minecraft.util.Formatting.GOLD), true);
	}
	/** The first look at whoever came in: it stands up to its full height, and everybody sees its face. */
	private boolean entry;
	private void meet(ServerWorld w, ServerPlayerEntity t) {
		met = entry = true; move = null; waking = WAKE; face(t); for (int i = 0; i < moves.size(); i++) if (moves.get(i).act == Act.ROAR || moves.get(i).act == Act.SUMMON) { w.sendEntityStatus(this, (byte) (101 + i)); break; }
		double a = Math.toRadians(getYaw()), fx = -Math.sin(a), fz = Math.cos(a), h = getHeight(), b = Math.max(getWidth(), h * .52); Vec3d head = getPos().add(fx * getWidth() * .25, h * .78, fz * getWidth() * .25);
		Vec3d p0 = clear(w, head, getPos().add(fx * (b + 1.2) + fz * b * .9, h * .35, fz * (b + 1.2) - fx * b * .9)), p1 = clear(w, head, getPos().add(fx * (b * 1.3 + 2) + fz * b * .2, h * .62, fz * (b * 1.3 + 2) - fx * b * .2)), p2 = clear(w, head, getPos().add(fx * (b * 1.9 + 4.5) - fz * b * .7, h * .85, fz * (b * 1.9 + 4.5) + fx * b * .7));
		List<Net.Key> keys = List.of(new Net.Key(0, p0.x, p0.y, p0.z, head.x, getY() + h * .5, head.z, .1f), new Net.Key(20, p1.x, p1.y, p1.z, head.x, head.y, head.z, .6f), new Net.Key(WAKE + 2, p2.x, p2.y, p2.z, getX(), getY() + h * .55, getZ(), .4f));
		for (ServerPlayerEntity p : w.getPlayers(p -> p.squaredDistanceTo(this) < 46 * 46 && !p.isSpectator())) { Fear.protect(p, WAKE + 24); Net.send(p, new Net.Cine(keys)); Net.send(p, new Net.Stage(Net.Stage.TITLE, getId(), 0, 0, 0)); }
	}
	/** As far out as the walls allow. */
	private Vec3d clear(ServerWorld w, Vec3d from, Vec3d to) { var hit = w.raycast(new net.minecraft.world.RaycastContext(from, to, net.minecraft.world.RaycastContext.ShapeType.VISUAL, net.minecraft.world.RaycastContext.FluidHandling.NONE, this)); return hit.getType() == net.minecraft.util.hit.HitResult.Type.MISS ? to : from.lerp(hit.getPos(), .85); }

	private static final int WAKE = 46;
	private int waking, chain, last = -1, missed;
	/** The middle of the fight: it stands, it swells, it throws everybody off. Blows hardly hurt it until it is done. */
	private void wake(ServerWorld w, LivingEntity t) {
		waking--; getNavigation().stop(); setVelocity(0, Math.min(0, getVelocity().y), 0); if (t != null) face(t); int k = WAKE - waking;
		if (k % 6 == 1 && k < 24) { shake(w, .3f + k * .03f); Fx.at(w, Fx.Kind.RUNE, tone(), getPos(), 2 + k * .2, 16); playSound(SoundEvents.ENTITY_WARDEN_HEARTBEAT, 3, .6f + k * .01f); }
		if (waking == 0 && entry) entry = false; if (k != 24) return;
		shake(w, 1.4f); playSound(roar(), 4, .7f); if (!entry) Fx.at(w, Fx.Kind.SHELL, tone(), Fx.middle(this), 7, 20); Fx.at(w, Fx.Kind.RING, tone(), getPos(), 11, 20); Fx.at(w, Fx.Kind.CRACK, tone(), getPos(), 6, 120);
		if (!entry) for (int i = 0; i < 8; i++) { double a = i * .785; Fx.at(w, Fx.Kind.PILLAR, tone(), getPos().add(Math.cos(a) * 5, 0, Math.sin(a) * 5), 1, 22); }
		if (!entry) for (LivingEntity e : near(w, 9)) { push(e, 1.3, .5); if (e instanceof PlayerEntity) e.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 70, 0), this); }
	}
	/** Steps one feels through the floor, a heart one hears, and no safety on top of a pillar. */
	private void dread(ServerWorld w, LivingEntity t) {
		if (ghost > 0 || sea()) return;
		if (getHeight() > 3.4 && isOnGround() && age % 13 == 0 && getVelocity().horizontalLengthSquared() > .002) { shake(w, .16f); playSound(SoundEvents.ENTITY_WARDEN_STEP, 1.6f, .55f); dust(w, getX(), getY(), getZ(), 10); }
		if (enraged && age % 5 == 0) w.spawnParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + getHeight() * .7, getZ(), 2, getWidth() * .3, getHeight() * .15, getWidth() * .3, .01);
		if (enraged && t instanceof ServerPlayerEntity p && age % (int) (14 + 40 * getHealth() / getMaxHealth()) == 0) p.playSoundToPlayer(SoundEvents.ENTITY_WARDEN_HEARTBEAT, net.minecraft.sound.SoundCategory.HOSTILE, 1.4f, 1);
		if (t != null && move == null && age % 50 == 0 && t.getY() - getY() > getHeight() + .5 && t.getPos().subtract(getPos()).multiply(1, 0, 1).length() < 14 && canSee(t)) { Fx.at(w, Fx.Kind.THREAD, tone(), getPos().add(0, getHeight() * .7, 0), Fx.middle(t), .14, 14); playSound(SoundEvents.BLOCK_CHAIN_PLACE, 2, .5f); hit(w, t, .35f); pull(t, .14); }
	}

	/** How much of it stays under. */
	private double draught() { return species == Species.KRAKEN ? .30 : .34; }
	boolean sea() { return species.is(Traits.Habit.SWIM); }
	/** Where it was last at home. */
	private Vec3d deep;
	static double surface(ServerWorld w, double x, double y, double z) { BlockPos b = BlockPos.ofFloored(x, y, z); if (!wet(w, b)) b = b.down(); if (!wet(w, b)) return Double.NaN; for (int i = 0; i < 40 && wet(w, b.up()); i++) b = b.up(); return b.getY() + .9; }
	private static boolean roofed(ServerWorld w, double x, double top, double z) { BlockPos b = BlockPos.ofFloored(x, top + .6, z); for (int i = 0; i < 4; i++) if (w.getBlockState(b.up(i)).blocksMovement()) return true; return false; }
	private static boolean wet(ServerWorld w, BlockPos b) { return w.getFluidState(b).isIn(net.minecraft.registry.tag.FluidTags.WATER); }
	/** With its back out of the water while its prey is above, down after it when it dives. */
	void swim(ServerWorld world) {
		getNavigation().stop(); if (getTarget() == null && age % 20 == 0) { PlayerEntity p = world.getClosestPlayer(getX(), getY(), getZ(), 40, true); if (p != null && p.isAlive()) setTarget(p); } // the planks hide you from its eyes, not from it
		LivingEntity t = getTarget(); double top = surface(world, getX(), getY() + getHeight() * .4, getZ());
		if (Double.isNaN(top)) return; if (wet(world, BlockPos.ofFloored(getX(), top - 4, getZ())) && !roofed(world, getX(), top, getZ())) deep = new Vec3d(getX(), top - 3, getZ());
		if (move != null && move.act == Act.LEAP) return;
		boolean under = t != null && t.isSubmergedInWater(); double want = under ? Math.min(top - getHeight() * draught(), t.getY() - getHeight() * .3) : top - getHeight() * draught();
		double vy = MathHelper.clamp((want - getY()) * .05, -.08, .08); Vec3d go = Vec3d.ZERO;
		if (move == null) { Vec3d to = t != null ? t.getPos() : deep; if (to != null) { Vec3d d = to.subtract(getPos()).multiply(1, 0, 1); double far = d.length();
			if (far > .5) { float yaw = MathHelper.stepUnwrappedAngleTowards(getYaw(), (float) Math.toDegrees(Math.atan2(-d.x, d.z)), 9); setYaw(yaw); bodyYaw = yaw; }
			boolean blind = t != null && !under && (roofed(world, getX(), top, getZ()) || far < 14 && !canSee(t)); if (blind) { Vec3d back = deep == null || far > 14 ? d.multiply(-1) : deep.subtract(getPos()).multiply(1, 0, 1).lengthSquared() > 9 ? deep.subtract(getPos()).multiply(1, 0, 1) : d.multiply(-1); go = back.normalize().multiply(species.speed * .13); } // nothing to bite from under the planks
			else if (species == Species.MEGALODON && !under && far < 17) { // the fin goes round, now nearer, now farther
				Vec3d n = d.normalize(), side = new Vec3d(-n.z, 0, n.x).multiply((age / 240 & 1) == 0 ? 1 : -1); Vec3d q = side.add(n.multiply(far < 9 ? -1.1 : far > 13 ? .7 : 0)).normalize(), p = getPos().add(q.multiply(getWidth() * .5 + 1.4)); if (!wet(world, BlockPos.ofFloored(p.x, top - 1.5, p.z)) || roofed(world, p.x, top, p.z)) q = deep != null && deep.squaredDistanceTo(getPos()) > 4 ? deep.subtract(getPos()).multiply(1, 0, 1).normalize() : n.multiply(-1);
				go = q.multiply(species.speed * (enraged ? .11 : .085)); float yaw = MathHelper.stepUnwrappedAngleTowards(getYaw(), (float) Math.toDegrees(Math.atan2(-q.x, q.z)), 14); setYaw(yaw); bodyYaw = yaw;
			}
			else if (far > getWidth() * .5 + 2) { d = d.normalize(); Vec3d p = getPos().add(d.multiply(getWidth() * .5 + 1.2)); if (wet(world, BlockPos.ofFloored(p.x, top - 1.5, p.z)) && (under || !roofed(world, p.x, top, p.z))) go = d.multiply(species.speed * (enraged ? .085 : .06)); } } }
		setVelocity(getVelocity().add(go.x, vy, go.z));
		if (age % 4 == 0 && getVelocity().horizontalLengthSquared() > .004) world.spawnParticles(ParticleTypes.SPLASH, getX(), top + .1, getZ(), 14, getWidth() * .5, 0, getWidth() * .5, 0);
	}
	/** Out on the planks it is a fish: it throws itself back towards the water, and that is the time to hit it. */
	private void flop() {
		if (!isOnGround() || age % 16 != 0 || deep == null) return; Vec3d d = deep.subtract(getPos()).multiply(1, 0, 1); double l = Math.max(1, d.length()); d = d.normalize().multiply(Math.min(.75, .2 + l * .06)); setVelocity(d.x, .55, d.z); velocityModified = true; setYaw((float) Math.toDegrees(Math.atan2(-d.x, d.z))); bodyYaw = getYaw(); playSound(SoundEvents.ENTITY_GUARDIAN_FLOP, 3, .5f);
	}

	/** Arms through whatever the prey stands on. */
	private void arms(ServerWorld world, LivingEntity t, int n) {
		int have = world.getEntitiesByClass(Critter.class, getBoundingBox().expand(40), c -> c.species == Species.KRAKEN_ARM && c.isAlive()).size();
		for (int i = 0; i < 24 && have < 6 && n > 0; i++) { double a = random.nextDouble() * 6.28, r = 2.6 + random.nextDouble() * 1.8; BlockPos b = ground(world, BlockPos.ofFloored(t.getX() + Math.cos(a) * r, t.getY() + 1, t.getZ() + Math.sin(a) * r)); if (b == null || Math.abs(b.getY() - t.getY()) > 2 || world.getFluidState(b).isIn(net.minecraft.registry.tag.FluidTags.WATER)) continue; falls.add(new double[] {b.getX() + .5, b.getY(), b.getZ() + .5, 18 + n * 4, 0, 3}); n--; have++; }
	}
	private void sprout(ServerWorld world, double x, double y, double z) {
		Critter c = Arachnophobia.CRITTERS.get(Species.KRAKEN_ARM).create(world, SpawnReason.MOB_SUMMONED); if (c == null) return; c.refreshPositionAndAngles(x, y, z, random.nextFloat() * 360, 0); c.leaveAfter(420); c.addCommandTag(RETINUE); c.setTarget(getTarget()); world.spawnEntity(c); world.playSound(null, x, y, z, SoundEvents.BLOCK_WOOD_BREAK, net.minecraft.sound.SoundCategory.HOSTILE, 2, .6f);
	}
	/** What the second half of the fight adds, over and above the blows. */
	private void fury(ServerWorld world, LivingEntity t) {
		if (Titans.of(species) != null) { storm(world, t, Titans.of(species).fury()); return; }
		switch (species) {
			case SNOW_MOOSE -> { for (int i = 0; i < 6; i++) { double a = i * 1.05, r = 2 + random.nextDouble() * 5; BlockPos b = ground(world, BlockPos.ofFloored(t.getX() + Math.cos(a) * r, t.getY() + 2, t.getZ() + Math.sin(a) * r)); if (b != null) falls.add(new double[] {b.getX() + .5, b.getY(), b.getZ() + .5, 22 + i * 5, 0, 2}); } world.spawnParticles(ParticleTypes.SNOWFLAKE, t.getX(), t.getY() + 4, t.getZ(), 200, 8, 3, 8, .05); }
			case CROC_KING -> { Vec3d d = flat(t.getPos().subtract(getPos())); for (int i = 0; i < 7; i++) { Vec3d q = getPos().add(d.multiply(3 + i * 2.2)); BlockPos b = ground(world, BlockPos.ofFloored(q.x, getY() + 2, q.z)); if (b != null) falls.add(new double[] {q.x, b.getY(), q.z, 14 + i * 3, 0, 1}); } }
			case TYRANT_REX -> { playSound(roar(), 3, 1.1f); shake(world, 1); for (int i = 0; i < 5; i++) { double a = random.nextDouble() * 6.28, r = i == 0 ? 0 : 2 + random.nextDouble() * 6; BlockPos b = ground(world, BlockPos.ofFloored(t.getX() + Math.cos(a) * r, t.getY() + 2, t.getZ() + Math.sin(a) * r)); if (b != null) falls.add(new double[] {b.getX() + .5, b.getY(), b.getZ() + .5, 24 + i * 5, 0}); } }
			case MEGALODON -> falls.add(new double[] {t.getX(), t.getY(), t.getZ(), 26, 0, 4});
			case KRAKEN -> arms(world, t, 1);
			case AXE_CAPTAIN -> { shake(world, .7f); playSound(Arachnophobia.sound("slam"), 2, .8f); double a0 = random.nextDouble() * 1.57; for (int arm = 0; arm < 4; arm++) for (int i = 0; i < 6; i++) fall(world, getX() + Math.cos(a0 + arm * 1.571) * (2.5 + i * 2.1), getZ() + Math.sin(a0 + arm * 1.571) * (2.5 + i * 2.1), getY(), 14 + i * 3, 1); } // a cross of steel out of the ground
			case CROW_CAPTAIN -> { playSound(SoundEvents.ENTITY_PARROT_IMITATE_PHANTOM, 3, .5f); double gap = random.nextDouble() * 6.28; for (int i = 0; i < 9; i++) if (i > 1) fall(world, t.getX() + Math.cos(gap + i * .698) * 4.2, t.getZ() + Math.sin(gap + i * .698) * 4.2, t.getY(), 18 + i, 0); fall(world, t.getX(), t.getZ(), t.getY(), 34, 0); } // the flock closes a ring and then takes the middle; there is one way out
			case NOOSE_CAPTAIN -> { for (int i = 0; i < 4; i++) { double a = random.nextDouble() * 6.28, q = i == 0 ? 0 : 2.8 + random.nextDouble() * 3; fall(world, t.getX() + Math.cos(a) * q, t.getZ() + Math.sin(a) * q, t.getY(), 24 + i * 5, 5); } }
			case SIEGEBREAKER -> { for (int i = 0; i < 3; i++) Banner.bolt(world, this, t, species.damage * .4, 2.2f, 4 + i * 3); for (int i = 0; i < 4; i++) { double a = random.nextDouble() * 6.28, r = i == 0 ? 0 : 2 + random.nextDouble() * 6; BlockPos b = ground(world, BlockPos.ofFloored(t.getX() + Math.cos(a) * r, t.getY() + 2, t.getZ() + Math.sin(a) * r)); if (b != null) falls.add(new double[] {b.getX() + .5, b.getY(), b.getZ() + .5, 24 + i * 6, 0}); } }
			case CHAINED_KING -> { playSound(SoundEvents.BLOCK_CHAIN_BREAK, 2, .5f); for (int i = 0; i < 2; i++) { net.minecraft.entity.mob.MobEntity s = Fear.spawn(world, Kind.SPIDERLING, getX() + i * 2 - 1, getY() + 1, getZ(), t instanceof ServerPlayerEntity p ? p : null); if (s != null) s.setTarget(t); } shoot(world, t, WebShot.Type.WEB, 1.5f, 2); double a0 = random.nextDouble() * 6.28; for (int i = 0; i < 12; i++) fall(world, t.getX() + Math.cos(a0 + i * .9) * (6.2 - i * .5), t.getZ() + Math.sin(a0 + i * .9) * (6.2 - i * .5), t.getY(), 14 + i * 3, 1); }
			case KEEPER -> { double a0 = random.nextDouble() * 6.28; for (int i = 0; i < 9; i++) for (int k = 0; k < 3; k++) fall(world, getX() + Math.cos(a0 + i * .5) * (4 + k * 3.4), getZ() + Math.sin(a0 + i * .5) * (4 + k * 3.4), getY(), 14 + i * 4, 1); } // the light goes round: walk behind it
			case WRECKBACK -> { playSound(SoundEvents.ENTITY_GENERIC_EXPLODE.value(), 2, .7f); for (int i = 0; i < 6; i++) { double a = random.nextDouble() * 6.28, q = i == 0 ? 0 : 2 + random.nextDouble() * 5; fall(world, t.getX() + Math.cos(a) * q, t.getZ() + Math.sin(a) * q, t.getY(), 20 + i * 5, 0); } } // his guns still work
			case FATEWEAVER -> { double a = Math.atan2(t.getZ() - getZ(), t.getX() - getX()); for (int k = 0; k < (phase > 1 ? 3 : 2); k++) { double b = a + (k == 0 ? 0 : k == 1 ? 1.57 : .785); for (int i = -6; i <= 6; i++) fall(world, t.getX() + Math.cos(b) * i * 2, t.getZ() + Math.sin(b) * i * 2, t.getY(), 20 + k * 10, 1); } } // a thread is drawn through you
			default -> { }
		}
	}

	/** m: stones where you run; r: a ring that closes, with one gap; x: a cross out of the ground under it; l: a line through you; s: an arm that goes round; h: hands out of the void. */
	private void storm(ServerWorld w, LivingEntity t, char how) {
		shake(w, .7f); playSound(Arachnophobia.sound("nova"), 1.8f, .8f); double a0 = random.nextDouble() * 6.283, x = t.getX(), y = t.getY(), z = t.getZ();
		switch (how) {
			case 'm' -> { for (int i = 0; i < 7; i++) { double a = random.nextDouble() * 6.283, q = i == 0 ? 0 : 2 + random.nextDouble() * 6; fall(w, x + Math.cos(a) * q, z + Math.sin(a) * q, y, 22 + i * 4, 0); } }
			case 'r' -> { for (int i = 2; i < 12; i++) fall(w, x + Math.cos(a0 + i * .524) * 4.6, z + Math.sin(a0 + i * .524) * 4.6, y, 20 + i, 2); fall(w, x, z, y, 42, 2); }
			case 'x' -> { for (int k = 0; k < 4; k++) for (int i = 0; i < 8; i++) fall(w, getX() + Math.cos(a0 + k * 1.571) * (3 + i * 2.2), getZ() + Math.sin(a0 + k * 1.571) * (3 + i * 2.2), getY(), 16 + i * 3, 1); }
			case 'l' -> { for (int k = 0; k < 2; k++) for (int i = -5; i <= 5; i++) fall(w, x + Math.cos(a0 + k * 1.2) * i * 2.2, z + Math.sin(a0 + k * 1.2) * i * 2.2, y, 22 + k * 12, 1); }
			case 's' -> { for (int i = 0; i < 12; i++) for (int k = 0; k < 4; k++) fall(w, getX() + Math.cos(a0 + i * .45) * (3.5 + k * 3.2), getZ() + Math.sin(a0 + i * .45) * (3.5 + k * 3.2), getY(), 16 + i * 4, k % 2); }
			default -> { for (int i = 0; i < 5; i++) { double a = random.nextDouble() * 6.283, q = i == 0 ? 0 : 2.5 + random.nextDouble() * 4; fall(w, x + Math.cos(a) * q, z + Math.sin(a) * q, y, 22 + i * 5, 5); } }
		}
	}

	private void fall(ServerWorld w, double x, double z, double y, int ticks, int how) { BlockPos b = ground(w, BlockPos.ofFloored(x, y + 2, z)); if (b != null) falls.add(new double[] {x, b.getY(), z, ticks, 0, how}); }

	private void start(ServerWorld world, int i, LivingEntity t) {
		move = moves.get(i); tick = 0;
		ready[i] = (int) (move.cooldown * (desperate ? .45 : enraged ? .65 : 1));
		world.sendEntityStatus(this, (byte) (101 + i));
		face(t);
		dash = flat(t.getPos().subtract(getPos())); last = i; missed = 1;
		if (move.act == Act.SLAM) Fx.at(world, Fx.Kind.RUNE, 0xFF3A28, getPos().add(0, .06, 0), reach(move.max) * .8, move.hit + 2); // red ground: get off it, or jump
		playSound(move.act == Act.SUMMON ? roar() : Arachnophobia.sound((species.own() != null ? species.own() : species.voice()) + "_idle"), 1.8f, .8f + random.nextFloat() * .15f);
	}

	private net.minecraft.sound.SoundEvent roar() { if (species.lord()) return Arachnophobia.sound("roar_" + species.id()); return Arachnophobia.sound("roar_" + switch (species) { case SNOW_MOOSE, CROC_KING, MEGALODON, KRAKEN, TYRANT_REX -> species.own(); default -> species.voice(); }); }
	private int phase, fed;
	private boolean bound; private final List<BlockPos> spools = new java.util.ArrayList<>();
	private int walled; private Vec3d spot = Vec3d.ZERO;
	private static Vec3d flat(Vec3d v) { Vec3d f = v.multiply(1, 0, 1); return f.lengthSquared() < 1e-4 ? new Vec3d(0, 0, 1) : f.normalize(); }
	private void face(LivingEntity t) { Vec3d d = flat(t.getPos().subtract(getPos())); setYaw((float) Math.toDegrees(Math.atan2(-d.x, d.z))); bodyYaw = headYaw = getYaw(); }

	private void perform(ServerWorld world, LivingEntity t) {
		tick++;
		Move m = move;
		if (t != null && tick < m.hit - 5 && m.act != Act.SPIN) { face(t); dash = flat(t.getPos().subtract(getPos())); } // the aim locks shortly before the blow: step aside
		bodyYaw = headYaw = getYaw();
		if (m.act == Act.CHARGE && tick == m.hit - 5) Fx.at(world, Fx.Kind.BEAM, 0xFF3A28, getPos().add(0, .25, 0), getPos().add(dash.multiply(Math.min(18, m.max))).add(0, .25, 0), .22, 9);
		boolean now = tick == m.hit, during = tick >= m.hit && tick <= m.until;
		if (now && species.lord()) playSound(Arachnophobia.sound(species.id() + "_strike"), 1.6f, .92f + random.nextFloat() * .16f);
		switch (m.act) {
			case ARC -> { if (now) { playSound(Arachnophobia.sound("pw_slash"), 1.6f, .75f); Fx.at(world, Fx.Kind.SLASH, tone(), getPos().add(0, getHeight() * .5, 0), dash.add(0, -.05, 0), reach(m.max) + getWidth() * .4, 11); hurt(world, reach(m.max), .1, m.power, .9, species == Species.CINDERBULL ? .75 : .25); } }
			case SPIN -> { if (during && (tick - m.hit) % 4 == 0) { playSound(Arachnophobia.sound("pw_slash"), 1.3f, .9f); Fx.at(world, Fx.Kind.WHIRL, tone(), getPos().add(0, getHeight() * .45, 0), reach(m.max) + getWidth() * .4, 9); hurt(world, reach(m.max), -1, m.power * .6f, .7, .2); } }
			case SLAM -> { if (now) slam(world, reach(m.max), m.power, species == Species.CHITINKNIGHT ? .35 : -1); }
			case LEAP -> {
				if (tick == 11 && t != null) { Vec3d d = t.getPos().subtract(getPos()); setVelocity(d.x * .085, sea() ? 1.3 : .95, d.z * .085); velocityModified = true; playSound(SoundEvents.ENTITY_FROG_LONG_JUMP, 2, .5f); }
				if (tick >= m.hit && (isOnGround() || sea() && isTouchingWater() && getVelocity().y <= 0) && tick < 100) { slam(world, 5, m.power, -1); tick = Math.max(tick, 100); }
			}
			case TONGUE -> { if (now && t != null && facing(t, .75) && distanceTo(t) < m.max + 2) { playSound(SoundEvents.ENTITY_FROG_TONGUE, 2, .6f); Fx.at(world, Fx.Kind.THREAD, species == Species.BUTCHER ? 0x9AA0AC : 0xD06A70, getPos().add(0, getHeight() * .6, 0), Fx.middle(t), .14, 12); hit(world, t, m.power * .6f); pull(t, .16); t.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 40, 2), this); } }
			case PULL -> { if (during && t != null && (tick - m.hit) % 5 == 0) { shoot(world, t, WebShot.Type.WEB, 1.5f, 3); if (canSee(t) && distanceTo(t) < m.max) pull(t, .05); } }
			case SPIT -> { if (during && t != null && (tick - m.hit) % 3 == 0) shoot(world, t, WebShot.Type.VENOM, 1.25f, 7); }
			case BREATH -> {
				if (during) {
					double a = Math.toRadians(getYaw()) + (tick - (m.hit + m.until) / 2.0) / (m.until - m.hit) * 1.4;
					Vec3d d = new Vec3d(-Math.sin(a), 0, Math.cos(a)), o = getPos().add(d.multiply(1.8)).add(0, 1.5, 0);
					if ((tick - m.hit) % 4 == 0) Fx.at(world, Fx.Kind.CONE, Fx.CINDER, o, d.add(0, -.06, 0), m.max, 13);
					if (tick % 4 == 0) { playSound(SoundEvents.ENTITY_BLAZE_SHOOT, 1.2f, .5f); for (LivingEntity e : near(world, m.max)) if (flat(e.getPos().subtract(getPos())).dotProduct(d) > .86) { hit(world, e, m.power); e.setOnFireFor(4); } }
				}
			}
			case SPIKES -> {
				if (tick >= m.hit && tick <= m.until && (tick - m.hit) % 2 == 0) {
					int k = (tick - m.hit) / 2;
					for (int side = -1; side <= 1; side++) {
						Vec3d d = dash.rotateY(side * .32f), p = getPos().add(d.multiply(2 + k * 1.7));
						BlockPos b = ground(world, BlockPos.ofFloored(p.x, getY() + 2, p.z));
						if (b == null) continue;
						world.spawnEntity(new EvokerFangsEntity(world, p.x, b.getY(), p.z, (float) Math.atan2(d.z, d.x), 2, this));
						dust(world, p.x, b.getY(), p.z, 6);
					}
					if (k == 0) { shake(world, .5f); playSound(SoundEvents.BLOCK_ROOTED_DIRT_BREAK, 2, .5f); }
				}
			}
			case CHARGE -> {
				if (during) {
					double v = species == Species.CINDERBULL ? .62 : .75;
					setVelocity(dash.x * v, getVelocity().y, dash.z * v); velocityModified = true;
					if (tick % 3 == 0) dust(world, getX(), getY(), getZ(), 8);
					if (species == Species.CINDERBULL && tick % 2 == 0) world.spawnParticles(ParticleTypes.FLAME, getX(), getY() + .3, getZ(), 6, .8, .2, .8, .02);
					for (LivingEntity e : near(world, getWidth() * .5 + 1.4)) if (flat(e.getPos().subtract(getPos())).dotProduct(dash) > .1 && e.hurtTime == 0) { hit(world, e, m.power); push(e, 1.3, .5); if (species == Species.CINDERBULL) e.setOnFireFor(3); }
					if (species == Species.SIEGEBREAKER && horizontalCollision && tick % 2 == 0) Instinct.breach(world, this, 3); // walls are for others
					if (horizontalCollision && tick > m.hit + (species == Species.SIEGEBREAKER ? 14 : 3)) { shake(world, .9f); playSound(Arachnophobia.sound("slam"), 2, .8f); addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 6)); rest = 60; tick = m.until + 1; } // ran into a wall: free hits
				}
			}
			case METEOR -> { // stones fall where you stood a second ago
				if (during && (tick - m.hit) % 5 == 0 && t != null) {
					Vec3d at = t.getPos().add(random.nextGaussian() * 1.2, 0, random.nextGaussian() * 1.2); BlockPos b = ground(world, BlockPos.ofFloored(at.x, t.getY() + 2, at.z)); if (b != null) falls.add(new double[] {at.x, b.getY(), at.z, 18, 0});
				}
			}
			case BOMB -> { if (now && t != null) { playSound(SoundEvents.ENTITY_WITHER_SHOOT, 1.4f, .7f); falls.add(new double[] {t.getX(), t.getY(), t.getZ(), 14, 0}); } }
			case HOURS -> { // twelve signs around you, struck one after another
				if (now && t != null) for (int i = 0; i < 12; i++) { double a = i * Math.PI / 6 - Math.PI / 2, q = species == Species.CLOCKMAKER ? 5 : 1.5 + i * .55; BlockPos b = ground(world, BlockPos.ofFloored(t.getX() + Math.cos(a) * q, t.getY() + 2, t.getZ() + Math.sin(a) * q)); if (b != null) falls.add(new double[] {b.getX() + .5, b.getY(), b.getZ() + .5, 16 + i * 3, 0, 1}); }
				if (during && (tick - m.hit) % 3 == 0) playSound(species == Species.CLOCKMAKER ? SoundEvents.BLOCK_NOTE_BLOCK_HAT.value() : SoundEvents.BLOCK_NOTE_BLOCK_DIDGERIDOO.value(), 2, .6f + (tick - m.hit) * .02f);
			}
			case VORTEX -> {
				if (now && t != null) { hole = t.getPos().add(0, 1.4, 0); Fx.at(world, Fx.Kind.VORTEX, tone(), hole, 2.2, m.until - m.hit); playSound(Arachnophobia.sound("pw_hole"), 2, .8f); }
				if (during && hole != null) for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, new net.minecraft.util.math.Box(hole, hole).expand(9), this::meat)) { Vec3d v = hole.subtract(Fx.middle(e)); double q = Math.max(1, v.length()); v = v.normalize().multiply(Math.min(.11, .42 / q)); e.addVelocity(v.x, v.y * .5 + .01, v.z); e.velocityModified = true; }
				if (tick == m.until && hole != null) { Fx.at(world, Fx.Kind.BURST, tone(), hole, 5, 16); Fx.at(world, Fx.Kind.RING, tone(), hole.add(0, -1.3, 0), 6, 14); playSound(Arachnophobia.sound("nova"), 2, 1); for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, new net.minecraft.util.math.Box(hole, hole).expand(3.4), this::meat)) { hit(world, e, m.power); push(e, .9, .6); } hole = null; }
			}
			case BEAM -> { // sweeps from side to side; stand behind a pillar
				if (during && (tick - m.hit) % 3 == 0) {
					double a = Math.toRadians(getYaw()) + Math.sin((tick - m.hit) / (double) (m.until - m.hit) * Math.PI * 2) * .62; Vec3d o = getEyePos(), d = new Vec3d(-Math.sin(a), t == null ? -.08 : MathHelper.clamp((t.getEyeY() - .5 - o.y) / Math.max(3, distanceTo(t)), -.5, .3), Math.cos(a)).normalize();
					Vec3d end = world.raycast(new net.minecraft.world.RaycastContext(o, o.add(d.multiply(m.max)), net.minecraft.world.RaycastContext.ShapeType.COLLIDER, net.minecraft.world.RaycastContext.FluidHandling.NONE, this)).getPos(); Fx.at(world, Fx.Kind.BEAM, tone(), o, end, .32, 6); if (tick % 6 == 0) playSound(Arachnophobia.sound("pw_prism"), 1.4f, .7f);
					for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, new net.minecraft.util.math.Box(o, end).expand(1), this::meat)) if (e.getBoundingBox().expand(.35).raycast(o, end).isPresent()) hit(world, e, m.power);
				}
			}
			case ROOTS -> { if (now && t != null) for (int i = 0; i < 7; i++) { double a = i * 1.05, q = i == 0 ? 0 : 3.4; BlockPos b = ground(world, BlockPos.ofFloored(t.getX() + Math.cos(a) * q, t.getY() + 2, t.getZ() + Math.sin(a) * q)); if (b != null) falls.add(new double[] {b.getX() + .5, b.getY(), b.getZ() + .5, 20, 0, 2}); } }
			case SHARDS -> { // three waves of ice: jump over each
				if (during && (tick - m.hit) % 10 == 0) { double q = 3.5 + (tick - m.hit) / 10 * 3.6; shake(world, .6f); playSound(SoundEvents.BLOCK_GLASS_BREAK, 2, .6f); Fx.at(world, Fx.Kind.SHARDS, tone(), getPos(), q, 18); Fx.at(world, Fx.Kind.RING, tone(), getPos(), q + 1.2, 10); for (LivingEntity e : near(world, q + 1.6)) if (e.isOnGround() && Math.abs(distanceTo(e) - q) < 2.2) { hit(world, e, m.power); push(e, .4, .5); e.setFrozenTicks(260); } }
			}
			case CLONE -> { if (now) for (int i = 0; i < 2; i++) { if (!(Arachnophobia.CRITTERS.get(species).create(world, SpawnReason.MOB_SUMMONED) instanceof Brute b)) continue; Vec3d side = dash.rotateY(i == 0 ? 1.57f : -1.57f).multiply(3); b.refreshPositionAndAngles(getX() + side.x, getY(), getZ() + side.z, getYaw(), 0); if (!world.isSpaceEmpty(b)) b.setPosition(getPos()); b.ghost = 260; b.setTarget(t); world.spawnEntity(b); Fx.at(world, Fx.Kind.BURST, tone(), Fx.middle(b), 2.4, 14); Fx.at(world, Fx.Kind.BURST, tone(), Fx.middle(this), 2.4, 14); } }
			case DUST -> { if (during && (tick - m.hit) % 5 == 0) { Fx.at(world, Fx.Kind.SMOKE, species == Species.CROW_CAPTAIN ? 0x1C1626 : 0xC87A9A, getPos().add(0, 1.4, 0), m.max * .5, 26); for (LivingEntity e : near(world, m.max * .6)) { hit(world, e, m.power * .5f); if (!e.hasStatusEffect(StatusEffects.BLINDNESS)) e.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 30, 0), this); if (species != Species.KRAKEN) e.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 120, 0), this); push(e, .5, .15); } } }
			case DARK -> { if (now) { // every lamp nearby forgets how to burn
				playSound(Arachnophobia.sound("pw_hole"), 2, .5f); Fx.at(world, Fx.Kind.SMOKE, 0x181418, getPos().add(0, 2, 0), 9, 50); Fx.at(world, Fx.Kind.RING, tone(), getPos(), 14, 20);
				for (LivingEntity e : near(world, 26)) if (e instanceof PlayerEntity) { e.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 200, 0), this); e.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 0), this); e.removeStatusEffect(StatusEffects.NIGHT_VISION); }
				addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 160, 1, true, false)); } }
			case ROAR -> { if (now) { // knees give way
				playSound(roar(), 3.4f, .8f); shake(world, 1.2f); Fx.at(world, Fx.Kind.RING, tone(), getPos(), m.max, 22); Fx.at(world, Fx.Kind.SHELL, tone(), getEyePos(), 6, 18);
				for (LivingEntity e : near(world, m.max)) { double k = 1 - distanceTo(e) / (m.max * 1.6); hit(world, e, m.power); push(e, .6 + k, .3); e.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 70, 3), this); e.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 140, 0), this); }
			} }
			case COIL -> { // the ring closes: get out of it before it does
				if (now) { playSound(Arachnophobia.sound("hoodsnake_idle"), 2, .5f); Fx.at(world, Fx.Kind.RING, tone(), getPos(), m.max, 14); }
				if (during && t != null && distanceTo(t) - getWidth() * .5 < m.max && canSee(t)) { Vec3d d = getPos().subtract(t.getPos()).multiply(1, 0, 1); if (d.length() > getWidth() * .7) { t.addVelocity(d.x * .035, .01, d.z * .035); t.velocityModified = true; } t.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 20, 4), this); if ((tick - m.hit) % 7 == 0) { hit(world, t, m.power); Fx.at(world, Fx.Kind.RUNE, tone(), t.getPos(), 1.8, 10); } }
			}
			case ARMS -> { if (now && t != null) arms(world, t, enraged ? 3 : 2); }
			case RAM -> { // down, under the planks, and up through them where you stand
				if (now && t != null) { playSound(SoundEvents.ENTITY_GENERIC_SPLASH, 2, .5f); falls.add(new double[] {t.getX(), t.getY(), t.getZ(), 20, 0, 4}); if (enraged) for (int i = 0; i < 2; i++) { double a = random.nextDouble() * 6.28; falls.add(new double[] {t.getX() + Math.cos(a) * 4, t.getY(), t.getZ() + Math.sin(a) * 4, 26 + i * 6, 0, 4}); } }
			}
			case BLAST -> { // it swells: get away from it, or behind a wall
				if (tick == 1) { Fx.at(world, Fx.Kind.RUNE, 0xFF3A28, getPos().add(0, .06, 0), m.max + 1, m.hit); playSound(SoundEvents.ENTITY_CREEPER_PRIMED, 4, .5f); }
				if (tick < m.hit && tick % 8 == 0) { Fx.at(world, Fx.Kind.SHELL, tone(), Fx.middle(this), getWidth() * (.5 + tick * .012), 8); shake(world, tick * .012f); }
				if (now) { Vec3d o = Fx.middle(this); Fx.at(world, Fx.Kind.BURST, tone(), o, m.max, 20); Fx.at(world, Fx.Kind.RING, tone(), getPos(), m.max + 2, 18); Fx.at(world, Fx.Kind.CRACK, tone(), getPos(), m.max * .8, 90); world.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, o.x, o.y, o.z, 4, 2, 2, 2, 0); playSound(SoundEvents.ENTITY_GENERIC_EXPLODE.value(), 4, .6f); shake(world, 1.6f);
					for (LivingEntity e : near(world, m.max)) if (canSee(e)) { hit(world, e, m.power * (float) Math.max(.35, 1 - distanceTo(e) / (m.max * 1.4))); push(e, 1.3, .7); } }
			}
			case ARROWS -> { if (during && t != null && (tick - m.hit) % 9 == 0) { face(t); for (int i = 0; i < (enraged ? 7 : 5); i++) Banner.bolt(world, this, t, species.damage * m.power, 2.6f, i == 0 ? .5f : 6); playSound(SoundEvents.ENTITY_SKELETON_SHOOT, 2, .5f); } }
			case FIRE -> { // out of one hand, out of the other; each lands where you were
				if (during && t != null && (tick - m.hit) % 8 == 0) { double a = Math.toRadians(getYaw()), q = ((tick - m.hit) / 8 % 2 == 0 ? -1 : 1) * getWidth() * .6; Vec3d o = getPos().add(Math.cos(a) * q - Math.sin(a) * getWidth() * .6, getHeight() * .62, Math.sin(a) * q + Math.cos(a) * getWidth() * .6), to = t.getPos().add(t.getVelocity().multiply(7, 0, 7));
					Fx.at(world, Fx.Kind.COMET, tone(), o, to.add(0, .3, 0), 1.1, 15); Fx.at(world, Fx.Kind.RUNE, tone(), to, 2.6, 15); falls.add(new double[] {to.x, t.getY(), to.z, 15, 1}); playSound(SoundEvents.ENTITY_GHAST_SHOOT, 2, .6f); }
			}
			case GUARD -> { if (now) playSound(SoundEvents.ITEM_SHIELD_BLOCK, 1.5f, .6f); }
			case SUMMON -> { if (now) summon(world, t); }
			case BLINK -> {
				if (now && t != null) {
					Fx.at(world, Fx.Kind.SMOKE, dim(tone()), getPos().add(0, getHeight() * .4, 0), 1.9, 26); Fx.at(world, Fx.Kind.BURST, tone(), getPos().add(0, getHeight() * .5, 0), 2.4, 12);
					for (int i = 0; i < 12; i++) { double a = random.nextDouble() * 6.28, r = 5 + random.nextDouble() * 5; if (teleport(t.getX() + Math.cos(a) * r, t.getY(), t.getZ() + Math.sin(a) * r, false)) break; }
					t.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 90, 0), this);
					playSound(Arachnophobia.sound("h_laugh"), 2, .8f); Fx.at(world, Fx.Kind.PILLAR, tone(), getPos(), 1, 18);
					face(t);
				}
			}
		}
		int end = m.act == Act.LEAP ? tick >= 100 ? 110 : 90 : m.len;
		if (m.act == Act.SLAM && tick == m.hit + 1 && missed > 0 && chain > 0 && t != null && distanceTo(t) < 12) { rest = 34; chain = 9; } // the last great blow went into the ground: now is your time
		if (blow(m.act) && chain < (enraged ? 3 : 2) && tick >= m.until + 9 && t != null && t.isAlive() && ghost == 0) { // one blow out of another
			if (tick == m.until + 9) chained = random.nextFloat() < (enraged ? .85f : .6f);
			double d = distanceTo(t) - getWidth() * .5; int next = -1; if (chained) for (int i = 0; i < moves.size(); i++) if (i != last && able(moves.get(i).act) && blow(moves.get(i).act) && d <= reach(moves.get(i).max) && (next < 0 || random.nextBoolean())) next = i;
			if (next >= 0) { chain++; int c = chain; start(world, next, t); chain = c; return; }
		}
		if (tick >= end) { if (chain > 0) { rest = Math.max(rest, 24 + 8 * Math.min(3, chain)); world.spawnParticles(ParticleTypes.CLOUD, getX(), getEyeY(), getZ(), 8, .4, .2, .4, .02); } chain = 0; move = null; rest = Math.max(rest, enraged ? 5 : 11 + random.nextInt(11)); }
	}

	private boolean chained;
	private static boolean blow(Act a) { return a == Act.ARC || a == Act.SLAM || a == Act.SPIN; }
	private List<LivingEntity> near(ServerWorld world, double r) { return world.getEntitiesByClass(LivingEntity.class, getBoundingBox().expand(r, 2.5, r), e -> e != this && e.isAlive() && !e.getCommandTags().contains(RETINUE) && !(e instanceof SpiderMob) && !(e instanceof Critter c && (c.species.hostile || c.species.goblin() && species == Species.GOBLINSHAMAN || c.species.angel() && heavenly())) && !(e instanceof PlayerEntity p && (p.isCreative() || p.isSpectator())) && distanceTo(e) - e.getWidth() * .5 < r + getWidth() * .5); }
	private boolean facing(LivingEntity e, double cos) { double a = Math.toRadians(getYaw()); return flat(e.getPos().subtract(getPos())).dotProduct(new Vec3d(-Math.sin(a), 0, Math.cos(a))) > cos; }
	private void hit(ServerWorld world, LivingEntity e, float power) { missed = 0; if (chain > 0) power *= .8f; if (Titans.is(species) && power > 1) power = 1 + (power - 1) * .5f; /* their blows are heavy as it is */ e.damage(world, getDamageSources().mobAttack(this), (float) Math.min(Titans.is(species) ? Titans.tier(species) > 1 ? 36 : 32 : 1e6, species.damage * power * (enraged ? 1.15 : 1) * Lords.wrath(this))); }
	private void push(LivingEntity e, double far, double up) { Vec3d d = flat(e.getPos().subtract(getPos())); e.addVelocity(d.x * far, up, d.z * far); e.velocityModified = true; }
	private void pull(LivingEntity e, double k) { Vec3d d = getPos().subtract(e.getPos()); e.addVelocity(d.x * k, .18, d.z * k); e.velocityModified = true; }
	private void hurt(ServerWorld world, double r, double cos, float power, double far, double up) { for (LivingEntity e : near(world, r)) if (facing(e, cos)) { hit(world, e, power); push(e, far, up); } }

	private void slam(ServerWorld world, double r, float power, double cos) {
		shake(world, 1f);
		playSound(Arachnophobia.sound("slam"), 2, 1); Fx.at(world, Fx.Kind.RING, tone(), getPos(), r + 1, 13); Fx.at(world, Fx.Kind.CRACK, tone(), getPos().add(dash.multiply(cos < 0 ? 0 : 2)), r * .8, 80);
		for (int i = 0; i < 28; i++) { double a = i * .2244; dust(world, getX() + Math.cos(a) * r * .6, getY(), getZ() + Math.sin(a) * r * .6, 5); }
		if (species == Species.CINDERBULL) world.spawnParticles(ParticleTypes.LAVA, getX(), getY() + .3, getZ(), 40, r * .4, .1, r * .4, 0);
		for (LivingEntity e : near(world, r)) if ((e.isOnGround() || sea() && e.isTouchingWater()) && facing(e, cos)) { hit(world, e, power * (float) Math.max(.45, 1 - distanceTo(e) / (r * 2.2))); push(e, .5, .55); if (species == Species.CINDERBULL) e.setOnFireFor(3); }
	}

	/** Its own colour for everything it swings and throws. */
	@Override int tone() { if (Titans.of(species) != null) return Titans.of(species).tone(); return switch (species) { case KEEPER -> Fx.GOLD; case WRECKBACK -> 0x58C8B8; case FATEWEAVER -> Fx.BLOOD; case MIREQUEEN -> Fx.VENOM; case GRAVEWARDEN -> Fx.BONE; case CHITINKNIGHT, BUTCHER -> Fx.BLOOD; case PUPPETEER -> Fx.GOLD; case BRIDE -> Fx.WEB; case HEADSMAN -> Fx.SOUL; case CLOCKMAKER, ORGANIST -> Fx.GOLD; case MOTHQUEEN -> 0xF08AB0; case MAWKING, PROGENITOR -> Fx.BLOOD; case SKYQUEEN -> 0x7CE8D8; case ICEGIANT -> Fx.ICE; case HYDRA, ROTTREE -> Fx.VENOM; case MIRRORKNIGHT -> Fx.PRISM; case VOIDHERALD -> Fx.VOID; case PHARAOH -> Fx.GOLD; case SWARMQUEEN -> 0xF0B030; case TIDELORD -> 0x50D8D0; case DEADLAMP -> 0xF08030; case ELDERPEDE -> Fx.BONE; case PYREMARSHAL -> Fx.CINDER; case JUNGLE_KING -> Fx.GOLD; case TITANOBOA -> Fx.VENOM; case SNOW_MOOSE -> Fx.ICE; case CROC_KING -> 0x5AD07A; case TYRANT_REX -> 0xE87A3C; case MEGALODON -> 0x58B8E8; case KRAKEN -> 0xD0407A; case AXE_CAPTAIN -> 0xB8B0C8; case CROW_CAPTAIN -> Fx.SHADOW; case NOOSE_CAPTAIN -> Fx.BONE; case SIEGEBREAKER -> 0xE07030; case CHAINED_KING -> Fx.BLOOD; default -> Fx.CINDER; }; }
	private static int dim(int c) { return (c >> 1 & 0x7F7F7F) + 0x101018 & 0xFFFFFF; }
	private void dust(ServerWorld world, double x, double y, double z, int n) {
		BlockState s = world.getBlockState(BlockPos.ofFloored(x, y - .3, z));
		if (s.isAir()) s = Blocks.DIRT.getDefaultState();
		world.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, s), x, y + .15, z, n, .3, .15, .3, .15);
	}

	private void shoot(ServerWorld world, LivingEntity t, WebShot.Type type, float speed, float spread) {
		if (species == Species.CROW_CAPTAIN) { Banner.bolt(world, this, t, species.damage * .6, 2.4f, spread * .6f); return; }
		WebShot s = new WebShot(world, this, type);
		Vec3d o = getEyePos().add(dash.multiply(getWidth() * .5)), d = t.getEyePos().subtract(o);
		s.setPosition(o); s.damage = (float) species.damage * .45f; s.setVelocity(d.x, d.y + d.horizontalLength() * .13, d.z, speed, spread);
		world.spawnEntity(s);
		playSound(SoundEvents.ENTITY_LLAMA_SPIT, 1, .7f);
	}

	/** Not he himself: his shape on her strings. One blow and it is rags. */
	private void puppet(ServerWorld world, LivingEntity t, Species who, double side) {
		if (!(Arachnophobia.CRITTERS.get(who).create(world, SpawnReason.MOB_SUMMONED) instanceof Brute b)) return; double a = Math.toRadians(getYaw()) + side; BlockPos p = ground(world, BlockPos.ofFloored(getX() - Math.sin(a) * 6, getY() + 2, getZ() + Math.cos(a) * 6)); if (p == null) return;
		b.refreshPositionAndAngles(p.getX() + .5, p.getY(), p.getZ() + .5, getYaw(), 0); b.ghost = 300; b.addCommandTag(RETINUE); b.setTarget(t); world.spawnEntity(b); Fx.at(world, Fx.Kind.THREAD, tone(), Fx.middle(b), new Vec3d(0, 16, 0), .2, 40); Fx.at(world, Fx.Kind.BURST, tone(), Fx.middle(b), 2.4, 14);
	}
	private void summon(ServerWorld world, LivingEntity t) {
		if (Titans.of(species) != null) { var l = Titans.of(species).court(); if (!l.isEmpty()) retinue(world, t, l.get(random.nextInt(l.size())).get()); return; }
		if (species == Species.FATEWEAVER) { if (phase == 0) retinue(world, t, Arachnophobia.type(Kind.SPIDERLING)); else if (phase == 1) { puppet(world, t, Species.AXE_CAPTAIN, -1); puppet(world, t, Species.NOOSE_CAPTAIN, 1); } else puppet(world, t, Species.CHAINED_KING, 0); return; }
		if (species == Species.PHARAOH || species == Species.SWARMQUEEN || species == Species.PYREMARSHAL) { retinue(world, t, Arachnophobia.type(species == Species.PHARAOH ? Kind.SCARAB : species == Species.PYREMARSHAL ? Kind.FIREANT : Kind.HORNET)); return; }
		Species what = switch (species) { case KEEPER -> Species.WRAITH; case WRECKBACK -> Species.DECKHAND; case MIREQUEEN -> Species.MIRELURK; case GRAVEWARDEN -> Species.BONEHOUND; case PUPPETEER -> Species.MARIONETTE; case BRIDE -> Species.COCOONED; case BUTCHER -> Species.GHOUL; case MOTHQUEEN -> Species.MOSQUITO; case MAWKING -> new Species[] {Species.SPLITJAW, Species.TOOTHWORM, Species.ROTPIG}[random.nextInt(3)]; case PROGENITOR -> new Species[] {Species.SPLITJAW, Species.MAWCRAWLER, Species.GUTWALKER, Species.OCULAR}[random.nextInt(4)]; case SKYQUEEN -> new Species[] {Species.RAZORWING, Species.STAREWEAVER, Species.SPOREWING}[random.nextInt(3)]; case ROTTREE -> Species.THORNLING; case ORGANIST -> Species.CULTIST; case TIDELORD -> Species.WATERSCORPION; case JUNGLE_KING -> Species.LIONESS; case TITANOBOA -> Species.ANACONDA; case SNOW_MOOSE -> Species.FROSTWIGHT; case CROC_KING -> Species.CROCODILE; case TYRANT_REX -> Species.VELOCIRAPTOR; case MEGALODON -> Species.TIGER_SHARK; case KRAKEN -> Species.GIANT_SQUID; case AXE_CAPTAIN -> Species.SHIELDBEARER; case CROW_CAPTAIN -> Species.BOLTSMAN; case NOOSE_CAPTAIN -> Species.FIREBRAND; case SIEGEBREAKER -> new Species[] {Species.SHIELDBEARER, Species.BOLTSMAN, Species.FIREBRAND}[random.nextInt(3)]; case CHAINED_KING -> new Species[] {Species.SILKCALLER, Species.SHIELDBEARER, Species.COCOONED}[random.nextInt(3)]; case DEADLAMP -> Species.CAVECRICKET.hostile ? Species.CAVECRICKET : Species.WHIPSPIDER; default -> Species.EMBERLING; };
		shake(world, .5f);
		playSound(Arachnophobia.sound("nova"), 1.6f, 1.2f); Fx.at(world, Fx.Kind.RUNE, tone(), getPos(), 5, 24);
		int have = world.getEntitiesByClass(Critter.class, getBoundingBox().expand(24), c -> c.species == what).size();
		for (int i = have; i < (enraged ? 4 : 3); i++) {
			double a = random.nextDouble() * 6.28;
			BlockPos b = ground(world, BlockPos.ofFloored(getX() + Math.cos(a) * 4, getY() + 2, getZ() + Math.sin(a) * 4));
			if (sea()) { double top = surface(world, getX(), getY() + getHeight() * .4, getZ()), q = getWidth() * .5 + 2; b = Double.isNaN(top) ? null : BlockPos.ofFloored(getX() + Math.cos(a) * q, top - 3, getZ() + Math.sin(a) * q); if (b != null && !wet(world, b)) b = null; }
			if (b == null) continue;
			Critter c = Arachnophobia.CRITTERS.get(what).create(world, SpawnReason.MOB_SUMMONED);
			if (c == null) continue;
			c.refreshPositionAndAngles(b.getX() + .5, b.getY(), b.getZ() + .5, random.nextFloat() * 360, 0);
			if (!world.isSpaceEmpty(c)) continue;
			if (!what.hostile) { c.leaveAfter(900); c.addCommandTag(RETINUE); }
			c.setTarget(t);
			world.spawnEntity(c); Fx.at(world, Fx.Kind.PILLAR, tone(), c.getPos(), .7, 20);
			dust(world, c.getX(), c.getY(), c.getZ(), 30);
		}
	}

	/** Beetles out of the sand, hornets out of the comb. */
	private void retinue(ServerWorld world, LivingEntity t, net.minecraft.entity.EntityType<? extends net.minecraft.entity.mob.MobEntity> type) {
		shake(world, .5f); playSound(Arachnophobia.sound("nova"), 1.6f, 1.2f); Fx.at(world, Fx.Kind.RUNE, tone(), getPos(), 5, 24);
		for (int i = world.getEntitiesByType(type, getBoundingBox().expand(24), e -> true).size(), k = 0; i < (enraged ? 6 : 4) && k < 12; k++) {
			double a = random.nextDouble() * 6.28; BlockPos b = ground(world, BlockPos.ofFloored(getX() + Math.cos(a) * 5, getY() + 2, getZ() + Math.sin(a) * 5)); if (b == null) continue;
			net.minecraft.entity.mob.MobEntity c = type.create(world, SpawnReason.MOB_SUMMONED); if (c == null) return;
			c.refreshPositionAndAngles(b.getX() + .5, b.getY(), b.getZ() + .5, random.nextFloat() * 360, 0); if (!world.isSpaceEmpty(c)) continue;
			c.addCommandTag(RETINUE); if (!(c instanceof SpiderMob)) c.initialize(world, world.getLocalDifficulty(b), SpawnReason.MOB_SUMMONED, null); if (c.getType().isIn(net.minecraft.registry.tag.EntityTypeTags.UNDEAD)) c.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.FIRE_RESISTANCE, -1, 0, true, false)); c.setTarget(t); world.spawnEntity(c); i++; Fx.at(world, Fx.Kind.PILLAR, tone(), c.getPos(), .7, 20); dust(world, c.getX(), c.getY(), c.getZ(), 30);
		}
	}

	static BlockPos ground(ServerWorld world, BlockPos p) {
		for (int i = 0; i < 7; i++, p = p.down()) if (world.getBlockState(p).getCollisionShape(world, p).isEmpty() && world.getBlockState(p.down()).isSideSolidFullSquare(world, p.down(), net.minecraft.util.math.Direction.UP)) return p;
		return null;
	}

	private void shake(ServerWorld world, float power) { for (ServerPlayerEntity p : world.getPlayers(p -> p.squaredDistanceTo(this) < 32 * 32)) Net.send(p, new Net.Shake(getX(), getY(), getZ(), power)); }

	@Override
	public boolean damage(ServerWorld world, DamageSource source, float amount) {
		if (species == Species.PROGENITOR && fed > 0 && !source.isIn(net.minecraft.registry.tag.DamageTypeTags.BYPASSES_INVULNERABILITY)) amount *= .2f;
		if (ghost > 0) { shatter(world); return true; }
		if (bound && !source.isIn(net.minecraft.registry.tag.DamageTypeTags.BYPASSES_INVULNERABILITY)) { amount *= .1f; if (source.getAttacker() instanceof PlayerEntity p) p.sendMessage(net.minecraft.text.Text.translatable("message.arachnophobia_nightmare.loom.spools", spools.size()), true); }
		if (waking > 0 && !source.isIn(net.minecraft.registry.tag.DamageTypeTags.BYPASSES_INVULNERABILITY)) amount *= .2f;
		if (getCommandTags().contains(Banner.CAPTIVE) && !source.isIn(net.minecraft.registry.tag.DamageTypeTags.BYPASSES_INVULNERABILITY)) { playSound(SoundEvents.BLOCK_CHAIN_HIT, 2, .6f); if (source.getAttacker() instanceof PlayerEntity p) p.sendMessage(net.minecraft.text.Text.translatable("message.arachnophobia_nightmare.king.chained"), true); return false; }
		if (move != null && move.act == Act.GUARD && tick >= move.hit && tick <= move.until && source.getSource() != null) { // the shield holds the front, the back is open
			if (facing2(source.getSource().getPos())) {
				playSound(SoundEvents.ITEM_SHIELD_BLOCK, 1.4f, .8f);
				if (source.getSource() instanceof LivingEntity e) { hit(world, e, .4f); push(e, 1.1, .35); }
				return false;
			}
			amount *= 1.6f;
		}
		return super.damage(world, source, amount);
	}
	private boolean facing2(Vec3d p) { double a = Math.toRadians(getYaw()); return flat(p.subtract(getPos())).dotProduct(new Vec3d(-Math.sin(a), 0, Math.cos(a))) > .1; }

	@Override public void onDeath(DamageSource s) { super.onDeath(s); if (species == Species.PROGENITOR && getWorld() instanceof ServerWorld w && w.getRegistryKey() == Womb.WORLD) Womb.slain(w); if (species == Species.FATEWEAVER && getWorld() instanceof ServerWorld w) { Loom.unwind(w, spools); for (Brute b : w.getEntitiesByClass(Brute.class, getBoundingBox().expand(80), b -> b.ghost > 0)) b.shatter(w); if (w.getRegistryKey() == Loom.WORLD) Loom.slain(w); } }
	@Override public boolean handleFallDamage(float distance, float multiplier, DamageSource source) { return false; }
	@Override public void onStartedTrackingBy(ServerPlayerEntity player) { super.onStartedTrackingBy(player); }
	@Override public void onStoppedTrackingBy(ServerPlayerEntity player) { super.onStoppedTrackingBy(player); bar.removePlayer(player); }
	/** For the tests: no entry, nothing recharging, nothing in the air. */
	public void quiet() { met = true; waking = 0; move = null; chain = 0; rest = 40; falls.clear(); }
	/** For the picture tests: play a given move now. */
	public void demo(int i, LivingEntity t) { if (getWorld() instanceof ServerWorld w) start(w, i, t); }

	@Override
	protected void updatePostDeath() { if (deathTime == SCENE - 1 && species == Species.JUNGLE_KING && getWorld() instanceof ServerWorld w) heir(w); super.updatePostDeath(); }
	/** The cub that was hiding behind the throne goes with whoever beat its father. */
	private void heir(ServerWorld w) {
		if (!(Arachnophobia.CRITTERS.get(Species.LION_CUB).create(w, SpawnReason.TRIGGERED) instanceof Critter cub)) return; cub.refreshPositionAndAngles(getX(), getY() + .2, getZ(), getYaw(), 0); cub.setPersistent();
		PlayerEntity p = attackingPlayer != null ? attackingPlayer : w.getClosestPlayer(this, 40); if (p != null) { cub.tame(p); p.sendMessage(net.minecraft.text.Text.translatable("message.arachnophobia_nightmare.heir").formatted(net.minecraft.util.Formatting.GOLD), false); }
		w.spawnEntity(cub); w.spawnParticles(ParticleTypes.HEART, cub.getX(), cub.getY() + .8, cub.getZ(), 12, .5, .4, .5, 0); cub.playSound(SoundEvents.ENTITY_OCELOT_AMBIENT, 1, 1.4f);
	}
}
