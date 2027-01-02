package dev.center.arachnophobia;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.LivingEntity;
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
import net.minecraft.recipe.CraftingRecipe;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.EnchantmentTags;
import net.minecraft.resource.featuretoggle.FeatureFlags;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/** 2.6: three benches. One takes things apart, one writes the enchantment you choose, one raises what you already have. */
public final class Runes {
	private Runes() { }
	public enum Kind { SALVAGE, ALTAR, ANVIL; public String id() { return switch (this) { case SALVAGE -> "salvage_bench"; case ALTAR -> "rune_altar"; default -> "master_anvil"; }; } }
	public static final Block[] BLOCKS = new Block[3];
	@SuppressWarnings("unchecked") public static final ScreenHandlerType<Smith>[] TYPES = new ScreenHandlerType[3];
	private static Item item(String n) { return Registries.ITEM.get(n.indexOf(':') < 0 ? Arachnophobia.id(n) : Identifier.of(n)); }
	private static String id(Item i) { Identifier q = Registries.ITEM.getId(i); return q.getNamespace().equals(Arachnophobia.ID) ? q.getPath() : q.toString(); }

	static void register() {
		AbstractBlock.Settings[] s = {AbstractBlock.Settings.create().mapColor(MapColor.IRON_GRAY).strength(3, 6).sounds(BlockSoundGroup.METAL).nonOpaque(), AbstractBlock.Settings.create().mapColor(MapColor.BLACK).strength(5, 1200).sounds(BlockSoundGroup.NETHERITE).nonOpaque().luminance(q -> 11), AbstractBlock.Settings.create().mapColor(MapColor.GOLD).strength(5, 1200).sounds(BlockSoundGroup.ANVIL).nonOpaque().luminance(q -> 5)};
		for (Kind k : Kind.values()) {
			BLOCKS[k.ordinal()] = Content.block(k.id(), q -> new Table(q, k), s[k.ordinal()]);
			TYPES[k.ordinal()] = Registry.register(Registries.SCREEN_HANDLER, Arachnophobia.id(k.id()), new ScreenHandlerType<>((id, inv) -> new Smith(k, id, inv, ScreenHandlerContext.EMPTY), FeatureFlags.VANILLA_FEATURES));
		}
		ServerLivingEntityEvents.AFTER_DAMAGE.register((t, source, base, taken, blocked) -> {
			if (blocked || taken <= 0 || busy || !(source.getAttacker() instanceof ServerPlayerEntity p) || t == p || source.getSource() != p && !(source.getSource() instanceof net.minecraft.entity.projectile.PersistentProjectileEntity)) return;
			ServerWorld w = p.getServerWorld(); ItemStack s2 = source.getSource() == p ? p.getMainHandStack() : source.getWeaponStack(); if (s2 == null || s2.isEmpty() || !s2.hasEnchantments()) return;
			busy = true;
			try {
				int giant = level(w, s2, "giant_slayer"), end = level(w, s2, "executioner"), storm = level(w, s2, "chain_storm");
				if (t.isAlive() && giant > 0 && t.getMaxHealth() >= 60) Arsenal.extra(w, t, p, Math.min(3f * giant, t.getMaxHealth() * .01f * giant));
				if (t.isAlive() && end > 0 && t.getHealth() < t.getMaxHealth() * .3f) { Arsenal.extra(w, t, p, Math.min(20, taken * .15f * end)); Fx.at(w, Fx.Kind.SLASH, Fx.BLOOD, Fx.middle(t), p.getRotationVec(1), 1 + t.getWidth() * .5, 8); }
				if (storm > 0 && w.random.nextInt(100) < 15 + storm * 10) { int n = 0; for (LivingEntity e : Arsenal.around(w, p, t.getPos(), 6)) if (e != t && n++ < 1 + storm) { Arsenal.extra(w, e, p, Math.min(12, 3 + taken * .3f)); Fx.at(w, Fx.Kind.BOLT, Fx.STORM, Fx.middle(t), Fx.middle(e), .5, 8); } if (n > 0) w.playSound(null, t.getBlockPos(), SoundEvents.ENTITY_LIGHTNING_BOLT_IMPACT, SoundCategory.PLAYERS, .4f, 1.9f); }
			} finally { busy = false; }
		});
		ServerLivingEntityEvents.AFTER_DEATH.register((dead, source) -> {
			if (!(source.getAttacker() instanceof ServerPlayerEntity p) || dead == p) return; int n = level(p.getServerWorld(), p.getMainHandStack(), "soul_harvest"); if (n == 0) return;
			p.heal(1.5f * n); p.addExperience(2 * n + (int) Math.min(20, dead.getMaxHealth() * .05f * n)); Fx.at(p.getServerWorld(), Fx.Kind.COMET, Fx.SOUL, Fx.middle(dead), Fx.middle(p), .6, 14);
		});
	}
	private static boolean busy;
	/** The level of one of our own enchantments on a thing. */
	static int level(ServerWorld w, ItemStack s, String name) { if (s == null || s.isEmpty() || !s.hasEnchantments()) return 0; for (var e : s.getEnchantments().getEnchantmentEntries()) if (e.getKey().matchesId(Arachnophobia.id(name))) return e.getIntValue(); return 0; }

	public static final class Table extends Block {
		private final Kind kind;
		private static final net.minecraft.util.shape.VoxelShape[] SHAPE = {createCuboidShape(0, 0, 0, 16, 15, 16), createCuboidShape(1, 0, 1, 15, 14, 15), createCuboidShape(0, 0, 0, 16, 15, 16)};
		Table(Settings s, Kind k) { super(s); kind = k; setDefaultState(getStateManager().getDefaultState().with(Properties.HORIZONTAL_FACING, Direction.NORTH)); }
		@Override protected void appendProperties(StateManager.Builder<Block, BlockState> b) { b.add(Properties.HORIZONTAL_FACING); }
		@Override public BlockState getPlacementState(ItemPlacementContext c) { return getDefaultState().with(Properties.HORIZONTAL_FACING, c.getHorizontalPlayerFacing().getOpposite()); }
		@Override protected net.minecraft.util.shape.VoxelShape getOutlineShape(BlockState s, net.minecraft.world.BlockView w, BlockPos p, net.minecraft.block.ShapeContext c) { return SHAPE[kind.ordinal()]; }
		@Override protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) { if (!world.isClient) player.openHandledScreen(new SimpleNamedScreenHandlerFactory((id, inv, p) -> new Smith(kind, id, inv, ScreenHandlerContext.create(world, pos)), Text.translatable(getTranslationKey()))); return ActionResult.SUCCESS; }
		@Override public void randomDisplayTick(BlockState s, World w, BlockPos p, net.minecraft.util.math.random.Random r) { if (kind == Kind.ALTAR) for (int i = 0; i < 2; i++) w.addParticle(ParticleTypes.ENCHANT, p.getX() + .5, p.getY() + 1.6, p.getZ() + .5, r.nextGaussian() * .8, -r.nextDouble(), r.nextGaussian() * .8); else if (kind == Kind.ANVIL && r.nextInt(5) == 0) w.addParticle(ParticleTypes.WAX_ON, p.getX() + r.nextDouble(), p.getY() + 1, p.getZ() + r.nextDouble(), 0, .03, 0); }
	}

	// ---- what a thing carries in its own data

	private static int data(ItemStack s, String k) { NbtComponent c = s.get(DataComponentTypes.CUSTOM_DATA); return c == null ? 0 : c.copyNbt().getInt(k); }
	private static void data(ItemStack s, java.util.function.Consumer<NbtCompound> f) { NbtCompound n = s.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT).copyNbt(); f.accept(n); s.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(n)); }
	public static int stage(ItemStack s) { return s == null ? 0 : data(s, "Stage"); }
	public static final int STAGES = 5;
	/** What each stage asks for: ores first, then what only the strong leave behind. */
	public static final String[][] TOLL = {{"moonsilver_ingot", "arachnite_ingot", "bloodstone", "venomite_ingot"}, {"prismite", "cinderite_ingot"}, {"voidsteel_ingot"}, {"lord_seal"}, {"fate_thread", "night_shard", "colossus_heart"}};
	public static final int[] MUCH = {6, 6, 4, 2, 1};
	public static boolean suit(ItemStack s) { var e = s.get(DataComponentTypes.EQUIPPABLE); return e != null && e.slot().isArmorSlot() && s.isDamageable(); }
	private static double base(ItemStack s) { double d = 0; for (var e : s.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT).modifiers()) if (e.attribute().equals(EntityAttributes.ATTACK_DAMAGE) && e.modifier().operation() == EntityAttributeModifier.Operation.ADD_VALUE && !e.modifier().id().getPath().startsWith("stage")) d += e.modifier().value(); return d; }
	/** Whether the anvil can raise it. */
	public static boolean stages(ItemStack s) { return !s.isEmpty() && s.isDamageable() && (suit(s) || base(s) > 1 || s.getItem() instanceof Armoury.Bow || s.getItem() instanceof Armoury.Crossbow); }
	/** Armour: +0.6 armour, +0.5 toughness, +1 health a piece and a stage. Weapons: +7% of their own damage a stage. */
	static ItemStack raise(ItemStack s, int to) {
		ItemStack r = s.copy(); AttributeModifiersComponent a = r.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT);
		if (suit(s)) { AttributeModifierSlot slot = AttributeModifierSlot.forEquipmentSlot(s.get(DataComponentTypes.EQUIPPABLE).slot()); a = put(put(put(a, EntityAttributes.ARMOR, .6 * to, slot), EntityAttributes.ARMOR_TOUGHNESS, .5 * to, slot), EntityAttributes.MAX_HEALTH, to, slot); }
		else if (base(s) > 1) a = put(a, EntityAttributes.ATTACK_DAMAGE, Math.round(base(s) * .07 * to * 10) / 10.0, AttributeModifierSlot.MAINHAND);
		r.set(DataComponentTypes.ATTRIBUTE_MODIFIERS, a); data(r, n -> n.putInt("Stage", to)); return r;
	}
	private static AttributeModifiersComponent put(AttributeModifiersComponent a, RegistryEntry<EntityAttribute> what, double v, AttributeModifierSlot slot) { return a.with(what, new EntityAttributeModifier(Arachnophobia.id("stage_" + slot.asString()), v, EntityAttributeModifier.Operation.ADD_VALUE), slot); }

	// ---- the anvil

	public record Work(ItemStack out, int levels, int uses) { }
	/** A third over the usual top level, ten at most; what has one level has one level. */
	public static int top(Enchantment e) { int m = e.getMaxLevel(); return m <= 1 ? m : Math.min(10, m + 3); }
	static Work work(ItemStack a, ItemStack b) {
		if (a.isEmpty() || b.isEmpty()) return null;
		if (stages(a) && stage(a) < STAGES) { int n = stage(a); for (String m : TOLL[n]) if (b.isOf(item(m)) && b.getCount() >= MUCH[n]) return new Work(raise(a, n + 1), 5 + n * 5, MUCH[n]); }
		if (Jewels.is(a)) {
			int n = Jewels.level(a); if (n < 3 && b.isOf(item(Jewels.TOLL[n]))) return b.getCount() < Jewels.MUCH[n] ? null : new Work(data1(a, "Level", n + 1), 8 + n * 7, Jewels.MUCH[n]);
			ItemStack both = Jewels.merge(a, b); return both == null ? null : new Work(both, 25, 1);
		}
		boolean book = b.isOf(Items.ENCHANTED_BOOK); ItemStack r = a.copy(); int cost = 0; boolean did = false;
		if (book || b.isOf(a.getItem()) && a.getMaxCount() == 1) {
			ItemEnchantmentsComponent.Builder m = new ItemEnchantmentsComponent.Builder(EnchantmentHelper.getEnchantments(a));
			for (var e : EnchantmentHelper.getEnchantments(b).getEnchantmentEntries()) {
				RegistryEntry<Enchantment> q = e.getKey(); if (!a.isOf(Items.ENCHANTED_BOOK) && !q.value().isAcceptableItem(a)) continue;
				int was = m.getLevel(q), add = e.getIntValue(), now = was == add ? Math.max(was, Math.min(top(q.value()), was + 1)) : Math.max(was, add); if (now == was) continue; m.set(q, now); cost += now * 2; did = true;
			}
			if (did) EnchantmentHelper.set(r, m.build());
			if (!book && a.isDamaged()) { r.setDamage(Math.max(0, a.getDamage() - (b.getMaxDamage() - b.getDamage()) - a.getMaxDamage() / 8)); cost += 2; did = true; }
			return did ? new Work(r, Math.clamp(cost, 1, 39), 1) : null;
		}
		if (a.isDamaged() && a.canRepairWith(b)) { int n = Math.min(b.getCount(), (a.getDamage() * 3 + a.getMaxDamage() - 1) / a.getMaxDamage()); r.setDamage(Math.max(0, a.getDamage() - n * ((a.getMaxDamage() + 2) / 3))); return new Work(r, n, n); }
		return null;
	}
	private static ItemStack data1(ItemStack s, String k, int v) { ItemStack r = s.copy(); data(r, n -> n.putInt(k, v)); return r; }

	// ---- the altar

	public record Choice(RegistryEntry<Enchantment> what, int now, int levels, int lapis) { }
	/** The same list on both sides: a button is a place in it. */
	public static List<Choice> choices(ItemStack s, DynamicRegistryManager r) {
		List<Choice> l = new ArrayList<>(); if (s.isEmpty() || s.getCount() > 1) return l; boolean book = s.isOf(Items.BOOK) || s.isOf(Items.ENCHANTED_BOOK); ItemEnchantmentsComponent has = EnchantmentHelper.getEnchantments(s);
		r.getOrThrow(RegistryKeys.ENCHANTMENT).streamEntries().sorted(Comparator.comparing(e -> e.registryKey().getValue().toString())).forEach(e -> {
			int now = has.getLevel(e), max = e.value().getMaxLevel(); if (now >= max || e.isIn(EnchantmentTags.CURSE) || !book && !e.value().isAcceptableItem(s) || e.isIn(EnchantmentTags.TREASURE) && now == 0) return;
			l.add(new Choice(e, now, Math.clamp((1 + e.value().getAnvilCost()) * (now + 1) + 1, 2, 30), 2 + now * 2));
		});
		return l;
	}

	// ---- taking apart

	/** What it was made of: the game's own recipes, then the plans of our benches. */
	static List<ItemStack> parts(ServerWorld w, ItemStack s) {
		String me = id(s.getItem()); Map<Item, Integer> m = new LinkedHashMap<>();
		if (me.startsWith("minecraft:netherite_")) { m.put(Items.NETHERITE_SCRAP, 3); m.put(Items.GOLD_INGOT, 3); m.put(Items.DIAMOND, 2); return list(m); }
		for (Works.Plan p : Works.PLANS) if (p.make().equals(me) && p.count() == 1) { for (String row : p.rows()) for (char c : row.toCharArray()) { String q = p.key().get(c); if (q != null && !q.startsWith("#")) m.merge(item(q), 1, Integer::sum); } return list(m); }
		for (Bench.Job j : Bench.JOBS) if (j.make().equals(me)) { j.need().forEach(q -> m.merge(q.getItem(), q.getCount(), Integer::sum)); return list(m); }
		for (RecipeEntry<?> e : w.getRecipeManager().values()) {
			if (!(e.value() instanceof CraftingRecipe c) || c.isIgnoredInRecipeBook()) continue; ItemStack out; try { out = c.craft(CraftingRecipeInput.EMPTY, w.getRegistryManager()); } catch (RuntimeException q) { continue; }
			if (!out.isOf(s.getItem()) || out.getCount() != 1) continue; m.clear(); boolean bad = false;
			for (Ingredient i : c.getIngredientPlacement().getIngredients()) { List<Item> of = new ArrayList<>(); i.getMatchingItems().forEach(q -> of.add(q.value())); if (of.isEmpty() || of.contains(s.getItem())) { bad = true; break; } m.merge(of.contains(Items.OAK_PLANKS) ? Items.OAK_PLANKS : of.getFirst(), 1, Integer::sum); }
			if (!bad && !m.isEmpty()) return list(m);
		}
		return List.of();
	}
	private static List<ItemStack> list(Map<Item, Integer> m) { List<ItemStack> l = new ArrayList<>(); m.forEach((i, n) -> { if (l.size() < 9) l.add(new ItemStack(i, Math.min(64, n))); }); return l; }
	/** From half to all but a tenth, by how worn it is; at least one of each thing that was there twice. */
	private static int back(int n, ItemStack s) { double whole = s.isDamageable() ? 1 - (double) s.getDamage() / s.getMaxDamage() : 1; return Math.max(n > 1 ? 1 : 0, (int) Math.round(n * (.5 + .4 * whole) - .05)); }

	/** Slots: 0 the thing, 1 what goes to it, then for the anvil one result and for the salvage bench nine pictures of what comes back. */
	public static final class Smith extends ScreenHandler {
		public final Kind kind; public final PlayerEntity who; private final ScreenHandlerContext at; public final int own; private final net.minecraft.screen.Property price = net.minecraft.screen.Property.create();
		private final CraftingResultInventory out = new CraftingResultInventory(); private final SimpleInventory shown = new SimpleInventory(9);
		private final Inventory in = new SimpleInventory(2) { @Override public void markDirty() { super.markDirty(); onContentChanged(this); } };
		Smith(Kind k, int id, PlayerInventory inv, ScreenHandlerContext at) {
			super(TYPES[k.ordinal()], id); kind = k; this.at = at; who = inv.player; boolean anvil = k == Kind.ANVIL;
			addSlot(new Slot(in, 0, anvil ? 62 : 17, anvil ? 62 : 32) { @Override public boolean canInsert(ItemStack s) { return k != Kind.SALVAGE || s.isDamageable() || Jewels.is(s); } @Override public int getMaxItemCount() { return 1; } });
			addSlot(new Slot(in, 1, anvil ? 116 : 17, anvil ? 62 : 74) { @Override public boolean canInsert(ItemStack s) { return k == Kind.ANVIL || (k == Kind.ALTAR ? s.isOf(Items.LAPIS_LAZULI) : s.isOf(Items.BOOK)); } });
			if (anvil) addSlot(new Slot(out, 0, 176, 62) {
				@Override public boolean canInsert(ItemStack s) { return false; }
				@Override public boolean canTakeItems(PlayerEntity p) { return p.isCreative() || p.experienceLevel >= price.get(); }
				@Override public void onTakeItem(PlayerEntity p, ItemStack s) { Work w = work(in.getStack(0), in.getStack(1)); if (w != null) { if (!p.isCreative()) p.addExperienceLevels(-w.levels); in.getStack(1).decrement(w.uses); in.setStack(0, ItemStack.EMPTY); in.markDirty(); ring(SoundEvents.BLOCK_ANVIL_USE, Fx.GOLD); } super.onTakeItem(p, s); }
			});
			if (k == Kind.SALVAGE) for (int i = 0; i < 9; i++) addSlot(new Slot(shown, i, 84 + i % 3 * 24, 30 + i / 3 * 24) { @Override public boolean canInsert(ItemStack s) { return false; } @Override public boolean canTakeItems(PlayerEntity p) { return false; } });
			own = slots.size(); addPlayerSlots(inv, 48, 142); addProperty(price);
		}
		public int price() { return price.get(); }
		public ItemStack thing() { return in.getStack(0); }
		private void ring(SoundEvent s, int color) { at.run((w, b) -> { w.playSound(null, b, s, SoundCategory.BLOCKS, 1, .9f + w.random.nextFloat() * .2f); if (w instanceof ServerWorld q) { Fx.at(q, Fx.Kind.RUNE, color, b.toCenterPos().add(0, .52, 0), 1.3, 22); Fx.at(q, Fx.Kind.BURST, color, b.toCenterPos().add(0, .9, 0), .9, 10); } }); }
		@Override public void onContentChanged(Inventory i) {
			super.onContentChanged(i); if (who.getWorld().isClient) return;
			if (kind == Kind.ANVIL) { Work w = work(in.getStack(0), in.getStack(1)); out.setStack(0, w == null ? ItemStack.EMPTY : w.out); price.set(w == null ? 0 : w.levels); }
			if (kind == Kind.SALVAGE && who instanceof ServerPlayerEntity p) { List<ItemStack> l = in.getStack(0).isEmpty() ? List.of() : parts(p.getServerWorld(), in.getStack(0)); for (int k = 0; k < 9; k++) { int n = k < l.size() ? back(l.get(k).getCount(), in.getStack(0)) : 0; shown.setStack(k, n > 0 ? l.get(k).copyWithCount(n) : ItemStack.EMPTY); } price.set(shown.isEmpty() ? 0 : 1); }
			sendContentUpdates();
		}
		@Override public boolean onButtonClick(PlayerEntity p, int n) {
			if (!(p instanceof ServerPlayerEntity sp)) return false; ItemStack s = in.getStack(0);
			if (kind == Kind.SALVAGE) {
				if (s.isEmpty() || shown.isEmpty()) return false; List<ItemStack> give = new ArrayList<>(); for (int i = 0; i < 9; i++) if (!shown.getStack(i).isEmpty()) give.add(shown.getStack(i).copy());
				ItemEnchantmentsComponent had = EnchantmentHelper.getEnchantments(s); if (!had.isEmpty() && in.getStack(1).isOf(Items.BOOK)) { in.getStack(1).decrement(1); ItemStack b = new ItemStack(Items.ENCHANTED_BOOK); EnchantmentHelper.set(b, had); give.add(b); }
				in.setStack(0, ItemStack.EMPTY); in.markDirty(); give.forEach(q -> p.getInventory().offerOrDrop(q)); ring(SoundEvents.BLOCK_GRINDSTONE_USE, Fx.BONE); return true;
			}
			if (kind != Kind.ALTAR) return false; List<Choice> l = choices(s, sp.getServerWorld().getRegistryManager()); if (n < 0 || n >= l.size()) return false; Choice c = l.get(n);
			if (!p.isCreative()) { if (p.experienceLevel < c.levels || in.getStack(1).getCount() < c.lapis) return false; p.addExperienceLevels(-c.levels); in.getStack(1).decrement(c.lapis); }
			ItemStack r = s.isOf(Items.BOOK) ? new ItemStack(Items.ENCHANTED_BOOK) : s.copy(); ItemEnchantmentsComponent.Builder m = new ItemEnchantmentsComponent.Builder(EnchantmentHelper.getEnchantments(s)); m.set(c.what, c.now + 1); EnchantmentHelper.set(r, m.build());
			in.setStack(0, r); in.markDirty(); ring(SoundEvents.BLOCK_ENCHANTMENT_TABLE_USE, Fx.VOID); return true;
		}
		@Override public boolean canUse(PlayerEntity p) { return canUse(at, p, BLOCKS[kind.ordinal()]); }
		@Override public void onClosed(PlayerEntity p) { super.onClosed(p); at.run((w, b) -> dropInventory(p, in)); }
		@Override public ItemStack quickMove(PlayerEntity p, int n) {
			Slot slot = slots.get(n); if (!slot.hasStack() || !slot.canTakeItems(p)) return ItemStack.EMPTY; ItemStack s = slot.getStack(), was = s.copy();
			if (n < own ? !insertItem(s, own, slots.size(), true) : !insertItem(s, 0, 2, false)) return ItemStack.EMPTY;
			if (s.isEmpty()) slot.setStack(ItemStack.EMPTY); else slot.markDirty(); if (s.getCount() == was.getCount()) return ItemStack.EMPTY; slot.onTakeItem(p, s); return was;
		}
		@Override public boolean canInsertIntoSlot(ItemStack s, Slot slot) { return slot.inventory != out && slot.inventory != shown && super.canInsertIntoSlot(s, slot); }
	}
}
