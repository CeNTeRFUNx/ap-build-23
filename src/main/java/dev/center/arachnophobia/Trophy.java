package dev.center.arachnophobia;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.MapColor;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.CustomModelDataComponent;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.state.StateManager;
import net.minecraft.text.Text;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/** What is left of a boss hangs on the wall at home, and whoever has rested under it goes out a little stronger for a day. */
public final class Trophy {
	private Trophy() { }
	public static Block BLOCK;
	public static BlockEntityType<Entity> ENTITY;
	/** What hung over this one when he was last at home, and until when it counts. */
	private static final AttachmentType<List<String>> HALL = AttachmentRegistry.<List<String>>builder().persistent(Codec.STRING.listOf()).copyOnDeath().buildAndRegister(Arachnophobia.id("trophies"));
	private static final AttachmentType<Long> UNTIL = AttachmentRegistry.<Long>builder().persistent(Codec.LONG).copyOnDeath().buildAndRegister(Arachnophobia.id("trophies_until"));

	private enum Gift {
		LIFE(EntityAttributes.MAX_HEALTH, 1, false), BLOW(EntityAttributes.ATTACK_DAMAGE, .015, true), HIDE(EntityAttributes.ARMOR, .5, false), STEP(EntityAttributes.MOVEMENT_SPEED, .005, true);
		final RegistryEntry<EntityAttribute> what; final double each; final boolean share;
		Gift(RegistryEntry<EntityAttribute> what, double each, boolean share) { this.what = what; this.each = each; this.share = share; }
		static Gift of(String id) { return values()[Math.floorMod(id.hashCode(), 4)]; }
	}

	static void register() {
		BLOCK = Content.block("boss_trophy", Board::new, AbstractBlock.Settings.create().mapColor(MapColor.BROWN).strength(1.2f, 1200).sounds(BlockSoundGroup.WOOD).nonOpaque().noCollision());
		ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, Arachnophobia.id("boss_trophy"), FabricBlockEntityTypeBuilder.create(Entity::new, BLOCK).build());
		ServerLivingEntityEvents.AFTER_DEATH.register((e, by) -> { if (Lords.is(e) && e instanceof MobEntity m && e.getWorld() instanceof ServerWorld w) m.dropStack(w, of(Registries.ENTITY_TYPE.getId(e.getType()).getPath())); });
		ServerTickEvents.END_WORLD_TICK.register(w -> { if (w.getTime() % 40 == 0) for (ServerPlayerEntity p : w.getPlayers()) rest(w, p); });
	}
	public static ItemStack of(String id) {
		ItemStack k = new ItemStack(BLOCK); if (id.isEmpty()) return k;
		k.set(DataComponentTypes.CUSTOM_MODEL_DATA, new CustomModelDataComponent(List.of(), List.of(), List.of(id), List.of())); k.set(DataComponentTypes.ITEM_NAME, Text.translatable("block.arachnophobia_nightmare.boss_trophy.of", Text.translatable("entity.arachnophobia_nightmare." + id))); return k;
	}
	private static String id(ItemStack k) { CustomModelDataComponent c = k.get(DataComponentTypes.CUSTOM_MODEL_DATA); return c == null || c.strings().isEmpty() ? "" : c.strings().getFirst(); }
	public static EntityType<?> who(String id) { var i = net.minecraft.util.Identifier.tryParse(Arachnophobia.ID, id); return id.isEmpty() || i == null || !Registries.ENTITY_TYPE.containsId(i) ? null : Registries.ENTITY_TYPE.get(i); }

	/** Under one's own roof: every kind of trophy within twenty-four steps counts once. */
	private static void rest(ServerWorld w, ServerPlayerEntity p) {
		TreeSet<String> hung = new TreeSet<>(); BlockPos at = p.getBlockPos(); long now = w.getServer().getOverworld().getTime();
		for (int x = at.getX() - 24 >> 4; x <= at.getX() + 24 >> 4; x++) for (int z = at.getZ() - 24 >> 4; z <= at.getZ() + 24 >> 4; z++) if (w.isChunkLoaded(x, z)) for (BlockEntity b : w.getChunk(x, z).getBlockEntities().values()) if (b instanceof Entity t && who(t.id) != null && b.getPos().isWithinDistance(at, 24)) hung.add(t.id);
		if (!hung.isEmpty()) { p.setAttached(UNTIL, now + 24000); if (!List.copyOf(hung).equals(p.getAttached(HALL))) p.setAttached(HALL, List.copyOf(hung)); }
		List<String> l = p.getAttachedOrElse(UNTIL, 0L) > now ? p.getAttachedOrElse(HALL, List.of()) : List.of(); if (l.isEmpty() && p.hasAttached(HALL)) { p.removeAttached(HALL); p.removeAttached(UNTIL); }
		Map<Gift, Integer> n = new HashMap<>(); for (String s : l) n.merge(Gift.of(s), 1, Integer::sum);
		for (Gift g : Gift.values()) { EntityAttributeInstance a = p.getAttributeInstance(g.what); if (a == null) continue; var id = Arachnophobia.id("trophy_" + g.name().toLowerCase(java.util.Locale.ROOT)); double want = n.getOrDefault(g, 0) * g.each; EntityAttributeModifier old = a.getModifier(id); if (old == null ? want == 0 : old.value() == want) continue;
			if (old != null) a.removeModifier(id); if (want > 0) a.addTemporaryModifier(new EntityAttributeModifier(id, want, g.share ? EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE : EntityAttributeModifier.Operation.ADD_VALUE)); if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth()); }
	}

	public static class Board extends BlockWithEntity {
		Board(Settings s) { super(s); setDefaultState(getDefaultState().with(Ware.FACING, Direction.NORTH)); }
		@Override protected MapCodec<? extends BlockWithEntity> getCodec() { return createCodec(Board::new); }
		@Override protected void appendProperties(StateManager.Builder<Block, BlockState> b) { b.add(Ware.FACING); }
		@Override protected BlockRenderType getRenderType(BlockState s) { return BlockRenderType.MODEL; }
		@Override protected VoxelShape getOutlineShape(BlockState s, BlockView w, BlockPos p, ShapeContext c) { return switch (s.get(Ware.FACING)) { case NORTH -> createCuboidShape(1, 1, 8, 15, 15, 16); case SOUTH -> createCuboidShape(1, 1, 0, 15, 15, 8); case WEST -> createCuboidShape(8, 1, 1, 16, 15, 15); default -> createCuboidShape(0, 1, 1, 8, 15, 15); }; }
		@Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new Entity(p, s); }
		/** On walls only. */
		@Override public BlockState getPlacementState(ItemPlacementContext c) { for (Direction d : c.getPlacementDirections()) if (d.getAxis().isHorizontal() && c.getWorld().getBlockState(c.getBlockPos().offset(d)).isSideSolidFullSquare(c.getWorld(), c.getBlockPos().offset(d), d.getOpposite())) return getDefaultState().with(Ware.FACING, d.getOpposite()); return null; }
		@Override protected BlockState rotate(BlockState s, BlockRotation r) { return s.with(Ware.FACING, r.rotate(s.get(Ware.FACING))); }
		@Override protected BlockState mirror(BlockState s, BlockMirror m) { return s.rotate(m.getRotation(s.get(Ware.FACING))); }
		@Override public void onPlaced(World w, BlockPos p, BlockState s, LivingEntity by, ItemStack k) { super.onPlaced(w, p, s, by, k); if (w.getBlockEntity(p) instanceof Entity e) { e.id = id(k); e.markDirty(); w.updateListeners(p, s, s, Block.NOTIFY_ALL); } }
		@Override protected void onStateReplaced(BlockState s, World w, BlockPos p, BlockState now, boolean moved) { if (!s.isOf(now.getBlock()) && !w.isClient && w.getBlockEntity(p) instanceof Entity e) dropStack(w, p, of(e.id)); super.onStateReplaced(s, w, p, now, moved); }
		@Override public void appendTooltip(ItemStack k, Item.TooltipContext c, List<Text> l, TooltipType t) {
			String id = id(k); if (id.isEmpty()) return; Gift g = Gift.of(id); l.add(Text.translatable("tooltip.arachnophobia_nightmare.trophy." + g.name().toLowerCase(java.util.Locale.ROOT)).formatted(Formatting.GOLD)); l.add(Text.translatable("tooltip.arachnophobia_nightmare.trophy").formatted(Formatting.GRAY));
		}
	}

	public static class Entity extends BlockEntity {
		public String id = "";
		/** The client keeps here whoever it draws. */
		public Object shown;
		public Entity(BlockPos p, BlockState s) { super(ENTITY, p, s); }
		@Override protected void writeNbt(NbtCompound n, RegistryWrapper.WrapperLookup r) { super.writeNbt(n, r); n.putString("boss", id); }
		@Override protected void readNbt(NbtCompound n, RegistryWrapper.WrapperLookup r) { super.readNbt(n, r); id = n.getString("boss"); shown = null; }
		@Override public Packet<ClientPlayPacketListener> toUpdatePacket() { return BlockEntityUpdateS2CPacket.create(this); }
		@Override public NbtCompound toInitialChunkDataNbt(RegistryWrapper.WrapperLookup r) { return createNbt(r); }
	}
	/** Everybody who can hang on a wall. */
	public static List<String> all() { List<String> l = new ArrayList<>(); for (Kind k : Kind.values()) if (k.boss) l.add(k.id()); for (Critter.Species s : Critter.Species.values()) if (s.mini) l.add(s.id()); return l; }
}
