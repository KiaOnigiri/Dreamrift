package com.windykindy49.dreamrift.guard.shade;

import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.FirstDreamer;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.guard.Foes;
import com.windykindy49.dreamrift.guard.Muster;
import com.windykindy49.dreamrift.guard.night.Grounds;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.pathing.NavigationType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.stat.Stats;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

/** A rocking chair with a patched cushion, a candle on one of its arms, and in it a signed book that reads itself aloud. Who comes to listen, and what becomes of them, is {@link StorytellerEntity}'s business. */
public class Storyteller extends BlockWithEntity {
    public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;
    /** Whether it reads just now: then its candle burns. */
    public static final BooleanProperty TELLS = BooleanProperty.of("tells");
    /** As it stands when it looks south, west, north and east: up to its cushion, its two arms, its back. */
    private static final VoxelShape[] SHAPES = new VoxelShape[4];
    static {
        double[][] north = {{2.0, 0.0, 1.0, 14.0, 8.0, 15.0}, {1.0, 8.0, 3.0, 4.0, 11.0, 12.0}, {12.0, 8.0, 3.0, 15.0, 11.0, 12.0}, {2.0, 8.0, 11.0, 14.0, 16.0, 16.0}};
        for (int i = 0; i < 4; i++) {
            VoxelShape all = VoxelShapes.empty();
            for (double[] b : north) {
                // (a quarter of a turn takes what is before to the right)
                double[] t = b;
                for (int k = 0; k < (i + 2) % 4; k++) {
                    t = new double[]{16.0 - t[5], t[1], t[0], 16.0 - t[2], t[4], t[3]};
                }
                all = VoxelShapes.union(all, createCuboidShape(t[0], t[1], t[2], t[3], t[4], t[5]));
            }
            SHAPES[i] = all;
        }
    }

    public Storyteller(Settings settings) {
        super(settings);
        this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH).with(TELLS, false));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING, TELLS);
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        return this.getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing().getOpposite());
    }

    @Override
    public BlockState rotate(BlockState state, BlockRotation turn) {
        return state.with(FACING, turn.rotate(state.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, BlockMirror mirror) {
        return state.rotate(mirror.getRotation(state.get(FACING)));
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        // (it rocks while it reads)
        return BlockRenderType.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPES[state.get(FACING).getHorizontal()];
    }

    @Override
    public boolean canPathfindThrough(BlockState state, BlockView world, BlockPos pos, NavigationType type) {
        return false;
    }

    @Override
    public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
        return Grounds.bears(world, pos.down());
    }

    @Override
    public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighbour, WorldAccess world, BlockPos pos, BlockPos from) {
        return direction == Direction.DOWN && !state.canPlaceAt(world, pos) ? Blocks.AIR.getDefaultState() : state;
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new StorytellerEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return checkType(type, ShadeGuards.STORYTELLER_ENTITY, world.isClient() ? StorytellerEntity::seen : StorytellerEntity::tick);
    }

    @Override
    public void onPlaced(World world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (placer instanceof PlayerEntity p && world.getBlockEntity(pos) instanceof StorytellerEntity e) {
            e.belongs(p);
        }
    }

    @Override
    public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState now, boolean moved) {
        if (!now.isOf(this) && world instanceof ServerWorld w) {
            Muster.leave(w, pos);
            w.updateComparators(pos, this);
        }
        super.onStateReplaced(state, world, pos, now, moved);
    }

    @Override
    public boolean hasComparatorOutput(BlockState state) {
        return true;
    }

    @Override
    public int getComparatorOutput(BlockState state, World world, BlockPos pos) {
        return world.getBlockEntity(pos) instanceof StorytellerEntity e ? e.signal() : 0;
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (hand != Hand.MAIN_HAND || !(world.getBlockEntity(pos) instanceof StorytellerEntity e)) {
            return ActionResult.PASS;
        }
        if (!(player instanceof ServerPlayerEntity p)) {
            return ActionResult.CONSUME;
        }
        ServerWorld w = (ServerWorld)world;
        if (e.dreamt()) {
            e.begins(w, true);
            return ActionResult.CONSUME;
        }
        if (e.owner() == null) {
            e.belongs(p);
        }
        boolean all = p.getAbilities().creativeMode, own = all || Foes.owner(p, e.owner());
        ItemStack held = p.getStackInHand(hand);
        String no = null;
        if (!own && Foes.stranger(p, e.owner())) {
            no = "not_yours";
        } else if (e.book().isEmpty()) {
            if (!held.isOf(Items.WRITTEN_BOOK)) {
                return ActionResult.CONSUME;
            }
            no = !all && !FirstDreamer.whole(DreamerState.of(p)) ? "not_yet" : !e.takes(held) ? "nothing" : null;
            if (no == null) {
                p.incrementStat(Stats.USED.getOrCreateStat(Items.WRITTEN_BOOK));
                if (!all) {
                    held.decrement(1);
                }
                w.playSound(null, pos, ShadeGuards.STORY_PUT, SoundCategory.BLOCKS, 0.9F, 0.95F + w.random.nextFloat() * 0.1F);
                Sonnik.learn(p, "guard_storyteller");
            }
        } else if (p.isSneaking() && held.isEmpty()) {
            if (own) {
                p.setStackInHand(hand, e.gives());
                w.playSound(null, pos, ShadeGuards.STORY_PUT, SoundCategory.BLOCKS, 0.9F, 1.1F);
            } else {
                no = "not_yours";
            }
        } else if (!e.telling() && !e.begins(w, true)) {
            no = e.voice(w) <= 0 ? "hoarse" : e.fresh() ? null : "told";
        }
        if (no != null) {
            p.sendMessage(Text.translatable("message.dreamrift.storyteller." + no), true);
        }
        return ActionResult.CONSUME;
    }

    /** Whoever breaks it in creative mode has nothing of it but the book: that somebody has written, and it is not to be had anew for a click. */
    @Override
    public void onBreak(World world, BlockPos pos, BlockState state, PlayerEntity player) {
        if (!world.isClient() && player.getAbilities().creativeMode && world.getBlockEntity(pos) instanceof StorytellerEntity e && !e.dreamt() && !e.book().isEmpty()) {
            dropStack(world, pos, e.book().copy());
        }
        super.onBreak(world, pos, state, player);
    }

    /** One that is only dreamt of leaves nothing. */
    @Override
    public List<ItemStack> getDroppedStacks(BlockState state, LootContextParameterSet.Builder builder) {
        return !(builder.getOptional(LootContextParameters.BLOCK_ENTITY) instanceof StorytellerEntity e) ? super.getDroppedStacks(state, builder) : e.dreamt() ? List.of() : e.takenUp(super.getDroppedStacks(state, builder));
    }

    /** Where the flame of its candle ends, in sixteenths, if it looks to the north. */
    private static final double FLAME_X = 2.5, FLAME_Y = 16.5, FLAME_Z = 5.5;

    @Override
    public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
        if (state.get(TELLS) && random.nextInt(3) == 0) {
            double x = FLAME_X / 16.0 - 0.5, z = FLAME_Z / 16.0 - 0.5;
            Direction f = state.get(FACING);
            double tx = switch (f) {
                case SOUTH -> -x;
                case EAST -> -z;
                case WEST -> z;
                default -> x;
            }, tz = switch (f) {
                case SOUTH -> -z;
                case EAST -> x;
                case WEST -> -x;
                default -> z;
            };
            world.addParticle(ParticleTypes.SMOKE, pos.getX() + 0.5 + tx, pos.getY() + FLAME_Y / 16.0, pos.getZ() + 0.5 + tz, 0.0, 0.0, 0.0);
        }
    }
}
