package com.windykindy49.dreamrift.hotel.room;

import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelItems;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.RoomDoor;
import com.windykindy49.dreamrift.hotel.RoomKind;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;

/**
 * The corridor behind the twelfth door. The next number is the fourteenth, and everybody on the staff will tell you so. Stand there for thirteen seconds
 * and do not move, and the lamps blink, and there is a door in the wallpaper. In the room behind it lie three things; each guest may take one.
 */
public class TwelveRoom extends RoomKind {
    /** For how long one has to stand still, in ticks. */
    public static int STILL = 260;
    private static final Item[] THINGS = {HotelItems.UMBRELLA, HotelItems.LIGHTER, HotelItems.HAIRPIN};
    private RoomDoor door;
    private int comes = -1;
    private final Map<BlockPos, Entity> shown = new HashMap<>();
    private final Map<BlockPos, Item> lies = new HashMap<>();
    private final Set<UUID> had = new HashSet<>();

    @Override
    protected boolean visited() {
        return false;
    }

    @Override
    protected void built() {
        List<Room.Place> places = this.room.spots("curio");
        for (int i = 0; i < places.size() && i < THINGS.length; i++) {
            BlockPos p = places.get(i).pos();
            ItemStack s = new ItemStack(THINGS[i]);
            Entity e = EntityType.ITEM_DISPLAY.create(this.room.world());
            NbtCompound n = new NbtCompound();
            n.put("item", s.writeNbt(new NbtCompound()));
            // it stands a hand above the table and turns its face to whoever looks
            n.putString("item_display", "fixed");
            n.putString("billboard", "vertical");
            NbtCompound how = new NbtCompound();
            how.put("translation", floats(0.0F, 0.0F, 0.0F));
            how.put("scale", floats(0.72F, 0.72F, 0.72F));
            how.put("left_rotation", floats(0.0F, 0.0F, 0.0F, 1.0F));
            how.put("right_rotation", floats(0.0F, 0.0F, 0.0F, 1.0F));
            n.put("transformation", how);
            e.readNbt(n);
            e.refreshPositionAndAngles(p.getX() + 0.5, p.getY() + 0.46, p.getZ() + 0.5, 0.0F, 0.0F);
            this.room.world().spawnEntity(e);
            this.shown.put(p, e);
            this.lies.put(p, THINGS[i]);
        }
    }

    private static net.minecraft.nbt.NbtList floats(float... all) {
        net.minecraft.nbt.NbtList out = new net.minecraft.nbt.NbtList();
        for (float f : all) {
            out.add(net.minecraft.nbt.NbtFloat.of(f));
        }
        return out;
    }

    @Override
    protected void entered(Lodger l, boolean first) {
        Quiet.sky(this.room, l);
    }

    /** Whether this one is in the corridor itself and not in the room beside it. */
    private boolean corridor(ServerPlayerEntity p) {
        Room.Place w = this.room.spot("thirteen");
        double off = (p.getX() - w.pos().getX() - 0.5) * w.facing().getOffsetX() + (p.getZ() - w.pos().getZ() - 0.5) * w.facing().getOffsetZ();
        return off < -0.5;
    }

    @Override
    protected void tick() {
        if (this.comes >= 0) {
            this.comes++;
            if (this.comes == 8) {
                this.put();
            }
            if (this.comes == 16) {
                this.room.light(true);
                this.comes = -1;
            }
            return;
        }
        if (this.door != null && this.door.hangs()) {
            return;
        }
        for (Lodger l : this.room.here()) {
            if (!this.corridor(l.player()) || l.still < 60 || this.had.contains(l.id)) {
                continue;
            }
            if (l.still % 20 == 0) {
                // somewhere in the wall a clock begins to be heard
                this.room.sound(this.room.spot("thirteen").pos().toCenterPos(), HotelSounds.CLOCK_TICKS, SoundCategory.BLOCKS, 0.3F + l.still / 400.0F, 1.0F);
            }
            if (l.still >= STILL) {
                this.comes = 0;
                this.room.light(false);
                this.room.sound(l.player().getPos(), HotelSounds.LAMP_BLINKS, SoundCategory.BLOCKS, 0.9F, 0.8F);
                return;
            }
        }
    }

    private void put() {
        Room.Place w = this.room.spot("thirteen");
        if (this.door == null) {
            this.door = this.room.door(w.pos(), w.facing(), RoomDoor.Role.SIDE, Integer.toString(this.room.number + 1));
        } else {
            this.door.hang(com.windykindy49.dreamrift.hotel.HotelBlocks.DOOR_MAHOGANY.getDefaultState());
        }
        this.door.glow = true;
        this.door.show();
        for (Lodger l : this.room.here()) {
            Hotel.grant(l.player(), "thirteenth");
            Untrue.solved(l, "thirteen");
        }
    }

    @Override
    protected boolean used(Lodger l, BlockPos pos, BlockState st, BlockHitResult hit, Hand hand) {
        for (BlockPos p : new ArrayList<>(this.lies.keySet())) {
            if (!pos.equals(p) && !pos.equals(p.down())) {
                continue;
            }
            if (this.had.contains(l.id)) {
                this.room.sound(p.toCenterPos(), HotelSounds.WRONG, SoundCategory.PLAYERS, 0.5F, 1.2F);
                return true;
            }
            Item i = this.lies.remove(p);
            Entity e = this.shown.remove(p);
            if (e != null) {
                e.discard();
            }
            this.had.add(l.id);
            this.room.give(l.player(), this.found(new ItemStack(i)));
            this.room.sound(p.toCenterPos(), HotelSounds.RIGHT, SoundCategory.PLAYERS, 0.8F, 1.0F);
            Hotel.learn(l.player(), "hotel_curios");
            // the others are for others: when everybody here has theirs, they are gone
            boolean all = true;
            for (Lodger o : this.room.here()) {
                all &= this.had.contains(o.id);
            }
            if (all) {
                this.crumble();
            }
            return true;
        }
        return false;
    }

    private void crumble() {
        for (Entity e : this.shown.values()) {
            this.room.world().spawnParticles(com.windykindy49.dreamrift.registry.ModParticles.DREAM_DUST, e.getX(), e.getY() + 0.2, e.getZ(), 14, 0.2, 0.2, 0.2, 0.01);
            e.discard();
        }
        this.shown.clear();
        this.lies.clear();
    }

    /** For checks: whether the door is in the wall. */
    public boolean open() {
        return this.door != null && this.door.hangs();
    }

    /** What still lies there. */
    public Map<BlockPos, Item> lies() {
        return this.lies;
    }
}
