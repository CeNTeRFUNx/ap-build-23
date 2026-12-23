package dev.center.arachnophobia;

import java.util.List;

import com.mojang.serialization.Codec;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.WrittenBookContentComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.RawFilteredPair;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

/** What the elder asks for, and the five crowns: when the last of the old queens falls, their peoples answer to whoever is left. */
public final class Tasks {
	private Tasks() { }
	/** "k:ant:12" kill, "b:chitin:16" bring; how many are done. */
	private static final AttachmentType<String> TASK = AttachmentRegistry.<String>builder().persistent(Codec.STRING).copyOnDeath().buildAndRegister(Arachnophobia.id("task"));
	private static final AttachmentType<Integer> DONE = AttachmentRegistry.<Integer>builder().persistent(Codec.INT).copyOnDeath().buildAndRegister(Arachnophobia.id("task_done"));
	private static final AttachmentType<Integer> CROWNS = AttachmentRegistry.<Integer>builder().persistent(Codec.INT).copyOnDeath().buildAndRegister(Arachnophobia.id("crowns"));
	private static final String[] POOL = {"k:ant:12", "k:hornet:8", "k:tarantula:5", "k:bark_spider:4", "k:centipede:6", "k:bullet_ant:8", "k:mosquito:8", "b:chitin:16", "b:strong_silk:10", "b:venom_gland:6", "b:fang:8", "b:minecraft:honeycomb:12", "b:minecraft:spider_eye:14", "b:minecraft:amethyst_shard:16"};

	static void register() { ServerLivingEntityEvents.AFTER_DEATH.register((e, by) -> { if (!(e.getWorld() instanceof ServerWorld w)) return; if (by.getAttacker() instanceof ServerPlayerEntity p) slain(p, e); queen(w, e); }); }
	public static String task(PlayerEntity p) { return p.getAttachedOrElse(TASK, ""); }
	public static int crowns(PlayerEntity p) { return p.getAttachedOrElse(CROWNS, 0); }
	public static boolean crowned(PlayerEntity p) { return crowns(p) == 31; }
	private static String[] parts(String t) { int a = t.indexOf(':'), b = t.lastIndexOf(':'); return new String[] {t.substring(0, a), t.substring(a + 1, b), t.substring(b + 1)}; }
	private static Item item(String n) { return Registries.ITEM.get(n.contains(":") ? Identifier.of(n) : Arachnophobia.id(n)); }
	private static Text line(String t, int done) { String[] q = parts(t); return Text.translatable("task.arachnophobia_nightmare." + (q[0].equals("k") ? "kill" : "bring"), q[0].equals("k") ? Text.translatable("entity.arachnophobia_nightmare." + q[1]) : item(q[1]).getName(), done, q[2]); }

	private static void slain(ServerPlayerEntity p, LivingEntity e) {
		String t = task(p); if (t.isEmpty()) return; String[] q = parts(t); if (!q[0].equals("k") || !Registries.ENTITY_TYPE.getId(e.getType()).getPath().equals(q[1])) return;
		int n = p.getAttachedOrElse(DONE, 0) + 1, need = Integer.parseInt(q[2]); if (n > need) return; p.setAttached(DONE, n); p.sendMessage(line(t, n).copy().formatted(n == need ? Formatting.GOLD : Formatting.GRAY), true);
	}
	/** Crouch and speak to the elder: a task, a reminder of it, or the reward. Answers what happened, for the tests. */
	public static String talk(ServerPlayerEntity p) {
		String t = task(p);
		if (t.isEmpty()) { t = POOL[p.getRandom().nextInt(POOL.length)]; p.setAttached(TASK, t); p.setAttached(DONE, 0); p.sendMessage(Text.translatable("task.arachnophobia_nightmare.new").formatted(Formatting.GOLD).append(line(t, 0).copy().formatted(Formatting.WHITE)), false); return "new " + t; }
		String[] q = parts(t); int need = Integer.parseInt(q[2]), have = p.getAttachedOrElse(DONE, 0); if (q[0].equals("b")) { Item i = item(q[1]); have = p.getInventory().count(i); if (have >= need) { int left = need; for (int k = 0; k < p.getInventory().size() && left > 0; k++) { ItemStack s = p.getInventory().getStack(k); if (s.isOf(i)) { int n = Math.min(left, s.getCount()); s.decrement(n); left -= n; } } } }
		if (have < need) { p.sendMessage(line(t, have).copy().formatted(Formatting.GRAY), false); return "wait " + t; }
		p.removeAttached(TASK); p.removeAttached(DONE); Folk.fame(p, 6); p.giveOrDropStack(new ItemStack(Items.EMERALD, 6 + p.getRandom().nextInt(6))); if (p.getRandom().nextInt(4) == 0) p.giveOrDropStack(new ItemStack(Content.ICHOR)); p.addExperience(60);
		p.sendMessage(Text.translatable("task.arachnophobia_nightmare.done").formatted(Formatting.GOLD), false); p.getServerWorld().playSound(null, p.getBlockPos(), net.minecraft.sound.SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, .8f, 1.2f); return "done";
	}

	// ---- the crowns
	private static int crown(LivingEntity e) {
		if (e instanceof SpiderMob s) return switch (s.kind) { case ANTQUEEN -> 0; case MANTISDRAGON -> 1; case SCOLOMOTHER -> 2; case SERPENTMOTHER -> 3; default -> -1; };
		return e instanceof Critter c && c.species == Critter.Species.SKYQUEEN ? 4 : -1;
	}
	private static void queen(ServerWorld w, LivingEntity e) { int c = crown(e); if (c < 0) return; for (ServerPlayerEntity p : w.getPlayers(q -> q.squaredDistanceTo(e) < 80 * 80)) take(p, c); }
	public static void take(ServerPlayerEntity p, int c) {
		int was = crowns(p), now = was | 1 << c; if (now == was) return; p.setAttached(CROWNS, now); p.giveOrDropStack(chronicle(c));
		p.sendMessage(Text.translatable("crown.arachnophobia_nightmare.taken", Integer.bitCount(now)).formatted(Formatting.GOLD), true);
		if (now != 31) return;
		p.giveOrDropStack(chronicle(5)); p.giveOrDropStack(new ItemStack(item("progenitor_call"))); Net.send(p, new Net.Shake(p.getX(), p.getY(), p.getZ(), .6f));
		p.networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.TitleS2CPacket(Text.translatable("crown.arachnophobia_nightmare.all").formatted(Formatting.GOLD))); p.networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.SubtitleS2CPacket(Text.translatable("crown.arachnophobia_nightmare.all.hint").formatted(Formatting.GRAY)));
	}
	public static ItemStack chronicle(int c) {
		ItemStack k = new ItemStack(Items.WRITTEN_BOOK); List<RawFilteredPair<Text>> pages = new java.util.ArrayList<>(); for (int i = 1; i <= 3; i++) pages.add(RawFilteredPair.of(Text.translatable("chronicle.arachnophobia_nightmare." + c + "." + i)));
		k.set(DataComponentTypes.WRITTEN_BOOK_CONTENT, new WrittenBookContentComponent(RawFilteredPair.of("Chronicle " + (c + 1)), "?", 0, pages, true)); k.set(DataComponentTypes.ITEM_NAME, Text.translatable("chronicle.arachnophobia_nightmare." + c)); k.set(DataComponentTypes.CUSTOM_NAME, Text.translatable("chronicle.arachnophobia_nightmare." + c).styled(s -> s.withItalic(false).withColor(Formatting.GOLD))); return k;
	}
	/** Under the grass the peoples do not touch whoever wears all five crowns, unless he strikes first. */
	static boolean spares(LivingEntity me, LivingEntity t) { return t instanceof PlayerEntity p && crowned(p) && me.getAttacker() != t && me.getWorld().getRegistryKey().getValue().getPath().equals("undergrowth") && !(me instanceof SpiderMob s && s.kind.boss) && !(me instanceof Brute); }
}
