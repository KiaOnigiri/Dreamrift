package com.windykindy49.dreamrift.block;

import com.windykindy49.dreamrift.core.Slumber;
import com.windykindy49.dreamrift.entity.SleepingBodyEntity;
import com.windykindy49.dreamrift.registry.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/** An alarm clock. It wakes every sleeper within sixteen blocks when it gets a redstone signal, or when a stranger comes up to a sleeping body. */
public class AlarmClockBlock extends Block {
    public static final BooleanProperty POWERED = Properties.POWERED;
    public static double RANGE = 16.0;
    public static double STRANGER = 4.0;
    private static final VoxelShape SHAPE = Block.createCuboidShape(4, 0, 4, 12, 10, 12);

    public AlarmClockBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.stateManager.getDefaultState().with(POWERED, false));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(POWERED);
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPE;
    }

    @Override
    public void onBlockAdded(BlockState state, World world, BlockPos pos, BlockState oldState, boolean notify) {
        world.scheduleBlockTick(pos, this, 10);
    }

    @Override
    public void neighborUpdate(BlockState state, World world, BlockPos pos, Block sourceBlock, BlockPos sourcePos, boolean notify) {
        if (world.isClient()) {
            return;
        }
        boolean power = world.isReceivingRedstonePower(pos);
        if (power != state.get(POWERED)) {
            world.setBlockState(pos, state.with(POWERED, power), Block.NOTIFY_ALL);
            if (power) {
                ring((ServerWorld)world, pos);
            }
        }
    }

    @Override
    public void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
        Box reach = new Box(pos).expand(RANGE);
        for (SleepingBodyEntity body : world.getEntitiesByClass(SleepingBodyEntity.class, reach, e -> !e.isRemoved())) {
            PlayerEntity stranger = world.getClosestPlayer(body.getX(), body.getY(), body.getZ(), STRANGER, e -> !e.isSpectator() && !e.getUuid().equals(body.getOwner())
                && !(e instanceof net.minecraft.entity.LivingEntity l && (l.hasStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.QUIET_STEP)
                    || com.windykindy49.dreamrift.forge.ForgeEffects.softStep(l))));
            if (stranger != null) {
                ring(world, pos);
                break;
            }
        }
        world.scheduleBlockTick(pos, this, 10);
    }

    public static int ring(ServerWorld world, BlockPos pos) {
        world.playSound(null, pos, ModSounds.ALARM_RING, SoundCategory.BLOCKS, 2.0F, 1.0F);
        int woke = 0;
        for (Entity e : world.getOtherEntities(null, new Box(pos).expand(RANGE), Slumber::sleeps)) {
            if (Slumber.rouse(e)) {
                woke++;
            }
        }
        return woke;
    }

    /** Close by it is heard to tick, a few strokes at a time. */
    @Override
    public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
        if (random.nextInt(3) == 0) {
            world.playSound(pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5, ModSounds.CLOCK_TICK, SoundCategory.BLOCKS, 0.35F, 0.97F + random.nextFloat() * 0.06F, false);
        }
    }
}
