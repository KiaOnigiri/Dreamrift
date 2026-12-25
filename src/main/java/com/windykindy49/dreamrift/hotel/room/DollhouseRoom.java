package com.windykindy49.dreamrift.hotel.room;

import com.windykindy49.dreamrift.hotel.HotelBlocks;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.RoomDoor;
import com.windykindy49.dreamrift.hotel.RoomKind;
import com.windykindy49.dreamrift.hotel.Tremble;
import com.windykindy49.dreamrift.hotel.block.Fittings;
import net.minecraft.block.BlockState;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/**
 * A model of this very room stands on the table, with a tiny you walking about in it. The door of the room will not open. The door of the model does,
 * and what is done to the one is done to the other.
 */
public class DollhouseRoom extends RoomKind {
    /** How much of its block the model takes up, and how high over the bottom of the block its floor is. */
    public static final float WIDE = 14.0F / 16.0F, BASE = 2.0F / 16.0F;
    private boolean opened;

    /** How many times smaller than the room its model is. */
    public static float scale(int sx, int sz) {
        return WIDE / Math.max(sx, sz);
    }

    /** Where a point of the room is in its model. */
    public static Vec3d small(BlockPos model, int[] room, Vec3d p) {
        float k = scale(room[3], room[5]);
        return new Vec3d(model.getX() + 0.5 + (p.x - room[0] - room[3] / 2.0) * k, model.getY() + BASE + (p.y - room[1]) * k, model.getZ() + 0.5 + (p.z - room[2] - room[5] / 2.0) * k);
    }

    private int[] measures() {
        return new int[]{this.room.at.getX(), this.room.at.getY(), this.room.at.getZ(), this.room.plan.sx, this.room.plan.sy, this.room.plan.sz};
    }

    @Override
    protected void built() {
        Room.Place m = this.room.spot("model");
        if (this.room.world().getBlockEntity(m.pos()) instanceof Fittings.Face f) {
            f.set(this.measures());
        }
    }

    @Override
    protected void entered(Lodger l, boolean first) {
        com.windykindy49.dreamrift.hotel.HotelNet.sky(l.player(), com.windykindy49.dreamrift.hotel.HotelNet.NOTHING);
    }

    @Override
    protected void left(Lodger l) {
        if (l.player() != null && l.room != null && l.room.order > this.room.order) {
            Untrue.solved(l, "dollhouse");
        }
    }

    @Override
    protected boolean opens(Lodger l, RoomDoor door) {
        if (door == this.room.exit && !this.opened) {
            // it has a handle, and the handle is painted on
            door.rattle();
            return false;
        }
        return true;
    }

    /** How far off the line of sight a point is. */
    private static double off(Vec3d eye, Vec3d look, Vec3d p) {
        Vec3d d = p.subtract(eye);
        double along = d.dotProduct(look);
        return along < 0.0 ? 99.0 : d.subtract(look.multiply(along)).length();
    }

    @Override
    protected boolean used(Lodger l, BlockPos pos, BlockState st, BlockHitResult hit, Hand hand) {
        if (!st.isOf(HotelBlocks.DOLLHOUSE)) {
            return false;
        }
        ServerPlayerEntity p = l.player();
        int[] m = this.measures();
        float k = scale(m[3], m[5]);
        Vec3d eye = p.getEyePos(), look = p.getRotationVec(1.0F);
        Vec3d door = small(pos, m, this.room.exit.middle());
        if (off(eye, look, door) < k * 1.5) {
            this.open(p);
            return true;
        }
        for (Lodger o : this.room.here()) {
            ServerPlayerEntity q = o.player();
            if (off(eye, look, small(pos, m, q.getPos().add(0.0, 0.9, 0.0))) < k * 1.1) {
                // a finger as big as a house comes down out of the dark
                Vec3d push = Vec3d.fromPolar(0.0F, this.room.random.nextFloat() * 360.0F);
                q.setVelocity(push.x * 0.5, 0.34, push.z * 0.5);
                q.velocityModified = true;
                this.room.sound(q.getPos(), HotelSounds.WRONG, SoundCategory.PLAYERS, 0.8F, 0.6F);
                Tremble.fright(o, 10.0F);
                com.windykindy49.dreamrift.hotel.Hotel.grant(p, "poked");
                return true;
            }
        }
        // a knuckle on the roof of the model is a knuckle on the roof
        this.room.sound(this.room.space().getCenter().add(0.0, this.room.plan.sy, 0.0), HotelSounds.KNOCK, SoundCategory.BLOCKS, 2.0F, 0.5F);
        Tremble.fright(l, 4.0F);
        return true;
    }

    /** The tiny door opens, and so does the door. */
    public void open(ServerPlayerEntity p) {
        this.opened = true;
        this.room.exit.open();
        this.room.sound(p.getPos(), HotelSounds.DOOR_OPENS, SoundCategory.BLOCKS, 0.4F, 2.0F);
        this.room.sound(p.getPos(), HotelSounds.RIGHT, SoundCategory.AMBIENT, 0.6F, 1.0F);
    }
}
