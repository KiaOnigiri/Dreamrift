package com.windykindy49.dreamrift.deep;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.plane.Nest;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

/** /dreamrift deep ...: for the one who keeps the server. Whether there is the chapter; where the stream runs down; to be set down at the pier or in a layer, asleep already; how much memory is left. */
public final class DeepCommands {
    private DeepCommands() {
    }

    static void init() {
        CommandRegistrationCallback.EVENT.register((dispatcher, access, env) -> dispatcher.register(CommandManager.literal("dreamrift").then(CommandManager.literal("deep").requires(s -> s.hasPermissionLevel(2))
            .executes(c -> {
                c.getSource().sendFeedback(() -> Text.translatable(DeepConfig.chapter ? "command.dreamrift.deep.on" : "command.dreamrift.deep.off"), false);
                return DeepConfig.chapter ? 1 : 0;
            })
            .then(CommandManager.literal("on").executes(c -> turn(c.getSource(), true)))
            .then(CommandManager.literal("off").executes(c -> turn(c.getSource(), false)))
            .then(CommandManager.literal("where").executes(c -> {
                net.minecraft.util.math.BlockPos at = Downflow.common();
                if (at == null) {
                    c.getSource().sendError(Text.translatable("command.dreamrift.deep.where.none"));
                    return 0;
                }
                c.getSource().sendFeedback(() -> Text.translatable("command.dreamrift.deep.where", at.getX(), at.getY(), at.getZ()), false);
                return 1;
            }))
            .then(CommandManager.literal("open").executes(c -> {
                Dreamer d = DreamerState.of(c.getSource().getPlayerOrThrow());
                if (d.count(Nest.WINS) == 0) {
                    d.bump(Nest.WINS, 1);
                }
                ServerPlayerEntity p = c.getSource().getPlayerOrThrow();
                c.getSource().sendFeedback(() -> Text.translatable("command.dreamrift.deep.open", p.getDisplayName()), true);
                return 1;
            }))
            .then(CommandManager.literal("pier").executes(c -> go(c.getSource(), -1)))
            .then(CommandManager.literal("layer").then(CommandManager.argument("n", IntegerArgumentType.integer(0, Deep.LAYERS - 1)).executes(c -> go(c.getSource(), IntegerArgumentType.getInteger(c, "n")))))
            .then(CommandManager.literal("memory").then(CommandManager.argument("n", IntegerArgumentType.integer(1, 100 + Diver.LAYER_ADDS * Deep.LAYERS)).executes(c -> {
                ServerPlayerEntity p = c.getSource().getPlayerOrThrow();
                Diver.of(p).memory = IntegerArgumentType.getInteger(c, "n");
                Memory.sync(p);
                c.getSource().sendFeedback(() -> Text.translatable("command.dreamrift.deep.memory", p.getDisplayName(), Math.round(Diver.of(p).memory), Math.round(Diver.of(p).most())), true);
                return 1;
            }))))));
    }

    private static int turn(ServerCommandSource source, boolean on) {
        Deep.turn(source.getServer(), on);
        source.sendFeedback(() -> Text.translatable(on ? "command.dreamrift.deep.on" : "command.dreamrift.deep.off"), true);
        return 1;
    }

    private static int go(ServerCommandSource source, int layer) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayerEntity player = source.getPlayerOrThrow();
        if (!SleepManager.isAsleep(player) && !SleepManager.fallAsleep(player, false)) {
            return 0;
        }
        set(player, layer);
        source.sendFeedback(() -> layer < 0 ? Text.translatable("command.dreamrift.deep.pier", player.getDisplayName()) : Text.translatable("command.dreamrift.deep.layer", player.getDisplayName(), layer + 1), true);
        return 1;
    }

    /** Sets a sleeper down on their pier (-1) or on the ground of a layer. */
    public static void set(ServerPlayerEntity player, int layer) {
        Ocean ocean = Ocean.of(player);
        if (layer < 0) {
            Deep.settle(player, ocean, new Vec3d(ocean.x() + 30.5, Deep.SURFACE + 2, ocean.z() + 0.5), 90.0F);
            Diver.of(player).newNight(player);
            return;
        }
        int[] at = DeepField.nearGround(ocean.seed, layer, layer == 1 ? 24 : 30, 0);
        Deep.settle(player, ocean, new Vec3d(ocean.x() + at[0] + 0.5, at[2] + 2, ocean.z() + at[1] + 0.5), 90.0F);
    }
}
