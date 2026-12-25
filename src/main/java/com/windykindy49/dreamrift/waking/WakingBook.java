package com.windykindy49.dreamrift.waking;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import java.util.List;
import java.util.Map;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementProgress;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

/**
 * What the dream book says of false awakenings, and which deeds stand in their tab. Neither says a word while one is still in a false morning: the
 * book is written on, and the tab filled in, once one has woken in earnest.
 */
public final class WakingBook {
    /** The chapters of the mornings, by their number. */
    private static final String[] MORNINGS = {"", "waking_plain", "waking_day_off", "waking_yesterday", "waking_inside_out", "waking_nobody", "waking_eyes", "waking_table"};
    /** The mark of one who has felt something of what the Double does: dreams are missing, he has been seen in the upper reaches, or has picked up what was let fall there. */
    static final String HINDERED = "hindered";
    /** So many different oddities found are a deed. */
    static final int KEEN = 20, KEENEST = 40;

    private WakingBook() {
    }

    /** One has come to a morning of this kind. Its chapter opens when one has woken from it, whether one has seen through it or not. */
    static void been(Dreamer d, int kind) {
        NbtCompound n = WakingData.of(d);
        n.putInt("been", n.getInt("been") | 1 << kind);
    }

    /** The last thing in every true waking: what has been met with since one fell asleep is written down. */
    static void woke(ServerPlayerEntity player, Dreamer d) {
        if (!Waking.open(d)) {
            return;
        }
        int been = WakingData.peek(d).getInt("been");
        for (int kind = 1; kind < MORNINGS.length; kind++) {
            if ((been & 1 << kind) != 0) {
                Sonnik.learn(player, MORNINGS[kind]);
            }
        }
        if (WakingData.stage(d) >= 1) {
            Sonnik.learn(player, "waking_mornings");
            Sonnik.learn(player, "waking_oddities");
            Sonnik.learn(player, "waking_checks");
        }
        if (Checks.learnt(d) >= 1) {
            Sonnik.learn(player, "waking_checks");
            Sonnik.learn(player, "waking_lucid");
        }
        // (the page about him is there from the first time he has been in one's way: whoever has never laid the coin is to find in the book what has become of their dreams, and
        // what can be done about it)
        if (WakingData.stage(d) >= 2 || WakingData.has(d, "marks", "met") || WakingData.has(d, "marks", HINDERED)) {
            Sonnik.learn(player, "waking_double");
        }
        if (Waking.passed(d)) {
            Sonnik.learn(player, "waking_guard");
            Sonnik.learn(player, "waking_errands");
        }
        if (WakingData.has(d, "marks", "together")) {
            Sonnik.learn(player, "waking_together");
        }
        level(player, d);
    }

    /** What the book notes of its reader at the end of these chapters. */
    public static void notes(Dreamer d, Map<String, Text> notes) {
        NbtCompound n = WakingData.peek(d);
        if (d.count("false_mornings") > 0) {
            notes.put("waking_mornings", Text.translatable("sonnik.dreamrift.waking_mornings.note", Math.min(Waking.MORNINGS, WakingData.stage(d)), d.count("false_mornings")));
        }
        List<String> found = WakingData.words(d, "oddities");
        if (!found.isEmpty()) {
            MutableText all = Text.translatable("sonnik.dreamrift.waking_oddities.note", found.size(), Oddities.ALL.size());
            for (String id : Oddities.ALL.keySet()) {
                if (found.contains(id)) {
                    all.append("\n").append(Text.translatable("oddity.dreamrift." + id));
                }
            }
            notes.put("waking_oddities", all);
        }
        List<String> learnt = WakingData.words(d, "checks");
        if (!learnt.isEmpty()) {
            MutableText all = Text.translatable("sonnik.dreamrift.waking_checks.note", learnt.size());
            String between = "\n";
            for (String id : Checks.FIVE) {
                if (learnt.contains(id)) {
                    all.append(between).append(Text.translatable("check.dreamrift." + id));
                    between = " · ";
                }
            }
            notes.put("waking_checks", all);
        }
        if (n.contains("best")) {
            notes.put("waking_table", Text.translatable("sonnik.dreamrift.waking_table.note", n.getInt("best")));
        }
        if (n.getInt("beaten") > 0) {
            notes.put("waking_guard", Text.translatable("sonnik.dreamrift.waking_guard.note", n.getInt("beaten")));
        }
        int things = 0;
        NbtList kept = n.getList("kept", NbtElement.COMPOUND_TYPE);
        for (NbtElement e : kept) {
            things += ItemStack.fromNbt((NbtCompound)e).getCount();
        }
        if ((n.getInt("tithe") > 0 || things > 0) && !Waking.passed(d)) {
            notes.put("waking_double", Text.translatable("sonnik.dreamrift.waking_double.note", n.getInt("tithe"), things));
        }
    }

    // ------------------------------------------------------------------------------------------------ the tab

    /** Something has been done that is a deed by itself. */
    static void mark(Dreamer d, String what) {
        WakingData.add(d, "marks", what);
    }

    static void tick(MinecraftServer server) {
        if (server.getTicks() % 100 != 61) {
            return;
        }
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            Dreamer d = DreamerState.peek(server, player.getUuid());
            if (d != null && !SleepManager.isAsleep(player) && !WakingData.peek(d).isEmpty()) {
                level(player, d);
            }
        }
    }

    /** Brings the tab level with what is so. */
    static void level(ServerPlayerEntity player, Dreamer d) {
        if (player.networkHandler == null || player.getServer() == null || player.getServer().getPlayerManager().getPlayer(player.getUuid()) != player) {
            return;
        }
        int stage = WakingData.stage(d), checks = Checks.learnt(d), found = WakingData.words(d, "oddities").size();
        grant(player, "root", stage >= 1 || WakingData.has(d, "marks", "laid"));
        grant(player, "seen_through", stage >= 1);
        grant(player, "day_off", stage >= 2);
        grant(player, "yesterday", stage >= 3);
        grant(player, "inside_out", stage >= 4);
        grant(player, "nobody", stage >= 5);
        grant(player, "eyes", stage >= 6);
        grant(player, "table", WakingData.passed(d));
        grant(player, "all_nine", WakingData.peek(d).getInt("best") >= Table.NINE);
        grant(player, "guard", WakingData.peek(d).getInt("beaten") > 0);
        boolean all = true;
        for (Errand.Kind kind : Errand.Kind.values()) {
            all &= WakingData.has(d, "marks", "errand_" + kind.id);
        }
        grant(player, "errands", all);
        grant(player, "not_the_one", WakingData.has(d, "marks", "not_the_one"));
        grant(player, "twice", WakingData.has(d, "marks", "twice"));
        grant(player, "check", checks >= 1);
        grant(player, "all_checks", checks >= Checks.FIVE.size());
        grant(player, "lucid", WakingData.has(d, "marks", "lucid"));
        grant(player, "keen", found >= KEEN);
        grant(player, "keenest", found >= KEENEST);
        grant(player, "face", WakingData.has(d, "marks", "thrown"));
        grant(player, "met", WakingData.has(d, "marks", "met"));
    }

    private static void grant(ServerPlayerEntity player, String id, boolean done) {
        Advancement deed = done ? player.getServer().getAdvancementLoader().get(Dreamrift.id("waking/" + id)) : null;
        if (deed == null) {
            return;
        }
        AdvancementProgress progress = player.getAdvancementTracker().getProgress(deed);
        if (!progress.isDone()) {
            for (String criterion : progress.getUnobtainedCriteria()) {
                player.getAdvancementTracker().grantCriterion(deed, criterion);
            }
        }
    }
}
