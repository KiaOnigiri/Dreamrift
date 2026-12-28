package com.windykindy49.dreamrift.deep.entity;

import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.Ocean;
import com.windykindy49.dreamrift.deep.vigil.Frame;
import com.windykindy49.dreamrift.deep.vigil.Lids;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** A lid of the one who sleeps, with the eye that wanders under it. It is only drawn; what bears one there is laid by {@link Lids}. */
public class LidEntity extends Entity {
    private static final TrackedData<Integer> WHICH = DataTracker.registerData(LidEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Float> OPEN = DataTracker.registerData(LidEntity.class, TrackedDataHandlerRegistry.FLOAT);
    /** How far it is laid open on the ground there: only on the server. Less than nothing as long as that is not known. */
    private double laid = -1.0;
    /** For the picture: how far it is open, 0 to 1. */
    public float open, prevOpen;
    private boolean fresh = true;

    public LidEntity(EntityType<? extends LidEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
        this.noClip = true;
        this.ignoreCameraFrustum = true;
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(WHICH, 0);
        this.dataTracker.startTracking(OPEN, 0.0F);
    }

    /** Which it is: the frame of the place it is in ({@link Frame}), and whether it is of the eye nobody sits on. */
    public void of(Ocean ocean, int frame, boolean other) {
        this.dataTracker.set(WHICH, frame * 2 + (other ? 1 : 0));
        Vec3d at = Frame.spot(ocean, frame, other ? -Frame.U : Frame.U, Frame.V, Frame.TOP);
        this.refreshPositionAndAngles(at.x, at.y, at.z, 0.0F, 0.0F);
    }

    public int frame() {
        return this.dataTracker.get(WHICH) >> 1;
    }

    public boolean other() {
        return (this.dataTracker.get(WHICH) & 1) != 0;
    }

    public float target() {
        return this.dataTracker.get(OPEN);
    }

    public void open(float open) {
        this.dataTracker.set(OPEN, MathHelper.clamp(open, 0.0F, 1.0F));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            this.prevOpen = this.fresh ? this.target() : this.open;
            this.open = this.fresh ? this.target() : this.open + (this.target() - this.open) * 0.30F;
            this.fresh = false;
            return;
        }
        ServerWorld world = (ServerWorld)this.getWorld();
        Ocean ocean = Ocean.at(this.getX());
        if (!Deep.is(world) || ocean == null) {
            this.discard();
            return;
        }
        if (this.other()) {
            return;
        }
        if (this.laid < 0.0) {
            // (when everybody woke, or went on to the next place, nobody was by to lay again what had given way: it is laid shut first)
            if (!Lids.there(world, ocean, this.frame())) {
                return;
            }
            Lids.lay(world, ocean, this.frame(), 1.0, 0.0);
            this.laid = 0.0;
        }
        // what bears one goes after it, a row at a time
        double want = Math.round(this.target() * 24.0) / 24.0;
        if (want != this.laid) {
            Lids.lay(world, ocean, this.frame(), this.laid, want);
            this.laid = want;
        }
    }

    @Override
    public boolean canHit() {
        return false;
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
