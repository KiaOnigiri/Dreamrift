package com.windykindy49.dreamrift.block;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Fright;
import com.windykindy49.dreamrift.guard.Foes;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.registry.ModBlockEntities;
import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.waking.WakingThings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.pathing.NavigationType;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/**
 * What is kept of the last ones of the chapters beside the way: the pendulum of the manager of the hotel, in a case of its own; the horns the Bogey wore, on cardboard; and the cup of tea one did not
 * finish at the table with one's double. Each faces whoever has set it down, and each does something small.
 */
public final class Keepsakes {
    private Keepsakes() {
    }

    /** Whether one who has got the better of such a one is given something to remember it by: the first time always, and every third time or so after that. */
    public static boolean due(Dreamer d, String whose, Random random) {
        String had = "keepsake." + whose;
        if (d.memory.getBoolean(had)) {
            return random.nextInt(3) == 0;
        }
        d.memory.putBoolean(had, true);
        return true;
    }

    /** A box told for one that faces north, turned to face each of the four ways. */
    private static VoxelShape[] turned(double... b) {
        VoxelShape[] out = new VoxelShape[4];
        out[Direction.NORTH.getHorizontal()] = Block.createCuboidShape(b[0], b[1], b[2], b[3], b[4], b[5]);
        out[Direction.SOUTH.getHorizontal()] = Block.createCuboidShape(16 - b[3], b[1], 16 - b[5], 16 - b[0], b[4], 16 - b[2]);
        out[Direction.EAST.getHorizontal()] = Block.createCuboidShape(16 - b[5], b[1], b[0], 16 - b[2], b[4], b[3]);
        out[Direction.WEST.getHorizontal()] = Block.createCuboidShape(b[2], b[1], 16 - b[3], b[5], b[4], 16 - b[0]);
        return out;
    }

    private abstract static class Kept extends HorizontalFacingBlock {
        private final VoxelShape[] shapes;

        Kept(Settings settings, double... box) {
            super(settings);
            this.shapes = turned(box);
            this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING);
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext context) {
            // against a wall it has its back to the wall; else it looks at whoever sets it down
            Direction side = context.getSide();
            return this.getDefaultState().with(FACING, side.getAxis().isHorizontal() ? side : context.getHorizontalPlayerFacing().getOpposite());
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return this.shapes[state.get(FACING).getHorizontal()];
        }

        @Override
        public boolean canPathfindThrough(BlockState state, BlockView world, BlockPos pos, NavigationType type) {
            return false;
        }
    }

    /** His pendulum, behind glass. It goes, and is heard; and when a monster is as near as thirteen blocks it stops. A comparator beside it knows that too. */
    public static class Pendulum extends Kept implements BlockEntityProvider {
        public static final BooleanProperty STILL = BooleanProperty.of("still");
        public static double NEAR = 13.0;

        public Pendulum(Settings settings) {
            super(settings, 2.0, 0.0, 9.0, 14.0, 16.0, 16.0);
            this.setDefaultState(this.getDefaultState().with(STILL, false));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            super.appendProperties(builder);
            builder.add(STILL);
        }

        @Override
        public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
            return new Swing(pos, state);
        }

        @Override
        public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
            return type != ModBlockEntities.PENDULUM ? null : world.isClient() ? (w, p, s, e) -> ((Swing)e).goes(s) : (w, p, s, e) -> {
                if ((w.getTime() + p.hashCode()) % 10L == 0L) {
                    boolean near = !w.getEntitiesByClass(LivingEntity.class, new Box(p).expand(NEAR), m -> (Foes.monster(m) || Foes.boss(m)) && m.squaredDistanceTo(p.toCenterPos()) < NEAR * NEAR).isEmpty();
                    if (near != s.get(STILL)) {
                        w.setBlockState(p, s.with(STILL, near), 3);
                        w.playSound(null, p, near ? HotelSounds.CLOCK_TICKS : HotelSounds.CLOCK_WOUND, SoundCategory.BLOCKS, 0.5F, near ? 0.6F : 1.2F);
                    }
                }
            };
        }

        @Override
        public boolean hasComparatorOutput(BlockState state) {
            return true;
        }

        @Override
        public int getComparatorOutput(BlockState state, World world, BlockPos pos) {
            return state.get(STILL) ? 15 : 0;
        }

        /** Asked, it strikes. */
        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (!world.isClient()) {
                world.playSound(null, pos, HotelSounds.CLOCK_STRIKES, SoundCategory.BLOCKS, 0.6F, 1.3F);
            }
            return ActionResult.success(world.isClient());
        }

        @Override
        public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
            if (!state.get(STILL) && random.nextInt(6) == 0) {
                world.playSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, HotelSounds.CLOCK_TICKS, SoundCategory.BLOCKS, 0.22F, 1.15F + random.nextFloat() * 0.06F, false);
            }
        }
    }

    /** How far the pendulum swings, and where it is in its way: only whoever sees it keeps that. */
    public static class Swing extends BlockEntity {
        private float wide = 1.0F, wideBefore = 1.0F, turn, turnBefore;

        public Swing(BlockPos pos, BlockState state) {
            super(ModBlockEntities.PENDULUM, pos, state);
        }

        void goes(BlockState state) {
            this.wideBefore = this.wide;
            this.turnBefore = this.turn;
            boolean still = state.get(Pendulum.STILL);
            this.wide += ((still ? 0.0F : 1.0F) - this.wide) * (still ? 0.16F : 0.05F);
            this.turn += 0.1571F;
        }

        /** Its angle, in degrees. */
        public float angle(float delta) {
            return net.minecraft.util.math.MathHelper.sin(this.turnBefore + (this.turn - this.turnBefore) * delta) * 11.0F * (this.wideBefore + (this.wide - this.wideBefore) * delta);
        }
    }

    /** Two crayons on a piece of cardboard. Whoever pulls at one of them hears "Boo!", and so does everything about that has come out of the night. It has to get its breath back after that. */
    public static class Horns extends Kept {
        public static final BooleanProperty READY = BooleanProperty.of("ready");
        public static int BREATH = 2400, RUNS = 90;
        public static double HEARD = 10.0;

        public Horns(Settings settings) {
            super(settings, 1.5, 0.0, 12.0, 14.5, 15.5, 16.0);
            this.setDefaultState(this.getDefaultState().with(READY, true));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            super.appendProperties(builder);
            builder.add(READY);
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (world instanceof ServerWorld w) {
                if (!state.get(READY)) {
                    // (out of breath: it only squeaks)
                    w.playSound(null, pos, BedSounds.BOGEY_LAUGHS, SoundCategory.BLOCKS, 0.35F, 2.0F);
                    return ActionResult.CONSUME;
                }
                w.setBlockState(pos, state.with(READY, false), 3);
                w.scheduleBlockTick(pos, this, BREATH);
                boo(w, pos.toCenterPos());
            }
            return ActionResult.success(world.isClient());
        }

        /** Everything hostile near enough takes to its heels, but for the great ones, and such as fear nothing. */
        public static void boo(ServerWorld world, Vec3d at) {
            world.playSound(null, at.x, at.y, at.z, BedSounds.BOGEY_GROWLS, SoundCategory.BLOCKS, 1.6F, 1.5F);
            world.playSound(null, at.x, at.y, at.z, BedSounds.BOGEY_LAUGHS, SoundCategory.BLOCKS, 0.7F, 1.5F);
            world.spawnParticles(ParticleTypes.SQUID_INK, at.x, at.y + 0.2, at.z, 16, 0.3, 0.3, 0.3, 0.05);
            for (HostileEntity m : world.getEntitiesByClass(HostileEntity.class, Box.of(at, HEARD * 2.0, HEARD * 1.4, HEARD * 2.0), m -> Foes.monster(m) && m.getMaxHealth() <= 100.0F && m.getPos().isInRange(at, HEARD))) {
                Vec3d off = m.getPos().subtract(at).multiply(1.0, 0.0, 1.0);
                off = off.lengthSquared() < 1.0E-4 ? new Vec3d(1.0, 0.0, 0.0) : off.normalize();
                m.addVelocity(off.x * 0.35, 0.28, off.z * 0.35);
                m.velocityModified = true;
                Fright.take(m, at, HEARD * 2.0, RUNS);
            }
        }

        @Override
        public void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
            if (!state.get(READY)) {
                world.setBlockState(pos, state.with(READY, true), 3);
            }
        }
    }

    /** A cup nobody finishes. It is hot whenever one comes to it, and once a day a sip of it takes away all the tiredness there is. */
    public static class Tea extends Kept {
        public Tea(Settings settings) {
            super(settings, 3.0, 0.0, 3.0, 13.0, 6.0, 13.0);
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext context) {
            return this.getDefaultState().with(FACING, context.getHorizontalPlayerFacing().getOpposite());
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (player instanceof ServerPlayerEntity p) {
                Dreamer d = DreamerState.of(p);
                long day = p.getServer().getOverworld().getTimeOfDay() / 24000L + 1L;
                boolean first = d.memory.getLong("tea_day") != day;
                world.playSound(null, pos, SoundEvents.ENTITY_GENERIC_DRINK, SoundCategory.PLAYERS, first ? 0.6F : 0.3F, first ? 0.9F : 1.3F);
                if (first) {
                    d.memory.putLong("tea_day", day);
                    DreamerState.of(p.getServer()).markDirty();
                    p.removeStatusEffect(ModEffects.WEARINESS);
                    p.getHungerManager().add(2, 0.6F);
                    ((ServerWorld)world).spawnParticles(WakingThings.STEAM_PARTICLE, pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5, 5, 0.1, 0.05, 0.1, 0.0);
                }
            }
            return ActionResult.success(world.isClient());
        }

        @Override
        public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return VoxelShapes.union(createCuboidShape(3.0, 0.0, 3.0, 13.0, 1.0, 13.0), createCuboidShape(5.0, 1.0, 5.0, 11.0, 6.0, 11.0));
        }

        @Override
        public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
            if (random.nextInt(3) != 0) {
                world.addParticle(WakingThings.STEAM_PARTICLE, pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.12, pos.getY() + 0.38, pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.12, 0.0, 0.012, 0.0);
            }
        }
    }
}
