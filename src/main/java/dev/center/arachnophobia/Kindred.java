package dev.center.arachnophobia;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;

import dev.center.arachnophobia.Critter.Species;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AnimalArmorItem;
import net.minecraft.item.DyeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.equipment.ArmorMaterial;
import net.minecraft.item.equipment.EquipmentAssetKeys;
import net.minecraft.item.equipment.EquipmentType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Rarity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/** 2.7: what a beast of one's own carries through life: age, friendship, collar, armour, a place it likes, and how much it missed you. */
public final class Kindred {
	private Kindred() { }
	public static final AttachmentType<NbtCompound> PET = AttachmentRegistry.create(Arachnophobia.id("pet"), b -> b.persistent(NbtCompound.CODEC).syncWith(PacketCodecs.NBT_COMPOUND, AttachmentSyncPredicate.all()));
	public static NbtCompound of(LivingEntity c) { NbtCompound n = c.getAttached(PET); return n == null ? new NbtCompound() : n; }
	private static void set(Critter c, java.util.function.Consumer<NbtCompound> f) { NbtCompound n = of(c).copy(); f.accept(n); c.setAttached(PET, n); }
	public static boolean young(LivingEntity c) { return of(c).contains("Grows"); }
	public static boolean giant(LivingEntity c) { return of(c).getBoolean("Giant"); }
	public static boolean howdah(LivingEntity c) { return of(c).getBoolean("Howdah"); }
	public static int level(LivingEntity c) { return of(c).getInt("Level"); }
	static final int TOP = 20, CHILDHOOD = 20 * 60 * 20;
	private static int need(int level) { return 8 + level * 6; }

	public enum Plate { LEATHER(4, 0), CHITIN(8, 1), GILDED(13, 3), VOID(18, 5); final int armor, tough; Plate(int a, int t) { armor = a; tough = t; } public String id() { return "pet_armor_" + name().toLowerCase(java.util.Locale.ROOT); } }
	private static final Map<Plate, Item> PLATES = new java.util.EnumMap<>(Plate.class);
	private static Item item(String n) { return Registries.ITEM.get(Arachnophobia.id(n)); }

	static void register() {
		for (Plate p : Plate.values()) PLATES.put(p, Content.item(p.id(), SpiderItems.Tipped::new, new Item.Settings().maxCount(1).rarity(p.ordinal() > 1 ? Rarity.EPIC : p.ordinal() > 0 ? Rarity.RARE : Rarity.COMMON)));
		Content.item("titan_serum", SpiderItems.Tipped::new, new Item.Settings().rarity(Rarity.EPIC)); Content.item("war_howdah", SpiderItems.Tipped::new, new Item.Settings().maxCount(1).rarity(Rarity.EPIC));
		String[] h = {"chitin", "gilded", "void"}; int[] a = {9, 13, 18}; for (int i = 0; i < 3; i++) { RegistryKey<net.minecraft.item.equipment.EquipmentAsset> look = RegistryKey.of(EquipmentAssetKeys.REGISTRY_KEY, Arachnophobia.id("horse_" + h[i])); ArmorMaterial m = new ArmorMaterial(20 + i * 10, Map.of(EquipmentType.BODY, a[i]), 12, SoundEvents.ITEM_ARMOR_EQUIP_NETHERITE, i * 2 + 1, .05f * i, net.minecraft.registry.tag.ItemTags.REPAIRS_DIAMOND_ARMOR, look); Content.item("horse_armor_" + h[i], s -> new AnimalArmorItem(m, AnimalArmorItem.Type.EQUESTRIAN, s), new Item.Settings().maxCount(1).rarity(i == 2 ? Rarity.EPIC : Rarity.RARE)); }
		// the game's own beasts differ in size a little, always by the same measure
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents.ENTITY_LOAD.register((e, w) -> { var t = e.getType(); if (!(e instanceof LivingEntity l) || t != net.minecraft.entity.EntityType.COW && t != net.minecraft.entity.EntityType.PIG && t != net.minecraft.entity.EntityType.CHICKEN && t != net.minecraft.entity.EntityType.SHEEP && t != net.minecraft.entity.EntityType.GOAT && t != net.minecraft.entity.EntityType.ZOMBIE && t != net.minecraft.entity.EntityType.SKELETON && t != net.minecraft.entity.EntityType.CREEPER && t != net.minecraft.entity.EntityType.SPIDER) return;
			EntityAttributeInstance own = l.getAttributeInstance(EntityAttributes.SCALE); net.minecraft.util.Identifier id = Arachnophobia.id("own_size"); if (own != null && !own.hasModifier(id)) own.addTemporaryModifier(new EntityAttributeModifier(id, (Math.floorMod(e.getUuid().hashCode(), 21) - 14) * .01, EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE)); }); // from -14% to +6%: never too tall for its door
		ServerLivingEntityEvents.AFTER_DEATH.register((dead, source) -> { if (source.getAttacker() instanceof Critter c && c.isTame() && !c.species.exo()) learn(c, Math.max(1, (int) (dead.getMaxHealth() / 8))); });
	}

	private static void mod(Critter c, String name, RegistryEntry<EntityAttribute> what, double v, boolean share) {
		EntityAttributeInstance a = c.getAttributeInstance(what); if (a == null) return; net.minecraft.util.Identifier id = Arachnophobia.id("pet_" + name); a.removeModifier(id); if (v != 0) a.addPersistentModifier(new EntityAttributeModifier(id, v, share ? EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE : EntityAttributeModifier.Operation.ADD_VALUE));
	}
	/** All the numbers from what is written, at once. */
	private static void measure(Critter c) {
		NbtCompound n = of(c); int lv = n.getInt("Level"); boolean big = n.getBoolean("Giant"), young = n.contains("Grows"); float part = c.getHealth() / c.getMaxHealth();
		mod(c, "health", EntityAttributes.MAX_HEALTH, young ? -.6 : lv * .04 + (big ? 2 : 0), true); mod(c, "damage", EntityAttributes.ATTACK_DAMAGE, young ? -.6 : lv * .03 + (big ? .9 : 0) + (n.getBoolean("Howdah") ? .5 : 0), true);
		Plate p = plate(c); mod(c, "armor", EntityAttributes.ARMOR, (p == null ? 0 : p.armor) + (n.getBoolean("Howdah") ? 10 : 0), false); mod(c, "tough", EntityAttributes.ARMOR_TOUGHNESS, p == null ? 0 : p.tough, false); if (big) mod(c, "step", EntityAttributes.STEP_HEIGHT, 1, false);
		c.setHealth(Math.max(1, part * c.getMaxHealth()));
	}
	private static void size(Critter c, double v) { EntityAttributeInstance a = c.getAttributeInstance(EntityAttributes.SCALE); if (a != null && Math.abs(a.getBaseValue() - v) > .01) a.setBaseValue(v); }
	public static Plate plate(LivingEntity c) { String s = of(c).getString("Plate"); if (!s.isEmpty()) for (Plate p : Plate.values()) if (p.name().equals(s)) return p; return null; }

	/** Experience of a friend: for a hunt, for a hand on the head. */
	static void learn(Critter c, int xp) {
		NbtCompound was = of(c); if (was.contains("Grows")) return; int lv = was.getInt("Level"), x = was.getInt("Xp") + xp, top = lv; while (top < TOP && x >= need(top)) x -= need(top++); int now = top, rest = now >= TOP ? 0 : x; set(c, n -> { n.putInt("Level", now); n.putInt("Xp", rest); });
		if (now > lv && c.getWorld() instanceof ServerWorld w) { measure(c); c.heal(c.getMaxHealth()); c.playSound(SoundEvents.ENTITY_PLAYER_LEVELUP, .6f, 1.5f); Fx.at(w, Fx.Kind.RUNE, Fx.GOLD, c.getPos().add(0, .06, 0), c.getWidth() + .8, 24); if (Tamed.master(c) instanceof PlayerEntity p) p.sendMessage(Text.translatable("pet." + Arachnophobia.ID + ".level", c.getName(), now), true); }
	}

	// ---- children

	static boolean grows(Species s) { return s.food() != null && !s.mini && !s.exo() && !s.golem() && !s.folk() && s != Species.LION_CUB && s != Species.GOBLINCUB && s != Species.CHERUB; }
	static void infant(Critter c, int ticks) { long end = c.getWorld().getTime() + ticks; set(c, n -> n.putLong("Grows", end)); size(c, .45); measure(c); }
	private static final Species[] CROSSES = {Species.SMOKE_CAT, Species.MARBLE_CAT, Species.SUNSET_CAT, Species.SNOWLYNX_CAT, Species.LEOPARD_CAT, Species.NIGHT_CAT};
	private static boolean pair(Species a, Species b, Species x, Species y) { return a == x && b == y || a == y && b == x; }
	/** Whom two of them may have together, null: nobody. */
	static Species child(Species a, Species b, net.minecraft.util.math.random.Random r) {
		boolean pride = pair(a, b, Species.LION, Species.LIONESS); if (pride) return Species.LION_CUB; if (a == b) return a == Species.LION || a == Species.LIONESS || a == Species.LIGER ? null : a;
		if (pair(a, b, Species.LION, Species.TIGER) || pair(a, b, Species.LIONESS, Species.TIGER)) return Species.LIGER; if (pair(a, b, Species.SEAL, Species.WHITE_SEAL)) return r.nextBoolean() ? a : b; if (!a.cat() || !b.cat()) return null;
		Species x = pair(a, b, Species.MAINE_COON, Species.BLACK_CAT) ? Species.SMOKE_CAT : pair(a, b, Species.SIAMESE_CAT, Species.BENGAL_CAT) ? Species.MARBLE_CAT : pair(a, b, Species.GINGER_CAT, Species.CALICO_CAT) ? Species.SUNSET_CAT : pair(a, b, Species.MAINE_COON, Species.PERSIAN_CAT) ? Species.SNOWLYNX_CAT : pair(a, b, Species.BENGAL_CAT, Species.TABBY_CAT) ? Species.LEOPARD_CAT : pair(a, b, Species.BLACK_CAT, Species.RUSSIAN_BLUE) ? Species.NIGHT_CAT : null;
		if (x != null && r.nextInt(100) < 65) return x; if (x == null && r.nextInt(100) < 10) return CROSSES[r.nextInt(CROSSES.length)]; return r.nextBoolean() ? a : b;
	}
	private static boolean loves(Critter c) { return of(c).getLong("Love") > c.getWorld().getTime(); }
	static Critter mate(ServerWorld w, Critter a) {
		for (Critter b : w.getEntitiesByClass(Critter.class, a.getBoundingBox().expand(8), b -> b != a && b.isAlive() && b.isTame() && loves(b) && !young(b))) {
			Species s = child(a.species, b.species, w.random); if (s == null || !(Arachnophobia.CRITTERS.get(s).create(w, SpawnReason.BREEDING) instanceof Critter k)) continue;
			k.refreshPositionAndAngles((a.getX() + b.getX()) / 2, Math.max(a.getY(), b.getY()), (a.getZ() + b.getZ()) / 2, a.getYaw(), 0); if (Tamed.master(a) instanceof PlayerEntity p) k.tame(p); else k.setPersistent(); if (s != Species.LION_CUB) infant(k, CHILDHOOD); w.spawnEntity(k);
			long rest = w.getTime() + 20 * 60 * 5; for (Critter q : new Critter[] {a, b}) set(q, n -> { n.remove("Love"); n.putLong("Rest", rest); }); w.spawnParticles(ParticleTypes.HEART, k.getX(), k.getY() + .8, k.getZ(), 14, .6, .4, .6, 0); net.minecraft.entity.ExperienceOrbEntity.spawn(w, k.getPos(), 5); learn(a, 4); learn(b, 4); k.playAmbientSound();
			if (Tamed.master(a) instanceof PlayerEntity p) p.sendMessage(Text.translatable("pet." + Arachnophobia.ID + ".born", k.getName()), false); return k;
		}
		return null;
	}

	// ---- the hand

	/** What is done to a beast of one's own, null: nothing of this. */
	static ActionResult touch(Critter c, PlayerEntity p, Hand hand, ItemStack s) {
		if (!p.getUuid().equals(c.owner())) return null; boolean far = c.getWorld().isClient; NbtCompound n = of(c); long now = c.getWorld().getTime();
		if (s.getItem() instanceof DyeItem d) { int col = d.getColor().getEntityColor() & 0xFFFFFF; if (n.contains("Collar") && n.getInt("Collar") == col) return null; if (!far) { set(c, q -> q.putInt("Collar", col)); s.decrementUnlessCreative(1, p); c.playSound(SoundEvents.ITEM_DYE_USE, 1, 1); } return ActionResult.SUCCESS; }
		for (Plate a : Plate.values()) if (s.isOf(PLATES.get(a))) { if (plate(c) == a || young(c)) return ActionResult.PASS; if (!far) { Plate old = plate(c); set(c, q -> q.putString("Plate", a.name())); measure(c); s.decrementUnlessCreative(1, p); if (old != null) p.getInventory().offerOrDrop(new ItemStack(PLATES.get(old))); c.playSound(SoundEvents.ITEM_ARMOR_EQUIP_WOLF.value(), 1, 1); } return ActionResult.SUCCESS; }
		if (s.isOf(Items.SHEARS) && p.isSneaking() && (n.contains("Collar") || plate(c) != null || n.getBoolean("Howdah"))) { if (!far) { Plate old = plate(c); if (old != null) p.getInventory().offerOrDrop(new ItemStack(PLATES.get(old))); else if (n.getBoolean("Howdah")) p.getInventory().offerOrDrop(new ItemStack(item("war_howdah"))); set(c, q -> { if (old != null) q.remove("Plate"); else if (q.getBoolean("Howdah")) q.remove("Howdah"); else q.remove("Collar"); }); measure(c); c.playSound(SoundEvents.ENTITY_SHEEP_SHEAR, 1, 1); } return ActionResult.SUCCESS; }
		if (s.isOf(item("war_howdah")) && (c.species == Species.ELEPHANT || c.species == Species.MAMMOTH) && !howdah(c) && !young(c) && !c.laden()) { if (!far) { set(c, q -> q.putBoolean("Howdah", true)); measure(c); c.harness(); s.decrementUnlessCreative(1, p); c.playSound(SoundEvents.ENTITY_HORSE_SADDLE, 1, .6f); } return ActionResult.SUCCESS; }
		if (s.isOf(item("titan_serum"))) {
			if (far) return ActionResult.SUCCESS; if (giant(c) || young(c) || c.species.flies || level(c) < 5) { p.sendMessage(Text.translatable("pet." + Arachnophobia.ID + (giant(c) ? ".giant_already" : ".giant_no"), c.getName(), level(c)), true); return ActionResult.SUCCESS; }
			double to = Math.clamp(5.5 / c.species.height, 1.5, 3); if (!c.getWorld().isSpaceEmpty(c, c.getDimensions(c.getPose()).scaled((float) to).getBoxAt(c.getPos()).contract(.1).offset(0, .15, 0))) { p.sendMessage(Text.translatable("pet." + Arachnophobia.ID + ".giant_room"), true); return ActionResult.SUCCESS; }
			set(c, q -> q.putBoolean("Giant", true)); size(c, to); measure(c); c.heal(9999); c.harness(); s.decrementUnlessCreative(1, p); ServerWorld w = (ServerWorld) c.getWorld(); Fx.at(w, Fx.Kind.PILLAR, Fx.VENOM, c.getPos(), 3, 24); Fx.at(w, Fx.Kind.RING, Fx.VENOM, c.getPos().add(0, .1, 0), 7, 18); w.playSound(null, c.getBlockPos(), Arachnophobia.sound("h_scream"), net.minecraft.sound.SoundCategory.NEUTRAL, 1.2f, .6f); p.sendMessage(Text.translatable("pet." + Arachnophobia.ID + ".giant", c.getName()), false); return ActionResult.SUCCESS;
		}
		if (c.species.eats(s) && c.getHealth() >= c.getMaxHealth() && grows(c.species)) {
			if (young(c)) { if (!far) { set(c, q -> q.putLong("Grows", q.getLong("Grows") - CHILDHOOD / 10)); s.decrementUnlessCreative(1, p); c.playSound(SoundEvents.ENTITY_GENERIC_EAT.value(), .7f, 1.5f); ((ServerWorld) c.getWorld()).spawnParticles(ParticleTypes.HAPPY_VILLAGER, c.getX(), c.getBodyY(1), c.getZ(), 6, .3, .2, .3, 0); } return ActionResult.SUCCESS; }
			if (loves(c) || n.getLong("Rest") > now && !p.isCreative()) return null;
			if (c.getWorld() instanceof ServerWorld w) { set(c, q -> q.putLong("Love", now + 600)); s.decrementUnlessCreative(1, p); c.playSound(SoundEvents.ENTITY_GENERIC_EAT.value(), 1, 1); w.spawnParticles(ParticleTypes.HEART, c.getX(), c.getBodyY(1), c.getZ(), 6, .4, .2, .4, 0); mate(w, c); } return ActionResult.SUCCESS;
		}
		return null;
	}
	/** The hand goes over the back: hearts, a purr, and every half a minute it counts. */
	static void stroke(Critter c, PlayerEntity p) {
		if (!(c.getWorld() instanceof ServerWorld w)) return; w.sendEntityStatus(c, (byte) 101); w.spawnParticles(ParticleTypes.HEART, c.getX(), c.getBodyY(1) + .1, c.getZ(), 1, c.getWidth() * .3, .1, c.getWidth() * .3, 0);
		if (c.age % 3 == 0) c.playSound(c.species.cat() ? SoundEvents.ENTITY_CAT_PURR : c.species.hauls() ? SoundEvents.ENTITY_AXOLOTL_IDLE_AIR : SoundEvents.ENTITY_FOX_SNIFF, .7f, c.species.hauls() ? .7f : 1); NbtCompound n = of(c);
		if (!n.contains("Petted") || w.getTime() - n.getLong("Petted") > 600) { long now = w.getTime(); set(c, q -> q.putLong("Petted", now)); learn(c, 2); c.heal(2); if (p instanceof net.minecraft.server.network.ServerPlayerEntity q) Fear.add(q, .06f); }
		n = of(c); int lv = n.getInt("Level"); p.sendMessage(Text.translatable("pet." + Arachnophobia.ID + (lv >= TOP ? ".petted_top" : ".petted"), c.getName(), lv, n.getInt("Xp"), need(lv)), true);
	}

	// ---- once a second

	static void tick(Critter c, ServerWorld w) {
		NbtCompound n = c.getAttached(PET); long now = w.getTime();
		if (n != null && n.contains("Grows")) { double k = 1 - Math.clamp((n.getLong("Grows") - now) / (double) CHILDHOOD, 0, 1); if (k >= 1) { set(c, q -> q.remove("Grows")); size(c, 1); measure(c); } else if (c.age % 200 < 20) size(c, .45 + Math.round(k * 10) * .055); }
		if (!c.isTame() || c.species.exo()) return; if (n != null && loves(c)) { w.spawnParticles(ParticleTypes.HEART, c.getX(), c.getBodyY(1), c.getZ(), 1, .3, .1, .3, 0); if (c.age % 40 < 20) mate(w, c); }
		PlayerEntity p = Tamed.master(c); if (p == null || p.getWorld() != w) return; double d = c.squaredDistanceTo(p);
		if (d < 24 * 24) {
			long seen = n == null ? 0 : n.getLong("Seen"); if (seen != 0 && now - seen > 20 * 60 * 5 && !c.hasPassengers()) greet(c, w, p); if (now - seen > 200 || seen > now) set(c, q -> q.putLong("Seen", now));
		}
		if (c.species.cat() && !c.hasVehicle() && !c.stays() && d < 36 && p.getVehicle() instanceof Couch.Seat seat && seat.getPassengerList().size() == 1 && w.random.nextInt(4) == 0) c.startRiding(seat, true); // onto the knees
		if (howdah(c) && c.age % 60 < 20) { // the men in the tower have a ballista of their own
			LivingEntity t = null; double best = 26 * 26; for (LivingEntity e : Arsenal.around(w, p, c.getPos(), 26)) if (e instanceof net.minecraft.entity.mob.Monster m && e.squaredDistanceTo(c) < best && c.canSee(e)) { best = e.squaredDistanceTo(c); t = e; } if (t == null) return;
			var a = new net.minecraft.entity.projectile.ArrowEntity(w, c, new ItemStack(Items.ARROW), null); a.pickupType = net.minecraft.entity.projectile.PersistentProjectileEntity.PickupPermission.DISALLOWED; a.setOwner(p); a.setPosition(c.getX(), c.getY() + c.getHeight() + 1.4, c.getZ()); Vec3d v = Fx.middle(t).subtract(a.getPos()); a.setVelocity(v.x, v.y + v.horizontalLength() * .09, v.z, 2.6f, 1); a.setDamage(5); w.spawnEntity(a); c.playSound(SoundEvents.ITEM_CROSSBOW_SHOOT, 1.2f, .7f);
		}
	}
	/** You were away for long: it runs, jumps, and has kept something for you. */
	private static void greet(Critter c, ServerWorld w, PlayerEntity p) {
		if (!c.stays()) c.getNavigation().startMovingTo(p, 1.5); c.getJumpControl().setActive(); w.spawnParticles(ParticleTypes.HEART, c.getX(), c.getBodyY(1), c.getZ(), 8, .5, .3, .5, 0); c.playAmbientSound(); p.sendMessage(Text.translatable("pet." + Arachnophobia.ID + ".missed", c.getName()), true); learn(c, 3);
		if (young(c) || w.random.nextInt(5) > 1) return; Item[] gift = c.species.cat() ? new Item[] {Items.COD, Items.FEATHER, Items.STRING, Items.RABBIT_FOOT, Items.AMETHYST_SHARD} : c.species.hauls() || c.species.sea() ? new Item[] {Items.SALMON, Items.NAUTILUS_SHELL, Items.PRISMARINE_CRYSTALS, Items.SEA_PICKLE} : new Item[] {Items.BONE, Items.SWEET_BERRIES, Items.STICK, Items.GOLD_NUGGET, item("old_gear")}; c.dropStack(w, new ItemStack(gift[w.random.nextInt(gift.length)]), .4f);
	}

	/** A bed, a rug, a hearth it once sat on: at night it goes back there. */
	static boolean nice(net.minecraft.block.BlockState s) { String n = Registries.BLOCK.getId(s.getBlock()).getPath(); return n.equals("cat_bed") || n.equals("fur_rug") || n.startsWith("armchair_") || n.startsWith("sofa_") || n.startsWith("lounge_") || s.isIn(net.minecraft.registry.tag.BlockTags.BEDS) || s.isIn(net.minecraft.registry.tag.BlockTags.WOOL_CARPETS); }
	static void settled(Critter c) { for (BlockPos q : new BlockPos[] {c.getBlockPos(), c.getBlockPos().down()}) if (nice(c.getWorld().getBlockState(q))) { set(c, n -> n.putLong("Home", q.asLong())); c.getWorld().sendEntityStatus(c, (byte) 101); return; } }
	static final class Nest extends Goal {
		private final Critter me; private BlockPos home; private int wait;
		Nest(Critter c) { me = c; setControls(EnumSet.of(Control.MOVE)); }
		@Override public boolean canStart() { if (me.stays() || me.hasPassengers() || me.hasVehicle() || me.getTarget() != null || !me.getWorld().isNight() || !of(me).contains("Home")) return false; home = BlockPos.fromLong(of(me).getLong("Home")); PlayerEntity p = Tamed.master(me); return p != null && home.isWithinDistance(me.getPos(), 32) && home.isWithinDistance(p.getPos(), 40) && nice(me.getWorld().getBlockState(home)); }
		@Override public boolean shouldContinue() { return canStart(); }
		@Override public void stop() { me.getNavigation().stop(); }
		@Override public void tick() { if (home.isWithinDistance(me.getPos(), 1.1)) { me.getNavigation().stop(); return; } if (--wait > 0) return; wait = 20; me.getNavigation().startMovingTo(home.getX() + .5, home.getY() + .2, home.getZ() + .5, .9); }
	}
}
