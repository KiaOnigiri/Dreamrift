package com.windykindy49.dreamrift.hotel.block;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;

/** Outlines of furniture, given once for what faces north and turned for the rest. */
public final class Shapes {
    private Shapes() {
    }

    /** Boxes of six numbers each, in sixteenths. */
    public static Map<Direction, VoxelShape> of(double... boxes) {
        Map<Direction, VoxelShape> out = new EnumMap<>(Direction.class);
        for (Direction d : Direction.Type.HORIZONTAL) {
            VoxelShape s = VoxelShapes.empty();
            for (int i = 0; i + 5 < boxes.length; i += 6) {
                s = VoxelShapes.union(s, turned(d, boxes[i], boxes[i + 1], boxes[i + 2], boxes[i + 3], boxes[i + 4], boxes[i + 5]));
            }
            out.put(d, s.simplify());
        }
        return out;
    }

    private static VoxelShape turned(Direction d, double x0, double y0, double z0, double x1, double y1, double z1) {
        return switch (d) {
            case SOUTH -> Block.createCuboidShape(16.0 - x1, y0, 16.0 - z1, 16.0 - x0, y1, 16.0 - z0);
            case EAST -> Block.createCuboidShape(16.0 - z1, y0, x0, 16.0 - z0, y1, x1);
            case WEST -> Block.createCuboidShape(z0, y0, 16.0 - x1, z1, y1, 16.0 - x0);
            default -> Block.createCuboidShape(x0, y0, z0, x1, y1, z1);
        };
    }
}
