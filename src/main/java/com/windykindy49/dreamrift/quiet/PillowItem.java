package com.windykindy49.dreamrift.quiet;

import com.windykindy49.dreamrift.quiet.entity.PillowShotEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** The pillow off the chair. It throws whoever is struck a long way back, does them little harm, and makes no noise at all. */
public class PillowItem extends Item {
    /** How much harm it does, and how far it throws. */
    public static double HARM = 3.0, THROWS = 1.15;

    public PillowItem(Settings settings) {
        super(settings);
    }

    /** Somebody throws it: it flies as far as it flies, and comes back into their hands. */
    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        if (!QuietWorld.is(world)) {
            return TypedActionResult.pass(stack);
        }
        if (player instanceof ServerPlayerEntity by) {
            PillowShotEntity.thrown(by, stack);
            world.playSound(null, by.getX(), by.getEyeY(), by.getZ(), QuietThings.THROWN, SoundCategory.PLAYERS, 0.5F, 0.92F + world.random.nextFloat() * 0.16F);
        }
        player.getItemCooldownManager().set(this, 10);
        return TypedActionResult.success(ItemStack.EMPTY, world.isClient());
    }

    /** It is back with whoever has thrown it. */
    public static void caught(ServerPlayerEntity by, ItemStack pillow) {
        if (by.getMainHandStack().isEmpty()) {
            by.setStackInHand(Hand.MAIN_HAND, pillow);
        } else {
            Pockets.gives(by, pillow);
        }
    }

    /** Whether it is a pillow that strikes: in somebody's hand, or out of it, or out of what throws them. */
    public static boolean soft(DamageSource source) {
        return source.getSource() instanceof PillowShotEntity || source.getSource() instanceof PlayerEntity p && source.getAttacker() == p && p.getMainHandStack().isOf(QuietThings.PILLOW);
    }

    /** It hits somebody out of the air: {@code hard} beside a full blow by hand, and it throws them the way it flew. */
    public static void lands(ServerWorld world, Entity pillow, ServerPlayerEntity by, Entity whom, Vec3d way, float hard) {
        Hearing.hush = true;
        try {
            whom.timeUntilRegen = 0;
            if (!whom.isAttackable() || !whom.damage(world.getDamageSources().thrown(pillow, by), (float)HARM * hard)) {
                return;
            }
            if (whom instanceof LivingEntity living) {
                if (living instanceof MobEntity mob && mob instanceof NightComer c && c.stride() != null && Duty.of(mob) != null) {
                    c.stride().thrown(Duty.of(mob).island);
                }
                living.takeKnockback(THROWS * Math.min(1.0F, hard), -way.x, -way.z);
                living.addVelocity(0.0, 0.10, 0.0);
                living.velocityModified = true;
            }
        } finally {
            Hearing.hush = false;
        }
        Vec3d at = whom.getPos().add(0.0, whom.getHeight() * 0.6, 0.0);
        world.playSound(null, at.x, at.y, at.z, QuietThings.PUFF, SoundCategory.PLAYERS, 0.8F, 0.9F + world.random.nextFloat() * 0.2F);
        world.spawnParticles(QuietThings.FEATHER, at.x, at.y, at.z, 8, 0.18, 0.2, 0.18, 0.06);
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
