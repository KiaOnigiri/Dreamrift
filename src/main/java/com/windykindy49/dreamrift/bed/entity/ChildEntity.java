package com.windykindy49.dreamrift.bed.entity;

import java.util.Optional;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

/** The one who sleeps in the great bed: they have the face of the one whose room it is. They breathe, and turn their head when they are afraid; that is all they do. */
public class ChildEntity extends Entity {
    private static final TrackedData<Optional<UUID>> WHO = DataTracker.registerData(ChildEntity.class, TrackedDataHandlerRegistry.OPTIONAL_UUID);
    private static final TrackedData<String> NAME = DataTracker.registerData(ChildEntity.class, TrackedDataHandlerRegistry.STRING);

    public ChildEntity(EntityType<? extends ChildEntity> type, World world) {
        super(type, world);
        this.noClip = true;
        this.setNoGravity(true);
        this.ignoreCameraFrustum = true;
    }

    public void of(UUID who, String name) {
        this.dataTracker.set(WHO, Optional.ofNullable(who));
        this.dataTracker.set(NAME, name == null ? "" : name);
    }

    public UUID who() {
        return this.dataTracker.get(WHO).orElse(null);
    }

    public String name() {
        return this.dataTracker.get(NAME);
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(WHO, Optional.empty());
        this.dataTracker.startTracking(NAME, "");
    }

    @Override
    public Box getVisibilityBoundingBox() {
        return this.getBoundingBox().expand(60.0);
    }

    @Override
    public boolean shouldRender(double distance) {
        return true;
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
