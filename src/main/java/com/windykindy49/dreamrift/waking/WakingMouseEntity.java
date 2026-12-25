package com.windykindy49.dreamrift.waking;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.world.World;

/** The mouse of the house. By itself it is nowhere to be met: it is what one is, or a friend is, where there is no other beast to be. */
public class WakingMouseEntity extends PathAwareEntity {
    public WakingMouseEntity(EntityType<? extends WakingMouseEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 4.0).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.28);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return WakingThings.SQUEAK;
    }

    @Override
    protected float getSoundVolume() {
        return 0.5F;
    }
}
