package com.windykindy49.dreamrift.deep.entity;

import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepSounds;
import com.windykindy49.dreamrift.deep.Ocean;
import com.windykindy49.dreamrift.deep.Post;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.world.World;

/** The train at the halt: an engine, the mail, and a carriage with lights in its windows. For everybody who has got in there is somebody more behind the glass. When all are there it goes, without a whistle. */
public class TrainEntity extends Entity {
    /** Where the middle of it stands, told from the chain; how long it is on either side of that, in blocks. */
    public static final int STANDS = -7;
    public static final double HALF = 15.5;
    /** How fast it goes in the end, in blocks a tick, and how long it takes to get there. */
    private static final double FAST = 0.85, GATHERS = 260.0;
    private static final TrackedData<Integer> ABOARD = DataTracker.registerData(TrainEntity.class, TrackedDataHandlerRegistry.INTEGER), GOES = DataTracker.registerData(TrainEntity.class, TrackedDataHandlerRegistry.INTEGER);
    /** How far its wheels have run, for the picture. */
    public double run, prevRun;
    /** When each of them got in: for the picture. */
    public final int[] since = new int[6];
    private int steps;
    private double toX, toY, toZ;

    public TrainEntity(EntityType<? extends TrainEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
        this.noClip = true;
        this.ignoreCameraFrustum = true;
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(ABOARD, 0);
        this.dataTracker.startTracking(GOES, 0);
    }

    public boolean aboard(int who, float age) {
        return (this.dataTracker.get(ABOARD) >> who & 1) != 0;
    }

    public void aboard(int all) {
        this.dataTracker.set(ABOARD, all);
    }

    public void boards(int who) {
        this.dataTracker.set(ABOARD, this.dataTracker.get(ABOARD) | 1 << who);
        this.getWorld().playSound(null, this.getX() - 6.0, this.getY() + 1.5, this.getZ(), DeepSounds.TRAIN_DOOR, SoundCategory.NEUTRAL, 1.2F, 1.0F);
    }

    /** In so many ticks it moves. */
    public void leaves(int in) {
        if (this.dataTracker.get(GOES) == 0) {
            this.dataTracker.set(GOES, -in);
        }
    }

    /** Less than nothing while it waits to go, then the ticks it has been going. */
    public int goes() {
        return this.dataTracker.get(GOES);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            double was = this.getX();
            if (this.steps > 0) {
                this.setPosition(this.getX() + (this.toX - this.getX()) / this.steps, this.getY() + (this.toY - this.getY()) / this.steps, this.getZ() + (this.toZ - this.getZ()) / this.steps);
                this.steps--;
            }
            this.prevRun = this.run;
            this.run += this.getX() - was;
            for (int i = 0; i < this.since.length; i++) {
                this.since[i] = this.aboard(i, 0.0F) ? this.since[i] + 1 : 0;
            }
            return;
        }
        ServerWorld world = (ServerWorld)this.getWorld();
        Ocean ocean = Ocean.at(this.getX());
        int g = this.goes();
        if (ocean == null || !Deep.is(world) || g == 0 && ocean.gone) {
            this.discard();
            return;
        }
        if (g == 0) {
            if (this.age % 90 == 0) {
                world.playSound(null, this.getX() + 11.0, this.getY() + 1.0, this.getZ(), DeepSounds.TRAIN_BREATH, SoundCategory.NEUTRAL, 0.9F, 0.95F + this.random.nextFloat() * 0.1F);
            }
            return;
        }
        this.dataTracker.set(GOES, g + 1 == 0 ? 1 : g + 1);
        if (g < 0) {
            if (g == -60) {
                world.playSound(null, this.getX(), this.getY() + 1.5, this.getZ(), DeepSounds.TRAIN_DOOR, SoundCategory.NEUTRAL, 1.4F, 0.9F);
            }
            return;
        }
        if (g == 1) {
            bears(world, ocean, false);
            world.playSoundFromEntity(null, this, DeepSounds.TRAIN_GOES, SoundCategory.NEUTRAL, 4.0F, 1.0F);
        }
        double t = Math.min(1.0, g / GATHERS);
        this.setPosition(this.getX() + FAST * t * t, this.getY(), this.getZ());
        if (g == 200) {
            Post.left(world, ocean);
        }
        if (this.getX() - ocean.x() > 236.0) {
            Post.left(world, ocean);
            this.discard();
        }
    }

    /** What one runs against while it stands: it is longer than the game looks for a creature, so something that is not to be seen stands there in its stead. */
    public static void bears(ServerWorld world, Ocean ocean, boolean stands) {
        net.minecraft.util.math.BlockPos first = new net.minecraft.util.math.BlockPos(ocean.x() + STANDS - 15, com.windykindy49.dreamrift.deep.White.TOP + 2, ocean.z() + com.windykindy49.dreamrift.deep.White.RAILS - 1);
        net.minecraft.block.BlockState now = world.getBlockState(first), want = stands ? com.windykindy49.dreamrift.deep.DeepThings.BEARS.getDefaultState() : net.minecraft.block.Blocks.CAVE_AIR.getDefaultState();
        if (now.isOf(com.windykindy49.dreamrift.deep.DeepThings.BEARS) == stands) {
            return;
        }
        for (net.minecraft.util.math.BlockPos p : net.minecraft.util.math.BlockPos.iterate(first, first.add(30, 2, 2))) {
            world.setBlockState(p, want, net.minecraft.block.Block.NOTIFY_LISTENERS | net.minecraft.block.Block.FORCE_STATE);
        }
    }

    @Override
    public boolean canHit() {
        return false;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        return false;
    }

    @Override
    public void updateTrackedPositionAndAngles(double x, double y, double z, float yaw, float pitch, int steps, boolean interpolate) {
        this.toX = x;
        this.toY = y;
        this.toZ = z;
        this.steps = 3;
        this.setYaw(yaw);
    }

    @Override
    public boolean shouldRender(double distance) {
        return distance < 220.0 * 220.0;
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
