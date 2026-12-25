package com.windykindy49.dreamrift.hotel.room;

import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelBlocks;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.RoomDoor;
import com.windykindy49.dreamrift.hotel.Tremble;
import com.windykindy49.dreamrift.hotel.Unseen;
import com.windykindy49.dreamrift.hotel.block.Furniture;
import com.windykindy49.dreamrift.hotel.entity.HotelSeatEntity;
import com.windykindy49.dreamrift.hotel.entity.NeighbourEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.block.BlockState;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/**
 * The small wrong things. Steps on the floor above, a lamp that goes out and thinks better of it, a chair that has turned to face you. Nothing here
 * hurts anybody; they come one or two to a room, never in a cosy one, and nothing moves while it is looked at.
 */
public final class Scares {
    /** Of a hundred rooms, how many have one of these. */
    public static int CHANCE = 70;

    private static final class Plan {
        int at, what;
        int t = -1;
        Vec3d from, to;
        BlockPos block;
    }

    private static final Map<Room, Plan> PLANS = new WeakHashMap<>();

    private Scares() {
    }

    /** What may happen in a room of this number: from the twenty-first on there is worse than a lamp that blinks. */
    private static int draw(Room r) {
        return r.number > 20 && r.random.nextInt(100) < 58 ? 6 + r.random.nextInt(3) : r.random.nextInt(6);
    }

    public static void tick(Room r) {
        if (r.kind.isSafe() || r.plan.kind.equals("passage")) {
            return;
        }
        Linen.shades(r);
        Plan p = PLANS.get(r);
        if (p == null) {
            p = new Plan();
            p.at = r.random.nextInt(100) < CHANCE ? 50 + r.random.nextInt(220) : Integer.MAX_VALUE;
            p.what = draw(r);
            PLANS.put(r, p);
        }
        if (p.t < 0) {
            if (r.age < p.at || r.run != null && !r.run.over) {
                return;
            }
            p.t = 0;
        }
        if (step(r, p)) {
            p.t = -1;
            p.at = r.random.nextInt(3) == 0 ? r.age + 200 + r.random.nextInt(200) : Integer.MAX_VALUE;
            p.what = draw(r);
        } else {
            p.t++;
        }
    }

    private static Lodger someone(Room r) {
        List<Lodger> all = r.here();
        return all.isEmpty() ? null : all.get(r.random.nextInt(all.size()));
    }

    /** Does one tick of it; true when it is over. */
    private static boolean step(Room r, Plan p) {
        switch (p.what) {
            case 0 -> {
                // somebody walks about on the floor above, from one end of the room to the other
                if (p.t == 0) {
                    Box b = r.space();
                    p.from = new Vec3d(b.minX + 2.0, b.maxY + 1.0, b.minZ + 2.0);
                    p.to = new Vec3d(b.maxX - 2.0, b.maxY + 1.0, b.maxZ - 2.0);
                    if (r.random.nextBoolean()) {
                        Vec3d k = p.from;
                        p.from = p.to;
                        p.to = k;
                    }
                }
                if (p.t % 11 == 0) {
                    r.sound(p.from.lerp(p.to, p.t / 90.0), HotelSounds.STEPS_ABOVE, SoundCategory.AMBIENT, 1.0F, 0.95F + r.random.nextFloat() * 0.1F);
                }
                if (p.t == 33) {
                    fright(r, 4.0F);
                }
                return p.t >= 90;
            }
            case 1 -> {
                // a lamp goes out, and after a while comes on again
                if (p.t == 0) {
                    if (r.lamps.isEmpty()) {
                        return true;
                    }
                    p.block = r.lamps.get(r.random.nextInt(r.lamps.size()));
                    r.light(p.block, false);
                    r.sound(p.block.toCenterPos(), HotelSounds.LAMP_BLINKS, SoundCategory.AMBIENT, 0.8F, 0.9F);
                    fright(r, 5.0F);
                }
                if (p.t == 46) {
                    r.light(p.block, true);
                    return true;
                }
                return false;
            }
            case 2 -> {
                // something said close to the ear of one of them, not quite in words
                Lodger l = someone(r);
                if (l == null || Hotel.gentle()) {
                    return true;
                }
                ServerPlayerEntity pl = l.player();
                Vec3d side = Vec3d.fromPolar(0.0F, pl.getYaw() + (r.random.nextBoolean() ? 100.0F : -100.0F));
                r.sound(pl.getEyePos().add(side), HotelSounds.WHISPER, SoundCategory.AMBIENT, 0.6F, 1.0F);
                Tremble.fright(l, 7.0F);
                return true;
            }
            case 3 -> {
                // a chair that nobody was looking at faces them now
                return moved(r, p, true);
            }
            case 4 -> {
                // a picture that nobody was looking at is another picture
                return moved(r, p, false);
            }
            case 6 -> {
                // whoever lies in a bed feels its edge go down: somebody has sat there
                if (p.t > 1200) {
                    return true;
                }
                for (Lodger l : r.here()) {
                    if (!l.lies() || l.player().getVehicle().age < 50) {
                        continue;
                    }
                    Direction to = Direction.fromRotation(l.player().getVehicle().getYaw());
                    Vec3d side = l.player().getPos().add(to.getOffsetX() * 0.9 + to.rotateYClockwise().getOffsetX() * 0.5, 0.0, to.getOffsetZ() * 0.9 + to.rotateYClockwise().getOffsetZ() * 0.5);
                    r.sound(side, HotelSounds.SITS_DOWN, SoundCategory.AMBIENT, 1.0F, 1.0F);
                    if (l.player().getVehicle() instanceof HotelSeatEntity seat) {
                        seat.sink();
                    }
                    Tremble.fright(l, 11.0F);
                    return true;
                }
                return false;
            }
            case 7 -> {
                // somebody looks out through the spy hole of a door that is never opened
                if (p.t > 400 && p.block == null) {
                    return true;
                }
                if (p.block == null) {
                    double near = 30.0;
                    for (RoomDoor d : r.doors) {
                        for (Lodger l : r.here()) {
                            double q = l.player().squaredDistanceTo(d.middle());
                            if (d.role == RoomDoor.Role.SHUT && d.hangs() && q < near && Unseen.sees(l.player(), new Box(d.pos).stretch(0.0, 1.0, 0.0))) {
                                near = q;
                                p.block = d.pos;
                            }
                        }
                    }
                    if (p.block == null) {
                        return p.t > 400;
                    }
                    p.t = 1000;
                    eye(r, p.block, 120);
                    r.sound(p.block.up().toCenterPos(), HotelSounds.BLINKS, SoundCategory.AMBIENT, 0.7F, 1.0F);
                    return false;
                }
                for (Lodger l : r.here()) {
                    if (l.player().squaredDistanceTo(Vec3d.ofBottomCenter(p.block)) < 4.0) {
                        // come up to, it is taken away
                        eye(r, p.block, 0);
                        r.sound(p.block.up().toCenterPos(), HotelSounds.KNOCK, SoundCategory.AMBIENT, 0.6F, 0.7F);
                        Tremble.fright(l, 10.0F);
                        return true;
                    }
                }
                return p.t > 1120;
            }
            case 8 -> {
                // hands in the wallpaper, after whoever goes by near it
                if (p.t > 500) {
                    return true;
                }
                for (Lodger l : r.here()) {
                    BlockPos at = l.player().getBlockPos().up();
                    for (Direction d : Direction.Type.HORIZONTAL) {
                        for (int i = 1; i <= 2; i++) {
                            BlockPos wall = at.offset(d, i);
                            if (NeighbourEntity.fits(r.world(), wall, d.getOpposite())) {
                                NeighbourEntity n = com.windykindy49.dreamrift.hotel.HotelEntities.NEIGHBOUR.create(r.world());
                                r.world().spawnEntity(n.hands(r, wall, d.getOpposite()));
                                Tremble.fright(l, 10.0F);
                                return true;
                            }
                        }
                    }
                }
                return false;
            }
            default -> {
                // the door they came by, which they shut, stands open
                Room before = r.lane == null || r.order == 0 ? null : r.lane.room(r.order - 1);
                if (before == null || before.closed() || before.exit == null || before.exit.open || p.t > 160) {
                    if (p.t == 0) {
                        r.sound(r.space().getCenter(), HotelSounds.CREAK, SoundCategory.AMBIENT, 0.8F, 1.0F);
                        fright(r, 3.0F);
                    }
                    return true;
                }
                Box door = new Box(before.exit.pos).stretch(0.0, 1.0, 1.0);
                for (Lodger l : r.here()) {
                    if (Unseen.sees(l.player(), door) || l.player().squaredDistanceTo(before.exit.middle()) < 9.0) {
                        return false;
                    }
                }
                before.exit.open();
                fright(r, 6.0F);
                return true;
            }
        }
    }

    private static void eye(Room r, BlockPos door, int ticks) {
        if (r.world().getBlockEntity(door) instanceof com.windykindy49.dreamrift.hotel.block.HotelDoorBlock.Entity e) {
            e.eye(ticks);
        }
    }

    private static boolean moved(Room r, Plan p, boolean chair) {
        if (p.t == 0) {
            List<BlockPos> all = new ArrayList<>();
            for (int i = 0; i < r.plan.sx; i++) {
                for (int j = 1; j < Math.min(5, r.plan.sy); j++) {
                    for (int k = 0; k < r.plan.sz; k++) {
                        BlockPos b = r.at.add(i, j, k);
                        BlockState st = r.world().getBlockState(b);
                        if (st.isOf(chair ? HotelBlocks.ARMCHAIR : HotelBlocks.PICTURE)) {
                            all.add(b);
                        }
                    }
                }
            }
            if (all.isEmpty()) {
                return true;
            }
            p.block = all.get(r.random.nextInt(all.size()));
        }
        if (p.t > 200) {
            return true;
        }
        for (Lodger l : r.here()) {
            if (Unseen.sees(l.player(), new Box(p.block).expand(0.2)) || l.player().squaredDistanceTo(p.block.toCenterPos()) < 3.0) {
                return false;
            }
        }
        BlockState st = r.world().getBlockState(p.block);
        if (chair && st.isOf(HotelBlocks.ARMCHAIR)) {
            Lodger l = someone(r);
            if (l != null) {
                Vec3d d = l.player().getPos().subtract(p.block.toCenterPos());
                r.set(p.block, st.with(Furniture.FACING, Direction.getFacing(d.x, 0.0, d.z)));
                r.sound(p.block.toCenterPos(), HotelSounds.CREAK, SoundCategory.AMBIENT, 0.6F, 1.2F);
                fright(r, 5.0F);
            }
        } else if (!chair && st.isOf(HotelBlocks.PICTURE)) {
            r.set(p.block, st.with(Furniture.Picture.PICTURE, (st.get(Furniture.Picture.PICTURE) + 1 + r.random.nextInt(Furniture.Picture.COUNT - 1)) % Furniture.Picture.COUNT));
            fright(r, 3.0F);
        }
        return true;
    }

    static void fright(Room r, float by) {
        for (Lodger l : r.here()) {
            Tremble.fright(l, by);
        }
    }

    /** For checks: has one particular thing happen in a room now. */
    public static void now(Room r, int what) {
        Plan p = new Plan();
        p.what = what;
        p.at = r.age;
        PLANS.put(r, p);
    }
}
