package dev.center.arachnophobia.client.mixin;

import java.util.Map;
import java.util.WeakHashMap;

import dev.center.arachnophobia.Arachnophobia;
import net.minecraft.client.render.entity.VillagerEntityRenderer;
import net.minecraft.client.render.entity.state.VillagerEntityRenderState;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The villagers have faces of their own: skin, hair, beard, eyes and height, the same one for life. */
@Mixin(VillagerEntityRenderer.class)
abstract class NeighbourMixin {
	@Unique private static final Identifier[] FACES = new Identifier[14];
	static { for (int i = 0; i < FACES.length; i++) FACES[i] = Arachnophobia.id("textures/entity/neighbour/" + i + ".png"); }
	@Unique private static final Map<VillagerEntityRenderState, Integer> WHO = new WeakHashMap<>();
	@Inject(method = "updateRenderState(Lnet/minecraft/entity/passive/VillagerEntity;Lnet/minecraft/client/render/entity/state/VillagerEntityRenderState;F)V", at = @At("TAIL"))
	private void arachnophobia$who(VillagerEntity e, VillagerEntityRenderState s, float delta, CallbackInfo ci) { int h = e.getUuid().hashCode(); WHO.put(s, Math.floorMod(h >> 4, FACES.length)); if (!e.isBaby()) s.baseScale *= .92f + Math.floorMod(h >> 9, 17) * .01f; }
	@Inject(method = "getTexture(Lnet/minecraft/client/render/entity/state/VillagerEntityRenderState;)Lnet/minecraft/util/Identifier;", at = @At("HEAD"), cancellable = true)
	private void arachnophobia$face(VillagerEntityRenderState s, CallbackInfoReturnable<Identifier> cir) { Integer i = WHO.get(s); if (i != null) cir.setReturnValue(FACES[i]); }
}
