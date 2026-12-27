package dev.center.arachnophobia;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.resource.featuretoggle.FeatureFlags;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Rarity;

/** Six places for what is worn and not armour. Three things of one kingdom wake its favour. */
public final class Jewels {
	private Jewels() { }

	public enum Place { AMULET, CLOAK, BELT, RING, LIMB, CROWN, GLOVES }
	/** The places in the order of the panel. */
	public static final Place[] PANEL = {Place.AMULET, Place.CLOAK, Place.BELT, Place.RING, Place.RING, Place.LIMB, Place.CROWN, Place.GLOVES, Place.AMULET, Place.RING, Place.RING, Place.LIMB};
	/** Two columns beside the figure, and a row beneath it. */
	public static int slotX(int i) { return i < 3 ? 8 : i < 6 ? 80 : 8 + (i - 6) * 22; }
	public static int slotY(int i) { return i < 6 ? 20 + i % 3 * 22 : 90; }

	/** What an item changes in its wearer's numbers. */
	private record Mod(RegistryEntry<EntityAttribute> what, double v, boolean share) { }
	private static Mod add(RegistryEntry<EntityAttribute> a, double v) { return new Mod(a, v, false); }
	private static Mod mul(RegistryEntry<EntityAttribute> a, double v) { return new Mod(a, v, true); }

	public enum Jewel {
		ANT_RING(Place.RING, "formic", mul(EntityAttributes.BLOCK_BREAK_SPEED, .25)), ANT_BELT(Place.BELT, "formic", add(EntityAttributes.ARMOR, 2), add(EntityAttributes.ARMOR_TOUGHNESS, 2)), ANT_JAWS(Place.LIMB, "formic", mul(EntityAttributes.ATTACK_DAMAGE, .15), add(EntityAttributes.ATTACK_KNOCKBACK, .5)),
		MOTH_AMULET(Place.AMULET, "lunamoth", add(EntityAttributes.SAFE_FALL_DISTANCE, 8), mul(EntityAttributes.JUMP_STRENGTH, .22)), MOTH_CLOAK(Place.CLOAK, "lunamoth", mul(EntityAttributes.GRAVITY, -.18)), MOTH_RING(Place.RING, "lunamoth", add(EntityAttributes.LUCK, 1.5)),
		MANTIS_BLADES(Place.LIMB, "mantid", add(EntityAttributes.ENTITY_INTERACTION_RANGE, .6), mul(EntityAttributes.ATTACK_DAMAGE, .08)), MANTIS_CLOAK(Place.CLOAK, "mantid", add(EntityAttributes.SNEAKING_SPEED, .35)), MANTIS_RING(Place.RING, "mantid", mul(EntityAttributes.ATTACK_SPEED, .12)),
		SCOLO_BELT(Place.BELT, "scolo", mul(EntityAttributes.MOVEMENT_SPEED, .12), add(EntityAttributes.STEP_HEIGHT, .5)), SCOLO_LEGS(Place.LIMB, "scolo"), SCOLO_AMULET(Place.AMULET, "scolo", add(EntityAttributes.MAX_HEALTH, 4)),
		SNAKE_RING(Place.RING, "serpentine"), SNAKE_AMULET(Place.AMULET, "serpentine"), SNAKE_BELT(Place.BELT, "serpentine", add(EntityAttributes.KNOCKBACK_RESISTANCE, .35), mul(EntityAttributes.BURNING_TIME, -.5)),
		ANTLER_CROWN(Place.CROWN, "wild", add(EntityAttributes.MAX_HEALTH, 6), add(EntityAttributes.ARMOR, 2)), IVORY_CROWN(Place.CROWN, "wild", add(EntityAttributes.ARMOR, 5), add(EntityAttributes.ARMOR_TOUGHNESS, 3)), SAURIAN_CROWN(Place.CROWN, "wild", mul(EntityAttributes.ATTACK_DAMAGE, .20)),
		BEAR_GLOVES(Place.GLOVES, "wild", mul(EntityAttributes.ATTACK_DAMAGE, .12), add(EntityAttributes.ATTACK_KNOCKBACK, .8)), RAPTOR_GLOVES(Place.GLOVES, "wild", mul(EntityAttributes.ATTACK_SPEED, .20)), FEATHER_CLOAK(Place.CLOAK, "wild", mul(EntityAttributes.MOVEMENT_SPEED, .10), add(EntityAttributes.SAFE_FALL_DISTANCE, 12)),
		CROC_BELT(Place.BELT, "wild", add(EntityAttributes.ARMOR, 4), add(EntityAttributes.OXYGEN_BONUS, 4)), FANG_AMULET(Place.AMULET, "wild", mul(EntityAttributes.ATTACK_DAMAGE, .10), add(EntityAttributes.MAX_HEALTH, 2)), FROST_RING(Place.RING, "wild", add(EntityAttributes.ARMOR, 2), add(EntityAttributes.MAX_HEALTH, 2)), DINO_BRACERS(Place.LIMB, "wild", add(EntityAttributes.ARMOR, 3), mul(EntityAttributes.BLOCK_BREAK_SPEED, .20)),
		SHARK_AMULET(Place.AMULET, "sea", mul(EntityAttributes.ATTACK_DAMAGE, .12)), CORAL_CROWN(Place.CROWN, "sea", add(EntityAttributes.MAX_HEALTH, 4), add(EntityAttributes.OXYGEN_BONUS, 5)), MANTA_CLOAK(Place.CLOAK, "sea", add(EntityAttributes.WATER_MOVEMENT_EFFICIENCY, .6), mul(EntityAttributes.GRAVITY, -.10)),
		PEARL_RING(Place.RING, "sea", add(EntityAttributes.LUCK, 1), add(EntityAttributes.SUBMERGED_MINING_SPEED, .8)), MEGA_BELT(Place.BELT, "sea", add(EntityAttributes.ARMOR, 4), add(EntityAttributes.ARMOR_TOUGHNESS, 3)), KRAKEN_BRACERS(Place.LIMB, "sea", add(EntityAttributes.ENTITY_INTERACTION_RANGE, .8), mul(EntityAttributes.ATTACK_DAMAGE, .08)), SEAL_GLOVES(Place.GLOVES, "sea", add(EntityAttributes.ARMOR, 2), add(EntityAttributes.KNOCKBACK_RESISTANCE, .2)),
		LORD_CROWN(Place.CROWN, "lords", add(EntityAttributes.MAX_HEALTH, 10), mul(EntityAttributes.ATTACK_DAMAGE, .20), add(EntityAttributes.ARMOR, 4), mul(EntityAttributes.MOVEMENT_SPEED, .08), add(EntityAttributes.LUCK, 2)), HUNTER_EYE(Place.AMULET, "hunt", mul(EntityAttributes.ATTACK_DAMAGE, .10));
		public final Place place; public final String kin; private final Mod[] mods;
		Jewel(Place p, String kin, Mod... m) { place = p; this.kin = kin; mods = m; }
		public String id() { return "jewel_" + name().toLowerCase(java.util.Locale.ROOT); }
	}
	private static final Map<Jewel, Item> ITEMS = new EnumMap<>(Jewel.class);
	private static final Map<Item, Jewel> BACK = new java.util.IdentityHashMap<>();
	public static Item get(Jewel j) { return ITEMS.get(j); }
	/** The old charms have a place here as well. */
	private static Place place(ItemStack s) {
		Jewel j = BACK.get(s.getItem()); if (j != null) return j.place;
		for (Materials.Charm c : Materials.Charm.values()) if (s.isOf(Materials.get(c.id()))) return switch (c) { case SILK_RING, BLACK_STAR -> Place.RING; case FOSSIL_SHELL, SOUL_LANTERN, EMBER_CORE -> Place.BELT; case BONE_IDOL -> Place.LIMB; default -> Place.AMULET; };
		return null;
	}

	public static final AttachmentType<List<ItemStack>> WORN = AttachmentRegistry.create(Arachnophobia.id("jewels"), b -> b.persistent(ItemStack.OPTIONAL_CODEC.listOf()).copyOnDeath().syncWith(ItemStack.OPTIONAL_PACKET_CODEC.collect(PacketCodecs.toList()), AttachmentSyncPredicate.all()));
	public static ScreenHandlerType<Panel> PANEL_TYPE;

	public static List<ItemStack> worn(PlayerEntity p) { List<ItemStack> l = p.getAttached(WORN); return l == null ? List.of() : l; }
	static boolean has(PlayerEntity p, Item i) { for (ItemStack s : worn(p)) if (s.isOf(i)) return true; return false; }
	public static boolean has(PlayerEntity p, Jewel j) { return has(p, ITEMS.get(j)); }
	/** Three of a kin. */
	public static boolean favour(PlayerEntity p, String kin) { int n = 0; for (ItemStack s : worn(p)) { Jewel j = BACK.get(s.getItem()); if (j != null && j.kin.equals(kin)) n++; } return n >= 3; }

	static void register() {
		for (Jewel j : Jewel.values()) { Item i = Content.item(j.id(), s -> new Trinket(j, s), new Item.Settings().maxCount(1).rarity(j.place == Place.AMULET || j.place == Place.LIMB ? Rarity.EPIC : Rarity.RARE)); ITEMS.put(j, i); BACK.put(i, j); }
		PANEL_TYPE = Registry.register(Registries.SCREEN_HANDLER, Arachnophobia.id("jewels"), new ScreenHandlerType<>(Panel::new, FeatureFlags.VANILLA_FEATURES));
		ServerTickEvents.END_WORLD_TICK.register(w -> { if (w.getTime() % 10 == 0) for (ServerPlayerEntity p : w.getPlayers()) tick(w, p); });
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((e, source, amount) -> {
			if (!(e instanceof ServerPlayerEntity p) || source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY) || source.getAttacker() == null || worn(p).isEmpty()) return true;
			ServerWorld w = p.getServerWorld();
			if (has(p, Jewel.MOTH_CLOAK) && p.getRandom().nextInt(100) < 15) { w.spawnParticles(ParticleTypes.END_ROD, p.getX(), p.getBodyY(.5), p.getZ(), 16, .3, .6, .3, .05); w.playSound(null, p.getBlockPos(), SoundEvents.ENTITY_PHANTOM_FLAP, SoundCategory.PLAYERS, .8f, 1.6f); return false; }
			return true;
		});
		ServerLivingEntityEvents.AFTER_DAMAGE.register((t, source, base, taken, blocked) -> {
			if (!(source.getAttacker() instanceof ServerPlayerEntity p) || t == p || taken <= 0 || source.getSource() != p || worn(p).isEmpty()) return;
			ServerWorld w = p.getServerWorld();
			if (has(p, Jewel.SHARK_AMULET) && p.isTouchingWaterOrRain()) Arsenal.extra(w, t, p, 3);
			if (has(p, Jewel.SNAKE_RING)) t.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 80, 0), p);
			if (has(p, Jewel.SNAKE_AMULET)) p.heal(Math.min(3, taken * .08f));
			if (favour(p, "mantid") && t.getHealth() + taken >= t.getMaxHealth() - .5f) { Arsenal.extra(w, t, p, taken * .5f); Fx.at(w, Fx.Kind.SLASH, Fx.JADE, Fx.middle(t), p.getRotationVec(1), 1.2 + t.getWidth(), 9); }
		});
		ServerLivingEntityEvents.AFTER_DEATH.register((dead, source) -> {
			if (source.getAttacker() instanceof ServerPlayerEntity p && favour(p, "serpentine")) p.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 60, 1, true, false, true));
			if (dead instanceof ServerPlayerEntity p && !p.getServerWorld().getGameRules().getBoolean(net.minecraft.world.GameRules.KEEP_INVENTORY) && !worn(p).isEmpty()) { for (ItemStack s : worn(p)) if (!s.isEmpty()) p.dropItem(s.copy(), true, false); p.setAttached(WORN, List.of()); }
		});
		net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.registerGlobalReceiver(Net.Open.ID, (m, c) -> { if (m.what() == Net.Open.PACK) Satchel.open(c.player()); else if (m.what() >= Net.Open.SORT) Sorter.run(c.player(), m.what() - Net.Open.SORT); else if (m.what() == Net.Open.JEWELS && c.player().isAlive() && !c.player().isSpectator()) open(c.player()); });
	}
	public static void open(ServerPlayerEntity p) { p.openHandledScreen(new SimpleNamedScreenHandlerFactory((id, inv, who) -> new Panel(id, inv, new Case(p)), Text.translatable("container." + Arachnophobia.ID + ".jewels"))); }

	private static void set(ServerPlayerEntity p, String name, RegistryEntry<EntityAttribute> what, double v, boolean share, boolean on) {
		EntityAttributeInstance a = p.getAttributeInstance(what); if (a == null) return;
		net.minecraft.util.Identifier id = Arachnophobia.id(name); boolean is = a.hasModifier(id); if (on == is) return;
		if (on) a.addTemporaryModifier(new EntityAttributeModifier(id, v, share ? EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE : EntityAttributeModifier.Operation.ADD_VALUE)); else { a.removeModifier(id); if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth()); }
	}
	private static void give(ServerPlayerEntity p, RegistryEntry<StatusEffect> what, int ticks, int level) { p.addStatusEffect(new StatusEffectInstance(what, ticks, level, true, false, true)); }
	private static void tick(ServerWorld w, ServerPlayerEntity p) {
		for (Jewel j : Jewel.values()) { if (j.mods.length == 0) continue; boolean on = has(p, j); for (int i = 0; i < j.mods.length; i++) set(p, j.id() + "_" + i, j.mods[i].what, j.mods[i].v, j.mods[i].share, on); }
		if (worn(p).isEmpty()) return;
		boolean slow = w.getTime() % 40 == 0;
		if (has(p, Jewel.SCOLO_AMULET)) { p.removeStatusEffect(StatusEffects.POISON); p.removeStatusEffect(StatusEffects.SLOWNESS); }
		if (has(p, Jewel.MANTIS_CLOAK) && slow && p.isSneaking() && p.getVelocity().horizontalLengthSquared() < .003) give(p, StatusEffects.INVISIBILITY, 50, 0);
		if (has(p, Jewel.MOTH_AMULET) && slow) Fear.add(p, .008f);
		if (!slow) return;
		if (favour(p, "formic")) { give(p, StatusEffects.STRENGTH, 60, 0); if (p.getHungerManager().isNotFull() && w.getTime() % 200 == 0) p.getHungerManager().add(1, .4f); }
		if (favour(p, "wild")) { give(p, StatusEffects.SPEED, 60, 0); give(p, StatusEffects.STRENGTH, 60, 0); if (w.getTime() % 80 == 0 && p.getHealth() < p.getMaxHealth()) p.heal(1); }
		if (favour(p, "sea")) { give(p, StatusEffects.WATER_BREATHING, 100, 0); if (p.isTouchingWater()) give(p, StatusEffects.DOLPHINS_GRACE, 60, 0); if (p.isTouchingWaterOrRain() && w.getTime() % 80 == 0 && p.getHealth() < p.getMaxHealth()) p.heal(2); }
		if (favour(p, "lunamoth")) { if (w.getLightLevel(p.getBlockPos()) < 6) give(p, StatusEffects.NIGHT_VISION, 260, 0); if (w.getTime() % 80 == 0 && p.getHealth() < p.getMaxHealth()) p.heal(1); }
		if (favour(p, "scolo") && p.getHealth() < p.getMaxHealth() * .5f) { give(p, StatusEffects.SPEED, 60, 2); give(p, StatusEffects.RESISTANCE, 60, 0); }
	}

	private static final class Trinket extends Item {
		private final Jewel j;
		Trinket(Jewel j, Settings s) { super(s); this.j = j; }
		@Override public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> t, TooltipType type) {
			t.add(Text.translatable("place." + Arachnophobia.ID + "." + j.place.name().toLowerCase(java.util.Locale.ROOT)).formatted(Formatting.DARK_AQUA)); t.add(Text.translatable("item." + Arachnophobia.ID + "." + j.id() + ".tip").formatted(Formatting.GRAY)); t.add(Text.translatable("favour." + Arachnophobia.ID + "." + j.kin).formatted(Formatting.GOLD));
		}
		/** Straight from the hand onto the body. */
		@Override public net.minecraft.util.ActionResult use(net.minecraft.world.World world, PlayerEntity user, net.minecraft.util.Hand hand) {
			if (!(user instanceof ServerPlayerEntity p)) return net.minecraft.util.ActionResult.SUCCESS;
			Case c = new Case(p); ItemStack s = p.getStackInHand(hand);
			for (int i = 0; i < PANEL.length; i++) if (PANEL[i] == j.place && c.getStack(i).isEmpty()) { c.setStack(i, s.split(1)); c.markDirty(); p.getServerWorld().playSound(null, p.getBlockPos(), SoundEvents.ITEM_ARMOR_EQUIP_CHAIN.value(), SoundCategory.PLAYERS, 1, 1.4f); return net.minecraft.util.ActionResult.SUCCESS; }
			open(p); return net.minecraft.util.ActionResult.SUCCESS;
		}
	}

	/** The six places of one player; every change goes straight into his data. */
	private static final class Case extends SimpleInventory {
		private final ServerPlayerEntity p;
		Case(ServerPlayerEntity p) { super(PANEL.length); this.p = p; List<ItemStack> l = worn(p); for (int i = 0; i < l.size() && i < PANEL.length; i++) heldStacks.set(i, l.get(i).copy()); }
		@Override public void markDirty() { super.markDirty(); List<ItemStack> l = new ArrayList<>(); for (ItemStack s : heldStacks) l.add(s.copy()); p.setAttached(WORN, List.copyOf(l)); }
	}

	public static final class Panel extends ScreenHandler {
		private final net.minecraft.inventory.Inventory box;
		Panel(int id, PlayerInventory inv) { this(id, inv, new SimpleInventory(PANEL.length)); }
		Panel(int id, PlayerInventory inv, net.minecraft.inventory.Inventory box) {
			super(PANEL_TYPE, id); this.box = box;
			for (int i = 0; i < PANEL.length; i++) { Place place = PANEL[i]; addSlot(new Slot(box, i, slotX(i), slotY(i)) { @Override public boolean canInsert(ItemStack s) { return place(s) == place; } @Override public int getMaxItemCount() { return 1; } }); }
			addPlayerSlots(inv, 8, 128);
		}
		@Override public boolean canUse(PlayerEntity p) { return box.canPlayerUse(p); }
		@Override public ItemStack quickMove(PlayerEntity p, int n) {
			Slot slot = slots.get(n); if (!slot.hasStack()) return ItemStack.EMPTY; ItemStack s = slot.getStack(), was = s.copy(); int k = PANEL.length;
			if (n < k ? !insertItem(s, k, slots.size(), true) : !insertItem(s, 0, k, false)) return ItemStack.EMPTY;
			if (s.isEmpty()) slot.setStack(ItemStack.EMPTY); else slot.markDirty(); return was;
		}
	}
	/** Mobs notice such a one from half the distance. */
	public static boolean soft(LivingEntity e) { return e instanceof PlayerEntity p && has(p, Jewel.MANTIS_CLOAK); }
}
