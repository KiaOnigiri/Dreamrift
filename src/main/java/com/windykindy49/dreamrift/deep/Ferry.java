package com.windykindy49.dreamrift.deep;

import com.windykindy49.dreamrift.deep.entity.FerrywomanEntity;
import com.windykindy49.dreamrift.deep.net.DeepNet;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;

/** What the ferrywoman says, what she takes for what, and what she can do to the bell. */
public final class Ferry {
    /** A part of the bell: its bit (see {@link Diver}), its name, the layer whose deed must be done first (-1: none), the part that must be there before it (0: none), and what it takes. */
    public record Part(int bit, String id, int after, int needs, ItemStack... cost) {
    }

    public record Trade(ItemStack[] in, ItemStack out) {
    }

    public static final Part[] PARTS = {
        new Part(Diver.HULL, "hull", 0, 0, new ItemStack(DeepThings.BRASS, 6), new ItemStack(DeepThings.PEARL, 3)),
        new Part(Diver.HULL_2, "hull_2", 1, Diver.HULL, new ItemStack(DeepThings.BRASS, 12), new ItemStack(DeepThings.PEARL, 6), new ItemStack(DeepThings.CHAIN_ITEM, 4)),
        new Part(Diver.HULL_3, "hull_3", 3, Diver.HULL_2, new ItemStack(DeepThings.BRASS, 16), new ItemStack(DeepThings.PEARL, 8), new ItemStack(DeepThings.SHACKLE, 3)),
        new Part(Diver.LANTERN, "lantern", -1, 0, new ItemStack(DeepThings.BRASS, 3), new ItemStack(DeepThings.PEARL, 2)),
        new Part(Diver.SCREW, "screw", 0, 0, new ItemStack(DeepThings.BRASS, 5), new ItemStack(DeepThings.PEARL, 2)),
        new Part(Diver.ARM, "arm", 1, 0, new ItemStack(DeepThings.BRASS, 6), new ItemStack(DeepThings.CHAIN_ITEM, 2)),
        new Part(Diver.SHELF, "shelf", 0, 0, new ItemStack(DeepThings.BRASS, 2), new ItemStack(DeepThings.LETTER, 3)),
        new Part(Diver.HARPOON, "harpoon", 2, 0, new ItemStack(DeepThings.BRASS, 8), new ItemStack(DeepThings.CHAIN_ITEM, 6)),
        new Part(Diver.SONAR, "sonar", 3, 0, new ItemStack(DeepThings.BRASS, 8), new ItemStack(DeepThings.PEARL, 4), new ItemStack(DeepThings.SHACKLE, 2))};

    public static Part part(int bit) {
        for (Part p : PARTS) {
            if (p.bit == bit) {
                return p;
            }
        }
        return null;
    }

    private static ItemStack s(Item i, int n) {
        return new ItemStack(i, n);
    }

    public static final Trade[] TRADES = {
        new Trade(new ItemStack[]{s(DeepThings.UMBRELLA, 1)}, s(DeepThings.BRASS, 2)),
        new Trade(new ItemStack[]{s(DeepThings.TOY, 1)}, s(DeepThings.PEARL, 1)),
        new Trade(new ItemStack[]{s(DeepThings.LETTER, 2)}, s(DeepThings.TAG, 2)),
        new Trade(new ItemStack[]{s(DeepThings.SCRAP, 4)}, s(DeepThings.BRASS, 1)),
        new Trade(new ItemStack[]{s(DeepThings.BRASS, 1)}, s(DeepThings.CHAIN_ITEM, 2)),
        new Trade(new ItemStack[]{s(DeepThings.BRASS, 2), s(DeepThings.PEARL, 1)}, s(DeepThings.BUOY_ITEM, 1)),
        new Trade(new ItemStack[]{s(DeepThings.BRASS, 2), s(DeepThings.LETTER, 1)}, s(DeepThings.NET, 1)),
        new Trade(new ItemStack[]{s(DeepThings.BRASS, 4), s(DeepThings.PEARL, 3)}, s(DeepThings.DOME, 1)),
        new Trade(new ItemStack[]{s(DeepThings.BRASS, 2), s(DeepThings.GRASS_ITEM, 4)}, s(DeepThings.PASSAGE, 2)),
        new Trade(new ItemStack[]{s(DeepThings.PEARL, 2)}, s(Items.EXPERIENCE_BOTTLE, 4)),
        new Trade(new ItemStack[]{s(DeepThings.PEARL, 4), s(DeepThings.LETTER, 2)}, s(DeepThings.CAMERA, 1)),
        new Trade(new ItemStack[]{s(DeepThings.SHACKLE, 2), s(DeepThings.BRASS, 3)}, s(DeepThings.HARPOON_ITEM, 1)),
        new Trade(new ItemStack[]{s(DeepThings.TETHER_ITEM, 8)}, s(DeepThings.BRASS, 1)),
        new Trade(new ItemStack[]{s(DeepThings.LURE, 1)}, s(DeepThings.PEARL, 3))};

    /** Her words, a topic a line of them; how many lines there are of each. */
    private static final String[] TOPICS = {"meet", "ask", "umbrella", "street", "named", "whales", "sung", "anchors", "slept", "silence", "called", "idle0", "idle1", "idle2", "idle3", "idle4", "hull", "doze", "cross", "below", "train", "calm", "wide"};
    private static final int[] LINES = {3, 2, 2, 2, 1, 2, 1, 3, 2, 2, 2, 2, 2, 1, 2, 1, 2, 1, 2, 2, 2, 2, 2};

    /** In what is known of their talks: that the one who sleeps was woken while they were by. She will ask who it was. */
    public static final int WOKE = 1 << 15;

    private Ferry() {
    }

    public static int lines(String topic) {
        for (int i = 0; i < TOPICS.length; i++) {
            if (TOPICS[i].equals(topic)) {
                return LINES[i];
            }
        }
        return 1;
    }

    /** What she has to say to this one now; null when there is nothing new and it is down to business. */
    static String topic(ServerPlayerEntity player, Diver diver) {
        if (!diver.met) {
            return "meet";
        }
        if (!diver.gift(0) && has(player.getInventory(), DeepThings.HER_UMBRELLA) > 0) {
            return "umbrella";
        }
        if (!diver.gift(0) && (diver.talk & 1) == 0) {
            return "ask";
        }
        if (diver.gift(0) && diver.has(Diver.HULL) && (diver.talk & 2) == 0) {
            return "street";
        }
        if (diver.gift(1) && (diver.talk & 4) == 0) {
            return "named";
        }
        if (diver.gift(1) && diver.has(Diver.HULL_2) && (diver.talk & 8) == 0) {
            return "whales";
        }
        if (diver.gift(2) && (diver.talk & 16) == 0) {
            return "sung";
        }
        if (diver.gift(2) && diver.has(Diver.HULL_2) && (diver.talk & 128) == 0) {
            return "anchors";
        }
        if (diver.gift(3) && (diver.talk & 256) == 0) {
            return "slept";
        }
        if (diver.gift(3) && diver.has(Diver.HULL_3) && (diver.talk & 512) == 0) {
            return "silence";
        }
        if (diver.gift(4) && (diver.talk & 1024) == 0) {
            return "called";
        }
        if ((diver.talk & WOKE) != 0) {
            return "wide";
        }
        if (diver.gift(4) && diver.has(Diver.HULL_3) && (diver.talk & 2048) == 0) {
            return "below";
        }
        if (diver.gift(5) && (diver.talk & 4096) == 0) {
            return "train";
        }
        if ((diver.talk & 64) != 0 && (diver.talk & 32) == 0) {
            return "hull";
        }
        if (diver.gift(6) && (diver.talk & 8192) == 0) {
            return "calm";
        }
        return null;
    }

    /** Spoken to. While she is speaking one had better not: she loses the thread and begins again. */
    public static void speak(ServerPlayerEntity player, FerrywomanEntity her) {
        Diver diver = Diver.of(player);
        if (her.dozes()) {
            her.doze(0);
            her.say("doze", lines("doze"), player);
            return;
        }
        if (her.speaking()) {
            if (her.crossed()) {
                player.getWorld().playSound(null, her.getBlockPos(), DeepSounds.FERRY_CROSS, SoundCategory.NEUTRAL, 1.0F, 1.0F);
            }
            return;
        }
        String topic = topic(player, diver);
        if (topic == null) {
            DeepNet.ferry(player, her, diver);
            return;
        }
        her.say(topic, lines(topic), player);
    }

    /** She has said it all: what comes of it. */
    public static void said(ServerPlayerEntity player, String topic) {
        Diver diver = Diver.of(player);
        switch (topic) {
            case "meet" -> {
                diver.met = true;
                player.getInventory().offerOrDrop(new ItemStack(DeepThings.CAMERA));
                player.getInventory().offerOrDrop(new ItemStack(DeepThings.ALBUM));
                Diver.log(player, "deep_ferry");
                Diver.log(player, "deep_photos");
                Diver.log(player, "deep_bell");
                DeepDeeds.give(player, "root");
            }
            case "ask" -> diver.talk |= 1;
            case "umbrella" -> {
                if (take(player.getInventory(), DeepThings.HER_UMBRELLA, 1)) {
                    diver.done(player, 0);
                }
            }
            case "street" -> diver.talk |= 2;
            case "named" -> diver.talk |= 4;
            case "whales" -> diver.talk |= 8;
            case "sung" -> diver.talk |= 16;
            case "hull" -> diver.talk |= 32;
            case "anchors" -> diver.talk |= 128;
            case "slept" -> diver.talk |= 256;
            case "silence" -> diver.talk |= 512;
            case "called" -> diver.talk |= 1024;
            case "below" -> diver.talk |= 2048;
            case "train" -> diver.talk |= 4096;
            case "calm" -> diver.talk |= 8192;
            case "wide" -> diver.talk &= ~WOKE;
            default -> {
            }
        }
        diver.save();
    }

    static int has(PlayerInventory inv, Item what) {
        int n = 0;
        for (int i = 0; i < inv.size(); i++) {
            n += inv.getStack(i).isOf(what) ? inv.getStack(i).getCount() : 0;
        }
        return n;
    }

    static boolean take(PlayerInventory inv, Item what, int n) {
        if (has(inv, what) < n) {
            return false;
        }
        for (int i = 0; i < inv.size() && n > 0; i++) {
            ItemStack at = inv.getStack(i);
            if (at.isOf(what)) {
                int k = Math.min(n, at.getCount());
                at.decrement(k);
                n -= k;
            }
        }
        return true;
    }

    /** Whether they have it all. */
    public static boolean pays(ServerPlayerEntity player, ItemStack[] cost) {
        for (ItemStack c : cost) {
            if (has(player.getInventory(), c.getItem()) < c.getCount()) {
                return false;
            }
        }
        return true;
    }

    public static boolean pay(ServerPlayerEntity player, ItemStack[] cost) {
        if (!pays(player, cost)) {
            return false;
        }
        for (ItemStack c : cost) {
            take(player.getInventory(), c.getItem(), c.getCount());
        }
        return true;
    }

    private static FerrywomanEntity by(ServerPlayerEntity player) {
        List<FerrywomanEntity> near = player.getWorld().getEntitiesByClass(FerrywomanEntity.class, player.getBoundingBox().expand(7.0), e -> e.isAlive());
        return near.isEmpty() ? null : near.get(0);
    }

    public static boolean trade(ServerPlayerEntity player, int index) {
        FerrywomanEntity her = by(player);
        if (her == null || index < 0 || index >= TRADES.length || !pay(player, TRADES[index].in)) {
            return false;
        }
        player.getInventory().offerOrDrop(TRADES[index].out.copy());
        player.getWorld().playSound(null, her.getBlockPos(), DeepSounds.NEEDLES, SoundCategory.NEUTRAL, 1.0F, 1.1F);
        return true;
    }

    public static boolean part(ServerPlayerEntity player, int index) {
        FerrywomanEntity her = by(player);
        Diver diver = Diver.of(player);
        if (her == null || index < 0 || index >= PARTS.length) {
            return false;
        }
        Part part = PARTS[index];
        if (diver.has(part.bit) || part.after >= 0 && !diver.gift(part.after) || part.needs != 0 && !diver.has(part.needs) || !pay(player, part.cost)) {
            return false;
        }
        diver.parts |= part.bit;
        diver.save();
        her.work();
        player.getWorld().playSound(null, her.getBlockPos(), DeepSounds.FERRY_WORK, SoundCategory.NEUTRAL, 1.0F, 1.0F);
        DeepDeeds.give(player, "part");
        DeepNet.ferry(player, her, diver);
        return true;
    }

    /** What she says of an evening to whoever sits by: for the checks and the client to know the keys. */
    public static List<String> keys() {
        List<String> all = new ArrayList<>();
        for (int i = 0; i < TOPICS.length; i++) {
            for (int n = 0; n < LINES[i]; n++) {
                all.add("ferry.dreamrift.deep." + TOPICS[i] + "." + n);
            }
        }
        return all;
    }

    public static Text line(String topic, int n) {
        return Text.translatable("ferry.dreamrift.deep." + topic + "." + n);
    }
}
