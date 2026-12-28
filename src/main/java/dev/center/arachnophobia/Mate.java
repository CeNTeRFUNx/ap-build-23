package dev.center.arachnophobia;

import java.util.UUID;

import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;

/** One of the six-eyed who walks with a player: fights beside him, carries, learns, and dies once. */
public final class Mate {
	public static final int PRICE = 20, MOST = 10;
	private static final int NAMES = 16;
	public final UUID owner; private final int name; int xp; boolean stay; final SimpleInventory bag = new SimpleInventory(27);
	Mate(UUID owner, int name) { this.owner = owner; this.name = name; }

	static void register() {
		ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((p, from, to) -> { for (Folk f : from.getEntitiesByType(net.minecraft.util.TypeFilter.instanceOf(Folk.class), f -> f.isAlive() && f.mate != null && !f.mate.stay && f.mate.owner.equals(p.getUuid()))) f.teleportTo(new net.minecraft.world.TeleportTarget(to, p.getPos(), net.minecraft.util.math.Vec3d.ZERO, p.getYaw(), 0, net.minecraft.world.TeleportTarget.NO_OP)); });
	}
	public int level() { int l = 1; while (l < MOST && xp >= need(l + 1)) l++; return l; }
	static int need(int level) { return level * level * 9 - 9; }
	Text title() { return Text.translatable("mate.arachnophobia_nightmare.title", Text.translatable("mate.arachnophobia_nightmare.name." + name), level()); }

	/** Crouching, emeralds in the hand. Answers whether somebody agreed. */
	public static boolean hire(Folk f, ServerPlayerEntity p) {
		ItemStack s = p.getMainHandStack(); if (f.mate != null || f.species != Critter.Species.SILKGUARD && f.species != Critter.Species.TRAPPER || !s.isOf(Items.EMERALD) || !p.isSneaking()) return false;
		if (Folk.fame(p) < 0 || s.getCount() < PRICE && !p.isCreative()) { p.sendMessage(Text.translatable("mate.arachnophobia_nightmare.price", PRICE).formatted(Formatting.GRAY), true); return true; }
		for (ServerWorld w : p.getServer().getWorlds()) for (net.minecraft.entity.Entity e : w.iterateEntities()) if (e instanceof Folk o && o.isAlive() && o.mate != null && o.mate.owner.equals(p.getUuid())) { p.sendMessage(Text.translatable("mate.arachnophobia_nightmare.one").formatted(Formatting.GRAY), true); return true; }
		s.decrementUnlessCreative(PRICE, p); f.mate = new Mate(p.getUuid(), p.getRandom().nextInt(NAMES)); f.mate.grow(f, true); f.setPersistent(); for (String t : java.util.List.copyOf(f.getCommandTags())) f.removeCommandTag(t);
		p.sendMessage(Text.translatable("mate.arachnophobia_nightmare.hired", f.mate.title()).formatted(Formatting.GOLD), false); p.sendMessage(Text.translatable("mate.arachnophobia_nightmare.how").formatted(Formatting.GRAY), false); f.playSound(f.getYesSound(), 1, 1); return true;
	}
	boolean use(Folk f, ServerPlayerEntity p) {
		if (!p.getUuid().equals(owner)) { p.sendMessage(Text.translatable("mate.arachnophobia_nightmare.other").formatted(Formatting.GRAY), true); return true; } ItemStack s = p.getMainHandStack(); var food = s.get(DataComponentTypes.FOOD);
		if (food != null && f.getHealth() < f.getMaxHealth()) { f.heal(food.nutrition() * 1.5f); s.decrementUnlessCreative(1, p); f.playSound(SoundEvents.ENTITY_GENERIC_EAT.value(), 1, 1); ((ServerWorld) f.getWorld()).spawnParticles(ParticleTypes.HEART, f.getX(), f.getY() + 2.1, f.getZ(), 3, .3, .2, .3, 0); return true; }
		if (p.isSneaking()) { stay = !stay; f.getNavigation().stop(); f.setTarget(null); p.sendMessage(Text.translatable("mate.arachnophobia_nightmare." + (stay ? "stay" : "follow"), f.getDisplayName()).formatted(Formatting.GRAY), true); return true; }
		p.openHandledScreen(new SimpleNamedScreenHandlerFactory((id, inv, who) -> GenericContainerScreenHandler.createGeneric9x3(id, inv, bag), f.getDisplayName())); return true;
	}
	/** Health and strength follow the level; the name says which. */
	private void grow(Folk f, boolean heal) {
		int l = level(); var h = f.getAttributeInstance(EntityAttributes.MAX_HEALTH); var d = f.getAttributeInstance(EntityAttributes.ATTACK_DAMAGE); var a = f.getAttributeInstance(EntityAttributes.ARMOR); if (h != null) h.setBaseValue(40 + 6 * l); if (d != null) d.setBaseValue(6 + 1.1 * l); if (a != null) a.setBaseValue(4 + l); f.setCustomName(title()); f.setCustomNameVisible(true); if (heal) f.setHealth(f.getMaxHealth());
	}
	void killed(Folk f, LivingEntity e) {
		int was = level(); xp += Math.max(1, (int) (e.getMaxHealth() / 12)); int now = level(); if (now == was) return; grow(f, true); if (f.getWorld() instanceof ServerWorld w) { w.spawnParticles(ParticleTypes.TOTEM_OF_UNDYING, f.getX(), f.getY() + 1.4, f.getZ(), 24, .4, .7, .4, .2); if (w.getPlayerByUuid(owner) instanceof ServerPlayerEntity p) p.sendMessage(Text.translatable("mate.arachnophobia_nightmare.level", f.getDisplayName(), now).formatted(Formatting.GOLD), false); } f.playSound(SoundEvents.ENTITY_PLAYER_LEVELUP, .8f, 1.1f);
	}
	void tick(ServerWorld w, Folk f) {
		if (f.age % 10 != 0) return; f.setPositionTarget(f.getBlockPos(), -1); if (!(w.getPlayerByUuid(owner) instanceof ServerPlayerEntity p) || !p.isAlive() || p.isSpectator()) return; double d = f.squaredDistanceTo(p); LivingEntity t = f.getTarget();
		if (t == null || !t.isAlive() || t.squaredDistanceTo(p) > 24 * 24) { t = foe(f, p, p.getAttacker()) ? p.getAttacker() : p.age - p.getLastAttackTime() < 200 && foe(f, p, p.getAttacking()) ? p.getAttacking() : null; f.setTarget(t); }
		if (stay) { if (t == null) f.getNavigation().stop(); return; }
		if (d > 26 * 26) { BlockPos b = spot(w, f, p); if (b != null) { f.refreshPositionAndAngles(b.getX() + .5, b.getY(), b.getZ() + .5, f.getYaw(), 0); f.getNavigation().stop(); f.setTarget(null); } return; }
		if (t == null) { if (d > 5 * 5) f.getNavigation().startMovingTo(p, d > 144 ? 1.45 : 1.15); else if (d < 3.4 * 3.4) f.getNavigation().stop(); }
	}
	private static boolean foe(Folk f, ServerPlayerEntity p, LivingEntity e) { return e != null && e != f && e.isAlive() && !(e instanceof PlayerEntity) && !(e instanceof Folk) && Arsenal.foe(p).test(e) && f.squaredDistanceTo(e) < 28 * 28; }
	private static BlockPos spot(ServerWorld w, Folk f, ServerPlayerEntity p) {
		for (int i = 0; i < 20; i++) { BlockPos b = p.getBlockPos().add(w.random.nextInt(7) - 3, w.random.nextInt(3) - 1, w.random.nextInt(7) - 3); if (w.getBlockState(b.down()).isSideSolidFullSquare(w, b.down(), net.minecraft.util.math.Direction.UP) && w.isSpaceEmpty(f, f.getDimensions(f.getPose()).getBoxAt(b.toBottomCenterPos()))) return b; }
		if (p.isOnGround()) return null; BlockPos top = w.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, p.getBlockPos()); return w.getFluidState(top.down()).isEmpty() ? top : null;
	}
	/** He is gone for good; what he carried stays, and a cross. */
	void died(ServerWorld w, Folk f) {
		net.minecraft.util.ItemScatterer.spawn(w, f, bag); BlockPos b = f.getBlockPos(); if (w.getBlockState(b).isReplaceable() && w.getFluidState(b).isEmpty() && w.getBlockState(b.down()).isSideSolidFullSquare(w, b.down(), net.minecraft.util.math.Direction.UP)) w.setBlockState(b, Props.ALL.get("grave_cross").getDefaultState());
		if (w.getPlayerByUuid(owner) instanceof ServerPlayerEntity p) p.sendMessage(Text.translatable("mate.arachnophobia_nightmare.dead", f.getDisplayName(), b.getX(), b.getY(), b.getZ()).formatted(Formatting.RED), false);
	}
	NbtCompound save(net.minecraft.registry.RegistryWrapper.WrapperLookup l) { NbtCompound n = new NbtCompound(); n.putUuid("owner", owner); n.putInt("name", name); n.putInt("xp", xp); n.putBoolean("stay", stay); n.put("bag", bag.toNbtList(l)); return n; }
	static Mate load(NbtCompound n, net.minecraft.registry.RegistryWrapper.WrapperLookup l) { if (!n.containsUuid("owner")) return null; Mate m = new Mate(n.getUuid("owner"), n.getInt("name")); m.xp = n.getInt("xp"); m.stay = n.getBoolean("stay"); m.bag.readNbtList(n.getList("bag", NbtElement.COMPOUND_TYPE), l); return m; }
}
