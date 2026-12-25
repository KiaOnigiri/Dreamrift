package com.windykindy49.dreamrift.bed.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

/** A figurine on the shelf of the room: the likeness of a pet the dreamer has, as large as the pet itself, which there is no more than a figurine. */
public class FigureEntity extends Entity {
    private static final TrackedData<NbtCompound> OF = DataTracker.registerData(FigureEntity.class, TrackedDataHandlerRegistry.NBT_COMPOUND);

    public FigureEntity(EntityType<? extends FigureEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
        this.noClip = true;
    }

    public void of(NbtCompound pet) {
        this.dataTracker.set(OF, pet);
    }

    /** What it is the likeness of, as the game writes such a creature. */
    public NbtCompound of() {
        return this.dataTracker.get(OF);
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(OF, new NbtCompound());
    }

    /** It stands on its shelf and does not stir. But it is always turned towards whoever has just looked away from it. */
    @Override
    public void tick() {
        super.tick();
        if (!this.getWorld().isClient() || this.age % 20 != this.getId() % 20) {
            return;
        }
        for (net.minecraft.entity.player.PlayerEntity p : this.getWorld().getPlayers()) {
            if (p.isMainPlayer() && p.squaredDistanceTo(this) < 80.0 * 80.0 && !Foe.sees(p, this)) {
                float yaw = (float)(net.minecraft.util.math.MathHelper.atan2(p.getZ() - this.getZ(), p.getX() - this.getX()) * 57.2957763671875) - 90.0F;
                this.setYaw(yaw);
                this.prevYaw = yaw;
            }
        }
    }

    @Override
    public net.minecraft.util.math.Box getVisibilityBoundingBox() {
        return this.getBoundingBox().expand(4.0);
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
