package dev.center.arachnophobia;

import java.util.List;
import java.util.Map;

import com.mojang.serialization.Codec;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

/** The road from the weakest lord to the last one, and how a lord counts those who came for him. */
public final class Lords {
	private Lords() { }
	/** Nine steps; the book shows them in this order. */
	public static final List<List<String>> STEPS = List.of(
			List.of("hive", "colossus", "skullback", "broodmother", "twin"),
			List.of("reaper", "thousand", "abyss", "boneking"),
			List.of("antqueen", "mantisdragon", "serpentmother", "scolomother"),
			List.of("swarmqueen", "deadlamp", "tidelord", "jungle_king"),
			List.of("pharaoh", "pyremarshal", "titanoboa", "elderpede"),
			List.of("snow_moose", "croc_king", "tyrant_rex", "megalodon", "kraken", "keeper", "wreckback", "siegebreaker", "chained_king"),
			List.of("voidmother", "progenitor", "fateweaver"),
			List.of("skeletonking", "creeperking", "enderking", "greatknight", "scarablord", "goldface", "towerkeeper", "blazeking", "piglinking"),
			List.of("wyrm", "satan", "skylord", "abysslord", "islekaiju", "enddragon"));
	/** How many steps have been paid for; one more when the crown is given. */
	private static final AttachmentType<Integer> PAID = AttachmentRegistry.create(Arachnophobia.id("lords_paid"), b -> b.persistent(Codec.INT).copyOnDeath());

	static void register() {
		ServerLivingEntityEvents.AFTER_DEATH.register((dead, source) -> {
			if (!(dead.getWorld() instanceof ServerWorld w)) return; String id = id(dead); if (STEPS.stream().noneMatch(s -> s.contains(id))) return;
			for (ServerPlayerEntity p : w.getPlayers(p -> p.isAlive() && !p.isSpectator() && p.squaredDistanceTo(dead) < 72 * 72)) { if (p != source.getAttacker()) Gift.count(p, dead.getType()); told(p, id); Mastery.earn(p, Gift.tally(p).getOrDefault(id, 0) <= 1 ? 2 : 1); }
		});
		ServerPlayConnectionEvents.JOIN.register((h, sender, server) -> server.execute(() -> pay(h.player)));
	}
	private static String id(LivingEntity e) { Identifier i = Registries.ENTITY_TYPE.getId(e.getType()); return i.getNamespace().equals(Arachnophobia.ID) ? i.getPath() : ""; }
	/** The first one still alive, or null. */
	public static String next(Map<String, Integer> tally) { for (List<String> s : STEPS) for (String q : s) if (tally.getOrDefault(q, 0) == 0) return q; return null; }
	public static int slain(Map<String, Integer> tally) { int n = 0; for (List<String> s : STEPS) for (String q : s) if (tally.getOrDefault(q, 0) > 0) n++; return n; }
	public static int all() { return STEPS.stream().mapToInt(List::size).sum(); }

	private static void told(ServerPlayerEntity p, String id) {
		Map<String, Integer> t = Gift.tally(p); if (t.getOrDefault(id, 0) == 1) {
			String n = next(t); MutableText m = Text.translatable("message.arachnophobia_nightmare.lord", slain(t), all()).formatted(Formatting.GOLD);
			if (n != null) m.append(" ").append(Text.translatable("message.arachnophobia_nightmare.lord.next", Text.translatable("entity.arachnophobia_nightmare." + n).formatted(Formatting.RED), Text.translatable("lord.arachnophobia_nightmare." + n)).formatted(Formatting.GRAY));
			p.sendMessage(m, false);
		}
		pay(p);
	}
	/** For every step walked to its end, once; for the whole road, the crown. */
	static void pay(ServerPlayerEntity p) {
		Map<String, Integer> t = Gift.tally(p); int paid = p.getAttachedOrElse(PAID, 0), full = 0; for (List<String> s : STEPS) if (s.stream().allMatch(q -> t.getOrDefault(q, 0) > 0)) full++;
		if (full <= paid) return;
		for (int i = paid; i < full; i++) { p.giveOrDropStack(new ItemStack(Materials.get("lord_seal"))); p.giveOrDropStack(new ItemStack(Content.ICHOR, 3)); p.addExperience(200 + 150 * i); }
		p.sendMessage(Text.translatable("message.arachnophobia_nightmare.lord.step", full, STEPS.size()).formatted(Formatting.GOLD), true); p.setAttached(PAID, full);
		if (full == STEPS.size()) {
			p.giveOrDropStack(new ItemStack(Jewels.get(Jewels.Jewel.LORD_CROWN))); ServerWorld w = p.getServerWorld(); Fx.at(w, Fx.Kind.PILLAR, Fx.GOLD, p.getPos(), 2.4, 80); w.playSound(null, p.getBlockPos(), Arachnophobia.sound("nova"), SoundCategory.PLAYERS, 2, 1.3f);
			for (ServerPlayerEntity q : p.getServer().getPlayerManager().getPlayerList()) q.sendMessage(Text.translatable("message.arachnophobia_nightmare.lord.all", p.getDisplayName()).formatted(Formatting.GOLD, Formatting.BOLD), false);
		}
	}

	// ---- several against one
	/** For the tests: so many more than are really there. */
	public static int guests;
	/** Those who fight it, at least one. */
	public static int company(MobEntity lord) {
		if (!(lord.getWorld() instanceof ServerWorld w)) return 1;
		return Math.min(8, Math.max(1, w.getPlayers(p -> p.isAlive() && !p.isSpectator() && !p.isCreative() && p.squaredDistanceTo(lord) < 56 * 56).size() + guests));
	}
	static boolean is(LivingEntity e) { return e instanceof SpiderMob s && s.kind.boss || e instanceof Critter c && c.species.mini; }
	/** Two do not halve the fight: every further sword is worth forty per cent of the first. */
	static float shield(MobEntity lord) { return 1 / (1 + .6f * (company(lord) - 1)); }
	static float wrath(MobEntity lord) { return 1 + .1f * (company(lord) - 1); }
}
