package com.windykindy49.dreamrift.item;

import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.RecipeInputInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.SpecialCraftingRecipe;
import net.minecraft.recipe.SpecialRecipeSerializer;
import net.minecraft.recipe.book.CraftingRecipeCategory;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.world.World;

/** The dreamer's needle, with which the edge of one's own dream is torn open onto the common plane, and the needle before it is threaded. */
public final class NeedleItems {
    /** How many kinds of creature a needle has to be threaded with the dreams of. */
    public static final int KINDS = 10;

    private NeedleItems() {
    }

    public static List<String> kinds(ItemStack stack) {
        List<String> out = new ArrayList<>();
        if (stack.hasNbt()) {
            for (NbtElement e : stack.getNbt().getList("Kinds", NbtElement.STRING_TYPE)) {
                out.add(e.asString());
            }
        }
        return out;
    }

    /** A needle made, but not threaded: scraps of the dreams of ten kinds of creature are drawn through its eye one by one, at any workbench. */
    public static class Unfinished extends Item {
        public Unfinished(Settings settings) {
            super(settings);
        }

        @Override
        public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, TooltipContext context) {
            List<String> kinds = kinds(stack);
            tooltip.add(Text.translatable(this.getTranslationKey() + ".hint").formatted(Formatting.GRAY));
            tooltip.add(Text.translatable("item.dreamrift.unfinished_needle.count", kinds.size(), KINDS).formatted(Formatting.LIGHT_PURPLE));
            for (String k : kinds) {
                tooltip.add(Text.literal(" ").append(EntityType.get(k).map(EntityType::getName).orElse(Text.literal(k))).formatted(Formatting.DARK_GRAY));
            }
        }
    }

    /** The needle. It is not used up; every breach costs time and dreams. */
    public static class Needle extends Item {
        public Needle(Settings settings) {
            super(settings);
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (world.isClient()) {
                return TypedActionResult.consume(stack);
            }
            String why = Plane.cannotBreach((ServerPlayerEntity)user);
            if (why != null) {
                user.sendMessage(Text.translatable("message.dreamrift.needle." + why, Plane.BREACH_DREAMS).formatted(Formatting.GRAY), true);
                return TypedActionResult.fail(stack);
            }
            user.setCurrentHand(hand);
            return TypedActionResult.consume(stack);
        }

        @Override
        public int getMaxUseTime(ItemStack stack) {
            return Plane.BREACH_TICKS;
        }

        @Override
        public UseAction getUseAction(ItemStack stack) {
            return UseAction.BOW;
        }

        @Override
        public void usageTick(World world, LivingEntity user, ItemStack stack, int remainingUseTicks) {
            if (world.isClient() || !(user instanceof ServerPlayerEntity player)) {
                return;
            }
            int done = Plane.BREACH_TICKS - remainingUseTicks;
            if (done % 40 == 5) {
                if (Plane.cannotBreach(player) != null) {
                    player.stopUsingItem();
                    return;
                }
                Plane.noise(player);
                player.sendMessage(Text.translatable("message.dreamrift.needle.working", done * 100 / Plane.BREACH_TICKS).formatted(Formatting.LIGHT_PURPLE), true);
            }
        }

        @Override
        public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
            if (!world.isClient() && user instanceof ServerPlayerEntity player && !Plane.breach(player)) {
                player.sendMessage(Text.translatable("message.dreamrift.needle.failed").formatted(Formatting.GRAY), true);
            }
            return stack;
        }

        @Override
        public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, TooltipContext context) {
            tooltip.add(Text.translatable(this.getTranslationKey() + ".hint", Plane.BREACH_TICKS / 20, Plane.BREACH_DREAMS).formatted(Formatting.GRAY));
        }
    }

    /**
     * Threading the needle: an unfinished needle and any number of scraps of dreams, each of a kind of creature the needle does not hold
     * yet and no two alike. With the tenth kind it is the dreamer's needle.
     */
    public static class Threading extends SpecialCraftingRecipe {
        public static final RecipeSerializer<Threading> SERIALIZER = new SpecialRecipeSerializer<>(Threading::new);

        public Threading(Identifier id, CraftingRecipeCategory category) {
            super(id, category);
        }

        private static ItemStack result(RecipeInputInventory inventory) {
            ItemStack needle = ItemStack.EMPTY;
            List<String> added = new ArrayList<>();
            for (int i = 0; i < inventory.size(); i++) {
                ItemStack stack = inventory.getStack(i);
                if (stack.isEmpty()) {
                    continue;
                }
                if (stack.isOf(ModItems.UNFINISHED_NEEDLE) && needle.isEmpty()) {
                    needle = stack;
                } else if (stack.isOf(ModItems.DREAM_FRAGMENT)) {
                    String kind = DreamFragmentItem.mob(stack);
                    if (kind == null || kind.isEmpty() || added.contains(kind)) {
                        return ItemStack.EMPTY;
                    }
                    added.add(kind);
                } else {
                    return ItemStack.EMPTY;
                }
            }
            if (needle.isEmpty() || added.isEmpty()) {
                return ItemStack.EMPTY;
            }
            List<String> kinds = kinds(needle);
            for (String k : added) {
                if (kinds.contains(k)) {
                    return ItemStack.EMPTY;
                }
                kinds.add(k);
            }
            if (kinds.size() >= KINDS) {
                return new ItemStack(ModItems.DREAMER_NEEDLE);
            }
            ItemStack out = needle.copyWithCount(1);
            NbtList list = new NbtList();
            kinds.forEach(k -> list.add(NbtString.of(k)));
            out.getOrCreateNbt().put("Kinds", list);
            return out;
        }

        @Override
        public boolean matches(RecipeInputInventory inventory, World world) {
            return !result(inventory).isEmpty();
        }

        @Override
        public ItemStack craft(RecipeInputInventory inventory, DynamicRegistryManager registryManager) {
            return result(inventory);
        }

        @Override
        public boolean fits(int width, int height) {
            return width * height >= 2;
        }

        @Override
        public RecipeSerializer<?> getSerializer() {
            return SERIALIZER;
        }
    }
}
