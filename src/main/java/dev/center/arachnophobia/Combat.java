package dev.center.arachnophobia;

import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;

/** Where a blow lands matters: legs come off, a blow to the head hurts more, and enough of them in a row knock anybody off his feet. */
public final class Combat {
	private Combat() { }

	/** Somebody with legs that can be cut off. A bit a leg: pair * 2 + (1 on the left side of the animal, 0 on the right). */
	public interface Limbed {
		int lost(); void lose(int mask);
		/** Degrees from straight ahead, one a pair. */
		float[] pairs();
		int arms();
		/** Ticks until one grows back, 0: never. */
		int regrows();
		float[] wounds();
	}

	public enum Spot { BODY, HEAD, LEG }
	/** leg: the bit, or -1. */
	public record Aim(Spot spot, int leg) { }

	private record Meant(int entity, Aim aim, long at) { }
	private static final Map<PlayerEntity, Meant> MEANT = new WeakHashMap<>();
	/** The player's own game knows exactly which part is under the crosshair. */
	/** A bar is for those who fight, not for everybody the boss could be drawn for. It lingers a few seconds after the last blow. */
	static void bar(net.minecraft.entity.boss.ServerBossBar bar, net.minecraft.entity.mob.MobEntity boss, boolean always) {
		if (boss.age % 10 != 0 || !(boss.getWorld() instanceof ServerWorld w)) return;
		boolean fight = always || boss.getTarget() instanceof PlayerEntity || boss.getAttacker() instanceof PlayerEntity; double near = 32 + boss.getWidth();
		for (net.minecraft.server.network.ServerPlayerEntity p : w.getPlayers()) { boolean on = bar.getPlayers().contains(p); if (p.distanceTo(boss) < (on ? near + 8 : near) && (fight || on && boss.age % 100 != 0)) bar.addPlayer(p); else bar.removePlayer(p); }
	}
	static void aimed(net.minecraft.server.network.ServerPlayerEntity p, Net.Aimed a) {
		Entity e = p.getServerWorld().getEntityById(a.entity()); if (!(e instanceof MobEntity m) || !(e instanceof Limbed l) || !m.isAlive() || p.isSpectator() || !p.isAlive()) return;
		Spot s = Spot.values()[Math.floorMod(a.spot(), Spot.values().length)]; int leg = a.limb();
		if (s == Spot.LEG && (leg < 0 || l.pairs() == null || leg >= l.pairs().length * 2 || leg < l.arms() * 2 || (l.lost() >> leg & 1) != 0)) { s = Spot.BODY; leg = -1; }
		MEANT.put(p, new Meant(a.entity(), new Aim(s, s == Spot.LEG ? leg : -1), p.getServerWorld().getTime()));
		double far = p.getEntityInteractionRange() + 3 + e.getWidth() * 2.4; // the leg of a giant, or the tail of a long one, is far from the box around its middle
		if (!p.canInteractWithEntityIn(e.getBoundingBox(), 3) && e.getBoundingBox().squaredMagnitude(p.getEyePos()) < far * far && p.canSee(e)) p.attack(e);
	}

	/** A low, wide blow takes the legs. */
	static void trip(PlayerEntity p, LivingEntity e) {
		if (!(e instanceof Limbed l) || l.pairs() == null || e.getRandom().nextInt(3) == 0) return; int n = l.pairs().length - l.arms(); if (n <= 0) return;
		for (int i = 0; i < 6; i++) { int leg = (l.arms() + e.getRandom().nextInt(n)) * 2 + e.getRandom().nextInt(2); if ((l.lost() >> leg & 1) == 0) { MEANT.put(p, new Meant(e.getId(), new Aim(Spot.LEG, leg), e.getWorld().getTime())); return; } }
	}

	public static Aim aim(MobEntity e, DamageSource source, Limbed limbs) {
		Entity by = source.getSource();
		if (by instanceof PlayerEntity p) { Meant m = MEANT.get(p); if (m != null && m.entity == e.getId() && Math.abs(e.getWorld().getTime() - m.at) <= 3) return m.aim.leg >= 0 && limbs != null && (limbs.lost() >> m.aim.leg & 1) != 0 ? new Aim(Spot.BODY, -1) : m.aim; }
		if (by == null) return new Aim(Spot.BODY, -1);
		Vec3d from = by instanceof LivingEntity ? by.getEyePos() : by.getPos().subtract(by.getVelocity()), way = by instanceof LivingEntity ? by.getRotationVec(1) : by.getVelocity();
		if (way.lengthSquared() < 1e-6) return new Aim(Spot.BODY, -1);
		way = way.normalize();
		Vec3d mid = e.getPos().add(0, e.getHeight() * .62, 0), near = from.add(way.multiply(Math.max(0, mid.subtract(from).dotProduct(way)))), off = near.subtract(mid);
		double w = e.getWidth(), yaw = Math.toRadians(e.bodyYaw), fx = -Math.sin(yaw), fz = Math.cos(yaw);
		Vec3d in = near.subtract(way.multiply(w * .35)).subtract(e.getPos()); // the side that was hit, not the far one
		double ahead = in.x * fx + in.z * fz, left = in.x * fz - in.z * fx, turn = Math.toDegrees(Math.atan2(Math.abs(left), ahead));
		if (limbs != null && limbs.pairs() != null && (Math.hypot(off.x, off.z) > w * .24 || off.y < -e.getHeight() * .27)) {
			float[] p = limbs.pairs(); int best = -1; double d = 999;
			for (int i = limbs.arms(); i < p.length; i++) { int bit = i * 2 + (left > 0 ? 1 : 0); if ((limbs.lost() >> bit & 1) != 0) continue; double q = Math.abs(p[i] - turn); if (q < d) { d = q; best = bit; } }
			if (best >= 0) return new Aim(Spot.LEG, best);
		}
		return new Aim(turn < 48 && off.y > -e.getHeight() * .25 ? Spot.HEAD : Spot.BODY, -1);
	}

	private static final class Poise { float taken; long since, until, next; }
	private static final Map<LivingEntity, Poise> POISE = new WeakHashMap<>();
	public static boolean stunned(LivingEntity e) { Poise p = POISE.get(e); return p != null && p.until > e.getWorld().getTime(); }

	/** What is left of the blow for the body. */
	public static float strike(MobEntity e, ServerWorld w, DamageSource source, float amount, Limbed limbs, boolean boss) {
		if (amount <= 0 || !e.isAlive() || !(source.getAttacker() instanceof LivingEntity by) || source.getSource() == null || e.timeUntilRegen > 10) return amount;
		if (boss) amount *= Lords.shield(e);
		Aim a = aim(e, source, limbs);
		if (a.spot == Spot.LEG) {
			float[] hurt = limbs.wounds(); ItemStack with = by.getMainHandStack();
			hurt[a.leg] += amount * (with.getItem() instanceof AxeItem ? 1.7f : 1);
			if (hurt[a.leg] >= Math.max(3, e.getMaxHealth() * (boss ? .055f : .17f))) sever(e, w, limbs, a.leg, boss);
			amount *= .78f;
		} else if (a.spot == Spot.HEAD) { amount *= 1.2f; if (by instanceof PlayerEntity) w.spawnParticles(ParticleTypes.CRIT, e.getX(), e.getBodyY(.7), e.getZ(), 5, e.getWidth() * .3, .2, e.getWidth() * .3, .2); }
		Poise p = POISE.computeIfAbsent(e, k -> new Poise()); long now = w.getTime();
		if (p.until > now) amount *= 1.35f;
		else if (by instanceof PlayerEntity && now > p.next) {
			if (now - p.since > 70) p.taken = 0;
			p.since = now; p.taken += amount;
			if (p.taken > e.getMaxHealth() * (boss ? .16f : .42f) && e.getHealth() > amount) {
				p.taken = 0; p.until = now + (boss ? 34 : 28); p.next = p.until + (boss ? 260 : 90); e.getNavigation().stop(); e.setVelocity(e.getVelocity().multiply(.2));
				Fx.at(w, Fx.Kind.WHIRL, Fx.GOLD, e.getPos().add(0, e.getHeight() + .2, 0), Math.max(.5, e.getWidth() * .5), 26); w.playSound(null, e.getBlockPos(), SoundEvents.ITEM_SHIELD_BREAK, SoundCategory.HOSTILE, 1, .7f);
			}
		}
		return amount;
	}

	public static void sever(MobEntity e, ServerWorld w, Limbed l, int leg, boolean boss) {
		if (l.pairs() == null || (l.lost() >> leg & 1) != 0) return;
		int all = (l.pairs().length - l.arms()) * 2, gone = Integer.bitCount(l.lost());
		if (all - gone <= 2) return; // it has to stand on something
		l.lose(l.lost() | 1 << leg); l.wounds()[leg] = 0;
		double yaw = Math.toRadians(e.bodyYaw), t = Math.toRadians(l.pairs()[leg / 2]) * ((leg & 1) == 1 ? 1 : -1), sx = -Math.sin(yaw) * Math.cos(t) + Math.cos(yaw) * Math.sin(t), sz = Math.cos(yaw) * Math.cos(t) + Math.sin(yaw) * Math.sin(t);
		Vec3d at = e.getPos().add(sx * e.getWidth() * .5, e.getHeight() * .5, sz * e.getWidth() * .5);
		w.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, net.minecraft.block.Blocks.REDSTONE_BLOCK.getDefaultState()), at.x, at.y, at.z, boss ? 40 : 18, .15, .15, .15, .1);
		Fx.at(w, Fx.Kind.SPLASH, Fx.BLOOD, at, new Vec3d(sx, .5, sz), .5 + e.getWidth() * .3, 14);
		w.playSound(null, at.x, at.y, at.z, Arachnophobia.sound("splat"), SoundCategory.HOSTILE, 1, .7f); w.playSound(null, at.x, at.y, at.z, SoundEvents.ENTITY_TURTLE_EGG_CRACK, SoundCategory.HOSTILE, 1.4f, .5f);
		if (w.random.nextInt(3) == 0) e.dropStack(w, new ItemStack(Content.CHITIN), .3f);
		limp(e, l);
	}

	/** Fewer legs, slower steps and weaker blows. */
	public static void limp(MobEntity e, Limbed l) {
		int all = Math.max(2, (l.pairs().length - l.arms()) * 2); double k = Integer.bitCount(l.lost()) / (double) all;
		put(e, EntityAttributes.MOVEMENT_SPEED, -.75 * k); put(e, EntityAttributes.ATTACK_DAMAGE, -.45 * k); put(e, EntityAttributes.JUMP_STRENGTH, -.7 * k);
	}
	private static void put(MobEntity e, RegistryEntry<EntityAttribute> what, double by) {
		EntityAttributeInstance a = e.getAttributeInstance(what); if (a == null) return;
		a.removeModifier(Arachnophobia.id("limp")); if (by != 0) a.addTemporaryModifier(new EntityAttributeModifier(Arachnophobia.id("limp"), by, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
	}

	/** Once a tick: legs of those who know how grow back, one after another. */
	public static void heal(MobEntity e, ServerWorld w, Limbed l) {
		if (l.regrows() <= 0 || l.lost() == 0 || e.age % l.regrows() != 0) return;
		int bit = Integer.numberOfTrailingZeros(l.lost());
		l.lose(l.lost() & ~(1 << bit)); limp(e, l);
		w.playSound(null, e.getBlockPos(), Arachnophobia.sound("egg_hatch"), SoundCategory.HOSTILE, 1, .8f); w.spawnParticles(ParticleTypes.ITEM_SLIME, e.getX(), e.getBodyY(.4), e.getZ(), 10, e.getWidth() * .4, .2, e.getWidth() * .4, 0);
	}
}
