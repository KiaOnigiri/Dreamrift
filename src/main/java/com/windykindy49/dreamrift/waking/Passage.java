package com.windykindy49.dreamrift.waking;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/**
 * The way out of a home: its door; or, where it has none, the opening one goes out by; or a door that a dream has put there for the purpose. The spot
 * of the door, the spot before it and the spot behind it.
 */
record Passage(BlockPos at, BlockPos inner, BlockPos outer, Direction out, boolean leaf) {
    /** How far through it one is who stands here: less than nought before it, more behind it. */
    double depth(Vec3d p) {
        return (p.x - this.at.getX() - 0.5) * this.out.getOffsetX() + (p.z - this.at.getZ() - 0.5) * this.out.getOffsetZ();
    }

    /** How far to the side of the middle of it. */
    double aside(Vec3d p) {
        return Math.abs((p.x - this.at.getX() - 0.5) * this.out.getOffsetZ() + (p.z - this.at.getZ() - 0.5) * this.out.getOffsetX());
    }

    /** Finds one that can be gone to from here on foot, the nearest first. */
    static Passage find(Home h, BlockPos from, Random r) {
        return find(h, from, r, true);
    }

    /** The same; with or without a dark closet behind a door that has to be put into a wall. */
    static Passage find(Home h, BlockPos from, Random r, boolean closet) {
        Map<BlockPos, Integer> far = Way.reach(h, from, q -> true, true, 90);
        List<Passage> fit = new ArrayList<>();
        for (Home.Door d : h.doors) {
            BlockPos in = d.at().offset(d.out().getOpposite()), past = d.at().offset(d.out());
            if (d.outer() && Way.leaf(h.at(d.at())) && far.containsKey(in) && h.stands(past)) {
                fit.add(new Passage(d.at(), in, past, d.out(), true));
            }
        }
        if (!fit.isEmpty()) {
            fit.sort(Comparator.comparingInt(d -> far.get(d.inner)));
            return fit.get(0);
        }
        // no door: where the roof ends one goes out all the same
        for (BlockPos p : h.floor) {
            if (!far.containsKey(p)) {
                continue;
            }
            for (Direction d : Direction.Type.HORIZONTAL) {
                BlockPos q = p.offset(d);
                if (!h.room(q) && h.stands(q) && h.outdoors(q) && h.stands(q.offset(d)) && h.stands(p.offset(d.getOpposite()))) {
                    fit.add(new Passage(q, p, q.offset(d), d, false));
                }
            }
        }
        if (!fit.isEmpty()) {
            fit.sort(Comparator.comparingInt(d -> far.getOrDefault(d.inner, 999)));
            return fit.get(0);
        }
        return made(h, from, far, r, closet);
    }

    /** A dream puts one there: in a bare wall, with the dark behind it; or by itself in the open, in a frame of its own. */
    private static Passage made(Home h, BlockPos from, Map<BlockPos, Integer> far, Random r, boolean closet) {
        BlockState door = Blocks.OAK_DOOR.getDefaultState();
        for (Home.Door d : h.doors) {
            BlockState st = h.at(d.at());
            if (st.isIn(BlockTags.WOODEN_DOORS) && st.getBlock() instanceof DoorBlock) {
                door = st.getBlock().getDefaultState();
            }
        }
        List<Home.Wall> walls = new ArrayList<>(h.walls);
        java.util.Collections.shuffle(walls, r);
        // (those by the bed last: in a cellar three blocks wide there are no others)
        walls.sort(Comparator.comparing(w -> w.at().offset(w.in()).getSquaredDistance(h.bed) < 9.0));
        for (Home.Wall w : walls) {
            BlockPos in = w.at().offset(w.in());
            Direction out = w.in().getOpposite();
            if (!far.containsKey(in) || in.getSquaredDistance(h.bed) < 3.0 || h.at(w.at()).hasBlockEntity() || h.at(w.at().up()).hasBlockEntity() || !h.solid(w.at().down())) {
                continue;
            }
            put(h, w.at(), door, out);
            // a closet of dark behind it, two spots deep
            for (int k = 1; k <= 2 && closet; k++) {
                BlockPos q = w.at().offset(out, k);
                h.shot.put(q, Blocks.AIR.getDefaultState());
                h.shot.put(q.up(), Blocks.AIR.getDefaultState());
                for (BlockPos s : new BlockPos[]{q.down(), q.up(2), q.offset(out.rotateYClockwise()), q.offset(out.rotateYCounterclockwise()), q.up().offset(out.rotateYClockwise()), q.up().offset(out.rotateYCounterclockwise())}) {
                    if (h.at(s).isAir() || !h.at(s).getFluidState().isEmpty()) {
                        h.shot.put(s, Blocks.BLACK_CONCRETE.getDefaultState());
                    }
                }
            }
            for (int up = 0; up < 2 && closet; up++) {
                BlockPos s = w.at().offset(out, 3).up(up);
                if (!h.solid(s)) {
                    h.shot.put(s, Blocks.BLACK_CONCRETE.getDefaultState());
                }
            }
            return new Passage(w.at(), in, w.at().offset(out), out, true);
        }
        for (int tries = 0; tries < 60; tries++) {
            BlockPos p = h.ground(r, 4, 14);
            if (p == null) {
                break;
            }
            Direction out = Direction.fromHorizontal(r.nextInt(4));
            BlockPos in = p.offset(out.getOpposite()), past = p.offset(out);
            if (!far.containsKey(in) || !h.stands(p) || !h.stands(past) || !h.at(p).isReplaceable() || !h.at(p.up()).isReplaceable() || h.at(p.down()).getCollisionShape(h.shot, p.down()).isEmpty()) {
                continue;
            }
            put(h, p, door, out);
            BlockState post = h.wallState();
            for (Direction side : new Direction[]{out.rotateYClockwise(), out.rotateYCounterclockwise()}) {
                for (int up = 0; up < 3; up++) {
                    h.shot.put(p.offset(side).up(up), post);
                }
            }
            h.shot.put(p.up(2), post);
            return new Passage(p, in, past, out, true);
        }
        return null;
    }

    private static void put(Home h, BlockPos at, BlockState door, Direction out) {
        BlockState d = door.with(DoorBlock.FACING, out).with(DoorBlock.HINGE, DoorHinge.LEFT).with(DoorBlock.OPEN, false);
        h.shot.put(at, d.with(DoorBlock.HALF, DoubleBlockHalf.LOWER));
        h.shot.put(at.up(), d.with(DoorBlock.HALF, DoubleBlockHalf.UPPER));
    }
}
