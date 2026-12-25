package com.windykindy49.dreamrift.bed.block;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.entity.BedEntities;
import com.windykindy49.dreamrift.bed.entity.FoundEntity;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.room.Opened;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/** A black button that hangs on a sleeve by one thread, too high to be reached. Whatever hits it brings it down. */
public final class SewnButton extends Doll.Piece {
    SewnButton(Settings settings) {
        super(settings, false, 3, 3, 13, 13, 13, 16);
    }

    /** Where it is, in the measure of the room, and which way it looks: on the sleeve that was caught in the wardrobe's door, or, with the wardrobe open, on a coat within. */
    public static int[] place(int opened) {
        return (opened & Opened.WARDROBE) == 0 ? new int[]{168, 17, 86, Direction.WEST.getId()} : com.windykindy49.dreamrift.bed.room.Wardrobe.BUTTON;
    }

    private static void falls(World world, BlockPos pos) {
        if (world.isClient()) {
            return;
        }
        world.setBlockState(pos, Blocks.AIR.getDefaultState());
        FoundEntity e = new FoundEntity(BedEntities.FOUND, world);
        e.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5, world.random.nextFloat() * 360.0F, 0.0F);
        // (it glints until somebody has it, and does not go with the night)
        e.lie(new ItemStack(BedItems.BLACK_BUTTON), false, 0);
        world.spawnEntity(e);
        world.playSound(null, pos, BedSounds.THREAD_SNAPS, SoundCategory.BLOCKS, 1.0F, 1.0F);
    }

    @Override
    public void onProjectileHit(World world, BlockState state, BlockHitResult hit, ProjectileEntity projectile) {
        falls(world, hit.getBlockPos());
    }

    @Override
    public void onBlockBreakStart(BlockState state, World world, BlockPos pos, PlayerEntity player) {
        falls(world, pos);
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        falls(world, pos);
        return ActionResult.success(world.isClient());
    }

    /** A yo-yo, a plane, whatever else flies by without being a missile of the game. */
    @Override
    public void onEntityCollision(BlockState state, World world, BlockPos pos, Entity entity) {
        if (!(entity instanceof net.minecraft.entity.LivingEntity) && !(entity instanceof FoundEntity) && entity.getVelocity().lengthSquared() > 0.01) {
            falls(world, pos);
        }
    }
}
