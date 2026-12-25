package com.windykindy49.dreamrift.client.wonder;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.MovingSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.Vec3d;

/** A sound that goes on for as long as it is asked for, as loud as it is asked for just then, and that never begins or ends with a jerk. */
final class Hum extends MovingSoundInstance {
    private float want;

    private Hum(SoundEvent sound) {
        super(sound, SoundCategory.AMBIENT, SoundInstance.createRandom());
        this.repeat = true;
        this.repeatDelay = 0;
        this.volume = 0.001F;
    }

    /** Keeps such a sound going: hands back the one that is to be asked the next time. Something as quiet as nothing is let go. */
    static Hum keep(Hum now, SoundEvent sound, Vec3d at, float loud) {
        if (now == null || now.isDone()) {
            if (loud <= 0.01F) {
                return null;
            }
            now = new Hum(sound);
            now.go(at);
            now.want = loud;
            MinecraftClient.getInstance().getSoundManager().play(now);
            return now;
        }
        now.want = loud;
        now.go(at);
        return now;
    }

    private void go(Vec3d at) {
        this.x = at.x;
        this.y = at.y;
        this.z = at.z;
    }

    void end() {
        this.want = 0.0F;
    }

    void pitch(float pitch) {
        this.pitch = pitch;
    }

    @Override
    public boolean shouldAlwaysPlay() {
        return true;
    }

    @Override
    public void tick() {
        this.volume += (this.want - this.volume) * 0.06F;
        if (this.want <= 0.01F && this.volume < 0.012F) {
            this.setDone();
        }
    }

    /** Something far off, as the ear has it: played near by on the side it is on, since the game lets nothing be heard from so far. */
    static Vec3d towards(Vec3d ear, Vec3d what) {
        Vec3d to = what.subtract(ear);
        double l = to.length();
        return l < 7.0 ? what : ear.add(to.multiply(7.0 / l));
    }

    static void once(SoundEvent sound, Vec3d ear, Vec3d what, float loud, float pitch) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world != null) {
            Vec3d at = towards(ear, what);
            client.world.playSound(at.x, at.y, at.z, sound, SoundCategory.AMBIENT, loud, pitch, false);
        }
    }
}
