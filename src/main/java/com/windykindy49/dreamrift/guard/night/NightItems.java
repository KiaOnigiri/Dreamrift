package com.windykindy49.dreamrift.guard.night;

import com.windykindy49.dreamrift.guard.Muster;
import net.minecraft.advancement.criterion.Criteria;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AliasedBlockItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsage;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.stat.Stats;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.world.World;

/** What one has of the flower: its bulb, the whole of it dug up, and the tea of its petals. */
final class NightItems {
    private NightItems() {
    }

    /** Set in the ground it is a flower of this age: a bulb has everything before it, a flower dug up whole goes on where it was. */
    static final class Planted extends AliasedBlockItem {
        private final int age;

        Planted(int age, Settings settings) {
            super(NightGuards.MOONFLOWER, settings);
            this.age = age;
        }

        @Override
        protected BlockState getPlacementState(ItemPlacementContext ctx) {
            BlockState s = NightGuards.MOONFLOWER.getDefaultState().with(Moonflower.AGE, this.age);
            return s.canPlaceAt(ctx.getWorld(), ctx.getBlockPos()) && Moonflower.room(ctx.getWorld(), ctx.getBlockPos(), this.age) && this.canPlace(ctx, s) ? s : null;
        }

        @Override
        public ActionResult place(ItemPlacementContext ctx) {
            return ctx.canPlace() && this.getPlacementState(ctx) != null && refused(ctx, true) ? ActionResult.FAIL : super.place(ctx);
        }

        int age() {
            return this.age;
        }
    }

    /** The spindle, or the tub. */
    static final class Standing extends BlockItem {
        Standing(Block block, Settings settings) {
            super(block, settings);
        }

        @Override
        public ActionResult place(ItemPlacementContext ctx) {
            return ctx.canPlace() && this.getPlacementState(ctx) != null && refused(ctx, this.getBlock().getDefaultState().isIn(Muster.GUARDS)) ? ActionResult.FAIL : super.place(ctx);
        }
    }

    /** Whether nothing may be set here, or not one guard more. (A tub is no guard as long as nothing grows in it.) */
    private static boolean refused(ItemPlacementContext ctx, boolean guard) {
        return Grounds.refused(ctx.getWorld(), ctx.getBlockPos(), ctx.getPlayer()) || guard && Grounds.full(ctx.getPlayer(), ctx.getBlockPos());
    }

    /** Drunk, it gives the eyes of the moon until the morning. */
    static final class Tea extends Item {
        Tea(Settings settings) {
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
            if (world.isClient()) {
                return stack;
            }
            user.addStatusEffect(Moonsight.until(world));
            if (!(user instanceof PlayerEntity player)) {
                stack.decrement(1);
                return stack;
            }
            if (player instanceof ServerPlayerEntity p) {
                Criteria.CONSUME_ITEM.trigger(p, stack);
                p.incrementStat(Stats.USED.getOrCreateStat(this));
            }
            return emptied(stack, player);
        }
    }

    /** One of these is used up, and its bottle is left. */
    static ItemStack emptied(ItemStack stack, PlayerEntity player) {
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
}
