package com.windykindy49.dreamrift.bed.entity;

import net.minecraft.entity.LivingEntity;

/** Whoever is not a thing by light, but does not care to have a torch shone at them either. */
public interface Shone {
    void shoneOn(LivingEntity by);
}
