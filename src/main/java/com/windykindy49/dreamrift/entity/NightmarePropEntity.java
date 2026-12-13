package com.windykindy49.dreamrift.entity;

import com.windykindy49.dreamrift.registry.ModParticles;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.world.World;

/** A thing a nightmare is played with: the last flame that has to be walked to its heart, or the light of a goal that draws away. It is moved by the rule, not by itself. */
public class NightmarePropEntity extends Entity {
    public static final int WISP = 0, GOAL = 1, OMEN = 2, WINDOW = 3, MEMORY = 4;
    private static final TrackedData<Integer> KIND = DataTracker.registerData(NightmarePropEntity.class, TrackedDataHandlerRegistry.INTEGER);

    public NightmarePropEntity(EntityType<?> type, World world) {
        super(type, world);
        this.noClip = true;
        this.setNoGravity(true);
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(KIND, WISP);
    }

    public int getKind() {
        return this.dataTracker.get(KIND);
    }

    public void setKind(int kind) {
        this.dataTracker.set(KIND, kind);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            if (this.getKind() == WISP) {
                this.getWorld().addParticle(ParticleTypes.SMALL_FLAME, this.getX() + (this.random.nextDouble() - 0.5) * 0.2, this.getY() + 0.2, this.getZ() + (this.random.nextDouble() - 0.5) * 0.2, 0.0, 0.02, 0.0);
            } else if (this.getKind() == OMEN || this.getKind() == MEMORY) {
                if (this.age % 3 == 0) {
                    this.getWorld().addParticle(ModParticles.DREAM_DUST, this.getX() + (this.random.nextDouble() - 0.5) * 0.7, this.getY() + this.random.nextDouble() * 0.8, this.getZ() + (this.random.nextDouble() - 0.5) * 0.7,
                        0.0, 0.02, 0.0);
                }
            } else if (this.getKind() == WINDOW) {
                if (this.age % 8 == 0) {
                    this.getWorld().addParticle(ModParticles.EDGE_SHARD, this.getX() + (this.random.nextDouble() - 0.5) * 0.9, this.getY() + this.random.nextDouble() * 1.2, this.getZ() + (this.random.nextDouble() - 0.5) * 0.9,
                        0.0, 0.0, 0.0);
                }
            } else if (this.age % 2 == 0) {
                this.getWorld().addParticle(ModParticles.DREAM_DUST, this.getX() + (this.random.nextDouble() - 0.5) * 0.9, this.getY() + this.random.nextDouble() * 1.8, this.getZ() + (this.random.nextDouble() - 0.5) * 0.9,
                    0.0, 0.0, 0.0);
            }
        }
    }

    /** The omen is touched to be read; the rest is only looked at. */
    @Override
    public boolean canHit() {
        return (this.getKind() == OMEN || this.getKind() == MEMORY) && !this.isRemoved();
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
