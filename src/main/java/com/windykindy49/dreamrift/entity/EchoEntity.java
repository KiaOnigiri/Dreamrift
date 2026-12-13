package com.windykindy49.dreamrift.entity;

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
import net.minecraft.world.World;

/**
 * An echo: the pale shape that someone awake casts on the common plane, at the place where they stand in the waking world. It tells
 * that someone is there and nothing more: not who, not what they do.
 */
public class EchoEntity extends Entity {
    private static final TrackedData<Float> TALL = DataTracker.registerData(EchoEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private int stale;

    public EchoEntity(EntityType<? extends EchoEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
        this.noClip = true;
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(TALL, 1.8F);
    }

    /** How tall the one who casts it is. */
    public float getTall() {
        return this.dataTracker.get(TALL);
    }

    /** It is where its caster is now. */
    public void follow(double x, double y, double z, float tall) {
        this.stale = 0;
        if (Math.abs(this.getTall() - tall) > 0.05F) {
            this.dataTracker.set(TALL, tall);
        }
        if (this.squaredDistanceTo(x, y, z) > 1.0e-4) {
            this.setPosition(x, y, z);
        }
    }

    @Override
    public void tick() {
        super.tick();
        // no one casts it any more
        if (!this.getWorld().isClient() && ++this.stale > 60) {
            this.discard();
        }
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean isAttackable() {
        return false;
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
    public Packet<ClientPlayPacketListener> createSpawnPacket() {
        return new EntitySpawnS2CPacket(this);
    }
}
