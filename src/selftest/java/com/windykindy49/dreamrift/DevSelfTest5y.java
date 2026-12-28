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

/** Night that is taken from one place and put in another: a bottle held up to the sky; the nails and what each is made after; who comes for them, who watches by them, and what is owed. */
public final class DevSelfTest5y {
    private static ServerPlayerEntity p;
    private static MinecraftServer server;
    private static final BlockPos AT = new BlockPos(24, Y, 24), HIGH = AT.up(40);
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
                    case 'R' -> Items.RED_DYE;
                    case 'G' -> Items.GOLD_BLOCK;
                    case 'C' -> Items.COPPER_BLOCK;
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
            numbers = new int[]{BorrowedNight.BAD_HOLDS, BorrowedNight.MIDNIGHT_HOLDS, BorrowedNight.BAD_NOTCH, BorrowedNight.MIDNIGHT_NOTCH, BorrowedNight.FROM_AFAR, BorrowedNight.FIRST_COME, BorrowedNight.SLEEPLESS_NOTCH, BorrowedNight.EATER_NOTCH,
                BorrowedNight.PIN_NOTCH, BorrowedNight.DOUBLE_NOTCH, BorrowedNight.THIRTEENTH_NOTCH, BorrowedNight.COCKEREL_NOTCH};
            // ---- what they are made after
            check("a bad dream's nail is made after the trophy of a nightmare, and the trophy stays", makes(ModItems.BAD_NAIL, ModItems.NIGHTMARE_TROPHY, " T ", "VIO"));
            check("a midnight nail after the head of the Night Terror, and the head stays", makes(ModItems.MIDNIGHT_NAIL, ModItems.TERROR_TROPHY, "VTV", " B ", " O "));
            check("an Eater's nail after the head of the Eater of Dreams", makes(ModItems.EATER_NAIL, ModItems.EATER_TROPHY, "VTV", "OBO", " V "));
            check("the three from the chapters after the horns, the cup and the pendulum, and those stay as well", makes(ModItems.PIN_NAIL, ModItems.BOGEY_TROPHY, "VTV", "RBR", " O ")
                && makes(ModItems.DOUBLE_NAIL, ModItems.DOUBLE_TROPHY, "VTV", "BOB", " V ") && makes(ModItems.THIRTEENTH_NAIL, ModItems.MANAGER_TROPHY, "VTV", "OGO", " V "));
            Item folded = net.minecraft.registry.Registries.ITEM.get(Dreamrift.id("deep_folded"));
            check("a sleepless nail after Insomnia, folded up", makes(ModItems.SLEEPLESS_NAIL, folded, "VTV", "ODO", "V V"));
            check("the nail of the third cocks after the weathervane of the First Cockerel, and that stays too", makes(ModItems.COCKEREL_NAIL, net.minecraft.registry.Registries.ITEM.get(Dreamrift.id("cockerel_trophy")), "VTV", "OCO", " V "));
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
        after(420, () -> {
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
            // ---- one that came out while nobody was near, and stands there yet as if it held the moon
            ow.setBlockState(AT, ModBlocks.BAD_NAIL.getDefaultState().with(MoonNailBlock.DRIVEN, BorrowedNight.NOTCHES).with(MoonNailBlock.HOLDS, true));
            strike();
            check("a nail that came out while nobody was near is gone at the first blow", ow.getBlockState(AT).isAir() && !BorrowedNight.nailed(server));
            forgive();
            hour(16000L);
            set(ModBlocks.SLEEPLESS_NAIL);
        });
        after(10, DevSelfTest5y::strike);
        after(10, DevSelfTest5y::strike);
        after(10, () -> {
            strike();
            was = BorrowedNight.nailed(server) ? ow.getTimeOfDay() : -1L;
            ow.setTimeOfDay(0L);
        });
        after(5, () -> {
            check("and a clock that is set to nought is not taken for a bed", was > 0L && !BorrowedNight.nailed(server) && ow.getTimeOfDay() < 20L);
            ow.setTimeOfDay(Math.max(was, 16000L));
            ow.setBlockState(AT, Blocks.AIR.getDefaultState());
            forgive();
            hour(16000L);
        });
        // (it is dark a tick after the clock says so)
        after(3, () -> {
            // ---- a tower with nothing about it but air: nobody can come up, and somebody pulls all the same
            hour(16000L);
            for (int y = 0; y < 40; y++) {
                ow.setBlockState(AT.up(y), Blocks.STONE_BRICKS.getDefaultState(), 2);
            }
            for (BlockPos q : BlockPos.iterate(HIGH.add(-1, -1, -1), HIGH.add(1, -1, 1))) {
                ow.setBlockState(q, Blocks.STONE_BRICKS.getDefaultState(), 2);
            }
            ow.setBlockState(HIGH, ModBlocks.MIDNIGHT_NAIL.getDefaultState());
            p.teleport(ow, HIGH.getX() + 1.5, HIGH.getY(), HIGH.getZ() + 0.5, 90.0F, 0.0F);
            BorrowedNight.strike(ow, HIGH, ow.getBlockState(HIGH), p);
        });
        after(10, () -> BorrowedNight.strike(ow, HIGH, ow.getBlockState(HIGH), p));
        after(10, () -> {
            BorrowedNight.strike(ow, HIGH, ow.getBlockState(HIGH), p);
            BorrowedNight.MIDNIGHT_NOTCH = 40;
            check("a nail goes in on a tower as well", BorrowedNight.nailed(server) && night().beyond() == 0);
            BorrowedNight.hurry = true;
        });
        after(20, () -> {
            check("where there is no ground for them nobody comes up, and they take the thread by its other end", pullers().isEmpty() && night().beyond() == 2 && night().writeNbt(new NbtCompound()).getInt("beyond") == 2);
        });
        after(45, () -> {
            two = night().notches();
            Dreamrift.LOG.info("SELFTEST note: the night: on the tower, pulled from the moon by " + night().beyond() + ": notches " + two);
            check("two of them up there draw it as fast as one down here", two < 3 && two >= 1);
            BorrowedNight.strike(ow, HIGH, ow.getBlockState(HIGH), p);
            check("a blow drives it in again, and does not drive them off", night().notches() == two + 1 && night().beyond() == 2);
            BorrowedNight.hurry = true;
        });
        after(10, () -> {
            check("and there are more of them every time", night().beyond() == 5);
            BorrowedNight.broken(ow, HIGH);
            check("they are gone with the nail", !BorrowedNight.nailed(server));
            for (int y = 0; y < 41; y++) {
                ow.setBlockState(AT.up(y), Blocks.AIR.getDefaultState(), 2);
            }
            for (BlockPos q : BlockPos.iterate(HIGH.add(-1, -1, -1), HIGH.add(1, 0, 1))) {
                ow.setBlockState(q, Blocks.AIR.getDefaultState(), 2);
            }
            p.teleport(ow, AT.getX() + 3.5, Y, AT.getZ() + 0.5, 90.0F, 0.0F);
            p.fallDistance = 0.0F;
            forgive();
            BorrowedNight.BAD_HOLDS = numbers[0];
            BorrowedNight.MIDNIGHT_HOLDS = numbers[1];
            BorrowedNight.BAD_NOTCH = numbers[2];
            BorrowedNight.MIDNIGHT_NOTCH = numbers[3];
            BorrowedNight.FROM_AFAR = numbers[4];
            BorrowedNight.FIRST_COME = numbers[5];
            BorrowedNight.SLEEPLESS_NOTCH = numbers[6];
            BorrowedNight.EATER_NOTCH = numbers[7];
        });
        ways();
        if (System.getProperty("dreamrift.nail.siege") != null) {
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

    private static BlockPos other;
    private static net.minecraft.util.math.Vec3d stood;

    /** A nail of this grade is driven in by three blows, with nothing owed and nobody about; what comes after is told in {@code then}. */
    private static void nails(Block nail, int notch, Runnable then) {
        after(5, () -> {
            forgive();
            away();
            hour(16000L);
            BorrowedNight.FIRST_COME = 100000;
            BorrowedNight.PIN_NOTCH = BorrowedNight.DOUBLE_NOTCH = BorrowedNight.THIRTEENTH_NOTCH = BorrowedNight.COCKEREL_NOTCH = notch;
            p.teleport(ow, AT.getX() + 3.5, Y, AT.getZ() + 0.5, 90.0F, 0.0F);
            set(nail);
            strike();
        });
        after(10, DevSelfTest5y::strike);
        after(10, () -> {
            strike();
            then.run();
        });
    }

    private static SleeplessEntity comes(double x, double z, BlockPos to) {
        SleeplessEntity e = com.windykindy49.dreamrift.registry.ModEntities.SLEEPLESS.create(ow);
        e.refreshPositionAndAngles(AT.getX() + 0.5 + x, Y, AT.getZ() + 0.5 + z, 0.0F, 0.0F);
        e.pullAt(to);
        ow.spawnEntity(e);
        return e;
    }

    /** What the three from the chapters beside the way can do and the others can't. */
    private static void ways() {
        // ---- the drawing pin: about it they are toys
        nails(ModBlocks.PIN_NAIL, 60, () -> check("a giant drawing pin holds the moon", BorrowedNight.nailed(server)));
        after(2, () -> {
            comes(1.4, 0.0, AT);
            comes(0.0, 24.0, AT).setAiDisabled(true);
        });
        after(20, () -> {
            List<SleeplessEntity> all = pullers();
            SleeplessEntity near = all.stream().min(java.util.Comparator.comparingDouble(e -> e.squaredDistanceTo(AT.toCenterPos()))).orElseThrow(), far = all.stream().max(java.util.Comparator.comparingDouble(e -> e.squaredDistanceTo(AT.toCenterPos()))).orElseThrow();
            Dreamrift.LOG.info("SELFTEST note: the night: about the pin " + all.stream().map(e -> (e.small() ? "a toy " : "large ") + e.getHeight() + " at " + Math.round(Math.sqrt(e.squaredDistanceTo(AT.toCenterPos())))).toList());
            check("whoever is near it is no larger than a toy, and whoever is far off is", all.size() == 2 && near.small() && !far.small() && near.getHeight() < far.getHeight() * 0.6F);
            two = night().notches();
        });
        after(50, () -> {
            check("and it takes a toy twice as long", night().notches() == 3);
        });
        after(75, () -> {
            check("but in the end it comes out by a notch all the same", night().notches() == 2);
            SleeplessEntity near = pullers().stream().filter(SleeplessEntity::small).findFirst().orElseThrow();
            float hp = near.getHealth();
            near.damage(ow.getDamageSources().playerAttack(p), 2.0F);
            check("a toy is hurt three times as much", !near.isAlive() || near.getHealth() <= hp - 5.5F);
            BorrowedNight.broken(ow, AT);
        });
        // ---- the one with two heads
        nails(ModBlocks.DOUBLE_NAIL, 40, () -> check("a nail with two heads holds the moon", BorrowedNight.nailed(server)));
        after(20, () -> {
            other = BorrowedNight.falseOne(server);
            check("and there is another just like it not far off", other != null && ow.getBlockState(other).isOf(ModBlocks.DOUBLE_NAIL) && ow.getBlockState(other).get(MoonNailBlock.HOLDS) && !other.isWithinDistance(AT, 6.0) && other.isWithinDistance(AT, 24.0));
            BorrowedNight.hurry = true;
        });
        after(10, () -> {
            List<SleeplessEntity> all = pullers();
            check("every other one of them goes for the wrong one", all.size() == 2 && other != null && all.stream().filter(e -> e.pullsAt(other)).count() == 1);
            for (SleeplessEntity e : all) {
                BlockPos to = e.pullsAt(other) ? other : AT.add(30, 0, 0);
                e.refreshPositionAndAngles(to.getX() + 1.9, to.getY(), to.getZ() + 0.5, 0.0F, 0.0F);
                if (!e.pullsAt(other)) {
                    e.discard();
                }
            }
        });
        after(100, () -> {
            int is = other != null && ow.getBlockState(other).getBlock() instanceof MoonNailBlock ? ow.getBlockState(other).get(MoonNailBlock.DRIVEN) : 0;
            Dreamrift.LOG.info("SELFTEST note: the night: the false one is in by " + is + ", the right one by " + night().notches());
            check("the wrong one comes out, and the right one does not stir", is < 3 && night().notches() == 3 && BorrowedNight.nailed(server));
            if (BorrowedNight.falseOne(server) != null) {
                BlockPos q = BorrowedNight.falseOne(server);
                BorrowedNight.strike(ow, q, ow.getBlockState(q), p);
            }
            check("struck, it is in pieces, and whoever pulled at it sees the right one", BorrowedNight.falseOne(server) == null && ow.getBlockState(other).isAir() && BorrowedNight.nailed(server) && pullers().stream().allMatch(e -> e.pullsAt(AT)));
            away();
        });
        after(BorrowedNight.DECOY_AGAIN + 20, () -> {
            check("after a while there is one again", BorrowedNight.falseOne(server) != null);
            other = BorrowedNight.falseOne(server);
            BorrowedNight.broken(ow, AT);
            check("and it goes when the right one goes", BorrowedNight.falseOne(server) == null && (other == null || ow.getBlockState(other).isAir()));
        });
        // ---- the thirteenth
        nails(ModBlocks.THIRTEENTH_NAIL, 20, () -> {
            check("the thirteenth holds the moon", BorrowedNight.nailed(server));
            SleeplessEntity e = comes(1.4, 0.0, AT);
            stood = e.getPos();
        });
        DevSelfTest.until("the thirteenth has been torn out once", 400, () -> night().writeNbt(new NbtCompound()).getBoolean("rewound") || !BorrowedNight.nailed(server));
        after(1, () -> {
            List<SleeplessEntity> all = pullers();
            Dreamrift.LOG.info("SELFTEST note: the night: the thirteenth goes back; one stands " + all.stream().map(e -> Math.round(Math.sqrt(e.squaredDistanceTo(AT.toCenterPos())))).toList() + " off");
            check("torn out, it is in the ground again, and whoever tore it out is where it was before", BorrowedNight.nailed(server) && in() == 3 && night().notches() == 3 && all.stream().allMatch(e -> e.squaredDistanceTo(AT.toCenterPos()) > 25.0));
            for (SleeplessEntity e : all) {
                e.refreshPositionAndAngles(stood.x, stood.y, stood.z, 0.0F, 0.0F);
            }
        });
        DevSelfTest.until("the thirteenth has been torn out twice", 600, () -> !BorrowedNight.nailed(server));
        after(2, () -> {
            check("but once a night only", ow.getBlockState(AT).isAir());
        });
        // ---- the nail of the third cocks: twice it crows and stays, and whoever drew at it is gone; at the third time it is morning
        nails(ModBlocks.COCKEREL_NAIL, 20, () -> {
            check("the nail of the third cocks holds the moon", BorrowedNight.nailed(server));
            comes(1.4, 0.0, AT);
            comes(0.0, 18.0, AT).setAiDisabled(true);
        });
        for (int k = 1; k <= 2; k++) {
            int time = k;
            DevSelfTest.until("it has crowed " + (time == 1 ? "once" : "twice"), 400, () -> night().writeNbt(new NbtCompound()).getInt("crowed") >= time || !BorrowedNight.nailed(server));
            after(1, () -> {
                check((time == 1 ? "nearly drawn, it crows" : "nearly drawn again, it crows again") + ", stays in the ground by its last notch, and nobody pulls at it any more",
                    BorrowedNight.nailed(server) && in() == 1 && night().notches() == 1 && pullers().isEmpty());
                comes(1.4, 0.0, AT);
            });
        }
        DevSelfTest.until("the third cocks have crowed", 400, () -> !BorrowedNight.nailed(server));
        after(2, () -> {
            check("at the third cocks it comes out, they are gone, and it goes towards morning", ow.getBlockState(AT).isAir() && pullers().isEmpty() && night().writeNbt(new NbtCompound()).getInt("slide") > 0);
            away();
            forgive();
            BorrowedNight.PIN_NOTCH = numbers[8];
            BorrowedNight.DOUBLE_NOTCH = numbers[9];
            BorrowedNight.THIRTEENTH_NOTCH = numbers[10];
            BorrowedNight.COCKEREL_NOTCH = numbers[11];
            BorrowedNight.FIRST_COME = numbers[5];
        });
        walls();
        keepsakes();
    }

    private static final java.util.Map<BlockPos, net.minecraft.block.BlockState> WERE = new java.util.LinkedHashMap<>();
    private static SleeplessEntity comer;
    private static long began;
    private static boolean seen;

    private static void lay(BlockPos at, Block b) {
        WERE.putIfAbsent(at.toImmutable(), ow.getBlockState(at));
        ow.setBlockState(at, b.getDefaultState(), 2);
    }

    private static ActionResult hand(ItemStack with, BlockPos on) {
        p.setStackInHand(Hand.MAIN_HAND, with);
        return p.interactionManager.interactBlock(p, ow, with, Hand.MAIN_HAND, new net.minecraft.util.hit.BlockHitResult(on.toCenterPos().add(0.0, 0.5, 0.0), net.minecraft.util.math.Direction.UP, on, false));
    }

    /** Nothing that can be built is of any use against those who come for a nail, and nothing can be built or broken while the moon is held. */
    private static void walls() {
        nails(ModBlocks.MIDNIGHT_NAIL, 60, () -> check("a midnight nail holds the moon behind a wall as well", BorrowedNight.nailed(server)));
        after(2, () -> {
            for (BlockPos q : BlockPos.iterate(AT.add(-10, 0, -10), AT.add(10, 0, 10))) {
                int far = Math.max(Math.abs(q.getX() - AT.getX()), Math.abs(q.getZ() - AT.getZ()));
                if (far >= 3 && far <= 5) {
                    for (int y = 0; y < 6; y++) {
                        lay(q.up(y), Blocks.OBSIDIAN);
                    }
                } else if (far == 7 || far == 8) {
                    lay(q.down(2), Blocks.STONE);
                    lay(q.down(), Blocks.LAVA);
                } else if (far == 9) {
                    lay(q.down(2), Blocks.STONE);
                    lay(q.down(), Blocks.WATER);
                } else if (far == 10) {
                    lay(q, Blocks.COBWEB);
                    lay(q.up(), Blocks.COBWEB);
                }
            }
            comer = comes(0.0, 14.0, AT);
            began = ow.getTime();
            seen = false;
        });
        DevSelfTest.until("whoever comes is at the nail", 400, () -> {
            seen |= comer.isAlive() && !ow.isSpaceEmpty(comer, comer.getBoundingBox().contract(0.05));
            return !comer.isAlive() || comer.hands() == 2;
        });
        after(1, () -> {
            Dreamrift.LOG.info("SELFTEST note: the night: through webs, a moat, lava and three blocks of obsidian it took " + (ow.getTime() - began) + " ticks; at " + comer.getPos().subtract(AT.toCenterPos()) + ", health " + comer.getHealth());
            check("webs, water, lava and three blocks of obsidian are nothing to whoever comes: it goes straight through, unhurt, and is no later than over a meadow", seen && comer.isAlive() && comer.hands() == 2 && comer.getHealth() == comer.getMaxHealth() && ow.getTime() - began < 170L);
            check("lava, a fall and a wall do nothing to it, a hand does", !comer.damage(ow.getDamageSources().lava(), 4.0F) && !comer.damage(ow.getDamageSources().fall(), 4.0F) && !comer.damage(ow.getDamageSources().inWall(), 4.0F)
                && !comer.damage(ow.getDamageSources().explosion(null, p), 4.0F));
            // whoever strikes it from afar is not followed
            p.teleport(ow, AT.getX() + 0.5, Y + 6.0, AT.getZ() + 14.5, 180.0F, 0.0F);
            comer.damage(ow.getDamageSources().playerAttack(p), 2.0F);
        });
        after(12, () -> {
            check("struck from afar it does not leave the nail", comer.getHealth() < comer.getMaxHealth() && comer.getTarget() == null);
            p.teleport(ow, comer.getX() + 1.5, Y, comer.getZ(), 90.0F, 0.0F);
            comer.damage(ow.getDamageSources().playerAttack(p), 2.0F);
        });
        after(4, () -> {
            check("struck from close by it turns round", comer.getTarget() == p);
            p.teleport(ow, AT.getX() + 13.5, Y, AT.getZ() + 0.5, 90.0F, 0.0F);
        });
        after(10, () -> {
            check("but it is not to be led away", comer.getTarget() == null);
            comer.discard();
            // ---- hands off
            BlockPos in = AT.add(11, 0, 0), out = AT.add(20, 0, 0);
            lay(in, Blocks.DIRT);
            lay(out, Blocks.DIRT);
            lay(out.up(), Blocks.AIR);
            lay(in.up(), Blocks.AIR);
            boolean broke = p.interactionManager.tryBreakBlock(in);
            check("near a nail that holds the moon nothing can be broken", !broke && ow.getBlockState(in).isOf(Blocks.DIRT));
            ItemStack stones = new ItemStack(Items.STONE, 4);
            hand(stones, in);
            check("and nothing set down", ow.getBlockState(in.up()).isAir() && stones.getCount() == 4);
            p.teleport(ow, out.getX() + 1.5, Y, out.getZ() + 0.5, 90.0F, 0.0F);
            hand(stones, out);
            check("a little farther off it can", ow.getBlockState(out.up()).isOf(Blocks.STONE) && stones.getCount() == 3 && p.interactionManager.tryBreakBlock(out.up()));
            ow.createExplosion(null, in.getX() + 0.5, Y + 1.2, in.getZ() + 0.5, 3.0F, net.minecraft.world.World.ExplosionSourceType.TNT);
            check("nor is anything blown up there, or pushed", ow.getBlockState(in).isOf(Blocks.DIRT)
                && !net.minecraft.block.PistonBlock.isMovable(ow.getBlockState(in), ow, in, net.minecraft.util.math.Direction.EAST, false, net.minecraft.util.math.Direction.EAST)
                && net.minecraft.block.PistonBlock.isMovable(Blocks.DIRT.getDefaultState(), ow, out, net.minecraft.util.math.Direction.EAST, false, net.minecraft.util.math.Direction.EAST));
            p.teleport(ow, in.getX() + 1.5, Y, in.getZ() + 0.5, 90.0F, 0.0F);
            lay(in, Blocks.OAK_TRAPDOOR);
            hand(ItemStack.EMPTY, in);
            check("but what opens opens", ow.getBlockState(in).get(net.minecraft.block.TrapdoorBlock.OPEN));
            // ---- on a pillar no higher than a house they come up through the air
            for (java.util.Map.Entry<BlockPos, net.minecraft.block.BlockState> e : WERE.entrySet()) {
                ow.setBlockState(e.getKey(), e.getValue(), 2);
            }
            WERE.clear();
            p.interactionManager.tryBreakBlock(AT);
            check("the nail itself anybody can break", !BorrowedNight.nailed(server));
            forgive();
            for (int y = 0; y < 9; y++) {
                lay(AT.up(y), Blocks.STONE_BRICKS);
            }
            ow.setBlockState(AT.up(9), ModBlocks.MIDNIGHT_NAIL.getDefaultState());
            hour(16000L);
            BorrowedNight.strike(ow, AT.up(9), ow.getBlockState(AT.up(9)), p);
        });
        after(10, () -> BorrowedNight.strike(ow, AT.up(9), ow.getBlockState(AT.up(9)), p));
        after(10, () -> {
            BorrowedNight.strike(ow, AT.up(9), ow.getBlockState(AT.up(9)), p);
            comer = comes(0.0, 14.0, AT.up(9));
            began = ow.getTime();
        });
        DevSelfTest.until("whoever comes is up on the pillar", 400, () -> comer.hands() == 2 || !comer.isAlive());
        after(1, () -> {
            Dreamrift.LOG.info("SELFTEST note: the night: up a pillar of nine it took " + (ow.getTime() - began) + " ticks; at " + comer.getPos().subtract(AT.up(9).toCenterPos()));
            check("a pillar is no help either", comer.isAlive() && comer.hands() == 2 && ow.getTime() - began < 170L);
            BorrowedNight.broken(ow, AT.up(9));
            ow.setBlockState(AT.up(9), Blocks.AIR.getDefaultState());
            for (java.util.Map.Entry<BlockPos, net.minecraft.block.BlockState> e : WERE.entrySet()) {
                ow.setBlockState(e.getKey(), e.getValue(), 2);
            }
            WERE.clear();
            away();
            forgive();
            p.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
            p.setHealth(20.0F);
            BorrowedNight.FIRST_COME = numbers[5];
        });
    }

    /** What is kept of the last ones: each does its small thing. */
    private static void keepsakes() {
        after(5, () -> {
            set(Blocks.AIR);
            hour(16000L);
            p.teleport(ow, AT.getX() + 3.5, Y, AT.getZ() + 0.5, 90.0F, 0.0F);
            ow.setBlockState(AT, ModBlocks.MANAGER_TROPHY.getDefaultState());
            ow.setBlockState(AT.north(2), ModBlocks.BOGEY_TROPHY.getDefaultState());
            ow.setBlockState(AT.south(2), ModBlocks.DOUBLE_TROPHY.getDefaultState());
        });
        after(25, () -> {
            check("the pendulum goes as long as nobody is about", !ow.getBlockState(AT).get(com.windykindy49.dreamrift.block.Keepsakes.Pendulum.STILL));
            net.minecraft.entity.mob.ZombieEntity z = net.minecraft.entity.EntityType.ZOMBIE.create(ow);
            z.refreshPositionAndAngles(AT.getX() - 4.5, Y, AT.getZ() + 0.5, 0.0F, 0.0F);
            z.setPersistent();
            z.setTarget(p);
            ow.spawnEntity(z);
        });
        after(25, () -> {
            check("and stands still when a monster is near, and a comparator can tell", ow.getBlockState(AT).get(com.windykindy49.dreamrift.block.Keepsakes.Pendulum.STILL) && ow.getBlockState(AT).getComparatorOutput(ow, AT) == 15);
            net.minecraft.entity.mob.ZombieEntity z = ow.getEntitiesByClass(net.minecraft.entity.mob.ZombieEntity.class, new Box(AT).expand(24.0), e -> true).get(0);
            z.refreshPositionAndAngles(AT.getX() - 1.5, Y, AT.getZ() - 1.5, 0.0F, 0.0F);
            use(AT.north(2));
            check("the horns say it once, and are out of breath", !ow.getBlockState(AT.north(2)).get(com.windykindy49.dreamrift.block.Keepsakes.Horns.READY) && com.windykindy49.dreamrift.core.Fright.has(z));
        });
        after(60, () -> {
            net.minecraft.entity.mob.ZombieEntity z = ow.getEntitiesByClass(net.minecraft.entity.mob.ZombieEntity.class, new Box(AT).expand(40.0), e -> true).get(0);
            Dreamrift.LOG.info("SELFTEST note: the night: the zombie is " + Math.round(Math.sqrt(z.squaredDistanceTo(AT.north(2).toCenterPos()))) + " blocks off the horns, after " + z.getTarget());
            check("whoever has heard them runs, and forgets whom it was after", z.getTarget() == null && z.squaredDistanceTo(AT.north(2).toCenterPos()) > 36.0);
            z.discard();
            p.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(ModEffects.WEARINESS, 2000));
            use(AT.south(2));
            check("a sip of the tea, and one is not tired any more", !p.hasStatusEffect(ModEffects.WEARINESS));
            p.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(ModEffects.WEARINESS, 2000));
            use(AT.south(2));
            check("but one a day is enough", p.hasStatusEffect(ModEffects.WEARINESS));
            p.removeStatusEffect(ModEffects.WEARINESS);
            com.windykindy49.dreamrift.core.Dreamer d = com.windykindy49.dreamrift.core.DreamerState.of(p);
            boolean first = true;
            int more = 0;
            for (String whose : new String[]{"manager", "bogey", "double", "insomnia"}) {
                d.memory.remove("keepsake." + whose);
                first &= com.windykindy49.dreamrift.block.Keepsakes.due(d, whose, ow.random);
                for (int i = 0; i < 150; i++) {
                    more += com.windykindy49.dreamrift.block.Keepsakes.due(d, whose, ow.random) ? 1 : 0;
                }
                d.memory.remove("keepsake." + whose);
            }
            check("each of them leaves something the first time, and one time in three or so after that", first && more > 140 && more < 260);
            for (BlockPos q : new BlockPos[]{AT, AT.north(2), AT.south(2)}) {
                ow.setBlockState(q, Blocks.AIR.getDefaultState());
            }
        });
    }

    private static void use(BlockPos at) {
        ow.getBlockState(at).onUse(ow, p, Hand.MAIN_HAND, new net.minecraft.util.hit.BlockHitResult(at.toCenterPos(), net.minecraft.util.math.Direction.UP, at, false));
    }

    private static int fightAt, blows, killed;

    /** What is owed is forgotten: a measure has no time for it. */
    private static void forgive() {
        try {
            java.lang.reflect.Field f = BorrowedNight.class.getDeclaredField("debt");
            f.setAccessible(true);
            f.setInt(night(), 0);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * Not a check but a measure: how long a nail stands. -Ddreamrift.nail.siege=grade:who:golems,...: the grade of the nail; asleep, idle (awake, but does nothing) or fights (has an iron sword
     * and is as quick with it as anybody, and drives the nail in again); and how many iron golems stand about it.
     */
    private static void siege() {
        for (String one : System.getProperty("dreamrift.nail.siege").split(",")) {
            String[] how = one.split(":");
            int g = Integer.parseInt(how[2]);
            Block nail = switch (how[0]) {
                case "bad" -> ModBlocks.BAD_NAIL;
                case "midnight" -> ModBlocks.MIDNIGHT_NAIL;
                case "sleepless" -> ModBlocks.SLEEPLESS_NAIL;
                case "pin" -> ModBlocks.PIN_NAIL;
                case "double" -> ModBlocks.DOUBLE_NAIL;
                case "thirteenth" -> ModBlocks.THIRTEENTH_NAIL;
                case "cockerel" -> ModBlocks.COCKEREL_NAIL;
                default -> ModBlocks.EATER_NAIL;
            };
            after(2, () -> {
                forgive();
                away();
                hour(16000L);
                ow.getEntitiesByClass(IronGolemEntity.class, new Box(AT).expand(96.0), e -> true).forEach(net.minecraft.entity.Entity::discard);
                p.setHealth(20.0F);
                p.teleport(ow, AT.getX() + 3.5, Y, AT.getZ() + 0.5, 90.0F, 0.0F);
                p.removeStatusEffect(ModEffects.WEARINESS);
                p.getHungerManager().setFoodLevel(20);
                set(nail);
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
                if (how[1].equals("asleep")) {
                    SleepManager.fallAsleep(p, false);
                }
                fightAt = blows = killed = 0;
            });
            DevSelfTest.until("the siege " + one + " is over", 20000, () -> {
                if (how[1].equals("fights")) {
                    fight();
                }
                if (BorrowedNight.nailed(server) && night().held() % 400 == 0) {
                    StringBuilder b = new StringBuilder();
                    for (SleeplessEntity s : pullers()) {
                        b.append(' ').append((int)s.getPos().distanceTo(AT.toCenterPos())).append(s.hands() == 0 ? "" : s.hands() == 1 ? "~" : "!").append(s.getTarget() == null ? "" : "x");
                    }
                    int busy = 0, near = 0;
                    for (IronGolemEntity e : ow.getEntitiesByClass(IronGolemEntity.class, new Box(AT).expand(96.0), e -> e.isAlive())) {
                        busy += e.getTarget() == null ? 0 : 1;
                        near += e.getPos().distanceTo(AT.toCenterPos()) < 12.0 ? 1 : 0;
                    }
                    Dreamrift.LOG.info("SELFTEST note: siege " + one + " at " + night().held() / 20 + " s: in " + in() + ", wave " + night().waves() + ", pullers" + b + "; golems near " + near + " busy " + busy
                        + (SleepManager.isAsleep(p) ? ", asleep" : ", awake") + " hp " + p.getHealth());
                }
                return !BorrowedNight.nailed(server);
            });
            after(1, () -> {
                Dreamrift.LOG.info("SELFTEST note: siege " + one + " OVER: the nail stood " + BorrowedNight.owed(server) / 20 + " s, waves " + night().waves() + ", golems left "
                    + ow.getEntitiesByClass(IronGolemEntity.class, new Box(AT).expand(96.0), e -> e.isAlive()).size() + ", the sleeper " + (SleepManager.isAsleep(p) ? "sleeps" : "is awake") + ", struck down " + killed);
                away();
                forgive();
                p.setHealth(20.0F);
                if (SleepManager.isAsleep(p)) {
                    SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
                }
            });
        }
        after(2, () -> {
            away();
            ow.getEntitiesByClass(IronGolemEntity.class, new Box(AT).expand(96.0), e -> true).forEach(net.minecraft.entity.Entity::discard);
        });
    }

    /** Somebody with an iron sword who knows what they are doing, and nothing more than that. */
    private static void fight() {
        if (--fightAt > 0 || !p.isAlive() || !BorrowedNight.nailed(server)) {
            return;
        }
        SleeplessEntity near = null;
        for (SleeplessEntity s : pullers()) {
            if (near == null || s.squaredDistanceTo(p) < near.squaredDistanceTo(p)) {
                near = s;
            }
        }
        if (near != null && near.squaredDistanceTo(p) > 9.0 && near.squaredDistanceTo(AT.toCenterPos()) < 16.0 * 16.0) {
            // (a run at them: five and a half blocks a second)
            net.minecraft.util.math.Vec3d to = near.getPos().subtract(p.getPos()).multiply(1.0, 0.0, 1.0).normalize().multiply(0.28);
            p.teleport(ow, p.getX() + to.x, p.getY(), p.getZ() + to.z, p.getYaw(), 0.0F);
            return;
        }
        if (near != null && near.squaredDistanceTo(p) <= 9.0) {
            near.damage(ow.getDamageSources().playerAttack(p), 6.0F);
            killed += near.isAlive() ? 0 : 1;
            fightAt = 13;
        } else if (in() < 3 && p.squaredDistanceTo(AT.toCenterPos()) < 20.0) {
            strike();
            fightAt = 9;
        } else if (p.squaredDistanceTo(AT.toCenterPos()) > 12.0) {
            net.minecraft.util.math.Vec3d to = AT.toCenterPos().subtract(p.getPos()).multiply(1.0, 0.0, 1.0).normalize().multiply(0.28);
            p.teleport(ow, p.getX() + to.x, p.getY(), p.getZ() + to.z, p.getYaw(), 0.0F);
        }
    }
}
