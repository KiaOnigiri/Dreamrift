package com.windykindy49.dreamrift.hotel;

import com.windykindy49.dreamrift.hotel.block.Fittings;
import com.windykindy49.dreamrift.hotel.block.Upper;
import com.windykindy49.dreamrift.hotel.entity.MatronEntity;
import com.windykindy49.dreamrift.hotel.entity.NeighbourEntity;
import com.windykindy49.dreamrift.hotel.entity.OversleeperEntity;
import com.windykindy49.dreamrift.hotel.entity.ReflectionEntity;
import com.windykindy49.dreamrift.hotel.room.Flooded;
import com.windykindy49.dreamrift.hotel.room.Garden;
import com.windykindy49.dreamrift.hotel.room.Linen;
import com.windykindy49.dreamrift.hotel.room.OwnRoom;
import com.windykindy49.dreamrift.hotel.room.Staff;
import com.windykindy49.dreamrift.hotel.room.Upside;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** How the bot gets through the rooms above the twentieth number, each by its rule, and what it does when somebody of the staff looks in. */
final class HotelWays {
    private HotelWays() {
    }

    /** Lays down the steps through a room of one of these kinds. Returns false if it is none of them. */
    static boolean solve(HotelBot b, Room r) {
        switch (r.plan.kind) {
            case "breathing" -> breathing(b, r);
            case "mirror" -> mirror(b, r);
            case "ward" -> ward(b, r);
            case "downpour" -> downpour(b, r);
            case "sleepers", "lesson_oversleeper" -> {
                softly(b);
                b.key(r);
                b.door(r, r.exit);
            }
            case "flip" -> flip(b, r);
            case "painting" -> painting(b, r);
            case "knocking" -> knocking(b, r);
            case "door_tree" -> tree(b, r);
            case "giant" -> giant(b, r);
            case "own" -> own(b, r);
            default -> {
                return false;
            }
        }
        return true;
    }

    private static void softly(HotelBot b) {
        b.now("softly", () -> {
            b.p.setSneaking(true);
            b.speed = HotelBot.TIPTOE;
        });
    }

    // ------------------------------------------------------------------------------------------------ when somebody looks in

    /** Whether something of the staff needs the bot's whole attention in this tick: then it does nothing else. */
    static boolean minds(HotelBot b) {
        Room r = b.room();
        if (r == null || r.lane == null || b.lodger().crossing()) {
            return false;
        }
        if (com.windykindy49.dreamrift.hotel.wing.WingOpen.still(r)) {
            return true;
        }
        ServerWorld w = b.p.getServerWorld();
        if (!r.plan.kind.equals("ward") && !r.plan.kind.equals("lights_out")) {
            boolean she = !w.getEntitiesByClass(MatronEntity.class, r.space().expand(3.0), e -> e.isAlive()).isEmpty();
            if (she || Staff.coming(r).equals("matron")) {
                b.minded++;
                if (!b.lodger().lies() && (b.bed == null || !b.bed.room.equals(r))) {
                    b.bed = bed(b, r);
                }
                if (b.lodger().lies() || b.bed == null || b.bed.beside == null) {
                    return true;
                }
                if (b.step(b.bed.beside) != 0) {
                    b.use(b.bed.pos);
                }
                return true;
            }
            if (b.lodger().lies() && b.minded > 0) {
                b.p.stopRiding();
                b.bed = null;
                b.minded = 0;
                b.gather();
                return true;
            }
        }
        // whoever sleeps here goes on sleeping (in the ward nothing wakes them, and there is no time to lose)
        boolean asleep = !r.plan.kind.equals("ward") && !w.getEntitiesByClass(OversleeperEntity.class, r.space(), e -> e.isAlive() && e.isAsleep()).isEmpty();
        if (asleep && !b.p.isSneaking()) {
            b.p.setSneaking(true);
            b.speed = HotelBot.TIPTOE;
        }
        for (NeighbourEntity n : w.getEntitiesByClass(NeighbourEntity.class, r.space().expand(1.0), e -> e.isAlive())) {
            if (n.state() == NeighbourEntity.LISTENS && n.answers() < n.count() && b.p.age % 7 == 0) {
                b.strike(n.wall());
            }
        }
        return false;
    }

    /** A bed to lie down in, and where one stands to do so. */
    record Bed(Room room, BlockPos pos, Vec3d beside) {
    }

    static Bed bed(HotelBot b, Room r) {
        ServerWorld w = b.p.getServerWorld();
        List<BlockPos> all = new ArrayList<>();
        for (BlockPos p : BlockPos.iterate(r.at, r.at.add(r.plan.sx - 1, r.plan.sy - 1, r.plan.sz - 1))) {
            if (w.getBlockState(p).isOf(HotelBlocks.BED) || w.getBlockState(p).isOf(HotelBlocks.BATH)) {
                all.add(p.toImmutable());
            }
        }
        all.sort(Comparator.comparingDouble(p -> p.getSquaredDistance(b.p.getPos())));
        for (BlockPos p : all) {
            Vec3d v = HotelBot.beside(w, b.p.getPos(), p);
            if (v != null && v.squaredDistanceTo(p.toCenterPos()) < 9.0) {
                return new Bed(r, p, v);
            }
        }
        b.trouble.add("no bed to lie down in when the keys are heard in " + r);
        return new Bed(r, b.p.getBlockPos(), null);
    }

    // ------------------------------------------------------------------------------------------------ the linen floor

    /** From niche to niche, whenever the walls stand back. */
    private static void breathing(HotelBot b, Room r) {
        Linen.Breathing kind = (Linen.Breathing)r.kind;
        List<Vec3d> stops = new ArrayList<>();
        r.spots("niche").stream().sorted(Comparator.comparingInt(p -> p.pos().getZ())).forEach(p -> stops.add(p.floor().add(0.0, 0.0, 1.0)));
        stops.add(Vec3d.ofBottomCenter(r.exit.pos.offset(r.exit.facing.getOpposite())));
        for (int i = 0; i < stops.size(); i++) {
            Vec3d to = stops.get(i);
            boolean[] in = {i == 0};
            b.then("waits till the walls have stood back", 300, () -> {
                in[0] |= kind.in() > 0.6;
                return in[0] && kind.in() < 0.06;
            });
            b.go("to the next niche", 200, () -> to);
        }
        b.door(r, r.exit);
    }

    /** Leads one's reflection to its table. */
    private static void mirror(HotelBot b, Room r) {
        Linen.Mirror kind = (Linen.Mirror)r.kind;
        List<Vec3d> steps = new ArrayList<>();
        Vec3d[] from = new Vec3d[1];
        b.now("sees where the same steps could be made", () -> {
            ServerWorld w = b.p.getServerWorld();
            Vec3d home = r.spot("other").floor();
            Vec3d table = HotelBot.beside(w, home, r.spot("key").pos().down());
            List<Vec3d> way = table == null ? null : HotelBot.path(w, home, table);
            if (way == null) {
                b.trouble.add("the reflection cannot get to its table");
                return;
            }
            steps.addAll(way);
            double best = 1.0E9;
            for (int x = 1; x < 8; x++) {
                for (int z = 1; z < r.plan.sz - 1; z++) {
                    Vec3d s = new Vec3d(r.at.getX() + x + 0.5, home.y, r.at.getZ() + z + 0.5);
                    if (!HotelBot.free(w, s.x, s.y, s.z) || !clear(w, s, home, way)) {
                        continue;
                    }
                    double d = s.squaredDistanceTo(b.p.getPos());
                    if (d < best && HotelBot.path(w, b.p.getPos(), s) != null) {
                        best = d;
                        from[0] = s;
                    }
                }
            }
            if (from[0] == null) {
                b.trouble.add("there is nowhere on this side to make the steps from that lead it to the table");
            }
        });
        b.go("there", 400, () -> from[0] == null ? b.p.getPos() : from[0]);
        b.then("looks away till it has gone home", 200, () -> {
            b.turn(90.0F);
            return b.ticks() > Linen.PATIENCE + 3 && kind.other().getPos().distanceTo(r.spot("other").floor()) < 0.4;
        });
        int[] at = {0};
        b.then("leads it to the table", 400, () -> {
            ReflectionEntity o = kind.other();
            if (!o.held().isEmpty() || from[0] == null) {
                return true;
            }
            b.look(o.getPos().add(0.0, 1.1, 0.0));
            if (b.ticks() < 5 || at[0] >= steps.size()) {
                return false;
            }
            Vec3d home = r.spot("other").floor(), g = steps.get(at[0]), to = new Vec3d(from[0].x - (g.x - home.x), b.p.getY(), from[0].z + g.z - home.z), d = to.subtract(b.p.getPos());
            if (d.horizontalLength() <= HotelBot.WALK) {
                at[0]++;
            }
            Vec3d q = d.horizontalLength() <= HotelBot.WALK ? to : b.p.getPos().add(d.normalize().multiply(HotelBot.WALK));
            b.moveTo(q, b.p.getYaw(), b.p.getPitch());
            b.look(o.getPos().add(0.0, 1.1, 0.0));
            return false;
        });
        b.then("is handed the key", 500, () -> {
            for (net.minecraft.entity.ItemEntity e : b.p.getWorld().getEntitiesByClass(net.minecraft.entity.ItemEntity.class, r.space(), x -> x.getStack().isOf(HotelItems.KEY) && x.getX() < r.spot("glass").pos().getX() && x.isOnGround())) {
                if (b.step(e.getPos()) != 0) {
                    b.gather();
                }
            }
            return b.count(HotelItems.KEY) > 0;
        });
        b.door(r, r.exit);
    }

    /** Whether the steps of this way, left for right, can be made from here. */
    private static boolean clear(ServerWorld w, Vec3d s, Vec3d home, List<Vec3d> way) {
        Vec3d was = s;
        for (Vec3d g : way) {
            Vec3d to = new Vec3d(s.x - (g.x - home.x), s.y, s.z + g.z - home.z);
            for (int k = 1; k <= 6; k++) {
                Vec3d q = was.lerp(to, k / 6.0);
                if (!HotelBot.free(w, q.x, q.y, q.z) || HotelBot.free(w, q.x, q.y - 0.3, q.z)) {
                    return false;
                }
            }
            was = to;
        }
        return true;
    }

    /** Into the free bed, and lies there till the round is over. */
    private static void ward(HotelBot b, Room r) {
        Linen.Ward kind = (Linen.Ward)r.kind;
        b.go("to the free bed", 500, () -> HotelBot.beside(b.p.getServerWorld(), b.p.getPos(), kind.free().get(0)));
        b.now("lies down", () -> b.use(kind.free().get(0)));
        b.then("lies still till she has made her round", 2400, () -> {
            if (!b.lodger().lies() && !kind.over()) {
                b.trouble.add("one does not lie in the ward");
                return true;
            }
            return kind.over();
        });
        b.now("gets up", () -> {
            b.p.stopRiding();
            b.gather();
        });
        b.door(r, r.exit);
    }

    // ------------------------------------------------------------------------------------------------ the flooded floor

    /** From drop to drop to the clock, winds it, and from drop to drop to the door. */
    private static void downpour(HotelBot b, Room r) {
        Flooded.Downpour kind = (Flooded.Downpour)r.kind;
        Room.Place clock = r.spot("clock");
        leaps(b, r, "drop_a", () -> near(b, clock.pos(), 2));
        b.go("to the clock", 200, () -> HotelBot.beside(b.p.getServerWorld(), b.p.getPos(), clock.pos()));
        b.now("winds it", () -> b.use(clock.pos()));
        b.then("waits till the rain stands again", Flooded.GOES + 60, () -> kind.second() && !kind.running());
        leaps(b, r, "drop_b", () -> Vec3d.ofBottomCenter(r.exit.pos.offset(r.exit.facing.getOpposite())));
        b.door(r, r.exit);
    }

    /** Leaps along a row of drops, and from the last of them to the ground beyond: each leap has to be one that a player can make. */
    private static void leaps(HotelBot b, Room r, String row, Supplier<Vec3d> beyond) {
        List<Room.Place> drops = r.spots(row);
        b.go("to the edge", 300, () -> {
            Vec3d first = Vec3d.ofBottomCenter(drops.get(0).pos().up()), best = null;
            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -3; dz <= 3; dz++) {
                    for (int dy = -2; dy <= 1; dy++) {
                        BlockPos c = drops.get(0).pos().up().add(dx, dy, dz);
                        double y = HotelBot.stand(b.p.getWorld(), c);
                        Vec3d v = new Vec3d(c.getX() + 0.5, y, c.getZ() + 0.5);
                        if (!Double.isNaN(y) && !b.p.getWorld().getBlockState(c.down()).isOf(HotelBlocks.DROP) && (best == null || v.squaredDistanceTo(first) < best.squaredDistanceTo(first))
                            && HotelBot.path(b.p.getServerWorld(), b.p.getPos(), v) != null) {
                            best = v;
                        }
                    }
                }
            }
            return best;
        });
        for (int i = 0; i <= drops.size(); i++) {
            final int n = i;
            Vec3d[] a = new Vec3d[2];
            b.then("leaps to the drop " + (n + 1) + " of " + row, 14, () -> {
                if (a[0] == null) {
                    a[0] = b.p.getPos();
                    if (n < drops.size()) {
                        BlockPos c = drops.get(n).pos();
                        BlockState st = b.p.getWorld().getBlockState(c);
                        if (!st.isOf(HotelBlocks.DROP)) {
                            b.trouble.add("no drop hangs at " + c.subtract(r.at));
                        }
                        a[1] = new Vec3d(c.getX() + 0.5, c.getY() + (st.isAir() ? 1.0 : st.getCollisionShape(b.p.getWorld(), c).getMax(Direction.Axis.Y)), c.getZ() + 0.5);
                    } else {
                        a[1] = land(b, beyond.get());
                    }
                    if (a[1] == null) {
                        b.trouble.add("there is no ground beyond the last drop of " + row);
                        return true;
                    }
                    double wide = a[1].subtract(a[0]).horizontalLength() - 0.6, up = a[1].y - a[0].y;
                    if (wide > 3.4 || up > 1.2 || up > 0.3 && wide > 2.9) {
                        b.trouble.add("too wide a leap from " + a[0].subtract(Vec3d.of(r.at)) + " to " + a[1].subtract(Vec3d.of(r.at)));
                    }
                }
                double k = Math.min(1.0, b.ticks() / 10.0);
                Vec3d q = a[0].lerp(a[1], k);
                b.moveTo(new Vec3d(q.x, q.y + Math.sin(k * Math.PI) * 0.9, q.z), b.p.getYaw(), 0.0F);
                return k >= 1.0;
            });
        }
    }

    /** The nearest cell to a block that one can stand in. */
    private static Vec3d near(HotelBot b, BlockPos to, int far) {
        Vec3d best = null;
        for (BlockPos c : BlockPos.iterate(to.add(-far, -far, -far), to.add(far, 0, far))) {
            double y = HotelBot.stand(b.p.getWorld(), c.toImmutable());
            Vec3d v = new Vec3d(c.getX() + 0.5, y, c.getZ() + 0.5);
            if (!Double.isNaN(y) && (best == null || v.squaredDistanceTo(to.toCenterPos()) < best.squaredDistanceTo(to.toCenterPos()))) {
                best = v;
            }
        }
        return best;
    }

    /**
     * To something that hangs in the water under the ceiling: along the floor to beneath it, up with a leap till one's head is in the water, and on swimming. Where one gets to is a place beside it.
     * Returns null if the water cannot be reached from the floor there.
     */
    static Vec3d[] dive(HotelBot b, BlockPos to) {
        ServerWorld w = b.p.getServerWorld();
        Vec3d[] best = null;
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                for (int dy = -2; dy <= 0; dy++) {
                    BlockPos c = to.add(dx, dy, dz);
                    Vec3d v = Vec3d.ofBottomCenter(c);
                    if (dx == 0 && dz == 0 || !HotelBot.free(w, v.x, v.y, v.z)) {
                        continue;
                    }
                    BlockPos q = c;
                    while (q.getY() > to.getY() - 12 && HotelBot.free(w, v.x, q.getY() - 1.0, v.z)) {
                        q = q.down();
                    }
                    Vec3d floor = Vec3d.ofBottomCenter(q);
                    // (a leap takes the head to three blocks and a bit over the floor)
                    boolean wet = w.getFluidState(q.up(3)).isIn(FluidTags.WATER) || w.getFluidState(q.up(2)).isIn(FluidTags.WATER) || w.getFluidState(q.up()).isIn(FluidTags.WATER);
                    if (wet && (best == null || floor.squaredDistanceTo(b.p.getPos()) < best[0].squaredDistanceTo(b.p.getPos())) && HotelBot.path(w, b.p.getPos(), floor) != null) {
                        best = new Vec3d[]{floor, v};
                    }
                }
            }
        }
        return best;
    }

    /** A way through a room that is half full of water, for whoever finds none on foot: along the floor, up with a leap to where the water begins, on in it, and down again. Null if there is none. */
    static List<Vec3d> swim(ServerWorld w, Vec3d from, Vec3d to) {
        BlockPos a = BlockPos.ofFloored(from.x, from.y + 0.01, from.z), b = BlockPos.ofFloored(to.x, to.y + 0.01, to.z);
        Map<BlockPos, BlockPos> back = new HashMap<>();
        Deque<BlockPos> open = new ArrayDeque<>();
        open.add(a);
        back.put(a, a);
        while (!open.isEmpty() && back.size() < 40000) {
            BlockPos c = open.poll();
            if (c.equals(b)) {
                List<Vec3d> out = new ArrayList<>();
                for (BlockPos q = c; !q.equals(a); q = back.get(q)) {
                    out.add(at(w, q));
                }
                java.util.Collections.reverse(out);
                return out;
            }
            List<BlockPos> next = new ArrayList<>(List.of(c.down()));
            boolean wet = wet(w, c) || wet(w, c.up()), ground = !Double.isNaN(HotelBot.stand(w, c));
            if (wet || ground) {
                for (Direction d : Direction.Type.HORIZONTAL) {
                    next.add(c.offset(d));
                }
            }
            if (wet) {
                next.add(c.up());
            } else if (ground && at(w, c.up()) != null && (wet(w, c.up(3)) || wet(w, c.up(2)))) {
                // (a leap takes the head to three blocks and a bit over the floor, and the water does the rest)
                next.add(c.up(2));
            }
            Vec3d p = at(w, c);
            for (BlockPos n : next) {
                Vec3d q = back.containsKey(n) ? null : at(w, n);
                if (q == null || p == null || !open(w, p, q)) {
                    continue;
                }
                back.put(n, c);
                open.add(n);
            }
        }
        return null;
    }

    private static boolean wet(ServerWorld w, BlockPos p) {
        return w.getFluidState(p).isIn(FluidTags.WATER);
    }

    /** Where in a cell a body is that stands, swims or falls there; null if there is no room for it. */
    private static Vec3d at(ServerWorld w, BlockPos c) {
        double y = HotelBot.free(w, c.getX() + 0.5, c.getY(), c.getZ() + 0.5) ? c.getY() : HotelBot.stand(w, c);
        return Double.isNaN(y) ? null : new Vec3d(c.getX() + 0.5, y, c.getZ() + 0.5);
    }

    private static boolean open(ServerWorld w, Vec3d a, Vec3d b) {
        for (int k = 0; k <= 4; k++) {
            Vec3d q = a.lerp(b, k / 4.0);
            if (!HotelBot.free(w, q.x, Math.max(q.y, Math.abs(a.y - b.y) < 0.6 ? Math.max(a.y, b.y) : q.y), q.z)) {
                return false;
            }
        }
        return true;
    }

    /** The nearest ground to where one hangs that has a way to there. */
    private static Vec3d land(HotelBot b, Vec3d to) {
        ServerWorld w = b.p.getServerWorld();
        Vec3d best = null;
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                for (int dy = -3; dy <= 2; dy++) {
                    BlockPos c = b.p.getBlockPos().add(dx, dy, dz);
                    double y = HotelBot.stand(w, c);
                    Vec3d v = new Vec3d(c.getX() + 0.5, y, c.getZ() + 0.5);
                    if (!Double.isNaN(y) && !w.getBlockState(c.down()).isOf(HotelBlocks.DROP) && (best == null || v.squaredDistanceTo(b.p.getPos()) < best.squaredDistanceTo(b.p.getPos())) && HotelBot.path(w, v, to) != null) {
                        best = v;
                    }
                }
            }
        }
        return best;
    }

    // ------------------------------------------------------------------------------------------------ the floor upside down

    /** Along the carpet, and up the wall with it. */
    private static void flip(HotelBot b, Room r) {
        Upside.Flip kind = (Upside.Flip)r.kind;
        b.then("goes where the carpet goes", 900, () -> {
            if (kind.times() > 0) {
                return true;
            }
            BlockPos foot = null;
            for (BlockPos p : BlockPos.iterate(r.at, r.at.add(r.plan.sx - 1, r.plan.sy / 2, r.plan.sz - 1))) {
                BlockState st = b.p.getWorld().getBlockState(p);
                if (st.getBlock() instanceof Upper.Climbing && st.get(Upper.Climbing.BEND) == Upper.Climbing.Bend.FOOT && (foot == null || p.getSquaredDistance(b.p.getPos()) < foot.getSquaredDistance(b.p.getPos()))) {
                    foot = p.toImmutable();
                }
            }
            if (foot == null) {
                b.trouble.add("the carpet goes up no wall");
                return true;
            }
            Vec3d at = Vec3d.ofBottomCenter(foot);
            int k = b.step(at);
            if (k < 0) {
                b.trouble.add("no way to where the carpet goes up the wall");
                return true;
            }
            if (k == 1) {
                Direction wall = b.p.getWorld().getBlockState(foot).get(Upper.Climbing.FACING);
                b.moveTo(at.add(wall.getOffsetX() * 0.17, 0.0, wall.getOffsetZ() * 0.17), wall.asRotation(), 0.0F);
            }
            return false;
        });
        b.rest(2);
        b.door(r, r.exit);
    }

    /** Into the picture, and along the painted corridor without standing still. */
    private static void painting(HotelBot b, Room r) {
        Room.Place canvas = r.spot("canvas"), back = r.spot("back");
        b.go("up to the picture", 600, () -> Vec3d.ofBottomCenter(canvas.pos().north()));
        b.then("into it", 40, () -> {
            if (b.p.getZ() > back.pos().getZ() - 0.8) {
                return true;
            }
            b.moveTo(b.p.getPos().add(0.0, 0.0, 0.14), 0.0F, 0.0F);
            return false;
        });
        b.door(r, r.exit);
    }

    /** Answers whoever is behind the wall till he breaks a way out. */
    private static void knocking(HotelBot b, Room r) {
        Upside.Knocking kind = (Upside.Knocking)r.kind;
        b.then("answers him", 5000, () -> {
            NeighbourEntity n = kind.now();
            if (n != null && n.state() == NeighbourEntity.GIVES && !n.gift().isEmpty()) {
                b.touch(n);
            }
            return kind.out();
        });
        b.door(r, r.exit);
    }

    // ------------------------------------------------------------------------------------------------ the winter garden

    /** The nearest place beside this water from which nothing stands between it and the eye. */
    private static Vec3d before(HotelBot b, ServerWorld w, BlockPos water) {
        Vec3d best = null, from = b.p.getPos(), at = Vec3d.ofCenter(water).add(0.0, 0.3, 0.0);
        for (BlockPos c : BlockPos.iterate(water.add(-2, -1, -2), water.add(2, 2, 2))) {
            double y = HotelBot.stand(w, c);
            Vec3d v = new Vec3d(c.getX() + 0.5, y, c.getZ() + 0.5);
            if (Double.isNaN(y) || c.getX() == water.getX() && c.getZ() == water.getZ() || best != null && best.squaredDistanceTo(from) <= v.squaredDistanceTo(from)) {
                continue;
            }
            // (a look that goes just between two cells is let through by the one and not by the other: it has to hold a little to every side as well)
            boolean seen = true;
            for (double[] off : new double[][]{{0.0, 0.0}, {0.14, 0.06}, {-0.14, -0.06}, {0.06, -0.14}, {-0.06, 0.14}}) {
                seen &= w.raycast(new net.minecraft.world.RaycastContext(v.add(0.0, 1.62, 0.0), at.add(off[0], 0.0, off[1]), net.minecraft.world.RaycastContext.ShapeType.OUTLINE, net.minecraft.world.RaycastContext.FluidHandling.SOURCE_ONLY, b.p)).getBlockPos().equals(water);
            }
            if (seen && HotelBot.path(w, from, v) != null) {
                best = v;
            }
        }
        return best != null ? best : HotelBot.beside(w, from, water.up());
    }

    /** Waters the one that comes out right, as often as it needs, and hangs it. */
    private static void tree(HotelBot b, Room r) {
        Garden.DoorTree kind = (Garden.DoorTree)r.kind;
        Garden.DoorTree.Fruit[] right = new Garden.DoorTree.Fruit[1];
        Vec3d[] goal = new Vec3d[1];
        boolean[] filling = new boolean[1];
        b.now("reckons", () -> {
            for (Garden.DoorTree.Fruit f : kind.fruits()) {
                if ((kind.want() - f.first) % f.by == 0) {
                    right[0] = f;
                }
            }
            if (right[0] == null) {
                b.trouble.add("no door on the tree comes out at " + kind.want());
            }
        });
        b.go("to the can", 400, () -> HotelBot.beside(b.p.getServerWorld(), b.p.getPos(), r.spot("can").pos()));
        b.now("takes it", b::gather);
        b.then("waters the door till it is ripe", 2400, () -> {
            if (right[0] == null || right[0].ripe) {
                return true;
            }
            if (!b.p.getMainHandStack().isOf(HotelItems.CAN) && HotelTests.take(b, HotelItems.CAN).isEmpty()) {
                b.trouble.add("there is no can");
                return true;
            }
            ServerWorld w = b.p.getServerWorld();
            boolean dry = Things.Can.water(b.p.getMainHandStack()) == 0;
            BlockPos to = dry ? water(w, r).up() : right[0].pos.down(4);
            if (goal[0] == null || filling[0] != dry) {
                // (from the tree to the water and back: each time it is another way)
                goal[0] = dry ? before(b, w, to.down()) : HotelBot.beside(w, b.p.getPos(), to);
                filling[0] = dry;
                b.elsewhere();
            }
            if (goal[0] == null || b.step(goal[0]) == 0) {
                return false;
            }
            if (dry) {
                b.look(Vec3d.ofCenter(to.down()).add(0.0, 0.3, 0.0));
                b.p.interactionManager.interactItem(b.p, w, b.p.getMainHandStack(), Hand.MAIN_HAND);
                if (Things.Can.water(b.p.getMainHandStack()) == 0 && b.ticks() % 100 == 99) {
                    b.trouble.add("the can does not fill at " + to.subtract(r.at));
                }
            } else if (b.ticks() % 24 == 0) {
                b.use(right[0].pos);
            }
            return false;
        });
        b.then("picks it up", 200, () -> {
            BlockPos under = right[0].pos;
            Vec3d v = new Vec3d(under.getX() + 0.5, r.entrance().getY(), under.getZ() + 0.5);
            b.step(v);
            b.gather();
            ItemStack s = ripe(b);
            if (!s.isEmpty()) {
                HotelTests.hold(b, s);
                return true;
            }
            return false;
        });
        b.go("to the empty doorway", 600, () -> Vec3d.ofBottomCenter(r.exit.pos.offset(r.exit.facing.getOpposite())));
        b.now("hangs it", () -> b.use(r.exit.pos.up()));
        b.rest(4);
        b.door(r, r.exit);
    }

    private static ItemStack ripe(HotelBot b) {
        for (int i = 0; i < b.p.getInventory().size(); i++) {
            ItemStack s = b.p.getInventory().getStack(i);
            if (s.hasNbt() && s.getNbt().getBoolean("Ripe")) {
                b.p.getInventory().setStack(i, ItemStack.EMPTY);
                return s;
            }
        }
        return ItemStack.EMPTY;
    }

    private static BlockPos water(ServerWorld w, Room r) {
        for (BlockPos p : BlockPos.iterate(r.at, r.at.add(r.plan.sx - 1, 3, r.plan.sz - 1))) {
            if (w.getFluidState(p).isIn(FluidTags.WATER)) {
                return p.toImmutable();
            }
        }
        return null;
    }

    /** Under the bed, on tiptoe, and round the boards that creak. */
    private static void giant(HotelBot b, Room r) {
        softly(b);
        Set<BlockPos> not = new HashSet<>();
        r.spots("creaks").forEach(p -> not.add(p.pos().up()));
        b.now("sees the boards", () -> b.avoid = not);
        b.go("under the bed to the door", 3000, () -> Vec3d.ofBottomCenter(r.exit.pos.offset(r.exit.facing.getOpposite())));
        b.now("is there", () -> b.avoid = Set.of());
        b.door(r, r.exit);
    }

    /** Home, to the thing that is wrong there, and out by the door that comes for it. */
    private static void own(HotelBot b, Room r) {
        OwnRoom kind = (OwnRoom)r.kind;
        b.then("waits till the house has copied it", 600, kind::copied);
        b.go("to the curtain", 300, () -> new Vec3d(r.at.getX() + r.plan.sx / 2 + 0.5, r.entrance().getY(), r.at.getZ() + 2.5));
        b.then("through it", 60, () -> {
            // (while the cloth is before one's eyes one does nothing: this goes on behind it)
            if (b.p.getZ() > r.at.getZ() + 5.0) {
                return true;
            }
            b.moveTo(b.p.getPos().add(0.0, 0.0, 0.12), 0.0F, 0.0F);
            return false;
        });
        b.then("is at home", 100, () -> b.lodger().crossing == null);
        b.then("finds what is wrong", 600, () -> {
            if (kind.way() != null || b.room() != r) {
                return true;
            }
            if (kind.odd() == null) {
                return false;
            }
            Vec3d v = near(b, kind.odd());
            if (v == null) {
                b.trouble.add("there is no way to what is wrong: " + b.p.getWorld().getBlockState(kind.odd()));
                return true;
            }
            if (b.step(v) != 0) {
                b.use(kind.odd());
            }
            return false;
        });
        b.then("out by the door", 400, () -> {
            if (b.room() != r || kind.way() == null || b.lodger().crossing != null) {
                return true;
            }
            RoomDoor d = kind.way();
            if (!d.open) {
                Vec3d v = near(b, d.pos);
                if ((v == null || b.step(v) != 0) && b.ticks() % 10 == 1) {
                    b.use(d.pos.up());
                }
                return false;
            }
            // (it may stand a step higher or lower than they do)
            Vec3d all = Vec3d.ofBottomCenter(d.pos).subtract(b.p.getPos()), to = all.multiply(1.0, all.horizontalLength() < 1.2 ? 1.0 : 0.0, 1.0);
            b.moveTo(b.p.getPos().add(to.length() > 0.12 ? to.normalize().multiply(0.12) : to), MathHelper.wrapDegrees(b.p.getYaw()), 0.0F);
            return false;
        });
        b.then("in the next room", 100, () -> b.lodger().crossing == null);
    }

    /** Somewhere to stand from where a block can be reached with the hand, beside it or under it. */
    static Vec3d near(HotelBot b, BlockPos to) {
        ServerWorld w = b.p.getServerWorld();
        Vec3d best = null;
        for (BlockPos c : BlockPos.iterate(to.add(-3, -5, -3), to.add(3, 1, 3))) {
            double y = HotelBot.stand(w, c.toImmutable());
            Vec3d v = new Vec3d(c.getX() + 0.5, y, c.getZ() + 0.5);
            if (!Double.isNaN(y) && v.add(0.0, 1.6, 0.0).distanceTo(to.toCenterPos()) < 4.2 && (best == null || v.squaredDistanceTo(b.p.getPos()) < best.squaredDistanceTo(b.p.getPos())) && HotelBot.path(w, b.p.getPos(), v) != null) {
                best = v;
            }
        }
        return best;
    }

    /** The clock of a room, for whoever wants to know what a block of it is. */
    static boolean numbered(ServerWorld w, BlockPos p, String number) {
        return w.getBlockEntity(p) instanceof Fittings.Numbered n && n.number.equals(number);
    }
}
