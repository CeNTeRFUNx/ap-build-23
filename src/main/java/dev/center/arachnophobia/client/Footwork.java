package dev.center.arachnophobia.client;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import dev.center.arachnophobia.Arachnophobia;
import dev.center.arachnophobia.Arsenal;
import dev.center.arachnophobia.Net;
import dev.center.arachnophobia.Vigor;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** The roll as it is asked for and seen, and the two thin lines under the crosshair: breath and force. */
public final class Footwork {
	private Footwork() { }
	private static final double LONG = 10;
	private record Roll(double from, float yaw) { }
	private static final Map<Integer, Roll> ROLLS = new HashMap<>();
	private static KeyBinding key;
	private static long last = -999;
	private static float breath = 100, force = 100, seen;

	static void register() {
		key = KeyBindingHelper.registerKeyBinding(new KeyBinding("key." + Arachnophobia.ID + ".roll", org.lwjgl.glfw.GLFW.GLFW_KEY_R, "key.categories.movement"));
		ClientPlayNetworking.registerGlobalReceiver(Net.Breath.ID, (p, c) -> c.client().execute(() -> { Vigor.breath = p.breath(); Vigor.force = p.force(); }));
		ClientPlayNetworking.registerGlobalReceiver(Net.Rolled.ID, (p, c) -> c.client().execute(() -> { if (ROLLS.size() > 40) ROLLS.clear(); ROLLS.putIfAbsent(p.entity(), new Roll(Cinema.now(), p.yaw())); }));
		ClientTickEvents.END_CLIENT_TICK.register(c -> { while (key.wasPressed()) roll(c); ROLLS.values().removeIf(r -> Cinema.now() - r.from > LONG || Cinema.now() < r.from - 2); });
		ItemTooltipCallback.EVENT.register((s, context, type, lines) -> {
			if (!Vigor.weapon(s)) return; String k = "blow." + Arachnophobia.ID + "."; if (!Screen.hasShiftDown()) { lines.add(Text.translatable(k + "more").formatted(Formatting.DARK_GRAY)); return; }
			lines.add(Text.translatable(k + (Vigor.pole(s) ? "lunge.pole" : "lunge")).formatted(Formatting.GRAY)); lines.add(Text.translatable(k + (Vigor.blunt(s) ? "heavy.blunt" : s.getItem() instanceof net.minecraft.item.AxeItem ? "heavy.axe" : "heavy")).formatted(Formatting.GRAY)); lines.add(Text.translatable(k + "spin").formatted(Formatting.GRAY));
		});
	}

	static void roll(MinecraftClient c) {
		var p = c.player; if (p == null || c.currentScreen != null || Cinema.active() || !p.isOnGround() || p.hasVehicle() || p.isTouchingWater() || p.isSpectator() || !ClientPlayNetworking.canSend(Net.Roll.ID)) return; long now = p.getWorld().getTime(); if (now - last >= 0 && now - last < Vigor.PAUSE) return;
		if (!p.isCreative() && Vigor.breath < Vigor.ROLL) { seen = 1.6f; return; } last = now; float f = Math.signum(p.input.movementForward), s = Math.signum(p.input.movementSideways); if (f == 0 && s == 0) f = 1;
		double a = Math.toRadians(p.getYaw()), x = s * Math.cos(a) - f * Math.sin(a), z = f * Math.cos(a) + s * Math.sin(a), l = Math.hypot(x, z); float yaw = (float) Math.toDegrees(Math.atan2(-x, z)); p.setVelocity(x / l * .92, .16, z / l * .92); ROLLS.put(p.getId(), new Roll(Cinema.now(), yaw)); ClientPlayNetworking.send(new Net.Roll(yaw));
	}

	/** 0..1 through the roll, or -1. */
	private static double through(int id) { Roll r = ROLLS.get(id); if (r == null) return -1; double t = (Cinema.now() - r.from) / LONG; return t < 0 || t > 1 ? -1 : t; }
	/** The eye goes down with the head, and up again. */
	public static float dip(Entity e) { double t = e == null ? -1 : through(e.getId()); return t < 0 ? 0 : (float) Math.sin(Math.PI * t); }

	/** Over the head, in the way he rolls: forward is -z here. */
	/** Lying on a couch: null if he does not. */
	static boolean lies(int id) { var w = MinecraftClient.getInstance().world; return w != null && w.getEntityById(id) instanceof Entity e && e.getVehicle() instanceof dev.center.arachnophobia.Couch.Seat q && q.lies(); }
	public static void tumble(PlayerEntityRenderState s, MatrixStack m) {
		if (lies(s.id)) { m.translate(0, .64f, -.95f); m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90)); return; }
		double t = through(s.id); if (t < 0) return; float side = MathHelper.wrapDegrees(ROLLS.get(s.id).yaw - s.bodyYaw), low = (float) Math.sin(Math.PI * t) * .28f; double e = t * t * (3 - 2 * t);
		m.translate(0, .75f - low, 0); m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-side)); m.multiply(RotationAxis.POSITIVE_X.rotationDegrees((float) (-360 * e))); m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side)); m.translate(0, -.75f, 0);
	}
	public static void pose(BipedEntityModel<?> b, BipedEntityRenderState state) {
		if (state instanceof PlayerEntityRenderState q && state.hasVehicle && lies(q.id)) { b.leftLeg.setAngles(0, 0, -.06f); b.rightLeg.setAngles(0, 0, .06f); b.leftArm.setAngles(-.12f, 0, -.1f); b.rightArm.setAngles(-2.9f, .35f, 0); b.head.pitch = -.1f; b.hat.copyTransform(b.head); return; }
		double t = state instanceof PlayerEntityRenderState s ? through(s.id) : -1; if (t < 0) return; float k = (float) Math.min(1, Math.sin(Math.PI * t) * 1.6);
		b.leftLeg.pitch = MathHelper.lerp(k, b.leftLeg.pitch, -1.75f); b.rightLeg.pitch = MathHelper.lerp(k, b.rightLeg.pitch, -1.55f); b.leftArm.pitch = MathHelper.lerp(k, b.leftArm.pitch, -1.25f); b.rightArm.pitch = MathHelper.lerp(k, b.rightArm.pitch, -1.25f); b.leftArm.yaw = MathHelper.lerp(k, b.leftArm.yaw, .45f); b.rightArm.yaw = MathHelper.lerp(k, b.rightArm.yaw, -.45f); b.head.pitch = MathHelper.lerp(k, b.head.pitch, .75f);
		b.hat.copyTransform(b.head);
	}

	static void hud(DrawContext c, int w, int h) {
		var p = MinecraftClient.getInstance().player; if (p == null || p.isCreative() || p.isSpectator() || MinecraftClient.getInstance().options.hudHidden) return;
		breath += (Vigor.breath - breath) * .2f; force += (Vigor.force - force) * .2f; boolean arm = p.getMainHandStack().getItem() instanceof Arsenal.Relic; seen = breath < 99 || arm && force < 99 ? Math.min(1.6f, seen + .12f) : Math.max(0, seen - .03f); if (seen <= .02f) return;
		float a = Math.min(1, seen); int x = w / 2 - 22, y = h / 2 + 14; line(c, x, y, breath / 100, Vigor.breath < Vigor.ROLL ? 0xE2604A : 0xF0C662, a); if (arm || force < 99) line(c, x, y + 5, force / 100, 0x6FB8FF, a);
	}
	private static void line(DrawContext c, int x, int y, float part, int color, float a) { int k = (int) (a * 255); c.fill(x - 1, y - 1, x + 45, y + 3, ColorHelper.getArgb(k * 3 / 4, 18, 11, 7)); int n = Math.round(44 * MathHelper.clamp(part, 0, 1)); c.fill(x, y, x + n, y + 2, k << 24 | color); c.fill(x, y, x + n, y + 1, k / 3 << 24 | 0xFFFFFF); }
}
