package com.windykindy49.dreamrift.item;

import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Slumber;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.entity.DreamMothEntity;
import com.windykindy49.dreamrift.entity.SleepySandEntity;
import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.List;
import net.minecraft.advancement.criterion.Criteria;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

/** The small items of the mod, each a few lines long. */
public final class SimpleItems {
    private SimpleItems() {
    }

    /** An item whose only extra is a line or two of explanation under its name. */
    public static class Described extends Item {
        public Described(Settings settings) {
            super(settings);
        }

        @Override
        public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, TooltipContext context) {
            tooltip.add(Text.translatable(this.getTranslationKey() + ".hint").formatted(Formatting.GRAY));
        }
    }

    /** A thing one puts down, that says what it is for. */
    public static class DescribedBlock extends net.minecraft.item.BlockItem {
        public DescribedBlock(net.minecraft.block.Block block, Settings settings) {
            super(block, settings);
        }

        @Override
        public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, TooltipContext context) {
            tooltip.add(Text.translatable(this.getTranslationKey() + ".hint").formatted(Formatting.GRAY));
        }
    }

    /** A bed that says what it is for. */
    public static class DescribedBed extends net.minecraft.item.BedItem {
        public DescribedBed(net.minecraft.block.Block block, Settings settings) {
            super(block, settings);
        }

        @Override
        public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, TooltipContext context) {
            tooltip.add(Text.translatable(this.getTranslationKey() + ".hint").formatted(Formatting.GRAY));
        }
    }

    /** Sleepy sand: thrown like a snowball. */
    public static class SleepySand extends Described {
        public SleepySand(Settings settings) {
            super(settings);
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            world.playSound(null, user.getX(), user.getY(), user.getZ(), ModSounds.SAND_THROW, SoundCategory.PLAYERS, 0.6F, 0.9F + world.getRandom().nextFloat() * 0.2F);
            if (!world.isClient()) {
                SleepySandEntity sand = new SleepySandEntity(world, user);
                sand.setItem(stack);
                sand.setVelocity(user, user.getPitch(), user.getYaw(), 0.0F, 1.1F, 1.0F);
                world.spawnEntity(sand);
            }
            user.getItemCooldownManager().set(this, 10);
            user.incrementStat(Stats.USED.getOrCreateStat(this));
            if (!user.getAbilities().creativeMode) {
                stack.decrement(1);
            }
            return TypedActionResult.success(stack, world.isClient());
        }
    }

    /** The travel pillow: sleep anywhere, at any hour. It sets no place to come back to after death. */
    public static class TravelPillow extends Described {
        public static final int LIE_DOWN = 60;

        public TravelPillow(Settings settings) {
            super(settings);
        }

        @Override
        public UseAction getUseAction(ItemStack stack) {
            return UseAction.BOW;
        }

        @Override
        public int getMaxUseTime(ItemStack stack) {
            return LIE_DOWN;
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (world.isClient()) {
                return TypedActionResult.consume(stack);
            }
            ServerPlayerEntity player = (ServerPlayerEntity)user;
            String refuse = DreamWorld.isDreamWorld(world) ? "already" : !SleepManager.isAwakened(player) ? "no_headboard"
                : player.hasStatusEffect(ModEffects.WEARINESS) ? "weary" : !user.isOnGround() ? "not_standing" : null;
            if (refuse != null) {
                user.sendMessage(Text.translatable("message.dreamrift.pillow." + refuse).formatted(Formatting.GRAY), true);
                return TypedActionResult.fail(stack);
            }
            user.setCurrentHand(hand);
            return TypedActionResult.consume(stack);
        }

        @Override
        public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
            if (user instanceof ServerPlayerEntity player) {
                player.getItemCooldownManager().set(this, 200);
                // the pillow stays on the body with everything else, so it wears before the sleeper is gone
                stack.damage(1, player, p -> { });
                SleepManager.fallAsleepWithPillow(player);
            }
            return stack;
        }
    }

    /** A net for moths. */
    public static class MothNet extends Described {
        public MothNet(Settings settings) {
            super(settings);
        }

        @Override
        public ActionResult useOnEntity(ItemStack stack, PlayerEntity user, LivingEntity entity, Hand hand) {
            if (!(entity instanceof DreamMothEntity moth) || !moth.isAlive()) {
                return ActionResult.PASS;
            }
            World world = user.getWorld();
            if (!world.isClient()) {
                moth.discard();
                ItemStack caught = new ItemStack(ModItems.CAUGHT_MOTH);
                if (!user.getInventory().insertStack(caught)) {
                    user.dropItem(caught, false);
                }
                stack.damage(1, user, p -> p.sendToolBreakStatus(hand));
                world.playSound(null, user.getBlockPos(), ModSounds.NET_CATCH, SoundCategory.PLAYERS, 0.8F, 1.0F);
                if (user instanceof ServerPlayerEntity sp) {
                    Sonnik.learn(sp, "moth");
                }
            }
            return ActionResult.success(world.isClient());
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            world.playSound(null, user.getX(), user.getY(), user.getZ(), ModSounds.NET_SWING, SoundCategory.PLAYERS, 0.5F, 1.0F);
            user.swingHand(hand);
            return TypedActionResult.pass(user.getStackInHand(hand));
        }
    }

    /** A moth in the hand. Used on a block it is let go. */
    public static class CaughtMoth extends Described {
        public CaughtMoth(Settings settings) {
            super(settings);
        }

        @Override
        public ActionResult useOnBlock(ItemUsageContext context) {
            World world = context.getWorld();
            if (world instanceof ServerWorld server) {
                BlockPos at = context.getBlockPos().offset(context.getSide());
                DreamMothEntity moth = ModEntities.DREAM_MOTH.create(server);
                if (moth != null) {
                    moth.refreshPositionAndAngles(at.getX() + 0.5, at.getY() + 0.4, at.getZ() + 0.5, 0.0F, 0.0F);
                    moth.setPersistent();
                    server.spawnEntity(moth);
                    context.getStack().decrement(1);
                    world.playSound(null, at, ModSounds.MOTH_FLUTTER, SoundCategory.NEUTRAL, 0.6F, 1.0F);
                }
            }
            return ActionResult.success(world.isClient());
        }
    }

    /** A little bell: its ring wakes one sleeper within four blocks and troubles nobody else. */
    public static class HandBell extends Described {
        public static final double REACH = 4.0;

        public HandBell(Settings settings) {
            super(settings);
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            world.playSound(null, user.getX(), user.getY(), user.getZ(), ModSounds.BELL_RING, SoundCategory.PLAYERS, 0.9F, 1.0F);
            if (!world.isClient()) {
                Entity nearest = null;
                for (Entity e : world.getOtherEntities(user, new Box(user.getBlockPos()).expand(REACH), Slumber::sleeps)) {
                    if (nearest == null || e.squaredDistanceTo(user) < nearest.squaredDistanceTo(user)) {
                        nearest = e;
                    }
                }
                if (nearest != null) {
                    Slumber.rouse(nearest);
                }
            }
            user.getItemCooldownManager().set(this, 40);
            return TypedActionResult.success(stack, world.isClient());
        }
    }

    /** The invigorating brew: three minutes during which nothing can put the drinker to sleep. */
    public static class Brew extends Described {
        public static final int LASTS = 3600;

        public Brew(Settings settings) {
            super(settings);
        }

        @Override
        public UseAction getUseAction(ItemStack stack) {
            return UseAction.DRINK;
        }

        @Override
        public int getMaxUseTime(ItemStack stack) {
            return 32;
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            user.setCurrentHand(hand);
            return TypedActionResult.consume(user.getStackInHand(hand));
        }

        @Override
        public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
            if (user instanceof ServerPlayerEntity player) {
                Criteria.CONSUME_ITEM.trigger(player, stack);
                player.incrementStat(Stats.USED.getOrCreateStat(this));
            }
            if (!world.isClient()) {
                user.removeStatusEffect(ModEffects.DROWSINESS);
                user.addStatusEffect(new StatusEffectInstance(ModEffects.VIGOR, LASTS, 0));
            }
            boolean keep = user instanceof PlayerEntity p && p.getAbilities().creativeMode;
            if (!keep) {
                stack.decrement(1);
                if (stack.isEmpty()) {
                    return new ItemStack(Items.GLASS_BOTTLE);
                }
                if (user instanceof PlayerEntity p && !p.getInventory().insertStack(new ItemStack(Items.GLASS_BOTTLE))) {
                    p.dropItem(new ItemStack(Items.GLASS_BOTTLE), false);
                }
            }
            return stack;
        }
    }

    /** The dream book. Opening it shows what its owner has learnt about dreams so far. */
    public static class SonnikBook extends Described {
        public SonnikBook(Settings settings) {
            super(settings);
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            if (user instanceof ServerPlayerEntity player) {
                Sonnik.learn(player, "sonnik");
                Sonnik.open(player);
            }
            world.playSound(null, user.getX(), user.getY(), user.getZ(), ModSounds.PAGE_TURN, SoundCategory.PLAYERS, 0.7F, 1.0F);
            return TypedActionResult.success(user.getStackInHand(hand), world.isClient());
        }
    }

    /** A loose page of the dream book. Read, it adds one thing its reader did not know. */
    public static class SonnikPage extends Described {
        public SonnikPage(Settings settings) {
            super(settings);
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (user instanceof ServerPlayerEntity player) {
                String learnt = Sonnik.learnRandom(player);
                if (learnt == null) {
                    player.sendMessage(Text.translatable("message.dreamrift.page_nothing").formatted(Formatting.GRAY), true);
                    return TypedActionResult.fail(stack);
                }
                world.playSound(null, user.getX(), user.getY(), user.getZ(), ModSounds.PAGE_TURN, SoundCategory.PLAYERS, 0.8F, 1.1F);
                if (!user.getAbilities().creativeMode) {
                    stack.decrement(1);
                }
            }
            return TypedActionResult.success(stack, world.isClient());
        }
    }

    /**
     * The spindle of dreams. Touch a sleeper with it and lie down beside them, and you are in their dream. A Sleeper can only enter the
     * dreams of creatures; the dream of another player opens to one who has become Lucid.
     */
    public static class Spindle extends Described {
        public Spindle(Settings settings) {
            super(settings);
        }

        @Override
        public ActionResult useOnEntity(ItemStack stack, PlayerEntity user, LivingEntity entity, Hand hand) {
            if (user.getWorld().isClient()) {
                return ActionResult.SUCCESS;
            }
            ServerPlayerEntity player = (ServerPlayerEntity)user;
            // the Warden does not sleep, it dreams where it stands: one comes to its dream on a quiet step
            boolean warden = entity instanceof net.minecraft.entity.mob.WardenEntity;
            String refuse = DreamWorld.isDreamWorld(user.getWorld()) ? "already" : !SleepManager.isAwakened(player) ? "no_headboard"
                : player.hasStatusEffect(ModEffects.WEARINESS) ? "weary" : entity instanceof PlayerEntity ? "player"
                : warden ? (player.hasStatusEffect(ModEffects.QUIET_STEP) ? null : "loud") : !Slumber.sleeps(entity) ? "awake" : null;
            if (refuse != null) {
                user.sendMessage(Text.translatable("message.dreamrift.spindle." + refuse).formatted(Formatting.GRAY), true);
                return ActionResult.FAIL;
            }
            stack.damage(1, user, p -> p.sendToolBreakStatus(hand));
            SleepManager.fallAsleep(player, false, entity);
            return ActionResult.SUCCESS;
        }

        /** The dragon's egg dreams too. */
        @Override
        public ActionResult useOnBlock(net.minecraft.item.ItemUsageContext context) {
            if (!context.getWorld().getBlockState(context.getBlockPos()).isOf(net.minecraft.block.Blocks.DRAGON_EGG) || !(context.getPlayer() instanceof ServerPlayerEntity player)) {
                return context.getWorld().getBlockState(context.getBlockPos()).isOf(net.minecraft.block.Blocks.DRAGON_EGG) ? ActionResult.SUCCESS : ActionResult.PASS;
            }
            if (!SleepManager.isAwakened(player) || player.hasStatusEffect(ModEffects.WEARINESS) || DreamWorld.isDreamWorld(player.getWorld())) {
                player.sendMessage(Text.translatable("message.dreamrift.spindle." + (player.hasStatusEffect(ModEffects.WEARINESS) ? "weary" : "no_headboard")).formatted(Formatting.GRAY), true);
                return ActionResult.FAIL;
            }
            context.getStack().damage(1, player, p -> p.sendToolBreakStatus(context.getHand()));
            SleepManager.fallAsleepByEgg(player);
            return ActionResult.SUCCESS;
        }
    }

    /** A villager's token, taken out of that villager's dream. Shown to them awake, it is remembered kindly: their prices come down. */
    public static class VillagerToken extends Described {
        public VillagerToken(Settings settings) {
            super(settings);
        }

        public static ItemStack of(Entity villager) {
            ItemStack stack = new ItemStack(ModItems.VILLAGER_TOKEN);
            stack.getOrCreateNbt().putString("Kind", net.minecraft.registry.Registries.ENTITY_TYPE.getId(villager.getType()).toString());
            return stack;
        }

        @Override
        public ActionResult useOnEntity(ItemStack stack, PlayerEntity user, LivingEntity entity, Hand hand) {
            if (!(entity instanceof net.minecraft.entity.passive.VillagerEntity villager)) {
                return ActionResult.PASS;
            }
            if (!user.getWorld().isClient()) {
                villager.getGossip().startGossip(user.getUuid(), net.minecraft.village.VillageGossipType.MINOR_POSITIVE, 25);
                ((ServerWorld)user.getWorld()).spawnParticles(net.minecraft.particle.ParticleTypes.HAPPY_VILLAGER, villager.getX(), villager.getBodyY(0.8), villager.getZ(), 8, 0.3, 0.3, 0.3, 0.0);
                user.getWorld().playSound(null, villager.getBlockPos(), SoundEvents.ENTITY_VILLAGER_YES, SoundCategory.NEUTRAL, 1.0F, 1.0F);
                if (!user.getAbilities().creativeMode) {
                    stack.decrement(1);
                }
            }
            return ActionResult.success(user.getWorld().isClient());
        }
    }
}
