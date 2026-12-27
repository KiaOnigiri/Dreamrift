package com.windykindy49.dreamrift.bed;

import static com.windykindy49.dreamrift.DevBedDoor.after;
import static com.windykindy49.dreamrift.DevBedDoor.check;
import static com.windykindy49.dreamrift.DevBedDoor.note;
import static com.windykindy49.dreamrift.bed.DevBedTest.*;

import com.windykindy49.dreamrift.DevBedDoor;
import com.windykindy49.dreamrift.DevSelfTest;
import com.windykindy49.dreamrift.bed.entity.BundleEntity;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.Room;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.guard.strange.HungryRugBlock;
import com.windykindy49.dreamrift.guard.strange.HungryRugBlock.Mood;
import com.windykindy49.dreamrift.guard.strange.HungryRugEntity;
import com.windykindy49.dreamrift.guard.strange.RugFind;
import com.windykindy49.dreamrift.guard.strange.Strange;
import net.minecraft.block.BlockState;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;

/** How one comes by a hungry rug: it lies beyond the far fringe of the carpet under the bed, and wants to be fed first. */
public final class RugRoomTest {
    private static BlockPos lies;

    private RugRoomTest() {
    }

    /** Where it lies tonight, or null. */
    private static BlockPos find() {
        for (int z = Room.CARPET_Z0; z <= Room.CARPET_Z1; z++) {
            for (int x = Room.CARPET_X1 - 2; x <= Room.CARPET_X1 + 12; x++) {
                if (state(x, 0, z).isOf(Strange.HUNGRY_RUG)) {
                    return at(x, 0, z);
                }
            }
        }
        return null;
    }

    private static Mood mood() {
        BlockState s = rooms().getBlockState(lies);
        return s.isOf(Strange.HUNGRY_RUG) ? s.get(HungryRugBlock.MOOD) : null;
    }

    public static void script() {
        after(5, DevBedTest::begin);
        into(1);
        after(5, () -> check("the first night there is only the carpet", inRoom(p) && find() == null));
        into(RugFind.NIGHT);
        after(5, () -> {
            lies = find();
            note("a rug lies at " + (lies == null ? null : Rooms.local(lies)) + ", night " + run().night() + ", begun " + run().count());
            check("the second night another one lies beyond its far fringe", inRoom(p) && lies != null && mood() == Mood.HUNGRY && Rooms.local(lies).getX() > Room.CARPET_X1);
            put(Rooms.local(lies).getX() + 3.5, 0.0, Rooms.local(lies).getZ() + 0.5);
            p.interactionManager.tryBreakBlock(lies);
            check("it clings to the floor", rooms().getBlockState(lies).calcBlockBreakingDelta(p, rooms(), lies) == 0.0F);
            if (mood() == null) {
                // (the script does not dig as people do, and has it in its hand all the same)
                rooms().setBlockState(lies, Strange.HUNGRY_RUG.getDefaultState());
            }
        });
        // (the one that was dug up is laid down again as it was)
        after(2, () -> {
            p.getInventory().clear();
            rooms().getEntitiesByClass(ItemEntity.class, new Box(lies).expand(6.0), e -> e.getStack().isOf(Strange.HUNGRY_RUG_ITEM)).forEach(net.minecraft.entity.Entity::discard);
            run().record().remove("rug_gone");
            rooms().removeBlock(lies, false);
            RugFind.lies(run());
            check("one that is gone is there again", mood() == Mood.HUNGRY);
            d().known.remove("entry.guard_rug");
            put(Rooms.local(lies).getX() + 0.5, 0.07, Rooms.local(lies).getZ() + 0.5);
        });
        after(4, () -> check("whoever treads on it is rolled up here as well", mood() == Mood.HOLDS && p.getHealth() == 20.0F));
        DevSelfTest.until("she is let go", 120, () -> mood() == Mood.FULL);
        after(3, () -> {
            check("and let go, unharmed; and now it can be taken up", mood() == Mood.FULL && p.getHealth() == 20.0F && rooms().getBlockState(lies).calcBlockBreakingDelta(p, rooms(), lies) > 0.0F);
            p.interactionManager.tryBreakBlock(lies);
        });
        after(3, () -> {
            boolean there = !rooms().getEntitiesByClass(ItemEntity.class, new Box(lies).expand(5.0), e -> e.getStack().isOf(Strange.HUNGRY_RUG_ITEM)).isEmpty() || p.getInventory().count(Strange.HUNGRY_RUG_ITEM) == 1;
            check("taken up it is there to be carried off, and its chapter is open", there && mood() == null && Sonnik.knows(d(), "guard_rug"));
            rooms().getEntitiesByClass(ItemEntity.class, new Box(lies).expand(5.0), e -> e.getStack().isOf(Strange.HUNGRY_RUG_ITEM)).forEach(net.minecraft.entity.Entity::discard);
            p.getInventory().clear();
            BlockPos nest = Gifts.nest(run(), 0);
            put(Rooms.local(nest).getX() + 0.5, Rooms.local(nest).getY() + 1.0, Rooms.local(nest).getZ() + 0.5);
            hold(new ItemStack(Strange.HUNGRY_RUG_ITEM));
            click(nest, Direction.UP);
            check("the shoe box takes it", held().isEmpty());
            up();
        });
        after(5, () -> {
            check("and it goes home in it", near(DevBedDoor.overworld(), BundleEntity.class, p.getPos(), 6.0).stream().anyMatch(b -> b.in().stream().anyMatch(s -> s.isOf(Strange.HUNGRY_RUG_ITEM) && !s.hasNbt())));
            near(DevBedDoor.overworld(), BundleEntity.class, p.getPos(), 6.0).forEach(net.minecraft.entity.Entity::discard);
        });
        into(RugFind.NIGHT + 1);
        after(5, () -> {
            NightRun run = run();
            check("the next night there is none", inRoom(p) && find() == null);
            run.record().putInt("nights", run.record().getInt("rug_gone") + RugFind.AGAIN);
            RugFind.lies(run);
            check("a few nights later there is another", find() != null);
            check("and never two", again(run) && rugs() == 1);
        });
        after(5, () -> {
            up();
            end();
        });
    }

    private static boolean again(NightRun run) {
        RugFind.lies(run);
        return true;
    }

    private static int rugs() {
        int n = 0;
        for (int z = Room.CARPET_Z0; z <= Room.CARPET_Z1; z++) {
            for (int x = Room.CARPET_X1 - 2; x <= Room.CARPET_X1 + 12; x++) {
                n += state(x, 0, z).isOf(Strange.HUNGRY_RUG) ? 1 : 0;
            }
        }
        return n;
    }
}
