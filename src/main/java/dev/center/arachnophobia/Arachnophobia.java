package dev.center.arachnophobia;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

import dev.center.arachnophobia.Kind.Habitat;
import dev.center.arachnophobia.Kind.Tier;
import dev.center.arachnophobia.world.WorldGen;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

public class Arachnophobia implements ModInitializer {
	public static final String ID = "arachnophobia_nightmare";
	public static final RegistryKey<World> WEB_WORLD = RegistryKey.of(RegistryKeys.WORLD, id("web_world")), CINDER_WILDS = RegistryKey.of(RegistryKeys.WORLD, id("cinder_wilds")), UNDERGROWTH = RegistryKey.of(RegistryKeys.WORLD, id("undergrowth"));
	public static final Map<Kind, EntityType<SpiderMob>> TYPES = new EnumMap<>(Kind.class);
	public static final Map<Critter.Species, EntityType<Critter>> CRITTERS = new EnumMap<>(Critter.Species.class);
	private static final Map<String, SoundEvent> SOUNDS = new HashMap<>();
	public static EntityType<WebShot> WEB_SHOT;

	/** What lives in the sea is counted with the sea. */
	public static SpawnGroup group(Critter.Species sp) { return sp.fish() ? SpawnGroup.WATER_AMBIENT : sp.sea() ? SpawnGroup.WATER_CREATURE : sp.hostile ? SpawnGroup.MONSTER : SpawnGroup.CREATURE; }
	public static Identifier id(String path) { return Identifier.of(ID, path); }
	/** A name nobody recorded is no reason to stop a server. */
	/** Who comes when this one is called. */
	/** The path finder never ticks off a step for a body whose width is a whole number: it stands there for ever. */
	private static float girth(float w) { return w == Math.rint(w) ? w - .02f : w; }
	public static EntityType<? extends net.minecraft.entity.mob.MobEntity> type(Kind k) { return k.heir() == null ? TYPES.get(k) : CRITTERS.get(k.heir()); }
	public static SoundEvent sound(String name) { SoundEvent s = SOUNDS.get(name); if (s == null) { System.err.println("[Arachnophobia] no sound " + name); return SOUNDS.get("slam"); } return s; }

	@Override
	public void onInitialize() {
		for (String s : Sounds.ALL) SOUNDS.put(s, Registry.register(Registries.SOUND_EVENT, id(s), SoundEvent.of(id(s))));

		for (Kind kind : Kind.HERE) {
			RegistryKey<EntityType<?>> key = RegistryKey.of(RegistryKeys.ENTITY_TYPE, id(kind.id()));
			EntityType.Builder<SpiderMob> b = EntityType.Builder.<SpiderMob>create((t, w) -> new SpiderMob(t, w, kind), SpawnGroup.MONSTER)
					.dimensions(girth(kind.width), kind.height).maxTrackingRange(kind.tier == Tier.COLOSSAL ? 16 : kind.boss ? 12 : 8).trackingTickInterval(kind.boss ? 1 : 2);
			if (kind == Kind.EMBER || kind.boss) b.makeFireImmune();
			EntityType<SpiderMob> type = Registry.register(Registries.ENTITY_TYPE, key, b.build(key));
			TYPES.put(kind, type);
			FabricDefaultAttributeRegistry.register(type, HostileEntity.createHostileAttributes()
					.add(EntityAttributes.MAX_HEALTH, kind.health).add(EntityAttributes.ATTACK_DAMAGE, kind.damage)
					.add(EntityAttributes.MOVEMENT_SPEED, kind.speed).add(EntityAttributes.FOLLOW_RANGE, kind.follow)
					.add(EntityAttributes.ARMOR, kind == Kind.BULWARK ? 10 : kind.tier == Tier.COLOSSAL ? 8 : kind.boss ? 5 : 0)
					.add(EntityAttributes.KNOCKBACK_RESISTANCE, kind.width >= 2 ? 1.0 : 0.0).add(EntityAttributes.STEP_HEIGHT, kind.tier == Tier.COLOSSAL ? 3.1 : kind.width >= 2 ? 2.0 : 1.0));
		}
		for (Critter.Species sp : Critter.Species.values()) {
			RegistryKey<EntityType<?>> key = RegistryKey.of(RegistryKeys.ENTITY_TYPE, id(sp.id()));
			EntityType.Builder<Critter> b = EntityType.Builder.<Critter>create((t, w) -> sp.mini ? new Brute(t, w, sp) : sp.folk() ? new Folk(t, w, sp) : new Critter(t, w, sp), group(sp)).dimensions(girth(sp.width), sp.height).maxTrackingRange(sp.mini ? 12 : 8);
			if (sp.fireproof() || sp.mini) b.makeFireImmune();
			EntityType<Critter> type = Registry.register(Registries.ENTITY_TYPE, key, b.build(key));
			CRITTERS.put(sp, type);
			FabricDefaultAttributeRegistry.register(type, net.minecraft.entity.mob.MobEntity.createMobAttributes().add(EntityAttributes.MAX_HEALTH, sp.health).add(EntityAttributes.ATTACK_DAMAGE, sp.damage)
					.add(EntityAttributes.MOVEMENT_SPEED, sp.speed).add(EntityAttributes.FOLLOW_RANGE, sp.mini || sp.golem() ? 40 : 28).add(EntityAttributes.TEMPT_RANGE, 10).add(EntityAttributes.ARMOR, sp.armor())
					.add(EntityAttributes.KNOCKBACK_RESISTANCE, sp.mini ? 1 : sp.width >= 1.6f ? .7 : 0).add(EntityAttributes.STEP_HEIGHT, sp.mini || sp.height > 2.2f ? 1.1 : .6));
		}
		RegistryKey<EntityType<?>> shot = RegistryKey.of(RegistryKeys.ENTITY_TYPE, id("web_shot"));
		WEB_SHOT = Registry.register(Registries.ENTITY_TYPE, shot, EntityType.Builder.<WebShot>create(WebShot::new, SpawnGroup.MISC).dimensions(.4f, .4f).maxTrackingRange(6).trackingTickInterval(5).build(shot));

		Net.register(); // the messages first: what is registered below already listens to them
		Content.register();
		Fear.register();
		Story.register();
		EndEvent.register();
		Suits.register();
		Gift.register(); Brews.register(); Omens.register(); Orders.register(); Vigor.register(); Womb.register(); Loom.register(); Titans.register(); Hardship.register(); Trophy.register(); Falseface.register(); Elsewhere.register(); LastNight.register(); Folk.init(); Tasks.register(); Siege.register(); Banner.register(); Lords.register(); Nemesis.register(); Dread.register(); War.register(); Mastery.register(); Mate.register(); Shift.register(); Drill.register(); Mend.register(); Feuds.register();
		WorldGen.register();
		net.fabricmc.loader.api.FabricLoader.getInstance().getModContainer(ID).ifPresent(m -> net.fabricmc.fabric.api.resource.ResourceManagerHelper.registerBuiltinResourcePack(id("depths"), m, net.minecraft.text.Text.translatable("pack.arachnophobia_nightmare.depths"), System.getProperty("arachnophobia.test", "").contains("depths") ? net.fabricmc.fabric.api.resource.ResourcePackActivationType.ALWAYS_ENABLED : net.fabricmc.fabric.api.resource.ResourcePackActivationType.NORMAL));
		net.fabricmc.fabric.api.event.player.UseBlockCallback.EVENT.register((player, world, hand, hit) -> { // a mere spark does not wake the other way out of a web frame
			net.minecraft.item.ItemStack s = player.getStackInHand(hand);
			if (!s.isOf(net.minecraft.item.Items.FIRE_CHARGE) || !world.getBlockState(hit.getBlockPos()).isOf(Content.WEB_FRAME) || player.isSpectator()) return net.minecraft.util.ActionResult.PASS;
			if (world instanceof net.minecraft.server.world.ServerWorld w) {
				player.sendMessage(net.minecraft.text.Text.translatable("message.arachnophobia_nightmare.need_ember_heart"), true);
			}
			return net.minecraft.util.ActionResult.SUCCESS;
		});
	}
}
