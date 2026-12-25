package com.windykindy49.dreamrift.bed.entity;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.Rooms;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

/** The light that comes from under one's bed in one's own dream: warm, along the floor, and a music box in it, far off. It has no body. */
public class UnderlightEntity extends Entity {
    /** The plot of the dream it shines in, which is that of the room it shines from. */
    public int plot = -1;

    public UnderlightEntity(EntityType<? extends UnderlightEntity> type, World world) {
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
        if (this.getWorld().isClient()) {
            return;
        }
        if (this.age % 20 == 0 && !Rooms.lightHolds(this)) {
            this.discard();
            return;
        }
        if (this.age % 640 == 40) {
            this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(), BedSounds.LULLABY, SoundCategory.AMBIENT, 0.35F, 1.0F);
        }
    }

    @Override
    public Box getVisibilityBoundingBox() {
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
