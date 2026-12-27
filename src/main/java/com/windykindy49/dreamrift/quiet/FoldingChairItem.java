package com.windykindy49.dreamrift.quiet;

import com.windykindy49.dreamrift.quiet.block.ChairBlock;
import com.windykindy49.dreamrift.quiet.entity.SeatEntity;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/** The chair of one who has stood a hundred watches: it folds up, and goes into a pocket. Wherever they are, they need only sit down. As soon as they get up it is in the pocket again. */
public final class FoldingChairItem extends Item {
    FoldingChairItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        return context.getPlayer() == null ? ActionResult.PASS : this.sits(context.getWorld(), context.getPlayer(), context.getStack()) ? ActionResult.success(context.getWorld().isClient()) : ActionResult.FAIL;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack held = user.getStackInHand(hand);
        return this.sits(world, user, held) ? TypedActionResult.success(held, world.isClient()) : TypedActionResult.fail(held);
    }

    /** Where one stands it is unfolded, and one sits. */
    private boolean sits(World world, PlayerEntity user, ItemStack stack) {
        BlockPos at = user.getBlockPos();
        if (user.hasVehicle() || user.isSneaking() || !user.isOnGround() || QuietWorld.is(world) || !user.canModifyBlocks() || !world.canPlayerModifyAt(user, at)) {
            return false;
        }
        if (!world.getBlockState(at).isReplaceable()) {
            at = at.up();                                                   // (one stands on a slab, or on a carpet)
        }
        if (!world.getBlockState(at).isReplaceable() || !world.getFluidState(at).isEmpty()) {
            return false;
        }
        if (!(user instanceof ServerPlayerEntity p)) {
            return true;
        }
        Direction to = user.getHorizontalFacing();
        BlockState chair = QuietThings.CHAIR.getDefaultState().with(ChairBlock.FACING, to);
        if (!world.setBlockState(at, chair)) {
            return false;
        }
        if (world.getBlockEntity(at) instanceof ChairBlock.Kept k) {
            k.owner = user.getUuid();
            k.folding = true;
            k.markDirty();
        }
        stack.decrement(1);
        world.playSound(null, at, QuietThings.SITS, SoundCategory.BLOCKS, 0.8F, 1.2F);
        SeatEntity.sit(p, at, to.asRotation());
        return true;
    }
}
