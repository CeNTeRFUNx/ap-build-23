package dev.center.arachnophobia;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ItemStackParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/** Weapons that ask for a skill of their own: hold, time, count, switch, throw and call back. */
final class Engines {
	private Engines() { }

	private static final Map<UUID, Integer> SOULS = new HashMap<>(), BLOWS = new HashMap<>(), THROWS = new HashMap<>();
	private static final Map<UUID, Long> LAST = new HashMap<>();
	private static final java.util.Set<UUID> THRUST = new java.util.HashSet<>();
	/** Fangs that sit in a body: how many, and until when. */
	private static final Map<UUID, long[]> MARKS = new HashMap<>();
	private static final class Hook { LivingEntity in; Vec3d at; long until; }
	private static final Map<UUID, Hook> HOOKS = new HashMap<>();

	static void register() {
		ServerLifecycleEvents.SERVER_STOPPED.register(s -> { SOULS.clear(); BLOWS.clear(); THROWS.clear(); LAST.clear(); THRUST.clear(); MARKS.clear(); HOOKS.clear(); SHELLS.clear(); MINED.clear(); RIFTS.clear(); });
		ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register((w, killer, dead) -> {
			if (!(killer instanceof PlayerEntity p) || !holds(p, Arsenal.Power.SOULS)) return;
			int n = Math.min(8, SOULS.getOrDefault(p.getUuid(), 0) + 1); SOULS.put(p.getUuid(), n); tell(p, "souls", n);
			Vec3d from = dead.getBoundingBox().getCenter();
			Arsenal.later(t -> { if (t == 0) Fx.at(w, Fx.Kind.COMET, Fx.SOUL, from, p.getPos().add(0, 1.2, 0), .35, 12); return t < 1 && !p.isRemoved(); });
		});
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((e, source, amount) -> {
			if (!(e instanceof PlayerEntity p) || !p.isUsingItem() || !(p.getActiveItem().getItem() instanceof Arsenal.Relic r) || r.power() != Arsenal.Power.PARRY || !(p.getWorld() instanceof ServerWorld w) || source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY) || source.getAttacker() == null) return true;
			Vec3d d = source.getAttacker().getPos().subtract(p.getPos()).multiply(1, 0, 1).normalize(); if (d.dotProduct(Arsenal.flat(p)) < .25) return true;
			ItemStack blade = p.getActiveItem(); p.stopUsingItem(); p.getItemCooldownManager().set(blade, 8); // a good parry gives the hand back at once
			Vec3d c = p.getEyePos().add(Arsenal.flat(p).multiply(.9)); Fx.at(w, Fx.Kind.BURST, Fx.PRISM, c.add(0, -.2, 0), 1.9, 12); Fx.at(w, Fx.Kind.SHELL, Fx.PRISM, p.getPos().add(0, 1, 0), 1.6, 14);
			w.playSound(null, p.getBlockPos(), SoundEvents.ITEM_SHIELD_BLOCK, SoundCategory.PLAYERS, 1.2f, 1.6f); w.playSound(null, p.getBlockPos(), Arachnophobia.sound("pw_prism"), SoundCategory.PLAYERS, 1.3f, 1.4f);
			if (source.getAttacker() instanceof LivingEntity by) { Arsenal.line(w, c, by.getBoundingBox().getCenter(), ParticleTypes.GLOW, .25); by.timeUntilRegen = 0; by.damage(w, w.getDamageSources().indirectMagic(p, p), Math.min(30, amount * 1.5f + r.force())); Arsenal.give(by, StatusEffects.SLOWNESS, 50, 4, p); Arsenal.give(by, StatusEffects.WEAKNESS, 80, 1, p); }
			Arsenal.give(p, StatusEffects.STRENGTH, 50, 1, p);
			return false;
		});
	}

	private static boolean holds(PlayerEntity p, Arsenal.Power w) { return p.getMainHandStack().getItem() instanceof Arsenal.Relic r && r.power() == w; }
	private static void tell(PlayerEntity p, String what, Object... with) { p.sendMessage(Text.translatable("say." + Arachnophobia.ID + "." + what, with).formatted(Formatting.GOLD), true); }

	/** What a plain blow adds. */
	static void struck(Arsenal.Power power, ServerWorld w, LivingEntity t, LivingEntity by) {
		if (!(by instanceof PlayerEntity p)) return;
		switch (power) {
			case SOULS -> { int n = SOULS.getOrDefault(p.getUuid(), 0); if (n > 0) { Arsenal.extra(w, t, p, n * .9f); w.spawnParticles(ParticleTypes.SOUL, t.getX(), t.getBodyY(.6), t.getZ(), n, .3, .4, .3, .03); } }
			case STANCE -> {
				if (THRUST.contains(p.getUuid())) { Arsenal.extra(w, t, p, 5); w.spawnParticles(ParticleTypes.CRIT, t.getX(), t.getBodyY(.6), t.getZ(), 12, .1, .1, .1, .4); }
				else { Fx.at(w, Fx.Kind.WHIRL, Fx.VENOM, Fx.middle(t), 2.6, 8); for (LivingEntity e : Arsenal.around(w, p, t.getBoundingBox().getCenter(), 3)) if (e != t) { Arsenal.extra(w, e, p, 5); Arsenal.touch(Arsenal.Ore.VENOMITE, w, e, p); } }
			}
			case COMBO -> { // five in a row and the fifth lifts it off the ground
				long now = w.getTime(); int n = now - LAST.getOrDefault(p.getUuid(), 0L) > 34 ? 1 : BLOWS.getOrDefault(p.getUuid(), 0) + 1; LAST.put(p.getUuid(), now);
				Arsenal.extra(w, t, p, n); w.playSound(null, t.getBlockPos(), SoundEvents.ENTITY_PLAYER_ATTACK_STRONG, SoundCategory.PLAYERS, .8f, .8f + n * .14f);
				if (n >= 5) { n = 0; Vec3d c = t.getPos().add(0, .5, 0); Arsenal.sound(w, p, Arachnophobia.sound("slam"), 1, 1.5f); Fx.at(w, Fx.Kind.PILLAR, Fx.BLOOD, t.getPos(), .8, 16); Fx.at(w, Fx.Kind.RING, Fx.BLOOD, t.getPos(), 3, 12); for (LivingEntity e : Arsenal.around(w, p, c, 2.6)) { Arsenal.extra(w, e, p, 8); Arsenal.push(e, Arsenal.flat(p).multiply(.35), e.getWidth() > 3 ? .2 : .85); } tell(p, "uppercut"); }
				else tell(p, "combo", n);
				BLOWS.put(p.getUuid(), n);
			}
			default -> { }
		}
	}

	/** While the button is held. */
	static void hold(Arsenal.Power power, ServerWorld w, PlayerEntity p, int t, float force) {
		Vec3d look = p.getRotationVec(1), tip = p.getEyePos().add(look.multiply(1.6)).add(0, -.35, 0);
		if (power == Arsenal.Power.BALLISTA) {
			if (t == 12 || t == 26 || t == 42) { Arsenal.sound(w, p, SoundEvents.ITEM_CROSSBOW_LOADING_MIDDLE.value(), 1, .8f + t * .015f); w.spawnParticles(ParticleTypes.END_ROD, tip.x, tip.y, tip.z, t / 4, .1, .1, .1, .05); }
			if (t > 42 && t % 3 == 0) w.spawnParticles(ParticleTypes.ELECTRIC_SPARK, tip.x, tip.y, tip.z, 2, .1, .1, .1, .05);
		} else if (power == Arsenal.Power.REPEATER) { // stings, wilder the longer it goes
			if (t < 6 || t % 2 != 0) return;
			double wild = .012 + t * .0011; Vec3d way = look.add(w.random.nextGaussian() * wild, w.random.nextGaussian() * wild, w.random.nextGaussian() * wild).normalize(), end = ray(w, p, p.getEyePos(), way, 26);
			w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ENTITY_BEE_STING, SoundCategory.PLAYERS, .7f, 1.3f + t * .006f); LivingEntity e = first(w, p, p.getEyePos(), end); if (e != null) end = Fx.middle(e); Fx.at(w, Fx.Kind.COMET, Fx.VENOM, muzzle(p), end, .13, 4);
			if (e != null) { e.timeUntilRegen = 0; if (Arsenal.hurt(w, p, e, force * .30f)) Arsenal.touch(Arsenal.Ore.VENOMITE, w, e, p); }
		} else if (power == Arsenal.Power.DRAGON) { // breathes while there is something to breathe
			if (t < 8) { if (t == 1) Arsenal.sound(w, p, SoundEvents.ITEM_FIRECHARGE_USE, 1, .5f); return; }
			if (t % 3 == 0) Fx.at(w, Fx.Kind.CONE, Fx.CINDER, muzzle(p), look, 6.5, 9); w.spawnParticles(ParticleTypes.FLAME, tip.x + look.x * 2, tip.y + look.y * 2, tip.z + look.z * 2, 3, .4, .3, .4, .05); if (t % 6 == 0) w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ENTITY_BLAZE_SHOOT, SoundCategory.PLAYERS, .5f, .5f);
			if (t % 5 != 0) return;
			for (LivingEntity e : Arsenal.around(w, p, p.getEyePos().add(look.multiply(3.4)), 4)) { Vec3d d = Fx.middle(e).subtract(p.getEyePos()); if (d.length() > 7.5 || d.normalize().dotProduct(look) < .78 || !p.canSee(e)) continue; e.timeUntilRegen = 0; if (Arsenal.hurt(w, p, e, force * .42f)) { e.setOnFireFor(4); Arsenal.push(e, look.multiply(.06), 0); } }
		} else if (power == Arsenal.Power.SAW) {
			if (t % 4 == 1) w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.UI_STONECUTTER_TAKE_RESULT, SoundCategory.PLAYERS, .8f, .55f + t * .006f);
			if (t > 45) w.spawnParticles(ParticleTypes.SMOKE, tip.x, tip.y, tip.z, 3, .1, .1, .1, .02);
			if (t % 5 != 0) return;
			boolean hit = false;
			for (LivingEntity e : Arsenal.around(w, p, tip.add(look.multiply(.8)), 1.7)) { e.timeUntilRegen = 0; if (Arsenal.hurt(w, p, e, force * (.32f + t * .003f))) { hit = true; Arsenal.push(e, look.multiply(-.08), 0); Fx.at(w, Fx.Kind.SPLASH, Fx.BLOOD, Fx.middle(e), look.negate().add(0, .5, 0), .8, 12); Fx.at(w, Fx.Kind.CLAWS, Fx.CINDER, tip, look, .7, 5); } }
			if (hit) p.heal(.5f);
		}
	}
	static Vec3d muzzle(PlayerEntity p) { Vec3d look = p.getRotationVec(1), side = new Vec3d(-look.z, 0, look.x); return p.getEyePos().add(look.multiply(1.1)).add(side.lengthSquared() < 1e-4 ? Vec3d.ZERO : side.normalize().multiply(.28)).add(0, -.22, 0); }
	private static Vec3d ray(ServerWorld w, LivingEntity a, Vec3d from, Vec3d way, double far) { return w.raycast(new net.minecraft.world.RaycastContext(from, from.add(way.multiply(far)), net.minecraft.world.RaycastContext.ShapeType.COLLIDER, net.minecraft.world.RaycastContext.FluidHandling.NONE, a)).getPos(); }
	/** Everybody on a line, the nearest first. */
	private static List<LivingEntity> onLine(ServerWorld w, LivingEntity a, Vec3d from, Vec3d end) { List<LivingEntity> l = new ArrayList<>(w.getEntitiesByClass(LivingEntity.class, new net.minecraft.util.math.Box(from, end).expand(1.5), Arsenal.foe(a))); l.removeIf(e -> e.getBoundingBox().expand(.25).raycast(from, end).isEmpty() && !e.getBoundingBox().contains(from)); l.sort(java.util.Comparator.comparingDouble(e -> e.squaredDistanceTo(from))); return l; }
	private static LivingEntity first(ServerWorld w, LivingEntity a, Vec3d from, Vec3d end) { List<LivingEntity> l = onLine(w, a, from, end); return l.isEmpty() ? null : l.get(0); }
	/** Shells in the barrel, rifts and mines somebody has set. */
	private static final Map<UUID, Integer> SHELLS = new HashMap<>(), MINED = new HashMap<>();
	private static final Map<UUID, Hook> RIFTS = new HashMap<>();
	private static void blast(ServerWorld w, PlayerEntity a, Vec3d c, double r, float amount) {
		Fx.at(w, Fx.Kind.BURST, Fx.CINDER, c, r * 1.1, 14); Fx.at(w, Fx.Kind.RING, Fx.CINDER, c.add(0, -.2, 0), r, 12); Fx.at(w, Fx.Kind.SMOKE, 0x4A4048, c, r * .8, 34); w.playSound(null, c.x, c.y, c.z, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.PLAYERS, .9f, 1.2f);
		for (LivingEntity e : Arsenal.around(w, a, c, r)) { e.timeUntilRegen = 0; e.damage(w, w.getDamageSources().indirectMagic(a, a), amount); e.setOnFireFor(3); Vec3d d = e.getPos().subtract(c).multiply(1, 0, 1); if (d.lengthSquared() > .01) Arsenal.push(e, d.normalize().multiply(.4), .3); }
	}
	static void overheat(ServerWorld w, PlayerEntity p) { p.setOnFireFor(2); w.spawnParticles(ParticleTypes.LARGE_SMOKE, p.getX(), p.getEyeY() - .3, p.getZ(), 24, .4, .3, .4, .04); Arsenal.sound(w, p, SoundEvents.BLOCK_LAVA_EXTINGUISH, 1, .8f); tell(p, "overheat"); }

	/** The ballista lets go: three notches, the last one goes through everything and nails it. */
	static void loose(ServerWorld w, PlayerEntity p, int t, float force, Arsenal.Ore ore) {
		int notch = t >= 42 ? 3 : t >= 26 ? 2 : t >= 12 ? 1 : 0; if (notch == 0) return;
		Vec3d eye = p.getEyePos(), look = p.getRotationVec(1), end = Arsenal.aim(w, p, 24 + notch * 12), from = eye.add(look).add(0, -.25, 0);
		Arsenal.sound(w, p, SoundEvents.ITEM_CROSSBOW_SHOOT, 1.4f, 1.1f - notch * .15f); Fx.at(w, Fx.Kind.COMET, Fx.BONE, from, end, .28 + .1 * notch, 5); if (notch == 3) { Arsenal.line(w, from, end, ParticleTypes.END_ROD, 1); Fx.at(w, Fx.Kind.RING, Fx.MOON, p.getPos(), 2, 9); Arsenal.push(p, look.multiply(-.5), .12); }
		List<LivingEntity> way = new ArrayList<>(w.getEntitiesByClass(LivingEntity.class, new net.minecraft.util.math.Box(from, end).expand(1.5), Arsenal.foe(p))); way.removeIf(e -> e.getBoundingBox().expand(.3).raycast(eye, end).isEmpty()); way.sort(java.util.Comparator.comparingDouble(e -> e.squaredDistanceTo(p)));
		for (int i = 0; i < way.size() && i < (notch == 3 ? 99 : notch); i++) { LivingEntity e = way.get(i); e.timeUntilRegen = 0; if (Arsenal.hurt(w, p, e, force * (.7f + notch * .75f))) Arsenal.touch(ore, w, e, p); if (notch == 3) Arsenal.give(e, StatusEffects.SLOWNESS, 60, 6, p); Arsenal.push(e, look.multiply(.3 * notch), .1); }
	}

	static boolean cast(Arsenal.Power power, ServerWorld w, PlayerEntity a, float force, Arsenal.Ore ore, ItemStack stack) {
		Vec3d eye = a.getEyePos(), look = a.getRotationVec(1), dir = Arsenal.flat(a);
		switch (power) {
			case BLIZZARD -> { // three walls of ice one behind another
				Arsenal.sound(w, a, SoundEvents.BLOCK_GLASS_BREAK, 1.6f, .6f); Vec3d from = a.getPos().add(0, .1, 0);
				Arsenal.later(t -> { if (a.isRemoved() || t > 24) return false; if (t % 4 != 0) return true; Vec3d c = from.add(dir.multiply(2.4 + t * .55)); double y = Arsenal.ground(w, c.x, from.y, c.z); c = new Vec3d(c.x, y, c.z); Fx.at(w, Fx.Kind.SHARDS, Fx.ICE, c, 1.8, 16); w.spawnParticles(ParticleTypes.SNOWFLAKE, c.x, c.y + 1, c.z, 24, 1.4, .8, 1.4, .08); w.playSound(null, c.x, c.y, c.z, SoundEvents.BLOCK_GLASS_BREAK, SoundCategory.PLAYERS, .8f, 1.2f); for (LivingEntity e : Arsenal.around(w, a, c.add(0, .8, 0), 2.2)) { if (Arsenal.hurt(w, a, e, force * .9f)) Arsenal.touch(ore, w, e, a); Arsenal.push(e, dir.multiply(.25), .3); } return true; });
			}
			case BLAST -> { // it goes off in your hand and only they feel it
				Vec3d c = a.getPos().add(dir.multiply(1.6)).add(0, .8, 0); w.spawnParticles(ParticleTypes.EXPLOSION, c.x, c.y, c.z, 5, 1.4, .4, 1.4, 0); Fx.at(w, Fx.Kind.BURST, Fx.CINDER, c, 5, 16); Fx.at(w, Fx.Kind.RING, Fx.CINDER, a.getPos(), 5.5, 14); Arsenal.sound(w, a, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), 1.4f, 1);
				for (LivingEntity e : Arsenal.around(w, a, c, 5)) { Arsenal.hurt(w, a, e, force * 1.4f); e.setOnFireFor(4); Arsenal.push(e, e.getPos().subtract(a.getPos()).multiply(1, 0, 1).normalize().multiply(1.1), .5); } if (!a.isOnGround() || a.getPitch() > 50) { a.setVelocity(a.getVelocity().x, 1.15, a.getVelocity().z); a.velocityModified = true; a.fallDistance = 0; Arsenal.give(a, StatusEffects.SLOW_FALLING, 40, 0, a); }
			}
			case TIDE -> { // a wave that carries them off and leaves you whole
				Arsenal.sound(w, a, SoundEvents.ITEM_TRIDENT_RIPTIDE_2.value(), 1.4f, .8f); Vec3d from = a.getPos(); List<LivingEntity> hit = new ArrayList<>(); Vec3d side = new Vec3d(-dir.z, 0, dir.x);
				Arsenal.later(t -> { if (a.isRemoved() || t > 18) return false; Vec3d c = from.add(dir.multiply(1 + t * .8)).add(0, .6, 0); for (int i = -3; i <= 3; i++) { Vec3d q = c.add(side.multiply(i * .8)); w.spawnParticles(ParticleTypes.SPLASH, q.x, q.y, q.z, 5, .3, .5, .3, .1); w.spawnParticles(ParticleTypes.FALLING_WATER, q.x, q.y + 1, q.z, 2, .3, .2, .3, 0); } if (t % 5 == 0) Fx.at(w, Fx.Kind.SPLASH, 0x66C8E8, c, 2.4, 12); for (LivingEntity e : Arsenal.around(w, a, c, 2.8)) { Arsenal.push(e, dir.multiply(.22), .05); if (!hit.contains(e)) { hit.add(e); e.extinguish(); if (Arsenal.hurt(w, a, e, force * 1.2f)) { Arsenal.touch(ore, w, e, a); a.heal(1); } } } return true; });
			}
			case DOMINION -> { // each of them is judged alone
				List<LivingEntity> all = new ArrayList<>(Arsenal.around(w, a, a.getPos(), 14)); all.sort(java.util.Comparator.comparingDouble(e -> e.squaredDistanceTo(a))); if (all.isEmpty()) { Arsenal.sound(w, a, SoundEvents.BLOCK_FIRE_EXTINGUISH, .6f, .6f); return false; } Arsenal.sound(w, a, Arachnophobia.sound("pw_moon"), 1.4f, .6f); Fx.at(w, Fx.Kind.RUNE, Fx.GOLD, a.getPos().add(0, .06, 0), 4, 30);
				Arsenal.later(t -> { if (a.isRemoved() || t / 4 >= Math.min(8, all.size())) return false; if (t % 4 != 0) return true; LivingEntity e = all.get(t / 4); if (!e.isAlive()) return true; Vec3d q = e.getPos(); Fx.at(w, Fx.Kind.COMET, Fx.GOLD, q.add(0, 12, 0), q.add(0, e.getHeight() * .5, 0), .5, 5); Fx.at(w, Fx.Kind.RING, Fx.GOLD, q, 2.4, 10); w.playSound(null, q.x, q.y, q.z, Arachnophobia.sound("pw_slash"), SoundCategory.PLAYERS, 1.2f, .7f); e.timeUntilRegen = 0; if (Arsenal.hurt(w, a, e, force * 1.5f)) Arsenal.touch(ore, w, e, a); return true; });
			}
			case STAMPEDE -> { // the ground remembers eight tons
				Arsenal.sound(w, a, Arachnophobia.sound("slam"), 2, .7f); Vec3d from = a.getPos();
				Arsenal.later(t -> { if (a.isRemoved() || t > 24) return false; if (t % 6 != 0) return true; double r = 2.5 + t / 6 * 2.2; Vec3d c = from.add(dir.multiply(t / 6 * 2.4)); Fx.at(w, Fx.Kind.CRACK, Fx.BONE, c, 3, 60); Fx.at(w, Fx.Kind.RING, Fx.BONE, c, r, 12); w.playSound(null, c.x, c.y, c.z, Arachnophobia.sound("slam"), SoundCategory.PLAYERS, 1.2f, .8f + t * .02f); for (LivingEntity e : Arsenal.around(w, a, c, 3.6)) { e.timeUntilRegen = 0; if (Arsenal.hurt(w, a, e, force * .7f)) Arsenal.touch(ore, w, e, a); Arsenal.push(e, dir.multiply(.2), .45); } return true; });
			}
			case STANCE -> { boolean thrust = THRUST.add(a.getUuid()) || !THRUST.remove(a.getUuid()); tell(a, thrust ? "thrust" : "sweep"); Arsenal.sound(w, a, SoundEvents.ITEM_ARMOR_EQUIP_CHAIN.value(), 1, thrust ? 1.5f : .9f); if (thrust) Arsenal.push(a, dir.multiply(.9), .15); else { Arsenal.circle(w, a.getPos().add(0, 1, 0), 2.6, ParticleTypes.ITEM_SLIME, 30); for (LivingEntity e : Arsenal.around(w, a, a.getPos().add(0, 1, 0), 3)) { Arsenal.hurt(w, a, e, force * .7f); Arsenal.touch(ore, w, e, a); } } }
			case COMBO -> { // a rush with the shoulder; keeps the count going
				Arsenal.push(a, dir.multiply(1.15), .12); LAST.put(a.getUuid(), w.getTime()); List<LivingEntity> hit = new ArrayList<>(); Arsenal.sound(w, a, SoundEvents.ENTITY_PLAYER_ATTACK_KNOCKBACK, 1, .7f);
				Arsenal.later(t -> { if (a.isRemoved() || t > 7) return false; LAST.put(a.getUuid(), w.getTime()); w.spawnParticles(ParticleTypes.CLOUD, a.getX(), a.getY() + .2, a.getZ(), 2, .1, .05, .1, .01); for (LivingEntity e : Arsenal.around(w, a, a.getPos().add(0, .9, 0).add(dir.multiply(.7)), 1.2)) if (!hit.contains(e)) { hit.add(e); if (Arsenal.hurt(w, a, e, force)) struck(Arsenal.Power.COMBO, w, e, a); } return true; });
			}
			case SOULS -> {
				int n = SOULS.getOrDefault(a.getUuid(), 0); if (n == 0) { tell(a, "nosouls"); return false; }
				SOULS.remove(a.getUuid()); Arsenal.sound(w, a, SoundEvents.PARTICLE_SOUL_ESCAPE.value(), 2, .7f); List<LivingEntity> near = Arsenal.around(w, a, a.getPos().add(0, 1, 0), 16); near.sort(java.util.Comparator.comparingDouble(e -> e.squaredDistanceTo(a)));
				for (int i = 0; i < n; i++) { // each one looks for a body
					LivingEntity goal = near.isEmpty() ? null : near.get(i % near.size()); double q = i * Math.PI * 2 / n; Vec3d[] at = {eye.add(Math.sin(q) * .8, .3, Math.cos(q) * .8), new Vec3d(Math.sin(q) * .5, .35, Math.cos(q) * .5)};
					Arsenal.later(t -> {
						if (t > 60) return false;
						Vec3d want = goal != null && goal.isAlive() ? goal.getBoundingBox().getCenter().subtract(at[0]) : look; at[1] = at[1].multiply(.82).add(want.normalize().multiply(.17)); at[0] = at[0].add(at[1]);
						if (t % 3 == 0) Fx.at(w, Fx.Kind.COMET, Fx.SOUL, at[0].subtract(at[1]), at[0].add(at[1].multiply(2)), .26, 4);
						for (LivingEntity e : Arsenal.around(w, a, at[0], .8)) { Fx.at(w, Fx.Kind.BURST, Fx.SOUL, at[0], 1.3, 10); e.timeUntilRegen = 0; e.damage(w, w.getDamageSources().indirectMagic(a, a), 7); a.heal(1); return false; }
						return true;
					});
				}
			}
			case EGGS -> {
				Arsenal.sound(w, a, Arachnophobia.sound("web_shoot"), 1.3f, .7f); Vec3d[] at = {eye.add(look), look.multiply(1.15).add(0, .12, 0)}; ItemStack egg = new ItemStack(Content.WEB_BALL);
				Arsenal.later(t -> {
					Vec3d was = at[0]; at[0] = at[0].add(at[1]); at[1] = at[1].multiply(.99).add(0, -.055, 0); w.spawnParticles(new ItemStackParticleEffect(ParticleTypes.ITEM, egg), at[0].x, at[0].y, at[0].z, 5, .1, .1, .1, .01);
					BlockPos b = BlockPos.ofFloored(at[0]); boolean wall = !w.getBlockState(b).getCollisionShape(w, b).isEmpty(); if (!wall && t < 60 && Arsenal.around(w, a, at[0], .8).isEmpty()) return true;
					w.playSound(null, was.x, was.y, was.z, Arachnophobia.sound("egg_hatch"), SoundCategory.PLAYERS, 1.3f, 1.2f); Fx.at(w, Fx.Kind.WEB, Fx.WEB, was.add(0, .1, 0), 3.2, 40); Fx.at(w, Fx.Kind.SPLASH, Fx.WEB, was, 1.5, 16); w.spawnParticles(ParticleTypes.ITEM_COBWEB, was.x, was.y, was.z, 14, 1.2, .5, 1.2, .08);
					for (LivingEntity e : Arsenal.around(w, a, was, 3.2)) { Arsenal.hurt(w, a, e, force); Arsenal.give(e, StatusEffects.SLOWNESS, 100, 3, a); }
					for (int i = 0; i < 3; i++) { Critter c = Arachnophobia.CRITTERS.get(Critter.Species.DUST_SPIDER).create(w, SpawnReason.MOB_SUMMONED); if (c == null) continue; c.refreshPositionAndAngles(was.x + (i - 1) * .5, was.y + .1, was.z, i * 120, 0); c.tame(a); c.leaveAfter(20 * 18); w.spawnEntity(c); }
					return false;
				});
			}
			case HARPOON -> {
				Hook h = HOOKS.remove(a.getUuid());
				if (h == null || h.until < w.getTime()) {
					LivingEntity t = Arsenal.looked(w, a, 26); h = new Hook(); h.in = t; h.at = t != null ? t.getBoundingBox().getCenter() : Arsenal.aim(w, a, 26); h.until = w.getTime() + 160; HOOKS.put(a.getUuid(), h); Hook my = h;
					Arsenal.sound(w, a, SoundEvents.ITEM_TRIDENT_THROW.value(), 1, .8f); if (t != null) { Arsenal.hurt(w, a, t, force); Arsenal.touch(ore, w, t, a); } tell(a, "recall"); a.getItemCooldownManager().set(stack, 10);
					Arsenal.later(n -> { if (a.isRemoved() || HOOKS.get(a.getUuid()) != my || w.getTime() > my.until || my.in != null && !my.in.isAlive() && (my.in = null) == null && false) return false; Vec3d q = my.in != null ? my.in.getBoundingBox().getCenter() : my.at; my.at = q; if (n % 3 == 0) Arsenal.line(w, a.getPos().add(0, 1, 0), q, ParticleTypes.CRIT, .9); w.spawnParticles(ParticleTypes.ELECTRIC_SPARK, q.x, q.y, q.z, 2, .2, .2, .2, .05); return true; });
				} else { // home, and the storm along the chain
					a.getItemCooldownManager().set(stack, 80); Vec3d from = h.at; Arsenal.sound(w, a, SoundEvents.ENTITY_LIGHTNING_BOLT_IMPACT, 1, 1.4f); Vec3d last = from; List<LivingEntity> done = new ArrayList<>();
					for (int i = 0; i < 5; i++) { LivingEntity next = null; double best = 64; for (LivingEntity e : Arsenal.around(w, a, last, 8)) if (!done.contains(e) && e.getBoundingBox().getCenter().squaredDistanceTo(last) < best) { best = e.getBoundingBox().getCenter().squaredDistanceTo(last); next = e; } if (next == null) break; done.add(next); Vec3d to = next.getBoundingBox().getCenter(); Arsenal.line(w, last, to, ParticleTypes.ELECTRIC_SPARK, .15); Arsenal.line(w, last, to, ParticleTypes.END_ROD, .8); Arsenal.extra(w, next, a, force * (1.1f - i * .15f)); last = to; }
					if (h.in != null && h.in.isAlive()) { Vec3d d = a.getPos().subtract(h.in.getPos()); Arsenal.push(h.in, d.multiply(h.in.getWidth() > 3 ? .03 : .16), .3); } else if (from.squaredDistanceTo(a.getPos()) > 9 && a.isSneaking()) { Vec3d d = from.subtract(a.getPos()); a.setVelocity(d.multiply(.15).add(0, .35, 0)); a.velocityModified = true; a.fallDistance = 0; }
				}
			}
			case WHIP -> { // lashes; where there is nobody to lash it catches the stone and carries you
				LivingEntity t = Arsenal.looked(w, a, 10); Vec3d end = t != null ? t.getBoundingBox().getCenter() : Arsenal.aim(w, a, 18); boolean stone = t == null && end.distanceTo(eye) < 17.5; Vec3d side = new Vec3d(-look.z, 0, look.x).normalize();
				Vec3d bend = eye.lerp(end, .5).add(side.multiply(1.6)); Fx.at(w, Fx.Kind.THREAD, Fx.BONE, eye.add(0, -.4, 0), bend, .12, 7); Fx.at(w, Fx.Kind.THREAD, Fx.BONE, bend, end, .09, 7); Fx.at(w, Fx.Kind.BURST, Fx.BONE, end, 1.1, 8);
				w.playSound(null, end.x, end.y, end.z, SoundEvents.ENTITY_FIREWORK_ROCKET_BLAST, SoundCategory.PLAYERS, 1, 1.7f);
				if (t != null) { for (LivingEntity e : Arsenal.around(w, a, end, 1.6)) { Arsenal.hurt(w, a, e, force * (e == t ? 1.3f : .6f)); Arsenal.touch(ore, w, e, a); } if (a.isSneaking()) Arsenal.push(t, a.getPos().subtract(t.getPos()).multiply(t.getWidth() > 3 ? .03 : .19), .25); }
				else if (stone) { Vec3d d = end.subtract(a.getPos()); a.setVelocity(d.normalize().multiply(Math.min(1.9, .55 + d.length() * .1)).add(0, .32, 0)); a.velocityModified = true; a.fallDistance = 0; Arsenal.later(n -> { a.fallDistance = 0; return n < 26 && !a.isRemoved(); }); }
				else return false;
			}
			case TURRET -> {
				Vec3d at = Arsenal.spot(w, a, 9); double y = Arsenal.ground(w, at.x, at.y, at.z); Vec3d c = new Vec3d(at.x, y + .5, at.z); ItemEntity head = new ItemEntity(w, c.x, c.y, c.z, new ItemStack(stack.getItem()), 0, 0, 0); head.setNoGravity(true); head.setPickupDelayInfinite(); head.setInvulnerable(true); w.spawnEntity(head); Arsenal.sound(w, a, Arachnophobia.sound("thread"), 1.2f, .8f);
				Arsenal.later(t -> {
					if (t > 300 || a.isRemoved() || head.isRemoved()) { head.discard(); w.spawnParticles(ParticleTypes.ITEM_COBWEB, c.x, c.y, c.z, 20, .3, .3, .3, .05); return false; }
					if (t == 0) Fx.at(w, Fx.Kind.RUNE, Fx.WEB, c.add(0, -.5, 0), 1.6, 300);
					if (t % 16 != 8) return true;
					LivingEntity e = Arsenal.around(w, a, c, 14).stream().filter(q -> q instanceof net.minecraft.entity.mob.Monster || q instanceof Critter k && k.species.hostile || q == a.getAttacking() || q == a.getAttacker()).min(java.util.Comparator.comparingDouble(q -> q.squaredDistanceTo(c))).orElse(null); if (e == null) return true;
					Vec3d to = e.getBoundingBox().getCenter(); Arsenal.line(w, c.add(0, .4, 0), to, ParticleTypes.WHITE_ASH, .25); w.playSound(null, c.x, c.y, c.z, Arachnophobia.sound("web_shoot"), SoundCategory.PLAYERS, .7f, 1.5f); Arsenal.extra(w, e, a, 5); Arsenal.give(e, StatusEffects.SLOWNESS, 40, 2, a);
					return true;
				});
			}
			case KNIVES -> {
				int n = THROWS.merge(a.getUuid(), 1, Integer::sum); if (n >= 3) THROWS.remove(a.getUuid()); a.getItemCooldownManager().set(stack, n >= 3 ? 34 : 5);
				Arsenal.sound(w, a, SoundEvents.ENTITY_SNOWBALL_THROW, .8f, 1.6f + n * .1f); LivingEntity t = Arsenal.looked(w, a, 20); Vec3d end = t != null ? t.getBoundingBox().getCenter() : Arsenal.aim(w, a, 20); Arsenal.line(w, eye.add(look).add(0, -.25, 0), end, ParticleTypes.CRIT, .7);
				if (t != null) { t.timeUntilRegen = 0; if (Arsenal.hurt(w, a, t, force * .75f)) Arsenal.touch(ore, w, t, a); mark(w, a, t); }
			}
			case MUSKET -> { // one bullet, one word. From a crouch it strikes twice as hard
				boolean aimed = a.isSneaking(); Vec3d end = Arsenal.aim(w, a, 64); int k = 0;
				Arsenal.sound(w, a, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), .7f, 1.7f); Arsenal.sound(w, a, SoundEvents.ITEM_CROSSBOW_SHOOT, 1, .6f); Fx.at(w, Fx.Kind.BEAM, Fx.MOON, muzzle(a), end, aimed ? .16 : .09, 8); Fx.at(w, Fx.Kind.BURST, Fx.MOON, muzzle(a), .9, 7); Fx.at(w, Fx.Kind.SMOKE, 0xB8BCC8, muzzle(a).add(look.multiply(.6)), .7, 26); Fx.at(w, Fx.Kind.CRACK, Fx.MOON, end, .5, 30);
				for (LivingEntity e : onLine(w, a, eye, end)) { if (++k > (aimed ? 4 : 2)) break; e.timeUntilRegen = 0; boolean head = e.getBoundingBox().withMinY(e.getEyeY() - .25).expand(.12).raycast(eye, end).isPresent(); if (Arsenal.hurt(w, a, e, force * (aimed ? 2.6f : 1.8f) * (head ? 1.5f : 1))) Arsenal.touch(ore, w, e, a); if (head) { tell(a, "headshot"); Fx.at(w, Fx.Kind.BURST, Fx.GOLD, e.getEyePos(), 1.2, 9); } Arsenal.push(e, look.multiply(.5), .1); }
				Arsenal.push(a, dir.multiply(aimed ? -.12 : -.35), aimed ? 0 : .08); a.getItemCooldownManager().set(stack, aimed ? 74 : 56);
			}
			case SHOTGUN -> { // two barrels, then the shells fly out. In the air it throws you back
				int n = SHELLS.merge(a.getUuid(), 1, Integer::sum); if (n >= 2) SHELLS.remove(a.getUuid()); a.getItemCooldownManager().set(stack, n >= 2 ? 62 : 9); float got = 0;
				Arsenal.sound(w, a, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), .8f, 1.45f + n * .1f); Fx.at(w, Fx.Kind.CONE, Fx.BLOOD, muzzle(a), look, 3.6, 7); Fx.at(w, Fx.Kind.SMOKE, 0xB0A0A0, muzzle(a).add(look), .8, 22);
				for (int i = 0; i < 9; i++) { Vec3d way = look.add(w.random.nextGaussian() * .075, w.random.nextGaussian() * .06, w.random.nextGaussian() * .075).normalize(), end = ray(w, a, eye, way, 15); LivingEntity e = first(w, a, eye, end); if (e != null) { end = Fx.middle(e); e.timeUntilRegen = 0; float hit = force * .36f * (float) MathHelperClamp(1.35 - e.distanceTo(a) * .07); if (Arsenal.hurt(w, a, e, hit)) got += hit; Arsenal.push(e, look.multiply(.09), .02); } if (i % 2 == 0) Fx.at(w, Fx.Kind.THREAD, Fx.BONE, muzzle(a), end, .03, 4); }
				if (got > 0) a.heal(Math.min(4, got * .12f)); Arsenal.push(a, look.multiply(a.isOnGround() ? -.3 : -.85), a.isOnGround() ? .05 : Math.max(0, -look.y * .75)); if (!a.isOnGround() && look.y < -.3) a.fallDistance = 0;
				if (n >= 2) { ItemStack shell = new ItemStack(net.minecraft.item.Items.BONE); w.spawnParticles(new ItemStackParticleEffect(ParticleTypes.ITEM, shell), a.getX(), a.getEyeY() - .3, a.getZ(), 8, .2, .1, .2, .12); Arsenal.later(t -> { if (t == 40) Arsenal.sound(w, a, SoundEvents.ITEM_CROSSBOW_LOADING_END.value(), 1, .8f); return t < 41; }); }
			}
			case RICOCHET -> { // the ray leaves every wall at the angle it came, three times
				Vec3d from = eye, way = look, start = muzzle(a); float amount = force * 1.25f; List<LivingEntity> done = new ArrayList<>(); Arsenal.sound(w, a, Arachnophobia.sound("pw_prism"), 1.2f, 1.5f);
				for (int i = 0; i < 4; i++) {
					var hit = w.raycast(new net.minecraft.world.RaycastContext(from, from.add(way.multiply(34)), net.minecraft.world.RaycastContext.ShapeType.COLLIDER, net.minecraft.world.RaycastContext.FluidHandling.NONE, a)); Vec3d end = hit.getPos();
					Fx.at(w, Fx.Kind.BEAM, new int[] {Fx.PRISM, 0xB8F0A0, 0xF0C0F0, Fx.GOLD}[i], start, end, .10 + i * .03, 12 + i * 2);
					for (LivingEntity e : onLine(w, a, from, end)) { if (i == 0 && done.contains(e)) continue; done.add(e); e.timeUntilRegen = 0; if (Arsenal.hurt(w, a, e, amount)) Arsenal.touch(ore, w, e, a); Fx.at(w, Fx.Kind.BURST, Fx.PRISM, Fx.middle(e), 1, 9); }
					if (hit.getType() == net.minecraft.util.hit.HitResult.Type.MISS) break; Vec3d side = Vec3d.of(hit.getSide().getVector()); Fx.at(w, Fx.Kind.BURST, Fx.PRISM, end, .7, 9); w.playSound(null, end.x, end.y, end.z, SoundEvents.BLOCK_AMETHYST_BLOCK_HIT, SoundCategory.PLAYERS, 1.2f, 1.2f + i * .2f);
					way = way.subtract(side.multiply(2 * way.dotProduct(side))); from = end.add(side.multiply(.02)); start = from; amount *= 1.25f; // every turn makes it angrier
				}
			}
			case BOMBER -> { // coal that jumps, then three smaller ones
				Arsenal.sound(w, a, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), .6f, .8f); Fx.at(w, Fx.Kind.BURST, Fx.CINDER, muzzle(a), 1, 8); Arsenal.push(a, dir.multiply(-.3), .04); hop(w, a, eye.add(look), look.multiply(.95).add(0, .16, 0), 46, force, true);
			}
			case RIFT -> { // first shot opens it, the second takes you there; one who carries it changes places with you
				Hook h = RIFTS.remove(a.getUuid());
				if (h == null || h.until < w.getTime()) {
					Hook my = new Hook(); my.in = Arsenal.looked(w, a, 40); my.at = my.in != null ? Fx.middle(my.in) : Arsenal.aim(w, a, 40).subtract(look.multiply(.6)); my.until = w.getTime() + 120; RIFTS.put(a.getUuid(), my); a.getItemCooldownManager().set(stack, 8);
					Arsenal.sound(w, a, SoundEvents.ENTITY_ENDER_EYE_LAUNCH, 1, .6f); Fx.at(w, Fx.Kind.COMET, Fx.VOID, muzzle(a), my.at, .3, 5); if (my.in != null) { my.in.timeUntilRegen = 0; Arsenal.hurt(w, a, my.in, force); Arsenal.touch(ore, w, my.in, a); } tell(a, "rift");
					Arsenal.later(t -> { if (a.isRemoved() || RIFTS.get(a.getUuid()) != my || w.getTime() > my.until) return false; if (my.in != null && my.in.isAlive()) my.at = Fx.middle(my.in); if (t % 10 == 0) Fx.at(w, Fx.Kind.VORTEX, Fx.VOID, my.at, .8, 12); return true; });
				} else {
					a.getItemCooldownManager().set(stack, 60); Vec3d here = a.getPos(), there = h.in != null && h.in.isAlive() ? h.in.getPos() : new Vec3d(h.at.x, Arsenal.ground(w, h.at.x, h.at.y, h.at.z), h.at.z);
					if (h.in == null && !w.isSpaceEmpty(a, a.getBoundingBox().offset(there.subtract(here)))) there = h.at.add(0, -.9, 0); if (!w.isSpaceEmpty(a, a.getBoundingBox().offset(there.subtract(here)).contract(.05))) { tell(a, "norift"); return false; }
					Fx.at(w, Fx.Kind.BURST, Fx.VOID, here.add(0, 1, 0), 2, 14); Fx.at(w, Fx.Kind.BURST, Fx.VOID, there.add(0, 1, 0), 2.6, 14); Fx.at(w, Fx.Kind.THREAD, Fx.VOID, here.add(0, 1, 0), there.add(0, 1, 0), .1, 12); Arsenal.sound(w, a, SoundEvents.ENTITY_ENDERMAN_TELEPORT, 1, .7f);
					if (h.in != null && h.in.isAlive() && h.in.getWidth() < 2.2) h.in.requestTeleport(here.x, here.y, here.z); a.requestTeleport(there.x, there.y, there.z); a.fallDistance = 0; Vec3d c = there.add(0, 1, 0); for (LivingEntity e : Arsenal.around(w, a, c, 3)) Arsenal.extra(w, e, a, force * 1.2f); for (LivingEntity e : Arsenal.around(w, a, here.add(0, 1, 0), 2.5)) { Arsenal.extra(w, e, a, force * .8f); Arsenal.give(e, StatusEffects.SLOWNESS, 40, 3, a); }
				}
			}
			case NET -> { // on a foe: a net. On stone: a bridge of silk that holds for ten seconds
				LivingEntity t = Arsenal.looked(w, a, 24); Arsenal.sound(w, a, Arachnophobia.sound("web_shoot"), 1.4f, .6f); Vec3d end = t != null ? Fx.middle(t) : Arsenal.aim(w, a, 24); Fx.at(w, Fx.Kind.THREAD, Fx.WEB, muzzle(a), end, .16, 12);
				if (t != null) { Fx.at(w, Fx.Kind.WEB, Fx.WEB, t.getPos().add(0, .1, 0), 3, 90); Fx.at(w, Fx.Kind.SPLASH, Fx.WEB, end, 1.8, 16); for (LivingEntity e : Arsenal.around(w, a, end, 3)) { Arsenal.hurt(w, a, e, force * .8f); Arsenal.give(e, StatusEffects.SLOWNESS, 90, 6, a); Arsenal.give(e, StatusEffects.WEAKNESS, 90, 1, a); } }
				else {
					List<BlockPos> made = new ArrayList<>(); Vec3d foot = a.getPos().add(0, -.5, 0), to = end.add(look.multiply(-.3)).add(0, a.isSneaking() ? 0 : foot.y - end.y, 0); double l = to.subtract(foot).multiply(1, a.isSneaking() ? 1 : 0, 1).length(); if (l < 2) return false;
					for (double q = .8; q < Math.min(l, 20); q += .5) { BlockPos b = BlockPos.ofFloored(foot.lerp(to, q / l)); for (BlockPos p : new BlockPos[] {b, b.offset(net.minecraft.util.math.Direction.fromHorizontalDegrees(a.getYaw()).rotateYClockwise())}) if (w.isAir(p) && !made.contains(p) && a.canModifyAt(w, p)) { made.add(p); } }
					Arsenal.later(n -> { int k = n * 2; for (int i = k; i < Math.min(k + 2, made.size()); i++) if (w.isAir(made.get(i))) w.setBlockState(made.get(i), Content.SILK_BLOCK.getDefaultState()); else made.set(i, BlockPos.ORIGIN.down(9999)); if (n < 200) return true; for (BlockPos p : made) if (p.getY() > -9000 && w.getBlockState(p).isOf(Content.SILK_BLOCK)) w.breakBlock(p, false); return false; });
				}
			}
			case ORBIT -> { // the blade comes apart and flies around you; at the end it goes for whoever is near
				Arsenal.sound(w, a, SoundEvents.BLOCK_AMETHYST_CLUSTER_BREAK, 1.4f, .8f);
				Arsenal.later(t -> {
					if (a.isRemoved() || !a.isAlive()) return false; Vec3d c = a.getPos().add(0, 1, 0);
					if (t < 100) {
						if (t % 4 == 0) for (int i = 0; i < 5; i++) { double q = t * .24 + i * 1.2566, z = q + .8; Vec3d p1 = c.add(Math.cos(q) * 2.4, Math.sin(q * 1.5) * .3, Math.sin(q) * 2.4), p2 = c.add(Math.cos(z) * 2.4, Math.sin(z * 1.5) * .3, Math.sin(z) * 2.4); Fx.at(w, Fx.Kind.COMET, Fx.MOON, p1, p2, .24, 5); }
						if (t % 8 == 0) for (LivingEntity e : Arsenal.around(w, a, c, 2.7)) { e.timeUntilRegen = 0; if (Arsenal.hurt(w, a, e, force * .5f)) Arsenal.push(e, e.getPos().subtract(a.getPos()).multiply(1, 0, 1).normalize().multiply(.3), .1); } return true;
					}
					List<LivingEntity> l = Arsenal.around(w, a, c, 14); l.sort(java.util.Comparator.comparingDouble(e -> e.squaredDistanceTo(a))); for (int i = 0; i < 5; i++) { double q = i * 1.2566; Vec3d p1 = c.add(Math.cos(q) * 2.4, 0, Math.sin(q) * 2.4); LivingEntity e = l.isEmpty() ? null : l.get(i % l.size()); Fx.at(w, Fx.Kind.COMET, Fx.MOON, p1, e == null ? p1.add(Math.cos(q) * 8, 1, Math.sin(q) * 8) : Fx.middle(e), .3, 6); if (e != null) Arsenal.extra(w, e, a, force * .7f); }
					Arsenal.sound(w, a, SoundEvents.ITEM_TRIDENT_THROW.value(), 1, 1.4f); return false;
				});
			}
			case LEGION -> { // four workers out of the ground; they serve for half a minute
				Arsenal.sound(w, a, Arachnophobia.sound("slam"), 1, 1.4f); Vec3d o = a.getPos(); Fx.at(w, Fx.Kind.RUNE, Fx.AMBER, o, 4, 40); Fx.at(w, Fx.Kind.RING, Fx.AMBER, o, 5, 14);
				List<SpiderMob> born = new ArrayList<>();
				for (int i = 0; i < 4; i++) {
					double q = i * Math.PI / 2 + .5; Vec3d at = new Vec3d(o.x + Math.cos(q) * 2.6, 0, o.z + Math.sin(q) * 2.6); double y = Arsenal.ground(w, at.x, o.y, at.z); SpiderMob m = Arachnophobia.TYPES.get(i % 2 == 0 ? Kind.FIREANT : Kind.WORKER).create(w, SpawnReason.TRIGGERED); if (m == null) continue;
					m.refreshPositionAndAngles(at.x, y, at.z, a.getYaw(), 0); m.serve(a, 640); w.spawnEntity(m); born.add(m); Fx.at(w, Fx.Kind.SHARDS, Fx.AMBER, m.getPos(), 1.2, 14);
				}
				Arsenal.later(t -> { if (t % 20 == 5) for (SpiderMob m : born) if (m.isAlive() && (m.getTarget() == null || !m.getTarget().isAlive())) Arsenal.around(w, a, m.getPos(), 14).stream().filter(e -> e instanceof net.minecraft.entity.mob.Monster || e instanceof Critter c && c.species.hostile).min(java.util.Comparator.comparingDouble(e -> e.squaredDistanceTo(m))).ifPresent(m::setTarget); if (t < 640 && !a.isRemoved()) return true; for (SpiderMob m : born) if (m.isAlive()) { w.spawnParticles(ParticleTypes.POOF, m.getX(), m.getBodyY(.5), m.getZ(), 8, .3, .2, .3, .02); m.discard(); } return false; });
			}
			case CLAMP -> { // bites and does not let go for two seconds
				LivingEntity e = Arsenal.looked(w, a, 5.5); if (e == null) return false;
				e.timeUntilRegen = 0; if (Arsenal.hurt(w, a, e, force * 1.2f)) Arsenal.touch(ore, w, e, a); Fx.at(w, Fx.Kind.CLAWS, Fx.AMBER, Fx.middle(e), look, e.getWidth() + 1.4, 12); Arsenal.sound(w, a, SoundEvents.ENTITY_EVOKER_FANGS_ATTACK, 1.2f, .7f);
				boolean big = e.getMaxHealth() > 160; Arsenal.later(t -> { if (t > (big ? 16 : 40) || !e.isAlive() || a.isRemoved()) return false; if (!big) { Vec3d to = a.getPos().add(Arsenal.flat(a).multiply(1.4 + e.getWidth() * .6)); e.setVelocity(to.subtract(e.getPos()).multiply(.35)); e.velocityModified = true; } if (t % 10 == 9) { Arsenal.extra(w, e, a, force * .3f); Fx.at(w, Fx.Kind.SPLASH, Fx.BLOOD, Fx.middle(e), look, .8, 10); } return true; });
				Arsenal.give(e, StatusEffects.SLOWNESS, big ? 30 : 46, 6, a);
			}
			case IAI -> { // a step through everybody; the cuts open only when the blade is back in its sheath
				Vec3d from = a.getPos(), to = Arsenal.step(w, a, dir, 10); List<LivingEntity> cut = new ArrayList<>(w.getEntitiesByClass(LivingEntity.class, new net.minecraft.util.math.Box(from, to).expand(1.6, 2, 1.6), Arsenal.foe(a)));
				a.requestTeleport(to.x, to.y, to.z); a.fallDistance = 0; Arsenal.sound(w, a, Arachnophobia.sound("pw_slash"), 1.3f, 1.6f); Fx.at(w, Fx.Kind.COMET, Fx.JADE, from.add(0, 1, 0), to.add(0, 1, 0), .3, 7); Arsenal.give(a, StatusEffects.RESISTANCE, 14, 3, a);
				Arsenal.later(t -> { if (t < 12) return true; if (!cut.isEmpty()) Arsenal.sound(w, a, SoundEvents.ITEM_ARMOR_EQUIP_IRON.value(), 1.2f, 1.7f); for (LivingEntity e : cut) if (e.isAlive()) { e.timeUntilRegen = 0; if (Arsenal.hurt(w, a, e, force * 1.9f)) Arsenal.touch(ore, w, e, a); Vec3d c = Fx.middle(e); Fx.at(w, Fx.Kind.SLASH, Fx.JADE, c, dir.rotateY(.6f), 1.4 + e.getWidth(), 10); Fx.at(w, Fx.Kind.SLASH, 0xFFFFFF, c, dir.rotateY(-.7f), 1.2 + e.getWidth(), 8); } return false; });
			}
			case PETALS -> { // two fans fly round you in a widening spiral and come back
				Arsenal.sound(w, a, Arachnophobia.sound("pw_slash"), 1, 1.8f); Map<LivingEntity, Integer> last = new HashMap<>();
				Arsenal.later(t -> { if (t > 40 || a.isRemoved()) return false; double r = 1.4 + 4.2 * Math.sin(t / 40.0 * Math.PI);
					for (int k = 0; k < 2; k++) { double q = t * .42 + k * Math.PI; Vec3d c = a.getPos().add(Math.cos(q) * r, 1, Math.sin(q) * r); if (t % 2 == 0) Fx.at(w, Fx.Kind.SLASH, k == 0 ? Fx.JADE : Fx.PETAL, c, new Vec3d(-Math.sin(q), 0, Math.cos(q)), 1.1, 6); w.spawnParticles(ParticleTypes.CHERRY_LEAVES, c.x, c.y, c.z, 1, .2, .2, .2, .01); for (LivingEntity e : Arsenal.around(w, a, c, 1.5)) if (t - last.getOrDefault(e, -99) > 9) { last.put(e, t); e.timeUntilRegen = 0; if (Arsenal.hurt(w, a, e, force * .6f)) Arsenal.touch(ore, w, e, a); } }
					return true; });
			}
			case CHAIN -> { // hooks for everybody in front, all of them come to you
				List<LivingEntity> all = Arsenal.around(w, a, a.getEyePos().add(look.multiply(6)), 7); all.removeIf(e -> Fx.middle(e).subtract(a.getEyePos()).normalize().dotProduct(look) < .6 || !a.canSee(e)); if (all.isEmpty()) return false;
				Arsenal.sound(w, a, SoundEvents.BLOCK_CHAIN_BREAK, 1.4f, .6f); for (LivingEntity e : all.subList(0, Math.min(6, all.size()))) { Fx.at(w, Fx.Kind.THREAD, Fx.SCARLET, muzzle(a), Fx.middle(e), .12, 10); e.timeUntilRegen = 0; if (Arsenal.hurt(w, a, e, force * .7f)) Arsenal.touch(ore, w, e, a); Vec3d d = a.getPos().subtract(e.getPos()); Arsenal.push(e, d.multiply(e.getMaxHealth() > 160 ? .04 : .2), .28); Arsenal.give(e, StatusEffects.SLOWNESS, 40, 3, a); }
			}
			case BURROW -> { // under the floor and up again below somebody's feet
				LivingEntity aimed = Arsenal.looked(w, a, 22); Vec3d goal = aimed != null ? aimed.getPos() : Arsenal.step(w, a, dir, 12), from = a.getPos();
				Arsenal.sound(w, a, SoundEvents.ENTITY_WARDEN_DIG, 1, 1.5f); Fx.at(w, Fx.Kind.CRACK, Fx.SCARLET, from, 2, 40); Arsenal.give(a, StatusEffects.INVISIBILITY, 24, 0, a); Arsenal.give(a, StatusEffects.RESISTANCE, 24, 4, a); Arsenal.give(a, StatusEffects.SLOWNESS, 20, 6, a);
				Arsenal.later(t -> { if (a.isRemoved() || !a.isAlive()) return false; Vec3d end = aimed != null && aimed.isAlive() ? aimed.getPos() : goal; if (t < 18) { Vec3d c = from.lerp(end, t / 18.0); double y = Arsenal.ground(w, c.x, c.y, c.z); w.spawnParticles(new net.minecraft.particle.BlockStateParticleEffect(ParticleTypes.BLOCK, w.getBlockState(BlockPos.ofFloored(c.x, y - .6, c.z))), c.x, y, c.z, 14, .4, .1, .4, .1); return true; }
					Vec3d out = w.isSpaceEmpty(a, a.getDimensions(a.getPose()).getBoxAt(end)) ? end : from; a.requestTeleport(out.x, out.y, out.z); a.removeStatusEffect(StatusEffects.INVISIBILITY); a.removeStatusEffect(StatusEffects.SLOWNESS); a.fallDistance = 0; Arsenal.push(a, Vec3d.ZERO, .55); Fx.at(w, Fx.Kind.SHARDS, Fx.SCARLET, out, 3, 16); Fx.at(w, Fx.Kind.PILLAR, Fx.SCARLET, out, 1, 14); Arsenal.sound(w, a, Arachnophobia.sound("slam"), 1.2f, 1.2f);
					for (LivingEntity e : Arsenal.around(w, a, out.add(0, .8, 0), 3.4)) { e.timeUntilRegen = 0; if (Arsenal.hurt(w, a, e, force * 1.5f)) Arsenal.touch(ore, w, e, a); Arsenal.push(e, Vec3d.ZERO, .75); } return false; });
			}
			case GAZE -> { // whoever stands in the look turns to stone; a blow on stone hurts more
				Arsenal.sound(w, a, SoundEvents.ENTITY_ELDER_GUARDIAN_CURSE, .7f, 1.4f); Fx.at(w, Fx.Kind.CONE, Fx.SAND, eye.add(look), look, 11, 18); int n = 0;
				for (LivingEntity e : Arsenal.around(w, a, eye.add(look.multiply(6)), 8)) { Vec3d d = Fx.middle(e).subtract(eye); if (d.length() > 13 || d.normalize().dotProduct(look) < .72 || !a.canSee(e)) continue; n++; boolean big = e.getMaxHealth() > 160; int hold = big ? 30 : 80; Arsenal.give(e, StatusEffects.SLOWNESS, hold, big ? 3 : 9, a); Arsenal.give(e, StatusEffects.WEAKNESS, hold, 3, a); Arsenal.give(e, StatusEffects.JUMP_BOOST, hold, 128, a);
					Arsenal.later(t -> { if (t % 5 == 0) w.spawnParticles(new net.minecraft.particle.BlockStateParticleEffect(ParticleTypes.BLOCK, net.minecraft.block.Blocks.STONE.getDefaultState()), e.getX(), e.getBodyY(.5), e.getZ(), 6, e.getWidth() * .4, e.getHeight() * .3, e.getWidth() * .4, 0); if (t < hold && e.isAlive()) return true; if (e.isAlive()) { Arsenal.extra(w, e, a, force); Fx.at(w, Fx.Kind.SHARDS, Fx.SAND, e.getPos(), 1.4 + e.getWidth(), 14); w.playSound(null, e.getBlockPos(), SoundEvents.BLOCK_STONE_BREAK, SoundCategory.PLAYERS, 1.4f, .7f); } return false; }); }
				if (n == 0) return true;
			}
			case RAIN -> { // fangs from above, for three seconds
				Vec3d at = Arsenal.spot(w, a, 40); Fx.at(w, Fx.Kind.RUNE, Fx.SAND, at, 4.5, 66); Arsenal.sound(w, a, SoundEvents.ITEM_CROSSBOW_SHOOT, 1.2f, .6f); Fx.at(w, Fx.Kind.COMET, Fx.SAND, muzzle(a), a.getEyePos().add(look.x * 4, 14, look.z * 4), .3, 8);
				Arsenal.later(t -> { if (t < 10) return true; if (t > 66) return false; for (int k = 0; k < 2; k++) { double q = w.random.nextDouble() * 6.28, r = Math.sqrt(w.random.nextDouble()) * 4.5; Vec3d c = new Vec3d(at.x + Math.cos(q) * r, 0, at.z + Math.sin(q) * r); c = new Vec3d(c.x, Arsenal.ground(w, c.x, at.y, c.z), c.z); Fx.at(w, Fx.Kind.COMET, k == 0 ? Fx.SAND : Fx.VENOM, c.add(-1, 9, .6), c, .18, 5); if (t % 4 == 0) w.playSound(null, c.x, c.y, c.z, SoundEvents.ENTITY_ARROW_HIT, SoundCategory.PLAYERS, .5f, 1.4f);
					for (LivingEntity e : Arsenal.around(w, a, c.add(0, .6, 0), 1.3)) { e.timeUntilRegen = 0; if (Arsenal.hurt(w, a, e, force * .45f)) { Arsenal.touch(ore, w, e, a); Arsenal.give(e, StatusEffects.POISON, 80, 0, a); } } } return true; });
			}
			case GUST -> { // a beat of the great wing: they fly away, or you fly up
				boolean up = !a.isOnGround() || look.y < -.6; Arsenal.sound(w, a, SoundEvents.ENTITY_BREEZE_WIND_BURST.value(), 1.2f, .8f); Fx.at(w, Fx.Kind.CONE, Fx.PETAL, a.getEyePos(), look, 7, 14); w.spawnParticles(ParticleTypes.END_ROD, a.getX() + look.x * 2, a.getEyeY() + look.y * 2, a.getZ() + look.z * 2, 26, .8, .6, .8, .09);
				if (up) { Arsenal.push(a, look.multiply(-.5), 1.05); Arsenal.give(a, StatusEffects.SLOW_FALLING, 70, 0, a); a.fallDistance = 0; }
				for (LivingEntity e : Arsenal.around(w, a, a.getEyePos().add(look.multiply(3.5)), 5)) { Vec3d d = Fx.middle(e).subtract(a.getEyePos()); if (d.normalize().dotProduct(look) < .4) continue; e.timeUntilRegen = 0; if (Arsenal.hurt(w, a, e, force * .8f)) Arsenal.touch(ore, w, e, a); Arsenal.push(e, look.multiply(e.getMaxHealth() > 160 ? .4 : 1.7), .5); }
			}
			case SWARM -> { // nine moths made of light, each finds its own flame
				Arsenal.sound(w, a, Arachnophobia.sound("pw_moon"), 1.2f, 1.5f); Vec3d[] at = new Vec3d[9], v = new Vec3d[9]; for (int i = 0; i < 9; i++) { at[i] = a.getPos().add(0, 1.6, 0); double q = i * .7; v[i] = new Vec3d(Math.cos(q) * .35, .3, Math.sin(q) * .35); }
				Arsenal.later(t -> { if (t > 90 || a.isRemoved()) return false; boolean any = false; List<LivingEntity> foes = Arsenal.around(w, a, a.getPos(), 18);
					for (int i = 0; i < 9; i++) { if (at[i] == null) continue; any = true; Vec3d c = at[i]; LivingEntity e = foes.isEmpty() ? null : foes.stream().min(java.util.Comparator.comparingDouble(x -> Fx.middle(x).squaredDistanceTo(c))).get(); Vec3d want = (t > 14 && e != null ? Fx.middle(e) : a.getPos().add(Math.cos(t * .15 + i * .7) * 2.4, 2 + Math.sin(t * .3 + i) * .4, Math.sin(t * .15 + i * .7) * 2.4)).subtract(c); v[i] = v[i].multiply(.8).add(want.normalize().multiply(.14)); Vec3d to = c.add(v[i]);
						if (t % 2 == i % 2) Fx.at(w, Fx.Kind.COMET, i % 3 == 0 ? Fx.MOON : Fx.PETAL, c, to.add(v[i]), .16, 5); at[i] = to; if (t > 14 && e != null && e.getBoundingBox().expand(.5).contains(to)) { at[i] = null; e.timeUntilRegen = 0; if (Arsenal.hurt(w, a, e, force * .75f)) Arsenal.touch(ore, w, e, a); Fx.at(w, Fx.Kind.BURST, Fx.PETAL, to, .9, 9); } }
					return any; });
			}
			case MINES -> { // a page torn out and laid on the floor. Four at a time; crouch to read them all aloud
				if (MINED.getOrDefault(a.getUuid(), 0) >= 4) { tell(a, "nomines"); return false; } Vec3d at = Arsenal.spot(w, a, 12); double y = Arsenal.ground(w, at.x, at.y, at.z); Vec3d c = new Vec3d(at.x, y + .06, at.z); MINED.merge(a.getUuid(), 1, Integer::sum); a.getItemCooldownManager().set(stack, 14); Arsenal.sound(w, a, SoundEvents.ITEM_BOOK_PAGE_TURN, 1.4f, .8f);
				Arsenal.later(t -> {
					if (t % 40 == 0) Fx.at(w, Fx.Kind.RUNE, Fx.WEB, c, 1.5, 44); boolean read = t > 6 && a.isSneaking() && a.isUsingItem() || t > 6 && a.isSneaking() && a.handSwinging && a.getMainHandStack() == stack;
					if (t < 600 && !a.isRemoved() && !read && (t < 12 || Arsenal.around(w, a, c.add(0, .8, 0), 1.3).isEmpty())) return true;
					MINED.merge(a.getUuid(), -1, Integer::sum); if (t >= 600 || a.isRemoved()) return false; Fx.at(w, Fx.Kind.PILLAR, Fx.WEB, c, 1.1, 18); Fx.at(w, Fx.Kind.WEB, Fx.WEB, c, 3, 60); w.playSound(null, c.x, c.y, c.z, Arachnophobia.sound("nova"), SoundCategory.PLAYERS, 1, 1.4f);
					for (LivingEntity e : Arsenal.around(w, a, c.add(0, .8, 0), 3)) { Arsenal.extra(w, e, a, force * 1.8f); Arsenal.give(e, StatusEffects.SLOWNESS, 70, 4, a); Arsenal.push(e, Vec3d.ZERO, .45); } return false;
				});
			}
			default -> { return false; }
		}
		return true;
	}

	private static double MathHelperClamp(double v) { return Math.max(.35, Math.min(1.25, v)); }
	/** A burning coal: falls, jumps, goes off; the big one leaves three small. */
	private static void hop(ServerWorld w, PlayerEntity a, Vec3d from, Vec3d speed, int fuse, float force, boolean big) {
		Vec3d[] at = {from, speed};
		Arsenal.later(t -> {
			Vec3d next = at[0].add(at[1]); var hit = w.raycast(new net.minecraft.world.RaycastContext(at[0], next, net.minecraft.world.RaycastContext.ShapeType.COLLIDER, net.minecraft.world.RaycastContext.FluidHandling.NONE, a));
			if (hit.getType() != net.minecraft.util.hit.HitResult.Type.MISS) { Vec3d side = Vec3d.of(hit.getSide().getVector()); next = hit.getPos().add(side.multiply(.12)); at[1] = at[1].subtract(side.multiply(1.6 * at[1].dotProduct(side))).multiply(.72); w.playSound(null, next.x, next.y, next.z, SoundEvents.BLOCK_BASALT_HIT, SoundCategory.PLAYERS, .8f, .7f); }
			if (t % 2 == 0) Fx.at(w, Fx.Kind.COMET, Fx.CINDER, at[0], next, big ? .34 : .22, 6); at[0] = next; at[1] = at[1].multiply(.985).add(0, -.06, 0); w.spawnParticles(ParticleTypes.SMOKE, next.x, next.y, next.z, 1, .02, .02, .02, 0);
			if (t < fuse && Arsenal.around(w, a, next, big ? .7 : .6).isEmpty()) return true;
			blast(w, a, next.add(0, .2, 0), big ? 3.2 : 2, force * (big ? 1.5f : .8f)); if (big) for (int i = 0; i < 3; i++) { double q = i * 2.094 + w.random.nextDouble(); hop(w, a, next.add(0, .3, 0), new Vec3d(Math.cos(q) * .26, .42, Math.sin(q) * .26), 22 + i * 5, force, false); }
			return false;
		});
	}

	/** Five fangs in one body and the venom in them boils. */
	private static void mark(ServerWorld w, PlayerEntity a, LivingEntity t) {
		if (MARKS.size() > 64) MARKS.values().removeIf(m -> m[1] < w.getTime());
		long[] m = MARKS.computeIfAbsent(t.getUuid(), k -> new long[2]); m[0] = m[1] < w.getTime() ? 1 : m[0] + 1; m[1] = w.getTime() + 140; tell(a, "marks", m[0]);
		if (m[0] < 5) return;
		MARKS.remove(t.getUuid()); Vec3d c = t.getBoundingBox().getCenter(); Fx.at(w, Fx.Kind.BURST, Fx.VENOM, c, 3, 14); Fx.at(w, Fx.Kind.SPLASH, Fx.VENOM, c, 2, 20); Fx.at(w, Fx.Kind.RING, Fx.VENOM, t.getPos(), 3.4, 12); Arsenal.sound(w, a, Arachnophobia.sound("pw_venom"), 1.4f, .8f);
		for (LivingEntity e : Arsenal.around(w, a, c, 3)) { Arsenal.extra(w, e, a, e == t ? 18 : 8); Arsenal.give(e, StatusEffects.POISON, 120, 2, a); }
	}
}
