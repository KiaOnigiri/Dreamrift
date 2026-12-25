package com.windykindy49.dreamrift.hotel.entity;

import com.windykindy49.dreamrift.hotel.HotelEntities;
import com.windykindy49.dreamrift.hotel.HotelItems;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.RoomDoor;
import com.windykindy49.dreamrift.hotel.Stay;
import com.windykindy49.dreamrift.hotel.waking.QuietRooms;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** The sign on a door: "Do not disturb" on one side, "Please make up the room" on the other. It hangs on the handle, on the side it was hung from. */
public class HotelSignEntity extends Entity {
    private static final TrackedData<Boolean> TIDY = DataTracker.registerData(HotelSignEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Integer> SIDE = DataTracker.registerData(HotelSignEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<BlockPos> DOOR = DataTracker.registerData(HotelSignEntity.class, TrackedDataHandlerRegistry.BLOCK_POS);

    /** All the signs that hang in the worlds of this server, as far as they are loaded. */
    private static final java.util.Set<HotelSignEntity> HUNG = java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());

    public HotelSignEntity(EntityType<? extends HotelSignEntity> type, World world) {
        super(type, world);
        this.noClip = true;
    }

    public static java.util.List<HotelSignEntity> hung() {
        HUNG.removeIf(Entity::isRemoved);
        return new java.util.ArrayList<>(HUNG);
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(TIDY, false);
        this.dataTracker.startTracking(SIDE, 0);
        this.dataTracker.startTracking(DOOR, BlockPos.ORIGIN);
    }

    public boolean tidy() {
        return this.dataTracker.get(TIDY);
    }

    /** Which side of the closed door it hangs on. */
    public Direction side() {
        return Direction.fromHorizontal(this.dataTracker.get(SIDE));
    }

    /** The lower half of the door. */
    public BlockPos door() {
        return this.dataTracker.get(DOOR);
    }

    /** Hangs a sign on a door; null if one hangs there already. */
    public static HotelSignEntity hang(World world, BlockPos door, Direction side, boolean tidy, PlayerEntity by) {
        BlockState st = world.getBlockState(door);
        if (!(st.getBlock() instanceof DoorBlock) || on(world, door) != null) {
            return null;
        }
        Direction front = st.get(DoorBlock.FACING);
        // a door is touched on one of its two faces; touched on the edge, it is the face on the side of the one who touches
        Direction s = side.getAxis() == front.getAxis() ? side : by == null ? front.getOpposite()
            : (by.getX() - door.getX() - 0.5) * front.getOffsetX() + (by.getZ() - door.getZ() - 0.5) * front.getOffsetZ() > 0.0 ? front : front.getOpposite();
        HotelSignEntity e = HotelEntities.SIGN.create(world);
        if (e == null) {
            return null;
        }
        e.dataTracker.set(TIDY, tidy);
        e.dataTracker.set(SIDE, s.getHorizontal());
        e.dataTracker.set(DOOR, door.toImmutable());
        e.settle();
        world.spawnEntity(e);
        if (!world.isClient()) {
            HUNG.add(e);
        }
        world.playSound(null, door, HotelSounds.SIGN, SoundCategory.BLOCKS, 0.8F, 1.0F);
        mark(world, door, tidy ? "tidy" : "quiet");
        if (!world.isClient()) {
            QuietRooms.changed(world, door);
        }
        return e;
    }

    public static HotelSignEntity on(World world, BlockPos door) {
        for (HotelSignEntity e : world.getEntitiesByClass(HotelSignEntity.class, new Box(door).expand(1.0), e -> e.door().equals(door) && e.isAlive())) {
            return e;
        }
        return null;
    }

    /** In the hotel the door itself knows what hangs on it. */
    private static void mark(World world, BlockPos door, String sign) {
        for (Stay s : Stay.all()) {
            if (s.world != world) {
                continue;
            }
            Room r = s.roomAt(door.toCenterPos());
            RoomDoor d = r == null ? null : r.doorAt(door);
            if (d != null) {
                d.sign = sign;
            }
        }
    }

    /** Beside the handle, on its side of the door, however the door stands. */
    private void settle() {
        Vec3d at = place(this.getWorld().getBlockState(this.door()), this.door(), this.side());
        this.setPosition(at.x, at.y - 0.45, at.z);
        this.setYaw(this.side().asRotation());
    }

    /** Where the handle of a door is, on one side of it: the point the cord hangs from. */
    public static Vec3d place(BlockState st, BlockPos door, Direction side) {
        if (!(st.getBlock() instanceof DoorBlock)) {
            return door.toCenterPos();
        }
        Direction front = st.get(DoorBlock.FACING);
        boolean left = st.get(DoorBlock.HINGE) == net.minecraft.block.enums.DoorHinge.LEFT;
        // reckoned for a door that was set down looking east, and turned about its hinge and with the door
        double x = side == front ? 0.2375 : -0.05, z = left ? 0.78 : 0.22;
        if (st.get(DoorBlock.OPEN)) {
            double hx = 0.09375, hz = left ? 0.09375 : 0.90625, dx = x - hx, dz = z - hz;
            x = hx + (left ? dz : -dz);
            z = hz + (left ? -dx : dx);
        }
        double a = Math.toRadians(270.0 - front.asRotation()), cx = x - 0.5, cz = z - 0.5;
        return new Vec3d(door.getX() + 0.5 + cx * Math.cos(a) + cz * Math.sin(a), door.getY() + 0.98, door.getZ() + 0.5 - cx * Math.sin(a) + cz * Math.cos(a));
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.getWorld().isClient()) {
            if (this.age < 3) {
                HUNG.add(this);
            }
            if (this.age % 10 == 0 && !(this.getWorld().getBlockState(this.door()).getBlock() instanceof DoorBlock)) {
                this.take(null);
            } else if (this.age % 5 == 0) {
                this.settle();
            }
        }
    }

    private void take(PlayerEntity by) {
        if (this.isRemoved()) {
            return;
        }
        ItemStack stack = new ItemStack(HotelItems.SIGN);
        if (this.tidy()) {
            stack.getOrCreateNbt().putBoolean("Tidy", true);
        }
        Stay s = by == null ? null : Stay.of(by.getUuid());
        if (s != null) {
            com.windykindy49.dreamrift.hotel.Found.keep(stack);
        }
        if (by == null) {
            this.dropStack(stack);
        } else if (!by.isCreative() || !by.getInventory().contains(stack)) {
            by.getInventory().offerOrDrop(stack);
        }
        this.getWorld().playSound(null, this.door(), HotelSounds.SIGN, SoundCategory.BLOCKS, 0.7F, 0.9F);
        mark(this.getWorld(), this.door(), "");
        this.discard();
        QuietRooms.changed(this.getWorld(), this.door());
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (!this.getWorld().isClient()) {
            if (player.isSneaking()) {
                // turned over where it hangs
                this.dataTracker.set(TIDY, !this.tidy());
                mark(this.getWorld(), this.door(), this.tidy() ? "tidy" : "quiet");
                this.getWorld().playSound(null, this.door(), HotelSounds.SIGN, SoundCategory.BLOCKS, 0.7F, 1.15F);
                QuietRooms.changed(this.getWorld(), this.door());
            } else {
                this.take(player);
            }
        }
        return ActionResult.success(this.getWorld().isClient());
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (!this.getWorld().isClient() && !this.isRemoved() && source.getAttacker() instanceof PlayerEntity p) {
            this.take(p);
            return true;
        }
        return false;
    }

    @Override
    public boolean canHit() {
        return true;
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        this.dataTracker.set(TIDY, nbt.getBoolean("Tidy"));
        this.dataTracker.set(SIDE, nbt.getInt("Side"));
        this.dataTracker.set(DOOR, BlockPos.fromLong(nbt.getLong("Door")));
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        nbt.putBoolean("Tidy", this.tidy());
        nbt.putInt("Side", this.dataTracker.get(SIDE));
        nbt.putLong("Door", this.door().asLong());
    }
}
