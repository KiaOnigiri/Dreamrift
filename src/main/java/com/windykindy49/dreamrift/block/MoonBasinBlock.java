package com.windykindy49.dreamrift.block;

import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.function.BooleanBiFunction;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/**
 * A moon basin. Under an open sky it gathers moonlight through the night and gives up to three bottles of moon water;
 * twice as much under a full moon. By day it only keeps what it has.
 */
public class MoonBasinBlock extends Block {
    /** Bottles of moon water in the basin. */
    public static final IntProperty WATER = IntProperty.of("water", 0, 6);
    /** Moonlight gathered towards the next bottle. */
    public static final IntProperty LIGHT = IntProperty.of("light", 0, 4);
    public static final int PERIOD = 600;
    private static final VoxelShape SHAPE = VoxelShapes.combineAndSimplify(Block.createCuboidShape(1.0, 0.0, 1.0, 15.0, 11.0, 15.0),
        Block.createCuboidShape(3.0, 4.0, 3.0, 13.0, 11.0, 13.0), BooleanBiFunction.ONLY_FIRST);

    public MoonBasinBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.stateManager.getDefaultState().with(WATER, 0).with(LIGHT, 0));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(WATER, LIGHT);
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPE;
    }

    @Override
    public void onBlockAdded(BlockState state, World world, BlockPos pos, BlockState oldState, boolean notify) {
        if (!oldState.isOf(this)) {
            world.scheduleBlockTick(pos, this, PERIOD);
        }
    }

    /** Whether the basin is gathering right now: night, and nothing between it and the sky. */
    public static boolean gathering(World world, BlockPos pos) {
        return world.getDimension().hasSkyLight() && !world.isDay() && world.isSkyVisible(pos.up()) && !world.isRaining();
    }

    @Override
    public void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
        world.scheduleBlockTick(pos, this, PERIOD);
        if (!gathering(world, pos)) {
            return;
        }
        boolean full = world.getMoonPhase() == 0;
        boolean glade = com.windykindy49.dreamrift.core.Places.inGlade(world, pos);
        int cap = full ? 6 : 3;
        int water = state.get(WATER);
        if (water >= cap) {
            return;
        }
        int light = state.get(LIGHT) + (full ? 2 : 1) + (glade ? 1 : 0);
        if (light >= 5) {
            water++;
            light -= 5;
            world.playSound(null, pos, ModSounds.BASIN_FILL, SoundCategory.BLOCKS, 0.8F, 1.0F);
            world.spawnParticles(ModParticles.DREAM_DUST, pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5, 10, 0.25, 0.1, 0.25, 0.01);
        }
        world.setBlockState(pos, state.with(WATER, water).with(LIGHT, Math.min(light, 4)), Block.NOTIFY_ALL);
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        ItemStack held = player.getStackInHand(hand);
        if (held.isOf(Items.GLASS_BOTTLE) && state.get(WATER) > 0) {
            if (!world.isClient()) {
                world.setBlockState(pos, state.with(WATER, state.get(WATER) - 1), Block.NOTIFY_ALL);
                if (!player.getAbilities().creativeMode) {
                    held.decrement(1);
                }
                ItemStack water = new ItemStack(ModItems.MOON_WATER);
                if (!player.getInventory().insertStack(water)) {
                    player.dropItem(water, false);
                }
                world.playSound(null, pos, net.minecraft.sound.SoundEvents.ITEM_BOTTLE_FILL, SoundCategory.BLOCKS, 1.0F, 1.2F);
                com.windykindy49.dreamrift.core.Sonnik.learn((net.minecraft.server.network.ServerPlayerEntity)player, "moon_water");
            }
            return ActionResult.success(world.isClient());
        }
        return ActionResult.PASS;
    }

    @Override
    public boolean hasComparatorOutput(BlockState state) {
        return true;
    }

    @Override
    public int getComparatorOutput(BlockState state, World world, BlockPos pos) {
        return state.get(WATER) * 2;
    }

    @Override
    public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
        if (gathering(world, pos) && random.nextInt(3) == 0) {
            world.addParticle(ModParticles.DREAM_DUST, pos.getX() + 0.3 + random.nextDouble() * 0.4, pos.getY() + 1.2 + random.nextDouble() * 1.5, pos.getZ() + 0.3 + random.nextDouble() * 0.4,
                0.0, -0.02, 0.0);
        }
    }
}
