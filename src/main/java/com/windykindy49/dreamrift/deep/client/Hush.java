package com.windykindy49.dreamrift.deep.client;

import com.windykindy49.dreamrift.deep.DeepSounds;
import com.windykindy49.dreamrift.deep.entity.PassingEntity;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.TickableSoundInstance;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * No sound. In the fifth layer there is none at all, whoever makes it, out in the water; in a bell or under a dome a little of it comes back, as if one had water in one's ears. What is left is one's own
 * heart, which one cannot shut out, and the telephone. The same comes of a bottle of silence, about the place where it was broken.
 */
public final class Hush {
    /** What is never quite nothing: a line that goes round is stopped for good if its loudness is. */
    private static final float NEXT_TO_NOTHING = 0.0004F;
    private static float shut, told;
    private static int beatIn;
    /** How fast the heart goes, in beats a minute. */
    static float beats = 58.0F;
    /** Places where a bottle has been broken: where, how far it reaches, and till when. */
    private static final List<Broken> BROKEN = new ArrayList<>();

    private record Broken(Vec3d at, float reach, long until) {
    }

    private Hush() {
    }

    /** How much of all sound is gone for the listener: 0 none of it, 1 all. */
    public static float shut() {
        return shut;
    }

    static void broken(Vec3d at, float reach, int ticks) {
        BROKEN.add(new Broken(at, reach, DeepClient.age + ticks));
        told = -1.0F;
    }

    /** Whether this is about where a bottle was broken. */
    static boolean within(Vec3d at) {
        for (Broken b : BROKEN) {
            if (b.at.squaredDistanceTo(at) < b.reach * b.reach) {
                return true;
            }
        }
        return false;
    }

    static List<Vec3d> places() {
        return BROKEN.stream().map(Broken::at).toList();
    }

    /** What one hears of oneself, or on a wire, is not the water's to take. */
    private static boolean own(SoundInstance sound, SoundCategory category) {
        return category == SoundCategory.MASTER || category == SoundCategory.VOICE || sound != null && sound.getId().equals(DeepSounds.PHONE_VOICE.getId());
    }

    /** What is left of the loudness of a sound of this kind that comes from there. */
    public static float left(SoundInstance sound, SoundCategory category) {
        if (own(sound, category)) {
            return 1.0F;
        }
        float is = shut;
        if (!BROKEN.isEmpty() && sound != null && !sound.isRelative() && within(new Vec3d(sound.getX(), sound.getY(), sound.getZ()))) {
            is = 1.0F;
        }
        return Math.max(NEXT_TO_NOTHING, (1.0F - is) * (1.0F - is));
    }

    /** Whether it need not begin at all: then there is no caption to it either. */
    public static boolean mutes(SoundInstance sound) {
        return !(sound instanceof TickableSoundInstance) && sound.getCategory() != null && left(sound, sound.getCategory()) < 0.01F;
    }

    static void leave() {
        shut = 0.0F;
        told = 0.0F;
        beatIn = 0;
        BROKEN.clear();
    }

    static void tick(MinecraftClient client) {
        for (Iterator<Broken> i = BROKEN.iterator(); i.hasNext(); ) {
            if (i.next().until <= DeepClient.age) {
                i.remove();
                told = -1.0F;
            }
        }
        boolean deep = DeepClient.here();
        float hush = deep ? DeepSky.hush() : 0.0F;
        Vec3d eye = client.gameRenderer.getCamera().getPos();
        float want = !BROKEN.isEmpty() && within(eye) ? 1.0F : hush * (DeepClient.inWater() ? 1.0F : 0.62F);
        shut += MathHelper.clamp(want - shut, -0.04F, 0.022F);
        if (Math.abs(shut - told) > 0.02F || shut != told && (shut == 0.0F || shut == 1.0F)) {
            told = shut;
            // (which kind it is told of makes no difference: the engine goes through all that is being heard)
            client.getSoundManager().updateSoundVolume(SoundCategory.AMBIENT, client.options.getSoundVolume(SoundCategory.AMBIENT));
        }
        if (hush > 0.55F && client.player != null && !client.player.isSpectator()) {
            heart(client, hush);
        } else {
            beatIn = 0;
        }
    }

    /** Slow; it quickens with one's own haste, and slows down when something very large is on its way: that is how one knows. */
    private static void heart(MinecraftClient client, float hush) {
        double fast = client.player.getVelocity().horizontalLength();
        float want = 58.0F + (float)MathHelper.clamp(fast * 90.0, 0.0, 26.0) + (1.0F - client.player.getHealth() / client.player.getMaxHealth()) * 30.0F;
        for (PassingEntity e : client.world.getEntitiesByClass(PassingEntity.class, client.player.getBoundingBox().expand(140.0), e -> true)) {
            double far = e.nose(client.player.getPos());
            if (far < 90.0) {
                want = Math.min(want, 34.0F + (float)Math.max(0.0, far) * 0.27F);
            }
        }
        beats += MathHelper.clamp(want - beats, -0.6F, 0.35F);
        if (--beatIn <= 0) {
            beatIn = Math.round(1200.0F / Math.max(24.0F, beats));
            client.getSoundManager().play(PositionedSoundInstance.master(DeepSounds.HEART, 0.92F + (beats - 58.0F) * 0.002F, 0.35F + 0.35F * hush));
        }
    }
}
