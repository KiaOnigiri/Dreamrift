package com.windykindy49.dreamrift.hotel.entity;

import com.windykindy49.dreamrift.hotel.HotelSounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

/** Whoever lies in the bed as high as a house: a head on a pillow, a nightcap, and a hand that hangs over the edge. The room (Garden.Giant) says how soundly it sleeps. */
public class GiantEntity extends Entity {
    /** Sound asleep; stirring; awake, with its hand on the floor. */
    public static final int SLEEPS = 0, STIRS = 1, REACHES = 2;
    private static final TrackedData<Integer> STATE = DataTracker.registerData(GiantEntity.class, TrackedDataHandlerRegistry.INTEGER);
    public int stateAge;
    private int stateSeen;

    public GiantEntity(EntityType<? extends GiantEntity> type, World world) {
        super(type, world);
        this.noClip = true;
        this.setNoGravity(true);
        this.ignoreCameraFrustum = true;
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(STATE, SLEEPS);
    }

    public int state() {
        return this.dataTracker.get(STATE);
    }

    public void setState(int s) {
        this.dataTracker.set(STATE, s);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            if (this.state() != this.stateSeen) {
                this.stateSeen = this.state();
                this.stateAge = 0;
            } else {
                this.stateAge++;
            }
        } else if (this.state() == SLEEPS && this.age % 96 == 10) {
            this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(), HotelSounds.GIANT_SNORES, SoundCategory.HOSTILE, 3.0F, 1.0F);
        }
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return true;
    }

    @Override
    public Box getVisibilityBoundingBox() {
        return this.getBoundingBox().expand(20.0);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound n) {
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound n) {
    }
}
