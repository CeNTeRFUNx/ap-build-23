package dev.center.arachnophobia;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

/** What a full suit does for its wearer. */
final class Suits {
	private Suits() { }

	static void register() {
		ServerTickEvents.END_WORLD_TICK.register(world -> {
			if (world.getTime() % 5 != 0) return;
			boolean slow = world.getTime() % 40 == 0;
			for (ServerPlayerEntity p : world.getPlayers()) {
				if (Content.suited(p, Content.SILK_SET)) { if (p.fallDistance > 2.5f) give(p, StatusEffects.SLOW_FALLING, 15, 0); if (slow) Fear.add(p, .012f); }
				if (Content.suited(p, Content.BONE_SET) && p.getHealth() < p.getMaxHealth() * .5f) { give(p, StatusEffects.STRENGTH, 40, 0); give(p, StatusEffects.SPEED, 40, 0); }
				if (slow && Content.suited(p, Content.EMBER_SET)) give(p, StatusEffects.FIRE_RESISTANCE, 100, 0);
				String own = worn(p);
				if (own != null) tick(world, p, own, slow);
				if (slow && Content.suited(p, Content.CRYSTAL_SET)) give(p, StatusEffects.NIGHT_VISION, 300, 0);
			}
		});
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
			if (!(entity instanceof ServerPlayerEntity p) || !(p.getWorld() instanceof ServerWorld w)) return true;
			String own = worn(p);
			if ("powder".equals(own) && source.isIn(net.minecraft.registry.tag.DamageTypeTags.IS_EXPLOSION)) return false;
			if ("ender".equals(own) && source.getAttacker() != null && p.getRandom().nextInt(4) == 0) { for (int i = 0; i < 12; i++) { double a = p.getRandom().nextDouble() * 6.28, r = 3 + p.getRandom().nextDouble() * 4; if (p.teleport(p.getX() + Math.cos(a) * r, p.getY(), p.getZ() + Math.sin(a) * r, true)) { w.playSound(null, p.getBlockPos(), Arachnophobia.sound("void_blink"), net.minecraft.sound.SoundCategory.PLAYERS, 1, 1.2f); return false; } } }
			if ("prism".equals(own) && source.getAttacker() != null && p.getRandom().nextInt(5) == 0) { w.spawnParticles(ParticleTypes.GLOW, p.getX(), p.getBodyY(.5), p.getZ(), 24, .5, .8, .5, .2); w.playSound(null, p.getBlockPos(), net.minecraft.sound.SoundEvents.BLOCK_AMETHYST_BLOCK_RESONATE, net.minecraft.sound.SoundCategory.PLAYERS, 1, 1.4f); return false; }
			if ("gargoyle".equals(own) && source.isIn(net.minecraft.registry.tag.DamageTypeTags.IS_FALL)) { // comes down like the stone it is
				w.playSound(null, p.getBlockPos(), Arachnophobia.sound("slam"), net.minecraft.sound.SoundCategory.PLAYERS, 1.2f, 1.1f); w.spawnParticles(ParticleTypes.EXPLOSION, p.getX(), p.getY() + .2, p.getZ(), 3, 1, .1, 1, 0);
				for (LivingEntity e : w.getEntitiesByClass(LivingEntity.class, p.getBoundingBox().expand(4, 1, 4), Arsenal.foe(p))) { e.damage(w, w.getDamageSources().playerAttack(p), Math.min(24, 4 + amount * 1.5f)); e.addVelocity(0, .5, 0); e.velocityModified = true; }
				return false;
			}
			if ("night".equals(own) && source.isIn(net.minecraft.registry.tag.DamageTypeTags.IS_FALL)) { if (amount > 3) { Net.send(p, new Net.Shake(p.getX(), p.getY(), p.getZ(), 1.2f)); w.playSound(null, p.getBlockPos(), Arachnophobia.sound("heavy_slam"), net.minecraft.sound.SoundCategory.PLAYERS, 1.4f, .7f); near(w, p, 6, e -> { e.damage(w, w.getDamageSources().playerAttack(p), Math.min(30, 8 + amount)); Arsenal.push(e, e.getPos().subtract(p.getPos()).multiply(1, 0, 1).normalize().multiply(.9), .5); }); } return false; } // a hill does not fall, it arrives
			if ("bride".equals(own) && source.getAttacker() instanceof LivingEntity by && by.squaredDistanceTo(p) < 100 && ready(p, "bride", 20 * 14)) { // the veil is empty
				net.minecraft.util.math.Vec3d back = by.getPos().subtract(Arsenal.flat(by).multiply(by.getWidth() * .5 + 1.3)); if (!w.isSpaceEmpty(p, p.getDimensions(p.getPose()).getBoxAt(back))) return true;
				w.spawnParticles(ParticleTypes.WHITE_ASH, p.getX(), p.getY() + 1, p.getZ(), 90, .4, .8, .4, .05); w.playSound(null, p.getBlockPos(), Arachnophobia.sound("void_blink"), net.minecraft.sound.SoundCategory.PLAYERS, 1, 1.3f); p.networkHandler.requestTeleport(back.x, back.y, back.z, by.getYaw(), 0); give(p, StatusEffects.STRENGTH, 60, 1); return false;
			}
			if ("void".equals(own) && source.isOf(net.minecraft.entity.damage.DamageTypes.OUT_OF_WORLD) && ready(p, "void", 20 * 60)) { p.requestTeleport(p.getX(), Math.min(260, w.getTopYInclusive() - 40), p.getZ()); p.fallDistance = 0; give(p, StatusEffects.SLOW_FALLING, 20 * 25, 0); return false; }
			return true;
		});
		ServerLivingEntityEvents.AFTER_DEATH.register(Suits::spoils);
		ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> { // the strings hold it up once more
			if (!(entity instanceof ServerPlayerEntity p) || !("puppet".equals(worn(p)) || "fate".equals(worn(p))) || source.isOf(net.minecraft.entity.damage.DamageTypes.OUT_OF_WORLD) || !ready(p, worn(p), 20 * 60 * ("fate".equals(worn(p)) ? 5 : 10))) return true;
			p.setHealth(6); give(p, StatusEffects.REGENERATION, 160, 1); give(p, StatusEffects.INVISIBILITY, 100, 0); give(p, StatusEffects.SPEED, 160, 1);
			p.getServerWorld().spawnParticles(ParticleTypes.WHITE_ASH, p.getX(), p.getY() + 1.6, p.getZ(), 80, .4, 1, .4, .05); p.getServerWorld().playSound(null, p.getBlockPos(), net.minecraft.sound.SoundEvents.ITEM_TOTEM_USE, net.minecraft.sound.SoundCategory.PLAYERS, .8f, 1.4f);
			return false;
		});
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, base, taken, blocked) -> {
			if (!(entity.getWorld() instanceof ServerWorld w) || !(source.getAttacker() instanceof LivingEntity by) || by == entity || source.getSource() != by || !by.isAlive()) return;
			if (by instanceof ServerPlayerEntity hitter && taken > 0) switch (String.valueOf(worn(hitter))) {
				case "archon" -> { if (ready(hitter, "archon", 100)) { Fx.at(w, Fx.Kind.PILLAR, Fx.CINDER, entity.getPos(), 1.6, 14); Fx.at(w, Fx.Kind.CRACK, Fx.CINDER, entity.getPos(), 3, 30); w.playSound(null, entity.getBlockPos(), Arachnophobia.sound("heavy_slam"), net.minecraft.sound.SoundCategory.PLAYERS, .9f, 1.1f); near(w, hitter, 7, e -> { if (e.squaredDistanceTo(entity) < 16) { Arsenal.extra(w, e, hitter, 10); e.setOnFireFor(3); } }); } }
				case "seraph" -> { if (ready(hitter, "seraph", 80)) { Fx.at(w, Fx.Kind.COMET, Fx.GOLD, entity.getPos().add(0, 9, 0), Fx.middle(entity), .8, 8); Arsenal.extra(w, entity, hitter, 9); hitter.heal(3); } }
				case "orca" -> { if (ready(hitter, "wave", 60)) { entity.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 40, 4), by); Fx.at(w, Fx.Kind.RING, 0x9AE0F0, Fx.middle(entity), 2.4, 10); } }
				case "kraken" -> { entity.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 3), by); if (ready(hitter, "ink", 80)) near(w, hitter, 5, e -> e.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 60, 0), by)); }
				case "raptor", "tyrant", "shark", "mega" -> { if (entity.isAlive() && ready(hitter, "rip", 16)) { entity.timeUntilRegen = 0; entity.damage(w, w.getDamageSources().indirectMagic(by, by), taken * .35f); Fx.at(w, Fx.Kind.CLAWS, Fx.SCARLET, Fx.middle(entity), by.getRotationVec(1), entity.getWidth() + 1, 9); } }
				case "croc", "nile" -> { entity.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 50, 2), by); hitter.heal(Math.min(2, taken * .08f)); }
				case "powder" -> { if (ready(hitter, "powder", 60)) { Fx.at(w, Fx.Kind.BURST, Fx.CINDER, Fx.middle(entity), 2.4, 12); w.playSound(null, entity.getBlockPos(), net.minecraft.sound.SoundEvents.ENTITY_GENERIC_EXPLODE.value(), net.minecraft.sound.SoundCategory.PLAYERS, .7f, 1.4f); near(w, hitter, 7, e -> { if (e.squaredDistanceTo(entity) < 9) { e.timeUntilRegen = 0; e.damage(w, w.getDamageSources().indirectMagic(by, by), 7); } }); } }
				case "moon" -> { if (entity.getType().isIn(net.minecraft.registry.tag.EntityTypeTags.ARTHROPOD) && entity.isAlive()) { int was = entity.timeUntilRegen; entity.timeUntilRegen = 0; entity.damage(w, w.getDamageSources().indirectMagic(by, by), taken * .3f); entity.timeUntilRegen = was; } }
				case "mantid" -> { // a mantis waits, then strikes once
					if (!ready(hitter, "mantid", 80)) break;
					entity.timeUntilRegen = 0; entity.damage(w, w.getDamageSources().indirectMagic(by, by), Math.min(24, taken * 1.5f)); Fx.at(w, Fx.Kind.CLAWS, Fx.VENOM, entity.getPos().add(0, entity.getHeight() * .55, 0), by.getRotationVec(1), entity.getWidth() + 1.2, 12); w.playSound(null, entity.getBlockPos(), Arachnophobia.sound("pw_slash"), net.minecraft.sound.SoundCategory.PLAYERS, 1, 1.5f);
				}
				case "scolo" -> { if (hitter.getRandom().nextInt(3) == 0) entity.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 80, 1), by); }
				case "blood" -> by.heal(Math.min(4, taken * .15f));
				case "venom" -> entity.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 60, 0), by);
				case "headsman" -> { if (entity.isAlive() && entity.getMaxHealth() < 150 && entity.getHealth() < entity.getMaxHealth() * .25f) { w.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME, entity.getX(), entity.getBodyY(.8), entity.getZ(), 30, .3, .4, .3, .05); w.playSound(null, entity.getBlockPos(), Arachnophobia.sound("pw_slash"), net.minecraft.sound.SoundCategory.PLAYERS, 1.2f, .6f); entity.timeUntilRegen = 0; entity.damage(w, w.getDamageSources().indirectMagic(by, by), 1000); } }
				default -> { }
			}
			switch (String.valueOf(worn(entity))) {
				case "arachnite" -> { by.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 3), entity); w.spawnParticles(ParticleTypes.ITEM_COBWEB, by.getX(), by.getBodyY(.5), by.getZ(), 16, .3, .4, .3, .02); }
				case "venom" -> by.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 100, 1), entity);
				case "lich" -> { // an ember falls on whoever dared
					if (!(entity instanceof ServerPlayerEntity p) || !ready(p, "lich", 60)) break;
					net.minecraft.util.math.Vec3d at = by.getPos();
					Arsenal.later(t -> { double y = at.y + 9 - t * .75; w.spawnParticles(ParticleTypes.FLAME, at.x, y, at.z, 10, .2, .2, .2, .01); if (t < 12) return true; w.spawnParticles(ParticleTypes.EXPLOSION, at.x, at.y + .4, at.z, 2, .5, .2, .5, 0); w.playSound(null, at.x, at.y, at.z, net.minecraft.sound.SoundEvents.ENTITY_GENERIC_EXPLODE.value(), net.minecraft.sound.SoundCategory.PLAYERS, .8f, 1.3f); for (LivingEntity e : w.getEntitiesByClass(LivingEntity.class, new net.minecraft.util.math.Box(at, at).expand(2.4), Arsenal.foe(p))) { e.damage(w, w.getDamageSources().indirectMagic(p, p), 9); e.setOnFireFor(5); } return false; });
				}
				case "scolo" -> by.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 60, 1), entity);
				case "serpentine" -> { by.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 30, 5), entity); by.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 60, 0), entity); w.spawnParticles(new net.minecraft.particle.BlockStateParticleEffect(ParticleTypes.BLOCK, net.minecraft.block.Blocks.STONE.getDefaultState()), by.getX(), by.getBodyY(.5), by.getZ(), 20, .3, .5, .3, .02); }
				case "lunamoth" -> { by.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 80, 0), entity); by.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 60, 0), entity); w.spawnParticles(ParticleTypes.END_ROD, by.getX(), by.getEyeY(), by.getZ(), 14, .3, .3, .3, .03); }
				case "cinder" -> { by.setOnFireFor(5); by.takeKnockback(.8, entity.getX() - by.getX(), entity.getZ() - by.getZ()); }
				default -> { }
			}
			if (Content.suited(entity, Content.EMBER_SET)) { by.setOnFireFor(4); w.spawnParticles(ParticleTypes.FLAME, by.getX(), by.getBodyY(.5), by.getZ(), 14, .3, .5, .3, .03); }
			if (Content.suited(entity, Content.CRYSTAL_SET)) { by.damage(w, w.getDamageSources().magic(), 3); w.spawnParticles(ParticleTypes.ENCHANTED_HIT, by.getX(), by.getBodyY(.6), by.getZ(), 12, .3, .5, .3, .1); }
		});
	}

	/** The new suits by name, null: a mixture or something else. */
	static String worn(LivingEntity e) {
		if (!(e.getEquippedStack(net.minecraft.entity.EquipmentSlot.CHEST).getItem() instanceof net.minecraft.item.ArmorItem)) return null;
		for (var s : Content.SETS.entrySet()) if (e.getEquippedStack(net.minecraft.entity.EquipmentSlot.CHEST).isOf(s.getValue()[1])) return Content.suited(e, s.getValue()) ? s.getKey() : null;
		return null;
	}
	private static final java.util.Map<String, Long> REST = new java.util.HashMap<>();
	private static boolean ready(ServerPlayerEntity p, String what, int ticks) { long now = p.server.getTicks(); String k = p.getUuidAsString() + what; if (REST.getOrDefault(k, 0L) > now) return false; REST.put(k, now + ticks); return true; }

	private static void near(ServerWorld w, ServerPlayerEntity p, double r, java.util.function.Consumer<LivingEntity> what) { for (LivingEntity e : w.getEntitiesByClass(LivingEntity.class, p.getBoundingBox().expand(r), e -> Arsenal.foe(p).test(e) && (e instanceof net.minecraft.entity.mob.Monster || e instanceof Critter c && c.species.hostile))) what.accept(e); }
	/** What ordinary monsters leave behind for a suit. */
	static void spoils(LivingEntity dead, net.minecraft.entity.damage.DamageSource source) {
		if (!(dead.getWorld() instanceof ServerWorld w) || !(source.getAttacker() instanceof ServerPlayerEntity p) || !w.getGameRules().getBoolean(net.minecraft.world.GameRules.DO_MOB_LOOT) || dead.isBaby()) return;
		var t = dead.getType(); String what = null; float chance = 0; int most = 1;
		if (t == net.minecraft.entity.EntityType.CREEPER) { what = "powder_hide"; chance = .6f; most = 2; } else if (t == net.minecraft.entity.EntityType.ENDERMAN) { what = "ender_hide"; chance = .5f; most = 2; }
		else if (t == net.minecraft.entity.EntityType.ZOMBIE || t == net.minecraft.entity.EntityType.HUSK || t == net.minecraft.entity.EntityType.DROWNED || t == net.minecraft.entity.EntityType.ZOMBIE_VILLAGER) { what = "grave_cloth"; chance = .45f; most = 2; }
		else if (t == net.minecraft.entity.EntityType.POLAR_BEAR) { what = "bear_pelt"; chance = 1; most = 4; } else if (t == net.minecraft.entity.EntityType.GUARDIAN) { what = "guardian_scale"; chance = .7f; most = 2; } else if (t == net.minecraft.entity.EntityType.ELDER_GUARDIAN) { what = "guardian_scale"; chance = 1; most = 12; } else if (t == net.minecraft.entity.EntityType.BLAZE) { what = "blaze_plate"; chance = .6f; most = 2; }
		if (what != null && w.random.nextFloat() < chance) dead.dropStack(w, new net.minecraft.item.ItemStack(Materials.get(what), 1 + w.random.nextInt(most)));
	}

	private static void tick(ServerWorld w, ServerPlayerEntity p, String suit, boolean slow) {
		switch (suit) {
			case "ivory" -> { if (slow) give(p, StatusEffects.RESISTANCE, 60, 0); }
			case "stag" -> { if (!slow) return; give(p, StatusEffects.SPEED, 60, 0); give(p, StatusEffects.JUMP_BOOST, 60, 1); if (w.getBiome(p.getBlockPos()).isIn(net.minecraft.registry.tag.BiomeTags.IS_FOREST) || w.getBiome(p.getBlockPos()).isIn(net.minecraft.registry.tag.BiomeTags.IS_TAIGA)) give(p, StatusEffects.REGENERATION, 60, 0); }
			case "croc" -> { if (slow && p.isTouchingWater()) { give(p, StatusEffects.WATER_BREATHING, 100, 0); give(p, StatusEffects.DOLPHINS_GRACE, 60, 0); give(p, StatusEffects.STRENGTH, 60, 1); } }
			case "eagle" -> { if (slow) give(p, StatusEffects.SPEED, 60, 0); if (p.fallDistance > 1.5f && !p.isSneaking()) give(p, StatusEffects.SLOW_FALLING, 12, 0); }
			case "raptor" -> { if (slow) { give(p, StatusEffects.SPEED, 60, 1); give(p, StatusEffects.HASTE, 60, 0); } }
			case "ender" -> { if (slow) { give(p, StatusEffects.NIGHT_VISION, 300, 0); Fear.add(p, .006f); } if (p.fallDistance > 5) give(p, StatusEffects.SLOW_FALLING, 15, 0); }
			case "grave" -> { p.removeStatusEffect(StatusEffects.HUNGER); p.removeStatusEffect(StatusEffects.WITHER); if (slow && w.getTime() % 80 == 0 && p.getHealth() < p.getMaxHealth() && (w.isNight() || w.getLightLevel(p.getBlockPos()) < 7)) p.heal(1); }
			case "bear" -> { p.setFrozenTicks(0); p.removeStatusEffect(StatusEffects.SLOWNESS); if (slow && p.getHealth() < p.getMaxHealth() * .5f) { give(p, StatusEffects.STRENGTH, 60, 1); give(p, StatusEffects.RESISTANCE, 60, 0); } }
			case "guardian" -> { if (slow && p.isTouchingWater()) { give(p, StatusEffects.CONDUIT_POWER, 100, 0); give(p, StatusEffects.WATER_BREATHING, 100, 0); } }
			case "blaze" -> { if (slow) { give(p, StatusEffects.FIRE_RESISTANCE, 100, 0); near(w, p, 3.6, e -> e.setOnFireFor(4)); } }
			case "archon" -> { if (slow) { give(p, StatusEffects.STRENGTH, 60, 3); give(p, StatusEffects.SPEED, 60, 1); give(p, StatusEffects.RESISTANCE, 60, 1); give(p, StatusEffects.FIRE_RESISTANCE, 100, 0); } }
			case "seraph" -> { if (slow) { give(p, StatusEffects.STRENGTH, 60, 1); give(p, StatusEffects.SPEED, 60, 1); give(p, StatusEffects.JUMP_BOOST, 60, 2); give(p, StatusEffects.RESISTANCE, 60, 0); p.removeStatusEffect(StatusEffects.WITHER); p.removeStatusEffect(StatusEffects.POISON); for (ServerPlayerEntity q : w.getPlayers()) if (q.squaredDistanceTo(p) < 100 && q.getHealth() < q.getMaxHealth()) q.heal(2); } if (p.fallDistance > 2 && !p.isSneaking()) { give(p, StatusEffects.SLOW_FALLING, 12, 0); } }
			case "fate" -> { if (slow) { give(p, StatusEffects.STRENGTH, 60, 2); give(p, StatusEffects.SPEED, 60, 0); give(p, StatusEffects.RESISTANCE, 60, 0); } if (w.getTime() % 120 == 0) near(w, p, 8, e -> { e.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 50, 3), p); Arsenal.line(w, p.getEyePos().add(0, -.4, 0), e.getBoundingBox().getCenter(), ParticleTypes.CRIMSON_SPORE, .35); }); }
			case "night" -> { boolean dark = w.isNight() || w.getLightLevel(p.getBlockPos()) < 6; if (slow) { give(p, StatusEffects.STRENGTH, 60, dark ? 3 : 2); give(p, StatusEffects.RESISTANCE, 60, dark ? 1 : 0); give(p, StatusEffects.NIGHT_VISION, 300, 0); p.removeStatusEffect(StatusEffects.DARKNESS); p.removeStatusEffect(StatusEffects.BLINDNESS); if (dark && p.getHealth() < p.getMaxHealth() && w.getTime() % 40 == 0) p.heal(1); } }
			case "banner" -> { if (slow) { int n = w.getEntitiesByClass(LivingEntity.class, p.getBoundingBox().expand(9, 4, 9), Arsenal.foe(p)::test).size(); if (n > 0) give(p, StatusEffects.STRENGTH, 60, Math.min(2, (n - 1) / 2)); if (n > 2) give(p, StatusEffects.RESISTANCE, 60, 0); } }
			case "winter" -> { p.setFrozenTicks(0); if (slow) { give(p, StatusEffects.RESISTANCE, 60, 0); near(w, p, 5, e -> { e.setFrozenTicks(260); e.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 1), p); }); w.spawnParticles(ParticleTypes.SNOWFLAKE, p.getX(), p.getY() + 1, p.getZ(), 10, 2, 1, 2, .02); } }
			case "orca" -> { p.setFrozenTicks(0); if (slow) { give(p, StatusEffects.WATER_BREATHING, 100, 0); if (p.isTouchingWater()) { give(p, StatusEffects.DOLPHINS_GRACE, 60, 0); give(p, StatusEffects.REGENERATION, 60, 0); } } }
			case "shark", "mega", "kraken" -> { if (slow) { give(p, StatusEffects.WATER_BREATHING, 100, 0); if (!suit.equals("shark")) { give(p, StatusEffects.NIGHT_VISION, 300, 0); give(p, StatusEffects.RESISTANCE, 60, 0); } if (p.isTouchingWater()) { give(p, StatusEffects.DOLPHINS_GRACE, 60, 0); give(p, StatusEffects.CONDUIT_POWER, 100, 0); } give(p, StatusEffects.STRENGTH, 60, suit.equals("shark") ? p.isTouchingWater() ? 1 : 0 : p.isTouchingWater() ? 2 : 1); } }
			case "nile" -> { p.removeStatusEffect(StatusEffects.POISON); if (slow) { give(p, StatusEffects.STRENGTH, 60, p.isTouchingWater() ? 2 : 1); give(p, StatusEffects.WATER_BREATHING, 100, 0); give(p, StatusEffects.DOLPHINS_GRACE, 60, 0); } }
			case "tyrant" -> { if (slow) { give(p, StatusEffects.STRENGTH, 60, 1); give(p, StatusEffects.SPEED, 60, 0); } if (w.getTime() % 100 == 0) near(w, p, 7, e -> e.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 80, 0), p)); }
			case "moon" -> { if (slow && (w.isNight() || w.getLightLevel(p.getBlockPos()) < 5)) give(p, StatusEffects.SPEED, 60, 0); if (slow) Fear.add(p, .008f); }
			case "venom", "chitin" -> p.removeStatusEffect(StatusEffects.POISON);
			case "wolf" -> { if (!slow) return; give(p, StatusEffects.SPEED, 60, 0); var pack = w.getEntitiesByClass(Critter.class, p.getBoundingBox().expand(20), c -> c.isTame() && p.getUuid().equals(c.owner())); if (!pack.isEmpty()) give(p, StatusEffects.STRENGTH, 60, 0); for (Critter c : pack) { c.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 60, 1)); c.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 60, 0)); } }
			case "gargoyle" -> { if (p.isSneaking() && p.isOnGround()) { give(p, StatusEffects.RESISTANCE, 15, 2); give(p, StatusEffects.SLOWNESS, 15, 3); } }
			case "bride" -> { if (p.fallDistance > 3) give(p, StatusEffects.SLOW_FALLING, 15, 0); }
			case "lich" -> { if (slow) { give(p, StatusEffects.FIRE_RESISTANCE, 100, 0); if (p.getHealth() < p.getMaxHealth() && p.totalExperience > 5) { p.addExperience(-2); p.heal(1); } } }
			case "cinder" -> { if (slow) { give(p, StatusEffects.FIRE_RESISTANCE, 100, 0); if (p.isOnFire() || p.isInLava()) give(p, StatusEffects.STRENGTH, 100, 1); } }
			case "void" -> { if (p.fallDistance > 6 && !p.isSneaking()) give(p, StatusEffects.SLOW_FALLING, 15, 0); if (slow) give(p, StatusEffects.JUMP_BOOST, 60, 1); }
			case "diver" -> { if (slow && p.isTouchingWater()) { give(p, StatusEffects.WATER_BREATHING, 100, 0); give(p, StatusEffects.CONDUIT_POWER, 100, 0); give(p, StatusEffects.DOLPHINS_GRACE, 100, 0); } }
			case "plague" -> { for (var bad : java.util.List.of(StatusEffects.POISON, StatusEffects.WITHER, StatusEffects.NAUSEA, StatusEffects.WEAKNESS, StatusEffects.DARKNESS, StatusEffects.HUNGER)) p.removeStatusEffect(bad); if (slow) Fear.add(p, .02f); }
			case "wasp" -> { if (slow) { give(p, StatusEffects.SPEED, 60, 1); give(p, StatusEffects.JUMP_BOOST, 60, 1); } if (p.fallDistance > 2.5f) give(p, StatusEffects.SLOW_FALLING, 15, 0); }
			case "formic" -> { // the strength of ten, and everything small comes to you
				if (slow) { give(p, StatusEffects.HASTE, 60, 1); give(p, StatusEffects.STRENGTH, 60, 0); }
				if (!p.isSneaking()) for (net.minecraft.entity.ItemEntity i : w.getEntitiesByClass(net.minecraft.entity.ItemEntity.class, p.getBoundingBox().expand(7), i -> !i.cannotPickup())) { net.minecraft.util.math.Vec3d d = p.getPos().add(0, .6, 0).subtract(i.getPos()); if (d.lengthSquared() > .5) { i.setVelocity(d.normalize().multiply(.32)); i.velocityModified = true; } }
			}
			case "mantid" -> { if (slow) { give(p, StatusEffects.SPEED, 60, 0); give(p, StatusEffects.JUMP_BOOST, 60, 0); } }
			case "scolo" -> { p.removeStatusEffect(StatusEffects.POISON); p.removeStatusEffect(StatusEffects.SLOWNESS); if (slow) give(p, StatusEffects.SPEED, 60, p.getHealth() < p.getMaxHealth() * .5f ? 2 : 0); }
			case "serpentine" -> { // the two heads mind their own business
				p.removeStatusEffect(StatusEffects.POISON);
				if (w.getTime() % 50 != 0) return;
				LivingEntity t = w.getClosestEntity(w.getEntitiesByClass(LivingEntity.class, p.getBoundingBox().expand(9), e -> Arsenal.foe(p).test(e) && p.canSee(e) && (e instanceof net.minecraft.entity.mob.Monster || e instanceof Critter c && c.species.hostile)), net.minecraft.entity.ai.TargetPredicate.createNonAttackable().ignoreVisibility(), p, p.getX(), p.getY(), p.getZ());
				if (t == null) return;
				t.timeUntilRegen = 0; t.damage(w, w.getDamageSources().indirectMagic(p, p), 4); t.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 100, 1), p); net.minecraft.util.math.Vec3d a = p.getEyePos().add(0, .3, 0), d = t.getEyePos().subtract(a); for (double q = .1; q < 1; q += .8 / d.length()) w.spawnParticles(ParticleTypes.ITEM_SLIME, a.x + d.x * q, a.y + d.y * q, a.z + d.z * q, 1, .03, .03, .03, 0);
				w.playSound(null, p.getBlockPos(), net.minecraft.sound.SoundEvents.ENTITY_LLAMA_SPIT, net.minecraft.sound.SoundCategory.PLAYERS, .7f, .8f);
			}
			case "lunamoth" -> { if (slow) { give(p, StatusEffects.JUMP_BOOST, 60, 2); if (w.isNight()) give(p, StatusEffects.NIGHT_VISION, 300, 0); Fear.add(p, .012f); } if (p.fallDistance > 1.5f && !p.isSneaking()) give(p, StatusEffects.SLOW_FALLING, 12, 0); }
			case "mother" -> { // her spare arms still work
				if (w.getTime() % 25 != 0) return;
				LivingEntity t = w.getClosestEntity(w.getEntitiesByClass(LivingEntity.class, p.getBoundingBox().expand(4), e -> Arsenal.foe(p).test(e) && (e instanceof net.minecraft.entity.mob.Monster || e instanceof Critter c && c.species.hostile)), net.minecraft.entity.ai.TargetPredicate.createNonAttackable().ignoreVisibility(), p, p.getX(), p.getY(), p.getZ());
				if (t == null) return;
				t.timeUntilRegen = 0; t.damage(w, w.getDamageSources().indirectMagic(p, p), 5); w.spawnParticles(ParticleTypes.SWEEP_ATTACK, t.getX(), t.getBodyY(.6), t.getZ(), 1, 0, 0, 0, 0); w.spawnParticles(ParticleTypes.REVERSE_PORTAL, t.getX(), t.getBodyY(.6), t.getZ(), 12, .3, .4, .3, .05);
			}
			default -> { }
		}
	}

	private static void give(ServerPlayerEntity p, RegistryEntry<StatusEffect> what, int ticks, int level) { p.addStatusEffect(new StatusEffectInstance(what, ticks, level, true, false, true)); }
}
