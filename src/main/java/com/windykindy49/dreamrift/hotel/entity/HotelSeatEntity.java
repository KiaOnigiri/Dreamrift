package com.windykindy49.dreamrift.hotel.entity;

import com.windykindy49.dreamrift.hotel.HotelBlocks;
import com.windykindy49.dreamrift.hotel.HotelEntities;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Stay;
import com.windykindy49.dreamrift.hotel.block.Furniture;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** Where somebody sits, or stands hidden among the coats. It is not seen, and goes when they get up. */
public class HotelSeatEntity extends Entity {
    public static final int CHAIR = 0, WARDROBE = 1, CART = 2, BED = 3;
    private static final TrackedData<Integer> KIND = DataTracker.registerData(HotelSeatEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> FRONT = DataTracker.registerData(HotelSeatEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private BlockPos block = BlockPos.ORIGIN;
    private boolean sat;
    private int sinks;
    /** Whoever got in here with the key for crouching held down still holds it: to get out it has to be pressed anew. */
    private boolean held;

    public HotelSeatEntity(EntityType<? extends HotelSeatEntity> type, World world) {
        super(type, world);
        this.noClip = true;
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(KIND, CHAIR);
        this.dataTracker.startTracking(FRONT, 0);
    }

    public int kind() {
        return this.dataTracker.get(KIND);
    }

    public Direction front() {
        return Direction.fromHorizontal(this.dataTracker.get(FRONT));
    }

    /** Whether somebody sits, or hides, at this block already. */
    public static boolean taken(World world, BlockPos pos) {
        return !world.getEntitiesByClass(HotelSeatEntity.class, new Box(pos), e -> e.hasPassengers()).isEmpty();
    }

    /** Seats somebody. Returns false if there is somebody there already. */
    public static boolean sit(LivingEntity who, BlockPos pos, double height, Direction front, int kind) {
        World world = who.getWorld();
        if (taken(world, pos)) {
            return false;
        }
        HotelSeatEntity seat = HotelEntities.SEAT.create(world);
        if (seat == null) {
            return false;
        }
        seat.block = pos.toImmutable();
        seat.dataTracker.set(KIND, kind);
        seat.dataTracker.set(FRONT, front.getHorizontal());
        seat.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY() + height, pos.getZ() + 0.5, front.asRotation(), 0.0F);
        world.spawnEntity(seat);
        if (kind == WARDROBE) {
            Furniture.Wardrobe.open(world, pos, false);
        }
        seat.held = who.isSneaking();
        boolean on = who.startRiding(seat, true);
        if (on && who instanceof PlayerEntity) {
            who.setYaw(front.asRotation());
            who.setHeadYaw(front.asRotation());
            if (who instanceof net.minecraft.server.network.ServerPlayerEntity p) {
                p.networkHandler.requestTeleport(p.getX(), p.getY(), p.getZ(), front.asRotation(), 0.0F);
            }
            Lodger l = Stay.lodger(who);
            if (l != null) {
                l.hidden = kind == WARDROBE;
            }
        }
        return on;
    }

    /** Lies somebody down in a bed of the hotel, or in a bath. Two can lie in one bed. head: where the pillow is, and which way it lies from the feet. */
    public static boolean lie(LivingEntity who, BlockPos head, double height, Direction to) {
        World world = who.getWorld();
        List<HotelSeatEntity> there = world.getEntitiesByClass(HotelSeatEntity.class, new Box(head), e -> e.kind() == BED && e.hasPassengers());
        if (there.size() > 1) {
            return false;
        }
        HotelSeatEntity seat = HotelEntities.SEAT.create(world);
        if (seat == null) {
            return false;
        }
        Direction aside = to.rotateYClockwise();
        double by = there.isEmpty() ? 0.0 : 0.27;
        if (!there.isEmpty()) {
            HotelSeatEntity first = there.get(0);
            first.setPosition(head.getX() + 0.5 - to.getOffsetX() * 0.1 - aside.getOffsetX() * by, first.getY(), head.getZ() + 0.5 - to.getOffsetZ() * 0.1 - aside.getOffsetZ() * by);
        }
        seat.block = head.toImmutable();
        seat.dataTracker.set(KIND, BED);
        seat.dataTracker.set(FRONT, to.getHorizontal());
        seat.refreshPositionAndAngles(head.getX() + 0.5 - to.getOffsetX() * 0.1 + aside.getOffsetX() * by, head.getY() + height, head.getZ() + 0.5 - to.getOffsetZ() * 0.1 + aside.getOffsetZ() * by, to.getOpposite().asRotation(), 0.0F);
        world.spawnEntity(seat);
        seat.held = who.isSneaking();
        boolean on = who.startRiding(seat, true);
        if (on && who instanceof net.minecraft.server.network.ServerPlayerEntity p) {
            p.networkHandler.requestTeleport(p.getX(), p.getY(), p.getZ(), to.getOpposite().asRotation(), -30.0F);
            Lodger l = Stay.lodger(who);
            if (l != null) {
                l.turned = 0.0F;
            }
        }
        return on;
    }

    /** Which way the feet of the one who lies here point; null if nobody lies. */
    public static Direction feet(Entity who) {
        return who != null && who.getVehicle() instanceof HotelSeatEntity seat && seat.kind() == BED ? seat.front().getOpposite() : null;
    }

    /** Whether the one who sits here sits under a blanket. */
    public boolean blanket() {
        BlockState st = this.getWorld().getBlockState(this.block);
        return st.isOf(HotelBlocks.ARMCHAIR) && this.kind() == CHAIR && this.getWorld().getBlockState(this.block).getBlock() instanceof Furniture.Armchair && st.get(Furniture.Armchair.PLAID);
    }

    /** The mattress goes down a little on one side: somebody else has sat on the edge. */
    public void sink() {
        this.sinks = 60;
    }

    public BlockPos block() {
        return this.block;
    }

    /** Whether the one who sits here does not mean to get up, though they crouch: they have not let go of the key since they came. */
    public boolean keeps(Entity who) {
        this.held &= who.isSneaking();
        return this.held;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            return;
        }
        this.sat |= this.hasPassengers();
        if (this.sinks > 0) {
            this.sinks--;
            this.setPosition(this.getX(), this.getY() + (this.sinks >= 56 ? -0.018 : this.sinks < 4 ? 0.018 : 0.0), this.getZ());
        }
        if (this.sat && !this.hasPassengers() || this.age > 40 && !this.hasPassengers() || this.kind() != CART && this.age % 10 == 0 && this.getWorld().getBlockState(this.block).isAir()) {
            this.discard();
        }
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        if (!this.getWorld().isClient()) {
            Lodger l = Stay.lodger(passenger);
            if (l != null) {
                l.hidden = false;
            }
            if (this.kind() == WARDROBE) {
                this.getWorld().playSound(null, this.block, HotelSounds.WARDROBE, SoundCategory.BLOCKS, 0.5F, 1.1F);
            }
        }
    }

    @Override
    public Vec3d updatePassengerForDismount(LivingEntity passenger) {
        Vec3d at = Furniture.before(this.block, this.front());
        return this.kind() == CART || !this.getWorld().getBlockState(BlockPos.ofFloored(at)).getCollisionShape(this.getWorld(), BlockPos.ofFloored(at)).isEmpty() ? super.updatePassengerForDismount(passenger) : at;
    }

    @Override
    public double getMountedHeightOffset() {
        // (whoever rides sits a third of a block lower than what they ride; whoever lies is to lie on the mattress, not in it)
        return this.kind() == BED ? 0.475 : 0.0;
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        this.block = BlockPos.fromLong(nbt.getLong("Block"));
        this.dataTracker.set(KIND, nbt.getInt("Kind"));
        this.dataTracker.set(FRONT, nbt.getInt("Front"));
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        nbt.putLong("Block", this.block.asLong());
        nbt.putInt("Kind", this.kind());
        nbt.putInt("Front", this.dataTracker.get(FRONT));
    }

    @Override
    public boolean isInvisible() {
        return true;
    }
}
