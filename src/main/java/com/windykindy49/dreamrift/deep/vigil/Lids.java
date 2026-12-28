package com.windykindy49.dreamrift.deep.vigil;

import com.windykindy49.dreamrift.core.Ground;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.Ocean;
import com.windykindy49.dreamrift.deep.Sleeper;
import com.windykindy49.dreamrift.deep.block.DeepBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

/**
 * A lid of the one who sleeps: how far it is drawn up, and what one stands on while it is. The lid itself is drawn (client/LidRenderer); what bears one is laid here, of something that is not to be seen, and
 * goes where the lid goes.
 */
public final class Lids {
    /** How many columns of a lid are reckoned to either side of its middle, across the face and along it. */
    public static final int ACROSS = 20, ALONG = 12;

    private Lids() {
    }

    /** Half of how wide the eye is there, along the face, so far from its middle. */
    public static double wide(double du) {
        double a = du / Sleeper.LID_U;
        return a * a >= 1.0 ? 0.0 : Sleeper.LID_V * Math.sqrt(1.0 - a * a);
    }

    /** Where the edge of the upper lid is, told from the middle of the eye along the face, when it is drawn up so far: 0 shut, 1 as far as it goes. */
    public static double edge(double du, double open) {
        return wide(du) * (1.0 - 1.72 * open);
    }

    /** What one stands on at this column, open so far: how many blocks under the skin as Sleeper reckons it. */
    private static boolean bears(double du, double dv, double open) {
        return dv < edge(du, open) + 0.2 || dv > wide(du) - 0.6;
    }

    /** Whether the ground under the whole of a lid lies there. */
    public static boolean there(ServerWorld deep, Ocean ocean, int frame) {
        for (int i = -ACROSS; i <= ACROSS; i += ACROSS / 2) {
            for (int k = -ALONG; k <= ALONG; k += ALONG) {
                if (!Ground.lies(deep, Frame.block(ocean, frame, (int)Frame.U + i, (int)Frame.V + k, (int)Math.round(Frame.TOP)))) {
                    return false;
                }
            }
        }
        return true;
    }

    /** Lays what bears one, as the lid goes from one height to another; and lights the water before the eye, the more the farther it is open. */
    public static void lay(ServerWorld deep, Ocean ocean, int frame, double was, double open) {
        BlockState bears = DeepThings.BEARS.getDefaultState(), water = Blocks.AIR.getDefaultState();
        for (int i = -ACROSS; i <= ACROSS; i++) {
            for (int k = -ALONG; k <= ALONG; k++) {
                int u = (int)Frame.U + i, v = (int)Frame.V + k;
                double du = u - Frame.U, dv = v - Frame.V;
                if (!Sleeper.lid(u, v)) {
                    continue;
                }
                boolean before = bears(du, dv, was), now = bears(du, dv, open);
                if (before == now) {
                    continue;
                }
                int top = (int)Math.round(Sleeper.face(u, v, 0.0));
                for (int h = top - 1; h >= top - 2; h--) {
                    BlockPos p = Frame.block(ocean, frame, u, v, h);
                    if (Ground.lies(deep, p.getX() >> 4, p.getZ() >> 4)) {
                        deep.setBlockState(p, now ? bears : water, Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                    }
                }
            }
        }
        int lit = level(open);
        if (lit != level(was)) {
            for (int i = -2; i <= 2; i++) {
                BlockPos p = Frame.block(ocean, frame, (int)Frame.U + i * 6, (int)Frame.V + 3, (int)Math.round(Frame.TOP) + 3 - Math.abs(i));
                BlockState there = deep.getBlockState(p);
                if (there.isAir() || there.isOf(DeepThings.GLOW)) {
                    deep.setBlockState(p, lit == 0 ? water : DeepThings.GLOW.getDefaultState().with(DeepBlocks.Glow.LEVEL, lit), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                }
            }
        }
    }

    private static int level(double open) {
        return open < 0.08 ? 0 : MathHelper.clamp(6 + (int)(open * 9.0) / 2 * 2, 1, 15);
    }
}
