package com.windykindy49.dreamrift.quiet.client;

import com.windykindy49.dreamrift.quiet.QuietThings;
import com.windykindy49.dreamrift.quiet.entity.WardEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;

/** By what one tells how deep somebody sleeps: how they breathe, and what letters go up over them. */
final class Sleep {
    private static int letter;

    private Sleep() {
    }

    /** How high the voice of each is. */
    private static float voice(int kind) {
        return switch (kind) {
            case WardEntity.BABY -> 1.42F;
            case WardEntity.CAT -> 1.75F;
            case WardEntity.SMITH -> 0.84F;
            case WardEntity.GOLEM -> 0.55F;
            case WardEntity.WARDEN -> 0.5F;
            default -> 1.0F;
        };
    }

    static void tick(ClientWorld world, WardEntity w, int ended) {
        if (w.thing()) {
            // (a thing does not breathe; what there is to be told of it is told otherwise)
            ThingRenderer.tick(world, w, ended);
            return;
        }
        if (w.mood() == WardEntity.WAKES || w.mood() == WardEntity.GONE || ended == 2) {
            return;
        }
        Random r = world.random;
        Vec3d head = w.head();
        float deep = w.sleep, voice = voice(w.kind()) * (0.97F + r.nextFloat() * 0.06F);
        // one breath in, one breath out: heard near by, and the quicker the lighter the sleep is
        float was = (w.breathBefore + MathHelper.HALF_PI) / MathHelper.TAU, now = (w.breath + MathHelper.HALF_PI) / MathHelper.TAU;
        boolean in = MathHelper.floor(was) != MathHelper.floor(now), out = MathHelper.floor(was + 0.5F) != MathHelper.floor(now + 0.5F);
        float loud = MathHelper.lerp(deep, 0.62F, 0.44F), quick = MathHelper.lerp(deep, 1.22F, 0.94F);
        boolean snores = w.mood() == WardEntity.SNORES;
        if (w.kind() == WardEntity.WARDEN) {
            if (in) {
                QuietClient.sound(world, head, com.windykindy49.dreamrift.quiet.QuietMore.WARDEN_BREATH, SoundCategory.NEUTRAL, MathHelper.lerp(deep, 1.0F, 0.75F), quick * (0.96F + r.nextFloat() * 0.08F));
            }
        } else if (in) {
            QuietClient.sound(world, head, snores ? QuietThings.SNORE : QuietThings.BREATH, SoundCategory.NEUTRAL, snores ? 0.95F : loud, voice * quick);
        } else if (out) {
            QuietClient.sound(world, head, snores ? QuietThings.WHISTLE : QuietThings.BREATH_OUT, SoundCategory.NEUTRAL, snores ? 0.6F : loud, voice * quick);
            if (w.kind() == WardEntity.CAT && deep > 0.6F) {
                QuietClient.sound(world, head, SoundEvents.ENTITY_CAT_PURR, SoundCategory.NEUTRAL, 0.35F, 0.95F);
            }
        }
        if (w.mood() == WardEntity.WHIMPERS) {
            if (r.nextInt(14) == 0) {
                world.addParticle(QuietThings.WET, head.x + (r.nextDouble() - 0.5) * 0.2, head.y + 0.05, head.z + (r.nextDouble() - 0.5) * 0.2, (r.nextDouble() - 0.5) * 0.05, 0.09, (r.nextDouble() - 0.5) * 0.05);
            }
            return;
        }
        if (w.mood() == WardEntity.HALF) {
            return;
        }
        // deep: great slow letters, close after one another; light: small pale ones, now and then; hardly asleep: none at all
        if (--letter <= 0) {
            letter = (int)MathHelper.lerp(deep, 74.0F, 21.0F) + r.nextInt(6);
            if (deep > 0.12F) {
                world.addParticle(QuietThings.LETTER, head.x + (r.nextDouble() - 0.5) * 0.12, head.y + 0.34, head.z + (r.nextDouble() - 0.5) * 0.12, deep, snores ? 1.0 : 0.0, 0.0);
            }
        }
    }
}
