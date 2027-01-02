package dev.center.arachnophobia.client;

import java.util.HashMap;
import java.util.Map;

import dev.center.arachnophobia.Arms;
import dev.center.arachnophobia.Critter;
import dev.center.arachnophobia.Satchel;
import dev.center.arachnophobia.Titan;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.passive.CatEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** The cat in one's arms and the pack on one's back, as others and as one's own eyes see them. */
public final class Cuddle {
	private Cuddle() { }
	private record Pet(NbtCompound from, LivingEntity body) { }
	private static final Map<Integer, Pet> PETS = new HashMap<>();

	static void clear() { PETS.clear(); }
	private static LivingEntity pet(PlayerEntity p) {
		NbtCompound n = p.getAttached(Arms.HELD); if (n == null || n.isEmpty()) { PETS.remove(p.getId()); return null; }
		Pet q = PETS.get(p.getId());
		if (q == null || q.from != n || q.body != null && q.body.getWorld() != p.getWorld()) { Entity e = EntityType.getEntityFromNbt(n, p.getWorld(), SpawnReason.LOAD).orElse(null); q = new Pet(n, e instanceof LivingEntity l ? l : null); PETS.put(p.getId(), q); }
		LivingEntity e = q.body; if (e == null) return null;
		e.setPosition(p.getPos()); e.lastRenderX = e.prevX = p.getX(); e.lastRenderY = e.prevY = p.getY(); e.lastRenderZ = e.prevZ = p.getZ(); e.age = p.age; e.setOnGround(true);
		if (e instanceof Critter c) { c.stay(true); c.sit = 1; } else if (e instanceof CatEntity c) { c.setSitting(true); c.setInSittingPose(true); }
		return e;
	}
	private static void draw(LivingEntity e, float yaw, float look, float delta, MatrixStack m, VertexConsumerProvider v, int light, float big) {
		float z = big / Math.max(.62f, Math.max(e.getWidth(), e.getHeight() * .8f)); if (z > 1) z = 1; m.scale(z, z, z);
		e.bodyYaw = e.prevBodyYaw = yaw; e.setYaw(yaw); e.prevYaw = yaw; e.headYaw = e.prevHeadYaw = yaw + look; e.setPitch(6); e.prevPitch = 6;
		EntityRenderDispatcher d = MinecraftClient.getInstance().getEntityRenderDispatcher(); d.setRenderShadows(false); d.render(e, 0, 0, 0, delta, m, v, light); d.setRenderShadows(true);
	}
	private static PlayerEntity who(PlayerEntityRenderState s) { MinecraftClient c = MinecraftClient.getInstance(); return c.world != null && c.world.getEntityById(s.id) instanceof PlayerEntity p ? p : null; }

	/** One arm under it, the other round it. */
	public static void pose(BipedEntityModel<?> model, BipedEntityRenderState state) {
		if (!(state instanceof PlayerEntityRenderState s) || s.spectator || state.isGliding || state.leaningPitch > .3f) return; PlayerEntity p = who(s); if (p == null || !Arms.holds(p) || Titan.held(p) != null) return;
		boolean left = p.getMainArm() == net.minecraft.util.Arm.LEFT; var other = left ? model.rightArm : model.leftArm; var main = left ? model.leftArm : model.rightArm; float q = left ? -1 : 1, b = MathHelper.sin(state.age * .07f) * .02f;
		other.pitch = -1.02f + b; other.yaw = .52f * q; other.roll = 0; if (p.getMainHandStack().isEmpty() && s.handSwingProgress <= 0) { main.pitch = -.86f + b; main.yaw = -.46f * q; main.roll = 0; }
	}

	private static final class OnBody extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
		OnBody(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> c) { super(c); }
		@SuppressWarnings("unchecked") @Override public void render(MatrixStack m, VertexConsumerProvider v, int light, PlayerEntityRenderState s, float yaw, float pitch) {
			PlayerEntity p = who(s); if (p == null || s.invisible || s.spectator) return; PlayerEntityModel b = getContextModel(); Gear.limbs(p, m, v, light, s, (BipedEntityModel<BipedEntityRenderState>) (BipedEntityModel<?>) b); int pack = p.getAttachedOrElse(Satchel.WORN, 0);
			if (pack > 0 && Titan.held(p) == null && !p.getEquippedStack(net.minecraft.entity.EquipmentSlot.CHEST).isOf(net.minecraft.item.Items.ELYTRA)) { m.push(); b.getRootPart().rotate(m); b.body.rotate(m); m.translate(0, 0, .13f); Heavy.draw(Satchel.Size.values()[Math.min(pack, Satchel.Size.values().length) - 1].id(), m, v, light, false); m.pop(); }
			LivingEntity e = s.isGliding || s.leaningPitch > .3f ? null : pet(p); if (e == null) return;
			m.push(); b.getRootPart().rotate(m); b.body.rotate(m); m.translate(.04f, .60f, -.34f); m.scale(-1, -1, 1); draw(e, 118, 34 + 6 * MathHelper.sin(s.age * .05f), s.age - p.age, m, v, light, .62f); m.pop();
		}
	}

	/** Before one's own eyes, low on the side of the free hand. */
	public static void inHand(PlayerEntity p, float delta, MatrixStack m, VertexConsumerProvider v, int light) {
		LivingEntity e = Titan.held(p) != null ? null : pet(p); if (e == null) return; boolean left = p.getMainArm() == net.minecraft.util.Arm.LEFT; float t = p.age + delta;
		m.push(); m.translate(left ? .40f : -.40f, -.84f + .008f * MathHelper.sin(t * .07f), -1.0f); draw(e, left ? 40 : -40, (left ? -22 : 22) + 7 * MathHelper.sin(t * .045f), delta, m, v, light, .46f); m.pop();
	}

	static void register() { LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> { if (renderer instanceof PlayerEntityRenderer p) helper.register(new OnBody(p)); }); }
}
