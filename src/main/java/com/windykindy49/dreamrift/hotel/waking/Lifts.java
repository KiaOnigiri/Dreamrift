package com.windykindy49.dreamrift.hotel.waking;

import com.windykindy49.dreamrift.hotel.Folds;
import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelBlocks;
import com.windykindy49.dreamrift.hotel.HotelNet;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.block.Fittings;
import com.windykindy49.dreamrift.hotel.block.Furniture;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.function.BooleanBiFunction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;

/**
 * Lifts that people build. A cabin is any small room with a panel on its wall and lift doors in it; two and more of them, one right over another, with their panels in one line, are the floors of
 * one lift. Nothing moves in truth: the doors shut, it hums for a while, and whoever was in the one cabin is in the other, on the same spot of its floor.
 */
public final class Lifts {
    /** The most cells of floor a cabin can have, and how far from its panel they can lie. */
    public static int CELLS = 25, REACH = 5;
    /** Ticks for the doors, for every floor, and the longest a ride takes. */
    private static final int DOORS = 16, FLOOR = 7, LONGEST = 80;
    private static final List<Ride> RIDES = new ArrayList<>();
    private static final VoxelShape MIDDLE = VoxelShapes.cuboid(0.25, 0.125, 0.25, 0.75, 1.0, 0.75);

    private Lifts() {
    }

    /** One floor of a lift. */
    public record Cabin(BlockPos panel, int floor, List<BlockPos> cells, List<BlockPos> doors) {
        boolean open(ServerWorld w) {
            return this.doors.stream().anyMatch(d -> w.getBlockState(d).get(Furniture.OPEN));
        }
    }

    private static final class Ride {
        final ServerWorld world;
        final List<Cabin> shaft;
        final Cabin from, to;
        final int length;
        int t;

        Ride(ServerWorld world, List<Cabin> shaft, Cabin from, Cabin to) {
            this.world = world;
            this.shaft = shaft;
            this.from = from;
            this.to = to;
            this.length = DOORS + Math.min(LONGEST, 24 + Math.abs(shaft.indexOf(from) - shaft.indexOf(to)) * FLOOR);
        }
    }

    // ------------------------------------------------------------------------------------------------ what is a lift

    private static boolean door(BlockState st) {
        return st.getBlock() instanceof Fittings.LiftDoor;
    }

    /** Whether one can stand in this cell: what hangs on its wall (the panel itself does) or lies on its floor is in nobody's way. */
    private static boolean free(ServerWorld w, BlockPos p) {
        BlockState st = w.getBlockState(p);
        VoxelShape s = st.getCollisionShape(w, p);
        return !door(st) && (s.isEmpty() || !VoxelShapes.matchesAnywhere(s, MIDDLE, BooleanBiFunction.AND));
    }

    /** The cabin a panel hangs in, or null if what is before it is no cabin. */
    public static Cabin cabin(ServerWorld w, BlockPos panel) {
        BlockState st = w.getBlockState(panel);
        if (!st.isOf(HotelBlocks.LIFT_PANEL)) {
            return null;
        }
        BlockPos p = panel.offset(st.get(Furniture.FACING));
        for (int i = 0; i < 3 && free(w, p) && free(w, p.down()); i++) {
            p = p.down();
        }
        Set<BlockPos> cells = new LinkedHashSet<>(), doors = new LinkedHashSet<>();
        Deque<BlockPos> open = new ArrayDeque<>();
        open.add(p);
        cells.add(p);
        while (!open.isEmpty()) {
            BlockPos a = open.poll();
            for (Direction d : Direction.Type.HORIZONTAL) {
                BlockPos b = a.offset(d);
                if (door(w.getBlockState(b)) || door(w.getBlockState(b.up()))) {
                    BlockPos low = door(w.getBlockState(b)) ? b : b.up();
                    doors.add(low);
                    if (door(w.getBlockState(low.up()))) {
                        doors.add(low.up());
                    }
                } else if (!cells.contains(b) && free(w, b) && free(w, b.up())) {
                    cells.add(b);
                    open.add(b);
                    if (cells.size() > CELLS || Math.abs(b.getX() - panel.getX()) > REACH || Math.abs(b.getZ() - panel.getZ()) > REACH) {
                        return null;
                    }
                }
            }
        }
        return doors.isEmpty() ? null : new Cabin(panel.toImmutable(), p.getY(), List.copyOf(cells), List.copyOf(doors));
    }

    /** All floors of the lift this panel belongs to, from the lowest up. */
    public static List<Cabin> shaft(ServerWorld w, BlockPos panel) {
        List<Cabin> out = new ArrayList<>();
        Direction f = w.getBlockState(panel).get(Furniture.FACING);
        for (int y = w.getBottomY(); y < w.getTopY(); y++) {
            BlockPos p = new BlockPos(panel.getX(), y, panel.getZ());
            BlockState st = w.getBlockState(p);
            if (st.isOf(HotelBlocks.LIFT_PANEL) && st.get(Furniture.FACING) == f) {
                Cabin c = cabin(w, p);
                if (c != null) {
                    out.add(c);
                }
            }
        }
        return out;
    }

    /** What a floor is called: the number on a plate in the cabin or beside its doors, else which one it is from below. */
    private static String name(ServerWorld w, Cabin c, int index) {
        for (BlockPos p : BlockPos.iterate(c.panel.add(-REACH, -2, -REACH), c.panel.add(REACH, 2, REACH))) {
            if (w.getBlockEntity(p) instanceof Fittings.Numbered n && w.getBlockState(p).isOf(HotelBlocks.PLATE) && !n.number.isEmpty()) {
                return n.number;
            }
        }
        return Integer.toString(index + 1);
    }

    // ------------------------------------------------------------------------------------------------ hands

    /** A hand on the panel: which floor is it to be? */
    public static void ask(ServerPlayerEntity p, BlockPos panel) {
        ServerWorld w = p.getServerWorld();
        Cabin here = cabin(w, panel);
        if (here == null) {
            p.sendMessage(Text.translatable("message.dreamrift.hotel.lift_still"), true);
            return;
        }
        List<Cabin> all = shaft(w, panel);
        if (all.size() < 2) {
            p.sendMessage(Text.translatable("message.dreamrift.hotel.lift_still"), true);
            return;
        }
        if (busy(w, panel)) {
            p.playSound(HotelSounds.LAMP_CLICK, SoundCategory.BLOCKS, 0.6F, 0.8F);
            return;
        }
        List<String> names = new ArrayList<>();
        int at = 0;
        for (int i = 0; i < all.size(); i++) {
            names.add(name(w, all.get(i), i));
            if (all.get(i).panel.equals(here.panel)) {
                at = i;
            }
        }
        HotelNet.floors(p, panel, names, at);
    }

    /** A button has been pressed. */
    public static void press(ServerPlayerEntity p, BlockPos panel, int floor) {
        ServerWorld w = p.getServerWorld();
        if (p.squaredDistanceTo(panel.toCenterPos()) > 64.0 || !w.getBlockState(panel).isOf(HotelBlocks.LIFT_PANEL) || busy(w, panel)) {
            return;
        }
        List<Cabin> all = shaft(w, panel);
        Cabin from = all.stream().filter(c -> c.panel.equals(panel)).findFirst().orElse(null);
        if (from == null || floor < 0 || floor >= all.size() || all.get(floor) == from) {
            return;
        }
        w.playSound(null, panel, HotelSounds.LAMP_CLICK, SoundCategory.BLOCKS, 0.6F, 1.2F);
        start(w, all, from, all.get(floor));
        Hotel.grant(p, "own_lift");
    }

    /** A hand on a shut door from without calls the lift. Returns false if there is no lift behind it. */
    public static boolean call(ServerPlayerEntity p, BlockPos door) {
        ServerWorld w = p.getServerWorld();
        for (BlockPos q : BlockPos.iterate(door.add(-REACH, -2, -REACH), door.add(REACH, 3, REACH))) {
            if (!w.getBlockState(q).isOf(HotelBlocks.LIFT_PANEL)) {
                continue;
            }
            Cabin here = cabin(w, q.toImmutable());
            if (here == null || !here.doors.contains(door)) {
                continue;
            }
            if (busy(w, here.panel)) {
                p.playSound(HotelSounds.LAMP_CLICK, SoundCategory.BLOCKS, 0.6F, 0.8F);
                return true;
            }
            List<Cabin> all = shaft(w, here.panel);
            Cabin at = all.stream().filter(c -> c.open(w)).findFirst().orElse(null);
            w.playSound(null, door, HotelSounds.LAMP_CLICK, SoundCategory.BLOCKS, 0.6F, 1.0F);
            if (at == null || at.panel.equals(here.panel) || all.size() < 2) {
                swing(w, here, true);
            } else {
                start(w, all, at, here);
            }
            return true;
        }
        return false;
    }

    private static boolean busy(ServerWorld w, BlockPos panel) {
        return RIDES.stream().anyMatch(r -> r.world == w && r.from.panel.getX() == panel.getX() && r.from.panel.getZ() == panel.getZ());
    }

    private static void start(ServerWorld w, List<Cabin> shaft, Cabin from, Cabin to) {
        RIDES.add(new Ride(w, shaft, from, to));
    }

    // ------------------------------------------------------------------------------------------------ the ride

    static void tick() {
        for (Ride r : new ArrayList<>(RIDES)) {
            if (step(r)) {
                RIDES.remove(r);
            }
        }
    }

    static void clear() {
        RIDES.clear();
    }

    private static boolean step(Ride r) {
        ServerWorld w = r.world;
        if (r.t == 0) {
            r.shaft.forEach(c -> swing(w, c, false));
        }
        if (r.t == DOORS) {
            sound(w, r.from, HotelSounds.LIFT_MOVES, 0.9F);
            sound(w, r.to, HotelSounds.LIFT_MOVES, 0.5F);
        }
        if (r.t > DOORS && r.t % 4 == 0) {
            float k = (r.t - DOORS) / (float)(r.length - DOORS);
            dials(r, k);
        }
        if (++r.t < r.length) {
            return false;
        }
        dials(r, 1.0F);
        // whoever stood in the one cabin stands in the other
        Cabin now = cabin(w, r.from.panel);
        int dy = r.to.floor - r.from.floor;
        for (Entity e : now == null ? List.<Entity>of() : within(w, now)) {
            if (e.hasVehicle()) {
                continue;
            }
            BlockPos at = BlockPos.ofFloored(e.getX(), r.to.floor, e.getZ());
            boolean fits = r.to.cells.contains(at);
            if (e instanceof ServerPlayerEntity p) {
                if (fits) {
                    Folds.by(p, 0.0, dy, 0.0);
                } else {
                    // (the other cabin is of another shape: beside the panel there is always a place)
                    BlockPos c = r.to.cells.get(0);
                    p.networkHandler.requestTeleport(c.getX() + 0.5, c.getY(), c.getZ() + 0.5, p.getYaw(), p.getPitch());
                }
            } else {
                BlockPos c = r.to.cells.get(0);
                e.refreshPositionAndAngles(fits ? e.getX() : c.getX() + 0.5, fits ? e.getY() + dy : c.getY(), fits ? e.getZ() : c.getZ() + 0.5, e.getYaw(), e.getPitch());
            }
        }
        sound(w, r.to, HotelSounds.LIFT_DING, 0.8F);
        swing(w, r.to, true);
        return true;
    }

    private static List<Entity> within(ServerWorld w, Cabin c) {
        Box b = null;
        for (BlockPos p : c.cells) {
            Box one = new Box(p).stretch(0.0, 2.0, 0.0);
            b = b == null ? one : b.union(one);
        }
        return b == null ? List.of() : w.getOtherEntities(null, b, e -> !e.isSpectator() && c.cells.contains(BlockPos.ofFloored(e.getX(), c.floor, e.getZ())));
    }

    private static void sound(ServerWorld w, Cabin c, net.minecraft.sound.SoundEvent s, float volume) {
        w.playSound(null, c.panel, s, SoundCategory.BLOCKS, volume, 1.0F);
    }

    static void swing(ServerWorld w, Cabin c, boolean open) {
        boolean any = false;
        for (BlockPos d : c.doors) {
            BlockState st = w.getBlockState(d);
            if (door(st) && st.get(Furniture.OPEN) != open) {
                w.setBlockState(d, st.with(Furniture.OPEN, open), Block.NOTIFY_ALL);
                any = true;
            }
        }
        if (any) {
            sound(w, c, HotelSounds.LIFT_DOORS, 0.7F);
        }
    }

    /** The hands over all of its doors go from the one floor to the other. */
    private static void dials(Ride r, float k) {
        int n = Math.max(1, r.shaft.size() - 1), a = r.shaft.indexOf(r.from), b = r.shaft.indexOf(r.to);
        int at = Math.round((a + (b - a) * k) * 1000.0F / n);
        for (Cabin c : r.shaft) {
            for (BlockPos d : c.doors) {
                for (BlockPos p : BlockPos.iterate(d.add(-2, 1, -2), d.add(2, 3, 2))) {
                    if (r.world.getBlockEntity(p) instanceof Fittings.Face f && r.world.getBlockState(p).isOf(HotelBlocks.LIFT_DIAL) && (f.data.length != 1 || f.data[0] != at)) {
                        f.set(at);
                    }
                }
            }
        }
    }
}
