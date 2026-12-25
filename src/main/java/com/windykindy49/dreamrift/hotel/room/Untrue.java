package com.windykindy49.dreamrift.hotel.room;

import com.windykindy49.dreamrift.hotel.FloorPlan;
import com.windykindy49.dreamrift.hotel.Folds;
import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelBlocks;
import com.windykindy49.dreamrift.hotel.HotelNet;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.RoomDoor;
import com.windykindy49.dreamrift.hotel.RoomKind;
import com.windykindy49.dreamrift.hotel.Tremble;
import com.windykindy49.dreamrift.hotel.block.Furniture;
import com.windykindy49.dreamrift.hotel.entity.HotelCatEntity;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.block.BlockState;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.JsonHelper;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/** Rooms that are built on one untruth each, made of nothing but folds, doors and lamps. */
public final class Untrue {
    /** In how many rooms with two doors of one number, of a hundred, the cat sits before them. */
    public static int CAT = 60;

    private Untrue() {
    }

    /** The guest has seen through a room of this kind: it is in the booklet from now on. */
    static void solved(Lodger l, String kind) {
        if (l.guest().meet(kind)) {
            Hotel.learn(l.player(), "hotel_room_" + kind);
        }
        if (!kind.equals("thirteen")) {
            Hotel.grant(l.player(), "room_" + kind);
        }
        if (all(l, "long", "stairs", "two_doors", "behind", "dollhouse", "falling", "wrong_lift", "void", "asleep", "party")) {
            Hotel.grant(l.player(), "all_rooms");
        }
        if (all(l, "breathing", "mirror", "downpour", "flip", "painting", "door_tree", "giant", "own")) {
            Hotel.grant(l.player(), "all_rooms_60");
        }
        if (all(l, "one_lamp", "lights_out", "cases", "nested", "watchers", "two_times", "cords", "echo_hall", "misplaced", "selves")) {
            Hotel.grant(l.player(), "all_rooms_100");
        }
    }

    private static boolean all(Lodger l, String... kinds) {
        for (String kind : kinds) {
            if (!l.guest().met(kind)) {
                return false;
            }
        }
        return true;
    }

    // ------------------------------------------------------------------------------------------------ the long corridor

    /**
     * One runs, and the door comes no nearer. The corridor repeats itself every few steps, and whoever runs is put back by just so many: they go on
     * past the same lamp. Whoever walks gets there. The lamps ahead burn low for one who runs.
     */
    public static final class Long extends RoomKind {
        private final Map<UUID, double[]> run = new HashMap<>();
        private boolean dim;

        @Override
        protected void entered(Lodger l, boolean first) {
            Quiet.sky(this.room, l);
        }

        @Override
        protected void left(Lodger l) {
            double[] r = this.run.remove(l.id);
            if (r != null && r[1] > 0 && l.player() != null && l.room != null && l.room.order > this.room.order) {
                solved(l, "long");
            }
        }

        @Override
        protected void tick() {
            Room.Place gate = this.room.spot("gate"), end = this.room.spot("gate_end");
            int period = JsonHelper.getInt(this.room.plan.args, "period", 4);
            boolean running = false;
            for (Lodger l : this.room.here()) {
                ServerPlayerEntity p = l.player();
                double[] r = this.run.computeIfAbsent(l.id, k -> new double[2]);
                // running is running, whatever the feet are called: anything quicker than a brisk walk
                boolean runs = p.isSprinting() || l.step.horizontalLength() > 0.27;
                if (l.crossing() || !runs || l.step.z < 0.05 || p.getZ() < gate.pos().getZ() || p.getZ() > end.pos().getZ() + 0.99) {
                    r[0] = 0.0;
                    continue;
                }
                running = true;
                r[0] += l.step.z;
                if (r[0] >= period) {
                    r[0] -= period;
                    r[1]++;
                    Folds.by(p, 0.0, 0.0, -period);
                    l.was = p.getPos();
                    if (r[1] == 4 || r[1] == 12) {
                        Tremble.fright(l, 8.0F);
                        this.room.sound(p.getPos(), HotelSounds.CREAK, SoundCategory.AMBIENT, 0.7F, 0.8F);
                    }
                }
            }
            if (running != this.dim) {
                this.dim = running;
                int far = 0;
                for (Lodger l : this.room.here()) {
                    far = Math.max(far, l.player().getBlockZ());
                }
                for (BlockPos b : this.room.lamps) {
                    this.room.light(b, !running || b.getZ() < far + 6);
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ the stairs down

    /**
     * One goes down and comes out on the same landing. Below every turn of the stairs there is the same turn again, and whoever comes down facing the
     * way they go is put back up by one. Whoever comes down backwards gets to the bottom.
     */
    public static final class Stairs extends RoomKind {
        /** By guest: how many of their steps down were made facing down, and how many backwards; how often they were put back; whether they are past it. */
        private final Map<UUID, int[]> went = new HashMap<>();

        @Override
        protected void entered(Lodger l, boolean first) {
            Quiet.sky(this.room, l);
        }

        @Override
        protected void left(Lodger l) {
            int[] w = this.went.remove(l.id);
            if (w != null && w[3] == 1 && l.player() != null && l.room != null && l.room.order > this.room.order) {
                solved(l, "stairs");
            }
        }

        @Override
        protected void tick() {
            Room.Place turn = this.room.spot("turn");
            int rise = JsonHelper.getInt(this.room.plan.args, "rise", 8);
            for (Lodger l : this.room.here()) {
                ServerPlayerEntity p = l.player();
                int[] w = this.went.computeIfAbsent(l.id, k -> new int[4]);
                if (w[3] == 1) {
                    continue;
                }
                double h = l.step.horizontalLength();
                if (h > 0.03 && l.step.y < 0.3) {
                    Vec3d look = Vec3d.fromPolar(0.0F, p.getYaw());
                    double k = (look.x * l.step.x + look.z * l.step.z) / h;
                    w[k < -0.35 ? 1 : 0]++;
                }
                if (p.getY() < turn.pos().getY() + 0.6 && l.step.y <= 0.01) {
                    if (w[1] > w[0] && w[1] > 5) {
                        w[3] = 1;
                        p.playSound(HotelSounds.RIGHT, SoundCategory.AMBIENT, 0.5F, 1.0F);
                    } else {
                        w[2]++;
                        Folds.by(p, 0.0, rise, 0.0);
                        l.was = p.getPos();
                        if (w[2] == 2 || w[2] == 5) {
                            Tremble.fright(l, 9.0F);
                            p.playSound(HotelSounds.CREAK, SoundCategory.AMBIENT, 0.7F, 0.8F);
                        }
                    }
                    w[0] = w[1] = 0;
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ the falling room

    /**
     * There is a hole in the floor, and under it the ceiling of the same room. One falls round and round, slowly, past the same chandelier. Whoever
     * takes hold of it, or simply comes down on it, is beside the ledge with the door.
     */
    public static final class Falling extends RoomKind {
        private final Map<UUID, Integer> rounds = new HashMap<>();

        @Override
        protected void entered(Lodger l, boolean first) {
            Quiet.sky(this.room, l);
        }

        @Override
        protected void left(Lodger l) {
            Integer n = this.rounds.remove(l.id);
            if (n != null && n > 0 && l.player() != null && l.room != null && l.room.order > this.room.order) {
                solved(l, "falling");
            }
        }

        @Override
        protected void tick() {
            Room.Place pit = this.room.spot("pit");
            int period = JsonHelper.getInt(this.room.plan.args, "period", 9);
            for (Lodger l : this.room.here()) {
                ServerPlayerEntity p = l.player();
                if (!p.isOnGround() && !p.isCreative()) {
                    p.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 14, 0, true, false, false));
                }
                if (p.getY() < pit.pos().getY() - 1.1 && !l.crossing()) {
                    Folds.by(p, 0.0, period, 0.0);
                    l.was = p.getPos();
                    int n = this.rounds.merge(l.id, 1, Integer::sum);
                    if (n == 2 || n == 6) {
                        Tremble.fright(l, 8.0F);
                    }
                }
            }
        }

        @Override
        protected boolean used(Lodger l, BlockPos pos, BlockState st, BlockHitResult hit, Hand hand) {
            Room.Place lamp = this.room.spot("chandelier");
            if (!st.isOf(HotelBlocks.CHANDELIER) || !pos.equals(lamp.pos())) {
                return false;
            }
            ServerPlayerEntity p = l.player();
            if (p.isOnGround() && p.getY() < pos.getY() - 1.0) {
                return true;
            }
            // up onto it, on the side of the chain where the ledge is
            Folds.by(p, pos.getX() + 0.5 - p.getX(), pos.getY() + 0.6 - p.getY(), pos.getZ() + 0.92 - p.getZ());
            l.was = p.getPos();
            p.setVelocity(Vec3d.ZERO);
            p.velocityModified = true;
            this.room.sound(pos.toCenterPos(), HotelSounds.KEYS, SoundCategory.BLOCKS, 0.9F, 1.4F);
            this.rounds.merge(l.id, 1, Integer::sum);
            return true;
        }
    }

    // ------------------------------------------------------------------------------------------------ two doors, one number

    /** Both say the same, and one lies. Light comes from under the true one. Behind the other hangs a curtain, and behind the curtain are rooms one has been through. */
    public static final class TwoDoors extends RoomKind {
        private RoomDoor liar;

        @Override
        protected void built() {
            Room.Place d = this.room.spot("door2");
            this.liar = this.room.door(d.pos(), d.facing(), RoomDoor.Role.LIAR, this.room.exit.number);
            this.room.exit.glow = true;
            if (this.room.random.nextInt(100) < CAT) {
                HotelCatEntity.put(this.room, HotelCatEntity.SITS);
            }
        }

        @Override
        protected void entered(Lodger l, boolean first) {
            Quiet.sky(this.room, l);
        }

        @Override
        protected void left(Lodger l) {
            if (l.player() != null && l.room != null && l.room.order > this.room.order) {
                solved(l, "two_doors");
            }
        }

        @Override
        protected void tick() {
            Room.Place c = this.room.spot("curtain_back");
            for (Lodger l : this.room.here()) {
                ServerPlayerEntity p = l.player();
                if (!l.crossing() && p.getZ() >= c.pos().getZ() + 0.35 && Math.abs(p.getX() - c.pos().getX() - 0.5) < 1.0) {
                    p.playSound(HotelSounds.CURTAIN, SoundCategory.PLAYERS, 0.8F, 1.0F);
                    p.playSound(HotelSounds.WRONG, SoundCategory.AMBIENT, 0.7F, 1.0F);
                    Tremble.fright(l, 14.0F);
                    l.guest().meet("two_doors");
                    Hotel.learn(p, "hotel_room_two_doors");
                    l.stay.back(l, FloorPlan.back(this.room.number, Hotel.LIAR_BACK), HotelNet.CURTAIN, null);
                }
            }
        }

        public RoomDoor liar() {
            return this.liar;
        }
    }

    // ------------------------------------------------------------------------------------------------ the wrong lift

    /** Thirteen buttons, and none of them is the number one needs. Between the twelfth and the fourteenth there is just room for a finger. */
    public static final class WrongLift extends RoomKind {
        /** What is pressed when a finger is put between the twelfth and the fourteenth. */
        public static final int GAP = 13;
        private int moving = -1;
        private int pressed;
        private boolean through;

        @Override
        protected void built() {
            this.doors("lift_front", true);
            this.doors("lift_back", false);
        }

        private void doors(String spot, boolean open) {
            boolean any = false;
            for (Room.Place p : this.room.spots(spot)) {
                BlockState st = this.room.world().getBlockState(p.pos());
                if (st.isOf(HotelBlocks.LIFT_DOOR) && st.get(Furniture.OPEN) != open) {
                    this.room.set(p.pos(), st.with(Furniture.OPEN, open));
                    any = true;
                }
            }
            if (any && this.room.ready()) {
                this.room.sound(this.room.spot(spot).pos().toCenterPos(), HotelSounds.LIFT_DOORS, SoundCategory.BLOCKS, 0.9F, 1.0F);
            }
        }

        @Override
        protected void entered(Lodger l, boolean first) {
            Quiet.sky(this.room, l);
        }

        @Override
        protected void left(Lodger l) {
            if (this.through && l.player() != null && l.room != null && l.room.order > this.room.order) {
                solved(l, "wrong_lift");
            }
        }

        /** Whether somebody stands in the cabin. */
        private boolean inside(ServerPlayerEntity p) {
            Room.Place f = this.room.spot("lift_front"), b = this.room.spot("lift_back");
            return p.getZ() > f.pos().getZ() + 0.6 && p.getZ() < b.pos().getZ() + 0.4;
        }

        @Override
        protected boolean used(Lodger l, BlockPos pos, BlockState st, BlockHitResult hit, Hand hand) {
            if (!st.isOf(HotelBlocks.LIFT_PANEL)) {
                return false;
            }
            if (this.moving < 0 && !this.through && this.inside(l.player())) {
                HotelNet.buttons(l.player(), this.room.exit.number);
            }
            return true;
        }

        /** A button has been pressed: 1 to 12, 14, or the gap between the last two. */
        public void press(Lodger l, int button) {
            if (this.moving >= 0 || this.through || !this.inside(l.player()) || button < 1 || button > 14) {
                return;
            }
            this.pressed = button;
            this.moving = 0;
            this.doors("lift_front", false);
            this.room.sound(l.player().getPos(), HotelSounds.LAMP_CLICK, SoundCategory.BLOCKS, 0.8F, 1.3F);
        }

        @Override
        protected void tick() {
            if (this.moving < 0) {
                return;
            }
            this.moving++;
            if (this.moving == 14) {
                this.room.sound(this.room.spot("lift_back").pos().toCenterPos(), HotelSounds.LIFT_MOVES, SoundCategory.BLOCKS, 0.9F, this.pressed == GAP ? 1.0F : 0.85F);
            }
            if (this.moving > 14 && this.moving < 60 && this.moving % 15 == 0) {
                this.room.light(this.moving / 15 % 2 == 0);
            }
            if (this.moving == 70) {
                this.moving = -1;
                this.room.light(true);
                this.room.sound(this.room.spot("lift_back").pos().toCenterPos(), HotelSounds.LIFT_DING, SoundCategory.BLOCKS, 0.9F, this.pressed == GAP ? 1.0F : 0.7F);
                if (this.pressed == GAP) {
                    this.through = true;
                    this.doors("lift_back", true);
                } else {
                    // the same corridor, though something in it is not as it was
                    this.doors("lift_front", true);
                    Scares.now(this.room, 4);
                    for (Lodger l : this.room.here()) {
                        Tremble.fright(l, 8.0F);
                    }
                }
            }
        }

        @Override
        protected boolean opens(Lodger l, RoomDoor door) {
            return this.through || door != this.room.exit;
        }
    }
}
