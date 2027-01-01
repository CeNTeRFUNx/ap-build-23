package dev.center.arachnophobia.client.mixin;

import dev.center.arachnophobia.client.Cinema;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
abstract class CameraMixin {
	@Shadow private boolean thirdPerson;
	@Shadow protected abstract void setPos(Vec3d pos);
	@Shadow protected abstract void setRotation(float yaw, float pitch);
	@Shadow public abstract Vec3d getPos();
	@Shadow public abstract float getYaw();
	@Shadow public abstract float getPitch();

	@Shadow private Entity focusedEntity;
	/** From behind, the whole ship fits into the picture. */
	@org.spongepowered.asm.mixin.injection.ModifyVariable(method = "clipToSpace", at = @At("HEAD"), argsOnly = true)
	private float arachnophobia$aboard(float far) { return focusedEntity != null && focusedEntity.getVehicle() instanceof dev.center.arachnophobia.Vessel v ? far * (v.ship ? 3.6f : 1.6f) : far; }

	@Inject(method = "update", at = @At("TAIL"))
	private void arachnophobia$cinema(BlockView area, Entity focused, boolean third, boolean inverse, float delta, CallbackInfo ci) {
		if (Cinema.frame()) { thirdPerson = true; setPos(Cinema.pos); setRotation(Cinema.yaw, Cinema.pitch); }
		else if (!third) { float low = dev.center.arachnophobia.client.Footwork.dip(focused); if (low > 0) { setPos(getPos().add(0, -.55 * low, 0)); setRotation(getYaw(), getPitch() + 9 * low); } }
		float x = Cinema.jitter(0), y = Cinema.jitter(1);
		if (x != 0 || y != 0) setRotation(getYaw() + x, getPitch() + y);
	}
}
