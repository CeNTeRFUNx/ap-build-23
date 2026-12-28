package dev.center.arachnophobia;

import java.util.HashMap;
import java.util.List;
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
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.Structure;

/** When its captain falls an outpost changes hands: the garrison pays tribute once a day, and some nights the Banner wants the place back. */
public final class War {
	private War() { }
	static final TagKey<Structure> FORTS = TagKey.of(RegistryKeys.STRUCTURE, Arachnophobia.id("outposts"));
	/** The middle of every outpost that is ours, and when it pays next. */
	private static final AttachmentType<Map<String, Long>> OURS = AttachmentRegistry.<Map<String, Long>>builder().persistent(Codec.unboundedMap(Codec.STRING, Codec.LONG)).buildAndRegister(Arachnophobia.id("outposts"));
	/** Walls, ballistas, men who were hired, how many assaults have been beaten off. */
	private static final AttachmentType<Map<String, List<Integer>>> WORKS = AttachmentRegistry.<Map<String, List<Integer>>>builder().persistent(Codec.unboundedMap(Codec.STRING, Codec.INT.listOf())).buildAndRegister(Arachnophobia.id("outpost_works"));
	private static final String GARRISON = "a_garrison";
	public static final int WALLS = 0, BALLISTAS = 1, MEN = 2, MIGHT = 3;
	public static final int[] MOST = {3, 4, 6};
	/** Emeralds and banner steel for the next one. */
	public static int[] price(int what, int have) { return switch (what) { case WALLS -> new int[] {16 + have * 14, 4 + have * 4}; case BALLISTAS -> new int[] {14, 3}; default -> new int[] {12 + have * 2, 0}; }; }
	private static List<Integer> works(ServerWorld w, String k) { List<Integer> l = w.getAttachedOrElse(WORKS, Map.of()).get(k); return l == null || l.size() != 4 ? List.of(0, 0, 0, 0) : l; }
	private static void works(ServerWorld w, String k, int what, int v) { Map<String, List<Integer>> m = new HashMap<>(w.getAttachedOrElse(WORKS, Map.of())); if (what < 0) m.remove(k); else { List<Integer> l = new java.util.ArrayList<>(works(w, k)); l.set(what, v); m.put(k, List.copyOf(l)); } w.setAttached(WORKS, m); }
	/** How often the Banner has been thrown back from the place near here. */
	static int might(ServerWorld w, BlockPos p) { String k = near(w, p); return k == null ? 0 : works(w, k).get(MIGHT); }
	static void held(ServerWorld w, BlockPos p) { String k = near(w, p); if (k != null) works(w, k, MIGHT, Math.min(12, works(w, k).get(MIGHT) + 1)); }

	static void register() {
		net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.registerGlobalReceiver(Net.Order.ID, (o, c) -> { BlockPos b = BlockPos.fromLong(o.at()); if (order(c.player(), b, o.what())) show(c.player(), b); });
		ServerLivingEntityEvents.AFTER_DEATH.register((e, by) -> { if (e instanceof Critter c && captain(c.species) && !c.getCommandTags().contains("siege") && e.getWorld() instanceof ServerWorld w && by.getAttacker() instanceof ServerPlayerEntity p) { BlockPos m = fort(w, e.getBlockPos()); if (m != null) take(w, m, e.getBlockPos(), p); } });
		ServerTickEvents.END_WORLD_TICK.register(w -> {
			if (w.getRegistryKey() == World.OVERWORLD && w.getTime() % 40 == 0) shoot(w);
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
		for (int i = 0; i < 60; i++) { BlockPos b = at.add(w.random.nextInt(9) - 4, w.random.nextInt(5) - 2, w.random.nextInt(9) - 4); if (!w.getBlockState(b).isAir() || !w.getBlockState(b.up()).isAir() || !w.getBlockState(b.down()).isSideSolidFullSquare(w, b.down(), Direction.UP)) continue; w.setBlockState(b, Props.ALL.get("war_table").getDefaultState()); break; }
		Folk.fame(p, 15); Mastery.earn(p, 2); p.networkHandler.sendPacket(new TitleS2CPacket(Text.translatable("war.arachnophobia_nightmare.taken").formatted(Formatting.GOLD))); p.sendMessage(Text.translatable("war.arachnophobia_nightmare.taken.hint").formatted(Formatting.GRAY), false); w.playSound(null, at, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.PLAYERS, 2, .8f);
	}
	private static void flags(ServerWorld w, BlockPos m, Block from, Block to) { boolean ours = to == Blocks.YELLOW_WALL_BANNER; for (BlockPos b : BlockPos.iterate(m.add(-34, -26, -34), m.add(34, 34, 34))) { BlockState s = w.getBlockState(b); if (s.isOf(from)) w.setBlockState(b, to.getDefaultState().with(WallBannerBlock.FACING, s.get(WallBannerBlock.FACING)), Block.NOTIFY_LISTENERS); else if (s.isOf(ours ? Blocks.BLACK_WOOL : Blocks.YELLOW_WOOL)) w.setBlockState(b, (ours ? Blocks.YELLOW_WOOL : Blocks.BLACK_WOOL).getDefaultState(), Block.NOTIFY_LISTENERS); } }
	/** Nobody is left to hold it. */
	public static void lost(ServerWorld w, BlockPos near) {
		String k = near(w, near); if (k == null) return; BlockPos c = BlockPos.fromLong(Long.parseLong(k));
		Map<String, Long> m = new HashMap<>(ours(w)); m.remove(k); w.setAttached(OURS, m); works(w, k, -1, 0); flags(w, c, Blocks.YELLOW_WALL_BANNER, Blocks.BLACK_WALL_BANNER);
		for (Critter.Species s : new Critter.Species[] {Critter.Species.AXE_CAPTAIN, Critter.Species.SHIELDBEARER, Critter.Species.SHIELDBEARER, Critter.Species.BOLTSMAN, Critter.Species.BOLTSMAN, Critter.Species.FIREBRAND}) Banner.enlist(w, s, near, 14, null);
		for (ServerPlayerEntity p : w.getPlayers(q -> q.squaredDistanceTo(near.toCenterPos()) < 14400)) p.sendMessage(Text.translatable("war.arachnophobia_nightmare.lost").formatted(Formatting.DARK_RED, Formatting.BOLD), false);
	}
	/** Crouching before a guard of the garrison: what was taken from the road since yesterday. */
	public static boolean tribute(Folk f, PlayerEntity p) {
		if (!f.getCommandTags().contains(GARRISON) || f.species != Critter.Species.SILKGUARD || !(f.getWorld() instanceof ServerWorld w)) return false; String k = near(w, f.getBlockPos()); if (k == null) return false;
		long left = ours(w).get(k) - w.getTime(); if (left > 0) { p.sendMessage(Text.translatable("war.arachnophobia_nightmare.wait", left / 1200 + 1).formatted(Formatting.GRAY), true); return true; }
		Map<String, Long> n = new HashMap<>(ours(w)); n.put(k, w.getTime() + 24000); w.setAttached(OURS, n); for (ItemStack s : new ItemStack[] {new ItemStack(Items.EMERALD, 8), new ItemStack(Items.IRON_INGOT, 6), new ItemStack(Items.ARROW, 24), new ItemStack(Items.BREAD, 6), new ItemStack(Banner.STEEL, 1)}) p.giveOrDropStack(s); p.sendMessage(Text.translatable("war.arachnophobia_nightmare.tribute").formatted(Formatting.GOLD), true); return true;
	}

	// ---- the war table: a fortress of one's own
	static void show(ServerPlayerEntity p, BlockPos table) {
		ServerWorld w = p.getServerWorld(); String k = near(w, table); if (k == null) { p.sendMessage(Text.translatable("war.arachnophobia_nightmare.none").formatted(Formatting.GRAY), true); return; }
		List<Integer> l = works(w, k); Net.send(p, new Net.Works(table.asLong(), l.get(0), l.get(1), l.get(2), l.get(3), (int) Math.max(0, (ours(w).get(k) - w.getTime()) / 1200)));
	}
	public static boolean order(ServerPlayerEntity p, BlockPos table, int what) {
		ServerWorld w = p.getServerWorld(); if (what < 0 || what > 2 || !p.isAlive() || p.isSpectator() || !table.isWithinDistance(p.getPos(), 8) || !(w.getBlockState(table).getBlock() instanceof Props.Table)) return false; String k = near(w, table); if (k == null) return false;
		int have = works(w, k).get(what); if (have >= MOST[what]) return false; int[] c = price(what, have); var inv = p.getInventory(); if (!p.isCreative() && (inv.count(Items.EMERALD) < c[0] || inv.count(Banner.STEEL) < c[1])) { p.sendMessage(Text.translatable("war.arachnophobia_nightmare.poor").formatted(Formatting.RED), true); return false; }
		if (!p.isCreative()) { pay(p, Items.EMERALD, c[0]); pay(p, Banner.STEEL, c[1]); } BlockPos m = BlockPos.fromLong(Long.parseLong(k)); works(w, k, what, have + 1);
		switch (what) { case WALLS -> wall(w, m, have + 1); case BALLISTAS -> ballista(w, m, have); default -> { for (int i = 0; i < 2; i++) { Critter.Species s = i == 0 ? Critter.Species.SILKGUARD : Critter.Species.TRAPPER; if (Banner.enlist(w, s, table, 6, GARRISON) == null) Banner.enlist(w, s, m, 24, GARRISON); } } }
		w.playSound(null, table, what == MEN ? SoundEvents.EVENT_RAID_HORN.value() : SoundEvents.BLOCK_ANVIL_USE, SoundCategory.BLOCKS, what == MEN ? 12 : 1, 1); return true;
	}
	private static void pay(ServerPlayerEntity p, net.minecraft.item.Item i, int n) { for (int k = 0; k < p.getInventory().size() && n > 0; k++) { ItemStack s = p.getInventory().getStack(k); if (s.isOf(i)) { int q = Math.min(n, s.getCount()); s.decrement(q); n -= q; } } }
	private static final int RING = 34;
	private static BlockPos top(ServerWorld w, int x, int z) { return w.getTopPosition(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z)); }
	private static void set(ServerWorld w, BlockPos p, BlockState s) { BlockState o = w.getBlockState(p); if (o.isAir() || o.isReplaceable() || o.isIn(net.minecraft.registry.tag.BlockTags.LEAVES) || OURS_TOO.contains(o.getBlock())) w.setBlockState(p, s, Block.NOTIFY_LISTENERS); }
	private static final java.util.Set<Block> OURS_TOO = java.util.Set.of(Blocks.SPRUCE_LOG, Blocks.STRIPPED_SPRUCE_LOG, Blocks.SPRUCE_FENCE, Blocks.STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS, Blocks.STONE_BRICK_WALL, Blocks.DEEPSLATE_BRICKS, Blocks.POLISHED_DEEPSLATE);
	/** Where the wall stands at this angle: a ring with four gates, on whatever ground there is. */
	private static void wall(ServerWorld w, BlockPos m, int level) {
		java.util.Set<Long> done = new java.util.HashSet<>(); int thick = level == 1 ? 1 : 2, high = level == 1 ? 4 : level == 2 ? 6 : 8; java.util.Map<Long, Integer> ground = new HashMap<>();
		for (int i = 0; i < 900; i++) { double a = i * Math.PI / 450, g = Math.IEEEremainder(a, Math.PI / 2) * RING; for (int t = 0; t < thick; t++) {
			int x = m.getX() + (int) Math.round(Math.cos(a) * (RING + t)), z = m.getZ() + (int) Math.round(Math.sin(a) * (RING + t)); if (!done.add(BlockPos.asLong(x, 0, z))) continue; BlockPos b = top(w, x, z); while (OURS_TOO.contains(w.getBlockState(b.down()).getBlock()) || w.getBlockState(b.down()).isIn(net.minecraft.registry.tag.BlockTags.LOGS)) b = b.down();
			boolean gate = Math.abs(g) < 3.4, post = Math.abs(Math.abs(g) - 3.9) < .6; int h = post ? high + 2 : high; for (int y = -1; y < h; y++) { if (gate && y < 4) { if (y >= 0 && OURS_TOO.contains(w.getBlockState(b.up(y)).getBlock())) w.setBlockState(b.up(y), Blocks.AIR.getDefaultState()); continue; } if (gate && level == 1) continue; boolean crown = y == h - 1 && !post && t == thick - 1; if (crown && Math.floorMod(x + z, 2) == 0) continue;
				BlockState s = level == 1 ? (y == h - 1 && Math.floorMod(x * 3 + z, 3) == 0 ? Blocks.SPRUCE_FENCE : Math.floorMod(x + z * 2, 5) == 0 ? Blocks.STRIPPED_SPRUCE_LOG : Blocks.SPRUCE_LOG).getDefaultState() : post ? Blocks.POLISHED_DEEPSLATE.getDefaultState() : level == 2 ? (w.random.nextInt(6) == 0 ? Blocks.CRACKED_STONE_BRICKS : Blocks.STONE_BRICKS).getDefaultState() : (y < 2 ? Blocks.POLISHED_DEEPSLATE : Blocks.DEEPSLATE_BRICKS).getDefaultState(); BlockPos q = b.up(y); if (y < 0 && w.getFluidState(q).isEmpty()) continue; set(w, q, s); }
			if (post && t == 0) set(w, b.up(h), Blocks.LANTERN.getDefaultState());
		} }
	}
	private static BlockPos corner(BlockPos m, int i) { double a = Math.PI / 4 + i * Math.PI / 2; return m.add((int) Math.round(Math.cos(a) * (RING - 5)), 0, (int) Math.round(Math.sin(a) * (RING - 5))); }
	/** A stand of logs four blocks high, a ladder, the engine on top. */
	private static void ballista(ServerWorld w, BlockPos m, int i) {
		BlockPos c = corner(m, i); c = top(w, c.getX(), c.getZ()); for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) { if (x != 0 && z != 0) for (int y = -2; y < 4; y++) set(w, c.add(x, y, z), Blocks.SPRUCE_LOG.getDefaultState()); set(w, c.add(x, 4, z), Blocks.STRIPPED_SPRUCE_LOG.getDefaultState()); if (x != 0 && z != 0) set(w, c.add(x, 5, z), Blocks.SPRUCE_FENCE.getDefaultState()); }
		w.setBlockState(c.up(5), Props.ALL.get("ballista").getDefaultState()); for (int y = 0; y < 4; y++) set(w, c.add(0, y, 0), Blocks.SPRUCE_LOG.getDefaultState());
	}
	/** Every two seconds each engine near a player looks for somebody of the Banner, or of the swarm. */
	private static void shoot(ServerWorld w) {
		for (String k : ours(w).keySet()) { int n = works(w, k).get(BALLISTAS); if (n == 0) continue; BlockPos m = BlockPos.fromLong(Long.parseLong(k)); if (w.getClosestPlayer(m.getX(), m.getY(), m.getZ(), 110, false) == null) continue;
			for (int i = 0; i < n; i++) { BlockPos c = corner(m, i); if (!w.shouldTickEntity(c)) continue; c = top(w, c.getX(), c.getZ()); for (int d = 0; d < 4 && !w.getBlockState(c).isOf(Props.ALL.get("ballista")); d++) c = c.down(); if (!w.getBlockState(c).isOf(Props.ALL.get("ballista"))) continue; Vec3d from = c.toCenterPos().add(0, .6, 0); LivingEntity best = null; double far = 44 * 44;
				for (LivingEntity e : w.getEntitiesByClass(LivingEntity.class, new Box(c).expand(44, 30, 44), e -> e.isAlive() && Folk.foe(e))) { double d = e.squaredDistanceTo(from); if (d < far && d > 9 && w.raycast(new net.minecraft.world.RaycastContext(from.add(e.getPos().subtract(from).normalize().multiply(1.3)), Fx.middle(e), net.minecraft.world.RaycastContext.ShapeType.COLLIDER, net.minecraft.world.RaycastContext.FluidHandling.NONE, e)).getType() == net.minecraft.util.hit.HitResult.Type.MISS) { far = d; best = e; } }
				if (best == null) continue; Vec3d d = Fx.middle(best).subtract(from); Direction f = Direction.getFacing(d.x, 0, d.z); if (w.getBlockState(c).get(Props.Prop.FACING) != f) w.setBlockState(c, w.getBlockState(c).with(Props.Prop.FACING, f), Block.NOTIFY_LISTENERS);
				Vec3d s = from.add(d.normalize().multiply(1.3)); var a = new net.minecraft.entity.projectile.ArrowEntity(w, s.x, s.y, s.z, new ItemStack(Items.ARROW), null); a.setVelocity(d.x, d.y + d.horizontalLength() * .04, d.z, 3.4f, .6f); a.setDamage(4.5); a.pickupType = net.minecraft.entity.projectile.PersistentProjectileEntity.PickupPermission.DISALLOWED; w.spawnEntity(a); w.playSound(null, c, SoundEvents.ITEM_CROSSBOW_SHOOT, SoundCategory.BLOCKS, 2, .5f); } }
	}
}
