package com.windykindy49.dreamrift.hotel;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.until;
import static com.windykindy49.dreamrift.hotel.HotelTests.d;
import static com.windykindy49.dreamrift.hotel.HotelTests.guest;
import static com.windykindy49.dreamrift.hotel.HotelTests.head;
import static com.windykindy49.dreamrift.hotel.HotelTests.home;
import static com.windykindy49.dreamrift.hotel.HotelTests.record;
import static com.windykindy49.dreamrift.hotel.HotelTests.server;
import static com.windykindy49.dreamrift.hotel.HotelTests.vial;

import com.windykindy49.dreamrift.DevSelfTest;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.registry.ModEffects;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.advancement.Advancement;
import net.minecraft.block.DoorBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.Recipe;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/**
 * The chapter never begins by itself. Three who dream for many nights on end: one who has not yet been out on the common plane, one who has and walks past
 * the door with the number 1 every night, and one who carries the card about in the pocket. Not one night of theirs is a night in the hotel.
 */
final class HotelTest7 {
    private static final int NIGHTS = 24;
    private static HotelBot newt, walt, carl;
    private static boolean listening, eared;
    /** What the ears have noted: houses that were opened, guests in the hotel's world, words of the hotel to a player's game. */
    private static int opened, inside, stood, early, late, near, ground;
    private static double spent;
    private static int ticks;
    private static final TreeSet<String> TOLD = new TreeSet<>();

    private HotelTest7() {
    }

    private static List<HotelBot> all() {
        return List.of(newt, walt, carl);
    }

    /** Everything of the hotel's that has got into somebody's pockets. */
    private static List<ItemStack> things(HotelBot b) {
        List<ItemStack> out = new ArrayList<>();
        for (int i = 0; i < b.p.getInventory().size(); i++) {
            ItemStack s = b.p.getInventory().getStack(i);
            if (net.minecraft.registry.Registries.ITEM.getId(s.getItem()).getPath().startsWith("hotel_")) {
                out.add(s);
            }
        }
        return out;
    }

    private static List<String> pages(HotelBot b) {
        List<String> out = new ArrayList<>();
        for (String e : Sonnik.ENTRIES) {
            if (Sonnik.APART.test(e) && Sonnik.knows(d(b), e)) {
                out.add(e);
            }
        }
        return out;
    }

    private static int deeds(HotelBot b) {
        int n = 0;
        for (Advancement a : server.getAdvancementLoader().getAdvancements()) {
            if (a.getId().getNamespace().equals(Dreamrift.ID) && a.getId().getPath().startsWith("deeds/hotel/") && b.p.getAdvancementTracker().getProgress(a).isAnyObtained()) {
                n++;
            }
        }
        return n;
    }

    private static int recipes(HotelBot b) {
        int n = 0;
        for (Recipe<?> r : server.getRecipeManager().values()) {
            if (r.getId().getNamespace().equals(Dreamrift.ID) && r.getId().getPath().startsWith("hotel") && b.p.getRecipeBook().contains(r)) {
                n++;
            }
        }
        return n;
    }

    static void script() {
        after(2, () -> {
            newt = guest("Newt", true);
            walt = guest("Walt", true);
            carl = guest("Carl", true);
            d(newt).rank = Dreamer.RANK_LUCID;
            d(walt).rank = Dreamer.RANK_WALKER;
            d(carl).rank = Dreamer.RANK_WALKER;
            record(carl).setKnown();
            carl.p.getInventory().insertStack(new ItemStack(HotelItems.CARD));
            for (HotelBot b : all()) {
                b.p.getInventory().insertStack(vial(20));
                b.p.getInventory().insertStack(new ItemStack(Items.EMERALD, 3));
                b.heard.clear();
            }
            ground = HotelTests.hotel().getChunkManager().getLoadedChunkCount();
            opened = inside = stood = early = late = near = ticks = 0;
            spent = 0.0;
            if (!eared) {
                eared = true;
                ServerTickEvents.END_SERVER_TICK.register(s -> {
                    if (listening) {
                        opened += Stay.all().size();
                        inside += HotelTests.hotel().getPlayers().size();
                        spent += Hotel.cost(s);
                        ticks++;
                    }
                });
            }
            listening = true;
        });
        for (int n = 0; n < NIGHTS; n++) {
            final int night = n;
            after(4, () -> {
                DevSelfTest.night();
                all().forEach(HotelTests::home);
            });
            after(2, () -> all().forEach(b -> b.p.trySleep(head(b))));
            until("night " + (n + 1) + ": all three dream", 260, () -> all().stream().allMatch(b -> SleepManager.isDreaming(b.p)));
            after(12, () -> {
                early += Hotel.entry(newt.p.getUuid()) != null ? 1 : 0;
                late += Hotel.entry(carl.p.getUuid()) != null ? 1 : 0;
                BlockPos door = Hotel.entry(walt.p.getUuid());
                if (door != null) {
                    stood++;
                    if (night % 4 == 1) {
                        // right up to it, to listen
                        walt.moveTo(Vec3d.ofBottomCenter(door.offset(walt.p.getWorld().getBlockState(door).get(DoorBlock.FACING).getOpposite())), 0.0F, 0.0F);
                        near++;
                    }
                }
                check("night " + (night + 1) + ": in dreams of their own", all().stream().allMatch(b -> DreamWorld.isDreamWorld(b.p.getWorld()) && !Hotel.is(b.p.getWorld()) && d(b).hostType.isEmpty()));
            });
            after(night % 4 == 1 ? 200 : 40, () -> all().forEach(b -> SleepManager.wake(b.p, SleepManager.Wake.SELF, 0.0F, null)));
            after(2, () -> {
                all().forEach(b -> {
                    b.p.removeStatusEffect(ModEffects.WEARINESS);
                    TOLD.addAll(b.heard.keySet());
                });
            });
        }
        after(4, () -> {
            listening = false;
            check("in " + NIGHTS + " nights of three dreamers no house of the hotel was ever opened, and nobody was in it", opened == 0 && inside == 0);
            check("nor did it say a word to anybody's game: " + TOLD, TOLD.isEmpty());
            check("it stands empty: no ground is held for it, nothing is built, nothing is to be cleared",
                HotelTests.hotel().getChunkManager().getLoadedChunkCount() <= ground && Works.waiting() == 0 && HotelState.of(server).dirty.isEmpty());
            check(String.format(java.util.Locale.ROOT, "and costs nothing (%.4f ms a tick, over %d of them)", spent / Math.max(1, ticks), ticks), spent / Math.max(1, ticks) < 0.05);

            check("whoever has not been out on the plane never sees a door", early == 0);
            check("nor hears of it: no page, no deed, no recipe, nothing in the pockets, nothing in the record", pages(newt).isEmpty() && deeds(newt) == 0 && recipes(newt) == 0 && things(newt).isEmpty()
                && !d(newt).memory.contains("hotel"));
            check("the door stands in the walker's dreams night after night (" + stood + " of " + NIGHTS + ")", stood >= NIGHTS * 3 / 4 && near > 0);
            check("and waits: " + pages(walt), pages(walt).equals(List.of("hotel_door")) && deeds(walt) == 0 && recipes(walt) == 0 && things(walt).isEmpty() && !record(walt).known());
            check("a guest has no door in the dream any more", late == 0);
            check("a card in the pocket is a card in the pocket", carl.count(HotelItems.CARD) == 1 && things(carl).size() == 1 && deeds(carl) == 0);
            check("nobody has paid anything", all().stream().allMatch(b -> Hotel.inVials(b.p.getInventory()) >= 20 && b.count(Items.EMERALD) == 3));
            check("the book is whole without it: a loose page never tells of the hotel", Sonnik.ENTRIES.stream().anyMatch(Sonnik.APART) && lore());
            all().forEach(HotelBot::leaveGame);
        });
    }

    /** Reads loose pages until there is nothing new in them. */
    private static boolean lore() {
        java.util.Set<String> had = new java.util.HashSet<>(d(newt).known);
        try {
            for (int i = 0; i < 400; i++) {
                String e = Sonnik.learnRandom(newt.p);
                if (e == null) {
                    return i > 50;
                }
                if (Sonnik.APART.test(e)) {
                    return false;
                }
            }
            return false;
        } finally {
            d(newt).known.retainAll(had);
        }
    }
}
