package com.windykindy49.dreamrift.bed.other;

import static com.windykindy49.dreamrift.DevBedDoor.after;
import static com.windykindy49.dreamrift.DevBedDoor.note;
import static com.windykindy49.dreamrift.bed.DevBedTest.*;
import static com.windykindy49.dreamrift.bed.other.DevOther.*;

import com.windykindy49.dreamrift.bed.DevBed10;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.block.BedBlocks;
import com.windykindy49.dreamrift.bed.block.Mats;
import com.windykindy49.dreamrift.bed.entity.ChildEntity;
import com.windykindy49.dreamrift.bed.entity.GadgetEntity;
import com.windykindy49.dreamrift.bed.entity.WayEntity;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.Dread;
import com.windykindy49.dreamrift.bed.room.Nursery;
import com.windykindy49.dreamrift.bed.room.Opened;
import com.windykindy49.dreamrift.bed.room.Room;
import com.windykindy49.dreamrift.bed.room.Theme;
import com.windykindy49.dreamrift.bed.room.Wardrobe;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/** b13: through the back of the wardrobe and back again; whoever lives there and what they have lost; the morning, and what there is for it; and that each night it is somebody else. */
public final class DevBed13 {
    private static Visit v;
    private static WayEntity door;
    private static int stood;
    private static Vec3d from;

    private DevBed13() {
    }

    private static String says(Text t) {
        return t == null ? "" : t.getString();
    }

    public static void script() {
        into(8);
        after(40, () -> {
            d().memory.remove("bed_stickers");
            d().memory.remove("bed_rooms");
            d().memory.remove("bed_parcel");
            int all = Opened.BACK | Opened.BOOK1 | Opened.BOOK2 | Opened.BOOK3;
            good("with seven nights behind one the wardrobe has a back with doors in it, and three books lie open", inRoom(p) && (run().opened() & all) == all);
            int amiss = com.windykindy49.dreamrift.bed.DevBedTest.laidAmiss(77, 5L);
            note(amiss + " spots are not as they are drawn where the ground came in no order");
            good("what lies over something else is laid after it, whichever ground is there first", amiss == 0);
            door = run().ways.child();
            good("one door is there for another child, and somebody waits behind it", door != null && !door.isRemoved() && door.kind() == WayEntity.CHILD && door.waits() && run().ways.friends().isEmpty());
            Set<BlockPos> ways = DevBed10.reach(at((int)Room.ENTRY[0], 0, (int)Room.ENTRY[2]));
            good("one gets to it on one's own feet", DevBed10.comes(ways, Wardrobe.X1 - 2, Wardrobe.FLOOR, (int)Wardrobe.DOORS[0], 2));
            int books = 0;
            for (int which = 1; which <= 3; which++) {
                BlockPos page = DevBed16.page(which);
                boolean can = page != null && ways.stream().anyMatch(q -> Vec3d.ofBottomCenter(q).add(0.0, 1.62, 0.0).squaredDistanceTo(Vec3d.ofCenter(page)) < 4.4 * 4.4);
                note("book " + which + " lies at " + (page == null ? null : Rooms.local(Vec3d.ofCenter(page))) + (can ? ": one gets there" : ": NOBODY gets there"));
                books += can ? 1 : 0;
            }
            good("and to each of the books, by the marks that hang from them", books == 3);
            quiet();
            choose(Theme.DACHA, Dread.STORM, 7932L);
            put(p, Wardrobe.X1 - 3.0, Wardrobe.FLOOR, Wardrobe.DOORS[0], -90.0F, 0.0F);
            from = Rooms.local(p.getPos());
            p.getInventory().clear();
            p.getInventory().setStack(5, new ItemStack(BedItems.BEAD, 7));
            stood = run().ticks();
            went = System.nanoTime();
            touch(door);
            good("it opens to a hand, and one is on the way", Elsewhere.goes(p));
        });
        comes();
        after(20, () -> {
            v = visit();
            good("one is in the room of another child", v != null && v.theme == Theme.DACHA && v.dread == Dread.STORM && Rooms.strip(p.getZ()) == Elsewhere.ROOM && v.phase() == NightRun.Phase.EVENING && (run() == null || run().players().isEmpty()));
            stood = com.windykindy49.dreamrift.bed.BedState.of(server).room(d().home()).getInt("ticks");
            note("one's own night stands at " + stood + ", kept " + (run() != null));
            if (v == null) {
                return;
            }
            Set<BlockPos> ways = ways(v);
            boolean child = rooms().getEntitiesByClass(ChildEntity.class, v.box(), e -> true).size() == 1;
            good("a child sleeps there, and whoever lives there is awake", child && v.host() != null && near(ways, v.host()));
            List<GadgetEntity> loud = gadgets(GadgetEntity.Kind.LOUD), lost = gadgets(GadgetEntity.Kind.LOST);
            note("loud " + loud.size() + ", lost at " + (lost.isEmpty() ? null : local(lost.get(0))) + ", one gets to " + ways.size() + " places");
            good("three things to strike stand about, and one gets to each of them and to what has been lost", loud.size() == 3 && lost.size() == 1 && loud.stream().allMatch(g -> near(ways, g)) && near(ways, lost.get(0)));
        });
        after(30, () -> {
            if (v == null) {
                return;
            }
            note("the evening has gone on for " + v.ticks() + " ticks, said: " + v.host().speech().now());
            if (v.host().speech().now() == null) {
                // (it has been said by now, where the machine is slow; whoever asks hears it again)
                touch(v.host());
            }
            good("whoever lives there says what they have lost", says(v.host().speech().now()).equals(Text.translatable("bed.host.dacha.ask").getString()));
            GadgetEntity lost = gadgets(GadgetEntity.Kind.LOST).get(0);
            hold(ItemStack.EMPTY);
            touch(lost);
            good("one picks it up", lost.isRemoved() && count(BedItems.ERRANDS[Theme.DACHA.ordinal()]) == 1);
            // ---- away in the middle of it, and here again
            BlockPos back = null;
            for (BlockPos q : BlockPos.iterate(v.pos(100, 1, 124), v.pos(119, 6, 149))) {
                if (back == null && rooms().getBlockState(q).isOf(BedBlocks.BACK)) {
                    back = q.toImmutable();
                }
            }
            // (and one has set up something of one's own meanwhile, and let something fall)
            int[] spot = v.spots.get(0);
            BlockPos on = v.pos(spot[0], 0, spot[1]);
            rooms().setBlockState(on, com.windykindy49.dreamrift.bed.block.BedThings.DOMINO.getDefaultState());
            com.windykindy49.dreamrift.bed.entity.CarEntity car = new com.windykindy49.dreamrift.bed.entity.CarEntity(com.windykindy49.dreamrift.bed.entity.BedEntities.CAR, rooms());
            Vec3d beside = Vec3d.ofBottomCenter(on.up(3));
            car.refreshPositionAndAngles(beside.x, beside.y, beside.z, 0.0F, 0.0F);
            rooms().spawnEntity(car);
            rooms().spawnEntity(new net.minecraft.entity.ItemEntity(rooms(), beside.x, beside.y, beside.z, new ItemStack(BedItems.COIN, 3)));
            BlockState dark = back == null ? null : rooms().getBlockState(back);
            if (dark != null) {
                dark.onEntityCollision(rooms(), back, p);
            }
            good("behind the coats there it is dark, and that leads back", back != null);
        });
        after(10, () -> {
            if (v == null) {
                return;
            }
            Vec3d l = Rooms.local(p.getPos());
            note("back in one's own room at " + l + ", one's own night at " + run().ticks() + " and it was " + stood);
            good("one is where one was, and one's own night has stood still", Elsewhere.at(p) == null && Rooms.strip(p.getZ()) == 0 && l.distanceTo(from) < 0.5 && Rooms.run(p) == run() && Math.abs(run().ticks() - stood) < 60);
            note("in the pockets " + java.util.stream.IntStream.range(0, 36).mapToObj(i -> p.getInventory().getStack(i)).filter(s -> !s.isEmpty()).toList());
            good("what one has set up there and let fall one has with one, and nothing of the room itself", count(BedItems.CAR) == 1 && count(BedItems.COIN) == 3 && p.getInventory().containsAny(s -> s.isOf(com.windykindy49.dreamrift.bed.block.BedThings.DOMINO.asItem()) && s.getCount() == 1)
                && java.util.stream.IntStream.range(0, 36).filter(i -> !p.getInventory().getStack(i).isEmpty()).count() == 4);
            good("one's own things one still has; what belongs there has stayed there", count(BedItems.BEAD) == 7 && count(BedItems.ERRANDS[Theme.DACHA.ordinal()]) == 0);
        });
        after(40, () -> {
            // (while nobody was there the night was put by, and its doors have been hung anew)
            door = run().ways.child();
            touch(door);
        });
        comes();
        after(10, () -> {
            good("the same room is there again", visit() == v && v != null && !v.helped());
            if (visit() == null) {
                return;
            }
            good("and what was carried off and has stayed behind can be found there again", gadgets(GadgetEntity.Kind.LOST).size() == 1);
            hold(new ItemStack(BedItems.ERRANDS[Theme.DACHA.ordinal()]));
            touch(v.host());
            good("one gives it to whoever has lost it; and they tell what there is to be done", v.helped() && held().isEmpty() && says(v.host().speech().now()).contains(Text.translatable("bed.host.hint.storm").getString()) && deed(p, "errand") && deed(p, "visited"));
            v.stand(NightRun.Phase.DARK, 0, 5.0F);
        });
        after(20, () -> {
            if (visit() == null) {
                return;
            }
            good("it grows dark, and somebody comes", rooms().getEntitiesByClass(com.windykindy49.dreamrift.bed.entity.DreadEntity.class, v.box(), e -> true).size() == 1);
            v.stand(NightRun.Phase.DARK, Visit.DARKNESS - 5, 20.0F);
        });
        after(20, () -> good("whoever has held out sees the morning", v != null && v.phase() == NightRun.Phase.DAWN));
        till("the morning", () -> Elsewhere.at(p) == null);
        after(40, () -> {
            note("the parcel: " + parcel());
            good("one is among one's own coats, with a sticker and what that room is known for in the parcel", inRoom(p) && Rooms.strip(p.getZ()) == 0 && Stickers.has(d(), Stickers.of(Theme.DACHA, Dread.STORM)) && waits(BedItems.STICKER) == 1 && waits(BedItems.JAM) == 1);
            good("it is written down; what was only outlasted has not been got the better of", deed(p, "calmed") && knows("bed_others") && knows("bed_others_dacha") && knows("bed_gift_dacha") && !knows("bed_dread_storm"));
            door = run().ways.child();
            good("tonight nobody waits behind that door any more", door != null && !door.waits() && !Elsewhere.goes(p, d().home()));
            // ---- twenty nights, one after another
            long was = d().sleepStart;
            int stickers = d().memory.getInt("bed_stickers");
            d().memory.remove("bed_stickers");
            Set<Integer> seen = new HashSet<>();
            int theme = -1, dread = -1, twice = 0;
            for (int i = 1; i <= 26; i++) {
                d().sleepStart = was + i * 24000L;
                NbtCompound r = Elsewhere.tonight(server, d().home());
                NbtCompound again = Elsewhere.tonight(server, d().home());
                int t = r.getInt("theme"), f = r.getInt("dread");
                twice += seen.size() < 19 && (t == theme || f == dread) || again.getInt("theme") != t || again.getInt("dread") != f ? 1 : 0;
                theme = t;
                dread = f;
                seen.add(t * 4 + f);
                d().memory.putInt("bed_stickers", d().memory.getInt("bed_stickers") | 1 << t * 4 + f);
            }
            note("after 26 nights " + seen.size() + " of 20, " + twice + " times the same twice running");
            good("each night it is another room and another fear, and in some twenty nights all of them", seen.size() == 20 && twice <= 2);
            d().sleepStart = was;
            d().memory.putInt("bed_stickers", stickers);
        });
        // ---- the child cries
        visiting(Theme.SPACE, Dread.STORM, 15851L);
        after(10, () -> {
            v = visit();
            if (v == null) {
                good("one is there another night", false);
                return;
            }
            v.stand(NightRun.Phase.DARK, 0, 5.0F);
            v.frighten(200.0F);
        });
        after(10, () -> good("it can be too much for it, and then it cries", v != null && v.phase() == NightRun.Phase.CRY));
        till("the end of it", () -> Elsewhere.at(p) == null);
        after(40, () -> good("then there is nothing for it, and that room is gone", inRoom(p) && !Stickers.has(d(), Stickers.of(Theme.SPACE, Dread.STORM)) && Elsewhere.visit(server, d().home()) == null));
        // ---- one wakes in the middle of it
        visiting(Theme.PIRATES, Dread.WATER, 3L);
        after(10, () -> {
            v = visit();
            p.getInventory().setStack(3, new ItemStack(BedItems.ERRANDS[0]));
            p.getInventory().setStack(4, new ItemStack(BedItems.COIN, 2));
            up();
        });
        after(20, () -> {
            good("whoever wakes there is awake, and has nothing with them that was only lent", v != null && !Rooms.is(p.getWorld()) && count(BedItems.ERRANDS[0]) == 0 && Elsewhere.at(d().home(), Elsewhere.ROOM) == null);
            int left = rooms().getEntitiesByClass(GadgetEntity.class, v.box(), e -> !e.isRemoved()).size();
            good("and nothing goes on there", left == 0);
        });
    }
}
