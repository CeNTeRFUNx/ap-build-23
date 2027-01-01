package dev.center.arachnophobia;

import java.util.EnumSet;
import java.util.UUID;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/** A beast that has an owner: follows, waits, fights whoever the owner fights. */
public interface Tamed {
	UUID owner();
	void stay(boolean stay);
	boolean stays();

	static PlayerEntity master(PathAwareEntity e) { UUID id = ((Tamed) e).owner(); return id == null ? null : e.getWorld().getPlayerByUuid(id); }

	/** Whoever is allowed to be bitten on the owner's behalf. */
	static boolean prey(PathAwareEntity e, LivingEntity t) {
		PlayerEntity m = master(e);
		return m != null && t != null && t != e && t != m && t.isAlive() && Arsenal.foe(m).test(t) && !(t instanceof Tamed o && m.getUuid().equals(o.owner())) && !(t instanceof net.minecraft.entity.mob.CreeperEntity);
	}

	/** Left far behind, it is suddenly there: beside the owner, on firm ground, and whatever it was chasing is forgotten. */
	static boolean catchUp(PathAwareEntity me) {
		PlayerEntity m = master(me); if (m == null || m.isSpectator() || ((Tamed) me).stays() || me.hasPassengers() || me.hasVehicle() || me.isLeashed() || me.squaredDistanceTo(m) < 24 * 24) return false; var w = me.getWorld();
		for (int i = 0; i < 40; i++) {
			BlockPos b = m.getBlockPos().add(me.getRandom().nextInt(9) - 4, me.getRandom().nextInt(5) - 2, me.getRandom().nextInt(9) - 4); Vec3d p = Vec3d.ofBottomCenter(b); boolean wet = me instanceof Critter c && c.species.sea(), air = me instanceof Critter q && q.species.flies;
			if (b.getSquaredDistance(m.getPos()) < 3 || !(air || wet ? !wet || w.getFluidState(b).isIn(net.minecraft.registry.tag.FluidTags.WATER) : w.getBlockState(b.down()).isSideSolidFullSquare(w, b.down(), net.minecraft.util.math.Direction.UP)) || !w.isSpaceEmpty(me, me.getDimensions(me.getPose()).getBoxAt(p))) continue;
			me.refreshPositionAndAngles(p.x, p.y, p.z, me.getYaw(), 0); me.getNavigation().stop(); me.setTarget(null); me.fallDistance = 0; return true;
		}
		return false;
	}

	final class Follow extends Goal {
		private final PathAwareEntity me; private final double speed; private int wait;
		Follow(PathAwareEntity me, double speed) { this.me = me; this.speed = speed; setControls(EnumSet.of(Control.MOVE, Control.LOOK)); }
		@Override public boolean canStart() { PlayerEntity m = master(me); return m != null && !m.isSpectator() && !((Tamed) me).stays() && !me.hasPassengers() && me.getTarget() == null && me.squaredDistanceTo(m) > 64; }
		@Override public boolean shouldContinue() { PlayerEntity m = master(me); return m != null && !((Tamed) me).stays() && !me.hasPassengers() && me.getTarget() == null && me.squaredDistanceTo(m) > 12; }
		@Override public void stop() { me.getNavigation().stop(); }
		@Override
		public void tick() {
			PlayerEntity m = master(me); if (m == null) return;
			me.getLookControl().lookAt(m, 10, 40);
			if (--wait > 0) return; wait = 10;
			me.getNavigation().startMovingTo(m, speed);
		}
	}

	/** Sits where it was told to. */
	final class Wait extends Goal {
		private final PathAwareEntity me;
		Wait(PathAwareEntity me) { this.me = me; setControls(EnumSet.of(Control.MOVE, Control.JUMP)); }
		@Override public boolean canStart() { return ((Tamed) me).stays() && !me.hasPassengers(); }
		@Override public void start() { me.getNavigation().stop(); }
	}

	/** The enemy of my owner. */
	final class Guard extends Goal {
		private final PathAwareEntity me; private LivingEntity next;
		Guard(PathAwareEntity me) { this.me = me; setControls(EnumSet.of(Control.TARGET)); }
		@Override
		public boolean canStart() {
			PlayerEntity m = master(me);
			if (m == null || ((Tamed) me).stays()) return false;
			LivingEntity by = m.getAttacker(), at = m.getAttacking();
			next = prey(me, by) && m.age - m.getLastAttackedTime() < 200 ? by : prey(me, at) && m.age - m.getLastAttackTime() < 200 ? at : null;
			return next != null && next != me.getTarget() && next.squaredDistanceTo(me) < 700;
		}
		@Override public void start() { me.setTarget(next); }
		@Override public boolean shouldContinue() { return prey(me, me.getTarget()) && me.squaredDistanceTo(me.getTarget()) < 900; }
		@Override public void stop() { me.setTarget(null); }
	}

	/** A ridden beast runs down whatever stands before it. */
	static void trample(ServerWorld w, PathAwareEntity me, double moved, float damage) {
		if (moved < .22 || !(me.getControllingPassenger() instanceof PlayerEntity rider)) return;
		for (LivingEntity e : w.getEntitiesByClass(LivingEntity.class, me.getBoundingBox().expand(.6), e -> e != me && Arsenal.foe(rider).test(e))) if (e.damage(w, w.getDamageSources().mobAttack(me), damage)) { Vec3d d = e.getPos().subtract(me.getPos()).multiply(1, 0, 1).normalize(); e.addVelocity(d.x * .8, .4, d.z * .8); e.velocityModified = true; }
	}
}
