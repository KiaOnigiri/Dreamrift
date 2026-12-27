package com.windykindy49.dreamrift.hotel.room;

import com.windykindy49.dreamrift.hotel.Folds;
import com.windykindy49.dreamrift.hotel.HotelBlocks;
import com.windykindy49.dreamrift.hotel.HotelEntities;
import com.windykindy49.dreamrift.hotel.HotelNet;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.RoomKind;
import com.windykindy49.dreamrift.hotel.block.Fittings;
import com.windykindy49.dreamrift.hotel.block.Late;
import com.windykindy49.dreamrift.hotel.entity.BellhopEntity;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.block.BlockState;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** The left luggage. A suitcase is as large inside as whoever packed it; and not everything that stands about with its lid shut is luggage. */
public final class Luggage {
    private Luggage() {
    }

    /** In how many of a hundred rooms that have a place for it a cart stands which nobody needs any more. */
    public static int FORGOTTEN = 9;

    /** The room has just been laid. */
    public static void settle(Room r) {
        for (Room.Place p : r.spots("trolley")) {
            if (r.random.nextInt(100) < FORGOTTEN) {
                com.windykindy49.dreamrift.hotel.entity.LuggageCartEntity.still(r.world(), p.floor(), p.facing().asRotation());
            }
        }
    }

    /** What stands on the labels: the number of the next door on the one that leads there, and numbers near it on the rest. */
    static void labels(Room r) {
        Set<String> used = new HashSet<>();
        String next = r.exit == null ? "" : r.exit.number;
        used.add(next);
        for (Room.Place p : r.spots("label")) {
            String number = next;
            if (!p.arg().equals("=")) {
                int n = com.windykindy49.dreamrift.hotel.FloorPlan.after(r.number);
                for (int i = 0; i < 40 && used.contains(number); i++) {
                    number = Integer.toString(Math.max(2, n + r.random.nextInt(19) - 9));
                }
                used.add(number);
            }
            if (r.world().getBlockEntity(p.pos()) instanceof Fittings.Numbered e) {
                e.set(number);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ in at a suitcase, and out in a room

    /**
     * Suitcases as tall as a man, with coats in them, and behind the coats somebody's room. The place among the coats is there twice, once in the case and once before the room, and both are alike to
     * the last button: whoever is in the middle of it is put from the one into the other, and cannot tell.
     */
    public static final class Cases extends RoomKind {
        private record Fold(Room.Place hall, Room.Place inside) {
        }

        private final List<Fold> folds = new ArrayList<>();
        private int times;

        @Override
        protected void built() {
            labels(this.room);
            List<Room.Place> in = this.room.spots("inside");
            for (Room.Place p : this.room.spots("case")) {
                for (Room.Place q : in) {
                    if (q.arg().equals(p.arg())) {
                        this.folds.add(new Fold(p, q));
                    }
                }
            }
        }

        @Override
        protected boolean visited() {
            return false;
        }

        @Override
        protected void left(Lodger l) {
            if (l.player() != null && l.room != null && l.room.order > this.room.order) {
                Untrue.solved(l, "cases");
            }
        }

        /** How far before the middle of the place among the coats somebody is, along the way out of the case; NaN if they are not in it. */
        private static double among(Vec3d at, Room.Place p) {
            double dx = at.x - p.pos().getX() - 0.5, dz = at.z - p.pos().getZ() - 0.5, dy = at.y - p.pos().getY();
            Direction f = p.facing();
            double along = dx * f.getOffsetX() + dz * f.getOffsetZ(), aside = Math.abs(dx * f.getOffsetZ()) + Math.abs(dz * f.getOffsetX());
            return Math.abs(along) > 0.62 || aside > 0.6 || dy < -0.6 || dy > 1.6 ? java.lang.Double.NaN : along;
        }

        @Override
        protected void tick() {
            for (Lodger l : this.room.here()) {
                ServerPlayerEntity p = l.player();
                if (l.crossing()) {
                    continue;
                }
                for (Fold f : this.folds) {
                    double out = among(p.getPos(), f.hall), in = among(p.getPos(), f.inside);
                    Room.Place from = null, to = null;
                    if (!java.lang.Double.isNaN(out) && out < 0.0) {
                        from = f.hall;
                        to = f.inside;
                    } else if (!java.lang.Double.isNaN(in) && in > 0.0) {
                        from = f.inside;
                        to = f.hall;
                    }
                    if (from == null) {
                        continue;
                    }
                    BlockPos by = to.pos().subtract(from.pos());
                    Folds.by(p, by.getX(), by.getY(), by.getZ());
                    l.was = p.getPos();
                    l.moved();
                    this.times++;
                    // (whoever carries for them comes out of the same coats)
                    BellhopEntity.along(l);
                    break;
                }
            }
        }

        /** How often somebody has gone in or out. For checks. */
        public int times() {
            return this.times;
        }
    }

    // ------------------------------------------------------------------------------------------------ a room in a suitcase in a room

    /** The way on is a door for a mouse. In the suitcase stands the same room, twice as large; and in the suitcase there the same once more, and there the door is as high as a door. */
    public static final class Nested extends RoomKind {
        private final Map<UUID, Integer> deep = new HashMap<>();

        @Override
        protected boolean visited() {
            return false;
        }

        @Override
        protected void built() {
            if (this.room.exit != null) {
                for (Room.Place p : this.room.spots("small_door")) {
                    if (this.room.world().getBlockEntity(p.pos()) instanceof Fittings.Numbered e) {
                        e.set(this.room.exit.number);
                    }
                }
            }
        }

        @Override
        protected void left(Lodger l) {
            if (l.player() != null && l.room != null && l.room.order > this.room.order) {
                Untrue.solved(l, "nested");
            }
        }

        /** The suitcase one stands before: which of them, or -1. */
        private int which(BlockPos pos) {
            for (Room.Place p : this.room.spots("open_case")) {
                String[] s = p.arg().split(",");
                BlockPos to = this.room.pos(Integer.parseInt(s[1]), Integer.parseInt(s[2]), Integer.parseInt(s[3]));
                int x0 = Math.min(p.pos().getX(), to.getX()), x1 = Math.max(p.pos().getX(), to.getX());
                if (pos.getX() >= x0 && pos.getX() <= x1 && pos.getY() >= p.pos().getY() && pos.getY() <= to.getY() && pos.getZ() >= p.pos().getZ() && pos.getZ() <= to.getZ()) {
                    return Integer.parseInt(s[0]);
                }
            }
            return -1;
        }

        @Override
        protected boolean used(Lodger l, BlockPos pos, BlockState state, BlockHitResult hit, Hand hand) {
            if (state.getBlock() instanceof Late.SmallDoor) {
                // a finger is too large for the handle
                this.room.sound(pos.toCenterPos(), HotelSounds.DOOR_LOCKED, SoundCategory.BLOCKS, 0.6F, state.get(Late.SmallDoor.HALF_SIZE) ? 1.4F : 1.9F);
                return true;
            }
            int i = this.which(pos);
            if (i < 0) {
                return false;
            }
            this.into(l, i);
            return true;
        }

        private void into(Lodger l, int i) {
            for (Room.Place p : this.room.spots("into")) {
                if (p.arg().equals(Integer.toString(i))) {
                    ServerPlayerEntity g = l.player();
                    g.playSound(HotelSounds.SUITCASE_OPENS, SoundCategory.BLOCKS, 0.9F, 0.8F);
                    g.playSound(HotelSounds.COATS, SoundCategory.BLOCKS, 0.8F, 1.0F);
                    l.stay.carry(l, this.room, p.floor(), p.facing().asRotation(), HotelNet.LINING, 9, () -> {
                        this.deep.merge(l.id, 1, Integer::sum);
                        g.playSound(HotelSounds.SUITCASE_CLOSES, SoundCategory.BLOCKS, 0.7F, 0.7F);
                    });
                    return;
                }
            }
        }

        @Override
        protected void tick() {
            // in a suitcase as large as a bed one simply steps
            for (Lodger l : this.room.here()) {
                if (!l.crossing() && l.player().isOnGround()) {
                    BlockPos under = BlockPos.ofFloored(l.player().getPos().add(0.0, 0.05, 0.0));
                    int i = this.which(under);
                    if (i > 0 && !this.room.world().getBlockState(under.down()).isAir() && l.player().getY() < under.getY() + 0.3) {
                        this.into(l, i);
                    }
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ luggage with eyes

    /** Stacks of three suitcases, a good many of them. Whoever looks sees luggage. Whoever has turned round hears the locks. */
    public static final class Watchers extends RoomKind {
        private final List<BellhopEntity> all = new ArrayList<>();

        @Override
        protected boolean visited() {
            return false;
        }

        @Override
        protected void built() {
            for (Room.Place p : this.room.spots("lurk")) {
                BellhopEntity b = this.room.spawn(HotelEntities.BELLHOP, p.floor(), p.facing().asRotation());
                b.lurk(this.room);
                this.all.add(b);
            }
            labels(this.room);
        }

        @Override
        protected void entered(Lodger l, boolean first) {
            Staff.met(l.player(), "bellhop");
        }

        @Override
        protected void left(Lodger l) {
            if (l.player() != null && l.room != null && l.room.order > this.room.order) {
                Untrue.solved(l, "watchers");
            }
        }

        public List<BellhopEntity> all() {
            return this.all;
        }
    }

    /** The block of leather a suitcase is made of. */
    static boolean leather(BlockState st) {
        return HotelBlocks.LEATHER.containsValue(st.getBlock());
    }
}
