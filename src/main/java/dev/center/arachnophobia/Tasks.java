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
import net.minecraft.util.math.BlockPos;

/** What the elder asks for, and the five crowns: when the last of the old queens falls, their peoples answer to whoever is left. */
public final class Tasks {
	private Tasks() { }
	/** "k:ant:12" kill, "b:chitin:16" bring; how many are done. */
	private static final AttachmentType<String> TASK = AttachmentRegistry.<String>builder().persistent(Codec.STRING).copyOnDeath().buildAndRegister(Arachnophobia.id("task"));
	private static final AttachmentType<Integer> DONE = AttachmentRegistry.<Integer>builder().persistent(Codec.INT).copyOnDeath().buildAndRegister(Arachnophobia.id("task_done"));
	/** Where to go, for the errands that have a place; how many errands this one has run. */
	static final AttachmentType<Long> WHERE = AttachmentRegistry.<Long>builder().persistent(Codec.LONG).copyOnDeath().buildAndRegister(Arachnophobia.id("task_where"));
	private static final AttachmentType<Integer> TALLY = AttachmentRegistry.<Integer>builder().persistent(Codec.INT).copyOnDeath().buildAndRegister(Arachnophobia.id("task_tally"));
	private static final AttachmentType<Integer> CROWNS = AttachmentRegistry.<Integer>builder().persistent(Codec.INT).copyOnDeath().buildAndRegister(Arachnophobia.id("crowns"));
	private static final String[] POOL = {"k:ant:12", "k:hornet:8", "k:dust_spider:10", "k:bark_spider:4", "k:centipede:6", "k:bullet_ant:8", "k:mosquito:8", "b:chitin:16", "b:strong_silk:10", "b:venom_gland:6", "b:fang:8", "b:minecraft:honeycomb:12", "b:minecraft:spider_eye:14", "b:minecraft:amethyst_shard:16"};

	static void register() { ServerLivingEntityEvents.AFTER_DEATH.register((e, by) -> { if (!(e.getWorld() instanceof ServerWorld w)) return; if (e.getCommandTags().contains(ESCORT)) for (ServerPlayerEntity p : w.getPlayers()) if (p.squaredDistanceTo(e) < 128 * 128 && task(p).startsWith("e:")) fail(p); if (by.getAttacker() instanceof ServerPlayerEntity p) slain(p, e); queen(w, e); }); }
	public static String task(PlayerEntity p) { return p.getAttachedOrElse(TASK, ""); }
	public static BlockPos goal(PlayerEntity p) { Long l = p.getAttached(WHERE); return l == null ? null : BlockPos.fromLong(l); }
	public static int crowns(PlayerEntity p) { return p.getAttachedOrElse(CROWNS, 0); }
	public static boolean crowned(PlayerEntity p) { return crowns(p) == 31; }
	private static String[] parts(String t) { int a = t.indexOf(':'), b = t.lastIndexOf(':'); return new String[] {t.substring(0, a), t.substring(a + 1, b), t.substring(b + 1)}; }
	private static Item item(String n) { return Registries.ITEM.get(n.contains(":") ? Identifier.of(n) : Arachnophobia.id(n)); }
	public static Text line(String t, int done) {
		String[] q = parts(t); if (q[0].equals("r") || q[0].equals("e") || q[0].equals("d") || q[1].equals("captain")) return Text.translatable("task.arachnophobia_nightmare." + switch (q[0]) { case "r" -> "rescue"; case "e" -> "escort"; case "d" -> "deliver"; default -> "captain"; });
		return Text.translatable("task.arachnophobia_nightmare." + (q[0].equals("k") ? "kill" : "bring"), q[0].equals("k") ? Text.translatable("entity.arachnophobia_nightmare." + q[1]) : item(q[1]).getName(), done, q[2]);
	}

	private static void slain(ServerPlayerEntity p, LivingEntity e) {
		String t = task(p); if (t.isEmpty()) return; String[] q = parts(t); if (!q[0].equals("k") || !(q[1].equals("captain") ? e instanceof Critter c && War.captain(c.species) : Registries.ENTITY_TYPE.getId(e.getType()).getPath().equals(q[1]))) return;
		int n = p.getAttachedOrElse(DONE, 0) + 1, need = Integer.parseInt(q[2]); if (n > need) return; p.setAttached(DONE, n); p.sendMessage(line(t, n).copy().formatted(n == need ? Formatting.GOLD : Formatting.GRAY), true);
	}
	/** Crouch and speak to the elder: a task, a reminder of it, or the reward. Answers what happened, for the tests. */
	public static String talk(ServerPlayerEntity p) {
		String t = task(p);
		if (t.isEmpty()) { t = POOL[p.getRandom().nextInt(POOL.length)]; begin(p, t, null); return "new " + t; }
		String[] q = parts(t); if (!q[0].equals("k") && !q[0].equals("b")) { p.sendMessage(line(t, 0).copy().formatted(Formatting.GRAY), false); return "wait " + t; }
		int need = Integer.parseInt(q[2]), have = p.getAttachedOrElse(DONE, 0); if (q[0].equals("b")) { Item i = item(q[1]); have = p.getInventory().count(i); if (have >= need) { int left = need; for (int k = 0; k < p.getInventory().size() && left > 0; k++) { ItemStack s = p.getInventory().getStack(k); if (s.isOf(i)) { int n = Math.min(left, s.getCount()); s.decrement(n); left -= n; } } } }
		if (have < need) { p.sendMessage(line(t, have).copy().formatted(Formatting.GRAY), false); return "wait " + t; }
		finish(p); return "done";
	}
	public static void begin(ServerPlayerEntity p, String t, BlockPos to) {
		p.setAttached(TASK, t); p.setAttached(DONE, 0); if (to == null) p.removeAttached(WHERE); else p.setAttached(WHERE, to.asLong());
		p.sendMessage(Text.translatable("task.arachnophobia_nightmare.new").formatted(Formatting.GOLD).append(line(t, 0).copy().formatted(Formatting.WHITE)), false);
	}
	static void drop(ServerPlayerEntity p) { p.removeAttached(TASK); p.removeAttached(DONE); p.removeAttached(WHERE); }
	/** Emeralds for a job done. */
	public static int pay(String t) { return switch (parts(t)[0]) { case "r" -> 18; case "e" -> 16; case "d" -> 11; default -> t.startsWith("k:captain") ? 26 : 8; }; }
	static void finish(ServerPlayerEntity p) {
		String t = task(p); if (t.isEmpty()) return; int pay = pay(t); drop(p); p.setAttached(TALLY, p.getAttachedOrElse(TALLY, 0) + 1); Folk.fame(p, pay > 12 ? 10 : 6); p.giveOrDropStack(new ItemStack(Items.EMERALD, pay)); if (p.getRandom().nextInt(4) == 0 || pay > 20) p.giveOrDropStack(new ItemStack(Content.ICHOR)); p.addExperience(pay * 7); Mastery.earn(p, 1);
		p.sendMessage(Text.translatable("task.arachnophobia_nightmare.done").formatted(Formatting.GOLD), false); p.getServerWorld().playSound(null, p.getBlockPos(), net.minecraft.sound.SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, .8f, 1.2f);
	}
	private static void fail(ServerPlayerEntity p) { drop(p); Folk.fame(p, -4); p.sendMessage(Text.translatable("task.arachnophobia_nightmare.failed").formatted(Formatting.RED), false); }

	// ---- the board in the square
	static final String ESCORT = "a_escort";
	/** Three notes: small work, blood, and a road. New ones every day and after every errand. */
	public static List<String> notes(PlayerEntity p, BlockPos b) {
		java.util.Random r = new java.util.Random(b.asLong() * 31 + p.getWorld().getTimeOfDay() / 24000 * 7919 + p.getAttachedOrElse(TALLY, 0) * 104729L); r.nextInt();
		return List.of(POOL[r.nextInt(POOL.length)], r.nextInt(5) < 2 ? "k:captain:1" : "r:folk:1", r.nextBoolean() ? "e:nomad:1" : "d:word:1");
	}
	static void show(ServerPlayerEntity p, BlockPos b) { Net.send(p, new Net.Notes(b.asLong(), notes(p, b), task(p), p.getAttachedOrElse(DONE, 0))); }
	/** 0-2 takes a note, 3 hands the work in, 4 gives it up. Answers whether anything came of it. */
	public static boolean pick(ServerPlayerEntity p, BlockPos b, int i) {
		if (!p.isAlive() || p.isSpectator() || !b.isWithinDistance(p.getPos(), 8) || !(p.getServerWorld().getBlockState(b).getBlock() instanceof Props.Board)) return false;
		String t = task(p); if (i == 3 && !t.isEmpty()) return talk(p).equals("done"); if (i == 4 && !t.isEmpty()) { if (t.startsWith("r:")) Dread.forget(p); drop(p); return true; }
		return i >= 0 && i < 3 && t.isEmpty() && take(p, b, notes(p, b).get(i));
	}
	public static boolean take(ServerPlayerEntity p, BlockPos b, String t) {
		ServerWorld w = p.getServerWorld(); BlockPos to = null; double a = p.getRandom().nextDouble() * 6.283;
		if (t.startsWith("k:captain")) to = near(w, War.FORTS, b, 0);
		else if (t.startsWith("d:")) for (int i = 0; i < 2 && to == null; i++) to = near(w, TOWNS, b.add((int) (Math.cos(a + i * 3.14) * 420), 0, (int) (Math.sin(a + i * 3.14) * 420)), 0) instanceof BlockPos q && Math.hypot(q.getX() - b.getX(), q.getZ() - b.getZ()) > 160 ? q : null;
		else if (t.startsWith("e:")) to = b.add((int) (Math.cos(a) * 200), 0, (int) (Math.sin(a) * 200));
		else if (t.startsWith("r:") && !Dread.quest(p)) { p.sendMessage(Text.translatable("task.arachnophobia_nightmare.busy"), true); return false; }
		if (to == null && (t.startsWith("d:") || t.startsWith("k:captain"))) { p.sendMessage(Text.translatable("task.arachnophobia_nightmare.nowhere"), true); return false; }
		if (t.startsWith("e:")) { Folk f = Omens.caravan(w, p); if (f == null) { p.sendMessage(Text.translatable("task.arachnophobia_nightmare.nowhere"), true); return false; } f.removeCommandTag("caravan"); f.addCommandTag(ESCORT); }
		begin(p, t, to); return true;
	}
	private static final net.minecraft.registry.tag.TagKey<net.minecraft.world.gen.structure.Structure> TOWNS = net.minecraft.registry.tag.TagKey.of(net.minecraft.registry.RegistryKeys.STRUCTURE, Arachnophobia.id("towns"));
	private static BlockPos near(ServerWorld w, net.minecraft.registry.tag.TagKey<net.minecraft.world.gen.structure.Structure> tag, BlockPos from, int skip) {
		var l = w.getRegistryManager().getOrThrow(net.minecraft.registry.RegistryKeys.STRUCTURE).getOptional(tag); var at = l.isEmpty() ? null : w.getChunkManager().getChunkGenerator().locateStructure(w, l.get(), from, 30, false); return at == null ? null : at.getFirst();
	}
	/** Every second: whoever has a road to go is told which way, and learns that he has come. */
	static void road(ServerWorld w, ServerPlayerEntity p) {
		String t = task(p); Long to = p.getAttached(WHERE); if (to == null || t.isEmpty() || w.getRegistryKey() != net.minecraft.world.World.OVERWORLD) return; BlockPos b = BlockPos.fromLong(to); double d = Math.hypot(b.getX() + .5 - p.getX(), b.getZ() + .5 - p.getZ());
		if (t.startsWith("d:") && d < 44 && !w.getEntitiesByClass(Folk.class, p.getBoundingBox().expand(30), LivingEntity::isAlive).isEmpty()) { finish(p); return; }
		if (p.age / 20 % 6 == 0 && d > 40) Dread.way(p, b, Text.translatable("task.arachnophobia_nightmare.goal." + t.charAt(0)));
	}
	/** The nomad walks behind the one who promised; on the way the Banner waits, twice. */
	static void escort(ServerWorld w, Folk f) {
		ServerPlayerEntity p = null; double best = 48 * 48; for (ServerPlayerEntity q : w.getPlayers()) if (task(q).startsWith("e:") && q.isAlive() && q.squaredDistanceTo(f) < best) { best = q.squaredDistanceTo(f); p = q; }
		if (p == null || p.getAttached(WHERE) == null) return; BlockPos to = BlockPos.fromLong(p.getAttached(WHERE)); double d = Math.hypot(to.getX() - f.getX(), to.getZ() - f.getZ()); int stage = -p.getAttachedOrElse(DONE, 0);
		if (best > 16) f.getNavigation().startMovingTo(p, best > 200 ? 1.35 : 1.1); else f.getNavigation().stop();
		if (d < 18) { finish(p); f.removeCommandTag(ESCORT); f.addCommandTag("caravan"); f.playSound(f.getYesSound(), 1, 1); return; }
		if (stage < 2 && d < (stage == 0 ? 140 : 70)) {
			p.setAttached(DONE, -stage - 1); Critter.Species[] all = {Critter.Species.SHIELDBEARER, Critter.Species.BOLTSMAN, Critter.Species.FIREBRAND}; double a = w.random.nextDouble() * 6.283; BlockPos from = BlockPos.ofFloored(f.getX() + Math.cos(a) * 18, f.getY(), f.getZ() + Math.sin(a) * 18);
			for (int i = 0; i < 2 + stage; i++) { Critter c = Banner.enlist(w, all[i], from, 5, null); if (c != null) c.setTarget(i == 0 ? p : f); } p.sendMessage(Text.translatable("task.arachnophobia_nightmare.ambush").formatted(Formatting.DARK_RED, Formatting.BOLD), true); w.playSound(null, from, net.minecraft.sound.SoundEvents.EVENT_RAID_HORN.value(), SoundCategory.HOSTILE, 20, 1.2f);
		}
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
