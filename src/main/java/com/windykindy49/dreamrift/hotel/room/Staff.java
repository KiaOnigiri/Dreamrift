package com.windykindy49.dreamrift.hotel.room;

import com.windykindy49.dreamrift.hotel.Further;
import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelEntities;
import com.windykindy49.dreamrift.hotel.HotelGuest;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.RoomKind;
import com.windykindy49.dreamrift.hotel.block.Fittings;
import com.windykindy49.dreamrift.hotel.entity.BellhopEntity;
import com.windykindy49.dreamrift.hotel.entity.CartEntity;
import com.windykindy49.dreamrift.hotel.entity.HotelCatEntity;
import com.windykindy49.dreamrift.hotel.entity.MatronEntity;
import com.windykindy49.dreamrift.hotel.entity.NeighbourEntity;
import com.windykindy49.dreamrift.hotel.entity.PapererEntity;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** How the staff come into a room: always heard first, then seen, then dangerous. */
public final class Staff {
    /** How long the cart is heard before it comes, in ticks. */
    public static int CART_WARNS = 86;
    /** The same for the keys of the Matron before she is at the door. */
    public static int MATRON_WARNS = 118;

    /** By how many ticks each of them comes later than whoever comes before them. */
    private static final java.util.Map<String, Integer> LETS = java.util.Map.of("neighbour", MATRON_WARNS + 44, "cart", 56, "paperer", 10, "echo", 0);

    private Staff() {
    }

    /** Something of the staff that is on its way through a room. */
    public static final class Run {
        final String who;
        final boolean lesson;
        int t;
        public boolean over;

        Run(String who, boolean lesson) {
            this.who = who;
            this.lesson = lesson;
        }
    }

    /** Who is on the way into a room, "" if nobody is. */
    public static String coming(Room r) {
        return r.run == null || r.run.over ? "" : r.run.who;
    }

    /** One of the staff has been met: a line in the booklet, a chapter in the book. */
    public static void met(ServerPlayerEntity p, String who) {
        if (HotelGuest.of(p).meet(who)) {
            Hotel.learn(p, "hotel_" + who);
        }
    }

    /** Sends one of them into a room now. */
    public static void send(Room r, String who, boolean lesson) {
        if (r.run == null || r.run.over) {
            // (two who come together are written "one+other"; the second lets the first go before)
            String[] both = who.split("\\+");
            r.run = new Run(both[0], lesson);
            if (both.length > 1) {
                r.also = new Run(both[1], lesson);
                r.also.t = -LETS.getOrDefault(both[1], 60);
            }
            HotelCatEntity cat = HotelCatEntity.in(r);
            if (cat != null) {
                cat.alarm();
            }
        }
    }

    /** Called every tick for a room with somebody in it. */
    public static void tick(Room r) {
        if (!r.visitor.isEmpty()) {
            if (r.visitAt < 0) {
                r.visitAt = 70 + r.random.nextInt(130);
            }
            if (r.age >= r.visitAt) {
                String who = r.visitor;
                r.visitor = "";
                send(r, who, false);
            }
        }
        // (beyond the hundredth number they are in more of a hurry than below)
        for (int i = Further.steps(r, r.age); i > 0 && r.run != null && !r.run.over; i--) {
            step(r, r.run);
        }
        for (int i = Further.steps(r, r.age); i > 0 && r.also != null && !r.also.over; i--) {
            step(r, r.also);
        }
    }

    private static void step(Room r, Run run) {
        if (run.t >= 0) {
            switch (run.who) {
                case "bellhop" -> bellhop(r, run);
                case "cart" -> cart(r, run);
                case "paperer" -> paperer(r, run);
                case "matron" -> matron(r, run);
                case "neighbour" -> neighbour(r, run);
                case "echo" -> echo(r, run);
                default -> run.over = true;
            }
        }
        run.t++;
    }

    /** Whoever of the company is in the room and can be come up to. */
    private static Lodger one(Room r) {
        List<Lodger> all = r.here();
        all.removeIf(l -> l.crossing() || l.player().isSpectator());
        return all.isEmpty() ? null : all.get(r.random.nextInt(all.size()));
    }

    /** Where they come in: just inside of the way in. */
    private static Vec3d door(Room r) {
        return Vec3d.ofBottomCenter(r.entrance());
    }

    // ------------------------------------------------------------------------------------------------ the bellhop: locks and running feet, then he

    private static void bellhop(Room r, Run run) {
        Vec3d at = door(r);
        if (run.t % 7 == 0 && run.t < 42) {
            r.sound(at.add(0.0, 0.0, -4.0 + run.t * 0.08), HotelSounds.BELLHOP_STEPS, SoundCategory.HOSTILE, 0.5F + run.t * 0.02F, 1.0F);
        }
        if (run.t == 20) {
            r.sound(at.add(0.0, 0.0, -2.0), HotelSounds.BELLHOP_LOCKS, SoundCategory.HOSTILE, 1.0F, 1.0F);
        }
        if (run.t >= 42) {
            run.over = true;
            Lodger l = one(r);
            if (l != null) {
                BellhopEntity b = r.spawn(HotelEntities.BELLHOP, at, 0.0F);
                b.come(l, run.lesson);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ the cart: lamps blink one after another, the squeak grows, then it

    private static void cart(Room r, Run run) {
        List<BlockPos> lamps = new ArrayList<>(r.lamps);
        if (r.trail != null) {
            // (after lights out only those can blink that burn at all)
            lamps.removeIf(p -> !r.trail.burns(p));
        }
        lamps.sort(Comparator.comparingInt(BlockPos::getZ));
        int n = lamps.size();
        for (int i = 0; i < n; i++) {
            // each is dark for a moment, from the way in to the way out, and again faster
            int first = 8 + i * 30 / Math.max(1, n), again = 52 + i * 18 / Math.max(1, n);
            if (run.t == first || run.t == again) {
                r.light(lamps.get(i), false);
                r.sound(lamps.get(i).toCenterPos(), HotelSounds.LAMP_BLINKS, SoundCategory.HOSTILE, 0.5F, 1.0F);
            } else if (run.t == first + 7 || run.t == again + 5) {
                r.light(lamps.get(i), true);
            }
        }
        Vec3d at = door(r);
        if (run.t % 16 == 0 && run.t < CART_WARNS) {
            float k = run.t / (float)CART_WARNS;
            r.sound(at.add(0.0, 0.5, -9.0 + k * 8.0), HotelSounds.CART_SQUEAKS, SoundCategory.HOSTILE, 0.35F + k * 1.4F, 0.92F + k * 0.12F);
        }
        if (run.t == 1) {
            r.here().forEach(l -> met(l.player(), "cart"));
        }
        if (run.t >= CART_WARNS) {
            run.over = true;
            List<Vec3d> way = new ArrayList<>();
            way.add(at.add(0.0, 0.0, -1.6));
            for (BlockPos b : r.plan.track) {
                way.add(Vec3d.ofBottomCenter(r.pos(b.getX(), b.getY(), b.getZ())));
            }
            if (r.plan.track.isEmpty()) {
                way.add(at);
            }
            if (r.exit != null) {
                Vec3d out = Vec3d.ofBottomCenter(r.exit.pos);
                way.add(out);
                way.add(out.add(0.0, 0.0, 1.3));
            }
            CartEntity c = r.spawn(HotelEntities.CART, way.get(0), 0.0F);
            c.run(r, way, run.lesson);
        }
    }

    // ------------------------------------------------------------------------------------------------ the Paperer: the pattern ripples on the farthest wall

    private static void paperer(Room r, Run run) {
        if (run.t == 0 || run.t == 24) {
            r.sound(r.space().getCenter(), HotelSounds.PAPERER_RIPPLES, SoundCategory.HOSTILE, 1.2F, 0.8F);
        }
        if (run.t < 40) {
            return;
        }
        run.over = true;
        PapererEntity p = paperer(r, run.lesson);
        if (p != null) {
            r.here().forEach(l -> met(l.player(), "paperer"));
        }
    }

    /** Puts a Paperer on the wall farthest from everybody. */
    public static PapererEntity paperer(Room r, boolean lesson) {
        BlockPos best = null;
        Direction face = Direction.SOUTH;
        double far = -1.0;
        int[] b = {r.at.getX(), r.at.getY(), r.at.getZ()};
        for (int y = 1; y < r.plan.sy - 1; y++) {
            for (int x = 0; x < r.plan.sx; x++) {
                for (int z = 0; z < r.plan.sz; z++) {
                    BlockPos p = new BlockPos(b[0] + x, b[1] + y, b[2] + z);
                    if (!(r.world().getBlockState(p).getBlock() instanceof Fittings.Wallpaper) || r.world().getBlockState(p.down()).getBlock() instanceof Fittings.Wallpaper) {
                        continue;
                    }
                    for (Direction d : Direction.Type.HORIZONTAL) {
                        BlockPos before = p.offset(d);
                        if (before.getX() <= b[0] || before.getZ() <= b[2] || before.getX() >= b[0] + r.plan.sx - 1 || before.getZ() >= b[2] + r.plan.sz - 1 || !fits(r, p, d)) {
                            continue;
                        }
                        double near = 1.0E6;
                        for (Lodger l : r.here()) {
                            near = Math.min(near, l.player().squaredDistanceTo(before.toCenterPos()));
                        }
                        near += r.random.nextDouble() * 4.0;
                        if (near > far) {
                            far = near;
                            best = p;
                            face = d;
                        }
                    }
                }
            }
        }
        if (best == null) {
            return null;
        }
        PapererEntity e = HotelEntities.PAPERER.create(r.world());
        if (e == null || !e.settle(best, face, lesson)) {
            return null;
        }
        r.world().spawnEntity(e);
        return e;
    }

    private static boolean fits(Room r, BlockPos wall, Direction face) {
        return r.world().getBlockState(wall.up()).getBlock() instanceof Fittings.Wallpaper && com.windykindy49.dreamrift.core.Ground.bare(r.world(), wall.offset(face)) && r.world().getBlockState(wall.offset(face).up()).isAir();
    }

    // ------------------------------------------------------------------------------------------------ the Matron: keys two rooms off, one room off, at the door; then she

    /** Whom the company will meet in the next rooms is known, so it can be heard from afar. Called when somebody comes into a room. */
    public static void ahead(Room r) {
        int n = r.number;
        for (int far = 1; far <= 2; far++) {
            n = com.windykindy49.dreamrift.hotel.FloorPlan.after(n);
            if (r.lane.expects(n).contains("matron") && r.exit != null) {
                r.sound(r.exit.middle().add(0.0, 0.0, 2.0 + far * 3.0), HotelSounds.MATRON_KEYS_FAR, SoundCategory.HOSTILE, far == 1 ? 1.5F : 0.8F, far == 1 ? 1.0F : 0.94F);
                return;
            }
        }
    }

    private static void matron(Room r, Run run) {
        Vec3d at = door(r);
        if (run.t % 26 == 0 && run.t < MATRON_WARNS) {
            float k = run.t / (float)MATRON_WARNS;
            r.sound(at.add(0.0, 1.0, -8.0 + k * 7.0), HotelSounds.MATRON_KEYS, SoundCategory.HOSTILE, 0.5F + k * 1.1F, 0.96F + k * 0.06F);
        }
        if (run.t == MATRON_WARNS - 16) {
            r.sound(at.add(0.0, 1.0, -1.0), HotelSounds.KEY_TURNS, SoundCategory.HOSTILE, 1.2F, 0.8F);
        }
        if (run.t >= MATRON_WARNS) {
            run.over = true;
            matron(r, run.lesson);
        }
    }

    /** Lets her in. */
    public static MatronEntity matron(Room r, boolean lesson) {
        Vec3d at = door(r);
        r.sound(at.add(0.0, 1.0, -0.6), HotelSounds.DOOR_OPENS, SoundCategory.BLOCKS, 1.0F, 0.85F);
        MatronEntity m = r.spawn(HotelEntities.MATRON, at, 0.0F);
        m.round(r, lesson);
        r.here().forEach(l -> met(l.player(), "matron"));
        return m;
    }

    // ------------------------------------------------------------------------------------------------ the Neighbour: so many knocks on the wall

    private static void neighbour(Room r, Run run) {
        run.over = true;
        BlockPos best = null;
        Direction face = Direction.SOUTH;
        double d = 1.0E9;
        List<Room.Place> given = r.spots("neighbour");
        if (!given.isEmpty() && NeighbourEntity.fits(r.world(), given.get(0).pos().up(), given.get(0).facing())) {
            best = given.get(0).pos().up();
            face = given.get(0).facing();
        } else {
            Lodger l = one(r);
            if (l == null) {
                return;
            }
            // the paper nearest to somebody, but not quite beside them
            for (int x = 0; x < r.plan.sx; x++) {
                for (int z = 0; z < r.plan.sz; z++) {
                    BlockPos p = new BlockPos(r.at.getX() + x, r.entrance().getY() + 1, r.at.getZ() + z);
                    for (Direction f : Direction.Type.HORIZONTAL) {
                        // (a wall has two sides, and from the one that looks out into nothing nobody would hear him)
                        if (r.within(p.offset(f)) && NeighbourEntity.fits(r.world(), p, f)) {
                            double q = Math.abs(Math.sqrt(l.player().squaredDistanceTo(p.offset(f).toCenterPos())) - 3.0) + r.random.nextDouble();
                            if (q < d) {
                                d = q;
                                best = p;
                                face = f;
                            }
                        }
                    }
                }
            }
        }
        if (best != null) {
            neighbour(r, best, face, 1 + r.random.nextInt(run.lesson ? 3 : 5), run.lesson, null);
        }
    }

    /** Has him knock on one particular wall. then: told whether he was answered rightly. */
    public static NeighbourEntity neighbour(Room r, BlockPos wall, Direction face, int count, boolean lesson, java.util.function.Consumer<Boolean> then) {
        NeighbourEntity n = HotelEntities.NEIGHBOUR.create(r.world());
        r.world().spawnEntity(n.come(r, wall, face, count, lesson, then));
        r.here().forEach(l -> met(l.player(), "neighbour"));
        return n;
    }

    // ------------------------------------------------------------------------------------------------ whoever was there before the guests

    /** The room has just been laid: one who has overslept is not sent into it, he has been sitting there all the time. */
    public static void settle(Room r) {
        if (!r.visitor.equals("oversleeper")) {
            return;
        }
        r.visitor = "";
        if (!Flooded.afloat(r, 55, false).isEmpty()) {
            return;
        }
        List<Room.Place> chairs = new ArrayList<>();
        for (int x = 1; x < r.plan.sx - 1; x++) {
            for (int z = 1; z < r.plan.sz - 1; z++) {
                for (int y = 1; y < Math.min(3, r.plan.sy); y++) {
                    BlockPos p = r.at.add(x, y, z);
                    net.minecraft.block.BlockState st = r.world().getBlockState(p);
                    if (st.isOf(com.windykindy49.dreamrift.hotel.HotelBlocks.ARMCHAIR)) {
                        chairs.add(new Room.Place(p, st.get(com.windykindy49.dreamrift.hotel.block.Furniture.FACING), ""));
                    }
                }
            }
        }
        if (!chairs.isEmpty()) {
            Flooded.seat(r, chairs.get(r.random.nextInt(chairs.size())), false);
        }
    }

    // ------------------------------------------------------------------------------------------------ the echo: one's own steps, behind one; then oneself

    private static void echo(Room r, Run run) {
        if (run.t % 9 == 0 && run.t < 54) {
            for (Lodger l : r.here()) {
                Vec3d back = Vec3d.fromPolar(0.0F, l.player().getYaw()).multiply(-5.0 + run.t * 0.05);
                l.player().networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket(net.minecraft.registry.Registries.SOUND_EVENT.getEntry(HotelSounds.ECHO_STEPS), SoundCategory.HOSTILE,
                    l.player().getX() + back.x, l.player().getY(), l.player().getZ() + back.z, 0.7F, 1.0F, 0L));
            }
        }
        if (run.t >= 54) {
            run.over = true;
            r.here().forEach(Echoes::follow);
        }
    }

    // ------------------------------------------------------------------------------------------------ first meetings

    /** A room where one of the staff is met for the first time, and a mistake costs a fright and nothing else. */
    public static final class Lesson extends RoomKind {
        private final String who;
        private int at = -1;

        public Lesson(String who) {
            this.who = who;
        }

        @Override
        protected void built() {
            if (this.who.equals("oversleeper")) {
                Flooded.seat(this.room, this.room.spot("oversleeper"), true);
            }
        }

        /** Whoever has got past one who sleeps, or has not turned back on themselves, has met them too. */
        @Override
        protected void left(Lodger l) {
            if ((this.who.equals("oversleeper") || this.who.equals("echo")) && l.player() != null && l.room != null && l.room.order > this.room.order) {
                met(l.player(), this.who);
            }
        }

        @Override
        protected void tick() {
            if (this.who.equals("oversleeper")) {
                // (he is there, and that is all; what one learns one learns by going by)
                return;
            }
            if (this.at < 0) {
                // it begins when somebody is well inside
                for (Lodger l : this.room.here()) {
                    if (l.player().getZ() > this.room.at.getZ() + 3.0) {
                        this.at = this.room.age + (this.who.equals("cart") ? 10 : 24);
                    }
                }
            } else if (this.room.age == this.at) {
                send(this.room, this.who, true);
            }
        }
    }
}
