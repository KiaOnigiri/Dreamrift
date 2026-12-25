package com.windykindy49.dreamrift.bed.item;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.entity.HookEntity;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Equipment;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** What there is to be had out of the wardrobe. */
public final class Toys3 {
    private Toys3() {
    }

    /** A spool with a bent pin on its thread: the pin holds where it catches, and the thread draws one there. */
    public static final class Grapple extends Item {
        /** How long till it can be thrown again, in ticks. */
        public static int RESTS = 12;

        Grapple(Settings settings) {
            super(settings);
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (world instanceof ServerWorld sw) {
                HookEntity out = HookEntity.of(user);
                if (out != null) {
                    out.back();
                } else {
                    sw.spawnEntity(new HookEntity(sw, user));
                    world.playSound(null, user.getX(), user.getEyeY(), user.getZ(), BedSounds.HOOK_FLIES, SoundCategory.PLAYERS, 0.8F, 1.0F);
                    user.getItemCooldownManager().set(this, RESTS);
                }
            }
            return TypedActionResult.success(stack, world.isClient());
        }

        /** Whether the pin of this one is out, for its picture. */
        public static boolean out(LivingEntity who) {
            return who instanceof PlayerEntity p && HookEntity.of(p) != null;
        }
    }

    /** Slippers. In them one is not heard, even when one runs. */
    public static final class Slippers extends Item implements Equipment {
        private static final UUID ID = UUID.fromString("5d2f1c1e-6a4b-4bd8-9c1a-1f6e2f0a7c51");
        private final Multimap<EntityAttribute, EntityAttributeModifier> worn = ImmutableMultimap.of(EntityAttributes.GENERIC_ARMOR, new EntityAttributeModifier(ID, "Armor modifier", 1.0, EntityAttributeModifier.Operation.ADDITION));

        Slippers(Settings settings) {
            super(settings);
        }

        @Override
        public EquipmentSlot getSlotType() {
            return EquipmentSlot.FEET;
        }

        @Override
        public SoundEvent getEquipSound() {
            return SoundEvents.ITEM_ARMOR_EQUIP_LEATHER;
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            return this.equipAndSwap(this, world, user, hand);
        }

        @Override
        public Multimap<EntityAttribute, EntityAttributeModifier> getAttributeModifiers(EquipmentSlot slot) {
            return slot == EquipmentSlot.FEET ? this.worn : super.getAttributeModifiers(slot);
        }

        public static boolean on(LivingEntity who) {
            return who.getEquippedStack(EquipmentSlot.FEET).isOf(BedItems.SLIPPERS);
        }
    }

    /** A pocket handkerchief with a thread at each corner. Whoever holds it falls as a feather does. */
    public static final class Parachute extends Item {
        /** How fast one falls under it at the most, in blocks a tick, and how much of it one second in the air wears off, in uses. */
        public static double FALLS = 0.14;
        public static int WEARS = 1;

        Parachute(Settings settings) {
            super(settings);
        }

        /** Whether it is open over this one's head just now. */
        public static boolean open(LivingEntity who) {
            return (who.getMainHandStack().isOf(BedItems.PARACHUTE) || who.getOffHandStack().isOf(BedItems.PARACHUTE)) && !who.isOnGround() && !who.isSneaking() && !who.hasVehicle() && !who.isTouchingWater() && !who.isClimbing()
                && !who.isFallFlying() && !(who instanceof PlayerEntity p && (p.getAbilities().flying || HookEntity.of(p) != null)) && who.getVelocity().y < -0.06;
        }

        @Override
        public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
            if (!(entity instanceof LivingEntity who) || !(who.getMainHandStack() == stack || who.getOffHandStack() == stack) || !open(who)) {
                return;
            }
            Vec3d v = who.getVelocity();
            if (v.y < -FALLS) {
                // (whoever carries it is moved by their own side of the game)
                Vec3d on = Vec3d.fromPolar(0.0F, who.getYaw()).multiply(0.010);
                who.setVelocity(v.x * 1.01 + on.x, v.y + (-FALLS - v.y) * 0.35, v.z * 1.01 + on.z);
            }
            who.fallDistance = 0.0F;
            if (!world.isClient() && world.getTime() % 20 == 0) {
                stack.damage(WEARS, who, e -> e.sendEquipmentBreakStatus(who.getMainHandStack() == stack ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND));
            }
        }
    }

    /** A sachet of lavender. Moths do not come near whoever has one; and one that is laid down keeps them from the place. */
    public static final class Lavender extends Item {
        Lavender(Settings settings) {
            super(settings);
        }

        @Override
        public ActionResult useOnBlock(ItemUsageContext ctx) {
            return Toys.lay(ctx, ctx.getStack());
        }
    }

    /** Something off the chair. In a basket it stays where it is; anywhere else it goes back when the light goes out. */
    public static final class Garment extends Item {
        public final com.windykindy49.dreamrift.bed.entity.SitterEntity.Wear what;

        Garment(com.windykindy49.dreamrift.bed.entity.SitterEntity.Wear what, Settings settings) {
            super(settings);
            this.what = what;
        }

        @Override
        public ActionResult useOnBlock(ItemUsageContext ctx) {
            if (!ctx.getWorld().getBlockState(ctx.getBlockPos()).isOf(com.windykindy49.dreamrift.bed.block.BedBlocks.WICKER) || ctx.getPlayer() == null) {
                return Toys.lay(ctx, ctx.getStack());
            }
            if (ctx.getWorld() instanceof ServerWorld world && ctx.getPlayer() instanceof net.minecraft.server.network.ServerPlayerEntity player) {
                com.windykindy49.dreamrift.bed.night.NightRun run = com.windykindy49.dreamrift.bed.Rooms.run(player);
                if (run == null || !run.chair.put(this.what)) {
                    return ActionResult.FAIL;
                }
                ItemStack stack = ctx.getStack();
                Vec3d at = ctx.getHitPos();
                world.spawnParticles(new net.minecraft.particle.ItemStackParticleEffect(net.minecraft.particle.ParticleTypes.ITEM, stack.copy()), at.x, at.y + 0.4, at.z, 12, 0.3, 0.3, 0.3, 0.05);
                world.playSound(null, at.x, at.y, at.z, BedSounds.BUNDLE, SoundCategory.PLAYERS, 0.9F, 1.1F);
                stack.decrement(1);
                player.sendMessage(net.minecraft.text.Text.translatable("message.dreamrift.bed.wear_put", Integer.bitCount(run.chair.put()), com.windykindy49.dreamrift.bed.entity.SitterEntity.Wear.values().length), true);
                if (run.chair.put() == com.windykindy49.dreamrift.bed.entity.SitterEntity.ALL) {
                    com.windykindy49.dreamrift.bed.night.BedLearn.grant(player, "undressed");
                }
            }
            return ActionResult.success(ctx.getWorld().isClient());
        }
    }
}
