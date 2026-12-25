package com.windykindy49.dreamrift.hotel.room;

import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelBlocks;
import com.windykindy49.dreamrift.hotel.HotelNet;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.RoomDoor;
import com.windykindy49.dreamrift.hotel.RoomKind;
import com.windykindy49.dreamrift.hotel.Tremble;
import com.windykindy49.dreamrift.hotel.Unseen;
import com.windykindy49.dreamrift.hotel.block.Furniture;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/**
 * The room behind your back. There is no door in any wall one looks at. It comes into the wall nobody has looked at for a while, and stays there as
 * long as somebody keeps an eye on it. The furniture, too, stands otherwise whenever one turns round.
 */
public class BehindRoom extends RoomKind {
    /** For how long nobody may have looked at a wall for the door to come there, in ticks. */
    public static int TURNED = 50;

    private static final class Wall {
        RoomDoor door;
        Unseen.Watch watch;
        BlockState low, high;
        boolean on;
    }

    private final List<Wall> walls = new ArrayList<>();
    private Wall now;
    private final List<Unseen.Watch> chairs = new ArrayList<>();
    private int moved;

    @Override
    protected void built() {
        // the way on is one of the four; it is taken out of the wall like the others until it is wanted
        this.wall(this.room.exit, true);
        for (Room.Place p : this.room.spots("wall")) {
            BlockState low = this.room.world().getBlockState(p.pos()), high = this.room.world().getBlockState(p.pos().up());
            RoomDoor d = this.room.door(p.pos(), p.facing(), RoomDoor.Role.SIDE, this.room.exit.number);
            Wall w = this.wall(d, false);
            w.low = low;
            w.high = high;
        }
        BlockState low = this.room.decor.state("dreamrift:hotel_panel_{wood}"), high = this.room.decor.state("dreamrift:hotel_wallpaper_{paper}");
        for (Wall w : this.walls) {
            if (w.on) {
                w.low = low;
                w.high = high;
            }
            take(w);
        }
        for (Room.Place p : this.room.spots("chair")) {
            this.chairs.add(this.room.watch(new Box(p.pos()).expand(0.1)));
        }
    }

    private Wall wall(RoomDoor d, boolean on) {
        Wall w = new Wall();
        w.door = d;
        w.on = on;
        Direction side = d.facing.rotateYClockwise();
        w.watch = this.room.watch(new Box(d.pos).stretch(0.0, 1.0, 0.0).expand(Math.abs(side.getOffsetX()) * 0.4, 0.2, Math.abs(side.getOffsetZ()) * 0.4));
        this.walls.add(w);
        return w;
    }

    private static void take(Wall w) {
        w.door.world().setBlockState(w.door.pos.up(), w.high, Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS);
        w.door.world().setBlockState(w.door.pos, w.low, Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS);
        w.door.setGone(true);
    }

    private void put(Wall w) {
        BlockState st = HotelBlocks.DOOR_MAHOGANY.getDefaultState();
        Block kind = net.minecraft.registry.Registries.BLOCK.get(com.windykindy49.dreamrift.Dreamrift.id("hotel_door_" + this.room.decor.value("door")));
        if (kind instanceof DoorBlock) {
            st = kind.getDefaultState();
        }
        w.door.hang(st.with(DoorBlock.HINGE, net.minecraft.block.enums.DoorHinge.LEFT));
        this.now = w;
    }

    @Override
    protected void entered(Lodger l, boolean first) {
        Quiet.sky(this.room, l);
    }

    @Override
    protected void left(Lodger l) {
        if (l.player() != null && l.room != null && l.room.order > this.room.order) {
            Untrue.solved(l, "behind");
        }
    }

    @Override
    protected void tick() {
        if (this.room.here().isEmpty()) {
            return;
        }
        if (this.now != null) {
            Wall w = this.now;
            if (w.door.open) {
                this.through(w);
                return;
            }
            // looked away from: gone
            if (w.watch.unseen >= 8) {
                take(w);
                this.now = null;
                this.room.sound(w.door.middle(), HotelSounds.CREAK, SoundCategory.AMBIENT, 0.35F, 1.3F);
            }
        } else if (this.room.age > 40) {
            Wall best = null;
            for (Wall w : this.walls) {
                if (w.watch.unseen >= TURNED && (best == null || w.watch.unseen > best.watch.unseen)) {
                    best = w;
                }
            }
            if (best != null) {
                this.put(best);
                // a latch, softly, behind one's back
                this.room.sound(best.door.middle(), HotelSounds.DOOR_CLOSES, SoundCategory.BLOCKS, 0.35F, 1.2F);
            }
        }
        // the furniture turns about when it is let out of sight
        for (Unseen.Watch c : this.chairs) {
            if (c.unseen == 30 && this.moved < 12) {
                BlockPos p = BlockPos.ofFloored(c.box.getCenter());
                BlockState st = this.room.world().getBlockState(p);
                if (st.contains(Furniture.FACING)) {
                    this.room.set(p, st.with(Furniture.FACING, st.get(Furniture.FACING).rotateYClockwise()));
                    this.moved++;
                    if (this.moved == 3) {
                        for (Lodger l : this.room.here()) {
                            Tremble.fright(l, 8.0F);
                        }
                    }
                }
            }
        }
    }

    /** Beyond a door in one of the side walls hangs a curtain; behind it, as behind any, is the next room. */
    private void through(Wall w) {
        if (w.door == this.room.exit) {
            return;
        }
        for (Lodger l : this.room.here()) {
            ServerPlayerEntity p = l.player();
            Vec3d d = p.getPos().subtract(Vec3d.ofBottomCenter(w.door.pos));
            if (!l.crossing() && Math.abs(d.x) < 0.75 && Math.abs(d.z) < 0.75 && d.x * w.door.facing.getOffsetX() + d.z * w.door.facing.getOffsetZ() > 0.1) {
                Room next = this.room.lane.after(this.room);
                if (next == null) {
                    return;
                }
                p.playSound(HotelSounds.CURTAIN, SoundCategory.PLAYERS, 0.8F, 1.0F);
                l.stay.carry(l, next, Vec3d.ofBottomCenter(next.entrance()), 0.0F, HotelNet.CURTAIN, null);
                Hotel.grant(p, "behind_side");
            }
        }
    }

    /** Where the door is now, or null. For checks. */
    public RoomDoor where() {
        return this.now == null ? null : this.now.door;
    }
}
