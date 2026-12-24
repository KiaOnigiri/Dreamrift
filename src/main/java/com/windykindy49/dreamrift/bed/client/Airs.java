package com.windykindy49.dreamrift.bed.client;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.night.NightRun;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.MovingSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;

/** The air of the room, which one hears without noticing: in the evening voices and a tap far off behind the door, in the dark a hum with nothing in it. */
final class Airs {
    private static Air evening, night;

    private Airs() {
    }

    private static final class Air extends MovingSoundInstance {
        private final boolean dark;

        Air(SoundEvent what, boolean dark) {
            super(what, SoundCategory.AMBIENT, SoundInstance.createRandom());
            this.dark = dark;
            this.repeat = true;
            this.repeatDelay = 0;
            this.volume = 0.01F;
            this.relative = true;
            this.attenuationType = SoundInstance.AttenuationType.NONE;
        }

        @Override
        public boolean shouldAlwaysPlay() {
            return true;
        }

        @Override
        public void tick() {
            MinecraftClient client = MinecraftClient.getInstance();
            if (!Night.in(client.world)) {
                this.volume -= 0.05F;
                if (this.volume <= 0.0F) {
                    this.setDone();
                }
                return;
            }
            float d = Night.dark(0.0F) * (1.0F - Night.dawn(0.0F));
            float want = this.dark ? d * (0.45F + 0.5F * Night.fear(0.0F)) : (1.0F - d) * (Night.phase() == NightRun.Phase.CRY ? 0.0F : 0.5F);
            this.volume += (want - this.volume) * 0.05F;
            this.pitch = this.dark ? 1.0F - 0.18F * Night.fear(0.0F) : 1.0F;
        }
    }

    static void tick(MinecraftClient client) {
        if (!Night.in(client.world)) {
            return;
        }
        if (evening == null || !client.getSoundManager().isPlaying(evening) && client.world.getTime() % 40L == 0L) {
            evening = new Air(BedSounds.AIR_EVENING, false);
            client.getSoundManager().play(evening);
        }
        if (night == null || !client.getSoundManager().isPlaying(night) && client.world.getTime() % 40L == 20L) {
            night = new Air(BedSounds.AIR_NIGHT, true);
            client.getSoundManager().play(night);
        }
    }
}
