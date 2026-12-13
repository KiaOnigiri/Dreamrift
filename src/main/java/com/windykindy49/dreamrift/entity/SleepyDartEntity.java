package com.windykindy49.dreamrift.entity;

import com.windykindy49.dreamrift.core.Slumber;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** A sleepy dart in flight. */
public class SleepyDartEntity extends PersistentProjectileEntity {
    public SleepyDartEntity(EntityType<? extends SleepyDartEntity> type, World world) {
        super(type, world);
        this.setDamage(0.5);
    }

    public SleepyDartEntity(World world, LivingEntity owner) {
        super(ModEntities.SLEEPY_DART, owner, world);
        this.setDamage(0.5);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient() && !this.inGround && this.age % 2 == 0) {
            this.getWorld().addParticle(ModParticles.SAND_CLOUD, this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
        }
    }

    @Override
    protected void onHit(LivingEntity target) {
        super.onHit(target);
        // the scratch would wake what the sand has just laid down, so the sand comes a moment after
        if (!this.getWorld().isClient() && target.isAlive()) {
            Slumber.later(() -> {
                if (target.isAlive()) {
                    Slumber.sandBy(target, this.getOwner());
                }
            });
        }
    }

    @Override
    protected ItemStack asItemStack() {
        return new ItemStack(ModItems.SLEEPY_DART);
    }
}
