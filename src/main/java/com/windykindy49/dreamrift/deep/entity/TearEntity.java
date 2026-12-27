package com.windykindy49.dreamrift.deep.entity;

import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepSounds;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.Memory;
import com.windykindy49.dreamrift.deep.Ocean;
import com.windykindy49.dreamrift.deep.Sleeper;
import com.windykindy49.dreamrift.deep.vigil.Frame;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** A tear that runs across his face as he lies on his side: out of the corner of the upper eye, over the bridge of the nose, along the other eye and into the pillow. There is memory in it. Whoever it goes over has some of their own back. */
public class TearEntity extends Entity {
    /** How much memory one has of it, of a hundred, and how much health; how fast it runs, in hundredths of a block a tick. */
    public static int GIVES = 30, HEALS = 6, RUNS = 9;
    /** Its way over the face: u and v one after another. */
    private static final double[] WAY = {-7.0, -10.0, -3.5, -9.0, 0.0, -10.0, 3.5, -11.5, 7.0, -10.0, 12.0, -4.5, 20.0, 0.5, 30.0, 1.5, 40.0, -1.0, 52.0, -6.0};
    private static final TrackedData<Float> FULL = DataTracker.registerData(TearEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private double gone;
    private final java.util.Set<java.util.UUID> had = new java.util.HashSet<>();
    private int steps;
    private double toX, toY, toZ;

    public TearEntity(EntityType<? extends TearEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
        this.noClip = true;
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(FULL, 0.2F);
    }

    /** How much of it there is: it swells in the corner of the eye before it runs, and whoever has drunk of it leaves less. */
    public float full() {
        return this.dataTracker.get(FULL);
    }

    /** Where it is after so many blocks of its way; null at the end of it. */
    private static double[] on(double gone) {
        for (int i = 0; i + 3 < WAY.length; i += 2) {
            double l = Math.hypot(WAY[i + 2] - WAY[i], WAY[i + 3] - WAY[i + 1]);
            if (gone <= l) {
                return new double[]{MathHelper.lerp(gone / l, WAY[i], WAY[i + 2]), MathHelper.lerp(gone / l, WAY[i + 1], WAY[i + 3])};
            }
            gone -= l;
        }
        return null;
    }

    public boolean start(Ocean ocean) {
        return this.lie(ocean);
    }

    private boolean lie(Ocean ocean) {
        double[] at = on(this.gone);
        if (at == null) {
            return false;
        }
        Vec3d p = Frame.spot(ocean, Frame.WALL, at[0], at[1], Sleeper.face(at[0], at[1], 0.0) + 0.9);
        if (p.y < Sleeper.BED + 4.0) {
            return false;
        }
        this.setPosition(p.x, p.y - this.getHeight() / 2.0, p.z);
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            if (this.steps > 0) {
                this.setPosition(this.getX() + (this.toX - this.getX()) / this.steps, this.getY() + (this.toY - this.getY()) / this.steps, this.getZ() + (this.toZ - this.getZ()) / this.steps);
                this.steps--;
            }
            return;
        }
        ServerWorld world = (ServerWorld)this.getWorld();
        Ocean ocean = Ocean.at(this.getX());
        if (!Deep.is(world) || ocean == null) {
            this.discard();
            return;
        }
        float full = this.full();
        if (this.gone < 0.01 && full < 1.0F) {
            this.dataTracker.set(FULL, Math.min(1.0F, full + 0.014F));
            return;
        }
        this.gone += RUNS / 100.0 * (0.75 + 0.35 * Math.sin(this.age * 0.09));
        if (!this.lie(ocean) || full < 0.35F) {
            world.spawnParticles(net.minecraft.particle.ParticleTypes.BUBBLE_POP, this.getX(), this.getY() + 1.0, this.getZ(), 14, 0.6, 0.6, 0.6, 0.05);
            this.discard();
            return;
        }
        for (ServerPlayerEntity p : world.getPlayers(p -> !p.isSpectator() && p.getBoundingBox().intersects(this.getBoundingBox().expand(0.2)))) {
            if (this.had.add(p.getUuid())) {
                Memory.give(p, GIVES);
                p.heal(HEALS);
                p.extinguish();
                world.playSound(null, this.getBlockPos(), DeepSounds.TEAR, SoundCategory.NEUTRAL, 1.0F, 1.0F);
                world.spawnParticles(DeepThings.WARM, p.getX(), p.getY() + 1.0, p.getZ(), 12, 0.5, 0.7, 0.5, 0.02);
                this.dataTracker.set(FULL, full - 0.34F);
            }
        }
    }

    @Override
    public void updateTrackedPositionAndAngles(double x, double y, double z, float yaw, float pitch, int steps, boolean interpolate) {
        this.toX = x;
        this.toY = y;
        this.toZ = z;
        this.steps = 3;
    }

    @Override
    public boolean canHit() {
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

    @Override
    public boolean isPushedByFluids() {
        return false;
    }

    @Override
    public Packet<ClientPlayPacketListener> createSpawnPacket() {
        return new EntitySpawnS2CPacket(this);
    }
}
