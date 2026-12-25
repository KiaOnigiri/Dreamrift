package com.windykindy49.dreamrift.registry;

import com.windykindy49.dreamrift.Dreamrift;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.particle.DefaultParticleType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public final class ModParticles {
    /** Golden dust: dreams, moths, the headboard at night. */
    public static final DefaultParticleType DREAM_DUST = add("dream_dust");
    /** Dark red dust that hangs about nightmares and shades. */
    public static final DefaultParticleType NIGHTMARE_DUST = add("nightmare_dust");
    /** Dark violet dust with a spark in it: the Eater's, its nest's, and the Great Nightmare's. */
    public static final DefaultParticleType NIGHT_DUST = add("night_dust");
    /** The pale cloud of sleepy sand. */
    public static final DefaultParticleType SAND_CLOUD = add("sand_cloud");
    /** The little z that rises over a sleeper. */
    public static final DefaultParticleType ZZZ = add("zzz");
    /** A drop of rain falling upwards in a stormy dream. */
    public static final DefaultParticleType RISING_RAIN = add("rising_rain");
    /** A shard of the skin of the dream, seen where its edge is touched. */
    public static final DefaultParticleType EDGE_SHARD = add("edge_shard");

    private ModParticles() {
    }

    private static DefaultParticleType add(String name) {
        return Registry.register(Registries.PARTICLE_TYPE, Dreamrift.id(name), FabricParticleTypes.simple());
    }

    public static void init() {
    }
}
