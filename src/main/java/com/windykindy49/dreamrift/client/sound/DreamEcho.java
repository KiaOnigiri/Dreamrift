package com.windykindy49.dreamrift.client.sound;

import com.windykindy49.dreamrift.Dreamrift;
import net.fabricmc.loader.api.FabricLoader;
import org.lwjgl.openal.AL10;
import org.lwjgl.openal.AL11;
import org.lwjgl.openal.ALC10;
import org.lwjgl.openal.EXTEfx;

/**
 * How places answer. The game's own sounds are dry everywhere; in the places of the mod every sound that has a spot in the world is
 * given to the place, which answers after its own manner, and on its way to the ear loses as much of its heights as the place takes.
 * This goes through the effects of OpenAL, which the game carries with it and does not use. Where they are missing, where the listener
 * has turned this off, or where a mod is at work that reckons the echo of the whole world, nothing is done.
 */
public final class DreamEcho {
    private static final String[] OTHERS = {"sound_physics_remastered", "soundphysics", "sound_physics_perfected"};
    private static volatile boolean works;
    private static boolean eax;
    private static int slot, effect, given, straight, sunken;
    private static volatile Place.Echo wanted;
    private static Place.Echo set;

    private DreamEcho() {
    }

    /** Whether places answer on this machine. */
    public static boolean works() {
        return works;
    }

    /** Whether sounds are dulled by the place now, and need not be dulled otherwise. */
    public static boolean dulls() {
        Place.Echo echo = wanted;
        return works && echo != null && echo.dull() < 0.6F;
    }

    static void want(Place place) {
        wanted = place == null ? null : place.echo;
    }

    /** The game has opened a device: what is needed is made in it. */
    public static void born(long device) {
        works = false;
        set = null;
        if (!SoundSettings.echo) {
            return;
        }
        for (String other : OTHERS) {
            if (FabricLoader.getInstance().isModLoaded(other)) {
                return;
            }
        }
        try {
            if (!ALC10.alcIsExtensionPresent(device, "ALC_EXT_EFX") || ALC10.alcGetInteger(device, EXTEfx.ALC_MAX_AUXILIARY_SENDS) < 1) {
                return;
            }
            AL10.alGetError();
            slot = EXTEfx.alGenAuxiliaryEffectSlots();
            effect = EXTEfx.alGenEffects();
            EXTEfx.alEffecti(effect, EXTEfx.AL_EFFECT_TYPE, EXTEfx.AL_EFFECT_EAXREVERB);
            eax = AL10.alGetError() == AL10.AL_NO_ERROR;
            if (!eax) {
                EXTEfx.alEffecti(effect, EXTEfx.AL_EFFECT_TYPE, EXTEfx.AL_EFFECT_REVERB);
            }
            given = EXTEfx.alGenFilters();
            EXTEfx.alFilteri(given, EXTEfx.AL_FILTER_TYPE, EXTEfx.AL_FILTER_LOWPASS);
            straight = EXTEfx.alGenFilters();
            EXTEfx.alFilteri(straight, EXTEfx.AL_FILTER_TYPE, EXTEfx.AL_FILTER_LOWPASS);
            sunken = EXTEfx.alGenFilters();
            EXTEfx.alFilteri(sunken, EXTEfx.AL_FILTER_TYPE, EXTEfx.AL_FILTER_LOWPASS);
            works = AL10.alGetError() == AL10.AL_NO_ERROR;
        } catch (RuntimeException | LinkageError e) {
            Dreamrift.LOG.info("The places of dreams will not echo here: {}", e.toString());
        }
    }

    /** The device is closed, and everything made in it is gone with it. */
    public static void gone() {
        works = false;
        set = null;
    }

    /** A sound is about to begin (on the thread of sounds): it is given to the place. What stands at the listener's own ear, music and menus and air, is left alone. */
    public static void dress(int source) {
        Place.Echo echo = wanted;
        if (!works || echo == null) {
            return;
        }
        try {
            if (AL10.alGetSourcei(source, AL10.AL_SOURCE_RELATIVE) == AL10.AL_TRUE) {
                return;
            }
            if (echo != set) {
                tune(echo);
            }
            AL11.alSource3i(source, EXTEfx.AL_AUXILIARY_SEND_FILTER, slot, 0, given);
            if (echo.dull() < 0.99F) {
                AL10.alSourcei(source, EXTEfx.AL_DIRECT_FILTER, straight);
            }
            if (AL10.alGetError() != AL10.AL_NO_ERROR) {
                works = false;
                Dreamrift.LOG.info("The places of dreams have ceased to echo: OpenAL would not take it");
            }
        } catch (RuntimeException | LinkageError e) {
            works = false;
        }
    }

    /**
     * A sound that is going on (on the thread of sounds) reaches the ear as it reaches one who has sunk so far into sleep, 0 to 1; at nothing it goes the way the
     * place has for it again. See {@link Hearing}.
     */
    public static void sink(int source, float deep) {
        if (!works) {
            return;
        }
        try {
            if (deep > 0.0F) {
                EXTEfx.alFilterf(sunken, EXTEfx.AL_LOWPASS_GAIN, 1.0F - 0.62F * deep);
                EXTEfx.alFilterf(sunken, EXTEfx.AL_LOWPASS_GAINHF, clamp((float)Math.pow(0.012, deep), 0.012F, 1.0F));
                AL10.alSourcei(source, EXTEfx.AL_DIRECT_FILTER, sunken);
            } else {
                Place.Echo echo = wanted;
                boolean dull = echo != null && echo == set && echo.dull() < 0.99F && AL10.alGetSourcei(source, AL10.AL_SOURCE_RELATIVE) != AL10.AL_TRUE;
                AL10.alSourcei(source, EXTEfx.AL_DIRECT_FILTER, dull ? straight : EXTEfx.AL_FILTER_NULL);
            }
            AL10.alGetError();
        } catch (RuntimeException | LinkageError e) {
            works = false;
        }
    }

    private static void tune(Place.Echo e) {
        set = e;
        if (eax) {
            EXTEfx.alEffectf(effect, EXTEfx.AL_EAXREVERB_DENSITY, 1.0F);
            EXTEfx.alEffectf(effect, EXTEfx.AL_EAXREVERB_DIFFUSION, 0.9F);
            EXTEfx.alEffectf(effect, EXTEfx.AL_EAXREVERB_GAIN, 0.6F);
            EXTEfx.alEffectf(effect, EXTEfx.AL_EAXREVERB_GAINHF, 0.35F + 0.5F * e.dark());
            EXTEfx.alEffectf(effect, EXTEfx.AL_EAXREVERB_GAINLF, 0.8F);
            EXTEfx.alEffectf(effect, EXTEfx.AL_EAXREVERB_DECAY_TIME, clamp(e.seconds(), 0.1F, 20.0F));
            EXTEfx.alEffectf(effect, EXTEfx.AL_EAXREVERB_DECAY_HFRATIO, clamp(e.dark(), 0.1F, 2.0F));
            EXTEfx.alEffectf(effect, EXTEfx.AL_EAXREVERB_DECAY_LFRATIO, 0.9F);
            EXTEfx.alEffectf(effect, EXTEfx.AL_EAXREVERB_REFLECTIONS_GAIN, clamp(e.first(), 0.0F, 3.16F));
            EXTEfx.alEffectf(effect, EXTEfx.AL_EAXREVERB_REFLECTIONS_DELAY, clamp(e.wide(), 0.0F, 0.3F));
            EXTEfx.alEffectf(effect, EXTEfx.AL_EAXREVERB_LATE_REVERB_GAIN, clamp(e.late(), 0.0F, 10.0F));
            EXTEfx.alEffectf(effect, EXTEfx.AL_EAXREVERB_LATE_REVERB_DELAY, clamp(e.wide() * 0.7F, 0.0F, 0.1F));
            EXTEfx.alEffectf(effect, EXTEfx.AL_EAXREVERB_MODULATION_TIME, 1.4F);
            EXTEfx.alEffectf(effect, EXTEfx.AL_EAXREVERB_MODULATION_DEPTH, clamp(e.sway(), 0.0F, 1.0F));
        } else {
            EXTEfx.alEffectf(effect, EXTEfx.AL_REVERB_GAIN, 0.6F);
            EXTEfx.alEffectf(effect, EXTEfx.AL_REVERB_GAINHF, 0.35F + 0.5F * e.dark());
            EXTEfx.alEffectf(effect, EXTEfx.AL_REVERB_DECAY_TIME, clamp(e.seconds(), 0.1F, 20.0F));
            EXTEfx.alEffectf(effect, EXTEfx.AL_REVERB_DECAY_HFRATIO, clamp(e.dark(), 0.1F, 2.0F));
            EXTEfx.alEffectf(effect, EXTEfx.AL_REVERB_REFLECTIONS_GAIN, clamp(e.first(), 0.0F, 3.16F));
            EXTEfx.alEffectf(effect, EXTEfx.AL_REVERB_REFLECTIONS_DELAY, clamp(e.wide(), 0.0F, 0.3F));
            EXTEfx.alEffectf(effect, EXTEfx.AL_REVERB_LATE_REVERB_GAIN, clamp(e.late(), 0.0F, 10.0F));
            EXTEfx.alEffectf(effect, EXTEfx.AL_REVERB_LATE_REVERB_DELAY, clamp(e.wide() * 0.7F, 0.0F, 0.1F));
        }
        EXTEfx.alAuxiliaryEffectSloti(slot, EXTEfx.AL_EFFECTSLOT_EFFECT, effect);
        EXTEfx.alFilterf(given, EXTEfx.AL_LOWPASS_GAIN, clamp(e.send(), 0.0F, 1.0F));
        EXTEfx.alFilterf(given, EXTEfx.AL_LOWPASS_GAINHF, 0.8F);
        EXTEfx.alFilterf(straight, EXTEfx.AL_LOWPASS_GAIN, 1.0F);
        EXTEfx.alFilterf(straight, EXTEfx.AL_LOWPASS_GAINHF, clamp(e.dull(), 0.02F, 1.0F));
    }

    private static float clamp(float v, float least, float most) {
        return Math.max(least, Math.min(most, v));
    }
}
