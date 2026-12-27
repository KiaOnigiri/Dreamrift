package com.windykindy49.dreamrift.quiet.block;

import com.windykindy49.dreamrift.quiet.QuietThings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.ai.pathing.NavigationType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.ActionResult;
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

/**
 * A night light: a paper shade with holes pricked in it, and by night stars wander over the walls. There is no flame in it, so no draught puts it out. Whoever sleeps near one does not have a bad night.
 * A touch turns the shade to another picture: stars, moons, or fish.
 */
public class NightLightBlock extends Block {
    public static final IntProperty SHADE = IntProperty.of("shade", 0, 2);
    /** How near it one sleeps well. */
    public static int CALMS = 7;
    private static final VoxelShape SHAPE = VoxelShapes.union(createCuboidShape(5.0, 0.0, 5.0, 11.0, 2.0, 11.0), createCuboidShape(4.0, 2.0, 4.0, 12.0, 10.0, 12.0));

    public NightLightBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.getDefaultState().with(SHADE, 0));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(SHADE);
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPE;
    }

    @Override
    public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
        return sideCoversSmallSquare(world, pos.down(), Direction.UP);
    }

    @Override
    public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighbor, WorldAccess world, BlockPos pos, BlockPos from) {
        return direction == Direction.DOWN && !state.canPlaceAt(world, pos) ? net.minecraft.block.Blocks.AIR.getDefaultState() : super.getStateForNeighborUpdate(state, direction, neighbor, world, pos, from);
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (!player.getAbilities().allowModifyWorld) {
            return ActionResult.PASS;
        }
        if (!world.isClient()) {
            world.setBlockState(pos, state.cycle(SHADE));
            world.playSound(null, pos, SoundEvents.ITEM_BOOK_PAGE_TURN, SoundCategory.BLOCKS, 0.6F, 1.3F);
        }
        return ActionResult.success(world.isClient());
    }

    @Override
    public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
        // a spot of light on some wall or other, a little way off
        net.minecraft.entity.player.PlayerEntity who = random.nextInt(3) != 0 ? null : world.getClosestPlayer(pos.getX(), pos.getY(), pos.getZ(), 20.0, false);
        if (who == null) {
            return;
        }
        double a = random.nextDouble() * Math.PI * 2.0, up = (random.nextDouble() - 0.35) * 1.4;
        net.minecraft.util.math.Vec3d from = net.minecraft.util.math.Vec3d.ofCenter(pos).add(0.0, -0.1, 0.0), way = new net.minecraft.util.math.Vec3d(Math.cos(a), up, Math.sin(a)).normalize();
        net.minecraft.util.hit.BlockHitResult hit = world.raycast(new net.minecraft.world.RaycastContext(from.add(way.multiply(0.6)), from.add(way.multiply(6.0)), net.minecraft.world.RaycastContext.ShapeType.COLLIDER,
            net.minecraft.world.RaycastContext.FluidHandling.NONE, who));
        if (hit.getType() == net.minecraft.util.hit.HitResult.Type.BLOCK) {
            net.minecraft.util.math.Vec3d at = hit.getPos().add(net.minecraft.util.math.Vec3d.of(hit.getSide().getVector()).multiply(0.03));
            world.addParticle(QuietThings.SPOT, at.x, at.y, at.z, hit.getSide().getId(), state.get(SHADE), 0.0);
        }
    }

    @Override
    public boolean canPathfindThrough(BlockState state, BlockView world, BlockPos pos, NavigationType type) {
        return false;
    }

    /** Whether one of them stands near. */
    public static boolean near(ServerWorld world, BlockPos at) {
        for (BlockPos p : BlockPos.iterate(at.add(-CALMS, -3, -CALMS), at.add(CALMS, 4, CALMS))) {
            if (world.getBlockState(p).isOf(QuietThings.NIGHT_LIGHT)) {
                return true;
            }
        }
        return false;
    }
}
