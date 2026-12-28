package com.windykindy49.dreamrift.hotel.room;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.windykindy49.dreamrift.core.Ground;
import com.windykindy49.dreamrift.hotel.Folds;
import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelBlocks;
import com.windykindy49.dreamrift.hotel.HotelEntities;
import com.windykindy49.dreamrift.hotel.HotelNet;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.RoomDoor;
import com.windykindy49.dreamrift.hotel.RoomKind;
import com.windykindy49.dreamrift.hotel.Stash;
import com.windykindy49.dreamrift.hotel.Trace;
import com.windykindy49.dreamrift.hotel.Tremble;
import com.windykindy49.dreamrift.hotel.block.Late;
import com.windykindy49.dreamrift.hotel.entity.EchoEntity;
import com.windykindy49.dreamrift.registry.ModParticles;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.JsonHelper;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * The floor of yesterday. Its rooms are those one went through the last night, dressed as they were, with the drawers standing open that one opened; and through them goes the one who opened them.
 * Among them are rooms that stand in two times at once, a door that takes two to open when one is alone, and a hall in which one goes to and fro five times over.
 */
public final class Yesterday {
    /** For how long before the one of yesterday comes the prints of their feet are to be seen, in ticks. */
    public static int AHEAD = 60;
    /** How near together two cords have to be pulled, in ticks. */
    public static int TOGETHER = 16;

    private Yesterday() {
    }

    // ------------------------------------------------------------------------------------------------ rooms of the night before

    /** The one who goes through a room as they did the night before. */
    private static final class Ghost {
        EchoEntity echo;
        double at;
        int rests = 40, printed = -1, foot = 1;
        UUID owner;
    }

    private static final Map<Room, Ghost> GHOSTS = new WeakHashMap<>();

    /** The room has just been laid: what was looked into last night stands open and is empty. */
    public static void settle(Room r) {
        if (r.past == null) {
            return;
        }
        if (r.past.length() < 2) {
            // a night of which nothing but the rooms is known: somebody went through here all the same, and looked into this and that
            List<Stash> all = new ArrayList<>(r.stashes.values());
            all.sort((a, b) -> a.pos.compareTo(b.pos));
            Collections.shuffle(all, r.random);
            List<Stash> some = all.subList(0, Math.min(all.size(), 1 + r.random.nextInt(2)));
            r.past.road(road(r, some), 3);
            for (Stash s : some) {
                r.past.opened.add(s.pos.subtract(r.at));
            }
        }
        for (BlockPos cell : r.past.opened) {
            Stash s = r.stashes.get(r.at.add(r.flip == r.past.flip ? cell.getX() : r.plan.sx - 1 - cell.getX(), cell.getY(), cell.getZ()));
            if (s != null) {
                s.emptied();
            }
        }
        GHOSTS.put(r, new Ghost());
    }

    /** Called every tick while somebody is in the room. */
    public static void tick(Room r) {
        Ghost g = r.past == null ? null : GHOSTS.get(r);
        if (g == null || r.past.length() < 2) {
            return;
        }
        if (g.rests > 0) {
            g.rests--;
            return;
        }
        Trace.Visit v = r.past;
        int n = v.length();
        if (g.owner == null) {
            List<Lodger> here = r.here();
            if (here.isEmpty()) {
                return;
            }
            g.owner = here.get(0).id;
        }
        double step = 1.0 / v.every();
        g.at += step;
        // where somebody stood about for long they are not waited for
        int i = (int)g.at;
        for (int skipped = 0; i + 1 < n && skipped < 200 && v.at(i).squaredDistanceTo(v.at(i + 1)) < 0.001 && i > 2 && v.at(i).squaredDistanceTo(v.at(i - 2)) < 0.001; skipped++) {
            g.at += 1.0;
            i++;
        }
        if (g.at >= n - 1) {
            if (g.echo != null) {
                g.echo.fade();
            }
            g.echo = null;
            g.at = 0.0;
            g.printed = -1;
            g.rests = 110;
            return;
        }
        Vec3d at = where(r, v, g.at);
        float yaw = yaw(r, v, i);
        if (g.echo == null || g.echo.isRemoved()) {
            g.echo = r.spawn(HotelEntities.ECHO, at, yaw).as(g.owner, EchoEntity.PAST);
        }
        Echoes.face(r, g.echo);
        g.echo.go(at, yaw, 0.0F, v.sneaks(i) ? Trace.SNEAKS : 0);
        Vec3d before = where(r, v, g.at - step);
        double pace = at.subtract(before).horizontalLength();
        if (pace > 0.03 && r.age % 7 == 0) {
            r.sound(at, HotelSounds.ECHO_STEPS, SoundCategory.HOSTILE, 0.45F, 0.94F);
        }
        prints(r, v, g);
        meets(r, at, ItemStack.EMPTY, g.echo);
    }

    /** The prints of the feet that have yet to come by. */
    private static void prints(Room r, Trace.Visit v, Ghost g) {
        int to = (int)(g.at + AHEAD / (double)v.every());
        Vec3d last = where(r, v, Math.max(0, g.printed));
        for (int i = Math.max(g.printed + 1, (int)g.at); i <= Math.min(to, v.length() - 1); i++) {
            Vec3d at = where(r, v, i);
            Vec3d d = at.subtract(last);
            if (g.printed < 0 || d.horizontalLengthSquared() > 0.52) {
                g.printed = i;
                g.foot = -g.foot;
                float yaw = d.horizontalLengthSquared() < 1.0E-4 ? yaw(r, v, i) : (float)(MathHelper.atan2(d.z, d.x) * 180.0 / Math.PI) - 90.0F;
                Echoes.print(r.world(), at, yaw, g.foot, Math.max(4, (int)((i - g.at) * v.every())), true);
                last = at;
            }
        }
    }

    private static Vec3d where(Room r, Trace.Visit v, double at) {
        int i = Math.max(0, (int)at);
        Vec3d p = v.at(i).lerp(v.at(i + 1), MathHelper.clamp(at - i, 0.0, 1.0));
        double x = r.flip == v.flip ? p.x : r.plan.sx - p.x;
        return new Vec3d(r.at.getX() + x, r.at.getY() + p.y, r.at.getZ() + p.z);
    }

    private static float yaw(Room r, Trace.Visit v, int i) {
        return r.flip == v.flip ? v.yaw(i) : -v.yaw(i);
    }

    /** Whoever runs into one of those who go about here is struck. Whoever stands still is gone through, and feels it. */
    static boolean meets(Room r, Vec3d at, ItemStack with, EchoEntity echo) {
        for (Lodger l : r.here()) {
            ServerPlayerEntity p = l.player();
            double dx = p.getX() - at.x, dz = p.getZ() - at.z;
            if (l.crossing() || dx * dx + dz * dz > Echoes.REACH * Echoes.REACH || Math.abs(p.getY() - at.y) > 1.5 || r.stay.ticks - l.brushed < 40) {
                continue;
            }
            l.brushed = r.stay.ticks;
            if (l.still >= Echoes.STANDS || p.hasVehicle()) {
                p.playSound(HotelSounds.ECHO_RETURNS, SoundCategory.HOSTILE, 0.6F, 1.2F);
                Tremble.fright(l, 4.0F);
                continue;
            }
            echo.strike();
            Echoes.strike(l, p, at, with.isEmpty() ? p.getMainHandStack() : with, !l.guest().met("echo"));
            Staff.met(p, "echo");
            return true;
        }
        return false;
    }

    // ------------------------------------------------------------------------------------------------ a road through a room

    /** Whether one goes through this spot: there is nothing, or a carpet, or a strip along the foot of the wall. */
    private static boolean open(ServerWorld w, BlockPos p) {
        return Ground.open(w, p) || Stash.thing(w.getBlockState(p)) instanceof com.windykindy49.dreamrift.hotel.block.Furniture.Trim;
    }

    private static boolean free(ServerWorld w, BlockPos p) {
        return open(w, p) && open(w, p.up()) && !open(w, p.down());
    }

    /** How thick a carpet lies there. */
    private static double laid(ServerWorld w, BlockPos p) {
        return Ground.open(w, p) ? Ground.over(w, p) : 0.0;
    }

    /** The way somebody would take from the door by these things to the way out: points a dot apart, from the corner of the room. */
    static List<Vec3d> road(Room r, List<Stash> by) {
        List<BlockPos> goals = new ArrayList<>();
        for (Stash s : by) {
            for (Direction d : Direction.Type.HORIZONTAL) {
                if (r.within(s.pos.offset(d)) && free(r.world(), s.pos.offset(d))) {
                    goals.add(s.pos.offset(d));
                    break;
                }
            }
        }
        if (r.exit != null) {
            goals.add(r.exit.pos.offset(r.exit.facing.getOpposite()));
        }
        List<BlockPos> cells = new ArrayList<>();
        BlockPos at = r.entrance();
        cells.add(at);
        for (BlockPos goal : goals) {
            List<BlockPos> way = way(r, at, goal);
            if (way != null) {
                cells.addAll(way.subList(1, way.size()));
                at = goal;
            }
        }
        // corners are cut a little, as one does
        List<Vec3d> soft = new ArrayList<>();
        for (int i = 0; i < cells.size(); i++) {
            Vec3d sum = Vec3d.ZERO;
            int n = 0;
            for (int j = Math.max(0, i - 1); j <= Math.min(cells.size() - 1, i + 1); j++, n++) {
                sum = sum.add(Vec3d.ofBottomCenter(cells.get(j)));
            }
            Vec3d q = sum.multiply(1.0 / n);
            soft.add(new Vec3d(q.x - r.at.getX(), cells.get(i).getY() + laid(r.world(), cells.get(i)) - r.at.getY(), q.z - r.at.getZ()));
        }
        List<Vec3d> out = new ArrayList<>();
        double left = 0.0;
        for (int i = 0; i + 1 < soft.size(); i++) {
            Vec3d a = soft.get(i), b = soft.get(i + 1);
            double l = a.distanceTo(b);
            while (left < l) {
                out.add(a.lerp(b, left / Math.max(1.0E-4, l)));
                left += 0.55;
            }
            left -= l;
        }
        if (!soft.isEmpty()) {
            out.add(soft.get(soft.size() - 1));
        }
        return out;
    }

    private static List<BlockPos> way(Room r, BlockPos from, BlockPos to) {
        Map<BlockPos, BlockPos> came = new HashMap<>();
        Deque<BlockPos> open = new ArrayDeque<>();
        open.add(from);
        came.put(from, from);
        while (!open.isEmpty() && came.size() < 4000) {
            BlockPos p = open.poll();
            if (p.equals(to)) {
                List<BlockPos> out = new ArrayList<>();
                for (BlockPos q = p; ; q = came.get(q)) {
                    out.add(0, q);
                    if (q.equals(from)) {
                        return out;
                    }
                }
            }
            for (Direction d : Direction.Type.HORIZONTAL) {
                for (int dy = 0; dy >= -1; dy = dy == 0 ? 1 : dy == 1 ? -1 : -2) {
                    BlockPos q = p.offset(d).up(dy);
                    if (!came.containsKey(q) && r.space().contains(q.toCenterPos()) && free(r.world(), q) && (dy < 1 || open(r.world(), p.up(2)))) {
                        came.put(q, p);
                        open.add(q);
                        break;
                    }
                }
            }
        }
        return null;
    }

    // ------------------------------------------------------------------------------------------------ two times

    /**
     * The same room stands here twice: as it was the evening before, and as it is now. What bars the way in the one is not there in the other. Whoever sets a clock on the wall goes over from one
     * into the other, on the spot.
     */
    public static final class TwoTimes extends RoomKind {
        private final Map<UUID, Integer> set = new HashMap<>();
        private int times;

        @Override
        protected boolean visited() {
            return false;
        }

        @Override
        protected void left(Lodger l) {
            if (l.player() != null && l.room != null && l.room.order > this.room.order) {
                Untrue.solved(l, "two_times");
            }
        }

        /** How far apart the two of them stand. */
        private int shift() {
            return JsonHelper.getInt(this.room.plan.args, "shift", 0);
        }

        /** Whether somebody is in the room as it was. */
        public boolean before(Vec3d at) {
            return at.x - this.room.at.getX() >= this.shift();
        }

        @Override
        protected boolean used(Lodger l, BlockPos pos, BlockState state, BlockHitResult hit, Hand hand) {
            if (!state.isOf(HotelBlocks.CLOCK)) {
                return false;
            }
            ServerPlayerEntity p = l.player();
            if (this.room.age - this.set.getOrDefault(l.id, -100) < 12) {
                return true;
            }
            this.set.put(l.id, this.room.age);
            double by = this.before(p.getPos()) ? -this.shift() : this.shift();
            Vec3d to = this.free(p, by);
            if (to == null) {
                this.room.sound(pos.toCenterPos(), HotelSounds.WRONG, SoundCategory.BLOCKS, 0.7F, 1.0F);
                return true;
            }
            HotelNet.time(p, by > 0.0);
            Folds.by(p, to.x - p.getX(), to.y - p.getY(), to.z - p.getZ());
            l.was = p.getPos();
            l.moved();
            this.times++;
            this.room.sound(p.getPos(), HotelSounds.CLOCK_WOUND, SoundCategory.BLOCKS, 1.0F, by > 0.0 ? 0.85F : 1.2F);
            p.getServerWorld().spawnParticles(ModParticles.SAND_CLOUD, p.getX(), p.getBodyY(0.5), p.getZ(), 8, 0.4, 0.6, 0.4, 0.01);
            return true;
        }

        /** Where they come out on the other side: where they stand, or beside it if something stands there in that time. */
        private Vec3d free(ServerPlayerEntity p, double by) {
            for (double r = 0.0; r <= 1.6; r += 0.4) {
                for (int i = 0; i < (r == 0.0 ? 1 : 8); i++) {
                    double a = i * Math.PI / 4.0, dx = Math.cos(a) * r, dz = Math.sin(a) * r;
                    for (int dy = 0; dy < 2; dy++) {
                        Box b = p.getBoundingBox().offset(by + dx, dy, dz).contract(0.01);
                        if (p.getWorld().isSpaceEmpty(b)) {
                            return p.getPos().add(by + dx, dy, dz);
                        }
                    }
                }
            }
            return null;
        }

        public int times() {
            return this.times;
        }
    }

    // ------------------------------------------------------------------------------------------------ two cords

    /** A door with two bells over it, and at the two ends of the room a cord for each. They have to be pulled at once. Whoever is alone has an echo. */
    public static final class Cords extends RoomKind {
        private final int[] pulled = {-1000, -1000};
        private final List<int[]> due = new ArrayList<>();
        private final List<UUID> whose = new ArrayList<>();
        private boolean open;

        @Override
        protected boolean visited() {
            return false;
        }

        @Override
        protected void entered(Lodger l, boolean first) {
            Echoes.follow(l);
        }

        @Override
        protected void left(Lodger l) {
            Echoes.leave(l);
            if (l.player() != null && l.room != null && l.room.order > this.room.order) {
                Staff.met(l.player(), "echo");
                Untrue.solved(l, "cords");
            }
        }

        @Override
        protected boolean opens(Lodger l, RoomDoor door) {
            if (!this.open) {
                door.rattle();
            }
            return this.open;
        }

        private int cord(BlockPos pos) {
            List<Room.Place> all = this.room.spots("cord");
            for (int i = 0; i < all.size(); i++) {
                if (all.get(i).pos().equals(pos) || all.get(i).pos().up().equals(pos)) {
                    return i;
                }
            }
            return -1;
        }

        @Override
        protected boolean used(Lodger l, BlockPos pos, BlockState state, BlockHitResult hit, Hand hand) {
            int i = this.cord(pos);
            if (i < 0) {
                return false;
            }
            if (this.room.age - this.pulled[i] > 8) {
                this.pull(i);
                this.due.add(new int[]{l.stay.ticks + Trace.DELAY, i});
                this.whose.add(l.id);
            }
            return true;
        }

        private void pull(int i) {
            Room.Place c = this.room.spots("cord").get(i);
            this.pulled[i] = this.room.age;
            Late.Cord.pull(this.room.world(), c.pos());
            this.room.sound(c.pos().toCenterPos(), HotelSounds.CORD, SoundCategory.BLOCKS, 1.0F, 1.0F);
            List<Room.Place> bells = this.room.spots("bell");
            if (i < bells.size()) {
                this.room.sound(bells.get(i).pos().toCenterPos(), HotelSounds.BELL, SoundCategory.BLOCKS, 0.9F, i == 0 ? 0.94F : 1.12F);
                this.room.light(bells.get(i).pos(), true);
            }
            if (!this.open && Math.abs(this.pulled[0] - this.pulled[1]) <= TOGETHER) {
                this.open = true;
                this.room.sound(this.room.exit.middle(), HotelSounds.RIGHT, SoundCategory.AMBIENT, 1.0F, 1.0F);
                this.room.exit.sound(HotelSounds.KEY_TURNS, 1.0F, 1.0F);
                this.room.exit.glow = true;
                this.room.exit.show();
                this.room.here().forEach(Echoes::leave);
                this.due.clear();
                this.whose.clear();
            }
        }

        @Override
        protected void tick() {
            List<Room.Place> bells = this.room.spots("bell");
            for (int i = 0; i < Math.min(2, bells.size()); i++) {
                if (!this.open && this.room.age - this.pulled[i] == TOGETHER) {
                    this.room.light(bells.get(i).pos(), false);
                }
            }
            for (int i = this.due.size() - 1; i >= 0; i--) {
                int[] d = this.due.get(i);
                if (this.room.stay.ticks < d[0]) {
                    continue;
                }
                Lodger l = this.room.stay.lodgers.get(this.whose.get(i));
                this.due.remove(i);
                this.whose.remove(i);
                // (whoever has taken themselves in again in the meantime has nobody who would pull it for them)
                if (l != null && l.echo != null && !l.echo.isRemoved() && l.echo.squaredDistanceTo(this.room.spots("cord").get(d[1]).pos().toCenterPos()) < 30.0) {
                    l.echo.strike();
                    this.pull(d[1]);
                    if (this.open) {
                        return;
                    }
                }
            }
        }

        public boolean isOpen() {
            return this.open;
        }
    }

    // ------------------------------------------------------------------------------------------------ the hall where one goes to and fro

    /** Five times oneself, each on a way of their own. Where they are going shines on the floor before they come. */
    public static final class EchoHall extends RoomKind {
        public static double PACE = 0.155;
        private final List<Walker> all = new ArrayList<>();

        private static final class Walker {
            final List<Vec3d> way = new ArrayList<>();
            double length, at, printed;
            int foot = 1;
            EchoEntity echo;

            Vec3d at(double d) {
                d = MathHelper.floorMod(d, this.length);
                for (int i = 0; i < this.way.size(); i++) {
                    Vec3d a = this.way.get(i), b = this.way.get((i + 1) % this.way.size());
                    double l = a.distanceTo(b);
                    if (d <= l) {
                        return a.lerp(b, d / Math.max(1.0E-4, l));
                    }
                    d -= l;
                }
                return this.way.get(0);
            }
        }

        @Override
        protected boolean visited() {
            return false;
        }

        @Override
        protected void built() {
            for (JsonElement e : JsonHelper.getArray(this.room.plan.args, "walks", new JsonArray())) {
                List<Vec3d> way = new ArrayList<>();
                double length = 0.0;
                for (JsonElement q : e.getAsJsonArray()) {
                    JsonArray c = q.getAsJsonArray();
                    way.add(Vec3d.ofBottomCenter(this.room.pos(c.get(0).getAsInt(), 1, c.get(1).getAsInt())));
                }
                for (int i = 0; i < way.size(); i++) {
                    length += way.get(i).distanceTo(way.get((i + 1) % way.size()));
                }
                int many = Math.max(1, (int)(length / 22.0));
                for (int i = 0; i < many; i++) {
                    Walker w = new Walker();
                    w.way.addAll(way);
                    w.length = length;
                    w.at = w.printed = length * i / many + this.room.random.nextDouble() * 2.0;
                    this.all.add(w);
                }
            }
        }

        @Override
        protected void left(Lodger l) {
            if (l.player() != null && l.room != null && l.room.order > this.room.order) {
                Staff.met(l.player(), "echo");
                Untrue.solved(l, "echo_hall");
            }
        }

        @Override
        protected void tick() {
            List<Lodger> here = this.room.here();
            if (here.isEmpty()) {
                return;
            }
            int n = 0;
            for (Walker w : this.all) {
                Lodger l = here.get(n++ % here.size());
                w.at += PACE;
                Vec3d at = w.at(w.at), next = w.at(w.at + 0.3);
                float yaw = (float)(MathHelper.atan2(next.z - at.z, next.x - at.x) * 180.0 / Math.PI) - 90.0F;
                if (w.echo == null || w.echo.isRemoved()) {
                    w.echo = this.room.spawn(HotelEntities.ECHO, at, yaw).as(l.id, EchoEntity.ECHO);
                }
                Echoes.face(this.room, w.echo);
                w.echo.go(at, yaw, 6.0F, 0);
                w.echo.hold(l.player().getMainHandStack());
                while (w.printed < w.at + PACE * AHEAD) {
                    w.printed += 0.74;
                    if (w.printed > w.at) {
                        Vec3d p = w.at(w.printed), q = w.at(w.printed + 0.3);
                        w.foot = -w.foot;
                        Echoes.print(this.room.world(), p, (float)(MathHelper.atan2(q.z - p.z, q.x - p.x) * 180.0 / Math.PI) - 90.0F, w.foot, (int)((w.printed - w.at) / PACE), false);
                    }
                }
                if ((this.room.age + n * 3) % 9 == 0) {
                    this.room.sound(at, HotelSounds.ECHO_STEPS, SoundCategory.HOSTILE, 0.4F, 0.96F + n * 0.02F);
                }
                meets(this.room, at, w.echo.held(), w.echo);
            }
        }

        public int walkers() {
            return this.all.size();
        }
    }
}
