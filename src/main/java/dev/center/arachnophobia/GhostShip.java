package dev.center.arachnophobia;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

/** It comes out of the dark at whoever sails by night, goes round him, fires, and sends its crew across. By morning it is gone. */
public class GhostShip extends Vessel {
	private static final Map<UUID, Long> MET = new HashMap<>();
	private int turn = 1, reload = 80, alone, stuck, sunk;

	GhostShip(EntityType<? extends Vessel> type, World world) { super(type, world, "ghost_ship"); if (random.nextBoolean()) turn = -1; }

	static void begin() {
		ServerTickEvents.END_WORLD_TICK.register(w -> { if (w.getRegistryKey() == World.OVERWORLD && w.getTime() % 200 == 0) for (ServerPlayerEntity p : w.getPlayers()) look(w, p); });
		ServerLifecycleEvents.SERVER_STARTED.register(s -> MET.clear());
		CommandRegistrationCallback.EVENT.register((d, access, env) -> d.register(CommandManager.literal("arachnophobia").requires(s -> s.hasPermissionLevel(2)).then(CommandManager.literal("ghostship").executes(c -> come(c.getSource().getPlayerOrThrow()) ? 1 : 0))));
	}
	/** Once a night at most, and only to those who sail. */
	private static void look(ServerWorld w, ServerPlayerEntity p) {
		long day = w.getTimeOfDay() / 24000; if (!(p.getVehicle() instanceof Vessel) || p.isCreative() || p.isSpectator() || !dark(w) || w.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL || !w.getGameRules().getBoolean(Omens.EVENTS) || MET.getOrDefault(p.getUuid(), -1L) == day || w.random.nextInt(14) != 0) return;
		if (come(p)) for (ServerPlayerEntity q : w.getPlayers()) if (q.squaredDistanceTo(p) < 160 * 160) MET.put(q.getUuid(), day);
	}
	private static boolean dark(ServerWorld w) { long t = w.getTimeOfDay() % 24000; return t > 13200 && t < 22400; }
	private static boolean open(ServerWorld w, BlockPos p) { for (int i = 0; i < 9; i++) { BlockPos q = p.add((i % 3 - 1) * 6, 0, (i / 3 - 1) * 6); if (!w.isChunkLoaded(q) || !w.getFluidState(q).isIn(FluidTags.WATER) || !w.getFluidState(q.down(2)).isIn(FluidTags.WATER) || !w.getBlockState(q.up()).isAir()) return false; } return true; }

	/** For the checks: no ship about. */
	public static void calm(ServerPlayerEntity p) { p.getServerWorld().getEntitiesByClass(GhostShip.class, p.getBoundingBox().expand(300), g -> true).forEach(net.minecraft.entity.Entity::discard); }
	public static boolean come(ServerPlayerEntity p) {
		ServerWorld w = p.getServerWorld(); if (!w.getEntitiesByClass(GhostShip.class, p.getBoundingBox().expand(200), g -> true).isEmpty()) return false;
		for (int i = 0; i < 48; i++) {
			double a = p.getRandom().nextDouble() * Math.TAU, d = 62 - i * .5; BlockPos at = BlockPos.ofFloored(p.getX() + Math.cos(a) * d, 0, p.getZ() + Math.sin(a) * d); if (!w.isChunkLoaded(at)) continue; at = w.getTopPosition(Heightmap.Type.MOTION_BLOCKING, at).down(); if (!open(w, at)) continue;
			GhostShip g = (GhostShip) TYPES.get("ghost_ship").create(w, SpawnReason.EVENT); g.refreshPositionAndAngles(at.getX() + .5, at.getY() - .1, at.getZ() + .5, (float) Math.toDegrees(Math.atan2(at.getX() - p.getX(), p.getZ() - at.getZ())), 0); w.spawnEntity(g);
			g.board(w, Critter.Species.GHOST_CAPTAIN); for (int k = 0; k < 5; k++) g.board(w, Critter.Species.DECKHAND);
			w.playSound(null, g.getX(), g.getY(), g.getZ(), SoundEvents.BLOCK_BELL_RESONATE, SoundCategory.HOSTILE, 6, .5f); p.sendMessage(Text.translatable("message.arachnophobia_nightmare.ghost.comes").formatted(Formatting.DARK_AQUA, Formatting.ITALIC), true); return true;
		}
		return false;
	}
	private void board(ServerWorld w, Critter.Species s) { Critter c = Arachnophobia.CRITTERS.get(s).create(w, SpawnReason.EVENT); c.refreshPositionAndAngles(getX(), getY() + 2, getZ(), getYaw(), 0); w.spawnEntity(c); c.startRiding(this, true); }
	static boolean crew(Entity e) { return e instanceof Critter c && (c.species == Critter.Species.DECKHAND || c.species == Critter.Species.GHOST_CAPTAIN); }

	@Override protected float whole() { return 400; }
	@Override protected double draft() { return .9 + Math.max(0, sunk) * .07; }
	@Override public boolean shouldSave() { return false; }
	@Override public ActionResult interact(PlayerEntity p, Hand hand) { return ActionResult.PASS; }
	@Override protected boolean canAddPassenger(Entity e) { return crew(e) && super.canAddPassenger(e); }
	@Override public boolean isSmallerThanBoat(Entity e) { return false; }

	@Override
	public void tick() {
		super.tick(); if (!(getWorld() instanceof ServerWorld w) || isRemoved()) return;
		if (sunk > 0) { sink(w); return; }
		LivingEntity prey = w.getClosestPlayer(getX(), getY(), getZ(), 120, e -> e instanceof ServerPlayerEntity p && p.isAlive() && !p.isCreative() && !p.isSpectator()); alone = prey == null ? alone + 1 : 0;
		if (!dark(w) || alone > 300 || stuck > 240) { fade(w); return; } if (prey == null) return;
		Vec3d to = prey.getPos().subtract(getPos()); double d = Math.hypot(to.x, to.z);
		// far away it comes straight on, near it goes round, broadside to him; now and then it closes in, so that the crew can leap
		double ring = age % 900 > 620 ? 7 : 24, lean = MathHelper.clamp((d - ring) / (ring / 2), -1, 1), want = Math.toDegrees(Math.atan2(-to.x, to.z)) + turn * (90 - lean * 80); setYaw(getYaw() + MathHelper.clamp(MathHelper.wrapDegrees((float) want - getYaw()), -1.7f, 1.7f));
		if (horizontalCollision) { if (stuck++ % 40 == 0) turn = -turn; } else stuck = Math.max(0, stuck - 2);
		setVelocity(getVelocity().add(getRotationVector(0, getYaw()).multiply(d > 45 ? .055 : .036)));
		if (--reload <= 0 && d < 44 && d > 6) { reload = 55 + random.nextInt(30); shoot(w, prey); }
		if (d < 13 && age % 30 == 0) leap(prey);
		if (age % 170 == 0) w.playSound(null, getX(), getY(), getZ(), age % 340 == 0 ? SoundEvents.BLOCK_BELL_USE : Arachnophobia.sound("h_moan"), SoundCategory.HOSTILE, 3, .5f);
	}
	/** The gun on his side; it aims where he will be, but not well. */
	private void shoot(ServerWorld w, LivingEntity prey) {
		Vec3d a = getRotationVector(0, getYaw()), s = new Vec3d(-a.z, 0, a.x); Vec3d to = prey.getPos().subtract(getPos()); double side = Math.signum(to.dotProduct(s)); Vec3d from = getPos().add(a.multiply(random.nextInt(3) * 1.4 - 1.1)).add(s.multiply(side * 2.9)).add(0, 1.8, 0); Entity aim = prey.getRootVehicle();
		double time = from.distanceTo(prey.getPos()) / 1.7; Vec3d at = aim.getPos().add(0, 1, 0).add(aim.getX() - aim.prevX, 0, aim.getZ() - aim.prevZ).add(aim.getVelocity().multiply(time * .8, 0, time * .8)).subtract(from); flash(w, from, at.normalize(), side); launch(w, this, from, at.normalize().add(0, time * .0058, 0), 1.7f, 2.4f, 11, false);
	}
	/** One of them jumps across. The captain goes last. */
	private void leap(LivingEntity prey) {
		Entity who = null; for (Entity e : getPassengerList()) if (e instanceof Critter c && (c.species == Critter.Species.DECKHAND || getPassengerList().size() == 1)) who = e; if (who == null) return;
		who.stopRiding(); who.setPosition(getX(), getY() + 2.6, getZ()); Vec3d to = prey.getPos().subtract(who.getPos()); double d = Math.max(1, Math.hypot(to.x, to.z)); who.setVelocity(to.x / d * Math.min(1.3, d * .11), .62, to.z / d * Math.min(1.3, d * .11)); who.velocityModified = true; ((Critter) who).setTarget(prey);
		getWorld().playSound(null, who.getBlockPos(), SoundEvents.ENTITY_DROWNED_AMBIENT, SoundCategory.HOSTILE, 1.4f, .6f);
	}

	@Override
	public boolean damage(ServerWorld w, DamageSource by, float amount) {
		if (sunk > 0 || isRemoved() || !(by.getAttacker() instanceof PlayerEntity p)) return false;
		if (strike(w, amount) <= 0) { sunk = 1; for (Entity e : java.util.List.copyOf(getPassengerList())) { e.stopRiding(); if (e instanceof Critter c) c.setTarget(p); } w.playSound(null, getX(), getY(), getZ(), SoundEvents.ENTITY_ELDER_GUARDIAN_DEATH, SoundCategory.HOSTILE, 5, .5f); for (ServerPlayerEntity q : w.getPlayers()) if (q.squaredDistanceTo(this) < 100 * 100) { q.addExperience(120); q.sendMessage(Text.translatable("message.arachnophobia_nightmare.ghost.sinks").formatted(Formatting.GOLD), true); } }
		else p.sendMessage(Text.translatable("message.arachnophobia_nightmare.ghost.hull", Math.max(1, Math.round(hull() / whole() * 100))).formatted(Formatting.DARK_AQUA), true);
		return true;
	}
	private void sink(ServerWorld w) {
		sunk++; setYaw(getYaw() + .8f); double top = surface(); if (Double.isNaN(top)) top = getY() + 1; Vec3d c = getPos(); w.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME, c.x, top + 1, c.z, 6, 2.4, 1.2, 2.4, .03); w.spawnParticles(ParticleTypes.BUBBLE_POP, c.x, top + .1, c.z, 24, 3, .1, 3, .05); if (sunk % 14 == 0) w.playSound(null, c.x, c.y, c.z, SoundEvents.ENTITY_ZOMBIE_BREAK_WOODEN_DOOR, SoundCategory.HOSTILE, 2, .5f);
		if (sunk < 90) return; for (ItemStack s : Materials.roll(w, "chests/ghost_ship", c, (ServerPlayerEntity) w.getClosestPlayer(this, 200))) { ItemEntity i = new ItemEntity(w, c.x + random.nextGaussian() * 1.6, top + .4, c.z + random.nextGaussian() * 1.6, s); i.setNeverDespawn(); i.setInvulnerable(true); w.spawnEntity(i); } discard();
	}
	private void fade(ServerWorld w) { for (Entity e : java.util.List.copyOf(getPassengerList())) e.discard(); w.spawnParticles(ParticleTypes.CLOUD, getX(), getY() + 2, getZ(), 160, 3, 3, 3, .02); discard(); }
}
