package dev.center.arachnophobia;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import dev.center.arachnophobia.Brute.Act;
import dev.center.arachnophobia.Brute.Move;
import dev.center.arachnophobia.Critter.Species;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.CustomModelDataComponent;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.BiomeTags;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Rarity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameRules;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

/** 2.5: the mutants, their kings and the lords of the new arc. What each can do, whom it calls, where it is met and who comes after it. */
public final class Titans {
	private Titans() { }
	/** moves in the order of the clips; fury: what the second half of the fight adds; heir: who is called by what it leaves behind. */
	record Titan(List<Move> moves, int tone, int tier, char fury, Species heir, List<Supplier<EntityType<? extends MobEntity>>> court) { }
	private static final Map<Species, Titan> ALL = new EnumMap<>(Species.class);
	static Titan of(Species s) { return ALL.get(s); }
	public static boolean is(Species s) { return ALL.containsKey(s); }
	public static java.util.Set<Species> all() { return ALL.keySet(); }
	public static int moves(Species s) { return ALL.get(s).moves.size(); }
	/** 1: a king or a lord; 2: the last one of his world. */
	public static int tier(Species s) { Titan t = ALL.get(s); return t == null ? 0 : t.tier; }

	/** The same letters as in tools/v5/arrive25.py, where the clips are made: one alphabet for the blow and for how it looks. */
	private static Move move(char c, double r) {
		return switch (c) {
			case 'a' -> new Move(Act.ARC, 13, 13, 28, 0, r, 38, 1); case 's' -> new Move(Act.SLAM, 17, 17, 38, 0, r + 2, 100, 1.3f); case 'o' -> new Move(Act.SPIN, 13, 21, 30, 0, r, 110, .9f); case 'c' -> new Move(Act.CHARGE, 14, 34, 46, 6, 30, 120, 1.2f);
			case 'l' -> new Move(Act.LEAP, 23, 23, 34, 5, 20, 110, 1.3f); case 'r' -> new Move(Act.ROAR, 18, 18, 48, 0, 18, 230, .4f); case 'u' -> new Move(Act.SUMMON, 12, 12, 44, 0, 32, 480, 0); case 'b' -> new Move(Act.BEAM, 14, 44, 56, 4, 30, 140, .55f);
			case 'm' -> new Move(Act.METEOR, 20, 36, 44, 4, 36, 140, 1); case 'f' -> new Move(Act.BREATH, 18, 34, 46, 0, 15, 140, .45f); case 'k' -> new Move(Act.SPIKES, 17, 33, 44, 3, 24, 120, .8f); case 'x' -> new Move(Act.BLINK, 8, 8, 34, 4, 30, 140, 0);
			case 'g' -> new Move(Act.GUARD, 6, 40, 46, 0, 15, 260, 0); case 'v' -> new Move(Act.VORTEX, 12, 52, 60, 4, 28, 210, 1.1f); case 'i' -> new Move(Act.SHARDS, 17, 38, 48, 0, 15, 150, .9f); case 'h' -> new Move(Act.HOURS, 12, 48, 60, 3, 28, 160, .9f);
			case 'd' -> new Move(Act.DUST, 14, 30, 44, 0, 15, 180, .45f); case 'p' -> new Move(Act.PULL, 13, 29, 40, 5, 26, 120, .5f); case 't' -> new Move(Act.TONGUE, 14, 14, 38, 6, 22, 110, 1); case 'y' -> new Move(Act.SPIT, 16, 34, 44, 5, 30, 100, .5f);
			case 'n' -> new Move(Act.DARK, 12, 12, 44, 0, 32, 360, 0); case 'w' -> new Move(Act.ROOTS, 17, 17, 50, 3, 30, 130, .9f); case 'e' -> new Move(Act.BOMB, 16, 16, 36, 5, 28, 110, 1); case 'z' -> new Move(Act.BLAST, 40, 40, 60, 0, 11, 280, 2);
			case 'j' -> new Move(Act.ARROWS, 16, 34, 46, 6, 42, 80, .6f); case 'q' -> new Move(Act.FIRE, 14, 38, 44, 5, 36, 100, .8f); default -> throw new IllegalArgumentException("move " + c);
		};
	}
	@SafeVarargs private static void set(Species s, String moves, double reach, int tone, int tier, char fury, Species heir, Supplier<EntityType<? extends MobEntity>>... court) {
		List<Move> l = new ArrayList<>(); for (char c : moves.toCharArray()) l.add(move(c, reach)); ALL.put(s, new Titan(List.copyOf(l), tone, tier, fury, heir, List.of(court)));
	}
	private static Supplier<EntityType<? extends MobEntity>> c(Species s) { return () -> Arachnophobia.CRITTERS.get(s); }
	static {
		set(Species.MUTANTZOMBIE, "aslru", 8.8, 0x7FC04A, 0, 'm', Species.STOCKGIANT, () -> EntityType.ZOMBIE, () -> EntityType.HUSK);
		set(Species.MUTANTSKELETON, "jaxku", 7.7, Fx.BONE, 0, 'r', Species.SKELETONKING, () -> EntityType.SKELETON);
		set(Species.SKELETONKING, "asuonkj", 10.4, 0xB070FF, 1, 'x', Species.WYRM, () -> EntityType.SKELETON, () -> EntityType.STRAY, () -> EntityType.WITHER_SKELETON);
		set(Species.MUTANTCREEPER, "acszd", 6.9, 0x6CE04A, 0, 'm', Species.CREEPERKING);
		set(Species.CREEPERKING, "asczmr", 8.4, 0x78D8FF, 1, 'l', null);
		set(Species.MUTANTENDER, "aoxbg", 9.7, 0xB060F0, 0, 'h', Species.ENDERKING);
		set(Species.ENDERKING, "asxvbu", 11.1, 0xC070FF, 1, 'h', Species.ENDDRAGON, () -> EntityType.ENDERMAN);
		set(Species.MUTANTRAIDER, "asctr", 9.4, 0xC8B8A0, 1, 'x', Species.PIGLINKING);
		set(Species.WYRM, "asoclmk", 11.6, Fx.BLOOD, 2, 's', Species.ABYSSLORD);
		set(Species.GREATKNIGHT, "asgcbo", 10.7, 0x8FC0FF, 1, 'x', Species.WYRM);
		set(Species.STOCKGIANT, "asclr", 8.9, 0xC09060, 0, 'm', Species.GREATKNIGHT);
		set(Species.SCARABLORD, "aosukdb", 9.5, Fx.GOLD, 1, 'l', null, () -> Arachnophobia.type(Kind.SCARAB));
		set(Species.GOLDFACE, "asbhrm", 9.2, 0xF0C040, 1, 's', null);
		set(Species.TOWERKEEPER, "asmvbn", 8.6, 0x60D0FF, 1, 'r', null);
		set(Species.GOBLINSHAMAN, "aqwxu", 6.9, 0x70E050, 0, 'r', Species.DREAMFLOWER, c(Species.GOBLINGUARD), c(Species.GOBLINHUNTER));
		set(Species.DREAMFLOWER, "awdvy", 8.9, 0xE070D8, 1, 's', null);
		set(Species.SNOWAPE, "alseir", 9.1, Fx.ICE, 0, 'm', null);
		set(Species.HOLLOWSNOWMAN, "aiyse", 7.0, Fx.ICE, 0, 'r', null);
		set(Species.RUBYCRAB, "asbov", 8.0, 0xF04060, 0, 'm', Species.ABYSSLORD);
		set(Species.DIAMONDCRAB, "asicg", 8.0, 0x80E8FF, 0, 'r', Species.ISLEKAIJU);
		set(Species.GOLDCRAB, "asmco", 8.4, Fx.GOLD, 0, 'm', Species.ISLEKAIJU);
		set(Species.MUTANTBLAZE, "aqocf", 7.7, Fx.CINDER, 0, 'm', Species.BLAZEKING);
		set(Species.BLAZEKING, "asqfmu", 10.6, Fx.CINDER, 1, 's', Species.SATAN, () -> EntityType.BLAZE);
		set(Species.PIGLINKING, "asoctur", 11.1, Fx.GOLD, 1, 'x', Species.SATAN, () -> EntityType.ZOMBIFIED_PIGLIN);
		set(Species.SATAN, "asfqmkun", 12.6, 0xFF4020, 2, 's', null, () -> EntityType.BLAZE, () -> EntityType.WITHER_SKELETON);
		set(Species.MUTANTANGEL, "acoqg", 9.4, 0xFFE9A8, 0, 'l', Species.ARCHANGEL);
		set(Species.ARCHANGEL, "asobch", 11.0, 0xFFE9A8, 1, 'x', Species.SERAPH);
		set(Species.SERAPH, "abqmho", 9.9, 0xFFE9A8, 1, 's', Species.SKYLORD);
		set(Species.SKYLORD, "asbmhvu", 11.7, 0xFFF0C0, 2, 'l', null, c(Species.MUTANTANGEL));
		set(Species.ABYSSLORD, "asptwnu", 11.3, 0x40C8A8, 2, 'h', null, () -> EntityType.DROWNED);
		set(Species.ISLEKAIJU, "asfrmv", 11.0, 0x40C8D8, 2, 'r', null);
		set(Species.ENDDRAGON, "asfclbm", 11.9, 0xB060F0, 2, 's', null);
	}

	private static Item CALL;
	static void register() {
		CALL = Content.item("titan_call", Call::new, new Item.Settings().rarity(Rarity.EPIC).maxCount(1).fireproof());
		net.minecraft.registry.Registry.register(net.minecraft.registry.Registries.ITEM_GROUP, Arachnophobia.id("titans"), net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup.builder().displayName(Text.translatable("itemGroup.arachnophobia.titans")).icon(() -> call(Species.WYRM)).entries((c, e) -> { for (Species s : ALL.keySet()) { e.add(call(s)); e.add(net.minecraft.registry.Registries.ITEM.get(Arachnophobia.id(s.id() + "_spawn_egg"))); } }).build());
		ServerTickEvents.END_WORLD_TICK.register(w -> { if (w.getTime() % 200 == 0) for (ServerPlayerEntity p : List.copyOf(w.getPlayers())) if (w.random.nextInt(70) == 0) visit(w, p, false); });
		ServerLivingEntityEvents.AFTER_DEATH.register((dead, by) -> {
			if (!(dead instanceof Brute b) || !(dead.getWorld() instanceof ServerWorld w) || !(by.getAttacker() instanceof ServerPlayerEntity)) return;
			if (b.species == Species.SIEGEBREAKER) { BlockPos at = b.getBlockPos(); Arsenal.later(t -> { if (t < 90) return true; march(w, at); return false; }); return; }
			Titan t = of(b.species); if (t != null && t.heir != null && (t.tier > 0 || w.random.nextInt(5) < 3)) { var e = b.dropStack(w, call(t.heir), 1); if (e != null) { e.setInvulnerable(true); e.setGlowing(true); } }
		});
	}
	/** They know what gold is and have no use for coins: one bar, and something comes out of the apron or out of the sleeve. */
	static boolean barter(Critter g, net.minecraft.entity.player.PlayerEntity p, ItemStack gold) {
		if (!gold.isOf(net.minecraft.item.Items.GOLD_INGOT) || g.getTarget() != null) return false; if (!(g.getWorld() instanceof ServerWorld w)) return true;
		Item[] l = switch (g.species) { case GOBLINCOOK -> new Item[] {net.minecraft.item.Items.RABBIT_STEW, net.minecraft.item.Items.MUSHROOM_STEW, net.minecraft.item.Items.GOLDEN_CARROT, net.minecraft.item.Items.COOKED_PORKCHOP, net.minecraft.item.Items.HONEY_BOTTLE, Content.VENISON}; case GOBLINELDER -> new Item[] {net.minecraft.item.Items.EXPERIENCE_BOTTLE, net.minecraft.item.Items.ENDER_PEARL, net.minecraft.item.Items.GHAST_TEAR, net.minecraft.item.Items.PHANTOM_MEMBRANE, Content.ICHOR, net.minecraft.item.Items.NAME_TAG}; case GOBLINCUB -> new Item[] {net.minecraft.item.Items.SLIME_BALL, net.minecraft.item.Items.BONE, net.minecraft.item.Items.FEATHER, net.minecraft.item.Items.SNOWBALL}; default -> new Item[] {net.minecraft.item.Items.ARROW, net.minecraft.item.Items.LEATHER, net.minecraft.item.Items.IRON_INGOT, net.minecraft.item.Items.GUNPOWDER}; };
		gold.decrementUnlessCreative(1, p); g.playSound(SoundEvents.ENTITY_PIGLIN_ADMIRING_ITEM, 1, g.species.key()); g.getLookControl().lookAt(p); Item what = l[w.random.nextInt(l.length)]; int many = what == net.minecraft.item.Items.ARROW ? 12 : g.species == Species.GOBLINCOOK ? 1 : 1 + w.random.nextInt(2); int due = g.age + 30;
		Arsenal.later(x -> { if (!g.isAlive()) return false; if (g.age < due) return true; var e = g.dropStack(w, new ItemStack(what, Math.min(many, what.getMaxCount())), 1); if (e != null) { Vec3d v = p.getPos().subtract(g.getPos()).normalize().multiply(.25); e.setVelocity(v.x, .2, v.z); } w.spawnParticles(net.minecraft.particle.ParticleTypes.HAPPY_VILLAGER, g.getX(), g.getBodyY(1), g.getZ(), 6, .3, .2, .3, 0); return false; }); return true;
	}
	/** The engine is broken, and the one who pushed it steps over the wreck. */
	static boolean march(ServerWorld w, BlockPos at) {
		Critter c = Banner.enlist(w, Species.MUTANTRAIDER, at, 12, null); if (c == null) c = Banner.enlist(w, Species.MUTANTRAIDER, at, 30, null); if (c == null) return false;
		arrive(w, c, "message.arachnophobia_nightmare.titan.raid"); w.playSound(null, at, SoundEvents.EVENT_RAID_HORN.value(), SoundCategory.HOSTILE, 60, .7f); return true;
	}
	private static void arrive(ServerWorld w, Critter c, String say) {
		Fx.at(w, Fx.Kind.PILLAR, c.tone(), c.getPos(), 2.6, 40); Fx.at(w, Fx.Kind.RING, c.tone(), c.getPos(), 14, 26); w.playSound(null, c.getBlockPos(), Arachnophobia.sound("roar_" + c.species.voice()), SoundCategory.HOSTILE, 5, .7f);
		for (ServerPlayerEntity p : w.getPlayers(p -> p.squaredDistanceTo(c) < 96 * 96)) { p.sendMessage(Text.translatable(say, c.getDisplayName()).formatted(Formatting.DARK_RED, Formatting.BOLD), true); Net.send(p, new Net.Shake(c.getX(), c.getY(), c.getZ(), 1)); }
	}

	// ---- met by chance
	private static List<Species> here(ServerWorld w, BlockPos at) {
		if (w.getRegistryKey() == World.NETHER) return List.of(Species.MUTANTBLAZE); if (w.getRegistryKey() == World.END) return List.of(Species.MUTANTENDER); if (w.getRegistryKey() != World.OVERWORLD) return List.of();
		RegistryEntry<Biome> b = w.getBiome(at); boolean night = w.isNight(); List<Species> l = new ArrayList<>();
		if (b.isIn(BiomeTags.IS_BEACH)) l.addAll(List.of(Species.RUBYCRAB, Species.DIAMONDCRAB, Species.GOLDCRAB));
		if (b.value().isCold(at, w.getSeaLevel())) l.addAll(List.of(Species.SNOWAPE, Species.HOLLOWSNOWMAN));
		if (at.getY() > 130 && !night) l.add(Species.MUTANTANGEL);
		if (night) { l.addAll(List.of(Species.MUTANTZOMBIE, Species.MUTANTSKELETON, Species.MUTANTCREEPER)); if (w.random.nextInt(3) == 0) l.add(Species.MUTANTENDER); if (b.isIn(BiomeTags.IS_FOREST) || b.matchesKey(net.minecraft.world.biome.BiomeKeys.SWAMP)) l.add(Species.GOBLINSHAMAN); }
		return l;
	}
	/** One of the mutants that belong to this place comes for him. now: for the tests, no questions asked. */
	public static Critter visit(ServerWorld w, ServerPlayerEntity p, boolean now) {
		if (!now && (p.isCreative() || p.isSpectator() || !p.isAlive() || !w.getGameRules().getBoolean(Omens.EVENTS) || !w.getGameRules().getBoolean(GameRules.DO_MOB_SPAWNING) || w.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL || w.getServer().getOverworld().getTimeOfDay() / 24000 < 3)) return null;
		if (w.getRegistryKey() == World.OVERWORLD && !now && !w.isSkyVisible(p.getBlockPos()) || !w.getEntitiesByClass(MobEntity.class, new Box(p.getBlockPos()).expand(128, 96, 128), Lords::is).isEmpty()) return null;
		List<Species> l = here(w, p.getBlockPos()); if (l.isEmpty()) return null; Species s = l.get(w.random.nextInt(l.size()));
		for (int i = 0; i < 30; i++) {
			double a = w.random.nextDouble() * 6.283, d = 28 + w.random.nextDouble() * 14; BlockPos b = BlockPos.ofFloored(p.getX() + Math.cos(a) * d, p.getY(), p.getZ() + Math.sin(a) * d); if (!w.shouldTickEntity(b)) continue;
			b = w.getDimension().hasCeiling() ? Brute.ground(w, b.up(3)) : w.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, b); if (b == null || !w.getFluidState(b.down()).isEmpty() || Math.abs(b.getY() - p.getY()) > 16 || b.getY() <= w.getBottomY() + 1) continue;
			Critter c = raise(w, s, Vec3d.ofBottomCenter(b), SpawnReason.EVENT); if (c == null) continue;
			c.addCommandTag(Brute.WANDERER); c.setTarget(p); arrive(w, c, "message.arachnophobia_nightmare.titan.near"); return c;
		}
		return null;
	}
	private static Critter raise(ServerWorld w, Species s, Vec3d at, SpawnReason why) {
		Critter c = Arachnophobia.CRITTERS.get(s).create(w, why); if (c == null) return null; c.refreshPositionAndAngles(at.x, at.y + .1, at.z, w.random.nextFloat() * 360, 0);
		if (!w.isSpaceEmpty(c, c.getBoundingBox().contract(.2, 0, .2).offset(0, 1.2, 0)) && !clearing(w, c)) return null; w.spawnEntity(c); return c;
	}
	/** A tree or two is no obstacle to somebody who is taller than they are. */
	private static boolean clearing(ServerWorld w, Critter c) {
		Box b = c.getBoundingBox().contract(.2, 0, .2).offset(0, 1.2, 0); for (BlockPos p : BlockPos.iterate(BlockPos.ofFloored(b.minX, b.minY, b.minZ), BlockPos.ofFloored(b.maxX, b.maxY, b.maxZ))) { BlockState s = w.getBlockState(p); if (!s.getCollisionShape(w, p).isEmpty() && !soft(s)) return false; }
		return w.getGameRules().getBoolean(GameRules.DO_MOB_GRIEFING);
	}
	private static boolean soft(BlockState s) { return s.isIn(BlockTags.LEAVES) || s.isIn(BlockTags.LOGS) || s.isReplaceable() || s.isIn(BlockTags.SNOW) || s.isIn(BlockTags.FLOWERS); }
	/** Woods do not stop it; what people have built is another matter, see Instinct.breach. */
	static void trample(ServerWorld w, Brute b) {
		if (!w.getGameRules().getBoolean(GameRules.DO_MOB_GRIEFING)) return; Box q = b.getBoundingBox().expand(1, 0, 1); int left = 30;
		for (BlockPos p : BlockPos.iterate(BlockPos.ofFloored(q.minX, q.minY + .2, q.minZ), BlockPos.ofFloored(q.maxX, q.maxY, q.maxZ))) { BlockState s = w.getBlockState(p); if (s.isAir() || !(s.isIn(BlockTags.LEAVES) || s.isIn(BlockTags.LOGS))) continue; w.breakBlock(p, false, b); if (--left == 0) return; }
	}

	// ---- called
	public static ItemStack call(Species s) { ItemStack k = new ItemStack(CALL); k.set(DataComponentTypes.CUSTOM_MODEL_DATA, new CustomModelDataComponent(List.of(), List.of(), List.of(s.id()), List.of())); k.set(DataComponentTypes.ITEM_NAME, Text.translatable("item.arachnophobia_nightmare.titan_call.of", Text.translatable("entity.arachnophobia_nightmare." + s.id()))); return k; }
	static Species called(ItemStack k) { CustomModelDataComponent c = k.get(DataComponentTypes.CUSTOM_MODEL_DATA); if (c != null && !c.strings().isEmpty()) for (Species s : ALL.keySet()) if (s.id().equals(c.strings().getFirst())) return s; return null; }
	public static final class Call extends Item {
		public Call(Settings s) { super(s); }
		@Override public void appendTooltip(ItemStack k, TooltipContext c, List<Text> t, TooltipType type) { t.add(Text.translatable("tooltip.arachnophobia_nightmare.titan_call").formatted(Formatting.GRAY)); }
		@Override public ActionResult useOnBlock(ItemUsageContext c) {
			if (!(c.getWorld() instanceof ServerWorld w) || !(c.getPlayer() instanceof ServerPlayerEntity p)) return ActionResult.SUCCESS; Species s = called(c.getStack()); if (s == null) return ActionResult.FAIL;
			if (w.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) return ActionResult.FAIL;
			Vec3d d = p.getPos().subtract(Vec3d.ofBottomCenter(c.getBlockPos())).multiply(-1, 0, -1).normalize(), at = Vec3d.ofBottomCenter(c.getBlockPos().up()).add(d.multiply(s.width * .5 + 5)); BlockPos g = Brute.ground(w, BlockPos.ofFloored(at).up(3));
			Critter b = g == null ? null : raise(w, s, Vec3d.ofBottomCenter(g), SpawnReason.TRIGGERED); if (b == null) { p.sendMessage(Text.translatable("message.arachnophobia_nightmare.titan.room").formatted(Formatting.GRAY), true); return ActionResult.FAIL; }
			b.addCommandTag(Brute.LORD); b.setTarget(p); arrive(w, b, "message.arachnophobia_nightmare.titan.called"); c.getStack().decrementUnlessCreative(1, p); return ActionResult.SUCCESS;
		}
	}
}
