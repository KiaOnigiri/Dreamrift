package com.windykindy49.dreamrift.deep.client;

import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepSounds;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.entity.BellEntity;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.MovingSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;

/** What one hears all the time besides the air of the place ({@link DeepPlaces}): the water outside, through brass or a wall; the bell while it moves; one's own breath, and the strokes of whoever swims. */
public final class DeepLoops {
    /** How far one swims with one stroke, in blocks. */
    private static final double STROKE = 2.1;
    private static final Map<PlayerEntity, double[]> SWUM = new WeakHashMap<>();
    private static Loop run, outside;
    private static SoundEvent through;
    private static int chainIn = 300, breathIn = 60;

    private DeepLoops() {
    }

    static void tick(MinecraftClient client) {
        boolean sits = DeepClient.bell() != null, under = client.gameRenderer.getCamera().getPos().y < Deep.SURFACE, room = under && !sits && !DeepClient.inWater();
        float hazy = 1.0F - DeepClient.veiled(0.0F) * 0.6F;
        // what is outside is heard inside, and one layer passes over into the next
        SoundEvent out = sits && under || room ? DeepPlaces.outside() : null;
        if (outside != null && (outside.isDone() || out != through)) {
            outside.leave();
            outside = null;
        }
        if (out != null && outside == null) {
            through = out;
            outside = new Loop(out, SoundCategory.AMBIENT);
            client.getSoundManager().play(outside);
        }
        if (outside != null) {
            outside.want = (sits ? 0.34F : 0.16F) * hazy;
        }
        breathe(client, sits, under, room);
        for (PlayerEntity p : client.world.getPlayers()) {
            swims(client, p);
        }
        BellEntity bell = DeepClient.bell();
        float moving = bell == null ? 0.0F : MathHelper.clamp((float)bell.getPos().subtract(bell.prevX, bell.prevY, bell.prevZ).length() * 5.0F, 0.0F, 1.0F);
        if (moving > 0.05F && (run == null || run.isDone())) {
            run = new Loop(DeepSounds.BELL_MOVE, SoundCategory.NEUTRAL);
            client.getSoundManager().play(run);
        }
        if (run != null) {
            run.want = moving * 0.8F;
            run.tone = 0.8F + moving * 0.35F;
        }
        // now and then a chain moves somewhere far off, though nobody is there to move it
        if (--chainIn <= 0) {
            Random r = client.world.random;
            chainIn = 900 + r.nextInt(1900);
            client.world.playSound(client.player.getX() + (r.nextDouble() - 0.5) * 24.0, client.player.getY() + 10.0 * (r.nextDouble() - 0.2), client.player.getZ() + (r.nextDouble() - 0.5) * 24.0, DeepSounds.CHAIN_FAR, SoundCategory.AMBIENT,
                1.4F, 0.9F + r.nextFloat() * 0.15F, false);
        }
    }

    /** One's own breath, slow; quicker as less is remembered; and in a helmet it is the helmet one hears. */
    private static void breathe(MinecraftClient client, boolean sits, boolean under, boolean room) {
        if (room || sits || !under || client.player.isSpectator()) {
            breathIn = 50;
        } else if (--breathIn <= 0) {
            boolean copper = client.player.getEquippedStack(EquipmentSlot.HEAD).isOf(DeepThings.SUIT_HELMET);
            float left = MathHelper.clamp(DeepClient.memory / (float)DeepClient.most, 0.0F, 1.0F);
            breathIn = (int)(96 + 76 * left) + client.world.random.nextInt(24);
            client.world.playSound(client.player.getX(), client.player.getEyeY(), client.player.getZ(), copper ? DeepSounds.DIVER_BREATH : DeepSounds.BREATH, SoundCategory.PLAYERS, copper ? 0.45F : 0.55F, 0.96F + client.world.random.nextFloat() * 0.08F, false);
        }
    }

    /** The game itself hears no swimming in a sea that has no blocks of water: whoever swims there is heard once in so many blocks. */
    private static void swims(MinecraftClient client, PlayerEntity p) {
        double[] way = SWUM.computeIfAbsent(p, k -> new double[1]);
        if (p.isSpectator() || p.hasVehicle() || p.isOnGround() || p.getAbilities().flying || !Deep.wet(client.world, BlockPos.ofFloored(p.getX(), p.getBodyY(0.6), p.getZ()))) {
            way[0] = STROKE * 0.6;
            return;
        }
        double step = Math.sqrt(MathHelper.square(p.getX() - p.prevX) + MathHelper.square(p.getY() - p.prevY) + MathHelper.square(p.getZ() - p.prevZ));
        way[0] += step < 0.03 || step > 4.0 ? 0.0 : step;
        if (way[0] >= STROKE) {
            way[0] = 0.0;
            Random r = client.world.random;
            client.world.playSound(p.getX(), p.getY() + 0.6, p.getZ(), DeepSounds.STROKE, SoundCategory.PLAYERS, p.isSprinting() ? 0.55F : 0.4F, 0.92F + r.nextFloat() * 0.16F, false);
        }
    }

    static void stop() {
        if (outside != null) {
            outside.leave();
            outside = null;
        }
        if (run != null) {
            run.leave();
            run = null;
        }
        SWUM.clear();
    }

    private static final class Loop extends MovingSoundInstance {
        private float want, tone = 1.0F;
        private boolean leaves;

        Loop(SoundEvent sound, SoundCategory category) {
            super(sound, category, SoundInstance.createRandom());
            this.repeat = true;
            this.repeatDelay = 0;
            this.volume = 0.011F;
            this.relative = true;
            this.attenuationType = AttenuationType.NONE;
        }

        /** It fades, and is over. */
        void leave() {
            this.want = 0.0F;
            this.leaves = true;
        }

        @Override
        public void tick() {
            this.volume = Math.max(0.0F, this.volume + MathHelper.clamp(this.want - this.volume, -0.02F, 0.012F));
            this.pitch += (this.tone - this.pitch) * 0.1F;
            if (MinecraftClient.getInstance().world == null || this.volume < 0.005F && (this.leaves || this.want <= 0.01F)) {
                this.setDone();
            }
        }

        @Override
        public boolean shouldAlwaysPlay() {
            return true;
        }
    }
}
