package dev.center.arachnophobia;

import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ItemStackParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Everything that is spat, thrown or dropped from the ceiling. */
public class WebShot extends ThrownItemEntity {
	public enum Type { WEB, VENOM, FIRE, SHARD, BOLT }
	public float damage = 4;
	private Type type = Type.WEB;

	public WebShot(EntityType<? extends WebShot> entityType, World world) { super(entityType, world); }

	public WebShot(World world, LivingEntity owner, Type type) {
		super(Arachnophobia.WEB_SHOT, owner, world, new ItemStack(switch (type) { case WEB -> Content.WEB_BALL; case VENOM -> Content.VENOM_GLAND; case FIRE -> Content.EMBER_GLOB; case SHARD, BOLT -> Content.CRYSTAL_SHARD; }));
		this.type = type;
	}

	/** What the bows of moon silver and prismite send off instead of arrows. */
	static WebShot bolt(World world, LivingEntity owner, ItemStack look, float damage, Arsenal.Ore ore) { WebShot s = new WebShot(world, owner, Type.BOLT); s.setItem(look); s.damage = damage; s.ore = ore; return s; }
	private Arsenal.Ore ore;
	@Override protected double getGravity() { return type == Type.BOLT ? .012 : super.getGravity(); }

	@Override protected Item getDefaultItem() { return Content.WEB_BALL; }

	@Override
	public void tick() {
		super.tick();
		if (getWorld().isClient && age % 2 == 0) getWorld().addParticle(new ItemStackParticleEffect(ParticleTypes.ITEM, getStack()), getX(), getY(), getZ(), 0, 0, 0);
	}

	@Override
	protected void onEntityHit(EntityHitResult hit) {
		super.onEntityHit(hit);
		if (!(getWorld() instanceof ServerWorld world) || !(hit.getEntity() instanceof LivingEntity e) || e instanceof SpiderMob && getOwner() instanceof SpiderMob) return;
		if (e instanceof net.minecraft.entity.player.PlayerEntity && getOwner() instanceof net.minecraft.entity.player.PlayerEntity) return;
		if (type == Type.BOLT && getOwner() instanceof LivingEntity o && !Arsenal.foe(o).test(e)) return;
		if (type == Type.BOLT) e.timeUntilRegen = 0;
		e.damage(world, getDamageSources().thrown(this, getOwner()), damage);
		LivingEntity by = getOwner() instanceof LivingEntity l ? l : null;
		switch (type) {
			case WEB -> { if (!Content.wears(e, Content.CHITIN_SET)) e.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, by instanceof SpiderMob ? 70 : 120, by instanceof SpiderMob ? 2 : 4), by); }
			case VENOM -> { if (!Content.wears(e, Content.CHITIN_SET)) e.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 100, 0), by); }
			case FIRE -> e.setOnFireFor(4);
			case BOLT -> { if (by != null && ore != null) Arsenal.touch(ore, world, e, by); }
			default -> { }
		}
	}

	@Override
	protected void onCollision(HitResult hit) {
		super.onCollision(hit);
		if (!(getWorld() instanceof ServerWorld world)) return;
		world.spawnParticles(new ItemStackParticleEffect(ParticleTypes.ITEM, getStack()), getX(), getY(), getZ(), 12, .15, .15, .15, .08);
		world.playSound(null, getX(), getY(), getZ(), Arachnophobia.sound("splat"), SoundCategory.HOSTILE, .8f, .9f + random.nextFloat() * .3f);
		BlockPos p = getBlockPos();
		if (type == Type.WEB && hit.getType() == HitResult.Type.BLOCK && random.nextInt(3) == 0 && world.getBlockState(p).isAir() && world.getGameRules().getBoolean(net.minecraft.world.GameRules.DO_MOB_GRIEFING)) world.setBlockState(p, Ware.web(world, p, random.nextDouble()));
		if (type == Type.SHARD) for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, getBoundingBox().expand(1.2), e -> !(e instanceof SpiderMob))) e.damage(world, getDamageSources().thrown(this, getOwner()), damage);
		discard();
	}
}
