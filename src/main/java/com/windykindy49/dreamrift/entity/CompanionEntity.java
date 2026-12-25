package com.windykindy49.dreamrift.entity;

import com.windykindy49.dreamrift.core.Companions;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * A creature of the plane that can be tamed: a firefly of dreams, a whale calf, a cloud sheep, a nightmareling. Without an owner it
 * is a wild one, waiting where it lives to be fed. With one it is that dreamer's companion: it keeps by them in dreams, and with a
 * collar in the waking world too, by night; by day it is a spark at the shoulder. It does not fight and does not die: struck, it
 * scatters, and is back after its owner's next full sleep.
 *
 * <p>It is never kept with the world. Whatever ought to be there is put there again by {@link Companions}.
 */
public class CompanionEntity extends Entity {
    public static final int FIREFLY = 0, CALF = 1, SHEEP = 2, NIGHTMARELING = 3, BOGEY = 4;
    private static final TrackedData<Integer> KIND = DataTracker.registerData(CompanionEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Optional<UUID>> OWNER = DataTracker.registerData(CompanionEntity.class, TrackedDataHandlerRegistry.OPTIONAL_UUID);
    private static final TrackedData<Boolean> SPARK = DataTracker.registerData(CompanionEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Boolean> SHORN = DataTracker.registerData(CompanionEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Boolean> COLLARED = DataTracker.registerData(CompanionEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Float> LARGE = DataTracker.registerData(CompanionEntity.class, TrackedDataHandlerRegistry.FLOAT);
    /** For the one who draws it: how much of its large self it is, now and a tick ago, and how large that was when it last was so. */
    public float grown, grownWas, large = 6.0F;
    /** Where a wild one keeps, and where an owned one is making for. */
    private Vec3d anchor, goal;
    /** The whale a wild calf swims beside, by its number among the entities; 0 for none. */
    public int beside;
    private int lonely;
    /** For the one who draws it: how it was heading a tick ago. */
    public float prevHeading, heading;

    public CompanionEntity(EntityType<?> type, World world) {
        super(type, world);
        this.setNoGravity(true);
        this.noClip = true;
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(KIND, FIREFLY);
        this.dataTracker.startTracking(OWNER, Optional.empty());
        this.dataTracker.startTracking(SPARK, false);
        this.dataTracker.startTracking(SHORN, false);
        this.dataTracker.startTracking(COLLARED, false);
        this.dataTracker.startTracking(LARGE, 0.0F);
    }

    public int getKind() {
        return this.dataTracker.get(KIND);
    }

    public void setKind(int kind) {
        this.dataTracker.set(KIND, kind);
        this.calculateDimensions();
    }

    public UUID getOwner() {
        return this.dataTracker.get(OWNER).orElse(null);
    }

    public void setOwner(UUID owner) {
        this.dataTracker.set(OWNER, Optional.ofNullable(owner));
    }

    public boolean isWild() {
        return this.getOwner() == null;
    }

    /** Asleep for the day: a spark at its owner's shoulder. */
    public boolean isSpark() {
        return this.dataTracker.get(SPARK);
    }

    public void setSpark(boolean spark) {
        if (spark != this.isSpark()) {
            this.dataTracker.set(SPARK, spark);
            this.calculateDimensions();
        }
    }

    public boolean isShorn() {
        return this.dataTracker.get(SHORN);
    }

    public void setShorn(boolean shorn) {
        this.dataTracker.set(SHORN, shorn);
    }

    public boolean isCollared() {
        return this.dataTracker.get(COLLARED);
    }

    public void setCollared(boolean collared) {
        this.dataTracker.set(COLLARED, collared);
    }

    /** How large the Bogey is just now, in blocks; 0 while he is as he always is. */
    public float getLarge() {
        return this.dataTracker.get(LARGE);
    }

    public void setLarge(float large) {
        this.dataTracker.set(LARGE, large);
    }

    public void setAnchor(Vec3d anchor) {
        this.anchor = anchor;
    }

    /** Where it is to make for; it gets there in its own time. */
    public void setGoal(Vec3d goal) {
        this.goal = goal;
    }

    @Override
    public void onTrackedDataSet(TrackedData<?> data) {
        if (KIND.equals(data) || SPARK.equals(data)) {
            this.calculateDimensions();
        }
        super.onTrackedDataSet(data);
    }

    @Override
    public EntityDimensions getDimensions(EntityPose pose) {
        if (this.isSpark()) {
            return EntityDimensions.fixed(0.2F, 0.2F);
        }
        return switch (this.getKind()) {
            case CALF -> EntityDimensions.fixed(1.0F, 0.6F);
            case SHEEP -> EntityDimensions.fixed(0.7F, 0.65F);
            case NIGHTMARELING -> EntityDimensions.fixed(0.5F, 0.7F);
            case BOGEY -> EntityDimensions.fixed(0.6F, 0.8F);
            default -> EntityDimensions.fixed(0.4F, 0.4F);
        };
    }

    @Override
    public void tick() {
        super.tick();
        this.prevHeading = this.heading;
        World world = this.getWorld();
        if (!(world instanceof ServerWorld server)) {
            this.heading = this.getYaw();
            this.grownWas = this.grown;
            float large = this.getLarge();
            if (large > 0.0F) {
                this.large = large;
            }
            this.grown = MathHelper.clamp(this.grown + (large > 0.0F ? 0.09F : -0.06F), 0.0F, 1.0F);
            return;
        }
        Vec3d to = this.goal;
        if (this.isWild()) {
            Entity whale = this.beside == 0 ? null : server.getEntityById(this.beside);
            if (this.beside != 0 && (whale == null || !whale.isAlive())) {
                this.discard();
                return;
            }
            if (whale != null) {
                // a calf keeps by its mother's fin, a little above her back
                double a = (whale.getYaw() + 90.0) * Math.PI / 180.0;
                to = new Vec3d(whale.getX() + Math.cos(a) * 5.5, whale.getY() + 4.2 + Math.sin(this.age * 0.05) * 0.4, whale.getZ() + Math.sin(a) * 5.5);
            } else if (this.anchor != null) {
                // the others drift about the place they keep to
                double a = this.age * 0.02 + this.getId();
                double r = this.getKind() == FIREFLY ? 1.6 : 1.1;
                to = this.anchor.add(Math.cos(a) * r, Math.sin(this.age * 0.06) * 0.15, Math.sin(a * 0.7) * r);
            }
            if (server.getClosestPlayer(this.getX(), this.getY(), this.getZ(), 72.0, false) == null) {
                if (++this.lonely > 200) {
                    this.discard();
                    return;
                }
            } else {
                this.lonely = 0;
            }
        }
        if (to != null) {
            Vec3d step = to.subtract(this.getPos());
            double far = step.length();
            if (far > 32.0) {
                this.setPosition(to.x, to.y, to.z);
            } else if (far > 0.01) {
                // quick when it has fallen behind, gentle when it is nearly there
                double speed = Math.min(far, Math.max(0.04, far * 0.18));
                speed = Math.min(speed, 0.9);
                Vec3d move = step.multiply(speed / far);
                this.setPosition(this.getX() + move.x, this.getY() + move.y, this.getZ() + move.z);
                if (move.horizontalLengthSquared() > 4.0E-4) {
                    this.setYaw((float)(MathHelper.atan2(move.z, move.x) * 180.0 / Math.PI) - 90.0F);
                }
            }
        }
        this.heading = this.getYaw();
        if (!this.isSpark() && --this.voiceIn <= 0) {
            // each has its own voice, and does not wear it out
            this.voiceIn = 360 + this.random.nextInt(700);
            net.minecraft.sound.SoundEvent voice = switch (this.getKind()) {
                case FIREFLY -> com.windykindy49.dreamrift.registry.ModSounds.FIREFLY_CHIME;
                case CALF -> com.windykindy49.dreamrift.registry.ModSounds.CALF_SONG;
                case SHEEP -> com.windykindy49.dreamrift.registry.ModSounds.SHEEP_AMBIENT;
                case BOGEY -> com.windykindy49.dreamrift.bed.BedSounds.BOGEY_SMALL;
                default -> com.windykindy49.dreamrift.registry.ModSounds.NIGHTMARELING_CHITTER;
            };
            server.playSound(null, this.getX(), this.getY(), this.getZ(), voice, net.minecraft.sound.SoundCategory.NEUTRAL, this.getKind() == FIREFLY ? 0.3F : 0.6F, 0.95F + this.random.nextFloat() * 0.1F);
        }
    }

    private int voiceIn = 160;

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (player instanceof ServerPlayerEntity sp) {
            return Companions.interact(sp, this, hand) ? ActionResult.SUCCESS : ActionResult.PASS;
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public boolean canHit() {
        return !this.isRemoved() && !this.isSpark();
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        // its own owner's hand does it no harm
        if (source.getAttacker() != null && source.getAttacker().getUuid().equals(this.getOwner())) {
            return false;
        }
        if (!this.getWorld().isClient() && !this.isRemoved() && !this.isWild() && !this.isSpark() && !source.isOf(net.minecraft.entity.damage.DamageTypes.OUT_OF_WORLD)) {
            Companions.scatter(this);
            return true;
        }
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
