package com.windykindy49.dreamrift.item;

import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Healing;
import com.windykindy49.dreamrift.core.Slumber;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.entity.SleepingBodyEntity;
import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import java.util.List;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterials;
import net.minecraft.recipe.Ingredient;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.LightType;
import net.minecraft.world.World;

/**
 * The things of midnight, taken from the Night Terror. Each is as strong as the number of times its owner has beaten the Terror, up to
 * three: every one of them a player has grows with the next victory, and one that drops later comes already grown.
 */
public final class MidnightItems {
    public static final String WINS = "wins.night_terror";

    private MidnightItems() {
    }

    /** How strong the things of midnight are in this player's hands: 1 to 3. */
    public static int level(PlayerEntity player) {
        if (player instanceof ServerPlayerEntity sp) {
            Dreamer d = DreamerState.peek(sp.getServer(), sp.getUuid());
            return d == null ? 1 : Math.max(1, Math.min(3, d.count(WINS)));
        }
        return 1;
    }

    private static int stamped(ItemStack stack) {
        return stack.hasNbt() ? Math.max(1, Math.min(3, stack.getNbt().getInt("Level"))) : 1;
    }

    /** Writes the owner's level on the thing, so that the one who looks at it sees what it is worth in these hands. */
    private static void stamp(ItemStack stack, Entity holder) {
        if (holder instanceof ServerPlayerEntity sp && holder.age % 40 == 0) {
            int level = level(sp);
            if (!stack.hasNbt() || stack.getNbt().getInt("Level") != level) {
                stack.getOrCreateNbt().putInt("Level", level);
            }
        }
    }

    private static void tip(ItemStack stack, List<Text> tooltip, String key, Object... args) {
        tooltip.add(Text.translatable(key + ".hint", args).formatted(Formatting.GRAY));
        tooltip.add(Text.translatable("item.dreamrift.midnight.level", stamped(stack)).formatted(Formatting.DARK_PURPLE));
    }

    private static boolean dark(LivingEntity e) {
        World w = e.getWorld();
        int sky = w.getLightLevel(LightType.SKY, e.getBlockPos()) - w.getAmbientDarkness();
        return Math.max(sky, w.getLightLevel(LightType.BLOCK, e.getBlockPos())) < 8;
    }

    public static boolean cloaked(LivingEntity e) {
        return e.getEquippedStack(EquipmentSlot.CHEST).isOf(ModItems.MIDNIGHT_CLOAK);
    }

    /** One who does not wake sleepers by walking past: under the potion of quiet step, or in the cloak of midnight. */
    public static boolean quiet(LivingEntity e) {
        return e.hasStatusEffect(ModEffects.QUIET_STEP) || cloaked(e) || com.windykindy49.dreamrift.forge.ForgeEffects.softStep(e);
    }

    /** By how much creatures see this one from less far: 1 for no change. The cloak works only in the dark. */
    public static double unseen(LivingEntity e) {
        if (!(e instanceof PlayerEntity p) || !cloaked(e) || !dark(e)) {
            return 1.0;
        }
        int level = level(p);
        return level >= 3 ? 0.34 : level == 2 ? 0.42 : 0.5;
    }

    /** Whether a lit lantern of vigil is held near enough that no one here can be put to sleep. */
    public static boolean vigil(LivingEntity e) {
        if (e.getWorld().isClient()) {
            return false;
        }
        for (PlayerEntity p : e.getWorld().getPlayers()) {
            if (!p.isSpectator() && (lit(p.getMainHandStack()) || lit(p.getOffHandStack()))) {
                double reach = 8.0 + 4.0 * (level(p) - 1);
                if (p.squaredDistanceTo(e) <= reach * reach) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean lit(ItemStack stack) {
        return stack.isOf(ModItems.VIGIL_LANTERN) && stack.hasNbt() && stack.getNbt().getBoolean("Lit");
    }

    private static final ArmorMaterial MIDNIGHT = new ArmorMaterial() {
        @Override
        public int getDurability(ArmorItem.Type type) {
            return 0;
        }

        @Override
        public int getProtection(ArmorItem.Type type) {
            return 4;
        }

        @Override
        public int getEnchantability() {
            return 18;
        }

        @Override
        public SoundEvent getEquipSound() {
            return SoundEvents.ITEM_ARMOR_EQUIP_LEATHER;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.EMPTY;
        }

        @Override
        public String getName() {
            return "dreamrift_midnight";
        }

        @Override
        public float getToughness() {
            return 0.0F;
        }

        @Override
        public float getKnockbackResistance() {
            return 0.0F;
        }
    };

    /** The cloak of midnight. In the dark, creatures notice its wearer from half as far, and sleepers are not woken by them. */
    public static class Cloak extends ArmorItem {
        public Cloak(Settings settings) {
            super(MIDNIGHT, ArmorItem.Type.CHESTPLATE, settings);
        }

        @Override
        public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
            stamp(stack, entity);
        }

        @Override
        public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, TooltipContext context) {
            int level = stamped(stack);
            tip(stack, tooltip, this.getTranslationKey(), level >= 3 ? 3 : level == 2 ? "2.4" : "2");
        }
    }

    /** The lantern of vigil. While it burns in a hand, no one within eight blocks can be put to sleep. */
    public static class Lantern extends Item {
        public Lantern(Settings settings) {
            super(settings);
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            boolean now = !lit(stack);
            stack.getOrCreateNbt().putBoolean("Lit", now);
            world.playSound(null, user.getBlockPos(), now ? SoundEvents.ITEM_FLINTANDSTEEL_USE : SoundEvents.BLOCK_CANDLE_EXTINGUISH, SoundCategory.PLAYERS, 0.8F, now ? 1.3F : 1.0F);
            if (!world.isClient() && now) {
                Sonnik.learn((ServerPlayerEntity)user, "midnight");
            }
            return TypedActionResult.success(stack, world.isClient());
        }

        @Override
        public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
            stamp(stack, entity);
            if (world instanceof ServerWorld sw && lit(stack) && entity instanceof LivingEntity holder && (holder.getMainHandStack() == stack || holder.getOffHandStack() == stack)
                && entity.age % 12 == 0) {
                sw.spawnParticles(ModParticles.DREAM_DUST, entity.getX(), entity.getY() + 1.0, entity.getZ(), 1, 0.3, 0.3, 0.3, 0.0);
            }
        }

        @Override
        public boolean hasGlint(ItemStack stack) {
            return lit(stack);
        }

        @Override
        public boolean allowNbtUpdateAnimation(PlayerEntity player, Hand hand, ItemStack oldStack, ItemStack newStack) {
            return false;
        }

        @Override
        public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, TooltipContext context) {
            tip(stack, tooltip, this.getTranslationKey(), 8 + 4 * (stamped(stack) - 1));
            tooltip.add(Text.translatable(lit(stack) ? "item.dreamrift.vigil_lantern.lit" : "item.dreamrift.vigil_lantern.out").formatted(lit(stack) ? Formatting.GOLD : Formatting.DARK_GRAY));
        }
    }

    /** The dagger of the nightmare. A blow on a sleeper gives it a bad dream; in the dream of another it strikes harder. */
    public static class Dagger extends SwordItem {
        public Dagger(Settings settings) {
            super(ToolMaterials.IRON, 1, -1.6F, settings);
        }

        @Override
        public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
            if (attacker instanceof ServerPlayerEntity player) {
                int level = level(player);
                if (target instanceof MobEntity mob && Slumber.sleeps(mob) && Healing.canBeTroubled(mob) && !Healing.troubled(mob)) {
                    Healing.trouble(mob, Healing.fitting(mob));
                    ((ServerWorld)mob.getWorld()).spawnParticles(ModParticles.NIGHTMARE_DUST, mob.getX(), mob.getBodyY(0.7), mob.getZ(), 14, 0.3, 0.3, 0.3, 0.02);
                } else if (target instanceof ServerPlayerEntity other && other.hasStatusEffect(ModEffects.SLEEP)) {
                    other.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(ModEffects.BAD_DREAM, 24000, 0, false, false, true));
                }
                Dreamer d = DreamerState.of(player);
                if (DreamWorld.isDreamWorld(player.getWorld()) && (!d.hostType.isEmpty() || d.guestOf != null) && target.isAlive()) {
                    // in a dream that is not one's own the blade is at home
                    target.timeUntilRegen = 0;
                    target.damage(player.getDamageSources().magic(), 2.0F + 2.0F * level);
                }
            }
            return true;
        }

        @Override
        public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
            stamp(stack, entity);
        }

        @Override
        public boolean isDamageable() {
            return false;
        }

        @Override
        public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, TooltipContext context) {
            tip(stack, tooltip, this.getTranslationKey(), 2 + 2 * stamped(stack));
        }
    }

    /** A blow of the dagger on a sleeping body: its dreamer will have a bad dream. */
    public static void onBodyStruck(SleepingBodyEntity body, Entity by) {
        if (by instanceof ServerPlayerEntity attacker && attacker.getMainHandStack().isOf(ModItems.NIGHTMARE_DAGGER) && body.getOwner() != null) {
            ServerPlayerEntity owner = attacker.getServer().getPlayerManager().getPlayer(body.getOwner());
            if (owner != null) {
                owner.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(ModEffects.BAD_DREAM, 24000, 0, false, false, true));
                DreamerState.of(owner).badDream = true;
            }
        }
    }

    /**
     * A trophy of the Night Terror for one's own dream. Set down in the waking world it is a statue; held up and used in the air it goes
     * into the holder's dream and stands there for good.
     */
    public static class Trophy extends BlockItem {
        private final String of;

        public Trophy(net.minecraft.block.Block block, Settings settings) {
            this(block, settings, "dreamrift:night_terror");
        }

        /** The trophy of some other boss: {@code of} is what it is kept in the dream as. */
        public Trophy(net.minecraft.block.Block block, Settings settings, String of) {
            super(block, settings);
            this.of = of;
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (world.isClient()) {
                return TypedActionResult.success(stack);
            }
            Dreamer d = DreamerState.of((ServerPlayerEntity)user);
            if (!d.known.add("trophy." + this.of)) {
                user.sendMessage(Text.translatable("message.dreamrift.trophy.already").formatted(Formatting.GRAY), true);
                return TypedActionResult.fail(stack);
            }
            stack.decrement(1);
            user.sendMessage(Text.translatable("message.dreamrift.trophy.kept").formatted(Formatting.LIGHT_PURPLE), true);
            world.playSound(null, user.getBlockPos(), SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 1.0F, 0.6F);
            return TypedActionResult.success(stack);
        }

        @Override
        public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, TooltipContext context) {
            // the words about it are kept under the thing's own name, not under the block it stands as
            tooltip.add(Text.translatable("item.dreamrift." + net.minecraft.registry.Registries.ITEM.getId(this).getPath() + ".hint").formatted(Formatting.GRAY));
        }
    }
}
