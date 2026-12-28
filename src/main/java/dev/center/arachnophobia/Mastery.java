package dev.center.arachnophobia;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import com.mojang.serialization.Codec;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/** What a hunter learns: points for lords, errands and outposts; three branches of five steps, each step with something of its own. */
public final class Mastery {
	private Mastery() { }
	public static final int BLADE = 0, SNARE = 1, VENOM = 2, STEPS = 5;
	/** What a step costs. */
	public static final int[] COST = {1, 2, 2, 3, 4};
	private static final AttachmentType<List<Integer>> STATE = AttachmentRegistry.<List<Integer>>builder().persistent(Codec.INT.listOf()).copyOnDeath().buildAndRegister(Arachnophobia.id("mastery"));
	/** Free points, then the three branches. */
	private static List<Integer> state(ServerPlayerEntity p) { List<Integer> l = p.getAttached(STATE); return l == null || l.size() != 4 ? List.of(0, 0, 0, 0) : l; }
	public static int rank(ServerPlayerEntity p, int branch) { return state(p).get(branch + 1); }
	public static int points(ServerPlayerEntity p) { return state(p).getFirst(); }

	public static void earn(ServerPlayerEntity p, int n) {
		List<Integer> l = new ArrayList<>(state(p)); if (l.get(1) + l.get(2) + l.get(3) == 3 * STEPS) return; l.set(0, l.getFirst() + n); p.setAttached(STATE, List.copyOf(l));
		p.sendMessage(Text.translatable("mastery.arachnophobia_nightmare.earned", n, l.getFirst()).formatted(Formatting.GOLD), false);
	}
	/** Answers whether the step was taken. */
	public static boolean learn(ServerPlayerEntity p, int branch) {
		if (branch < 0 || branch > 2) return false; List<Integer> l = new ArrayList<>(state(p)); int r = l.get(branch + 1); if (r >= STEPS || l.getFirst() < COST[r]) return false;
		l.set(0, l.getFirst() - COST[r]); l.set(branch + 1, r + 1); p.setAttached(STATE, List.copyOf(l)); p.getServerWorld().playSound(null, p.getBlockPos(), SoundEvents.BLOCK_ENCHANTMENT_TABLE_USE, SoundCategory.PLAYERS, 1, .8f + r * .1f); return true;
	}
	private static void show(ServerPlayerEntity p) { List<Integer> l = state(p); Net.send(p, new Net.Learned(l.get(0), l.get(1), l.get(2), l.get(3))); }

	private static final class Bane { int ticks, power, rank; ServerPlayerEntity by; }
	private static final Map<LivingEntity, Bane> BANE = new WeakHashMap<>();
	private static final Map<LivingEntity, Long> CAUGHT = new WeakHashMap<>();
	private static final Map<ServerPlayerEntity, int[]> HITS = new WeakHashMap<>();
	private record Trap(ServerWorld world, Vec3d at, ServerPlayerEntity by, long until) { }
	private static final List<Trap> TRAPS = new ArrayList<>();
	private static boolean own; // our own additions do not count as blows

	static void register() {
		ServerPlayNetworking.registerGlobalReceiver(Net.Learn.ID, (m, c) -> { ServerPlayerEntity p = c.player(); if (!p.isAlive() || p.isSpectator()) return; if (m.what() == Net.Learn.SNARE) { lay(p); return; } if (m.what() == Net.Learn.SHOW || learn(p, m.what())) show(p); });
		ServerLivingEntityEvents.AFTER_DAMAGE.register((e, source, base, taken, blocked) -> { if (!own && taken > 0 && e.isAlive() && source.getAttacker() instanceof ServerPlayerEntity p && source.getSource() != null && e != p && e.getWorld() instanceof ServerWorld w && Arsenal.foe(p).test(e)) { own = true; try { blow(w, p, e, taken, source.getSource() == p); } finally { own = false; } } });
		ServerLivingEntityEvents.AFTER_DEATH.register((e, source) -> {
			Bane b = BANE.remove(e); if (b != null && b.rank >= 4 && e.getWorld() instanceof ServerWorld w && b.by.isAlive()) { Fx.at(w, Fx.Kind.SPLASH, Fx.VENOM, Fx.middle(e), 2.4, 20); for (LivingEntity q : w.getEntitiesByClass(LivingEntity.class, e.getBoundingBox().expand(4), q -> q != e && Arsenal.foe(b.by).test(q))) poison(b.by, q, b.power); }
			if (source.getAttacker() instanceof ServerPlayerEntity p && rank(p, BLADE) >= 4) p.heal(3);
		});
		ServerTickEvents.END_WORLD_TICK.register(Mastery::tick);
	}
	private static void blow(ServerWorld w, ServerPlayerEntity p, LivingEntity e, float taken, boolean hand) {
		int b = rank(p, BLADE), v = rank(p, VENOM); float more = b > 0 ? taken * (b > 1 ? .12f : .06f) : 0; if (b > 2 && e.getHealth() < e.getMaxHealth() * .3f) more += taken * .25f;
		if (b > 4 && hand) { int[] n = HITS.computeIfAbsent(p, k -> new int[1]); if (++n[0] % 5 == 0) { more += taken; Fx.at(w, Fx.Kind.SLASH, Fx.GOLD, Fx.middle(e), p.getRotationVec(1), 1.4 + e.getWidth(), 9); w.playSound(null, e.getBlockPos(), SoundEvents.ENTITY_PLAYER_ATTACK_CRIT, SoundCategory.PLAYERS, 1, .7f); } }
		if (CAUGHT.getOrDefault(e, 0L) > w.getTime()) more += taken * .25f;
		if (more > .1f) Arsenal.extra(w, e, p, more); if (v > 0 && e.isAlive()) poison(p, e, 1);
	}
	private static void poison(ServerPlayerEntity p, LivingEntity e, int power) { int r = rank(p, VENOM); Bane b = BANE.computeIfAbsent(e, k -> new Bane()); b.by = p; b.rank = r; b.ticks = r > 1 ? 100 : 60; b.power = Math.min(r > 2 ? 3 : 1, b.power + power); if (r > 4) Arsenal.give(e, StatusEffects.WEAKNESS, 100, 1, p); }

	/** A web at the feet; whoever steps on it stays there for a while. */
	public static boolean lay(ServerPlayerEntity p) {
		int r = rank(p, SNARE); if (r == 0 || !p.isOnGround() || p.getItemCooldownManager().isCoolingDown(Content.STRONG_SILK.getDefaultStack())) return false; List<Trap> mine = new ArrayList<>(TRAPS.stream().filter(t -> t.by == p).toList());
		while (mine.size() >= (r > 4 ? 3 : r > 1 ? 2 : 1)) TRAPS.remove(mine.removeFirst());
		ServerWorld w = p.getServerWorld(); TRAPS.add(new Trap(w, p.getPos(), p, w.getTime() + 900)); p.getItemCooldownManager().set(Content.STRONG_SILK.getDefaultStack(), r > 3 ? 160 : 260); w.playSound(null, p.getBlockPos(), SoundEvents.BLOCK_COBWEB_PLACE, SoundCategory.PLAYERS, 1, .8f); return true;
	}
	private static void tick(ServerWorld w) {
		if (w.getTime() % 20 == 0) for (Map.Entry<LivingEntity, Bane> q : List.copyOf(BANE.entrySet())) { LivingEntity e = q.getKey(); Bane b = q.getValue(); if (e == null || e.getWorld() != w) continue; if (!e.isAlive() || (b.ticks -= 20) < 0 || b.by.isRemoved()) { BANE.remove(e); continue; } own = true; try { Arsenal.extra(w, e, b.by, b.power * (e.getMaxHealth() > 150 ? 1.6f : 1f)); } finally { own = false; } w.spawnParticles(net.minecraft.particle.ParticleTypes.ITEM_SLIME, e.getX(), e.getBodyY(.6), e.getZ(), 3 * b.power, e.getWidth() * .3, .3, e.getWidth() * .3, 0); }
		if (w.getTime() % 20 == 0) for (ServerPlayerEntity p : w.getPlayers()) if (rank(p, VENOM) > 2 && p.hasStatusEffect(StatusEffects.POISON)) p.removeStatusEffect(StatusEffects.POISON);
		if (w.getTime() % 4 != 0 || TRAPS.isEmpty()) return;
		for (Trap t : List.copyOf(TRAPS)) {
			if (t.world != w) continue; if (t.until < w.getTime() || t.by.isRemoved()) { TRAPS.remove(t); continue; }
			if ((t.until - w.getTime()) % 40 < 4) Fx.at(w, Fx.Kind.WEB, Fx.WEB, t.at.add(0, .06, 0), 1.5, 44);
			List<LivingEntity> l = w.getEntitiesByClass(LivingEntity.class, new Box(t.at, t.at).expand(1.5, 1.2, 1.5), e -> e.isAlive() && Arsenal.foe(t.by).test(e)); if (l.isEmpty()) continue; TRAPS.remove(t); int r = rank(t.by, SNARE);
			if (r > 4) l = w.getEntitiesByClass(LivingEntity.class, new Box(t.at, t.at).expand(4, 2, 4), e -> e.isAlive() && Arsenal.foe(t.by).test(e));
			for (LivingEntity e : l) { boolean great = e.getMaxHealth() > 150; Arsenal.give(e, StatusEffects.SLOWNESS, great ? 40 : 90, great ? 3 : 9, t.by); own = true; try { Arsenal.extra(w, e, t.by, r > 2 ? 9 : 5); } finally { own = false; } if (r > 2) Arsenal.give(e, StatusEffects.WEAKNESS, 90, 0, t.by); if (r > 3) CAUGHT.put(e, w.getTime() + 100); Fx.at(w, Fx.Kind.THREAD, Fx.WEB, t.at, Fx.middle(e).subtract(t.at), .2, 30); }
			Fx.at(w, Fx.Kind.WEB, Fx.WEB, t.at.add(0, .1, 0), r > 4 ? 4 : 2, 50); w.playSound(null, BlockPos.ofFloored(t.at), SoundEvents.BLOCK_COBWEB_BREAK, SoundCategory.PLAYERS, 1.6f, .6f);
		}
	}
}
