package com.windykindy49.dreamrift.hotel.room;

import com.google.gson.JsonArray;
import com.windykindy49.dreamrift.hotel.HotelEntities;
import com.windykindy49.dreamrift.hotel.HotelNet;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.RoomKind;
import com.windykindy49.dreamrift.hotel.Tremble;
import com.windykindy49.dreamrift.hotel.entity.MatronEntity;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.JsonHelper;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/** The floor after lights out: a hall with one light for all its lamps, and a dormitory where the Matron is on watch. (That its lamps burn only where one has been is the affair of {@link Trail}.) */
public final class Night {
    private Night() {
    }

    // ------------------------------------------------------------------------------------------------ one light for all

    /**
     * There is only as much light in this hall as one lamp needs, and there is a floor only where there is light. Whoever lights the next lamp puts out the last, and with it the boards about it.
     * Of a company each has a light of their own.
     */
    public static final class OneLamp extends RoomKind {
        /** How far the light of a lamp carries, and for how long the boards hold when it is gone, in ticks. */
        public static double CARRIES = 4.45;
        public static int HOLDS = 17;
        private final List<BlockPos> lamps = new ArrayList<>();
        private final List<List<BlockPos>> about = new ArrayList<>();
        private final Map<BlockPos, BlockState> boards = new HashMap<>();
        /** The lamps that burn, the oldest first. */
        private final Deque<Integer> burning = new ArrayDeque<>();
        /** Boards that are coming, and those that are going, with the tick at which they are gone. */
        private final Deque<BlockPos> coming = new ArrayDeque<>();
        private final Map<BlockPos, Integer> going = new LinkedHashMap<>();
        private int lit;

        @Override
        protected boolean visited() {
            return false;
        }

        @Override
        protected void built() {
            JsonArray s = JsonHelper.getArray(this.room.plan.args, "span");
            int y = JsonHelper.getInt(this.room.plan.args, "level", 0);
            for (int x = s.get(0).getAsInt(); x <= s.get(2).getAsInt(); x++) {
                for (int z = s.get(1).getAsInt(); z <= s.get(3).getAsInt(); z++) {
                    BlockPos p = this.room.pos(x, y, z);
                    BlockState st = this.room.world().getBlockState(p);
                    if (!st.isAir()) {
                        this.boards.put(p, st);
                        this.room.set(p, Blocks.AIR.getDefaultState());
                    }
                }
            }
            for (Room.Place p : this.room.spots("lamp")) {
                this.lamps.add(p.pos());
                List<BlockPos> near = new ArrayList<>();
                for (BlockPos b : this.boards.keySet()) {
                    double dx = b.getX() - p.pos().getX(), dz = b.getZ() - p.pos().getZ();
                    if (dx * dx + dz * dz < CARRIES * CARRIES) {
                        near.add(b);
                    }
                }
                near.sort(Comparator.comparingDouble(b -> b.getSquaredDistance(p.pos())));
                this.about.add(near);
                this.room.light(p.pos(), false);
            }
            this.light(0);
        }

        @Override
        protected void left(Lodger l) {
            if (l.player() != null && l.room != null && l.room.order > this.room.order) {
                Untrue.solved(l, "one_lamp");
            }
        }

        private void light(int i) {
            if (this.burning.contains(i)) {
                return;
            }
            this.lit++;
            this.burning.addLast(i);
            this.room.light(this.lamps.get(i), true);
            this.room.sound(this.lamps.get(i).toCenterPos(), HotelSounds.LAMP_CLICK, SoundCategory.BLOCKS, 0.9F, 1.0F);
            this.coming.addAll(this.about.get(i));
            this.about.get(i).forEach(this.going::remove);
            while (this.burning.size() > Math.max(1, this.room.here().size())) {
                int old = this.burning.pollFirst();
                this.room.light(this.lamps.get(old), false);
                this.room.sound(this.lamps.get(old).toCenterPos(), HotelSounds.LAMP_BLINKS, SoundCategory.BLOCKS, 0.7F, 0.9F);
                Set<BlockPos> held = new HashSet<>();
                this.burning.forEach(k -> held.addAll(this.about.get(k)));
                int n = 0;
                List<BlockPos> gone = this.about.get(old);
                for (int k = gone.size() - 1; k >= 0; k--) {
                    if (!held.contains(gone.get(k))) {
                        this.going.putIfAbsent(gone.get(k), this.room.stay.ticks + HOLDS + n++ / 8);
                    }
                }
                this.coming.removeIf(b -> !held.contains(b));
            }
        }

        @Override
        protected boolean used(Lodger l, BlockPos pos, BlockState state, BlockHitResult hit, Hand hand) {
            int i = this.lamps.indexOf(pos);
            if (i < 0) {
                return false;
            }
            this.light(i);
            return true;
        }

        @Override
        protected void stands() {
            for (int k = 0; k < 7 && !this.coming.isEmpty(); k++) {
                BlockPos b = this.coming.pollFirst();
                if (this.room.world().getBlockState(b).isAir()) {
                    this.room.set(b, this.boards.get(b));
                }
            }
            int k = 0;
            for (var it = this.going.entrySet().iterator(); it.hasNext() && k < 10;) {
                Map.Entry<BlockPos, Integer> e = it.next();
                if (e.getValue() <= this.room.stay.ticks) {
                    BlockPos b = e.getKey();
                    it.remove();
                    if (!this.room.world().getBlockState(b).isAir()) {
                        this.room.set(b, Blocks.AIR.getDefaultState());
                        if (k++ % 4 == 0) {
                            this.room.world().spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, this.boards.get(b)), b.getX() + 0.5, b.getY() + 0.5, b.getZ() + 0.5, 4, 0.3, 0.2, 0.3, 0.0);
                        }
                    }
                }
            }
        }

        @Override
        protected void tick() {
            for (Lodger l : this.room.here()) {
                ServerPlayerEntity p = l.player();
                if (!l.crossing() && p.getY() < this.room.entrance().getY() - 3.5) {
                    p.fallDistance = 0.0F;
                    Tremble.fright(l, 16.0F);
                    l.stay.carry(l, this.room, Vec3d.ofBottomCenter(this.room.entrance()), 0.0F, HotelNet.DARK, () -> {
                        if (this.room.here().size() < 2) {
                            this.light(0);
                        }
                    });
                }
            }
        }

        public int lit() {
            return this.lit;
        }

        public boolean burns(int i) {
            return this.burning.contains(i);
        }
    }

    // ------------------------------------------------------------------------------------------------ the Matron on watch

    /** A dormitory in the dark. She goes up and down between the beds; and a lamp that comes on beside somebody who is up tells her where to look. */
    public static final class LightsOut extends RoomKind {
        private MatronEntity matron;

        @Override
        protected boolean visited() {
            return false;
        }

        @Override
        protected void built() {
            List<Room.Place> way = this.room.spots("beat");
            if (way.isEmpty()) {
                return;
            }
            Room.Place at = way.get(way.size() / 2);
            this.matron = this.room.spawn(HotelEntities.MATRON, at.floor(), at.facing().asRotation());
            this.matron.watch(this.room, way.stream().map(Room.Place::floor).toList());
            if (this.room.trail != null) {
                this.room.trail.tells(p -> this.matron.lamp(p.toCenterPos()));
            }
        }

        @Override
        protected void entered(Lodger l, boolean first) {
            Staff.met(l.player(), "matron");
        }

        @Override
        protected void left(Lodger l) {
            if (l.player() != null && l.room != null && l.room.order > this.room.order) {
                Untrue.solved(l, "lights_out");
            }
        }

        public MatronEntity matron() {
            return this.matron;
        }
    }
}
