package dev.center.arachnophobia;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.block.BlockState;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.LootTables;
import net.minecraft.loot.condition.RandomChanceLootCondition;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.BlockTags;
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
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

/** A letter in a bottle. The chest is put into the ground only when its reader comes near, so nothing far away has to be made for it. */
public final class Treasure extends Item {
	private static final String ARROWS = "↑↗→↘↓↙←↖";
	private static final int DEEP = 3;
	Treasure(Settings s) { super(s); }

	static void register() {
		Item it = Content.item("treasure_note", Treasure::new, new Item.Settings().maxCount(1).rarity(Rarity.RARE));
		LootTableEvents.MODIFY.register((key, table, source, look) -> { if (key.equals(LootTables.FISHING_GAMEPLAY)) table.pool(LootPool.builder().conditionally(RandomChanceLootCondition.builder(.03f)).with(ItemEntry.builder(it))); });
	}
	private static NbtCompound read(ItemStack s) { return s.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT).copyNbt(); }
	private static void write(ItemStack s, NbtCompound n) { s.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(n)); }

	@Override
	public ActionResult use(World world, PlayerEntity p, Hand hand) {
		if (world.getRegistryKey() != World.OVERWORLD) { if (!world.isClient) p.sendMessage(Text.translatable("message.arachnophobia_nightmare.note.elsewhere"), true); return ActionResult.FAIL; }
		ItemStack s = p.getStackInHand(hand); if (!(world instanceof ServerWorld w)) return ActionResult.SUCCESS; NbtCompound n = read(s); if (n.contains("X")) return ActionResult.SUCCESS;
		double a = p.getRandom().nextDouble() * Math.TAU, d = 260 + p.getRandom().nextInt(300); BlockPos at = BlockPos.ofFloored(p.getX() + Math.cos(a) * d, 0, p.getZ() + Math.sin(a) * d); at = w.getWorldBorder().contains(at) ? at : BlockPos.ofFloored(p.getX() - Math.cos(a) * d, 0, p.getZ() - Math.sin(a) * d);
		n.putInt("X", at.getX()); n.putInt("Z", at.getZ()); write(s, n); w.playSound(null, p.getBlockPos(), SoundEvents.ITEM_BOOK_PAGE_TURN, SoundCategory.PLAYERS, 1, .7f); p.sendMessage(Text.translatable("message.arachnophobia_nightmare.note.read").formatted(Formatting.GOLD), false); return ActionResult.SUCCESS;
	}

	@Override
	public void inventoryTick(ItemStack s, World world, Entity e, int slot, boolean selected) {
		if (!(world instanceof ServerWorld w) || !(e instanceof ServerPlayerEntity p) || !selected && p.getOffHandStack() != s || p.age % 10 != 0 || w.getRegistryKey() != World.OVERWORLD) return;
		NbtCompound n = read(s); if (!n.contains("X")) return; double dx = n.getInt("X") + .5 - p.getX(), dz = n.getInt("Z") + .5 - p.getZ(), d = Math.hypot(dx, dz);
		if (!n.contains("Y")) { if (d < 40) bury(w, n, s); if (!n.contains("Y")) { if (d < 12) { double a = p.getRandom().nextDouble() * Math.TAU; n.putInt("X", n.getInt("X") + (int) (Math.cos(a) * 110)); n.putInt("Z", n.getInt("Z") + (int) (Math.sin(a) * 110)); write(s, n); } /* no free ground here: a little farther on */ point(p, dx, dz, d); return; } }
		BlockPos chest = new BlockPos(n.getInt("X"), n.getInt("Y"), n.getInt("Z")); if (d > 48 || !w.isChunkLoaded(chest)) { point(p, dx, dz, d); return; }
		if (!(w.getBlockEntity(chest) instanceof Ware.ChestEntity c) || c.getLootTable() == null) { s.decrement(1); p.addExperience(40); p.sendMessage(Text.translatable("message.arachnophobia_nightmare.note.found").formatted(Formatting.GOLD), true); return; }
		double top = chest.getY() + DEEP + 1.06; for (int i = -5; i <= 5; i++) for (int k = -1; k < 2; k += 2) w.spawnParticles(p, new DustParticleEffect(0xC02828, 1.1f), true, true, chest.getX() + .5 + i * .2, top, chest.getZ() + .5 + i * k * .2, 1, 0, 0, 0, 0);
		if (d < 5 && Math.abs(p.getY() - top) < 6) { p.sendMessage(Text.translatable("message.arachnophobia_nightmare.note.dig", DEEP).formatted(Formatting.RED), true); if (!n.getBoolean("Woken")) { n.putBoolean("Woken", true); write(s, n); wake(w, p, chest.up(DEEP + 1)); } } else point(p, dx, dz, d);
	}
	private static void point(ServerPlayerEntity p, double dx, double dz, double d) { int k = Math.floorMod(Math.round(MathHelper.wrapDegrees((float) Math.toDegrees(Math.atan2(-dx, dz)) - p.getYaw()) / 45), 8); p.sendMessage(Text.translatable("message.arachnophobia_nightmare.note.way", ARROWS.substring(k, k + 1), (int) d).formatted(Formatting.GOLD), true); }

	private static boolean soil(BlockState s) { return s.isIn(BlockTags.DIRT) || s.isIn(BlockTags.SAND) || s.isIn(BlockTags.BASE_STONE_OVERWORLD) || s.isIn(BlockTags.TERRACOTTA) || s.isOf(net.minecraft.block.Blocks.GRAVEL) || s.isOf(net.minecraft.block.Blocks.CLAY) || s.isOf(net.minecraft.block.Blocks.SANDSTONE) || s.isOf(net.minecraft.block.Blocks.SNOW_BLOCK); }
	/** Only where the ground is ground: what somebody built is never touched. Dry land first, the floor of the sea after that. */
	private static void bury(ServerWorld w, NbtCompound n, ItemStack s) {
		for (int i = 0; i < 120; i++) {
			BlockPos q = new BlockPos(n.getInt("X") + w.random.nextInt(49) - 24, 0, n.getInt("Z") + w.random.nextInt(49) - 24); if (!w.isChunkLoaded(q)) continue; BlockPos top = w.getTopPosition(Heightmap.Type.OCEAN_FLOOR, q).down(); if (i < 70 && !w.getFluidState(top.up()).isEmpty()) continue;
			boolean good = w.getFluidState(top.up()).isEmpty() ? w.getBlockState(top.up()).isReplaceable() : true; for (int k = 0; k <= DEEP; k++) good &= soil(w.getBlockState(top.down(k))); if (!good) continue; BlockPos at = top.down(DEEP);
			w.setBlockState(at, Ware.CHESTS.get("big_chest").getDefaultState()); if (w.getBlockEntity(at) instanceof Ware.ChestEntity c) c.setLootTable(RegistryKey.of(RegistryKeys.LOOT_TABLE, Arachnophobia.id("chests/pirate_hoard")), w.random.nextLong());
			n.putInt("X", at.getX()); n.putInt("Y", at.getY()); n.putInt("Z", at.getZ()); write(s, n); return;
		}
	}
	/** Those who buried it stayed to look after it. */
	private static void wake(ServerWorld w, ServerPlayerEntity p, BlockPos at) {
		for (int i = 0; i < 4; i++) {
			double a = i * Math.PI / 2 + .6; BlockPos q = w.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, at.add((int) Math.round(Math.cos(a) * 5), 0, (int) Math.round(Math.sin(a) * 5))); if (Math.abs(q.getY() - at.getY()) > 6) q = at;
			Critter c = Arachnophobia.CRITTERS.get(Critter.Species.DECKHAND).create(w, SpawnReason.EVENT); c.refreshPositionAndAngles(q.getX() + .5, q.getY(), q.getZ() + .5, (float) Math.toDegrees(a) + 90, 0); w.spawnEntity(c); c.setTarget(p); w.spawnParticles(new net.minecraft.particle.BlockStateParticleEffect(net.minecraft.particle.ParticleTypes.BLOCK, w.getBlockState(q.down())), q.getX() + .5, q.getY() + .3, q.getZ() + .5, 40, .4, .3, .4, .1);
		}
		w.playSound(null, at, Arachnophobia.sound("h_moan"), SoundCategory.HOSTILE, 1.6f, .6f);
	}
}
