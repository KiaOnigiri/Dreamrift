package com.windykindy49.dreamrift.entity;

import com.windykindy49.dreamrift.core.Slumber;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.World;

/** A thrown handful of sleepy sand. Where it lands it bursts into a cloud: creatures fall asleep, players grow drowsy, and a drowsy player sleeps. */
public class SleepySandEntity extends ThrownItemEntity {
    public static final double RADIUS = 3.0;

    public SleepySandEntity(EntityType<? extends SleepySandEntity> type, World world) {
        super(type, world);
    }

    public SleepySandEntity(World world, LivingEntity owner) {
        super(ModEntities.SLEEPY_SAND, owner, world);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.SLEEPY_SAND;
    }

    @Override
    protected void onCollision(HitResult hit) {
        super.onCollision(hit);
        if (this.getWorld() instanceof ServerWorld world) {
            world.spawnParticles(ModParticles.SAND_CLOUD, this.getX(), this.getY() + 0.3, this.getZ(), 40, 1.2, 0.5, 1.2, 0.01);
            world.playSound(null, this.getBlockPos(), ModSounds.SAND_BURST, SoundCategory.NEUTRAL, 0.9F, 1.0F);
            for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, this.getBoundingBox().expand(RADIUS), LivingEntity::isAlive)) {
                if (e != this.getOwner() && e.squaredDistanceTo(this) <= RADIUS * RADIUS) {
                    Slumber.sandBy(e, this.getOwner());
                }
            }
            this.discard();
        }
    }
}
