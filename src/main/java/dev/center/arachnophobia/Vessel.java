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
	private static final TrackedData<Float> HULL = DataTracker.registerData(Vessel.class, TrackedDataHandlerRegistry.FLOAT), PULL = DataTracker.registerData(Vessel.class, TrackedDataHandlerRegistry.FLOAT);
	/** What the sea has heard of her, and how deep something holds her. */
	final Feuds.Wake wake = new Feuds.Wake(); float pulled;
	/** Where they sit: right, up, ahead. The first one is at the helm. */
	private static final Vec3d[] CREW = {new Vec3d(0, 2.75, -3.95), new Vec3d(-.75, 1.5, 1.4), new Vec3d(.75, 1.5, 1.4), new Vec3d(-.75, 1.5, -1.3), new Vec3d(.75, 1.5, -1.3), new Vec3d(-1.2, 2.75, -4.5), new Vec3d(1.2, 2.75, -4.5), new Vec3d(0, 1.5, 4.4)};
	private static final Vec3d[] PAIR = {new Vec3d(0, .5, -.95), new Vec3d(0, .5, -.05), new Vec3d(0, .5, .95)};
	public final boolean ship;
	private final SimpleInventory hold;
	private static final TrackedData<Integer> FITTED = DataTracker.registerData(Vessel.class, TrackedDataHandlerRegistry.INTEGER);
	/** What can be fitted to a ship, a bit for each. */
	private static final String[] PARTS = {"ship_plating", "ghost_sails"};
	private boolean ahead;

	Vessel(EntityType<? extends Vessel> type, World world, String name) { super(type, world, () -> Registries.ITEM.get(Arachnophobia.id(name.equals("sailboat") ? name : "ship"))); ship = !name.equals("sailboat"); hold = new SimpleInventory(ship ? 54 : 9) { @Override public boolean canPlayerUse(PlayerEntity p) { return !isRemoved() && p.squaredDistanceTo(Vessel.this) < 100; } }; dataTracker.set(HULL, whole()); }

	static void register() {
		for (String n : new String[] {"sailboat", "ship", "ghost_ship"}) {
			boolean ship = !n.equals("sailboat"); RegistryKey<EntityType<?>> key = RegistryKey.of(RegistryKeys.ENTITY_TYPE, Arachnophobia.id(n));
			EntityType<Vessel> t = Registry.register(Registries.ENTITY_TYPE, key, EntityType.Builder.<Vessel>create((e, w) -> n.equals("ghost_ship") ? new GhostShip(e, w) : new Vessel(e, w, n), SpawnGroup.MISC).dropsNothing().dimensions(ship ? 4.4f : 1.6f, ship ? 1.5f : .5625f).eyeHeight(.5f).maxTrackingRange(ship ? 16 : 10).build(key)); TYPES.put(n, t); if (n.equals("ghost_ship")) continue;
			Content.item(n, s -> new BoatItem(t, s), new Item.Settings().maxCount(1).rarity(ship ? net.minecraft.util.Rarity.EPIC : net.minecraft.util.Rarity.UNCOMMON));
		}
		RegistryKey<EntityType<?>> key = RegistryKey.of(RegistryKeys.ENTITY_TYPE, Arachnophobia.id("cannonball")); BALL = Registry.register(Registries.ENTITY_TYPE, key, EntityType.Builder.<Ball>create(Ball::new, SpawnGroup.MISC).dropsNothing().dimensions(.4f, .4f).maxTrackingRange(8).trackingTickInterval(5).build(key));
		for (String n : new String[] {"cannonball", "hot_shot"}) Content.item(n, Shot::new, new Item.Settings().maxCount(64)); Content.item(PARTS[0], Item::new, new Item.Settings().maxCount(1).rarity(net.minecraft.util.Rarity.RARE)); Content.item(PARTS[1], Item::new, new Item.Settings().maxCount(1).rarity(net.minecraft.util.Rarity.EPIC)); GhostShip.begin();
	}

	protected float whole() { return ship ? 240 + (fitted(0) ? 200 : 0) : 14; }
	public boolean fitted(int part) { return (dataTracker.get(FITTED) >> part & 1) != 0; }
	/** How deep she lies. */
	protected double draft() { return .9 + dataTracker.get(PULL); }
	public float hull() { return dataTracker.get(HULL); }
	@Override protected void initDataTracker(DataTracker.Builder b) { super.initDataTracker(b); b.add(HULL, 14f); b.add(PULL, 0f); b.add(FITTED, 0); }
	@Override public int getMaxPassengers() { return ship ? CREW.length : PAIR.length; }
	@Override protected double getPassengerAttachmentY(EntityDimensions d) { return .5; }
	@Override protected Vec3d getPassengerAttachmentPos(Entity e, EntityDimensions d, float scale) { Vec3d[] seats = ship ? CREW : PAIR; return seats[MathHelper.clamp(getPassengerList().indexOf(e), 0, seats.length - 1)].rotateY(-getYaw() * MathHelper.RADIANS_PER_DEGREE); }
	/** Only friends climb aboard by themselves. */
	@Override public boolean isSmallerThanBoat(Entity e) { return super.isSmallerThanBoat(e) && (!ship || e instanceof net.minecraft.entity.Tameable t && t.getOwnerUuid() != null || e instanceof net.minecraft.entity.passive.VillagerEntity); }
	@Override public void setInputs(boolean l, boolean r, boolean f, boolean b) { super.setInputs(l, r, f, b); ahead = f; }

	/** Height of the water at the keel, NaN when aground. */
	protected double surface() { BlockPos.Mutable p = new BlockPos.Mutable(MathHelper.floor(getX()), MathHelper.floor(getY() - .3), MathHelper.floor(getZ())); double top = Double.NaN; for (int i = 0; i < 9; i++, p.move(0, 1, 0)) { var f = getWorld().getFluidState(p); if (!f.isIn(FluidTags.WATER)) { if (i == 0) continue; break; } top = p.getY() + f.getHeight(getWorld(), p); } return top; }

	@Override
	public void tick() {
		super.tick(); double sea = surface(); if (ship && getWorld() instanceof ServerWorld w) { catchShots(w); if (wake.held != null || hasPassengers()) Feuds.sail(w, this, wake, Math.hypot(getX() - prevX, getZ() - prevZ) > .1 ? .065 : 0); else if (pulled > 0) pulled = 0; if (Math.abs(dataTracker.get(PULL) - pulled) > .05f || pulled == 0 && dataTracker.get(PULL) != 0) dataTracker.set(PULL, pulled); } boolean wet = !Double.isNaN(sea);
		if (isLogicalSideForUpdatingMovement() && wet) {
			Vec3d v = getVelocity(); if (ship) v = new Vec3d(v.x, MathHelper.clamp((sea - draft() - getY()) * .25, -.25, .3), v.z); // deeper than the game lets a boat sit
			if (ahead && getControllingPassenger() instanceof PlayerEntity) v = v.add(getRotationVector(0, getYaw()).multiply(ship ? fitted(1) ? .05 : .034 : .026)); setVelocity(v);
		}
		if (getWorld().isClient && wet) {
			double go = Math.hypot(getX() - prevX, getZ() - prevZ); if (go < .12) return; Vec3d a = getRotationVector(0, getYaw()), s = new Vec3d(-a.z, 0, a.x);
			for (int i = 0; i < (ship ? 10 : 3); i++) { double q = random.nextDouble() * 2 - 1; Vec3d p = getPos().add(a.multiply(ship ? 5 - Math.abs(q) * 3 : 1.4)).add(s.multiply(q * (ship ? 1.9 : .6))); getWorld().addParticle(ParticleTypes.SPLASH, p.x, sea + .1, p.z, a.x * go, .1, a.z * go); if (i % 3 == 0) { Vec3d b = getPos().add(a.multiply(ship ? -5.4 : -1.6)).add(s.multiply(q * (ship ? 1.4 : .5))); getWorld().addParticle(ParticleTypes.BUBBLE_POP, b.x, sea + .05, b.z, 0, .02, 0); } }
			if (this instanceof GhostShip) for (int i = 0; i < 3; i++) getWorld().addParticle(i == 0 ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.WHITE_SMOKE, getParticleX(1.4), sea + random.nextDouble() * (i == 0 ? 6 : 1), getParticleZ(1.4), 0, .01, 0);
			if (ship && age % 90 == 0) getWorld().playSound(getX(), getY(), getZ(), SoundEvents.BLOCK_WOOD_STEP, SoundCategory.NEUTRAL, .8f, .4f, false);
		}
	}

	@Override
	public boolean damage(ServerWorld w, DamageSource by, float amount) {
		if (isRemoved() || isAlwaysInvulnerableTo(by) || getPassengerList().contains(by.getAttacker())) return false;
		strike(w, amount);
		if (hull() <= 0 || by.getAttacker() instanceof PlayerEntity p && p.isCreative()) { if (by.getAttacker() instanceof PlayerEntity p && p.isCreative()) { spill(w); discard(); } else killAndDropSelf(w, by); }
		return true;
	}
	void hurt(ServerWorld w, float amount) { strike(w, amount); if (hull() <= 0) killAndDropSelf(w, w.getDamageSources().generic()); }
	/** The hull after the blow. */
	protected float strike(ServerWorld w, float amount) {
		setDamageWobbleSide(-getDamageWobbleSide()); setDamageWobbleTicks(10); setDamageWobbleStrength(Math.min(ship ? 14 : 30, getDamageWobbleStrength() + amount * 4)); scheduleVelocityUpdate(); dataTracker.set(HULL, hull() - amount);
		w.playSound(null, getBlockPos(), SoundEvents.ENTITY_ZOMBIE_ATTACK_WOODEN_DOOR, SoundCategory.NEUTRAL, .6f, ship ? .6f : 1); return hull();
	}
	/** The game thinks a ship is as long as it is wide: whatever flies through the bow or the stern is stopped here. */
	private void catchShots(ServerWorld w) {
		Vec3d a = getRotationVector(0, getYaw()); for (Ball b : w.getEntitiesByClass(Ball.class, getBoundingBox().expand(4, 2.5, 4), b -> !b.isRemoved() && b.age > 1 && (b.getOwner() == null || b.getOwner().getRootVehicle() != this))) {
			Vec3d d = b.getPos().subtract(getPos()); if (Math.abs(d.x * a.x + d.z * a.z) < 5.8 && Math.abs(d.x * a.z - d.z * a.x) < 2.3 && d.y > -.4 && d.y < 3.4) b.onCollision(new net.minecraft.util.hit.EntityHitResult(this, b.getPos()));
		}
	}
	private void spill(ServerWorld w) { ItemScatterer.spawn(w, this, hold); hold.clear(); for (int i = 0; i < PARTS.length; i++) if (fitted(i)) dropStack(w, new ItemStack(Registries.ITEM.get(Arachnophobia.id(PARTS[i])))); dataTracker.set(FITTED, 0); }
	@Override public void killAndDropSelf(ServerWorld w, DamageSource by) { spill(w); super.killAndDropSelf(w, by); }

	@Override
	public ActionResult interact(PlayerEntity p, Hand hand) {
		ItemStack s = p.getStackInHand(hand);
		if (s.isIn(ItemTags.PLANKS) && hull() < whole()) { if (getWorld() instanceof ServerWorld w) { dataTracker.set(HULL, Math.min(whole(), hull() + 12)); s.decrementUnlessCreative(1, p); w.playSound(null, getBlockPos(), SoundEvents.BLOCK_WOOD_PLACE, SoundCategory.NEUTRAL, 1, .8f); p.sendMessage(Text.translatable("message.arachnophobia_nightmare.hull", Math.round(hull() / whole() * 100)), true); } return ActionResult.SUCCESS; }
		for (int i = 0; ship && i < PARTS.length; i++) if (s.isOf(Registries.ITEM.get(Arachnophobia.id(PARTS[i])))) {
			if (fitted(i)) return ActionResult.FAIL; if (getWorld() instanceof ServerWorld w) { dataTracker.set(FITTED, dataTracker.get(FITTED) | 1 << i); if (i == 0) dataTracker.set(HULL, hull() + 200); s.decrementUnlessCreative(1, p); w.playSound(null, getBlockPos(), i == 0 ? SoundEvents.BLOCK_ANVIL_USE : SoundEvents.BLOCK_WOOL_PLACE, SoundCategory.NEUTRAL, 1, .7f); } return ActionResult.SUCCESS;
		}
		if (p.shouldCancelInteraction()) {
			if (s.isIn(ItemTags.AXES)) { if (getWorld() instanceof ServerWorld w && !hasPassengers()) { spill(w); dropStack(w, new ItemStack(asItem())); discard(); } return ActionResult.SUCCESS; }
			openInventory(p); return ActionResult.SUCCESS;
		}
		return super.interact(p, hand);
	}
	@Override public void openInventory(PlayerEntity p) { if (!getWorld().isClient) p.openHandledScreen(new SimpleNamedScreenHandlerFactory((id, inv, q) -> new GenericContainerScreenHandler(ship ? ScreenHandlerType.GENERIC_9X6 : ScreenHandlerType.GENERIC_9X1, id, inv, hold, ship ? 6 : 1), getDisplayName())); }

	@Override protected void writeCustomDataToNbt(NbtCompound n) { super.writeCustomDataToNbt(n); n.putFloat("Hull", hull()); n.putInt("Fitted", dataTracker.get(FITTED)); Inventories.writeNbt(n, hold.getHeldStacks(), getRegistryManager()); }
	@Override protected void readCustomDataFromNbt(NbtCompound n) { super.readCustomDataFromNbt(n); dataTracker.set(FITTED, n.getInt("Fitted")); if (n.contains("Hull")) dataTracker.set(HULL, n.getFloat("Hull")); DefaultedList<ItemStack> l = DefaultedList.ofSize(hold.size(), ItemStack.EMPTY); Inventories.readNbt(n, l, getRegistryManager()); for (int i = 0; i < l.size(); i++) hold.setStack(i, l.get(i)); }

	/** One gun of the side he looks to, or the bow. */
	void fire(ServerWorld w, PlayerEntity p, boolean hot) {
		Vec3d look = p.getRotationVec(1), a = getRotationVector(0, getYaw()), s = new Vec3d(-a.z, 0, a.x); double side = look.dotProduct(s); Vec3d from = Math.abs(side) < .35 && look.dotProduct(a) > 0 ? getPos().add(a.multiply(6)).add(0, 2.2, 0) : getPos().add(a.multiply(w.random.nextInt(3) * 1.4 - 1.1)).add(s.multiply(Math.signum(side) * 2.8)).add(0, 1.8, 0);
		Vec3d aim = p.getEyePos().add(look.multiply(48)).subtract(from).normalize(); flash(w, from, aim, side); launch(w, p, from, aim.add(0, .03, 0), 2.4f, .4f, 40, hot);
	}
	protected void flash(ServerWorld w, Vec3d from, Vec3d aim, double side) {
		w.playSound(null, from.x, from.y, from.z, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.PLAYERS, 2.4f, .7f); Vec3d m = from.add(aim); w.spawnParticles(ParticleTypes.LARGE_SMOKE, m.x, m.y, m.z, 26, .3, .3, .3, .06); w.spawnParticles(ParticleTypes.FLAME, m.x, m.y, m.z, 14, .15, .15, .15, .08); setDamageWobbleSide(side > 0 ? 1 : -1); setDamageWobbleTicks(8); setDamageWobbleStrength(6);
	}
	protected static void launch(ServerWorld w, Entity by, Vec3d from, Vec3d aim, float speed, float spread, float power, boolean hot) { if (by != null && by.getRootVehicle() instanceof Vessel v && v.ship) v.wake.noise += 45; Ball b = new Ball(BALL, w); b.setOwner(by); b.power = power; if (hot) b.setOnFireFor(30); b.setPosition(from); b.setVelocity(aim.x, aim.y, aim.z, speed, spread); w.spawnEntity(b); }

	static final class Shot extends Item {
		Shot(Settings s) { super(s); }
		@Override public ActionResult use(World world, PlayerEntity p, Hand hand) {
			if (!(p.getVehicle() instanceof Vessel v) || !v.ship) { if (!world.isClient) p.sendMessage(Text.translatable("message.arachnophobia_nightmare.no_ship"), true); return ActionResult.FAIL; }
			ItemStack s = p.getStackInHand(hand); p.getItemCooldownManager().set(s, 30); if (world instanceof ServerWorld w) { v.fire(w, p, s.isOf(Registries.ITEM.get(Arachnophobia.id("hot_shot")))); s.decrementUnlessCreative(1, p); } return ActionResult.SUCCESS;
		}
	}
	/** All of it to whom it meets, half of it to those beside. It does not harm the ground. */
	public static final class Ball extends ThrownItemEntity {
		public Ball(EntityType<? extends Ball> t, World w) { super(t, w); }
		private float power = 40;
		/** Everybody but his own people. */
		private boolean foe(Entity e) { return getOwner() instanceof GhostShip ? !GhostShip.crew(e) && !(e instanceof GhostShip) : !(e instanceof PlayerEntity) && (!(e instanceof Vessel) || e instanceof GhostShip); }
		@Override protected Item getDefaultItem() { return Registries.ITEM.get(Arachnophobia.id("cannonball")); }
		@Override protected double getGravity() { return .02; }
		@Override protected boolean canHit(Entity e) { return super.canHit(e) && !(getOwner() != null && getOwner().getRootVehicle() == e.getRootVehicle()); }
		@Override protected void onCollision(HitResult hit) {
			super.onCollision(hit); if (!(getWorld() instanceof ServerWorld w)) return; Vec3d c = hit.getPos(); Entity first = hit instanceof net.minecraft.util.hit.EntityHitResult e ? e.getEntity() : null;
			for (Entity e : w.getOtherEntities(this, new net.minecraft.util.math.Box(c, c).expand(3.2), e -> (e instanceof LivingEntity || e == first && e instanceof Vessel) && e.isAlive() && e != getOwner() && canHit(e) && foe(e))) { e.timeUntilRegen = 0; e.damage(w, getDamageSources().thrown(this, getOwner()), (e == first ? power : power / 2) * (isOnFire() ? 1.35f : 1)); if (isOnFire() && !(e instanceof Vessel)) e.setOnFireFor(6); }
			w.spawnParticles(ParticleTypes.EXPLOSION, c.x, c.y, c.z, 4, .8, .5, .8, 0); w.spawnParticles(ParticleTypes.LARGE_SMOKE, c.x, c.y, c.z, 20, .8, .6, .8, .04); w.playSound(null, c.x, c.y, c.z, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.PLAYERS, 1.8f, 1.1f); discard();
		}
	}
}
