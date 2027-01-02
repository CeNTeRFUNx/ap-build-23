package dev.center.arachnophobia.client;

import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.center.arachnophobia.Arachnophobia;
import dev.center.arachnophobia.Content;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/** Worn armour with real shapes. Geometry: assets/.../fauna/gear_*.json; the first word of a root part names the slot, the second the limb it hangs on. */
final class Gear implements ArmorRenderer {
	private record Piece(String limb, ModelPart part) { }
	private record Loose(ModelPart part, float pitch, boolean cape) { }

	private final String name;
	private final Identifier texture, glow;
	private Map<EquipmentSlot, List<Piece>> pieces;
	private final List<Loose> loose = new ArrayList<>();

	private Gear(String name) { this.name = name; texture = Arachnophobia.id("textures/entity/fauna/gear_" + name + ".png"); glow = Arachnophobia.id("textures/entity/fauna/gear_" + name + "_glow.png"); }

	/** 2.6: the old machines hang on whoever wears them, over whatever else he has on. */
	private static final Map<dev.center.arachnophobia.Jewels.Jewel, Gear> LIMBS = new java.util.EnumMap<>(dev.center.arachnophobia.Jewels.Jewel.class);
	static void limbs(net.minecraft.entity.player.PlayerEntity p, MatrixStack m, VertexConsumerProvider v, int light, BipedEntityRenderState state, BipedEntityModel<BipedEntityRenderState> body) {
		for (ItemStack s : dev.center.arachnophobia.Jewels.worn(p)) for (var j : new dev.center.arachnophobia.Jewels.Jewel[] {dev.center.arachnophobia.Jewels.first(s), dev.center.arachnophobia.Jewels.second(s)}) if (j != null && j.machine()) {
			Gear g = LIMBS.computeIfAbsent(j, q -> new Gear("limb_" + q.name().toLowerCase(java.util.Locale.ROOT))); for (EquipmentSlot e : new EquipmentSlot[] {EquipmentSlot.CHEST, EquipmentSlot.LEGS}) g.render(m, v, s, state, e, light, body);
		}
	}

	static void register() { Content.SETS.forEach((name, items) -> ArmorRenderer.register(new Gear(name), items)); }

	private static float f(JsonArray a, int i) { return a.get(i).getAsFloat(); }

	private void load() {
		pieces = new HashMap<>();
		Identifier file = Arachnophobia.id("fauna/gear_" + name + ".json");
		try (Reader in = MinecraftClient.getInstance().getResourceManager().openAsReader(file)) {
			JsonObject o = JsonParser.parseReader(in).getAsJsonObject();
			ModelData data = new ModelData();
			Map<String, ModelPartData> made = new HashMap<>();
			made.put("", data.getRoot());
			for (JsonElement e : o.getAsJsonArray("parts")) {
				JsonObject p = e.getAsJsonObject();
				ModelPartBuilder b = ModelPartBuilder.create();
				for (JsonElement q : p.getAsJsonArray("boxes")) {
					JsonArray uv = q.getAsJsonObject().getAsJsonArray("uv"), c = q.getAsJsonObject().getAsJsonArray("box");
					b.uv(uv.get(0).getAsInt(), uv.get(1).getAsInt()).cuboid(f(c, 0), f(c, 1), f(c, 2), f(c, 3), f(c, 4), f(c, 5));
				}
				JsonArray t = p.getAsJsonArray("pivot"), r = p.getAsJsonArray("rot");
				made.put(p.get("name").getAsString(), made.get(p.get("parent").getAsString()).addChild(p.get("name").getAsString(), b, ModelTransform.of(f(t, 0), f(t, 1), f(t, 2), f(r, 0), f(r, 1), f(r, 2))));
			}
			ModelPart root = TexturedModelData.of(data, o.get("tw").getAsInt(), o.get("th").getAsInt()).createModel();
			Map<String, ModelPart> parts = new HashMap<>();
			parts.put("", root);
			for (JsonElement e : o.getAsJsonArray("parts")) {
				JsonObject p = e.getAsJsonObject();
				String n = p.get("name").getAsString(), up = p.get("parent").getAsString();
				ModelPart part = parts.get(up).getChild(n);
				parts.put(n, part);
				String[] w = n.split("\\.");
				if (up.isEmpty()) pieces.computeIfAbsent(switch (w[0]) { case "helmet" -> EquipmentSlot.HEAD; case "chest" -> EquipmentSlot.CHEST; case "legs" -> EquipmentSlot.LEGS; default -> EquipmentSlot.FEET; }, k -> new ArrayList<>()).add(new Piece(w[1], part));
				else if (w[1].equals("cape") || w[1].equals("tab")) loose.add(new Loose(part, part.pitch, w[1].equals("cape")));
			}
		} catch (IOException e) { throw new IllegalStateException("Cannot read " + file, e); }
	}

	@Override
	public void render(MatrixStack matrices, VertexConsumerProvider consumers, ItemStack stack, BipedEntityRenderState state, EquipmentSlot slot, int light, BipedEntityModel<BipedEntityRenderState> body) {
		if (pieces == null) load();
		float go = Math.min(1, state.limbAmplitudeMultiplier), sway = MathHelper.sin(state.limbFrequency * .6662f);
		for (Loose l : loose) l.part.pitch = l.cape ? l.pitch + go * (.75f + .10f * sway) + .03f * MathHelper.sin(state.age * .07f) + (state.isInSneakingPose ? .35f : 0) : l.pitch - go * (.25f + .45f * Math.abs(sway));
		for (Piece p : pieces.getOrDefault(slot, List.of())) {
			p.part.copyTransform(switch (p.limb) { case "head" -> body.head; case "body" -> body.body; case "armL" -> body.leftArm; case "armR" -> body.rightArm; case "legL" -> body.leftLeg; default -> body.rightLeg; });
			VertexConsumer solid = ItemRenderer.getArmorGlintConsumer(consumers, RenderLayer.getArmorCutoutNoCull(texture), stack.hasGlint());
			p.part.render(matrices, solid, light, OverlayTexture.DEFAULT_UV);
		}
		VertexConsumer lit = consumers.getBuffer(RenderLayer.getEyes(glow));
		for (Piece p : pieces.getOrDefault(slot, List.of())) p.part.render(matrices, lit, 15728880, OverlayTexture.DEFAULT_UV);
	}
}
