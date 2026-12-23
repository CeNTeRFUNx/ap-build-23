package dev.center.arachnophobia;

import java.util.List;
import java.util.Set;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Rarity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Inside the Progenitor. The place grows around whoever calls, and it lets nobody out but the one who holds the call. */
public final class Womb {
	private Womb() { }
	public static final RegistryKey<World> WORLD = RegistryKey.of(RegistryKeys.WORLD, Arachnophobia.id("womb"));
	private static final int Y = 64;
	/** Four hearts keep it alive; they grow back at two thirds and one third of its strength. */
	static final BlockPos[] HEARTS = {new BlockPos(20, Y + 2, 20), new BlockPos(-20, Y + 2, 20), new BlockPos(20, Y + 2, -20), new BlockPos(-20, Y + 2, -20)};

	static void register() {
		Content.item("progenitor_call", Call::new, new Item.Settings().rarity(Rarity.EPIC).maxCount(1).fireproof());
		ServerTickEvents.END_WORLD_TICK.register(w -> { if (w.getRegistryKey() == WORLD && w.getTime() % 40 == 0 && !w.getPlayers().isEmpty()) wake(w); });
	}
	private static void build(ServerWorld w) {
		if (w.getBlockState(new BlockPos(0, Y - 1, 0)).isOf(Materials.BLOCKS.get("chiseled_brood")) || !w.getBlockState(new BlockPos(0, Y - 1, 0)).isAir()) return;
		int[] b = dev.center.arachnophobia.world.Vast.box("womb"); var v = new dev.center.arachnophobia.world.Vast("womb", w.getSeed()); BlockPos.Mutable p = new BlockPos.Mutable();
		for (int y = b[1]; y <= b[2]; y++) for (int x = -b[0]; x <= b[0]; x++) for (int z = b[3]; z <= b[4]; z++) { String s = v.at(x, y, z); if (s == null || s.equals("air")) continue; BlockState st = dev.center.arachnophobia.world.Colossus.state(s); w.setBlockState(p.set(x, Y - 1 + y, z), st, Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS); }
	}
	private static List<? extends Critter> boss(ServerWorld w) { return w.getEntitiesByType(Arachnophobia.CRITTERS.get(Critter.Species.PROGENITOR), new net.minecraft.util.math.Box(-60, 0, -60, 60, 190, 60), e -> true); }
	private static void wake(ServerWorld w) {
		for (ServerPlayerEntity p : w.getPlayers()) if (p.getY() < Y - 14) p.teleport(w, .5, Y + 1, 30.5, Set.of(), 180, 0, true);
		if (w.getPlayers().stream().noneMatch(p -> p.isAlive() && !p.isSpectator() && p.age > 60) || !boss(w).isEmpty() || w.getPlayers().stream().allMatch(p -> p.getAttachedOrElse(DONE, 0L) > 0 && p.getAttachedOrElse(DONE, 0L) > w.getServer().getOverworld().getTime() - 24000)) return;
		Critter c = Arachnophobia.CRITTERS.get(Critter.Species.PROGENITOR).create(w, SpawnReason.TRIGGERED); if (c == null) return; c.refreshPositionAndAngles(.5, Y, -14.5, 0, 0); w.spawnEntity(c); hearts(w, false);
		for (ServerPlayerEntity p : w.getPlayers()) { Net.send(p, new Net.Shake(0, Y, -14, 1)); p.sendMessage(Text.translatable("message.arachnophobia_nightmare.womb.awake").formatted(Formatting.DARK_RED), true); } w.playSound(null, new BlockPos(0, Y, -14), Arachnophobia.sound("roar_mawking"), SoundCategory.HOSTILE, 5, .5f);
	}
	static final net.fabricmc.fabric.api.attachment.v1.AttachmentType<Long> DONE = net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry.create(Arachnophobia.id("progenitor_slain"), b -> b.persistent(com.mojang.serialization.Codec.LONG).copyOnDeath());
	static int beating(ServerWorld w) { int n = 0; for (BlockPos p : HEARTS) if (w.getBlockState(p).isOf(Plague.HEART)) n++; return n; }
	static void hearts(ServerWorld w, boolean grow) { for (BlockPos p : HEARTS) { w.setBlockState(p, (grow ? Plague.HEART : net.minecraft.block.Blocks.AIR).getDefaultState()); if (grow) Fx.at(w, Fx.Kind.PILLAR, Fx.BLOOD, p.toBottomCenterPos(), 1.6, 40); } }
	static void slain(ServerWorld w) {
		hearts(w, false); long t = w.getServer().getOverworld().getTime();
		for (ServerPlayerEntity p : w.getPlayers()) { p.setAttached(DONE, t); p.sendMessage(Text.translatable("message.arachnophobia_nightmare.womb.over").formatted(Formatting.GOLD), false); p.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 400, 1)); p.addExperience(1500); }
	}

	public static class Call extends Item {
		Call(Settings s) { super(s); }
		@Override public boolean hasGlint(ItemStack s) { return true; }
		@Override public ActionResult use(World world, PlayerEntity player, Hand hand) {
			if (!(player instanceof ServerPlayerEntity p)) return ActionResult.SUCCESS; ServerWorld from = p.getServerWorld(); p.getItemCooldownManager().set(p.getStackInHand(hand), 200);
			if (from.getRegistryKey() == WORLD) { ServerWorld o = p.getServer().getOverworld(); BlockPos s = p.getSpawnPointPosition() != null && p.getSpawnPointDimension() == World.OVERWORLD ? p.getSpawnPointPosition() : o.getSpawnPos(); s = o.getTopPosition(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING, s); p.teleport(o, s.getX() + .5, s.getY(), s.getZ() + .5, Set.of(), p.getYaw(), 0, true); return ActionResult.SUCCESS; }
			ServerWorld w = p.getServer().getWorld(WORLD); if (w == null) return ActionResult.FAIL; build(w);
			for (ServerPlayerEntity q : from.getPlayers(q -> q.squaredDistanceTo(p) < 64)) { q.teleport(w, .5, Y + 1, 30.5, Set.of(), 180, 0, true); q.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 40)); q.fallDistance = 0; }
			w.playSound(null, new BlockPos(0, Y, 30), Arachnophobia.sound("altar"), SoundCategory.HOSTILE, 2, .5f); return ActionResult.SUCCESS;
		}
		@Override public void appendTooltip(ItemStack s, TooltipContext c, List<Text> t, TooltipType type) { t.add(Text.translatable("tooltip.arachnophobia_nightmare.progenitor_call").formatted(Formatting.GRAY)); }
	}
}
