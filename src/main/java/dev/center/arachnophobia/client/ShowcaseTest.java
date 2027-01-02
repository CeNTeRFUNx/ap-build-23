package dev.center.arachnophobia.client;

import java.nio.file.Path;
import java.util.Locale;

import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Pair;

import dev.center.arachnophobia.Arachnophobia;
import dev.center.arachnophobia.Kind;
import dev.center.arachnophobia.world.WorldGen;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

/** Runs only under "gradlew runClientTest". -Darachnophobia.test picks the scenes: models, fight, world, end or all. */
public class ShowcaseTest implements FabricClientGameTest {
	private static final int Y = -60;
	private static final String SCENES = System.getProperty("arachnophobia.test", "all");
	/** "tourmobs_2of3" films the second third only, so several machines can share the work. */
	private static boolean mine(String tour, int i, int n) { java.util.regex.Matcher m = java.util.regex.Pattern.compile(tour + "_(\\d)of(\\d)").matcher(SCENES); return !m.find() || i * Integer.parseInt(m.group(2)) / n == Integer.parseInt(m.group(1)) - 1; }
	private static final boolean NEW = SCENES.contains("fresh");
	private static boolean want(String s) { return SCENES.equals("all") || SCENES.contains(s); }

	@Override
	public void runTest(ClientGameTestContext context) {
		context.getInput().resizeWindow(1280, 720);
		if (want("menu")) {
			context.runOnClient(c -> { c.options.getGuiScale().setValue(2); c.onResolutionChanged(); c.setScreen(new ArachnoMenu()); });
			context.waitTicks(60);
			shot(context, "menu");
			context.getInput().setCursorPos(300, 420);
			context.waitTicks(20);
			shot(context, "menu_hover");
			context.runOnClient(c -> c.setScreen(new TitleScreen()));
			context.waitTicks(5);
		}
		if (SCENES.contains("proof") || want("fx") || want("ware") || want("horde") || want("kinds") || want("blocky") || want("wings") || want("combat") || want("flesh") || want("props") || want("tourmobs") || want("tourgear") || want("halls") || want("guide") || want("duel") || want("models") || want("fight") || want("flora") || want("beasts") || want("arsenal") || want("rooms") || want("tiles") || want("riding") || want("marvels") || want("biofolk") || want("panels") || want("exo") || want("kingarms") || want("paths") || want("moves") || want("haunt") || want("climb")) try (TestSingleplayerContext game = context.worldBuilder().create()) { flat(context, game); }
		if (want("olden")) Worlds.olden(context);
		for (String k : Worlds.ALL) if (want(k)) try (TestSingleplayerContext game = context.worldBuilder().setUseConsistentSettings(false).adjustSettings(w -> w.setSeed("8812")).create()) { Worlds.run(context, game.getServer(), k); }
		if (want("world") || want("end") || want("gen") || want("wilds") || want("newland") || want("grass") || want("tourworld") || want("vast") || want("lands") || want("alive") || want("tourdepths") || want("tourapart") || want("tourfix")) try (TestSingleplayerContext game = context.worldBuilder().setUseConsistentSettings(false).adjustSettings(w -> w.setSeed("8812")).create()) { real(context, game); }
		System.out.println("[Arachnophobia] SHOWCASE FINISHED");
	}

	private static void setup(ClientGameTestContext context, TestServerContext server) {
		context.runOnClient(c -> { c.options.hudHidden = true; c.options.getGamma().setValue(1.0); c.options.getViewDistance().setValue(7); });
		for (String s : new String[] {"gamerule doMobSpawning false", "gamerule doDaylightCycle false", "gamerule doWeatherCycle false", "gamerule sendCommandFeedback false", "gamerule commandModificationBlockLimit 300000", "difficulty hard", "time set 6000", "gamemode spectator @a"}) server.runCommand(s);
	}

	private static void hero(TestServerContext server) {
		server.runCommand("gamemode survival @a");
		server.runCommand("effect give @a minecraft:resistance 900 4 true");
		server.runCommand("effect give @a minecraft:regeneration 900 9 true");
		server.runCommand("attribute @p minecraft:knockback_resistance base set 1");
		server.runCommand("attribute @p minecraft:explosion_knockback_resistance base set 1");
	}

	private static void film(ClientGameTestContext context, String name, int ticks) {
		for (int i = 0; i < ticks; i++) { context.waitTick(); frames(context, name, 3); }
	}
	/** Honest frames between two ticks: mobs and camera are both moved to the same moment. */
	static void frames(ClientGameTestContext context, String name, int n) {
		for (int k = 0; k < n; k++) { float d = k / (float) n; context.runOnClient(c -> Cinema.testDelta = d); context.takeScreenshot(TestScreenshotOptions.of(name).withTickDelta(d).withDestinationDir(Path.of("film"))); }
		context.runOnClient(c -> Cinema.testDelta = -1);
	}

	private static void flat(ClientGameTestContext context, TestSingleplayerContext game) {
		TestServerContext server = game.getServer();
		game.getClientWorld().waitForChunksRender();
		setup(context, server);
		if (SCENES.contains("proof")) { Proof.run(context, server, SCENES); return; }
		if (want("models")) {
			for (Kind kind : Kind.values()) {
				double size = Math.max(kind.width * 1.5, kind.height) + .5;
				clear(server);
				summon(server, kind, .5, .5, true);
				if (kind.habitat == Kind.Habitat.AIR) server.runCommand("tp @e[type=" + Arachnophobia.ID + ":" + kind.id() + "] ~ ~1.5 ~");
				look(server, size * .85 + .5, Y + size * .60, size * 1.25 + .5, Y + kind.height * .45);
				context.waitTicks(16);
				shot(context, "day_" + kind.id());
			}
			server.runCommand("time set 6000");
			for (dev.center.arachnophobia.Critter.Species sp : dev.center.arachnophobia.Critter.Species.values()) {
				clear(server);
				server.runCommand(String.format(Locale.ROOT, "summon %s:%s 0.5 %d 0.5 {NoAI:1b,PersistenceRequired:1b,Rotation:[0f,0f]}", Arachnophobia.ID, sp.id(), Y));
				look(server, 2.2, Y + 1.1, 2.9, Y + sp.height * .5);
				context.waitTicks(14);
				shot(context, "fauna_" + sp.id());
			}
			clear(server);
			server.runCommand("gamemode creative @a");
			server.runCommand("tp @a 0.5 -60 6 facing 0 -58.6 0");
			context.runOnClient(c -> c.options.hudHidden = false);
			String[] items = {"reaper_scythe", "bone_lance", "royal_blade", "colossus_bane", "web_caster", "chitin_sword", "silk_grapple", "fang_dagger"};
			for (int i = 0; i < items.length; i++) server.runCommand("item replace entity @a hotbar." + i + " with " + Arachnophobia.ID + ":" + items[i]);
			String[] suits = {"chitin", "royal", "silk", "bone", "ember", "crystal"};
			for (int side = 0; side < 2; side++) for (int i = 0; i < 6; i++) { String q = Arachnophobia.ID + ":" + suits[i]; server.runCommand(String.format(Locale.ROOT, "summon armor_stand %.1f %d %d {Rotation:[%df,0f],ShowArms:1b,NoBasePlate:1b,Pose:{RightArm:[-20f,0f,8f],LeftArm:[-12f,0f,-8f]},HandItems:[{id:'%s:%s',count:1},{}],ArmorItems:[{id:'%s_boots',count:1},{id:'%s_leggings',count:1},{id:'%s_chestplate',count:1},{id:'%s_helmet',count:1}]}", i * 2.2 - 5, -60, side == 0 ? 1 : -9, side == 0 ? 0 : 180, Arachnophobia.ID, items[i], q, q, q, q)); }
			String[] blocks = {"silkstone", "webbed_soil", "silk_block", "chitin_bricks", "cracked_chitin_bricks", "chitin_pillar", "skull_wall", "venom_lamp", "venom_crystal", "cocoon", "egg_sac", "web_frame", "altar"};
			for (int i = 0; i < blocks.length; i++) server.runCommand("fill " + (i - 6) + " -60 -3 " + (i - 6) + " " + (blocks[i].equals("altar") || blocks[i].equals("egg_sac") ? -60 : -58) + " -3 " + Arachnophobia.ID + ":" + blocks[i]);
			context.waitTicks(20);
			context.runOnClient(c -> c.options.hudHidden = true);
			server.runCommand("tp @a 0.5 -60 5.4 facing 0.5 -58.9 1");
			context.waitTicks(10);
			shot(context, "gear");
			server.runCommand("fill -7 -60 -3 7 -58 -3 air");
			server.runCommand("tp @a 0.5 -60 -4.6 facing 0.5 -58.9 -9");
			context.waitTicks(10);
			shot(context, "gear_back");
			server.runCommand("tp @a 0.5 -60 6 facing 0 -58.6 0");
			context.runOnClient(c -> c.options.hudHidden = false);
			for (int i = 0; i < 8; i++) { int slot = i; context.runOnClient(c -> c.player.getInventory().selectedSlot = slot); context.waitTicks(12); shot(context, "hand_" + items[i]); }
			context.runOnClient(c -> { c.options.hudHidden = true; });
			server.runCommand("fill -8 -60 -4 8 -56 -2 air");
			server.runCommand("clear @a");
			server.runCommand("gamemode spectator @a");
			clear(server); // scale: a player next to the colossi
			server.runCommand("summon armor_stand 9 -60 12 {ShowArms:1b}");
			summon(server, Kind.VOIDMOTHER, .5, .5, true);
			look(server, 16, Y + 3, 20, Y + 5);
			context.waitTicks(14);
			shot(context, "scale_voidmother");
			clear(server);
			for (int i = 0; i < 24; i++) summon(server, Kind.values()[1 + i % 18], (i % 6) * 5 - 12, -(i / 6) * 5, true);
			look(server, .5, Y + 6, 12, Y);
			context.waitTicks(60);
			shot(context, "crowd");
			System.out.println("[Arachnophobia] crowd of 24, reported fps " + (int) context.computeOnClient(c -> c.getCurrentFps()));
		}
		if (want("tourmobs")) tourMobs(context, server);
		if (SCENES.contains("horde") || SCENES.contains("kinds") || SCENES.contains("blocky") || SCENES.contains("wings") || SCENES.contains("combat") || SCENES.contains("flesh")) tourMobs(context, server);
		if (want("tourgear")) tourGear(context, server);
		if (want("tiles")) tiles(context, server);
		if (want("arsenal")) arsenal(context, server); if (want("panels")) panels(context, server); if (want("exo")) exo(context, server); if (want("biofolk")) biofolk(context, server); if (want("marvels")) marvels(context, server); if (want("kingarms")) kingArms(context, server);
		if (want("rooms")) rooms(context, game, server);
		if (want("halls")) halls(context, game, server);
		if (want("fx")) effects(context, server);
		if (want("props")) props(context, server);
		if (want("ware")) ware(context, server);
		if (want("guide")) guide(context, server);
		if (want("duel")) duel(context, server);
		if (want("riding")) riding(context, server);
		if (want("paths")) paths(context, server);
		if (want("moves")) moves(context, server);
		if (want("haunt")) haunt(context, server);
		if (want("beasts")) {
			clear(server);
			server.runCommand("time set 1500");
			server.runCommand("fill -24 -61 -24 24 -61 24 " + Arachnophobia.ID + ":web_grass");
			server.runCommand("place feature " + Arachnophobia.ID + ":gloam_tree -6 -60 -9"); server.runCommand("place feature " + Arachnophobia.ID + ":bone_tree 7 -60 -8"); server.runCommand("place feature " + Arachnophobia.ID + ":flora_forest 0 -60 -5");
			for (dev.center.arachnophobia.Critter.Species sp : dev.center.arachnophobia.Critter.Species.values()) {
				clear(server);
				server.runCommand(String.format(Locale.ROOT, "summon %s:%s 0.5 %d 0.5 {NoAI:1b,PersistenceRequired:1b,Rotation:[0f,0f]}", Arachnophobia.ID, sp.id(), sp.flies ? Y + 1 : Y));
				double k = Math.max(sp.width, sp.height);
				look(server, .8 + k * .95, Y + .5 + k * .55 + (sp.flies ? 1 : 0), 1.6 + k * 1.25, Y + sp.height * .5 + (sp.flies ? 1 : 0));
				context.waitTicks(12);
				shot(context, "beast_" + sp.id());
				if (sp.mini) for (int m = 0; m < 4; m++) {
					int n = m;
					server.runOnServer(q -> { for (Entity e : q.getOverworld().iterateEntities()) if (e instanceof dev.center.arachnophobia.Brute b) q.getOverworld().sendEntityStatus(b, (byte) (101 + n)); });
					for (int i = 0; i < 40; i++) { context.waitTick(); if (i % 2 == 0) context.takeScreenshot(TestScreenshotOptions.of("film_" + sp.id()).withDestinationDir(Path.of("film"))); if (i == 15) shot(context, "move_" + sp.id() + "_" + m); }
				}
			}
			clear(server); // real fights: the bosses choose their own moves
			server.runCommand("gamemode survival @a");
			server.runCommand("effect give @a minecraft:resistance 900 9 true");
			context.runOnClient(c -> c.options.hudHidden = false);
			for (dev.center.arachnophobia.Critter.Species sp : dev.center.arachnophobia.Critter.Species.values()) if (sp.mini) {
				clear(server);
				server.runCommand("tp @a 0.5 -60 9 facing 0.5 -58 0.5");
				server.runCommand(String.format(Locale.ROOT, "summon %s:%s 0.5 -60 0.5", Arachnophobia.ID, sp.id()));
				server.runOnServer(q -> { for (Entity e : q.getOverworld().iterateEntities()) if (e instanceof dev.center.arachnophobia.Brute b) b.setTarget(q.getPlayerManager().getPlayerList().get(0)); });
				for (int i = 0; i < 130; i++) { context.waitTick(); if (i % 2 == 0) context.takeScreenshot(TestScreenshotOptions.of("film_fight_" + sp.id()).withDestinationDir(Path.of("film"))); if (i == 40 || i == 90) shot(context, "brawl_" + sp.id() + "_" + i); }
			}
			clear(server);
			context.runOnClient(c -> c.options.hudHidden = true);
			server.runCommand("gamemode spectator @a");
			server.runCommand("fill -24 -61 -24 24 -61 24 grass_block"); server.runCommand("fill -24 -60 -24 24 -40 24 air");
		}
		if (want("flora")) {
			clear(server);
			server.runCommand("time set 1000");
			server.runCommand("fill -24 -61 -24 24 -61 24 " + Arachnophobia.ID + ":web_grass");
			String[] flora = {"gloom_grass", "web_fern", "thorn_bush", "bone_stalk", "widow_rose", "moon_bells", "ember_bloom", "dimplecup", "plumphelm", "crystal_roots", "glow_sprouts", "silk_reed", "ember_vine"};
			for (int i = 0; i < 5; i++) { server.runCommand("place feature " + Arachnophobia.ID + ":bone_tree " + (-14 + i * 7) + " -60 " + (-8 - i % 2 * 6)); server.runCommand("place feature " + Arachnophobia.ID + ":gloam_tree " + (-18 + i * 8) + " -60 " + (-16 + i % 2 * 5)); }
			for (int i = 0; i < 6; i++) server.runCommand("place feature " + Arachnophobia.ID + ":flora_forest " + (i * 6 - 15) + " -60 " + (i % 3 * 4 - 4));
			for (int i = 0; i < flora.length; i++) server.runCommand("setblock " + (i - 6) + " -60 5 " + Arachnophobia.ID + ":" + flora[i]);
			look(server, .5, Y + 3.2, 13, Y + 3);
			context.waitTicks(30);
			shot(context, "flora_forest");
			look(server, .5, Y + 1.6, 8.6, Y + .4);
			context.waitTicks(10);
			shot(context, "flora_plants");
			server.runCommand("fill -24 -60 -24 24 -40 24 air");
			String[][] walls = {{"silkstone", "webbed_silkstone", "skull_wall", "chiseled_chitin"}, {"chitin_bricks", "cracked_chitin_bricks", "chitin_pillar", "chitin_bricks"}, {"bonewood_planks", "bonewood_log", "stripped_bonewood_log", "bonewood_leaves"}, {"gloamwood_planks", "gloamwood_log", "stripped_gloamwood_log", "gloamwood_leaves"}, {"silk_block", "silk_planks", "venom_crystal", "web_frame"}};
			for (int i = 0; i < 20; i++) server.runCommand("fill " + (i % 5 * 5 - 12) + " " + (-60 + i / 5 * 3) + " -5 " + (i % 5 * 5 - 8) + " " + (-58 + i / 5 * 3) + " -5 " + Arachnophobia.ID + ":" + walls[i % 5][i / 5]);
			server.runCommand("setblock -3 -60 0 " + Arachnophobia.ID + ":venom_lamp"); server.runCommand("setblock 0 -60 0 " + Arachnophobia.ID + ":altar"); server.runCommand("setblock 3 -60 0 " + Arachnophobia.ID + ":cocoon"); server.runCommand("setblock 5 -60 0 " + Arachnophobia.ID + ":egg_sac");
			look(server, .5, Y + 5, 9, Y + 5);
			context.waitTicks(20);
			shot(context, "blocks_wall");
			server.runCommand("fill -24 -61 -24 24 -61 24 grass_block");
			server.runCommand("fill -24 -60 -24 24 -40 24 air");
		}
		if (!want("fight") && !want("climb")) return;
		// rough ground, stairs and a wall to climb, seen from the side; a villager on top is the prey
		clear(server);
		server.runCommand("time set 6000");
		java.util.Random r = new java.util.Random(3);
		for (int i = 0; i < 150; i++) { int x = r.nextInt(14) - 7, z = r.nextInt(18) - 26; server.runCommand("fill " + x + " -60 " + z + " " + (x + r.nextInt(2)) + " " + (-60 + r.nextInt(2)) + " " + z + " cobbled_deepslate"); }
		for (int i = 0; i < 4; i++) server.runCommand("fill -7 -60 " + (-8 + i) + " 7 " + (-60 + i) + " " + (-8 + i) + " deepslate_bricks");
		server.runCommand("fill -7 -60 -4 7 -51 8 deepslate_bricks");
		for (Kind k : new Kind[] {Kind.TARANTULA, Kind.CENTIPEDE, Kind.EMPEROR, Kind.STINGER, Kind.BROODMOTHER}) {
			clear(server);
			server.runCommand("summon villager 0.5 -50 3.5 {NoAI:1b,Invulnerable:1b}");
			summon(server, k, .5, -28, false);
			server.runCommand("tp @a 17 -52 -11 facing 0 -57 -10");
			for (int i = 0; i < 260; i++) {
				if (i % 10 == 0) server.runOnServer(s -> { dev.center.arachnophobia.SpiderMob m = null; net.minecraft.entity.LivingEntity v = null; for (Entity e : s.getOverworld().iterateEntities()) { if (e instanceof dev.center.arachnophobia.SpiderMob q) m = q; if (e instanceof net.minecraft.entity.passive.VillagerEntity w) v = w; } if (m != null && v != null) m.setTarget(v); });
				context.waitTick();
				if (i % 2 == 0) context.takeScreenshot(TestScreenshotOptions.of("film_walk_" + k.id()).withDestinationDir(Path.of("film")));
				if (i == 75 || i == 135 || i == 200) shot(context, "climb_" + k.id() + "_" + i);
			}
			System.out.println("[Arachnophobia] climb " + k.id() + " ended at " + server.computeOnServer(s -> { for (Entity e : s.getOverworld().iterateEntities()) if (e instanceof dev.center.arachnophobia.SpiderMob m) return String.format(Locale.ROOT, "%.1f %.1f %.1f", m.getX(), m.getY(), m.getZ()); return "gone"; }) + ", prey at 0.5 -50.0 3.5");
		}
		server.runCommand("fill -30 -60 -30 30 -45 30 air");
		if (!want("fight")) return;
		for (int i = 0; i < 9; i++) { // the same course from the side
			Kind k = new Kind[] {Kind.STALKER, Kind.BULWARK, Kind.STINGER, Kind.DUSKWING, Kind.MANTIS, Kind.HORNET, Kind.EMPEROR, Kind.TWIN, Kind.LEVIATHAN}[i];
			clear(server);
			server.runCommand("time set 13500");
			hero(server);
			context.runOnClient(c -> c.options.hudHidden = false);
			double far = 7 + k.width * 2;
			summon(server, k, .5, 9.5 - far, false);
			server.runCommand("tp @a 0.5 " + Y + " 9.5 facing 0.5 " + (Y + k.height * .5) + " 0.5");
			film(context, "zfight_" + k.id(), k.boss ? 150 : 90);
			shot(context, "fight_" + k.id());
			server.runCommand("gamemode spectator @a");
		}
		// altar and its cutscene
		clear(server);
		hero(server);
		server.runCommand("gamemode creative @a");
		server.runCommand("setblock 0 -60 0 " + Arachnophobia.ID + ":altar[boss=0]");
		server.runCommand("tp @a 0.5 -60 3.2 facing 0.5 -59.5 0.5");
		context.waitTicks(10);
		shot(context, "altar");
		server.runOnServer(s -> { var p = s.getPlayerManager().getPlayerList().getFirst(); BlockPos at = new BlockPos(0, -60, 0); s.getOverworld().getBlockState(at).onUseWithItem(net.minecraft.item.ItemStack.EMPTY, s.getOverworld(), p, net.minecraft.util.Hand.MAIN_HAND, new net.minecraft.util.hit.BlockHitResult(at.toCenterPos(), net.minecraft.util.math.Direction.UP, at, false)); });
		film(context, "zz_altar", 120);
		shot(context, "altar_after");
		context.waitTicks(4);
		shot(context, "scare");
		context.waitTicks(25);
		context.runOnClient(c -> c.options.hudHidden = true);
	}

	/** Every building set as a small wall with its floor, stairs and lamp. */
	private static void tiles(ClientGameTestContext context, TestServerContext server) {
		clear(server);
		String m = Arachnophobia.ID + ":";
		String[][] sets = {{"cinder", "ember_moss", "ember_lamp", "emberwood", "ash_grass", "fire_lily", "cinderite_ore"}, {"geode", "crystal_moss", "prism_lamp", "shardwood", "shard_grass", "prism_orchid", "prismite_ore"}, {"fossil", "marrow_moss", "marrow_lamp", "bonewood", "dry_grass", "marrow_tulip", "bloodstone_ore"}, {"mire", "mire_moss", "mire_lamp", "rotwood", "mire_grass", "bog_orchid", "venomite_ore"}, {"silkstone", "web_grass", "silk_lamp", "gloamwood", "gloom_grass", "moon_bells", "arachnite_ore"}};
		for (int i = 0; i < 5; i++) {
			String[] q = sets[i]; int x = i * 9 - 22; boolean silk = q[0].equals("silkstone"); String b = q[0];
			String rock = silk ? "silkstone" : b + "_rock", pillar = silk ? "silk_pillar" : b + "_pillar";
			server.runCommand(String.format("fill %d -61 -6 %d -61 3 %s%s", x, x + 7, m, q[1])); server.runCommand(String.format("fill %d -60 -6 %d -54 -6 %s%s_bricks", x, x + 7, m, b)); server.runCommand(String.format("fill %d -60 -6 %d -60 -6 %s%s", x, x + 7, m, "polished_" + b)); server.runCommand(String.format("fill %d -59 -6 %d -58 -6 %s%s", x + 2, x + 3, m, rock)); server.runCommand(String.format("fill %d -57 -6 %d -57 -6 %schiseled_%s", x, x + 7, m, b));
			server.runCommand(String.format("fill %d -60 -5 %d -55 -5 %s%s", x, x, m, pillar)); server.runCommand(String.format("fill %d -60 -5 %d -55 -5 %s%s", x + 7, x + 7, m, pillar)); server.runCommand(String.format("fill %d -56 -6 %d -55 -6 %scracked_%s_bricks", x + 1, x + 3, m, b)); server.runCommand(String.format("fill %d -59 -6 %d -58 -6 %s%s", x + 5, x + 5, m, q[6]));
			server.runCommand(String.format("setblock %d -58 -5 %s%s", x + 4, m, q[2])); server.runCommand(String.format("fill %d -60 -5 %d -60 -5 %s%s_brick_stairs[facing=north]", x + 1, x + 2, m, b)); server.runCommand(String.format("setblock %d -60 -5 %s%s_brick_slab", x + 3, m, b)); server.runCommand(String.format("fill %d -60 -4 %d -60 -4 %s%s_brick_wall", x + 5, x + 6, m, b));
			server.runCommand(String.format("fill %d -60 0 %d -57 0 %s%s_log", x + 6, x + 6, m, q[3])); server.runCommand(String.format("fill %d -57 -1 %d -56 1 %s%s_leaves[persistent=true]", x + 5, x + 7, m, q[3])); server.runCommand(String.format("fill %d -60 -3 %d -60 -3 %s%s_planks", x + 1, x + 1, m, q[3]));
			for (int k = 0; k < 4; k++) server.runCommand(String.format("setblock %d -60 %d %s%s", x + 1 + k, k % 2, m, q[4 + (k == 2 ? 1 : 0)]));
		}
		server.runCommand("time set 6000");
		for (int i = 0; i < 5; i++) { double x = i * 9 - 18; server.runCommand(String.format(Locale.ROOT, "tp @a %.1f -57.4 4.6 facing %.1f -58 -5", x, x)); context.waitTicks(i == 0 ? 40 : 12); shot(context, "tiles_" + sets[i][0]); }
		server.runCommand("fill -24 -61 -8 24 -61 6 grass_block"); server.runCommand("fill -24 -60 -8 24 -50 6 air");
	}

	private static void arsenal(ClientGameTestContext context, TestServerContext server) {
		clear(server);
		server.runCommand("time set 6000"); server.runCommand("gamemode creative @a");
		String[] suits = {"chitin", "royal", "silk", "bone", "ember", "crystal", "moon", "arachnite", "blood", "venom", "prism", "cinder", "void", "diver", "plague", "puppet", "wasp", "mother", "wolf", "gargoyle", "bride", "lich", "headsman", "void"};
		for (int g = NEW ? 3 : 0; g < 4; g++) for (int side = 0; side < 2; side++) {
			clear(server);
			for (int i = 0; i < 6; i++) { String q = Arachnophobia.ID + ":" + suits[g * 6 + i]; server.runCommand(String.format(Locale.ROOT, "summon armor_stand %.1f -60 0 {Rotation:[%df,0f],ShowArms:1b,NoBasePlate:1b,Pose:{RightArm:[-20f,0f,8f],LeftArm:[-12f,0f,-8f]},ArmorItems:[{id:'%s_boots',count:1},{id:'%s_leggings',count:1},{id:'%s_chestplate',count:1},{id:'%s_helmet',count:1}]}", i * 1.7 - 3.75, side == 0 ? 0 : 180, q, q, q, q)); }
			server.runCommand("tp @a 0.5 -60 4.3 facing 0.5 -59 0"); context.waitTicks(14); shot(context, "suits_" + g + (side == 0 ? "_front" : "_back"));
		}
		clear(server);
		context.runOnClient(c -> c.options.hudHidden = false);
		server.runCommand("gamemode survival @a"); server.runCommand("effect give @a resistance 9000 4 true"); server.runCommand("effect give @a saturation 9000 4 true");
		int num = 0;
		for (String name : dev.center.arachnophobia.Arsenal.WEAPONS.keySet()) {
			if (NEW && (num++ < 28 || name.endsWith("pickaxe"))) continue;
			clear(server);
			server.runCommand("item replace entity @a weapon.mainhand with " + Arachnophobia.ID + ":" + name);
			server.runCommand("tp @a 0.5 -60 6 180 8");
			for (int i = -1; i <= 1; i++) server.runCommand("summon " + (name.startsWith("venom") ? "piglin_brute " : "husk ") + (i * 1.6 + .5) + " -60 0.5 {NoAI:1b,PersistenceRequired:1b,Silent:1b}");
			context.waitTicks(14); shot(context, "arm_" + name);
			if (name.endsWith("pickaxe")) continue;
			float before = server.computeOnServer(s -> { float h = 0; for (Entity e : s.getOverworld().iterateEntities()) if ((e instanceof net.minecraft.entity.mob.HuskEntity || e instanceof net.minecraft.entity.mob.PiglinBruteEntity) && e instanceof net.minecraft.entity.LivingEntity z) h += z.getHealth(); return h; });
			boolean hold = name.equals("venom_repeater") || name.equals("cinder_dragon") || name.equals("moon_ballista") || name.equals("cinder_saw");
			if (name.equals("cinder_saw")) { server.runCommand("tp @a 0.5 -60 2.2 180 8"); context.waitTicks(6); }
			if (hold) context.getInput().holdKey(o -> o.useKey);
			else server.runOnServer(s -> { var p = s.getPlayerManager().getPlayerList().getFirst(); p.getItemCooldownManager().getCooldownProgress(p.getMainHandStack(), 0); p.getMainHandStack().use(s.getOverworld(), p, net.minecraft.util.Hand.MAIN_HAND); });
			if (hold) { context.waitTicks(50); shot(context, "hold_" + name); context.getInput().releaseKey(o -> o.useKey); }
			if (name.equals("moon_harpoon")) { context.waitTicks(16); shot(context, "hold_" + name); server.runOnServer(s -> { var p = s.getPlayerManager().getPlayerList().getFirst(); p.getMainHandStack().use(s.getOverworld(), p, net.minecraft.util.Hand.MAIN_HAND); }); }
			if (name.equals("prism_mirror")) server.runOnServer(s -> { var p = s.getPlayerManager().getPlayerList().getFirst(); for (Entity e : s.getOverworld().iterateEntities()) if (e instanceof net.minecraft.entity.mob.HuskEntity h) { p.damage(s.getOverworld(), s.getOverworld().getDamageSources().mobAttack(h), 6); break; } });
			if (name.equals("venom_fangs")) for (int k = 0; k < 6; k++) { server.runOnServer(s -> { var p = s.getPlayerManager().getPlayerList().getFirst(); p.getMainHandStack().use(s.getOverworld(), p, net.minecraft.util.Hand.MAIN_HAND); }); context.waitTicks(4); }
			context.waitTicks(7); shot(context, "power_" + name);
			context.waitTicks(26);
			float after = server.computeOnServer(s -> { float h = 0; for (Entity e : s.getOverworld().iterateEntities()) if ((e instanceof net.minecraft.entity.mob.HuskEntity || e instanceof net.minecraft.entity.mob.PiglinBruteEntity) && e instanceof net.minecraft.entity.LivingEntity z) h += z.getHealth(); return h; });
			System.out.println("[Arachnophobia] power " + name + " dealt " + (before - after) + " of " + before + ", player " + server.computeOnServer(s -> s.getPlayerManager().getPlayerList().getFirst().getPos().toString()));
			server.runOnServer(s -> { var p = s.getPlayerManager().getPlayerList().getFirst(); p.clearStatusEffects(); });
			server.runCommand("effect give @a resistance 9000 4 true"); server.runCommand("effect give @a saturation 9000 4 true"); server.runCommand("fill -12 -60 -12 12 -56 12 air replace fire");
		}
		server.runCommand("clear @a"); context.runOnClient(c -> c.options.hudHidden = true);
		server.runCommand("gamemode spectator @a"); clear(server);
	}

	/** Rooms of the lairs, built one by one in the empty air. */
	private static void rooms(ClientGameTestContext context, TestSingleplayerContext game, TestServerContext server) {
		clear(server); server.runCommand("gamemode spectator @a");
		Object[][] list = {{"catacombs", 6}, {"catacombs", 7}, {"nether", 8}, {"catacombs", 9}, {"web", 10}, {"crystal", 11}, {"web", 12}, {"bone", 13}, {"mire", 14}, {"catacombs", 15}, {"crystal", 16}, {"nether", 17}, {"bone", 17}, {"web", 18}, {"mire", 19}, {"bone", 3}, {"web", 4}, {"end", 6}, {"catacombs", 0}, {"nether", 0}, {"bone", 0}, {"mire", 0}, {"crystal", 0}, {"web", 0}, {"catacombs", 1}, {"bone", 101}};
		for (int i = 0; i < list.length; i++) {
			if (!mine("rooms", i, list.length)) continue;
			String theme = (String) list[i][0]; int kind = (int) list[i][1], X = 200 + i * 64, Z = 200; boolean arena = kind == 0, hall = kind == 1 || kind == 101;
			int size = arena ? 37 : 15, high = arena ? 17 : 8;
			server.runCommand("tp @a " + X + " 20 " + Z); context.waitTicks(30);
			server.runOnServer(s -> {
				ServerWorld w = s.getOverworld();
				var piece = hall ? new dev.center.arachnophobia.world.LairPiece(theme, 1, X - 14, 0, Z - 3, 29, 7 + (kind > 100 ? 6 : 0), 7, 77, kind > 100 ? 6 : 0) : new dev.center.arachnophobia.world.LairPiece(theme, kind, X - size / 2, 0, Z - size / 2, size, high, size, 4321 + kind * 7L, 0);
				var box = piece.getBoundingBox(); var g = w.getChunkManager().getChunkGenerator();
				for (int cx = box.getMinX() >> 4; cx <= box.getMaxX() >> 4; cx++) for (int cz = box.getMinZ() >> 4; cz <= box.getMaxZ() >> 4; cz++) { w.getChunk(cx, cz); var cp = new net.minecraft.util.math.ChunkPos(cx, cz); piece.generate(w, w.getStructureAccessor(), g, w.getRandom(), new net.minecraft.util.math.BlockBox(cp.getStartX(), -64, cp.getStartZ(), cp.getEndX(), 300, cp.getEndZ()), cp, box.getCenter()); }
				for (Entity e : Lists.newArrayList(w.iterateEntities())) if (e instanceof net.minecraft.entity.mob.MobEntity m) m.setAiDisabled(true);
			});
			if (hall) server.runCommand("tp @a " + (X - 12) + " " + (kind > 100 ? 8.2 : 2) + " " + (Z + .5) + " facing " + (X + 8) + " 2 " + (Z + .5));
			else if (arena) server.runCommand("tp @a " + (X - 11) + " 6 " + (Z - 13) + " facing " + X + " 1.5 " + Z);
			else server.runCommand("tp @a " + (X - 1) + " 4.4 " + (Z + 5.7) + " facing " + (X + .8) + " 1.2 " + (Z - 3));
			context.waitTicks(20); settle(context, game); context.waitTicks(12);
			if (SCENES.contains("of")) { // a slow walk along the wall for the film
				if (hall) camera(context, -1, eye(0, X - 12, kind > 100 ? 8.6 : 3.4, Z + .5, X + 4, 2.4, Z + .5, 70), eye(38, X - 3, kind > 100 ? 6.4 : 3.2, Z + .5, X + 12, 1.6, Z + .5, 70));
				else if (arena) camera(context, -1, eye(0, X - 12, 8, Z - 13, X, 2, Z, 70), eye(30, X + 1, 8.6, Z - 15, X, 2, Z, 70), eye(60, X + 13, 8, Z - 11, X, 2, Z, 70));
				else camera(context, -1, eye(0, X - 4.6, 4.9, Z + 5.4, X + 1.5, 1.4, Z - 2.5, 74), eye(38, X + 4.6, 4.9, Z + 5.4, X - 1.5, 1.4, Z - 2.5, 74));
				for (int q = 0; q < (arena ? 56 : 34); q++) { context.waitTick(); frames(context, String.format(Locale.ROOT, "y%d_%s_%c", i % 10, theme, (char) ('a' + kind % 26)), 3); }
				context.runOnClient(c -> { Cinema.stop(); Cinema.tour = false; });
				continue;
			}
			shot(context, "room_" + theme + "_" + kind);
			if (i < 18) { server.runCommand("tp @a " + (X + 5.7) + " 4.4 " + (Z - 1) + " facing " + (X - 3) + " 1.2 " + (Z + .8)); context.waitTicks(16); shot(context, "room_" + theme + "_" + kind + "b"); }
		}
		clear(server);
	}

	/** Close enough to count the legs: they fight a target that cannot die. */
	private static void duel(ClientGameTestContext context, TestServerContext server) {
		clear(server); server.runCommand("gamemode spectator @a"); server.runCommand("time set 1500"); server.runCommand("fill -24 -61 -24 24 -61 24 " + Arachnophobia.ID + ":web_grass");
		for (String f : new String[] {"gloam_tree -13 -60 -10", "bone_tree 9 -60 -15", "ember_tree -4 -60 -17", "flora_forest 6 -60 -9", "flora_forest -8 -60 -8"}) server.runCommand("place feature " + Arachnophobia.ID + ":" + f);
		Kind[] all = {Kind.TARANTULA, Kind.WIDOW, Kind.STALKER, Kind.MANTIS, Kind.EMPEROR, Kind.REAPER, Kind.BROODMOTHER, Kind.BONEKING};
		for (int i = 0; i < all.length; i++) {
			if (!mine("duel", i, all.length)) continue;
			Kind k = all[i]; double w = k.width; server.runCommand("tp @e[type=!player] 0 -400 0"); context.waitTicks(4); server.runCommand("kill @e[type=!player]"); context.waitTicks(4);
			double gap = w * .5 + 1.1; server.runCommand("tp @a 0 -52 " + (6 + w * 3)); context.waitTicks(6);
			server.runCommand("summon minecraft:husk " + (gap + .4) + " -60 0 {NoAI:1b,Invulnerable:1b,Silent:1b,PersistenceRequired:1b,Rotation:[90f,0f]}");
			server.runCommand("summon " + Arachnophobia.ID + ":" + k.id() + " -1.2 -60 0 {PersistenceRequired:1b,Rotation:[-90f,0f]}"); context.waitTicks(3);
			server.runOnServer(s -> { net.minecraft.entity.LivingEntity prey = null; for (Entity e : s.getOverworld().iterateEntities()) if (e instanceof net.minecraft.entity.mob.HuskEntity h) prey = h; for (Entity e : s.getOverworld().iterateEntities()) if (e instanceof dev.center.arachnophobia.SpiderMob m) m.setTarget(prey); });
			double r = 2.6 + w * 1.5 + (k.boss ? 3.5 : 0), h = -60 + .7 + k.height * .9;
			camera(context, -1, eye(0, -r * .55, h, r, 0, -60 + k.height * .45, 0, 52), eye(60, r * .1, h + .2, r * 1.1, .2, -60 + k.height * .45, 0, 52), eye(120, r * .75, h, r * .85, .1, -60 + k.height * .45, 0, 52));
			for (int q = 0; q < 116; q++) { context.waitTick(); frames(context, String.format(Locale.ROOT, "d%d_%s", i, k.id()), 3); }
			context.runOnClient(c -> { Cinema.stop(); Cinema.tour = false; });
		}
		clear(server);
	}

	/** Every spread of the handbook as the player sees it, then the page with the pointer on an item. */
	private static void guide(ClientGameTestContext context, TestServerContext server) {
		context.runOnClient(c -> { c.options.hudHidden = false; c.getLanguageManager().setLanguage("ru_ru"); c.options.language = "ru_ru"; c.reloadResources(); }); context.waitTicks(20); context.waitFor(c -> c.getOverlay() == null, 1200);
		context.runOnClient(c -> Guide.open(0, 0)); context.waitTicks(20);
		int n = context.computeOnClient(c -> ((Guide) c.currentScreen).chapters());
		for (int i = 0; i < n; i++) {
			int q = i, leaves = context.computeOnClient(c -> ((Guide) c.currentScreen).leaves(q));
			for (int l = 0; l < leaves; l += 2) { int k = l; context.runOnClient(c -> Guide.open(q, k)); context.waitTicks(14); frames(context, String.format(Locale.ROOT, "g%02d_%d", i, l), 1); }
		}
		context.runOnClient(c -> { c.setScreen(null); c.options.hudHidden = true; });
	}

	/** Every stroke of FxDraw in turn, dusk behind it. */
	private static void effects(ClientGameTestContext context, TestServerContext server) {
		clear(server); server.runCommand("time set 13300"); server.runCommand("gamemode spectator @a"); server.runCommand("fill -12 -61 -14 12 -61 8 " + Arachnophobia.ID + ":silkstone_tiles"); server.runCommand("tp @a 0 -58.6 7.5 facing 0 -59.4 -1"); context.waitTicks(20);
		int[] tint = {0xE23A3C, 0xCFE4FF, 0xFF8A2C, 0xA060F0, 0x8FF0E4, 0x9EC4FF, 0xFF8A2C, 0xFFD268, 0xCFE4FF, 0x8FF0E4, 0xA060F0, 0xFF8A2C, 0xFF8A2C, 0x9BE04A, 0xE9E2F4, 0xE23A3C, 0x4A1420, 0x8FF0E4, 0x9BE04A};
		for (dev.center.arachnophobia.Fx.Kind k : dev.center.arachnophobia.Fx.Kind.values()) {
			int life = switch (k) { case RUNE, VORTEX, WEB, SHELL, CRACK, SMOKE -> 30; case SLASH, CLAWS, WHIRL, BEAM, BOLT -> 11; default -> 16; };
			boolean line = java.util.Set.of("BEAM", "BOLT", "COMET", "THREAD").contains(k.name()), low = java.util.Set.of("RING", "RUNE", "PILLAR", "CRACK", "SHARDS").contains(k.name()), dir = java.util.Set.of("SLASH", "CONE", "CLAWS").contains(k.name());
			net.minecraft.util.math.Vec3d a = line ? new net.minecraft.util.math.Vec3d(-5, -58.6, 0) : new net.minecraft.util.math.Vec3d(k == dev.center.arachnophobia.Fx.Kind.CONE ? -4 : 0, low ? -60 : -58.8, 0), b = line ? new net.minecraft.util.math.Vec3d(5, -59.2, -1) : dir ? new net.minecraft.util.math.Vec3d(k == dev.center.arachnophobia.Fx.Kind.CONE ? 1 : .3, 0, k == dev.center.arachnophobia.Fx.Kind.CONE ? 0 : 1) : k == dev.center.arachnophobia.Fx.Kind.WEB ? new net.minecraft.util.math.Vec3d(0, 0, 1) : net.minecraft.util.math.Vec3d.ZERO;
			double size = switch (k) { case BEAM, BOLT -> .12; case THREAD -> .08; case COMET -> .7; case PILLAR -> .9; case VORTEX, SHELL, BURST, SPLASH, SMOKE, CLAWS -> 1.7; case CONE -> 8; default -> 2.8; };
			server.runOnServer(q -> dev.center.arachnophobia.Fx.at(q.getOverworld(), k, tint[k.ordinal()], a, b, size, life)); context.waitTick();
			for (int i = 0; i < life + 1; i++) { context.waitTick(); frames(context, "x_" + k.name().toLowerCase(Locale.ROOT), 3); }
		}
		clear(server);
	}

	/** All the furniture on a floor of its own, four rows, the camera goes along. */
	private static void props(ClientGameTestContext context, TestServerContext server) {
		clear(server); server.runCommand("time set 13000"); server.runCommand("gamemode spectator @a");
		server.runCommand("fill -4 -61 -4 60 -61 24 " + Arachnophobia.ID + ":silkstone_tiles");
		String[] names = dev.center.arachnophobia.Props.ALL.keySet().toArray(new String[0]);
		for (int i = 0; i < names.length; i++) {
			int x = i % 9 * 4, z = i / 9 * 6; String n = names[i]; boolean hang = java.util.List.of("bone_chandelier", "web_lantern", "soul_censer", "hanged_bones", "hanging_cage", "meat_hooks").contains(n), wall = java.util.List.of("bone_sconce", "shackles", "tapestry", "beast_trophy", "crossed_blades").contains(n);
			if (hang) { server.runCommand("setblock " + x + " -57 " + z + " " + Arachnophobia.ID + ":silkstone_bricks"); server.runCommand("setblock " + x + " -58 " + z + " " + Arachnophobia.ID + ":" + n + "[facing=south]"); }
			else if (wall) { server.runCommand("fill " + x + " -60 " + (z - 1) + " " + x + " -57 " + (z - 1) + " " + Arachnophobia.ID + ":silkstone_bricks"); server.runCommand("setblock " + x + " -58 " + z + " " + Arachnophobia.ID + ":" + n + "[facing=south]"); }
			else server.runCommand("setblock " + x + " -60 " + z + " " + Arachnophobia.ID + ":" + n + "[facing=south]");
		}
		context.waitTicks(30);
		for (int row = 0; row * 9 < names.length; row++) for (int k = 0; k < 3; k++) { int x = k * 12 + 4, z = row * 6; server.runCommand(String.format(Locale.ROOT, "tp @a %d.5 -58.6 %.1f facing %d.5 -59.2 %d.5", x + 1, z + 5.4, x, z)); context.waitTicks(12); frames(context, "p" + row + k, 1); }
		clear(server);
	}

	/** Chests, spikes and webs in rows; then every machine with a cow under it. */
	private static void ware(ClientGameTestContext context, TestServerContext server) {
		clear(server); server.runCommand("time set 6000"); server.runCommand("gamemode spectator @a"); String id = Arachnophobia.ID + ":";
		server.runCommand("fill -4 -61 -4 60 -61 40 " + id + "silkstone_tiles"); int i = 0;
		for (String n : dev.center.arachnophobia.Ware.ALL.keySet()) {
			if (dev.center.arachnophobia.Ware.GEARS.containsKey(n)) continue;
			boolean two = dev.center.arachnophobia.Ware.CHESTS.containsKey(n) || n.endsWith("spike_floor") || n.startsWith("crumbling");
			for (int k = 0; k < (two ? 2 : 1); k++) {
				int x = i % 9 * 3, z = i / 9 * 5; i++; String st = dev.center.arachnophobia.Ware.CHESTS.containsKey(n) ? "[facing=south,open=" + (k == 1) + "]" : n.endsWith("spike_floor") ? "[extended=" + (k == 1) + "]" : n.startsWith("crumbling") ? "[stage=" + k + "]" : dev.center.arachnophobia.Ware.WEBS.containsKey(n) ? "[facing=south]" : "";
				if (n.equals("web_curtain") || n.equals("web_corner")) { server.runCommand("setblock " + x + " -60 " + (z - 1) + " " + id + "silkstone_bricks"); if (n.equals("web_corner")) server.runCommand("setblock " + (x - 1) + " -60 " + z + " " + id + "silkstone_bricks"); }
				server.runCommand("setblock " + x + " -60 " + z + " " + id + n + st);
			}
		}
		context.waitTicks(20); int rows = (i + 8) / 9;
		if (mine("ware", 0, 10)) for (int row = 0; row < rows; row++) for (int k = 0; k < 3; k++) { int x = k * 9 + 3, z = row * 5; server.runCommand(String.format(Locale.ROOT, "tp @a %d.5 -58.2 %.1f facing %d.5 -59.6 %d.5", x + 1, z + 5.2, x, z)); context.waitTicks(8); frames(context, "w" + row + k, 1); }
		clear(server);
		String[][] how = {{"swinging_blade", "0 -54 0", "0 -60 0"}, {"floor_saw", "0 -61 0", "0 -60 0"}, {"crusher", "0 -54 0", "0 -60 0"}, {"spitting_face", "0 -59 -4", "0 -60 2"}, {"flame_vent", "0 -61 0", "0 -60 0"}, {"spike_floor", "0 -61 0", "0 -60 0"}, {"doom_rune", "0 -60 0", "0 -60 0"}, {"web_snare", "0 -60 0", "0 -60 0"}, {"bone_spikes", "0 -60 0", "0 -58 0"}};
		int hn = 0; for (String[] h : how) {
			if (!mine("ware", ++hn, 10)) continue; System.out.println("[Ware] start " + h[0]);
			server.runCommand("fill -8 -61 -8 8 -61 8 " + id + "silkstone_tiles"); server.runCommand("fill -8 -60 -8 8 -50 8 air"); server.runCommand("fill -5 -60 -6 5 -53 -6 " + id + "silkstone_bricks"); server.runCommand("setblock " + h[1] + " " + id + h[0] + (dev.center.arachnophobia.Ware.GEARS.containsKey(h[0]) ? "[facing=south]" : ""));
			boolean face = h[0].equals("spitting_face"); // the face only cares for people
			server.runCommand(String.format(Locale.ROOT, "tp @a 5.5 -57.6 %s facing 0.5 -58.4 0.5", h[0].equals("floor_saw") ? "5.5" : "6.5")); if (!face) server.runCommand("summon cow " + h[2].replace(" -", ".5 -").replaceFirst(" 0$", " 0.5") + " {Tags:[\"v\"],NoAI:0b,Health:200f,attributes:[{id:\"max_health\",base:200},{id:\"movement_speed\",base:0}]}"); context.waitTicks(4);
			for (int q = 0; q < 110; q++) { context.waitTick(); if (q % 2 == 0) frames(context, "m_" + h[0], 3); }
			if (!face) System.out.println("[Ware] " + h[0] + " " + server.computeOnServer(s -> { for (Entity e : s.getOverworld().iterateEntities()) if (e instanceof net.minecraft.entity.passive.CowEntity c) return "cow " + c.getHealth() + "/" + c.getMaxHealth(); return "no cow"; })); server.runCommand("kill @e[tag=v]");
		}
		clear(server);
	}

	/** The great rooms one after another, and a nest that hatches in front of somebody. */
	private static void halls(ClientGameTestContext context, TestSingleplayerContext game, TestServerContext server) {
		clear(server); server.runCommand("gamemode spectator @a");
		Object[][] list = {{"catacombs", 29}, {"nether", 30}, {"web", 31}, {"mire", 32}, {"catacombs", 33}, {"nether", 34}, {"catacombs", 35}, {"nether", 36}, {"catacombs", 37}, {"crystal", 38}, {"bone", 39}, {"mire", 40}, {"web", 41}, {"crystal", 42}, {"bone", 43}, {"nether", 44}, {"bone", 45}, {"web", 46}};
		for (int i = 0; i < list.length; i++) {
			if (!mine("halls", i, list.length)) continue;
			String theme = (String) list[i][0]; int kind = (int) list[i][1], X = 200 + i * 80, Z = 200, base = 0; boolean arena = kind == 0;
			int[] g0 = arena ? new int[] {22, 19, 1} : dev.center.arachnophobia.world.Halls.size(kind); int size = g0[0] * 2 + 1;
			server.runCommand("tp @a " + X + " 20 " + Z); context.waitTicks(30);
			server.runOnServer(s -> {
				ServerWorld w = s.getOverworld();
				var piece = new dev.center.arachnophobia.world.LairPiece(theme, kind, X - size / 2, base - g0[2] + (arena ? 1 : 0), Z - size / 2, size, g0[1] + g0[2] + 1, size, 4321 + kind * 7L, arena ? 0 : g0[2]);
				var box = piece.getBoundingBox(); var g = w.getChunkManager().getChunkGenerator();
				for (int cx = box.getMinX() >> 4; cx <= box.getMaxX() >> 4; cx++) for (int cz = box.getMinZ() >> 4; cz <= box.getMaxZ() >> 4; cz++) { w.getChunk(cx, cz); var cp = new net.minecraft.util.math.ChunkPos(cx, cz); piece.generate(w, w.getStructureAccessor(), g, w.getRandom(), new net.minecraft.util.math.BlockBox(cp.getStartX(), box.getMinY(), cp.getStartZ(), cp.getEndX(), box.getMaxY(), cp.getEndZ()), cp, BlockPos.ORIGIN); }
				for (Entity e : Lists.newArrayList(w.iterateEntities())) if (e instanceof net.minecraft.entity.mob.MobEntity m) m.setAiDisabled(true);
			});
			System.out.println("[Halls] " + theme + " " + kind); context.waitTicks(20); settle(context, game); context.waitTicks(16);
			double r = g0[0] - 3.2;
			switch (kind) {
				case 20 -> camera(context, -1, eye(0, X - r, 3, Z + .5, X + 4, 4, Z, 72), eye(36, X - r + 2, 7, Z + 5, X + 5, 5, Z - 3, 72), eye(72, X - 6.5, 11.4, Z + 6.5, X + 6, 5, Z - 4, 74));
				case 21 -> camera(context, -1, eye(0, X - r - 1, 4, Z + .5, X + 4, -1, Z, 74), eye(36, X - 6, 4.4, Z + 5.5, X + 3, -6, Z - 3, 76), eye(72, X + 2, 3.4, Z + 7, X - 1, -14, Z - 3, 78));
				case 23 -> camera(context, -1, eye(0, X - r + 1, 3, Z + .5, X + 4, 6, Z, 74), eye(36, X - 5, 8, Z + 5, X + 4, 9, Z - 4, 76), eye(72, X + 3, 11, Z + 6, X - 4, 6, Z - 5, 76));
				case 25 -> camera(context, -1, eye(0, X - 1, 3, Z + 12.4, X, 7.5, Z - 4, 84), eye(36, X + 4, 6, Z + 12, X, 8, Z - 5, 84), eye(72, X + 9, 9, Z + 10, X - 1, 8, Z - 6, 84));
				case 0 -> camera(context, -1, eye(0, X - 15, 10, Z - 15, X, 3, Z, 70), eye(36, X + 1, 11, Z - 18, X, 3, Z, 70), eye(72, X + 16, 9, Z - 13, X, 3, Z, 70));
				default -> camera(context, -1, eye(0, X - r, 3.2, Z + .5, X + 4, 2.4, Z, 74), eye(36, X - 4, 4.4, Z + 4, X + 6, 3, Z - 3, 74), eye(72, X + 4, 4.6, Z + 6, X - 3, 2.4, Z - 6, 74));
			}
			for (int q = 0; q < 72; q++) { context.waitTick(); if (q % (kind > 32 ? 3 : 1) == 0) frames(context, String.format(Locale.ROOT, "h%02d_%s_%d", i, theme, kind), 3); }
			context.runOnClient(c -> { Cinema.stop(); Cinema.tour = false; });
		}
		if (true) return;
		clear(server); server.runCommand("tp @a 0 -60 9 180 0"); context.waitTicks(20); // the nest
		server.runCommand("fill -30 -61 -30 30 -61 30 " + Arachnophobia.ID + ":web_grass"); server.runCommand("place feature " + Arachnophobia.ID + ":brood_mound 0 -58 0"); server.runCommand("place feature " + Arachnophobia.ID + ":brood_mound -9 -58 -5");
		server.runCommand("setblock 4 -60 2 " + Arachnophobia.ID + ":brood_nest"); server.runCommand("effect give @a resistance 9000 4 true"); server.runCommand("gamemode survival @a");
		context.waitTicks(10);
		camera(context, -1, eye(0, 7.5, -57.4, 8.5, 1.5, -59, 0, 58), eye(110, 8.5, -57.9, 5.5, 2.5, -59.3, 1, 54));
		for (int q = 0; q < 110; q++) { context.waitTick(); frames(context, "h99_nest", 3); }
		context.runOnClient(c -> { Cinema.stop(); Cinema.tour = false; }); clear(server);
	}

	/** Ordinary biomes as they come out of the generator now: what stands in them, and a look at the nearest two. */
	private static void lands(ClientGameTestContext context, TestServerContext server, TestSingleplayerContext game) {
		context.runOnClient(c -> c.options.getViewDistance().setValue(9)); server.runCommand("gamemode spectator @a"); server.runCommand("time set 3000"); server.runCommand("gamerule doDaylightCycle false"); server.runCommand("gamerule doWeatherCycle false");
		String[] all = {"forest", "desert", "jungle", "savanna", "swamp", "snowy_plains", "taiga", "badlands", "dark_forest", "plains", "warm_ocean", "windswept_hills", "=fern_lowland", "=horsetail_marsh", "=tar_flats", "=fungus_wood", "=bone_steppe", "=trilobite_reef", "+husk_shores", "+nacre_reef", "+void_orchard", "+silent_molt", "+star_hive", "-pyre_hive", "-brood_gardens", "-carrion_flats"};
		for (int i = 0; i < all.length; i++) {
			if (!mine("lands", i, all.length)) continue; final int old = i; String n = all[i].replaceAll("[+=-]", ""); boolean end = all[i].startsWith("+"), hell = all[i].startsWith("-"); RegistryKey<World> dim = end ? World.END : hell ? World.NETHER : World.OVERWORLD; String in = "execute in " + dim.getValue() + " run ";
			BlockPos at = server.computeOnServer(s -> { var f = s.getWorld(dim).locateBiome(b -> b.matchesKey(RegistryKey.of(net.minecraft.registry.RegistryKeys.BIOME, end || hell || all[old].startsWith("=") ? Arachnophobia.id(n) : net.minecraft.util.Identifier.ofVanilla(n))), new BlockPos(end ? 1600 : 0, 64, 0), 6400, 48, 64); return f == null ? null : f.getFirst(); });
			if (at == null) { System.out.println("[Lands] " + n + " not found"); continue; }
			dev.center.arachnophobia.world.Wonders.SEEN.clear(); server.runCommand(in + "tp @a " + at.getX() + (hell ? " 70 " : " 130 ") + at.getZ() + " 0 40"); context.waitTicks(200); settle(context, game); context.waitTicks(100);
			java.util.List<Object[]> got = new java.util.ArrayList<>(dev.center.arachnophobia.world.Wonders.SEEN); java.util.TreeMap<String, Integer> by = new java.util.TreeMap<>(); for (Object[] g : got) by.merge(g[0].toString(), 1, Integer::sum);
			System.out.println("[Lands] " + n + " at " + at + ": " + got.size() + " " + by);
			got.sort(java.util.Comparator.comparingDouble(g -> ((BlockPos) g[1]).getSquaredDistance(at))); java.util.Set<Object> kinds = new java.util.HashSet<>(); int shown = 0;
			for (Object[] g : got) { if (shown == 3 || !kinds.add(g[0])) continue; shown++; BlockPos q = (BlockPos) g[1]; int up = hell ? 8 : g[0] == dev.center.arachnophobia.world.Marvel.Type.TREE ? 34 : 15; double deg = shown * 2.1; double far = hell ? 17 : 30, x = q.getX() + Math.cos(deg) * far, z = q.getZ() + Math.sin(deg) * far; server.runCommand(in + String.format(Locale.ROOT, "tp @a %.1f %d %.1f", x, q.getY() + up, z)); context.waitTicks(50); settle(context, game);
				camera(context, -1, eye(0, x, q.getY() + up, z, q.getX(), q.getY() + up * .4, q.getZ(), 72), eye(50, q.getX() + Math.cos(deg + .5) * far * .85, q.getY() + up * .8, q.getZ() + Math.sin(deg + .5) * far * .85, q.getX(), q.getY() + up * .4, q.getZ(), 72)); for (int k = 0; k < 50; k++) { context.waitTick(); frames(context, "l" + String.format("%02d", all.length) + "_" + n + shown, 2); } context.runOnClient(c -> { Cinema.stop(); Cinema.tour = false; }); }
		}
	}

	/** The four great dungeons where the generator put them, flown through along their own plan. */
	private static void vast(ClientGameTestContext context, TestServerContext server, TestSingleplayerContext game) {
		if (SCENES.contains("vastmine")) { // caves beside mineshafts
			context.runOnClient(c -> c.options.getViewDistance().setValue(8)); server.runCommand("gamemode spectator @a"); int all = 0, shown = 0;
			for (int i = 0; i < 4; i++) {
				BlockPos from = new BlockPos(i * 900, 60, i * 700), at = server.computeOnServer(s -> s.getOverworld().locateStructure(net.minecraft.registry.tag.StructureTags.MINESHAFT, from, 60, false)); if (at == null) continue;
				server.runCommand("tp @a " + at.getX() + " 90 " + at.getZ()); context.waitTicks(260); settle(context, game); context.waitTicks(60);
				java.util.List<BlockPos> nests = server.computeOnServer(s -> { java.util.List<BlockPos> l = new java.util.ArrayList<>(); ServerWorld w = s.getOverworld(); for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) { var ch = w.getChunk((at.getX() >> 4) + x, (at.getZ() >> 4) + z); if (ch.getStructureReferences().keySet().stream().noneMatch(k -> k instanceof net.minecraft.world.gen.structure.MineshaftStructure)) continue; BlockPos.Mutable p = new BlockPos.Mutable(); for (int a = 0; a < 16; a++) for (int b = 0; b < 16; b++) for (int y = -58; y < 66; y++) if (ch.getBlockState(p.set(ch.getPos().getStartX() + a, y, ch.getPos().getStartZ() + b)).isOf(dev.center.arachnophobia.Content.BROOD_NEST)) l.add(p.toImmutable()); } return l; });
				all += nests.size(); System.out.println("[Proof] mine at " + at + " nests " + nests);
				for (BlockPos n : nests) { if (shown++ > 5) break; server.runCommand("tp @a " + (n.getX() + 4.5) + " " + (n.getY() + 1) + " " + (n.getZ() + .5) + " 90 14"); server.runCommand("effect give @a night_vision 999 0 true"); context.waitTicks(60); shot(context, "mine_" + shown); }
			}
			System.out.println("[Proof] " + (all > 2 ? "PASS" : "FAIL") + " spider caves by the mines: " + all); return;
		}
		context.runOnClient(c -> c.options.getViewDistance().setValue(9));
		String[][] all = {{"cathedral", "web_world", "cathedral"}, {"well_of_mothers", "web_world", "well"}, {"ash_citadel", "cinder_wilds", "citadel"}, {"titan_bones", "cinder_wilds", "titan"}, {"anthill", "undergrowth", "anthill"}, {"garden", "undergrowth", "garden"}, {"pagoda", "undergrowth", "pagoda"}, {"bed", "undergrowth", "bed"}, {"pit", "undergrowth", "pit"}, {"nautilus", "the_end", "nautilus"}, {"chrysalis", "the_end", "chrysalis"}, {"hamlet", "overworld", "hamlet"}, {"mastaba", "overworld", "mastaba"}, {"apiary", "overworld", "apiary"}, {"sunken", "overworld", "sunken"}, {"lanternmine", "overworld", "lanternmine"}, {"viaduct", "overworld", "viaduct"}, {"pyrefort", "the_nether", "pyrefort"}, {"clockwork", "the_end", "clockwork"}, {"organ", "the_end", "organ"}, {"pride", "overworld", "pride"}, {"coil", "overworld", "coil"}, {"cattown", "overworld", "cattown"}, {"oasis", "overworld", "oasis"}, {"piles", "overworld", "piles"}, {"longhouses", "overworld", "longhouses"}, {"burgh", "overworld", "burgh"}, {"croft", "overworld", "croft"}, {"lodge", "overworld", "lodge"}, {"bazaar", "overworld", "bazaar"}, {"camp", "overworld", "camp"}, {"burrows", "overworld", "burrows"}, {"icering", "overworld", "icering"}, {"drowned", "overworld", "drowned"}, {"crater", "overworld", "crater"}, {"whalers", "overworld", "whalers"}, {"wrecks", "overworld", "wrecks"}, {"seacity", "overworld", "seacity"}, {"grotto", "overworld", "grotto"}, {"tollgate", "overworld", "tollgate"}, {"stockade", "overworld", "stockade"}, {"gallowsyard", "overworld", "gallowsyard"}, {"rookery", "overworld", "rookery"}, {"slagworks", "overworld", "slagworks"}, {"blackkeep", "overworld", "blackkeep"}, {"lighthouse", "overworld", "lighthouse"}, {"piratebay", "overworld", "piratebay"}, {"court_sand", "overworld", "court_sand"}, {"court_gold", "overworld", "court_gold"}, {"court_star", "overworld", "court_star"}, {"court_knight", "overworld", "court_knight"}, {"court_bone", "overworld", "court_bone"}, {"court_goblin", "overworld", "court_goblin"}, {"court_ice", "overworld", "court_ice"}, {"court_flower", "overworld", "court_flower"}, {"court_snow", "overworld", "court_snow"}, {"court_stocks", "overworld", "court_stocks"}, {"court_forge", "the_nether", "court_forge"}, {"court_hell", "the_nether", "court_hell"}, {"court_creeper", "overworld", "court_creeper"}, {"court_crab", "overworld", "court_crab"}, {"court_wyrm", "overworld", "court_wyrm"}, {"court_heaven", "overworld", "court_heaven"}, {"court_piglin", "the_nether", "court_piglin"}, {"court_ender", "the_end", "court_ender"}}; boolean far = SCENES.contains("vastfar");
		for (int i = 0; i < all.length; i++) {
			boolean court = i >= 20, survey = SCENES.contains("survey"); if (SCENES.contains("vastking") != all[i][0].startsWith("court_")) continue; if (SCENES.contains("vastking") && !SCENES.contains("vastking" + (java.util.Set.of("court_creeper", "court_crab", "court_wyrm", "court_heaven", "court_piglin", "court_ender").contains(all[i][0]) ? "efg".charAt(i % 3) : "abcd".charAt(i % 4)))) continue; if (SCENES.contains("vastking")) { } else if (survey) { if (SCENES.contains("fort") ? i < 39 : !mine("vastsurvey", i, all.length)) continue; } else if (SCENES.contains("vastmenu") ? i != 26 : SCENES.contains("vastisles") ? i < 45 : SCENES.contains("vastgate") ? i != 39 : SCENES.contains("vastsea") ? i < 35 || i > 36 : SCENES.contains("vastfloor") ? i < 37 || i > 38 : SCENES.contains("vastfort") ? i < 39 || i > 44 : SCENES.contains("vastlair") ? i < 32 || i > 34 : SCENES.contains("vasttownb") ? i < 27 || i > 31 : SCENES.contains("vasttown") ? i < 22 || i > 26 : SCENES.contains("vastcourt") ? i < 20 || i >= 22 : court) continue;
			if (!court && !survey) if (far != i >= 9 || !(far ? (i < 18 ? !SCENES.contains("vastfarclock") && !SCENES.contains("vastfarorgan") && mine("vastfar", i - 9, 9) : SCENES.contains(i == 18 ? "vastfarclock" : "vastfarorgan")) : mine("vast", i, 9))) continue;
			String name = all[i][0], dim = (i >= 9 ? "minecraft" : Arachnophobia.ID) + ":" + all[i][1], shape = all[i][2];
			RegistryKey<World> key = RegistryKey.of(net.minecraft.registry.RegistryKeys.WORLD, net.minecraft.util.Identifier.of(dim));
			long t0 = System.currentTimeMillis();
			BlockPos at = server.computeOnServer(s -> { ServerWorld w = s.getWorld(key); var e = s.getRegistryManager().getOrThrow(net.minecraft.registry.RegistryKeys.STRUCTURE).getEntry(Arachnophobia.id(name)).orElseThrow(); var f = w.getChunkManager().getChunkGenerator().locateStructure(w, net.minecraft.registry.entry.RegistryEntryList.of(e), new BlockPos(100, 60, 100), SCENES.contains("vastking") ? 9 : 40, false); return f == null ? null : f.getFirst(); });
			System.out.println("[Vast] " + name + " at " + at + " in " + (System.currentTimeMillis() - t0) + " ms");
			if (at == null) continue;
			server.runCommand("execute in " + dim + " run tp @a " + at.getX() + " 130 " + at.getZ()); context.waitTicks(60);
			Object[][][] own = new Object[1][][]; int[] o = server.computeOnServer(s -> { ServerWorld w = s.getWorld(key); var st = s.getRegistryManager().getOrThrow(net.minecraft.registry.RegistryKeys.STRUCTURE).get(Arachnophobia.id(name)); var start = w.getChunk(at.getX() >> 4, at.getZ() >> 4, net.minecraft.world.chunk.ChunkStatus.STRUCTURE_STARTS).getStructureStart(st); if (start == null) return null; own[0] = ((dev.center.arachnophobia.world.Colossus.Piece) start.getChildren().get(0)).chests(); return ((dev.center.arachnophobia.world.Colossus.Piece) start.getChildren().get(0)).origin(); });
			if (o == null) { System.out.println("[Vast] no start"); continue; }
			double[][] path = switch (shape) { // tick, eye, target, in the plan of the building
				case "cathedral" -> new double[][] {{0, 0, 8, 41, 0, 13, -10, 74}, {70, 0, 12, 22, 0, 16, -30, 74}, {130, 5, 17, 2, -2, 20, -30, 76}, {190, 0, 9, -22, 0, 5, -44, 72}, {230, 14, 17, 26, -4, 12, 0, 76}, {300, 14, 17.5, 4, -6, 14, -20, 76}};
				case "well" -> new double[][] {{0, -11, 99, 4, 6, 84, 0, 78}, {70, -9, 86, 7, 3, 66, -3, 78}, {140, 6, 60, 9, -4, 40, -3, 78}, {200, 9, 46, 2, -3, 26, 2, 76}, {250, 6, 24, -8, -2, 6, 2, 76}, {300, 9, 9, 9, 0, 3, 0, 70}};
				case "citadel" -> new double[][] {{0, 72, 44, 100, 0, 16, 10, 60}, {80, 10, 30, 92, 0, 18, 0, 60}, {130, 0, 8, 66, 0, 8, 20, 66}, {180, 0, 6, 34, 0, 9, 0, 68}, {230, 0, 6, 16, 0, 7, -19, 74}, {280, 0, 8, 4, 0, 6, -19, 74}};
				case "anthill" -> new double[][] {{0, 44, 34, 70, 0, 6, 0, 64}, {40, 0, 6, 32, 0, 9, -10, 78}, {41, 12, 5, 6, 0, 12, -14, 80}, {81, 30, 12, 20, 0, 8, -8, 78}, {82, 5, 3, -14, -8, 3, -30, 82}, {112, 5, 10, -14, -8, 10, -30, 82}, {113, 9, -11, 15, -1, -14, -12, 82}, {183, -9, -11, 13, 1, -14, -12, 82}};
				case "lighthouse" -> new double[][] {{0, 58, 30, 60, 0, 18, 0, 62}, {50, -30, 18, 50, 0, 18, -4, 70}, {51, 10, 5, 26, 0, 16, -10, 82}, {91, 0, 4, 20, 0, 14, -16, 86}, {92, 3, 10, -13, -4, 9, -20, 92}, {112, -3, 18, -13, 4, 17, -20, 92}, {113, 8.5, 42, -8, -4, 42, -20, 86}, {153, -8.5, 42, -8, 4, 44, -20, 86}};
				case "piratebay" -> new double[][] {{0, 40, 40, 74, 0, 2, -4, 64}, {50, -36, 24, 60, 0, 4, -8, 70}, {51, -3, 4, 8, -3, 7, -34, 80}, {91, -3, 4, -16, -3, 7, -34, 84}, {92, -8, 5, -29, 2, 4, -38, 92}, {112, 1, 5, -29, -8, 4, -38, 92}, {113, 24, -4, -21, 19, -6, -31, 92}, {133, 21, -4, -21, 26, -7, -30, 92}, {134, 7, 9, 13, 7, 8, -14, 84}, {164, 5, 5, 3, 8, 8, -14, 84}};
				case "court_sand" -> new double[][] {{0, 56, 54, 74, 0, 4, -10, 84}, {40, 0, 5, 58, 0, 10, -10, 84}, {80, -14, 2, 22, 6, 10, -34, 84}, {120, 2, -15, -21, 12, -16, -30, 84}, {160, -4, -14, 12, 2, -16, 24, 84}};
				case "court_gold" -> new double[][] {{0, -46, 44, 124, 0, 18, 30, 84}, {40, 0, 6, 92, 0, 22, 40, 84}, {80, 0, 5, 27, 0, 4, 0, 84}, {120, 0, 7, -8, 0, 8, -20, 84}, {160, 90, 54, -50, 0, 24, -10, 84}};
				case "court_star" -> new double[][] {{0, 76, 70, 92, 0, 50, 0, 84}, {40, 0, 8, 54, 0, 24, 0, 84}, {80, -17, 84, 21, 4, 82, -14, 84}, {120, 16, 76, -8, -10, 86, 12, 84}, {160, 6, 7, 14, -6, 9, -12, 84}};
				case "court_knight" -> new double[][] {{0, 80, 62, 96, 0, 24, 0, 84}, {40, 0, 8, 66, 0, 24, 20, 84}, {80, 0, 7, 14, 0, 14, -40, 84}, {120, 12, 20, -34, -4, 6, 6, 84}, {160, -70, 50, -60, 0, 24, 0, 84}};
				case "court_bone" -> new double[][] {{0, 60, 46, 70, 0, 8, -6, 84}, {40, 0, 6, 74, 0, 12, 40, 84}, {80, 0, 7, 28, 0, 14, -40, 84}, {120, -24, -10, -4, -14, -12, -16, 84}, {160, 40, 14, -10, -20, 14, -20, 84}};
				case "court_goblin" -> new double[][] {{0, 50, 44, 60, 0, 2, -6, 84}, {40, 4, 6, 62, 0, 8, 0, 84}, {80, -16, 7, 18, 20, 5, -14, 84}, {120, 0, 6, -14, 0, 10, -44, 84}, {160, 3, 7, -40, 0, 5, -48, 84}};
				case "court_ice" -> new double[][] {{0, 60, 66, 60, 0, 6, -10, 84}, {40, 2, 7, 58, 0, 12, 10, 84}, {80, 0, 7, 14, 0, 13, -50, 84}, {120, 0, 5, -50, 2, 5, -70, 84}, {160, 2, 12, -40, 0, 8, 20, 84}};
				case "court_flower" -> new double[][] {{0, 48, 40, 66, 0, 8, 0, 84}, {40, 0, 6, 30, 0, 12, -4, 84}, {80, -14, 9, -18, 10, 6, 10, 84}, {120, -10, 4, -48, -2, 3, -40, 84}, {160, 18, 5, 4, 30, 4, -4, 84}};
				case "court_snow" -> new double[][] {{0, 26, 22, 36, 0, 2, -4, 84}, {40, 4, 4, 12, -4, 6, -24, 84}};
				case "court_stocks" -> new double[][] {{0, 34, 30, 50, 0, 2, 0, 84}, {40, 0, 4, 22, 0, 6, -8, 84}, {80, -2, -6, -17, -11, -8, -25, 84}};
				case "court_forge" -> new double[][] {{0, 45, 46, 74, 0, 24, 0, 84}, {40, 0, 7, 74, 0, 24, 40, 84}, {80, 0, 7, 27, 0, 18, -20, 84}, {120, -22, 17, 14, 8, 14, -8, 84}};
				case "court_creeper" -> new double[][] {{0, 60, 46, 66, 0, -8, 0, 84}, {40, 0, 6, 46, 0, -14, -10, 84}, {80, 0, -14, 22, 0, -14, -20, 84}};
				case "court_crab" -> new double[][] {{0, 46, 36, 52, 0, 4, -6, 84}, {40, 0, 6, 34, 4, 8, -20, 84}, {80, 10, 8, 30, 30, 5, 6, 84}};
				case "court_wyrm" -> new double[][] {{0, 40, 50, 76, 0, 22, -24, 84}, {40, 0, 6, 32, 0, 30, -30, 84}, {80, -70, 44, 40, 0, 22, -20, 84}};
				case "court_heaven" -> new double[][] {{0, 56, 48, 84, 0, 4, -6, 84}, {40, 0, 7, 30, 0, 16, -36, 84}, {80, 60, -60, 110, 0, -50, 46, 84}, {120, -36, 12, 14, -60, 8, 2, 84}};
				case "court_piglin" -> new double[][] {{0, 0, 9, 60, 0, 10, 0, 84}, {40, -24, 14, 42, 0, 10, 0, 84}, {80, 0, 8, -10, 0, 7, -48, 84}};
				case "court_ender" -> new double[][] {{0, 54, 40, 76, 0, 16, -10, 84}, {40, 0, 6, 38, 0, 22, -24, 84}, {80, -60, 30, 20, 0, 16, -10, 84}};
				case "court_hell" -> new double[][] {{0, 0, 8, 74, 0, 20, 30, 84}, {40, 0, 6, 46, 0, 14, -50, 84}, {80, 14, -26, 18, -4, 10, -54, 84}, {120, -48, 20, 30, 10, -10, -20, 84}};
				case "tollgate" -> new double[][] {{0, 26, 22, 36, 0, 6, 0, 70}, {50, -10, 8, 30, 0, 7, 0, 74}, {51, 1, 3.4, 20, 0, 6, 0, 82}, {81, 0, 3.4, 9, 0, 6, -6, 82}, {82, 3, 10, 2, -2, 9, -4, 88}, {112, -3, 10, 2, 3, 9, -4, 88}, {113, 4, 5, -8, -14, 3, -18, 84}, {143, 5, 5, -10, 16, 3, -17, 84}};
				case "stockade" -> new double[][] {{0, 22, 24, 32, 0, 2, 0, 68}, {50, -12, 12, 32, 0, 4, 0, 74}, {51, 0, 3.4, 22, 0, 4, 0, 82}, {81, 0, 3.6, 12, 0, 4, -8, 82}, {82, 5, 5, -6, -4, 3, -13, 88}, {112, -4, 5, -6, 3, 2, -13, 88}, {113, -12, 7, -2, 8, 3, 8, 84}, {143, -9, 7, 9, 10, 3, -2, 84}};
				case "gallowsyard" -> new double[][] {{0, 26, 20, 34, 0, 5, 0, 70}, {50, -4, 7, 28, 2, 8, -2, 76}, {51, 0, 5, 18, 7, 9, -4, 80}, {81, 5, 7, 8, 7, 11, -4, 82}, {82, -15, 4, -1, -15, 4, -15, 86}, {112, -12, 5, -4, -17, 3, -15, 86}, {113, -12, -3, -11, -17, -5, -14, 90}, {133, -12, -4, -12, -17, -5, -13, 90}};
				case "rookery" -> new double[][] {{0, 26, 26, 34, 0, 18, 0, 78}, {50, -14, 10, 24, 0, 20, 0, 84}, {51, 0, 3.4, 16, 0, 14, 0, 84}, {81, 2, 3.4, 5, -3, 3, -3, 88}, {82, 3, 13, 3, -3, 12, -2, 90}, {102, 3, 18, 3, -3, 17, -2, 90}, {103, 7, 41, 7, -2, 36, -2, 88}, {143, -7, 41, 6, 2, 36, -2, 88}};
				case "slagworks" -> new double[][] {{0, 28, 24, 34, 0, 0, 0, 70}, {50, -16, 12, 26, 0, 2, 0, 76}, {51, 0, 3.4, 21, 0, 0, 0, 82}, {81, 0, -2, 11, 0, -4, 0, 84}, {82, 10, 2, 10, -4, -5, 0, 84}, {112, -10, 3, 12, 16, 4, 5, 84}, {113, -4, 4, -12, -4, 3, -22, 84}, {143, -10, 5, 14, -17, 4, 6, 84}};
				case "blackkeep" -> new double[][] {{0, 60, 50, 84, 0, 8, 0, 66}, {40, -44, 34, 78, 0, 8, 0, 68}, {41, 0, 5, 56, 0, 8, 38, 78}, {61, 0, 4, 32, 0, 10, 4, 80}, {81, 16, 6, 24, -20, 5, -4, 82}, {101, -16, 6, 4, 20, 5, 22, 82}, {102, 0, 4, 0, 0, 8, -25, 84}, {122, -7, 12, -2, 2, 4, -23, 84}, {123, 11, -4, -15, 6, -9, -8, 90}, {133, 12, -9, -8, -10, -9, -8, 88}, {153, -4, -9, -8, -20, -9, -8, 88}, {154, -11, -7, 4, 0, -14, 14, 90}, {174, 9, -15, 5, 0, -14, 14, 88}, {194, -9, -14, 22, 0, -14, 14, 88}};
				case "whalers" -> new double[][] {{0, 48, 36, 56, 0, 2, 0, 62}, {50, -30, 26, 50, 0, 3, 0, 68}, {51, 0, 3, 41, 0, 3, 0, 80}, {91, 0, 3, 19, 0, 3, -20, 80}, {92, 20, 3, 4, -6, 4, -24, 82}, {132, 3, 4, -23, 0, 3, -36, 84}};
				case "seacity" -> new double[][] {{0, 38, 20, 38, 0, 3, 0, 76}, {60, -30, 16, 34, 0, 3, -4, 78}, {61, 0, 4, 30, 0, 6, 0, 84}, {101, 0, 4, 14, 0, 5, -14, 84}, {102, -14, 6, 4, -33, 9, -13, 84}, {142, -22, 8, -4, -33, 9, -13, 84}, {143, 7, -10, -7, -2, -11, -15, 90}, {183, -7, -10, -7, 2, -11, -15, 90}};
				case "grotto" -> new double[][] {{0, 30, 14, 34, 0, 6, 0, 76}, {50, -24, 12, 34, 0, 6, 0, 76}, {51, 9, 8, 6, -5, 5, -5, 92}, {101, -4, 8, 10, -5, 5, -5, 92}, {102, 4, 3, 8, 6, 2, -6, 92}, {142, 9, 3, 2, -4, 3, 6, 92}};
				case "wrecks" -> new double[][] {{0, 48, 38, 56, 0, 2, 0, 62}, {50, -30, 24, 52, 0, 4, -10, 68}, {51, 0, 3, 30, 0, 6, -20, 80}, {91, 0, 4, 18, 0, 8, -28, 80}, {92, 9, 4, -26, -14, 7, -28, 84}, {132, 6, 3, -27, -18, 5, -29, 84}};
				case "icering" -> new double[][] {{0, 40, 30, 50, 0, 2, 0, 62}, {50, -14, 14, 40, 0, 4, -4, 72}, {51, 0, 4, 34, 0, 6, 0, 80}, {91, 0, 3.6, 14, 0, 5, -20, 80}, {92, -5, 4, -28, -1, 3, -39, 84}, {122, -4, 3.4, -31, 0, 3, -39, 84}};
				case "drowned" -> new double[][] {{0, 44, 34, 62, 0, 4, -6, 62}, {50, 4, 8, 58, 0, 8, 10, 74}, {51, 0, 4, 44, 0, 6, 0, 80}, {91, 0, 4, 14, 0, 6, -24, 80}, {92, 0, 5, -21, 0, 6, -45, 84}, {132, 3, 6, -33, 0, 5, -45, 84}, {133, -19, 4, -24, -21, 2, -45, 84}, {153, -19, 4, -30, -21, 2, -45, 84}};
				case "crater" -> new double[][] {{0, 44, 40, 58, 0, 2, 0, 62}, {50, 6, 12, 60, 0, 8, 10, 74}, {51, 0, 4, 46, 0, 8, 20, 80}, {91, 0, 5, 20, 0, 4, -10, 80}, {92, -14, 7, 10, 12, 3, -10, 84}, {132, -10, 8, -14, 14, 3, 14, 84}};
				case "burgh", "bazaar" -> new double[][] {{0, 46, 38, 66, 0, 2, 0, 62}, {50, -30, 30, 60, 0, 4, 0, 68}, {51, 0, 4, 56, 0, 4, 20, 80}, {91, 0, 3.4, 30, 0, 6, 0, 80}, {92, 11, 5, 11, -14, 5, -12, 84}, {132, 11, 6, -11, -14, 5, 12, 84}, {133, -8, 3.4, 26, 26, 5, 10, 84}, {163, -26, 3.4, 4, -10, 5, -30, 84}, {164, 4, 12, -6, 30, 5, -26, 80}, {194, -4, 14, 6, -30, 4, 26, 80}};
				case "croft", "camp", "lodge", "burrows" -> new double[][] {{0, 22, 18, 30, 0, 2, 0, 66}, {50, -20, 12, 26, 0, 2, 0, 70}, {51, 1, 3.4, 19, 0, 4, -4, 82}, {81, 3.6, 3.4, 6, -8, 3, -6, 82}, {82, 5, 5, -5, -8, 3, 8, 84}, {112, -5, 5, -4, 10, 3, 6, 84}};
				case "cattown", "oasis", "piles", "longhouses" -> new double[][] {{0, 30, 24, 40, 0, 3, 0, 70}, {60, -12, 16, 34, 0, 3, -4, 74}, {61, 1, 4, 24, 0, 5, -4, 80}, {101, 5, 3.4, 11, -10, 3, -4, 80}, {102, 9, 4, -4, -14, 3, 4, 80}, {142, 6, 4, 6, 18, 4, 11, 80}, {143, 0, 3.6, -14, 0, 3.2, -24, 84}, {173, 0, 3.4, -18.5, 0, 3, -24, 86}};
				case "pride" -> new double[][] {{0, 44, 40, 74, 0, 8, -6, 62}, {50, 6, 8, 60, 0, 10, 10, 74}, {51, 0, 5, 40, 0, 10, 10, 80}, {91, 0, 4, 12, 0, 6, -20, 80}, {92, -13, 9, 11, 4, 4, -12, 84}, {122, 12, 9, 10, -4, 4, -12, 84}, {123, 0, 6, -15, 0, 5, -40, 84}, {163, 0, 5, -28, 0, 5, -41, 84}, {164, 22, 4, -20, 18, 3, -34, 86}, {184, 20, 4, -22, 18, 3, -34, 86}};
				case "coil" -> new double[][] {{0, 36, 30, 52, 0, -4, 0, 66}, {50, -6, 14, 30, 0, -10, 0, 76}, {51, 11, -4, 8, -8, -14, -8, 86}, {91, -11, -12, 6, 4, -24, -4, 86}, {92, 15, -22, 16, 0, -30, -4, 86}, {142, -16, -24, 14, 0, -30, -4, 86}, {143, 18, -28, 6, -14, -28, -10, 86}, {173, 6, -28, 14, -14, -28, -10, 86}, {174, 24, -29, 0, 36, -30, 0, 84}, {194, 27, -29, 0, 36, -30, 0, 84}};
				case "sunken" -> new double[][] {{0, 30, 24, 40, 0, 6, 0, 70}, {50, -20, 16, 34, 0, 6, 0, 74}, {51, 8, 5, 10, -4, 8, -8, 86}, {91, -9, 5, 8, 4, 8, -6, 86}, {92, 2, 3, 24, 0, 3, 34, 84}, {112, 2, 3, 26, 2, 2, 36, 84}, {113, 11, -14, 13, 0, -20, -3, 86}, {163, -11, -14, 13, 0, -20, -3, 86}};
				case "lanternmine" -> new double[][] {{0, 36, 30, 46, 0, 15, 0, 62}, {50, -16, 8, 34, 0, 13, 0, 74}, {51, 0, -26, -17, 0, -24, -34, 84}, {91, 4, -25, -20, 0, -24, -40, 84}, {92, 18, -18, -20, 0, -28, -36, 86}, {142, -18, -18, -20, 0, -28, -36, 86}, {143, 34, -26, -33, 40, -28, -36, 84}, {153, 35, -26, -33, 40, -28, -36, 84}};
				case "viaduct" -> new double[][] {{0, 46, 40, 66, 0, -6, -10, 62}, {50, 0, 6, 58, 0, -8, 10, 74}, {51, 0, -8, 34, 0, -9, 0, 80}, {101, 0, -8, 10, 0, -8, -30, 80}, {102, 14, -4, 30, 13, -5, 5, 84}, {122, 14, -4, 24, 13, -5, 0, 84}, {123, 11, -5, -34, 0, -11, -46, 86}, {173, -11, -5, -36, 0, -10, -46, 86}};
				case "pyrefort" -> new double[][] {{0, 17, 21, 20, 0, 14, 0, 86}, {50, -17, 17, 20, 0, 12, 0, 86}, {51, 0, 4, 28, 0, 6, 0, 80}, {81, 0, 4, 18, 0, 6, 0, 80}, {82, 9, 4, 9, 0, 6, -6, 86}, {112, -9, 5, 9, 0, 6, -6, 86}, {113, 11, 32, 12, 0, 26, 2, 84}, {163, -11, 32, 12, 0, 26, 2, 84}};
				case "mastaba" -> new double[][] {{0, 46, 34, 84, 0, 10, 4, 62}, {50, 12, 16, 70, 0, 12, 30, 70}, {51, 0, 6, 32, 0, 9, -10, 78}, {81, 0, 5, 14, 0, 9, -10, 80}, {82, 1, 7, 10, 0, 8, -20, 82}, {112, -4, 5, 0, 6, 9, -10, 82}, {113, 4, 7, -25, -2, 5, -38, 86}, {133, -3, 6, -25, 2, 5, -38, 86}, {134, 6, -15, -11, 0, -17, 20, 84}, {184, -6, -15, -6, 1, -17, 20, 84}, {185, 25, -17, 12, 30, -21, 2, 86}, {205, 24, -17, 0, 30, -21, 10, 86}};
				case "apiary" -> new double[][] {{0, 52, 40, 72, 0, 14, 0, 62}, {50, 14, 12, 58, 0, 18, 0, 72}, {51, 0, 5, 40, 0, 12, 10, 78}, {71, 0, 4, 24, 0, 12, 0, 84}, {72, 0, 5, 13, 0, 14, -10, 88}, {112, 8, 14, 9, -8, 13, -8, 88}, {113, 12, 23, 4, -8, 18, -4, 86}, {133, 10, 13, 25, 14, 12, 20, 88}, {134, 13, -10, 12, 0, -14, -3, 86}, {184, -12, -10, 12, 1, -14, -3, 86}};
				case "hamlet" -> new double[][] {{0, 34, 26, 40, 0, 4, 0, 66}, {50, -10, 8, 30, 4, 4, 0, 76}, {51, 0, 4, 20, 0, 6, -10, 80}, {91, 4, 4, 9, 14, 4, 9, 80}, {92, 0, 4.6, -16, 1, 3, -24, 86}, {112, -3, 4.4, -17, 3, 3, -24, 86}, {113, -6, 3, -2, -14, 4, 8, 80}, {153, 6, 3, -4, 16, 4, -9, 80}};
				case "clockwork" -> new double[][] {{0, 40, 36, 62, 0, 26, 0, 62}, {50, 6, 12, 44, 0, 24, 0, 74}, {51, 0, 3, 12, 0, 8, 0, 86}, {71, 7, 4, 10, 0, 9, -4, 86}, {72, 0, 14, 11, 0, 11, -4, 88}, {102, 9, 13, 7, -3, 11, -4, 88}, {103, 10, 31, 8, -4, 31, -8, 88}, {163, -10, 31, 8, 4, 31, -8, 88}};
				case "organ" -> new double[][] {{0, 48, 40, 70, 0, 20, 0, 62}, {50, 5, 10, 58, 0, 18, 20, 74}, {51, 0, 6, 27, 0, 13, -30, 84}, {111, 0, 7, -8, 0, 15, -34, 84}, {112, 13, 11, 18, -4, 10, -20, 86}, {142, 13, 11, 6, -4, 10, -30, 86}, {143, 0, 5, -20, 0, 20, 30, 84}, {173, 0, 8, -16, 0, 20, 30, 84}};
				case "nautilus" -> new double[][] {{0, 40, 30, 66, 0, 12, 0, 64}, {50, -26, 16, 56, 0, 14, 0, 66}, {51, 0, 5, 24, 0, 11, 0, 84}, {91, 9, 4, 11, 0, 13, 0, 84}, {92, 21, 5, -9, 11, 4, -20, 84}, {132, 21, 5, 12, 23, 4, 23, 84}, {133, 10, 15, -9, -4, 14, 4, 86}, {183, -10, 15, -8, 4, 17, 6, 86}};
				case "chrysalis" -> new double[][] {{0, 60, 40, 70, 0, 40, 0, 64}, {50, 10, 8, 46, 0, 36, 0, 76}, {51, 0, 4, 28, 0, 8, 10, 80}, {71, 5, 4, 8, -3, 6, -8, 84}, {91, 5, 20, 8, -3, 22, -8, 84}, {92, -5, 36, 8, 3, 38, -8, 84}, {132, 5, 52, 8, -3, 54, -8, 84}, {133, 9, 70, 8, -2, 72, -2, 84}, {183, -8, 69, 9, 2, 72, -2, 84}};
				case "garden" -> new double[][] {{0, 40, 24, 74, 0, 12, 10, 64}, {40, 14, 6, 60, 0, 12, 30, 72}, {41, 0, 5, 39, 0, 8, 25, 84}, {71, -8, 9, 38, 4, 8, 26, 84}, {72, 0, 7, 17, 0, 12, -20, 84}, {122, 10, 15, 14, 0, 12, -20, 84}, {123, 0, 7, -34, 0, 14, 10, 84}, {183, 9, 8, -28, -3, 12, 6, 84}};
				case "pagoda" -> new double[][] {{0, 66, 52, 92, 0, 26, 0, 64}, {40, 10, 12, 58, 0, 20, 20, 78}, {41, 0, 5, 29, 0, 8, -10, 80}, {81, 0, 6, 8, 0, 12, -30, 80}, {82, 17, 13, 27, 0, 8, -6, 80}, {112, 12, 13, 24, -4, 14, -10, 80}, {113, 7, 5, -24, 0, 8, -40, 80}, {133, -7, 5, -24, 0, 8, -40, 80}, {134, 8, 33, 7, -2, 34, -12, 84}, {184, -8, 33, 7, 3, 34, -12, 84}};
				case "bed" -> new double[][] {{0, 68, 46, 82, 0, 10, 4, 64}, {40, 16, 10, 62, 0, 9, 30, 72}, {41, 6, 5, 25, 0, 6, -8, 80}, {81, 8, 13, 22, 0, 5, -10, 80}, {82, -14, 12, 22, 0, 4, -4, 80}, {112, -14, 12, -10, 0, 6, -28, 80}, {113, 24, 4, 24, 24, 4, 2, 80}, {133, 24, 4, 16, 26, 3, 0, 80}, {134, 10, -16, 13, 0, -18, -4, 84}, {184, -10, -16, 11, 2, -18, -8, 84}};
				case "pit" -> new double[][] {{0, 34, 46, 62, 0, -6, -10, 70}, {50, 8, 14, 60, 0, -4, -10, 70}, {51, 0, 4, 36, 0, -6, -20, 78}, {81, 24, -3, 24, -4, -10, -16, 78}, {82, 12, -20, 12, 0, -10, -18, 78}, {112, 0, -20, 6, 0, -14, -20, 80}, {113, 12, -8, -20, -8, -9, -20, 80}, {133, 4, -8, -20, -14, -9, -20, 80}, {134, 8, -19, -25, -2, -18, -42, 82}, {184, -8, -19, -25, 2, -18, -42, 82}};
				default -> new double[][] {{0, 62, 34, 66, 0, 14, 0, 64}, {90, 20, 30, 78, 0, 14, -10, 64}, {150, 0, 7, 58, 0, 14, 0, 72}, {210, 0, 7, 12, 0, 13, -45, 74}, {260, 0, 6, -26, 0, 9, -60, 72}, {310, 0, 5, -50, 0, 6, -66, 78}};
			};
			java.util.function.Function<double[], double[]> turn = v -> { double x = v[0], z = v[2]; for (int k = 0; k < o[3]; k++) { double q = x; x = -z; z = q; } return new double[] {o[0] + .5 + x, o[1] + v[1], o[2] + .5 + z}; };
			dev.center.arachnophobia.Net.Key[] keys = new dev.center.arachnophobia.Net.Key[path.length];
			for (int k = 0; k < path.length; k++) { double[] a = turn.apply(new double[] {path[k][1], path[k][2], path[k][3]}), b = turn.apply(new double[] {path[k][4], path[k][5], path[k][6]}); keys[k] = eye((int) path[k][0], a[0], a[1], a[2], b[0], b[1], b[2], (float) path[k][7]); }
			System.out.println("[Vast] stands at " + java.util.Arrays.toString(o));
			if (shape.equals("whalers") && !survey) { server.runCommand("gamerule doMobSpawning true"); server.runCommand("gamemode creative @a"); server.runCommand("difficulty normal"); server.runCommand("tp @a " + (o[0] + 90) + " 90 " + o[2]); context.waitTicks(1600); System.out.println("[Vast] the sea fills: " + server.computeOnServer(s -> { java.util.TreeMap<String, Integer> n = new java.util.TreeMap<>(); s.getOverworld().iterateEntities().forEach(e -> { if (!(e instanceof net.minecraft.entity.ItemEntity)) n.merge(net.minecraft.registry.Registries.ENTITY_TYPE.getId(e.getType()).getPath(), 1, Integer::sum); }); return n.toString(); })); server.runCommand("gamerule doMobSpawning false"); server.runCommand("gamemode spectator @a"); }
			int[] land = {o[0], o[1] + (shape.equals("well") ? 50 : 25), o[2]};
			server.runCommand("execute in " + dim + " run tp @a " + land[0] + " " + land[1] + " " + land[2]); context.waitTicks(160); settle(context, game); context.waitTicks(40);
			if (shape.equals("cathedral") || shape.equals("well") || shape.equals("seacity") || shape.equals("grotto")) server.runCommand("effect give @a night_vision 9000 0 true");
			server.runOnServer(s -> { for (Entity e : Lists.newArrayList(s.getWorld(key).iterateEntities())) if (e instanceof net.minecraft.entity.mob.MobEntity m) m.setAiDisabled(false); });
			System.out.println("[Vast] camera"); server.runOnServer(s -> { java.util.TreeMap<String, Integer> who = new java.util.TreeMap<>(); for (Entity e : s.getWorld(key).iterateEntities()) if (e instanceof net.minecraft.entity.mob.MobEntity && Math.abs(e.getX() - o[0]) < 50 && Math.abs(e.getZ() - o[2]) < 50) who.merge(e.getType().getUntranslatedName(), 1, Integer::sum); System.out.println("[Vast] " + shape + " lives: " + who); });
			if (SCENES.contains("still")) { // how it sits in the land, when everything is really there to be seen
				server.runOnServer(s -> { ServerWorld w = s.getWorld(key); for (Object[] c : own[0]) { double[] p = turn.apply(new double[] {(int) c[0], (int) c[1], (int) c[2]}); BlockPos b = BlockPos.ofFloored(p[0], p[1], p[2]); StringBuilder n = new StringBuilder(); for (net.minecraft.util.math.Direction d : net.minecraft.util.math.Direction.values()) n.append(net.minecraft.registry.Registries.BLOCK.getId(w.getBlockState(b.offset(d)).getBlock()).getPath()).append(' '); System.out.println("[Vast] box " + c[3] + " plan " + c[0] + " " + c[1] + " " + c[2] + " local " + (b.getX() & 15) + " " + b.getY() + " " + (b.getZ() & 15) + " is " + net.minecraft.registry.Registries.BLOCK.getId(w.getBlockState(b).getBlock()).getPath() + " among " + n); } });
				System.out.println("[Vast] " + shape + " at first " + server.computeOnServer(s -> { ServerWorld w = s.getWorld(key); int ok = 0, n = 0; for (Object[] c : own[0]) { double[] p = turn.apply(new double[] {(int) c[0], (int) c[1], (int) c[2]}); n++; if (w.getBlockEntity(BlockPos.ofFloored(p[0], p[1], p[2])) != null) ok++; else System.out.println("[Vast] no chest " + c[3] + " at " + BlockPos.ofFloored(p[0], p[1], p[2]) + ": " + w.getBlockState(BlockPos.ofFloored(p[0], p[1], p[2]))); } return ok + "/" + n; }));
				double[][] at_ = {{92, 58, 92, 0, 4, 0}, {-96, 42, -84, 0, 4, 0}, {6, 7, 112, 0, 10, 0}, {100, 16, 10, 0, 6, 0}, {-60, 12, 74, -10, 3, 20}}; server.runCommand("weather clear 999999"); server.runCommand("time set 3500"); context.runOnClient(c -> { c.options.hudHidden = true; c.options.getViewDistance().setValue(13); });
				for (int k = 0; k < at_.length; k++) { double[] a = turn.apply(new double[] {at_[k][0], at_[k][1], at_[k][2]}), b = turn.apply(new double[] {at_[k][3], at_[k][4], at_[k][5]}); double up = a[1]; if (k > 1) { int g = server.computeOnServer(s -> { ServerWorld w = s.getWorld(key); w.getChunk((int) a[0] >> 4, (int) a[2] >> 4); return w.getTopY(net.minecraft.world.Heightmap.Type.WORLD_SURFACE, (int) a[0], (int) a[2]); }); up = Math.max(up, g + 3); } server.runCommand(String.format(Locale.ROOT, "tp @a %.2f %.2f %.2f facing %.2f %.2f %.2f", a[0], up - 1.62, a[2], b[0], b[1], b[2])); context.waitTicks(200); for (int q = 0; q < 60 && !context.computeOnClient(c -> c.worldRenderer.isTerrainRenderComplete()); q++) context.waitTicks(10); context.takeScreenshot("land_" + shape + "_" + k); }
				System.out.println("[Vast] " + shape + " later " + server.computeOnServer(s -> { ServerWorld w = s.getWorld(key); int ok = 0, n = 0; for (Object[] c : own[0]) { double[] p = turn.apply(new double[] {(int) c[0], (int) c[1], (int) c[2]}); n++; if (w.getBlockEntity(BlockPos.ofFloored(p[0], p[1], p[2])) != null) ok++; else System.out.println("[Vast] no chest " + c[3] + " at " + BlockPos.ofFloored(p[0], p[1], p[2]) + ": " + w.getBlockState(BlockPos.ofFloored(p[0], p[1], p[2]))); } return ok + "/" + n; }));
				continue; }
			if (SCENES.contains("vastmenu")) { // stands for the picture behind the title
				double[][] at_ = {{0, 3.4, 30, 0, 7, 0}, {3, 8, 20, -3, 7, -20}, {-9, 7, 13, 12, 7, -14}, {34, 24, 44, 0, 8, 0}, {-15, 4, -3, 14, 7, 6}}; server.runCommand("weather clear 999999"); server.runCommand("gamerule doDaylightCycle false"); context.runOnClient(c -> c.options.hudHidden = true);
				for (int time : new int[] {12350, 13150}) for (int k = 0; k < at_.length; k++) { double[] a = turn.apply(new double[] {at_[k][0], at_[k][1], at_[k][2]}), b = turn.apply(new double[] {at_[k][3], at_[k][4], at_[k][5]}); server.runCommand("time set " + time); server.runCommand(String.format(Locale.ROOT, "tp @a %.2f %.2f %.2f facing %.2f %.2f %.2f", a[0], a[1] - 1.62, a[2], b[0], b[1], b[2])); context.waitTicks(60); settle(context, game); String n = "m" + time + "_" + k; context.takeScreenshot(n);
					java.io.File dir = new java.io.File("pano_" + n); new java.io.File(dir, "screenshots").mkdirs(); context.runOnClient(c -> c.takePanorama(dir, 1536, 1536)); context.waitTicks(80); for (int f = 0; f < 6; f++) try { java.nio.file.Files.copy(new java.io.File(dir, "screenshots/panorama_" + f + ".png").toPath(), java.nio.file.Path.of("screenshots", n + "_face" + f + ".png"), java.nio.file.StandardCopyOption.REPLACE_EXISTING); } catch (java.io.IOException e) { System.out.println("[Vast] no face " + f + ": " + e); } }
				continue; }
			for (int from = 0; from < keys.length; ) { // two keys a tick apart are a cut
				int to = from; while (to + 1 < keys.length && path[to + 1][0] - path[to][0] > 1) to++;
				dev.center.arachnophobia.Net.Key[] part = new dev.center.arachnophobia.Net.Key[to - from + 1]; double t0_ = path[from][0];
				for (int k = from; k <= to; k++) { double[] a = turn.apply(new double[] {path[k][1], path[k][2], path[k][3]}), b = turn.apply(new double[] {path[k][4], path[k][5], path[k][6]}); part[k - from] = eye((int) (path[k][0] - t0_), a[0], a[1], a[2], b[0], b[1], b[2], (float) path[k][7]); }
				double[] stand = turn.apply(new double[] {path[from][1], path[from][2], path[from][3]}); server.runCommand(String.format(Locale.ROOT, "execute in %s run tp @a %.1f %.1f %.1f", dim, stand[0], stand[1], stand[2])); context.waitTicks(20); settle(context, game);
				if (survey) { if (part.length > 1) { camera(context, -1, part[0], part[part.length - 1]); context.waitTicks(3); context.takeScreenshot("s" + String.format("%02d", i) + "_" + shape + "_" + from); if (from > 0) { context.waitTicks(Math.max(4, (int) (path[to][0] - t0_) / 2)); context.takeScreenshot("s" + String.format("%02d", i) + "_" + shape + "_" + from + "b"); } context.runOnClient(c -> { Cinema.stop(); Cinema.tour = false; }); } from = to + 1; continue; }
				if (part.length > 1) { camera(context, -1, part); int len = (int) (path[to][0] - t0_); for (int q = 0; q < len; q++) { context.waitTick(); frames(context, "v" + i + "_" + shape, 3); } context.runOnClient(c -> { Cinema.stop(); Cinema.tour = false; }); }
				from = to + 1;
			}
			context.runOnClient(c -> { Cinema.stop(); Cinema.tour = false; });
			server.runCommand("effect clear @a night_vision");
			String report = server.computeOnServer(s -> { ServerWorld w = s.getWorld(key); int ok = 0, n = 0; for (Object[] c : own[0]) { double[] p = turn.apply(new double[] {(int) c[0], (int) c[1], (int) c[2]}); n++; if (w.getBlockEntity(BlockPos.ofFloored(p[0], p[1], p[2])) != null) ok++; else System.out.println("[Vast] no chest " + c[3] + " at " + BlockPos.ofFloored(p[0], p[1], p[2]) + ": " + w.getBlockState(BlockPos.ofFloored(p[0], p[1], p[2]))); } return ok + "/" + n; });
			System.out.println("[Vast] " + name + " chests " + report);
			if (i == 39 && !survey) { // the captain falls, the place changes hands; then word is carried to a town that is really there
				server.runCommand("gamemode survival @a"); server.runCommand("effect give @a resistance 9999 4 true"); server.runCommand(String.format(Locale.ROOT, "tp @a %d %d %d", o[0], o[1] + 1, o[2])); context.waitTicks(20); String won = server.computeOnServer(s -> { ServerWorld w = s.getOverworld(); var p = s.getPlayerManager().getPlayerList().getFirst(); net.minecraft.entity.mob.MobEntity cap = null; for (Entity e : w.iterateEntities()) if (e instanceof dev.center.arachnophobia.Critter k && k.species.id().endsWith("_captain") && Math.hypot(e.getX() - o[0], e.getZ() - o[2]) < 40) cap = k; if (cap == null) return "no captain"; cap.damage(w, w.getDamageSources().playerAttack(p), 1e6f); return "count " + dev.center.arachnophobia.War.count(w); });
				context.waitTicks(40); String after = server.computeOnServer(s -> { int ours = 0, theirs = 0, table = 0; for (Entity e : s.getOverworld().iterateEntities()) if (Math.hypot(e.getX() - o[0], e.getZ() - o[2]) < 44) { if (e.getCommandTags().contains("a_garrison")) ours++; else if (e instanceof dev.center.arachnophobia.Critter k && k.isAlive() && k.species.banner()) theirs++; } for (BlockPos b : BlockPos.iterate(new BlockPos(o[0] - 28, o[1] - 6, o[2] - 28), new BlockPos(o[0] + 28, o[1] + 28, o[2] + 28))) if (s.getOverworld().getBlockState(b).isOf(dev.center.arachnophobia.Props.ALL.get("war_table"))) table++; return ours + " ours, " + theirs + " theirs, tables " + table; }); say(won.equals("count 1") && after.matches("[4-9] ours, 0 theirs, tables 1"), "a real outpost changes hands: " + won + ", " + after);
				long t1 = System.currentTimeMillis(); BlockPos to = server.computeOnServer(s -> { var p = s.getPlayerManager().getPlayerList().getFirst(); return dev.center.arachnophobia.Tasks.take(p, p.getBlockPos(), "d:word:1") ? dev.center.arachnophobia.Tasks.goal(p) : null; }); System.out.println("[Vast] word to " + to + " found in " + (System.currentTimeMillis() - t1) + " ms"); if (to != null) { server.runCommand("tp @a " + to.getX() + " 140 " + to.getZ()); context.waitTicks(100); server.runCommand("effect give @a slow_falling 60 0 true"); int y = server.computeOnServer(s -> s.getOverworld().getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING, to.getX() + 12, to.getZ() + 12)); server.runCommand("tp @a " + (to.getX() + 12) + " " + (y + 1) + " " + (to.getZ() + 12)); context.waitTicks(160); } say(to != null && server.computeOnServer(s -> dev.center.arachnophobia.Tasks.task(s.getPlayerManager().getPlayerList().getFirst()).isEmpty()), "and word reaches a town that is there: " + to); server.runCommand("gamemode spectator @a"); continue;
			}
			if (survey) continue;
			if (shape.equals("garden")) { // the queen of the sky needs no altar
				java.util.function.Function<net.minecraft.server.MinecraftServer, net.minecraft.entity.mob.MobEntity> queen = s -> { for (Entity e : s.getWorld(key).iterateEntities()) if (e.getType() == Arachnophobia.CRITTERS.get(dev.center.arachnophobia.Critter.Species.SKYQUEEN) && e.isAlive()) return (net.minecraft.entity.mob.MobEntity) e; return null; };
				BlockPos q0 = server.computeOnServer(s -> { var b = queen.apply(s); return b == null ? null : b.getBlockPos(); }); say(q0 != null, "sky queen at home " + q0); if (q0 == null) continue; double hall[] = turn.apply(new double[] {0, 2, 6});
				server.runCommand("difficulty hard"); server.runCommand("gamemode survival @a"); server.runCommand("effect give @a minecraft:resistance 900 4 true"); server.runCommand("effect give @a minecraft:regeneration 900 9 true"); server.runCommand(String.format(Locale.ROOT, "execute in %s run tp @a %.1f %.1f %.1f", dim, hall[0], hall[1], hall[2])); context.waitTicks(20); int[] met = {0, 0};
				camera(context, -1, eye(0, hall[0] + 9, hall[1] + 5, hall[2] + 9, hall[0], hall[1] + 4, hall[2], 84), eye(300, hall[0] - 9, hall[1] + 5, hall[2] + 9, hall[0], hall[1] + 4, hall[2], 84)); for (int k = 0; k < 300; k++) { context.waitTick(); frames(context, "b" + i + "_garden", 3); if (k % 10 == 0) server.runOnServer(s -> { var b = queen.apply(s); var p = s.getPlayerManager().getPlayerList().get(0); if (b != null && b.getTarget() == p) met[0]++; if (p.getAttacker() == b && b != null) met[1]++; }); } context.runOnClient(c -> { Cinema.stop(); Cinema.tour = false; });
				say(met[0] > 5, "sky queen hunts " + met[0] + ", hits " + met[1]); server.runOnServer(s -> { var b = queen.apply(s); var p = s.getPlayerManager().getPlayerList().get(0); for (int k = 0; k < 200 && b != null && b.isAlive(); k++) { b.timeUntilRegen = 0; b.damage(s.getWorld(key), s.getWorld(key).getDamageSources().playerAttack(p), 200); } }); context.waitTicks(60); say(server.computeOnServer(s -> queen.apply(s) == null && dev.center.arachnophobia.Tasks.crowns(s.getPlayerManager().getPlayerList().get(0)) == 16), "sky queen falls and leaves her crown"); server.runCommand("gamemode spectator @a"); server.runCommand("effect clear @a"); continue;
			}
			if (java.util.Set.of("nautilus", "chrysalis", "clockwork", "organ").contains(shape)) { // the lord of the hall stands there from the start
				var kind = Arachnophobia.CRITTERS.get(switch (shape) { case "nautilus" -> dev.center.arachnophobia.Critter.Species.VOIDHERALD; case "chrysalis" -> dev.center.arachnophobia.Critter.Species.MOTHQUEEN; case "clockwork" -> dev.center.arachnophobia.Critter.Species.CLOCKMAKER; default -> dev.center.arachnophobia.Critter.Species.ORGANIST; });
				java.util.function.Function<net.minecraft.server.MinecraftServer, net.minecraft.entity.mob.MobEntity> lord = s -> { for (Entity e : s.getWorld(key).iterateEntities()) if (e.getType() == kind && e.isAlive()) return (net.minecraft.entity.mob.MobEntity) e; return null; };
				BlockPos q0 = server.computeOnServer(s -> { var b = lord.apply(s); return b == null ? null : b.getBlockPos(); }); say(q0 != null, shape + " lord at home " + q0); if (q0 == null) continue; double[] mid = turn.apply(new double[] {0, 0, 0}); double ux = mid[0] - q0.getX(), uz = mid[2] - q0.getZ(), ul = Math.max(1, Math.hypot(ux, uz)); if (ul < 4) { ux = 0; uz = 1; ul = 1; } double px = q0.getX() + .5 + ux / ul * 4, pz = q0.getZ() + .5 + uz / ul * 4, hx = q0.getX(), hy = q0.getY(), hz = q0.getZ();
				server.runOnServer(s -> { for (Entity e : Lists.newArrayList(s.getWorld(key).iterateEntities())) if (e instanceof net.minecraft.entity.mob.MobEntity && e.getType() != kind) e.discard(); }); server.runCommand("difficulty hard"); server.runCommand("gamemode survival @a"); server.runCommand("effect give @a minecraft:resistance 900 4 true"); server.runCommand("effect give @a minecraft:regeneration 900 9 true"); server.runCommand(String.format(Locale.ROOT, "execute in %s run tp @a %.1f %.1f %.1f", dim, px, hy + .1, pz)); context.waitTicks(20); int[] met = {0, 0, 0, 0, 0}; System.out.println("[Alive] " + shape + " " + server.computeOnServer(s -> { var b = lord.apply(s); var p = s.getPlayerManager().getPlayerList().get(0); return "player " + p.getBlockPos() + " in wall " + p.isInsideWall() + " sees " + (b != null && b.canSee(p)); }));
				camera(context, -1, eye(0, hx + 8, hy + 5, hz + 8, hx, hy + 2, hz, 84), eye(400, hx - 8, hy + 5, hz + 8, hx, hy + 2, hz, 84)); for (int k = 0; k < 400; k++) { context.waitTick(); frames(context, "b" + i + "_" + shape, 3); if (k % 5 == 0) server.runOnServer(s -> { var b = lord.apply(s); var p = s.getPlayerManager().getPlayerList().get(0); if (b == null) return; met[2]++; if (b.getTarget() == p) met[0]++; if (p.hurtTime > 0) met[1]++; met[3] = Math.max(met[3], (int) Math.sqrt(b.squaredDistanceTo(hx, hy, hz))); if (b.isInsideWall()) met[4]++; }); } context.runOnClient(c -> { Cinema.stop(); Cinema.tour = false; });
				say(met[0] > 10 && met[1] > 0, shape + " lord hunts " + met[0] + "/" + met[2] + ", player hurt " + met[1] + ", farthest " + met[3] + ", in walls " + met[4]); server.runOnServer(s -> { var b = lord.apply(s); var p = s.getPlayerManager().getPlayerList().get(0); for (int k = 0; k < 300 && b != null && b.isAlive(); k++) { b.timeUntilRegen = 0; b.damage(s.getWorld(key), s.getWorld(key).getDamageSources().playerAttack(p), 100); } }); context.waitTicks(80);
				say(server.computeOnServer(s -> lord.apply(s) == null), shape + " lord falls " + server.computeOnServer(s -> { var m = new java.util.TreeMap<String, Integer>(); for (Entity e : s.getWorld(key).iterateEntities()) if (e instanceof net.minecraft.entity.ItemEntity t) m.merge(net.minecraft.registry.Registries.ITEM.getId(t.getStack().getItem()).getPath(), t.getStack().getCount(), Integer::sum); for (var t : s.getPlayerManager().getPlayerList().get(0).getInventory().main) if (!t.isEmpty()) m.merge("*" + net.minecraft.registry.Registries.ITEM.getId(t.getItem()).getPath(), t.getCount(), Integer::sum); return m.toString(); })); server.runCommand("gamemode spectator @a"); server.runCommand("effect clear @a"); continue;
			}
			if (shape.equals("seacity") || shape.equals("grotto")) { // the dark below, and what goes by in it
				server.runCommand("effect clear @a"); server.runCommand("gamemode survival @a"); server.runCommand("effect give @a resistance 900 4 true"); server.runCommand("effect give @a water_breathing 900 0 true"); double[] eye = turn.apply(new double[] {0, 5, 20}); server.runCommand(String.format(Locale.ROOT, "tp @a %.1f %.1f %.1f", eye[0], eye[1], eye[2])); context.waitTicks(30); context.takeScreenshot("floor_dark_" + shape);
				int went = 0; for (int k = 0; k < 3; k++) if (server.computeOnServer(s -> dev.center.arachnophobia.Fear.shade(s.getPlayerManager().getPlayerList().get(0), s.getOverworld(), s.getOverworld().random))) { went++; for (int q = 0; q < 6; q++) { context.waitTicks(9); if (k == 0) context.takeScreenshot("floor_shade_" + shape + q); } server.runCommand("kill @e[type=arachnophobia_nightmare:abyssal]"); context.waitTicks(25); } say(went > 0, shape + ": something went by " + went + " times"); server.runCommand("gamemode spectator @a");
			}
			altar(context, server, game, key, dim, o, i + "_" + shape);
		}
	}

	/** Touches the altar of a hall the way a player does and watches what comes. */
	private static void altar(ClientGameTestContext context, TestServerContext server, TestSingleplayerContext game, RegistryKey<World> key, String dim, int[] o, String tag) {
		BlockPos a = server.computeOnServer(s -> { ServerWorld w = s.getWorld(key); for (BlockPos q : BlockPos.iterate(o[0] - 48, Math.max(w.getBottomY(), o[1] - 34), o[2] - 48, o[0] + 48, o[1] + 60, o[2] + 48)) if (w.getBlockState(q).getBlock() instanceof dev.center.arachnophobia.SpiderBlocks.Altar) return q.toImmutable(); return null; });
		if (a == null) { System.out.println("[Vast] " + tag + " has no altar"); return; }
		server.runCommand("difficulty hard"); server.runCommand("gamemode survival @a"); server.runCommand("effect give @a minecraft:resistance 900 4 true"); server.runCommand("effect give @a minecraft:regeneration 900 9 true"); server.runCommand(String.format(Locale.ROOT, "execute in %s run tp @a %d.5 %d %d.5", dim, a.getX(), a.getY() + 1, a.getZ())); context.waitTicks(20);
		java.util.function.Function<net.minecraft.server.MinecraftServer, net.minecraft.entity.mob.MobEntity> boss = s -> { ServerWorld w = s.getWorld(key); var type = dev.center.arachnophobia.SpiderBlocks.Altar.who(w.getBlockState(a).get(dev.center.arachnophobia.SpiderBlocks.Altar.BOSS)); for (Entity e : w.iterateEntities()) if (e.getType() == type && e.isAlive()) return (net.minecraft.entity.mob.MobEntity) e; return null; };
		server.runOnServer(s -> { ServerWorld w = s.getWorld(key); var p = s.getPlayerManager().getPlayerList().get(0); p.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, new ItemStack(net.minecraft.item.Items.STICK)); for (Entity e : Lists.newArrayList(w.iterateEntities())) if (e instanceof net.minecraft.entity.mob.MobEntity) e.discard(); w.getBlockState(a).onUseWithItem(p.getMainHandStack(), w, p, net.minecraft.util.Hand.MAIN_HAND, new net.minecraft.util.hit.BlockHitResult(a.toCenterPos(), net.minecraft.util.math.Direction.UP, a, false)); });
		context.waitTicks(3); String born = server.computeOnServer(s -> { var b = boss.apply(s); return b == null ? null : b.getType().getUntranslatedName() + " " + b.getBlockPos() + " room " + s.getWorld(key).isSpaceEmpty(b); }); say(born != null, tag + " altar wakes " + born); if (born == null) { server.runCommand("gamemode spectator @a"); return; }
		double[] far = {0}; int[] stuck = {0};
		for (int part = 0; part < 3; part++) { double ang = part * 2.1 + .5; server.runCommand(String.format(Locale.ROOT, "execute in %s run tp @a %.1f %d %.1f", dim, a.getX() + .5 + Math.cos(ang) * 6, a.getY() + 1, a.getZ() + .5 + Math.sin(ang) * 6)); context.waitTicks(10);
			BlockPos bp = server.computeOnServer(s -> { var b = boss.apply(s); return b == null ? a : b.getBlockPos(); }); double cx = a.getX() + .5 + Math.cos(ang + .9) * 10, cz = a.getZ() + .5 + Math.sin(ang + .9) * 10; camera(context, -1, eye(0, cx, a.getY() + 5, cz, bp.getX(), bp.getY() + 2, bp.getZ(), 80), eye(70, cx, a.getY() + 5, cz, a.getX(), a.getY() + 2, a.getZ(), 80));
			for (int q = 0; q < 70; q++) { context.waitTick(); if (q % 10 == 0) server.runOnServer(s -> { var b = boss.apply(s); if (b == null) return; far[0] = Math.max(far[0], b.getPos().distanceTo(a.toCenterPos())); var pp = s.getPlayerManager().getPlayerList().get(0); System.out.println("[Vast] duel: target " + b.getTarget() + " can " + b.canTarget(pp) + " sees " + b.canSee(pp) + " mode " + pp.interactionManager.getGameMode() + " " + b.getWorld().getDifficulty() + " d " + (int) b.distanceTo(pp) + " hp " + b.getHealth() + " player " + pp.getHealth() + (b instanceof dev.center.arachnophobia.Critter cc ? " tame " + cc.isTame() + " sleep " + cc.asleep() + " age " + b.age : "")); if (b.isInsideWall()) stuck[0]++; }); frames(context, "b" + tag + part, 3); } context.runOnClient(c -> { Cinema.stop(); Cinema.tour = false; }); }
		String end = server.computeOnServer(s -> { var b = boss.apply(s); var p = s.getPlayerManager().getPlayerList().get(0); return b == null ? "gone" : "target " + (b.getTarget() != null) + " hits taken " + p.age + "/" + p.getLastAttackedTime() + " by " + (p.getAttacker() == null ? null : p.getAttacker().getType().getUntranslatedName()); }); say(!end.equals("gone") && far[0] < 45 && stuck[0] < 6, tag + " fights: " + end + ", farthest " + (int) far[0] + ", in walls " + stuck[0]);
		server.runOnServer(s -> { var b = boss.apply(s); if (b == null) return; var p = s.getPlayerManager().getPlayerList().get(0); for (int k = 0; k < 200 && b.isAlive(); k++) { b.timeUntilRegen = 0; b.damage(s.getWorld(key), s.getWorld(key).getDamageSources().playerAttack(p), 200); } }); context.waitTicks(80); say(server.computeOnServer(s -> boss.apply(s) == null), tag + " falls; drops " + server.computeOnServer(s -> { java.util.TreeMap<String, Integer> m = new java.util.TreeMap<>(); for (Entity e : s.getWorld(key).iterateEntities()) if (e instanceof net.minecraft.entity.ItemEntity d) m.merge(net.minecraft.registry.Registries.ITEM.getId(d.getStack().getItem()).getPath(), d.getStack().getCount(), Integer::sum); return m.toString(); }));
		server.runCommand("gamemode spectator @a"); server.runCommand("effect clear @a");
	}

	private static void say(boolean ok, String what) { System.out.println("[Alive] " + (ok ? "PASS " : "FAIL ") + what); }
	/** Events, warrens, mutations, trade, the last boss. */
	private static void alive(ClientGameTestContext context, TestServerContext server, TestSingleplayerContext game) {
		context.runOnClient(c -> { c.options.hudHidden = true; c.options.getViewDistance().setValue(8); }); server.runCommand("gamerule sendCommandFeedback false"); server.runCommand("difficulty hard");
		if (mine("alive", 0, 5)) {
			server.runCommand("gamemode survival @a"); server.runCommand("gamerule doDaylightCycle false"); server.runCommand("effect give @a minecraft:resistance 900 4 true"); context.waitTicks(40); server.runCommand("gamerule commandModificationBlockLimit 300000"); server.runCommand("execute at @p run fill ~-40 170 ~-40 ~40 170 ~40 minecraft:grass_block"); server.runCommand("execute at @p run tp @p ~ 171 ~"); context.waitTicks(30);
			for (String o : new String[] {"blood_moon", "moth_eclipse"}) {
				server.runCommand("time set " + (o.equals("moth_eclipse") ? 5000 : 14500)); server.runCommand("arachnophobia omen " + o); context.waitTicks(220); settle(context, game);
				int n = server.computeOnServer(s -> { int q = 0; for (Entity e : s.getOverworld().iterateEntities()) if (e.getCommandTags().contains("omen")) q++; return q; }); say(n > 0, o + " brought " + n);
				BlockPos p = server.computeOnServer(s -> s.getPlayerManager().getPlayerList().get(0).getBlockPos()); camera(context, -1, eye(0, p.getX() + 9, p.getY() + 5, p.getZ() + 9, p.getX(), p.getY() + 3, p.getZ(), 76), eye(60, p.getX() + 4, p.getY() + 4, p.getZ() + 12, p.getX(), p.getY() + 3, p.getZ(), 76)); film(context, "o_" + o, 60); context.runOnClient(c -> { Cinema.stop(); Cinema.tour = false; }); server.runCommand("kill @e[tag=omen]");
			}
			server.runCommand("arachnophobia omen none");
		}
		if (mine("alive", 1, 5)) {
			server.runOnServer(s -> { // mutations, tally, trade: the way the game calls them
				var p = s.getPlayerManager().getPlayerList().get(0); p.changeGameMode(net.minecraft.world.GameMode.SURVIVAL); ServerWorld w = p.getServerWorld(); double speed = p.getAttributeValue(net.minecraft.entity.attribute.EntityAttributes.MOVEMENT_SPEED), jump = p.getAttributeValue(net.minecraft.entity.attribute.EntityAttributes.JUMP_STRENGTH);
				java.util.function.Consumer<String> eat = n -> { p.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, new ItemStack(net.minecraft.registry.Registries.ITEM.get(Arachnophobia.id(n)))); p.getMainHandStack().use(w, p, net.minecraft.util.Hand.MAIN_HAND); };
				eat.accept("mutagen_spider"); eat.accept("mutagen_spider"); say(dev.center.arachnophobia.Gift.step(p, dev.center.arachnophobia.Gift.SPIDER) == 2 && p.getAttributeValue(net.minecraft.entity.attribute.EntityAttributes.MOVEMENT_SPEED) > speed, "spider, second step");
				eat.accept("mutagen_moth"); say(dev.center.arachnophobia.Gift.step(p, dev.center.arachnophobia.Gift.MOTH) == 0, "a second way is refused"); eat.accept("cleansing_tea"); say(dev.center.arachnophobia.Gift.step(p, dev.center.arachnophobia.Gift.SPIDER) == 0, "the tea washes it out");
				eat.accept("mutagen_moth"); say(p.getAttributeValue(net.minecraft.entity.attribute.EntityAttributes.JUMP_STRENGTH) > jump, "moth jumps higher"); p.clearStatusEffects(); eat.accept("cleansing_tea");
				Entity ant = Arachnophobia.type(dev.center.arachnophobia.Kind.ANT).create(w, net.minecraft.entity.SpawnReason.COMMAND); ant.refreshPositionAndAngles(p.getX() + 1, p.getY(), p.getZ(), 0, 0); w.spawnEntity(ant); for (int i = 0; i < 20 && ant.isAlive(); i++) { ant.timeUntilRegen = 0; ant.damage(w, w.getDamageSources().playerAttack(p), 40); } say(dev.center.arachnophobia.Gift.tally(p).getOrDefault("ant", 0) == 1, "the tally counts " + dev.center.arachnophobia.Gift.tally(p));
				for (var sp : dev.center.arachnophobia.Critter.Species.values()) if (sp.folk()) { var f = (dev.center.arachnophobia.Folk) Arachnophobia.CRITTERS.get(sp).create(w, net.minecraft.entity.SpawnReason.COMMAND); f.refreshPositionAndAngles(p.getX() + 1, p.getY(), p.getZ() + 1, 0, 0); w.spawnEntity(f); var off = f.getOffers(); if (sp != dev.center.arachnophobia.Critter.Species.SILKGUARD) say(off.size() >= 5, sp + " offers " + off.size()); if (sp == dev.center.arachnophobia.Critter.Species.SPINNER) { p.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, ItemStack.EMPTY); f.interact(p, net.minecraft.util.Hand.MAIN_HAND); boolean open = p.currentScreenHandler instanceof net.minecraft.screen.MerchantScreenHandler; say(open, "the shop opens"); if (open) { p.currentScreenHandler.getSlot(0).setStack(new ItemStack(net.minecraft.item.Items.STRING, 36)); ((net.minecraft.screen.MerchantScreenHandler) p.currentScreenHandler).setRecipeIndex(0); p.currentScreenHandler.onContentChanged(p.currentScreenHandler.getSlot(0).inventory); ItemStack out = p.currentScreenHandler.getSlot(2).getStack(); say(out.isOf(net.minecraft.item.Items.EMERALD), "string buys " + out); p.closeHandledScreen(); } int was = dev.center.arachnophobia.Folk.fame(p); f.damage(w, w.getDamageSources().playerAttack(p), 1); say(dev.center.arachnophobia.Folk.fame(p) < was, "a blow costs fame"); } f.discard(); }
				p.changeGameMode(net.minecraft.world.GameMode.SPECTATOR);
			});
			for (int i = 0, at = 3; i < 4; i++) { int from = at; BlockPos h = server.computeOnServer(s -> dev.center.arachnophobia.world.Warren.anyHall(s.getOverworld().getSeed(), from)); if (h == null) break; at = (h.getX() >> 6) + 2; server.runCommand("effect give @a night_vision 900 0 true"); server.runCommand("gamemode spectator @a"); server.runCommand("tp @a " + h.getX() + " " + (h.getY() + 2) + " " + h.getZ()); context.waitTicks(90); settle(context, game);
				String what = server.computeOnServer(s -> { int air = 0; java.util.TreeMap<String, Integer> m = new java.util.TreeMap<>(); for (BlockPos q : BlockPos.iterate(h.add(-12, -8, -12), h.add(12, 10, 12))) { var b = s.getOverworld().getBlockState(q); if (b.isAir()) air++; else if (net.minecraft.registry.Registries.BLOCK.getId(b.getBlock()).getNamespace().equals(Arachnophobia.ID)) m.merge(net.minecraft.registry.Registries.BLOCK.getId(b.getBlock()).getPath(), 1, Integer::sum); } return air + " air, " + m; }); System.out.println("[Alive] hall at " + h + ": " + what);
				camera(context, -1, eye(0, h.getX() - 7, h.getY() + 1, h.getZ() - 4, h.getX() + 6, h.getY() - 1, h.getZ() + 5, 84), eye(50, h.getX() - 3, h.getY() + 1, h.getZ() - 7, h.getX() + 5, h.getY() - 1, h.getZ() + 6, 84)); film(context, "w" + i + "_warren", 50); context.runOnClient(c -> { Cinema.stop(); Cinema.tour = false; }); }
		}
		System.out.println("[Alive] warren costs " + dev.center.arachnophobia.world.Warren.NANOS.get() / 1000 / Math.max(1, dev.center.arachnophobia.world.Warren.CHUNKS.get()) + " us a chunk over " + dev.center.arachnophobia.world.Warren.CHUNKS.get());
		if (mine("alive", 2, 5)) {
			server.runCommand("effect clear @a"); server.runOnServer(s -> { var p = s.getPlayerManager().getPlayerList().get(0); p.changeGameMode(net.minecraft.world.GameMode.SURVIVAL); long t = System.currentTimeMillis(); p.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, new ItemStack(net.minecraft.registry.Registries.ITEM.get(Arachnophobia.id("progenitor_call")))); p.getMainHandStack().use(p.getServerWorld(), p, net.minecraft.util.Hand.MAIN_HAND); System.out.println("[Alive] womb grown in " + (System.currentTimeMillis() - t) + " ms"); });
			server.runCommand("effect give @a minecraft:resistance 900 4 true"); server.runCommand("effect give @a minecraft:regeneration 900 9 true"); context.waitTicks(150); settle(context, game);
			var type = Arachnophobia.CRITTERS.get(dev.center.arachnophobia.Critter.Species.PROGENITOR); java.util.function.Function<net.minecraft.server.MinecraftServer, dev.center.arachnophobia.Critter> boss = s -> { var l = s.getWorld(dev.center.arachnophobia.Womb.WORLD).getEntitiesByType(type, e -> true); return l.isEmpty() ? null : l.get(0); };
			String at = server.computeOnServer(s -> { var p = s.getPlayerManager().getPlayerList().get(0); return p.getServerWorld().getRegistryKey().getValue() + " " + p.getBlockPos() + " boss " + boss.apply(s); }); say(at.contains("womb") && !at.endsWith("null"), "in the womb: " + at);
			camera(context, -1, eye(0, 26, 82, 28, 0, 70, -10, 78), eye(60, 10, 72, 26, 0, 68, -12, 76), eye(110, -14, 70, 14, 0, 67, -10, 78)); film(context, "p_womb", 110); context.runOnClient(c -> { Cinema.stop(); Cinema.tour = false; });
			for (int i = 0; i < 9; i++) { int k = i; server.runOnServer(s -> { var b = boss.apply(s); if (b instanceof dev.center.arachnophobia.Brute q) q.demo(k, s.getPlayerManager().getPlayerList().get(0)); }); camera(context, -1, eye(0, 13, 69, 5, 0, 67, -13, 72), eye(46, 9, 68, 6, 0, 67, -13, 72)); film(context, "p_move" + i, 46); context.runOnClient(c -> { Cinema.stop(); Cinema.tour = false; }); }
			server.runOnServer(s -> { var b = boss.apply(s); if (b != null) b.setHealth(b.getMaxHealth() * .6f); }); context.waitTicks(30); int hearts = server.computeOnServer(s -> { int n = 0; for (int x : new int[] {-20, 20}) for (int z : new int[] {-20, 20}) if (s.getWorld(dev.center.arachnophobia.Womb.WORLD).getBlockState(new BlockPos(x, 66, z)).isOf(dev.center.arachnophobia.Plague.HEART)) n++; return n; }); say(hearts == 4, "hearts grown " + hearts);
			camera(context, -1, eye(0, 30, 74, 2, 10, 67, 14, 76), eye(40, 26, 72, 6, 12, 67, 16, 76)); film(context, "p_hearts", 40); context.runOnClient(c -> { Cinema.stop(); Cinema.tour = false; });
			server.runOnServer(s -> { var w = s.getWorld(dev.center.arachnophobia.Womb.WORLD); for (int x : new int[] {-20, 20}) for (int z : new int[] {-20, 20}) w.breakBlock(new BlockPos(x, 66, z), false); }); context.waitTicks(30); server.runOnServer(s -> { var b = boss.apply(s); if (b != null) { b.setHealth(5); b.timeUntilRegen = 0; b.damage(s.getWorld(dev.center.arachnophobia.Womb.WORLD), s.getWorld(dev.center.arachnophobia.Womb.WORLD).getDamageSources().playerAttack(s.getPlayerManager().getPlayerList().get(0)), 900); } }); context.waitTicks(110); say(server.computeOnServer(s -> boss.apply(s) == null), "slain and does not come back at once");
			server.runOnServer(s -> { var p = s.getPlayerManager().getPlayerList().get(0); for (int i = 0; i < 36; i++) if (p.getInventory().getStack(i).isOf(net.minecraft.registry.Registries.ITEM.get(Arachnophobia.id("progenitor_call")))) { ItemStack c = p.getInventory().getStack(i); p.getItemCooldownManager().set(c, 0); p.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, c); c.use(p.getServerWorld(), p, net.minecraft.util.Hand.MAIN_HAND); break; } say(p.getServerWorld().getRegistryKey() == World.OVERWORLD, "the call leads home"); });
		}
		if (mine("alive", 3, 5)) { // the molt, the caravan, sixteen enchantments
			server.runCommand("gamemode survival @a"); server.runCommand("effect give @a minecraft:resistance 900 4 true"); server.runCommand("gamerule commandModificationBlockLimit 300000"); context.waitTicks(40); server.runCommand("execute at @p run fill ~-40 170 ~-40 ~40 170 ~40 minecraft:grass_block"); server.runCommand("execute at @p run tp @p ~ 171 ~"); context.waitTicks(20);
			for (int i = 0; i < 12; i++) server.runCommand("execute at @p run summon " + Arachnophobia.ID + ":" + (i % 2 == 0 ? "beetle" : "ladybird") + " ~" + (i % 4 * 3 - 5) + " ~1 ~" + (i / 4 * 4 + 4)); server.runCommand("time set 6000"); server.runCommand("arachnophobia omen great_molt"); context.waitTicks(500);
			String m = server.computeOnServer(s -> { int weak = 0, all = 0, drops = 0; for (Entity e : s.getOverworld().iterateEntities()) { if (e instanceof dev.center.arachnophobia.SpiderMob b && e.getY() > 165) { all++; if (b.hasStatusEffect(net.minecraft.entity.effect.StatusEffects.WEAKNESS)) weak++; } if (e instanceof net.minecraft.entity.ItemEntity && e.getY() > 165) drops++; } for (var q : s.getPlayerManager().getPlayerList().get(0).getInventory().main) if (!q.isEmpty()) drops++; return weak + " of " + all + " weak, drops " + drops; }); say(!m.startsWith("0 ") && !m.endsWith(" 0"), "the great molt: " + m); server.runCommand("arachnophobia omen none"); server.runCommand("kill @e[type=!player]");
			BlockPos c = server.computeOnServer(s -> { var p = s.getPlayerManager().getPlayerList().get(0); for (int i = 0; i < 10; i++) { var f = dev.center.arachnophobia.Omens.caravan(p.getServerWorld(), p); if (f != null) return f.getBlockPos(); } return null; }); context.waitTicks(60); String led = server.computeOnServer(s -> { int n = 0, l = 0; for (Entity e : s.getOverworld().iterateEntities()) if (e.getCommandTags().contains("caravan")) { n++; if (e instanceof net.minecraft.entity.mob.MobEntity b && b.isLeashed()) l++; } return n + " in it, led " + l; }); say(c != null && led.equals("3 in it, led 2"), "the caravan: " + led);
			if (c != null) { camera(context, -1, eye(0, c.getX() + 6, c.getY() + 4, c.getZ() + 8, c.getX(), c.getY() + 1, c.getZ() + 1, 66), eye(50, c.getX() - 4, c.getY() + 3, c.getZ() + 9, c.getX(), c.getY() + 1, c.getZ() + 1, 66)); film(context, "q_caravan", 50); context.runOnClient(k -> { Cinema.stop(); Cinema.tour = false; }); }
			server.runCommand("kill @e[type=!player]"); server.runCommand("time set 18000"); context.waitTicks(10); server.runOnServer(s -> enchant(s)); server.runCommand("gamemode spectator @a");
		}
		if (SCENES.contains("alive_9of9")) { living(context, server, game); return; }
		if (mine("alive", 4, 5)) { // the new ones in a row, and the stands
			server.runCommand("gamemode spectator @a"); server.runCommand("gamerule doMobSpawning false"); server.runCommand("gamerule commandModificationBlockLimit 300000"); server.runCommand("time set 5000"); context.waitTicks(20); server.runCommand("execute at @p run fill ~-40 170 ~-40 ~40 170 ~40 minecraft:grass_block"); server.runCommand("execute at @p run tp @p ~ 178 ~"); context.waitTicks(20); BlockPos o = server.computeOnServer(s -> s.getPlayerManager().getPlayerList().get(0).getBlockPos()).withY(171);
			var fresh = java.util.Arrays.stream(dev.center.arachnophobia.Critter.Species.values()).filter(q -> q.ordinal() >= dev.center.arachnophobia.Critter.Species.PHARAOH.ordinal()).toList();
			for (int from = 0; from < fresh.size(); from += 4) { int at = from; server.runOnServer(s -> { for (Entity e : Lists.newArrayList(s.getOverworld().iterateEntities())) if (!(e instanceof net.minecraft.entity.player.PlayerEntity)) e.discard(); }); server.runOnServer(s -> { for (int i = at; i < Math.min(at + 4, fresh.size()); i++) { var c = Arachnophobia.CRITTERS.get(fresh.get(i)).create(s.getOverworld(), net.minecraft.entity.SpawnReason.COMMAND); c.refreshPositionAndAngles(o.getX() + (i - at) * 3 - 4.5, o.getY() + (fresh.get(i).flies ? 1 : 0), o.getZ(), 0, 0); c.setPersistent(); s.getOverworld().spawnEntity(c); System.out.println("[Alive] " + (i - at) + " " + fresh.get(i) + " hp " + c.getMaxHealth()); } }); context.waitTicks(5);
				camera(context, -1, eye(0, o.getX() - 3, o.getY() + 2.6, o.getZ() + 6, o.getX(), o.getY() + .4, o.getZ(), 66), eye(60, o.getX() + 3, o.getY() + 2.2, o.getZ() + 6, o.getX(), o.getY() + .4, o.getZ(), 66)); film(context, "r" + from / 4 + "_new", 60); context.runOnClient(c -> { Cinema.stop(); Cinema.tour = false; }); }
			server.runCommand("gamemode survival @a"); server.runCommand("effect give @a minecraft:regeneration 900 9 true"); server.runCommand("effect give @a minecraft:health_boost 900 40 true");
			for (var sp : fresh) { server.runOnServer(s -> { for (Entity e : Lists.newArrayList(s.getOverworld().iterateEntities())) if (!(e instanceof net.minecraft.entity.player.PlayerEntity)) e.discard(); var p = s.getPlayerManager().getPlayerList().get(0); p.teleport(o.getX() + .5, o.getY(), o.getZ() + .5, false); p.setHealth(p.getMaxHealth()); p.setAttacker(null); var c = Arachnophobia.CRITTERS.get(sp).create(s.getOverworld(), net.minecraft.entity.SpawnReason.COMMAND); c.refreshPositionAndAngles(o.getX() + 4.5, o.getY() + (sp.flies ? 1 : 0), o.getZ() + .5, 90, 0); s.getOverworld().spawnEntity(c); if (sp.mini) c.setTarget(p); });
				boolean[] saw = {false, false}; for (int k = 0; k < 16 && !(saw[0] && saw[1]); k++) { context.waitTicks(10); server.runOnServer(s -> { var p = s.getPlayerManager().getPlayerList().get(0); for (Entity e : s.getOverworld().iterateEntities()) if (e instanceof dev.center.arachnophobia.Critter c && c.species == sp) saw[0] |= c.getTarget() == p; saw[1] |= p.getAttacker() != null || p.getRecentDamageSource() != null; }); }
				say(sp.hostile == saw[0] && (!sp.hostile || saw[1]), sp + (sp.hostile ? " hunts " : " leaves alone ") + saw[0] + ", hits " + saw[1]); }
			server.runCommand("effect clear @a"); server.runCommand("gamemode spectator @a");
			server.runOnServer(s -> { for (Entity e : Lists.newArrayList(s.getOverworld().iterateEntities())) if (!(e instanceof net.minecraft.entity.player.PlayerEntity)) e.discard(); });
			server.runOnServer(s -> { var w = s.getOverworld(); var p = s.getPlayerManager().getPlayerList().get(0); String[] suits = {"mantid", "lunamoth", "formic", "serpentine", "scolo"}, arms = {"mantid_katana", "formic_mace", "moon_musket"}; p.changeGameMode(net.minecraft.world.GameMode.SURVIVAL); int put = 0, want = 0;
				java.util.function.BiConsumer<BlockPos, ItemStack> give = (at, k) -> { p.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, k); w.getBlockState(at).onUseWithItem(k, w, p, net.minecraft.util.Hand.MAIN_HAND, new net.minecraft.util.hit.BlockHitResult(at.toCenterPos(), net.minecraft.util.math.Direction.UP, at, false)); };
				java.util.function.Function<String, ItemStack> it = n -> new ItemStack(net.minecraft.registry.Registries.ITEM.get(Arachnophobia.id(n)));
				for (int i = 0; i < 5; i++) { BlockPos at = o.add(i * 2 - 7, 0, 0); w.setBlockState(at, dev.center.arachnophobia.Stands.MANNEQUIN.getDefaultState().with(dev.center.arachnophobia.Ware.FACING, net.minecraft.util.math.Direction.SOUTH)); for (String part : new String[] {"_helmet", "_chestplate", "_leggings", "_boots"}) { give.accept(at, it.apply(suits[i] + part)); want++; if (p.getMainHandStack().isEmpty()) put++; } }
				for (int i = 0; i < 3; i++) { BlockPos at = o.add(i * 2 + 3, 0, 1); w.setBlockState(at, dev.center.arachnophobia.Stands.RACK.getDefaultState().with(dev.center.arachnophobia.Ware.FACING, net.minecraft.util.math.Direction.SOUTH)); give.accept(at, it.apply(arms[i])); want++; if (p.getMainHandStack().isEmpty()) put++; }
				var L = new dev.center.arachnophobia.Critter.Species[] {dev.center.arachnophobia.Critter.Species.ZEBRA_SPIDER, dev.center.arachnophobia.Critter.Species.VELVET_SPIDER, dev.center.arachnophobia.Critter.Species.MONARCH, dev.center.arachnophobia.Critter.Species.BOMBARDIER, dev.center.arachnophobia.Critter.Species.TAIL_SPIDER};
				for (int i = 0; i < 5; i++) { BlockPos at = o.add(i * 2 - 4, 0, 4); w.setBlockState(at, dev.center.arachnophobia.Stands.DOME.getDefaultState().with(dev.center.arachnophobia.Ware.FACING, net.minecraft.util.math.Direction.SOUTH)); var c = Arachnophobia.CRITTERS.get(L[i]).create(w, net.minecraft.entity.SpawnReason.COMMAND); c.refreshPositionAndAngles(p.getX(), p.getY(), p.getZ(), 0, 0); w.spawnEntity(c); c.setHealth(2); ItemStack pin = it.apply("specimen_pin"); p.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, pin); pin.useOnEntity(p, c, net.minecraft.util.Hand.MAIN_HAND); want++; ItemStack got = p.getMainHandStack(); if (!got.isOf(dev.center.arachnophobia.Stands.SPECIMEN)) for (var q : p.getInventory().main) if (q.isOf(dev.center.arachnophobia.Stands.SPECIMEN)) { got = q.split(1); break; } if (c.isRemoved() && got.isOf(dev.center.arachnophobia.Stands.SPECIMEN)) put++; give.accept(at, got); }
				say(put == want, "stands took " + put + " of " + want); BlockPos m = o.add(-7, 0, 0); p.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, ItemStack.EMPTY); p.setSneaking(true); w.getBlockState(m).onUseWithItem(ItemStack.EMPTY, w, p, net.minecraft.util.Hand.MAIN_HAND, new net.minecraft.util.hit.BlockHitResult(m.toCenterPos(), net.minecraft.util.math.Direction.UP, m, false)); say(!p.getEquippedStack(net.minecraft.entity.EquipmentSlot.CHEST).isEmpty(), "the suit changes places: " + p.getEquippedStack(net.minecraft.entity.EquipmentSlot.CHEST)); w.getBlockState(m).onUseWithItem(ItemStack.EMPTY, w, p, net.minecraft.util.Hand.MAIN_HAND, new net.minecraft.util.hit.BlockHitResult(m.toCenterPos(), net.minecraft.util.math.Direction.UP, m, false)); p.setSneaking(false); p.changeGameMode(net.minecraft.world.GameMode.SPECTATOR); });
			server.runOnServer(s -> { var w = s.getOverworld(); var p = s.getPlayerManager().getPlayerList().get(0); var r = w.getBrewingRecipeRegistry(); int ok = 0; String[][] all = {{"small", "chitin"}, {"large", "royal_chitin"}, {"clear_blood", "venom_gland"}, {"silk_step", "strong_silk"}, {"spider_sense", "fang"}, {"hush", "moth_silk"}};
				for (String[] a : all) { ItemStack one = r.craft(new ItemStack(net.minecraft.registry.Registries.ITEM.get(Arachnophobia.id(a[1]))), net.minecraft.component.type.PotionContentsComponent.createStack(net.minecraft.item.Items.POTION, net.minecraft.potion.Potions.AWKWARD)), two = r.craft(new ItemStack(net.minecraft.item.Items.REDSTONE), one); var c1 = one.get(net.minecraft.component.DataComponentTypes.POTION_CONTENTS); var c2 = two.get(net.minecraft.component.DataComponentTypes.POTION_CONTENTS); if (c1.matches(dev.center.arachnophobia.Brews.POTIONS.get(a[0]))) ok++; if (c2.matches(dev.center.arachnophobia.Brews.POTIONS.get("long_" + a[0]))) ok++; } say(ok == 12, "brewed " + ok + " of 12");
				float h0 = p.getHeight(); p.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(dev.center.arachnophobia.Brews.SMALL.effect(), 100)); p.playerTick(); p.calculateDimensions(); float h1 = p.getHeight(); p.clearStatusEffects(); p.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(dev.center.arachnophobia.Brews.LARGE.effect(), 100)); p.playerTick(); p.calculateDimensions(); float h2 = p.getHeight(); p.clearStatusEffects(); p.playerTick(); say(h1 < h0 && h2 > h0, "height " + h0 + ", small " + h1 + ", large " + h2);
				p.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.POISON, 400)); p.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(dev.center.arachnophobia.Brews.CLEAR_BLOOD.effect(), 60)); for (int i = 0; i < 12; i++) p.playerTick(); System.out.println("[Alive] after clear blood " + p.getStatusEffects()); p.clearStatusEffects();
				var cat = Arachnophobia.CRITTERS.get(dev.center.arachnophobia.Critter.Species.LEAFCRAWLER).create(w, net.minecraft.entity.SpawnReason.COMMAND); cat.refreshPositionAndAngles(o.getX() + 12, o.getY(), o.getZ() + 9, 0, 0); w.spawnEntity(cat); cat.addCommandTag("morph"); cat.setCustomName(net.minecraft.text.Text.literal("morph")); cat.hurryUp(12000); });
			context.waitTicks(3); String pupa = server.computeOnServer(s -> { String n = "none"; for (Entity e : s.getOverworld().iterateEntities()) if (e.hasCustomName() && e.getCustomName().getString().equals("morph") && !e.isRemoved()) { n = ((dev.center.arachnophobia.Critter) e).species.id(); ((dev.center.arachnophobia.Critter) e).hurryUp(6000); break; } return n; }); context.waitTicks(3); String moth = server.computeOnServer(s -> { for (Entity e : s.getOverworld().iterateEntities()) if (e.hasCustomName() && e.getCustomName().getString().equals("morph") && !e.isRemoved()) return ((dev.center.arachnophobia.Critter) e).species.id(); return "none"; }); say(pupa.equals("chrysaling") && !moth.equals("none") && !moth.equals(pupa), "leafcrawler to " + pupa + " to " + moth);
			context.waitTicks(20); camera(context, -1, eye(0, o.getX() - 6, o.getY() + 3, o.getZ() + 7, o.getX() - 3, o.getY() + .8, o.getZ(), 62), eye(70, o.getX() + 7, o.getY() + 2.6, o.getZ() + 7, o.getX() + 3, o.getY() + .6, o.getZ() + 1, 62)); film(context, "s_stands", 70); camera(context, -1, eye(0, o.getX() - 3, o.getY() + 1.6, o.getZ() + 6.4, o.getX() - 2, o.getY() + .5, o.getZ() + 4, 56), eye(50, o.getX() + 4, o.getY() + 1.6, o.getZ() + 6.4, o.getX() + 3, o.getY() + .5, o.getZ() + 4, 56)); film(context, "s_domes", 50); context.runOnClient(c -> { Cinema.stop(); Cinema.tour = false; });
		}
	}

	private static void platform(ClientGameTestContext context, TestServerContext server) { server.runCommand("gamerule commandModificationBlockLimit 300000"); server.runCommand("execute at @p run fill ~-40 170 ~-40 ~40 170 ~40 minecraft:grass_block"); server.runCommand("execute at @p run tp @p ~ 171 ~"); context.waitTicks(20); }
	/** Where every large structure of a wide square would stand: how rare each is and whether any two touch. */
	private static void apart(TestServerContext server) {
		for (RegistryKey<World> key : java.util.List.of(World.OVERWORLD, World.NETHER, World.END)) { String told = server.computeOnServer(s -> {
			ServerWorld w = s.getWorld(key); var cm = w.getChunkManager(); var gen = cm.getChunkGenerator(); var calc = cm.getStructurePlacementCalculator(); int R = key == World.END ? 70 : 170; long t0 = System.currentTimeMillis(); java.util.List<net.minecraft.structure.StructureStart> got = new java.util.ArrayList<>(); java.util.List<String> names = new java.util.ArrayList<>(); java.util.TreeMap<String, Integer> n = new java.util.TreeMap<>();
			for (var set : s.getRegistryManager().getOrThrow(net.minecraft.registry.RegistryKeys.STRUCTURE_SET).streamEntries().toList()) { String id = set.registryKey().getValue().getPath(); boolean our = set.registryKey().getValue().getNamespace().equals(Arachnophobia.ID); if (!our && !java.util.Set.of("villages", "pillager_outposts", "woodland_mansions", "desert_pyramids", "jungle_temples", "igloos", "swamp_huts", "ocean_monuments", "nether_complexes", "end_cities").contains(id)) continue;
				for (int x = -R; x <= R; x++) for (int z = -R; z <= R; z++) { if (!set.value().placement().shouldGenerate(calc, x, z)) continue; var all = new java.util.ArrayList<>(set.value().structures()); java.util.Random r = new java.util.Random(x * 341873128712L + z * 132897987541L); int total = all.stream().mapToInt(e -> e.weight()).sum();
					while (!all.isEmpty()) { int k = r.nextInt(total), i = 0; while ((k -= all.get(i).weight()) >= 0) i++; var pick = all.remove(i); total -= pick.weight(); var st = pick.structure().value(); var valid = st.getValidBiomes(); var start = st.createStructureStart(pick.structure(), key, s.getRegistryManager(), gen, gen.getBiomeSource(), cm.getNoiseConfig(), w.getStructureTemplateManager(), w.getSeed(), new net.minecraft.util.math.ChunkPos(x, z), 0, w, valid::contains);
						if (start.hasChildren()) { got.add(start); String nm = pick.structure().getKey().get().getValue().getPath(); names.add(nm); n.merge(nm, 1, Integer::sum); break; } } } }
			java.util.TreeMap<String, Integer> hit = new java.util.TreeMap<>(); for (int i = 0; i < got.size(); i++) for (int j = i + 1; j < got.size(); j++) if (got.get(i).getBoundingBox().intersects(got.get(j).getBoundingBox())) { boolean real = false; for (var a : got.get(i).getChildren()) for (var b : got.get(j).getChildren()) real |= a.getBoundingBox().intersects(b.getBoundingBox()); if (real) hit.merge(names.get(i) + "+" + names.get(j), 1, Integer::sum); }
			return "[Alive] " + key.getValue().getPath() + " " + (2 * R * 16) + " blocks square, " + (System.currentTimeMillis() - t0) + " ms: " + n + " TOUCH " + hit; }); System.out.println(told); }
	}
	/** The deep world: what lies under -64. */
	private static void depths(ClientGameTestContext context, TestServerContext server, TestSingleplayerContext game) {
		server.runCommand("gamemode spectator @a"); server.runCommand("effect give @a night_vision 900 0 true"); context.runOnClient(c -> { c.options.hudHidden = true; c.options.getViewDistance().setValue(7); });
		for (int i = 0; i < 4; i++) { int k = i; server.runCommand("tp @a " + k * 170 + " -90 40"); context.waitTicks(60); settle(context, game);
			BlockPos h = server.computeOnServer(s -> { ServerWorld w = s.getOverworld(); BlockPos best = null; int most = 0; java.util.TreeMap<String, Integer> m = new java.util.TreeMap<>(); for (BlockPos q : BlockPos.iterate(k * 170 - 60, -126, -20, k * 170 + 60, -66, 100)) { var b = w.getBlockState(q); if (b.isAir()) { if (q.getX() % 4 == 0 && q.getZ() % 4 == 0 && q.getY() % 4 == 0) { int n = 0; for (var d : net.minecraft.util.math.Direction.values()) { BlockPos.Mutable t = q.mutableCopy(); while (n < 400 && w.isAir(t.move(d)) && t.isWithinDistance(q, 16)) n++; } if (n > most) { most = n; best = q.toImmutable(); } } } else { String id = net.minecraft.registry.Registries.BLOCK.getId(b.getBlock()).getPath(); if (id.contains("ore") || id.contains("fossil") || id.contains("lava")) m.merge(id, 1, Integer::sum); } } System.out.println("[Alive] deep " + w.getBottomY() + " sea " + w.getSeaLevel() + " " + m); return best; });
			say(h != null && server.computeOnServer(s -> s.getOverworld().getBottomY()) == -128, "a hall below -64 at " + h); if (h == null) continue;
			server.runCommand("tp @a " + h.getX() + " " + h.getY() + " " + h.getZ()); context.waitTicks(30); settle(context, game); camera(context, -1, eye(0, h.getX(), h.getY() + 1, h.getZ(), h.getX() + 9, h.getY() - 2, h.getZ() + 4, 86), eye(60, h.getX(), h.getY() + 1, h.getZ(), h.getX() - 9, h.getY() - 2, h.getZ() + 6, 86)); film(context, "y" + k + "_deep", 60); context.runOnClient(c -> { Cinema.stop(); Cinema.tour = false; }); }
	}
	/** The colony, the elder's tasks, the siege, the crowns, hunters and sleepers. */
	private static void living(ClientGameTestContext context, TestServerContext server, TestSingleplayerContext game) {
		server.runCommand("gamemode creative @a"); server.runCommand("gamerule doMobSpawning false"); server.runCommand("gamerule doDaylightCycle false"); server.runCommand("time set 3000"); context.waitTicks(20); platform(context, server); BlockPos o = server.computeOnServer(s -> s.getPlayerManager().getPlayerList().get(0).getBlockPos());
		java.util.function.Function<String, net.minecraft.item.Item> item = n -> net.minecraft.registry.Registries.ITEM.get(Arachnophobia.id(n)); BlockPos nest = o.add(8, 0, 8);
		server.runOnServer(s -> { var w = s.getOverworld(); w.setBlockState(nest, dev.center.arachnophobia.Colony.NEST.getDefaultState()); var p = s.getPlayerManager().getPlayerList().get(0); ItemStack k = new ItemStack(net.minecraft.item.Items.HONEYCOMB, 64); p.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, k); for (int i = 0; i < 20; i++) w.getBlockState(nest).onUseWithItem(k, w, p, net.minecraft.util.Hand.MAIN_HAND, new net.minecraft.util.hit.BlockHitResult(nest.toCenterPos(), net.minecraft.util.math.Direction.UP, nest, false));
			for (int x = 0; x < 4; x++) for (int z = 0; z < 2; z++) { BlockPos f = nest.add(x + 3, -1, z + 2); w.setBlockState(f.down(), net.minecraft.block.Blocks.DIRT.getDefaultState()); w.setBlockState(f, net.minecraft.block.Blocks.FARMLAND.getDefaultState()); w.setBlockState(f.up(), net.minecraft.block.Blocks.WHEAT.getDefaultState().with(net.minecraft.state.property.Properties.AGE_7, 7)); }
			for (int i = 0; i < 6; i++) { var e = new net.minecraft.entity.ItemEntity(w, nest.getX() - 4 + i, nest.getY() + .3, nest.getZ() - 5, new ItemStack(net.minecraft.item.Items.EMERALD, 3)); w.spawnEntity(e); } });
		context.waitTicks(700); camera(context, -1, eye(0, nest.getX() - 5, nest.getY() + 4, nest.getZ() + 8, nest.getX() + 1, nest.getY(), nest.getZ(), 62), eye(60, nest.getX() + 6, nest.getY() + 3, nest.getZ() + 8, nest.getX() + 1, nest.getY(), nest.getZ(), 62)); film(context, "z0_colony", 60); context.runOnClient(c -> { Cinema.stop(); Cinema.tour = false; }); context.waitTicks(800);
		String col = server.computeOnServer(s -> { var e = (dev.center.arachnophobia.Colony.Entity) s.getOverworld().getBlockEntity(nest); return "food " + e.food + " workers " + e.workers(s.getOverworld()).size() + " emeralds " + e.count(net.minecraft.item.Items.EMERALD) + " wheat " + e.count(net.minecraft.item.Items.WHEAT) + " full " + !e.isEmpty(); }); say(col.contains("emeralds 18") && !col.contains("wheat 0") && !col.contains("workers 0"), "colony " + col);
		server.runOnServer(s -> { var w = s.getOverworld(); var p = s.getPlayerManager().getPlayerList().get(0); p.changeGameMode(net.minecraft.world.GameMode.SURVIVAL); int done = 0, kills = 0; for (int i = 0; i < 24; i++) { String t = dev.center.arachnophobia.Tasks.talk(p); if (!t.startsWith("new")) { System.out.println("[Alive] task " + t); break; } String[] q = t.substring(4).split(":", 2); String what = q[1].substring(0, q[1].lastIndexOf(':')); int n = Integer.parseInt(q[1].substring(q[1].lastIndexOf(':') + 1));
				if (q[0].equals("b")) p.giveItemStack(new ItemStack(net.minecraft.registry.Registries.ITEM.get(what.contains(":") ? net.minecraft.util.Identifier.of(what) : Arachnophobia.id(what)), n)); else { kills++; for (int k = 0; k < n; k++) { var e = (net.minecraft.entity.LivingEntity) net.minecraft.registry.Registries.ENTITY_TYPE.get(Arachnophobia.id(what)).create(w, net.minecraft.entity.SpawnReason.COMMAND); e.refreshPositionAndAngles(p.getX() + 2, p.getY(), p.getZ(), 0, 0); w.spawnEntity(e); for (int d = 0; d < 9 && e.isAlive(); d++) { e.timeUntilRegen = 0; e.damage(w, w.getDamageSources().playerAttack(p), 90); } } }
				String r = dev.center.arachnophobia.Tasks.talk(p); if (r.equals("done")) done++; else System.out.println("[Alive] stuck " + r); p.getInventory().clear(); } say(done == 24, "tasks done " + done + " of 24, by blood " + kills + ", fame " + dev.center.arachnophobia.Folk.fame(p)); });
		server.runOnServer(s -> { var w = s.getOverworld(); for (Entity e : Lists.newArrayList(w.iterateEntities())) if (!(e instanceof PlayerEntity)) e.discard(); var S = new dev.center.arachnophobia.Critter.Species[] {dev.center.arachnophobia.Critter.Species.ELDER, dev.center.arachnophobia.Critter.Species.SILKGUARD, dev.center.arachnophobia.Critter.Species.SILKGUARD, dev.center.arachnophobia.Critter.Species.TRAPPER, dev.center.arachnophobia.Critter.Species.ELDER, dev.center.arachnophobia.Critter.Species.SILKGUARD}; for (int i = 0; i < 6; i++) { var f = Arachnophobia.CRITTERS.get(S[i]).create(w, net.minecraft.entity.SpawnReason.COMMAND); f.refreshPositionAndAngles(o.getX() + i * 2 - 5, o.getY(), o.getZ() - 3, 0, 0); w.spawnEntity(f); } var p = s.getPlayerManager().getPlayerList().get(0); p.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.RESISTANCE, 9000, 4)); say(dev.center.arachnophobia.Siege.begin(w, o), "the siege begins"); });
		int[] fell = {0}; String[] waves = {""}; for (int i = 0; i < 9 && server.computeOnServer(s -> dev.center.arachnophobia.Siege.on()); i++) { context.waitTicks(130); if (i == 0) { camera(context, -1, eye(0, o.getX() + 14, o.getY() + 9, o.getZ() + 14, o.getX(), o.getY(), o.getZ() - 3, 70), eye(80, o.getX() - 14, o.getY() + 9, o.getZ() + 14, o.getX(), o.getY(), o.getZ() - 3, 70)); film(context, "z1_siege", 80); context.runOnClient(c -> { Cinema.stop(); Cinema.tour = false; }); } server.runOnServer(s -> { int n = dev.center.arachnophobia.Siege.strike(s.getOverworld()); waves[0] += dev.center.arachnophobia.Siege.wave() + ":" + n + " "; }); }
		say(server.computeOnServer(s -> !dev.center.arachnophobia.Siege.on() && s.getPlayerManager().getPlayerList().get(0).getInventory().count(net.minecraft.item.Items.EMERALD) >= 14), "siege waves " + waves[0]);
		server.runOnServer(s -> { var w = s.getOverworld(); var p = s.getPlayerManager().getPlayerList().get(0); p.getInventory().clear(); for (int i = 0; i < 5; i++) dev.center.arachnophobia.Tasks.take(p, i); int books = p.getInventory().count(net.minecraft.item.Items.WRITTEN_BOOK); say(books == 6 && dev.center.arachnophobia.Tasks.crowned(p) && p.getInventory().count(item.apply("progenitor_call")) == 1, "crowns: books " + books); p.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, dev.center.arachnophobia.Tasks.chronicle(5)); ServerWorld u = s.getWorld(Arachnophobia.UNDERGROWTH); var ant = (net.minecraft.entity.mob.MobEntity) Arachnophobia.type(Kind.FIREANT).create(u, net.minecraft.entity.SpawnReason.COMMAND); boolean calm = !ant.canTarget(p); ant.setAttacker(p); say(calm && ant.canTarget(p), "crowned: spared until he strikes"); });
		server.runOnServer(s -> { var w = s.getOverworld(); for (Entity e : Lists.newArrayList(w.iterateEntities())) if (!(e instanceof PlayerEntity)) e.discard(); s.getPlayerManager().getPlayerList().get(0).changeGameMode(net.minecraft.world.GameMode.CREATIVE); var C = dev.center.arachnophobia.Critter.Species.MONARCH; for (int i = 0; i < 5; i++) { var f = Arachnophobia.CRITTERS.get(C).create(w, net.minecraft.entity.SpawnReason.COMMAND); f.refreshPositionAndAngles(o.getX() + i * 2 - 4, o.getY() + 1, o.getZ() + 14, 0, 0); f.addCommandTag("prey"); w.spawnEntity(f); } }); server.runCommand("time set 18000"); context.waitTicks(260);
		say(server.computeOnServer(s -> { int n = 0; for (Entity e : s.getOverworld().iterateEntities()) if (e.getCommandTags().contains("prey") && e.isOnGround() && e.getVelocity().horizontalLengthSquared() < .001) n++; System.out.println("[Alive] asleep " + n); return n; }) >= 4, "butterflies sleep at night");
		server.runOnServer(s -> { var w = s.getOverworld(); for (int i = 0; i < 2; i++) { var f = Arachnophobia.CRITTERS.get(dev.center.arachnophobia.Critter.Species.LEAF_MANTIS).create(w, net.minecraft.entity.SpawnReason.COMMAND); f.refreshPositionAndAngles(o.getX() + i * 6 - 3, o.getY(), o.getZ() + 18, 0, 0); w.spawnEntity(f); } }); context.waitTicks(2600); int left = server.computeOnServer(s -> { int n = 0; for (Entity e : s.getOverworld().iterateEntities()) if (e.getCommandTags().contains("prey") && e.isAlive()) n++; return n; }); say(left < 5 && left >= 1, "hunters ate " + (5 - left) + " of 5");
	}

	/** Every enchantment on the thing it is for, and what changes. */
	private static void enchant(net.minecraft.server.MinecraftServer s) {
		var p = s.getPlayerManager().getPlayerList().get(0); ServerWorld w = p.getServerWorld(); var reg = s.getRegistryManager().getOrThrow(net.minecraft.registry.RegistryKeys.ENCHANTMENT); p.clearStatusEffects();
		java.util.function.BiFunction<net.minecraft.item.Item, String, ItemStack> with = (item, n) -> { ItemStack k = new ItemStack(item); var e = reg.getEntry(Arachnophobia.id(n)).orElseThrow(); if (!e.value().isAcceptableItem(k)) say(false, n + " does not fit " + item); k.addEnchantment(e, e.value().getMaxLevel()); return k; };
		Object[][] worn = {{"burrower", net.minecraft.item.Items.DIAMOND_PICKAXE, "MAINHAND", net.minecraft.entity.attribute.EntityAttributes.BLOCK_BREAK_SPEED}, {"frenzy", net.minecraft.item.Items.DIAMOND_SWORD, "MAINHAND", net.minecraft.entity.attribute.EntityAttributes.ATTACK_SPEED}, {"long_sting", net.minecraft.item.Items.DIAMOND_SWORD, "MAINHAND", net.minecraft.entity.attribute.EntityAttributes.ENTITY_INTERACTION_RANGE}, {"chitinous", net.minecraft.item.Items.DIAMOND_CHESTPLATE, "CHEST", net.minecraft.entity.attribute.EntityAttributes.ARMOR}, {"last_molt", net.minecraft.item.Items.DIAMOND_CHESTPLATE, "CHEST", net.minecraft.entity.attribute.EntityAttributes.KNOCKBACK_RESISTANCE}, {"gliding", net.minecraft.item.Items.DIAMOND_BOOTS, "FEET", net.minecraft.entity.attribute.EntityAttributes.GRAVITY}, {"queen_will", net.minecraft.item.Items.DIAMOND_HELMET, "HEAD", net.minecraft.entity.attribute.EntityAttributes.MAX_HEALTH}, {"silent_legs", net.minecraft.item.Items.DIAMOND_LEGGINGS, "LEGS", net.minecraft.entity.attribute.EntityAttributes.SNEAKING_SPEED}};
		for (Object[] a : worn) { var slot = net.minecraft.entity.EquipmentSlot.valueOf((String) a[2]); @SuppressWarnings("unchecked") var at = (net.minecraft.registry.entry.RegistryEntry<net.minecraft.entity.attribute.EntityAttribute>) a[3]; double[] v = new double[2]; for (int k = 0; k < 2; k++) { p.equipStack(slot, k == 0 ? new ItemStack((net.minecraft.item.Item) a[1]) : with.apply((net.minecraft.item.Item) a[1], (String) a[0])); p.playerTick(); v[k] = p.getAttributeValue(at); } say(v[1] != v[0], a[0] + String.format(Locale.ROOT, ": %.3f to %.3f", v[0], v[1])); p.equipStack(slot, ItemStack.EMPTY); p.playerTick(); }
		for (String n : new String[] {"venomous", "webbing", "contagion", "bloodthirst", "fumigation"}) { var type = n.equals("venomous") || n.equals("webbing") || n.equals("contagion") ? net.minecraft.entity.EntityType.COW : net.minecraft.entity.EntityType.SPIDER; float[] lost = new float[2]; String got = ""; for (int k = 0; k < 2; k++) { boolean any = false; for (int tries = 0; tries < 12 && !any; tries++) { var t = type.create(w, net.minecraft.entity.SpawnReason.COMMAND); t.refreshPositionAndAngles(p.getX() + 1, p.getY(), p.getZ(), 0, 0); w.spawnEntity(t); t.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.MAX_HEALTH).setBaseValue(400); t.setHealth(400); p.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, k == 0 ? new ItemStack(net.minecraft.item.Items.DIAMOND_SWORD) : with.apply(net.minecraft.item.Items.DIAMOND_SWORD, n)); p.playerTick(); for (int q = 0; q < 30; q++) p.playerTick(); p.attack(t); lost[k] = 400 - t.getHealth(); var on = n.equals("bloodthirst") ? p : t; any = !on.getStatusEffects().isEmpty(); if (any) got = on.getStatusEffects().toString(); t.discard(); p.clearStatusEffects(); if (k == 0 || n.equals("fumigation")) break; } if (k == 1) say(n.equals("fumigation") ? lost[1] > lost[0] : any, n + ": " + lost[0] + " to " + lost[1] + " " + got); } }
		var sp = net.minecraft.entity.EntityType.SPIDER.create(w, net.minecraft.entity.SpawnReason.COMMAND); sp.refreshPositionAndAngles(p.getX() + 1, p.getY(), p.getZ(), 0, 0); w.spawnEntity(sp); p.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, ItemStack.EMPTY); float[] hurt = new float[2]; String poison = "";
		for (int k = 0; k < 2; k++) { p.equipStack(net.minecraft.entity.EquipmentSlot.CHEST, k == 0 ? new ItemStack(net.minecraft.item.Items.DIAMOND_CHESTPLATE) : with.apply(net.minecraft.item.Items.DIAMOND_CHESTPLATE, "web_guard")); p.playerTick(); p.setHealth(p.getMaxHealth()); p.timeUntilRegen = 0; p.damage(w, w.getDamageSources().mobAttack(sp), 10); hurt[k] = p.getMaxHealth() - p.getHealth(); } say(hurt[1] < hurt[0], "web_guard: " + hurt[0] + " to " + hurt[1]);
		p.equipStack(net.minecraft.entity.EquipmentSlot.CHEST, with.apply(net.minecraft.item.Items.DIAMOND_CHESTPLATE, "nettle_hairs")); var cow = net.minecraft.entity.EntityType.ZOMBIE.create(w, net.minecraft.entity.SpawnReason.COMMAND); cow.refreshPositionAndAngles(p.getX() + 1, p.getY(), p.getZ(), 0, 0); w.spawnEntity(cow); for (int k = 0; k < 20 && sp.getStatusEffects().isEmpty(); k++) { p.setHealth(p.getMaxHealth()); p.timeUntilRegen = 0; sp.tryAttack(w, p); sp.clearStatusEffects(); cow.clearStatusEffects(); cow.tryAttack(w, p); if (!cow.getStatusEffects().isEmpty()) { poison = cow.getStatusEffects().toString(); break; } p.timeUntilRegen = 0; } System.out.println("[Alive] nettle_hairs on a zombie: " + poison);
		p.equipStack(net.minecraft.entity.EquipmentSlot.CHEST, ItemStack.EMPTY); w.setTimeOfDay(18000); p.equipStack(net.minecraft.entity.EquipmentSlot.HEAD, with.apply(net.minecraft.item.Items.DIAMOND_HELMET, "hunter_eye")); for (int k = 0; k < 45; k++) { p.age++; net.minecraft.enchantment.EnchantmentHelper.onTick(w, p); } say(p.hasStatusEffect(net.minecraft.entity.effect.StatusEffects.NIGHT_VISION), "hunter_eye at night: " + p.getStatusEffects()); sp.discard(); cow.discard();
	}

	/** The windows, opened and used the way a player does it. */
	private static void panels(ClientGameTestContext context, TestServerContext server) {
		clear(server); server.runCommand("gamemode survival @a"); server.runCommand("clear @a"); server.runCommand("tp @a 0.5 -60 6 180 0"); String m = Arachnophobia.ID + ":";
		for (String i : new String[] {"jewel_moth_amulet", "jewel_moth_cloak", "jewel_scolo_belt", "jewel_moth_ring", "jewel_snake_ring", "jewel_scolo_legs", "charm_moon_locket"}) server.runCommand("give @a " + m + i);
		context.runOnClient(c -> c.options.hudHidden = false); context.waitTicks(10);
		context.runOnClient(c -> c.setScreen(new net.minecraft.client.gui.screen.ingame.InventoryScreen(c.player))); context.waitTicks(8); shot(context, "ui0_inventory"); context.runOnClient(c -> c.player.closeHandledScreen()); context.waitTicks(4);
		context.runOnClient(c -> Panels.ask()); context.waitTicks(10); shot(context, "ui1_empty");
		for (int i = 0; i < 6; i++) { int n = i; context.runOnClient(c -> { var h = c.player.currentScreenHandler; for (int k = 6; k < h.slots.size(); k++) if (h.getSlot(k).hasStack()) { c.interactionManager.clickSlot(h.syncId, k, 0, net.minecraft.screen.slot.SlotActionType.QUICK_MOVE, c.player); if (!h.getSlot(k).hasStack()) break; } }); context.waitTicks(5); }
		context.waitTicks(20); shot(context, "ui2_worn");
		System.out.println("[Panels] worn " + server.computeOnServer(s -> dev.center.arachnophobia.Jewels.worn(s.getPlayerManager().getPlayerList().getFirst()).toString() + " speed " + s.getPlayerManager().getPlayerList().getFirst().getAttributeValue(net.minecraft.entity.attribute.EntityAttributes.MOVEMENT_SPEED)));
		context.runOnClient(c -> c.player.closeHandledScreen()); context.waitTicks(5);
		// up a wall with the legs on the back
		server.runCommand("fill -2 -60 2 3 -52 2 stone"); server.runCommand("tp @a 0.5 -60 4 180 0"); context.waitTicks(4); double y0 = context.computeOnClient(c -> c.player.getY()); context.getInput().holdKey(o -> o.forwardKey); context.waitTicks(40); double y1 = context.computeOnClient(c -> c.player.getY()); context.getInput().releaseKey(o -> o.forwardKey); System.out.println("[Panels] climbed " + (y1 - y0)); server.runCommand("fill -2 -60 2 3 -52 2 air");
		server.runCommand("clear @a"); server.runCommand("setblock 0 -60 3 " + m + "hive_bench"); server.runCommand("setblock 2 -60 3 " + m + "gene_table"); server.runCommand("tp @a 1.5 -60 6 180 24"); context.waitTicks(10); shot(context, "ui3_tables");
		for (String i : new String[] {"queen_amber 6", "royal_chitin 16", "mantis_blade 4", "strong_silk 32", "ichor 5", "serpent_scale 2"}) server.runCommand("give @a " + m + i); server.runCommand("give @a minecraft:bone 8"); server.runCommand("give @a minecraft:diamond 2"); server.runCommand("give @a minecraft:diamond_sword"); context.waitTicks(5);
		server.runCommand("tp @a 0.5 -60 5.2 180 35"); context.waitTicks(5); context.getInput().pressKey(o -> o.useKey); context.waitTicks(10); shot(context, "ui4_bench");
		context.runOnClient(c -> { if (c.currentScreen instanceof net.minecraft.client.gui.screen.ingame.HandledScreen<?> h) { double x = (h.width - 256) / 2.0 + 11 + 2 * 18 + 8, y = (h.height - 224) / 2.0 + 28; h.mouseClicked(x, y, 0); } }); context.waitTicks(4); shot(context, "ui5_katana");
		context.runOnClient(c -> { if (c.currentScreen instanceof net.minecraft.client.gui.screen.ingame.HandledScreen<?> h) { double x = (h.width - 256) / 2.0 + 200, y = (h.height - 224) / 2.0 + 116; h.mouseClicked(x, y, 0); } }); context.waitTicks(8); shot(context, "ui6_made");
		System.out.println("[Panels] katana made " + server.computeOnServer(s -> s.getPlayerManager().getPlayerList().getFirst().getInventory().count(dev.center.arachnophobia.Arsenal.WEAPONS.get("mantid_katana")))); context.runOnClient(c -> c.player.closeHandledScreen()); context.waitTicks(5);
		server.runCommand("tp @a 2.5 -60 5.2 180 35"); context.waitTicks(5); context.getInput().pressKey(o -> o.useKey); context.waitTicks(10);
		for (String want : new String[] {"diamond_sword", "serpent_scale", "ichor"}) { context.runOnClient(c -> { var h = c.player.currentScreenHandler; for (int k = 4; k < h.slots.size(); k++) if (net.minecraft.registry.Registries.ITEM.getId(h.getSlot(k).getStack().getItem()).getPath().equals(want)) { c.interactionManager.clickSlot(h.syncId, k, 0, net.minecraft.screen.slot.SlotActionType.QUICK_MOVE, c.player); break; } }); context.waitTicks(5); }
		shot(context, "ui7_gene"); context.runOnClient(c -> { var h = c.player.currentScreenHandler; c.interactionManager.clickSlot(h.syncId, 3, 0, net.minecraft.screen.slot.SlotActionType.QUICK_MOVE, c.player); }); context.waitTicks(8); shot(context, "ui8_mutant");
		System.out.println("[Panels] sword " + server.computeOnServer(s -> { for (net.minecraft.item.ItemStack q : s.getPlayerManager().getPlayerList().getFirst().getInventory().main) if (q.isOf(net.minecraft.item.Items.DIAMOND_SWORD)) return q.getComponentChanges().toString(); return "none"; })); context.runOnClient(c -> { c.player.closeHandledScreen(); c.options.hudHidden = true; }); context.waitTicks(5);
		server.runCommand("clear @a"); server.runCommand("setblock 0 -60 3 air"); server.runCommand("setblock 2 -60 3 air");
	}

	/** Every frame: get in, walk, use the bar; the spider also goes up a wall and along the ceiling. */
	private static void exo(ClientGameTestContext context, TestServerContext server) {
		clear(server); server.runCommand("gamemode survival @a"); server.runCommand("clear @a"); server.runCommand("time set 4000"); server.runCommand("effect give @a resistance 9000 4 true"); String[] all = {"exo_spider", "exo_beetle", "exo_dragonfly", "exo_scorpion", "exo_mantis"};
		for (int n = 0; n < 5; n++) {
			if (!mine("exo", n, 5)) continue; String id = all[n]; clear(server); server.runCommand("fill -14 -60 -30 14 -46 20 air"); server.runCommand("clear @a");
			if (n == 0) { server.runCommand("fill -8 -60 -9 8 -51 -9 " + Arachnophobia.ID + ":formic_bricks"); server.runCommand("fill -8 -51 -8 8 -51 8 " + Arachnophobia.ID + ":formic_tiles"); }
			server.runCommand("tp @a 0.5 -60 9 180 30"); server.runCommand("give @a " + Arachnophobia.ID + ":" + id); context.waitTicks(10); server.runCommand("tp @a 0.5 -60 9 180 38"); context.waitTicks(4); context.getInput().pressKey(o -> o.useKey); context.waitTicks(12);
			server.runOnServer(s -> { var p = s.getPlayerManager().getPlayerList().getFirst(); for (Entity e : s.getOverworld().iterateEntities()) if (e instanceof dev.center.arachnophobia.Critter c && c.species.exo()) { e.setYaw(180); p.startRiding(e, true); System.out.println("[Exo] placed and mounted " + c.species + " " + c.getPos()); } });
			context.runOnClient(c -> { c.options.setPerspective(net.minecraft.client.option.Perspective.THIRD_PERSON_BACK); c.player.setYaw(180); c.player.setPitch(6); }); if (n != 0) server.runCommand("summon husk 0.5 -60 -8 {PersistenceRequired:1b,NoAI:1b,Health:20f}"); context.waitTicks(10);
			var from = context.computeOnClient(c -> c.player.getPos()); double top = -99; boolean hung = false; float hp = server.computeOnServer(s -> { for (Entity e : s.getOverworld().iterateEntities()) if (e instanceof net.minecraft.entity.mob.HuskEntity h) return h.getHealth(); return -1f; });
			context.getInput().holdKey(o -> o.forwardKey);
			for (int i = 0; i < (n == 0 ? 190 : 90); i++) {
				if (n != 0 && i == 16) context.getInput().holdKey(o -> o.jumpKey); if (n != 0 && i == 28) context.getInput().releaseKey(o -> o.jumpKey);
				if (n == 0 && i == 92) context.runOnClient(c -> { c.player.setYaw(0); }); if (n == 2 && i < 30) context.runOnClient(c -> c.player.setPitch(-20)); if (n == 0 && i == 100) context.runOnClient(c -> c.options.setPerspective(net.minecraft.client.option.Perspective.THIRD_PERSON_FRONT));
				context.waitTick(); frames(context, "e" + n + "_" + id, 2); top = Math.max(top, context.computeOnClient(c -> c.player.getY())); hung |= context.computeOnClient(c -> c.player.getVehicle() instanceof dev.center.arachnophobia.Critter q && q.hangs());
			}
			context.getInput().releaseKey(o -> o.forwardKey); var to = context.computeOnClient(c -> c.player.getPos());
			float left = server.computeOnServer(s -> { for (Entity e : s.getOverworld().iterateEntities()) if (e instanceof net.minecraft.entity.mob.HuskEntity h) return h.getHealth(); return 0f; });
			System.out.println(String.format(Locale.ROOT, "[Exo] %s moved %.1f highest %.1f hung %s husk %.0f -> %.0f", id, to.subtract(from).horizontalLength(), top + 60, hung, hp, left));
			context.runOnClient(c -> c.options.setPerspective(net.minecraft.client.option.Perspective.FIRST_PERSON)); context.waitTicks(4); shot(context, "exo_inside_" + id); server.runOnServer(s -> s.getPlayerManager().getPlayerList().getFirst().stopRiding());
		}
		clear(server); server.runCommand("fill -14 -60 -30 14 -46 20 air"); server.runCommand("gamemode spectator @a");
	}

	/** Ten arms of the kingdoms: in the hand, then the power on four husks. */
	private static void kingArms(ClientGameTestContext context, TestServerContext server) {
		clear(server); server.runCommand("gamemode survival @a"); server.runCommand("clear @a"); server.runCommand("time set 4000"); server.runCommand("effect give @a resistance 9000 4 true"); int k = 0;
		for (String w : new String[] {"formic_mace", "formic_shears", "mantid_katana", "mantid_fans", "scolo_chain", "scolo_spear", "serpentine_staff", "serpentine_bow", "lunamoth_fan", "lunamoth_staff"}) {
			int n = k++; if (!mine("kingarms", n, 10)) continue; clear(server); server.runCommand("clear @a"); server.runCommand("tp @a 0.5 -60 6 180 8"); server.runCommand("item replace entity @a weapon.mainhand with " + Arachnophobia.ID + ":" + w);
			for (int i = 0; i < 4; i++) server.runCommand(String.format(Locale.ROOT, "summon husk %.1f -60 %.1f {PersistenceRequired:1b,Health:100f,attributes:[{id:'minecraft:max_health',base:100},{id:'minecraft:movement_speed',base:0.1}],Rotation:[0f,0f]}", -2.5 + i * 2, i % 2 == 0 ? 1.5 : -.5)); context.waitTicks(12);
			context.runOnClient(c -> c.options.setPerspective(net.minecraft.client.option.Perspective.THIRD_PERSON_BACK)); for (int i = 0; i < 14; i++) { context.waitTick(); frames(context, "a" + n + "_" + w, 2); }
			context.getInput().pressKey(o -> o.useKey); for (int i = 0; i < 76; i++) { context.waitTick(); frames(context, "a" + n + "_" + w, 2); }
			System.out.println("[Kings] " + w + " husks " + server.computeOnServer(s -> { StringBuilder b = new StringBuilder(); for (Entity e : s.getOverworld().iterateEntities()) if (e instanceof net.minecraft.entity.mob.HuskEntity h) b.append((int) h.getHealth()).append(' '); return b.toString(); }));
			context.runOnClient(c -> c.options.setPerspective(net.minecraft.client.option.Perspective.FIRST_PERSON)); context.waitTicks(3); shot(context, "hand_" + w);
		}
		clear(server); server.runCommand("clear @a"); server.runCommand("gamemode spectator @a");
	}

	/** Every marvel on its own meadow. */
	private static void marvels(ClientGameTestContext context, TestServerContext server) {
		server.runCommand("time set 2600"); clear(server); int n = 0; var all = dev.center.arachnophobia.world.Marvel.Type.values();
		for (var t : all) { int i = n++; if (!mine("marvels", i, all.length)) continue; String id = t.name().toLowerCase(Locale.ROOT); int x = 200 + i * 80; server.runCommand("execute in overworld run tp @a " + x + " -40 40"); context.waitTicks(30); server.runCommand("place feature " + Arachnophobia.ID + ":marvel_" + id + " " + x + " -60 0"); context.waitTicks(16);
			camera(context, -1, eye(0, x + 24, t == dev.center.arachnophobia.world.Marvel.Type.TREE ? -36 : -48, 24, x, t == dev.center.arachnophobia.world.Marvel.Type.TREE ? -40 : -54, 0, 72), eye(60, x + 4, t == dev.center.arachnophobia.world.Marvel.Type.TREE ? -40 : -55, 22, x, t == dev.center.arachnophobia.world.Marvel.Type.TREE ? -40 : -55, 0, 72)); for (int q = 0; q < 60; q++) { context.waitTick(); frames(context, "z" + String.format("%02d", i) + "_" + id, 2); } context.runOnClient(c -> { Cinema.stop(); Cinema.tour = false; }); }
	}

	/** The insects of the ordinary biomes: a tank for those of the water, a walk for the rest, and who lives where. */
	private static void biofolk(ClientGameTestContext context, TestServerContext server) {
		if (mine("biofolk", 0, 6)) server.runOnServer(s -> {
			var reg = s.getRegistryManager().getOrThrow(net.minecraft.registry.RegistryKeys.BIOME);
			for (var e : reg.getIndexedEntries()) {
				java.util.TreeSet<String> names = new java.util.TreeSet<>();
				for (net.minecraft.entity.SpawnGroup g : net.minecraft.entity.SpawnGroup.values()) for (var q : e.value().getSpawnSettings().getSpawnEntries(g).getEntries()) { var id = net.minecraft.registry.Registries.ENTITY_TYPE.getId(q.type); if (id.getNamespace().equals(Arachnophobia.ID)) names.add(id.getPath()); }
				System.out.println("[Lives] " + e.getKey().get().getValue() + " " + names.size() + " " + names);
			}
		});
		java.util.List<dev.center.arachnophobia.Critter.Species> all = java.util.Arrays.stream(dev.center.arachnophobia.Critter.Species.values()).filter(q -> q.ordinal() >= dev.center.arachnophobia.Critter.Species.DIVINGBEETLE.ordinal() && q.ordinal() <= dev.center.arachnophobia.Critter.Species.SANDHOPPER.ordinal()).toList();
		if (mine("biofolk", 0, 6)) {
			clear(server); server.runCommand("time set 5000"); server.runCommand("fill -12 -60 -12 12 -53 12 glass"); server.runCommand("fill -11 -60 -11 11 -54 11 water"); server.runCommand("fill -11 -61 -11 11 -61 11 sand"); server.runCommand("fill -11 -53 -11 11 -53 11 air");
			String[] who = {"divingbeetle", "backswimmer", "backswimmer", "waterscorpion", "seastrider", "isopod", "seaspider", "mantisshrimp", "waterstrider", "waterstrider", "waterstrider"};
			for (int i = 0; i < who.length; i++) server.runCommand(String.format(Locale.ROOT, "summon %s:%s %.1f %.1f %.1f {PersistenceRequired:1b}", Arachnophobia.ID, who[i], -6 + i * 1.2, who[i].contains("strider") ? -53.0 : i < 3 ? -56.5 : -60.0, -3 + (i * 7 % 5) * 1.5));
			context.waitTicks(20);
			camera(context, -1, eye(0, .5, -51.6, 11, .5, -54, -2, 70), eye(120, 7, -51.8, 7, -2, -54, -2, 70));
			for (int i = 0; i < 120; i++) { context.waitTick(); frames(context, "w0_surface", 2); }
			System.out.println("[Water] " + server.computeOnServer(s -> { StringBuilder b = new StringBuilder(); for (Entity e : s.getOverworld().iterateEntities()) if (e instanceof dev.center.arachnophobia.Critter c) b.append(c.species.id()).append(String.format(Locale.ROOT, " y%.2f moved %.1f hp%.0f; ", c.getY() + 60, Math.hypot(c.getX(), c.getZ()), c.getHealth())); return b.toString(); }));
			camera(context, -1, eye(0, .5, -57.5, 10, .5, -59, -2, 74), eye(140, -8, -58, 5, 2, -59, -2, 74));
			for (int i = 0; i < 140; i++) { context.waitTick(); frames(context, "w1_under", 2); }
			context.runOnClient(c -> { Cinema.stop(); Cinema.tour = false; }); clear(server); server.runCommand("fill -12 -60 -12 12 -53 12 air"); server.runCommand("fill -12 -61 -12 12 -61 12 grass_block");
		}
		clear(server); server.runCommand("time set 2200"); int n = 0; java.util.List<dev.center.arachnophobia.Critter.Species> dry = all.stream().filter(q -> !q.traits().wet()).toList();
		for (var sp : dry) { int i = n++; if (mine("biofolk", i + 5, dry.size() + 5)) walk(context, server, String.format(Locale.ROOT, "q%03d_%s", i, sp.id()), sp.id(), sp.width, sp.height, sp.flies, 40); }
	}

	/** Tamed beasts under a real rider pressing real keys. */
	private static void riding(ClientGameTestContext context, TestServerContext server) {
		clear(server); server.runCommand("gamemode survival @a"); server.runCommand("effect give @a resistance 9000 4 true");
		server.runCommand("fill -4 -60 -6 4 -60 -6 stone"); server.runCommand("fill -4 -60 -7 4 -59 -7 stone");
		server.runCommand("fill -4 -60 -9 4 -52 -8 "+ Arachnophobia.ID + ":silkstone_bricks");
		for (Object who : new Object[] {dev.center.arachnophobia.Critter.Species.DIREWOLF, dev.center.arachnophobia.Critter.Species.CRAGRAM, dev.center.arachnophobia.Critter.Species.BONESTEED, dev.center.arachnophobia.Critter.Species.STEED_SPIDER, dev.center.arachnophobia.Critter.Species.WYVERN, dev.center.arachnophobia.Critter.Species.DREADBAT, dev.center.arachnophobia.Critter.Species.MOONMOTH, Kind.TARANTULA}) {
			clear(server); server.runCommand("tp @a 0.5 -60 6 180 0"); context.waitTicks(5);
			String id = who instanceof Kind k ? k.id() : ((dev.center.arachnophobia.Critter.Species) who).id();
			server.runCommand("summon " + Arachnophobia.ID + ":" + id + " 0.5 -60 4.5 {Rotation:[180f,0f],PersistenceRequired:1b}"); context.waitTicks(3);
			server.runOnServer(s -> { var p = s.getPlayerManager().getPlayerList().getFirst(); for (Entity e : Lists.newArrayList(s.getOverworld().iterateEntities())) if (e instanceof dev.center.arachnophobia.Critter c) c.tame(p); else if (e instanceof dev.center.arachnophobia.SpiderMob m) m.tame(p); });
			server.runCommand("data merge entity @e[type=" + Arachnophobia.ID + ":" + id + ",limit=1] {Flags:2b}");
			context.waitTicks(3);
			boolean up = server.computeOnServer(s -> { var p = s.getPlayerManager().getPlayerList().getFirst(); for (Entity e : s.getOverworld().iterateEntities()) if (e instanceof dev.center.arachnophobia.Tamed) { e.setYaw(180); return p.startRiding(e, true); } return false; });
			context.runOnClient(c -> c.options.setPerspective(net.minecraft.client.option.Perspective.THIRD_PERSON_BACK)); context.waitTicks(8);
			var from = context.computeOnClient(c -> c.player.getPos());
			context.getInput().holdKey(o -> o.forwardKey); for (int i = 0; i < 64; i++) { context.waitTick(); frames(context, "r_" + id, 3); if (i == 18) context.getInput().holdKey(o -> o.jumpKey); if (i == 26) context.getInput().releaseKey(o -> o.jumpKey); if (i == 24) shot(context, "ride_" + id); } context.getInput().releaseKey(o -> o.forwardKey);
			var to = context.computeOnClient(c -> c.player.getPos());
			System.out.println(String.format(Locale.ROOT, "[Arachnophobia] ride %s mounted %s moved %.1f up %.1f", id, up, to.subtract(from).horizontalLength(), to.y - from.y));
			context.runOnClient(c -> c.options.setPerspective(net.minecraft.client.option.Perspective.FIRST_PERSON));
			server.runOnServer(s -> s.getPlayerManager().getPlayerList().getFirst().stopRiding());
		}
		clear(server); server.runCommand("fill -4 -60 -9 4 -52 -6 air"); server.runCommand("gamemode spectator @a");
	}

	/** An obstacle course: doorways, pillars, steps, a low passage. How long does each walker need to reach the bait? */
	/** How they walk, strike, wait and fold themselves through a gap. */
	private static void moves(ClientGameTestContext context, TestServerContext server) {
		clear(server); server.runCommand("gamemode spectator @a"); server.runCommand("difficulty hard"); server.runCommand("time set 6000");
		server.runCommand("fill -12 -61 -8 12 -61 8 " + Arachnophobia.ID + ":web_grass");
		for (Kind k : new Kind[] {Kind.SPIDERLING, Kind.WIDOW, Kind.JUMPER, Kind.TARANTULA, Kind.STALKER, Kind.NIGHTMARE, Kind.MANTIS, Kind.STINGER, Kind.BROODMOTHER, Kind.TWIN, Kind.COLOSSUS}) {
			clear(server); double z = 2.2 + k.width * 1.5, x = 5 + k.width;
			server.runCommand(String.format(Locale.ROOT, "tp @a 1.5 %.2f %.2f facing 1.0 %.2f 0.5", -60 + k.height * .55 + .3 - 1.62 + .6, z + 1.5, -60 + k.height * .45));
			server.runCommand("summon villager 4.5 -60 0.5 {NoAI:1b,Invulnerable:1b,Silent:1b}");
			server.runCommand(String.format(Locale.ROOT, "summon %s:%s %.1f -60 0.5 {PersistenceRequired:1b,Rotation:[-90f,0f]}", Arachnophobia.ID, k.id(), -x + 1));
			server.runOnServer(s -> { net.minecraft.entity.LivingEntity v = null; for (Entity e : s.getOverworld().iterateEntities()) if (e instanceof net.minecraft.entity.passive.VillagerEntity w) v = w; for (Entity e : s.getOverworld().iterateEntities()) if (e instanceof dev.center.arachnophobia.SpiderMob m) m.setTarget(v); });
			film(context, "move_" + k.id(), k == Kind.WIDOW || k == Kind.JUMPER ? 90 : 60);
		}
		for (Kind k : new Kind[] {Kind.TARANTULA, Kind.STALKER}) { // waiting
			clear(server); server.runCommand("summon " + Arachnophobia.ID + ":" + k.id() + " 0.5 -60 0.5 {NoAI:1b,PersistenceRequired:1b,Rotation:[-60f,0f]}");
			server.runCommand("tp @a 2.6 -59.9 4 facing 0.5 -59.6 0.5"); context.waitTicks(20); film(context, "wait_" + k.id(), 110);
		}
		for (Kind k : new Kind[] {Kind.TARANTULA, Kind.BROODMOTHER}) { // the gap
			int half = k == Kind.TARANTULA ? 0 : 1;
			clear(server); server.runCommand("fill -10 -61 -5 10 -54 6 glass hollow"); server.runCommand("fill -2 -60 -4 2 -55 5 glass"); server.runCommand("fill -2 -60 " + -half + " 2 " + (half == 0 ? -60 : -59) + " " + half + " air");
			server.runCommand("summon villager 5.5 -60 0.5 {NoAI:1b,Invulnerable:1b,Silent:1b}"); server.runCommand("summon " + Arachnophobia.ID + ":" + k.id() + " -5.5 -60 0.5 {PersistenceRequired:1b,Rotation:[-90f,0f]}");
			server.runOnServer(s -> { net.minecraft.entity.LivingEntity v = null; for (Entity e : s.getOverworld().iterateEntities()) if (e instanceof net.minecraft.entity.passive.VillagerEntity w) v = w; for (Entity e : s.getOverworld().iterateEntities()) if (e instanceof dev.center.arachnophobia.SpiderMob m) m.setTarget(v); });
			server.runCommand("tp @a 0 -58.5 " + (8 + half * 2) + " facing 0 -59.8 0"); film(context, "gap_" + k.id(), 110);
			System.out.println("[Arachnophobia] gap " + k.id() + " ended at " + server.computeOnServer(s -> { for (Entity e : s.getOverworld().iterateEntities()) if (e instanceof dev.center.arachnophobia.SpiderMob m) return m.getPos() + " tight " + m.isTight(); return "gone"; }));
		}
		server.runCommand("fill -10 -60 -5 10 -54 6 air"); server.runCommand("fill -10 -61 -5 10 -61 6 grass_block"); clear(server);
	}

	/** Scares, the ambush from above, the notebook. */
	private static void haunt(ClientGameTestContext context, TestServerContext server) {
		clear(server); server.runCommand("time set 18000"); server.runCommand("gamemode survival @a"); server.runCommand("effect give @a resistance 9000 4 true"); server.runCommand("difficulty hard");
		server.runCommand("fill -4 -61 -22 5 -54 12 " + Arachnophobia.ID + ":chitin_bricks hollow"); server.runCommand("fill -3 -60 -8 -3 -60 -8 candle[candles=4,lit=true]"); server.runCommand("setblock 4 -58 -4 " + Arachnophobia.ID + ":venom_lamp"); server.runCommand("setblock -3 -58 -14 " + Arachnophobia.ID + ":venom_lamp"); server.runCommand("setblock 4 -58 4 " + Arachnophobia.ID + ":venom_lamp");
		server.runCommand("tp @a 0.5 -60 4 180 4"); context.waitTicks(20);
		context.runOnClient(c -> c.options.hudHidden = false);
		for (int k = 0; k < 4; k++) {
			int n = k; server.runCommand("tp @a 0.5 -60 4 180 0"); context.waitTicks(4);
		}
		server.runCommand("tp @a 0.5 -60 4 180 0"); context.waitTicks(4);
		for (int i = 0; i < 11; i++) { int n = i; context.runOnClient(c -> Audio.haunt(n)); context.waitTicks(12); } shot(context, "whisper");
		for (int i = 0; i < 8; i++) { context.waitTicks(12); shot(context, "ambush" + i); }
		clear(server); server.runCommand("tp @a 30.5 -60 30 180 0"); context.waitTicks(20);
		clear(server); server.runCommand("tp @a 0.5 -60 8 180 0"); context.waitTicks(20); for (int i = 0; i < 4; i++) server.runCommand("setblock " + (i * 2 - 2) + " -60 3 " + Arachnophobia.ID + ":brood_nest[left=" + i + "]"); context.waitTicks(6); shot(context, "nest"); context.waitTicks(150); shot(context, "nest_after");
		server.runCommand("fill -4 -60 2 4 -60 4 air replace " + Arachnophobia.ID + ":brood_nest"); clear(server);
		server.runOnServer(s -> dev.center.arachnophobia.Story.reach(s.getPlayerManager().getPlayerList().getFirst(), 4)); context.waitTicks(30); shot(context, "story_note"); context.waitTicks(130);
		for (int n : new int[] {1, 5, 8}) { context.runOnClient(c -> { Pages.chapter = Math.max(4, n); Pages.arrive(n, 2); }); context.waitTicks(16); shot(context, "journal_" + n); context.runOnClient(c -> c.setScreen(null)); context.waitTicks(4); }
		server.runOnServer(s -> dev.center.arachnophobia.Story.reach(s.getPlayerManager().getPlayerList().getFirst(), 8));
		for (int i = 0; i < 6; i++) { context.waitTicks(i == 0 ? 130 : 96); shot(context, "last" + i); }
		context.runOnClient(c -> c.options.hudHidden = true); server.runCommand("clear @a"); server.runCommand("gamemode spectator @a"); clear(server); server.runCommand("fill -4 -61 -22 5 -54 12 air"); server.runCommand("fill -4 -61 -22 5 -61 12 grass_block");
	}

	private static void paths(ClientGameTestContext context, TestServerContext server) {
		clear(server); server.runCommand("gamemode spectator @a"); server.runCommand("difficulty hard"); server.runCommand("time set 18000");
		Runnable build = () -> {
		server.runCommand("fill -5 -60 -20 5 -55 22 stone_bricks hollow"); server.runCommand("fill -4 -55 -19 4 -55 21 glass"); server.runCommand("fill -4 -60 -19 4 -60 21 air");
		for (String c : new String[] {"fill -4 -60 -12 4 -56 -12 stone_bricks", "fill -2 -60 -12 -2 -59 -12 air", "fill -4 -60 -7 1 -56 -7 stone_bricks", "fill -1 -60 -3 4 -56 -3 stone_bricks", "fill -4 -60 1 4 -60 1 stone", "fill -4 -60 2 4 -59 2 stone", "fill -4 -60 3 4 -59 4 stone", "fill -4 -58 8 4 -56 12 stone_bricks", "fill -4 -60 15 4 -56 15 stone_bricks", "fill 2 -60 15 3 -59 15 air", "fill -3 -60 -9 -3 -58 -9 cobweb"}) server.runCommand(c);
		};
		build.run();
		server.runCommand("tp @a 0 -54 -2 0 90");
		java.util.List<String> who = new java.util.ArrayList<>();
		for (Kind k : Kind.values()) if (k.habitat == Kind.Habitat.GROUND && k.tier != Kind.Tier.COLOSSAL) who.add(k.id());
		for (dev.center.arachnophobia.Critter.Species sp : dev.center.arachnophobia.Critter.Species.values()) if (sp.hostile && !sp.flies) who.add(sp.id());
		who.removeAll(java.util.List.of("lantern", "mimic", "emperor", "reaper", "hive", "skullback", "abyss", "spiderling", "widow", "jumper", "ant", "ember", "pustule", "thousand", "broodmother", "bonehound", "cocooned", "emberling", "riftwalker", "gnawer", "gravewarden", "chitinknight", "puppeteer"));
		for (String id : who) {
			clear(server); build.run();
			server.runCommand("summon villager 0.5 -60 19.5 {NoAI:1b,Invulnerable:1b,Silent:1b}");
			server.runCommand("summon " + Arachnophobia.ID + ":" + id + " 0.5 -60 -17.5 {PersistenceRequired:1b}");
			int took = -1; double best = 99; String stuck = "";
			for (int t = 0; t < 400 && took < 0; t += 5) {
				double z = server.computeOnServer(s -> { net.minecraft.entity.mob.MobEntity m = null; net.minecraft.entity.LivingEntity v = null; for (Entity e : s.getOverworld().iterateEntities()) { if (e instanceof net.minecraft.entity.passive.VillagerEntity w) v = w; else if (e instanceof net.minecraft.entity.mob.MobEntity q) m = q; } if (m == null || v == null) return 999.0; if (m.getTarget() != v) m.setTarget(v); return m.isInAttackRange(v) ? 0 : m.distanceTo(v) - m.getWidth() * .5; });
				if (z < best) best = z;
				if (z < 2.6) took = t;
				context.waitTicks(5);
			}
			String at = server.computeOnServer(s -> { for (Entity e : s.getOverworld().iterateEntities()) if (e instanceof net.minecraft.entity.mob.MobEntity q && !(e instanceof net.minecraft.entity.passive.VillagerEntity)) return String.format(Locale.ROOT, "%.1f %.1f %.1f", q.getX(), q.getY(), q.getZ()); return "gone"; });
			System.out.println(String.format(Locale.ROOT, "[Arachnophobia] course %s: %s closest %.1f at %s", id, took < 0 ? "NOT reached" : took + " ticks", best, at));
		}
		clear(server); server.runCommand("fill -5 -60 -20 5 -55 22 air");
	}

	private static void real(ClientGameTestContext context, TestSingleplayerContext game) {
		TestServerContext server = game.getServer();
		context.runOnClient(c -> { c.options.getViewDistance().setValue(5); c.options.getSimulationDistance().setValue(5); });
		setup(context, server);
		if (want("gen")) { // milliseconds per fresh chunk, ours against vanilla
			Object[][] places = {{World.OVERWORLD, net.minecraft.world.biome.BiomeKeys.PLAINS}, {World.OVERWORLD, net.minecraft.world.biome.BiomeKeys.DARK_FOREST}, {World.OVERWORLD, WorldGen.WEBBED_FOREST}, {World.OVERWORLD, net.minecraft.world.biome.BiomeKeys.LUSH_CAVES}, {World.OVERWORLD, WorldGen.SILK_CAVES}, {World.NETHER, net.minecraft.world.biome.BiomeKeys.NETHER_WASTES}, {World.NETHER, WorldGen.EMBER_NEST}, {World.END, WorldGen.CRYSTAL_WEB}, {Arachnophobia.UNDERGROWTH, WorldGen.biome("blade_sea")}, {Arachnophobia.UNDERGROWTH, WorldGen.biome("pollen_meadow")}, {Arachnophobia.CINDER_WILDS, WorldGen.biome("ash_barrens")}, {Arachnophobia.WEB_WORLD, WorldGen.biome("web_hollows")}, {Arachnophobia.WEB_WORLD, WorldGen.biome("venom_marsh")}};
			for (Object[] q : places) {
				@SuppressWarnings("unchecked") RegistryKey<World> dim = (RegistryKey<World>) q[0];
				@SuppressWarnings("unchecked") RegistryKey<Biome> key = (RegistryKey<Biome>) q[1];
				System.out.println("[Arachnophobia] gen " + key.getValue() + " " + server.computeOnServer(s -> {
					ServerWorld w = s.getWorld(dim);
					Pair<BlockPos, ?> p = w.locateBiome(e -> e.matchesKey(key), new BlockPos(2600, 20, 2600), 3200, 32, 32);
					if (p == null) return "not found";
					int cx = p.getFirst().getX() >> 4, cz = p.getFirst().getZ() >> 4;
					w.getChunk(cx, cz);
					long t0 = System.nanoTime();
					for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) w.getChunk(cx + x, cz + z);
					return (System.nanoTime() - t0) / 1000000 / 48 + " ms per chunk";
				}));
			}
		}
		if (want("world")) {
			for (RegistryKey<Biome> b : Lists.newArrayList(WorldGen.SILK_CAVES, WorldGen.WEBBED_FOREST)) biome(context, server, game, World.OVERWORLD, b, "overworld_" + b.getValue().getPath());
			biome(context, server, game, World.NETHER, WorldGen.EMBER_NEST, "nether_ember_nest");
			biome(context, server, game, World.END, WorldGen.CRYSTAL_WEB, "end_crystal_web");
			for (String b : new String[] {"web_hollows", "bone_fields", "venom_marsh", "crystal_depths"}) biome(context, server, game, Arachnophobia.WEB_WORLD, WorldGen.biome(b), "web_" + b);
			String[][] lairs = {{"catacombs", "overworld"}, {"web_catacombs", Arachnophobia.ID + ":web_world"}, {"sleeper_hall", Arachnophobia.ID + ":web_world"}, {"bone_catacombs", Arachnophobia.ID + ":web_world"}, {"mire_catacombs", Arachnophobia.ID + ":web_world"}, {"crystal_catacombs", Arachnophobia.ID + ":web_world"}, {"ember_catacombs", "the_nether"}, {"end_catacombs", "the_end"}};
			for (String[] l : lairs) lair(context, server, game, l[0], l[1]);
		}
		if (want("tourfix")) {
			context.runOnClient(c -> c.options.getViewDistance().setValue(8));
			server.runCommand("effect give @a night_vision 9999 0 true");
			biome(context, server, game, World.OVERWORLD, WorldGen.WEBBED_FOREST, "f0"); pan(context, "w00_webbed_forest", 80, 60);
			biome(context, server, game, World.OVERWORLD, WorldGen.SILK_CAVES, "f1"); pan(context, "w01_silk_caves", 80, 60);
			biome(context, server, game, Arachnophobia.WEB_WORLD, WorldGen.biome("venom_marsh"), "f2"); pan(context, "w06_venom_marsh", 80, 60);
			biome(context, server, game, Arachnophobia.CINDER_WILDS, WorldGen.biome("rot_thicket"), "f3"); pan(context, "w10_rot_thicket", 80, 60);
		}
		if (want("tourworld") || want("newland") || want("grass")) tourWorld(context, server, game);
		if (want("tourapart")) apart(server); if (want("tourdepths")) depths(context, server, game); if (want("vast")) vast(context, server, game); if (want("alive")) alive(context, server, game); if (want("lands")) lands(context, server, game);
		if (want("wilds")) {
			context.runOnClient(c -> c.options.getViewDistance().setValue(8));
			for (String b : new String[] {"smoulder_canopy", "ash_barrens", "rot_thicket", "shard_heath"}) biome(context, server, game, Arachnophobia.CINDER_WILDS, WorldGen.biome(b), "wilds_" + b);
			for (String l : new String[] {"tree", "tower", "hill", "maze"}) {
				BlockPos at = server.computeOnServer(s -> { ServerWorld w = s.getWorld(Arachnophobia.CINDER_WILDS); var e = s.getRegistryManager().getOrThrow(net.minecraft.registry.RegistryKeys.STRUCTURE).getEntry(Arachnophobia.id("wilds_" + l)).orElseThrow(); var f = w.getChunkManager().getChunkGenerator().locateStructure(w, net.minecraft.registry.entry.RegistryEntryList.of(e), new BlockPos(0, 80, 0), 60, false); return f == null ? null : f.getFirst(); });
				System.out.println("[Arachnophobia] landmark " + l + " at " + at);
				if (at == null) continue;
				int[] far = l.equals("tree") ? new int[] {44, 30} : l.equals("tower") ? new int[] {36, 22} : new int[] {30, 26};
				int y = server.computeOnServer(s -> { ServerWorld w = s.getWorld(Arachnophobia.CINDER_WILDS); w.getChunk(at.getX() + 40 >> 4, at.getZ() + 8 >> 4); return w.getChunkManager().getChunkGenerator().getHeightInGround(at.getX(), at.getZ(), net.minecraft.world.Heightmap.Type.OCEAN_FLOOR_WG, w, w.getChunkManager().getNoiseConfig()); });
				server.runCommand("execute in " + Arachnophobia.ID + ":cinder_wilds run tp @a " + (at.getX() + far[0]) + " " + (y + far[1]) + " " + (at.getZ() + 14) + " facing " + at.getX() + " " + (y + (l.equals("tree") ? 26 : l.equals("tower") ? 18 : 2)) + " " + at.getZ());
				context.waitTicks(80); settle(context, game); context.waitTicks(40);
				shot(context, "landmark_" + l);
				server.runCommand("execute in " + Arachnophobia.ID + ":cinder_wilds run tp @a " + at.getX() + " " + (y + (l.equals("tree") ? 37 : l.equals("tower") ? 34 : l.equals("hill") ? -2 : 2)) + " " + (at.getZ() + (l.equals("tree") ? 2 : 4)) + " 160 8");
				context.waitTicks(40);
				shot(context, "landmark_" + l + "_in");
			}
		}
		if (want("end")) {
			context.runOnClient(c -> c.options.getViewDistance().setValue(8));
			server.runCommand("effect give @a resistance 900 4 true");
			server.runCommand("execute in the_end run tp @a 20 80 -30 facing 0 70 0");
			context.waitTicks(120);
			settle(context, game);
			server.runCommand("gamemode survival @a");
			server.runCommand("effect give @a slow_falling 60 0 true");
			server.runCommand("execute in the_end run fill 18 76 -32 22 76 -28 obsidian");
			server.runCommand("execute in the_end run tp @a 20 77 -30 facing 0 70 0");
			context.waitTicks(60);
			String state = server.computeOnServer(s -> { ServerWorld end = s.getWorld(World.END); var d = end.getAliveEnderDragons(); if (d.isEmpty()) return "no dragon"; for (EnderDragonEntity e : d) e.setHealth(20); return "dragon ok"; });
			System.out.println("[Arachnophobia] end: " + state);
			context.waitTicks(8);
			film(context, "zzz_end", 524);
			shot(context, "end_after");
			System.out.println("[Arachnophobia] end result: " + server.computeOnServer(s -> { ServerWorld end = s.getWorld(World.END); int m = 0; for (Entity e : end.iterateEntities()) if (e instanceof dev.center.arachnophobia.SpiderMob q && q.kind == Kind.VOIDMOTHER) m++; return "mothers " + m + ", dragons " + end.getAliveEnderDragons().size() + ", killed " + end.getEnderDragonFight().hasPreviouslyKilled(); }));
			context.runOnClient(c -> c.options.hudHidden = false);
			server.runCommand("effect give @a regeneration 900 9 true");
			for (int ph = 1; ph < 3; ph++) { // both later phases, in order
				int want = ph;
				server.runOnServer(s -> { ServerWorld end = s.getWorld(World.END); for (Entity e : end.iterateEntities()) if (e instanceof dev.center.arachnophobia.SpiderMob q && q.kind == Kind.VOIDMOTHER) { q.setHealth(q.getMaxHealth() * (want == 1 ? .6f : .3f)); q.setTarget(s.getPlayerManager().getPlayerList().getFirst()); } });
				for (int i = 0; i < 200; i++) {
					if (i % 40 == 0) server.runCommand("execute in the_end as @e[type=" + Arachnophobia.ID + ":voidmother,limit=1] at @s rotated ~ 0 positioned ^ ^ ^21 run spreadplayers ~ ~ 0 2 false @p");
					if (i % 40 == 1) server.runCommand("execute in the_end as @p at @s run tp @s ~ ~ ~ facing entity @e[type=" + Arachnophobia.ID + ":voidmother,limit=1] eyes");
					context.waitTick();
					frames(context, "zzzz_phase" + ph, 3);
					if (i % 60 == 59) shot(context, "phase" + ph + "_" + i);
				}
			}
		}
	}

	private static dev.center.arachnophobia.Net.Key eye(int t, double x, double y, double z, double lx, double ly, double lz, float fov) { return new dev.center.arachnophobia.Net.Key(t, x, y, z, lx, ly, lz, 0, fov, 0); }
	private static void camera(ClientGameTestContext context, int focus, dev.center.arachnophobia.Net.Key... keys) { context.runOnClient(c -> { Cinema.tour = true; Cinema.play(java.util.List.of(keys), focus); }); }

	/** Everybody walks past the camera towards a target nobody sees, and strikes. */
	private static void tourMobs(ClientGameTestContext context, TestServerContext server) {
		clear(server);
		server.runCommand("time set 2200");
		server.runCommand("fill -30 -61 -30 30 -61 30 " + Arachnophobia.ID + ":web_grass");
		for (String f : new String[] {"gloam_tree -13 -60 -13", "bone_tree 12 -60 -15", "gloam_tree 17 -60 4", "ember_tree -18 -60 5", "rot_tree 2 -60 -20", "shard_tree -7 -60 -19", "flora_forest 9 -60 -9", "flora_forest -9 -60 -8"}) server.runCommand("place feature " + Arachnophobia.ID + ":" + f);
		server.runCommand("fill -1 -60 -1 1 -60 1 " + Arachnophobia.ID + ":silkstone_bricks"); // one step up, one step down on everybody's way
		int n = 0, all = Kind.values().length + dev.center.arachnophobia.Critter.Species.values().length;
		boolean horde = SCENES.contains("horde"); int first = dev.center.arachnophobia.Critter.Species.PANTHER.ordinal(), many = dev.center.arachnophobia.Critter.Species.values().length - first;
		if (horde) { for (dev.center.arachnophobia.Critter.Species sp : dev.center.arachnophobia.Critter.Species.values()) { int k = sp.ordinal() - first; if (k >= 0 && mine("horde", k, many)) walk(context, server, String.format(Locale.ROOT, "n%03d_%s", k, sp.id()), sp.id(), sp.width, sp.height, sp.flies, sp.mini ? 64 : 40); } return; }
		if (SCENES.contains("kinds")) { int from = Kind.SHELLSPIDER.ordinal(), of = Kind.values().length - from; for (Kind k : Kind.values()) { int i = k.ordinal() - from; if (i >= 0 && mine("kinds", i, of)) walk(context, server, String.format(Locale.ROOT, "k%03d_%s", i, k.id()), k.id(), k.width, k.height, k.habitat != Kind.Habitat.GROUND, k.boss ? 70 : 46); } return; }
		if (SCENES.contains("combat")) { combat(context, server); return; }
		if (SCENES.contains("flesh")) { int from = dev.center.arachnophobia.Critter.Species.ROTCOW.ordinal(), of = dev.center.arachnophobia.Critter.Species.values().length - from; for (dev.center.arachnophobia.Critter.Species sp : dev.center.arachnophobia.Critter.Species.values()) { int i = sp.ordinal() - from; if (i >= 0 && mine("flesh", i, of)) walk(context, server, String.format(Locale.ROOT, "h%03d_%s", i, sp.id()), sp.id(), sp.width, sp.height, sp.flies, sp.mini ? 110 : 50); } return; }
		if (SCENES.contains("wings")) { int from = dev.center.arachnophobia.Critter.Species.MONARCH.ordinal(), of = dev.center.arachnophobia.Critter.Species.values().length - from; for (dev.center.arachnophobia.Critter.Species sp : dev.center.arachnophobia.Critter.Species.values()) { int i = sp.ordinal() - from; if (i >= 0 && mine("wings", i, of)) walk(context, server, String.format(Locale.ROOT, "g%03d_%s", i, sp.id()), sp.id(), sp.width, sp.height, sp.flies, sp.mini ? 90 : 44); } return; }
		if (SCENES.contains("blocky")) { int i = 0; for (dev.center.arachnophobia.Critter.Species sp : dev.center.arachnophobia.Critter.Species.values()) if (sp.id().contains("spider") || sp.id().contains("silk") || sp.id().contains("weaver")) { if (i < 14) walk(context, server, String.format(Locale.ROOT, "b%03d_%s", i, sp.id()), sp.id(), sp.width, sp.height, sp.flies, 44); i++; } return; }
		for (Kind k : Kind.values()) if (!mine("tourmobs", n, all)) n++; else walk(context, server, String.format(Locale.ROOT, "m%03d_%s", n++, k.id()), k.id(), k.width, k.height, k.habitat != Kind.Habitat.GROUND, k.tier == Kind.Tier.COLOSSAL ? 70 : k.boss ? 60 : 46);
		for (dev.center.arachnophobia.Critter.Species sp : dev.center.arachnophobia.Critter.Species.values()) if (!mine("tourmobs", n, all)) n++; else walk(context, server, String.format(Locale.ROOT, "m%03d_%s", n++, sp.id()), sp.id(), sp.width, sp.height, sp.flies, sp.mini ? 60 : 44);
	}
	/** Legs come off, then the whole thing does; the second half of the list is sick. */
	private static void combat(ClientGameTestContext context, TestServerContext server) {
		String[] who = {"tarantula", "wolfspider", "crystal", "albino", "ember", "blood_spider", "titan_spider", "frost_spider", "panther", "crystalman", "wraith", "splitjaw", "bonesteed", "antqueen", "mawking", "!moonstag", "!direwolf", "!tarantula", "!silkworm", "!gutwalker", "!cultist", "!mammoth"};
		for (int n = 0; n < who.length; n++) {
			if (!mine("combat", n, who.length)) continue;
			boolean sick = who[n].startsWith("!"); String id = sick ? who[n].substring(1) : who[n]; clear(server); server.runCommand("fill -12 -60 -14 12 -57 14 air");
			server.runCommand(String.format(Locale.ROOT, "summon %s:%s 0.5 -60 0.5 {PersistenceRequired:1b,Rotation:[30f,0f],NoAI:%db}", Arachnophobia.ID, id, sick ? 0 : 1));
			int e = server.computeOnServer(s -> { for (Entity q : s.getOverworld().iterateEntities()) if (net.minecraft.registry.Registries.ENTITY_TYPE.getId(q.getType()).getPath().equals(id)) { if (sick && q instanceof dev.center.arachnophobia.Plague.Host h) h.sicken(); return q.getId(); } return -1; });
			double[] box = server.computeOnServer(s -> { Entity q = s.getOverworld().getEntityById(e); return q == null ? new double[] {1, 1} : new double[] {q.getWidth(), q.getHeight()}; });
			double size = Math.max(box[0], box[1] * .8), far = 2.2 + size * 1.7; context.waitTicks(6);
			camera(context, -1, eye(0, .5 + far * .7, -60 + .8 + box[1], .5 - far, .5, -60 + box[1] * .45, .5, 60), eye(150, .5 + far, -60 + 1 + box[1], .5 - far * .3, .5, -60 + box[1] * .35, .5, 60));
			for (int i = 0; i < 130; i++) {
				int t = i; if (!sick && (i == 12 || i == 24 || i == 36 || i == 70) || sick && i == 70) server.runOnServer(s -> {
					if (!(s.getOverworld().getEntityById(e) instanceof net.minecraft.entity.mob.MobEntity m)) return;
					if (t == 70) { m.kill(s.getOverworld()); return; }
					if (m instanceof dev.center.arachnophobia.Combat.Limbed l && l.pairs() != null) dev.center.arachnophobia.Combat.sever(m, s.getOverworld(), l, t == 12 ? 1 + 2 * l.arms() : t == 24 ? 2 * (l.pairs().length - 1) + 1 : 2 * (l.pairs().length - 2), false);
				});
				context.waitTick(); frames(context, String.format(Locale.ROOT, "c%02d_%s%s", n, sick ? "sick_" : "", id), 3);
			}
		}
		context.runOnClient(c -> { Cinema.stop(); Cinema.tour = false; });
	}
	private static void walk(ClientGameTestContext context, TestServerContext server, String film, String id, double w, double h, boolean floats, int ticks) {
		clear(server);
		server.runCommand("fill -12 -60 -14 12 -57 14 air");
		double size = Math.max(w, h * .8) * (w < 1.2 && h < 1.2 ? .55 : 1), from = -(4 + size * 1.3), to = 3.5 + size * .9;
		boolean still = id.equals("diver") || id.equals("leviathan");
		server.runCommand(String.format(Locale.ROOT, "summon villager 0.5 -60 %.1f {NoAI:1b,Invulnerable:1b,Silent:1b,active_effects:[{id:'minecraft:invisibility',duration:99999,show_particles:0b}]}", to));
		server.runCommand(String.format(Locale.ROOT, "summon %s:%s 0.5 %.1f %.1f {PersistenceRequired:1b,Rotation:[0f,0f],NoAI:%db}", Arachnophobia.ID, id, floats && !still ? -58.4 : -60.0, still ? 0.5 : from, still ? 1 : 0));
		int e = server.computeOnServer(s -> { for (Entity q : s.getOverworld().iterateEntities()) if (net.minecraft.registry.Registries.ENTITY_TYPE.getId(q.getType()).getPath().equals(id)) return q.getId(); return -1; });
		double far = (size < .8 ? 1.5 : 2.6) + size * 2.0, up = -60 + 1.5 + h * .75;
		context.waitTicks(6);
		camera(context, e, eye(0, .5 + far, up, from * .35 + size, .5, -60 + h * .5, from, 50), eye(ticks + 4, .5 + far * .80, up - h * .1, to * .5 + size * .9, .5, -60 + h * .5, 0, 46));
		for (int i = 0; i < ticks; i++) {
			if (i % 5 == 0 && !still) server.runOnServer(s -> {
				net.minecraft.entity.mob.MobEntity m = null; net.minecraft.entity.LivingEntity v = null;
				for (Entity q : s.getOverworld().iterateEntities()) { if (q.getId() == e && q instanceof net.minecraft.entity.mob.MobEntity z) m = z; if (q instanceof net.minecraft.entity.passive.VillagerEntity z) v = z; }
				if (m == null || v == null) return;
				if (m instanceof dev.center.arachnophobia.Critter c && !c.species.hostile) m.getNavigation().startMovingTo(v, 1.0); else m.setTarget(v);
			});
			context.waitTick();
			frames(context, film, 3);
		}
		context.runOnClient(c -> { Cinema.stop(); Cinema.tour = false; });
	}

	/** All suits front and back, all weapons, then every boss at work. */
	private static void tourGear(ClientGameTestContext context, TestServerContext server) {
		clear(server);
		server.runCommand("time set 2200");
		server.runCommand("fill -30 -61 -30 40 -61 30 " + Arachnophobia.ID + ":silkstone_tiles");
		String[] suits = {"chitin", "royal", "silk", "bone", "ember", "crystal", "moon", "arachnite", "blood", "venom", "prism", "cinder", "void", "diver", "plague", "puppet", "wasp", "mother", "wolf", "gargoyle", "bride", "lich", "headsman", "formic", "mantid", "scolo", "serpentine", "lunamoth"};
		if (mine("tourgear", 0, 3)) for (int side = 0; side < 2; side++) {
			clear(server);
			for (int i = 0; i < suits.length; i++) { String q = Arachnophobia.ID + ":" + suits[i]; server.runCommand(String.format(Locale.ROOT, "summon armor_stand %.1f -60 0.5 {Rotation:[%df,0f],ShowArms:1b,NoBasePlate:1b,Pose:{RightArm:[-20f,0f,8f],LeftArm:[-12f,0f,-8f]},ArmorItems:[{id:'%s_boots',count:1},{id:'%s_leggings',count:1},{id:'%s_chestplate',count:1},{id:'%s_helmet',count:1}]}", i * 1.7 - 14, side * 180, q, q, q, q)); }
			context.waitTicks(10);
			int t = side == 0 ? 400 : 200;
			camera(context, -1, eye(0, -15, -58.5, 3.7, -14, -59.0, .5, 48), eye(t + 4, 33, -58.5, 3.7, 32, -59.0, .5, 48));
			for (int i = 0; i < t; i++) { context.waitTick(); frames(context, side == 0 ? "g0_armour" : "g1_armour_back", 3); }
		}
		if (mine("tourgear", 0, 3)) {
		clear(server);
		server.runCommand("fill -20 -60 -2 40 -54 -2 " + Arachnophobia.ID + ":polished_silkstone");
		int n = 0;
		for (String w : dev.center.arachnophobia.Arsenal.WEAPONS.keySet()) { server.runCommand(String.format(Locale.ROOT, "summon item_display %.1f %.1f -0.9 {item:{id:'%s:%s',count:1},item_display:'gui',transformation:{left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],translation:[0f,0f,0f],scale:[1.35f,1.35f,1.35f]},brightness:{sky:15,block:15}}", n / 2 * 1.7 - 14, n % 2 == 0 ? -57.4 : -59.0, Arachnophobia.ID, w)); n++; }
		context.waitTicks(10);
		double end = n / 2 * 1.7 - 14;
		camera(context, -1, eye(0, -14, -58.2, 3.6, -13.5, -58.2, -1, 48), eye(184, end, -58.2, 3.6, end - .5, -58.2, -1, 48));
		for (int i = 0; i < 180; i++) { context.waitTick(); frames(context, "g2_weapons", 3); }
		context.runOnClient(c -> Cinema.stop());
		clear(server);
		server.runCommand("fill -20 -60 -2 40 -54 -2 air");
		}
		server.runCommand("time set 13300");
		int b = 0;
		java.util.List<Object[]> bosses = new java.util.ArrayList<>();
		for (Kind k : Kind.values()) if (k.boss && k != Kind.LEVIATHAN) bosses.add(new Object[] {k.id(), (double) k.width, (double) k.height});
		for (dev.center.arachnophobia.Critter.Species sp : dev.center.arachnophobia.Critter.Species.values()) if (sp.mini) bosses.add(new Object[] {sp.id(), (double) sp.width, (double) sp.height});
		for (Object[] q : bosses) {
			if (!mine("tourgear", 1 + b * 2 / bosses.size(), 3)) { b++; continue; }
			String id = (String) q[0]; double w = (double) q[1], h = (double) q[2], size = Math.max(w, h * .8), r = 5 + size * 1.9;
			clear(server);
			server.runCommand("summon iron_golem 0.5 -60 " + String.format(Locale.ROOT, "%.1f", 4 + w) + " {NoAI:1b,Invulnerable:1b,PersistenceRequired:1b}");
			server.runCommand(String.format(Locale.ROOT, "summon %s:%s 0.5 -60 %.1f {PersistenceRequired:1b,Rotation:[0f,0f]}", Arachnophobia.ID, id, -2 - w));
			context.waitTicks(4);
			int ticks = 96;
			camera(context, -1, eye(0, .5 + r, -59 + h * .8, r * .5, .5, -60 + h * .55, 0, 54), eye(ticks / 2, .5 + r * .75, -59 + h * .6, r * .85, .5, -60 + h * .5, 0, 52), eye(ticks + 4, .5 + r * .1, -59 + h * .5, r * 1.15, .5, -60 + h * .5, 0, 50));
			for (int i = 0; i < ticks; i++) {
				if (i % 5 == 0) server.runOnServer(s -> { net.minecraft.entity.mob.MobEntity m = null; net.minecraft.entity.LivingEntity v = null; for (Entity x : s.getOverworld().iterateEntities()) { if (x instanceof net.minecraft.entity.passive.IronGolemEntity g) v = g; else if (net.minecraft.registry.Registries.ENTITY_TYPE.getId(x.getType()).getPath().equals(id) && x instanceof net.minecraft.entity.mob.MobEntity z) m = z; } if (m != null && v != null) m.setTarget(v); });
				context.waitTick(); frames(context, String.format(Locale.ROOT, "h%02d_%s", b, id), 3);
			}
			context.runOnClient(c -> Cinema.stop());
			b++;
		}
		context.runOnClient(c -> Cinema.tour = false);
	}

	/** Slow turn on the spot, a little forward if there is room. */
	private static void pan(ClientGameTestContext context, String film, int ticks, double degrees) {
		context.runOnClient(c -> {
			net.minecraft.util.math.Vec3d o = c.player.getEyePos();
			double yaw = Math.toRadians(c.player.getYaw()), pitch = Math.toRadians(c.player.getPitch()), step = 0;
			net.minecraft.util.math.Vec3d f = new net.minecraft.util.math.Vec3d(-Math.sin(yaw), 0, Math.cos(yaw));
			while (step < 7 && c.world.getBlockState(BlockPos.ofFloored(o.add(f.multiply(step + 1.5)))).getCollisionShape(c.world, BlockPos.ofFloored(o.add(f.multiply(step + 1.5)))).isEmpty()) step += .5;
			java.util.List<dev.center.arachnophobia.Net.Key> keys = new java.util.ArrayList<>();
			for (int i = 0; i <= 4; i++) { double u = i / 4.0, a = yaw + Math.toRadians(degrees) * (u - .5); net.minecraft.util.math.Vec3d p = o.add(f.multiply(step * u)); keys.add(eye((int) (u * (ticks + 4)), p.x, p.y, p.z, p.x - Math.sin(a) * 12, p.y - Math.sin(pitch) * 12 + 1, p.z + Math.cos(a) * 12, 66)); }
			Cinema.tour = true; Cinema.play(keys, -1);
		});
		for (int i = 0; i < ticks; i++) { context.waitTick(); frames(context, film, 3); }
		context.runOnClient(c -> { Cinema.stop(); Cinema.tour = false; });
	}
	private static void tourWorld(ClientGameTestContext context, TestServerContext server, TestSingleplayerContext game) {
		context.runOnClient(c -> c.options.getViewDistance().setValue(8));
		server.runCommand("time set 5000");
		Object[][] all = {{World.OVERWORLD, "webbed_forest"}, {World.OVERWORLD, "silk_caves"}, {World.NETHER, "ember_nest"}, {World.END, "crystal_web"}, {Arachnophobia.WEB_WORLD, "web_hollows"}, {Arachnophobia.WEB_WORLD, "bone_fields"}, {Arachnophobia.WEB_WORLD, "venom_marsh"}, {Arachnophobia.WEB_WORLD, "crystal_depths"},
				{Arachnophobia.CINDER_WILDS, "smoulder_canopy"}, {Arachnophobia.CINDER_WILDS, "ash_barrens"}, {Arachnophobia.CINDER_WILDS, "rot_thicket"}, {Arachnophobia.CINDER_WILDS, "shard_heath"}};
		boolean grass = SCENES.contains("grass"), lands = grass || SCENES.contains("newland"); String key = grass ? "grass" : lands ? "newland" : "tourworld"; int all_ = lands ? 8 : 18;
		if (lands) all = new Object[][] {{Arachnophobia.WEB_WORLD, "blood_garden"}, {Arachnophobia.WEB_WORLD, "frozen_silk"}, {Arachnophobia.WEB_WORLD, "amber_combs"}, {Arachnophobia.WEB_WORLD, "sunken_graves"}, {Arachnophobia.CINDER_WILDS, "moon_steppe"}, {Arachnophobia.CINDER_WILDS, "night_orchard"}, {Arachnophobia.CINDER_WILDS, "rust_canyons"}, {Arachnophobia.CINDER_WILDS, "spore_lowlands"}};
		if (grass) { String[] g = {"blade_sea", "anthill_steppe", "jade_grove", "scarlet_litter", "serpent_dunes", "pollen_meadow", "cap_forest", "amber_bog"}; all = new Object[8][]; for (int i = 0; i < 8; i++) all[i] = new Object[] {Arachnophobia.UNDERGROWTH, g[i]}; }
		int n = 0;
		for (Object[] q : all) {
			@SuppressWarnings("unchecked") RegistryKey<World> dim = (RegistryKey<World>) q[0];
			if (!mine(key, n, all_)) { n++; continue; }
			biome(context, server, game, dim, WorldGen.biome((String) q[1]), "t_" + q[1]);
			if (q[1].equals("silk_caves")) server.runCommand("effect give @a night_vision 60 0 true");
			context.waitTicks(q[1].equals("silk_caves") ? 20 : 90); // the fog glides in
			pan(context, String.format(Locale.ROOT, "w%02d_%s", n++, q[1]), 70, 60);
			server.runCommand("effect clear @a night_vision");
		}
		if (lands) return;
		if (mine("tourworld", 13, 18)) for (String l : new String[] {"tree", "tower", "hill", "maze"}) {
			BlockPos at = server.computeOnServer(s -> { ServerWorld w = s.getWorld(Arachnophobia.CINDER_WILDS); var e = s.getRegistryManager().getOrThrow(net.minecraft.registry.RegistryKeys.STRUCTURE).getEntry(Arachnophobia.id("wilds_" + l)).orElseThrow(); var f = w.getChunkManager().getChunkGenerator().locateStructure(w, net.minecraft.registry.entry.RegistryEntryList.of(e), new BlockPos(0, 80, 0), 60, false); return f == null ? null : f.getFirst(); });
			if (at == null) continue;
			int y = server.computeOnServer(s -> { ServerWorld w = s.getWorld(Arachnophobia.CINDER_WILDS); return w.getChunkManager().getChunkGenerator().getHeightInGround(at.getX(), at.getZ(), net.minecraft.world.Heightmap.Type.OCEAN_FLOOR_WG, w, w.getChunkManager().getNoiseConfig()); });
			double r = l.equals("tree") ? 46 : l.equals("tower") ? 36 : 32, up = l.equals("tree") ? 34 : l.equals("tower") ? 28 : 24, look = l.equals("tree") ? 26 : l.equals("tower") ? 18 : 2, x = at.getX() + .5, z = at.getZ() + .5;
			server.runCommand("execute in " + Arachnophobia.ID + ":cinder_wilds run tp @a " + at.getX() + " " + (y + 45) + " " + at.getZ());
			context.waitTicks(80); settle(context, game); context.waitTicks(30);
			java.util.List<dev.center.arachnophobia.Net.Key> keys = new java.util.ArrayList<>();
			for (int i = 0; i <= 6; i++) { double a = .4 + i * .2; keys.add(eye(i * 14, x + Math.cos(a) * r, y + up, z + Math.sin(a) * r, x, y + look, z, 60)); }
			camera(context, -1, keys.toArray(new dev.center.arachnophobia.Net.Key[0]));
			for (int i = 0; i < 80; i++) { context.waitTick(); frames(context, "x_" + l, 3); }
			context.runOnClient(c -> { Cinema.stop(); Cinema.tour = false; });
		}
		String[][] lairs = {{"catacombs", "overworld"}, {"web_catacombs", Arachnophobia.ID + ":web_world"}, {"sleeper_hall", Arachnophobia.ID + ":web_world"}, {"bone_catacombs", Arachnophobia.ID + ":web_world"}, {"mire_catacombs", Arachnophobia.ID + ":web_world"}, {"crystal_catacombs", Arachnophobia.ID + ":web_world"}, {"ember_catacombs", "the_nether"}, {"end_catacombs", "the_end"}};
		n = 0;
		if (mine("tourworld", 16, 18)) for (String[] l : lairs) { lair(context, server, game, l[0], l[1]); pan(context, "y" + n++ + "_" + l[0], 60, 80); }
	}

	/** Slow machines never finish the far chunks: take the picture anyway. */
	private static void settle(ClientGameTestContext context, TestSingleplayerContext game) { try { game.getClientWorld().waitForChunksRender(false, 1200); } catch (AssertionError e) { System.out.println("[Arachnophobia] chunks still loading"); } }

	private static void biome(ClientGameTestContext context, TestServerContext server, TestSingleplayerContext game, RegistryKey<World> dim, RegistryKey<Biome> key, String name) {
		BlockPos at = server.computeOnServer(s -> {
			ServerWorld w = s.getWorld(dim);
			Pair<BlockPos, ?> p = w.locateBiome(e -> e.matchesKey(key), new BlockPos(dim == World.END ? 1400 : 0, 20, 0), 6400, 32, 32);
			if (p == null) return null;
			BlockPos o = p.getFirst();
			boolean cave = dim != World.END && dim != Arachnophobia.CINDER_WILDS && dim != Arachnophobia.UNDERGROWTH && !key.equals(WorldGen.WEBBED_FOREST);
			w.getChunk(o);
			if (key.equals(WorldGen.WEBBED_FOREST)) for (int k = 0; k < 36; k++) { // dry land with trees
				int x = o.getX() + (k % 6 - 3) * 40, z = o.getZ() + (k / 6 - 3) * 40;
				if (w.getChunkManager().getChunkGenerator().getHeightInGround(x, z, net.minecraft.world.Heightmap.Type.OCEAN_FLOOR_WG, w, w.getChunkManager().getNoiseConfig()) < 66) continue;
				int y = w.getChunk(x >> 4, z >> 4).sampleHeightmap(net.minecraft.world.Heightmap.Type.OCEAN_FLOOR, x & 15, z & 15) + 1;
				while (y > 60 && !w.getBlockState(new BlockPos(x, y - 1, z)).isIn(net.minecraft.registry.tag.BlockTags.DIRT)) y--;
				y++;
				if (w.getBiome(new BlockPos(x, y, z)).matchesKey(key)) return new BlockPos(x, y - 1, z);
			}
			if (!cave) return new BlockPos(o.getX(), w.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, o.getX(), o.getZ()) + 2, o.getZ());
			BlockPos best = null; int room = 0;
			for (int dx = -24; dx <= 24; dx += 4) for (int dz = -24; dz <= 24; dz += 4) for (int y = Math.max(w.getBottomY() + 6, o.getY() - 40); y < o.getY() + 60 && y < 118; y += 3) {
				BlockPos q = new BlockPos(o.getX() + dx, y, o.getZ() + dz);
				if (!w.getBlockState(q).isAir() || !w.getBiome(q).matchesKey(key)) continue;
				int n = 0;
				for (int k = 1; k < 14; k++) { if (w.getBlockState(q.east(k)).isAir()) n++; if (w.getBlockState(q.west(k)).isAir()) n++; if (w.getBlockState(q.south(k)).isAir()) n += 2; if (k < 5 && w.getBlockState(q.down(k)).isAir()) n++; }
				if (n > room) { room = n; best = q; }
			}
			return best == null ? o : best;
		});
		System.out.println("[Arachnophobia] biome " + name + " at " + at);
		if (at == null) return;
		server.runCommand(String.format(Locale.ROOT, "execute in %s run tp @a %d.5 %d %d.5 0 %d", dim.getValue(), at.getX(), key.equals(WorldGen.WEBBED_FOREST) ? at.getY() + 12 : at.getY(), at.getZ(), key.equals(WorldGen.WEBBED_FOREST) ? 48 : 12));
		context.waitTicks(80);
		settle(context, game);
		for (int i = 0; i < 60 && !context.computeOnClient(c -> c.world.getChunkManager().isChunkLoaded(at.getX() >> 4, at.getZ() >> 4)); i++) context.waitTicks(20);
		settle(context, game);
		context.waitTicks(60);
		System.out.println("[Arachnophobia] standing " + context.computeOnClient(c -> c.player.getPos() + " pitch " + c.player.getPitch() + " " + c.world.getBiome(c.player.getBlockPos()).getIdAsString()));
		shot(context, name);
	}

	private static void lair(ClientGameTestContext context, TestServerContext server, TestSingleplayerContext game, String name, String dim) {
		int x = 3000 + name.length() * 160;
		server.runCommand("execute in " + dim + " run tp @a " + x + " 100 " + x);
		context.waitTicks(70);
		BlockPos arena = server.computeOnServer(s -> {
			ServerWorld w = s.getWorld(RegistryKey.of(net.minecraft.registry.RegistryKeys.WORLD, net.minecraft.util.Identifier.of(dim)));
			var structure = s.getRegistryManager().getOrThrow(net.minecraft.registry.RegistryKeys.STRUCTURE).get(Arachnophobia.id(name));
			for (int tries = 0; tries < 60; tries++) { // the real generator decides whether the place is good
				var chunk = new net.minecraft.util.math.ChunkPos((x >> 4) + tries % 8 - 4, (x >> 4) + tries / 8 - 4);
				var g = w.getChunkManager().getChunkGenerator();
				var start = structure.createStructureStart(s.getRegistryManager().getOrThrow(net.minecraft.registry.RegistryKeys.STRUCTURE).getEntry(structure), w.getRegistryKey(), s.getRegistryManager(), g, g.getBiomeSource(), w.getChunkManager().getNoiseConfig(), s.getStructureTemplateManager(), w.getSeed(), chunk, 0, w, b -> true);
				if (!start.hasChildren()) continue;
				var box = start.getBoundingBox();
				net.minecraft.util.math.ChunkPos.stream(new net.minecraft.util.math.ChunkPos(box.getMinX() >> 4, box.getMinZ() >> 4), new net.minecraft.util.math.ChunkPos(box.getMaxX() >> 4, box.getMaxZ() >> 4)).forEach(c -> { w.getChunk(c.x, c.z); start.place(w, w.getStructureAccessor(), g, w.getRandom(), new net.minecraft.util.math.BlockBox(c.getStartX(), w.getBottomY(), c.getStartZ(), c.getEndX(), w.getTopYInclusive(), c.getEndZ()), c); });
				return start.getChildren().getFirst().getBoundingBox().getCenter();
			}
			return null;
		});
		System.out.println("[Arachnophobia] lair " + name + " at " + arena);
		if (arena == null) return;
		server.runCommand("execute in " + dim + " run tp @a " + (arena.getX() + 10) + " " + (arena.getY() + 1) + " " + (arena.getZ() + 10) + " facing " + arena.getX() + " " + (arena.getY() - 5) + " " + arena.getZ());
		context.waitTicks(60);
		settle(context, game);
		context.waitTicks(40);
		shot(context, "lair_" + name);
		server.runCommand("execute in " + dim + " run tp @a " + arena.getX() + ".5 " + (arena.getY() - 4) + " " + (arena.getZ() + 22) + " 0 5");
		context.waitTicks(40);
		settle(context, game);
		context.waitTicks(20);
		shot(context, "lair_" + name + "_hall");
	}

	private static void summon(TestServerContext server, Kind kind, double x, double z, boolean frozen) {
		server.runCommand(String.format(Locale.ROOT, "summon %s:%s %.2f %d %.2f {PersistenceRequired:1b,NoAI:%db,Rotation:[0f,0f]}", Arachnophobia.ID, kind.id(), x, Y, z, frozen ? 1 : 0));
	}

	/** Discards instantly, a kill would leave the curling corpse in the next picture. */
	private static void clear(TestServerContext server) { server.runOnServer(s -> { for (Entity e : Lists.newArrayList(s.getOverworld().iterateEntities())) if (!(e instanceof PlayerEntity)) e.discard(); }); }
	private static void look(TestServerContext server, double x, double y, double z, double at) { server.runCommand(String.format(Locale.ROOT, "tp @a %.2f %.2f %.2f facing 0.5 %.2f 0.5", x, y, z, at)); }
	private static void shot(ClientGameTestContext context, String name) { context.takeScreenshot(name); }
}
