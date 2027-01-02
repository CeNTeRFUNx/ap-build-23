package dev.center.arachnophobia.client;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Consumer;

import dev.center.arachnophobia.Arachnophobia;
import dev.center.arachnophobia.Breeds;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;

/** Horns, hoods, helmets and what has grown on them: what tells the kinds of {@link Breeds} apart. */
public final class Finery extends FeatureRenderer<LivingEntityRenderState, EntityModel<LivingEntityRenderState>> {
	private static final Identifier SHEET = Arachnophobia.id("textures/entity/neighbour/finery.png");
	private static final Map<LivingEntityRenderState, Integer> WHO = new WeakHashMap<>();
	public static void note(LivingEntity e, LivingEntityRenderState s) { int k = e.isBaby() || e.isInvisible() ? 0 : Breeds.kind(e.getType(), e.getUuid()); if (k > 0) WHO.put(s, k); else if (!WHO.isEmpty()) WHO.remove(s); }
	/** The sheet is a board of 8 by 4 squares of 32: one stuff each. */
	private enum Stuff { HORN, FUR, IRON, STRAW, RED, GREEN, CLOTH, MOSS, CAP, BONE, SACK, CRYSTAL, GOLD, WOOD, EGG, DARK }
	private static final class Hand { final ModelPartData root; int n; Hand(ModelPartData r) { root = r; } void box(Stuff s, double x, double y, double z, double w, double h, double d, double px, double py, double pz, double a, double b, double c) { root.addChild("p" + n++, ModelPartBuilder.create().uv(s.ordinal() % 8 * 32, s.ordinal() / 8 * 32).cuboid((float) x, (float) y, (float) z, (float) w, (float) h, (float) d), ModelTransform.of((float) px, (float) py, (float) pz, (float) a, (float) b, (float) c)); } void box(Stuff s, double x, double y, double z, double w, double h, double d) { box(s, x, y, z, w, h, d, 0, 0, 0, 0, 0, 0); } }
	/** What hangs on which part of the body. */
	private record Piece(String on, ModelPart part) { }
	private static final Map<String, Piece[]> ALL = new HashMap<>();
	private static Piece on(String where, Consumer<Hand> f) { ModelData d = new ModelData(); f.accept(new Hand(d.getRoot())); return new Piece(where, TexturedModelData.of(d, 256, 64).createModel()); }
	static {
		ALL.put("cow1", new Piece[] {on("head", h -> { for (int q : new int[] {-1, 1}) { h.box(Stuff.HORN, -1, -1, -1, 2, 2, 2, q * 5, -3, -3, 0, 0, 0); h.box(Stuff.HORN, q > 0 ? 0 : -6, -1, -1, 6, 2, 2, q * 5, -3, -3, 0, 0, q * -.2); h.box(Stuff.HORN, -.8, -5, -.8, 1.6, 5, 1.6, q * 11, -4, -3, -.3, 0, q * .3); } h.box(Stuff.FUR, -4, -5, -7, 8, 4, 2); h.box(Stuff.FUR, -3, -2, -7.4, 6, 3, 1); h.box(Stuff.FUR, -4.6, -4, -6, 1, 6, 5); h.box(Stuff.FUR, 3.6, -4, -6, 1, 6, 5); })});
		ALL.put("cow2", new Piece[] {on("head", h -> { h.box(Stuff.RED, -4.5, 1, -2, 9, 4, 2); h.box(Stuff.GOLD, -1.5, 5, -2.5, 3, 3, 3); h.box(Stuff.RED, -4.3, -1, -5.5, 8.6, 1, 1); })});
		ALL.put("cow3", new Piece[] {on("head", h -> { for (int q : new int[] {-1, 1}) { h.box(Stuff.HORN, -1.2, -2, -1.2, 2.4, 3, 2.4, q * 5, -3, -2, 0, 0, q * .9); h.box(Stuff.DARK, -.8, -4, -.8, 1.6, 4, 1.6, q * 7, -4, -2, 0, 0, q * -.1); } h.box(Stuff.DARK, -5, -6, -5, 10, 6, 6); h.box(Stuff.DARK, -3, 3, -5, 6, 6, 3); }), on("body", h -> { h.box(Stuff.DARK, -6.6, -10.6, -7.6, 13, 9, 11); h.box(Stuff.DARK, -5, -9, 3, 10, 7, 3); })});
		ALL.put("pig1", new Piece[] {on("head", h -> { for (int q : new int[] {-1, 1}) { h.box(Stuff.HORN, -.6, -3, -.6, 1.2, 4, 1.2, q * 2.8, 3, -9, -.5, 0, q * .35); h.box(Stuff.DARK, -1, -3, -.5, 2, 3, 1, q * 3, -4, -3, -.2, 0, q * .3); } h.box(Stuff.DARK, -1, -6, -6, 2, 3, 6); }), on("body", h -> { h.box(Stuff.DARK, -1, -8, .6, 2, 13, 2); h.box(Stuff.DARK, -5.4, -10.4, -5, 10.8, 5, 6.6); })});
		ALL.put("pig2", new Piece[] {on("body", h -> { for (int i = 0; i < 9; i++) h.box(Stuff.STRAW, -2, -2, 0, 4, 4, 1.4, -3.4 + i % 3 * 3.4, -6 + i / 3 * 5, .6, 0, 0, i * .7); for (int q : new int[] {-1, 1}) for (int i = 0; i < 3; i++) h.box(Stuff.STRAW, 0, -2, -2, 1.3, 4, 4, q > 0 ? 4.6 : -5.9, -6 + i * 5, -3, i * .6, 0, 0); }), on("head", h -> { for (int q : new int[] {-1, 1}) h.box(Stuff.STRAW, -1.5, 0, -.5, 3, 4, 1, q * 4, -4, -4, -.5, 0, q * -.4); h.box(Stuff.STRAW, -2, -5, -5, 4, 2, 4); })});
		ALL.put("chicken1", new Piece[] {on("head", h -> { h.box(Stuff.RED, -.5, -8.4, -2.5, 1, 3, 2); h.box(Stuff.RED, -.5, -7.6, -.5, 1, 2, 2); h.box(Stuff.RED, -1.2, -1.6, -3.2, 2.4, 3, 1); }), on("body", h -> { for (int i = 0; i < 4; i++) { h.box(i % 2 == 0 ? Stuff.GREEN : Stuff.DARK, -.5, 0, -.5, 1, 6, 1, -1.5 + i, 3, 1, .5 + i % 2 * .4, 0, (i - 1.5) * .18); } h.box(Stuff.GREEN, -3.2, -4.2, .8, 6.4, 3, 2.4); })});
		ALL.put("chicken2", new Piece[] {on("head", h -> { for (int i = 0; i < 7; i++) h.box(i % 2 == 0 ? Stuff.BONE : Stuff.STRAW, -.5, -4, -.5, 1, 4, 1, Math.cos(i) * 1.1, -5, -.8 + Math.sin(i) * 1, Math.sin(i) * .6, 0, Math.cos(i) * .6); h.box(Stuff.BONE, -2.6, -6.4, -2.4, 5.2, 2, 3.4); })});
		ALL.put("sheep1", new Piece[] {on("head", h -> { for (int q : new int[] {-1, 1}) { h.box(Stuff.HORN, -1.2, -1.5, -1.5, 2.4, 3, 5, q * 4, -3, -4, .5, q * .35, 0); h.box(Stuff.HORN, -1.1, -1.3, -1.3, 2.2, 5, 2.6, q * 5.4, -3.4, 1, -.2, 0, q * -.1); h.box(Stuff.HORN, -1, -1, -4, 2, 2.2, 4, q * 5.6, 1.6, 1, .1, q * -.1, 0); h.box(Stuff.HORN, -.8, -2.5, -.8, 1.6, 2.6, 1.6, q * 5.9, 1.4, -2.6, .3, 0, q * .2); } })});
		ALL.put("zombie1", new Piece[] {on("head", h -> { h.box(Stuff.IRON, -4.6, -9, -4.6, 9.2, 4, 9.2); h.box(Stuff.IRON, -5.6, -5.4, -5.6, 11.2, 1, 11.2); h.box(Stuff.IRON, -1, -10, -4.8, 2, 1.4, 9.6); h.box(Stuff.GOLD, -1.5, -8.6, -6, 3, 3, 1.6); }), on("body", h -> { h.box(Stuff.WOOD, -.7, -7, 0, 1.4, 14, 1.4, 0, 6, 2.6, 0, 0, .7); h.box(Stuff.IRON, -5, -1, 0, 10, 2, 1.6, -4.4, 1.2, 2.6, 0, 0, .7); h.box(Stuff.CLOTH, -4.3, 9, -2.4, 8.6, 1.6, 4.8); })});
		ALL.put("zombie2", new Piece[] {on("head", h -> { h.box(Stuff.STRAW, -7, -8.4, -7, 14, 1, 14); h.box(Stuff.STRAW, -4.5, -11.4, -4.5, 9, 3, 9); h.box(Stuff.RED, -4.7, -9.4, -4.7, 9.4, 1, 9.4); h.box(Stuff.STRAW, 1, -2, -4.6, 4, .6, .6, 0, 0, 0, 0, .3, 0); }), on("body", h -> { h.box(Stuff.CLOTH, -3, 2, -2.5, 6, 9, .5); h.box(Stuff.CLOTH, -3, 0, -2.5, 1.4, 3, 5); h.box(Stuff.CLOTH, 1.6, 0, -2.5, 1.4, 3, 5); })});
		ALL.put("zombie3", new Piece[] {on("body", h -> { double[][] p = {{-2, 3, .3, .2}, {2, 5, -.2, .5}, {0, 8, .4, -.3}}; for (double[] a : p) { h.box(Stuff.WOOD, -.4, -.4, 0, .8, .8, 9, a[0], a[1], 1.5, a[2], a[3], 0); h.box(Stuff.BONE, -1.2, -.2, 6.5, 2.4, .4, 2.6, a[0], a[1], 1.5, a[2], a[3], 0); } for (int i = 0; i < 3; i++) h.box(Stuff.BONE, -3.4, 2.4 + i * 2, -2.6, 3, 1, 1); h.box(Stuff.RED, -3.6, 2, -2.2, 3.6, 6, .5); }), on("head", h -> { h.box(Stuff.WOOD, -.4, -.4, 0, .8, .8, 8, 3, -6, 2, -.5, .6, 0); h.box(Stuff.BONE, -1.2, -.2, 5.6, 2.4, .4, 2.6, 3, -6, 2, -.5, .6, 0); })});
		ALL.put("zombie4", new Piece[] {on("head", h -> { h.box(Stuff.DARK, -4.8, -9, -4.4, 9.6, 1.6, 9.4); h.box(Stuff.DARK, -5, -8, -4.4, 1.4, 9, 9.4); h.box(Stuff.DARK, 3.6, -8, -4.4, 1.4, 9, 9.4); h.box(Stuff.DARK, -4.8, -8, 3.9, 9.6, 9, 1.4); h.box(Stuff.DARK, -2, -3, 0, 4, 4, 4, 0, -7, 4.4, -.5, 0, 0); h.box(Stuff.DARK, -4.8, -8, -5.2, 9.6, 1.6, 1.2); }), on("body", h -> { h.box(Stuff.DARK, -5, -.6, -3, 10, 3, 6); h.box(Stuff.DARK, -4.6, 2, 0, 9.2, 14, 1, 0, 0, 2.2, .12, 0, 0); })});
		ALL.put("skeleton1", new Piece[] {on("head", h -> { h.box(Stuff.GREEN, -4.7, -8.8, -4.2, 9.4, 1.4, 9); h.box(Stuff.GREEN, -4.9, -8, -4.2, 1.2, 8.6, 9); h.box(Stuff.GREEN, 3.7, -8, -4.2, 1.2, 8.6, 9); h.box(Stuff.GREEN, -4.7, -8, 3.8, 9.4, 8.6, 1.2); }), on("body", h -> { h.box(Stuff.CLOTH, -1.6, -5, 0, 3.2, 9, 3, 0, 5, 1.8, 0, 0, -.5); for (int i = 0; i < 3; i++) { h.box(Stuff.WOOD, -1.1 + i * .8, -9, 1 + i % 2, .6, 5, .6, 0, 5, 1.8, 0, 0, -.5); h.box(Stuff.BONE, -1.5 + i * .8, -10, .8 + i % 2, 1.4, 2, 1, 0, 5, 1.8, 0, 0, -.5); } h.box(Stuff.GREEN, -4.6, -.6, -2.6, 9.2, 2.4, 5.2); })});
		ALL.put("skeleton2", new Piece[] {on("head", h -> { h.box(Stuff.IRON, -4.7, -8.8, -4.7, 9.4, 3.6, 9.4); h.box(Stuff.IRON, -.7, -5.4, -5.2, 1.4, 4, 1); h.box(Stuff.IRON, -4.8, -5.4, -1, 1, 4, 5.6); h.box(Stuff.IRON, 3.8, -5.4, -1, 1, 4, 5.6); h.box(Stuff.GOLD, -4.9, -5.6, -4.9, 9.8, .9, 9.8); for (int q : new int[] {-1, 1}) { h.box(Stuff.HORN, q > 0 ? 0 : -4, -1, -1, 4, 2, 2, q * 4.6, -7, 0, 0, 0, q * -.3); h.box(Stuff.HORN, -.8, -4.6, -.8, 1.6, 5, 1.6, q * 8.4, -8.2, 0, 0, 0, q * .15); } }), on("body", h -> { h.box(Stuff.IRON, -4.5, .6, -2.5, 9, 3.4, 5); h.box(Stuff.GOLD, -1, 1.4, -3, 2, 2, 1); })});
		ALL.put("skeleton3", new Piece[] {on("head", h -> { h.box(Stuff.MOSS, -4.4, -8.9, -2, 7, 1.4, 6.4); h.box(Stuff.MOSS, 2.4, -8, 0, 2, 5, 4.4); h.box(Stuff.BONE, -.7, -12, -.7, 1.4, 3.4, 1.4, 1, 0, 1, 0, 0, 0); h.box(Stuff.CAP, -2, -13.4, -2, 4, 1.8, 4, 1, 0, 1, 0, 0, 0); h.box(Stuff.BONE, -.5, -10.6, -.5, 1, 2, 1, -2.4, 0, 2.4, 0, 0, 0); h.box(Stuff.CAP, -1.3, -11.6, -1.3, 2.6, 1.3, 2.6, -2.4, 0, 2.4, 0, 0, 0); }), on("body", h -> { h.box(Stuff.MOSS, -4.4, -.4, -2.3, 5, 4, 4.8); h.box(Stuff.MOSS, 1, 5, -2.2, 3, 5, 4.4); })});
		ALL.put("creeper1", new Piece[] {on("head", h -> { h.box(Stuff.MOSS, -4.3, -8.7, -1, 8.6, 1.4, 5.2); h.box(Stuff.BONE, -.8, -12, 0, 1.6, 4, 1.6, 2, 0, 0, 0, 0, .1); h.box(Stuff.CAP, -2.4, -14, -1.6, 4.8, 2.2, 4.8, 2, 0, 0, 0, 0, .1); }), on("body", h -> { h.box(Stuff.MOSS, -4.4, -.3, .6, 8.8, 5, 1.9); for (int i = 0; i < 4; i++) { double x = -2.6 + i % 2 * 5, y = 3 + i / 2 * 4; h.box(Stuff.BONE, x - .6, y, 2, 1.2, 1.2, 2); h.box(Stuff.CAP, x - 1.6, y - 1.2, 3.6, 3.2, 3.2, 1.4); } })});
		ALL.put("creeper2", new Piece[] {on("head", h -> { for (int q : new int[] {-1, 1}) { h.box(Stuff.WOOD, -.7, -8, -.7, 1.4, 8, 1.4, q * 2.6, -7.6, 0, 0, 0, q * .5); h.box(Stuff.WOOD, -.5, -5, -.5, 1, 5, 1, q * 4.6, -11.4, 0, .5, 0, q * 1.1); h.box(Stuff.WOOD, -.5, -4, -.5, 1, 4, 1, q * 5.6, -13, 0, -.6, 0, q * -.2); h.box(Stuff.GREEN, -1.8, -1.8, -1.8, 3.6, 3, 3.6, q * 6.4, -15, 0, 0, .4, 0); h.box(Stuff.GREEN, -1.4, -1.4, -1.4, 2.8, 2.6, 2.8, q * 8.6, -13.6, 1.6, 0, .7, 0); } h.box(Stuff.GREEN, -4.4, -8.6, -4.4, 8.8, 1.2, 8.8); })});
		ALL.put("creeper3", new Piece[] {on("body", h -> { h.box(Stuff.SACK, -3.4, -2, 0, 6.8, 7, 4, 0, 3, 2, 0, 0, .08); h.box(Stuff.SACK, -2.4, -2, 0, 4.8, 5, 3, .6, 10, 2, 0, 0, -.1); h.box(Stuff.WOOD, -4.5, 2, -2.5, 9, 1, 5); h.box(Stuff.WOOD, -4.5, 8, -2.5, 9, 1, 5); h.box(Stuff.RED, 1.2, -3.6, 1.4, 1, 3, 1, 0, 3, 2, 0, 0, .3); for (int q : new int[] {-1, 1}) h.box(Stuff.RED, q * 2.4 - 1, 3.4, -3.6, 2, 5, 2); })});
		ALL.put("spider1", new Piece[] {on("body1", h -> { double[][] p = {{0, -5, 4, 3}, {-3, -4, 1, 2.2}, {3, -4.4, 2, 2.4}, {-2.4, -4.6, 7, 2.3}, {2.6, -4, 7, 2}, {0, -6.4, 7, 2}}; for (double[] a : p) h.box(Stuff.EGG, a[0] - a[3], a[1] - a[3], a[2] - 4 - a[3], a[3] * 2, a[3] * 2, a[3] * 2); })});
		ALL.put("spider2", new Piece[] {on("body1", h -> { for (int i = 0; i < 4; i++) for (int q = -1; q <= 1; q++) h.box(Stuff.DARK, -.7, -5 + Math.abs(q), -.7, 1.4, 5, 1.4, q * 3, -3.4, i * 3 - 5, -.5, 0, q * .5); }), on("body0", h -> { h.box(Stuff.DARK, -.7, -4, -.7, 1.4, 4, 1.4, 0, -2.6, 0, .3, 0, 0); })});
		ALL.put("spider3", new Piece[] {on("body1", h -> { double[][] p = {{0, 3, 9, 0, 0}, {-2, 5, 6, .3, -.5}, {2.4, 2, 7, -.2, .5}, {1, 7, 5, .6, .2}, {-2.6, 0, 5, -.4, -.4}}; for (double[] a : p) h.box(Stuff.CRYSTAL, -1, -a[2], -1, 2, a[2], 2, a[0], -3, a[1] - 5, a[3], .5, a[4]); }), on("head", h -> h.box(Stuff.CRYSTAL, -.8, -4, -.8, 1.6, 4, 1.6, 0, -3.6, -4, .4, .6, 0))});
	}
	private final String type;
	private Finery(String type, FeatureRendererContext<LivingEntityRenderState, EntityModel<LivingEntityRenderState>> c) { super(c); this.type = type; }
	@SuppressWarnings({"unchecked", "rawtypes"}) static void register() {
		Map<EntityType<?>, String> of = Map.of(EntityType.COW, "cow", EntityType.PIG, "pig", EntityType.CHICKEN, "chicken", EntityType.SHEEP, "sheep", EntityType.ZOMBIE, "zombie", EntityType.SKELETON, "skeleton", EntityType.CREEPER, "creeper", EntityType.SPIDER, "spider");
		LivingEntityFeatureRendererRegistrationCallback.EVENT.register((t, renderer, helper, context) -> { String n = of.get(t); if (n != null) helper.register((FeatureRenderer) new Finery(n, (FeatureRendererContext) renderer)); });
	}
	@Override public void render(MatrixStack m, VertexConsumerProvider v, int light, LivingEntityRenderState s, float yaw, float pitch) {
		Integer k = WHO.get(s); if (k == null || s.invisible) return; Piece[] all = ALL.get(type + k); if (all == null) return; ModelPart root = getContextModel().getRootPart(); var out = v.getBuffer(RenderLayer.getEntityCutoutNoCull(SHEET)); int over = net.minecraft.client.render.entity.LivingEntityRenderer.getOverlay(s, 0);
		for (Piece p : all) { if (!root.hasChild(p.on)) continue; m.push(); root.rotate(m); root.getChild(p.on).rotate(m); p.part.render(m, out, light, over); m.pop(); }
	}
}
