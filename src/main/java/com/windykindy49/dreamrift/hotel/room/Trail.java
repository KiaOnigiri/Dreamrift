package com.windykindy49.dreamrift.hotel.room;

import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.block.HotelLamp;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.block.BlockState;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/**
 * After lights out the lamps of the house burn only where one has been. A room lies in the dark; whoever comes near a lamp has it burn, and it goes on burning behind them. One lamp at a time and
 * not one every tick: light is the dearest thing there is on a server.
 */
public final class Trail {
    /** How near a guest has to come, along the floor; and how many ticks at least lie between two lamps. */
    public static double NEAR = 3.5;
    public static int EVERY = 3;
    private final Room room;
    /** The lamps that do not burn, each with the tick from which on it may. */
    private final Map<BlockPos, Integer> out = new LinkedHashMap<>();
    private int ticks, last = -100;
    /** Told where a lamp has come on. */
    private java.util.function.Consumer<BlockPos> tells;

    public Trail(Room room) {
        this.room = room;
    }

    public void tells(java.util.function.Consumer<BlockPos> to) {
        this.tells = to;
    }

    /** A lamp is out, and stays so for at least so many ticks. */
    public void out(BlockPos p, int hold) {
        this.out.put(p, this.ticks + hold);
    }

    /** Puts out a lamp that burns. */
    public void douse(BlockPos p, int hold) {
        BlockState st = this.room.world().getBlockState(p);
        if (!this.out.containsKey(p) && st.getBlock() instanceof HotelLamp && HotelLamp.lit(st, false) != st) {
            this.room.light(p, false);
            this.room.sound(p.toCenterPos(), HotelSounds.LAMP_BLINKS, SoundCategory.BLOCKS, 0.6F, 0.85F);
            this.out(p, hold);
        }
    }

    public boolean burns(BlockPos p) {
        return !this.out.containsKey(p);
    }

    /** How many lamps do not burn yet. */
    public int dark() {
        return this.out.size();
    }

    /** The cart takes the light along: whatever burns over its way goes out behind it, one after another. */
    public void passed(Vec3d at) {
        if (this.ticks - this.last < 2) {
            return;
        }
        for (BlockPos p : this.room.lamps) {
            double dx = p.getX() + 0.5 - at.x, dz = p.getZ() + 0.5 - at.z;
            if (dx * dx + dz * dz < 12.0 && this.burns(p)) {
                this.last = this.ticks;
                this.douse(p, 70);
                return;
            }
        }
    }

    public void tick() {
        this.ticks++;
        if (this.out.isEmpty() || this.ticks - this.last < EVERY || this.room.closed()) {
            return;
        }
        BlockPos best = null;
        double near = NEAR * NEAR;
        for (Lodger l : this.room.here()) {
            if (l.crossing() || l.player().isSpectator()) {
                continue;
            }
            Vec3d at = l.player().getPos();
            for (Map.Entry<BlockPos, Integer> e : this.out.entrySet()) {
                BlockPos p = e.getKey();
                double dx = p.getX() + 0.5 - at.x, dz = p.getZ() + 0.5 - at.z, d = dx * dx + dz * dz;
                if (d < near && e.getValue() <= this.ticks && p.getY() - at.y < 9.0 && p.getY() - at.y > -3.0) {
                    near = d;
                    best = p;
                }
            }
        }
        if (best != null) {
            this.last = this.ticks;
            this.out.remove(best);
            this.room.light(best, true);
            this.room.sound(best.toCenterPos(), HotelSounds.LAMP_CLICK, SoundCategory.BLOCKS, 0.35F, 1.0F + this.room.random.nextFloat() * 0.12F);
            if (this.tells != null) {
                this.tells.accept(best);
            }
        }
    }
}
