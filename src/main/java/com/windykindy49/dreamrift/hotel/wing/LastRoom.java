package com.windykindy49.dreamrift.hotel.wing;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtFloat;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;

import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.hotel.Found;
import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelGuest;
import com.windykindy49.dreamrift.hotel.HotelNet;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.RoomDoor;
import com.windykindy49.dreamrift.hotel.RoomKind;
import com.windykindy49.dreamrift.hotel.entity.HotelCatEntity;

/**
 * The corridor behind number 1312, and beside it the thirteenth number of them all: whose it is, the postcards tell. One comes in as one does after every twelfth, by
 * standing still. A cat sleeps on the bed, and on the table by it lies what is not to be had anywhere else.
 */
public class LastRoom extends RoomKind {
    /** For how long one has to stand still, in ticks: as long as below. */
    private static final int STILL = 260;
    private final List<Entity> shown = new ArrayList<>();
    private RoomDoor door;
    private int comes = -1;

    @Override
    protected boolean visited() {
        return false;
    }

    /** What lies there for this guest: the last postcard, and the tag; each once. */
    private static boolean due(HotelGuest g) {
        return !g.raw().getBoolean("wingTag");
    }

    @Override
    protected void built() {
        HotelCatEntity.put(this.room, HotelCatEntity.SLEEPS);
        boolean any = false;
        for (Lodger l : this.room.stay.lodgers.values()) {
            any |= l.player() != null && due(l.guest());
        }
        Room.Place at = this.room.spot("curio");
        if (any && at != null) {
            this.show(at.pos(), Postcards.of(Postcards.LAST), -0.2, 0.62F);
            this.show(at.pos(), new ItemStack(WingThings.TAG), 0.22, 0.5F);
        }
    }

    private void show(BlockPos p, ItemStack stack, double aside, float size) {
        Entity e = EntityType.ITEM_DISPLAY.create(this.room.world());
        NbtCompound n = new NbtCompound(), how = new NbtCompound();
        n.put("item", stack.writeNbt(new NbtCompound()));
        n.putString("item_display", "fixed");
        n.putString("billboard", "vertical");
        how.put("translation", floats(0.0F, 0.0F, 0.0F));
        how.put("scale", floats(size, size, size));
        how.put("left_rotation", floats(0.0F, 0.0F, 0.0F, 1.0F));
        how.put("right_rotation", floats(0.0F, 0.0F, 0.0F, 1.0F));
        n.put("transformation", how);
        e.readNbt(n);
        e.refreshPositionAndAngles(p.getX() + 0.5, p.getY() + 0.36, p.getZ() + 0.5 + aside, 0.0F, 0.0F);
        this.room.world().spawnEntity(e);
        this.shown.add(e);
    }

    private static NbtList floats(float... all) {
        NbtList out = new NbtList();
        for (float f : all) {
            out.add(NbtFloat.of(f));
        }
        return out;
    }

    @Override
    protected void entered(Lodger l, boolean first) {
        HotelNet.sky(l.player(), HotelNet.STARS);
    }

    /** On which side of the wall they are: before it, in the corridor, or behind it. */
    private boolean corridor(ServerPlayerEntity p) {
        return (p.getX() - this.room.spot("thirteen").pos().getX() - 0.5) * this.room.spot("thirteen").facing().getOffsetX() < -0.5;
    }

    public boolean open() {
        return this.door != null;
    }

    @Override
    protected void tick() {
        Room.Place w = this.room.spot("thirteen");
        if (this.door != null) {
            for (Lodger l : this.room.here()) {
                if (!this.corridor(l.player()) && !l.guest().raw().getBoolean("wingThirteen")) {
                    // somebody has been in the room that is not there: they may live in it, if they like
                    l.guest().raw().putBoolean("wingThirteen", true);
                    DreamerState.of(l.player().getServer()).markDirty();
                    Hotel.learn(l.player(), "wing_thirteen");
                    Hotel.grant(l.player(), "wing_1313");
                }
            }
            return;
        }
        if (this.comes >= 0) {
            if (++this.comes == 8) {
                this.door = this.room.door(w.pos(), w.facing(), RoomDoor.Role.SIDE, Integer.toString(this.room.number + 1));
                this.door.glow = true;
                this.door.show();
                this.room.light(true);
            }
            return;
        }
        for (Lodger l : this.room.here()) {
            if (!this.corridor(l.player()) || l.still < 60) {
                continue;
            }
            if (l.still % 20 == 0) {
                this.room.sound(w.pos().toCenterPos(), HotelSounds.CLOCK_TICKS, SoundCategory.BLOCKS, 0.3F + l.still / 400.0F, 1.0F);
            }
            if (l.still >= STILL) {
                this.comes = 0;
                this.room.light(false);
                this.room.sound(l.player().getPos(), HotelSounds.LAMP_BLINKS, SoundCategory.BLOCKS, 0.9F, 0.8F);
                return;
            }
        }
    }

    @Override
    protected boolean used(Lodger l, BlockPos pos, BlockState st, BlockHitResult hit, Hand hand) {
        Room.Place at = this.room.spot("curio");
        if (at == null || !pos.equals(at.pos()) && !pos.equals(at.pos().down()) || this.corridor(l.player())) {
            return false;
        }
        HotelGuest g = l.guest();
        if (!due(g) || !Gifts.room(l.player(), 2)) {
            return true;
        }
        g.raw().putBoolean("wingTag", true);
        DreamerState.of(l.player().getServer()).markDirty();
        this.room.give(l.player(), Found.keep(Postcards.of(Postcards.LAST)));
        this.room.give(l.player(), Found.keep(new ItemStack(WingThings.TAG)));
        this.room.sound(at.pos().toCenterPos(), HotelSounds.RIGHT, SoundCategory.PLAYERS, 0.9F, 0.9F);
        Hotel.learn(l.player(), "wing_tag");
        for (Lodger o : this.room.here()) {
            if (due(o.guest())) {
                return true;
            }
        }
        this.closed();
        return true;
    }

    @Override
    protected void closed() {
        this.shown.forEach(Entity::discard);
        this.shown.clear();
    }
}
