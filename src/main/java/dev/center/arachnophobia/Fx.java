package dev.center.arachnophobia;

import net.minecraft.entity.Entity;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

/** One drawn effect: the server says what, where and in what colour, client/FxDraw paints it with its own geometry instead of the game's particles. */
public record Fx(Kind kind, int color, float x, float y, float z, float u, float v, float w, float size, int life) implements CustomPayload {
	/** u, v, w: a direction for SLASH, CLAWS, CONE and SPLASH, the far end for BEAM, BOLT, COMET and THREAD; for the rest unused. */
	public enum Kind { SLASH, CLAWS, RING, RUNE, BEAM, BOLT, COMET, BURST, PILLAR, SHELL, VORTEX, CRACK, CONE, SPLASH, WEB, THREAD, SMOKE, SHARDS, WHIRL }
	public static final int MOON = 0xCFE4FF, WEB = 0xE9E2F4, BLOOD = 0xE23A3C, VENOM = 0x9BE04A, PRISM = 0x8FF0E4, CINDER = 0xFF8A2C, VOID = 0xA060F0, SOUL = 0x66F0DE, GOLD = 0xFFD268, BONE = 0xF0E2C0, ICE = 0xA8DCFF, AMBER = 0xFFB23E, JADE = 0x8FE0AE, SCARLET = 0xFF5A44, SAND = 0xE6D08A, PETAL = 0xF2B8DC, STORM = 0x9EC4FF, SHADOW = 0x5A3A90;

	public static final Id<Fx> ID = new Id<>(Arachnophobia.id("fx"));
	public static final PacketCodec<RegistryByteBuf, Fx> CODEC = PacketCodec.of((f, b) -> { b.writeByte(f.kind.ordinal()); b.writeInt(f.color); for (float q : new float[] {f.x, f.y, f.z, f.u, f.v, f.w, f.size}) b.writeFloat(q); b.writeVarInt(f.life); },
			b -> new Fx(Kind.values()[Math.floorMod(b.readByte(), Kind.values().length)], b.readInt(), b.readFloat(), b.readFloat(), b.readFloat(), b.readFloat(), b.readFloat(), b.readFloat(), b.readFloat(), b.readVarInt()));
	@Override public Id<Fx> getId() { return ID; }

	public static void at(ServerWorld w, Kind k, int color, Vec3d p, Vec3d q, double size, int life) {
		Fx f = new Fx(k, color, (float) p.x, (float) p.y, (float) p.z, (float) q.x, (float) q.y, (float) q.z, (float) size, life);
		for (ServerPlayerEntity e : w.getPlayers(e -> e.squaredDistanceTo(p) < 72 * 72)) Net.send(e, f);
	}
	public static void at(ServerWorld w, Kind k, int color, Vec3d p, double size, int life) { at(w, k, color, p, Vec3d.ZERO, size, life); }
	public static Vec3d middle(Entity e) { return e.getBoundingBox().getCenter(); }
	/** The colour of the game's own particle it stands in for. */
	public static int tint(ParticleEffect p) {
		if (p == ParticleTypes.END_ROD) return MOON; if (p == ParticleTypes.WHITE_ASH || p == ParticleTypes.ITEM_COBWEB) return WEB; if (p == ParticleTypes.DAMAGE_INDICATOR || p == ParticleTypes.CRIMSON_SPORE) return BLOOD; if (p == ParticleTypes.ITEM_SLIME) return VENOM;
		if (p == ParticleTypes.GLOW) return PRISM; if (p == ParticleTypes.FLAME) return CINDER; if (p == ParticleTypes.REVERSE_PORTAL) return VOID; if (p == ParticleTypes.ELECTRIC_SPARK) return STORM; if (p == ParticleTypes.SOUL_FIRE_FLAME || p == ParticleTypes.SOUL) return SOUL; return BONE;
	}
	public static int tint(Arsenal.Ore o) { return switch (o) { case MOONSILVER -> MOON; case ARACHNITE -> WEB; case BLOODSTONE -> BLOOD; case VENOMITE -> VENOM; case PRISMITE -> PRISM; case CINDERITE -> CINDER; case VOIDSTEEL -> VOID; case FORMIC -> AMBER; case JADE -> Fx.JADE; case SCOLO -> SCARLET; case SERPENT -> SAND; case MOTH -> PETAL; case TYRANT -> BONE; case BANNER -> 0xB8B0C8; case WINTER -> ICE; case NILE -> VENOM; case RAPTOR -> SCARLET; case IVORY -> BONE; case POWDER, BLAZE -> CINDER; case ENDER -> VOID; case GUARDIAN -> SOUL; case SHARK, MEGA -> 0x58B8E8; case KRAKEN -> 0xD0407A; case LORD -> GOLD; case FATE -> BLOOD; case NIGHT -> AMBER; }; }
}
