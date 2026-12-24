package com.windykindy49.dreamrift.deep.client;

import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepSounds;
import com.windykindy49.dreamrift.deep.entity.BellEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.MovingSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;

/** What one hears all the time: each layer hums its own way and passes over into the next, and the bell groans and runs while it moves. */
public final class DeepLoops {
    private static final SoundEvent[] PLACES = {DeepSounds.AMBIENT_PIER, DeepSounds.AMBIENT_TWILIGHT, DeepSounds.AMBIENT_STREET, DeepSounds.AMBIENT_WHALES};
    private static final Loop[] LOOPS = new Loop[PLACES.length];
    private static Loop run, air;
    private static int chainIn = 300, breathIn = 60;
    /** How much of the water one hears where one is: all of it out in it, less in the bell, little under a roof. */
    private static float open = 1.0F;

    private DeepLoops() {
    }

    /** How loud the voice of a place is at this depth: 0 the pier, 1 to 3 the layers. */
    private static float loud(int place, float depth) {
        if (place == 0) {
            return MathHelper.clamp(1.0F - depth / 14.0F, 0.0F, 1.0F);
        }
        float from = (place - 1) * Deep.LAYER, to = place == 3 ? 9999.0F : place * Deep.LAYER;
        return Math.min(place == 1 ? MathHelper.clamp(depth / 10.0F, 0.0F, 1.0F) : MathHelper.clamp((depth - from + 14.0F) / 28.0F, 0.0F, 1.0F), MathHelper.clamp((to + 14.0F - depth) / 28.0F, 0.0F, 1.0F));
    }

    /** How loud the game's own noise of water is: it is let through a little near the surface, and farther down there is only what the deep sounds like. */
    public static float water() {
        return MathHelper.clamp(0.34F - DeepClient.depth / 700.0F, 0.0F, 0.34F) * open;
    }

    static void tick(MinecraftClient client) {
        boolean sits = DeepClient.bell() != null, under = client.gameRenderer.getCamera().getPos().y < Deep.SURFACE, room = under && !sits && !DeepClient.inWater();
        open += MathHelper.clamp((sits && under ? 0.62F : room ? 0.30F : 1.0F) - open, -0.05F, 0.05F);
        float dry = room ? 0.55F : sits && under ? 0.30F : 0.0F;
        if (dry > 0.0F && (air == null || air.isDone())) {
            air = new Loop(DeepSounds.AMBIENT_AIR, SoundCategory.AMBIENT);
            client.getSoundManager().play(air);
        }
        if (air != null) {
            air.want = dry * (1.0F - DeepClient.veiled(0.0F) * 0.6F);
        }
        // one's own breath, slow; quicker as less is remembered; and in a helmet it is the helmet one hears
        if (!room && !sits && under && client.player != null && !client.player.isSpectator()) {
            if (--breathIn <= 0) {
                boolean copper = client.player.getEquippedStack(net.minecraft.entity.EquipmentSlot.HEAD).isOf(com.windykindy49.dreamrift.deep.DeepThings.SUIT_HELMET);
                float left = MathHelper.clamp(DeepClient.memory / (float)DeepClient.most, 0.0F, 1.0F);
                breathIn = (int)(92 + 70 * left) + client.world.random.nextInt(24);
                client.world.playSound(client.player.getX(), client.player.getEyeY(), client.player.getZ(), copper ? DeepSounds.DIVER_BREATH : DeepSounds.BREATH, SoundCategory.PLAYERS, copper ? 0.30F : 0.42F, 0.96F + client.world.random.nextFloat() * 0.08F, false);
            }
        } else {
            breathIn = 50;
        }
        for (int i = 0; i < PLACES.length; i++) {
            float want = loud(i, DeepClient.depth) * 0.6F * (under ? open : 1.0F) * (1.0F - DeepClient.veiled(0.0F) * 0.6F);
            if (want > 0.01F && (LOOPS[i] == null || LOOPS[i].isDone())) {
                LOOPS[i] = new Loop(PLACES[i], SoundCategory.AMBIENT);
                client.getSoundManager().play(LOOPS[i]);
            }
            if (LOOPS[i] != null) {
                LOOPS[i].want = want;
            }
        }
        BellEntity bell = DeepClient.bell();
        float moving = bell == null ? 0.0F : MathHelper.clamp((float)bell.getPos().subtract(bell.prevX, bell.prevY, bell.prevZ).length() * 5.0F, 0.0F, 1.0F);
        if (moving > 0.05F && (run == null || run.isDone())) {
            run = new Loop(DeepSounds.BELL_MOVE, SoundCategory.NEUTRAL);
            client.getSoundManager().play(run);
        }
        if (run != null) {
            run.want = moving * 0.7F;
            run.tone = 0.8F + moving * 0.35F;
        }
        // now and then a chain moves somewhere far off, though nobody is there to move it
        if (--chainIn <= 0 && client.world != null && client.player != null) {
            Random r = client.world.random;
            chainIn = 700 + r.nextInt(1500);
            client.world.playSound(client.player.getX() + (r.nextDouble() - 0.5) * 24.0, client.player.getY() + 10.0 * (r.nextDouble() - 0.2), client.player.getZ() + (r.nextDouble() - 0.5) * 24.0, DeepSounds.CHAIN_FAR, SoundCategory.AMBIENT,
                0.55F, 0.85F + r.nextFloat() * 0.2F, false);
        }
    }

    static void stop() {
        for (int i = 0; i < LOOPS.length; i++) {
            if (LOOPS[i] != null) {
                LOOPS[i].want = 0.0F;
                LOOPS[i].last = true;
                LOOPS[i] = null;
            }
        }
        if (air != null) {
            air.want = 0.0F;
            air.last = true;
            air = null;
        }
        open = 1.0F;
        if (run != null) {
            run.last = true;
            run.want = 0.0F;
            run = null;
        }
    }

    private static final class Loop extends MovingSoundInstance {
        float want, tone = 1.0F;
        boolean last;

        Loop(SoundEvent sound, SoundCategory category) {
            super(sound, category, SoundInstance.createRandom());
            this.repeat = true;
            this.repeatDelay = 0;
            this.volume = 0.011F;
            this.relative = true;
        }

        @Override
        public void tick() {
            MinecraftClient client = MinecraftClient.getInstance();
            this.volume += MathHelper.clamp(this.want - this.volume, -0.02F, 0.012F);
            this.pitch += (this.tone - this.pitch) * 0.1F;
            if (client.world == null || this.volume < 0.005F && this.want <= 0.01F) {
                this.setDone();
            }
            this.volume = Math.max(0.0F, this.volume);
        }

        @Override
        public boolean shouldAlwaysPlay() {
            return true;
        }
    }
}
