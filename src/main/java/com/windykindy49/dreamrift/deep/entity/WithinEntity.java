package com.windykindy49.dreamrift.deep.entity;

import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.Ocean;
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
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** The eye as it is from within: a ball as large as a church, the iris with the light behind it, and on the wall of it, small and bright, everybody who sleeps just now. It is only drawn; the wall one runs against is laid by the generator. */
public class WithinEntity extends Entity {
    private static final TrackedData<Float> OPEN = DataTracker.registerData(WithinEntity.class, TrackedDataHandlerRegistry.FLOAT);
    /** Who sleeps on the server, as they were told last: their number, and what they are called. On the game of whoever looks. */
    public float open = 0.5F, prevOpen = 0.5F;

    public WithinEntity(EntityType<? extends WithinEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
        this.noClip = true;
        this.ignoreCameraFrustum = true;
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(OPEN, 0.5F);
    }

    public void of(Ocean ocean) {
        Vec3d at = Frame.middle(ocean, Frame.WITHIN);
        this.refreshPositionAndAngles(at.x, at.y, at.z, 0.0F, 0.0F);
    }

    public void open(float open) {
        this.dataTracker.set(OPEN, MathHelper.clamp(open, 0.0F, 1.0F));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            this.prevOpen = this.open;
            this.open += (this.dataTracker.get(OPEN) - this.open) * 0.3F;
        } else if (!Deep.is(this.getWorld())) {
            this.discard();
        }
    }

    @Override
    public boolean canHit() {
        return false;
    }

    @Override
    public boolean shouldRender(double distance) {
        return distance < 160.0 * 160.0;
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
