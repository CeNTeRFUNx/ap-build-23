package dev.center.arachnophobia;

import java.util.List;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Rarity;
import net.minecraft.util.math.Vec3d;

/** Dead chitin that walks while somebody sits in it: five frames, each with a way of its own. They take the blows meant for the rider. */
public final class Exo {
	private Exo() { }
	static final Critter.Species[] ALL = {Critter.Species.EXO_SPIDER, Critter.Species.EXO_BEETLE, Critter.Species.EXO_DRAGONFLY, Critter.Species.EXO_SCORPION, Critter.Species.EXO_MANTIS, Critter.Species.SIEGE_RAM, Critter.Species.SIEGE_BALLISTA, Critter.Species.SIEGE_CATAPULT, Critter.Species.DRILL_CAR};
	private static final java.util.Map<Critter.Species, Item> ITEMS = new java.util.EnumMap<>(Critter.Species.class);

	static void register() {
		for (Critter.Species s : ALL) ITEMS.put(s, Content.item(s.id(), q -> new Folded(s, q), new Item.Settings().maxCount(1).maxDamage((int) s.health).rarity(Rarity.EPIC)));
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((e, source, amount) -> { // the shell first
			if (!(e instanceof PlayerEntity p) || !(p.getVehicle() instanceof Critter c) || !c.species.exo() || source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY) || source.getAttacker() == null) return true;
			c.damage((ServerWorld) p.getWorld(), source, amount); return !c.isAlive();
		});
		AttackEntityCallback.EVENT.register((p, world, hand, target, hit) -> { // its limbs strike together with the hand
			if (world instanceof ServerWorld w && p.getVehicle() instanceof Critter c && c.species.exo() && target instanceof LivingEntity t && c.strikeReady()) { w.sendEntityStatus(c, (byte) 100); t.timeUntilRegen = 0; if (t.damage(w, w.getDamageSources().mobAttack(c), (float) c.species.damage)) blow(w, c, t); t.timeUntilRegen = 0; }
			return ActionResult.PASS;
		});
	}
	private static void blow(ServerWorld w, Critter c, LivingEntity t) {
		switch (c.species) {
			case EXO_SPIDER -> t.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(StatusEffects.SLOWNESS, 60, 2), c);
			case EXO_BEETLE -> { t.addVelocity(0, .55, 0); t.velocityModified = true; }
			case EXO_SCORPION -> t.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(StatusEffects.POISON, 120, 1), c);
			case EXO_MANTIS -> Fx.at(w, Fx.Kind.SLASH, Fx.JADE, Fx.middle(t), c.getRotationVec(1), 1.6, 9);
			default -> { }
		}
	}
	static ActionResult touch(Critter c, PlayerEntity p, Hand hand) {
		if (hand != Hand.MAIN_HAND) return ActionResult.PASS; ItemStack s = p.getStackInHand(hand); if (c.car != null) { ActionResult own = Drill.touch(c, c.car, p, s); if (own != null) return own; }
		if (s.isOf(c.species.engine() ? net.minecraft.item.Items.IRON_INGOT : Content.CHITIN) && c.getHealth() < c.getMaxHealth()) { if (!p.getWorld().isClient) { s.decrementUnlessCreative(1, p); c.heal(15); c.playSound(SoundEvents.ENTITY_IRON_GOLEM_REPAIR, .8f, 1.3f); } return ActionResult.SUCCESS; }
		if (c.hasPassengers()) return ActionResult.PASS;
		if (p.isSneaking()) { // folded up it fits into a bag
			if (!p.getWorld().isClient) { ItemStack f = new ItemStack(ITEMS.get(c.species)); f.setDamage(Math.min(f.getMaxDamage() - 1, (int) (c.getMaxHealth() - c.getHealth()))); if (c.hasCustomName()) f.set(net.minecraft.component.DataComponentTypes.CUSTOM_NAME, c.getCustomName()); if (c.car != null && !c.car.head.isEmpty()) p.getInventory().offerOrDrop(c.car.head); p.getInventory().offerOrDrop(f); c.playSound(SoundEvents.ITEM_ARMOR_EQUIP_TURTLE.value(), 1, .7f); c.discard(); }
			return ActionResult.SUCCESS;
		}
		if (!p.getWorld().isClient) { p.setYaw(c.getYaw()); p.startRiding(c); c.playSound(SoundEvents.ITEM_ARMOR_EQUIP_TURTLE.value(), 1, 1.1f); p.sendMessage(Text.translatable("message." + Arachnophobia.ID + "." + c.species.id()), true); }
		return ActionResult.SUCCESS;
	}
	/** What the jump bar lets loose. The push itself is made by the rider's own game, see Critter.tickControlled. */
	static void power(ServerWorld w, Critter c, PlayerEntity p, int height) {
		Vec3d look = p.getRotationVec(1), dir = Arsenal.flat(p); w.sendEntityStatus(c, (byte) 100);
		switch (c.species) {
			case EXO_SPIDER -> c.playSound(SoundEvents.ENTITY_SPIDER_STEP, 1.2f, .6f);
			case EXO_BEETLE, EXO_MANTIS -> {
				boolean ram = c.species == Critter.Species.EXO_BEETLE; c.playSound(ram ? Arachnophobia.sound("slam") : Arachnophobia.sound("pw_slash"), 1.2f, ram ? 1.1f : 1.3f); java.util.Set<LivingEntity> hit = new java.util.HashSet<>();
				Arsenal.later(t -> { if (t > 12 || !c.isAlive()) return false; Vec3d at = c.getPos().add(dir.multiply(1.6)).add(0, 1, 0); if (t % 3 == 0) Fx.at(w, ram ? Fx.Kind.RING : Fx.Kind.SLASH, ram ? Fx.AMBER : Fx.JADE, ram ? c.getPos() : at, ram ? new Vec3d(2.4, 0, 0) : dir, ram ? 2.4 : 2.2, 9);
					for (LivingEntity e : Arsenal.around(w, p, at, 2.6)) if (hit.add(e)) { e.timeUntilRegen = 0; e.damage(w, w.getDamageSources().mobAttack(c), (float) c.species.damage * (ram ? 1.4f : 1.8f)); Arsenal.push(e, dir.multiply(ram ? 1.3 : .2), ram ? .6 : .1); } return true; });
			}
			case EXO_DRAGONFLY -> { c.playSound(SoundEvents.ENTITY_BREEZE_SHOOT, 1.4f, 1.4f); Fx.at(w, Fx.Kind.CONE, Fx.ICE, c.getPos().add(0, 1, 0), look.negate(), 4, 10); for (LivingEntity e : Arsenal.around(w, p, c.getPos(), 5)) { e.damage(w, w.getDamageSources().mobAttack(c), 6); Arsenal.push(e, e.getPos().subtract(c.getPos()).normalize(), .5); } }
			case EXO_SCORPION -> { // the tail comes over the head
				Vec3d at = Arsenal.spot(w, p, 9); c.playSound(SoundEvents.ENTITY_EVOKER_FANGS_ATTACK, 1.3f, .6f); Fx.at(w, Fx.Kind.RUNE, Fx.VENOM, at, 3, 14);
				Arsenal.later(t -> { if (t < 9) return true; Fx.at(w, Fx.Kind.BURST, Fx.VENOM, at.add(0, .6, 0), 3, 14); Fx.at(w, Fx.Kind.CRACK, Fx.VENOM, at, 2.6, 60); w.playSound(null, at.x, at.y, at.z, Arachnophobia.sound("slam"), SoundCategory.PLAYERS, 1, 1.4f); for (LivingEntity e : Arsenal.around(w, p, at.add(0, .8, 0), 3)) { e.timeUntilRegen = 0; e.damage(w, w.getDamageSources().mobAttack(c), (float) c.species.damage * 1.7f); e.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(StatusEffects.POISON, 200, 2), c); } return false; });
			}
			case DRILL_CAR -> Drill.toggle(c, c.car, p);
			case SIEGE_RAM -> { // doors, fences, glass, earth and bricks; whoever stands behind them too
				c.playSound(SoundEvents.ENTITY_RAVAGER_STEP, 1.4f, .5f); c.setVelocity(dir.multiply(.5 + height * .006)); c.velocityModified = true;
				Arsenal.later(t -> { if (t < 9) return true; if (!c.isAlive()) return false; Vec3d at = c.getPos().add(dir.multiply(2.6)).add(0, 1.1, 0); Fx.at(w, Fx.Kind.RING, Fx.BONE, at, 2.6, 10); Fx.at(w, Fx.Kind.CRACK, Fx.BONE, at.add(0, -1, 0), 3, 40); c.playSound(Arachnophobia.sound("heavy_slam"), 1.3f, .9f);
					for (LivingEntity e : Arsenal.around(w, p, at, 2.8)) { e.timeUntilRegen = 0; e.damage(w, w.getDamageSources().mobAttack(c), (float) c.species.damage); Arsenal.push(e, dir.multiply(1.7), .5); }
					if (p.canModifyBlocks()) for (net.minecraft.util.math.BlockPos b : net.minecraft.util.math.BlockPos.iterateOutwards(net.minecraft.util.math.BlockPos.ofFloored(at), 1, 1, 1)) { var q = w.getBlockState(b); float h = q.getHardness(w, b); if (h >= 0 && h <= 2.2f && !q.hasBlockEntity() && p.canModifyAt(w, b) && net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.BEFORE.invoker().beforeBlockBreak(w, p, b, q, null)) w.breakBlock(b, true, p); } return false; });
			}
			case SIEGE_BALLISTA -> { // one bolt through everything in its way
				Vec3d from = c.getPos().add(0, 1.7, 0).add(dir.multiply(1.6)); c.playSound(SoundEvents.ITEM_CROSSBOW_SHOOT, 1.6f, .5f); var hit = w.raycast(new net.minecraft.world.RaycastContext(from, from.add(look.multiply(56)), net.minecraft.world.RaycastContext.ShapeType.COLLIDER, net.minecraft.world.RaycastContext.FluidHandling.NONE, c)); Vec3d to = hit.getPos();
				Fx.at(w, Fx.Kind.BEAM, Fx.BONE, from, to, .22, 9); Fx.at(w, Fx.Kind.BURST, Fx.BONE, to, 1.4, 9);
				for (LivingEntity e : w.getEntitiesByClass(LivingEntity.class, new net.minecraft.util.math.Box(from, to).expand(1), e -> e != c && Arsenal.foe(p).test(e) && e.getBoundingBox().expand(.35).raycast(from, to).isPresent())) { e.timeUntilRegen = 0; e.damage(w, w.getDamageSources().mobAttack(c), (float) c.species.damage * (.7f + height * .005f)); Arsenal.push(e, look.multiply(.9), .15); }
			}
			case SIEGE_CATAPULT -> { // over the wall; it hurts men and beasts, not what they have built
				Vec3d from = c.getPos().add(0, 3, 0), at = Arsenal.spot(w, p, 48); c.playSound(SoundEvents.ENTITY_ENDER_DRAGON_FLAP, 1.2f, .6f); double far = from.distanceTo(at); int fly = (int) Math.clamp(far * .7, 12, 38);
				Arsenal.later(t -> { if (t < 6) return true; double k = Math.min(1, (t - 6) / (double) fly); Vec3d q = from.lerp(at, k).add(0, Math.sin(Math.PI * k) * (4 + far * .22), 0); w.spawnParticles(new net.minecraft.particle.BlockStateParticleEffect(ParticleTypes.BLOCK, net.minecraft.block.Blocks.STONE.getDefaultState()), q.x, q.y, q.z, 12, .3, .3, .3, 0); w.spawnParticles(ParticleTypes.LARGE_SMOKE, q.x, q.y, q.z, 2, .1, .1, .1, 0);
					if (k < 1) return true; Fx.at(w, Fx.Kind.BURST, Fx.BONE, at.add(0, .5, 0), 4, 14); Fx.at(w, Fx.Kind.CRACK, Fx.BONE, at, 4, 70); w.playSound(null, at.x, at.y, at.z, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.PLAYERS, 1.4f, .7f); for (LivingEntity e : Arsenal.around(w, p, at.add(0, .6, 0), 4.5)) { e.timeUntilRegen = 0; e.damage(w, w.getDamageSources().mobAttack(c), (float) (c.species.damage * (1 - Math.min(.6, e.getPos().distanceTo(at) * .12)))); Arsenal.push(e, e.getPos().subtract(at).normalize(), .6); } return false; });
			}
			default -> { }
		}
	}

	/** The frame folded up: put it on the ground. */
	private static final class Folded extends Item {
		private final Critter.Species what;
		Folded(Critter.Species what, Settings s) { super(s); this.what = what; }
		@Override public ActionResult useOnBlock(ItemUsageContext x) {
			if (!(x.getWorld() instanceof ServerWorld w)) return ActionResult.SUCCESS;
			Critter c = Arachnophobia.CRITTERS.get(what).create(w, SpawnReason.SPAWN_ITEM_USE); if (c == null) return ActionResult.FAIL; Vec3d at = Vec3d.ofBottomCenter(x.getBlockPos().offset(x.getSide()));
			c.refreshPositionAndAngles(at.x, at.y, at.z, x.getPlayerYaw(), 0); c.bodyYaw = c.headYaw = c.getYaw(); if (!w.isSpaceEmpty(c)) { if (x.getPlayer() != null) x.getPlayer().sendMessage(Text.translatable("say." + Arachnophobia.ID + ".norift"), true); return ActionResult.FAIL; }
			c.setPersistent(); c.setHealth(Math.max(1, c.getMaxHealth() - x.getStack().getDamage())); if (x.getStack().contains(net.minecraft.component.DataComponentTypes.CUSTOM_NAME)) c.setCustomName(x.getStack().getName()); w.spawnEntity(c); w.spawnParticles(ParticleTypes.WAX_ON, at.x, at.y + 1, at.z, 30, .8, .6, .8, .1); w.playSound(null, at.x, at.y, at.z, SoundEvents.ITEM_ARMOR_EQUIP_TURTLE.value(), SoundCategory.PLAYERS, 1, .8f);
			x.getStack().decrementUnlessCreative(1, x.getPlayer()); return ActionResult.SUCCESS;
		}
		@Override public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> t, TooltipType type) { t.add(Text.translatable("item." + Arachnophobia.ID + "." + what.id() + ".tip").formatted(Formatting.GRAY)); t.add(Text.translatable("item." + Arachnophobia.ID + ".exo.tip").formatted(Formatting.DARK_GRAY)); }
	}
}
