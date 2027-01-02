package dev.center.arachnophobia;

import java.util.ArrayList;
import java.util.List;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/** 3.0: two ways down. A rig that stands where it is put and sends its pipe to the bottom of the world, and a machine one sits in. Ore is kept, waste rock is ground to dust. */
public final class Drill {
	private Drill() { }
	public static final int TANK = 24000, SLOTS = 27;
	public static Block RIG, PIPE;
	public static BlockEntityType<Rig> TYPE;
	private static final Item[] HEADS = new Item[3];

	static void register() {
		RIG = Content.block("drill_rig", RigBlock::new, AbstractBlock.Settings.create().mapColor(MapColor.IRON_GRAY).strength(4, 30).sounds(BlockSoundGroup.METAL).nonOpaque().luminance(s -> 7));
		PIPE = Content.block("drill_pipe", s -> new Block(s) { @Override protected VoxelShape getOutlineShape(BlockState q, BlockView w, BlockPos p, net.minecraft.block.ShapeContext c) { return createCuboidShape(5, 0, 5, 11, 16, 11); } }, AbstractBlock.Settings.create().mapColor(MapColor.IRON_GRAY).strength(1.5f, 6).sounds(BlockSoundGroup.COPPER).nonOpaque());
		TYPE = Registry.register(Registries.BLOCK_ENTITY_TYPE, Arachnophobia.id("drill_rig"), FabricBlockEntityTypeBuilder.create(Rig::new, RIG).build());
		String[] n = {"iron", "prism", "heart"}; int[] wear = {700, 2400, 7000}; for (int i = 0; i < 3; i++) HEADS[i] = Content.item("drill_head_" + n[i], s -> new SpiderItems.Tipped(s), new Item.Settings().maxCount(1).maxDamage(wear[i]).rarity(net.minecraft.util.Rarity.values()[i + 1]));
	}
	static int tier(ItemStack s) { for (int i = 0; i < 3; i++) if (s.isOf(HEADS[i])) return i + 1; return 0; }
	/** What this head can get through. Under the old bottom of the world iron goes blunt, under the crystal belt only the heart of the earth bites. */
	static boolean bites(int tier, BlockState s, int y, float hard) { return hard >= 0 && (tier == 3 || hard < (tier == 2 ? 30 : 10) && y > (tier == 2 ? -212 : -112)); }
	private static boolean ore(BlockState s) { String p = Registries.BLOCK.getId(s.getBlock()).getPath(); return p.endsWith("_ore") || s.isOf(Blocks.ANCIENT_DEBRIS) || s.isOf(Blocks.AMETHYST_CLUSTER) || s.isOf(Blocks.GLOWSTONE) || p.startsWith("raw_"); }

	/** Takes one block away. Fluids behind it are walled off. Returns what is worth keeping; null: this one does not give way. */
	private static List<ItemStack> cut(ServerWorld w, BlockPos p, int tier, PlayerEntity who) {
		BlockState s = w.getBlockState(p); if (s.isAir()) return List.of(); float h = s.getHardness(w, p); boolean wet = !s.getFluidState().isEmpty() && s.getCollisionShape(w, p).isEmpty();
		if (!wet && (!bites(tier, s, p.getY(), h) || s.hasBlockEntity()) || w.isOutOfHeightLimit(p)) return null;
		if (who != null && (!who.canModifyBlocks() || !w.canPlayerModifyAt(who, p) || !net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.BEFORE.invoker().beforeBlockBreak(w, who, p, s, null))) return null;
		List<ItemStack> out = ore(s) ? Block.getDroppedStacks(s, w, p, null, who, new ItemStack(Items.DIAMOND_PICKAXE)) : List.of(); w.setBlockState(p, Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL);
		return out;
	}
	private static void seal(ServerWorld w, BlockPos p) { for (Direction d : Direction.values()) { BlockPos q = p.offset(d); if (!w.getFluidState(q).isEmpty() && w.getBlockState(q).getCollisionShape(w, q).isEmpty()) w.setBlockState(q, Blocks.COBBLED_DEEPSLATE.getDefaultState(), Block.NOTIFY_ALL); } }
	private static boolean store(Inventory inv, int from, ItemStack s) {
		for (int i = from; i < inv.size() && !s.isEmpty(); i++) { ItemStack q = inv.getStack(i); if (!q.isEmpty() && ItemStack.areItemsAndComponentsEqual(q, s)) { int n = Math.min(s.getCount(), q.getMaxCount() - q.getCount()); q.increment(n); s.decrement(n); } }
		for (int i = from; i < inv.size() && !s.isEmpty(); i++) if (inv.getStack(i).isEmpty()) { inv.setStack(i, s.copy()); s.setCount(0); } inv.markDirty(); return s.isEmpty();
	}
	private static int burns(World w, ItemStack s) { return s.isEmpty() ? 0 : w.getFuelRegistry().getFuelTicks(s); }

	// ---- the rig

	static final class RigBlock extends Block implements BlockEntityProvider {
		RigBlock(Settings s) { super(s); }
		@Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new Rig(p, s); }
		@SuppressWarnings("unchecked") @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World w, BlockState s, BlockEntityType<T> t) { return w.isClient || t != TYPE ? null : (a, p, q, e) -> ((Rig) e).tick((ServerWorld) a, p); }
		@Override protected ActionResult onUse(BlockState s, World w, BlockPos p, PlayerEntity who, BlockHitResult hit) {
			if (!(w.getBlockEntity(p) instanceof Rig r)) return ActionResult.PASS;
			if (!w.isClient) { if (who.isSneaking()) { r.on = !r.on; r.markDirty(); w.playSound(null, p, SoundEvents.BLOCK_LEVER_CLICK, SoundCategory.BLOCKS, .8f, r.on ? 1.2f : .8f); who.sendMessage(r.status(), true); } else who.openHandledScreen(new SimpleNamedScreenHandlerFactory((id, inv, q) -> new GenericContainerScreenHandler(ScreenHandlerType.GENERIC_9X3, id, inv, r, 3), r.status())); } return ActionResult.SUCCESS;
		}
		@Override protected void onStateReplaced(BlockState s, World w, BlockPos p, BlockState now, boolean moved) { if (!s.isOf(now.getBlock())) { if (w.getBlockEntity(p) instanceof Rig r) ItemScatterer.spawn(w, p, r); for (int y = p.getY() - 1; y > w.getBottomY() && w.getBlockState(new BlockPos(p.getX(), y, p.getZ())).isOf(PIPE); y--) w.setBlockState(new BlockPos(p.getX(), y, p.getZ()), Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS); } super.onStateReplaced(s, w, p, now, moved); }
	}

	/** First slot: the head. Second: fuel. The rest fills with ore; hoppers may take it. */
	public static final class Rig extends BlockEntity implements Inventory {
		private final net.minecraft.util.collection.DefaultedList<ItemStack> items = net.minecraft.util.collection.DefaultedList.ofSize(SLOTS, ItemStack.EMPTY);
		boolean on = true; int fuel, deep = 1, wait; String why = "ok";
		Rig(BlockPos p, BlockState s) { super(TYPE, p, s); }
		Text status() { return Text.translatable("drill." + Arachnophobia.ID + ".rig", pos.getY() - deep, fuel * 100 / TANK, Text.translatable("drill." + Arachnophobia.ID + "." + (on ? why : "off"))); }
		void tick(ServerWorld w, BlockPos p) {
			if (fuel < TANK / 2) { ItemStack f = items.get(1); int b = burns(w, f); if (b > 0) { fuel = Math.min(TANK, fuel + b); ItemStack rest = f.getRecipeRemainder(); f.decrement(1); if (f.isEmpty()) items.set(1, rest); markDirty(); } }
			if (!on || ++wait % 5 != 0) return; int t = tier(items.get(0)); if (t == 0) { why = "head"; return; } if (wait < 44 - t * 11) return; if (fuel < 60) { why = "fuel"; return; }
			int y = p.getY() - deep; if (y <= w.getBottomY()) { why = "done"; return; }
			List<ItemStack> got = new ArrayList<>(); BlockState sample = null; int cut = 0;
			for (BlockPos q : BlockPos.iterate(p.getX() - 1, y, p.getZ() - 1, p.getX() + 1, y, p.getZ() + 1)) { BlockState s = w.getBlockState(q); boolean mid = q.getX() == p.getX() && q.getZ() == p.getZ(); if (s.isOf(PIPE)) continue; if (!s.isAir()) sample = s; List<ItemStack> g = cut(w, q, t, null); if (g == null) { if (mid) { why = s.getHardness(w, q) < 0 ? "done" : s.hasBlockEntity() ? "block" : "hard"; wait = 0; return; } continue; } if (!s.isAir()) cut++; got.addAll(g); seal(w, q); }
			w.setBlockState(new BlockPos(p.getX(), y, p.getZ()), PIPE.getDefaultState(), Block.NOTIFY_LISTENERS); wait = 0; why = "ok";
			if (sample != null && cut > 0) { fuel -= 60; items.get(0).damage(1, w, null, i -> { w.playSound(null, p, SoundEvents.ENTITY_ITEM_BREAK.value(), SoundCategory.BLOCKS, 1, .7f); }); w.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, sample), p.getX() + .5, p.getY() + .2, p.getZ() + .5, 14, .8, .1, .8, .1); w.spawnParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, p.getX() + .5, p.getY() + 3, p.getZ() + .5, 1, .1, .1, .1, .01); w.playSound(null, p, SoundEvents.BLOCK_GRINDSTONE_USE, SoundCategory.BLOCKS, .5f, .6f); }
			else wait = 44 - t * 11 - 5; // through a cave it only lets the pipe down
			for (ItemStack g : got) if (!store(this, 2, g)) { Block.dropStack(w, p.up(), g); why = "full"; on = false; } deep++; markDirty();
		}
		@Override public int size() { return SLOTS; }
		@Override public boolean isEmpty() { return items.stream().allMatch(ItemStack::isEmpty); }
		@Override public ItemStack getStack(int i) { return items.get(i); }
		@Override public ItemStack removeStack(int i, int n) { ItemStack s = Inventories.splitStack(items, i, n); markDirty(); return s; }
		@Override public ItemStack removeStack(int i) { return Inventories.removeStack(items, i); }
		@Override public void setStack(int i, ItemStack s) { items.set(i, s); markDirty(); }
		@Override public boolean isValid(int i, ItemStack s) { return i == 0 ? tier(s) > 0 : i != 1 || world != null && burns(world, s) > 0; }
		@Override public boolean canTransferTo(Inventory to, int i, ItemStack s) { return i > 1; }
		@Override public boolean canPlayerUse(PlayerEntity p) { return Inventory.canPlayerUse(this, p); }
		@Override public void clear() { items.clear(); }
		@Override protected void writeNbt(NbtCompound n, RegistryWrapper.WrapperLookup r) { super.writeNbt(n, r); Inventories.writeNbt(n, items, r); n.putBoolean("On", on); n.putInt("Fuel", fuel); n.putInt("Deep", deep); n.putString("Why", why); }
		@Override protected void readNbt(NbtCompound n, RegistryWrapper.WrapperLookup r) { super.readNbt(n, r); items.clear(); Inventories.readNbt(n, items, r); on = n.getBoolean("On"); fuel = n.getInt("Fuel"); deep = Math.max(1, n.getInt("Deep")); why = n.getString("Why"); }
	}

	// ---- the machine

	/** Fuel, head and what it has dug; lives in the creature it is. */
	static final class Car { final SimpleInventory hold; int fuel = 2000, hint; boolean on; ItemStack head = new ItemStack(HEADS[0]); Car(SimpleInventory h) { hold = h; }
		NbtCompound write(RegistryWrapper.WrapperLookup r) { NbtCompound n = new NbtCompound(); n.putInt("Fuel", fuel); n.put("Hold", hold.toNbtList(r)); if (!head.isEmpty()) n.put("Head", head.toNbt(r)); return n; }
		void read(NbtCompound n, RegistryWrapper.WrapperLookup r) { fuel = n.getInt("Fuel"); hold.readNbtList(n.getList("Hold", net.minecraft.nbt.NbtElement.COMPOUND_TYPE), r); head = n.contains("Head") ? ItemStack.fromNbt(r, n.get("Head")).orElse(ItemStack.EMPTY) : ItemStack.EMPTY; } }

	/** Fuel and a new head by hand; sneaking opens the hold, and when the hold is empty the machine folds up. Null: as with any other frame. */
	static ActionResult touch(Critter c, Car car, PlayerEntity p, ItemStack s) {
		World w = c.getWorld();
		if (tier(s) > 0) { if (!w.isClient) { ItemStack old = car.head; car.head = s.split(1); if (!old.isEmpty()) p.getInventory().offerOrDrop(old); c.playSound(SoundEvents.ITEM_ARMOR_EQUIP_NETHERITE.value(), 1, .8f); } return ActionResult.SUCCESS; }
		if (!s.isOf(Items.IRON_INGOT) && burns(w, s) > 0 && !p.isSneaking()) { if (!w.isClient) { if (car.fuel < TANK - 200) { car.fuel = Math.min(TANK, car.fuel + burns(w, s)); ItemStack rest = s.getRecipeRemainder(); s.decrementUnlessCreative(1, p); if (!rest.isEmpty() && !p.isCreative()) p.getInventory().offerOrDrop(rest); c.playSound(SoundEvents.BLOCK_FIRE_AMBIENT, 1, 1.2f); } p.sendMessage(text(c, car), true); } return ActionResult.SUCCESS; }
		if (p.isSneaking() && !car.hold.isEmpty()) { if (!w.isClient) p.openHandledScreen(new SimpleNamedScreenHandlerFactory((id, inv, q) -> new GenericContainerScreenHandler(ScreenHandlerType.GENERIC_9X3, id, inv, car.hold, 3), c.getDisplayName())); return ActionResult.SUCCESS; }
		return null;
	}
	private static Text text(Critter c, Car car) { int t = tier(car.head); return Text.translatable("drill." + Arachnophobia.ID + ".car", c.getBlockY(), car.fuel * 100 / TANK, t == 0 ? Text.literal("—") : car.head.getName(), car.head.isEmpty() ? 0 : 100 - car.head.getDamage() * 100 / car.head.getMaxDamage()).formatted(car.fuel < 1200 || t == 0 ? Formatting.RED : car.on ? Formatting.GOLD : Formatting.GRAY); }

	/** Each tick while somebody sits in it. It digs where he looks: level, in steps up, in steps down, or straight under itself. */
	static void drive(ServerWorld w, Critter c, Car car) {
		if (!(c.getFirstPassenger() instanceof PlayerEntity p)) { car.on = false; return; }
		if (c.age % 20 == 0) { p.sendMessage(text(c, car), true); if (c.getY() < 50) p.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.NIGHT_VISION, 260, 0, true, false, false)); }
		int t = tier(car.head); if (!car.on) return; if (t == 0 || car.fuel <= 0) { car.on = false; return; } car.fuel--;
		if (c.age % 18 == 0) { w.sendEntityStatus(c, (byte) 100); c.playSound(SoundEvents.BLOCK_GRINDSTONE_USE, .8f, .55f); } int step = 8 - t * 2; if (c.age % step != 0) return;
		float pitch = p.getPitch(); Vec3d f = Arsenal.flat(p), side = new Vec3d(-f.z, 0, f.x), at = c.getPos(); java.util.LinkedHashSet<BlockPos> dig = new java.util.LinkedHashSet<>();
		if (pitch > 62) for (BlockPos q : BlockPos.iterate(c.getBlockPos().add(-1, -1, -1), c.getBlockPos().add(1, -1, 1))) dig.add(q.toImmutable());
		else { int lo = pitch > 24 ? -1 : pitch < -24 ? 1 : 0, hi = pitch < -24 ? 4 : 3; for (double ahead = .4; ahead <= 2.6; ahead += .55) for (double a = -1.35; a <= 1.35; a += .45) for (int y = ahead < 1.5 ? 0 : lo; y < hi; y++) dig.add(BlockPos.ofFloored(at.add(f.multiply(ahead)).add(side.multiply(a)).add(0, y + .05, 0))); }
		double work = 10 + t * 12; boolean cut = false; BlockState last = null;
		for (BlockPos q : dig) { BlockState s = w.getBlockState(q); if (s.isAir()) continue; float h = s.getHardness(w, q); List<ItemStack> got = cut(w, q, t, p); if (got == null) { if (--car.hint < 0) { car.hint = 12; p.sendMessage(Text.translatable("drill." + Arachnophobia.ID + ".hard").formatted(Formatting.RED), true); } continue; } seal(w, q); cut = true; last = s; work -= Math.max(.5, h); car.fuel -= 4; for (ItemStack g : got) if (!store(car.hold, 0, g)) Block.dropStack(w, c.getBlockPos().up(), g); if (work < 0) break; }
		if (cut) { car.head.damage(1, w, null, i -> c.playSound(SoundEvents.ENTITY_ITEM_BREAK.value(), 1, .7f)); Vec3d v = at.add(f.multiply(2.2)); w.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, last), v.x, v.y + 1.2, v.z, 16, .7, .7, .7, .1); w.playSound(null, c.getBlockPos(), last.getSoundGroup().getBreakSound(), SoundCategory.BLOCKS, .7f, .8f); for (net.minecraft.entity.LivingEntity e : Arsenal.around(w, p, v.add(0, 1, 0), 2)) { if (e.damage(w, w.getDamageSources().mobAttack(c), 7 + t * 3)) Arsenal.push(e, f.multiply(.4), .1); } }
	}
	static void toggle(Critter c, Car car, PlayerEntity p) { car.on = !car.on && car.fuel > 0 && !car.head.isEmpty(); c.playSound(car.on ? SoundEvents.BLOCK_PISTON_EXTEND : SoundEvents.BLOCK_PISTON_CONTRACT, 1, .6f); p.sendMessage(text(c, car), true); }
}
