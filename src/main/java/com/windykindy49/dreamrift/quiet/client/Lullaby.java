package com.windykindy49.dreamrift.quiet.client;

import com.windykindy49.dreamrift.quiet.QuietThings;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.MovingSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.MathHelper;

/**
 * The lullaby, and nothing else tells one so plainly how it stands: while the sleep is deep all of them play, and as it grows lighter one after another falls silent, first the bells, then
 * whoever hums, then the bow and the harp, and last the music box. When there is nothing left but the clock, they are about to wake. All of them are played from beginning to end at the same time;
 * only how loud each of them is changes.
 */
final class Lullaby {
    /** Below how deep a sleep each of them falls silent; how loud it is; and where it sits about the listener: to the right, above, before. */
    private static final float[] SILENT = {0.14F, 0.30F, 0.46F, 0.62F, 0.78F, -1.0F, -1.0F}, LOUD = {0.62F, 0.50F, 0.50F, 0.46F, 0.42F, 0.34F, 0.80F};
    private static final float[][] SITS = {{0.25F, 0.1F, -1.0F}, {-0.85F, 0.0F, -0.6F}, {0.85F, 0.1F, -0.5F}, {0.0F, 0.2F, 1.0F}, {-0.3F, 0.9F, -0.4F}, {0.0F, 0.6F, -0.8F}, {0.0F, -0.6F, -0.7F}};
    private static Voice[] voices;
    /** So long have they been asked for only to have them ready: they are begun together when all are. */
    private static int warm;
    private static float all, slow = 1.0F;

    private Lullaby() {
    }

    static void drop() {
        voices = null;
        warm = 0;
        all = 0.0F;
    }

    static void tick(MinecraftClient client, boolean told) {
        boolean plays = told && QuietClient.here(client) && client.player != null;
        if (!plays) {
            if (voices != null) {
                for (Voice v : voices) {
                    v.leaves = true;
                }
                drop();
            }
            warm = 0;
            return;
        }
        if (voices == null) {
            // what has to be fetched first would come in late, and they would never be together again: so all of them are fetched, unheard, and then begun at one stroke
            if (warm++ == 0) {
                for (SoundEvent s : QuietThings.LULLABY) {
                    client.getSoundManager().play(new Fetch(s));
                }
            }
            if (warm > 30) {
                voices = new Voice[QuietThings.LULLABY.length];
                for (int i = 0; i < voices.length; i++) {
                    voices[i] = new Voice(QuietThings.LULLABY[i], SITS[i]);
                    client.getSoundManager().play(voices[i]);
                }
            }
            return;
        }
        int end = QuietClient.ended;
        float deep = end == 1 ? 1.0F : QuietClient.depth;
        // when it is over, well: all of them once more, and away into the morning. When they wake the box runs down
        float want = end == 0 ? 1.0F : end == 1 ? MathHelper.clamp(1.0F - (QuietClient.endedFor - 30) / 70.0F, 0.0F, 1.0F) : MathHelper.clamp(1.0F - QuietClient.endedFor / 26.0F, 0.0F, 1.0F);
        all = end == 0 ? MathHelper.stepTowards(all, want, 0.02F) : Math.min(all, want);
        slow = end == 2 ? Math.max(0.5F, slow - 0.022F) : MathHelper.stepTowards(slow, MathHelper.lerp(MathHelper.clamp(deep * 3.0F, 0.0F, 1.0F), 0.965F, 1.0F), 0.001F);
        for (int i = 0; i < voices.length; i++) {
            Voice v = voices[i];
            float on = i == 5 ? MathHelper.lerp(MathHelper.clamp(deep / 0.4F, 0.0F, 1.0F), 1.9F, 0.55F) : MathHelper.clamp((deep - SILENT[i]) / 0.06F, 0.0F, 1.0F);
            if (i == 6) {
                // (a drum goes along under it for as long as he is there who comes at the end)
                on = QuietClient.fights() ? 1.0F : 0.0F;
            }
            if (end == 2 && i > 0 && i != 5) {
                on = 0.0F;
            }
            v.want = on * LOUD[i] * all;
            v.as = slow;
            // (one that the game has dropped cannot be put back in step: then all begin anew)
            if (v.age > 60 && !client.getSoundManager().isPlaying(v) && end == 0) {
                for (Voice o : voices) {
                    o.leaves = true;
                }
                drop();
                return;
            }
        }
    }

    /** One of them. */
    private static final class Voice extends MovingSoundInstance {
        private float want, as = 1.0F;
        private boolean leaves;
        private int age;

        Voice(SoundEvent sound, float[] sits) {
            super(sound, SoundCategory.RECORDS, SoundInstance.createRandom());
            this.repeat = true;
            this.repeatDelay = 0;
            this.volume = 0.0001F;
            this.relative = true;
            this.attenuationType = AttenuationType.NONE;
            this.x = sits[0];
            this.y = sits[1];
            this.z = sits[2];
        }

        @Override
        public void tick() {
            this.age++;
            this.volume = MathHelper.stepTowards(this.volume, this.leaves ? 0.0F : Math.max(0.0001F, this.want), this.leaves ? 0.05F : 0.012F);
            this.pitch = this.as;
            if (this.leaves && this.volume <= 0.0F) {
                this.setDone();
            }
        }

        @Override
        public boolean shouldAlwaysPlay() {
            return true;
        }
    }

    /** Has a sound fetched, and is never heard. */
    private static final class Fetch extends MovingSoundInstance {
        private int age;

        Fetch(SoundEvent sound) {
            super(sound, SoundCategory.RECORDS, SoundInstance.createRandom());
            this.volume = 0.0001F;
            this.relative = true;
            this.attenuationType = AttenuationType.NONE;
        }

        @Override
        public void tick() {
            if (++this.age > 24) {
                this.setDone();
            }
        }

        @Override
        public boolean shouldAlwaysPlay() {
            return true;
        }
    }
}
