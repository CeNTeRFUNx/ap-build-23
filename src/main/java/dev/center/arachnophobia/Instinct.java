package dev.center.arachnophobia;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;

import net.minecraft.block.BlockState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameRules;

/** What makes one spider different from another: how it waits, when it dares, what it does after the bite. Server side. */
final class Instinct {
	private final SpiderMob me;
	private int nerve, rest, lost, threat;
	private boolean warned;
	private Vec3d seen;

	Instinct(SpiderMob me) { this.me = me; }

	/** True: this tick the beast has a will of its own and the hunt waits. */
	boolean tick(ServerWorld w, LivingEntity t) {
		if (rest > 0) rest--;
		if (t == null) { warned = false; nerve = 0; return search(w); }
		double d = me.distanceTo(t) - me.kind.width * .5;
		boolean sees = me.canSee(t);
		if (sees) { seen = t.getPos(); lost = 0; }
		switch (me.kind) {
			case SPIDERLING -> { // brave only in company
				int kin = w.getEntitiesByClass(SpiderMob.class, me.getBoundingBox().expand(9), e -> e != me && !e.isTame() && e.getTarget() != null).size();
				if (kin >= 2 || t.getHealth() < t.getMaxHealth() * .45f || me.getHealth() < me.getMaxHealth() || d < 1.6) return false;
				circle(t, 6.5, 1.0); return true;
			}
			case JUMPER -> {
				if (rest == 0 && me.isOnGround() && t instanceof PlayerEntity p && d < 11 && aimed(p)) { rest = 34; hop(side(t, me.getRandom().nextBoolean() ? 1 : -1), .75, .38); return true; }
			}
			case WIDOW -> { // freezes, waits, then all at once
				if (nerve >= 0 && d > 5 && me.hurtTime == 0 && ++nerve < 150 && !(t instanceof PlayerEntity p && !facing(p))) { hold(t); return true; }
				nerve = -1;
			}
			case TARANTULA -> { // rears up first; whoever stays gets what was promised
				if (!warned && sees && d < 9) { warned = true; threat = 32; w.sendEntityStatus(me, (byte) (SpiderMob.SKILL + Kind.Skill.ROAR.ordinal())); me.playSound(Arachnophobia.sound("large_idle"), 1.6f, .8f); }
				if (threat > 0) { threat--; hold(t); return true; }
				if (me.hurtTime == 9 && rest == 0 && d < 5) { rest = 170; w.spawnParticles(ParticleTypes.WHITE_ASH, me.getX(), me.getBodyY(.8), me.getZ(), 60, 1.2, .6, 1.2, .02); for (LivingEntity e : w.getEntitiesByClass(LivingEntity.class, me.getBoundingBox().expand(3), e -> !(e instanceof SpiderMob))) { e.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 50, 0), me); e.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 0), me); } }
			}
			case WEAVER -> { if (d < 6 && sees) { flee(t, 1.25); return true; } if (d < 12 && sees) { circle(t, 9, .8); return true; } }
			case ALBINO -> { // white and blind: it hears
				boolean quiet = t.isSneaking() && !t.isSprinting();
				if (quiet && d > 3 && me.hurtTime == 0) { if (++lost > 30) { me.setTarget(null); lost = 0; return true; } hold(null); return true; }
				lost = 0;
			}
			case NIGHTMARE -> {
				if (me.age % 25 == 0 && w.getGameRules().getBoolean(GameRules.DO_MOB_GRIEFING)) for (BlockPos p : BlockPos.iterateOutwards(me.getBlockPos().up(), 7, 3, 7)) if (snuff(w, p)) break;
			}
			case LANTERN -> { if (d > 6 && me.hurtTime == 0 && me.getHealth() >= me.getMaxHealth()) { hold(t); if (me.age % 70 == 0) me.playSound(Arachnophobia.sound("h_whisper"), .8f, 1.2f); return true; } }
			case BELLYMAW -> {
				if (rest == 0 && sees && d > 2 && d < 7) { rest = 110; w.sendEntityStatus(me, SpiderMob.ATTACK); me.playSound(Arachnophobia.sound("large_attack"), 1.4f, .7f); Vec3d v = me.getPos().subtract(t.getPos()).multiply(1, 0, 1).normalize().multiply(.9); t.addVelocity(v.x, .28, v.z); t.velocityModified = true; }
			}
			case CRYSTAL -> { if (me.hurtTime == 9 && rest == 0) { rest = 70; Vec3d to = t.getPos().add(side(t, me.getRandom().nextBoolean() ? 1 : -1).multiply(5)); w.spawnParticles(ParticleTypes.GLOW, me.getX(), me.getBodyY(.5), me.getZ(), 24, .5, .4, .5, .1); if (me.teleport(to.x, t.getY(), to.z, false)) { me.playSound(Arachnophobia.sound("void_blink"), .8f, 1.5f); w.spawnParticles(ParticleTypes.GLOW, me.getX(), me.getBodyY(.5), me.getZ(), 24, .5, .4, .5, .1); } } }
			default -> { }
		}
		return false;
	}

	/** Straight after a bite. */
	void struck(LivingEntity t) {
		if (!me.isOnGround()) return;
		switch (me.kind) {
			case JUMPER -> hop(me.getPos().subtract(t.getPos()).multiply(1, 0, 1).normalize().add(side(t, me.getRandom().nextBoolean() ? .7 : -.7)), .62, .34);
			case SPIDERLING -> { if (me.getRandom().nextInt(3) == 0) hop(me.getPos().subtract(t.getPos()).multiply(1, 0, 1).normalize(), .4, .25); }
			default -> { }
		}
	}

	/** Goes to where the prey was last seen and looks behind the corner. */
	private boolean search(ServerWorld w) {
		if (seen == null) return false;
		if (++lost > 160) { seen = null; lost = 0; return false; }
		if (lost % 40 == 1) { Vec3d p = lost < 80 ? seen : seen.add(me.getRandom().nextGaussian() * 5, 0, me.getRandom().nextGaussian() * 5); me.getNavigation().startMovingTo(p.x, p.y, p.z, .9); }
		return false;
	}

	private boolean snuff(ServerWorld w, BlockPos p) {
		BlockState s = w.getBlockState(p);
		if (s.getBlock() instanceof net.minecraft.block.CandleBlock && s.get(net.minecraft.block.CandleBlock.LIT)) { w.setBlockState(p, s.with(net.minecraft.block.CandleBlock.LIT, false)); }
		else if (s.getBlock() instanceof net.minecraft.block.AbstractTorchBlock && !me.getCommandTags().contains("omen")) w.breakBlock(p, true, me); // what a black night took must come back
		else return false;
		w.playSound(null, p, net.minecraft.sound.SoundEvents.BLOCK_CANDLE_EXTINGUISH, SoundCategory.HOSTILE, 1.4f, .6f); w.spawnParticles(ParticleTypes.LARGE_SMOKE, p.getX() + .5, p.getY() + .6, p.getZ() + .5, 5, .1, .1, .1, .01);
		return true;
	}

	private void hold(LivingEntity t) { me.getNavigation().stop(); me.getMoveControl().moveTo(me.getX(), me.getY(), me.getZ(), 0); if (t != null) me.getLookControl().lookAt(t, 20, 30); }
	private void hop(Vec3d dir, double far, double up) { Vec3d d = dir.normalize(); me.setVelocity(d.x * far, up, d.z * far); me.velocityModified = true; }
	private void flee(LivingEntity t, double speed) { if (me.age % 8 != 0 && !me.getNavigation().isIdle()) return; Vec3d d = me.getPos().subtract(t.getPos()).multiply(1, 0, 1).normalize().rotateY((me.getRandom().nextFloat() - .5f) * 1.4f).multiply(7).add(me.getPos()); me.getNavigation().startMovingTo(d.x, d.y, d.z, speed); }
	private void circle(LivingEntity t, double r, double speed) {
		me.getLookControl().lookAt(t, 20, 30);
		if (me.age % 12 != 0 && !me.getNavigation().isIdle()) return;
		Vec3d d = me.getPos().subtract(t.getPos()).multiply(1, 0, 1); double a = Math.atan2(d.z, d.x) + ((me.getId() & 1) == 0 ? .7 : -.7);
		me.getNavigation().startMovingTo(t.getX() + Math.cos(a) * r, t.getY(), t.getZ() + Math.sin(a) * r, speed);
	}
	private Vec3d side(LivingEntity t, double k) { Vec3d d = t.getPos().subtract(me.getPos()).multiply(1, 0, 1).normalize(); return new Vec3d(-d.z * k, 0, d.x * k); }
	private boolean aimed(PlayerEntity p) { return p.getRotationVec(1).dotProduct(me.getPos().add(0, me.getHeight() * .5, 0).subtract(p.getEyePos()).normalize()) > .985; }
	private boolean facing(LivingEntity p) { return p.getRotationVec(1).dotProduct(me.getPos().subtract(p.getEyePos()).normalize()) > .2; }

	/** The hunt itself. Two bite, the others close the ring and take their turn; a turned back is an invitation. */
	static class Hunt extends Goal {
		private final PathAwareEntity me; private final double speed; private final SpiderMob spider;
		private int repath, cooldown, fails, idle, climbing, stuck;
		private double lastX, lastZ, from, before; private int tried;
		private boolean turn = true;
		Hunt(PathAwareEntity me, double speed) { this.me = me; this.speed = speed; spider = me instanceof SpiderMob s ? s : null; setControls(EnumSet.of(Control.MOVE, Control.LOOK)); }
		protected boolean busy() { return spider != null && spider.busy(); }
		private boolean boss() { return spider != null && spider.kind.boss; }
		private boolean kin(MobEntity e, LivingEntity t) { return e.getTarget() == t && (spider != null ? e instanceof SpiderMob s && !s.kind.boss && s.kind != Kind.PUSTULE : e.getType() == me.getType()); }
		private boolean fine(LivingEntity t) { return t != null && t.isAlive() && !(t instanceof PlayerEntity p && (p.isCreative() || p.isSpectator())); }
		@Override public boolean canStart() { return fine(me.getTarget()) && (spider == null || !spider.isDormant()); }
		@Override public boolean shouldContinue() { return canStart(); }
		@Override public boolean shouldRunEveryTick() { return true; }
		@Override public void start() { me.setAttacking(true); repath = 0; cooldown = 0; fails = idle = climbing = stuck = 0; }
		@Override public void stop() { me.setAttacking(false); me.getNavigation().stop(); }

		private boolean myTurn(LivingEntity t) {
			if (boss() || me.getWorld().isClient) return true;
			List<MobEntity> pack = me.getWorld().getEntitiesByClass(MobEntity.class, t.getBoundingBox().expand(12), e -> kin(e, t));
			if (pack.size() < 3) return true;
			pack.sort(Comparator.comparingInt(MobEntity::getId));
			int i = pack.indexOf(me), turn = (int) (me.getWorld().getTime() / 70);
			if (Math.floorMod(i - turn, pack.size()) < 2) return true;
			return t.getRotationVec(1).dotProduct(me.getPos().subtract(t.getPos()).normalize()) < -.25;
		}

		private void strike(LivingEntity t) {
			if (cooldown == 0 && turn && me.isInAttackRange(t) && me.getVisibilityCache().canSee(t)) { cooldown = 20; me.tryAttack((ServerWorld) me.getWorld(), t); }
		}

		/** Up a wall, straight at the prey. A ceiling or a long climb for nothing: let go and think again. */
		private void climb(LivingEntity t) {
			me.getNavigation().stop(); spider.grip();
			me.getMoveControl().moveTo(t.getX(), t.getY(), t.getZ(), speed);
			boolean roof = me.horizontalCollision && !me.getWorld().isSpaceEmpty(me, me.getBoundingBox().offset(0, .25, 0));
			if (roof) stuck++;
			if (stuck > 5 || ++climbing > 130) { spider.letGo(70); climbing = 0; stuck = 0; repath = 12; fails = Math.max(fails, 3); }
			else if (me.isOnGround() && climbing > 14 && !me.horizontalCollision) { climbing = 0; stuck = 0; repath = 0; if (me.distanceTo(t) < from - 1) fails = 0; }
		}

		@Override
		public void tick() {
			LivingEntity t = me.getTarget();
			if (t == null || busy()) return;
			me.getLookControl().lookAt(t, 30, 30);
			if (cooldown > 0) cooldown--;
			if (me.age % 8 == (me.getId() & 7)) turn = myTurn(t);
			strike(t);
			if (climbing > 0) { climb(t); return; }
			if (--repath > 0 || !me.isOnGround() && !me.isTouchingWater()) return;
			repath = 6 + me.getRandom().nextInt(6);
			double far = me.squaredDistanceTo(t);
			if (far > 900) repath += 10;
			if (!turn) {
				double a = me.getId() * 2.399 + me.getWorld().getTime() * .012, r = 4.2 + me.getWidth();
				if (me.getNavigation().startMovingTo(t.getX() + Math.cos(a) * r, t.getY(), t.getZ() + Math.sin(a) * r, speed * .85)) return;
			}
			double moved = Math.hypot(me.getX() - lastX, me.getZ() - lastZ); lastX = me.getX(); lastZ = me.getZ();
			idle = moved < .12 && !me.isInAttackRange(t) ? idle + 1 : 0;
			if (idle > 1) me.getNavigation().stop(); // the old way does not work, ask again
			Vec3d lead = far > 16 ? t.getPos().add(t.getVelocity().multiply(6, 0, 6)) : t.getPos(); // cut the corner of whoever runs
			Path p = me.getNavigation().findPathTo(lead.x, lead.y, lead.z, 0);
			if (p == null || !p.reachesTarget()) { Path q = me.getNavigation().findPathTo(t, 0); if (q != null) p = q; }
			boolean ok = p != null && p.reachesTarget();
			double mine = Math.sqrt(far), end = ok ? 0 : p == null || p.getEnd() == null ? mine : Math.sqrt(t.squaredDistanceTo(Vec3d.ofBottomCenter(p.getEnd().getBlockPos())));
			if (me instanceof Narrow n) { // would it get further with its legs folded?
				if (n.isTight()) { if (end < before - 1.5) { if (mine > before - 2) n.keepNarrow(); } else { n.relax(); tried = me.age + 120; } }
				else if (!ok && me.age > tried && !me.isInAttackRange(t) && n.narrow()) { before = end; repath = 2; return; }
			}
			if (ok && idle < 4) { fails = 0; me.getNavigation().startMovingAlong(p, speed); return; }
			if (p != null && idle < 4 && end < mine - 1.5) { me.getNavigation().startMovingAlong(p, speed); return; } // as far as the ground goes
			fails++; idle = 0;
			if (spider != null && spider.canClimb() && fails < 4 && far < 1600) { climbing = 1; stuck = 0; from = mine; return; }
			if (fails > 5) repath += 14;
			if (fails > 2 && me.getRandom().nextInt(3) == 0) { // round the house, maybe there is a window
				Vec3d d = net.minecraft.entity.ai.FuzzyTargeting.find(me, 10, 5);
				if (d != null) { me.getNavigation().startMovingTo(d.x, d.y, d.z, speed); repath = 26; if (fails > 8) fails = 0; return; }
			}
			if (p != null) me.getNavigation().startMovingAlong(p, speed);
		}
	}

	/** Knows the way through a whole house, not only as far as it can see. */
	static final class Paths extends net.minecraft.entity.ai.pathing.MobNavigation {
		Paths(MobEntity e, net.minecraft.world.World w) { super(e, w); }
		@Override protected Path findPathToAny(java.util.Set<BlockPos> where, int range, boolean head, int distance, float follow) { return super.findPathToAny(where, range, head, distance, Math.max(follow, 60)); }
	}

	/** Goes through the wall it cannot go around. Chests and their loot survive. */
	static void breach(ServerWorld w, LivingEntity who, float strength) {
		if (!w.getGameRules().getBoolean(GameRules.DO_MOB_GRIEFING)) return;
		net.minecraft.util.math.Box b = who.getBoundingBox().expand(.8, 0, .8); int left = 24;
		for (BlockPos p : BlockPos.iterate((int) Math.floor(b.minX), (int) Math.floor(who.getY() + .2), (int) Math.floor(b.minZ), (int) Math.floor(b.maxX), (int) Math.floor(b.maxY), (int) Math.floor(b.maxZ))) {
			BlockState s = w.getBlockState(p);
			if (s.isAir() || !s.getFluidState().isEmpty() || s.hasBlockEntity() || s.getCollisionShape(w, p).isEmpty()) continue;
			float hard = s.getHardness(w, p);
			if (hard < 0 || hard > strength || s.isIn(net.minecraft.registry.tag.BlockTags.WITHER_IMMUNE)) continue;
			w.breakBlock(p, false, who);
			if (--left == 0) break;
		}
	}

	/** Able to pull itself together and slip through a hole it would not fit into. */
	interface Narrow { boolean isTight(); /** False: it would not help. */ boolean narrow(); void keepNarrow(); void relax(); }
}
