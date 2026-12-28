package com.windykindy49.dreamrift.quiet.block;

import com.windykindy49.dreamrift.core.Fright;
import com.windykindy49.dreamrift.entity.SleeplessEntity;
import com.windykindy49.dreamrift.guard.Foes;
import com.windykindy49.dreamrift.quiet.QuietThings;
import com.windykindy49.dreamrift.quiet.Restless;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.EntityGroup;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.pathing.NavigationType;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

/**
 * What is kept of the First Cockerel: a weathervane, with him on it. By day it goes by the wind, and swings about before it rains. By night its beak turns to whoever is stealing up to the house, and if nobody is, to whoever
 * sleeps badly near by. And at six he crows, once, with a voice of tin: a comparator beside it hears that, and so do the undead and the Sleepless about the house, and take themselves off.
 */
public class VaneBlock extends Block implements BlockEntityProvider {
    public static final BooleanProperty CROWS = BooleanProperty.of("crows");
    /** From how far off it tells of somebody who sleeps badly; from how far off it sees somebody coming, and how far off its crow is felt, by whom, and for how long, in ticks. */
    public static double KNOWS = 48.0, SEES = 32.0, SCARES = 32.0;
    public static int SCARED = 400;
    private static final VoxelShape SHAPE = VoxelShapes.union(createCuboidShape(5.0, 0.0, 5.0, 11.0, 2.0, 11.0), createCuboidShape(7.0, 2.0, 7.0, 9.0, 9.0, 9.0), createCuboidShape(2.0, 6.0, 2.0, 14.0, 16.0, 14.0)),
        SOLID = VoxelShapes.union(createCuboidShape(5.0, 0.0, 5.0, 11.0, 2.0, 11.0), createCuboidShape(7.0, 2.0, 7.0, 9.0, 12.0, 9.0));

    public VaneBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.getDefaultState().with(CROWS, false));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(CROWS);
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SOLID;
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
    public boolean hasComparatorOutput(BlockState state) {
        return true;
    }

    @Override
    public int getComparatorOutput(BlockState state, World world, BlockPos pos) {
        return state.get(CROWS) ? 15 : 0;
    }

    @Override
    public void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
        if (state.get(CROWS)) {
            world.setBlockState(pos, state.with(CROWS, false));
        }
    }

    @Override
    public boolean canPathfindThrough(BlockState state, BlockView world, BlockPos pos, NavigationType type) {
        return false;
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new Turns(pos, state);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return type == QuietThings.VANE_TURNS ? (w, p, s, e) -> ((Turns)e).tick(w, p, s) : null;
    }

    /** Whoever comes nearest to the house and means no good; null if nobody does. */
    static Vec3d steals(ServerWorld world, Vec3d at) {
        LivingEntity best = null;
        double least = SEES * SEES;
        for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, new Box(at, at).expand(SEES), e -> e.isAlive() && !e.isInvisible() && !e.hasCustomName() && Foes.monster(e))) {
            double far = e.squaredDistanceTo(at);
            if (far < least) {
                least = far;
                best = e;
            }
        }
        return best == null ? null : best.getPos();
    }

    /** It is morning: whatever is of the night has no business here any more. */
    static void scares(ServerWorld world, Vec3d at) {
        for (HostileEntity e : world.getEntitiesByClass(HostileEntity.class, new Box(at, at).expand(SCARES), e -> e.isAlive() && !Foes.boss(e) && e.squaredDistanceTo(at) < SCARES * SCARES
            && (e.getGroup() == EntityGroup.UNDEAD || e instanceof SleeplessEntity))) {
            Fright.take(e, at, SCARES, SCARED);
        }
    }

    /** Which way it looks. */
    public static class Turns extends BlockEntity {
        /** Where to, in degrees; and on the side of whoever looks, where it is just now, and how fast it goes there. */
        private float to;
        public float is, before;
        private float pace;
        /** Which day it was when it last looked, or -1 if it has not looked yet. */
        private long day = -1L;

        public Turns(BlockPos pos, BlockState state) {
            super(QuietThings.VANE_TURNS, pos, state);
            this.to = this.is = this.before = MathHelper.floorMod((int)MathHelper.hashCode(pos), 360);
        }

        void tick(World world, BlockPos pos, BlockState state) {
            if (world.isClient()) {
                this.before = this.is;
                // (it is of iron, and swings past where it is going, and back)
                float off = MathHelper.wrapDegrees(this.to + MathHelper.sin(world.getTime() * 0.021F + pos.hashCode()) * 5.0F - this.is);
                this.pace = this.pace * 0.93F + off * 0.006F;
                this.is += this.pace;
                return;
            }
            long tod = world.getTimeOfDay() % 24000L, today = world.getTimeOfDay() / 24000L;
            // (a day somebody has slept into does not begin at its first moment; and where the hours stand still it is morning once)
            boolean dawns = this.day >= 0L && today > this.day && tod < 100L;
            this.day = today;
            if (dawns && world.getDimension().hasSkyLight() && world.getDimension().bedWorks()) {
                world.setBlockState(pos, state.with(CROWS, true));
                world.scheduleBlockTick(pos, state.getBlock(), 30);
                world.playSound(null, pos, QuietThings.VANE_CROWS, SoundCategory.BLOCKS, 1.4F, 1.0F);
                scares((ServerWorld)world, Vec3d.ofCenter(pos));
            }
            if ((world.getTime() + pos.asLong()) % 60L != 0L) {
                return;
            }
            float want;
            Vec3d who = null;
            if (tod > 12600L && tod < 23400L && world instanceof ServerWorld w) {
                Vec3d here = Vec3d.ofCenter(pos);
                who = steals(w, here);
                who = who == null ? Restless.nearest(w, here, KNOWS) : who;
            }
            if (who != null) {
                want = (float)(MathHelper.atan2(who.z - pos.getZ() - 0.5, who.x - pos.getX() - 0.5) * 57.2957795) - 90.0F;
            } else {
                // the wind: it goes round in a day and a half or so, and when it means to rain it goes round a good deal faster
                double t = world.getTime() / (world.isRaining() ? 900.0 : 5200.0);
                want = (float)(Math.sin(t) * 130.0 + Math.sin(t * 2.7 + 1.0) * 60.0);
            }
            if (Math.abs(MathHelper.wrapDegrees(want - this.to)) > 14.0F) {
                if (Math.abs(MathHelper.wrapDegrees(want - this.to)) > 40.0F) {
                    world.playSound(null, pos, QuietThings.VANE_TURN, SoundCategory.BLOCKS, 0.35F, 0.9F + world.random.nextFloat() * 0.2F);
                }
                this.to = want;
                this.markDirty();
                world.updateListeners(pos, state, state, NOTIFY_LISTENERS);
            }
        }

        @Override
        public void readNbt(NbtCompound nbt) {
            super.readNbt(nbt);
            this.to = nbt.getFloat("To");
            if (this.world == null) {
                this.is = this.before = this.to;
            }
        }

        @Override
        protected void writeNbt(NbtCompound nbt) {
            super.writeNbt(nbt);
            nbt.putFloat("To", this.to);
        }

        @Override
        public NbtCompound toInitialChunkDataNbt() {
            return this.createNbt();
        }

        @Override
        public Packet<ClientPlayPacketListener> toUpdatePacket() {
            return BlockEntityUpdateS2CPacket.create(this);
        }
    }
}
