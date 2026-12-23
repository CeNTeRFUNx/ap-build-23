package dev.center.arachnophobia;

import com.mojang.serialization.Codec;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/** The Lullaby: eight pages somebody wrote before you, in your own hand. Chapters only go forward; what you skip is written in behind you. */
public final class Story {
	private Story() { }

	public static final int DREAM = 1, FLOOR = 2, KEY = 3, THREAD = 4, CHOIR = 5, SLEEPER = 6, LID = 7, LULLABY = 8;
	private static final AttachmentType<Integer> CHAPTER = AttachmentRegistry.<Integer>builder().persistent(Codec.INT).copyOnDeath().initializer(() -> 0).buildAndRegister(Arachnophobia.id("chapter"));
	private static final AttachmentType<Long> HEADS = AttachmentRegistry.<Long>builder().persistent(Codec.LONG).copyOnDeath().initializer(() -> 0L).buildAndRegister(Arachnophobia.id("heads"));

	static void register() {
		ServerLivingEntityEvents.AFTER_DEATH.register((e, source) -> { if (e.getWorld() instanceof ServerWorld w) fallen(w, e); });
		ServerPlayConnectionEvents.JOIN.register((h, sender, server) -> server.execute(() -> Net.send(h.player, new Net.Tale(get(h.player), 0))));
	}

	public static int get(ServerPlayerEntity p) { return p.getAttachedOrCreate(CHAPTER); }

	public static void reach(ServerPlayerEntity p, int chapter) {
		if (chapter <= get(p)) return;
		boolean first = get(p) == 0;
		p.setAttached(CHAPTER, chapter);
		if (first) { p.giveOrDropStack(new ItemStack(Content.JOURNAL)); p.giveOrDropStack(new ItemStack(Content.GUIDE)); }
		if (chapter == LULLABY) { p.giveOrDropStack(new ItemStack(Content.LULLABY_BOX)); Fear.add(p, 1); Fear.protect(p, 20 * 34); }
		Net.send(p, new Net.Tale(chapter, chapter == LULLABY ? 3 : 1));
	}

	/** Once a second for every player. */
	static void tick(ServerPlayerEntity p, ServerWorld world, boolean lair) {
		int at = get(p);
		if (at < DREAM && (p.isSleeping() || p.age > 200 && !world.getEntitiesByClass(SpiderMob.class, p.getBoundingBox().expand(20), e -> !e.isTame()).isEmpty())) reach(p, DREAM);
		if (at < FLOOR && at > 0 && lair) reach(p, FLOOR);
		if (at < KEY && at > 0 && p.getInventory().containsAny(s -> s.isOf(Materials.KEY))) reach(p, KEY);
		if (at < THREAD && world.getRegistryKey() == Arachnophobia.WEB_WORLD) reach(p, THREAD);
	}

	private static void fallen(ServerWorld w, LivingEntity e) {
		int id = e instanceof SpiderMob s && s.kind.boss ? s.kind.ordinal() : e instanceof Brute b ? 50 + b.species.ordinal() % 12 : -1;
		if (id < 0) return;
		for (ServerPlayerEntity p : w.getPlayers(q -> q.squaredDistanceTo(e) < 96 * 96)) {
			if (get(p) >= THREAD) { long heads = p.getAttachedOrCreate(HEADS) | 1L << id; p.setAttached(HEADS, heads); if (Long.bitCount(heads) >= 3) reach(p, CHOIR); }
			if (e instanceof SpiderMob s && s.kind == Kind.SLEEPER) reach(p, SLEEPER);
			if (e instanceof SpiderMob s && s.kind == Kind.VOIDMOTHER) reach(p, LULLABY);
		}
	}

	/** The notebook. Opens on the last written page. */
	public static class Journal extends Item {
		public Journal(Settings s) { super(s); }
		@Override
		public ActionResult use(World world, PlayerEntity user, Hand hand) {
			if (user instanceof ServerPlayerEntity p) { if (get(p) == 0) reach(p, DREAM); Net.send(p, new Net.Tale(get(p), 2)); }
			return ActionResult.SUCCESS;
		}
		@Override public void appendTooltip(ItemStack stack, TooltipContext context, java.util.List<Text> tip, TooltipType type) { tip.add(Text.translatable(getTranslationKey() + ".tip").formatted(Formatting.GRAY)); }
	}

	/** The last thing left of the choir: whatever hears it falls asleep, unless it is a queen. */
	public static class LullabyBox extends Item {
		public LullabyBox(Settings s) { super(s); }
		@Override
		public ActionResult use(World world, PlayerEntity user, Hand hand) {
			ItemStack s = user.getStackInHand(hand);
			if (user.getItemCooldownManager().isCoolingDown(s)) return ActionResult.FAIL;
			user.getItemCooldownManager().set(s, 20 * 150);
			if (world instanceof ServerWorld w) {
				w.playSound(null, user.getX(), user.getY(), user.getZ(), Arachnophobia.sound("lullaby"), SoundCategory.PLAYERS, 1.4f, 1);
				for (SpiderMob m : w.getEntitiesByClass(SpiderMob.class, user.getBoundingBox().expand(18), m -> !m.kind.boss && !m.isTame())) { m.lull(20 * 20); w.spawnParticles(ParticleTypes.NOTE, m.getX(), m.getBodyY(1.2), m.getZ(), 4, .4, .2, .4, 1); }
				w.spawnParticles(ParticleTypes.NOTE, user.getX(), user.getY() + 1.4, user.getZ(), 14, 1.4, .5, 1.4, 1);
				if (user instanceof ServerPlayerEntity p) Fear.add(p, .3f);
			}
			return ActionResult.SUCCESS;
		}
		@Override public void appendTooltip(ItemStack stack, TooltipContext context, java.util.List<Text> tip, TooltipType type) { tip.add(Text.translatable(getTranslationKey() + ".tip").formatted(Formatting.GRAY)); }
	}
}
