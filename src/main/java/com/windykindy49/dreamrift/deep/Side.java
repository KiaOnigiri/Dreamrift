package com.windykindy49.dreamrift.deep;

import com.windykindy49.dreamrift.deep.block.BottomBlocks;
import com.windykindy49.dreamrift.deep.vigil.Frame;
import com.windykindy49.dreamrift.deep.vigil.Lids;
import com.windykindy49.dreamrift.deep.vigil.Lullaby;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;

/**
 * The two places nobody comes to by swimming: his face as it is when he has turned his head, a wall as high as the water is deep; and the inside of his eye. They lie far off to the side in every ocean, and one is
 * carried there and back in the haze. And the lashes of the lower lids, in both places where he has them.
 */
public final class Side {
    private static final int U0 = -60, U1 = 50, V0 = -104, V1 = 88;
    /** How far from the wall there is a pillow, before it and behind it, and to either side. */
    private static final int PILLOW_FORE = 104, PILLOW_BACK = 48, PILLOW_SIDE = 128;
    private static volatile Sleeper.Column[][] wall;

    private Side() {
    }

    /** The face is the same in every ocean, but for how he sleeps: here he never sleeps well. */
    private static Sleeper.Column[][] wall() {
        Sleeper.Column[][] w = wall;
        if (w == null) {
            synchronized (Side.class) {
                w = wall;
                if (w == null) {
                    w = new Sleeper.Column[U1 - U0 + 1][V1 - V0 + 1];
                    for (int u = U0; u <= U1; u++) {
                        for (int v = V0; v <= V1; v++) {
                            Sleeper.Column c = Sleeper.at(u, v, 0.0);
                            boolean head = Sleeper.face(u, v, 0.0) > -8.0 && c.kind() != Sleeper.LINEN && c.kind() != Sleeper.QUILT && c.kind() != Sleeper.SEAM;
                            w[u - U0][v - V0] = head || c.kind() == Sleeper.SKIN ? c : null;
                        }
                    }
                    wall = w;
                }
            }
        }
        return w;
    }

    /** Whether anything of the two lies over this chunk; told from the chain. */
    static boolean near(int dx, int dz) {
        return dx + 16 >= Frame.WALL_X - PILLOW_FORE && dx <= Frame.WALL_X + PILLOW_BACK && Math.abs(dz + 8) <= PILLOW_SIDE + 8 || dx + 16 >= Frame.EYE_X - 32 && dx <= Frame.EYE_X + 32 && Math.abs(dz + 8 - Frame.EYE_Z) <= 40;
    }

    static void lay(DeepBuild.Canvas c, Ocean ocean, int x0, int z0) {
        int ox = ocean.x(), oz = ocean.z();
        if (x0 - ox > (Frame.WALL_X + Frame.EYE_X) / 2) {
            eye(c, ox, oz, x0, z0);
            return;
        }
        Sleeper.Column[][] w = wall();
        for (int x = x0; x < x0 + 16; x++) {
            for (int z = z0; z < z0 + 16; z++) {
                int dx = x - ox - Frame.WALL_X, dz = z - oz - Frame.WALL_Z, v = -dz;
                pillow(c, x, z, dx, dz);
                if (v < V0 || v > V1 || dx < -46 || dx > 24) {
                    continue;
                }
                for (int u = U0; u <= U1; u++) {
                    int y = Frame.WALL_Y - u;
                    Sleeper.Column at = w[u - U0][v - V0];
                    if (at == null || y < Frame.WALL_LOW || y > Frame.WALL_HIGH) {
                        continue;
                    }
                    int in = dx + (int)Math.round(at.high());
                    BlockState s = in < 0 ? null : of(ocean, at, u, v, in);
                    if (s != null) {
                        c.lay(x, y, z, s);
                    }
                }
            }
        }
        lashes(c, ocean, Frame.WALL, false);
        lashes(c, ocean, Frame.WALL, true);
    }

    /** What is so many blocks under the skin there; null where there is nothing. */
    private static BlockState of(Ocean ocean, Sleeper.Column at, int u, int v, int in) {
        return switch (at.kind()) {
            // (as it lies in the bed: see Bed.column)
            case Sleeper.LID -> in == 0 || in > 9 ? null : in <= 4 ? DeepThings.BEARS.getDefaultState() : Bed.skin(1.0, 0.0, 1.0, u, v);
            case Sleeper.NOSTRIL -> in >= 9 && in <= 13 ? Bed.skin(0.0, 0.0, 0.0, u, v) : null;
            case Sleeper.HAIR -> in < 7 ? Bed.state(ocean, at, u, v) : null;
            case Sleeper.BROW -> in < 9 ? in == 0 ? Bed.state(ocean, at, u, v) : Bed.skin(at.light() - 1.0, 0.0, 0.0, u, v) : null;
            default -> in < 9 ? Bed.state(ocean, at, u, v) : null;
        };
    }

    /** What his cheek lies on now: linen, pressed down by the weight of it, and drawn into folds that run out from under it. */
    private static void pillow(DeepBuild.Canvas c, int x, int z, int dx, int dz) {
        double a = (dx + 28.0) / 76.0, b = dz / (double)PILLOW_SIDE, q = 1.0 - a * a * a * a - b * b * b * b;
        if (q <= 0.0) {
            return;
        }
        double off = Math.hypot((dx + 8.0) / 34.0, (dz - 6.0) / 78.0), way = Math.atan2(dz - 6.0, dx + 8.0);
        double high = -478.0 + 9.0 * Math.pow(q, 0.45) - 5.0 * Math.exp(-off * off) + 1.3 * Math.sin(way * 19.0 + 2.0 * Math.sin(way * 4.0)) * Math.exp(-Math.pow((off - 1.3) / 0.5, 2.0)) + 0.8 * Math.sin(dx * 0.17 + dz * 0.06);
        int top = (int)Math.round(high);
        double light = 5.2 + 1.2 * Math.sin(way * 19.0 + 0.8) * Math.exp(-Math.pow((off - 1.3) / 0.5, 2.0)) - 3.2 * Math.exp(-off * off * 0.8) - 1.4 * (1.0 - Math.min(1.0, q * 2.5));
        for (int y = Math.max(Deep.LOW, top - 4); y <= top; y++) {
            c.lay(x, y, z, q < 0.06 ? DeepThings.PIPING.getDefaultState() : Bed.linen(light, dx, dz));
        }
    }

    /** The inside of the eye: what holds one in it. What it looks like is drawn (client/Within). */
    private static void eye(DeepBuild.Canvas c, int ox, int oz, int x0, int z0) {
        BlockState bears = DeepThings.BEARS.getDefaultState();
        double r0 = Frame.EYE_R, r1 = r0 + 3.0;
        for (int x = x0; x < x0 + 16; x++) {
            for (int z = z0; z < z0 + 16; z++) {
                double a = x - ox - Frame.EYE_X, b = z - oz - Frame.EYE_Z, flat = a * a + b * b;
                if (flat > r1 * r1) {
                    continue;
                }
                for (int y = -31; y <= 31; y++) {
                    double q = flat + y * y;
                    if (q >= r0 * r0 && q <= r1 * r1) {
                        c.lay(x, Frame.EYE_Y + y, z, bears);
                    }
                }
            }
        }
    }

    /** The lashes of a lower lid. As he lies they rest on the cheek; when he has turned his head they stand out from it like the boughs of a tree, one over another, and one can stand on them. */
    static void lashes(DeepBuild.Canvas c, Ocean ocean, int frame, boolean other) {
        double cu = other ? -Frame.U : Frame.U, cv = Frame.V;
        boolean stand = frame == Frame.WALL;
        for (int i = -6; i <= 6; i++) {
            double du = i * 2.8, wide = Lids.wide(du);
            if (wide < 2.0) {
                continue;
            }
            double v0 = cv + wide + 0.3, h0 = Sleeper.face(cu + du, v0, 0.0) + (stand ? 0.2 : 0.8), long_ = stand ? 15.0 - Math.abs(i) * 0.7 : 6.5 - Math.abs(i) * 0.35;
            for (double s = stand ? -1.5 : 0.0; s <= long_; s += 0.4) {
                double t = Math.max(0.0, s), u = cu + du * (1.0 + 0.016 * t) + 0.25 * Math.sin(t * 0.4 + i), v = v0 + (stand ? 0.34 * t + 0.014 * t * t : 0.92 * t), h = stand ? h0 + 0.88 * s - 0.010 * t * t : Math.max(Sleeper.face(u, v, 0.0) + 0.9, h0 + 0.10 * t);
                double r = stand ? MathHelper.lerp(t / long_, 1.30, 0.55) : 0.5;
                for (int a = (int)Math.floor(u - r); a <= Math.ceil(u + r); a++) {
                    for (int b = (int)Math.floor(v - r); b <= Math.ceil(v + r); b++) {
                        for (int k = (int)Math.floor(h - r); k <= Math.ceil(h + r); k++) {
                            double x = a - u, y = b - v, z = k - h;
                            if (x * x + y * y + z * z <= r * r + 0.08) {
                                BlockPos p = Frame.block(ocean, frame, a, b, k);
                                c.lay(p.getX(), p.getY(), p.getZ(), DeepThings.HAIR.getDefaultState().with(BottomBlocks.Hair.TONE, MathHelper.clamp((stand ? 1 : 0) + (int)(t / long_ * 2.0) + (z > 0.3 ? 1 : 0), 0, 3)).with(BottomBlocks.Hair.AXIS, stand ? Direction.Axis.X : Direction.Axis.Z));
                            }
                        }
                    }
                }
            }
        }
    }

    /** Whether the two ought to be here and are not: an ocean of the time when nobody lay at the bottom. */
    static boolean missing(net.minecraft.world.chunk.WorldChunk chunk, Ocean ocean) {
        BlockPos p = chunk.getPos().getCenterAtY(0);
        int dx = p.getX() - ocean.x(), dz = p.getZ() - ocean.z();
        if (!near(dx - 8, dz - 8)) {
            return false;
        }
        // in the middle of the pillow, and in the shell of the eye, there is something in every column
        int from = dx > (Frame.WALL_X + Frame.EYE_X) / 2 ? Frame.EYE_Y - 31 : Deep.LOW, to = from + (from == Deep.LOW ? 14 : 62);
        for (int y = from; y <= to; y++) {
            if (!chunk.getBlockState(p.withY(y)).isAir()) {
                return false;
            }
        }
        double a = (dx - Frame.WALL_X + 28.0) / 76.0, b = dz / (double)PILLOW_SIDE, e = Math.hypot(dx - Frame.EYE_X, dz - Frame.EYE_Z);
        return from == Deep.LOW ? 1.0 - a * a * a * a - b * b * b * b > 0.1 : e < Frame.EYE_R;
    }

    static void plan(java.util.List<DeepBuild.Piece> all, Ocean ocean) {
        Lullaby.plan(all, ocean);
        for (int i = 0; i < 2; i++) {
            boolean other = i == 1;
            int u = Sleeper.X + (int)(other ? -Frame.U : Frame.U), v = Sleeper.Z + (int)Frame.V;
            all.add(new DeepBuild.Piece("lashes", Sleeper.LAYER, u - 24, v - 2, u + 24, v + 24, p -> lashes(p.canvas(), ocean, Frame.FACE, other)));
        }
    }
}
