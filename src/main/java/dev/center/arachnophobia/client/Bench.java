package dev.center.arachnophobia.client;

import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import dev.center.arachnophobia.Arachnophobia;
import dev.center.arachnophobia.Kind;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;

/** /arachnobench: how many frames this very computer draws with nobody around, with forty common mobs and with forty of ours. */
final class Bench {
	private Bench() { }
	private static final String TAG = "arachnobench";
	private static final String[] WHAT = {"nobody", "40 vanilla spiders", "40 spiders of the mod", "40 beasts of the mod"};
	private static final int REST = 2_000, SPAN = 7_000;
	private static int phase = -1; private static long began, last; private static double spiders; private static final List<Long> FRAMES = new ArrayList<>(); private static final StringBuilder TOLD = new StringBuilder();

	static void register() {
		ClientCommandRegistrationCallback.EVENT.register((d, r) -> d.register(ClientCommandManager.literal("arachnobench").executes(c -> { MinecraftClient q = c.getSource().getClient(); if (q.getServer() == null || phase >= 0) { c.getSource().sendError(Text.translatable("bench.arachnophobia_nightmare.alone")); return 0; } TOLD.setLength(0); phase = 0; begin(q); return 1; })));
		WorldRenderEvents.END.register(x -> { if (phase >= 0) frame(MinecraftClient.getInstance()); });
	}
	private static void begin(MinecraftClient c) {
		began = System.currentTimeMillis(); last = 0; FRAMES.clear(); spiders = 0; int p = phase; if (c.player == null) return; c.player.sendMessage(Text.translatable("bench.arachnophobia_nightmare.run", p + 1, WHAT.length).formatted(Formatting.GRAY), true);
		Vec3d at = c.player.getPos(), way = c.player.getRotationVec(1).multiply(1, 0, 1).normalize(); var key = c.world.getRegistryKey();
		c.getServer().execute(() -> {
			ServerWorld w = c.getServer().getWorld(key); if (w == null) return; sweep(w); if (p == 0) return;
			var ours = new ArrayList<EntityType<?>>(); for (Kind k : Kind.values()) if (!k.boss && k != Kind.LEVIATHAN) ours.add(Arachnophobia.TYPES.get(k)); var beasts = new ArrayList<EntityType<?>>(); Arachnophobia.CRITTERS.forEach((s, t) -> { if (!s.mini && !s.folk()) beasts.add(t); });
			for (int i = 0; i < 40; i++) {
				EntityType<?> t = p == 1 ? EntityType.SPIDER : p == 2 ? ours.get(i % ours.size()) : beasts.get(i * 3 % beasts.size()); if (!(t.create(w, SpawnReason.COMMAND) instanceof MobEntity m)) continue;
				double f = 6 + i / 8 * 4, s = (i % 8 - 3.5) * 3; BlockPos b = BlockPos.ofFloored(at.x + way.x * f - way.z * s, 0, at.z + way.z * f + way.x * s); m.refreshPositionAndAngles(b.getX() + .5, w.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, b.getX(), b.getZ()), b.getZ() + .5, 0, 0);
				m.setAiDisabled(true); m.setInvulnerable(true); m.setSilent(true); m.addCommandTag(TAG); w.spawnEntity(m);
			}
		});
	}
	private static void sweep(ServerWorld w) { List<Entity> l = new ArrayList<>(); w.iterateEntities().forEach(e -> { if (e.getCommandTags().contains(TAG)) l.add(e); }); l.forEach(Entity::discard); }
	private static void frame(MinecraftClient c) {
		long now = System.nanoTime(), ran = System.currentTimeMillis() - began; if (ran < REST) { last = now; return; } if (last != 0) FRAMES.add(now - last); last = now; spiders += SpiderRenderer.nanos;
		if (ran < REST + SPAN) return;
		long[] f = FRAMES.stream().mapToLong(v -> v).sorted().toArray(); double sum = Arrays.stream(f).sum(); String line = f.length == 0 ? "no frames" : String.format(Locale.ROOT, "%s: %.0f fps, slowest 1%% %.0f fps, spiders %.2f ms of %.2f ms a frame", WHAT[phase], f.length / (sum / 1e9), 1e9 / f[(int) (f.length * .99)], spiders / f.length / 1e6, sum / f.length / 1e6); TOLD.append(line).append('\n'); if (c.player != null) c.player.sendMessage(Text.literal(line), false);
		if (++phase < WHAT.length) { begin(c); return; } phase = -1; c.getServer().execute(() -> { for (ServerWorld w : c.getServer().getWorlds()) sweep(w); });
		String head = "Arachnophobia " + FabricLoader.getInstance().getModContainer(Arachnophobia.ID).map(m -> m.getMetadata().getVersion().getFriendlyString()).orElse("?") + "\nGPU " + org.lwjgl.opengl.GL11.glGetString(org.lwjgl.opengl.GL11.GL_RENDERER) + "\nwindow " + c.getWindow().getFramebufferWidth() + "x" + c.getWindow().getFramebufferHeight() + ", view distance " + c.options.getViewDistance().getValue() + ", limit " + c.options.getMaxFps().getValue() + ", vsync " + c.options.getEnableVsync().getValue() + ", shaders " + Atmosphere.shaders() + ", memory " + (Runtime.getRuntime().maxMemory() >> 20) + " MB, detail " + Config.I.detail + "\n";
		try { Files.writeString(FabricLoader.getInstance().getGameDir().resolve("arachnophobia-bench.txt"), head + TOLD); } catch (IOException e) { System.err.println("[Arachnophobia] bench: " + e); }
		if (c.player != null) c.player.sendMessage(Text.translatable("bench.arachnophobia_nightmare.done").formatted(Formatting.GOLD), false);
	}
}
