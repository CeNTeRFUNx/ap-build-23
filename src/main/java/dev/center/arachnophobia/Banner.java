package dev.center.arachnophobia;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.passive.MerchantEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.Items;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Rarity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.village.raid.Raid;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

/** The Black Banner: what joins an ordinary raid, the horn that calls them, the hearts of the golems, and the king they keep in the cellar. */
public final class Banner {
	private Banner() { }
	/** On the king until somebody brings the seals. */
	public static final String CAPTIVE = "a_captive";
	public static Item SEAL, HEART, HORN, STEEL;
	/** Raid id, last wave we have joined. */
	private static final Map<Integer, Integer> JOINED = new HashMap<>();

	static void register() {
		SEAL = Content.item("captain_seal", s -> new Told(s), new Item.Settings().maxCount(16).rarity(Rarity.RARE)); STEEL = Content.item("banner_steel", Item::new, new Item.Settings().rarity(Rarity.UNCOMMON));
		HEART = Content.item("golem_heart", Heart::new, new Item.Settings().maxCount(16).rarity(Rarity.RARE)); HORN = Content.item("war_horn", Horn::new, new Item.Settings().maxCount(1).rarity(Rarity.RARE));
		ServerLifecycleEvents.SERVER_STARTED.register(s -> JOINED.clear());
		ServerTickEvents.END_WORLD_TICK.register(w -> { if (w.getTime() % 20 == 0) for (ServerPlayerEntity p : w.getPlayers()) { Raid r = w.getRaidAt(p.getBlockPos()); if (r != null) join(w, r); } });
	}
	/** Everybody the Banner came for. */
	static boolean hated(LivingEntity e) { return e instanceof Folk || e instanceof MerchantEntity || e instanceof IronGolemEntity || e instanceof Critter c && c.species.golem(); }
	static Item mends(Critter.Species s) { return switch (s) { case SAND_GUARDIAN -> Items.SANDSTONE; case SNOW_TITAN -> Items.SNOW_BLOCK; case COPPER_SENTINEL -> Items.COPPER_INGOT; case OBSIDIAN_GOLEM -> Items.OBSIDIAN; case MOSS_GOLEM -> Items.MOSS_BLOCK; case ROYAL_GOLEM -> Items.GOLD_INGOT; default -> Items.IRON_INGOT; }; }

	static void bolt(ServerWorld w, LivingEntity by, LivingEntity at, double damage, float speed, float spread) {
		ArrowEntity a = new ArrowEntity(w, by, new ItemStack(Items.ARROW), null); double dx = at.getX() - by.getX(), dz = at.getZ() - by.getZ(), dy = at.getBodyY(.4) - a.getY();
		a.setVelocity(dx, dy + Math.sqrt(dx * dx + dz * dz) * .08, dz, speed, spread); a.setDamage(damage / speed); w.spawnEntity(a); by.playSound(SoundEvents.ITEM_CROSSBOW_SHOOT, 1.2f, .8f);
	}

	// ---- an ordinary raid
	static void join(ServerWorld w, Raid r) {
		if (!r.isActive() || r.hasStopped() || r.getGroupsSpawned() == 0) return; int g = r.getGroupsSpawned(), last = r.getMaxWaves(w.getDifficulty()), was = JOINED.getOrDefault(r.getRaidId(), 0); if (g <= was) return; JOINED.put(r.getRaidId(), g);
		BlockPos c = r.getCenter(), from = c; for (LivingEntity e : r.getAllRaiders()) { from = e.getBlockPos(); break; }
		if (g >= 2) { // every raid has a head behind it, and no two think alike
			Critter.Species S = Critter.Species.SHIELDBEARER, B = Critter.Species.BOLTSMAN, F = Critter.Species.FIREBRAND, C = Critter.Species.SILKCALLER; int plan = Math.floorMod(r.getRaidId() * 7 + c.getX() + c.getZ(), 4), near = w.getPlayers(p -> p.squaredDistanceTo(c.toCenterPos()) < 96 * 96).size();
			Critter.Species[] who = switch (plan) { case 0 -> new Critter.Species[] {S, B, S, B, B}; case 1 -> new Critter.Species[] {B, S, B, F}; case 2 -> new Critter.Species[] {F, F, S, F}; default -> new Critter.Species[] {C, S, C, B}; };
			BlockPos back = w.getTopPosition(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, c.add(c.getX() - from.getX(), 0, c.getZ() - from.getZ())); int n = Math.min(12, 1 + g + Math.max(0, near - 1) * 2);
			for (int i = 0; i < n; i++) enlist(w, who[i % who.length], plan == 1 && i % 2 == 0 ? back : from, 7, null); // 1: from both sides at once
			if (g == last - 1 || g > 5) enlist(w, new Critter.Species[] {Critter.Species.AXE_CAPTAIN, Critter.Species.CROW_CAPTAIN}[plan & 1], from, 8, null);
			if (g == 2) for (ServerPlayerEntity p : w.getPlayers(p -> p.squaredDistanceTo(c.toCenterPos()) < 96 * 96)) p.sendMessage(Text.translatable("message.arachnophobia_nightmare.raid.plan" + plan).formatted(Formatting.GOLD), true);
		}
		if (g < last || !w.getEntitiesByClass(Brute.class, new Box(c).expand(120), b -> b.species == Critter.Species.SIEGEBREAKER && b.isAlive()).isEmpty()) return;
		if (enlist(w, Critter.Species.SIEGEBREAKER, from, 10, null) == null) enlist(w, Critter.Species.SIEGEBREAKER, c, 30, null); proclaim(w, c);
	}
	static void proclaim(ServerWorld w, BlockPos c) { for (ServerPlayerEntity p : w.getPlayers(p -> p.squaredDistanceTo(c.toCenterPos()) < 120 * 120)) { p.sendMessage(Text.translatable("message.arachnophobia_nightmare.siegebreaker").formatted(Formatting.DARK_RED, Formatting.BOLD), true); w.playSound(null, p.getBlockPos(), Arachnophobia.sound("roar_mawking"), SoundCategory.HOSTILE, 2, .5f); w.playSound(null, p.getBlockPos(), SoundEvents.EVENT_RAID_HORN.value(), SoundCategory.HOSTILE, 60, .6f); } }
	/** Puts one of them on open ground near a place; null: there is no room. */
	static Critter enlist(ServerWorld w, Critter.Species s, BlockPos at, int far, String tag) {
		for (int i = 0; i < 24; i++) {
			BlockPos b = w.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, at.add(w.random.nextInt(2 * far + 1) - far, 0, w.random.nextInt(2 * far + 1) - far)); if (!w.getFluidState(b.down()).isEmpty() || !w.shouldTickEntity(b)) continue;
			Critter c = Arachnophobia.CRITTERS.get(s).create(w, SpawnReason.EVENT); if (c == null) return null; c.refreshPositionAndAngles(b.getX() + .5, b.getY() + .1, b.getZ() + .5, w.random.nextFloat() * 360, 0); if (!w.isSpaceEmpty(c)) continue;
			c.setPersistent(); if (s.mini) c.addCommandTag(Brute.LORD); if (tag != null) c.addCommandTag(tag); w.spawnEntity(c); return c;
		}
		return null;
	}

	// ---- the king
	/** Three seals: the bars fall, the chains with them. */
	public static boolean free(ServerWorld w, BlockPos lock, PlayerEntity p) {
		int have = p.getInventory().count(SEAL); if (have < 3 && !p.isCreative()) { p.sendMessage(Text.translatable("message.arachnophobia_nightmare.king.lock", have).formatted(Formatting.GRAY), true); w.playSound(null, lock, SoundEvents.BLOCK_CHAIN_HIT, SoundCategory.BLOCKS, 1, .6f); return false; }
		if (!p.isCreative()) { int left = 3; for (int k = 0; k < p.getInventory().size() && left > 0; k++) { ItemStack s = p.getInventory().getStack(k); if (s.isOf(SEAL)) { int n = Math.min(left, s.getCount()); s.decrement(n); left -= n; } } }
		w.breakBlock(lock, false); BlockPos cell = lock; int n = 0;
		for (BlockPos b : BlockPos.iterate(lock.add(-14, -2, -14), lock.add(14, 7, 14))) { BlockState s = w.getBlockState(b); if (s.isOf(Blocks.IRON_BARS)) { w.setBlockState(b, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS); if (n++ % 3 == 0) w.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, s), b.getX() + .5, b.getY() + .5, b.getZ() + .5, 6, .3, .3, .3, .1); } }
		List<Brute> l = w.getEntitiesByClass(Brute.class, new Box(lock).expand(24), b -> b.species == Critter.Species.CHAINED_KING); Brute k = l.isEmpty() ? null : l.getFirst();
		if (k == null && Arachnophobia.CRITTERS.get(Critter.Species.CHAINED_KING).create(w, SpawnReason.EVENT) instanceof Brute b) { b.refreshPositionAndAngles(cell.getX() + .5, cell.getY(), cell.getZ() + .5, 0, 0); b.addCommandTag(Brute.LORD); w.spawnEntity(b); k = b; } // he does not live through a peaceful world
		if (k == null) return true; k.removeCommandTag(CAPTIVE); k.setTarget(p); w.playSound(null, lock, SoundEvents.BLOCK_CHAIN_BREAK, SoundCategory.HOSTILE, 3, .5f); w.playSound(null, lock, Arachnophobia.sound("roar_gravewarden"), SoundCategory.HOSTILE, 3, .5f);
		p.sendMessage(Text.translatable("message.arachnophobia_nightmare.king.free").formatted(Formatting.DARK_RED, Formatting.BOLD), true); return true;
	}

	/** Something with a line of its own under the name. */
	static class Told extends Item {
		Told(Settings s) { super(s); }
		@Override public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tip, TooltipType type) { tip.add(Text.translatable(getTranslationKey() + ".tip").formatted(Formatting.GRAY)); }
	}
	/** Two blocks of the right stuff, one upon the other, and the heart: a guard who stays where he was made. */
	static final class Heart extends Told {
		Heart(Settings s) { super(s); }
		static Critter.Species of(BlockState s) { return s.isOf(Blocks.IRON_BLOCK) ? Critter.Species.IRON_COLOSSUS : s.isIn(net.minecraft.registry.tag.BlockTags.SAND) || s.isOf(Blocks.SANDSTONE) || s.isOf(Blocks.CUT_SANDSTONE) || s.isOf(Blocks.SMOOTH_SANDSTONE) || s.isOf(Blocks.CHISELED_SANDSTONE) ? Critter.Species.SAND_GUARDIAN : s.isOf(Blocks.SNOW_BLOCK) ? Critter.Species.SNOW_TITAN : s.isOf(Blocks.COPPER_BLOCK) || s.isOf(Blocks.WAXED_COPPER_BLOCK) ? Critter.Species.COPPER_SENTINEL : null; }
		@Override public ActionResult useOnBlock(ItemUsageContext x) {
			BlockPos b = x.getBlockPos(); Critter.Species s = of(x.getWorld().getBlockState(b)); BlockPos other = s == null ? null : of(x.getWorld().getBlockState(b.down())) == s ? b.down() : of(x.getWorld().getBlockState(b.up())) == s ? b.up() : null; if (!(x.getWorld() instanceof ServerWorld w)) return other == null ? ActionResult.PASS : ActionResult.SUCCESS;
			if (other == null) { if (x.getPlayer() != null) x.getPlayer().sendMessage(Text.translatable("message.arachnophobia_nightmare.golem.how"), true); return ActionResult.FAIL; }
			Critter c = Arachnophobia.CRITTERS.get(s).create(w, SpawnReason.TRIGGERED); BlockPos low = b.getY() < other.getY() ? b : other; BlockState one = w.getBlockState(b), two = w.getBlockState(other); if (c == null) return ActionResult.FAIL;
			w.setBlockState(b, Blocks.AIR.getDefaultState()); w.setBlockState(other, Blocks.AIR.getDefaultState()); c.refreshPositionAndAngles(low.getX() + .5, low.getY(), low.getZ() + .5, x.getPlayerYaw() + 180, 0);
			if (!w.isSpaceEmpty(c)) { w.setBlockState(b, one); w.setBlockState(other, two); if (x.getPlayer() != null) x.getPlayer().sendMessage(Text.translatable("message.arachnophobia_nightmare.golem.room"), true); return ActionResult.FAIL; }
			c.setPersistent(); w.spawnEntity(c); x.getStack().decrement(1); w.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, one), c.getX(), c.getBodyY(.5), c.getZ(), 120, .8, 1.4, .8, .1); w.playSound(null, b, SoundEvents.ENTITY_IRON_GOLEM_REPAIR, SoundCategory.BLOCKS, 2, .5f); w.playSound(null, b, Arachnophobia.sound("slam"), SoundCategory.BLOCKS, 1.4f, 1); return ActionResult.SUCCESS;
		}
	}
	/** Blown in a village of the six-eyed it calls three waves down on it, the last one with the beast. */
	static final class Horn extends Told {
		Horn(Settings s) { super(s); }
		@Override public ActionResult use(World world, PlayerEntity p, Hand hand) {
			ItemStack s = p.getStackInHand(hand); if (!(world instanceof ServerWorld w)) return ActionResult.SUCCESS; w.playSound(null, p.getBlockPos(), SoundEvents.EVENT_RAID_HORN.value(), SoundCategory.PLAYERS, 30, .8f); p.getItemCooldownManager().set(s, 100);
			if (Siege.begin(w, p.getBlockPos(), true)) s.decrementUnlessCreative(1, p); else p.sendMessage(Text.translatable("message.arachnophobia_nightmare.horn.nobody"), true); return ActionResult.SUCCESS;
		}
	}
}
