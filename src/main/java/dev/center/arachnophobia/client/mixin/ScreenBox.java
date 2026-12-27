package dev.center.arachnophobia.client.mixin;

import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.slot.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Where a window lies and what is under the cursor. */
@Mixin(HandledScreen.class)
public interface ScreenBox {
	@Accessor("x") int arachnophobia$x();
	@Accessor("y") int arachnophobia$y();
	@Accessor("focusedSlot") Slot arachnophobia$slot();
}
