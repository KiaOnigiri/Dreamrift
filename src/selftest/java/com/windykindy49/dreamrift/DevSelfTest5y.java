package com.windykindy49.dreamrift;

import static com.windykindy49.dreamrift.DevSelfTest.Y;
import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.d;
import static com.windykindy49.dreamrift.DevSelfTest.ow;

import com.windykindy49.dreamrift.block.MoonNailBlock;
import com.windykindy49.dreamrift.core.BorrowedNight;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.core.TimeRules;
import com.windykindy49.dreamrift.entity.SleeplessEntity;
import com.windykindy49.dreamrift.item.KeepsTrophyRecipe;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.List;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.recipe.CraftingRecipe;
import net.minecraft.recipe.RecipeType;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

/** Night that is taken from one place and put in another: a bottle held up to the sky; the four nails and what each is made after; who comes for them, who watches by them, and what is owed. */
public final class DevSelfTest5y {
    private static ServerPlayerEntity p;
    private static MinecraftServer server;
    private static final BlockPos AT = new BlockPos(24, Y, 24);
    private static long was;
    private static int debt, one, two, before;
    private static float grown;
    private static int[] numbers;
    private static final List<ItemStack> pockets = new java.util.ArrayList<>();

    private DevSelfTest5y() {
    }

    private static BorrowedNight night() {
        return BorrowedNight.of(server);
    }

    private static long tod() {
        return ow.getTimeOfDay() % 24000L;
    }

    private static void hour(long h) {
        ow.setTimeOfDay(ow.getTimeOfDay() - tod() + 24000L + h);
        ow.calculateAmbientDarkness();
    }

    private static ActionResult bottle() {
        return UseItemCallback.EVENT.invoker().interact(p, ow, Hand.MAIN_HAND).getResult();
    }

    private static void set(Block nail) {
        for (BlockPos q : BlockPos.iterate(AT.add(-4, 0, -4), AT.add(4, 6, 4))) {
            ow.setBlockState(q, Blocks.AIR.getDefaultState(), 2);
        }
        for (BlockPos q : BlockPos.iterate(AT.add(-4, -1, -4), AT.add(4, -1, 4))) {
            ow.setBlockState(q, Blocks.GRASS_BLOCK.getDefaultState(), 2);
        }
        ow.setBlockState(AT, nail.getDefaultState());
    }

    private static void strike() {
        BorrowedNight.strike(ow, AT, ow.getBlockState(AT), p);
    }

    private static List<SleeplessEntity> pullers() {
        return ow.getEntitiesByClass(SleeplessEntity.class, new Box(AT).expand(64.0), e -> e.isAlive() && e.pulls());
    }

    private static void away() {
        ow.getEntitiesByClass(SleeplessEntity.class, new Box(AT).expand(96.0), e -> true).forEach(net.minecraft.entity.Entity::discard);
    }

    private static int in() {
        return ow.getBlockState(AT).getBlock() instanceof MoonNailBlock ? ow.getBlockState(AT).get(MoonNailBlock.DRIVEN) : -1;
    }

    /** Lays a recipe out and makes the thing: what comes of it, and what is left in the grid. */
    private static boolean makes(Item nail, Item trophy, String... rows) {
        CraftingInventory grid = new CraftingInventory(new PlayerScreenHandler(p.getInventory(), true, p), 3, 3);
        for (int y = 0; y < rows.length; y++) {
            for (int x = 0; x < rows[y].length(); x++) {
                Item i = switch (rows[y].charAt(x)) {
                    case 'T' -> trophy;
                    case 'V' -> ModItems.NIGHT_VIAL;
                    case 'I' -> Items.IRON_INGOT;
                    case 'B' -> Items.IRON_BLOCK;
                    case 'D' -> Items.DIAMOND;
                    case 'O' -> nail == ModItems.BAD_NAIL ? ModItems.MATURE_ONIRITE : ModItems.REINFORCED_ONIRITE;
                    default -> Items.AIR;
                };
                grid.setStack(y * 3 + x, new ItemStack(i));
            }
        }
        CraftingRecipe r = server.getRecipeManager().getFirstMatch(RecipeType.CRAFTING, grid, ow).orElse(null);
        if (!(r instanceof KeepsTrophyRecipe) || !r.craft(grid, server.getRegistryManager()).isOf(nail)) {
            Dreamrift.LOG.info("SELFTEST note: the night: " + nail + " after " + trophy + ": " + (r == null ? "no recipe" : r.getId()));
            return false;
        }
        int kept = 0, other = 0;
        for (ItemStack s : r.getRemainder(grid)) {
            if (s.isOf(trophy) && s.getCount() == 1) {
                kept++;
            } else if (!s.isEmpty()) {
                other++;
            }
        }
        return kept == 1 && other == 0;
    }

    static void script(MinecraftServer s) {
        server = s;
        after(2, () -> {
            p = DevSelfTest.p;
            if (SleepManager.isAsleep(p)) {
                SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            p.clearStatusEffects();
            p.setHealth(20.0F);
            ow.setWeather(100000, 0, false, false);
            hour(14000L);
            p.teleport(ow, AT.getX() + 6.5, Y, AT.getZ() + 0.5, 90.0F, 0.0F);
            set(Blocks.AIR);
            numbers = new int[]{BorrowedNight.BAD_HOLDS, BorrowedNight.MIDNIGHT_HOLDS, BorrowedNight.BAD_NOTCH, BorrowedNight.MIDNIGHT_NOTCH, BorrowedNight.FROM_AFAR, BorrowedNight.FIRST_COME, BorrowedNight.SLEEPLESS_NOTCH, BorrowedNight.EATER_NOTCH};
            // ---- what they are made after
            check("a bad dream's nail is made after the trophy of a nightmare, and the trophy stays", makes(ModItems.BAD_NAIL, ModItems.NIGHTMARE_TROPHY, " T ", "VIO"));
            check("a midnight nail after the head of the Night Terror, and the head stays", makes(ModItems.MIDNIGHT_NAIL, ModItems.TERROR_TROPHY, "VTV", " B ", " O "));
            check("an Eater's nail after the head of the Eater of Dreams, or after the watch of the master of the hotel", makes(ModItems.EATER_NAIL, ModItems.EATER_TROPHY, "VTV", "OBO", " V ")
                && makes(ModItems.EATER_NAIL, com.windykindy49.dreamrift.hotel.HotelItems.WATCH, "VTV", "OBO", " V "));
            Item folded = net.minecraft.registry.Registries.ITEM.get(Dreamrift.id("deep_folded"));
            check("a sleepless nail after Insomnia, folded up", makes(ModItems.SLEEPLESS_NAIL, folded, "VTV", "ODO", "V V"));
            check("a lesser trophy does not make a greater nail", !makes(ModItems.EATER_NAIL, ModItems.NIGHTMARE_TROPHY, "VTV", "OBO", " V "));
            // ---- the bottle
            pockets.clear();
            for (int i = 0; i < p.getInventory().size(); i++) {
                pockets.add(p.getInventory().getStack(i).copy());
            }
            p.getInventory().clear();
            p.getInventory().selectedSlot = 0;
            p.getInventory().setStack(0, new ItemStack(Items.GLASS_BOTTLE, 8));
            p.setPitch(0.0F);
            check("a bottle held level takes nothing off the sky", bottle() == ActionResult.PASS);
            p.setPitch(-80.0F);
            was = ow.getTimeOfDay();
            check("held up under a clear night it fills", bottle() == ActionResult.SUCCESS && p.getInventory().count(ModItems.NIGHT_VIAL) == 1 && p.getInventory().count(Items.GLASS_BOTTLE) == 7 && Sonnik.knows(d(), "night_vial"));
        });
        after(60, () -> {
            long gone = ow.getTimeOfDay() - was;
            Dreamrift.LOG.info("SELFTEST note: the night: a bottle has moved the moon on by " + gone + " in 60 ticks");
            check("and the moon has gone on by as much as is in it", gone >= BorrowedNight.SCOOP + 55 && gone <= BorrowedNight.SCOOP + 70);
            boolean more = bottle() == ActionResult.SUCCESS && bottle() == ActionResult.SUCCESS;
            ActionResult fourth = bottle();
            check("one night gives three, and no more", more && fourth == ActionResult.FAIL && p.getInventory().count(ModItems.NIGHT_VIAL) == 3 && p.getInventory().count(Items.GLASS_BOTTLE) == 5);
        });
        after(80, () -> {
            hour(6000L);
            check("by day there is nothing to take", bottle() == ActionResult.PASS);
            hour(15000L);
            ow.setBlockState(p.getBlockPos().up(5), Blocks.STONE.getDefaultState());
        });
        after(3, () -> {
            check("nor under a roof", bottle() == ActionResult.PASS);
            ow.setBlockState(p.getBlockPos().up(5), Blocks.AIR.getDefaultState());
            // ---- a nail that does not hold
            set(ModBlocks.BAD_NAIL);
            ow.setBlockState(AT.up(5), Blocks.STONE.getDefaultState());
        });
        after(10, () -> {
            strike();
            check("a nail under a roof does not go in: no moon is to be seen there", in() == 0 && !BorrowedNight.nailed(server));
            ow.setBlockState(AT.up(5), Blocks.AIR.getDefaultState());
            hour(5000L);
        });
        after(10, () -> {
            strike();
            check("nor by day", in() == 0);
            hour(16000L);
        });
        // ---- three blows
        after(10, DevSelfTest5y::strike);
        after(2, () -> {
            strike();
            check("two blows in a moment are one", in() == 1);
        });
        after(10, DevSelfTest5y::strike);
        after(10, () -> {
            check("twice struck it holds nothing yet", in() == 2 && !BorrowedNight.nailed(server));
            strike();
            was = ow.getTimeOfDay();
            check("at the third blow the moon hangs by it", in() == 3 && ow.getBlockState(AT).get(MoonNailBlock.HOLDS) && AT.equals(BorrowedNight.where(server)));
        });
        after(60, () -> {
            check("and the night stands", Math.abs(ow.getTimeOfDay() - was) <= 1 && night().held() >= 58);
            NbtCompound n = night().writeNbt(new NbtCompound());
            check("it is written down with the world: where, since when, and how long", n.contains("nail") && n.getLong("stopped") == night().writeNbt(new NbtCompound()).getLong("stopped") && n.getInt("held") == night().held());
            check("no bottle can be filled from a night that is held", !night().scoop(ow));
            ow.setTimeOfDay((was / 24000L + 1L) * 24000L);
        });
        after(3, () -> {
            check("a bed that would bring the morning does not", Math.abs(ow.getTimeOfDay() - was) <= 1);
            BorrowedNight.hurry = true;
        });
        // ---- who comes
        after(10, () -> {
            List<SleeplessEntity> all = pullers();
            Dreamrift.LOG.info("SELFTEST note: the night: " + all.size() + " have come for the nail");
            check("the Sleepless come for it, two of them at first", all.size() == 2);
            check("and they have no eyes for whoever stands about", all.stream().allMatch(e -> e.getTarget() == null));
            p.teleport(ow, AT.getX() + 3.5, Y, AT.getZ() + 0.5, 90.0F, 0.0F);
            for (SleeplessEntity e : all) {
                e.refreshPositionAndAngles(AT.getX() + 0.5 + (e == all.get(0) ? 1.4 : -1.4), Y, AT.getZ() + 0.5, 0.0F, 0.0F);
            }
        });
        after(24, () -> {
            check("whoever gets there takes hold of it", pullers().stream().anyMatch(e -> e.hands() == 2));
            one = night().notches();
        });
        after(20, () -> {
            two = night().notches();
            Dreamrift.LOG.info("SELFTEST note: the night: two pairs of hands, notches " + one + " -> " + two);
            check("and it comes out by a notch", two < 3 && two >= 1 && in() == two);
            away();
            strike();
            check("a blow drives it in again", in() == two + 1 && night().notches() == two + 1);
        });
        after(10, () -> {
            while (in() < 3 && in() > 0) {
                ow.setBlockState(AT, ow.getBlockState(AT).with(MoonNailBlock.DRIVEN, 3));
            }
            // ---- one who cannot come near
            for (BlockPos q : BlockPos.iterate(AT.add(-1, 0, -1), AT.add(1, 2, 1))) {
                if (!q.equals(AT) && q.getX() != AT.getX() || q.getZ() != AT.getZ()) {
                    ow.setBlockState(q, Blocks.STONE_BRICKS.getDefaultState());
                }
            }
            BorrowedNight.hurry = true;
        });
        after(260, () -> {
            List<SleeplessEntity> all = pullers();
            Dreamrift.LOG.info("SELFTEST note: the night: behind walls: " + all.stream().map(e -> e.hands() + " at " + Math.round(Math.sqrt(e.squaredDistanceTo(AT.toCenterPos())))).toList() + ", nail " + in() + ", held " + BorrowedNight.nailed(server));
            check("behind a wall they pull at the thread from where they stand", all.stream().anyMatch(e -> e.hands() == 1) || !BorrowedNight.nailed(server));
            away();
            for (BlockPos q : BlockPos.iterate(AT.add(-1, 0, -1), AT.add(1, 2, 1))) {
                if (!q.equals(AT)) {
                    ow.setBlockState(q, Blocks.AIR.getDefaultState());
                }
            }
        });
        after(5, () -> {
            before = night().held();
            if (BorrowedNight.nailed(server)) {
                ow.breakBlock(AT, true, p);
            }
            check("broken, it is gone, and nothing is left of it", !BorrowedNight.nailed(server) && ow.getBlockState(AT).isAir() && ow.getEntitiesByClass(net.minecraft.entity.ItemEntity.class, new Box(AT).expand(4.0), e -> e.getStack().isOf(ModItems.BAD_NAIL)).isEmpty());
            debt = BorrowedNight.owed(server);
            Dreamrift.LOG.info("SELFTEST note: the night: held " + before + ", owed " + debt);
            check("what it has held is owed", debt > 200 && Math.abs(debt - before) <= 2);
        });
        // ---- the dawn at once, and the debt
        after(260, () -> {
            Dreamrift.LOG.info("SELFTEST note: the night: the hour after it was torn out " + tod());
            check("all that was held back goes by at once: it is day", tod() >= TimeRules.DAYBREAK - 24000L && (tod() >= TimeRules.DAYBREAK || tod() < 2000L));
            hour(14000L);
            was = ow.getTimeOfDay();
            debt = BorrowedNight.owed(server);
        });
        after(100, () -> {
            long gone = ow.getTimeOfDay() - was;
            Dreamrift.LOG.info("SELFTEST note: the night: with a debt the night has gone on by " + gone + " in 100 ticks, and " + (debt - BorrowedNight.owed(server)) + " are paid");
            check("the next night runs twice as fast, and pays", gone >= 190 && gone <= 206 && debt - BorrowedNight.owed(server) >= 95);
            check("what is left of a night is reckoned with that", BorrowedNight.lasts(server, 14000L, 14100L) == 50L && BorrowedNight.lasts(server, 14000L, 14000L + 2L * BorrowedNight.owed(server) + 1000L) == BorrowedNight.owed(server) + 1000L);
            set(ModBlocks.MIDNIGHT_NAIL);
            strike();
            check("and till it is paid no nail goes in", in() == 0);
            hour(14000L);
        });
        // (the debt is paid off by itself: it is a few seconds of a night here)
        DevSelfTest.until("the debt is paid", 1200, () -> {
            if (tod() > 21000L) {
                hour(14000L);
            }
            return BorrowedNight.owed(server) == 0;
        });
        // ---- who watches
        after(5, () -> {
            hour(16000L);
            BorrowedNight.MIDNIGHT_NOTCH = 20;
            BorrowedNight.FROM_AFAR = 1;
            BorrowedNight.FIRST_COME = 100000;
            strike();
        });
        after(10, DevSelfTest5y::strike);
        after(10, () -> {
            strike();
            check("a midnight nail holds the moon", BorrowedNight.nailed(server) && in() == 3);
        });
        after(120, () -> {
            check("as long as somebody is about it does not stir", night().notches() == 3);
            p.teleport(ow, AT.getX() + 80.5, Y, AT.getZ() + 0.5, 90.0F, 0.0F);
            ow.setChunkForced(AT.getX() >> 4, AT.getZ() >> 4, true);
        });
        after(240, () -> {
            Dreamrift.LOG.info("SELFTEST note: the night: with nobody about: nailed " + BorrowedNight.nailed(server) + ", notches " + night().notches());
            check("when everybody has gone it works itself loose", !BorrowedNight.nailed(server) || night().notches() < 3);
            if (BorrowedNight.nailed(server)) {
                BorrowedNight.broken(ow, AT);
            }
        });
        DevSelfTest.until("the second debt is paid", 1600, () -> {
            if (tod() > 21000L || tod() < 13000L) {
                hour(14000L);
            }
            return BorrowedNight.owed(server) == 0;
        });
        // ---- one who sleeps by it, with the thread about their wrist
        after(5, () -> {
            hour(16000L);
            p.teleport(ow, AT.getX() + 3.5, Y, AT.getZ() + 0.5, 90.0F, 0.0F);
            p.removeStatusEffect(ModEffects.WEARINESS);
            set(ModBlocks.MIDNIGHT_NAIL);
            strike();
        });
        after(10, DevSelfTest5y::strike);
        after(10, () -> {
            strike();
            check("again it holds", BorrowedNight.nailed(server));
            check("one lies down by it", SleepManager.fallAsleep(p, false));
        });
        after(280, () -> {
            check("one who sleeps within six blocks of it watches as well as one who is awake", SleepManager.isDreaming(p) && BorrowedNight.nailed(server) && night().notches() == 3);
            was = ow.getTimeOfDay();
            BorrowedNight.hurry = true;
        });
        after(10, () -> {
            check("and fewer come while nobody is up", pullers().size() == 1);
            away();
            SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
        });
        after(5, () -> {
            check("whoever wakes first does not bring the morning while the moon is held", !SleepManager.isAsleep(p) && Math.abs(ow.getTimeOfDay() - was) <= 1);
            // ---- till the thread wears through
            BorrowedNight.MIDNIGHT_HOLDS = night().held() + 40;
        });
        after(60, () -> {
            Dreamrift.LOG.info("SELFTEST note: the night: worn through at the hour " + tod() + ", owed " + BorrowedNight.owed(server));
            check("in the end the thread wears through by itself, and the night goes on from where it stood", !BorrowedNight.nailed(server) && ow.getBlockState(AT).isAir() && ow.getTimeOfDay() - was >= 10 && ow.getTimeOfDay() - was < 60);
        });
        // ---- one that needs nobody
        DevSelfTest.until("the third debt is paid", 1600, () -> {
            if (tod() > 21000L || tod() < 13000L) {
                hour(14000L);
            }
            return BorrowedNight.owed(server) == 0;
        });
        after(5, () -> {
            hour(16000L);
            BorrowedNight.SLEEPLESS_NOTCH = 20;
            set(ModBlocks.SLEEPLESS_NAIL);
            strike();
        });
        after(10, DevSelfTest5y::strike);
        after(10, () -> {
            strike();
            p.teleport(ow, AT.getX() + 80.5, Y, AT.getZ() + 0.5, 90.0F, 0.0F);
        });
        after(280, () -> {
            check("a sleepless nail watches by itself", BorrowedNight.nailed(server) && night().notches() == 3);
            // somebody who has the right to sets the clock
            hour(1000L);
        });
        after(5, () -> {
            check("whoever may set the clock may set it over any nail", !BorrowedNight.nailed(server) && tod() >= 1000L && tod() < 1020L);
            ow.setBlockState(AT, Blocks.AIR.getDefaultState());
            BorrowedNight.BAD_HOLDS = numbers[0];
            BorrowedNight.MIDNIGHT_HOLDS = numbers[1];
            BorrowedNight.BAD_NOTCH = numbers[2];
            BorrowedNight.MIDNIGHT_NOTCH = numbers[3];
            BorrowedNight.FROM_AFAR = numbers[4];
            BorrowedNight.FIRST_COME = numbers[5];
            BorrowedNight.SLEEPLESS_NOTCH = numbers[6];
            BorrowedNight.EATER_NOTCH = numbers[7];
        });
        if (Boolean.getBoolean("dreamrift.nail.siege")) {
            siege();
        }
        DevSelfTest.until("the last debt is paid", 2400, () -> {
            if (tod() > 21000L || tod() < 13000L) {
                hour(14000L);
            }
            return BorrowedNight.owed(server) == 0;
        });
        after(2, () -> {
            for (int i = 0; i < pockets.size(); i++) {
                p.getInventory().setStack(i, pockets.get(i));
            }
            p.teleport(ow, 0.5, Y, 0.5, 0.0F, 0.0F);
            ow.setChunkForced(AT.getX() >> 4, AT.getZ() >> 4, false);
            DevSelfTest.day();
        });
    }

    private static int golems, run;
    private static final int[] GUARDS = {0, 2, 4, 6};

    /** Not a check but a measure: how long an Eater's nail stands with so many golems about it while its owner sleeps. */
    private static void siege() {
        for (int g : GUARDS) {
            DevSelfTest.until("the debt before a siege is paid", 24000, () -> {
                if (tod() > 21000L || tod() < 13000L) {
                    hour(14000L);
                }
                return BorrowedNight.owed(server) == 0;
            });
            after(2, () -> {
                hour(16000L);
                away();
                ow.getEntitiesByClass(IronGolemEntity.class, new Box(AT).expand(96.0), e -> true).forEach(net.minecraft.entity.Entity::discard);
                p.teleport(ow, AT.getX() + 3.5, Y, AT.getZ() + 0.5, 90.0F, 0.0F);
                p.removeStatusEffect(ModEffects.WEARINESS);
                set(ModBlocks.EATER_NAIL);
                strike();
            });
            after(10, DevSelfTest5y::strike);
            after(10, () -> {
                strike();
                for (int i = 0; i < g; i++) {
                    IronGolemEntity e = net.minecraft.entity.EntityType.IRON_GOLEM.create(ow);
                    double a = i * Math.PI * 2.0 / Math.max(1, g);
                    e.setPlayerCreated(true);
                    e.refreshPositionAndAngles(AT.getX() + 0.5 + Math.cos(a) * 4.0, Y, AT.getZ() + 0.5 + Math.sin(a) * 4.0, 0.0F, 0.0F);
                    ow.spawnEntity(e);
                }
                SleepManager.fallAsleep(p, false);
            });
            DevSelfTest.until("the siege with " + g + " golems is over", 13000, () -> !BorrowedNight.nailed(server));
            after(1, () -> {
                Dreamrift.LOG.info("SELFTEST note: siege: asleep, golems " + g + ": the nail stood " + BorrowedNight.owed(server) / 20 + " s, waves " + night().waves() + ", golems left "
                    + ow.getEntitiesByClass(IronGolemEntity.class, new Box(AT).expand(96.0), e -> e.isAlive()).size() + ", the sleeper " + (SleepManager.isAsleep(p) ? "sleeps" : "is awake"));
                if (SleepManager.isAsleep(p)) {
                    SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
                }
            });
        }
    }
}
