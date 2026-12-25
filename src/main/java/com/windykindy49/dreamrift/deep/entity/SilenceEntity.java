package com.windykindy49.dreamrift.deep.entity;

import com.windykindy49.dreamrift.deep.DeepSounds;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.Quiet;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ItemStackParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.World;

/** A bottle of silence on its way. The breaking of it is the last one hears. */
public class SilenceEntity extends ThrownItemEntity {
    public SilenceEntity(EntityType<? extends SilenceEntity> type, World world) {
        super(type, world);
    }

    public SilenceEntity(World world, LivingEntity by) {
        super(DeepThings.SILENCE, by, world);
    }

    @Override
    protected Item getDefaultItem() {
        return DeepThings.SILENCE_BOTTLE;
    }

    @Override
    protected float getGravity() {
        return 0.05F;
    }

    @Override
    protected void onCollision(HitResult hit) {
        if (this.getWorld() instanceof ServerWorld world) {
            Quiet.broken(world, this.getPos());                              // (before all else: nor does anything hear it break)
        }
        super.onCollision(hit);
        if (this.getWorld() instanceof ServerWorld world) {
            world.playSound(null, this.getX(), this.getY(), this.getZ(), DeepSounds.SILENCE_BREAK, SoundCategory.PLAYERS, 1.0F, 1.0F);
            world.spawnParticles(new ItemStackParticleEffect(ParticleTypes.ITEM, new ItemStack(DeepThings.SILENCE_BOTTLE)), this.getX(), this.getY() + 0.1, this.getZ(), 8, 0.12, 0.1, 0.12, 0.08);
            this.discard();
        }
    }
}
