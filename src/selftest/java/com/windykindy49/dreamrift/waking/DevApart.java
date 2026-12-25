package com.windykindy49.dreamrift.waking;

import static com.windykindy49.dreamrift.DevWakingDoor.after;
import static com.windykindy49.dreamrift.DevWakingDoor.check;
import static com.windykindy49.dreamrift.DevWakingDoor.note;
import static com.windykindy49.dreamrift.waking.DevWaking.d;
import static com.windykindy49.dreamrift.waking.DevWaking.home;
import static com.windykindy49.dreamrift.waking.DevWaking.ow;
import static com.windykindy49.dreamrift.waking.DevWaking.p;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.item.MidnightItems;
import com.windykindy49.dreamrift.registry.ModItems;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ActionResult;

/**
 * That this chapter stands beside the way and not on it. Night after night one sleeps and wakes by one's own will, as anybody does who has never laid the coin
 * under a pillow, and not one waking is false, whatever else is so: before the Terror is beaten and after, with the coin on the pillow, in one's pocket,
 * or lost. And nothing in the rest of the mod waits for the chapter: the book is whole without it, and no rank and no other thing asks after it.
 */
final class DevApart {
    private static int nights, wrong;
    private static final java.util.Set<String> known = new java.util.HashSet<>();

    private DevApart() {
    }

    /** One night, from evening to morning, and the way one wakes from it. */
    private static void night(SleepManager.Wake why) {
        DevWaking.sleep();
        DevWaking.laidOut(118, () -> {
            boolean dreams = SleepManager.isDreaming(p);
            wrong += !dreams || Morning.of(p.getUuid()) != null ? 1 : 0;
            SleepManager.wake(p, why, 0.0F, null);
            wrong += SleepManager.isAsleep(p) || p.getWorld() != ow || Morning.of(p.getUuid()) != null || WakingData.peek(d()).contains("stash") ? 1 : 0;
            nights++;
        });
        after(4, () -> wrong += WakingWorld.world(p.getServer()).getPlayers().isEmpty() && p.getWorld() == ow ? 0 : 1);
    }

    private static void nights(String when, int stage) {
        after(1, () -> nights = wrong = 0);
        for (SleepManager.Wake why : new SleepManager.Wake[]{SleepManager.Wake.SELF, SleepManager.Wake.HOURGLASS, SleepManager.Wake.TIMEOUT, SleepManager.Wake.SELF}) {
            night(why);
        }
        after(1, () -> {
            note(when + ": " + nights + " nights, " + wrong + " times something was not as it should be");
            check(when + ": every waking is a true one", () -> nights == 4 && wrong == 0);
            check(when + ": and nothing of the chapter has happened", () -> d().count("false_mornings") == 0 && WakingData.stage(d()) == stage && WakingData.peek(d()).getInt("been") == 0
                && d().known.stream().noneMatch(k -> k.startsWith("entry.waking_") && !k.equals("entry.waking_coin")));
        });
    }

    static void nights(MinecraftServer server) {
        int[] wins = new int[1], falses = new int[1];
        after(5, () -> {
            DevWaking.begin();
            Dreamer d = d();
            wins[0] = d.count(MidnightItems.WINS);
            falses[0] = d.count("false_mornings");
            known.clear();
            known.addAll(d.known);
            d.memory.remove(WakingData.KEY);
            d.bump(MidnightItems.WINS, -wins[0]);
            d.bump("false_mornings", -falses[0]);
            d.known.removeIf(k -> k.startsWith("entry.waking_"));
            Coin.hide(p.getUuid());
            p.getInventory().clear();
            // a coin out of the box of whoever keeps the server
            p.getInventory().selectedSlot = 8;
            p.getInventory().setStack(8, new ItemStack(WakingThings.COIN));
            p.teleport(ow, home.foot.getX() + 1.5, home.foot.getY(), home.foot.getZ() + 0.5, 90.0F, 0.0F);
            check("before the Terror is beaten there is no such chapter, and a coin cannot be laid under a pillow", () -> !Waking.open(d) && DevWaking.use(ow, home.foot) != ActionResult.SUCCESS && p.getMainHandStack().isOf(WakingThings.COIN) && WakingData.coin(d) == WakingData.NONE);
        });
        nights("before the Terror is beaten", 0);
        after(2, () -> {
            check("and no coin stands on the pillow, and nobody goes after one", () -> ow.getEntitiesByType(WakingThings.COIN_ENTITY, e -> true).isEmpty() && WakingData.coin(d()) == WakingData.NONE && !Waking.open(d()));
            p.getInventory().clear();
            d().bump(MidnightItems.WINS, 1);
        });
        nights("with the coin on the pillow", 0);
        after(2, () -> {
            check("there it stands, and has been left standing", () -> WakingData.coin(d()) == WakingData.ON_PILLOW && !ow.getEntitiesByType(WakingThings.COIN_ENTITY, e -> true).isEmpty());
            p.getInventory().selectedSlot = 8;
            ow.getEntitiesByType(WakingThings.COIN_ENTITY, e -> true).get(0).interact(p, net.minecraft.util.Hand.MAIN_HAND);
            check("one takes it", () -> p.getMainHandStack().isOf(WakingThings.COIN) && WakingData.coin(d()) == WakingData.TAKEN);
        });
        nights("with the coin in one's pocket", 0);
        after(2, () -> p.getInventory().clear());
        nights("with the coin lost", 0);
        after(2, () -> {
            // ---- the rest of the mod does not wait for it
            Dreamer d = d();
            java.util.Set<String> had = new java.util.HashSet<>(d.known);
            for (String e : Sonnik.ENTRIES) {
                if (!e.startsWith("waking_")) {
                    d.known.add(e.startsWith("page_") ? "story." + e.substring(5) : "entry." + e);
                }
            }
            check("the book is whole without its chapters", () -> Sonnik.ENTRIES.stream().filter(e -> !Sonnik.APART.test(e)).allMatch(e -> Sonnik.knows(d, e)) && Sonnik.ENTRIES.stream().anyMatch(e -> Sonnik.APART.test(e) && !Sonnik.knows(d, e)));
            d.known.retainAll(had);
            // (what the main way asks for is written in recipes, loot and trade; none of it is a thing of this chapter)
            check("nothing is made of its things, and nothing asks for them", () -> server.getRecipeManager().values().stream().noneMatch(DevApart::asks));
            check("the lists of what is found and traded do not know them either", () -> server.getLootManager().getIds(net.minecraft.loot.LootDataType.LOOT_TABLES).stream().noneMatch(id -> id.getNamespace().equals("dreamrift") && id.getPath().contains("waking")));
            // back to where the other sittings left it
            d.known.clear();
            d.known.addAll(known);
            d.bump(MidnightItems.WINS, wins[0] - d.count(MidnightItems.WINS));
            d.bump("false_mornings", falses[0] - d.count("false_mornings"));
            Coin.hide(p.getUuid());
            WakingData.coin(d, WakingData.TAKEN, null, null);
        });
        after(5, DevWaking::end);
    }

    /** Whether this recipe wants one of the two things of the chapter by name, or makes one. */
    private static boolean asks(net.minecraft.recipe.Recipe<?> r) {
        for (ItemStack thing : new ItemStack[]{new ItemStack(WakingThings.COIN), new ItemStack(WakingThings.FACE)}) {
            if (r.getOutput(p.getServer().getRegistryManager()).isOf(thing.getItem())) {
                return true;
            }
            for (net.minecraft.recipe.Ingredient i : r.getIngredients()) {
                if (i.getMatchingStacks().length < 20 && i.test(thing)) {
                    return true;
                }
            }
        }
        return false;
    }
}
