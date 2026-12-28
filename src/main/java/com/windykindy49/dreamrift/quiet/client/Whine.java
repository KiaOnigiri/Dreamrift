package com.windykindy49.dreamrift.quiet.client;

import com.windykindy49.dreamrift.quiet.QuietThings;
import com.windykindy49.dreamrift.quiet.entity.MosquitoEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.MovingSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** The ringing of one mosquito: higher as it comes, lower as it goes, and a little silence when it has settled down to drink. */
final class Whine extends MovingSoundInstance {
    private final MosquitoEntity who;
    private float bend;

    Whine(MosquitoEntity who) {
        super(QuietThings.WHINE, SoundCategory.HOSTILE, SoundInstance.createRandom());
        this.who = who;
        this.repeat = true;
        this.repeatDelay = 0;
        this.volume = 0.01F;
        this.x = who.getX();
        this.y = who.getY();
        this.z = who.getZ();
    }

    @Override
    public void tick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (this.who.isRemoved() || !this.who.isAlive() || client.player == null || client.world != this.who.getWorld()) {
            this.volume *= 0.6F;
            if (this.volume < 0.02F) {
                this.setDone();
            }
            return;
        }
        this.x = this.who.getX();
        this.y = this.who.getY();
        this.z = this.who.getZ();
        Vec3d to = client.player.getEyePos().subtract(this.who.getPos()), goes = new Vec3d(this.who.getX() - this.who.prevX, this.who.getY() - this.who.prevY, this.who.getZ() - this.who.prevZ);
        float nears = (float)goes.dotProduct(to.normalize());
        this.bend += (MathHelper.clamp(nears * 0.9F, -0.16F, 0.16F) - this.bend) * 0.25F;
        // (each has a voice of its own)
        float own = 0.92F + (this.who.getId() * 37 % 17) / 100.0F;
        boolean sleeps = com.windykindy49.dreamrift.core.Slumber.sleeps(this.who);
        this.pitch = own * (1.0F + this.bend) * (this.who.there() ? 0.88F : 1.0F) + MathHelper.sin(this.who.age * 0.43F) * 0.012F;
        this.volume += ((sleeps ? 0.0F : this.who.there() ? 0.42F : 0.85F) - this.volume) * 0.1F;
    }

    @Override
    public boolean shouldAlwaysPlay() {
        return true;
    }
}
