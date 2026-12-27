package com.windykindy49.dreamrift.hotel;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.command.CommandSource;
import net.minecraft.command.argument.IdentifierArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** For whoever writes rooms for the hotel: "/dreamrift hotel rooms" says what is wrong with them, and "/dreamrift hotel room" has the next door lead into one. */
final class RoomCommand {
    /** So many of the lines of the log are said here at the most. */
    private static final int SAID = 10;

    private RoomCommand() {
    }

    static void init() {
        CommandRegistrationCallback.EVENT.register((dispatcher, access, env) -> dispatcher.register(CommandManager.literal("dreamrift").requires(s -> s.hasPermissionLevel(2)).then(CommandManager.literal("hotel")
            .then(CommandManager.literal("rooms").executes(RoomCommand::rooms))
            .then(CommandManager.literal("room").then(CommandManager.argument("room", IdentifierArgumentType.identifier())
                .suggests((c, b) -> CommandSource.suggestIdentifiers(RoomPlans.all().stream().filter(p -> p.to > 0).map(p -> p.id), b))
                .executes(RoomCommand::room))))));
    }

    private static int rooms(CommandContext<ServerCommandSource> c) {
        int n = RoomPlans.TROUBLES.size();
        c.getSource().sendFeedback(() -> Text.translatable("command.dreamrift.hotel.rooms", RoomPlans.all().size(), n), false);
        for (int i = 0; i < Math.min(SAID, n); i++) {
            Text line = Text.literal(RoomPlans.TROUBLES.get(i));
            c.getSource().sendFeedback(() -> line, false);
        }
        return RoomPlans.all().size();
    }

    private static int room(CommandContext<ServerCommandSource> c) throws CommandSyntaxException {
        ServerPlayerEntity p = c.getSource().getPlayerOrThrow();
        Identifier id = IdentifierArgumentType.getIdentifier(c, "room");
        RoomPlan plan = RoomPlans.plan(id.getNamespace().equals("minecraft") ? id.getPath() : id.toString());
        if (plan == null || plan.to == 0) {
            c.getSource().sendError(Text.translatable("command.dreamrift.hotel.room.none", id.toString()));
            return 0;
        }
        Lodger l = Stay.lodger(p);
        if (l == null || l.room == null || !next(l, plan, p.getRandom().nextLong())) {
            c.getSource().sendError(Text.translatable(l == null || l.room == null ? "command.dreamrift.hotel.room.outside" : "command.dreamrift.hotel.room.not_here"));
            return 0;
        }
        c.getSource().sendFeedback(() -> Text.translatable("command.dreamrift.hotel.room.set", plan.id.toString()), true);
        return 1;
    }

    /** Behind the door this guest will open next there is that room. */
    static boolean next(Lodger l, RoomPlan plan, long seed) {
        if (l.room.lane != null) {
            return l.room.lane.instead(l.room, plan, seed);
        }
        int from = FloorPlan.after(l.room.number);
        if (!Further.leads(l.stay, from)) {
            return false;
        }
        Lane lane = l.stay.lane(from, false);
        return lane.instead(lane.room(0), plan, seed);
    }
}
