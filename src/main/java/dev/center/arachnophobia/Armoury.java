package dev.center.arachnophobia;

import java.util.ArrayList;
import java.util.List;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.component.type.ConsumableComponents;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.BowItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.ShieldItem;
import net.minecraft.item.ShovelItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.item.consume.ApplyEffectsConsumeEffect;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Rarity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** 2.6: bows and crossbows that are drawn, shields that answer, quick tools, apples. */
public final class Armoury {
	private Armoury() { }

	public enum Shot { LONG(1.7, 0, 0), TWIN(.8, 1, 6), STAR(1.25, 0, 0), SIEGE(2.1, 0, 0), HIVE(.75, 2, 7), EMBER(1.2, 0, 0); final double power; final int more; final float fan; Shot(double p, int n, float f) { power = p; more = n; fan = f; } }
	private static void tip(Item i, List<Text> t) { t.add(Text.translatable(i.getTranslationKey() + ".tip").formatted(Formatting.GRAY)); }
	private static ProjectileEntity strong(ProjectileEntity e, Shot s, ItemStack by) { if (e instanceof PersistentProjectileEntity a) a.setDamage(a.getDamage() * s.power * (1 + .1 * Runes.stage(by))); return e; }
	/** The arrows beside the first one cost nothing and cannot be picked up. */
	private static void fan(LivingEntity who, ProjectileEntity first, Shot s, ItemStack by, float speed, java.util.function.Supplier<ProjectileEntity> make) {
		if (!(who.getWorld() instanceof ServerWorld w) || !(first instanceof PersistentProjectileEntity)) return;
		for (int i = 0; i < s.more; i++) { ProjectileEntity e = make.get(); if (e instanceof PersistentProjectileEntity a) a.pickupType = PersistentProjectileEntity.PickupPermission.DISALLOWED; e.setVelocity(who, who.getPitch(), who.getYaw() + s.fan * (i % 2 == 0 ? 1 : -1) * (1 + i / 2), 0, speed, 1); w.spawnEntity(e); }
	}
	public static final class Bow extends BowItem {
		public final Shot kind;
		Bow(Shot k, Settings s) { super(s); kind = k; }
		@Override protected ProjectileEntity createArrowEntity(World w, LivingEntity who, ItemStack bow, ItemStack arrow, boolean crit) { return strong(super.createArrowEntity(w, who, bow, arrow, crit), kind, bow); }
		@Override protected void shoot(LivingEntity who, ProjectileEntity e, int index, float speed, float spread, float yaw, LivingEntity target) { super.shoot(who, e, index, speed, spread, yaw, target); ItemStack bow = who.getActiveItem().copy(); if (index == 0) fan(who, e, kind, bow, speed, () -> createArrowEntity(who.getWorld(), who, bow, new ItemStack(Items.ARROW), false)); }
		@Override public void appendTooltip(ItemStack s, TooltipContext c, List<Text> t, TooltipType type) { tip(this, t); }
	}
	public static final class Crossbow extends CrossbowItem {
		public final Shot kind;
		Crossbow(Shot k, Settings s) { super(s); kind = k; }
		/** The game draws the loading of its own crossbow only; held as a bow, ours is seen too. */
		@Override public net.minecraft.item.consume.UseAction getUseAction(ItemStack s) { return net.minecraft.item.consume.UseAction.BOW; }
		@Override protected ProjectileEntity createArrowEntity(World w, LivingEntity who, ItemStack bow, ItemStack arrow, boolean crit) { return strong(super.createArrowEntity(w, who, bow, arrow, crit), kind, bow); }
		@Override protected void shoot(LivingEntity who, ProjectileEntity e, int index, float speed, float spread, float yaw, LivingEntity target) { super.shoot(who, e, index, speed, spread, yaw, target); ItemStack bow = (who.getMainHandStack().getItem() == this ? who.getMainHandStack() : who.getOffHandStack()).copy(); if (index == 0 && !bow.isEmpty()) fan(who, e, kind, bow, speed, () -> createArrowEntity(who.getWorld(), who, bow, new ItemStack(Items.ARROW), true)); }
		@Override public void appendTooltip(ItemStack s, TooltipContext c, List<Text> t, TooltipType type) { super.appendTooltip(s, c, t, type); tip(this, t); }
	}

	public enum Guard { TOWER, THORN, FROST, SUN }
	public static final class Shield extends ShieldItem {
		public final Guard kind;
		Shield(Guard k, Settings s) { super(s); kind = k; }
		@Override public void appendTooltip(ItemStack s, TooltipContext c, List<Text> t, TooltipType type) { tip(this, t); }
	}
	private static final java.util.Map<java.util.UUID, Integer> CAUGHT = new java.util.HashMap<>();
	private static void answer(ServerWorld w, ServerPlayerEntity p, Shield shield, ItemStack s, LivingEntity by, float amount) {
		s.damage(1 + MathHelper.floor(amount / 4), p, p.getActiveHand() == net.minecraft.util.Hand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
		if (by == null || by.squaredDistanceTo(p) > 100 || !Arsenal.foe(p).test(by)) return; Vec3d c = Fx.middle(by);
		switch (shield.kind) {
			case TOWER -> { by.takeKnockback(1.5, p.getX() - by.getX(), p.getZ() - by.getZ()); by.velocityModified = true; Fx.at(w, Fx.Kind.RING, Fx.GOLD, p.getPos().add(0, 1, 0).add(Arsenal.flat(p)), 1.6, 8); }
			case THORN -> { Arsenal.extra(w, by, p, Math.min(14, amount * .4f)); Fx.at(w, Fx.Kind.CLAWS, Fx.VENOM, c, p.getRotationVec(1), by.getWidth() + .8, 8); }
			case FROST -> { Arsenal.give(by, StatusEffects.SLOWNESS, 60, 3, p); by.setFrozenTicks(Math.max(by.getFrozenTicks(), 240)); Fx.at(w, Fx.Kind.SHARDS, Fx.ICE, c, 1 + by.getWidth(), 12); }
			case SUN -> {
				int n = CAUGHT.merge(p.getUuid(), 1, Integer::sum); if (n < 5) { Fx.at(w, Fx.Kind.BURST, Fx.GOLD, p.getEyePos().add(p.getRotationVec(1)), .4 + n * .2, 6); return; } CAUGHT.remove(p.getUuid());
				Fx.at(w, Fx.Kind.PILLAR, Fx.GOLD, p.getPos(), 2.2, 16); Fx.at(w, Fx.Kind.RING, Fx.GOLD, p.getPos().add(0, .2, 0), 6, 14); w.playSound(null, p.getBlockPos(), SoundEvents.BLOCK_BEACON_POWER_SELECT, SoundCategory.PLAYERS, 1.2f, 1.3f);
				for (LivingEntity e : Arsenal.around(w, p, p.getPos(), 6)) { Arsenal.extra(w, e, p, 12); e.setOnFireFor(4); e.takeKnockback(1, p.getX() - e.getX(), p.getZ() - e.getZ()); }
			}
		}
	}

	private static final ToolMaterial QUICK = new ToolMaterial(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 1900, 17, 3, 20, ItemTags.DIAMOND_TOOL_MATERIALS), SOLID = new ToolMaterial(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 2200, 9, 3, 16, ItemTags.DIAMOND_TOOL_MATERIALS);
	private static final class Pick extends PickaxeItem { Pick(ToolMaterial m, Settings s) { super(m, 1, -2.8f, s); } @Override public void appendTooltip(ItemStack s, TooltipContext c, List<Text> t, TooltipType type) { tip(this, t); } }
	private static final class Axe extends AxeItem { Axe(ToolMaterial m, Settings s) { super(m, 5, -2.9f, s); } @Override public void appendTooltip(ItemStack s, TooltipContext c, List<Text> t, TooltipType type) { tip(this, t); } }
	private static final class Spade extends ShovelItem { Spade(ToolMaterial m, Settings s) { super(m, 1.5f, -3, s); } @Override public void appendTooltip(ItemStack s, TooltipContext c, List<Text> t, TooltipType type) { tip(this, t); } }

	private static StatusEffectInstance fx(RegistryEntry<StatusEffect> e, int seconds, int level) { return new StatusEffectInstance(e, seconds * 20, level); }
	/** An apple is eaten on a full stomach; the rest is food. */
	private static void food(String name, int fill, float rich, Rarity r, boolean always, StatusEffectInstance... does) {
		var b = ConsumableComponents.food(); if (does.length > 0) b.consumeEffect(new ApplyEffectsConsumeEffect(List.of(does)));
		var f = new FoodComponent.Builder().nutrition(fill).saturationModifier(rich); if (always) f.alwaysEdible();
		Content.item(name, SpiderItems.Tipped::new, new Item.Settings().rarity(r).food(f.build(), b.build()));
	}

	static void register() {
		Content.item("bone_longbow", s -> new Bow(Shot.LONG, s), new Item.Settings().maxDamage(900).enchantable(14).repairable(Items.BONE).rarity(Rarity.UNCOMMON)); Content.item("twin_bow", s -> new Bow(Shot.TWIN, s), new Item.Settings().maxDamage(1100).enchantable(18).repairable(Items.GOLD_INGOT).rarity(Rarity.RARE)); Content.item("star_bow", s -> new Bow(Shot.STAR, s), new Item.Settings().maxDamage(1600).enchantable(24).repairable(Items.DIAMOND).rarity(Rarity.EPIC));
		Content.item("siege_crossbow", s -> new Crossbow(Shot.SIEGE, s), new Item.Settings().maxDamage(1000).enchantable(10).repairable(Items.IRON_INGOT).rarity(Rarity.UNCOMMON)); Content.item("hive_crossbow", s -> new Crossbow(Shot.HIVE, s), new Item.Settings().maxDamage(1100).enchantable(16).repairable(Items.GOLD_INGOT).rarity(Rarity.RARE)); Content.item("ember_crossbow", s -> new Crossbow(Shot.EMBER, s), new Item.Settings().maxDamage(1500).enchantable(14).repairable(Items.BLAZE_ROD).rarity(Rarity.EPIC));
		String[] sh = {"tower_shield", "thorn_shield", "frost_shield", "sun_shield"}; int[] uses = {900, 700, 800, 1200}; Item[] mend = {Items.IRON_INGOT, Items.BONE, Items.PACKED_ICE, Items.GOLD_INGOT};
		for (int i = 0; i < 4; i++) { Guard g = Guard.values()[i]; Content.item(sh[i], s -> new Shield(g, s), new Item.Settings().maxDamage(uses[i]).enchantable(10).repairable(mend[i]).equippableUnswappable(EquipmentSlot.OFFHAND).rarity(i == 3 ? Rarity.EPIC : Rarity.RARE)); }
		Content.item("core_pick", s -> new Pick(new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 4200, 12, 5, 18, ItemTags.NETHERITE_TOOL_MATERIALS), s), new Item.Settings().rarity(Rarity.EPIC).fireproof()); Content.item("twin_pick", s -> new Pick(SOLID, s), new Item.Settings().rarity(Rarity.UNCOMMON)); Content.item("luck_pick", s -> new Pick(SOLID, s), new Item.Settings().rarity(Rarity.RARE)); Content.item("swift_axe", s -> new Axe(QUICK, s), new Item.Settings().rarity(Rarity.RARE)); Content.item("quarry_spade", s -> new Spade(SOLID, s), new Item.Settings().rarity(Rarity.RARE));
		food("moon_apple", 4, 1.2f, Rarity.RARE, true, fx(StatusEffects.NIGHT_VISION, 300, 0), fx(StatusEffects.SPEED, 120, 1)); food("blood_apple", 4, 1.2f, Rarity.RARE, true, fx(StatusEffects.REGENERATION, 12, 2), fx(StatusEffects.ABSORPTION, 120, 1)); food("ember_apple", 4, 1.2f, Rarity.RARE, true, fx(StatusEffects.FIRE_RESISTANCE, 300, 0), fx(StatusEffects.STRENGTH, 120, 1));
		food("frost_apple", 4, 1.2f, Rarity.RARE, true, fx(StatusEffects.RESISTANCE, 90, 1)); food("void_apple", 4, 1.2f, Rarity.EPIC, true, fx(StatusEffects.INVISIBILITY, 120, 0), fx(StatusEffects.SLOW_FALLING, 120, 0), fx(StatusEffects.JUMP_BOOST, 120, 2)); food("titan_apple", 8, 2, Rarity.EPIC, true, fx(StatusEffects.ABSORPTION, 240, 4), fx(StatusEffects.REGENERATION, 20, 2), fx(StatusEffects.STRENGTH, 240, 2), fx(StatusEffects.RESISTANCE, 240, 1));
		food("hunter_pie", 12, 1, Rarity.COMMON, false, fx(StatusEffects.SPEED, 60, 0)); food("dragon_soup", 14, 1.2f, Rarity.UNCOMMON, false, fx(StatusEffects.FIRE_RESISTANCE, 120, 0), fx(StatusEffects.STRENGTH, 60, 0)); food("honey_cake", 7, .9f, Rarity.COMMON, false, fx(StatusEffects.REGENERATION, 6, 0)); food("miner_ration", 10, 1, Rarity.COMMON, false, fx(StatusEffects.HASTE, 180, 0));

		ServerLivingEntityEvents.ALLOW_DAMAGE.register((e, source, amount) -> {
			if (e instanceof ServerPlayerEntity p && amount > 0 && p.isBlocking() && p.getActiveItem().getItem() instanceof Shield s && p.blockedByShield(source)) answer(p.getServerWorld(), p, s, p.getActiveItem(), source.getAttacker() instanceof LivingEntity by ? by : null, amount); return true;
		});
		ServerLivingEntityEvents.AFTER_DAMAGE.register((t, source, base, taken, blocked) -> {
			if (blocked || !(source.getSource() instanceof PersistentProjectileEntity a) || !(source.getAttacker() instanceof LivingEntity by) || !(t.getWorld() instanceof ServerWorld w)) return; ItemStack s = a.getWeaponStack(); if (s == null) return;
			Shot k = s.getItem() instanceof Bow b ? b.kind : s.getItem() instanceof Crossbow c ? c.kind : null; if (k == null) return; Vec3d c = Fx.middle(t);
			switch (k) {
				case STAR -> { int n = 0; w.playSound(null, t.getBlockPos(), SoundEvents.BLOCK_AMETHYST_CLUSTER_BREAK, SoundCategory.PLAYERS, 1, .7f); Fx.at(w, Fx.Kind.BURST, Fx.PRISM, c, 1.6, 10); for (LivingEntity e : Arsenal.around(w, by, t.getPos(), 7)) if (e != t && n++ < 3) { Arsenal.extra(w, e, by, taken * .4f); Fx.at(w, Fx.Kind.BOLT, Fx.STORM, c, Fx.middle(e), .5, 9); } }
				case TWIN -> t.timeUntilRegen = 0; // the second arrow counts too
				case HIVE -> { Arsenal.give(t, StatusEffects.POISON, 80, 1, by); t.timeUntilRegen = 0; }
				case EMBER -> { t.setOnFireFor(6); Fx.at(w, Fx.Kind.BURST, Fx.CINDER, c, 2.2, 12); w.playSound(null, t.getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.PLAYERS, .6f, 1.5f); for (LivingEntity e : Arsenal.around(w, by, t.getPos(), 3)) if (e != t) { Arsenal.extra(w, e, by, taken * .5f); e.setOnFireFor(3); } }
				case SIEGE -> { t.takeKnockback(.9, by.getX() - t.getX(), by.getZ() - t.getZ()); Arsenal.give(t, StatusEffects.SLOWNESS, 30, 2, by); }
				default -> { }
			}
		});
		PlayerBlockBreakEvents.AFTER.register((w, p, at, s, be) -> { if (w instanceof ServerWorld q && p instanceof ServerPlayerEntity sp && !sp.isCreative()) after(q, sp, at, s, sp.getMainHandStack()); });
	}

	/** What the tool does with the drops: they are in the world one tick later. */
	private static void after(ServerWorld w, ServerPlayerEntity p, BlockPos at, BlockState s, ItemStack tool) {
		boolean ore = s.isIn(net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags.ORES);
		if (ore && tool.isOf(net.minecraft.registry.Registries.ITEM.get(Arachnophobia.id("luck_pick"))) && tool.isSuitableFor(s) && w.random.nextFloat() < .45f) { List<ItemStack> d = Block.getDroppedStacks(s, w, at, null, p, tool); if (d.stream().noneMatch(q -> q.isOf(s.getBlock().asItem()))) { d.forEach(q -> Block.dropStack(w, at, q)); w.spawnParticles(net.minecraft.particle.ParticleTypes.HAPPY_VILLAGER, at.getX() + .5, at.getY() + .5, at.getZ() + .5, 8, .4, .4, .4, 0); } }
		int magnet = Runes.level(w, tool, "magnet"), melt = Runes.level(w, tool, "smelter"); if (magnet == 0 && melt == 0) return;
		Arsenal.later(t -> {
			if (t < 1) return true;
			for (ItemEntity e : new ArrayList<>(w.getEntitiesByClass(ItemEntity.class, new net.minecraft.util.math.Box(at).expand(.8), q -> q.getItemAge() < 4))) {
				if (melt > 0) { var in = new net.minecraft.recipe.input.SingleStackRecipeInput(e.getStack()); w.getRecipeManager().getFirstMatch(net.minecraft.recipe.RecipeType.SMELTING, in, w).ifPresent(r -> { ItemStack o = r.value().craft(in, w.getRegistryManager()); if (o.isEmpty()) return; o.setCount(Math.min(o.getMaxCount(), o.getCount() * e.getStack().getCount())); e.setStack(o); w.spawnParticles(net.minecraft.particle.ParticleTypes.FLAME, e.getX(), e.getY() + .2, e.getZ(), 5, .1, .1, .1, .01); }); }
				if (magnet > 0 && p.isAlive()) { e.setPosition(p.getX(), p.getY() + .3, p.getZ()); e.resetPickupDelay(); }
			}
			return false;
		});
	}
}
