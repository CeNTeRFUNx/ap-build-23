package dev.center.arachnophobia;

import java.util.List;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.Structure;

public final class SpiderItems {
	private SpiderItems() { }

	/** Shows "item.<mod>.<name>.tip" under the name. */
	static class Tipped extends Item {
		Tipped(Settings s) { super(s); }
		@Override public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) { tooltip.add(Text.translatable(getTranslationKey() + ".tip").formatted(Formatting.GRAY)); }
	}

	private static class Weapon extends Tipped {
		Weapon(Settings s) { super(s); }
		@Override public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) { strike(target, attacker); return true; }
		@Override public void postDamageEntity(ItemStack stack, LivingEntity target, LivingEntity attacker) { stack.damage(1, attacker, EquipmentSlot.MAINHAND); }
		void strike(LivingEntity target, LivingEntity attacker) { }
	}

	public static class Dagger extends Weapon {
		Dagger(Settings s) { super(s); }
		@Override void strike(LivingEntity t, LivingEntity a) { t.addStatusEffect(new StatusEffectInstance(t.hasInvertedHealingAndHarm() ? StatusEffects.WEAKNESS : StatusEffects.POISON, 80, 1), a); }
	}

	public static class Scythe extends Weapon {
		Scythe(Settings s) { super(s); }
		@Override void strike(LivingEntity t, LivingEntity a) {
			if (!(a.getWorld() instanceof ServerWorld w)) return;
			for (LivingEntity e : w.getEntitiesByClass(LivingEntity.class, t.getBoundingBox().expand(2.6, .6, 2.6), e -> e != t && e != a && e.isAlive() && !e.isTeammate(a) && !(e instanceof PlayerEntity)))
				if (e.damage(w, w.getDamageSources().mobAttack(a), 5)) a.heal(.5f);
			w.spawnParticles(ParticleTypes.SWEEP_ATTACK, t.getX(), t.getBodyY(.5), t.getZ(), 4, 1.2, .1, 1.2, 0);
		}
	}

	public static class Lance extends Weapon {
		Lance(Settings s) { super(s); }
		@Override void strike(LivingEntity t, LivingEntity a) { if (a.isSprinting() || a.fallDistance > 1) { if (a.getWorld() instanceof ServerWorld w) { t.timeUntilRegen = 0; t.damage(w, w.getDamageSources().mobAttack(a), 6); } } }
	}

	public static class Bane extends Weapon {
		Bane(Settings s) { super(s); }
		@Override void strike(LivingEntity t, LivingEntity a) { if (!(a.getWorld() instanceof ServerWorld w)) return; w.spawnParticles(ParticleTypes.REVERSE_PORTAL, t.getX(), t.getBodyY(.5), t.getZ(), 20, .5, .6, .5, .1); if (a.fallDistance > 1.2f) quake(w, t, a); }
		/** Coming down on something, the hammer does not stop at it. */
		private static void quake(ServerWorld w, LivingEntity t, LivingEntity a) {
			for (LivingEntity e : w.getEntitiesByClass(LivingEntity.class, t.getBoundingBox().expand(4, 1.5, 4), e -> e != t && e != a && e.isAlive() && !(e instanceof PlayerEntity) && !e.isTeammate(a))) {
				if (!e.damage(w, w.getDamageSources().mobAttack(a), 9)) continue;
				Vec3d d = e.getPos().subtract(t.getPos()).multiply(1, 0, 1).normalize(); e.addVelocity(d.x * .8, .45, d.z * .8); e.velocityModified = true;
			}
			net.minecraft.block.BlockState floor = w.getBlockState(t.getBlockPos().down());
			for (int i = 0; i < 28; i++) { double q = i * Math.PI / 14; w.spawnParticles(new net.minecraft.particle.BlockStateParticleEffect(ParticleTypes.BLOCK, floor), t.getX() + Math.sin(q) * 3, t.getY() + .2, t.getZ() + Math.cos(q) * 3, 3, .3, .2, .3, .1); }
			w.playSound(null, t.getBlockPos(), SoundEvents.ITEM_MACE_SMASH_GROUND_HEAVY, SoundCategory.PLAYERS, 1.2f, .8f);
			a.fallDistance = 0;
		}
	}

	public static class Caster extends Tipped {
		private final WebShot.Type type; private final int cooldown; private final float damage;
		Caster(Settings s, WebShot.Type type, int cooldown, float damage) { super(s); this.type = type; this.cooldown = cooldown; this.damage = damage; }
		@Override
		public ActionResult use(World world, PlayerEntity user, Hand hand) {
			ItemStack stack = user.getStackInHand(hand); int price = type == WebShot.Type.VENOM ? 12 : 8; if (!Vigor.can(user, price)) { Vigor.dry(user); return ActionResult.FAIL; } Vigor.spend(user, price);
			if (world instanceof ServerWorld w) {
				for (int i = type == WebShot.Type.VENOM ? -1 : 0; i <= (type == WebShot.Type.VENOM ? 1 : 0); i++) {
					WebShot shot = new WebShot(w, user, type);
					shot.damage = damage;
					shot.setVelocity(user, user.getPitch(), user.getYaw() + i * 6, 0, 2.1f, .6f);
					w.spawnEntity(shot);
				}
				w.playSound(null, user.getX(), user.getY(), user.getZ(), Arachnophobia.sound("web_shoot"), SoundCategory.PLAYERS, .8f, 1.1f);
				stack.damage(1, user, hand == Hand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
			}
			user.getItemCooldownManager().set(stack, cooldown);
			return ActionResult.SUCCESS;
		}
	}

	/** Pulls the player to a block, or a light creature to the player. */
	public static class Grapple extends Tipped {
		Grapple(Settings s) { super(s); }
		@Override
		public ActionResult use(World world, PlayerEntity user, Hand hand) {
			ItemStack stack = user.getStackInHand(hand);
			Vec3d eye = user.getEyePos(), end = eye.add(user.getRotationVec(1f).multiply(34));
			BlockHitResult hit = world.raycast(new RaycastContext(eye, end, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, user));
			if (hit.getType() == HitResult.Type.MISS) return ActionResult.PASS;
			Vec3d d = hit.getPos().subtract(eye);
			double k = Math.min(2.3, .55 + d.length() * .075);
			user.setVelocity(d.normalize().multiply(k).add(0, .28, 0));
			user.fallDistance = 0;
			if (world instanceof ServerWorld w) {
				for (int i = 0; i < 24; i++) { Vec3d p = eye.lerp(hit.getPos(), i / 24.0); w.spawnParticles(ParticleTypes.END_ROD, p.x, p.y - .3, p.z, 1, 0, 0, 0, 0); }
				w.playSound(null, user.getX(), user.getY(), user.getZ(), Arachnophobia.sound("splat"), SoundCategory.PLAYERS, .8f, 1.5f);
				user.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 30, 0, false, false));
				stack.damage(1, user, hand == Hand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
			}
			user.getItemCooldownManager().set(stack, 22);
			return ActionResult.SUCCESS;
		}
	}

	public static class VenomHeart extends Tipped {
		VenomHeart(Settings s) { super(s); }
		@Override
		public ActionResult useOnBlock(ItemUsageContext c) {
			if (!c.getWorld().getBlockState(c.getBlockPos()).isOf(Content.WEB_FRAME)) return ActionResult.PASS;
			if (!(c.getWorld() instanceof ServerWorld w)) return ActionResult.SUCCESS;
			if (!SpiderBlocks.light(w, c.getBlockPos().offset(c.getSide()), 0)) { if (c.getPlayer() != null) c.getPlayer().sendMessage(Text.translatable("message.arachnophobia_nightmare.no_frame"), true); return ActionResult.FAIL; }
			w.playSound(null, c.getBlockPos(), Arachnophobia.sound("altar"), SoundCategory.BLOCKS, 1f, .8f);
			c.getStack().decrementUnlessCreative(1, c.getPlayer());
			return ActionResult.SUCCESS;
		}
	}

	public static class EmberHeart extends Tipped {
		private final int way;
		EmberHeart(Settings s, int way) { super(s); this.way = way; }
		@Override
		public ActionResult useOnBlock(ItemUsageContext c) {
			if (!c.getWorld().getBlockState(c.getBlockPos()).isOf(Content.WEB_FRAME)) return ActionResult.PASS;
			if (!(c.getWorld() instanceof ServerWorld w)) return ActionResult.SUCCESS;
			boolean lit = SpiderBlocks.light(w, c.getBlockPos().offset(c.getSide()), way);
			if (c.getPlayer() != null) c.getPlayer().sendMessage(Text.translatable("message.arachnophobia_nightmare." + (lit ? way == 2 ? "leaf_frame" : "ember_frame" : "no_frame")), true);
			if (!lit) return ActionResult.FAIL;
			w.playSound(null, c.getBlockPos(), Arachnophobia.sound("altar"), SoundCategory.BLOCKS, 1f, .6f);
			c.getStack().decrementUnlessCreative(1, c.getPlayer());
			return ActionResult.SUCCESS;
		}
	}

	/** The handbook: opens on the client, the server only says so. */
	public static class Guide extends Tipped {
		Guide(Settings s) { super(s); }
		@Override
		public ActionResult use(World world, PlayerEntity user, Hand hand) {
			if (user instanceof ServerPlayerEntity p) Net.send(p, new Net.Tale(Story.get(p), 4));
			return ActionResult.SUCCESS;
		}
	}

	/** Puts nests out and spiders to sleep. */
	public static class Censer extends Tipped {
		Censer(Settings s) { super(s); }
		@Override
		public ActionResult useOnBlock(ItemUsageContext c) {
			if (!c.getWorld().getBlockState(c.getBlockPos()).isOf(Content.BROOD_NEST)) return ActionResult.PASS;
			if (c.getWorld() instanceof ServerWorld w && SpiderBlocks.smother(w, c.getBlockPos())) {
				w.playSound(null, c.getBlockPos(), SoundEvents.BLOCK_FIRE_EXTINGUISH, SoundCategory.BLOCKS, .7f, .8f);
				if (c.getPlayer() instanceof ServerPlayerEntity p) c.getStack().damage(1, p, net.minecraft.entity.LivingEntity.getSlotForHand(c.getHand()));
			}
			return ActionResult.SUCCESS;
		}
		@Override
		public ActionResult use(World world, PlayerEntity user, Hand hand) {
			ItemStack s = user.getStackInHand(hand);
			if (user.getItemCooldownManager().isCoolingDown(s)) return ActionResult.FAIL;
			user.getItemCooldownManager().set(s, 20 * 35);
			if (world instanceof ServerWorld w && user instanceof ServerPlayerEntity p) {
				for (SpiderMob m : w.getEntitiesByClass(SpiderMob.class, user.getBoundingBox().expand(10), m -> !m.kind.boss && !m.isTame())) m.lull(20 * 8);
				for (int i = 0; i < 40; i++) { double a = i * .157, d = 1 + i % 4 * 1.3; w.spawnParticles(net.minecraft.particle.ParticleTypes.CAMPFIRE_COSY_SMOKE, user.getX() + Math.cos(a) * d, user.getY() + .4, user.getZ() + Math.sin(a) * d, 0, 0, .03, 0, 1); }
				w.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.BLOCK_FIRE_EXTINGUISH, SoundCategory.PLAYERS, .6f, .6f);
				s.damage(2, p, net.minecraft.entity.LivingEntity.getSlotForHand(hand));
			}
			return ActionResult.SUCCESS;
		}
	}

	/** Held for a second and a half, like a bow. */
	public static class Bandage extends Tipped {
		Bandage(Settings s) { super(s); }
		@Override public int getMaxUseTime(ItemStack stack, net.minecraft.entity.LivingEntity user) { return 30; }
		@Override public net.minecraft.item.consume.UseAction getUseAction(ItemStack stack) { return net.minecraft.item.consume.UseAction.BRUSH; }
		@Override public ActionResult use(World world, PlayerEntity user, Hand hand) { user.setCurrentHand(hand); return ActionResult.CONSUME; }
		@Override
		public ItemStack finishUsing(ItemStack stack, World world, net.minecraft.entity.LivingEntity user) {
			if (world instanceof ServerWorld w) { user.heal(6); user.removeStatusEffect(StatusEffects.POISON); w.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ITEM_ARMOR_EQUIP_LEATHER.value(), SoundCategory.PLAYERS, 1f, 1.3f); if (user instanceof PlayerEntity p) stack.decrementUnlessCreative(1, p); }
			if (user instanceof PlayerEntity p) p.getItemCooldownManager().set(stack.isEmpty() ? new ItemStack(Content.SILK_BANDAGE) : stack, 40);
			return stack;
		}
	}

	public static class Lure extends Tipped {
		Lure(Settings s) { super(s); }
		@Override
		public ActionResult use(World world, PlayerEntity user, Hand hand) {
			if (!(user instanceof ServerPlayerEntity p)) return ActionResult.SUCCESS;
			if (!Fear.leviathan(p, p.getServerWorld())) { p.sendMessage(Text.translatable("message.arachnophobia_nightmare.not_deep"), true); return ActionResult.FAIL; }
			user.getStackInHand(hand).decrementUnlessCreative(1, user);
			return ActionResult.SUCCESS;
		}
	}

	/** Sing to it, warm it, and what comes out will carry you up the walls. */
	public static class LullabyEgg extends Tipped {
		LullabyEgg(Settings s) { super(s); }
		@Override
		public ActionResult useOnBlock(ItemUsageContext c) {
			if (c.getPlayer() == null || !(c.getWorld() instanceof ServerWorld w)) return ActionResult.SUCCESS;
			Critter s = Arachnophobia.CRITTERS.get(Critter.Species.STEED_SPIDER).create(w, net.minecraft.entity.SpawnReason.SPAWN_ITEM_USE);
			if (s == null) return ActionResult.FAIL;
			BlockPos p = c.getBlockPos().offset(c.getSide());
			s.refreshPositionAndAngles(p.getX() + .5, p.getY(), p.getZ() + .5, c.getPlayer().getYaw() + 180, 0); s.tame(c.getPlayer()); w.spawnEntity(s);
			w.spawnParticles(ParticleTypes.HEART, s.getX(), s.getY() + 1, s.getZ(), 10, .6, .3, .6, 0); w.playSound(null, p, Arachnophobia.sound("egg_hatch"), SoundCategory.NEUTRAL, 1, 1.1f);
			c.getStack().decrementUnlessCreative(1, c.getPlayer());
			return ActionResult.SUCCESS;
		}
	}

	public static class Tea extends Tipped {
		Tea(Settings s) { super(s); }
		@Override
		public ActionResult use(World world, PlayerEntity user, Hand hand) {
			if (user instanceof ServerPlayerEntity p) {
				Fear.add(p, .5f);
				p.removeStatusEffect(StatusEffects.DARKNESS); p.removeStatusEffect(StatusEffects.POISON);
				world.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ENTITY_GENERIC_DRINK.value(), SoundCategory.PLAYERS, 1f, 1f);
				user.getStackInHand(hand).decrementUnlessCreative(1, user);
			}
			user.getItemCooldownManager().set(user.getStackInHand(hand), 40);
			return ActionResult.SUCCESS;
		}
	}

	/** Points at the nearest lair of the current dimension. */
	public static class SilkCompass extends Tipped {
		private static final TagKey<Structure> LAIRS = TagKey.of(RegistryKeys.STRUCTURE, Arachnophobia.id("lairs"));
		SilkCompass(Settings s) { super(s); }
		@Override
		public ActionResult use(World world, PlayerEntity user, Hand hand) {
			if (!(world instanceof ServerWorld w)) return ActionResult.SUCCESS;
			user.getItemCooldownManager().set(user.getStackInHand(hand), 60);
			BlockPos at = w.locateStructure(LAIRS, user.getBlockPos(), 40, false);
			if (at == null) { user.sendMessage(Text.translatable("message.arachnophobia_nightmare.no_lair"), true); return ActionResult.SUCCESS; }
			double dx = at.getX() - user.getX(), dz = at.getZ() - user.getZ();
			int turn = Math.floorMod(Math.round(MathHelper.wrapDegrees((float) Math.toDegrees(Math.atan2(-dx, dz)) - user.getYaw()) / 45f), 8);
			user.sendMessage(Text.translatable("message.arachnophobia_nightmare.lair", (int) Math.hypot(dx, dz), new String[] {"↑", "↗", "→", "↘", "↓", "↙", "←", "↖"}[turn]), true);
			Vec3d eye = user.getEyePos(), d = new Vec3d(dx, 0, dz).normalize();
			for (int i = 2; i < 22; i++) w.spawnParticles(ParticleTypes.END_ROD, eye.x + d.x * i * .6, eye.y - .4, eye.z + d.z * i * .6, 1, .02, .02, .02, 0);
			return ActionResult.SUCCESS;
		}
	}
}
