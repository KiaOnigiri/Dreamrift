package com.windykindy49.dreamrift.mixin.waking.client;

import com.windykindy49.dreamrift.waking.client.LucidView;
import com.windykindy49.dreamrift.waking.client.WakingClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Smoke that sinks, flames that lean towards whoever comes in; and motes that hang in the air while a dream stands still. */
@Mixin(ParticleManager.class)
public abstract class MotesMixin {
    private static boolean dreamrift$of(WakingClient.Shown s, double x, double y, double z) {
        for (BlockPos p : s.at) {
            if (p.getSquaredDistance(x, y - 0.3, z) < 2.6) {
                return true;
            }
        }
        return false;
    }

    @Inject(method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;", at = @At("RETURN"))
    private void dreamrift$otherwise(ParticleEffect parameters, double x, double y, double z, double velocityX, double velocityY, double velocityZ, CallbackInfoReturnable<Particle> cir) {
        Particle p = cir.getReturnValue();
        if (WakingClient.kind == 0 || p == null) {
            return;
        }
        ParticleType<?> t = parameters.getType();
        WakingClient.Shown down = WakingClient.odd("smoke_down"), lean = WakingClient.odd("flames_lean");
        if (down != null && (t == ParticleTypes.SMOKE || t == ParticleTypes.LARGE_SMOKE || t == ParticleTypes.CAMPFIRE_COSY_SMOKE || t == ParticleTypes.CAMPFIRE_SIGNAL_SMOKE) && dreamrift$of(down, x, y, z)) {
            boolean fire = t == ParticleTypes.CAMPFIRE_COSY_SMOKE || t == ParticleTypes.CAMPFIRE_SIGNAL_SMOKE;
            double a = p.hashCode() * 0.7;
            // over the edge of what burns, and down
            p.gravityStrength = fire ? 0.0008F : 0.09F;
            p.setVelocity(Math.cos(a) * (fire ? 0.035 : 0.012), fire ? -0.012 : -0.01, Math.sin(a) * (fire ? 0.035 : 0.012));
            p.setMaxAge(fire ? 90 : 46);
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (lean != null && client.player != null && (t == ParticleTypes.FLAME || t == ParticleTypes.SOUL_FIRE_FLAME || t == ParticleTypes.SMOKE) && dreamrift$of(lean, x, y, z)) {
            Vec3d to = client.player.getEyePos().subtract(x, y, z).normalize().multiply(t == ParticleTypes.SMOKE ? 0.022 : 0.03);
            p.setVelocity(to.x, to.y * 0.4 + 0.002, to.z);
        }
    }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void dreamrift$hang(CallbackInfo ci) {
        if (LucidView.still()) {
            ci.cancel();
        }
    }

    @ModifyVariable(method = "renderParticles", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float dreamrift$hang(float tickDelta) {
        return LucidView.still() ? 1.0F : tickDelta;
    }
}
