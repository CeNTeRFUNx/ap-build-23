package dev.center.arachnophobia;

import java.util.ArrayList;
import java.util.List;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;

public final class Net {
	private Net() { }

	/** A scare; 0-3 pictures that fill the screen, 4 lunge, 5 behind you, 6 on a thread, 7 lights out, 8 they are on your face. */
	public record Scare(int face) implements CustomPayload {
		public static final Id<Scare> ID = new Id<>(Arachnophobia.id("scare"));
		public static final PacketCodec<RegistryByteBuf, Scare> CODEC = PacketCodec.of((v, buf) -> buf.writeVarInt(v.face), buf -> new Scare(buf.readVarInt()));
		@Override public Id<Scare> getId() { return ID; }
	}

	/** Sanity 0..1, how close a hidden threat is, 0..1, and whether there is a lair around. */
	public record Fear(float sanity, float threat, boolean lair) implements CustomPayload {
		public static final Id<Fear> ID = new Id<>(Arachnophobia.id("fear"));
		public static final PacketCodec<RegistryByteBuf, Fear> CODEC = PacketCodec.of((v, buf) -> { buf.writeFloat(v.sanity); buf.writeFloat(v.threat); buf.writeBoolean(v.lair); }, buf -> new Fear(buf.readFloat(), buf.readFloat(), buf.readBoolean()));
		@Override public Id<Fear> getId() { return ID; }
	}

	/** Something only this player hears; the client knows the walls around and stages it. */
	public record Haunt(int what) implements CustomPayload {
		public static final int BREATH = 0, RUN = 1, KNOCK = 2, SCRATCH = 3, CRY = 4, LAUGH = 5, SCREAM = 6, CREAK = 7, MOAN = 8, WHISPER = 9, FOLLOW = 10;
		public static final Id<Haunt> ID = new Id<>(Arachnophobia.id("haunt"));
		public static final PacketCodec<RegistryByteBuf, Haunt> CODEC = PacketCodec.of((v, buf) -> buf.writeVarInt(v.what), buf -> new Haunt(buf.readVarInt()));
		@Override public Id<Haunt> getId() { return ID; }
	}

	/** Which chapter the player has reached and why the client hears of it: 0 silently, 1 a new page, 2 open the journal, 3 the last page. */
	public record Tale(int chapter, int why) implements CustomPayload {
		public static final Id<Tale> ID = new Id<>(Arachnophobia.id("tale"));
		public static final PacketCodec<RegistryByteBuf, Tale> CODEC = PacketCodec.of((v, buf) -> { buf.writeVarInt(v.chapter); buf.writeVarInt(v.why); }, buf -> new Tale(buf.readVarInt(), buf.readVarInt()));
		@Override public Id<Tale> getId() { return ID; }
	}

	/** Camera key: tick, position, point it looks at, how unsteady the hand is 0..1, lens in degrees, and for the first and last key how many ticks it fades from or to black. */
	public record Key(int tick, double x, double y, double z, double lx, double ly, double lz, float shake, float fov, float dark) {
		public Key(int tick, double x, double y, double z, double lx, double ly, double lz, float shake) { this(tick, x, y, z, lx, ly, lz, shake, 60, 0); }
	}

	public record Cine(List<Key> keys, int focus) implements CustomPayload {
		public static final Id<Cine> ID = new Id<>(Arachnophobia.id("cine"));
		public static final PacketCodec<RegistryByteBuf, Cine> CODEC = PacketCodec.of((v, buf) -> {
			buf.writeVarInt(v.focus + 1);
			buf.writeVarInt(v.keys.size());
			for (Key k : v.keys) { buf.writeVarInt(k.tick); for (double d : new double[] {k.x, k.y, k.z, k.lx, k.ly, k.lz}) buf.writeDouble(d); buf.writeFloat(k.shake); buf.writeFloat(k.fov); buf.writeFloat(k.dark); }
		}, buf -> {
			int focus = buf.readVarInt() - 1;
			List<Key> keys = new ArrayList<>();
			for (int n = Math.min(64, buf.readVarInt()); n > 0; n--) keys.add(new Key(buf.readVarInt(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readFloat(), buf.readFloat(), buf.readFloat()));
			return new Cine(keys, focus);
		});
		public Cine(List<Key> keys) { this(keys, -1); }
		@Override public Id<Cine> getId() { return ID; }
	}

	/** Ground shock or roar near a point: shakes the screen. */
	public record Shake(double x, double y, double z, float power) implements CustomPayload {
		public static final Id<Shake> ID = new Id<>(Arachnophobia.id("shake"));
		public static final PacketCodec<RegistryByteBuf, Shake> CODEC = PacketCodec.of((v, buf) -> { buf.writeDouble(v.x); buf.writeDouble(v.y); buf.writeDouble(v.z); buf.writeFloat(v.power); },
				buf -> new Shake(buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readFloat()));
		@Override public Id<Shake> getId() { return ID; }
	}

	/** Things the client draws by itself during a scene. */
	public record Stage(int what, int entity, double x, double y, double z) implements CustomPayload {
		public static final int CABLES = 0, TITLE = 1, EYES = 2;
		public static final Id<Stage> ID = new Id<>(Arachnophobia.id("stage"));
		public static final PacketCodec<RegistryByteBuf, Stage> CODEC = PacketCodec.of((v, buf) -> { buf.writeVarInt(v.what); buf.writeVarInt(v.entity); buf.writeDouble(v.x); buf.writeDouble(v.y); buf.writeDouble(v.z); },
				buf -> new Stage(buf.readVarInt(), buf.readVarInt(), buf.readDouble(), buf.readDouble(), buf.readDouble()));
		@Override public Id<Stage> getId() { return ID; }
	}

	/** Client to server: show me my jewels or my backpack; from SORT on: put this box in order. */
	public record Open(int what) implements CustomPayload {
		public static final int JEWELS = 0, PACK = 1, SORT = 2;
		public static final Id<Open> ID = new Id<>(Arachnophobia.id("open"));
		public static final PacketCodec<RegistryByteBuf, Open> CODEC = PacketCodec.of((v, buf) -> buf.writeVarInt(v.what), buf -> new Open(buf.readVarInt()));
		@Override public Id<Open> getId() { return ID; }
	}

	/** Client to server: this blow is meant for that part. */
	public record Aimed(int entity, int limb, int spot) implements CustomPayload {
		public static final Id<Aimed> ID = new Id<>(Arachnophobia.id("aimed")); public static final PacketCodec<RegistryByteBuf, Aimed> CODEC = PacketCodec.of((v, buf) -> { buf.writeVarInt(v.entity); buf.writeVarInt(v.limb + 1); buf.writeVarInt(v.spot); }, buf -> new Aimed(buf.readVarInt(), buf.readVarInt() - 1, buf.readVarInt()));
		@Override public Id<Aimed> getId() { return ID; }
	}

	/** Client to server: heave the great weapon. */
	public record Heave(int what) implements CustomPayload {
		public static final Id<Heave> ID = new Id<>(Arachnophobia.id("heave")); public static final PacketCodec<RegistryByteBuf, Heave> CODEC = PacketCodec.of((v, buf) -> buf.writeVarInt(v.what), buf -> new Heave(buf.readVarInt()));
		@Override public Id<Heave> getId() { return ID; }
	}
	/** Somebody has begun such a blow. */
	/** Where the Mother walks. state 0 nowhere, 1 walks, 2 settles, 3 made of blocks. */
	public record Mother(int state, int look, double x, double y, double z, float yaw) implements CustomPayload {
		public static final Id<Mother> ID = new Id<>(Arachnophobia.id("mother")); public static final PacketCodec<RegistryByteBuf, Mother> CODEC = PacketCodec.of((v, buf) -> { buf.writeVarInt(v.state); buf.writeVarInt(v.look); buf.writeDouble(v.x); buf.writeDouble(v.y); buf.writeDouble(v.z); buf.writeFloat(v.yaw); }, buf -> new Mother(buf.readVarInt(), buf.readVarInt(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readFloat()));
		@Override public Id<Mother> getId() { return ID; }
	}
	public record Swing(int entity, int move) implements CustomPayload {
		public static final Id<Swing> ID = new Id<>(Arachnophobia.id("swing")); public static final PacketCodec<RegistryByteBuf, Swing> CODEC = PacketCodec.of((v, buf) -> { buf.writeVarInt(v.entity); buf.writeVarInt(v.move); }, buf -> new Swing(buf.readVarInt(), buf.readVarInt()));
		@Override public Id<Swing> getId() { return ID; }
	}

	/** What the insects are up to tonight. */
	public record Omen(int what) implements CustomPayload {
		public static final Id<Omen> ID = new Id<>(Arachnophobia.id("omen")); public static final PacketCodec<RegistryByteBuf, Omen> CODEC = PacketCodec.of((v, buf) -> buf.writeVarInt(v.what), buf -> new Omen(buf.readVarInt()));
		@Override public Id<Omen> getId() { return ID; }
	}
	/** How many of each the player has killed; only what changed. */
	public record Tally(java.util.Map<String, Integer> kills) implements CustomPayload {
		public static final Id<Tally> ID = new Id<>(Arachnophobia.id("tally")); public static final PacketCodec<RegistryByteBuf, Tally> CODEC = PacketCodec.of((v, buf) -> { buf.writeVarInt(v.kills.size()); v.kills.forEach((k, n) -> { buf.writeString(k); buf.writeVarInt(n); }); }, buf -> { java.util.Map<String, Integer> m = new java.util.HashMap<>(); for (int n = Math.min(1024, buf.readVarInt()); n > 0; n--) m.put(buf.readString(), buf.readVarInt()); return new Tally(m); });
		@Override public Id<Tally> getId() { return ID; }
	}

	/** The board of a village: three notes, what the reader has taken already and how far he is. */
	public record Notes(long at, List<String> notes, String mine, int done) implements CustomPayload {
		public static final Id<Notes> ID = new Id<>(Arachnophobia.id("notes"));
		public static final PacketCodec<RegistryByteBuf, Notes> CODEC = PacketCodec.of((v, buf) -> { buf.writeLong(v.at); buf.writeVarInt(v.notes.size()); for (String s : v.notes) buf.writeString(s); buf.writeString(v.mine); buf.writeInt(v.done); }, buf -> { long at = buf.readLong(); int n = Math.min(8, buf.readVarInt()); List<String> l = new java.util.ArrayList<>(); for (int i = 0; i < n; i++) l.add(buf.readString(128)); return new Notes(at, l, buf.readString(128), buf.readInt()); });
		@Override public Id<Notes> getId() { return ID; }
	}
	/** Client to server: this note, or what to do with the one in hand. */
	public record Pick(long at, int what) implements CustomPayload {
		public static final Id<Pick> ID = new Id<>(Arachnophobia.id("pick"));
		public static final PacketCodec<RegistryByteBuf, Pick> CODEC = PacketCodec.of((v, buf) -> { buf.writeLong(v.at); buf.writeVarInt(v.what); }, buf -> new Pick(buf.readLong(), buf.readVarInt()));
		@Override public Id<Pick> getId() { return ID; }
	}

	/** Client to server: 0-2 the next step of a branch, or one of these. */
	public record Learn(int what) implements CustomPayload {
		public static final int SHOW = 8, SNARE = 9;
		public static final Id<Learn> ID = new Id<>(Arachnophobia.id("learn"));
		public static final PacketCodec<RegistryByteBuf, Learn> CODEC = PacketCodec.of((v, buf) -> buf.writeVarInt(v.what), buf -> new Learn(buf.readVarInt()));
		@Override public Id<Learn> getId() { return ID; }
	}
	/** Free points and how far each branch has grown; opens the page. */
	public record Learned(int points, int blade, int snare, int venom) implements CustomPayload {
		public static final Id<Learned> ID = new Id<>(Arachnophobia.id("learned"));
		public static final PacketCodec<RegistryByteBuf, Learned> CODEC = PacketCodec.of((v, buf) -> { buf.writeVarInt(v.points); buf.writeVarInt(v.blade); buf.writeVarInt(v.snare); buf.writeVarInt(v.venom); }, buf -> new Learned(buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt()));
		@Override public Id<Learned> getId() { return ID; }
	}

	/** What stands round an outpost of ours; opens the table. */
	public record Works(long at, int walls, int ballistas, int men, int might, int rest) implements CustomPayload {
		public static final Id<Works> ID = new Id<>(Arachnophobia.id("works"));
		public static final PacketCodec<RegistryByteBuf, Works> CODEC = PacketCodec.of((v, buf) -> { buf.writeLong(v.at); for (int i : new int[] {v.walls, v.ballistas, v.men, v.might, v.rest}) buf.writeVarInt(i); }, buf -> new Works(buf.readLong(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt()));
		@Override public Id<Works> getId() { return ID; }
	}
	/** Client to server: build the next of these. */
	public record Order(long at, int what) implements CustomPayload {
		public static final Id<Order> ID = new Id<>(Arachnophobia.id("order"));
		public static final PacketCodec<RegistryByteBuf, Order> CODEC = PacketCodec.of((v, buf) -> { buf.writeLong(v.at); buf.writeVarInt(v.what); }, buf -> new Order(buf.readLong(), buf.readVarInt()));
		@Override public Id<Order> getId() { return ID; }
	}

	/** Client to server: he throws himself that way. */
	public record Roll(float yaw) implements CustomPayload {
		public static final Id<Roll> ID = new Id<>(Arachnophobia.id("roll")); public static final PacketCodec<RegistryByteBuf, Roll> CODEC = PacketCodec.of((v, buf) -> buf.writeFloat(v.yaw), buf -> new Roll(buf.readFloat()));
		@Override public Id<Roll> getId() { return ID; }
	}
	public record Rolled(int entity, float yaw) implements CustomPayload {
		public static final Id<Rolled> ID = new Id<>(Arachnophobia.id("rolled")); public static final PacketCodec<RegistryByteBuf, Rolled> CODEC = PacketCodec.of((v, buf) -> { buf.writeVarInt(v.entity); buf.writeFloat(v.yaw); }, buf -> new Rolled(buf.readVarInt(), buf.readFloat()));
		@Override public Id<Rolled> getId() { return ID; }
	}
	/** How much breath and force the player has, 0..100. */
	public record Breath(int breath, int force) implements CustomPayload {
		public static final Id<Breath> ID = new Id<>(Arachnophobia.id("breath")); public static final PacketCodec<RegistryByteBuf, Breath> CODEC = PacketCodec.of((v, buf) -> { buf.writeByte(v.breath); buf.writeByte(v.force); }, buf -> new Breath(buf.readByte(), buf.readByte()));
		@Override public Id<Breath> getId() { return ID; }
	}

	static void register() {
		PayloadTypeRegistry.playC2S().register(Roll.ID, Roll.CODEC); PayloadTypeRegistry.playS2C().register(Rolled.ID, Rolled.CODEC); PayloadTypeRegistry.playS2C().register(Breath.ID, Breath.CODEC); ServerPlayNetworking.registerGlobalReceiver(Roll.ID, (m, c) -> Vigor.roll(c.player(), m.yaw()));
		PayloadTypeRegistry.playC2S().register(Order.ID, Order.CODEC); PayloadTypeRegistry.playS2C().register(Works.ID, Works.CODEC);
		PayloadTypeRegistry.playC2S().register(Learn.ID, Learn.CODEC); PayloadTypeRegistry.playS2C().register(Learned.ID, Learned.CODEC);
		PayloadTypeRegistry.playS2C().register(Notes.ID, Notes.CODEC); PayloadTypeRegistry.playC2S().register(Pick.ID, Pick.CODEC); ServerPlayNetworking.registerGlobalReceiver(Pick.ID, (m, c) -> { if (Tasks.pick(c.player(), net.minecraft.util.math.BlockPos.fromLong(m.at()), m.what())) Tasks.show(c.player(), net.minecraft.util.math.BlockPos.fromLong(m.at())); });
		PayloadTypeRegistry.playS2C().register(Omen.ID, Omen.CODEC); PayloadTypeRegistry.playS2C().register(Mother.ID, Mother.CODEC); PayloadTypeRegistry.playS2C().register(Tally.ID, Tally.CODEC);
		PayloadTypeRegistry.playC2S().register(Open.ID, Open.CODEC); PayloadTypeRegistry.playC2S().register(Aimed.ID, Aimed.CODEC); PayloadTypeRegistry.playC2S().register(Heave.ID, Heave.CODEC); PayloadTypeRegistry.playS2C().register(Swing.ID, Swing.CODEC); ServerPlayNetworking.registerGlobalReceiver(Aimed.ID, (a, c) -> Combat.aimed(c.player(), a));
		PayloadTypeRegistry.playS2C().register(Scare.ID, Scare.CODEC);
		PayloadTypeRegistry.playS2C().register(Fear.ID, Fear.CODEC);
		PayloadTypeRegistry.playS2C().register(Haunt.ID, Haunt.CODEC);
		PayloadTypeRegistry.playS2C().register(Tale.ID, Tale.CODEC);
		PayloadTypeRegistry.playS2C().register(Cine.ID, Cine.CODEC);
		PayloadTypeRegistry.playS2C().register(Shake.ID, Shake.CODEC);
		PayloadTypeRegistry.playS2C().register(Stage.ID, Stage.CODEC);
		PayloadTypeRegistry.playS2C().register(Fx.ID, Fx.CODEC);
	}

	public static void send(ServerPlayerEntity player, CustomPayload payload) {
		if (ServerPlayNetworking.canSend(player, payload.getId())) ServerPlayNetworking.send(player, payload);
	}
}
