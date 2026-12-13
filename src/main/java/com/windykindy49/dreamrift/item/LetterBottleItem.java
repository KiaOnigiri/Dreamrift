package com.windykindy49.dreamrift.item;

import com.windykindy49.dreamrift.net.Net;
import com.windykindy49.dreamrift.plane.Bottles;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.plane.PlaneField;
import com.windykindy49.dreamrift.registry.ModBlocks;
import java.util.List;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

/**
 * A bottle for a letter. Empty, using it asks what to write. Written, using it on the plane lets it go down the stream one looks at, or
 * the one under one's feet; using it while sneaking opens the letter to be written over.
 */
public class LetterBottleItem extends Item {
    /** How far off a stream may be for the bottle to be thrown onto it. */
    public static final double REACH = 8.0;

    public LetterBottleItem(Settings settings) {
        super(settings);
    }

    public static boolean written(ItemStack stack) {
        return !Bottles.textOf(stack).isEmpty();
    }

    @Override
    public String getTranslationKey(ItemStack stack) {
        return written(stack) ? this.getTranslationKey() + ".written" : this.getTranslationKey();
    }

    @Override
    public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, TooltipContext context) {
        if (written(stack)) {
            tooltip.add(Text.literal("«" + Bottles.textOf(stack) + "»").formatted(Formatting.AQUA, Formatting.ITALIC));
            tooltip.add(Text.translatable(this.getTranslationKey() + ".written.hint").formatted(Formatting.GRAY));
        } else {
            tooltip.add(Text.translatable(this.getTranslationKey() + ".hint").formatted(Formatting.GRAY));
        }
    }

    /** The stream block a bottle thrown by this player would land on: the one looked at, or else the nearest under their feet. */
    public static BlockPos aim(ServerPlayerEntity player) {
        World world = player.getWorld();
        Vec3d eye = player.getEyePos();
        BlockHitResult hit = world.raycast(new RaycastContext(eye, eye.add(player.getRotationVec(1.0F).multiply(REACH)), RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, player));
        if (hit.getType() == HitResult.Type.BLOCK && world.getBlockState(hit.getBlockPos()).isOf(ModBlocks.DREAM_GLAZE) && world.getBlockState(hit.getBlockPos().up()).isAir()) {
            return hit.getBlockPos();
        }
        BlockPos on = PlaneField.nearestStream(player.getBlockX(), player.getBlockZ(), 3);
        return on != null && world.getBlockState(on).isOf(ModBlocks.DREAM_GLAZE) && world.getBlockState(on.up()).isAir() && Math.abs(on.getY() + 1.0 - player.getY()) < 4.0 ? on : null;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!(user instanceof ServerPlayerEntity player)) {
            return TypedActionResult.success(stack, true);
        }
        if (!written(stack) || player.isSneaking()) {
            Net.letter(player, hand, Bottles.textOf(stack));
            return TypedActionResult.success(stack, false);
        }
        if (!Plane.is(world)) {
            player.sendMessage(Text.translatable("message.dreamrift.bottle.not_plane").formatted(Formatting.GRAY), true);
            return TypedActionResult.fail(stack);
        }
        BlockPos on = aim(player);
        if (on == null) {
            player.sendMessage(Text.translatable("message.dreamrift.bottle.no_stream").formatted(Formatting.GRAY), true);
            return TypedActionResult.fail(stack);
        }
        Bottles.cast(player, stack, on);
        return TypedActionResult.success(stack, false);
    }
}
