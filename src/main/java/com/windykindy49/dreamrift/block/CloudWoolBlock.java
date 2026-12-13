package com.windykindy49.dreamrift.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** Cloud wool, the rim of the islands of dreams. Nothing is hurt falling into it; one sinks through it slowly. */
public class CloudWoolBlock extends Block {
    public CloudWoolBlock(Settings settings) {
        super(settings);
    }

    /** One who wears cloud boots stands on it as on ground, unless they crouch to go down through it. */
    @Override
    public net.minecraft.util.shape.VoxelShape getCollisionShape(BlockState state, net.minecraft.world.BlockView world, BlockPos pos, net.minecraft.block.ShapeContext context) {
        if (context instanceof net.minecraft.block.EntityShapeContext esc && esc.getEntity() != null && com.windykindy49.dreamrift.item.PlaneTools.CloudBoots.worn(esc.getEntity())
            && context.isAbove(net.minecraft.util.shape.VoxelShapes.fullCube(), pos, false) && !context.isDescending()) {
            return net.minecraft.util.shape.VoxelShapes.fullCube();
        }
        return net.minecraft.util.shape.VoxelShapes.empty();
    }

    @Override
    public void onEntityCollision(BlockState state, World world, BlockPos pos, Entity entity) {
        if (com.windykindy49.dreamrift.item.PlaneTools.CloudBoots.worn(entity) && !entity.isSneaking()) {
            entity.fallDistance = 0.0F;
            return;
        }
        entity.slowMovement(state, new Vec3d(0.8, 0.12, 0.8));
        entity.fallDistance = 0.0F;
    }
}
