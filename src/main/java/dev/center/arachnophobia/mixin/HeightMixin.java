package dev.center.arachnophobia.mixin;

import java.util.OptionalLong;

import net.minecraft.block.Block;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;
import net.minecraft.world.dimension.DimensionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** The property is for the test that opens a world made before 3.0. 3.0: the overworld is -256 to 512, the Nether -128 to 256. Only the game's own numbers are changed: a world somebody else made higher stays as he made it. */
@Mixin(DimensionType.class)
abstract class HeightMixin {
	@Unique private static boolean land(Identifier e, boolean roof, int min, int high) { return !Boolean.getBoolean("centraria.oldworld") && !roof && e.getPath().equals("overworld") && (min == -64 && high == 384 || min == -256 && high == 384 || min == -64 && high == 768 || min == -256 && high == 768); }
	@Unique private static boolean hell(Identifier e, int min, int high) { return !Boolean.getBoolean("centraria.oldworld") && e.getPath().equals("the_nether") && (min == 0 || min == -128) && (high == 256 || high == 384); }

	@ModifyVariable(method = "<init>", at = @At("HEAD"), argsOnly = true, ordinal = 0)
	private static int arachnophobia$bottom(int v, OptionalLong time, boolean sky, boolean roof, boolean warm, boolean natural, double scale, boolean bed, boolean anchor, int min, int high, int logic, TagKey<Block> burn, Identifier look, float light, DimensionType.MonsterSettings mobs) { return land(look, roof, min, high) ? -256 : hell(look, min, high) ? -128 : v; }
	@ModifyVariable(method = "<init>", at = @At("HEAD"), argsOnly = true, ordinal = 1)
	private static int arachnophobia$height(int v, OptionalLong time, boolean sky, boolean roof, boolean warm, boolean natural, double scale, boolean bed, boolean anchor, int min, int high, int logic, TagKey<Block> burn, Identifier look, float light, DimensionType.MonsterSettings mobs) { return land(look, roof, min, high) ? 768 : hell(look, min, high) ? 384 : v; }
	@ModifyVariable(method = "<init>", at = @At("HEAD"), argsOnly = true, ordinal = 2)
	private static int arachnophobia$logic(int v, OptionalLong time, boolean sky, boolean roof, boolean warm, boolean natural, double scale, boolean bed, boolean anchor, int min, int high, int logic, TagKey<Block> burn, Identifier look, float light, DimensionType.MonsterSettings mobs) { return land(look, roof, min, high) ? 768 : hell(look, min, high) ? 256 : v; }
}
