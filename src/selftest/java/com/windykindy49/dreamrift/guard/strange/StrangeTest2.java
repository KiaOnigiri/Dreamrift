package com.windykindy49.dreamrift.guard.strange;

import static com.windykindy49.dreamrift.DevSelfTest.Y;
import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.ow;
import static com.windykindy49.dreamrift.DevSelfTest.until;
import static com.windykindy49.dreamrift.guard.watch.WatchTest1.anna;
import static com.windykindy49.dreamrift.guard.watch.WatchTest1.bob;
import static com.windykindy49.dreamrift.guard.watch.WatchTest1.clear;
import static com.windykindy49.dreamrift.guard.watch.WatchTest1.click;
import static com.windykindy49.dreamrift.guard.watch.WatchTest1.ground;
import static com.windykindy49.dreamrift.guard.watch.WatchTest1.hold;
import static com.windykindy49.dreamrift.guard.watch.WatchTest1.listen;
import static com.windykindy49.dreamrift.guard.watch.WatchTest1.put;
import static com.windykindy49.dreamrift.guard.watch.WatchTest1.said;
import static com.windykindy49.dreamrift.guard.watch.WatchTest1.times;
import static com.windykindy49.dreamrift.guard.watch.WatchTest1.unground;

import com.windykindy49.dreamrift.DevSelfTest;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.entity.UninvitedEntity;
import com.windykindy49.dreamrift.guard.Muster;
import com.windykindy49.dreamrift.guard.strange.HungryRugBlock.Mood;
import com.windykindy49.dreamrift.guard.watch.WatchTest1;
import com.windykindy49.dreamrift.registry.ModEntities;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** The hungry rug: whom it rolls up and for how long, what it costs them, how one gets out of it, and what it is in a dream. */
public final class StrangeTest2 {
    private static final BlockPos AT = new BlockPos(-300, Y, 460);
    private static MinecraftServer server;
    private static MobEntity guest;
    private static BlockPos dreamt;
    private static long since;

    private StrangeTest2() {
    }

    private static void note(String s) {
        Dreamrift.LOG.info("SELFTEST note: the rug: " + s);
    }

    private static Mood mood(ServerWorld w, BlockPos pos) {
        BlockState s = w.getBlockState(pos);
        return s.isOf(Strange.HUNGRY_RUG) ? s.get(HungryRugBlock.MOOD) : null;
    }

    private static Mood mood() {
        return mood(ow, AT);
    }

    private static HungryRugEntity rug() {
        return (HungryRugEntity)ow.getBlockEntity(AT);
    }

    /** It is hungry again at once. */
    private static void hungry() {
        StrangeRug.full(ow, AT, 0);
    }

    private static <T extends MobEntity> T onto(EntityType<T> type) {
        T e = put(type, ow, AT.getX() + 0.5, Y + 0.07, AT.getZ() + 0.5, false);
        guest = e;
        return e;
    }

    private static void treads(ServerPlayerEntity who) {
        who.teleport(ow, AT.getX() + 0.6, Y + 0.0625, AT.getZ() + 0.4, 0.0F, 0.0F);
    }

    private static void away(ServerPlayerEntity who) {
        who.teleport(ow, AT.getX() + (who == bob ? 6.5 : 0.5), Y, AT.getZ() + 9.5, 180.0F, 0.0F);
    }

    private static boolean on(Entity e) {
        return Math.abs(e.getX() - AT.getX() - 0.5) < 0.3 && Math.abs(e.getZ() - AT.getZ() - 0.5) < 0.3;
    }

    private static boolean deed() {
        return anna.getAdvancementTracker().getProgress(server.getAdvancementLoader().get(Dreamrift.id("deeds/rug_rolls"))).isDone();
    }

    private static List<ItemStack> drops() {
        return Block.getDroppedStacks(ow.getBlockState(AT), ow, AT, ow.getBlockEntity(AT), anna, ItemStack.EMPTY);
    }

    public static void script(MinecraftServer s) {
        server = WatchTest1.server = s;
        after(2, () -> {
            DevSelfTest.night();
            ground(AT, 24);
            anna = DevSelfTest.fakePlayer(server, "Annushka");
            bob = DevSelfTest.fakePlayer(server, "Boris");
            away(anna);
            away(bob);
            hold(anna, new ItemStack(Strange.HUNGRY_RUG_ITEM));
            anna.teleport(ow, AT.getX() + 0.5, Y, AT.getZ() + 3.5, 180.0F, 0.0F);
            click(anna, AT.down(), Direction.UP);
            check("a rug is laid, and looks at whoever has laid it", mood() != null && ow.getBlockState(AT).get(HungryRugBlock.FACING) == Direction.SOUTH && anna.getMainHandStack().isEmpty());
            check("it is on the roll, and its chapter is open", Muster.of(server, anna.getUuid()) == 1 && Sonnik.knows(DreamerState.of(anna), "guard_rug"));
            check("in a new place it has no appetite yet", mood() == Mood.FULL && rug().left() == HungryRugEntity.FULL);
            away(anna);
        });
        // (the ground there has to be awake first)
        after(1, () -> com.windykindy49.dreamrift.DevBedDoor.hold(() -> ow.getWorldChunk(AT).getLevelType().isAfter(net.minecraft.server.world.ChunkLevelType.ENTITY_TICKING) && ow.shouldTickEntity(AT)));
        // (and it is as full as when it was laid, however long that has taken)
        after(12, () -> {
            StrangeRug.sated(ow, AT, HungryRugEntity.FULL);
            onto(EntityType.ZOMBIE);
        });
        after(15, () -> {
            check("so nobody is rolled up at once", mood() == Mood.FULL && !Sway.has(guest));
            check("and a comparator beside it says so", ow.getBlockState(AT).getComparatorOutput(ow, AT) >= 10 && ow.getBlockState(AT).getComparatorOutput(ow, AT) <= 14);
            clear();
            hungry();
        });
        after(3, () -> {
            check("then it is hungry", mood() == Mood.HUNGRY && ow.getBlockState(AT).getComparatorOutput(ow, AT) == 0 && !deed());
            onto(EntityType.ZOMBIE);
        });
        after(3, () -> {
            check("whoever treads on it is rolled up in it", mood() == Mood.HOLDS && Sway.has(guest) && ow.getBlockState(AT).getComparatorOutput(ow, AT) == 15);
            check("the deed is done", deed());
            anna.teleport(ow, AT.getX() + 0.5, Y, AT.getZ() + 1.9, 180.0F, 0.0F);
            anna.setHealth(20.0F);
            since = ow.getTime();
        });
        after(65, () -> {
            note("the zombie has " + guest.getHealth() + ", target " + guest.getTarget() + ", she has " + anna.getHealth());
            check("it stands there, does nobody any harm, and is squeezed once a second", on(guest) && anna.getHealth() == 20.0F && guest.getTarget() == null && guest.getHealth() <= 18.0F && guest.getHealth() >= 15.0F);
        });
        until("the zombie is let go", 200, () -> mood() != Mood.HOLDS);
        after(1, () -> {
            note("held for " + (ow.getTime() - since));
            check("a monster is held for eight seconds, and then it is let go", mood() == Mood.FULL && guest.isAlive() && Math.abs(ow.getTime() - since - HungryRugEntity.HOLDS) < 12);
        });
        after(4, () -> {
            check("it has its own mind back, and the rug has had enough", !Sway.has(guest) && rug().left() > HungryRugEntity.FULL - 20);
            away(anna);
            guest.refreshPositionAndAngles(AT.getX() + 0.5, Y + 0.07, AT.getZ() + 0.5, 0.0F, 0.0F);
        });
        after(10, () -> {
            check("while it is full one walks over it as one likes", mood() == Mood.FULL && !Sway.has(guest));
            clear();
            // ---- never to death
            hungry();
            onto(EntityType.HUSK).setHealth(2.0F);
        });
        after(140, () -> {
            check("it never kills", guest.isAlive() && guest.getHealth() >= 0.9F && mood() == Mood.HOLDS);
            // ---- a pull at its fringe
            hold(anna, ItemStack.EMPTY);
            click(anna, AT, Direction.UP);
        });
        after(2, () -> {
            check("pulled by its fringe it lets go at once", mood() == Mood.FULL && !Sway.has(guest));
            clear();
            hungry();
        });
        // ---- people
        after(3, () -> {
            anna.setHealth(20.0F);
            treads(anna);
        });
        after(3, () -> {
            check("its own master is rolled up as well", mood() == Mood.HOLDS && on(anna));
            check("and there is no way out of it but the one", !ow.isSpaceEmpty(anna, anna.getBoundingBox().offset(0.5, 0.0, 0.0)) && !ow.isSpaceEmpty(anna, anna.getBoundingBox().offset(0.0, 0.0, -0.5))
                && !ow.isSpaceEmpty(anna, anna.getBoundingBox().offset(0.5, 1.2, 0.0)) && ow.isSpaceEmpty(anna, anna.getBoundingBox()));
            click(anna, AT, Direction.UP);
            check("whoever is in it has no hand free for the fringe", mood() == Mood.HOLDS);
            since = ow.getTime();
        });
        until("she is let go", 120, () -> mood() != Mood.HOLDS);
        after(1, () -> {
            note("held for " + (ow.getTime() - since) + ", she has " + anna.getHealth());
            check("but let go after three seconds, and it does her no harm", mood() == Mood.FULL && anna.getHealth() == 20.0F && Math.abs(ow.getTime() - since - HungryRugEntity.LETS) < 12);
            away(anna);
            hungry();
        });
        after(3, () -> {
            anna.setSneaking(true);
            treads(anna);
        });
        after(8, () -> {
            check("whoever goes on tiptoe is not noticed", mood() == Mood.HUNGRY);
            anna.setSneaking(false);
            away(anna);
            bob.setHealth(20.0F);
            treads(bob);
        });
        after(8, () -> {
            check("and people its master does not know are none of its business", mood() == Mood.HUNGRY);
            away(bob);
            // ---- whom it holds for longer
            hold(bob, ItemStack.EMPTY);
            listen(bob);
            click(bob, AT, Direction.UP);
        });
        after(2, () -> {
            listen(bob);
            check("nobody but its master tells it whom to mind", said.stream().anyMatch(m -> m.contains("Annushka")) && !ow.getBlockState(AT).get(HungryRugBlock.STRANGERS));
            listen(anna);
            click(anna, AT, Direction.UP);
        });
        after(2, () -> {
            listen(anna);
            check("its master does", said.stream().anyMatch(m -> m.contains("other players")) && ow.getBlockState(AT).get(HungryRugBlock.STRANGERS));
            treads(bob);
        });
        after(63 + 20, () -> {
            note("he has " + bob.getHealth());
            check("then he is held as monsters are", mood() == Mood.HOLDS && on(bob) && bob.getHealth() < 19.0F && bob.getHealth() > 10.0F);
            click(anna, AT, Direction.UP);
            away(bob);
            bob.setHealth(20.0F);
            hungry();
            clear();
            // ---- whom it has no arms for
            onto(EntityType.RAVAGER);
        });
        after(8, () -> {
            check("whoever is too large for it goes over it", mood() == Mood.HUNGRY);
            clear();
            put(ModEntities.NIGHT_TERROR, ow, AT.getX() + 20.5, Y, AT.getZ() + 0.5, true);
        });
        after(22, () -> onto(EntityType.HUSK));
        after(8, () -> {
            check("where a boss is it is only a rug", mood() == Mood.HUNGRY && rug().sleeps());
            clear();
        });
        after(22, () -> {
            check("and when he is gone it is itself again", !rug().sleeps());
            // ---- taken up, and laid again
            StrangeRug.full(ow, AT, 0);
            List<ItemStack> as = drops();
            check("taken up it is a rug like any other", as.size() == 1 && ItemStack.canCombine(as.get(0), new ItemStack(Strange.HUNGRY_RUG_ITEM)));
            DreamerState.of(anna).memory.putString("bogey", "guards");
            as = drops();
            check("but with the Bogey beaten it keeps in mind that it was hungry, and whom it was told to mind", as.size() == 1 && as.get(0).hasNbt() && as.get(0).getSubNbt("BlockEntityTag").contains("Left")
                && as.get(0).getSubNbt("BlockEntityTag").getInt("Left") == 0 && as.get(0).getSubNbt("BlockEntityTag").getBoolean("Strangers"));
            ow.breakBlock(AT, false);
            check("it is off the roll", Muster.of(server, anna.getUuid()) == 0);
            hold(anna, as.get(0));
            click(anna, AT.down(), Direction.UP);
        });
        after(3, () -> {
            check("laid again it is hungry at once", mood() == Mood.HUNGRY && ow.getBlockState(AT).get(HungryRugBlock.STRANGERS) && Muster.of(server, anna.getUuid()) == 1);
            onto(EntityType.ZOMBIE);
        });
        after(8, () -> {
            check("somebody is in it", mood() == Mood.HOLDS && Sway.has(guest));
            List<ItemStack> as = drops();
            ow.breakBlock(AT, false);
            check("if it is taken away under them they are free, and none the worse", !Sway.has(guest) && guest.isAlive() && guest.getHealth() == guest.getMaxHealth());
            clear();
            hold(anna, as.size() == 1 ? as.get(0) : ItemStack.EMPTY);
            click(anna, AT.down(), Direction.UP);
        });
        after(3, () -> {
            check("and laid again it is as full as after any meal", mood() == Mood.FULL && rug().left() > HungryRugEntity.FULL - 20);
            hungry();
            DreamerState.of(anna).memory.remove("bogey");
            hold(anna, ItemStack.EMPTY);
            click(anna, AT, Direction.UP);
            check("and told once more it does not mind strangers any longer", !ow.getBlockState(AT).get(HungryRugBlock.STRANGERS));
            // ---- in a dream
            check("its master lies down", StrangeDream.lies(anna, AT));
        });
        until("the master of the rug dreams", 600, () -> SleepManager.isDreaming(anna) && anna.getWorld() != ow);
        after(40, () -> {
            ServerWorld dw = StrangeDream.world(anna);
            dreamt = StrangeDream.find(anna, b -> b.isOf(Strange.HUNGRY_RUG));
            note("the rug in the dream: " + dreamt);
            check("where one dreams of the place it lies in, it lies there too", dreamt != null && dw.getBlockEntity(dreamt) instanceof HungryRugEntity);
            anna.teleport(dw, dreamt.getX() + 2.5, dreamt.getY(), dreamt.getZ() + 3.5, 90.0F, 0.0F);
            StrangeDream.empty(anna, dreamt, false);
        });
        until("the rug is awake there", 60, () -> StrangeDream.world(anna).getBlockEntity(dreamt) instanceof HungryRugEntity r && !r.sleeps() && r.owner() != null);
        after(11, () -> {
            StrangeDream.empty(anna, dreamt, true);
            StrangeRug.full(StrangeDream.world(anna), dreamt, 0);
        });
        after(4, () -> {
            UninvitedEntity u = put(ModEntities.UNINVITED, StrangeDream.world(anna), dreamt.getX() + 0.5, dreamt.getY() + 0.07, dreamt.getZ() + 0.5, false);
            guest = u;
        });
        after(90, () -> {
            note("in the dream it " + mood(StrangeDream.world(anna), dreamt) + ", the guest is " + guest.getPos().distanceTo(Vec3d.ofBottomCenter(dreamt)) + " off, " + guest);
            check("whoever has walked into a dream unasked is held there as a monster is", mood(StrangeDream.world(anna), dreamt) == Mood.HOLDS && guest.isAlive());
            check("broken there it leaves nothing", Block.getDroppedStacks(StrangeDream.world(anna).getBlockState(dreamt), StrangeDream.world(anna), dreamt, StrangeDream.world(anna).getBlockEntity(dreamt), anna, ItemStack.EMPTY).isEmpty());
            ServerWorld dw = StrangeDream.world(anna);
            BlockPos over = dreamt.up(8);
            for (Block b : new Block[]{com.windykindy49.dreamrift.quiet.QuietThings.THROWER, com.windykindy49.dreamrift.quiet.QuietThings.SINGER, com.windykindy49.dreamrift.quiet.QuietThings.CAT_POST}) {
                dw.setBlockState(over, b.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                check("nor does " + b.getTranslationKey() + " that is only dreamt", Block.getDroppedStacks(dw.getBlockState(over), dw, over, dw.getBlockEntity(over), anna, ItemStack.EMPTY).isEmpty());
                dw.setBlockState(over, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS);
            }
            DreamerState.of(anna).nightmare = "darkness";
        });
        after(20, () -> {
            check("and in a nightmare it is asleep, and lets go of whoever is in it", mood(StrangeDream.world(anna), dreamt) == Mood.FULL && ((HungryRugEntity)StrangeDream.world(anna).getBlockEntity(dreamt)).sleeps());
            clear();
            DreamerState.of(anna).nightmare = "";
            SleepManager.wake(anna, SleepManager.Wake.WOKEN, 0.0F, null);
        });
        after(20, () -> {
            hold(anna, ItemStack.EMPTY);
            ow.setBlockState(AT.down(), Blocks.AIR.getDefaultState());
            check("with no ground under it, it falls down as a thing", ow.getBlockState(AT).isAir() && ow.getEntitiesByClass(ItemEntity.class, new Box(AT).expand(4.0), e -> e.getStack().isOf(Strange.HUNGRY_RUG_ITEM)).size() == 1
                && Muster.of(server, anna.getUuid()) == 0);
            ow.setBlockState(AT.down(), Blocks.GRASS_BLOCK.getDefaultState());
            ow.getEntitiesByClass(ItemEntity.class, new Box(AT).expand(80.0), e -> true).forEach(Entity::discard);
            server.getPlayerManager().remove(anna);
            server.getPlayerManager().remove(bob);
            unground(AT, 24);
            DevSelfTest.day();
        });
        // ---- and how one comes by it
        com.windykindy49.dreamrift.DevBedDoor.stage(s);
        com.windykindy49.dreamrift.bed.RugRoomTest.script();
    }
}
