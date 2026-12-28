package dev.center.arachnophobia;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameRules;

/** The hall takes part in the fight: at half the lights go out and pillars come down, at a quarter the floor opens. Only in lairs of our own, never at somebody's house. */
public final class Arena {
	private Arena() { }
	private static final String ONE = "a_arena1", TWO = "a_arena2";

	/** Only the tests set this: a hall that no structure owns. */
	public static boolean everywhere;
	static void tick(ServerWorld w, MobEntity boss, int tone) {
		if (boss.age % 10 != 0 || boss.getTarget() == null || !boss.isAlive()) return; float k = boss.getHealth() / boss.getMaxHealth();
		if (k >= .5f || boss.getCommandTags().contains(k < .25f ? TWO : ONE) || !ours(w, boss)) return;
		if (boss.addCommandTag(ONE)) { dim(w, boss, 8); topple(w, boss, boss.getTarget(), 3); } if (k < .25f && boss.addCommandTag(TWO)) { dim(w, boss, 8); open(w, boss, tone); }
	}
	private static boolean ours(ServerWorld w, MobEntity b) { return w.getGameRules().getBoolean(GameRules.DO_MOB_GRIEFING) && (everywhere || w.getStructureAccessor().getStructureContaining(b.getBlockPos(), s -> s.getKey().isPresent() && s.getKey().get().getValue().getNamespace().equals(Arachnophobia.ID)).hasChildren()); }
	/** The lamps do not come back while the master of the hall stands. */
	static boolean dark(ServerWorld w, BlockPos p) { return !w.getEntitiesByClass(MobEntity.class, new Box(p).expand(40), e -> e.isAlive() && e.getCommandTags().contains(ONE)).isEmpty(); }
	private static void dim(ServerWorld w, MobEntity b, int n) { for (int i = 0; i < n; i++) { int at = i * 8; Arsenal.later(t -> { if (t < at) return true; Snuffed.snuff(w, b.getBlockPos(), 18); return false; }); } }

	private static boolean stone(ServerWorld w, BlockPos p) { BlockState s = w.getBlockState(p); return s.isFullCube(w, p) && !s.hasBlockEntity() && s.getHardness(w, p) >= 0 && s.getHardness(w, p) < 60; }
	/** The cells of a pillar at this height, null for a wall or nothing. */
	private static List<BlockPos> pillar(ServerWorld w, BlockPos p) {
		if (!stone(w, p)) return null; List<BlockPos> l = new ArrayList<>(); Set<BlockPos> seen = new HashSet<>(); ArrayDeque<BlockPos> q = new ArrayDeque<>(); q.add(p); seen.add(p);
		while (!q.isEmpty()) { BlockPos c = q.poll(); l.add(c); if (l.size() > 9) return null; for (Direction d : Direction.Type.HORIZONTAL) { BlockPos n = c.offset(d); if (seen.add(n) && w.getBlockState(n).isSideSolidFullSquare(w, n, d.getOpposite())) { if (!stone(w, n)) return null; q.add(n); } } }
		return l;
	}
	/** Answers how many came down. */
	public static int topple(ServerWorld w, MobEntity b, LivingEntity at, int most) {
		BlockPos o = BlockPos.ofFloored(at.getX(), at.getY(), at.getZ()); Set<BlockPos> seen = new HashSet<>(); int n = 0;
		for (BlockPos p : BlockPos.iterateOutwards(o.up(2), 14, 0, 14)) {
			BlockPos c = p.toImmutable(); if (n >= most) break; if (c.isWithinDistance(o.up(2), 2.5) || seen.contains(c)) continue; List<BlockPos> l = pillar(w, c); if (l == null) continue; seen.addAll(l); List<BlockPos> up = pillar(w, c.up(3)); if (up == null || pillar(w, c.up()) == null) continue;
			int wait = 26 + n * 22; n++; Vec3d foot = c.toCenterPos(); Fx.at(w, Fx.Kind.RUNE, Fx.BLOOD, foot.add(0, -1.9, 0), 3, wait); w.playSound(null, c, SoundEvents.BLOCK_DEEPSLATE_BREAK, SoundCategory.HOSTILE, 3, .4f);
			Arsenal.later(t -> { if (t % 4 == 0) for (BlockPos q : l) w.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, w.getBlockState(q)), q.getX() + .5, q.getY() - .5, q.getZ() + .5, 5, .5, .6, .5, .05); if (t < wait) return true; fall(w, l, at.getPos().subtract(foot)); return false; });
		}
		return n;
	}
	/** The higher the stone, the farther it flies; a stump stays. */
	private static void fall(ServerWorld w, List<BlockPos> cells, Vec3d way) {
		Vec3d d = new Vec3d(way.x, 0, way.z).normalize(); int left = 70; BlockPos c = cells.getFirst(); int top = 0; while (top < 9 && pillar(w, c.up(top + 1)) != null) top++; // not a piece of the ceiling
		for (int h = top; h >= 0; h--) for (BlockPos q : cells) { BlockPos p = q.up(h); boolean whole = true; for (int i = 0; i <= h && whole; i++) whole = stone(w, q.up(i)); if (!whole || left-- <= 0) continue; FallingBlockEntity f = FallingBlockEntity.spawnFromBlock(w, p, w.getBlockState(p)); f.setVelocity(d.x * (.06 + h * .055), .04, d.z * (.06 + h * .055)); f.setHurtEntities(1.2f, 9); f.dropItem = false; f.velocityModified = true; }
		w.playSound(null, c, Arachnophobia.sound("heavy_slam"), SoundCategory.HOSTILE, 3, .7f); for (var p : w.getPlayers(p -> p.squaredDistanceTo(c.toCenterPos()) < 1600)) Net.send(p, new Net.Shake(c.getX(), c.getY(), c.getZ(), 1.4f));
	}
	/** Shallow holes with webs in them; one can always climb out. Answers how many there will be. */
	public static int open(ServerWorld w, MobEntity b, int tone) {
		int n = 0; List<BlockPos> had = new ArrayList<>();
		for (int i = 0; i < 60 && n < 6; i++) {
			double a = w.random.nextDouble() * 6.283, r = 3 + w.random.nextDouble() * 9; BlockPos o = BlockPos.ofFloored(b.getX() + Math.cos(a) * r, b.getY() + .8, b.getZ() + Math.sin(a) * r); int low = 0; while (low < 5 && !firm(w, o.down(low), 3)) low++; BlockPos p = o.down(low); if (had.stream().anyMatch(q -> q.isWithinDistance(p, 5.5)) || low == 5) continue; had.add(p); n++;
			int wait = 40 + n * 6; Fx.at(w, Fx.Kind.CRACK, tone, p.toCenterPos().add(0, .52, 0), 2.6, wait + 10);
			Arsenal.later(t -> {
				if (t < wait) return true; w.playSound(null, p, SoundEvents.BLOCK_DEEPSLATE_BREAK, SoundCategory.HOSTILE, 3, .5f);
				for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) { double d = Math.hypot(x, z); if (d > 2.3) continue; BlockPos q = p.add(x, 0, z); int deep = d < 1.5 ? 2 : 1; for (int y = 0; y < deep; y++) if (stone(w, q.down(y)) && stone(w, q.down(y + 1)) && w.getBlockState(q.up()).getCollisionShape(w, q.up()).isEmpty()) { w.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, w.getBlockState(q)), q.getX() + .5, q.getY() + 1, q.getZ() + .5, 5, .3, .2, .3, .05); w.setBlockState(q.down(y), y == 1 && w.random.nextInt(5) < 2 ? tone == Fx.CINDER ? Blocks.FIRE.getDefaultState() : Blocks.COBWEB.getDefaultState() : Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS); } }
				return false;
			});
		}
		return n;
	}
	private static boolean firm(ServerWorld w, BlockPos p, int deep) { for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) { if (!w.getBlockState(p.add(x, 1, z)).getCollisionShape(w, p.add(x, 1, z)).isEmpty()) return false; for (int y = 0; y <= deep; y++) if (!stone(w, p.add(x, -y, z))) return false; } return true; }
}
