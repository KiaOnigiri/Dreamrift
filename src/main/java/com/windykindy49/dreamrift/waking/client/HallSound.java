package com.windykindy49.dreamrift.waking.client;

import com.windykindy49.dreamrift.waking.WakingThings;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.MovingSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;

/** The quiet of the halls out of doors: there while one is under their ceiling, gone where it rains on one. */
final class HallSound extends MovingSoundInstance {
    private static HallSound now;

    private HallSound() {
        super(WakingThings.HALL, SoundCategory.AMBIENT, SoundInstance.createRandom());
        this.repeat = true;
        this.repeatDelay = 0;
        this.volume = 0.01F;
        this.relative = true;
    }

    static void tick(MinecraftClient client) {
        if (WakingClient.kind == 4 && (now == null || now.isDone())) {
            now = new HallSound();
            client.getSoundManager().play(now);
        }
    }

    @Override
    public boolean shouldAlwaysPlay() {
        return true;
    }

    @Override
    public void tick() {
        MinecraftClient client = MinecraftClient.getInstance();
        boolean here = WakingClient.kind == 4 && client.world != null && client.player != null;
        float want = here ? client.world.isSkyVisible(BlockPos.ofFloored(client.player.getEyePos())) ? 0.12F : 0.6F : 0.0F;
        this.volume += (want - this.volume) * 0.04F;
        if (!here && this.volume < 0.02F) {
            this.setDone();
            now = null;
        }
    }
}
