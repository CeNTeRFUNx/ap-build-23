package dev.center.arachnophobia;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Block;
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
import net.minecraft.util.math.Box;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

/** Where every thread ends. The chained king keeps one of them; whoever pulls it stands in the Weaver's hall. */
public final class Loom {
	private Loom() { }
	public static final RegistryKey<World> WORLD = RegistryKey.of(RegistryKeys.WORLD, Arachnophobia.id("loom"));
	private static final int Y = 64;
	private static final AttachmentType<Long> DONE = AttachmentRegistry.create(Arachnophobia.id("weaver_slain"), b -> b.persistent(com.mojang.serialization.Codec.LONG).copyOnDeath());

	static void register() {
		Content.item("weaver_thread", Thread::new, new Item.Settings().rarity(Rarity.EPIC).maxCount(1).fireproof());
		ServerTickEvents.END_WORLD_TICK.register(w -> { if (w.getRegistryKey() == WORLD && w.getTime() % 20 == 0 && !w.getPlayers().isEmpty()) wake(w); });
	}
	private static void build(ServerWorld w) {
		if (!w.getBlockState(new BlockPos(0, Y - 1, 0)).isAir()) return;
		int[] b = dev.center.arachnophobia.world.Vast.box("loom"); var v = new dev.center.arachnophobia.world.Vast("loom", 0); BlockPos.Mutable p = new BlockPos.Mutable();
		for (int y = b[1]; y <= b[2]; y++) for (int x = -b[0]; x <= b[0]; x++) for (int z = b[3]; z <= b[4]; z++) { String s = v.at(x, y, z); if (s != null && !s.equals("air")) w.setBlockState(p.set(x, Y - 1 + y, z), dev.center.arachnophobia.world.Colossus.state(s), Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS); }
	}
	private static void enter(ServerPlayerEntity p, ServerWorld w) { p.teleport(w, .5, Y, 46.5, Set.of(), 180, 0, true); p.fallDistance = 0; }
	private static void wake(ServerWorld w) {
		for (ServerPlayerEntity p : w.getPlayers()) if (p.getY() < Y - 30) { enter(p, w); p.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 1)); }
		long now = w.getServer().getOverworld().getTime(); // she is woven anew after a day
		if (w.getPlayers().stream().noneMatch(p -> p.isAlive() && !p.isSpectator() && p.age > 60 && p.getZ() < 30 && now - p.getAttachedOrElse(DONE, -24000L) >= 24000)) return;
		if (!w.getEntitiesByType(Arachnophobia.CRITTERS.get(Critter.Species.FATEWEAVER), new Box(-70, 0, -70, 70, 190, 70), e -> true).isEmpty()) return;
		Critter c = Arachnophobia.CRITTERS.get(Critter.Species.FATEWEAVER).create(w, SpawnReason.TRIGGERED); if (c == null) return;
		for (BlockPos q : BlockPos.iterate(-18, Y, -18, 18, Y + 3, 18)) if (w.getBlockState(q).isOf(spool())) w.removeBlock(q, false);
		c.refreshPositionAndAngles(.5, Y, -14.5, 0, 0); c.addCommandTag(Brute.LORD); w.spawnEntity(c); w.playSound(null, new BlockPos(0, Y, -14), Arachnophobia.sound("roar_fateweaver"), SoundCategory.HOSTILE, 5, .8f);
		for (ServerPlayerEntity p : w.getPlayers()) { Net.send(p, new Net.Shake(0, Y, -14, 1)); p.sendMessage(Text.translatable("message.arachnophobia_nightmare.loom.awake").formatted(Formatting.DARK_RED), true); }
	}
	static Block spool() { return Props.ALL.get("fate_spindle"); }
	/** Four spindles round her, wherever she is; her life is wound on them. */
	static List<BlockPos> wind(ServerWorld w, Brute she) {
		List<BlockPos> l = new ArrayList<>();
		for (int i = 0; i < 4; i++) for (int r = 11; r > 3; r -= 2) { double a = i * Math.PI / 2 + Math.PI / 4; BlockPos b = Brute.ground(w, BlockPos.ofFloored(she.getX() + Math.cos(a) * r, she.getY() + 2, she.getZ() + Math.sin(a) * r)); if (b == null) continue; w.setBlockState(b, spool().getDefaultState()); l.add(b); Fx.at(w, Fx.Kind.PILLAR, Fx.BLOOD, b.toBottomCenterPos(), 1, 40); break; }
		return l;
	}
	static int whole(ServerWorld w, List<BlockPos> l) { l.removeIf(b -> w.isChunkLoaded(b.getX() >> 4, b.getZ() >> 4) && !w.getBlockState(b).isOf(spool())); return l.size(); }
	static void unwind(ServerWorld w, List<BlockPos> l) { for (BlockPos b : l) if (w.getBlockState(b).isOf(spool())) w.removeBlock(b, false); l.clear(); }
	static void slain(ServerWorld w) {
		long t = w.getServer().getOverworld().getTime();
		for (ServerPlayerEntity p : w.getPlayers()) { p.setAttached(DONE, t); p.sendMessage(Text.translatable("message.arachnophobia_nightmare.loom.over").formatted(Formatting.GOLD), false); p.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 400, 1)); p.addExperience(2000); }
	}

	static class Thread extends Item {
		Thread(Settings s) { super(s); }
		@Override public boolean hasGlint(ItemStack s) { return true; }
		@Override public ActionResult use(World world, PlayerEntity player, Hand hand) {
			if (!(player instanceof ServerPlayerEntity p)) return ActionResult.SUCCESS; ServerWorld from = p.getServerWorld(); p.getItemCooldownManager().set(p.getStackInHand(hand), 200);
			if (from.getRegistryKey() == WORLD) { ServerWorld o = p.getServer().getOverworld(); BlockPos s = p.getSpawnPointPosition() != null && p.getSpawnPointDimension() == World.OVERWORLD ? p.getSpawnPointPosition() : o.getSpawnPos(); s = o.getTopPosition(Heightmap.Type.MOTION_BLOCKING, s); p.teleport(o, s.getX() + .5, s.getY(), s.getZ() + .5, Set.of(), p.getYaw(), 0, true); return ActionResult.SUCCESS; }
			ServerWorld w = p.getServer().getWorld(WORLD); if (w == null) return ActionResult.FAIL; build(w);
			for (ServerPlayerEntity q : from.getPlayers(q -> q.squaredDistanceTo(p) < 64)) { enter(q, w); q.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 40)); }
			w.playSound(null, new BlockPos(0, Y, 44), Arachnophobia.sound("altar"), SoundCategory.HOSTILE, 2, .6f); return ActionResult.SUCCESS;
		}
		@Override public void appendTooltip(ItemStack s, TooltipContext c, List<Text> t, TooltipType type) { t.add(Text.translatable("tooltip.arachnophobia_nightmare.weaver_thread").formatted(Formatting.GRAY)); }
	}
}
