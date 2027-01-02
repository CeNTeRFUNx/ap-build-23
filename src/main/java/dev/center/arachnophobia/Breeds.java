package dev.center.arachnophobia;

import java.util.UUID;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;

/** 3.1: kinds of the game's own creatures. Who is what follows from his number, so server and client agree without a word. What they look like: client Finery. */
public final class Breeds {
	private Breeds() { }
	/** 0: as he always was. Cow: 1 highland, 2 bell, 3 bison. Pig: 1 boar, 2 curly. Chicken: 1 rooster, 2 crested. Sheep: 1 ram. Zombie: 1 miner, 2 farmer, 3 pierced, 4 hooded. Skeleton: 1 hooded with a quiver, 2 horned helmet, 3 overgrown. Creeper: 1 mushrooms, 2 antlers of twigs, 3 powder sacks. Spider: 1 eggs, 2 thorns, 3 crystals. */
	public static int kind(EntityType<?> t, UUID id) {
		int n = t == EntityType.COW || t == EntityType.SKELETON || t == EntityType.CREEPER || t == EntityType.SPIDER ? 3 : t == EntityType.PIG || t == EntityType.CHICKEN ? 2 : t == EntityType.SHEEP ? 1 : t == EntityType.ZOMBIE ? 4 : 0; if (n == 0) return 0;
		int h = Math.floorMod(id.hashCode() * 31 >> 5, 100); return h < 38 ? 0 : 1 + (h - 38) * n / 62;
	}
	static void register() {
		ServerEntityEvents.ENTITY_LOAD.register((e, w) -> { if (!(e instanceof LivingEntity m)) return; int k = kind(m.getType(), m.getUuid()); if (k == 0) return; EntityType<?> t = m.getType();
			if (t == EntityType.COW && k == 3) more(m, EntityAttributes.MAX_HEALTH, .6, true); if (t == EntityType.PIG && k == 1) more(m, EntityAttributes.MAX_HEALTH, .5, true); if (t == EntityType.ZOMBIE && k == 1) more(m, EntityAttributes.ARMOR, 5, false); if (t == EntityType.ZOMBIE && k == 4) more(m, EntityAttributes.MOVEMENT_SPEED, .18, true);
			if (t == EntityType.SKELETON && k == 2) { more(m, EntityAttributes.MAX_HEALTH, .4, true); more(m, EntityAttributes.ARMOR, 4, false); } if (t == EntityType.SPIDER && k == 2) more(m, EntityAttributes.ATTACK_DAMAGE, .5, true); if (t == EntityType.SPIDER && k == 3) more(m, EntityAttributes.ARMOR, 6, false); if (t == EntityType.CREEPER && k == 2) more(m, EntityAttributes.MOVEMENT_SPEED, .15, true); });
		ServerLivingEntityEvents.AFTER_DEATH.register((m, s) -> { if (!(m.getWorld() instanceof ServerWorld w) || m.isBaby() || !(s.getAttacker() instanceof net.minecraft.entity.player.PlayerEntity)) return; int k = kind(m.getType(), m.getUuid()); EntityType<?> t = m.getType(); if (k == 0) return; var r = m.getRandom(); Item i = null; int n = 1;
			if (t == EntityType.COW) { i = k == 1 ? Items.BROWN_WOOL : k == 2 ? r.nextInt(3) == 0 ? Items.GOLD_NUGGET : null : Items.LEATHER; n = 1 + r.nextInt(2); } else if (t == EntityType.PIG) { i = k == 1 ? Items.BONE : Items.PORKCHOP; } else if (t == EntityType.CHICKEN) { i = Items.FEATHER; n = 1 + r.nextInt(3); } else if (t == EntityType.SHEEP) i = r.nextInt(4) == 0 ? Items.GOAT_HORN : Items.BONE;
			else if (t == EntityType.ZOMBIE) { i = switch (k) { case 1 -> r.nextInt(3) == 0 ? Items.RAW_IRON : Items.COAL; case 2 -> r.nextBoolean() ? Items.WHEAT : Items.CARROT; case 3 -> Items.ARROW; default -> Items.STRING; }; n = 1 + r.nextInt(2); } else if (t == EntityType.SKELETON) { i = k == 1 ? Items.ARROW : k == 2 ? r.nextInt(3) == 0 ? Items.IRON_INGOT : null : Items.MOSS_BLOCK; n = k == 1 ? 2 + r.nextInt(4) : 1; }
			else if (t == EntityType.CREEPER) { i = k == 1 ? r.nextBoolean() ? Items.RED_MUSHROOM : Items.BROWN_MUSHROOM : k == 2 ? Items.STICK : Items.GUNPOWDER; n = 1 + r.nextInt(3); } else if (t == EntityType.SPIDER) { i = k == 1 ? Items.SPIDER_EYE : k == 2 ? Items.STRING : Items.AMETHYST_SHARD; n = 1 + r.nextInt(2); }
			if (i != null) m.dropStack(w, new ItemStack(i, n)); });
	}
	private static void more(LivingEntity m, RegistryEntry<EntityAttribute> a, double v, boolean part) { var i = m.getAttributeInstance(a); var id = Arachnophobia.id("breed"); if (i == null || i.hasModifier(id)) return; i.addPersistentModifier(new EntityAttributeModifier(id, v, part ? EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE : EntityAttributeModifier.Operation.ADD_VALUE)); if (a == EntityAttributes.MAX_HEALTH) m.setHealth(m.getMaxHealth()); }
}
