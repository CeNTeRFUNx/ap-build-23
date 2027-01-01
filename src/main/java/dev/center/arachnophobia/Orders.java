package dev.center.arachnophobia;

import java.util.Collection;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleFactory;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleRegistry;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.world.GameRules;

/** Short words for the one who runs the world. */
public final class Orders {
	private Orders() { }
	/** Whether what an operator does stays between him and the server. */
	public static final GameRules.Key<GameRules.BooleanRule> QUIET = GameRuleRegistry.register("arachnophobiaQuietCommands", GameRules.Category.CHAT, GameRuleFactory.createBooleanRule(true));

	private static LiteralArgumentBuilder<ServerCommandSource> word(String s) { return CommandManager.literal(s).requires(q -> q.hasPermissionLevel(2)); }
	static void register() {
		CommandRegistrationCallback.EVENT.register((d, access, env) -> {
			d.register(word("tphere").then(CommandManager.argument("who", EntityArgumentType.entities()).executes(c -> {
				ServerPlayerEntity me = c.getSource().getPlayerOrThrow(); Collection<? extends Entity> all = EntityArgumentType.getEntities(c, "who"); int n = 0;
				for (Entity e : all) if (e != me && e.teleport(me.getServerWorld(), me.getX(), me.getY(), me.getZ(), java.util.Set.of(), e.getYaw(), e.getPitch(), true)) n++;
				int k = n; c.getSource().sendFeedback(() -> Text.translatable("command.arachnophobia_nightmare.tphere", k), false); return n;
			})));
			d.register(word("heal").executes(c -> heal(c.getSource(), java.util.List.of(c.getSource().getPlayerOrThrow()))).then(CommandManager.argument("who", EntityArgumentType.entities()).executes(c -> heal(c.getSource(), EntityArgumentType.getEntities(c, "who")))));
		});
	}
	private static int heal(ServerCommandSource s, Collection<? extends Entity> all) {
		int n = 0; for (Entity e : all) if (e instanceof LivingEntity l && l.isAlive()) { l.setHealth(l.getMaxHealth()); l.extinguish(); if (l instanceof ServerPlayerEntity p) p.getHungerManager().add(20, 1); n++; }
		int k = n; s.sendFeedback(() -> Text.translatable("command.arachnophobia_nightmare.heal", k), false); return n;
	}
}
