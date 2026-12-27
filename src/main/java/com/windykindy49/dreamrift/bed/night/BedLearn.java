package com.windykindy49.dreamrift.bed.night;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.bed.block.Bricks;
import com.windykindy49.dreamrift.bed.draw.CrayonItem;
import com.windykindy49.dreamrift.bed.entity.BranchEntity;
import com.windykindy49.dreamrift.bed.entity.BrokenEntity;
import com.windykindy49.dreamrift.bed.entity.CaptainEntity;
import com.windykindy49.dreamrift.bed.entity.DollEntity;
import com.windykindy49.dreamrift.bed.entity.DustEntity;
import com.windykindy49.dreamrift.bed.entity.Foe;
import com.windykindy49.dreamrift.bed.entity.MothEntity;
import com.windykindy49.dreamrift.bed.entity.HandEntity;
import com.windykindy49.dreamrift.bed.entity.SitterEntity;
import com.windykindy49.dreamrift.bed.entity.SockEntity;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Sonnik;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementProgress;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;

/** What one has met with here opens its page in the dream book, and does its deed in the tab of the chapter. Nothing of either is seen before. */
public final class BedLearn {
    private static Map<Item, String> byItem;

    private BedLearn() {
    }

    private static Map<Item, String> byItem() {
        if (byItem == null) {
            Map<Item, String> m = new HashMap<>();
            for (Item i : new Item[]{BedItems.BUTTON, BedItems.THREAD, BedItems.SPRING, BedItems.COG, BedItems.RUBBER, BedItems.COTTON, BedItems.BEAD, BedItems.MARBLE, BedItems.COIN, BedItems.CLIP, BedItems.PAPER, BedItems.MATCHBOX, BedItems.SPOOL}) {
                m.put(i, "bed_finds");
            }
            for (Item i : new Item[]{BedItems.BROKEN_YOYO, BedItems.BROKEN_SLINGSHOT, BedItems.BROKEN_PISTOL, BedItems.BROKEN_TOP, BedItems.BROKEN_CAR, BedItems.BROKEN_BEAR, BedItems.BROKEN_SOLDIER}) {
                m.put(i, "bed_mending");
            }
            m.put(BedItems.TORCH, "bed_flashlight");
            for (Item i : new Item[]{BedItems.CUP, BedItems.COCOA, BedItems.NEEDLE, BedItems.SCRAP}) {
                m.put(i, "bed_doll_house");
            }
            m.put(BedItems.BLACK_BUTTON, "bed_doll");
            m.put(BedItems.RAPIER, "bed_rapier");
            for (Item i : new Item[]{BedItems.FUR, BedItems.SILK, BedItems.HOOK, BedItems.SLIPPERS, BedItems.PARACHUTE}) {
                m.put(i, "bed_wardrobe");
            }
            for (Item i : BedItems.WEAR) {
                m.put(i, "bed_sitter");
            }
            m.put(BedItems.VIAL, "bed_vial");
            m.put(BedItems.LAVENDER, "bed_moth");
            m.put(BedItems.CANDLE, "bed_moth");
            m.put(BedItems.SEED, "bed_hamster");
            m.put(BedItems.GRAPPLE, "bed_grapple");
            m.put(BedItems.YOYO, "bed_yoyo");
            m.put(BedItems.SLINGSHOT, "bed_slingshot");
            m.put(BedItems.PISTOL, "bed_water_pistol");
            m.put(BedItems.TOP, "bed_top");
            m.put(BedItems.PLANE, "bed_paper_plane");
            m.put(BedItems.CAR, "bed_car");
            m.put(BedItems.BEAR, "bed_bear");
            m.put(BedItems.SOLDIER, "bed_squad");
            m.put(BedItems.PEG, "bed_fort");
            m.put(BedItems.BLANKET, "bed_fort");
            m.put(BedItems.SOCK, "bed_sock_snake");
            m.put(BedItems.DOMINO, "bed_defence");
            m.put(BedItems.ALBUM, "bed_album");
            for (CrayonItem.Wax w : CrayonItem.Wax.values()) {
                m.put(BedItems.CRAYONS[w.ordinal()], "bed_crayons");
            }
            for (Item b : Bricks.all()) {
                m.put(b, "bed_bricks");
            }
            m.put(BedItems.SHIP, "bed_gift_pirates");
            m.put(BedItems.GLOW_STAR, "bed_gift_space");
            m.put(BedItems.SHIELD, "bed_gift_castle");
            m.put(BedItems.PLOUGH, "bed_gift_dinos");
            m.put(BedItems.JAM, "bed_gift_dacha");
            m.put(BedItems.PAGE, "bed_pages");
            m.put(BedItems.BOOKMARK, "bed_pages");
            m.put(BedItems.STICKER, "bed_stickers");
            byItem = m;
        }
        return byItem;
    }

    public static void learn(ServerPlayerEntity player, String entry) {
        Sonnik.learn(player, entry);
        grant(player, entry);
    }

    /** Does a deed of the chapter's own tab for this one, if there is such a deed and it is not done yet; whether it did. */
    public static boolean grant(ServerPlayerEntity player, String deed) {
        if (player.networkHandler == null || player.getServer() == null) {
            return false;
        }
        Advancement a = player.getServer().getAdvancementLoader().get(Dreamrift.id("bed/" + (deed.startsWith("bed_") ? deed.substring(4) : deed)));
        if (a == null) {
            return false;
        }
        AdvancementProgress p = player.getAdvancementTracker().getProgress(a);
        if (p.isDone()) {
            return false;
        }
        for (String c : p.getUnobtainedCriteria()) {
            player.getAdvancementTracker().grantCriterion(a, c);
        }
        return true;
    }

    static void entered(ServerPlayerEntity player, NightRun run) {
        grant(player, "root");
        learn(player, "bed_light");
        learn(player, "bed_room");
        learn(player, "bed_night");
        learn(player, "bed_shoebox");
        learn(player, "bed_carpet");
        if (run.night() >= 2) {
            learn(player, "bed_town");
        }
        if (run.night() >= 3) {
            learn(player, "bed_desk");
        }
        if (run.night() >= 4) {
            learn(player, "bed_doll_house");
        }
        if (run.night() >= 5) {
            learn(player, "bed_wardrobe");
        }
        if (run.night() >= 7) {
            learn(player, "bed_below");
        }
        DreamerState.of(player).bump("bed_visits", 1);
    }

    public static void all(NightRun run, String what) {
        for (ServerPlayerEntity p : run.players()) {
            if (what.equals("dark")) {
                learn(p, "bed_child");
                learn(p, "bed_defence");
            } else if (what.equals("fear")) {
                learn(p, "bed_child");
                grant(p, "bed_cried");
            }
        }
    }

    public static void found(ServerPlayerEntity player, ItemStack stack) {
        String e = byItem().get(stack.getItem());
        if (e != null) {
            learn(player, e);
        }
        Dreamer d = DreamerState.of(player);
        d.bump("bed_found", stack.getCount());
        NightRun run = com.windykindy49.dreamrift.bed.Rooms.run(player);
        if (run != null) {
            run.finds.taken(stack);
        }
    }

    public static void mended(ServerPlayerEntity player, ItemStack toy) {
        learn(player, "bed_mending");
        String e = byItem().get(toy.getItem());
        if (e != null) {
            learn(player, e);
        }
        if (!com.windykindy49.dreamrift.bed.item.Mending.toy(toy)) {
            return;
        }
        if (DreamerState.of(player).known.add("bed.mended." + net.minecraft.registry.Registries.ITEM.getId(toy.getItem()).getPath()) && DreamerState.of(player).bump("bed_mended", 1) >= com.windykindy49.dreamrift.bed.item.Mending.toys()) {
            grant(player, "bed_toymaker");
        }
    }

    private static String entry(Foe foe) {
        return foe instanceof DustEntity ? "bed_dust" : foe instanceof SockEntity ? "bed_sock_snake" : foe instanceof BrokenEntity ? "bed_broken" : foe instanceof BranchEntity ? "bed_branch" : foe instanceof DollEntity ? "bed_doll" : foe instanceof MothEntity ? "bed_moth" : foe instanceof SitterEntity ? "bed_sitter" : foe instanceof HandEntity ? "bed_hand" : null;
    }

    public static void met(ServerPlayerEntity player, Foe foe) {
        String e = entry(foe);
        if (e != null) {
            learn(player, e);
        }
    }

    public static void beaten(ServerPlayerEntity player, Foe foe) {
        met(player, foe);
        DreamerState.of(player).bump("bed_beaten", 1);
        NightRun run = foe.run();
        if (run != null) {
            run.foes.down(foe);
            if (foe instanceof DustEntity) {
                CaptainEntity.did(run, CaptainEntity.Order.DUST);
            } else if (foe instanceof MothEntity) {
                CaptainEntity.did(run, CaptainEntity.Order.MOTHS);
            }
        }
    }

    /** A sock has got its other one. */
    public static void paired(ServerPlayerEntity player, SockEntity sock) {
        met(player, sock);
        DreamerState.of(player).bump("bed_paired", 1);
        grant(player, "bed_pair");
        if (sock.run() != null) {
            sock.run().foes.down(sock);
        }
    }

    /** A spring has been pulled out of a back. */
    public static void unsprung(ServerPlayerEntity player, BrokenEntity soldier) {
        met(player, soldier);
        DreamerState.of(player).bump("bed_unsprung", 1);
        grant(player, "bed_unsprung");
        NightRun run = soldier.run();
        if (run != null) {
            run.foes.down(soldier);
            CaptainEntity.did(run, CaptainEntity.Order.UNSPRUNG);
        }
    }

    public static void ordered(ServerPlayerEntity player) {
        DreamerState.of(player).bump("bed_orders", 1);
        learn(player, "bed_captain");
        grant(player, "bed_order");
    }
}
