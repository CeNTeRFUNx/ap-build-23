package dev.center.arachnophobia;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ExperienceDroppingBlock;
import net.minecraft.block.MapColor;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.loot.context.LootWorldContext;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.intprovider.UniformIntProvider;
import net.minecraft.world.World;

/** Ores, ingots, charms, contracts, keys and the sealed chests they open. */
public final class Materials {
	private Materials() { }
	private static final Map<String, Item> ITEMS = new LinkedHashMap<>();
	public static final Map<String, Block> BLOCKS = new LinkedHashMap<>();
	public static Item get(String name) { return ITEMS.get(name); }

	private static void plain(Rarity r, String... names) { for (String n : names) ITEMS.put(n, Content.item(n, Item::new, new Item.Settings().rarity(r))); }
	private static void food(String n, int hunger, float sat, StatusEffectInstance with) {
		var f = new net.minecraft.component.type.FoodComponent.Builder().nutrition(hunger).saturationModifier(sat).build(); var s = new Item.Settings();
		if (with == null) s.food(f); else s.food(f, net.minecraft.component.type.ConsumableComponents.food().consumeEffect(new net.minecraft.item.consume.ApplyEffectsConsumeEffect(with, 1)).build()).useRemainder(net.minecraft.item.Items.BOWL).maxCount(16);
		ITEMS.put(n, Content.item(n, Item::new, s));
	}
	private static void ore(String name, MapColor c, float hard, int light, BlockSoundGroup s) { BLOCKS.put(name, Content.block(name, q -> new ExperienceDroppingBlock(UniformIntProvider.create(2, 6), q), AbstractBlock.Settings.create().mapColor(c).requiresTool().strength(hard, 5).sounds(s).luminance(q -> light))); }
	private static void bulk(String name, MapColor c, BlockSoundGroup s, int light) { BLOCKS.put(name, Content.block(name, Block::new, AbstractBlock.Settings.create().mapColor(c).requiresTool().strength(5, 8).sounds(s).luminance(q -> light))); }

	/** Tame a wild beast: what it eats is written in its description. */
	public static Item KEY, CONTRACT, SADDLE, WHISTLE;
	public static Block SEALED_CHEST;

	public enum Charm { SPIDER_EYE, WIDOW_HEART, SILK_RING, EMBER_CORE, PEARL_TEAR, BONE_IDOL, FOSSIL_SHELL, BLACK_STAR, SOUL_LANTERN, MOON_LOCKET; String id() { return "charm_" + name().toLowerCase(java.util.Locale.ROOT); } }

	static void register() {
		ore("moonsilver_ore", MapColor.DEEPSLATE_GRAY, 4, 0, BlockSoundGroup.DEEPSLATE); ore("deepslate_arachnite_ore", MapColor.DEEPSLATE_GRAY, 4.5f, 0, BlockSoundGroup.DEEPSLATE); ore("arachnite_ore", MapColor.TERRACOTTA_BLACK, 4, 0, BlockSoundGroup.DEEPSLATE);
		ore("bloodstone_ore", MapColor.PALE_YELLOW, 4, 3, BlockSoundGroup.BONE); ore("venomite_ore", MapColor.TERRACOTTA_GREEN, 4, 3, BlockSoundGroup.DEEPSLATE); ore("prismite_ore", MapColor.PURPLE, 4.5f, 6, BlockSoundGroup.AMETHYST_BLOCK); ore("cinderite_ore", MapColor.BLACK, 5, 5, BlockSoundGroup.NETHER_BRICKS); ore("voidsteel_ore", MapColor.PALE_YELLOW, 6, 4, BlockSoundGroup.STONE);
		bulk("moonsilver_block", MapColor.LIGHT_BLUE_GRAY, BlockSoundGroup.METAL, 0); bulk("arachnite_block", MapColor.PURPLE, BlockSoundGroup.NETHERITE, 0); bulk("bloodstone_block", MapColor.DARK_RED, BlockSoundGroup.AMETHYST_BLOCK, 5); bulk("venomite_block", MapColor.LICHEN_GREEN, BlockSoundGroup.METAL, 3); bulk("prismite_block", MapColor.CYAN, BlockSoundGroup.AMETHYST_BLOCK, 9); bulk("cinderite_block", MapColor.BROWN, BlockSoundGroup.NETHERITE, 6); bulk("voidsteel_block", MapColor.TERRACOTTA_PURPLE, BlockSoundGroup.NETHERITE, 4);
		Snuffed.register(); Clam.register();
		SEALED_CHEST = Content.block("sealed_chest", SealedChest::new, AbstractBlock.Settings.create().mapColor(MapColor.DARK_RED).strength(-1, 3600000).sounds(BlockSoundGroup.VAULT).nonOpaque().luminance(s -> s.get(SealedChest.OPEN) ? 0 : 8).dropsNothing());

		ore("heartite_ore", MapColor.BLACK, 12, 9, BlockSoundGroup.NETHERITE); bulk("heartite_block", MapColor.ORANGE, BlockSoundGroup.NETHERITE, 12); plain(Rarity.EPIC, "heartite");
		for (String n : new String[] {"cloud", "cloud_bricks"}) BLOCKS.put(n, Content.block(n, q -> new Block(q) { @Override public void onLandedUpon(net.minecraft.world.World w, net.minecraft.block.BlockState b, net.minecraft.util.math.BlockPos p, net.minecraft.entity.Entity e, float d) { if (!n.equals("cloud")) super.onLandedUpon(w, b, p, e, d); } }, AbstractBlock.Settings.create().mapColor(MapColor.WHITE).strength(n.equals("cloud") ? .3f : 1.5f, 6).sounds(n.equals("cloud") ? BlockSoundGroup.POWDER_SNOW : BlockSoundGroup.CALCITE).luminance(q -> n.equals("cloud") ? 4 : 0)));
		plain(Rarity.COMMON, "raw_moonsilver", "raw_arachnite", "raw_venomite", "raw_cinderite"); plain(Rarity.UNCOMMON, "raw_voidsteel", "moonsilver_ingot", "arachnite_ingot", "bloodstone", "venomite_ingot"); plain(Rarity.RARE, "prismite", "cinderite_ingot", "voidsteel_ingot");
		plain(Rarity.UNCOMMON, "old_gear"); plain(Rarity.RARE, "steam_core"); plain(Rarity.COMMON, "grave_cloth", "powder_hide", "great_feather", "antler"); plain(Rarity.UNCOMMON, "bear_pelt", "croc_hide", "ivory_tusk", "dino_scale", "ender_hide", "guardian_scale", "blaze_plate"); plain(Rarity.EPIC, "winter_antler", "king_scale", "tyrant_bone", "mega_tooth", "kraken_hide"); plain(Rarity.UNCOMMON, "shark_tooth", "blubber"); food("raw_tentacle", 2, .2f, null); food("grilled_tentacle", 7, .8f, null); food("fried_blubber", 6, 1.1f, null); food("sailor_stew", 11, 1f, new StatusEffectInstance(StatusEffects.DOLPHINS_GRACE, 600, 0));
		net.fabricmc.fabric.api.registry.FuelRegistryEvents.BUILD.register((b, c) -> b.add(ITEMS.get("blubber"), 2400)); plain(Rarity.UNCOMMON, "diver_brass", "plague_cloth", "puppet_porcelain", "royal_wax", "beast_pelt", "soul_dust", "grave_stone"); plain(Rarity.RARE, "bride_veil", "lich_ember", "butcher_steel"); plain(Rarity.EPIC, "mother_bone", "lord_seal"); plain(Rarity.RARE, "queen_amber", "mantis_blade", "scolo_plate", "serpent_scale", "moth_silk");
		for (Charm c : Charm.values()) ITEMS.put(c.id(), Content.item(c.id(), s -> new SpiderItems.Tipped(s), new Item.Settings().maxCount(1).rarity(c.ordinal() > 6 ? Rarity.EPIC : Rarity.RARE)));
		KEY = Content.item("lair_key", s -> new SpiderItems.Tipped(s), new Item.Settings().maxCount(16).rarity(Rarity.UNCOMMON)); ITEMS.put("lair_key", KEY);
		SADDLE = Content.item("beast_saddle", s -> new SpiderItems.Tipped(s), new Item.Settings().maxCount(1).rarity(Rarity.UNCOMMON)); ITEMS.put("beast_saddle", SADDLE);
		WHISTLE = Content.item("bone_whistle", Whistle::new, new Item.Settings().maxCount(1).rarity(Rarity.UNCOMMON)); ITEMS.put("bone_whistle", WHISTLE);
		CONTRACT = Content.item("contract", Contract::new, new Item.Settings().maxCount(1).rarity(Rarity.UNCOMMON)); ITEMS.put("contract", CONTRACT);

		ServerTickEvents.END_WORLD_TICK.register(w -> { if (w.getTime() % 20 == 0) for (ServerPlayerEntity p : w.getPlayers()) charms(p); });
		ServerLivingEntityEvents.AFTER_DEATH.register((dead, source) -> { if (source.getAttacker() instanceof ServerPlayerEntity p) Contract.count(p, dead.getType()); });
	}

	// ---- charms: carried anywhere in the inventory

	static boolean carries(PlayerEntity p, Charm c) { return p.getInventory().count(ITEMS.get(c.id())) > 0 || Jewels.has(p, ITEMS.get(c.id())); }
	private static void modify(ServerPlayerEntity p, RegistryEntry<EntityAttribute> what, String name, double v, EntityAttributeModifier.Operation op, boolean on) {
		EntityAttributeInstance a = p.getAttributeInstance(what); if (a == null) return;
		Identifier id = Arachnophobia.id(name); boolean has = a.hasModifier(id);
		if (on && !has) a.addTemporaryModifier(new EntityAttributeModifier(id, v, op)); else if (!on && has) { a.removeModifier(id); if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth()); }
	}
	private static void charms(ServerPlayerEntity p) {
		EntityAttributeModifier.Operation add = EntityAttributeModifier.Operation.ADD_VALUE, mul = EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE;
		modify(p, EntityAttributes.MAX_HEALTH, "charm_heart", 6, add, carries(p, Charm.WIDOW_HEART));
		modify(p, EntityAttributes.SAFE_FALL_DISTANCE, "charm_ring", 12, add, carries(p, Charm.SILK_RING));
		modify(p, EntityAttributes.ATTACK_DAMAGE, "charm_idol", .12, mul, carries(p, Charm.BONE_IDOL));
		modify(p, EntityAttributes.ARMOR, "charm_shell", 3, add, carries(p, Charm.FOSSIL_SHELL));
		modify(p, EntityAttributes.LUCK, "charm_star", 2, add, carries(p, Charm.BLACK_STAR)); modify(p, EntityAttributes.ATTACK_SPEED, "charm_star_speed", .08, mul, carries(p, Charm.BLACK_STAR));
		boolean night = p.getServerWorld().getLightLevel(p.getBlockPos()) < 5;
		modify(p, EntityAttributes.MOVEMENT_SPEED, "charm_locket", .10, mul, night && carries(p, Charm.MOON_LOCKET));
		if (carries(p, Charm.SPIDER_EYE)) p.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 260, 0, true, false, true));
		if (p.isOnFire() && carries(p, Charm.EMBER_CORE)) p.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 100, 0, true, false, true));
		if (p.isTouchingWater() && carries(p, Charm.PEARL_TEAR)) { p.addStatusEffect(new StatusEffectInstance(StatusEffects.WATER_BREATHING, 60, 0, true, false, true)); p.addStatusEffect(new StatusEffectInstance(StatusEffects.DOLPHINS_GRACE, 60, 0, true, false, true)); }
		if (carries(p, Charm.SOUL_LANTERN)) Fear.add(p, .006f);
	}

	// ---- loot without a chest

	static List<ItemStack> roll(ServerWorld w, String table, Vec3d at, ServerPlayerEntity p) {
		LootTable t = w.getServer().getReloadableRegistries().getLootTable(RegistryKey.of(RegistryKeys.LOOT_TABLE, Arachnophobia.id(table)));
		return t.generateLoot(new LootWorldContext.Builder(w).add(LootContextParameters.ORIGIN, at).luck(p.getLuck()).build(LootContextTypes.CHEST));
	}

	/** Beyond what its body gives: one prize for the victory and one for every piece that was broken off it, for everybody who came. */
	static void spoils(net.minecraft.entity.mob.MobEntity lord, ServerWorld w, net.minecraft.entity.damage.DamageSource s, String id, int broken, boolean great) {
		if (!(s.getAttacker() instanceof ServerPlayerEntity p)) return; int prizes = (1 + Integer.bitCount(broken)) * Lords.company(lord);
		for (int i = 0; i < prizes; i++) for (ItemStack k : spoil(w, i % (1 + Integer.bitCount(broken)) == 0 ? id : great ? "great" : "mini", p)) { var e = lord.dropStack(w, k, lord.getHeight() * .5f); if (e != null) { e.setGlowing(true); e.setInvulnerable(true); } }
		Fx.at(w, Fx.Kind.PILLAR, Fx.GOLD, lord.getPos(), great ? 1.6 : 1, 50);
	}

	public static List<ItemStack> spoil(ServerWorld w, String id, ServerPlayerEntity p) { return roll(w, "spoils/" + id, p.getPos(), p); }
	/** Opens once, for one key, and pays far better than an ordinary chest. */
	public static class SealedChest extends Block {
		public static final BooleanProperty OPEN = BooleanProperty.of("open");
		private static final net.minecraft.util.shape.VoxelShape SHAPE = createCuboidShape(1, 0, 1, 15, 14, 15);
		public SealedChest(Settings s) { super(s); setDefaultState(getStateManager().getDefaultState().with(OPEN, false)); }
		@Override protected void appendProperties(StateManager.Builder<Block, BlockState> b) { b.add(OPEN); }
		@Override protected net.minecraft.util.shape.VoxelShape getOutlineShape(BlockState s, net.minecraft.world.BlockView w, BlockPos p, net.minecraft.block.ShapeContext c) { return SHAPE; }
		@Override
		protected ActionResult onUseWithItem(ItemStack stack, BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
			if (state.get(OPEN)) return ActionResult.PASS;
			if (!stack.isOf(KEY)) { if (!world.isClient) { player.sendMessage(Text.translatable("message.arachnophobia_nightmare.sealed"), true); world.playSound(null, pos, SoundEvents.BLOCK_VAULT_INSERT_ITEM_FAIL, SoundCategory.BLOCKS, 1, 1); } return ActionResult.SUCCESS; }
			if (world instanceof ServerWorld w && player instanceof ServerPlayerEntity p) {
				stack.decrementUnlessCreative(1, player);
				w.setBlockState(pos, state.with(OPEN, true));
				Vec3d c = Vec3d.ofCenter(pos).add(0, .6, 0);
				for (ItemStack s : roll(w, "chests/sealed", c, p)) { net.minecraft.entity.ItemEntity e = new net.minecraft.entity.ItemEntity(w, c.x, c.y, c.z, s, w.random.nextGaussian() * .08, .32, w.random.nextGaussian() * .08); e.setToDefaultPickupDelay(); w.spawnEntity(e); }
				w.playSound(null, pos, SoundEvents.BLOCK_VAULT_OPEN_SHUTTER, SoundCategory.BLOCKS, 1.2f, .8f);
				w.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME, c.x, c.y, c.z, 50, .3, .3, .3, .06);
				net.minecraft.entity.ExperienceOrbEntity.spawn(w, c, 40);
			}
			return ActionResult.SUCCESS;
		}
	}

	// ---- contracts

	public static class Contract extends Item {
		private static final Map<EntityType<?>, Integer> JOBS = new HashMap<>();
		Contract(Settings s) { super(s); }
		/** Whom to hunt and how many; the harder the prey, the fewer. */
		private static void draw(ItemStack s, net.minecraft.util.math.random.Random r) {
			Kind[] k = {Kind.TARANTULA, Kind.WIDOW, Kind.JUMPER, Kind.WEAVER, Kind.STALKER, Kind.ALBINO, Kind.SPINE, Kind.LANTERN, Kind.BELLYMAW, Kind.STINGER, Kind.MANTIS, Kind.CENTIPEDE, Kind.HARVESTER, Kind.CRYSTAL, Kind.EMBER, Kind.NIGHTMARE, Kind.REAPER, Kind.EMPEROR, Kind.SKULLBACK};
			Kind who = k[r.nextInt(k.length)]; int need = who.boss ? 1 : who.health > 40 ? 4 + r.nextInt(3) : 7 + r.nextInt(6);
			NbtCompound n = new NbtCompound(); n.putString("who", Registries.ENTITY_TYPE.getId(Arachnophobia.type(who)).toString()); n.putInt("need", need); n.putInt("done", 0); n.putBoolean("boss", who.boss);
			s.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(n));
		}
		private static NbtCompound data(ItemStack s) { return s.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT).copyNbt(); }

		static void count(ServerPlayerEntity p, EntityType<?> dead) {
			String id = Registries.ENTITY_TYPE.getId(dead).toString();
			for (int i = 0; i < p.getInventory().size(); i++) {
				ItemStack s = p.getInventory().getStack(i); if (!s.isOf(CONTRACT)) continue;
				NbtCompound n = data(s); if (!n.getString("who").equals(id) || n.getInt("done") >= n.getInt("need")) continue;
				n.putInt("done", n.getInt("done") + 1); s.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(n));
				p.sendMessage(Text.translatable("message.arachnophobia_nightmare.contract", dead.getName(), n.getInt("done"), n.getInt("need")).formatted(Formatting.GOLD), true);
				if (n.getInt("done") >= n.getInt("need")) p.getServerWorld().playSound(null, p.getBlockPos(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.PLAYERS, .6f, 1);
				return;
			}
		}
		@Override
		public ActionResult use(World world, PlayerEntity user, Hand hand) {
			ItemStack s = user.getStackInHand(hand);
			if (!(world instanceof ServerWorld w) || !(user instanceof ServerPlayerEntity p)) return ActionResult.SUCCESS;
			NbtCompound n = data(s);
			if (!n.contains("who")) { draw(s, w.random); w.playSound(null, p.getBlockPos(), SoundEvents.ITEM_BOOK_PAGE_TURN, SoundCategory.PLAYERS, 1, 1); return ActionResult.SUCCESS; }
			if (n.getInt("done") < n.getInt("need")) return ActionResult.PASS;
			boolean boss = n.getBoolean("boss"); s.decrement(1);
			for (ItemStack r : roll(w, boss ? "chests/contract_boss" : "chests/contract", p.getPos(), p)) p.giveOrDropStack(r);
			p.addExperience(boss ? 160 : 60); w.playSound(null, p.getBlockPos(), SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 1, .8f);
			return ActionResult.SUCCESS;
		}
		@Override public boolean hasGlint(ItemStack s) { NbtCompound n = data(s); return n.contains("who") && n.getInt("done") >= n.getInt("need"); }
		@Override
		public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
			NbtCompound n = data(stack);
			if (!n.contains("who")) { tooltip.add(Text.translatable("item.arachnophobia_nightmare.contract.new").formatted(Formatting.GRAY)); return; }
			EntityType<?> t = Registries.ENTITY_TYPE.get(Identifier.of(n.getString("who")));
			tooltip.add(Text.translatable("item.arachnophobia_nightmare.contract.job", t.getName(), n.getInt("done"), n.getInt("need")).formatted(Formatting.RED));
			tooltip.add(Text.translatable(n.getInt("done") >= n.getInt("need") ? "item.arachnophobia_nightmare.contract.done" : "item.arachnophobia_nightmare.contract.carry").formatted(Formatting.GRAY));
		}
	}

	/** Calls every beast of yours that is within earshot. */
	public static class Whistle extends SpiderItems.Tipped {
		Whistle(Settings s) { super(s); }
		@Override
		public ActionResult use(World world, PlayerEntity user, Hand hand) {
			user.getItemCooldownManager().set(user.getStackInHand(hand), 60);
			if (!(world instanceof ServerWorld w)) return ActionResult.SUCCESS;
			w.playSound(null, user.getBlockPos(), SoundEvents.GOAT_HORN_SOUNDS.get(6).value(), SoundCategory.PLAYERS, .7f, 1.5f);
			for (Entity e : w.getOtherEntities(user, user.getBoundingBox().expand(96), e -> e instanceof Tamed t && user.getUuid().equals(t.owner()))) { ((Tamed) e).stay(false); if (e.squaredDistanceTo(user) > 36 && !e.hasPassengers()) e.requestTeleport(user.getX() + w.random.nextGaussian(), user.getY(), user.getZ() + w.random.nextGaussian()); }
			return ActionResult.SUCCESS;
		}
	}
}
