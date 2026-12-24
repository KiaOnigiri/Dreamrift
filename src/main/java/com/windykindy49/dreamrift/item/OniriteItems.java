package com.windykindy49.dreamrift.item;

import com.google.gson.JsonObject;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Onirite;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.SmithingRecipe;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/** The things made of ripe onirite that are held in the hand. */
public final class OniriteItems {
    private OniriteItems() {
    }

    /** The twin chest as an item: it is set down only in the waking world, and one dreamer has only one. */
    public static class TwinChest extends BlockItem {
        public TwinChest(Block block, Settings settings) {
            super(block, settings);
        }

        @Override
        public ActionResult place(ItemPlacementContext context) {
            if (context.getPlayer() instanceof ServerPlayerEntity player) {
                String no = Onirite.cannotPlaceTwin(player);
                if (no != null) {
                    player.sendMessage(Text.translatable("message.dreamrift.twin." + no).formatted(Formatting.GRAY), true);
                    // the client has already put it down for itself: set its picture of things right
                    player.currentScreenHandler.syncState();
                    return ActionResult.FAIL;
                }
            }
            return super.place(context);
        }
    }

    /** A memory fastener: driven into an island of one's own dream, it keeps that place from fading out of it. */
    public static class Fastener extends Item {
        public Fastener(Settings settings) {
            super(settings);
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (!(user instanceof ServerPlayerEntity player)) {
                return TypedActionResult.success(stack, true);
            }
            String result = Onirite.pin(player);
            player.sendMessage(Text.translatable("message.dreamrift.fastener." + result).formatted(result.equals("done") ? Formatting.LIGHT_PURPLE : Formatting.GRAY), true);
            if (!result.equals("done")) {
                return TypedActionResult.fail(stack);
            }
            if (!player.getAbilities().creativeMode) {
                stack.decrement(1);
            }
            return TypedActionResult.success(stack, false);
        }
    }

    /** A globe: in a dream it takes in the piece of the dream about its holder; in the waking world it is set down and shows it. */
    public static class Globe extends BlockItem {
        public Globe(Block block, Settings settings) {
            super(block, settings);
        }

        private static boolean dreaming(World world) {
            return DreamWorld.isDreamWorld(world) || Plane.is(world);
        }

        /** Takes in the dream about the player. Returns whether there was anything to take in. */
        public static boolean capture(ServerPlayerEntity player, ItemStack stack) {
            ServerWorld world = player.getServerWorld();
            NbtCompound scene = Onirite.capture(world, player.getBlockPos());
            if (scene == null) {
                return false;
            }
            stack.getOrCreateSubNbt("BlockEntityTag").put("Scene", scene);
            world.playSound(null, player.getBlockPos(), ModSounds.GLOBE_CAPTURE, SoundCategory.PLAYERS, 1.0F, 1.0F);
            world.spawnParticles(ModParticles.DREAM_DUST, player.getX(), player.getY() + 1.0, player.getZ(), 40, 1.6, 1.2, 1.6, 0.02);
            Sonnik.learn(player, "globe");
            return true;
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (!dreaming(world)) {
                return super.use(world, user, hand);
            }
            if (user instanceof ServerPlayerEntity player) {
                boolean took = capture(player, stack);
                player.sendMessage(Text.translatable("message.dreamrift.globe." + (took ? "taken" : "empty")).formatted(took ? Formatting.LIGHT_PURPLE : Formatting.GRAY), true);
            }
            return TypedActionResult.success(stack, world.isClient());
        }

        @Override
        public ActionResult useOnBlock(ItemUsageContext context) {
            if (dreaming(context.getWorld()) && context.getPlayer() != null) {
                return this.use(context.getWorld(), context.getPlayer(), context.getHand()).getResult();
            }
            return super.useOnBlock(context);
        }

        @Override
        public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, TooltipContext context) {
            super.appendTooltip(stack, world, tooltip, context);
            if (Onirite.scene(stack) != null) {
                tooltip.add(Text.translatable("item.dreamrift.dream_globe.full").formatted(Formatting.GOLD));
            }
        }
    }

    /**
     * The oniric setting: on a smithing table, with no template, a tool, a weapon or a piece of armour and a crystal of ripe onirite
     * give the same thing in a setting. A thing in a setting goes with its owner into dreams and back.
     */
    public static class Setting implements SmithingRecipe {
        public static final RecipeSerializer<Setting> SERIALIZER = new RecipeSerializer<>() {
            @Override
            public Setting read(Identifier id, JsonObject json) {
                return new Setting(id);
            }

            @Override
            public Setting read(Identifier id, PacketByteBuf buf) {
                return new Setting(id);
            }

            @Override
            public void write(PacketByteBuf buf, Setting recipe) {
            }
        };
        private final Identifier id;

        public Setting(Identifier id) {
            this.id = id;
        }

        @Override
        public boolean testTemplate(ItemStack stack) {
            return false;
        }

        @Override
        public boolean testBase(ItemStack stack) {
            return Onirite.settable(stack);
        }

        @Override
        public boolean testAddition(ItemStack stack) {
            return stack.isOf(ModItems.MATURE_ONIRITE);
        }

        @Override
        public boolean matches(Inventory inventory, World world) {
            return inventory.getStack(0).isEmpty() && this.testBase(inventory.getStack(1)) && this.testAddition(inventory.getStack(2));
        }

        @Override
        public ItemStack craft(Inventory inventory, DynamicRegistryManager registryManager) {
            return Onirite.set(inventory.getStack(1));
        }

        @Override
        public ItemStack getOutput(DynamicRegistryManager registryManager) {
            return ItemStack.EMPTY;
        }

        @Override
        public Identifier getId() {
            return this.id;
        }

        @Override
        public RecipeSerializer<?> getSerializer() {
            return SERIALIZER;
        }

        @Override
        public boolean isIgnoredInRecipeBook() {
            return true;
        }
    }
}
