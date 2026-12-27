package dev.center.arachnophobia;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.CatEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;

/** A cat in one's arms. While it is carried it is part of the player himself, so no portal, no teleport and no death can part them. */
public final class Arms {
	private Arms() { }
	public static final AttachmentType<NbtCompound> HELD = AttachmentRegistry.create(Arachnophobia.id("held"), b -> b.persistent(NbtCompound.CODEC).copyOnDeath().syncWith(PacketCodecs.NBT_COMPOUND, AttachmentSyncPredicate.all()));

	public static boolean holds(PlayerEntity p) { NbtCompound n = p.getAttached(HELD); return n != null && !n.isEmpty(); }
	private static boolean mine(PlayerEntity p, Entity e) { return e instanceof MobEntity m && m.isAlive() && !m.hasPassengers() && !m.hasVehicle() && (e instanceof CatEntity c && c.isOwner(p) || e instanceof Critter k && k.species.lap() && p.getUuid().equals(k.owner())); }

	static void register() {
		UseEntityCallback.EVENT.register((p, w, hand, e, hit) -> {
			if (hand != Hand.MAIN_HAND || p.isSpectator() || !p.isSneaking() || !p.getMainHandStack().isEmpty() || holds(p) || !mine(p, e)) return ActionResult.PASS;
			if (p instanceof ServerPlayerEntity q) lift(q, (MobEntity) e); return ActionResult.SUCCESS;
		});
		UseBlockCallback.EVENT.register((p, w, hand, hit) -> {
			if (hand != Hand.MAIN_HAND || p.isSpectator() || !p.isSneaking() || !p.getMainHandStack().isEmpty() || !holds(p)) return ActionResult.PASS;
			if (p instanceof ServerPlayerEntity q) { Vec3d at = Vec3d.ofBottomCenter(hit.getBlockPos().offset(hit.getSide())); if (!put(q, at)) q.sendMessage(Text.translatable("message.arachnophobia_nightmare.no_room"), true); } return ActionResult.SUCCESS;
		});
		ServerTickEvents.END_WORLD_TICK.register(w -> { if (w.getTime() % 40 == 0) for (ServerPlayerEntity p : w.getPlayers()) if (holds(p)) { Fear.add(p, .012f); if (w.random.nextInt(4) == 0) w.playSound(null, p.getX(), p.getY() + 1, p.getZ(), SoundEvents.ENTITY_CAT_PURR, SoundCategory.NEUTRAL, .6f, 1); } });
	}

	static void lift(ServerPlayerEntity p, MobEntity e) {
		if (e instanceof Critter c) { c.stay(false); c.setTarget(null); } e.detachLeash();
		NbtCompound n = new NbtCompound(); if (!e.saveSelfNbt(n)) return;
		p.setAttached(HELD, n); e.discard();
		p.getServerWorld().playSound(null, p.getBlockPos(), e instanceof CatEntity || e instanceof Critter c && c.species.cat() ? SoundEvents.ENTITY_CAT_PURREOW : SoundEvents.ENTITY_FOX_SNIFF, SoundCategory.NEUTRAL, 1, 1); p.sendMessage(Text.translatable("message.arachnophobia_nightmare.lifted", e.getName()), true);
	}
	/** False: it does not fit there and stays in the arms. */
	static boolean put(ServerPlayerEntity p, Vec3d at) {
		ServerWorld w = p.getServerWorld(); NbtCompound n = p.getAttached(HELD); if (n == null) return true;
		Entity e = EntityType.getEntityFromNbt(n, w, SpawnReason.LOAD).orElse(null); if (e == null) { p.removeAttached(HELD); return true; } // a creature of a mod that is gone
		e.refreshPositionAndAngles(at.x, at.y, at.z, p.getYaw(), 0); e.setVelocity(Vec3d.ZERO); e.fallDistance = 0; if (!w.isSpaceEmpty(e) || !w.spawnEntity(e)) return false;
		p.removeAttached(HELD); if (e instanceof MobEntity m) m.playAmbientSound(); return true;
	}
}
