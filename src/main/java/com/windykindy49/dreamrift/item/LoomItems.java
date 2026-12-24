package com.windykindy49.dreamrift.item;

import com.windykindy49.dreamrift.core.Loom;
import net.minecraft.block.Block;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/** The things of the loom of dreams as items: each is set down, or given, in a dream of one's own and nowhere else. */
public final class LoomItems {
    private LoomItems() {
    }

    /** A thing of the loom that is a block: a trap, a post, or the loom itself. */
    public static class Woven extends BlockItem {
        private final boolean loom;

        public Woven(Block block, Settings settings, boolean loom) {
            super(block, settings);
            this.loom = loom;
        }

        @Override
        public ActionResult place(ItemPlacementContext context) {
            if (context.getPlayer() instanceof ServerPlayerEntity player) {
                String why = Loom.cannotSet(player, context.getBlockPos(), this.loom);
                if (why != null) {
                    player.sendMessage(Text.translatable("message.dreamrift.loom." + why, Loom.HOME_R).formatted(Formatting.GRAY), true);
                    player.currentScreenHandler.syncState();
                    return ActionResult.FAIL;
                }
            } else if (!com.windykindy49.dreamrift.core.DreamWorld.isDreamWorld(context.getWorld())) {
                return ActionResult.FAIL;
            }
            return super.place(context);
        }
    }

    /** The chest of a trial: set down by a Weaver on a woven island of their own dream, one to a dream. */
    public static class TrialChest extends BlockItem {
        public TrialChest(Block block, Settings settings) {
            super(block, settings);
        }

        @Override
        public ActionResult place(ItemPlacementContext context) {
            if (context.getPlayer() instanceof ServerPlayerEntity player) {
                String why = com.windykindy49.dreamrift.core.Trials.cannotSet(player, context.getBlockPos());
                if (why != null) {
                    player.sendMessage(Text.translatable(why.equals("own_dream") ? "message.dreamrift.loom.own_dream" : "message.dreamrift.trial." + why).formatted(Formatting.GRAY), true);
                    player.currentScreenHandler.syncState();
                    return ActionResult.FAIL;
                }
            } else if (!com.windykindy49.dreamrift.core.DreamWorld.isDreamWorld(context.getWorld())) {
                return ActionResult.FAIL;
            }
            return super.place(context);
        }
    }

    /** A woven island, rolled up: used in one's own dream, it is given to the dream and rises with the next sleep. */
    public static class Island extends Item {
        public Island(Settings settings) {
            super(settings);
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (!(user instanceof ServerPlayerEntity player)) {
                return TypedActionResult.success(stack);
            }
            if (!Loom.weave(player)) {
                return TypedActionResult.fail(stack);
            }
            if (!player.getAbilities().creativeMode) {
                stack.decrement(1);
            }
            return TypedActionResult.success(stack, false);
        }
    }
}
