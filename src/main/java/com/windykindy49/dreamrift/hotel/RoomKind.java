package com.windykindy49.dreamrift.hotel;

import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;

/** Whoever runs a room: what is untrue in it, and what comes of believing it. One of these is made for every room that is built. */
public abstract class RoomKind {
    public Room room;

    /** The room has just been laid. */
    protected void built() {
    }

    /** Every tick for as long as the room stands, whether anybody is in it or not. */
    protected void stands() {
    }

    /** Every tick while somebody of the company is in it. */
    protected void tick() {
    }

    /** Somebody has come in; {@code first} is true once in the life of the room. */
    protected void entered(Lodger l, boolean first) {
    }

    protected void left(Lodger l) {
    }

    /** Something in the room is touched. Returns true if that was all there was to it. */
    protected boolean used(Lodger l, BlockPos pos, BlockState state, BlockHitResult hit, Hand hand) {
        return false;
    }

    /** Something in the room is struck. */
    protected boolean struck(Lodger l, BlockPos pos, BlockState state) {
        return false;
    }

    /** Somebody lays a hand on one who looks like one of them. */
    protected void likeness(Lodger l, com.windykindy49.dreamrift.hotel.entity.EchoEntity of) {
    }

    public final void touched(Lodger l, com.windykindy49.dreamrift.hotel.entity.EchoEntity of) {
        this.likeness(l, of);
    }

    /** Whether the way on opens to this guest now. A room that says no says so in its own way. */
    protected boolean opens(Lodger l, RoomDoor door) {
        return true;
    }

    /** One of the doors has been opened that is not simply the way on. */
    protected void opened(Lodger l, RoomDoor door) {
    }

    /** The room is being taken down. */
    protected void closed() {
    }

    /** Whether the staff of the hotel may come in here on their own account. */
    protected boolean visited() {
        return true;
    }

    /** Whether a supper can be brought here: the way back is where it was, and nothing else goes on that hangs on it. */
    protected boolean served() {
        return false;
    }

    /** A place where one can sit in peace: hands stop shaking, and nothing comes in. */
    protected boolean safe() {
        return false;
    }

    public final boolean isSafe() {
        return this.safe();
    }

    protected ItemStack found(ItemStack stack) {
        return Found.mark(stack, this.room.stay);
    }
}
