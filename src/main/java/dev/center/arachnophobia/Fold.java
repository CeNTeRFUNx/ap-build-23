package dev.center.arachnophobia;

import java.util.List;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.structure.StructurePlacementData;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Clearable;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Rarity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;

/** A house in a scroll: two corners, a third click folds it, a fourth sets it up facing you. The building itself lies in the world's own folder of structures, the scroll only remembers its name. */
public final class Fold {
	private Fold() { }
	static final int MOST = 16;
	static void register() { Content.item("house_scroll", Scroll::new, new Item.Settings().maxCount(1).rarity(Rarity.EPIC)); }

	private static NbtCompound data(ItemStack s) { return s.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT).copyNbt(); }
	private static void data(ItemStack s, NbtCompound n) { if (n.isEmpty()) s.remove(DataComponentTypes.CUSTOM_DATA); else s.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(n)); }
	private static void say(ServerPlayerEntity p, String k, Formatting f, Object... a) { p.sendMessage(Text.translatable("fold." + Arachnophobia.ID + "." + k, a).formatted(f), true); }

	private static final class Scroll extends Item {
		Scroll(Settings s) { super(s); }
		@Override public boolean hasGlint(ItemStack s) { return data(s).contains("Id"); }
		@Override public void appendTooltip(ItemStack s, TooltipContext c, List<Text> t, TooltipType type) {
			NbtCompound n = data(s); t.add(Text.translatable("item." + Arachnophobia.ID + ".house_scroll.tip").formatted(Formatting.GRAY)); int[] z = n.getIntArray("Size"); if (n.contains("Id") && z.length == 3) t.add(Text.translatable("fold." + Arachnophobia.ID + ".holds", z[0], z[1], z[2], n.getInt("Blocks")).formatted(Formatting.GOLD));
		}
		/** Into the air, crouching: the corners are forgotten. */
		@Override public ActionResult use(World w, net.minecraft.entity.player.PlayerEntity p, Hand hand) { ItemStack s = p.getStackInHand(hand); if (!p.isSneaking() || data(s).contains("Id")) return ActionResult.PASS; if (p instanceof ServerPlayerEntity q) { data(s, new NbtCompound()); say(q, "clear", Formatting.GRAY); } return ActionResult.SUCCESS; }
		@Override public ActionResult useOnBlock(ItemUsageContext c) {
			if (!(c.getWorld() instanceof ServerWorld w) || !(c.getPlayer() instanceof ServerPlayerEntity p)) return ActionResult.SUCCESS; ItemStack s = c.getStack(); NbtCompound n = data(s); BlockPos at = c.getBlockPos();
			if (n.contains("Id")) { unfold(w, p, s, n, at.offset(c.getSide())); return ActionResult.SUCCESS; }
			String here = w.getRegistryKey().getValue().toString(); int[] a = n.getIntArray("A"), b = n.getIntArray("B"); if (a.length == 3 && !here.equals(n.getString("World"))) { a = new int[0]; b = a; }
			if (a.length < 3) { n = new NbtCompound(); n.putIntArray("A", new int[] {at.getX(), at.getY(), at.getZ()}); n.putString("World", here); data(s, n); say(p, "first", Formatting.YELLOW); Fx.at(w, Fx.Kind.BURST, Fx.GOLD, at.toCenterPos(), 1, 10); return ActionResult.SUCCESS; }
			if (b.length < 3) {
				int x = Math.abs(a[0] - at.getX()) + 1, y = Math.abs(a[1] - at.getY()) + 1, z = Math.abs(a[2] - at.getZ()) + 1; if (Math.max(x, Math.max(y, z)) > MOST) { say(p, "big", Formatting.RED, x, y, z, MOST); return ActionResult.SUCCESS; }
				n.putIntArray("B", new int[] {at.getX(), at.getY(), at.getZ()}); data(s, n); say(p, "second", Formatting.YELLOW, x, y, z); edge(w, lo(a, new int[] {at.getX(), at.getY(), at.getZ()}), new Vec3i(x, y, z)); return ActionResult.SUCCESS;
			}
			fold(w, p, s, lo(a, b), new Vec3i(Math.abs(a[0] - b[0]) + 1, Math.abs(a[1] - b[1]) + 1, Math.abs(a[2] - b[2]) + 1)); return ActionResult.SUCCESS;
		}
	}
	private static BlockPos lo(int[] a, int[] b) { return new BlockPos(Math.min(a[0], b[0]), Math.min(a[1], b[1]), Math.min(a[2], b[2])); }
	/** The twelve edges of the box, for the eye. */
	private static void edge(ServerWorld w, BlockPos p, Vec3i z) {
		Vec3d o = Vec3d.of(p); double x = z.getX(), y = z.getY(), q = z.getZ();
		for (int i = 0; i < 4; i++) { double a = i & 1, b = i >> 1; Fx.at(w, Fx.Kind.BEAM, Fx.GOLD, o.add(0, a * y, b * q), o.add(x, a * y, b * q), .12, 50); Fx.at(w, Fx.Kind.BEAM, Fx.GOLD, o.add(a * x, 0, b * q), o.add(a * x, y, b * q), .12, 50); Fx.at(w, Fx.Kind.BEAM, Fx.GOLD, o.add(a * x, b * y, 0), o.add(a * x, b * y, q), .12, 50); }
	}

	static boolean fold(ServerWorld w, ServerPlayerEntity p, ItemStack s, BlockPos lo, Vec3i size) {
		int blocks = 0; BlockPos hi = lo.add(size).add(-1, -1, -1);
		for (BlockPos q : BlockPos.iterate(lo, hi)) {
			if (!w.isChunkLoaded(q)) { say(p, "far", Formatting.RED); return false; } BlockState b = w.getBlockState(q); if (b.isAir()) continue; blocks++;
			if (b.getHardness(w, q) < 0 || !p.canModifyAt(w, q) || w.getBlockEntity(q) instanceof Satchel.LyingEntity e && e.taken()) { say(p, "stuck", Formatting.RED, b.getBlock().getName()); return false; }
		}
		if (blocks == 0) { say(p, "empty", Formatting.RED); data(s, new NbtCompound()); return false; }
		var all = w.getStructureTemplateManager(); net.minecraft.util.Identifier id = Arachnophobia.id("folded/" + java.util.UUID.randomUUID()); StructureTemplate t = all.getTemplateOrBlank(id);
		t.saveFromWorld(w, lo, size, false, Blocks.STRUCTURE_VOID); t.setAuthor(p.getNameForScoreboard()); if (!all.saveTemplate(id)) { say(p, "fail", Formatting.RED); return false; } // nothing is taken from the world before it is on the disk
		for (BlockPos q : BlockPos.iterate(lo, hi)) Clearable.clear(w.getBlockEntity(q));
		for (int y = hi.getY(); y >= lo.getY(); y--) for (BlockPos q : BlockPos.iterate(new BlockPos(lo.getX(), y, lo.getZ()), new BlockPos(hi.getX(), y, hi.getZ()))) if (!w.getBlockState(q).isAir()) w.setBlockState(q, Blocks.AIR.getDefaultState(), net.minecraft.block.Block.NOTIFY_LISTENERS | net.minecraft.block.Block.FORCE_STATE);
		NbtCompound n = new NbtCompound(); n.putString("Id", id.toString()); n.putIntArray("Size", new int[] {size.getX(), size.getY(), size.getZ()}); n.putInt("Blocks", blocks); n.putInt("Face", p.getHorizontalFacing().getHorizontalQuarterTurns()); data(s, n);
		Vec3d c = Vec3d.of(lo).add(size.getX() * .5, size.getY() * .5, size.getZ() * .5); Fx.at(w, Fx.Kind.VORTEX, Fx.GOLD, c, Math.max(size.getX(), size.getZ()) * .5, 24); w.playSound(null, lo, SoundEvents.ITEM_BOOK_PAGE_TURN, SoundCategory.BLOCKS, 2, .6f); w.playSound(null, lo, SoundEvents.ENTITY_ILLUSIONER_MIRROR_MOVE, SoundCategory.BLOCKS, 1, .8f); say(p, "folded", Formatting.GREEN, blocks); return true;
	}

	/** Its front middle stands where you point, turned as you are turned. */
	static boolean unfold(ServerWorld w, ServerPlayerEntity p, ItemStack s, NbtCompound n, BlockPos at) {
		net.minecraft.util.Identifier id = net.minecraft.util.Identifier.tryParse(n.getString("Id")); var found = id == null ? java.util.Optional.<StructureTemplate>empty() : w.getStructureTemplateManager().getTemplate(id); if (found.isEmpty()) { say(p, "lost", Formatting.RED); return false; }
		StructureTemplate t = found.get(); Direction f = p.getHorizontalFacing(); BlockRotation r = BlockRotation.values()[Math.floorMod(f.getHorizontalQuarterTurns() - n.getInt("Face"), 4)]; Vec3i z = t.getRotatedSize(r);
		BlockPos lo = switch (f) { case NORTH -> at.add(-z.getX() / 2, 0, 1 - z.getZ()); case SOUTH -> at.add(-z.getX() / 2, 0, 0); case WEST -> at.add(1 - z.getX(), 0, -z.getZ() / 2); default -> at.add(0, 0, -z.getZ() / 2); }, hi = lo.add(z).add(-1, -1, -1);
		if (lo.getY() < w.getBottomY() || hi.getY() > w.getTopYInclusive()) { say(p, "high", Formatting.RED); return false; }
		for (BlockPos q : BlockPos.iterate(lo, hi)) if (!w.isChunkLoaded(q) || !w.getBlockState(q).isReplaceable() || !p.canModifyAt(w, q)) { edge(w, lo, z); say(p, "room", Formatting.RED, w.getBlockState(q).getBlock().getName()); return false; }
		if (!w.getEntitiesByClass(net.minecraft.entity.LivingEntity.class, net.minecraft.util.math.Box.enclosing(lo, hi), e -> true).isEmpty()) { edge(w, lo, z); say(p, "alive", Formatting.RED); return false; }
		BlockPos from = t.offsetByTransformedSize(lo, BlockMirror.NONE, r); if (!t.place(w, from, from, new StructurePlacementData().setRotation(r).setIgnoreEntities(true), w.random, net.minecraft.block.Block.NOTIFY_LISTENERS)) { say(p, "fail", Formatting.RED); return false; }
		NbtCompound m = new NbtCompound(); m.putIntArray("A", new int[] {lo.getX(), lo.getY(), lo.getZ()}); m.putIntArray("B", new int[] {hi.getX(), hi.getY(), hi.getZ()}); m.putString("World", w.getRegistryKey().getValue().toString()); data(s, m); // one more click folds it again
		edge(w, lo, z); w.playSound(null, at, SoundEvents.BLOCK_WOOD_PLACE, SoundCategory.BLOCKS, 2, .7f); w.playSound(null, at, SoundEvents.ENTITY_ILLUSIONER_CAST_SPELL, SoundCategory.BLOCKS, 1, 1.2f); say(p, "set", Formatting.GREEN); return true;
	}
}
