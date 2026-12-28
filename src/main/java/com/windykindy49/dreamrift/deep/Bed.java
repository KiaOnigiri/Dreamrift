package com.windykindy49.dreamrift.deep;

import com.windykindy49.dreamrift.core.Ground;
import com.windykindy49.dreamrift.deep.block.BottomBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;

/** Lays the one who sleeps, column by column, of what {@link Sleeper} reckons: skin and hair by how light they are, linen, the quilt; and the two hands, which are more than columns. */
public final class Bed {
    /** The chain goes in at the top of the fist, and is not seen to come out again. */
    public static final int CHAIN_ENDS = Sleeper.BED + 34;

    private Bed() {
    }

    /** How light it is there in whole steps: with a slow unevenness, so that one step does not end along a line. */
    private static int tone(double light, int u, int v, int most) {
        return MathHelper.clamp((int)Math.floor(light + (DeepField.noise(701L, u / 2.6, v / 2.6) - 0.5) * 0.9 + 0.5), 0, most);
    }

    public static BlockState skin(double light, double rosy, double dusky, int u, int v) {
        double n = (DeepField.noise(703L, u / 3.4, v / 3.4) - 0.5) * 0.5;
        return DeepThings.SKIN.getDefaultState().with(BottomBlocks.Skin.TONE, tone(light, u, v, 7)).with(BottomBlocks.Skin.HUE, rosy > 0.38 + n ? 1 : dusky > 0.42 + n ? 2 : 0);
    }

    static BlockState linen(double light, int u, int v) {
        return DeepThings.LINEN.getDefaultState().with(BottomBlocks.Linen.TONE, tone(light, u, v, 7));
    }

    private static BlockState hair(double light, double[] here, double[] ahead, int u, int v) {
        // a strand lies along the way on which it stays the same lock: across that one comes to the next
        double du = Math.abs(ahead[0] - here[0]);
        return DeepThings.HAIR.getDefaultState().with(BottomBlocks.Hair.TONE, tone(light, u, v, 6)).with(BottomBlocks.Hair.AXIS, du > 0.75 ? Direction.Axis.Z : Direction.Axis.X);
    }

    static void column(DeepBuild.Canvas c, Ocean ocean, int x, int z, int dx, int dz) {
        int u = dx - Sleeper.X, v = dz - Sleeper.Z;
        double smile = ocean.calm ? 1.0 : 0.0;
        Sleeper.Column at = Sleeper.at(u, v, smile);
        if (at.none()) {
            return;
        }
        int top = Sleeper.BED + (int)Math.round(at.high());
        BlockState s = state(ocean, at, u, v);
        if (at.kind() == Sleeper.NOSTRIL) {
            // a way in, and the breath comes out of it
            for (int y = top - 13; y <= top - 9; y++) {
                c.lay(x, y, z, skin(0.0, 0.0, 0.0, u, v));
            }
            return;
        }
        if (at.kind() == Sleeper.LID) {
            // nothing is seen of what bears one there: the lid is drawn over it, and the eye under the lid
            for (int y = top - 4; y < top; y++) {
                c.lay(x, y, z, DeepThings.BEARS.getDefaultState());
            }
            for (int y = top - 9; y < top - 4; y++) {
                c.lay(x, y, z, skin(1.0, 0.0, 1.0, u, v));
            }
            return;
        }
        int thick = at.kind() == Sleeper.SKIN || at.kind() == Sleeper.LIPS || at.kind() == Sleeper.BROW ? 9 : 5;
        for (int y = Math.max(Deep.LOW, top - thick); y <= top; y++) {
            c.lay(x, y, z, at.kind() == Sleeper.BROW && y < top ? skin(at.light() - 1.0, 0.0, 0.0, u, v) : s);
        }
    }

    /** One column of the mouth as it is to be now, where it was otherwise before. False when its ground is still on the way: it is to be asked again (and is not waited for, or the whole game would stand still). */
    public static boolean anew(net.minecraft.server.world.ServerWorld deep, Ocean ocean, int u, int v) {
        int x = ocean.x() + Sleeper.X + u, z = ocean.z() + Sleeper.Z + v;
        if (!deep.isChunkLoaded(x >> 4, z >> 4)) {
            return true;                                                     // (as nobody sees it, it goes on as it was: the next time it is laid it is laid rightly)
        }
        if (!Ground.lies(deep, x >> 4, z >> 4)) {
            return false;
        }
        Sleeper.Column now = Sleeper.at(u, v, ocean.calm ? 1.0 : 0.0), was = Sleeper.at(u, v, ocean.calm ? 0.0 : 1.0);
        if (now.kind() == Sleeper.NOSTRIL || was.kind() == Sleeper.NOSTRIL || now.kind() == Sleeper.LID) {
            return true;
        }
        int top = Sleeper.BED + (int)Math.round(now.high()), before = Sleeper.BED + (int)Math.round(was.high());
        BlockState s = state(ocean, now, u, v);
        net.minecraft.util.math.BlockPos.Mutable p = new net.minecraft.util.math.BlockPos.Mutable();
        for (int y = Math.min(top, before) - 1; y <= Math.max(top, before); y++) {
            BlockState want = y <= top ? s : net.minecraft.block.Blocks.AIR.getDefaultState();
            if (!deep.getBlockState(p.set(x, y, z)).equals(want)) {
                deep.setBlockState(p, want, net.minecraft.block.Block.NOTIFY_LISTENERS | net.minecraft.block.Block.FORCE_STATE);
            }
        }
        return true;
    }

    /** What lies uppermost there. */
    static BlockState state(Ocean ocean, Sleeper.Column at, int u, int v) {
        return switch (at.kind()) {
            case Sleeper.HAIR -> hair(at.light(), Sleeper.flow(u, v), Sleeper.flow(u + 1.0, v), u, v);
            case Sleeper.BROW -> DeepThings.HAIR.getDefaultState().with(BottomBlocks.Hair.TONE, tone(1.2 + at.light() * 0.22, u, v, 3)).with(BottomBlocks.Hair.AXIS, Direction.Axis.X);
            case Sleeper.LINEN -> linen(at.light(), u, v);
            case Sleeper.SEAM -> DeepThings.PIPING.getDefaultState();
            case Sleeper.QUILT -> DeepThings.STITCH.getDefaultState().with(BottomBlocks.Stitch.PATCH, Quilt.at(ocean, u, v));
            default -> skin(at.light(), at.rosy(), at.dusky(), u, v);
        };
    }

    /** The hands: a shell of skin a few blocks thick, and the sleeves of his night-shirt. */
    static void hands(DeepBuild.Canvas c, Ocean ocean, int x0, int z0) {
        int ox = ocean.x() + Sleeper.X, oz = ocean.z() + Sleeper.Z;
        for (int x = x0; x < x0 + 16; x++) {
            for (int z = z0; z < z0 + 16; z++) {
                int u = x - ox, v = z - oz;
                if (!Sleeper.handsNear(u, v)) {
                    continue;
                }
                for (int y = -14; y <= 48; y++) {
                    double[] h = Sleeper.hands(u, v, y);
                    if (h == null || h[0] > 0.0 || h[0] < -4.5) {
                        continue;
                    }
                    int stripe = Math.floorMod(v, 12);
                    BlockState s = h[2] < 0.5 ? skin(h[1], 0.0, 0.0, u, v) : stripe < 3 ? linen(h[1], u, v) : DeepThings.FLANNEL.getDefaultState().with(BottomBlocks.Flannel.TONE, tone(h[1] * 0.42, u, v, 2));
                    c.lay(x, Sleeper.BED + y, z, s);
                }
            }
        }
    }
}
