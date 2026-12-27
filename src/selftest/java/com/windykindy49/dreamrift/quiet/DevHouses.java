package com.windykindy49.dreamrift.quiet;

import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.BedPart;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.CatEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.village.VillagerProfession;

/** Houses for those who sleep in the checks of the quiet hour: on an open piece of land, shut on every side, on legs, in the rock, and under water. */
final class DevHouses {
    private DevHouses() {
    }

    static void set(ServerWorld w, BlockPos p, BlockState s) {
        w.setBlockState(p, s, Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
    }

    /** Keeps the ground about a spot awake. */
    static void hold(ServerWorld w, BlockPos at, boolean on) {
        for (int z = (at.getZ() >> 4) - 3; z <= (at.getZ() >> 4) + 3; z++) {
            for (int x = (at.getX() >> 4) - 3; x <= (at.getX() >> 4) + 3; x++) {
                w.setChunkForced(x, z, on);
                w.getChunk(x, z);
            }
        }
    }

    /** A round piece of land hung in the air, {@code at} being the first free block over its middle. */
    static void land(ServerWorld w, BlockPos at, int reach) {
        for (int z = -reach; z <= reach; z++) {
            for (int x = -reach; x <= reach; x++) {
                if (x * x + z * z <= reach * reach) {
                    for (int y = -7; y < 0; y++) {
                        set(w, at.add(x, y, z), (y == -1 ? Blocks.GRASS_BLOCK : y > -4 ? Blocks.DIRT : Blocks.STONE).getDefaultState());
                    }
                }
            }
        }
    }

    /** A room of planks seven wide, its floor at {@code at}; with a door to the south, or shut on every side. */
    static void room(ServerWorld w, BlockPos at, boolean door) {
        for (int y = -1; y <= 4; y++) {
            for (int z = -4; z <= 4; z++) {
                for (int x = -4; x <= 4; x++) {
                    boolean wall = Math.abs(x) == 4 || Math.abs(z) == 4;
                    set(w, at.add(x, y, z), y == -1 || y == 4 || wall ? Blocks.OAK_PLANKS.getDefaultState() : Blocks.AIR.getDefaultState());
                }
            }
        }
        if (door) {
            BlockState d = Blocks.OAK_DOOR.getDefaultState().with(DoorBlock.FACING, Direction.NORTH);
            set(w, at.add(0, 0, 4), d);
            set(w, at.add(0, 1, 4), d.with(DoorBlock.HALF, DoubleBlockHalf.UPPER));
        } else {
            set(w, at.add(0, 0, 4), Blocks.OAK_PLANKS.getDefaultState());
            set(w, at.add(0, 1, 4), Blocks.OAK_PLANKS.getDefaultState());
        }
    }

    /** A bed with its head to the north, and a chair to the east of it that looks at it. */
    static BlockPos bed(ServerWorld w, BlockPos head) {
        BlockState bed = Blocks.BLUE_BED.getDefaultState().with(BedBlock.FACING, Direction.NORTH);
        w.setBlockState(head.south(), bed.with(BedBlock.PART, BedPart.FOOT), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
        w.setBlockState(head, bed.with(BedBlock.PART, BedPart.HEAD), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
        BlockPos chair = head.east(2);
        w.setBlockState(chair, QuietThings.CHAIR.getDefaultState().with(com.windykindy49.dreamrift.quiet.block.ChairBlock.FACING, Direction.WEST), 3);
        return chair;
    }

    static VillagerEntity sleeper(ServerWorld w, BlockPos head, boolean child, VillagerProfession trade) {
        VillagerEntity v = EntityType.VILLAGER.create(w);
        v.refreshPositionAndAngles(head.getX() + 0.5, head.getY() + 0.6, head.getZ() + 0.5, 0.0F, 0.0F);
        v.setBaby(child);
        if (!child) {
            v.setVillagerData(v.getVillagerData().withProfession(trade));
            v.setExperience(1);
        }
        w.spawnEntity(v);
        // (it is their own bed, and it is time for bed: else they get up again at once; and it has to be known for a bed, or they forget that it is theirs and go about in their sleep)
        net.minecraft.world.poi.PointOfInterestTypes.getTypeForState(w.getBlockState(head)).ifPresent(t -> {
            if (!w.getPointOfInterestStorage().test(head, any -> true)) {
                w.getPointOfInterestStorage().add(head, t);
            }
        });
        v.getBrain().remember(net.minecraft.entity.ai.brain.MemoryModuleType.HOME, net.minecraft.util.math.GlobalPos.create(w.getRegistryKey(), head));
        v.getBrain().doExclusively(net.minecraft.entity.ai.brain.Activity.REST);
        v.sleep(head);
        return v;
    }

    static CatEntity cat(ServerWorld w, BlockPos at) {
        CatEntity c = EntityType.CAT.create(w);
        c.refreshPositionAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0.0F, 0.0F);
        c.setInSleepingPose(true);
        w.spawnEntity(c);
        c.setAiDisabled(true);
        return c;
    }
}
