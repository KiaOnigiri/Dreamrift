package com.windykindy49.dreamrift.hotel.own;

import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * The brass plate with a number of somebody's own on a door of theirs. On which doors plates hang is written on the board behind the desk (see Suite);
 * this is only how it looks, and is hung again whenever the ground under it comes back.
 */
public class OwnPlateEntity extends Entity {
    private static final TrackedData<BlockPos> DOOR = DataTracker.registerData(OwnPlateEntity.class, TrackedDataHandlerRegistry.BLOCK_POS);
    private static final TrackedData<Integer> SIDE = DataTracker.registerData(OwnPlateEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<String> NUMBER = DataTracker.registerData(OwnPlateEntity.class, TrackedDataHandlerRegistry.STRING);
    private static final TrackedData<Boolean> SETTLED = DataTracker.registerData(OwnPlateEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Boolean> LIT = DataTracker.registerData(OwnPlateEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    /** For the eyes only: how bright the number burns, and how long the plate still swings since somebody has touched the door. */
    public float glow, glowBefore;
    public int swings;

    public OwnPlateEntity(EntityType<? extends OwnPlateEntity> type, World world) {
        super(type, world);
        this.noClip = true;
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(DOOR, BlockPos.ORIGIN);
        this.dataTracker.startTracking(SIDE, 0);
        this.dataTracker.startTracking(NUMBER, "");
        this.dataTracker.startTracking(SETTLED, false);
        this.dataTracker.startTracking(LIT, false);
    }

    /** The lower half of the door it hangs on. */
    public BlockPos door() {
        return this.dataTracker.get(DOOR);
    }

    /** Which side of the closed door it hangs on. */
    public Direction side() {
        return Direction.fromHorizontal(this.dataTracker.get(SIDE));
    }

    public String number() {
        return this.dataTracker.get(NUMBER);
    }

    /** Whether it has hung there for a night, and is a part of the door now. */
    public boolean settled() {
        return this.dataTracker.get(SETTLED);
    }

    /** Whether somebody is behind the door. */
    public boolean lit() {
        return this.dataTracker.get(LIT);
    }

    void show(BlockPos door, Direction side, String number, boolean settled, boolean lit) {
        this.dataTracker.set(DOOR, door.toImmutable());
        this.dataTracker.set(SIDE, side.getHorizontal());
        this.dataTracker.set(NUMBER, number);
        this.dataTracker.set(SETTLED, settled);
        this.dataTracker.set(LIT, lit);
        this.settle();
    }

    public static OwnPlateEntity on(World world, BlockPos door) {
        for (OwnPlateEntity e : world.getEntitiesByClass(OwnPlateEntity.class, new Box(door).stretch(0.0, 1.0, 0.0).expand(1.2), e -> e.door().equals(door) && !e.isRemoved())) {
            return e;
        }
        return null;
    }

    /**
     * A point of the leaf of a door, however the door stands. {@code out} is how far before the face it lies, on that side of the shut door; {@code along} runs from the
     * hinge to the handle, {@code up} from the threshold.
     */
    public static Vec3d onLeaf(BlockState st, BlockPos door, Direction side, double along, double up, double out) {
        if (!(st.getBlock() instanceof DoorBlock)) {
            return new Vec3d(door.getX() + 0.5, door.getY() + up, door.getZ() + 0.5);
        }
        Direction front = st.get(DoorBlock.FACING);
        boolean left = st.get(DoorBlock.HINGE) == DoorHinge.LEFT;
        // reckoned for a door that was set down looking east, and turned about its hinge and with the door
        double x = side == front ? 0.1875 + out : -out, z = left ? along : 1.0 - along;
        if (st.get(DoorBlock.OPEN)) {
            double hx = 0.09375, hz = left ? 0.09375 : 0.90625, dx = x - hx, dz = z - hz;
            x = hx + (left ? dz : -dz);
            z = hz + (left ? -dx : dx);
        }
        double a = Math.toRadians(270.0 - front.asRotation()), cx = x - 0.5, cz = z - 0.5;
        return new Vec3d(door.getX() + 0.5 + cx * Math.cos(a) + cz * Math.sin(a), door.getY() + up, door.getZ() + 0.5 - cx * Math.sin(a) + cz * Math.cos(a));
    }

    private void settle() {
        Vec3d at = onLeaf(this.getWorld().getBlockState(this.door()), this.door(), this.side(), 0.5, 1.36, 0.03);
        this.setPosition(at.x, at.y, at.z);
        this.setYaw(this.side().asRotation());
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            this.glowBefore = this.glow;
            this.glow += ((this.lit() ? 1.0F : 0.0F) - this.glow) * 0.12F;
            if (this.swings > 0) {
                this.swings--;
            }
            return;
        }
        if (this.age % 3 == 0) {
            this.settle();
        }
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND) {
            return ActionResult.PASS;
        }
        if (player instanceof ServerPlayerEntity p) {
            Own.plateTouched(p, this);
        }
        return ActionResult.success(this.getWorld().isClient());
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (!this.getWorld().isClient() && !this.isRemoved() && source.getAttacker() instanceof ServerPlayerEntity p) {
            Own.plateStruck(p, this);
        }
        return false;
    }

    @Override
    public boolean canHit() {
        return true;
    }

    @Override
    public ItemStack getPickBlockStack() {
        return new ItemStack(OwnThings.PLATE);
    }

    @Override
    public boolean isInvulnerable() {
        return false;
    }

    /** It is written on the board where plates hang, and hung again from there. */
    @Override
    public boolean shouldSave() {
        return false;
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
    }
}
