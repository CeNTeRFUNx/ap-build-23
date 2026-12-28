package dev.center.arachnophobia;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.mojang.serialization.Codec;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.enums.BedPart;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

/** Far from home there is your home: the same walls, the same chests. Where the bed should be, steps go down. Somebody sleeps at the end. Nothing of it stays when you have gone. */
public final class Elsewhere {
	private Elsewhere() { }
	private static final AttachmentType<Long> NEXT = AttachmentRegistry.create(Arachnophobia.id("elsewhere"), b -> b.persistent(Codec.LONG).copyOnDeath());
	private static final int R = 10, LOW = -1, HIGH = 9, LONG = 24, SET = Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS;
	private static final class Copy { final ServerWorld w; final java.util.UUID whose; final BlockPos at; final Map<BlockPos, BlockState> was = new LinkedHashMap<>(); Critter sleeper; BlockPos bed; boolean seen, below; int alone; Copy(ServerWorld w, java.util.UUID p, BlockPos at) { this.w = w; whose = p; this.at = at; } boolean near(net.minecraft.util.math.Position p, double r) { return Math.abs(p.getX() - at.getX()) < r && Math.abs(p.getZ() - at.getZ()) < r; } }
	private static final List<Copy> ALL = new ArrayList<>();

	static void register() {
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(s -> { if (s.getTicks() % 10 != 0) return; for (Copy c : List.copyOf(ALL)) watch(c); if (s.getTicks() % 40 == 0) for (ServerPlayerEntity p : List.copyOf(s.getPlayerManager().getPlayerList())) tick(p); });
		// shortcut: what stood there before is kept in memory only, a crash while somebody is inside leaves the copy standing; save it with the world if that ever happens
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STOPPING.register(s -> { for (Copy c : List.copyOf(ALL)) remove(c); });
		net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.DISCONNECT.register((h, s) -> { for (Copy c : ALL) if (h.player.getWorld() == c.w && c.was.containsKey(h.player.getBlockPos())) up(c, h.player); });
		net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.BEFORE.register((w, p, b, s, e) -> { for (Copy c : ALL) if (c.w == w && c.was.containsKey(b)) { p.sendMessage(Text.translatable("elsewhere.arachnophobia_nightmare.warm").formatted(Formatting.DARK_RED, Formatting.ITALIC), true); return false; } return true; });
	}
	private static void tick(ServerPlayerEntity p) {
		ServerWorld w = p.getServerWorld(); BlockPos bed = p.getSpawnPointDimension() == World.OVERWORLD ? p.getSpawnPointPosition() : null; if (bed == null || w.getRegistryKey() != World.OVERWORLD || p.isCreative() || p.isSpectator() || !p.isAlive() || w.getTimeOfDay() / 24000 < 6 || Omens.now != Omens.Omen.NONE || !w.getGameRules().getBoolean(Omens.EVENTS)) return;
		if (p.squaredDistanceTo(bed.toCenterPos()) < 160 * 160 || w.getTime() < p.getAttachedOrElse(NEXT, 0L) || p.getRandom().nextInt(220) != 0 || w.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, p.getBlockX(), p.getBlockZ()) - p.getBlockY() > 4) return;
		if (!build(p, bed)) p.setAttached(NEXT, w.getTime() + 1200);
	}
	private static boolean wild(BlockState s) { return s.isAir() || !s.getFluidState().isEmpty() || s.isReplaceable() || s.isIn(BlockTags.DIRT) || s.isIn(BlockTags.BASE_STONE_OVERWORLD) || s.isIn(BlockTags.SAND) || s.isIn(BlockTags.FLOWERS) || s.isIn(BlockTags.SAPLINGS) || s.isIn(BlockTags.SNOW) || s.isOf(Blocks.GRAVEL) || s.isOf(Blocks.CLAY) || s.isIn(BlockTags.LEAVES) && s.contains(LeavesBlock.PERSISTENT) && !s.get(LeavesBlock.PERSISTENT); }
	/** The same thing, only it is worth nothing. */
	private static BlockState false_(BlockState s) {
		BlockState dark = Snuffed.out(s); if (dark != null) return dark; String n = Registries.BLOCK.getId(s.getBlock()).getPath(); if (s.getBlock() instanceof BedBlock || s.isOf(Blocks.CHEST) || s.isOf(Blocks.TRAPPED_CHEST) || s.isOf(Blocks.BARREL)) return s.isOf(Blocks.TRAPPED_CHEST) ? Blocks.CHEST.getDefaultState().with(net.minecraft.block.ChestBlock.FACING, s.get(net.minecraft.block.ChestBlock.FACING)).with(net.minecraft.block.ChestBlock.CHEST_TYPE, s.get(net.minecraft.block.ChestBlock.CHEST_TYPE)) : s;
		boolean dear = s.hasBlockEntity() || n.endsWith("_ore") || n.startsWith("raw_") || n.contains("shulker") || n.contains("anvil") || n.equals("ancient_debris") || n.contains("tnt") || n.matches("(waxed_)?(iron|gold|diamond|emerald|netherite|copper|lapis|redstone|coal)_block"); return dear ? Blocks.COBWEB.getDefaultState() : s;
	}
	/** The place must be flat, dry, and nobody's. */
	private static BlockPos site(ServerWorld w, ServerPlayerEntity p) {
		var r = p.getRandom(); for (int i = 0; i < 60; i++) {
			double a = Math.toRadians(p.getYaw()) + (r.nextBoolean() ? 1 : -1) * (1.3 + r.nextDouble() * 1.8), d = 44 + r.nextInt(26); int x = (int) (p.getX() - Math.sin(a) * d), z = (int) (p.getZ() + Math.cos(a) * d), min = 999, max = -999; boolean ok = true;
			for (int u = -R; u <= R && ok; u += 4) for (int v = -R; v <= R && ok; v += 4) { int y = w.getTopY(Heightmap.Type.OCEAN_FLOOR, x + u, z + v); BlockPos q = new BlockPos(x + u, y - 1, z + v); while (w.getBlockState(q).isIn(BlockTags.LOGS)) { q = q.down(); y--; } min = Math.min(min, y); max = Math.max(max, y); ok = w.getFluidState(q.up()).isEmpty() && wild(w.getBlockState(q)) && max - min <= 4; }
			if (ok && min > w.getBottomY() + 24) return new BlockPos(x, (min + max) / 2, z);
		}
		return null;
	}
	/** False: his home is no house, or there is no place for it here. */
	public static boolean build(ServerPlayerEntity p, BlockPos bed) { return build(p, bed, null); }
	/** there: a place chosen by hand, null: look for one. */
	public static boolean build(ServerPlayerEntity p, BlockPos bed, BlockPos there) {
		ServerWorld w = p.getServerWorld(); BlockState b = w.getBlockState(bed); if (!(b.getBlock() instanceof BedBlock)) return false; if (b.get(BedBlock.PART) == BedPart.HEAD) { bed = bed.offset(b.get(BedBlock.FACING).getOpposite()); b = w.getBlockState(bed); if (!(b.getBlock() instanceof BedBlock)) return false; }
		boolean[][] house = new boolean[2 * R + 1][2 * R + 1]; int n = 0; for (int x = -R; x <= R; x++) for (int z = -R; z <= R; z++) for (int y = 0; y <= HIGH; y++) if (!wild(w.getBlockState(bed.add(x, y, z)))) { house[x + R][z + R] = true; n++; } if (n < 30) return false;
		BlockPos at = there != null ? there : site(w, p); if (at == null) return false; Copy c = new Copy(w, p.getUuid(), at); Direction d = b.get(BedBlock.FACING).getOpposite(); BlockState bedFoot = b, bedHead = b.with(BedBlock.PART, BedPart.HEAD);
		for (int x = -R; x <= R; x++) for (int z = -R; z <= R; z++) { if (!house[x + R][z + R]) continue; for (int y = LOW; y <= HIGH; y++) { BlockPos from = bed.add(x, y, z), to = at.add(x, y, z); BlockState s = w.getBlockState(from); if (s.getBlock() instanceof BedBlock) s = Blocks.AIR.getDefaultState(); if (y == LOW && wild(s)) continue; if (!s.getFluidState().isEmpty()) s = Blocks.AIR.getDefaultState(); set(c, to, false_(s)); if (s.getBlock() instanceof net.minecraft.block.ChestBlock || s.isOf(Blocks.BARREL)) fill(w, from, to); } for (int y = LOW - 1; y > LOW - 5 && w.getBlockState(at.add(x, y, z)).isReplaceable(); y--) set(c, at.add(x, y, z), Blocks.DIRT.getDefaultState()); }
		BlockState plank = w.getBlockState(bed.down()); if (wild(plank) || !plank.isFullCube(w, bed.down()) || plank.hasBlockEntity()) plank = Blocks.SPRUCE_PLANKS.getDefaultState(); plank = false_(plank); if (plank.isOf(Blocks.COBWEB)) plank = Blocks.SPRUCE_PLANKS.getDefaultState();
		// from where the bed should stand: six steps down, then a corridor that the house has no room for
		BlockPos q = at; Direction side = d.rotateYClockwise(); int deep = 6; for (int i = 0; i < deep + LONG; i++) { int down = Math.min(i + 1, deep); BlockPos f = at.offset(d, i).down(down); int high = i < deep ? 3 : 2; for (int s = -1; s <= 1; s++) for (int y = -1; y <= high; y++) { boolean open = s == 0 && y >= 0 && y < high; BlockPos t = f.offset(side, s).up(y); if (open) set(c, t, Blocks.CAVE_AIR.getDefaultState()); else if (t.getY() < at.getY() && !open(c, t)) set(c, t, plank); } q = f; if (i > deep && i % 7 == 0) set(c, f.up(1), Blocks.COBWEB.getDefaultState()); }
		BlockPos room = q.offset(d, 4); for (int u = -4; u <= 4; u++) for (int v = -4; v <= 4; v++) for (int y = -1; y <= 4; y++) { BlockPos t = room.offset(d, u).offset(side, v).up(y); boolean wall = Math.abs(u) == 4 || Math.abs(v) == 4 || y == -1 || y == 4; if (wall && u == -4 && v == 0 && (y == 0 || y == 1)) continue; set(c, t, wall ? plank : Blocks.CAVE_AIR.getDefaultState()); }
		BlockPos foot = room.offset(d, 1), head = foot.offset(d); set(c, foot, bedFoot.with(BedBlock.FACING, d).with(BedBlock.OCCUPIED, false)); set(c, head, bedHead.with(BedBlock.FACING, d).with(BedBlock.OCCUPIED, false)); c.bed = head; set(c, room.offset(d, 3).offset(side, 3), Blocks.SOUL_LANTERN.getDefaultState()); for (int e = -3; e <= 3; e += 2) if (e != 3) set(c, room.offset(side, e).offset(d, -3).up(3), Blocks.COBWEB.getDefaultState());
		Critter m = Falseface.make(w, p.getDisplayName()); if (m != null) { m.refreshPositionAndAngles(head.getX() + .5, head.getY() + .6, head.getZ() + .5, 0, 0); m.setPersistent(); w.spawnEntity(m); m.sleep(head); c.sleeper = m; }
		ALL.add(c); p.setAttached(NEXT, w.getTime() + 24000L * 8 + p.getRandom().nextInt(24000 * 6)); Dread.way(p, at, Text.translatable("elsewhere.arachnophobia_nightmare.house")); return true;
	}
	private static boolean open(Copy c, BlockPos t) { return c.was.containsKey(t) && c.w.getBlockState(t).isOf(Blocks.CAVE_AIR); }
	private static void set(Copy c, BlockPos p, BlockState s) { p = p.toImmutable(); BlockState old = c.w.getBlockState(p); if (old.hasBlockEntity() && !c.was.containsKey(p)) return; if (old == s) { c.was.putIfAbsent(p, old); return; } c.was.putIfAbsent(p, old); c.w.setBlockState(p, s, SET); }
	/** Your chests, and in them what your things would be if somebody had made them from hearsay. */
	private static void fill(ServerWorld w, BlockPos from, BlockPos to) {
		if (!(w.getBlockEntity(from) instanceof Inventory a) || !(w.getBlockEntity(to) instanceof Inventory b)) return; var what = new net.minecraft.item.Item[] {Items.ROTTEN_FLESH, Items.BONE, Items.STRING, Items.DEAD_BUSH, Items.FLINT};
		for (int i = 0; i < Math.min(a.size(), b.size()); i++) { ItemStack s = a.getStack(i); if (s.isEmpty()) continue; ItemStack o = new ItemStack(what[Math.floorMod(Registries.ITEM.getId(s.getItem()).hashCode(), what.length)]); o.set(DataComponentTypes.CUSTOM_NAME, Text.translatable("elsewhere.arachnophobia_nightmare.almost", s.getName()).styled(q -> q.withItalic(true))); b.setStack(i, o); }
	}
	private static void watch(Copy c) {
		ServerPlayerEntity p = c.w.getServer().getPlayerManager().getPlayer(c.whose); boolean any = false; for (ServerPlayerEntity q : c.w.getPlayers()) if (c.near(q.getPos(), 58)) any = true; c.alone = any ? 0 : c.alone + 1; if (c.alone > 12) { remove(c); return; } if (p == null || p.getWorld() != c.w) return;
		if (!c.seen) { if (p.age % 80 < 10 && !c.near(p.getPos(), 18)) Dread.way(p, c.at, Text.translatable("elsewhere.arachnophobia_nightmare.house")); if (c.near(p.getPos(), 14)) { c.seen = true; p.sendMessage(Text.translatable("elsewhere.arachnophobia_nightmare.home").formatted(Formatting.DARK_RED, Formatting.ITALIC), true); Net.send(p, new Net.Haunt(Net.Haunt.CREAK)); Fear.add(p, -.05f); } return; }
		if (!c.below && p.getY() < c.at.getY() - 4 && c.was.containsKey(p.getBlockPos())) { c.below = true; p.sendMessage(Text.translatable("elsewhere.arachnophobia_nightmare.long").formatted(Formatting.GRAY, Formatting.ITALIC), true); Net.send(p, new Net.Haunt(Net.Haunt.BREATH)); }
		Critter m = c.sleeper; if (m == null || m.isRemoved() || !m.isAlive() || !m.isAiDisabled()) return; if (p.distanceTo(m) < 4.2 || m.getHealth() < m.getMaxHealth()) { m.refreshPositionAndAngles(c.bed.getX() + .5, c.bed.getY() + .6, c.bed.getZ() + .5, 0, 0); Falseface.unfold(c.w, m, p); p.sendMessage(Text.translatable("elsewhere.arachnophobia_nightmare.you").formatted(Formatting.DARK_RED, Formatting.BOLD), true); }
	}
	private static void up(Copy c, ServerPlayerEntity p) { BlockPos t = c.at.up(HIGH + 2); p.refreshPositionAndAngles(t.getX() + .5, t.getY(), t.getZ() + .5, p.getYaw(), 0); p.fallDistance = 0; p.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.SLOW_FALLING, 200, 0, true, false)); }
	private static void remove(Copy c) {
		ALL.remove(c); for (ServerPlayerEntity p : c.w.getPlayers()) if (c.was.containsKey(p.getBlockPos())) up(c, p); if (c.sleeper != null && !c.sleeper.isRemoved()) c.sleeper.discard();
		List<BlockPos> l = new ArrayList<>(c.was.keySet()); for (BlockPos q : l) if (c.w.getBlockEntity(q) instanceof Inventory i) i.clear(); for (int i = l.size() - 1; i >= 0; i--) c.w.setBlockState(l.get(i), c.was.get(l.get(i)), SET);
		c.w.playSound(null, c.at, Arachnophobia.sound("void_blink"), SoundCategory.AMBIENT, 1, .6f);
	}
	/** For the tests: how many stand, how much was changed, where the sleeper lies. */
	public static Object[] last() { if (ALL.isEmpty()) return null; Copy c = ALL.getLast(); return new Object[] {c.at, c.was.size(), c.bed, c.sleeper}; }
	public static void clear() { for (Copy c : List.copyOf(ALL)) remove(c); }
}
