package dev.center.arachnophobia;

import java.util.List;

import dev.center.arachnophobia.Kind.Habitat;
import dev.center.arachnophobia.Kind.Skill;
import dev.center.arachnophobia.Kind.Tier;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.PounceAtTargetGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.SpiderEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameRules;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;

/** One class for every arachnid; {@link Kind} decides stats, habitat and attacks. */
public class SpiderMob extends SpiderEntity implements Combat.Limbed, Plague.Host, Tamed, Instinct.Narrow, net.minecraft.entity.JumpingMount {
	/** Entity status bytes, server to client. */
	public static final byte ATTACK = 100, FUSE = 101, FUSE_STOP = 102, WAKE = 103, SKILL = 110;
	public static final int DEATH_TICKS = 40, FUSE_TICKS = 36, WAKE_TICKS = 90;
	private static final TrackedData<Boolean> DORMANT = DataTracker.registerData(SpiderMob.class, TrackedDataHandlerRegistry.BOOLEAN);

	public final Kind kind;
	/** Client only: gait and pose solver owned by the renderer. */
	public Object clientAnim, farBones; public float farAge;
	/** Client only: entity age when the last attack, fuse, skill or awakening began. */
	public int attackAge = -1000, fuseAge = -1, skillAge = -1000, wakeAge = -1000;
	public Skill clientSkill;

	private final ServerBossBar bossBar;
	private int fuse = -1, roarCooldown, strikeCooldown, wake = -1, skillCooldown = 60, skillTick = -1, skillIndex, stuck;
	private Skill skill;
	private Vec3d mark = Vec3d.ZERO, hover = Vec3d.ZERO;
	/** The last boss only: 0, 1, 2 and how long the change between them still lasts. */
	private int phase = -1, shifting;
	private final java.util.List<Vec3d> marks = new java.util.ArrayList<>();
	private static final Skill[][] VOID = {{Skill.RAIN, Skill.SLAM, Skill.WEB, Skill.BLINK}, {Skill.NOVA, Skill.RIFT, Skill.PULL, Skill.RAIN, Skill.SLAM}, {Skill.ECLIPSE, Skill.RIFT, Skill.NOVA, Skill.BLINK, Skill.RAIN}};
	private final Instinct mind = new Instinct(this);
	/** Client, for actors that only exist on one screen: no ground to feel, hanging head down, height of the thread. */
	public boolean stage, actor; public float poseHang, poseThread = Float.NaN;
	/** Client: ages when it was wounded, sung to sleep, drawn, heard; ticks since it left the ground. */
	public int woundAge = -1, lullAge = -1, seenAge = -100, stepAge = -100, offGround;
	private double trodden;
	/** Client: which of the three blows is next. */
	public int strikes;
	private int narrow, waiting, phantom = -1;
	/** In the middle of something the hunt must not interrupt. */
	boolean busy() { return skill != null || hangs() || wake >= 0; }

	// ---- through a gap: legs folded, shell pressed flat

	public boolean isTight() { return dataTracker.get(TIGHT); }
	@Override public void relax() { narrow = 0; }
	@Override public void keepNarrow() { if (isTight()) narrow = Math.max(narrow, 36); }
	@Override
	public boolean narrow() {
		if (kind.width <= .95f && kind.height <= .95f || kind.tier == Tier.COLOSSAL || kind.habitat != Habitat.GROUND || isTight() || isDormant() || hasPassengers()) return false;
		dataTracker.set(TIGHT, true); narrow = 50; getNavigation().stop();
		playSound(Arachnophobia.sound("h_creak"), .4f, 1.7f);
		return true;
	}
	private int slip, walled; private Vec3d lastSpot = Vec3d.ZERO;
	/** Falls off the wall and stays off it for a while. */
	void letGo(int ticks) { slip = ticks; setClimbingWall(false); }
	boolean canClimb() { return slip <= 0 && kind.habitat == Habitat.GROUND && kind.tier != Tier.COLOSSAL; }
	private int hold;
	/** The hunt asks for the wall; brushing past one on the way to a door is not a reason to go up. */
	void grip() { hold = 3; }
	private boolean mayClimb() { return slip <= 0 && (hold > 0 || getTarget() == null || hasPassengers()); }
	@Override public void setClimbingWall(boolean on) { super.setClimbingWall(on && mayClimb()); }
	@Override public boolean isClimbing() { return !(hasPassengers() && isTame()) && super.isClimbing() && (getWorld().isClient || mayClimb()); }
	/** Finds its way like everybody else; when to climb is decided by the hunt, not by the nearest wall. */
	@Override protected net.minecraft.entity.ai.pathing.EntityNavigation createNavigation(World world) { return new Instinct.Paths(this, world); }
	private void tickTight() {
		if (slip > 0) slip--;
		if (hold > 0) hold--;
		if (!isTight() || --narrow > 0) return;
		Box full = getType().getDimensions().getBoxAt(getPos().add(0, .02, 0));
		if (getWorld().isSpaceEmpty(this, full)) { dataTracker.set(TIGHT, false); narrow = 0; } else narrow = 12;
	}
	@Override
	public net.minecraft.entity.EntityDimensions getBaseDimensions(net.minecraft.entity.EntityPose pose) {
		net.minecraft.entity.EntityDimensions d = super.getBaseDimensions(pose);
		if (kind == null || !isTight()) return d;
		boolean big = kind.width > 2.3f;
		return net.minecraft.entity.EntityDimensions.changing(big ? kind.width * .55f : .9f, Math.min(kind.height, big ? 1.9f : .95f));
	}
	@Override public void onTrackedDataSet(TrackedData<?> data) { super.onTrackedDataSet(data); if (TIGHT.equals(data)) calculateDimensions(); }

	// ---- down from the ceiling on a thread

	public boolean hangs() { return !Float.isNaN(dataTracker.get(THREAD)); }
	public float anchor() { return dataTracker.get(THREAD); }
	/** Glued to the ceiling at this height; will come down without a sound. */
	public void hang(float ceiling) { dataTracker.set(THREAD, ceiling); setNoGravity(true); waiting = 0; }
	private void drop(LivingEntity t) {
		dataTracker.set(THREAD, Float.NaN); setNoGravity(false); fallDistance = 0;
		if (t == null) return;
		setTarget(t); Vec3d d = t.getEyePos().subtract(getPos()); setVelocity(d.x * .16, Math.min(0, d.y * .12), d.z * .16); velocityModified = true;
		playSound(Arachnophobia.sound(kind.voice().equals("small") ? "small_attack" : "haunt_attack"), 1.2f, tone());
	}
	private boolean tickThread(ServerWorld world) {
		if (!hangs()) return false;
		getNavigation().stop(); setTarget(null);
		PlayerEntity p = world.getClosestPlayer(getX(), getY(), getZ(), 14, e -> e instanceof PlayerEntity q && !q.isCreative() && !q.isSpectator());
		double floor = 0; while (floor < 14 && world.getBlockState(BlockPos.ofFloored(getX(), getY() - floor, getZ())).getCollisionShape(world, BlockPos.ofFloored(getX(), getY() - floor, getZ())).isEmpty()) floor += 1;
		if (p == null && isPersistent()) { setVelocity(0, 0, 0); return true; }
		double low = p != null ? Math.max(p.getEyeY() + .9 - getY(), 2.4 - floor) : 2.6 - floor;
		setVelocity(0, low < -.1 ? Math.max(-.11, low * .06) : 0, 0);
		setYaw(getYaw() + (float) Math.sin(age * .05) * 1.4f); bodyYaw = headYaw = getYaw();
		if (++waiting % 45 == 1) playSound(Arachnophobia.sound("thread"), .35f, 1.2f);
		if (p != null) {
			double flat = Math.hypot(p.getX() - getX(), p.getZ() - getZ());
			if (flat < 2.1 && Math.abs(getY() - p.getEyeY()) < 4.5 || waiting > 30 && flat < 6 && isWatchedBy(p) && p.getRotationVec(1).dotProduct(getPos().subtract(p.getEyePos()).normalize()) > .93) { if (p instanceof ServerPlayerEntity sp) Fear.add(sp, -.05f); drop(p); return false; }
		}
		if (hurtTime > 0) { drop(getAttacker()); return false; }
		if (waiting > 20 * 60 && !isPersistent() || anchor() - getY() > 16) discard();
		return true;
	}

	private int lulled;
	/** Sung to sleep for a while; a blow wakes it. */
	void lull(int ticks) { lulled = ticks; setTarget(null); dataTracker.set(FLAGS, (byte) (dataTracker.get(FLAGS) | 4)); }
	public boolean isLulled() { return (dataTracker.get(FLAGS) & 4) != 0; }
	private boolean tickLull() {
		if (!isLulled()) return false;
		if (--lulled <= 0 || hurtTime > 0) { dataTracker.set(FLAGS, (byte) (dataTracker.get(FLAGS) & ~4)); return false; }
		getNavigation().stop(); setTarget(null); setVelocity(getVelocity().multiply(.5, 1, .5));
		return true;
	}

	/** A shape at the edge of sight. Look at it and it was never there. */
	void phantom() { phantom = 0; setAiDisabled(true); setSilent(true); setInvulnerable(true); }

	private Skill[] arsenal() { Shed g; return kind == Kind.VOIDMOTHER ? VOID[Math.max(0, phase)] : (broken() & Brute.ARM) != 0 && (g = SHED.get(kind)) != null ? java.util.Arrays.stream(kind.skills).filter(s -> s != g.without).toArray(Skill[]::new) : kind.skills; }

	// ---- what the great ones can lose besides their legs, see Brute.WORN
	private record Shed(java.util.List<String> plate, java.util.List<String> arm, Skill without) { }
	private static final java.util.Map<Kind, Shed> SHED = new java.util.EnumMap<>(Kind.class);
	private static void shed(Kind k, String plate, String arm, Skill without) { SHED.put(k, new Shed(java.util.List.of(plate.split(" ")), arm.isEmpty() ? java.util.List.of() : java.util.List.of(arm.split(" ")), without)); }
	static {
		shed(Kind.COLOSSUS, "shL shR tree", "", null); shed(Kind.REAPER, "cp0 cp1 cp2 cp3 cp4", "scL scR", Skill.LEAP); shed(Kind.THOUSAND, "lidu lidd", "st0 st1 st2", Skill.ROAR); shed(Kind.HIVE, "dr0 dr1 dr2 dr3 dr4 dr5", "jawL jawR", Skill.VENOM);
		shed(Kind.SKULLBACK, "sk cn0 cn1 cn2 mv0 mv1", "clawR", Skill.CHARGE); shed(Kind.BROODMOTHER, "spnL spnR ka kb kc kd ke", "eg0 eg1 eg2 eg3", Skill.BROOD); shed(Kind.TWIN, "hrLa hrLb hrRa hrRb", "hdR", Skill.VENOM); shed(Kind.ABYSS, "mnL mnR", "th0 th1 th2 th3", Skill.PULL);
		shed(Kind.BONEKING, "shield pdL pdR", "sword", Skill.SLAM); shed(Kind.LEVIATHAN, "hnL hnR", "lure", Skill.PULL); shed(Kind.SLEEPER, "cy0 cy1 cy2 cy3 cy4", "", null); shed(Kind.VOIDMOTHER, "halo", "", null); shed(Kind.EMPEROR, "phL phR", "sting", Skill.VENOM);
		shed(Kind.ANTQUEEN, "wgL wgR", "jawL jawR", Skill.CHARGE); shed(Kind.MANTISDRAGON, "dhL dhR", "wingL wingR hwL hwR", Skill.LEAP); shed(Kind.SCOLOMOTHER, "cr0 cr1 cr2 cr3 cr4", "eg0 eg1 eg2 eg3", Skill.BROOD); shed(Kind.SERPENTMOTHER, "eaL eaR hqL hqR", "sn0 sn1", Skill.VENOM);
	}
	public static java.util.List<java.util.List<String>> comesOff(Kind k) { Shed g = SHED.get(k); return g == null ? java.util.List.of() : java.util.List.of(g.plate, g.arm); }
	/** As in Brute: 1 the armour, 2 what it fights with. They live in the upper bits of the flags. */
	public int broken() { return dataTracker.get(FLAGS) >> 4 & 3; }
	private float plate, grip; private boolean desperate;
	private void bear() {
		Brute.put(this, net.minecraft.entity.attribute.EntityAttributes.ARMOR, (broken() & Brute.PLATE) != 0 ? -.85 : 0); Brute.put(this, net.minecraft.entity.attribute.EntityAttributes.MOVEMENT_SPEED, ((broken() & Brute.PLATE) != 0 ? .12 : 0) + (desperate ? .12 : 0)); Brute.put(this, net.minecraft.entity.attribute.EntityAttributes.ATTACK_DAMAGE, (broken() & Brute.ARM) != 0 ? -.25 : 0);
	}
	void smash(ServerWorld w, int what) { dataTracker.set(FLAGS, (byte) (dataTracker.get(FLAGS) | what << 4)); bear(); end(); skillCooldown = Math.max(skillCooldown, 50); shake(w, .8f); Brute.shatter(this, w, what, Fx.GOLD); }
	@Override protected void applyDamage(ServerWorld w, DamageSource source, float amount) {
		float had = getHealth(); super.applyDamage(w, source, amount); float lost = had - getHealth(); Shed g = SHED.get(kind); if (lost <= 0 || g == null || !isAlive() || isTame() || !(source.getAttacker() instanceof LivingEntity by)) return;
		if (by.getMainHandStack().getItem() instanceof net.minecraft.item.AxeItem) lost *= 1.6f; if (by instanceof PlayerEntity p && Vigor.heavy(p)) lost *= 1.5f;
		if (!g.arm.isEmpty() && (broken() & Brute.ARM) == 0 && skill != null && skillTick <= skill.warn) { grip += lost; if (grip > getMaxHealth() * .07f) smash(w, Brute.ARM); }
		else if ((broken() & Brute.PLATE) == 0) { plate += lost; if (plate > getMaxHealth() * .24f) smash(w, Brute.PLATE); }
	}
	/** The last fifth. The Mother has three faces of her own. */
	private void despair(ServerWorld w) {
		if (desperate || !kind.boss || kind == Kind.VOIDMOTHER || getHealth() >= getMaxHealth() * .22f) return;
		desperate = true; bear(); end(); skillCooldown = 20; w.sendEntityStatus(this, (byte) (SKILL + Skill.ROAR.ordinal())); playSound(roar(), 5f, .6f); shake(w, 1.4f); for (LivingEntity e : prey(w, 9)) push(e, 1.1);
		for (ServerPlayerEntity p : w.getPlayers(p -> p.squaredDistanceTo(this) < 1600)) p.sendMessage(net.minecraft.text.Text.translatable("say.arachnophobia_nightmare.desperate", getDisplayName()).formatted(net.minecraft.util.Formatting.DARK_RED), true);
	}

	public SpiderMob(EntityType<? extends SpiderMob> type, World world, Kind kind) {
		super(type, world);
		this.kind = kind;
		this.bossBar = kind.boss ? new ServerBossBar(getDisplayName(), BossBar.Color.RED, BossBar.Style.PROGRESS) : null;
		this.experiencePoints = switch (kind.tier) { case COLOSSAL -> 600; case BOSS -> 200; case MINI -> 60; default -> kind == Kind.SPIDERLING ? 1 : 8; };
		if (kind.habitat == Habitat.AIR) setNoGravity(true);
		if (!world.isClient) addGoals();
	}

	@Override protected void initGoals() { } // kind is not known yet while the super constructor runs
	@Override protected void initDataTracker(DataTracker.Builder builder) { super.initDataTracker(builder); builder.add(DORMANT, false); builder.add(OWNER, java.util.Optional.empty()); builder.add(FLAGS, (byte) 0); builder.add(THREAD, Float.NaN); builder.add(TIGHT, false); builder.add(LOST, 0); }
	@Override public void writeCustomDataToNbt(NbtCompound nbt) { super.writeCustomDataToNbt(nbt); nbt.putBoolean("Dormant", isDormant()); if (lost() != 0) nbt.putInt("Lost", lost()); if (owner() != null) nbt.putUuid("Owner", owner()); nbt.putByte("Flags", dataTracker.get(FLAGS)); if (hangs()) nbt.putFloat("Thread", anchor()); }
	@Override public void readCustomDataFromNbt(NbtCompound nbt) { super.readCustomDataFromNbt(nbt); setDormant(nbt.getBoolean("Dormant")); if (nbt.contains("Lost") && pairs() != null) { lose(nbt.getInt("Lost")); Combat.limp(this, this); } dataTracker.set(FLAGS, nbt.getByte("Flags")); bear(); if (nbt.contains("Thread")) hang(nbt.getFloat("Thread")); if (nbt.containsUuid("Owner")) { dataTracker.set(OWNER, java.util.Optional.of(nbt.getUuid("Owner"))); settle(); } }

	// ---- hatched from a lullaby egg: a spider that knows its owner

	private static final TrackedData<java.util.Optional<java.util.UUID>> OWNER = DataTracker.registerData(SpiderMob.class, TrackedDataHandlerRegistry.OPTIONAL_UUID);
	private static final TrackedData<Byte> FLAGS = DataTracker.registerData(SpiderMob.class, TrackedDataHandlerRegistry.BYTE);
	/** Height of the ceiling the thread is glued to, NaN: walks like everybody else. */
	private static final TrackedData<Float> THREAD = DataTracker.registerData(SpiderMob.class, TrackedDataHandlerRegistry.FLOAT);
	private static final TrackedData<Boolean> TIGHT = DataTracker.registerData(SpiderMob.class, TrackedDataHandlerRegistry.BOOLEAN);
	private static final TrackedData<Integer> LOST = DataTracker.registerData(SpiderMob.class, TrackedDataHandlerRegistry.INTEGER);
	private final float[] wounds = new float[16];
	@Override public boolean sick() { return (dataTracker.get(FLAGS) & 8) != 0; }
	@Override public void sicken() { if (sick()) return; dataTracker.set(FLAGS, (byte) (dataTracker.get(FLAGS) | 8)); Plague.strengthen(this); setHealth(getMaxHealth()); }
	@Override public int lost() { return dataTracker.get(LOST); }
	@Override public void lose(int mask) { dataTracker.set(LOST, mask); }
	private static final float[] THREE = {40, 88, 142}, FOUR = {36, 72, 108, 144}, TWO = {52, 134};
	/** As many pairs as the body in tools/kin20.py stands on; null: no legs, or none that come off. */
	@Override public float[] pairs() {
		return kind.centipede() ? null : switch (kind) { case COLOSSUS, REAPER, LEVIATHAN, SLEEPER, TWIN -> null; case BONEKING, MANTIS, ORCHIDMANTIS, GHOSTMANTIS, MANTISDRAGON -> TWO; case BROODMOTHER, THOUSAND, EMPEROR, STINGER -> FOUR; default -> THREE; };
	}
	@Override public int arms() { return 0; }
	@Override public float[] wounds() { return wounds; }
	@Override public int regrows() { return isDormant() ? 0 : switch (kind) { case ALBINO, SHELLSPIDER, REDRUMP, TARANTULA -> 260; case CRYSTAL, WEAVER, GOLDORB -> 200; case BROODMOTHER, ANTQUEEN, TWIN, MANTISDRAGON -> 320; case VOIDMOTHER, ABYSS -> 220; default -> isTame() ? 400 : 0; }; }
	private float charge;
	@Override public java.util.UUID owner() { return dataTracker.get(OWNER).orElse(null); }
	public boolean isTame() { return owner() != null; }
	@Override public boolean stays() { return (dataTracker.get(FLAGS) & 1) != 0; }
	@Override public void stay(boolean on) { byte b = dataTracker.get(FLAGS); dataTracker.set(FLAGS, (byte) (on ? b | 1 : b & ~1)); if (on) { getNavigation().stop(); setTarget(null); } }
	/** Called out of the ground for a while. */
	void serve(PlayerEntity p, int ticks) { tame(p); addCommandTag("a_legion"); }
	public void tame(PlayerEntity p) { dataTracker.set(OWNER, java.util.Optional.of(p.getUuid())); settle(); if (getWorld() instanceof ServerWorld w) Hardship.apply(this, w); }
	private void settle() {
		setPersistent();
		if (getWorld().isClient) return;
		goalSelector.clear(g -> true); targetSelector.clear(g -> true); setTarget(null);
		goalSelector.add(0, new SwimGoal(this)); goalSelector.add(1, new Wait(this)); goalSelector.add(3, new Instinct.Hunt(this, 1.2)); goalSelector.add(5, new Follow(this, 1.15)); goalSelector.add(6, new WanderAroundFarGoal(this, .6, .001f)); goalSelector.add(7, new LookAtEntityGoal(this, PlayerEntity.class, 12f)); goalSelector.add(7, new LookAroundGoal(this));
		targetSelector.add(1, new Guard(this));
		var hp = getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.MAX_HEALTH); if (hp != null && hp.getBaseValue() < 80) { hp.setBaseValue(80); setHealth(80); }
		var step = getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.STEP_HEIGHT); if (step != null && step.getBaseValue() < 1.2) step.setBaseValue(1.2);
	}
	@Override public boolean canTarget(LivingEntity t) { return (!isTame() || !t.getUuid().equals(owner())) && !Tasks.spares(this, t) && super.canTarget(t); }
	@Override protected boolean isDisallowedInPeaceful() { return !isTame() && super.isDisallowedInPeaceful(); }
	@Override
	protected net.minecraft.util.ActionResult interactMob(PlayerEntity player, net.minecraft.util.Hand hand) {
		if (hand != net.minecraft.util.Hand.MAIN_HAND || !player.getUuid().equals(owner())) return super.interactMob(player, hand);
		net.minecraft.item.ItemStack s = player.getStackInHand(hand);
		if (s.isIn(net.minecraft.registry.tag.ItemTags.MEAT) && getHealth() < getMaxHealth()) { if (getWorld() instanceof ServerWorld w) { s.decrementUnlessCreative(1, player); heal(10); w.spawnParticles(ParticleTypes.HEART, getX(), getBodyY(1), getZ(), 3, .4, .2, .4, 0); } return net.minecraft.util.ActionResult.SUCCESS; }
		if (player.isSneaking()) { if (!getWorld().isClient) { stay(!stays()); player.sendMessage(net.minecraft.text.Text.translatable(stays() ? "message.arachnophobia_nightmare.waits" : "message.arachnophobia_nightmare.follows", getName()), true); } return net.minecraft.util.ActionResult.SUCCESS; }
		if (!hasPassengers()) { if (!getWorld().isClient) { stay(false); setTarget(null); player.setYaw(getYaw()); player.startRiding(this); } return net.minecraft.util.ActionResult.SUCCESS; }
		return super.interactMob(player, hand);
	}
	@Override public LivingEntity getControllingPassenger() { return isTame() && getFirstPassenger() instanceof PlayerEntity p ? p : super.getControllingPassenger(); }
	/** Client: where the back is drawn just now, and when that was measured. */
	public Vec3d seat; public int seatAge = -99;
	@Override protected Vec3d getPassengerAttachmentPos(Entity passenger, net.minecraft.entity.EntityDimensions d, float scale) { if (getWorld().isClient && seat != null && age - seatAge < 4) return seat; return new Vec3d(0, kind.height * .95, -.1).rotateY(-getYaw() * MathHelper.RADIANS_PER_DEGREE); }
	@Override
	protected void tickControlled(PlayerEntity rider, Vec3d input) {
		super.tickControlled(rider, input);
		setRotation(rider.getYaw(), rider.getPitch() * .5f);
		prevYaw = bodyYaw = headYaw = getYaw();
		if (!isLogicalSideForUpdatingMovement()) return;
		if (horizontalCollision && rider.forwardSpeed > 0 && canClimb()) { Vec3d v = getVelocity(); setVelocity(v.x, .24, v.z); fallDistance = 0; } // up the wall as long as the key is held, no word from the server needed
		if (charge > 0 && (isOnGround() || isClimbing())) { double q = Math.toRadians(getYaw()), f = input.z > 0 ? .75 * charge : 0; Vec3d v = getVelocity(); setVelocity(v.x - Math.sin(q) * f, .85 * charge, v.z + Math.cos(q) * f); velocityDirty = true; }
		charge = 0;
	}
	@Override protected Vec3d getControlledMovementInput(PlayerEntity rider, Vec3d input) { float f = rider.forwardSpeed; return new Vec3d(rider.sidewaysSpeed * .5f, 0, f <= 0 ? f * .4f : f); }
	@Override protected float getSaddledSpeed(PlayerEntity rider) { return .34f; }
	@Override public void setJumpStrength(int strength) { charge = strength >= 90 ? 1 : .4f + .4f * Math.max(0, strength) / 90f; }
	@Override public boolean canJump() { return isTame(); }
	@Override public void startJumping(int height) { }
	@Override public void stopJumping() { }

	public boolean isDormant() { return dataTracker.get(DORMANT); }
	public void setDormant(boolean dormant) { dataTracker.set(DORMANT, dormant); if (dormant) setPersistent(); }
	private boolean steers() { return kind.habitat != Habitat.GROUND || kind.tier == Tier.COLOSSAL; }

	private void addGoals() {
		if (kind.habitat == Habitat.GROUND) goalSelector.add(0, new SwimGoal(this));
		if (kind == Kind.JUMPER || kind == Kind.SPIDERLING || kind == Kind.STALKER) goalSelector.add(2, new PounceAtTargetGoal(this, kind == Kind.JUMPER ? .7f : .4f));
		if (!steers()) {
			goalSelector.add(3, new Instinct.Hunt(this, 1.0));
			goalSelector.add(6, new WanderAroundFarGoal(this, .6, .002f));
		}
		goalSelector.add(7, new LookAtEntityGoal(this, PlayerEntity.class, 12f));
		goalSelector.add(7, new LookAroundGoal(this));
		targetSelector.add(1, kind.calm() || kind == Kind.HORNET || kind == Kind.HONEYGUARD || kind == Kind.FIREANT ? new RevengeGoal(this).setGroupRevenge() : new RevengeGoal(this, SpiderMob.class));
		if (kind == Kind.ALBINO) targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, 5, false, false, (e, w) -> !e.isSneaking() && e.getVelocity().horizontalLengthSquared() > 1e-4 || squaredDistanceTo(e) < 9)); // it is blind, it only hears steps
		else if (!kind.calm()) targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, kind.tier.ordinal() < 2));
	}

	@Override
	public EntityData initialize(ServerWorldAccess world, LocalDifficulty difficulty, SpawnReason reason, EntityData data) {
		EntityData d = super.initialize(world, difficulty, reason, data);
		if (!kind.boss && !kind.calm() && kind != Kind.SPIDERLING && reason == SpawnReason.NATURAL && random.nextInt(24) == 0) sicken();
		for (Entity e : List.copyOf(getPassengerList())) e.discard(); // no skeleton jockeys here
		return d;
	}

	// ---- awakening

	/** Opens the eyes, stretches the legs; players nearby watch it. */
	public void awaken(ServerWorld world, boolean cinematic) {
		if (wake >= 0) return;
		setDormant(false);
		wake = 0;
		world.sendEntityStatus(this, WAKE);
		if (!cinematic) return;
		double yaw = Math.toRadians(getYaw()), fx = -Math.sin(yaw), fz = Math.cos(yaw), w = kind.width, h = kind.height, x = getX(), y = getY(), z = getZ();
		double near = w * .9 + 2, far = w * 1.6 + 5;
		List<Net.Key> keys = List.of(
				new Net.Key(0, x + fx * near + fz * w * .3, y + h * .35, z + fz * near - fx * w * .3, x + fx * w * .3, y + h * .35, z + fz * w * .3, .1f),
				new Net.Key(34, x + fx * near, y + h * .30, z + fz * near, x + fx * w * .3, y + h * .45, z + fz * w * .3, .5f),
				new Net.Key(62, x + fx * far * .9 - fz * w * .6, y + h * .45, z + fz * far * .9 + fx * w * .6, x, y + h * .65, z, 1.2f),
				new Net.Key(WAKE_TICKS, x + fx * far - fz * w * .3, y + h * .8, z + fz * far + fx * w * .3, x, y + h * .6, z, .4f));
		for (ServerPlayerEntity p : world.getPlayers(p -> p.squaredDistanceTo(this) < 60 * 60)) { Fear.protect(p, WAKE_TICKS + 20); Net.send(p, new Net.Cine(keys)); }
	}

	private boolean tickWake(ServerWorld world) {
		if (isDormant()) {
			setVelocity(0, getVelocity().y, 0);
			PlayerEntity near = world.getClosestPlayer(getX(), getY(), getZ(), kind.width + 9, e -> e instanceof PlayerEntity p && !p.isCreative() && !p.isSpectator() && !p.isSneaking());
			if (near != null) awaken(world, true);
			return true;
		}
		if (wake < 0) return false;
		wake++;
		getNavigation().stop();
		setVelocity(0, getVelocity().y, 0);
		if (wake == 58) { playSound(roar(), 5f, kind.tier == Tier.COLOSSAL ? .6f : .9f); shake(world, 1.4f); }
		if (wake % 6 == 0) dust(world, kind.width, 30);
		if (wake >= WAKE_TICKS) wake = -1;
		return true;
	}

	// ---- every tick

	@Override
	public void tick() {
		super.tick();
		if (getWorld().isClient) { clientTick(); return; }
		if (phantom < 0 || !(getWorld() instanceof ServerWorld world)) return;
		boolean seen = false;
		for (ServerPlayerEntity p : world.getPlayers()) { double d = p.squaredDistanceTo(this); if (d < 90) phantom += 8; else if (d < 3600 && p.getRotationVec(1).dotProduct(getEyePos().subtract(p.getEyePos()).normalize()) > .90 && p.canSee(this)) { phantom++; seen = true; } }
		if (phantom > 16 || age > 20 * 40) { if (seen) world.spawnParticles(ParticleTypes.SQUID_INK, getX(), getBodyY(.5), getZ(), 30, kind.width * .4, kind.height * .4, kind.width * .4, .01); discard(); }
	}

	private void clientTick() {
		offGround = isOnGround() ? 0 : offGround + 1;
		if (hurtTime == 9 || hurtTime == 10 && woundAge < age - 5) woundAge = age;
		lullAge = isLulled() ? lullAge < 0 ? age : lullAge : -1;
		if (kind.heavy() && isOnGround() && age - seenAge > 4) { // nobody looks at it, it still walks
			trodden += Math.hypot(getX() - prevX, getZ() - prevZ);
			if (trodden > kind.width * .45) { trodden = 0; footfall(getX(), getY(), getZ()); }
		}
	}
	public void footfall(double x, double y, double z) {
		boolean huge = kind.tier == Tier.COLOSSAL;
		getWorld().playSound(x, y, z, Arachnophobia.sound(huge ? "step_colossal" : "step_large"), getSoundCategory(), huge ? 2.2f : Math.min(1.1f, .3f + kind.width * .16f), .9f + random.nextFloat() * .16f, false);
		BlockState on = getWorld().getBlockState(BlockPos.ofFloored(x, y - .2, z));
		if (!on.isAir()) for (int i = 0; i < (huge ? 9 : 3); i++) getWorld().addParticle(new BlockStateParticleEffect(ParticleTypes.BLOCK, on), x + random.nextGaussian() * .2, y + .1, z + random.nextGaussian() * .2, random.nextGaussian() * .1, .12, random.nextGaussian() * .1);
	}

	/** What a lord leaves behind does not burn in the lava of his own hall. */
	@Override public net.minecraft.entity.ItemEntity dropStack(ServerWorld w, net.minecraft.item.ItemStack k, float up) { net.minecraft.entity.ItemEntity i = super.dropStack(w, k, up); if (i != null && kind.boss) { i.setInvulnerable(true); i.setGlowing(true); } return i; }
	@Override
	protected void mobTick(ServerWorld world) {
		if (age > 700 && getCommandTags().contains("a_legion")) { discard(); return; }
		super.mobTick(world);
		if (pairs() != null) Combat.heal(this, world, this);
		if (Combat.stunned(this)) { swing = 0; getNavigation().stop(); setVelocity(getVelocity().multiply(.5, 1, .5)); return; }
		if (swing > 0 && --swing == 0 && prey != null) { land(world, prey); prey = null; }
		LivingEntity target = getTarget();
		if (bossBar != null) { bossBar.setPercent(getHealth() / getMaxHealth()); Combat.bar(bossBar, this, kind.tier.ordinal() >= 2); bossBar.setVisible(!isDormant() && (target != null || kind.tier.ordinal() >= 2)); }
		if (kind.tier != Tier.COMMON) Arena.tick(world, this, Fx.WEB);
		if (tickThread(world)) return;
		if (tickLull()) return;
		if (tickWake(world)) return;
		tickTight();
		if (isTame()) { if (age % 60 == 0) heal(1); if (hasPassengers()) return; if (target != null && canSee(target)) keepStrikingDistance(target); return; }
		if (strikeCooldown > 0) strikeCooldown--;
		if (kind == Kind.VOIDMOTHER && tickPhase(world)) return;
		despair(world);

		if (kind == Kind.STALKER && target instanceof PlayerEntity p && isWatchedBy(p)) { // moves only while unseen
			getNavigation().stop();
			setVelocity(0, getVelocity().y, 0);
		}
		if (kind == Kind.PUSTULE) tickFuse(world, target);
		boolean busy = tickSkill(world, target);
		if (!busy && kind.tier == Tier.COMMON && kind.habitat == Habitat.GROUND && kind != Kind.PUSTULE && kind != Kind.STALKER && mind.tick(world, target)) return;
		if (steers()) steer(world, target, busy);
		else if (!busy && kind != Kind.PUSTULE && target != null && canSee(target)) keepStrikingDistance(target);
		if (kind.tier == Tier.COLOSSAL && age % 4 == 0 && target != null) crush(world, 30);
		else if (kind.tier.ordinal() >= 1 && target != null) { // leaves, webs, glass and logs of a grove do not stop a boss, and walls only for a while
			boolean held = squaredDistanceTo(target) > 12 + kind.width * kind.width * 3 && getPos().squaredDistanceTo(lastSpot) < .02;
			walled = held ? walled + 1 : Math.max(0, walled - 3); lastSpot = getPos();
			if ((horizontalCollision || walled > 40) && age % 6 == 0) crush(world, walled > 40 ? 3f : .7f);
			if (walled > 40 && !busy) { getNavigation().stop(); getMoveControl().moveTo(target.getX(), target.getY(), target.getZ(), 1); }
			if (walled > 90) walled = 30;
		}
		if (kind == Kind.VOIDMOTHER && getY() < world.getBottomY() + 20) { requestTeleport(0, 80, 0); setVelocity(Vec3d.ZERO); }
		if (kind == Kind.EMBER && target != null && age % 30 == 0) world.spawnParticles(ParticleTypes.LAVA, getX(), getBodyY(.7), getZ(), 2, .3, .2, .3, 0);

		if (kind.boss && target != null && --roarCooldown <= 0) {
			roarCooldown = 260 + random.nextInt(160);
			playSound(roar(), 3f, .9f + random.nextFloat() * .2f);
		}
	}

	/** Flyers, swimmers and colossi do not use block pathfinding: they push their body straight at the goal. */
	private void steer(ServerWorld world, LivingEntity target, boolean busy) {
		boolean water = kind.habitat == Habitat.WATER, air = kind.habitat == Habitat.AIR, afloat = air || water && isTouchingWater();
		Vec3d goal;
		double speed = kind.speed * (air ? 1.1 : water ? 1.0 : .75);
		if (busy) return;
		if (target != null) {
			double gap = Math.sqrt(squaredDistanceTo(target)) - kind.width * .5 - target.getWidth() * .5;
			getLookControl().lookAt(target, 30f, 30f);
			if (gap < strikeReach() && strikeCooldown == 0 && (canSee(target) || kind.tier == Tier.COLOSSAL)) { tryAttack(world, target); strikeCooldown = kind.tier == Tier.COLOSSAL ? 32 : 24; }
			boolean retreat = air && strikeCooldown > 8; // swoop, climb away, swoop again
			goal = target.getPos().add(0, retreat ? 5 : target.getHeight() * .3 - (water ? kind.height * .4 : 0), 0);
			if (retreat) { goal = goal.add(getPos().subtract(target.getPos()).multiply(1, 0, 1).normalize().multiply(5)); }
			else if (gap < strikeReach() * .6) goal = getPos();
			if (water && !target.isTouchingWater()) goal = new Vec3d(goal.x, Math.min(goal.y, world.getSeaLevel() - kind.height * .8), goal.z);
		} else {
			if (hover == Vec3d.ZERO || age % 90 == 0 || horizontalCollision) hover = getPos().add(random.nextGaussian() * 8, (air ? random.nextDouble() * 4 - 2 : afloat ? random.nextGaussian() * 2 : 0), random.nextGaussian() * 8);
			goal = hover; speed *= .45;
			if (air && world.getBlockState(getBlockPos().down(7)).isAir() && world.getBlockState(getBlockPos().down(3)).isAir()) goal = goal.add(0, -2, 0);
		}
		Vec3d d = goal.subtract(getPos());
		if (!afloat) d = d.multiply(1, 0, 1);
		if (d.lengthSquared() > .3) {
			Vec3d want = d.normalize().multiply(speed), v = getVelocity();
			double k = kind.tier == Tier.COLOSSAL ? .09 : .14;
			setVelocity(v.x + (want.x - v.x) * k, afloat ? v.y + (want.y - v.y) * k : v.y, v.z + (want.z - v.z) * k);
			if (horizontalCollision && air) setVelocity(getVelocity().add(0, .08, 0));
			if (horizontalCollision && !afloat && isOnGround() && ++stuck > 12) { stuck = 0; setVelocity(getVelocity().add(0, .75, 0)); }
			float yaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z));
			setYaw(MathHelper.stepUnwrappedAngleTowards(getYaw(), yaw, kind.tier == Tier.COLOSSAL ? 5 : 14));
			bodyYaw = getYaw();
		}
		if (water) { setAir(getMaxAir()); if (!afloat && isOnGround() && kind.tier != Tier.COLOSSAL) setVelocity(getVelocity().multiply(.5, 1, .5)); }
	}

	@Override protected void dropLoot(net.minecraft.server.world.ServerWorld w, net.minecraft.entity.damage.DamageSource s, boolean byPlayer) { super.dropLoot(w, s, byPlayer); if (kind.boss) for (int i = Lords.company(this); i > 1; i--) super.dropLoot(w, s, byPlayer); if (kind.boss) Materials.spoils(this, w, s, kind.id(), broken(), kind.tier != Tier.MINI); }
	@Override public boolean canSpawn(net.minecraft.world.WorldView world) { return kind == Kind.DIVER ? world.doesNotIntersectEntities(this) : super.canSpawn(world); }
	@Override public boolean isPushedByFluids() { return kind.habitat != Habitat.WATER; }
	@Override protected boolean shouldSwimInFluids() { return kind.habitat != Habitat.WATER && super.shouldSwimInFluids(); }
	@Override public boolean handleFallDamage(float distance, float multiplier, DamageSource source) { return false; }
	@Override
	public void travel(Vec3d input) {
		if (kind.habitat == Habitat.AIR || kind.habitat == Habitat.WATER && isTouchingWater()) { // drag only, thrust comes from steer()
			move(net.minecraft.entity.MovementType.SELF, getVelocity());
			setVelocity(getVelocity().multiply(.94));
			updateLimbs(false);
		} else super.travel(input);
	}

	/** Colossi walk through whatever is weaker than obsidian. */
	private void crush(ServerWorld world, float strength) {
		if (!world.getGameRules().getBoolean(GameRules.DO_MOB_GRIEFING) || kind == Kind.LEVIATHAN && !horizontalCollision) return;
		double wide = kind == Kind.VOIDMOTHER ? 2.6 : .8;
		Box b = getBoundingBox().expand(wide, kind == Kind.VOIDMOTHER ? 3 : 0, wide);
		int left = kind == Kind.VOIDMOTHER ? 220 : 70;
		for (BlockPos p : BlockPos.iterate(MathHelper.floor(b.minX), MathHelper.floor(getY() + 1.1), MathHelper.floor(b.minZ), MathHelper.floor(b.maxX), MathHelper.floor(b.maxY), MathHelper.floor(b.maxZ))) {
			BlockState s = world.getBlockState(p);
			if (s.isAir() || !s.getFluidState().isEmpty()) continue;
			float hard = s.getHardness(world, p);
			if (hard < 0 || hard > strength && !(strength < 1 && s.isIn(BlockTags.LOGS)) || strength <= 3 && s.hasBlockEntity() || s.isIn(BlockTags.WITHER_IMMUNE) || s.isIn(BlockTags.DRAGON_IMMUNE)) continue;
			world.breakBlock(p, false, this);
			if (--left == 0) break;
		}
	}

	// ---- skills

	private boolean tickSkill(ServerWorld world, LivingEntity target) {
		if (skill == null) {
			if (arsenal().length == 0 || target == null || --skillCooldown > 0) return false;
			double d = distanceTo(target);
			if (d > kind.follow * .6 || kind == Kind.LEVIATHAN && !isTouchingWater()) return false;
			skill = arsenal()[skillIndex++ % arsenal().length];
			if (skill == Skill.CHARGE && d < kind.width + 2 && arsenal().length > 1) skill = arsenal()[skillIndex++ % arsenal().length];
			skillTick = 0;
			boolean rage = getHealth() < getMaxHealth() * .5f;
			skillCooldown = switch (kind.tier) { case COMMON -> 90; case MINI -> 100; case BOSS -> rage ? 55 : 85; default -> kind == Kind.VOIDMOTHER ? 78 - 18 * Math.max(0, phase) : rage ? 60 : 90; } + random.nextInt(30); if (desperate) skillCooldown = skillCooldown * 3 / 5;
			mark = target.getPos();
			world.sendEntityStatus(this, (byte) (SKILL + skill.ordinal()));
			playSound(voiceFor(skill), kind.boss ? 3f : 1.2f, pitch());
			if (skill == Skill.SLAM || skill == Skill.RAIN) ring(world, mark, skill == Skill.SLAM ? 0 : 5);
		}
		int t = skillTick++, warn = skill.warn;
		getNavigation().stop();
		if (target != null) getLookControl().lookAt(target, 40f, 40f);
		if (t < warn) { setVelocity(getVelocity().multiply(.6, 1, .6)); return true; }
		double dmg = kind.damage;
		switch (skill) {
			case SLAM -> { // a ring of broken ground; jump over it
				if (t == warn) { playSound(Arachnophobia.sound("slam"), 3f, .9f); shake(world, 1.2f); }
				double r = (t - warn) * .8 + kind.width * .5;
				wave(world, r, (float) dmg * .8f);
				if (r > kind.width * .5 + 9) end();
			}
			case WEB, VENOM, FIRE -> {
				int shots = kind.tier == Tier.COLOSSAL ? 7 : kind.tier == Tier.BOSS ? 4 : kind.tier == Tier.MINI ? 3 : 1;
				if ((t - warn) % 4 == 0 && target != null) shoot(world, target, skill);
				if (t - warn >= shots * 4) end();
			}
			case LEAP -> {
				if (t == warn) { Vec3d d = mark.subtract(getPos()); setVelocity(d.x * .075, .75 + Math.min(.4, d.horizontalLength() * .02), d.z * .075); velocityModified = true; }
				else if (t > warn + 5 && isOnGround() || t > warn + 60) { shake(world, 1f); playSound(Arachnophobia.sound("slam"), 2f, 1.1f); hurtAround(world, kind.width * .5 + 3, (float) dmg, .9); dust(world, kind.width, 40); end(); }
			}
			case BROOD -> {
				if (t == warn) {
					int near = world.getEntitiesByClass(SpiderMob.class, getBoundingBox().expand(28), e -> false).size() + world.getEntitiesByClass(Critter.class, getBoundingBox().expand(28), e -> e.species == Critter.Species.DUST_SPIDER || e.species == Critter.Species.BUBBLE_SPIDER).size();
					for (int i = 0; i < (kind.tier == Tier.MINI ? 3 : 5) && near + i < 12; i++) {
						net.minecraft.entity.mob.MobEntity baby = Arachnophobia.type(kind == Kind.LEVIATHAN ? Kind.DIVER : Kind.SPIDERLING).create(world, SpawnReason.MOB_SUMMONED);
						if (baby == null) break;
						baby.refreshPositionAndAngles(getX() + random.nextGaussian() * 2, getY() + getHeight() * .4, getZ() + random.nextGaussian() * 2, random.nextFloat() * 360, 0);
						baby.setTarget(target);
						world.spawnEntity(baby);
					}
				}
				end();
			}
			case ROAR -> {
				if (t == warn) { shake(world, 1.1f); for (LivingEntity e : prey(world, 16)) { e.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 110, 0), this); push(e, .9); if (e instanceof ServerPlayerEntity p) Fear.add(p, -.06f); } }
				if (t > warn + 14) end();
			}
			case CHARGE -> {
				if (t == warn) mark = target != null ? target.getPos().subtract(getPos()).normalize() : getRotationVector();
				double v = kind.tier == Tier.COLOSSAL ? .75 : .95;
				boolean swim = kind.habitat == Habitat.WATER;
				setVelocity(mark.x * v, swim ? mark.y * v : getVelocity().y, mark.z * v);
				setYaw((float) Math.toDegrees(Math.atan2(-mark.x, mark.z))); bodyYaw = getYaw();
				if (hurtAround(world, .8, (float) dmg, 1.2) || t > warn + 26 || horizontalCollision && t > warn + 3) { if (horizontalCollision) shake(world, 1f); setVelocity(getVelocity().multiply(.2, 1, .2)); end(); }
			}
			case RAIN -> { // stones, bones or void shards above the marks on the floor
				if ((t - warn) % 6 == 0 && target != null) {
					Vec3d at = target.getPos().add(target.getVelocity().multiply(8, 0, 8)).add(random.nextGaussian() * 1.5, 0, random.nextGaussian() * 1.5);
					WebShot shot = new WebShot(world, this, WebShot.Type.SHARD);
					shot.setPosition(at.x, at.y + Math.min(12, clearance(world, at)), at.z);
					shot.setVelocity(0, -.25, 0);
					shot.damage = (float) dmg * .6f;
					world.spawnEntity(shot);
					ring(world, at, 1.4);
				}
				if (t > warn + (kind.tier == Tier.COLOSSAL ? 60 : 36)) end();
			}
			case BLINK -> { // folds into the dark and steps out behind the prey
				if (target != null) {
					Vec3d back = target.getPos().subtract(target.getRotationVec(1f).multiply(1, 0, 1).normalize().multiply(kind.width + 2));
					world.spawnParticles(ParticleTypes.SQUID_INK, getX(), getBodyY(.5), getZ(), 60, kind.width * .4, kind.height * .3, kind.width * .4, .05);
					if (world.isSpaceEmpty(this, getDimensions(getPose()).getBoxAt(back).contract(.2))) requestTeleport(back.x, back.y, back.z);
					world.spawnParticles(ParticleTypes.SQUID_INK, getX(), getBodyY(.5), getZ(), 60, kind.width * .4, kind.height * .3, kind.width * .4, .05);
				}
				end();
			}
			case NOVA -> { // spokes of light sweep the ground: jump them, or walk with them
				int n = 4 + Math.max(0, phase), k = t - warn;
				if (k == 0) shake(world, 1.2f);
				double turn = (phase > 1 && k > 50 ? 100 - k : k) * .026 + Math.toRadians(getYaw()), reach = 27;
				double y = getY() + .55;
				for (int i = 0; i < n; i++) {
					double a = turn + i * Math.PI * 2 / n, sx = Math.sin(a), sz = Math.cos(a);
					for (double d = kind.width * .5 + 1 + (t % 2) * .6; d < reach; d += 1.2) spark(world, VIOLET, getX() + sx * d, y, getZ() + sz * d, 1, .05, 0);
					if (t % 4 == 0) spark(world, ParticleTypes.END_ROD, getX() + sx * reach, y, getZ() + sz * reach, 1, .1, .02);
					if (k > 4) for (LivingEntity e : prey(world, reach)) {
						double ex = e.getX() - getX(), ez = e.getZ() - getZ(), along = ex * sx + ez * sz, off = Math.abs(ex * sz - ez * sx);
						if (along > 0 && along < reach && off < .55 + e.getWidth() * .5 && e.getY() < y + .35 && e.getY() + e.getHeight() > y - 1.5 && e.damage(world, getDamageSources().indirectMagic(this, this), (float) dmg * .65f)) { e.addVelocity(0, .32, 0); e.velocityModified = true; }
					}
				}
				if (k % 12 == 0) playSound(net.minecraft.sound.SoundEvents.BLOCK_BEACON_AMBIENT, 4f, 1.6f);
				if (k > 100) end();
			}
			case RIFT -> { // the floor opens where you stand and where you were going
				int k = t - warn, wave = k / 26, at = k % 26;
				if (at == 0 && wave < 3 && target != null) {
					marks.clear();
					for (LivingEntity e : prey(world, 40)) { marks.add(ground(world, e.getPos())); marks.add(ground(world, e.getPos().add(e.getVelocity().multiply(14, 0, 14)).add(random.nextGaussian() * 3, 0, random.nextGaussian() * 3))); if (marks.size() > 9) break; }
					for (int i = 0; i < 2 + phase; i++) marks.add(ground(world, target.getPos().add(random.nextGaussian() * 7, 0, random.nextGaussian() * 7)));
				}
				if (at < 20) { for (Vec3d m : marks) { double r = 2.6 * Math.min(1, (at + 4) / 16.0); for (int i = 0; i < 9; i++) { double a = i * .698 + t * .21; spark(world, VIOLET, m.x + Math.sin(a) * r, m.y + .12, m.z + Math.cos(a) * r, 1, 0, 0); } } }
				else if (at == 20) {
					playSound(Arachnophobia.sound("slam"), 3f, .8f); shake(world, .8f);
					for (Vec3d m : marks) {
						for (int i = 0; i < 16; i++) spark(world, i % 2 == 0 ? ParticleTypes.REVERSE_PORTAL : VIOLET, m.x, m.y + i * .55, m.z, 4, .7, .05);
						for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, new Box(m.x - 2.5, m.y - 1, m.z - 2.5, m.x + 2.5, m.y + 5, m.z + 2.5), e -> !(e instanceof SpiderMob) && prey(world, 48).contains(e))) if (e.damage(world, getDamageSources().indirectMagic(this, this), (float) dmg * .8f)) { e.setVelocity(e.getVelocity().x, 1.05, e.getVelocity().z); e.velocityModified = true; }
					}
				}
				if (k >= 78) { marks.clear(); end(); }
			}
			case ECLIPSE -> { // a hole hangs in the air and everything falls towards it
				int k = t - warn;
				if (k == 0) { Vec3d f = Vec3d.fromPolar(0, bodyYaw).multiply(13); mark = getPos().add(f).add(0, 5, 0); playSound(Arachnophobia.sound("pw_hole"), 5f, .6f); }
				double r = 2.2 * Math.min(1, k / 20.0) * (k > 105 ? Math.max(0, (115 - k) / 10.0) : 1);
				for (int i = 0; i < 14; i++) { double a = i * .449 + k * .33, q = r + 1 + (i * 7 + k) % 14 * .55, h = Math.sin(a * .7 + k * .05) * .5; spark(world, VIOLET, mark.x + Math.sin(a) * q, mark.y + h, mark.z + Math.cos(a) * q, 1, .05, 0); }
				for (int i = 0; i < 10; i++) { Vec3d o = new Vec3d(random.nextGaussian(), random.nextGaussian(), random.nextGaussian()).normalize().multiply(r * .8); spark(world, ParticleTypes.SQUID_INK, mark.x + o.x, mark.y + o.y, mark.z + o.z, 1, 0, 0); }
				for (LivingEntity e : prey(world, 34)) {
					Vec3d d = mark.subtract(e.getPos().add(0, 1, 0)); double l = d.length();
					if (l > 30) continue;
					e.addVelocity(d.normalize().multiply(.045 + .055 * Math.max(0, 1 - l / 18)).multiply(1, l < 9 ? 1.5 : .25, 1)); e.velocityModified = true; e.fallDistance = 0;
					if (l < 3.2 && k % 8 == 0) e.damage(world, getDamageSources().indirectMagic(this, this), (float) dmg * .5f);
				}
				if (k % 20 == 0) playSound(Arachnophobia.sound("heart"), 6f, .7f);
				if (k >= 115) {
					shake(world, 1.8f); playSound(net.minecraft.sound.SoundEvents.ENTITY_WARDEN_SONIC_BOOM, 5f, .6f);
					spark(world, ParticleTypes.EXPLOSION_EMITTER, mark.x, mark.y, mark.z, 2, 1, 0);
					for (LivingEntity e : prey(world, 26)) { Vec3d d = e.getPos().subtract(mark); if (d.length() < 12 && e.damage(world, getDamageSources().indirectMagic(this, this), (float) dmg)) { d = d.normalize(); e.addVelocity(d.x * 1.3, .7, d.z * 1.3); e.velocityModified = true; } }
					end();
				}
			}
			case PULL -> { // reels everyone in on silk
				for (LivingEntity e : prey(world, 22)) {
					Vec3d d = getPos().add(0, kind.height * .3, 0).subtract(e.getPos());
					if (d.length() > kind.width * .5 + 1.5) { e.setVelocity(e.getVelocity().multiply(.8).add(d.normalize().multiply(.10))); e.velocityModified = true; }
					if (t % 3 == 0) line(world, getPos().add(0, kind.height * .5, 0), e.getPos().add(0, 1, 0));
				}
				if (t > warn + 34) end();
			}
		}
		return skill != null;
	}

	private static final net.minecraft.particle.DustParticleEffect VIOLET = new net.minecraft.particle.DustParticleEffect(0xC060FF, 2.4f);
	private static void spark(ServerWorld world, net.minecraft.particle.ParticleEffect what, double x, double y, double z, int n, double spread, double speed) { for (ServerPlayerEntity p : world.getPlayers(p -> p.squaredDistanceTo(x, y, z) < 90 * 90)) world.spawnParticles(p, what, true, true, x, y, z, n, spread, spread, spread, speed); }
	private static Vec3d ground(ServerWorld world, Vec3d p) { BlockPos.Mutable b = BlockPos.ofFloored(p).mutableCopy().move(0, 2, 0); for (int i = 0; i < 14 && world.getBlockState(b).getCollisionShape(world, b).isEmpty(); i++) b.move(0, -1, 0); return new Vec3d(p.x, b.getY() + 1, p.z); }

	private boolean clear(ServerWorld world, Vec3d a, Vec3d b) { return world.raycast(new net.minecraft.world.RaycastContext(a, b, net.minecraft.world.RaycastContext.ShapeType.COLLIDER, net.minecraft.world.RaycastContext.FluidHandling.NONE, this)).getType() == net.minecraft.util.hit.HitResult.Type.MISS; }

	/** Two thirds, one third: she stops, cannot be hurt, throws everyone back, and comes on with other weapons. */
	private boolean tickPhase(ServerWorld world) {
		int want = getHealth() < getMaxHealth() / 3 ? 2 : getHealth() < getMaxHealth() * 2 / 3 ? 1 : 0;
		if (phase < 0) phase = want; // loaded from disk
		if (want > phase) {
			phase = want; shifting = 62; end(); skillIndex = 0; skillCooldown = 10; marks.clear();
			double x = getX(), y = getY(), z = getZ();
			for (int k = 0; k < 16; k++) { // the camera needs a clear view: she turns to wherever there is one, starting with where she looks
				float turn = getYaw() + (k + 1) / 2 * (k % 2 == 0 ? 22.5f : -22.5f);
				double yaw = Math.toRadians(turn), fx = -Math.sin(yaw), fz = Math.cos(yaw);
				Vec3d face = new Vec3d(x + fx * 7, y + 8, z + fz * 7), a = new Vec3d(x + fx * 27 + fz * 6, y + 5, z + fz * 27 - fx * 6), b = new Vec3d(x + fx * 19, y + 7, z + fz * 19);
				if (!clear(world, face, a) || !clear(world, face, b) || !clear(world, a, b)) continue;
				setYaw(turn); bodyYaw = headYaw = turn;
				List<Net.Key> keys = List.of(new Net.Key(0, a.x, a.y, a.z, x, y + 8, z, .10f, 56, 4), new Net.Key(28, x + fx * 22 + fz * 2.5, y + 6.2, z + fz * 22 - fx * 2.5, x + fx * 4, y + 8.5, z + fz * 4, .15f, 50, 0), new Net.Key(60, b.x, b.y, b.z, x + fx * 6, y + 7.5, z + fz * 6, .3f, 44, 4));
				for (ServerPlayerEntity p : world.getPlayers(p -> p.squaredDistanceTo(this) < 70 * 70)) { Fear.protect(p, 80); Net.send(p, new Net.Cine(keys)); }
				break;
			}
			world.sendEntityStatus(this, (byte) (SKILL + Skill.ROAR.ordinal()));
		}
		if (shifting <= 0) return false;
		shifting--;
		getNavigation().stop(); setVelocity(0, getVelocity().y, 0);
		for (int i = 0; i < 12; i++) { double a = i * .5236 + age * .2, r = 7 - (62 - shifting) * .06; spark(world, VIOLET, getX() + Math.sin(a) * r, getY() + (62 - shifting) * .22 + Math.sin(a * 3), getZ() + Math.cos(a) * r, 1, .1, 0); }
		if (shifting == 34) { world.sendEntityStatus(this, (byte) (SKILL + Skill.ROAR.ordinal())); playSound(roar(), 7f, .6f - .1f * phase); shake(world, 1.8f); for (LivingEntity e : prey(world, 22)) push(e, 1.8); }
		if (shifting == 8 && phase == 2) for (int i = 0; i < 3; i++) { // what is left of her children
			net.minecraft.entity.mob.MobEntity echo = Arachnophobia.type(Kind.NIGHTMARE).create(world, SpawnReason.MOB_SUMMONED);
			if (echo == null) break;
			double a = i * 2.094; echo.refreshPositionAndAngles(getX() + Math.sin(a) * 9, getY() + 1, getZ() + Math.cos(a) * 9, (float) Math.toDegrees(a), 0); echo.setTarget(getTarget()); world.spawnEntity(echo);
		}
		return true;
	}

	private void end() { skill = null; skillTick = -1; }

	private void shoot(ServerWorld world, LivingEntity target, Skill s) {
		WebShot shot = new WebShot(world, this, s == Skill.WEB ? WebShot.Type.WEB : s == Skill.VENOM ? WebShot.Type.VENOM : WebShot.Type.FIRE);
		shot.damage = (float) kind.damage * .5f;
		Vec3d from = getPos().add(getRotationVec(1f).multiply(1, 0, 1).multiply(kind.width * .5)).add(0, kind.height * .6, 0), d = target.getEyePos().subtract(from);
		shot.setPosition(from);
		shot.setVelocity(d.x, d.y + d.horizontalLength() * .12, d.z, 1.35f, kind.boss ? 5f : 3f);
		world.spawnEntity(shot);
		playSound(Arachnophobia.sound("web_shoot"), 1.4f, 1f);
	}

	private List<LivingEntity> prey(ServerWorld world, double range) {
		return world.getEntitiesByClass(LivingEntity.class, getBoundingBox().expand(range), e -> !(e instanceof SpiderMob) && e.isAlive() && !(e instanceof PlayerEntity p && (p.isCreative() || p.isSpectator())));
	}

	private boolean hurtAround(ServerWorld world, double range, float amount, double knock) {
		boolean any = false;
		for (LivingEntity e : prey(world, range)) if (e.damage(world, getDamageSources().mobAttack(this), amount)) { push(e, knock); any = true; }
		return any;
	}

	private void push(LivingEntity e, double power) {
		Vec3d d = e.getPos().subtract(getPos()).multiply(1, 0, 1).normalize();
		e.addVelocity(d.x * power, .35 * power, d.z * power); e.velocityModified = true;
	}

	private void wave(ServerWorld world, double r, float amount) {
		int n = (int) (r * 7);
		BlockState floor = world.getBlockState(getBlockPos().down());
		if (floor.isAir()) floor = net.minecraft.block.Blocks.COBBLED_DEEPSLATE.getDefaultState();
		for (int i = 0; i < n; i++) { double a = i * Math.PI * 2 / n; world.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, floor), getX() + Math.sin(a) * r, getY() + .2, getZ() + Math.cos(a) * r, 2, .15, .2, .15, .1); }
		for (LivingEntity e : prey(world, r + 1)) {
			double d = Math.hypot(e.getX() - getX(), e.getZ() - getZ());
			if (Math.abs(d - r) < .9 && Math.abs(e.getY() - getY()) < 1 && e.isOnGround() && e.damage(world, getDamageSources().mobAttack(this), amount)) push(e, .8);
		}
	}

	private static double clearance(World world, Vec3d at) { int i = 2; while (i < 12 && world.getBlockState(BlockPos.ofFloored(at).up(i)).isAir()) i++; return i - .5; }
	private static void line(ServerWorld world, Vec3d a, Vec3d b) { for (int i = 0; i <= 16; i++) { Vec3d p = a.lerp(b, i / 16.0); world.spawnParticles(ParticleTypes.WHITE_ASH, p.x, p.y, p.z, 1, 0, 0, 0, 0); world.spawnParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 1, 0, 0, 0, 0); } }
	private static void ring(ServerWorld world, Vec3d at, double r) { for (int i = 0; i < 20 && r > 0; i++) { double a = i * Math.PI / 10; world.spawnParticles(ParticleTypes.CRIT, at.x + Math.sin(a) * r, at.y + .15, at.z + Math.cos(a) * r, 1, 0, 0, 0, 0); } }
	private void dust(ServerWorld world, double r, int n) { world.spawnParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, getX(), getY() + .3, getZ(), n / 3, r * .6, .2, r * .6, .01); world.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, net.minecraft.block.Blocks.COBBLED_DEEPSLATE.getDefaultState()), getX(), getY() + kind.height * .5, getZ(), n, r * .6, kind.height * .3, r * .6, .1); }
	private void shake(ServerWorld world, float power) { for (ServerPlayerEntity p : world.getPlayers(p -> p.squaredDistanceTo(this) < 48 * 48)) Net.send(p, new Net.Shake(getX(), getY(), getZ(), power * (kind.tier == Tier.COLOSSAL ? 1.6f : 1f))); }

	// ---- common behaviour

	private boolean isWatchedBy(PlayerEntity p) {
		Vec3d to = getEyePos().subtract(p.getEyePos()).normalize();
		return p.getRotationVec(1f).dotProduct(to) > .55 && p.canSee(this);
	}

	private void tickFuse(ServerWorld world, LivingEntity target) {
		boolean close = target != null && squaredDistanceTo(target) < 9;
		if (fuse < 0 && close) { fuse = 0; world.sendEntityStatus(this, FUSE); }
		if (fuse < 0) return;
		if (target == null || squaredDistanceTo(target) > 49) { fuse = -1; world.sendEntityStatus(this, FUSE_STOP); return; }
		if (++fuse >= FUSE_TICKS) burst(world);
	}

	private void burst(ServerWorld world) {
		playSound(Arachnophobia.sound("burst"), 2f, 1f);
		world.createExplosion(this, getX(), getY() + .6, getZ(), 2.6f, World.ExplosionSourceType.NONE);
		for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, getBoundingBox().expand(4), e -> !(e instanceof SpiderMob))) e.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 160, 1), this);
		discard();
	}

	/** Strikes from leg's length instead of walking through the prey. */
	private void keepStrikingDistance(LivingEntity target) {
		double gap = Math.sqrt(squaredDistanceTo(target)) - kind.width * .5 - target.getWidth() * .5, wanted = strikeReach();
		if (gap > wanted) return;
		getNavigation().stop();
		getMoveControl().moveTo(getX(), getY(), getZ(), 0);
		getLookControl().lookAt(target, 30f, 30f);
		if (gap < wanted * .8 && isOnGround()) {
			Vec3d away = getPos().subtract(target.getPos()).multiply(1, 0, 1).normalize();
			setVelocity(away.x * .22, getVelocity().y, away.z * .22);
		}
	}

	double strikeReach() {
		return switch (kind) { case SPIDERLING -> .4; case REAPER, THOUSAND, NIGHTMARE -> 2.9; case TWIN, BROODMOTHER, BONEKING -> 4.2; case DUSKWING, HORNET -> 1.0; case MANTIS, GHOSTMANTIS, ORCHIDMANTIS -> 2.6; case MANTISDRAGON, ANTQUEEN, SCOLOMOTHER, SERPENTMOTHER -> 4.4; case PEACOCK, WORKER, LADYBIRD -> .7; default -> kind.tier == Tier.COLOSSAL ? 5.5 : .55 + kind.width * .8; };
	}

	/** Long limbs reach well past the body hitbox. */
	@Override
	protected Box getAttackBox() {
		double r = Math.max(0, strikeReach() - .3);
		return super.getAttackBox().expand(r, .4, r);
	}

	@Override
	public boolean tryAttack(ServerWorld world, Entity target) {
		if (isDormant() || wake >= 0 || swing > 0) return false;
		world.sendEntityStatus(this, ATTACK);
		playSound(Arachnophobia.sound(kind.boss ? "large_attack" : kind.voice().equals("wing") || kind.voice().equals("long") ? "bite" : kind.voice() + "_attack"), kind.boss ? 2f : 1f, kind.boss ? pitch() : tone());
		strikes++;
		swing = kind.windup(); prey = target instanceof LivingEntity e ? e : null;
		if (prey == null) return super.tryAttack(world, target);
		return true;
	}
	private int swing; private LivingEntity prey;

	/** The leg comes down. Whoever stepped back in time is not there. */
	private boolean land(ServerWorld world, LivingEntity target) {
		if (!target.isAlive() || target.getWorld() != world || Math.sqrt(squaredDistanceTo(target)) - kind.width * .5 - target.getWidth() * .5 > strikeReach() * 1.12 + .35 || !canSee(target) && kind.tier != Tier.COLOSSAL) return false;
		boolean hit = super.tryAttack(world, target);
		mind.struck(target);
		if (hit && target instanceof LivingEntity e) {
			Fx.at(world, Fx.Kind.CLAWS, switch (kind) { case EMBER, BELLYMAW -> Fx.CINDER; case CRYSTAL -> Fx.PRISM; case WIDOW, HORNET, EMPEROR, STINGER, PUSTULE -> Fx.VENOM; case VOIDMOTHER, NIGHTMARE, THOUSAND -> Fx.VOID; default -> Fx.BLOOD; }, Fx.middle(e), Fx.middle(e).subtract(getPos()).multiply(1, 0, 1).normalize(), .7 + kind.width * .22, 9);
			switch (kind) {
				case WIDOW, TWIN, STINGER, EMPEROR, CENTIPEDE, HORNET, SERPENT, VIPER, COBRA, TIGERPEDE, HONEYGUARD, FLOWERCRAB, SCOLOMOTHER, SERPENTMOTHER -> e.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 140, 1), this);
				case TARANTULA, BULWARK -> e.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 160, 0), this);
				case NIGHTMARE, THOUSAND, LANTERN, VOIDMOTHER -> e.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 120, 0), this);
				case WEAVER, ABYSS, CRYSTAL -> e.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 100, 2), this);
				case EMBER -> e.setOnFireFor(4);
				case DIVER, LEVIATHAN -> e.setAir(Math.max(0, e.getAir() - 60));
				case DUSKWING -> heal(3);
				default -> { }
			}
		}
		return hit;
	}

	@Override
	public boolean damage(ServerWorld world, DamageSource source, float amount) {
		if (isTame() && source.getAttacker() instanceof PlayerEntity by && !(by.isSneaking() && source.getSource() == by)) return false;
		amount = Gift.edge(source, this, amount);
		if (shifting > 0 && !source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
		if (wake >= 0 && !source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
		if (isDormant() && source.getAttacker() instanceof PlayerEntity) awaken(world, true);
		if (kind == Kind.BULWARK && source.getPosition() != null) { // the shell holds, the face does not
			Vec3d d = source.getPosition().subtract(getPos()).multiply(1, 0, 1).normalize();
			if (d.dotProduct(Vec3d.fromPolar(0, bodyYaw)) < .35) amount *= .35f;
		}
		if (kind == Kind.EMBER && source.isIn(DamageTypeTags.IS_FIRE)) return false;
		if (kind.tier == Tier.COLOSSAL && source.getAttacker() instanceof PlayerEntity p && p.getMainHandStack().isIn(Content.COLOSSUS_SLAYERS)) amount *= 2f;
		if (kind.tier == Tier.COLOSSAL && source.isOf(net.minecraft.entity.damage.DamageTypes.IN_WALL)) return false;
		return super.damage(world, source, Hardship.cap(this, world, source, Combat.strike(this, world, source, amount, this, kind.boss)));
	}

	@Override
	public void handleStatus(byte status) {
		if (status == ATTACK) { attackAge = age; strikes++; }
		else if (status == FUSE) fuseAge = age;
		else if (status == FUSE_STOP) fuseAge = -1;
		else if (status == WAKE) wakeAge = age;
		else if (status >= SKILL && status < SKILL + Skill.values().length) { skillAge = age; clientSkill = Skill.values()[status - SKILL]; }
		else if (status != 60) super.handleStatus(status); // no white puff: the pieces lie where they fell
	}

	@Override
	protected void updatePostDeath() { // long enough for the legs to curl up
		Exit out = Exit.of(kind); if (++deathTime == out.hit() && kind.boss && getWorld() instanceof ServerWorld w) { shake(w, 1.4f); playSound(Arachnophobia.sound("heavy_slam"), 2.4f, .7f); Fx.at(w, Fx.Kind.SMOKE, 0x8A8070, getPos().add(0, .2, 0), getWidth(), 34); Fx.at(w, Fx.Kind.RING, 0x8A8070, getPos().add(0, .1, 0), getWidth() * 1.7, 14); }
		if (deathTime >= Math.max(DEATH_TICKS, out.end()) && !getWorld().isClient && !isRemoved()) {
			getWorld().sendEntityStatus(this, (byte) 60);
			remove(Entity.RemovalReason.KILLED);
		}
	}

	@Override public void onStartedTrackingBy(ServerPlayerEntity player) { super.onStartedTrackingBy(player); }
	@Override public void onStoppedTrackingBy(ServerPlayerEntity player) { super.onStoppedTrackingBy(player); if (bossBar != null) bossBar.removePlayer(player); }
	@Override public boolean canImmediatelyDespawn(double distanceSquared) { return !isTame() && kind.tier.ordinal() < 2 && !isDormant(); }
	@Override public boolean cannotDespawn() { return kind.tier.ordinal() >= 2 || super.cannotDespawn(); }
	@Override public boolean isPushable() { return kind.width < 2 && super.isPushable(); }

	private float pitch() { return Math.max(.45f, 1.35f - kind.width * .22f) + random.nextFloat() * .12f; }
	/** The recordings already fit the size, this is only the difference between two of a kind. */
	private float tone() { return (kind == Kind.SPIDERLING ? 1.45f : kind == Kind.ANT ? 1.25f : kind == Kind.BULWARK || kind == Kind.NIGHTMARE ? .85f : 1f) * (.93f + ((getId() * 37) % 13) * .008f + random.nextFloat() * .06f); }
	private SoundEvent roar() { SoundEvent own = Arachnophobia.sound("roar_" + kind.id()); return own != null ? own : Arachnophobia.sound(kind.voice() + "_idle"); }
	private SoundEvent voiceFor(Skill k) {
		return switch (k) { case ROAR, ECLIPSE -> roar(); case NOVA -> Arachnophobia.sound("nova"); case CHARGE, SLAM, LEAP -> Arachnophobia.sound(kind.boss ? "charge" : kind.voice() + "_idle"); case BLINK, RIFT -> Arachnophobia.sound("void_blink"); case BROOD -> Arachnophobia.sound("egg_hatch"); default -> Arachnophobia.sound(kind.voice() + "_idle"); };
	}
	@Override public float getSoundPitch() { return kind.boss ? .95f + random.nextFloat() * .1f : tone(); }
	@Override public int getMinAmbientSoundDelay() { return kind == Kind.SPIDERLING ? 260 : kind.boss ? 110 : 170; }
	@Override protected SoundEvent getAmbientSound() { return isDormant() || hangs() || kind == Kind.STALKER && getTarget() != null || kind == Kind.WIDOW ? null : Arachnophobia.sound(kind.voice() + "_idle"); }
	@Override protected SoundEvent getHurtSound(DamageSource source) { return Arachnophobia.sound(kind.voice() + "_hurt"); }
	@Override protected SoundEvent getDeathSound() { return Arachnophobia.sound(kind.voice() + "_death"); }
	@Override protected float getSoundVolume() { return kind.boss ? 2.4f : kind == Kind.SPIDERLING ? .5f : 1f; }
	@Override protected void playStepSound(BlockPos pos, BlockState state) { if (!kind.heavy()) playSound(Arachnophobia.sound(kind.width < 1.35f ? "step_small" : "step_large"), Math.min(.8f, .14f + kind.width * .16f), tone()); }
}
