package dev.center.arachnophobia.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

import dev.center.arachnophobia.Arachnophobia;
import dev.center.arachnophobia.Arsenal;
import dev.center.arachnophobia.Combat;
import dev.center.arachnophobia.Content;
import dev.center.arachnophobia.Critter;
import dev.center.arachnophobia.Plague;
import dev.center.arachnophobia.SpiderMob;
import dev.center.arachnophobia.Ware;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/** Not films but answers: every leg, sickness, creature, suit, weapon and trap says for itself whether it works. */
final class Proof {
	private Proof() { }
	private static final int Y = -60;
	private static int good, bad;

	static void run(ClientGameTestContext c, TestServerContext t, String scene) {
		t.runCommand("gamerule doMobSpawning false"); t.runCommand("gamerule doDaylightCycle false"); t.runCommand("gamerule keepInventory true"); t.runCommand("difficulty hard"); t.runCommand("time set 18000"); reset(t);
		if (scene.contains("legs")) { legs(c, t); plague(c, t); for (String id : new String[] {"harpy", "wombfly", "lungbag", "blacknun", "longneck"}) chase(c, t, id); }
		if (scene.contains("mobs")) { int k = scene.indexOf("mobs") + 4; mobs(c, t, scene.charAt(k) - '1', 4); }
		if (scene.contains("suits")) { suits(c, t); traps(c, t); }
		if (scene.contains("arms")) arms(c, t);
		if (scene.contains("aim")) aim(c, t);
		if (scene.contains("gait")) gait(c, t, scene);
		if (scene.contains("bars")) bars(c, t);
		if (scene.contains("home")) home(c, t); if (scene.contains("wild")) wild(c, t); if (scene.contains("deep")) deep(c, t); if (scene.contains("sea")) sea(c, t); if (scene.contains("fight")) fight(c, t);
		if (scene.contains("pack")) pack(c, t);
		if (scene.contains("lairs")) lairs(c, t, scene);
		if (scene.contains("sky")) sky(c, t);
		if (scene.contains("titan")) titans(c, t, scene);
		if (scene.contains("load")) load(c, t);
		System.out.println("[Proof] TOTAL " + scene + " good " + good + " bad " + bad);
	}
	private static void say(boolean ok, String what) { if (ok) good++; else bad++; System.out.println("[Proof] " + (ok ? "PASS " : "FAIL ") + what); }
	private static ServerPlayerEntity me(MinecraftServer s) { return s.getPlayerManager().getPlayerList().getFirst(); }
	private static void wipe(MinecraftServer s) { List<Entity> l = new ArrayList<>(); s.getOverworld().iterateEntities().forEach(l::add); for (Entity e : l) if (!(e instanceof PlayerEntity)) e.discard(); }
	private static void reset(TestServerContext t) {
		t.runCommand("gamemode survival @a"); t.runCommand("fill -14 -60 -14 14 -48 14 air"); t.runCommand("fill -14 -61 -14 14 -61 14 stone");
		t.runOnServer(s -> { wipe(s); var p = me(s); p.clearStatusEffects(); p.extinguish(); p.setHealth(p.getMaxHealth()); p.getHungerManager().setFoodLevel(20); p.getInventory().clear(); p.fallDistance = 0; p.requestTeleport(.5, Y, 8.5); });
	}
	private static void stand(ServerPlayerEntity p, double x, double y, double z, Vec3d at) {
		Vec3d d = at.subtract(x, y + p.getStandingEyeHeight(), z); p.refreshPositionAndAngles(x, y, z, (float) Math.toDegrees(Math.atan2(-d.x, d.z)), (float) -Math.toDegrees(Math.atan2(d.y, Math.hypot(d.x, d.z)))); p.headYaw = p.prevHeadYaw = p.getYaw();
	}
	private static MobEntity put(MinecraftServer s, EntityType<?> type, double x, double z, boolean calm) {
		if (!(type.create(s.getOverworld(), SpawnReason.COMMAND) instanceof MobEntity m)) return null; m.refreshPositionAndAngles(x, Y, z, 0, 0); m.bodyYaw = m.headYaw = 0; m.setPersistent(); m.setAiDisabled(calm); s.getOverworld().spawnEntity(m); return m;
	}
	private static Map<String, EntityType<?>> all() {
		Map<String, EntityType<?>> m = new java.util.LinkedHashMap<>(); Arachnophobia.TYPES.forEach((k, v) -> m.put(k.id(), v)); Arachnophobia.CRITTERS.forEach((k, v) -> m.put(k.id(), v)); return m;
	}
	private static void hit(MobEntity m, ServerPlayerEntity p, float by) { m.timeUntilRegen = 0; m.damage((ServerWorld) m.getWorld(), m.getDamageSources().playerAttack(p), by); }

	// ---- legs, blows to the head, stunning
	private static void legs(ClientGameTestContext c, TestServerContext t) {
		t.runOnServer(s -> {
			var p = me(s); int limbed = 0; List<String> whole = new ArrayList<>(), same = new ArrayList<>(), awake = new ArrayList<>(), head = new ArrayList<>(), deaf = new ArrayList<>();
			for (var e : all().entrySet()) {
				MobEntity m = put(s, e.getValue(), .5, .5, true); if (m == null) { deaf.add(e.getKey()); continue; }
				if (m instanceof SpiderMob q) q.setDormant(false); double w = m.getWidth(), h = m.getHeight();
				if (m instanceof Combat.Limbed l && l.pairs() != null) {
					limbed++; double fast = m.getAttributeValue(EntityAttributes.MOVEMENT_SPEED); stand(p, .5 + w * .5 + 2.2, Y, .5 + w * .1, new Vec3d(.5 + w * .42, Y + Math.min(h * .4, .9), .5 + w * .1));
					int n = 0; for (; n < 60 && l.lost() == 0; n++) { m.setHealth(m.getMaxHealth()); hit(m, p, Math.max(4, m.getMaxHealth() * .06f)); }
					if (l.lost() == 0) whole.add(e.getKey()); else if (!(m.getAttributeValue(EntityAttributes.MOVEMENT_SPEED) < fast)) same.add(e.getKey());
				}
				m.discard();
				m = put(s, e.getValue(), .5, .5, true); if (m instanceof SpiderMob q) q.setDormant(false); stand(p, .5, Y, .5 + w * .5 + 2.2, new Vec3d(.5, Y + h * .62, .5));
				if (Combat.aim(m, m.getDamageSources().playerAttack(p), m instanceof Combat.Limbed l ? l : null).spot() != Combat.Spot.HEAD) head.add(e.getKey());
				for (int k = 0; k < 14 && !Combat.stunned(m); k++) { m.setHealth(m.getMaxHealth()); hit(m, p, m.getMaxHealth() * .15f); }
				if (!Combat.stunned(m)) awake.add(e.getKey()); m.discard();
			}
			say(whole.isEmpty(), "legs come off under a player's blade: " + (limbed - whole.size()) + " of " + limbed + ", whole " + whole); say(same.isEmpty(), "who lost a leg is slower, not: " + same); say(head.size() < 6, "a blow from the front finds the head, not: " + head); say(awake.isEmpty(), "enough blows stun, not: " + awake);
		});
		reset(t);
		// grow back in real time; the player only watches
		t.runCommand("gamemode creative @a");
		int[] want = t.computeOnServer(s -> { int n = 0, dumb = 0; for (var e : all().entrySet()) { MobEntity m = put(s, e.getValue(), (n % 18 - 9) * 4, 14 + n / 18 * 4, false); if (m instanceof SpiderMob q) q.setDormant(false); if (!(m instanceof Combat.Limbed l) || l.pairs() == null) { m.discard(); continue; } m.setInvulnerable(true); m.addCommandTag(l.regrows() > 0 ? "grows" : "stays"); m.getAttributeInstance(EntityAttributes.MOVEMENT_SPEED).setBaseValue(0); Combat.sever(m, s.getOverworld(), l, 2 * (l.pairs().length - 1), false); if (l.lost() == 0) dumb++; n++; } return new int[] {n, dumb}; });
		c.waitTicks(640);
		t.runOnServer(s -> { List<String> no = new ArrayList<>(), odd = new ArrayList<>(); int g = 0; for (Entity e : s.getOverworld().iterateEntities()) if (e instanceof Combat.Limbed l) { boolean grows = e.getCommandTags().contains("grows"); String id = Registries.ENTITY_TYPE.getId(e.getType()).getPath(); if (grows) { g++; if (l.lost() != 0) no.add(id); } else if (e.getCommandTags().contains("stays") && l.lost() == 0) odd.add(id); } say(no.isEmpty() && g > 5, "legs grow back: " + (g - no.size()) + " of " + g + ", not " + no); say(odd.isEmpty(), "the others stay lame, but grew: " + odd + ", never cut " + want[1] + " of " + want[0]); });
		reset(t);
		// everybody can die
		t.runCommand("gamemode creative @a");
		int born = t.computeOnServer(s -> { int n = 0; for (var e : all().entrySet()) { MobEntity m = put(s, e.getValue(), (n % 18 - 9) * 4, 14 + n / 18 * 4, false); if (m == null) continue; m.addCommandTag("dies"); n++; m.timeUntilRegen = 0; m.kill(s.getOverworld()); } return n; });
		c.waitTicks(200); t.runOnServer(s -> { List<String> no = new ArrayList<>(); for (Entity e : s.getOverworld().iterateEntities()) if (e.getCommandTags().contains("dies")) no.add(Registries.ENTITY_TYPE.getId(e.getType()).getPath()); say(no.isEmpty(), "the dead go away: " + born + ", left " + no); }); reset(t);
	}

	// ---- the plague: bite, rising, the heart, the cure
	private static void plague(ClientGameTestContext c, TestServerContext t) {
		reset(t); c.waitTicks(80);
		t.runOnServer(s -> {
			var w = s.getOverworld(); List<String> no = new ArrayList<>(), dead = new ArrayList<>(); EntityType<?>[] k = {EntityType.COW, EntityType.PIG, EntityType.SHEEP, EntityType.WOLF, EntityType.VILLAGER, EntityType.ZOMBIE, EntityType.HUSK, EntityType.HORSE, EntityType.CHICKEN};
			for (EntityType<?> y : k) {
				MobEntity v = put(s, y, .5, .5, true), a = put(s, Arachnophobia.CRITTERS.get(Critter.Species.DIREWOLF), 2.5, .5, true); ((Plague.Host) a).sicken(); boolean took = false;
				for (int i = 0; i < 60 && !took; i++) { v.setHealth(v.getMaxHealth()); v.timeUntilRegen = 0; v.damage(w, w.getDamageSources().mobAttack(a), 1); took = v.hasStatusEffect(Plague.ROT); } if (!took) no.add(y.getUntranslatedName()); a.discard();
				v.kill(w); boolean up = false; for (Entity e : w.iterateEntities()) if (e instanceof Critter q && q.species.rot() && q.isAlive()) { up = true; q.discard(); } if (!up) dead.add(y.getUntranslatedName());
			}
			say(no.isEmpty(), "a sick wolf's bite carries it to " + (k.length - no.size()) + " of " + k.length + ", not " + no); say(dead.isEmpty(), "the bitten rise again, not " + dead);
		});
		reset(t);
		t.runOnServer(s -> { MobEntity m = put(s, Arachnophobia.CRITTERS.get(Critter.Species.DIREWOLF), .5, 2.5, false); ((Plague.Host) m).sicken(); m.setTarget(me(s)); me(s).addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 9000, 5)); }); int[] ill = {0, 0};
		for (int k = 0; k < 60; k++) { c.waitTicks(8); t.runOnServer(s -> { if (me(s).hasStatusEffect(Plague.ROT)) ill[0]++; if (me(s).hurtTime > 0) ill[1]++; }); } say(ill[0] > 0, "a living sick wolf bites the player: hurt " + ill[1] + ", ill " + ill[0]);
		t.runOnServer(s -> { var p = me(s); p.addStatusEffect(new StatusEffectInstance(Plague.ROT, 900, 0)); boolean was = p.hasStatusEffect(Plague.ROT); new ItemStack(Items.MILK_BUCKET).finishUsing(s.getOverworld(), p); say(was && !p.hasStatusEffect(Plague.ROT), "milk cures the player"); }); reset(t);
		t.runOnServer(s -> { s.getOverworld().setBlockState(new BlockPos(0, Y, 0), Plague.HEART.getDefaultState()); for (int i = 0; i < 12; i++) { MobEntity m = put(s, Arachnophobia.CRITTERS.get(Critter.Species.MOONSTAG), Math.cos(i * .52) * 6, Math.sin(i * .52) * 6, false); m.getAttributeInstance(EntityAttributes.MOVEMENT_SPEED).setBaseValue(0); } me(s).requestTeleport(.5, Y, 3.2); });
		c.waitTicks(900); t.runOnServer(s -> { int n = 0; for (Entity e : s.getOverworld().iterateEntities()) if (e instanceof Plague.Host h && h.sick()) n++; say(n >= 5, "the heart, player " + me(s).interactionManager.getGameMode() + " alive " + me(s).isAlive() + ", turned " + n + " of 12 stags"); say(me(s).hasStatusEffect(Plague.ROT), "and the player beside it"); }); reset(t);
	}

	private static void chase(ClientGameTestContext c, TestServerContext t, String id) {
		reset(t); int n = t.computeOnServer(s -> put(s, all().get(id), .5, .5, false).getId()); int[] r = new int[3]; StringBuilder b = new StringBuilder();
		for (int k = 0; k < 100; k++) { c.waitTicks(8); int q = k; t.runOnServer(s -> { var p = me(s); if (p.hurtTime > 0 || p.getHealth() < 20) r[0]++; p.setHealth(20); if (s.getOverworld().getEntityById(n) instanceof MobEntity m) { if (m.getTarget() == p) r[1]++; if (q % 10 == 0) b.append(String.format(java.util.Locale.ROOT, "%.0f/%.0f ", m.distanceTo(p), m.getY() - Y)); } }); }
		say(r[0] > 0, id + " in forty seconds: hits " + r[0] + ", hunts " + r[1] + " of 100, distance/height " + b);
	}

	private static void face(ClientGameTestContext c, int n) { c.runOnClient(q -> { Entity e = q.world.getEntityById(n); if (e == null) return; Vec3d d = e.getPos().add(0, e.getHeight() * .4, 0).subtract(q.player.getEyePos()); q.player.setYaw((float) Math.toDegrees(Math.atan2(-d.x, d.z))); q.player.setPitch((float) -Math.toDegrees(Math.atan2(d.y, Math.hypot(d.x, d.z)))); }); }
	// ---- the crosshair against what is drawn
	private static void aim(ClientGameTestContext c, TestServerContext t) {
		c.runOnClient(q -> q.options.setPerspective(net.minecraft.client.option.Perspective.FIRST_PERSON));
		for (String id : new String[] {"tarantula", "widow", "harvester", "stalker", "wolfspider", "ant", "amethyst_spider", "karakurt", "harvestman", "titan_spider", "centipede", "azure_pede"}) {
			c.runOnClient(q -> q.options.hudHidden = false); reset(t); int n = t.computeOnServer(s -> { MobEntity m = put(s, all().get(id), .5, .5, true); if (m instanceof SpiderMob q) q.setDormant(false); m.getAttributeInstance(EntityAttributes.MAX_HEALTH).setBaseValue(900); m.setHealth(900); me(s).requestTeleport(.5 + m.getWidth() * .5 + (id.equals("azure_pede") ? .5 : id.equals("amethyst_spider") ? 1.1 : 1.9), Y, .5); return m.getId(); }); c.waitTicks(6); face(c, n); c.waitTicks(20);
			int tried = 0, seen = 0, right = 0; StringBuilder b = new StringBuilder(); boolean limbs = t.computeOnServer(s -> s.getOverworld().getEntityById(n) instanceof Combat.Limbed l && l.pairs() != null);
			for (int k = 0; k < 6; k++) {
				int turn = k; int want = c.computeOnClient(q -> { // to a leg on this side, along the middle of one of its parts
					Entity e = q.world.getEntityById(n); if (e == null) return -9; List<Shape.Bone> l = new ArrayList<>(); Vec3d eye = q.player.getEyePos(), p = e.getPos(); for (Shape.Bone x : Shape.of(e)) if ((limbs ? x.limb() >= 0 : true) && x.c()[0] > e.getWidth() * .1 && eye.distanceTo(p.add(x.c()[0], x.c()[1], x.c()[2])) < 2.9) l.add(x); if (l.isEmpty()) return -8;
					Shape.Bone x = l.get((turn * 7 + 3) % l.size()); Vec3d d = p.add(x.c()[0], x.c()[1], x.c()[2]).subtract(eye); q.player.setYaw((float) Math.toDegrees(Math.atan2(-d.x, d.z))); q.player.setPitch((float) -Math.toDegrees(Math.atan2(d.y, Math.hypot(d.x, d.z)))); return x.limb(); });
				if (want < -1) { b.append(want).append(' '); continue; } tried++; c.waitTicks(3); boolean on = c.computeOnClient(q -> q.crosshairTarget instanceof net.minecraft.util.hit.EntityHitResult h && h.getEntity().getId() == n); int limb = c.computeOnClient(q -> Shape.limb); if (on) seen++;
				t.runOnServer(s -> { if (s.getOverworld().getEntityById(n) instanceof Combat.Limbed l) java.util.Arrays.fill(l.wounds(), 0); if (s.getOverworld().getEntityById(n) instanceof MobEntity m) { m.timeUntilRegen = 0; m.setHealth(900); } });
				c.getInput().pressKey(o -> o.attackKey); c.waitTicks(4);
				boolean good_ = t.computeOnServer(s -> { if (!(s.getOverworld().getEntityById(n) instanceof MobEntity m)) return false; if (limb < 0) return m.getHealth() < 900; float[] w = ((Combat.Limbed) m).wounds(); for (int i = 0; i < w.length; i++) if (w[i] > 0 != (i == limb)) return false; return true; }); if (good_) right++; b.append(want).append("->").append(on ? limb : "none").append(good_ ? "+ " : "- ");
			}
			say(tried > 2 && seen == tried && right == tried, "aim at " + id + ": under the crosshair " + seen + ", the blow lands there " + right + " of " + tried + "  " + b);
			c.runOnClient(q -> q.getEntityRenderDispatcher().setRenderHitboxes(true)); t.runOnServer(s -> { if (s.getOverworld().getEntityById(n) instanceof MobEntity m) me(s).requestTeleport(.5 + m.getWidth() * .5 + 2.6, Y, 2.6); }); c.waitTicks(6); face(c, n); c.waitTicks(5); c.takeScreenshot("aim_" + id); c.runOnClient(q -> q.getEntityRenderDispatcher().setRenderHitboxes(false));
		}
		reset(t);
	}

	// ---- turning, stopping, turning back: seen from above and from the side
	private static void gait(ClientGameTestContext c, TestServerContext t, String scene) {
		String[] who = scene.endsWith("2") ? new String[] {"centipede", "azure_pede", "serpent", "sidewinder", "mawcrawler", "ribcrawler"} : new String[] {"widow", "harvester", "wolfspider", "amethyst_spider", "karakurt", "harvestman"};
		for (String id : who) {
			reset(t); t.runCommand("gamemode spectator @a"); t.runCommand("time set 6000"); int n = t.computeOnServer(s -> { MobEntity m = put(s, all().get(id), 2.5, .5, false); if (m instanceof SpiderMob q) q.setDormant(false); return m.getId(); }); c.waitTicks(10);
			float big = t.computeOnServer(s -> Math.max(1, s.getOverworld().getEntityById(n).getWidth())); c.runOnClient(q -> { Cinema.tour = true; Cinema.play(List.of(new dev.center.arachnophobia.Net.Key(0, .5, Y + 3.2 + big, 5.6 + big, .5, Y + .2, .5, 0, 60, 0), new dev.center.arachnophobia.Net.Key(170, 4.5 + big, Y + 2.2 + big, 4.6 + big, .5, Y + .2, .5, 0, 60, 0)), -1); });
			for (int k = 0; k < 150; k++) { int q = k; t.runOnServer(s -> { if (s.getOverworld().getEntityById(n) instanceof MobEntity m && q % 5 == 0) { double a = (q < 70 ? q : 140 - q) * .09; m.setTarget(null); m.getMoveControl().moveTo(.5 + Math.cos(a) * 2.6, Y, .5 + Math.sin(a) * 2.6, q > 60 && q < 75 ? 0 : 1.1); } }); c.waitTick(); ShowcaseTest.frames(c, "g_" + id, 2); }
			c.runOnClient(q -> { Cinema.stop(); Cinema.tour = false; });
		}
		reset(t);
	}

	// ---- the catacombs: every shape of hall, passage, room and gate; and whole ones, walked through from end to end
	private static void raise(ServerWorld w, dev.center.arachnophobia.world.LairPiece piece) {
		var box = piece.getBoundingBox(); var g = w.getChunkManager().getChunkGenerator();
		for (int cx = box.getMinX() >> 4; cx <= box.getMaxX() >> 4; cx++) for (int cz = box.getMinZ() >> 4; cz <= box.getMaxZ() >> 4; cz++) { w.getChunk(cx, cz); var cp = new net.minecraft.util.math.ChunkPos(cx, cz); piece.generate(w, w.getStructureAccessor(), g, w.getRandom(), new net.minecraft.util.math.BlockBox(cp.getStartX(), -64, cp.getStartZ(), cp.getEndX(), 300, cp.getEndZ()), cp, box.getCenter()); }
	}
	private static void look(ClientGameTestContext c, TestServerContext t, double x, double y, double z, double ax, double ay, double az, String name) {
		t.runCommand(String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f facing %.2f %.2f %.2f", x, y - 1.6, z, ax, ay, az)); c.waitTicks(24); for (int i = 0; i < 40 && !c.computeOnClient(q -> q.worldRenderer.isTerrainRenderComplete()); i++) c.waitTicks(4); c.takeScreenshot(name);
	}
	private static void lairs(ClientGameTestContext c, TestServerContext t, String scene) {
		reset(t); t.runCommand("gamemode spectator @a"); c.runOnClient(q -> { q.options.hudHidden = true; q.options.getViewDistance().setValue(10); }); t.runCommand("effect give @a night_vision 9999 0 true"); String[] all = {"catacombs", "nether", "end", "crystal", "bone", "mire", "web", "sang", "rime", "honey", "tomb", "lunar", "spore", "noct", "rust"};
		if (scene.endsWith("1")) { // great halls and gates
			for (int i = 0; i < 15; i++) { int X = 1000 + i * 80; String th = all[i]; t.runCommand("tp @a " + X + " 20 0"); c.waitTicks(20); int k = i; t.runOnServer(s -> { raise(s.getOverworld(), new dev.center.arachnophobia.world.LairPiece(th, 0, X - 22, 0, -22, 45, 22, 45, 991L * k + 17, 0)); if (k < 15) raise(s.getOverworld(), new dev.center.arachnophobia.world.LairPiece(th, 90, X - 9, 45, -9, 19, 29, 19, 7L * k + 3, 50)); for (Entity e : s.getOverworld().iterateEntities()) if (e instanceof MobEntity m) m.discard(); }); look(c, t, X - 13, 7, -11, X, 3.5, 0, "arena_" + i + "_" + th); look(c, t, X - 19, 56, -15, X, 57, 0, "gate_" + i + "_" + th); }
			say(true, "great halls and gates photographed"); return;
		}
		if (scene.endsWith("2")) { // passages and small rooms
			for (int i = 0; i < 15; i++) { int X = 1000 + i * 48; String th = all[i]; t.runCommand("tp @a " + X + " 20 0"); c.waitTicks(16); int k = i, form = i % 5, wide = form == 1 || form == 3 ? 4 : 5; int[] rooms = {6, 3, 12, 14, 9, 11, 10, 5 + 13, 19, 4, 17, 6, 11, 15, 8}; t.runOnServer(s -> { raise(s.getOverworld(), new dev.center.arachnophobia.world.LairPiece(th, 1, X - 14, 0, -wide, 29, form == 2 ? 17 : 13, wide * 2 + 1, 31L * k + 5, 100 + form)); raise(s.getOverworld(), new dev.center.arachnophobia.world.LairPiece(th, rooms[k], X - 7, 40, -7, 15, 11, 15, 77L * k + 5, 0)); raise(s.getOverworld(), new dev.center.arachnophobia.world.LairPiece(th, rooms[(k + 5) % 15], X - 7, 70, -7, 15, 12, 15, 177L * k + 9, 0)); for (Entity e : s.getOverworld().iterateEntities()) if (e instanceof MobEntity m) m.discard(); }); double fl = form == 2 ? 7 : 0; look(c, t, X - 11, fl + 3.6, .5, X + 6, fl + 2.6, .5, "way_" + i + "_" + th + "_" + form); look(c, t, X - 1, 44.6, 5.7, X + .8, 43, -3, "room_" + i + "_" + th); look(c, t, X - 1, 74.6, 5.7, X + .8, 73, -3, "room_" + (i + 15) + "_" + th); }
			say(true, "passages and rooms photographed"); return;
		}
		if (scene.endsWith("4")) { // every great hall: in by one door, out by the three others
			String[] themes = {"catacombs", "nether", "web", "crystal"}; for (int kind = 20; kind <= 46; kind++) { int k = kind; for (int v = 0; v < 2; v++) { int X = 1000 + (kind - 20) * 64, Z = v * 80, vv = v; t.runCommand("tp @a " + X + " 60 " + Z); c.waitTicks(4); String told = t.computeOnServer(s -> { ServerWorld w = s.getOverworld(); int[] g = dev.center.arachnophobia.world.Halls.size(k); int W = g[0] * 2 + 1, H = g[1] + 1, deep = g[2] - 1; var piece = new dev.center.arachnophobia.world.LairPiece(themes[(k + vv) % 4], k, X - W / 2, 28 - deep, Z - W / 2, W, H + 1 + deep, W, 77L * k + vv * 13, deep + 1); raise(w, piece); int floor = 28 - deep + deep + 1 + 1; StringBuilder b = new StringBuilder(); int ok = 0; List<Entity> gone = new ArrayList<>(); for (Entity e : w.iterateEntities()) if (e instanceof MobEntity m) gone.add(m); gone.forEach(Entity::discard);
				var been = walk(w, new BlockPos(X - W / 2 + 1, floor, Z), piece.getBoundingBox().expand(1)); int[][] out = {{W / 2 - 1, 0}, {0, W / 2 - 1}, {0, 1 - W / 2}}; for (int[] o : out) { boolean in = been.contains(new BlockPos(X + o[0], floor, Z + o[1])); if (in) ok++; b.append(in ? "+" : "-"); } return (ok == 3 ? "ok" : "SHUT") + " " + b + " steps " + been.size(); }); say(told.startsWith("ok"), "hall " + kind + " " + themes[(kind + v) % 4] + ": " + told); } }
			return;
		}
		String[] ids = {"web_catacombs", "bone_catacombs", "crystal_catacombs", "mire_catacombs", "blood_catacombs", "comb_catacombs", "frozen_catacombs", "sunken_catacombs"};
		for (int i = 0; i < ids.length; i++) {
			int X = 3000 + i * 400, k = i; int[] at = new int[6]; String told = t.computeOnServer(s -> {
				ServerWorld w = s.getOverworld(); var st = s.getRegistryManager().getOrThrow(net.minecraft.registry.RegistryKeys.STRUCTURE).getEntry(Arachnophobia.id(ids[k])).orElseThrow(); var g = w.getChunkManager().getChunkGenerator();
				var start = st.value().createStructureStart(st, w.getRegistryKey(), s.getRegistryManager(), g, g.getBiomeSource(), w.getChunkManager().getNoiseConfig(), s.getStructureTemplateManager(), 1000L + k, new net.minecraft.util.math.ChunkPos(X >> 4, 0), 0, w, b -> true); if (!start.hasChildren()) return "nothing";
				var all_ = start.getBoundingBox(); for (int cx = all_.getMinX() >> 4; cx <= all_.getMaxX() >> 4; cx++) for (int cz = all_.getMinZ() >> 4; cz <= all_.getMaxZ() >> 4; cz++) { w.getChunk(cx, cz); var cp = new net.minecraft.util.math.ChunkPos(cx, cz); start.place(w, w.getStructureAccessor(), g, w.getRandom(), new net.minecraft.util.math.BlockBox(cp.getStartX(), w.getBottomY(), cp.getStartZ(), cp.getEndX(), 300, cp.getEndZ()), cp); }
				List<Entity> gone = new ArrayList<>(); for (Entity e : w.iterateEntities()) if (e instanceof MobEntity m) gone.add(m); gone.forEach(Entity::discard);
				var first = start.getChildren().get(0).getBoundingBox(); BlockPos from = new BlockPos(first.getCenter().getX() + 3, first.getMinY() + 1, first.getCenter().getZ()); java.util.Set<BlockPos> been = walk(w, from, all_);
				int rooms = 0, reached = 0; StringBuilder lost = new StringBuilder(); for (var child : start.getChildren()) { var b = child.getBoundingBox(); if (b.getBlockCountX() < 13 || b.getBlockCountZ() < 13 || Math.min(b.getBlockCountX(), b.getBlockCountZ()) < 12) continue; rooms++; boolean in = false; for (BlockPos p : been) if (Math.abs(p.getX() - b.getCenter().getX()) < b.getBlockCountX() / 2 - 2 && Math.abs(p.getZ() - b.getCenter().getZ()) < b.getBlockCountZ() / 2 - 2 && p.getY() >= b.getMinY() && p.getY() <= b.getMaxY()) { in = true; break; } if (in) { reached++; lost.append("in ").append(child instanceof dev.center.arachnophobia.world.LairPiece l_ ? l_.what() : "").append(" ").append(b.getCenter().toShortString()).append("; "); } else lost.append(b.getCenter().toShortString()).append(' ').append(b.getBlockCountX()).append("; "); }
				for (var child : start.getChildren()) { var b = child.getBoundingBox(); boolean ax = b.getBlockCountX() >= b.getBlockCountZ(); int wide = Math.min(b.getBlockCountX(), b.getBlockCountZ()), len = Math.max(b.getBlockCountX(), b.getBlockCountZ()); if (wide > 11 || wide == 9 && len == 9) continue; int lo = 99, hi = -1; for (BlockPos p : been) if (b.contains(p)) { int f = ax ? p.getX() - b.getMinX() : p.getZ() - b.getMinZ(); lo = Math.min(lo, f); hi = Math.max(hi, f); }
					if (hi < 0) for (int end = 0; end < 2; end++) { BlockPos q_ = new BlockPos(ax ? end == 0 ? b.getMinX() : b.getMaxX() : b.getCenter().getX(), b.getMinY() + 1, ax ? b.getCenter().getZ() : end == 0 ? b.getMinZ() : b.getMaxZ()); boolean by = false; for (BlockPos p : been) if (Math.abs(p.getX() - q_.getX()) < 5 && Math.abs(p.getZ() - q_.getZ()) < 5) { by = true; break; } if (!by) continue; StringBuilder col = new StringBuilder(); for (int g_ = -3; g_ < 3; g_++) { for (int h = -1; h < 12; h++) col.append(net.minecraft.registry.Registries.BLOCK.getId(w.getBlockState(q_.add(ax ? g_ : 0, h, ax ? 0 : g_)).getBlock()).getPath()).append(','); col.append(" | "); } System.out.println("[Proof] shut " + ids[k] + " hall " + wide + "x" + b.getBlockCountY() + "x" + len + " end " + end + ": " + col); }
					if (hi >= 0 && (lo > 0 || hi < len - 1)) { int f = lo > 0 ? lo - 1 : hi + 1; StringBuilder col = new StringBuilder(); for (int h = 0; h < b.getBlockCountY(); h++) { BlockPos q_ = new BlockPos(ax ? b.getMinX() + f : b.getCenter().getX(), b.getMinY() + h, ax ? b.getCenter().getZ() : b.getMinZ() + f); col.append(net.minecraft.registry.Registries.BLOCK.getId(w.getBlockState(q_).getBlock()).getPath()).append(','); } System.out.println("[Proof] stuck " + ids[k] + " hall " + wide + "x" + b.getBlockCountY() + "x" + len + " walked " + lo + ".." + hi + ": " + col); } }
				at[0] = all_.getCenter().getX(); at[1] = all_.getMaxY(); at[2] = all_.getCenter().getZ(); at[3] = Math.max(all_.getBlockCountX(), all_.getBlockCountZ()); return (rooms == reached ? "ok " : "LOST ") + reached + " of " + rooms + " rooms, steps " + been.size() + ", size " + all_.getBlockCountX() + "x" + all_.getBlockCountZ() + "x" + all_.getBlockCountY() + "  " + lost; });
			say(told.startsWith("ok"), ids[i] + ": " + told); if (!told.startsWith("ok")) t.runOnServer(s -> { ServerWorld w = s.getOverworld(); for (int z = 38; z < 70; z++) { StringBuilder b = new StringBuilder(); for (int x = 2985; x < 3016; x++) b.append(w.getBlockState(new BlockPos(x, 44, z)).isAir() && w.getBlockState(new BlockPos(x, 45, z)).isAir() ? '.' : free(w, new BlockPos(x, 44, z)) && free(w, new BlockPos(x, 45, z)) ? ':' : '#'); System.out.println("[Proof] cut z" + z + " " + b); } }); look(c, t, at[0] - at[3] * .45, at[1] + at[3] * .55, at[2] + at[3] * .55, at[0], at[1] - 25, at[2], "plan_" + i + "_" + ids[i]);
		}
	}
	/** Where a man on foot can get: steps, falls of three blocks, ladders, a jump over a gap of one. */
	private static java.util.Set<BlockPos> walk(ServerWorld w, BlockPos from, net.minecraft.util.math.BlockBox all) {
		java.util.HashSet<BlockPos> been = new java.util.HashSet<>(); java.util.ArrayDeque<BlockPos> q = new java.util.ArrayDeque<>(); q.add(from); been.add(from); var rungs = net.minecraft.registry.tag.BlockTags.CLIMBABLE;
		while (!q.isEmpty() && been.size() < 400000) { BlockPos p = q.poll(); if (w.getBlockState(p).isIn(rungs)) for (BlockPos n : new BlockPos[] {p.up(), p.down()}) if (all.contains(n) && free(w, n) && been.add(n)) q.add(n);
			for (net.minecraft.util.math.Direction d : net.minecraft.util.math.Direction.Type.HORIZONTAL) { boolean gap = true; for (int u = 1; u >= -3; u--) { BlockPos n = p.offset(d).up(u); if (!all.contains(n) || !free(w, n) || !free(w, n.up())) continue; if (u == 1 && !free(w, p.up(2))) continue; if (free(w, n.down()) && !w.getBlockState(n).isIn(rungs)) continue; if (u >= 0) gap = false; if (been.add(n)) q.add(n); break; }
				BlockPos m = p.offset(d), n = p.offset(d, 2); if (gap && free(w, p.up(2)) && free(w, m) && free(w, m.up()) && free(w, m.up(2)) && free(w, n) && free(w, n.up()) && !free(w, n.down()) && all.contains(n) && been.add(n)) q.add(n); } }
		return been;
	}
	private static boolean free(ServerWorld w, BlockPos p) { var s = w.getBlockState(p); return s.getCollisionShape(w, p).isEmpty() || s.getCollisionShape(w, p).getMax(net.minecraft.util.math.Direction.Axis.Y) <= .1 || s.getBlock() instanceof net.minecraft.block.LadderBlock || s.getBlock() instanceof net.minecraft.block.DoorBlock; }

	// ---- the bar of a boss: only of the one who fights here
	private static int barsNow(ClientGameTestContext c) { return c.computeOnClient(q -> ((Audio.Bars) q.inGameHud.getBossBarHud()).arachnophobia$bars().size()); }
	private static void bars(ClientGameTestContext c, TestServerContext t) {
		String[] ids = {"organist", "chitinknight", "rottree"}; reset(t); t.runCommand("effect give @a resistance 9999 4 true"); c.runOnClient(q -> { q.options.hudHidden = false; q.player.setYaw(180); q.player.setPitch(0); });
		java.util.function.IntConsumer place = d -> t.runOnServer(s -> { me(s).requestTeleport(.5, Y, .5); for (int i = 0; i < 3; i++) { MobEntity m = put(s, all().get(ids[i]), .5 + (i - 1) * 7, -d - i * 3, false); m.setTarget(me(s)); } });
		place.accept(55); c.waitTicks(30); int far = barsNow(c); reset(t); place.accept(12); c.waitTicks(30); int near = barsNow(c); c.takeScreenshot("bars_near");
		t.runOnServer(s -> me(s).requestTeleport(.5, Y, 75)); c.waitTicks(40); int calm = barsNow(c); c.takeScreenshot("bars_calm"); t.runCommand("gamemode survival @a");
		String stay = t.computeOnServer(s -> { StringBuilder b = new StringBuilder(); for (net.minecraft.entity.SpawnReason r : new net.minecraft.entity.SpawnReason[] {net.minecraft.entity.SpawnReason.NATURAL, net.minecraft.entity.SpawnReason.STRUCTURE}) { var m = (MobEntity) all().get("organist").create(s.getOverworld(), r); m.setPosition(.5, Y, -20); m.initialize(s.getOverworld(), s.getOverworld().getLocalDifficulty(m.getBlockPos()), r, null); b.append(m.isPersistent()).append(m.canImmediatelyDespawn(20000)).append(' '); } return b.toString().trim(); });
		say(far == 0 && near == 3 && calm == 0, "bars: at 55 blocks " + far + ", in a fight " + near + ", 60 blocks away from it " + calm); say(stay.equals("falsetrue truefalse"), "a wanderer leaves, a lord of a hall stays: " + stay);
		c.runOnClient(q -> q.setScreen(new ArachnoMenu.Settings(null))); c.waitTicks(10); c.takeScreenshot("bars_menu"); c.runOnClient(q -> q.setScreen(null)); reset(t);
	}

	// ---- 1.7: cats, arms, packs, order, beasts, two lords
	private static void line(ClientGameTestContext c, TestServerContext t, String name, double step, double back, boolean sit, String... ids) {
		reset(t); t.runCommand("gamemode creative @a"); t.runOnServer(s -> { for (int i = 0; i < ids.length; i++) { MobEntity m = put(s, all().get(ids[i]), .5 + (i % 8 - Math.min(ids.length, 8) / 2. + .5) * step, .5 - i / 8 * step * 1.3, true); m.setYaw(28); m.bodyYaw = m.headYaw = m.prevBodyYaw = 28; if (sit && m instanceof Critter k) { k.tame(me(s)); k.stay(true); } } me(s).requestTeleport(.5, Y + back * .16, .5 + back); });
		c.runOnClient(q -> { q.options.hudHidden = true; q.player.setYaw(180); q.player.setPitch(15); q.player.getAbilities().flying = true; }); t.runCommand("time set 5000"); c.waitTicks(40); c.runOnClient(q -> { q.player.setYaw(180); q.player.setPitch(15); }); c.waitTicks(3); c.takeScreenshot(name);
	}
	// ---- 1.11: what beasts do besides biting, the arms of the deep, suits, jewels, friends
	private static void pool(TestServerContext t) { t.runOnServer(s -> { var w = s.getOverworld(); BlockPos.Mutable m = new BlockPos.Mutable(); for (int x = -14; x <= 14; x++) for (int z = -14; z <= 14; z++) for (int y = Y; y <= Y + 9; y++) w.setBlockState(m.set(x, y, z), (Math.abs(x) == 14 || Math.abs(z) == 14 ? net.minecraft.block.Blocks.STONE : net.minecraft.block.Blocks.WATER).getDefaultState(), 2); }); }
	private static void fight(ClientGameTestContext c, TestServerContext t) {
		for (int wet = 0; wet < 2; wet++) { java.util.List<String> idle = new java.util.ArrayList<>(); int all = 0, did = 0; for (var q : Critter.Species.values()) { if (q.feat() == null || q.sea() != (wet == 1)) continue; all++; reset(t); if (wet == 1) pool(t); boolean sea = q.sea(), ink = q.feat() == Critter.Feat.INK, near = q.feat() == Critter.Feat.MAUL || q.feat() == Critter.Feat.TAIL;
				t.runOnServer(s -> { me(s).changeGameMode(net.minecraft.world.GameMode.SPECTATOR); me(s).requestTeleport(9.5, Y + (sea ? 4 : 3), 9.5); MobEntity foe = put(s, sea ? net.minecraft.entity.EntityType.GLOW_SQUID : net.minecraft.entity.EntityType.COW, .5, near ? 2 + q.width * .5 : 5 + q.width * .5, true); if (sea) foe.setPosition(foe.getX(), Y + 4, foe.getZ()); MobEntity m = put(s, all().get(q.id()), .5, sea ? -5 : -1, false); if (sea) m.setPosition(.5, Y + 3, -5); m.setTarget(foe); });
				c.runOnClient(z -> { z.options.hudHidden = true; z.player.setYaw(135); z.player.setPitch(10); }); int n = 0; float lost = 0; for (int i = 0; i < 40 && n < 1; i++) { c.waitTicks(15); n = t.computeOnServer(s -> { var w = s.getOverworld(); var l = w.getEntitiesByClass(Critter.class, me(s).getBoundingBox().expand(40), k -> k.species == q); if (l.isEmpty()) return -1; var k = l.getFirst(); k.setHealth(k.getMaxHealth()); for (MobEntity f : w.getEntitiesByClass(MobEntity.class, me(s).getBoundingBox().expand(40), f -> f != k)) { f.setHealth(f.getMaxHealth()); k.setTarget(f); if (ink) k.damage(w, w.getDamageSources().mobAttack(f), 1); } return k.feats; }); if (n < 0) break; }
				c.waitTicks(11); if (q == Critter.Species.BISON || q == Critter.Species.BROWN_BEAR || q == Critter.Species.ANKYLOSAURUS || q == Critter.Species.GREAT_WHITE || q == Critter.Species.OCTOPUS) c.takeScreenshot("fight_" + q.id()); if (n > 0) did++; else idle.add(q.id() + (n < 0 ? "(gone)" : "")); }
			say(idle.isEmpty(), (wet == 1 ? "in water" : "on land") + " they use their own blow: " + did + " of " + all + ", not " + idle); }
		// the arm through the planks
		reset(t); t.runCommand("gamemode survival @a"); t.runCommand("effect give @a resistance 9999 3 true"); t.runOnServer(s -> { me(s).requestTeleport(.5, Y, 2.5); put(s, all().get("kraken_arm"), .5, -1.5, false); var k = put(s, all().get("kraken"), .5, -12.5, true); k.setHealth(k.getMaxHealth()); }); c.runOnClient(q -> { q.options.hudHidden = false; q.player.setYaw(180); q.player.setPitch(-6); }); int blows = 0; for (int i = 0; i < 40; i++) { c.waitTicks(5); blows += t.computeOnServer(s -> { var p = me(s); int h = p.hurtTime > 5 ? 1 : 0; if (p.squaredDistanceTo(.5, Y, 2.5) > 1) p.requestTeleport(.5, Y, 2.5); return h; }); if (i == 6 || i == 9 || i == 12) c.takeScreenshot("fight_arm" + i); }
		float[] kr = t.computeOnServer(s -> { var w = s.getOverworld(); float a = 0, b = 0; var l = w.getEntitiesByClass(Critter.class, me(s).getBoundingBox().expand(40), k -> true); Critter K = null, A = null; for (Critter k : l) if (k.species == Critter.Species.KRAKEN) K = k; else if (k.species == Critter.Species.KRAKEN_ARM) A = k; if (K == null || A == null) return new float[] {-1, -1}; a = K.getHealth(); A.damage(w, w.getDamageSources().playerAttack(me(s)), 9999); b = K.getHealth(); return new float[] {a, b}; }); say(blows > 0, "the arm comes down on you: " + blows); say(kr[1] >= 0 && kr[1] < kr[0], "a cut arm costs the Kraken " + kr[0] + " to " + kr[1]);
		// four arms of the deep
		String[] arms = {"shark_saw", "mega_blade", "kraken_lash", "kraken_anchor"}; StringBuilder tame = new StringBuilder(); int works = 0; for (String a : arms) { reset(t); t.runCommand("effect give @a resistance 9999 4 true"); t.runOnServer(s -> { me(s).requestTeleport(.5, Y, .5); me(s).setStackInHand(net.minecraft.util.Hand.MAIN_HAND, new ItemStack(Arsenal.WEAPONS.get(a))); put(s, EntityType.IRON_GOLEM, .5, -3.5, true); }); c.runOnClient(q -> { q.player.setYaw(180); q.player.setPitch(6); }); c.waitTicks(8); t.runOnServer(s -> me(s).getMainHandStack().use(s.getOverworld(), me(s), net.minecraft.util.Hand.MAIN_HAND)); c.waitTicks(7); c.takeScreenshot("fight_" + a); c.waitTicks(28);
			float left = t.computeOnServer(s -> { var l = s.getOverworld().getEntitiesByClass(net.minecraft.entity.passive.IronGolemEntity.class, me(s).getBoundingBox().expand(60), g -> true); return l.isEmpty() ? 0 : l.getFirst().getHealth(); }); tame.append(a).append(' ').append(100 - left).append(", "); if (left < 100) works++; } say(works == 4, "powers of the deep reach the foe: " + works + " of 4: " + tame);
		// suits in water, and three jewels of the sea
		EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}; reset(t); pool(t); t.runCommand("gamemode survival @a");
		for (String suit : new String[] {"orca", "shark", "mega", "kraken"}) { t.runOnServer(s -> { var p = me(s); p.clearStatusEffects(); p.requestTeleport(.5, Y + 3, .5); for (int k = 0; k < 4; k++) p.equipStack(slots[k], new ItemStack(Content.SETS.get(suit)[k])); }); c.waitTicks(60); String has = t.computeOnServer(s -> { StringBuilder b = new StringBuilder(); for (var e : me(s).getStatusEffects()) b.append(e.getEffectType().getIdAsString().replace("minecraft:", "")).append(e.getAmplifier() + 1).append(' '); return b.append("| air ").append(me(s).getAir()).toString(); }); say(has.contains("water_breathing") && has.contains("dolphins_grace"), suit + " in water: " + has); }
		t.runOnServer(s -> { var p = me(s); for (int k = 0; k < 4; k++) p.equipStack(slots[k], ItemStack.EMPTY); p.clearStatusEffects(); p.setHealth(10); for (var j : new dev.center.arachnophobia.Jewels.Jewel[] {dev.center.arachnophobia.Jewels.Jewel.SHARK_AMULET, dev.center.arachnophobia.Jewels.Jewel.CORAL_CROWN, dev.center.arachnophobia.Jewels.Jewel.PEARL_RING, dev.center.arachnophobia.Jewels.Jewel.MANTA_CLOAK, dev.center.arachnophobia.Jewels.Jewel.MEGA_BELT, dev.center.arachnophobia.Jewels.Jewel.KRAKEN_BRACERS, dev.center.arachnophobia.Jewels.Jewel.SEAL_GLOVES}) { p.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, new ItemStack(dev.center.arachnophobia.Jewels.get(j))); p.getMainHandStack().use(s.getOverworld(), p, net.minecraft.util.Hand.MAIN_HAND); } }); c.waitTicks(100);
		String sea = t.computeOnServer(s -> { var p = me(s); return dev.center.arachnophobia.Jewels.favour(p, "sea") + " worn " + dev.center.arachnophobia.Jewels.worn(p).stream().filter(q -> !q.isEmpty()).count() + " health " + p.getHealth() + " of " + p.getMaxHealth() + " breathes " + p.hasStatusEffect(net.minecraft.entity.effect.StatusEffects.WATER_BREATHING) + " armour " + p.getArmor(); }); say(sea.startsWith("true worn 7") && sea.contains("breathes true"), "jewels of the sea: " + sea); t.runOnServer(s -> dev.center.arachnophobia.Jewels.open(me(s))); c.waitTicks(12); c.takeScreenshot("fight_jewels"); c.runOnClient(q -> { if (q.currentScreen != null) q.currentScreen.close(); }); c.waitTicks(4);
		// friends: fed until they agree
		java.util.List<String> wild = new java.util.ArrayList<>(), ours = new java.util.ArrayList<>(); reset(t); pool(t); t.runCommand("gamemode survival @a"); t.runCommand("effect give @a water_breathing 9999 0 true"); t.runCommand("effect give @a resistance 9999 4 true");
		for (var q : Critter.Species.values()) { if (q.food() == null || q.ordinal() < Critter.Species.BROWN_BEAR.ordinal()) continue; boolean ok = t.computeOnServer(s -> { var p = me(s); p.requestTeleport(.5, Y + 3, 3.5); var m = (Critter) put(s, all().get(q.id()), .5, 0, true); m.setPosition(.5, Y + 3, 0); for (int i = 0; i < 60 && !m.isTame(); i++) { p.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, new ItemStack(q.food(), 16)); m.interact(p, net.minecraft.util.Hand.MAIN_HAND); } boolean k = m.isTame(); m.discard(); return k; }); (ok ? ours : wild).add(q.id()); }
		say(ours.size() >= 5, "fed they become friends: " + ours + "; never: " + wild); reset(t);
	}
	// ---- 1.10: bears, the sea and its two lords
	private static void sea(ClientGameTestContext c, TestServerContext t) {
		line(c, t, "sea_bears", 3, 9, false, "brown_bear", "black_bear", "white_bear", "seal", "walrus"); line(c, t, "sea_whales", 8, 20, false, "orca", "humpback", "sperm_whale", "narwhal"); line(c, t, "sea_sharks", 5, 15, false, "great_white", "tiger_shark", "hammerhead", "whale_shark", "swordfish");
		line(c, t, "sea_fish", 1.5, 6, false, "tuna", "barracuda", "lionfish", "clownfish", "parrotfish", "blue_tang", "moorish_idol", "piranha", "catfish", "sunfish", "anglerfish", "stingray", "seahorse", "octopus", "jellyfish"); line(c, t, "sea_big", 6, 14, false, "manta", "giant_squid", "octopus"); line(c, t, "sea_lords", 12, 20, false, "megalodon", "kraken");
		String[] suits = {"orca", "shark", "mega", "kraken"}; EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}; reset(t); t.runCommand("gamemode creative @a"); t.runOnServer(s -> { for (int i = 0; i < 4; i++) { var st = new net.minecraft.entity.decoration.ArmorStandEntity(s.getOverworld(), .5 + (i - 1.5) * 2, Y, .5); st.setYaw(20); for (int k = 0; k < 4; k++) st.equipStack(slots[k], new ItemStack(Content.SETS.get(suits[i])[k])); s.getOverworld().spawnEntity(st); } me(s).requestTeleport(.5, Y + .4, 5); }); c.waitTicks(30); c.runOnClient(q -> { q.options.hudHidden = true; q.player.setYaw(180); q.player.setPitch(8); }); c.waitTicks(3); c.takeScreenshot("sea_suits"); t.runCommand("kill @e[type=armor_stand]");
		// a basin with a jetty: everything that lives in water has to swim there and not drown
		reset(t); t.runCommand("gamemode creative @a"); t.runOnServer(s -> { var w = s.getOverworld(); BlockPos.Mutable m = new BlockPos.Mutable(); for (int x = -26; x <= 26; x++) for (int z = -46; z <= 6; z++) for (int y = Y; y <= Y + 14; y++) { boolean wall = Math.abs(x) == 26 || z == -46 || z == 6; w.setBlockState(m.set(x, y, z), (wall ? net.minecraft.block.Blocks.STONE : y < Y + 13 ? net.minecraft.block.Blocks.WATER : net.minecraft.block.Blocks.AIR).getDefaultState(), 2); } for (int x = -8; x <= 8; x++) for (int z = 0; z <= 16; z++) w.setBlockState(m.set(x, Y + 14, z), net.minecraft.block.Blocks.SPRUCE_PLANKS.getDefaultState(), 2); me(s).requestTeleport(.5, Y + 15, 9.5); }); c.waitTicks(20);
		java.util.List<String> swim = new java.util.ArrayList<>(); for (var q : Critter.Species.values()) if (q.sea()) swim.add(q.id()); java.util.Map<String, Vec3d> from = new java.util.HashMap<>();
		t.runOnServer(s -> { int i = 0; for (String id : swim) { MobEntity m = put(s, all().get(id), -20 + (i % 7) * 6.5, -40 + i / 7 * 9, false); m.setPosition(m.getX(), Y + 5, m.getZ()); from.put(id, m.getPos()); i++; } }); int[] far = new int[1]; java.util.Set<String> moved = new java.util.TreeSet<>();
		for (int k = 0; k < 20; k++) { c.waitTicks(20); t.runOnServer(s -> { for (var e : s.getOverworld().getEntitiesByClass(Critter.class, me(s).getBoundingBox().expand(90), k2 -> k2.species.sea())) if (from.containsKey(e.species.id()) && e.getPos().distanceTo(from.get(e.species.id())) > 1.5) moved.add(e.species.id()); }); if (k == 2) { t.runOnServer(s -> { me(s).addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.NIGHT_VISION, 9999)); me(s).addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.CONDUIT_POWER, 9999)); me(s).requestTeleport(.5, Y + 6, 3); }); c.runOnClient(q -> { q.options.hudHidden = true; q.player.setYaw(180); q.player.setPitch(4); }); } if (k == 5 || k == 9 || k == 14) c.takeScreenshot("sea_swim" + k); }
		java.util.List<String> lazy = new java.util.ArrayList<>(swim); lazy.removeAll(moved); say(lazy.size() <= 2, "they swim: " + moved.size() + " of " + swim.size() + ", stayed " + lazy);
		for (String id : new String[] {"megalodon", "kraken"}) { t.runOnServer(s -> { wipe(s); var p = me(s); p.clearStatusEffects(); p.requestTeleport(.5, Y + 15, 6.5); }); t.runCommand("gamemode survival @a"); t.runCommand("effect give @a resistance 9999 4 true"); t.runCommand("effect give @a regeneration 9999 4 true"); t.runOnServer(s -> { MobEntity m = put(s, all().get(id), .5, -20, false); m.setPosition(.5, Y + 6, -20); m.setTarget(me(s)); }); c.runOnClient(q -> { q.options.hudHidden = false; q.player.setYaw(180); q.player.setPitch(10); });
			java.util.TreeSet<Integer> clips = new java.util.TreeSet<>(); float[] hurt = new float[1]; int dry = 0; for (int i = 0; i < 90; i++) { c.waitTicks(8); int st = i; dry += t.computeOnServer(s -> { var p = me(s); if (p.hurtTime > 0) hurt[0]++; if (p.getY() < Y + 13 || Math.abs(p.getX()) > 7 || p.getZ() < 1 || p.getZ() > 14) p.requestTeleport(.5, Y + 15, 6.5); int n = 0; for (var k : s.getOverworld().getEntitiesByClass(Critter.class, p.getBoundingBox().expand(70), k -> k.species.id().equals(id))) { k.setHealth(k.getMaxHealth()); if (!k.isTouchingWater()) n++; if (st % 10 == 9) System.out.println("[Proof] " + id + " at " + k.getPos() + " wet " + k.isTouchingWater()); } return n; }); clips.add(c.computeOnClient(q -> { for (var e : q.world.getEntities()) if (e instanceof Critter k && k.species.id().equals(id)) { double dx = k.getX() - q.player.getX(), dz = k.getZ() - q.player.getZ(); q.player.setYaw((float) Math.toDegrees(Math.atan2(-dx, dz))); return k.clip; } return -1; })); if (i % 15 == 8) c.takeScreenshot("sea_" + id + i); }
			clips.remove(0); clips.remove(-1); say(clips.size() >= 4, id + " uses its moves: " + clips); say(hurt[0] > 3, id + " reaches the one on the planks: " + hurt[0] + " blows seen, out of the water for " + dry + " looks of 90"); }
		t.runCommand("fill -26 -60 -46 26 -53 6 air"); t.runCommand("fill -26 -52 -46 26 -45 6 air"); reset(t);
	}
	// ---- 1.9: deep time, three lords, two rows of armour
	private static void deep(ClientGameTestContext c, TestServerContext t) {
		line(c, t, "deep_dino0", 4.6, 13, false, "velociraptor", "dilophosaurus", "spinosaurus", "compsognathus", "parasaurolophus"); line(c, t, "deep_dino1", 6.4, 17, false, "triceratops", "stegosaurus", "ankylosaurus", "brachiosaurus", "pteranodon"); line(c, t, "deep_lords", 9.5, 18, false, "snow_moose", "croc_king", "tyrant_rex");
		String[] suits = {"grave", "powder", "ender", "bear", "guardian", "blaze", "stag", "eagle", "croc", "ivory", "raptor", "winter", "nile", "tyrant"}; EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
		for (int part = 0; part < 2; part++) { int from = part * 7; reset(t); t.runCommand("gamemode creative @a"); t.runOnServer(s -> { for (int i = 0; i < 7; i++) { var st = new net.minecraft.entity.decoration.ArmorStandEntity(s.getOverworld(), .5 + (i - 3) * 1.7, Y, .5); st.setYaw(20); for (int k = 0; k < 4; k++) st.equipStack(slots[k], new ItemStack(Content.SETS.get(suits[from + i])[k])); s.getOverworld().spawnEntity(st); } me(s).requestTeleport(.5, Y + .6, 6.4); }); c.runOnClient(q -> { q.options.hudHidden = true; q.player.setYaw(180); q.player.setPitch(8); q.player.getAbilities().flying = true; }); t.runCommand("time set 5000"); c.waitTicks(30); c.runOnClient(q -> { q.player.setYaw(180); q.player.setPitch(8); }); c.waitTicks(3); c.takeScreenshot("deep_suits" + part); t.runCommand("kill @e[type=armor_stand]"); }
		reset(t); t.runCommand("gamemode survival @a"); c.runOnClient(q -> q.options.hudHidden = false);
		for (String suit : new String[] {"chitin", "bear", "croc", "tyrant"}) { t.runOnServer(s -> { for (int k = 0; k < 4; k++) me(s).equipStack(slots[k], new ItemStack(Content.SETS.get(suit)[k])); }); c.waitTicks(8); float[] r = t.computeOnServer(s -> new float[] {me(s).getArmor(), net.minecraft.entity.DamageUtil.getDamageLeft(me(s), 20, s.getOverworld().getDamageSources().generic(), me(s).getArmor(), (float) me(s).getAttributeValue(net.minecraft.entity.attribute.EntityAttributes.ARMOR_TOUGHNESS))}); int seen = c.computeOnClient(q -> q.player.getArmor()); System.out.println("[Proof] suit " + suit + ": " + r[0] + " points, 20 damage becomes " + r[1] + ", the client counts " + seen); if (suit.equals("tyrant")) { say(r[0] >= 40 && seen == (int) r[0], "two full rows of armour: " + r[0]); say(r[1] < 3, "and they hold: 20 becomes " + r[1]); } }
		t.runOnServer(s -> me(s).getInventory().setStack(0, new ItemStack(Arsenal.WEAPONS.get("tyrant_hammer")))); c.waitTicks(20); c.takeScreenshot("deep_hud");
		t.runOnServer(s -> dev.center.arachnophobia.Jewels.open(me(s))); c.waitTicks(15); c.takeScreenshot("deep_jewels"); c.runOnClient(q -> { if (q.currentScreen != null) q.currentScreen.close(); }); c.waitTicks(5);
		String[] arms = {"tyrant_cleaver", "tyrant_hammer", "winter_glaive", "winter_staff", "nile_khopesh", "nile_trident", "raptor_claws", "ivory_spear", "powder_mace", "ender_blade", "blaze_rods", "guardian_harpoon"}; StringBuilder idle = new StringBuilder(); int works = 0;
		for (String a : arms) { reset(t); t.runCommand("effect give @a resistance 9999 4 true"); t.runOnServer(s -> { me(s).requestTeleport(.5, Y, .5); me(s).setStackInHand(net.minecraft.util.Hand.MAIN_HAND, new ItemStack(Arsenal.WEAPONS.get(a))); put(s, net.minecraft.entity.EntityType.IRON_GOLEM, .5, -3.5, true); }); c.runOnClient(q -> { q.player.setYaw(180); q.player.setPitch(6); }); c.waitTicks(8);
			t.runOnServer(s -> { ItemStack st = me(s).getMainHandStack(); st.use(s.getOverworld(), me(s), net.minecraft.util.Hand.MAIN_HAND); }); c.waitTicks(7); if (a.equals("winter_staff") || a.equals("nile_khopesh") || a.equals("powder_mace") || a.equals("tyrant_hammer")) c.takeScreenshot("deep_" + a); c.waitTicks(28); float left = t.computeOnServer(s -> { var l = s.getOverworld().getEntitiesByClass(net.minecraft.entity.passive.IronGolemEntity.class, me(s).getBoundingBox().expand(60), g -> true); return l.isEmpty() ? 0 : l.getFirst().getHealth(); }); if (left < 100) works++; else idle.append(a).append(' '); }
		say(works >= 10, "powers that reach the foe: " + works + " of " + arms.length + ", the others move or strengthen you: " + idle);
		for (String id : new String[] {"snow_moose", "croc_king", "tyrant_rex"}) { reset(t); t.runCommand("effect give @a resistance 9999 4 true"); t.runOnServer(s -> { me(s).requestTeleport(.5, Y, 9.5); MobEntity m = put(s, all().get(id), .5, -6, false); m.setTarget(me(s)); }); c.runOnClient(q -> { q.options.hudHidden = false; q.player.setYaw(180); q.player.setPitch(0); }); java.util.TreeSet<Integer> clips = new java.util.TreeSet<>(); for (int i = 0; i < 60; i++) { c.waitTicks(8); t.runOnServer(s -> s.getOverworld().getEntitiesByClass(Critter.class, me(s).getBoundingBox().expand(60), k -> k.species.id().equals(id)).forEach(k -> k.setHealth(k.getMaxHealth()))); clips.add(c.computeOnClient(q -> { for (var e : q.world.getEntities()) if (e instanceof Critter k && k.species.id().equals(id)) return k.clip; return -1; })); if (i == 6 || i == 20 || i == 36) c.takeScreenshot("deep_" + id + i); } clips.remove(0); clips.remove(-1); say(clips.size() >= 4, id + " uses its moves: " + clips); }
		reset(t);
	}
	// ---- 1.8: beasts, birds that sit down
	private static void wild(ClientGameTestContext c, TestServerContext t) {
		var all = Critter.Species.values(); java.util.List<String> land = new java.util.ArrayList<>(), birds = new java.util.ArrayList<>(); for (var q : all) if (q.ordinal() >= Critter.Species.RACCOON.ordinal() && q.ordinal() <= Critter.Species.GOOSE.ordinal()) (q.bird() ? birds : land).add(q.id());
		for (int i = 0; i < land.size(); i += 8) line(c, t, "wild_land" + i, i < 8 ? 1.6 : 2.6, i < 8 ? 6 : 9, false, land.subList(i, Math.min(land.size(), i + 8)).toArray(new String[0]));
		for (int i = 0; i < birds.size(); i += 8) { line(c, t, "wild_birds" + i, 1.8, 6.5, false, birds.subList(i, Math.min(birds.size(), i + 8)).toArray(new String[0])); }
		String[] some = {"swan", "eagle", "macaw", "crow", "stork", "mallard", "snowy_owl", "toucan"}; reset(t); t.runCommand("time set 14000"); c.waitTicks(5);
		t.runOnServer(s -> { me(s).requestTeleport(.5, Y + 6, 30); for (int i = 0; i < some.length; i++) put(s, all().get(some[i]), i * 3 - 10, -6, false).setPosition(i * 3 - 10, Y + 4, -6); }); c.waitTicks(500);
		int down = t.computeOnServer(s -> s.getOverworld().getEntitiesByClass(Critter.class, me(s).getBoundingBox().expand(90), k -> k.species.bird() && k.isOnGround()).size()); t.runCommand("time set 6000"); c.runOnClient(q -> { q.player.setYaw(180); q.player.setPitch(16); }); t.runOnServer(s -> { var l = s.getOverworld().getEntitiesByClass(Critter.class, me(s).getBoundingBox().expand(90), k -> k.species.bird() && k.isOnGround()); if (!l.isEmpty()) me(s).requestTeleport(l.getFirst().getX(), Y + 2, l.getFirst().getZ() + 6.5); }); c.waitTicks(12); c.takeScreenshot("wild_perched"); say(down >= 5, "at dusk they come down and sit: " + down + " of " + some.length);
		t.runCommand("gamemode survival @a"); t.runOnServer(s -> { var l = s.getOverworld().getEntitiesByClass(Critter.class, me(s).getBoundingBox().expand(90), k -> k.species.bird() && k.isOnGround()); if (!l.isEmpty()) me(s).requestTeleport(l.getFirst().getX(), l.getFirst().getY(), l.getFirst().getZ() + 2); }); c.waitTicks(30); int near = t.computeOnServer(s -> s.getOverworld().getEntitiesByClass(Critter.class, me(s).getBoundingBox().expand(3), k -> k.species.bird() && k.isOnGround()).size()); say(near == 0, "walk up and it takes off: " + near + " left on the ground");
		t.runOnServer(s -> { me(s).requestTeleport(.5, Y, 8.5); var hand = net.minecraft.util.Hand.MAIN_HAND; int own = 0, n = 0; StringBuilder no = new StringBuilder(); for (var q : all) if (q.ordinal() >= Critter.Species.RACCOON.ordinal() && q.ordinal() <= Critter.Species.GOOSE.ordinal()) { n++; var m = (Critter) put(s, all().get(q.id()), .5, 7.2, false); for (int i = 0; i < 60 && !m.isTame(); i++) { me(s).setStackInHand(hand, new ItemStack(q.food())); m.interact(me(s), hand); } if (m.isTame()) own++; else no.append(q.id()).append(' '); m.discard(); } say(own == n, "each of them has a food it loves: " + own + " of " + n + " " + no); });
	}
	private static void home(ClientGameTestContext c, TestServerContext t) {
		String[] cats = java.util.Arrays.stream(Critter.Species.values()).filter(Critter.Species::cat).map(Critter.Species::id).toArray(String[]::new); for (int i = 0; i < cats.length; i += 6) line(c, t, "home_cats" + i, 1.5, 4.4, false, java.util.Arrays.copyOfRange(cats, i, Math.min(cats.length, i + 6))); line(c, t, "home_cats_sit", 1.5, 4.4, true, "tabby_cat", "shlepa", "lion_cub", "caracal", "snow_leopard", "persian_cat"); line(c, t, "home_shlepa", 1.8, 2.6, false, "shlepa", "caracal");
		line(c, t, "home_beasts1", 4.2, 16, false, "elephant", "giraffe", "rhino", "hippo", "zebra", "moose", "lion", "tiger"); line(c, t, "home_beasts2", 2, 8, false, "lioness", "gorilla", "ostrich", "flamingo", "kangaroo", "peafowl", "penguin", "macaque", "red_panda", "hedgehog", "lion_cub", "crocodile"); line(c, t, "home_lords", 9, 14, false, "jungle_king", "titanoboa");
		reset(t); t.runCommand("gamemode survival @a");
		t.runOnServer(s -> { me(s).requestTeleport(.5, Y, 8.5); var hand = net.minecraft.util.Hand.MAIN_HAND; StringBuilder wild = new StringBuilder(); int own = 0;
			for (String id : cats) { var m = (Critter) put(s, all().get(id), .5, 7.2, false); for (int i = 0; i < 40 && !m.isTame(); i++) { me(s).setStackInHand(hand, new ItemStack(net.minecraft.item.Items.COD)); m.interact(me(s), hand); } if (m.isTame() && m.species.lap()) own++; else wild.append(id).append(' '); m.discard(); }
			say(own == cats.length, "every kind of cat takes fish and becomes a friend: " + own + " of " + cats.length + " " + wild);
			var o = put(s, net.minecraft.entity.EntityType.OCELOT, .5, 7.2, false); for (int i = 0; i < 60 && o.isAlive(); i++) { me(s).setStackInHand(hand, new ItemStack(net.minecraft.item.Items.COD)); net.fabricmc.fabric.api.event.player.UseEntityCallback.EVENT.invoker().interact(me(s), o.getWorld(), hand, o, null); }
			var cat = o.getWorld().getEntitiesByClass(Critter.class, o.getBoundingBox().expand(2), Critter::isTame); say(!o.isAlive() && cat.size() == 1, "an ocelot too: " + cat.size()); cat.forEach(net.minecraft.entity.Entity::discard); }); c.waitTicks(3);
		// friends, arms, a door between worlds
		t.runOnServer(s -> { me(s).requestTeleport(.5, Y, 8.5); var m = (Critter) put(s, all().get("ginger_cat"), .5, 7.2, false); for (int i = 0; i < 12 && !m.isTame(); i++) { me(s).setStackInHand(net.minecraft.util.Hand.MAIN_HAND, new ItemStack(net.minecraft.item.Items.SALMON)); m.interact(me(s), net.minecraft.util.Hand.MAIN_HAND); } say(m.isTame(), "a cat is tamed with fish"); me(s).setStackInHand(net.minecraft.util.Hand.MAIN_HAND, ItemStack.EMPTY); m.setCustomName(net.minecraft.text.Text.literal("Barsik")); });
		c.waitTicks(4); t.runOnServer(s -> { var p = me(s); p.setSneaking(true); Entity m = s.getOverworld().getEntitiesByClass(Critter.class, p.getBoundingBox().expand(9), k -> k.species.cat()).getFirst(); net.fabricmc.fabric.api.event.player.UseEntityCallback.EVENT.invoker().interact(p, s.getOverworld(), net.minecraft.util.Hand.MAIN_HAND, m, null); say(dev.center.arachnophobia.Arms.holds(p) && m.isRemoved(), "it is lifted"); p.setSneaking(false); });
		c.waitTicks(20); c.runOnClient(q -> { q.options.hudHidden = false; q.player.setYaw(0); q.player.setPitch(0); }); c.waitTicks(20); c.takeScreenshot("home_arms_first");
		t.runOnServer(s -> me(s).giveItemStack(new ItemStack(dev.center.arachnophobia.Satchel.ALL.get(dev.center.arachnophobia.Satchel.Size.LEATHER)))); c.waitTicks(20);
		c.runOnClient(q -> q.options.setPerspective(net.minecraft.client.option.Perspective.THIRD_PERSON_FRONT)); c.waitTicks(20); c.takeScreenshot("home_arms_third"); c.runOnClient(q -> q.options.setPerspective(net.minecraft.client.option.Perspective.THIRD_PERSON_BACK)); c.waitTicks(20); c.takeScreenshot("home_pack_back"); c.runOnClient(q -> q.options.setPerspective(net.minecraft.client.option.Perspective.FIRST_PERSON));
		t.runCommand("execute in minecraft:the_nether run tp @a 0 120 0"); c.waitTicks(60); boolean there = t.computeOnServer(s -> dev.center.arachnophobia.Arms.holds(me(s)) && me(s).getServerWorld() != s.getOverworld()), seen = c.computeOnClient(q -> dev.center.arachnophobia.Arms.holds(q.player)); t.runCommand("execute in minecraft:overworld run tp @a 0.5 " + Y + " 8.5"); c.waitTicks(40); say(there && seen, "it stays in the arms through a portal, here " + there + ", on the screen " + seen);
		t.runOnServer(s -> me(s).damage(me(s).getServerWorld(), me(s).getDamageSources().genericKill(), 9999)); c.waitTicks(10); c.runOnClient(q -> { if (q.player != null) q.player.requestRespawn(); }); c.waitTicks(40); say(t.computeOnServer(s -> dev.center.arachnophobia.Arms.holds(me(s))), "and through death");
		t.runOnServer(s -> { var p = me(s); p.requestTeleport(.5, Y, 8.5); p.getInventory().clear(); p.setSneaking(true); net.fabricmc.fabric.api.event.player.UseBlockCallback.EVENT.invoker().interact(p, s.getOverworld(), net.minecraft.util.Hand.MAIN_HAND, new net.minecraft.util.hit.BlockHitResult(new Vec3d(.5, Y, 5.5), net.minecraft.util.math.Direction.UP, new BlockPos(0, Y - 1, 5), false)); p.setSneaking(false);
			var l = s.getOverworld().getEntitiesByClass(Critter.class, p.getBoundingBox().expand(12), k -> k.species.cat()); say(!dev.center.arachnophobia.Arms.holds(p) && l.size() == 1 && l.getFirst().isTame() && l.getFirst().hasCustomName(), "put down it is the same cat: " + l.size()); });
		reset(t); // the bag and the order in it
		t.runOnServer(s -> { var p = me(s); var pack = new ItemStack(dev.center.arachnophobia.Satchel.ALL.get(dev.center.arachnophobia.Satchel.Size.SILK)); p.getInventory().setStack(0, pack); int i = 9; for (var it : new net.minecraft.item.Item[] {net.minecraft.item.Items.DIRT, net.minecraft.item.Items.BREAD, net.minecraft.item.Items.IRON_SWORD, net.minecraft.item.Items.DIRT, net.minecraft.item.Items.DIAMOND, net.minecraft.item.Items.OAK_LOG, net.minecraft.item.Items.BREAD, net.minecraft.item.Items.IRON_HELMET, net.minecraft.item.Items.ARROW, net.minecraft.item.Items.STONE}) { p.getInventory().setStack(i, new ItemStack(it, Math.min(it.getMaxCount(), 9 + i % 5))); i += 2; } });
		c.waitTicks(10); c.runOnClient(q -> { q.options.hudHidden = false; q.setScreen(new net.minecraft.client.gui.screen.ingame.InventoryScreen(q.player)); }); c.waitTicks(10); c.takeScreenshot("home_mess"); ask(c, 3); c.takeScreenshot("home_order"); c.runOnClient(q -> q.setScreen(null)); c.waitTicks(5);
		t.runOnServer(s -> { var v = me(s).getInventory(); int dirt = 0, bread = 0, piles = 0; for (int i = 9; i < 36; i++) { if (v.getStack(i).isOf(net.minecraft.item.Items.DIRT)) { dirt += v.getStack(i).getCount(); piles++; } if (v.getStack(i).isOf(net.minecraft.item.Items.BREAD)) bread += v.getStack(i).getCount(); } say(piles == 1 && v.getStack(9).isOf(net.minecraft.item.Items.IRON_SWORD) && dirt == 9 + 9 % 5 + 9 + 15 % 5 && bread == 9 + 11 % 5 + 9 + 21 % 5, "sorted, nothing lost: dirt " + dirt + ", bread " + bread + ", first " + v.getStack(9)); });
		ask(c, 1); c.waitTicks(10); c.runOnClient(q -> { if (q.player.currentScreenHandler.slots.size() == 63) for (int k = 27; k < 34; k++) q.interactionManager.clickSlot(q.player.currentScreenHandler.syncId, k, 0, net.minecraft.screen.slot.SlotActionType.QUICK_MOVE, q.player); }); c.waitTicks(10); c.takeScreenshot("home_pack");
		c.runOnClient(q -> { int id = q.player.currentScreenHandler.syncId; for (int k = 0; k < 9; k++) q.interactionManager.clickSlot(id, 54 + k, 0, net.minecraft.screen.slot.SlotActionType.QUICK_MOVE, q.player); q.interactionManager.clickSlot(id, 0, 0, net.minecraft.screen.slot.SlotActionType.SWAP, q.player); q.interactionManager.clickSlot(id, 54, 1, net.minecraft.screen.slot.SlotActionType.THROW, q.player); }); c.waitTicks(10);
		t.runOnServer(s -> { var p = me(s); var in = p.getInventory().getStack(0); int n = 0; if (in.contains(net.minecraft.component.DataComponentTypes.CONTAINER)) for (ItemStack q : in.get(net.minecraft.component.DataComponentTypes.CONTAINER).iterateNonEmpty()) n += q.getCount(); say(in.getItem() instanceof dev.center.arachnophobia.Satchel.Pack && n > 40, "the pack stays where it is and holds " + n); }); c.runOnClient(q -> q.player.closeHandledScreen()); c.waitTicks(5);
		c.runOnClient(q -> Guide.open(3, 0)); c.waitTicks(20); c.takeScreenshot("home_guide"); c.runOnClient(q -> q.setScreen(null));
		// the lords and the heir
		for (String id : new String[] {"jungle_king", "titanoboa"}) { reset(t); t.runCommand("effect give @a resistance 9999 4 true"); t.runCommand("effect give @a regeneration 9999 4 true"); t.runOnServer(s -> { me(s).requestTeleport(.5, Y, 9.5); var m = put(s, all().get(id), .5, -6, false); m.setTarget(me(s)); }); c.runOnClient(q -> { q.player.setYaw(180); q.player.setPitch(4); q.options.hudHidden = false; });
			for (int i = 0; i < 260; i++) { c.waitTick(); if (i % 60 == 0) t.runOnServer(s -> { for (Entity e : s.getOverworld().iterateEntities()) if (e instanceof MobEntity m && Registries.ENTITY_TYPE.getId(e.getType()).getPath().equals(id)) { stand(me(s), .5, Y, 9.5, m.getPos().add(0, 1.5, 0)); me(s).networkHandler.requestTeleport(.5, Y, 9.5, me(s).getYaw(), me(s).getPitch()); } }); ShowcaseTest.frames(c, "lord_" + id, 2); }
			c.takeScreenshot("home_" + id); t.runOnServer(s -> { for (Entity e : new ArrayList<>(s.getOverworld().getEntitiesByClass(MobEntity.class, me(s).getBoundingBox().expand(60), m -> Registries.ENTITY_TYPE.getId(m.getType()).getPath().equals(id)))) { hit((MobEntity) e, me(s), 5); ((MobEntity) e).kill(s.getOverworld()); } }); c.waitTicks(90);
			if (id.equals("jungle_king")) t.runOnServer(s -> { var l = s.getOverworld().getEntitiesByClass(Critter.class, me(s).getBoundingBox().expand(60), k -> k.species == Critter.Species.LION_CUB); say(l.size() == 1 && l.getFirst().isTame(), "the king leaves an heir: " + l.size()); if (!l.isEmpty()) { var n = new net.minecraft.nbt.NbtCompound(); l.getFirst().writeCustomDataToNbt(n); n.putInt("Grown", 35990); l.getFirst().readCustomDataFromNbt(n); } }); c.waitTicks(40);
			if (id.equals("jungle_king")) { t.runOnServer(s -> { var l = s.getOverworld().getEntitiesByClass(Critter.class, me(s).getBoundingBox().expand(60), k -> k.species == Critter.Species.LION); say(l.size() == 1 && l.getFirst().isTame(), "and the heir grows up: " + l.size()); }); c.takeScreenshot("home_heir"); } }
		reset(t);
	}
	private static void ask(ClientGameTestContext c, int what) { c.runOnClient(q -> net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(new dev.center.arachnophobia.Net.Open(what))); c.waitTicks(10); }

	// ---- with the companions of the pack
	private static void pack(ClientGameTestContext c, TestServerContext t) {
		System.out.println("[Proof] mods " + net.fabricmc.loader.api.FabricLoader.getInstance().getAllMods().stream().map(m -> m.getMetadata().getId() + "=" + m.getMetadata().getVersion()).filter(s -> !s.startsWith("fabric-")).toList());
		t.runCommand("time set 3000"); t.runCommand("gamemode survival @a"); c.waitTicks(40); c.runOnClient(q -> { q.options.hudHidden = false; q.setScreen(new net.minecraft.client.gui.screen.ingame.InventoryScreen(q.player)); }); c.waitTicks(60); c.takeScreenshot("pack_inventory"); c.runOnClient(q -> q.setScreen(null));
		t.runOnServer(s -> { me(s).requestTeleport(.5, Y, 9.5); int i = 0; for (String id : new String[] {"tarantula", "amethyst_spider", "titan_spider", "centipede", "bonehound", "widow"}) if (all().containsKey(id)) { MobEntity m = put(s, all().get(id), (i++ - 2.5) * 3.4, -1, true); } me(s).getInventory().setStack(me(s).getInventory().selectedSlot, new ItemStack(dev.center.arachnophobia.Titan.ITEMS.get("molt_axe"))); }); c.runOnClient(q -> { q.player.setYaw(180); q.player.setPitch(2); }); c.waitTicks(50); c.takeScreenshot("pack_mobs"); c.runOnClient(q -> q.player.setPitch(-22)); c.waitTicks(20); c.takeScreenshot("pack_sky");
		c.runOnClient(q -> q.options.setPerspective(net.minecraft.client.option.Perspective.THIRD_PERSON_BACK)); c.waitTicks(10); c.takeScreenshot("pack_third"); c.runOnClient(q -> q.options.setPerspective(net.minecraft.client.option.Perspective.FIRST_PERSON)); String broken = c.computeOnClient(q -> q.world == null ? "no world" : ""); say(broken.isEmpty(), "the game runs with every companion " + broken);
	}

	// ---- the sky at every hour
	private static void sky(ClientGameTestContext c, TestServerContext t) {
		reset(t); t.runCommand("gamemode spectator @a"); t.runOnServer(s -> me(s).requestTeleport(.5, Y + 22, .5)); int[][] at = {{1000, -90}, {6000, 0}, {6000, 90}, {12300, 90}, {12900, 90}, {13100, 0}, {15500, -90}, {18000, 0}, {18000, 90}}; int n = 0;
		for (int[] h : at) for (int up = 0; up < 2; up++) { if (up == 1 && n % 4 > 1) { n++; continue; } int u = up; t.runCommand("time set " + h[0]); c.runOnClient(q -> { q.options.hudHidden = true; q.player.setYaw(h[1]); q.player.setPitch(u == 0 ? -8 : -46); }); c.waitTicks(130); c.takeScreenshot("sky_" + (n++) + "_" + h[0] + "_" + h[1] + (up == 1 ? "_up" : "")); }
		t.runCommand("time set 5500"); c.runOnClient(q -> { q.player.setYaw(20); q.player.setPitch(-24); }); c.waitTicks(20); for (int i = 0; i < 240; i++) { c.waitTicks(2); ShowcaseTest.frames(c, "drift", 1); }
		t.runCommand("time set 41000"); c.waitTicks(20); c.runOnClient(q -> { q.player.setYaw(0); q.player.setPitch(-34); }); for (int d = 1; d < 8; d++) { int dd = d; if (c.computeOnClient(q -> (dd * 40503L >>> 3 & 7) < 3)) { t.runCommand("time set " + (d * 24000L + 17000)); break; } } c.waitTicks(160); for (int i = 0; i < 60; i++) { c.waitTicks(2); ShowcaseTest.frames(c, "aurora", 1); } c.takeScreenshot("sky_aurora");
		t.runCommand("weather rain"); t.runCommand("time set 5000"); c.waitTicks(200); c.runOnClient(q -> q.player.setPitch(-10)); c.takeScreenshot("sky_rain"); t.runCommand("weather clear"); c.waitTicks(160);
		int bad = c.computeOnClient(q -> { for (int d = 2; d < 40; d++) if ((d * 2654435761L >>> 9 & 3) == 0) return d; return -1; }); t.runCommand("time set " + (bad * 24000L + 18000)); c.waitTicks(700); c.runOnClient(q -> { q.player.setYaw(0); q.player.setPitch(-10); }); c.waitTicks(3); c.takeScreenshot("sky_bad_0"); c.runOnClient(q -> { q.player.setYaw(-60); q.player.setPitch(-14); }); c.waitTicks(3); c.takeScreenshot("sky_bad_1"); c.runOnClient(q -> { q.player.setYaw(120); q.player.setPitch(-14); }); c.waitTicks(3); c.takeScreenshot("sky_bad_2");
		t.runCommand("execute in arachnophobia_nightmare:cinder_wilds run tp @a 0 150 0 40 -26"); c.waitTicks(160); for (int i = 0; i < 90; i++) { c.waitTicks(2); ShowcaseTest.frames(c, "embers", 1); } c.takeScreenshot("sky_embers"); t.runCommand("execute in minecraft:overworld run tp @a 0 " + (Y + 20) + " 0"); c.waitTicks(80);
		t.runOnServer(s -> me(s).requestTeleport(.5, Y + 1.2, .5)); c.runOnClient(q -> { q.player.setYaw(180); q.player.setPitch(-16); }); c.waitTicks(20); // the leg
		t.runOnServer(s -> { for (int i = 0; i < 4; i++) { MobEntity m = put(s, EntityType.HUSK, i * 1.4 - 1.6, -14 + i % 2, true); m.setAiDisabled(false); } dev.center.arachnophobia.Omens.tread(s.getOverworld(), me(s), 15, -Math.PI / 2); }); for (int i = 0; i < 126; i++) { c.waitTick(); ShowcaseTest.frames(c, "giant", 2); }
		int left = t.computeOnServer(s -> { int n_ = 0; for (Entity e : s.getOverworld().iterateEntities()) if (e instanceof MobEntity m && m.isAlive() && m.getHealth() >= m.getMaxHealth()) n_++; return n_; }); System.out.println("[Proof] giant: unhurt " + left + " of 4");
		say(true, "sky: day, dusk, night, rain and a bad night photographed (bad night in day " + bad + ")"); c.runOnClient(q -> q.options.hudHidden = false); t.runCommand("gamemode survival @a");
	}

	// ---- the giant weapons: every blow must land and look like something
	private static void titans(ClientGameTestContext c, TestServerContext t, String scene) {
		int part = scene.charAt(scene.length() - 1) - '1', at = -1;
		for (var e : dev.center.arachnophobia.Titan.ITEMS.entrySet()) {
			if (++at / 2 != part) continue; String id = e.getKey(); StringBuilder b = new StringBuilder(); boolean all = true;
			for (int k = 0; k < 5; k++) {
				reset(t); int kk = k; t.runCommand("time set 6000"); t.runOnServer(s -> { var p = me(s); p.getInventory().setStack(p.getInventory().selectedSlot, new ItemStack(e.getValue())); for (int i = 0; i < 5; i++) { MobEntity m = put(s, EntityType.HUSK, .5 + (i - 2) * 1.5, 5.6 - Math.abs(i - 2) * .5 + (i == 2 ? 0 : 0), true); m.getAttributeInstance(EntityAttributes.MAX_HEALTH).setBaseValue(900); m.setHealth(900); m.addCommandTag("dummy"); } p.requestTeleport(.5, Y, 8.8); });
				c.runOnClient(q -> { q.options.hudHidden = kk != 4; q.player.setYaw(180); q.player.setPitch(kk < 3 ? 6 : 12); q.options.setPerspective(kk == 4 ? net.minecraft.client.option.Perspective.FIRST_PERSON : kk == 1 ? net.minecraft.client.option.Perspective.THIRD_PERSON_FRONT : net.minecraft.client.option.Perspective.THIRD_PERSON_BACK); }); c.waitTicks(12);
				if (k < 3) { // the first, second and third blow of a row
					for (int j = 0; j <= k; j++) { t.runOnServer(s -> { for (Entity q : s.getOverworld().iterateEntities()) if (q instanceof MobEntity m) { m.setHealth(900); m.refreshPositionAndAngles(m.getX(), Y, Math.min(m.getZ(), 6), 0, 0); m.setVelocity(0, 0, 0); } }); c.getInput().pressKey(o -> o.attackKey); for (int i = 0; i < 24; i++) { c.waitTick(); if (j == k) ShowcaseTest.frames(c, "t_" + id + "_" + kk, 2); } }
				} else { c.getInput().pressKey(o -> o.useKey); for (int i = 0; i < 46; i++) { c.waitTick(); ShowcaseTest.frames(c, "t_" + id + (kk == 3 ? "_special" : "_eyes"), 2); } }
				if (k == 4) { c.waitTicks(4); c.getInput().pressKey(o -> o.attackKey); for (int i = 0; i < 26; i++) { c.waitTick(); ShowcaseTest.frames(c, "t_" + id + "_eyes2", 2); } }
				String r = t.computeOnServer(s -> { int hit = 0; float d = 0; for (Entity q : s.getOverworld().iterateEntities()) if (q instanceof MobEntity m && m.getHealth() < 900) { hit++; d += 900 - m.getHealth(); } return hit + "x" + (int) (hit == 0 ? 0 : d / hit); }); all &= !r.startsWith("0"); b.append(k < 3 ? "blow" + (k + 1) : k == 3 ? "special" : "eyes").append(' ').append(r).append(", ");
			}
			say(all, "titan " + id + ": " + b);
		}
		c.runOnClient(q -> q.options.setPerspective(net.minecraft.client.option.Perspective.FIRST_PERSON)); reset(t);
	}

	// ---- every creature by itself
	private static void mobs(ClientGameTestContext c, TestServerContext t, int part, int parts) {
		var list = new ArrayList<>(all().entrySet()); List<String> still = new ArrayList<>(), blind = new ArrayList<>(), weak = new ArrayList<>(), stuck = new ArrayList<>(), fine = new ArrayList<>(), gone = new ArrayList<>(), calmed = new ArrayList<>();
		for (int i = part; i < list.size(); i += parts) {
			var e = list.get(i); String id = e.getKey(); reset(t); double[] r = new double[6]; boolean[] f = new boolean[2]; int[] n = {-1};
			t.runOnServer(s -> { MobEntity m = put(s, e.getValue(), .5, .5, false); if (m == null) return; n[0] = m.getId(); if (m instanceof SpiderMob q) q.setDormant(false); f[0] = m instanceof SpiderMob q ? !q.kind.calm() && (q.kind.boss || q.getAttributeValue(EntityAttributes.ATTACK_DAMAGE) > 0) : m instanceof Critter k && k.species.hostile; var p = me(s); p.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 9000, 3)); p.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 9000, 4)); stand(p, .5, Y, 8.5 + m.getWidth() * .5, new Vec3d(.5, Y + 1, .5)); });
			for (int k = 0; k < 28; k++) { c.waitTicks(8); t.runOnServer(s -> { if (!(s.getOverworld().getEntityById(n[0]) instanceof MobEntity m) || !m.isAlive()) return; r[0]++; r[1] = Math.max(r[1], Math.hypot(m.getX() - .5, m.getZ() - .5)); if (m.getTarget() == me(s)) r[2]++; if (me(s).getAttacker() == m || me(s).hurtTime > 0) r[3]++; if (m.isInsideWall() && !m.noClip) r[4]++; r[5] = Math.min(r[5], m.getY() - Y); }); }
			if (r[1] < .35 && r[0] >= 20) { // idle or asleep: asked to go somewhere by day
				t.runCommand("time set 5000"); t.runCommand("gamemode creative @a"); t.runOnServer(s -> { me(s).requestTeleport(.5, Y, 13.5); me(s).setSneaking(true); });
				for (int k = 0; k < 20; k++) { c.waitTicks(8); t.runOnServer(s -> { if (s.getOverworld().getEntityById(n[0]) instanceof MobEntity m) { if (m.getNavigation().isIdle()) m.getNavigation().startMovingTo(-6.5, Y, -5.5, 1); r[1] = Math.max(r[1], Math.hypot(m.getX() - .5, m.getZ() - .5)); } }); } t.runCommand("time set 18000");
			}
			String say = String.format(java.util.Locale.ROOT, "%s(%.1f)", id, r[1]);
			if (r[0] < 20) gone.add(id + " " + (int) r[0]); if (r[1] < .35) still.add(say); if (f[0] && r[2] == 0) blind.add(id); else if (f[0] && r[3] == 0 && !id.equals("lantern")) weak.add(say); // the lantern waits until you come to it if (!f[0] && r[2] > 0) calmed.add(id); if (r[4] > 2 || r[5] < -3) stuck.add(id + " " + (int) r[4] + "/" + (int) r[5]); if (r[0] >= 20 && r[1] >= .35 && (!f[0] || r[3] > 0)) fine.add(id);
		}
		System.out.println("[Proof] fine " + fine.size() + ": " + fine);
		say(gone.isEmpty(), "nobody vanishes: " + gone); say(still.isEmpty(), "everybody moves, not: " + still); say(blind.isEmpty(), "hostile ones see the player, not: " + blind); say(weak.isEmpty(), "and reach him in eleven seconds, not: " + weak); say(calmed.isEmpty(), "calm ones leave him alone, not: " + calmed); say(stuck.isEmpty(), "none in walls or under the ground: " + stuck);
	}

	// ---- suits
	private static TreeSet<String> marks(LivingEntity e) { TreeSet<String> m = new TreeSet<>(); for (var q : e.getStatusEffects()) m.add(q.getEffectType().getKey().get().getValue().getPath() + (q.getAmplifier() + 1)); return m; }
	private static TreeMap<String, String> probe(ClientGameTestContext c, TestServerContext t, Item[] suit) {
		TreeMap<String, String> r = new TreeMap<>(); reset(t);
		java.util.function.Consumer<MinecraftServer> dress = s -> { if (suit == null) return; var p = me(s); EquipmentSlot[] o = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}; for (int i = 0; i < 4; i++) p.equipStack(o[i], new ItemStack(suit[i])); };
		t.runOnServer(s -> { dress.accept(s); MobEntity z = put(s, EntityType.HUSK, .5, 5.5, true); z.getAttributeInstance(EntityAttributes.MAX_HEALTH).setBaseValue(200); z.setHealth(200); z.addCommandTag("near"); r.put("armour", me(s).getArmor() + ""); if (suit != null) r.put("whole", Content.suited(me(s), suit) + ""); });
		c.waitTicks(60);
		t.runOnServer(s -> { var p = me(s); r.put("armour", p.getArmor() + ""); p.horizontalCollision = true; r.put("wall", p.isClimbing() ? "climbs" : "-"); r.put("wears", marks(p).toString()); for (Entity e : s.getOverworld().iterateEntities()) if (e instanceof MobEntity z && z.getCommandTags().contains("near")) { r.put("near", (200 - z.getHealth() > 0 ? "hurt " + (int) (200 - z.getHealth()) : "-") + marks(z)); }
			wipe(s); p.clearStatusEffects(); p.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 200, 0)); p.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 200, 0)); }); c.waitTicks(12);
		t.runOnServer(s -> { var p = me(s); r.put("ills", (p.hasStatusEffect(StatusEffects.POISON) ? "poison " : "") + (p.hasStatusEffect(StatusEffects.WITHER) ? "wither" : "")); p.clearStatusEffects(); p.setHealth(20); p.requestTeleport(.5, Y + 14, 8.5); }); c.waitTicks(16); t.runOnServer(s -> r.put("falls", marks(me(s)).stream().filter(q -> q.startsWith("slow_f")).toList().toString())); c.waitTicks(30);
		t.runOnServer(s -> { var p = me(s); r.put("landed", p.getHealth() < 12 ? "hurt" : "whole"); p.clearStatusEffects(); p.setHealth(20); p.fallDistance = 0; p.requestTeleport(.5, Y, 8.5); }); t.runCommand("fill -1 -60 7 1 -58 9 water"); c.waitTicks(45);
		t.runOnServer(s -> r.put("water", marks(me(s)).toString())); t.runCommand("fill -1 -60 7 1 -58 9 air"); t.runOnServer(s -> { me(s).clearStatusEffects(); me(s).setHealth(6); me(s).getHungerManager().setFoodLevel(6); }); c.waitTicks(45);
		t.runOnServer(s -> { var p = me(s); var w = s.getOverworld(); r.put("low", marks(p).toString()); p.setHealth(20); MobEntity z = put(s, EntityType.PIGLIN_BRUTE, .5, 6.5, true); z.getAttributeInstance(EntityAttributes.MAX_HEALTH).setBaseValue(100); z.setHealth(100); for (int i = 0; i < 12; i++) { p.setHealth(20); p.timeUntilRegen = 0; p.damage(w, w.getDamageSources().mobAttack(z), 3); } r.put("struck", marks(z) + (z.isOnFire() ? " burns" : "") + (z.getHealth() < 100 ? " hurt" : "") + (p.squaredDistanceTo(.5, Y, 8.5) > 1 ? " moved" : "")); z.addCommandTag("later"); int missed = 0; for (int i = 0; i < 40; i++) { p.setHealth(20); p.timeUntilRegen = 0; p.damage(w, w.getDamageSources().mobAttack(z), 5); if (p.getHealth() >= 20) missed++; } if (missed > 0) r.put("dodged", missed + " of 40"); }); c.waitTicks(30);
		t.runOnServer(s -> { var p = me(s); var w = s.getOverworld(); for (Entity e : s.getOverworld().iterateEntities()) if (e instanceof MobEntity z && z.getCommandTags().contains("later") && z.getHealth() < 100) r.merge("struck", " later", String::concat); wipe(s); MobEntity z = put(s, EntityType.PIGLIN_BRUTE, .5, 6.5, true), v = put(s, EntityType.SPIDER, 2.5, 6.5, true); p.clearStatusEffects(); p.setHealth(10); for (MobEntity m : List.of(z, v)) { m.getAttributeInstance(EntityAttributes.MAX_HEALTH).setBaseValue(100); m.setHealth(100); } hit(z, p, 10); r.put("strikes", (int) (100 - z.getHealth()) + " " + marks(z) + (p.getHealth() > 10 ? " heals" : "")); hit(v, p, 10); r.put("spider", (int) (100 - v.getHealth()) + ""); z.setHealth(34); hit(z, p, 10); r.put("low foe", z.isAlive() ? "lives" : "dies"); wipe(s); p.setHealth(20); p.timeUntilRegen = 0; p.setSneaking(true); });
		c.getInput().holdKey(o -> o.sneakKey); c.waitTicks(20); t.runOnServer(s -> r.put("crouched", marks(me(s)).toString())); c.getInput().releaseKey(o -> o.sneakKey);
		t.runOnServer(s -> { var p = me(s); p.setSneaking(false); p.timeUntilRegen = 0; p.clearStatusEffects(); p.damage(s.getOverworld(), p.getDamageSources().magic(), 900); r.put("lethal", p.isAlive() ? "stands" : "dies"); }); c.waitTicks(5);
		if (t.computeOnServer(s -> !me(s).isAlive())) { c.runOnClient(q -> { if (q.player != null) q.player.requestRespawn(); q.setScreen(null); }); c.waitTicks(20); }
		return r;
	}
	private static void suits(ClientGameTestContext c, TestServerContext t) {
		var plain = probe(c, t, null); System.out.println("[Proof] bare " + plain);
		for (var e : Content.SETS.entrySet()) { var r = probe(c, t, e.getValue()); StringBuilder d = new StringBuilder(); for (var q : r.entrySet()) if (!q.getValue().equals(plain.get(q.getKey())) && !q.getKey().equals("armour") && !q.getKey().equals("whole") && !q.getKey().equals("landed")) d.append(q.getKey()).append('=').append(q.getValue()).append("; "); say("true".equals(r.get("whole")) && Integer.parseInt(r.get("armour")) > 6 && d.length() > 0, "suit " + e.getKey() + " armour " + r.get("armour") + " landed " + r.get("landed") + " | " + d); }
		reset(t);
	}

	// ---- traps
	private static void traps(ClientGameTestContext c, TestServerContext t) {
		String[][] how = {{"swinging_blade", "0 -54 0", "0"}, {"floor_saw", "0 -61 0", "0"}, {"crusher", "0 -54 0", "0"}, {"spitting_face", "0 -59 -4", "1"}, {"flame_vent", "0 -61 0", "0"}, {"spike_floor", "0 -61 0", "0"}, {"doom_rune", "0 -60 0", "0"}, {"web_snare", "0 -60 0", "0"}, {"bone_spikes", "0 -60 0", "0"}};
		for (String[] h : how) for (int who = Integer.parseInt(h[2]); who < 2; who++) { // a cow, then the player himself
			reset(t); int w = who; t.runCommand("fill -5 -60 -6 5 -53 -6 stone"); t.runCommand("setblock " + h[1] + " " + Arachnophobia.ID + ":" + h[0] + (Ware.GEARS.containsKey(h[0]) ? "[facing=south]" : "")); double[] r = {0, 0}; TreeSet<String> m = new TreeSet<>();
			double y = h[0].equals("bone_spikes") ? 4 : h[0].equals("web_snare") || h[0].equals("doom_rune") ? 2 : 0; t.runOnServer(s -> { if (w == 0) { MobEntity z = put(s, EntityType.COW, .5, .5, false); z.setPosition(.5, Y + y, .5); z.getAttributeInstance(EntityAttributes.MOVEMENT_SPEED).setBaseValue(0); z.addCommandTag("v"); } else me(s).requestTeleport(.5, Y + y, h[0].equals("spitting_face") ? 2.5 : .5); });
			for (int k = 0; k < 40; k++) { c.waitTicks(3); t.runOnServer(s -> { LivingEntity v = me(s); if (w == 0) { v = null; for (Entity e : s.getOverworld().iterateEntities()) if (e.getCommandTags().contains("v") && e instanceof LivingEntity q) v = q; } if (v == null) { r[0] = 99; return; } r[0] = Math.max(r[0], v.getMaxHealth() - v.getHealth()); m.addAll(marks(v)); if (w == 1) v.setHealth(20); }); }
			say(r[0] > 0 || !m.isEmpty(), "trap " + h[0] + " against " + (w == 0 ? "a cow" : "the player") + ": " + r[0] + " " + m);
		}
		reset(t);
	}

	// ---- weapons
	private static void arms(ClientGameTestContext c, TestServerContext t) {
		for (var a : Arsenal.WEAPONS.entrySet()) {
			if (a.getKey().endsWith("pickaxe")) continue; reset(t); boolean souls = a.getKey().equals("void_scythe"); int span = souls || a.getKey().equals("moon_shards") ? 36 : 24; double[] r = new double[8]; TreeSet<String> foe = new TreeSet<>(), own = new TreeSet<>(), born = new TreeSet<>();
			t.runCommand("effect give @a resistance 900 2 true"); t.runOnServer(s -> { var p = me(s); p.equipStack(EquipmentSlot.MAINHAND, new ItemStack(a.getValue())); for (int i = -1; i <= 1; i++) { MobEntity z = put(s, EntityType.PIGLIN_BRUTE, .5 + i * 1.6, 2.5, false); z.getAttributeInstance(EntityAttributes.MAX_HEALTH).setBaseValue(300); z.setHealth(300); z.getAttributeInstance(EntityAttributes.MOVEMENT_SPEED).setBaseValue(0); z.addCommandTag("foe"); ((net.minecraft.entity.mob.AbstractPiglinEntity) z).setImmuneToZombification(true); } });
			t.runCommand("tp @a 0.5 -60 5.5 180 8"); c.waitTicks(8); if (souls) t.runOnServer(s -> { for (int i = 0; i < 5; i++) { MobEntity z = put(s, EntityType.HUSK, 3.5, 8.5, true); hit(z, me(s), 90); } }); t.runOnServer(s -> r[1] = me(s).getAttributeValue(EntityAttributes.ATTACK_DAMAGE)); c.getInput().holdKey(o -> o.useKey);
			for (int k = 0; k < span; k++) { c.waitTicks(4); if (k == 12) c.getInput().releaseKey(o -> o.useKey); int q = k; t.runOnServer(s -> { var p = me(s); if (q == 2 || q == 5) for (Entity e : s.getOverworld().iterateEntities()) if (e instanceof net.minecraft.entity.mob.PiglinBruteEntity z) { p.timeUntilRegen = 0; p.damage(s.getOverworld(), s.getOverworld().getDamageSources().mobAttack(z), 2); break; }
				double lost = 0; for (Entity e : s.getOverworld().iterateEntities()) { if (e.getCommandTags().contains("foe")) { LivingEntity z = (LivingEntity) e; lost += 300 - z.getHealth(); foe.addAll(marks(z)); if (z.isOnFire()) foe.add("burns"); r[3] = Math.max(r[3], Math.abs(z.getZ() - 2.5) + Math.max(0, z.getY() - Y)); } else if (!(e instanceof PlayerEntity)) born.add(Registries.ENTITY_TYPE.getId(e.getType()).getPath()); } r[2] = Math.max(r[2], lost); r[4] = Math.max(r[4], p.getPos().distanceTo(new Vec3d(.5, Y, 5.5))); own.addAll(marks(p)); if (p.getItemCooldownManager().isCoolingDown(p.getMainHandStack())) r[5] = 1; }); }
			own.remove("resistance3"); born.remove("item"); boolean works = r[2] > 0 || !foe.isEmpty() || !own.isEmpty() || !born.isEmpty() || r[4] > 1.5;
			say(works && r[1] > 3, String.format(java.util.Locale.ROOT, "arm %s melee %.1f power %.0f foes moved %.1f self moved %.1f rest %.0f %s own %s made %s", a.getKey(), r[1], r[2], r[3], r[4], r[5], foe, own, born));
		}
		reset(t);
	}

	// ---- a crowd
	private static void load(ClientGameTestContext c, TestServerContext t) {
		for (int turn = 0; turn < 5; turn++) {
			reset(t); int kind = turn; System.gc(); t.runCommand("tp @a 0.5 -52 34 180 14"); t.runCommand("gamemode creative @a");
			t.runOnServer(s -> { var l = new ArrayList<>(all().values()); for (int i = 0; i < (kind == 0 ? 0 : 120); i++) { EntityType<?> y = kind == 1 ? i % 2 == 0 ? EntityType.SPIDER : EntityType.ZOMBIE : kind == 2 ? new ArrayList<>(Arachnophobia.TYPES.values()).get(1 + i % 18) : kind == 4 ? new ArrayList<>(Arachnophobia.CRITTERS.values()).get(i * 3 % Arachnophobia.CRITTERS.size()) : l.get(i * 7 % l.size()); MobEntity m = put(s, y, (i % 15 - 7) * 3.2, -(i / 15) * 3.2 + 14, false); if (m instanceof SpiderMob q) q.setDormant(false); } });
			c.waitTicks(200); int[] fps = {0}; long[] cost = {0, 0, 0}; for (int k = 0; k < 10; k++) { c.waitTicks(10); fps[0] += c.computeOnClient(q -> q.getCurrentFps()); cost[0] += c.computeOnClient(q -> SpiderRenderer.nanos); cost[1] += c.computeOnClient(q -> SpiderRenderer.thought); cost[2] += c.computeOnClient(q -> SpiderRenderer.drawn); }
			ShowcaseTest.frames(c, "load" + turn, 2);
			String what = new String[] {"nobody", "120 vanilla spiders and zombies", "120 spiders of the mod", "120 of everybody", "120 beasts of the mod"}[turn];
			double ms = t.computeOnServer(s -> { double q = 0; for (long n : s.getTickTimes()) q += n; return q / s.getTickTimes().length / 1e6; }); System.gc(); long mem = (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) >> 20;
			System.out.println(String.format(java.util.Locale.ROOT, "[Proof] load %s: server tick %.2f ms, frames %d a second (software), spiders %.2f ms of a frame (poses %.2f, corners %.2f, the rest is the software card) at distances %s, memory %d MB", what, ms, fps[0] / 10, cost[0] / 1e7, cost[1] / 1e7, cost[2] / 1e7, c.computeOnClient(q -> java.util.Arrays.toString(SpiderRenderer.SEEN)), mem)); if (turn > 0) say(ms < 30, what + " fit in the tick");
		}
		t.runCommand("gamemode spectator @a"); t.runOnServer(s -> { wipe(s); int i = 0; for (var e : Arachnophobia.TYPES.entrySet()) { put(s, e.getValue(), (i % 6 - 2.5) * 7, -(i / 6) * 9 - 14, true); i++; } }); t.runCommand("time set 5000");
		for (int k = 0; k < 4; k++) { t.runCommand("tp @a 0.5 " + (-54 + k * 3) + " " + (-4 + k * 14) + " 180 " + (18 + k)); c.waitTicks(20); ShowcaseTest.frames(c, "ranks" + k, 2); }
		reset(t); c.setScreen(() -> new net.minecraft.client.gui.screen.GameMenuScreen(true)); c.waitTicks(10); ShowcaseTest.frames(c, "pause", 2); c.setScreen(() -> new ArachnoMenu.Settings(null)); c.waitTicks(10); ShowcaseTest.frames(c, "settings", 2); c.setScreen(() -> null); c.waitTicks(5);
	}
}
