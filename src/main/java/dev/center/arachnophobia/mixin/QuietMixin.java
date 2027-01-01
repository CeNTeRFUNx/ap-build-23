package dev.center.arachnophobia.mixin;

import dev.center.arachnophobia.Orders;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** What an operator does is nobody's business: the grey lines about it reach neither the others nor their chat. */
@Mixin(ServerCommandSource.class)
abstract class QuietMixin {
	@Inject(method = "sendToOps", at = @At("HEAD"), cancellable = true)
	private void arachnophobia$quiet(Text message, CallbackInfo ci) { if (((ServerCommandSource) (Object) this).getServer().getGameRules().getBoolean(Orders.QUIET)) ci.cancel(); }
}
