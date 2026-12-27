package com.windykindy49.dreamrift.quiet;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.Item;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** The pillow off the chair. It throws whoever is struck a long way back, does them little harm, and makes no noise at all. */
public class PillowItem extends Item {
    /** How much harm it does, and how far it throws. */
    public static double HARM = 3.0, THROWS = 1.15;

    public PillowItem(Settings settings) {
        super(settings);
    }

    /** Somebody strikes with it. */
    static void strike(ServerPlayerEntity by, Entity whom) {
        ServerWorld world = by.getServerWorld();
        float swing = by.getAttackCooldownProgress(0.5F);
        by.resetLastAttackedTicks();
        if (!whom.isAttackable() || swing < 0.25F) {
            return;
        }
        Hearing.hush = true;
        try {
            boolean falls = by.fallDistance > 0.0F && !by.isOnGround() && !by.isClimbing() && !by.isTouchingWater() && swing > 0.9F;
            float harm = (float)HARM * (0.2F + swing * swing * 0.8F) * (falls ? 1.5F : 1.0F);
            if (!whom.damage(by.getDamageSources().playerAttack(by), harm)) {
                return;
            }
            float yaw = by.getYaw() * 0.017453292F;
            double far = THROWS * swing * (by.isSprinting() ? 1.35 : 1.0) * (falls ? 1.2 : 1.0);
            if (whom instanceof LivingEntity living) {
                if (living instanceof MobEntity mob && mob instanceof NightComer c && c.stride() != null && Duty.of(mob) != null) {
                    c.stride().thrown(Duty.of(mob).island);
                }
                living.takeKnockback(far, MathHelper.sin(yaw), -MathHelper.cos(yaw));
                living.addVelocity(0.0, 0.10 * swing, 0.0);
                living.velocityModified = true;
            }
        } finally {
            Hearing.hush = false;
        }
        Vec3d at = whom.getPos().add(0.0, whom.getHeight() * 0.6, 0.0);
        world.playSound(null, at.x, at.y, at.z, QuietThings.PUFF, SoundCategory.PLAYERS, 0.5F + 0.4F * swing, 0.9F + world.random.nextFloat() * 0.2F);
        world.spawnParticles(QuietThings.FEATHER, at.x, at.y, at.z, 3 + (int)(swing * 7.0F), 0.18, 0.2, 0.18, 0.06);
    }
}
