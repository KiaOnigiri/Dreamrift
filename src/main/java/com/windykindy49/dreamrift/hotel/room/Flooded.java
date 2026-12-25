package com.windykindy49.dreamrift.hotel.room;

import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelBlocks;
import com.windykindy49.dreamrift.hotel.HotelEntities;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.RoomKind;
import com.windykindy49.dreamrift.hotel.entity.OversleeperEntity;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** The flooded floor: a downpour that stands in the air as long as the clock does, and rooms full of those who have overslept. */
public final class Flooded {
    /** For how long the clock goes when it is wound, and with it the rain, in ticks. */
    public static int GOES = 100;

    private Flooded() {
    }

    // ------------------------------------------------------------------------------------------------ the downpour

    /** It was raining indoors when the clock stopped, and every drop hangs where it was. One can step from one to the next. Whoever winds the clock has five seconds of rain, and then other drops. */
    public static final class Downpour extends RoomKind {
        /** Of a hundred cells of air, in how many small drops hang. */
        private static final int DENSE = 7;
        private boolean second;
        private int runs = -1;
        private final List<BlockPos> hung = new ArrayList<>();

        @Override
        protected boolean visited() {
            return false;
        }

        @Override
        protected void built() {
            this.hang();
        }

        @Override
        protected void entered(Lodger l, boolean first) {
            if (first) {
                this.room.sound(this.room.space().getCenter(), HotelSounds.RAIN_STOPS, SoundCategory.AMBIENT, 1.2F, 0.9F);
            }
        }

        @Override
        protected void left(Lodger l) {
            if (l.player() != null && l.room != null && l.room.order > this.room.order) {
                Untrue.solved(l, "downpour");
            }
        }

        /** Hangs the drops: those one can stand on in their order, and small ones all about. */
        private void hang() {
            BlockState drop = HotelBlocks.DROP.getDefaultState(), small = HotelBlocks.DRIZZLE.getDefaultState();
            for (Room.Place p : this.room.spots(this.second ? "drop_b" : "drop_a")) {
                this.room.set(p.pos(), drop);
                this.hung.add(p.pos());
            }
            int w = this.room.plan.sx, h = this.room.plan.sy, d = this.room.plan.sz;
            for (int i = 0; i < w * h * d * DENSE / 100; i++) {
                BlockPos p = this.room.at.add(1 + this.room.random.nextInt(w - 2), 4 + this.room.random.nextInt(h - 6), 4 + this.room.random.nextInt(d - 6));
                if (this.room.world().getBlockState(p).isAir()) {
                    this.room.set(p, small);
                    this.hung.add(p);
                }
            }
        }

        @Override
        protected boolean used(Lodger l, BlockPos pos, BlockState state, BlockHitResult hit, Hand hand) {
            Room.Place c = this.room.spot("clock");
            if (c == null || !state.isOf(HotelBlocks.CLOCK) || !pos.equals(c.pos())) {
                return false;
            }
            if (this.runs < 0) {
                this.runs = 0;
                this.room.sound(pos.toCenterPos(), HotelSounds.CLOCK_WOUND, SoundCategory.BLOCKS, 1.0F, 1.0F);
            }
            return true;
        }

        @Override
        protected void tick() {
            // whoever has fallen in is helped out where the stairs are; the water does no harm
            if (this.runs < 0) {
                return;
            }
            Box b = this.room.space();
            if (this.runs == 16) {
                for (BlockPos p : this.hung) {
                    BlockState st = this.room.world().getBlockState(p);
                    if (st.isOf(HotelBlocks.DROP) || st.isOf(HotelBlocks.DRIZZLE)) {
                        this.room.set(p, Blocks.AIR.getDefaultState());
                    }
                }
                this.hung.clear();
                this.room.sound(b.getCenter(), HotelSounds.RAIN_RUNS, SoundCategory.WEATHER, 2.0F, 1.0F);
            }
            if (this.runs > 16 && this.runs < 16 + GOES) {
                Vec3d c = b.getCenter();
                this.room.world().spawnParticles(ParticleTypes.FALLING_WATER, c.x, b.maxY - 3.0, c.z, 46, b.getXLength() * 0.22, 3.0, b.getZLength() * 0.22, 0.0);
                this.room.world().spawnParticles(ParticleTypes.RAIN, c.x, b.minY + 3.0, c.z, 20, b.getXLength() * 0.22, 0.1, b.getZLength() * 0.22, 0.0);
                if ((this.runs - 16) % 20 == 0) {
                    Room.Place k = this.room.spot("clock");
                    this.room.sound(k.pos().toCenterPos(), HotelSounds.CLOCK_TICKS, SoundCategory.BLOCKS, 1.4F, 1.0F);
                }
            }
            if (++this.runs >= 16 + GOES) {
                this.runs = -1;
                this.second = !this.second;
                this.hang();
                this.room.sound(b.getCenter(), HotelSounds.RAIN_STOPS, SoundCategory.AMBIENT, 1.4F, 1.0F);
            }
        }

        /** Whether the drops hang in their second order. */
        public boolean second() {
            return this.second;
        }

        public boolean running() {
            return this.runs >= 0;
        }
    }

    // ------------------------------------------------------------------------------------------------ those who have overslept

    /** A room where nobody has got up for years. */
    public static final class Sleepers extends RoomKind {
        private final List<OversleeperEntity> all = new ArrayList<>();

        @Override
        protected boolean visited() {
            return false;
        }

        @Override
        protected void built() {
            for (Room.Place p : this.room.spots("oversleeper")) {
                this.all.add(seat(this.room, p, false));
            }
            this.all.addAll(afloat(this.room, 100, false));
        }

        @Override
        protected void left(Lodger l) {
            ServerPlayerEntity p = l.player();
            if (p != null && l.room != null && l.room.order > this.room.order && this.all.stream().allMatch(OversleeperEntity::isAsleep)) {
                Hotel.grant(p, "let_them_sleep");
            }
        }

        public List<OversleeperEntity> all() {
            return this.all;
        }
    }

    /** Puts one into his armchair, whichever way it looks. */
    static OversleeperEntity seat(Room r, Room.Place p, boolean lesson) {
        OversleeperEntity e = r.spawn(HotelEntities.OVERSLEEPER, Vec3d.ofBottomCenter(p.pos()).add(0.0, 0.42, 0.0), 0.0F);
        return e.asleep(OversleeperEntity.CHAIR, p.facing(), false, lesson);
    }

    /** In so many of a hundred of the beds that float in a room somebody hangs. */
    static List<OversleeperEntity> afloat(Room r, int chance, boolean lesson) {
        List<OversleeperEntity> out = new ArrayList<>();
        for (Room.Place p : r.spots("floating")) {
            if (p.arg().isEmpty() && r.random.nextInt(100) < chance) {
                // (his head on the pillow, the bed over him)
                Direction to = p.facing();
                OversleeperEntity e = r.spawn(HotelEntities.OVERSLEEPER, Vec3d.ofBottomCenter(p.pos()).subtract(to.getOffsetX() * 0.5, 0.12, to.getOffsetZ() * 0.5), 0.0F);
                out.add(e.asleep(OversleeperEntity.AFLOAT, to, false, lesson));
            }
        }
        return out;
    }
}
