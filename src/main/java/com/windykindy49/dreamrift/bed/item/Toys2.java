package com.windykindy49.dreamrift.bed.item;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.block.BedThings;
import com.windykindy49.dreamrift.bed.entity.Friendly;
import net.minecraft.advancement.criterion.Criteria;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** The things of the later nights, as one holds them. */
public final class Toys2 {
    private Toys2() {
    }

    /** A cup of cocoa from the stove of the doll's house. It mends what hurts, and warms; the cup is left over. */
    public static final class Cocoa extends Item {
        /** How much it mends, in half hearts. */
        public static float MENDS = 6.0F;

        Cocoa(Settings settings) {
            super(settings);
        }

        @Override
        public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
            if (user instanceof ServerPlayerEntity p) {
                Criteria.CONSUME_ITEM.trigger(p, stack);
                p.incrementStat(Stats.USED.getOrCreateStat(this));
            }
            if (!world.isClient()) {
                user.heal(MENDS);
                user.removeStatusEffect(StatusEffects.SLOWNESS);
                user.removeStatusEffect(StatusEffects.WEAKNESS);
                user.setFrozenTicks(0);
                if (user instanceof PlayerEntity p) {
                    p.getHungerManager().add(4, 0.4F);
                    if (!p.getAbilities().creativeMode) {
                        BedThings.give(p, new ItemStack(BedItems.CUP));
                        return ItemStack.EMPTY;
                    }
                }
            }
            return stack;
        }

        @Override
        public int getMaxUseTime(ItemStack stack) {
            return 32;
        }

        @Override
        public UseAction getUseAction(ItemStack stack) {
            return UseAction.DRINK;
        }

        @Override
        public SoundEvent getDrinkSound() {
            return SoundEvents.ITEM_HONEY_BOTTLE_DRINK;
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            return net.minecraft.item.ItemUsage.consumeHeldItem(world, user, hand);
        }
    }

    /** A needle with a button for a guard. It strikes fast; and with it one can lunge, further than one's arm goes. */
    public static final class Rapier extends Item {
        /** What a blow of it does, in half hearts, and what a lunge does; how far a lunge carries, in blocks; how long till the next one, in ticks. */
        public static float BLOW = 6.0F, LUNGE = 10.0F;
        public static double REACHES = 4.2;
        public static int RESTS = 26;
        private Multimap<EntityAttribute, EntityAttributeModifier> held;
        private float blow = -1.0F;

        Rapier(Settings settings) {
            super(settings);
        }

        @Override
        public Multimap<EntityAttribute, EntityAttributeModifier> getAttributeModifiers(EquipmentSlot slot) {
            if (slot != EquipmentSlot.MAINHAND) {
                return super.getAttributeModifiers(slot);
            }
            if (this.held == null || this.blow != BLOW) {
                this.blow = BLOW;
                this.held = ImmutableMultimap.of(EntityAttributes.GENERIC_ATTACK_DAMAGE, new EntityAttributeModifier(ATTACK_DAMAGE_MODIFIER_ID, "Weapon modifier", BLOW - 1.0F, EntityAttributeModifier.Operation.ADDITION),
                    EntityAttributes.GENERIC_ATTACK_SPEED, new EntityAttributeModifier(ATTACK_SPEED_MODIFIER_ID, "Weapon modifier", -1.7, EntityAttributeModifier.Operation.ADDITION));
            }
            return this.held;
        }

        @Override
        public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
            stack.damage(1, attacker, e -> e.sendEquipmentBreakStatus(EquipmentSlot.MAINHAND));
            return true;
        }

        @Override
        public boolean canMine(net.minecraft.block.BlockState state, World world, net.minecraft.util.math.BlockPos pos, PlayerEntity miner) {
            return !miner.isCreative();
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (hand == Hand.OFF_HAND || user.isSneaking()) {
                return TypedActionResult.pass(stack);
            }
            Vec3d look = user.getRotationVec(1.0F), flat = new Vec3d(look.x, 0.0, look.z);
            flat = flat.lengthSquared() < 1.0E-4 ? Vec3d.ZERO : flat.normalize();
            if (user.isOnGround()) {
                user.addVelocity(flat.x * 0.75, 0.12, flat.z * 0.75);
            }
            user.getItemCooldownManager().set(this, RESTS);
            if (world instanceof ServerWorld sw) {
                world.playSound(null, user.getX(), user.getEyeY(), user.getZ(), BedSounds.RAPIER, SoundCategory.PLAYERS, 0.8F, 1.0F);
                Vec3d from = user.getEyePos(), to = from.add(look.multiply(REACHES));
                LivingEntity hit = null;
                double near = Double.MAX_VALUE;
                for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, new Box(from, to).expand(1.0), e -> e != user && e.isAlive() && e.canHit() && !e.isTeammate(user) && !(e instanceof Friendly f && f.friendOf(user)) && !e.isConnectedThroughVehicle(user))) {
                    var at = e.getBoundingBox().expand(0.3).raycast(from, to);
                    double far = e.getBoundingBox().contains(from) ? 0.0 : at.isPresent() ? at.get().squaredDistanceTo(from) : Double.MAX_VALUE;
                    if (far < near && user.canSee(e)) {
                        near = far;
                        hit = e;
                    }
                }
                if (hit != null) {
                    hit.damage(user.getDamageSources().playerAttack(user), LUNGE);
                    hit.takeKnockback(0.3, -look.x, -look.z);
                    sw.spawnParticles(ParticleTypes.CRIT, hit.getX(), hit.getBodyY(0.6), hit.getZ(), 8, 0.2, 0.2, 0.2, 0.2);
                    stack.damage(2, user, p -> p.sendToolBreakStatus(hand));
                }
            }
            user.swingHand(hand, true);
            return TypedActionResult.success(stack, false);
        }
    }
}
