package dev.center.arachnophobia;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.MaceItem;
import net.minecraft.item.TridentItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** What a fighter has in him: breath for rolling and for the special blows, force for the powers of weapons and staffs. */
public final class Vigor {
	private Vigor() { }
	/** Price of a roll, ticks between two, ticks in which nothing touches the roller. */
	public static final int ROLL = 24, PAUSE = 14, UNTOUCHED = 9;
	public enum Blow { LUNGE(14, 1.25f), HEAVY(26, 1.5f), SPIN(18, 1.05f); final int price; final float times; Blow(int price, float times) { this.price = price; this.times = times; } }

	private static final class Self { float breath = 100, force = 100; long tired, rolled = -999, heavy = -999, slow; boolean dodged; int told = -1; }
	private static final Map<UUID, Self> ALL = new ConcurrentHashMap<>();
	private record Late(ServerPlayerEntity by, LivingEntity at, Blow blow) { }
	private static final List<Late> LATE = new ArrayList<>();
	/** Client: what the server last said, 0..100. */
	public static int breath = 100, force = 100;

	private static Self of(PlayerEntity p) { return ALL.computeIfAbsent(p.getUuid(), k -> new Self()); }
	private static boolean free(PlayerEntity p) { return p.isCreative(); }

	static void register() {
		ServerLifecycleEvents.SERVER_STOPPED.register(s -> { ALL.clear(); LATE.clear(); });
		ServerPlayConnectionEvents.DISCONNECT.register((h, s) -> ALL.remove(h.player.getUuid()));
		ServerTickEvents.END_SERVER_TICK.register(s -> {
			for (Late l : LATE) finish(l); LATE.clear();
			for (ServerPlayerEntity p : s.getPlayerManager().getPlayerList()) {
				Self q = of(p); long now = p.getServerWorld().getTime(); if (now > q.tired || q.tired > now + 200) q.breath = Math.min(100, q.breath + 1.1f); q.force = Math.min(100, q.force + .3f);
				if (q.slow > 0 && now > q.slow) { q.slow = 0; put(p, EntityAttributes.ATTACK_SPEED, 0); }
				int say = (int) q.breath << 8 | (int) q.force; if (say != q.told && p.age % 3 == 0) { q.told = say; Net.send(p, new Net.Breath((int) q.breath, (int) q.force)); }
			}
		});
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((e, source, amount) -> {
			if (!(e instanceof ServerPlayerEntity p) || source.getAttacker() == null || source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) return true; Self q = of(p); ServerWorld w = p.getServerWorld(); long ago = w.getTime() - q.rolled; if (ago < 0 || ago > UNTOUCHED) return true;
			if (!q.dodged) { q.dodged = true; q.force = Math.min(100, q.force + 12); w.playSound(null, p.getBlockPos(), SoundEvents.ENTITY_PLAYER_ATTACK_NODAMAGE, SoundCategory.PLAYERS, 1, 1.7f); Fx.at(w, Fx.Kind.RING, Fx.MOON, p.getPos().add(0, .1, 0), 1.6, 10); tell(p, "dodge", Formatting.AQUA); }
			return false;
		});
		AttackEntityCallback.EVENT.register((p, world, hand, target, hit) -> {
			if (!(p instanceof ServerPlayerEntity s) || !(target instanceof LivingEntity t) || p.isSpectator() || p.hasVehicle() || !weapon(p.getMainHandStack()) || p.getAttackCooldownProgress(.5f) < .9f || t instanceof Tamed m && m.owner() != null) return ActionResult.PASS;
			Self q = of(p); long ago = world.getTime() - q.rolled; Blow b = ago >= 0 && ago <= 16 ? Blow.SPIN : p.isSprinting() ? Blow.LUNGE : p.isSneaking() ? Blow.HEAVY : null;
			if (b == null || !breathe(p, b.price)) return ActionResult.PASS;
			put(s, EntityAttributes.ATTACK_DAMAGE, b.times - 1 + (b == Blow.HEAVY && p.getMainHandStack().getItem() instanceof AxeItem ? .15 : 0)); if (b == Blow.HEAVY) q.heavy = world.getTime(); LATE.add(new Late(s, t, b)); return ActionResult.PASS; // the blow itself is struck by the game right after this
		});
	}

	public static boolean weapon(ItemStack s) { return !(s.getItem() instanceof Titan.Colossal) && (s.isIn(ItemTags.SWORDS) || s.isIn(ItemTags.AXES) || s.getItem() instanceof Arsenal.Relic || s.getItem() instanceof MaceItem || s.getItem() instanceof TridentItem); }
	private static boolean named(ItemStack s, String... of) { String n = Registries.ITEM.getId(s.getItem()).getPath(); for (String k : of) if (n.contains(k)) return true; return false; }
	/** With such a one the lunge goes through several. */
	public static boolean pole(ItemStack s) { return s.getItem() instanceof TridentItem || named(s, "spear", "lance", "pike", "glaive", "halberd", "harpoon"); }
	/** With such a one the heavy blow shakes the ground. */
	public static boolean blunt(ItemStack s) { return s.getItem() instanceof MaceItem || named(s, "mace", "maul", "hammer", "club", "anchor"); }
	/** Whether this blow of his is the heavy one. */
	static boolean heavy(PlayerEntity p) { return of(p).heavy == p.getWorld().getTime(); }

	private static void put(ServerPlayerEntity p, RegistryEntry<EntityAttribute> what, double by) { var a = p.getAttributeInstance(what); if (a == null) return; a.removeModifier(Arachnophobia.id("blow")); if (by != 0) a.addTemporaryModifier(new EntityAttributeModifier(Arachnophobia.id("blow"), by, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)); }
	private static void tell(PlayerEntity p, String what, Formatting f) { p.sendMessage(Text.translatable("say." + Arachnophobia.ID + "." + what).formatted(f), true); }

	private static void finish(Late l) {
		ServerPlayerEntity p = l.by; put(p, EntityAttributes.ATTACK_DAMAGE, 0); if (!p.isAlive()) return; ServerWorld w = p.getServerWorld(); ItemStack s = p.getMainHandStack(); Vec3d way = Arsenal.flat(p), c = p.getPos().add(0, 1, 0); float force = (float) p.getAttributeValue(EntityAttributes.ATTACK_DAMAGE);
		switch (l.blow) {
			case LUNGE -> {
				Arsenal.push(p, way.multiply(.42), 0); w.playSound(null, p.getBlockPos(), SoundEvents.ITEM_TRIDENT_RIPTIDE_1.value(), SoundCategory.PLAYERS, .5f, 1.7f); boolean far = pole(s); Fx.at(w, Fx.Kind.BEAM, Fx.MOON, c, c.add(way.multiply(far ? 5.5 : 3)), .16, 7);
				if (far) for (LivingEntity e : Arsenal.around(w, p, c.add(way.multiply(3)), 3)) { Vec3d d = Fx.middle(e).subtract(c).multiply(1, 0, 1); if (e != l.at && d.dotProduct(way) > 0 && d.subtract(way.multiply(d.dotProduct(way))).length() < .8 + e.getWidth() / 2) Arsenal.hurt(w, p, e, force * .7f); }
			}
			case HEAVY -> {
				Self q = of(p); q.slow = w.getTime() + 24; put(p, EntityAttributes.ATTACK_SPEED, -.35); w.playSound(null, p.getBlockPos(), SoundEvents.ENTITY_PLAYER_ATTACK_KNOCKBACK, SoundCategory.PLAYERS, 1, .6f); Vec3d at = l.at.getPos(); Fx.at(w, Fx.Kind.SLASH, Fx.GOLD, Fx.middle(l.at), way.add(0, -.5, 0), 1.6 + l.at.getWidth() * .5, 10);
				if (blunt(s)) { Fx.at(w, Fx.Kind.CRACK, Fx.GOLD, at, 2.4, 50); Fx.at(w, Fx.Kind.RING, Fx.GOLD, at, 3, 12); for (LivingEntity e : Arsenal.around(w, p, at, 2.8)) { if (e != l.at) Arsenal.hurt(w, p, e, force * .5f); Arsenal.give(e, StatusEffects.SLOWNESS, 40, 3, p); } }
				else if (l.at.getWidth() < 2) Arsenal.push(l.at, way.multiply(.5), .12);
			}
			case SPIN -> { w.playSound(null, p.getBlockPos(), SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 1, .8f); Fx.at(w, Fx.Kind.WHIRL, Fx.MOON, c, 3.2, 10); for (LivingEntity e : Arsenal.around(w, p, c, 3.2)) if (e != l.at) { Arsenal.hurt(w, p, e, force * .8f); Arsenal.push(e, e.getPos().subtract(p.getPos()).multiply(1, 0, 1).normalize().multiply(.3), .1); } }
		}
	}

	/** Takes so much breath, if there is so much. */
	private static boolean breathe(PlayerEntity p, int price) { Self q = of(p); if (free(p)) return true; if (q.breath < price) return false; q.breath -= price; q.tired = p.getWorld().getTime() + 14; return true; }

	static void roll(ServerPlayerEntity p, float yaw) {
		Self q = of(p); long now = p.getServerWorld().getTime(); if (!Float.isFinite(yaw) || !p.isAlive() || p.isSpectator() || p.hasVehicle() || p.isSleeping() || p.isGliding() || now - q.rolled >= 0 && now - q.rolled < PAUSE || !breathe(p, ROLL)) return;
		q.rolled = now; q.dodged = false; p.getServerWorld().playSound(null, p.getBlockPos(), SoundEvents.ENTITY_PLAYER_ATTACK_WEAK, SoundCategory.PLAYERS, .7f, .7f);
		for (ServerPlayerEntity o : PlayerLookup.tracking(p)) Net.send(o, new Net.Rolled(p.getId(), yaw)); Net.send(p, new Net.Rolled(p.getId(), yaw));
	}

	/** What a power costs: the longer it rests, the more it takes. */
	public static int price(Arsenal.Power p) { return MathHelper.clamp(Math.round(p.rest * .42f), 8, 60); }
	static boolean can(PlayerEntity p, int price) { return free(p) || (p.getWorld().isClient ? force : of(p).force) >= price; }
	static void spend(PlayerEntity p, int price) { if (!free(p) && !p.getWorld().isClient) of(p).force = Math.max(0, of(p).force - price); }
	static void dry(PlayerEntity p) { if (p.getWorld().isClient) return; tell(p, "dry", Formatting.BLUE); p.getWorld().playSound(null, p.getBlockPos(), SoundEvents.BLOCK_CANDLE_EXTINGUISH, SoundCategory.PLAYERS, .8f, .8f); }
}
