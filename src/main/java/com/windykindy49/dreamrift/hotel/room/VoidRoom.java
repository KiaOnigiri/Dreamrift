package com.windykindy49.dreamrift.hotel.room;

import com.windykindy49.dreamrift.hotel.HotelBlocks;
import com.windykindy49.dreamrift.hotel.HotelNet;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.RoomKind;
import com.windykindy49.dreamrift.hotel.Tremble;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.block.Blocks;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/**
 * Doors hang among the stars, and there is no floor. There is one under whoever does not look down for it: it comes a step ahead of the foot and goes
 * again behind the heel. Whoever looks down sees that there is nothing there, and there is nothing there.
 */
public class VoidRoom extends RoomKind {
    /** From this angle below the level one is looking down, in degrees; and for so many ticks the floor bears a glance. */
    public static float DOWN = 42.0F;
    public static int GLANCE = 5;
    private final Map<BlockPos, Integer> floor = new HashMap<>();
    private final Map<Lodger, Integer> looking = new HashMap<>();

    @Override
    protected boolean visited() {
        return false;
    }

    @Override
    protected void built() {
        // behind some of the doors out there somebody is awake
        for (com.windykindy49.dreamrift.hotel.RoomDoor d : this.room.doors) {
            d.glow |= d.role == com.windykindy49.dreamrift.hotel.RoomDoor.Role.SHUT && this.room.random.nextInt(2) == 0;
        }
    }

    @Override
    protected void entered(Lodger l, boolean first) {
        HotelNet.sky(l.player(), HotelNet.STARS);
    }

    @Override
    protected void left(Lodger l) {
        this.looking.remove(l);
        if (l.player() != null && l.room != null && l.room.order > this.room.order) {
            Untrue.solved(l, "void");
        }
    }

    /** Whether there is meant to be nothing here: within the room, between its two thresholds. */
    private boolean over(BlockPos p) {
        Room.Place a = this.room.spot("void_from"), b = this.room.spot("void_to");
        return p.getZ() >= a.pos().getZ() && p.getZ() <= b.pos().getZ() && p.getX() > this.room.at.getX() && p.getX() < this.room.at.getX() + this.room.plan.sx - 1;
    }

    @Override
    protected void tick() {
        int now = this.room.age;
        int level = this.room.spot("void_from").pos().getY();
        for (Lodger l : this.room.here()) {
            ServerPlayerEntity p = l.player();
            if (p.getY() < level - 7.0 && !l.crossing()) {
                Tremble.fright(l, 16.0F);
                this.room.sound(p.getPos(), HotelSounds.WRONG, SoundCategory.AMBIENT, 0.8F, 1.0F);
                l.stay.carry(l, this.room, Vec3d.ofBottomCenter(this.room.entrance()), 0.0F, HotelNet.DARK, null);
                continue;
            }
            int looks = p.getPitch() > DOWN ? this.looking.merge(l, 1, Integer::sum) : 0;
            if (looks == 0) {
                this.looking.put(l, 0);
            }
            boolean down = looks > GLANCE;
            // under the feet, and a step on in the way they are going
            for (int i = 0; i < 3; i++) {
                double x = p.getX() + l.step.x * i * 5.0, z = p.getZ() + l.step.z * i * 5.0;
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        BlockPos b = new BlockPos((int)Math.floor(x + dx * 0.45), level, (int)Math.floor(z + dz * 0.45));
                        if (!this.over(b)) {
                            continue;
                        }
                        if (!down && p.getY() > level + 0.4 && p.getY() < level + 2.6) {
                            if (this.room.world().getBlockState(b).isAir()) {
                                this.room.set(b, HotelBlocks.VOID_FLOOR.getDefaultState());
                                if (this.room.random.nextInt(4) == 0) {
                                    this.room.sound(b.toCenterPos(), HotelSounds.UNFOLDS, SoundCategory.BLOCKS, 0.35F, 1.1F + this.room.random.nextFloat() * 0.3F);
                                }
                            }
                            if (this.room.world().getBlockState(b).isOf(HotelBlocks.VOID_FLOOR)) {
                                this.floor.put(b, now);
                            }
                        } else if (down && i == 0 && this.floor.containsKey(b) && !this.borne(b, l)) {
                            this.floor.put(b, -100);
                        }
                    }
                }
            }
        }
        for (Iterator<Map.Entry<BlockPos, Integer>> it = this.floor.entrySet().iterator(); it.hasNext();) {
            Map.Entry<BlockPos, Integer> e = it.next();
            if (now - e.getValue() > 16) {
                if (this.room.world().getBlockState(e.getKey()).isOf(HotelBlocks.VOID_FLOOR)) {
                    this.room.set(e.getKey(), Blocks.AIR.getDefaultState());
                }
                it.remove();
            }
        }
    }

    /** Whether somebody else, who does not look down, stands on it. */
    private boolean borne(BlockPos b, Lodger but) {
        for (Lodger l : this.room.here()) {
            if (l != but && this.looking.getOrDefault(l, 0) <= GLANCE && l.player().getBlockPos().down().getManhattanDistance(b) <= 1) {
                return true;
            }
        }
        return false;
    }

    public int tiles() {
        return this.floor.size();
    }
}
