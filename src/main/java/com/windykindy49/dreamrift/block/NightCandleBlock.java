package com.windykindy49.dreamrift.block;

import com.windykindy49.dreamrift.registry.ModParticles;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

/** A night candle. Its flame is pale and leans downwards. Three of them, lit at midnight on the altar of the Black Crypt, call what sleeps there. */
public class NightCandleBlock extends Block {
    public static final BooleanProperty LIT = Properties.LIT;
    private static final VoxelShape SHAPE = Block.createCuboidShape(6.0, 0.0, 6.0, 10.0, 9.0, 10.0);

    public NightCandleBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.stateManager.getDefaultState().with(LIT, false));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPE;
    }

    @Override
    public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
        return Block.sideCoversSmallSquare(world, pos.down(), Direction.UP);
    }

    @Override
    public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighborState, WorldAccess world, BlockPos pos, BlockPos neighborPos) {
        return direction == Direction.DOWN && !state.canPlaceAt(world, pos) ? net.minecraft.block.Blocks.AIR.getDefaultState() : state;
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        ItemStack held = player.getStackInHand(hand);
        if (!state.get(LIT) && (held.isOf(Items.FLINT_AND_STEEL) || held.isOf(Items.FIRE_CHARGE))) {
            if (!world.isClient()) {
                world.setBlockState(pos, state.with(LIT, true), Block.NOTIFY_ALL);
                world.playSound(null, pos, SoundEvents.ITEM_FLINTANDSTEEL_USE, SoundCategory.BLOCKS, 1.0F, 0.8F);
                world.playSound(null, pos, com.windykindy49.dreamrift.registry.ModSounds.CANDLE_LIGHT, SoundCategory.BLOCKS, 1.0F, 1.0F);
                if (held.isOf(Items.FLINT_AND_STEEL)) {
                    held.damage(1, player, p -> p.sendToolBreakStatus(hand));
                } else if (!player.getAbilities().creativeMode) {
                    held.decrement(1);
                }
            }
            return ActionResult.success(world.isClient());
        }
        if (state.get(LIT) && held.isEmpty()) {
            if (!world.isClient()) {
                world.setBlockState(pos, state.with(LIT, false), Block.NOTIFY_ALL);
                world.playSound(null, pos, com.windykindy49.dreamrift.registry.ModSounds.CANDLE_SNUFF, SoundCategory.BLOCKS, 1.0F, 1.0F);
            }
            return ActionResult.success(world.isClient());
        }
        return ActionResult.PASS;
    }

    @Override
    public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
        if (state.get(LIT)) {
            // the flame of a night candle is drawn downwards
            world.addParticle(ParticleTypes.SOUL_FIRE_FLAME, pos.getX() + 0.5, pos.getY() + 0.72, pos.getZ() + 0.5, 0.0, -0.012, 0.0);
            if (random.nextInt(3) == 0) {
                world.addParticle(ModParticles.NIGHTMARE_DUST, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 0.0, -0.01, 0.0);
            }
        }
    }
}
