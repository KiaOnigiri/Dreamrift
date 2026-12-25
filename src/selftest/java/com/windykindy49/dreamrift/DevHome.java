package com.windykindy49.dreamrift;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Snapshot;
import com.windykindy49.dreamrift.core.Visits;
import com.windykindy49.dreamrift.registry.ModBlocks;
import net.minecraft.block.Blocks;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.GameMode;

/** The bedroom in which the passages are looked at, with a garden behind its window. Knows nothing of a client, so that it can stand on a server of its own. Never shipped. */
final class DevHome {
    static final BlockPos HOME = new BlockPos(200, 120, 200);

    private DevHome() {
    }

    static void home(ServerPlayerEntity v) {
        ServerWorld over = v.getServer().getOverworld();
        over.setTimeOfDay(14500L);
        over.getGameRules().get(net.minecraft.world.GameRules.DO_DAYLIGHT_CYCLE).set(false, v.getServer());
        over.getGameRules().get(net.minecraft.world.GameRules.DO_MOB_SPAWNING).set(false, v.getServer());
        house(over, HOME);
        furnish(over, HOME);
        v.changeGameMode(GameMode.SURVIVAL);
        v.teleport(over, HOME.getX() + 1.5, HOME.getY(), HOME.getZ() + 0.5, 0.0F, 0.0F);
        Dreamer d = DreamerState.of(v);
        d.awakened = true;
        Visits.Place place = new Visits.Place();
        place.x = HOME.getX();
        place.y = HOME.getY();
        place.z = HOME.getZ() + 12;
        place.count = 50.0F;
        place.snapshot = Snapshot.capture(over, HOME.south(12), Visits.RADIUS, 4, 8);
        d.places.put(place.key(), place);
    }

    private static void set(ServerWorld w, BlockPos o, int x, int y, int z, net.minecraft.block.BlockState s) {
        w.setBlockState(o.add(x, y, z), s, net.minecraft.block.Block.NOTIFY_LISTENERS | net.minecraft.block.Block.FORCE_STATE);
    }

    /** A bedroom one would like to fall asleep in, with a garden behind its window. */
    private static void furnish(ServerWorld w, BlockPos o) {
        net.minecraft.block.BlockState plank = Blocks.SPRUCE_PLANKS.getDefaultState(), wall = Blocks.STRIPPED_OAK_LOG.getDefaultState().with(net.minecraft.state.property.Properties.AXIS, Direction.Axis.X), post = Blocks.OAK_LOG.getDefaultState();
        for (int x = -4; x <= 4; x++) {
            for (int z = -3; z <= 4; z++) {
                boolean side = Math.abs(x) == 4 || z == -3 || z == 4, corner = Math.abs(x) == 4 && (z == -3 || z == 4);
                set(w, o, x, -1, z, plank);
                for (int y = 0; y < 4; y++) {
                    set(w, o, x, y, z, corner ? post : side ? (y == 0 || y == 3 ? plank : wall) : Blocks.AIR.getDefaultState());
                }
                set(w, o, x, 4, z, side ? Blocks.DARK_OAK_PLANKS.getDefaultState() : Blocks.SPRUCE_SLAB.getDefaultState().with(net.minecraft.state.property.Properties.SLAB_TYPE, net.minecraft.block.enums.SlabType.BOTTOM));
            }
        }
        // the window the bed looks at, with a sill, and one on each side
        for (int x = -2; x <= 2; x++) {
            for (int y = 1; y <= 2; y++) {
                set(w, o, x, y, 4, Blocks.GLASS_PANE.getDefaultState().with(net.minecraft.state.property.Properties.EAST, true).with(net.minecraft.state.property.Properties.WEST, true));
            }
            set(w, o, x, 0, 3, Blocks.SPRUCE_TRAPDOOR.getDefaultState().with(net.minecraft.state.property.Properties.BLOCK_HALF, net.minecraft.block.enums.BlockHalf.TOP));
        }
        set(w, o, -2, 1, 3, Blocks.POTTED_ALLIUM.getDefaultState());
        set(w, o, 2, 1, 3, Blocks.POTTED_AZURE_BLUET.getDefaultState());
        set(w, o, 1, 1, 3, Blocks.CANDLE.getDefaultState().with(net.minecraft.state.property.Properties.CANDLES, 2).with(net.minecraft.state.property.Properties.LIT, true));
        for (int y = 1; y <= 2; y++) {
            for (int z = 0; z <= 1; z++) {
                set(w, o, 4, y, z, Blocks.GLASS_PANE.getDefaultState().with(net.minecraft.state.property.Properties.NORTH, true).with(net.minecraft.state.property.Properties.SOUTH, true));
            }
        }
        set(w, o, -4, 0, 2, Blocks.SPRUCE_DOOR.getDefaultState().with(net.minecraft.block.DoorBlock.FACING, Direction.EAST));
        set(w, o, -4, 1, 2, Blocks.SPRUCE_DOOR.getDefaultState().with(net.minecraft.block.DoorBlock.FACING, Direction.EAST).with(net.minecraft.block.DoorBlock.HALF, net.minecraft.block.enums.DoubleBlockHalf.UPPER));
        // the bed, the headboard, and what stands about them
        set(w, o, 0, 0, 0, Blocks.LIGHT_BLUE_BED.getDefaultState().with(net.minecraft.block.BedBlock.FACING, Direction.NORTH).with(net.minecraft.block.BedBlock.PART, net.minecraft.block.enums.BedPart.HEAD));
        set(w, o, 0, 0, 1, Blocks.LIGHT_BLUE_BED.getDefaultState().with(net.minecraft.block.BedBlock.FACING, Direction.NORTH).with(net.minecraft.block.BedBlock.PART, net.minecraft.block.enums.BedPart.FOOT));
        set(w, o, 0, 0, -1, ModBlocks.DREAMER_HEADBOARD.getDefaultState().with(net.minecraft.state.property.Properties.HORIZONTAL_FACING, Direction.SOUTH));
        set(w, o, 2, 0, -1, Blocks.BARREL.getDefaultState().with(net.minecraft.state.property.Properties.FACING, Direction.UP));
        set(w, o, 2, 1, -1, Blocks.LANTERN.getDefaultState());
        for (int y = 0; y <= 2; y++) {
            set(w, o, 3, y, 2, Blocks.BOOKSHELF.getDefaultState());
            set(w, o, 3, y, 3, Blocks.BOOKSHELF.getDefaultState());
        }
        set(w, o, -3, 0, 3, Blocks.CHEST.getDefaultState().with(net.minecraft.state.property.Properties.HORIZONTAL_FACING, Direction.EAST));
        set(w, o, -3, 0, -2, Blocks.CRAFTING_TABLE.getDefaultState());
        set(w, o, -1, 3, 2, Blocks.LANTERN.getDefaultState().with(net.minecraft.state.property.Properties.HANGING, true));
        for (int x = -2; x <= 1; x++) {
            for (int z = 1; z <= 2; z++) {
                if (x != 0 || z != 1) {
                    set(w, o, x, 0, z, (x + z & 1) == 0 ? Blocks.WHITE_CARPET.getDefaultState() : Blocks.LIGHT_BLUE_CARPET.getDefaultState());
                }
            }
        }
        // the garden: a tree with a lantern in it, a path, flowers, a fence at the end
        BlockPos t = o.add(-2, 0, 12);
        for (int y = 0; y < 5; y++) {
            set(w, t, 0, y, 0, Blocks.OAK_LOG.getDefaultState());
        }
        for (BlockPos q : BlockPos.iterate(-3, 3, -3, 3, 7, 3)) {
            double far = Math.hypot(Math.hypot(q.getX(), q.getZ()), (q.getY() - 4.6) * 1.35);
            if (far < 3.3 && w.getBlockState(t.add(q)).isAir()) {
                set(w, t, q.getX(), q.getY(), q.getZ(), Blocks.OAK_LEAVES.getDefaultState().with(net.minecraft.state.property.Properties.PERSISTENT, true));
            }
        }
        set(w, t, 1, 2, -2, Blocks.LANTERN.getDefaultState().with(net.minecraft.state.property.Properties.HANGING, true));
        set(w, t, 1, 3, -2, Blocks.CHAIN.getDefaultState());
        for (int z = 5; z < 18; z++) {
            set(w, o, 1 + (z > 10 ? 1 : 0), -1, z, Blocks.DIRT_PATH.getDefaultState());
        }
        java.util.Random r = new java.util.Random(4L);
        for (int k = 0; k < 46; k++) {
            int x = r.nextInt(17) - 8, z = 6 + r.nextInt(11);
            if (w.getBlockState(o.add(x, 0, z)).isAir() && w.getBlockState(o.add(x, -1, z)).isOf(Blocks.GRASS_BLOCK)) {
                set(w, o, x, 0, z, (k % 5 == 0 ? Blocks.POPPY : k % 5 == 1 ? Blocks.OXEYE_DAISY : k % 5 == 2 ? Blocks.CORNFLOWER : Blocks.GRASS).getDefaultState());
            }
        }
        for (int x = -9; x <= 9; x++) {
            if (x != 2) {
                set(w, o, x, 0, 18, Blocks.OAK_FENCE.getDefaultState().with(net.minecraft.state.property.Properties.EAST, x != 1 && x != 9).with(net.minecraft.state.property.Properties.WEST, x != 3 && x != -9));
            }
        }
        set(w, o, 3, 1, 18, Blocks.LANTERN.getDefaultState());
    }

    static void sleep(ServerPlayerEntity v) {
        v.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
        v.setHealth(20.0F);
        v.trySleep(HOME).ifLeft(why -> Dreamrift.LOG.info("SEAM does not lie down: " + why));
    }

    private static void house(ServerWorld w, BlockPos o) {
        for (BlockPos p : BlockPos.iterate(o.add(-40, -2, -40), o.add(40, 14, 40))) {
            int y = p.getY() - o.getY();
            w.setBlockState(p, y < -1 ? Blocks.DIRT.getDefaultState() : y == -1 ? Blocks.GRASS_BLOCK.getDefaultState() : Blocks.AIR.getDefaultState(), net.minecraft.block.Block.NOTIFY_LISTENERS | net.minecraft.block.Block.FORCE_STATE);
        }
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                w.setBlockState(o.add(x, -1, z), Blocks.SPRUCE_PLANKS.getDefaultState());
                if (Math.max(Math.abs(x), Math.abs(z)) == 3) {
                    for (int y = 0; y < 3; y++) {
                        boolean gap = x == 0 && z == 3 && y < 2 || y == 1 && (Math.abs(x) == 3 && Math.abs(z) < 2 || z == 3 && Math.abs(x) == 2);
                        w.setBlockState(o.add(x, y, z), gap ? (x == 0 ? Blocks.AIR.getDefaultState() : Blocks.GLASS.getDefaultState()) : (Math.abs(x) == Math.abs(z) ? Blocks.OAK_LOG : Blocks.OAK_PLANKS).getDefaultState());
                    }
                }
            }
        }
        w.setBlockState(o.add(2, 0, -2), Blocks.BOOKSHELF.getDefaultState());
        w.setBlockState(o.add(2, 1, -2), Blocks.LANTERN.getDefaultState());
        w.setBlockState(o.add(-2, 0, -2), Blocks.CHEST.getDefaultState());
        w.setBlockState(o.add(-2, 0, 2), Blocks.CRAFTING_TABLE.getDefaultState());
        w.setBlockState(o, Blocks.LIGHT_BLUE_BED.getDefaultState().with(net.minecraft.block.BedBlock.FACING, Direction.NORTH).with(net.minecraft.block.BedBlock.PART, net.minecraft.block.enums.BedPart.HEAD), net.minecraft.block.Block.NOTIFY_LISTENERS | net.minecraft.block.Block.FORCE_STATE);
        w.setBlockState(o.south(), Blocks.LIGHT_BLUE_BED.getDefaultState().with(net.minecraft.block.BedBlock.FACING, Direction.NORTH).with(net.minecraft.block.BedBlock.PART, net.minecraft.block.enums.BedPart.FOOT), net.minecraft.block.Block.NOTIFY_LISTENERS | net.minecraft.block.Block.FORCE_STATE);
    }
}
