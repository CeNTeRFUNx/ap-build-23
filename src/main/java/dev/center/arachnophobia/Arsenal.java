package dev.center.arachnophobia;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Block;
import net.minecraft.entity.AreaEffectCloudEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.EntityTypeTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Rarity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

/** Seven ores and what is forged from them. Every weapon has a habit of its own on the hit and a power on the right button. */
public final class Arsenal {
	private Arsenal() { }

	/** Seven materials: name, durability, speed, bonus damage, enchantability. */
	public enum Ore {
		MOONSILVER("moon", 1100, 8, 3, 22), ARACHNITE("arachnite", 1300, 8, 3.2f, 14), BLOODSTONE("blood", 1200, 7.5f, 3.6f, 18), VENOMITE("venom", 1000, 8.5f, 3, 16), PRISMITE("prism", 1500, 11, 3.8f, 26), CINDERITE("cinder", 2000, 8.5f, 4.2f, 10), VOIDSTEEL("void", 2600, 10, 5, 18),
		/** what the five kingdoms forge */ FORMIC("formic", 2200, 9, 4.4f, 14), JADE("mantid", 1900, 9, 4.2f, 24), SCOLO("scolo", 2100, 9, 4.4f, 12), SERPENT("serpentine", 1900, 9, 4, 22), MOTH("lunamoth", 1700, 9, 3.6f, 30),
		/** what beasts and monsters leave */ TYRANT("tyrant", 2800, 9, 6, 14), WINTER("winter", 2600, 9, 5.4f, 20), NILE("nile", 2600, 9, 5.4f, 18), RAPTOR("raptor", 1600, 9, 4, 18), IVORY("ivory", 2000, 8, 4.6f, 10), POWDER("powder", 1100, 8, 3.6f, 12), ENDER("ender", 1700, 9, 4.4f, 26), BLAZE("blaze", 1600, 9, 4.2f, 20), GUARDIAN("guardian", 1700, 9, 4.2f, 14), /** the deep */ SHARK("shark", 1500, 9, 4, 14), MEGA("mega", 2900, 9, 6.2f, 14), KRAKEN("kraken", 2700, 9, 5.6f, 22), /** the Black Banner */ BANNER("banner", 2400, 9, 5.2f, 16), /** of all the lords at once */ LORD("lord", 4200, 10, 7, 26), /** the last two */ FATE("fate", 4600, 10, 9, 28), NIGHT("night", 5200, 11, 10, 22);
		public final String set; public final ToolMaterial tool; public final TagKey<Item> repair;
		Ore(String set, int uses, float speed, float bonus, int ench) {
			this.set = set; repair = TagKey.of(RegistryKeys.ITEM, Arachnophobia.id("repairs_" + set));
			TagKey<Block> wrong = ordinal() >= 4 ? BlockTags.INCORRECT_FOR_NETHERITE_TOOL : BlockTags.INCORRECT_FOR_DIAMOND_TOOL;
			tool = new ToolMaterial(wrong, uses, speed, bonus, ench, repair);
		}
	}

	public enum Power {
		CRESCENT(60), WHIRL(70), WELL(260), VOLLEY(24), SNARE(110), LUNGE(50), CHAKRAM(36), YANK(120), GLIDE(100), PULSE(120), SIPHON(80), CLOUD(160), STING(40), SUMMON(600), CUT(60), BEAM(44), FLAME(80), QUAKE(110), RAGE(400), METEOR(90), BLINK(50), HOLE(240), BEHIND(70),
		BALLISTA(26), PARRY(34), STANCE(12), COMBO(46), SOULS(60), EGGS(90), HARPOON(80), WHIP(26), TURRET(420), KNIVES(7), SAW(24),
		/** guns and what came with them */ MUSKET(56), SHOTGUN(9), REPEATER(20), RICOCHET(38), DRAGON(40), BOMBER(44), RIFT(12), NET(70), ORBIT(160), MINES(14),
		/** the kingdoms */ LEGION(700), CLAMP(70), IAI(64), PETALS(80), CHAIN(110), BURROW(150), GAZE(200), RAIN(170), GUST(60), SWARM(130),
		/** the wild */ BLIZZARD(90), BLAST(70), TIDE(90), STAMPEDE(120), DOMINION(150);
		final int rest;
		Power(int rest) { this.rest = rest; }
	}

	/** Name, ore, damage, speed, extra reach, power. */
	private record Arm(String name, Ore ore, float damage, float speed, float reach, Power power) { Arm { damage *= 1.6f; } }
	private static final Arm[] ARMS = {
		new Arm("moon_sabre", Ore.MOONSILVER, 7, -2.2f, 0, Power.CRESCENT), new Arm("moon_axe", Ore.MOONSILVER, 10.5f, -2.85f, .5f, Power.WHIRL), new Arm("moon_staff", Ore.MOONSILVER, 4, -2.4f, .5f, Power.WELL), new Arm("moon_bow", Ore.MOONSILVER, 3, -2.4f, 0, Power.VOLLEY),
		new Arm("web_greatsword", Ore.ARACHNITE, 11.5f, -2.85f, 1, Power.SNARE), new Arm("web_spear", Ore.ARACHNITE, 7.5f, -2.5f, 2, Power.LUNGE), new Arm("web_chakram", Ore.ARACHNITE, 6, -2.0f, 0, Power.CHAKRAM), new Arm("web_flail", Ore.ARACHNITE, 10, -2.75f, 1, Power.YANK),
		new Arm("blood_wing", Ore.BLOODSTONE, 8, -2.3f, 0, Power.GLIDE), new Arm("blood_mace", Ore.BLOODSTONE, 11.5f, -2.9f, 0, Power.PULSE), new Arm("blood_sickle", Ore.BLOODSTONE, 6.5f, -1.9f, 0, Power.SIPHON), new Arm("blood_staff", Ore.BLOODSTONE, 4, -2.4f, .5f, Power.SIPHON),
		new Arm("venom_kris", Ore.VENOMITE, 6, -1.8f, 0, Power.CLOUD), new Arm("venom_sting", Ore.VENOMITE, 7, -2.3f, 1.5f, Power.STING), new Arm("venom_staff", Ore.VENOMITE, 4, -2.4f, .5f, Power.SUMMON), new Arm("venom_glaive", Ore.VENOMITE, 9, -2.7f, 1.5f, Power.WHIRL),
		new Arm("prism_katana", Ore.PRISMITE, 8, -2.0f, .5f, Power.CUT), new Arm("prism_bow", Ore.PRISMITE, 4, -2.4f, 0, Power.VOLLEY), new Arm("prism_staff", Ore.PRISMITE, 5, -2.4f, .5f, Power.BEAM), new Arm("prism_lance", Ore.PRISMITE, 9, -2.7f, 2, Power.LUNGE),
		new Arm("cinder_greatsword", Ore.CINDERITE, 13, -2.9f, 1, Power.FLAME), new Arm("cinder_maul", Ore.CINDERITE, 15, -3.05f, 0, Power.QUAKE), new Arm("cinder_axe", Ore.CINDERITE, 13, -2.95f, 0, Power.RAGE), new Arm("cinder_staff", Ore.CINDERITE, 5, -2.6f, .5f, Power.METEOR),
		new Arm("void_edge", Ore.VOIDSTEEL, 12, -2.4f, .5f, Power.BLINK), new Arm("void_reaper", Ore.VOIDSTEEL, 14, -2.8f, 1.5f, Power.CRESCENT), new Arm("void_staff", Ore.VOIDSTEEL, 6, -2.4f, .5f, Power.HOLE), new Arm("void_claws", Ore.VOIDSTEEL, 7.5f, -1.3f, 0, Power.BEHIND),
		new Arm("moon_ballista", Ore.MOONSILVER, 5, -2.8f, 0, Power.BALLISTA), new Arm("moon_harpoon", Ore.MOONSILVER, 8, -2.7f, 1.5f, Power.HARPOON), new Arm("web_mortar", Ore.ARACHNITE, 5, -2.8f, 0, Power.EGGS), new Arm("web_whip", Ore.ARACHNITE, 6, -2.3f, 3, Power.WHIP), new Arm("web_totem", Ore.ARACHNITE, 4, -2.4f, .5f, Power.TURRET),
		new Arm("blood_knuckles", Ore.BLOODSTONE, 5, -.9f, -.5f, Power.COMBO), new Arm("venom_twinblade", Ore.VENOMITE, 7.5f, -2.1f, .5f, Power.STANCE), new Arm("venom_fangs", Ore.VENOMITE, 4.5f, -1.4f, 0, Power.KNIVES), new Arm("prism_mirror", Ore.PRISMITE, 9, -2.4f, 0, Power.PARRY), new Arm("cinder_saw", Ore.CINDERITE, 10, -2.8f, 0, Power.SAW), new Arm("void_scythe", Ore.VOIDSTEEL, 11, -2.8f, 1.5f, Power.SOULS),
		new Arm("moon_musket", Ore.MOONSILVER, 6, -2.8f, 0, Power.MUSKET), new Arm("blood_shotgun", Ore.BLOODSTONE, 6, -2.8f, 0, Power.SHOTGUN), new Arm("venom_repeater", Ore.VENOMITE, 4, -2.6f, 0, Power.REPEATER), new Arm("prism_rifle", Ore.PRISMITE, 6, -2.8f, 0, Power.RICOCHET), new Arm("cinder_dragon", Ore.CINDERITE, 5, -2.9f, 0, Power.DRAGON), new Arm("cinder_bomber", Ore.CINDERITE, 6, -2.9f, 0, Power.BOMBER),
		new Arm("void_pistol", Ore.VOIDSTEEL, 5, -2.2f, 0, Power.RIFT), new Arm("web_netgun", Ore.ARACHNITE, 4, -2.7f, 0, Power.NET), new Arm("moon_shards", Ore.MOONSILVER, 7, -2.0f, 1, Power.ORBIT), new Arm("web_grimoire", Ore.ARACHNITE, 4, -2.4f, 0, Power.MINES),
		new Arm("formic_mace", Ore.FORMIC, 13.5f, -2.95f, .3f, Power.LEGION), new Arm("formic_shears", Ore.FORMIC, 10, -2.6f, 0, Power.CLAMP), new Arm("mantid_katana", Ore.JADE, 10, -2.0f, .8f, Power.IAI), new Arm("mantid_fans", Ore.JADE, 7, -1.5f, 0, Power.PETALS),
		new Arm("scolo_chain", Ore.SCOLO, 9, -2.5f, 2.5f, Power.CHAIN), new Arm("scolo_spear", Ore.SCOLO, 10, -2.6f, 2, Power.BURROW), new Arm("serpentine_staff", Ore.SERPENT, 6, -2.4f, .5f, Power.GAZE), new Arm("serpentine_bow", Ore.SERPENT, 5, -2.4f, 0, Power.RAIN),
		new Arm("lunamoth_fan", Ore.MOTH, 7, -1.9f, 0, Power.GUST), new Arm("lunamoth_staff", Ore.MOTH, 6, -2.4f, .5f, Power.SWARM),
		new Arm("shark_saw", Ore.SHARK, 11, -2.5f, .5f, Power.LUNGE), new Arm("mega_blade", Ore.MEGA, 17, -2.9f, 1, Power.TIDE), new Arm("kraken_lash", Ore.KRAKEN, 10, -2.2f, 2, Power.CHAIN), new Arm("kraken_anchor", Ore.KRAKEN, 19, -3.08f, .5f, Power.HOLE),
		new Arm("banner_axe", Ore.BANNER, 14, -2.8f, 1, Power.WHIRL), new Arm("banner_hook", Ore.BANNER, 9, -2.4f, 2.5f, Power.YANK), new Arm("siege_maul", Ore.BANNER, 19, -3.1f, .6f, Power.STAMPEDE), new Arm("king_flail", Ore.BANNER, 15, -2.6f, 1.8f, Power.CHAIN),
		new Arm("keeper_lamp", Ore.BLAZE, 14, -2.5f, 2, Power.BEAM), new Arm("wreck_cutlass", Ore.KRAKEN, 14, -2.1f, .8f, Power.TIDE), new Arm("loom_needle", Ore.LORD, 21, -2.4f, 2, Power.CHAIN),
		new Arm("fate_shears", Ore.FATE, 20, -2.2f, 1.2f, Power.CLAMP), new Arm("night_reaper", Ore.NIGHT, 27, -2.8f, 2, Power.DOMINION),
		new Arm("lord_greatblade", Ore.LORD, 19, -2.7f, 1.4f, Power.DOMINION), new Arm("lord_maul", Ore.LORD, 24, -3.1f, .8f, Power.STAMPEDE),
		new Arm("tyrant_cleaver", Ore.TYRANT, 15, -2.8f, 1, Power.RAGE), new Arm("tyrant_hammer", Ore.TYRANT, 18, -3.05f, .5f, Power.STAMPEDE), new Arm("winter_glaive", Ore.WINTER, 12, -2.6f, 1.8f, Power.CRESCENT), new Arm("winter_staff", Ore.WINTER, 8, -2.4f, .5f, Power.BLIZZARD), new Arm("nile_khopesh", Ore.NILE, 12, -2.2f, .5f, Power.TIDE), new Arm("nile_trident", Ore.NILE, 11, -2.5f, 2, Power.LUNGE),
		new Arm("raptor_claws", Ore.RAPTOR, 6.5f, -1.2f, 0, Power.BEHIND), new Arm("ivory_spear", Ore.IVORY, 10, -2.6f, 2.2f, Power.LUNGE), new Arm("powder_mace", Ore.POWDER, 11.5f, -2.9f, 0, Power.BLAST), new Arm("ender_blade", Ore.ENDER, 10, -2.3f, .8f, Power.BLINK), new Arm("blaze_rods", Ore.BLAZE, 8, -2.2f, .5f, Power.METEOR), new Arm("guardian_harpoon", Ore.GUARDIAN, 9, -2.5f, 1.5f, Power.BEAM),
		/** 2.6, of the new lords */ new Arm("sun_greatsword", Ore.LORD, 18, -2.8f, 1.2f, Power.FLAME), new Arm("serpent_spear", Ore.SERPENT, 13, -2.5f, 2.4f, Power.BURROW), new Arm("heaven_mace", Ore.MOONSILVER, 17, -2.9f, .4f, Power.WELL), new Arm("scarab_maul", Ore.NILE, 18, -3.05f, .4f, Power.QUAKE), new Arm("ice_greatsword", Ore.WINTER, 16, -2.85f, 1.1f, Power.BLIZZARD), new Arm("goblin_cleaver", Ore.BANNER, 11, -2.4f, .3f, Power.RAGE), new Arm("star_spear", Ore.ENDER, 13, -2.5f, 2.2f, Power.BEAM)
	};
	public static final Map<String, Item> WEAPONS = new LinkedHashMap<>();
	private static final String[] PICKS = {"moon_pickaxe", "arachnite_pickaxe", "blood_pickaxe", "venom_pickaxe", "prism_pickaxe", "cinder_pickaxe", "void_pickaxe"};

	static void register() {
		// what finds its way round foe(): a power is its owner standing there, a splash potion is a thing in the air and still works
		net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.ALLOW_DAMAGE.register((e, source, amount) -> !(e instanceof PlayerEntity && source.getSource() instanceof PlayerEntity by && by != e && (source.isOf(net.minecraft.entity.damage.DamageTypes.INDIRECT_MAGIC) || source.isOf(net.minecraft.entity.damage.DamageTypes.MAGIC))));
		for (Arm a : ARMS) WEAPONS.put(a.name, Content.item(a.name, s -> new Relic(a, s), new Item.Settings().rarity(a.ore.ordinal() >= Ore.VOIDSTEEL.ordinal() ? Rarity.EPIC : a.ore.ordinal() > 3 ? Rarity.RARE : Rarity.UNCOMMON)));
		for (Ore o : Ore.values()) if (o.ordinal() < PICKS.length) WEAPONS.put(PICKS[o.ordinal()], Content.item(PICKS[o.ordinal()], s -> new PickaxeItem(o.tool, 1, -2.8f, s), new Item.Settings()));
		Engines.register();
		ServerTickEvents.END_SERVER_TICK.register(server -> { for (Task t : List.copyOf(TASKS)) if (!t.step.run(t.at++)) TASKS.remove(t); });
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STOPPED.register(s -> TASKS.clear());
	}

	// ---- things that take longer than one tick
	interface Step { boolean run(int tick); }
	private static final class Task { final Step step; int at; Task(Step s) { step = s; } }
	private static final List<Task> TASKS = new ArrayList<>();
	static void later(Step s) { TASKS.add(new Task(s)); }

	public static final class Relic extends Item {
		private final Arm arm;
		Relic(Arm arm, Settings s) { super(arm.ore.tool.applySwordSettings(s, 1, arm.speed).attributeModifiers(Content.reach(arm.damage + arm.ore.tool.attackDamageBonus() * .5, arm.speed, arm.reach))); this.arm = arm; }

		@Override
		public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
			tooltip.add(Text.translatable("hit." + Arachnophobia.ID + "." + arm.ore.set).formatted(Formatting.GRAY));
			tooltip.add(Text.translatable("power." + Arachnophobia.ID).formatted(Formatting.GOLD).append(Text.translatable("power." + Arachnophobia.ID + "." + arm.power.name().toLowerCase(java.util.Locale.ROOT)).formatted(Formatting.YELLOW)));
			tooltip.add(Text.translatable("power." + Arachnophobia.ID + ".cost", Vigor.price(arm.power), String.format(java.util.Locale.ROOT, "%.1f", arm.power.rest / 20f)).formatted(Formatting.BLUE));
		}
		@Override public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) { if (attacker.getWorld() instanceof ServerWorld w) { Fx.at(w, Fx.Kind.SLASH, Fx.tint(arm.ore), Fx.middle(target).subtract(attacker.getRotationVec(1).multiply(.6)), attacker.getRotationVec(1), 1.3 + target.getWidth() * .4, 8); touch(arm.ore, w, target, attacker); Engines.struck(arm.power, w, target, attacker); } return true; }
		public Power power() { return arm.power; }
		public float force() { return arm.damage + arm.ore.tool.attackDamageBonus() * .5f + 1; }
		private boolean held() { return arm.power == Power.BALLISTA || arm.power == Power.PARRY || arm.power == Power.SAW || arm.power == Power.REPEATER || arm.power == Power.DRAGON; }
		@Override public net.minecraft.item.consume.UseAction getUseAction(ItemStack stack) { return !held() ? super.getUseAction(stack) : arm.power == Power.PARRY ? net.minecraft.item.consume.UseAction.BLOCK : net.minecraft.item.consume.UseAction.BOW; }
		@Override public int getMaxUseTime(ItemStack stack, LivingEntity user) { return !held() ? super.getMaxUseTime(stack, user) : arm.power == Power.PARRY ? 16 : arm.power == Power.SAW ? 80 : arm.power == Power.REPEATER ? 64 : arm.power == Power.DRAGON ? 70 : 72000; }
		@Override public void usageTick(World world, LivingEntity user, ItemStack stack, int left) { if (held() && world instanceof ServerWorld w && user instanceof PlayerEntity p) Engines.hold(arm.power, w, p, getMaxUseTime(stack, user) - left, force()); }
		@Override public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) { if (held() && user instanceof PlayerEntity p) { p.getItemCooldownManager().set(stack, arm.power == Power.SAW || arm.power == Power.DRAGON ? 110 : arm.power == Power.REPEATER ? 60 : arm.power.rest); if (world instanceof ServerWorld w && arm.power == Power.SAW) Engines.overheat(w, p); } return stack; }
		@Override public boolean onStoppedUsing(ItemStack stack, World world, LivingEntity user, int left) {
			if (!held() || !(user instanceof PlayerEntity p)) return false;
			p.getItemCooldownManager().set(stack, arm.power.rest);
			if (world instanceof ServerWorld w) { stack.damage(2, p, EquipmentSlot.MAINHAND); if (arm.power == Power.BALLISTA) Engines.loose(w, p, getMaxUseTime(stack, user) - left, force(), arm.ore); }
			return true;
		}
		@Override public void postDamageEntity(ItemStack stack, LivingEntity target, LivingEntity attacker) { stack.damage(1, attacker, EquipmentSlot.MAINHAND); }

		@Override
		public ActionResult use(World world, PlayerEntity user, Hand hand) {
			ItemStack stack = user.getStackInHand(hand);
			int price = Vigor.price(arm.power); if (!Vigor.can(user, price)) { Vigor.dry(user); return ActionResult.FAIL; }
			if (held()) { Vigor.spend(user, price); user.setCurrentHand(hand); return ActionResult.CONSUME; }
			boolean done = !(world instanceof ServerWorld w) || (arm.power.ordinal() >= Power.BALLISTA.ordinal() ? Engines.cast(arm.power, w, user, force(), arm.ore, stack) : cast(arm, w, user));
			if (!done) return ActionResult.FAIL; Vigor.spend(user, price); if (arm.name.endsWith("_staff") && world instanceof ServerWorld sw) chant(sw, user, arm.ore);
			if (!(arm.power == Power.HARPOON || arm.power == Power.KNIVES || arm.power == Power.SHOTGUN || arm.power == Power.RIFT || arm.power == Power.MINES)) user.getItemCooldownManager().set(stack, arm.power.rest); // those set their own
			if (!world.isClient) stack.damage(2, user, hand == Hand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
			return ActionResult.SUCCESS;
		}
	}

	/** A staff draws its sign on the ground and gathers light at its head before it lets go. */
	private static void chant(ServerWorld w, PlayerEntity p, Ore ore) {
		int c = Fx.tint(ore); Vec3d at = p.getPos().add(0, .06, 0), head = p.getEyePos().add(p.getRotationVec(1).multiply(.9)).add(0, .25, 0); Fx.at(w, Fx.Kind.RUNE, c, at, 2.3, 26); Fx.at(w, Fx.Kind.VORTEX, c, head, .9, 12); Fx.at(w, Fx.Kind.BURST, c, head, 1.1, 9);
		later(t -> { if (t < 8) return true; Fx.at(w, Fx.Kind.RING, c, at, 3, 12); return false; });
	}

	/** What the metal does to whoever it touches. */
	static void touch(Ore ore, ServerWorld w, LivingEntity t, LivingEntity by) {
		switch (ore) {
			case MOONSILVER -> { if (t.getType().isIn(EntityTypeTags.ARTHROPOD) || t.hasInvertedHealingAndHarm()) { extra(w, t, by, 5); w.spawnParticles(ParticleTypes.END_ROD, t.getX(), t.getBodyY(.6), t.getZ(), 8, .3, .4, .3, .06); } }
			case ARACHNITE -> give(t, StatusEffects.SLOWNESS, 50, 1, by);
			case BLOODSTONE -> { by.heal(1.2f); if (w.random.nextInt(3) == 0) give(t, StatusEffects.WITHER, 60, 0, by); }
			case VENOMITE -> give(t, t.hasInvertedHealingAndHarm() || t.getType().isIn(EntityTypeTags.ARTHROPOD) ? StatusEffects.WEAKNESS : StatusEffects.POISON, 90, 1, by);
			case PRISMITE -> { if (w.random.nextInt(4) == 0) { extra(w, t, by, 6); w.spawnParticles(ParticleTypes.ENCHANTED_HIT, t.getX(), t.getBodyY(.6), t.getZ(), 16, .3, .5, .3, .2); } }
			case CINDERITE -> { t.setOnFireFor(5); if (t.isOnFire()) t.takeKnockback(.3, by.getX() - t.getX(), by.getZ() - t.getZ()); }
			case SHARK -> { extra(w, t, by, t.getHealth() < t.getMaxHealth() * .5f ? 5 : 2); }
			case MEGA -> { extra(w, t, by, Math.min(12, t.getMaxHealth() * .04f) + (by.isTouchingWaterOrRain() ? 4 : 0)); }
			case FATE -> { extra(w, t, by, Math.min(18, t.getMaxHealth() * .05f)); int n = 0; for (LivingEntity e : around(w, by, t.getPos().add(0, t.getHeight() * .5, 0), 6)) if (e != t && n++ < 3) { extra(w, e, by, 9); line(w, t.getBoundingBox().getCenter(), e.getBoundingBox().getCenter(), ParticleTypes.CRIMSON_SPORE, .3); } by.heal(1); } // one thread through all of them
			case NIGHT -> { extra(w, t, by, Math.min(22, t.getMaxHealth() * .06f) + (w.isNight() ? 6 : 0)); give(t, StatusEffects.DARKNESS, 60, 0, by); give(t, StatusEffects.WEAKNESS, 60, 1, by); }
			case LORD -> { extra(w, t, by, Math.min(16, t.getMaxHealth() * .05f)); by.heal(1); }
			case BANNER -> { extra(w, t, by, Math.min(9, 2 + (float) t.getAttributeValue(net.minecraft.entity.attribute.EntityAttributes.ARMOR) * .5f)); if (w.random.nextInt(4) == 0) give(t, StatusEffects.SLOWNESS, 50, 2, by); }
			case KRAKEN -> { give(t, StatusEffects.SLOWNESS, 60, 2, by); give(t, StatusEffects.BLINDNESS, 40, 0, by); by.heal(1); }
			case TYRANT -> { give(t, StatusEffects.WEAKNESS, 80, 1, by); extra(w, t, by, Math.min(12, t.getMaxHealth() * .04f)); }
			case WINTER -> { t.setFrozenTicks(300); give(t, StatusEffects.SLOWNESS, 70, 2, by); w.spawnParticles(ParticleTypes.SNOWFLAKE, t.getX(), t.getBodyY(.6), t.getZ(), 10, .3, .5, .3, .05); }
			case NILE -> { by.heal(1.5f); give(t, StatusEffects.SLOWNESS, 40, 3, by); if (by.isTouchingWaterOrRain()) extra(w, t, by, 6); }
			case RAPTOR -> { t.timeUntilRegen = Math.min(t.timeUntilRegen, 10); extra(w, t, by, 3); }
			case IVORY -> { t.takeKnockback(.7, by.getX() - t.getX(), by.getZ() - t.getZ()); extra(w, t, by, Math.min(6, (float) t.getAttributeValue(net.minecraft.entity.attribute.EntityAttributes.ARMOR) * .4f)); }
			case POWDER -> { if (w.random.nextInt(3) == 0) { Fx.at(w, Fx.Kind.BURST, Fx.CINDER, Fx.middle(t), 2.2, 10); sound(w, by, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), .6f, 1.5f); for (LivingEntity e : around(w, by, t.getPos(), 2.6)) extra(w, e, by, 6); } }
			case ENDER -> { extra(w, t, by, 3); if (w.random.nextInt(4) == 0) give(t, StatusEffects.BLINDNESS, 40, 0, by); w.spawnParticles(ParticleTypes.REVERSE_PORTAL, t.getX(), t.getBodyY(.5), t.getZ(), 10, .3, .5, .3, .05); }
			case BLAZE -> { t.setOnFireFor(6); extra(w, t, by, 2); }
			case GUARDIAN -> { extra(w, t, by, t.isTouchingWater() ? 9 : 3); give(t, StatusEffects.MINING_FATIGUE, 80, 1, by); }
			case FORMIC -> { int crowd = Math.min(5, around(w, by, t.getPos(), 5).size()); if (crowd > 1) extra(w, t, by, crowd * 1.4f); }
			case JADE -> { if (by.fallDistance > 0 || by.isSprinting()) { extra(w, t, by, 5); Fx.at(w, Fx.Kind.CLAWS, Fx.JADE, Fx.middle(t), by.getRotationVec(1), 1.2, 7); } }
			case SCOLO -> { give(t, StatusEffects.POISON, 70, 1, by); if (w.random.nextInt(4) == 0) give(t, StatusEffects.SLOWNESS, 40, 2, by); }
			case SERPENT -> { StatusEffectInstance s = t.getStatusEffect(StatusEffects.SLOWNESS); int deep = s == null ? 0 : Math.min(4, s.getAmplifier() + 1); give(t, StatusEffects.SLOWNESS, 70, deep, by); if (deep >= 4) extra(w, t, by, 7); }
			case MOTH -> { give(t, StatusEffects.BLINDNESS, 50, 0, by); give(t, StatusEffects.WEAKNESS, 60, 0, by); if (by instanceof net.minecraft.server.network.ServerPlayerEntity p) Fear.add(p, .01f); }
			case VOIDSTEEL -> { if (t.getHealth() > t.getMaxHealth() * .7f) extra(w, t, by, 6); w.spawnParticles(ParticleTypes.REVERSE_PORTAL, t.getX(), t.getBodyY(.5), t.getZ(), 10, .3, .5, .3, .05); }
		}
	}

	// ---- small helpers
	static void extra(ServerWorld w, LivingEntity t, LivingEntity by, float amount) { int was = t.timeUntilRegen; t.timeUntilRegen = 0; t.damage(w, w.getDamageSources().indirectMagic(by, by), amount); t.timeUntilRegen = was; }
	static void give(LivingEntity e, RegistryEntry<StatusEffect> what, int ticks, int level, LivingEntity by) { e.addStatusEffect(new StatusEffectInstance(what, ticks, level), by); }
	static void sound(ServerWorld w, LivingEntity a, SoundEvent s, float volume, float pitch) { w.playSound(null, a.getX(), a.getY(), a.getZ(), s, SoundCategory.PLAYERS, volume, pitch); }
	static Vec3d flat(LivingEntity a) { double y = Math.toRadians(a.getYaw()); return new Vec3d(-Math.sin(y), 0, Math.cos(y)); }
	/** Whom a power may hurt: never its owner, never another player, never somebody's pet. */
	public static Predicate<LivingEntity> foe(LivingEntity a) {
		return e -> e != a && e.isAlive() && !e.isTeammate(a) && !e.isSpectator() && !(e instanceof net.minecraft.entity.decoration.ArmorStandEntity) && !(e instanceof net.minecraft.entity.passive.VillagerEntity) && !(e instanceof net.minecraft.entity.passive.TameableEntity p && p.isTamed()) && !(e instanceof Critter c && c.isTame()) && !(e instanceof SpiderMob s && s.isTame())
				&& !(e instanceof PlayerEntity) && a.getVehicle() != e;
	}
	static List<LivingEntity> around(ServerWorld w, LivingEntity a, Vec3d c, double r) { Predicate<LivingEntity> ok = foe(a); return w.getEntitiesByClass(LivingEntity.class, new Box(c, c).expand(r + 3), e -> ok.test(e) && e.getBoundingBox().getCenter().distanceTo(c) < r + e.getWidth() * .5); }
	static boolean hurt(ServerWorld w, LivingEntity a, LivingEntity t, float amount) { return t.damage(w, a instanceof PlayerEntity p ? w.getDamageSources().playerAttack(p) : w.getDamageSources().mobAttack(a), amount); }
	static void push(LivingEntity e, Vec3d d, double up) { e.addVelocity(d.x, up, d.z); e.velocityModified = true; }
	static Vec3d aim(ServerWorld w, LivingEntity a, double far) { Vec3d eye = a.getEyePos(); return w.raycast(new RaycastContext(eye, eye.add(a.getRotationVec(1).multiply(far)), RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, a)).getPos(); }
	/** Under the creature you look at, otherwise where the look meets the ground. */
	static Vec3d spot(ServerWorld w, LivingEntity a, double far) { LivingEntity e = looked(w, a, far); return e != null ? e.getPos() : aim(w, a, far).subtract(a.getRotationVec(1).multiply(.4)); }
	/** The first creature on the line of sight. */
	static LivingEntity looked(ServerWorld w, LivingEntity a, double far) {
		Vec3d eye = a.getEyePos(), end = aim(w, a, far); LivingEntity best = null; double near = far * far;
		Predicate<LivingEntity> ok = foe(a);
		for (LivingEntity e : w.getEntitiesByClass(LivingEntity.class, new Box(eye, end).expand(1.5), ok)) { var hit = e.getBoundingBox().expand(.45).raycast(eye, end); if (hit.isPresent() && eye.squaredDistanceTo(hit.get()) < near) { near = eye.squaredDistanceTo(hit.get()); best = e; } }
		return best;
	}
static void line(ServerWorld w, Vec3d a, Vec3d b, ParticleEffect p, double gap) { boolean thread = p == ParticleTypes.WHITE_ASH || p == ParticleTypes.CRIT; Fx.at(w, thread ? Fx.Kind.THREAD : p == ParticleTypes.ELECTRIC_SPARK ? Fx.Kind.BOLT : Fx.Kind.BEAM, Fx.tint(p), a, b, thread ? .05 : p == ParticleTypes.ELECTRIC_SPARK ? .09 : .10, thread ? 6 : 10); }
	static void circle(ServerWorld w, Vec3d c, double r, ParticleEffect p, int n) { Fx.at(w, Fx.Kind.RING, Fx.tint(p), c, r, 12); }
	private static final Vec3d NONE = Vec3d.ZERO;
	static double ground(ServerWorld w, double x, double y, double z) { BlockPos.Mutable p = new BlockPos.Mutable(MathHelper.floor(x), MathHelper.floor(y) + 2, MathHelper.floor(z)); for (int i = 0; i < 7 && w.getBlockState(p).getCollisionShape(w, p).isEmpty(); i++) p.move(0, -1, 0); return p.getY() + 1.05; }
	/** As far as the body fits, straight ahead. */
	static Vec3d step(ServerWorld w, LivingEntity a, Vec3d dir, double far) {
		Vec3d at = a.getPos();
		for (double d = .5; d <= far; d += .5) { Vec3d q = a.getPos().add(dir.multiply(d)); boolean free = false; for (double up : new double[] {0, .6, 1.1}) if (w.isSpaceEmpty(a, a.getDimensions(a.getPose()).getBoxAt(q.add(0, up, 0)))) { q = q.add(0, up, 0); free = true; break; } if (!free) break; at = q; }
		return at;
	}

	private static boolean cast(Arm arm, ServerWorld w, PlayerEntity a) {
		Vec3d eye = a.getEyePos(), look = a.getRotationVec(1), dir = flat(a);
		float dmg = arm.damage + arm.ore.tool.attackDamageBonus() * .5f + 1;
		Ore ore = arm.ore;
		ParticleEffect spark = switch (ore) { case MOONSILVER -> ParticleTypes.END_ROD; case ARACHNITE -> ParticleTypes.WHITE_ASH; case BLOODSTONE -> ParticleTypes.DAMAGE_INDICATOR; case VENOMITE -> ParticleTypes.ITEM_SLIME; case PRISMITE -> ParticleTypes.GLOW; case CINDERITE -> ParticleTypes.FLAME; case VOIDSTEEL -> ParticleTypes.REVERSE_PORTAL; default -> ParticleTypes.GLOW; };
		switch (arm.power) {
			case CRESCENT -> { // a flying cut
				sound(w, a, Arachnophobia.sound("pw_slash"), 1.2f, 1);
				List<LivingEntity> hit = new ArrayList<>();
				int cuts = ore == Ore.VOIDSTEEL ? 2 : 1;
				Vec3d side = new Vec3d(-look.z, 0, look.x).normalize();
				later(t -> {
					if (a.isRemoved() || t > 9 + (cuts - 1) * 6) return false;
					for (int k = 0; k < cuts; k++) {
						int n = t - k * 6; if (n < 0 || n > 9) continue;
						Vec3d c = eye.add(look.multiply(1.5 + n * 1.5)).add(0, -.4, 0);
						Fx.at(w, Fx.Kind.SLASH, Fx.tint(ore), c.subtract(look.multiply(1.1)), look, 1.9, 7);
						for (LivingEntity e : around(w, a, c, 1.7)) if (!hit.contains(e)) { hit.add(e); if (hurt(w, a, e, dmg)) touch(ore, w, e, a); }
						if (!w.getBlockState(BlockPos.ofFloored(c)).getCollisionShape(w, BlockPos.ofFloored(c)).isEmpty()) return cuts > 1 && k == 0;
					}
					return true;
				});
			}
			case WHIRL -> {
				sound(w, a, Arachnophobia.sound("pw_slash"), 1.3f, .8f);
				later(t -> {
					if (a.isRemoved() || !a.isAlive() || t > 15) return false;
					if (t % 5 == 0) Fx.at(w, Fx.Kind.WHIRL, Fx.tint(ore), a.getPos().add(0, 1, 0), 3.6, 9);
					double q = t * 1.1; Vec3d c = a.getPos().add(0, 1, 0);
					if (t % 5 == 0) { for (LivingEntity e : around(w, a, c, 3.8)) if (hurt(w, a, e, dmg * .6f)) { touch(ore, w, e, a); push(e, e.getPos().subtract(a.getPos()).multiply(1, 0, 1).normalize().multiply(.35), .15); } }
					return true;
				});
			}
			case WELL -> { // a pool of moonlight
				sound(w, a, Arachnophobia.sound("pw_moon"), 1.2f, 1);
				Vec3d c = a.getPos().add(0, .1, 0); Fx.at(w, Fx.Kind.RUNE, Fx.MOON, c, 4.5, 160); Fx.at(w, Fx.Kind.PILLAR, Fx.MOON, c, 1.2, 30);
				later(t -> {
					if (t > 160) return false;
					if (t % 20 == 0) {
						for (PlayerEntity p : w.getPlayers(p -> p.squaredDistanceTo(c) < 22)) { p.heal(1.5f); if (p instanceof net.minecraft.server.network.ServerPlayerEntity sp) Fear.add(sp, .05f); }
						for (LivingEntity e : around(w, a, c, 4.5)) { hurt(w, a, e, e.getType().isIn(EntityTypeTags.ARTHROPOD) ? 5 : 2); give(e, StatusEffects.GLOWING, 40, 0, a); }
					}
					return true;
				});
			}
			case VOLLEY -> {
				sound(w, a, SoundEvents.ENTITY_ARROW_SHOOT, 1, ore == Ore.PRISMITE ? 1.5f : 1.1f);
				int n = ore == Ore.PRISMITE ? 5 : 3;
				for (int i = 0; i < n; i++) { WebShot s = WebShot.bolt(w, a, new ItemStack(Materials.get(ore == Ore.PRISMITE ? "prismite" : "moonsilver_ingot")), dmg * (ore == Ore.PRISMITE ? .75f : 1), ore); s.setVelocity(a, a.getPitch(), a.getYaw() + (i - (n - 1) / 2f) * (a.isSneaking() ? 1 : 5), 0, 3f, .3f); w.spawnEntity(s); }
			}
			case SNARE -> {
				sound(w, a, Arachnophobia.sound("splat"), 1.2f, .8f);
				Fx.at(w, Fx.Kind.CONE, Fx.WEB, eye.add(0, -.3, 0), look, 7, 14); Fx.at(w, Fx.Kind.WEB, Fx.WEB, eye.add(look.multiply(4)), look.negate(), 2.6, 24);
				for (int i = 0; i < 12; i++) { double q = (w.random.nextDouble() - .5) * 1.4, r = w.random.nextDouble() * 7; Vec3d d = look.rotateY((float) q).multiply(r); w.spawnParticles(ParticleTypes.ITEM_COBWEB, eye.x + d.x, eye.y - .4 + d.y, eye.z + d.z, 1, .1, .1, .1, 0); }
				for (LivingEntity e : around(w, a, eye, 8)) if (e.getBoundingBox().getCenter().subtract(eye).normalize().dotProduct(look) > .7) { hurt(w, a, e, dmg * .6f); give(e, StatusEffects.SLOWNESS, 80, 5, a); give(e, StatusEffects.WEAKNESS, 80, 0, a); }
			}
			case LUNGE -> {
				sound(w, a, SoundEvents.ITEM_TRIDENT_RIPTIDE_1.value(), .8f, 1.3f);
				Vec3d v = look.multiply(1.5); a.setVelocity(v.x, Math.max(.12, Math.min(.7, v.y)), v.z); a.velocityModified = true;
				List<LivingEntity> hit = new ArrayList<>();
				later(t -> {
					if (a.isRemoved() || t > 9) return false;
					a.fallDistance = 0;
					if (t % 3 == 0) Fx.at(w, Fx.Kind.COMET, Fx.tint(ore), a.getPos().add(0, 1, 0).subtract(look.multiply(1.5)), a.getPos().add(0, 1, 0).add(look.multiply(1.8)), .35, 6);
					for (LivingEntity e : around(w, a, a.getPos().add(0, 1, 0).add(look), 2)) if (!hit.contains(e)) { hit.add(e); if (hurt(w, a, e, dmg * 1.4f)) touch(ore, w, e, a); push(e, dir.multiply(.6), .2); }
					return true;
				});
			}
			case CHAKRAM -> { // out and back
				sound(w, a, SoundEvents.ITEM_TRIDENT_THROW.value(), 1, 1.4f);
				Vec3d end = aim(w, a, 15);
				List<LivingEntity> out = new ArrayList<>(), back = new ArrayList<>();
				later(t -> {
					if (a.isRemoved() || t > 20) return false;
					boolean home = t > 10; Vec3d c = home ? end.lerp(a.getEyePos(), (t - 10) / 10.0) : eye.lerp(end, t / 10.0);
					if (t % 2 == 0) Fx.at(w, Fx.Kind.WHIRL, Fx.WEB, c, .95, 5);
					if (t % 3 == 0) w.playSound(null, c.x, c.y, c.z, SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, .4f, 1.8f);
					for (LivingEntity e : around(w, a, c, 1.5)) if (!(home ? back : out).contains(e)) { (home ? back : out).add(e); e.timeUntilRegen = 0; if (hurt(w, a, e, dmg)) touch(ore, w, e, a); }
					return true;
				});
			}
			case YANK -> {
				sound(w, a, SoundEvents.BLOCK_CHAIN_PLACE, 1.2f, .6f);
				for (LivingEntity e : around(w, a, a.getPos().add(0, 1, 0), 9)) { Vec3d d = a.getPos().subtract(e.getPos()); line(w, a.getPos().add(0, 1, 0), e.getBoundingBox().getCenter(), ParticleTypes.WHITE_ASH, .4); double heavy = e.getWidth() > 3 ? .25 : 1; push(e, d.multiply(1, 0, 1).multiply(.16 * heavy), .25 * heavy); hurt(w, a, e, dmg * .4f); give(e, StatusEffects.SLOWNESS, 60, 2, a); }
			}
			case GLIDE -> {
				sound(w, a, Arachnophobia.sound("pw_moon"), .9f, 1.3f);
				a.setVelocity(look.x * 1.1, .95, look.z * 1.1); a.velocityModified = true; a.fallDistance = 0; give(a, StatusEffects.SLOW_FALLING, 90, 0, a); give(a, StatusEffects.STRENGTH, 90, 0, a);
				Fx.at(w, Fx.Kind.RING, Fx.BLOOD, a.getPos(), 2.6, 10); Fx.at(w, Fx.Kind.SMOKE, 0x4A1420, a.getPos().add(0, .4, 0), 1.2, 22);
			}
			case PULSE -> { // two beats
				later(t -> {
					if (a.isRemoved() || t > 13) return false;
					if (t == 0 || t == 12) { Vec3d c = a.getPos().add(0, .8, 0); sound(w, a, Arachnophobia.sound("heart"), 1.6f, t == 0 ? 1 : .85f); Fx.at(w, Fx.Kind.RING, Fx.BLOOD, a.getPos(), 6, 14); Fx.at(w, Fx.Kind.BURST, Fx.BLOOD, c, 1.4, 10); for (LivingEntity e : around(w, a, c, 5.5)) { e.timeUntilRegen = 0; if (hurt(w, a, e, dmg * .7f)) a.heal(1); push(e, e.getPos().subtract(a.getPos()).multiply(1, 0, 1).normalize().multiply(.5), .25); } }
					return true;
				});
			}
			case SIPHON -> {
				LivingEntity t = looked(w, a, arm.name.endsWith("staff") ? 22 : 9);
				if (t == null) return false;
				sound(w, a, Arachnophobia.sound("pw_blood"), 1.2f, 1);
				boolean staff = arm.name.endsWith("staff");
				later(n -> {
					if (a.isRemoved() || !a.isAlive() || !t.isAlive() || n > (staff ? 30 : 10) || t.distanceTo(a) > 26) return false;
					if (n % 10 == 0) { t.timeUntilRegen = 0; if (t.damage(w, w.getDamageSources().indirectMagic(a, a), staff ? 5 : 4)) a.heal(staff ? 1.5f : 2); }
					Vec3d from = t.getBoundingBox().getCenter(), to = a.getPos().add(0, 1, 0), p = from.lerp(to, (n % 10) / 10.0);
					if (n % 5 == 0) { Fx.at(w, Fx.Kind.THREAD, Fx.BLOOD, from, to, .12, 7); Fx.at(w, Fx.Kind.COMET, Fx.BLOOD, from, to, .22, 9); }
					return true;
				});
			}
			case CLOUD -> {
				Vec3d at = spot(w, a, 12); AreaEffectCloudEntity c = new AreaEffectCloudEntity(w, at.x, at.y, at.z);
				c.setOwner(a); c.setRadius(3.2f); c.setDuration(140); c.setWaitTime(4); c.setRadiusGrowth(-.01f); c.addEffect(new StatusEffectInstance(StatusEffects.POISON, 120, 1)); c.addEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 120, 0));
				w.spawnEntity(c); Fx.at(w, Fx.Kind.RUNE, Fx.VENOM, at, 3.2, 140); Fx.at(w, Fx.Kind.SPLASH, Fx.VENOM, at.add(0, .3, 0), 1.6, 16); Fx.at(w, Fx.Kind.SMOKE, 0x4E6A2C, at.add(0, .4, 0), 2.6, 60); sound(w, a, Arachnophobia.sound("pw_venom"), 1.2f, 1);
			}
			case STING -> {
				LivingEntity t = looked(w, a, 9); Vec3d end = t != null ? t.getBoundingBox().getCenter() : aim(w, a, 9);
				line(w, eye.add(0, -.3, 0), end, ParticleTypes.ITEM_SLIME, .3); sound(w, a, Arachnophobia.sound("pw_venom"), 1, 1.4f);
				if (t != null) { t.timeUntilRegen = 0; hurt(w, a, t, dmg * 1.5f); give(t, StatusEffects.POISON, 160, 2, a); }
			}
			case SUMMON -> {
				for (int i = -1; i <= 1; i += 2) {
					Critter c = Arachnophobia.CRITTERS.get(Critter.Species.HOODSNAKE).create(w, SpawnReason.MOB_SUMMONED);
					if (c == null) continue;
					Vec3d p = a.getPos().add(new Vec3d(dir.z, 0, -dir.x).multiply(i * 1.4)).add(dir);
					c.refreshPositionAndAngles(p.x, a.getY(), p.z, a.getYaw(), 0); c.tame(a); c.leaveAfter(20 * 25); w.spawnEntity(c);
					w.spawnParticles(ParticleTypes.ITEM_SLIME, p.x, a.getY() + .5, p.z, 20, .3, .4, .3, .1);
				}
				sound(w, a, Arachnophobia.sound("egg_hatch"), 1.2f, .9f);
			}
			case CUT -> { // the blade arrives first
				Vec3d from = a.getPos(), to = step(w, a, dir, 8);
				a.requestTeleport(to.x, to.y, to.z); a.fallDistance = 0;
				line(w, from.add(0, 1, 0), to.add(0, 1, 0), ParticleTypes.GLOW, .25); sound(w, a, Arachnophobia.sound("pw_prism"), 1.2f, 1.25f);
				List<LivingEntity> hit = new ArrayList<>(); for (double d = 0; d <= from.distanceTo(to) + 1; d += 1) for (LivingEntity e : around(w, a, from.add(dir.multiply(d)).add(0, 1, 0), 1.7)) if (!hit.contains(e)) hit.add(e);
				later(t -> { if (t < 7) return true; for (LivingEntity e : hit) if (e.isAlive()) { e.timeUntilRegen = 0; if (hurt(w, a, e, dmg * 1.5f)) touch(ore, w, e, a); Fx.at(w, Fx.Kind.SLASH, Fx.PRISM, Fx.middle(e), dir, 2.2, 10); Fx.at(w, Fx.Kind.SHARDS, Fx.PRISM, e.getPos(), 1.2, 14); } return false; });
			}
			case BEAM -> {
				Vec3d end = aim(w, a, 28), start = eye.add(look).add(0, -.25, 0); sound(w, a, Arachnophobia.sound("pw_prism"), 1.2f, .9f);
				line(w, start, end, ParticleTypes.GLOW, .22); line(w, start, end, ParticleTypes.END_ROD, .9);
				Predicate<LivingEntity> ok = foe(a);
				for (LivingEntity e : w.getEntitiesByClass(LivingEntity.class, new Box(start, end).expand(1.5), ok)) if (e.getBoundingBox().expand(.35).raycast(eye, end).isPresent()) { e.timeUntilRegen = 0; e.damage(w, w.getDamageSources().indirectMagic(a, a), dmg * 1.7f); touch(ore, w, e, a); }
			}
			case FLAME -> {
				sound(w, a, Arachnophobia.sound("pw_fire"), 1.3f, 1); Vec3d o = a.getPos(); List<LivingEntity> hit = new ArrayList<>();
				later(t -> {
					if (t > 11) return false;
					for (int k = -1; k <= 1; k++) { Vec3d p = o.add(dir.rotateY(k * .22f).multiply(1.5 + t)); double y = ground(w, p.x, o.y, p.z); if (t % 2 == 0) Fx.at(w, Fx.Kind.CONE, Fx.CINDER, new Vec3d(p.x, y + .1, p.z), dir.add(0, .55, 0), 2.4, 12); for (LivingEntity e : around(w, a, new Vec3d(p.x, y + .8, p.z), 1.4)) if (!hit.contains(e)) { hit.add(e); hurt(w, a, e, dmg); e.setOnFireFor(6); push(e, dir.multiply(.3), .35); } }
					return true;
				});
			}
			case QUAKE -> {
				sound(w, a, Arachnophobia.sound("slam"), 1.3f, 1.15f); Vec3d o = a.getPos().add(dir.multiply(1.5)); List<LivingEntity> hit = new ArrayList<>();
				for (net.minecraft.server.network.ServerPlayerEntity p : w.getPlayers(p -> p.squaredDistanceTo(a) < 900)) Net.send(p, new Net.Shake(o.x, o.y, o.z, .9f));
				Fx.at(w, Fx.Kind.CRACK, Fx.CINDER, o, 5, 70); Fx.at(w, Fx.Kind.RING, Fx.CINDER, o, 8, 12); Fx.at(w, Fx.Kind.SHARDS, Fx.CINDER, o, 3.4, 16);
				later(t -> {
					double r = 1 + t * .8; if (r > 8) return false;
					for (int i = 0; i < r * 6; i++) { double q = i * Math.PI * 2 / (r * 6); double x = o.x + Math.sin(q) * r, z = o.z + Math.cos(q) * r, y = ground(w, x, o.y, z); w.spawnParticles(new net.minecraft.particle.BlockStateParticleEffect(ParticleTypes.BLOCK, w.getBlockState(BlockPos.ofFloored(x, y - .5, z))), x, y, z, 3, .1, .25, .1, .1); if (i % 4 == 0) w.spawnParticles(ParticleTypes.FLAME, x, y, z, 1, .1, .2, .1, .02); }
					for (LivingEntity e : around(w, a, o, r)) if (!hit.contains(e) && Math.abs(e.getY() - o.y) < 2.5) { hit.add(e); hurt(w, a, e, dmg); push(e, e.getPos().subtract(o).multiply(1, 0, 1).normalize().multiply(.5), .6); }
					return true;
				});
			}
			case RAGE -> { give(a, StatusEffects.STRENGTH, 180, 1, a); give(a, StatusEffects.SPEED, 180, 1, a); give(a, StatusEffects.RESISTANCE, 180, 0, a); sound(w, a, Arachnophobia.sound("pw_blood"), 1.3f, .7f); Fx.at(w, Fx.Kind.BURST, Fx.CINDER, a.getPos().add(0, 1, 0), 2.4, 14); Fx.at(w, Fx.Kind.PILLAR, Fx.CINDER, a.getPos(), .9, 24); }
			case METEOR -> {
				Vec3d at = spot(w, a, 34); Fx.at(w, Fx.Kind.RUNE, Fx.CINDER, at, 3.4, 17); sound(w, a, Arachnophobia.sound("pw_fire"), 1, .7f);
				Vec3d from = at.add(-look.x * 6, 16, -look.z * 6); Fx.at(w, Fx.Kind.COMET, Fx.CINDER, from, at, 1.3, 16);
				later(t -> {
										if (t < 16) return true;
					Fx.at(w, Fx.Kind.BURST, Fx.CINDER, at.add(0, .8, 0), 4.2, 16); Fx.at(w, Fx.Kind.RING, Fx.CINDER, at, 5, 14); Fx.at(w, Fx.Kind.CRACK, Fx.CINDER, at, 3.2, 90); Fx.at(w, Fx.Kind.SMOKE, 0x3A3236, at.add(0, .6, 0), 2.6, 40); w.playSound(null, at.x, at.y, at.z, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.PLAYERS, 1.6f, .8f);
					for (LivingEntity e : around(w, a, at, 4)) { hurt(w, a, e, dmg * 2.2f); e.setOnFireFor(6); push(e, e.getPos().subtract(at).multiply(1, 0, 1).normalize().multiply(.6), .5); }
					return false;
				});
			}
			case BLINK -> { Vec3d from = a.getPos(), to = step(w, a, look.y > .5 || look.y < -.5 && !a.isOnGround() ? look : dir, 11); Fx.at(w, Fx.Kind.VORTEX, Fx.VOID, from.add(0, 1, 0), .9, 12); Fx.at(w, Fx.Kind.COMET, Fx.VOID, from.add(0, 1, 0), to.add(0, 1, 0), .4, 5); a.requestTeleport(to.x, to.y, to.z); a.fallDistance = 0; Fx.at(w, Fx.Kind.BURST, Fx.VOID, to.add(0, 1, 0), 2, 12); Fx.at(w, Fx.Kind.WHIRL, Fx.VOID, to.add(0, 1, 0), 2.6, 9); sound(w, a, Arachnophobia.sound("pw_void"), 1, .8f); for (LivingEntity e : around(w, a, to.add(0, 1, 0), 2.6)) if (hurt(w, a, e, dmg * .8f)) touch(ore, w, e, a); }
			case HOLE -> {
				Vec3d c = spot(w, a, 18).add(0, 1.6, 0); w.playSound(null, c.x, c.y, c.z, Arachnophobia.sound("pw_hole"), SoundCategory.PLAYERS, 1.4f, 1f);
				Fx.at(w, Fx.Kind.VORTEX, Fx.VOID, c, 1.7, 80);
				later(t -> {
					if (t > 80) return false;
					for (LivingEntity e : around(w, a, c, 9)) { double heavy = e.getWidth() > 3 ? .15 : 1; Vec3d d = c.subtract(e.getBoundingBox().getCenter()); double far = Math.max(.6, d.length()); d = d.normalize().multiply(Math.min(.16, .5 / far) * heavy); e.addVelocity(d.x, d.y + .03 * heavy, d.z); e.velocityModified = true; e.fallDistance = 0; if (far < 2.6 && t % 10 == 0) { e.timeUntilRegen = 0; e.damage(w, w.getDamageSources().indirectMagic(a, a), dmg * .5f); } }
					if (t == 80) { Fx.at(w, Fx.Kind.BURST, Fx.VOID, c, 5, 16); Fx.at(w, Fx.Kind.RING, Fx.VOID, c, 6, 14); for (LivingEntity e : around(w, a, c, 4)) { e.timeUntilRegen = 0; hurt(w, a, e, dmg); push(e, e.getPos().subtract(c).normalize(), .4); } }
					return true;
				});
			}
			case BEHIND -> {
				LivingEntity t = looked(w, a, 16); if (t == null) return false;
				Vec3d back = t.getPos().subtract(flat(t).multiply(t.getWidth() * .5 + 1.2));
				if (!w.isSpaceEmpty(a, a.getDimensions(a.getPose()).getBoxAt(back))) back = back.add(0, 1, 0);
				if (!w.isSpaceEmpty(a, a.getDimensions(a.getPose()).getBoxAt(back))) return false;
				Fx.at(w, Fx.Kind.VORTEX, Fx.VOID, a.getPos().add(0, 1, 0), .8, 12); Fx.at(w, Fx.Kind.CLAWS, Fx.VOID, Fx.middle(t), look, 1.6, 9);
				if (a instanceof net.minecraft.server.network.ServerPlayerEntity p) p.networkHandler.requestTeleport(back.x, back.y, back.z, t.getYaw(), 10); else a.requestTeleport(back.x, back.y, back.z);
				a.fallDistance = 0; sound(w, a, Arachnophobia.sound("pw_void"), 1, 1.1f); t.timeUntilRegen = 0; if (hurt(w, a, t, dmg * 1.8f)) touch(ore, w, t, a);
			}
			default -> { return false; }
		}
		return true;
	}
}
