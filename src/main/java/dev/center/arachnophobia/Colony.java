package dev.center.arachnophobia;

import java.util.List;

import com.mojang.serialization.MapCodec;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.CropBlock;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.entity.LootableContainerBlockEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventories;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ItemStackParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** An anthill of one's own: fed with sweets it sends workers out. They pick up what lies about, reap ripe fields and bring things out of the ground. */
public final class Colony {
	private Colony() { }
	public static Block NEST;
	public static BlockEntityType<Entity> ENTITY;
	private static final String TAG = "colony";

	static void register() {
		NEST = Content.block("colony_nest", Nest::new, AbstractBlock.Settings.create().mapColor(MapColor.TERRACOTTA_BROWN).strength(1.4f, 4).sounds(BlockSoundGroup.MUD_BRICKS));
		ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, Arachnophobia.id("colony"), FabricBlockEntityTypeBuilder.create(Entity::new, NEST).build());
	}
	/** How many meals a thing is worth. */
	public static int meal(ItemStack k) {
		if (k.isOf(Items.HONEY_BOTTLE)) return 12; if (k.isOf(Items.HONEYCOMB)) return 8; if (k.isOf(Items.SUGAR)) return 3; if (k.isOf(Content.ICHOR)) return 40;
		if (Registries.ITEM.getId(k.getItem()).getPath().equals("royal_jelly_block")) return 60; var f = k.get(DataComponentTypes.FOOD); return f == null ? 0 : Math.max(1, f.nutrition());
	}

	public static class Nest extends BlockWithEntity {
		Nest(Settings s) { super(s); }
		@Override protected MapCodec<? extends BlockWithEntity> getCodec() { return createCodec(Nest::new); }
		@Override protected BlockRenderType getRenderType(BlockState s) { return BlockRenderType.MODEL; }
		@Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new Entity(p, s); }
		@Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World w, BlockState s, BlockEntityType<T> t) { return w.isClient ? null : validateTicker(t, ENTITY, (a, p, q, e) -> e.tick((ServerWorld) a)); }
		@Override protected boolean hasComparatorOutput(BlockState s) { return true; }
		@Override protected int getComparatorOutput(BlockState s, World w, BlockPos p) { return ScreenHandler.calculateComparatorOutput(w.getBlockEntity(p)); }
		@Override protected void onStateReplaced(BlockState s, World w, BlockPos p, BlockState now, boolean moved) { ItemScatterer.onStateReplaced(s, now, w, p); super.onStateReplaced(s, w, p, now, moved); }
		@Override
		protected ActionResult onUseWithItem(ItemStack k, BlockState s, World w, BlockPos p, PlayerEntity player, Hand hand, BlockHitResult hit) {
			int m = meal(k); if (m == 0 || !(w.getBlockEntity(p) instanceof Entity e)) return ActionResult.PASS_TO_DEFAULT_BLOCK_ACTION;
			if (w instanceof ServerWorld sw) {
				if (e.food >= 200) { player.sendMessage(Text.translatable("message.arachnophobia_nightmare.colony.full"), true); return ActionResult.SUCCESS; }
				sw.spawnParticles(new ItemStackParticleEffect(ParticleTypes.ITEM, k.copyWithCount(1)), p.getX() + .5, p.getY() + 1.1, p.getZ() + .5, 10, .2, .1, .2, .05); Item rest = k.isOf(Items.HONEY_BOTTLE) ? Items.GLASS_BOTTLE : null; k.decrementUnlessCreative(1, player); if (rest != null && !player.isCreative()) player.giveOrDropStack(new ItemStack(rest));
				e.feed(m); w.playSound(null, p, SoundEvents.ENTITY_GENERIC_EAT.value(), SoundCategory.BLOCKS, .8f, 1.6f); player.sendMessage(Text.translatable("message.arachnophobia_nightmare.colony.state", e.food, e.workers(sw).size(), e.room()).formatted(Formatting.GOLD), true);
			}
			return ActionResult.SUCCESS;
		}
		@Override
		protected ActionResult onUse(BlockState s, World w, BlockPos p, PlayerEntity player, BlockHitResult hit) {
			if (w instanceof ServerWorld sw && w.getBlockEntity(p) instanceof Entity e) { player.openHandledScreen(e); player.sendMessage(Text.translatable("message.arachnophobia_nightmare.colony.state", e.food, e.workers(sw).size(), e.room()).formatted(Formatting.GOLD), true); }
			return ActionResult.SUCCESS;
		}
	}

	public static class Entity extends LootableContainerBlockEntity {
		private DefaultedList<ItemStack> held = DefaultedList.ofSize(27, ItemStack.EMPTY);
		public int food, fed;
		private int clock;
		public Entity(BlockPos p, BlockState s) { super(ENTITY, p, s); }
		@Override protected Text getContainerName() { return Text.translatable(getCachedState().getBlock().getTranslationKey()); }
		@Override protected DefaultedList<ItemStack> getHeldStacks() { return held; }
		@Override protected void setHeldStacks(DefaultedList<ItemStack> l) { held = l; }
		@Override protected ScreenHandler createScreenHandler(int id, PlayerInventory inv) { return GenericContainerScreenHandler.createGeneric9x3(id, inv, this); }
		@Override public int size() { return 27; }
		@Override protected void writeNbt(NbtCompound n, RegistryWrapper.WrapperLookup r) { super.writeNbt(n, r); Inventories.writeNbt(n, held, r); n.putInt("Food", food); n.putInt("Fed", fed); }
		@Override protected void readNbt(NbtCompound n, RegistryWrapper.WrapperLookup r) { super.readNbt(n, r); held = DefaultedList.ofSize(27, ItemStack.EMPTY); Inventories.readNbt(n, held, r); food = n.getInt("Food"); fed = n.getInt("Fed"); }

		public void feed(int m) { food = Math.min(200, food + m); fed += m; markDirty(); }
		/** The more it has eaten in its life, the larger it is. */
		public int room() { return fed < 1 ? 0 : fed < 60 ? 2 : fed < 200 ? 4 : fed < 500 ? 6 : 8; }
		private String home() { return "home_" + pos.getX() + "_" + pos.getY() + "_" + pos.getZ(); }
		public List<SpiderMob> workers(ServerWorld w) { return w.getEntitiesByClass(SpiderMob.class, new Box(pos).expand(26, 12, 26), e -> e.isAlive() && e.getCommandTags().contains(home())); }
		private Vec3d gate() { return Vec3d.ofBottomCenter(pos.up()); }

		private boolean store(ItemStack k) {
			for (int i = 0; i < 27 && !k.isEmpty(); i++) if (ItemStack.areItemsAndComponentsEqual(held.get(i), k)) { int n = Math.min(k.getCount(), held.get(i).getMaxCount() - held.get(i).getCount()); held.get(i).increment(n); k.decrement(n); }
			for (int i = 0; i < 27 && !k.isEmpty(); i++) if (held.get(i).isEmpty()) { held.set(i, k.copy()); k.setCount(0); }
			markDirty(); return k.isEmpty();
		}

		void tick(ServerWorld w) {
			if (++clock % 10 != 0) return;
			List<SpiderMob> all = workers(w);
			if (clock % 200 == 0 && food >= 4 && all.size() < room()) { hatch(w); food -= 4; markDirty(); }
			if (clock % 1200 == 0 && food > 0 && !all.isEmpty()) { food--; dig(w); if (all.size() > 3) dig(w); markDirty(); }
			if (food <= 0) { if (clock % 200 == 0) for (SpiderMob m : all) m.getNavigation().startMovingTo(gate().x, gate().y, gate().z, 1); return; } // hungry workers sit at home
			List<ItemEntity> lying = w.getEntitiesByClass(ItemEntity.class, new Box(pos).expand(14, 5, 14), i -> i.isAlive() && i.isOnGround() && !i.cannotPickup());
			int k = 0; List<BlockPos> ripe = clock % 40 == 0 ? ripe(w, all.size()) : List.of();
			for (SpiderMob m : all) {
				if (m.getTarget() != null) continue;
				if (k < lying.size()) {
					ItemEntity i = lying.get(k++);
					if (m.squaredDistanceTo(i) < 4.4) { ItemStack s = i.getStack().copy(); store(s); w.playSound(null, i.getBlockPos(), SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.BLOCKS, .3f, 1.8f); if (s.isEmpty()) i.discard(); else i.setStack(s); m.getNavigation().startMovingTo(gate().x, gate().y, gate().z, 1.1); }
					else m.getNavigation().startMovingTo(i, 1.2);
				} else if (k - lying.size() < ripe.size()) {
					BlockPos c = ripe.get(k++ - lying.size());
					if (m.squaredDistanceTo(Vec3d.ofCenter(c)) < 6) reap(w, c); else m.getNavigation().startMovingTo(c.getX() + .5, c.getY(), c.getZ() + .5, 1.1);
				} else if (m.squaredDistanceTo(gate()) > 16 * 16) m.getNavigation().startMovingTo(gate().x, gate().y, gate().z, 1);
			}
		}
		private List<BlockPos> ripe(ServerWorld w, int most) {
			List<BlockPos> l = new java.util.ArrayList<>(); for (BlockPos p : BlockPos.iterateOutwards(pos, 9, 2, 9)) { BlockState s = w.getBlockState(p); if (s.getBlock() instanceof CropBlock c && c.isMature(s)) { l.add(p.toImmutable()); if (l.size() >= most) break; } } return l;
		}
		private void reap(ServerWorld w, BlockPos p) {
			BlockState s = w.getBlockState(p); if (!(s.getBlock() instanceof CropBlock c) || !c.isMature(s)) return; boolean seed = false;
			for (ItemStack k : Block.getDroppedStacks(s, w, p, null)) { if (!seed && k.getItem() instanceof net.minecraft.item.BlockItem b && b.getBlock() == c) { k.decrement(1); seed = true; } if (!k.isEmpty() && !store(k)) Block.dropStack(w, p, k); }
			w.setBlockState(p, c.withAge(0)); w.syncWorldEvent(2001, p, Block.getRawIdFromState(s));
		}
		public void hatch(ServerWorld w) {
			SpiderMob m = Arachnophobia.TYPES.get(Kind.WORKER).create(w, SpawnReason.TRIGGERED); if (m == null) return; BlockPos at = pos.up();
			for (BlockPos p : BlockPos.iterateOutwards(pos, 2, 1, 2)) if (w.getBlockState(p).getCollisionShape(w, p).isEmpty() && w.getBlockState(p.down()).isSideSolidFullSquare(w, p.down(), net.minecraft.util.math.Direction.UP)) { at = p.toImmutable(); break; }
			m.refreshPositionAndAngles(at.getX() + .5, at.getY(), at.getZ() + .5, w.random.nextFloat() * 360, 0); m.addCommandTag(TAG); m.addCommandTag(home()); m.setPersistent(); w.spawnEntity(m); w.spawnParticles(ParticleTypes.POOF, m.getX(), m.getY() + .3, m.getZ(), 6, .2, .1, .2, .02);
		}
		/** What they carry up from below: the deeper the nest, the better. */
		private void dig(ServerWorld w) {
			int r = w.random.nextInt(100), deep = pos.getY() < 0 ? 12 : pos.getY() < 40 ? 5 : 0; Item i = r < 2 + deep / 3 ? Items.DIAMOND : r < 5 + deep ? Items.RAW_GOLD : r < 18 + deep ? Items.RAW_IRON : r < 28 ? Items.RAW_COPPER : r < 42 ? Items.COAL : r < 50 ? Content.CHITIN : r < 56 ? Items.REDSTONE : r < 62 ? Items.FLINT : r < 70 ? Items.CLAY_BALL : r < 85 ? Items.COBBLESTONE : Items.DIRT;
			store(new ItemStack(i, i == Items.COBBLESTONE || i == Items.DIRT ? 4 : 1 + w.random.nextInt(2)));
		}
	}
}
