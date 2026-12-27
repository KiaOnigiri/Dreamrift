package com.windykindy49.dreamrift.guard;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.BoneMealItem;
import net.minecraft.item.BucketItem;
import net.minecraft.item.EndCrystalItem;
import net.minecraft.item.FireChargeItem;
import net.minecraft.item.FlintAndSteelItem;
import net.minecraft.item.HoeItem;
import net.minecraft.item.HoneycombItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.ShovelItem;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Places where nothing can be broken or set down by anybody while something is being kept there. Walls are nothing to those who come for it, so nobody is the worse for it; and nobody
 * is the better for having had the time to build. Doors open, levers move, chests can be looked into. What keeps such a place says so itself, on either side: here nobody knows what it is.
 */
public final class Still {
    /** One who keeps a place. */
    public interface Keeper {
        /** Null where everything can be done as ever; else the words of a refusal. {@code what} is what would be broken, or, if {@code set}, what stands where something would be set. */
        String keeps(World world, BlockPos pos, BlockState what, boolean set);

        /** The same, where it is known what somebody would set there; for a place in which some things can be set and others cannot. */
        default String keeps(World world, BlockPos pos, BlockState what, boolean set, ItemStack with) {
            return this.keeps(world, pos, what, set);
        }

        /** Somebody has been refused here: for a place that has more to show for it than words. On either side, as often as they try. */
        default void refused(PlayerEntity player, World world, BlockPos pos, boolean set) {
        }
    }

    private static final List<Keeper> KEEPERS = new CopyOnWriteArrayList<>();
    /** (for the game of the one who tries: said once, and not every tick a button is held) */
    private static long told;

    private Still() {
    }

    public static void by(Keeper keeper) {
        KEEPERS.add(keeper);
    }

    public static void init() {
        AttackBlockCallback.EVENT.register((player, world, hand, pos, side) -> player.isSpectator() ? ActionResult.PASS : refuses(player, world, pos, false) ? ActionResult.FAIL : ActionResult.PASS);
        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, entity) -> why(world, pos, state, false) == null);
        UseItemCallback.EVENT.register((player, world, hand) -> {
            ItemStack held = player.getStackInHand(hand);
            if (KEEPERS.isEmpty() || player.isSpectator() || !(held.getItem() instanceof BucketItem)) {
                return TypedActionResult.pass(held);
            }
            HitResult hit = player.raycast(player.getAbilities().creativeMode ? 5.0 : 4.5, 1.0F, true);
            return hit instanceof BlockHitResult b && hit.getType() == HitResult.Type.BLOCK && (refuses(player, world, b.getBlockPos(), true) || refuses(player, world, b.getBlockPos().offset(b.getSide()), true))
                ? TypedActionResult.fail(held) : TypedActionResult.pass(held);
        });
    }

    /** What keeps a place from being changed, in words; null if nothing does. */
    public static String why(World world, BlockPos pos, BlockState what, boolean set) {
        return why(world, pos, what, set, null, null);
    }

    private static String why(World world, BlockPos pos, BlockState what, boolean set, ItemStack with, PlayerEntity asks) {
        for (Keeper k : KEEPERS) {
            String no = with == null ? k.keeps(world, pos, what, set) : k.keeps(world, pos, what, set, with);
            if (no != null) {
                if (asks != null) {
                    k.refused(asks, world, pos, set);
                }
                return no;
            }
        }
        return null;
    }

    /** Whether what stands here stays as it is, whatever wants to move it or blow it up. */
    public static boolean is(World world, BlockPos pos) {
        return !KEEPERS.isEmpty() && why(world, pos, world.getBlockState(pos), false) != null;
    }

    /** Whether somebody who would break something here, or set it down, is refused; they are told in a few words, for else it would look as if something were broken. */
    public static boolean refuses(PlayerEntity player, World world, BlockPos pos, boolean set) {
        return refuses(player, world, pos, set, null);
    }

    private static boolean refuses(PlayerEntity player, World world, BlockPos pos, boolean set, ItemStack with) {
        String no = KEEPERS.isEmpty() ? null : why(world, pos, world.getBlockState(pos), set, with, player);
        if (no == null) {
            return false;
        }
        if (world.isClient() && player != null && !no.isEmpty() && Math.abs(world.getTime() - told) > 30L) {
            told = world.getTime();
            player.sendMessage(Text.translatable(no), true);
        }
        return true;
    }

    /** Whether somebody may not do with what is in their hand what they are about to do: only what would change the place is looked at. */
    public static boolean refuses(ItemUsageContext use) {
        if (KEEPERS.isEmpty()) {
            return false;
        }
        Item with = use.getStack().getItem();
        BlockPos at = with instanceof BlockItem ? new ItemPlacementContext(use).getBlockPos() : use.getBlockPos();
        return (with instanceof BlockItem || with instanceof FlintAndSteelItem || with instanceof FireChargeItem || with instanceof BoneMealItem || with instanceof HoeItem || with instanceof ShovelItem
            || with instanceof AxeItem || with instanceof EndCrystalItem || with instanceof HoneycombItem) && refuses(use.getPlayer(), use.getWorld(), at, true, use.getStack());
    }
}
