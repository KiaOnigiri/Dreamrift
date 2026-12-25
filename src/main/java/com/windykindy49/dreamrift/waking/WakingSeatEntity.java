package com.windykindy49.dreamrift.waking;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** What one sits on when one sits on a chair: nothing that is to be seen. It is there for as long as somebody sits on it. */
public class WakingSeatEntity extends Entity {
    /** Where whoever gets up is to stand. */
    Vec3d beside;

    public WakingSeatEntity(EntityType<? extends WakingSeatEntity> type, World world) {
        super(type, world);
        this.noClip = true;
        this.setNoGravity(true);
    }

    @Override
    protected void initDataTracker() {
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.getWorld().isClient() && !this.hasPassengers() && this.age > 10) {
            this.discard();
        }
    }

    @Override
    public double getMountedHeightOffset() {
        return 0.0;
    }

    @Override
    public Vec3d updatePassengerForDismount(LivingEntity passenger) {
        return this.beside != null ? this.beside : super.updatePassengerForDismount(passenger);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
    }
}
