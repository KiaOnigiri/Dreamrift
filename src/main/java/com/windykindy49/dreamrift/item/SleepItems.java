package com.windykindy49.dreamrift.item;

import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Interpreter;
import com.windykindy49.dreamrift.core.Nightmares;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Slumber;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.entity.SleepyDartEntity;
import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.List;
import net.minecraft.advancement.criterion.Criteria;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.ArrowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsage;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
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
import net.minecraft.world.World;

/** The things of the third stage that are held in the hand: what is drunk, played, thrown or read. */
public final class SleepItems {
    private SleepItems() {
    }

    private static ItemStack emptied(ItemStack stack, PlayerEntity player) {
        if (player.getAbilities().creativeMode) {
            return stack;
        }
        stack.decrement(1);
        ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);
        if (stack.isEmpty()) {
            return bottle;
        }
        if (!player.getInventory().insertStack(bottle)) {
            player.dropItem(bottle, false);
        }
        return stack;
    }

    /** Moon water. Drunk, it takes a bad dream away. Poured on a headboard, it washes the dark stains off it. */
    public static class MoonWater extends SimpleItems.Described {
        public MoonWater(Settings settings) {
            super(settings);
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
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            return ItemUsage.consumeHeldItem(world, user, hand);
        }

        @Override
        public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
            if (user instanceof ServerPlayerEntity player) {
                Criteria.CONSUME_ITEM.trigger(player, stack);
                player.incrementStat(Stats.USED.getOrCreateStat(this));
                Dreamer d = DreamerState.of(player);
                if (d.badDream) {
                    d.badDream = false;
                    d.badRule = "";
                    player.sendMessage(Text.translatable("message.dreamrift.moon_water.cured").formatted(Formatting.AQUA), true);
                }
                player.removeStatusEffect(ModEffects.BAD_DREAM);
                ((ServerWorld)world).spawnParticles(ModParticles.DREAM_DUST, player.getX(), player.getBodyY(0.7), player.getZ(), 14, 0.3, 0.4, 0.3, 0.01);
                Sonnik.learn(player, "moon_water");
                return emptied(stack, player);
            }
            return stack;
        }
    }

    /** Sleepy tea. It makes the one who drinks it drowsy; a cup can be offered to someone else. */
    public static class SleepyTea extends SimpleItems.Described {
        public SleepyTea(Settings settings) {
            super(settings);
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
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            return ItemUsage.consumeHeldItem(world, user, hand);
        }

        @Override
        public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
            if (user instanceof ServerPlayerEntity player) {
                Criteria.CONSUME_ITEM.trigger(player, stack);
                Slumber.drowse(player);
                return emptied(stack, player);
            }
            return stack;
        }

        @Override
        public ActionResult useOnEntity(ItemStack stack, PlayerEntity user, LivingEntity entity, Hand hand) {
            if (Slumber.immune(entity) || Slumber.sleeps(entity)) {
                return ActionResult.PASS;
            }
            if (!user.getWorld().isClient()) {
                Slumber.drowse(entity);
                user.getWorld().playSound(null, entity.getBlockPos(), SoundEvents.ENTITY_GENERIC_DRINK, SoundCategory.NEUTRAL, 0.8F, 1.0F);
                user.setStackInHand(hand, emptied(stack, user));
            }
            return ActionResult.success(user.getWorld().isClient());
        }
    }

    /** A lullaby flute. Played for three seconds standing still, it makes every creature within eight blocks drowsy; played again to the drowsy, it lays them down. */
    public static class LullabyFlute extends SimpleItems.Described {
        public static int PLAY = 60;
        public static double RANGE = 8.0;

        public LullabyFlute(Settings settings) {
            super(settings);
        }

        @Override
        public int getMaxUseTime(ItemStack stack) {
            return PLAY;
        }

        @Override
        public UseAction getUseAction(ItemStack stack) {
            return UseAction.TOOT_HORN;
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            user.setCurrentHand(hand);
            world.playSound(null, user.getX(), user.getY(), user.getZ(), ModSounds.FLUTE, SoundCategory.PLAYERS, 1.0F, 1.0F);
            return TypedActionResult.consume(user.getStackInHand(hand));
        }

        @Override
        public void usageTick(World world, LivingEntity user, ItemStack stack, int remainingUseTicks) {
            if (!world.isClient()) {
                // one cannot walk and play: the tune holds the player where they stand
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 5, 6, false, false, false));
                if (remainingUseTicks % 8 == 0) {
                    ((ServerWorld)world).spawnParticles(ParticleTypes.NOTE, user.getX(), user.getEyeY() + 0.3, user.getZ(), 0, world.random.nextInt(24) / 24.0, 0.0, 0.0, 1.0);
                }
            }
        }

        @Override
        public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
            if (!world.isClient()) {
                int n = 0;
                for (MobEntity mob : world.getEntitiesByClass(MobEntity.class, user.getBoundingBox().expand(RANGE), m -> m.isAlive() && !Slumber.immune(m) && !Slumber.sleeps(m))) {
                    Slumber.drowse(mob);
                    n++;
                }
                if (user instanceof ServerPlayerEntity player) {
                    player.getItemCooldownManager().set(this, 100);
                    stack.damage(1, player, p -> p.sendToolBreakStatus(player.getActiveHand()));
                    if (n > 0) {
                        Sonnik.learn(player, "lulling");
                    }
                }
            }
            return stack;
        }
    }

    /** A sleepy dart: an arrow that brings sleep and hardly a scratch. */
    public static class SleepyDart extends ArrowItem {
        public SleepyDart(Settings settings) {
            super(settings);
        }

        @Override
        public PersistentProjectileEntity createArrow(World world, ItemStack stack, LivingEntity shooter) {
            return new SleepyDartEntity(world, shooter);
        }

        @Override
        public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, net.minecraft.client.item.TooltipContext context) {
            tooltip.add(Text.translatable(this.getTranslationKey() + ".hint").formatted(Formatting.GRAY));
        }
    }

    /** A seed of nightmare. Left in a dream, it makes the next dream of the one who dreams it a nightmare. */
    public static class NightmareSeed extends SimpleItems.Described {
        public NightmareSeed(Settings settings) {
            super(settings);
        }

        @Override
        public void appendTooltip(ItemStack stack, World world, java.util.List<Text> tooltip, net.minecraft.client.item.TooltipContext context) {
            super.appendTooltip(stack, world, tooltip, context);
            com.windykindy49.dreamrift.core.Fear rule = com.windykindy49.dreamrift.core.Weaver.ruleOf(stack);
            if (rule != null) {
                tooltip.add(Text.translatable("item.dreamrift.nightmare_seed.rule", Text.translatable("fear.dreamrift." + rule.id)).formatted(Formatting.DARK_RED));
            }
        }

        @Override
        public boolean hasGlint(ItemStack stack) {
            return com.windykindy49.dreamrift.core.Weaver.ruleOf(stack) != null;
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (!(user instanceof ServerPlayerEntity player)) {
                return TypedActionResult.success(stack);
            }
            if (player.isSneaking() && com.windykindy49.dreamrift.core.Weaver.turn(player, stack)) {
                // a Weaver, crouching, tells the seed which rule to carry
                return TypedActionResult.success(player.getStackInHand(hand), false);
            }
            if (!DreamWorld.isDreamWorld(world) || !SleepManager.isDreaming(player)) {
                player.sendMessage(Text.translatable("message.dreamrift.seed.awake").formatted(Formatting.GRAY), true);
                return TypedActionResult.fail(stack);
            }
            Dreamer d = DreamerState.of(player);
            String rule = com.windykindy49.dreamrift.core.Weaver.sown(player, stack);
            if (d.guestOf != null) {
                // in the dream of another player: it is their next dream that goes bad
                if (!com.windykindy49.dreamrift.core.PlayerDreams.plant(player, d, rule)) {
                    return TypedActionResult.fail(stack);
                }
            } else if (com.windykindy49.dreamrift.core.Uninvited.inHis(d)) {
                // in the dream of the Uninvited: he is answered in kind
                if (!com.windykindy49.dreamrift.core.Uninvited.seed(player, d)) {
                    return TypedActionResult.fail(stack);
                }
            } else if (!d.hostType.isEmpty()) {
                // in the dream of a creature a seed does nothing, but for one: the captain of a patrol, whose raid then comes weakened
                if (!com.windykindy49.dreamrift.core.WeakRaid.seed(player, d)) {
                    return TypedActionResult.fail(stack);
                }
            } else if (!Nightmares.plant(player, d, rule)) {
                return TypedActionResult.fail(stack);
            }
            if (!player.getAbilities().creativeMode) {
                stack.decrement(1);
            }
            ((ServerWorld)world).spawnParticles(ModParticles.NIGHTMARE_DUST, player.getX(), player.getY() + 0.2, player.getZ(), 30, 0.6, 0.2, 0.6, 0.02);
            world.playSound(null, player.getBlockPos(), ModSounds.SEED_PLANT, SoundCategory.PLAYERS, 1.0F, 1.0F);
            return TypedActionResult.success(stack, false);
        }
    }

    /** A page with the recipe of a potion: read, it teaches one potion the reader could not brew before. */
    public static class PotionPage extends SimpleItems.Described {
        public PotionPage(Settings settings) {
            super(settings);
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (user instanceof ServerPlayerEntity player) {
                Dreamer d = DreamerState.of(player);
                List<String> unknown = Interpreter.unknownPotions(d);
                if (unknown.isEmpty()) {
                    player.sendMessage(Text.translatable("message.dreamrift.page_nothing").formatted(Formatting.GRAY), true);
                    return TypedActionResult.fail(stack);
                }
                String potion = unknown.get(0);
                d.known.add("potion." + potion);
                Sonnik.learn(player, "potions");
                player.sendMessage(Text.translatable("message.dreamrift.potion_learnt", Text.translatable("item.minecraft.potion.effect." + potion),
                    Text.translatable("potion.dreamrift." + potion + ".recipe")).formatted(Formatting.GOLD), false);
                world.playSound(null, user.getX(), user.getY(), user.getZ(), ModSounds.PAGE_TURN, SoundCategory.PLAYERS, 0.8F, 1.1F);
                if (!user.getAbilities().creativeMode) {
                    stack.decrement(1);
                }
            }
            return TypedActionResult.success(stack, world.isClient());
        }
    }
}
