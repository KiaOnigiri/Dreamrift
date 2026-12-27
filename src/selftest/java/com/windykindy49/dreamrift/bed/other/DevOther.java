package com.windykindy49.dreamrift.bed.other;

import static com.windykindy49.dreamrift.DevBedDoor.after;
import static com.windykindy49.dreamrift.DevBedDoor.check;
import static com.windykindy49.dreamrift.DevBedDoor.note;
import static com.windykindy49.dreamrift.bed.DevBedTest.*;

import com.windykindy49.dreamrift.DevBedDoor;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.entity.GadgetEntity;
import com.windykindy49.dreamrift.bed.room.Dread;
import com.windykindy49.dreamrift.bed.room.Nursery;
import com.windykindy49.dreamrift.bed.room.Theme;
import com.windykindy49.dreamrift.bed.room.Wardrobe;
import java.util.List;
import java.util.Set;
import java.util.function.BooleanSupplier;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/** What the sittings of other children's rooms and of the books share. */
public final class DevOther {
    /** When one set out, for how long it took. */
    static long went;
    private static int began;

    private DevOther() {
    }

    /** Whose room it is tonight. */
    static void choose(Theme t, Dread d, long seed) {
        Away had = Elsewhere.at(d().home(), Elsewhere.ROOM);
        if (had != null) {
            // (whoever came near the door has had another one made ready)
            had.ends();
        }
        NbtCompound r = Elsewhere.tonight(server, d().home());
        r.putInt("theme", t.ordinal());
        r.putInt("dread", d.ordinal());
        r.putLong("seed", seed);
        r.putBoolean("done", false);
    }

    /** An empty hand, and nothing lost by it. */
    static void bareHand() {
        for (int i = 0; i < 9; i++) {
            if (p.getInventory().getStack(i).isEmpty()) {
                p.getInventory().selectedSlot = i;
                return;
            }
        }
        hold(ItemStack.EMPTY);
    }

    static Visit visit() {
        return Elsewhere.visit(p);
    }

    static Tale tale() {
        return Elsewhere.tale(p);
    }

    /** Asleep, in the room, and through the back of the wardrobe. */
    static void visiting(Theme t, Dread d, long seed) {
        com.windykindy49.dreamrift.bed.DevBedTest.into(8);
        after(5, () -> {
            quiet();
            choose(t, d, seed);
            goes();
        });
        comes();
    }

    static void goes() {
        put(p, Wardrobe.X1 - 3.0, Wardrobe.FLOOR, Wardrobe.DOORS[0], -90.0F, 0.0F);
        p.getInventory().clear();
        went = System.nanoTime();
        began = server.getTicks();
        if (!Elsewhere.goes(p, d().home())) {
            note("the door to another child does not open");
        }
    }

    /** Waits till one is there, and all of it is. */
    static void comes() {
        after(1, () -> DevBedDoor.hold(() -> Elsewhere.at(p) != null));
        after(1, () -> {
            note("on the way for " + (System.nanoTime() - went) / 1000000L + " ms, " + (server.getTicks() - began) + " ticks");
            // (a player with a game of their own tells the world where they are with every step; this one has to be told where it has got to)
            Away a = Elsewhere.at(p);
            if (a != null) {
                double[] in = a.entry();
                there(in[0], in[1], in[2], (float)in[3], 0.0F);
            }
        });
        // (what belongs to the place wakes with its corners)
        after(1, () -> DevBedDoor.hold(() -> Elsewhere.at(p) == null || Elsewhere.at(p).whole()));
        after(20, () -> {
        });
    }

    /** The script waits, but not for ever; and says how long it was. */
    static void till(String what, BooleanSupplier is) {
        after(1, () -> {
            began = server.getTicks();
            DevBedDoor.hold(is);
        });
        after(1, () -> note(what + ": " + (is.getAsBoolean() ? "after " : "NOT after ") + (server.getTicks() - began) + " ticks"));
    }

    private static boolean timed, listens;
    private static long from, work;
    private static int ticks;

    /** What this thread has worked till now, in nanoseconds: what the machine does for others meanwhile does not count. */
    private static long worked() {
        java.lang.management.ThreadMXBean threads = java.lang.management.ManagementFactory.getThreadMXBean();
        return threads.isCurrentThreadCpuTimeSupported() ? threads.getCurrentThreadCpuTime() : System.nanoTime();
    }

    /** Says what a tick of the whole server costs just now, measured over so many ticks. */
    public static void costs(String what, int over) {
        after(1, () -> {
            if (!listens) {
                listens = true;
                net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.START_SERVER_TICK.register(s -> from = worked());
                net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(s -> {
                    if (timed) {
                        work += worked() - from;
                        ticks++;
                    }
                });
            }
            work = 0L;
            ticks = 0;
            timed = true;
        });
        after(over, () -> {
            timed = false;
            note(String.format(java.util.Locale.ROOT, "cost of a tick of the server %s: %.2f ms (%d ticks)", what, work / 1.0e6 / Math.max(1, ticks), ticks));
        });
    }

    /** What was measured last, in milliseconds a tick. */
    static double cost() {
        return work / 1.0e6 / Math.max(1, ticks);
    }

    static List<GadgetEntity> gadgets(GadgetEntity.Kind kind) {
        Visit v = visit();
        return v == null ? List.of() : rooms().getEntitiesByClass(GadgetEntity.class, v.box(), e -> !e.isRemoved() && e.kind() == kind);
    }

    /** Sets the player down in the place they are in, in its own measure. */
    static void there(double x, double y, double z, float yaw, float pitch) {
        Away a = Elsewhere.at(p);
        if (a != null) {
            Vec3d at = a.at(x, y, z);
            stand(p, rooms(), at.x, at.y, at.z, yaw, pitch);
        }
    }

    /** Every place one gets to on foot from where one comes in. */
    static Set<BlockPos> ways(Away a) {
        double[] in = a.entry();
        return com.windykindy49.dreamrift.bed.DevBed10.reach(a.pos((int)Math.floor(in[0]), (int)in[1], (int)Math.floor(in[2])));
    }

    /** Whether from one of these places a hand gets to it. */
    static boolean near(Set<BlockPos> all, Entity e) {
        Vec3d c = e.getBoundingBox().getCenter();
        return all.stream().anyMatch(q -> {
            Vec3d eye = Vec3d.ofBottomCenter(q).add(0.0, 1.62, 0.0);
            net.minecraft.util.math.Box b = e.getBoundingBox();
            return eye.squaredDistanceTo(Math.max(b.minX, Math.min(b.maxX, eye.x)), Math.max(b.minY, Math.min(b.maxY, eye.y)), Math.max(b.minZ, Math.min(b.maxZ, eye.z))) < 3.0 * 3.0;
        });
    }

    static Vec3d local(Entity e) {
        return Rooms.local(e.getPos());
    }

    /** What waits for the morning. */
    static NbtList parcel() {
        return d().memory.getList("bed_parcel", NbtElement.COMPOUND_TYPE);
    }

    static int waits(net.minecraft.item.Item item) {
        int n = 0;
        for (NbtElement e : parcel()) {
            ItemStack s = ItemStack.fromNbt((NbtCompound)e);
            n += s.isOf(item) ? s.getCount() : 0;
        }
        return n;
    }

    /** How many places of the floor of that room have nothing on them. */
    static int holes(Visit v) {
        int n = 0;
        for (int x = 0; x <= Nursery.X1; x++) {
            for (int z = Nursery.Z0; z <= Nursery.Z1; z++) {
                n += rooms().getBlockState(v.pos(x, -1, z)).isAir() ? 1 : 0;
            }
        }
        return n;
    }

    static void good(String name, boolean ok) {
        check("bed: " + name, ok);
    }
}
