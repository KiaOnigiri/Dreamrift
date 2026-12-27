package com.windykindy49.dreamrift.hotel;

import com.windykindy49.dreamrift.Dreamrift;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.particle.DefaultParticleType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** What flies, falls and shines in the hotel and nowhere else. */
public final class HotelParticles {
    /** The print of a foot that has yet to be trodden in; the same of last night. */
    public static final DefaultParticleType STEP = add("hotel_step"), PAST_STEP = add("hotel_past_step");
    /** A flake of brass off the case of the master; and one of those who have been signed out, on the way home. */
    public static final DefaultParticleType BRASS = add("hotel_brass"), GUEST = add("hotel_guest");

    private HotelParticles() {
    }

    private static DefaultParticleType add(String name) {
        return Registry.register(Registries.PARTICLE_TYPE, Dreamrift.id(name), FabricParticleTypes.simple(name.equals("hotel_step") || name.equals("hotel_past_step")));
    }

    static void init() {
    }
}
