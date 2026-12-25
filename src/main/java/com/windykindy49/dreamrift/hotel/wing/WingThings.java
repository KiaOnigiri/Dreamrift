package com.windykindy49.dreamrift.hotel.wing;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;

import com.windykindy49.dreamrift.Dreamrift;

/** What there is beyond the hundredth number and nowhere else. */
public final class WingThings {
    // ---- what is heard there
    public static final SoundEvent STEP_BEHIND = add("ambient.wing.step_behind"), TURNED = add("ambient.wing.turned"), VACATED = add("ambient.wing.vacated");

    private WingThings() {
    }

    private static SoundEvent add(String name) {
        return Registry.register(Registries.SOUND_EVENT, Dreamrift.id(name), SoundEvent.of(Dreamrift.id(name)));
    }

    static void init() {
    }
}
