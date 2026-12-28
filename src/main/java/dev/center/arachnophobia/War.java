package dev.center.arachnophobia;

import java.util.HashMap;
import java.util.Map;

import com.mojang.serialization.Codec;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.WallBannerBlock;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.IllagerEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.s2c.play.TitleS2CPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.Structure;

/** When its captain falls an outpost changes hands: the garrison pays tribute once a day, and some nights the Banner wants the place back. */
public final class War {
	private War() { }
	static final TagKey<Structure> FORTS = TagKey.of(RegistryKeys.STRUCTURE, Arachnophobia.id("outposts"));
	/** The middle of every outpost that is ours, and when it pays next. */
	private static final AttachmentType<Map<String, Long>> OURS = AttachmentRegistry.<Map<String, Long>>builder().persistent(Codec.unboundedMap(Codec.STRING, Codec.LONG)).buildAndRegister(Arachnophobia.id("outposts"));
	private static final String GARRISON = "a_garrison";

	static void register() {
		ServerLivingEntityEvents.AFTER_DEATH.register((e, by) -> { if (e instanceof Critter c && captain(c.species) && !c.getCommandTags().contains("siege") && e.getWorld() instanceof ServerWorld w && by.getAttacker() instanceof ServerPlayerEntity p) { BlockPos m = fort(w, e.getBlockPos()); if (m != null) take(w, m, e.getBlockPos(), p); } });
		ServerTickEvents.END_WORLD_TICK.register(w -> {
			if (w.getRegistryKey() != World.OVERWORLD || w.getTimeOfDay() % 24000 != 14400 || Siege.on() || !w.getGameRules().getBoolean(Omens.EVENTS)) return;
			for (ServerPlayerEntity p : w.getPlayers()) for (String k : ours(w).keySet()) { BlockPos m = BlockPos.fromLong(Long.parseLong(k)); if (m.isWithinDistance(new BlockPos(p.getBlockX(), m.getY(), p.getBlockZ()), 80) && w.random.nextInt(100) < 25 && Siege.begin(w, m, true)) return; }
		});
	}
	static boolean captain(Critter.Species s) { return s == Critter.Species.AXE_CAPTAIN || s == Critter.Species.CROW_CAPTAIN || s == Critter.Species.NOOSE_CAPTAIN; }
	private static Map<String, Long> ours(ServerWorld w) { return w.getAttachedOrElse(OURS, Map.of()); }
	public static int count(ServerWorld w) { return ours(w).size(); }
	private static String near(ServerWorld w, BlockPos p) { for (String k : ours(w).keySet()) { BlockPos c = BlockPos.fromLong(Long.parseLong(k)); if (Math.hypot(c.getX() - p.getX(), c.getZ() - p.getZ()) <= 60) return k; } return null; }
	private static BlockPos fort(ServerWorld w, BlockPos p) { var s = w.getStructureAccessor().getStructureContaining(p, FORTS); return s.hasChildren() ? s.getBoundingBox().getCenter() : null; }

	/** at: where the captain fell; his people run, ours move in there. */
	public static void take(ServerWorld w, BlockPos middle, BlockPos at, ServerPlayerEntity p) {
		String k = Long.toString(middle.asLong()); if (ours(w).containsKey(k)) return; Map<String, Long> m = new HashMap<>(ours(w)); m.put(k, w.getTime() + 24000); w.setAttached(OURS, m);
		for (MobEntity e : w.getEntitiesByClass(MobEntity.class, new Box(middle).expand(44), e -> e.isAlive() && !e.getCommandTags().contains("siege") && (e instanceof IllagerEntity || e instanceof Critter c && c.species.banner() && c.species != Critter.Species.CHAINED_KING))) { w.spawnParticles(ParticleTypes.CLOUD, e.getX(), e.getY() + 1, e.getZ(), 10, .3, .7, .3, .02); e.discard(); }
		flags(w, middle, Blocks.BLACK_WALL_BANNER, Blocks.YELLOW_WALL_BANNER);
		Critter.Species[] all = {Critter.Species.IRON_COLOSSUS, Critter.Species.SILKGUARD, Critter.Species.SILKGUARD, Critter.Species.SILKGUARD, Critter.Species.NOMAD, Critter.Species.CHITINSMITH, Critter.Species.TRAPPER}; for (Critter.Species s : all) if (Banner.enlist(w, s, at, 9, GARRISON) == null) Banner.enlist(w, s, middle, 24, GARRISON);
		Folk.fame(p, 15); p.networkHandler.sendPacket(new TitleS2CPacket(Text.translatable("war.arachnophobia_nightmare.taken").formatted(Formatting.GOLD))); p.sendMessage(Text.translatable("war.arachnophobia_nightmare.taken.hint").formatted(Formatting.GRAY), false); w.playSound(null, at, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.PLAYERS, 2, .8f);
	}
	private static void flags(ServerWorld w, BlockPos m, Block from, Block to) { boolean ours = to == Blocks.YELLOW_WALL_BANNER; for (BlockPos b : BlockPos.iterate(m.add(-34, -26, -34), m.add(34, 34, 34))) { BlockState s = w.getBlockState(b); if (s.isOf(from)) w.setBlockState(b, to.getDefaultState().with(WallBannerBlock.FACING, s.get(WallBannerBlock.FACING)), Block.NOTIFY_LISTENERS); else if (s.isOf(ours ? Blocks.BLACK_WOOL : Blocks.YELLOW_WOOL)) w.setBlockState(b, (ours ? Blocks.YELLOW_WOOL : Blocks.BLACK_WOOL).getDefaultState(), Block.NOTIFY_LISTENERS); } }
	/** Nobody is left to hold it. */
	public static void lost(ServerWorld w, BlockPos near) {
		String k = near(w, near); if (k == null) return; BlockPos c = BlockPos.fromLong(Long.parseLong(k));
		Map<String, Long> m = new HashMap<>(ours(w)); m.remove(k); w.setAttached(OURS, m); flags(w, c, Blocks.YELLOW_WALL_BANNER, Blocks.BLACK_WALL_BANNER);
		for (Critter.Species s : new Critter.Species[] {Critter.Species.AXE_CAPTAIN, Critter.Species.SHIELDBEARER, Critter.Species.SHIELDBEARER, Critter.Species.BOLTSMAN, Critter.Species.BOLTSMAN, Critter.Species.FIREBRAND}) Banner.enlist(w, s, near, 14, null);
		for (ServerPlayerEntity p : w.getPlayers(q -> q.squaredDistanceTo(near.toCenterPos()) < 14400)) p.sendMessage(Text.translatable("war.arachnophobia_nightmare.lost").formatted(Formatting.DARK_RED, Formatting.BOLD), false);
	}
	/** Crouching before a guard of the garrison: what was taken from the road since yesterday. */
	public static boolean tribute(Folk f, PlayerEntity p) {
		if (!f.getCommandTags().contains(GARRISON) || f.species != Critter.Species.SILKGUARD || !(f.getWorld() instanceof ServerWorld w)) return false; String k = near(w, f.getBlockPos()); if (k == null) return false;
		long left = ours(w).get(k) - w.getTime(); if (left > 0) { p.sendMessage(Text.translatable("war.arachnophobia_nightmare.wait", left / 1200 + 1).formatted(Formatting.GRAY), true); return true; }
		Map<String, Long> n = new HashMap<>(ours(w)); n.put(k, w.getTime() + 24000); w.setAttached(OURS, n); for (ItemStack s : new ItemStack[] {new ItemStack(Items.EMERALD, 8), new ItemStack(Items.IRON_INGOT, 6), new ItemStack(Items.ARROW, 24), new ItemStack(Items.BREAD, 6), new ItemStack(Banner.STEEL, 1)}) p.giveOrDropStack(s); p.sendMessage(Text.translatable("war.arachnophobia_nightmare.tribute").formatted(Formatting.GOLD), true); return true;
	}
}
