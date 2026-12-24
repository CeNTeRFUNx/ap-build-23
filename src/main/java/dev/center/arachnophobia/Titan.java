package dev.center.arachnophobia;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.BlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Rarity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** Weapons of a giant's size. A click does not hit: it begins a blow that takes its time, has its own path and lands on everything along it. */
public final class Titan {
	private Titan() { }

	/** How long it takes and when it lands, ticks. */
	public enum Move {
		SWEEP(17, 7), BACK(17, 7), SLAM(23, 10), THRUST(16, 6), SPIN(42, 8), LEAP(34, 20), HOOK(30, 11), DASH(26, 7);
		public final int ticks, hit;
		Move(int ticks, int hit) { this.ticks = ticks; this.hit = hit; }
	}
	/** Name, ore whose touch it has, damage, reach in blocks, three blows, the special one, colour of its light. */
	public record Kind(String name, Arsenal.Ore ore, float damage, double reach, Move a, Move b, Move c, Move special, int light) { public Move blow(int n) { return n == 0 ? a : n == 1 ? b : c; } }
	private static final Kind[] KINDS = {
		new Kind("molt_axe", Arsenal.Ore.CINDERITE, 15, 4.6, Move.SWEEP, Move.BACK, Move.SLAM, Move.SPIN, Fx.AMBER),
		new Kind("swarm_anvil", Arsenal.Ore.FORMIC, 18, 4.2, Move.SLAM, Move.SWEEP, Move.SLAM, Move.LEAP, Fx.GOLD),
		new Kind("harvest_moon", Arsenal.Ore.MOONSILVER, 13, 5.2, Move.SWEEP, Move.BACK, Move.SWEEP, Move.HOOK, Fx.MOON),
		new Kind("hercules_shear", Arsenal.Ore.JADE, 14, 5.0, Move.THRUST, Move.SWEEP, Move.SLAM, Move.DASH, Fx.JADE),
		new Kind("pede_saw", Arsenal.Ore.SCOLO, 14, 4.8, Move.SWEEP, Move.BACK, Move.THRUST, Move.SPIN, Fx.SCARLET),
		new Kind("queen_sting", Arsenal.Ore.VENOMITE, 13, 5.8, Move.THRUST, Move.THRUST, Move.SLAM, Move.DASH, Fx.VENOM)};
	public static final Map<String, Item> ITEMS = new LinkedHashMap<>();

	private static final class Swing { Move move; long from, until; int chain; }
	private static final Map<PlayerEntity, Swing> SWINGS = new WeakHashMap<>();

	/** A hair of the one nobody has seen whole. */
	public static Item BRISTLE;
	static void register() {
		BRISTLE = Content.item("giant_bristle", Item::new, new Item.Settings().rarity(Rarity.RARE));
		for (Kind k : KINDS) ITEMS.put(k.name, Content.item(k.name, s -> new Colossal(k, s), new Item.Settings().rarity(Rarity.EPIC)));
		ServerPlayNetworking.registerGlobalReceiver(Net.Heave.ID, (m, c) -> { if (c.player().getMainHandStack().getItem() instanceof Colossal w) heave(c.player(), w.kind, false); });
	}
	public static Kind held(LivingEntity e) { return e.getMainHandStack().getItem() instanceof Colossal c ? c.kind : null; }

	public static final class Colossal extends Item {
		public final Kind kind;
		Colossal(Kind kind, Settings s) { super(kind.ore.tool.applySwordSettings(s, 1, -3.3f).attributeModifiers(Content.reach(kind.damage, -3.3, kind.reach - 3))); this.kind = kind; }
		@Override public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> t, TooltipType type) {
			String k = "titan." + Arachnophobia.ID + "."; t.add(Text.translatable(k + kind.name).formatted(Formatting.GRAY, Formatting.ITALIC)); t.add(Text.translatable("hit." + Arachnophobia.ID + "." + kind.ore.set).formatted(Formatting.GRAY));
			t.add(Text.translatable(k + "how").formatted(Formatting.GOLD)); t.add(Text.translatable(k + "special").formatted(Formatting.GOLD).append(Text.translatable(k + kind.name + ".special").formatted(Formatting.YELLOW)));
		}
		@Override public boolean canMine(BlockState state, World world, BlockPos pos, PlayerEntity miner) { return false; }
		@Override public void postDamageEntity(ItemStack stack, LivingEntity target, LivingEntity attacker) { stack.damage(1, attacker, EquipmentSlot.MAINHAND); }
		@Override public ActionResult use(World world, PlayerEntity p, Hand hand) {
			if (hand != Hand.MAIN_HAND) return ActionResult.PASS; if (!(p instanceof ServerPlayerEntity s)) return ActionResult.CONSUME;
			if (heave(s, kind, true)) p.getItemCooldownManager().set(p.getStackInHand(hand), kind.special.ticks + 90); return ActionResult.CONSUME;
		}
	}

	private static boolean heave(ServerPlayerEntity p, Kind k, boolean special) {
		ServerWorld w = p.getServerWorld(); long now = w.getTime(); Swing s = SWINGS.computeIfAbsent(p, q -> new Swing());
		if (!p.isAlive() || p.isSpectator() || s.move != null && now >= s.from && now < s.until - 3 || p.getItemCooldownManager().isCoolingDown(p.getMainHandStack()) && special) return false;
		boolean on = now - s.until < 14; s.chain = special ? 0 : on ? (s.chain + 1) % 3 : 0; Move m = special ? k.special : k.blow(s.chain); s.move = m; s.from = now; s.until = now + m.ticks;
		Net.Swing out = new Net.Swing(p.getId(), m.ordinal()); Net.send(p, out); for (ServerPlayerEntity q : PlayerLookup.tracking(p)) if (q != p) Net.send(q, out);
		ItemStack stack = p.getMainHandStack(); Set<LivingEntity> met = new HashSet<>(); Vec3d[] keep = new Vec3d[1];
		Arsenal.sound(w, p, Arachnophobia.sound("heavy_lift"), .7f, m == Move.THRUST ? 1.25f : .9f + w.random.nextFloat() * .1f);
		Arsenal.later(t -> {
			if (!p.isAlive() || p.isRemoved() || p.getWorld() != w || p.getMainHandStack() != stack) { s.until = Math.min(s.until, w.getTime()); return false; }
			tick(w, p, k, m, t, met, keep, stack); return t < m.ticks;
		});
		return true;
	}

	private static void tick(ServerWorld w, ServerPlayerEntity p, Kind k, Move m, int t, Set<LivingEntity> met, Vec3d[] keep, ItemStack stack) {
		Vec3d dir = Arsenal.flat(p), at = p.getPos().add(0, p.getHeight() * .55, 0), look = p.getRotationVec(1);
		switch (m) {
			case SWEEP, BACK -> {
				if (t == m.hit - 2) Arsenal.sound(w, p, Arachnophobia.sound("heavy_swing"), 1, 1); int n = t - m.hit; if (n < 0 || n > 3) return;
				double side = m == Move.SWEEP ? 1 : -1; if (n == 0) Fx.at(w, Fx.Kind.SLASH, k.light, at.add(dir.multiply(.6)), dir, k.reach * .92, 11);
				for (LivingEntity e : Arsenal.around(w, p, at.add(dir.multiply(k.reach * .45)), k.reach * .8)) { // the edge travels: whoever stands on the right is met first
					Vec3d d = e.getPos().subtract(p.getPos()).multiply(1, 0, 1); double r = d.length() - e.getWidth() * .5, a = Math.toDegrees(Math.atan2(d.x * -dir.z + d.z * dir.x, d.dotProduct(dir))) * side; if (r > k.reach || Math.abs(a) > 95 && r > .6 || a < 60 - n * 50 || Math.abs(e.getBodyY(.5) - at.y) > 2.6 + e.getHeight() * .5) continue;
					if (met.add(e)) blow(w, p, k, e, stack, .85f, new Vec3d(dir.z * -side, 0, dir.x * side).multiply(-.35).add(dir.multiply(.35)), .18, true);
				}
			}
			case SLAM -> {
				if (t == m.hit - 3) Arsenal.sound(w, p, Arachnophobia.sound("heavy_swing"), 1, .75f); if (t != m.hit) return; Vec3d c = ground(w, p.getPos().add(dir.multiply(k.reach * .72)));
				crater(w, k, c, 2.8, 1); for (LivingEntity e : new java.util.LinkedHashSet<>(java.util.stream.Stream.concat(Arsenal.around(w, p, c.add(0, .8, 0), 2.7).stream(), Arsenal.around(w, p, p.getPos().add(dir.multiply(k.reach * .34)).add(0, .8, 0), 1.7).stream()).toList())) blow(w, p, k, e, stack, 1.45f, e.getPos().subtract(p.getPos()).multiply(1, 0, 1).normalize().multiply(.45), .55, false);
			}
			case THRUST -> {
				if (t == m.hit - 2) { Arsenal.sound(w, p, Arachnophobia.sound("heavy_swing"), .9f, 1.35f); if (p.isOnGround()) Arsenal.push(p, dir.multiply(.55), .05); } if (t != m.hit) return;
				Vec3d eye = p.getEyePos().add(0, -.35, 0); Fx.at(w, Fx.Kind.BEAM, k.light, eye.add(look), eye.add(look.multiply(k.reach + .8)), .14, 8);
				for (LivingEntity e : Arsenal.around(w, p, eye.add(look.multiply(k.reach * .5)), k.reach * .8)) if (e.getBoundingBox().expand(.55).raycast(eye, eye.add(look.multiply(k.reach + .8))).isPresent()) blow(w, p, k, e, stack, 1.25f, dir.multiply(.7), .1, false);
			}
			case SPIN -> {
				if (t < m.hit || t > 36) return; if (t % 7 == 1) Arsenal.sound(w, p, Arachnophobia.sound("heavy_swing"), .9f, 1.1f); if (t % 5 == 3) { met.clear(); Fx.at(w, Fx.Kind.WHIRL, k.light, p.getPos().add(0, 1.0, 0), k.reach * .95, 7); Fx.at(w, Fx.Kind.RING, k.light, p.getPos().add(0, .15, 0), k.reach, 8); }
				if (t % 5 == 4) for (LivingEntity e : Arsenal.around(w, p, at, k.reach)) if (met.add(e)) { blow(w, p, k, e, stack, .42f, p.getPos().subtract(e.getPos()).multiply(1, 0, 1).normalize().multiply(k.name.equals("pede_saw") ? .12 : -.1), .05, true); if (k.name.equals("pede_saw")) Arsenal.give(e, StatusEffects.WITHER, 80, 0, p); }
			}
			case LEAP -> {
				if (t == 5) { Arsenal.push(p, dir.multiply(.85), .82); p.fallDistance = 0; Arsenal.sound(w, p, Arachnophobia.sound("heavy_lift"), 1, .7f); w.spawnParticles(ParticleTypes.CLOUD, p.getX(), p.getY(), p.getZ(), 14, .4, .1, .4, .05); }
				if (t > 8 && t < m.hit) { p.fallDistance = 0; if (t > 15 && !p.isOnGround()) Arsenal.push(p, Vec3d.ZERO, -.5); } if (t != m.hit) return; p.fallDistance = 0; Vec3d c = ground(w, p.getPos().add(dir.multiply(1.6)));
				crater(w, k, c, 5.2, 2.2f); for (LivingEntity e : Arsenal.around(w, p, c.add(0, .8, 0), 5.2)) { double near = 1 - Math.min(1, e.getPos().distanceTo(c) / 6); blow(w, p, k, e, stack, (float) (.9 + near), e.getPos().subtract(c).multiply(1, 0, 1).normalize().multiply(.5), .5 + near * .35, false); }
				Arsenal.later(q -> { if (q % 3 == 0) Fx.at(w, Fx.Kind.RING, k.light, c.add(0, .1, 0), 5 + q * .7, 9); return q < 7; });
			}
			case HOOK -> { // out, over them, and home
				if (t == m.hit - 3) Arsenal.sound(w, p, Arachnophobia.sound("heavy_swing"), 1, .85f);
				if (t == m.hit) { Fx.at(w, Fx.Kind.SLASH, k.light, at.add(dir.multiply(3)), dir.negate(), 4.2, 12); for (LivingEntity e : Arsenal.around(w, p, at.add(dir.multiply(4.5)), 4.5)) { Vec3d d = p.getPos().add(dir.multiply(2)).subtract(e.getPos()); blow(w, p, k, e, stack, .6f, d.multiply(1, 0, 1).multiply(e instanceof Combat.Limbed && e.getMaxHealth() > 200 ? .05 : .24), .28, true); Arsenal.give(e, StatusEffects.SLOWNESS, 40, 3, p); } }
				if (t == 21) { Vec3d c = ground(w, p.getPos().add(dir.multiply(2.2))); Fx.at(w, Fx.Kind.SLASH, k.light, at.add(dir), dir, k.reach, 12); Arsenal.sound(w, p, Arachnophobia.sound("heavy_swing"), 1, 1.15f); for (LivingEntity e : Arsenal.around(w, p, c.add(0, .8, 0), 3.4)) { blow(w, p, k, e, stack, 1.3f, dir.multiply(.2), .2, true); p.heal(1.5f); } }
			}
			case DASH -> {
				if (t == 5) { keep[0] = dir; Arsenal.sound(w, p, Arachnophobia.sound("heavy_swing"), 1, 1.25f); } if (t < 6 || t > 19 || keep[0] == null) return; Vec3d d = keep[0];
				p.setVelocity(d.x * .95, Math.min(p.getVelocity().y, .08), d.z * .95); p.velocityModified = true; p.fallDistance = 0; if (t % 2 == 0) Fx.at(w, Fx.Kind.CONE, k.light, p.getPos().add(d.multiply(1.8)).add(0, .9, 0), d, 2.2, 6);
				for (LivingEntity e : Arsenal.around(w, p, p.getPos().add(d.multiply(2.2)).add(0, .9, 0), 2.1)) { if (met.add(e)) blow(w, p, k, e, stack, 1.5f, d.multiply(.9), .22, false); else if (e.getMaxHealth() < 220) Arsenal.push(e, d.multiply(.45), .02); }
				if (t == 19 && k.name.equals("queen_sting")) { Fx.at(w, Fx.Kind.BURST, Fx.VENOM, p.getPos().add(d.multiply(3)).add(0, .8, 0), 4, 16); for (LivingEntity e : Arsenal.around(w, p, p.getPos().add(d.multiply(3)), 4.4)) Arsenal.give(e, StatusEffects.POISON, 160, 1, p); }
			}
		}
	}

	private static void blow(ServerWorld w, ServerPlayerEntity p, Kind k, LivingEntity e, ItemStack stack, float part, Vec3d push, double up, boolean low) {
		DamageSource by = w.getDamageSources().playerAttack(p); float d = EnchantmentHelper.getDamage(w, stack, e, by, (k.damage + k.ore.tool.attackDamageBonus() * .5f) * part);
		StatusEffectInstance strong = p.getStatusEffect(StatusEffects.STRENGTH); if (strong != null) d += 3 * (strong.getAmplifier() + 1) * part; if (low && e instanceof Combat.Limbed) Combat.trip(p, e);
		e.timeUntilRegen = 0; if (!e.damage(w, by, d)) return; double hold = 1 - e.getAttributeValue(net.minecraft.entity.attribute.EntityAttributes.KNOCKBACK_RESISTANCE); Arsenal.push(e, push.multiply(hold), up * hold);
		Arsenal.touch(k.ore, w, e, p); EnchantmentHelper.onTargetDamaged(w, e, by, stack); stack.damage(1, p, EquipmentSlot.MAINHAND); Arsenal.sound(w, e, Arachnophobia.sound("heavy_hit"), 1, .85f + w.random.nextFloat() * .3f);
		Fx.at(w, Fx.Kind.CLAWS, k.light, Fx.middle(e), push.lengthSquared() > 1e-4 ? push.normalize() : p.getRotationVec(1), 1 + e.getWidth() * .5, 8);
	}
	private static Vec3d ground(ServerWorld w, Vec3d at) { return new Vec3d(at.x, Arsenal.ground(w, at.x, at.y, at.z), at.z); }
	private static void crater(ServerWorld w, Kind k, Vec3d c, double r, float power) {
		w.playSound(null, c.x, c.y, c.z, Arachnophobia.sound("heavy_slam"), net.minecraft.sound.SoundCategory.PLAYERS, 1.3f, power > 1.5 ? .8f : 1); Fx.at(w, Fx.Kind.CRACK, k.light, c, r, 60); Fx.at(w, Fx.Kind.RING, k.light, c.add(0, .1, 0), r * 1.4, 10); Fx.at(w, Fx.Kind.SMOKE, 0x6A6058, c.add(0, .3, 0), r, 26);
		for (int i = 0; i < 26; i++) { double a = i * 2.4, q = r * Math.sqrt((i + .5) / 26); BlockPos b = BlockPos.ofFloored(c.x + Math.cos(a) * q, c.y - .3, c.z + Math.sin(a) * q); BlockState s = w.getBlockState(b); if (s.isAir()) continue; w.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, s), b.getX() + .5, b.getY() + 1.1, b.getZ() + .5, 7, .3, .15, .3, .25); }
		for (ServerPlayerEntity q : w.getPlayers(q -> q.squaredDistanceTo(c) < 400)) Net.send(q, new Net.Shake(c.x, c.y, c.z, power));
	}
}
