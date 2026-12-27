package com.windykindy49.dreamrift.block;

import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.LanternBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

/** A lantern with a dream moth inside. It gives light, and at night, with flowers close by, it slowly gathers pollen that can be taken out by hand. */
public class MothLanternBlock extends LanternBlock {
    public static final IntProperty POLLEN = IntProperty.of("pollen", 0, 3);

    public MothLanternBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.getDefaultState().with(POLLEN, 0));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        super.appendProperties(builder);
        builder.add(POLLEN);
    }

    public static boolean flowersNear(World world, BlockPos pos) {
        for (BlockPos p : BlockPos.iterate(pos.add(-4, -3, -4), pos.add(4, 2, 4))) {
            BlockState near = world.getBlockState(p);
            if (near.isIn(BlockTags.FLOWERS) || com.windykindy49.dreamrift.guard.night.Moonflower.blooms(near)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean hasRandomTicks(BlockState state) {
        return state.get(POLLEN) < 3;
    }

    @Override
    public void randomTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
        boolean seeped = com.windykindy49.dreamrift.core.Seepage.near(world, pos, 8) >= com.windykindy49.dreamrift.core.Seepage.STRONG;
        if (world.isNight() && state.get(POLLEN) < 3 && (seeped || random.nextInt(3) == 0) && flowersNear(world, pos)) {
            world.setBlockState(pos, state.with(POLLEN, state.get(POLLEN) + 1), Block.NOTIFY_ALL);
        }
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        int pollen = state.get(POLLEN);
        if (pollen == 0) {
            return ActionResult.PASS;
        }
        if (!world.isClient()) {
            world.setBlockState(pos, state.with(POLLEN, 0), Block.NOTIFY_ALL);
            ItemStack out = new ItemStack(ModItems.DREAM_POLLEN, pollen);
            if (!player.getInventory().insertStack(out)) {
                player.dropItem(out, false);
            }
            world.playSound(null, pos, SoundEvents.BLOCK_BEEHIVE_SHEAR, SoundCategory.BLOCKS, 0.6F, 1.4F);
        }
        return ActionResult.success(world.isClient());
    }

    @Override
    public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
        if (random.nextInt(4) == 0) {
            world.addParticle(ModParticles.DREAM_DUST, pos.getX() + 0.3 + random.nextDouble() * 0.4, pos.getY() + 0.2 + random.nextDouble() * 0.4, pos.getZ() + 0.3 + random.nextDouble() * 0.4, 0.0, 0.01, 0.0);
        }
    }
}
