package dev.center.arachnophobia;

import java.util.List;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

/** Some nights the swarm comes for a village of the Spinners. Three waves; those who stood with them are not forgotten. */
public final class Siege {
	private Siege() { }
	private static BlockPos heart; private static int wave, clock, born; private static ServerBossBar bar; private static boolean banner; private static int might;
	public static boolean on() { return heart != null; }
	public static int wave() { return wave; }

	static void register() {
		ServerTickEvents.END_WORLD_TICK.register(w -> { if (w.getRegistryKey() == World.OVERWORLD) tick(w); });
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STARTED.register(s -> { heart = null; bar = null; });
	}
	private static List<Folk> folk(ServerWorld w, BlockPos p, double r) { return w.getEntitiesByClass(Folk.class, new Box(p).expand(r, 20, r), LivingEntity::isAlive); }
	private static List<MobEntity> foes(ServerWorld w) { return w.getEntitiesByClass(MobEntity.class, new Box(heart).expand(70, 40, 70), e -> e.isAlive() && e.getCommandTags().contains("siege")); }

	/** True: there are people here to be besieged. */
	public static boolean begin(ServerWorld w, BlockPos p) { return begin(w, p, false); }
	/** under: the Black Banner comes instead of the swarm. */
	public static boolean begin(ServerWorld w, BlockPos p, boolean under) {
		if (heart != null) return false; List<Folk> l = folk(w, p, 44); if (l.size() < 4) return false; double x = 0, z = 0; for (Folk f : l) { x += f.getX(); z += f.getZ(); }
		heart = w.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, BlockPos.ofFloored(x / l.size(), 0, z / l.size())); wave = 0; clock = 0; born = 1; banner = under; Mend.siege(w, heart); might = under ? War.might(w, heart) : 0;
		bar = new ServerBossBar(Text.translatable(key(""), 1), BossBar.Color.RED, BossBar.Style.NOTCHED_10);
		for (ServerPlayerEntity q : w.getPlayers(q -> q.squaredDistanceTo(heart.toCenterPos()) < 90 * 90)) { q.sendMessage(Text.translatable(key(".begins")).formatted(Formatting.DARK_RED, Formatting.BOLD), true); w.playSound(null, q.getBlockPos(), Arachnophobia.sound("nova"), SoundCategory.HOSTILE, 1.4f, .6f); }
		return true;
	}
	private static String key(String s) { return "siege.arachnophobia_nightmare" + (banner ? ".banner" : "") + s; }
	private static void tick(ServerWorld w) {
		if (heart == null) {
			if (w.getTimeOfDay() % 24000 != 14200 || w.getTimeOfDay() / 24000 < 5 || !w.getGameRules().getBoolean(Omens.EVENTS)) return;
			for (ServerPlayerEntity p : w.getPlayers()) if (w.random.nextInt(100) < 16 && begin(w, p.getBlockPos(), w.random.nextInt(5) < 2)) return; return;
		}
		clock++;
		if (clock % 20 != 0) return;
		for (ServerPlayerEntity p : w.getPlayers()) if (p.squaredDistanceTo(heart.toCenterPos()) < 80 * 80) bar.addPlayer(p); else bar.removePlayer(p);
		List<MobEntity> l = foes(w); bar.setPercent(Math.max(0, Math.min(1, l.size() / (float) born)));
		if (folk(w, heart, 60).isEmpty() || clock > 20 * 60 * 9) { end(w, false); return; }
		if (l.isEmpty() && clock >= 100) { if (wave == 3 + might / 4) { end(w, true); return; } if (clock % 100 == 0 || wave == 0) spawn(w); return; }
		if (clock % 100 == 0) for (MobEntity m : l) if (m.getTarget() == null || !m.getTarget().isAlive()) aim(w, m);
	}
	private static void aim(ServerWorld w, MobEntity m) {
		LivingEntity best = null; double d = 1e9; for (Folk f : folk(w, heart, 44)) { double q = f.squaredDistanceTo(m); if (q < d) { d = q; best = f; } }
		for (ServerPlayerEntity p : w.getPlayers()) if (!p.isCreative() && !p.isSpectator() && p.squaredDistanceTo(m) < d * .7) { d = p.squaredDistanceTo(m); best = p; } if (best != null) m.setTarget(best);
	}
	private static void spawn(ServerWorld w) {
		wave++; born = 0; double side = w.random.nextDouble() * 6.283; bar.setName(Text.translatable(key(""), wave));
		if (banner) {
			BlockPos from = BlockPos.ofFloored(heart.getX() + Math.cos(side) * 34, heart.getY(), heart.getZ() + Math.sin(side) * 34); Critter.Species[] all = {Critter.Species.SHIELDBEARER, Critter.Species.BOLTSMAN, Critter.Species.BOLTSMAN, Critter.Species.FIREBRAND, Critter.Species.SHIELDBEARER, Critter.Species.SILKCALLER};
			for (int i = 0; i < Math.min(26, 4 + wave * 3 + might * 2); i++) { Critter c = Banner.enlist(w, all[i % all.length], from, 9, "siege"); if (c != null) { aim(w, c); born++; } }
			for (int i = 0; i < (wave == 2 ? 1 + might / 3 : wave > 3 ? 1 : 0); i++) { Critter c = Banner.enlist(w, new Critter.Species[] {Critter.Species.AXE_CAPTAIN, Critter.Species.CROW_CAPTAIN, Critter.Species.NOOSE_CAPTAIN}[w.random.nextInt(3)], from, 9, "siege"); if (c != null) { aim(w, c); born++; } }
			if (wave == 3) { Critter c = Banner.enlist(w, Critter.Species.SIEGEBREAKER, from, 12, "siege"); if (c == null) c = Banner.enlist(w, Critter.Species.SIEGEBREAKER, heart, 30, "siege"); if (c != null) { aim(w, c); born++; } Banner.proclaim(w, heart); }
			born = Math.max(1, born); w.playSound(null, heart, net.minecraft.sound.SoundEvents.EVENT_RAID_HORN.value(), SoundCategory.HOSTILE, 60, 1); return;
		}
		for (int i = 0; i < 6 + wave * 4; i++) {
			EntityType<?> t = i == 0 && wave == 3 ? Arachnophobia.CRITTERS.get(Critter.Species.HERCULESBEETLE) : i % 5 == 4 ? Arachnophobia.type(Kind.HORNET) : wave > 1 && i % 4 == 1 ? Arachnophobia.CRITTERS.get(Critter.Species.BULLET_ANT) : i % 3 == 2 ? Arachnophobia.type(Kind.SPIDERLING) : Arachnophobia.type(Kind.FIREANT);
			for (int k = 0; k < 6; k++) {
				double a = side + (w.random.nextDouble() - .5) * 1.4, r = 30 + w.random.nextDouble() * 8; BlockPos b = w.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, BlockPos.ofFloored(heart.getX() + Math.cos(a) * r, 0, heart.getZ() + Math.sin(a) * r)); if (!w.getFluidState(b.down()).isEmpty()) continue;
				if (!(t.create(w, SpawnReason.EVENT) instanceof MobEntity m)) break; m.refreshPositionAndAngles(b.getX() + .5, b.getY() + .1, b.getZ() + .5, 0, 0); if (!w.isSpaceEmpty(m)) continue;
				m.addCommandTag("siege"); m.setPersistent(); w.spawnEntity(m); aim(w, m); born++; break;
			}
		}
		born = Math.max(1, born); w.playSound(null, heart, Arachnophobia.sound("nova"), SoundCategory.HOSTILE, 3, .8f);
	}
	private static void end(ServerWorld w, boolean won) {
		Mend.siege(w, null);
		if (!won && banner && folk(w, heart, 60).isEmpty()) War.lost(w, heart);
		if (won && banner) War.held(w, heart);
		for (MobEntity m : foes(w)) m.discard();
		for (ServerPlayerEntity p : w.getPlayers(q -> q.squaredDistanceTo(heart.toCenterPos()) < 80 * 80)) {
			p.sendMessage(Text.translatable(key(won ? ".won" : ".lost")).formatted(won ? Formatting.GOLD : Formatting.GRAY, Formatting.BOLD), true);
			if (won) { Folk.fame(p, 12); p.giveOrDropStack(new ItemStack(Items.EMERALD, 14 + might * 3)); p.giveOrDropStack(new ItemStack(Content.ICHOR, 2)); p.addExperience(180); if (banner) p.giveOrDropStack(new ItemStack(Banner.STEEL, 6 + might)); }
		}
		if (won) for (Folk f : folk(w, heart, 60)) f.heal(40);
		bar.clearPlayers(); bar = null; heart = null;
	}
	/** For the tests: strikes down the wave that is here. */
	public static int strike(ServerWorld w) { if (heart == null) return -1; List<MobEntity> l = foes(w); for (MobEntity m : l) m.kill(w); return l.size(); }
}
