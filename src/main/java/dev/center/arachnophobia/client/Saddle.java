package dev.center.arachnophobia.client;

import dev.center.arachnophobia.Critter;
import dev.center.arachnophobia.SpiderMob;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** The rider sits where the back is drawn, not where the box of the beast ends: he sways with it, his legs go round it. */
public final class Saddle {
	private Saddle() { }
	/** Glides, so that the camera does not feel every step. */
	private static Vec3d ease(Vec3d was, Vec3d to) { return was == null || was.squaredDistanceTo(to) > 4 ? to : was.add(to.subtract(was).multiply(.22)); }
	static void spider(SpiderMob e, Gait.Bone ceph, Mesh.Part part, double scale) {
		double[] q = part.box(); double k = scale * ceph.k; double[] at = M3.add(M3.scale(M3.apply(ceph.r, q[0], q[1] + q[4] * .86, q[2] - q[5] * .45), k), ceph.t); e.seat = ease(e.seat, new Vec3d(at[0], at[1], at[2])); e.seatAge = e.age;
	}
	static void beast(Critter e, CritterRenderer.Motion m) {
		double h = e.saddle(), a = Math.toRadians(e.bodyYaw), p = Math.sin(m.slopeP) * .15; e.seat = ease(e.seat, new Vec3d(-Math.sin(a) * p, h - MathHelper.clamp(m.sink, -.7, .7), Math.cos(a) * p)); e.seatAge = e.age;
	}
	public static void pose(BipedEntityModel<?> model, BipedEntityRenderState state) {
		if (!state.hasVehicle || !(state instanceof PlayerEntityRenderState s) || MinecraftClient.getInstance().world == null) return; Entity r = MinecraftClient.getInstance().world.getEntityById(s.id), on = r == null ? null : r.getVehicle(); if (!(on instanceof SpiderMob) && !(on instanceof Critter c && !c.species.exo())) return;
		float wide = MathHelper.clamp(on.getWidth() * .34f, .30f, .80f), sway = MathHelper.sin(state.limbFrequency * .6f) * .05f * Math.min(1, state.limbAmplitudeMultiplier);
		model.rightLeg.pitch = model.leftLeg.pitch = -.92f; model.rightLeg.yaw = wide; model.leftLeg.yaw = -wide; model.rightLeg.roll = .16f + sway; model.leftLeg.roll = -.16f + sway;
		if (s.handSwingProgress > 0) return; if (s.rightArmPose == BipedEntityModel.ArmPose.EMPTY) { model.rightArm.pitch = -.72f + sway; model.rightArm.yaw = -.30f; model.rightArm.roll = 0; } if (s.leftArmPose == BipedEntityModel.ArmPose.EMPTY) { model.leftArm.pitch = -.72f - sway; model.leftArm.yaw = .30f; model.leftArm.roll = 0; }
	}
}
