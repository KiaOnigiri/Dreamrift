package com.windykindy49.dreamrift.bed.block;

import com.windykindy49.dreamrift.bed.BedSounds;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

/** The night light with stars: a dome with holes in it that turns, and what it throws goes over the walls and the ceiling. As far as its light goes no monster comes out of the dark. */
public final class StarLamp extends Block implements BlockEntityProvider {
    /** How far its light keeps them away, in blocks. */
    public static int KEEPS = 24;
    public static final Block LAMP = BedBlocks.add("bed_star_lamp", new StarLamp(BedThings.own(MapColor.LIGHT_BLUE, BlockSoundGroup.GLASS).nonOpaque().luminance(s -> s.get(Properties.LIT) ? 9 : 0)));
    public static final BlockEntityType<Stars> STARS = BedThings.type("bed_star_lamp", Stars::new, LAMP);
    private static final Map<World, Set<Stars>> SHINE = Collections.synchronizedMap(new WeakHashMap<>());
    private static final VoxelShape SHAPE = Block.createCuboidShape(3.0, 0.0, 3.0, 13.0, 10.0, 13.0);

    private StarLamp(Settings settings) {
        super(settings);
        this.setDefaultState(this.getStateManager().getDefaultState().with(Properties.LIT, true));
    }

    static void init() {
        BedBlocks.CUTOUT.add(LAMP);
    }

    private static Set<Stars> in(World world) {
        return SHINE.computeIfAbsent(world, w -> Collections.newSetFromMap(new ConcurrentHashMap<>()));
    }

    /** Whether one of them shines on this place. */
    public static boolean over(World world, BlockPos pos) {
        Set<Stars> all = SHINE.get(world);
        if (all == null || all.isEmpty()) {
            return false;
        }
        for (Stars s : all) {
            if (!s.isRemoved() && s.getPos().isWithinDistance(pos, KEEPS) && s.getCachedState().contains(Properties.LIT) && s.getCachedState().get(Properties.LIT)) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(Properties.LIT);
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new Stars(pos, state);
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPE;
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (hand == Hand.OFF_HAND) {
            return ActionResult.PASS;
        }
        if (!world.isClient()) {
            boolean on = !state.get(Properties.LIT);
            world.setBlockState(pos, state.with(Properties.LIT, on));
            world.playSound(null, pos, on ? BedSounds.STAR_LAMP : BedSounds.TORCH_OFF, SoundCategory.BLOCKS, 0.8F, 1.0F);
        }
        return ActionResult.success(world.isClient());
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return world.isClient() && type == STARS ? (w, p, s, be) -> ((Stars)be).turn() : null;
    }

    /** Where its stars fall just now. Only whoever looks at it needs to know that. */
    public static final class Stars extends BlockEntity {
        public static final int MANY = 46;
        private static final double FAR = 15.0;
        /** Each star: where it is, where it was a tick ago, which side of what it lies on, and how bright it is by that. */
        public final Vec3d[] at = new Vec3d[MANY], was = new Vec3d[MANY];
        public final Direction[] side = new Direction[MANY];
        public final float[] near = new float[MANY];
        public float turned, turnedWas;

        public Stars(BlockPos pos, BlockState state) {
            super(STARS, pos, state);
        }

        void turn() {
            this.turnedWas = this.turned;
            if (!this.getCachedState().get(Properties.LIT)) {
                return;
            }
            this.turned += 0.0042F;
            // (a ray wants to know for whom it goes; whoever is nearest will do, and whoever only looks on too)
            PlayerEntity who = null;
            double near = 64.0 * 64.0;
            for (PlayerEntity p : this.world.getPlayers()) {
                double q = p.squaredDistanceTo(Vec3d.ofCenter(this.pos));
                if (q < near) {
                    near = q;
                    who = p;
                }
            }
            if (who == null) {
                return;
            }
            Vec3d from = Vec3d.ofBottomCenter(this.pos).add(0.0, 0.66, 0.0);
            for (int i = 0; i < MANY; i++) {
                // spread evenly over a dome, as seeds are in a sunflower
                double up = 0.06 + 0.92 * (i + 0.5) / MANY, r = Math.sqrt(1.0 - up * up), a = i * 2.39996 + this.turned;
                Vec3d way = new Vec3d(Math.cos(a) * r, up, Math.sin(a) * r);
                BlockHitResult hit = this.world.raycast(new RaycastContext(from.add(way.multiply(0.72)), from.add(way.multiply(FAR)), RaycastContext.ShapeType.VISUAL, RaycastContext.FluidHandling.NONE, who));
                this.was[i] = this.at[i];
                Direction before = this.side[i];
                if (hit.getType() == net.minecraft.util.hit.HitResult.Type.MISS) {
                    this.at[i] = null;
                    this.side[i] = null;
                    continue;
                }
                this.side[i] = hit.getSide();
                this.at[i] = hit.getPos().add(Vec3d.of(hit.getSide().getVector()).multiply(0.012));
                this.near[i] = (float)Math.max(0.0, 1.0 - hit.getPos().distanceTo(from) / FAR);
                // (from one side of a thing to another it leaps, and does not go through the corner)
                if (this.was[i] == null || before != this.side[i] || this.was[i].squaredDistanceTo(this.at[i]) > 0.35) {
                    this.was[i] = this.at[i];
                }
            }
        }

        @Override
        public void setWorld(World world) {
            super.setWorld(world);
            in(world).add(this);
        }

        @Override
        public void markRemoved() {
            super.markRemoved();
            if (this.world != null) {
                in(this.world).remove(this);
            }
        }

        @Override
        public void cancelRemoval() {
            super.cancelRemoval();
            if (this.world != null) {
                in(this.world).add(this);
            }
        }
    }
}
