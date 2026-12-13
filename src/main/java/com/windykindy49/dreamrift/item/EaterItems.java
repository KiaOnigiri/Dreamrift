package com.windykindy49.dreamrift.item;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.plane.Nest;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.plane.PlaneField;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.List;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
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
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * The things of the Eater of Dreams. Each is as strong as the number of times its owner has beaten the Eater, up to three: every one
 * of them a player has grows with the next victory, and one that drops later comes already grown.
 */
public final class EaterItems {
    private EaterItems() {
    }

    /** How strong the Eater's things are in this player's hands: 1 to 3. */
    public static int level(PlayerEntity player) {
        if (player instanceof ServerPlayerEntity sp) {
            Dreamer d = DreamerState.peek(sp.getServer(), sp.getUuid());
            return d == null ? 1 : Math.max(1, Math.min(3, d.count(Nest.WINS)));
        }
        return 1;
    }

    private static int stamped(ItemStack stack) {
        return stack.hasNbt() ? Math.max(1, Math.min(3, stack.getNbt().getInt("Level"))) : 1;
    }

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
        tooltip.add(Text.translatable("item.dreamrift.eater.level", stamped(stack)).formatted(Formatting.DARK_RED));
    }

    private static final ArmorMaterial WEAVE = new ArmorMaterial() {
        @Override
        public int getDurability(ArmorItem.Type type) {
            return 0;
        }

        @Override
        public int getProtection(ArmorItem.Type type) {
            return type == ArmorItem.Type.CHESTPLATE ? 4 : 2;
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
            return "dreamrift_weave";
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

    /** The heart of the Eater. It is what the step of the Weaver is opened with. */
    public static class Heart extends SimpleItems.Described {
        public Heart(Settings settings) {
            super(settings);
        }

        @Override
        public boolean hasGlint(ItemStack stack) {
            return true;
        }
    }

    /** The mask of the sleepwalker. Whoever falls asleep in it, their body gets up and goes to where they stand on the plane. */
    public static class Mask extends ArmorItem {
        public Mask(Settings settings) {
            super(WEAVE, ArmorItem.Type.HELMET, settings);
        }

        @Override
        public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
            stamp(stack, entity);
        }

        @Override
        public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, TooltipContext context) {
            int level = stamped(stack);
            tip(stack, tooltip, this.getTranslationKey(), level >= 3 ? "×2" : level == 2 ? "×1.5" : "×1");
        }
    }

    /** The mantle of the weaver. Once in a sleep (more often as it grows) a fall into the void does not wake its wearer: it sets them back on the stream they left. */
    public static class Mantle extends ArmorItem {
        public Mantle(Settings settings) {
            super(WEAVE, ArmorItem.Type.CHESTPLATE, settings);
        }

        @Override
        public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
            stamp(stack, entity);
        }

        @Override
        public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, TooltipContext context) {
            tip(stack, tooltip, this.getTranslationKey(), stamped(stack));
        }
    }

    /** The fang of the Eater. What is killed with it in a dream gives up more dreams; it bites deeper into nightmares than into anything else. */
    public static class Fang extends SwordItem {
        public Fang(Settings settings) {
            super(ToolMaterials.IRON, 2, -2.0F, settings);
        }

        @Override
        public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
            stamp(stack, entity);
        }

        /** How many dreams each creature has had bitten out of it. A creature has only so many in it. */
        private static final java.util.Map<Entity, Integer> BITTEN = new java.util.WeakHashMap<>();

        /** How many dreams the fang can bite out of one creature: one more than it has levels. */
        public static int holds(int level) {
            return level + 1;
        }

        @Override
        public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
            if (attacker instanceof ServerPlayerEntity player && SleepManager.isDreaming(player)) {
                int level = level(player);
                // a nightmare, of whatever kind, it bites deeper
                if (nightmare(target)) {
                    target.damage(player.getDamageSources().magic(), 2.0F * level);
                }
                // every blow takes dreams from what it lands on: from another dreamer the dreams they carry, from a creature the few it is made of
                int got;
                if (target instanceof ServerPlayerEntity other) {
                    got = SleepManager.isDreaming(other) ? com.windykindy49.dreamrift.plane.NestRun.drain(other, level) : 0;
                } else {
                    int had = BITTEN.getOrDefault(target, 0);
                    got = had < holds(level) ? 1 : 0;
                    if (got > 0) {
                        BITTEN.put(target, had + 1);
                    }
                }
                if (got > 0) {
                    ItemStack more = new ItemStack(ModItems.DREAM, got);
                    if (!player.getInventory().insertStack(more)) {
                        player.dropItem(more, false);
                    }
                    ((ServerWorld)player.getWorld()).spawnParticles(ModParticles.DREAM_DUST, target.getX(), target.getBodyY(0.5), target.getZ(), 6, 0.3, 0.3, 0.3, 0.02);
                    player.getWorld().playSound(null, target.getBlockPos(), ModSounds.DREAM_COLLECT, net.minecraft.sound.SoundCategory.PLAYERS, 0.5F, 1.5F);
                }
            }
            return true;
        }

        public static boolean nightmare(LivingEntity e) {
            return e instanceof com.windykindy49.dreamrift.entity.WanderingNightmareEntity || e instanceof com.windykindy49.dreamrift.entity.NightmareEntity
                || e instanceof com.windykindy49.dreamrift.entity.ShadeEntity || e instanceof com.windykindy49.dreamrift.entity.TerrorShadowEntity
                || e instanceof com.windykindy49.dreamrift.entity.DreamEaterEntity;
        }

        @Override
        public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, TooltipContext context) {
            int level = stamped(stack);
            tip(stack, tooltip, this.getTranslationKey(), level, holds(level), 2 * level);
        }
    }

    // ------------------------------------------------------------------------------------------------ what they do

    public static void init() {
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 20 != 17) {
                return;
            }
            ServerWorld plane = Plane.world(server);
            if (plane == null) {
                return;
            }
            for (ServerPlayerEntity player : plane.getPlayers()) {
                if (!SleepManager.isAsleep(player)) {
                    continue;
                }
                Dreamer d = DreamerState.of(player);
                if (player.isOnGround() && PlaneField.stream(player.getBlockX(), player.getBlockZ()) && Math.abs(player.getY() - (PlaneField.level(player.getBlockX(), player.getBlockZ()) + 1.0)) < 1.5) {
                    d.lastStream = new BlockPos(player.getBlockX(), PlaneField.level(player.getBlockX(), player.getBlockZ()), player.getBlockZ());
                }
                if (d.masked) {
                    lead(player, d);
                }
            }
        });
    }

    /** The body of one who sleeps in the mask goes towards where they stand on the plane, which is the same spot of the waking world. */
    public static boolean lead(ServerPlayerEntity player, Dreamer d) {
        com.windykindy49.dreamrift.entity.SleepingBodyEntity body = SleepManager.body(player.getUuid());
        if (body == null || body.isRemoved() || com.windykindy49.dreamrift.plane.NestRun.inside(player)) {
            return false;
        }
        double dx = player.getX() - body.getX(), dz = player.getZ() - body.getZ();
        if (dx * dx + dz * dz < 2.5 * 2.5) {
            return false;
        }
        body.pace = 1 + level(player);
        return body.walk(40, new Vec3d(player.getX(), body.getY(), player.getZ()));
    }

    /** The dreamer lies down: what they have on is remembered for the sleep. */
    public static void onSleep(ServerPlayerEntity player, Dreamer d) {
        d.masked = player.getEquippedStack(EquipmentSlot.HEAD).isOf(ModItems.SLEEPWALKER_MASK) || com.windykindy49.dreamrift.core.Compat.wears(player, ModItems.SLEEPWALKER_MASK);
        d.mantled = player.getEquippedStack(EquipmentSlot.CHEST).isOf(ModItems.WEAVER_MANTLE) ? level(player) : 0;
        d.lastStream = null;
        if (d.masked || d.mantled > 0) {
            Sonnik.learn(player, "eater_things");
        }
    }

    /** How many times in a sleep the mantle catches its wearer: as many as its level. */
    public static int catches(int level) {
        return level;
    }

    /**
     * The wearer of the mantle has fallen. If it has a catch left in it this sleep, they are set down at {@code where} (or, with no
     * place named, on the stream they stood on last) and the fall is as if it had not been. Returns whether it caught them.
     */
    public static boolean caught(ServerPlayerEntity player, Vec3d where) {
        Dreamer d = DreamerState.of(player);
        if (d.mantled <= 0 || !Plane.is(player.getWorld())) {
            return false;
        }
        Vec3d to = where;
        if (to == null) {
            BlockPos last = d.lastStream;
            if (last == null) {
                last = PlaneField.nearestStream(player.getBlockX(), player.getBlockZ(), 96);
            }
            if (last == null) {
                return false;
            }
            to = new Vec3d(last.getX() + 0.5, last.getY() + 1.0, last.getZ() + 0.5);
        }
        d.mantled--;
        ServerWorld world = player.getServerWorld();
        player.teleport(world, to.x, to.y, to.z, player.getYaw(), 0.0F);
        player.fallDistance = 0.0F;
        player.setVelocity(Vec3d.ZERO);
        player.velocityModified = true;
        world.playSound(null, player.getBlockPos(), ModSounds.MANTLE_CATCHES, SoundCategory.PLAYERS, 1.0F, 1.0F);
        world.spawnParticles(ModParticles.DREAM_DUST, to.x, to.y + 1.0, to.z, 40, 0.5, 0.9, 0.5, 0.04);
        player.sendMessage(Text.translatable(d.mantled > 0 ? "message.dreamrift.mantle.caught_more" : "message.dreamrift.mantle.caught", d.mantled).formatted(Formatting.AQUA), true);
        return true;
    }
}
