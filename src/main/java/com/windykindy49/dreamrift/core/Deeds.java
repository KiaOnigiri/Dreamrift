package com.windykindy49.dreamrift.core;

import com.windykindy49.dreamrift.Dreamrift;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementProgress;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * The deeds of a dreamer as the game's tab of advancements shows them. A deed is done when the chapter of the dream book that it is
 * named after opens, or when a rank is reached; two more count chapters: all nine fears, and the whole book. Nothing is kept here:
 * what a dreamer knows and what rank they hold is the record, and the tab is brought level with it when they come in, when a
 * chapter opens and every few seconds after, so one who had the book before there was a tab finds the tab filled in.
 */
public final class Deeds {
    private Deeds() {
    }

    public static void init() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> server.execute(() -> level(handler.player)));
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 100 == 37) {
                for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                    level(player);
                }
            }
        });
    }

    /** A chapter has opened for this dreamer. Whether the game has told of it itself, by an advancement of the same name. */
    public static boolean learned(ServerPlayerEntity player, String entry) {
        if (!real(player)) {
            return false;
        }
        boolean told = grant(player, entry);
        counted(player, DreamerState.of(player));
        return told;
    }

    /** One more kind of the wonders of a dream has been met; how many that makes. */
    public static void wonders(ServerPlayerEntity player, int kinds) {
        if (!real(player)) {
            return;
        }
        if (kinds >= 10) {
            grant(player, "wonders_10");
        }
        if (kinds >= Wonders.Wonder.values().length) {
            grant(player, "wonders_all");
        }
    }

    /** One who is not there to be told has no tab to fill. */
    private static boolean real(ServerPlayerEntity player) {
        return player.networkHandler != null && player.getServer() != null && player.getServer().getPlayerManager().getPlayer(player.getUuid()) == player;
    }

    /** Brings the tab level with what the dreamer knows and is. */
    public static void level(ServerPlayerEntity player) {
        if (!real(player)) {
            return;
        }
        Dreamer d = DreamerState.peek(player.getServer(), player.getUuid());
        if (d == null) {
            return;
        }
        for (int rank = 1; rank <= d.rank && rank <= Dreamer.RANK_WEAVER; rank++) {
            grant(player, "rank_" + rank);
        }
        for (String known : d.known) {
            if (known.startsWith("entry.")) {
                grant(player, known.substring(6));
            }
        }
        counted(player, d);
    }

    private static void counted(ServerPlayerEntity player, Dreamer d) {
        boolean fears = true, book = true;
        for (String e : Sonnik.ENTRIES) {
            if (Sonnik.APART.test(e)) {
                continue;
            }
            boolean knows = Sonnik.knows(d, e);
            book &= knows;
            fears &= knows || !e.startsWith("fear_");
        }
        if (fears) {
            grant(player, "all_fears");
        }
        if (book) {
            grant(player, "whole_book");
        }
    }

    /** Marks a deed done, if there is such a deed and it is not done yet; whether it did. */
    private static boolean grant(ServerPlayerEntity player, String id) {
        Advancement deed = player.getServer().getAdvancementLoader().get(Dreamrift.id("deeds/" + id));
        if (deed == null) {
            return false;
        }
        AdvancementProgress progress = player.getAdvancementTracker().getProgress(deed);
        if (progress.isDone()) {
            return false;
        }
        for (String criterion : progress.getUnobtainedCriteria()) {
            player.getAdvancementTracker().grantCriterion(deed, criterion);
        }
        return true;
    }
}
