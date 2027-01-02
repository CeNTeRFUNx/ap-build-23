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
import dev.center.arachnophobia.Critter;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/** Box mobs. Geometry comes from assets/.../fauna/*.json, animation from the names of the parts. */
public class CritterRenderer extends MobEntityRenderer<Critter, CritterRenderer.State, CritterRenderer.Model> {
	public static class State extends LivingEntityRenderState { float attack, since, sinceWas; int clip, clipWas; boolean angry, asleep, saddled, laden, sick; float hang, sit, climb; int limbs, lost, drop, light, broken; boolean shatter, gone, inside; int breed; float young, leap, stroked; net.minecraft.nbt.NbtCompound pet = new net.minecraft.nbt.NbtCompound(); boolean engine; net.minecraft.util.math.Vec3d at; Critter.Species species; Motion m; float death; }

	private final Identifier texture;
	/** Creatures of one kind that are not built alike: the same animal, other models and coats. */
	private record Breed(Model model, Identifier texture, Identifier glow) { }
	private final java.util.List<Breed> breeds = new java.util.ArrayList<>();

	public CritterRenderer(EntityRendererFactory.Context context, Critter.Species species) { this(context, species, species.id()); }
	/** The file may be another's: species then says only how it moves. */
	CritterRenderer(EntityRendererFactory.Context context, Critter.Species species, String file) {
		super(context, load(context, species, file), species.width * .5f);
		texture = Arachnophobia.id("textures/entity/fauna/" + file + ".png");
		Identifier glow = Arachnophobia.id("textures/entity/fauna/" + file + "_glow.png");
		breeds.add(new Breed(model, texture, glow));
		for (int i = 2; context.getResourceManager().getResource(Arachnophobia.id("fauna/" + file + "_" + i + ".json")).isPresent(); i++) { String n = "textures/entity/fauna/" + file + "_" + i; breeds.add(new Breed(load(context, species, file + "_" + i), Arachnophobia.id(n + ".png"), Arachnophobia.id(n + "_glow.png"))); }
		addFeature(new Glow(this, breeds.stream().map(b -> RenderLayer.getEyes(b.glow)).toArray(RenderLayer[]::new))); addFeature(new Remains(this)); addFeature(new Sick(this)); if (species.food() != null) addFeature(new PetGear(this));
		if (species.mount()) addFeature(new Saddle(this)); if (species.porter()) addFeature(new Cargo(this));
	}

	void sheds(java.util.List<java.util.List<String>> off) { for (Breed b : breeds) b.model.off = off; }
	private static Model load(EntityRendererFactory.Context context, Critter.Species species, String of) {
		Identifier file = Arachnophobia.id("fauna/" + of + ".json");
		try (Reader in = context.getResourceManager().openAsReader(file)) {
			JsonObject o = JsonParser.parseReader(in).getAsJsonObject();
			ModelData data = new ModelData();
			Map<String, ModelPartData> made = new HashMap<>();
			Map<String, String> parent = new java.util.LinkedHashMap<>();
			made.put("", data.getRoot());
			for (JsonElement e : o.getAsJsonArray("parts")) {
				JsonObject p = e.getAsJsonObject();
				ModelPartBuilder b = ModelPartBuilder.create();
				for (JsonElement q : p.getAsJsonArray("boxes")) {
					JsonArray uv = q.getAsJsonObject().getAsJsonArray("uv"), c = q.getAsJsonObject().getAsJsonArray("box");
					int fine = q.getAsJsonObject().has("k") ? q.getAsJsonObject().get("k").getAsInt() : 1; // texels to a unit
					b.uv(uv.get(0).getAsInt() / fine, uv.get(1).getAsInt() / fine).cuboid(f(c, 0), f(c, 1), f(c, 2), f(c, 3), f(c, 4), f(c, 5), net.minecraft.client.model.Dilation.NONE, 1f / fine, 1f / fine);
				}
				JsonArray t = p.getAsJsonArray("pivot"), r = p.getAsJsonArray("rot");
				String name = p.get("name").getAsString(), up = p.get("parent").getAsString();
				made.put(name, made.get(up).addChild(name, b, ModelTransform.of(f(t, 0), f(t, 1), f(t, 2), f(r, 0), f(r, 1), f(r, 2))));
				parent.put(name, up);
			}
			Map<String, ModelPart> parts = new HashMap<>();
			parts.put("", TexturedModelData.of(data, o.get("tw").getAsInt(), o.get("th").getAsInt()).createModel());
			parent.forEach((name, up) -> parts.put(name, parts.get(up).getChild(name)));
			Model m = new Model(parts, o, species); for (JsonElement e : o.getAsJsonArray("parts")) if (e.getAsJsonObject().get("name").getAsString().equals("body")) { float[] t = null; float most = 0; for (JsonElement q : e.getAsJsonObject().getAsJsonArray("boxes")) { JsonArray c = q.getAsJsonObject().getAsJsonArray("box"); most = Math.max(most, f(c, 3) * f(c, 4) * f(c, 5)); } for (JsonElement q : e.getAsJsonObject().getAsJsonArray("boxes")) { JsonArray c = q.getAsJsonObject().getAsJsonArray("box"); if (f(c, 3) * f(c, 4) * f(c, 5) < most * .3f) continue; if (t == null) t = new float[] {9e9f, 9e9f, 9e9f, -9e9f, -9e9f, -9e9f}; for (int i = 0; i < 3; i++) { t[i] = Math.min(t[i], f(c, i)); t[i + 3] = Math.max(t[i + 3], f(c, i) + f(c, i + 3)); } } m.trunk = t; } m.lamps(context, o, Arachnophobia.id("textures/entity/fauna/" + of + "_glow.png")); return m;
		} catch (IOException e) { throw new IllegalStateException("Cannot read " + file, e); }
	}
	private static float f(JsonArray a, int i) { return a.get(i).getAsFloat(); }

	private float[] bust;
	boolean has(String part) { return getModel().parts.containsKey(part); }
	/** Its head alone, or whatever it has for one, with the back of it at z 0 and so many blocks large. */
	void bust(MatrixStack m, VertexConsumerProvider v, int light, int overlay, float size) {
		Breed b = breeds.getFirst(); Model q = b.model; for (java.util.List<String> l : q.off) for (String z : l) if (q.parts.get(z) != null) q.parts.get(z).visible = true; q.resetTransforms(); ModelPart p = q.parts.containsKey("nr") && q.parts.containsKey("b41") ? q.parts.get("body") : null; for (String n : q.parts.containsKey("mp3") ? new String[] {"body"} : q.parts.containsKey("hdL") ? new String[] {"hdL"} : new String[] {"head", "mantle", "body"}) if (p == null) p = q.parts.get(n); if (p == null) return;
		p.setPivot(0, 0, 0); p.setAngles(0, 0, 0);
		if (bust == null) { float[] x = {9e9f, 9e9f, 9e9f, -9e9f, -9e9f, -9e9f}; p.forEachCuboid(new MatrixStack(), (at, path, i, c) -> { for (int k = 0; k < 8; k++) { var t = at.getPositionMatrix().transformPosition(new org.joml.Vector3f(((k & 1) == 0 ? c.minX : c.maxX) / 16, ((k & 2) == 0 ? c.minY : c.maxY) / 16, ((k & 4) == 0 ? c.minZ : c.maxZ) / 16)); for (int j = 0; j < 3; j++) { x[j] = Math.min(x[j], t.get(j)); x[j + 3] = Math.max(x[j + 3], t.get(j)); } } }); bust = x; }
		float w = bust[3] - bust[0], mid = (bust[0] + bust[3]) / 2, k = Math.min(size / Math.max(.1f, Math.max(w, bust[4] - bust[1])), size * .8f / Math.max(.1f, bust[5] - bust[2])); if (Math.abs(mid) < w * .2f) mid = 0; // one crooked horn does not push the face aside
		m.push(); m.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_X.rotationDegrees(-7)); m.scale(-k, -k, k); m.translate(-mid, -(bust[1] + bust[4]) / 2, -bust[5]); p.render(m, v.getBuffer(RenderLayer.getEntityCutoutNoCull(b.texture)), light, overlay); p.render(m, v.getBuffer(RenderLayer.getEyes(b.glow)), 15728640, overlay); m.pop(); q.resetTransforms();
	}
	/** Bends under a beam. */
	@Override
	protected void scale(State s, MatrixStack matrices) {
		if (s.species != null && size(s) != 1) { float z = size(s); matrices.scale(z, z, z); }
		if (s.m == null || s.m.bent < .01) return;
		float b = (float) s.m.bent, h = Math.min(1, (s.species.height < 1.3f ? .95f : 1.9f) / s.species.height), w = Math.min(1, 1.15f * .9f / s.species.width);
		matrices.scale(1 - b * (1 - Math.max(.62f, w)), 1 - b * (1 - h), 1);
	}

	@Override protected float getShadowRadius(State s) { return s.gone ? 0 : super.getShadowRadius(s); }
	@Override public State createRenderState() { return new State(); }
	@Override public boolean shouldRender(Critter e, net.minecraft.client.render.Frustum f, double x, double y, double z) { return super.shouldRender(e, f, x, y, z) && Sight.of(e, x, y, z); }
	@Override public Identifier getTexture(State state) { return breeds.get(state.breed).texture; }
	@Override public void render(State s, MatrixStack m, VertexConsumerProvider v, int light) { model = breeds.get(s.breed).model; super.render(s, m, v, light); }
	/** Under a ceiling the frame walks with its belly up. */
	@Override protected void setupTransforms(State s, MatrixStack m, float yaw, float base) { super.setupTransforms(s, m, yaw, base); if (s.hang > .002f) { m.translate(0, s.height * .5f, 0); m.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Z.rotationDegrees(180 * MathHelper.clamp(s.hang, 0, 1))); m.translate(0, -s.height * .5f, 0); }
		if (s.climb > .002f) { m.translate(0, s.height * .5f, 0); m.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_X.rotationDegrees(90 * s.climb)); m.translate(0, -s.height * .5f, 0); } } // belly to the wall

	@Override
	public void updateRenderState(Critter e, State s, float delta) {
		s.breed = breeds.size() < 2 ? 0 : Math.floorMod(e.getUuid().hashCode(), breeds.size()); model = breeds.get(s.breed).model;
		super.updateRenderState(e, s, delta);
		s.broken = e instanceof dev.center.arachnophobia.Brute b ? b.broken() : 0; s.species = e.species; s.angry = e.isAttacking(); s.limbs = e.clientAnim instanceof Motion m && m.size > 0 ? m.limbs : e.species.arachnid() ? 8 : 0;
		float a = (e.age + delta - e.attackAge) / 9f;
		s.attack = a >= 0 && a < 1 ? MathHelper.sin(a * MathHelper.PI) : 0;
		s.since = e.age + delta - e.attackAge; s.clip = e.clip; s.clipWas = e.clipWas; s.sinceWas = e.age + delta - e.clipAge; s.asleep = e.asleep();
		s.laden = e.laden(); s.saddled = e.saddled() && !e.species.exo(); if (e.species == Critter.Species.EXO_SPIDER) { long now = System.nanoTime(); float dt = Math.min(.1f, (now - e.hangAt) / 1e9f); e.hangAt = now; e.hang += ((e.hangs() ? 1 : 0) - e.hang) * Math.min(1, dt * 7); s.hang = e.hang; } else s.hang = 0; s.death = e.deathTime > 0 ? (e.deathTime + delta) * (e.staged() ? 100f / Critter.SCENE : 1) : 0;
		if (scene(e) && s.death > 0) { s.deathTime = 0; s.hurt = s.death < 8; cues(e); } // mini bosses go down on their knees instead of tipping over, see Model.fall
		{ long now = System.nanoTime(); float dt = Math.min(.1f, (now - e.sitAt) / 1e9f); e.sitAt = now; e.sit += ((e.stays() && !e.hasPassengers() || e.species.bird() && (e.isOnGround() || e.isTouchingWater()) ? 1 : 0) - e.sit) * Math.min(1, dt * 7); s.sit = e.sit; }
		int lost = e.lost(); s.drop = e.lostSeen < 0 || !e.isAlive() ? 0 : lost & ~e.lostSeen; e.lostSeen = lost; s.lost = lost & ~s.drop; s.at = e.getLerpedPos(delta);
		net.minecraft.client.MinecraftClient mc = net.minecraft.client.MinecraftClient.getInstance(); s.inside = e.species.exo() && mc.player != null && mc.player.getVehicle() == e && mc.options.getPerspective().isFirstPerson() && mc.getCameraEntity() == mc.player;
		s.inside &= !e.species.engine(); s.engine = e.species.engine(); s.pet = dev.center.arachnophobia.Kindred.of(e); s.young = s.pet.contains("Grows") ? MathHelper.clamp((1 - e.getScale()) / .55f, 0, 1) : 0; s.stroked = MathHelper.clamp(1 - (e.age + delta - e.stroked) / 16f, 0, 1);
		if (e.species.cat()) { double y = MathHelper.lerp(delta, e.prevY, e.getY()); float to = e.isOnGround() || e.hasVehicle() || e.isTouchingWater() ? 0 : (float) MathHelper.clamp((e.getY() - e.prevY) * 3.2, -1, 1); e.leap += (to - e.leap) * .22f; s.leap = e.leap; }
		s.sick = e.sick() && !e.species.rot(); s.shatter = false; s.gone = false;
		if (e.deathTime == 0) e.gone = false;
		if (Config.I.gibs && !e.gone && e.deathTime >= (e.staged() ? Critter.SCENE - 4 : scene(e) ? 92 : 1) && e.getWorld() instanceof net.minecraft.client.world.ClientWorld) { e.gone = true; s.shatter = true; remains(e); }
		else if (e.gone) { s.invisible = true; s.invisibleToPlayer = true; s.gone = true; }
		if (!(e.clientAnim instanceof Motion)) e.clientAnim = new Motion(e.getId());
		s.m = (Motion) e.clientAnim; s.m.follow(e, delta, s.squaredDistanceToCamera < 40 * 40); if (e.hasPassengers() && !e.species.exo()) dev.center.arachnophobia.client.Saddle.beast(e, s.m); s.m.pace(getModel(), e, delta, s.hang); s.m.walk(getModel().rig, e, delta, s.squaredDistanceToCamera < 40 * 40, s.hang); shape(e, s);
	}

	/** Every box of the model where it is drawn, for whoever takes aim at it. */
	private void shape(Critter e, State s) {
		if (s.gone || s.invisible || !Shape.wanted(e, Math.max(1.5, s.species.width * 1.2))) return; Shape h = Shape.fresh(e); Model q = getModel(); q.setAngles(s); MatrixStack m = new MatrixStack();
		m.scale(s.baseScale, s.baseScale, s.baseScale); setupTransforms(s, m, s.bodyYaw, s.baseScale); m.scale(-1, -1, 1); scale(s, m); m.translate(0, -1.501f, 0);
		q.getRootPart().forEachCuboid(m, (at, path, i, c) -> {
			if (path.contains("wing") || path.contains("hind") || path.contains("cape") || path.contains("rags") || cut(path, s.lost)) return; int k = path.indexOf("leg"); boolean leg = s.limbs > 0 && k >= 0 && k + 3 < path.length() && Character.isDigit(path.charAt(k + 3)); int n = leg ? path.charAt(k + 3) - '0' : 0;
			h.add(at.getPositionMatrix(), c.minX, c.minY, c.minZ, c.maxX, c.maxY, c.maxZ, leg ? n / 2 * 2 + (n % 2 == 0 ? 1 : 0) : -1, path.contains("head") || path.contains("jaw"));
		});
	}

	static void growth(int i, MatrixStack m, VertexConsumerProvider v, int light, int over) { Sick.GROWTH[i % 3].render(m, v.getBuffer(RenderLayer.getEntityCutoutNoCull(Sick.STALK)), light, over); }
	/** For the tests: how many blows are drawn. */
	public int clips() { return breeds.getFirst().model.clips.size(); }
	private static boolean scene(Critter e) { return e.staged() || e.clientAnim instanceof Motion m && m.scene; }
	private static float size(State s) { return s.m != null && s.m.size > 0 ? s.m.size : s.species.size(); }
	private static Gibs.Way way(Critter.Species s, Object anim) { return anim instanceof Motion m && m.way != null ? m.way : way(s); }
	static Gibs.Way way(Critter.Species s) {
		return switch (s) {
			case WRAITH, GHOST_SPIDER, SHADOW_SPIDER, FACELESS, VOIDWORM, VOIDHERALD, RIFTWALKER, CURSEDBOOK, VOIDRAY, BLACKNUN, ENDER_SPIDER -> Gibs.Way.DISSOLVE;
			case CRYSTALBACK, CRYSTALMAN, AMETHYST_SPIDER, FROST_SPIDER, FROSTWIGHT, ICEGIANT, GARGOYLE, SLAGGOLEM, MIRRORKNIGHT, STONECRAB, DOLLGIRL, GLASSWING -> Gibs.Way.SHATTER;
			case OCULAR, LUNGBAG, HEARTROOT, WOMBFLY, FLESHPILLAR, MAWKING, BLOATER, EMBERLING, LAVA_SPIDER, CINDERBULL, RAD_SPIDER, VENOM_SPIDER, SPOREWING, EYEBAT, MAWCRAWLER, BLOODTICK, DUST_SPIDER, CANDLEBUG -> Gibs.Way.BURST;
			case BONEHOUND, BONESTEED, BONE_SPIDER, GRAVEGUARD, EMPTYARMOR, HEADSMAN, GRAVEWARDEN, CHITINKNIGHT, SKULLCRAB, RIBWING, RIBCRAWLER, SCARECROW, MARIONETTE, CLOCKMAKER, ASHKNIGHT -> Gibs.Way.COLLAPSE;
			default -> Gibs.Way.FALL;
		};
	}
	/** Does this part hang on a leg that is not there any more? */
	static boolean cut(String path, int lost) { if (lost == 0) return false; int k = path.indexOf("leg"); return k >= 0 && k + 3 < path.length() && Character.isDigit(path.charAt(k + 3)) && (lost >> ((path.charAt(k + 3) - '0') / 2 * 2 + ((path.charAt(k + 3) - '0') % 2 == 0 ? 1 : 0)) & 1) != 0; }
	/** What is heard and seen while a lord goes down; each once. */
	private void cues(Critter e) {
		int now = e.staged() ? e.deathTime * 100 / Critter.SCENE : e.deathTime; if (e.cued >= now || !(e.getWorld() instanceof net.minecraft.client.world.ClientWorld w)) return; int from = e.cued; e.cued = now; net.minecraft.util.math.random.Random r = e.getRandom(); float k = Math.max(1, e.getScale());
		for (JsonElement q : getModel().cues) { JsonArray a = q.getAsJsonArray(); int t = a.get(0).getAsInt(); if (t <= from || t > now) continue;
			switch (a.get(1).getAsString()) {
				case "snd" -> w.playSound(e.getX(), e.getY() + 1, e.getZ(), Arachnophobia.sound(a.get(2).getAsString()), e.getSoundCategory(), a.get(3).getAsFloat(), a.get(4).getAsFloat(), false);
				case "shake" -> { var p = net.minecraft.client.MinecraftClient.getInstance().player; if (p != null) Cinema.bump((float) (a.get(2).getAsFloat() * Math.max(0, 1 - p.distanceTo(e) / 48))); }
				case "fx" -> FxDraw.play(new dev.center.arachnophobia.Fx(dev.center.arachnophobia.Fx.Kind.valueOf(a.get(2).getAsString()), a.get(3).getAsInt(), (float) e.getX(), (float) e.getY() + a.get(4).getAsFloat() * k, (float) e.getZ(), 0, a.get(2).getAsString().equals("THREAD") ? 6 : 0, 0, a.get(5).getAsFloat() * k, a.get(6).getAsInt()));
				case "pt" -> { if (net.minecraft.registry.Registries.PARTICLE_TYPE.get(net.minecraft.util.Identifier.ofVanilla(a.get(2).getAsString())) instanceof net.minecraft.particle.ParticleEffect p) { float d = a.get(5).getAsFloat() * k, v = a.get(6).getAsFloat(); for (int i = 0; i < a.get(3).getAsInt(); i++) w.addParticle(p, e.getX() + r.nextGaussian() * d, e.getY() + a.get(4).getAsFloat() * k + r.nextGaussian() * d * .5, e.getZ() + r.nextGaussian() * d, r.nextGaussian() * v, r.nextGaussian() * v, r.nextGaussian() * v); } }
				default -> { }
			}
		}
	}
	private static void remains(Critter e) {
		Gibs.Way w = way(e.species, e.clientAnim);
		net.minecraft.sound.SoundEvent s = switch (w) { case SHATTER -> net.minecraft.sound.SoundEvents.BLOCK_AMETHYST_CLUSTER_BREAK; case DISSOLVE -> net.minecraft.sound.SoundEvents.PARTICLE_SOUL_ESCAPE.value(); case COLLAPSE -> net.minecraft.sound.SoundEvents.ENTITY_SKELETON_DEATH; default -> e.species.health < 9 ? null : Arachnophobia.sound("splat"); };
		if (s != null) e.getWorld().playSound(e.getX(), e.getY(), e.getZ(), s, e.getSoundCategory(), .9f, .8f + e.getRandom().nextFloat() * .3f, false);
	}
	/** Runs right after the body is drawn, with the very same matrices: takes the figure apart as it stands. */
	private final class Remains extends FeatureRenderer<State, Model> {
		Remains(FeatureRendererContext<State, Model> c) { super(c); }
		@Override public void render(MatrixStack m, VertexConsumerProvider v, int light, State s, float a, float b) {
			if (s.at == null) return;
			if (s.drop != 0) for (int i = 0; i < 8; i++) if ((s.drop >> i & 1) != 0) { Model q = getContextModel(); ModelPart leg = q.parts.get("leg" + ((i >> 1) * 2 + ((i & 1) == 1 ? 0 : 1))); if (leg != null) { leg.visible = true; Gibs.boxes(q.getRootPart(), m, breeds.get(s.breed).texture, s.at.add(0, s.height * .5, 0), Gibs.Way.FALL, 1.4, light, "leg" + ((i >> 1) * 2 + ((i & 1) == 1 ? 0 : 1)), 0); leg.visible = false; } }
			if (s.shatter) Gibs.boxes(getContextModel().getRootPart(), m, breeds.get(s.breed).texture, s.at.add(0, s.height * .15, 0), way(s.species, s.m), Math.max(.6, Math.sqrt(s.width) * 1.1), light, null, s.lost);
		}
	}
	/** The rot that grows on the infected: a second skin of threads and stalks out of the head and the back. */
	private static final class Sick extends FeatureRenderer<State, Model> {
		private static final Identifier SKIN = Arachnophobia.id("textures/entity/fauna/sick_skin.png"), STALK = Arachnophobia.id("textures/entity/fauna/sick_stalk.png");
		private static final ModelPart[] GROWTH = {stalk(6, 0), stalk(9, 1), stalk(4, 2)};
		private static ModelPart stalk(int h, int kind) {
			ModelData d = new ModelData(); ModelPartData r = d.getRoot().addChild("a", ModelPartBuilder.create().uv(0, 0).cuboid(-.5f, -h, -.5f, 1, h, 1), ModelTransform.NONE);
			r.addChild("b", ModelPartBuilder.create().uv(8, 0).cuboid(kind == 1 ? -1 : -1.5f, -h * .5f - 1, kind == 1 ? -1 : -1.5f, kind == 1 ? 2 : 3, kind == 1 ? h * .5f : 2, kind == 1 ? 2 : 3), ModelTransform.of(0, -h, 0, kind * .25f, 0, .3f - kind * .2f));
			return TexturedModelData.of(d, 32, 16).createModel();
		}
		Sick(FeatureRendererContext<State, Model> c) { super(c); }
		@Override public void render(MatrixStack m, VertexConsumerProvider v, int light, State s, float a, float b) {
			if (!s.sick || s.invisible || s.shatter) return;
			Model q = getContextModel(); net.minecraft.client.render.VertexConsumer skin = v.getBuffer(RenderLayer.getEntityCutoutNoCull(SKIN));
			int over = net.minecraft.client.render.entity.LivingEntityRenderer.getOverlay(s, 0);
			q.getRootPart().forEachCuboid(m, (e, path, i, c) -> { if (!cut(path, s.lost) && c.maxX - c.minX > .4f && c.maxY - c.minY > .4f && c.maxZ - c.minZ > .4f) c.renderCuboid(e, skin, light, over, -1); });
			net.minecraft.client.render.VertexConsumer st = v.getBuffer(RenderLayer.getEntityCutoutNoCull(STALK));
			int n = 0;
			for (String on : new String[] {"head", "body", "tail", "seg1", "seg3", "armL"}) {
				java.util.List<ModelPart> way = q.chain(on); if (way == null) continue;
				m.push(); for (ModelPart p : way) p.rotate(m);
				ModelPart.Cuboid c = q.roof.get(on);
				if (c != null) for (int k = 0; k < (on.equals("head") ? 2 : 3); k++) {
					float u = ((n * 37 + k * 53) % 17) / 16f, w = ((n * 71 + k * 29) % 13) / 12f; m.push();
					m.translate((c.minX + (c.maxX - c.minX) * (.15f + .7f * u)) / 16, (c.minY + .2f) / 16, (c.minZ + (c.maxZ - c.minZ) * (.15f + .7f * w)) / 16);
					m.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Z.rotation((u - .5f) * 1.1f + .06f * MathHelper.sin(s.age * .11f + k + n))); m.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_X.rotation((w - .5f) * .9f));
					float z = Math.max(.35f, Math.min(1.8f, (c.maxX - c.minX) / 8)) * (.7f + .5f * w); m.scale(z, z, z); GROWTH[(k + n) % 3].render(m, st, light, over); m.pop();
				}
				m.pop(); if (++n >= 3) break;
			}
		}
	}

	/** Weight and nerves: what no key frame knows, because it depends on where the body has just been. */
	static final class Motion {
		float size; double grown = 1; Gibs.Way way; int limbs; boolean scene; // a borrowed body: its scale, how much wider than the species, how it falls apart, legs that come off, whether it has moves and a death of its own
		private final java.util.Random rnd;
		private double t = Double.NaN, x, y, z, yaw, vx, vy, vz;
		double lean, roll, drag, dragV, lift, liftV, squash, squashV, flinch, side = 1, air, slopeP, slopeR, sink, slopePV, slopeRV, carry, carryV, carryTo, pitchTo, rollTo, bent, glance, glanceTo, graze, grazeTo, chew, pace, next = 2;
		private int hurt; private double felt, stept = Double.NaN; Stride stride; Pace feet;
		/** Two or four legs: forward is where the body looks, the clock runs by the way that was really made. */
		void pace(Model q, Critter e, float delta, float hang) {
			if (q.bones == null) return; if (feet == null) feet = new Pace(q.bones, hind(e.species), e.species == Critter.Species.KANGAROO); if (!feet.walks()) return;
			double now = (e.age + delta) / 20.0, dt = now - paced; paced = now; boolean stands = (e.isOnGround() || air < .5 && Math.abs(vy) < 6) && !e.species.flies && !(e.isTouchingWater() && !e.isOnGround()) && hang < .1f && bent < .4 && !e.hasVehicle();
			feet.step(dt, -vx * Math.sin(yaw) + vz * Math.cos(yaw), turned, (size > 0 ? size : e.species.size()) * e.getScale() / 16.0, stands ? 1 - air : 0);
		}
		private double paced = Double.NaN, turned;
		/** A bird's and a hoofed beast's heel points back; whoever is heavy, or stands up like a man, bends his knees forward. */
		private static int hind(Critter.Species s) { return switch (s) { case ELEPHANT, MAMMOTH, RHINO, HIPPO, GORILLA, MACAQUE, BROWN_BEAR, BLACK_BEAR, WHITE_BEAR, BRACHIOSAURUS, STEGOSAURUS, ANKYLOSAURUS, TRICERATOPS -> -1; case OSTRICH, FLAMINGO, PEAFOWL, PHEASANT, TURKEY -> 1; default -> 0; }; }
		void walk(Stride.Rig rig, Critter e, float delta, boolean near, float hang) {
			if (rig.legs.isEmpty() && rig.spine.isEmpty()) return; if (stride == null) stride = new Stride(rig);
			double now = (e.age + delta) / 20.0, dt = now - stept; stept = now; net.minecraft.util.math.Vec3d p = e.getLerpedPos(delta);
			boolean stands = (e.isOnGround() || air < .5 && Math.abs(vy) < 6 || e.hasVehicle()) && !e.species.flies && !(e.isTouchingWater() && !e.isOnGround()) && hang < .1f && bent < .4;
			stride.step(Double.isNaN(dt) ? -1 : dt, p.x, p.y, p.z, Math.toRadians(MathHelper.lerpAngleDegrees(delta, e.prevBodyYaw, e.bodyYaw)), (size > 0 ? size : e.species.size()) * e.getScale() / 16.0, stands, near ? (x, y, z) -> under(e, x, y, z) : (x, y, z) -> y);
		}
		private static double under(Critter e, double x, double y, double z) {
			net.minecraft.util.hit.BlockHitResult h = e.getWorld().raycast(new net.minecraft.world.RaycastContext(new net.minecraft.util.math.Vec3d(x, y + 1.25, z), new net.minecraft.util.math.Vec3d(x, y - 1.35, z), net.minecraft.world.RaycastContext.ShapeType.COLLIDER, net.minecraft.world.RaycastContext.FluidHandling.NONE, net.minecraft.block.ShapeContext.absent()));
			return h.getType() == net.minecraft.util.hit.HitResult.Type.MISS ? Double.NaN : h.isInsideBlock() ? y : h.getPos().y;
		}
		Motion(int seed) { rnd = new java.util.Random(seed); }

		private static double[] glide(double x, double v, double to, double w, double dt) { double e = Math.exp(-w * dt), d = x - to, k = (v + w * d) * dt; return new double[] {to + (d + k) * e, (v - w * k) * e}; }
		private static double ease(double a, double b, double k) { return a + (b - a) * Math.min(1, k); }
		void follow(Critter e, float delta, boolean near) {
			double now = (e.age + delta) / 20.0, dt = now - t;
			net.minecraft.util.math.Vec3d p = e.getLerpedPos(delta);
			double w = Math.toRadians(MathHelper.lerpAngleDegrees(delta, e.prevBodyYaw, e.bodyYaw));
			if (!(dt >= 0 && dt < .5) || p.squaredDistanceTo(x, y, z) > 9) { t = now; x = p.x; y = p.y; z = p.z; yaw = w; vx = vy = vz = 0; carry = carryTo = p.y; carryV = 0; return; }
			if (dt < 1e-4) return;
			double k = Math.min(1, dt * 12), ox = vx, oz = vz;
			vx += ((p.x - x) / dt - vx) * k; vy += ((p.y - y) / dt - vy) * k; vz += ((p.z - z) / dt - vz) * k;
			double fx = -Math.sin(w), fz = Math.cos(w), speed = Math.hypot(vx, vz), acc = ((vx - ox) * fx + (vz - oz) * fz) / dt, turn = Math.IEEEremainder(w - yaw, 2 * Math.PI) / dt, q = Math.min(dt, .03), size = e.species.height;
			boolean fly = e.species.flies || e.isTouchingWater(), up = !e.isOnGround() && !fly && Math.abs(vy) > 1.2;
			bent = ease(bent, e.isTight() ? 1 : 0, dt * 7);
			turned = ease(turned, turn, dt * 9); lean = ease(lean, Math.max(-.22, Math.min(.22, acc * .018)) + (e.wet() && e.isTouchingWater() ? Math.max(-.6, Math.min(.6, -vy * .22)) : fly ? Math.min(.35, speed * .05) : 0), dt * 7);
			roll = ease(roll, Math.max(-.26, Math.min(.26, turn * Math.min(2.5, speed) * (fly ? .06 : .03))), dt * 6);
			dragV += (-drag * 70 - dragV * 7 - Math.max(-7, Math.min(7, turn)) * 8) * q; drag = Math.max(-.8, Math.min(.8, drag + dragV * q));
			liftV += (-lift * 80 - liftV * 8 + Math.max(-9, Math.min(9, vy)) * 7) * q; lift = Math.max(-.9, Math.min(.9, lift + liftV * q));
			double was = air; air = ease(air, up ? 1 : 0, dt * (up ? 10 : 16));
			if (was > .5 && !up) squashV += Math.min(9, 3 + Math.abs(vy) * .7) * 5;
			squashV += (-squash * 190 - squashV * 17) * q; squash = Math.max(-1.5, Math.min(5, squash + squashV * q));
			if (e.hurtTime > hurt) { flinch = 1; side = rnd.nextBoolean() ? 1 : -1; dragV += side * 9; squashV += 26; } hurt = e.hurtTime; flinch *= Math.exp(-dt * 8);
			pace = ease(pace, Math.min(1, speed / 2.5), dt * 6);
			boolean calm = speed < .12 && !e.isAttacking() && !e.hasPassengers() && e.isAlive();
			if ((next -= dt) < 0) {
				next = 1.2 + rnd.nextDouble() * 3.5; glanceTo = rnd.nextInt(3) == 0 ? 0 : (rnd.nextDouble() - .5) * 1.5; grazeTo = 0;
				if (calm && !e.species.hostile && rnd.nextInt(3) == 0) { grazeTo = 1; glanceTo = 0; next = 3 + rnd.nextDouble() * 3; }
			}
			if (!calm) { glanceTo = 0; grazeTo = 0; }
			glance = ease(glance, glanceTo, dt * 5); graze = ease(graze, grazeTo, dt * 3.2); chew += dt * 11;
			if (near && !fly && e.isOnGround()) { if ((felt += dt) > .03) { ground(e, p, fx, fz, speed); felt = 0; } } else { pitchTo = rollTo = 0; carryTo = p.y; }
			if (Math.abs(carry - p.y) > 1.6 || fly || up) { carry += (p.y - carry) * Math.min(1, dt * 18); carryV = 0; } // in the air the body simply follows
			else { double[] g = glide(carry, carryV, carryTo, 13, dt); carry = g[0]; carryV = g[1]; }
			double[] g = glide(slopeP, slopePV, pitchTo, 10, dt); slopeP = g[0]; slopePV = g[1]; g = glide(slopeR, slopeRV, rollTo, 10, dt); slopeR = g[0]; slopeRV = g[1];
			sink = p.y - carry;
			t = now; x = p.x; y = p.y; z = p.z; yaw = w;
		}
		private static double height(Critter e, double x, double y, double z) {
			net.minecraft.util.hit.BlockHitResult h = e.getWorld().raycast(new net.minecraft.world.RaycastContext(new net.minecraft.util.math.Vec3d(x, y + 1.05, z), new net.minecraft.util.math.Vec3d(x, y - 1.05, z), net.minecraft.world.RaycastContext.ShapeType.COLLIDER, net.minecraft.world.RaycastContext.FluidHandling.NONE, net.minecraft.block.ShapeContext.absent()));
			return h.getType() == net.minecraft.util.hit.HitResult.Type.MISS ? -1 : h.isInsideBlock() ? 1 : h.getPos().y - y;
		}
		/** Lies along stairs and slopes instead of floating over them. */
		private void ground(Critter e, net.minecraft.util.math.Vec3d p, double fx, double fz, double speed) {
			double l = Math.max(.35, e.species.width * grown * .55), s = e.species.width * grown * .34, f = height(e, p.x + fx * l, p.y, p.z + fz * l), b = height(e, p.x - fx * l, p.y, p.z - fz * l), a = height(e, p.x + fz * s, p.y, p.z - fx * s), r = height(e, p.x - fz * s, p.y, p.z + fx * s);
			boolean two = e.species.height > e.species.width * 1.5; double k = two ? .25 : .85;
			if (speed < .25) { f = Math.min(f, 0); a = Math.min(a, 0); r = Math.min(r, 0); b = Math.min(b, 0); } // standing next to a step is not climbing it
			pitchTo = (-Math.max(-.62, Math.min(.62, Math.atan2(f - b, l * 2))) * k); rollTo = (Math.max(-.4, Math.min(.4, Math.atan2(r - a, s * 2))) * k * .8);
			carryTo = p.y + Math.max(-.55, Math.min(.6, (f + b) * .5));
		}
	}

	public static class Model extends EntityModel<State> {
		private final Map<ModelPart, Float> soft = new HashMap<>(); // hangs behind the body
		private final java.util.List<ModelPart> front = new java.util.ArrayList<>(), hind = new java.util.ArrayList<>(), shins = new java.util.ArrayList<>();
		float seat, wide = 10, seatZ;
		final Map<String, ModelPart> parts;
		/** The first box of a part: where something can grow on it. */
		final Map<String, ModelPart.Cuboid> roof = new HashMap<>();
		private final Map<String, java.util.List<ModelPart>> chains = new HashMap<>();
		/** From the root down to the part, null: there is no such part. */
		java.util.List<ModelPart> chain(String n) { return chains.get(n); }
		/** The few boxes that shine, each with the way to it: one in twenty, the others need no second coat. */
		private java.util.List<java.util.List<String>> off = java.util.List.of();
		private record Lamp(ModelPart[] way, ModelPart.Cuboid[] boxes) { }
		private Lamp[] lamps = {};
		private void lamps(EntityRendererFactory.Context context, JsonObject o, Identifier picture) throws IOException {
			var found = context.getResourceManager().getResource(picture); if (found.isEmpty()) return; java.util.List<Lamp> all = new java.util.ArrayList<>();
			try (java.io.InputStream in = found.get().getInputStream(); net.minecraft.client.texture.NativeImage im = net.minecraft.client.texture.NativeImage.read(in)) {
				float k = im.getWidth() / (float) o.get("tw").getAsInt();
				for (JsonElement e : o.getAsJsonArray("parts")) {
					JsonArray q = e.getAsJsonObject().getAsJsonArray("boxes"); java.util.Set<Integer> lit = new java.util.HashSet<>();
					for (int i = 0; i < q.size(); i++) {
						JsonObject b = q.get(i).getAsJsonObject(); JsonArray c = b.getAsJsonArray("box"), uv = b.getAsJsonArray("uv"); int fine = b.has("k") ? b.get("k").getAsInt() : 1, w = (int) Math.ceil(f(c, 3) - 1e-4) * fine, h = (int) Math.ceil(f(c, 4) - 1e-4) * fine, d = (int) Math.ceil(f(c, 5) - 1e-4) * fine;
						int x0 = (int) (uv.get(0).getAsInt() * k), y0 = (int) (uv.get(1).getAsInt() * k), x1 = Math.min(im.getWidth(), (int) Math.ceil((uv.get(0).getAsInt() + 2 * d + 2 * w) * k)), y1 = Math.min(im.getHeight(), (int) Math.ceil((uv.get(1).getAsInt() + d + h) * k));
						for (int y = y0; y < y1 && !lit.contains(i); y++) for (int x = x0; x < x1; x++) { int a = im.getColorArgb(x, y); if (a >>> 24 > 0 && (a & 0xFFFFFF) != 0) { lit.add(i); break; } }
					}
					if (lit.isEmpty()) continue; String n = e.getAsJsonObject().get("name").getAsString(); java.util.List<ModelPart.Cuboid> l = new java.util.ArrayList<>(); parts.get(n).forEachCuboid(new MatrixStack(), (at, path, i, c) -> { if (path.isEmpty() && lit.contains(i)) l.add(c); });
					all.add(new Lamp(chain(n).toArray(new ModelPart[0]), l.toArray(new ModelPart.Cuboid[0])));
				}
			}
			lamps = all.toArray(new Lamp[0]);
		}
		void shine(MatrixStack m, net.minecraft.client.render.VertexConsumer v, int light, int overlay) {
			next: for (Lamp l : lamps) { for (ModelPart p : l.way) if (!p.visible) continue next; if (l.way[l.way.length - 1].hidden) continue; m.push(); for (ModelPart p : l.way) p.rotate(m); for (ModelPart.Cuboid c : l.boxes) c.renderCuboid(m.peek(), v, light, overlay, -1); m.pop(); }
		}
		boolean shines() { return lamps.length > 0; }
		/** One sinusoid on one axis of one part: 0-2 pitch yaw roll, 3-5 x y z. */
		private record Wave(ModelPart part, int axis, float amp, float freq, float phase) {
			void add(float t, float k) {
				float v = MathHelper.sin(t * freq + phase) * amp * k;
				switch (axis) { case 0 -> part.pitch += v; case 1 -> part.yaw += v; case 2 -> part.roll += v; case 3 -> part.pivotX += v; case 4 -> part.pivotY += v; default -> part.pivotZ += v; }
			}
		}
		/** Key frames: tick, pitch, yaw, roll [, x, y, z [, stretch]]. */
		private record Track(ModelPart part, float[][] keys) {
			/** A scene: straight from key to key, it was eased when it was made. */
			void play(float t) {
				int i = 0; while (i < keys.length - 2 && keys[i + 1][0] <= t) i++; float[] a = keys[i], b = keys[Math.min(i + 1, keys.length - 1)]; float u = b[0] <= a[0] ? 0 : MathHelper.clamp((t - a[0]) / (b[0] - a[0]), 0, 1);
				part.pitch += a[1] + (b[1] - a[1]) * u; part.yaw += a[2] + (b[2] - a[2]) * u; part.roll += a[3] + (b[3] - a[3]) * u; part.pivotX += a[4] + (b[4] - a[4]) * u; part.pivotY += a[5] + (b[5] - a[5]) * u; part.pivotZ += a[6] + (b[6] - a[6]) * u; part.xScale = part.yScale = part.zScale = Math.max(.001f, a[7] + (b[7] - a[7]) * u);
			}
			/** The first key as a whole pose, more or less of it. */
			void hold(float k) { float[] a = keys[0]; part.pitch += a[1] * k; part.yaw += a[2] * k; part.roll += a[3] * k; if (a.length > 6) { part.pivotX += a[4] * k; part.pivotY += a[5] * k; part.pivotZ += a[6] * k; } }
			void add(float t, float k) {
				int i = 0;
				while (i < keys.length - 1 && keys[i + 1][0] <= t) i++;
				if (i >= keys.length - 1) return;
				float[] a = keys[i], b = keys[i + 1];
				float u = (t - a[0]) / (b[0] - a[0]);
				u = b[0] - a[0] < 2.2f ? u : b[0] - a[0] < 5.5f ? 1 - (1 - u) * (1 - u) : u * u * (3 - 2 * u); // blows snap, the rest eases
				part.pitch += (a[1] + (b[1] - a[1]) * u) * k; part.yaw += (a[2] + (b[2] - a[2]) * u) * k; part.roll += (a[3] + (b[3] - a[3]) * u) * k;
				if (a.length > 6) { part.pivotX += (a[4] + (b[4] - a[4]) * u) * k; part.pivotY += (a[5] + (b[5] - a[5]) * u) * k; part.pivotZ += (a[6] + (b[6] - a[6]) * u) * k; }
				if (a.length > 7 && k == 1) part.zScale = a[7] + (b[7] - a[7]) * u;
			}
		}
		private final java.util.List<Wave> idle = new java.util.ArrayList<>(), walk = new java.util.ArrayList<>();
		private final java.util.List<java.util.List<Track>> clips = new java.util.ArrayList<>(); private final java.util.List<Track> end = new java.util.ArrayList<>(); JsonArray cues = new JsonArray();
		private java.util.List<Track> pose = java.util.List.of(); // told to wait
		private final boolean data;

		private final boolean exo; final Stride.Rig rig; private final Map<String, float[]> rest = new HashMap<>(); private final java.util.List<Wave> steps = new java.util.ArrayList<>();
		final java.util.List<Stride.Part> bones; private float beat = 1; private static final java.util.List<Stride.Part> list = new java.util.ArrayList<>();
		private static Stride.Rig rig(JsonObject o, Critter.Species species, Map<String, float[]> rest) {
			list.clear();
			for (JsonElement e : o.getAsJsonArray("parts")) {
				JsonObject p = e.getAsJsonObject(); java.util.List<double[]> boxes = new java.util.ArrayList<>(); JsonArray t = p.getAsJsonArray("pivot"), r = p.getAsJsonArray("rot");
				for (JsonElement q : p.getAsJsonArray("boxes")) { JsonArray c = q.getAsJsonObject().getAsJsonArray("box"); double[] b = new double[6]; for (int i = 0; i < 6; i++) b[i] = c.get(i).getAsDouble(); boxes.add(b); }
				String name = p.get("name").getAsString(); rest.put(name, new float[] {f(r, 0), f(r, 1), f(r, 2)});
				list.add(new Stride.Part(name, p.get("parent").getAsString(), new double[] {f(t, 0), f(t, 1), f(t, 2)}, new double[] {f(r, 0), f(r, 1), f(r, 2)}, boxes));
			}
			return new Stride.Rig(list, species.flies);
		}
		private static double[] turn(ModelPart p) { return Stride.turn(p.pitch, p.yaw, p.roll); }
		/** Last of all: the spine follows the way the head went, and every foot goes where it stands. */
		private void plant(State s) {
			Motion m = s.m; if (m == null || m.stride == null || s.asleep || s.death > 0) return; double k = size(s) * s.baseScale / 16.0;
			if (!rig.spine.isEmpty()) { double[][] b = m.stride.bends(k); parts.get("body").pivotY -= (float) m.stride.front(k); for (int i = 0; i < b.length; i++) { ModelPart p = parts.get(rig.spine.get(i)); p.pitch += (float) b[i][0]; p.yaw += (float) b[i][1]; p.roll += (float) b[i][2]; } }
			float w = (float) m.stride.weight(); if (rig.legs.isEmpty() || w < .01f) return;
			Map<String, double[][]> frames = new HashMap<>();
			for (int i = 0; i < rig.legs.size(); i++) {
				Stride.Rig.Leg l = rig.legs.get(i); ModelPart leg = parts.get(l.name), shin = parts.get(l.shin); if (!leg.visible) continue;
				double[][] f = frames.computeIfAbsent(l.parent, n -> { double[] r = turn(getRootPart()), t = {getRootPart().pivotX, getRootPart().pivotY, getRootPart().pivotZ}; if (!n.isEmpty()) for (ModelPart p : chain(n)) if (p != getRootPart()) { t = M3.add(t, M3.apply(r, p.pivotX, p.pivotY, p.pivotZ)); r = M3.mul(r, turn(p)); } return new double[][] {r, t}; });
				double[] a = m.stride.solve(i, k, f[0], f[1]); set(leg, rest.get(l.name), a, 0, w); set(shin, rest.get(l.shin), a, 3, w);
			}
		}
		/** What a blow or a jump adds to a leg stays on top of where it stands. */
		private static void set(ModelPart p, float[] rest, double[] a, int at, float w) {
			float x = (float) a[at] + p.pitch - rest[0], y = (float) a[at + 1] + p.yaw - rest[1], z = (float) a[at + 2] + p.roll - rest[2];
			p.pitch += turned(x - p.pitch) * w; p.yaw += turned(y - p.yaw) * w; p.roll += turned(z - p.roll) * w;
		}
		private static float turned(float a) { return (float) Math.IEEEremainder(a, 2 * Math.PI); }

		Model(Map<String, ModelPart> parts, JsonObject o, Critter.Species species) {
			super(parts.get(""));
			off = dev.center.arachnophobia.Brute.comesOff(species); exo = species.exo(); rig = rig(o, species, rest); bones = o.has("idle") && !species.flies ? new java.util.ArrayList<>(list) : null; list.clear();
			this.parts = parts;
			for (Map.Entry<String, ModelPart> e : parts.entrySet()) {
				String n = e.getKey();
				float w = n.startsWith("tail") ? n.length() > 4 ? .8f : 1 : n.startsWith("ear") ? .7f : n.equals("cape") ? .8f : n.equals("rags") ? .7f : n.equals("robe") ? .3f : n.startsWith("ant") || n.startsWith("stalk") ? .6f : n.startsWith("ten") || n.startsWith("tez") ? .55f : n.startsWith("str") || n.equals("crest") || n.equals("rig") ? .5f : 0;
				if (w > 0) soft.put(e.getValue(), w);
				if (n.startsWith("shin")) shins.add(e.getValue());
			}
			Map<String, String> up = new HashMap<>(); for (JsonElement e : o.getAsJsonArray("parts")) up.put(e.getAsJsonObject().get("name").getAsString(), e.getAsJsonObject().get("parent").getAsString());
			for (String n : up.keySet()) { java.util.LinkedList<ModelPart> way = new java.util.LinkedList<>(); for (String q = n; q != null && !q.isEmpty(); q = up.get(q)) way.addFirst(parts.get(q)); way.addFirst(parts.get("")); chains.put(n, way); parts.get(n).forEachCuboid(new MatrixStack(), (e, path, i, c) -> { if (path.isEmpty() && i == 0) roof.put(n, c); }); }
			int legs = 0; while (parts.containsKey("leg" + legs)) legs++;
			for (int i = 0; i < legs; i++) (legs > 2 ? i < legs / 2 ? front : hind : i == 0 ? front : hind).add(parts.get("leg" + i));
			for (JsonElement e : o.getAsJsonArray("parts")) { JsonObject p = e.getAsJsonObject(); if (!p.get("name").getAsString().equals("body")) continue; seat = 99; for (JsonElement q : p.getAsJsonArray("boxes")) { JsonArray c = q.getAsJsonObject().getAsJsonArray("box"); if (f(c, 2) < 3 && f(c, 2) + f(c, 5) > -1 && f(c, 1) < seat) { seat = f(c, 1); wide = f(c, 3); } } }
			data = o.has("idle");
			if (!data) return;
			waves(o.getAsJsonArray("idle"), idle); waves(o.getAsJsonArray("walk"), walk); if (!rig.legs.isEmpty()) { java.util.Set<ModelPart> own = new java.util.HashSet<>(); for (Stride.Rig.Leg l : rig.legs) { own.add(parts.get(l.name)); own.add(parts.get(l.shin)); } for (Wave w : walk) if (own.contains(w.part)) steps.add(w); walk.removeAll(steps); }
			if (rig.legs.isEmpty() && bones != null && new Pace(bones, 1, false).walks()) { for (Wave w : walk) { if (w.part == parts.get("leg0") && w.axis == 0) beat = w.freq; for (int i = 0; i < 4; i++) if (w.part == parts.get("leg" + i) || w.part == parts.get("shin" + i) || w.part == parts.get("paw" + i)) { steps.add(w); break; } } walk.removeAll(steps); }
			if (o.has("end")) { JsonObject z = o.getAsJsonObject("end"); for (Map.Entry<String, JsonElement> e : z.getAsJsonObject("tracks").entrySet()) { JsonArray rows = e.getValue().getAsJsonArray(); float[][] keys = new float[rows.size()][]; for (int i = 0; i < keys.length; i++) { JsonArray r = rows.get(i).getAsJsonArray(); keys[i] = new float[8]; for (int j = 0; j < 8; j++) keys[i][j] = f(r, j) * (j > 0 && j < 4 ? MathHelper.RADIANS_PER_DEGREE : 1); } end.add(new Track(part(e.getKey()), keys)); } cues = z.getAsJsonArray("cues"); }
			for (Map.Entry<String, JsonElement> clip : o.getAsJsonObject("clips").entrySet()) {
				java.util.List<Track> tracks = new java.util.ArrayList<>();
				for (Map.Entry<String, JsonElement> e : clip.getValue().getAsJsonObject().entrySet()) {
					JsonArray rows = e.getValue().getAsJsonArray();
					float[][] keys = new float[rows.size()][];
					for (int i = 0; i < keys.length; i++) { JsonArray r = rows.get(i).getAsJsonArray(); keys[i] = new float[r.size()]; for (int j = 0; j < r.size(); j++) keys[i][j] = f(r, j) * (j > 0 && j < 4 ? MathHelper.RADIANS_PER_DEGREE : 1); }
					tracks.add(new Track(part(e.getKey()), keys));
				}
				if (clip.getKey().equals("sit")) pose = tracks; else clips.add(tracks);
			}
		}
		private ModelPart part(String name) { ModelPart p = parts.get(name); if (p == null) throw new IllegalStateException("No model part " + name); return p; }
		private void waves(JsonArray in, java.util.List<Wave> out) { for (JsonElement e : in) { JsonArray a = e.getAsJsonArray(); int axis = a.get(1).getAsInt(); out.add(new Wave(part(a.get(0).getAsString()), axis, f(a, 2) * (axis < 3 ? MathHelper.RADIANS_PER_DEGREE : 1), f(a, 3), f(a, 4))); } }

		private static float m_(State s) { return s.m.feet != null && s.m.feet.walks() ? (float) s.m.feet.weight() : s.m.stride == null ? 0 : (float) s.m.stride.weight(); }
		private void animate(State s) {
			for (java.util.List<Track> c : clips) for (Track t : c) t.part.zScale = 1; for (Track t : end) t.part.xScale = t.part.yScale = t.part.zScale = 1;
			if (s.death > 0 && !end.isEmpty()) { for (Track t : end) t.play(s.death); return; }
			if (s.species == Critter.Species.MIMIC) {
				for (Map.Entry<String, ModelPart> e : parts.entrySet()) if (!e.getKey().isEmpty() && !e.getKey().equals("body") && !e.getKey().equals("lid")) e.getValue().visible = !s.asleep;
				if (s.asleep) { parts.get("lid").pitch = 0; parts.get("body").pivotY += 6; return; }
			}
			else if (s.asleep) return; // a statue
			float step = s.limbFrequency * .6662f / Math.max(s.species.lap() || s.species.cat() ? 1 : .6f, size(s)), amp = Math.min(1, s.limbAmplitudeMultiplier);
			Pace feet = s.m == null || s.m.feet == null || !s.m.feet.walks() ? null : s.m.feet; if (feet != null && feet.weight() > .01) step = MathHelper.lerp((float) feet.weight(), step, (float) (feet.turns() * 2 * Math.PI) / beat);
			for (Wave w : idle) w.add(s.age, s.species.bird() ? 1 - s.sit * .96f : 1);
			if (amp > .01f) { for (Wave w : walk) w.add(step, amp); if (s.m != null && m_(s) < .99f) for (Wave w : steps) w.add(step, amp * (1 - m_(s))); }
			if (feet != null && feet.weight() > .01 && s.sit < .99f) { float k = 1 - s.sit; feet.solve(); getRootPart().pivotY += (float) feet.drop * k; for (Pace.Leg l : feet.legs) { parts.get(l.leg).pitch += (float) l.a * k; if (l.shin != null) parts.get(l.shin).pitch += (float) l.b * k; if (l.paw != null) parts.get(l.paw).pitch += (float) l.c * k; } }
			int clip = s.species.mini || s.m != null && s.m.scene ? s.clip - 1 : 0;
			if (s.since >= 0 && clip >= 0 && clip < clips.size()) for (Track t : clips.get(clip)) t.add(s.since, 1);
			int was = s.clipWas - 1; float fade = 1 - s.since / 6; if (s.species.mini && fade > 0 && fade <= 1 && was >= 0 && was < clips.size()) for (Track t : clips.get(was)) t.add(s.sinceWas - s.since, fade * fade * (3 - 2 * fade)); // a blow grows out of the one before it
			if (s.sit > .01f) for (Track t : pose) t.hold(s.sit);
			ModelPart head = parts.get("head"), neck = parts.get("neck");
			if (head != null && s.species != Critter.Species.HOODSNAKE) { head.yaw += s.yawDegrees * MathHelper.RADIANS_PER_DEGREE * (neck == null ? .8f : .5f); head.pitch += s.pitch * MathHelper.RADIANS_PER_DEGREE * .6f; }
			if (neck != null) neck.yaw += s.yawDegrees * MathHelper.RADIANS_PER_DEGREE * .35f; if (head != null && s.species == Critter.Species.FALSEFACE) head.yaw += s.yawDegrees * MathHelper.RADIANS_PER_DEGREE * .15f; // all the way round
		}

		private static void tilt(ModelPart root, double pitch, double roll) { // around the ground under the feet, not around the shoulders
			root.pitch += (float) pitch; root.roll += (float) roll;
			double c = 24 * Math.cos(pitch);
			root.pivotX += (float) (c * Math.sin(roll)); root.pivotY += (float) (24 - c * Math.cos(roll)); root.pivotZ -= (float) (24 * Math.sin(pitch));
		}

		private void body(State s) {
			Motion m = s.m;
			if (m == null || s.asleep) return;
			ModelPart root = getRootPart(), head = parts.get("head"), neck = parts.get("neck"), jaw = parts.get("jaw"), body = parts.get("body");
			if (s.death > 0) { if (end.isEmpty()) fall(s, root, head, neck); return; }
			boolean chain = !rig.spine.isEmpty(); tilt(root, chain ? 0 : m.slopeP + m.lean, (chain ? 0 : m.slopeR + m.roll) + m.flinch * m.side * .10);
			if (!chain) root.pivotY += (float) (m.sink * 16);
			if (body != null) { body.pivotY += (float) m.squash * Math.min(1.4f, s.species.height * .6f); body.pitch -= (float) (m.flinch * .10); }
			for (Map.Entry<ModelPart, Float> e : soft.entrySet()) { ModelPart p = e.getKey(); float w = e.getValue(); p.yaw += (float) m.drag * w; p.pitch += (float) (m.lift * .7 + m.pace * .16) * w; }
			if (head != null) { head.yaw += (float) (m.glance * .7); head.roll += (float) (m.flinch * m.side * .30 + m.glance * .08); head.pitch += (float) (-m.flinch * .35 + (neck == null ? .55 : .35) * m.graze + m.squash * .03); }
			if (neck != null) { neck.yaw += (float) (m.glance * .35); neck.pitch += (float) (.85 * m.graze); }
			if (jaw != null) jaw.pitch += (float) (m.flinch * .45 + m.graze * (.14 + .14 * Math.sin(m.chew)));
			if (m.air > .02) { float a = (float) m.air, v = (float) Math.max(-1, Math.min(1, m.vy * .16)); for (ModelPart p : front) p.pitch += a * (-.55f - .25f * v); for (ModelPart p : hind) p.pitch += a * (.50f + .35f * v); for (ModelPart p : shins) p.pitch += a * .45f; }
		}

		/** Knees, then the face. The small ones simply let go. */
		private void fall(State s, ModelPart root, ModelPart head, ModelPart neck) {
			float t = s.death, limp = Math.min(1, t / 14);
			if (!s.species.mini) {
				for (ModelPart p : front) p.pitch += limp * -.5f; for (ModelPart p : hind) p.pitch += limp * .55f; for (ModelPart p : shins) p.pitch += limp * .5f;
				if (head != null) { head.pitch += limp * .4f; head.roll += limp * .35f; } return;
			}
			float kneel = Math.min(1, t / 16); kneel = kneel * kneel * (3 - 2 * kneel);
			float drop = Math.max(0, Math.min(1, (t - 20) / 13)), hit = drop * drop, bounce = t > 33 ? (float) (Math.exp(-(t - 33) * .28) * Math.sin((t - 33) * .8) * .10) : 0;
			boolean four = front.size() + hind.size() > 2 || s.species == Critter.Species.MIREQUEEN;
			for (ModelPart p : front) p.pitch += kneel * (four ? -1.15f : -.85f); for (ModelPart p : hind) p.pitch += kneel * (four ? 1.0f : -.65f); for (ModelPart p : shins) p.pitch += kneel * 1.75f;
			root.pivotY += kneel * (four ? 7 : 11) * (1 - hit * .5f);
			if (head != null) { head.pitch += kneel * .7f - hit * .5f; head.roll += hit * .3f; } if (neck != null) neck.pitch += kneel * .5f;
			for (String n : new String[] {"armL", "armR", "a0L", "a0R", "a1L", "a1R", "a2L", "a2R"}) { ModelPart p = parts.get(n); if (p != null) { p.pitch += kneel * .35f - hit * 1.5f; p.roll += (n.endsWith("L") ? -1 : 1) * hit * .5f; } }
			if (four) tilt(root, 0, (hit * 1.25f - bounce)); else tilt(root, hit * 1.45f - bounce, 0);
		}

		private ModelPart[] crumbs; private float[] sizes;
		/** Teeth and hairs nobody could make out from here are not sent to the card at all. */
		private void crumbs(State s) {
			if (crumbs == null) {
				java.util.List<ModelPart> l = new java.util.ArrayList<>(); java.util.List<Float> z = new java.util.ArrayList<>(); MatrixStack m = new MatrixStack();
				for (Map.Entry<String, ModelPart> e : parts.entrySet()) { if (e.getKey().isEmpty()) continue; float[] big = {0}; e.getValue().forEachCuboid(m, (at, path, i, c) -> { if (path.isEmpty()) { float a = c.maxX - c.minX, b = c.maxY - c.minY, d = c.maxZ - c.minZ, most = Math.max(a, Math.max(b, d)), least = Math.min(a, Math.min(b, d)), mid = a + b + d - most - least; big[0] = Math.max(big[0], (float) Math.sqrt(most * Math.max(mid, .2f))); } }); if (big[0] > 0 && big[0] < 6) { l.add(e.getValue()); z.add(big[0] / 16); } }
				crumbs = l.toArray(new ModelPart[0]); sizes = new float[crumbs.length]; for (int i = 0; i < sizes.length; i++) sizes[i] = z.get(i);
			}
			double far = Math.sqrt(s.squaredDistanceToCamera); float see = far < 14 ? 0 : (float) (far - 8) * .0085f / Math.max(.5f, s.baseScale); for (int i = 0; i < crumbs.length; i++) crumbs[i].hidden = sizes[i] < see;
		}

		@Override
		public void setAngles(State s) {
			if (head0 != null) { head0.xScale = head0.yScale = head0.zScale = 1; }
			arrange(s);
		}
		private ModelPart head0; private boolean looked; float[] trunk;
		/** A child's big head, a hand on the back, the leap of a cat, wheels. */
		private void life(State s) {
			if (!looked) { looked = true; head0 = parts.get("head"); } if (head0 != null && s.young > 0) head0.xScale = head0.yScale = head0.zScale = 1 + .45f * s.young;
			if (s.stroked > 0 && head0 != null) { float k = MathHelper.sin(s.stroked * MathHelper.PI); head0.pitch -= .22f * k; head0.roll += .30f * k * MathHelper.sin(s.age * .25f); }
			if (s.engine) for (int i = 0; i < 4; i++) { ModelPart w = parts.get("wheel" + i); if (w != null) w.pitch = -s.limbFrequency * .55f; }
			if (Math.abs(s.leap) > .01f) { // up: the forelegs reach, the hind ones push; down: all four forward
				float l = s.leap, up = Math.max(0, l), down = Math.max(0, -l); ModelPart b = parts.get("body"); if (b != null) b.pitch += -.55f * up + .40f * down;
				for (int i = 0; i < 4; i++) { ModelPart q = parts.get("leg" + i); if (q == null) continue; q.pitch += i < 2 ? -1.25f * up - .7f * down : 1.05f * up + .25f * down; } ModelPart t = parts.get("tail"); if (t != null) t.pitch += .5f * up - .4f * down;
			}
		}
		private void arrange(State s) {
			super.setAngles(s); if (exo) for (Map.Entry<String, ModelPart> e : parts.entrySet()) { String n = e.getKey(); if (!n.isEmpty()) e.getValue().hidden = s.inside && !n.startsWith("leg") && !n.startsWith("shin"); } // from the seat one sees the legs working below and nothing in front of the eyes
			for (int i = 0; i < s.limbs; i++) { ModelPart p = parts.get("leg" + ((i >> 1) * 2 + ((i & 1) == 1 ? 0 : 1))); if (p != null) p.visible = (s.lost >> i & 1) == 0; }
			for (int i = 0; i < off.size(); i++) for (String n : off.get(i)) { ModelPart p = parts.get(n); if (p != null) p.visible = (s.broken >> i & 1) == 0; }
			if (!exo) crumbs(s);
			if (data) { animate(s); body(s); if (s.death <= 0 || end.isEmpty()) plant(s); life(s); return; }
			float walk = s.limbFrequency * .6662f, amp = Math.min(1, s.limbAmplitudeMultiplier), t = s.age;
			boolean slow = s.species == Critter.Species.EMBERTORT;
			parts.forEach((name, p) -> {
				if (name.startsWith("leg")) { int i = name.charAt(3) - '0'; p.pitch += MathHelper.cos(walk * (slow ? .7f : 1) + (i == 0 || i == 3 ? 0 : MathHelper.PI)) * (slow ? .6f : 1.1f) * amp; }
				else if (name.equals("head")) { p.yaw += s.yawDegrees * MathHelper.RADIANS_PER_DEGREE * .8f; p.pitch += s.pitch * MathHelper.RADIANS_PER_DEGREE * .8f - s.attack * .35f; }
				else if (name.equals("jaw")) p.pitch += (s.angry ? .22f : .03f) + .04f * MathHelper.sin(t * .15f) + s.attack * .6f;
				else if (name.startsWith("tail")) { p.yaw += MathHelper.sin(t * .12f + (name.length() > 4 ? -.8f : 0)) * .22f + MathHelper.cos(walk) * .25f * amp; }
				else if (name.startsWith("ear")) p.roll += MathHelper.sin(t * .07f + (name.endsWith("L") ? 0 : 1.5f)) * .06f;
				else if (name.startsWith("ant") && s.species == Critter.Species.SILKWORM) p.pitch += MathHelper.sin(t * .11f + (name.endsWith("L") ? 0 : 1)) * .15f;
				else if (name.startsWith("wing") || name.startsWith("tip")) {
					int side = name.endsWith("L") ? 1 : -1; boolean ray = s.species == Critter.Species.VOIDRAY;
					float beat = MathHelper.sin(t * (ray ? .13f : 1.1f) - (name.startsWith("tip") ? .9f : 0)) * (ray ? .38f : .75f);
					if (ray) p.roll -= side * beat; else { p.roll -= side * beat * .5f; p.yaw += side * (beat * .45f - .25f); }
				}
				else if (name.startsWith("seg") || name.equals("body") && s.species == Critter.Species.SILKWORM) { int k = name.equals("body") ? 0 : name.charAt(3) - '0'; p.pivotY += -Math.max(0, MathHelper.sin(walk * 1.5f - k * 1.2f)) * 2.6f * amp; }
			});
			body(s);
			if (s.species == Critter.Species.VOIDRAY || s.species == Critter.Species.SHRIEKER) getRootPart().pivotY += MathHelper.sin(t * .1f) * 1.2f;
			plant(s);
		}
	}

	/** A seat of leather on whatever back there is. */
	private static class Saddle extends FeatureRenderer<State, Model> {
		private static final Identifier TEX = Arachnophobia.id("textures/entity/fauna/saddle.png");
		private final ModelPart part;
		Saddle(FeatureRendererContext<State, Model> context) {
			super(context);
			ModelData d = new ModelData();
			d.getRoot().addChild("s", ModelPartBuilder.create().uv(0, 0).cuboid(-5.5f, -.6f, -7, 11, 1, 14).uv(0, 15).cuboid(-3.5f, -2.4f, -5, 7, 2, 9).uv(32, 15).cuboid(-2.5f, -5, -6, 5, 3, 2).uv(32, 20).cuboid(-3.5f, -5.4f, 3.4f, 7, 4, 2)
					.uv(0, 26).cuboid(5, 0, -4, 1, 7, 7).uv(16, 26).cuboid(-6, 0, -4, 1, 7, 7).uv(32, 26).cuboid(5.4f, 7, -1.5f, 1, 3, 3).uv(40, 26).cuboid(-6.4f, 7, -1.5f, 1, 3, 3), ModelTransform.NONE);
			part = TexturedModelData.of(d, 64, 48).createModel().getChild("s");
		}
		@Override
		public void render(MatrixStack matrices, VertexConsumerProvider consumers, int light, State s, float yaw, float pitch) {
			if (!s.saddled || s.invisible) return;
			Model m = getContextModel(); ModelPart body = m.parts.get("body"), hump = s.species.arachnid() ? m.parts.get("tail") : null;
			if (body == null) return;
			matrices.push(); m.getRootPart().rotate(matrices); body.rotate(matrices);
			if (hump != null) { hump.rotate(matrices); matrices.translate(0, -4f / 16, 5 / 16f); matrices.scale(.72f, .72f, .72f); part.render(matrices, consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(TEX)), light, OverlayTexture.DEFAULT_UV); matrices.pop(); return; }
			matrices.translate(0, (m.seat - .2f) / 16, .04f); float k = Math.max(.8f, m.wide / 11.2f); matrices.scale(k, Math.min(1.15f, k), Math.min(1.1f, k));
			part.render(matrices, consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(TEX)), light, OverlayTexture.DEFAULT_UV);
			matrices.pop();
		}
	}

	/** A chest strapped to the back. */
	private static class Cargo extends FeatureRenderer<State, Model> {
		Cargo(FeatureRendererContext<State, Model> context) { super(context); }
		@Override public void render(MatrixStack m, VertexConsumerProvider v, int light, State s, float yaw, float pitch) {
			if (!s.laden || s.invisible) return; Model q = getContextModel(); ModelPart body = q.parts.get("body"); if (body == null) return;
			float k = Math.max(.62f, q.wide / 26f); m.push(); q.getRootPart().rotate(m); body.rotate(m); m.translate(0, (q.seat - .2f) / 16, .12f); m.scale(k, -k, -k); m.translate(-.5f, -.06f, -.5f);
			net.minecraft.client.MinecraftClient.getInstance().getBlockRenderManager().renderBlockAsEntity(net.minecraft.block.Blocks.BARREL.getDefaultState(), m, v, light, OverlayTexture.DEFAULT_UV);
			m.pop();
		}
	}
	private static class Glow extends FeatureRenderer<State, Model> {
		private final RenderLayer[] layer;
		Glow(FeatureRendererContext<State, Model> context, RenderLayer[] layer) { super(context); this.layer = layer; }
		@Override public void render(MatrixStack matrices, VertexConsumerProvider consumers, int light, State state, float yaw, float pitch) { if (!state.invisible && state.deathTime == 0 && state.squaredDistanceToCamera < 4096 * Math.max(1, state.width * state.width) && getContextModel().shines()) getContextModel().shine(matrices, consumers.getBuffer(layer[state.breed]), 15728640, OverlayTexture.DEFAULT_UV); }
	}
}
