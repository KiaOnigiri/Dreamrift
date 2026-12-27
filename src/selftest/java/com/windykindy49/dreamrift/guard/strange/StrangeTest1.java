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
import static com.windykindy49.dreamrift.guard.watch.WatchTest1.made;
import static com.windykindy49.dreamrift.guard.watch.WatchTest1.put;
import static com.windykindy49.dreamrift.guard.watch.WatchTest1.said;
import static com.windykindy49.dreamrift.guard.watch.WatchTest1.times;
import static com.windykindy49.dreamrift.guard.watch.WatchTest1.unground;

import com.windykindy49.dreamrift.DevSelfTest;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Snapshot;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.core.Visits;
import com.windykindy49.dreamrift.entity.ShadeEntity;
import com.windykindy49.dreamrift.entity.SleeplessEntity;
import com.windykindy49.dreamrift.guard.Muster;
import com.windykindy49.dreamrift.guard.watch.WatchTest1;
import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModEntities;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** The door to nowhere: how two of them find each other, whom they let in and whom not, what it is to be locked, and where one comes out in a dream. */
public final class StrangeTest1 {
    /** One of them stands here, and the other a good way off. */
    private static final BlockPos AT = new BlockPos(-300, Y, 300), FAR = AT.add(48, 0, 0);
    private static MinecraftServer server;
    private static MobEntity guest;
    private static BlockPos dreamt;
    private static Vec3d was;

    private StrangeTest1() {
    }

    private static void note(String s) {
        Dreamrift.LOG.info("SELFTEST note: the door: " + s);
    }

    private static boolean stands(BlockPos pos) {
        return ow.getBlockState(pos).isOf(Strange.NOWHERE_DOOR) && ow.getBlockState(pos.up()).isOf(Strange.NOWHERE_DOOR) && ow.getBlockState(pos.up()).get(NowhereDoorBlock.HALF) == DoubleBlockHalf.UPPER;
    }

    private static boolean lit(BlockPos pos) {
        return ow.getBlockState(pos).isOf(Strange.NOWHERE_DOOR) && ow.getBlockState(pos).get(NowhereDoorBlock.LIT);
    }

    private static NowhereDoorEntity door(BlockPos pos) {
        return NowhereDoorBlock.entity(ow, pos);
    }

    /** Its lock turns back at once. */
    private static void open(BlockPos... all) {
        for (BlockPos pos : all) {
            net.minecraft.nbt.NbtCompound n = door(pos).createNbt();
            n.putLong("Until", 0L);
            door(pos).readNbt(n);
        }
    }

    private static void set(BlockPos pos) {
        hold(anna, new ItemStack(Strange.NOWHERE_DOOR_ITEM));
        click(anna, pos.down(), Direction.UP);
    }

    private static boolean deed() {
        return anna.getAdvancementTracker().getProgress(server.getAdvancementLoader().get(Dreamrift.id("deeds/wrong_address"))).isDone();
    }

    private static boolean at(Entity e, BlockPos pos, double r) {
        return e.isAlive() && e.getPos().distanceTo(Vec3d.ofBottomCenter(pos)) < r;
    }

    public static void script(MinecraftServer s) {
        server = WatchTest1.server = s;
        after(2, () -> {
            DevSelfTest.night();
            ground(AT.add(24, 0, 0), 60);
            for (BlockPos q : BlockPos.iterate(AT.add(-12, 0, -12), FAR.add(12, 6, 12))) {
                if (!ow.getBlockState(q).isAir()) {
                    ow.setBlockState(q, Blocks.AIR.getDefaultState(), 2);
                }
            }
            anna = DevSelfTest.fakePlayer(server, "Annushka");
            bob = DevSelfTest.fakePlayer(server, "Boris");
            anna.teleport(ow, AT.getX() + 0.5, Y, AT.getZ() + 6.5, 180.0F, 0.0F);
            bob.teleport(ow, AT.getX() + 90.5, Y, AT.getZ() + 0.5, 90.0F, 0.0F);
            // ---- one alone
            set(AT);
            check("a door is set up, without a wall, and looks at whoever has set it up", stands(AT) && ow.getBlockState(AT).get(NowhereDoorBlock.FACING) == Direction.SOUTH && anna.getMainHandStack().isEmpty());
            check("it is on the roll, and its chapter is open", Muster.of(server, anna.getUuid()) == 1 && Sonnik.knows(DreamerState.of(anna), "guard_door"));
            open(AT);
        });
        after(20, () -> {
            check("alone it leads nowhere, and there is no light under it", !lit(AT));
            set(FAR);
            check("the other one is not counted: it takes two to do the work of one", stands(FAR) && Muster.of(server, anna.getUuid()) == 1 && Muster.here(ow, FAR.add(0, 0, 1)) <= 1);
        });
        after(20, () -> {
            check("one that has only just been set up is locked", !lit(FAR) && door(FAR).left() > NowhereDoorEntity.LOCKED - 60);
            check("and the first of the two is free, for it leads somewhere now", lit(AT) && ow.getBlockState(AT).getComparatorOutput(ow, AT) == 15 && ow.getBlockState(FAR).getComparatorOutput(ow, FAR) == 0);
            open(FAR);
        });
        after(20, () -> {
            check("both are free", lit(AT) && lit(FAR));
            // ---- somebody comes
            listen(anna);
            guest = put(EntityType.ZOMBIE, ow, AT.getX() + 7.5, Y, AT.getZ() + 3.5, false);
        });
        after(30, () -> {
            listen(anna);
            check("it knocks from inside, and the deed is not done yet", times("block.nowhere_door.knock") == 1 && !deed());
        });
        until("somebody has gone in", 300, () -> guest.getX() > AT.getX() + 30);
        after(4, () -> {
            note("came out at " + guest.getPos().subtract(Vec3d.ofBottomCenter(FAR)) + ", target " + guest.getTarget());
            check("they come out at the other door, and do not know what they came for", at(guest, FAR, 2.6) && guest.getTarget() == null);
            check("and are not asked in again there: both are dark at once", !lit(AT) && !lit(FAR) && !Sway.has(guest));
            check("the deed is done", deed());
        });
        after(20, () -> {
            listen(anna);
            note("heard since: " + com.windykindy49.dreamrift.DevDeepDoor.LAST.stream().filter(h -> h.contains("door")).toList() + ", she is at " + anna.getPos());
            check("a long way off something slams", times("block.nowhere_door.far") == 1 && times("block.nowhere_door.open") == 1);
            check("and both of them are locked for a minute", !lit(AT) && !lit(FAR) && door(AT).left() > 1100 && door(FAR).left() > 1100);
            clear();
            guest = put(EntityType.ZOMBIE, ow, AT.getX() + 5.5, Y, AT.getZ() + 3.5, true);
        });
        after(60, () -> {
            listen(anna);
            check("nobody is called to a locked door", times("block.nowhere_door.knock") == 0);
            clear();
            open(AT, FAR);
            // ---- whom it does not let in
            bob.teleport(ow, AT.getX() + 0.5, Y, AT.getZ() + 1.2, 180.0F, 0.0F);
            put(EntityType.VILLAGER, ow, AT.getX() + 0.5, Y, AT.getZ() + 0.3, false);
            put(EntityType.IRON_GOLEM, ow, AT.getX() + 3.5, Y, AT.getZ() + 2.5, false);
        });
        after(12, () -> {
            listen(bob);
            click(bob, AT, Direction.SOUTH);
        });
        after(12, () -> {
            listen(bob);
            check("whoever tries the handle has it shut in their face", times("block.nowhere_door.shut") == 1 && bob.getX() < AT.getX() + 10);
            check("no people go through", made.stream().allMatch(e -> e.getX() < AT.getX() + 12) && lit(AT));
            clear();
            bob.teleport(ow, AT.getX() + 90.5, Y, AT.getZ() + 0.5, 90.0F, 0.0F);
            // ---- a beast that is led to it, one that has a master, and one that is too large
            guest = put(EntityType.COW, ow, AT.getX() + 0.5, Y, AT.getZ() + 0.9, false);
        });
        until("the cow has gone in", 60, () -> guest.getX() > AT.getX() + 30);
        after(2, () -> {
            check("a cow that is pushed against it goes through", at(guest, FAR, 2.6));
            clear();
            open(AT, FAR);
        });
        after(12, () -> {
            WolfEntity dog = put(EntityType.WOLF, ow, AT.getX() + 0.5, Y, AT.getZ() + 0.7, false);
            dog.setOwner(anna);
            guest = dog;
            put(EntityType.RAVAGER, ow, AT.getX() + 5.5, Y, AT.getZ() + 0.5, true);
        });
        after(40, () -> {
            check("somebody's dog does not, unless it is led; nor does whoever is larger than a door", guest.getX() < AT.getX() + 12 && lit(AT));
            clear();
            // ---- where the other side is walled up
            for (BlockPos q : BlockPos.iterate(FAR.add(-1, 0, 1), FAR.add(1, 2, 3))) {
                ow.setBlockState(q, Blocks.STONE.getDefaultState(), 2);
                ow.setBlockState(q.add(0, 0, -4), Blocks.STONE.getDefaultState(), 2);
            }
            guest = put(EntityType.HUSK, ow, AT.getX() + 0.5, Y, AT.getZ() + 2.5, false);
        });
        after(100, () -> {
            check("where there is no room behind the other door nobody goes through", guest.isAlive() && guest.getX() < AT.getX() + 20);
            for (BlockPos q : BlockPos.iterate(FAR.add(-1, 0, 1), FAR.add(1, 2, 3))) {
                ow.setBlockState(q, Blocks.AIR.getDefaultState(), 2);
                ow.setBlockState(q.add(0, 0, -4), Blocks.AIR.getDefaultState(), 2);
            }
            clear();
            // ---- a boss, and one he has brought along
            put(ModEntities.NIGHT_TERROR, ow, AT.getX() + 20.5, Y, AT.getZ() + 0.5, true);
            guest = put(EntityType.HUSK, ow, AT.getX() + 0.5, Y, AT.getZ() + 3.5, true);
            listen(anna);
        });
        after(60, () -> {
            listen(anna);
            check("where a boss is it is only a door: dark, and silent", !lit(AT) && times("block.nowhere_door.knock") == 0);
            clear();
            anna.teleport(ow, AT.getX() + 0.5, Y, AT.getZ() + 100.5, 180.0F, 0.0F);
        });
        after(30, () -> {
            check("and so it is where there is nobody to guard", !lit(AT));
            anna.teleport(ow, AT.getX() + 0.5, Y, AT.getZ() + 6.5, 180.0F, 0.0F);
        });
        after(30, () -> {
            check("its master is back, and so is the light", lit(AT));
            // ---- one of the Sleepless who has come for a nail
            SleeplessEntity s0 = put(ModEntities.SLEEPLESS, ow, AT.getX() + 8.5, Y, AT.getZ() + 5.5, false);
            s0.pullAt(AT.add(0, 0, 9));
            guest = s0;
        });
        until("one of the Sleepless has gone in", 300, () -> guest.getX() > AT.getX() + 30);
        after(1, () -> {
            check("one of the Sleepless goes in as well, whatever they have come for", at(guest, FAR, 3.0));
            clear();
            // ---- taken away, and set up again
            List<ItemStack> as = Block.getDroppedStacks(ow.getBlockState(FAR), ow, FAR, ow.getBlockEntity(FAR), anna, ItemStack.EMPTY);
            check("taken up it is a door like any other", as.size() == 1 && ItemStack.canCombine(as.get(0), new ItemStack(Strange.NOWHERE_DOOR_ITEM)));
            DreamerState.of(anna).memory.putString("bogey", "guards");
            as = Block.getDroppedStacks(ow.getBlockState(FAR), ow, FAR, ow.getBlockEntity(FAR), anna, ItemStack.EMPTY);
            check("but with the Bogey beaten it keeps in mind how long it was to stay locked", as.size() == 1 && as.get(0).hasNbt() && as.get(0).getSubNbt("BlockEntityTag").getInt("Left") > 1000);
            as.get(0).getSubNbt("BlockEntityTag").putInt("Left", 0);
            ow.breakBlock(AT, false);
            check("the first is gone, and the other stands on the roll in its place", !stands(AT) && ow.getBlockState(AT.up()).isAir() && Muster.of(server, anna.getUuid()) == 1 && Muster.who(ow, FAR) != null && Muster.who(ow, AT) == null);
            hold(anna, as.get(0));
            click(anna, AT.down(), Direction.UP);
        });
        after(12, () -> {
            check("set up again it is free at once, and they are a pair again", stands(AT) && lit(AT) && Muster.of(server, anna.getUuid()) == 1);
            DreamerState.of(anna).memory.remove("bogey");
            // ---- in a dream
            Dreamer d = DreamerState.of(anna);
            Visits.Place home = new Visits.Place();
            home.x = AT.getX();
            home.y = Y;
            home.z = AT.getZ();
            home.count = 400.0F;
            home.snapshot = Snapshot.capture(ow, AT, Visits.RADIUS, 4, 8);
            d.places.clear();
            d.places.put(home.key(), home);
            d.badDream = false;
            anna.removeStatusEffect(ModEffects.WEARINESS);
            check("its master lies down", SleepManager.fallAsleep(anna, false));
        });
        until("the master of the door dreams", 600, () -> SleepManager.isDreaming(anna) && anna.getWorld() != ow);
        after(40, () -> {
            ServerWorld dw = DreamWorld.world(server);
            BlockPos o = DreamWorld.origin(DreamerState.of(anna).plot);
            dreamt = null;
            for (BlockPos q : BlockPos.iterate(o.add(-48, -14, -48), o.add(48, 20, 48))) {
                if (dw.getBlockState(q).isOf(Strange.NOWHERE_DOOR) && dw.getBlockState(q).get(NowhereDoorBlock.HALF) == DoubleBlockHalf.LOWER && dw.getBlockState(q.up()).isOf(Strange.NOWHERE_DOOR)) {
                    dreamt = q.toImmutable();
                    break;
                }
            }
            note("the door in the dream: " + dreamt + " of " + o);
            check("where one dreams of the place it stands in, it stands there too", dreamt != null && dw.getBlockEntity(dreamt) instanceof NowhereDoorEntity);
            anna.teleport(dw, dreamt.getX() + 2.5, dreamt.getY(), dreamt.getZ() + 3.5, 90.0F, 0.0F);
            dw.getEntitiesByClass(Entity.class, new Box(dreamt).expand(60.0), e -> e instanceof LivingEntity && !(e instanceof net.minecraft.server.network.ServerPlayerEntity)).forEach(Entity::discard);
        });
        after(30, () -> {
            ServerWorld dw = DreamWorld.world(server);
            check("and is awake", dw.getBlockState(dreamt).get(NowhereDoorBlock.LIT));
            // (nobody but this one: a dream has shades of its own)
            dw.getEntitiesByClass(MobEntity.class, new Box(dreamt).expand(60.0), e -> true).forEach(Entity::discard);
            ShadeEntity shade = put(ModEntities.SHADE, dw, dreamt.getX() + 0.5, dreamt.getY(), dreamt.getZ() + 1.6, false);
            guest = shade;
            was = shade.getPos();
            check("broken there it leaves nothing", Block.getDroppedStacks(dw.getBlockState(dreamt), dw, dreamt, dw.getBlockEntity(dreamt), anna, ItemStack.EMPTY).isEmpty());
        });
        until("the shade has gone in", 200, () -> guest.getPos().distanceTo(was) > 14.0 || !guest.isAlive());
        after(1, () -> {
            note("locked for " + (DreamWorld.world(server).getBlockEntity(dreamt) instanceof NowhereDoorEntity d ? d.left() + ", asleep " + d.sleeps() + ", " + d.getCachedState() : "nothing") + ", the shade "
                + guest + ", held " + Sway.has(guest));
            note("the shade is " + guest.getPos().distanceTo(Vec3d.ofBottomCenter(dreamt)) + " from the door");
            check("in a dream one comes out at the edge of it", guest.isAlive() && guest.getPos().distanceTo(Vec3d.ofBottomCenter(dreamt)) > 14.0);
            clear();
            DreamerState.of(anna).nightmare = "darkness";
        });
        after(20, () -> {
            check("and in a nightmare it is dark", !DreamWorld.world(server).getBlockState(dreamt).get(NowhereDoorBlock.LIT));
            DreamerState.of(anna).nightmare = "";
            SleepManager.wake(anna, SleepManager.Wake.WOKEN, 0.0F, null);
        });
        after(20, () -> {
            check("awake again, they are a pair still", stands(AT) && stands(FAR) && NowhereDoors.of(server).other(ow, AT) != null);
            hold(anna, ItemStack.EMPTY);
            ow.setBlockState(AT.down(), Blocks.AIR.getDefaultState());
            check("with no ground under it, it falls down as a thing", ow.getBlockState(AT).isAir() && ow.getBlockState(AT.up()).isAir()
                && ow.getEntitiesByClass(ItemEntity.class, new Box(AT).expand(4.0), e -> e.getStack().isOf(Strange.NOWHERE_DOOR_ITEM)).size() == 1);
            ow.setBlockState(AT.down(), Blocks.GRASS_BLOCK.getDefaultState());
            ow.breakBlock(FAR.up(), true);
            check("and broken by its upper half it is one thing as well", ow.getBlockState(FAR).isAir() && ow.getBlockState(FAR.up()).isAir()
                && ow.getEntitiesByClass(ItemEntity.class, new Box(FAR).expand(4.0), e -> e.getStack().isOf(Strange.NOWHERE_DOOR_ITEM)).size() == 1 && Muster.of(server, anna.getUuid()) == 0);
            ow.getEntitiesByClass(ItemEntity.class, new Box(AT).expand(80.0), e -> true).forEach(Entity::discard);
            server.getPlayerManager().remove(anna);
            server.getPlayerManager().remove(bob);
            unground(AT.add(24, 0, 0), 60);
            DevSelfTest.day();
        });
        // ---- and how one comes by it
        com.windykindy49.dreamrift.hotel.own.DoorDeskTest.script(s);
    }
}
