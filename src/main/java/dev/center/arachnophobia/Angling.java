package dev.center.arachnophobia;

import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Rarity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** One bite in six is a big one: it has to be tired out. Each click reels in and tightens the line; while it tears, wait. */
public final class Angling {
	private Angling() { }
	private static final class Fight { double far = 60, line = 25, size; int age, rage, calm = 40; boolean over; }
	private static final Map<FishingBobberEntity, Fight> FIGHTS = new WeakHashMap<>();
	static final int ODDS = 6;

	static void register() { Content.item("king_fish", SpiderItems.Tipped::new, new Item.Settings().maxCount(16).rarity(Rarity.RARE).food(new net.minecraft.component.type.FoodComponent.Builder().nutrition(4).saturationModifier(.3f).build())); Content.item("king_steak", SpiderItems.Tipped::new, new Item.Settings().food(new net.minecraft.component.type.FoodComponent.Builder().nutrition(12).saturationModifier(1.1f).build())); }

	/** The rod is pulled. True: this was a fight and not an ordinary catch. */
	public static boolean pull(FishingBobberEntity b, int bite) {
		if (!(b.getWorld() instanceof ServerWorld w) || !(b.getPlayerOwner() instanceof ServerPlayerEntity p)) return false; Fight f = FIGHTS.get(b);
		if (f == null) { if (bite <= 0 || w.random.nextInt(ODDS) != 0) return false; begin(b); p.sendMessage(Text.translatable("fish." + Arachnophobia.ID + ".hooked").formatted(Formatting.GOLD), false); return true; }
		if (f.over) return false; boolean mad = f.rage > 0; f.far -= mad ? 2 : 6.5 - f.size * 2; f.line += mad ? 21 : 9; w.playSound(null, p.getBlockPos(), SoundEvents.BLOCK_TRIPWIRE_CLICK_ON, SoundCategory.PLAYERS, .6f, 1 + (float) f.line / 100); return true;
	}
	static void begin(FishingBobberEntity b) { Fight f = new Fight(); f.size = b.getWorld().random.nextDouble(); f.far = 50 + f.size * 40; FIGHTS.put(b, f); b.getWorld().playSound(null, b.getBlockPos(), SoundEvents.ENTITY_DOLPHIN_SPLASH, SoundCategory.NEUTRAL, 1.2f, .6f); }
	public static boolean fights(FishingBobberEntity b) { return FIGHTS.containsKey(b); }
	public static boolean mad(FishingBobberEntity b) { Fight f = FIGHTS.get(b); return f != null && (f.rage > 0 || f.line > 70); }
	/** From the float's own tick. */
	public static void tick(FishingBobberEntity b) {
		Fight f = FIGHTS.get(b); if (f == null || !(b.getWorld() instanceof ServerWorld w)) return; if (!(b.getPlayerOwner() instanceof ServerPlayerEntity p) || b.isRemoved()) { FIGHTS.remove(b); return; } f.age++;
		if (f.rage > 0) { if (--f.rage == 0) f.calm = 40 + w.random.nextInt(50); } else if (--f.calm <= 0) { f.rage = 25 + w.random.nextInt(25) + (int) (f.size * 15); w.playSound(null, b.getBlockPos(), SoundEvents.ENTITY_PLAYER_SPLASH_HIGH_SPEED, SoundCategory.NEUTRAL, 1, .8f); }
		boolean mad = f.rage > 0; f.line = Math.max(0, f.line - (mad ? .15 : 1.1)); f.far += mad ? .28 + f.size * .15 : .06;
		double a = f.age * .12, r = mad ? .22 : .07; b.addVelocity(Math.cos(a) * r * .4, mad && f.age % 9 == 0 ? .18 : 0, Math.sin(a * 1.3) * r * .4); if (f.age % (mad ? 2 : 6) == 0) w.spawnParticles(ParticleTypes.SPLASH, b.getX(), b.getY() + .2, b.getZ(), mad ? 14 : 4, .4, .1, .4, .1);
		if (f.age % 3 == 0) p.sendMessage(gauge(f), true);
		if (f.line >= 100 || f.far > 130 || f.age > 20 * 90) { f.over = true; FIGHTS.remove(b); p.sendMessage(Text.translatable("fish." + Arachnophobia.ID + (f.line >= 100 ? ".snapped" : ".gone")).formatted(Formatting.RED), true); w.playSound(null, p.getBlockPos(), SoundEvents.ENTITY_LEASH_KNOT_BREAK, SoundCategory.PLAYERS, 1.2f, .8f); b.discard(); return; }
		if (f.far <= 0) { f.over = true; FIGHTS.remove(b); land(w, p, b.getPos(), f.size); b.discard(); }
	}
	private static MutableText gauge(Fight f) {
		int n = (int) MathHelper.clamp(f.line / 5, 0, 20), k = (int) MathHelper.clamp(20 - f.far / 6.5, 0, 20); Formatting c = f.line > 75 ? Formatting.RED : f.line > 45 ? Formatting.YELLOW : Formatting.GREEN;
		return Text.translatable("fish." + Arachnophobia.ID + (f.rage > 0 ? ".tears" : ".tired")).formatted(f.rage > 0 ? Formatting.RED : Formatting.AQUA).append(Text.literal("  ")).append(Text.literal("|".repeat(n)).formatted(c)).append(Text.literal("|".repeat(20 - n)).formatted(Formatting.DARK_GRAY)).append(Text.literal("  ")).append(Text.literal("|".repeat(k)).formatted(Formatting.GOLD)).append(Text.literal("|".repeat(20 - k)).formatted(Formatting.DARK_GRAY));
	}
	/** The fish, and sometimes what it had swallowed. */
	static void land(ServerWorld w, ServerPlayerEntity p, Vec3d at, double size) {
		java.util.List<ItemStack> l = new java.util.ArrayList<>(); l.add(new ItemStack(net.minecraft.registry.Registries.ITEM.get(Arachnophobia.id("king_fish")), 1 + (int) (size * 2.4)));
		if (w.random.nextInt(100) < 45 + size * 35) l.addAll(Materials.roll(w, "gameplay/big_catch", at, p));
		for (ItemStack s : l) { var e = new net.minecraft.entity.ItemEntity(w, at.x, at.y + .3, at.z, s); Vec3d d = p.getPos().subtract(at); e.setVelocity(d.x * .1, d.y * .1 + Math.sqrt(d.length()) * .08, d.z * .1); w.spawnEntity(e); }
		p.addExperience(12 + (int) (size * 20)); w.playSound(null, p.getBlockPos(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.PLAYERS, .5f, 1.3f); p.sendMessage(Text.translatable("fish." + Arachnophobia.ID + ".caught", String.format(java.util.Locale.ROOT, "%.0f", 40 + size * 160)).formatted(Formatting.GOLD), false); p.incrementStat(net.minecraft.stat.Stats.FISH_CAUGHT);
	}
}
