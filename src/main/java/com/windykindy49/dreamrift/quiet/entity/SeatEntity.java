package com.windykindy49.dreamrift.quiet.entity;

import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Slumber;
import com.windykindy49.dreamrift.entity.SleepingBodyEntity;
import com.windykindy49.dreamrift.quiet.Duty;
import com.windykindy49.dreamrift.quiet.QuietThings;
import com.windykindy49.dreamrift.quiet.block.ChairBlock;
import java.util.UUID;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** What one sits on when one sits on the chair of a watch: nothing that is to be seen. It is there for as long as somebody sits on it, and it is by it that they nod off. */
public class SeatEntity extends Entity {
    /** So far over the floor whoever sits is, as the game reckons it. */
    private static final double HIGH = 0.21;
    /** One does not nod off on it any more, till one has got up and sat down again. */
    public boolean spent;

    public SeatEntity(EntityType<? extends SeatEntity> type, World world) {
        super(type, world);
        this.noClip = true;
        this.setNoGravity(true);
    }

    /** Where the seat of a chair is. */
    public static Vec3d place(BlockPos chair) {
        return new Vec3d(chair.getX() + 0.5, chair.getY() + HIGH, chair.getZ() + 0.5);
    }

    public BlockPos chair() {
        return this.getBlockPos();
    }

    /** Who has set the chair here, or null. */
    public UUID owner() {
        return this.getWorld().getBlockEntity(this.chair()) instanceof ChairBlock.Kept k ? k.owner : null;
    }

    /** The seat of this chair: a new one, unless somebody sits there. */
    public static SeatEntity at(ServerWorld world, BlockPos chair, float yaw) {
        SeatEntity seat = new SeatEntity(QuietThings.SEAT, world);
        Vec3d at = place(chair);
        seat.refreshPositionAndAngles(at.x, at.y, at.z, yaw, 0.0F);
        world.spawnEntity(seat);
        return seat;
    }

    /** Whether nobody sits on this chair, neither awake nor nodded off. (Whoever has nodded off on the next one is almost as wide as that, and is none of its business.) */
    public static boolean free(World world, BlockPos chair) {
        return world.getEntitiesByClass(Entity.class, new Box(chair).expand(0.1), e -> e.getBlockPos().equals(chair) && (e instanceof SeatEntity s && s.hasPassengers() || e instanceof SleepingBodyEntity b && b.sits())).isEmpty();
    }

    public static boolean sit(ServerPlayerEntity player, BlockPos chair, float yaw) {
        if (!free(player.getWorld(), chair) || player.isSneaking() || player.hasVehicle()) {
            return false;
        }
        SeatEntity seat = at(player.getServerWorld(), chair, yaw);
        Vec3d at = place(chair);
        // one sits down facing the way the chair does
        player.networkHandler.requestTeleport(at.x, at.y, at.z, yaw, Math.min(20.0F, Math.max(-10.0F, player.getPitch())));
        if (!player.startRiding(seat, true)) {
            seat.discard();
            return false;
        }
        return true;
    }

    /** Somebody has woken where their chair stands, and sits on it as they did. */
    public static void back(ServerPlayerEntity player, BlockPos chair, float yaw, boolean spent) {
        Slumber.later(() -> {
            if (player.isDisconnected() || !player.isAlive() || SleepManager.isAsleep(player) || player.hasVehicle() || !(player.getWorld() instanceof ServerWorld world)
                || !(world.getBlockState(chair).getBlock() instanceof ChairBlock) || player.squaredDistanceTo(Vec3d.ofCenter(chair)) > 9.0 || !free(world, chair)) {
                return;
            }
            SeatEntity seat = at(world, chair, yaw);
            seat.spent = spent;
            player.startRiding(seat, true);
        });
    }

    @Override
    protected void initDataTracker() {
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            return;
        }
        if (!this.hasPassengers() && this.age > 10 || !(this.getWorld().getBlockState(this.chair()).getBlock() instanceof ChairBlock)) {
            this.removeAllPassengers();
            this.discard();
        } else if (this.getFirstPassenger() instanceof ServerPlayerEntity p) {
            Duty.seated(p, this);
        }
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        if (passenger instanceof ServerPlayerEntity p) {
            Duty.stands(p);
        }
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return passenger instanceof PlayerEntity && !this.hasPassengers();
    }

    @Override
    public double getMountedHeightOffset() {
        return 0.0;
    }

    @Override
    public Vec3d updatePassengerForDismount(LivingEntity passenger) {
        BlockPos chair = this.chair();
        BlockState state = this.getWorld().getBlockState(chair);
        Direction front = state.getBlock() instanceof ChairBlock ? state.get(ChairBlock.FACING) : Direction.fromRotation(this.getYaw());
        for (Direction d : new Direction[]{front, front.rotateYClockwise(), front.rotateYCounterclockwise(), front.getOpposite()}) {
            for (int dy : new int[]{0, -1, 1}) {
                BlockPos p = chair.offset(d).up(dy);
                Vec3d at = net.minecraft.entity.Dismounting.findRespawnPos(passenger.getType(), this.getWorld(), p, false);
                if (at != null) {
                    return at;
                }
            }
        }
        return Vec3d.ofBottomCenter(chair).add(0.0, 0.6, 0.0);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
    }
}
