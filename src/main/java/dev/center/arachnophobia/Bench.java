package dev.center.arachnophobia;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.MapColor;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.CraftingResultInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.resource.featuretoggle.FeatureFlags;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/** The Hive Bench, where the arms of the kingdoms are made, and the Gene Table, where a thing is changed for good. */
public final class Bench {
	private Bench() { }

	/** What it makes and what it eats. */
	public record Job(String make, int count, Object[] eats) {
		public ItemStack result() { return new ItemStack(item(make), count); }
		public List<ItemStack> need() { List<ItemStack> l = new ArrayList<>(); for (int i = 0; i < eats.length; i += 2) l.add(new ItemStack(item((String) eats[i]), (int) eats[i + 1])); return l; }
	}
	private static Item item(String n) { return Registries.ITEM.get(n.indexOf(':') < 0 ? Arachnophobia.id(n) : Identifier.of(n)); }
	private static Job job(String make, Object... eats) { return new Job(make, 1, eats); }
	public static final List<Job> JOBS = List.of(
		job("formic_mace", "queen_amber", 3, "royal_chitin", 4, "minecraft:bone", 2), job("formic_shears", "queen_amber", 2, "royal_chitin", 2, "fang", 6), job("mantid_katana", "mantis_blade", 4, "strong_silk", 4, "minecraft:diamond", 1), job("mantid_fans", "mantis_blade", 3, "moth_silk", 1, "strong_silk", 6),
		job("scolo_chain", "scolo_plate", 4, "fang", 8, "minecraft:chain", 4), job("scolo_spear", "scolo_plate", 3, "venom_gland", 4, "minecraft:bone", 3), job("serpentine_staff", "serpent_scale", 4, "queen_amber", 1, "minecraft:gold_ingot", 4), job("serpentine_bow", "serpent_scale", 3, "strong_silk", 8, "venom_gland", 3),
		job("lunamoth_fan", "moth_silk", 4, "dusk_wing", 4, "strong_silk", 4), job("lunamoth_staff", "moth_silk", 3, "moonsilver_ingot", 4, "soul_dust", 4),
		job("jewel_ant_ring", "queen_amber", 1, "minecraft:gold_ingot", 3), job("jewel_ant_belt", "queen_amber", 1, "chitin", 10, "minecraft:leather", 3), job("jewel_ant_jaws", "queen_amber", 2, "royal_chitin", 2, "strong_silk", 4), job("jewel_moth_amulet", "moth_silk", 1, "minecraft:gold_ingot", 3, "soul_dust", 2), job("jewel_moth_cloak", "moth_silk", 3, "strong_silk", 8), job("jewel_moth_ring", "moth_silk", 1, "moonsilver_ingot", 2),
		job("jewel_mantis_blades", "mantis_blade", 3, "strong_silk", 4), job("jewel_mantis_cloak", "mantis_blade", 1, "minecraft:moss_block", 8, "strong_silk", 6), job("jewel_mantis_ring", "mantis_blade", 1, "minecraft:gold_ingot", 3), job("jewel_scolo_belt", "scolo_plate", 2, "minecraft:leather", 3, "strong_silk", 2), job("jewel_scolo_legs", "scolo_plate", 3, "venom_heart", 1, "strong_silk", 8), job("jewel_scolo_amulet", "scolo_plate", 1, "ichor", 2, "minecraft:gold_ingot", 2),
		job("jewel_snake_ring", "serpent_scale", 1, "venom_gland", 2, "minecraft:gold_ingot", 2), job("jewel_snake_amulet", "serpent_scale", 1, "bloodstone", 2, "minecraft:gold_ingot", 2), job("jewel_snake_belt", "serpent_scale", 2, "minecraft:leather", 4),
		job("exo_spider", "royal_chitin", 8, "arachnite_ingot", 6, "venom_heart", 1, "strong_silk", 16), job("exo_beetle", "royal_chitin", 10, "queen_amber", 2, "minecraft:iron_block", 2, "beast_saddle", 1), job("exo_dragonfly", "royal_chitin", 6, "moth_silk", 4, "prismite", 3, "beast_saddle", 1), job("exo_scorpion", "royal_chitin", 8, "scolo_plate", 4, "cinderite_ingot", 3, "beast_saddle", 1), job("exo_mantis", "royal_chitin", 8, "mantis_blade", 5, "minecraft:diamond", 4, "beast_saddle", 1)
	);

	/** Gene, whether it goes into a weapon and into armour, and how much. */
	public record Gene(String from, String name, RegistryEntry<EntityAttribute> arm, double a, boolean aShare, RegistryEntry<EntityAttribute> suit, double s, boolean sShare) { }
	public static final List<Gene> GENES = List.of(
		new Gene("queen_amber", "swarm", EntityAttributes.ATTACK_DAMAGE, 2, false, EntityAttributes.ARMOR, 1.5, false), new Gene("mantis_blade", "blade", EntityAttributes.ATTACK_SPEED, .18, false, EntityAttributes.ATTACK_SPEED, .04, true), new Gene("scolo_plate", "legs", EntityAttributes.MOVEMENT_SPEED, .05, true, EntityAttributes.MOVEMENT_SPEED, .04, true),
		new Gene("serpent_scale", "shed", EntityAttributes.MAX_HEALTH, 2, false, EntityAttributes.MAX_HEALTH, 2, false), new Gene("moth_silk", "wing", EntityAttributes.ENTITY_INTERACTION_RANGE, .4, false, EntityAttributes.SAFE_FALL_DISTANCE, 4, false), new Gene("lord_seal", "lord", EntityAttributes.ATTACK_DAMAGE, 4, false, EntityAttributes.ARMOR_TOUGHNESS, 2, false),
		new Gene("cinderite_ingot", "coal", EntityAttributes.ATTACK_KNOCKBACK, .8, false, EntityAttributes.BURNING_TIME, -.2, true), new Gene("voidsteel_ingot", "void", EntityAttributes.LUCK, 1, false, EntityAttributes.KNOCKBACK_RESISTANCE, .12, false));

	public static Block BENCH, GENES_TABLE;
	public static ScreenHandlerType<Forge> FORGE; public static ScreenHandlerType<Splice> SPLICE;

	static void register() {
		BENCH = Content.block("hive_bench", s -> new Table(s, false), AbstractBlock.Settings.create().mapColor(MapColor.ORANGE).strength(3, 6).sounds(BlockSoundGroup.BONE).nonOpaque().luminance(q -> 7));
		GENES_TABLE = Content.block("gene_table", s -> new Table(s, true), AbstractBlock.Settings.create().mapColor(MapColor.DARK_RED).strength(3, 6).sounds(BlockSoundGroup.WART_BLOCK).nonOpaque().luminance(q -> 9));
		FORGE = Registry.register(Registries.SCREEN_HANDLER, Arachnophobia.id("hive_bench"), new ScreenHandlerType<>(Forge::new, FeatureFlags.VANILLA_FEATURES)); SPLICE = Registry.register(Registries.SCREEN_HANDLER, Arachnophobia.id("gene_table"), new ScreenHandlerType<>(Splice::new, FeatureFlags.VANILLA_FEATURES));
	}

	public static final class Table extends Block {
		public static final EnumProperty<Direction> FACING = Properties.HORIZONTAL_FACING;
		private static final net.minecraft.util.shape.VoxelShape SHAPE = createCuboidShape(0, 0, 0, 16, 14, 16);
		private final boolean genes;
		Table(Settings s, boolean genes) { super(s); this.genes = genes; setDefaultState(getStateManager().getDefaultState().with(FACING, Direction.NORTH)); }
		@Override protected void appendProperties(StateManager.Builder<Block, BlockState> b) { b.add(FACING); }
		@Override public BlockState getPlacementState(ItemPlacementContext c) { return getDefaultState().with(FACING, c.getHorizontalPlayerFacing().getOpposite()); }
		@Override protected net.minecraft.util.shape.VoxelShape getOutlineShape(BlockState s, net.minecraft.world.BlockView w, BlockPos p, net.minecraft.block.ShapeContext c) { return SHAPE; }
		@Override protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
			if (!world.isClient) player.openHandledScreen(new SimpleNamedScreenHandlerFactory((id, inv, p) -> genes ? new Splice(id, inv, ScreenHandlerContext.create(world, pos)) : new Forge(id, inv, ScreenHandlerContext.create(world, pos)), Text.translatable("container." + Arachnophobia.ID + (genes ? ".gene_table" : ".hive_bench"))));
			return ActionResult.SUCCESS;
		}
		@Override public void randomDisplayTick(BlockState s, World w, BlockPos p, net.minecraft.util.math.random.Random r) { if (r.nextInt(3) == 0) w.addParticle(genes ? ParticleTypes.CRIMSON_SPORE : ParticleTypes.WAX_ON, p.getX() + r.nextDouble(), p.getY() + .95, p.getZ() + r.nextDouble(), 0, .02, 0); }
	}

	public static int count(PlayerInventory inv, Item i) { int n = 0; for (ItemStack s : inv.main) if (s.isOf(i)) n += s.getCount(); return n + (inv.offHand.get(0).isOf(i) ? inv.offHand.get(0).getCount() : 0); }
	public static boolean can(PlayerInventory inv, Job j) { if (inv.player.isCreative()) return true; for (ItemStack s : j.need()) if (count(inv, s.getItem()) < s.getCount()) return false; return true; }

	/** A list and a button: the bench takes what it needs out of the bag. The button's number is the job. */
	public static final class Forge extends ScreenHandler {
		private final ScreenHandlerContext at; public final PlayerInventory bag;
		Forge(int id, PlayerInventory inv) { this(id, inv, ScreenHandlerContext.EMPTY); }
		Forge(int id, PlayerInventory inv, ScreenHandlerContext at) { super(FORGE, id); this.at = at; bag = inv; addPlayerSlots(inv, 48, 142); }
		@Override public boolean canUse(PlayerEntity p) { return canUse(at, p, BENCH); }
		@Override public ItemStack quickMove(PlayerEntity p, int n) {
			Slot slot = slots.get(n); if (!slot.hasStack()) return ItemStack.EMPTY; ItemStack s = slot.getStack(), was = s.copy();
			if (n < 27 ? !insertItem(s, 27, 36, false) : !insertItem(s, 0, 27, false)) return ItemStack.EMPTY;
			if (s.isEmpty()) slot.setStack(ItemStack.EMPTY); else slot.markDirty(); return was;
		}
		@Override public boolean onButtonClick(PlayerEntity p, int n) {
			if (n < 0 || n >= JOBS.size()) return false; Job j = JOBS.get(n); if (!can(p.getInventory(), j)) return false;
			if (!p.isCreative()) for (ItemStack s : j.need()) { int left = s.getCount(); for (int i = 0; i < p.getInventory().size() && left > 0; i++) { ItemStack q = p.getInventory().getStack(i); if (!q.isOf(s.getItem())) continue; int k = Math.min(left, q.getCount()); q.decrement(k); left -= k; } }
			p.getInventory().offerOrDrop(j.result()); p.getInventory().markDirty(); sendContentUpdates();
			at.run((w, b) -> { w.playSound(null, b, SoundEvents.BLOCK_SMITHING_TABLE_USE, SoundCategory.BLOCKS, 1, .8f); w.playSound(null, b, SoundEvents.BLOCK_HONEY_BLOCK_BREAK, SoundCategory.BLOCKS, 1, .7f); if (w instanceof ServerWorld s) s.spawnParticles(ParticleTypes.WAX_ON, b.getX() + .5, b.getY() + 1.2, b.getZ() + .5, 24, .4, .2, .4, .1); });
			return true;
		}
	}

	/** A thing, a gene and a drop of ichor. Two mutations at most, and each one costs a tenth of its strength. */
	public static final class Splice extends ScreenHandler {
		private final ScreenHandlerContext at; private final CraftingResultInventory out = new CraftingResultInventory();
		private final Inventory in = new SimpleInventory(3) { @Override public void markDirty() { super.markDirty(); onContentChanged(this); } };
		Splice(int id, PlayerInventory inv) { this(id, inv, ScreenHandlerContext.EMPTY); }
		Splice(int id, PlayerInventory inv, ScreenHandlerContext at) {
			super(SPLICE, id); this.at = at;
			addSlot(new Slot(in, 0, 26, 36) { @Override public boolean canInsert(ItemStack s) { return slot(s) != null; } @Override public int getMaxItemCount() { return 1; } });
			addSlot(new Slot(in, 1, 62, 20) { @Override public boolean canInsert(ItemStack s) { return gene(s) != null; } }); addSlot(new Slot(in, 2, 62, 52) { @Override public boolean canInsert(ItemStack s) { return s.isOf(Content.ICHOR); } });
			addSlot(new Slot(out, 0, 126, 36) {
				@Override public boolean canInsert(ItemStack s) { return false; }
				@Override public void onTakeItem(PlayerEntity p, ItemStack s) { in.setStack(0, ItemStack.EMPTY); in.getStack(1).decrement(1); in.getStack(2).decrement(1); in.markDirty(); at.run((w, b) -> { w.playSound(null, b, SoundEvents.ENTITY_SLIME_SQUISH, SoundCategory.BLOCKS, 1, .6f); w.playSound(null, b, Arachnophobia.sound("altar"), SoundCategory.BLOCKS, .6f, 1.4f); if (w instanceof ServerWorld q) q.spawnParticles(ParticleTypes.CRIMSON_SPORE, b.getX() + .5, b.getY() + 1.2, b.getZ() + .5, 40, .4, .3, .4, .02); }); super.onTakeItem(p, s); }
			});
			addPlayerSlots(inv, 8, 88);
		}
		private static Gene gene(ItemStack s) { for (Gene g : GENES) if (s.isOf(item(g.from))) return g; return null; }
		/** Where the thing is worn or held; null: nothing to change here. */
		private static AttributeModifierSlot slot(ItemStack s) {
			if (s.isEmpty() || !s.isDamageable()) return null; var e = s.get(DataComponentTypes.EQUIPPABLE);
			return e != null && e.slot().isArmorSlot() ? AttributeModifierSlot.forEquipmentSlot(e.slot()) : AttributeModifierSlot.MAINHAND;
		}
		private static int done(ItemStack s) { return s.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT).copyNbt().getInt("Mutations"); }
		@Override public void onContentChanged(Inventory i) {
			super.onContentChanged(i); ItemStack s = in.getStack(0); Gene g = gene(in.getStack(1)); AttributeModifierSlot slot = slot(s);
			if (g == null || slot == null || !in.getStack(2).isOf(Content.ICHOR) || done(s) >= 2) { out.setStack(0, ItemStack.EMPTY); sendContentUpdates(); return; }
			ItemStack r = s.copy(); int n = done(s) + 1; boolean suit = slot != AttributeModifierSlot.MAINHAND;
			AttributeModifiersComponent a = s.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT);
			r.set(DataComponentTypes.ATTRIBUTE_MODIFIERS, a.with(suit ? g.suit : g.arm, new EntityAttributeModifier(Arachnophobia.id("gene_" + slot.asString() + "_" + n), suit ? g.s : g.a, (suit ? g.sShare : g.aShare) ? EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE : EntityAttributeModifier.Operation.ADD_VALUE), slot));
			NbtCompound c = s.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT).copyNbt(); c.putInt("Mutations", n); r.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(c));
			r.set(DataComponentTypes.MAX_DAMAGE, Math.max(1, s.getMaxDamage() * 9 / 10)); if (r.getDamage() >= r.getMaxDamage()) r.setDamage(r.getMaxDamage() - 1);
			LoreComponent l = s.getOrDefault(DataComponentTypes.LORE, LoreComponent.DEFAULT); r.set(DataComponentTypes.LORE, l.with(Text.translatable("gene." + Arachnophobia.ID + "." + g.name).styled(q -> q.withItalic(false).withColor(Formatting.RED))));
			out.setStack(0, r); sendContentUpdates();
		}
		@Override public boolean canUse(PlayerEntity p) { return canUse(at, p, GENES_TABLE); }
		@Override public void onClosed(PlayerEntity p) { super.onClosed(p); at.run((w, b) -> dropInventory(p, in)); }
		@Override public ItemStack quickMove(PlayerEntity p, int n) {
			Slot slot = slots.get(n); if (!slot.hasStack()) return ItemStack.EMPTY; ItemStack s = slot.getStack(), was = s.copy();
			if (n < 4 ? !insertItem(s, 4, slots.size(), true) : !insertItem(s, 0, 3, false)) return ItemStack.EMPTY;
			if (n == 3) slot.onQuickTransfer(s, was);
			if (s.isEmpty()) slot.setStack(ItemStack.EMPTY); else slot.markDirty(); if (s.getCount() == was.getCount()) return ItemStack.EMPTY; slot.onTakeItem(p, s); return was;
		}
	}
}
