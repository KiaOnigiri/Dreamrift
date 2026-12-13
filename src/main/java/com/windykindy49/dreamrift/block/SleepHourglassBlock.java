package com.windykindy49.dreamrift.block;

import com.windykindy49.dreamrift.registry.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/** The hourglass of sleep. Turned before lying down, it says how long to sleep: a third of the night, half, or all of it. When the sand is out the sleeper wakes by themselves. */
public class SleepHourglassBlock extends Block {
    public static final IntProperty SETTING = IntProperty.of("setting", 0, 3);
    private static final VoxelShape SHAPE = Block.createCuboidShape(4, 0, 4, 12, 14, 12);

    public SleepHourglassBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.stateManager.getDefaultState().with(SETTING, 0));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(SETTING);
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPE;
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (!world.isClient()) {
            int next = (state.get(SETTING) + 1) % 4;
            world.setBlockState(pos, state.with(SETTING, next), Block.NOTIFY_ALL);
            world.playSound(null, pos, ModSounds.HOURGLASS_TURN, SoundCategory.BLOCKS, 0.8F, 0.9F + next * 0.08F);
            player.sendMessage(Text.translatable("message.dreamrift.hourglass." + next), true);
        }
        return ActionResult.success(world.isClient());
    }
}
