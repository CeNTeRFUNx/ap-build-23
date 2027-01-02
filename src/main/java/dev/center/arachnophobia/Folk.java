package dev.center.arachnophobia;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.EscapeDangerGoal;
import net.minecraft.entity.ai.goal.FleeEntityGoal;
import net.minecraft.entity.ai.goal.GoToWalkTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.village.Merchant;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradeOfferList;
import net.minecraft.village.TradedItem;
import net.minecraft.world.World;

/** People with six eyes. They spin, forge, brew, trap, trade and remember who was good to them. */
public class Folk extends Critter implements Merchant {
	/** What the whole people think of a player: -40 enemies, 0 a stranger, 40 one of their own. */
	public static final AttachmentType<Integer> FAME = AttachmentRegistry.create(Arachnophobia.id("fame"), b -> b.persistent(com.mojang.serialization.Codec.INT).copyOnDeath());
	static void init() { }
	public static int fame(PlayerEntity p) { return p.getAttachedOrElse(FAME, 0); }
	public static void fame(PlayerEntity p, int by) {
		int was = fame(p), now = Math.max(-40, Math.min(40, was + by)); p.setAttached(FAME, now);
		for (int step : new int[] {-10, 10, 25, 40}) if (was < step != now < step) p.sendMessage(Text.translatable("message.arachnophobia_nightmare.fame." + (now < -10 ? "foe" : now < 10 ? "stranger" : now < 25 ? "guest" : now < 40 ? "friend" : "kin")).formatted(now < was ? Formatting.RED : Formatting.GOLD), true);
	}

	/** Not null: he goes with somebody. */
	public Mate mate;
	private PlayerEntity customer;
	private TradeOfferList offers;
	private long seed, fresh;
	private BlockPos home;

	public Folk(EntityType<? extends Critter> type, World world, Species species) { super(type, world, species); seed = random.nextLong(); setPersistent(); }
	private boolean guard() { return species == Species.SILKGUARD; }

	@Override
	protected void goals() {
		goalSelector.add(0, new SwimGoal(this));
		if (species == Species.SILKGUARD || species == Species.TRAPPER) {
			goalSelector.add(2, new MeleeAttackGoal(this, 1.2, true)); targetSelector.add(1, new RevengeGoal(this) { @Override public boolean canStart() { return !excused(Folk.this) && super.canStart(); } });
			targetSelector.add(2, new ActiveTargetGoal<>(this, LivingEntity.class, 10, true, false, (e, w) -> foe(e)));
			if (species == Species.SILKGUARD) targetSelector.add(3, new ActiveTargetGoal<>(this, PlayerEntity.class, 10, true, false, (e, w) -> e instanceof PlayerEntity p && fame(p) <= -10));
		} else {
			goalSelector.add(1, new EscapeDangerGoal(this, 1.5)); goalSelector.add(2, new FleeEntityGoal<>(this, LivingEntity.class, 9f, 1.1, 1.4, Folk::foe));
		}
		goalSelector.add(4, new GoToWalkTargetGoal(this, .9));
		goalSelector.add(6, new WanderAroundFarGoal(this, .75, .001f)); goalSelector.add(7, new LookAtEntityGoal(this, PlayerEntity.class, 7f)); goalSelector.add(8, new LookAroundGoal(this));
	}
	/** A single blow from somebody who is not known for evil is a mistake: a guard does not draw his sword for it. */
	static boolean excused(net.minecraft.entity.mob.MobEntity m) { return m.getAttacker() instanceof PlayerEntity p && fame(p) > -10 && m.getHealth() > m.getMaxHealth() * .82f; }
	static boolean foe(LivingEntity e) { return e instanceof SpiderMob s && !s.kind.calm() || e instanceof Critter c && c.species.hostile || e instanceof net.minecraft.entity.mob.Monster && !(e instanceof Critter) && !(e instanceof SpiderMob) && !(e instanceof net.minecraft.entity.mob.CreeperEntity) && !(e instanceof net.minecraft.entity.mob.EndermanEntity); }

	@Override
	protected void mobTick(ServerWorld world) {
		if (getCommandTags().contains(Tasks.ESCORT)) { if (age % 20 == 0) Tasks.escort(world, this); if (age % 100 == 0) { home = getBlockPos(); setPositionTarget(home, 64); } }
		if (mate != null) { mate.tick(world, this); if (age % 60 == 0 && getHealth() < getMaxHealth()) heal(1); super.mobTick(world); return; }
		if (home == null) { home = getBlockPos(); setPositionTarget(home, species == Species.NOMAD ? 40 : 12); }
		if (customer != null) { getNavigation().stop(); getLookControl().lookAt(customer, 30, 30); if (!customer.isAlive() || squaredDistanceTo(customer) > 64) setCustomer(null); }
		if (world.getTime() > fresh + 24000 && offers != null && customer == null) { for (TradeOffer o : offers) o.resetUses(); fresh = world.getTime(); }
		if (age % 100 == 0 && getHealth() < getMaxHealth()) heal(1);
		if (age > 24000 && age % 200 == 0 && getCommandTags().contains("caravan") && world.getClosestPlayer(this, 40) == null) { for (Critter c : world.getEntitiesByClass(Critter.class, getBoundingBox().expand(12), c -> c.getCommandTags().contains("caravan"))) c.discard(); return; }
		super.mobTick(world);
	}

	@Override
	protected ActionResult interactMob(PlayerEntity player, Hand hand) {
		if (hand == Hand.OFF_HAND) return ActionResult.PASS;
		if (getWorld().isClient) return ActionResult.SUCCESS;
		if (mate != null && player instanceof net.minecraft.server.network.ServerPlayerEntity sp) { mate.use(this, sp); return ActionResult.SUCCESS; }
		if (player instanceof net.minecraft.server.network.ServerPlayerEntity sp && Mate.hire(this, sp)) return ActionResult.SUCCESS;
		if (War.tribute(this, player)) { playSound(getYesSound(), 1, 1); return ActionResult.SUCCESS; }
		if (species == Species.ELDER && player.isSneaking() && isAlive() && fame(player) > -10 && player instanceof net.minecraft.server.network.ServerPlayerEntity sp) { Tasks.talk(sp); playSound(getYesSound(), 1, 1); return ActionResult.SUCCESS; }
		if (!isAlive() || customer != null || player.shouldCancelInteraction()) return ActionResult.PASS;
		int f = fame(player);
		if (f <= -10 || getTarget() == player) { say(player, "angry"); world().spawnParticles(ParticleTypes.ANGRY_VILLAGER, getX(), getY() + 2.1, getZ(), 4, .3, .2, .3, 0); return ActionResult.SUCCESS; }
		if (guard() || species == Species.ELDER && random.nextInt(4) == 0) { say(player, species.id() + "." + random.nextInt(4)); return ActionResult.SUCCESS; }
		TradeOfferList list = getOffers(); for (TradeOffer o : list) { o.clearSpecialPrice(); if (f > 0) o.setSpecialPrice(-(int) (o.getOriginalFirstBuyItem().getCount() * Math.min(.35, f * .009))); }
		setCustomer(player); sendOffers(player, getDisplayName(), 1); playSound(getYesSound(), 1, 1); return ActionResult.SUCCESS;
	}
	private ServerWorld world() { return (ServerWorld) getWorld(); }
	private void say(PlayerEntity p, String what) { p.sendMessage(Text.empty().append(getDisplayName()).append(": ").formatted(Formatting.GOLD).append(Text.translatable("message.arachnophobia_nightmare.folk." + what).formatted(Formatting.WHITE)), false); playSound(guard() ? SoundEvents.ENTITY_VILLAGER_NO : SoundEvents.ENTITY_WANDERING_TRADER_AMBIENT, 1, .8f); }

	@Override
	public boolean damage(ServerWorld world, DamageSource source, float amount) {
		if (mate != null) return !(source.getAttacker() instanceof PlayerEntity p && p.getUuid().equals(mate.owner)) && super.damage(world, source, amount);
		boolean hit = super.damage(world, source, amount);
		if (hit && source.getAttacker() instanceof PlayerEntity p && !p.isCreative()) {
			fame(p, isDead() ? -14 : -3);
			if (isDead() || !excused(this)) for (Folk g : world.getEntitiesByClass(Folk.class, getBoundingBox().expand(24), Folk::guard)) g.setTarget(p);
		}
		return hit;
	}

	@Override public boolean onKilledOther(ServerWorld w, LivingEntity e) { if (mate != null) mate.killed(this, e); return super.onKilledOther(w, e); }
	@Override public void onDeath(DamageSource s) { boolean first = !dead; super.onDeath(s); if (first && mate != null && getWorld() instanceof ServerWorld w) mate.died(w, this); }

	// ---- trade
	/** what they ask, how many, what else, how many, what they give, how many, how often. */
	private record Deal(String ask, int a, String also, int b, String give, int c, int uses) { }
	private static Deal d(String ask, int a, String give, int c, int uses) { return new Deal(ask, a, null, 0, give, c, uses); }
	private static Deal d(String ask, int a, String also, int b, String give, int c, int uses) { return new Deal(ask, a, also, b, give, c, uses); }
	private static List<Deal> deals(Species s) {
		return switch (s) {
			case SPINNER -> List.of(d("minecraft:string", 18, "minecraft:emerald", 1, 12), d("strong_silk", 6, "minecraft:emerald", 1, 12), d("minecraft:emerald", 3, "silk_block", 6, 8), d("minecraft:emerald", 6, "moth_silk", 1, "wing_silk", 4, 6), d("minecraft:emerald", 9, "strong_silk", 4, "silk_grapple", 1, 2), d("minecraft:emerald", 14, "web_caster", 1, 2), d("minecraft:emerald", 5, "wing_banner", 1, 4), d("minecraft:emerald", 7, "silk_loom", 1, 2), d("minecraft:emerald", 4, "silk_bandage", 3, 8));
			case CHITINSMITH -> List.of(d("chitin", 10, "minecraft:emerald", 1, 12), d("minecraft:iron_ingot", 5, "minecraft:emerald", 1, 12), d("minecraft:emerald", 7, "chitin", 6, "chitin_chestplate", 1, 3), d("minecraft:emerald", 5, "chitin", 4, "chitin_helmet", 1, 3), d("minecraft:emerald", 8, "moonsilver_ingot", 1, 6), d("minecraft:emerald", 16, "moonsilver_ingot", 2, "moon_sabre", 1, 2), d("minecraft:emerald", 12, "fang", 6, "fang_dagger", 1, 2), d("minecraft:emerald", 24, "royal_chitin", 1, "hive_bench", 1, 1), d("minecraft:emerald", 6, "jaw_rack", 1, 2));
			case HERBALIST -> List.of(d("venom_gland", 3, "minecraft:emerald", 1, 12), d("minecraft:brown_mushroom", 14, "minecraft:emerald", 1, 12), d("minecraft:emerald", 2, "calming_tea", 1, 8), d("minecraft:emerald", 3, "silk_bandage", 2, 8), d("minecraft:emerald", 4, "mantis_orchid", 3, 6), d("minecraft:emerald", 5, "plumphelm", 4, 6), d("minecraft:emerald", 9, "smoke_censer", 1, 2), d("minecraft:emerald", 12, "venom_gland", 4, "charm_soul_lantern", 1, 1), d("minecraft:emerald", 5, "orchid_shrine", 1, 3));
			case TRAPPER -> List.of(d("fang", 3, "minecraft:emerald", 1, 12), d("beast_pelt", 2, "minecraft:emerald", 1, 10), d("minecraft:emerald", 4, "beast_saddle", 1, 2), d("minecraft:emerald", 6, "bone_whistle", 1, 2), d("minecraft:emerald", 9, "contract", 1, 3), d("minecraft:emerald", 3, "cooked_venison", 6, 8), d("minecraft:emerald", 8, "silk_compass", 1, 2), d("minecraft:emerald", 7, "floor_saw", 1, 3), d("minecraft:emerald", 5, "trap_tile", 3, 4));
			case ELDER -> List.of(d("ichor", 2, "minecraft:emerald", 5, 6), d("lord_seal", 1, "minecraft:emerald", 14, 3), d("minecraft:emerald", 3, "guide", 1, 2), d("minecraft:emerald", 20, "lair_key", 1, 1), d("minecraft:emerald", 26, "venom_gland", 6, "venom_heart", 1, 1), d("minecraft:emerald", 18, "royal_chitin", 1, 2), d("minecraft:emerald", 30, "queen_amber", 1, "jewel_ant_ring", 1, 1), d("minecraft:emerald", 30, "moth_silk", 3, "jewel_moth_ring", 1, 1));
			case NOMAD -> List.of(d("serpent_scale", 1, "minecraft:emerald", 6, 6), d("scolo_plate", 1, "minecraft:emerald", 6, 6), d("minecraft:emerald", 6, "amber_fossil", 2, 6), d("minecraft:emerald", 5, "crystal_shard", 6, 6), d("minecraft:emerald", 9, "ember_glob", 3, 5), d("minecraft:emerald", 22, "mantis_blade", 1, 2), d("minecraft:emerald", 24, "serpent_scale", 2, "jewel_snake_ring", 1, 1), d("minecraft:emerald", 12, "soul_dust", 3, 4), d("minecraft:emerald", 14, "lullaby_egg", 1, 1));
			default -> List.of(d("minecraft:rotten_flesh", 20, "minecraft:emerald", 1, 10), d("minecraft:emerald", 2, "spore_cup", 3, 8), d("minecraft:emerald", 4, "giant_cap", 6, 6), d("minecraft:emerald", 6, "mushroom_bed", 1, 3), d("minecraft:emerald", 10, "leaf_heart", 1, 1), d("minecraft:emerald", 5, "minecraft:suspicious_stew", 1, 6), d("minecraft:emerald", 7, "venom_crystal", 3, 4), d("minecraft:emerald", 9, "abyssal_lure", 1, 2));
		};
	}
	private static Item item(String n) { return Registries.ITEM.get(n.contains(":") ? Identifier.of(n) : Arachnophobia.id(n)); }
	@Override
	public TradeOfferList getOffers() {
		if (offers == null) {
			offers = new TradeOfferList(); List<Deal> all = new ArrayList<>(deals(species)); java.util.Random r = new java.util.Random(seed); List<Deal> buys = new ArrayList<>(all.subList(0, 2)), rest = new ArrayList<>(all.subList(2, all.size())); java.util.Collections.shuffle(rest, r); buys.addAll(rest.subList(0, Math.min(4, rest.size())));
			for (Deal q : buys) { Item give = item(q.give), ask = item(q.ask); if (give == Items.AIR || ask == Items.AIR) { System.err.println("[Arachnophobia] a trade without goods: " + q); continue; } offers.add(new TradeOffer(new TradedItem(ask, q.a), q.also == null ? Optional.empty() : Optional.of(new TradedItem(item(q.also), q.b)), new ItemStack(give, q.c), q.uses, 2, .05f)); }
		}
		return offers;
	}
	@Override public void setOffersFromServer(TradeOfferList o) { offers = o; }
	@Override public void setCustomer(PlayerEntity p) { customer = p; }
	@Override public PlayerEntity getCustomer() { return customer; }
	@Override public void trade(TradeOffer o) { o.use(); if (customer != null) { if (random.nextInt(3) == 0) fame(customer, 1); if (getWorld() instanceof ServerWorld w) w.spawnParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 2, getZ(), 3, .3, .2, .3, 0); } playSound(getYesSound(), 1, 1); }
	@Override public void onSellingItem(ItemStack s) { }
	@Override public int getExperience() { return 0; }
	@Override public void setExperienceFromServer(int e) { }
	@Override public boolean isLeveledMerchant() { return false; }
	@Override public SoundEvent getYesSound() { return SoundEvents.ENTITY_WANDERING_TRADER_YES; }
	@Override public boolean isClient() { return getWorld().isClient; }
	@Override public boolean canInteract(PlayerEntity p) { return customer == p && isAlive() && p.canInteractWithEntity(this, 4); }

	@Override public void writeCustomDataToNbt(NbtCompound n) { super.writeCustomDataToNbt(n); n.putLong("Seed", seed); if (home != null) n.putLong("Home", home.asLong()); if (mate != null) n.put("Mate", mate.save(getRegistryManager())); }
	@Override public void readCustomDataFromNbt(NbtCompound n) { super.readCustomDataFromNbt(n); mate = n.contains("Mate") ? Mate.load(n.getCompound("Mate"), getRegistryManager()) : null; if (n.contains("Seed")) seed = n.getLong("Seed"); if (n.contains("Home")) { home = BlockPos.fromLong(n.getLong("Home")); setPositionTarget(home, species == Species.NOMAD ? 40 : 12); } }
	@Override public boolean canImmediatelyDespawn(double d) { return false; }
	@Override public void sicken() { }
	@Override protected SoundEvent getAmbientSound() { return customer != null ? null : SoundEvents.ENTITY_WANDERING_TRADER_AMBIENT; }
	@Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.ENTITY_WANDERING_TRADER_HURT; }
	@Override protected SoundEvent getDeathSound() { return SoundEvents.ENTITY_WANDERING_TRADER_DEATH; }
	@Override public float getSoundPitch() { return .72f + random.nextFloat() * .1f; }
}
