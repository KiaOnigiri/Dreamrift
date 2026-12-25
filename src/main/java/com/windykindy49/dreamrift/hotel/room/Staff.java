package com.windykindy49.dreamrift.hotel.room;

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

    /** One of the staff has been met: a line in the booklet, a chapter in the book. */
    public static void met(ServerPlayerEntity p, String who) {
        if (HotelGuest.of(p).meet(who)) {
            Hotel.learn(p, "hotel_" + who);
        }
    }

    /** Sends one of them into a room now. */
    public static void send(Room r, String who, boolean lesson) {
        if (r.run == null || r.run.over) {
            r.run = new Run(who, lesson);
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
        if (r.run != null && !r.run.over) {
            switch (r.run.who) {
                case "bellhop" -> bellhop(r, r.run);
                case "cart" -> cart(r, r.run);
                case "paperer" -> paperer(r, r.run);
                default -> r.run.over = true;
            }
            r.run.t++;
        }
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
        return r.world().getBlockState(wall.up()).getBlock() instanceof Fittings.Wallpaper && r.world().getBlockState(wall.offset(face)).isAir() && r.world().getBlockState(wall.offset(face).up()).isAir();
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
        protected void tick() {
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
