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

    @Override
    public net.minecraft.util.math.Box getVisibilityBoundingBox() {
        return this.getBoundingBox().expand(2.0);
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
