package com.windykindy49.dreamrift.mixin.deep;

import com.windykindy49.dreamrift.deep.wakeful.Named;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.EntityShapeContext;
import net.minecraft.block.FluidBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Still water bears boots that have their name, for as long as one runs. */
@Mixin(FluidBlock.class)
public abstract class StrideMixin {
    /** A little over the water, so that one does not touch it: whoever does is made to walk. */
    @Unique
    private static final VoxelShape DREAMRIFT$SKIN = Block.createCuboidShape(0.0, 0.0, 0.0, 16.0, 14.4, 16.0);

    @Inject(method = "getCollisionShape", at = @At("HEAD"), cancellable = true)
    private void dreamrift$bears(BlockState state, BlockView world, BlockPos pos, ShapeContext context, CallbackInfoReturnable<VoxelShape> cir) {
        if (context instanceof EntityShapeContext at && at.getEntity() instanceof PlayerEntity p && p.isSprinting() && state.getFluidState().isIn(FluidTags.WATER) && context.isAbove(DREAMRIFT$SKIN, pos, true)
            && world.getFluidState(pos.up()).isEmpty() && Named.strides(p)) {
            cir.setReturnValue(DREAMRIFT$SKIN);
        }
    }
}
