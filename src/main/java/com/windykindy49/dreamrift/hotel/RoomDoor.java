package com.windykindy49.dreamrift.hotel;

import com.windykindy49.dreamrift.hotel.block.HotelDoorBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** A door in a room of the hotel: what stands on it, where it leads, and whether it will open. */
public final class RoomDoor {
    public enum Role {
        /** The way on. */
        ON,
        /** Says what the true one says, and leads back. */
        LIAR,
        /** Never opens: somebody lives there. */
        SHUT,
        /** Leads into a side room of the same room. */
        SIDE
    }

    public final Room room;
    public final BlockPos pos;
    public final Direction facing;
    public Role role;
    public String number = "";
    public boolean locked, open, glow, feet;
    /** Ticks since it was opened. */
    public int openFor;
    /** The fear that holds behind it, "" for none; and whether it is opened by one of the house's own, for whom it makes no sound. */
    public String fear = "";
    public boolean hush;
    /** What hangs on its handle: "" for nothing, "quiet" for Do not disturb, "tidy" for Please make up the room. */
    public String sign = "";
    boolean gone;
    /** Who has a hand on its handle while the room behind it is being finished, and for how long already. */
    Lodger asked;
    int askedFor;

    RoomDoor(Room room, BlockPos pos, Direction facing, Role role, String number) {
        this.room = room;
        this.pos = pos;
        this.facing = facing;
        this.role = role;
        this.number = number;
    }

    public ServerWorld world() {
        return this.room.stay.world;
    }

    /** Hangs the door itself. */
    void hang(Block kind, DoorHinge hinge) {
        this.hang(kind.getDefaultState().with(DoorBlock.HINGE, hinge));
    }

    /** Hangs it, or hangs it again where it was taken down. */
    public void hang(BlockState as) {
        BlockState st = as.with(DoorBlock.FACING, this.facing).with(DoorBlock.OPEN, false);
        this.world().setBlockState(this.pos, st.with(DoorBlock.HALF, DoubleBlockHalf.LOWER), Works.FLAGS);
        this.world().setBlockState(this.pos.up(), st.with(DoorBlock.HALF, DoubleBlockHalf.UPPER), Works.FLAGS);
        this.gone = false;
        this.show();
    }

    /** Takes the door out of the wall and leaves the wall there. */
    void remove(BlockState low, BlockState high) {
        this.world().setBlockState(this.pos.up(), high, Works.FLAGS);
        this.world().setBlockState(this.pos, low, Works.FLAGS);
        this.gone = true;
        this.open = false;
    }

    public void setGone(boolean gone) {
        this.gone = gone;
        this.open = false;
    }

    public boolean hangs() {
        return !this.gone;
    }

    /** Puts what the door says on the door. */
    public void show() {
        if (this.world().getBlockEntity(this.pos) instanceof HotelDoorBlock.Entity e) {
            e.set(this.number, HotelDoorBlock.ROOM, this.glow, this.feet);
            com.windykindy49.dreamrift.core.Fear f = this.fear.isEmpty() ? null : com.windykindy49.dreamrift.core.Fear.byId(this.fear);
            if (e.fear != (f == null ? 0 : f.ordinal() + 1)) {
                e.warn(f == null ? 0 : f.ordinal() + 1);
            }
        }
    }

    public Vec3d middle() {
        return new Vec3d(this.pos.getX() + 0.5, this.pos.getY() + 1.0, this.pos.getZ() + 0.5);
    }

    public void sound(SoundEvent sound, float volume, float pitch) {
        this.world().playSound(null, this.pos.getX() + 0.5, this.pos.getY() + 1.0, this.pos.getZ() + 0.5, sound, SoundCategory.BLOCKS, volume, pitch);
    }

    public void open() {
        if (!this.open && !this.gone) {
            this.open = true;
            this.openFor = 0;
            this.swing();
            if (!this.hush) {
                this.sound(HotelSounds.DOOR_OPENS, 0.8F, 0.95F + this.room.random.nextFloat() * 0.1F);
            }
        }
    }

    public void close() {
        if (this.open) {
            this.open = false;
            this.openFor = 0;
            this.swing();
            if (!this.hush) {
                this.sound(HotelSounds.DOOR_CLOSES, 0.7F, 0.95F + this.room.random.nextFloat() * 0.1F);
            }
            this.hush = false;
        }
    }

    private void swing() {
        for (BlockPos p : new BlockPos[]{this.pos, this.pos.up()}) {
            BlockState st = this.world().getBlockState(p);
            if (st.getBlock() instanceof HotelDoorBlock) {
                this.world().setBlockState(p, st.with(DoorBlock.OPEN, this.open), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            }
        }
    }

    /** Somebody is on the other side: so many knocks shake the door. */
    public void knock(int strength) {
        this.sound(HotelSounds.KNOCKS, 1.0F, 0.95F);
        this.shake(strength);
    }

    /** It is tried and does not open. */
    public void rattle() {
        this.sound(HotelSounds.DOOR_LOCKED, 0.8F, 0.95F + this.room.random.nextFloat() * 0.1F);
        this.shake(1);
    }

    public void shake(int strength) {
        this.world().addSyncedBlockEvent(this.pos, this.world().getBlockState(this.pos).getBlock(), HotelDoorBlock.SHAKE, strength);
    }
}
