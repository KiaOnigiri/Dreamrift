package com.windykindy49.dreamrift.bed.item;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.bed.BedSounds;
import java.util.UUID;
import net.minecraft.advancement.criterion.Criteria;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.AttributeContainer;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsage;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

/**
 * To be small: half a block high, for a minute. One gets through a gap of half a block, creatures notice one late, and one's blow is a small one too. Who is
 * small is told to everybody by a mark on how fast they walk, which the game tells of all whom one sees; so each sees the other as small as they are.
 */
public final class Small extends StatusEffect {
    /** How large one is then, as a part of oneself; from what part of the usual way creatures notice one; how much weaker one's blow is, how much slower one's step. */
    public static final float SIZE = 0.27F;
    public static double NOTICED = 0.35;
    private static final double BLOW = -0.5, STEP = -0.15;
    /** How long a sip lasts, in ticks. */
    public static int LASTS = 1200;
    private static final UUID MARK = UUID.fromString("0b7a3d4e-8d1f-4d0a-9a43-9d5b6f1c2e07"), WEAK = UUID.fromString("0b7a3d4e-8d1f-4d0a-9a43-9d5b6f1c2e08");
    public static final StatusEffect SMALL = Registry.register(Registries.STATUS_EFFECT, Dreamrift.id("bed_small"), new Small());

    private Small() {
        super(StatusEffectCategory.NEUTRAL, 0xE2A0D8);
        this.addAttributeModifier(EntityAttributes.GENERIC_MOVEMENT_SPEED, MARK.toString(), STEP, EntityAttributeModifier.Operation.MULTIPLY_TOTAL);
        this.addAttributeModifier(EntityAttributes.GENERIC_ATTACK_DAMAGE, WEAK.toString(), BLOW, EntityAttributeModifier.Operation.MULTIPLY_TOTAL);
    }

    public static void init() {
    }

    /** Whether this one is small just now, on whichever side of the game it is asked. */
    public static boolean is(LivingEntity who) {
        if (!(who instanceof PlayerEntity) || who.getAttributes() == null) {
            return false;
        }
        EntityAttributeInstance pace = who.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
        return pace != null && pace.getModifier(MARK) != null;
    }

    @Override
    public void onApplied(LivingEntity entity, AttributeContainer attributes, int amplifier) {
        super.onApplied(entity, attributes, amplifier);
        entity.calculateDimensions();
    }

    @Override
    public void onRemoved(LivingEntity entity, AttributeContainer attributes, int amplifier) {
        super.onRemoved(entity, attributes, amplifier);
        entity.calculateDimensions();
    }

    @Override
    public boolean canApplyUpdateEffect(int duration, int amplifier) {
        return duration <= 3;
    }

    /** Where there is no room for one as one was, one does not grow yet. */
    @Override
    public void applyUpdateEffect(LivingEntity entity, int amplifier) {
        if (!entity.getWorld().isClient() && !fits(entity)) {
            entity.addStatusEffect(new StatusEffectInstance(SMALL, 30, 0, false, false, true));
        }
    }

    private static boolean fits(LivingEntity e) {
        // (it is enough if one can lie there, as the game has one do under a low ceiling)
        Box lying = new Box(e.getX() - 0.29, e.getY() + 0.01, e.getZ() - 0.29, e.getX() + 0.29, e.getY() + 0.59, e.getZ() + 0.29);
        return e.getWorld().isSpaceEmpty(e, lying);
    }

    /** The vial marked «Small»: six sips. */
    public static final class Vial extends Item {
        Vial(Settings settings) {
            super(settings);
        }

        @Override
        public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
            if (world instanceof ServerWorld sw) {
                user.addStatusEffect(new StatusEffectInstance(SMALL, LASTS, 0, false, false, true));
                sw.spawnParticles(ParticleTypes.POOF, user.getX(), user.getY() + 0.9, user.getZ(), 14, 0.25, 0.5, 0.25, 0.02);
                world.playSound(null, user.getX(), user.getY(), user.getZ(), BedSounds.SHRINKS, SoundCategory.PLAYERS, 0.9F, 1.0F);
                if (user instanceof ServerPlayerEntity p) {
                    Criteria.CONSUME_ITEM.trigger(p, stack);
                    com.windykindy49.dreamrift.bed.night.BedLearn.learn(p, "bed_vial");
                }
                if (!(user instanceof PlayerEntity p && p.getAbilities().creativeMode)) {
                    stack.damage(1, user, e -> e.sendToolBreakStatus(e.getActiveHand()));
                }
            }
            return stack;
        }

        @Override
        public int getMaxUseTime(ItemStack stack) {
            return 24;
        }

        @Override
        public UseAction getUseAction(ItemStack stack) {
            return UseAction.DRINK;
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            return ItemUsage.consumeHeldItem(world, user, hand);
        }
    }
}
