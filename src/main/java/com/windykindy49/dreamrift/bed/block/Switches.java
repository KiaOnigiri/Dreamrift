package com.windykindy49.dreamrift.bed.block;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.night.NightRun;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.IntProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/** What there is in the room to be switched on, from the seventh night on, and the coloured lights over the bed. */
public final class Switches {
    public static final Words KIND = Words.of("kind", "rocker", "button", "box", "tassel");
    public static final IntProperty HUE = IntProperty.of("hue", 0, 5);
    public static final BooleanProperty BULB = BooleanProperty.of("bulb");
    /** A switch at the wall, a button on the foot of a lamp, a box on a cord, the tassel of a curtain. */
    public static final Block SWITCH = BedBlocks.add("bed_switch", Mats.make(() -> new Switch(BedBlocks.room(MapColor.OFF_WHITE, BedSounds.PLASTIC).nonOpaque().luminance(s -> s.get(Properties.LIT) ? 3 : 0)), Mats.FACING, KIND, Properties.LIT));
    /** Coloured lights on a cord. */
    public static final Block FAIRY = BedBlocks.add("bed_fairy", Mats.make(() -> new Fairy(BedBlocks.room(MapColor.GREEN, BedSounds.PLASTIC).nonOpaque().noCollision().luminance(s -> s.get(Properties.LIT) && s.get(BULB) ? 12 : 0)), Properties.LIT, HUE, BULB));

    private Switches() {
    }

    static void init() {
        BedBlocks.CUTOUT.add(FAIRY);
        BedBlocks.CUTOUT.add(SWITCH);
    }

    static final class Fairy extends Mats.Mat {
        private static final VoxelShape SHAPE = Block.createCuboidShape(0.0, 2.0, 0.0, 5.0, 16.0, 16.0);

        Fairy(Settings settings) {
            super(settings);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }
    }

    static final class Switch extends Doll.Piece {
        Switch(Settings settings) {
            // (it is large enough to be hit in a hurry)
            super(settings, true, 1, 0, 6, 15, 14, 16);
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (hand == Hand.OFF_HAND) {
                return ActionResult.PASS;
            }
            if (!world.isClient() && player instanceof ServerPlayerEntity sp) {
                NightRun run = Rooms.run(player);
                if (run != null) {
                    run.bogeyman.touched(sp, pos);
                }
            }
            return ActionResult.success(world.isClient());
        }
    }
}
