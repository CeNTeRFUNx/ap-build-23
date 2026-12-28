package dev.center.arachnophobia.client;

import java.io.IOException;
import java.io.Reader;
import java.util.HashMap;
import java.util.Map;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.center.arachnophobia.Arachnophobia;
import dev.center.arachnophobia.Net;
import dev.center.arachnophobia.Titan;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.event.client.player.ClientPreAttackCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** The giant weapons as they are held and swung: a pose of the whole body from outside, a path of its own before the eyes. */
public final class Heavy {
	private Heavy() { }
	private record Swing(Titan.Move move, double from) { }
	private static final Map<Integer, Swing> SWINGS = new HashMap<>();
	private static double now(float delta) { MinecraftClient c = MinecraftClient.getInstance(); return c.world == null ? 0 : c.world.getTime() + (Cinema.testDelta >= 0 ? Cinema.testDelta : delta); }

	/** From outside: part of the time, arms pitch and yaw, body yaw, weapon against the arm, weapon about its shaft; degrees. From within: where the grip is, pitch, yaw, about the shaft. */
	private record Pose(float[][] out, float[][] in) { }
	private static final float[] REST = {-58, -8, 0, 30, 0}, HAND = {.62f, -.86f, -1.12f, -4, 14, 0};
	private static float[][] keys(float[]... k) { return k; }
	private static float[] k(float... v) { return v; }
	private static float[] rest(float t) { return k(t, REST[0], REST[1], REST[2], REST[3], REST[4]); }
	private static float[] hand(float t) { return k(t, HAND[0], HAND[1], HAND[2], HAND[3], HAND[4], HAND[5]); }
	private static final Map<Titan.Move, Pose> POSES = new HashMap<>();
	static {
		POSES.put(Titan.Move.SWEEP, new Pose(keys(rest(0), k(.32f, -82, -10, 72, 160, 90), k(.42f, -84, -10, 30, 168, 90), k(.56f, -80, -10, -78, 164, 90), k(.70f, -74, -10, -82, 158, 90), rest(1)),
				keys(hand(0), k(.32f, .72f, -.62f, -.86f, -78, -78, 90), k(.42f, .42f, -.52f, -.98f, -84, -24, 90), k(.56f, -.42f, -.56f, -.92f, -80, 86, 90), k(.70f, -.55f, -.72f, -.80f, -70, 104, 90), hand(1))));
		POSES.put(Titan.Move.BACK, new Pose(keys(rest(0), k(.32f, -80, -10, -76, 160, -90), k(.42f, -84, -10, -26, 168, -90), k(.56f, -80, -10, 70, 164, -90), k(.70f, -76, -10, 74, 158, -90), rest(1)),
				keys(hand(0), k(.32f, -.40f, -.62f, -.86f, -78, 88, -90), k(.42f, -.10f, -.52f, -.98f, -84, 24, -90), k(.56f, .60f, -.56f, -.92f, -80, -76, -90), k(.70f, .72f, -.72f, -.80f, -70, -92, -90), hand(1))));
		POSES.put(Titan.Move.SLAM, new Pose(keys(rest(0), k(.34f, -178, -4, 8, 62, 0), k(.40f, -160, -4, 4, 80, 0), k(.48f, -52, -4, -4, 142, 0), k(.70f, -48, -4, -4, 140, 0), rest(1)),
				keys(hand(0), k(.34f, .34f, -.30f, -.92f, 82, 6, 0), k(.40f, .28f, -.22f, -1.0f, 30, 4, 0), k(.48f, .16f, -.62f, -1.10f, -104, 0, 0), k(.70f, .16f, -.66f, -1.08f, -106, 0, 0), hand(1))));
		POSES.put(Titan.Move.THRUST, new Pose(keys(rest(0), k(.30f, 18, -6, 46, 70, 0), k(.42f, -90, -8, -28, 180, 0), k(.62f, -88, -8, -26, 178, 0), rest(1)),
				keys(hand(0), k(.30f, .52f, -.58f, -.34f, -86, -4, 0), k(.42f, .22f, -.44f, -1.62f, -89, 3, 0), k(.62f, .24f, -.46f, -1.52f, -88, 3, 0), hand(1))));
		POSES.put(Titan.Move.SPIN, new Pose(keys(rest(0), k(.16f, -82, -10, 40, 166, 90), k(.22f, -86, -10, 0, 170, 90), k(.86f, -86, -10, 0, 170, 90), k(.92f, -76, -10, -30, 158, 90), rest(1)),
				keys(hand(0), k(.16f, .62f, -.60f, -.86f, -80, -70, 90), k(.22f, .20f, -.54f, -.92f, -84, 20, 90), k(.86f, .20f, -.54f, -.92f, -84, 1460, 90), k(.92f, -.2f, -.7f, -.86f, -74, 1500, 90), k(1, HAND[0], HAND[1], HAND[2], HAND[3], 1440 + HAND[4], HAND[5]))));
		POSES.put(Titan.Move.LEAP, new Pose(keys(rest(0), k(.12f, -20, -6, 0, 20, 0), k(.28f, -182, -4, 0, 58, 0), k(.54f, -184, -4, 0, 56, 0), k(.60f, -46, -4, 0, 142, 0), k(.82f, -44, -4, 0, 140, 0), rest(1)),
				keys(hand(0), k(.12f, .5f, -1.1f, -1.0f, -20, 6, 0), k(.28f, .30f, -.20f, -.92f, 84, 4, 0), k(.54f, .30f, -.18f, -.92f, 88, 4, 0), k(.60f, .10f, -.66f, -1.14f, -108, 0, 0), k(.82f, .10f, -.70f, -1.10f, -110, 0, 0), hand(1))));
		POSES.put(Titan.Move.HOOK, new Pose(keys(rest(0), k(.26f, -150, -6, 30, 70, 0), k(.38f, -92, -6, -10, 176, 0), k(.50f, -90, -6, -10, 176, 0), k(.66f, -30, -6, 50, 120, 90), k(.74f, -82, -8, -64, 164, 90), rest(1)),
				keys(hand(0), k(.26f, .52f, -.40f, -.8f, 40, -10, 0), k(.38f, .20f, -.42f, -1.56f, -92, 2, 0), k(.50f, .20f, -.44f, -1.5f, -92, 2, 0), k(.66f, .70f, -.70f, -.62f, -80, -66, 90), k(.74f, -.40f, -.56f, -.92f, -80, 80, 90), hand(1))));
		POSES.put(Titan.Move.DASH, new Pose(keys(rest(0), k(.20f, 14, -6, 36, 74, 0), k(.28f, -88, -8, -22, 178, 0), k(.76f, -88, -8, -22, 178, 0), rest(1)),
				keys(hand(0), k(.20f, .50f, -.58f, -.36f, -86, -4, 0), k(.28f, .24f, -.44f, -1.5f, -89, 2, 0), k(.76f, .24f, -.44f, -1.5f, -89, 2, 0), hand(1))));
	}
	/** Blows snap, the way there and back is eased. */
	private static float[] at(float[][] keys, float t) {
		int i = 0; while (i < keys.length - 2 && keys[i + 1][0] <= t) i++; float[] a = keys[i], b = keys[i + 1]; float u = MathHelper.clamp((t - a[0]) / Math.max(1e-4f, b[0] - a[0]), 0, 1); u = b[0] - a[0] < .15f ? u : u * u * (3 - 2 * u);
		float[] o = new float[a.length - 1]; for (int j = 0; j < o.length; j++) o[j] = a[j + 1] + (b[j + 1] - a[j + 1]) * u; return o;
	}
	private static float part(int entity, float delta, Titan.Move[] out) { Swing s = SWINGS.get(entity); if (s == null) return -1; double t = (now(delta) - s.from) / s.move.ticks; if (t < 0 || t >= 1) { if (t >= 1.5 || t < -1) SWINGS.remove(entity); return -1; } out[0] = s.move; return (float) t; }

	// ---- the models
	private record Shape_(ModelPart part, Identifier skin, Identifier glow) { }
	private static final Map<String, Shape_> MODELS = new HashMap<>();
	private static float f(JsonArray a, int i) { return a.get(i).getAsFloat(); }
	private static Shape_ model(String name) {
		return MODELS.computeIfAbsent(name, n -> {
			Identifier file = Arachnophobia.id("fauna/titan_" + n + ".json");
			try (Reader in = MinecraftClient.getInstance().getResourceManager().openAsReader(file)) {
				JsonObject o = JsonParser.parseReader(in).getAsJsonObject(); ModelData data = new ModelData(); Map<String, ModelPartData> made = new HashMap<>(); made.put("", data.getRoot());
				for (JsonElement e : o.getAsJsonArray("parts")) {
					JsonObject p = e.getAsJsonObject(); ModelPartBuilder b = ModelPartBuilder.create();
					for (JsonElement q : p.getAsJsonArray("boxes")) { JsonArray uv = q.getAsJsonObject().getAsJsonArray("uv"), c = q.getAsJsonObject().getAsJsonArray("box"); b.uv(uv.get(0).getAsInt(), uv.get(1).getAsInt()).cuboid(f(c, 0), f(c, 1), f(c, 2), f(c, 3), f(c, 4), f(c, 5)); }
					JsonArray t = p.getAsJsonArray("pivot"), r = p.getAsJsonArray("rot"); made.put(p.get("name").getAsString(), made.get(p.get("parent").getAsString()).addChild(p.get("name").getAsString(), b, ModelTransform.of(f(t, 0), f(t, 1), f(t, 2), f(r, 0), f(r, 1), f(r, 2))));
				}
				return new Shape_(TexturedModelData.of(data, o.get("tw").getAsInt(), o.get("th").getAsInt()).createModel(), Arachnophobia.id("textures/entity/fauna/titan_" + n + ".png"), Arachnophobia.id("textures/entity/fauna/titan_" + n + "_glow.png"));
			} catch (IOException e) { throw new IllegalStateException("Cannot read " + file, e); }
		});
	}
	static void draw(String name, MatrixStack m, VertexConsumerProvider v, int light, boolean glint) {
		Shape_ s = model(name); s.part.render(m, net.minecraft.client.render.item.ItemRenderer.getArmorGlintConsumer(v, RenderLayer.getArmorCutoutNoCull(s.skin), glint), light, OverlayTexture.DEFAULT_UV); s.part.render(m, v.getBuffer(RenderLayer.getEyes(s.glow)), 15728880, OverlayTexture.DEFAULT_UV);
	}

	/** Something that sails: the canvas fills with the wind, the flag never rests. */
	static void sail(String name, MatrixStack m, VertexConsumerProvider v, int light, float wind, float age, boolean plated, boolean bare) {
		ModelPart p = model(name).part; if (p.hasChild("plating")) p.getChild("plating").visible = plated; for (int i = 0; i < 4; i++) if (p.hasChild("sail" + i)) { ModelPart q = p.getChild("sail" + i); q.visible = !bare; if (!name.equals("sailboat")) { q.zScale = wind * (1 + .06f * MathHelper.sin(age * .11f + i)); q.pitch = -.03f * wind; } else q.yaw = .05f * MathHelper.sin(age * .06f) + .22f * (wind - .35f); }
		p.getChild("flag").visible = !bare; p.getChild("flag").yaw = .35f * MathHelper.sin(age * .16f); draw(name, m, v, light, false);
	}

	// ---- from outside
	/** After the game has set the limbs of any human figure. */
	public static void pose(BipedEntityModel<?> model, BipedEntityRenderState state) {
		if (!(state instanceof PlayerEntityRenderState p) || p.spectator) return; MinecraftClient c = MinecraftClient.getInstance(); if (c.world == null || !(c.world.getEntityById(p.id) instanceof PlayerEntity e) || Titan.held(e) == null || state.isGliding || state.leaningPitch > .3f) return;
		Titan.Move[] m = new Titan.Move[1]; float delta = state.age - e.age, t = part(p.id, delta, m); boolean left = e.getMainArm() == net.minecraft.util.Arm.LEFT; float side = left ? -1 : 1, r = MathHelper.RADIANS_PER_DEGREE; float[] q = t < 0 ? new float[] {REST[0] + 2 * MathHelper.sin(state.age * .06f), REST[1], REST[2], REST[3], REST[4]} : at(POSES.get(m[0]).out, t);
		ModelPart hand = left ? model.leftArm : model.rightArm, other = left ? model.rightArm : model.leftArm; float body = q[2] * r * side;
		if (t >= 0 && m[0] == Titan.Move.SPIN) { float u = MathHelper.clamp((t - .19f) / .67f, 0, 1); model.getRootPart().yaw += -side * u * MathHelper.TAU * 4; }
		model.body.yaw = body; float sn = MathHelper.sin(body) * 5, cs = MathHelper.cos(body) * 5; model.rightArm.pivotZ = sn; model.rightArm.pivotX = -cs; model.leftArm.pivotZ = -sn; model.leftArm.pivotX = cs;
		float slope = q[0] * r + (state.isInSneakingPose ? .3f : 0) + (t < 0 ? state.pitch * r * .25f : 0); hand.pitch = slope; hand.yaw = body + q[1] * r * side; hand.roll = 0;
		other.pitch = slope * .96f; other.yaw = body + (40 + q[1] * .4f) * r * side; other.roll = 0; if (t < 0) { other.pitch = slope * .72f; other.yaw = body + 34 * r * side; }
		if (t >= 0 && (m[0] == Titan.Move.THRUST || m[0] == Titan.Move.DASH || m[0] == Titan.Move.SLAM)) { model.rightLeg.pitch = lean(model.rightLeg.pitch, .5f, t); model.leftLeg.pitch = lean(model.leftLeg.pitch, -.55f, t); }
	}
	private static float lean(float now, float to, float t) { float k = MathHelper.clamp(Math.min(t / .3f, (1 - t) / .3f), 0, 1); return now + (to - now) * k * .8f; }

	private static final class Held extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
		Held(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> c) { super(c); }
		@Override public void render(MatrixStack m, VertexConsumerProvider v, int light, PlayerEntityRenderState s, float yaw, float pitch) {
			MinecraftClient c = MinecraftClient.getInstance(); if (s.invisible || c.world == null || !(c.world.getEntityById(s.id) instanceof PlayerEntity e)) return; Titan.Kind k = Titan.held(e); if (k == null) return;
			Titan.Move[] mv = new Titan.Move[1]; float t = part(s.id, s.age - e.age, mv); boolean away = s.isGliding || s.leaningPitch > .3f; boolean left = e.getMainArm() == net.minecraft.util.Arm.LEFT; float[] q = t < 0 ? REST : at(POSES.get(mv[0]).out, t);
			PlayerEntityModel b = getContextModel(); m.push(); b.getRootPart().rotate(m);
			if (away) { b.body.rotate(m); m.translate(0, .55f, .22f); m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(38)); m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(90)); } // on the back
			else { (left ? b.leftArm : b.rightArm).rotate(m); m.translate(left ? .0625f : -.0625f, .60f, 0); m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(q[3])); m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(q[4] * (left ? -1 : 1))); }
			m.scale(.72f, .72f, .72f); draw(k.name(), m, v, light, e.getMainHandStack().hasGlint()); m.pop();
		}
	}

	// ---- before the eyes
	/** True: drawn here, the game need not. */
	public static boolean inHand(LivingEntity player, float delta, ItemStack stack, float equip, MatrixStack m, VertexConsumerProvider v, int light, boolean main) {
		if (!(stack.getItem() instanceof Titan.Colossal c)) { Titan.Kind k = Titan.held(player); return k != null && !main; } // both hands are busy
		if (!main) return true; Titan.Move[] mv = new Titan.Move[1]; float t = part(player.getId(), delta, mv); float[] q = t < 0 ? HAND.clone() : at(POSES.get(mv[0]).in, t); boolean left = player.getMainArm() == net.minecraft.util.Arm.LEFT; float side = left ? -1 : 1;
		float rest = t < 0 ? 1 : MathHelper.clamp(Math.max(1 - t * 7, (t - .82f) / .18f), 0, 1); rest = rest * rest * (3 - 2 * rest); q[0] += .17f * rest; q[1] -= .19f * rest; // out of the way while nobody is being hit
		if (t < 0) { q[1] += .012f * MathHelper.sin((player.age + delta) * .07f); q[3] += .8f * MathHelper.sin((player.age + delta) * .05f); }
		m.push(); m.translate(q[0] * side, q[1] - equip * .8f, q[2]); m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(q[4] * side)); m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(q[3])); m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(q[5] * side)); m.scale(-.46f, -.46f, .46f);
		draw(c.kind.name(), m, v, light, stack.hasGlint()); m.pop(); return true;
	}

	static void register() {
		LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> { if (renderer instanceof PlayerEntityRenderer p) helper.register(new Held(p)); });
		ClientPlayNetworking.registerGlobalReceiver(Net.Swing.ID, (s, c) -> c.client().execute(() -> { if (c.client().world != null) SWINGS.put(s.entity(), new Swing(Titan.Move.values()[Math.floorMod(s.move(), Titan.Move.values().length)], c.client().world.getTime())); }));
		ClientPreAttackCallback.EVENT.register((c, p, clicks) -> {
			if (Titan.held(p) == null) return false; Titan.Move[] m = new Titan.Move[1]; float t = part(p.getId(), 0, m); long now = c.world.getTime();
			if ((clicks > 0 || c.options.attackKey.isPressed()) && (t < 0 || (1 - t) * m[0].ticks <= 3) && now - asked > 4 && !p.isSpectator()) { asked = now; ClientPlayNetworking.send(new Net.Heave(0)); } return true;
		});
	}
	private static long asked = -99;
}
