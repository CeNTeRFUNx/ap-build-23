package dev.center.arachnophobia;

import java.util.Map;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.RideableInventory;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.entity.vehicle.AbstractBoatEntity;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.BoatItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** A boat with a sail, and a ship with a hold, a crew and six guns. The game steers them as it steers any boat. */
public class Vessel extends AbstractBoatEntity implements RideableInventory {
	public static final Map<String, EntityType<Vessel>> TYPES = new java.util.LinkedHashMap<>();
	public static EntityType<Ball> BALL;
	private static final TrackedData<Float> HULL = DataTracker.registerData(Vessel.class, TrackedDataHandlerRegistry.FLOAT);
	/** Where they sit: right, up, ahead. The first one is at the helm. */
	private static final Vec3d[] CREW = {new Vec3d(0, 2.75, -3.95), new Vec3d(-.75, 1.5, 1.4), new Vec3d(.75, 1.5, 1.4), new Vec3d(-.75, 1.5, -1.3), new Vec3d(.75, 1.5, -1.3), new Vec3d(-1.2, 2.75, -4.5), new Vec3d(1.2, 2.75, -4.5), new Vec3d(0, 1.5, 4.4)};
	private static final Vec3d[] PAIR = {new Vec3d(0, .5, -.95), new Vec3d(0, .5, -.05), new Vec3d(0, .5, .95)};
	public final boolean ship;
	private final SimpleInventory hold;
	private boolean ahead;

	Vessel(EntityType<Vessel> type, World world, boolean ship) { super(type, world, () -> Registries.ITEM.get(Arachnophobia.id(ship ? "ship" : "sailboat"))); this.ship = ship; hold = new SimpleInventory(ship ? 54 : 9) { @Override public boolean canPlayerUse(PlayerEntity p) { return !isRemoved() && p.squaredDistanceTo(Vessel.this) < 100; } }; dataTracker.set(HULL, whole()); }

	static void register() {
		for (boolean ship : new boolean[] {false, true}) {
			String n = ship ? "ship" : "sailboat"; RegistryKey<EntityType<?>> key = RegistryKey.of(RegistryKeys.ENTITY_TYPE, Arachnophobia.id(n));
			EntityType<Vessel> t = Registry.register(Registries.ENTITY_TYPE, key, EntityType.Builder.<Vessel>create((e, w) -> new Vessel(e, w, ship), SpawnGroup.MISC).dropsNothing().dimensions(ship ? 4.4f : 1.6f, ship ? 1.5f : .5625f).eyeHeight(.5f).maxTrackingRange(ship ? 16 : 10).build(key)); TYPES.put(n, t);
			Content.item(n, s -> new BoatItem(t, s), new Item.Settings().maxCount(1).rarity(ship ? net.minecraft.util.Rarity.EPIC : net.minecraft.util.Rarity.UNCOMMON));
		}
		RegistryKey<EntityType<?>> key = RegistryKey.of(RegistryKeys.ENTITY_TYPE, Arachnophobia.id("cannonball")); BALL = Registry.register(Registries.ENTITY_TYPE, key, EntityType.Builder.<Ball>create(Ball::new, SpawnGroup.MISC).dropsNothing().dimensions(.4f, .4f).maxTrackingRange(8).trackingTickInterval(5).build(key));
		Content.item("cannonball", Shot::new, new Item.Settings().maxCount(64));
	}

	private float whole() { return ship ? 240 : 14; }
	public float hull() { return dataTracker.get(HULL); }
	@Override protected void initDataTracker(DataTracker.Builder b) { super.initDataTracker(b); b.add(HULL, 14f); }
	@Override public int getMaxPassengers() { return ship ? CREW.length : PAIR.length; }
	@Override protected double getPassengerAttachmentY(EntityDimensions d) { return .5; }
	@Override protected Vec3d getPassengerAttachmentPos(Entity e, EntityDimensions d, float scale) { Vec3d[] seats = ship ? CREW : PAIR; return seats[MathHelper.clamp(getPassengerList().indexOf(e), 0, seats.length - 1)].rotateY(-getYaw() * MathHelper.RADIANS_PER_DEGREE); }
	/** Only friends climb aboard by themselves. */
	@Override public boolean isSmallerThanBoat(Entity e) { return super.isSmallerThanBoat(e) && (!ship || e instanceof net.minecraft.entity.Tameable t && t.getOwnerUuid() != null || e instanceof net.minecraft.entity.passive.VillagerEntity); }
	@Override public void setInputs(boolean l, boolean r, boolean f, boolean b) { super.setInputs(l, r, f, b); ahead = f; }

	/** Height of the water at the keel, NaN when aground. */
	private double sea() { BlockPos.Mutable p = new BlockPos.Mutable(MathHelper.floor(getX()), MathHelper.floor(getY() - .3), MathHelper.floor(getZ())); double top = Double.NaN; for (int i = 0; i < 5; i++, p.move(0, 1, 0)) { var f = getWorld().getFluidState(p); if (!f.isIn(FluidTags.WATER)) { if (i == 0) continue; break; } top = p.getY() + f.getHeight(getWorld(), p); } return top; }

	@Override
	public void tick() {
		super.tick(); double sea = sea(); boolean wet = !Double.isNaN(sea);
		if (isLogicalSideForUpdatingMovement() && wet) {
			Vec3d v = getVelocity(); if (ship) v = new Vec3d(v.x, MathHelper.clamp((sea - .9 - getY()) * .25, -.25, .3), v.z); // deeper than the game lets a boat sit
			if (ahead && getControllingPassenger() instanceof PlayerEntity) v = v.add(getRotationVector(0, getYaw()).multiply(ship ? .034 : .026)); setVelocity(v);
		}
		if (getWorld().isClient && wet) {
			double go = Math.hypot(getX() - prevX, getZ() - prevZ); if (go < .12) return; Vec3d a = getRotationVector(0, getYaw()), s = new Vec3d(-a.z, 0, a.x);
			for (int i = 0; i < (ship ? 10 : 3); i++) { double q = random.nextDouble() * 2 - 1; Vec3d p = getPos().add(a.multiply(ship ? 5 - Math.abs(q) * 3 : 1.4)).add(s.multiply(q * (ship ? 1.9 : .6))); getWorld().addParticle(ParticleTypes.SPLASH, p.x, sea + .1, p.z, a.x * go, .1, a.z * go); if (i % 3 == 0) { Vec3d b = getPos().add(a.multiply(ship ? -5.4 : -1.6)).add(s.multiply(q * (ship ? 1.4 : .5))); getWorld().addParticle(ParticleTypes.BUBBLE_POP, b.x, sea + .05, b.z, 0, .02, 0); } }
			if (ship && age % 90 == 0) getWorld().playSound(getX(), getY(), getZ(), SoundEvents.BLOCK_WOOD_STEP, SoundCategory.NEUTRAL, .8f, .4f, false);
		}
	}

	@Override
	public boolean damage(ServerWorld w, DamageSource by, float amount) {
		if (isRemoved() || isAlwaysInvulnerableTo(by) || getPassengerList().contains(by.getAttacker())) return false;
		setDamageWobbleSide(-getDamageWobbleSide()); setDamageWobbleTicks(10); setDamageWobbleStrength(Math.min(ship ? 14 : 30, getDamageWobbleStrength() + amount * 4)); scheduleVelocityUpdate(); dataTracker.set(HULL, hull() - amount);
		w.playSound(null, getBlockPos(), SoundEvents.ENTITY_ZOMBIE_ATTACK_WOODEN_DOOR, SoundCategory.NEUTRAL, .6f, ship ? .6f : 1);
		if (hull() <= 0 || by.getAttacker() instanceof PlayerEntity p && p.isCreative()) { if (by.getAttacker() instanceof PlayerEntity p && p.isCreative()) { spill(w); discard(); } else killAndDropSelf(w, by); }
		return true;
	}
	private void spill(ServerWorld w) { ItemScatterer.spawn(w, this, hold); hold.clear(); }
	@Override public void killAndDropSelf(ServerWorld w, DamageSource by) { spill(w); super.killAndDropSelf(w, by); }

	@Override
	public ActionResult interact(PlayerEntity p, Hand hand) {
		ItemStack s = p.getStackInHand(hand);
		if (s.isIn(ItemTags.PLANKS) && hull() < whole()) { if (getWorld() instanceof ServerWorld w) { dataTracker.set(HULL, Math.min(whole(), hull() + 12)); s.decrementUnlessCreative(1, p); w.playSound(null, getBlockPos(), SoundEvents.BLOCK_WOOD_PLACE, SoundCategory.NEUTRAL, 1, .8f); p.sendMessage(Text.translatable("message.arachnophobia_nightmare.hull", Math.round(hull() / whole() * 100)), true); } return ActionResult.SUCCESS; }
		if (p.shouldCancelInteraction()) {
			if (s.isIn(ItemTags.AXES)) { if (getWorld() instanceof ServerWorld w && !hasPassengers()) { spill(w); dropStack(w, new ItemStack(asItem())); discard(); } return ActionResult.SUCCESS; }
			openInventory(p); return ActionResult.SUCCESS;
		}
		return super.interact(p, hand);
	}
	@Override public void openInventory(PlayerEntity p) { if (!getWorld().isClient) p.openHandledScreen(new SimpleNamedScreenHandlerFactory((id, inv, q) -> new GenericContainerScreenHandler(ship ? ScreenHandlerType.GENERIC_9X6 : ScreenHandlerType.GENERIC_9X1, id, inv, hold, ship ? 6 : 1), getDisplayName())); }

	@Override protected void writeCustomDataToNbt(NbtCompound n) { super.writeCustomDataToNbt(n); n.putFloat("Hull", hull()); Inventories.writeNbt(n, hold.getHeldStacks(), getRegistryManager()); }
	@Override protected void readCustomDataFromNbt(NbtCompound n) { super.readCustomDataFromNbt(n); if (n.contains("Hull")) dataTracker.set(HULL, n.getFloat("Hull")); DefaultedList<ItemStack> l = DefaultedList.ofSize(hold.size(), ItemStack.EMPTY); Inventories.readNbt(n, l, getRegistryManager()); for (int i = 0; i < l.size(); i++) hold.setStack(i, l.get(i)); }

	/** One gun of the side he looks to, or the bow. */
	boolean fire(ServerWorld w, PlayerEntity p) {
		Vec3d look = p.getRotationVec(1), a = getRotationVector(0, getYaw()), s = new Vec3d(-a.z, 0, a.x); double side = look.dotProduct(s); Vec3d from = Math.abs(side) < .35 && look.dotProduct(a) > 0 ? getPos().add(a.multiply(6)).add(0, 2.2, 0) : getPos().add(a.multiply(w.random.nextInt(3) * 1.4 - 1.1)).add(s.multiply(Math.signum(side) * 2.8)).add(0, 1.8, 0);
		Ball b = new Ball(w, p); b.setPosition(from); Vec3d aim = p.getEyePos().add(look.multiply(48)).subtract(from).normalize(); b.setVelocity(aim.x, aim.y + .03, aim.z, 2.4f, .4f); w.spawnEntity(b);
		w.playSound(null, from.x, from.y, from.z, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.PLAYERS, 2.4f, .7f); Vec3d m = from.add(aim); w.spawnParticles(ParticleTypes.LARGE_SMOKE, m.x, m.y, m.z, 26, .3, .3, .3, .06); w.spawnParticles(ParticleTypes.FLAME, m.x, m.y, m.z, 14, .15, .15, .15, .08); setDamageWobbleSide(side > 0 ? 1 : -1); setDamageWobbleTicks(8); setDamageWobbleStrength(6); return true;
	}

	static final class Shot extends Item {
		Shot(Settings s) { super(s); }
		@Override public ActionResult use(World world, PlayerEntity p, Hand hand) {
			if (!(p.getVehicle() instanceof Vessel v) || !v.ship) { if (!world.isClient) p.sendMessage(Text.translatable("message.arachnophobia_nightmare.no_ship"), true); return ActionResult.FAIL; }
			ItemStack s = p.getStackInHand(hand); p.getItemCooldownManager().set(s, 30); if (world instanceof ServerWorld w && v.fire(w, p)) s.decrementUnlessCreative(1, p); return ActionResult.SUCCESS;
		}
	}
	/** Forty to whom it meets, half of it to those beside. It does not harm the ground. */
	public static final class Ball extends ThrownItemEntity {
		public Ball(EntityType<? extends Ball> t, World w) { super(t, w); }
		Ball(World w, LivingEntity by) { super(BALL, by, w, new ItemStack(Registries.ITEM.get(Arachnophobia.id("cannonball")))); }
		@Override protected Item getDefaultItem() { return Registries.ITEM.get(Arachnophobia.id("cannonball")); }
		@Override protected double getGravity() { return .02; }
		@Override protected boolean canHit(Entity e) { return super.canHit(e) && !(getOwner() != null && getOwner().getRootVehicle() == e.getRootVehicle()); }
		@Override protected void onCollision(HitResult hit) {
			super.onCollision(hit); if (!(getWorld() instanceof ServerWorld w)) return; Vec3d c = hit.getPos(); Entity first = hit instanceof net.minecraft.util.hit.EntityHitResult e ? e.getEntity() : null;
			for (LivingEntity e : w.getEntitiesByClass(LivingEntity.class, new net.minecraft.util.math.Box(c, c).expand(3.2), e -> e.isAlive() && canHit(e) && !(e instanceof PlayerEntity && getOwner() instanceof PlayerEntity))) { if (e == getOwner()) continue; e.timeUntilRegen = 0; e.damage(w, getDamageSources().thrown(this, getOwner()), e == first ? 40 : 20); }
			w.spawnParticles(ParticleTypes.EXPLOSION, c.x, c.y, c.z, 4, .8, .5, .8, 0); w.spawnParticles(ParticleTypes.LARGE_SMOKE, c.x, c.y, c.z, 20, .8, .6, .8, .04); w.playSound(null, c.x, c.y, c.z, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.PLAYERS, 1.8f, 1.1f); discard();
		}
	}
}
