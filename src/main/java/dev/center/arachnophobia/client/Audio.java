package dev.center.arachnophobia.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import dev.center.arachnophobia.Arachnophobia;
import dev.center.arachnophobia.Net;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ClientBossBar;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.sound.MovingSoundInstance;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.RaycastContext;

/** Music of the hunt, a heart that knows before you do, and sounds only you can hear. */
public final class Audio {
	private Audio() { }

	/** The boss bar overlay lets us look at what is on the screen. */
	public interface Bars { Map<UUID, ClientBossBar> arachnophobia$bars(); }

	/** A loop that glides in and out. */
	private static final class Loop extends MovingSoundInstance {
		float want = 1; final float glide;
		Loop(String name, SoundCategory c, float glide, boolean again) { super(Arachnophobia.sound(name), c, SoundInstance.createRandom()); this.glide = glide; repeat = again; repeatDelay = 0; volume = .002f; relative = true; attenuationType = AttenuationType.NONE; }
		@Override public void tick() { volume += Math.max(-glide, Math.min(glide, want - volume)); if (want <= 0 && volume <= .003f) setDone(); }
		@Override public boolean shouldAlwaysPlay() { return true; }
	}
	/** Runs past, overhead or along a wall. */
	private static final class Passing extends MovingSoundInstance {
		private final Vec3d from, to; private final int life; private int t;
		Passing(String name, Vec3d from, Vec3d to, int life, float volume, float pitch) { super(Arachnophobia.sound(name), SoundCategory.AMBIENT, SoundInstance.createRandom()); this.from = from; this.to = to; this.life = life; this.volume = volume; this.pitch = pitch; x = from.x; y = from.y; z = from.z; }
		@Override public void tick() { if (++t > life) { setDone(); return; } Vec3d p = from.lerp(to, t / (double) life); x = p.x; y = p.y; z = p.z; }
	}

	private static Loop music, lair;
	private static String playing;
	private static long lastBar;
	static boolean inLair;
	private static int beat, follow;
	private static double walked, lastX, lastZ;
	private static final List<Object[]> echo = new ArrayList<>(); // tick, position

	private static void play(MinecraftClient c, SoundInstance s) { c.getSoundManager().play(s); }
	static void flat(String name, float volume, float pitch) { MinecraftClient c = MinecraftClient.getInstance(); play(c, new PositionedSoundInstance(Arachnophobia.sound(name).id(), SoundCategory.AMBIENT, volume, pitch, SoundInstance.createRandom(), false, 0, SoundInstance.AttenuationType.NONE, 0, 0, 0, true)); }
	private static void at(MinecraftClient c, SoundEvent e, Vec3d p, float volume, float pitch) { play(c, new PositionedSoundInstance(e, SoundCategory.AMBIENT, volume, pitch, SoundInstance.createRandom(), p.x, p.y, p.z)); }
	private static void at(MinecraftClient c, String name, Vec3d p, float volume, float pitch) { at(c, Arachnophobia.sound(name), p, volume, pitch); }

	static void stop() { if (music != null) music.want = 0; if (lair != null) lair.want = 0; music = lair = null; playing = null; inLair = false; echo.clear(); follow = 0; }

	static void tick(MinecraftClient c) {
		ClientPlayerEntity p = c.player;
		if (p == null || c.world == null) { if (music != null || lair != null) stop(); return; }
		if (c.isPaused()) return;
		String want = null;
		for (ClientBossBar b : ((Bars) c.inGameHud.getBossBarHud()).arachnophobia$bars().values()) {
			Overlay.Style s = Overlay.styleOf(b, true);
			if (s == null) continue;
			String m = s.id().equals("voidmother") ? "music_final" : s.tier() > 0 ? "music_boss" : "music_mini";
			if (want == null || m.compareTo(want) == 0 || s.tier() > 0) want = m;
			lastBar = c.world.getTime();
		}
		if (want == null && playing != null && Math.abs(c.world.getTime() - lastBar) < 60) want = playing; // the bar blinks off during a scene, the music does not
		if (!Config.I.music) want = null;
		if (!java.util.Objects.equals(want, playing)) {
			if (music != null) music.want = 0;
			music = null; playing = want;
			if (want != null) play(c, music = new Loop(want, SoundCategory.MUSIC, .025f, true));
		}
		if (music != null) { if (p.age % 10 == 0) c.getMusicTracker().stop(); music.want = Cinema.active() ? .75f : 1; }
		boolean hum = inLair && music == null;
		if (hum && lair == null) play(c, lair = new Loop("amb_lair", SoundCategory.AMBIENT, .012f, true));
		if (lair != null) { lair.want = hum ? .7f : 0; if (!hum) lair = null; }

		float hurt = p.getHealth() / p.getMaxHealth(), fear = Math.max(Math.max(Atmosphere.threat * .9f, (Atmosphere.fear() - .3f) * 1.1f), hurt < .35f ? 1 - hurt : 0);
		if (fear > .25f && p.isAlive() && !p.isCreative() && !p.isSpectator() && --beat <= 0) { beat = Math.round(34 - 19 * Math.min(1, fear)); flat("heart", .16f + .5f * Math.min(1, fear), .92f + .16f * Math.min(1, fear)); }
		echo(c, p);
	}

	/** Steps behind you, in time with yours, and one too many when you stop. */
	private static void echo(MinecraftClient c, ClientPlayerEntity p) {
		double dx = p.getX() - lastX, dz = p.getZ() - lastZ, d = Math.hypot(dx, dz); lastX = p.getX(); lastZ = p.getZ();
		if (follow > 0) {
			follow--;
			if (d < 2 && p.isOnGround()) walked += d;
			if (walked > 2.1) { walked = 0; Vec3d back = Vec3d.fromPolar(0, p.getYaw()).multiply(-4.5); echo.add(new Object[] {p.age + 8, p.getPos().add(back)}); }
			if (Math.abs(net.minecraft.util.math.MathHelper.wrapDegrees(p.getYaw() - from)) > 95) { follow = 0; echo.clear(); }
		}
		for (int i = echo.size() - 1; i >= 0; i--) if ((int) echo.get(i)[0] <= p.age) {
			Vec3d at = (Vec3d) echo.remove(i)[1]; BlockSoundGroup g = c.world.getBlockState(BlockPos.ofFloored(at).down()).getSoundGroup();
			at(c, g.getStepSound(), at, .35f, .82f); at(c, "step_small", at, .5f, .8f);
		}
	}
	private static float from;

	static void haunt(int what) {
		MinecraftClient c = MinecraftClient.getInstance();
		ClientPlayerEntity p = c.player;
		if (p == null || c.world == null || Cinema.active()) return;
		Random r = c.world.random;
		Vec3d eye = p.getEyePos(), look = Vec3d.fromPolar(0, p.getYaw()), side = new Vec3d(-look.z, 0, look.x).multiply(r.nextBoolean() ? 1 : -1);
		float pitch = .92f + r.nextFloat() * .16f;
		switch (what) {
			case Net.Haunt.BREATH -> { at(c, "h_breath", eye.subtract(look.multiply(.8)).add(side.multiply(.35)), .9f, pitch); }
			case Net.Haunt.RUN -> { double up = 1; while (up < 9 && c.world.getBlockState(BlockPos.ofFloored(eye.add(0, up, 0))).isAir()) up += 1; Vec3d a = look.multiply(-9).add(side.multiply(3)), b = look.multiply(8).subtract(side.multiply(4)); play(c, new Passing("h_run", eye.add(a).add(0, up, 0), eye.add(b).add(0, up, 0), 34, 1.1f, pitch)); }
			case Net.Haunt.KNOCK, Net.Haunt.SCRATCH -> { Vec3d w = wall(c, p, side.subtract(look.multiply(.6)).normalize(), 12); at(c, what == Net.Haunt.KNOCK ? "h_knock" : "h_scratch", w, .9f, pitch); }
			case Net.Haunt.CRY -> at(c, "h_cry", eye.add(look.multiply(6)).add(side.multiply(11)), 1.3f, pitch);
			case Net.Haunt.LAUGH -> at(c, "h_laugh", eye.subtract(look.multiply(7)).add(side.multiply(3)), .9f, pitch);
			case Net.Haunt.SCREAM -> at(c, "h_scream", eye.add(side.multiply(26)).add(look.multiply(10)), 2.2f, pitch);
			case Net.Haunt.CREAK -> at(c, "h_creak", eye.add(side.multiply(6)).add(0, 3, 0), .9f, pitch);
			case Net.Haunt.MOAN -> at(c, "h_moan", eye.add(side.multiply(14)).subtract(look.multiply(8)), 1.4f, pitch);
			case Net.Haunt.WHISPER -> { at(c, "h_whisper", eye.add(side.multiply(.6)).subtract(look.multiply(.3)), .9f, pitch); Overlay.whisper(r.nextInt(14)); }
			case Net.Haunt.FOLLOW -> { follow = 20 * 14; from = p.getYaw(); walked = 0; }
			default -> { }
		}
	}

	private static Vec3d wall(MinecraftClient c, ClientPlayerEntity p, Vec3d dir, double far) {
		Vec3d a = p.getEyePos(), b = a.add(dir.multiply(far));
		HitResult h = c.world.raycast(new RaycastContext(a, b, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, p));
		return h.getType() == HitResult.Type.MISS ? a.add(dir.multiply(6)) : h.getPos();
	}
}
