package com.windykindy49.dreamrift.entity;

import com.windykindy49.dreamrift.core.SleepManager;
import java.util.Comparator;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ChunkTicketType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;

/** The body a dreamer leaves behind. It lies where they fell asleep, it can be hurt, and the first blow brings its owner back into it. */
public class SleepingBodyEntity extends Entity {
    private static final TrackedData<Optional<UUID>> OWNER = DataTracker.registerData(SleepingBodyEntity.class, TrackedDataHandlerRegistry.OPTIONAL_UUID);
    private static final TrackedData<String> OWNER_NAME = DataTracker.registerData(SleepingBodyEntity.class, TrackedDataHandlerRegistry.STRING);
    private static final TrackedData<Boolean> IN_BED = DataTracker.registerData(SleepingBodyEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    public static final ChunkTicketType<ChunkPos> TICKET = ChunkTicketType.create("dreamrift_body", Comparator.comparingLong(ChunkPos::toLong), 60);

    private static final TrackedData<Boolean> WALKING = DataTracker.registerData(SleepingBodyEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Boolean> SITS = DataTracker.registerData(SleepingBodyEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    /** Ticks of sleepwalking left; the body lies down again where it stands when they run out. */
    private int walkTicks;
    /** How fast it walks, in half-steps a tick: two is its own pace. */
    public int pace = 2;
    /** Where the body is led, when something leads it; null when it merely wanders. */
    private net.minecraft.util.math.Vec3d walkGoal;

    public SleepingBodyEntity(EntityType<?> type, World world) {
        super(type, world);
    }

    public static void holdChunk(ServerWorld world, BlockPos at) {
        ChunkPos chunk = new ChunkPos(at);
        world.getChunkManager().addTicket(TICKET, chunk, 2, chunk);
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(OWNER, Optional.empty());
        this.dataTracker.startTracking(OWNER_NAME, "");
        this.dataTracker.startTracking(IN_BED, false);
        this.dataTracker.startTracking(WALKING, false);
        this.dataTracker.startTracking(SITS, false);
    }

    /** Whether it has nodded off on a chair, and stands upon its seat, so to say. */
    public boolean sits() {
        return this.dataTracker.get(SITS);
    }

    public void sit() {
        this.dataTracker.set(SITS, true);
        this.setNoGravity(true);
    }

    public boolean isWalking() {
        return this.dataTracker.get(WALKING);
    }

    /** Makes the body get up and walk in its sleep for so many ticks; a tether by the bed keeps it where it lies. */
    public boolean walk(int ticks, net.minecraft.util.math.Vec3d goal) {
        if (ticks > 0 && (this.sits() || !this.isWalking() && com.windykindy49.dreamrift.block.SleepBlocks.BedLeash.near(this.getWorld(), this.getBlockPos()))) {
            return false;
        }
        // leggings with an anchor of the body in them hold it where it lies
        if (ticks > 0 && this.getServer() != null && this.getOwner() != null && com.windykindy49.dreamrift.forge.ForgeEffects.asleepHas(this.getServer(), this.getOwner(), "body_anchor")) {
            return false;
        }
        this.walkTicks = ticks;
        this.walkGoal = goal;
        boolean walking = ticks > 0;
        if (walking != this.isWalking()) {
            if (walking && this.isInBed()) {
                this.setInBed(false);
                this.setPosition(this.getX(), this.getY() + 0.1, this.getZ());
            }
            this.dataTracker.set(WALKING, walking);
            this.calculateDimensions();
        }
        return true;
    }

    @Override
    public void onTrackedDataSet(TrackedData<?> data) {
        super.onTrackedDataSet(data);
        if (WALKING.equals(data)) {
            this.calculateDimensions();
        }
    }

    @Override
    public net.minecraft.entity.EntityDimensions getDimensions(net.minecraft.entity.EntityPose pose) {
        return this.isWalking() ? net.minecraft.entity.EntityDimensions.changing(0.6F, 1.8F) : super.getDimensions(pose);
    }

    public void setOwner(UUID owner, String name) {
        this.dataTracker.set(OWNER, Optional.of(owner));
        this.dataTracker.set(OWNER_NAME, name);
    }

    public UUID getOwner() {
        return this.dataTracker.get(OWNER).orElse(null);
    }

    public String getOwnerName() {
        return this.dataTracker.get(OWNER_NAME);
    }

    public void setInBed(boolean inBed) {
        this.dataTracker.set(IN_BED, inBed);
        this.setNoGravity(inBed);
    }

    public boolean isInBed() {
        return this.dataTracker.get(IN_BED);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.isWalking()) {
            if (!this.getWorld().isClient()) {
                // a body that the mask leads goes faster as the mask grows: so many half-steps a tick
                for (int step = this.pace / 2 + ((this.pace & 1) == 1 && this.age % 2 == 0 ? 1 : 0); step > 0; step--) {
                    com.windykindy49.dreamrift.core.SleepWalk.stepBody(this, this.walkGoal);
                }
                if (--this.walkTicks <= 0) {
                    this.pace = 2;
                    this.walk(0, null);
                }
            }
        } else if (!this.hasNoGravity()) {
            this.setVelocity(this.getVelocity().add(0.0, -0.04, 0.0));
            this.move(MovementType.SELF, this.getVelocity());
            this.setVelocity(this.getVelocity().multiply(0.6, 0.98, 0.6));
        }
        if (this.getWorld() instanceof ServerWorld world) {
            UUID owner = this.getOwner();
            ServerPlayerEntity player = owner == null ? null : world.getServer().getPlayerManager().getPlayer(owner);
            if (player == null || !SleepManager.isAsleep(player) || SleepManager.body(owner) != this) {
                this.discard();
            } else if (this.age % 20 == 0) {
                holdChunk(world, this.getBlockPos());
                if (!this.isInBed()) {
                    // the dreamer wakes where the body is, wherever it has got to
                    com.windykindy49.dreamrift.core.Dreamer d = com.windykindy49.dreamrift.core.DreamerState.of(player);
                    d.bodyX = this.getX();
                    d.bodyY = this.getY();
                    d.bodyZ = this.getZ();
                    d.bodyYaw = this.getYaw();
                    d.viaBed = false;
                }
            }
        }
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (this.getWorld().isClient() || this.isRemoved() || this.isInvulnerableTo(source)) {
            return false;
        }
        com.windykindy49.dreamrift.item.MidnightItems.onBodyStruck(this, source.getAttacker());
        if (source.isOf(DamageTypes.GENERIC_KILL) || source.isOf(DamageTypes.OUT_OF_WORLD)) {
            SleepManager.onBodyHit(this, source, 0.0F);
        } else {
            SleepManager.onBodyHit(this, source, amount);
        }
        return true;
    }

    @Override
    public boolean canHit() {
        return !this.isRemoved();
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isCollidable() {
        return false;
    }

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
